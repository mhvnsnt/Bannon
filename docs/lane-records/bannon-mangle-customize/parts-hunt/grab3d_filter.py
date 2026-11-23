"""Grab3D fence -> strands-only: delete post cylinders (posts at x=+/-1.25,
radius 0.06 m) plus a margin, keep the 4 barbed strands.
Fence axes: length along X (-2.5..2.5), up is +Y, thin in Z.
Preserves the single PBR material/textures (same mesh, faces removed).
Usage: xvfb-run -a blender -b --python grab3d_filter.py
"""
import os

import bpy

PARTS = "/home/hatch/workspace/bannon-mangle-customize/parts"

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(
    filepath=os.path.join(PARTS, "barbed_wire_fence_grab3d.glb"))
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
for o in meshes:
    print(f"imported: {o.name} verts={len(o.data.vertices)} "
          f"tris={len(o.data.polygons)}", flush=True)
# keep only the fence body mesh; drop anything else (e.g. scale refs)
for o in meshes:
    if "fence" not in o.name.lower():
        print(f"dropping non-fence object: {o.name}", flush=True)
        bpy.data.objects.remove(o, do_unlink=True)
mesh = [o for o in bpy.context.scene.objects if o.type == "MESH"][0]
print(f"fence mesh: {mesh.name} verts={len(mesh.data.vertices)} "
      f"tris={len(mesh.data.polygons)}", flush=True)

bpy.context.view_layer.objects.active = mesh
mesh.select_set(True)
bpy.ops.object.mode_set(mode="EDIT")
bpy.ops.mesh.select_all(action="DESELECT")
bpy.ops.object.mode_set(mode="OBJECT")
# NOTE: Blender converts glTF Y-up to Z-up on import, so in Blender space
# the fence length is X, UP is Z, thin axis is Y. Post cylinders are
# tested in the horizontal (X, Y) plane.
r2 = 0.10 ** 2
n_sel = 0
for v in mesh.data.vertices:
    x, y, z = v.co
    if (x + 1.25) ** 2 + y ** 2 < r2 or (x - 1.25) ** 2 + y ** 2 < r2:
        v.select = True
        n_sel += 1
print(f"selected {n_sel} post-region verts", flush=True)
bpy.ops.object.mode_set(mode="EDIT")
bpy.ops.mesh.delete(type="VERT")
bpy.ops.object.mode_set(mode="OBJECT")
# purge orphan verts left behind
bpy.ops.object.mode_set(mode="EDIT")
bpy.ops.mesh.select_all(action="SELECT")
bpy.ops.mesh.delete_loose()
bpy.ops.object.mode_set(mode="OBJECT")
print(f"after filter: verts={len(mesh.data.vertices)} "
      f"tris={len(mesh.data.polygons)}", flush=True)
mesh.name = "barbed_wire_strands"
out = os.path.join(PARTS, "barbed_wire_strands_grab3d.glb")
bpy.ops.object.select_all(action="SELECT")
bpy.ops.export_scene.gltf(filepath=out, export_format="GLB",
                          use_selection=True)
print(f"barbed_wire_strands_grab3d: exported {os.path.getsize(out)} bytes",
      flush=True)
print("GRAB3D FILTER DONE", flush=True)
