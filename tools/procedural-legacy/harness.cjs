#!/usr/bin/env node
/* Harness: Procedural Bannon #2 legacy attire (owner 2026-11-21).
 *
 * Extracts CHAR_ALTS / CHAR_ALT_MODELS / altModelUrl / altsFor from an
 * edited BANNON_v150.html (or .src.html) and verifies, without a browser:
 *  - BANNON's attire list order, with Procedural Bannon #2 LAST (slot 9/9)
 *  - altModelUrl resolves it to assets/models/BANNON_repaired.glb
 *  - the default is untouched (BANNON_rigged.glb)
 *  - no other character gains the entry
 *  - fight-setup resolution (mirror of startFight): the pick loads the GLB
 *    as an attire, keeps BANNON's name/moves, never forces the proc body
 *  - attire-cycler simulation (mirror of the csAttire click): reachable
 *    ONLY by cycling to the last slot; wraps back to Default after it
 *  - occurrence count: the id appears exactly 3x per file (entry, filter,
 *    tail push) — nowhere else, no default-path wiring
 *
 * Usage: node harness.cjs [path-to-html ...]   (default: both v150 files
 * in the repo root, resolved relative to this script's ../../..)
 * Exit 0 = all checks PASS.
 */
const fs = require('fs');
const path = require('path');
const vm = require('vm');

let PASS = 0, FAIL = 0;
const results = [];
function check(name, ok, detail) {
  if (ok) PASS++; else FAIL++;
  results.push(`${ok ? 'PASS' : 'FAIL'}  ${name}${detail ? ' — ' + detail : ''}`);
  if (!ok) console.error(`FAIL  ${name}${detail ? ' — ' + detail : ''}`);
}

/* Brace-matched extraction: returns the statement starting at `startIdx`
 * (which points at the opening '{' of an object or function body) through
 * its matching close, honouring // and block comments and '...' strings. */
function extractBalanced(src, startIdx) {
  let i = startIdx, depth = 0, out = '';
  let inStr = null, inLineComment = false, inBlockComment = false;
  while (i < src.length) {
    const c = src[i], n = src[i + 1];
    if (inLineComment) { out += c; if (c === '\n') inLineComment = false; i++; continue; }
    if (inBlockComment) { out += c; if (c === '*' && n === '/') { out += n; i += 2; inBlockComment = false; } else i++; continue; }
    if (inStr) {
      out += c;
      if (c === '\\') { out += n || ''; i += 2; continue; }
      if (c === inStr) inStr = null;
      i++; continue;
    }
    if (c === '/' && n === '/') { inLineComment = true; out += c + n; i += 2; continue; }
    if (c === '/' && n === '*') { inBlockComment = true; out += c + n; i += 2; continue; }
    if (c === "'" || c === '"' || c === '`') { inStr = c; out += c; i++; continue; }
    if (c === '{') depth++;
    if (c === '}') { depth--; out += c; i++; if (depth === 0) break; continue; }
    out += c; i++;
  }
  return out;
}

function extractStatement(src, anchor) {
  const idx = src.indexOf(anchor);
  if (idx < 0) throw new Error('anchor not found: ' + anchor);
  const brace = src.indexOf('{', idx);
  const body = extractBalanced(src, brace);
  // include any trailing ';' after the closing brace
  let end = idx + (brace - idx) + body.length;
  if (src[end] === ';') end++;
  return src.slice(idx, end);
}

function loadEngine(htmlPath) {
  const src = fs.readFileSync(htmlPath, 'utf8');
  const stmts = [
    extractStatement(src, 'window.CHAR_ALTS = '),
    extractStatement(src, 'window.CHAR_ALT_MODELS = '),
    extractStatement(src, 'window.altModelUrl = '),
    extractStatement(src, 'window.altsFor = '),
  ];
  const sandbox = { window: {}, console };
  sandbox.window = sandbox; // window.* assignments land on the sandbox itself
  vm.createContext(sandbox);
  for (const s of stmts) vm.runInContext(s, sandbox, { filename: path.basename(htmlPath) });
  // CHAR_MODEL_DEFAULTS.BANNON url by regex (the full table is large; we need one row)
  const m = src.match(/BANNON:\{url:'([^']+)',name:'([^']+)'\}/);
  return { src, win: sandbox, defaultBannonUrl: m ? m[1] : null };
}

