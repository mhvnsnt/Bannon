#!/usr/bin/env node
/* Headless harness for BANNON_SHOW_MODE_WIRING (show-mode wiring lane).
 *
 *   node test_show_mode_wiring.cjs
 *
 * What it does, in order:
 *   1. node --check the brick's <script> (extracted to a temp file).
 *   2. node --check + py_compile the append scripts / deploy files.
 *   3. Loads the brick in a node:vm sandbox with stubbed window/fetch/
 *      localStorage and the REAL Tier 0 fixture JSONs (copied from
 *      muse/web-upgrade 2026-11-23), then asserts:
 *        - embedded counts (7 shows, 17 brands, 29 PLEs, 167 actions,
 *          33 match types, 15 win conditions, 16 rules, 5 env, 11 minigames,
 *          30 MyGM tables, 13 drills, 99 belts, 12 logo groups)
 *        - loadTier0() validates the real fixtures (all counts match)
 *        - loadTier0() with a 404ing fetch REFUSES (status MISSING, no
 *          invented values) and with a tampered count REFUSES
 *        - every refuse accessor returns status MISSING (team names, belt
 *          names, config->type mapping, Showcase subject, MyRISE chapters,
 *          tournament flow, jukebox list, Island quest stories, MyGM dramas,
 *          GhostWriter tables)
 *        - Wizard/Draft/Watch builders work on embedded data only; Draft
 *          enforces max 8; Wizard rejects unknown shows/PLEs and bad months
 *        - runShow/simShow refuse without BANNON_UNIVERSE, and report via
 *          it when present (stubbed)
 *        - no WWE branding leaks into Bannon show names
 *        - BUC logo slots are 20011/20111/20211 (rebrand file §4.1)
 *   4. Verifies the patched append scripts' markers are substrings of their
 *      own brick files (the guard that would have caught the 2026-11-22
 *      marker bug) using the fixture brick headers on disk.
 *
 * Exit 0 = all green. Any failure prints the check name and exits 1.
 * No network, no repo checkout, no browser needed.
 */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');
const { execFileSync } = require('child_process');

const DIR = __dirname;
const FIX = path.join(DIR, 'fixtures');
let pass = 0, fail = 0;
const failures = [];
function check(name, cond, extra) {
  if (cond) { pass++; console.log('  ok  ' + name); }
  else { fail++; failures.push(name); console.log('FAIL  ' + name + (extra ? ' — ' + extra : '')); }
}
function eq(a, b) { return JSON.stringify(a) === JSON.stringify(b); }

// ---------------------------------------------------------------- 1. extract + node --check the brick script
const brickHtml = fs.readFileSync(path.join(DIR, 'BANNON_SHOW_MODE_WIRING.html'), 'utf8');
const m = brickHtml.match(/<script>([\s\S]*)<\/script>/);
if (!m) { console.log('FAIL  brick has no <script> block'); process.exit(1); }
const brickJs = m[1];
const tmpJs = path.join(DIR, '.brick-script.tmp.js');
fs.writeFileSync(tmpJs, brickJs);
try {
  execFileSync('node', ['--check', tmpJs], { stdio: 'pipe' });
  check('brick script: node --check clean', true);
} catch (e) { check('brick script: node --check clean', false, String(e.message).slice(0, 200)); }

// ---------------------------------------------------------------- 2. syntax-check the scripts
for (const f of ['append_bricks.py', 'append_bricks_modes.py', 'append_bricks_creation.py',
                 'append_bricks_showmode.py', 'build_deploy_tree.py']) {
  try {
    execFileSync('python3', ['-m', 'py_compile', path.join(DIR, f)], { stdio: 'pipe' });
    check('py_compile ' + f, true);
  } catch (e) { check('py_compile ' + f, false, String(e.message).slice(0, 160)); }
}
try {
  execFileSync('node', ['--check', path.join(DIR, 'bundle_apk_assets.cjs')], { stdio: 'pipe' });
  check('node --check bundle_apk_assets.cjs', true);
} catch (e) { check('node --check bundle_apk_assets.cjs', false, String(e.message).slice(0, 160)); }

