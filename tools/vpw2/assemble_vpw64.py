#!/usr/bin/env python3
"""Assemble a VPW64 wrestler from part OBJs into one character OBJ (AKI coords).

VPW64 adaptation of tools/assemble.py (VPW2). Differences:
- Body parts come from BodyModelDef_Early EXPLICIT fids (17 models), not
  group-base offsets. Slot names follow VPWStudio (palm, not hand).
- Head is neck + head + optional extra (face plate; only Hayabusa has one).
  No separate 'face' part: the head model carries the face surface and the
  head texture is the face+hair combined.
- Soles: the BodyModelDef 18th value ("terminator") is the LEFT sole model
  (flat, Y=const, X/Z match the foot); right sole = terminator+1.
- No separate ring-attire models in VPW64 (the 0x0263-0x030B / 0x036A-0x03A4
  ranges are arena quads, not attire): trunks are painted on the pelvis
  model by the costume's pelvis texture. A generous hip overlap closes the
  crotch; verify visually.

Assembly: endpoint-chained in Y (same as VPW2), legs at stored X, right-side
parts shifted X by -15 (verified: VPW64 right parts are stored mirrored
about X=7.5, same as VPW2). Arms hang from the shoulders.

Usage: assemble_vpw64.py <targets.json name> <out.obj>
  (reads body_models/mask/height from vpw64/targets.json)
"""
import json, os, sys

ROOT = '/home/hatch/workspace/vpw2-hidden25-renders'
MODELS = os.path.join(ROOT, 'vpw64', 'models', 'unlabeled')
TARGETS = os.path.join(ROOT, 'vpw64', 'targets.json')


def read_obj(path):
    vs, vts, fs = [], [], []
    with open(path) as f:
        for line in f:
            if line.startswith('v '):
                vs.append([float(x) for x in line.split()[1:4]])
            elif line.startswith('vt '):
                vts.append([float(x) for x in line.split()[1:3]])
            elif line.startswith('f '):
                fs.append([(int(t.split('/')[0]),
                            int(t.split('/')[1]) if '/' in t and t.split('/')[1] else 0)
                           for t in line.split()[1:4]])
    return vs, vts, fs


def bounds(vs):
    xs = [v[0] for v in vs]; ys = [v[1] for v in vs]; zs = [v[2] for v in vs]
    return (min(xs), max(xs)), (min(ys), max(ys)), (min(zs), max(zs))


def load(fid):
    return read_obj(os.path.join(MODELS, f'model_{fid:04X}.obj'))


def normalize_u(vts):
    """VPW64 model headers carry a wrong tsx, so the extracted OBJ U coords
    span >1 (e.g. head 1.5..13.5) and the texture tiles 2-3x around the part
    (face texture stripes the head). Each part's texture wraps exactly once,
    so remap U linearly to 0..1. V is already correct (tsy is right)."""
    if not vts:
        return vts
    us = [u for u, v in vts]
    umin, umax = min(us), max(us)
    span = umax - umin
    if span <= 0:
        return vts
    return [((u - umin) / span, v) for u, v in vts]


# Head U-offset (2026-11-20 fix): normalize_u recovers the U RANGE but not
# the PHASE — the face texture's painted face sits at U~0.82 (skin centroid;
# features ~0.85-0.90) while the head model's front samples U~0.61-0.70, so
# every unmasked face rendered shifted onto the model's left side (Brody and
# Hashimoto worst, near-profile). Offset = face_U - front_U per wrestler,
# computed from the face texture's skin centroid (middle V band) and the
# head model's front-vertex U. Masked heads (shinzaki, hayabusa, sasuke,
# mil_mascaras) are NOT shifted: their patterns wrap the whole head, so the
# phase error is invisible on them. Applied to the 'head' part only.
HEAD_U_OFFSET = {
    'tenzan': 0.12, 'chono': 0.19, 'maeda': 0.21, 'brody': 0.14,
    'hashimoto': 0.21, 'onita': 0.22, 'tenryu': 0.20, 'yamazaki': 0.12,
}


def shift_u(vts, off):
    """Rotate a part's texture around U by `off` (wraps 0..1)."""
    if not off:
        return vts
    return [((u + off) % 1.0, v) for u, v in vts]


