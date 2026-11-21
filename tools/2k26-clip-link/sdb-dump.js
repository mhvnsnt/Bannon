'use strict';
// Dump all strings from a 2K26 .sdb file using Aurora's sdb-2k26 codec.
// Usage: node sdb-dump.js <file.sdb> <out.json>
const fs = require('node:fs');
const { indexRecords } = require('./aurora/animation-toolchain-src/animation-toolchain/animation/tools/sdb-2k26');

const [file, out] = process.argv.slice(2);
const buf = fs.readFileSync(file);
const idx = indexRecords(buf);
console.log(`version=${idx.version} count=${idx.count}`);
const records = [];
// indexRecords only exposes get(id); re-read the table for ids.
for (let i = 0; i < idx.count; i++) {
  const at = 8 + i * 12;
  const id = buf.readUInt32LE(at + 8);
  const rec = idx.get(id);
  records.push({ id, offset: rec.offset, length: rec.length, text: rec.text });
}
fs.writeFileSync(out, JSON.stringify({ file, version: idx.version, count: idx.count, records }));
console.log(`wrote ${out} (${fs.statSync(out).size} bytes)`);
