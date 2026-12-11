#!/usr/bin/env python3
"""Verify the exact bundled model before packaging (Python standard library only)."""
import argparse
import hashlib
from pathlib import Path

MODEL_SIZE = 13_038_260
MODEL_SHA256 = '7b97980186ec4f91034033551d5f21b0b474ec36da162f970627bb9766293e9d'


def verify(path: Path) -> None:
    if not path.is_file() or path.stat().st_size != MODEL_SIZE:
        raise ValueError(f'{path}: Maia model missing or wrong size. Re-run tool/export_maia3_onnx.py.')
    digest = hashlib.sha256()
    with path.open('rb') as model:
        for block in iter(lambda: model.read(1024 * 1024), b''):
            digest.update(block)
    if digest.hexdigest() != MODEL_SHA256:
        raise ValueError(f'{path}: Maia model SHA-256 mismatch. Re-run tool/export_maia3_onnx.py.')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('path', nargs='?', type=Path,
                        default=Path(__file__).resolve().parents[1] / 'assets/models/maia3-3m.onnx')
    try:
        verify(parser.parse_args().path)
    except ValueError as error:
        parser.exit(1, f'{error}\n')
    print(f'Maia model verified: {MODEL_SIZE} bytes, SHA-256 {MODEL_SHA256}')
