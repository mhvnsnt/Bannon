'use strict';
// Build a catalog of every .clips file in the extracted 2K26 subsets using
// Aurora's clips-layout parser (animation-toolchain-src). Output: compact JSON.
// Usage: node clip-catalog.js <root-dir> <out.json>
const fs = require('node:fs');
const path = require('node:path');
const layout = require('/data/2k/tools/animation-toolchain-src/animation-toolchain/animation/tools/clips-layout');

function walk(dir, out) {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else if (e.isFile() && e.name.endsWith('.clips')) out.push(p);
  }
  return out;
}

const root = process.argv[2];
const outFile = process.argv[3];
const files = walk(root, []).sort();
const catalog = { root, generatedAt: new Date().toISOString(), files: [], errors: [] };
let totalRecords = 0;
for (const file of files) {
  const rel = path.relative(root, file);
  try {
    const report = layout.parseFile(file, { includeRaw: false });
    const m = path.basename(file).match(/^MotionArea_(\d+)_(\d+)\.clips$/);
    const span = m ? (Number(m[2]) - Number(m[1])) : null;
    // Clip-record header u32 @ 0x08 is the motion ID (verified: the 5 records
    // of MotionArea_00023_00028.clips carry 23,24,25,26,27 in order;
    // CaeAdvanced records carry 65535 = none). Read it straight from the file.
    const raw = fs.readFileSync(file);
    catalog.files.push({
      file: rel, bytes: report.bytes, count: report.count, span,
      countEqualsSpan: span === null ? null : report.count === span,
      sha256: report.sha256,
      records: report.records.map((r) => ({
        index: r.index, id: r.id, length: r.length, fps: r.fps,
        frameValue: r.frameValue, trackCount: r.trackIdentifiers.length,
        group90Count: r.group90Profile.count,
        motionId: raw.readUInt32LE(r.offset + 0x08),
        header40: raw.readUInt32LE(r.offset + 0x40),
        header98: raw.readUInt32LE(r.offset + 0x98),
        header9c: raw.readUInt32LE(r.offset + 0x9c),
      })),
    });
    totalRecords += report.count;
  } catch (error) {
    catalog.errors.push({ file: rel, error: error.message });
  }
}
catalog.fileCount = catalog.files.length;
catalog.totalRecords = totalRecords;
fs.writeFileSync(outFile, JSON.stringify(catalog));
console.log(JSON.stringify({
  files: catalog.fileCount, totalRecords,
  errors: catalog.errors.length,
  spanMismatch: catalog.files.filter((f) => f.countEqualsSpan === false).map((f) => f.file),
  bytes: fs.statSync(outFile).size,
}, null, 1));
if (catalog.errors.length) console.log('ERRORS:', JSON.stringify(catalog.errors.slice(0, 10), null, 1));
