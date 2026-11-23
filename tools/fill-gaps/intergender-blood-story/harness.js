/* Headless harness for the fill-gaps lane (intergender + blood + Create-A-Story).
   Loads the dependency bricks in order, then the two new bricks, and runs
   assertions in a vm sandbox (no DOM, no browser). Run: node harness.js
   Exits non-zero on any failure. */
'use strict';
const fs = require('fs');
const vm = require('vm');
const path = require('path');

const DIR = __dirname;
const COMEBACKS = '/home/hatch/workspace/bannon-comebacks-multiman';
const ENGINES = '/home/hatch/workspace/bannon-wiring-weapons-cages-mitb';

function extractScript(file) {
  const html = fs.readFileSync(file, 'utf8');
  const m = html.match(/<script>([\s\S]*?)<\/script>/);
  if (!m) throw new Error('no <script> in ' + file);
  return m[1];
}
function load(file, ctx) {
  vm.runInContext(extractScript(file), ctx, { filename: path.basename(file) });
}

const sandbox = { window: {}, console };
sandbox.window = sandbox.window;
vm.createContext(sandbox);
// Bricks assign to window.X; make `window` a global inside the vm.
sandbox.window.window = sandbox.window;

load(path.join(ENGINES, 'BANNON_MATCH_ENGINES.html'), sandbox);
load(path.join(COMEBACKS, 'BANNON_GAMEPLAY_SYSTEMS.html'), sandbox);
load(path.join(COMEBACKS, 'BANNON_MATCHTYPES_MODES.html'), sandbox);
load(path.join(DIR, 'BANNON_INTERGENDER_BLOOD.html'), sandbox);
load(path.join(DIR, 'BANNON_CREATE_A_STORY.html'), sandbox);

const IB = sandbox.window.BANNON_INTERGENDER_BLOOD;
const CS = sandbox.window.BANNON_CREATE_A_STORY;
const MODES = sandbox.window.BANNON_MATCHTYPES_MODES;
const ENG = sandbox.window.BANNON_MATCH_ENGINES;

let pass = 0, fail = 0;
function t(name, cond, extra) {
  if (cond) { pass++; console.log('PASS ' + name); }
  else { fail++; console.log('FAIL ' + name + (extra ? ' — ' + JSON.stringify(extra) : '')); }
}
function eq(a, b) { return JSON.stringify(a) === JSON.stringify(b); }

/* ---------- Intergender eligibility ---------- */
t('IB exports', !!IB && !!CS);
let r = IB.checkMatchEligibility([{ id: 'a', gender: 'women' }, { id: 'b', gender: 'men' }], 'singles');
t('mixed-gender singles eligible', r.ok && r.eligible && r.intergender === true, r);
r = IB.checkMatchEligibility([{ id: 'a' }, { id: 'b' }], 'singles');
t('missing gender still eligible (no gate)', r.ok && r.eligible && r.genderNotSuppliedFor === 2, r);
r = IB.checkMatchEligibility([{ id: 'a', gender: 'men' }], 'singles');
t('1 participant refuses', !r.ok, r);
r = IB.checkMatchEligibility([{ id: 'a' }, { id: 'a' }], 'singles');
t('duplicate id refuses', !r.ok, r);
r = IB.checkTeamEligibility([
  { id: 't1', members: [{ id: 'a', gender: 'women' }, { id: 'b', gender: 'men' }] },
  { id: 't2', members: [{ id: 'c', gender: 'men' }, { id: 'd', gender: 'women' }] }]);
t('mixed tags eligible', r.ok && r.eligible && r.mixedTeamsAllowed, r);
r = IB.checkTitleEligibility({ id: 'title1', allowedGenders: null },
  [{ id: 'a', gender: 'women' }, { id: 'b', gender: 'men' }]);
t('title with no list is Bannon-open', r.ok && r.eligible && /bannon-open/.test(r.rule), r);
r = IB.checkTitleEligibility({ id: 'title2', allowedGenders: ['women'] },
  [{ id: 'a', gender: 'women' }, { id: 'b', gender: 'men' }]);
t('caller title list honoured (men ineligible)', r.ok && !r.eligible && eq(r.ineligible, ['b']), r);

