// extract_bricks.cjs — pull the show/mode bricks VERBATIM out of the live
// BANNON_v150.html snapshot (downloaded from http://132.145.194.139/bannon/)
// into bricks/<n>_<name>.js so the headless harness loads the exact live code.
// No edits to the brick bodies: only a provenance header comment is prepended.
// Usage: node extract_bricks.cjs
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const DIR = __dirname;
const HTML = path.join(DIR, 'BANNON_v150.live.html');
const OUT = path.join(DIR, 'bricks');
fs.mkdirSync(OUT, { recursive: true });

const html = fs.readFileSync(HTML, 'utf-8');
const scripts = [...html.matchAll(/<script[^>]*>([\s\S]*?)<\/script>/g)].map(m => m[1]);
console.log('live html bytes:', Buffer.byteLength(html), 'sha256:', crypto.createHash('sha256').update(html).digest('hex'));
console.log('script blocks:', scripts.length);

// block index -> short name (verified by reading the live file 2026-11-23)
const WANT = {
  36:  'fighter_moveset_roster',
  132: 'jukebox',
  133: 'universe',
  135: 'story',
  136: 'career',
  147: 'godwithin',
  148: 'promotions',
  151: 'environments',
  154: 'training_minigames',
  169: 'cards_myfaction',
  189: 'life',
  256: 'create_show_2k26',
  259: 'k26_entrance_data',
  260: 'k26_championships',
  261: 'k26_matchtypes',
  262: 'k26_systems_data',
  263: 'k26_modes_and_godwithin_island',
  265: 'create_arena_2k26',
  266: 'shows_7_weekly',
  268: 'sdb2k26',
  269: 'caw2k26_parts',
  270: 'clips2k26',
  271: 'island_content',
};

const manifest = {};
for (const [idx, name] of Object.entries(WANT)) {
  const i = Number(idx);
  const body = scripts[i];
  if (body == null) { console.log(`MISSING block ${i} (${name})`); manifest[name] = { block: i, missing: true }; continue; }
  const file = `${String(i).padStart(3, '0')}_${name}.js`;
  const header = `// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)\n// script block ${i} of ${scripts.length}, ${body.length} chars, sha256 ${crypto.createHash('sha256').update(body).digest('hex').slice(0, 16)}…\n// DO NOT EDIT the body below; the harness loads it as-is.\n`;
  fs.writeFileSync(path.join(OUT, file), header + body);
  manifest[name] = { block: i, file, chars: body.length };
  console.log(`block ${i} -> ${file} (${body.length} chars)`);
}
fs.writeFileSync(path.join(DIR, 'bricks_manifest.json'), JSON.stringify({ source: 'BANNON_v150.live.html', blocks: scripts.length, manifest }, null, 2));
console.log('wrote bricks_manifest.json');
