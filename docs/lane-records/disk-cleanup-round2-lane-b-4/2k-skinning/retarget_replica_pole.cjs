// retarget_replica.cjs — replicate the Bannon engine's per-bone physics retarget in Node,
// with NO browser, from the same inputs the live engine uses:
//   * rest skeleton: parsed from assets/models/BANNON_rigged.glb (node TRS + hierarchy)
//   * bone map: BONE_MAP_EXACT, verbatim from BANNON_v150.html
//   * bind: localFwd = direction to first child bone; restQuat = node rotation
//   * _aimLocal: VERBATIM port of the engine function (same up-axis rule, same frames)
//   * physics poses: POSE tables extracted from BANNON_v150.html (getup = lerp(kneel,
//     rising, smoothstep(0.606)) — the exact pinned stateTime the live harness holds;
//     guard = POSE.stance) and AKI_SPEAR_P1.json sampled with the engine's samplePose
//     smoothstep interpolation (gore contact phase 0.45 + sweep 0.35..0.55)
//   * retarget loop: the engine's per-frame iteration, in BONE_MAP_EXACT order, with the
//     same slerp factors (0.4 limbs / 0.3 spine), clamp (170deg limbs / 88deg spine) and
//     arm leash (0.25 when not attacking), iterated 40 frames to convergence.
// The retarget is deterministic given (rest skeleton, physics joints): the replica's
// converged quaternions are what the live engine converges to at a held pose. The live
// harness dumps (dump_*.json) cross-validate this: their in-page aim replication compares
// the live bone quats against _aimLocal predictions the same way.
// Forward for P1 (facing 0) is +X in model space; the container has rotation.y = 0.
const fs = require('fs');
const path = require('path');
const REPO = '/home/hatch/workspace/bannon-upgrade';
const OUTD = '/home/hatch/workspace/bannon-2k-skinning';

// ── minimal vec3 / quat math (same conventions as three.js) ───────────────────────────────
const V3 = {
  add: (a, b) => [a[0]+b[0], a[1]+b[1], a[2]+b[2]],
  sub: (a, b) => [a[0]-b[0], a[1]-b[1], a[2]-b[2]],
  scale: (a, s) => [a[0]*s, a[1]*s, a[2]*s],
  dot: (a, b) => a[0]*b[0]+a[1]*b[1]+a[2]*b[2],
  cross: (a, b) => [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]],
  len: (a) => Math.hypot(a[0], a[1], a[2]),
  norm: (a) => { const l = Math.hypot(a[0], a[1], a[2]) || 1; return [a[0]/l, a[1]/l, a[2]/l]; },
  ang: (a, b) => Math.acos(Math.max(-1, Math.min(1, V3.dot(V3.norm(a), V3.norm(b))))) * 180 / Math.PI,
};
const Q = {
  id: () => [0, 0, 0, 1],
  mul: (a, b) => [ // a * b (apply b first, then a) — three.js order
    a[3]*b[0]+a[0]*b[3]+a[1]*b[2]-a[2]*b[1],
    a[3]*b[1]-a[0]*b[2]+a[1]*b[3]+a[2]*b[0],
    a[3]*b[2]+a[0]*b[1]-a[1]*b[0]+a[2]*b[3],
    a[3]*b[3]-a[0]*b[0]-a[1]*b[1]-a[2]*b[2]],
  inv: (a) => [-a[0], -a[1], -a[2], a[3]],
  dot: (a, b) => a[0]*b[0]+a[1]*b[1]+a[2]*b[2]+a[3]*b[3],
  norm: (a) => { const l = Math.hypot(a[0], a[1], a[2], a[3]) || 1; return [a[0]/l, a[1]/l, a[2]/l, a[3]/l]; },
  angle: (a, b) => 2 * Math.acos(Math.min(1, Math.abs(Q.dot(a, b)))) * 180 / Math.PI,
  slerp: (a, b, t) => {
    let d = Q.dot(a, b); const bb = d < 0 ? [-b[0], -b[1], -b[2], -b[3]] : b; d = Math.abs(d);
    if (d > 0.9995) { const r = [a[0]+(bb[0]-a[0])*t, a[1]+(bb[1]-a[1])*t, a[2]+(bb[2]-a[2])*t, a[3]+(bb[3]-a[3])*t]; return Q.norm(r); }
    const th = Math.acos(Math.min(1, d)), s = Math.sin(th);
    const wa = Math.sin((1-t)*th)/s, wb = Math.sin(t*th)/s;
    return [a[0]*wa+bb[0]*wb, a[1]*wa+bb[1]*wb, a[2]*wa+bb[2]*wb, a[3]*wa+bb[3]*wb];
  },
  apply: (q, v) => { // rotate v by q
    const u = [q[0], q[1], q[2]], s = q[3];
    const t = V3.scale(V3.cross(u, v), 2);
    return V3.add(v, V3.add(V3.scale(t, s), V3.cross(u, t)));
  },
  // three.js Quaternion.setFromRotationMatrix, verbatim algorithm
  fromMatrix: (m) => { // m = row-major 3x3 [m11..m33]
    const [m11, m12, m13, m21, m22, m23, m31, m32, m33] = m;
    const tr = m11 + m22 + m33;
    let x, y, z, w;
    if (tr > 0) { const s = Math.sqrt(tr + 1) * 2; w = 0.25*s; x = (m32-m23)/s; y = (m13-m31)/s; z = (m21-m12)/s; }
    else if (m11 > m22 && m11 > m33) { const s = Math.sqrt(1 + m11 - m22 - m33) * 2; w = (m32-m23)/s; x = 0.25*s; y = (m12+m21)/s; z = (m13+m31)/s; }
    else if (m22 > m33) { const s = Math.sqrt(1 + m22 - m11 - m33) * 2; w = (m13-m31)/s; x = (m12+m21)/s; y = 0.25*s; z = (m23+m32)/s; }
    else { const s = Math.sqrt(1 + m33 - m11 - m22) * 2; w = (m21-m12)/s; x = (m13+m31)/s; y = (m23+m32)/s; z = 0.25*s; }
    return [x, y, z, w];
  },
};
// basis matrix (columns R,U,F) -> row-major 9 numbers for fromMatrix
function basisToRowMajor(R, U, F) {
  return [R[0], U[0], F[0], R[1], U[1], F[1], R[2], U[2], F[2]];
}

