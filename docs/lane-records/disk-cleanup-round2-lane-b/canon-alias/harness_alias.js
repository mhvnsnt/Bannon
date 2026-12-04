#!/usr/bin/env node
/* Harness for BANNON_CANON_MODEL_ALIAS (PR #232 fix).
 *
 * Extracts the REAL engine functions + the hand-spliced module from the dist
 * (BANNON_v150.html on branch muse/canon-model-alias), injects the wave rows
 * (defaults / alts / heights) from the audit lane's branch snapshots, and
 * checks:
 *   1. Pre-fix baseline: charModelFor('VATO') is null and ROSTER_ALL lists
 *      both VATO and SCOTT_HALL (the bug, reproduced).
 *   2. All 23 aliases resolve: charModelFor(canon) === charModelFor(model)
 *      (same URL), altsFor(canon) carries the model's GLB attires with
 *      Retro-procedural LAST, altModelUrl falls back to the model key.
 *   3. Dedup: ROSTER_ALL hides exactly the 10 live model-key duplicates;
 *      the 13 forward model keys + THE_MIZ + the 9 proposals + AUSTIN_THEORY
 *      stay visible.
 *   4. Heights: after the deferred pass, CHAR_TARGET_HEIGHT[canon] ===
 *      CHAR_TARGET_HEIGHT[model] and __targetHeightFor resolves for a canon
 *      fighter.
 *   5. Controls: GRAVE + BANNON + un-aliased keys unaffected; double-eval
 *      of the module is a no-op (guard works).
 *
 * Exit 0 only if every check passes.
 */
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const HOME = process.env.HOME;
const CLONE = path.join(HOME, 'workspace/bannon-canon-alias/bannon');
const RC = path.join(HOME, 'workspace/bannon-roster-completeness');
const DIST = path.join(CLONE, 'BANNON_v150.html');
const MODULE_SRC = path.join(CLONE, 'src/modules/canon_model_alias.js');

let failures = 0;
function check(name, ok, detail) {
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}${detail ? ' — ' + detail : ''}`);
  if (!ok) failures++;
}

/* ---------- brace-aware extraction (string + comment aware) ---------- */
function extractBlock(src, startIdx) {
  // src[startIdx] must be '{'. Returns the balanced {...} text.
  let depth = 0, i = startIdx, str = null, esc = false, lineC = false, blockC = false;
  for (; i < src.length; i++) {
    const ch = src[i], nx = src[i + 1];
    if (lineC) { if (ch === '\n') lineC = false; continue; }
    if (blockC) { if (ch === '*' && nx === '/') { blockC = false; i++; } continue; }
    if (str) {
      if (esc) esc = false;
      else if (ch === '\\') esc = true;
      else if (ch === str) str = null;
      continue;
    }
    if (ch === '/' && nx === '/') { lineC = true; i++; continue; }
    if (ch === '/' && nx === '*') { blockC = true; i++; continue; }
    if (ch === '"' || ch === "'" || ch === '`') { str = ch; continue; }
    if (ch === '{') depth++;
    else if (ch === '}') { depth--; if (depth === 0) return src.slice(startIdx, i + 1); }
  }
  throw new Error('unbalanced block at ' + startIdx);
}

function extractFunction(src, startPat) {
  // Returns the full `... = function(...) {...};` or `function name(...) {...}`
  // statement starting at the first match of startPat.
  const m = src.match(startPat);
  if (!m) throw new Error('pattern not found: ' + startPat);
  const start = m.index;
  const brace = src.indexOf('{', start);
  const block = extractBlock(src, brace);
  let end = start + (brace - start) + block.length;
  if (src[end] === ';') end++;
  return src.slice(start, end);
}

function depth1Keys(block) {
  // Top-level `KEY:` identifiers of an object-literal block.
  const keys = new Set();
  let depth = 0, str = null, esc = false, lineC = false, blockC = false;
  for (let i = 0; i < block.length; i++) {
    const ch = block[i], nx = block[i + 1];
    if (lineC) { if (ch === '\n') lineC = false; continue; }
    if (blockC) { if (ch === '*' && nx === '/') { blockC = false; i++; } continue; }
    if (str) {
      if (esc) esc = false;
      else if (ch === '\\') esc = true;
      else if (ch === str) str = null;
      continue;
    }
    if (ch === '/' && nx === '/') { lineC = true; i++; continue; }
    if (ch === '/' && nx === '*') { blockC = true; i++; continue; }
    if (ch === '"' || ch === "'" || ch === '`') { str = ch; continue; }
    if (ch === '{' || ch === '[') depth++;
    else if (ch === '}' || ch === ']') depth--;
    else if (depth === 1 && /[A-Z_]/.test(ch)) {
      const mm = block.slice(i).match(/^([A-Z][A-Z0-9_]*)\s*:/);
      if (mm) { keys.add(mm[1]); i += mm[1].length; }
    }
  }
  return keys;
}

