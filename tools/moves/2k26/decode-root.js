'use strict';
// Decode real 2K26 clip root motion from the in-hand sample MotionArea file.
// Uses Aurora's clips-layout + clips-codec (parse-clips-record, eval-group).
// Also brute-forces track IDs against FNV-1a-64 of candidate bone names.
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

const CANDIDATES = [];
const parts = ['Root','Hips','Pelvis','Spine','Spine1','Spine2','Spine3','Chest','Neck','Head',
  'Shoulder_L','Shoulder_R','UpperArm_L','UpperArm_R','Forearm_L','Forearm_R','Hand_L','Hand_R',
  'Wrist_L','Wrist_R','Elbow_L','Elbow_R','Clavicle_L','Clavicle_R',
  'Thigh_L','Thigh_R','Shin_L','Shin_R','Foot_L','Foot_R','Toe_L','Toe_R','Knee_L','Knee_R',
  'Hip_L','Hip_R','UpperLeg_L','UpperLeg_R','LowerLeg_L','LowerLeg_R','Ankle_L','Ankle_R',
  'MiddleF0_L','MiddleF0_R','MiddleF1_L','MiddleF1_R','MiddleF2_L','MiddleF2_R','MiddleF3_L','MiddleF3_R',
  'IndexF0_L','IndexF0_R','RingF0_L','RingF0_R','PinkyF0_L','PinkyF0_R','ThumbF0_L','ThumbF0_R',
  'Bip01','Bip01 Pelvis','Character1_Hips','mixamorig:Hips','hips','root','pelvis','spine'];
for (const p of parts) {
  CANDIDATES.push(p, 'J_' + p);
  CANDIDATES.push(p.toLowerCase(), ('J_' + p).toLowerCase());
}
const nameById = new Map();
for (const c of CANDIDATES) { const id = fnv1a64(c); if (!nameById.has(id)) nameById.set(id, c); }

const file = process.argv[2] || '/home/hatch/workspace/bannon-2k26-clip-link/samples/MotionArea_00023_00028.clips';
const bytes = fs.readFileSync(file);
const layout = parse(bytes, { includeRaw: true });
console.log(`file=${file} records=${layout.count}`);

for (const rec of layout.records) {
  const motionId = bytes.readUInt32LE(rec.offset + 0x08);
  console.log(`\n--- record ${rec.index} id=${rec.id} motion=${motionId} frames=${rec.frameValue} fps=${rec.fps} tracks=${rec.trackIdentifiers.length} len=${rec.length}`);
  // identify tracks by FNV brute force
  const named = rec.trackIdentifiers.map((id, i) => ({ i, id, name: nameById.get(id) || null }));
  const hits = named.filter(t => t.name);
  console.log(`  named tracks: ${hits.length}/${named.length} ${hits.map(t => `[${t.i}]${t.name}`).join(' ')}`);
  console.log(`  track ids: ${rec.trackIdentifiers.join(' ')}`);
  // decode root-ish track: prefer named root/hips/pelvis, else track 0
  const rootTrack = named.find(t => t.name && /root|hips|pelvis/i.test(t.name)) || named[0];
  try {
    const dec = parseClipsRecordBuffer(bytes, rec.index);
    const stream = bytes.subarray(dec.base, dec.base + dec.group.bytes);
    const decodePos = (ti) => {
      const descs = [0, 1, 2].map(a => {
        const item = dec.rec.raw.group78[ti * 6 + a];
        return { scale: Buffer.from(item.hex.slice(0, 2), 'hex').readInt8(0), width: parseInt(item.hex.slice(2, 4), 16), rest: item.candidate.f32le[1] };
      });
      return evalGroup(stream, dec.bones[ti].groups[0], descs, rec.frameValue);
    };
    const pos = decodePos(rootTrack.i);
    if (!pos) { console.log(`  track ${rootTrack.i}: position group static/skipped`); }
    else {
      // stats
      let maxStep = 0, total = 0;
      const xs = pos.map(p => p[0]), ys = pos.map(p => p[1]), zs = pos.map(p => p[2]);
      for (let f = 1; f < pos.length; f++) {
        const d = Math.hypot(pos[f][0]-pos[f-1][0], pos[f][1]-pos[f-1][1], pos[f][2]-pos[f-1][2]);
        total += d; if (d > maxStep) maxStep = d;
      }
      const range = a => (Math.max(...a) - Math.min(...a)).toFixed(3);
      console.log(`  track[${rootTrack.i}] ${rootTrack.name || rootTrack.id} POS: start=[${pos[0].map(v=>v.toFixed(3))}] end=[${pos[pos.length-1].map(v=>v.toFixed(3))}]`);
      console.log(`    range x=${range(xs)} y=${range(ys)} z=${range(zs)} | pathLen=${total.toFixed(3)} maxStep/frame=${maxStep.toFixed(4)} (${(maxStep*60).toFixed(3)}/s) duration=${(rec.frameValue/60).toFixed(2)}s`);
      // sample every ~10 frames
      const step = Math.max(1, Math.floor(pos.length / 12));
      const samples = [];
      for (let f = 0; f < pos.length; f += step) samples.push(`f${f}=[${pos[f].map(v=>v.toFixed(2))}]`);
      console.log(`    samples: ${samples.join(' ')}`);
    }
    // also decode rotation group of root track? groups[1] = rotation (3 channels, euler-ish?) - just report whether it decodes
    const rotDescs = [3, 4, 5].map(a => {
      const item = dec.rec.raw.group78[rootTrack.i * 6 + a];
      return { scale: Buffer.from(item.hex.slice(0, 2), 'hex').readInt8(0), width: parseInt(item.hex.slice(2, 4), 16), rest: item.candidate.f32le[1] };
    });
    const rot = evalGroup(stream, dec.bones[rootTrack.i].groups[1], rotDescs, rec.frameValue);
    if (rot) {
      const r0 = rot[0], r1 = rot[rot.length-1];
      console.log(`    ROT track[${rootTrack.i}]: start=[${r0.map(v=>v.toFixed(3))}] end=[${r1.map(v=>v.toFixed(3))}] (raw units; likely radians or degrees)`);
    } else console.log(`    ROT track[${rootTrack.i}]: static/skipped`);
  } catch (e) {
    console.log(`  decode failed: ${e.message}`);
  }
}
