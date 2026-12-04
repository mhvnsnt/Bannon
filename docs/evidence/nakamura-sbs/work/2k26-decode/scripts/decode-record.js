'use strict';
// Whole-record .clips decode driver (the missing piece from decode-path.md).
// Parses one record's group90 stream and emits per-frame joint transforms
// (position + rotation-vector + quaternion) as JSON.
//
// Reuses Aurora's proven codec pieces (BitReader, parseTimingGroup,
// evalGroup) but does its own lightweight container/record parse so it
// doesn't build clips-layout's raw-entry objects for every record in a
// big file (the 53 MB Landslide file has 2,190 records).
//
// ROTATION NOTE: Aurora's rot-to-quat.js is DEAD CODE (never required
// anywhere in either 2.1.14 zip) and its small-angle branch is wrong as
// transcribed: s = 0.003000020980834961 + len^2, where sin(len)/len needs
// s -> 1 as len -> 0. It would flatten every sub-1-radian rotation and
// produce non-unit quaternions. This driver uses the correct quaternion
// log-map exp: s = sin(len)/len (series 1 - len^2/6 near 0), w = cos(len),
// then normalizes. The len > 1 branch of Aurora's formula agrees.
const fs = require('node:fs');
const path = require('node:path');

const CODEC = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-extract/aurora-clips-codec/animation-toolchain/animation/tools/clips-codec';
const { BitReader } = require(path.join(CODEC, 'bit-reader'));
const { parseTimingGroup } = require(path.join(CODEC, 'parse-timing-group'));
const { evalGroup } = require(path.join(CODEC, 'eval-group'));

const u64 = (buf, off) => `0x${buf.readBigUInt64LE(off).toString(16).toUpperCase().padStart(16, '0')}`;

// Correct rotation-vector (quaternion log map, magnitude = half-angle) -> quat.
function rotVecToQuat(v) {
  const [x, y, z] = v;
  const len = Math.sqrt(x * x + y * y + z * z);
  let s;
  if (len < 1e-8) return [0, 0, 0, 1];
  if (len < 1e-4) s = 1 - (len * len) / 6; // series for sin(len)/len
  else s = Math.sin(len) / len;
  const q = [s * x, s * y, s * z, Math.cos(len)];
  const n = Math.sqrt(q[0] * q[0] + q[1] * q[1] + q[2] * q[2] + q[3] * q[3]);
  return q.map(c => c / n);
}

// Minimal container parse: returns { count, records: [{index,id,offset,length}] }
function parseContainer(buf) {
  if (buf.length < 0x18 || !buf.subarray(0, 0x10).every(v => v === 0)) throw new Error('invalid .clips header');
  const count = buf.readUInt32LE(0x10);
  if (count === 0 || count !== buf.readUInt32LE(0x14) || count > 100000) throw new Error('invalid .clips count');
  const records = [];
  for (let i = 0; i < count; i++) {
    const t = 0x18 + i * 16;
    records.push({ index: i, id: u64(buf, t), length: buf.readUInt32LE(t + 8), offset: buf.readUInt32LE(t + 12) });
  }
  return { count, records };
}

// Parse one record's fixed sections + descriptors + group90 stream.
function parseRecordSections(buf, rec) {
  const p = buf.subarray(rec.offset, rec.offset + rec.length);
  if (p.length < 0xA0) throw new Error(`record ${rec.index} shorter than fixed header`);
  if (u64(p, 0) !== rec.id) throw new Error(`record ${rec.index} id mismatch`);
  const trackCount = p.readUInt32LE(0x20);
  const g38 = p.readUInt32LE(0x38);
  const g60 = p.readUInt32LE(0x60);
  const descCount = p.readUInt32LE(0x78);
  const g90 = p.readUInt32LE(0x90);
  const expected = 0xA0 + trackCount * 8 + g38 * 4 + g60 * 8 + descCount * 8 + g90 * 8;
  if (expected !== p.length) throw new Error(`record ${rec.index} section coverage mismatch (${expected} != ${p.length})`);
  if (descCount !== trackCount * 6) throw new Error(`record ${rec.index}: facial-extra layout (desc ${descCount} != tracks*6 ${trackCount * 6})`);
  const trackIds = Array.from({ length: trackCount }, (_, i) => u64(p, 0xA0 + i * 8));
  const g78Off = 0xA0 + trackCount * 8 + g38 * 4 + g60 * 8;
  const g90Off = g78Off + descCount * 8;
  // descriptors: [scale:int8][width:u8][2 pad][rest:f32]
  const descriptors = Array.from({ length: descCount }, (_, i) => {
    const o = g78Off + i * 8;
    return { scale: p.readInt8(o), width: p.readUInt8(o + 1), rest: p.readFloatLE(o + 4) };
  });
  const stream = p.subarray(g90Off, g90Off + g90 * 8);
  return {
    motionId: p.readUInt32LE(0x08), fps: p.readFloatLE(0x0C),
    header40: p.readUInt32LE(0x40), frames: p.readUInt32LE(0x44),
    trackCount, trackIds, descriptors, stream, g90Bytes: g90 * 8,
  };
}