/* ---------- load the dist + the module ---------- */
const dist = fs.readFileSync(DIST, 'utf8');
const moduleSrc = fs.readFileSync(MODULE_SRC, 'utf8');
check('module bytes in dist are identical to src/modules/canon_model_alias.js',
  dist.includes(moduleSrc) && dist.split(moduleSrc).length === 2);

/* ---------- extract the real engine pieces from the dist ---------- */
function extractLiteral(assignPat) {
  const m = dist.match(assignPat);
  if (!m) throw new Error('literal not found: ' + assignPat);
  return extractBlock(dist, dist.indexOf('{', m.index));
}
const defaultsLit = extractLiteral(/const CHAR_MODEL_DEFAULTS\s*=/);
const altsLit = extractLiteral(/window\.CHAR_ALT_MODELS\s*=/);
const heightsLit = extractLiteral(/window\.CHAR_TARGET_HEIGHT\s*=/);
const charModelKeyFn = extractFunction(dist, /function charModelKey\(f\)/);
const charModelForFn = extractFunction(dist, /function charModelFor\(ck\)/);
const altModelUrlFn = extractFunction(dist, /window\.altModelUrl\s*=\s*function/);
const altsForFn = extractFunction(dist, /window\.altsFor\s*=\s*function/);
const rosterAllFn = extractFunction(dist, /window\.ROSTER_ALL\s*=\s*function/);
const targetHeightFn = extractFunction(dist, /window\.__targetHeightFor\s*=\s*function/);
console.log(`extracted: defaults ${defaultsLit.length}B, alts ${altsLit.length}B, ` +
  `heights ${heightsLit.length}B, 6 functions`);

/* ---------- wave rows from the audit snapshots ---------- */
const SNAPSHOTS = ['integration.src.html', 'pr221.src.html', 'pr222_rigged.html']
  .map((f) => fs.readFileSync(path.join(RC, 'htmls', f), 'utf8'));

function rowValue(lines, key, open, close) {
  // Full `KEY: <value>` row text for one key, line-based (rows are 1/line).
  const re = new RegExp('^\\s*' + key + '\\s*:\\s*(\\' + open + '.*\\' + close + '),?\\s*$');
  for (const ln of lines) {
    const m = ln.match(re);
    if (m) return m[1];
  }
  return null;
}
const WAVE_KEYS = ['SCOTT_HALL', 'RANDY_ORTON', 'CM_PUNK', 'FINN_BALOR',
  'CHRIS_JERICHO', 'KEVIN_NASH', 'SCOTT_STEINER', 'STING', 'THE_ROCK',
  'BIG_E', 'EDGE', 'JOHN_CENA', 'PAC', 'TEST', 'BOOGEYMAN', 'RICOCHET',
  'AJ_STYLES', 'KARL_ANDERSON', 'RIC_FLAIR', 'CACTUS_JACK', 'TITUS_ONEIL',
  'LOGAN_PAUL', 'AUSTIN_THEORY', 'THE_MIZ', 'BRON_BREAKKER',
  'EL_GRANDE_AMERICANO', 'ISHOWSPEED', 'KELLY_KELLY', 'KENDAL_GREY',
  'NIC_NEMETH', 'ROMAN_REIGNS', 'RUSEV', 'TORRIE_WILSON', 'GRAVE'];
const snapLines = SNAPSHOTS.map((s) => s.split('\n'));
const waveDefaults = {}, waveAlts = {}, waveHeights = {};
for (const k of WAVE_KEYS) {
  for (const lines of snapLines) {
    if (!waveDefaults[k]) waveDefaults[k] = rowValue(lines, k, '{', '}');
    if (!waveAlts[k]) waveAlts[k] = rowValue(lines, k, '[', ']');
  }
  for (const s of SNAPSHOTS) {
    const hm = s.match(/window\.CHAR_TARGET_HEIGHT\s*=\s*(\{[^}]*\})/);
    if (hm) {
      const h = JSON.parse(hm[1]);
      if (h[k] != null && waveHeights[k] == null) waveHeights[k] = h[k];
    }
  }
}
const missingDefaults = WAVE_KEYS.filter((k) => !waveDefaults[k]);
check('wave defaults rows found for all 34 model keys', missingDefaults.length === 0,
  missingDefaults.length ? 'missing: ' + missingDefaults.join(',') : `${WAVE_KEYS.length}/34`);
