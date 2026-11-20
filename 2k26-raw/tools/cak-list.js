// Headless CAK lister: node cak-list.js <cak-path> [reader]
// reader: cak20 (2K26 v9.9 path) or cak (v9.3 path). Default: try cak20, fall back to cak.
const path = require('path');
const E = '/data/2k/tools/cak-src/cak-foundry/cak-foundry/electron';
const target = process.argv[2];
const which = process.argv[3] || 'cak20';
async function main() {
  const mod = require(path.join(E, which === 'cak' ? 'cak-reader.js' : 'cak20-reader.js'));
  console.log('reader:', which, '| file:', target);
  const arc = await mod.openArchive(target);
  console.log('openArchive OK, keys:', Object.keys(arc || {}).slice(0, 20));
  if (mod.publicSummary) {
    const s = await mod.publicSummary(arc);
    console.log('summary:', JSON.stringify(s, null, 2).slice(0, 3000));
  }
  if (mod.searchFiles) {
    const all = await mod.searchFiles(arc, {});
    console.log('searchFiles count:', Array.isArray(all) ? all.length : typeof all);
    if (Array.isArray(all)) console.log(JSON.stringify(all.slice(0, 10), null, 2));
  }
}
main().catch(e => { console.error('ERROR:', e && e.stack || e); process.exit(1); });
