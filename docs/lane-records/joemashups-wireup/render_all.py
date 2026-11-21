"""Batch-render all JOEMASHUPS GLBs to front-view PNG proofs in ONE Blender
process (amortizes startup; same scene setup as tools/mcd2glb/render_glb.py:
EEVEE, 3/4 front view, 768x1024, ground plane, sun + fill).

Usage: blender -b --python render_all.py -- <glb_dir> <out_dir>
"""
import math, os, sys, glob
import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB_DIR, OUT_DIR = argv[0], argv[1]
os.makedirs(OUT_DIR, exist_ok=True)

# --- static scene (built once) ---
bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.render.resolution_x = 768
scene.render.resolution_y = 1024
scene.render.image_settings.file_format = 'PNG'
scene.world = bpy.data.worlds.new('World')
scene.world.use_nodes = True
scene.world.node_tree.nodes['Background'].inputs[0].default_value = (0.05, 0.05, 0.08, 1)
scene.world.node_tree.nodes['Background'].inputs[1].default_value = 1.0

bpy.ops.mesh.primitive_plane_add(size=20, location=(0, 0, 0))
plane = bpy.context.active_object
mat = bpy.data.materials.new('Ground')
mat.use_nodes = True
mat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.12, 0.12, 0.14, 1)
plane.data.materials.append(mat)

bpy.ops.object.light_add(type='SUN', location=(3, -4, 6))
sun = bpy.context.active_object
sun.data.energy = 3.0
sun.rotation_euler = (math.radians(50), math.radians(10), math.radians(35))
bpy.ops.object.light_add(type='AREA', location=(-4, -3, 3))
fill = bpy.context.active_object
fill.data.energy = 400
fill.data.shape = 'DISK'
fill.rotation_euler = (math.radians(70), 0, math.radians(-50))

bpy.ops.object.camera_add(location=(0, -5, 2))
cam = bpy.context.active_object
scene.camera = cam
cam.data.lens = 50

STATIC = {plane.name, sun.name, fill.name, cam.name}

def purge_imported():
    for o in list(bpy.context.scene.objects):
        if o.name not in STATIC:
            bpy.data.objects.remove(o, do_unlink=True)
    # purge orphan data blocks so the next import starts clean
    for coll in (bpy.data.meshes, bpy.data.armatures, bpy.data.materials,
                 bpy.data.images):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)

files = sorted(glob.glob(os.path.join(GLB_DIR, "*.glb")))
print(f"batch render: {len(files)} GLBs")
for glb in files:
    name = os.path.splitext(os.path.basename(glb))[0]
    out = os.path.join(OUT_DIR, name + "_front.png")
    if os.path.exists(out):
        print(f"skip {name} (already rendered)")
        continue
    purge_imported()
    bpy.ops.import_scene.gltf(filepath=glb)
    meshes = [o for o in bpy.context.scene.objects
              if o.type == 'MESH' and o.name != 'Icosphere'
              and o.parent is not None]
    if not meshes:
        print(f"WARN {name}: no meshes after import")
        continue
    corners = []
    for o in meshes:
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]; ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2,
                     (min(zs)+max(zs))/2))
    offset = Vector((-center.x, -center.y, -min(zs)))
    for o in bpy.context.scene.objects:
        if o.parent is None and o.name not in STATIC:
            o.location += offset
    height = max(zs) - min(zs)
    center = Vector((0, 0, height / 2))
    dist = height * 1.9
    cam.location = Vector((dist*0.45, -dist*0.85, height*0.62))
    direction = center - cam.location
    cam.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
    scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print(f"rendered {out}")
print("batch render DONE")
