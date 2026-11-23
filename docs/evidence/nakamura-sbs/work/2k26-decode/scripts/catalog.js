'use strict';
// Catalog records in the 4 local 2K26 .clips files, selecting the target
// motion IDs by header motion ID (u32 @ payload+0x08).
const fs = require('node:fs');
const path = require('node:path');
const { parse } = require('/home/hatch/workspace/nakamura-side-by-side/work/2k26-extract/aurora-clips-codec/animation-toolchain/animation/tools/clips-layout');

const CLIPS_DIR = '/home/hatch/workspace/nakamura-side-by-side/clips/2k26';
const OUT = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode/output/catalog.json';
const TARGETS = { 33025: 'Kinshasa 1', 33400: 'Kinshasa 3', 42582: 'Kinshasa 2', 50821: 'Landslide' };

const files = fs.readdirSync(CLIPS_DIR).filter(f => f.endsWith('.clips')).sort();
const catalog = { generated: new Date().toISOString(), files: {}, targets: {} };
for (const file of files) {
  const full = path.join(CLIPS_DIR, file);
  const buf = fs.readFileSync(full);
  const parsed = parse(buf, { includeRaw: false });
  const records = parsed.records.map(rec => {
    const p = rec.offset;
    return {
      index: rec.index, id: rec.id, offset: p, length: rec.length,
      motionId: buf.readUInt32LE(p + 0x08),
      fps: rec.fps, frames: rec.frameValue,
      tracks: rec.trackIdentifiers.length,
      header40: buf.readUInt32LE(p + 0x40),
      header10: buf.readUInt32LE(p + 0x10),
      header14: buf.readUInt32LE(p + 0x14),
      header18: buf.readUInt32LE(p + 0x18),
      header1c: buf.readUInt32LE(p + 0x1c),
      group38: buf.readUInt32LE(p + 0x38),
      group60: buf.readUInt32LE(p + 0x60),
      descriptors: buf.readUInt32LE(p + 0x78),
      group90: buf.readUInt32LE(p + 0x90),
      trackIds: rec.trackIdentifiers,
    };
  });
  catalog.files[file] = { count: parsed.count, bytes: parsed.bytes, records: records.map(({ trackIds, ...r }) => r) };
  for (const rec of records) {
    const name = TARGETS[rec.motionId];
    if (name) {
      (catalog.targets[rec.motionId] = catalog.targets[rec.motionId] || { name, file, records: [] }).records.push(rec);
    }
  }
  console.log(`${file}: ${parsed.count} records, ${parsed.bytes} bytes`);
}
for (const [mid, t] of Object.entries(catalog.targets).sort((a, b) => a[0] - b[0])) {
  console.log(`\n== motion ${mid} (${t.name}) in ${t.file}: ${t.records.length} records`);
  for (const r of t.records) {
    console.log(`  idx ${r.index} id=${r.id} frames=${r.frames} tracks=${r.tracks} header40=${r.header40} desc=${r.descriptors} (tracks*6=${r.tracks * 6}) g38=${r.group38} g60=${r.group60} g90=${r.group90} fps=${r.fps} len=${r.length}`);
  }
}
fs.mkdirSync(path.dirname(OUT), { recursive: true });
fs.writeFileSync(OUT, JSON.stringify(catalog, null, 2));
console.log(`\nwrote ${OUT}`);
