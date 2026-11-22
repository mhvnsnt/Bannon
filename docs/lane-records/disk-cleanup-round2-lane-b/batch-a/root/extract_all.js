// Extract all Batch A archives: RARs via node-unrar-js (WASM, no binary needed),
// ZIPs via system unzip. Usage: node extract_all.js
const { createExtractorFromFile } = require('/home/hatch/workspace/bannon-gta-convert/node_modules/node-unrar-js');
const { execSync } = require('child_process');
const fs = require('fs');
const path = require('path');

const DL = '/home/hatch/workspace/bannon-pull-batch-a/downloads';
const OUT = '/home/hatch/workspace/bannon-pull-batch-a/extracted';

const rars = [
  ['Christian_Cage_2K22_JOEMASHUPS.rar', 'christian'],
  ['toshiaki_kawada_Dimma.rar', 'kawada'],
  ['gedo_dimma.rar', 'gedo'],
  ['Syxx_Superbrawl7_2K25.rar', 'syxx2k25'],
  ['Vince_McMahon_98_Suit_2K26.rar', 'vince_suit'],
  ['Vince_McMahon_1980s_Announcer_2K26.rar', 'vince_announcer'],
  ['Billy_Gunn_Bannock.rar', 'billy_gunn'],
];
const zips = [
  ['Vince_McMahon_1998_tank_top.zip', 'vince98'],
  ['DLo_Brown_Attires.zip', 'dlo'],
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
  console.log('=== ALL DONE ===');
})();
