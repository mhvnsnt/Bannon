'use strict';
// rotation_frame_search.js — brute-force the 2K26 clip rotation convention.
//
// The FK bake (bannon-movement/fix/fk-bake-2k.js) is BLOCKED: the CM Punk GLB
// bind pose is inverted under plain glTF FK (head 0.40 m, feet 2.07 m) and
// motion 24 frame-0 rotations match neither the GLB rest Euler nor zero, so
// the first FK attempt gave median head height -0.19 m. This script searches
// the convention space and scores each candidate against the KNOWN motion 24
// heights (STUDY_2K §3: frame 0 standing, hips 94.58 cm; frame 69 contact,
// hips 3.3 cm, body on the mat).
//
// Search space (288 candidates):
//   Euler order:      6 (XYZ, XZY, YXZ, YZX, ZXY, ZYX — intrinsic)
//   Translation frame: GLB as-is vs flipped (x,-y,-z) — the converter's
//                     180°-about-X frame; GLB rest translations are in the
//                     inverted frame, clip positions are game-frame heights
//   Rotation conjugation: none vs (rx,-ry,-rz) — same 180°-about-X
//   Side conjugation: none vs left-only vs right-only vs both — the clip's
//                     L/R Euler triples differ by x/z sign flips (mirror
//                     signature: L [1.062,-1.307,-0.266] vs R [-1.091,-1.327,
//                     0.344] at the clavicles; hinge joints identical), so
//                     the two sides' local frames are Y-mirrored. A Y180
//                     conjugation maps (rx,ry,rz) -> (-rx,ry,-rz).
//   Rotation mode:    abs (clip Euler is the local rotation) vs
//                     delta-rest-first (q = rest * clip) vs
//                     delta-clip-first (q = clip * rest)
// When translations are flipped, rest quaternions are conjugated too
// (q' = X180 * q * X180^-1) so the whole skeleton lives in one frame.
//
// Scoring (motion 24, metres, lower is better):
//   frame 0:  |footL_y| + |footR_y| + |head_y - 1.80|
//   frame 69: |footL_y| + |footR_y| + max(0, head_y - 0.60)
// The right candidate scores near 0; wrong ones score 1 m+.
const fs = require('node:fs');
const path = require('node:path');
const TOOLS = '/home/hatch/workspace/bannon-2k26-clip-link/aurora/animation-toolchain-src/animation-toolchain/animation/tools';
const { parse } = require(path.join(TOOLS, 'clips-layout'));
const { parseClipsRecordBuffer } = require(path.join(TOOLS, 'clips-codec/parse-clips-record'));
const { evalGroup } = require(path.join(TOOLS, 'clips-codec/eval-group'));
const SAMPLES = '/home/hatch/workspace/bannon-2k26-clip-link/samples';
const GLB = '/home/hatch/workspace/bannon-2k26-models/converted/cm_punk__default_attire.glb';

// ---- quat/vec math (from fk-bake-2k.js) ----
function qMul(a, b){
  return [a[3]*b[0]+a[0]*b[3]+a[1]*b[2]-a[2]*b[1],
          a[3]*b[1]-a[0]*b[2]+a[1]*b[3]+a[2]*b[0],
          a[3]*b[2]+a[0]*b[1]-a[1]*b[0]+a[2]*b[3],
          a[3]*b[3]-a[0]*b[0]-a[1]*b[1]-a[2]*b[2]];
}
function qAxisAngle(ax, ang){ const s = Math.sin(ang/2); return [ax[0]*s, ax[1]*s, ax[2]*s, Math.cos(ang/2)]; }
const AXES = { X: [1,0,0], Y: [0,1,0], Z: [0,0,1] };
function eulerToQuat(e, order){ // intrinsic: q = q_axis0 * q_axis1 * q_axis2
  let q = qAxisAngle(AXES[order[0]], e['XYZ'.indexOf(order[0])]);
  q = qMul(q, qAxisAngle(AXES[order[1]], e['XYZ'.indexOf(order[1])]));
  q = qMul(q, qAxisAngle(AXES[order[2]], e['XYZ'.indexOf(order[2])]));
  return q;
}
function qRot(q, v){
  const u = [q[0], q[1], q[2]], s = q[3];
  const cx = u[1]*v[2]-u[2]*v[1], cy = u[2]*v[0]-u[0]*v[2], cz = u[0]*v[1]-u[1]*v[0];
  const tx = 2*cx, ty = 2*cy, tz = 2*cz;
  return [v[0] + s*tx + (u[1]*tz-u[2]*ty),
          v[1] + s*ty + (u[2]*tx-u[0]*tz),
          v[2] + s*tz + (u[0]*ty-u[1]*tx)];
}
const X180 = qAxisAngle([1,0,0], Math.PI); // 180 deg about X
const X180_INV = [X180[0], X180[1], X180[2], -X180[3]]; // conj of unit quat
function conjQuat(q){ return qMul(qMul(X180, q), X180_INV); }
function flipVec(v){ return [v[0], -v[1], -v[2]]; }
function flipEuler(e){ return [e[0], -e[1], -e[2]]; }
function mirrorEuler(e){ return [-e[0], e[1], -e[2]]; } // Y180 conjugation

