// Logic test for the 4 2K26-boltin-modes bricks (stream 5). Runs each brick's
// JS in a Node VM sandbox with stubbed engine surfaces (window/document/
// localStorage + the real base-brick method names found in BANNON_v150.html)
// and asserts status() counts + key behaviours. Follows PR #174's
// tools/2k26-everything-sweep/test_bricks.cjs pattern.
// Run: node tools/2k26-boltin-modes/test_bricks.cjs
const fs = require('fs');
const vm = require('vm');
const path = require('path');

const REPO_ROOT = path.dirname(path.dirname(__dirname));
const BRICKDIR = path.join(REPO_ROOT, 'tools/bricks-2k26');
let failures = 0;
function check(name, cond, extra) {
  console.log((cond ? '  PASS ' : '  FAIL ') + name + (extra !== undefined ? ' — ' + extra : ''));
  if (!cond) failures++;
}

function makeSandbox() {
  const store = {};
  const elements = [];
  function mkClassList() {
    const set = new Set();
    return {
      add: (c) => set.add(c), remove: (c) => set.delete(c),
      toggle: (c, force) => { if (force === undefined) { set.has(c) ? set.delete(c) : set.add(c); } else if (force) set.add(c); else set.delete(c); },
      contains: (c) => set.has(c),
      forEach: (fn) => Array.from(set).forEach(fn),
    };
  }
  function mkEl(tag) {
    const attrs = {};
    const el = {
      tagName: tag, id: '', style: {}, children: [], innerHTML: '',
      value: '', textContent: '', classList: mkClassList(),
      setAttribute: (k, v) => { attrs[k] = String(v); },
      getAttribute: (k) => (k in attrs ? attrs[k] : null),
      removeAttribute: (k) => { delete attrs[k]; },
      addEventListener: () => {}, removeEventListener: () => {},
      appendChild: function (c) { this.children.push(c); if (!elements.includes(c)) elements.push(c); return c; },
      querySelector: () => mkEl('div'),
      querySelectorAll: () => [],
      click: function () { this.__clicked = true; },
      __clicked: false,
    };
    elements.push(el);
    return el;
  }
  const documentStub = {
    readyState: 'complete',
    createElement: mkEl,
    getElementById: (id) => elements.find(e => e.id === id) || null,
    querySelector: () => null,
    querySelectorAll: () => [],
    addEventListener: () => {},
    body: { appendChild: (el) => { if (!elements.includes(el)) elements.push(el); } },
    createTreeWalker: () => ({ nextNode: () => null, currentNode: null }),
  };
  const uniState = {
    week: 12, promos: ['AWE', 'JPCW', 'NWC'],
    fighters: {
      'Perk Spangled': { name: 'Perk Spangled', wins: 8, losses: 2, momentum: 70, allegiance: 'face', promo: 'AWE', age: 28, peak: 30, title: null, injuries: [] },
      'Stone Core': { name: 'Stone Core', wins: 6, losses: 4, momentum: 55, allegiance: 'heel', promo: 'AWE', age: 31, peak: 29, title: 'AWE Championship', injuries: [] },
      'O. Godd Damme': { name: 'O. Godd Damme', wins: 10, losses: 1, momentum: 85, allegiance: 'face', promo: 'JPCW', age: 26, peak: 32, title: null, injuries: [] },
    },
    titles: { 'AWE Championship': 'Stone Core', 'JPCW Championship': null },
    card: [
      { a: 'Perk Spangled', b: 'Stone Core', title: 'AWE Championship', main: true },
      { a: 'O. Godd Damme', b: 'Perk Spangled', title: null, main: false },
    ],
    news: ['Stone Core retained the title.', 'Perk Spangled is on a roll.'],
    teams: { 'The Numbered': { members: ['Perk Spangled', 'Stone Core'], promo: 'AWE' } },
    tournament: null,
  };
  const sandbox = {
    console,
    setTimeout: () => 0, // deferred installs don't run; tests call APIs directly
    setInterval: () => 0,
    clearInterval: () => {},
    document: documentStub,
    localStorage: {
      getItem: (k) => (k in store ? store[k] : null),
      setItem: (k, v) => { store[k] = String(v); },
    },
    window: null, // set below (self-ref)
    difficulty: 1,
    DMG_SCALE: 8,
    personaModsFor: function () { return { counterWindow: 0.36 }; },
    __spawnBlood: function () { sandbox.__bloodSpawned = true; },
    __bloodSpawned: false,
  };
  sandbox.window = sandbox;
  // Stub BANNON_2K26_MODES (PR #174's brick) — same API shape, so the
  // composition path is tested even though #174 is not merged yet.
  const actions = [];
  for (let i = 1; i <= 167; i++) actions.push('UNI_Action_' + String(i).padStart(4, '0') + '_Attack');
  sandbox.BANNON_2K26_MODES = {
    universeActions: () => actions.slice(),
    mygmTables: () => Array.from({ length: 30 }, (_, i) => 'GMMode/Table' + i + '.jsfb'),
    drills: () => ['OUNCE_SJC_Tutorial', 'PC_BigSlams', 'PC_Final', 'PC_FreePlay', 'PC_Grabs', 'PC_HighFlying', 'PC_IQuit', 'PC_Running', 'PC_SpecialTechs', 'PC_Strikes', 'PC_TechWrestling', 'PC_ThirdPerson', 'PC_Weapons'],
    promos: () => ['Self', 'Callout', 'SelfPromoInterrupt', 'IssueOpenChallenge', 'AcceptOpenChallenge', 'PostMatchInterview', 'PostMatchInterviewInterrupt'],
    counts: () => ({ universeActions: 167, mygmTables: 30, myriseFiles: 2451, showcaseFiles: 89, orionWorlds: 127, orionQuests: 21, drills: 13 }),
    startUniverseAction: function (id, a, b) { sandbox.__universeBeats.push([id, a, b]); return { verb: 'Attack', id, a, b }; },
    universeLog: () => sandbox.__universeBeats,
  };
  sandbox.__universeBeats = [];
  sandbox.BANNON_UNIVERSE = {
    get: () => uniState,
    save: function () { sandbox.__universeSaved = true; },
    bookWeek: (u) => u.card,
    advanceWeek: (u) => { u.week += 1; },
    simMatch: (u, m) => ({ winner: m.a, loser: m.b, title: m.title }),
    playMatch: function (m) { sandbox.__playedMatch = m; },
    standings: (u) => Object.keys(u.fighters),
    rankings: (u) => Object.keys(u.fighters),
    freeAgents: () => [{ name: 'Free Agent 1', worth: 50 }],
    sign: function (u, name, promo) { sandbox.__signed = [name, promo]; },
    demands: (u, name) => ({ salary: 50000, merchCut: 10, creativeControl: false }),
    negotiate: () => true,
    formTeam: function (u, a, b, nm) { sandbox.__teamFormed = [a, b, nm]; },
    generateTournament: function (u, p, s) { u.tournament = { promo: p, size: s, round: 1, alive: Object.keys(u.fighters), bracketLog: [] }; },
    simTournament: (u) => { const w = u.tournament ? u.tournament.alive[0] : null; u.tournament = null; return { winner: w }; },
    turnHeel: (u, n) => { u.fighters[n].allegiance = 'heel'; },
    turnFace: (u, n) => { u.fighters[n].allegiance = 'face'; },
    promoBattle: (u, a, b) => ({ winner: a, brawl: false }),
    rivalry: function (a, b, o) { sandbox.__rivalries.push([a, b, o]); },
  };
  sandbox.__rivalries = [];
  sandbox.BANNON_CAREER = {
    seed: () => {}, condition: () => 85, morale: () => 60,
    adjustMorale: function (n, d) { sandbox.__moraleAdj = [n, d]; },
    isHurt: () => false, injure: () => {},
    hallOfFame: () => [], ageWeek: () => {}, moraleWeek: () => {},
    showEconomics: () => ({ venue: 'Bannon Arena', capacity: 15000, attendance: 12000, gate: 480000, rating: 3.2, soldOut: false }),
  };
  sandbox.BANNON_STORY = {
    state: () => ({}), dialogueChoices: () => [], choose: () => {},
    advanceStoryWeek: () => {}, rollWeeklyEvent: () => 'event',
    formTeam: () => {}, breakup: () => {}, addEvent: () => {},
  };
  sandbox.BANNON_RPG = {
    QUEST_CHAIN: [{ id: 'q1', name: 'First Steps', desc: 'Win a match.' }, { id: 'q2', name: 'Rising', desc: 'Win 3 matches.' }],
    getPlayerRPG: () => ({}), grantXP: () => {}, checkQuestObjective: () => {},
  };
  sandbox.BANNON_PROMOS = { generateInRingPromo: (a, b) => a + ' calls out ' + b + '.' };
  sandbox.BANNON_TRAINING_MINIGAMES = {
    MINIGAMES: ['sparring', 'weightlifting', 'cardio', 'heavybag'],
    start: function (id) { sandbox.__minigame = id; },
    getActive: () => null,
  };
  sandbox.BANNON_GODWITHIN = { start: () => {}, stop: () => {}, talk: () => {}, challenge: () => {}, isActive: () => false };
  sandbox.BANNON_RULES = {
    MATCH_TYPES: {
      standard: { dq: true, countout: true, ropeBreak: true, fallsCountAnywhere: false, ironMan: false },
      hardcore: { dq: false, countout: false, ropeBreak: false, fallsCountAnywhere: true, ironMan: false },
    },
  };
  sandbox.BANNON_INTERFERENCE = { CFG: { perMatch: 2, chance: { NEAR_FALL: 0.26, FINISH_TEASE: 0.18, MANUAL: 1.0 } } };
  sandbox.BANNON_GFX = { set: function (t) { sandbox.__gfxTier = t; } };
  sandbox.BANNON_PRESENT = { set: function (k, v) { sandbox.__presentCalls.push([k, v]); } };
  sandbox.__presentCalls = [];
  sandbox.BANNON_JUKEBOX = {
    setVolume: function (v) { sandbox.__volume = v; },
    setMatchMusic: function (v) { sandbox.__matchMusic = v; },
    playEntrance: () => {},
  };
  sandbox.BANNON_SETTINGS_MENU = { save: function () { sandbox.__settingsSaved = true; } };
  sandbox.BANNON_AI_DNA = { profile: () => ({ aggression: 0.5, defense: 0.5, range: 0.5, grapple: 0.5, risk: 0.5, patience: 0.5 }) };
  sandbox.BANNON_UI = { showToast: function (m) { sandbox.__toast = m; } };
  sandbox.__store = store;
  sandbox.__uniState = uniState;
  // A #hud root + a pmUniverse tile so applyLayout/openMode have real targets.
  const hud = documentStub.createElement('div');
  hud.id = 'hud';
  documentStub.body.appendChild(hud);
  const pmU = documentStub.createElement('button');
  pmU.id = 'pmUniverse';
  documentStub.body.appendChild(pmU);
  sandbox.__hud = hud;
  sandbox.__pmUniverse = pmU;
  return sandbox;
}

