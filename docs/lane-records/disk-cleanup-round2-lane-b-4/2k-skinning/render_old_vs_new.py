"""Old-vs-new skinning proof renders: pose the same model from the OLD
(PR #221) converter and the NEW (fixed) converter with identical joint
rotations and render side by side. Any visible difference is the skin
fix — nothing else differs (same meshes, same textures, same pose).

THE REST POSE IS A T-POSE (arms horizontal, wrists at 1.40m — measured
from the mesh, 2026-11-21), not an A-pose. The old script assumed a
hanging arm and flexed about the X axis, which swung the forearms
sideways. The poses below are defined for the T-pose rest:
  elbow90 : both elbows flex 90 deg — forearm sweeps FORWARD in the
            horizontal plane (L: R_Z(-90), R: R_Z(+90) in Blender
            armature space, where forward is -Y and up is +Z).
  twist90 : both elbows flex 45 deg + forearms twist 90 deg about their
            own long axis (bone tail-head direction — exact now that
            the skeleton is correct).

Views: full-body front 3/4 + close-up on the left elbow.
NOTE: the OLD GLBs have the inverted (XYZ-Euler) skeleton, so their
close-ups frame the wrong body part (the elbow joint sits at the wrong
place) and their posed bodies deform wrong — that IS the defect being
demonstrated. The full-body views are the primary old-vs-new comparison.

Rotation math: rotations are armature-space, applied to a pose bone as
D = restQ^-1 @ Qw @ restQ (conjugation — verified to 0.0-0.1 deg in the
pole-replica renders). With the ZYX-Euler fix the armature is in the
right frame, so this conjugation now produces the intended motion.

Usage: blender -b --python render_old_vs_new.py
Writes renders/ovn2_<model>_<pose>_<old|new>_<view>.png
"""
import math
import os
import sys

import bpy
from mathutils import Matrix, Quaternion, Vector

WORK = "/home/hatch/workspace/bannon-2k-skinning"
OUTD = os.path.join(WORK, "renders")
os.makedirs(OUTD, exist_ok=True)

MODELS = [
    ("aj_styles", os.path.join(WORK, "converted-old/aj_styles_default_old.glb"),
     os.path.join(WORK, "converted-textured/aj_styles_default.glb")),
    ("flair_clash", os.path.join(WORK, "converted-old/flair_clash_default_old.glb"),
     os.path.join(WORK, "converted-textured/flair_clash_default.glb")),
]

Z_AXIS = Vector((0, 0, 1))  # armature space (Blender, Z-up): T-pose
# elbow-flex axis — the forearm sweeps forward (-Y) in the horizontal
# plane. (First attempt used Y — that swung the forearm UP, not forward:
# in Blender space R_Y(-90) maps +X to +Z.)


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


def frame_camera(cam, cam_data, center, size, direction, margin=1.12):
    fov_v = cam_data.angle
    aspect = 768 / 1024
    fov_h = 2 * math.atan(math.tan(fov_v / 2) * aspect)
    height = size.z
    width = max(size.x, size.y)
    dist_v = (height / 2 * margin) / math.tan(fov_v / 2)
    dist_h = (width / 2 * margin) / math.tan(fov_h / 2)
    dist = max(dist_v, dist_h)
    cam.location = center + direction.normalized() * dist
    look_at(cam, center)


def render_view(out_path, res=(640, 853)):
    scene = bpy.context.scene
    # Cycles CPU: EEVEE+llvmpipe stalls on these textured GLBs (one frame
    # stuck >25 min at "Rendering 1/32 samples" under 7-way Blender
    # contention, 2026-11-21). Cycles is the proven renderer for these
    # exact GLBs (wave3c render_fixed.py).
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 24
    scene.cycles.use_denoising = True
    scene.render.resolution_x, scene.render.resolution_y = res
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


def world_rot_on_bone(pb, q_world):
    """Return the pose-bone delta that rotates the bone by q_world in
    armature space: D = restQ^-1 @ Qw @ restQ."""
    rest = pb.bone.matrix_local.to_quaternion()
    return rest.inverted() @ q_world @ rest


def set_bone_world_rot(pb, q_world):
    pb.rotation_mode = "QUATERNION"
    pb.rotation_quaternion = world_rot_on_bone(pb, q_world)


