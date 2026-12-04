#!/usr/bin/env python3
"""Assemble a VPW2 wrestler from part OBJs into one character OBJ (AKI coords).

Part slots per 19-file base-body group (base = group start fid):
  center: chest=base+0, stomach=base+1, pelvis=base+2
  left:   shin=+5, thigh=+6, foot=+7, hand=+8, fingers=+9, forearm=+10, upperarm=+11
  right:  shin=+12, thigh=+13, foot=+14, forearm=+15, hand=+16, fingers=+17, upperarm=+18
  (note: right side swaps forearm/hand-fingers order vs left)
Head triple: face=N, neck=N+1, head=N+2 (N = triple base fid).

Assembly: endpoint-chained in Y (each part's end meets the next part's start
with a tunable overlap), legs at their stored X, right-side parts shifted
X by -15 (right parts are stored mirrored about X=7.5; -15 lands them on the
mirror of the left side about X=0). Arms hang from the shoulders.

Usage: assemble.py <group_base_hex> <head_triple_base_hex> <out.obj> [height_cm]
  height_cm: if given, uniformly scales the assembly so head-top == height_cm
             (AKI units ~ cm; the chain runs a few % tall, scale corrects it).
"""
import sys, os

MODELS = '/home/hatch/workspace/vpw2-hidden25-renders/models'

def read_obj(path):
    vs, vts, fs = [], [], []
    with open(path) as f:
        for line in f:
            if line.startswith('v '):
                vs.append([float(x) for x in line.split()[1:4]])
            elif line.startswith('vt '):
                vts.append([float(x) for x in line.split()[1:3]])
            elif line.startswith('f '):
                fs.append([(int(t.split('/')[0]), int(t.split('/')[1]) if '/' in t else 0)
                           for t in line.split()[1:4]])
    return vs, vts, fs


def bounds(vs):
    xs = [v[0] for v in vs]; ys = [v[1] for v in vs]; zs = [v[2] for v in vs]
    return (min(xs), max(xs)), (min(ys), max(ys)), (min(zs), max(zs))

def load(fid, subdir='unlabeled'):
    p = os.path.join(MODELS, subdir, f'model_{fid:04X}.obj')
    return read_obj(p)


