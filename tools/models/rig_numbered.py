"""CPU auto-rig for the four Numbered No Mercy drop-ins (Blender 4.0.2, no GPU).

Pipeline: import GLB (22 texture-named meshes) -> classify each part to its
nearest bone segment (rigid, 100% weight) -> join -> weld doubles (seam verts
get a 50/50 blend between the two parts that meet) -> recenter (feet on ground
at origin) -> build a Mixamo-named humanoid armature from bbox proportions ->
parent (keeping the rigid groups) -> pose test render -> clear pose -> export
rigged GLB.

NOTE: Blender automatic weights (heat diffusion) were tried FIRST and FAILED on
this mesh — catastrophic smearing in the pose test (limbs touch the torso, thighs
touch each other, heat bleeds everywhere). See the handoff doc for the proof
renders. Rigid part assignment is the source game's own rigging model (No Mercy
models are rigid segments) and is the correct CPU approach for these meshes.

Usage: blender -b --python rig_numbered.py -- <in.glb> <out.glb> <render_prefix>
"""
import bpy, sys, os, math
from mathutils import Vector

argv = sys.argv[sys.argv.index("--") + 1:]
IN_PATH, OUT_PATH, RENDER_PREFIX = argv[0], argv[1], argv[2]

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete()

print(f"=== RIG {IN_PATH} -> {OUT_PATH} ===")
bpy.ops.import_scene.gltf(filepath=IN_PATH)
meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
print(f"imported {len(meshes)} meshes, {sum(len(o.data.vertices) for o in meshes)} verts")

# --- RIGID PART ASSIGNMENT (not heat weights) ---
# WHY: Blender automatic weights (heat diffusion) were tried first and FAILED on
# this mesh — the pose test (see handoff) shows catastrophic smearing: the limbs
# hang touching the torso and the thighs touch each other, so heat bleeds across
# every gap and verts end up with 5+ influences. Rotating the shin 100 deg drags
# a sheet of torso with it. That is unusable, and it is exactly the failure the
# repo's MODEL_RIGGING.md warns about for hand-written skinners.
# The CORRECT approach for THESE meshes is the source game's own: No Mercy models
# are rigid segments. Each of the 22 meshes is one body part; assign each mesh
# 100% to its nearest bone segment. No smearing is possible (each part moves
# rigidly with its bone), and the weld step below gives seam verts a 50/50 blend
# between the two parts that meet there, so joints don't tear.
# Per-mesh groups must be created BEFORE the join (join merges groups by name).
def seg_dist(p, a, b):
    ab = b - a
    t = max(0.0, min(1.0, (p - a).dot(ab) / ab.length_squared))
    return (p - (a + t * ab)).length

# bone layout (same proportions as the armature built below) — needed now, before
# the join, to classify each part. Model faces -Y; character's LEFT is +X.
# H comes from the union bbox, computed FIRST (SEGMENTS needs it).
_mn = Vector((1e9,1e9,1e9)); _mx = Vector((-1e9,-1e9,-1e9))
for o in meshes:
    for c in o.bound_box:
        w = o.matrix_world @ Vector(c)
        _mn.x=min(_mn.x,w.x); _mn.y=min(_mn.y,w.y); _mn.z=min(_mn.z,w.z)
        _mx.x=max(_mx.x,w.x); _mx.y=max(_mx.y,w.y); _mx.z=max(_mx.z,w.z)
_cx, _cy, _z0 = (_mn.x+_mx.x)/2, (_mn.y+_mx.y)/2, _mn.z
H = _mx.z - _mn.z
print(f"union bbox H={H:.4f} centre=({_cx:.4f},{_cy:.4f}) z0={_z0:.4f}")
F = -1.0
def P(x, y, zfrac):
    return Vector((x*H, y*H, zfrac*H))
