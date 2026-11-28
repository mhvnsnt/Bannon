'use strict';
/* Export sampled retargeted poses for the Blender render proof.
   Game path per clip: animitToCanonical -> toStudioClip ->
   retargetStudioClipForModel (AJ Styles GLB rest). Samples 5 frames
   (0/25/50/75/100%) and writes per-frame model-space quats + hips root
   motion + the GLB rest quats (Blender needs rest^-1 x clip for pose
   bones, which are relative to rest).
   Usage: node proof_poses.js <clip.json> [...] --out proof-poses.json */
const fs = require('fs');
const R = require('./repo/tools/retarget/retarget-core.js');

const args = process.argv.slice(2);
const clips = [];
let modelPath = '/home/hatch/workspace/bannon-hunt-72/batch-c/donors/aj_styles_default.glb';
let outPath = 'proof-poses.json';
for (let i = 0; i < args.length; i++) {
  if (args[i] === '--model') modelPath = args[++i];
  else if (args[i] === '--out') outPath = args[++i];
  else clips.push(args[i]);
}
const HASHES = JSON.parse(fs.readFileSync('/home/hatch/workspace/bannon-working-game/combat/fetch/clip-joint-hashes.json', 'utf8')).hash_to_joint;

const buf = fs.readFileSync(modelPath);
const clen = buf.readUInt32LE(12);
const g = JSON.parse(buf.toString('utf8', 20, 20 + clen));
const nodes = g.nodes;
const parent = {};
nodes.forEach((n, i) => (n.children || []).forEach(c => { parent[c] = i; }));
const skin = g.skins[0];
const bones = skin.joints.map(j => ({
  name: nodes[j].name, parent: parent[j] !== undefined ? nodes[parent[j]].name : null,
  restQuat: nodes[j].rotation || [0, 0, 0, 1], restPos: nodes[j].translation || [0, 0, 0]
}));
const restQuats = {};
bones.forEach(b => { restQuats[b.name] = b.restQuat; });
// hip height: FK rest world pos of J_Hips
const wq = {}, wp = {};
const visit = (i) => {
  const n = nodes[i];
  const lq = n.rotation || [0, 0, 0, 1], lt = n.translation || [0, 0, 0];
  const p = parent[i];
  if (p === undefined) { wq[i] = R.qNorm(lq); wp[i] = lt.slice(); }
  else { wq[i] = R.qMul(wq[p], lq); wp[i] = R.vAdd(wp[p], R.qRotVec(wq[p], lt)); }
  (n.children || []).forEach(visit);
};
(g.scenes[0].nodes || []).forEach(visit);
const hipsIdx = nodes.findIndex(n => n.name === 'J_Hips');
const modelRest = { bones: bones, hipHeight: wp[hipsIdx][1] };

const out = { model: modelPath, restQuats: restQuats, clips: [] };
for (const clipPath of clips) {
  const clip = JSON.parse(fs.readFileSync(clipPath, 'utf8'));
  const c1 = R.animitToCanonical(clip, HASHES);
  if (!c1.ok) { console.log('FAIL animit', clipPath, c1.reason); continue; }
  const c2 = R.toStudioClip(c1.clip);
  if (!c2.ok) { console.log('FAIL studio', clipPath, c2.reason); continue; }
  const c3 = R.retargetStudioClipForModel(c2.clip, modelRest);
  if (!c3.ok) { console.log('FAIL retarget', clipPath, c3.reason); continue; }
  const studio = c3.clip;
  const n = studio.keys.length;
  const fracs = [0, 0.25, 0.5, 0.75, 1];
  const frames = fracs.map(f => {
    const ki = Math.min(n - 1, Math.round(f * (n - 1)));
    const key = studio.keys[ki];
    const qb = {};
    Object.keys(key.bones || {}).forEach(mn => {
      const e = key.bones[mn];
      qb[mn] = R.qFromEulerXYZ(e.rx || 0, e.ry || 0, e.rz || 0);
    });
    const hips = key.bones.J_Hips || {};
    return { key: ki, t: key.t, bones: qb, hipsT: [hips.tx || 0, hips.ty || 0, hips.tz || 0] };
  });
  out.clips.push({ clip: clip.clip_hash, motion_id: clip.motion_id, move_name: clip.move_name, frames: clip.frames, fps: clip.fps, resolved: c3.resolved, poses: frames });
  console.log(clip.clip_hash, clip.move_name, 'keys:', n, 'resolved:', c3.resolved, '-> 5 poses');
}
fs.writeFileSync(outPath, JSON.stringify(out));
console.log('wrote', outPath);
