#!/usr/bin/env python3
"""Build one or all Maia Lite size variants into collectible APKs.

Usage:
  python tool/build_maia_variant.py 3m        # one variant
  python tool/build_maia_variant.py all       # every variant (3m 5m 23m 79m)

Each variant is a separate installable app: its own applicationId, launcher
label and bundled Maia model. The selected model is copied to
assets/models/maia.onnx (the asset pubspec lists), the build passes
-PmaiaModelSize=<size> (Gradle identity + verification constants) and
--dart-define=MAIA_VARIANT=<size> (in-app name + PGN engine name). APKs are
collected in build/variants/ as maia-lite-<size>.apk.
"""
from __future__ import annotations

import argparse
import hashlib
import os
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SIZES = ("3m", "5m", "23m", "79m")
MODEL_DIR = ROOT / "assets" / "models"
OUTPUT_DIR = ROOT / "build" / "variants"
FLUTTER = ROOT / ".tools" / "flutter" / "bin" / ("flutter.bat" if os.name == "nt" else "flutter")
DART = ROOT / ".tools" / "flutter" / "bin" / ("dart.bat" if os.name == "nt" else "dart")


def build_environment() -> dict[str, str]:
    env = os.environ.copy()
    tools = ROOT / ".tools"
    env.update(
        JAVA_HOME=str(tools / "jdk17"),
        ANDROID_HOME=str(tools / "android-sdk"),
        ANDROID_SDK_ROOT=str(tools / "android-sdk"),
        ANDROID_USER_HOME=str(tools / "android-home"),
        GRADLE_USER_HOME=str(tools / "gradle-home"),
        PUB_CACHE=str(tools / "pub-cache"),
        TEMP=str(tools / "tmp"),
        TMP=str(tools / "tmp"),
        APPDATA=str(tools / "appdata"),
        LOCALAPPDATA=str(tools / "appdata"),
    )
    env["PATH"] = os.pathsep.join(
        [
            str(Path("C:/Program Files/Git/mingw64/bin")),
            str(tools / "flutter" / "bin"),
            str(tools / "jdk17" / "bin"),
            env.get("PATH", ""),
        ]
    )
    keystore = tools / "keystore" / "mobile-maia-lite.p12"
    password_file = tools / "keystore" / "password.txt"
    if keystore.is_file() and password_file.is_file():
        password = password_file.read_text(encoding="utf-8").strip()
        env.update(
            MOBILE_MAIA_KEYSTORE=str(keystore),
            MOBILE_MAIA_STORE_PASSWORD=password,
            MOBILE_MAIA_KEY_PASSWORD=password,
        )
    return env


def run(command: list[str], env: dict[str, str]) -> None:
    print("+ " + " ".join(command), flush=True)
    subprocess.run(command, cwd=ROOT, env=env, check=True)


def build_variant(size: str, env: dict[str, str], abi: str | None = None) -> None:
    source = MODEL_DIR / f"maia3-{size}.onnx"
    if not source.is_file():
        sys.exit(
            f"Missing {source.name}: export it first with "
            f"tool/export_maia3_onnx.py --model {size} --output assets/models/{source.name}"
        )
    shutil.copyfile(source, MODEL_DIR / "maia.onnx")
    if abi is None:
        run(
            [
                str(FLUTTER), "build", "apk", "--release", "--no-pub",
                f"-PmaiaModelSize={size}", f"--dart-define=MAIA_VARIANT={size}",
            ],
            env,
        )
        apk = ROOT / "build" / "app" / "outputs" / "flutter-apk" / "app-release.apk"
        OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
        target = OUTPUT_DIR / f"maia-lite-{size}.apk"
        shutil.copyfile(apk, target)
        digest = hashlib.sha256()
        with target.open("rb") as handle:
            for block in iter(lambda: handle.read(1024 * 1024), b""):
                digest.update(block)
        print(f"Built {target}: {target.stat().st_size} bytes, SHA-256 {digest.hexdigest()}", flush=True)
    # Per-ABI builds: one smaller APK per architecture (abi given -> only that one).
    run(
        [
            str(FLUTTER), "build", "apk", "--release", "--no-pub", "--split-per-abi",
            f"-PmaiaModelSize={size}", f"--dart-define=MAIA_VARIANT={size}",
        ],
        env,
    )
    split_dir = ROOT / "build" / "app" / "outputs" / "flutter-apk"
    for target_abi in (("armeabi-v7a", "arm64-v8a", "x86_64") if abi is None else (abi,)):
        split_apk = split_dir / f"app-{target_abi}-release.apk"
        if not split_apk.is_file():
            sys.exit(f"Missing split APK {split_apk.name}")
        split_target = OUTPUT_DIR / f"maia-lite-{size}-{target_abi}.apk"
        shutil.copyfile(split_apk, split_target)
        print(f"Built {split_target}: {split_target.stat().st_size} bytes", flush=True)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("sizes", help="Variant sizes to build (3m/5m/23m/79m), or 'all'")
    parser.add_argument(
        "--abi",
        help="Build only one per-ABI APK (armeabi-v7a/arm64-v8a/x86_64); skips the universal APK. Default builds all four.",
    )
    args = parser.parse_args()
    sizes = list(SIZES) if args.sizes == "all" else [
        size.strip().lower() for size in args.sizes.split(",")
    ]
    unknown = [size for size in sizes if size not in SIZES]
    if unknown:
        parser.error(
            f"Unknown size(s): {', '.join(unknown)}; expected from {', '.join(SIZES)} or 'all'"
        )
    env = build_environment()
    run([str(FLUTTER), "build", "apk", "--release", "--config-only"], env)
    run([str(DART), "tool/prepare_reproducible_package_config.dart", ".dart_tool/package_config.json"], env)
    for size in sizes:
        build_variant(size, env, abi=args.abi)
    # Keep the working tree at the committed default so git stays clean.
    default_model = MODEL_DIR / "maia3-3m.onnx"
    if default_model.is_file():
        shutil.copyfile(default_model, MODEL_DIR / "maia.onnx")
        print("Restored assets/models/maia.onnx to the committed 3M default.", flush=True)


if __name__ == "__main__":
    main()