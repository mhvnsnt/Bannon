'use strict';
// verify-motion-ids-animit.js — verify the 7 easy-moves .clips files from
// bakedfile03 contain clip records for their target motions.
// Adapted from the Nakamura Kinshasa verify-motion-ids.js (same method:
// header motion ID u32 @ record offset 0x08 == move ID).
// Usage (on the Oracle VM):
//   node verify-motion-ids-animit.js <dir-containing-the-7-clips>
// Exit 0 only if every target motion ID is found (>=1 record) in its file.
const fs = require('node:fs');
const path = require('node:path');
const layout = require('/data/2k/tools/animation-toolchain-src/animation-toolchain/animation/tools/clips-layout');

const TARGETS = {
  'MotionArea_50000_50369.clips': [{ move: 50005, name: 'Powerbomb 3' }, { move: 50079, name: 'Powerbomb 9' }, { move: 50199, name: 'Chokeslam 1' }],
  'MotionArea_11750_11800.clips': [{ move: 11753, name: 'Powerbomb 16' }, { move: 11752, name: 'Suplex 11' }],
  'MotionArea_04020_04050.clips': [{ move: 4022, name: 'Suplex 8' }],
  'MotionArea_15400_15430.clips': [{ move: 15409, name: 'German Suplex 7' }],
  'MotionArea_11700_11750.clips': [{ move: 11704, name: 'Sliding Clothesline 1' }, { move: 11706, name: 'Kneeling Clothesline' }],
  'MotionArea_18150_18200.clips': [{ move: 18152, name: 'Sliding Clothesline 2' }],
  'MotionArea_04650_05000.clips': [{ move: 4662, name: 'Reach - Chop' }],
};

function main() {
  const dir = process.argv[2];
  if (!dir) throw new Error('Usage: node verify-motion-ids-animit.js <clips-dir>');
  let allOk = true;
  for (const [file, targets] of Object.entries(TARGETS)) {
    const full = path.join(dir, file);
    if (!fs.existsSync(full)) {
      console.log(`MISSING FILE: ${file}`);
      allOk = false;
      continue;
    }
    const report = layout.parseFile(full, { includeRaw: false });
    const raw = fs.readFileSync(full);
    for (const target of targets) {
      let count = 0;
      const examples = [];
      for (const r of report.records) {
        if (raw.readUInt32LE(r.offset + 0x08) === target.move) {
          count++;
          if (examples.length < 3) examples.push(`#${r.index} ${r.frameValue}f ${r.trackIdentifiers.length}t`);
        }
      }
      const ok = count > 0;
      if (!ok) allOk = false;
      console.log(`${ok ? 'OK  ' : 'FAIL'} ${file} (${target.name}, move ${target.move}): ${report.count} records, ${count} matches [${examples.join(', ')}]`);
    }
  }
  console.log(allOk ? 'VERIFY-MOTION-IDS: ALL 11 MOTIONS FOUND' : 'VERIFY-MOTION-IDS: FAILED');
  if (!allOk) process.exitCode = 1;
}

if (require.main === module) {
  try { main(); }
  catch (error) { console.error(`verify-motion-ids-animit failed: ${error.message}`); process.exitCode = 1; }
}
