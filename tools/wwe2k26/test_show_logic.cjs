#!/usr/bin/env node
// test_show_logic.cjs — offline logic tests for the arena-show lane. Runs all three
// bricks (2K19 arena, 2K26 create-a-arena, 2K26 create-a-show) in a mocked DOM/engine
// and asserts the composition + show logic WITHOUT a browser:
//   * K26 -> 2K19 GLB mapping (35 of 37 profiles mapped; JCW + GM Construct stay procedural)
//   * .showprofile write/parse round-trip (all fields exact, incl. powerRankings;
//     18-field pre-v1.1 files still parse)
//   * power rankings (rankOf / rankedPool weighting / syncRankings / pickByRank)
//   * card generation (match count, main event last, no duplicate pairings)
//   * show save/load/delete + compat entry for the React ShowCreator (bannon_show_v1)
//   * arena options list (37 K26 + 4 2K19 + built-ins)
//   node tools/test_show_logic.cjs   (run from the arena-show workdir)
const fs = require('fs');
const vm = require('vm');
const path = require('path');

function extractJS(file) {
  const t = fs.readFileSync(file, 'utf8');
  const m = t.match(/<script>([\s\S]*)<\/script>/);
  if (!m) throw new Error('no <script> in ' + file);
  return m[1];
}
function makeEl(tag) {
  const e = { tagName: (tag || 'div').toUpperCase(), style: {}, children: [],
    appendChild(c) { this.children.push(c); return c; },
    setAttribute() {}, addEventListener() {}, remove() {},
    querySelectorAll() { return []; }, classList: { add() {}, remove() {} } };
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
    head: makeEl('head'), getElementById: () => null, querySelectorAll: () => [] },
  navigator: {},
};
sandbox.window = sandbox;
sandbox.globalThis = sandbox;
vm.createContext(sandbox);
// engine globals the bricks read at load time
sandbox.ARENA_PRESETS = { BUC: { name: 'BUC' }, BANNON: { name: 'Bannon' } };
sandbox.PROMO_VIBES = {};
sandbox.ARENA_PRESET = 'BUC';
sandbox.setArenaPreset = function (n) { sandbox.ARENA_PRESET = n; };
sandbox.buildArena = function () {};
sandbox.ROSTER_ALL = function () {
  return ['BANNON', 'VIPER', 'STICK_UP', 'GOLEM', 'MAIME', 'FINXSSE']
    .map(n => ({ name: n, label: n }));
};
sandbox.BANNON_JUKEBOX = { DEFAULT_TRACKS: [
  { id: 'bannon_theme', name: 'BANNON Theme' }, { id: 'dx', name: 'DX' } ] };
const uniState = { titles: { 'JPCW World Championship': 'BANNON' },
  fighters: { BANNON: {}, VIPER: {}, STICK_UP: {}, GOLEM: {}, MAIME: {}, FINXSSE: {} } };
sandbox.BANNON_UNIVERSE = { get: () => uniState, save: () => {},
  simMatch: (u, m) => ({ winner: m.a, loser: m.b, title: m.title || null }),
  playMatch: () => {} };

function brickPath(name) {
  // workdir layout: brick/<name> one level up; repo layout: bricks/<name> beside this test
  const cands = [path.join(__dirname, '..', 'brick', name),
                 path.join(__dirname, 'bricks', name)];
  for (const c of cands) if (fs.existsSync(c)) return c;
  throw new Error('brick not found: ' + name);
}
for (const f of ['BANNON_ARENA_2K.html', 'BANNON_CREATE_ARENA_2K26.html',
  'BANNON_CREATE_SHOW_2K26.html']) {
  vm.runInContext(extractJS(brickPath(f)), sandbox, { filename: f });
}

let pass = 0, fail = 0;
function check(name, cond, extra) {
  if (cond) { pass++; console.log('PASS', name); }
  else { fail++; console.log('FAIL', name, extra || ''); }
}
const S = sandbox.window.BANNON_CREATE_SHOW_2K26;
const CA = sandbox.window.BANNON_CREATE_ARENA_2K26;
const A2K = sandbox.window.BANNON_ARENA_2K;
check('show brick present', !!S);
check('arena bricks present', !!CA && !!A2K);
check('37 profiles loaded', CA.PROFILES.length === 37, 'got ' + CA.PROFILES.length);
// mapping: 35 of 37 (JCW MAIN EVENT + GM CONSTRUCT unmapped)
check('mapped 35 K26 arenas', S.mappedCount() === 35, 'got ' + S.mappedCount());
check('RAW 2026 MSG -> RAW set', S.mapping.K26_RAW_2026_MSG === 'RAW');
check('SMACKDOWN 2026 MSG -> SD set', S.mapping.K26_SMACKDOWN_2026_MSG === 'SD');
check('WRESTLEMANIA 3 -> WM set', S.mapping.K26_WRESTLEMANIA_3 === 'WM');
check('ELIMINATION CHAMBER 2026 -> WM set (PPV)', S.mapping.K26_ELIMINATION_CHAMBER_2026 === 'WM');
check('RAW 93 (NXT template) -> NXT set', S.mapping.K26_RAW_93 === 'NXT');
check('JCW LUNACY unmapped', !S.mapping.K26_JCW_LUNACY);
check('GM CONSTRUCT unmapped', !S.mapping.K26_GM_CONSTRUCT);
check('2K19 PRESETS got the K26 keys', !!A2K.PRESETS.K26_RAW_2026_MSG &&
  A2K.PRESETS.K26_RAW_2026_MSG.glbs.join() === 'arstadium00029,arfloor00062');
