#!/usr/bin/env python3
"""Nanao UV-orientation probe (A2 replacement for the 3-mesh custom model).

The gate's A2 needs an M_Body mesh (thigh/chest/shin skin sampling);
Nanao has only Head/Legs/Shirt. This probe verifies orientation directly:
for each mesh, sample its own texture at Vraw vs Vflip and compare
black% + colorfulness. A V-flipped mapping lands UVs on background/black
regions and scrambles detail; the correct orientation is coherent.
The posed render eye-check is the final arbiter.
"""
import json
import os
import struct
import sys

import numpy as np

sys.path.insert(0, os.path.expanduser(
    "~/workspace/bannon-hunt-72/batch-c/convert-mcd/tools"))
from dds_load import load_dds_image  # noqa: E402

WORK = os.path.dirname(os.path.abspath(__file__))
GLB = os.path.join(WORK, "convert-mcd/converted/nexus_prime_nanao_2k25.glb")
TEX = os.path.join(WORK, "extracted/nanao/nanao_a0/BaseModel/Textures")
MAP = {"Head": "Head_Color.dds", "Legs": "Legs_Color.dds",
       "Shirt": "Shirt_Color.dds"}


def load_glb(path):
    data = open(path, "rb").read()
    clen, = struct.unpack("<I", data[12:16])
    j = json.loads(data[20:20 + clen])
    boff = 20 + clen
    return j, data[boff + 8:]


def acc(j, b, idx):
    a = j["accessors"][idx]
    bv = j["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"]
    nc = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[a["type"]]
    dt = {5126: np.float32, 5123: np.uint16, 5125: np.uint32}[a["componentType"]]
    return np.frombuffer(b, dtype=dt, count=n * nc,
                         offset=off).reshape(n, nc).copy()


def stats(img, uv, flip):
    h, w, _ = img.shape
    u = uv[:, 0] % 1.0
    v = uv[:, 1] % 1.0
    if flip:
        v = 1.0 - v
    x = np.clip((u * w).astype(int), 0, w - 1)
    y = np.clip((v * h).astype(int), 0, h - 1)
    px = img[y, x]
    black = float((px.sum(axis=1) < 30).mean())
    # colorfulness: std of per-pixel max-min channel spread
    spread = (px.max(axis=1) - px.min(axis=1)).mean()
    return black, spread, px.mean(axis=0)


def main():
    j, b = load_glb(GLB)
    n_raw = n_flip = 0
    for m in j["meshes"]:
        p = m["primitives"][0]
        uv = acc(j, b, p["attributes"]["TEXCOORD_0"]).astype(np.float64)
        img = np.asarray(load_dds_image(os.path.join(TEX, MAP[m["name"]]))
                         .convert("RGB"), dtype=np.float32)
        br, sr, mr = stats(img, uv, False)
        bf, sf, mf = stats(img, uv, True)
        # Decisive only beyond noise: black diff > 2pp or spread diff > 5.
        # Fully-painted textures (Head/Legs) tie on black% — that is
        # expected, not evidence for either orientation.
        d_black = (bf - br) * 100  # >0 favours Vraw
        d_spread = sr - sf  # >0 favours Vraw
        if d_black > 2 or d_spread > 5:
            verdict, n_raw = "Vraw", n_raw + 1
        elif d_black < -2 or d_spread < -5:
            verdict, n_flip = "Vflip", n_flip + 1
        else:
            verdict = "tie (fully-painted texture)"
        print(f"{m['name']:6s} Vraw : black {br * 100:5.1f}% spread {sr:5.1f} "
              f"mean ({mr[0]:.0f},{mr[1]:.0f},{mr[2]:.0f})")
        print(f"{'':6s} Vflip: black {bf * 100:5.1f}% spread {sf:5.1f} "
              f"mean ({mf[0]:.0f},{mf[1]:.0f},{mf[2]:.0f})  -> {verdict}")
    ok = n_flip == 0 and n_raw >= 1
    print(f"PROBE: Vraw-decisive {n_raw}, Vflip-decisive {n_flip} — "
          + ("PASS — Vraw orientation confirmed"
             if ok else "FAIL"))
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()