const missingHeights = WAVE_KEYS.filter((k) => waveHeights[k] == null);
check('wave height rows found for all 34 model keys', missingHeights.length === 0,
  missingHeights.length ? 'missing: ' + missingHeights.join(',') : `${WAVE_KEYS.length}/34`);

/* ---------- the alias table under test (must match the module) ---------- */
const ALIAS = {
  VATO: 'SCOTT_HALL', DRAKE_VANE: 'RANDY_ORTON', THE_SAINT: 'CM_PUNK',
  FINN_MAC: 'FINN_BALOR', JUDAS_MESSIAH: 'CHRIS_JERICHO',
  BIG_CASH: 'KEVIN_NASH', AARON_REINER: 'SCOTT_STEINER', TOXIN: 'STING',
  THE_BOULDER: 'THE_ROCK', GOLIATH: 'BIG_E', RAZOR: 'EDGE',
  THE_MARINE: 'JOHN_CENA', THE_BASTARD: 'PAC', THE_EXAM: 'TEST',
  PAPA_BONES: 'BOOGEYMAN', THE_AERIALIST: 'RICOCHET', THE_PHENOM: 'AJ_STYLES',
  GUNNER: 'KARL_ANDERSON', RONALD_SLUMP_JR: 'RIC_FLAIR',
  DONNY_JR: 'RIC_FLAIR', JACK_SLADE: 'CACTUS_JACK',
  BIG_DAWG_TITUS: 'TITUS_ONEIL', THE_ALGORITHM: 'LOGAN_PAUL',
};
const LIVE = ['VATO', 'DRAKE_VANE', 'THE_SAINT', 'FINN_MAC', 'JUDAS_MESSIAH',
  'BIG_CASH', 'AARON_REINER', 'TOXIN', 'THE_BOULDER', 'RONALD_SLUMP_JR'];
const FORWARD = Object.keys(ALIAS).filter((k) => !LIVE.includes(k));

