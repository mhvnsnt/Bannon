#!/usr/bin/env python3
"""Build one original Bannon wrestler from a No Mercy donor + CAW head (Blender 4.0.2).

Pipeline: import donor GLB -> delete the donor's face+hair meshes -> import the
CAW face OBJ, scale/position it on the neck, give it the repainted face texture
-> swap every donor material's image for the repainted texture -> then the
rig_numbered.py flow verbatim (rigid part assignment, join, weld, recenter,
22-joint Mixamo armature, pose test renders, export rigged GLB).

Why the CAW head: the donor's head IS Triple H / Shawn Michaels / etc. Keeping
it would make KAGE look like Triple H. The CAW head (No Mercy's own create-a-
wrestler face pool) + the donor's repainted face texture (same AKI UV layout,
verified) gives each original a distinct face and hair silhouette.

Usage (inside Blender):
  blender -b --python build_originals.py -- <CHAR> <donor.glb> <caw.obj> \
      <texdir> <out.glb> <render_prefix>
"""
import bpy, sys, os, math, json
from mathutils import Vector

argv = sys.argv[sys.argv.index("--") + 1:]
CHAR, DONOR_GLB, CAW_OBJ, TEXDIR, OUT_PATH, RENDER_PREFIX = argv[0], argv[1], argv[2], argv[3], argv[4], argv[5]

manifest = json.load(open(os.path.join(TEXDIR, 'manifest.json')))
name_to_file = {}
for idx, t in manifest['textures'].items():
    if t['file']:
        name_to_file[t['name']] = t['file']
FACE_IMG_NAME = manifest['textures'][str(manifest['face_image'])]['name']
# Bald donors (Angle, Austin, RVD) have no hair image: hair_image is None and
# there is no hair mesh to delete — only the face mesh goes. (Successor lane:
# the old code KeyError'd on str(None) here.)
HAIR_IMG_NAME = (manifest['textures'][str(manifest['hair_image'])]['name']
                 if manifest.get('hair_image') is not None else None)
print(f"=== BUILD {CHAR}: donor={DONOR_GLB} caw={CAW_OBJ} face={FACE_IMG_NAME} hair={HAIR_IMG_NAME} ===")

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete()

# --- import donor ---
bpy.ops.import_scene.gltf(filepath=DONOR_GLB)
meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
print(f"imported {len(meshes)} meshes, {sum(len(o.data.vertices) for o in meshes)} verts")

def world_bbox(objs):
    mn = Vector((1e9, 1e9, 1e9)); mx = Vector((-1e9, -1e9, -1e9))
    for o in objs:
        for c in o.bound_box:
            w = o.matrix_world @ Vector(c)
            mn.x = min(mn.x, w.x); mn.y = min(mn.y, w.y); mn.z = min(mn.z, w.z)
            mx.x = max(mx.x, w.x); mx.y = max(mx.y, w.y); mx.z = max(mx.z, w.z)
    return mn, mx

# --- delete the donor's face + hair meshes (image name is a substring of the mesh name) ---
head_meshes = [o for o in meshes if FACE_IMG_NAME in o.name or (HAIR_IMG_NAME and HAIR_IMG_NAME in o.name)]
expect = 2 if HAIR_IMG_NAME else 1
if len(head_meshes) != expect:
    print(f"WARNING: expected {expect} head meshes, found {len(head_meshes)}: {[o.name for o in head_meshes]}")
    # fallback: the meshes with the highest centroid Z (only when a hair mesh
    # is expected — with a bald donor there is no second head mesh to find,
    # and the fallback would delete a neck/shoulder mesh instead)
    if HAIR_IMG_NAME:
        def cen_z(o):
            mn, mx = world_bbox([o])
            return (mn.z + mx.z) / 2
        head_meshes = sorted(meshes, key=cen_z, reverse=True)[:2]
        print(f"fallback head meshes: {[o.name for o in head_meshes]}")
hmn, hmx = world_bbox(head_meshes)
head_top_z = hmx.z
head_width = hmx.x - hmn.x
head_cx = (hmn.x + hmx.x) / 2
head_cy = (hmn.y + hmx.y) / 2
print(f"donor head bbox: top={head_top_z:.5f} width={head_width:.5f} centre=({head_cx:.5f},{head_cy:.5f})")
for o in head_meshes:
    bpy.data.objects.remove(o, do_unlink=True)
meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
print(f"after head removal: {len(meshes)} meshes")