def assemble(gbase, hbase, height_cm=None, attire_base=None, attire_frame='thigh'):
    """Returns (parts, placements, scale): parts[name] = (verts, uvs, faces),
    placements[name] = (dx, dy, dz). Pure geometry; no file I/O.

    attire_base: fid of the ring-attire trunks triple (pelvis, l_upper_leg,
    r_upper_leg) in models/ring_attire/; adds 'att_pelvis', 'att_l_thigh',
    'att_r_thigh' parts. attire_frame: 'thigh' places the attire upper-leg
    pieces with the thigh transform (same joint frame as the thigh parts);
    'pelvis' places them with the pelvis transform."""
    # --- load parts ---
    P = {}
    P['chest']    = load(gbase + 0)
    P['stomach']  = load(gbase + 1)
    P['pelvis']   = load(gbase + 2)
    P['l_shin']   = load(gbase + 5)
    P['l_thigh']  = load(gbase + 6)
    P['l_foot']   = load(gbase + 7)
    P['l_hand']   = load(gbase + 8)
    P['l_fingers']= load(gbase + 9)
    P['l_forearm']= load(gbase + 10)
    P['l_upperarm']= load(gbase + 11)
    P['r_shin']   = load(gbase + 12)
    P['r_thigh']  = load(gbase + 13)
    P['r_foot']   = load(gbase + 14)
    P['r_forearm']= load(gbase + 15)
    P['r_hand']   = load(gbase + 16)
    P['r_fingers']= load(gbase + 17)
    P['r_upperarm']= load(gbase + 18)
    P['face']     = load(hbase + 0, 'face')
    P['neck']     = load(hbase + 1, 'neck')
    P['head']     = load(hbase + 2, 'head')
    if attire_base is not None:
        P['att_pelvis'] = load(attire_base + 0, 'ring_attire')
        P['att_l_thigh'] = load(attire_base + 1, 'ring_attire')
        P['att_r_thigh'] = load(attire_base + 2, 'ring_attire')

    B = {k: bounds(v) for k, (v, vt, f) in P.items()}
    y0 = lambda k: B[k][1][0]
    y1 = lambda k: B[k][1][1]

    # overlaps (units of interpenetration at each joint)
    OV_ANKLE, OV_KNEE, OV_HIP = 4, 6, 16
    OV_WAIST, OV_CHEST, OV_NECK, OV_HEAD = 14, 14, 4, 4

    # --- Y chain (left leg drives it; right mirrors) ---
    # foot: sole (local y0) at Y=0
    foot_y = -y0('l_foot')
    ankle_y = foot_y  # ankle ~ foot origin
    # shin: bottom (local y0) at ankle - OV_ANKLE
    shin_y = ankle_y - y0('l_shin') - OV_ANKLE
    knee_y = shin_y + y1('l_shin')
    # thigh: bottom (local y0) at knee - OV_KNEE
    thigh_y = knee_y - y0('l_thigh') - OV_KNEE
    hip_y = thigh_y + y1('l_thigh')
    # pelvis: leg holes ~ local y0+4 at hip
    pelvis_y = hip_y - (y0('pelvis') + 4)
    pelvis_top = pelvis_y + y1('pelvis')
    # stomach: bottom at pelvis top - OV_WAIST
    stomach_y = pelvis_top - y0('stomach') - OV_WAIST
    stomach_top = stomach_y + y1('stomach')
    # chest: bottom at stomach top - OV_CHEST
    chest_y = stomach_top - y0('chest') - OV_CHEST
    chest_top = chest_y + y1('chest')
    # neck: bottom at chest top - OV_NECK
    neck_y = chest_top - y0('neck') - OV_NECK
    neck_top = neck_y + y1('neck')
    # head: bottom at neck top - OV_HEAD
    head_y = neck_top - y0('head') - OV_HEAD
    head_top = head_y + y1('head')
    # face: same origin as head
    face_y = head_y

    # --- arms ---
    chest_hw = B['chest'][0][1]  # chest half-width
    shoulder_y = chest_top - 4
    # elbow X: upper-arm mesh is offset +2..+13 outboard of the elbow, so put
    # the elbow inboard of the chest edge so the mesh overlaps the torso side
    arm_x = chest_hw - 7
    # upper arm: origin=elbow; shoulder end at local y1
    elbow_y = shoulder_y - y1('l_upperarm')
    # forearm: origin=wrist; elbow end at local y1, overlapping 6 into upper arm
    wrist_y = elbow_y - y1('l_forearm') + 6
    # hand: top (local y1) at wrist, overlapping 3
    hand_y = wrist_y - y1('l_hand') + 3
    # fingers: top at hand bottom (local y0 of hand, placed)
    hand_bottom = hand_y + y0('l_hand')
    fingers_y = hand_bottom - y1('l_fingers') + 2

    # --- placements: (dx, dy, dz) per part ---
    # legs: stored X as-is for left; right shifted X by -15
    # neck: stored Z[5,23] sits forward of the head; shift back to center it
    neck_z = -(B['neck'][2][0] + B['neck'][2][1]) / 2
    T = {
        'pelvis': (0, pelvis_y, 0), 'stomach': (0, stomach_y, 0),
        'chest': (0, chest_y, 0), 'neck': (0, neck_y, neck_z),
        'head': (0, head_y, 0), 'face': (0, face_y, 0),
        'l_foot': (0, foot_y, 0), 'l_shin': (0, shin_y, 0), 'l_thigh': (0, thigh_y, 0),
        'r_foot': (-15, foot_y, 0), 'r_shin': (-15, shin_y, 0), 'r_thigh': (-15, thigh_y, 0),
        # arms: origin at elbow/wrist; elbow/wrist at arm_x (hang close to torso)
        'l_upperarm': (arm_x, elbow_y, 0), 'r_upperarm': (-arm_x - 15, elbow_y, 0),
        'l_forearm': (arm_x, wrist_y, 0), 'r_forearm': (-arm_x - 15, wrist_y, 0),
        'l_hand': (arm_x, hand_y, 0), 'r_hand': (-arm_x - 15, hand_y, 0),
        'l_fingers': (arm_x, fingers_y, 0), 'r_fingers': (-arm_x - 15, fingers_y, 0),
    }
    if attire_base is not None:
        # attire pelvis shares the pelvis frame exactly (bounds match the base
        # pelvis 1:1 for BT5/6; slightly larger for BT6/7 — a shell over it)
        T['att_pelvis'] = (0, pelvis_y, 0)
        if attire_frame == 'pelvis':
            T['att_l_thigh'] = (0, pelvis_y, 0)
            T['att_r_thigh'] = (-15, pelvis_y, 0)
        else:  # 'thigh': attire upper-leg pieces ride the thigh joints.
            # The attire piece is a tube + an upper flap; its full-width band
            # (the trunks-leg top) must reach the pelvis bottom to close the
            # crotch, while its narrow flap top disappears inside the pelvis.
            # Align each piece's wide-band top to the pelvis bottom (+2 overlap).
            pelvis_bottom = pelvis_y + y0('pelvis')

            def band_top(part):
                vs = P[part][0]
                bands = {}
                for v in vs:
                    bands.setdefault(int(v[1] // 5) * 5, []).append(v[0])
                widths = {b: max(xs) - min(xs) for b, xs in bands.items()
                          if len(xs) >= 2}
                wmax = max(widths.values())
                top = max(b for b, w in widths.items() if w >= 0.9 * wmax)
                return top + 5

            T['att_l_thigh'] = (0, pelvis_bottom - band_top('att_l_thigh') + 2, 0)
            T['att_r_thigh'] = (-15, pelvis_bottom - band_top('att_r_thigh') + 2, 0)

    # --- scale to height ---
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
    import os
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
                f.write('f ' + ' '.join(f'{a+voff}/{b+toff}' for a, b in tri) + '\n')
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
    gbase = int(sys.argv[1], 16)
    hbase = int(sys.argv[2], 16)
    out = sys.argv[3]
    height_cm = float(sys.argv[4]) if len(sys.argv) > 4 else None
    P, T, scale, info = assemble(gbase, hbase, height_cm)
    print(f"chain: ankle={info['ankle']:.1f} knee={info['knee']:.1f} hip={info['hip']:.1f} "
          f"pelvis_top={info['pelvis_top']:.1f} chest_top={info['chest_top']:.1f} "
          f"neck_top={info['neck_top']:.1f} head_top={info['head_top']:.1f} "
          f"arm_x={info['arm_x']:.1f} elbow={info['elbow']:.1f} wrist={info['wrist']:.1f} "
          f"scale={scale:.3f}")
    # no textures on the CLI path: flat gray for every part
    mats = {name: ('flat', (0.8, 0.75, 0.7)) for name in P}
    write_obj_mtl(out, P, T, scale, mats)
    print(f'wrote {out}')


if __name__ == '__main__':
    main()
