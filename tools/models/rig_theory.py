"""CPU auto-rig for Theory's Tripo Attire 1 (Blender 4.0.2, no GPU).

Same method as the models lane's rig_numbered.py (rigid part assignment, NOT
heat-diffusion automatic weights — those smeared catastrophically on the
Numbered, see docs/handoff/web-upgrade-models.md), adapted for a SINGLE fused
1M-vert T-pose Tripo mesh instead of 22 separate part meshes:

  * per-VERTEX assignment (numpy-vectorized nearest-segment) instead of
    per-mesh assignment — the mesh is one fused piece, there are no parts.
  * T-pose arm segments: her arms are horizontal at ~0.75H (measured from the
    mesh), not hanging down like the Numbered's A-pose.
  * 50/50 boundary blend: verts on edges whose endpoints belong to different
    bones get 0.5/0.5 — the same one-ring blend zone the Numbered got from
    their weld step (a fused mesh has no weldable seams, so this is done
    explicitly from the edge list). Without it the mesh tears at every joint.
  * facing/left detected from the mesh (arm axis = widest horizontal axis;
    facing = the other horizontal axis, sign from the chest median — the bust
    protrudes forward), not assumed.
  * spine fractions re-tuned to her proportions (shoulder line 0.75H, measured).

Input must be a PLAIN (uncompressed) GLB: the shipped Tripo GLBs are meshopt
compressed. Decode first with gltfpack (meshoptimizer v1.3):
    gltfpack -i theory_attire01.glb -o theory_a1_plain.glb -noq
(-noq: no quantization, full float precision kept. The decode is lossless to
~1.5e-5 units — verified against the source accessor min/max.)
After this script, re-compress the output with gltfpack so the repo file stays
meshopt-sized (the engine already ships the meshopt decoder):
    gltfpack -i theory_attire01_rigged_plain.glb -o theory_attire01_rigged.glb -cc -noq

Cleanup done here (no new look, no invented features): loose-vert report,
degenerate-triangle report, normal check. The mesh is clean (0 unused verts,
0 degenerate tris, unit normals — verified pre-flight), so nothing is changed
beyond the rig. Textures are already 4K PBR (Color/ORM/NormalGL) and are
carried through untouched — there is nothing to re-texture at 4K.

No decimation: Cain's default (cain_elias_attire01.glb) is 1.10M verts and
already runs in-game, so 1.03M verts needs no reduction to be playable.

Usage: blender -b --python rig_theory.py -- <in_plain.glb> <out_rigged.glb> <render_prefix>
Renders use the Workbench engine (textured + studio-lit): EEVEE on this VM's
software GL stalls on a 2M-tri mesh (sample 1/64 for 4+ minutes, measured).
"""
import bpy, sys, os, math
import numpy as np
from mathutils import Vector

argv = sys.argv[sys.argv.index("--") + 1:]
IN_PATH, OUT_PATH, RENDER_PREFIX = argv[0], argv[1], argv[2]

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete()

print(f"=== RIG THEORY {IN_PATH} -> {OUT_PATH} ===")
bpy.ops.import_scene.gltf(filepath=IN_PATH)
meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
assert len(meshes) == 1, f"expected 1 mesh, got {len(meshes)}"
mesh = meshes[0]
print(f"imported {mesh.name}: {len(mesh.data.vertices)} verts, "
      f"{len(mesh.data.polygons)} tris, {len(mesh.data.materials)} materials")
bpy.context.view_layer.objects.active = mesh
bpy.ops.object.transform_apply(location=False, rotation=True, scale=True)