def assemble(name, height_cm=None):
    """Returns (parts, placements, scale, info). parts[name] = (verts, uvs, faces)."""
    tg = json.load(open(TARGETS))[name]
    bm = tg['body_models']
    mask = tg['mask']
    if height_cm is None:
        height_cm = tg['height_cm']
    P = {}
    P['pelvis'] = load(bm['pelvis'])
    P['stomach'] = load(bm['stomach'])
    P['chest'] = load(bm['chest'])
    for side in ('l', 'r'):
        P[f'{side}_shin'] = load(bm[f'{side}_shin'])
        P[f'{side}_thigh'] = load(bm[f'{side}_thigh'])
        P[f'{side}_foot'] = load(bm[f'{side}_foot'])
        P[f'{side}_palm'] = load(bm[f'{side}_palm'])
        P[f'{side}_fingers'] = load(bm[f'{side}_fingers'])
        P[f'{side}_forearm'] = load(bm[f'{side}_forearm'])
        P[f'{side}_upperarm'] = load(bm[f'{side}_upperarm'])
    # soles: terminator = left sole, terminator+1 = right sole
    P['l_sole'] = load(tg['terminator'])
    P['r_sole'] = load(tg['terminator'] + 1)
    P['neck'] = load(mask['neck_model'])
    P['head'] = load(mask['head_model'])
    if mask['extra_model']:
        P['extra'] = load(mask['extra_model'])

    # VPW64 UV fix: normalize U to 0..1 per part (see normalize_u)
    for k in P:
        vs, vts, fs = P[k]
        P[k] = (vs, normalize_u(vts), fs)

    # Head U-phase fix (see HEAD_U_OFFSET): center the painted face on the
    # head's front. Head part only; masked heads are not shifted.
    if name in HEAD_U_OFFSET:
        vs, vts, fs = P['head']
        P['head'] = (vs, shift_u(vts, HEAD_U_OFFSET[name]), fs)

    # pelvis is slightly wider/deeper than the stomach and its top ring is
    # identical to the stomach's bottom ring, so with any overlap the two
    # coplanar surfaces z-fight (red trunks bleed through the stomach).
    # Shrink the pelvis 3% in X/Z so it sits INSIDE the stomach.
    vs, vts, fs = P['pelvis']
    P['pelvis'] = ([(x * 0.97, y, 1.5 + (z - 1.5) * 0.97) for x, y, z in vs],
                   vts, fs)

    B = {k: bounds(v) for k, (v, vt, f) in P.items()}
    y0 = lambda k: B[k][1][0]
    y1 = lambda k: B[k][1][1]

    OV_ANKLE, OV_KNEE = 4, 6
    # OV_WAIST small (4): pelvis top ring == stomach bottom ring, so a deep
    # overlap z-fights; 4 units + the 3% pelvis shrink keeps it clean.
    OV_WAIST, OV_CHEST, OV_NECK, OV_HEAD = 4, 14, 4, 4

    # --- Y chain (left leg drives it; right mirrors) ---
    foot_y = -y0('l_foot')
    ankle_y = foot_y
    shin_y = ankle_y - y0('l_shin') - OV_ANKLE
    knee_y = shin_y + y1('l_shin')
    thigh_y = knee_y - y0('l_thigh') - OV_KNEE
    hip_y = thigh_y + y1('l_thigh')
    # crotch fix (Revenge lane, verified on Raven): the pelvis is narrow at
    # its bottom point while the thigh tops sit outboard, so a +4 overlap
    # leaves see-through slits either side of the pelvis point. +14 drops
    # the pelvis so the thigh tops reach where it is wide enough to cover.
    pelvis_y = hip_y - (y0('pelvis') + 14)
    pelvis_top = pelvis_y + y1('pelvis')
    stomach_y = pelvis_top - y0('stomach') - OV_WAIST
    stomach_top = stomach_y + y1('stomach')
    chest_y = stomach_top - y0('chest') - OV_CHEST
    chest_top = chest_y + y1('chest')
    # neck: TOP-anchored, not bottom-anchored. All necks have y1=15 but y0
    # varies (2 normal, 1, -2 Brody, -7 Sasuke's mask collar): bottom-anchoring
    # pushes tall necks up, floating the head 4-9 units too high. The neck top
    # sits 9 above the chest top (the normal-neck value); extra length hangs
    # down inside the chest, hidden.
    neck_y = chest_top + 9 - y1('neck')
    neck_top = neck_y + y1('neck')
    head_y = neck_top - y0('head') - OV_HEAD
    head_top = head_y + y1('head')
    # sole: flat plate at local Y=sole_y0; sit it at the foot's bottom
    sole_y = foot_y + (y0('l_foot') - y0('l_sole'))

    # --- arms ---
    chest_hw = B['chest'][0][1]
    shoulder_y = chest_top - 4
    arm_x = chest_hw - 7
    elbow_y = shoulder_y - y1('l_upperarm')
    wrist_y = elbow_y - y1('l_forearm') + 6
    palm_y = wrist_y - y1('l_palm') + 3
    palm_bottom = palm_y + y0('l_palm')
    fingers_y = palm_bottom - y1('l_fingers') + 2

    # --- placements ---
    neck_z = -(B['neck'][2][0] + B['neck'][2][1]) / 2
    T = {
        'pelvis': (0, pelvis_y, 0), 'stomach': (0, stomach_y, 0),
        'chest': (0, chest_y, 0), 'neck': (0, neck_y, neck_z),
        'head': (0, head_y, 0),
        'l_foot': (0, foot_y, 0), 'l_shin': (0, shin_y, 0), 'l_thigh': (0, thigh_y, 0),
        'r_foot': (-15, foot_y, 0), 'r_shin': (-15, shin_y, 0), 'r_thigh': (-15, thigh_y, 0),
        'l_sole': (0, sole_y, 0), 'r_sole': (-15, sole_y, 0),
        'l_upperarm': (arm_x, elbow_y, 0), 'r_upperarm': (-arm_x - 15, elbow_y, 0),
        'l_forearm': (arm_x, wrist_y, 0), 'r_forearm': (-arm_x - 15, wrist_y, 0),
        'l_palm': (arm_x, palm_y, 0), 'r_palm': (-arm_x - 15, palm_y, 0),
        'l_fingers': (arm_x, fingers_y, 0), 'r_fingers': (-arm_x - 15, fingers_y, 0),
    }
    if 'extra' in P:
        # face plate rides the head frame, pushed forward so it sits on the
        # head's front surface instead of inside it
        T['extra'] = (0, head_y, 2.0)

    scale = 1.0
    if height_cm:
        scale = height_cm / head_top
    info = dict(ankle=ankle_y, knee=knee_y, hip=hip_y, pelvis_top=pelvis_top,
                chest_top=chest_top, neck_top=neck_top, head_top=head_top,
                arm_x=arm_x, shoulder_y=shoulder_y, elbow=elbow_y, wrist=wrist_y,
                scale=scale)
    return P, T, scale, info