check('WM42 night -> WM set glbs (28-char slug)', A2K.PRESETS.K26_WRESTLEMANIA_42_SATURDAY_NIG &&
  A2K.PRESETS.K26_WRESTLEMANIA_42_SATURDAY_NIG.glbs.length === 3);
const allKeys = CA.PROFILES.map(r => 'K26_' + CA.rowObj(r).name.toUpperCase().replace(/[^A-Z0-9]+/g, '_').replace(/^_+|_+$/g, '').slice(0, 28));
check('no slug collisions across 37 profiles', new Set(allKeys).size === 37);
// arena options: 37 K26 profiles + 2 hex presets + 4 2K19 + 2 built-ins
const opts = S.arenaOptions();
check('arena options: 37 K26 + 2 hex = 39', opts['WWE 2K26'].length === 39, 'got ' + opts['WWE 2K26'].length);
check('arena options include hex presets', opts['WWE 2K26'].some(o => o.key === 'FACE_CLUB_6') &&
  opts['WWE 2K26'].some(o => o.key === 'SIXSIDED_BANNON'));
check('arena options: 4 2K19', opts['WWE 2K19'].length === 4, 'got ' + opts['WWE 2K19'].length);
check('arena options: 2 Bannon', opts.BANNON.length === 2, 'got ' + opts.BANNON.length);
// .showprofile round-trip
const show = S.blankShow();
show.name = 'FRIDAY NIGHT BANNON'; show.brand = 'RAW'; show.day = 'FRIDAY';
show.arenaKey = 'K26_RAW_2026_MSG'; show.themeSong = 'dx'; show.slogan = 'Where kings fight';
show.color1 = '#e31837'; show.color2 = '#111111'; show.graphics = 'RAW';
show.gm = 'BANNON'; show.participants = ['BANNON', 'VIPER', 'STICK_UP', 'GOLEM'];
show.matchCount = 3;
show.card = [
  { type: 'Singles', a: 'BANNON', b: 'VIPER', title: '', main: false },
  { type: 'Tag Team', a: 'STICK_UP', b: 'GOLEM', title: '', main: false },
  { type: 'Singles', a: 'BANNON', b: 'GOLEM', title: 'JPCW World Championship', main: true },
];
show.titles = [{ name: 'JPCW World Championship', champion: 'BANNON' }];
show.mitb = 'VIPER';
show.divisions = { 'JPCW World Championship': ['BANNON', 'GOLEM'] };
show.matchTable = { Singles: 5, 'Tag Team': 0, Cage: 4 };
show.powerRankings = ['GOLEM', 'BANNON', 'VIPER', 'STICK_UP'];
const csv = S.writeShowProfile(show);
check('showprofile magic + terminator', csv.indexOf('ShowProfileStart,1,') === 0 && csv.endsWith(';'));
check('showprofile field count 19', csv.replace(/;$/, '').split(',').length === 19,
  'got ' + csv.replace(/;$/, '').split(',').length);
const back = S.parseShowProfile(csv);
check('round-trip name', back.name === show.name);
check('round-trip brand/day/arena', back.brand === 'RAW' && back.day === 'FRIDAY' && back.arenaKey === 'K26_RAW_2026_MSG');
check('round-trip theme/slogan/colors', back.themeSong === 'dx' && back.slogan === 'Where kings fight' && back.color1 === '#e31837');
check('round-trip gm + participants', back.gm === 'BANNON' && back.participants.join() === show.participants.join());
check('round-trip card (3, main last)', back.card.length === 3 && back.card[2].main === true &&
  back.card[2].title === 'JPCW World Championship');
