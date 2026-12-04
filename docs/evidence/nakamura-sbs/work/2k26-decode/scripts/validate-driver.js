'use strict';
// Validation: my lightweight decode-record.js vs Aurora's own
// parseClipsRecordBuffer + evalGroup path, on one small-file record.
// Compares per-frame pos + rot values for every track.
const fs = require('node:fs');
const path = require('node:path');
const CODEC = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-extract/aurora-clips-codec/animation-toolchain/animation/tools/clips-codec';
const { parseClipsRecordBuffer } = require(path.join(CODEC, 'parse-clips-record'));
const { readTrackDescriptors } = require(path.join(CODEC, 'read-track-descriptors'));
const { evalGroup } = require(path.join(CODEC, 'eval-group'));
const { decodeRecord } = require('./decode-record');

const FILE = '/home/hatch/workspace/nakamura-side-by-side/clips/2k26/MotionArea_33400_33500.clips';
const INDEX = 4; // Kinshasa 3, 421 frames, 26 tracks
const buf = fs.readFileSync(FILE);

const mine = decodeRecord(buf, INDEX);
console.log(`mine: exact=${mine.exact} frames=${mine.frames} tracks=${mine.trackCount} maxSegments=${mine.maxSegments}`);

const aurora = parseClipsRecordBuffer(buf, INDEX);
console.log(`aurora: exact=${aurora.consumed === aurora.totalBits} frames=${aurora.rec.frameValue} tracks=${aurora.bones.length}`);

let maxPosDiff = 0, maxRotDiff = 0, nullGroups = 0;
for (let b = 0; b < aurora.bones.length; b++) {
  const bone = aurora.bones[b];
  const descs = readTrackDescriptors(aurora, b);
  const stream = buf.subarray(aurora.base, aurora.base + aurora.group.bytes);
  const pos = evalGroup(stream, bone.groups[0], descs.slice(0, 3), aurora.rec.frameValue);
  const rot = evalGroup(stream, bone.groups[1], descs.slice(3, 6), aurora.rec.frameValue);
  if (pos === null || rot === null) { nullGroups++; continue; }
  for (let f = 0; f < aurora.rec.frameValue; f++) {
    for (let c = 0; c < 3; c++) {
      maxPosDiff = Math.max(maxPosDiff, Math.abs(pos[f][c] - mine.tracks[b].pos[f][c]));
      maxRotDiff = Math.max(maxRotDiff, Math.abs(rot[f][c] - mine.tracks[b].rot[f][c]));
    }
  }
}
console.log(`null (skipped) groups in aurora path: ${nullGroups}`);
console.log(`max |pos diff| = ${maxPosDiff}`);
console.log(`max |rot diff| = ${maxRotDiff}`);
console.log(maxPosDiff === 0 && maxRotDiff === 0 ? 'VALIDATION PASSED: bit-identical to Aurora path' : 'VALIDATION FAILED: values differ');
