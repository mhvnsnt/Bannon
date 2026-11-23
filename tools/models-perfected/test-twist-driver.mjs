// Headless test for twist-driver.mjs on the real decoded clip
// 3F4D42E950B75DE4 (Coup De Grace 2, 346 frames, 60 fps) + the Finn
// rest pose fixture (rest_fixture_finn.json, extracted from the GLB).
// Run: node test-twist-driver.mjs
import { readFileSync } from 'node:fs';
import { createTwistDriver, TWIST_FRACTIONS } from './twist-driver.mjs';

const clip = JSON.parse(readFileSync(
  '/home/hatch/workspace/bannon-modded-move-packs/decoded/raw/3F4D42E950B75DE4.json', 'utf8'));
const rest = JSON.parse(readFileSync(
  '/home/hatch/workspace/bannon-models-perfected/rest_fixture_finn.json', 'utf8'));

function fnv1a64(s) {
  let h = 0xcbf29ce484222325n;
  for (const b of new TextEncoder().encode(s)) { h ^= BigInt(b); h = (h * 0x100000001b3n) & 0xffffffffffffffffn; }
  return h.toString(16).toUpperCase().padStart(16, '0');
}
const skel = JSON.parse(readFileSync(
  '/home/hatch/workspace/bannon-modded-move-packs/tools/skeleton_ref_26.json', 'utf8'));
const hashToName = {};
for (const k of Object.keys(skel)) hashToName[fnv1a64(k)] = k;
const tracks = {};
for (const b of clip.bones) {
  const nm = hashToName[b.hash];
  if (nm) tracks[nm] = b.q; // q: [[w,x,y,z]...] per frame
}
console.log(`clip ${clip.clip_hash} motion ${clip.motion_id} frames ${clip.frames} tracks ${clip.tracks}`);
console.log(`H_* tracks in clip: ${Object.keys(tracks).filter((n) => n.startsWith('H_')).length} (expect 0)`);
console.log(`Hair tracks in clip: ${Object.keys(tracks).filter((n) => n.includes('Hair')).length} (expect 0)`);

const driver = createTwistDriver(rest);
const N = clip.frames;
const deltas = { J_Wrist_L: [], J_Wrist_R: [], J_Head: [] };
const helperMax = {};
let badQuat = 0;
for (let f = 0; f < N; f++) {
  const q = { J_Wrist_L: tracks.J_Wrist_L[f], J_Wrist_R: tracks.J_Wrist_R[f], J_Head: tracks.J_Head[f] };
  const d = driver.twistDeltaDeg(q);
  for (const k of Object.keys(deltas)) deltas[k].push(d[k]);
  const helpers = driver.solveFrame(q);
  for (const [name, hq] of Object.entries(helpers)) {
    const len = Math.hypot(...hq);
    if (Math.abs(len - 1) > 1e-9) badQuat++;
    const ang = (2 * Math.acos(Math.min(1, Math.abs(hq[3]))) * 180) / Math.PI;
    helperMax[name] = Math.max(helperMax[name] ?? 0, ang);
  }
}
// Synthetic bind-pose check: feed the rest quats (three -> clip order) and
// expect exactly identity helper quats (delta twist == 0).
function threeToClipWXYZ(q) { // inverse of clipToThreeQ (QD is its own inverse)
  return [q[3], q[0], -q[1], -q[2]];
}
const bindHelpers = driver.solveFrame({
  J_Wrist_L: threeToClipWXYZ(rest.J_Wrist_L.rotation),
  J_Wrist_R: threeToClipWXYZ(rest.J_Wrist_R.rotation),
  J_Head: threeToClipWXYZ(rest.J_Head.rotation),
});
const bindMaxDev = Math.max(...Object.values(bindHelpers).map((hq) => Math.abs(hq[3] - 1)));
console.log(`bind-pose check: helper quats identity, max |w-1| = ${bindMaxDev.toExponential(2)} (expect ~0)`);

function stats(a) {
  const abs = a.map(Math.abs);
  return { maxAbs: Math.max(...abs), meanAbs: abs.reduce((s, v) => s + v, 0) / a.length,
           min: Math.min(...a), max: Math.max(...a) };
}
console.log('\nDynamic twist delta-from-rest (deg), 346 frames:');
for (const k of Object.keys(deltas)) {
  const s = stats(deltas[k]);
  console.log(`  ${k}: max|d| ${s.maxAbs.toFixed(2)}  mean|d| ${s.meanAbs.toFixed(2)}  range [${s.min.toFixed(2)}, ${s.max.toFixed(2)}]`);
}
console.log('\nHelper twist carried (max deg over clip) — BEFORE driver all helpers were 0.00:');
for (const [name, v] of Object.entries(helperMax)) {
  console.log(`  ${name} (frac ${TWIST_FRACTIONS[name]}): max ${v.toFixed(2)} deg`);
}
console.log('\nCandy-wrap: largest single twist step between adjacent forearm joints (deg):');
for (const [wrist, tw01, tw02] of [['J_Wrist_L', 'H_Elbow_L_tw01', 'H_Elbow_L_tw02'], ['J_Wrist_R', 'H_Elbow_R_tw01', 'H_Elbow_R_tw02']]) {
  const m = stats(deltas[wrist]).maxAbs;
  const before = m; // whole dynamic twist in one step, at the wrist
  const after = Math.max(0.3463, 0.6822 - 0.3463, 1 - 0.6822) * m; // 0.3463*m
  console.log(`  ${wrist}: BEFORE ${before.toFixed(2)} deg in one step | AFTER max step ${after.toFixed(2)} deg ` +
    `(0 -> ${((0.3463 * m)).toFixed(2)} -> ${(0.6822 * m).toFixed(2)} -> ${m.toFixed(2)}) | reduction ${((1 - after / before) * 100).toFixed(1)}%`);
}
{
  const m = stats(deltas.J_Head).maxAbs;
  console.log(`  J_Head/neck: BEFORE ${m.toFixed(2)} deg in one step | AFTER max step ${(0.4953 * m).toFixed(2)} deg (neck 0 -> ${(0.4953 * m).toFixed(2)} -> head ${m.toFixed(2)})`);
}
console.log(`\nunit-quat violations: ${badQuat} (expect 0)`);
console.log('DONE');