check('round-trip titles + mitb', back.titles.length === 1 && back.titles[0].champion === 'BANNON' && back.mitb === 'VIPER');
check('round-trip divisions', (back.divisions['JPCW World Championship'] || []).join() === 'BANNON,GOLEM');
check('round-trip matchTable', back.matchTable.Singles === 5 && back.matchTable.Cage === 4);
check('round-trip powerRankings', back.powerRankings.join() === 'GOLEM,BANNON,VIPER,STICK_UP');
// 18-field pre-v1.1 files still parse — rankings default to participant order
const csv18 = csv.replace(/;$/, '').split(',').slice(0, 18).join(',') + ';';
const back18 = S.parseShowProfile(csv18);
check('18-field legacy file parses, rankings default to participants',
  back18.name === 'FRIDAY NIGHT BANNON' && back18.powerRankings.join() === 'BANNON,VIPER,STICK_UP,GOLEM');
let bad = false;
try { S.parseShowProfile('Nope,1,2;'); } catch (e) { bad = true; }
check('parse rejects bad magic', bad);
// card generation
const g = S.blankShow();
g.participants = ['BANNON', 'VIPER', 'STICK_UP', 'GOLEM', 'MAIME', 'FINXSSE'];
g.matchCount = 5; g.titles = [{ name: 'JPCW World Championship', champion: 'BANNON' }];
const card = S.generateCard(g);
check('generated 5 matches', card.length === 5, 'got ' + card.length);
check('main event is last', card[card.length - 1].main === true && card.slice(0, -1).every(m => !m.main));
check('main event has the title', card[card.length - 1].title === 'JPCW World Championship');
const pairs = card.map(m => [m.a, m.b].sort().join('|'));
check('no duplicate pairings', new Set(pairs).size === pairs.length);
check('no self-matches', card.every(m => m.a !== m.b));
// power rankings
const rk = S.blankShow();
rk.participants = ['BANNON', 'VIPER', 'STICK_UP', 'GOLEM', 'MAIME', 'FINXSSE'];
rk.powerRankings = ['GOLEM', 'VIPER', 'BANNON', 'STICK_UP', 'MAIME', 'FINXSSE'];
check('rankOf is 1-based, 0 when unranked', S.rankOf(rk, 'GOLEM') === 1 && S.rankOf(rk, 'BANNON') === 3 && S.rankOf(rk, 'NOBODY') === 0);
const wpool = S.rankedPool(rk);
const cnt = n => wpool.filter(x => x === n).length;
check('rankedPool weights top 3 (4x/3x/2x)', cnt('GOLEM') === 4 && cnt('VIPER') === 3 && cnt('BANNON') === 2 && cnt('FINXSSE') === 1,
  'GOLEM x' + cnt('GOLEM') + ' VIPER x' + cnt('VIPER') + ' BANNON x' + cnt('BANNON'));
rk.participants = ['BANNON', 'VIPER', 'GOLEM', 'NEWGUY'];
check('syncRankings drops removed, appends new', S.syncRankings(rk).join() === 'GOLEM,VIPER,BANNON,NEWGUY');
const realRandom = Math.random;
Math.random = () => 0.6;
check('pickByRank favors the higher rank', S.pickByRank(rk, 'GOLEM', 'NEWGUY') === 'GOLEM' &&
  S.pickByRank(rk, 'NEWGUY', 'GOLEM') === 'GOLEM');
Math.random = realRandom;
// save/load/delete + compat
S.saveShow(show);
check('saved show loads back', S.loadShows()[show.id] && S.loadShows()[show.id].name === 'FRIDAY NIGHT BANNON');
const compat = JSON.parse(store.bannon_show_v1 || '[]');
check('compat bannon_show_v1 entry written', compat.some(x => x.id === '2k26-' + show.id && x.name === 'FRIDAY NIGHT BANNON'));
S.deleteShow(show.id);
check('delete removes show + compat', !S.loadShows()[show.id] &&
  !JSON.parse(store.bannon_show_v1 || '[]').some(x => x.id === '2k26-' + show.id));
// titles + tracks + roster sources
check('title list has built-ins + universe', S.titleList().indexOf('BANNON Underground Championship') >= 0 &&
  S.titleList().indexOf('JPCW World Championship') >= 0);
check('track list from jukebox', S.trackList().length === 2 && S.trackList()[0].id === 'bannon_theme');
check('roster from ROSTER_ALL', S.rosterNames().length === 6);
// sim show (mock universe simMatch always picks a)
const simmed = S.simShow(g);
check('sim show returns results', simmed.length === 5 && simmed.every(r => r.winner && r.loser));
// status
const st = S.status();
check('status reports mapping + bricks', st.mapped2K19 === 35 && st.arenaBrick && st.arena2KBrick && st.roster === 6);

console.log(`\n${pass} passed, ${fail} failed`);
process.exit(fail ? 1 : 0);