# --- mesh health (report only; the Tripo mesh is clean) ---
me = mesh.data
n_verts = len(me.vertices)
pos = np.empty(n_verts * 3, dtype=np.float64)
me.vertices.foreach_get('co', pos)
pos = pos.reshape(n_verts, 3)
# world matrix is identity after transform_apply; use local coords
poly_verts = np.empty(len(me.polygons) * 3, dtype=np.int64)  # tris only (Tripo)
# polygons may be non-tri in general; Tripo GLBs are triangulated — verify
loop_total = len(me.loops)
print(f"loops={loop_total} polys={len(me.polygons)} (tri check: {loop_total == len(me.polygons)*3})")
# degenerate tris via loop triangles
me.calc_loop_triangles()
tri_idx = np.empty(len(me.loop_triangles) * 3, dtype=np.int64)
me.loop_triangles.foreach_get('vertices', tri_idx)
tri_idx = tri_idx.reshape(-1, 3)
tri = pos[tri_idx]
e1 = tri[:, 1] - tri[:, 0]
e2 = tri[:, 2] - tri[:, 0]
area = np.linalg.norm(np.cross(e1, e2), axis=1) / 2
print(f"degenerate tris (area<1e-12): {int((area < 1e-12).sum())} / {len(area)}")
used = np.unique(tri_idx)
print(f"unused verts: {n_verts - len(used)} / {n_verts}")
# normals
nrm = np.empty(n_verts * 3, dtype=np.float64)
me.vertices.foreach_get('normal', nrm)
nrm = nrm.reshape(n_verts, 3)
nl = np.linalg.norm(nrm, axis=1)
print(f"normals: min len {nl.min():.3f} max {nl.max():.3f}, zero: {int((nl < 1e-6).sum())}")

# --- recenter: bbox centre x/y to 0, feet (zmin) to 0 ---
mn = pos.min(axis=0)
mx = pos.max(axis=0)
cx, cy, z0 = (mn[0] + mx[0]) / 2, (mn[1] + mx[1]) / 2, mn[2]
H = mx[2] - mn[2]
print(f"bbox size=({mx[0]-mn[0]:.4f},{mx[1]-mn[1]:.4f},{H:.4f}) centre=({cx:.4f},{cy:.4f}) z0={z0:.4f}")
mesh.location.x -= cx
mesh.location.y -= cy
mesh.location.z -= z0
bpy.ops.object.transform_apply(location=True, rotation=False, scale=False)
pos = pos - np.array([cx, cy, z0])
print(f"recentered: height H={H:.4f} (raw units), feet at z=0")

# --- facing / left detection (Blender space: up = +Z) ---
# Arm axis = the horizontal axis with the larger span; facing = the other one.
span_x = mx[0] - mn[0]
span_y = mx[1] - mn[1]
if span_y > span_x:
    ARM_AX, FWD_AX = 1, 0
else:
    ARM_AX, FWD_AX = 0, 1
# facing sign: the chest (bust) protrudes forward — median of chest-band verts
# on the facing axis. Chest band: 0.62-0.78H, near the midline on the arm axis.
chest = pos[(pos[:, 2] > 0.62 * H) & (pos[:, 2] < 0.78 * H) &
            (np.abs(pos[:, ARM_AX]) < 0.08 * H)]
fwd_sign = 1.0 if np.median(chest[:, FWD_AX]) >= 0 else -1.0
FWD = np.zeros(3); FWD[FWD_AX] = fwd_sign
ARM = np.zeros(3); ARM[ARM_AX] = 1.0
UP = np.array([0.0, 0.0, 1.0])
LEFT = np.cross(UP, FWD)  # character's left (up x forward)
print(f"arm axis={'XYZ'[ARM_AX]} span={max(span_x,span_y):.4f}, "
      f"facing axis={'XYZ'[FWD_AX]} sign={fwd_sign:+.0f}, LEFT={LEFT}")
# shoulder height + arm extent, measured (arms are horizontal in a T-pose)
arm_sel = pos[np.abs(pos[:, ARM_AX]) > 0.20 * H]
sh_z = float(np.median(arm_sel[:, 2])) / H
arm_ext = float(np.max(np.abs(pos[:, ARM_AX]))) / H
print(f"measured shoulder height={sh_z:.3f}H, arm extent (fingertip)={arm_ext:.3f}H")

def P(l, f, zfrac):
    """Point from left/forward offsets (fractions of H) and height fraction."""
    return Vector(tuple(LEFT * (l * H) + FWD * (f * H) + UP * (zfrac * H)))