function loadBrick(sandbox, file) {
  const html = fs.readFileSync(path.join(BRICKDIR, file), 'utf8');
  const js = html.match(/<script>([\s\S]*)<\/script>/)[1];
  vm.createContext(sandbox);
  vm.runInContext(js, sandbox, { filename: file });
}

const sb = makeSandbox();
['BANNON_2K26_RENAMES.html', 'BANNON_2K26_MODE_SCREENS.html',
 'BANNON_2K26_SETTINGS.html', 'BANNON_2K26_HUDS.html'].forEach(f => loadBrick(sb, f));

// ---- RENAMES ----
console.log('RENAMES');
const N = sb.BANNON_2K26_RENAMES;
check('table has 18 rows', N.table().length === 18, N.table().length);
check('status proposed 12', N.status().proposed === 12, N.status().proposed);
check('status kept 4', N.status().kept === 4, N.status().kept);
check('status notInBannon 2', N.status().notInBannon === 2, N.status().notInBannon);
check('mygm -> Promoter', N.nameFor('mygm') === 'Promoter', N.nameFor('mygm'));
check('myrise -> Life in Limbo', N.nameFor('myrise') === 'Life in Limbo');
check('showcase -> History', N.nameFor('showcase') === 'History');
check('island -> God Within', N.nameFor('island') === 'God Within');
check('universe kept', N.nameFor('universe') === 'Universe');
check('relabel swaps MyGM', N.relabel('MyGM mode') === 'Promoter mode', N.relabel('MyGM mode'));
check('myfaction resolves to 2K name (not in Bannon)', N.resolve('myfaction').name === 'MyFACTION');
N.setEnabled(false);
check('disabled: mygm back to MyGM', N.nameFor('mygm') === 'MyGM');
N.setEnabled(true);
check('re-enabled: mygm Promoter again', N.nameFor('mygm') === 'Promoter');

