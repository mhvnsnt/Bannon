#!/usr/bin/env node
// test_bannon_shows.cjs — offline logic tests for Bannon's OWN 7 shows. Same
// pattern as test_show_logic.cjs (PR #188): runs the real bricks in a Node vm
// sandbox with mocked DOM/engine globals — NO browser needed. The bricks are
// extracted from the BUILT BANNON_v150.html, so this tests the shipped code.
//   * BANNON_SHOWS.validate() is clean (roster/track/card/title/division/rankings)
//   * seed() saves all 7 once, dedupes by id+name, never overwrites player edits
//   * Monday Night NWC becomes the active show on first run
//   * applyTitles() writes all 14 champions into a FRESH universe, once only
//   * .showprofile write/parse round-trip is exact for all 7 shows
//   * simShow runs each show's card through the Universe sim (mock simMatch
//     picks a — the real sim is verified by tools/harness/show_capture.cjs)
//   * kill switch stops seeding
//   * logoSlots() cross-references the logos lane's registry (PR #208):
//     real slot IDs for all 7 shows, paths resolve when BANNON_IMAGES is
//     present, null paths (no crash) when it is not
//   node tools/wwe2k26/test_bannon_shows.cjs [--out <dir>]
// With --out, writes the 7 .showprofile files FROM THE LIVE BRICK into <dir>
// (the fallback generator if the browser harness cannot run; the browser run
// is still the primary path — it proves the in-game wiring too).
const fs = require('fs');
const vm = require('vm');
const path = require('path');

const ROOT = path.join(__dirname, '..', '..');
const BUILT = path.join(ROOT, 'BANNON_v150.html');
const OUT = (() => { const i = process.argv.indexOf('--out'); return i > 0 ? path.resolve(process.argv[i + 1]) : null; })();

function extractBrick(html, marker) {
  const blocks = html.split(/<script>/).slice(1).map(b => b.split('</script>')[0]);
  const hit = blocks.filter(b => b.indexOf(marker) >= 0);
  if (hit.length !== 1) throw new Error('expected exactly 1 block for ' + marker + ', got ' + hit.length);
  return hit[0];
}
const html = fs.readFileSync(BUILT, 'utf8');
// order matters: arena bricks first (the show brick maps onto them), then the
// show creator, then Bannon's shows (which depend on the show creator).
const BRICKS = [
  ['BANNON_ARENA_2K', 'window.BANNON_ARENA_2K = {'],
  ['BANNON_CREATE_ARENA_2K26', 'window.BANNON_CREATE_ARENA_2K26 = {'],
  ['BANNON_CREATE_SHOW_2K26', 'window.BANNON_CREATE_SHOW_2K26 = {'],
  ['BANNON_SHOWS', 'window.BANNON_SHOWS = {'],
];

function makeEl(tag) {
  const e = { tagName: (tag || 'div').toUpperCase(), style: {}, children: [],
    textContent: '', innerHTML: '',
    appendChild(c) { this.children.push(c); return c; },
    setAttribute() {}, addEventListener() {}, remove() {},
    querySelectorAll() { return []; }, querySelector() { return null; },
    classList: { add() {}, remove() {} } };
  return e;
}
const store = {};
const sandbox = {
  console,
  setTimeout, clearTimeout, setInterval, clearInterval,
  URL: { createObjectURL: () => 'blob:x', revokeObjectURL: () => {} },
  Blob: function () {},
  FileReader: function () {},
  THREE: { GLTFLoader: function () {}, CanvasTexture: function () {}, sRGBEncoding: 3001 },
  localStorage: { getItem: k => (k in store ? store[k] : null),
    setItem: (k, v) => { store[k] = String(v); }, removeItem: k => { delete store[k]; } },
  document: { createElement: makeEl, body: makeEl('body'),
    head: makeEl('head'), getElementById: () => null, querySelectorAll: () => [],
    querySelector: () => null },
  navigator: {},
};
sandbox.window = sandbox;
sandbox.globalThis = sandbox;
vm.createContext(sandbox);

