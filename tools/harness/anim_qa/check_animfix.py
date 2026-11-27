#!/usr/bin/env python3
"""Regression checks for BANNON_ANIMFIX (one per fix). Usage: check_animfix.py RUN_DIR [--log RUN.log]
RUN_DIR is an anim_qa.cjs --scenario core output (samples.json). Exit 1 on any FAIL."""
import json, sys, math, re
run = sys.argv[1]; D = json.load(open(run + '/samples.json')); S = D['S']; info = D.get('info') or {}
log = open(sys.argv[sys.argv.index('--log') + 1]).read() if '--log' in sys.argv else ''
CHOP = '17926A6CD2694320'; res = []
def chk(name, ok, detail): res.append((name, ok, detail))
p1 = [r['f'][0] for r in S if r['f']]
# 1. the looping 'Reach - Chop' never plays outside attack/block on the 2K body
bad = [f['st'] for f in p1 if f.get('rig2k') and (f.get('k26') or '').startswith(CHOP) and f['st'] not in ('attack', 'block')]
chk('fix1_no_chop_outside_attack', len(bad) == 0, '%d frames (states %s)' % (len(bad), sorted(set(bad))[:8]))
# 1b. calm/loco frames on the 2K body are driven by a real 2K26 idle/loco clip
own = [f for f in p1 if f.get('rig2k') and f['st'] in ('idle', 'walk') and not f.get('rag')]
drv = [f for f in own if (f.get('afx') or '').split(':')[0] in ('idle', 'loco')]
chk('fix1_idle_walk_driven_by_2k26_clip', len(own) > 0 and len(drv) / len(own) > 0.9, '%d/%d' % (len(drv), len(own)))
# 2. K26_* clips resident (jgz loader no longer switches itself off)
chk('fix2_k26_clips_resident', (info.get('k26Resident') or 0) >= 150, 'k26Resident=%s clipGz=%s' % (info.get('k26Resident'), info.get('clipGz')))
# 3. crossfade: transitions between clips keep the outgoing clip (no puppet flash) - max pop on clip->clip switches
pops = []
for a, b in zip(p1, p1[1:]):
    ka, kb = (a.get('afx') or '')[:13], (b.get('afx') or '')[:13]
    if ka and kb and ka.split('@')[0] != kb.split('@')[0]: pops.append(b.get('pop') or 0)
chk('fix3_clip_switch_pop_under_35deg', not pops or max(pops) < 35, 'switches=%d max=%.1f' % (len(pops), max(pops) if pops else 0))
# 4. model container on the fighter's ground position while a clip owns the body
off = [math.hypot(f['mp'][0] - f['x'], f['mp'][2] - f['z']) for f in own if f.get('mp') and (f.get('afx') or '').find('w1.00') > 0]
chk('fix4_model_on_ground_position', bool(off) and sorted(off)[len(off) // 2] < 0.05, 'median offset %.3f m over %d frames' % (sorted(off)[len(off) // 2] if off else -1, len(off)))
# 5. G = grab only, Shift+G removes gear, garment lies on the mat
if log:
    m = re.search(r'gear after G (\[.*?\])\n', log); g = json.loads(m.group(1)) if m else None
    chk('fix5_G_does_not_strip', bool(g) and not any(p.get('removed') for p in g), str(g)[:120])
    m2 = re.search(r'gear after Shift\+G (\{.*)', log); props = re.findall(r'"rest":(true|false),"x":[-\d.]+,"y":([-\d.]+)', m2.group(1)) if m2 else []
    chk('fix5_shiftG_strips_and_lies_flat', bool(props) and all(r == 'true' and float(y) < 0.6 for r, y in props), str(props))
# 6. get-up on the 2K body plays a real 2K26 get-up clip
gu = [f for f in p1 if f['st'] == 'getup']
gd = [f for f in gu if (f.get('afx') or '').startswith('getup:')]
chk('fix6_getup_driven_by_2k26_clip', bool(gu) and len(gd) / len(gu) > 0.8, '%d/%d getup frames' % (len(gd), len(gu)))
for n, ok, d in res: print(('PASS ' if ok else 'FAIL ') + n + ' :: ' + d)
sys.exit(0 if all(ok for _, ok, _ in res) else 1)