// ---------------------------------------------------------------- 3. vm-load the brick
function loadBrick(sandboxExtra) {
  const errors = [];
  const sandbox = {
    console: { error: (msg) => errors.push(String(msg)), warn: () => {}, log: () => {} },
    Promise, JSON, Object, Array, Math, Error, setTimeout,
    window: {},
  };
  Object.assign(sandbox, sandboxExtra || {});
  sandbox.window = sandbox.window || {};
  vm.createContext(sandbox);
  vm.runInContext(brickJs, sandbox, { filename: 'BANNON_SHOW_MODE_WIRING.html' });
  const api = sandbox.window.BANNON_SHOW_MODE_WIRING;
  return { api, errors, sandbox };
}
function stubFetchFromFixtures(map) {
  // map: url -> fixture filename (or null for 404)
  return (url) => {
    const file = map[url];
    if (!file) {
      return Promise.resolve({ ok: false, status: 404, json: () => Promise.reject(new Error('404 ' + url)) });
    }
    const data = JSON.parse(fs.readFileSync(path.join(FIX, file), 'utf8'));
    return Promise.resolve({ ok: true, status: 200, json: () => Promise.resolve(data) });
  };
}
const TIER0_MAP = {
  'assets/modes/wwe2k26-universe-data.json': 'wwe2k26-universe-data.json',
  'assets/modes/wwe2k26-mygm-stars.json': 'wwe2k26-mygm-stars.json',
  'assets/matchtypes/wwe2k26-match-creator-tables.json': 'wwe2k26-match-creator-tables.json',
  'assets/creation/wwe2k26-tier0-teams.json': 'wwe2k26-tier0-teams.json',
  'assets/data/wwe2k26-tier23-tables.json': 'wwe2k26-tier23-tables.json',
};