# --- swap donor material images for repainted textures ---
swapped, missed = 0, []
for o in meshes:
    for slot in o.material_slots:
        mat = slot.material
        if not mat or not mat.use_nodes:
            continue
        for node in mat.node_tree.nodes:
            if node.type == 'TEX_IMAGE' and node.image:
                iname = node.image.name
                # Blender may suffix names (.001); strip it for the lookup
                base = iname.split('.')[0] + ('.' + iname.split('.')[1] if iname.count('.') > 1 else '')
                key = None
                if iname in name_to_file:
                    key = iname
                elif base in name_to_file:
                    key = base
                else:
                    # match by mesh name (mesh name == image name in these GLBs)
                    if o.name in name_to_file:
                        key = o.name
                if key:
                    p = os.path.join(TEXDIR, name_to_file[key])
                    img = bpy.data.images.load(p)
                    img.name = os.path.basename(p)
                    node.image = img
                    node.interpolation = 'Closest'
                    swapped += 1
                else:
                    missed.append((o.name, iname))
print(f"texture swaps: {swapped}, missed: {missed}")

# --- import CAW head ---
bpy.ops.wm.obj_import(filepath=CAW_OBJ)
caw = [o for o in bpy.context.scene.objects if o.type == 'MESH' and o not in meshes]
if len(caw) != 1:
    print(f"WARNING: expected 1 CAW mesh, found {len(caw)}")
caw = caw[0]
print(f"CAW head: {caw.name}, {len(caw.data.vertices)} verts")
# Afro dome (13ED only): the CAW afro head is flat-topped, which renders as a
# cap. Poke the top face (adds a centre vertex) and lift it so the afro domes.
if '13ED' in CAW_OBJ:
    import bmesh
    bpy.context.view_layer.objects.active = caw
    bpy.ops.object.mode_set(mode='EDIT')
    bm = bmesh.from_edit_mesh(caw.data)
    # NOTE: the OBJ importer keeps mesh data in OBJ coords (local Y = height)
    # and rotates the OBJECT +90 deg about X. So the top face is max co.y.
    top_face = max(bm.faces, key=lambda f: sum(v.co.y for v in f.verts) / len(f.verts))
    n_top = len(top_face.verts)
    res = bmesh.ops.poke(bm, faces=[top_face])
    centre = res['verts'][0]
    centre.co.y += 2.0  # dome lift, local (OBJ) units (~10% of head height; +4 made a mohawk spike)
    bmesh.update_edit_mesh(caw.data)
    bpy.ops.object.mode_set(mode='OBJECT')
    print(f"afro dome: poked top face ({n_top} verts), lifted centre +2.0")
cmn, cmx = world_bbox([caw])
caw_w = cmx.x - cmn.x
caw_h = cmx.z - cmn.z
print(f"CAW bbox: w={caw_w:.3f} h={caw_h:.3f} centre=({(cmn.x+cmx.x)/2:.3f},{(cmn.y+cmx.y)/2:.3f})")
# Scale by TOTAL width, with a per-hairstyle factor: the afro must be visibly
# wider than the face (1.5x), short/long hair sits close to the head (1.0x),
# shocked spikes slightly wider (1.05x). (Mid-height face-width measurement
# was tried and mis-measured — the CAW heads are wide-jawed, so the face is
# narrower than the head and total width is the stable reference.)
WIDE = {'13ED': 1.5, '13EE': 1.05}
wide = 1.0
for k, v in WIDE.items():
    if k in CAW_OBJ:
        wide = v
