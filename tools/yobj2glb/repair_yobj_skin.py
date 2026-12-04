#!/usr/bin/env python3
"""Repair stray skin weights on the Joe Brodie Lee YOBJ gear meshes.

ROOT CAUSE (proven 2026-11-21 by bind-vs-posed renders + weight audit):
the 2K19 YOBJ tank top (sub00_yCS_gear, 2306v) and pants (sub02_yCS_gear,
4234v) in brodie_lee_40102/40104 carry heavy weights on `m` helper joints
that are descendants of the SHOULDER bones (m006_0302/0300, m009_0200 under
J_Shoulder_L; m017_0002/m018_0101 under J_Shoulder_R) plus stray J_Head
weight on upper-chest tank verts. At rest the inverse bind matrices hide
it (bind render is clean), but any shoulder rotation drags torso/leg
clothing verts toward the arms — the posed renders shred the tank into
strips and throw a pants side-panel across the chest. The same defect
would shred the models in-game under any wrestling animation.

REPAIR: for each vertex on the two gear meshes, transfer weight from
arm-descendant `m` joints (and J_Head on below-neck verts) to the nearest
anatomical J_ bone by rest world position (from the skin IBMs). Leg-
descendant `m` weights are left alone (they follow the legs correctly),
as are H_ helpers and the body skin meshes (their small m weights are
benign corrections — the posed body renders clean). The wrist-tape mesh
(sub01_yCS_gear 216v, 100% arm-m) is ARM gear and is NOT touched; the
hood mesh's J_Head weights are correct (hood follows the head) and are
NOT touched.

SECOND PASS (same defect class, found on the re-render): the pants also
carry stray weights on HAND/FINGER bones (J_ThumbF3_R 40.7, J_ThumbF2_R
7.2 — pants waist verts weighted to the right thumb's fingertip). The
thumb sits at the end of the shoulder->elbow->wrist chain, so any arm
rotation rips those waist verts toward the hand and tears the pants open
at the hip. The repair also transfers any weight on elbow/wrist
descendants (forearm/hand/finger chain) on the two gear meshes to the
nearest J_ bone. (Same class as wave 3h's repair_skin.py: "fingertips
to root".)

THIRD PASS (the actual root cause of the remaining tears, proven
2026-11-22 ~01:20 by a vertex-group audit in Blender): the merged GLBs
carry EIGHT influences per vertex (JOINTS_0 + JOINTS_1), and passes 1-2
only processed JOINTS_0. JOINTS_1 carries 44.9 moving-bone weight on
2100 pants verts (shoulder-descendant m joints m013/m016/m017/m009,
neck/head helpers H_Neck_tw, hair-chain m012/m009_0300, pinky fingers)
and 51.9 on 1624 tank verts (J_Head 5.4, H_TrapBase_R, Hair_b77).
Those strays survived both repairs untouched — which is why the tears
looked IDENTICAL after each repair. The displaced verts (5-8cm under a
20-degree pose) flip 135/7395 pants triangles, and the flipped (invisible
single-sided) triangles read as tears with skin showing through.
Pass 3 processes EVERY influence set present (JOINTS_0..JOINTS_3 for
16-influence GLBs) with a unified rule: transfer any weight on a non-J_
joint (m_/H_/Hair_) descended from a moving bone (shoulder/elbow/wrist/
clavicle/spine/head/neck), plus J_Head/J_Neck on below-neck verts, to
the nearest anatomical J_ bone. J_ bones themselves are kept (they are
the anatomical drivers; the nearest-J_ target for a shoulder-strap vert
IS the shoulder, so the transfer preserves intent).

Writes the repaired GLB in place (original kept as *.glb.bak). Only the
JOINTS_*/WEIGHTS_* binary data changes; JSON, accessors and counts
are untouched.
"""
import json
import shutil
import struct
import sys

import numpy as np

# Target meshes, keyed by (mesh name, vertex count). The J_Head/J_Neck
# below-neck rule applies to both (all pants verts are below the neck;
# the tank's collar above y 1.65 legitimately follows the head).
TARGETS = {
    ("sub00_yCS_gear", 2306),   # tank top
    ("sub02_yCS_gear", 4234),   # pants
}


def load_glb(path):
    d = bytearray(open(path, "rb").read())
    ln = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(bytes(d[20:20 + ln]))
    blen = struct.unpack_from("<I", d, 20 + ln)[0]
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


