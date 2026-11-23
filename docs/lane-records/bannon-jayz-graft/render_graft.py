"""Renders for the Kray-Z graft: front, back, posed (skinning proof),
head close-up (seam + tone check). Cycles CPU, 32 samples."""
import math, os, sys
import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))
GLB = os.path.join(WORK, "kray_z_default.glb")
OUT = os.path.join(WORK, "renders")
os.makedirs(OUT, exist_ok=True)

def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)

def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()

def setup_lights():
    world = bpy.data.worlds["World"]
    world.use_nodes = True
    bg = world.node_tree.nodes["Background"]
    bg.inputs["Color"].default_value = (0.07, 0.07, 0.09, 1.0)
    bg.inputs["Strength"].default_value = 1.0
    sun_data = bpy.data.lights.new("Key", "SUN")
    sun_data.energy = 3.0
    sun = bpy.data.objects.new("Key", sun_data)
    bpy.context.scene.collection.objects.link(sun)
    sun.rotation_euler = (math.radians(50), 0, math.radians(30))
    fill_data = bpy.data.lights.new("Fill", "SUN")
    fill_data.energy = 1.0
    fill = bpy.data.objects.new("Fill", fill_data)
    bpy.context.scene.collection.objects.link(fill)
    fill.rotation_euler = (math.radians(70), 0, math.radians(-120))

def frame_meshes(meshes):
    corners = []
    for o in meshes:
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs=[c.x for c in corners]; ys=[c.y for c in corners]; zs=[c.z for c in corners]
    center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2, (min(zs)+max(zs))/2))
    size = Vector((max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs)))
    return center, size

def render_view(name, direction, center, size, res=(768,1024), dist_mul=1.12):
    cam_data = bpy.data.cameras.new("Camera")
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new("Camera", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = res[0]/res[1]
    fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
    dist = max((size.z/2*dist_mul)/math.tan(fov_v/2),
               (max(size.x, size.y)/2*dist_mul)/math.tan(fov_h/2))
    d = Vector(direction).normalized()
    cam.location = center + d*dist
    look_at(cam, center)
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 32
    scene.cycles.use_denoising = True
    scene.render.resolution_x, scene.render.resolution_y = res
    scene.render.image_settings.file_format = "PNG"
    out = os.path.join(OUT, name + ".png")
    scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print("rendered", name, "->", out, flush=True)
    bpy.data.objects.remove(cam, do_unlink=True)
    bpy.data.cameras.remove(cam_data)

def pose_armature():
    arm = next((o for o in bpy.context.scene.objects if o.type == "ARMATURE"), None)
    if arm is None:
        print("POSE: no armature", flush=True)
        return []
    low = [(b.name.lower(), b.name) for b in arm.data.bones]
    def pick(*keys):
        for kl, kn in low:
            if any(k in kl for k in keys):
                return kn
        return None
    arm_bone = pick("shoulder", "upperarm", "upper_arm")
    leg_bone = pick("thigh", "upperleg", "upper_leg")
    spine_bone = pick("spine", "chest", "torso")
    head_bone = pick("j_head")
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    posed = []
    for bn, axis, ang in ((arm_bone, "X", 0.6), (leg_bone, "X", -0.5),
                          (spine_bone, "Z", 0.3), (head_bone, "Z", 0.35)):
        if bn and bn in arm.pose.bones:
            pb = arm.pose.bones[bn]
            pb.rotation_mode = "XYZ"
            setattr(pb.rotation_euler, axis.lower(), ang)
            posed.append((bn, axis, ang))
    bpy.ops.object.mode_set(mode="OBJECT")
    print("POSE:", posed, flush=True)
    return posed

clear_scene()
bpy.ops.import_scene.gltf(filepath=GLB)
for o in list(bpy.context.scene.objects):
    if o.type == "MESH" and "Icosphere" in o.name:
        bpy.data.objects.remove(o, do_unlink=True)
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
setup_lights()
center, size = frame_meshes(meshes)
print("full-body center", tuple(round(v,3) for v in center), "size", tuple(round(v,3) for v in size), flush=True)
# face is -Y in Blender; front view looks from -Y
render_view("kray_z_front", (0.15, -1.0, 0.08), center, size)
render_view("kray_z_back", (0.15, 1.0, 0.08), center, size)
# head close-up: frame the head mesh only
head = next(o for o in meshes if o.name == "M_Head")
hc, hs = frame_meshes([head])
render_view("kray_z_head_closeup", (0.25, -1.0, 0.15), hc, hs, res=(768,768), dist_mul=1.35)
# posed (skin + graft proof under motion): re-pose then 3/4 view
pose_armature()
bpy.context.view_layer.update()
center2, size2 = frame_meshes(meshes)
render_view("kray_z_posed", (0.45, -1.0, 0.22), center2, size2)
print("RENDER DONE", flush=True)
