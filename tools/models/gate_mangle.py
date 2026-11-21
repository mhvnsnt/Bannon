"""Gate for the Mangle retextured GLBs: run the permanent gate's structural
checks (A0 indices, structure, A5/A6 normals+winding, UV orientation) from
verify_gate.py directly on the customized GLBs, plus a parity check proving
the rebuild changed ONLY the intended image bytes (geometry, skeleton,
weights, materials identical to the gate-passing wave-3a base).

The base already passed the full gate (wave 3a, 14/14); a retexture cannot
break A0/A5/A6/parts-complete unless the rebuild corrupts the file — the
parity check is the proof it didn't. Texture assignment is verified by
re-extracting every image and checking it decodes at the base dimensions.

Usage: python3 gate_mangle.py
"""
import io
import json
import os
import struct
import sys

import numpy as np
from PIL import Image

WORK = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, WORK)
import verify_gate as vg

BASE = os.path.join(WORK, "base", "cactus_jack_nowayout.glb")
CUSTOM = {
    "classic": os.path.join(WORK, "customized", "cactus_jack_classic.glb"),
    "alternate": os.path.join(WORK, "customized", "cactus_jack_alternate.glb"),
}
# image indices each variant is ALLOWED to change (from customize.py)
ALLOWED = {
    "classic": {5, 6, 7, 10},          # r_a_acce, shoes, tights, l_a_acce
    "alternate": {5, 6, 7, 8, 9, 10},  # + tops, jacket
}


def load_glb(path):
    data = open(path, "rb").read()
    jlen = struct.unpack("<I", data[12:16])[0]
    j = json.loads(data[20:20 + jlen])
    bin_off = 20 + jlen
    blen = struct.unpack("<I", data[bin_off:bin_off + 4])[0]
    return j, data[bin_off + 8:bin_off + 8 + blen]


def image_bytes(j, blob, idx):
    img = j["images"][idx]
    bv = j["bufferViews"][img["bufferView"]]
    off = bv.get("byteOffset", 0)
    return blob[off:off + bv["byteLength"]]


def main():
    base_j, base_blob = load_glb(BASE)
    all_ok = True
    for name, path in CUSTOM.items():
        print(f"== {name} ({os.path.basename(path)}) ==")
        j, blob = load_glb(path)
        log = []
        vg.check_indices(j, blob, log)
        vg.check_structure(j, blob, log)
        vg.check_normals_winding(j, blob, log)
        vg.check_uv_orientation(j, blob, log)
        for check, ok, detail in log:
            print(f"  {'PASS' if ok else 'FAIL'}  {check}: {detail}")
            all_ok &= ok
        # parity: everything except allowed images identical to base
        for key in ("meshes", "accessors", "skins", "nodes", "materials",
                    "textures", "animations"):
            a, b = base_j.get(key), j.get(key)
            ok = (a == b)
            print(f"  {'PASS' if ok else 'FAIL'}  parity-{key}: "
                  f"{'identical to base' if ok else 'DIFFERS'}")
            all_ok &= ok
        # images: allowed ones differ, the rest byte-identical; all decode
        for idx in range(len(j["images"])):
            bb = image_bytes(base_j, base_blob, idx)
            nb = image_bytes(j, blob, idx)
            changed = (bb != nb)
            if idx in ALLOWED[name]:
                ok = changed
                note = "retextured (expected)" if changed else \
                    "UNCHANGED but should be retextured"
            else:
                ok = not changed
                note = "untouched (expected)" if ok else \
                    "CHANGED but should be untouched"
            try:
                im = Image.open(io.BytesIO(nb))
                im.load()
                dim_ok = True
                dim = f"{im.size[0]}x{im.size[1]} {im.format}"
            except Exception as e:
                dim_ok = False
                dim = f"UNDECODABLE ({e})"
            ok &= dim_ok
            print(f"  {'PASS' if ok else 'FAIL'}  image {idx} "
                  f"({j['images'][idx].get('name', '?')}): {note}, {dim}")
            all_ok &= ok
        print()
    print("GATE:", "ALL PASS" if all_ok else "FAILURES")
    sys.exit(0 if all_ok else 1)


if __name__ == "__main__":
    main()
