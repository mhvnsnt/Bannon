#!/usr/bin/env python3
"""Hem Kawada's tights into shorts (Batch A, 2026-11-22).

Diagnosis (rasterizer verdict map + signed distances on the v2 GLB):
  * The v2 push-out FIXED the shorts (y>0.95: tights in front everywhere).
  * The leg tubes (y<0.95) are half-in/half-out of the stockier body:
    58.5% of tube verts are inside the skin (min -26mm), the front-centre
    of each thigh shows bare skin while the outer sides poke out black.
    A push-out would need 26mm+ (baggy, and would break the kneepad/boot
    fit); the patchy half-in state is the defect, so the tubes go.
  * The yellow side panels live at y 0.81-1.21 (p5 1.00); a hem at
    y=0.95 keeps all but 2 yellow triangles. The result is the coherent
    later-career Kawada shorts look (bare shins + kneepads + yellow boots).

Cut: delete tights triangles with centroid y < 0.95, then reindex to
drop unreferenced vertices (all vertex attributes rewritten packed).
Run on BOTH the merged GLB and the converted-textured copy.
"""
import json
import os
import struct

import numpy as np

WORK = os.path.dirname(os.path.abspath(__file__))
CUT_Y = 0.95


def read_glb(path):
    d = open(path, "rb").read()
    assert d[:4] == b"glTF", path
    jl = struct.unpack_from("<I", d, 12)[0]
    gltf = json.loads(d[20:20 + jl])
    bo = 20 + jl
    bl = struct.unpack_from("<I", d, bo)[0]
    return gltf, bytearray(d[bo + 8:bo + 8 + bl])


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


def acc_bytes(gltf, buf, ai):
    a = gltf["accessors"][ai]
    bv = gltf["bufferViews"][a["bufferView"]]
    assert "byteStride" not in bv, "interleaved bufferView, abort"
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    fmt = {5126: "f4", 5123: "u2", 5125: "u4", 5121: "u1",
           5120: "i1", 5122: "i2"}[a["componentType"]]
    nc = {"VEC3": 3, "VEC2": 2, "VEC4": 4, "SCALAR": 1, "MAT4": 16}[
        a["type"]]
    arr = np.frombuffer(bytes(buf), dtype=fmt, count=a["count"] * nc,
                        offset=off).reshape(-1, nc).copy()
    return a, bv, off, arr


def cut(path):
    gltf, buf = read_glb(path)
    tights_mi = None
    for mi, m in enumerate(gltf["meshes"]):
        p = m["primitives"][0]
        nv = gltf["accessors"][p["attributes"]["POSITION"]]["count"]
        if m["name"] == "sub00_yCS_gear" and nv == 3284:
            tights_mi = mi
    assert tights_mi is not None, "tights mesh not found"
    prim = gltf["meshes"][tights_mi]["primitives"][0]
    _, _, _, pos = acc_bytes(gltf, buf, prim["attributes"]["POSITION"])
    _, _, _, idx = acc_bytes(gltf, buf, prim["indices"])
    idx = idx.reshape(-1, 3)
    tri = pos[idx.astype(np.int64)]
    tc = tri.mean(axis=1)
    keep = tc[:, 1] >= CUT_Y
    kept_idx = idx[keep]
    used = np.unique(kept_idx)
    remap = np.full(len(pos), -1, dtype=np.int64)
    remap[used] = np.arange(len(used))
    new_idx = remap[kept_idx]
    # rewrite every vertex attribute packed (kept verts only)
    for attr, ai in list(prim["attributes"].items()):
        a, bv, off, arr = acc_bytes(gltf, buf, ai)
        new = arr[used]
        b = new.tobytes()
        buf[off:off + len(b)] = b
        a["count"] = len(used)
        bv["byteLength"] = len(b)
        if attr == "POSITION":
            a["min"] = [float(v) for v in new.min(axis=0)]
            a["max"] = [float(v) for v in new.max(axis=0)]
    # rewrite indices packed
    a, bv, off, _ = acc_bytes(gltf, buf, prim["indices"])
    new_flat = new_idx.reshape(-1).astype("<u2")
    assert new_flat.max() < 65536
    b = new_flat.tobytes()
    buf[off:off + len(b)] = b
    a["count"] = len(new_flat)
    bv["byteLength"] = len(b)
    write_glb(path, gltf, buf)
    print(f"{path}: kept {keep.sum()}/{len(idx)} tris, "
          f"{len(used)}/{len(pos)} verts "
          f"(removed {len(idx) - keep.sum()} tube tris, "
          f"{len(pos) - len(used)} verts)")


if __name__ == "__main__":
    cut(os.path.join(WORK, "jboy", "kawada-merged",
                     "machine_tiger_kawada.glb"))
    cut(os.path.join(WORK, "converted-textured",
                     "machine_tiger_kawada.glb"))
    print("tights hem cut done")
