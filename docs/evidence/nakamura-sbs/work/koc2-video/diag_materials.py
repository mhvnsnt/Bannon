import bpy, sys

def dump(tag):
    print(f"--- {tag} ---")
    for o in bpy.data.objects:
        if o.type != "MESH":
            continue
        mats = [m.name if m else None for m in o.data.materials]
        imgs = []
        for m in o.data.materials:
            if m and m.use_nodes:
                for n in m.node_tree.nodes:
                    if n.type == "TEX_IMAGE" and n.image:
                        imgs.append(n.image.name)
        print(f"mesh={o.name} mats={mats} images={imgs}")

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath="/home/hatch/workspace/nakamura-side-by-side/work/koc2-model/nakamura.glb")
dump("after nakamura import")
bpy.ops.import_scene.gltf(filepath="/home/hatch/workspace/nakamura-side-by-side/work/models/BANNON_repaired.glb")
dump("after BANNON import (2nd)")

# fresh scene, BANNON alone
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath="/home/hatch/workspace/nakamura-side-by-side/work/models/BANNON_repaired.glb")
dump("BANNON alone")
