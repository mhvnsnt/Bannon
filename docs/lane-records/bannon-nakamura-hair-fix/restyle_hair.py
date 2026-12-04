#!/usr/bin/env python3
"""restyle_hair.py — give the NOAH Nakamura hair the 2004 look: mirror
the long side lock across the head so BOTH sides have long shaggy hair
(no shaved side), matching Mars's reference photo
(~/workspace/user/files/1000185876_19_kvby.png).

Why mirror, not the KoC2 graft: the KoC2 Nakamura hair is a 42-tri cap
(prim 17, 68 verts) — far too crude next to the NOAH head. The NOAH
hair mesh itself is high-res (6,973 verts, 8,142 tris) and already has
the right shaggy swept lock — it just only exists on the X<0 side (the
X>=0 side is bare scalp at the side; its hair is all at the back,
Z < -0.04). Mirroring the side+front lock covers the shaved side with
the same quality, same texture, same skinning space.

Selection (two bands — v6 fixes a bare strip the v5 mirror left at
the upper temple on the mirrored side):
- lower band: centroid X < -0.02, Y < 1.88, Z > -0.08;
- upper band: centroid X < -0.06 (side only, NOT the crown top —
  the crown already spans both sides and mirroring it would double
  it up and z-fight), 1.88 <= Y < 1.93, Z > -0.08.
Z > -0.08 in both bands (side + front only — the back already has
hair on both sides).

Mirrored verts: X -> -X (x1.03 outward flare), Y shortened 3% toward
the crown line (breaks perfect symmetry), +/-1.5mm seeded jitter,
normals mirrored + renormalized, winding reversed, UVs kept,
skinning re-weighted to J_Hair (skin-joint 207) 100% — the original
lock's Hair_bXX chains live on the X<0 side, so the mirrored lock
rides the head joint rigidly instead of following the wrong-side
chains. At bind pose this reproduces the authored positions exactly;
in animation the lock follows the head.

Usage:
  python3 restyle_hair.py [input.glb] [output.glb]
Defaults: swap noah_base.glb -> noah_base_hairfix.glb (this dir).
"""
import json
import os
import struct
import sys

import numpy as np

FMT = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I", 5126: "f"}
NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}
NP = {5120: np.int8, 5121: np.uint8, 5122: np.int16, 5123: np.uint16,
      5125: np.uint32, 5126: np.float32}

HERE = os.path.dirname(os.path.abspath(__file__))
SWAP = os.path.expanduser("~/workspace/bannon-nakamura-noah-swap")
DEFAULT_IN = os.path.join(SWAP, "noah_base.glb")
DEFAULT_OUT = os.path.join(HERE, "noah_base_hairfix.glb")

J_HAIR = 207          # skin-joint index of J_Hair (child of J_Head)
CROWN_Y = 1.88        # lower band top (crown spans both sides above this)
CROWN_TOP_Y = 1.93    # upper band top (side hair just under the crown edge)
SIDE_X = -0.02        # lower band: centroid X below this (long side)
SIDE_X_UP = -0.06     # upper band: centroid X below this (side only)
BACK_Z = -0.08        # mirror selection: centroid Z above this (not the back)
SHORTEN = 0.03        # mirrored lock Y shortened 3% toward the crown line
FLARE = 1.03          # mirrored lock pushed 3% outward from the midline
JITTER = 0.0015       # +/- jitter on mirrored verts (seeded, per-vert)


def read_glb(path):
    d = open(path, "rb").read()
    assert d[:4] == b"glTF", path
    jl = struct.unpack("<I", d[12:16])[0]
    gltf = json.loads(d[20:20 + jl])
    bo = 20 + jl
    bl = struct.unpack("<I", d[bo:bo + 4])[0]
    buf = bytearray(d[bo + 8:bo + 8 + bl])
    assert len(buf) == bl, "truncated BIN"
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


def append_accessor(gltf, buf, data, component_type, count, acc_type,
                    target=None, mn=None, mx=None):
    off = len(buf)
    buf.extend(data)
    buf.extend(b"\0" * (-len(buf) % 4))
    gltf["bufferViews"].append(
        {"buffer": 0, "byteOffset": off, "byteLength": len(data)})
    bvi = len(gltf["bufferViews"]) - 1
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
    bv = gltf["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"] * NC[a["type"]] * struct.calcsize(FMT[a["componentType"]])
    raw = bytes(buf[off:off + n])
    return np.frombuffer(raw, dtype=NP[a["componentType"]]).reshape(
        a["count"], NC[a["type"]])