scale = (head_width * wide) / caw_w
caw.scale = (scale, scale, scale)
bpy.context.view_layer.update()
cmn, cmx = world_bbox([caw])
# position: top of CAW head at donor head top (sunk 12% of head height into the neck),
# centred on the donor head's X/Y centre
sink = (cmx.z - cmn.z) * 0.12
dx = head_cx - (cmn.x + cmx.x) / 2
dy = head_cy - (cmn.y + cmx.y) / 2
dz = (head_top_z - sink) - cmx.z
caw.location.x += dx; caw.location.y += dy; caw.location.z += dz
bpy.context.view_layer.update()
cmn, cmx = world_bbox([caw])
print(f"CAW placed: scale={scale:.6f} bbox z=[{cmn.z:.5f},{cmx.z:.5f}] (donor head top {head_top_z:.5f})")
# face texture material
face_png = os.path.join(TEXDIR, 'face.png')
img = bpy.data.images.load(face_png)
img.name = f'{CHAR}_face.png'
mat = bpy.data.materials.new(f'{CHAR}_face')
mat.use_nodes = True
bsdf = mat.node_tree.nodes['Principled BSDF']
tn = mat.node_tree.nodes.new('ShaderNodeTexImage')
tn.image = img
tn.interpolation = 'Closest'
mat.node_tree.links.new(tn.outputs['Color'], bsdf.inputs['Base Color'])
caw.data.materials.clear()
caw.data.materials.append(mat)
# --- back-of-head filler: the CAW head is a FRONT MASK (13ED: 46 faces, no
# +Y normals) — from behind you see the INSIDE of the face (mirrored eyes).
# Close it with a low-poly sphere in the hair colour (sampled from the face
# texture's hair band; bald/stone heads sample grey, which is also right),
# tucked behind the mask so it only shows from behind/side-back. It joins the
# body below and its centroid lands in the Head rigid part.
_fw = cmx.x - cmn.x; _fd = cmx.y - cmn.y; _fh = cmx.z - cmn.z
# Shifted well back (+0.30 depth) with a shallow Y radius: the mask is a
# shallow curved shell — its nose tip is the only point at the front plane,
# and a centred sphere pokes through the cheeks/forehead (seen 2026-11-19:
# black blob over the face). Tucked back it only shows from behind.
_fc = ((cmn.x + cmx.x) / 2, (cmn.y + cmx.y) / 2 + _fd * 0.30, (cmn.z + cmx.z) / 2)
_fpx = img.pixels[:]  # floats, bottom-up rows, RGBA
_fW, _fH = img.size[0], img.size[1]
_hr = _hg = _hb = _hn = 0
for _yy in range(int(_fH * 0.65), _fH):
    for _xx in range(_fW):
        _i = (_yy * _fW + _xx) * 4
        _hr += _fpx[_i]; _hg += _fpx[_i + 1]; _hb += _fpx[_i + 2]; _hn += 1
_fill_col = (_hr / max(1, _hn), _hg / max(1, _hn), _hb / max(1, _hn), 1.0)
bpy.ops.mesh.primitive_uv_sphere_add(segments=12, ring_count=8, radius=1.0, location=_fc)
filler = bpy.context.view_layer.objects.active
filler.name = CHAR + '_headback'
filler.scale = (_fw * 0.45, _fd * 0.35, _fh * 0.46)
bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
fmat = bpy.data.materials.new(CHAR + '_headback')
fmat.use_nodes = True
fmat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = _fill_col
fmat.node_tree.nodes['Principled BSDF'].inputs['Roughness'].default_value = 0.9
filler.data.materials.append(fmat)
print(f"headback filler: colour=({_fill_col[0]:.2f},{_fill_col[1]:.2f},{_fill_col[2]:.2f}) centre={_fc}")
meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']

# ===== the rig_numbered.py flow, verbatim from here =====
def seg_dist(p, a, b):
    ab = b - a
    t = max(0.0, min(1.0, (p - a).dot(ab) / ab.length_squared))
    return (p - (a + t * ab)).length

_mn, _mx = world_bbox(meshes)
_cx, _cy, _z0 = (_mn.x + _mx.x) / 2, (_mn.y + _mx.y) / 2, _mn.z
H = _mx.z - _mn.z
print(f"union bbox H={H:.4f} centre=({_cx:.4f},{_cy:.4f}) z0={_z0:.4f}")
F = -1.0
def P(x, y, zfrac):
    return Vector((x * H, y * H, zfrac * H))
