'use strict';
// list-cak-search.js — list a 2K26 CAK (full or PARTIAL) and search it for
// Nakamura's .mcd files. Proven 2026-11-20 on the GameDrive PARTIAL
// bakedfile90.cak (11% present): openArchive succeeds when the FDIR header +
// file-table spans are present, and the listing is trustworthy (all 219 names
// resolved, 0 warnings, key recovered).
//
// Usage (on the Oracle VM):
//   node list-cak-search.js <cak-path> [catalog-out.json.gz]
//   e.g. node list-cak-search.js /data/2k/extracted/2k26/bakedfile80.cak
//        /data/2k/extracted/2k26-subsets/bakedfile80-catalog.json.gz
//
// Prints: archive summary, .mcd count, Nakamura/630 entries (any), the full
// Characters/ folder list, top-level dir counts, unresolved-name count.
// Exit 0 always on a successful open (a "not found" is a finding, not an
// error); exit 1 only if the CAK cannot be opened at all (header/table spans
// missing or corrupt).
// If a catalog path is given, the full file list is saved gzipped (same
// convention as the sourcing lane's bakedfileXX-catalog.json.gz).
const fs = require('node:fs');
const zlib = require('node:zlib');
const mod = require('/data/2k/tools/cak-src/cak-foundry/cak-foundry/electron/cak-reader.js');

async function main() {
  const target = process.argv[2];
  const catalogOut = process.argv[3] || null;
  if (!target) throw new Error('Usage: node list-cak-search.js <cak-path> [catalog-out.json.gz]');
  const arc = await mod.openArchive(target);
  console.log(`archive: ${arc.archiveName} | key: ${arc.key} | keyRecovered: ${arc.keyRecovered} | files: ${arc.files.length} | warnings: ${JSON.stringify(arc.warnings || [])}`);
  const files = arc.files;
  const mcd = files.filter(f => (f.name || '').endsWith('.mcd'));
  console.log(`.mcd files: ${mcd.length}`);
  const nak = files.filter(f => /630_|nakamura/i.test(f.name || ''));
  console.log(`Nakamura/630 entries: ${nak.length}`);
  for (const f of nak) {
    console.log(`  NAK: ${f.name} | id=${f.id} expanded=${f.expandedSize} offset=${f.offset} extractable=${f.extractable}`);
  }
  const nakMcd = mcd.filter(f => /630_/i.test(f.name || ''));
  console.log(`Nakamura .mcd files: ${nakMcd.length}`);
  for (const f of nakMcd) console.log(`  NAK-MCD: ${f.name} | id=${f.id} expanded=${f.expandedSize}`);
  const chars = new Set();
  for (const f of files) { const n = f.name || ''; if (n.startsWith('Characters/')) chars.add(n.split('/')[1]); }
  const cl = [...chars].sort();
  console.log(`Characters/ folders: ${cl.length}`);
  if (cl.length) console.log(`  ${cl.join(', ')}`);
  const tops = {};
  for (const f of files) { const t = (f.name || '').split('/')[0]; tops[t] = (tops[t] || 0) + 1; }
  console.log(`top-level dirs: ${JSON.stringify(tops)}`);
  console.log(`unresolved names: ${files.filter(f => f.nameResolved === false).length}`);
  if (catalogOut) {
    const gz = zlib.gzipSync(JSON.stringify(files));
    fs.writeFileSync(catalogOut, gz);
    console.log(`catalog saved: ${catalogOut} (${gz.length} bytes gzipped, ${files.length} entries)`);
  }
  console.log(nakMcd.length > 0
    ? 'VERDICT: NAKAMURA .mcd IS IN THIS CAK — pull it with cak-extract-plan.js'
    : 'VERDICT: no Nakamura .mcd in this CAK');
}

main().catch(e => { console.error('ERROR:', (e && e.stack) || e); process.exit(1); });
