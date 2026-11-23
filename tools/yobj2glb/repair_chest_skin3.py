#!/usr/bin/env python3
"""Repair the chest-tear skin defect on conv-2k19b YOBJ GLBs (v5).

V4 LESSON (2026-11-22): every HARD transfer-region boundary creates
its own artifact — the triangles spanning the boundary shear between
transferred (torso) and kept (shoulder) verts and read as dark slits
at the region edge (v4: sharp black triangles at the front-top
shoulder = the z/y/|x| region corner). The fix is a GRADUAL transfer:
the fraction of stray weight moved to torso bones tapers smoothly
from 1.0 (pec core) to 0.0 (region edges) via smoothstep falloffs on
|x|, z (front), and y. No hard boundary anywhere — weights vary
smoothly across the chest like real game weights.

V5 RULE: on sub01_yCS_skin below-neck verts, transfer f * (weight on
stray joints) to the nearest TORSO bone, keeping (1 - f) on the
original joints, where f = fx * fz * fy:
  fx: 1 at |x| <= 0.10 -> 0 at |x| >= 0.22 (pecs -> armpit/delt)
  fz: 0 at z <= -0.02 -> 1 at z >= 0.10 (back/ridge -> front pecs;
      GLB +z is front, nose tip z=+0.161)
  fy: 1 at y <= 1.50 -> 0 at y >= 1.64 (pecs -> traps/neck)
Stray = non-J_ joints descended from a moving bone + arm-chain J_
joints + J_Head (same as v2). Both influence sets processed.
Sub00, arms, legs, hands, gear, face, hair untouched. Follow with
smooth_skin.py (cap-aware) to soften the remaining torso-vs-torso
(J_Chest/J_Spine2) hard boundaries.

V6 (2026-11-22): v5's gradual falloff shrank the shoulder patches to
thin dark SEAM LINES (clavicle + armpit) — the chest mesh's rim verts
must keep following the same bones as the neighbouring meshes' edge
verts (neck/shoulder), or the seams gap under the 60-degree shoulder
swing. V6 forces f = 0 on RIM verts (verts on boundary edges — edges
used by exactly one triangle), so the seams keep their original
weights and only the interior is transferred.
"""
import argparse
import json
import os
import shutil
import struct
import sys

import numpy as np

NECK_Y = 1.65
# Chest mesh is AUTO-DETECTED (see detect_chest_mesh): YOBJ sub-object
# numbering differs per model — most GLBs have the chest at sub01, but
# revolt / forest_isle / wisteria_wave have it at sub08 (the batch
# run with hardcoded sub01 repaired 0 verts on those three).
TORSO_BONES = {"J_Hips", "J_Spine1", "J_Spine2", "J_Chest", "J_Neck",
               "J_Clavicle_L", "J_Clavicle_R"}
ARM_ROOTS = {"J_Shoulder_L", "J_Shoulder_R", "J_Elbow_L", "J_Elbow_R",
             "J_Wrist_L", "J_Wrist_R"}


def sstep(v, a, b):
    """Smoothstep from 0 at v=a to 1 at v=b (handles a > b)."""
    if a == b:
        return 1.0 if v >= b else 0.0
    t = (v - a) / (b - a)
    t = max(0.0, min(1.0, t))
    return t * t * (3.0 - 2.0 * t)


def falloff(x, y, z, xscale=1.0):
    # v6 (ACCEPTED): fx full-transfer |x| <= 0.10, tapering to 0 at
    # 0.22. v7 widened it to 0.16 -> 0.26 to chase the small outer-pec
    # slit, but the wider falloff put the transition zone on the
    # clavicle ridge and the shoulder-top seam lines came back — v7 is
    # WORSE than v6. The v6 slit (one small ~2cm slit under the left
    # pec, pose-asymmetric) is accepted as a known minor defect.
    # xscale scales the |x| thresholds by this GLB's chest width
    # relative to cedar (0.27 half-width), so the falloff tracks body
    # size across heavyset vs lean models.
    fx = 1.0 - sstep(abs(x), 0.10 * xscale, 0.22 * xscale)
    fz = sstep(z, -0.02, 0.10)
    fy = 1.0 - sstep(y, 1.50, 1.64)
    return fx * fz * fy


def load_glb(path):
    d = bytearray(open(path, "rb").read())
    ln = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(bytes(d[20:20 + ln]))
    bin_off = 20 + ln + 8
    return d, js, bin_off


