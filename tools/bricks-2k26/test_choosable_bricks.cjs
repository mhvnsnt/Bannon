#!/usr/bin/env node
/* Headless harness for the Bannon 2K26 choosable bricks (choosable wiring lane).
 *
 *   node test_choosable_bricks.cjs
 *
 * What it does, in order:
 *   1. node --check the 3 brick <script> blocks (extracted to .tmp/).
 *   2. py_compile append_bricks_choosable.py + build_deploy_tree.py;
 *      node --check bundle_apk_assets.cjs.
 *   3. vm-loads all 3 bricks with stubbed window/fetch and the REAL fixture
 *      JSONs (copied from the repo-verified Tier 0 files), then asserts:
 *        - 28 systems, audit scores (1x2, 16x1, 11x0), listedBefore 452,
 *          choosableNow 1877, 22 choosable systems, 4 refused, 2 counts-only
 *        - every embedded count (33 match types, 15 win, 16 rules, 5 env,
 *          11 minigames, 99 belts, 12 logo groups, 29 PLEs, 167 actions,
 *          30 MyGM tables, 13 drills, 11 promos, 40 teams, 31 tag finishers,
 *          53 arenas, 11 created shows, 819 props, 35 moves / 137 files,
 *          714,104 strings, 25 community entries)
 *        - Bannon-first ordering (first show option is Bannon; all 29 WWE
 *          PLE names present as source '2K26' extras — kept, never deleted)
 *        - loadTier0() validates the real fixtures; 404 refuses; tampered
 *          count refuses; draft pool 479 after load, max-8 rule noted
 *        - every refuse accessor returns status MISSING (team/belt/star
 *          names, config->type, MyRISE chapters, Showcase subject, Island
 *          quest stories, 2K26 jukebox list, GhostWriter contents, MyStats,
 *          Director, hide/culling, tutorials, undecoded move assignment,
 *          per-clip / per-model lookups)
 *        - loadEntrance() validates a synthetic entrance object built to the
 *          repo-verified counts (631/606/2,080 — the JSON itself is NOT in
 *          workspace fixtures, so the shape is synthetic and labelled so);
 *          404 and tampered counts refuse
 *        - loadPropsRegistry() validates the real 819-prop fixture; 404 refuses
 *   4. Marker discipline (the 2026-11-22 bug class): every marker in the
 *      unified append script is a substring of its own brick file; the OLD
 *      underscore marker matches NOTHING live; 'ENTRANCE v2' matches nothing
 *      (the earlier patched script would have double-appended ENTRANCE);
 *      the bare CREATION marker IS a prefix of the EXT header (skip-forever)
 *      while the em-dash marker is not.
 *   5. Deploy-list parity: the 13 show-mode dirs + the 3 new choosable dirs
 *      are in BOTH build_deploy_tree.py WHOLE_DIRS and bundle_apk_assets.cjs.
 *   6. Append simulation on a fake live-like engine (6 live markers):
 *      --check reports already-has x6 + WOULD append x13 per engine;
 *      real run appends 13 per engine, every new marker exactly x1, live
 *      markers still x1; second run appends nothing; the moveset-creator
 *      fragment (19th brick, converted 2026-11-23 from the standalone doc)
 *      appends with its marker x1 — the standalone doc is still refused
 *      wherever it is used as a brick (see §7).
 *   7. Fragment shape: all 3 new bricks + wiring + hidden + ring are
 *      fragments (no DOCTYPE/<html>/<body> outside comments); the real
 *      moveset-creator file IS a standalone doc. The converted moveset
 *      fragment (BANNON_MOVESET_CREATOR.html, this dir) is a fragment too
 *      and vm-loads clean in an engine-like DOM (no page elements) with
 *      the finisher slot empty and undecoded moves refused.
 *
 * Exit 0 = all green. No network, no repo checkout, no browser needed.
 * Temp files live under .tmp/ and are removed at the end.
 */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');
const { execFileSync, spawnSync } = require('child_process');

const DIR = __dirname;
const FIX = path.join(DIR, 'fixtures');
const TMP = path.join(DIR, '.tmp');
fs.mkdirSync(TMP, { recursive: true });
let pass = 0, fail = 0;
const failures = [];
function check(name, cond, extra) {
  if (cond) { pass++; console.log('  ok  ' + name); }
  else { fail++; failures.push(name); console.log('FAIL  ' + name + (extra ? ' — ' + extra : '')); }
}
function eq(a, b) { return JSON.stringify(a) === JSON.stringify(b); }
function loadJson(name) { return JSON.parse(fs.readFileSync(path.join(FIX, name), 'utf8')); }
function extractScript(htmlFile) {
  const html = fs.readFileSync(htmlFile, 'utf8');
  const m = html.match(/<script>([\s\S]*)<\/script>/);
  if (!m) throw new Error('no <script> block in ' + htmlFile);
  return m[1];
}

