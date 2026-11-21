'use strict';
// v2: decode J_Root (true root motion), track 0, feet; brute-force more bone names.
const fs = require('node:fs');
const path = require('node:path');
const TOOLS = '/home/hatch/workspace/bannon-2k26-clip-link/aurora/animation-toolchain-src/animation-toolchain/animation/tools';
const { parse } = require(path.join(TOOLS, 'clips-layout'));
const { parseClipsRecordBuffer } = require(path.join(TOOLS, 'clips-codec/parse-clips-record'));
const { evalGroup } = require(path.join(TOOLS, 'clips-codec/eval-group'));

function fnv1a64(str) {
  let v = 0xcbf29ce484222325n;
  for (const b of Buffer.from(str, 'utf8')) { v ^= BigInt(b); v = BigInt.asUintN(64, v * 0x100000001b3n); }
  return `0x${v.toString(16).toUpperCase().padStart(16, '0')}`;
}
const nameById = new Map();
const stems = ['Root','Hips','Pelvis','Spine','Spine1','Spine2','Spine3','Chest','Neck','Head','Jaw',
 'Shoulder','UpperArm','Forearm','Hand','Wrist','Elbow','Clavicle','Arm',
 'Thigh','Shin','Foot','Toe','Knee','Hip','UpperLeg','LowerLeg','Leg','Ankle','Femur','Calf',
 'MiddleF0','MiddleF1','MiddleF2','MiddleF3','IndexF0','IndexF1','RingF0','PinkyF0','ThumbF0',
 'SetPlace','Origin','Placement','Ground','Base','Master','Skeleton','Body','Character','Actor',
 'Prop','Attach','Target','Pivot','Center','COM','CenterOfMass','PelvisRoot','HipsRoot'];
const sides = ['', '_L', '_R', 'L', 'R', '_Left', '_Right', '.L', '.R'];
const prefs = ['', 'J_', 'j_', 'Bip01 ', 'Bip01_', 'Bone_', 'b_'];
for (const s of stems) for (const sd of sides) for (const p of prefs) {
  const c = p + s + sd;
  const id = fnv1a64(c);
  if (!nameById.has(id)) nameById.set(id, c);
  const cl = c.toLowerCase();
  const idl = fnv1a64(cl);
  if (!nameById.has(idl)) nameById.set(idl, cl);
}

function stats(pos, fps) {
  let maxStep = 0, total = 0;
  const xs = pos.map(p => p[0]), ys = pos.map(p => p[1]), zs = pos.map(p => p[2]);
  for (let f = 1; f < pos.length; f++) {
    const d = Math.hypot(pos[f][0]-pos[f-1][0], pos[f][1]-pos[f-1][1], pos[f][2]-pos[f-1][2]);
    total += d; if (d > maxStep) maxStep = d;
  }
  const range = a => (Math.max(...a) - Math.min(...a)).toFixed(2);
  const min = a => Math.min(...a).toFixed(2), max = a => Math.max(...a).toFixed(2);
  return { start: pos[0].map(v => +v.toFixed(2)), end: pos[pos.length-1].map(v => +v.toFixed(2)),
    range: [range(xs), range(ys), range(zs)], min: [min(xs), min(ys), min(zs)], max: [max(xs), max(ys), max(zs)],
    pathLen: +total.toFixed(2), maxStepPerSec: +(maxStep * fps).toFixed(1) };
}

for (const file of process.argv.slice(2)) {
  const bytes = fs.readFileSync(file);
  const layout = parse(bytes, { includeRaw: true });
  console.log(`\n===== file=${file} records=${layout.count}`);
  for (const rec of layout.records) {
    const motionId = bytes.readUInt32LE(rec.offset + 0x08);
    const named = rec.trackIdentifiers.map((id, i) => ({ i, id, name: nameById.get(id) || null }));
    const hits = named.filter(t => t.name);
    console.log(`\n--- rec ${rec.index} id=${rec.id} motion=${motionId} frames=${rec.frameValue} fps=${rec.fps} tracks=${rec.trackIdentifiers.length}`);
    console.log(`  named ${hits.length}/${named.length}: ${named.map(t => `[${t.i}]${t.name || t.id}`).join(' ')}`);
    try {
      const dec = parseClipsRecordBuffer(bytes, rec.index);
      const stream = bytes.subarray(dec.base, dec.base + dec.group.bytes);
      const decodePos = (ti, groupIdx = 0) => {
        if (ti * 6 + groupIdx * 3 + 2 >= dec.rec.raw.group78.length) return null;
        const descs = [0, 1, 2].map(a => {
          const item = dec.rec.raw.group78[ti * 6 + groupIdx * 3 + a];
          return { scale: Buffer.from(item.hex.slice(0, 2), 'hex').readInt8(0), width: parseInt(item.hex.slice(2, 4), 16), rest: item.candidate.f32le[1] };
        });
        return evalGroup(stream, dec.bones[ti].groups[groupIdx], descs, rec.frameValue);
      };
      const root = named.find(t => t.name === 'J_Root');
      if (root) {
        const p = decodePos(root.i);
        if (p) console.log(`  J_Root[${root.i}] POS: ${JSON.stringify(stats(p, rec.fps))}`);
        else console.log(`  J_Root[${root.i}] POS: static/skipped`);
        const r = decodePos(root.i, 1);
        if (r) {
          const ys = r.map(v => v[1]);
          console.log(`  J_Root ROT: start=[${r[0].map(v=>v.toFixed(3))}] end=[${r[r.length-1].map(v=>v.toFixed(3))}] yawRange=${(Math.max(...ys)-Math.min(...ys)).toFixed(3)}`);
        } else console.log('  J_Root ROT: static/skipped');
      }
      const t0 = decodePos(0);
      if (t0) console.log(`  track[0] ${named[0].name || named[0].id} POS: ${JSON.stringify(stats(t0, rec.fps))}`);
      else console.log('  track[0] POS: static/skipped');
      for (const ft of ['J_Foot_L', 'J_Foot_R', 'J_Hips']) {
        const t = named.find(x => x.name === ft);
        if (!t) continue;
        const p = decodePos(t.i);
        if (p) console.log(`  ${ft}[${t.i}] POS: ${JSON.stringify(stats(p, rec.fps))}`);
      }
    } catch (e) { console.log(`  decode failed: ${e.message}`); }
  }
}
