#!/usr/bin/env python3
"""Test the SAME-SUB bracket pairs the resolver missed (item 7 follow-up):
Remigiri a050<->b050, Rainmaker 5 a001<->b001, Raintrigger 2 a001<->b001.
The resolver paired longest-to-longest across subs; these pairs share the
same sub number AND frame count. Same FK checks as fk-batch.py."""
import json, sys
sys.path.insert(0, '/home/hatch/workspace/bannon-fix-rigs-wiring/tools')
import numpy as np
from fk_batch import load_clip, fk_world, maty, named_tracks, CHAINS, role_signals, role_score, detect_impact

PAIRS = [
    ('Remigiri', '678A0AEB2B9EE618', '07F862F38237047B'),        # 40953a050 <-> 40953b050, both 227f
    ('Rainmaker 5', '9F6EBCB6FF7083B3', '69C29ECF64B57B80'),  # 26363a001 <-> 26363b001, both 547f
    ('Raintrigger 2', 'EF29B1C70EA98072', '8F917FCF653C48A9'),  # 26364a001 <-> 26364b001, both 338f
]
out = []
for move, ah, rh in PAIRS:
    att, rec = load_clip(ah), load_clip(rh)
    a_sig, r_sig = role_signals(att), role_signals(rec)
    imp = detect_impact(att, rec, True)
    s = imp['signals']
    # f0 join check (same as fk-batch.py v2)
    att_root0, _, _ = fk_world(att, ['J_Root'])
    rec_hips0, _, _ = fk_world(rec, CHAINS['hips'])
    att_named = named_tracks(att)
    if 'J_Opponent' in att_named:
        op_pos0, op_rot0, _ = fk_world(att, CHAINS['opp'])
        jh = op_pos0[0] + op_rot0[0] @ rec_hips0[0]
        f0_h = (maty(att) - jh[1]) / 100.0
        f0_d = float(np.linalg.norm(op_pos0[0][[0, 2]] - att_root0[0][[0, 2]])) / 100.0
        f0_join = 'via-opponent'
    else:
        rec_root0, _, _ = fk_world(rec, ['J_Root'])
        f0_h = (maty(rec) - rec_hips0[0][1]) / 100.0
        f0_d = float(np.linalg.norm(rec_root0[0][[0, 2]] - att_root0[0][[0, 2]])) / 100.0
        f0_join = 'shared-origin'
    pose = ('standing' if 0.8 <= f0_h <= 1.25 else 'lying' if 0.05 <= f0_h <= 0.35 else 'FLOATING/OFF-MAT')
    f0_ok = pose in ('standing', 'lying') and 0.5 <= f0_d <= 3.5
    react = s.get('receiverHipsDropFrame') - imp['frame'] if (s.get('receiverHipsDropFrame') is not None and imp['frame'] is not None) else None
    score = 2 + 1 + (1 if f0_ok else 0) + (1 if (s.get('minDistCm') or 999) < 60 else 0) + (1 if (react is not None and -5 <= react <= 30) else 0)
    verdict = 'VERIFIED' if score >= 5 and f0_join == 'via-opponent' else 'PLAUSIBLE' if score >= 3 else 'UNVERIFIED' if score >= 1 else 'CONFLICT'
    rec_out = {'move': move, 'attacker_hash': ah, 'receiver_hash': rh,
               'attacker_frames': att['frames'], 'receiver_frames': rec['frames'],
               'frames_equal': att['frames'] == rec['frames'],
               'role': {'attacker_score': round(role_score(a_sig), 2), 'receiver_score': round(role_score(r_sig), 2),
                        'attacker_end_m': a_sig['hips_end_m'], 'receiver_end_m': r_sig['hips_end_m']},
               'impact': {'frame': imp['frame'], 'confidence': imp['confidence'], 'clear': imp['clear'],
                          'method': imp['method'], 'flag': imp['flag'],
                          'minDistCm': s.get('minDistCm'), 'minDistFrame': s.get('minDistFrame'),
                          'join': s.get('join'), 'distSharp': s.get('distSharp'),
                          'receiverHipsDropFrame': s.get('receiverHipsDropFrame')},
               'pairing': {'f0_join': f0_join, 'f0_start_pose': pose,
                           'f0_joined_hips_height_m': round(float(f0_h), 2),
                           'f0_joined_root_dist_m': round(float(f0_d), 2),
                           'f0_start_ok': bool(f0_ok), 'reaction_gap_frames': react,
                           'verdict': verdict, 'score': f'{score}/6'}}
    out.append(rec_out)
    print(f"{move}: {ah[:8]}({att['frames']}f) <-> {rh[:8]}({rec['frames']}f) "
          f"impact f={imp['frame']} ({imp['confidence']}, clear={imp['clear']}) "
          f"f0={pose} {f0_h:.2f}m/{f0_d:.2f}m react={react} -> {verdict} {score}/6")

json.dump(out, open('/home/hatch/workspace/bannon-fix-rigs-wiring/results/same-sub-pairs.json', 'w'), indent=1)
print('wrote results/same-sub-pairs.json')