// ---------------------------------------------------------------- 1. node --check bricks
const BRICKS = ['BANNON_CHOOSABLE_2K26.html', 'BANNON_CHOOSABLE_CREATION.html', 'BANNON_CHOOSABLE_CATALOGS.html'];
const brickJs = {};
for (const f of BRICKS) {
  try {
    const js = extractScript(path.join(DIR, f));
    brickJs[f] = js;
    const tmp = path.join(TMP, f + '.js');
    fs.writeFileSync(tmp, js);
    execFileSync('node', ['--check', tmp], { stdio: 'pipe' });
    check('node --check ' + f, true);
  } catch (e) { check('node --check ' + f, false, String(e.message).slice(0, 200)); }
}
// 19th brick: the converted moveset-creator fragment (not one of the 3
// choosable bricks — it has its own vm-load check in §7, in an isolated
// sandbox, because its top-level MOVES/SLOTS names must not collide with
// the shared §3 sandbox).
try {
  const js = extractScript(path.join(DIR, 'BANNON_MOVESET_CREATOR.html'));
  const tmp = path.join(TMP, 'BANNON_MOVESET_CREATOR.html.js');
  fs.writeFileSync(tmp, js);
  execFileSync('node', ['--check', tmp], { stdio: 'pipe' });
  check('node --check BANNON_MOVESET_CREATOR.html (fragment)', true);
} catch (e) { check('node --check BANNON_MOVESET_CREATOR.html (fragment)', false, String(e.message).slice(0, 200)); }

// ---------------------------------------------------------------- 2. syntax-check scripts
for (const f of ['append_bricks_choosable.py', 'build_deploy_tree.py']) {
  try {
    execFileSync('python3', ['-m', 'py_compile', path.join(DIR, f)], { stdio: 'pipe' });
    check('py_compile ' + f, true);
  } catch (e) { check('py_compile ' + f, false, String(e.message).slice(0, 160)); }
}
try {
  execFileSync('node', ['--check', path.join(DIR, 'bundle_apk_assets.cjs')], { stdio: 'pipe' });
  check('node --check bundle_apk_assets.cjs', true);
} catch (e) { check('node --check bundle_apk_assets.cjs', false, String(e.message).slice(0, 160)); }

// ---------------------------------------------------------------- 3. vm-load bricks
const errors = [];
const fixtures = {
  'assets/modes/wwe2k26-universe-data.json': loadJson('wwe2k26-universe-data.json'),
  'assets/modes/wwe2k26-mygm-stars.json': loadJson('wwe2k26-mygm-stars.json'),
  'assets/matchtypes/wwe2k26-match-creator-tables.json': loadJson('wwe2k26-match-creator-tables.json'),
  'assets/creation/wwe2k26-tier0-teams.json': loadJson('wwe2k26-tier0-teams.json'),
  'assets/data/wwe2k26-tier23-tables.json': loadJson('wwe2k26-tier23-tables.json'),
  'BANNON_HIDDEN_PROPS_REGISTRY.json': loadJson('BANNON_HIDDEN_PROPS_REGISTRY.json'),
};
function stubFetch(map) {
  return function (url) {
    if (Object.prototype.hasOwnProperty.call(map, url)) {
      const data = map[url];
      return Promise.resolve({ ok: true, status: 200, json: () => Promise.resolve(data) });
    }
    return Promise.resolve({ ok: false, status: 404, json: () => Promise.resolve({}) });
  };
}
const sandbox = {
  window: {},
  console: { error: (msg) => errors.push(String(msg)), warn: () => {}, log: () => {} },
  fetch: stubFetch(fixtures),
};
vm.createContext(sandbox);
try {
  vm.runInContext(brickJs['BANNON_CHOOSABLE_2K26.html'], sandbox);
  vm.runInContext(brickJs['BANNON_CHOOSABLE_CREATION.html'], sandbox);
  vm.runInContext(brickJs['BANNON_CHOOSABLE_CATALOGS.html'], sandbox);
  check('vm-load all 3 bricks', true);
} catch (e) { check('vm-load all 3 bricks', false, String(e.message).slice(0, 300)); }
const C = sandbox.window.BANNON_CHOOSABLE_2K26;
const CR = sandbox.window.BANNON_CHOOSABLE_CREATION;
const K = sandbox.window.BANNON_CHOOSABLE_CATALOGS;
check('main brick API present', !!C);
check('creation brick API present', !!CR);
check('catalogs brick API present', !!K);
if (!C || !CR || !K) { console.log(fail + ' failed, ' + pass + ' passed'); process.exit(1); }

// ---------------------------------------------------------------- 3a. systems + counts
check('28 systems', C.systems.length === 28, 'got ' + C.systems.length);
check('audit scores: 1x2, 16x1, 11x0',
  C.systems.filter(s => s.scoreBefore === 2).length === 1 &&
  C.systems.filter(s => s.scoreBefore === 1).length === 16 &&
  C.systems.filter(s => s.scoreBefore === 0).length === 11);
