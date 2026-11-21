// Read-only CAK cataloger: TOC/header reads only, NO extraction.
// Usage on VM: node /dev/shm/coverage/catcak.js <cak-path...>
// Writes summary JSON (one line per CAK) to stdout, and the full file-list
// catalog as <base>-catalog.json.gz to /dev/shm/coverage/ (RAM, not disk).
// Readers live in /data/2k/tools (read-only use; never modified).
const fs = require('fs'), zlib = require('zlib'), path = require('path');
const OUT = '/dev/shm/coverage';
fs.mkdirSync(OUT, { recursive: true });
const readers = [
  ['foundry-cak20', '/data/2k/tools/cak-src/cak-foundry/cak-foundry/electron/cak20-reader.js'],
  ['foundry-cak', '/data/2k/tools/cak-src/cak-foundry/cak-foundry/electron/cak-reader.js'],
  ['umbrella-cak20', '/data/2k/tools/cak-src/cak-foundry/umbrella-app/electron/cak20-reader.js'],
  ['umbrella-cak', '/data/2k/tools/cak-src/cak-foundry/umbrella-app/electron/cak-reader.js'],
];
const safe = (k, v) => (typeof v === 'bigint' ? v.toString() : v);
(async () => {
  for (const cak of process.argv.slice(2)) {
    const base = path.basename(cak, '.cak');
    let opened = null, readerName = null, lastErr = '';
    for (const [name, modPath] of readers) {
      try {
        const mod = require(modPath);
        const arc = await mod.openArchive(cak);
        opened = arc; readerName = name; break;
      } catch (e) { lastErr = String((e && e.message) || e).slice(0, 400); }
    }
    if (!opened) { console.log(JSON.stringify({ cak, ok: false, error: lastErr })); continue; }
    const files = opened.files || [];
    const byFolder = {}, byType = {}, byFolderBytes = {};
    let expanded = 0, stored = 0, named = 0;
    for (const f of files) {
      const nm = f.name || f.nativeName || '';
      if (nm) named++;
      const top = (nm.split('/')[0] || '(root)').slice(0, 60);
      byFolder[top] = (byFolder[top] || 0) + 1;
      const t = String(f.type || (nm.includes('.') ? nm.split('.').pop() : '(none)')).slice(0, 20);
      byType[t] = (byType[t] || 0) + 1;
      expanded += f.expandedSize || 0; stored += f.storedSize || 0;
      byFolderBytes[top] = (byFolderBytes[top] || 0) + (f.expandedSize || 0);
    }
    let gzBytes = 0, gzErr = '';
    try {
      const gz = zlib.gzipSync(JSON.stringify(files, safe));
      fs.writeFileSync(path.join(OUT, base + '-catalog.json.gz'), gz);
      gzBytes = gz.length;
    } catch (e) { gzErr = String(e.message).slice(0, 200); }
    console.log(JSON.stringify({
      cak, ok: true, reader: readerName,
      archiveName: opened.archiveName, key: opened.key, keyRecovered: opened.keyRecovered,
      fileCount: files.length, namedCount: named,
      expandedBytes: expanded, storedBytes: stored,
      catalogGzBytes: gzBytes, catalogGzErr: gzErr,
      byFolder, byType, byFolderBytes,
    }));
  }
})();
