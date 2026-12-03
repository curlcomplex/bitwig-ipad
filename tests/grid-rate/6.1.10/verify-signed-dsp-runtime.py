#!/usr/bin/env python3
"""Verify the signed live-grid fallback using a source-only Nitro ABI fixture."""

import subprocess
import tempfile
from pathlib import Path


def run(*arguments):
    subprocess.run([str(argument) for argument in arguments], check=True)


def main():
    source = Path(__file__).resolve().parent
    native = source.parents[2] / 'native'
    with tempfile.TemporaryDirectory(prefix='signed-dsp-smoke-') as scratch:
        directory = Path(scratch)
        clang = ['xcrun', '--sdk', 'macosx', 'clang', '-arch', 'arm64', '-O3', '-I', native]
        objects = []
        for filename, flags in (
            (native / 'SignedDspRuntime.txt', ['-std=c++20', '-x', 'c++']),
            (native / 'SignedDspRuntimeBridge.c', []),
            (native / 'SignedDspEngineHelpers.c', []),
            (native / 'SignedDspCatalogBridge.m', ['-fobjc-arc', '-DBW_LIVE_GRID_DSP=1']),
            (source / 'VerifySignedDspRuntime.c', []),
        ):
            output = directory / (filename.stem + '.o')
            run(*clang, *flags, '-c', filename, '-o', output)
            objects.append(output)
        program = directory / 'verify-signed-dsp-runtime'
        run(*clang, '-lc++', '-framework', 'Foundation', *objects, '-o', program)
        run('codesign', '--verify', '--strict', program)
        run(program)


if __name__ == '__main__':
    main()