const st = C.status();
check('listedBefore total 452', st.listedBefore === 452, 'got ' + st.listedBefore);
check('choosableNow total 1877', st.choosableNow === 1877, 'got ' + st.choosableNow);
check('22 choosable systems', st.choosableSystems === 22, 'got ' + st.choosableSystems);
check('4 refused systems', eq(st.refusedSystems, ['mystats', 'director', 'hide_culling', 'tutorials']), JSON.stringify(st.refusedSystems));
check('2 counts-only systems', eq(st.countsOnlySystems, ['cutscene_engine', 'highlight_reel']), JSON.stringify(st.countsOnlySystems));
check('per-system choosableNow matches list lengths',
  C.showOptions().length === 54 && C.universeOptions().length === 196 &&
  C.wizardOptions().length === 36 && C.watchShowOptions().length === 7 &&
  C.promoOptions().length === 11 && C.mygmOptions().length === 45 &&
  C.myriseOptions().length === 52 && C.storyOptions().length === 56 &&
  C.myfactionOptions().length === 1 && C.tournamentOptions().length === 17 &&
  C.islandOptions().length === 20 && C.pcOptions().length === 13 &&
  C.ghostWriterOptions().length === 11 && C.jukeboxOptions().length === 16 &&
  C.championshipOptions().length === 112 && C.matchTypeOptions().length === 80 &&
  C.stableOptions().length === 71 && C.postEffectOptions().length === 6 &&
  C.onlineOptions().length === 9 && C.stringOptions().length === 18,
  'show=' + C.showOptions().length + ' universe=' + C.universeOptions().length +
  ' match=' + C.matchTypeOptions().length + ' champ=' + C.championshipOptions().length +
  ' stable=' + C.stableOptions().length);

// ---------------------------------------------------------------- 3b. Bannon-first + WWE kept
const shows = C.showOptions();
check('first show option is Bannon', shows[0].source === 'Bannon', shows[0].id);
check('all 29 WWE PLE names present as 2K26 extras',
  shows.filter(o => o.source === '2K26').length === 29 &&
  shows.some(o => o.label === 'WrestleMania' && o.source === '2K26') &&
  shows.some(o => o.label === 'Royal Rumble' && o.source === '2K26'));
check('no WWE name promoted above Bannon (Bannon block first)',
  shows.slice(0, 25).every(o => o.source === 'Bannon'));
check('7 Bannon weekly shows', C.shows.length === 7 && C.brands.length === 17);
check('match types: 33 named, singles first', C.matchTypeOptions().filter(o => o.kind === 'match-type').length === 33);
check('belts: 99 id-only, names refused',
  C.championshipOptions().filter(o => o.kind === 'belt').length === 99 &&
  C.beltName(100).status === 'MISSING');
check('logo groups: 12', C.championshipOptions().filter(o => o.kind === 'logo-group').length === 12);

// ---------------------------------------------------------------- 3c. creation + catalogs counts
check('8 creators listed', eq(CR.listCreators(), ['wrestler', 'arena', 'show', 'moveset', 'finisher', 'entrance', 'championship', 'mitb']));
const mv = CR.movesetCreator();
check('moveset creator: 35 moves, 137 files, 0 decoded',
  mv.moveCount === 35 && mv.clipFiles === 137 && mv.decoded === 0 &&
  eq(mv.slots, { finisher: 1, signature: 2, regular: 4 }));
check('moveset creator: 11 finisher moves', CR.finisherCreator().finisherMoves.length === 11);
check('moveset creator: 31 tag finishers', CR.finisherCreator().tagFinishers.length === 31);
check('arena creator: 53 arenas, 37 profiles, 88 propsets, 16 jsons',
  CR.arenaCreator().arenas.length === 53 && CR.arenaCreator().profiles === 37 &&
  CR.arenaCreator().propsets === 88 && CR.arenaCreator().arenaJsons === 16);
check('arena creator: 4 ring types, steps default 2x3',
  CR.arenaCreator().ringTypes.length === 4 && CR.arenaCreator().stepsDefault.staircases === 2 &&
  CR.arenaCreator().stepsDefault.treadsEach === 3);
check('entrance creator: expected 631/606/2080/304/302',
  eq(CR.entranceExpected, { entranceSets: 631, victory: 606, hashRegistry: 2080, motionRows: 304, trons: 302 }));
check('championship creator: 99 belts, 96 geometry, 243 cacd',
  CR.championshipCreator().belts === 99 && CR.championshipCreator().beltsWithGeometry === 96 &&
  CR.championshipCreator().cacd === 243);
check('MITB creator: mitb_ladder + 2 state machines + 2 data files',
  CR.mitbCreator().matchType === 'mitb_ladder' && CR.mitbCreator().stateMachines.length === 2 &&
  CR.mitbCreator().dataFiles === 2);
const clips = K.clipCatalog();
check('clip census: 11,372 rows (8312+707+2353)',
  clips.censusRows === 11372 && clips.censusBreakdown.motionArea === 8312 &&
  clips.censusBreakdown.caeAdvanced === 707 && clips.censusBreakdown.reversals === 2353);
