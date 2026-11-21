#!/usr/bin/env python3
"""Run the pac-toolchain .pac unpacker (from .pyc) on a WWE 2K .pac file.

The .pyc modules were marshal-inspected BEFORE importing (see
inspect_pyc.py): pac_unpack imports only stdlib (argparse/ctypes/
hashlib/os/struct/sys/zlib) plus sibling yuke_bpe + oodle_krk. They
are internal work product of this program (Nov 19 pac-toolchain lane;
original code re-implemented from WrestleMINUS's MIT documentation).

Usage: python3 run_pac_unpack.py <pac-file-or-dir>... --out <dir> [--list]
"""
import importlib.machinery
import importlib.util
import sys

PYC_DIR = "/home/hatch/workspace/pac-toolchain/__pycache__"


def load_pyc(name, path):
    loader = importlib.machinery.SourcelessFileLoader(name, path)
    spec = importlib.util.spec_from_loader(name, loader)
    mod = importlib.util.module_from_spec(spec)
    sys.modules[name] = mod
    loader.exec_module(mod)
    return mod


# Pre-load siblings so pac_unpack's `import yuke_bpe / oodle_krk` resolve.
for _name in ("yuke_bpe", "oodle_krk"):
    try:
        load_pyc(_name, f"{PYC_DIR}/{_name}.cpython-312.pyc")
    except Exception as e:
        print(f"WARNING: could not pre-load {_name}: {e}", file=sys.stderr)

pac_unpack = load_pyc("pac_unpack", PYC_DIR + "/pac_unpack.cpython-312.pyc")


if __name__ == "__main__":
    sys.exit(pac_unpack.main())
