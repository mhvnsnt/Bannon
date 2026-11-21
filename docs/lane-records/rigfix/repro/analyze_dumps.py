#!/usr/bin/env python3
"""analyze_dumps.py — measure the twisted-limb bug from rigfix_repro.cjs dumps.

Reads dump_*.json + aim_unit_test.json in this dir, prints the measurement tables
used for REPRO_REPORT.md. All angles in degrees.

Measures per mapped bone, per capture:
  XvsFwd  — angle between the bone's local X axis (world) and the fighter's facing
            direction. In the clean rest pose this is the reference value (whatever the
            rig authors); the ON-vs-OFF delta is the twist error.
  twist   — net roll about the bone's own long axis between the OFF (rest) world
            orientation and the ON world orientation (swing-twist decomposition).
  aimErr  — actual-vs-predicted quaternion angle from the in-page _aimLocal
            replication (small = the retarget authored this pose).
  upChoice/upMargin — the _aimLocal up axis chosen for this bone's target dir, and
            how close the target was to an up-flip boundary (small margin = flip-prone).
Elbow/knee bend: offset of the middle joint from the end-to-end line, decomposed in
the fighter frame (fwd/up/left), from BOTH the physics joints and the model bones.
"""
import json, math, os, glob, sys

D = os.path.dirname(os.path.abspath(__file__))

def vsub(a, b): return [a[i]-b[i] for i in range(3)]
def vadd(a, b): return [a[i]+b[i] for i in range(3)]
def vscale(a, s): return [a[i]*s for i in range(3)]
def dot(a, b): return sum(a[i]*b[i] for i in range(3))
def norm(a):
    L = math.sqrt(dot(a, a)) or 1e-9
    return [a[i]/L for i in range(3)]
def ang(a, b):
    return math.degrees(math.acos(max(-1.0, min(1.0, dot(norm(a), norm(b))))))
def cross(a, b):
    return [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]]

def qmul(q1, q2):
    x1, y1, z1, w1 = q1; x2, y2, z2, w2 = q2
    return [w1*x2+x1*w2+y1*z2-z1*y2, w1*y2-x1*z2+y1*w2+z1*x2,
            w1*z2+x1*y2-y1*x2+z1*w2, w1*w2-x1*x2-y1*y2-z1*z2]
def qinv(q):
    return [-q[0], -q[1], -q[2], q[3]]
def qang(q1, q2):
    d = abs(sum(q1[i]*q2[i] for i in range(4)))
    return math.degrees(2*math.acos(min(1.0, d)))
def twist_about(q_rel, axis):
    """Twist angle (deg) of relative quaternion q_rel about unit `axis`."""
    d = q_rel[0]*axis[0] + q_rel[1]*axis[1] + q_rel[2]*axis[2]
    return math.degrees(2*math.atan2(d, q_rel[3]))

def load(label):
    p = os.path.join(D, 'dump_%s.json' % label)
    if not os.path.exists(p):
        return None
    return json.load(open(p))

def bone_map(dump_p):
    return {b['name']: b for b in dump_p.get('bones', [])}

def frame(dump_p):
    fwd = norm(dump_p['forward'])
    up = [0.0, 1.0, 0.0]
    left = norm(cross(fwd, up))
    return fwd, up, left

def bend_dir(joints, a, mid, b, fwd, up, left):
    """Offset direction of `mid` from the a->b line, in fighter-frame components."""
    if not (joints.get(a) and joints.get(mid) and joints.get(b)):
        return None
    A, M, B = joints[a], joints[mid], joints[b]
    AB = vsub(B, A); L = math.sqrt(dot(AB, AB)) or 1e-9
    t = dot(vsub(M, A), AB) / (L*L)
    closest = vadd(A, vscale(AB, max(0.0, min(1.0, t))))
    off = vsub(M, closest)
    mag = math.sqrt(dot(off, off))
    if mag < 1e-4:
        return {'mag': 0.0, 'fwd': 0.0, 'up': 0.0, 'left': 0.0}
    o = norm(off)
    return {'mag': round(mag, 3), 'fwd': round(dot(o, fwd), 2),
            'up': round(dot(o, up), 2), 'left': round(dot(o, left), 2)}

