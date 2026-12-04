#!/usr/bin/env python3
"""render_check.py — rest + pose-test renders for a rigged GLB.

Renders the rest pose and a test pose (J_Shoulder_L 45 / J_Elbow_L 90 /
J_Knee_L 90 / J_Spine2 20 deg about local X, the sting lane's angles),
front + side views, with the driver's scene setup (Workbench, studio
light, dark world, ground plane). The pose test validates the WEIGHTS:
the right regions must move, smoothly, with no explosions, detached
pieces, or blades.

Usage: blender -b --python render_check.py -- <glb> <out_prefix>
"""
import bpy
import math
import sys
from mathutils import Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
SRC, PREFIX = argv[0], argv[1]

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=SRC)
arm = [o for o in bpy.data.objects if o.type == "ARMATURE"][0]

sc = bpy.context.scene
sc.render.engine = "BLENDER_WORKBENCH"
sc.display.shading.light = "STUDIO"
sc.display.shading.color_type = "TEXTURE"
sc.render.resolution_x = 960
sc.render.resolution_y = 540
sc.render.image_settings.file_format = "JPEG"
sc.render.image_settings.quality = 90
sc.world = bpy.data.worlds.new("w")
sc.world.color = (0.10, 0.10, 0.12)
bpy.ops.mesh.primitive_plane_add(size=30, location=(0, 0, 0))
plane = bpy.context.active_object
plane.name = "Mat"
mat = bpy.data.materials.new("Mat")
mat.diffuse_color = (0.16, 0.18, 0.22, 1.0)
plane.data.materials.append(mat)

cam_data = bpy.data.cameras.new("cam")
cam_data.lens = 35.0
cam = bpy.data.objects.new("cam", cam_data)
sc.collection.objects.link(cam)
sc.camera = cam


def shoot(name, loc, target):
    cam.location = Vector(loc)
    cam.rotation_euler = (Vector(target) - cam.location).to_track_quat(
        "-Z", "Y").to_euler()
    sc.render.filepath = f"{PREFIX}_{name}.jpg"
    bpy.ops.render.render(write_still=True)
    print(f"rendered {PREFIX}_{name}.jpg")


# character faces Blender -Y; front view from -Y, side view from -X
shoot("rest_front", (0, -4.5, 1.1), (0, 0, 1.0))
shoot("rest_side", (-4.5, 0, 1.1), (0, 0, 1.0))

# test pose: local-X rotations on the left arm/leg + spine
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode='POSE')
for bname, deg in (("J_Shoulder_L", 45), ("J_Elbow_L", 90),
                   ("J_Knee_L", 90), ("J_Spine2", 20)):
    pb = arm.pose.bones.get(bname)
    if pb is None:
        print(f"WARNING: bone {bname} not in armature")
        continue
    pb.rotation_mode = "XYZ"
    pb.rotation_euler = (math.radians(deg), 0, 0)
    print(f"posed {bname} +{deg} deg about local X")
bpy.context.view_layer.update()
shoot("pose_front", (0, -4.5, 1.1), (0, 0, 1.0))
shoot("pose_side", (-4.5, 0, 1.1), (0, 0, 1.0))
print("done")
