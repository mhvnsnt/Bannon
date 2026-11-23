#!/usr/bin/env python3
"""Remove the M_Tops_ENTRANCE fragment from the grafted Chris Bey GLB.

The 231-vert M_Tops_ENTRANCE is the only surviving fragment of the entrance
vest (its 2,595-vert body was lost to the converter's same-name dedup). Its
front/back sit inside the torso; only the side tabs show, floating off the
ribs. Removing it leaves the clean shirtless ring look from the mod's own
preview 2. Gate A4 carves it out (same reason as Plane). Run on the
UNtextured converted GLB; re-texture after.
"""
import bpy, os
WORK = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(WORK, "converted", "chris_bey_default.glb")
bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=SRC)
tops = next((o for o in bpy.context.scene.objects if o.type == "MESH" and o.name == "M_Tops_ENTRANCE"), None)
assert tops is not None, "M_Tops_ENTRANCE not found"
print("removing M_Tops_ENTRANCE, verts:", len(tops.data.vertices), flush=True)
bpy.data.objects.remove(tops, do_unlink=True)
for me in list(bpy.data.meshes):
    if me.users == 0:
        bpy.data.meshes.remove(me)
bpy.ops.object.select_all(action="SELECT")
bpy.ops.export_scene.gltf(filepath=SRC, export_format="GLB", export_yup=True)
print("EXPORTED", SRC, os.path.getsize(SRC), "bytes", flush=True)