# --- SEGMENTS (bone, head, tail) — tie-break priority: spine first ---
# Spine fractions re-tuned to her proportions (shoulder line ~0.75H, measured).
# Arms horizontal at the measured shoulder height, slight droop to the hands.
sh = sh_z
SEGMENTS = [
    ('Hips', P(0, 0, 0.50), P(0, 0, 0.57)),
    ('Spine', P(0, 0, 0.57), P(0, 0, 0.65)),
    ('Spine1', P(0, 0, 0.65), P(0, 0, 0.72)),
    ('Spine2', P(0, 0, 0.72), P(0, 0, 0.78)),
    ('Neck', P(0, 0, 0.78), P(0, 0, 0.84)),
    ('Head', P(0, 0, 0.84), P(0, 0, 0.96)),
    ('LeftShoulder', P(0, 0, sh), P(0.10, 0, sh)),
    ('RightShoulder', P(0, 0, sh), P(-0.10, 0, sh)),
    ('LeftArm', P(0.10, 0, sh), P(0.27, 0, sh - 0.008)),
    ('RightArm', P(-0.10, 0, sh), P(-0.27, 0, sh - 0.008)),
    ('LeftForeArm', P(0.27, 0, sh - 0.008), P(0.375, 0, sh - 0.012)),
    ('RightForeArm', P(-0.27, 0, sh - 0.008), P(-0.375, 0, sh - 0.012)),
    ('LeftHand', P(0.375, 0, sh - 0.012), P(0.43, 0, sh - 0.014)),
    ('RightHand', P(-0.375, 0, sh - 0.012), P(-0.43, 0, sh - 0.014)),
    ('LeftUpLeg', P(0.055, 0, 0.52), P(0.055, 0, 0.28)),
    ('RightUpLeg', P(-0.055, 0, 0.52), P(-0.055, 0, 0.28)),
    ('LeftLeg', P(0.055, 0, 0.28), P(0.055, 0, 0.06)),
    ('RightLeg', P(-0.055, 0, 0.28), P(-0.055, 0, 0.06)),
    ('LeftFoot', P(0.055, 0, 0.06), P(0.055, 0.05, 0.02)),
    ('RightFoot', P(-0.055, 0, 0.06), P(-0.055, 0.05, 0.02)),
    ('LeftToeBase', P(0.055, 0.05, 0.02), P(0.055, 0.09, 0.015)),
    ('RightToeBase', P(-0.055, 0.05, 0.02), P(-0.055, 0.09, 0.015)),
]
NAMES = [s[0] for s in SEGMENTS]

# --- per-vertex rigid assignment (numpy, chunked) ---
# nearest segment; ties (within 5%) go to the earlier bone in SEGMENTS order
# (spine first) — same tie-break as rig_numbered.py.
A = np.array([np.array(s[1]) for s in SEGMENTS])  # (22,3) heads
B = np.array([np.array(s[2]) for s in SEGMENTS])  # (22,3) tails
AB = B - A
AB2 = np.einsum('ij,ij->i', AB, AB)
best = np.full(n_verts, 1e18)
assign = np.zeros(n_verts, dtype=np.int64)
CH = 200000
for i in range(len(SEGMENTS)):
    a = A[i]
    ab = AB[i]
    for s0 in range(0, n_verts, CH):
        p = pos[s0:s0 + CH]
        t = ((p - a) @ ab) / AB2[i]
        t = np.clip(t, 0.0, 1.0)
        d = np.linalg.norm(p - (a + t[:, None] * ab), axis=1)
        m = d < best[s0:s0 + CH] * 0.95
        best[s0:s0 + CH][m] = d[m]
        assign[s0:s0 + CH][m] = i
for i, name in enumerate(NAMES):
    print(f"  {name}: {(assign == i).sum()} verts")

# --- 50/50 boundary blend (one-ring soft zone at each joint) ---
# Edges whose endpoints belong to different bones: both endpoints get 0.5/0.5.
n_edges = len(me.edges)
eab = np.empty(n_edges * 2, dtype=np.int64)
me.edges.foreach_get('vertices', eab)
eab = eab.reshape(n_edges, 2)
ba = assign[eab[:, 0]]
bb = assign[eab[:, 1]]
cross = ba != bb
print(f"boundary edges: {int(cross.sum())} / {n_edges}")
partner = np.full(n_verts, -1, dtype=np.int64)
# first partner wins (a vert on two boundaries keeps the first — rare, counted)
ce = eab[cross]
cb_a = ba[cross]
cb_b = bb[cross]
for v, p in ((ce[:, 0], cb_b), (ce[:, 1], cb_a)):
    need = partner[v] < 0
    partner[v[need]] = p[need]
n_bnd = int((partner >= 0).sum())
print(f"boundary verts (50/50 blended): {n_bnd} / {n_verts}")

