#!/usr/bin/env python3
"""Build 2K26 bone tables for the Phase 2 proof set.
For each Bannon model: compute every 2K26 joint's head/tail in glTF space,
fitted to the model's own skeleton. Mapped bones use the model's joint
positions (sanity-checked); unmapped bones are derived by documented rules.
Outputs: bone_tables.json + a defects report printed to stdout.
"""
import json, math, sys

def vsub(a, b): return [a[i] - b[i] for i in range(3)]
def vadd(a, b): return [a[i] + b[i] for i in range(3)]
def vmul(a, s): return [x * s for x in a]
def vlen(a): return math.sqrt(sum(x * x for x in a))
def vnorm(a):
    l = vlen(a)
    return [x / l for x in a] if l > 1e-9 else [0, 0, 0]
def vdist(a, b): return vlen(vsub(a, b))
def vlerp(a, b, t): return [a[i] + (b[i] - a[i]) * t for i in range(3)]

SIDES = [('L', 'Left'), ('R', 'Right')]

def build_bone_map():
    """Bannon joint name -> 2K26 joint name (main chain + fingers)."""
    m = {'Hips': 'J_Hips', 'Spine': 'J_Spine1', 'Spine1': 'J_Spine2',
         'Spine2': 'J_Chest', 'Neck': 'J_Neck', 'Head': 'J_Head'}
    for s2k, sban in SIDES:
        m[f'{sban}Shoulder'] = f'J_Clavicle_{s2k}'
        m[f'{sban}Arm'] = f'J_Shoulder_{s2k}'
        m[f'{sban}ForeArm'] = f'J_Elbow_{s2k}'
        m[f'{sban}Hand'] = f'J_Wrist_{s2k}'
        m[f'{sban}UpLeg'] = f'J_Leg_{s2k}'
        m[f'{sban}Leg'] = f'J_Knee_{s2k}'
        m[f'{sban}Foot'] = f'J_Foot_{s2k}'
        m[f'{sban}ToeBase'] = f'J_Toe_{s2k}'
        for finger, f2k in (('Index', 'Index'), ('Middle', 'Middle'),
                            ('Ring', 'Ring'), ('Pinky', 'Pinky')):
            for i in (1, 2, 3):
                m[f'{sban}Hand{finger}{i}'] = f'J_{f2k}F{i}_{s2k}'
        for i in (1, 2, 3):
            m[f'{sban}HandThumb{i}'] = f'J_ThumbF{i}_{s2k}'
        # 73-joint rig twist helpers -> verified geometrically:
        # ForeArm.001 sits mid-forearm (0.089 from elbow) = H_Elbow tw01
        # (0.097 from elbow in 2K26). Arm.001 is mid-UPPER-arm and Leg.001
        # is mid-SHIN — no 2K26 equivalent at those spots, so they are NOT
        # mapped as bones; their weights merge into J_Shoulder / J_Knee in
        # the weight-transfer step.
        m[f'{sban}ForeArm.001'] = f'H_Elbow_{s2k}_tw01'
        # 73-joint rig leg helper (mid-thigh) = H_Quad_Jig (0.272 from hip)
        m[f'{sban}UpLeg.001'] = f'H_Quad_Jig_{s2k}'
    return m

BONE_MAP = build_bone_map()

