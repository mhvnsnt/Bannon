#!/usr/bin/env python3
"""Lean 21-bone FK extraction for K2 primaries (2K19 YANM clips).

Math: W4-validated yanm_to_gltf rules (R_anim = Rx(v2)@Ry(v0)@Rz(v1),
1 unit = 360/256 deg; local = R_rest @ R_anim; elbow -128 flags -> 0;
leg byte2 +180 deg; unwrap before sampling; 60 fps assumed).
Vectorized over frames with numpy. Root motion NOT applied (J_Hips
Part B undecoded) -- figures animate in place; hips height is
therefore constant and knee angles read ~straight (knee blocks
undecoded). Positions in cm, file coords (up = -Y, ground Y=0).

Usage: fk_extract.py [--moves suplex,chokeslam] [--all]
Writes work/fk/<move_id>.json per primary pair.
"""
import json, math, os, struct, sys
import numpy as np

sys.path.insert(0, 'tools')
sys.path.insert(0, '/home/hatch/workspace/bannon-verify-and-complete/lanes/w4-2k19/wh-tools-wwe')
from yobj import load as load_yobj
from yanm_decode import load as load_yanm
from yanm_to_gltf import anim_matrix, unwrap_keys, ELBOWS, LEGS
from yobj_to_gltf import euler_xyz_mat

WORK = os.path.dirname(os.path.abspath(__file__))
PAC = '/home/hatch/workspace/pac-toolchain'
YOBJ = '/home/hatch/workspace/wrestling-full-pull/other-games/wwe2k19/extracted/ch/ch10002/78A17BDD2410BB2D/0000.yobj'
FPS = 60
UNIT_DEG = 360.0 / 256.0

# FK chain: parent before child. J_Spine2 and J_Chest are rest-only (no YANM track).
CHAIN = [
    ('J_Hips', None),
    ('J_Spine1', 'J_Hips'),
    ('J_Spine2', 'J_Spine1'),
    ('J_Chest', 'J_Spine2'),
    ('J_Neck', 'J_Chest'),
    ('J_Head', 'J_Neck'),
    ('J_Clavicle_L', 'J_Chest'),
    ('J_Shoulder_L', 'J_Clavicle_L'),
    ('J_Elbow_L', 'J_Shoulder_L'),
    ('J_Wrist_L', 'J_Elbow_L'),
    ('J_Clavicle_R', 'J_Chest'),
    ('J_Shoulder_R', 'J_Clavicle_R'),
    ('J_Elbow_R', 'J_Shoulder_R'),
    ('J_Wrist_R', 'J_Elbow_R'),
    ('J_Leg_L', 'J_Hips'),
    ('J_Knee_L', 'J_Leg_L'),
    ('J_Foot_L', 'J_Knee_L'),
    ('J_Toe_L', 'J_Foot_L'),
    ('J_Leg_R', 'J_Hips'),
    ('J_Knee_R', 'J_Leg_R'),
    ('J_Foot_R', 'J_Knee_R'),
    ('J_Toe_R', 'J_Foot_R'),
]
PARENTS = dict(CHAIN)

def load_skeleton():
    y = load_yobj(YOBJ)
    bones = {b['name']: b for b in y.bones}
    idx = {b['name']: b['index'] for b in y.bones}
    rest = {}
    off = {}
    for name, parent in CHAIN:
        b = bones[name]
        # verify parentage matches the yobj
        p = b['parent']
        pname = None if p is None else y.bones[p]['name']
        assert pname == parent, f'{name}: yobj parent {pname} != chain {parent}'
        rest[name] = np.array(euler_xyz_mat(*b['rest_euler']), dtype=float)
        off[name] = np.array(b['offset'], dtype=float)
    return rest, off

REST, OFF = load_skeleton()

def rot_x(a):
    c, s = np.cos(a), np.sin(a)
    z, o = np.zeros_like(a), np.ones_like(a)
    return np.stack([np.stack([o, z, z], -1), np.stack([z, c, -s], -1),
                     np.stack([z, s, c], -1)], -2)