// ---- GLB skeleton ----
const glb = fs.readFileSync(GLB);
const c0len = glb.readUInt32LE(12);
const gj = JSON.parse(glb.toString('utf8', 20, 20 + c0len));
const nodes = gj.nodes;
const byName = {};
nodes.forEach((n, i) => { if (n.name) byName[n.name] = i; });
const parent = new Array(nodes.length).fill(-1);
nodes.forEach((n, i) => { (n.children || []).forEach(c => { parent[c] = i; }); });
function restT(name){ const n = nodes[byName[name]]; return (n && n.translation) || [0, 0, 0]; }
function restQ(name){ const n = nodes[byName[name]]; return (n && n.rotation) || [0, 0, 0, 1]; }

// ---- clip decode (from fk-bake-2k.js) ----
const RIG26 = ['base','J_Hips','J_Spine1','J_Spine2','J_Chest','J_Neck','J_Head',
  'J_Clavicle_L','J_Shoulder_L','J_Elbow_L','J_Wrist_L','J_Clavicle_R','J_Shoulder_R','J_Elbow_R','J_Wrist_R',
  'J_Leg_L','J_Knee_L','J_Foot_L','J_Toe_L','J_Leg_R','J_Knee_R','J_Foot_R','J_Toe_R',
  'vector','J_Root','J_anim_origin'];
function decodeRecord(file, motionId){
  const bytes = fs.readFileSync(file);
  const layout = parse(bytes, { includeRaw: true });
  for (const rec of layout.records){
    const mid = bytes.readUInt32LE(rec.offset + 0x08);
    if (mid !== motionId) continue;
    const dec = parseClipsRecordBuffer(bytes, rec.index);
    const stream = bytes.subarray(dec.base, dec.base + dec.group.bytes);
    const decode = (ti, g) => {
      if (ti*6 + g*3 + 2 >= dec.rec.raw.group78.length) return null;
      const descs = [0, 1, 2].map(a => {
        const item = dec.rec.raw.group78[ti*6 + g*3 + a];
        return { scale: Buffer.from(item.hex.slice(0, 2), 'hex').readInt8(0), width: parseInt(item.hex.slice(2, 4), 16), rest: item.candidate.f32le[1] };
      });
      return evalGroup(stream, dec.bones[ti].groups[g], descs, rec.frameValue);
    };
    const tracks = {};
    for (let ti = 0; ti < rec.trackIdentifiers.length; ti++){
      tracks[RIG26[ti] || ('track' + ti)] = { pos: decode(ti, 0), rot: decode(ti, 1) };
    }
    return { frames: rec.frameValue, fps: rec.fps || 60, tracks };
  }
  throw new Error('motion ' + motionId + ' not found in ' + file);
}

// ---- parameterized FK ----
function chainTo(name){
  const out = [];
  let i = byName[name];
  while (i !== undefined && i >= 0){ out.unshift(nodes[i].name); i = parent[i]; }
  return out;
}
const SCORE_JOINTS = ['J_Head', 'J_Foot_L', 'J_Foot_R', 'J_Hips', 'J_Toe_L', 'J_Toe_R'];
const CHAINS = {};
for (const j of SCORE_JOINTS) CHAINS[j] = chainTo(j);

function fkJoint(joint, frame, tracks, cand){
  const chain = CHAINS[joint];
  let p = [0, 0, 0], q = [0, 0, 0, 1];
  for (const name of chain){
    const tr = tracks[name] || {};
    let lp;
    if (tr.pos) lp = tr.pos[frame]; // clip positions are game-frame cm
    else {
      const rt = restT(name);
      lp = [rt[0]*100, rt[1]*100, rt[2]*100];
      if (cand.flipT) lp = flipVec(lp);
    }
    let lq;
    if (tr.rot){
      let e = tr.rot[frame];
      if (cand.conjR) e = flipEuler(e);
      // per-side Y-mirror conjugation (left/right local frames are mirrored)
      const side = name.endsWith('_L') ? 'L' : (name.endsWith('_R') ? 'R' : '');
      if ((cand.sideConj === 'L' && side === 'L') ||
          (cand.sideConj === 'R' && side === 'R') ||
          cand.sideConj === 'both') e = mirrorEuler(e);
      const eq = eulerToQuat(e, cand.order);
      if (cand.mode === 'abs') lq = eq;
      else if (cand.mode === 'delta-rest-first'){
        const rq = cand.flipT ? conjQuat(restQ(name)) : restQ(name);
        lq = qMul(rq, eq);
      } else { // delta-clip-first
        const rq = cand.flipT ? conjQuat(restQ(name)) : restQ(name);
        lq = qMul(eq, rq);
      }
    } else {
      lq = cand.flipT ? conjQuat(restQ(name)) : restQ(name);
    }
    const r = qRot(q, lp);
    p = [p[0]+r[0], p[1]+r[1], p[2]+r[2]];
    q = qMul(q, lq);
  }
  return p; // cm, clip space
}

