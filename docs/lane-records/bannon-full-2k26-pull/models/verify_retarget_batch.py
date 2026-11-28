#!/usr/bin/env python3
"""Lane (b)4 — verify the conjugation retarget for ALL 19 new-batch GLBs
BEFORE posed rendering (Goldust kit method, generalized).

Method (from bannon-goldust-showme/verify_retarget.py): pose the REF rig
(John Ford fixed-rig GLB) with the ORIGINAL direct method (proven correct
on the fixed rig), pose each new GLB with the CONJUGATION retarget
T_g = B_g^-1 . B_r . T_r . B_r^-1 . B_g, then compare per-joint
DEFORMATION transforms D = M_pose @ B_rest^-1. Matching D means the mesh
bends identically. Rotation <1 deg + translation <0.02 m = PASS.

Writes verify-retarget-batch.json in the models workdir.
Run inside Blender: blender -b --python verify_retarget_batch.py
"""
import json, math, os
import bpy
from mathutils import Matrix, Quaternion, Vector

MODELS = "/home/hatch/workspace/bannon-full-2k26-pull/models"
SHOWME = "/home/hatch/workspace/bannon-goldust-showme"
REF = "/home/hatch/workspace/bannon-idle-rig-fix/rigged/john_ford_default_rigged.glb"
POSE_JSON = os.path.join(SHOWME, "idle_pose_2k26.json")
REF_REST = os.path.join(SHOWME, "ref_rest_world.json")

POSE = json.load(open(POSE_JSON))
REFW = json.load(open(REF_REST))

REFS = ["referee_f_00", "referee_f_20", "referee_f_30", "referee_f_40",
        "referee_f_50", "referee_f_60", "referee_f_70", "referee_f_80",
        "referee_f_90", "referee_f_2_00", "referee_f_2_10",
        "referee_f_2_20", "referee_f_2_30", "referee_f_2_40"]
PREX = [("goldust", "default_attire"), ("daniel_garcia", "default_attire"),
        ("eddie_guerrero", "summerslam_2005"),
        ("shawn_michaels", "survivor_series_1997"),
        ("kelly_kelly", "2k26_stock")]

GLBS = [(f"{s}__base", os.path.join(MODELS, "textured-femref", s, "base.glb"))
        for s in REFS]
GLBS += [(f"{s}__{a}", os.path.join(MODELS, "textured-prex", s, a + ".glb"))
         for s, a in PREX]


def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def load_arm(path):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=path)
    for o in list(bpy.context.scene.objects):
        if o.type == "MESH" and o.name == "Icosphere":
            bpy.data.objects.remove(o, do_unlink=True)
    return next(o for o in bpy.context.scene.objects if o.type == "ARMATURE")


def pose_direct(arm):
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = "QUATERNION"
    for name, tr in POSE["bones"].items():
        if name in pb:
            q = tr["q"]
            loc = tr["loc"]
            pb[name].rotation_quaternion = Quaternion((q[0], q[1], q[2], q[3]))
            pb[name].location = Vector((loc[0], loc[1], loc[2]))
    bpy.context.view_layer.update()


def pose_retarget(arm):
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = "QUATERNION"
    applied = 0
    for name, tr in POSE["bones"].items():
        if name not in pb or name not in REFW:
            continue
        q_r = Quaternion((tr["q"][0], tr["q"][1], tr["q"][2], tr["q"][3]))
        loc_r = Vector((tr["loc"][0], tr["loc"][1], tr["loc"][2]))
        T_r = Matrix.Translation(loc_r) @ q_r.to_matrix().to_4x4()
        B_r = Matrix(REFW[name])
        B_g = Matrix(pb[name].bone.matrix_local)
        T_g = B_g.inverted() @ B_r @ T_r @ B_r.inverted() @ B_g
        pb[name].rotation_quaternion = T_g.to_quaternion()
        pb[name].location = T_g.to_translation()
        applied += 1
    bpy.context.view_layer.update()
    return applied


def deformations(arm):
    out = {}
    for pb in arm.pose.bones:
        M = Matrix(pb.matrix)
        B = Matrix(pb.bone.matrix_local)
        out[pb.name] = M @ B.inverted()
    return out


def quat_angle(q1, q2):
    dot = min(1.0, abs(q1.dot(q2)))
    return math.degrees(2 * math.acos(dot))


print(f"POSE: {POSE.get('move_name')} f={POSE.get('clip_frame')} "
      f"({len(POSE['bones'])} bones)", flush=True)
arm_r = load_arm(REF)
pose_direct(arm_r)
D_r = deformations(arm_r)
print(f"REF rig posed directly: {len(D_r)} bones", flush=True)

report = {}
n_pass = n_fail = 0
for name, path in GLBS:
    try:
        arm_g = load_arm(path)
        applied = pose_retarget(arm_g)
        D_g = deformations(arm_g)
        worst_ang = 0.0
        worst_dt = 0.0
        worst_name = None
        n_cmp = 0
        for bname in POSE["bones"]:
            if bname not in D_r or bname not in D_g:
                continue
            ang = quat_angle(D_r[bname].to_quaternion(),
                             D_g[bname].to_quaternion())
            dt = (D_r[bname].to_translation()
                  - D_g[bname].to_translation()).length
            n_cmp += 1
            if ang > worst_ang:
                worst_ang = ang
                worst_name = bname
            if dt > worst_dt:
                worst_dt = dt
        ok = worst_ang < 1.0 and worst_dt < 0.02
        report[name] = {"applied": applied, "compared": n_cmp,
                        "max_angle_deg": round(worst_ang, 4),
                        "max_trans_m": round(worst_dt, 5),
                        "worst_bone": worst_name,
                        "verdict": "PASS" if ok else "FAIL"}
        n_pass += ok
        n_fail += (not ok)
        print(f"[{'PASS' if ok else 'FAIL'}] {name}: applied {applied}, "
              f"max {worst_ang:.3f} deg / {worst_dt:.4f} m "
              f"(worst {worst_name})", flush=True)
    except Exception as e:
        report[name] = {"verdict": "ERROR", "error": str(e)}
        n_fail += 1
        print(f"[ERROR] {name}: {e}", flush=True)

json.dump(report, open(os.path.join(MODELS, "verify-retarget-batch.json"),
                       "w"), indent=1)
print(f"RETARGET BATCH VERIFY: {n_pass} PASS, {n_fail} FAIL", flush=True)