// ── _aimLocal, VERBATIM port of BANNON_v150.html ~line 17261 ──────────────────────────────
function aimLocal(localFwd, targetLocalDir) {
  if (V3.dot(targetLocalDir, targetLocalDir) < 1e-9) return Q.id();
  const tbF = V3.norm(targetLocalDir);
  const rbF = V3.norm(localFwd);
  const ax = Math.abs(tbF[0]), ay = Math.abs(tbF[1]), az = Math.abs(tbF[2]);
  let upH;
  if (ay <= ax && ay <= az) upH = [0, 1, 0]; else if (az <= ax && az <= ay) upH = [0, 0, 1]; else upH = [1, 0, 0];
  let tbR = V3.cross(upH, tbF);
  if (V3.dot(tbR, tbR) < 1e-6) { upH = [1, 0, 0]; tbR = V3.cross(upH, tbF); }
  tbR = V3.norm(tbR); const tbU = V3.cross(tbF, tbR);
  let rbR = V3.cross(upH, rbF);
  if (V3.dot(rbR, rbR) < 1e-6) { upH = [1, 0, 0]; rbR = V3.cross(upH, rbF); }
  rbR = V3.norm(rbR); const rbU = V3.cross(rbF, rbR);
  const tq0 = Q.fromMatrix(basisToRowMajor(tbR, tbU, tbF));
  const rq0 = Q.fromMatrix(basisToRowMajor(rbR, rbU, rbF));
  return Q.mul(tq0, Q.inv(rq0));
}
function upChoiceOf(dl) {
  const ax = Math.abs(dl[0]), ay = Math.abs(dl[1]), az = Math.abs(dl[2]);
  if (ay <= ax && ay <= az) return 'Y'; if (az <= ax && az <= ay) return 'Z'; return 'X';
}
function upMarginOf(dl) {
  const s = [Math.abs(dl[0]), Math.abs(dl[1]), Math.abs(dl[2])].sort((a, b) => a - b);
  return s[1] - s[0];
}
// three.js Quaternion.setFromUnitVectors, verbatim algorithm — the engine uses this
// (NOT _aimLocal) for NON-LIMB bones (Spine1/Spine2/Neck: isLimb=false, line 17384).
// Minimal rotation: swing-only, zero twist about the aim axis by construction.
function setFromUnitVectors(from, to) {
  const f = V3.norm(from), t = V3.norm(to);
  let r = V3.dot(f, t) + 1;
  let q;
  if (r < Number.EPSILON) {
    r = 0;
    if (Math.abs(f[0]) > Math.abs(f[2])) q = [-f[1], f[0], 0, r];
    else q = [0, -f[2], f[1], r];
  } else {
    q = [f[1]*t[2] - f[2]*t[1], f[2]*t[0] - f[0]*t[2], f[0]*t[1] - f[1]*t[0], r];
  }
  return Q.norm(q);
}
function clampQ(t, r, maxRad) {
  let d = Q.dot(t, r); if (d < 0) d = -d; if (d > 1) d = 1;
  const ang = 2 * Math.acos(d);
  if (ang > maxRad && ang > 1e-3) return Q.slerp(t, r, 1 - maxRad / ang);
  return t;
}

