'use strict';
/* Proof harness: converted AnimIT clip -> retargeter -> real 2K26 GLB.
   Verifies the GAME PATH (animitToCanonical -> toStudioClip ->
   retargetStudioClipForModel) preserves every joint the source drives:
   - FK the canonical clip and the retargeted model clip, compare bone
     directions (parent->child unit vectors) per frame.
   - Per-joint motion ranges: source local-quat range vs retargeted
     world-direction range; flag LOST / DEGRADED joints.
   - Bone rigidity on the posed model; root-motion sanity.
   Usage: node proof_fk.js <clip.json> [...] [--model <glb>] [--out <json>] */
const fs = require('fs');
const R = require('./repo/tools/retarget/retarget-core.js');

const args = process.argv.slice(2);
const clips = [];
let modelPath = '/home/hatch/workspace/bannon-hunt-72/batch-c/donors/aj_styles_default.glb';
let outPath = null;
for (let i = 0; i < args.length; i++) {
  if (args[i] === '--model') modelPath = args[++i];
  else if (args[i] === '--out') outPath = args[++i];
  else clips.push(args[i]);
}
if (!clips.length) { console.error('usage: node proof_fk.js <clip.json> [...] [--model <glb>] [--out <json>]'); process.exit(2); }

const HASHES = JSON.parse(fs.readFileSync('/home/hatch/workspace/bannon-working-game/combat/fetch/clip-joint-hashes.json', 'utf8')).hash_to_joint;

/* ---------- GLB: parse JSON chunk, build model rest ---------- */
function loadGlb(p) {
  const buf = fs.readFileSync(p);
  const clen = buf.readUInt32LE(12);
  const g = JSON.parse(buf.toString('utf8', 20, 20 + clen));
  const nodes = g.nodes;
  const parent = {};
  nodes.forEach((n, i) => (n.children || []).forEach(c => { parent[c] = i; }));
  const skin = g.skins[0];
  const jointIdx = skin.joints;
  // world rest pos/quat via bind-pose FK over ALL nodes
  const wq = {}, wp = {};
  const order = [];
  const visit = (i) => {
    const n = nodes[i];
    const lq = n.rotation || [0, 0, 0, 1];
    const lt = n.translation || [0, 0, 0];
    const par = parent[i];
    if (par === undefined) { wq[i] = R.qNorm(lq); wp[i] = lt.slice(); }
    else {
      wq[i] = R.qMul(wq[par], lq);
      wp[i] = R.vAdd(wp[par], R.qRotVec(wq[par], lt));
    }
    order.push(i);
    (n.children || []).forEach(visit);
  };
  (g.scenes[0].nodes || []).forEach(visit);
  const bones = jointIdx.map(j => ({
    name: nodes[j].name, parent: parent[j] !== undefined ? nodes[parent[j]].name : null,
    restQuat: nodes[j].rotation || [0, 0, 0, 1], restPos: nodes[j].translation || [0, 0, 0],
    worldPos: wp[j], idx: j
  }));
  const hips = bones.find(b => b.name === 'J_Hips');
  return { nodes, bones, hipHeight: hips ? hips.worldPos[1] : null, jointCount: jointIdx.length };
}

const GLB = loadGlb(modelPath);
const modelRest = { bones: GLB.bones.map(b => ({ name: b.name, parent: b.parent, restQuat: b.restQuat, restPos: b.restPos })), hipHeight: GLB.hipHeight };
console.log('model:', modelPath.split('/').pop(), '| joints:', GLB.jointCount, '| hipHeight:', GLB.hipHeight === null ? 'n/a' : GLB.hipHeight.toFixed(3), 'm');

