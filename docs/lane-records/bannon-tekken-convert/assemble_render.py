# assemble_render.py — Blender 4.0.2 headless: import the 3 CUE4Parse GLBs
# (yos3_MSL body, yos3_PRP props, yos3_KAT katana), bind the T8 textures,
# render front + back with Cycles, and save the .blend for later assembly.
# Usage: blender --background --python assemble_render.py -- <workdir>
import bpy
import sys
import os
import math
import mathutils

argv = sys.argv[sys.argv.index("--") + 1:]
WORK = argv[0]
GLB_DIR = os.path.join(WORK, "cue4_out/zentools_out/Polaris/Content/Character/Item/model/unique/cml/preset/tk3")
TEX_DIR = os.path.join(WORK, "cue4_tex/zentools_out/Polaris/Content/Character/Item/model/unique/cml/preset/tk3")
GLTF_TEX = os.path.join(WORK, "tex_gltf")
RENDER_DIR = os.path.join(WORK, "renders")
os.makedirs(RENDER_DIR, exist_ok=True)

# Clear the default scene (Cube, Camera, Light) so it can't pollute the
# bounding box or the render.
bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights, bpy.data.materials):
    for block in list(coll):
        if block.users == 0:
            coll.remove(block)

# Importer: stock glTF (CUE4Parse output is standard glTF 2.0).
bpy.ops.preferences.addon_enable(module="io_scene_gltf2")

for name in ["yos3_MSL.glb", "yos3_PRP.glb", "yos3_KAT.glb"]:
    path = os.path.join(GLB_DIR, name)
    print("IMPORTING:", path)
    bpy.ops.import_scene.gltf(filepath=path)

# --- Scale check: CUE4Parse exports meters; umodel exports cm. ---
def mesh_bbox():
    mins = mathutils.Vector((1e9, 1e9, 1e9))
    maxs = mathutils.Vector((-1e9, -1e9, -1e9))
    for obj in bpy.data.objects:
        if obj.type == 'MESH' and obj.name.startswith('yos3_'):
            for c in obj.bound_box:
                w = obj.matrix_world @ mathutils.Vector(c)
                mins = mathutils.Vector((min(mins[i], w[i]) for i in range(3)))
                maxs = mathutils.Vector((max(maxs[i], w[i]) for i in range(3)))
    return mins, maxs

mins, maxs = mesh_bbox()
height = maxs.z - mins.z
print("RAW height: %.4f m  bbox min %s max %s" % (height, tuple(round(v,3) for v in mins), tuple(round(v,3) for v in maxs)))
if height < 0.5:
    print("SCALE FIX: cm-scale detected, x100")
    for obj in list(bpy.context.scene.objects):
        if obj.parent is None:
            obj.scale = (100.0, 100.0, 100.0)
            bpy.context.view_layer.objects.active = obj
            bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    mins, maxs = mesh_bbox()
    height = maxs.z - mins.z
    print("FIXED height: %.3f m" % height)

# --- Texture binding ---
# Material -> texture part: MI_CH_cml_bdf_3_Head -> Head, ..._Swords -> Arms.
def part_for(mat_name):
    for part in ("Head", "Body", "Arms", "Legs"):
        if part in mat_name:
            return part
    if "Swords" in mat_name:
        return "Arms"
    return None

def load_img(path, colorspace):
    img = bpy.data.images.load(path, check_existing=True)
    img.colorspace_settings.name = colorspace
    return img

for mat in bpy.data.materials:
    part = part_for(mat.name)
    if part is None:
        print("SKIP material (no part):", mat.name)
        continue
    mat.use_nodes = True
    nt = mat.node_tree
    bsdf = None
    for node in nt.nodes:
        if node.type == 'BSDF_PRINCIPLED':
            bsdf = node
            break
    if bsdf is None:
        print("NO BSDF in", mat.name)
        continue
    # Clear existing texture links on the inputs we manage.
    def link_tex(img_path, colorspace, input_name, node_label):
        img = load_img(img_path, colorspace)
        tex = nt.nodes.new('ShaderNodeTexImage')
        tex.image = img
        tex.label = node_label
        if input_name == 'Normal':
            nmap = nt.nodes.new('ShaderNodeNormalMap')
            nt.links.new(tex.outputs['Color'], nmap.inputs['Color'])
            nt.links.new(nmap.outputs['Normal'], bsdf.inputs['Normal'])
        else:
            nt.links.new(tex.outputs['Color'], bsdf.inputs[input_name])
        return tex
    d_path = os.path.join(TEX_DIR, "%s_D.png" % part)
    n_path = os.path.join(TEX_DIR, "%s_N.png" % part)
    orm_path = os.path.join(GLTF_TEX, "%s_ORM.png" % part)
    em_path = os.path.join(GLTF_TEX, "%s_EM.png" % part)
    if os.path.exists(d_path):
        link_tex(d_path, 'sRGB', 'Base Color', 'D')
    if os.path.exists(n_path):
        link_tex(n_path, 'Non-Color', 'Normal', 'N')
    if os.path.exists(orm_path):
        orm = link_tex(orm_path, 'Non-Color', 'Roughness', 'ORM')
        # glTF ORM: G=roughness, B=metallic — separate channels.
        sep = nt.nodes.new('ShaderNodeSeparateColor')
        nt.links.new(orm.outputs['Color'], sep.inputs['Color'])
        # Re-wire: roughness from G, metallic from B.
        for l in list(nt.links):
            if l.from_node == orm and l.to_socket == bsdf.inputs['Roughness']:
                nt.links.remove(l)
        nt.links.new(sep.outputs['Green'], bsdf.inputs['Roughness'])
        nt.links.new(sep.outputs['Blue'], bsdf.inputs['Metallic'])
    if os.path.exists(em_path):
        link_tex(em_path, 'sRGB', 'Emission Color', 'EM')
        bsdf.inputs['Emission Strength'].default_value = 1.0
    print("TEXTURED:", mat.name, "->", part)