# --- vertex groups: one bulk add per (bone, weight) ---
for i, name in enumerate(NAMES):
    vg = mesh.vertex_groups.new(name=name)
    hard = np.nonzero((assign == i) & (partner < 0))[0]
    if len(hard):
        vg.add(hard.tolist(), 1.0, 'REPLACE')
    half_own = np.nonzero((assign == i) & (partner >= 0))[0]
    if len(half_own):
        vg.add(half_own.tolist(), 0.5, 'REPLACE')
    half_part = np.nonzero(partner == i)[0]
    if len(half_part):
        vg.add(half_part.tolist(), 0.5, 'ADD')
print(f"vertex groups: {len(mesh.vertex_groups)}")

# --- build Mixamo-named armature (same proportions as SEGMENTS) ---
arm_data = bpy.data.armatures.new("Armature")
arm = bpy.data.objects.new("Armature", arm_data)
bpy.context.collection.objects.link(arm)
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode='EDIT')
eb = arm_data.edit_bones

def bone(name, head, tail, parent=None):
    b = eb.new(name)
    b.head = head
    b.tail = tail
    if parent:
        b.parent = eb[parent]
        b.use_connect = False
    return b

bone('Hips', P(0, 0, 0.50), P(0, 0, 0.57))
bone('Spine', P(0, 0, 0.57), P(0, 0, 0.65), 'Hips')
bone('Spine1', P(0, 0, 0.65), P(0, 0, 0.72), 'Spine')
bone('Spine2', P(0, 0, 0.72), P(0, 0, 0.78), 'Spine1')
bone('Neck', P(0, 0, 0.78), P(0, 0, 0.84), 'Spine2')
bone('Head', P(0, 0, 0.84), P(0, 0, 0.96), 'Neck')
for side, sx in (('Left', +1), ('Right', -1)):
    bone(f'{side}Shoulder', P(0, 0, sh), P(sx * 0.10, 0, sh), 'Spine2')
    bone(f'{side}Arm', P(sx * 0.10, 0, sh), P(sx * 0.27, 0, sh - 0.008), f'{side}Shoulder')
    bone(f'{side}ForeArm', P(sx * 0.27, 0, sh - 0.008), P(sx * 0.375, 0, sh - 0.012), f'{side}Arm')
    bone(f'{side}Hand', P(sx * 0.375, 0, sh - 0.012), P(sx * 0.43, 0, sh - 0.014), f'{side}ForeArm')
    bone(f'{side}UpLeg', P(sx * 0.055, 0, 0.52), P(sx * 0.055, 0, 0.28), 'Hips')
    bone(f'{side}Leg', P(sx * 0.055, 0, 0.28), P(sx * 0.055, 0, 0.06), f'{side}UpLeg')
    bone(f'{side}Foot', P(sx * 0.055, 0, 0.06), P(sx * 0.055, 0.05, 0.02), f'{side}Leg')
    bone(f'{side}ToeBase', P(sx * 0.055, 0.05, 0.02), P(sx * 0.055, 0.09, 0.015), f'{side}Foot')

print(f"armature: {len(eb)} bones: {[b.name for b in eb]}")
bpy.ops.object.mode_set(mode='OBJECT')

# --- parent KEEPING the rigid groups (NOT automatic weights) ---
bpy.context.view_layer.objects.active = arm
mesh.select_set(True)
arm.select_set(True)
bpy.ops.object.parent_set(type='ARMATURE')
print(f"parented (rigid groups kept); vertex groups: {len(mesh.vertex_groups)}")
# weight diagnostics (sampled: full 1M-vert scan via the group data is slow;
# the numpy assignment above already guarantees every vert has exactly 1.0
# total weight — 1.0 hard, or 0.5+0.5 on boundaries — so sample 20k verts)
rng = np.random.default_rng(0)
sample = rng.choice(n_verts, size=min(20000, n_verts), replace=False)
zero_w = 0
for vi in sample:
    tot = sum(g.weight for g in me.vertices[int(vi)].groups)
    if tot <= 0.0001:
        zero_w += 1
print(f"sampled zero-weight verts: {zero_w} / {len(sample)}")

