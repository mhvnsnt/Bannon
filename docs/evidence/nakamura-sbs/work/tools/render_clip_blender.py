#!/usr/bin/env python3
"""render_clip_blender.py — drive a real rigged GLB wrestler from a Bannon
clip JSON (FK joint positions) and render frames with Blender (headless).

Method (direction-based swing retarget, no stick figures):
  * Clip space is Y-up, +X forward, left = +Z (Bannon convention, see
    tools/aki/aki_to_bannon.py; left = fwd x up). The clip->Blender
    rotation is AUTO-DETECTED per rig: facing from the foot bones,
    up = +Z, left = fwd x up. Works for wrestler_base (+Y facing) and
    Mixamo-style rigs (BANNON_repaired, +X facing, mixamorig: prefix).
  * Per frame, top-down: Hips gets full orientation from the clip pelvis
    basis (up = spineLow-pelvis, right = hipR-hipL); every other driven
    bone gets a minimal swing rotation aligning its rest direction to the
    clip segment direction. Chain stays connected: each bone's head is its
    parent's posed tail. Undriven bones (hands/feet/fingers) follow parents.
  * Grounding pass: after posing, the whole body is shifted in Z so the
    lowest ankle sits at the clip's lowest foot height (feet stay planted).
  * V1-FROZEN-HIP CORRECTION (2026-11-20): AKI v1 clips (vpw2_to_bannon.py /
    aki_to_bannon.py) NEVER move hipL/hipR — no hinge lists them downstream,
    so they sit frozen at REST height (0.885 m) while the pelvis travels on
    OM-y. The legs are therefore computed as if the pelvis were at stance
    height: at a lift peak (pelvis 1.63 m) the clip still reports a foot at
    0.05 m, and grounding to that height ERASES the lift (Tiger Driver and
    Powerbomb Pin rendered as two men standing in a clinch — verified by eye
    2026-11-20). For frozen-hip clips the true foot height is
    foot_clip + (pelvis_y - 0.90); the grounding target is corrected by the
    pelvis delta. Detected per clip (hip Y-range < 1e-3 over all keys), so
    KoC2 clips (hierarchical FK, moving hips) are NOT corrected. Leg bone
    DIRECTIONS are unaffected (rotation-derived, pivot-independent) — only
    the grounding target changes. The missing pelvis pitch/roll (torso never
    fully inverts/flattens in v1) is a separate, still-open v1 limitation.
  * Pose is written via matrix_basis (computed in pure math from tracked
    parent matrices — no depsgraph update per bone) and keyframed.

Usage:
  blender -b --python render_clip_blender.py -- --glb BANNON_repaired.glb \\
      --clip AKI_ROLLING_GERMANS_REPEAT.json [--recv ...__RECV.json] \\
      --out /path/frames/f_ [--recv-offset 0.65] [--fps 60]
"""
import argparse
import json
import os
import shutil
import sys

import bpy
from mathutils import Matrix, Vector

# driven bone -> (head joint, tail joint) in clip space (prefix added at run).
# Spine chain is built dynamically (2- or 3-bone spine).
BONE_SEGMENTS = {
    "Neck": ("neck", "head"),
    "Head": ("neck", "head"),
    "LeftShoulder": ("chest", "shL"),
    "LeftArm": ("shL", "elL"),
    "LeftForeArm": ("elL", "haL"),
    "RightShoulder": ("chest", "shR"),
    "RightArm": ("shR", "elR"),
    "RightForeArm": ("elR", "haR"),
    "LeftUpLeg": ("hipL", "knL"),
    "LeftLeg": ("knL", "ftL"),
    "RightUpLeg": ("hipR", "knR"),
    "RightLeg": ("knR", "ftR"),
}
SPINE_3 = [("Spine", ("spineLow", "spineMid")),
           ("Spine1", ("spineMid", "chest")),
           ("Spine2", ("chest", "neck"))]
SPINE_2 = [("Spine", ("spineLow", "spineMid")),
           ("Spine2", ("spineMid", "chest"))]


