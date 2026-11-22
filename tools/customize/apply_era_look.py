#!/usr/bin/env python3
"""apply_era_look.py — apply the young Nakamura (KoC2 ~2004) look to ANY
Nakamura GLB: short hair + orange boots + silver pants.

This is the REUSABLE form of the era-attires lane's transfer (PR #342,
test case 1). The 2K23-port era GLB shipped in that PR was built with
this exact procedure; this tool re-applies it mechanically to the next
model — the '15-19 pack (SES_HEAD 2K25) model when the landing lane
converts it — without re-deriving anything.

Steps (all mechanical, no hand work):
  1. HAIR TRIM — delete verts below a Y cutoff from the hair mesh and the
     scalp cap. BOTH meshes must be cut to the SAME level: the v2 build
     proved the scalp cap dominates the silhouette (trimming only the
     hair mesh changed nothing visible — the jaw-length lock IS the cap).
     The cutoff is RELATIVE to the model's own head top (cut =
     head_top - HAIR_BELOW_TOP), so it re-applies to models of any
     height/scale. Meshes are found by NAME, not index.
  2. BOOT RECOLOR — the shoes texture is recolored to the KoC2 burnt
     orange (176,74,0) on a luminance-preserving ramp (dark brown ->
     orange -> bright orange). Source boots are near-black (L 14-28).
  3. PANTS RECOLOR — the tights texture is recolored flat silver
     (198,198,205) with charcoal stripes (58,58,62) where the source
     has red. KoC2 pants are flat gray; the source texture carries no
     shading, so the recolor is flat too.

Usage:
  python3 apply_era_look.py INPUT.glb OUTPUT.glb
  python3 apply_era_look.py INPUT.glb OUTPUT.glb --cut-below-top 0.154
  python3 apply_era_look.py INPUT.glb --list        # show mesh/image names
  python3 apply_era_look.py INPUT.glb OUT.glb --hair-mesh sub00_yCS_hair \\
      --hair-mesh sub01_yDefault --shoes shoes --tights tights
  python3 apply_era_look.py INPUT.glb OUT.glb --dry-run

Requirements: numpy, Pillow. Self-contained (no lane-local imports) —
copy this one file anywhere and run it.

Exit codes: 0 ok, 1 usage error, 2 the input lacks a required mesh or
texture (use --list to see what the model actually has, then override
the names on the command line).
"""
import argparse
import io
import json
import os
import struct
import sys

import numpy as np
from PIL import Image

# --- era-look constants (measured from the KoC2 glb_fullcolor source) ---
HAIR_BELOW_TOP = 0.154   # cut = head_top - this (2K23: 1.964 - 0.154 = 1.81)
HAIR_MESH_NAMES = ("sub00_yCS_hair", "sub01_yDefault")  # hair + scalp cap
SHOES_STEM = "shoes"
TIGHTS_STEM = "tights"
# Boot ramp stops (dark brown -> KoC2 orange -> bright orange), sRGB 0-1.
BOOT_STOPS = np.array([[0.20, 0.06, 0.02],
                       [0.69, 0.29, 0.00],
                       [1.00, 0.60, 0.22]], dtype=np.float32)
BOOT_POS = np.array([0.0, 0.5, 1.0])
BOOT_L_LO, BOOT_L_HI = 14.0, 28.0   # source boot luminance range
PANTS_SILVER = (198.0, 198.0, 205.0)
PANTS_STRIPE = (58.0, 58.0, 62.0)
JPEG_QUALITY = 88

FMT = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I", 5126: "f"}
NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}
NP = {5120: np.int8, 5121: np.uint8, 5122: np.int16, 5123: np.uint16,
      5125: np.uint32, 5126: np.float32}


# --- minimal GLB helpers (same behavior as the yobj2glb jboy helpers) ---
def read_glb(path):
    d = open(path, "rb").read()
    assert d[:4] == b"glTF", path
    jl = struct.unpack("<I", d[12:16])[0]
    gltf = json.loads(d[20:20 + jl])
    bo = 20 + jl
    bl = struct.unpack("<I", d[bo:bo + 4])[0]
    buf = bytearray(d[bo + 8:bo + 8 + bl])
    assert len(buf) == bl, "truncated BIN: %d != %d" % (len(buf), bl)
    return gltf, buf


def write_glb(path, gltf, buf):
    jb = json.dumps(gltf, separators=(",", ":")).encode()
    jb += b" " * (-len(jb) % 4)
    buf = bytes(buf)
    buf += b"\0" * (-len(buf) % 4)
    total = 12 + 8 + len(jb) + 8 + len(buf)
    with open(path, "wb") as f:
        f.write(b"glTF" + struct.pack("<II", 2, total))
        f.write(struct.pack("<II", len(jb), 0x4E4F534A) + jb)
        f.write(struct.pack("<II", len(buf), 0x004E4942) + buf)


