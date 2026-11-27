#!/usr/bin/env python3
"""Round-4 before/after table (ANIMFIX v1.3; before = same build with ANIMFIX_R4=false). Usage: compare_r4.py RUN_BEFORE RUN_AFTER [STOP_MARK]
Counts only frames before STOP_MARK (default approach2) so both runs cover the same scripted section."""
import json, sys, math
STOP = sys.argv[3] if len(sys.argv) > 3 else 'end'
def load(run):
    d = json.load(open(run + '/samples.json')); M = d['marks']
    stop = next((m['fr'] for m in M if m['name'] == STOP), 10**9)
    def mk(fr):
        n = None
        for m in M:
            if m['fr'] <= fr: n = m['name']
        return n
    return [s for s in d['S'] if 1 < s['fr'] < stop and len(s['f']) >= 2], mk
def stats(run):
    S, mk = load(run); o = {}
    P = [s['f'][0] for s in S]; V = [s['f'][1] for s in S]
    stand = [f for f in P if f['st'] in ('idle', 'walk', 'block', 'attack') and not f.get('rag') and f.get('fL')]
    o['P1 frames'] = len(P)
    o['P1 pops>35 (all states)'] = sum(1 for f in P if (f.get('pop') or 0) > 35)
    o['P1 pops>35 (not ragdoll)'] = sum(1 for f in P if (f.get('pop') or 0) > 35 and not f.get('rag'))
    o['P1 pop max deg'] = round(max((f.get('pop') or 0) for f in P), 1)
    bd = []
    for a, b in zip(P, P[1:]):
        ka = (a.get('afx') or '').split('@')[0]; kb = (b.get('afx') or '').split('@')[0]
        if ka.split(':')[0] != kb.split(':')[0] or (not a.get('afx')) != (not b.get('afx')): bd.append(b.get('pop') or 0)
    o['P1 clip-boundary frames'] = len(bd); o['P1 clip-boundary pop max'] = round(max(bd or [0]), 1)
    lo = [min(f['fL'][1], f['fR'][1]) - (f.get('zy') or 0) for f in stand]
    o['P1 feet floating (>0.16)'] = sum(1 for v in lo if v > 0.16); o['P1 feet sinking (<0.03)'] = sum(1 for v in lo if v < 0.03)
    slide = loco = 0
    for a, b in zip(P, P[1:]):
        if b['st'] not in ('walk', 'idle') or b.get('rag') or not a.get('fL') or not b.get('fL'): continue
        if math.hypot(b['x'] - a['x'], b['z'] - a['z']) * 30 < 0.4: continue
        loco += 1; k = 'fL' if b['fL'][1] < b['fR'][1] else 'fR'; zy = b.get('zy') or 0
        if a[k][1] - zy < 0.12 and b[k][1] - zy < 0.12 and math.hypot(b[k][0] - a[k][0], b[k][2] - a[k][2]) * 30 > 0.75: slide += 1
    o['P1 planted-foot sliding'] = '%d/%d' % (slide, loco)
    kd = [(s['f'][0], mk(s['fr'])) for s in S if (mk(s['fr']) or '').startswith('knockdown')]
    o['P1 knockdown frames in RING'] = '%d/%d' % (sum(1 for f, _ in kd if f.get('zone') == 'RING'), len(kd))
    o['P1 getup on 2K26 clip'] = '%d/%d' % (sum(1 for f in P if f['st'] == 'getup' and (f.get('afx') or '').startswith('getup:')), sum(1 for f in P if f['st'] == 'getup'))
    o['P2 (Viper) pops>35'] = sum(1 for f in V if (f.get('pop') or 0) > 35)
    o['P2 hand/forearm pops>35'] = sum(1 for f in V if (f.get('pop') or 0) > 35 and any(x in (f.get('popB') or '') for x in ('Hand', 'ForeArm')))
    o['P2 pops>35 in idle'] = sum(1 for f in V if (f.get('pop') or 0) > 35 and f['st'] == 'idle')
    o['P2 pop max deg'] = round(max((f.get('pop') or 0) for f in V), 1)
    RS = ('hurt', 'flinch', 'stumble', 'stagger', 'stun', 'grab', 'grabbed', 'ropegrab', 'ropelean', 'pinCover', 'pinnedDown', 'down')
    for nm, FF in (('P1', P), ('P2', V)):
        rs = [f for f in FF if f['st'] in RS and not f.get('rag')]
        o['%s reaction-state frames on a 2K26 reaction clip' % nm] = '%d/%d' % (sum(1 for f in rs if (f.get('afx') or '').startswith('react:')), len(rs))
    o['P1 pops>35 in attack'] = sum(1 for f in P if (f.get('pop') or 0) > 35 and f['st'] == 'attack' and not f.get('rag'))
    G = ('grab', 'grabbed', 'deliver')
    o['grab/deliver pops>35 (P1+P2)'] = sum(1 for f in P + V if (f.get('pop') or 0) > 35 and f['st'] in G and not f.get('rag'))
    o['P2 reaction-state frames on a mixamo reaction (proxy)'] = '%d/%d' % (sum(1 for f in V if f['st'] in RS and not f.get('rag') and f.get('mx')), sum(1 for f in V if f['st'] in RS and not f.get('rag')))
    o['P2 down frames (settled ragdoll)'] = sum(1 for f in V if f['st'] == 'down')
    o['P1 climb frames on stripped climb clip'] = '%d/%d' % (sum(1 for f in P if f['st'] in ('climb', 'turnbuckleClimb', 'ropeclimb') and 'turnbuckle_climb' in (f.get('afx') or '')), sum(1 for f in P if f['st'] in ('climb', 'turnbuckleClimb', 'ropeclimb')))
    o['P1 rebound frames on stripped rebound clip'] = sum(1 for f in P if 'rope_rebound' in (f.get('afx') or ''))
    cz = [f for f in P if f['st'] in ('climb', 'turnbuckleClimb', 'ropeclimb') and f.get('hips')]
    o['P1 climb max hips above zone (m)'] = round(max([f['hips'][1] - (f.get('zy') or 0) for f in cz] or [0]), 3)
    calm = ('idle', 'walk', 'attack', 'block', 'hurt', 'flinch', 'ready', 'taunt', 'stumble', 'stun')
    o['P2 (Viper) feet through the mat in standing states (<-0.06 m)'] = sum(1 for f in V if f['st'] in calm and not f.get('rag') and f.get('fL') and min(f['fL'][1], f['fR'][1]) - (f.get('zy') or 0) < -0.06)
    o['P2 (Viper) model y < 0.5 m in standing states'] = sum(1 for f in V if f['st'] in calm and not f.get('rag') and f.get('mp') and f['mp'][1] - (f.get('zy') or 0) < 0.5)
    try:
        L = open(run + '/run.log').read()
        o['grab connected'] = 'after grab true' in L
        import re as _re
        st = [x for x in _re.findall(r'^grapple (\{.*\})$', L, _re.M)]
        o['grapple trace (lockup / pick / deliver press)'] = ' -> '.join('%s g%s %s' % (json.loads(x)['s0'], json.loads(x)['g'], json.loads(x)['pos']) for x in st if json.loads(x)['tag'] != 'watch')
        m = _re.search(r'pin setup (\S+) down at (-?\d+)', L); o['P2 down after deliver'] = m.group(1) if m else 'n/a'
        o['pin connected'] = ('pin true' in L)
    except Exception: pass
    return o
A, B = stats(sys.argv[1]), stats(sys.argv[2])
print('| metric (frames before mark %s) | before | after |\n|---|---|---|' % STOP)
for k in A: print('| %s | %s | %s |' % (k, A[k], B[k]))
