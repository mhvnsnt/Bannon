#!/usr/bin/env python3
"""FK batch for Bannon fix items 4, 5, 7 — all from real decoded clip data.

Item 4 (FK roles): per clip, FK signals — hips lift, inversion (head below
  hips), feet-off-mat, root travel. The clip with the lifted/inverted figure
  is the receiver; the grounded driver is the attacker. Compared against the
  resolver's current assignment (adef-slot-0 / bracket-stem).
Item 5 (impact frames): faithful port of clip-resolver.mjs detectImpactFrame
  — segment cuts, first foot contact, attacker->receiver distance minimum
  (via-J_Opponent or shared-origin join), receiver hips-drop onset.
Item 7 (pairing verification): bracket-stem match, frame-count equality,
  shared-origin f0 anchor distance (receiver hips at f0 vs attacker
  J_Opponent at f0), reaction timing (receiver hips-drop vs impact frame).

Clip-space FK mirrors resolver fkWorld: local = rest + t_clip, R = q_clip
(absolute local), composed down the chain. Rest translations from
skeleton_ref_26.json. 60 fps, cm, +Y down, mat at Y = matY.
"""
import json, math, os, sys
import numpy as np

WS = '/home/hatch/workspace'
RAW = os.path.join(WS, 'bannon-modded-move-packs/decoded/raw')
SKEL = json.load(open(os.path.join(WS, 'bannon-modded-move-packs/tools/skeleton_ref_26.json')))
REST = {n: np.array(b['transform'][:3], dtype=float) for n, b in SKEL.items()}
PARENT = {n: b['parent'] for n, b in SKEL.items()}

def fnv(s):
    h = 0xcbf29ce484222325
    for c in s.encode():
        h = ((h ^ c) * 0x100000001b3) & 0xffffffffffffffff
    return format(h, '016X')

NAMES = {fnv(n): n for n in SKEL}
CHAINS = {
    'hips': ['J_Root', 'J_Hips'],
    'chest': ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest'],
    'footL': ['J_Root', 'J_Hips', 'J_Leg_L', 'J_Knee_L', 'J_Foot_L'],
    'footR': ['J_Root', 'J_Hips', 'J_Leg_R', 'J_Knee_R', 'J_Foot_R'],
    'head': ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head'],
    'opp': ['J_Root', 'J_Opponent'],
}

_cache = {}
def load_clip(h):
    if h not in _cache:
        _cache[h] = json.load(open(os.path.join(RAW, h + '.json')))
    return _cache[h]

def quat_mat(q):
    w, x, y, z = q
    return np.array([[1-2*(y*y+z*z), 2*(x*y-w*z), 2*(x*z+w*y)],
                     [2*(x*y+w*z), 1-2*(x*x+z*z), 2*(y*z-w*x)],
                     [2*(x*z-w*y), 2*(y*z+w*x), 1-2*(x*x+y*y)]])

_named_cache = {}
def named_tracks(clip):
    key = clip['clip_hash']
    if key in _named_cache:
        return _named_cache[key]
    named = {}
    for b in clip['bones']:
        n = NAMES.get(b['hash'])
        if not n:
            continue
        t = b.get('t') or []
        q = b.get('q') or []
        # carry-forward for None translations (k26 masking rule)
        tt, last = [], None
        for v in t:
            last = v if v is not None else last
            tt.append(last)
        first = next((v for v in tt if v is not None), [0.0, 0.0, 0.0])
        tt = [np.array(v if v is not None else first, dtype=float) for v in tt]
        qq = [quat_mat(v) for v in q]
        named[n] = (tt, qq)
    _named_cache[key] = named
    return named

def fk_world(clip, chain):
    """World positions (clip space, cm) of the chain tip, per frame.
    Vectorised over frames: pos (F,3), rot (F,3,3)."""
    named = named_tracks(clip)
    F = clip['frames']
    pos = np.zeros((F, 3))
    rot = np.tile(np.eye(3), (F, 1, 1))
    missing = []
    for name in chain:
        if name not in named:
            missing.append(name)
            continue
        tt, qq = named[name]
        r = REST.get(name, np.zeros(3))
        tarr = np.array(tt)  # (F,3)
        qarr = np.array(qq)  # (F,3,3)
        local = r + tarr
        pos += np.einsum('fij,fj->fi', rot, local)
        rot = np.matmul(rot, qarr)
    return pos, rot, missing

