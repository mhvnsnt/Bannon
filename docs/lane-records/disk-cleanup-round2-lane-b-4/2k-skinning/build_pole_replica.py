#!/usr/bin/env python3
"""Build retarget_replica_pole.cjs from the rigfix replica by patching in the pole path.

Adds:
  * aimPole() — port of the engine's _aimPole (same frame math + degenerate fallback)
  * calibratePoles() — port of the bind-time pole calibration
  * runRetarget opts.pole — limb branch uses aimPole when mp.chain && mp.poleRest
  * main() runs every pose + the gore sweep in BOTH modes and prints before/after tables
"""
import shutil

SRC = "/home/hatch/workspace/bannon-rigfix/repro/retarget_replica.cjs"
DST = "/home/hatch/workspace/bannon-2k-skinning/retarget_replica_pole.cjs"
text = open(SRC).read()

# 1. aimPole + calibratePoles, inserted after clampQ (before the GLB parse section)
ANCHOR1 = """// ── GLB parse (JSON chunk only — skeleton, no mesh data needed) ───────────────────────────"""
POLE_HELPERS = """// ── _aimPole + pole calibration, ports of the engine fix (BANNON_POLE_RETARGET) ────────────
// aimPole: same frame math as the engine's _aimPole — build target + rest frames from
// (fwd, pole) and return targetFrame * restFrame^-1. Degenerate-pole fallback identical.
function aimPole(restFwd, targetDir, restPole, targetPole) {
  const apF = V3.norm(targetDir);
  let apR = V3.cross(targetPole, apF);
  if (V3.dot(apR, apR) < 1e-6) {
    const ax = Math.abs(apF[0]), ay = Math.abs(apF[1]), az = Math.abs(apF[2]);
    let apP;
    if (ay <= ax && ay <= az) apP = [0, 1, 0]; else if (az <= ax && az <= ay) apP = [0, 0, 1]; else apP = [1, 0, 0];
    apR = V3.cross(apP, apF);
  }
  apR = V3.norm(apR); const apP = V3.cross(apF, apR);
  const tq = Q.fromMatrix(basisToRowMajor(apR, apP, apF));
  const rf = V3.norm(restFwd);
  const rr = V3.norm(V3.cross(restPole, rf));
  const rp = V3.cross(rf, rr);
  const rq = Q.fromMatrix(basisToRowMajor(rr, rp, rf));
  return Q.mul(tq, Q.inv(rq));
}
// calibratePoles: port of the engine's bind-time calibration. Rest fwd of upper + fore in
// the UPPER's parent space; n = cross(upperFwd, foreFwd); walk n into each chain bone's
// parent space with rest quats. Sets mp.poleRest + mp.chain (or leaves them unset on skip).
function calibratePoles(skel, mapped) {
  const bySeg = {};
  for (const mp of mapped) bySeg[mp.fromJ + '>' + mp.toJ] = mp;
  const chains = [
    { up: bySeg['shL>elL'], fore: bySeg['elL>haL'], shoulder: bySeg['chest>shL'], hand: bySeg['wrL>haL'], joints: ['shL', 'elL', 'haL'] },
    { up: bySeg['shR>elR'], fore: bySeg['elR>haR'], shoulder: bySeg['chest>shR'], hand: bySeg['wrR>haR'], joints: ['shR', 'elR', 'haR'] },
    { up: bySeg['hipL>knL'], fore: bySeg['knL>ftL'], foot: bySeg['ankL>ftL'], joints: ['hipL', 'knL', 'ftL'] },
    { up: bySeg['hipR>knR'], fore: bySeg['knR>ftR'], foot: bySeg['ankR>ftR'], joints: ['hipR', 'knR', 'ftR'] },
  ];
  const calibrated = [];
  for (const c of chains) {
    if (!c.up || !c.fore) continue;
    const ru = c.up.bone.restQ, rf = c.fore.bone.restQ;
    if (!ru || !rf || !c.up.localFwd || !c.fore.localFwd) continue;
    const fu = Q.apply(ru, c.up.localFwd);
    const ff = Q.apply(ru, Q.apply(rf, c.fore.localFwd));
    let n = V3.cross(fu, ff);
    if (V3.dot(n, n) < 1e-6) {
      let ax = Q.apply(ru, [1, 0, 0]);
      n = V3.cross(fu, ax);
      if (V3.dot(n, n) < 1e-6) { ax = Q.apply(ru, [0, 0, 1]); n = V3.cross(fu, ax); }
      if (V3.dot(n, n) < 1e-6) continue;
    }
    n = V3.norm(n);
    c.up.poleRest = [...n]; c.up.chain = c.joints;
    const iu = Q.inv(ru);
    c.fore.poleRest = Q.apply(iu, n); c.fore.chain = c.joints;
    if (c.shoulder && c.shoulder.bone.restQ) {
      c.shoulder.poleRest = Q.apply(c.shoulder.bone.restQ, n);
      c.shoulder.chain = c.joints;
    }
    if (c.hand) {
      const fi = Q.inv(rf);
      c.hand.poleRest = Q.apply(fi, Q.apply(iu, n)); c.hand.chain = c.joints;
    }
    if (c.foot) {
      const fi = Q.inv(rf);
      c.foot.poleRest = Q.apply(fi, Q.apply(iu, n)); c.foot.chain = c.joints;
    }
    calibrated.push(c.joints.join('/'));
  }
  return calibrated;
}

""" + ANCHOR1
assert text.count(ANCHOR1) == 1, "anchor1"
text = text.replace(ANCHOR1, POLE_HELPERS, 1)