async function main() {
  const { api, errors } = loadBrick();
  check('brick registers window.BANNON_SHOW_MODE_WIRING', !!api);
  if (!api) { console.log('cannot continue without the API'); process.exit(1); }
  check('version is 1.0.0-draft', api.version === '1.0.0-draft');

  // ---- embedded counts
  check('7 Bannon weekly shows', api.shows.length === 7);
  check('17 brands', api.brands.length === 17);
  check('29 PLE calendar names (2K26 structure)', api.pleCalendar2k26.length === 29);
  check('PLE 0 is Custom PLE, 8 is WrestleMania, 28 is King of the Ring',
    api.pleCalendar2k26[0] === 'Custom PLE' && api.pleCalendar2k26[8] === 'WrestleMania' &&
    api.pleCalendar2k26[28] === 'King of the Ring');
  check('167 Universe actions', api.universeActions.length === 167);
  check('Universe action 1 is UNI_Action_0001_Disrespect',
    api.universeActions[1] === 'UNI_Action_0001_Disrespect');
  check('33 match types', api.matchTypes.length === 33);
  check('match type ids include singles/tag_2v2/royal_rumble/hiac/mitb_ladder',
    ['singles', 'tag_2v2', 'royal_rumble', 'hiac', 'mitb_ladder'].every(
      (id) => api.matchTypes.some((t) => t.id === id)));
  check('steel_cage win conditions are climb/force/pin',
    eq(api.matchTypes.find((t) => t.id === 'steel_cage').win_conditions,
       ['ClimbOutOfTheCage', 'ForceOutOfTheCage', 'PinSubmission']));
  check('15 win conditions, first CatchOnFire',
    api.winConditions.length === 15 && api.winConditions[0] === 'CatchOnFire');
  check('16 rule settings incl. EntranceInterval + TimeLimit',
    api.ruleSettings.length === 16 && api.ruleSettings.includes('EntranceInterval') &&
    api.ruleSettings.includes('TimeLimit'));
  check('5 env settings incl. HIACType + SteelCageType',
    api.envSettings.length === 5 && api.envSettings.includes('HIACType'));
  check('11 minigames incl. pin/ladder/cage_escape/hotspot',
    api.minigames.length === 11 && api.minigames.includes('pin') &&
    api.minigames.includes('hotspot'));
  check('30 MyGM tables', api.mygmTables.length === 30);
  check('13 PC drills incl. PC_IQuit + PC_Weapons',
    api.performanceCenterDrills.length === 13 &&
    api.performanceCenterDrills.includes('PC_IQuit'));
  check('99 championship belts, 96 with geometry',
    api.championshipBelts.length === 99 &&
    api.championshipBelts.filter((b) => b[1]).length === 96);
  check('12 logo groups', api.championshipLogoGroups.length === 12);
  check('5 Island reward superstars incl. 1465 Bobby Newton',
    api.islandRewardSuperstars.length === 5 &&
    api.islandRewardSuperstars[0][0] === 1465 &&
    api.islandRewardSuperstars[0][1] === 'Bobby Newton');
  check('3 Island factions, leaders Cody/Rhea/Punk',
    api.islandFactions2k26.map((f) => f.leader).join('|') === 'Cody Rhodes|Rhea Ripley|CM Punk');
  check('prestige tiers Recruit->Disruptor->Blueprint->Legend',
    eq(api.prestigeTiers, ['Recruit', 'Disruptor', 'Blueprint', 'Legend']));

  // ---- Bannon canon integrity
  const badWwe = api.shows.filter((s) => /WWE|2K26|Raw|SmackDown/i.test(s.name));
  check('no WWE branding in the 7 Bannon show names', badWwe.length === 0);
  const buc = api.shows.find((s) => s.id === 'buc_sunday');
  check('BUC logo slots 20011/20111/20211 (rebrand §4.1)',
    buc.logos.logo === 20011 && buc.logos.apron === 20111 && buc.logos.tron === 20211);
  check('two Mondays + two Wednesdays is canon, not a mistake',
    api.shows.filter((s) => s.day === 'Monday').length === 2 &&
    api.shows.filter((s) => s.day === 'Wednesday').length === 2);
  check('10 brands have no weekly show yet (owner decision, not guessed)',
    api.brands.filter((b) => !b.show).length === 10);
  check('LUCHA six-sided is owner-confirmed; OCTAGON/SHINOBI ring mappings are proposals',
    api.brands.find((b) => b.key === 'LUCHA').ringConfirmed === true &&
    api.brands.find((b) => b.key === 'OCTAGON').proposal === true);

  // ---- loadTier0 with real fixtures: all counts validate
  const res = await api.loadTier0(stubFetchFromFixtures(TIER0_MAP));
  check('loadTier0() with real fixtures: ok', res.ok === true, JSON.stringify(res.errors));
  check('loadTier0() leaves zero errors', res.errors.length === 0);
  check('tier0 state loaded', api.tier0.loaded === true);
  check('universe shows decoded: 29 with names',
    api.tier0.data.universe.shows.length === 29 &&
    api.tier0.data.universe.shows[8][1] === 'WrestleMania');
  check('mygm stars decoded: 479, first is The Rock',
    api.tier0.data.mygmStars.stars.length === 479 &&
    api.tier0.data.mygmStars.stars[0][2] === 'The Rock');
  check('mygm star phrases: 63, first sdb id 1172164990',
    api.tier0.data.mygmStars.star_phrases.length === 63 &&
    api.tier0.data.mygmStars.star_phrases[0][2] === 1172164990);
  check('match configs: 156 raw masks',
    api.tier0.data.matchCreator.configs.length === 156 &&
    eq(api.tier0.data.matchCreator.configs[0], [24576, 0, 4]));
  check('teams: 40, first team has charIds 801/802',
    api.tier0.data.teams.teams.length === 40 &&
    api.tier0.data.teams.teams[0][1][0][0] === 801);
  check('tag finishers: 31', api.tier0.data.tier23.tag_finishers.length === 31);

  // ---- match config accessors (raw only, mapping refused)
  const cfg = api.matchCreatorConfig(0);
  check('matchCreatorConfig(0) returns raw masks, no type',
    !api.isMissing(cfg) && eq(cfg.masks, [24576, 0, 4]));
  const slots = api.enabledSlots(14);
  check('enabledSlots(14) returns slot indices only',
    !api.isMissing(slots) && Array.isArray(slots.winSlots) && slots.winSlots.length === 15);
  check('matchTypeForConfig refuses (GameTypeData.jsfb missing)',
    api.isMissing(api.matchTypeForConfig(14)));
  check('matchCreatorConfig(999) refuses out of range',
    api.isMissing(api.matchCreatorConfig(999)));

  // ---- team lookup by members works; names refuse
  const team = api.teamByMembers(801, 802);
  check('teamByMembers(801,802) finds team 0 by charIds',
    !api.isMissing(team) && team.index === 0);
  check('team name is refused (hash join open)',
    api.isMissing(team.name) || api.isMissing(api.teamName(0)));
  check('teamByMembers(1,2) refuses (no such team)',
    api.isMissing(api.teamByMembers(1, 2)));

  // ---- every other refuse accessor
  check('beltName refuses (hash join open)', api.isMissing(api.beltName(100)));
  check('showcaseSubject refuses (owner decision)', api.isMissing(api.showcaseSubject()));
  check('myriseChapter refuses (unextracted)', api.isMissing(api.myriseChapter(3)));
  check('tournamentFlow refuses', api.isMissing(api.tournamentFlow()));
  check('jukeboxTracks refuses (MusicList missing)', api.isMissing(api.jukeboxTracks()));
  check('islandQuestStory refuses (NO SOURCE)', api.isMissing(api.islandQuestStory('101A')));
  check('mygmDrama refuses (358 KB table)', api.isMissing(api.mygmDrama(1)));
  check('ghostWriterTable refuses (22 files missing)', api.isMissing(api.ghostWriterTable('Locations')));
  check('showProfile for unknown show refuses', api.isMissing(api.showProfile('nope')));
  check('starPhraseText refuses without the SDB brick',
    api.isMissing(api.starPhraseText(1172164990)));

  // ---- SDB-backed lookup works when the brick is present (stubbed)
  const sdbSandbox = loadBrick({
    window: { BANNON_SDB2K26: { get: (id) => (id === 1172164990 ? 'Finally The Rock has come back to your phone.' : null) } },
  });
  // NOTE: loadBrick replaces window wholesale, so re-register the API's root
  // lookup via the same sandbox: the brick reads root.BANNON_SDB2K26 at call time.
  check('starPhraseText resolves via BANNON_SDB2K26 when present',
    sdbSandbox.api.starPhraseText(1172164990) === 'Finally The Rock has come back to your phone.');
  check('starPhraseText refuses unknown SDB id even with the brick present',
    sdbSandbox.api.isMissing(sdbSandbox.api.starPhraseText(1)));

  // ---- Wizard / Draft / Watch (Bannon-original, embedded data only)
  const wiz = api.universeWizard({ shows: ['nwc_monday', 'buc_sunday'], ples: ['WrestleMania', 'Life in Limbo'], startMonth: 0 });
  check('universeWizard accepts Bannon shows + 2K26 PLE + book event',
    !api.isMissing(wiz) && wiz.shows.length === 2 && wiz.ples.length === 2);
  check('universeWizard rejects unknown show', api.isMissing(api.universeWizard({ shows: ['raw'], startMonth: 0 })));
  check('universeWizard rejects invented PLE', api.isMissing(api.universeWizard({ ples: ['MegaBash 99'], startMonth: 0 })));
  check('universeWizard rejects missing start month', api.isMissing(api.universeWizard({})));
  let draftOk = true;
  for (let i = 0; i < 8; i++) {
    const d = api.draftMove(100 + i, 'nwc_monday', 'buc_sunday');
    if (api.isMissing(d)) draftOk = false;
  }
  check('draft allows 8 moves (max per playthrough)', draftOk);
  check('draft refuses the 9th move', api.isMissing(api.draftMove(999, 'nwc_monday', 'buc_sunday')));
  check('draft refuses unknown show', api.isMissing(api.draftMove(100, 'raw', 'buc_sunday')));
  check('watchShow refuses without BANNON_UNIVERSE', api.isMissing(api.watchShow('buc_sunday')));
  check('runShow refuses without BANNON_UNIVERSE', api.isMissing(api.runShow('buc_sunday')));
  check('simShow refuses without BANNON_UNIVERSE', api.isMissing(api.simShow('buc_sunday')));

  // ---- run/sim/watch via stubbed BANNON_UNIVERSE
  const eng = loadBrick({
    window: { BANNON_UNIVERSE: { playMatch: () => ({}), simMatch: () => ({}), applyResult: () => ({}) } },
  });
  check('runShow reports via BANNON_UNIVERSE.playMatch when present',
    !eng.api.isMissing(eng.api.runShow('buc_sunday')));
  check('simShow reports via simMatch+applyResult when present',
    !eng.api.isMissing(eng.api.simShow('buc_sunday')));
  check('watchShow reports watch-sim-only when present',
    !eng.api.isMissing(eng.api.watchShow('buc_sunday')));

  // ---- status summary
  const st = api.status();
  check('status(): wizard/draft/watch READY, ghostWriter MISSING',
    st.systems.universeWizard === 'READY' && st.systems.ghostWriter === 'MISSING');
  check('status(): matchTypes READY after loadTier0', st.systems.matchTypes === 'READY');
  check('status() lists 11 refused items', st.refused.length === 11);

  // ---- loadTier0 REFUSES on 404 and on tampered counts (fresh sandboxes)
  const bad404 = loadBrick();
  const r404 = await bad404.api.loadTier0(stubFetchFromFixtures({}));
  check('loadTier0() with all-404 fetch: not ok, 10 errors (5 fetch + 5 validation)',
    r404.ok === false && r404.errors.length === 10 &&
    r404.errors.some((e) => /404/.test(e)) &&
    r404.errors.some((e) => /not loaded/.test(e)));
  check('loadTier0() 404: tier0.loaded stays false', bad404.api.tier0.loaded === false);
  check('loadTier0() 404: showProfile participants refuse (no fallback data)',
    bad404.api.isMissing(bad404.api.showProfile('buc_sunday').sections.participants));
  const tampered = loadBrick();
  const tamperedFetch = stubFetchFromFixtures(TIER0_MAP);
  const origFetch = tamperedFetch;
  const tamperedMap = Object.assign({}, TIER0_MAP);
  const tamperedFetchFn = (url) => {
    if (url === 'assets/modes/wwe2k26-mygm-stars.json') {
      const data = JSON.parse(fs.readFileSync(path.join(FIX, 'wwe2k26-mygm-stars.json'), 'utf8'));
      data.stars = data.stars.slice(0, 100); // tampered: 100 instead of 479
      return Promise.resolve({ ok: true, status: 200, json: () => Promise.resolve(data) });
    }
    return origFetch(url);
  };
  const rTampered = await tampered.api.loadTier0(tamperedFetchFn);
  check('loadTier0() with tampered star count (100 vs 479): not ok',
    rTampered.ok === false && rTampered.errors.some((e) => /mygm stars/.test(e)));

  // ---- 4. append-script marker guard: every marker is a substring of its own brick
  // (uses the real brick headers fetched from muse/web-upgrade, saved under /tmp/bsmw)
  const markerChecks = [
    ['append_bricks.py', 'brick_TIER0.src', '<!-- BANNON_2K26_TIER0'],
    ['append_bricks.py', 'brick_BANNON_2K26_MODES.src', '<!-- BANNON · 2K26 MODES'],
    ['append_bricks.py', 'brick_BANNON_2K26_MATCHTYPES.src', '<!-- BANNON · 2K26 MATCH TYPES'],
    ['append_bricks.py', 'brick_BANNON_2K26_CREATION_EXT.src', '<!-- BANNON · 2K26 CREATION SUITE EXTENDED'],
    ['append_bricks.py', 'brick_BANNON_2K26_ENTRANCE.src', '<!-- BANNON · 2K26 ENTRANCE'],
    ['append_bricks.py', 'brick_BANNON_2K26_CHAMPIONSHIPS.src', '<!-- BANNON · 2K26 CHAMPIONSHIPS'],
    ['append_bricks_creation.py', 'brick_BANNON_2K26_CREATION.src', '<!-- BANNON · 2K26 CREATION —'],
  ];
  // Fixtures: real brick headers. /tmp/bsmw is ephemeral (wiped by the
  // 2026-11-23 service restart); fixtures-bsmw/ is the durable copy.
  const bsmw = fs.existsSync('/tmp/bsmw') ? '/tmp/bsmw' : path.join(DIR, 'fixtures-bsmw');
  for (const [script, fixtureFile, marker] of markerChecks) {
    const p = path.join(bsmw, fixtureFile);
    if (!fs.existsSync(p)) { check('marker guard ' + fixtureFile + ' (fixture present)', false, 'fixture missing'); continue; }
    const text = fs.readFileSync(p, 'utf8');
    check('marker guard: ' + marker + ' is inside ' + fixtureFile, text.includes(marker));
  }
  // The CREATION marker must NOT false-positive on the CREATION_EXT header.
  const extText = fs.readFileSync(path.join(bsmw, 'brick_BANNON_2K26_CREATION_EXT.src'), 'utf8');
  check('CREATION marker does NOT match the CREATION_EXT header (prefix-collision fix)',
    !extText.includes('<!-- BANNON · 2K26 CREATION —'));
  check('OLD filename markers match NOTHING (the bug, proven on real headers)',
    !['<!-- BANNON · 2K26_MODES', '<!-- BANNON · 2K26_MATCHTYPES', '<!-- BANNON · 2K26_CREATION_EXT']
      .some((old) => {
        const all = ['brick_BANNON_2K26_MODES.src', 'brick_BANNON_2K26_MATCHTYPES.src',
                     'brick_BANNON_2K26_CREATION_EXT.src', 'brick_BANNON_2K26_ENTRANCE.src',
                     'brick_BANNON_2K26_CHAMPIONSHIPS.src']
          .map((f) => fs.readFileSync(path.join(bsmw, f), 'utf8')).join('\n');
        return all.includes(old);
      }));

  // ---- 5. deploy-list patches contain the required dirs in BOTH files
  const web = fs.readFileSync(path.join(DIR, 'build_deploy_tree.py'), 'utf8');
  const apk = fs.readFileSync(path.join(DIR, 'bundle_apk_assets.cjs'), 'utf8');
  const requiredDirs = [
    'assets/moves/2k26/clips-animit', 'assets/reference/wwe2k26/glb/arena',
    'assets/reference/wwe2k26/arenas', 'assets/reference/wwe2k19/glb/arenas',
    'assets/reference/wwe2k19/textures', 'assets/data/godwithin', 'assets/creation',
    'assets/matchtypes', 'assets/modes', 'assets/shows', 'assets/data/wwe2k26-sdb',
    'assets/props/2k26', 'assets/reference/wwe2k26/glb/props',
  ];
  for (const d of requiredDirs) {
    check('deploy patch (web WHOLE_DIRS): ' + d, web.includes("'" + d + "'") || web.includes('"' + d + '"'));
    check('deploy patch (apk list): ' + d, apk.includes("'" + d + "'"));
  }

  // ---- 6. hidden-assets fragment is a fragment (no DOCTYPE/html wrapper)
  const frag = fs.readFileSync(path.join(DIR, 'BANNON_HIDDEN_ASSETS.html'), 'utf8');
  check('hidden-assets fragment starts with the BANNON comment, no DOCTYPE',
    frag.startsWith('<!-- BANNON · HIDDEN ASSETS') && !frag.includes('<!DOCTYPE'));
  check('hidden-assets fragment keeps the draft loader verbatim',
    frag.includes('BANNON_HIDDEN_ASSETS') && frag.includes('glbDir'));

  fs.unlinkSync(tmpJs);
  console.log('\n' + pass + ' passed, ' + fail + ' failed' + (fail ? ' — ' + failures.join('; ') : ''));
  process.exit(fail ? 1 : 0);
}

main().catch((e) => { console.error(e); process.exit(1); });
