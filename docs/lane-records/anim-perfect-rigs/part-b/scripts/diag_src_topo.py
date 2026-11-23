#!/usr/bin/env python3
"""diag_src_topo.py — is the finger-thigh fusion pre-existing in the
SOURCE Viper mesh, or introduced by my build/export? Same topology
check as diag_topo.py but on the SOURCE Viper GLB (Mixamo bone
names) + on Bannon native (control — no wires in pose2).
Usage: blender -b --python diag_src_topo.py -- --out <part-b dir>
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
WS = "/home/hatch/workspace"


def topo(path, tag, stray_idx, finger_names):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=path)
    mesh = next(o for o in bpy.data.objects
                if o.type == "MESH"
                and any(m.type == "ARMATURE" for m in o.modifiers))
    nbrs = {}
    for e in mesh.data.edges:
        nbrs.setdefault(e.vertices[0], set()).add(e.vertices[1])
        nbrs.setdefault(e.vertices[1], set()).add(e.vertices[0])
    print(f"TOPO {tag}:", flush=True)
    for idx in stray_idx:
        v = mesh.data.vertices[idx]
        nb = {}
        for n in nbrs.get(idx, ()):
            for g in mesh.data.vertices[n].groups:
                nm = mesh.vertex_groups[g.group].name
                if any(fn in nm for fn in finger_names):
                    nb["FINGER"] = nb.get("FINGER", 0) + 1
                elif "UpLeg" in nm or "Leg" in nm or "Hips" in nm:
                    nb["LEG"] = nb.get("LEG", 0) + 1
        print(f"  idx={idx} co={tuple(round(c,3) for c in v.co)} "
              f"neighbour-classes={nb}", flush=True)


def main():
    # source Viper stray verts (from diag_stray): 485-500, 1101-1105
    topo(f"{WS}/bannon-wave3e/assets/models/VIPER.glb", "viper SOURCE",
         [485, 486, 487, 492, 493],
         ("HandMiddle", "HandIndex", "HandRing", "HandPinky",
          "HandThumb", "bone_1"))
    # Bannon native stray verts (from diag_stray): 8606-8660
    topo(os.path.join(RIGS, "bannon_vpw2.glb"), "bannon NATIVE",
         [8606, 8609, 8626, 8629],
         ("Finger_",))
    print("SRC TOPO DONE")


main()