check('clips: 169 decoded, 97 landed, 150 baked, 1 live (chop 4662)',
  clips.animItFullDecoded === 169 && clips.landedJsons === 97 && clips.bakedClips === 150 &&
  clips.liveInMatch.length === 1 && clips.liveInMatch[0].clip === 4662);
check('models: 17 ring-kit GLBs, 7 ring GLBs, 59 wired',
  K.modelCatalog().ringKitGlbs === 17 && K.modelCatalog().ringGlbs === 7 &&
  K.modelCatalog().wiredModels === 59);
check('arenas catalog: 53 options, 37 profiles, 88 propsets',
  K.arenaCatalog().options.length === 53 && K.arenaCatalog().profiles2K26 === 37 &&
  K.arenaCatalog().propsets === 88);
const props = K.propCatalog();
check('props: 819 total, 19 creator-known embedded',
  props.total === 819 && props.embeddedKnown.length === 19);
check('props categories sum to 819',
  Object.values(props.categories).reduce((a, b) => a + b, 0) === 819);
check('props byStatus: 19 known + 800 hidden',
  props.byStatus.creator_known === 19 && props.byStatus.hidden === 800);
check('images: 73 logo slots, 17 brands, 701 est belt logos',
  K.imageCatalog().logoSlots === 73 && K.imageCatalog().brands === 17 &&
  K.imageCatalog().estBeltLogos === 701 && K.imageCatalog().apronCanvas === '1024x256');
check('strings: 714,104 strings, 12 files, ENG 8,548,195 B',
  K.stringCatalog().strings === 714104 && K.stringCatalog().files === 12 &&
  K.stringCatalog().engBytes === 8548195 && K.stringCatalog().orionDbs === 6);
check('community: 25 on-disk entries, Bannon-first sort stable',
  K.communityCatalog().length === 25 &&
  K.communityCatalog().some(c => c.id === 'rev-arenas-free-pack-1'));
check('community: dead og-chamber download refused',
  K.communityDownload('og-chamber-fixed').status === 'MISSING');
check('community: unknown download refused',
  K.communityDownload('no-such-pack').status === 'MISSING');
check('7 catalogs listed',
  eq(K.listCatalogs(), ['clips', 'models', 'arenas', 'props', 'images', 'strings', 'community']));

// ---------------------------------------------------------------- 3d. refuse contract (sync)
const refuseCases = [
  ['team name', () => C.teamName(0)],
  ['belt name', () => C.beltName(100)],
  ['config->type mapping', () => C.matchTypeForConfig(0)],
  ['MyRISE chapter', () => C.myriseChapter('ch1')],
  ['Showcase subject', () => C.showcaseSubject('punk')],
  ['Island quest story', () => C.islandQuestStory('Story_101A')],
  ['2K26 jukebox list', () => C.jukeboxTracks2K()],
  ['GhostWriter unknown table', () => C.ghostWriterTable('Nope')],
  ['GhostWriter known table (contents)', () => C.ghostWriterTable('Locations')],
  ['tournament flow', () => C.tournamentFlow('x')],
  ['MyStats', () => C.refusedSystems()[0]],
  ['Director', () => C.refusedSystems()[1]],
  ['hide/culling', () => C.refusedSystems()[2]],
  ['tutorials', () => C.refusedSystems()[3]],
  ['assign undecoded move', () => CR.assignMove('cx-02', 'regular')],
  ['assign unknown move', () => CR.assignMove('nope', 'regular')],
  ['clip by id', () => K.clipById(4662)],
  ['model by charId', () => K.modelByCharId(801)],
  ['string lookup without SDB brick', () => C.stringLookup('hello')],
  ['wrestler charId audit', () => CR.wrestlerCreator().charIdAudit],
  ['wrestler part names', () => CR.wrestlerCreator().partNames],
  ['championship belt names', () => CR.championshipCreator().names],
  ['finisher dive gap', () => CR.finisherCreator().diveGap],
  ['full 819-prop list (until runtime load)', () => K.propCatalog().fullList],
  ['draft pool before loadTier0', () => C.draftPool()],
  ['mygm stars before loadTier0', () => C.mygmStars()],
  ['match config before loadTier0', () => C.matchCreatorConfig(0)],
];
for (const [name, fn] of refuseCases) {
  let r;
  try { r = fn(); } catch (e) { r = null; }
  check('refuse: ' + name, r && r.status === 'MISSING', r ? JSON.stringify(r).slice(0, 120) : 'threw');
}
check('wizard rejects unknown show', C.universeWizard({ shows: ['raw_monday'] }).status === 'MISSING');
check('wizard rejects bad month', C.universeWizard({ shows: [], month: 13 }).status === 'MISSING');
check('wizard accepts 7 shows', C.universeWizard({ shows: C.shows.map(s => s.id) }).status === 'OK');
check('draft rejects non-numeric star', C.draftMove('The Rock', 'a', 'b').status === 'MISSING');

