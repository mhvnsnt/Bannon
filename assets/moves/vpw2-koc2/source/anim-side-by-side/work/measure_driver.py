#!/usr/bin/env python3
"""measure_driver.py — bake a clip with the v1 or v2 driver and MEASURE the
driver error: evaluated (depsgraph) hand/foot/elbow/knee positions vs the
clip's joint positions (converted to Blender space + offset + root motion +
the frozen-hip leg correction the driver itself applies).

Usage (inside Blender):
  blender -b --python measure_driver.py -- --driver v1|v2
      --glb .../BANNON_repaired.glb --clip ...P1.json [--recv ...P2.json]
      [--recv-offset 0.65] [--fps 60] [--out errors.json]
      [--scale-spine] [--span-shoulders] [--v1-roots] [--no-hand-comp]

The targets are what the driver SHOULD hit: for v2 these are the IK targets
(clip joints + root + offset + frozen-hip leg shift); for v1 the same
targets (v1 ignores root and corrects frozen hips only at the grounding
target, so its measured error includes those effects — that IS the v1
baseline the task wants: ~0.27 m on the hands).
"""
import argparse
import importlib.util
import json
import math
import os
import sys

import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))

# joint -> (pose bone that ends there, is-tail)
TARGETS = {
    "haL": ("LeftForeArm", True),
    "haR": ("RightForeArm", True),
    "ftL": ("LeftLeg", True),
    "ftR": ("RightLeg", True),
    "elL": ("LeftForeArm", False),   # elbow = forearm head
    "elR": ("RightForeArm", False),
    "knL": ("LeftLeg", False),       # knee = shin head
    "knR": ("RightLeg", False),
    "pelvis": ("Hips", False),
    "head": ("Head", True),
}


def load_module(name):
    spec = importlib.util.spec_from_file_location(
        name, os.path.join(WORK, name + ".py"))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


def parse_args():
    argv = sys.argv
    argv = argv[argv.index("--") + 1:] if "--" in argv else []
    p = argparse.ArgumentParser()
    p.add_argument("--driver", choices=["v1", "v2"], required=True)
    p.add_argument("--glb", required=True)
    p.add_argument("--clip", required=True)
    p.add_argument("--recv", default=None)
    p.add_argument("--recv-offset", type=float, default=0.65)
    p.add_argument("--recv-side", type=float, default=0.0)
    p.add_argument("--fps", type=int, default=60)
    p.add_argument("--out", required=True)
    p.add_argument("--scale-spine", action="store_true")
    p.add_argument("--span-shoulders", action="store_true")
    p.add_argument("--v1-roots", action="store_true")
    p.add_argument("--no-hand-comp", action="store_true")
    return p.parse_args(argv)


def main():
    args = parse_args()
    mod_name = ("render_clip_blender" if args.driver == "v1"
                else "render_clip_blender_v2")
    mod = load_module(mod_name)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    clip = mod.load_clip(args.clip)
    arm = mod.import_glb(args.glb, "Attacker")
    rig = mod.Rig(arm)
    opts = {"scale_spine": args.scale_spine,
            "span_shoulders": args.span_shoulders,
            "v1_roots": args.v1_roots,
            "no_hand_comp": args.no_hand_comp}
    drivers = []
    if args.driver == "v2":
        drivers.append(mod.Driver(arm, rig, clip, (0, 0, 0), opts))
    else:
        drivers.append(mod.Driver(arm, rig, clip, (0, 0, 0)))
    clips = [clip]
    n = drivers[0].bake(args.fps, False)
    if args.recv:
        recv_clip = mod.load_clip(args.recv)
        arm2 = mod.import_glb(args.glb, "Receiver")
        if args.driver == "v2" and mod.has_root_channel(recv_clip):
            off = Vector((0, 0, 0))
            print("MEASURE: recv root channel present, offset = 0")
        else:
            off = rig.fwd * args.recv_offset + rig.left * args.recv_side
        if args.driver == "v2":
            drivers.append(mod.Driver(arm2, rig, recv_clip, off, opts))
        else:
            drivers.append(mod.Driver(arm2, rig, recv_clip, off))
        clips.append(recv_clip)
        n = max(n, drivers[1].bake(args.fps, False))

    sc = bpy.context.scene
    sc.frame_start = 1
    sc.frame_end = n
    results = {"driver": args.driver, "clip": args.clip,
               "recv": args.recv, "opts": opts,
               "frames": [], "summary": {}}
    for di, (drv, cl) in enumerate(zip(drivers, clips)):
        who = "attacker" if di == 0 else "receiver"
        errs = {j: [] for j in TARGETS}
        for k in cl["keys"]:
            frame = int(round(k["t"] * args.fps)) + 1
            sc.frame_set(frame)
            bpy.context.view_layer.update()
            pose = k["pose"]
            # target joint positions: exactly what the driver poses from.
            # v2 exposes prepare_joints (convert + root + frozen-hip leg
            # shift + offset); v1 targets the raw converted joints +
            # offset (its frozen-hip correction lives in the grounding,
            # so v1's measured error vs raw clip IS its true error).
            if args.driver == "v2":
                joints = drv.prepare_joints(k)
            else:
                joints = {j: rig.convert(v) for j, v in pose.items()}
                if drv.offset.length > 1e-9:
                    joints = {j: v + drv.offset for j, v in joints.items()}
            # NOTE: the grounding dz shifts the whole body AFTER posing;
            # the targets above do NOT include dz, so a nonzero dz shows
            # up as error here — deliberately: it measures what the
            # viewer actually sees vs what the clip says.
            rec = {"who": who, "frame": frame,
                   "dz": getattr(drv, "dz_log", {}).get(frame, 0.0)}
            for joint, (bone, is_tail) in TARGETS.items():
                pb = drv.pb[rig.bone(bone)]
                mw = drv.arm.matrix_world @ pb.matrix
                if is_tail:
                    got = mw @ Vector((0, drv.length[rig.bone(bone)], 0))
                else:
                    got = mw.translation
                tgt = joints[joint]
                e = (got - tgt).length
                errs[joint].append(e)
                rec[joint] = round(e, 4)
            results["frames"].append(rec)
        for joint, vals in errs.items():
            results["summary"][f"{who}.{joint}"] = {
                "mean": round(sum(vals) / len(vals), 4),
                "max": round(max(vals), 4),
                "n": len(vals),
            }
        # IK stats (v2 only)
        if args.driver == "v2":
            results["summary"][f"{who}.ik_clamps"] = drv.ik_clamps
            results["summary"][f"{who}.ik_total"] = drv.ik_total
            results["summary"][f"{who}.max_abs_dz"] = round(
                max(abs(v) for v in drv.dz_log.values()), 4)
            results["summary"][f"{who}.max_floor_clamp"] = round(
                max(drv.clamp_log.values()), 4)
    with open(args.out, "w") as f:
        json.dump(results, f, indent=1)
    print("MEASURE SUMMARY " + json.dumps(results["summary"], indent=1))
    print(f"MEASURE wrote {args.out}")


if __name__ == "__main__":
    main()
