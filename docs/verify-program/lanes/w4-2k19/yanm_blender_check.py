#!/usr/bin/env python3
"""Blender validation for the YANM Part A rotation decode.

Loads a YOBJ-derived GLB (ch10002), applies one YANM clip's Part A
Euler tracks (1 unit = 360/256 deg, XYZ order) to the matching
pose bones, and renders selected frames. If the decode is right,
the renders show a coherent human pose changing smoothly through
a wrestling move; a wrong unit/order/sign shows up as an
exploded or frozen figure.

Usage (Blender 4.x):
  blender -b --python yanm_blender_check.py -- \
      --glb test-ch10002.glb --yanm 00800000.yanm --outdir /tmp/yanmcheck

Requires yanm_decode.py + yanm.py on the path (same dir as this file).
"""

import argparse
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import bpy  # noqa: E402


def parse_args():
    argv = sys.argv[sys.argv.index("--") + 1:]
    ap = argparse.ArgumentParser()
    ap.add_argument("--glb", required=True)
    ap.add_argument("--yanm", required=True)
    ap.add_argument("--outdir", required=True)
    ap.add_argument("--frames", default="",
                    help="comma list of frames; default: 0,25,50,75,100%%")
    return ap.parse_args(argv)


def main():
    args = parse_args()
    from yanm_decode import load as load_yanm
    y = load_yanm(args.yanm)
    print(f"clip: {y.frame_count} frames, {len(y.bones)} bones")

    # Clean scene, import the GLB.
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=args.glb)
    arm = None
    for obj in bpy.context.scene.objects:
        if obj.type == "ARMATURE":
            arm = obj
            break
    if arm is None:
        raise RuntimeError("no armature imported from the GLB")
    bpy.context.view_layer.objects.active = arm

    # Build per-bone Euler keyframe tracks (Part A only).
    tracks = {}
    for b in y.bones:
        name = b["bone"]
        if not name:
            continue
        keys = y.euler_track(b, "part_a")
        if keys:
            tracks[name] = keys
    print(f"tracks: {len(tracks)} bones with Part A data")

    def sample(keys, frame):
        if frame <= keys[0][0]:
            return keys[0][1:]
        if frame >= keys[-1][0]:
            return keys[-1][1:]
        for i in range(len(keys) - 1):
            f0, f1 = keys[i][0], keys[i + 1][0]
            if f0 <= frame <= f1:
                t = 0.0 if f1 == f0 else (frame - f0) / (f1 - f0)
                return tuple(keys[i][1 + c] + t * (keys[i + 1][1 + c] -
                                                   keys[i][1 + c])
                             for c in range(3))
        return keys[-1][1:]

    # Camera + lights.
    cam_data = bpy.data.cameras.new("Cam")
    cam = bpy.data.objects.new("Cam", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    cam.location = (0.0, -4.6, 1.1)
    cam.rotation_euler = (math.radians(90), 0, 0)
    bpy.context.scene.camera = cam
    sun_data = bpy.data.lights.new("Sun", "SUN")
    sun_data.energy = 3.0
    sun = bpy.data.objects.new("Sun", sun_data)
    bpy.context.scene.collection.objects.link(sun)
    sun.location = (2, -3, 5)
    bpy.context.scene.world = bpy.data.worlds.new("W")
    bpy.context.scene.world.use_nodes = True
    bg = bpy.context.scene.world.node_tree.nodes["Background"]
    bg.inputs[0].default_value = (0.08, 0.08, 0.1, 1.0)
    bg.inputs[1].default_value = 1.0
    scene = bpy.context.scene
    scene.render.engine = "BLENDER_EEVEE"
    scene.render.resolution_x = 480
    scene.render.resolution_y = 640
    scene.render.film_transparent = False

    if args.frames:
        frames = [int(x) for x in args.frames.split(",")]
    else:
        n = max(y.frame_count - 1, 1)
        frames = sorted({0, n // 4, n // 2, (3 * n) // 4, n})
    os.makedirs(args.outdir, exist_ok=True)

    for fr in frames:
        for pb in arm.pose.bones:
            keys = tracks.get(pb.name)
            if keys is None:
                continue
            rx, ry, rz = sample(keys, fr)
            pb.rotation_mode = "XYZ"
            pb.rotation_euler = (rx, ry, rz)
        bpy.context.view_layer.update()
        scene.render.filepath = os.path.join(
            args.outdir, f"f{fr:04d}.png")
        bpy.ops.render.render(write_still=True)
        print(f"rendered frame {fr}")
    print("done")


if __name__ == "__main__":
    main()
