#!/usr/bin/env python3
"""Triangle-soup comparison, quantization-scheme aware (v2).

ORIG Tripo files: POSITION int16 normalized -> decoded = raw/32767.
gltfpack -cc output: POSITION uint16 NOT normalized, decode baked into
the mesh node's TRS: decoded = raw * scale + translation (uniform
scale 2/16383, translation = decoded min corner).

Compares decoded corner positions + raw WEIGHTS_0/JOINTS_0 per corner.
Usage: compare_soup2.py <orig.glb> <fixed_redecomp.glb>
"""
import json
import struct
import sys

import numpy as np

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
        raw = np.frombuffer(blob, dtype=dt, count=count * ncomp,
                            offset=base).reshape(count, ncomp).copy()
    else:
        # vectorized strided read via stride tricks
        total = base + (count - 1) * stride + ncomp * size
        buf = np.frombuffer(blob, dtype=np.uint8, count=total - base,
                            offset=base)
        arr = np.lib.stride_tricks.as_strided(
            buf, shape=(count, stride),
            strides=(stride, 1))[:, :ncomp * size]
        raw = arr.view(dt).reshape(count, ncomp).copy()
    return raw, a


def decode_pos(js, blob, prim):
    """Decode POSITION to meters, honoring each file's scheme."""
    raw, a = read_acc(js, blob, prim["attributes"]["POSITION"])
    if a["componentType"] == 5126:  # float
        return raw.astype(np.float64), "float"
    if a.get("normalized"):
        maxint = {"b": 127, "B": 255, "h": 32767, "H": 65535}[
            CTYPE[a["componentType"]][0]]
        return raw.astype(np.float64) / maxint, "normalized-int"
    # gltfpack uint16 scheme: decode via mesh node TRS
    mesh_node = next(n for n in js["nodes"] if n.get("mesh") == 0)
    assert "rotation" not in mesh_node, "mesh node has rotation!"
    t = np.array(mesh_node.get("translation", [0, 0, 0]), dtype=np.float64)
    s = np.array(mesh_node.get("scale", [1, 1, 1]), dtype=np.float64)
    assert np.allclose(s, s[0]), f"non-uniform node scale {s}"
    return raw.astype(np.float64) * s + t, f"uint16 x node TRS (s={s[0]:.8f})"


def soup(path):
    js, blob = read_glb(path)
    prim = js["meshes"][0]["primitives"][0]
    idx, _ = read_acc(js, blob, prim["indices"])
    tris = idx.reshape(-1).reshape(-1, 3)
    pos, scheme = decode_pos(js, blob, prim)
    w, _ = read_acc(js, blob, prim["attributes"]["WEIGHTS_0"])
    j, _ = read_acc(js, blob, prim["attributes"]["JOINTS_0"])
    P = pos[tris]
    W = w[tris]
    J = j[tris]
    cidx = np.argsort(P[:, :, 0] * 1e9 + P[:, :, 1] * 1e4 + P[:, :, 2],
                      axis=1)
    P = np.take_along_axis(P, cidx[:, :, None], axis=1)
    W = np.take_along_axis(W, cidx[:, :, None], axis=1)
    J = np.take_along_axis(J, cidx[:, :, None], axis=1)
    flat = P.reshape(len(P), 9)
    tord = np.lexsort([flat[:, i] for i in range(8, -1, -1)])
    return P[tord], W[tord], J[tord], len(pos), len(tris), scheme


def main():
    P1, W1, J1, n1, t1, s1 = soup(sys.argv[1])
    P2, W2, J2, n2, t2, s2 = soup(sys.argv[2])
    print(f"decode: orig={s1}  fixed={s2}")
    print(f"verts: orig {n1}  fixed {n2}  (delta {n2 - n1})")
    print(f"tris:  orig {t1}  fixed {t2}")
    assert t1 == t2, "triangle count changed!"
    d = np.abs(P1 - P2)
    print(f"POSITION soup: max|d| = {d.max() * 1000:.4f} mm  "
          f"mean|d| = {d.mean() * 1000:.5f} mm")
    print(f"  corners moved >0: {(d.max(axis=2) > 0).mean() * 100:.2f}%  "
          f">0.1mm: {(d.max(axis=2) > 0.0001).mean() * 100:.3f}%  "
          f">0.5mm: {(d.max(axis=2) > 0.0005).mean() * 100:.4f}%")
    print(f"WEIGHTS_0 soup identical: {np.array_equal(W1, W2)}")
    if not np.array_equal(W1, W2):
        print(f"  max|d| = {np.abs(W1.astype(int) - W2.astype(int)).max()}  "
              f"corners differing: {(W1 != W2).any(axis=2).mean() * 100:.3f}%")
    print(f"JOINTS_0 soup identical: {np.array_equal(J1, J2)}")
    if not np.array_equal(J1, J2):
        print(f"  corners differing: {(J1 != J2).any(axis=2).mean() * 100:.3f}%")


if __name__ == "__main__":
    main()
