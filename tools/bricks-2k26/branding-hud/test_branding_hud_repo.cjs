'use strict';
/* Lane F — branding + HUD + version labels + menu flow: headless tests.
 *
 * Run:  node test_branding_hud.cjs
 * Input: BANNON_v150.html at the repo root (spliced in place by
 *        splice_branding_hud_repo.py) + _frag_BANNON_BRANDING_HUD.js.
 *
 * Sections:
 *  A  static checks on the spliced engine (no "RAW 2K" in the match view,
 *     one version everywhere, HUD gating CSS present, brick marker x1,
 *     earlier bricks untouched).
 *  B  geometry: the docked controls do not overlap at phone (390px) or
 *     desktop (1280px) width. Positions are parsed out of the fragment's
 *     own CSS (not copied by hand); sizes come from the engine's existing
 *     control CSS (#tauntCluster 64px, #btnTag 56px, #joystick 128px,
 *     .pill-btn 56px wide, .action-grid 3x66px + 8px gaps, #craneStick
 *     106px, #pillBtns bottom 230px / portrait 248px).
 *  C  runtime: the fragment is loaded in node:vm against DOM stubs and
 *     its public API is exercised — relabel mapping, version paint,
 *     in-match opener refusal, close-on-fight-start, winnerMenu
 *     preview-dock strip, dev-tile sorting.
 */
const fs = require('fs');
const path = require('path');
const vm = require('vm');
const { execFileSync } = require('child_process');

const DIR = __dirname;
/* REPO VARIANT — runs from a repo checkout (merge job on the VM), not the
   sandbox workspace. Repo root = walk up from this file until
   BANNON_v150.html exists (or argv[1] = engine path). The fragment lives
   in this same directory; the engine under test is the repo-root
   BANNON_v150.html, spliced in place. Logic is otherwise identical to
   the workspace test — same checks. Derived by exact-string
   replacement (make_repo_variants.py). (`path` is already required at
   the top of the workspace test, so it is not re-declared here.) */
function findRepoRoot(start){
  let d = path.resolve(start);
  for (let i = 0; i < 12; i++){
    if (fs.existsSync(path.join(d, 'BANNON_v150.html'))) return d;
    const up = path.dirname(d);
    if (up === d) break;
    d = up;
  }
  throw new Error('repo root not found: no BANNON_v150.html above ' + start);
}
const ROOT = process.argv[2] ? path.dirname(path.resolve(process.argv[2])) : findRepoRoot(__dirname);
const ENGINE_PATH = process.argv[2] ? path.resolve(process.argv[2]) : path.join(ROOT, 'BANNON_v150.html');
const FRAG_PATH = path.join(DIR, '_frag_BANNON_BRANDING_HUD.js');
const ENGINE = fs.readFileSync(ENGINE_PATH, 'utf8');
const FRAG = fs.readFileSync(FRAG_PATH, 'utf8');
// The fragment's own comments + its status() regex legitimately name the
// old strings (that is how it detects them). Brand/version checks below
// run against the engine BEFORE the appended brick.
const ENGINE_PRE = ENGINE.slice(0, ENGINE.indexOf('<!-- BANNON · BANNON_BRANDING_HUD -->'));

let pass = 0, fail = 0;
const failures = [];
function check(name, cond, extra) {
  if (cond) { pass++; }
  else { fail++; failures.push(name + (extra ? ' — ' + extra : '')); console.log('FAIL: ' + name + (extra ? ' — ' + extra : '')); }
}
function count(hay, needle) { return hay.split(needle).length - 1; }

