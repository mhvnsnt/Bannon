"""RigFix repro: render the RETARGETED poses (replica quaternions) on the real
BANNON GLB in Blender, to show the twist the engine's retarget produces.

Reads ~/workspace/bannon-rigfix/repro/replica_results.json (converged local
quaternions per mapped bone, computed by retarget_replica.cjs from the engine's
own _aimLocal + BONE_MAP_EXACT + the real GLB rest skeleton + the real physics
poses). Applies the per-bone delta D = restQ^-1 * localQ to each pose bone
(Blender pose-bone rotation_quaternion is a rotation in the bone's rest-local
frame, exactly what D is), then renders a front-3/4 view.

VERIFICATION (printed per pose): for every mapped bone, the world-space angle
between the bone's local X axis and the model facing direction (+X, confirmed
by the rest renders: the face points +X in Blender world space) is compared
against the replica's XvsFwd. If the max difference is a few degrees, the
render faithfully shows the engine's retargeted pose.

Grounding: after posing, the whole character is shifted in Z so the lowest
mesh point (boots) touches Z=0, the same ground relationship as the rest
render. Camera framing follows the posed skeleton extremes (step-1 method).

Usage: blender -b --python render_replica_poses.py
Writes ~/workspace/bannon-rigfix/repro/render_*.png
"""
import json
import math
import os
import sys

import bpy
from mathutils import Matrix, Quaternion, Vector

REPO = "/home/hatch/workspace/bannon-upgrade"
OUTD = "/home/hatch/workspace/bannon-rigfix/repro"
# Decompressed copy: Blender 4.0.2 cannot read the repo GLB's meshopt
# compression. Skeleton verified identical to the repo GLB (max rotation diff
# 5e-10, max translation diff 3.5e-9 — float re-serialization only).
GLB = "/home/hatch/workspace/bannon-rigfix/decompressed/BANNON_rigged_decomp.glb"
REPLICA = os.path.join(OUTD, "replica_results.json")
FWD = Vector((1, 0, 0))  # model faces +X in Blender world space (verified)

POSES = ["getup", "gore45", "guard"]


def q_xyzW_to_blender(q):
    # glTF/three.js (x,y,z,w) -> Blender (w,x,y,z)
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
        delta = rest.inverted() @ loc
        pb.rotation_mode = "QUATERNION"
        pb.rotation_quaternion = delta
        n += 1
    bpy.context.view_layer.update()
    return n


def verify_pose(arm_obj, per_bone, label):
    """Compare Blender world-space X-vs-facing against the replica's XvsFwd."""
    worst = 0.0
    worst_name = None
    print(f"  verify {label}: bone XvsFwd blender-vs-replica")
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
    print(f"  verify {label}: MAX |blender - replica| XvsFwd = {worst:.1f} deg ({worst_name})")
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
    """Shift all top-level objects so the lowest real-mesh point sits at Z=0.
    Excludes the glTF importer's 2m placeholder icosphere (collection
    'glTF_not_exported')."""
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
        print("  ground: no mesh bbox found, skipping")
        return 0.0
    dz = -min_z
    for o in bpy.context.scene.objects:
        if o.parent is None and o.type in ("ARMATURE", "MESH", "EMPTY"):
            o.location.z += dz
    bpy.context.view_layer.update()
    print(f"  ground: shifted Z by {dz:.3f} (was min {min_z:.3f})")
    return dz


def main():
    with open(REPLICA) as f:
        replica = json.load(f)
    results = replica["results"]
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=GLB)
    arms = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"]
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    print(f"imported: {len(meshes)} meshes, {len(arms)} armatures")
    arm_obj = arms[0]
    try:
        arm_obj.animation_data_clear()
    except Exception:
        pass
    cam, cam_data = setup_lights_camera()

    # REST reference (same 3/4 camera as the posed renders).
    reset_pose(arm_obj)
    bpy.context.view_layer.update()
    ground_character()
    center, size = skeleton_extremes(arm_obj)
    print(f"rest: size={tuple(round(v, 3) for v in size)}")
    frame_camera(cam, cam_data, center, size, Vector((1, -1, 0.25)))
    render_view(os.path.join(OUTD, "render_rest_34.png"))
    print("rendered render_rest_34.png")

    for pose in POSES:
        reset_pose(arm_obj)
        per_bone = results[pose]["perBone"]
        n = apply_replica_pose(arm_obj, per_bone)
        print(f"\n===== {pose}: applied {n} bones =====")
        verify_pose(arm_obj, per_bone, pose)
        ground_character()
        center, size = skeleton_extremes(arm_obj)
        print(f"{pose}: size={tuple(round(v, 3) for v in size)}")
        frame_camera(cam, cam_data, center, size, Vector((1, -1, 0.25)))
        render_view(os.path.join(OUTD, f"render_{pose}_34.png"))
        print(f"rendered render_{pose}_34.png")
        if pose == "guard":
            # True front as well for the worst-twist pose.
            frame_camera(cam, cam_data, center, size, Vector((1, 0, 0.12)))
            render_view(os.path.join(OUTD, "render_guard_front.png"))
            print("rendered render_guard_front.png")
    print("ALL DONE")


main()
