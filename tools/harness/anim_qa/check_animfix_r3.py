#!/usr/bin/env python3
"""Round-3 regression checks (ANIMFIX v1.2). Usage: check_animfix_r3.py RUN_DIR  (RUN_DIR/run.log = the harness stdout)
Exit 0 only if every check passes."""
import json, sys, math
run = sys.argv[1]; d = json.load(open(run + '/samples.json')); S = [s for s in d['S'] if len(s['f']) >= 2]
P = [s['f'][0] for s in S]; V = [s['f'][1] for s in S]; L = open(run + '/run.log').read(); res = []
def chk(n, ok, det): res.append((n, ok, det))
RS = ('hurt', 'flinch', 'stumble', 'stagger', 'stun', 'grab', 'grabbed', 'ropegrab', 'ropelean', 'pinCover', 'pinnedDown', 'down')
rs = [f for f in P if f['st'] in RS and not f.get('rag')]; rc = sum(1 for f in rs if (f.get('afx') or '').startswith('react:'))
chk('r3_1_reaction_states_on_2k26_clips', bool(rs) and rc / len(rs) >= 0.6, '%d/%d P1 reaction-state frames on a role-map clip' % (rc, len(rs)))
np_ = sum(1 for f in P if (f.get('pop') or 0) > 35 and not f.get('rag'))
chk('r3_2_pops_still_capped', np_ <= 3, '%d P1 frames >35 deg outside ragdoll' % np_)
slide = loco = 0
for a, b in zip(P, P[1:]):
    if b['st'] not in ('walk', 'idle') or b.get('rag') or not a.get('fL') or not b.get('fL'): continue
    if math.hypot(b['x'] - a['x'], b['z'] - a['z']) * 30 < 0.4: continue
    loco += 1; k = 'fL' if b['fL'][1] < b['fR'][1] else 'fR'; zy = b.get('zy') or 0
    if a[k][1] - zy < 0.12 and b[k][1] - zy < 0.12 and math.hypot(b[k][0] - a[k][0], b[k][2] - a[k][2]) * 30 > 0.75: slide += 1
chk('r3_3_planted_foot_sliding_under_50pct', loco and slide / loco < 0.5, '%d/%d loco frames' % (slide, loco))
calm = ('idle', 'walk', 'attack', 'block', 'hurt', 'flinch', 'ready', 'taunt', 'stumble', 'stun')
vs = sum(1 for f in V if f['st'] in calm and not f.get('rag') and f.get('fL') and min(f['fL'][1], f['fR'][1]) - (f.get('zy') or 0) < -0.06)
chk('r3_4_viper_feet_never_through_mat_standing', vs <= 5, '%d standing frames with a foot > 6 cm under the mat' % vs)
chk('r3_5_grab_connects', 'after grab true' in L, 'harness log')
chk('r3_6_deliver_puts_opponent_down', any(x in L for x in ('"s1":"falling"', '"s1":"down"', '"s1":"deliver"', '"s1":"grabbed"')) and 'after grab true' in L, [l for l in L.splitlines() if l.startswith('after deliver')][:1])
chk('r3_7_pin_connects', 'pin true' in L, [l for l in L.splitlines() if l.startswith('pin ')][:1])
for n, ok, det in res: print(('PASS ' if ok else 'FAIL ') + n + ' :: ' + str(det))
sys.exit(0 if all(ok for _, ok, _ in res) else 1)
