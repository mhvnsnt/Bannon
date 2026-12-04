// extract_roster.cjs — statically extract the REAL roster from BANNON_v150.src.html
// (the same data ROSTER_ALL() returns at runtime) for the standalone picker capture.
// Sources, mirroring the engine's own assembly:
//   1. MOVESET_DB base block (line ~2801) + Object.assign block (~2840) + MOVESET_DB.X = ...
//   2. CHAR_META literal (~2879) for label/colors/faction/bio/archetype.
//   3. _addChar('KEY', {meta...}) calls (107) — each adds CHAR_META + a MOVESET_DB entry
//      built from _ARCH_STATS by archetype (the real code's table, copied verbatim).
//   4. ROSTER_SPEC styles (default ORTHODOX, as ROSTER_ALL does).
// Output: roster-extract.json { movesetDb, roster, count } — no code is executed;
// fields are pulled with targeted regexes over the data literals only.
const fs = require('fs');
const path = require('path');

const SRC = path.join(process.env.HOME, 'workspace/bannon-upgrade/BANNON_v150.src.html');
const html = fs.readFileSync(SRC, 'utf8');

function strField(obj, field) {
  const m = obj.match(new RegExp(field + ":\\s*'((?:[^'\\\\]|\\\\.)*)'"));
  if (m) return m[1].replace(/\\'/g, "'").replace(/\\\\/g, '\\');
  const m2 = obj.match(new RegExp(field + ':\\s*"((?:[^"\\\\]|\\\\.)*)"'));
  return m2 ? m2[1] : null;
}
function hexField(obj, field) {
  const m = obj.match(new RegExp(field + ':\\s*(0x[0-9a-fA-F]+|\\d+)'));
  return m ? parseInt(m[1], m[1].startsWith('0x') ? 16 : 10) : null;
}
function boolField(obj, field) {
  const m = obj.match(new RegExp(field + ':\\s*(true|false)'));
  return m ? m[1] === 'true' : null;
}

// ── 1. MOVESET_DB entries (one-line stat blocks, all three shapes) ──────────────────────
const movesetDb = {};
const statRe = /(?:^|\n)\s*(?:MOVESET_DB\.|)([A-Z][A-Z0-9_]*):\s*\{\s*maxHp:(\d+),\s*stamina:(\d+),\s*chin:(\d+),\s*speedMultiplier:([\d.]+),\s*powerMultiplier:([\d.]+),\s*moves:\[([^\]]*)\]/g;
let m;
while ((m = statRe.exec(html)) !== null) {
  const key = m[1];
  if (movesetDb[key]) continue;
  movesetDb[key] = { maxHp: +m[2], stamina: +m[3], chin: +m[4],
    speedMultiplier: +m[5], powerMultiplier: +m[6],
    moves: (m[7].match(/'([^']*)'/g) || []).map((s) => s.slice(1, -1)) };
}
// MOVESET_DB.X = { ... } shape (JAGER, TARZANIAN_DEVIL)
const assignRe = /MOVESET_DB\.([A-Z][A-Z0-9_]*)\s*=\s*\{\s*maxHp:(\d+),\s*stamina:(\d+),\s*chin:(\d+),\s*speedMultiplier:([\d.]+),\s*powerMultiplier:([\d.]+),\s*moves:\[([^\]]*)\]/g;
while ((m = assignRe.exec(html)) !== null) {
  const key = m[1];
  if (movesetDb[key]) continue;
  movesetDb[key] = { maxHp: +m[2], stamina: +m[3], chin: +m[4],
    speedMultiplier: +m[5], powerMultiplier: +m[6],
    moves: (m[7].match(/'([^']*)'/g) || []).map((s) => s.slice(1, -1)) };
}

// ── 2. CHAR_META literal + _addChar metas ───────────────────────────────────────────────
const meta = {};
function parseMeta(key, objStr) {
  if (!key || meta[key]) return;
  meta[key] = {
    label: strField(objStr, 'label'),
    col: hexField(objStr, 'col'),
    accent: hexField(objStr, 'accent'),
    skin: hexField(objStr, 'skin'),
    faction: strField(objStr, 'faction'),
    canon: boolField(objStr, 'canon'),
    bio: strField(objStr, 'bio'),
    archetype: strField(objStr, 'archetype'),
  };
}
// CHAR_META literal: entries are one line each inside the const block.
const cmStart = html.indexOf('const CHAR_META = {');
const cmEnd = html.indexOf('};', cmStart);
if (cmStart >= 0 && cmEnd > cmStart) {
  const block = html.slice(cmStart, cmEnd);
  const entryRe = /^\s*([A-Z][A-Z0-9_]*):\s*\{([^}]*)\},?\s*$/gm;
  while ((m = entryRe.exec(block)) !== null) parseMeta(m[1], m[2]);
}
// _addChar('KEY', { meta... }, 'ATTIRE', 'HAIR', {...})
const addRe = /_addChar\('([A-Z0-9_]+)',\s*\{([^}]*)\}/g;
while ((m = addRe.exec(html)) !== null) parseMeta(m[1], m[2]);

// ── 3. _ARCH_STATS (the real table from the engine) for _addChar keys w/o a stat block ──
const ARCH_STATS = {
  powerhouse: { maxHp: 120, stamina: 170, chin: 112, speedMultiplier: 0.86, powerMultiplier: 1.26, moves: ['SCORPIO HOOK', 'RIGHT RIP', 'BODY KNEE', 'SUPLEX'] },
  brawler: { maxHp: 110, stamina: 190, chin: 104, speedMultiplier: 0.94, powerMultiplier: 1.14, moves: ['FIRE JAB', 'SCORPIO HOOK', 'BODY HOOK', 'STOMP'] },
  striker: { maxHp: 96, stamina: 210, chin: 94, speedMultiplier: 1.14, powerMultiplier: 1.0, moves: ['HEAD KICK', 'SPINNING ELBOW', 'LOW KICK', 'BODY KICK'] },
  technician: { maxHp: 104, stamina: 200, chin: 100, speedMultiplier: 1.02, powerMultiplier: 1.02, moves: ['NECKBREAKER', 'SUPLEX', 'FIRE JAB', 'BODY KNEE'] },
  highFlyer: { maxHp: 86, stamina: 236, chin: 86, speedMultiplier: 1.24, powerMultiplier: 0.86, moves: ['RAT SWEEP', 'SUPERMAN PUNCH', 'FLYING KNEE', 'HEAD KICK'] },
  freeAgent: { maxHp: 100, stamina: 200, chin: 100, speedMultiplier: 1.0, powerMultiplier: 1.05, moves: ['FIRE JAB', 'LEO CROSS', 'SCORPIO HOOK', 'SUPLEX'] },
};
for (const key of Object.keys(meta)) {
  if (!movesetDb[key]) {
    const a = ARCH_STATS[(meta[key].archetype) || 'freeAgent'] || ARCH_STATS.freeAgent;
    movesetDb[key] = { maxHp: a.maxHp, stamina: a.stamina, chin: a.chin,
      speedMultiplier: a.speedMultiplier, powerMultiplier: a.powerMultiplier, moves: a.moves.slice() };
  }
}

// ── 4. ROSTER_SPEC styles ───────────────────────────────────────────────────────────────
const spec = {};
const specStart = html.indexOf('const ROSTER_SPEC = {');
const specEnd = html.indexOf('};', specStart);
if (specStart >= 0 && specEnd > specStart) {
  const block = html.slice(specStart, specEnd);
  const specRe = /^\s*([A-Z][A-Z0-9_]*):\s*\{\s*style:'([A-Z_]+)'/gm;
  while ((m = specRe.exec(block)) !== null) spec[m[1]] = m[2];
}

// ── 5. Assemble ROSTER_ALL-equivalent entries (the real function's shape) ───────────────
const roster = Object.keys(movesetDb).map((name) => {
  const md = movesetDb[name];
  const mt = meta[name] || {};
  return {
    name,
    label: mt.label || name,
    col: mt.col != null ? mt.col : 0x888888,
    accent: mt.accent != null ? mt.accent : 0xffffff,
    skin: mt.skin != null ? mt.skin : 0xc8987a,
    faction: mt.faction || 'Unaligned',
    canon: !!mt.canon,
    bio: mt.bio || '',
    archetype: mt.archetype || 'freeAgent',
    forged: false,
    style: (spec[name]) || 'ORTHODOX',
    stats: { hp: md.maxHp, stamina: md.stamina, chin: md.chin,
      speed: Math.round((md.speedMultiplier || 1) * 100), power: Math.round((md.powerMultiplier || 1) * 100) },
    moves: md.moves || [],
  };
});

const out = { movesetDb, roster, count: roster.length, extractedFrom: 'BANNON_v150.src.html @ 2bf2c80e' };
fs.writeFileSync(path.join(__dirname, 'roster-extract.json'), JSON.stringify(out, null, 1));
console.log('roster entries: ' + roster.length);
console.log('movesetDb keys: ' + Object.keys(movesetDb).length);
console.log('meta keys: ' + Object.keys(meta).length);
console.log('first 10: ' + roster.slice(0, 10).map((r) => r.name).join(', '));
console.log('has VIPER: ' + !!movesetDb.VIPER + ' RONIN: ' + !!movesetDb.RONIN + ' BANNON: ' + !!movesetDb.BANNON);
