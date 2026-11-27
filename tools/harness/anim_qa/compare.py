#!/usr/bin/env python3
"""Fair before/after table for P1 on STANDING states only (idle/walk/block/attack, not ragdoll).
Usage: compare.py RUN_A RUN_B"""
import json, sys, math
def stats(run):
    S = json.load(open(run + '/samples.json'))['S']; p = [r['f'][0] for r in S if r['f']]
    st = [f for f in p if f['st'] in ('idle', 'walk', 'block', 'attack') and not f.get('rag') and f.get('fL')]
    pops = sum(1 for f in st if (f.get('pop') or 0) > 35)
    lo = [min(f['fL'][1], f['fR'][1]) - (f.get('zy') or 0) - 0.0 for f in st]  # relative to the surface he stands on (ring / apron / floor)
    sink = sum(1 for v in lo if v < 0.03); flt = sum(1 for v in lo if v > 0.16)
    head = sorted(f['head'][1] - (f.get('zy') or 0) for f in st if f.get('head'))
    slide = 0; loco = 0
    for a, b in zip(p, p[1:]):
        if b['st'] not in ('walk', 'idle') or b.get('rag') or not a.get('fL') or not b.get('fL'): continue
        if math.hypot(b['x'] - a['x'], b['z'] - a['z']) * 30 < 0.4: continue
        loco += 1
        k = 'fL' if b['fL'][1] < b['fR'][1] else 'fR'
        zy = b.get('zy') or 0
        if a[k][1] - zy < 0.12 and b[k][1] - zy < 0.12 and math.hypot(b[k][0] - a[k][0], b[k][2] - a[k][2]) * 30 > 0.75: slide += 1
    chop = sum(1 for f in p if (f.get('k26') or '').startswith('17926A6CD2694320') and f['st'] not in ('attack',))
    gu = [f for f in p if f['st'] == 'getup']
    return dict(standing_frames=len(st), pops_gt35=pops, feet_sinking=sink, feet_floating=flt,
                head_median=round(head[len(head)//2], 3) if head else None, loco_frames=loco, planted_foot_sliding=slide,
                chop_outside_attack=chop, getup_frames=len(gu), getup_2k26=sum(1 for f in gu if (f.get('afx') or '').startswith('getup:')))
A, B = stats(sys.argv[1]), stats(sys.argv[2])
print('%-24s %12s %12s' % ('metric (P1, standing)', 'before', 'after'))
for k in A: print('%-24s %12s %12s' % (k, A[k], B[k]))