def maty(clip):
    named = named_tracks(clip)
    if 'J_Root' not in named:
        return 0.0
    tt, _ = named['J_Root']
    tail = sorted(t[1] for t in tt[int(len(tt) * 0.75):])
    return tail[len(tail) // 2]

def segment_cuts(clip):
    named = named_tracks(clip)
    if 'J_Root' not in named:
        return []
    tt, _ = named['J_Root']
    return [f for f in range(1, len(tt)) if abs(tt[f][1] - tt[f-1][1]) > 40]

def role_signals(clip):
    """FK role signals for one clip. Returns dict of measured quantities."""
    F = clip['frames']
    my = maty(clip)
    hips, _, _ = fk_world(clip, CHAINS['hips'])
    head, _, _ = fk_world(clip, CHAINS['head'])
    footL, _, _ = fk_world(clip, CHAINS['footL'])
    footR, _, _ = fk_world(clip, CHAINS['footR'])
    root, _, _ = fk_world(clip, ['J_Root'])
    hips_h = (my - hips[:, 1]) / 100.0        # metres above mat
    head_h = (my - head[:, 1]) / 100.0
    feet_h = np.minimum((my - footL[:, 1]) / 100.0, (my - footR[:, 1]) / 100.0)
    inverted = head[:, 1] > hips[:, 1]         # clip +Y is down: head below hips
    root_xz = root[:, [0, 2]]
    travel = float(np.sum(np.hypot(np.diff(root_xz[:, 0]), np.diff(root_xz[:, 1])))) / 100.0
    tail = slice(int(F * 0.9), F)
    return {
        'frames': F, 'matY_cm': round(my, 1),
        'hips_max_m': round(float(hips_h.max()), 2),
        'hips_mean_m': round(float(hips_h.mean()), 2),
        'hips_end_m': round(float(hips_h[tail].mean()), 2),
        'hips_start_m': round(float(hips_h[:max(1, F // 10)].mean()), 2),
        'hips_frac_over_150cm': round(float((hips_h > 1.5).mean()), 3),
        'hips_frac_under_30cm': round(float((hips_h < 0.3).mean()), 3),
        'inverted_frac': round(float(inverted.mean()), 3),
        'feet_frac_off_mat_30cm': round(float((feet_h > 0.3).mean()), 3),
        'root_travel_m': round(travel, 2),
    }

def role_score(s):
    # Receiver-like: lifted high and/or inverted and/or feet off the mat.
    return s['hips_max_m'] + 2.0 * s['inverted_frac'] + s['feet_frac_off_mat_30cm']

def detect_impact(att, recv, stem_matched, maty_override=None):
    """Port of clip-resolver.mjs detectImpactFrame. Returns dict."""
    F = att['frames']
    my = maty_override if maty_override is not None else maty(att)
    cuts = segment_cuts(att)
    landing = cuts[-1] if cuts else 0
    footL, _, _ = fk_world(att, CHAINS['footL'])
    footR, _, _ = fk_world(att, CHAINS['footR'])
    hips, _, _ = fk_world(att, CHAINS['hips'])
    chest, _, _ = fk_world(att, CHAINS['chest'])
    min_foot = np.minimum((my - footL[:, 1]) / 100.0, (my - footR[:, 1]) / 100.0) * 100.0  # cm
    foot_first, foot_first_cm, foot_abs_min, foot_abs_frame = None, None, math.inf, landing
    for f in range(landing, F):
        cm = min_foot[f]
        if cm < foot_abs_min:
            foot_abs_min, foot_abs_frame = cm, f
        if foot_first is None and cm < 15:
            foot_first, foot_first_cm = f, cm
    foot_max_before = float(np.max(min_foot[:foot_first])) if foot_first else 0.0
    foot_sharp = foot_first is not None and foot_max_before > 100
    sig = {'matY_cm': round(my, 1), 'segmentCuts': cuts, 'landingSegmentStart': landing,
           'footHeightFirstContactFrame': foot_first,
           'footHeightFirstContactCm': round(foot_first_cm, 1) if foot_first_cm is not None else None,
           'footHeightAbsMinFrame': foot_abs_frame, 'footHeightAbsMinCm': round(float(foot_abs_min), 1),
           'footHeightMaxBeforeCm': round(foot_max_before, 1), 'footHeightSharp': bool(foot_sharp),
           'minDistCm': None, 'minDistFrame': None, 'minDistPair': None, 'distSharp': False,
           'receiverHipsDropFrame': None, 'receiverHipsDropCmPerFrame': None, 'join': 'none'}
    if recv is not None:
        rF = recv['frames']
        idx = lambda f: min(f, rF - 1)
        rhips, _, _ = fk_world(recv, CHAINS['hips'])
        rchest, _, _ = fk_world(recv, CHAINS['chest'])
        named_att = named_tracks(att)
        if 'J_Opponent' not in named_att:
            join = 'shared-origin-assumed'
            rw_hips = np.array([rhips[idx(f)] for f in range(F)])
            rw_chest = np.array([rchest[idx(f)] for f in range(F)])
        else:
            join = 'via-opponent'
            opp_pos, opp_rot, _ = fk_world(att, CHAINS['opp'])
            rw_hips = np.array([opp_pos[f] + opp_rot[f] @ rhips[idx(f)] for f in range(F)])
            rw_chest = np.array([opp_pos[f] + opp_rot[f] @ rchest[idx(f)] for f in range(F)])
        sig['join'] = join
        att_parts = {'footL': footL, 'footR': footR, 'hips': hips, 'chest': chest}
        recv_parts = {'hips': rw_hips, 'chest': rw_chest}
        per_frame_min = np.full(F, np.inf)
        best, best_f, best_pair = math.inf, None, None
        for ak, ap in att_parts.items():
            for rk, rp in recv_parts.items():
                d = np.linalg.norm(ap - rp, axis=1)
                per_frame_min = np.minimum(per_frame_min, d)
                f = int(np.argmin(d))
                if d[f] < best:
                    best, best_f, best_pair = float(d[f]), f, f'{ak}->receiver {rk}'
        sig['minDistCm'] = round(best, 1)
        sig['minDistFrame'] = best_f
        sig['minDistPair'] = best_pair
        lo = per_frame_min[max(0, best_f - 40)]
        hi = per_frame_min[min(F - 1, best_f + 40)]
        sig['distSharp'] = bool(best < 0.6 * min(lo, hi))
        # Landing-segment-restricted distance minimum: a minimum BEFORE the
        # last cut is the grapple/lift, not the slam (Kyle Fletcher: 4.4 cm
        # chest-to-chest at f20 is the pickup; the slam lands at f89-90).
        land_min = per_frame_min[landing:]
        land_i = int(np.argmin(land_min))
        sig['minDistLandingCm'] = round(float(land_min[land_i]), 1)
        sig['minDistLandingFrame'] = landing + land_i
        # receiver hips-drop onset (steepest single-frame drop, cm/frame)
        rh = (my - rw_hips[:, 1]) / 100.0 * 100.0  # height above mat, cm
        dH = np.diff(rh)
        worst_i = int(np.argmin(dH))
        sig['receiverHipsDropFrame'] = worst_i
        sig['receiverHipsDropCmPerFrame'] = round(float(dH[worst_i]), 1)
        # keep world hips for the pairing check
        sig['_recv_world_hips'] = rw_hips
    # CLEAR (medium) needs all of: stem-matched pair, sharp V, a real
    # via-opponent join (a shared-origin minimum is an assumed alignment,
    # not measured contact), the minimum inside/after the landing segment
    # (a pre-cut minimum is the lift/clinch), and under 60 cm.
    if recv is not None and stem_matched and sig['distSharp'] and sig.get('join') == 'via-opponent' \
            and sig['minDistFrame'] is not None and sig['minDistFrame'] >= landing \
            and sig['minDistCm'] is not None and sig['minDistCm'] < 60:
        return {'frame': sig['minDistFrame'], 'confidence': 'medium', 'clear': True, 'flag': None,
                'method': 'minimum over all attacker-body -> receiver-body FK distances, '
                          f"{sig['join']} join, true slot-matched pair; sharp V in the distance curve, "
                          'minimum inside the landing segment',
                'signals': sig}
    if foot_sharp:
        return {'frame': foot_first, 'confidence': 'low', 'clear': False,
                'flag': 'NO CLEAR IMPACT FRAME: first foot contact is the best estimate, but '
                        + ('the receiver distance minimum disagrees or never reaches contact range (<20 cm).'
                           if recv is not None else 'no paired receiver clip exists to confirm contact.'),
                'method': 'first attacker foot contact with mat level in the post-cut landing segment',
                'signals': sig}
    if recv is not None and sig.get('receiverHipsDropFrame') is not None and foot_first is not None \
            and abs(sig['receiverHipsDropFrame'] - foot_first) <= 5:
        # Corroborated slam: the receiver's hips plummet the same frame the
        # attacker's foot first reaches the mat (Kyle Fletcher: f89/f90).
        # Not "clear" — the distance never reaches contact range — but two
        # independent signals agree on the frame.
        return {'frame': foot_first, 'confidence': 'low', 'clear': False,
                'flag': 'NO CLEAR IMPACT FRAME: no contact-range distance minimum, but the receiver '
                        f"hips-drop onset (f{sig['receiverHipsDropFrame']}) and first foot contact "
                        f'(f{foot_first}) agree within 5 frames — best estimate, not verified contact.',
                'method': 'first foot contact corroborated by receiver hips-drop onset',
                'signals': sig}
    if recv is not None and sig.get('minDistLandingFrame') is not None:
        return {'frame': sig['minDistLandingFrame'], 'confidence': 'low', 'clear': False,
                'flag': 'NO CLEAR IMPACT FRAME: distance minimum sits on a flat plateau (no V-shaped dip) '
                        'and never reaches contact range (<20 cm).',
                'method': 'attacker-body -> receiver-body closest approach in the landing segment (plateau, not an event)',
                'signals': sig}
    return {'frame': None, 'confidence': 'none', 'clear': False,
            'flag': 'NO IMPACT FRAME: no paired receiver clip and no sharp foot-height signal.',
            'method': 'none — no signal', 'signals': sig}

def main():
    resolver = json.load(open(os.path.join(WS, 'bannon-models-perfected/wiring/resolver-data.json')))
    clips_idx = json.load(open(os.path.join(WS, 'bannon-models-fighting/clips.json')))
    clip_meta = {c['hash']: c for c in clips_idx['clips']}
    adef = json.load(open(os.path.join(WS, 'bannon-modded-move-packs/adef-clip-map.json')))
    recorded_impact = resolver['impact']
    rows = []
    for m in resolver['moves']:
        if m['status'] != 'decoded':
            continue
        mid, mname = m['id'], m['move_name']
        att = load_clip(m['attacker_hash'])
        recv = load_clip(m['receiver_hash']) if m.get('receiver_hash') else None
        # --- item 4: FK roles ---
        att_sig = role_signals(att)
        recv_sig = role_signals(recv) if recv else None
        att_score, recv_score = role_score(att_sig), (role_score(recv_sig) if recv_sig else None)
        if recv is None:
            # single clip: is it attacker-like (grounded, ends up) or receiver-like?
            verdict = 'SINGLE-CLIP-ATTACKER-LIKE' if att_score < 2.0 and att_sig['hips_end_m'] > 0.8 else 'SINGLE-CLIP-FLAG'
            role_note = f"no receiver clip; attacker clip scores {att_score:.2f}, ends at hips {att_sig['hips_end_m']} m"
        else:
            # End-state test FIRST: a diver's lift score beats a downed
            # receiver's, so lift alone misreads dive moves (CDG2: attacker
            # hips 2.76 m, receiver down 89% of frames). The receiver is the
            # figure that ENDS DOWN while the attacker ENDS UP.
            att_down_end = att_sig['hips_end_m'] < 0.4
            rec_down_end = recv_sig['hips_end_m'] < 0.4
            att_up_end = att_sig['hips_end_m'] > 0.8
            rec_up_end = recv_sig['hips_end_m'] > 0.8
            gap = recv_score - att_score
            if rec_down_end and att_up_end:
                verdict = 'AGREE'
                role_note = (f"receiver ends down (hips {recv_sig['hips_end_m']} m), attacker ends up "
                             f"({att_sig['hips_end_m']} m) — assignment matches FK")
            elif att_down_end and rec_up_end:
                verdict = 'DISAGREE-FLIPPED'
                role_note = (f"ATTACKER clip ends down (hips {att_sig['hips_end_m']} m), receiver clip ends up "
                             f"({recv_sig['hips_end_m']} m) — FK says the roles are swapped")
            elif gap > 0.5:
                verdict = 'AGREE'
                role_note = f"receiver clip scores higher ({recv_score:.2f} vs attacker {att_score:.2f}) — lifted/inverted receiver"
            elif gap < -0.5:
                verdict = 'DISAGREE-FLIPPED'
                role_note = f"ATTACKER clip scores higher ({att_score:.2f} vs receiver {recv_score:.2f}) — attacker clip is the lifted/inverted figure"
            else:
                verdict = 'INCONCLUSIVE'
                role_note = f"scores within 0.5 ({att_score:.2f} vs {recv_score:.2f}) and neither ends down — both figures stay upright/grounded, FK cannot tell them apart"
        # --- item 5: impact frames ---
        stem = (m.get('receiver_basis') == 'bracket-stem-match')
        # clips.json matY for the attacker clip (authoritative per-clip value)
        ameta = clip_meta.get(m['attacker_hash'], {})
        imp = detect_impact(att, recv, stem,
                            maty_override=(ameta.get('matY_cm') if isinstance(ameta.get('matY_cm'), (int, float)) and ameta.get('matY_cm') else None))
        sig = imp['signals']
        sig.pop('_recv_world_hips', None)
        # --- item 7: pairing verification ---
        pair = {'receiver_basis': m.get('receiver_basis'), 'stem_matched': stem,
                'attacker_frames': att['frames'],
                'receiver_frames': recv['frames'] if recv else None,
                'frames_equal': (recv is not None and recv['frames'] == att['frames']),
                'frames_diff': (recv['frames'] - att['frames']) if recv else None,
                'f0_join': None, 'f0_joined_hips_height_m': None, 'f0_joined_root_dist_m': None,
                'f0_start_ok': None, 'reaction_gap_frames': None, 'verdict': None, 'evidence': []}
        if recv is not None:
            # f0 join check (corrected): the J_Opponent anchor is a GROUND
            # point — the receiver's ROOT goes there, not his hips (hips sit
            # ~1 m above it on a standing figure). So join the receiver via
            # the attacker's J_Opponent at f0 and ask: does he start standing
            # on the mat (hips 0.8-1.25 m), at a sane distance from the
            # attacker (root 0.5-3.5 m)? Shared-origin pairs use the
            # receiver's own frame instead.
            att_root0, _, _ = fk_world(att, ['J_Root'])
            rec_root0, _, _ = fk_world(recv, ['J_Root'])
            rec_hips0, _, _ = fk_world(recv, CHAINS['hips'])
            att_named = named_tracks(att)
            if 'J_Opponent' in att_named:
                op_pos0, op_rot0, _ = fk_world(att, CHAINS['opp'])
                joined_hips0 = op_pos0[0] + op_rot0[0] @ rec_hips0[0]
                f0_h = (maty(att) - joined_hips0[1]) / 100.0
                f0_d = float(np.linalg.norm(op_pos0[0][[0, 2]] - att_root0[0][[0, 2]])) / 100.0
                f0_join = 'via-opponent'
            else:
                f0_h = (maty(recv) - rec_hips0[0][1]) / 100.0
                f0_d = float(np.linalg.norm(rec_root0[0][[0, 2]] - att_root0[0][[0, 2]])) / 100.0
                f0_join = 'shared-origin'
            pair['f0_join'] = f0_join
            pair['f0_joined_hips_height_m'] = round(float(f0_h), 2)
            pair['f0_joined_root_dist_m'] = round(float(f0_d), 2)
            # A sane start is standing (hips 0.8-1.25 m) OR already lying
            # (0.05-0.35 m — the shooting-star victim is down at f0, which is
            # correct for a dive; for a strike it would be suspect, so the
            # start pose is recorded, not just pass/fail). Floating (hips
            # 2.52 m, Remigiri) or point-blank (0.34 m, Helluva) is not sane.
            pair['f0_start_pose'] = ('standing' if 0.8 <= f0_h <= 1.25 else
                                     'lying' if 0.05 <= f0_h <= 0.35 else 'FLOATING/OFF-MAT')
            pair['f0_start_ok'] = bool(pair['f0_start_pose'] in ('standing', 'lying') and 0.5 <= f0_d <= 3.5)
            if imp['frame'] is not None and sig.get('receiverHipsDropFrame') is not None:
                pair['reaction_gap_frames'] = sig['receiverHipsDropFrame'] - imp['frame']
            ev = pair['evidence']
            if stem:
                ev.append('bracket-stem match (same stem, a->b)')
            else:
                ev.append('longest-to-longest pair (NOT game-verified)')
            if pair['frames_equal']:
                ev.append(f"frame counts equal ({att['frames']}f)")
            else:
                ev.append(f"frame counts differ by {pair['frames_diff']}f")
            if pair['f0_start_ok']:
                ev.append(f"f0 join OK ({f0_join}): receiver starts {pair['f0_start_pose']}, hips {f0_h:.2f} m, {f0_d:.2f} m from attacker")
            else:
                ev.append(f"f0 join ODD ({f0_join}): receiver starts {pair['f0_start_pose']}, hips {f0_h:.2f} m, {f0_d:.2f} m from attacker (expect standing 0.8-1.25 m or lying 0.05-0.35 m, 0.5-3.5 m)")
            if sig.get('minDistCm') is not None:
                ev.append(f"closest approach {sig['minDistCm']} cm at f{sig['minDistFrame']}")
                if sig['minDistCm'] < 60:
                    ev.append('closest approach under 60 cm (contact-plausible)')
            if pair['reaction_gap_frames'] is not None:
                g = pair['reaction_gap_frames']
                if -5 <= g <= 30:
                    ev.append(f"receiver hips-drop {g:+d}f from impact (reaction timing consistent)")
                else:
                    ev.append(f"receiver hips-drop {g:+d}f from impact (NOT a reaction to this impact)")
            score = 0
            if stem: score += 2
            if pair['frames_equal']: score += 1
            if pair['f0_start_ok']: score += 1
            if sig.get('minDistCm') is not None and sig['minDistCm'] < 60: score += 1
            if pair['reaction_gap_frames'] is not None and -5 <= pair['reaction_gap_frames'] <= 30: score += 1
            # VERIFIED needs the real anchor: a shared-origin pair can be
            # plausible at best, never verified.
            join_ok = (sig.get('join') == 'via-opponent')
            pair['verdict'] = ('VERIFIED' if score >= 5 and join_ok else
                               'PLAUSIBLE' if score >= 3 else
                               'UNVERIFIED' if score >= 1 else 'CONFLICT')
            pair['score'] = f'{score}/6'
        else:
            pair['verdict'] = 'NO-RECEIVER-CLIP'
            pair['evidence'] = ['no receiver clip shipped for this move']
        # cross-check vs the recorded 4 staged impacts
        recorded = recorded_impact.get(mid)
        cross = None
        if recorded:
            cross = {'recorded_frame': recorded['frame'],
                     'recomputed_frame': imp['frame'],
                     'match': recorded['frame'] == imp['frame'],
                     'recorded_clear': recorded['clear']}
        rows.append({'id': mid, 'move': mname, 'motion_id': m['motion_id'],
                     'attacker_hash': m['attacker_hash'], 'receiver_hash': m.get('receiver_hash'),
                     'receiver_basis': m.get('receiver_basis'),
                     'fk_role': {'attacker': att_sig, 'receiver': recv_sig,
                                 'attacker_score': round(att_score, 2),
                                 'receiver_score': round(recv_score, 2) if recv_score is not None else None,
                                 'verdict': verdict, 'note': role_note},
                     'impact': {'frame': imp['frame'], 'confidence': imp['confidence'],
                                'clear': imp['clear'], 'method': imp['method'],
                                'flag': imp['flag'], 'signals': sig},
                     'pairing': pair, 'cross_check_staged': cross})
        print(f"{mname}: role={verdict} impact f={imp['frame']} ({imp['confidence']}, clear={imp['clear']}) "
              f"pair={pair['verdict']}", flush=True)
    json.dump({'generated': '2026-11-22/23 bannon-fix-rigs-wiring FK batch',
               'method': 'clip-space FK, resolver fkWorld math; matY from clips.json where present',
               'moves': rows},
              open(os.path.join(WS, 'bannon-fix-rigs-wiring/results/fk-roles-impacts-pairing.json'), 'w'), indent=1)
    print('wrote results/fk-roles-impacts-pairing.json')

if __name__ == '__main__':
    main()