// Decode one record (by index) from an already-read .clips buffer.
// boneNames: optional Map trackId -> bone name for the output.
function decodeRecord(buf, recordIndex, boneNames) {
  const { records } = parseContainer(buf);
  const rec = records[recordIndex];
  if (!rec) throw new Error(`record index ${recordIndex} out of range (0..${records.length - 1})`);
  const s = parseRecordSections(buf, rec);
  const rd = new BitReader(s.stream);
  const totalBits = s.g90Bytes * 8;
  const tracks = [];
  let maxSegments = 0;
  for (let t = 0; t < s.trackCount; t++) {
    const descs = s.descriptors.slice(t * 6, t * 6 + 6);
    const groups = [];
    for (let g = 0; g < 6; g += 3) {
      const widths = [descs[g].width, descs[g + 1].width, descs[g + 2].width];
      const grp = parseTimingGroup(rd, s.frames, widths);
      maxSegments = Math.max(maxSegments, grp.entries.length);
      groups.push(grp);
    }
    // evalGroup returns null for skipped (all-static) groups: fill rest values.
    const fillRest = ds => Array.from({ length: s.frames }, () => [ds[0].rest, ds[1].rest, ds[2].rest]);
    const pos = evalGroup(s.stream, groups[0], descs.slice(0, 3), s.frames) || fillRest(descs.slice(0, 3));
    const rot = evalGroup(s.stream, groups[1], descs.slice(3, 6), s.frames) || fillRest(descs.slice(3, 6));
    if (pos.length !== s.frames || rot.length !== s.frames) throw new Error(`track ${t}: decoded frame count mismatch`);
    const quat = rot.map(rotVecToQuat);
    tracks.push({
      track: t, id: s.trackIds[t],
      name: boneNames ? (boneNames.get(s.trackIds[t]) || null) : null,
      pos, rot, quat,
      groupsSkipped: [groups[0].skipped === true, groups[1].skipped === true],
    });
  }
  return {
    clipId: rec.id, recordIndex, motionId: s.motionId, fps: s.fps,
    frames: s.frames, header40: s.header40, trackCount: s.trackCount,
    exact: rd.pos === totalBits, consumedBits: rd.pos, totalBits,
    maxSegments, tracks,
  };
}

const r6 = v => Math.round(v * 1e6) / 1e6;
function roundTrack(track) {
  return {
    track: track.track, id: track.id, name: track.name,
    groupsSkipped: track.groupsSkipped,
    pos: track.pos.map(p => p.map(r6)),
    rot: track.rot.map(p => p.map(r6)),
    quat: track.quat.map(p => p.map(r6)),
  };
}

if (require.main === module) {
  const [,, file, indexArg, outDir] = process.argv;
  if (!file || indexArg === undefined) {
    console.error('Usage: node decode-record.js <file.clips> <recordIndex> [outDir]');
    process.exit(1);
  }
  const buf = fs.readFileSync(file);
  const decoded = decodeRecord(buf, Number(indexArg));
  const out = {
    source: path.basename(file), ...decoded,
    tracks: decoded.tracks.map(roundTrack),
  };
  const dir = outDir || '.';
  fs.mkdirSync(dir, { recursive: true });
  const outPath = path.join(dir, `${path.basename(file, '.clips')}_rec${indexArg}_m${decoded.motionId}.json`);
  fs.writeFileSync(outPath, JSON.stringify(out));
  console.log(`decoded record ${indexArg} motion ${decoded.motionId}: ${decoded.frames} frames, ${decoded.trackCount} tracks, exact=${decoded.exact} (${decoded.consumedBits}/${decoded.totalBits} bits), maxSegments=${decoded.maxSegments}`);
  console.log(`wrote ${outPath}`);
}

module.exports = { decodeRecord, rotVecToQuat, parseContainer, parseRecordSections };