// ---------------------------------------------------------------- 3e. async: loadTier0 / loadEntrance / loadPropsRegistry
(async () => {
  const r1 = await C.loadTier0(stubFetch(fixtures));
  check('loadTier0 real fixtures: ok', r1.ok === true, JSON.stringify(r1.errors));
  check('loadTier0: tier0.loaded true', C.tier0.loaded === true);
  check('draft pool after load: 479 entries', Array.isArray(C.draftPool()) && C.draftPool().length === 479);
  check('draft pool entries are charId-only (names refused)',
    C.draftPool()[0].starId === 100 && C.draftPool()[0].name === null);
  check('mygm stars after load: 479', C.mygmStars().length === 479);
  check('mygm phrases after load: 63', C.mygmPhrases().length === 63);
  check('match config 0 after load: ok', C.matchCreatorConfig(0).status === 'OK');
  check('match config 156 after load: refused', C.matchCreatorConfig(156).status === 'MISSING');
  check('draftMove known star after load: ok', C.draftMove(100, 'nwc_monday', 'jpcw_friday').status === 'OK');
  check('draftMove unknown star after load: refused', C.draftMove(999999, 'a', 'b').status === 'MISSING');

  const r404 = await C.loadTier0(() => Promise.resolve({ ok: false, status: 404, json: () => Promise.resolve({}) }));
  check('loadTier0 404 fetch: refuses', r404.ok === false && r404.errors.length > 0);
  const tampered = JSON.parse(JSON.stringify(fixtures));
  tampered['assets/modes/wwe2k26-mygm-stars.json'].stars = tampered['assets/modes/wwe2k26-mygm-stars.json'].stars.slice(0, 478);
  const rTam = await C.loadTier0(stubFetch(tampered));
  check('loadTier0 tampered count (478 stars): refuses', rTam.ok === false);

  // Entrance: synthetic object built to the repo-verified counts ONLY
  // (the real JSON is not in workspace fixtures; shape is entrance_sets /
  // victory / hash_registry arrays, per DATA_MANIFEST.md).
  const synthEntrance = {
    entrance_sets: new Array(631).fill(0),
    victory: new Array(606).fill(0),
    hash_registry: new Array(2080).fill(0),
  };
  const e1 = await CR.loadEntrance(() => Promise.resolve({ ok: true, status: 200, json: () => Promise.resolve(synthEntrance) }));
  check('loadEntrance synthetic counts (631/606/2080): ok', e1.ok === true, JSON.stringify(e1.errors));
  check('entrance creator loaded after load', CR.entranceCreator().loaded === true);
  const e404 = await CR.loadEntrance(() => Promise.resolve({ ok: false, status: 404, json: () => Promise.resolve({}) }));
  check('loadEntrance 404: refuses', e404.ok === false);
  const synthBad = { entrance_sets: new Array(630).fill(0), victory: new Array(606).fill(0), hash_registry: new Array(2080).fill(0) };
  const eTam = await CR.loadEntrance(() => Promise.resolve({ ok: true, status: 200, json: () => Promise.resolve(synthBad) }));
  check('loadEntrance tampered (630 sets): refuses', eTam.ok === false);

  const p1 = await K.loadPropsRegistry(stubFetch(fixtures));
  check('loadPropsRegistry real fixture (819): ok', p1.ok === true, JSON.stringify(p1.errors));
  const p404 = await K.loadPropsRegistry(() => Promise.resolve({ ok: false, status: 404, json: () => Promise.resolve({}) }));
  check('loadPropsRegistry 404: refuses', p404.ok === false);

  finish();
})().catch((e) => { console.log('FAIL  async section threw — ' + String(e && e.stack || e).slice(0, 300)); fail++; finish(); });