def main():
    src = sys.argv[1] if len(sys.argv) > 1 else DEFAULT_IN
    dst = sys.argv[2] if len(sys.argv) > 2 else DEFAULT_OUT
    gltf, buf = read_glb(src)
    buf = bytearray(buf)

    hair = next(m for m in gltf["meshes"] if m["name"] == "M_Hair")
    assert len(hair["primitives"]) == 1, "M_Hair has %d prims" % len(
        hair["primitives"])
    prim = hair["primitives"][0]
    attrs = prim["attributes"]
    pos = acc_array(gltf, buf, attrs["POSITION"]).astype(np.float64)
    nrm = acc_array(gltf, buf, attrs["NORMAL"]).astype(np.float64)
    uv = acc_array(gltf, buf, attrs["TEXCOORD_0"])
    j0 = acc_array(gltf, buf, attrs["JOINTS_0"])
    w0 = acc_array(gltf, buf, attrs["WEIGHTS_0"])
    idx = acc_array(gltf, buf, prim["indices"]).reshape(-1, 3).astype(np.int64)
    n_old = len(pos)
    print("M_Hair: %d verts, %d tris" % (n_old, len(idx)))

    # sanity: J_Hair is skin-joint 207
    jnames = [gltf["nodes"][j].get("name")
              for j in gltf["skins"][0]["joints"]]
    assert jnames[J_HAIR] == "J_Hair", jnames[J_HAIR]

    cen = pos[idx].mean(axis=1)
    lower = (cen[:, 0] < SIDE_X) & (cen[:, 1] < CROWN_Y) \
        & (cen[:, 2] > BACK_Z)
    upper = (cen[:, 0] < SIDE_X_UP) & (cen[:, 1] >= CROWN_Y) \
        & (cen[:, 1] < CROWN_TOP_Y) & (cen[:, 2] > BACK_Z)
    sel = lower | upper
    sel_tris = idx[sel]
    used = np.unique(sel_tris)
    print("mirror selection: %d tris, %d verts (of %d tris)"
          % (len(sel_tris), len(used), len(idx)))
    print("  selected Y %.3f..%.3f X %.3f..%.3f Z %.3f..%.3f" % (
        pos[used, 1].min(), pos[used, 1].max(), pos[used, 0].min(),
        pos[used, 0].max(), pos[used, 2].min(), pos[used, 2].max()))

    # mirror map: old vert -> new vert index (deduped)
    remap = {}
    new_pos, new_nrm, new_uv, new_j0, new_w0 = [], [], [], [], []
    rng = np.random.default_rng(20261122)
    jtype = NP[gltf["accessors"][attrs["JOINTS_0"]]["componentType"]]
    for v in used:
        x, y, z = pos[v]
        nx = -x * FLARE
        ny = y + max(CROWN_Y - y, 0.0) * SHORTEN
        nz = z
        j = rng.uniform(-JITTER, JITTER, size=3)
        new_pos.append([nx + j[0], ny + j[1], nz + j[2]])
        n = np.array([-nrm[v, 0], nrm[v, 1], nrm[v, 2]])
        n /= max(np.linalg.norm(n), 1e-12)
        new_nrm.append(n)
        new_uv.append(uv[v])
        jj = np.zeros(4, dtype=jtype)
        jj[0] = J_HAIR
        new_j0.append(jj)
        new_w0.append(np.array([1.0, 0.0, 0.0, 0.0], dtype=np.float32))
        remap[int(v)] = n_old + len(new_pos) - 1

    new_pos = np.array(new_pos, dtype=np.float32)
    new_nrm = np.array(new_nrm, dtype=np.float32)
    new_uv = np.array(new_uv)
    new_j0 = np.array(new_j0)
    new_w0 = np.array(new_w0, dtype=np.float32)
    # mirrored triangles, winding reversed (mirror flips facing)
    mir_idx = np.array([[remap[int(a)], remap[int(c)], remap[int(b)]]
                        for a, b, c in sel_tris], dtype=np.int64)

    all_pos = np.concatenate([pos.astype(np.float32), new_pos])
    all_nrm = np.concatenate([nrm.astype(np.float32), new_nrm])
    all_uv = np.concatenate([uv, new_uv])
    all_j0 = np.concatenate([j0, new_j0])
    all_w0 = np.concatenate([w0.astype(np.float32), new_w0])
    all_idx = np.concatenate([idx, mir_idx]).astype(np.uint16)
    assert all_idx.max() < 65536, "vert count exceeds uint16"

    print("new M_Hair: %d verts (+%d), %d tris (+%d)"
          % (len(all_pos), len(new_pos), len(all_idx), len(mir_idx)))
    print("  new bounds X %.3f..%.3f Y %.3f..%.3f Z %.3f..%.3f" % (
        all_pos[:, 0].min(), all_pos[:, 0].max(), all_pos[:, 1].min(),
        all_pos[:, 1].max(), all_pos[:, 2].min(), all_pos[:, 2].max()))

    def replace(attr, arr, mn=None, mx=None):
        a = gltf["accessors"][attrs[attr]]
        nai = append_accessor(gltf, buf, np.ascontiguousarray(arr).tobytes(),
                              a["componentType"], len(arr), a["type"],
                              target=a.get("target"), mn=mn, mx=mx)
        attrs[attr] = nai

    replace("POSITION", all_pos,
            all_pos.min(axis=0).tolist(), all_pos.max(axis=0).tolist())
    replace("NORMAL", all_nrm)
    replace("TEXCOORD_0", all_uv)
    replace("JOINTS_0", all_j0)
    replace("WEIGHTS_0", all_w0)
    ia = gltf["accessors"][prim["indices"]]
    nai = append_accessor(gltf, buf, all_idx.tobytes(), 5123,
                          len(all_idx) * 3, "SCALAR",
                          target=ia.get("target"))
    prim["indices"] = nai

    gltf["buffers"][0]["byteLength"] = len(buf)
    write_glb(dst, gltf, buf)
    print("  -> %s (%s B)" % (dst, format(os.path.getsize(dst), ",")))
    return 0


if __name__ == "__main__":
    sys.exit(main())
