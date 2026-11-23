#!/usr/bin/env python3
"""Build the KoC2-era Nakamura attire from the merged 2K23 ring GLB.

Era look (KoC2 ~2004, verified from the glb_fullcolor source textures):
  * short hair — trim the 2K23 long hair + scalp cap at Y=1.74 (jaw level)
  * orange boots — recolor the shoes texture to the KoC2 boot orange
    (176,74,0), luminance-preserving ramp
  * silver pants — recolor the tights texture to flat silver (the source
    tights texture is flat black + red stripes; KoC2 pants are flat gray)

Input: merged/nakamura_2k23_ring.glb
Output: era/nakamura_2k23_era_koc2.glb

Texture recolor replaces the embedded JPEGs (new bufferViews; old bytes
stay as dead space). Hair trim deletes verts below the cutoff and drops
+ remaps triangles; hair prims carry a single influence set and no morph
targets, so only POSITION/NORMAL/TEXCOORD_0/JOINTS_0/WEIGHTS_0/indices
need rebuilding.
"""
import io
import json
import os
import struct
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                "tools-yobj2glb"))
from jboy_texture import read_glb, write_glb  # noqa: E402
from jboy_merge_hair import (  # noqa: E402
    acc_bytes, append_accessor, bv_bytes)

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "merged", "nakamura_2k23_ring.glb")
OUT = os.path.join(HERE, "era", "nakamura_2k23_era_koc2.glb")
HAIR_CUT_Y = 1.81
HAIR_MESHES = (11, 12)  # sub00_yCS_hair + sub01_yDefault scalp cap
HAIR_CUT_Y_CAP = 1.81  # v3: cap cut at the SAME level as the hair mesh.
# v2 (cap at 1.74) proved the cap dominates the silhouette — the v1/v2 head
# zooms are identical, the visible jaw-length lock IS the cap. Cutting both
# to 1.81 exposes the head texture on the sides below the hairline (shaved/
# buzzed look, same as the model's shaved side) + short hair-mesh cap on top
# = short crop with faded sides.

FMT = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I", 5126: "f"}
NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}
NP = {5120: np.int8, 5121: np.uint8, 5122: np.int16, 5123: np.uint16,
      5125: np.uint32, 5126: np.float32}


def acc_array(gltf, buf, ai):
    a = gltf["accessors"][ai]
    raw = acc_bytes(gltf, buf, ai)
    return np.frombuffer(raw, dtype=NP[a["componentType"]]).reshape(
        a["count"], NC[a["type"]])


def recolor_shoes(im):
    """Near-black boots (L 14-28) -> KoC2 burnt-orange ramp."""
    a = np.asarray(im.convert("RGB")).astype(np.float32)
    L = 0.299 * a[:, :, 0] + 0.587 * a[:, :, 1] + 0.114 * a[:, :, 2]
    t = np.clip((L - 14.0) / 14.0, 0.0, 1.0)
    # ramp stops: dark brown -> KoC2 orange (176,74,0) -> bright orange
    stops = np.array([[0.20, 0.06, 0.02],
                      [0.69, 0.29, 0.00],
                      [1.00, 0.60, 0.22]], dtype=np.float32)
    pos = np.array([0.0, 0.5, 1.0])
    out = np.zeros_like(a)
    for c in range(3):
        out[:, :, c] = np.interp(t, pos, stops[:, c]) * 255.0
    return Image.fromarray(out.astype(np.uint8), "RGB")


def recolor_tights(im):
    """Flat black + red stripes -> flat silver + charcoal stripes
    (KoC2 pants are flat gray; the source texture carries no shading)."""
    a = np.asarray(im.convert("RGB")).astype(np.float32)
    red = (a[:, :, 0] > a[:, :, 1] + 40) & (a[:, :, 0] > a[:, :, 2] + 40)
    out = np.zeros_like(a)
    out[:, :] = (198.0, 198.0, 205.0)   # silver
    out[red] = (58.0, 58.0, 62.0)       # charcoal stripes/waistband
    return Image.fromarray(out.astype(np.uint8), "RGB")


def replace_image(gltf, buf, img_idx, new_jpeg_bytes):
    off = len(buf)
    buf += new_jpeg_bytes
    buf += b"\0" * (-len(buf) % 4)
    gltf["bufferViews"].append(
        {"buffer": 0, "byteOffset": off,
         "byteLength": len(new_jpeg_bytes)})
    gltf["images"][img_idx]["bufferView"] = len(gltf["bufferViews"]) - 1
    gltf["images"][img_idx]["mimeType"] = "image/jpeg"


def to_jpeg(im):
    out = io.BytesIO()
    im.save(out, "JPEG", quality=88, optimize=True)
    return out.getvalue()


def trim_mesh(gltf, buf, mesh_idx, cut_y):
    """Delete verts with Y < cut_y from one mesh prim; rebuild accessors."""
    mesh = gltf["meshes"][mesh_idx]
    assert len(mesh["primitives"]) == 1
    prim = mesh["primitives"][0]
    pos = acc_array(gltf, buf, prim["attributes"]["POSITION"])
    keep = pos[:, 1] >= cut_y
    n_old = len(pos)
    n_new = int(keep.sum())
    remap = np.full(n_old, -1, dtype=np.int64)
    remap[np.where(keep)[0]] = np.arange(n_new)
    idx = acc_array(gltf, buf, prim["indices"]).reshape(-1, 3)
    tri_keep = keep[idx].all(axis=1)
    new_idx = remap[idx[tri_keep]]
    print(f"  mesh[{mesh_idx}] {mesh['name']}: {n_old}v -> {n_new}v, "
          f"{len(idx)} tris -> {len(new_idx)} tris")
    # rebuild attributes
    for attr, ai in list(prim["attributes"].items()):
        a = gltf["accessors"][ai]
        arr = acc_array(gltf, buf, ai)[keep]
        mn = mx = None
        if attr == "POSITION":
            mn = arr.min(axis=0).tolist()
            mx = arr.max(axis=0).tolist()
        nai = append_accessor(gltf, buf, arr.tobytes(),
                              a["componentType"], len(arr), a["type"],
                              target=a.get("target"), mn=mn, mx=mx)
        prim["attributes"][attr] = nai
    ia = gltf["accessors"][prim["indices"]]
    nai = append_accessor(gltf, buf, new_idx.astype(np.uint16).tobytes(),
                          5123, len(new_idx) * 3, "SCALAR",
                          target=ia.get("target"))
    prim["indices"] = nai


def main():
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    gltf, buf = read_glb(SRC)
    buf = bytearray(buf)
    # --- recolor textures ---
    img_by_name = {im.get("name"): i for i, im in enumerate(gltf["images"])}
    for name, fn in (("shoes", recolor_shoes), ("tights", recolor_tights)):
        ii = img_by_name[name]
        raw = bv_bytes(gltf, buf, gltf["images"][ii]["bufferView"])
        im = Image.open(io.BytesIO(raw))
        new = to_jpeg(fn(im))
        replace_image(gltf, buf, ii, new)
        print(f"  image {name}: {len(raw)} B -> {len(new)} B recolored")
    # --- trim hair + scalp cap ---
    trim_mesh(gltf, buf, 11, HAIR_CUT_Y)
    trim_mesh(gltf, buf, 12, HAIR_CUT_Y_CAP)
    gltf["buffers"][0]["byteLength"] = len(buf)
    write_glb(OUT, gltf, buf)
    print(f"  -> {OUT} ({os.path.getsize(OUT):,} B)")


if __name__ == "__main__":
    main()
