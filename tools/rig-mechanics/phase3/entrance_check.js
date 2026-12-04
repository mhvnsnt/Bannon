'use strict';
// entrance_check.js — validate the rotation-frame winner on the ENTRANCE clip
// (motion 8407, 64-track). Frame 0 of an entrance should be a neutral
// standing pose on the stage, unlike motion 24's frame 0 (mid-reversal).
// If the winner puts both feet on the floor and the head at ~1.51 m with a
// small lean HERE, the convention is right and motion 24's frame 0 is just
// a non-neutral pose. Resolves body joints by FNV-1a-64 track ID (the
// 64-track record interleaves fingers between the body tracks).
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
function mirrorEuler(e){ return [-e[0], e[1], -e[2]]; }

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
function fnv1a64(str){
  let v = 0xcbf29ce484222325n;
  for (const b of Buffer.from(str, 'utf8')){ v ^= BigInt(b); v = BigInt.asUintN(64, v * 0x100000001b3n); }
  return '0x' + v.toString(16).toUpperCase().padStart(16, '0');
}
function decodeRecord64(file, recIndex){
  const bytes = fs.readFileSync(file);
  const layout = parse(bytes, { includeRaw: true });
  const rec = layout.records.find(r => r.index === recIndex);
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
  const idxByName = {};
  rec.trackIdentifiers.forEach((id, ti) => {
    for (const nm of RIG26) if (id === fnv1a64(nm)) idxByName[nm] = ti;
  });
  const missing = RIG26.filter(n => idxByName[n] === undefined && n !== 'base');
  if (missing.length) console.log('  WARNING: body joints not in record: ' + missing.join(', '));
  const tracks = {};
  for (const nm of Object.keys(idxByName)){
    tracks[nm] = { pos: decode(idxByName[nm], 0), rot: decode(idxByName[nm], 1) };
  }
  return { frames: rec.frameValue, fps: rec.fps || 60, tracks };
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

const CAND = { order: 'YZX', flipT: true, conjR: false, sideConj: 'L', mode: 'delta-clip-first' };
const ent = decodeRecord64(path.join(SAMPLES, '1008407.clips'), 0);
console.log('entrance 8407 rec0: ' + ent.frames + 'f; rootY0=' + ent.tracks['J_Root'].pos[0][1].toFixed(1) +
  'cm hipsY f0=' + ent.tracks['J_Hips'].pos[0][1].toFixed(1) + 'cm');
// root-relative: subtract root XZ and the stage floor (rootY0) at each frame
for (const frame of [0, 60, 300, 600, 900, 1200]){
  const root = ent.tracks['J_Root'].pos[frame];
  const rootY0 = ent.tracks['J_Root'].pos[0][1];
  const pos = {};
  for (const j of ['J_Head', 'J_Foot_L', 'J_Foot_R', 'J_Hips', 'J_Knee_L', 'J_Knee_R']){
    const w = fkJoint(j, frame, ent.tracks, CAND);
    pos[j] = [(w[0]-root[0])/100, (w[1]-rootY0)/100, (w[2]-root[2])/100];
  }
  const lean = Math.hypot(pos['J_Head'][0]-pos['J_Hips'][0], pos['J_Head'][2]-pos['J_Hips'][2]);
  console.log(`f${String(frame).padStart(4)}: headY=${pos['J_Head'][1].toFixed(3)} lean=${lean.toFixed(3)} ` +
    `footL=${pos['J_Foot_L'][1].toFixed(3)} footR=${pos['J_Foot_R'][1].toFixed(3)} ` +
    `kneeL=${pos['J_Knee_L'][1].toFixed(3)} kneeR=${pos['J_Knee_R'][1].toFixed(3)} hipsY=${pos['J_Hips'][1].toFixed(3)}`);
}