SEGMENTS = [
    ('Hips', P(0, 0, 0.52), P(0, 0, 0.58)),
    ('Spine', P(0, 0, 0.58), P(0, 0, 0.68)),
    ('Spine1', P(0, 0, 0.68), P(0, 0, 0.77)),
    ('Spine2', P(0, 0, 0.77), P(0, 0, 0.83)),
    ('Neck', P(0, 0, 0.83), P(0, 0, 0.88)),
    ('Head', P(0, 0, 0.88), P(0, 0, 0.97)),
    ('LeftShoulder', P(0, 0, 0.82), P(0.11, 0, 0.82)),
    ('RightShoulder', P(0, 0, 0.82), P(-0.11, 0, 0.82)),
    ('LeftArm', P(0.11, 0, 0.82), P(0.135, 0, 0.62)),
    ('RightArm', P(-0.11, 0, 0.82), P(-0.135, 0, 0.62)),
    ('LeftForeArm', P(0.135, 0, 0.62), P(0.14, 0, 0.47)),
    ('RightForeArm', P(-0.135, 0, 0.62), P(-0.14, 0, 0.47)),
    ('LeftHand', P(0.14, 0, 0.47), P(0.14, 0, 0.40)),
    ('RightHand', P(-0.14, 0, 0.47), P(-0.14, 0, 0.40)),
    ('LeftUpLeg', P(0.05, 0, 0.52), P(0.052, 0, 0.28)),
    ('RightUpLeg', P(-0.05, 0, 0.52), P(-0.052, 0, 0.28)),
    ('LeftLeg', P(0.052, 0, 0.28), P(0.055, 0, 0.06)),
    ('RightLeg', P(-0.052, 0, 0.28), P(-0.055, 0, 0.06)),
    ('LeftFoot', P(0.055, 0, 0.06), P(0.055, F * 0.05, 0.02)),
    ('RightFoot', P(-0.055, 0, 0.06), P(-0.055, F * 0.05, 0.02)),
    ('LeftToeBase', P(0.055, F * 0.05, 0.02), P(0.055, F * 0.09, 0.015)),
    ('RightToeBase', P(-0.055, F * 0.05, 0.02), P(-0.055, F * 0.09, 0.015)),
]
for o in meshes:
    om, ox = world_bbox([o])
    cen = (om + ox) / 2 - Vector((_cx, _cy, _z0))
    best, bestd = None, 1e9
    for name, a, b in SEGMENTS:
        d = seg_dist(cen, a, b)
        if d < bestd * 0.95:
            best, bestd = name, d
    vg = o.vertex_groups.new(name=best)
    vg.add([v.index for v in o.data.vertices], 1.0, 'REPLACE')
    print(f"  part {o.name}: cen=({cen.x:.3f},{cen.y:.3f},{cen.z:.3f}) -> {best} (d={bestd:.4f})")

meshes.sort(key=lambda o: len(o.data.vertices), reverse=True)
active = meshes[0]
bpy.context.view_layer.objects.active = active
for o in meshes:
    o.select_set(True)
bpy.ops.object.join()
mesh = bpy.context.view_layer.objects.active
print(f"joined: {len(mesh.data.vertices)} verts, {len(mesh.data.materials)} materials")
bpy.ops.object.transform_apply(location=False, rotation=True, scale=True)

bpy.ops.object.mode_set(mode='EDIT')
bpy.ops.mesh.select_all(action='SELECT')
_before = len(mesh.data.vertices)
bpy.ops.mesh.remove_doubles(threshold=0.0001)
bpy.ops.object.mode_set(mode='OBJECT')
print(f"remove_doubles: {_before} -> {len(mesh.data.vertices)} verts")

mn, mx = world_bbox([mesh])
cx, cy, z0 = (mn.x + mx.x) / 2, (mn.y + mx.y) / 2, mn.z
H = mx.z - mn.z
print(f"bbox size=({mx.x-mn.x:.4f},{mx.y-mn.y:.4f},{H:.4f}) centre=({cx:.4f},{cy:.4f}) z0={z0:.4f}")
mesh.location.x -= cx; mesh.location.y -= cy; mesh.location.z -= z0
bpy.ops.object.transform_apply(location=True, rotation=False, scale=False)
print(f"recentered: height H={H:.4f} (raw units), feet at z=0")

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

bone('Hips', P(0, 0, 0.52), P(0, 0, 0.58))
bone('Spine', P(0, 0, 0.58), P(0, 0, 0.68), 'Hips')
bone('Spine1', P(0, 0, 0.68), P(0, 0, 0.77), 'Spine')
bone('Spine2', P(0, 0, 0.77), P(0, 0, 0.83), 'Spine1')
bone('Neck', P(0, 0, 0.83), P(0, 0, 0.88), 'Spine2')
bone('Head', P(0, 0, 0.88), P(0, 0, 0.97), 'Neck')
for side, sx in (('Left', +1), ('Right', -1)):
    bone(f'{side}Shoulder', P(0, 0, 0.82), P(sx * 0.11, 0, 0.82), 'Spine2')
    bone(f'{side}Arm', P(sx * 0.11, 0, 0.82), P(sx * 0.135, 0, 0.62), f'{side}Shoulder')
    bone(f'{side}ForeArm', P(sx * 0.135, 0, 0.62), P(sx * 0.14, 0, 0.47), f'{side}Arm')
    bone(f'{side}Hand', P(sx * 0.14, 0, 0.47), P(sx * 0.14, 0, 0.40), f'{side}ForeArm')
    bone(f'{side}UpLeg', P(sx * 0.05, 0, 0.52), P(sx * 0.052, 0, 0.28), 'Hips')
    bone(f'{side}Leg', P(sx * 0.052, 0, 0.28), P(sx * 0.055, 0, 0.06), f'{side}UpLeg')
    bone(f'{side}Foot', P(sx * 0.055, 0, 0.06), P(sx * 0.055, F * 0.05, 0.02), f'{side}Leg')
    bone(f'{side}ToeBase', P(sx * 0.055, F * 0.05, 0.02), P(sx * 0.055, F * 0.09, 0.015), f'{side}Foot')
