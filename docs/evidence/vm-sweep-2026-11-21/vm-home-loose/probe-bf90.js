// Probe a CAK for Fenix (char 1453) files without extracting anything.
// Usage on VM: node probe-bf90.js <cak-path>
const path = require('path');
const E = '/data/2k/tools/cak-src/cak-foundry/cak-foundry/electron';
const target = process.argv[2];
async function main() {
  for (const w of ['cak20-reader.js', 'cak-reader.js']) {
    try {
      const mod = require(path.join(E, w));
      const arc = await mod.openArchive(target);
      console.log('OPENED with', w, '| files:', arc.files.length, '| key:', arc.key, '| keyRecovered:', arc.keyRecovered);
      const hits = arc.files.filter(f => /fenix|1453/i.test(f.name));
      console.log('FENIX/1453 HITS:', hits.length);
      for (const f of hits) {
        console.log(JSON.stringify({ id: f.id, name: f.name, type: f.type, stored: f.storedSize, expanded: f.expandedSize, extractable: f.extractable }));
      }
      const prefixes = {};
      for (const f of arc.files) { const p = f.name.split('/')[0]; prefixes[p] = (prefixes[p] || 0) + 1; }
      console.log('PREFIXES:', JSON.stringify(prefixes));
      const chars = arc.files.filter(f => f.name.startsWith('Characters/1453'));
      console.log('Characters/1453 files:', chars.length);
      for (const f of chars) console.log('  CHAR:', f.name, f.expandedSize);
      return;
    } catch (e) {
      console.log('FAILED with', w, ':', (e && e.message) || e);
    }
  }
  console.log('BOTH READERS FAILED');
  process.exit(1);
}
main();