def parse_args():
    argv = sys.argv
    argv = argv[argv.index("--") + 1:] if "--" in argv else []
    p = argparse.ArgumentParser()
    p.add_argument("--glb", required=True)
    p.add_argument("--clip", required=True)
    p.add_argument("--recv", default=None)
    p.add_argument("--out", required=True, help="frame file prefix, e.g. /tmp/f/f_")
    p.add_argument("--fps", type=int, default=60)
    p.add_argument("--width", type=int, default=960)
    p.add_argument("--height", type=int, default=540)
    p.add_argument("--recv-offset", type=float, default=0.65,
                   help="receiver offset in meters along facing")
    p.add_argument("--recv-side", type=float, default=0.0,
                   help="receiver lateral offset in meters (+ = attacker left)")
    p.add_argument("--every", type=int, default=1, help="render every Nth frame")
    p.add_argument("--max-frames", type=int, default=0, help="0 = all")
    p.add_argument("--cam-dist", type=float, default=0.0,
                   help="0 = auto-frame from the move's max pelvis height")
    p.add_argument("--target-z", type=float, default=0.0,
                   help="0 = auto (midpoint of the move's vertical extent)")
    p.add_argument("--cam-height", type=float, default=1.5)
    p.add_argument("--lens", type=float, default=35.0,
                   help="camera focal length in mm (35 = wider framing)")
    p.add_argument("--center", type=float, default=0.5,
                   help="camera target distance along facing from origin")
    p.add_argument("--cam-side", type=float, default=-1.0,
                   help="-1 = camera on the character's right side")
    p.add_argument("--no-ground", action="store_true")
    return p.parse_args(argv)


# ---------------------------------------------------------------- rig

def load_clip(path):
    with open(path) as f:
        return json.load(f)


def import_glb(path, name):
    before = set(bpy.data.objects)
    bpy.ops.import_scene.gltf(filepath=path)
    new = [o for o in bpy.data.objects if o not in before]
    arms = [o for o in new if o.type == "ARMATURE"]
    if not arms:
        raise SystemExit(f"no armature in {path}")
    arm = arms[0]
    arm.name = name
    # drop unskinned junk meshes (e.g. the 2 m Icosphere proxy)
    for o in new:
        if o.type == "MESH" and not any(m.type == "ARMATURE" for m in o.modifiers):
            bpy.data.objects.remove(o, do_unlink=True)
    return arm


class Rig:
    """Per-GLB facts: bone prefix, spine layout, clip->Blender rotation."""

    def __init__(self, arm):
        names = {b.name for b in arm.data.bones}
        self.prefix = "mixamorig:" if "mixamorig:Hips" in names else ""
        self.bone = lambda n: self.prefix + n
        # spine layout
        if self.bone("Spine1") in names:
            spine = SPINE_3
        else:
            spine = SPINE_2
        self.segments = {self.bone(k): v for k, v in BONE_SEGMENTS.items()}
        for k, v in spine:
            self.segments[self.bone(k)] = v
        self.order = ([self.bone(k) for k, _ in spine]
                      + [self.bone(n) for n in
                         ("Neck", "Head",
                          "LeftShoulder", "LeftArm", "LeftForeArm",
                          "RightShoulder", "RightArm", "RightForeArm",
                          "LeftUpLeg", "LeftLeg",
                          "RightUpLeg", "RightLeg")])
        # facing: average foot-bone direction (armature space), flattened to XY
        fwd = Vector((0, 0, 0))
        for side in ("LeftFoot", "RightFoot"):
            b = arm.data.bones.get(self.bone(side))
            if b:
                d = Vector(b.tail_local) - Vector(b.head_local)
                d.z = 0
                fwd += d
        if fwd.length < 1e-6:
            fwd = Vector((0, 1, 0))
        fwd.normalize()
        up = Vector((0, 0, 1))
        left = fwd.cross(up)  # clip convention: left = fwd x up
        # clip->Blender rotation R: R @ +X = fwd, R @ +Y = up, R @ +Z = left
        self.rot = Matrix((fwd, up, left)).transposed()
        self.fwd = fwd
        self.left = left
        print(f"RIG prefix={self.prefix!r} spine={[k for k, _ in spine]} "
              f"fwd={tuple(round(v, 2) for v in fwd)} "
              f"left={tuple(round(v, 2) for v in left)}")

    def convert(self, p):
        return self.rot @ Vector(p)