/* Mirror of the startFight attire resolution (BANNON_v150.html, setup block):
 * p1Proc / p1Mdk / p1AltUrl / p1Look, then _forceProc / _altModelUrl. */
function resolveSetup(win, p1Name, p1Alt) {
  const setup = { p1Alt };
  const p1Proc = (setup && setup.p1Alt === 'PROCEDURAL');
  const p1Mdk = (setup && setup.p1Alt === 'MDICKIE');
  const p1AltUrl = (setup && win.altModelUrl) ? win.altModelUrl(p1Name, setup.p1Alt) : null;
  const p1Look = (setup && setup.p1Alt && !p1Proc && !p1Mdk && !p1AltUrl) ? setup.p1Alt : p1Name;
  return { forceProc: !!p1Proc, mdickie: !!p1Mdk, altUrl: p1AltUrl || null, look: p1Look };
}

/* Mirror of the csAttire click handler: idx=(idx+1)%alts.length. */
function cycleTo(win, charName, targetId) {
  const alts = win.altsFor(charName);
  let cur = null, clicks = 0;
  for (let guard = 0; guard < alts.length + 2; guard++) {
    const idx = alts.findIndex(a => a.id === cur);
    const next = (idx + 1) % alts.length;
    cur = alts[next].id; clicks++;
    if (cur === targetId) return { clicks, index: next, total: alts.length };
  }
  return { clicks: -1, index: -1, total: alts.length };
}

