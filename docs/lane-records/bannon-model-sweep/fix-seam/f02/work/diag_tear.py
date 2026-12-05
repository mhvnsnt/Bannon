#!/usr/bin/env python3
"""diag_tear.py — find within-mesh tears under the idle pose.

A weight repair can tear a mesh FROM THE INSIDE (v3 failure mode):
triangles stretch open even though every seam-pair gap measures 0.
This scan finds overstretched edges per mesh under the 2K26 idle pose
and reports their posed locations, so a render slit can be matched to
a mesh + a cause.

Usage: diag_tear.py <glb> [mesh_substring ...]
"""
import json
import os
import sys

import numpy as np

sys.path.insert(0, os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/work"))
import scan_seam as ss  # noqa: E402
sys.path.insert(0, os.path.expanduser(
    "~/workspace/bannon-crush-pokethrough-program/scans"))
import scan_poke as sp  # noqa: E402

POSE = os.path.expanduser(
    "~/workspace/bannon-newer-models-landing/conv-ws3/idle_pose_2k26.json")


def main():
    path = sys.argv[1]
    filt = sys.argv[2:]
    pose = json.load(open(POSE))
    js, blob = sp.read_glb(path)
    S, applied = ss.skinning_matrices(js, pose)
    print(f"pose bones applied: {applied}")
    for m in js.get("meshes", []):
        name = m.get("name") or ""
        if filt and not any(f in name for f in filt):
            continue
        prims = [p for p in m["primitives"] if "JOINTS_0" in p["attributes"]]
        if not prims:
            continue
        for p in prims:
            bp, pp, tris = ss.pose_prim(js, blob, p, S)
            if tris is None:
                continue
            # edge stretch: all triangle edges
            ea = np.concatenate([tris[:, 0], tris[:, 1], tris[:, 2]])
            eb = np.concatenate([tris[:, 1], tris[:, 2], tris[:, 0]])
            lb = np.linalg.norm(bp[eb] - bp[ea], axis=1)
            lp = np.linalg.norm(pp[eb] - pp[ea], axis=1)
            ok = lb > 1e-6
            ratio = np.ones(len(lb))
            ratio[ok] = lp[ok] / lb[ok]
            # flips
            nf, nt, reg = ss.flip_count(bp, pp, tris)
            # worst stretched edges (posed length > 2x bind AND > 8mm)
            bad = np.where((ratio > 2.0) & (lp > 0.008))[0]
            print(f"{name}: tris={nt} flips={nf} "
                  f"edges>2x+8mm: {len(bad)}")
            if len(bad):
                cents = (pp[ea[bad]] + pp[eb[bad]]) / 2
                order = np.argsort(-lp[bad])[:8]
                for w in order:
                    c = cents[w]
                    print(f"    stretch x{ratio[bad[w]]:.1f} "
                          f"posed_len={lp[bad[w]]*1000:.1f}mm "
                          f"at ({c[0]:.3f}, {c[1]:.3f}, {c[2]:.3f})")


if __name__ == "__main__":
    main()