SEGMENTS = [  # (bone, head, tail) — order is the tie-break priority (spine first)
    ('Hips', P(0,0,0.52), P(0,0,0.58)),
    ('Spine', P(0,0,0.58), P(0,0,0.68)),
    ('Spine1', P(0,0,0.68), P(0,0,0.77)),
    ('Spine2', P(0,0,0.77), P(0,0,0.83)),
    ('Neck', P(0,0,0.83), P(0,0,0.88)),
    ('Head', P(0,0,0.88), P(0,0,0.97)),
    ('LeftShoulder', P(0,0,0.82), P(0.11,0,0.82)),
    ('RightShoulder', P(0,0,0.82), P(-0.11,0,0.82)),
    ('LeftArm', P(0.11,0,0.82), P(0.135,0,0.62)),
    ('RightArm', P(-0.11,0,0.82), P(-0.135,0,0.62)),
    ('LeftForeArm', P(0.135,0,0.62), P(0.14,0,0.47)),
    ('RightForeArm', P(-0.135,0,0.62), P(-0.14,0,0.47)),
    ('LeftHand', P(0.14,0,0.47), P(0.14,0,0.40)),
    ('RightHand', P(-0.14,0,0.47), P(-0.14,0,0.40)),
    ('LeftUpLeg', P(0.05,0,0.52), P(0.052,0,0.28)),
    ('RightUpLeg', P(-0.05,0,0.52), P(-0.052,0,0.28)),
    ('LeftLeg', P(0.052,0,0.28), P(0.055,0,0.06)),
    ('RightLeg', P(-0.052,0,0.28), P(-0.055,0,0.06)),
    ('LeftFoot', P(0.055,0,0.06), P(0.055,F*0.05,0.02)),
    ('RightFoot', P(-0.055,0,0.06), P(-0.055,F*0.05,0.02)),
    ('LeftToeBase', P(0.055,F*0.05,0.02), P(0.055,F*0.09,0.015)),
    ('RightToeBase', P(-0.055,F*0.05,0.02), P(-0.055,F*0.09,0.015)),
]
# NOTE: centroids are computed in the RECENTERED frame (shift by the union bbox
# centre / z0 computed above) so they line up with the SEGMENTS coordinates.
for o in meshes:
    om = Vector((1e9,1e9,1e9)); ox = Vector((-1e9,-1e9,-1e9))
    for c in o.bound_box:
        w = o.matrix_world @ Vector(c)
        om.x=min(om.x,w.x); om.y=min(om.y,w.y); om.z=min(om.z,w.z)
        ox.x=max(ox.x,w.x); ox.y=max(ox.y,w.y); ox.z=max(ox.z,w.z)
    cen = (om+ox)/2 - Vector((_cx,_cy,_z0))
    # nearest segment; ties (within 5%) go to the earlier bone in SEGMENTS order
    best, bestd = None, 1e9
    for name, a, b in SEGMENTS:
        d = seg_dist(cen, a, b)
        if d < bestd * 0.95:
            best, bestd = name, d
    vg = o.vertex_groups.new(name=best)
    vg.add([v.index for v in o.data.vertices], 1.0, 'REPLACE')
    print(f"  part {o.name}: cen=({cen.x:.3f},{cen.y:.3f},{cen.z:.3f}) -> {best} (d={bestd:.4f})")

# --- join into one mesh (active = largest; groups merge by name) ---
meshes.sort(key=lambda o: len(o.data.vertices), reverse=True)
active = meshes[0]
bpy.context.view_layer.objects.active = active
for o in meshes:
    o.select_set(True)
bpy.ops.object.join()
mesh = bpy.context.view_layer.objects.active
print(f"joined: {len(mesh.data.vertices)} verts, {len(mesh.data.materials)} materials")
# bake object rotation/scale into geometry so armature + mesh share clean transforms
bpy.ops.object.transform_apply(location=False, rotation=True, scale=True)

# --- weld coincident verts ---
# The N64 meshes are a flat-shaded triangle soup: every triangle carries its own
# verts. Welding merges the coincident corners (2364 -> ~424 verts) WITHOUT
# changing any triangle: the geometry is identical, only the indexing changes.
# Loop normals are preserved per-face, so the faceted look survives (verified in
# the rest render). SIDE EFFECT WE WANT: a vert shared by two parts (e.g. the
# elbow seam) now carries BOTH parts' groups at 1.0 each, which normalises to a
# 50/50 blend — a one-ring blend zone at each joint, so parts don't tear apart.
bpy.ops.object.mode_set(mode='EDIT')
bpy.ops.mesh.select_all(action='SELECT')
_before = len(mesh.data.vertices)
bpy.ops.mesh.remove_doubles(threshold=0.0001)
bpy.ops.object.mode_set(mode='OBJECT')
print(f"remove_doubles: {_before} -> {len(mesh.data.vertices)} verts")

