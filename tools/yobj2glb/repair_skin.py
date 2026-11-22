#!/usr/bin/env python3
"""Repair broken skin weights in a merged JBOY/YOBJ character GLB.

Wave 3h (Prince Albert, a 2K18 port) proved the 2K18-port skin block can
carry systematically wrong joint references that are INVISIBLE in the
bind pose (identity transforms) and only show in a pose:

  - eye meshes weighted 100% to the TOE bones (floating eyeballs when
    the head moves: PA sub10/sub11 decoded to J_Toe_R/J_Toe_L through
    the file's struct_order permutation);
  - fingertip verts weighted 81-95% to bone 0 ('vector', the root),
    which never moves (42 verts in the left hand stayed at the bind
    pose while the hand swung 0.47 m -> meter-long spikes);
  - hand verts weighted to the OPPOSITE side's wrist/thumb bones.

Rules (all verified against the clean Giant Bernard 2K19 GLB, whose
posed render has none of these defects):
  1. Eye meshes (material yobj_shader yCS_eye) re-weight 100% to the
     same-side eye bone (J_Eye_L for +X/left, J_Eye_R for -X/right);
     eye-overlay (yCS_eyeOv) re-weights 100% to J_Head. Bernard's eyes
     already weight this way, so the rule is a no-op on clean files.
  2. Any weight on bone 0 ('vector', the root) is removed and
     redistributed proportionally across the vert's remaining slots
     (Bernard's struct_order EXCLUDES bone 0 entirely -- the root is
     never a skin joint). A vert with no other slot is reassigned to
     its nearest skeleton joint.
  3. Any vert whose DOMINANT joint (weight > 0.3) is a non-morph joint
     whose bind-pose position is > 0.5 m from the vert gets that
     weight redistributed across its remaining slots (or reassigned
     to the nearest skeleton joint if it has no other slot). Morph
     bones (m###_####) are EXCLUDED: their IBM positions are raw file
     offsets, not mesh positions, and they move with their parent
     skeleton bone (the pants/feet prove they render correctly).

Edits JOINTS_*/WEIGHTS_* accessor bytes in place (same counts, same
component types) and recomputes accessor min/max. Idempotent: a second
run reports 0 changes.

Usage:
  repair_skin.py <in.glb> <out.glb>
"""
import argparse
import json
import math
import re
import struct
import sys

sys.path.insert(0, __file__.rsplit("/", 1)[0])
from jboy_merge_part import read_glb, write_glb, acc_values  # noqa: E402

FMT = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I", 5126: "f"}
NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}
MORPH_RE = re.compile(r"^m\d{3}_\d{4}$")
FAR_DIST = 0.5
FAR_WEIGHT = 0.3


def acc_offset(gltf, ai):
    a = gltf["accessors"][ai]
    bv = gltf["bufferViews"][a["bufferView"]]
    assert "byteStride" not in bv, "strided accessor not supported"
    return bv.get("byteOffset", 0) + a.get("byteOffset", 0)


def put_values(gltf, buf, ai, rows):
    """Rewrite an accessor's bytes in place from a list of tuples."""
    a = gltf["accessors"][ai]
    fmt = FMT[a["componentType"]]
    nc = NC[a["type"]]
    flat = [v for row in rows for v in row]
    data = struct.pack("<" + fmt * len(flat), *flat)
    off = acc_offset(gltf, ai)
    assert len(data) == a["count"] * nc * struct.calcsize(fmt)
    buf[off:off + len(data)] = data
    # recompute min/max
    cols = list(zip(*rows)) if rows else []
    a["min"] = [min(c) for c in cols]
    a["max"] = [max(c) for c in cols]