/* ---------- Blood settings consumer ---------- */
r = IB.resolveBloodSetting('on');
t('resolve "on"', r.ok && r.enabled === true, r);
r = IB.resolveBloodSetting('off');
t('resolve "off"', r.ok && r.enabled === false, r);
r = IB.resolveBloodSetting(true);
t('resolve boolean true', r.ok && r.enabled === true, r);
r = IB.resolveBloodSetting({ blood: 'off' });
t('resolve {blood:"off"}', r.ok && r.enabled === false, r);
r = IB.resolveBloodSetting(null);
t('missing row refuses (no invented value)', !r.ok && /missing/.test(r.reason), r);
r = IB.resolveBloodSetting('heavy');
t('unknown row value refuses', !r.ok && /unknown blood row value/.test(r.reason), r);
r = IB.resolveBloodSetting(2);
t('unknown row type refuses', !r.ok, r);
r = IB.createBloodSettings('on');
t('createBloodSettings on + ungated', r.ok && r.enabled && r.ungated === true, r);
r = IB.createBannonBloodSettings();
t('Bannon default blood on ungated', r.ok && r.enabled && /bannon-default/.test(r.source), r);

/* ---------- Blood state + parity events ---------- */
let s = IB.createBloodState(IB.createBloodSettings('on'));
t('blood state created', s.ok && s.blood.enabled && s.blood.ungated, s);
const state = s.blood;
r = IB.bloodEventParity(state, 'a', { attributed: false, severity: 'scrape' });
t('scrape bruises, no busted-open', r.ok && !r.bustedOpen && r.bruising > 0, r);
r = IB.bloodEventParity(state, 'a', { attributed: false, severity: 'laceration' });
t('laceration busts open', r.ok && r.bustedOpen === true, r);
r = IB.bloodEventParity(state, 'b', { attributed: true, severity: 'busted-open', matchType: 'FirstBlood' });
t('First Blood win via engines delegation', r.ok && r.win === 'b' && r.winCondition === 'FirstBlood', r);
r = IB.bloodEventParity(state, 'a', { attributed: true, severity: 'scrape', matchType: 'FirstBlood' });
t('scrape does NOT win First Blood', r.ok && r.win === null, r);
r = IB.bloodEventParity(state, 'a', { attributed: true, severity: 'sparkle', matchType: 'FirstBlood' });
t('unknown severity refuses', !r.ok, r);
let off = IB.createBloodState(IB.createBloodSettings('off')).blood;
r = IB.bloodEventParity(off, 'a', { attributed: true, severity: 'busted-open', matchType: 'FirstBlood' });
t('blood off ignores event', r.ok && r.win === null && r.ignored === 'blood option off', r);
r = IB.bloodStateFor(state, 'a');
t('bloodStateFor reports busted-open + events', r.ok && r.bustedOpen && r.events === 3, r);
r = IB.createBloodState(null);
t('blood state without settings refuses', !r.ok, r);

/* ---------- Intergender lifting delegates to weight gate ---------- */
r = IB.canLiftIntergender({ id: 'a', weightLb: 150 }, { id: 'b', weightLb: 500 }, { mode: 'simulation' });
t('cruiser cannot lift super-heavy even intergender', r.ok && r.canLift === false && r.parity !== undefined, r);
r = IB.canLiftIntergender({ id: 'a', weightLb: 250 }, { id: 'b', weightLb: 260 }, { mode: 'simulation' });
t('same-class lift allowed intergender', r.ok && r.canLift === true, r);
r = IB.pairedMoveCoverageCheck(null, null);
t('paired coverage without clip index refuses', !r.ok, r);
r = IB.pairedMoveCoverageCheck({ clips: [] }, { sizeClass: 'mixed' });
t('paired coverage with empty index reports gap', r.ok && r.pairedClipsFound === 0 && !!r.gap, r);

