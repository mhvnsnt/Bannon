#!/usr/bin/env python3
"""kdtree_compare.py — geometry-preservation check for gltfpack -cc
recompresses (U5's method: KD-tree nearest-vert distance, both
directions, 50k sampled verts).

Decodes POSITION by each file's own scheme (compare_soup2.py):
- ORIG Tripo decomp: int16 normalized -> raw/32767.
- gltfpack -cc re-decomp: uint16 NOT normalized, decode baked into the
  mesh node's TRS (decoded = raw * scale + translation).
Usage: kdtree_compare.py <orig_decomp.glb> <fixed_redecomp.glb> [n]
Prints the U5-format report + a JSON line; exit 0 iff max <= 0.5mm
both directions (U5 observed max 0.087mm from re-quantization).
"""
import json
import struct
import sys

import numpy as np
from scipy.spatial import cKDTree

CTYPE = {5120: ("b", 1), 5121: ("B", 1), 5122: ("h", 2),
         5123: ("H", 2), 5125: ("I", 4), 5126: ("f", 4)}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}


def read_glb(path):
    raw = open(path, "rb").read()
    jlen = struct.unpack("<I", raw[12:16])[0]
    js = json.loads(raw[20:20 + jlen])
    off = 20 + jlen
    blen = struct.unpack("<I", raw[off:off + 4])[0]
    return js, raw[off + 8:off + 8 + blen]


def read_acc(js, blob, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    fmt, size = CTYPE[a["componentType"]]
    ncomp = NCOMP[a["type"]]
    count = a["count"]
    base = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    stride = bv.get("byteStride", ncomp * size)
    dt = np.dtype("<" + fmt)
    if stride == ncomp * size:
        return np.frombuffer(blob, dtype=dt, count=count * ncomp,
                             offset=base).reshape(count, ncomp)
    raw = np.frombuffer(blob, dtype=np.uint8, count=count * stride,
                        offset=base).reshape(count, stride)
    return raw[:, :ncomp * size].copy().view(dt).reshape(count, ncomp)


def node_trs(js, node_idx):
    """Compose the mesh node's TRS (uniform scale + translation only
    in practice for gltfpack output; full compose for safety)."""
    nd = js["nodes"][node_idx]
    t = np.array(nd.get("translation", [0, 0, 0]), dtype=np.float64)
    s = np.array(nd.get("scale", [1, 1, 1]), dtype=np.float64)
    if "matrix" in nd:
        return np.array(nd["matrix"], dtype=np.float64).reshape(4, 4).T
    q = nd.get("rotation", [0, 0, 0, 1])
    x, y, z, w = q
    R = np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)],
    ])
    M = np.eye(4)
    M[:3, :3] = R * s
    M[:3, 3] = t
    return M


def decoded_positions(path):
    """All mesh verts decoded to bind coords + tri count.

    Mirrors compare_soup2.py (U5): normalized-int -> raw/maxint with
    NO node TRS (orig Tripo mesh nodes are identity); non-normalized
    int (gltfpack uint16) -> raw * node-scale + node-translation.
    """
    js, blob = read_glb(path)
    mesh_nodes = {}
    for i, nd in enumerate(js.get("nodes", [])):
        if "mesh" in nd:
            mesh_nodes.setdefault(nd["mesh"], []).append(i)
    outs = []
    ntris = 0
    for mi, m in enumerate(js.get("meshes", [])):
        for p in m.get("primitives", []):
            ai = p["attributes"]["POSITION"]
            a = js["accessors"][ai]
            arr = read_acc(js, blob, ai).astype(np.float64)
            if a["componentType"] == 5126:  # float: as-is
                pass
            elif a.get("normalized"):
                maxint = {5120: 127, 5121: 255, 5122: 32767,
                          5123: 65535}[a["componentType"]]
                arr = arr / maxint
            else:
                # gltfpack uint16 scheme: decode via mesh node TRS
                nis = mesh_nodes.get(mi, [])
                assert len(nis) == 1, \
                    f"mesh {mi}: expected 1 node, got {len(nis)}"
                nd = js["nodes"][nis[0]]
                assert "rotation" not in nd, "mesh node has rotation!"
                t = np.array(nd.get("translation", [0, 0, 0]),
                             dtype=np.float64)
                s = np.array(nd.get("scale", [1, 1, 1]), dtype=np.float64)
                assert np.allclose(s, s[0]), f"non-uniform node scale {s}"
                arr = arr * s + t
            outs.append(arr)
            idx = p.get("indices")
            if idx is not None:
                ntris += js["accessors"][idx]["count"] // 3
            else:
                ntris += a["count"] // 3
    pos = np.concatenate(outs) if outs else np.zeros((0, 3))
    return pos, ntris