print(f"armature: {len(eb)} bones")
bpy.ops.object.mode_set(mode='OBJECT')

bpy.context.view_layer.objects.active = arm
mesh.select_set(True); arm.select_set(True)
bpy.ops.object.parent_set(type='ARMATURE')
print(f"parented; vertex groups: {len(mesh.vertex_groups)}")
zero_w = 0
for v in mesh.data.vertices:
    if sum(g.weight for g in v.groups) <= 0.0001:
        zero_w += 1
print(f"verts with ~zero total weight: {zero_w} / {len(mesh.data.vertices)}")

# --- renders: rest front, head close-up, back, pose front/side ---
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
ld2 = bpy.data.lights.new("fill", 'SUN'); ld2.energy = 1.0
lo2 = bpy.data.objects.new("fill", ld2)
bpy.context.collection.objects.link(lo2)
lo2.rotation_euler = (math.radians(30), 0, math.radians(-120))
cd = bpy.data.cameras.new("cam"); cd.lens = 50
cd.clip_start = 0.01  # these models are ~0.17 units tall; the 0.1m default clips the head close-up
cd.clip_end = 10.0
co = bpy.data.objects.new("cam", cd)
bpy.context.collection.objects.link(co)
scene.camera = co

def look_at(obj, target):
    d = target - obj.location
    obj.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

target = Vector((0, 0, H * 0.5))
dist = H * 2.4
co.location = Vector((0, -dist, H * 0.5))
look_at(co, target)
scene.render.filepath = RENDER_PREFIX + "_rest_front.png"
bpy.ops.render.render(write_still=True)
print("REST RENDER:", RENDER_PREFIX + "_rest_front.png")

# head close-up (check the face + the head/neck seam)
head_target = Vector((0, 0, H * 0.92))
co.location = Vector((0, -H * 0.55, H * 0.92))
look_at(co, head_target)
scene.render.filepath = RENDER_PREFIX + "_head.png"
bpy.ops.render.render(write_still=True)
print("HEAD RENDER:", RENDER_PREFIX + "_head.png")

# back view (check the hair + neck seam from behind)
co.location = Vector((0, dist, H * 0.5))
look_at(co, target)
scene.render.filepath = RENDER_PREFIX + "_rest_back.png"
bpy.ops.render.render(write_still=True)
print("BACK RENDER:", RENDER_PREFIX + "_rest_back.png")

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
co.location = Vector((0, -dist, H * 0.5))
look_at(co, target)
scene.render.filepath = RENDER_PREFIX + "_pose_front.png"
bpy.ops.render.render(write_still=True)
co.location = Vector((dist, 0, H * 0.5))
look_at(co, target)
scene.render.filepath = RENDER_PREFIX + "_pose_side.png"
bpy.ops.render.render(write_still=True)
print("POSE RENDERS done")
for b in pb:
    b.rotation_euler = (0, 0, 0)
    b.location = (0, 0, 0)
    b.scale = (1, 1, 1)
bpy.ops.object.mode_set(mode='OBJECT')
bpy.context.view_layer.objects.active = mesh
mesh.select_set(True); arm.select_set(True)

os.makedirs(os.path.dirname(OUT_PATH) or '.', exist_ok=True)
bpy.ops.export_scene.gltf(filepath=OUT_PATH, export_format='GLB',
                          export_skins=True, export_apply=True, export_yup=True,
                          export_animations=False)
print(f"EXPORTED {OUT_PATH} ({os.path.getsize(OUT_PATH)} bytes)")
print("=== BUILD DONE ===")