/* ================= A. static checks on the spliced engine ================= */
check('A1 brick marker x1', count(ENGINE, '<!-- BANNON · BANNON_BRANDING_HUD -->') === 1);
check('A2 fragment node --check clean', (() => {
  try { execFileSync('node', ['--check', FRAG_PATH], { stdio: 'pipe' }); return true; }
  catch (e) { return false; }
})());
// No other-company branding left in the match view.
for (const bad of ['RAW 2K', 'SMACKDOWN 2K', 'WRESTLEMANIA 2K', 'NXT 2K',
  'RAW — 2K19', 'SMACKDOWN — 2K19', 'WRESTLEMANIA — 2K19', 'NXT TAKEOVER — 2K19',
  "g.fillText('2K ARENA'", 'Raw (WWE 2K19)', 'SmackDown (WWE 2K19)',
  'WrestleMania (WWE 2K19)', 'NXT TakeOver (WWE 2K19)']) {
  check('A3 no match-view branding: ' + bad, !ENGINE_PRE.includes(bad));
}
check('A4 BUC label present (2 _add + 2 PRESETS + brick map)', count(ENGINE, "label:'BUC'") >= 5, 'x' + count(ENGINE, "label:'BUC'"));
check('A5 JPCW label present', count(ENGINE, "label:'JPCW'") >= 5, 'x' + count(ENGINE, "label:'JPCW'"));
check('A6 AWE label present', count(ENGINE, "label:'AWE'") >= 5, 'x' + count(ENGINE, "label:'AWE'"));
check('A7 PROVING label present', count(ENGINE, "label:'PROVING'") >= 5, 'x' + count(ENGINE, "label:'PROVING'"));
check('A8 Bannon arena screens read BANNON ARENA x2',
  count(ENGINE, "g.fillText('BANNON ARENA', 256, 186)") === 2);
check('A9 BUC brand images wired (buc apron)', ENGINE.includes('assets/images/shows/buc/apron.png'));
check('A10 JPCW brand images wired (jpcw apron)', ENGINE.includes('assets/images/shows/jpcw/apron.png'));
check('A11 AWE brand images wired (awe apron)', ENGINE.includes('assets/images/shows/awe/apron.png'));
// One version, everywhere.
check('A12 title is BANNON v150', ENGINE.includes('<title>BANNON v150</title>'));
check('A13 CODEX version v150', ENGINE.includes("version:'v150',"));
check('A14 no CODEX v91 left', !ENGINE_PRE.includes("version:'v91'"));
check('A15 footer is v150 BANNON CONTROLS', ENGINE.includes('v150 · BANNON CONTROLS'));
/* A16 checks the FULL old footer text ("v77 · WWE 2K26 CONTROLS ·
   VISCERAL PRO WRESTLING"), not the bare "v77 · WWE" prefix: the
   audit's B2-5 comment quotes the abbreviated form ("v77 · WWE 2K26
   CONTROLS …") — a comment explaining the fix, not a footer — and
   must not trip the check. The full text is what the player would
   see; F E3 removed it. */
check('A16 no v77 footer left', !ENGINE_PRE.includes('v77 · WWE 2K26 CONTROLS · VISCERAL PRO WRESTLING'));
check('A17 BANNON_BUILD stamped 150', ENGINE.includes('var s="150"'));
check('A18 no __BANNON_BUILD__ placeholder left', !ENGINE.includes('__BANNON_BUILD__'));
check('A19 build line no longer unstamped at runtime (stamp present)',
  ENGINE.includes('var s="150"') && !ENGINE.includes('__BANNON_BUILD__'));
// Creator UI: the win screen is out of the preview overlays.
check('A20 winnerMenu out of PREVIEW_OVERLAYS',
  ENGINE.includes("const PREVIEW_OVERLAYS = ['creator','modelLab','tuneLab','studio','director','animBrowser']"));
check('A21 show panel subtitle is BANNON', ENGINE.includes('BANNON · UNIVERSE SHOW BUILDER'));
check('A22 no WWE 2K26 show-builder subtitle left', !ENGINE.includes('WWE 2K26 · UNIVERSE SHOW BUILDER'));
// HUD gating CSS made it into the spliced engine.
check('A23 HUD hidden off-match rule present', ENGINE.includes('body:not(.match-live) #hud'));
check('A24 mobile controls hidden off-match', ENGINE.includes('body:not(.match-live) #mobileControls'));
check('A25 ap-chip hidden in match', ENGINE.includes('body.match-live #ap-chip{ display:none !important; }'));
check('A26 ap-chip docked top-right', ENGINE.includes('#ap-chip{ left:auto !important; right:6px !important; top:22px !important;'));
check('A27 taunt cluster docked in control row', ENGINE.includes('#tauntCluster{ left:76px !important;'));
check('A28 tag button docked in control row', ENGINE.includes('#btnTag{ left:148px !important;'));
// Earlier splices untouched.
for (const m of ['<!-- BANNON · BANNON_ANIM_LIVE -->',
  '<!-- BANNON · BANNON_TOUCH_DELIVER -->',
  '<!-- BANNON · BANNON_STRUGGLE_OUT -->']) {
  check('A29 earlier brick intact: ' + m, count(ENGINE, m) === 1, 'x' + count(ENGINE, m));
}
check('A30 brick sits before </html>',
  ENGINE.lastIndexOf('</html>') > ENGINE.lastIndexOf('BANNON_BRANDING_HUD'));

