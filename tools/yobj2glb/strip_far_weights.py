#!/usr/bin/env python3
"""Strip far skin influences from a merged YOBJ GLB (Suicide fix).

repair_skin.py rule 3 only strips the DOMINANT slot, only when it is a
NON-morph joint. The Suicide 2K19 pack tears under pose because of
SECONDARY far slots it misses:

  - hand verts weighted 0.18-0.48 to the OPPOSITE side's wrist/thumb/
    finger bones (1.2-1.6 m away): the opposite bone's rotation swings
    the vert on a 1.6 m lever arm -> 157-357x triangle stretch, the
    meter-long blades at the wrists in the posed render;
  - wrist-gear verts weighted 0.72-0.87 to knee/shin MORPH helpers
    (m008/m018, ~1.0 m away) and boot verts weighted ~0.5 to a hip
    morph helper (m021_0002, ~1.0 m away): the leg bones barely move
    in the idle, so those verts stay at bind while their neighbours
    descend -> blades + the stretched boot ribbon.

Rule: zero ANY influence slot (all JOINTS_*/WEIGHTS_* sets, morph bones
included) whose joint's bind-pose world position (node-TRS FK, mesh
space) is > FAR_DIST from the vert, whatever its weight -- a 0.0001
weight on a far joint must still go, or the renormalise amplifies it
to 1.0. Renormalise the vert's remaining weights to sum 1 when they
total >= 0.1; a vert left with less is reassigned to its nearest
non-morph skeleton joint at weight 1.0.

Joint positions use node-TRS FK (mesh space), NOT the inverse bind
matrices: repair_skin's own docstring notes morph IBM positions are
raw file offsets, not mesh positions.

Edits JOINTS_*/WEIGHTS_* accessor bytes in place (same counts, same
component types) and recomputes accessor min/max. Idempotent.

Usage: strip_far_weights.py <in.glb> <out.glb> [--dist 0.5] [--w 0.05]
"""
import argparse
import json
import math
import re
import struct
import sys

sys.path.insert(0, __file__.rsplit("/", 1)[0])
from jboy_merge_part import read_glb, write_glb, acc_values  # noqa: E402
from repair_skin import put_values  # noqa: E402

MORPH_RE = re.compile(r"^m\d{3}_\d{4}$")


def compose(n):
    import numpy as np
    m = np.eye(4)
    if "matrix" in n:
        return np.array(n["matrix"], dtype=np.float64).reshape(4, 4).T
    t = n.get("translation", [0, 0, 0])
    x, y, z, w = n.get("rotation", [0, 0, 0, 1])
    s = n.get("scale", [1, 1, 1])
    R = np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    m[:3, :3] = R * np.array(s)
    m[:3, 3] = t
    return m


def node_world_positions(gltf):
    import numpy as np
    mats = [None] * len(gltf["nodes"])

    def walk(i, parent):
        m = compose(gltf["nodes"][i])
        w = m if parent is None else parent @ m
        mats[i] = w
        for c in gltf["nodes"][i].get("children", []):
            walk(c, w)

    roots = set(range(len(gltf["nodes"])))
    for n in gltf["nodes"]:
        for c in n.get("children", []):
            roots.discard(c)
    for r in roots:
        walk(r, None)
    return [tuple(m[:3, 3]) for m in mats]


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("inp")
    ap.add_argument("out")
    ap.add_argument("--dist", type=float, default=0.5)
    ap.add_argument("--w", type=float, default=0.05)
    args = ap.parse_args()

    gltf, buf = read_glb(args.inp)
    nodes = gltf["nodes"]
    skin = gltf["skins"][0]
    joints = skin["joints"]
    jnames = [nodes[j]["name"] for j in joints]
    wpos = node_world_positions(gltf)
    jpos = [wpos[j] for j in joints]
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

    total_stripped = 0
    total_reassigned = 0
    for mi, mesh in enumerate(gltf["meshes"]):
        prim = mesh["primitives"][0]
        attrs = prim["attributes"]
        if "JOINTS_0" not in attrs or "WEIGHTS_0" not in attrs:
            continue
        pos = acc_values(gltf, buf, attrs["POSITION"])
        sets = []
        for k in range(4):
            ja, wa = f"JOINTS_{k}", f"WEIGHTS_{k}"
            if ja in attrs and wa in attrs:
                sets.append((ja, wa, acc_values(gltf, buf, attrs[ja]),
                             acc_values(gltf, buf, attrs[wa])))
        out = []
        for (ja, wa, J, W) in sets:
            out.append([list(r) for r in J])
            out.append([list(r) for r in W])
        n_stripped = 0
        n_reassigned = 0
        for vi in range(len(pos)):
            p = pos[vi]
            slots = []
            for si in range(len(sets)):
                J = out[si * 2]
                W = out[si * 2 + 1]
                for sl in range(4):
                    if W[vi][sl] > 0:
                        slots.append((si, sl, J[vi][sl], W[vi][sl]))
            if not slots:
                continue
            far = []
            keep = []
            for (si, sl, j, w) in slots:
                q = jpos[j]
                d = math.sqrt((p[0] - q[0]) ** 2 + (p[1] - q[1]) ** 2 +
                              (p[2] - q[2]) ** 2)
                # NO weight floor on the far test: a 0.0001 weight on a
                # far joint must still be stripped -- otherwise the
                # renormalise below amplifies it to 1.0 (v95: 0.00012 on
                # J_ThumbF3_L 1.5 m away became 1.0 and tore 252x).
                if d > args.dist:
                    far.append((si, sl, j, w))
                else:
                    keep.append((si, sl, j, w))
            if not far:
                continue
            n_stripped += len(far)
            kept_sum = sum(w for *_, w in keep)
            if keep and kept_sum >= 0.1:
                tot = kept_sum
                for si, sl, j, w in keep:
                    out[si * 2 + 1][vi][sl] = w / tot
                for si, sl, j, w in far:
                    out[si * 2 + 1][vi][sl] = 0.0
            else:
                # Kept weight is numerical noise (or nothing kept):
                # renormalising would amplify noise to 1.0. Reassign
                # the vert to its nearest skeleton joint instead.
                nj = nearest_joint(p)
                si, sl, _, _ = slots[0]
                out[si * 2][vi][sl] = nj
                out[si * 2 + 1][vi][sl] = 1.0
                for si2, sl2, _, _ in slots[1:]:
                    out[si2 * 2 + 1][vi][sl2] = 0.0
                n_reassigned += 1
        if n_stripped or n_reassigned:
            for si, (ja, wa, _, _) in enumerate(sets):
                put_values(gltf, buf, attrs[ja],
                           [tuple(r) for r in out[si * 2]])
                put_values(gltf, buf, attrs[wa],
                           [tuple(r) for r in out[si * 2 + 1]])
            print(f"  mesh {mi} ({mesh.get('name', '?')}): "
                  f"stripped {n_stripped} far slots, "
                  f"reassigned {n_reassigned} verts", flush=True)
            total_stripped += n_stripped
            total_reassigned += n_reassigned
    write_glb(args.out, gltf, buf)
    print(f"TOTAL stripped={total_stripped} reassigned={total_reassigned} "
          f"-> {args.out}", flush=True)


if __name__ == "__main__":
    main()
