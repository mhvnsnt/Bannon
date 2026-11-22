"""RigFix step 1: render rest poses + dump bone data for a sample of Bannon's
in-game default GLBs. Blender 4.0 headless, EEVEE.

Usage: blender -b --python rigfix_step1.py -- <outdir> <glb1> <glb2> ...
Writes <outdir>/<name>_front.png, <name>_side.png, <name>_bones.json
"""
import json
import math
import os
import sys

import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index("--") + 1:]
OUT_DIR = argv[0]
GLBS = argv[1:]
os.makedirs(OUT_DIR, exist_ok=True)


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


def setup_lights_camera(center, size):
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


def dump_bones(arm_obj):
    """Return per-bone diagnostics. NOTE: Blender's Bone.head/tail are NOT in
    armature space for these imports (verified: they read as parent-relative
    offsets) — the POSE bone head/tail are the true armature-space positions,
    so use those. Bone local axes come from matrix_local (verified: local +Y
    matches the pose-bone head->tail direction)."""
    arm = arm_obj.data
    out = []
    for b in arm.bones:
        pb = arm_obj.pose.bones.get(b.name)
        head = pb.head if pb else b.head
        tail = pb.tail if pb else b.tail
        m = b.matrix_local.to_3x3()
        x_axis = m @ Vector((1, 0, 0))
        y_axis = m @ Vector((0, 1, 0))
        z_axis = m @ Vector((0, 0, 1))
        head_tail = (tail - head)
        length = head_tail.length
        ht_dir = head_tail.normalized() if length > 1e-9 else Vector((0, 0, 0))
        y_align = math.degrees(y_axis.angle(ht_dir)) if length > 1e-9 else None
        out.append({
            "name": b.name,
            "parent": b.parent.name if b.parent else None,
            "head": [round(v, 4) for v in head],
            "tail": [round(v, 4) for v in tail],
            "length": round(length, 4),
            "y_align_deg": round(y_align, 2) if y_align is not None else None,
            "x_axis": [round(v, 3) for v in x_axis],
            "y_axis": [round(v, 3) for v in y_axis],
            "z_axis": [round(v, 3) for v in z_axis],
        })
    return out


def process(glb_path):
    name = os.path.splitext(os.path.basename(glb_path))[0]
    print(f"\n===== {name} =====")
    clear_scene()
    try:
        bpy.ops.import_scene.gltf(filepath=glb_path)
    except Exception as e:
        print(f"{name}: IMPORT FAILED: {e}")
        return
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    arms = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"]
    print(f"{name}: {len(meshes)} meshes, {len(arms)} armatures")
    if not meshes:
        print(f"{name}: NO MESHES")
        return
    # REST POSE: clear any embedded animation action (e.g. Tripo files ship a
    # CMU boxing clip) and reset every pose bone to identity, so the render
    # shows the bind/rest pose — not animation frame 1.
    for arm_obj in arms:
        try:
            arm_obj.animation_data_clear()
        except Exception:
            pass
        for pb in arm_obj.pose.bones:
            pb.location = (0, 0, 0)
            pb.rotation_quaternion = (1, 0, 0, 0)
            pb.rotation_euler = (0, 0, 0)
            pb.scale = (1, 1, 1)
    bpy.context.view_layer.update()
    # FRAME FROM THE SKELETON, not the meshes: Blender's glTF importer adds a
    # 2m placeholder Icosphere (collection 'glTF_not_exported') to every
    # import, which inflates a mesh-based bbox and mis-frames small models
    # (Wildebeest rendered tiny because of it). The pose-bone head/tail
    # extremes define the character's true extent. Fall back to meshes if
    # there is no armature.
    corners = []
    if arms:
        for arm_obj in arms:
            for pb in arm_obj.pose.bones:
                corners.append(arm_obj.matrix_world @ pb.head)
                corners.append(arm_obj.matrix_world @ pb.tail)
    else:
        for o in meshes:
            for c in o.bound_box:
                corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs) + max(xs)) / 2,
                     (min(ys) + max(ys)) / 2,
                     (min(zs) + max(zs)) / 2))
    size = Vector((max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs)))
    print(f"{name}: size={tuple(round(v, 3) for v in size)} "
          f"height_z={round(size.z, 3)}")
    # Re-center at origin (move top-level objects).
    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.location -= center
    center = Vector((0, 0, 0))

    # Bone dump.
    bone_data = []
    for arm_obj in arms:
        bone_data.extend(dump_bones(arm_obj))
    with open(os.path.join(OUT_DIR, name + "_bones.json"), "w") as f:
        json.dump({"model": name, "bones": bone_data,
                   "size": [round(v, 3) for v in size]}, f, indent=1)
    print(f"{name}: dumped {len(bone_data)} bones")

    cam, cam_data = setup_lights_camera(center, size)
    # Front view: model faces +Y in Blender after glTF import? glTF forward
    # is +Z in file space -> Blender -Y. Render both -Y (front) and +X (side).
    frame_camera(cam, cam_data, center, size, Vector((0, -1, 0.12)))
    render_view(os.path.join(OUT_DIR, name + "_front.png"))
    frame_camera(cam, cam_data, center, size, Vector((1, 0, 0.12)))
    render_view(os.path.join(OUT_DIR, name + "_side.png"))
    print(f"{name}: rendered")


for g in GLBS:
    process(g)
print("ALL DONE")