def rot_y(a):
    c, s = np.cos(a), np.sin(a)
    z, o = np.zeros_like(a), np.ones_like(a)
    return np.stack([np.stack([c, z, s], -1), np.stack([z, o, z], -1),
                     np.stack([-s, z, c], -1)], -2)

def rot_z(a):
    c, s = np.cos(a), np.sin(a)
    z, o = np.zeros_like(a), np.ones_like(a)
    return np.stack([np.stack([c, -s, z], -1), np.stack([s, c, z], -1),
                     np.stack([z, z, o], -1)], -2)

def anim_matrices(vals):
    """(N,3) [v0,v1,v2] units -> (N,3,3) R_anim = Rx(v2)@Ry(v0)@Rz(v1)."""
    u = math.radians(UNIT_DEG)
    return rot_x(vals[:, 2] * u) @ rot_y(vals[:, 0] * u) @ rot_z(vals[:, 1] * u)

def sample_track(keys, n_frames):
    """Linear-interp keys [(f,v0,v1,v2)] at frames 0..n-1 (hold ends)."""
    fr = np.arange(n_frames, dtype=float)
    if not keys:
        return np.zeros((n_frames, 3))
    kf = np.array([k[0] for k in keys], dtype=float)
    out = np.zeros((n_frames, 3))
    for c in range(3):
        kv = np.array([k[1 + c] for k in keys], dtype=float)
        out[:, c] = np.interp(fr, kf, kv)
    return out

def _fk_pass(path, flip):
    """One FK pass over a clip. flip=True shifts the J_Hips Part A
    v0 channel by 180 deg (128 units) on the raw keys."""
    clip = load_yanm(path)
    n = clip.frame_count
    anim = {}
    key_counts = {}
    ch_yaw = None
    twin_range = None
    hips_v0_first = None
    for b in clip.bones:
        name = b['bone']
        keys = clip.track(b, 'part_a')
        if keys is None:
            continue
        key_counts[name or f"hash_{b['bone_hash']:08X}"] = len(keys)
        if name in ('Ch_rotation',):
            vals = sample_track(unwrap_keys(keys), n)
            ch_yaw = vals[:, 0] * UNIT_DEG  # v0 = Y rotation
            continue
        if name is None and b['bone_hash'] == 0x0DAECC2D:
            vals = sample_track(keys, n)
            twin_range = [[float(vals[:, c].min()), float(vals[:, c].max())]
                          for c in range(3)]
            continue
        if name not in REST:
            continue
        if name == 'J_Hips':
            hips_v0_first = keys[0][1]
            if flip:
                keys = [(f, v0 - 128 if v0 >= 0 else v0 + 128, v1, v2)
                        for (f, v0, v1, v2) in keys]
        if name in ELBOWS:
            keys = [(f, 0.0 if v0 == -128 else v0, v1,
                     0.0 if v2 == -128 else v2) for (f, v0, v1, v2) in keys]
        if name in LEGS:
            keys = [(f, v0, v1, ((v2 + 256) % 256) - 128)
                    for (f, v0, v1, v2) in keys]
        keys = unwrap_keys(keys)
        anim[name] = sample_track(keys, n)
    # FK, vectorized over frames
    Rw = {}
    Tw = {}
    for name, parent in CHAIN:
        if name in anim:
            Rloc = REST[name] @ anim_matrices(anim[name])
        else:
            Rloc = np.broadcast_to(REST[name], (n, 3, 3)).copy()
        if parent is None:
            Rw[name] = Rloc
            Tw[name] = np.broadcast_to(OFF[name], (n, 3)).copy()
        else:
            Rw[name] = Rw[parent] @ Rloc
            Tw[name] = Tw[parent] + np.einsum('nij,j->ni', Rw[parent], OFF[name])
    return {'frames': n, 'pos': Tw, 'ch_yaw': ch_yaw,
            'twin_range': twin_range, 'key_counts': key_counts,
            'frame_votes': clip.frame_votes,
            'hips_v0_first': hips_v0_first}


def _inclination_and_feet(pos):
    """Spine inclination series (deg) + mean foot height above hips (cm)."""
    up = np.array([0.0, -1.0, 0.0])
    spine = pos['J_Neck'] - pos['J_Hips']
    incl = np.degrees(np.arccos(np.clip(
        (spine @ up) / np.maximum(np.linalg.norm(spine, axis=1), 1e-9),
        -1, 1)))
    foot_h = -((pos['J_Foot_L'][:, 1] + pos['J_Foot_R'][:, 1]) / 2
               - pos['J_Hips'][:, 1])
    return incl, foot_h


