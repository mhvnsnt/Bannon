"""Render ONE view of the Kray-Z graft (resumable: one Blender call per
view, so a VM restart only loses the in-flight view).
Usage: blender -b --python render_one.py -- <front|back|closeup|posed>"""
import math, os, sys
import bpy
from mathutils import Vector

VIEW = sys.argv[sys.argv.index("--") + 1]
WORK = os.path.dirname(os.path.abspath(__file__))
GLB = os.path.join(WORK, "kray_z_default.glb")
OUT = os.path.join(WORK, "renders")
os.makedirs(OUT, exist_ok=True)
NAMES = {"front": "kray_z_front", "back": "kray_z_back",
         "closeup": "kray_z_head_closeup", "posed": "kray_z_posed"}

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

def pose_armature():
    arm = next((o for o in bpy.context.scene.objects if o.type == "ARMATURE"), None)
    if arm is None:
        print("POSE: no armature", flush=True)
        return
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
    # NOTE: the head bone is NOT rotated here. The 2K skeleton's J_Head
    # pivot sits at Y=0.398 (measured in the SOURCE suit GLB too) -- an
    # isolated J_Head rotation swings the head ~0.5m (proven numerically
    # on the source GLB as well: mean disp 0.415m). Real 2K clips drive
    # the full chain with rotations + translations; an isolated head
    # rotation is not representative. The wave lanes' method (shoulder +
    # thigh + spine only) is the valid skinning proof.
    for bn, axis, ang in ((arm_bone, "X", 0.6), (leg_bone, "X", -0.5),
                          (spine_bone, "Z", 0.3)):
        if bn and bn in arm.pose.bones:
            pb = arm.pose.bones[bn]
            pb.rotation_mode = "XYZ"
            setattr(pb.rotation_euler, axis.lower(), ang)
            posed.append((bn, axis, ang))
    bpy.ops.object.mode_set(mode="OBJECT")
    print("POSE:", posed, flush=True)

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)
for o in list(bpy.context.scene.objects):
    if o.type == "MESH" and "Icosphere" in o.name:
        bpy.data.objects.remove(o, do_unlink=True)
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
setup_lights()
if VIEW == "front":
    c, s = frame_meshes(meshes)
    render_view(NAMES["front"], (0.15, -1.0, 0.08), c, s)
elif VIEW == "back":
    c, s = frame_meshes(meshes)
    render_view(NAMES["back"], (0.15, 1.0, 0.08), c, s)
elif VIEW == "closeup":
    head = next(o for o in meshes if o.name == "M_Head")
    hc, hs = frame_meshes([head])
    render_view(NAMES["closeup"], (0.25, -1.0, 0.15), hc, hs, res=(768,768), dist_mul=1.35)
elif VIEW == "posed":
    pose_armature()
    bpy.context.view_layer.update()
    c, s = frame_meshes(meshes)
    render_view(NAMES["posed"], (0.45, -1.0, 0.22), c, s)
else:
    raise SystemExit(f"unknown view {VIEW}")
print("RENDER DONE", VIEW, flush=True)
