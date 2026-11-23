"""Isolate the lapel patch: render the close-up with (a) the head mesh
hidden, (b) the jacket hidden. Same camera as the close-up render."""
import math, os, sys
import bpy
from mathutils import Vector

MODE = sys.argv[sys.argv.index("--") + 1]  # nohead | nojacket
WORK = os.path.dirname(os.path.abspath(__file__))
GLB = os.path.join(WORK, "kray_z_default.glb")
OUT = os.path.join(WORK, "renders")

def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)
for o in list(bpy.context.scene.objects):
    if o.type == "MESH" and "Icosphere" in o.name:
        bpy.data.objects.remove(o, do_unlink=True)
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
head = next(o for o in meshes if o.name == "M_Head")
jacket = next(o for o in meshes if o.name == "M_Jacket")
if MODE == "nohead":
    head.hide_render = True
elif MODE == "nojacket":
    jacket.hide_render = True
else:
    raise SystemExit(f"unknown mode {MODE}")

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

corners = [head.matrix_world @ Vector(c) for c in head.bound_box]
xs=[c.x for c in corners]; ys=[c.y for c in corners]; zs=[c.z for c in corners]
center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2, (min(zs)+max(zs))/2))
size = Vector((max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs)))
cam_data = bpy.data.cameras.new("Camera")
cam_data.lens = 50
cam_data.sensor_fit = "VERTICAL"
cam = bpy.data.objects.new("Camera", cam_data)
bpy.context.scene.collection.objects.link(cam)
bpy.context.scene.camera = cam
fov_v = cam_data.angle
aspect = 1.0
fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
dist = max((size.z/2*1.35)/math.tan(fov_v/2),
           (max(size.x, size.y)/2*1.35)/math.tan(fov_h/2))
d = Vector((0.25, -1.0, 0.15)).normalized()
cam.location = center + d*dist
look_at(cam, center)
scene = bpy.context.scene
scene.render.engine = "CYCLES"
scene.cycles.device = "CPU"
scene.cycles.samples = 32
scene.cycles.use_denoising = True
scene.render.resolution_x, scene.render.resolution_y = (768, 768)
scene.render.image_settings.file_format = "PNG"
out = os.path.join(OUT, f"isolate_{MODE}.png")
scene.render.filepath = out
bpy.ops.render.render(write_still=True)
print("rendered isolate", MODE, "->", out, flush=True)
