import bpy

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath="/home/hatch/workspace/nakamura-side-by-side/work/koc2-model/nakamura.glb")
bpy.ops.import_scene.gltf(filepath="/home/hatch/workspace/nakamura-side-by-side/work/models/BANNON_repaired.glb")

for o in bpy.data.objects:
    if o.type == "ARMATURE":
        print(f"ARMATURE obj={o.name} data={o.data.name} nbones={len(o.data.bones)}")
    if o.type == "MESH":
        mods = [(m.type, m.object.name if getattr(m, 'object', None) else None)
                for m in o.modifiers]
        parent = o.parent.name if o.parent else None
        print(f"MESH obj={o.name} parent={parent} modifiers={mods}")
