#!/usr/bin/env python3
"""probe_forearm.py — Blender probe: is there a real forearm strike in
FB73BAFF458A7454 (flying forearm?) or FB73BBFF458A7607 (f0-15 elbow)?
Renders f0/5/10/15/20 of each clip with a fixed front camera.
"""
import json
import os
import sys

import bpy
from mathutils import Quaternion, Vector

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, CLIPS, clip_to_gltf_pose  # noqa: E402
from prep_poses import glb_rest_local  # noqa: E402

WORK = '/home/hatch/workspace/bannon-toxin-perfected/strikes'
GLB = ('/home/hatch/workspace/bannon-toxin-perfected/rigged/'
       'sting_havoc89_rigged_fixed.glb')
OUT = f'{WORK}/probe_elbow'
os.makedirs(OUT, exist_ok=True)

CLIPS2 = [('48A34DD0A120E584', 'snap', [100, 105, 110]),
          ('48A34ED0A120E737', 'smash', [190, 195, 200, 205])]

rig = Rig26()
rest = glb_rest_local(GLB)

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=GLB)
arm = next(o for o in bpy.data.objects if o.type == 'ARMATURE')
pb = arm.pose.bones
for b in pb:
    b.rotation_mode = 'QUATERNION'

sc = bpy.context.scene
sc.render.engine = 'BLENDER_WORKBENCH'
sc.display.shading.light = 'STUDIO'
sc.display.shading.color_type = 'TEXTURE'
sc.render.resolution_x = 960
sc.render.resolution_y = 540
sc.render.image_settings.file_format = 'JPEG'
sc.render.image_settings.quality = 90
sc.world = bpy.data.worlds.new('w')
sc.world.color = (0.10, 0.10, 0.12)
bpy.ops.mesh.primitive_plane_add(size=30, location=(0, 0, 0))
cam_data = bpy.data.cameras.new('cam')
cam_data.lens = 35
cam_o = bpy.data.objects.new('cam', cam_data)
sc.collection.objects.link(cam_o)
sc.camera = cam_o


def pose_frame(pose):
    for b in pb:
        b.rotation_quaternion = Quaternion((1, 0, 0, 0))
        b.location = Vector((0, 0, 0))
    for name, (Rg, tg) in pose.items():
        if name not in pb:
            continue
        Rr = rest[name][0]
        q = (Rr.T @ Rg)
        # rotation matrix -> quaternion
        from mathutils import Matrix
        qq = Matrix(q.tolist()).to_quaternion()
        pb[name].rotation_quaternion = qq
        pb[name].location = Vector((Rr.T @ tg).tolist())
    bpy.context.view_layer.update()


for h, tag, FRAMES in CLIPS2:
    frames, named, dummy, meta = load_clip(CLIPS + h + '.json', rig)
    for f in FRAMES:
        pose = clip_to_gltf_pose(rig, named, f)
        pose_frame(pose)
        hips = arm.matrix_world @ pb['J_Hips'].head
        cam_o.location = Vector((hips.x + 2.0, hips.y - 3.4,
                                 max(0.9, hips.z + 0.7)))
        target = Vector((hips.x, hips.y, hips.z + 0.1))
        cam_o.rotation_euler = (target - cam_o.location).to_track_quat(
            '-Z', 'Y').to_euler()
        sc.render.filepath = f'{OUT}/{tag}_f{f:03d}.jpg'
        bpy.ops.render.render(write_still=True)
        print(f'PROBE {tag} f{f} done (hips z {hips.z:.2f})', flush=True)
print('PROBE FOREARM DONE')
