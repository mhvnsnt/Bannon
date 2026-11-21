#!/usr/bin/env python3
"""Run the pac-toolchain YOBJ->GLB converter (from .pyc) on a JBOY/YOBJ file.

The .pyc modules were marshal-inspected BEFORE importing (see
inspect_pyc.py): they import only stdlib (argparse/json/math/struct)
plus the sibling yobj module, and module-level code only defines
classes/functions. They are internal work product of this program
(Nov 19 pac-toolchain lane; original code rebuilt from WrestleMINUS's
MIT-licensed ModelView, studied as reference).

Usage: python3 run_yobj_convert.py <model.yobj|model.jboy> <out.glb> [--no-morphs]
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


yobj = load_pyc("yobj", PYC_DIR + "/yobj.cpython-312.pyc")
conv = load_pyc("yobj_to_gltf", PYC_DIR + "/yobj_to_gltf.cpython-312.pyc")


def main():
    src = sys.argv[1]
    dst = sys.argv[2]
    with_morphs = "--no-morphs" not in sys.argv
    conv.convert(src, dst, with_morphs)


if __name__ == "__main__":
    main()
