#!/usr/bin/env python3
"""assemble_preview.py — intermediate JSON -> final preview clip JSON.

Pure Python (no Blender). Takes the exporter's intermediate (q tracks
+ pelvis_blender per performer) and computes the Hips `p` track that
the app's player needs:

  p = R_bt @ pelvis_blender - bind_hips - (0, FEET, 0)   [attacker]
  p = RotY(-recv_yaw) @ (home_att + R_bt @ pelvis_blender - recv_home)
        - bind_hips - (0, FEET, 0)                        [receiver]

where:
  * R_bt maps Blender space -> GLB/three.js space: (x,y,z)->(x,z,-y).
  * bind_hips is the Hips bind position in GLB space.
  * FEET = 0.94 = -box.min.y of the body mesh (the app's fitObject
    lifts the model by bannonBaseY = s_fit * 0.94 so the bind-pose
    feet sit on the mat; the Hips track must subtract it back so the
    clip's pelvis heights land correctly). Proven: bannonBaseY =
    1.2234 * 0.94 = 1.15, matching the app.js comment exactly.
  * home_att / recv_home are the models' home spots in ring space
    (mat-relative y=0); recv_yaw is the receiver model's yaw from
    faceTarget (v9.1: lookAt + rotateY(-PI/2), because the GLB faces
    +X while lookAt points +Z): atan2(1,2) - PI/2 for the current
    staging (receiver at (-0.5,-1.0) facing the attacker at
    (0.5,1.0)). The v9 bare-lookAt yaw was atan2(1,2) — re-assembly
    with the new yaw is all a staging change costs.

If the app's staging changes (Mars's facing fix will change the
receiver yaw), re-run this script with the new --recv-yaw — no
Blender re-export needed.

Usage:
  python3 assemble_preview.py --indir intermediates/ --outdir previews/
      [--recv-yaw 0.46365] [--force]
"""
import argparse
import json
import math
import os
import re

import numpy as np


def sanitize_bone_name(name):
    """three.js PropertyBinding.sanitizeNodeName (see export_preview.py):
    whitespace -> '_', strip [ ] . : / . Idempotent — safe to apply to
    intermediates written before the sanitization fix."""
    return re.sub(r"[\[\].:/]", "", re.sub(r"\s", "_", name))

# Blender -> GLB: (x, y, z) -> (x, z, -y)
R_BT = np.array([[1, 0, 0], [0, 0, 1], [0, -1, 0]], dtype=float)
BIND_HIPS = np.array([0.01836, 0.16523, -0.00367])
FEET = 0.94
HOME_ATT = np.array([0.5, 0.0, 1.0])
HOME_RECV = np.array([-0.5, 0.0, -1.0])
RECV_YAW_DEFAULT = math.atan2(1, 2) - math.pi / 2  # v9.1 faceTarget


def rot_y(theta):
    c, s = math.cos(theta), math.sin(theta)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]], dtype=float)


def assemble(inter, recv_yaw):
    out = {"move": inter["move"], "fps": inter["fps"],
           "duration": inter["duration"], "loop": inter["loop"],
           "performers": []}
    ry_inv = rot_y(-recv_yaw)
    for perf in inter["performers"]:
        tracks = {sanitize_bone_name(b): [dict(k) for k in keys]
                  for b, keys in perf["tracks"].items()}
        hips_keys = tracks.get("mixamorigHips", [])
        pelvis = perf["pelvis_blender"]
        assert len(pelvis) == len(hips_keys), (
            f"{inter['move']} {perf['role']}: pelvis/hips key mismatch")
        for hk, pk in zip(hips_keys, pelvis):
            p_bl = np.array(pk["p"], dtype=float)
            p_glb = R_BT @ p_bl
            if perf["role"] == "attacker":
                p = p_glb - BIND_HIPS - np.array([0, FEET, 0])
            else:
                p_ring = HOME_ATT + p_glb - HOME_RECV
                p = ry_inv @ p_ring - BIND_HIPS - np.array([0, FEET, 0])
            hk["p"] = [round(float(v), 4) for v in p]
        out["performers"].append({"role": perf["role"], "tracks": tracks})
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--indir", required=True)
    ap.add_argument("--outdir", required=True)
    ap.add_argument("--recv-yaw", type=float, default=RECV_YAW_DEFAULT)
    ap.add_argument("--force", action="store_true")
    args = ap.parse_args()
    os.makedirs(args.outdir, exist_ok=True)
    done = skipped = 0
    for fn in sorted(os.listdir(args.indir)):
        if not fn.endswith(".json"):
            continue
        src = os.path.join(args.indir, fn)
        dst = os.path.join(args.outdir, fn)
        if os.path.exists(dst) and not args.force:
            skipped += 1
            continue
        inter = json.load(open(src))
        out = assemble(inter, args.recv_yaw)
        with open(dst, "w") as f:
            json.dump(out, f, separators=(",", ":"))
        done += 1
    print(f"ASSEMBLE DONE: {done} assembled, {skipped} skipped")


if __name__ == "__main__":
    main()