class Driver:
    """Drives one armature from one clip."""

    def __init__(self, arm, rig, clip, offset):
        self.arm = arm
        self.rig = rig
        self.clip = clip
        self.offset = Vector(offset)
        self.pb = arm.pose.bones
        for b in self.pb:
            b.rotation_mode = "QUATERNION"
        self.rest = {}
        self.rest_rot = {}
        self.rest_dir = {}
        self.length = {}
        self.parent = {}
        for b in arm.data.bones:
            self.rest[b.name] = Matrix(b.matrix_local)
            self.rest_rot[b.name] = self.rest[b.name].to_3x3()
            self.rest_dir[b.name] = (self.rest_rot[b.name] @ Vector((0, 1, 0))).normalized()
            self.length[b.name] = b.length
            self.parent[b.name] = b.parent.name if b.parent else None
        hips = rig.bone("Hips")
        hips_rest = self.rest_rot[hips]
        z_world = hips_rest @ Vector((0, 0, 1))
        x_world = hips_rest @ Vector((1, 0, 0))
        # which rest local axis points along the rig's facing?
        self.hips_z_is_facing = abs(z_world.dot(rig.fwd)) >= abs(x_world.dot(rig.fwd))
        self.hips = hips
        # V1 frozen-hip detection: AKI v1 clips never move the hip joints
        # (see module docstring). Correct the grounding target only for them.
        hip_ys = [k["pose"]["hipL"][1] for k in clip["keys"]]
        hip_ys += [k["pose"]["hipR"][1] for k in clip["keys"]]
        self.v1_frozen_hips = (max(hip_ys) - min(hip_ys)) < 1e-3
        print(f"DRIVER {arm.name}: v1_frozen_hips={self.v1_frozen_hips} "
              f"(hip Y range {max(hip_ys) - min(hip_ys):.4f} m)")
        arm.animation_data_create()
        arm.animation_data.action = bpy.data.actions.new(name=arm.name + "_clip")

    def pose_frame(self, joints):
        M = {}
        pelvis = joints["pelvis"] + self.offset
        up = joints["spineLow"] - joints["pelvis"]
        up = up.normalized() if up.length > 1e-6 else Vector((0, 0, 1))
        right = joints["hipR"] - joints["hipL"]
        right = right.normalized() if right.length > 1e-6 else -self.rig.left
        fwd = right.cross(up)
        fwd = fwd.normalized() if fwd.length > 1e-6 else self.rig.fwd
        right = up.cross(fwd).normalized()
        if self.hips_z_is_facing:
            zt, yt = fwd, up
            xt = yt.cross(zt).normalized()
        else:
            xt, yt = fwd, up
            zt = xt.cross(yt).normalized()
        Rw = Matrix((xt, yt, zt)).transposed()
        M[self.hips] = Matrix.Translation(pelvis) @ Rw.to_4x4()
        for name in self.rig.order:
            if name not in self.pb:
                continue
            j0, j1 = self.rig.segments[name]
            d = joints[j1] - joints[j0]
            d = d.normalized() if d.length > 1e-6 else self.rest_dir[name]
            q = self.rest_dir[name].rotation_difference(d)
            Rw = q.to_matrix() @ self.rest_rot[name]
            par = self.parent[name]
            head = M[par] @ Vector((0, self.length[par], 0)) if par in M else Vector((0, 0, 0))
            M[name] = Matrix.Translation(head) @ Rw.to_4x4()
        return M

    def ankle_z(self, M):
        zs = []
        for leg in ("LeftLeg", "RightLeg"):
            name = self.rig.bone(leg)
            if name in M:
                zs.append((M[name] @ Vector((0, self.length[name], 0))).z)
        return min(zs) if zs else 0.0

    def apply(self, M, frame):
        for name, m in M.items():
            pb = self.pb[name]
            par = self.parent[name]
            if par is None:
                basis = self.rest[name].inverted() @ m
            else:
                basis = (self.rest[name].inverted() @ self.rest[par]
                         @ M[par].inverted() @ m)
            pb.matrix_basis = basis
            pb.keyframe_insert(data_path="location", frame=frame)
            pb.keyframe_insert(data_path="rotation_quaternion", frame=frame)
            pb.keyframe_insert(data_path="scale", frame=frame)

    def bake(self, fps, no_ground=False):
        keys = self.clip["keys"]
        for k in keys:
            pose = k["pose"]
            joints = {j: self.rig.convert(v) for j, v in pose.items()}
            M = self.pose_frame(joints)
            # grounding: lowest ankle -> clip's lowest foot height (never < 0)
            foot_y = min(pose["ftL"][1], pose["ftR"][1])
            if self.v1_frozen_hips:
                # legs were computed as if the pelvis were at REST height
                # (0.90 m); restore the true foot height (see docstring)
                foot_y += pose["pelvis"][1] - 0.90
            foot_y = max(foot_y, 0.0)
            dz = 0.0 if no_ground else foot_y - self.ankle_z(M)
            # floor clamp: v1 FK has no floor awareness — heads/hands can swing
            # through the mat (see validation_flags.json). Lift the whole body
            # so the lowest POSED bone point clears the floor, capped at +0.30 m
            # above the foot-grounded height (deeper penetrations need real IK,
            # not a root lift).
            min_z = min([m.translation.z for m in M.values()] +
                        [(m @ Vector((0, self.length[n], 0))).z
                         for n, m in M.items()])
            need = -(min_z + dz)
            if need > 0:
                dz += min(need, 0.30)
            if abs(dz) > 1e-6:
                for name in M:
                    M[name].translation.z += dz
            frame = int(round(k["t"] * fps)) + 1
            self.apply(M, frame)
        return len(keys)