def acc_bytes(js, ai):
    a = js["accessors"][ai]
    bv = js["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    return off, a["count"], a["componentType"], a["type"]


def acc_data(d, bin_off, js, ai):
    off, n, ct, typ = acc_bytes(js, ai)
    fmt = {5121: ("B", 1), 5123: ("H", 2), 5125: ("I", 4), 5126: ("f", 4)}[ct]
    per = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}[typ]
    return np.frombuffer(bytes(d), dtype=f"<{fmt[0]}", count=n * per,
                           offset=bin_off + off).reshape(n, per).copy()


def put_data(d, bin_off, js, ai, arr):
    off, n, ct, typ = acc_bytes(js, ai)
    fmt = {5121: ("B", 1), 5123: ("H", 2), 5125: ("I", 4), 5126: ("f", 4)}[ct]
    raw = np.ascontiguousarray(arr, dtype=f"<{fmt[0]}").tobytes()
    d[bin_off + off:bin_off + off + len(raw)] = raw


def detect_chest_mesh(d, bin_off, js):
    """The chest mesh is the skin mesh with the most verts in the
    torso band y in [1.30, 1.65] AND |x| < 0.25. The |x| cut is
    essential: the hands (sub04/05 on cedar, sub11/12 on forest_isle)
    hang at y ~1.3-1.44 in the A-pose and would win a y-only count
    (1885 vs 1058); arms are at |x| > 0.25 too."""
    best, best_n = None, -1
    for m in js["meshes"]:
        if "skin" not in m["name"]:
            continue
        pr = m["primitives"][0]
        attrs = pr["attributes"]
        if "JOINTS_0" not in attrs:
            continue
        pos = acc_data(d, bin_off, js, attrs["POSITION"])
        n = int(((pos[:, 1] >= 1.30) & (pos[:, 1] <= 1.65)
                 & (np.abs(pos[:, 0]) < 0.25)).sum())
        if n > best_n:
            best, best_n = m["name"], n
    return best


