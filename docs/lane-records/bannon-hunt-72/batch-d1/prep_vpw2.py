#!/usr/bin/env python3
"""Prep a VPW2 plain GLB for the universal-rig transfer.

1. Orientation fix: Blender's OBJ->glTF roundtrip leaves the model
   standing along -Z (height on -Z, depth on Y). Rotate every POSITION
   and NORMAL by (x, y, z) -> (x, -z, y) so height is +Y, face +Z.
2. Uniform scale (about the feet, Y=0) to the reference height so the
   nearest-surface weight transfer matches (Cody ref = 1.983 m).
3. T-pose the arms: the VPW2 bind is arms-at-sides, the 2K26 universal
   rig rest is T-pose. Rotate each arm chain (upperarm/forearm/hand/
   fingers) as a rigid body about the shoulder pivot (top of the
   upperarm part) by +/-75 deg about Z, so the bind pose matches the
   skeleton rest. Without this the hands would inherit thigh weights.

Usage: python3 prep_vpw2.py <plain.glb> <out.glb> [ref_height_m]
"""
import json
import math
import struct
import sys

import numpy as np

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}

ARM_CHAINS = {
    "l": ["l_upperarm", "l_forearm", "l_hand", "l_fingers"],
    "r": ["r_upperarm", "r_forearm", "r_hand", "r_fingers"],
}


def load_glb(path):
    d = open(path, "rb").read()
    ln = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(d[20:20 + ln])
    off = 20 + ln
    blen, _ = struct.unpack_from("<II", d, off)
    return js, bytearray(d[off + 8:off + 8 + blen])