def _root_frame_score(incl):
    """Score a root-frame reading (raw or flipped) on start/end states.
    start: <60deg 2pts, 60-120deg 1pt (lying/bent start), >120deg 0
    (no move starts inverted). end: <60deg 2pts, 60-120deg 1pt,
    >120deg 0 -- a >120deg end is a bridge OR a headstand and the two
    are indistinguishable without root motion, so it scores 0 either
    way and never decides a flip on its own."""
    def pts(v):
        return 2 if v < 60 else (1 if v <= 120 else 0)
    return pts(incl[0]) + pts(incl[-1])


def fk_clip(path):
    """FK with automatic root-frame resolution.

    ROOT-FRAME FLIP (validated 2026-11-19): some clips store the
    J_Hips Part A v0 channel in a frame rotated 180 deg about the
    pitch axis -- the figure renders upside-down although no move
    starts inverted. The v0 value alone cannot detect it (a bent
    start is ambiguous: stored 57 could be true 57 or true -71).
    Decision rule (start-state veto): a reading whose start
    inclination is >120deg is impossible and is vetoed; if exactly
    one reading survives, it wins; if both survive, the start/end
    scores decide (ties keep raw). The flipped inclination is
    exactly 180 - raw, so the flipped score is computed
    analytically from the raw pass; the FK is re-run with the
    shift only when the flipped reading wins.
    Prone/supine for lying figures is NOT decided here: the knee
    test is dead in v1 (knees stay straight -- knee blocks
    undecoded) and the toe test is confounded by sell-rolls, so
    lying ties keep raw and are flagged root_frame_ambiguous for
    the side-by-side visual review. The toe diagnostic (raw toe
    dY at the end frame) is recorded for the viewer lane."""
    raw = _fk_pass(path, flip=False)
    incl, foot_h = _inclination_and_feet(raw['pos'])
    s_raw = _root_frame_score(incl)
    s_flip = _root_frame_score(180.0 - incl)
    valid_raw = incl[0] <= 120.0
    valid_flip = (180.0 - incl[0]) <= 120.0
    if valid_flip and not valid_raw:
        flip = True
    elif valid_raw and not valid_flip:
        flip = False
    else:
        flip = bool(s_flip > s_raw)
    out = _fk_pass(path, flip=True) if flip else raw
    out['hips_flip_applied'] = flip
    out['root_frame_scores'] = {'raw': int(s_raw), 'flipped': int(s_flip)}
    # toe diagnostic (raw reading, end frame): toe below foot (dY>0)
    # means prone in the raw reading; the flip inverts it.
    P = raw['pos']
    n = raw['frames']
    toe = (P['J_Toe_L'][n - 1] + P['J_Toe_R'][n - 1]) / 2
    foot = (P['J_Foot_L'][n - 1] + P['J_Foot_R'][n - 1]) / 2
    raw_toe_dy = float(toe[1] - foot[1])
    raw_prone = raw_toe_dy > 0
    chosen_prone = raw_prone != flip
    out['toe_test_end'] = {'raw_toe_dy_cm': round(raw_toe_dy, 1),
                           'chosen_reading': 'prone' if chosen_prone else 'supine',
                           'confident': abs(raw_toe_dy) > 2.0}
    # ambiguity: close call (<=1 pt) on a bent/lying start or an
    # inverted/bridge end -- confirm face-up/down visually.
    ci, _ = _inclination_and_feet(out['pos'])
    out['root_frame_ambiguous'] = bool(
        abs(s_raw - s_flip) <= 1 and (ci[0] > 90 or ci[-1] > 120))
    return out

def angle_deg(a, b, c):
    """Angle at b between a-b and c-b, in degrees. a,b,c are (N,3)."""
    u = a - b
    v = c - b
    un = np.linalg.norm(u, axis=1)
    vn = np.linalg.norm(v, axis=1)
    cos = np.sum(u * v, axis=1) / np.maximum(un * vn, 1e-9)
    return np.degrees(np.arccos(np.clip(cos, -1, 1)))