def repair(path):
    d, js, bin_off = load_glb(path)
    nodes = js["nodes"]
    skin = js["skins"][0]
    jnames = [nodes[j]["name"] for j in skin["joints"]]
    jindex = {nm: i for i, nm in enumerate(jnames)}

    # Ancestor map (by node index).
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i

    # Unified stray rule (pass 3): any NON-J_ joint (m_/H_/Hair_) that is a
    # descendant of a moving bone (shoulder/elbow/wrist/clavicle/spine/
    # head/neck) is a stray on gear verts — it drags clothing with a body
    # part the clothing does not follow. J_ bones themselves are kept
    # (anatomical drivers). J_Head/J_Neck are also strays on below-neck
    # verts (handled per-vertex below, since the hood/collar legitimately
    # follows the head above the neck).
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
        # Walk ancestors (skip self — a non-J_ joint is never a root).
        i = parent.get(i)
        while i is not None:
            if nodes[i].get("name") in MOVING_ROOTS:
                return True
            i = parent.get(i)
        return False

    stray_joints = {i for i in range(len(jnames))
                    if is_moving_descendant_nonJ(i)}
    print(f"{path}: {len(stray_joints)} non-J_ joints under moving bones")

    # Hand/forearm chain (pass 2): J_ joints under the elbow/wrist —
    # finger bones are J_ joints, so the non-J_ rule above does not catch
    # them. Gear verts weighted here are strays (e.g. J_ThumbF3_R on
    # pants waist verts).
    hand = set()
    node_to_joint = {ni: i for i, ni in enumerate(skin["joints"])}
    children = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            children.setdefault(i, []).append(c)

    def add_hand(i):
        if i in node_to_joint:
            hand.add(node_to_joint[i])
        for c in children.get(i, []):
            add_hand(c)

    for i, n in enumerate(nodes):
        if n.get("name") in {"J_Elbow_L", "J_Elbow_R",
                             "J_Wrist_L", "J_Wrist_R"}:
            add_hand(i)
    print(f"{path}: {len(hand)} hand/forearm-chain joints")

    # Rest world positions of J_ bones, from the IBMs.
    ibms = acc_data(d, bin_off, js, skin["inverseBindMatrices"])
    rest_pos = {}
    for i, nm in enumerate(jnames):
        if not nm.startswith("J_") or nm == "J_Head":
            continue
        # glTF MAT4 is column-major: reshape Fortran-order.
        m = ibms[i].reshape(4, 4, order="F")
        w = np.linalg.inv(m)
        rest_pos[i] = w[:3, 3]
    rest_idx = np.array(list(rest_pos.keys()))
    rest_xyz = np.stack([rest_pos[i] for i in rest_idx])

    head_idx = jindex.get("J_Head", -1)
    neck_idx = jindex.get("J_Neck", -1)
    total_moved = 0
    total_verts = 0
    for mi, m in enumerate(js["meshes"]):
        pr = m["primitives"][0]
        pos = acc_data(d, bin_off, js, pr["attributes"]["POSITION"])
        key = (m["name"], len(pos))
        if key not in TARGETS:
            continue
        attrs = pr["attributes"]
        # EVERY influence set present (JOINTS_0..JOINTS_3 for 16-influence
        # GLBs; the old code hardcoded sets 0+1 and left hidden stray
        # weight in JOINTS_2/3 — the same Brodie Lee class one set up).
        set_ids = sorted(int(a.split("_")[1]) for a in attrs
                         if a.startswith("JOINTS_")
                         and a.split("_")[1].isdigit()
                         and f"WEIGHTS_{a.split('_')[1]}" in attrs)
        jsets = {}
        wsets = {}
        for n in set_ids:
            jsets[n] = acc_data(d, bin_off, js,
                                attrs[f"JOINTS_{n}"]).astype(np.int64)
            wsets[n] = acc_data(d, bin_off, js, attrs[f"WEIGHTS_{n}"])
        moved = 0
        for v in range(len(pos)):
            # Combine ALL influence sets (merging duplicates by summing —
            # a joint can appear in several sets with different weights,
            # and Blender merges them; the total is the sum).
            combined = {}
            for n in set_ids:
                jset, wset = jsets[n], wsets[n]
                for k in range(4):
                    if wset[v, k] > 0:
                        ji = int(jset[v, k])
                        combined[ji] = combined.get(ji, 0.0) + float(wset[v, k])
            if not combined:
                continue
            keep = {}
            transfer = 0.0
            below_neck = pos[v, 1] < 1.65
            for ji, wt in combined.items():
                stray = ji in stray_joints or ji in hand
                if below_neck and ji in (head_idx, neck_idx):
                    stray = True
                if stray:
                    transfer += wt
                else:
                    keep[ji] = wt
            if transfer <= 0:
                continue
            # Nearest J_ bone (excluding J_Head) by rest world position.
            dist = ((rest_xyz - pos[v]) ** 2).sum(axis=1)
            target = int(rest_idx[int(np.argmin(dist))])
            keep[target] = keep.get(target, 0.0) + transfer
            # Renormalize (should already sum ~1.0).
            s = sum(keep.values())
            out = [(ji, wt / s) for ji, wt in keep.items()]
            # Split back into the same sets of <=4 (we removed >=1 stray and
            # added <=1 target, so <=4*nsets total; keep the strongest
            # in set 0).
            assert len(out) <= 4 * len(set_ids), \
                f"vert {v}: {len(out)} influences"
            out.sort(key=lambda t: -t[1])
            for si, n in enumerate(set_ids):
                row_j = np.zeros(4, dtype=np.int64)
                row_w = np.zeros(4, dtype=np.float32)
                for k, (ji, wt) in enumerate(out[si*4:(si+1)*4]):
                    row_j[k] = ji
                    row_w[k] = wt
                jsets[n][v] = row_j
                wsets[n][v] = row_w
            moved += 1
        for n in set_ids:
            put_data(d, bin_off, js, attrs[f"JOINTS_{n}"], jsets[n])
            put_data(d, bin_off, js, attrs[f"WEIGHTS_{n}"],
                     wsets[n].astype(np.float32))
        print(f"  mesh[{mi}] {m['name']} ({len(pos)}v): repaired {moved} verts"
              f" ({len(set_ids)} influence set(s))")
        total_moved += moved
        total_verts += len(pos)
    import os
    if not os.path.exists(path + ".bak"):
        shutil.copy2(path, path + ".bak")
    open(path, "wb").write(bytes(d))
    print(f"  WROTE {path} (backup {path}.bak kept from first repair); {total_moved} verts repaired")


if __name__ == "__main__":
    for p in sys.argv[1:]:
        repair(p)
