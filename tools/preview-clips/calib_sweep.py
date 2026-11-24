#!/usr/bin/env python3
"""CALIB sweep: run export_preview.verify_against_apply on EVERY clip
in a job file (P1 and P2, first frame + mid frame), not just jobs[0].

The exporter's own CALIB line only checks the first job's P1 first
frame. The first-batch run showed 0.0396 deg there (vs 0.0000 for the
lane's German) — this sweep determines whether that is a one-frame /
one-bone numerical residual or a systematic problem with the batch
clips. Run inside Blender via run_export.sh.

Usage:
  run_export.sh calib_sweep.py -- --glb BANNON_repaired.glb --job jobs.json
"""
import argparse
import json
import math
import os
import sys

import bpy

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                "export"))
import render_clip_blender_v3 as drv
import export_preview as ep


def verify_frame(arm, rig, clip_path, key_idx):
    """verify_against_apply generalized to an arbitrary key index."""
    clip = drv.load_clip(clip_path)
    d = drv.Driver(arm, rig, clip, (0, 0, 0))
    k = clip["keys"][key_idx]
    M, joints = d.pose_frame_for_key(k)
    dz = d.grounding_dz(M, joints)
    for name in M:
        M[name].translation.z += dz
    qmap = ep.compute_q_clips(rig, M)
    d.apply(M, 1)
    max_deg = 0.0
    worst = None
    for g, q in qmap.items():
        actual = rig.actual(g)
        pb = d.pb[actual]
        qb = pb.matrix_basis.to_quaternion()
        dot = min(1.0, abs(q.dot(qb)))
        deg = math.degrees(2.0 * math.acos(dot))
        if deg > max_deg:
            max_deg, worst = deg, actual
    try:
        act = d.arm.animation_data.action
        if act is not None:
            bpy.data.actions.remove(act)
    except Exception:
        pass
    return max_deg, worst


def main():
    argv = sys.argv
    argv = argv[argv.index("--") + 1:] if "--" in argv else []
    p = argparse.ArgumentParser()
    p.add_argument("--glb", required=True)
    p.add_argument("--job", required=True)
    args = p.parse_args(argv)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    jobs = json.load(open(args.job))["jobs"]
    arm = drv.import_glb(args.glb, "Attacker")
    rig = drv.Rig(arm)
    worst_all = 0.0
    worst_where = None
    for job in jobs:
        for side in ("p1", "p2"):
            path = job.get(side)
            if not path:
                continue
            clip = drv.load_clip(path)
            n = len(clip["keys"])
            for label, idx in (("f0", 0), ("mid", n // 2),
                               ("last", n - 1)):
                deg, worst = verify_frame(arm, rig, path, idx)
                flag = "  <-- NONZERO" if deg > 0.005 else ""
                if deg > 0.005:
                    print(f"{job['move_id']} {side} {label}: "
                          f"{deg:.4f} deg (worst: {worst}){flag}",
                          flush=True)
                if deg > worst_all:
                    worst_all, worst_where = (
                        deg, f"{job['move_id']} {side} {label} {worst}")
    print(f"CALIB SWEEP DONE: {len(jobs)} jobs; worst {worst_all:.4f} deg "
          f"at {worst_where}")


if __name__ == "__main__":
    main()