def write_obj_mtl(out, P, T, scale, materials):
    """Write combined OBJ (with UVs) + MTL. materials: {part: ('tex', path) |
    ('flat', (r,g,b))}. Paths in the MTL are relative to the OBJ's dir."""
    mtl_path = out[:-4] + '.mtl'
    mtl_name = os.path.basename(mtl_path)
    with open(out, 'w') as f:
        f.write(f'mtllib {mtl_name}\n')
        voff = toff = 0
        for name, (vs, vts, fs) in P.items():
            dx, dy, dz = T[name]
            f.write(f'# {name}\n')
            for v in vs:
                f.write(f"v {(v[0]+dx)*scale:.3f} {(v[1]+dy)*scale:.3f} {(v[2]+dz)*scale:.3f}\n")
            for u, vv in vts:
                f.write(f'vt {u:.6f} {vv:.6f}\n')
            f.write(f'usemtl {name}\n')
            for tri in fs:
                parts = []
                for a, b in tri:
                    parts.append(f'{a+voff}/{b+toff}' if b else f'{a+voff}')
                f.write('f ' + ' '.join(parts) + '\n')
            voff += len(vs)
            toff += len(vts)
    with open(mtl_path, 'w') as f:
        for name, mat in materials.items():
            f.write(f'newmtl {name}\n')
            f.write('Ka 0.2 0.2 0.2\n')
            if mat[0] == 'tex':
                rel = os.path.relpath(mat[1], os.path.dirname(out))
                f.write('Kd 1.0 1.0 1.0\n')
                f.write(f'map_Kd {rel}\n')
            else:
                r, g, b = mat[1]
                f.write(f'Kd {r:.3f} {g:.3f} {b:.3f}\n')
            f.write('\n')
    return mtl_path


def main():
    name = sys.argv[1]
    out = sys.argv[2]
    P, T, scale, info = assemble(name)
    print(f"{name}: ankle={info['ankle']:.1f} knee={info['knee']:.1f} hip={info['hip']:.1f} "
          f"pelvis_top={info['pelvis_top']:.1f} chest_top={info['chest_top']:.1f} "
          f"neck_top={info['neck_top']:.1f} head_top={info['head_top']:.1f} "
          f"arm_x={info['arm_x']:.1f} elbow={info['elbow']:.1f} wrist={info['wrist']:.1f} "
          f"scale={scale:.3f}")
    mats = {n: ('flat', (0.8, 0.75, 0.7)) for n in P}
    write_obj_mtl(out, P, T, scale, mats)
    print(f'wrote {out}')


if __name__ == '__main__':
    main()
