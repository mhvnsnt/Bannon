#!/usr/bin/env python3
"""Verify the WK idle-pose retarget BEFORE rendering (Blender).

Adapted from the Goldust lane's verify_retarget.py. Method: pose the
REF rig with the ORIGINAL direct method (proven correct on the fixed
rig), pose the WK GLB with the CONJUGATION retarget through the Bip
name map, then compare per-joint DEFORMATION transforms
D = M_pose @ B_rest^-1. Matching D means the mesh bends identically.
Rotation angle ~0 deg + translation ~mm = PASS.

Usage:
  XDG_RUNTIME_DIR=/tmp/xdg-runtime LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu \
    xvfb-run -a ~/workspace/bin/blender-4.0.2-linux-x64/blender -b --python verify_wk_retarget.py \
    -- <wk.glb>
"""
import json, math, os, sys
import bpy
from mathutils import Matrix, Quaternion, Vector

HERE = os.path.dirname(os.path.abspath(__file__))
GOLD = "/home/hatch/workspace/bannon-goldust-showme"
REF = "/home/hatch/workspace/bannon-idle-rig-fix/rigged/john_ford_default_rigged.glb"
POSE_JSON = os.path.join(GOLD, "idle_pose_2k26.json")
REF_REST = os.path.join(GOLD, "ref_rest_world.json")
NAME_MAP_JSON = os.path.join(HERE, "wk_bip_to_j.json")

POSE = json.load(open(POSE_JSON))
REFW = json.load(open(REF_REST))
NAME_MAP = {k: v for k, v in json.load(open(NAME_MAP_JSON)).items()
            if not k.startswith("_")}


def load_arm(path):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=path)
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


def pose_retarget(arm, D_r):
    """Explicit-formula retarget (topology-agnostic, exact).

    For each mapped WK joint, the desired world matrix is
    M_des = D_r @ B_g (ref joint's world deformation x WK rest world).
    The local pose transform is solved explicitly from the DESIRED
    parent world (not Blender's current state, so order doesn't
    matter and setting pb.matrix directly — which decomposes against
    a stale parent — is avoided):
        T_g = L_g^-1 @ M_par^-1 @ M_des
    where L_g is the WK local rest, M_par = D_par @ P_g is the
    parent's desired posed world (D_par = the ref deformation of the
    WK parent's mapped target, or identity if the parent is unmapped).
    This generalizes the conjugation formula (identical to it where
    parent chains match — 0.04 deg on legs/hips) and stays exact
    where they don't (WK 2-segment spine vs ref 3-segment: the plain
    conjugation left a 10.315 deg error on the whole upper body from
    the unmapped J_Spine2).
    """
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = "QUATERNION"
    # WK parent map (bone name -> parent bone name or None)
    rev_map = {v: k for k, v in NAME_MAP.items()}
    # Desired deformation per WK bone: mapped bones take their ref
    # target's D_r; UNMAPPED bones inherit their nearest mapped
    # ancestor's deformation (they carry no local pose of their own,
    # so they move with their parent — e.g. 'Bip Pelvis' inherits
    # 'Bip'/J_Hips; treating it as identity left a 2.604 deg error on
    # the whole leg chain).
    desD = {}

    def desired(bone):
        if bone.name in desD:
            return desD[bone.name]
        tgt = rev_map.get(bone.name)
        if tgt is not None and tgt in D_r:
            d = D_r[tgt]
        elif bone.parent is not None:
            d = desired(bone.parent)
        else:
            d = Matrix.Identity(4)
        desD[bone.name] = d
        return d

    applied = 0
    for j26 in POSE["bones"]:
        wk = NAME_MAP.get(j26)
        if wk is None or wk not in pb or j26 not in D_r:
            continue
        bone = pb[wk].bone
        B_g = Matrix(bone.matrix_local)
        par = bone.parent
        if par is None:
            L_g = B_g
            M_par = Matrix.Identity(4)
        else:
            P_g = Matrix(par.matrix_local)
            L_g = P_g.inverted() @ B_g
            M_par = desired(par) @ P_g
        M_des = D_r[j26] @ B_g
        T_g = L_g.inverted() @ M_par.inverted() @ M_des
        pb[wk].rotation_quaternion = T_g.to_quaternion()
        pb[wk].location = T_g.to_translation()
        applied += 1
    bpy.context.view_layer.update()
    print(f"retarget applied {applied} bones", flush=True)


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


def main():
    _argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
    wk_path = _argv[0]
    print(f"WK GLB: {wk_path}", flush=True)
    arm_r = load_arm(REF)
    pose_direct(arm_r)
    D_r = deformations(arm_r)

    arm_g = load_arm(wk_path)
    pose_retarget(arm_g, D_r)
    D_g = deformations(arm_g)

    worst = []
    for j26 in POSE["bones"]:
        wk = NAME_MAP.get(j26)
        if wk is None or j26 not in D_r or wk not in D_g:
            print(f"  {j26}: MISSING (wk={wk})")
            continue
        ang = quat_angle(D_r[j26].to_quaternion(),
                         D_g[wk].to_quaternion())
        dt = (D_r[j26].to_translation()
              - D_g[wk].to_translation()).length
        # rest-orientation difference between ref and WK joint
        Br = Matrix(REFW[j26]).to_quaternion()
        Bg = Matrix(arm_g.pose.bones[wk].bone.matrix_local).to_quaternion()
        rest_ang = quat_angle(Br, Bg)
        worst.append((ang, dt, j26, rest_ang))
    worst.sort(reverse=True)
    print("All joints (mismatch deg / trans m / rest-orient-diff deg):")
    for ang, dt, name, rest_ang in worst:
        print(f"  {name}: {ang:.3f} deg  {dt:.4f} m  rest-diff {rest_ang:.1f}")
    print(f"MAX angle: {worst[0][0]:.3f} deg   "
          f"MAX translation: {max(w[1] for w in worst):.4f} m")
    print(f"MEAN angle: {sum(w[0] for w in worst)/len(worst):.4f} deg")
    ok = worst[0][0] < 1.0 and max(w[1] for w in worst) < 0.02
    print("WK RETARGET VERIFY:", "PASS" if ok else "FAIL")


if __name__ == "__main__":
    main()
