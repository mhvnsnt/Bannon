#!/usr/bin/env python3
"""UV-probe the Lio Rush ObjectN meshes: for each mesh, sample its UVs
(median + quartiles) on every candidate texture and report mean colors.
Decides which texture each object mesh takes. Tries both V and 1-V."""
import json
import os
import struct
import sys

import numpy as np

sys.path.insert(0, os.path.expanduser(
    "~/workspace/bannon-hunt-72/batch-c/convert-mcd/tools"))
from dds_load import load_dds_image  # noqa: E402

WORK = os.path.dirname(os.path.abspath(__file__))
GLB = os.path.join(WORK, "convert-mcd/converted/brisk_cj_lio_rush_2k22.glb")
BASE_TEX = os.path.join(
    WORK, "extracted/lio_rush/950_Dolph_Ziggler_2009/BaseModel/Textures")
ATT_TEX = os.path.join(
    WORK, "extracted/lio_rush/950_Dolph_Ziggler_2009/950_Default_Attire/Textures")

CANDS = {
    "body": os.path.join(BASE_TEX, "body_color.DDS"),
    "head": os.path.join(BASE_TEX, "head_color.dds"),
    "eye": os.path.join(BASE_TEX, "eye_color.dds"),
    "pierce": os.path.join(ATT_TEX, "pierce_color.DDS"),
    "l_a_acce": os.path.join(ATT_TEX, "l_a_acce_color.DDS"),
    "r_wrist": os.path.join(ATT_TEX, "r_wrist_color.DDS"),
}


def load_glb(path):
    data = open(path, "rb").read()
    clen, = struct.unpack("<I", data[12:16])
    j = json.loads(data[20:20 + clen])
    boff = 20 + clen
    blen, = struct.unpack("<I", data[boff:boff + 4])
    return j, data[boff + 8:boff + 8 + blen]


def acc(j, b, idx):
    a = j["accessors"][idx]
    bv = j["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"]
    nc = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[a["type"]]
    dt = {5126: np.float32, 5123: np.uint16, 5125: np.uint32}[a["componentType"]]
    return np.frombuffer(b, dtype=dt, count=n * nc, offset=off).reshape(n, nc).copy()


def sample(img, uvs, flip_v):
    """Mean RGB sampled at uvs (wrap repeat). img is a PIL image."""
    arr = np.asarray(img.convert("RGB"), dtype=np.float32)
    h, w, _ = arr.shape
    u = uvs[:, 0] % 1.0
    v = uvs[:, 1] % 1.0
    if flip_v:
        v = 1.0 - v
    x = np.clip((u * w).astype(int), 0, w - 1)
    y = np.clip((v * h).astype(int), 0, h - 1)
    px = arr[y, x]
    return px.mean(axis=0), float((px.sum(axis=1) < 30).mean())


def main():
    j, b = load_glb(GLB)
    imgs = {}
    for name, p in CANDS.items():
        imgs[name] = load_dds_image(p)
        print(f"tex {name}: {imgs[name].size} mode {imgs[name].mode}")
    print()
    for m in j["meshes"]:
        if not m["name"].startswith("Object"):
            continue
        p = m["primitives"][0]
        uv = acc(j, b, p["attributes"]["TEXCOORD_0"]).astype(np.float64)
        # sample up to 2000 verts, deterministic stride
        step = max(1, len(uv) // 2000)
        uv = uv[::step]
        print(f"== {m['name']} ({len(uv)} sampled UVs, "
              f"U {uv[:, 0].min():.2f}-{uv[:, 0].max():.2f} "
              f"V {uv[:, 1].min():.2f}-{uv[:, 1].max():.2f})")
        for name, img in imgs.items():
            for flip in (False, True):
                mean, black = sample(img, uv, flip)
                tag = "Vflip" if flip else "Vraw "
                print(f"   {name:8s} {tag}: mean RGB "
                      f"({mean[0]:5.0f},{mean[1]:5.0f},{mean[2]:5.0f}) "
                      f"black {black * 100:5.1f}%")


if __name__ == "__main__":
    main()