/* model FK structures: nearest-canonical-ancestor parent map + world rest pos */
const canonToModel = {};
GLB.bones.forEach(b => { const c = R.canonicalBone(b.name); if (c && !canonToModel[c]) canonToModel[c] = b.name; });
const modelCanon = {};
Object.keys(canonToModel).forEach(c => { modelCanon[canonToModel[c]] = c; });
const modelWorldRest = {}; // canonical bone -> world rest pos
const modelRestQuat = {};  // canonical bone -> LOCAL rest quat
const modelParent = {};    // canonical bone -> canonical parent (nearest present ancestor)
R.CANON_ORDER.forEach(c => {
  const m = canonToModel[c]; if (!m) return;
  const b = GLB.bones.find(x => x.name === m);
  modelWorldRest[c] = b.worldPos;
  modelRestQuat[c] = b.restQuat;
  let p = R.CANON_PARENT[c];
  while (p && !canonToModel[p]) p = R.CANON_PARENT[p];
  modelParent[c] = p || null;
});
const modelOrder = R.CANON_ORDER.filter(c => canonToModel[c]);

/* FK on a NON-identity-rest rig (verify_retarget.cjs fkModel): the child's
   local offset is the rest position difference rotated back into the
   parent's bind frame; undriven bones stay at REST, not identity. */
function fkModel(local, restPos, restQuat, parent, order) {
  var restWorld = R.worldRests(restQuat, parent, order);
  var worldQ = {}, worldP = {};
  order.forEach(function (b) {
    var p = parent[b];
    var lq = local[b] || restQuat[b] || [0, 0, 0, 1];
    if (!p) {
      worldQ[b] = R.qNorm(lq);
      worldP[b] = (restPos[b] || [0, 0, 0]).slice();
    } else {
      worldQ[b] = R.qMul(worldQ[p], lq);
      var diff = R.vSub(restPos[b] || [0, 0, 0], restPos[p] || [0, 0, 0]);
      var off = R.qRotVec(R.qInv(restWorld[p] || [0, 0, 0, 1]), diff);
      worldP[b] = R.vAdd(worldP[p], R.qRotVec(worldQ[p], off));
    }
  });
  return { pos: worldP, quat: worldQ };
}

function boneDirs(fkPos, parentMap, order) {
  const d = {};
  order.forEach(b => {
    const p = parentMap[b];
    if (!p || !fkPos[b] || !fkPos[p]) return;
    const v = R.vSub(fkPos[b], fkPos[p]);
    const l = R.vLen(v);
    if (l > 1e-9) d[b] = R.vScale(v, 1 / l);
  });
  return d;
}
function angDeg(a, b) {
  if (!a || !b) return null;
  const d = Math.max(-1, Math.min(1, R.vDot(a, b)));
  return Math.acos(d) * 180 / Math.PI;
}
function sampleIdx(n, max) {
  if (n <= max) return Array.from({ length: n }, (_, i) => i);
  const out = [];
  for (let i = 0; i < max; i++) out.push(Math.round(i * (n - 1) / (max - 1)));
  return [...new Set(out)];
}

const report = { model: modelPath, hipHeight: GLB.hipHeight, joints: GLB.jointCount, clips: [] };

