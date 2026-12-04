# render_matdent.py — the 2K26 mat dent, driven by the mat's OWN bones.
# Pushes the centre bone down 0.08 m with a Gaussian falloff over the inner
# ring (the brick's dent model), renders the dented mat from a 3/4 top view.
# Also prints the dented surface height at the centre vs the edge.
# Usage: blender -b --python render_matdent.py -- <mat_glb> <out_png>
import sys, math
import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, OUT = argv[0], argv[1]

DENT_DEPTH = 0.08   # metres at the impact point (the brick's max)
SIGMA = 0.9         # Gaussian falloff radius (metres)
IMPACT = (0.6, -0.4)  # impact point in mat-local x/z (off-centre, like a slam)

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=GLB)

arm = None
for o in bpy.context.scene.objects:
    if o.type == 'ARMATURE':
        arm = o
        break
assert arm is not None, 'no armature'
# hide the GI proxy mesh (the brick removes it at load)
for o in bpy.context.scene.objects:
    if o.type == 'MESH' and ('GI' in o.name or 'gi' in o.name.lower()):
        o.hide_render = True
        o.hide_viewport = True

# bone rest positions in armature space (Blender: glTF x -> X, glTF z -> -Y)
bpy.context.view_layer.update()
moved = []
for pb in arm.pose.bones:
    if pb.name in ('_root', 'bone01'):
        continue
    head = arm.matrix_world @ pb.head
    # armature-space XZ (Blender x, -y) -> mat-local x/z
    lx, lz = head.x, -head.y
    d2 = (lx - IMPACT[0]) ** 2 + (lz - IMPACT[1]) ** 2
    dent = DENT_DEPTH * math.exp(-d2 / (2 * SIGMA * SIGMA))
    if dent > 0.001:
        # move the bone DOWN in armature space (Blender -Z). NOTE: pb.location
        # is in the PARENT BONE's space (bone axes, not world axes) — using it
        # moved the bones sideways. pb.matrix is in armature space, where Z
        # is world up, so translating its translation component moves the
        # bone straight down. (The three.js brick doesn't have this problem:
        # bone01's rotation is identity there, so bone.position.y is world Y.)
        m = pb.matrix.copy()
        m.translation.z -= dent
        pb.matrix = m
        moved.append((pb.name, round(lx, 2), round(lz, 2), round(dent, 3)))
print('dent: impact', IMPACT, 'depth', DENT_DEPTH, 'sigma', SIGMA)
print('moved bones:', moved)
bpy.context.view_layer.update()

# measure the dented surface at the NEAREST _ring_mat vertex to the impact
# (the mat's top grid is coarse — the nearest vertex is ~0.72 m away, so a
# fixed 0.5 m radius finds nothing). Only the _ring_mat mesh: the GI proxy
# and the converter's Icosphere bounds helper would corrupt the reading.
deps = bpy.context.evaluated_depsgraph_get()
best = (1e9, None); hi_e = -1e9
for o in bpy.context.scene.objects:
    if o.type != 'MESH' or o.name != '_ring_mat':
        continue
    ev = o.evaluated_get(deps)
    me = ev.to_mesh(); mw = ev.matrix_world
    for v in me.vertices:
        w = mw @ v.co
        lx, lz = w.x, -w.y
        d = math.hypot(lx - IMPACT[0], lz - IMPACT[1])
        if d < best[0]:
            best = (d, w.z)
        if math.hypot(lx, lz) > 2.5:
            hi_e = max(hi_e, w.z)
    ev.to_mesh_clear()
exp = DENT_DEPTH * math.exp(-best[0] ** 2 / (2 * SIGMA * SIGMA))
print('surface near impact: nearest vertex %.3f m away at z %.3f ; far surface %.3f ; '
      'dent shown %.3f m (Gaussian expects %.3f m)'
      % (best[0], best[1], hi_e, hi_e - best[1], exp))

# scene
bpy.ops.mesh.primitive_plane_add(size=30, location=(0, 0, -1.067))
g = bpy.context.active_object
gm = bpy.data.materials.new('Ground'); gm.use_nodes = True
gm.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.12, 0.12, 0.14, 1)
g.data.materials.append(gm)
w = bpy.data.worlds.new('World'); bpy.context.scene.world = w; w.use_nodes = True
w.node_tree.nodes['Background'].inputs['Color'].default_value = (0.10, 0.10, 0.13, 1)
sun = bpy.data.lights.new('Sun', 'SUN'); sun.energy = 3.0
so = bpy.data.objects.new('Sun', sun); so.location = (4, -5, 8)
so.rotation_euler = (math.radians(45), math.radians(10), math.radians(25))
bpy.context.collection.objects.link(so)

cam_data = bpy.data.cameras.new('Cam'); cam_data.lens = 50
cam = bpy.data.objects.new('Cam', cam_data)
bpy.context.collection.objects.link(cam)
bpy.context.scene.camera = cam
# low oblique view across the mat — a grazing angle makes the 8 cm dent
# read (its dip + shadow), where a top-down view hides it
cam.location = Vector((4.6, -4.6, 1.9))
tgt = Vector((0.6, 0.4, 1.0))   # the impact point (glTF (0.6,-0.4) -> Blender (0.6,+0.4))
d = tgt - cam.location
cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
scene.cycles.samples = 24
scene.cycles.use_denoising = True
scene.render.resolution_x = 1024
scene.render.resolution_y = 768
scene.render.image_settings.file_format = 'PNG'
scene.render.filepath = OUT
bpy.ops.render.render(write_still=True)
print('rendered', OUT)
print('DONE')
