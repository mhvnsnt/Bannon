#!/usr/bin/env python3
"""Blender look-check for the assembled 2K26 ring GLBs.
Run: ~/workspace/.blender-libs/bin/blender -b --python render_ring2k26.py
Renders front-wide / top / corner-closeup for the cloth-apron and
LED-apron variants (each with the 2K26 barricade + floor mattress).
Materials assigned by mesh-name prefix, matching the creator's
planned dressing (white ropes, RAW-red pads, chrome posts, light
mat, black apron)."""
import math
import os

import bpy
from mathutils import Vector

HERE = "/home/hatch/workspace/moveset-creator-v2"
GLB = os.path.join(HERE, "app/arena/glb")
OUT = os.path.join(HERE, "shots")


def look_at(obj, target):
    d = Vector(target) - obj.location
    obj.rotation_euler = d.to_track_quat("-Z", "Y").to_euler()


def mat(name, color, rough=0.8, metal=0.0, emit=None, emit_strength=0.0):
    m = bpy.data.materials.get(name)
    if m is None:
        m = bpy.data.materials.new(name)
    m.use_nodes = True
    bsdf = m.node_tree.nodes["Principled BSDF"]
    bsdf.inputs["Base Color"].default_value = (*color, 1.0)
    bsdf.inputs["Roughness"].default_value = rough
    bsdf.inputs["Metallic"].default_value = metal
    if emit is not None:
        bsdf.inputs["Emission Color"].default_value = (*emit, 1.0)
        bsdf.inputs["Emission Strength"].default_value = emit_strength
    return m


MATS = []  # built lazily inside setup_scene (AFTER the data purge,
# so the material references are never dangling)


def build_mats():
    global MATS
    MATS = [
        ("ring_mat", mat("M_mat", (0.54, 0.66, 0.78), 0.9)),
        ("rope", mat("M_rope", (0.96, 0.96, 0.96), 0.55)),
        ("corner_post", mat("M_chrome", (0.89, 0.89, 0.90), 0.35, 0.6)),
        ("turnbuckle_cover", mat("M_pad", (0.82, 0.12, 0.17), 0.7)),
        ("turnbuckle", mat("M_steel", (0.55, 0.55, 0.58), 0.4, 0.7)),
        ("led_screen", mat("M_screen", (0.02, 0.03, 0.08), 0.6, 0.0,
                           emit=(0.15, 0.25, 0.9), emit_strength=0.8)),
        ("led_apron", mat("M_ledframe", (0.05, 0.05, 0.06), 0.7)),
        ("apron", mat("M_apron", (0.04, 0.04, 0.05), 0.9)),
        ("barricade_Straight", mat("M_bsteel", (0.09, 0.09, 0.11), 0.5, 0.7)),
        ("barricade_", mat("M_bled", (0.03, 0.03, 0.06), 0.6, 0.0,
                           emit=(0.1, 0.15, 0.6), emit_strength=0.5)),
        ("mattress_", mat("M_mattress", (0.09, 0.09, 0.10), 0.95)),
    ]


def dress(obj):
    for prefix, m in MATS:
        if obj.name.startswith(prefix):
            if obj.data.materials:
                obj.data.materials[0] = m
            else:
                obj.data.materials.append(m)
            return


def setup_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete()
    for coll in (bpy.data.meshes, bpy.data.materials, bpy.data.cameras,
                 bpy.data.lights):
        for x in list(coll):
            try:
                coll.remove(x)
            except Exception:
                pass
    scene = bpy.context.scene
    scene.render.engine = "BLENDER_EEVEE"
    scene.render.resolution_x = 1280
    scene.render.resolution_y = 720
    scene.render.film_transparent = False
    world = bpy.data.worlds["World"]
    world.use_nodes = True
    world.node_tree.nodes["Background"].inputs[0].default_value = (0.03, 0.03, 0.03, 1)
    world.node_tree.nodes["Background"].inputs[1].default_value = 0.6
    sun = bpy.data.lights.new("sun", "SUN")
    sun.energy = 3.0
    sun.angle = 0.5
    so = bpy.data.objects.new("sun", sun)
    bpy.context.collection.objects.link(so)
    so.rotation_euler = (math.radians(50), 0, math.radians(30))
    cam_data = bpy.data.cameras.new("cam")
    cam_data.lens = 50
    cam = bpy.data.objects.new("cam", cam_data)
    bpy.context.collection.objects.link(cam)
    scene.camera = cam
    build_mats()
    return scene, cam


def import_ring(variant):
    bpy.ops.import_scene.gltf(filepath=os.path.join(GLB, f"ring2k26_{variant}.glb"))
    bpy.ops.import_scene.gltf(filepath=os.path.join(GLB, "barricade2k26.glb"))
    for o in bpy.context.scene.objects:
        if o.type == "MESH":
            dress(o)


def shot(scene, cam, name, pos, target):
    cam.location = pos
    look_at(cam, target)
    scene.render.filepath = os.path.join(OUT, name)
    bpy.ops.render.render(write_still=True)
    print("wrote", name)


def main():
    os.makedirs(OUT, exist_ok=True)
    for variant in ("cloth", "led"):
        scene, cam = setup_scene()
        import_ring(variant)
        # Blender coords: glTF (x, y, z) -> (x, -z, y). Front of the ring
        # (glTF +z) is Blender -y; camera sits at Blender -y looking +y.
        shot(scene, cam, f"ring2k26-{variant}-wide.png",
             (1.4, -11.9, 2.0), (0, 0, 1.2))
        shot(scene, cam, f"ring2k26-{variant}-top.png",
             (0.01, -0.01, 16.0), (0, 0, 0))
        # corner close-up: glTF corner (+2.94, +2.94) -> Blender (2.94, -2.94)
        shot(scene, cam, f"ring2k26-{variant}-corner.png",
             (5.6, -6.4, 2.4), (2.94, -2.94, 1.5))


main()
