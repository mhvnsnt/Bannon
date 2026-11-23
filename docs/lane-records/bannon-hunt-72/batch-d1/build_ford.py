#!/usr/bin/env python3
"""JOHN_FORD — Cena variant build on donors/john_cena_snme.glb.

- Remove the cap + towel + short-crew-cut hair variants (detach their nodes
  from the scene graph; mesh data stays as orphans, no index remap risk).
  Keep M_Hair (the fuller/longer hair) as the grown-out crew cut.
- Paint stubble on the head texture: per-vertex stubble weights on M_Head
  (chin/jaw band below the mouth, front of the head only), transferred to
  texels by nearest-UV lookup, darkening with seeded noise. Re-encode the
  head image as JPEG and append it to the GLB (new bufferView; the old
  image bytes stay orphaned).
- Marine-era gear = the SNME jorts + tee + pads (kept as-is).

Output: converted-textured/john_ford_default.glb
"""
import io
import json
import struct
import sys

import numpy as np
from PIL import Image
from scipy.spatial import cKDTree

WORK = "/home/hatch/workspace/bannon-hunt-72/batch-d1"
SRC = f"{WORK}/donors/john_cena_snme.glb"
OUT = f"{WORK}/converted-textured/john_ford_default.glb"

DETACH = {"M_Cap", "M_Towel", "M_Hair_CS", "M_Hair_CS_noHat"}

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}


def load_glb(path):
    d = open(path, "rb").read()
    ln = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(d[20:20 + ln])
    off = 20 + ln
    blen, _ = struct.unpack_from("<II", d, off)
    return js, bytearray(d[off + 8:off + 8 + blen])


def acc(js, bbin, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"]
    nc = NCOMP[a["type"]]
    return np.frombuffer(bbin, dtype=DT[a["componentType"]],
                         count=n * nc, offset=o).reshape(n, nc).copy()


def align4(n):
    return (n + 3) & ~3


def append_bytes(js, bbin, raw):
    off = align4(len(bbin))
    bbin.extend(b"\x00" * (off - len(bbin)))
    bbin.extend(raw)
    js.setdefault("bufferViews", []).append(
        {"buffer": 0, "byteOffset": off, "byteLength": len(raw)})
    return len(js["bufferViews"]) - 1


def write_glb(js, bbin, path):
    jb = json.dumps(js, separators=(",", ":")).encode("utf-8")
    jb += b" " * (align4(len(jb)) - len(jb))
    bin_pad = align4(len(bbin)) - len(bbin)
    bbin = bytes(bbin) + b"\x00" * bin_pad
    total = 12 + 8 + len(jb) + 8 + len(bbin)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(jb), 0x4E4F534A))
        f.write(jb)
        f.write(struct.pack("<II", len(bbin), 0x004E4942))
        f.write(bbin)


def mesh_pos_uv(js, bbin, name):
    m = next(x for x in js["meshes"] if x["name"] == name)
    pr = m["primitives"][0]
    pos = acc(js, bbin, pr["attributes"]["POSITION"]).astype(np.float64)
    uv = None
    if "TEXCOORD_0" in pr["attributes"]:
        uv = acc(js, bbin, pr["attributes"]["TEXCOORD_0"]).astype(np.float64)
    return pos, uv