// ---- MODE SCREENS ----
console.log('MODE_SCREENS');
const S = sb.BANNON_2K26_MODE_SCREENS;
check('13 screens', S.status().screens.length === 13, S.status().screens.length);
check('drills == 13', S.status().drills === 13, S.status().drills);
check('promos == 7', S.status().promos === 7, S.status().promos);
check('mygmTables == 30', S.status().mygmTables === 30, S.status().mygmTables);
check('hasModesBrick true (stub)', S.status().hasModesBrick === true);
check('hasUniverse true', S.status().hasUniverse === true);
check('hasRenames true', S.status().hasRenames === true);
check('openHub returns a panel', S.openHub() !== null);
['universe', 'promoter', 'rise', 'history', 'tournament', 'training', 'promo', 'stables', 'godwithin', 'cards', 'jukebox', 'stats'].forEach(id => {
  check('openScreen(' + id + ') returns a panel', S.openScreen(id) !== null);
});
check('openScreen(unknown) falls back to hub', S.openScreen('nope') !== null);
check('openMode(UNIVERSE) clicks the tile', S.openMode('UNIVERSE') === true && sb.__pmUniverse.__clicked === true);
check('openMode(UNKNOWN) false', S.openMode('NOPE') === false);
S.setEnabled(false);
check('disabled openHub null', S.openHub() === null);
S.setEnabled(true);

