#!/usr/bin/env python3
"""fix_viper_fusion_v2.py — complete fix for Viper's fused finger-thigh
contact, from the clean pre-fusion GLB.

v1 (vert_separate) left wires because (a) the glTF exporter MERGED
coincident split duplicates back into their originals, averaging the
weights (v501: Finger 0.5 + UpLeg 0.48), and (b) vert_separate moves a
face only when ALL its edges at the vertex are specified, so MIXED
triangles (2 finger verts + 1 thigh vert) stayed on the thigh copy
(diag_stretch: 25 triangles with area ratio > 5, worst 97x).

v2 (face-level separation): for every MIXED face (has both hand-side
and leg-side verts by largest-weight group), duplicate each leg-side
vertex FOR THAT FACE ONLY, jitter the duplicate 0.5 mm toward the
hand side (so the exporter cannot merge it back), and weight it
Finger_L/R 1.0. No face then spans the hand-thigh interface, no
triangles are deleted (no holes), and at rest the duplicates coincide
with the originals (invisible). Pure hand faces and pure thigh faces
are untouched.

Reads rigs/viper_vpw2_prefusion.glb, writes rigs/viper_vpw2.glb.
Usage: blender -b --python fix_viper_fusion_v2.py -- --out <part-b dir>
"""
import argparse
import os
import sys

import bmesh
import bpy
from mathutils import Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
p = argparse.ArgumentParser()
p.add_argument("--out", required=True)
args = p.parse_args(argv)
RIGS = os.path.join(args.out, "rigs")

HAND = ("Finger_L", "Finger_R", "Hand_L", "Hand_R", "ForeArm_L",
        "ForeArm_R")
LEG = ("UpLeg_L", "UpLeg_R", "Leg_L", "Leg_R", "Hips")
JITTER = 0.0005


def side_of(groups):
    if not groups:
        return None
    name = max(groups, key=lambda g: g[1])[0]
    if name in HAND:
        return ("hand", name)
    if name in LEG:
        return ("leg", name)
    return None


def main():
    src = os.path.join(RIGS, "viper_vpw2_prefusion.glb")
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=src)
    meshes = [o for o in bpy.data.objects
              if o.type == "MESH"
              and any(m.type == "ARMATURE" for m in o.modifiers)]
    total_faces = 0
    total_dups = 0
    for obj in meshes:
        me = obj.data
        vgroups = [[(obj.vertex_groups[g.group].name, g.weight)
                    for g in v.groups] for v in me.vertices]
        vside = [side_of(g) for g in vgroups]
        bm = bmesh.new()
        bm.from_mesh(me)
        uv_layer = bm.loops.layers.uv.active
        # collect mixed faces first (do not mutate while iterating)
        mixed = []
        for f in bm.faces:
            sides = set()
            hand_bone = None
            for v in f.verts:
                s = vside[v.index]
                if s:
                    sides.add(s[0])
                    if s[0] == "hand":
                        hand_bone = s[1]
            if sides == {"hand", "leg"}:
                mixed.append((f, hand_bone))
        print(f"FUSION2 {obj.name}: {len(mixed)} mixed faces", flush=True)
        total_faces += len(mixed)
        dups = []  # (new_bmesh_index, finger_bone)
        for f, hand_bone in mixed:
            bone = "Finger_L" if "L" in hand_bone else "Finger_R"
            jy = -JITTER if "L" in hand_bone else JITTER
            # copy face data before removing
            mat = f.material_index
            smooth = f.smooth
            uvs = [loop[uv_layer].uv.copy() for loop in f.loops] \
                if uv_layer else None
            new_verts = []
            for v in f.verts:
                s = vside[v.index]
                if s and s[0] == "leg":
                    co = Vector(v.co)
                    co.y += jy
                    nv = bm.verts.new(co)
                    bm.verts.ensure_lookup_table()
                    dups.append((nv.index, bone))
                    new_verts.append(nv)
                else:
                    new_verts.append(v)
            if len(set(new_verts)) < 3:
                continue
            bm.faces.remove(f)
            nf = bm.faces.new(new_verts)
            nf.material_index = mat
            nf.smooth = smooth
            if uvs is not None:
                for loop, uv in zip(nf.loops, uvs):
                    loop[uv_layer].uv = uv
        print(f"FUSION2 {obj.name}: {len(dups)} duplicate verts",
              flush=True)
        total_dups += len(dups)
        bm.to_mesh(me)
        bm.free()
        for new_idx, bone in dups:
            grp = obj.vertex_groups.get(bone)
            if grp is None:
                grp = obj.vertex_groups.new(name=bone)
            grp.add([new_idx], 1.0, "REPLACE")
    print(f"FUSION2 total: {total_faces} mixed faces, "
          f"{total_dups} duplicates", flush=True)
    bpy.ops.object.select_all(action="SELECT")
    out = os.path.join(RIGS, "viper_vpw2.glb")
    bpy.ops.export_scene.gltf(filepath=out, export_format="GLB")
    print(f"FUSION2 wrote {out}")
    print("FUSION2 DONE")


main()
