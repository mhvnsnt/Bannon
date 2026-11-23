#!/usr/bin/env node
// Extract a .rar archive with node-unrar-js (WASM, no native unrar needed).
// Usage: node extract-rar.js <archive.rar> <outdir>
const fs = require('fs');
const path = require('path');
const { createExtractorFromData } = require('node-unrar-js');

async function main() {
  const [archive, outdir] = process.argv.slice(2);
  if (!archive || !outdir) { console.error('usage: extract-rar.js <archive> <outdir>'); process.exit(2); }
  const data = fs.readFileSync(archive);
  console.log(`archive: ${archive} (${data.length} bytes)`);
  const extractor = await createExtractorFromData({ data });
  const { files } = extractor.extract();
  console.log(`entries: ${files.length}`);
  let written = 0, bytes = 0;
  for (const f of files) {
    const name = f.fileHeader.name;
    const dest = path.join(outdir, name);
    if (f.fileHeader.flags.directory) { fs.mkdirSync(dest, { recursive: true }); continue; }
    fs.mkdirSync(path.dirname(dest), { recursive: true });
    const buf = Buffer.from(f.extraction);
    fs.writeFileSync(dest, buf);
    written++; bytes += buf.length;
    console.log(`  ${name} (${buf.length} B)`);
  }
  console.log(`wrote ${written} files, ${bytes} bytes -> ${outdir}`);
}
main().catch(e => { console.error('EXTRACT FAILED:', e.message); process.exit(1); });