// ---- SETTINGS ----
console.log('SETTINGS');
const T = sb.BANNON_2K26_SETTINGS;
check('defs == 28', T.defs().length === 28, T.defs().length);
check('wired == 18', T.status().wired === 18, T.status().wired);
check('stored == 1', T.status().stored === 1, T.status().stored);
check('pending == 9', T.status().pending === 9, T.status().pending);
check('damageScale set + DMG_SCALE live', T.set('damageScale', 10) && T.get('damageScale') === 10 && sb.DMG_SCALE === 10);
check('damageScale clamps to 20', T.set('damageScale', 99) && T.get('damageScale') === 20);
check('difficulty set live', T.set('difficulty', 2) && sb.difficulty === 2);
check('reversalWindow scales counterWindow', T.set('reversalWindow', 2) && sb.personaModsFor('x').counterWindow === 0.72, sb.personaModsFor('x').counterWindow);
check('aiAggression scales profile', T.set('aiAggression', 1.5) && sb.BANNON_AI_DNA.profile('x').aggression === 0.75, sb.BANNON_AI_DNA.profile('x').aggression);
check('aiDefense scales profile', T.set('aiDefense', 0.5) && sb.BANNON_AI_DNA.profile('x').defense === 0.25, sb.BANNON_AI_DNA.profile('x').defense);
check('blood off gates __spawnBlood', (() => { T.set('blood', false); sb.__bloodSpawned = false; sb.__spawnBlood(); return sb.__bloodSpawned === false; })());
check('blood on restores __spawnBlood', (() => { T.set('blood', true); sb.__bloodSpawned = false; sb.__spawnBlood(); return sb.__bloodSpawned === true; })());
check('hardcore mirrors rules', (() => { T.set('hardcore', true); return sb.BANNON_RULES.MATCH_TYPES.standard.dq === false && sb.BANNON_RULES.MATCH_TYPES.standard.fallsCountAnywhere === true; })());
check('dq toggle with hardcore off', (() => { T.set('hardcore', false); T.set('dq', false); return sb.BANNON_RULES.MATCH_TYPES.standard.dq === false; })());
check('run-in mid sets NEAR_FALL chance', (() => { T.set('runInMid', true); return sb.BANNON_INTERFERENCE.CFG.chance.NEAR_FALL === 0.26 && sb.BANNON_INTERFERENCE.CFG.perMatch === 2; })());
check('run-ins all off sets perMatch 0', (() => { T.set('runInMid', false); T.set('runInEntrance', false); T.set('runInPost', false); return sb.BANNON_INTERFERENCE.CFG.perMatch === 0; })());
check('graphicsQuality Low -> GFX LOW', (() => { T.set('graphicsQuality', 'Low'); return sb.__gfxTier === 'LOW'; })());
check('musicVolume -> jukebox', (() => { T.set('musicVolume', 0.5); return sb.__volume === 0.5; })());
check('subtitles -> PRESENT', (() => { T.set('subtitles', true); return sb.__presentCalls.some(c => c[0] === 'subtitles' && c[1] === true); })());
check('staminaMode Infinite does not crash', T.set('staminaMode', 'Infinite') === true);
check('set unknown key false', T.set('nope', 1) === false);
check('openPanel returns a panel', T.openPanel() !== null);
T.setEnabled(false);
check('disabled openPanel null', T.openPanel() === null);
T.setEnabled(true);