// ---- engine globals, REAL values (from the engine, not guesses) ----
const ROSTER = ['BANNON', 'VIPER', 'KAGE', 'BRUTUS', 'ZEPHYR', 'MORTUS', 'TITAN',
  'GOLEM', 'RONIN', 'CAIN_ELIAS', 'ATLAS_VANCE', 'STICK_UP', 'FINXSSE', 'RED_CLOUD',
  'CASSIAN_THORNE', 'SOMBRA_NEGRA', 'MAIME', 'SOLARIS_JUSTICE', 'QUEEN_TYNESHIA', 'KARMA'];
const TRACKS = [
  { id: 'bannon_theme', name: 'BANNON Theme (a cappella + rain)' },
  { id: 'opps_fallin', name: 'Opps Fallin (ft Jackboy/Finxsse)' },
  { id: 'gmg_champion', name: 'GMG Champion' },
  { id: 'dx', name: 'DX' },
  { id: 'cult', name: 'Cult' },
  { id: 'caution', name: 'Caution' },
  { id: 'jeans', name: 'Jeans' },
  { id: 'ceo_mindset', name: 'CEO Mindset (GMG ft M)' },
  { id: 'sickness', name: 'Sickness' },
  { id: 'slo_burn', name: 'Slo Burn' },
  { id: 'dbz', name: 'DBZ' },
  { id: 'mars_japanese_denim', name: 'Japanese Denim (Mars FMMG)' },
  { id: 'mars_zumbando', name: 'Zumbando (Mars FMMG)' },
  { id: 'mars_dio', name: 'Dio (Mars FMMG)' },
  { id: 'mars_picadero', name: 'Picadero (Mars FMMG)' },
  { id: 'mars_obscuro', name: 'Obscuro Cuerno de Chivo (Mars FMMG)' },
];
const ARENA_KEYS = ['BUC', 'BANNON', 'AWE', 'JPCW', 'NWC', 'LUCHA', 'RISING',
  'MAPLE', 'IRONDOJO', 'SANDLOT', 'OCTAGON', 'LEGACY', 'NETFED', 'PROVING',
  'STICKUP', 'HOLLYWOOD', 'SHINOBI'];
const ARENA_2K = ['NWC_2K', 'STICKUP_2K', 'JPCW_2K', 'SHINOBI_2K', 'BANNON_2K',
  'IRONDOJO_2K', 'HOLLYWOOD_2K'];
sandbox.ARENA_PRESETS = {};
ARENA_KEYS.concat(ARENA_2K).forEach(k => { sandbox.ARENA_PRESETS[k] = { name: k }; });
sandbox.PROMO_VIBES = {};
sandbox.ARENA_PRESET = 'BUC';
sandbox.setArenaPreset = function (n) { sandbox.ARENA_PRESET = n; };
sandbox.buildArena = function () {};
sandbox.ROSTER_ALL = function () { return ROSTER.map(n => ({ name: n, label: n })); };
sandbox.BANNON_JUKEBOX = { DEFAULT_TRACKS: TRACKS };
// fresh universe: week 1, no history (the only state applyTitles touches)
const uniState = { week: 1, history: [], titles: {}, fighters: {} };
ROSTER.forEach(n => { uniState.fighters[n] = {}; });
sandbox.BANNON_UNIVERSE = { get: () => uniState, save: () => {},
  simMatch: (u, m) => ({ winner: m.a, loser: m.b, title: m.title || null }),
  playMatch: () => {} };

BRICKS.forEach(([name, marker]) => {
  vm.runInContext(extractBrick(html, marker), sandbox, { filename: name + '.js' });
});

let pass = 0, fail = 0;
function check(name, cond, extra) {
  if (cond) { pass++; console.log('PASS', name); }
  else { fail++; console.log('FAIL', name, extra || ''); }
}
const CS = sandbox.window.BANNON_CREATE_SHOW_2K26;
const BS = sandbox.window.BANNON_SHOWS;
check('show creator brick present', !!CS);
check('BANNON_SHOWS brick present', !!BS);
check('7 shows defined', BS && BS.list().length === 7, BS ? 'got ' + BS.list().length : '');
check('roster is the real 20', CS.rosterNames().length === 20, 'got ' + CS.rosterNames().length);
check('jukebox is the real 16', CS.trackList().length === 16, 'got ' + CS.trackList().length);
check('validate() is clean', BS.validate().length === 0, BS.validate().join('; '));
// seed ran at load: all 7 saved, NWC active
const st = BS.status();
check('all 7 seeded at load', st.seeded.length === 7, 'got ' + st.seeded.join(','));
check('NWC is the active show', store.bannon_create_show_2k26_active === 'bannon_nwc',
  'got ' + store.bannon_create_show_2k26_active);
