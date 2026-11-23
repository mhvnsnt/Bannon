#!/usr/bin/env python3
"""fix_viper_fusion.py — split Viper's fused finger-thigh contact
patches (a defect of the SOURCE mesh, confirmed by diag_src_topo.py:
the source mesh itself has edges connecting fingertip verts to thigh
verts; the patch verts are weighted ~0.94 to the thigh, so when the
arm bends the finger-patch triangles stretch into 0.3 m wires).

For each patch vertex (edge-neighbours on BOTH the finger side and
the leg side), bmesh vert_separate() duplicates it: the finger-side
edges/faces get a new vertex weighted Finger_L/R 1.0, the original
keeps its thigh weights. At rest the copies coincide (no visible
change); when the hand moves, the surfaces separate cleanly.

Reads rigs/viper_vpw2.glb, writes rigs/viper_vpw2.glb (original kept
as rigs/viper_vpw2_prefusion.glb). Also prints a patch census.
Usage: blender -b --python fix_viper_fusion.py -- --out <part-b dir>
"""
import argparse
import os
import shutil
import sys

import bmesh
import bpy

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
p = argparse.ArgumentParser()
p.add_argument("--out", required=True)
args = p.parse_args(argv)
RIGS = os.path.join(args.out, "rigs")

FINGER = ("Finger_L", "Finger_R", "Hand_L", "Hand_R")
LEG = ("UpLeg_L", "UpLeg_R", "Leg_L", "Leg_R", "Hips")


def side_of(groups):
    """Return ('finger', bone) / ('leg', bone) / None for a vertex's
    group list [(name, weight), ...] by its largest-weight group."""
    if not groups:
        return None
    name = max(groups, key=lambda g: g[1])[0]
    if name in FINGER:
        return ("finger", name)
    if name in LEG:
        return ("leg", name)
    return None


def main():
    src = os.path.join(RIGS, "viper_vpw2.glb")
    shutil.copy2(src, os.path.join(RIGS, "viper_vpw2_prefusion.glb"))
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=src)
    arm = next(o for o in bpy.data.objects if o.type == "ARMATURE")
    meshes = [o for o in bpy.data.objects
              if o.type == "MESH"
              and any(m.type == "ARMATURE" for m in o.modifiers)]
    total_splits = 0
    for obj in meshes:
        me = obj.data
        # group list per vertex (native names)
        vgroups = []
        for v in me.vertices:
            vgroups.append([(obj.vertex_groups[g.group].name, g.weight)
                            for g in v.groups])
        # neighbour sides per vertex
        nbrs = {}
        for e in me.edges:
            nbrs.setdefault(e.vertices[0], set()).add(e.vertices[1])
            nbrs.setdefault(e.vertices[1], set()).add(e.vertices[0])
        # patch vertices: neighbours on BOTH finger and leg sides
        patch = {}
        for i, nb in nbrs.items():
            sides = set()
            finger_bone = None
            for n in nb:
                s = side_of(vgroups[n])
                if s:
                    sides.add(s[0])
                    if s[0] == "finger":
                        finger_bone = s[1]
            if sides == {"finger", "leg"}:
                patch[i] = finger_bone
        if not patch:
            continue
        print(f"FUSION {obj.name}: {len(patch)} patch verts", flush=True)
        # bmesh split
        bm = bmesh.new()
        bm.from_mesh(me)
        bm.verts.ensure_lookup_table()
        bm.edges.ensure_lookup_table()
        splits = []  # (new_bmesh_index, finger_bone, orig_index)
        for i, fb in patch.items():
            bm.verts.ensure_lookup_table()
            bv = bm.verts[i]
            # finger-side edges: other end is finger-side
            fedg = []
            for e in bv.link_edges:
                other = e.other_vert(bv)
                if other.index >= len(vgroups):
                    # other end is a duplicate made by an earlier
                    # split -> it is a finger-side copy
                    fedg.append(e)
                    continue
                s = side_of(vgroups[other.index])
                if s and s[0] == "finger":
                    fedg.append(e)
            if not fedg or len(fedg) == len(bv.link_edges):
                continue
            res = bmesh.utils.vert_separate(bv, fedg)
            if isinstance(res, (list, tuple)):
                cands = [v for v in res if v is not bv]
                newv = cands[0] if cands else res[0]
            else:
                newv = res
            bm.verts.ensure_lookup_table()
            # finger bone: use the Finger_* bone (not Hand) for the tip
            bone = "Finger_L" if "L" in fb else "Finger_R"
            splits.append((newv.index, bone, i))
        print(f"FUSION {obj.name}: split {len(splits)} verts", flush=True)
        total_splits += len(splits)
        bm.to_mesh(me)
        bm.free()
        # re-apply weights: duplicates -> Finger 1.0; originals keep
        # their recorded groups (re-applied explicitly, since to_mesh
        # rebuilds the mesh and new verts carry no groups)
        for new_idx, bone, orig_idx in splits:
            grp = obj.vertex_groups.get(bone)
            if grp is None:
                grp = obj.vertex_groups.new(name=bone)
            grp.add([new_idx], 1.0, "REPLACE")
            # original: re-apply its recorded groups (defensive)
            for name, w in vgroups[orig_idx]:
                g = obj.vertex_groups.get(name)
                if g is not None:
                    g.add([orig_idx], w, "REPLACE")
    print(f"FUSION total splits: {total_splits}", flush=True)
    # export
    bpy.ops.object.select_all(action="SELECT")
    out = os.path.join(RIGS, "viper_vpw2.glb")
    bpy.ops.export_scene.gltf(filepath=out, export_format="GLB")
    print(f"FUSION wrote {out}")
    print("FUSION DONE")


main()