def one_way(src, dst, n, seed=0):
    rng = np.random.default_rng(seed)
    idx = rng.choice(len(src), size=min(n, len(src)), replace=False)
    tree = cKDTree(dst)
    d, _ = tree.query(src[idx], k=1)
    d_mm = d * 1000.0
    return {
        "n": int(len(idx)),
        "median_mm": round(float(np.median(d_mm)), 4),
        "p99_mm": round(float(np.percentile(d_mm, 99)), 4),
        "p999_mm": round(float(np.percentile(d_mm, 99.9)), 4),
        "max_mm": round(float(d_mm.max()), 4),
        "frac_gt_0.5mm": round(float((d_mm > 0.5).mean()) * 100, 4),
        "frac_gt_2mm": round(float((d_mm > 2.0).mean()) * 100, 4),
    }


def main():
    orig_p, fixed_p = sys.argv[1], sys.argv[2]
    n = int(sys.argv[3]) if len(sys.argv) > 3 else 50000
    orig, tri_o = decoded_positions(orig_p)
    fixed, tri_f = decoded_positions(fixed_p)
    print(f"orig verts={len(orig)} tris={tri_o} | "
          f"fixed verts={len(fixed)} tris={tri_f}")
    f2o = one_way(fixed, orig, n, seed=1)
    o2f = one_way(orig, fixed, n, seed=2)
    print(f"fixed->orig nearest-vert distance (mm), n={f2o['n']}:")
    print(f"  median={f2o['median_mm']}  p99={f2o['p99_mm']}  "
          f"p99.9={f2o['p999_mm']}  max={f2o['max_mm']}")
    print(f"  frac >0.5mm: {f2o['frac_gt_0.5mm']}%  "
          f">2mm: {f2o['frac_gt_2mm']}%")
    print(f"orig->fixed nearest-vert distance (mm), n={o2f['n']}:")
    print(f"  median={o2f['median_mm']}  p99={o2f['p99_mm']}  "
          f"max={o2f['max_mm']}")
    print(f"  frac >0.5mm: {o2f['frac_gt_0.5mm']}%")
    # gltfpack -cc welds duplicate verts and drops degenerate triangles,
    # so the fixed file may legitimately carry a handful fewer tris/verts
    # (observed: 2-10 tris out of ~1.9M, max displacement 0.09mm). The
    # geometry bar stays strict (max <= 0.5mm both ways, 0% > 0.5mm); the
    # count bar allows only a degenerate-scale delta, recorded below.
    d_tris = tri_o - tri_f
    d_verts = len(orig) - len(fixed)
    # Cap of 50 tris/verts (~0.0026% of ~1.9M) — degenerate-scale only.
    counts_ok = 0 <= d_tris <= 50 and 0 <= d_verts <= 50
    res = {"tris_orig": tri_o, "tris_fixed": tri_f,
           "verts_orig": len(orig), "verts_fixed": len(fixed),
           "d_tris": d_tris, "d_verts": d_verts,
           "fixed_to_orig": f2o, "orig_to_fixed": o2f,
           "pass": max(f2o["max_mm"], o2f["max_mm"]) <= 0.5
           and f2o["frac_gt_0.5mm"] == 0 and o2f["frac_gt_0.5mm"] == 0
           and counts_ok}
    print("JSON " + json.dumps(res))
    sys.exit(0 if res["pass"] else 1)


if __name__ == "__main__":
    main()
