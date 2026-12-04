#!/usr/bin/env python3
"""export_preview.py — converter-clip JSON -> preview-clip intermediate JSON.

Runs INSIDE Blender (driver v3 needs bpy). For each job (one library
move: a P1 clip + optional P2 clip, both in the v1.3/v1.2 converter
format), it poses the BANNON Mixamo rig with driver v3's own math
(pose_frame_for_key + grounding_dz, shared dz across the pair) and
exports, per keyframe:

  * q_clip per driven bone (52 bones: Hips, Spine x3, Neck, Head,
    shoulders, arms, forearms, hands, uplegs, legs, feet, toes, and
    all 30 finger segments) — NO BONE LIMITING. q_clip is the local
    rotation relative to bind, exactly what the app's player applies
    (bone.quaternion = base.q * clip.q). Computed from the driver's
    desired world matrices M: q_clip = q_bind_local^-1 * q_posed_local,
    which equals apply()'s matrix_basis rotation (verified in-code
    against apply() on the first frame of the first job).
  * pelvis_blender per performer (the posed Hips head in Blender
    armature space, after the shared grounding dz) — the assembly
    step turns this into the Hips `p` track (see assemble_preview.py).

The intermediate JSON is the checkpoint: assembly is pure Python and
re-runnable (receiver yaw / home spots are assembly parameters, so a
staging change in the app costs a re-assembly, not a Blender re-run).

Usage (from the shell — see run_export.sh for the Blender env fixes):
  blender -b --python export_preview.py -- --glb BANNON_repaired.glb \\
      --job jobs.json --outdir intermediates/ [--decimate 2] [--force]
"""
import argparse
import json
import math
import os
import re
import sys

import bpy
from mathutils import Matrix, Vector, Quaternion

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import render_clip_blender_v3 as drv

# Blender -> GLB/three.js: (x, y, z) -> (x, z, -y).  Proven by comparing
# the imported rest heads against the GLB bind positions (see CALIB).
R_BT = Matrix(((1, 0, 0), (0, 0, 1), (0, -1, 0)))


def parse_args():
    argv = sys.argv
    argv = argv[argv.index("--") + 1:] if "--" in argv else []
    p = argparse.ArgumentParser()
    p.add_argument("--glb", required=True)
    p.add_argument("--job", required=True,
                   help="JSON: {jobs: [{move_id, p1, p2|null}]}")
    p.add_argument("--outdir", required=True)
    p.add_argument("--decimate", type=int, default=2,
                   help="keep every Nth key (60fps source -> 30fps at 2)")
    p.add_argument("--force", action="store_true",
                   help="re-export even if the intermediate exists")
    return p.parse_args(argv)


def q_to_list(q):
    # mathutils Quaternion is (w, x, y, z); the contract wants [x, y, z, w]
    return [round(q.x, 4), round(q.y, 4), round(q.z, 4), round(q.w, 4)]


def sanitize_bone_name(name):
    """three.js PropertyBinding.sanitizeNodeName, exactly as the app's
    bundled three.js applies it on GLB load (GLTFLoader.js:2691):
    whitespace -> '_', then strip [ ] . : / . The GLB's `mixamorig:Hips`
    loads as `mixamorigHips` — clips MUST use the sanitized names or
    the player's bone lookup finds nothing and the body never moves
    (proven 2026-11-21: harness run 2, bind pose + hasHips false)."""
    return re.sub(r"[\[\].:/]", "",
                  re.sub(r"\s", "_", name))


def quat_from_matrix33(m):
    return m.to_quaternion()