function finish() {
  // ---------------------------------------------------------------- 4. marker discipline
  const appendPy = fs.readFileSync(path.join(DIR, 'append_bricks_choosable.py'), 'utf8');
  const markerOf = (file) => {
    const m = appendPy.match(new RegExp('"' + file.replace(/\./g, '\\.') + '": "([^"]+)"'));
    return m ? m[1] : null;
  };
  const wsBrick = (rel) => fs.readFileSync(path.join(DIR, '..', rel), 'utf8');
  const markerCases = [
    ['BANNON_CHOOSABLE_2K26.html', 'BANNON_CHOOSABLE_2K26.html'],
    ['BANNON_CHOOSABLE_CREATION.html', 'BANNON_CHOOSABLE_CREATION.html'],
    ['BANNON_CHOOSABLE_CATALOGS.html', 'BANNON_CHOOSABLE_CATALOGS.html'],
    ['BANNON_SHOW_MODE_WIRING.html', '../bannon-show-mode-wiring/BANNON_SHOW_MODE_WIRING.html'],
    ['BANNON_HIDDEN_ASSETS.html', '../bannon-show-mode-wiring/BANNON_HIDDEN_ASSETS.html'],
    ['BANNON_RING_NSIDED.html', '../bannon-land-all/tools/rings/BANNON_RING_NSIDED.html'],
  ];
  for (const [file, rel] of markerCases) {
    const marker = markerOf(file);
    const text = rel.startsWith('../') ? wsBrick(rel.slice(3)) : fs.readFileSync(path.join(DIR, rel), 'utf8');
    check('marker for ' + file + ' is a substring of its brick', !!marker && text.includes(marker), 'marker=' + marker);
  }
  // Live-marker facts (marker-fix lane, verified against the real live engine):
  const liveEngine = [
    '<!-- BANNON · 2K26 MODES', '<!-- BANNON · 2K26 ENTRANCE — WWE 2K26 Create-An-Entrance data + editor (2026-11-20, ...)',
    '<!-- BANNON · 2K26 CHAMPIONSHIPS', '<!-- BANNON · 2K26 MATCH TYPES',
    '<!-- BANNON · 2K26 CREATION SUITE EXTENDED', '<!-- BANNON · 2K26 SDB STRINGS',
  ].join('\n');
  check('old underscore marker matches NOTHING live', !liveEngine.includes('<!-- BANNON · 2K26_MODES'));
  check('ENTRANCE v2 marker matches NOTHING live (would double-append)',
    !liveEngine.includes('<!-- BANNON · 2K26 ENTRANCE v2'));
  check('unified script uses bare ENTRANCE marker (no v2)',
    markerOf('BANNON_2K26_ENTRANCE.html') === '<!-- BANNON · 2K26 ENTRANCE');
  check('bare CREATION marker IS a prefix of the EXT header (skip-forever setup)',
    '<!-- BANNON · 2K26 CREATION SUITE EXTENDED'.startsWith('<!-- BANNON · 2K26 CREATION'));
  check('unified script uses em-dash CREATION marker',
    markerOf('BANNON_2K26_CREATION.html') === '<!-- BANNON · 2K26 CREATION —');
  check('em-dash CREATION marker does NOT match the EXT header',
    !'<!-- BANNON · 2K26 CREATION SUITE EXTENDED'.includes('<!-- BANNON · 2K26 CREATION —'));

  // ---------------------------------------------------------------- 5. deploy-list parity
  const deployPy = fs.readFileSync(path.join(DIR, 'build_deploy_tree.py'), 'utf8');
  const apkJs = fs.readFileSync(path.join(DIR, 'bundle_apk_assets.cjs'), 'utf8');
  const showModeDirs = ['assets/moves/2k26/clips-animit', 'assets/reference/wwe2k26/glb/arena',
    'assets/reference/wwe2k26/arenas', 'assets/reference/wwe2k19/glb/arenas',
    'assets/reference/wwe2k19/textures', 'assets/data/godwithin', 'assets/creation',
    'assets/matchtypes', 'assets/modes', 'assets/shows', 'assets/data/wwe2k26-sdb',
    'assets/props/2k26', 'assets/reference/wwe2k26/glb/props'];
  const newDirs = ['assets/moves/2k26', 'assets/images', 'assets/portraits'];
  for (const d of showModeDirs) {
    check('deploy parity (show-mode): ' + d, deployPy.includes(d) && apkJs.includes(d));
  }
  for (const d of newDirs) {
    check('deploy parity (choosable): ' + d, deployPy.includes(d) && apkJs.includes(d));
  }

  // ---------------------------------------------------------------- 6. append simulation
  runAppendSimulation();
  // ---------------------------------------------------------------- 7. fragment shape
  const stripComments = (t) => t.replace(/<!--[\s\S]*?-->/g, '');
  for (const f of BRICKS) {
    const text = fs.readFileSync(path.join(DIR, f), 'utf8');
    const body = stripComments(text);
    check('fragment shape: ' + f, !/<!DOCTYPE|<html[\s>]|<body[\s>]/i.test(body));
  }
  const wiringText = wsBrick('bannon-show-mode-wiring/BANNON_SHOW_MODE_WIRING.html');
  check('fragment shape: show-mode wiring brick', !/<!DOCTYPE|<html[\s>]|<body[\s>]/i.test(stripComments(wiringText)));
  const movesetText = wsBrick('bannon-land-all/tools/moveset-creator/BANNON_MOVESET_CREATOR.html');
  check('standalone guard: real moveset creator IS a standalone doc',
    /<!DOCTYPE/i.test(movesetText) && /<html[\s>]/i.test(movesetText));
  // The converted fragment (this dir): fragment shape + engine-safe load.
  // The standalone doc's script THROWS in an engine-like DOM (its tail does
  // document.getElementById('packFilter').onchange = ... on elements that
  // do not exist there); the fragment must load clean with no page elements.
  const fragText = fs.readFileSync(path.join(DIR, 'BANNON_MOVESET_CREATOR.html'), 'utf8');
  check('fragment shape: moveset creator fragment',
    !/<!DOCTYPE|<html[\s>]|<body[\s>]/i.test(stripComments(fragText)));
  check('fragment marker: moveset creator marker is in the fragment',
    fragText.includes('BANNON_MOVESET_CREATOR — moveset-creator wiring'));
  try {
    const fragJs = extractScript(path.join(DIR, 'BANNON_MOVESET_CREATOR.html'));
    const fragWindow = { fetch: () => Promise.reject(new Error('404')) };
    const fragSandbox = { window: fragWindow, document: { getElementById: () => null }, console };
    fragWindow.window = fragWindow;
    vm.createContext(fragSandbox);
    vm.runInContext(fragJs, fragSandbox);
    const M = fragWindow.BANNON_MOVESET_CREATOR;
    const undecoded = M.MOVES.find((m) => !m.decoded);
    check('fragment vm-load: engine-like DOM, no page elements, loads clean',
      !!M && M.MOVES.length === 35);
    check('fragment vm-load: finisher slot starts EMPTY (never a generic)',
      M.SLOTS.find((s) => s.id === 'finisher').moveId === null);
    check('fragment vm-load: undecoded move assignment refuses',
      M.assignMove('finisher', undecoded.id).ok === false);
  } catch (e) { check('fragment vm-load: moveset creator fragment', false, String(e.message).slice(0, 200)); }

  // ---------------------------------------------------------------- done
  try { fs.rmSync(TMP, { recursive: true, force: true }); } catch (e) {}
  console.log('\n' + pass + ' passed, ' + fail + ' failed' + (fail ? ' — FAILURES: ' + failures.join('; ') : ''));
  process.exit(fail ? 1 : 0);
}