function runFile(htmlPath) {
  const tag = path.basename(htmlPath);
  const { src, win, defaultBannonUrl } = loadEngine(htmlPath);

  const bannon = win.altsFor('BANNON');
  const ids = bannon.map(a => a.id);
  const expectIds = [null, 'BANNON_HEAVYWEIGHT', 'BANNON_entrance1', 'BANNON_ring2',
    'BANNON_entrance2', 'MAIME', 'MDICKIE', 'PROCEDURAL', 'BANNON_PROCEDURAL_2'];
  check(`[${tag}] BANNON has 9 attires`, bannon.length === 9, `got ${bannon.length}`);
  check(`[${tag}] BANNON order exact`, JSON.stringify(ids) === JSON.stringify(expectIds),
    `got ${JSON.stringify(ids)}`);
  const last = bannon[bannon.length - 1];
  check(`[${tag}] last slot is Procedural Bannon #2`, last.id === 'BANNON_PROCEDURAL_2'
    && last.label === 'Procedural Bannon #2', `got ${last.id} / ${last.label}`);
  check(`[${tag}] last slot loads the proof-video GLB`, last.glb === true
    && last.url === 'assets/models/BANNON_repaired.glb', `got glb=${last.glb} url=${last.url}`);
  check(`[${tag}] PROCEDURAL sits directly before it (slot 8/9)`,
    bannon[7].id === 'PROCEDURAL', `got ${bannon[7].id}`);
  check(`[${tag}] Repaired (mid-list) untouched`, bannon[3].id === 'BANNON_ring2'
    && bannon[3].url === 'assets/models/BANNON_repaired.glb', `got ${bannon[3].id}`);

  check(`[${tag}] altModelUrl resolves the new id`,
    win.altModelUrl('BANNON', 'BANNON_PROCEDURAL_2') === 'assets/models/BANNON_repaired.glb');
  check(`[${tag}] altModelUrl still resolves Heavyweight`,
    win.altModelUrl('BANNON', 'BANNON_HEAVYWEIGHT') === 'assets/models/BANNON_muscular_skinned.glb');
  check(`[${tag}] default model untouched (BANNON_rigged.glb)`,
    defaultBannonUrl === 'assets/models/BANNON_rigged.glb', `got ${defaultBannonUrl}`);

  const viper = win.altsFor('VIPER');
  check(`[${tag}] VIPER unchanged (3 entries, no PROCEDURAL_2)`,
    viper.length === 3 && !viper.some(a => a.id === 'BANNON_PROCEDURAL_2'),
    `got ${JSON.stringify(viper.map(a => a.id))}`);
  const jager = win.altsFor('JAGER');
  check(`[${tag}] JAGER has no PROCEDURAL_2 entry`,
    !jager.some(a => a.id === 'BANNON_PROCEDURAL_2') && jager.length === 8,
    `got ${jager.length} entries`);
  const nobody = win.altsFor('ZEPHYR');
  check(`[${tag}] character with no alts unchanged`,
    nobody.length === 3 && nobody[2].id === 'PROCEDURAL',
    `got ${JSON.stringify(nobody.map(a => a.id))}`);

  // fight-setup resolution
  let r = resolveSetup(win, 'BANNON', 'BANNON_PROCEDURAL_2');
  check(`[${tag}] setup: PROCEDURAL_2 loads the GLB as attire`,
    r.altUrl === 'assets/models/BANNON_repaired.glb', `got ${r.altUrl}`);
  check(`[${tag}] setup: PROCEDURAL_2 keeps BANNON name/moves`,
    r.look === 'BANNON', `got ${r.look}`);
  check(`[${tag}] setup: PROCEDURAL_2 does NOT force the proc body`,
    r.forceProc === false && r.mdickie === false);
  r = resolveSetup(win, 'BANNON', null);
  check(`[${tag}] setup: Default pick loads no alt URL (default path)`,
    r.altUrl === null && r.forceProc === false);
  r = resolveSetup(win, 'BANNON', 'PROCEDURAL');
  check(`[${tag}] setup: PROCEDURAL still forces the proc body`,
    r.forceProc === true && r.altUrl === null);
  r = resolveSetup(win, 'BANNON', 'BANNON_HEAVYWEIGHT');
  check(`[${tag}] setup: Heavyweight still resolves`,
    r.altUrl === 'assets/models/BANNON_muscular_skinned.glb' && r.look === 'BANNON');

  // attire cycler
  const c = cycleTo(win, 'BANNON', 'BANNON_PROCEDURAL_2');
  check(`[${tag}] cycler: PROCEDURAL_2 reached only at click 8 (last slot)`,
    c.clicks === 8 && c.index === 8 && c.total === 9,
    `got clicks=${c.clicks} index=${c.index} total=${c.total}`);
  const alts = win.altsFor('BANNON');
  const afterLast = alts[(alts.findIndex(a => a.id === 'BANNON_PROCEDURAL_2') + 1) % alts.length];
  check(`[${tag}] cycler: one more click wraps to Default`,
    afterLast.id === null, `got ${afterLast.id}`);

  // occurrence discipline
  const occ = (src.match(/BANNON_PROCEDURAL_2/g) || []).length;
  check(`[${tag}] id occurs exactly 3x (entry, filter, tail push)`, occ === 3, `got ${occ}`);
  check(`[${tag}] no default-path reference to the new id`,
    !/CHAR_MODEL_DEFAULTS[^}]*BANNON_PROCEDURAL_2/.test(src)
    && !/default_model[^}]*BANNON_PROCEDURAL_2/.test(src));
}

function main() {
  const files = process.argv.slice(2);
  const targets = files.length ? files : [
    path.join(__dirname, '..', '..', '..', 'BANNON_v150.html'),
    path.join(__dirname, '..', '..', '..', 'BANNON_v150.src.html'),
  ];
  for (const f of targets) {
    if (!fs.existsSync(f)) { console.error('missing file: ' + f); process.exit(2); }
    runFile(f);
  }
  console.log(results.join('\n'));
  console.log(`\n${PASS} passed, ${FAIL} failed, ${PASS + FAIL} total`);
  process.exit(FAIL ? 1 : 0);
}
main();
