// Batch C extraction: RARs via node-unrar-js (WASM, no binary needed),
// ZIPs via system unzip. 7z handled by extract_7z.py (py7zr).
// Usage: node extract_all_c.js
const { createExtractorFromFile } = require('/home/hatch/workspace/bannon-gta-convert/node_modules/node-unrar-js');
const { execSync } = require('child_process');
const fs = require('fs');
const path = require('path');

const DL = '/home/hatch/workspace/bannon-hunt-72/batch-c/downloads';
const OUT = '/home/hatch/workspace/bannon-hunt-72/batch-c/extracted';

const rars = [
  ['tatanka_2k19', 'tatanka'],
  ['kushida_2k25.rar', 'kushida'],
  ['danielson_2k22', 'danielson'],
  ['lio_rush_2k22', 'lio_rush'],
  ['wardlow_2k23', 'wardlow'],
];
const zips = [
  ['komander_2k23', 'komander'],
  ['keith_lee_2k24', 'keith_lee'],
];

(async () => {
  for (const [file, dir] of rars) {
    const fp = path.join(DL, file);
    const tp = path.join(OUT, dir);
    fs.mkdirSync(tp, { recursive: true });
    console.log(`== ${file} -> ${dir}`);
    try {
      const extractor = await createExtractorFromFile({ filepath: fp, targetPath: tp });
      const list = extractor.getFileList();
      const names = [...list.fileHeaders].map(h => h.name);
      console.log(`   ${names.length} entries`);
      const res = extractor.extract();
      const files = [...res.files];
      console.log(`   extracted ${files.length} files`);
    } catch (e) {
      console.log(`   FAILED: ${e.message}`);
    }
  }
  for (const [file, dir] of zips) {
    const fp = path.join(DL, file);
    const tp = path.join(OUT, dir);
    fs.mkdirSync(tp, { recursive: true });
    console.log(`== ${file} -> ${dir}`);
    try {
      execSync(`unzip -o -q "${fp}" -d "${tp}"`, { stdio: 'pipe' });
      console.log('   extracted OK');
    } catch (e) {
      console.log(`   FAILED: ${e.message}`);
    }
  }
  console.log('EXTRACTION DONE');
})();
