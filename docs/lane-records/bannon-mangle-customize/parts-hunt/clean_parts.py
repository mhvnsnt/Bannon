"""Clean re-export of the v1 skinned parts (chain, mask, jacket):
strip the armature + full skeleton, drop the phantom Icosphere that
Blender's glTF importer spawns for these skinned files, export mesh-only.
Also documents the clear() quirk: ops-based delete does NOT remove the
importer-spawned Icosphere; bpy.data.objects.remove() does.
Usage: xvfb-run -a blender -b --python clean_parts.py
"""
import os

import bpy

PARTS = "/home/hatch/workspace/bannon-mangle-customize/parts"


def bulletproof_clear():
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images, bpy.data.armatures,
                 bpy.data.worlds):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def clean(src_name, keep_names, out_name):
    bulletproof_clear()
    bpy.ops.import_scene.gltf(filepath=os.path.join(PARTS, src_name))
    print(f"{out_name}: imported objects: "
          f"{[(o.type, o.name) for o in bpy.context.scene.objects]}",
          flush=True)
    # ops-based clear does NOT remove the importer Icosphere; prove + fix
    bpy.ops.object.select_all(action="DESELECT")
    for o in list(bpy.context.scene.objects):
        if o.type != "MESH" or o.name not in keep_names:
            bpy.data.objects.remove(o, do_unlink=True)
    keep = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    for o in keep:
        for m in list(o.modifiers):
            if m.type == "ARMATURE":
                o.modifiers.remove(m)
    print(f"{out_name}: kept {[o.name for o in keep]} "
          f"verts={[len(o.data.vertices) for o in keep]}", flush=True)
    bpy.ops.object.select_all(action="SELECT")
    out = os.path.join(PARTS, out_name + ".glb")
    bpy.ops.export_scene.gltf(filepath=out, export_format="GLB",
                              use_selection=True)
    print(f"{out_name}: exported {os.path.getsize(out)} bytes", flush=True)
    return out


JOBS = [
    ("chain_jeff_hardy.glb", ["M_Chain"], "chain_jeff_hardy_clean"),
    ("mask_abyss_fallback.glb", ["M_Mask", "M_Mask2"],
     "mask_abyss_fallback_clean"),
    ("jacket_cactus_nowayout.glb", ["M_Jacket"], "jacket_cactus_nowayout_clean"),
]

for src, names, out in JOBS:
    try:
        clean(src, names, out)
    except Exception as e:
        print(f"{out}: FAILED {e!r}", flush=True)

print("CLEAN DONE", flush=True)