def series_stats(x):
    x = np.asarray(x, dtype=float)
    return {'min': round(float(x.min()), 1), 'max': round(float(x.max()), 1),
            'mean': round(float(x.mean()), 1),
            'frame_of_max': int(x.argmax()),
            'start': round(float(x[0]), 1), 'end': round(float(x[-1]), 1)}

def clip_metrics(fk, role):
    """Per-clip IK + reaction metrics from FK positions."""
    P = fk['pos']
    n = fk['frames']
    up = np.array([0.0, -1.0, 0.0])
    # spine inclination: angle between (neck-hips) and up
    spine = P['J_Neck'] - P['J_Hips']
    sn = np.linalg.norm(spine, axis=1)
    cos = (spine @ up) / np.maximum(sn, 1e-9)
    incl = np.degrees(np.arccos(np.clip(cos, -1, 1)))
    head_above_hips = -(P['J_Head'][:, 1] - P['J_Hips'][:, 1])
    foot_above_hips = -((P['J_Foot_L'][:, 1] + P['J_Foot_R'][:, 1]) / 2
                        - P['J_Hips'][:, 1])
    m = {
        'frames': n,
        'duration_s': round(n / FPS, 2),
        'fps_assumed': FPS,
        'hips_root_frame_flip_applied': fk['hips_flip_applied'],
        'hips_v0_first_key': fk['hips_v0_first'],
        'root_frame_scores': fk['root_frame_scores'],
        'root_frame_ambiguous': fk['root_frame_ambiguous'],
        'toe_test_end': fk['toe_test_end'],
        'elbow_bend_L_deg': series_stats(angle_deg(P['J_Shoulder_L'], P['J_Elbow_L'], P['J_Wrist_L'])),
        'elbow_bend_R_deg': series_stats(angle_deg(P['J_Shoulder_R'], P['J_Elbow_R'], P['J_Wrist_R'])),
        'knee_bend_L_deg': series_stats(angle_deg(P['J_Leg_L'], P['J_Knee_L'], P['J_Foot_L'])),
        'knee_bend_R_deg': series_stats(angle_deg(P['J_Leg_R'], P['J_Knee_R'], P['J_Foot_R'])),
        'shoulder_raise_L_deg': series_stats(angle_deg(P['J_Elbow_L'], P['J_Shoulder_L'], P['J_Hips'])),
        'shoulder_raise_R_deg': series_stats(angle_deg(P['J_Elbow_R'], P['J_Shoulder_R'], P['J_Hips'])),
        'hip_flex_L_deg': series_stats(angle_deg(P['J_Knee_L'], P['J_Leg_L'], P['J_Neck'])),
        'hip_flex_R_deg': series_stats(angle_deg(P['J_Knee_R'], P['J_Leg_R'], P['J_Neck'])),
        'spine_inclination_deg': series_stats(incl),
        'head_above_hips_cm': series_stats(head_above_hips),
        'foot_above_hips_cm': series_stats(foot_above_hips),
        'reach_wrist_L_cm': series_stats(np.linalg.norm(P['J_Wrist_L'] - P['J_Hips'], axis=1)),
        'reach_wrist_R_cm': series_stats(np.linalg.norm(P['J_Wrist_R'] - P['J_Hips'], axis=1)),
        'reach_foot_L_cm': series_stats(np.linalg.norm(P['J_Foot_L'] - P['J_Hips'], axis=1)),
        'reach_foot_R_cm': series_stats(np.linalg.norm(P['J_Foot_R'] - P['J_Hips'], axis=1)),
    }
    if fk['ch_yaw'] is not None:
        yaw = np.unwrap(np.radians(fk['ch_yaw']))
        m['ch_rotation_yaw_deg'] = series_stats(np.degrees(yaw))
        m['ch_rotation_yaw_total_change_deg'] = round(float(np.degrees(yaw[-1] - yaw[0])), 1)
    if fk['twin_range'] is not None:
        m['position_twin_0DAECC2D_partA_unit_range'] = fk['twin_range']
    # reaction (computed for both performers; meaningful for receiver)
    fall_onset = None
    above = np.where(incl > 45.0)[0]
    if len(above):
        fall_onset = int(above[0])
    end_incl = float(incl[-1])
    m['reaction'] = {
        'fall_onset_frame': fall_onset,
        'fall_onset_s': round(fall_onset / FPS, 2) if fall_onset is not None else None,
        'max_inclination_deg': round(float(incl.max()), 1),
        'max_inclination_frame': int(incl.argmax()),
        'end_inclination_deg': round(end_incl, 1),
        'end_state': 'upright' if end_incl < 30 else ('bent' if end_incl < 60 else 'down'),
        'sell_duration_frames': (n - fall_onset) if fall_onset is not None else None,
        'sell_duration_s': round((n - fall_onset) / FPS, 2) if fall_onset is not None else None,
    }
    # facing yaw per frame: toe-mid minus foot-mid, XZ plane;
    # 0 deg = rest facing (-Z in file coords). Meaningful while
    # standing; noisy while airborne/lying.
    toe_mid = (P['J_Toe_L'] + P['J_Toe_R']) / 2.0
    foot_mid = (P['J_Foot_L'] + P['J_Foot_R']) / 2.0
    fdir = toe_mid - foot_mid
    facing_yaw = np.degrees(np.arctan2(fdir[:, 0], -fdir[:, 2]))
    m['facing_yaw_deg'] = series_stats(np.unwrap(np.radians(facing_yaw)) * 180.0 / np.pi)
    # sampled keyframes: 0/25/50/75/100% (+ fall onset + max incl)
    fracs = [0.0, 0.25, 0.5, 0.75, 1.0]
    kf_frames = sorted(set([int(round(f * (n - 1))) for f in fracs] +
                           ([fall_onset] if fall_onset is not None else []) +
                           [int(incl.argmax())]))
    kfs = []
    for f in kf_frames:
        joints = {name: [round(float(v), 1) for v in P[name][f]]
                  for name, _ in CHAIN}
        kfs.append({'frame': f, 't_s': round(f / FPS, 2),
                    'spine_inclination_deg': round(float(incl[f]), 1),
                    'facing_yaw_deg': round(float(facing_yaw[f]), 1),
                    'joints_cm': joints})
    m['keyframes'] = kfs
    m['key_counts'] = fk['key_counts']
    m['_facing_yaw_series'] = facing_yaw  # stripped before write
    return m

