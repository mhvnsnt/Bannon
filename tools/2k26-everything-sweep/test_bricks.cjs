// Logic test for the 5 2K26-everything bricks. Runs each brick's JS in a
// Node VM sandbox with stubbed engine surfaces (window/document/localStorage
// + the real base-brick method names found in BANNON_v150.html) and asserts
// status() counts + key behaviours. Authored by the sweep lane.
const fs = require('fs');
const vm = require('vm');
const path = require('path');

// Repo layout: this script lives in tools/2k26-everything-sweep/ (bricks at
// tools/bricks-2k26/); lane workdir layout: payload/tools/bricks-2k26/.
const REPO_ROOT = path.dirname(path.dirname(__dirname));
const BRICKDIR = fs.existsSync(path.join(REPO_ROOT, 'assets')) && fs.existsSync(path.join(REPO_ROOT, 'tools/bricks-2k26'))
  ? path.join(REPO_ROOT, 'tools/bricks-2k26')
  : path.join(__dirname, 'payload/tools/bricks-2k26');
let failures = 0;
function check(name, cond, extra) {
  console.log((cond ? '  PASS ' : '  FAIL ') + name + (extra !== undefined ? ' — ' + extra : ''));
  if (!cond) failures++;
}

function makeSandbox() {
  const store = {};
  const listeners = {};
  const elements = [];
  function mkEl(tag) {
    const el = {
      tagName: tag, id: '', style: {}, children: [], innerHTML: '',
      value: '', textContent: '',
      addEventListener: (ev, fn) => { (listeners[ev] = listeners[ev] || []).push(fn); },
      remove: function () { const i = elements.indexOf(this); if (i >= 0) elements.splice(i, 1); },
      querySelectorAll: () => [],
      getContext: () => ({ fillRect(){}, beginPath(){}, ellipse(){}, fill(){}, fillText(){} }),
    };
    elements.push(el);
    return el;
  }
  const documentStub = {
    readyState: 'complete',
    createElement: mkEl,
    getElementById: (id) => elements.find(e => e.id === id) || null,
    addEventListener: () => {},
    body: { appendChild: (el) => { if (!elements.includes(el)) elements.push(el); } },
  };
  const rivalries = [];
  const sandbox = {
    console,
    setTimeout: (fn) => 0, // don't run deferred installs; we call them via DOMContentLoaded path instead
    document: documentStub,
    localStorage: {
      getItem: (k) => (k in store ? store[k] : null),
      setItem: (k, v) => { store[k] = String(v); },
    },
    THREE: undefined,
    window: null, // set below (self-ref)
  };
  sandbox.window = sandbox;
  // Base bricks with the REAL method names from the engine (grep-verified).
  sandbox.BANNON_ENTRANCE = {
    play: function (f) { this.__played = f; },
    victory: function (w) { this.__victor = w; },
    runTimeline: function () {},
  };
  sandbox.BANNON_TRON = {
    set: function (label, acc) { this.__set = [label, acc]; },
    entrance: function (f, opts) { this.__entrance = [f, opts]; },
    bind: function () {}, draw: function () {},
  };
  sandbox.BANNON_JUKEBOX = {
    playEntrance: function (f) { this.__played = f; },
    entranceFor: function () { return null; },
    cfg: {}, openManager: function () {}, playVictory: function () {},
    setMatchMusic: function () {}, setVolume: function () {},
  };
  sandbox.BANNON_ENTRANCE_EDITOR = { get: function () { return null; }, open: function () {} };
  sandbox.BANNON_UNIVERSE = {
    applyResult: function (res) { this.__last = res; },
    rivalry: function (a, b, o) { rivalries.push([a, b, o]); },
    get: function () { return {}; }, advanceWeek: function () {},
  };
  sandbox.BANNON_RULES = { MATCH_TYPES: [], accrue: function () {}, checkRopeBreak: function () {}, triggerRunIn: function () {} };
  sandbox.BANNON_CAREER = { PARTS: {}, ageWeek: function () {}, injure: function () {} };
  sandbox.BANNON_GODWITHIN = {};
  sandbox.BANNON_CARDS = {};
  sandbox.BANNON_UI = { showToast: function (m) { sandbox.__toast = m; } };
  sandbox.__rivalries = rivalries;
  sandbox.__store = store;
  return sandbox;
}