def acc_arr(js, bbin, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"]
    nc = NCOMP[a["type"]]
    return np.frombuffer(bbin, dtype=DT[a["componentType"]],
                         count=n * nc, offset=o).reshape(n, nc).copy()


def write_arr(js, bbin, idx, arr):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    arr = np.ascontiguousarray(arr, dtype=DT[a["componentType"]])
    bbin[o:o + arr.nbytes] = arr.tobytes()
    if a["componentType"] == 5126:
        a["min"] = [float(x) for x in arr.min(axis=0)]
        a["max"] = [float(x) for x in arr.max(axis=0)]


def align4(n):
    return (n + 3) & ~3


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


def rot_z(deg):
    t = math.radians(deg)
    c, s = math.cos(t), math.sin(t)
    return np.array([[c, -s, 0.0], [s, c, 0.0], [0.0, 0.0, 1.0]])


def main():
    src, out = sys.argv[1], sys.argv[2]
    ref_h = float(sys.argv[3]) if len(sys.argv) > 3 else 1.983
    js, bbin = load_glb(src)
    mats = js.get("materials", [])

    # --- 0. drop the exporter's axis-conversion node rotation.
    # Blender's glTF exporter puts a +90deg X rotation on the mesh node
    # instead of baking it into the positions. The orientation fix below
    # applies the SAME +90deg X rotation to the positions, so leaving the
    # node rotation in place double-applies it: the mesh renders lying
    # down and the skeleton (copied with identity root) poses in the
    # wrong frame, tearing the model apart (caught on Saito 2026-11-22).
    # Verify it is exactly the expected quaternion, then delete it.
    for n in js["nodes"]:
        if "mesh" in n and "rotation" in n:
            q = n["rotation"]
            exp = [0.7071068286895752, 0.0, 0.0, 0.7071068286895752]
            assert all(abs(a - b) < 1e-6 for a, b in zip(q, exp)), \
                f"unexpected mesh-node rotation {q} — refusing to guess"
            del n["rotation"]
            print(f"removed +90deg X node rotation from mesh node "
                  f"'{n.get('name')}'")

    def prim_mat(pr):
        mi = pr.get("material")
        return mats[mi].get("name") if mi is not None else None

    # --- 1. orientation fix (x, y, z) -> (x, -z, y) ---
    R = np.array([[1.0, 0.0, 0.0],
                  [0.0, 0.0, -1.0],
                  [0.0, 1.0, 0.0]])
    all_pos = []
    prim_pos = {}
    for mi, m in enumerate(js["meshes"]):
        for pi, pr in enumerate(m["primitives"]):
            p = acc_arr(js, bbin, pr["attributes"]["POSITION"]).astype(np.float64)
            p2 = p @ R.T
            write_arr(js, bbin, pr["attributes"]["POSITION"], p2.astype(np.float32))
            if "NORMAL" in pr["attributes"]:
                n = acc_arr(js, bbin, pr["attributes"]["NORMAL"]).astype(np.float64)
                write_arr(js, bbin, pr["attributes"]["NORMAL"],
                          (n @ R.T).astype(np.float32))
            prim_pos[(mi, pi)] = p2
            all_pos.append(p2)
    all_pos = np.concatenate(all_pos)
    h0 = all_pos[:, 1].max() - all_pos[:, 1].min()
    print(f"after orient fix: Y {all_pos[:,1].min():.3f}..{all_pos[:,1].max():.3f} "
          f"height {h0:.3f} m, X {all_pos[:,0].min():.3f}..{all_pos[:,0].max():.3f}, "
          f"Z {all_pos[:,2].min():.3f}..{all_pos[:,2].max():.3f}")

    # --- 2. scale to reference height (feet at Y=0) ---
    s = ref_h / h0
    print(f"scale to ref height {ref_h}: x{s:.4f}")
    for (mi, pi), p2 in prim_pos.items():
        pr = js["meshes"][mi]["primitives"][pi]
        write_arr(js, bbin, pr["attributes"]["POSITION"],
                  (p2 * s).astype(np.float32))
        prim_pos[(mi, pi)] = p2 * s
    all_pos = np.concatenate(list(prim_pos.values()))
    print(f"after scale: height {all_pos[:,1].max()-all_pos[:,1].min():.3f} m")

    # --- 3. T-pose arms ---
    by_mat = {}
    for (mi, pi), p2 in prim_pos.items():
        pr = js["meshes"][mi]["primitives"][pi]
        by_mat[prim_mat(pr)] = (mi, pi)
    for side, chain in ARM_CHAINS.items():
        up_name = f"{side}_upperarm"
        if up_name not in by_mat:
            print(f"  {side}: no {up_name} prim — skip")
            continue
        mi, pi = by_mat[up_name]
        up = prim_pos[(mi, pi)]
        top_y = np.percentile(up[:, 1], 90)
        top = up[up[:, 1] >= top_y]
        pivot = np.array([top[:, 0].mean(), up[:, 1].max(), top[:, 2].mean()])
        # swing outward: +X-side arm rotates +75deg, -X-side -75deg
        # (sign from the actual pivot side, not the l/r name)
        ang = 75.0 if pivot[0] >= 0 else -75.0
        Rz = rot_z(ang)
        print(f"  {side} arm: pivot {np.round(pivot, 3)}, rotate {ang:+.0f} deg")
        for name in chain:
            if name not in by_mat:
                print(f"    {name}: MISSING prim")
                continue
            mj, pj = by_mat[name]
            pr = js["meshes"][mj]["primitives"][pj]
            p = prim_pos[(mj, pj)]
            p3 = (p - pivot) @ Rz.T + pivot
            write_arr(js, bbin, pr["attributes"]["POSITION"], p3.astype(np.float32))
            if "NORMAL" in pr["attributes"]:
                n = acc_arr(js, bbin, pr["attributes"]["NORMAL"]).astype(np.float64)
                write_arr(js, bbin, pr["attributes"]["NORMAL"],
                          (n @ Rz.T).astype(np.float32))
            prim_pos[(mj, pj)] = p3
    all_pos = np.concatenate(list(prim_pos.values()))
    print(f"after T-pose: X {all_pos[:,0].min():.3f}..{all_pos[:,0].max():.3f}, "
          f"Y {all_pos[:,1].min():.3f}..{all_pos[:,1].max():.3f}, "
          f"Z {all_pos[:,2].min():.3f}..{all_pos[:,2].max():.3f}")
    write_glb(js, bbin, out)
    print(f"wrote {out}")


if __name__ == "__main__":
    main()
