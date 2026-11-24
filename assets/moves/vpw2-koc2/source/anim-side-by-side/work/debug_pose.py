#!/usr/bin/env python3
"""debug_pose.py — print what the driver actually poses per frame (run under blender).

Usage:
  blender -b --python work/debug_pose.py -- --clip <P1.json> --recv <P2.json> \
      --glb work/models/BANNON_repaired.glb [--frames 0,3,6,9]
Prints, per frame per body: clip pelvis height, corrected foot_y, posed
ankle_z, dz, posed head height, posed pelvis height (after grounding).
"""
import argparse
import json
import sys

import bpy
from mathutils import Vector

sys.path.insert(0, "/home/hatch/workspace/koc2-vpw2-moveside/anim-side-by-side/work")
import render_clip_blender as R


def main():
    argv = sys.argv
    argv = argv[argv.index("--") + 1:] if "--" in argv else []
    p = argparse.ArgumentParser()
    p.add_argument("--clip", required=True)
    p.add_argument("--recv", default=None)
    p.add_argument("--glb", required=True)
    p.add_argument("--frames", default="")
    p.add_argument("--recv-offset", type=float, default=0.65)
    args = p.parse_args(argv)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    clip = R.load_clip(args.clip)
    arm = R.import_glb(args.glb, "Attacker")
    rig = R.Rig(arm)
    drivers = [(f"Attacker", R.Driver(arm, rig, clip, (0, 0, 0)), clip)]
    if args.recv:
        rc = R.load_clip(args.recv)
        arm2 = R.import_glb(args.glb, "Receiver")
        off = rig.fwd * args.recv_offset
        drivers.append(("Receiver", R.Driver(arm2, rig, rc, off), rc))
    want = None
    if args.frames:
        want = {int(x) for x in args.frames.split(",")}
    for name, drv, cl in drivers:
        print(f"=== {name} (v1_frozen_hips={drv.v1_frozen_hips}) ===")
        for i, k in enumerate(cl["keys"]):
            if want is not None and i not in want:
                continue
            pose = k["pose"]
            joints = {j: rig.convert(v) for j, v in pose.items()}
            M = drv.pose_frame(joints)
            foot_y = min(pose["ftL"][1], pose["ftR"][1])
            if drv.v1_frozen_hips:
                foot_y += pose["pelvis"][1] - 0.90
            foot_y = max(foot_y, 0.0)
            az = drv.ankle_z(M)
            dz = foot_y - az
            min_z = min([m.translation.z for m in M.values()] +
                        [(m @ Vector((0, drv.length[n], 0))).z
                         for n, m in M.items()])
            need = -(min_z + dz)
            clamp = min(need, 0.30) if need > 0 else 0.0
            dz_total = dz + clamp
            head = (M[rig.bone("Head")] @ Vector((0, drv.length[rig.bone("Head")], 0))).z + dz_total
            pelv = M[drv.hips].translation.z + dz_total
            print(f" f{i:3d}: clipPelv={pose['pelvis'][1]:.2f} clipHead={pose['head'][1]:.2f} "
                  f"foot_y={foot_y:.2f} ankle_z={az:.2f} dz={dz:+.2f} clamp={clamp:+.2f} "
                  f"-> posedPelv={pelv:.2f} posedHead={head:.2f}")


main()