function loadBrick(sandbox, file) {
  const html = fs.readFileSync(path.join(BRICKDIR, file), 'utf8');
  const js = html.match(/<script>([\s\S]*)<\/script>/)[1];
  vm.createContext(sandbox);
  vm.runInContext(js, sandbox, { filename: file });
}

const sb = makeSandbox();
['BANNON_2K26_ENTRANCE.html', 'BANNON_2K26_CHAMPIONSHIPS.html', 'BANNON_2K26_MATCHTYPES.html',
 'BANNON_2K26_CREATION_EXT.html', 'BANNON_2K26_MODES.html'].forEach(f => loadBrick(sb, f));

// ---- ENTRANCE ----
console.log('ENTRANCE');
const E = sb.BANNON_2K26_ENTRANCE;
check('status.motions == 80', E.status().motions === 80, E.status().motions);
check('status.titantrons == 225', E.status().titantrons === 225, E.status().titantrons);
check('chase range 0..9999', E.status().chases[0] === 0 && E.status().chases[1] === 9999, JSON.stringify(E.status().chases));
check('chaseCount == 1179', E.status().chaseCount === 1179, E.status().chaseCount);
check('chaseFiles == 1202', E.status().chaseFiles === 1202, E.status().chaseFiles);
check('Bianca motion 6291 named', E.getMotion(6291) && E.getMotion(6291).named === 'bianca_belair');
check('Bianca motion 18.0s', E.getMotion(6291) && E.getMotion(6291).seconds === 18.0);
check('timeline beats sum to total', (() => { const t = E.timeline(6291); return t && t.beats[2].end === 18.0 && t.beats[0].end === 10.8; })());
check('titantronFor(100) is THE_ROCK', E.titantronFor(100) && E.titantronFor(100).name === 'THE_ROCK');
check('assign + motionFor round-trip', E.assign({ slug: 'cm_punk' }, 6291) && E.motionFor({ slug: 'cm_punk' }).id === 6291);
check('motionFor finds slug assignment when fighter also carries charId', E.motionFor({ slug: 'cm_punk', charId2k26: 312 }).id === 6291);
check('assign rejects bad motion', E.assign({ slug: 'cm_punk' }, 999999) === false);
// play() hook: base play still runs + tron/jukebox called
sb.BANNON_ENTRANCE.play({ slug: 'cm_punk', charId2k26: 312 });
check('wrapped play still calls base', sb.BANNON_ENTRANCE.__played && sb.BANNON_ENTRANCE.__played.slug === 'cm_punk');
check('wrapped play drives tron entrance', sb.BANNON_TRON.__entrance && sb.BANNON_TRON.__entrance[1].motionId === 6291);
check('wrapped play drives jukebox', sb.BANNON_JUKEBOX.__played && sb.BANNON_JUKEBOX.__played.slug === 'cm_punk');
check('editor extended', typeof sb.BANNON_ENTRANCE_EDITOR.open2K26 === 'function');

// ---- CHAMPIONSHIPS ----
console.log('CHAMPIONSHIPS');
const C = sb.BANNON_2K26_CHAMPIONSHIPS;
check('status.belts == 99', C.status().belts === 99, C.status().belts);
check('status.withGeometry > 0', C.status().withGeometry > 0, C.status().withGeometry);
check('status.logoGroups == 12', C.status().logoGroups === 12, C.status().logoGroups);
check('belt 100 exists', !!C.getBelt(100));
check('setChampion + champion round-trip', C.setChampion(100, 'cm_punk') && C.champion(100) === 'cm_punk');
check('setChampion rejects bad belt', C.setChampion(999, 'x') === false);
check('previewSpec plates', (() => { const s = C.previewSpec(100, { name: 'Test' }); return s && s.centerPlate === 'LBC0_CenterPlate_Logo' && s.name === 'Test'; })());
check('renderBelt3D null without THREE', C.renderBelt3D(100) === null);
// universe hook: title change via applyResult
sb.BANNON_UNIVERSE.applyResult({ beltId: 100, winner: 'cody_rhodes' });
check('applyResult hook updates champion', C.champion(100) === 'cody_rhodes');
check('applyResult base still runs', sb.BANNON_UNIVERSE.__last && sb.BANNON_UNIVERSE.__last.beltId === 100);