def apply_pose(arm_obj, pose):
    """Apply one of the poses. Returns the focus joint name. Prints the
    left wrist position before/after so a wrong axis shows up in the log
    instead of only in the render."""
    def wrist_pos():
        pb = arm_obj.pose.bones["J_Wrist_L"]
        w = arm_obj.matrix_world @ pb.head
        return f"({w.x:+.2f},{w.y:+.2f},{w.z:+.2f})"
    before = wrist_pos()
    if pose == "elbow90":
        # T-pose rest: forearm points out (+X left / -X right); flex
        # sweeps it forward (-Y, the facing direction) in the horizontal
        # plane: R_Z(-90) maps +X to -Y; R_Z(+90) maps -X to -Y.
        set_bone_world_rot(arm_obj.pose.bones["J_Elbow_L"],
                           Quaternion(Z_AXIS, math.radians(-90)))
        set_bone_world_rot(arm_obj.pose.bones["J_Elbow_R"],
                           Quaternion(Z_AXIS, math.radians(90)))
        bpy.context.view_layer.update()
        print(f"  elbow90 wrist L: {before} -> {wrist_pos()}", flush=True)
        return "J_Elbow_L"
    if pose == "twist90":
        for side, flex_sign in (("L", -1), ("R", 1)):
            pb = arm_obj.pose.bones[f"J_Elbow_{side}"]
            q_flex = Quaternion(Z_AXIS, math.radians(45 * flex_sign))
            # Twist about the bone's own rest direction (exact axis —
            # the forearm long axis, now correct with the ZYX fix).
            axis = (pb.bone.tail_local - pb.bone.head_local).normalized()
            q_twist = Quaternion(axis, math.radians(90))
            set_bone_world_rot(pb, q_flex @ q_twist)
        bpy.context.view_layer.update()
        print(f"  twist90 wrist L: {before} -> {wrist_pos()}", flush=True)
        return "J_Elbow_L"
    raise ValueError(pose)


def mesh_extremes():
    corners = []
    for o in bpy.context.scene.objects:
        if o.type != "MESH":
            continue
        if any(c.name == "glTF_not_exported" for c in o.users_collection):
            continue
        if "icosphere" in o.name.lower() or "placeholder" in o.name.lower():
            continue
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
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
        return
    dz = -min_z
    for o in bpy.context.scene.objects:
        if o.parent is None and o.type in ("ARMATURE", "MESH", "EMPTY"):
            o.location.z += dz
    bpy.context.view_layer.update()


def render_model_version(model, version, glb_path):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    arms = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"]
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    print(f"{model}/{version}: {len(meshes)} meshes, {len(arms)} armatures",
          flush=True)
    arm_obj = arms[0]
    try:
        arm_obj.animation_data_clear()
    except Exception:
        pass
    cam, cam_data = setup_lights_camera()
    # Reduced set (Blender contention: 7 concurrent renders on 1.5 CPUs):
    # elbow90 full+close is the skin-weight proof (elbow crease is where
    # weight errors show); twist90 close shows the forearm-twist helpers.
    # raise45 dropped — shoulder raise is less revealing than elbow flex.
    for pose, views in (("elbow90", ("full", "close")),
                        ("twist90", ("close",))):
        reset_pose(arm_obj)
        focus = apply_pose(arm_obj, pose)
        bpy.context.view_layer.update()
        ground_character()
        center, size = mesh_extremes()
        if "full" in views:
            # Full body, front 3/4 (same direction as render_fixed.py).
            frame_camera(cam, cam_data, center, size, Vector((0.45, -1.0, 0.22)))
            out = os.path.join(OUTD, f"ovn2_{model}_{pose}_{version}_full.png")
            render_view(out)
            print(f"  rendered {os.path.basename(out)}", flush=True)
        if "close" in views:
            # Close-up on the focus joint.
            pb = arm_obj.pose.bones[focus]
            joint_w = arm_obj.matrix_world @ pb.head
            close_size = Vector((0.55, 0.55, 0.55))
            frame_camera(cam, cam_data, joint_w, close_size,
                         Vector((0.45, -1.0, 0.22)), margin=1.0)
            out = os.path.join(OUTD, f"ovn2_{model}_{pose}_{version}_close.png")
            render_view(out)
            print(f"  rendered {os.path.basename(out)}", flush=True)


def main():
    versions = os.environ.get("OVN_VERSIONS", "old,new").split(",")
    for model, old_glb, new_glb in MODELS:
        if "old" in versions:
            render_model_version(model, "old", old_glb)
        if "new" in versions:
            render_model_version(model, "new", new_glb)
    print("OLD-VS-NEW RENDERS DONE", flush=True)


main()