# --- Structure report ---
print("=== STRUCTURE REPORT ===")
for obj in bpy.data.objects:
    extra = ""
    if obj.type == 'MESH':
        me = obj.data
        mats = [m.name if m else "(none)" for m in me.materials]
        extra = "verts=%d faces=%d mats=%s" % (len(me.vertices), len(me.polygons), mats)
    elif obj.type == 'ARMATURE':
        extra = "bones=%d" % len(obj.data.bones)
    print("  %-10s %-40s %s" % (obj.type, obj.name, extra))
print("materials:", [m.name for m in bpy.data.materials])
print("images:", len(bpy.data.images))
# Icosphere diagnostics: CUE4Parse added 3 untextured icospheres — where are
# they and what do they belong to?
for obj in bpy.data.objects:
    if 'Icosphere' in obj.name:
        print("ICOSPHERE %s loc=%s scale=%s parent=%s" % (
            obj.name, tuple(round(v,3) for v in obj.location),
            tuple(round(v,3) for v in obj.scale),
            obj.parent.name if obj.parent else None))
mins, maxs = mesh_bbox()
print("bbox min:", tuple(round(v,3) for v in mins), "max:", tuple(round(v,3) for v in maxs))
print("height: %.3f m" % (maxs.z - mins.z))
print("=== END REPORT ===")

# --- Render setup: Cycles CPU, front + back ---
scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
scene.cycles.samples = 64
scene.render.resolution_x = 768
scene.render.resolution_y = 1024
scene.render.film_transparent = False
# World: neutral light grey so the model reads clearly.
world = bpy.data.worlds['World']
world.use_nodes = True
bg = world.node_tree.nodes['Background']
bg.inputs['Color'].default_value = (0.85, 0.85, 0.85, 1.0)
bg.inputs['Strength'].default_value = 1.0

# Center of the model (for camera target).
center = (mins + maxs) / 2.0
height = maxs.z - mins.z
dist = height * 2.2

# Camera (front = -Y looking toward +Y; model faces +Y in glTF? verify by render).
cam_data = bpy.data.cameras.new('Cam')
cam = bpy.data.objects.new('Cam', cam_data)
scene.collection.objects.link(cam)
scene.camera = cam
cam.location = (center.x, center.y - dist, center.z)
# Point at center.
direction = center - cam.location
rot = direction.to_track_quat('-Z', 'Y')
cam.rotation_euler = rot.to_euler()

# Key light + fill.
sun_data = bpy.data.lights.new('Sun', 'SUN')
sun_data.energy = 3.0
sun = bpy.data.objects.new('Sun', sun_data)
scene.collection.objects.link(sun)
sun.location = (center.x + 3, center.y - 4, center.z + 5)
sun.rotation_euler = (math.radians(50), 0, math.radians(30))

area_data = bpy.data.lights.new('Fill', 'AREA')
area_data.energy = 800.0
area_data.size = 5.0
area = bpy.data.objects.new('Fill', area_data)
scene.collection.objects.link(area)
area.location = (center.x - 3, center.y - 3, center.z + 2)
area.rotation_euler = rot.to_euler()

scene.render.filepath = os.path.join(RENDER_DIR, "front.png")
bpy.ops.render.render(write_still=True)
print("RENDERED front.png")

# Back view: swing the camera around.
cam.location = (center.x, center.y + dist, center.z)
direction = center - cam.location
rot = direction.to_track_quat('-Z', 'Y')
cam.rotation_euler = rot.to_euler()
scene.render.filepath = os.path.join(RENDER_DIR, "back.png")
bpy.ops.render.render(write_still=True)
print("RENDERED back.png")

bpy.ops.wm.save_as_mainfile(filepath=os.path.join(WORK, "trap_shinobi_assembled.blend"))
print("SAVED trap_shinobi_assembled.blend")