// ---- MATCHTYPES ----
console.log('MATCHTYPES');
const M = sb.BANNON_2K26_MATCHTYPES;
check('status.types == 33', M.status().types === 33, M.status().types);
check('winConditions == 15', M.status().winConditions === 15, M.status().winConditions);
check('ruleSettings == 16', M.status().ruleSettings === 16, M.status().ruleSettings);
check('envSettings == 5', M.status().envSettings === 5, M.status().envSettings);
check('minigames == 11', M.status().minigames === 11, M.status().minigames);
check('royal rumble wins by OverTheTopRope', M.get('royal_rumble').winConditions.includes('OverTheTopRope'));
check('applyToMatch extreme rules dq=false', (() => { const s = M.applyToMatch({}, 'extreme_rules'); return s.dq === false && s.weapons === true; })());
check('applyToMatch mitb grabHanging', (() => { const s = M.applyToMatch({}, 'mitb_ladder'); return s.grabHanging === true && s.pin === false; })());
check('applyToMatch unknown null', M.applyToMatch({}, 'nope') === null);
check('BANNON_RULES.MATCH_TYPES extended', sb.BANNON_RULES.MATCH_TYPES.length === 33, sb.BANNON_RULES.MATCH_TYPES.length);

// ---- CREATION EXT ----
console.log('CREATION_EXT');
const X = sb.BANNON_2K26_CREATION_EXT;
check('systems == 17', X.status().systems === 17, X.status().systems);
check('editors == 6', X.status().editors === 6, X.status().editors);
check('limits caw slots 200', X.limits().caw_save_slots === 200);
check('limits image slots 2000', X.limits().create_image_slots === 2000);
check('missingSliders has buttocks', X.missingSliders().includes('buttocks'));
check('openPanel unknown null', X.openPanel('nope') === null);

// ---- MODES ----
console.log('MODES');
const O = sb.BANNON_2K26_MODES;
check('universeActions == 167', O.status().universeActions === 167, O.status().universeActions);
check('mygmTables == 30', O.status().mygmTables === 30, O.status().mygmTables);
check('myriseFiles == 2451', O.status().myriseFiles === 2451, O.status().myriseFiles);
check('showcaseFiles == 89', O.status().showcaseFiles === 89, O.status().showcaseFiles);
check('orionWorlds == 127', O.status().orionWorlds === 127, O.status().orionWorlds);
check('orionQuests == 21', O.status().orionQuests === 21, O.status().orionQuests);
check('drills == 13', O.status().drills === 13, O.status().drills);
const beat = O.startUniverseAction('UNI_Action_0002_Ambush', 'Punk', 'Cody');
check('universe action logs beat', beat && beat.verb === 'Ambush' && O.universeLog().length === 1);
check('universe action drives rivalry hook', sb.__rivalries.length === 1 && sb.__rivalries[0][2].via === 'UNI_Action_0002_Ambush');

// ---- kill switches ----
console.log('KILL SWITCHES');
E.setEnabled(false); check('entrance disabled', E.isEnabled() === false && sb.__store['bannon_2k26_entrance'] === '0');
E.setEnabled(true); check('entrance re-enabled', E.isEnabled() === true);
C.setEnabled(false); check('championships disabled', C.isEnabled() === false);
M.setEnabled(false); check('matchtypes disabled', M.isEnabled() === false);
X.setEnabled(false); check('creation_ext disabled', X.isEnabled() === false);
O.setEnabled(false); check('modes disabled', O.isEnabled() === false);
check('disabled modes openHub null', O.openHub() === null);
O.setEnabled(true);

console.log(failures === 0 ? '\nALL BRICK LOGIC TESTS PASS' : `\n${failures} FAILURES`);
process.exit(failures === 0 ? 0 : 1);