# 2. runRetarget opts: add pole flag
ANCHOR2 = "  const { attacking = false, armLeash = 0.25, frames = 40 } = opts || {};"
assert text.count(ANCHOR2) == 1, "anchor2"
text = text.replace(ANCHOR2,
  "  const { attacking = false, armLeash = 0.25, frames = 40, pole = false } = opts || {};", 1)

# 3. the aim call: pole-aware when calibrated
ANCHOR3 = """      // Engine line 17376-17384: _aimLocal ONLY for limbs (isLimb && STABLE_LIMB_AIM);
      // non-limbs (Spine1/Spine2/Neck) use setFromUnitVectors (swing-only).
      const qd = mp.isLimb ? aimLocal(rfl, dl) : setFromUnitVectors(rfl, dl);"""
POLE_AIM = """      // Engine line 17376-17384: _aimLocal ONLY for limbs (isLimb && STABLE_LIMB_AIM);
      // non-limbs (Spine1/Spine2/Neck) use setFromUnitVectors (swing-only).
      // POLE MODE: limb with a calibrated chain aims at the bend-plane pole instead.
      let qd;
      if (mp.isLimb && pole && mp.chain && mp.poleRest) {
        const S = pose[mp.chain[0]], E = pose[mp.chain[1]], W = pose[mp.chain[2]];
        const plA = V3.sub(E, S), plB = V3.sub(W, S);
        const plN = V3.cross(plA, plB);
        if (V3.dot(plN, plN) < 0.0025) qd = aimPole(rfl, dl, mp.poleRest, mp.poleRest);
        else {
          const plP = Q.apply(Q.inv(parQ), V3.norm(plN));
          qd = aimPole(rfl, dl, mp.poleRest, plP);
        }
      } else {
        qd = mp.isLimb ? aimLocal(rfl, dl) : setFromUnitVectors(rfl, dl);
      }"""
assert text.count(ANCHOR3) == 1, "anchor3"
text = text.replace(ANCHOR3, POLE_AIM, 1)

# 4. OUTD -> my workdir
text = text.replace("const OUTD = '/home/hatch/workspace/bannon-rigfix/repro';",
                    "const OUTD = '/home/hatch/workspace/bannon-2k-skinning';", 1)

# 5. main(): calibrate after bind + log
ANCHOR5 = """  const mapped = bindMapped(skel);
  console.log('GLB bones: ' + skel.bones.size + ', mapped: ' + mapped.length);"""
CAL_LOG = """  const mapped = bindMapped(skel);
  const calibrated = calibratePoles(skel, mapped);
  console.log('GLB bones: ' + skel.bones.size + ', mapped: ' + mapped.length);
  console.log('pole chains calibrated: ' + (calibrated.join(', ') || 'NONE'));
  console.log('bones with poleRest: ' + mapped.filter(m => m.poleRest).map(m => m.bone.name.replace('mixamorig', '')).join(' '));"""
assert text.count(ANCHOR5) == 1, "anchor5"
text = text.replace(ANCHOR5, CAL_LOG, 1)

# 6. pose loop: run BOTH modes, print before/after comparison
ANCHOR6 = """  const results = {};
  for (const [key, spec] of Object.entries(poses)) {
    const rep = runRetarget(skel, mapped, spec.pose, { attacking: spec.attacking });
    rep.label = spec.label;"""