def bv_bytes(gltf, buf, bvi):
    bv = gltf["bufferViews"][bvi]
    off = bv.get("byteOffset", 0)
    return bytes(buf[off:off + bv["byteLength"]])


def acc_bytes(gltf, buf, ai):
    a = gltf["accessors"][ai]
    bv = gltf["bufferViews"][a["bufferView"]]
    assert "byteStride" not in bv, "strided accessor not supported"
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"] * NC[a["type"]] * struct.calcsize(FMT[a["componentType"]])
    return bytes(buf[off:off + n])


def append_data(gltf, buf, data):
    off = len(buf)
    buf.extend(data)
    buf.extend(b"\0" * (-len(buf) % 4))
    gltf["bufferViews"].append(
        {"buffer": 0, "byteOffset": off, "byteLength": len(data)})
    return len(gltf["bufferViews"]) - 1


def append_accessor(gltf, buf, data, component_type, count, acc_type,
                    target=None, mn=None, mx=None):
    bvi = append_data(gltf, buf, data)
    a = {"bufferView": bvi, "componentType": component_type,
         "count": count, "type": acc_type}
    if target is not None:
        a["target"] = target
    if mn is not None:
        a["min"] = mn
        a["max"] = mx
    gltf["accessors"].append(a)
    return len(gltf["accessors"]) - 1


def acc_array(gltf, buf, ai):
    a = gltf["accessors"][ai]
    raw = acc_bytes(gltf, buf, ai)
    return np.frombuffer(raw, dtype=NP[a["componentType"]]).reshape(
        a["count"], NC[a["type"]])


# --- the three transfer steps ---
def head_top_y(gltf, buf):
    """Max Y over every mesh POSITION — the top of the head in bind pose."""
    top = -1e9
    for mesh in gltf.get("meshes", []):
        for prim in mesh["primitives"]:
            pos = acc_array(gltf, buf, prim["attributes"]["POSITION"])
            top = max(top, float(pos[:, 1].max()))
    return top


def recolor_shoes(im):
    """Near-black boots (L 14-28) -> KoC2 burnt-orange ramp."""
    a = np.asarray(im.convert("RGB")).astype(np.float32)
    L = 0.299 * a[:, :, 0] + 0.587 * a[:, :, 1] + 0.114 * a[:, :, 2]
    t = np.clip((L - BOOT_L_LO) / (BOOT_L_HI - BOOT_L_LO), 0.0, 1.0)
    out = np.zeros_like(a)
    for c in range(3):
        out[:, :, c] = np.interp(t, BOOT_POS, BOOT_STOPS[:, c]) * 255.0
    return Image.fromarray(out.astype(np.uint8), "RGB")


def recolor_tights(im):
    """Flat black + red stripes -> flat silver + charcoal stripes."""
    a = np.asarray(im.convert("RGB")).astype(np.float32)
    red = (a[:, :, 0] > a[:, :, 1] + 40) & (a[:, :, 0] > a[:, :, 2] + 40)
    out = np.zeros_like(a)
    out[:, :] = PANTS_SILVER
    out[red] = PANTS_STRIPE
    return Image.fromarray(out.astype(np.uint8), "RGB")


def to_jpeg(im):
    out = io.BytesIO()
    im.save(out, "JPEG", quality=JPEG_QUALITY, optimize=True)
    return out.getvalue()


def replace_image(gltf, buf, img_idx, new_jpeg_bytes):
    off = len(buf)
    buf += new_jpeg_bytes
    buf += b"\0" * (-len(buf) % 4)
    gltf["bufferViews"].append(
        {"buffer": 0, "byteOffset": off,
         "byteLength": len(new_jpeg_bytes)})
    gltf["images"][img_idx]["bufferView"] = len(gltf["bufferViews"]) - 1
    gltf["images"][img_idx]["mimeType"] = "image/jpeg"


def trim_mesh(gltf, buf, mesh_idx, cut_y):
    """Delete verts with Y < cut_y from one mesh prim; rebuild accessors."""
    mesh = gltf["meshes"][mesh_idx]
    assert len(mesh["primitives"]) == 1, \
        "%s has %d prims" % (mesh["name"], len(mesh["primitives"]))
    prim = mesh["primitives"][0]
    pos = acc_array(gltf, buf, prim["attributes"]["POSITION"])
    keep = pos[:, 1] >= cut_y
    n_old = len(pos)
    n_new = int(keep.sum())
    if n_new == 0:
        raise SystemExit("trim would delete every vert of %s (cut %.3f "
                         "above its top %.3f?)"
                         % (mesh["name"], cut_y, pos[:, 1].max()))
    remap = np.full(n_old, -1, dtype=np.int64)
    remap[np.where(keep)[0]] = np.arange(n_new)
    idx = acc_array(gltf, buf, prim["indices"]).reshape(-1, 3)
    tri_keep = keep[idx].all(axis=1)
    new_idx = remap[idx[tri_keep]]
    print("  mesh[%d] %s: %dv -> %dv, %d tris -> %d tris"
          % (mesh_idx, mesh["name"], n_old, n_new, len(idx), len(new_idx)))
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