# ---------------------------------------------------------------- scene

def build_scene(args, rig, n_frames, max_pelvis=0.9, max_head=1.67):
    sc = bpy.context.scene
    sc.render.fps = args.fps
    sc.frame_start = 1
    sc.frame_end = n_frames
    sc.render.engine = "BLENDER_WORKBENCH"
    sc.display.shading.light = "STUDIO"
    sc.display.shading.color_type = "TEXTURE"
    sc.render.resolution_x = args.width
    sc.render.resolution_y = args.height
    # JPEG frames: ~5x smaller than PNG (workspace is at its disk quota)
    sc.render.image_settings.file_format = "JPEG"
    sc.render.image_settings.quality = 90
    sc.world = bpy.data.worlds.new("w")
    sc.world.color = (0.10, 0.10, 0.12)
    if not args.no_ground:
        bpy.ops.mesh.primitive_plane_add(size=30, location=(0, 0, 0))
        plane = bpy.context.active_object
        plane.name = "Mat"
        mat = bpy.data.materials.new("Mat")
        mat.diffuse_color = (0.16, 0.18, 0.22, 1.0)
        plane.data.materials.append(mat)
    cam_data = bpy.data.cameras.new("cam")
    cam_data.lens = args.lens
    cam = bpy.data.objects.new("cam", cam_data)
    sc.collection.objects.link(cam)
    sc.camera = cam
    # AUTO-FRAMING (2026-11-20): the fixed framing (dist 4.0, target z 0.9)
    # CUT OFF the lifted body once the grounding fix restored real lift
    # (Tiger Driver receiver, pelvis 1.63 m, went out of frame at f31).
    # Fit the move: top of the rendered body ~= max pelvis + 0.95 m (a leg
    # or torso above the pelvis when inverted); target the midpoint; distance
    # from the vertical FOV (35 mm lens, 36 mm sensor, 16:9 -> vfov/2
    # tan = 0.289). Per-move, so both games' versions of one move frame
    # nearly identically (their peaks were matched in prep). Explicit
    # --cam-dist / --target-z override the auto values.
    import math
    # HEAD-AWARE TOP (2026-11-20): pelvis + 0.95 overestimates for a
    # horizontal body (Frog Splash diver at pelvis 2.62 m framed at
    # dist 7.4 m, figure tiny). The true top is the higher of the
    # pelvis allowance (inverted body: a leg/torso above the pelvis)
    # and the head allowance (horizontal body: head near the top).
    top = max(max_pelvis + 0.95, max_head + 0.35)
    target_z = args.target_z if args.target_z else min(max(top / 2, 0.9), 1.6)
    if args.cam_dist:
        dist = args.cam_dist
    else:
        half = max(top - target_z, target_z) * 1.08
        dist = min(half / 0.289, 6.0)  # cap: never frame from > 6 m
    print(f"FRAMING max_pelvis={max_pelvis:.2f} top={top:.2f} "
          f"target_z={target_z:.2f} dist={dist:.2f}")
    # profile view: action runs along facing, camera sits on the side axis
    center = rig.fwd * args.center + Vector((0, 0, target_z))
    cam.location = center + rig.left * (args.cam_side * dist) \
        + Vector((0, 0, args.cam_height - 0.9))
    cam.rotation_euler = (center - cam.location).to_track_quat("-Z", "Y").to_euler()
    return sc