/* ---------- Create-A-Story registry ---------- */
t('16 scene kinds present', MODES.STORY_SCENE_KINDS.length === 16, MODES.STORY_SCENE_KINDS);
r = CS.createActionRegistry(null);
t('registry without caller list refuses', !r.ok && /UniverseData/.test(r.reason), r);
let reg = CS.createActionRegistry(['Disrespect', 'Ambush', 'Attack', 'Brawl', 'Reversal']);
t('5-name seed registry partial, honest', reg.ok && reg.registry.count === 5 && reg.registry.complete === false, reg.registry);
r = CS.lookupAction(reg.registry, 'Attack');
t('lookup verified action ok', r.ok && r.verifiedName === true, r);
r = CS.lookupAction(reg.registry, 'Betrayal');
t('lookup invented action refuses', !r.ok && /unknown UNI_Action/.test(r.reason), r);
let full = CS.createActionRegistry(Array.from({ length: 167 }, (_, i) => 'UNI_Action_' + i));
t('167-name caller registry reports complete', full.ok && full.registry.complete === true, full.registry);

/* ---------- Story build: scenes, match, branch, calendar, export ---------- */
let story = CS.createStoryWithActions('Test Story', 'RAW', reg.registry);
t('story created with registry', story.ok && story.story.title === 'Test Story' && story.registryCount === 5, story);
const st = story.story;
r = CS.addStoryScene(st, { kind: 'promo', actionId: 'Disrespect', text: 'caller-supplied line' }, reg.registry);
t('scene with verified action binds', r.ok, r);
const sceneId = r.nodeId;
r = CS.addStoryScene(st, { kind: 'promo', actionId: 'Betrayal' }, reg.registry);
t('scene with unknown action refuses', !r.ok, r);
r = CS.addStoryScene(st, { kind: 'teleport' }, reg.registry);
t('scene with unknown kind refuses', !r.ok, r);
r = CS.addStoryMatch(st, { participants: [{ id: 'a' }, { id: 'b' }], stipulation: 'singles',
  branchOnWinner: { a: 'n3', b: 'n3' } });
t('story match added', r.ok, r);
const matchId = r.nodeId;
st.nodes[0].next = matchId; /* promo scene flows into the match */
r = CS.addStoryScene(st, { kind: 'post-match', actionId: 'Reversal' }, reg.registry);
t('finale scene added', r.ok, r);
st.nodes[st.nodes.length - 1].isFinale = true;
st.nodes[st.nodes.length - 1].next = null;
r = CS.storyBranch(st, matchId, { winnerId: 'a' });
t('branch resolves winner a', r.ok && r.next === 'n3', r);
r = CS.placeOnCalendar(st, sceneId, { showId: 'RAW', weekNo: 1 });
t('calendar placement ok', r.ok && r.calendar.weekNo === 1, r);
r = CS.placeOnCalendar(st, sceneId, { showId: 'RAW', weekNo: 0 });
t('week 0 refuses', !r.ok, r);
r = CS.placeOnCalendar(st, 'n99', { showId: 'RAW', weekNo: 1 });
t('unknown node placement refuses', !r.ok, r);
r = CS.validateStoryFull(st, reg.registry);
t('full validation passes, registry incomplete flagged', r.ok && r.registryComplete === false && r.unplacedNodes === 2, r);
let exp = CS.exportStory(st, reg.registry);
t('export ok, 15-CAW cap not hit', exp.ok && exp.shareable && exp.bytes > 0, exp);
let imp = CS.importStory(exp.json, reg.registry);
t('import round-trips', imp.ok && imp.nodes === 3, imp);
r = CS.toStoryModeArc(st);
t('Story Mode bridge ok', r.ok && /OTTR/.test(r.storyMode.contentSource), r);
r = CS.importStory('not json', reg.registry);
t('import bad JSON refuses', !r.ok, r);
r = CS.importStory('{"type":"other"}', reg.registry);
t('import wrong type refuses', !r.ok, r);

/* Dead-end detection: a non-finale scene with no next must fail. */
let story2 = CS.createStoryWithActions('Dead End', 'RAW', reg.registry).story;
CS.addStoryScene(story2, { kind: 'promo', actionId: 'Attack' }, reg.registry);
r = CS.validateStoryFull(story2, reg.registry);
t('dead-end non-finale scene fails validation', !r.ok && /dead-end/.test(r.reason), r);

console.log('\nPASS ' + pass + ' FAIL ' + fail);
process.exit(fail ? 1 : 0);