def find_mesh(gltf, name):
    for i, m in enumerate(gltf.get("meshes", [])):
        if m.get("name") == name:
            return i
    return None


def main():
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("input", help="source Nakamura GLB (bind pose)")
    ap.add_argument("output", nargs="?", help="output era GLB")
    ap.add_argument("--list", action="store_true",
                    help="list mesh + image names in the input and exit")
    ap.add_argument("--hair-mesh", action="append", default=None,
                    help="hair/scalp-cap mesh name to trim (repeatable; "
                         "default: sub00_yCS_hair, sub01_yDefault)")
    ap.add_argument("--cut-below-top", type=float, default=HAIR_BELOW_TOP,
                    help="hair cut = head_top - this (default %.3f)"
                         % HAIR_BELOW_TOP)
    ap.add_argument("--cut-y", type=float, default=None,
                    help="absolute hair cut Y (overrides --cut-below-top)")
    ap.add_argument("--shoes", default=SHOES_STEM,
                    help="boots image stem (default: shoes)")
    ap.add_argument("--tights", default=TIGHTS_STEM,
                    help="tights image stem (default: tights)")
    ap.add_argument("--no-trim", action="store_true",
                    help="skip the hair trim")
    ap.add_argument("--no-recolor", action="store_true",
                    help="skip the boot/pants recolors")
    ap.add_argument("--dry-run", action="store_true",
                    help="report what would be done, write nothing")
    args = ap.parse_args()

    gltf, buf = read_glb(args.input)
    buf = bytearray(buf)

    if args.list:
        print("meshes:")
        for i, m in enumerate(gltf.get("meshes", [])):
            print("  [%d] %s (%d prims)"
                  % (i, m.get("name"), len(m["primitives"])))
        print("images:")
        for i, im in enumerate(gltf.get("images", [])):
            print("  [%d] %s (%s)"
                  % (i, im.get("name"), im.get("mimeType")))
        print("head top Y: %.3f" % head_top_y(gltf, buf))
        return 0

    if not args.output:
        ap.error("output is required unless --list")
    hair_names = args.hair_mesh or list(HAIR_MESH_NAMES)

    # --- resolve + validate everything BEFORE writing anything ---
    top = head_top_y(gltf, buf)
    # Round to 3 decimals: 1.964 - 0.154 in binary float is a hair above
    # 1.81, which wrongly drops the vertex sitting exactly at Y=1.81
    # (repro run: 2686v vs the shipped 2687v). Rounding makes the cut
    # land on the intended boundary on every model.
    cut_y = args.cut_y if args.cut_y is not None \
        else round(top - args.cut_below_top, 3)
    print("head top Y: %.3f, hair cut Y: %.3f" % (top, cut_y))
    hair_idx = []
    if not args.no_trim:
        for name in hair_names:
            i = find_mesh(gltf, name)
            if i is None:
                print("ERROR: no mesh named %r (use --list, then "
                      "--hair-mesh)" % name, file=sys.stderr)
                return 2
            hair_idx.append(i)
    img_by_name = {im.get("name"): i
                   for i, im in enumerate(gltf.get("images", []))}
    recolors = []
    if not args.no_recolor:
        for stem, fn in ((args.shoes, recolor_shoes),
                         (args.tights, recolor_tights)):
            if stem not in img_by_name:
                print("ERROR: no image named %r (use --list, then "
                      "--shoes/--tights)" % stem, file=sys.stderr)
                return 2
            recolors.append((stem, fn, img_by_name[stem]))
    if args.dry_run:
        print("dry run: would trim %s at Y=%.3f and recolor %s"
              % (hair_names if hair_idx else "nothing", cut_y,
                 [s for s, _, _ in recolors] or "nothing"))
        return 0

    for stem, fn, ii in recolors:
        raw = bv_bytes(gltf, buf, gltf["images"][ii]["bufferView"])
        im = Image.open(io.BytesIO(raw))
        new = to_jpeg(fn(im))
        replace_image(gltf, buf, ii, new)
        print("  image %s: %d B -> %d B recolored" % (stem, len(raw), len(new)))
    for i in hair_idx:
        trim_mesh(gltf, buf, i, cut_y)
    gltf["buffers"][0]["byteLength"] = len(buf)
    os.makedirs(os.path.dirname(os.path.abspath(args.output)), exist_ok=True)
    write_glb(args.output, gltf, buf)
    print("  -> %s (%s B)" % (args.output, format(
        os.path.getsize(args.output), ",")))
    return 0


if __name__ == "__main__":
    sys.exit(main())