function scoreCandidate(cand, m24){
  // frame 0 (standing) + frame 69 (contact), root-relative (subtract root XZ
  // at that frame; root Y is 0 in match clips).
  let score = 0;
  const detail = {};
  for (const [frame, tag] of [[0, 'f0'], [69, 'f69']]){
    const root = m24.tracks['J_Root'].pos[frame];
    const pos = {};
    for (const j of SCORE_JOINTS){
      const w = fkJoint(j, frame, m24.tracks, cand);
      pos[j] = [(w[0]-root[0])/100, w[1]/100, (w[2]-root[2])/100]; // m, root-relative
    }
    detail[tag] = { headY: +pos['J_Head'][1].toFixed(3),
      footLY: +pos['J_Foot_L'][1].toFixed(3), footRY: +pos['J_Foot_R'][1].toFixed(3),
      hipsY: +pos['J_Hips'][1].toFixed(3) };
    if (tag === 'f0'){
      // head JOINT target: hips 0.946 + spine1 0.065 + spine2 0.135 +
      // chest 0.135 + neck 0.226 = 1.507 m (NOT 1.80 — that's the head top).
      // Feet are ANKLE joints: ~0.10 m above the floor, not 0. Lean penalty:
      // the head's horizontal offset from the hips (a standing fighter's
      // torso is near-vertical; the first search's winner leaned 0.5 m).
      const lean = Math.hypot(pos['J_Head'][0] - pos['J_Hips'][0],
                              pos['J_Head'][2] - pos['J_Hips'][2]);
      score += Math.abs(pos['J_Foot_L'][1] - 0.10)
             + Math.abs(pos['J_Foot_R'][1] - 0.10)
             + Math.abs(pos['J_Head'][1] - 1.507)
             + lean;
      detail[tag].lean = +lean.toFixed(3);
    } else {
      score += Math.abs(pos['J_Foot_L'][1]) + Math.abs(pos['J_Foot_R'][1])
             + Math.max(0, pos['J_Head'][1] - 0.60);
    }
    // explosion guard: any scored joint > 3 m from the root = broken
    for (const j of SCORE_JOINTS){
      const d = Math.hypot(pos[j][0], pos[j][1], pos[j][2]);
      if (d > 3) score += 10;
    }
  }
  return { score, detail };
}

function main(){
  const m24 = decodeRecord(path.join(SAMPLES, "MotionArea_00023_00028.clips"), 25);
  console.log('motion 24: ' + m24.frames + 'f; hipsY f0=' + m24.tracks['J_Hips'].pos[0][1].toFixed(1) +
    'cm f69=' + m24.tracks['J_Hips'].pos[69][1].toFixed(1) + 'cm');
  const orders = ['XYZ', 'XZY', 'YXZ', 'YZX', 'ZXY', 'ZYX'];
  const modes = ['abs', 'delta-rest-first', 'delta-clip-first'];
  const sideConjs = ['none', 'L', 'R', 'both'];
  const results = [];
  for (const order of orders)
    for (const flipT of [false, true])
      for (const conjR of [false, true])
        for (const sideConj of sideConjs)
        for (const mode of modes){
          const cand = { order, flipT, conjR, sideConj, mode };
          const { score, detail } = scoreCandidate(cand, m24);
          results.push({ ...cand, score: +score.toFixed(3), detail });
        }
  results.sort((a, b) => a.score - b.score);
  console.log('\nTop 10 of ' + results.length + ' candidates (lower = better):');
  for (const r of results.slice(0, 10)){
    console.log(`  score=${r.score.toFixed(3)} order=${r.order} flipT=${r.flipT} conjR=${r.conjR} sideConj=${r.sideConj} mode=${r.mode} ` +
      `f0[head=${r.detail.f0.headY} footL=${r.detail.f0.footLY} footR=${r.detail.f0.footRY} hips=${r.detail.f0.hipsY}] ` +
      `f69[head=${r.detail.f69.headY} footL=${r.detail.f69.footLY} footR=${r.detail.f69.footRY} hips=${r.detail.f69.hipsY}]`);
  }
  const best = results[0];
  console.log('\nWorst 3:');
  for (const r of results.slice(-3)){
    console.log(`  score=${r.score.toFixed(3)} order=${r.order} flipT=${r.flipT} conjR=${r.conjR} sideConj=${r.sideConj} mode=${r.mode}`);
  }
  fs.writeFileSync(path.join(__dirname, 'rotation_frame_search_m25f0.json'),
    JSON.stringify({ best, top10: results.slice(0, 10), all: results }, null, 1));
  console.log('\nwrote rotation_frame_search_m25f0.json');
  if (best.score < 0.25) console.log('VERDICT: SOLVED — best candidate scores < 0.25 m total error');
  else if (best.score < 0.6) console.log('VERDICT: CLOSE — best candidate under 0.6 m, needs refinement');
  else console.log('VERDICT: UNSOLVED — no candidate fits; the convention is outside this search space');
}
main();