# --- pose test: bend joints, render, then CLEAR ---
# RENDER ENGINE: Workbench, NOT EEVEE. EEVEE on this VM's software GL
# (llvmpipe) stalls on a 2M-tri mesh — the first frame sat on sample 1/64 for
# 4+ minutes (EEVEE's deferred passes over 2M tris via llvmpipe). The models
# lane's EEVEE renders worked because their meshes were 424 verts. Workbench
# (MATERIAL shading = textured + studio-lit) renders the same mesh in seconds
# and shows articulation, tears, and smears just as clearly for the LOOK-CHECK.
# The pretty textured proof is the in-game screenshot (BANNON-ONLY rule), not
# this pose test.
scene = bpy.context.scene
scene.render.engine = 'BLENDER_WORKBENCH'
# Workbench textured shading: SOLID type (the default) + TEXTURE color shows the
# base-color map with studio lighting. (scene.display.shading.type has no
# MATERIAL option in 4.0 — its enum is WIREFRAME/SOLID/RENDERED; TEXTURE comes
# from color_type, not type.)
scene.display.shading.light = 'STUDIO'
scene.display.shading.color_type = 'TEXTURE'
scene.render.resolution_x = 512
scene.render.resolution_y = 640
scene.render.film_transparent = True

def do_render(filepath):
    scene.render.filepath = filepath
    bpy.ops.render.render(write_still=True)
    print("RENDER:", filepath)
scene.world = bpy.data.worlds.new("W")
scene.world.use_nodes = True
scene.world.node_tree.nodes["Background"].inputs[0].default_value = (0.12, 0.12, 0.14, 1)
ld = bpy.data.lights.new("sun", 'SUN')
ld.energy = 3.0
lo = bpy.data.objects.new("sun", ld)
bpy.context.collection.objects.link(lo)
lo.rotation_euler = (math.radians(50), 0, math.radians(30))
cd = bpy.data.cameras.new("cam")
cd.lens = 50
co = bpy.data.objects.new("cam", cd)
bpy.context.collection.objects.link(co)
scene.camera = co

def look_at(obj, target):
    d = target - obj.location
    obj.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

target = Vector((0, 0, H * 0.5))
dist = H * 2.4
fwd_v = Vector(tuple(FWD))
# REST render first (weighted, unposed) — compare against the original.
co.location = fwd_v * dist + Vector((0, 0, H * 0.5))
look_at(co, target)
do_render(RENDER_PREFIX + "_rest_front.png")

# pose: left elbow bent (forearm forward), right knee bent (shin back),
# left arm swung forward, spine twist. Bone local axes: Y along bone.
# Signs are verified visually in the pose render (LOOK-CHECK); if a joint
# bends the wrong way the render shows it and the signs get flipped.
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode='POSE')
pb = arm.pose.bones
def rot(bone_name, axis, deg):
    b = pb[bone_name]
    b.rotation_mode = 'XYZ'
    e = list(b.rotation_euler)
    e['XYZ'.index(axis)] = math.radians(deg)
    b.rotation_euler = e
rot('LeftForeArm', 'X', -100)
rot('RightLeg', 'X', 100)
rot('LeftArm', 'X', -50)
rot('Spine1', 'Z', 15)
bpy.context.view_layer.update()

co.location = fwd_v * dist + Vector((0, 0, H * 0.5))
look_at(co, target)
do_render(RENDER_PREFIX + "_pose_front.png")
side_v = Vector(tuple(LEFT))
co.location = side_v * dist + Vector((0, 0, H * 0.5))
look_at(co, target)
do_render(RENDER_PREFIX + "_pose_side.png")

# clear pose back to rest
for b in pb:
    b.rotation_euler = (0, 0, 0)
    b.location = (0, 0, 0)
    b.scale = (1, 1, 1)
bpy.ops.object.mode_set(mode='OBJECT')
bpy.context.view_layer.objects.active = mesh
mesh.select_set(True)
arm.select_set(True)

# --- export ---
os.makedirs(os.path.dirname(OUT_PATH) or '.', exist_ok=True)
bpy.ops.export_scene.gltf(filepath=OUT_PATH, export_format='GLB',
                          export_skins=True, export_apply=True, export_yup=True,
                          export_animations=False)
print(f"EXPORTED {OUT_PATH} ({os.path.getsize(OUT_PATH)} bytes)")
print("=== RIG THEORY DONE ===")