def compute_q_clips(rig, M):
    """q_clip per generic bone in M, from desired world matrices.

    q_posed_local = Q_parent^-1 * Q_bone (world rotations from M);
    q_bind_local = R_rest_parent^-1 * R_rest_bone;
    q_clip = q_bind_local^-1 * q_posed_local.
    For the root (Hips): parent space is armature space.

    GOTCHA: mathutils Quaternion `*` is COMPONENT-WISE multiplication,
    NOT the Hamilton product (proven 2026-11-21: q * q^-1 != identity,
    norm 0.66). Quaternion composition MUST use `@`. The `*` in the
    formulas above means the Hamilton product, written `@` in code.
    """
    out = {}
    rest_rot = rig.rest_rot
    for g, m in M.items():
        par_actual = rig.arm_parent.get(g)
        par_g = rig.rev_map.get(par_actual) if par_actual else None
        q_posed_world = m.to_3x3().to_quaternion()
        if par_g is None or par_g not in M:
            # root bone (or undriven parent — treat as root: the
            # parent's posed rotation is its rest rotation)
            if par_g is None:
                q_bind_local = rest_rot[g].to_quaternion()
                q_posed_local = q_posed_world
            else:
                # undriven parent: its posed rotation == rest rotation
                # (it inherits only from driven ancestors — for the
                # Mixamo rig this branch never fires; all generic
                # parents are driven)
                q_par_rest = rest_rot[par_g].to_quaternion() \
                    if par_g in rest_rot else Quaternion((1, 0, 0, 0))
                q_posed_local = q_par_rest.inverted() @ q_posed_world
                q_bind_local = (rest_rot[par_g].inverted()
                                @ rest_rot[g]).to_quaternion() \
                    if par_g in rest_rot else Quaternion((1, 0, 0, 0))
        else:
            q_par_world = M[par_g].to_3x3().to_quaternion()
            q_posed_local = q_par_world.inverted() @ q_posed_world
            q_bind_local = (rest_rot[par_g].inverted()
                            @ rest_rot[g]).to_quaternion()
        q_clip = q_bind_local.inverted() @ q_posed_local
        q_clip.normalize()
        out[g] = q_clip
    return out


def enforce_continuity(prev, q):
    """Negate q if it flips sign vs the previous key (slerp safety)."""
    if prev is None:
        return q
    if prev.dot(q) < 0:
        return Quaternion((-q.w, -q.x, -q.y, -q.z))
    return q


def export_job(arm, rig, rig2, job, decimate):
    clip1 = drv.load_clip(job["p1"])
    clip2 = drv.load_clip(job["p2"]) if job.get("p2") else None
    d1 = drv.Driver(arm, rig, clip1, (0, 0, 0))
    d2 = None
    if clip2 is not None:
        if drv.has_root_channel(clip2):
            off = Vector((0, 0, 0))
        else:
            off = rig.fwd * 0.65  # driver fallback (v1.3/v1.2 always carry root)
        d2 = drv.Driver(arm, rig2, clip2, off)
    n_keys = max(len(clip1["keys"]),
                 len(clip2["keys"]) if clip2 else 0)
    # decimated key indices (always keep the last key)
    idxs = list(range(0, n_keys, decimate))
    if idxs[-1] != n_keys - 1:
        idxs.append(n_keys - 1)
    tracks_att = {}
    tracks_recv = {} if clip2 else None
    pelvis_att = []
    pelvis_recv = [] if clip2 else None
    prev_q = {}
    for i in idxs:
        k1 = clip1["keys"][min(i, len(clip1["keys"]) - 1)]
        k2 = clip2["keys"][min(i, len(clip2["keys"]) - 1)] \
            if clip2 else None
        t = round(max(k1["t"], k2["t"] if k2 else k1["t"]), 4)
        M1, joints1 = d1.pose_frame_for_key(k1)
        dz1 = d1.grounding_dz(M1, joints1)
        M2 = joints2 = None
        dz2 = 0.0
        if d2 is not None:
            M2, joints2 = d2.pose_frame_for_key(k2)
            dz2 = d2.grounding_dz(M2, joints2)
        dz = max(dz1, dz2)
        for M in (M1, M2):
            if M is None:
                continue
            for name in M:
                M[name].translation.z += dz
        for M, tracks, pelvis in ((M1, tracks_att, pelvis_att),
                                  (M2, tracks_recv, pelvis_recv)):
            if M is None:
                continue
            qmap = compute_q_clips(rig if M is M1 else rig2, M)
            for g, q in qmap.items():
                actual = (rig if M is M1 else rig2).actual(g)
                key = (actual, "att" if M is M1 else "recv")
                q = enforce_continuity(prev_q.get(key), q)
                prev_q[key] = q
                tracks.setdefault(sanitize_bone_name(actual), []).append(
                    {"t": t, "q": q_to_list(q)})
            pelvis.append({"t": t,
                           "p": [round(v, 4)
                                 for v in M["Hips"].translation]})
    dur = max(k["t"] for k in clip1["keys"])
    if clip2:
        dur = max(dur, max(k["t"] for k in clip2["keys"]))
    performers = [{"role": "attacker", "tracks": tracks_att,
                   "pelvis_blender": pelvis_att}]
    if clip2:
        performers.append({"role": "receiver", "tracks": tracks_recv,
                           "pelvis_blender": pelvis_recv})
    # cleanup: drop the (empty) actions the Drivers created
    for d in (d1, d2):
        if d is not None:
            try:
                act = d.arm.animation_data.action
                if act is not None:
                    bpy.data.actions.remove(act)
            except Exception:
                pass
    return {"move": job["move_id"], "fps": 30,
            "duration": round(dur, 4), "loop": True,
            "performers": performers,
            "_export": {"decimate": decimate,
                        "p1": os.path.basename(job["p1"]),
                        "p2": os.path.basename(job["p2"])
                        if job.get("p2") else None,
                        "n_keys": len(idxs)}}


