#!/usr/bin/env python3
"""Survey No Mercy CAW head OBJs: render each front view with a UV-gradient
material (shape check) + a face texture (face-map check).
Usage (inside Blender):
  blender -b --python survey_caw.py -- <caw_dir> <face_png> <out_prefix> <ids...>
"""
import bpy, sys, os, math
from mathutils import Vector

argv = sys.argv[sys.argv.index("--") + 1:]
CAW_DIR, FACE_PNG, OUT = argv[0], argv[1], argv[2]
IDS = argv[3:]

grad = bpy.data.images.new('uvgrad', 256, 256)
px = []
for y in range(256):
    for x in range(256):
        px.extend([x / 255.0, y / 255.0, 0.5, 1.0])
grad.pixels = px
face_img = bpy.data.images.load(FACE_PNG)

def make_mat(name, img):
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    bsdf = m.node_tree.nodes['Principled BSDF']
    tn = m.node_tree.nodes.new('ShaderNodeTexImage')
    tn.image = img
    tn.interpolation = 'Closest'
    m.node_tree.links.new(tn.outputs['Color'], bsdf.inputs['Base Color'])
    return m

grad_mat = make_mat('grad', grad)
face_mat = make_mat('face', face_img)

scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.render.resolution_x = 512
scene.render.resolution_y = 512
scene.render.film_transparent = True
scene.world = bpy.data.worlds.new("W")
scene.world.use_nodes = True
scene.world.node_tree.nodes["Background"].inputs[0].default_value = (0.12, 0.12, 0.14, 1)

def setup_lights_cam():
    ld = bpy.data.lights.new("sun", 'SUN'); ld.energy = 3.0
    lo = bpy.data.objects.new("sun", ld)
    bpy.context.collection.objects.link(lo)
    lo.rotation_euler = (math.radians(50), 0, math.radians(30))
    cd = bpy.data.cameras.new("cam"); cd.lens = 50
    cd.clip_start = 0.01; cd.clip_end = 100.0
    co = bpy.data.objects.new("cam", cd)
    bpy.context.collection.objects.link(co)
    scene.camera = co
    return co

for cid in IDS:
    path = os.path.join(CAW_DIR, 'model_%s.obj' % cid)
    bpy.ops.object.select_all(action='SELECT')
    bpy.ops.object.delete()
    co = setup_lights_cam()
    bpy.ops.wm.obj_import(filepath=path)
    meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
    o = meshes[0]
    mn = Vector((1e9, 1e9, 1e9)); mx = Vector((-1e9, -1e9, -1e9))
    for c in o.bound_box:
        w = o.matrix_world @ Vector(c)
        mn.x = min(mn.x, w.x); mn.y = min(mn.y, w.y); mn.z = min(mn.z, w.z)
        mx.x = max(mx.x, w.x); mx.y = max(mx.y, w.y); mx.z = max(mx.z, w.z)
    H = mx.z - mn.z
    cx, cy, cz = (mn.x + mx.x) / 2, (mn.y + mx.y) / 2, (mn.z + mx.z) / 2
    o.location.x -= cx; o.location.y -= cy; o.location.z -= cz
    bpy.context.view_layer.update()
    target = Vector((0, 0, 0))
    dist = H * 2.2
    co.location = Vector((0, -dist, 0))
    d = target - co.location
    co.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()
    o.data.materials.clear()
    o.data.materials.append(grad_mat)
    scene.render.filepath = "%s_%s_grad.png" % (OUT, cid)
    bpy.ops.render.render(write_still=True)
    o.data.materials.clear()
    o.data.materials.append(face_mat)
    scene.render.filepath = "%s_%s_face.png" % (OUT, cid)
    bpy.ops.render.render(write_still=True)
    print("CAW %s: H=%.2f verts=%d done" % (cid, H, len(o.data.vertices)))
print("=== SURVEY DONE ===")