// ---- HUDS ----
console.log('HUDS');
const H = sb.BANNON_2K26_HUDS;
check('total == 106', H.status().total === 106, H.status().total);
check('ingame == 69', H.status().ingame === 69, H.status().ingame);
check('hud2k22 == 37', H.status().hud2k22 === 37, H.status().hud2k22);
check('layoutFor 1v1 -> 2K18_1on1', H.layoutFor({ fighters: 2 }).base === '2K18_1on1');
check('layoutFor 1v1+managers', H.layoutFor({ fighters: 2, managers: true }).base === '2K18_1on1_managers');
check('layoutFor 8-man rumble overlays', H.layoutFor({ fighters: 8, matchType: 'royal rumble' }).overlays.includes('royal_rumble_meter'));
check('layoutFor chamber overlay', H.layoutFor({ fighters: 6, matchType: 'elimination chamber' }).overlays.includes('2K18_chamber_count'));
check('applyLayout sets #hud attr', H.applyLayout('2K18_1on1') === true && sb.__hud.getAttribute('data-2k26-layout') === '2K18_1on1');
check('applyLayout sets current', H.current() === '2K18_1on1');
check('applySetup returns selection', H.applySetup({ fighters: 4 }).base === '2K18_4way');
check('setToggle stamina off', H.setToggle('stamina_meter', false) === true && !sb.__hud.classList.contains('hud-2k26-stamina'));
check('setToggle unknown false', H.setToggle('nope', true) === false);
check('openPanel returns a panel', H.openPanel() !== null);
H.setEnabled(false);
check('disabled openPanel null', H.openPanel() === null);
H.setEnabled(true);

console.log(failures === 0 ? '\nALL BRICK LOGIC TESTS PASS' : `\n${failures} FAILURES`);
process.exit(failures === 0 ? 0 : 1);
