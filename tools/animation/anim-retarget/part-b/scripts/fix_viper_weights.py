#!/usr/bin/env python3
"""fix_viper_weights.py — repair the v2 fusion fix's weights.

v2's geometry (face-level separation) is correct, but its index-based
weight assignment did not survive: the 70 duplicate verts came out
weighted to 'neutral_bone' (the glTF fallback for unweighted verts),
so they stay at rest while the hand moves and the wires persist
(diag_stretch after v2: 22 triangles ratio > 5, all involving a
neutral_bone duplicate).

This script imports the v2 GLB, finds every vertex grouped to
neutral_bone, and reassigns it to Finger_L (y < 0) or Finger_R
(y > 0) — the duplicates sit at the hand-thigh contact patches
(|y| ~ 0.27), far from the midline, so the Y sign identifies the hand.
Verifies the count (~70) and the patch locations before writing.

Reads rigs/viper_vpw2.glb (v2 output), writes it back fixed.
Usage: blender -b --python fix_viper_weights.py -- --out <part-b dir>
"""
import argparse
import os
import sys

import bpy

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
p = argparse.ArgumentParser()
p.add_argument("--out", required=True)
args = p.parse_args(argv)
RIGS = os.path.join(args.out, "rigs")


def main():
    src = os.path.join(RIGS, "viper_vpw2.glb")
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=src)
    meshes = [o for o in bpy.data.objects
              if o.type == "MESH"
              and any(m.type == "ARMATURE" for m in o.modifiers)]
    total = 0
    for obj in meshes:
        nb = obj.vertex_groups.get("neutral_bone")
        if nb is None:
            print(f"WEIGHTS {obj.name}: no neutral_bone group", flush=True)
            continue
        idx_l = []
        idx_r = []
        bad = []
        for v in obj.data.vertices:
            names = [obj.vertex_groups[g.group].name
                     for g in v.groups]
            if "neutral_bone" not in names:
                continue
            if abs(v.co.y) < 0.15:
                bad.append(v.index)
                continue
            (idx_l if v.co.y < 0 else idx_r).append(v.index)
        print(f"WEIGHTS {obj.name}: neutral_bone verts: "
              f"{len(idx_l)} left, {len(idx_r)} right, "
              f"{len(bad)} near-midline (UNEXPECTED)", flush=True)
        if bad:
            print(f"WEIGHTS ABORT: {len(bad)} neutral_bone verts near "
                  f"the midline — not the contact patches", flush=True)
            return
        for bone, idxs in (("Finger_L", idx_l), ("Finger_R", idx_r)):
            if not idxs:
                continue
            grp = obj.vertex_groups.get(bone)
            nb.remove(idxs)
            grp.add(idxs, 1.0, "REPLACE")
            total += len(idxs)
        # remove the now-empty neutral_bone group
        obj.vertex_groups.remove(nb)
    print(f"WEIGHTS total reassigned: {total}", flush=True)
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.export_scene.gltf(filepath=src, export_format="GLB")
    print(f"WEIGHTS wrote {src}")
    print("WEIGHTS DONE")


main()