// ── _aimPole + pole calibration, ports of the engine fix (BANNON_POLE_RETARGET) ────────────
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
// opts.noShoulder: skip the shoulder entry (its aim dir is near-parallel to the arm pole,
// so pinning its roll to the bend plane twists it ~40-90 deg — measured, guard + Gore).
// opts.stancePose: ANATOMICAL mode — n comes from the stance (guard) pose's S/E/W joints
// instead of the bind geometry. The Mixamo bind has straight arms, so the bind cross is
// degenerate and the fallback pole is arbitrary (off ~42 deg from anatomical, measured).
// The stance pose is bent, so its bend-plane normal IS the anatomical reference. The
// physics-space normal is rotated into the upper's parent rest space with the parent's
// rest world quat (physics space == GLB space in this replica; the engine's container
// yaw is 0 at bind, so the same holds there — yawOffset is never assigned).
function calibratePoles(skel, mapped, opts) {
  opts = opts || {};
  const noShoulder = !!opts.noShoulder;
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
    let n;
    if (opts.stancePose) {
      // ANATOMICAL: bend-plane normal from the stance pose, rotated into the upper's
      // parent REST space via the parent's rest world quat.
      const S = opts.stancePose[c.joints[0]], E = opts.stancePose[c.joints[1]], W = opts.stancePose[c.joints[2]];
      if (!S || !E || !W) continue;
      const nw = V3.norm(V3.cross(V3.sub(E, S), V3.sub(W, S)));
      const parIdx = skel.parent[c.up.bone.idx];
      const parWQ = parIdx >= 0 ? skel.nodeWorldQ[parIdx] : Q.id();
      n = Q.apply(Q.inv(parWQ), nw);
      if (V3.dot(n, n) < 1e-6) continue;
      n = V3.norm(n);
    } else {
      const fu = Q.apply(ru, c.up.localFwd);
      const ff = Q.apply(ru, Q.apply(rf, c.fore.localFwd));
      n = V3.cross(fu, ff);
      if (V3.dot(n, n) < 1e-6) {
        let ax = Q.apply(ru, [1, 0, 0]);
        n = V3.cross(fu, ax);
        if (V3.dot(n, n) < 1e-6) { ax = Q.apply(ru, [0, 0, 1]); n = V3.cross(fu, ax); }
        if (V3.dot(n, n) < 1e-6) continue;
      }
      n = V3.norm(n);
    }
    c.up.poleRest = [...n]; c.up.chain = c.joints;
    const iu = Q.inv(ru);
    c.fore.poleRest = Q.apply(iu, n); c.fore.chain = c.joints;
    if (!noShoulder && c.shoulder && c.shoulder.bone.restQ) {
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

// ── GLB parse (JSON chunk only — skeleton, no mesh data needed) ───────────────────────────
function parseGLB(file) {
  const buf = fs.readFileSync(file);
  const magic = buf.toString('ascii', 0, 4);
  if (magic !== 'glTF') throw new Error('not a GLB: ' + file);
  const jsonLen = buf.readUInt32LE(12);
  const json = JSON.parse(buf.toString('utf8', 20, 20 + jsonLen));
  return json;
}
function buildSkeleton(gltf) {
  const nodes = gltf.nodes;
  const parent = new Array(nodes.length).fill(-1);
  nodes.forEach((n, i) => (n.children || []).forEach(c => { parent[c] = i; }));
  const skin = (gltf.skins || [])[0];
  if (!skin) throw new Error('no skin in GLB');
  const bones = new Map();
  for (const ji of skin.joints) {
    const n = nodes[ji];
    bones.set(ji, {
      idx: ji, name: n.name || ('bone' + ji),
      restQ: n.rotation ? [...n.rotation] : Q.id(),
      restPos: n.translation ? [...n.translation] : [0, 0, 0],
      parent: parent[ji],
      children: (n.children || []).filter(c => skin.joints.includes(c)),
      allChildren: (n.children || []),
    });
  }
  const nodeWorldQ = new Array(nodes.length);
  const sceneRoots = ((gltf.scenes || [])[gltf.scene || 0] || {}).nodes || [];
  const walk = (idx, parentQ) => {
    const n = nodes[idx];
    const lq = n.rotation ? [...n.rotation] : Q.id();
    const wq = Q.mul(parentQ, lq);
    nodeWorldQ[idx] = wq;
    (n.children || []).forEach(c => walk(c, wq));
  };
  sceneRoots.forEach(r => walk(r, Q.id()));
  for (const b of bones.values()) b.restWorldQ = nodeWorldQ[b.idx];
  return { nodes, bones, parent, nodeWorldQ, skin };
}

// ── BONE_MAP_EXACT, verbatim from BANNON_v150.html ~line 16538 ────────────────────────────
const BONE_MAP_EXACT = [
  [['mixamorigLeftShoulder','LeftShoulder','shoulder_l','clavicle_l','L_Clavicle'],   'chest','shL'],
  [['mixamorigRightShoulder','RightShoulder','shoulder_r','clavicle_r','R_Clavicle'], 'chest','shR'],
  [['mixamorigLeftArm','LeftArm','upperarm_l','UpperArm_L'],     'shL','elL'],
  [['mixamorigRightArm','RightArm','upperarm_r','UpperArm_R'],   'shR','elR'],
  [['mixamorigLeftForeArm','LeftForeArm','lowerarm_l','ForeArm_L'],   'elL','haL'],
  [['mixamorigRightForeArm','RightForeArm','lowerarm_r','ForeArm_R'], 'elR','haR'],
  [['mixamorigLeftHand','LeftHand','hand_l','Hand_L'],   'wrL','haL'],
  [['mixamorigRightHand','RightHand','hand_r','Hand_R'], 'wrR','haR'],
  [['mixamorigLeftUpLeg','LeftUpLeg','thigh_l','UpLeg_L'],   'hipL','knL'],
  [['mixamorigRightUpLeg','RightUpLeg','thigh_r','UpLeg_R'], 'hipR','knR'],
  [['mixamorigLeftLeg','LeftLeg','calf_l','Leg_L'],   'knL','ftL'],
  [['mixamorigRightLeg','RightLeg','calf_r','Leg_R'], 'knR','ftR'],
  [['mixamorigLeftFoot','LeftFoot','foot_l','Foot_L'],   'ankL','ftL'],
  [['mixamorigRightFoot','RightFoot','foot_r','Foot_R'], 'ankR','ftR'],
  [['mixamorigSpine','Spine','spine_01'],   'pelvis','spineMid'],
  [['mixamorigSpine1','Spine1','spine_02'], 'spineLow','chest'],
  [['mixamorigSpine2','Spine2','spine_03','Chest'], 'spineMid','chest'],
  [['mixamorigNeck','Neck','neck_01'],      'chest','head'],
  [['mixamorigHead','Head','head_01'],      'neck','head']
];
const normKey = (s) => String(s || '').toLowerCase().replace(/[^a-z0-9]/g, '');
function bindMapped(skel) {
  const byNorm = new Map();
  for (const b of skel.bones.values()) byNorm.set(normKey(b.name), b);
  const taken = new Set(); const mapped = [];
  for (const [cands, fromJ, toJ] of BONE_MAP_EXACT) {
    let b = null;
    for (const cn of cands) { const hit = byNorm.get(normKey(cn)); if (hit && !taken.has(hit)) { b = hit; break; } }
    if (b) { taken.add(b); mapped.push({ bone: b, fromJ, toJ, isLimb: (toJ !== 'chest' && toJ !== 'head') }); }
  }
  for (const mp of mapped) {
    const b = mp.bone;
    const kids = b.children.length ? b.children : b.allChildren;
    if (kids.length) {
      const ch = skel.nodes[kids[0]];
      const p = ch.translation ? [...ch.translation] : [0, 0, 0];
      if (V3.dot(p, p) > 1e-9) mp.localFwd = V3.norm(p);
    }
  }
  return mapped;
}

// ── physics poses ─────────────────────────────────────────────────────────────────────────
function extractPOSE() {
  const html = fs.readFileSync(path.join(REPO, 'BANNON_v150.html'), 'utf8');
  const m = html.match(/const POSE = (\{[\s\S]*?\n\});/);
  if (!m) throw new Error('POSE table not found in BANNON_v150.html');
  return (new Function('return (' + m[1] + ')'))();
}
function fillPose(p) { // verbatim _fillPose (+ poseGetup's neck derivation)
  const lerp3 = (a, b, t) => [a[0]+(b[0]-a[0])*t, a[1]+(b[1]-a[1])*t, a[2]+(b[2]-a[2])*t];
  const add3 = (a, b) => [a[0]+b[0], a[1]+b[1], a[2]+b[2]];
  if (!p.spineLow) p.spineLow = lerp3(p.pelvis, p.chest, 0.33);
  if (!p.spineMid) p.spineMid = lerp3(p.pelvis, p.chest, 0.66);
  if (!p.clavL) p.clavL = lerp3(p.chest, p.shL, 0.35);
  if (!p.clavR) p.clavR = lerp3(p.chest, p.shR, 0.35);
  if (!p.scapL) p.scapL = add3(p.clavL, [-0.04,-0.03,0.05]);
  if (!p.scapR) p.scapR = add3(p.clavR, [-0.04,-0.03,-0.05]);
  if (!p.faTwL) p.faTwL = lerp3(p.elL, p.haL, 0.5);
  if (!p.faTwR) p.faTwR = lerp3(p.elR, p.haR, 0.5);
  if (!p.wrL) p.wrL = lerp3(p.elL, p.haL, 0.85);
  if (!p.wrR) p.wrR = lerp3(p.elR, p.haR, 0.85);
  if (!p.ankL) p.ankL = lerp3(p.knL, p.ftL, 0.75);
  if (!p.ankR) p.ankR = lerp3(p.knR, p.ftR, 0.75);
  if (!p.neck && p.chest && p.head) p.neck = lerp3(p.chest, p.head, 0.52);
  return p;
}
function samplePose(clip, t) { // verbatim engine samplePose (smoothstep)
  const ks = clip.keys; if (!ks || !ks.length) return null;
  if (ks.length === 1 || t <= ks[0].t) return ks[0].pose;
  const last = ks[ks.length - 1]; if (t >= last.t) return last.pose;
  let i = 0; while (i < ks.length - 1 && ks[i+1].t < t) i++;
  const a = ks[i], b = ks[i+1]; const span = (b.t - a.t) || 1e-6;
  let f = (t - a.t) / span; f = f * f * (3 - 2 * f);
  const out = {};
  for (const j in a.pose) { const pa = a.pose[j], pb = b.pose[j] || pa;
    out[j] = [pa[0]+(pb[0]-pa[0])*f, pa[1]+(pb[1]-pa[1])*f, pa[2]+(pb[2]-pa[2])*f]; }
  return out;
}

// ── the retarget loop (engine's updateFighterModel aim block, iterated to convergence) ────
function runRetarget(skel, mapped, pose, opts) {
  const { attacking = false, armLeash = 0.25, frames = 40, pole = false } = opts || {};
  const DEG = Math.PI / 180, LIM_LIMB = 170 * DEG, LIM_SPINE = 88 * DEG;
  const curQ = new Map();
  for (const b of skel.bones.values()) curQ.set(b.idx, [...b.restQ]);
  const worldQOf = (boneIdx) => {
    const chain = [];
    let i = boneIdx;
    while (i >= 0) { chain.unshift(i); i = skel.parent[i]; }
    let q = Q.id();
    for (const ni of chain) {
      const lq = curQ.has(ni) ? curQ.get(ni)
        : (skel.nodes[ni].rotation ? [...skel.nodes[ni].rotation] : Q.id());
      q = Q.mul(q, lq);
    }
    return q;
  };
  const report = { perBone: {} };
  for (let fr = 0; fr < frames; fr++) {
    for (const mp of mapped) {
      const b = mp.bone;
      if (!mp.localFwd) {
        curQ.set(b.idx, Q.slerp(curQ.get(b.idx), b.restQ, 0.3));
        continue;
      }
      const a = pose[mp.fromJ], bb = pose[mp.toJ];
      if (!a || !bb) continue;
      const seg = V3.sub(bb, a);
      if (V3.dot(seg, seg) < 1e-6) continue;
      const dir = V3.norm(seg);
      const parQ = b.parent >= 0 ? worldQOf(b.parent) : Q.id();
      const dl = Q.apply(Q.inv(parQ), dir);
      const rfl = Q.apply(b.restQ, mp.localFwd);
      // Engine line 17376-17384: _aimLocal ONLY for limbs (isLimb && STABLE_LIMB_AIM);
      // non-limbs (Spine1/Spine2/Neck) use setFromUnitVectors (swing-only).
      // POLE MODE: limb with a calibrated chain aims at the bend-plane pole instead.
      let qd;
      if (mp.isLimb && pole && mp.chain && mp.poleRest) {
        const S = pose[mp.chain[0]], E = pose[mp.chain[1]], W = pose[mp.chain[2]];
        const plA = V3.sub(E, S), plB = V3.sub(W, S);
        const plN = V3.cross(plA, plB);
        // BLENDED POLE: the bend-plane normal is ill-conditioned for near-straight limbs
        // (small bend -> the normal whips with joint noise), and the hard straight/bent
        // threshold in FIX_DESIGN.md switches the pole discontinuously. Blend by the bend
        // angle instead: sin(theta) = |cross| / (|SE|*|SW|); w = smoothstep(sin, .05, .35)
        // — rest pole below ~3 deg of bend, full bend pole above ~20 deg. Scale-invariant
        // across arms and legs.
        const la = V3.len(plA), lb = V3.len(plB);
        const sinTh = (la * lb > 1e-9) ? V3.len(plN) / (la * lb) : 0;
        let w = (sinTh - 0.05) / 0.30; w = w < 0 ? 0 : (w > 1 ? 1 : w);
        w = w * w * (3 - 2 * w);
        if (w <= 0) { qd = aimPole(rfl, dl, mp.poleRest, mp.poleRest); }
        else {
          const plP = Q.apply(Q.inv(parQ), V3.norm(plN));
          const blend = V3.norm([mp.poleRest[0] * (1 - w) + plP[0] * w,
                                 mp.poleRest[1] * (1 - w) + plP[1] * w,
                                 mp.poleRest[2] * (1 - w) + plP[2] * w]);
          qd = aimPole(rfl, dl, mp.poleRest, blend);
        }
      } else {
        qd = mp.isLimb ? aimLocal(rfl, dl) : setFromUnitVectors(rfl, dl);
      }
      let qw = Q.mul(qd, b.restQ);
      const preClamp = Q.angle(qw, b.restQ);
      qw = clampQ(qw, b.restQ, mp.isLimb ? LIM_LIMB : LIM_SPINE);
      const isArm = (mp.toJ === 'elL' || mp.toJ === 'haL' || mp.toJ === 'elR' || mp.toJ === 'haR');
      if (isArm && !attacking) qw = Q.slerp(qw, b.restQ, armLeash);
      const slerpK = mp.isLimb ? 0.4 : 0.3;
      curQ.set(b.idx, Q.slerp(curQ.get(b.idx), qw, slerpK));
      if (fr === frames - 1) {
        report.perBone[b.name] = {
          dl: dl.map(x => +x.toFixed(3)), up: upChoiceOf(dl), upMargin: +upMarginOf(dl).toFixed(3),
          preClampDeg: +preClamp.toFixed(1),
          targetQ: qw.map(x => +x.toFixed(4)),
        };
      }
    }
  }
  const fwd = [1, 0, 0];
  // posed bone world POSITIONS (model space): walk down from the scene root with rest
  // translations + current (retargeted) local quats — the retarget never moves positions,
  // only orientations, so this is exactly the engine's posed skeleton up to a rigid
  // transform (container placement) and the uniform fit scale, neither of which affects
  // bend DIRECTIONS.
  const posedPos = {};
  {
    const sceneRoots = ((skel.nodes && null) || null);
    const roots = [];
    // roots = nodes with no parent
    for (let i = 0; i < skel.nodes.length; i++) if (skel.parent[i] < 0) roots.push(i);
    const walkP = (idx, pq, pp) => {
      const n = skel.nodes[idx];
      const lq = curQ.has(idx) ? curQ.get(idx) : (n.rotation ? [...n.rotation] : Q.id());
      const lp = n.translation ? [...n.translation] : [0, 0, 0];
      const wq = Q.mul(pq, lq);
      const wp = V3.add(pp, Q.apply(pq, lp));
      if (skel.bones.has(idx)) posedPos[skel.bones.get(idx).name] = wp;
      (n.children || []).forEach(c => walkP(c, wq, wp));
    };
    roots.forEach(r => walkP(r, Q.id(), [0, 0, 0]));
  }
  report.posedPos = posedPos;
  for (const mp of mapped) {
    const b = mp.bone;
    const wq = worldQOf(b.idx);
    const axX = Q.apply(wq, [1, 0, 0]), axY = Q.apply(wq, [0, 1, 0]), axZ = Q.apply(wq, [0, 0, 1]);
    const rec = report.perBone[b.name] || (report.perBone[b.name] = {});
    rec.fromJ = mp.fromJ; rec.toJ = mp.toJ; rec.isLimb = mp.isLimb;
    rec.localFwd = mp.localFwd ? mp.localFwd.map(x => +x.toFixed(3)) : null;
    rec.localQ = curQ.get(b.idx).map(x => +x.toFixed(4));
    rec.restQ = b.restQ.map(x => +x.toFixed(4));
    rec.worldQ = wq.map(x => +x.toFixed(4));
    rec.axisX = axX.map(x => +x.toFixed(3)); rec.axisY = axY.map(x => +x.toFixed(3)); rec.axisZ = axZ.map(x => +x.toFixed(3));
    rec.XvsFwd = +V3.ang(axX, fwd).toFixed(1);
    rec.degFromRest = +Q.angle(curQ.get(b.idx), b.restQ).toFixed(1);
    const qrel = Q.mul(wq, Q.inv(b.restWorldQ));
    const longAx = mp.localFwd ? V3.norm(Q.apply(wq, mp.localFwd)) : [0, 1, 0];
    const tw = 2 * Math.atan2(qrel[0]*longAx[0] + qrel[1]*longAx[1] + qrel[2]*longAx[2], qrel[3]) * 180 / Math.PI;
    rec.twistDeg = +tw.toFixed(1);
    const restX = Q.apply(b.restWorldQ, [1, 0, 0]);
    rec.restXvsFwd = +V3.ang(restX, fwd).toFixed(1);
    rec.dRest = +(rec.XvsFwd - rec.restXvsFwd).toFixed(1);
  }
  return report;
}

function bendDir(pose, a, mid, b) {
  const A = pose[a], M = pose[mid], B = pose[b];
  if (!A || !M || !B) return null;
  const AB = V3.sub(B, A); const L2 = V3.dot(AB, AB) || 1e-9;
  const t = Math.max(0, Math.min(1, V3.dot(V3.sub(M, A), AB) / L2));
  const closest = V3.add(A, V3.scale(AB, t));
  const off = V3.sub(M, closest); const mag = V3.len(off);
  if (mag < 1e-4) return { mag: 0, fwd: 0, up: 0, left: 0 };
  const o = V3.norm(off);
  return { mag: +mag.toFixed(3), fwd: +V3.dot(o, [1, 0, 0]).toFixed(2),
           up: +V3.dot(o, [0, 1, 0]).toFixed(2), left: +V3.dot(o, [0, 0, 1]).toFixed(2) };
}

function main() {
  const glbName = process.argv[2] || 'BANNON_rigged.glb';
  const outSuffix = process.argv[3] || '';
  const poleMode = process.argv[4] || 'bind'; // bind | stance | bind-noshoulder | stance-noshoulder
  console.log('POLE MODE: ' + poleMode);
  const gltf = parseGLB(path.join(REPO, 'assets/models/' + glbName));
  console.log('GLB: ' + glbName);
  const skel = buildSkeleton(gltf);
  const mapped = bindMapped(skel);
  // POSE loads before calibration: the anatomical mode needs the stance pose.
  const POSE0 = extractPOSE();
  const stancePose = fillPose(JSON.parse(JSON.stringify(POSE0.stance)));
  const calOpts = { noShoulder: poleMode.indexOf('noshoulder') >= 0,
                    stancePose: poleMode.indexOf('stance') === 0 ? stancePose : null };
  const calibrated = calibratePoles(skel, mapped, calOpts);
  console.log('GLB bones: ' + skel.bones.size + ', mapped: ' + mapped.length);
  console.log('pole chains calibrated: ' + (calibrated.join(', ') || 'NONE'));
  console.log('bones with poleRest: ' + mapped.filter(m => m.poleRest).map(m => m.bone.name.replace('mixamorig', '')).join(' '));
  console.log('mapped: ' + mapped.map(m => m.bone.name.replace('mixamorig', '') + '(' + m.fromJ + '->' + m.toJ + ')').join(' '));
  const noFwd = mapped.filter(m => !m.localFwd).map(m => m.bone.name);
  console.log('mapped bones with NO localFwd (engine holds rest): ' + (noFwd.join(', ') || 'none'));
  const scaled = gltf.nodes.filter(n => n.scale && n.scale.some(s => Math.abs(s - 1) > 1e-6));
  console.log('nodes with non-unit scale (affects position walk): ' + scaled.length);
  console.log('rest forward in parent space (rfl) per mapped bone:');
  for (const mp of mapped) {
    if (!mp.localFwd) { console.log('  ' + mp.bone.name.replace('mixamorig', '').padEnd(16) + ' (no localFwd)'); continue; }
    const rfl = Q.apply(mp.bone.restQ, mp.localFwd);
    console.log('  ' + mp.bone.name.replace('mixamorig', '').padEnd(16) + ' localFwd=[' + mp.localFwd.map(x => x.toFixed(2)).join(',') + '] rfl=[' + rfl.map(x => x.toFixed(2)).join(',') + ']');
  }

  const POSE = POSE0;
  const smooth = (t) => t * t * (3 - 2 * t);
  const lerpPose = (A, B, e) => {
    const out = {};
    for (const j in A) out[j] = [A[j][0]+(B[j][0]-A[j][0])*e, A[j][1]+(B[j][1]-A[j][1])*e, A[j][2]+(B[j][2]-A[j][2])*e];
    return out;
  };
  const getupPose = fillPose(lerpPose(POSE.kneel, POSE.rising, smooth(0.606)));
  const guardPose = fillPose(JSON.parse(JSON.stringify(POSE.stance)));
  const goreClip = JSON.parse(fs.readFileSync(path.join(REPO, 'assets/moves/clips/AKI_SPEAR_P1.json'), 'utf8'));
  const gorePose = (ph) => fillPose(samplePose(goreClip, ph * (goreClip.dur || 1)));

  const poses = {
    getup: { pose: getupPose, attacking: false, label: 'GETUP mid kneel->rising (e=0.66)' },
    gore45: { pose: gorePose(0.45), attacking: false, label: 'GORE contact phase 0.45 (studio/leash)' },
    gore45atk: { pose: gorePose(0.45), attacking: true, label: 'GORE contact phase 0.45 (real attack, no leash)' },
    guard: { pose: guardPose, attacking: false, label: 'GUARD stance (POSE.stance)' },
  };
  const results = {};
  const LIMB_NAMES = ['LeftArm','RightArm','LeftForeArm','RightForeArm','LeftHand','RightHand','LeftUpLeg','RightUpLeg','LeftLeg','RightLeg','LeftFoot','RightFoot'];
  for (const [key, spec] of Object.entries(poses)) {
    const rep = runRetarget(skel, mapped, spec.pose, { attacking: spec.attacking });
    rep.label = spec.label;
    const repPole = runRetarget(skel, mapped, spec.pose, { attacking: spec.attacking, pole: true });
    repPole.label = spec.label + ' [POLE]';
    results[key + '_pole'] = repPole;
    rep.bends = {
      elbowL: bendDir(spec.pose, 'shL', 'elL', 'haL'), elbowR: bendDir(spec.pose, 'shR', 'elR', 'haR'),
      kneeL: bendDir(spec.pose, 'hipL', 'knL', 'ftL'), kneeR: bendDir(spec.pose, 'hipR', 'knR', 'ftR'),
    };
    // MODEL bends: same bendDir formula, but on the retargeted MODEL bone positions
    // (shoulder=Arm origin, elbow=ForeArm origin, wrist=Hand origin, hip=UpLeg origin,
    // knee=Leg origin, ankle=Foot origin). If the retarget preserved the bend plane,
    // these match the physics bends above; a mismatch = the model bends the wrong way.
    const pp = rep.posedPos;
    const bendP = (a, m, b) => {
      if (!pp[a] || !pp[m] || !pp[b]) return null;
      return bendDir({ A: pp[a], M: pp[m], B: pp[b] }, 'A', 'M', 'B');
    };
    rep.modelBends = {
      elbowL: bendP('mixamorig:LeftArm', 'mixamorig:LeftForeArm', 'mixamorig:LeftHand'),
      elbowR: bendP('mixamorig:RightArm', 'mixamorig:RightForeArm', 'mixamorig:RightHand'),
      kneeL: bendP('mixamorig:LeftUpLeg', 'mixamorig:LeftLeg', 'mixamorig:LeftFoot'),
      kneeR: bendP('mixamorig:RightUpLeg', 'mixamorig:RightLeg', 'mixamorig:RightFoot'),
    };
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
    }
    results[key] = rep;
    console.log('\n=== ' + spec.label + ' ===');
    console.log('POLE COMPARISON (dRest / twist, baseline -> pole; dRest near 0 = untwisted):');
    console.log('bone                  dRest_old  dRest_pole  twist_old  twist_pole  XvsFwd_old  XvsFwd_pole');
    for (const name of Object.keys(rep.perBone).sort()) {
      const r = rep.perBone[name], rp = repPole.perBone[name];
      const short = name.replace('mixamorig:', '').replace('mixamorig', '');
      if (!LIMB_NAMES.includes(short) && !short.includes('Shoulder')) continue;
      const f = (v) => (v >= 0 ? '+' + v : String(v));
      console.log(short.padEnd(20) +
        f(r.dRest).padStart(10) + f(rp.dRest).padStart(12) +
        f(r.twistDeg).padStart(11) + f(rp.twistDeg).padStart(12) +
        String(r.XvsFwd).padStart(12) + String(rp.XvsFwd).padStart(13));
    }
    console.log('MODEL bends baseline: ' + JSON.stringify(rep.modelBends));
    console.log('MODEL bends pole    : ' + JSON.stringify(repPole.modelBends));
    console.log('physics bends (expect elbows fwd<0/up<0, knees fwd>0): ' + JSON.stringify(rep.bends));
    console.log('MODEL bends    (same formula on retargeted bone positions): ' + JSON.stringify(rep.modelBends));
    console.log('bone                  XvsFwd  dRest  twist  fromRest  up  upMarg  preClamp');
    for (const name of Object.keys(rep.perBone).sort()) {
      const r = rep.perBone[name];
      console.log((name.replace('mixamorig', '')).padEnd(20) +
        String(r.XvsFwd).padStart(7) + String(r.dRest >= 0 ? '+' + r.dRest : r.dRest).padStart(7) +
        String(r.twistDeg).padStart(7) + String(r.degFromRest).padStart(9) +
        String(r.up || '-').padStart(4) + String(r.upMargin != null ? r.upMargin : '-').padStart(8) +
        String(r.preClampDeg != null ? r.preClampDeg : '-').padStart(10));
    }
  }
  console.log('\n=== GORE PHASE SWEEP (XvsFwd per phase; jump = |adjacent delta|) ===');
  const phases = [0.35, 0.40, 0.45, 0.50, 0.55];
  const series = {};
  const seriesPole = {};
  for (const ph of phases) {
    const rep = runRetarget(skel, mapped, gorePose(ph), { attacking: false });
    results['gore_ph' + String(ph).replace('.', '')] = rep;
    for (const [name, r] of Object.entries(rep.perBone)) {
      (series[name] = series[name] || []).push({ ph, x: r.XvsFwd, up: r.up, upMargin: r.upMargin });
    }
    const repP = runRetarget(skel, mapped, gorePose(ph), { attacking: false, pole: true });
    results['gore_ph' + String(ph).replace('.', '') + '_pole'] = repP;
    for (const [name, r] of Object.entries(repP.perBone)) {
      (seriesPole[name] = seriesPole[name] || []).push({ ph, x: r.XvsFwd });
    }
  }
  console.log('SWEEP maxJump comparison (baseline -> pole; lower = smoother roll):');
  {
    const mjOf = (pts) => { let mj = 0; for (let i = 1; i < pts.length; i++) mj = Math.max(mj, Math.abs(pts[i].x - pts[i-1].x)); return mj; };
    const rows = [];
    for (const name of Object.keys(series)) {
      const b = mjOf(series[name]), p = seriesPole[name] ? mjOf(seriesPole[name]) : null;
      rows.push({ name: name.replace('mixamorig:', ''), b, p });
    }
    rows.sort((a, b2) => b2.b - a.b);
    for (const r of rows.slice(0, 14)) {
      console.log(r.name.padEnd(20) + ' baseline=' + r.b.toFixed(1) + '  pole=' + (r.p == null ? '-' : r.p.toFixed(1)));
    }
  }
  const jumps = [];
  for (const [name, pts] of Object.entries(series)) {
    let mj = 0, at = null;
    for (let i = 1; i < pts.length; i++) {
      const j = Math.abs(pts[i].x - pts[i-1].x);
      if (j > mj) { mj = j; at = pts[i-1].ph + '->' + pts[i].ph + ' (up ' + pts[i-1].up + '->' + pts[i].up + ')'; }
    }
    jumps.push({ name, mj, at, xs: pts.map(p => p.x) });
  }
  jumps.sort((a, b) => b.mj - a.mj);
  for (const j of jumps.slice(0, 14)) {
    console.log(j.name.replace('mixamorig', '').padEnd(20) + ' maxJump=' + j.mj.toFixed(1) + ' at ' + j.at +
      '  series=[' + j.xs.map(x => x.toFixed(0)).join(', ') + ']');
  }
  console.log('\n=== _aimLocal UNIT TEST (twist about target axis, 2-deg steps) ===');
  const twistOf = (q, t) => 2 * Math.atan2(q[0]*t[0]+q[1]*t[1]+q[2]*t[2], q[3]) * 180 / Math.PI;
  const sweep = (label, fwd, gen) => {
    let prev = null, maxJump = 0, at = null;
    for (let i = 0; i <= 360; i += 2) {
      const t = V3.norm(gen(i * Math.PI / 180));
      const q = aimLocal(fwd, t);
      let roll = twistOf(q, t);
      if (prev !== null) {
        while (roll - prev > 180) roll -= 360;
        while (roll - prev < -180) roll += 360;
        const j = Math.abs(roll - prev);
        if (j > maxJump) { maxJump = j; at = i; }
      }
      prev = roll;
    }
    console.log(label.padEnd(28) + ' maxJump=' + maxJump.toFixed(1) + ' deg at target ' + at + ' deg');
    return { maxJumpDeg: +maxJump.toFixed(1), maxJumpAtDeg: at };
  };
  const unit = {};
  unit.downFwd_targetXY = sweep('downFwd_targetXY', [0, -1, 0], a => [Math.cos(a), Math.sin(a), 0]);
  unit.downFwd_targetYZ = sweep('downFwd_targetYZ', [0, -1, 0], a => [0, Math.sin(a), Math.cos(a)]);
  unit.downFwd_targetXZ = sweep('downFwd_targetXZ', [0, -1, 0], a => [Math.cos(a), -0.15, Math.sin(a)]);
  const armFwd = V3.norm([0.3, -0.9, 0.32]);
  unit.armFwd_targetYZ = sweep('armFwd_targetYZ', armFwd, a => [0, Math.sin(a), Math.cos(a)]);
  unit.armFwd_targetXY = sweep('armFwd_targetXY', armFwd, a => [Math.cos(a), Math.sin(a), 0]);
  for (const mp of mapped) {
    if (!mp.localFwd || !/arm|fore|upleg|leg/i.test(mp.bone.name)) continue;
    const rfl = Q.apply(mp.bone.restQ, mp.localFwd);
    unit['live_' + mp.bone.name.replace('mixamorig', '')] =
      sweep('live_' + mp.bone.name.replace('mixamorig', ''), rfl, a => [0, Math.sin(a), Math.cos(a)]);
  }
  fs.writeFileSync(path.join(OUTD, 'replica_results_pole' + outSuffix + '.json'), JSON.stringify({ glb: glbName, results, unit }, null, 1));
  console.log('\nwrote replica_results_pole' + outSuffix + '.json');
}
main();
