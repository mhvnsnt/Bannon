#!/usr/bin/env python3
"""Round-4 regression checks (ANIMFIX v1.3). Usage: check_animfix_r4.py RUN_DIR  (RUN_DIR/run.log = the harness stdout)
Exit 0 only if every check passes."""
import json, sys, re
run = sys.argv[1]; d = json.load(open(run + '/samples.json')); S = [s for s in d['S'] if len(s['f']) >= 2 and s['fr'] > 1]
P = [s['f'][0] for s in S]; V = [s['f'][1] for s in S]; L = open(run + '/run.log').read(); res = []
def chk(n, ok, det): res.append((n, bool(ok), det))
na = sum(1 for f in P if (f.get('pop') or 0) > 35 and not f.get('rag') and f['st'] == 'attack')
chk('r4_1_attack_pops_at_round2_level', na <= 1, '%d P1 attack frames > 35 deg (round 2: 1)' % na)
G = ('grab', 'grabbed', 'deliver'); ng = sum(1 for f in P + V if (f.get('pop') or 0) > 35 and f['st'] in G and not f.get('rag'))
chk('r4_2_no_grab_tangle_pops', ng <= 1, '%d grab/grabbed/deliver frames > 35 deg (both bodies)' % ng)
tr = [json.loads(x) for x in re.findall(r'^grapple (\{.*\})$', L, re.M)]; tg = {t['tag']: t for t in tr}
ok3 = tg.get('after_pick', {}).get('g') == 2 and tg.get('after_deliver_press', {}).get('s0') == 'deliver'
chk('r4_3_grapple_lockup_lift_deliver_real_input', ok3, [(t['tag'], t['s0'], t['g'], t['pos']) for t in tr if t['tag'] != 'watch'])
m = re.search(r'pin setup (\S+) down at (-?\d+)', L)
chk('r4_4_receiver_lands_down', bool(m) and m.group(1) == 'down', m.group(0) if m else 'no pin setup line')
chk('r4_5_pin_connects', 'pin true' in L, [l for l in L.splitlines() if l.startswith('pin ')][:2])
RS = ('hurt', 'flinch', 'stumble', 'stagger', 'stun', 'grab', 'grabbed', 'ropegrab', 'ropelean', 'pinCover', 'pinnedDown', 'down')
# a carried / delivered receiver (attacker past lockup) belongs to the engine's grip glue, not a reaction clip
vr = [s['f'][1] for s in S if s['f'][1]['st'] in RS and not s['f'][1].get('rag') and not (s['f'][1]['st'] in ('grab', 'grabbed') and (s['f'][0].get('gst') or 0) > 1)]; vm = sum(1 for f in vr if f.get('mx'))
chk('r4_6_viper_reactions_bound', bool(vr) and vm / len(vr) >= 0.5, '%d/%d P2 reaction-state frames on a proxy-retargeted reaction clip' % (vm, len(vr)))
calm = ('idle', 'walk', 'attack', 'block', 'hurt', 'flinch', 'ready', 'taunt', 'stumble', 'stun')
lo = sum(1 for f in V if f['st'] in calm and not f.get('rag') and f.get('mp') and f['mp'][1] - (f.get('zy') or 0) < 0.5)
chk('r4_7_viper_no_low_crouch_standing', lo <= 10, '%d standing frames with model y < 0.5 m' % lo)
cz = [f for f in P if f['st'] in ('climb', 'turnbuckleClimb', 'ropeclimb')]; cc = sum(1 for f in cz if 'turnbuckle_climb' in (f.get('afx') or ''))
hz = max([f['hips'][1] - (f.get('zy') or 0) for f in cz if f.get('hips')] or [0])
chk('r4_8_climb_on_stripped_clip', bool(cz) and cc / len(cz) >= 0.5 and hz < 1.45, '%d/%d climb frames on the climb clip, max hips above zone %.2f m' % (cc, len(cz), hz))
rb = sum(1 for f in P if 'rope_rebound' in (f.get('afx') or ''))
chk('r4_9_rebound_on_stripped_clip', rb > 0, '%d P1 frames on the rope-rebound clip' % rb)
for n, ok, det in res: print(('PASS ' if ok else 'FAIL ') + n + ' :: ' + str(det))
sys.exit(0 if all(ok for _, ok, _ in res) else 1)