def parse_event_bins(param_dir, frames):
    """Parse sibling 0006/0007/0008 (u16-pair event tables) + 0001/0002 raw."""
    out = {}
    for fn in ('0001.bin', '0002.bin', '0006.bin', '0007.bin', '0008.bin'):
        p = os.path.join(param_dir, fn)
        if not os.path.exists(p):
            out[fn] = None
            continue
        data = open(p, 'rb').read()
        if fn == '0001.bin':
            out[fn] = {'bytes': len(data), 'u32_le': list(struct.unpack(f'<{len(data)//4}I', data[:len(data)//4*4]))}
        elif fn == '0002.bin':
            out[fn] = {'bytes': len(data), 'u16_le': list(struct.unpack(f'<{len(data)//2}H', data[:len(data)//2*2]))}
        else:
            nrec = len(data) // 8
            pairs = [struct.unpack_from('<HHI', data, j * 8)[:2] for j in range(nrec)]
            firsts = [a for a, b in pairs]
            out[fn] = {'bytes': len(data), 'n_records': nrec,
                       'u16_pairs': pairs,
                       'first_col_min': min(firsts) if firsts else None,
                       'first_col_max': max(firsts) if firsts else None,
                       'first_col_within_frames': (all(0 <= v < frames for v in firsts) if firsts else None)}
    return out

def main():
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument('--moves', default=None, help='comma-separated move_ids')
    ap.add_argument('--all', action='store_true')
    args = ap.parse_args()
    prim = json.load(open(os.path.join(WORK, 'primaries.json')))
    m5 = json.load(open(os.path.join(WORK, 'motion_match_v5.json')))
    lookup = m5['path_lookup']
    inv = json.load(open(os.path.join(WORK, 'clip_inventory.json')))
    inv_by_key = {(r['category'], r['hexid'], int(r['variant']), int(r['role'])): r for r in inv}
    todo = [m for m, v in prim.items() if v['primary']] if args.all else \
           [m.strip() for m in (args.moves or '').split(',') if m.strip()]
    os.makedirs(os.path.join(WORK, 'fk'), exist_ok=True)
    for mid in todo:
        p = prim[mid]
        cat, hx = p['primary'].split('/')
        var = str(p['primary_variant'])
        rec = {'move_id': mid, 'motion': p['primary'], 'motion_name': p['primary_name'],
               'variant': var, 'performers': {}}
        for role, label in ((0, 'attacker'), (1, 'receiver')):
            fname = f"{var.zfill(4)}{str(role).zfill(4)}.yanm"
            rel = lookup.get(f"{cat}|{hx}|{fname}")
            if not rel:
                rec['performers'][label] = {'error': f'no path for {fname}'}
                continue
            full = os.path.join(PAC, rel)
            fk = fk_clip(full)
            m = clip_metrics(fk, role)
            row = inv_by_key.get((cat, hx, int(var), role))
            events = None
            if row:
                events = parse_event_bins(os.path.dirname(row['param_path']), fk['frames'])
            rec['performers'][label] = {
                'yanm_file': fname, 'path': rel, 'take': row['take'] if row else None,
                'param_dir': os.path.dirname(row['param_path']) if row else None,
                'event_tables': events, **m}
        # pair summary
        a, r = rec['performers'].get('attacker', {}), rec['performers'].get('receiver', {})
        if 'frames' in a and 'frames' in r:
            equal = a['frames'] == r['frames']
            # shared event-table first-column values (candidate sync/impact frames)
            shared_events = {}
            for fn in ('0006.bin', '0007.bin', '0008.bin'):
                ea = (a.get('event_tables') or {}).get(fn)
                eb = (r.get('event_tables') or {}).get(fn)
                if ea and eb and ea.get('u16_pairs') is not None and eb.get('u16_pairs') is not None:
                    fa = {x[0]: x[1] for x in ea['u16_pairs']}
                    fb = {x[0]: x[1] for x in eb['u16_pairs']}
                    common = sorted(set(fa) & set(fb))
                    if common:
                        shared_events[fn] = [{'frame': f, 'attacker_code': fa[f],
                                              'receiver_code': fb[f]} for f in common]
            # facing difference at shared fractions (frame-aligned iff equal length)
            facing = []
            for frac in (0.0, 0.25, 0.5, 0.75, 1.0):
                fa_i = int(round(frac * (a['frames'] - 1)))
                fr_i = int(round(frac * (r['frames'] - 1)))
                ya = a['_facing_yaw_series'][fa_i]
                yr = r['_facing_yaw_series'][fr_i]
                d = (ya - yr + 180.0) % 360.0 - 180.0
                facing.append({'fraction': frac, 'attacker_frame': fa_i,
                               'receiver_frame': fr_i,
                               'attacker_yaw_deg': round(float(ya), 1),
                               'receiver_yaw_deg': round(float(yr), 1),
                               'facing_difference_deg': round(float(d), 1)})
            rec['pair'] = {'attacker_frames': a['frames'], 'receiver_frames': r['frames'],
                           'frame_count_diff': a['frames'] - r['frames'],
                           'sync_note': ('equal-length clips; frame-aligned by index '
                                         '(assumed -- no shared event marker decoded).'
                                         if equal else
                                         'attacker and receiver clips are not equal-length; '
                                         'sync offset unknown (no shared event marker decoded).'),
                           'shared_event_frames': shared_events,
                           'facing_at_fractions': facing}
        for label in ('attacker', 'receiver'):
            rec['performers'][label].pop('_facing_yaw_series', None)
        json.dump(rec, open(os.path.join(WORK, 'fk', f'{mid}.json'), 'w'), indent=1)
        print(mid, '->', a.get('frames'), '/', r.get('frames'), 'frames',
              '| incl max A/R:',
              a.get('spine_inclination_deg', {}).get('max'),
              r.get('spine_inclination_deg', {}).get('max'))

if __name__ == '__main__':
    main()
