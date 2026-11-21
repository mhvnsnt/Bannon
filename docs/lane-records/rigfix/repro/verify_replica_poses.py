"""Verify the replica pose transfer + render the missing guard front view.

Same pose application as render_replica_poses.py, but prints the
Blender-vs-replica XvsFwd comparison per bone (with flush) and renders only
render_guard_front.png. Run in the foreground so output is not lost.
"""
import json
import math
import os
import sys

sys.stdout.reconfigure(line_buffering=True)

import bpy
from mathutils import Matrix, Quaternion, Vector

OUTD = "/home/hatch/workspace/bannon-rigfix/repro"
GLB = "/home/hatch/workspace/bannon-rigfix/decompressed/BANNON_rigged_decomp.glb"
REPLICA = os.path.join(OUTD, "replica_results.json")
FWD = Vector((1, 0, 0))


def q_xyzW_to_blender(q):
    return Quaternion((q[3], q[0], q[1], q[2]))


def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.armatures, bpy.data.cameras,
                 bpy.data.lights, bpy.data.materials, bpy.data.images,
                 bpy.data.actions):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def setup_lights_camera():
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
    cam_data = bpy.data.cameras.new("Camera")
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new("Camera", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    return cam, cam_data


def frame_camera(cam, cam_data, center, size, direction):
    fov_v = cam_data.angle
    aspect = 768 / 1024
    fov_h = 2 * math.atan(math.tan(fov_v / 2) * aspect)
    height = size.z
    width = max(size.x, size.y)
    dist_v = (height / 2 * 1.12) / math.tan(fov_v / 2)
    dist_h = (width / 2 * 1.12) / math.tan(fov_h / 2)
    dist = max(dist_v, dist_h)
    cam.location = center + direction.normalized() * dist
    look_at(cam, center)


def render_view(out_path):
    scene = bpy.context.scene
    scene.render.engine = "BLENDER_EEVEE"
    scene.eevee.taa_render_samples = 32
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.resolution_percentage = 100
    scene.render.image_settings.file_format = "PNG"
    scene.render.filepath = out_path
    bpy.ops.render.render(write_still=True)


def reset_pose(arm_obj):
    for pb in arm_obj.pose.bones:
        pb.location = (0, 0, 0)
        pb.rotation_mode = "QUATERNION"
        pb.rotation_quaternion = (1, 0, 0, 0)
        pb.scale = (1, 1, 1)


def apply_replica_pose(arm_obj, per_bone):
    n = 0
    for name, rec in per_bone.items():
        pb = arm_obj.pose.bones.get(name)
        if pb is None:
            print(f"  WARN: no pose bone {name}")
            continue
        rest = q_xyzW_to_blender(rec["restQ"])
        loc = q_xyzW_to_blender(rec["localQ"])
        pb.rotation_mode = "QUATERNION"
        pb.rotation_quaternion = rest.inverted() @ loc
        n += 1
    bpy.context.view_layer.update()
    return n


def verify_pose(arm_obj, per_bone, label):
    worst = 0.0
    worst_name = None
    print(f"VERIFY {label}: bone | blender XvsFwd - replica XvsFwd |")
    for name, rec in sorted(per_bone.items()):
        pb = arm_obj.pose.bones.get(name)
        if pb is None:
            continue
        wm = arm_obj.matrix_world @ pb.matrix
        xw = (wm.to_3x3() @ Vector((1, 0, 0))).normalized()
        ang = math.degrees(xw.angle(FWD))
        diff = abs(ang - rec["XvsFwd"])
        if diff > worst:
            worst, worst_name = diff, name
        print(f"  {name.replace('mixamorig:', ''):15s} blender={ang:6.1f} replica={rec['XvsFwd']:6.1f} diff={diff:5.1f}")
    print(f"VERIFY {label}: MAX diff = {worst:.1f} deg ({worst_name})")
    return worst


def skeleton_extremes(arm_obj):
    corners = []
    for pb in arm_obj.pose.bones:
        corners.append(arm_obj.matrix_world @ pb.head)
        corners.append(arm_obj.matrix_world @ pb.tail)
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs) + max(xs)) / 2,
                     (min(ys) + max(ys)) / 2,
                     (min(zs) + max(zs)) / 2))
    size = Vector((max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs)))
    return center, size


def ground_character():
    min_z = None
    for o in bpy.context.scene.objects:
        if o.type != "MESH":
            continue
        if any(c.name == "glTF_not_exported" for c in o.users_collection):
            continue
        if "icosphere" in o.name.lower() or "placeholder" in o.name.lower():
            continue
        for c in o.bound_box:
            z = (o.matrix_world @ Vector(c)).z
            min_z = z if min_z is None else min(min_z, z)
    if min_z is None:
        return 0.0
    dz = -min_z
    for o in bpy.context.scene.objects:
        if o.parent is None and o.type in ("ARMATURE", "MESH", "EMPTY"):
            o.location.z += dz
    bpy.context.view_layer.update()
    return dz


def main():
    with open(REPLICA) as f:
        replica = json.load(f)
    results = replica["results"]
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=GLB)
    arms = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"]
    arm_obj = arms[0]
    try:
        arm_obj.animation_data_clear()
    except Exception:
        pass
    cam, cam_data = setup_lights_camera()

    # REST verify (identity pose vs replica rest values).
    reset_pose(arm_obj)
    bpy.context.view_layer.update()
    print("VERIFY rest: blender rest XvsFwd vs replica restXvsFwd")
    worst = 0.0
    worst_name = None
    for name, rec in sorted(results["guard"]["perBone"].items()):
        pb = arm_obj.pose.bones.get(name)
        if pb is None:
            continue
        wm = arm_obj.matrix_world @ pb.matrix
        xw = (wm.to_3x3() @ Vector((1, 0, 0))).normalized()
        ang = math.degrees(xw.angle(FWD))
        diff = abs(ang - rec["restXvsFwd"])
        if diff > worst:
            worst, worst_name = diff, name
        print(f"  {name.replace('mixamorig:', ''):15s} blender={ang:6.1f} replica={rec['restXvsFwd']:6.1f} diff={diff:5.1f}")
    print(f"VERIFY rest: MAX diff = {worst:.1f} deg ({worst_name})")

    for pose in ["getup", "gore45", "guard"]:
        reset_pose(arm_obj)
        n = apply_replica_pose(arm_obj, results[pose]["perBone"])
        print(f"\n===== {pose}: applied {n} bones =====")
        verify_pose(arm_obj, results[pose]["perBone"], pose)
        if pose == "guard":
            ground_character()
            center, size = skeleton_extremes(arm_obj)
            frame_camera(cam, cam_data, center, size, Vector((1, 0, 0.12)))
            render_view(os.path.join(OUTD, "render_guard_front.png"))
            print("rendered render_guard_front.png")
    print("VERIFY ALL DONE")


main()