def main():
    js, bbin = load_glb(SRC)

    # --- 1. compare the two full hairs (informational) ---
    h1, _ = mesh_pos_uv(js, bbin, "M_Hair")
    h2, _ = mesh_pos_uv(js, bbin, "M_Hair_CS_noHat")
    if h1.shape == h2.shape:
        print(f"M_Hair vs M_Hair_CS_noHat: max delta "
              f"{np.abs(h1 - h2).max() * 1000:.2f} mm")

    # --- 2. detach cap/towel/short-hair nodes ---
    mesh_by_name = {m["name"]: i for i, m in enumerate(js["meshes"])}
    detached = []
    for ni, n in enumerate(js["nodes"]):
        if n.get("mesh") is not None:
            mn = js["meshes"][n["mesh"]]["name"]
            if mn in DETACH:
                for p in js["nodes"]:
                    if "children" in p and ni in p["children"]:
                        p["children"].remove(ni)
                for sc in js.get("scenes", []):
                    if ni in sc.get("nodes", []):
                        sc["nodes"].remove(ni)
                detached.append((ni, mn))
    print(f"detached nodes: {detached}")
    remaining = [js["meshes"][n["mesh"]]["name"] for n in js["nodes"]
                 if n.get("mesh") is not None and
                 n["name"] not in () and
                 js["meshes"][n["mesh"]]["name"] not in DETACH]
    print(f"meshes still attached: {len(remaining)}")

    # --- 3. stubble weights on M_Head ---
    head_pos, head_uv = mesh_pos_uv(js, bbin, "M_Head")
    eye_pos, _ = mesh_pos_uv(js, bbin, "M_EYE")
    mouth_pos, _ = mesh_pos_uv(js, bbin, "M_MouthBag")
    head_c = head_pos.mean(axis=0)
    eye_c = eye_pos.mean(axis=0)
    mouth_y = mouth_pos[:, 1].mean()
    fwd = eye_c - head_c
    fwd[1] = 0
    fwd /= np.linalg.norm(fwd)
    print(f"head center {np.round(head_c, 3)}, forward {np.round(fwd, 3)}, "
          f"mouth y {mouth_y:.3f}, head y range "
          f"{head_pos[:, 1].min():.3f}..{head_pos[:, 1].max():.3f}")

    # vertical band: full stubble from chin up to just above the mouth,
    # fading out above the lip and below the jaw into the neck.
    y = head_pos[:, 1]
    top = mouth_y + 0.005
    bot = mouth_y - 0.105
    w_y = np.clip((top - y) / 0.025, 0.0, 1.0)  # fade above lip
    w_y *= np.clip((y - (bot - 0.02)) / 0.02, 0.0, 1.0)  # fade below jaw
    w_y = np.where(y <= top, w_y, w_y)
    w_y = np.where((y <= top) & (y >= bot), 1.0, w_y)
    # front-only: horizontal direction from head axis vs forward
    rel = head_pos - head_c
    rel[:, 1] = 0
    rn = np.linalg.norm(rel, axis=1, keepdims=True)
    rn[rn == 0] = 1.0
    front = (rel / rn) @ fwd
    w_f = np.clip((front + 0.25) / 0.45, 0.0, 1.0)  # sides included, back out
    w = w_y * w_f
    print(f"stubble verts: {(w > 0.5).sum()} full, {(w > 0).sum()} partial, "
          f"of {len(w)}")

    # --- 4. paint the head texture ---
    # The Cena GLB has no image named 'head_color': M_Head's material
    # (jm_head) uses the 'head_caruncle_color' image. Resolve via material.
    hm = next(x for x in js["meshes"] if x["name"] == "M_Head")
    hmat = js["materials"][hm["primitives"][0]["material"]]
    htex = hmat["pbrMetallicRoughness"]["baseColorTexture"]["index"]
    img_idx = js["textures"][htex]["source"]
    img = js["images"][img_idx]
    print(f"M_Head texture image: {img.get('name')} (index {img_idx})")
    bv = js["bufferViews"][img["bufferView"]]
    off = bv.get("byteOffset", 0)
    raw = bytes(bbin[off:off + bv["byteLength"]])
    tex = Image.open(io.BytesIO(raw)).convert("RGB")
    arr = np.asarray(tex).astype(np.float64)
    H, W = arr.shape[:2]
    print(f"head texture {W}x{H}, {img.get('mimeType')}")
    tree = cKDTree(head_uv)
    # paint only texels near a stubble-weighted UV
    us = np.arange(W, dtype=np.float64) / W
    vs = np.arange(H, dtype=np.float64) / H
    uu, vv = np.meshgrid(us, vs)
    pts = np.column_stack([uu.ravel(), vv.ravel()])
    dist, idx = tree.query(pts, workers=-1)
    wtex = np.where(dist < 0.012, w[idx], 0.0).reshape(H, W)
    rng = np.random.default_rng(7)
    noise = rng.uniform(0.45, 1.0, size=(H, W))
    strength = wtex * noise * 0.62
    # stubble: darken toward near-black brown, keep some skin showing
    target = np.array([28.0, 22.0, 20.0])
    for c in range(3):
        arr[:, :, c] = arr[:, :, c] * (1 - strength) + target[c] * strength
    painted = (wtex > 0.05).sum()
    print(f"painted texels: {painted} ({painted / (H * W):.2%} of texture)")
    out_im = Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8))
    buf = io.BytesIO()
    out_im.save(buf, format="JPEG", quality=90)
    new_bv = append_bytes(js, bbin, buf.getvalue())
    img["bufferView"] = new_bv
    img["mimeType"] = "image/jpeg"
    print(f"new head image: {len(buf.getvalue())} bytes -> bufferView {new_bv}")

    write_glb(js, bbin, OUT)
    print(f"wrote {OUT} ({len(open(OUT, 'rb').read())} bytes)")


if __name__ == "__main__":
    main()