const reseed = BS.seed();
check('re-seed seeds nothing (dedupe)', reseed.seeded.length === 0, 'got ' + reseed.seeded.join(','));
// player-edit protection: edit a saved show, re-seed, the edit survives
const saved = CS.loadShows();
const nwc = saved.bannon_nwc;
nwc.slogan = 'PLAYER EDIT — DO NOT OVERWRITE';
CS.saveShow(nwc);
BS.seed();
check('player edit survives re-seed',
  CS.loadShows().bannon_nwc.slogan === 'PLAYER EDIT — DO NOT OVERWRITE');
// universe titles: all 14 applied with the right champions
const expectedTitles = {};
BS.list().forEach(s => (s.titles || []).forEach(t => { expectedTitles[t.name] = t.champion; }));
const titleBad = Object.keys(expectedTitles).filter(t => uniState.titles[t] !== expectedTitles[t]);
check('all 14 titles applied to the fresh universe', titleBad.length === 0, 'bad: ' + titleBad.join(','));
check('champions carry .title in the universe (one of their titles)',
  Object.keys(expectedTitles).every(t => {
    const champ = expectedTitles[t];
    const held = Object.keys(expectedTitles).filter(x => expectedTitles[x] === champ);
    return uniState.fighters[champ] && held.indexOf(uniState.fighters[champ].title) >= 0;
  }));
check('double champ FINXSSE displays the World title',
  uniState.fighters.FINXSSE.title === 'NWC World',
  'got ' + uniState.fighters.FINXSSE.title);
const again = BS.applyTitles();
check('applyTitles is once-only', again.applied === false && again.reason === 'already applied',
  JSON.stringify(again));
// .showprofile round-trip for every show
const profiles = BS.profiles();
check('7 profiles generated', Object.keys(profiles).length === 7);
let rtFail = [];
BS.list().forEach(s => {
  const csv = profiles[s.id];
  if (csv.indexOf('ShowProfileStart,1,') !== 0 || !csv.endsWith(';')) { rtFail.push(s.id + ': magic/terminator'); return; }
  if (csv.replace(/;$/, '').split(',').length !== 19) { rtFail.push(s.id + ': field count'); return; }
  const back = CS.parseShowProfile(csv);
  const a = JSON.parse(JSON.stringify(s)); delete a.id; delete a.updatedAt;
  const b = JSON.parse(JSON.stringify(back)); delete b.id; delete b.updatedAt;
  b.matchCount = a.matchCount;
  if (JSON.stringify(a) !== JSON.stringify(b)) rtFail.push(s.id + ': deep-compare');
});
check('.showprofile round-trip exact for all 7', rtFail.length === 0, rtFail.join('; '));
// arena options include the *_2K keys
const opts = CS.arenaOptions();
const allOptKeys = Object.keys(opts).reduce((acc, g) => acc.concat(opts[g].map(o => o.key)), []);
const missing2K = ARENA_2K.filter(k => allOptKeys.indexOf(k) < 0);
check('arena options include all 7 *_2K keys', missing2K.length === 0, 'missing: ' + missing2K.join(','));
// sim each show's card (mock sim picks a)
let simFail = [];
BS.list().forEach(s => {
  const res = CS.simShow(CS.loadShows()[s.id]);
  if (!res || res.length !== 5 || !res.every(r => r.winner && r.loser)) simFail.push(s.id);
});
check('simShow runs all 7 cards (5 results each)', simFail.length === 0, simFail.join(','));
// logo registry cross-ref (PR #208): slot IDs always, paths when present.
// Paths below are the registry's REAL values (assets/images/bannon_show_images.json).
const LOGO_PATHS = {
  20011: 'assets/images/shows/buc/logo.png', 20111: 'assets/images/shows/buc/apron.png',
  20211: 'assets/images/shows/buc/titantron.jpg', 20311: 'assets/images/shows/buc/floor.png',
  20411: 'assets/images/shows/buc/wall.png',
  20014: 'assets/images/shows/jpcw/logo.png', 20114: 'assets/images/shows/jpcw/apron.png',
  20214: 'assets/images/shows/jpcw/titantron.png',
  20015: 'assets/images/shows/nwc/logo.png', 20115: 'assets/images/shows/nwc/apron.png',
  20215: 'assets/images/shows/nwc/titantron.png',
  20019: 'assets/images/shows/irondojo/logo.png', 20119: 'assets/images/shows/irondojo/apron.png',
  20219: 'assets/images/shows/irondojo/titantron.png',
  20025: 'assets/images/shows/stickup/logo.png', 20125: 'assets/images/shows/stickup/apron.png',
  20225: 'assets/images/shows/stickup/titantron.jpg', 20315: 'assets/images/shows/stickup/floor.png',
  20415: 'assets/images/shows/stickup/wall.png',
  20026: 'assets/images/shows/hollywood/logo.png', 20126: 'assets/images/shows/hollywood/apron.png',
  20226: 'assets/images/shows/hollywood/titantron.png',
  20027: 'assets/images/shows/shinobi/logo.png', 20127: 'assets/images/shows/shinobi/apron.png',
  20227: 'assets/images/shows/shinobi/titantron.jpg', 20314: 'assets/images/shows/shinobi/floor.png',
  20414: 'assets/images/shows/shinobi/wall.png',
};
check('logoSlots() present for all 7 shows',
  BS.list().every(s => { const l = BS.logoSlots(s.id);
    return l && l.brand === s.brand && l.slots.logo && l.slots.apron && l.slots.titantron; }));