def verify_against_apply(arm, rig, clip_path):
    """Cross-check compute_q_clips against apply()'s matrix_basis on
    the first frame of one clip. Returns the max quaternion angle
    difference in degrees (must be ~0)."""
    clip = drv.load_clip(clip_path)
    d = drv.Driver(arm, rig, clip, (0, 0, 0))
    k = clip["keys"][0]
    M, joints = d.pose_frame_for_key(k)
    dz = d.grounding_dz(M, joints)
    for name in M:
        M[name].translation.z += dz
    qmap = compute_q_clips(rig, M)
    d.apply(M, 1)
    max_deg = 0.0
    worst = None
    for g, q in qmap.items():
        actual = rig.actual(g)
        pb = d.pb[actual]
        qb = pb.matrix_basis.to_quaternion()
        dot = abs(q.dot(qb))
        dot = min(1.0, dot)
        deg = math.degrees(2.0 * math.acos(dot))
        if deg > max_deg:
            max_deg, worst = deg, actual
    try:
        act = d.arm.animation_data.action
        if act is not None:
            bpy.data.actions.remove(act)
    except Exception:
        pass
    return max_deg, worst


def main():
    args = parse_args()
    bpy.ops.wm.read_factory_settings(use_empty=True)
    jobs = json.load(open(args.job))["jobs"]
    os.makedirs(args.outdir, exist_ok=True)
    arm = drv.import_glb(args.glb, "Attacker")
    rig = drv.Rig(arm)
    rig2 = drv.Rig(arm, rot_override=rig.rot)
    # --- calibration checks (fail loudly if the frame math is off)
    # R_bt check: Blender rest Hips head -> GLB bind Hips position
    hips_bl = Vector(rig.rest_head["Hips"])
    hips_glb = R_BT @ hips_bl
    print(f"CALIB R_bt @ Hips_blender = "
          f"({hips_glb.x:.5f}, {hips_glb.y:.5f}, {hips_glb.z:.5f}) "
          f"(GLB bind Hips = 0.01836, 0.16523, -0.00367)")
    # R_cm = R_bt @ R should be ~identity (clip frame == model frame)
    rcm = R_BT @ rig.rot
    ident = Matrix(((1, 0, 0), (0, 1, 0), (0, 0, 1)))
    dev = max(abs(rcm[i][j] - ident[i][j])
              for i in range(3) for j in range(3))
    print(f"CALIB R_cm = R_bt @ R, max |R_cm - I| = {dev:.6f}")
    print(f"CALIB rig fwd={tuple(round(v, 2) for v in rig.fwd)} "
          f"left={tuple(round(v, 2) for v in rig.left)} "
          f"lr_swapped={rig.lr_swapped}")
    # q_clip cross-check vs apply()
    if jobs:
        deg, worst = verify_against_apply(arm, rig, jobs[0]["p1"])
        print(f"CALIB q_clip vs apply() matrix_basis: max diff "
              f"{deg:.4f} deg (worst: {worst})")
    done = skipped = failed = 0
    for job in jobs:
        out_path = os.path.join(args.outdir, job["move_id"] + ".json")
        if os.path.exists(out_path) and not args.force:
            skipped += 1
            continue
        try:
            res = export_job(arm, rig, rig2, job, args.decimate)
        except Exception as e:
            import traceback
            traceback.print_exc()
            print(f"FAIL {job['move_id']}: {e}")
            failed += 1
            continue
        with open(out_path, "w") as f:
            json.dump(res, f, separators=(",", ":"))
        done += 1
        if done % 50 == 0:
            print(f"PROGRESS {done} exported, {skipped} skipped, "
                  f"{failed} failed")
    print(f"EXPORT DONE: {done} exported, {skipped} skipped, "
          f"{failed} failed, {len(jobs)} jobs")


if __name__ == "__main__":
    main()
