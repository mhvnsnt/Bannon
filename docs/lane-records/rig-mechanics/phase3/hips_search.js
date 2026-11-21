'use strict';
// pose_dump.js — dump the full 26-joint pose for one rotation-frame candidate
// (default: the search's best) at motion 24 frames 0 and 69, so the pose
// shape can be inspected joint by joint.
const fs = require('node:fs');
const path = require('node:path');
const TOOLS = '/home/hatch/workspace/bannon-2k26-clip-link/aurora/animation-toolchain-src/animation-toolchain/animation/tools';
const { parse } = require(path.join(TOOLS, 'clips-layout'));
const { parseClipsRecordBuffer } = require(path.join(TOOLS, 'clips-codec/parse-clips-record'));
const { evalGroup } = require(path.join(TOOLS, 'clips-codec/eval-group'));
const SAMPLES = '/home/hatch/workspace/bannon-2k26-clip-link/samples';
const GLB = '/home/hatch/workspace/bannon-2k26-models/converted/cm_punk__default_attire.glb';

function qMul(a, b){
  return [a[3]*b[0]+a[0]*b[3]+a[1]*b[2]-a[2]*b[1],
          a[3]*b[1]-a[0]*b[2]+a[1]*b[3]+a[2]*b[0],
          a[3]*b[2]+a[0]*b[1]-a[1]*b[0]+a[2]*b[3],
          a[3]*b[3]-a[0]*b[0]-a[1]*b[1]-a[2]*b[2]];
}
function qAxisAngle(ax, ang){ const s = Math.sin(ang/2); return [ax[0]*s, ax[1]*s, ax[2]*s, Math.cos(ang/2)]; }
const AXES = { X: [1,0,0], Y: [0,1,0], Z: [0,0,1] };
function eulerToQuat(e, order){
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
const X180 = qAxisAngle([1,0,0], Math.PI);
const X180_INV = [X180[0], X180[1], X180[2], -X180[3]];
function conjQuat(q){ return qMul(qMul(X180, q), X180_INV); }
function flipVec(v){ return [v[0], -v[1], -v[2]]; }
function flipEuler(e){ return [e[0], -e[1], -e[2]]; }
function mirrorEuler(e){ return [-e[0], e[1], -e[2]]; } // Y180 conjugation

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

function chainTo(name){
  const out = [];
  let i = byName[name];
  while (i !== undefined && i >= 0){ out.unshift(nodes[i].name); i = parent[i]; }
  return out;
}
const CHAINS = {};
for (const j of RIG26) if (byName[j] !== undefined) CHAINS[j] = chainTo(j);

function fkJoint(joint, frame, tracks, cand){
  const chain = CHAINS[joint];
  let p = [0, 0, 0], q = [0, 0, 0, 1];
  for (const name of chain){
    const tr = tracks[name] || {};
    let lp;
    if (tr.pos) lp = tr.pos[frame];
    else {
      const rt = restT(name);
      lp = [rt[0]*100, rt[1]*100, rt[2]*100];
      if (cand.flipT) lp = flipVec(lp);
    }
    let lq;
    if (tr.rot){
      let e = tr.rot[frame];
      if (cand.conjR) e = flipEuler(e);
      const side = name.endsWith('_L') ? 'L' : (name.endsWith('_R') ? 'R' : '');
      if ((cand.sideConj === 'L' && side === 'L') ||
          (cand.sideConj === 'R' && side === 'R') ||
          cand.sideConj === 'both') e = mirrorEuler(e);
      const eq = eulerToQuat(e, cand.order);
      if (cand.mode === 'abs') lq = eq;
      else if (cand.mode === 'delta-rest-first'){
        const rq = cand.flipT ? conjQuat(restQ(name)) : restQ(name);
        lq = qMul(rq, eq);
      } else {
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
  return p;
}

// ---- hips sub-search ----
// Fix the limbs at the search winner (YZX, flipT, delta-clip-first,
// sideConj=L) and vary ONLY the J_Hips treatment: mode x conjR x order.
// Score: f0 lean + head height + feet (ankle 0.10) + f69 feet/head.
const m24 = decodeRecord(path.join(SAMPLES, 'MotionArea_00023_00028.clips'), 24);
const BASE = { order: 'YZX', flipT: true, conjR: false, sideConj: 'L', mode: 'delta-clip-first' };
function scoreWithHips(hips){
  const cand = { ...BASE };
  let score = 0;
  const detail = {};
  for (const [frame, tag] of [[0, 'f0'], [69, 'f69']]){
    const root = m24.tracks['J_Root'].pos[frame];
    const pos = {};
    for (const j of ['J_Head', 'J_Foot_L', 'J_Foot_R', 'J_Hips']){
      // FK with a hips override: temporarily swap the hips handling
      const chain = CHAINS[j];
      let p = [0, 0, 0], q = [0, 0, 0, 1];
      for (const name of chain){
        const tr = m24.tracks[name] || {};
        let lp;
        if (tr.pos) lp = tr.pos[frame];
        else { const rt = restT(name); lp = [rt[0]*100, rt[1]*100, rt[2]*100]; if (cand.flipT) lp = flipVec(lp); }
        let lq;
        if (tr.rot){
          let e = tr.rot[frame];
          const isHips = name === 'J_Hips';
          const o = isHips ? hips.order : cand.order;
          const cj = isHips ? hips.conjR : cand.conjR;
          const md = isHips ? hips.mode : cand.mode;
          if (cj) e = flipEuler(e);
          if (!isHips){
            const side = name.endsWith('_L') ? 'L' : (name.endsWith('_R') ? 'R' : '');
            if ((cand.sideConj === 'L' && side === 'L') || (cand.sideConj === 'R' && side === 'R') || cand.sideConj === 'both') e = mirrorEuler(e);
          }
          const eq = eulerToQuat(e, o);
          if (md === 'abs') lq = eq;
          else if (md === 'delta-rest-first'){ const rq = cand.flipT ? conjQuat(restQ(name)) : restQ(name); lq = qMul(rq, eq); }
          else { const rq = cand.flipT ? conjQuat(restQ(name)) : restQ(name); lq = qMul(eq, rq); }
        } else lq = cand.flipT ? conjQuat(restQ(name)) : restQ(name);
        const r = qRot(q, lp);
        p = [p[0]+r[0], p[1]+r[1], p[2]+r[2]];
        q = qMul(q, lq);
      }
      pos[j] = [(p[0]-root[0])/100, p[1]/100, (p[2]-root[2])/100];
    }
    detail[tag] = { headY: +pos['J_Head'][1].toFixed(3), footLY: +pos['J_Foot_L'][1].toFixed(3),
      footRY: +pos['J_Foot_R'][1].toFixed(3), lean: +Math.hypot(pos['J_Head'][0]-pos['J_Hips'][0], pos['J_Head'][2]-pos['J_Hips'][2]).toFixed(3) };
    if (tag === 'f0'){
      score += Math.abs(pos['J_Foot_L'][1]-0.10) + Math.abs(pos['J_Foot_R'][1]-0.10)
             + Math.abs(pos['J_Head'][1]-1.507) + detail[tag].lean;
    } else {
      score += Math.abs(pos['J_Foot_L'][1]) + Math.abs(pos['J_Foot_R'][1]) + Math.max(0, pos['J_Head'][1]-0.60);
    }
  }
  return { score, detail };
}
const orders = ['XYZ', 'XZY', 'YXZ', 'YZX', 'ZXY', 'ZYX'];
const modes = ['abs', 'delta-rest-first', 'delta-clip-first'];
const results = [];
for (const order of orders)
  for (const conjR of [false, true])
    for (const mode of modes){
      const hips = { order, conjR, mode };
      const { score, detail } = scoreWithHips(hips);
      results.push({ ...hips, score: +score.toFixed(3), detail });
    }
results.sort((a, b) => a.score - b.score);
console.log('Hips sub-search (limbs fixed at YZX/flipT/delta-clip-first/sideConj=L), top 8:');
for (const r of results.slice(0, 8)){
  console.log(`  score=${r.score.toFixed(3)} hips order=${r.order} conjR=${r.conjR} mode=${r.mode} ` +
    `f0[head=${r.detail.f0.headY} lean=${r.detail.f0.lean} footL=${r.detail.f0.footLY} footR=${r.detail.f0.footRY}] ` +
    `f69[head=${r.detail.f69.headY} footL=${r.detail.f69.footLY} footR=${r.detail.f69.footRY}]`);
}
