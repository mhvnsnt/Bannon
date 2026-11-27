#!/usr/bin/env python3
"""Round-2 regression checks (ANIMFIX v1.1). Usage: check_animfix_r2.py RUN_DIR RUN_LOG
Exit 0 only if every check passes. Thresholds are the measured round-2 targets."""
import json, sys, re, subprocess, os
run, log = sys.argv[1], sys.argv[2]
d = json.load(open(run + '/samples.json')); S = [s for s in d['S'] if len(s['f']) >= 2]; M = d['marks']
def mk(fr):
    n = None
    for m in M:
        if m['fr'] <= fr: n = m['name']
    return n
P = [s['f'][0] for s in S]; V = [s['f'][1] for s in S]; res = []
def chk(n, ok, det): res.append((n, ok, det))
np_ = sum(1 for f in P if (f.get('pop') or 0) > 35 and not f.get('rag'))
chk('r2_1_no_standing_pops_P1', np_ <= 2, '%d frames >35 deg outside ragdoll' % np_)
bd = [b.get('pop') or 0 for a, b in zip(P, P[1:]) if (a.get('afx') or '').split(':')[0] != (b.get('afx') or '').split(':')[0]]
chk('r2_2_clip_boundary_pop_max_lt_60', max(bd or [0]) < 60, 'max %.1f deg over %d boundary frames' % (max(bd or [0]), len(bd)))
vi = sum(1 for f in V if (f.get('pop') or 0) > 35 and f['st'] == 'idle')
chk('r2_3_mixamo_idle_pops_le_60', vi <= 60, '%d Viper idle frames >35 deg' % vi)
vm = max((f.get('pop') or 0) for f in V)
chk('r2_4_mixamo_pop_max_lt_60', vm < 60, 'max %.1f deg' % vm)
kd = [s['f'][0] for s in S if (mk(s['fr']) or '').startswith('knockdown')]
chk('r2_5_knockdown_stays_in_ring', bool(kd) and all(f.get('zone') == 'RING' for f in kd), '%d/%d knockdown frames in RING' % (sum(1 for f in kd if f.get('zone') == 'RING'), len(kd)))
txt = open(log).read(); bb = []
for line in txt.splitlines():
    if line.startswith('PROPBB'):
        try: bb += [p for p in json.loads(line.split(' ', 2)[2]) if isinstance(p, dict) and p.get('rest')]
        except Exception: pass
flat = [p for p in bb if p['minY'] < 0.06 and p['maxY'] - p['minY'] < 0.35]
chk('r2_6_dropped_jacket_flat_on_mat', bool(bb) and len(flat) == len(bb), ' '.join('min %.2f max %.2f' % (p['minY'], p['maxY']) for p in bb) or 'no resting prop logged')
for n, ok, det in res: print(('PASS ' if ok else 'FAIL ') + n + ' :: ' + det)
sys.exit(0 if all(ok for _, ok, _ in res) else 1)