BOTH_MODES = """  const results = {};
  const LIMB_NAMES = ['LeftArm','RightArm','LeftForeArm','RightForeArm','LeftHand','RightHand','LeftUpLeg','RightUpLeg','LeftLeg','RightLeg','LeftFoot','RightFoot'];
  for (const [key, spec] of Object.entries(poses)) {
    const rep = runRetarget(skel, mapped, spec.pose, { attacking: spec.attacking });
    rep.label = spec.label;
    const repPole = runRetarget(skel, mapped, spec.pose, { attacking: spec.attacking, pole: true });
    repPole.label = spec.label + ' [POLE]';
    results[key + '_pole'] = repPole;"""
assert text.count(ANCHOR6) == 1, "anchor6"
text = text.replace(ANCHOR6, BOTH_MODES, 1)

# 7. after the per-pose table, print the before/after comparison
ANCHOR7 = """    results[key] = rep;
    console.log('\\n=== ' + spec.label + ' ===');"""
COMPARE = """    results[key] = rep;
    console.log('\\n=== ' + spec.label + ' ===');
    console.log('POLE COMPARISON (dRest / twist, baseline -> pole; dRest near 0 = untwisted):');
    console.log('bone                  dRest_old  dRest_pole  twist_old  twist_pole  XvsFwd_old  XvsFwd_pole');
    for (const name of Object.keys(rep.perBone).sort()) {
      const r = rep.perBone[name], rp = repPole.perBone[name];
      const short = name.replace('mixamorig', '');
      if (!LIMB_NAMES.includes(short) && !short.includes('Shoulder')) continue;
      const f = (v) => (v >= 0 ? '+' + v : String(v));
      console.log(short.padEnd(20) +
        f(r.dRest).padStart(10) + f(rp.dRest).padStart(12) +
        f(r.twistDeg).padStart(11) + f(rp.twistDeg).padStart(12) +
        String(r.XvsFwd).padStart(12) + String(rp.XvsFwd).padStart(13));
    }
    console.log('MODEL bends baseline: ' + JSON.stringify(rep.modelBends));
    console.log('MODEL bends pole    : ' + JSON.stringify(repPole.modelBends));"""
assert text.count(ANCHOR7) == 1, "anchor7"
text = text.replace(ANCHOR7, COMPARE, 1)

# 8. modelBends must be computed for the pole rep too — the existing block computes rep.modelBends
#    from rep.posedPos; duplicate it for repPole right after.
ANCHOR8 = """    results[key] = rep;"""
# (handled above — instead patch the modelBends block to also fill repPole)
ANCHOR8b = """    rep.modelBends = {
      elbowL: bendP('mixamorig:LeftArm', 'mixamorig:LeftForeArm', 'mixamorig:LeftHand'),
      elbowR: bendP('mixamorig:RightArm', 'mixamorig:RightForeArm', 'mixamorig:RightHand'),
      kneeL: bendP('mixamorig:LeftUpLeg', 'mixamorig:LeftLeg', 'mixamorig:LeftFoot'),
      kneeR: bendP('mixamorig:RightUpLeg', 'mixamorig:RightLeg', 'mixamorig:RightFoot'),
    };"""
POLE_BENDS = ANCHOR8b + """
    {
      const pp2 = repPole.posedPos;
      const bendP2 = (a, m, b) => {
        if (!pp2[a] || !pp2[m] || !pp2[b]) return null;
        return bendDir({ A: pp2[a], M: pp2[m], B: pp2[b] }, 'A', 'M', 'B');
      };
      repPole.modelBends = {
        elbowL: bendP2('mixamorig:LeftArm', 'mixamorig:LeftForeArm', 'mixamorig:LeftHand'),
        elbowR: bendP2('mixamorig:RightArm', 'mixamorig:RightForeArm', 'mixamorig:RightHand'),
        kneeL: bendP2('mixamorig:LeftUpLeg', 'mixamorig:LeftLeg', 'mixamorig:LeftFoot'),
        kneeR: bendP2('mixamorig:RightUpLeg', 'mixamorig:RightLeg', 'mixamorig:RightFoot'),
      };
    }"""
assert text.count(ANCHOR8b) == 1, "anchor8b"
text = text.replace(ANCHOR8b, POLE_BENDS, 1)

# 9. output filename
text = text.replace("'replica_results' + outSuffix + '.json'", "'replica_results_pole' + outSuffix + '.json'", 1)
text = text.replace("console.log('\\nwrote replica_results' + outSuffix + '.json');",
                    "console.log('\\nwrote replica_results_pole' + outSuffix + '.json');", 1)

open(DST, "w").write(text)
print("wrote", DST, len(text), "bytes")
