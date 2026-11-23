#!/usr/bin/env python3
"""Render Cody Callahan GLBs front + 3/4 in Blender (bind pose, EEVEE, 800x800).
Run: blender -b --python render_cody.py -- <glb> [<glb> ...]
Outputs renders/<stem>_front.png and renders/<stem>_threeq.png.
The Cody rig is a 58-joint Mixamo rig (NOT the 2K26 175-joint rig), so the
2K26 idle clip cannot be applied directly; these render the bind pose, which
for these Tripo/Mixamo models is a relaxed standing pose (verified by eye).
"""
import bpy
import math
import os
import sys
from mathutils import Vector

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "renders")
os.makedirs(OUT, exist_ok=True)


def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.armatures, bpy.data.materials,
                 bpy.data.images, bpy.data.cameras, bpy.data.lights):
        for block in list(coll):
            try:
                coll.remove(block)
            except Exception:
                pass


def setup_world_and_lights():
    world = bpy.data.worlds["World"]
    world.use_nodes = True
    bg = world.node_tree.nodes["Background"]
    bg.inputs["Color"].default_value = (0.055, 0.055, 0.085, 1.0)
    bg.inputs["Strength"].default_value = 1.0
    # Key sun from front-top-right
    sun = bpy.data.lights.new("KeySun", "SUN")
    sun.energy = 3.0
    sun_obj = bpy.data.objects.new("KeySun", sun)
    bpy.context.collection.objects.link(sun_obj)
    sun_obj.rotation_euler = (math.radians(50), math.radians(10), math.radians(30))
    # Fill area light from front-left
    area = bpy.data.lights.new("Fill", "AREA")
    area.energy = 800.0
    area.shape = "DISK"
    area.size = 4.0
    area_obj = bpy.data.objects.new("Fill", area)
    bpy.context.collection.objects.link(area_obj)
    area_obj.location = (-3.0, 4.0, 2.5)
    area_obj.rotation_euler = (math.radians(60), math.radians(0), math.radians(-30))
    # Rim sun from behind-top
    rim = bpy.data.lights.new("Rim", "SUN")
    rim.energy = 1.5
    rim_obj = bpy.data.objects.new("Rim", rim)
    bpy.context.collection.objects.link(rim_obj)
    rim_obj.rotation_euler = (math.radians(120), math.radians(0), math.radians(180))


def mesh_bbox():
    mn = Vector((1e9, 1e9, 1e9))
    mx = Vector((-1e9, -1e9, -1e9))
    found = False
    for obj in bpy.context.scene.objects:
        if obj.type != "MESH":
            continue
        # Skip stray helper meshes with no material (the _repaired GLBs carry
        # a 2m Icosphere with no material that would dominate the framing).
        if not any(s.material for s in obj.material_slots):
            print(f"  bbox: skipping material-less mesh {obj.name}", flush=True)
            continue
        for corner in obj.bound_box:
            w = obj.matrix_world @ Vector(corner)
            mn = Vector((min(mn.x, w.x), min(mn.y, w.y), min(mn.z, w.z)))
            mx = Vector((max(mx.x, w.x), max(mx.y, w.y), max(mx.z, w.z)))
            found = True
    return (mn, mx) if found else None


def make_camera(name, loc, target):
    cam_data = bpy.data.cameras.new(name)
    cam_data.lens = 50.0
    cam = bpy.data.objects.new(name, cam_data)
    bpy.context.collection.objects.link(cam)
    cam.location = loc
    direction = target - loc
    cam.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()
    bpy.context.scene.camera = cam
    return cam


def render_one(glb_path):
    stem = os.path.splitext(os.path.basename(glb_path))[0]
    print(f"===== {glb_path}", flush=True)
    clear_scene()
    setup_world_and_lights()
    try:
        bpy.ops.import_scene.gltf(filepath=glb_path)
    except Exception as e:
        print(f"IMPORT FAILED {stem}: {e}", flush=True)
        return {"stem": stem, "import": "FAILED", "error": str(e)}
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    arms = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"]
    print(f"imported: {len(meshes)} meshes, {len(arms)} armatures", flush=True)
    for m in meshes:
        print(f"  mesh {m.name}: {len(m.data.polygons)} tris, "
              f"materials={[s.material.name if s.material else None for s in m.material_slots]}",
              flush=True)
    bb = mesh_bbox()
    if bb is None:
        print(f"NO MESH BBOX {stem}", flush=True)
        return {"stem": stem, "import": "NO_MESH"}
    mn, mx = bb
    center = (mn + mx) / 2.0
    height = mx.z - mn.z
    width = max(mx.x - mn.x, mx.y - mn.y)
    print(f"bbox height={height:.3f} width={width:.3f} center={tuple(round(v, 3) for v in center)}",
          flush=True)
    # Distance to fit height with margin (36mm sensor, 50mm lens, square frame)
    fov = 2.0 * math.atan(18.0 / 50.0)
    dist = (height * 0.5 / math.tan(fov / 2.0)) * 1.15
    dist = max(dist, (width * 0.5 / math.tan(fov / 2.0)) * 1.15)
    scene = bpy.context.scene
    scene.render.engine = "BLENDER_EEVEE"
    scene.eevee.taa_render_samples = 32
    scene.render.resolution_x = 800
    scene.render.resolution_y = 800
    scene.render.film_transparent = False
    scene.render.image_settings.file_format = "PNG"
    # These Mixamo models face +X in Blender space (verified: -X shows the back).
    front_path = os.path.join(OUT, stem + "_front.png")
    if os.path.exists(front_path) and os.path.getsize(front_path) > 10000:
        print(f"skip (exists): {front_path}", flush=True)
    else:
        front_loc = Vector((center.x + dist, center.y, center.z))
        make_camera("CamFront", front_loc, center)
        scene.render.filepath = front_path
        bpy.ops.render.render(write_still=True)
        print(f"wrote {scene.render.filepath}", flush=True)
    tq_path = os.path.join(OUT, stem + "_threeq.png")
    if os.path.exists(tq_path) and os.path.getsize(tq_path) > 10000:
        print(f"skip (exists): {tq_path}", flush=True)
    else:
        a = math.radians(45)
        tq_loc = Vector((center.x + dist * math.cos(a),
                         center.y - dist * math.sin(a), center.z))
        make_camera("CamThreeQ", tq_loc, center)
        scene.render.filepath = tq_path
        bpy.ops.render.render(write_still=True)
        print(f"wrote {scene.render.filepath}", flush=True)
    return {"stem": stem, "import": "OK", "height": round(height, 3),
            "meshes": len(meshes), "armatures": len(arms)}


def main():
    argv = sys.argv
    if "--" in argv:
        argv = argv[argv.index("--") + 1:]
    else:
        argv = []
    results = []
    for path in argv:
        results.append(render_one(os.path.abspath(path)))
    print("RESULTS:", results, flush=True)


if __name__ == "__main__":
    main()
