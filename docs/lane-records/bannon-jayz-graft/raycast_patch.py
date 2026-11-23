"""Raycast from the close-up camera through the patch pixels (x 560-630,
y 440-500) and report the first-hit object + 3D location. Ground truth
for what the lapel patch is."""
import math, os, sys
import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))
GLB = os.path.join(WORK, "kray_z_default.glb")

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
fov_h = 2*math.atan(math.tan(fov_v/2)*1.0)
dist = max((size.z/2*1.35)/math.tan(fov_v/2),
           (max(size.x, size.y)/2*1.35)/math.tan(fov_h/2))
d = Vector((0.25, -1.0, 0.15)).normalized()
cam.location = center + d*dist
look_at(cam, center)
scene = bpy.context.scene
scene.render.resolution_x, scene.render.resolution_y = (768, 768)
bpy.context.view_layer.update()
depsgraph = bpy.context.evaluated_depsgraph_get()

def ray_pixel(px, py):
    # normalized device coords -> camera ray
    ndc_x = (px + 0.5) / 768 * 2 - 1
    ndc_y = 1 - (py + 0.5) / 768 * 2
    # camera-space direction
    tan_v = math.tan(fov_v / 2)
    tan_h = math.tan(fov_h / 2)
    d_cam = Vector((ndc_x * tan_h, ndc_y * tan_v, -1.0)).normalized()
    origin = cam.matrix_world.translation
    direction = (cam.matrix_world.to_3x3() @ d_cam).normalized()
    hit, loc, normal, index, obj, mat = scene.ray_cast(depsgraph, origin, direction)
    return hit, loc, obj

print("PATCH PIXEL RAYCAST (Blender coords: face is -Y, up is +Z):")
for py in (475, 485, 495, 505, 515, 525):
    row = []
    for px in (570, 580, 590, 600, 610):
        hit, loc, obj = ray_pixel(px, py)
        if hit:
            row.append(f"({px},{py}):{obj.name}@({loc.x:.3f},{loc.y:.3f},{loc.z:.3f})")
        else:
            row.append(f"({px},{py}):MISS")
    print(" | ".join(row), flush=True)
print("RAYCAST DONE", flush=True)