def mat4_inv_bind_pos(m):
    """World position of a joint from its inverse bind matrix (col-major)."""
    # M is column-major: translation is elements 12,13,14 of the IBM.
    # world_pos = -R^T * t where R is the IBM rotation (orthonormal).
    r = [[m[0], m[4], m[8]], [m[1], m[5], m[9]], [m[2], m[6], m[10]]]
    t = [m[12], m[13], m[14]]
    # R^T * t
    return tuple(-sum(r[j][i] * t[j] for j in range(3)) for i in range(3))


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("inp")
    ap.add_argument("out")
    args = ap.parse_args()

    gltf, buf = read_glb(args.inp)
    nodes = gltf["nodes"]
    skin = gltf["skins"][0]
    joints = skin["joints"]
    jnames = [nodes[j]["name"] for j in joints]
    jidx = {n: i for i, n in enumerate(jnames)}
    ibm = acc_values(gltf, buf, skin["inverseBindMatrices"])
    jpos = [mat4_inv_bind_pos(m) for m in ibm]
    # nearest non-morph skeleton joint to a point (brute force, fine).
    # Bone 0 ('vector', the root) is EXCLUDED: it sits at the origin,
    # so a foot vert's nearest joint would be the root -- the very
    # joint rule 2 removes.
    skel = [i for i, n in enumerate(jnames)
            if not MORPH_RE.match(n) and i != 0]

    def nearest_joint(p):
        best, bd = None, 1e9
        for i in skel:
            q = jpos[i]
            d = (p[0] - q[0]) ** 2 + (p[1] - q[1]) ** 2 + (p[2] - q[2]) ** 2
            if d < bd:
                bd, best = d, i
        return best

    def is_morph(i):
        return MORPH_RE.match(jnames[i]) is not None

    n_eye = n_root = n_far = 0
    for mi, mesh in enumerate(gltf["meshes"]):
        prim = mesh["primitives"][0]
        attrs = prim["attributes"]
        if "JOINTS_0" not in attrs or "WEIGHTS_0" not in attrs:
            continue
        mat = gltf["materials"][prim["material"]] if "material" in prim else {}
        shader = (mat.get("extras", {}) or {}).get("yobj_shader", "")
        pos = acc_values(gltf, buf, attrs["POSITION"])
        # gather joint/weight sets
        sets = []
        for k in range(4):
            ja, wa = f"JOINTS_{k}", f"WEIGHTS_{k}"
            if ja in attrs and wa in attrs:
                sets.append((ja, wa, acc_values(gltf, buf, attrs[ja]),
                             acc_values(gltf, buf, attrs[wa])))
        nverts = len(pos)
        # per-vert slot lists: [(joint, weight, set_k, slot)]
        changed = False

        # --- rule 1: eyes / eye overlay ---
        eye_target = None
        if shader == "yCS_eye" and "J_Eye_L" in jidx and "J_Eye_R" in jidx:
            cx = sum(p[0] for p in pos) / nverts
            eye_target = jidx["J_Eye_L"] if cx >= 0 else jidx["J_Eye_R"]
        elif shader == "yCS_eyeOv" and "J_Head" in jidx:
            eye_target = jidx["J_Head"]
        if eye_target is not None:
            ja, wa, J, W = sets[0]
            newJ, newW = [], []
            for vi in range(nverts):
                jrow = list(J[vi])
                wrow = [0.0] * len(W[vi])
                # keep the first slot's position, point it at the eye bone
                jrow[0] = eye_target
                wrow[0] = 1.0
                # zero any other set's weights for this vert
                newJ.append(tuple(jrow))
                newW.append(tuple(wrow))
            if newJ != J or newW != W:
                n_eye += nverts
                changed = True
            # zero the other sets entirely
            new_sets = [(ja, wa, newJ, newW)]
            for (ja2, wa2, J2, W2) in sets[1:]:
                zJ = [tuple(r) for r in J2]
                zW = [tuple(0.0 for _ in r) for r in W2]
                if zW != W2:
                    changed = True
                new_sets.append((ja2, wa2, zJ, zW))
            sets = new_sets

        # --- rules 2+3: per-vert repair ---
        # rebuild slot lists from (possibly eye-fixed) sets
        out_sets = []
        for (ja, wa, J, W) in sets:
            out_sets.append([list(r) for r in J])
            out_sets.append([list(r) for r in W])
        # out_sets layout: [J0, W0, J1, W1, ...] -- pairs per set
        for vi in range(nverts):
            slots = []  # (set_idx, slot, joint, weight)
            for si in range(len(sets)):
                J = out_sets[si * 2]
                W = out_sets[si * 2 + 1]
                for sl in range(4):
                    if W[vi][sl] > 0:
                        slots.append((si, sl, J[vi][sl], W[vi][sl]))
            if not slots:
                continue
            # rule 2: drop bone-0 weights
            root_w = sum(w for _, _, j, w in slots if j == 0)
            if root_w > 0:
                keep = [(si, sl, j, w) for si, sl, j, w in slots if j != 0]
                if keep:
                    tot = sum(w for *_, w in keep)
                    for si, sl, j, w in keep:
                        out_sets[si * 2 + 1][vi][sl] = w / tot
                    for si, sl, j, w in slots:
                        if j == 0:
                            out_sets[si * 2 + 1][vi][sl] = 0.0
                else:
                    nj = nearest_joint(pos[vi])
                    si, sl, _, _ = slots[0]
                    out_sets[si * 2][vi][sl] = nj
                    out_sets[si * 2 + 1][vi][sl] = 1.0
                    for si2, sl2, _, _ in slots[1:]:
                        out_sets[si2 * 2 + 1][vi][sl2] = 0.0
                n_root += 1
                changed = True
                # refresh slots after the root fix
                slots = []
                for si in range(len(sets)):
                    J = out_sets[si * 2]
                    W = out_sets[si * 2 + 1]
                    for sl in range(4):
                        if W[vi][sl] > 0:
                            slots.append((si, sl, J[vi][sl], W[vi][sl]))
                if not slots:
                    continue
            # rule 3: far-dominant joint (non-morph only)
            dom = max(slots, key=lambda s: s[3])
            si_d, sl_d, j_d, w_d = dom
            if w_d > FAR_WEIGHT and not is_morph(j_d):
                q = jpos[j_d]
                p = pos[vi]
                d = math.sqrt((p[0] - q[0]) ** 2 + (p[1] - q[1]) ** 2 +
                              (p[2] - q[2]) ** 2)
                if d > FAR_DIST:
                    keep = [s for s in slots if s is not dom]
                    if keep:
                        tot = sum(s[3] for s in keep)
                        for si, sl, j, w in keep:
                            out_sets[si * 2 + 1][vi][sl] = w / tot
                        out_sets[si_d * 2 + 1][vi][sl_d] = 0.0
                    else:
                        nj = nearest_joint(p)
                        out_sets[si_d * 2][vi][sl_d] = nj
                        out_sets[si_d * 2 + 1][vi][sl_d] = 1.0
                    n_far += 1
                    changed = True
        if changed:
            for si, (ja, wa, _, _) in enumerate(sets):
                put_values(gltf, buf, attrs[ja],
                           [tuple(r) for r in out_sets[si * 2]])
                put_values(gltf, buf, attrs[wa],
                           [tuple(r) for r in out_sets[si * 2 + 1]])
    print(f"repaired {args.inp}: eye verts re-weighted={n_eye}, "
          f"root-weight verts fixed={n_root}, far-dominant verts fixed={n_far}")
    write_glb(args.out, gltf, buf)
    print(f"wrote {args.out}")


if __name__ == "__main__":
    main()
