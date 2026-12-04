'use strict';
// v3: (a) brute-force the 3 unknown track IDs; (b) which tracks have animated
// position groups; (c) per-frame timing profiles for motion 24 (root yaw,
// root speed, hips height) — the weight-transfer timing data.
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
const TARGETS = new Set(['0x4914E7A0F409752C', '0xE9628ACACA9C7D82', '0x11558A1746547CA2']);
const stems = ['Root','Hips','Pelvis','Spine','Chest','Neck','Head','Scale','Prop','Weapon','Item','Hold','Grab','Contact','Center','Pivot','Reference','Ref','Origin','Ground','World','Global','Local','Master','Skeleton','Rig','Meta','Control','IK','FootIK','HandIK','SetPlace','Setplace','Placement','Place','Target','Attach','End','Tip','Null','Dummy','Helper','Locator','Marker','Socket','Joint','Bone','Node','Object','Camera','Look','Aim','Focus','Track','Motion','Anim','Character','Actor','Body','Base','BASE','base','ROOT','root'];
const prefs = ['', 'J_', 'j_', 'Bip01 ', 'Bip01_', 'm_', 'b_', 'C_', 'c_', 'N_', 'n_', 'S_', 's_'];
const suffs = ['', '_L', '_R', '0', '1', '_0', '_1', '_Main', '_Ctrl', '_Target', 'Node', '_Node'];
let found = 0;
for (const s of stems) for (const p of prefs) for (const sf of suffs) {
  for (const c of [p + s + sf, (p + s + sf).toLowerCase(), (p + s + sf).toUpperCase()]) {
    if (TARGETS.has(fnv1a64(c))) { console.log(`HIT ${fnv1a64(c)} = "${c}"`); found++; }
  }
}
console.log(`brute force hits: ${found}/3`);

// (b)+(c) on MotionArea sample
const file = '/home/hatch/workspace/bannon-2k26-clip-link/samples/MotionArea_00023_00028.clips';
const bytes = fs.readFileSync(file);
const layout = parse(bytes, { includeRaw: true });
const NAMES = { 1: 'J_Hips', 24: 'J_Root' };
for (const rec of layout.records) {
  const motionId = bytes.readUInt32LE(rec.offset + 0x08);
  const dec = parseClipsRecordBuffer(bytes, rec.index);
  const stream = bytes.subarray(dec.base, dec.base + dec.group.bytes);
  const animatedPos = [], animatedRot = [];
  const decode = (ti, g) => {
    const descs = [0, 1, 2].map(a => {
      const item = dec.rec.raw.group78[ti * 6 + g * 3 + a];
      return { scale: Buffer.from(item.hex.slice(0, 2), 'hex').readInt8(0), width: parseInt(item.hex.slice(2, 4), 16), rest: item.candidate.f32le[1] };
    });
    return evalGroup(stream, dec.bones[ti].groups[g], descs, rec.frameValue);
  };
  for (let ti = 0; ti < rec.trackIdentifiers.length; ti++) {
    if (decode(ti, 0)) animatedPos.push(ti);
    if (decode(ti, 1)) animatedRot.push(ti);
  }
  console.log(`\nmotion ${motionId} (${rec.frameValue}f): animated-POS tracks=[${animatedPos}] animated-ROT tracks=${animatedRot.length}/26 [${animatedRot.join(',')}]`);
  if (motionId === 24) {
    const root = decode(24, 0), yaw = decode(24, 1), hips = decode(1, 0);
    console.log('frame, rootX, rootZ, rootSpeed(cm/s), yaw(rad), hipsY(cm), hipsVel(cm/s)');
    let prevY = hips[0][1];
    for (let f = 0; f < rec.frameValue; f += 3) {
      const sp = f === 0 ? 0 : Math.hypot(root[f][0]-root[f-1][0], root[f][2]-root[f-1][2]) * 60;
      const hv = (hips[f][1] - prevY) * 60 / 3; prevY = hips[f][1];
      console.log(`${f}, ${root[f][0].toFixed(1)}, ${root[f][2].toFixed(1)}, ${sp.toFixed(0)}, ${yaw[f][1].toFixed(3)}, ${hips[f][1].toFixed(1)}, ${hv.toFixed(0)}`);
    }
  }
}