/* ================= B. geometry at two widths ================= */
// Parse the fragment's own positions (never hand-copied numbers).
function fragNum(re, label) {
  const m = FRAG.match(re);
  if (!m) throw new Error('fragment number not found: ' + label);
  return parseInt(m[1], 10);
}
const TAUNT_LEFT = fragNum(/#tauntCluster\{\s*left:(\d+)px/, 'taunt left');
const TAUNT_BOTTOM = fragNum(/#tauntCluster\{[^}]*bottom:calc\((\d+)px/, 'taunt bottom');
const TAG_LEFT = fragNum(/#btnTag\{\s*left:(\d+)px/, 'tag left');
const TAG_BOTTOM = fragNum(/#btnTag\{[^}]*bottom:calc\((\d+)px/, 'tag bottom');
const CHIP_TOP = fragNum(/#ap-chip\{[^}]*top:(\d+)px/, 'chip top');
const CHIP_RIGHT = fragNum(/#ap-chip\{[^}]*right:(\d+)px/, 'chip right');
check('B0 parsed fragment positions sane',
  TAUNT_LEFT === 76 && TAUNT_BOTTOM === 230 && TAG_LEFT === 148 &&
  TAG_BOTTOM === 230 && CHIP_TOP === 22 && CHIP_RIGHT === 6,
  [TAUNT_LEFT, TAUNT_BOTTOM, TAG_LEFT, TAG_BOTTOM, CHIP_TOP, CHIP_RIGHT].join(','));

// Engine control sizes (from the engine's own CSS, cited in the header).
const SIZES = { taunt: 64, tag: 56, joystick: 128, pillW: 56, crane: 106 };
const GRID_W = 3 * 66 + 2 * 8;   // .action-grid: 3 cols of 66px, 8px gaps
const GRID_H = 2 * 66 + 8;       // 2 rows
function rects(W, H, portrait) {
  const bot = portrait ? 248 : 230; // #pillBtns portrait lift; fragment matches it
  return {
    taunt: { x: TAUNT_LEFT, y: H - bot - SIZES.taunt, w: SIZES.taunt, h: SIZES.taunt },
    tag: { x: TAG_LEFT, y: H - bot - SIZES.tag, w: SIZES.tag, h: SIZES.tag },
    joystick: { x: 20, y: H - 90 - SIZES.joystick, w: SIZES.joystick, h: SIZES.joystick },
    pills: { x: 8, y: H - bot - 120, w: SIZES.pillW, h: 120 }, // 3 pills, ~40px pitch
    grid: { x: W - 16 - GRID_W, y: H - 90 - GRID_H, w: GRID_W, h: GRID_H },
    crane: { x: W - 20 - SIZES.crane, y: H - bot - SIZES.crane, w: SIZES.crane, h: SIZES.crane },
    // ap-chip: top-right; width = text at 9px, capped at 46vw (fragment CSS).
    chip: { x: W - CHIP_RIGHT - Math.min(Math.floor(W * 0.46), 220), y: CHIP_TOP, w: Math.min(Math.floor(W * 0.46), 220), h: 18 },
    verBadge: { x: W - 6 - 90, y: 2, w: 90, h: 12 },
    bottomLeft: { x: 0, y: H - 90, w: 240, h: 90 }, // where CREATE + the old chip collided
  };
}
function overlaps(a, b) {
  return a.x < b.x + b.w && b.x < a.x + a.w && a.y < b.y + b.h && b.y < a.y + a.h;
}
for (const [W, H, portrait, label] of [[390, 844, false, 'phone 390px'], [390, 844, true, 'phone 390px portrait'], [1280, 800, false, 'desktop 1280px']]) {
  const r = rects(W, H, portrait);
  const pairs = [['taunt', 'tag'], ['taunt', 'joystick'], ['taunt', 'pills'],
    ['taunt', 'grid'], ['taunt', 'crane'], ['tag', 'joystick'], ['tag', 'pills'],
    ['tag', 'grid'], ['tag', 'crane'], ['chip', 'verBadge'], ['chip', 'bottomLeft']];
  for (const [a, b] of pairs) {
    check(`B ${label}: ${a} vs ${b} no overlap`, !overlaps(r[a], r[b]),
      JSON.stringify(r[a]) + ' vs ' + JSON.stringify(r[b]));
  }
  check(`B ${label}: taunt sits above joystick (no shared band)`,
    r.taunt.y + r.taunt.h <= r.joystick.y + 2 || r.taunt.x + r.taunt.w <= r.joystick.x);
}

/* ================= C. runtime in node:vm with DOM stubs ================= */
function makeEl(tag, id) {
  const cls = new Set();
  const el = {
    tagName: (tag || 'div').toUpperCase(), id: id || '',
    textContent: '', innerHTML: '',
    style: { cssText: '', display: '' },
    children: [],
    classList: {
      add: (c) => cls.add(c), remove: (c) => cls.delete(c),
      contains: (c) => cls.has(c), _set: cls,
    },
    dataset: {},
    setAttribute(k, v) { this['attr_' + k] = v; },
    getAttribute(k) { return this['attr_' + k] || null; },
    appendChild(c) { this.children.push(c); return c; },
    remove() { this._removed = true; },
    querySelector() { return null; },
    querySelectorAll() { return []; },
    addEventListener() {},
    click() { this._clicked = (this._clicked || 0) + 1; },
  };
  return el;
}
function buildSandbox() {
  const bodyCls = new Set();
  const byId = {};
  const verBadge = makeEl('div', 'ver-badge'); verBadge.textContent = 'BANNON v91';
  const footer = makeEl('div'); footer.textContent = 'v77 · WWE 2K26 CONTROLS · VISCERAL PRO WRESTLING';
  const winner = makeEl('div', 'winnerMenu'); winner.classList.add('preview-dock');
  const freecam = makeEl('div', 'freecamBtn');
  const btnTag = makeEl('div', 'btnTag'); btnTag.textContent = 'LB';
  const matchtypes = makeEl('div', 'k26-matchtypes');
  byId['ver-badge'] = verBadge; byId['winnerMenu'] = winner;
  byId['freecamBtn'] = freecam; byId['btnTag'] = btnTag;
  byId['k26-matchtypes'] = matchtypes;
  const hubHost = makeEl('div');
  const tile = (label, cls) => {
    const b = makeEl('button'); b.className = 'hub-tile';
    const lbl = makeEl('span'); lbl.className = 'hub-lbl'; lbl.textContent = label;
    b._lbl = lbl; b.textContent = label;
    b.querySelector = (sel) => (sel === '.hub-lbl' ? lbl : null);
    return b;
  };
  const tiles = [tile('SUPERSTAR'), tile('MOVE FORGE'), tile('ARENA'), tile('CREATE')];
  tiles[0].id = 'btnHubSuperstar';
  const head = makeEl('head');
  const sandbox = {
    console,
    BANNON_BUILD: 0,
    ARENA_PRESETS: {
      RAW_2K: { name: 'Raw (WWE 2K19)', accent: 0xd21f2c, tron: 0xd21f2c, label: 'RAW 2K' },
      SMACKDOWN_2K: { name: 'SmackDown (WWE 2K19)', accent: 0x2b6cff, tron: 0x2b6cff, label: 'SMACKDOWN 2K' },
      BANNON: { name: 'BANNON', accent: 0xff7a1a, tron: 0xff7a1a, label: 'BANNON' },
      K26_RAW: { name: 'RAW 2026', accent: 0xd21f2c, tron: 0xd21f2c, label: 'RAW 2026' },
    },
    PROMO_VIBES: { RAW_2K: { tagline: 'RED BRAND' } },
    setArenaPreset(name) { sandbox.ARENA_PRESET = name; },
    buildArena() { sandbox._built = (sandbox._built || 0) + 1; },
    ARENA_PRESET: 'RAW_2K',
    gameState: 'menu',
    startFight() { sandbox._sfCalled = (sandbox._sfCalled || 0) + 1; sandbox.gameState = 'fight'; },
    show(id) { sandbox._shown = sandbox._shown || []; sandbox._shown.push(id); },
    openCreator() { sandbox._creatorOpened = (sandbox._creatorOpened || 0) + 1; return 'opened'; },
    openCreationSuite() { sandbox._suiteOpened = (sandbox._suiteOpened || 0) + 1; return 'suite'; },
    BANNON_CREATE_SHOW_2K26: { close() { sandbox._csClosed = (sandbox._csClosed || 0) + 1; }, open() { sandbox._csOpened = 1; return 'cs'; } },
    BANNON_CREATE_ARENA_2K26: { close() { sandbox._caClosed = (sandbox._caClosed || 0) + 1; }, open() { return 'ca'; } },
    BANNON_CREATION_SUITE: { close() { sandbox._suiteClosed = (sandbox._suiteClosed || 0) + 1; } },
    document: {
      title: 'BANNON v151 (combat-freeze fix: angle-wrap infinite loop)',
      head,
      documentElement: makeEl('html'),
      body: { classList: { add: (c) => bodyCls.add(c), remove: (c) => bodyCls.delete(c), contains: (c) => bodyCls.has(c), _set: bodyCls } },
      createElement(tag) { return makeEl(tag); },
      getElementById(id) { return byId[id] || null; },
      querySelectorAll(sel) {
        if (sel === 'div') return [footer];
        if (sel === 'button.hub-tile') return tiles;
        return [];
      },
      querySelector() { return null; },
      addEventListener() {},
    },
    setTimeout() { return 0; },
    setInterval() { return 0; },
    MutationObserver: undefined,
    _els: { verBadge, footer, winner, freecam, btnTag, matchtypes, tiles, hubHost },
    _bodyCls: bodyCls,
  };
  sandbox.window = sandbox;
  sandbox.hideAll = function () { sandbox._hideAll = (sandbox._hideAll || 0) + 1; };
  return sandbox;
}
const sb = buildSandbox();
vm.createContext(sb);
vm.runInContext(FRAG, sb);
const API = sb.BANNON_BRANDING_HUD;
check('C1 API exposed', !!API && API.version === '1.0.0');
check('C2 BANNON_BUILD stamped to 150 when 0', sb.BANNON_BUILD === 150, 'got ' + sb.BANNON_BUILD);
check('C3 title painted to BANNON v150', sb.document.title === 'BANNON v150', sb.document.title);
check('C4 ver-badge painted to BANNON v150', sb._els.verBadge.textContent === 'BANNON v150');
check('C5 footer rewritten to v150 BANNON CONTROLS',
  sb._els.footer.textContent === 'v150 · BANNON CONTROLS', sb._els.footer.textContent);
check('C6 versionString follows a stamped build', (() => {
  sb.BANNON_BUILD = 151; const v = API.versionString(); sb.BANNON_BUILD = 150; return v === 'v151';
})());
// Branding: the four 2K sets + the generic K26 sweep.
check('C7 RAW_2K relabelled to BUC', (() => {
  const P = { label: 'RAW 2K', name: 'Raw (WWE 2K19)', accent: 0xd21f2c, tron: 0xd21f2c };
  API.relabelPreset('RAW_2K', P);
  return P.label === 'BUC' && P.name === 'BUC — Bannon Underground Championship' &&
    P.accent === 0xffcf33 && P.logo === 'assets/images/shows/buc/logo.png' &&
    P.apron === 'assets/images/shows/buc/apron.png';
})());
check('C8 SMACKDOWN_2K relabelled to JPCW', (() => {
  const P = { label: 'SMACKDOWN 2K', name: 'SmackDown (WWE 2K19)', accent: 0x2b6cff, tron: 0x2b6cff };
  API.relabelPreset('SMACKDOWN_2K', P);
  return P.label === 'JPCW' && P.accent === 0x33ccff;
})());
check('C9 NXT_2K relabelled to PROVING with no invented images', (() => {
  const P = { label: 'NXT 2K', name: 'NXT TakeOver (WWE 2K19)', accent: 0xffd400, tron: 0xffd400 };
  API.relabelPreset('NXT_2K', P);
  return P.label === 'PROVING' && P.logo === undefined && P.apron === undefined;
})());
check('C10 generic sweep: RAW 2026 -> BUC 2026', API.relabelText('RAW 2026') === 'BUC 2026');
check('C11 generic sweep keeps DRAW intact', API.relabelText('DRAW') === 'DRAW');
check('C12 applyBranding relabelled the stub presets',
  sb.ARENA_PRESETS.RAW_2K.label === 'BUC' && sb.ARENA_PRESETS.K26_RAW.label === 'BUC 2026' &&
  sb.ARENA_PRESETS.BANNON.label === 'BANNON' && sb.PROMO_VIBES.RAW_2K.tagline === 'UNDERGROUND');
check('C13 status reports zero 2K-branded presets left', API.status().presetsStill2kBranded === 0);
// Creator gating.
check('C14 openCreator refused in a match', (() => {
  sb.gameState = 'fight'; sb._bodyCls.add('match-live');
  const before = sb._creatorOpened || 0;
  const r = sb.openCreator();
  return r === null && (sb._creatorOpened || 0) === before && API.refusals.length >= 1;
})());
check('C15 openCreator allowed on the menu', (() => {
  sb.gameState = 'menu'; sb._bodyCls.delete('match-live');
  const before = sb._creatorOpened || 0;
  const r = sb.openCreator();
  return r === 'opened' && (sb._creatorOpened || 0) === before + 1;
})());
check('C16 Create-A-Show open refused in a match', (() => {
  sb.gameState = 'fight'; sb._bodyCls.add('match-live');
  const r = sb.BANNON_CREATE_SHOW_2K26.open();
  return r === null && !sb._csOpened;
})());
check('C17 startFight closes creator panels first', (() => {
  sb.gameState = 'menu'; sb._bodyCls.delete('match-live');
  const cs = sb._csClosed || 0, ca = sb._caClosed || 0, su = sb._suiteClosed || 0;
  sb.startFight();
  return (sb._csClosed || 0) === cs + 1 && (sb._caClosed || 0) === ca + 1 &&
    (sb._suiteClosed || 0) === su + 1 && (sb._sfCalled || 0) === 1 &&
    sb._els.matchtypes._removed === true;
})());
check('C18 show(wrapper) strips preview-dock from winnerMenu', (() => {
  sb.show('winnerMenu');
  return !sb._els.winner.classList.contains('preview-dock') &&
    sb._els.freecam.style.display === 'none' &&
    (sb._shown || []).includes('winnerMenu');
})());
check('C19 dev tiles hidden at install, player tiles kept, sort idempotent', (() => {
  // install() already sorted the hub once; a second sort must move 0 more.
  const n = API.sortHub();
  const tiles = sb._els.tiles;
  const forge = tiles.find((t) => t.textContent === 'MOVE FORGE');
  const sup = tiles.find((t) => t.textContent === 'SUPERSTAR');
  const arena = tiles.find((t) => t.textContent === 'ARENA');
  return n === 0 && forge.style.display === 'none' &&
    forge.getAttribute('data-bannon-dev') === '1' &&
    sup.style.display !== 'none' && arena.style.display !== 'none';
})());
check('C20 tag button relabelled TAG/LB', (() => {
  const b = sb._els.btnTag;
  return b.innerHTML.indexOf('TAG') === 0 && b.innerHTML.indexOf('LB') > 0 &&
    b.getAttribute('data-bannon-hud') === '1';
})());
check('C21 HUD CSS injected', (() => {
  const kids = sb.document.head.children || [];
  return kids.some((k) => k.id === 'bannon-branding-hud-css' &&
    (k.textContent || '').indexOf('body:not(.match-live) #hud') >= 0);
})());

console.log(`\ntest_branding_hud: ${pass} PASS, ${fail} FAIL`);
if (fail) { console.log('failures:\n- ' + failures.join('\n- ')); process.exit(1); }
