"""Render proof: pose a real 2K26 GLB with retargeted AnimIT clips and
render sampled frames. One Blender invocation per clip (import once,
re-pose per frame). Pose math (verified against the importer's axis
conversion): the importer left-multiplies every bone's rest matrix by
C = +90deg about X, which cancels in parent space, so the Blender pose
quat for a bone is rest_gltf^-1 x clip_quat (glTF [x,y,z,w] -> Blender
(w,x,y,z)). Root motion goes on the armature object: three-space
(tx,ty,tz) -> Blender (tx,-tz,ty).

Usage: blender -b --python proof_render.py -- <poses.json> <clip_index> <out_dir>
"""
import json, math, os, sys
import bpy
from mathutils import Vector, Quaternion

_argv = sys.argv[sys.argv.index("--") + 1:]
POSES_JSON, CLIP_IDX, OUT_DIR = _argv[0], int(_argv[1]), _argv[2]
os.makedirs(OUT_DIR, exist_ok=True)

data = json.load(open(POSES_JSON))
GLB_PATH = data["model"]
REST = data["restQuats"]  # glTF [x,y,z,w]
clip = data["clips"][CLIP_IDX]
NAME = f"{clip['clip']}_{clip['motion_id']}"


def q(x, y, z, w):
    return Quaternion((w, x, y, z))


def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def main():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    bpy.ops.import_scene.gltf(filepath=GLB_PATH)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    arm = next((o for o in bpy.context.scene.objects if o.type == "ARMATURE"), None)
    print(f"imported {len(meshes)} meshes, armature {len(arm.data.bones)} bones", flush=True)
    # lights / world / camera (created once, re-framed per pose)
    world = bpy.data.worlds["World"]
    world.use_nodes = True
    bg = world.node_tree.nodes["Background"]
    bg.inputs["Color"].default_value = (0.07, 0.07, 0.09, 1.0)
    bg.inputs["Strength"].default_value = 1.0
    for nm, energy, rot in [("Key", 3.0, (50, 0, 30)), ("Fill", 1.0, (70, 0, -120))]:
        ld = bpy.data.lights.new(nm, "SUN")
        ld.energy = energy
        lo = bpy.data.objects.new(nm, ld)
        bpy.context.scene.collection.objects.link(lo)
        lo.rotation_euler = tuple(math.radians(a) for a in rot)
    cam_data = bpy.data.cameras.new("Camera")
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new("Camera", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 32
    scene.cycles.use_denoising = True
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.image_settings.file_format = "PNG"

    for pi, pose in enumerate(clip["poses"]):
        # reset pose
        for pb in arm.pose.bones:
            pb.rotation_quaternion = Quaternion((1, 0, 0, 0))
            pb.location = Vector((0, 0, 0))
        # apply clip pose (relative to rest)
        n_applied, n_missing = 0, 0
        for bn, cq in pose["bones"].items():
            pb = arm.pose.bones.get(bn)
            if pb is None:
                n_missing += 1
                continue
            rq = REST.get(bn)
            if rq is None:
                n_missing += 1
                continue
            pb.rotation_mode = "QUATERNION"
            rest_q = q(rq[0], rq[1], rq[2], rq[3])
            clip_q = q(cq[0], cq[1], cq[2], cq[3])
            pb.rotation_quaternion = rest_q.inverted() @ clip_q
            n_applied += 1
        tx, ty, tz = pose["hipsT"]
        arm.location = Vector((tx, -tz, ty))
        bpy.context.view_layer.update()
        # frame on the posed mesh bounds
        corners = []
        for o in meshes:
            for c in o.bound_box:
                corners.append(o.matrix_world @ Vector(c))
        xs = [c.x for c in corners]; ys = [c.y for c in corners]; zs = [c.z for c in corners]
        center = Vector(((min(xs) + max(xs)) / 2, (min(ys) + max(ys)) / 2, (min(zs) + max(zs)) / 2))
        size = Vector((max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs)))
        fov_v = cam_data.angle
        aspect = 768 / 1024
        fov_h = 2 * math.atan(math.tan(fov_v / 2) * aspect)
        dist = max((size.z / 2 * 1.12) / math.tan(fov_v / 2),
                   (max(size.x, size.y) / 2 * 1.12) / math.tan(fov_h / 2))
        direction = Vector((0.45, -1.0, 0.22)).normalized()
        cam.location = center + direction * dist
        look_at(cam, center)
        out = os.path.join(OUT_DIR, f"{NAME}_f{pi}.png")
        scene.render.filepath = out
        bpy.ops.render.render(write_still=True)
        print(f"rendered {out} (bones {n_applied}, missing {n_missing}, hipsT {pose['hipsT']})", flush=True)


main()
