'use strict';
const fs = require('node:fs'); const path = require('node:path');
const TOOLS = '/home/hatch/workspace/bannon-2k26-clip-link/aurora/animation-toolchain-src/animation-toolchain/animation/tools';
const { parse } = require(path.join(TOOLS, 'clips-layout'));
const { parseClipsRecordBuffer } = require(path.join(TOOLS, 'clips-codec/parse-clips-record'));
const { evalGroup } = require(path.join(TOOLS, 'clips-codec/eval-group'));
const bytes = fs.readFileSync('/home/hatch/workspace/bannon-2k26-clip-link/samples/MotionArea_00023_00028.clips');
const layout = parse(bytes, { includeRaw: true });
for (const rec of layout.records) {
  const motionId = bytes.readUInt32LE(rec.offset + 0x08);
  const dec = parseClipsRecordBuffer(bytes, rec.index);
  const stream = bytes.subarray(dec.base, dec.base + dec.group.bytes);
  const decode = (ti, g) => {
    const descs = [0,1,2].map(a => { const it = dec.rec.raw.group78[ti*6+g*3+a];
      return { scale: Buffer.from(it.hex.slice(0,2),'hex').readInt8(0), width: parseInt(it.hex.slice(2,4),16), rest: it.candidate.f32le[1] }; });
    return evalGroup(stream, dec.bones[ti].groups[g], descs, rec.frameValue);
  };
  const p25 = decode(25,0), r25 = decode(25,1), r23 = decode(23,1);
  const s = (arr) => arr ? `start=[${arr[0].map(v=>v.toFixed(2))}] end=[${arr[arr.length-1].map(v=>v.toFixed(2))}] range=[${[0,1,2].map(c=> (Math.max(...arr.map(p=>p[c]))-Math.min(...arr.map(p=>p[c]))).toFixed(2))}]` : 'static';
  console.log(`motion ${motionId}: track25 POS ${s(p25)}`);
  console.log(`           track25 ROT ${s(r25)}`);
  console.log(`           track23 ROT ${s(r23)}`);
}