# --- recenter: bbox centre x/y to 0, feet (zmin) to 0 ---
deps = bpy.context.evaluated_depsgraph_get()
mn = Vector((1e9, 1e9, 1e9)); mx = Vector((-1e9, -1e9, -1e9))
for c in mesh.bound_box:
    w = mesh.matrix_world @ Vector(c)
    mn.x=min(mn.x,w.x); mn.y=min(mn.y,w.y); mn.z=min(mn.z,w.z)
    mx.x=max(mx.x,w.x); mx.y=max(mx.y,w.y); mx.z=max(mx.z,w.z)
cx, cy, z0 = (mn.x+mx.x)/2, (mn.y+mx.y)/2, mn.z
H = mx.z - mn.z
print(f"bbox size=({mx.x-mn.x:.4f},{mx.y-mn.y:.4f},{H:.4f}) centre=({cx:.4f},{cy:.4f}) z0={z0:.4f}")
mesh.location.x -= cx; mesh.location.y -= cy; mesh.location.z -= z0
bpy.ops.object.transform_apply(location=True, rotation=False, scale=False)
print(f"recentered: height H={H:.4f} (raw units), feet at z=0")

# --- build Mixamo-named armature from proportions ---
# Model faces -Y (verified on PERK_SPANGLED front render). Facing -Y + up +Z =>
# character's LEFT is +X (up x forward = +X).
F = -1.0  # forward = -Y
def P(x, y, zfrac):
    return Vector((x*H, y*H, zfrac*H))

arm_data = bpy.data.armatures.new("Armature")
arm = bpy.data.objects.new("Armature", arm_data)
bpy.context.collection.objects.link(arm)
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode='EDIT')
eb = arm_data.edit_bones

def bone(name, head, tail, parent=None):
    b = eb.new(name)
    b.head = head; b.tail = tail
    if parent:
        b.parent = eb[parent]
        b.use_connect = False
    return b

# spine chain (head/tail as fractions of H)
bone('Hips',        P(0, 0, 0.52), P(0, 0, 0.58))
bone('Spine',       P(0, 0, 0.58), P(0, 0, 0.68), 'Hips')
bone('Spine1',      P(0, 0, 0.68), P(0, 0, 0.77), 'Spine')
bone('Spine2',      P(0, 0, 0.77), P(0, 0, 0.83), 'Spine1')
bone('Neck',        P(0, 0, 0.83), P(0, 0, 0.88), 'Spine2')
bone('Head',        P(0, 0, 0.88), P(0, 0, 0.97), 'Neck')
# arms: LEFT = +X. Shoulders at 0.82H, elbows 0.62H, wrists 0.47H, hands 0.40H.
for side, sx in (('Left', +1), ('Right', -1)):
    bone(f'{side}Shoulder', P(0, 0, 0.82), P(sx*0.11, 0, 0.82), 'Spine2')
    bone(f'{side}Arm',      P(sx*0.11, 0, 0.82), P(sx*0.135, 0, 0.62), f'{side}Shoulder')
    bone(f'{side}ForeArm',  P(sx*0.135, 0, 0.62), P(sx*0.14, 0, 0.47), f'{side}Arm')
    bone(f'{side}Hand',     P(sx*0.14, 0, 0.47), P(sx*0.14, 0, 0.40), f'{side}ForeArm')
    bone(f'{side}UpLeg',    P(sx*0.05, 0, 0.52), P(sx*0.052, 0, 0.28), 'Hips')
    bone(f'{side}Leg',      P(sx*0.052, 0, 0.28), P(sx*0.055, 0, 0.06), f'{side}UpLeg')
    bone(f'{side}Foot',     P(sx*0.055, 0, 0.06), P(sx*0.055, F*0.05, 0.02), f'{side}Leg')
    bone(f'{side}ToeBase',  P(sx*0.055, F*0.05, 0.02), P(sx*0.055, F*0.09, 0.015), f'{side}Foot')

print(f"armature: {len(eb)} bones: {[b.name for b in eb]}")
bpy.ops.object.mode_set(mode='OBJECT')