def bone_world_joints(dump_p):
    """Model-bone world positions keyed like physics joints, via fromJ/toJ chains."""
    bm = bone_map(dump_p)
    out = {}
    for b in dump_p.get('bones', []):
        # bone origin sits at its fromJ joint
        out.setdefault(b['fromJ'], b['worldPos'])
    # toJ endpoints: the child bone's origin
    for b in dump_p.get('bones', []):
        for c in dump_p.get('bones', []):
            if c['fromJ'] == b['toJ']:
                out[b['toJ']] = c['worldPos']
    return out

def main():
    labels = ['off_ref', 'getup_on', 'getup_off', 'gore_on', 'gore_off', 'guard_on', 'guard_off',
              'gore_ph035', 'gore_ph040', 'gore_ph050', 'gore_ph055']
    dumps = {l: load(l) for l in labels}
    for l, d in dumps.items():
        if d is None:
            print('MISSING dump_%s.json' % l)
    ref = dumps.get('off_ref')
    if not ref or 'error' in ref.get('p1', {}):
        print('NO off_ref dump — cannot build rest reference. Available:', [l for l, d in dumps.items() if d])
        return
    ref_b = bone_map(ref['p1'])
    ref_fwd, ref_up, ref_left = frame(ref['p1'])
    print('=== REST REFERENCE (off_ref, P1 %s, model %s) ===' % (ref['p1'].get('name'), ref['p1'].get('modelUrl')))
    print('facing=%.2f forward=%s oppDir=%s modelYaw=%.2f fps=%s' % (
        ref['p1'].get('facing'), ref['p1'].get('forward'), ref['p1'].get('oppDir'),
        ref['p1'].get('modelYaw'), ref['p1'].get('fps')))
    print('%-22s %8s %8s %8s %s' % ('bone', 'XvsFwd', 'YvsUp', 'ZvsFwd', 'localFwd'))
    rest_x_angle = {}
    for name, b in sorted(ref_b.items()):
        xa = ang(b['axisX'], ref_fwd); ya = ang(b['axisY'], ref_up); za = ang(b['axisZ'], ref_fwd)
        rest_x_angle[name] = xa
        print('%-22s %8.1f %8.1f %8.1f %s' % (name, xa, ya, za, b.get('localFwd')))
    print()
    print('=== BEND DIRECTIONS, physics joints vs model bones (fwd/up/left components) ===')
    print('expect: elbows point BACK+DOWN (fwd<0, up<0); knees point FORWARD (fwd>0)')
    for l in ['off_ref', 'getup_on', 'gore_on', 'guard_on']:
        d = dumps.get(l)
        if not d or 'error' in d.get('p1', {}):
            print('%-10s MISSING/ERROR' % l); continue
        p = d['p1']; fwd, up, left = frame(p)
        print('-- %s (state=%s pelvisY=%s)' % (l, p.get('state'),
              p.get('joints', {}).get('pelvis', [None, None, None])[1]))
        for (tag, a, mid, b) in [('elbowL', 'shL', 'elL', 'haL'), ('elbowR', 'shR', 'elR', 'haR'),
                                  ('kneeL', 'hipL', 'knL', 'ftL'), ('kneeR', 'hipR', 'knR', 'ftR')]:
            phys = bend_dir(p['joints'], a, mid, b, fwd, up, left)
            mb = bone_world_joints(p)
            mod = bend_dir(mb, a, mid, b, fwd, up, left)
            print('  %-7s phys=%s model=%s' % (tag, phys, mod))
    print()
    print('=== PER-BONE TWIST, ON captures (P1) ===')
    print('XvsFwd = local-X-axis angle vs facing; dRest = change vs off_ref; twist = roll about own long axis')
    print('aimErr = actual-vs-_aimLocal-predicted quat angle (small => retarget authored it)')
    for l in ['getup_on', 'gore_on', 'guard_on']:
        d = dumps.get(l)
        if not d or 'error' in d.get('p1', {}):
            print('%-10s MISSING/ERROR' % l); continue
        p = d['p1']; fwd, up, left = frame(p)
        bm = bone_map(p)
        print('-- %s (state=%s, walkPhase=%s, fps=%s)' % (l, p.get('state'), p.get('walkPhase'), p.get('fps')))
        print('%-22s %7s %7s %7s %8s %7s %4s %6s' % ('bone', 'XvsFwd', 'dRest', 'twist', 'fromRest', 'aimErr', 'up', 'upMarg'))
        for name in sorted(bm):
            b = bm[name]; r = ref_b.get(name)
            if not r:
                continue
            xa = ang(b['axisX'], fwd)
            dr = xa - rest_x_angle[name]
            # twist about own long axis: relative world quat, axis = model long axis (child dir)
            tw = float('nan')
            try:
                qrel = qmul(b['worldQ'], qinv(r['worldQ']))
                # long axis in ON world = direction bone->child bone (via fromJ/toJ chain)
                mb = bone_world_joints(p)
                if b['fromJ'] in mb and b['toJ'] in mb:
                    ax = norm(vsub(mb[b['toJ']], mb[b['fromJ']]))
                    tw = twist_about(qrel, ax)
            except Exception:
                pass
            aim = b.get('aim') or {}
            print('%-22s %7.1f %+7.1f %7.1f %8.1f %7.1f %4s %6s' % (
                name, xa, dr, tw, b.get('degFromRest', float('nan')),
                aim.get('actualVsPredictedDeg', float('nan')),
                aim.get('upChoice', '-'), aim.get('upMargin', '-')))
    print()
    print('=== GORE PHASE SWEEP: roll jumps between adjacent phases (XvsFwd angle) ===')
    sweep = ['gore_ph035', 'gore_ph040', 'gore_on', 'gore_ph050', 'gore_ph055']
    phases = [0.35, 0.40, 0.45, 0.50, 0.55]
    series = {}
    for l, ph in zip(sweep, phases):
        d = dumps.get(l)
        if not d or 'error' in d.get('p1', {}):
            print('%-12s MISSING/ERROR' % l); continue
        p = d['p1']; fwd, _, _ = frame(p)
        for name, b in bone_map(p).items():
            series.setdefault(name, []).append((ph, ang(b['axisX'], fwd),
                                                (b.get('aim') or {}).get('upChoice', '-')))
    worst = []
    for name, pts in sorted(series.items()):
        jumps = []
        for (p0, a0, u0), (p1, a1, u1) in zip(pts, pts[1:]):
            jumps.append((abs(a1 - a0), p0, p1, u0, u1))
        mj = max(jumps) if jumps else (0, 0, 0, '-', '-')
        worst.append((mj[0], name, mj, pts))
    worst.sort(reverse=True)
    for mj, name, (j, p0, p1, u0, u1), pts in worst[:14]:
        print('%-22s maxJump=%5.1f deg between %.2f->%.2f (up %s->%s)  series=%s' % (
            name, j, p0, p1, u0, u1, ['%.0f' % a for _, a, _ in pts]))
    print()
    print('=== _aimLocal UNIT TEST ===')
    up = os.path.join(D, 'aim_unit_test.json')
    if os.path.exists(up):
        u = json.load(open(up))
        for k, v in u.items():
            if isinstance(v, dict) and 'maxJumpDeg' in v:
                print('%-28s maxJump=%6.1f deg at target %s deg (2-deg steps)' % (k, v['maxJumpDeg'], v['maxJumpAtDeg']))
    else:
        print('aim_unit_test.json MISSING')
    print()
    print('=== RETARGET-AUTHORSHIP CHECK (aimErr distribution, ON captures) ===')
    for l in ['getup_on', 'gore_on', 'guard_on']:
        d = dumps.get(l)
        if not d or 'error' in d.get('p1', {}):
            continue
        errs = [ (b.get('aim') or {}).get('actualVsPredictedDeg') for b in dumps[l]['p1'].get('bones', []) ]
        errs = [e for e in errs if e is not None]
        if errs:
            print('%-10s n=%d median=%.1f max=%.1f' % (l, len(errs), sorted(errs)[len(errs)//2], max(errs)))

if __name__ == '__main__':
    main()