/* ---------- roster keys: the real static roster from the dist ---------- */
const staticKeys = new Set();
for (const m of dist.matchAll(/_addChar\('([A-Z0-9_]+)'/g)) staticKeys.add(m[1]);
for (const pat of [/const MOVESET_DB\s*=/g, /Object\.assign\(MOVESET_DB,/g]) {
  for (const m of dist.matchAll(pat)) {
    const blk = extractBlock(dist, dist.indexOf('{', m.index));
    for (const k of depth1Keys(blk)) staticKeys.add(k);
  }
}
console.log(`static roster keys in dist: ${staticKeys.size}`);
check('all 10 LIVE canon keys are in the static roster',
  LIVE.every((k) => staticKeys.has(k)));
check('all 13 FORWARD canon keys are absent from the static roster',
  FORWARD.every((k) => !staticKeys.has(k)),
  'forward keys must not exist yet: ' + FORWARD.filter((k) => staticKeys.has(k)).join(','));

/* ---------- build the sandbox ---------- */
const listeners = {};
const sandbox = {
  console,
  document: {
    readyState: 'loading',
    addEventListener: (ev, fn) => { (listeners[ev] = listeners[ev] || []).push(fn); },
  },
  __currentFighter: null,
};
sandbox.window = sandbox;
sandbox.globalThis = sandbox;
vm.createContext(sandbox);
const run = (code, label) => vm.runInContext(code, sandbox, { filename: label });

// Tables (real literals from the dist) + stubs.
run(`const CHAR_MODEL_DEFAULTS = ${defaultsLit};`, 'defaults');
run(`window.CHAR_ALT_MODELS = ${altsLit};`, 'alts');
run(`window.CHAR_TARGET_HEIGHT = ${heightsLit};`, 'heights');
run(`let CHAR_MODEL = {};`, 'charmodel');
run(`window.AUTO_CHAR_MODELS = true;`, 'auto');
run(`window.CHAR_ALTS = {};`, 'charalts');
// Wave-row injection (what the merged state carries).
for (const k of WAVE_KEYS) {
  if (waveDefaults[k]) run(`CHAR_MODEL_DEFAULTS['${k}'] = ${waveDefaults[k]};`, 'wave-def-' + k);
  if (waveAlts[k]) run(`window.CHAR_ALT_MODELS['${k}'] = ${waveAlts[k]};`, 'wave-alt-' + k);
  if (waveHeights[k] != null) run(`window.CHAR_TARGET_HEIGHT['${k}'] = ${waveHeights[k]};`, 'wave-h-' + k);
}
// Real engine functions.
run(charModelKeyFn, 'charModelKey');
run(charModelForFn, 'charModelFor');
run(altModelUrlFn, 'altModelUrl');
run(altsForFn, 'altsFor');
run(rosterAllFn, 'ROSTER_ALL');
run(targetHeightFn, 'targetHeightFor');
run(`function fighterFor(side){ return __currentFighter; }`, 'fighterFor');
// Roster: static keys + the model_sources backfill (model keys not already present).
const movesetEntries = [];
for (const k of staticKeys) {
  movesetEntries.push(`${k}:{maxHp:100,stamina:100,chin:100,speedMultiplier:1,powerMultiplier:1,moves:[]}`);
}
let backfilled = 0;
for (const k of WAVE_KEYS) {
  if (!staticKeys.has(k)) {
    movesetEntries.push(`${k}:{maxHp:100,stamina:100,chin:100,speedMultiplier:1,powerMultiplier:1,moves:[]}`);
    backfilled++;
  }
}
run(`const MOVESET_DB = {${movesetEntries.join(',')}};`, 'movesetdb');
run(`const CHAR_META = {}; const ROSTER_SPEC = {};`, 'meta');
run(`window.__FORGED_CACHE = [];`, 'forged');
console.log(`sandbox roster: ${staticKeys.size} static + ${backfilled} backfilled model keys`);

/* ---------- 1. pre-fix baseline (the bug, reproduced) ---------- */
check('BASELINE charModelFor(VATO) is null (canon shows procedural)',
  run(`charModelFor('VATO')`, 'baseline1') === null);
const baseList = run(`ROSTER_ALL().map(c=>c.name)`, 'baseline2');
check('BASELINE select lists BOTH VATO and SCOTT_HALL',
  baseList.includes('VATO') && baseList.includes('SCOTT_HALL'),
  `roster size ${baseList.length}`);

/* ---------- 2. install the module ---------- */
run(moduleSrc, 'canon_model_alias');
check('module installed (guard flag set)', run(`!!window.__canonAliasInstalled`, 'guard') === true);
check('deferred height pass has NOT run yet (DOMContentLoaded pending)',
  run(`window.CHAR_TARGET_HEIGHT['VATO']`, 'defer') == null);

/* ---------- 3. resolution through the alias ---------- */
let aliasFails = [];
for (const [canon, model] of Object.entries(ALIAS)) {
  const got = run(`charModelFor('${canon}')`, 'alias-' + canon);
  const want = run(`charModelFor('${model}')`, 'aliasw-' + canon);
  if (!got || !want || got.url !== want.url) aliasFails.push(`${canon}->${model}`);
}
check(`all 23 aliases resolve charModelFor to the model row (${23 - aliasFails.length}/23)`,
  aliasFails.length === 0, aliasFails.join(', '));
check('direct model-key lookup unchanged (SCOTT_HALL still resolves)',
  !!run(`charModelFor('SCOTT_HALL')`, 'direct1'));
check('un-aliased character unaffected (BANNON resolves to its own row)',
  (run(`charModelFor('BANNON')`, 'direct2') || {}).url === (run(`CHAR_MODEL_DEFAULTS['BANNON']`, 'direct3') || {}).url);
check('Grave unaffected (canon==model key, own row)',
  (run(`charModelFor('GRAVE')`, 'grave') || {}).url === (run(`CHAR_MODEL_DEFAULTS['GRAVE']`, 'grave2') || {}).url);

// altsFor: canon key gets the model's GLB attires, procedural LAST.
let altFails = [];
for (const [canon, model] of Object.entries(ALIAS)) {
  const cl = run(`altsFor('${canon}')`, 'alts-' + canon);
  const ml = run(`altsFor('${model}')`, 'altsm-' + canon);
  const cGlb = cl.filter((a) => a.glb).map((a) => a.id).join(',');
  const mGlb = ml.filter((a) => a.glb).map((a) => a.id).join(',');
  const last = cl[cl.length - 1];
  if (cGlb !== mGlb || !last || last.id !== 'PROCEDURAL') altFails.push(canon);
}
check(`all 23 aliases carry the model attire list, procedural last (${23 - altFails.length}/23)`,
  altFails.length === 0, altFails.join(', '));
// altModelUrl fallback.
const hallAlts = run(`altsFor('SCOTT_HALL')`, 'hallalts').filter((a) => a.glb);
if (hallAlts.length) {
  const id = hallAlts[0].id;
  const u1 = run(`altModelUrl('VATO','${id}')`, 'amu1');
  const u2 = run(`altModelUrl('SCOTT_HALL','${id}')`, 'amu2');
  check('altModelUrl falls back to the model key', u1 !== null && u1 === u2, id);
} else {
  check('altModelUrl falls back to the model key', false, 'SCOTT_HALL has no GLB alts in the fixtures');
}

/* ---------- 4. select dedup ---------- */
const list = run(`ROSTER_ALL().map(c=>c.name)`, 'roster');
const hidden = LIVE.map((c) => ALIAS[c]);
const hiddenGone = hidden.filter((m) => !list.includes(m));
check(`dedup hides exactly the 10 live model-key duplicates (${hiddenGone.length}/10)`,
  hiddenGone.length === 10 && list.length === baseList.length - 10,
  `roster ${baseList.length} -> ${list.length}`);
check('all 10 LIVE canon keys still listed',
  LIVE.every((k) => list.includes(k)));
const forwardModels = [...new Set(FORWARD.map((c) => ALIAS[c]))];
// RIC_FLAIR is claimed by DONNY_JR (forward) AND RONALD_SLUMP_JR (live) —
// the live canon key is present, so RIC_FLAIR is correctly hidden. Every
// other forward model key must stay visible.
const forwardAlsoLive = forwardModels.filter((m) =>
  LIVE.some((c) => ALIAS[c] === m));
const forwardMustStay = forwardModels.filter((m) => !forwardAlsoLive.includes(m));
const forwardVisible = forwardMustStay.filter((m) => list.includes(m));
check('forward model keys stay visible (canon entry absent)',
  forwardVisible.length === forwardMustStay.length,
  `${forwardVisible.length}/${forwardMustStay.length} visible; ` +
  `also-live (correctly hidden): ${forwardAlsoLive.join(',') || 'none'}`);
for (const k of ['THE_MIZ', 'AUSTIN_THEORY', 'BRON_BREAKKER', 'EL_GRANDE_AMERICANO',
  'ISHOWSPEED', 'KELLY_KELLY', 'KENDAL_GREY', 'NIC_NEMETH', 'ROMAN_REIGNS',
  'RUSEV', 'TORRIE_WILSON']) {
  check(`un-aliased model key stays visible: ${k}`, list.includes(k));
}
// No other row hidden: the hidden set is exactly the 10 live model keys.
const disappeared = baseList.filter((k) => !list.includes(k));
check('nothing else disappeared from the roster',
  disappeared.length === 10 && disappeared.every((k) => hidden.includes(k)),
  disappeared.join(','));

/* ---------- 5. heights (dispatch the deferred pass) ---------- */
(listeners.DOMContentLoaded || []).forEach((fn) => fn());
let heightFails = [];
for (const [canon, model] of Object.entries(ALIAS)) {
  const hc = run(`window.CHAR_TARGET_HEIGHT['${canon}']`, 'h-' + canon);
  const hm = run(`window.CHAR_TARGET_HEIGHT['${model}']`, 'hm-' + canon);
  if (hc == null || hc !== hm) heightFails.push(canon);
}
check(`height rows copied model->canon for all 23 aliases (${23 - heightFails.length}/23)`,
  heightFails.length === 0, heightFails.join(', '));
// __targetHeightFor through the alias (fighter named like the canon character).
run(`__currentFighter = {opts:{name:'Vato'}};`, 'setfighter');
const th = run(`window.__targetHeightFor('p1')`, 'thf');
const thModel = waveHeights.SCOTT_HALL;
check('__targetHeightFor(Vato) returns the Scott Hall target height',
  th === thModel, `got ${th}, want ${thModel}`);
run(`__currentFighter = {opts:{name:'Ronald Slump Jr'}};`, 'setfighter2');
const th2 = run(`window.__targetHeightFor('p1')`, 'thf2');
check('__targetHeightFor(Ronald Slump Jr) returns the Ric Flair target height',
  th2 === waveHeights.RIC_FLAIR, `got ${th2}, want ${waveHeights.RIC_FLAIR}`);

/* ---------- 6. double-eval guard ---------- */
run(moduleSrc, 'canon_model_alias-again');
const list2 = run(`ROSTER_ALL().map(c=>c.name)`, 'roster2');
check('double-eval is a no-op (roster unchanged)',
  list2.length === list.length && list2.every((k, i) => k === list[i]));
check('double-eval is a no-op (resolution unchanged)',
  (run(`charModelFor('VATO')`, 'dbl') || {}).url ===
  (run(`charModelFor('SCOTT_HALL')`, 'dbl2') || {}).url);

console.log(failures === 0 ? '\nALL CHECKS PASSED' : `\n${failures} CHECK(S) FAILED`);
process.exit(failures === 0 ? 0 : 1);
