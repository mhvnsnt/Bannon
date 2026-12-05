// Registration test: execute the NEW brick's registration IIFE against
// minimal engine stubs and assert every audit fighter registers.
//
// Stubs mirror the engine globals the brick touches: window.CHAR_META,
// CHAR_ATTIRE, CHAR_HAIR, CHAR_BODY, MOVESET_DB, ROSTER_SPEC, ARCH.
// The brick's data literal (window.BANNON_MODEL_SOURCES) is evaluated from
// the spliced new_BANNON_v150.html itself, so this tests the real artifact.
'use strict';
const fs = require('fs');
const WD = '/home/hatch/workspace/bannon-working-game/audit-roster/';

const html = fs.readFileSync(WD + 'new_BANNON_v150.html', 'utf8');
const BRICK_START = '<script>\n// BANNON_MODEL_SOURCES \u2014 multi-source roster data';
const s = html.indexOf(BRICK_START);
if (s < 0) { console.error('brick not found'); process.exit(1); }
const e = html.indexOf('</script>', s);
const brickJs = html.slice(s + '<script>\n'.length, e);

// --- engine stubs ---
global.window = {};
const CHAR_META = {}; const CHAR_ATTIRE = {}; const CHAR_HAIR = {}; const CHAR_BODY = {};
const MOVESET_DB = {}; const ROSTER_SPEC = {};
const ARCH = { freeAgent: { maxHp: 100, stamina: 100, chin: 100, speedMultiplier: 1.0,
  powerMultiplier: 1.0, style: 'ATHLETE', moves: ['PUNCH', 'KICK'] } };
// ARCH is referenced as a bare global by the brick; expose it
global.ARCH = ARCH;
global.MOVESET_DB = MOVESET_DB; global.ROSTER_SPEC = ROSTER_SPEC;
// the brick also reads window.CHAR_META etc. — point window at the stubs
window.CHAR_META = CHAR_META; window.CHAR_ATTIRE = CHAR_ATTIRE;
window.CHAR_HAIR = CHAR_HAIR; window.CHAR_BODY = CHAR_BODY;
// fighterFor/charModelKey are only used by __targetHeightFor (not called here)
global.fighterFor = () => null; global.charModelKey = () => null;

// The brick assigns window.BANNON_MODEL_SOURCES / CHAR_TARGET_HEIGHT and runs
// its registration IIFE. eval in this scope so bare MOVESET_DB/ROSTER_SPEC/ARCH
// resolve to the stubs above (they are globals via `global.`).
eval(brickJs);

const data = window.BANNON_MODEL_SOURCES;
console.log('brick characters:', data.characters.length);
console.log('CHAR_TARGET_HEIGHT keys:', Object.keys(window.CHAR_TARGET_HEIGHT).length);

// every brick character must be in CHAR_META + MOVESET_DB after registration
// (originals are skipped by the brick — they already exist in the real engine;
// here the stubs start empty, so originals legitimately stay unregistered).
const originals = new Set(data.characters.filter(c => c.status === 'original').map(c => c.key));
let missingMeta = [], missingDb = [], missingAttire = [];
for (const c of data.characters) {
  if (originals.has(c.key)) continue;
  if (!CHAR_META[c.key]) missingMeta.push(c.key);
  if (!MOVESET_DB[c.key]) missingDb.push(c.key);
  if ((c.status === 'candidate' || c.status === 'numbered') && c.proc && !CHAR_ATTIRE[c.key]) missingAttire.push(c.key);
}
console.log('missing CHAR_META (non-original):', missingMeta.length, missingMeta.slice(0, 5));
console.log('missing MOVESET_DB (non-original):', missingDb.length, missingDb.slice(0, 5));
console.log('missing CHAR_ATTIRE (proc candidates):', missingAttire.length, missingAttire.slice(0, 5));

// the audit batch specifically
const res = JSON.parse(fs.readFileSync(WD + 'resolution2.json', 'utf8'));
const auditKeys = new Set(Object.values(res).map(v => v.ms_key).filter(Boolean));
let auditMissing = [...auditKeys].filter(k => !MOVESET_DB[k]);
console.log('audit ms keys:', auditKeys.size, '| missing from MOVESET_DB:', auditMissing.length, auditMissing.slice(0, 10));

// spot checks: announcer, ref, GM, Anonymous GM, wrestler, unnamed, canon
for (const k of ['MICHAEL_COLE', 'REFEREE_00_2019', 'ANONYMOUS_GM', 'ROMAN_REIGNS', '2K26_106', 'ANDRE_THE_GIANT', 'SHINSUKE_NAKAMURA', 'KEVIN_335', 'BRUTUS_1028', 'CODY_RHODES']) {
  console.log(`  ${k}: META=${!!CHAR_META[k]} DB=${!!MOVESET_DB[k]} SPEC=${!!ROSTER_SPEC[k]} ATTIRE=${CHAR_ATTIRE[k] || '(canon/none)'}`);
}
// canon entries must NOT get CHAR_ATTIRE from the brick (canon branch skips proc)
console.log('canon ANDRE_THE_GIANT attire (expect undefined):', CHAR_ATTIRE['ANDRE_THE_GIANT']);
console.log('candidate ANONYMOUS_GM attire (expect TRUNKS):', CHAR_ATTIRE['ANONYMOUS_GM']);

// ROSTER_ALL-equivalent: every MOVESET_DB key is listable
console.log('MOVESET_DB keys total:', Object.keys(MOVESET_DB).length);

if (missingMeta.length || missingDb.length || missingAttire.length || auditMissing.length) {
  console.error('REGISTRATION TEST FAILED'); process.exit(1);
}
console.log('REGISTRATION TEST PASSED');