for (const clipPath of clips) {
  const clip = JSON.parse(fs.readFileSync(clipPath, 'utf8'));
  const name = clip.clip_hash || clipPath.split('/').pop();
  const res = { clip: name, motion_id: clip.motion_id, move_name: clip.move_name, frames: clip.frames, fps: clip.fps };
  console.log('\n=== clip', name, '| motion', clip.motion_id, '|', clip.frames, 'frames @', clip.fps, 'fps |', clip.bones.length, 'bone tracks');

  /* source-side per-joint local motion ranges (K26 space, direct from clip) */
  const srcRange = {}; // joint name -> max local quat angle vs frame 0 (deg)
  const srcBones = [];
  clip.bones.forEach(b => {
    const joint = HASHES[String(b.hash || '').toUpperCase()] || null;
    const qs = b.q || [];
    let mx = 0;
    if (qs.length > 1) {
      const q0 = qs[0];
      for (let i = 1; i < qs.length; i++) {
        // AnimIT quats are [w,x,y,z]; qAngleDeg takes [x,y,z,w] — reorder
        const a = [q0[1], q0[2], q0[3], q0[0]], c = [qs[i][1], qs[i][2], qs[i][3], qs[i][0]];
        const d = R.qAngleDeg(a, c);
        if (d > mx) mx = d;
      }
    }
    srcBones.push({ hash: b.hash, joint, canon: joint ? R.canonicalBone(joint) : null, rangeDeg: Math.round(mx * 100) / 100 });
    if (joint) srcRange[joint] = mx;
  });
  const driven = srcBones.filter(b => b.rangeDeg > 5);
  const droppedDriven = driven.filter(b => !b.canon);
  console.log('  source joints driven >5deg:', driven.length, '| of which canonical map DROPS:', droppedDriven.length,
    droppedDriven.length ? droppedDriven.map(b => b.joint + '(' + b.rangeDeg + 'deg)').join(', ') : '');

  /* game path */
  const c1 = R.animitToCanonical(clip, HASHES);
  if (!c1.ok) { res.error = 'animitToCanonical: ' + c1.reason; console.log('  FAIL animitToCanonical:', c1.reason); report.clips.push(res); continue; }
  const canon = c1.clip;
  const c2 = R.toStudioClip(canon);
  if (!c2.ok) { res.error = 'toStudioClip: ' + c2.reason; console.log('  FAIL toStudioClip:', c2.reason); report.clips.push(res); continue; }
  const c3 = R.retargetStudioClipForModel(c2.clip, modelRest);
  if (!c3.ok) { res.error = 'retarget: ' + c3.reason; console.log('  FAIL retarget:', c3.reason); report.clips.push(res); continue; }
  const studio = c3.clip;
  res.mapped = canon.meta.mapped.length; res.dropped = canon.meta.dropped.length;
  res.resolved = c3.resolved; res.unresolved = c3.unresolved; res.hipScale = c3.hipScale;
  console.log('  canonical mapped:', res.mapped, 'dropped:', res.dropped, '| model resolved:', res.resolved, 'unresolved:', res.unresolved, '| hipScale:', res.hipScale);

  /* FK comparison on sampled frames */
  const n = canon.times.length;
  const idxs = sampleIdx(n, 40);
  const canonDirs = [], modelDirs = [];
  const canonLen = {}, modelLen = {}; // bone -> [lengths]
  let errSum = 0, errMax = 0, errN = 0;
  const perBoneErr = {};
  idxs.forEach(i => {
    const cl = {};
    Object.keys(canon.tracks).forEach(b => { const a = canon.tracks[b]; if (a && a.length) cl[b] = a[Math.min(i, a.length - 1)]; });
    const cfk = R.fkFrame(cl, R.CANON_REST_POS, R.CANON_PARENT, R.CANON_ORDER, [0, 0, 0]);
    const ml = {};
    const key = studio.keys[Math.min(i, studio.keys.length - 1)];
    Object.keys(key.bones || {}).forEach(mn => {
      const c = modelCanon[mn]; if (!c) return;
      const e = key.bones[mn];
      ml[c] = R.qFromEulerXYZ(e.rx || 0, e.ry || 0, e.rz || 0);
    });
    const mfk = fkModel(ml, modelWorldRest, modelRestQuat, modelParent, modelOrder);
    const cd = boneDirs(cfk.pos, R.CANON_PARENT, R.CANON_ORDER);
    const md = boneDirs(mfk.pos, modelParent, modelOrder);
    canonDirs.push(cd); modelDirs.push(md);
    Object.keys(cd).forEach(b => {
      if (!md[b]) return;
      const e = angDeg(cd[b], md[b]);
      errSum += e; errN++; if (e > errMax) errMax = e;
      perBoneErr[b] = perBoneErr[b] || { max: 0, sum: 0, n: 0 };
      perBoneErr[b].max = Math.max(perBoneErr[b].max, e);
      perBoneErr[b].sum += e; perBoneErr[b].n++;
    });
    // bone lengths (model)
    modelOrder.forEach(b => {
      const p = modelParent[b];
      if (!p || !mfk.pos[b] || !mfk.pos[p]) return;
      (modelLen[b] = modelLen[b] || []).push(R.vLen(R.vSub(mfk.pos[b], mfk.pos[p])));
    });
  });
  res.fk = { framesSampled: idxs.length, meanErrDeg: Math.round(errSum / Math.max(1, errN) * 1000) / 1000, maxErrDeg: Math.round(errMax * 1000) / 1000, comparisons: errN };
  console.log('  FK bone-direction error: mean', res.fk.meanErrDeg, 'deg, max', res.fk.maxErrDeg, 'deg over', errN, 'comparisons');

  /* per-joint motion preservation (world-direction range across sampled frames) */
  const rangeOf = (dirs, b) => {
    let mx = 0;
    for (let i = 1; i < dirs.length; i++) { const e = angDeg(dirs[0][b], dirs[i][b]); if (e !== null && e > mx) mx = e; }
    return mx;
  };
  const joints = [];
  const lost = [], degraded = [];
  R.CANON_ORDER.forEach(b => {
    const sr = rangeOf(canonDirs, b), mr = rangeOf(modelDirs, b);
    if (sr === 0 && mr === 0) return;
    const row = { bone: b, srcRangeDeg: Math.round(sr * 100) / 100, modelRangeDeg: Math.round(mr * 100) / 100 };
    joints.push(row);
    if (sr > 5 && mr < 1) { lost.push(row); }
    else if (sr > 5 && mr < sr * 0.5) { degraded.push(row); }
  });
  res.joints = joints; res.lost = lost; res.degraded = degraded;
  console.log('  joints with motion:', joints.length, '| LOST (src>5deg, model<1deg):', lost.length, lost.map(j => j.bone).join(', ') || '-',
    '| DEGRADED (<50%):', degraded.length, degraded.map(j => j.bone).join(', ') || '-');

  /* rigidity */
  let rigMax = 0, rigBone = null;
  Object.keys(modelLen).forEach(b => {
    const arr = modelLen[b];
    const mn = Math.min(...arr), mx = Math.max(...arr), mean = arr.reduce((a, x) => a + x, 0) / arr.length;
    const dev = mean > 0 ? (mx - mn) / mean * 100 : 0;
    if (dev > rigMax) { rigMax = dev; rigBone = b; }
  });
  res.rigidity = { maxLengthDeviationPct: Math.round(rigMax * 1000) / 1000, bone: rigBone };
  console.log('  bone rigidity: max length deviation', res.rigidity.maxLengthDeviationPct, '% (', rigBone, ')');

  /* root motion (hips tx/ty/tz on the model clip) */
  const hipsName = canonToModel.mixamorigHips;
  const roots = studio.keys.map(k => (k.bones[hipsName] || {})).map(e => [e.tx || 0, e.ty || 0, e.tz || 0]);
  const ys = roots.map(r => r[1]);
  let path = 0;
  for (let i = 1; i < roots.length; i++) path += R.vLen(R.vSub(roots[i], roots[i - 1]));
  res.root = { hipsYMin: Math.round(Math.min(...ys) * 1000) / 1000, hipsYMax: Math.round(Math.max(...ys) * 1000) / 1000, pathM: Math.round(path * 1000) / 1000 };
  console.log('  root: hips ty range', res.root.hipsYMin, '..', res.root.hipsYMax, 'm, path', res.root.pathM, 'm');

  res.sourceDriven = driven.map(b => ({ joint: b.joint, rangeDeg: b.rangeDeg, canon: b.canon }));
  res.droppedDriven = droppedDriven.map(b => ({ joint: b.joint, rangeDeg: b.rangeDeg, reason: b.joint ? R.dropReason(b.joint) : 'unnamed-hash' }));
  res.perBoneErr = Object.keys(perBoneErr).map(b => ({ bone: b, maxDeg: Math.round(perBoneErr[b].max * 100) / 100, meanDeg: Math.round(perBoneErr[b].sum / perBoneErr[b].n * 100) / 100 })).sort((a, b) => b.maxDeg - a.maxDeg).slice(0, 10);
  report.clips.push(res);
}

if (outPath) fs.writeFileSync(outPath, JSON.stringify(report, null, 1));
console.log('\n' + (outPath ? 'report -> ' + outPath : 'no --out given'));