def build_table(model_key, model, ref):
    """Compute the 2K26 bone table for one model. Returns (table, defects, stats)."""
    joints = {j['name']: j for j in model['joints']}
    ref_by_name = {r['name']: r for r in ref}
    ref_len = {r['name']: r['length'] for r in ref}
    ref_parent = {r['name']: r['parent'] for r in ref}
    # Model scale: MEDIAN of bone-length ratios (model / 2K26) across the
    # main limbs + spine. Robust to any single anchor being off (Titan's
    # hips sit at y=0.04 because its skeleton is origin-centered, so a
    # hips-height anchor gives a nonsense 0.037 scale).
    def seg_len(a, b):
        if a in joints and b in joints:
            return vdist(joints[a]['world_pos'], joints[b]['world_pos'])
        return None
    # ref 'length' = distance from the PARENT's head to this bone's head, so
    # a segment's reference length is the CHILD joint's length entry:
    # thigh = J_Knee, shin = J_Foot, upper arm = J_Elbow, forearm = J_Wrist,
    # spine (Hips->Spine2) = J_Spine1+J_Spine2+J_Chest (Bannon Spine2 maps to
    # J_Chest).
    ratios = []
    for (a, b, refbones) in [('LeftUpLeg', 'LeftLeg', ['J_Knee_L']),
                            ('LeftLeg', 'LeftFoot', ['J_Foot_L']),
                            ('LeftArm', 'LeftForeArm', ['J_Elbow_L']),
                            ('LeftForeArm', 'LeftHand', ['J_Wrist_L']),
                            ('Hips', 'Spine2', ['J_Spine1', 'J_Spine2', 'J_Chest'])]:
        ml = seg_len(a, b)
        if ml:
            rl = sum(ref_len.get(rb, 0) for rb in refbones)
            if rl > 1e-6:
                ratios.append(ml / rl)
    ratios.sort()
    scale = ratios[len(ratios) // 2] if ratios else 1.0
    # facing: toe - foot direction (horizontal), fall back to +Z
    facing = [0, 0, 1]
    if 'LeftToeBase' in joints and 'LeftFoot' in joints:
        d = vsub(joints['LeftToeBase']['world_pos'], joints['LeftFoot']['world_pos'])
        d[1] = 0
        if vlen(d) > 1e-4:
            facing = vnorm(d)
    heads = {}   # 2k26 name -> head pos (glTF)
    sources = {}  # 2k26 name -> 'mapped' | 'derived:<rule>' | 'defect-derived:<reason>'
    defects = []

    def mapped_pos(ban_name):
        return joints[ban_name]['world_pos'] if ban_name in joints else None

    def sanity(name2k, pos, parent_name):
        """Check a mapped position against the 2K26 bone length x model scale.
        Returns True if sane."""
        # Finger bones: also require proximity to the wrist (real finger
        # chains are ~0.15 m; Michiko's defective F1s sit 0.34 m out).
        if name2k.startswith('J_') and any(f'F{i}_' in name2k for i in (1, 2, 3)):
            side = '_L' if name2k.endswith('_L') else '_R'
            wrist = heads.get(f'J_Wrist{side}')
            if wrist and vdist(pos, wrist) > 0.25:
                return False
        if parent_name is None or parent_name not in heads:
            return True
        d = vdist(pos, heads[parent_name])
        expect = ref_len.get(name2k, 0.1) * scale
        # the bone's own length is parent->this; allow wide tolerance because
        # the model's proportions differ from Cody's, but catch gross errors
        # (the known defects are 0.3-0.8 m jumps on 0.03-0.15 m bones).
        if expect < 1e-6:
            return d < 0.6
        ratio = d / expect
        return 0.15 <= ratio <= 5.0

    # Pass 1: mapped bones, in hierarchy order (parents first).
    order = [r['name'] for r in ref]
    inv_map = {v: k for k, v in BONE_MAP.items()}
    for name in order:
        ban = inv_map.get(name)
        if ban is None:
            continue
        pos = mapped_pos(ban)
        if pos is None:
            continue
        parent = ref_parent.get(name)
        if sanity(name, pos, parent):
            heads[name] = list(pos)
            sources[name] = 'mapped'
        else:
            defects.append(f"{name} (from {ban}): mapped pos {pos} fails sanity "
                           f"vs parent {parent} at {heads.get(parent)} "
                           f"(expect ~{ref_len.get(name, 0) * scale:.3f} m) — deriving")
            sources[name] = 'defect'
    # Pass 2a: finger chains as units (per finger, per hand). A chain is
    # rebuilt from whichever segments mapped sanely; bad segments are
    # interpolated/extrapolated along the chain direction. This runs BEFORE
    # the generic derive loop so F0/F1 never inherit a defective parent.
    for side in ('_L', '_R'):
        wrist = heads.get(f'J_Wrist{side}')
        elbow = heads.get(f'J_Elbow{side}')
        if not wrist:
            continue
        for finger in ('Index', 'Middle', 'Ring', 'Pinky', 'Thumb'):
            f0 = f'J_{finger}F0{side}' if finger != 'Thumb' else None  # no ThumbF0 in 2K26
            f1 = f'J_{finger}F1{side}'
            f2 = f'J_{finger}F2{side}'
            f3 = f'J_{finger}F3{side}'
            stub = f'J_{finger}F3{side}_stub'
            L1 = ref_len.get(f1, 0.07) * scale
            L2 = ref_len.get(f2, 0.04) * scale
            L3 = ref_len.get(f3, 0.03) * scale
            v1 = heads.get(f1); v2 = heads.get(f2); v3 = heads.get(f3)
            if not v1 and not v2 and not v3:
                # no valid segments: extend the whole chain along the hand
                # direction (wrist away from elbow)
                if elbow:
                    d = vnorm(vsub(wrist, elbow))
                else:
                    d = [0, -1, 0]
                heads[f1] = vadd(wrist, vmul(d, L1))
                sources[f1] = 'derived:finger-extend'
                heads[f2] = vadd(heads[f1], vmul(d, L2))
                sources[f2] = 'derived:finger-extend'
                heads[f3] = vadd(heads[f2], vmul(d, L3))
                sources[f3] = 'derived:finger-extend'
            else:
                # fill each missing segment independently — NEVER overwrite
                # a mapped segment (earlier bug: a missing F3 clobbered a
                # valid mapped F2 via the wrong branch).
                if f1 not in heads and v2:
                    heads[f1] = vlerp(wrist, v2, 0.45)
                    sources[f1] = 'derived:finger-interp'
                if f2 not in heads and f1 in heads:
                    d = vnorm(vsub(heads[f1], wrist))
                    heads[f2] = vadd(heads[f1], vmul(d, L2))
                    sources[f2] = 'derived:finger-extend'
                if f3 not in heads and f2 in heads:
                    d = vnorm(vsub(heads[f2], heads[f1]))
                    heads[f3] = vadd(heads[f2], vmul(d, L3))
                    sources[f3] = 'derived:finger-extend'
            # knuckle: 35% wrist->F1 (or 15% wrist->F2 if F1 is gone)
            if f0 and f0 not in heads:
                if f1 in heads:
                    heads[f0] = vlerp(wrist, heads[f1], 0.35)
                elif f2 in heads:
                    heads[f0] = vlerp(wrist, heads[f2], 0.15)
                sources[f0] = 'derived:knuckle-interp'
            # stub: extend past F3 along the last segment
            if stub not in heads and f3 in heads:
                if f2 in heads:
                    d = vnorm(vsub(heads[f3], heads[f2]))
                else:
                    d = vnorm(vsub(heads[f3], wrist))
                heads[stub] = vadd(heads[f3], vmul(d, L3))
                sources[stub] = 'derived:stub-extend'
    # Pass 2: derived bones.
    def derive(name):
        if name in heads:
            return heads[name]
        parent = ref_parent.get(name)
        ph = heads.get(parent) if parent else None
        L = ref_len.get(name, 0.05) * scale
        side = '_L' if name.endswith('_L') else ('_R' if name.endswith('_R') else '')
        ban_side = 'Left' if side == '_L' else ('Right' if side == '_R' else '')
        # --- finger chains are handled by the Pass 2a unit pass; the generic
        # stub rule below covers only toe stubs here ---
        if name.endswith('_stub') and 'Toe' in name:
            base = name[:-5]
            if base in heads:
                # extend along the parent-chain direction
                gp = ref_parent.get(base)
                if gp and gp in heads:
                    d = vnorm(vsub(heads[base], heads[gp]))
                    heads[name] = vadd(heads[base], vmul(d, L))
                else:
                    heads[name] = vadd(heads[base], [0, -L, 0])
                sources[name] = 'derived:stub-extend'
                return heads[name]
        # --- H_Foot / H_Toe mirrors: same position as the J_ counterpart ---
        if name.startswith('H_Foot_'):
            j = 'J_Foot' + side
            if j in heads:
                heads[name] = list(heads[j]); sources[name] = 'derived:mirror-J'
                return heads[name]
        if name.startswith('H_Toe_') and not name.endswith('_stub'):
            j = 'J_Toe' + side
            if j in heads:
                heads[name] = list(heads[j]); sources[name] = 'derived:mirror-J'
                return heads[name]
        # --- face: from head/neck geometry ---
        head = heads.get('J_Head'); neck = heads.get('J_Neck')
        chest = heads.get('J_Chest')
        if head and neck:
            up = vnorm(vsub(head, neck))
            head_len = vdist(head, neck)
            fwd = facing
            side_v = vnorm([up[1] * fwd[2] - up[2] * fwd[1],
                            up[2] * fwd[0] - up[0] * fwd[2],
                            up[0] * fwd[1] - up[1] * fwd[0]])
            face_off = {
                'J_Jaw': (0.35, -0.25, 0.10),
                'J_Tongue1': (0.55, -0.10, 0.25),
                'J_Tongue2': (0.70, -0.05, 0.30),
                'J_Tongue3': (0.82, 0.0, 0.32),
                'J_Tongue4': (0.92, 0.0, 0.33),
                'J_lowerTeeth': (0.45, -0.15, 0.22),
                'J_upperTeeth': (0.55, 0.10, 0.28),
            }
            if name in face_off:
                a, b, c = face_off[name]
                p = vadd(head, vmul(up, -b * head_len))
                p = vadd(p, vmul(fwd, c * head_len))
                # tongue/jaw sit forward-down from head center
                p = [head[0] + fwd[0] * c * head_len + up[0] * a * head_len * 0.3,
                     head[1] + fwd[1] * c * head_len + up[1] * a * head_len * 0.3 - 0.02 * scale,
                     head[2] + fwd[2] * c * head_len + up[2] * a * head_len * 0.3]
                heads[name] = p
                sources[name] = 'derived:face-offset'
                return heads[name]
            if name in ('J_Eye_L', 'J_Eye_R'):
                s = 1 if name == 'J_Eye_L' else -1
                p = vadd(head, vmul(fwd, 0.45 * head_len))
                p = vadd(p, vmul(side_v, s * 0.28 * head_len))
                p = vadd(p, vmul(up, 0.25 * head_len))
                heads[name] = p
                sources[name] = 'derived:face-offset'
                return heads[name]
        # --- torso helpers: offsets from their parent, scaled ---
        helper_off = {
            'H_Neck_L_1': ('J_Chest', 0.10, 0.02, -0.04),
            'H_Neck_R_1': ('J_Chest', -0.10, 0.02, -0.04),
            'H_Neck_L_2': ('J_Head', 0.08, -0.02, 0.02),
            'H_Neck_R_2': ('J_Head', -0.08, -0.02, 0.02),
            'H_Neck_tw': ('J_Neck', 0.0, 0.05, 0.0),
            'H_Trap_L': ('J_Neck', 0.06, 0.02, -0.03),
            'H_Trap_R': ('J_Neck', -0.06, 0.02, -0.03),
            'H_Pec_L_1': ('J_Chest', 0.08, 0.0, 0.10),
            'H_Pec_L_2': ('J_Chest', 0.11, 0.02, 0.09),
            'H_Pec_L_3': ('J_Chest', 0.14, 0.04, 0.08),
            'H_Pec_R_1': ('J_Chest', -0.08, 0.0, 0.10),
            'H_Pec_R_2': ('J_Chest', -0.11, 0.02, 0.09),
            'H_Pec_R_3': ('J_Chest', -0.14, 0.04, 0.08),
            'H_Pec_Jig_L': ('J_Chest', 0.09, 0.02, 0.11),
            'H_Pec_Jig_R': ('J_Chest', -0.09, 0.02, 0.11),
            'H_Lat_Jig_L': ('J_Chest', 0.10, -0.02, -0.08),
            'H_Lat_Jig_R': ('J_Chest', -0.10, -0.02, -0.08),
            'H_Lat_L_1': ('J_Spine2', 0.08, 0.02, -0.06),
            'H_Lat_L_2': ('J_Spine2', 0.11, 0.05, -0.05),
            'H_Lat_L_3': ('J_Spine2', 0.14, 0.08, -0.04),
            'H_Lat_R_1': ('J_Spine2', -0.08, 0.02, -0.06),
            'H_Lat_R_2': ('J_Spine2', -0.11, 0.05, -0.05),
            'H_Lat_R_3': ('J_Spine2', -0.14, 0.08, -0.04),
            'H_Gut_Jig_C': ('J_Spine1', 0.0, 0.0, 0.12),
            'H_Gut_Jig_L': ('J_Spine1', 0.10, 0.0, 0.02),
            'H_Gut_Jig_R': ('J_Spine1', -0.10, 0.0, 0.02),
            'H_Shld_Pad_L': ('J_Clavicle_L', 0.05, 0.03, 0.0),
            'H_Shld_Pad_R': ('J_Clavicle_R', -0.05, 0.03, 0.0),
            'H_Bicep_L_1': ('J_Shoulder_L', 0.0, 0.0, 0.0),
            'H_Bicep_R_1': ('J_Shoulder_R', 0.0, 0.0, 0.0),
            'H_Delt_L_1': ('J_Shoulder_L', 0.0, 0.0, 0.0),
            'H_Delt_L_2': ('J_Shoulder_L', 0.0, 0.0, 0.0),
            'H_Delt_R_1': ('J_Shoulder_R', 0.0, 0.0, 0.0),
            'H_Delt_R_2': ('J_Shoulder_R', 0.0, 0.0, 0.0),
            'H_Ebw_Out_L': ('J_Shoulder_L', 0.0, 0.0, 0.0),
            'H_Ebw_Out_R': ('J_Shoulder_R', 0.0, 0.0, 0.0),
        }
        if name in helper_off:
            par, ox, oy, oz = helper_off[name]
            if par in heads:
                # offset in model space: x = side, y = up, z = facing-ish.
                # Use the model's own axes: side = left-right from shoulders,
                # up = spine dir, fwd = facing.
                p = heads[par]
                # side direction from shoulder line
                sl = heads.get('J_Shoulder_L'); sr = heads.get('J_Shoulder_R')
                side_d = vnorm(vsub(sl, sr)) if (sl and sr) else [1, 0, 0]
                up_d = [0, 1, 0]
                heads[name] = [p[0] + side_d[0] * ox * scale + up_d[0] * oy * scale + facing[0] * oz * scale,
                               p[1] + side_d[1] * ox * scale + up_d[1] * oy * scale + facing[1] * oz * scale,
                               p[2] + side_d[2] * ox * scale + up_d[2] * oy * scale + facing[2] * oz * scale]
                sources[name] = 'derived:helper-offset'
                return heads[name]
        # --- leg helpers ---
        if name in ('H_Knee_Upper_L', 'H_Knee_Upper_R', 'H_Knee_Lower_L', 'H_Knee_Lower_R',
                    'H_Kn_L_OS01', 'H_Kn_L_OS02', 'H_Kn_R_OS01', 'H_Kn_R_OS02',
                    'H_Hip_L_OS1', 'H_Hip_R_OS1', 'H_Quad_Jig_L', 'H_Quad_Jig_R'):
            knee = heads.get(f'J_Knee{side}'); leg = heads.get(f'J_Leg{side}')
            foot = heads.get(f'J_Foot{side}')
            if knee and leg:
                if 'Upper' in name or 'OS0' in name:
                    heads[name] = vlerp(leg, knee, 0.9)
                elif 'Lower' in name:
                    heads[name] = vlerp(knee, foot, 0.15) if foot else list(knee)
                elif 'Hip' in name:
                    heads[name] = list(leg)
                else:  # Quad jig: mid-thigh, front
                    mid = vlerp(leg, knee, 0.5)
                    heads[name] = vadd(mid, vmul(facing, 0.05 * scale))
                sources[name] = 'derived:leg-helper'
                return heads[name]
        # --- leg volume helpers: around the upper thigh (from the 2K26
        # ref offsets: C 0.10 down the thigh axis, S 0.15 down, B 0.10 down
        # + 0.09 back, F 0.10 down + 0.08 front) ---
        if 'Leg_Vol' in name:
            hips = heads.get('J_Hips')
            leg = heads.get(f'J_Leg{side}')
            knee = heads.get(f'J_Knee{side}')
            if hips and knee:
                down = vnorm(vsub(knee, hips))
                lateral = [0, 0, 0]
                if leg:
                    lateral = vnorm([leg[0] - hips[0], 0, leg[2] - hips[2]])
                if '_C_' in name:
                    p = vadd(hips, vmul(down, 0.10 * scale))
                elif '_S_' in name:
                    p = vadd(vadd(hips, vmul(down, 0.15 * scale)),
                             vmul(lateral, 0.02 * scale))
                elif '_B_' in name:
                    p = vsub(vadd(hips, vmul(down, 0.10 * scale)),
                             vmul(facing, 0.09 * scale))
                else:  # _F_
                    p = vadd(vadd(hips, vmul(down, 0.10 * scale)),
                             vmul(facing, 0.08 * scale))
                heads[name] = p
                sources[name] = 'derived:leg-vol'
                return heads[name]
        # --- RBF drivers + helpers: at the neck base ---
        if 'RBF' in name:
            neck = heads.get('J_Neck')
            if neck:
                heads[name] = list(neck)
                sources[name] = 'derived:neck'
                return heads[name]
        # --- util bones ---
        if name in ('J_Root', 'vector', 'J_Dock', 'J_Opponent', 'J_Cam_Offset',
                    'J_Cam1', 'J_Cam1_fov', 'J_Cam2', 'J_Cam2_fov', 'J_anim_origin'):
            heads[name] = [0.0, 0.0, 0.0]
            sources[name] = 'derived:origin'
            return heads[name]
        if name in ('J_FootIK_L', 'J_FootIK_R'):
            foot = heads.get(f'J_Foot{side}')
            if foot:
                heads[name] = [foot[0], 0.0, foot[2]]
                sources[name] = 'derived:floor-under-foot'
                return heads[name]
        # --- fallback: parent head + small down offset ---
        if ph:
            heads[name] = [ph[0], ph[1] - 0.01 * scale, ph[2]]
            sources[name] = 'derived:fallback-parent'
            return heads[name]
        heads[name] = [0.0, 0.0, 0.0]
        sources[name] = 'derived:fallback-origin'
        return heads[name]

    # Bicep/Delt/Ebw helpers sit mid-limb: special-case after main derive
    for name in order:
        if name not in heads:
            derive(name)
    # Fix bicep/delt positions to mid-upper-arm / shoulder (they were placed at
    # the shoulder head above; refine using elbow)
    for s2k in ('L', 'R'):
        sh = heads.get(f'J_Shoulder_{s2k}'); el = heads.get(f'J_Elbow_{s2k}')
        wr = heads.get(f'J_Wrist_{s2k}')
        if sh and el:
            mid = vlerp(sh, el, 0.5)
            for n in (f'H_Bicep_{s2k}_1',):
                heads[n] = list(mid); sources[n] = 'derived:mid-upper-arm'
            for n in (f'H_Delt_{s2k}_1', f'H_Delt_{s2k}_2'):
                heads[n] = vlerp(sh, el, 0.15); sources[n] = 'derived:shoulder-cap'
            for n in (f'H_Ebw_Out_{s2k}',):
                heads[n] = vlerp(el, wr, 0.15) if wr else list(el)
                sources[n] = 'derived:elbow-out'
    # Tails: first child's head, else head + chain dir x length
    children = {}
    for r in ref:
        if r['parent']:
            children.setdefault(r['parent'], []).append(r['name'])
    tails = {}
    for name in order:
        kids = children.get(name, [])
        if kids and kids[0] in heads:
            tails[name] = list(heads[kids[0]])
        else:
            # leaf: continue the parent->head direction
            par = ref_parent.get(name)
            if par and par in heads:
                d = vnorm(vsub(heads[name], heads[par]))
                tails[name] = vadd(heads[name], vmul(d, max(ref_len.get(name, 0.05), 0.02) * scale))
            else:
                tails[name] = [heads[name][0], heads[name][1] + 0.05 * scale, heads[name][2]]
        # Blender rejects zero-length bones: any tail that coincides with its
        # head (RBF drivers stacked at the neck, util bones at the origin)
        # gets a small upward stub instead.
        if vdist(tails[name], heads[name]) < 0.005:
            tails[name] = [heads[name][0], heads[name][1] + 0.05 * scale,
                           heads[name][2]]
    table = []
    for name in order:
        table.append({'name': name, 'parent': ref_parent.get(name),
                      'head': [round(x, 4) for x in heads[name]],
                      'tail': [round(x, 4) for x in tails[name]],
                      'source': sources.get(name, '?')})
    stats = {'mapped': sum(1 for s in sources.values() if s == 'mapped'),
             'derived': sum(1 for s in sources.values() if s.startswith('derived')),
             'defects': len(defects), 'scale': round(scale, 4),
             'facing': [round(x, 3) for x in facing]}
    return table, defects, stats

def main():
    male = json.load(open('rig_data_male.json'))
    female = json.load(open('rig_data_female.json'))
    ref_male = male['ref']
    # female core = same 175 names as male ref (Alexa has extras; take the core)
    male_names = [r['name'] for r in ref_male]
    ref_female_full = {r['name']: r for r in female['ref']}
    ref_female = [ref_female_full[n] for n in male_names if n in ref_female_full]
    print(f"male ref: {len(ref_male)} joints; female core: {len(ref_female)} joints")
    out = {'models': {}}
    jobs = [
        ('cain_elias', male['models']['cain_elias/cain_elias_attire01.glb'], ref_male),
        ('kinpo', male['models']['kinpo/kinpo_attire01.glb'], ref_male),
        ('titan', male['models']['titan/titan_attire01.glb'], ref_male),
        ('cornerstone', male['models']['cornerstone/cornerstone_attire01.glb'], ref_male),
        ('michiko', female['models']['michiko/michiko_attire01.glb'], ref_female),
    ]
    for key, model, ref in jobs:
        table, defects, stats = build_table(key, model, ref)
        out['models'][key] = {'table': table, 'defects': defects, 'stats': stats}
        print(f"\n=== {key}: mapped={stats['mapped']} derived={stats['derived']} "
              f"defects={stats['defects']} scale={stats['scale']} facing={stats['facing']}")
        for d in defects:
            print(f"  DEFECT: {d}")
    with open('bone_tables.json', 'w') as f:
        json.dump(out, f, indent=1)
    print("\nwrote bone_tables.json")

if __name__ == '__main__':
    main()