def poses_equal(p1, p2, tol=1e-6):
    """True when two FK poses are identical (static hold frames)."""
    if p1.keys() != p2.keys():
        return False
    for j in p1:
        for a, b in zip(p1[j], p2[j]):
            if abs(a - b) > tol:
                return False
    return True


def pose_at(clip, frame):
    """Pose driving Blender frame `frame` (1-based): key frame-1, holding
    the last key past the clip end (Blender holds the last keyframe)."""
    keys = clip["keys"]
    idx = min(max(frame - 1, 0), len(keys) - 1)
    return keys[idx]["pose"]


def valid_jpeg(path):
    """True if path is a complete JPEG (exists, >10KB, ends FFD9 EOI).

    Nakamura-lane addition (2026-11-20): frame-level resume. The VM
    reboots / runtime restarts keep killing batches mid-move, and the
    driver used to restart from f_0001 every time (cross-armbar lost
    87 + 50 frames that way). With this check a relaunch skips finished
    frames and continues where it left off. A kill mid-save leaves a
    truncated file without the EOI marker, so it is re-rendered.
    """
    try:
        if os.path.getsize(path) < 10000:
            return False
        with open(path, "rb") as fh:
            fh.seek(-2, 2)
            return fh.read(2) == b"\xff\xd9"
    except OSError:
        return False


def main():
    args = parse_args()
    bpy.ops.wm.read_factory_settings(use_empty=True)
    clip = load_clip(args.clip)
    arm = import_glb(args.glb, "Attacker")
    rig = Rig(arm)
    drivers = [Driver(arm, rig, clip, (0, 0, 0))]
    n = drivers[0].bake(args.fps, args.no_ground)
    recv_clip = None
    if args.recv:
        recv_clip = load_clip(args.recv)
        arm2 = import_glb(args.glb, "Receiver")
        off = rig.fwd * args.recv_offset + rig.left * args.recv_side
        drivers.append(Driver(arm2, rig, recv_clip, off))
        n = max(n, drivers[1].bake(args.fps, args.no_ground))
    if args.max_frames:
        n = min(n, args.max_frames)
    max_pelvis = max(k["pose"]["pelvis"][1] for k in clip["keys"])
    max_head = max(k["pose"]["head"][1] for k in clip["keys"])
    if recv_clip:
        max_pelvis = max(max_pelvis,
                         max(k["pose"]["pelvis"][1]
                             for k in recv_clip["keys"]))
        max_head = max(max_head,
                       max(k["pose"]["head"][1]
                           for k in recv_clip["keys"]))
    sc = build_scene(args, rig, n, max_pelvis, max_head)
    os.makedirs(os.path.dirname(args.out) or ".", exist_ok=True)
    # Static-hold skip: hold phases (pin/submission holds) repeat the exact
    # same pose for dozens of frames. Re-rendering them is pure waste —
    # copy the previous frame's JPG instead (pixel-identical: same scene,
    # same pose, same camera). Timing is preserved (all frames exist).
    clips = [clip] + ([recv_clip] if recv_clip else [])
    prev_f, prev_path = None, None
    n_copied = 0
    n_resumed = 0
    for f in range(1, n + 1, args.every):
        path = f"{args.out}{f:04d}.jpg"
        if valid_jpeg(path):
            # Frame-level resume: a previous run already rendered this
            # frame completely; keep it and move on.
            n_resumed += 1
            prev_f, prev_path = f, path
            continue
        static = (prev_f is not None and all(
            poses_equal(pose_at(c, f), pose_at(c, prev_f)) for c in clips))
        if static:
            shutil.copyfile(prev_path, path)
            n_copied += 1
        else:
            sc.frame_set(f)
            sc.render.filepath = path
            bpy.ops.render.render(write_still=True)
        prev_f, prev_path = f, path
    print(f"RENDERED {n} frames -> {args.out}*.jpg "
          f"({n_copied} static copies, {n_resumed} resumed)")


if __name__ == "__main__":
    main()
