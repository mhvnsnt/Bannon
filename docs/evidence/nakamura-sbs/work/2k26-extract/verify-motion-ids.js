'use strict';
// verify-motion-ids.js — verify the 4 Kinshasa/Landslide .clips files contain
// clip records for their moves.
//
// Method (proven by the 2K26 clip-link lane, docs-README.md §4): every clip
// record in a MotionArea file stamps its motion number as a u32 at record
// offset 0x08. Verified on 4,543 MotionArea records: 100% of header motion
// IDs fall inside their file's range, 0 outside. Motion ID == move ID.
//
// Usage (on the Oracle VM):
//   node verify-motion-ids.js <dir-containing-the-4-clips>
//   e.g. node verify-motion-ids.js /data/2k/extracted/2k26-subsets/bakedfile03/Animation/Acts/Basic
//
// Exit 0 only if every target motion ID is found (>=1 record) in its file.
// Prints every matching record (index, frames, tracks, header @0x40) because
// one motion maps to MANY clip records (variants: attacker/receiver,
// male/female — roles are NOT labeled in the files; the @0x40 field is the
// open lead for variant roles). The decode job picks the attacker variant
// from this list.
const fs = require('node:fs');
const path = require('node:path');
const layout = require('/data/2k/tools/animation-toolchain-src/animation-toolchain/animation/tools/clips-layout');

const TARGETS = {
  'MotionArea_33000_33200.clips': { move: 33025, name: 'Kinshasa 1' },
  'MotionArea_33400_33500.clips': { move: 33400, name: 'Kinshasa 3' },
  'MotionArea_42550_42850.clips': { move: 42582, name: 'Kinshasa 2' },
  'MotionArea_50375_50990.clips': { move: 50821, name: 'Landslide' },
};

function main() {
  const dir = process.argv[2];
  if (!dir) throw new Error('Usage: node verify-motion-ids.js <clips-dir>');
  let allOk = true;
  const summary = {};
  for (const [file, target] of Object.entries(TARGETS)) {
    const full = path.join(dir, file);
    if (!fs.existsSync(full)) {
      console.log(`MISSING FILE: ${file}`);
      allOk = false;
      summary[file] = { error: 'missing file' };
      continue;
    }
    const report = layout.parseFile(full, { includeRaw: false });
    const raw = fs.readFileSync(full);
    const matches = [];
    for (const r of report.records) {
      const motionId = raw.readUInt32LE(r.offset + 0x08);
      if (motionId === target.move) {
        matches.push({
          index: r.index,
          id: r.id,
          frames: r.frameValue,
          fps: r.fps,
          tracks: r.trackIdentifiers.length,
          header40: raw.readUInt32LE(r.offset + 0x40),
        });
      }
    }
    const ok = matches.length > 0;
    if (!ok) allOk = false;
    console.log(`${ok ? 'OK  ' : 'FAIL'} ${file} (${target.name}, move ${target.move}): ` +
      `${report.count} records, ${matches.length} with header motion ID == ${target.move}`);
    for (const m of matches) {
      console.log(`     record #${m.index} id=${m.id} frames=${m.frames} fps=${m.fps} ` +
        `tracks=${m.tracks} header40=${m.header40}`);
    }
    summary[file] = { move: target.move, name: target.name, records: report.count, matches: matches.length, matchDetail: matches };
  }
  console.log(allOk ? 'VERIFY-MOTION-IDS: ALL 4 MOTIONS FOUND' : 'VERIFY-MOTION-IDS: FAILED');
  if (!allOk) process.exitCode = 1;
  return summary;
}

if (require.main === module) {
  try { main(); }
  catch (error) { console.error(`verify-motion-ids failed: ${error.message}`); process.exitCode = 1; }
}
module.exports = { TARGETS };
