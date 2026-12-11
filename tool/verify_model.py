#!/usr/bin/env python3
"""Verify the exact bundled model before packaging (Python standard library only)."""
import argparse
import hashlib
from pathlib import Path

# size -> (bytes, sha256). The bundled asset is always assets/models/maia.onnx;
# tool/build_maia_variant.py copies the selected size's model there.
MODEL_SIZES = {
    '3m': (13_038_260, '7b97980186ec4f91034033551d5f21b0b474ec36da162f970627bb9766293e9d'),
    '5m': (21_346_652, 'ddae2aa893b5ca7ec94d24178871f1c337d09fd72ff38abe8d76b8ecf08cb942'),
    '23m': (92_181_609, 'c85615fbaf776c38756189b645a6608c15719cef5edcb365445b7e28caef03e8'),
    '79m': (316_034_244, '3454b03ae78baa64a87b345fdb1a457265d912caec531039b074f07eda0d8010'),
}
MODEL_SIZE = MODEL_SIZES['3m'][0]
MODEL_SHA256 = MODEL_SIZES['3m'][1]


def verify(path: Path, size: str = '3m') -> None:
    expected_size, expected_sha = MODEL_SIZES[size]
    if not expected_size:
        raise ValueError(f'{size}: model size/hash not registered yet.')
    if not path.is_file() or path.stat().st_size != expected_size:
        raise ValueError(f'{path}: Maia model missing or wrong size for {size}. Re-run tool/export_maia3_onnx.py.')
    digest = hashlib.sha256()
    with path.open('rb') as model:
        for block in iter(lambda: model.read(1024 * 1024), b''):
            digest.update(block)
    if digest.hexdigest() != expected_sha:
        raise ValueError(f'{path}: Maia model SHA-256 mismatch for {size}. Re-run tool/export_maia3_onnx.py.')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('path', nargs='?', type=Path,
                        default=Path(__file__).resolve().parents[1] / 'assets/models/maia.onnx')
    parser.add_argument('--size', choices=sorted(MODEL_SIZES), default='3m')
    args = parser.parse_args()
    try:
        verify(args.path, args.size)
    except ValueError as error:
        parser.exit(1, f'{error}\n')
    size, sha = MODEL_SIZES[args.size]
    print(f'Maia model verified ({args.size}): {size} bytes, SHA-256 {sha}')