def repair(path, backup=False, mesh=None):
    d, js, bin_off = load_glb(path)
    target = mesh or detect_chest_mesh(d, bin_off, js)
    print(f"  chest mesh: {target}")
    nodes = js["nodes"]
    skin = js["skins"][0]
    jnames = [nodes[j]["name"] for j in skin["joints"]]
    jindex = {nm: i for i, nm in enumerate(jnames)}

    parent = {}
    children = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
            children.setdefault(i, []).append(c)

    MOVING_ROOTS = {
        "J_Shoulder_L", "J_Shoulder_R", "J_Elbow_L", "J_Elbow_R",
        "J_Wrist_L", "J_Wrist_R", "J_Clavicle_L", "J_Clavicle_R",
        "J_Spine1", "J_Spine2", "J_Chest", "J_Neck", "J_Head",
    }

    def is_moving_descendant_nonJ(joint_idx):
        nm = jnames[joint_idx]
        if nm.startswith("J_"):
            return False
        i = skin["joints"][joint_idx]
        i = parent.get(i)
        while i is not None:
            if nodes[i].get("name") in MOVING_ROOTS:
                return True
            i = parent.get(i)
        return False

    stray_nonJ = {i for i in range(len(jnames))
                  if is_moving_descendant_nonJ(i)}

    node_to_joint = {ni: i for i, ni in enumerate(skin["joints"])}
    arm_joints = set()

    def add_arm(i):
        if i in node_to_joint:
            arm_joints.add(node_to_joint[i])
        for c in children.get(i, []):
            add_arm(c)

    for i, n in enumerate(nodes):
        if n.get("name") in ARM_ROOTS:
            add_arm(i)

    head_idx = jindex.get("J_Head", -1)

    ibms = acc_data(d, bin_off, js, skin["inverseBindMatrices"])
    rest_pos = {}
    for i, nm in enumerate(jnames):
        if nm in TORSO_BONES:
            m = ibms[i].reshape(4, 4, order="F")
            w = np.linalg.inv(m)
            rest_pos[i] = w[:3, 3]
    rest_idx = np.array(list(rest_pos.keys()))
    rest_xyz = np.stack([rest_pos[i] for i in rest_idx])

    total_moved = 0
    for m in js["meshes"]:
        if m["name"] != target:
            continue
        pr = m["primitives"][0]
        attrs = pr["attributes"]
        if "JOINTS_0" not in attrs:
            continue
        pos = acc_data(d, bin_off, js, attrs["POSITION"])
        # Per-GLB chest-width scale for the |x| falloff (cedar = 0.27).
        xscale = float(np.abs(pos[:, 0]).max()) / 0.27
        # v6: rim verts (boundary edges) keep their weights (seam match).
        idx = acc_data(d, bin_off, js, pr["indices"]).reshape(-1, 3)
        from collections import Counter
        ecnt = Counter()
        for a, b, c in idx:
            for u, w in ((a, b), (b, c), (c, a)):
                ecnt[(min(u, w), max(u, w))] += 1
        rim = set()
        for (u, w), n in ecnt.items():
            if n == 1:
                rim.add(int(u))
                rim.add(int(w))
        has_set1 = "JOINTS_1" in attrs
        j0 = acc_data(d, bin_off, js, attrs["JOINTS_0"]).astype(np.int64)
        w0 = acc_data(d, bin_off, js, attrs["WEIGHTS_0"])
        if has_set1:
            j1 = acc_data(d, bin_off, js, attrs["JOINTS_1"]).astype(np.int64)
            w1 = acc_data(d, bin_off, js, attrs["WEIGHTS_1"])
        moved = 0
        for v in range(len(pos)):
            if pos[v, 1] >= NECK_Y:
                continue
            if v in rim:
                continue  # v6: seam verts keep original weights
            f = falloff(pos[v, 0], pos[v, 1], pos[v, 2], xscale)
            if f <= 0.0:
                continue
            combined = {}
            sets = ((j0, w0), (j1, w1)) if has_set1 else ((j0, w0),)
            for jset, wset in sets:
                for k in range(4):
                    if wset[v, k] > 0:
                        ji = int(jset[v, k])
                        combined[ji] = combined.get(ji, 0.0) + float(
                            wset[v, k])
            if not combined:
                continue
            keep = {}
            transfer = 0.0
            for ji, wt in combined.items():
                stray = (ji in stray_nonJ or ji in arm_joints
                         or ji == head_idx)
                if stray:
                    transfer += wt * f
                    if wt * (1.0 - f) > 0:
                        keep[ji] = keep.get(ji, 0.0) + wt * (1.0 - f)
                else:
                    keep[ji] = wt
            if transfer <= 0:
                continue
            dist = ((rest_xyz - pos[v]) ** 2).sum(axis=1)
            target = int(rest_idx[int(np.argmin(dist))])
            keep[target] = keep.get(target, 0.0) + transfer
            s = sum(keep.values())
            out = [(ji, wt / s) for ji, wt in keep.items()]
            assert len(out) <= 8, f"vert {v}: {len(out)} influences"
            out.sort(key=lambda t: -t[1])
            row_j0 = np.zeros(4, dtype=np.int64)
            row_w0 = np.zeros(4, dtype=np.float32)
            row_j1 = np.zeros(4, dtype=np.int64)
            row_w1 = np.zeros(4, dtype=np.float32)
            for k, (ji, wt) in enumerate(out):
                if k < 4:
                    row_j0[k] = ji
                    row_w0[k] = wt
                else:
                    row_j1[k - 4] = ji
                    row_w1[k - 4] = wt
            j0[v] = row_j0
            w0[v] = row_w0
            if has_set1:
                j1[v] = row_j1
                w1[v] = row_w1
            moved += 1
        if moved:
            put_data(d, bin_off, js, attrs["JOINTS_0"], j0)
            put_data(d, bin_off, js, attrs["WEIGHTS_0"],
                     w0.astype(np.float32))
            if has_set1:
                put_data(d, bin_off, js, attrs["JOINTS_1"], j1)
                put_data(d, bin_off, js, attrs["WEIGHTS_1"],
                         w1.astype(np.float32))
        print(f"  {m['name']}: repaired {moved} verts")
        total_moved += moved
    if backup and not os.path.exists(path + ".bak"):
        shutil.copy2(path, path + ".bak")
    open(path, "wb").write(bytes(d))
    print(f"{path}: v5 gradual transfer repaired {total_moved} verts")
    return total_moved


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("glbs", nargs="+")
    ap.add_argument("--backup", action="store_true")
    ap.add_argument("--mesh", default=None)
    args = ap.parse_args()
    for p in args.glbs:
        repair(p, backup=args.backup, mesh=args.mesh)
