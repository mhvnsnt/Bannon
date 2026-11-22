#!/usr/bin/env python3
"""render_strikes.py — render one strike window (Blender).

Applies the precomputed clip poses (poses/<strike>.json) to the fixed Sting
GLB and renders Workbench frames with a tracking camera that orbits on the
smoothed hips yaw (camera/<strike>.json), so the character stays 3/4-front
even when he turns mid-strike. Ground plane + dark world, same look as the
anim-real-models video pipeline (BLENDER_WORKBENCH, STUDIO, TEXTURE).

Pose application is direct (bone-local q/loc from the pose JSON — see
probe_strikes.py for the validation: posed joints match independent Python
FK to <1 cm).

Usage:
  blender -b --python render_strikes.py -- <strike_id> [--every 2] [--resume]
Output: frames/<strike_id>/f_NNNN.jpg (+ contact.jpg = the contact frame)
"""
import json
import math
import os
import sys

import bpy
from mathutils import Quaternion, Vector

WORK = '/home/hatch/workspace/bannon-toxin-perfected/strikes'
GLB = ('/home/hatch/workspace/bannon-toxin-perfected/rigged/'
       'sting_havoc89_rigged_fixed.glb')

# Camera lateral offset sign per strike: put the camera on the STRIKING side
# (+1 = character's left, -1 = character's right) so the striking limb is
# nearest the camera. 05-forearm: striking arm TBD from the render; default L.
CAM_SIDE = {'01-punch-left': +1, '02-punch-right': -1,
            '03-chop': -1, '04-back-elbow': -1,
            '05-kick-mid': -1, '06-clothesline': -1}


def parse_args():
    argv = sys.argv
    argv = argv[argv.index('--') + 1:] if '--' in argv else []
    sid = argv[0]
    every = 2
    resume = False
    for a in argv[1:]:
        if a.startswith('--every='):
            every = int(a.split('=', 1)[1])
        elif a == '--resume':
            resume = True
    return sid, every, resume


def main():
    sid, every, resume = parse_args()
    pose = json.load(open(f'{WORK}/poses/{sid}.json'))
    cam = json.load(open(f'{WORK}/camera/{sid}.json'))
    frames = pose['frames']
    contact = pose['contact']
    outdir = f'{WORK}/frames/{sid}'
    os.makedirs(outdir, exist_ok=True)

    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=GLB)
    arm = next(o for o in bpy.data.objects if o.type == 'ARMATURE')
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = 'QUATERNION'
    bones = {name: pb[name] for name in pose['bones'] if name in pb}
    missing = [n for n in pose['bones'] if n not in pb]
    if missing:
        print(f'RENDER {sid}: WARNING missing pose bones: {missing}')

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
    plane = bpy.context.active_object
    plane.name = 'Mat'
    mat = bpy.data.materials.new('Mat')
    mat.diffuse_color = (0.16, 0.18, 0.22, 1.0)
    plane.data.materials.append(mat)
    cam_data = bpy.data.cameras.new('cam')
    cam_data.lens = 35
    cam_o = bpy.data.objects.new('cam', cam_data)
    sc.collection.objects.link(cam_o)
    sc.camera = cam_o

    # video frames: every Nth source frame
    vid = [(i, f) for i, f in enumerate(frames) if i % every == 0]
    # make sure the contact frame is included (nearest video frame)
    ci = min(range(len(frames)), key=lambda i: abs(frames[i] - contact))
    if ci % every != 0:
        vid.append((ci, frames[ci]))
        vid.sort()
    contact_vid_idx = None
    n_rendered = 0
    for vi, (i, f) in enumerate(vid):
        out = f'{outdir}/f_{vi:04d}.jpg'
        if frames[i] == contact or i == ci:
            contact_vid_idx = vi
        if resume and os.path.exists(out) and os.path.getsize(out) > 1000:
            continue
        # pose
        for name, p in bones.items():
            tr = pose['bones'][name]
            q = tr['q'][i]
            loc = tr['loc'][i]
            p.rotation_quaternion = Quaternion((q[0], q[1], q[2], q[3]))
            p.location = Vector((loc[0], loc[1], loc[2]))
        bpy.context.view_layer.update()
        # camera: track root, orbit on smoothed ROOT yaw (the hips twist into
        # every strike, so a hips-yaw camera ends up side-on at contact;
        # the root yaw is the body's overall facing — see add_cam_yaw2.py)
        root = cam['root'][i]
        yaw = cam['yaw_root_smooth'][i]
        fx, fy = math.sin(yaw), -math.cos(yaw)  # facing
        lx, ly = -fy, fx  # character's left
        hips = arm.matrix_world @ pb['J_Hips'].head
        tx, ty = hips.x, hips.y
        tz = max(0.25, hips.z)
        # camera IN FRONT of the character: root yaw gives the TRUE facing
        # (root local -Z = forward), so the camera sits at +facing * dist.
        # (With the old hips yaw the facing was backward, which is why the
        # offset was negative there — that sign is wrong for root yaw.)
        # Distance: 3.4 fwd / 1.7 lat — the character fills ~75% of frame
        # height (Mars watches on his phone; 3.8/2.0 left him ~45%).
        dist_f, dist_l = 3.4, 1.7 * CAM_SIDE.get(sid, +1)
        cx = tx + fx * dist_f + lx * dist_l
        cy = ty + fy * dist_f + ly * dist_l
        cz = max(0.9, tz + 0.7)
        cam_o.location = Vector((cx, cy, cz))
        target = Vector((tx, ty, tz + 0.1))
        cam_o.rotation_euler = (target - cam_o.location).to_track_quat(
            '-Z', 'Y').to_euler()
        sc.render.filepath = out
        bpy.ops.render.render(write_still=True)
        n_rendered += 1
        if n_rendered % 10 == 0 or n_rendered == 1:
            print(f'RENDER {sid}: {n_rendered}/{len(vid)} frames '
                  f'(clip f{f}, hips z {hips.z:.2f})', flush=True)
    # contact still (copy of the contact video frame)
    if contact_vid_idx is not None:
        src = f'{outdir}/f_{contact_vid_idx:04d}.jpg'
        dst = f'{outdir}/contact.jpg'
        if os.path.exists(src):
            import shutil
            shutil.copyfile(src, dst)
    json.dump({'strike': sid, 'label': pose['label'],
               'clip_hash': pose['clip_hash'], 'move': pose['move'],
               'clip_frames': frames, 'contact_clip_frame': contact,
               'contact_video_index': contact_vid_idx,
               'video_frames': len(vid), 'every': every},
              open(f'{outdir}/manifest.json', 'w'), indent=1)
    print(f'RENDER {sid}: DONE {len(vid)} video frames, '
          f'contact video idx {contact_vid_idx}', flush=True)


main()
