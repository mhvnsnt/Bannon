'use strict';
// Compact structural digest of a jsfb-walk JSON: root fields, vector counts,
// per-record field shapes, and a few sample records.
const fs = require('node:fs');
const file = process.argv[2];
const d = JSON.parse(fs.readFileSync(file, 'utf8'));
console.log(`== ${file} ident=${d.ident} bytes=${d.bytes}`);

function scalarOf(v) {
  if (v === null || v === undefined) return 'null';
  if (v.str !== undefined) return `str=${JSON.stringify(v.str)}`;
  if (v.u32 !== undefined) return `u32=${v.u32}${v.f32 !== undefined && v.f32 !== 0 ? ` f32=${v.f32}` : ''}`;
  if (v.u16 !== undefined) return `u16=${v.u16}`;
  if (v.u8 !== undefined) return `u8=${v.u8}`;
  if (v.u64 !== undefined) return `u64=${v.u64}`;
  if (v.hex !== undefined) return `hex=${v.hex}`;
  if (v.table) return `table(osize=${v.table.$osize}, fields=${Object.keys(v.table.fields || {}).join(',')})`;
  if (v.vecTables) return `vecTables(count=${v.vecTables.count})`;
  if (v.vecCandidate) return `vecCand(count=${v.vecCandidate.count}, head=${JSON.stringify(v.vecCandidate.headU32)})`;
  return JSON.stringify(v).slice(0, 80);
}

function showTable(t, label, depth) {
  if (!t || !t.fields) { console.log(`${'  '.repeat(depth)}${label}: (no fields)`); return; }
  const keys = Object.keys(t.fields);
  console.log(`${'  '.repeat(depth)}${label}: table@${t.$table} osize=${t.$osize} fields=[${keys.join(', ')}]`);
  for (const k of keys) {
    const v = t.fields[k];
    if (v && v.vecTables) {
      const recs = v.vecTables.records;
      console.log(`${'  '.repeat(depth + 1)}${k}: vecTables count=${v.vecTables.count}`);
      if (recs.length) {
        const r0 = recs.find((r) => r && r.fields);
        if (r0) {
          const shape = {};
          for (const rec of recs.slice(0, 200)) {
            if (!rec || !rec.fields) continue;
            const sig = Object.keys(rec.fields).join(',');
            shape[sig] = (shape[sig] || 0) + 1;
          }
          console.log(`${'  '.repeat(depth + 2)}record field-shapes (first 200): ${JSON.stringify(shape)}`);
          for (let i = 0; i < Math.min(3, recs.length); i++) {
            const r = recs[i];
            if (!r || !r.fields) { console.log(`${'  '.repeat(depth + 2)}[${i}] null`); continue; }
            const parts = Object.entries(r.fields).map(([fk, fv]) => `${fk}=${scalarOf(fv)}`);
            console.log(`${'  '.repeat(depth + 2)}[${i}] ${parts.join(' | ')}`);
          }
        } else {
          console.log(`${'  '.repeat(depth + 2)}(records are not tables)`);
        }
      }
    } else if (v && v.table) {
      showTable(v.table, `${k} (nested)`, depth + 1);
    } else {
      console.log(`${'  '.repeat(depth + 1)}${k}: ${scalarOf(v)}`);
    }
  }
}

showTable(d.root, 'root', 0);
