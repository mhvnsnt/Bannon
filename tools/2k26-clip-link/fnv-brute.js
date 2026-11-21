'use strict';
// Brute-force FNV-1a clip-name templates for MotionArea motions.
// For target motions, generate candidate names from template families and
// test against the clip IDs actually present in that motion's .clips file.
// Usage: node fnv-brute.js <clip-catalog.json> <motionId:file ...>
const fs = require('node:fs');
const { clipNameId } = require('./aurora/animation-toolchain-src/animation-toolchain/animation/tools/clips-layout');

const catalog = JSON.parse(fs.readFileSync(process.argv[2], 'utf8'));
const byFile = new Map(catalog.files.map((f) => [f.file, new Set(f.records.map((r) => r.id))]));

function candidates(m) {
  const out = new Set();
  const nums = ['00', '01', '02', '03', '04', '05', '06', '07', '08', '09', '10'];
  const letters = 'abcdefghijklmnopqrstuvwxyz'.split('');
  const suffixes = ['m', 'wm', 'f', 'M', 'F', 'a', 'b', 'c', 'd', 'x', ''];
  const mforms = [String(m), String(m).padStart(4, '0'), String(m).padStart(5, '0')];
  for (const mf of mforms) {
    for (const L of letters) {
      for (const n of nums) {
        for (const s of suffixes) {
          out.add(s ? `${mf}_${L}_${n}_${s}` : `${mf}_${L}_${n}`);
          out.add(s ? `${mf}_${L}_${n}_${s}_facial` : `${mf}_${L}_${n}_facial`);
        }
      }
    }
    for (const n of ['00', '01', '02']) {
      out.add(`${mf}_${n}_c0`);
      out.add(`${mf}_${n}_c1`);
    }
    out.add(`${mf}_a_00_m_01`);
    out.add(`${mf}_a_00_m_02`);
  }
  return [...out];
}

const targets = process.argv.slice(3); // "motionId:substring-of-file"
for (const t of targets) {
  const [motion, frag] = t.split(':');
  const file = catalog.files.find((f) => f.file.includes(frag));
  if (!file) { console.log(`no file matching ${frag}`); continue; }
  const ids = byFile.get(file.file);
  const cands = candidates(Number(motion));
  const hits = [];
  for (const name of cands) {
    if (ids.has(clipNameId(name))) hits.push(name);
  }
  console.log(`motion ${motion} file ${file.file} (${file.count} records, ${cands.length} candidates): ${hits.length} hits`);
  for (const h of hits) console.log(`  HIT ${h} -> ${clipNameId(h)}`);
}
