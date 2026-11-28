'use strict';
// Generic FlatBuffers (.jsfb) walker for WWE 2K26 tables.
// Built on Aurora's jsfb-append-lib (pre-made parts first) — adds recursive
// field classification: string / vector-of-tables / vector-of-scalars /
// nested table / scalar. Ambiguous 4-byte fields try offset interpretation
// first (string, table, vector) and fall back to scalar values.
// Usage: node jsfb-walk.js <file.jsfb> [out.json] [--max-records N]
const fs = require('node:fs');
const lib = require('/home/hatch/workspace/bannon-2k26-clip-link/aurora/animation-converter-src/animation-converter/animation/tools/jsfb-append-lib.js');

const [file, out] = process.argv.slice(2).filter((a) => !a.startsWith('--'));
const maxRecords = Number((process.argv.find((a) => a.startsWith('--max-records=')) || '=').split('=')[1] || 0);
const buf = fs.readFileSync(file);

function tryString(at) {
  if (at + 4 > buf.length) return null;
  const n = buf.readUInt32LE(at);
  if (n === 0 || n > 4096 || at + 4 + n + 1 > buf.length) return null;
  if (buf[at + 4 + n] !== 0) return null;
  try {
    const s = buf.subarray(at + 4, at + 4 + n).toString('utf8');
    if ([...s].every((c) => c === '\n' || c === '\t' || (c >= ' ' && c <= '~') || c.charCodeAt(0) > 127)) return s;
  } catch { /* not utf8 */ }
  return null;
}

function tryVectorOfTables(at) {
  if (at + 4 > buf.length) return null;
  const count = buf.readUInt32LE(at);
  if (count === 0 || count > 100000) return null;
  if (at + 4 + count * 4 > buf.length) return null;
  const tables = [];
  for (let i = 0; i < count; i++) {
    const slot = at + 4 + i * 4;
    const rel = buf.readUInt32LE(slot);
    if (!rel) { tables.push(null); continue; }
    const t = lib.tableAt(buf, slot + rel);
    if (!t) return null;
    tables.push(t);
  }
  return { count, tables };
}

function tryScalarVector(at) {
  if (at + 4 > buf.length) return null;
  const count = buf.readUInt32LE(at);
  if (count === 0 || count > 65536) return null;
  // Compact candidate: count + a small head sample only. Full scalar
  // vectors are dumped by dedicated per-file decoders, not the walker.
  const avail = buf.length - (at + 4);
  if (count * 4 > avail && count * 2 > avail && count > avail) return null;
  const head = [];
  for (let i = 0; i < Math.min(count, 8) && at + 4 + i * 4 + 4 <= buf.length; i++) head.push(buf.readUInt32LE(at + 4 + i * 4));
  return { count, headU32: head, hexHead: buf.subarray(at + 4, at + 4 + Math.min(32, avail)).toString('hex') };
}

function walkTable(tpos, depth, seen) {
  const t = lib.tableAt(buf, tpos);
  if (!t) return null;
  const key = `t${tpos}`;
  if (seen.has(key)) return { $ref: tpos };
  seen.add(key);
  const fields = {};
  for (const f of t.fields) {
    fields[`f${f.field}`] = walkField(f, depth, seen);
  }
  return { $table: tpos, $osize: t.osize, fields };
}

function walkField(f, depth, seen) {
  const { at, size } = f;
  if (size === 1) return { u8: buf[at] };
  if (size === 2) return { u16: buf.readUInt16LE(at) };
  if (size === 8) {
    const u64 = buf.readBigUInt64LE(at);
    const f64 = buf.readDoubleLE(at);
    return { u64: u64.toString(), f64: Number.isFinite(f64) ? f64 : undefined, hex: buf.subarray(at, at + 8).toString('hex') };
  }
  if (size === 4) {
    const u = buf.readUInt32LE(at);
    const target = at + u;
    if (depth < 8 && target > at && target + 4 <= buf.length) {
      const s = tryString(target);
      if (s !== null) return { str: s };
      const tt = lib.tableAt(buf, target);
      if (tt) {
        const w = walkTable(target, depth + 1, seen);
        if (w) return { table: w };
      }
      const vt = tryVectorOfTables(target);
      if (vt) {
        const recs = vt.tables.map((tbl) => (tbl ? walkTable(tbl.table, depth + 1, seen) : null));
        return { vecTables: { count: vt.count, records: recs } };
      }
      // Scalar vector: only accept if the count is sane AND the vector
      // does not run into the next structure (heuristic: count*4 fits
      // within 1MB and values look non-random is too weak — accept when
      // count is small and the following bytes are zero-padded or the
      // vector is the last thing in its parent region; we record it as
      // a candidate and ALSO keep the scalar).
      const sv = tryScalarVector(target);
      if (sv && sv.count <= 65536) {
        return { u32: u, i32: buf.readInt32LE(at), f32: buf.readFloatLE(at), vecCandidate: sv };
      }
    }
    return { u32: u, i32: buf.readInt32LE(at), f32: buf.readFloatLE(at) };
  }
  // Odd sizes: FlatBuffers pads table tails, so a field whose computed span
  // is 5-8 bytes is usually a 4-byte uoffset + padding. Try the uoffset
  // first (string/table/vector), then fall back to raw hex.
  if (size >= 5 && size <= 8 && depth < 8) {
    const u = buf.readUInt32LE(at);
    const target = at + u;
    if (target > at && target + 4 <= buf.length) {
      const s = tryString(target);
      if (s !== null) return { str: s, size };
      const tt = lib.tableAt(buf, target);
      if (tt) {
        const w = walkTable(target, depth + 1, seen);
        if (w) return { table: w, size };
      }
      const vt = tryVectorOfTables(target);
      if (vt) {
        const recs = vt.tables.map((tbl) => (tbl ? walkTable(tbl.table, depth + 1, seen) : null));
        return { vecTables: { count: vt.count, records: recs }, size };
      }
    }
  }
  const hex = buf.subarray(at, at + size).toString('hex');
  const r = { hex, size };
  if (size >= 4) r.u32 = buf.readUInt32LE(at);
  return r;
}

const { root, ident } = lib.readHeader(buf);
const rootTable = walkTable(root, 0, new Set());
const result = { file, bytes: buf.length, ident, rootOffset: root, root: rootTable };
const json = JSON.stringify(result, null, 1);
if (out) {
  fs.writeFileSync(out, json);
  console.log(`wrote ${out} (${fs.statSync(out).size} bytes) ident=${ident} root=${root}`);
} else {
  console.log(json.slice(0, 6000));
}