function runAppendSimulation() {
  const simDir = path.join(TMP, 'fakerepo');
  const bricksDir = path.join(simDir, 'tools', 'bricks-2k26');
  fs.mkdirSync(bricksDir, { recursive: true });
  // Real bricks staged from this lane + prior lanes.
  const real = {
    'BANNON_CHOOSABLE_2K26.html': path.join(DIR, 'BANNON_CHOOSABLE_2K26.html'),
    'BANNON_CHOOSABLE_CREATION.html': path.join(DIR, 'BANNON_CHOOSABLE_CREATION.html'),
    'BANNON_CHOOSABLE_CATALOGS.html': path.join(DIR, 'BANNON_CHOOSABLE_CATALOGS.html'),
    'BANNON_SHOW_MODE_WIRING.html': path.join(DIR, '..', 'bannon-show-mode-wiring', 'BANNON_SHOW_MODE_WIRING.html'),
    'BANNON_HIDDEN_ASSETS.html': path.join(DIR, '..', 'bannon-show-mode-wiring', 'BANNON_HIDDEN_ASSETS.html'),
    'BANNON_RING_NSIDED.html': path.join(DIR, '..', 'bannon-land-all', 'tools', 'rings', 'BANNON_RING_NSIDED.html'),
    'BANNON_MOVESET_CREATOR.html': path.join(DIR, 'BANNON_MOVESET_CREATOR.html'),
  };
  for (const [name, src] of Object.entries(real)) {
    fs.copyFileSync(src, path.join(bricksDir, name));
  }
  // Minimal fake bricks for the 10 bricks not in the workspace (marker-only,
  // labelled fake — the guard only checks the marker substring).
  const fakeFirstLines = {
    'BANNON_2K26_TIER0.html': '<!-- BANNON_2K26_TIER0 v1.0.0 -->\n<script>window.BANNON_2K26_TIER0 = {};</script>\n',
    'BANNON_SDB2K26.html': '<!-- BANNON · 2K26 SDB STRINGS -->\n<script>window.BANNON_SDB2K26 = {};</script>\n',
    'BANNON_2K26_ENTRANCE.html': '<!-- BANNON · 2K26 ENTRANCE — fake -->\n<script>window.BANNON_2K26_ENTRANCE = {};</script>\n',
    'BANNON_2K26_CHAMPIONSHIPS.html': '<!-- BANNON · 2K26 CHAMPIONSHIPS -->\n<script>window.BANNON_2K26_CHAMPIONSHIPS = {};</script>\n',
    'BANNON_2K26_MATCHTYPES.html': '<!-- BANNON · 2K26 MATCH TYPES -->\n<script>window.BANNON_2K26_MATCHTYPES = {};</script>\n',
    'BANNON_2K26_CREATION_EXT.html': '<!-- BANNON · 2K26 CREATION SUITE EXTENDED -->\n<script>window.BANNON_2K26_CREATION_EXT = {};</script>\n',
    'BANNON_2K26_MODES.html': '<!-- BANNON · 2K26 MODES -->\n<script>window.BANNON_2K26_MODES = {};</script>\n',
    'BANNON_2K26_RENAMES.html': '<!-- BANNON · 2K26 RENAMES -->\n<script>window.BANNON_2K26_RENAMES = {};</script>\n',
    'BANNON_2K26_MODE_SCREENS.html': '<!-- BANNON · 2K26 MODE SCREENS -->\n<script>window.BANNON_2K26_MODE_SCREENS = {};</script>\n',
    'BANNON_2K26_SETTINGS.html': '<!-- BANNON · 2K26 SETTINGS -->\n<script>window.BANNON_2K26_SETTINGS = {};</script>\n',
    'BANNON_2K26_HUDS.html': '<!-- BANNON · 2K26 HUDS -->\n<script>window.BANNON_2K26_HUDS = {};</script>\n',
    'BANNON_2K26_CREATION.html': '<!-- BANNON · 2K26 CREATION — fake -->\n<script>window.BANNON_2K26_CREATION = {};</script>\n',
  };
  for (const [name, text] of Object.entries(fakeFirstLines)) {
    fs.writeFileSync(path.join(bricksDir, name), text);
  }
  // Fake live-like engine: the 6 live markers, exact live headers.
  const liveHeaders = [
    '<!-- BANNON · 2K26 ENTRANCE — WWE 2K26 Create-An-Entrance data + editor (2026-11-20, ...)',
    '<!-- BANNON · 2K26 CHAMPIONSHIPS',
    '<!-- BANNON · 2K26 MATCH TYPES',
    '<!-- BANNON · 2K26 CREATION SUITE EXTENDED',
    '<!-- BANNON · 2K26 MODES',
    '<!-- BANNON · 2K26 SDB STRINGS',
  ];
  const engineText = '<html><body>ENGINE\n' + liveHeaders.join('\n') + '\n</body></html>\n';
  for (const eng of ['BANNON_v150.html', 'BANNON_v150.src.html']) {
    fs.writeFileSync(path.join(simDir, eng), engineText);
  }
  const count = (text, sub) => text.split(sub).length - 1;
  function runAppend(args) {
    return spawnSync('python3', [path.join(DIR, 'append_bricks_choosable.py')].concat(args),
      { cwd: simDir, encoding: 'utf8' });
  }
  const chk = runAppend(['--check']);
  check('append --check exits 0', chk.status === 0, (chk.stderr || '').slice(0, 200));
  check('append --check: already-has x6 per engine',
    (chk.stdout.match(/already has/g) || []).length === 12, chk.stdout.slice(0, 300));
  check('append --check: WOULD append x13 per engine (TIER0+modes4+creation+wiring+hidden+ring+choosable3+moveset)',
    (chk.stdout.match(/WOULD append/g) || []).length === 26, chk.stdout.slice(0, 300));
  check('append --check: WOULD append CREATION despite EXT header',
    chk.stdout.includes('WOULD append tools/bricks-2k26/BANNON_2K26_CREATION.html'));
  check('append --check: moveset creator WOULD append (fragment, not standalone)',
    chk.stdout.includes('WOULD append tools/bricks-2k26/BANNON_MOVESET_CREATOR.html'));
  check('append --check wrote nothing',
    fs.readFileSync(path.join(simDir, 'BANNON_v150.html'), 'utf8') === engineText);
  const run1 = runAppend([]);
  check('append real run exits 0', run1.status === 0, (run1.stderr || '').slice(0, 200));
  const after1 = fs.readFileSync(path.join(simDir, 'BANNON_v150.html'), 'utf8');
  const newMarkers = ['<!-- BANNON_2K26_TIER0', '<!-- BANNON · 2K26 RENAMES',
    '<!-- BANNON · 2K26 MODE SCREENS', '<!-- BANNON · 2K26 SETTINGS', '<!-- BANNON · 2K26 HUDS',
    '<!-- BANNON · 2K26 CREATION —', '<!-- BANNON · SHOW MODE WIRING',
    '<!-- BANNON · HIDDEN ASSETS', 'BANNON_RING_NSIDED — six-sided and eight-sided ring GLBs',
    '<!-- BANNON · CHOOSABLE 2K26', '<!-- BANNON · CHOOSABLE CREATION',
    '<!-- BANNON · CHOOSABLE CATALOGS', 'BANNON_MOVESET_CREATOR — moveset-creator wiring'];
  check('real run: each of 13 new markers exactly x1',
    newMarkers.every(m => count(after1, m) === 1),
    newMarkers.filter(m => count(after1, m) !== 1).join(', '));
  check('real run: live markers still exactly x1',
    liveHeaders.every(m => count(after1, m) === 1));
  check('real run: moveset-creator marker x1 (fragment appended)',
    count(after1, 'BANNON_MOVESET_CREATOR — moveset-creator wiring') === 1);
  const run2 = runAppend([]);
  check('second run appends nothing (idempotent)', run2.status === 0 &&
    (run2.stdout.match(/no changes/g) || []).length === 2, run2.stdout.slice(0, 300));
  const after2 = fs.readFileSync(path.join(simDir, 'BANNON_v150.html'), 'utf8');
  check('second run left engine byte-identical', after2 === after1);
}
