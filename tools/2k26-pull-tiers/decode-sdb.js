'use strict';
// WWE 2K26 SDB decode driver — reproduces assets/data/wwe2k26-sdb/*.strings.json
// from the raw (still container-encrypted) .sdb files extracted from
// bakedfile03.cak. Two stages, both vendored community code (see header notes):
//   1. sdb-container-2k26.js — strips the CAK v9.9 container layer
//      (ChaCha20 whole-entry + RotateCryptV9_9 first 256 bytes).
//   2. sdb-2k26.js — indexes the raw SDB and demangles each string payload
//      (SDBEditor 2.0.6 StringTransform, offset-keyed).
//
// Usage: node decode-sdb.js <raw-sdb-dir> <out-dir>
//   e.g. node decode-sdb.js ./sdb-raw ./strings
// Writes one <NAME>.strings.json per .sdb (flat { "<u32 id>": "<text>" })
// plus _manifest.json with counts and SHA-256s. Deterministic: re-running on
// the same inputs reproduces the landed JSONs byte-for-byte (verified
// 2026-11-21: ENG.strings.json md5 f0523989476a32160d3df006a4aee347, twice).
//
// Provenance + verification: docs/2K26-SDB-DECODED.md
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { decodeContainer } = require('./sdb-container-2k26.js');
const { indexRecords } = require('./sdb-2k26.js');

const [rawDir, outDir] = process.argv.slice(2);
if (!rawDir || !outDir) {
  console.error('Usage: node decode-sdb.js <raw-sdb-dir> <out-dir>');
  process.exit(2);
}
const sha256 = (buf) => crypto.createHash('sha256').update(buf).digest('hex');
fs.mkdirSync(outDir, { recursive: true });
const manifest = {
  decoder: 'AuroraForge NT100 2.2.25 sdb-container-2k26.js + sdb-2k26.js (free All-Source release)',
  decoder_source: 'https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases/releases/tag/v2.2.25',
  source_game: 'WWE 2K26 v1.06 (FitGirl), bakedfile03.cak Sdb/',
  decoded_date: new Date().toISOString().slice(0, 10),
  files: {}
};
const files = fs.readdirSync(rawDir).filter((f) => f.endsWith('.sdb')).sort();
for (const f of files) {
  const name = f.replace('.sdb', '');
  const raw = fs.readFileSync(path.join(rawDir, f));
  const decoded = decodeContainer(raw); // throws unless structurally valid
  const db = indexRecords(decoded);
  const count = decoded.readUInt32LE(4);
  const out = {};
  let empty = 0, controlChar = 0;
  for (let i = 0; i < count; i++) {
    const at = 8 + i * 12;
    const id = decoded.readUInt32LE(at + 8);
    const text = db.get(id).text;
    out[id] = text;
    if (!text) empty++;
    else if (/[\x00-\x08\x0b\x0c\x0e-\x1f\x7f]/.test(text)) controlChar++;
  }
  const json = JSON.stringify(out);
  fs.writeFileSync(path.join(outDir, `${name}.strings.json`), json);
  manifest.files[name] = {
    raw_sdb: f, raw_bytes: raw.length, raw_sha256: sha256(raw),
    decoded_sdb_sha256: sha256(decoded),
    strings_json: `${name}.strings.json`, strings_json_bytes: Buffer.byteLength(json),
    strings_json_sha256: sha256(Buffer.from(json)),
    count, empty, control_char_strings: controlChar
  };
  console.log(name, JSON.stringify({ count, empty, controlChar }));
}
manifest.total_strings = Object.values(manifest.files).reduce((n, f) => n + f.count, 0);
fs.writeFileSync(path.join(outDir, '_manifest.json'), JSON.stringify(manifest, null, 2));
console.log('total strings:', manifest.total_strings);