check("logo slots are the registry's real IDs",
  BS.logoSlots('bannon_nwc').slots.logo === 20015 &&
  BS.logoSlots('bannon_core').slots.logo === 20011 &&
  BS.logoSlots('bannon_core').slots.floor === 20311 &&
  BS.logoSlots('bannon_core').slots.wall === 20411 &&
  BS.logoSlots('bannon_level99').slots.floor === 20314 &&
  BS.logoSlots('bannon_slaughterhouse').slots.floor === 20315 &&
  !BS.logoSlots('bannon_jpcw').slots.floor);
check('logoSlots returns null paths without the registry',
  BS.list().every(s => { const l = BS.logoSlots(s.id);
    return l.registry === false && Object.keys(l.paths).every(k => l.paths[k] === null); }));
check('logoSlots returns null for an unknown show', BS.logoSlots('nope') === null);
// mock the registry (same get(slot) shape as BANNON_IMAGES) and re-check
sandbox.BANNON_IMAGES = { get: slot => (LOGO_PATHS[slot] ? { slot, path: LOGO_PATHS[slot] } : null) };
check('logoSlots resolves real paths when the registry is present',
  BS.list().every(s => { const l = BS.logoSlots(s.id);
    return l.registry === true && Object.keys(l.slots).every(k => l.paths[k] === LOGO_PATHS[l.slots[k]]); }));
check('NWC logo path resolves to the registry file',
  BS.logoSlots('bannon_nwc').paths.logo === 'assets/images/shows/nwc/logo.png');
delete sandbox.BANNON_IMAGES;
// kill switch
BS.setEnabled(false);
const k = BS.seed();
check('kill switch stops seeding', k.seeded.length === 0 && k.skipped.length === 7);
BS.setEnabled(true);

if (OUT) {
  fs.mkdirSync(OUT, { recursive: true });
  Object.keys(profiles).forEach(id => {
    fs.writeFileSync(path.join(OUT, id.replace(/^bannon_/, '') + '.showprofile'), profiles[id] + '\r\n');
  });
  console.log('wrote 7 .showprofile files to ' + OUT);
}
console.log(`\n${pass} passed, ${fail} failed`);
process.exit(fail ? 1 : 0);