# --- parent KEEPING the rigid groups (NOT automatic weights) ---
bpy.context.view_layer.objects.active = arm
mesh.select_set(True); arm.select_set(True)
bpy.ops.object.parent_set(type='ARMATURE')
print(f"parented (rigid groups kept); vertex groups: {len(mesh.vertex_groups)}")
# weight diagnostics
import collections
zero_w = 0
for v in mesh.data.vertices:
    tot = sum(g.weight for g in v.groups)
    if tot <= 0.0001:
        zero_w += 1
print(f"verts with ~zero total weight: {zero_w} / {len(mesh.data.vertices)}")
for vg in mesh.vertex_groups:
    ws = []
    for v in mesh.data.vertices:
        for g in v.groups:
            if g.group == vg.index:
                ws.append(g.weight)
    if ws:
        print(f"  group {vg.name}: {len(ws)} verts, max w {max(ws):.3f}, mean {sum(ws)/len(ws):.3f}")

# --- pose test: bend joints, render, then CLEAR ---
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.render.resolution_x = 512
scene.render.resolution_y = 640
scene.render.film_transparent = True
scene.world = bpy.data.worlds.new("W")
scene.world.use_nodes = True
scene.world.node_tree.nodes["Background"].inputs[0].default_value = (0.12, 0.12, 0.14, 1)
ld = bpy.data.lights.new("sun", 'SUN'); ld.energy = 3.0
lo = bpy.data.objects.new("sun", ld)
bpy.context.collection.objects.link(lo)
lo.rotation_euler = (math.radians(50), 0, math.radians(30))
cd = bpy.data.cameras.new("cam"); cd.lens = 50
co = bpy.data.objects.new("cam", cd)
bpy.context.collection.objects.link(co)
scene.camera = co

def look_at(obj, target):
    d = target - obj.location
    obj.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

target = Vector((0, 0, H*0.5))
dist = H * 2.4
# REST render first (welded + weighted, unposed) — compare against the original.
co.location = Vector((0, -dist, H*0.5))
look_at(co, target)
scene.render.filepath = RENDER_PREFIX + "_rest_front.png"
bpy.ops.render.render(write_still=True)
print("REST RENDER:", RENDER_PREFIX + "_rest_front.png")

# pose: left elbow bent 100 deg (forearm forward), right knee bent 100 deg (shin back),
# left arm raised forward 50 deg, spine twist 15 deg
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode='POSE')
pb = arm.pose.bones
def rot(bone_name, axis, deg):
    b = pb[bone_name]
    b.rotation_mode = 'XYZ'
    e = list(b.rotation_euler)
    e['XYZ'.index(axis)] = math.radians(deg)
    b.rotation_euler = e
# bone local axes: Y along bone (down for limbs). Rotating about local X swings the
# limb in the Y/Z plane. Sign chosen so the forearm comes FORWARD (-Y world) and the
# shin goes BACKWARD (+Y world); verified visually in the render.
rot('LeftForeArm', 'X', -100)
rot('RightLeg', 'X', 100)
rot('LeftArm', 'X', -50)
rot('Spine1', 'Z', 15)
bpy.context.view_layer.update()

co.location = Vector((0, -dist, H*0.5))
look_at(co, target)
scene.render.filepath = RENDER_PREFIX + "_pose_front.png"
bpy.ops.render.render(write_still=True)
co.location = Vector((dist, 0, H*0.5))
look_at(co, target)
scene.render.filepath = RENDER_PREFIX + "_pose_side.png"
bpy.ops.render.render(write_still=True)
print("POSE RENDERS:", RENDER_PREFIX + "_pose_front.png", RENDER_PREFIX + "_pose_side.png")

# clear pose back to rest
for b in pb:
    b.rotation_euler = (0, 0, 0)
    b.location = (0, 0, 0)
    b.scale = (1, 1, 1)
bpy.ops.object.mode_set(mode='OBJECT')
bpy.context.view_layer.objects.active = mesh
mesh.select_set(True); arm.select_set(True)

# --- export ---
os.makedirs(os.path.dirname(OUT_PATH) or '.', exist_ok=True)
bpy.ops.export_scene.gltf(filepath=OUT_PATH, export_format='GLB',
                          export_skins=True, export_apply=True, export_yup=True,
                          export_animations=False)
print(f"EXPORTED {OUT_PATH} ({os.path.getsize(OUT_PATH)} bytes)")
print("=== RIG DONE ===")
