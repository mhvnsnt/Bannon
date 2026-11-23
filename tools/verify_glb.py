#!/usr/bin/env python3
"""verify_glb.py — structural integrity check for GLB files.

Run after ANY GLB-writing step (morph, skin repair, renormalize,
tighten, conversion). Catches the byte-slice corruption class
(AGENTS.md 2026-11-23: a mismatched slice-assign resized the BIN and
shifted every later bufferView, destroying jean_martin.glb).

Checks:
  1. Chunk lengths consistent: 12 + 8 + JSON_len + 8 + BIN_len ==
     file size.
  2. Every bufferView ends inside the BIN chunk.
  3. Every JOINTS_0 value < joint count (a shifted BIN shows up as
     out-of-range joint indices).
  4. Every accessor's data range fits inside its bufferView.

Usage: python3 verify_glb.py <glb> [glb ...]
  Exit 0 = all pass, 1 = any fail.
"""
import json
import struct
import sys

import numpy as np

CTYPE_SIZE = {5120: 1, 5121: 1, 5122: 2, 5123: 2, 5125: 4, 5126: 4}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4,
         "MAT2": 4, "MAT3": 9, "MAT4": 16}


def verify(path):
    raw = open(path, "rb").read()
    fails = []
    magic, ver, total = struct.unpack_from("<III", raw, 0)
    if magic != 0x46546C67:
        return [f"{path}: bad magic {magic:#x}"]
    if ver != 2:
        return [f"{path}: not glTF 2 (version {ver})"]
    if total != len(raw):
        fails.append(f"header length {total} != file size {len(raw)}")
    jlen, jtype = struct.unpack_from("<II", raw, 12)
    if jtype != 0x4E4F534A:
        return [f"{path}: first chunk is not JSON ({jtype:#x})"]
    try:
        js = json.loads(raw[20:20 + jlen])
    except Exception as e:
        return [f"{path}: JSON chunk unparsable: {e}"]
    off = 20 + jlen
    blen = 0
    if off < len(raw):
        blen, btype = struct.unpack_from("<II", raw, off)
        if btype != 0x004E4942:
            fails.append(f"second chunk is not BIN ({btype:#x})")
        if 12 + 8 + jlen + 8 + blen != len(raw):
            fails.append(
                f"chunk lengths inconsistent: 12+8+{jlen}+8+{blen} != "
                f"{len(raw)}")
    for i, bv in enumerate(js.get("bufferViews", [])):
        end = bv.get("byteOffset", 0) + bv["byteLength"]
        if end > blen:
            fails.append(f"bufferView {i} ends at {end} > BIN {blen}")
    for i, a in enumerate(js.get("accessors", [])):
        bv = js["bufferViews"][a["bufferView"]]
        size = (CTYPE_SIZE[a["componentType"]] * NCOMP[a["type"]]
                * a["count"])
        stride = bv.get("byteStride")
        if stride:
            size = stride * (a["count"] - 1) + (
                CTYPE_SIZE[a["componentType"]] * NCOMP[a["type"]])
        end = a.get("byteOffset", 0) + size
        if end > bv["byteLength"]:
            fails.append(f"accessor {i} overruns bufferView "
                         f"({end} > {bv['byteLength']})")
    skins = js.get("skins", [])
    if skins:
        njoints = len(skins[0]["joints"])
        blob = raw[off + 8:off + 8 + blen] if blen else b""
        for m in js.get("meshes", []):
            for p in m["primitives"]:
                for key in ("JOINTS_0", "JOINTS_1"):
                    if key not in p["attributes"]:
                        continue
                    a = js["accessors"][p["attributes"][key]]
                    bv = js["bufferViews"][a["bufferView"]]
                    o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
                    dt = {5121: np.uint8, 5123: np.uint16,
                          5125: np.uint32}[a["componentType"]]
                    j = np.frombuffer(blob, dtype=dt,
                                      count=a["count"] * 4, offset=o)
                    if len(j) and int(j.max()) >= njoints:
                        fails.append(
                            f"{m.get('name')}.{key} max {int(j.max())} "
                            f">= joint count {njoints}")
    return fails


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        return 2
    bad = 0
    for p in sys.argv[1:]:
        try:
            fails = verify(p)
        except Exception as e:
            fails = [f"ERROR {e}"]
        if fails:
            bad += 1
            print(f"FAIL {p}:")
            for f in fails:
                print(f"  {f}")
        else:
            print(f"OK {p}")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
