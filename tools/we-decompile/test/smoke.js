// WE port smoke harness — run: node test/smoke.js (from the workdir root)
// Exercises every ported module's key functions with deterministic RNG.
// Exits non-zero on the first failure; prints PASS lines otherwise.
'use strict';
const assert = require('assert');
const path = require('path');
const JS = path.join(__dirname, '..', 'js');

let passed = 0;
function check(name, fn) {
  fn();
  passed++;
  console.log('PASS', name);
}
const rngHalf = () => 0.5;
const rngZero = () => 0.0;

// ---- we-character (spot checks; full coverage lives in the lane log)
const CH = require(path.join(JS, 'we-character.js'));
check('character: overall/weight/name', () => {
  const c = CH.create();
  c.stat = [0, 80, 70, 60, 50, 90, 75];
  assert.strictEqual(Math.round(CH.overall(c)), 70);
  assert.ok(CH.weightLbs(c) > 100);
  assert.strictEqual(CH.limbName(1), 'Hip');
  assert.strictEqual(CH.WE_LATEST_VERSION, 1.8);
});

// ---- we-costume
const CO = require(path.join(JS, 'we-costume.js'));
check('costume: create/set/clamp/mirror', () => {
  const co = CO.create(1, 1);
  assert.strictEqual(CO.setTexture(co, 23, 999).texture, 116);
  assert.strictEqual(CO.setTexture(co, 23, 50).texture, 50);
  assert.strictEqual(CO.SLOT_MAX[17].texture, 12);
  assert.strictEqual(CO.SLOT_MAX[18].shape, 8);
});

// ---- we-editor
const ED = require(path.join(JS, 'we-editor.js'));
check('editor: ranges + stat cap', () => {
  assert.strictEqual(ED.FIELDS.stat.min, 50);
  assert.strictEqual(ED.FIELDS.stat.max, 99);
  assert.strictEqual(ED.FIELDS.statSumCap, 280);
  const c = CH.create();
  c.stat = [0, 80, 70, 70, 70, 70, 75];
  c.oldStat = [0, 80, 70, 70, 70, 70, 75];
  const r = ED.setStat(c, 2, 99, { createMode: true });
  assert.strictEqual(r.ok, true);
  assert.strictEqual(r.after, 70); // trimmed back to the 280 sum cap
  assert.strictEqual(r.trimmed, 29);
});

// ---- we-roster
const RO = require(path.join(JS, 'we-roster.js'));
check('roster: fed defaults + init', () => {
  assert.strictEqual(RO.FED_DEFAULTS[1].name, 'Wrestling Revolution');
  assert.strictEqual(RO.FED_DEFAULTS[9].name, 'Wrestling School');
  const fed = RO.init(1, true);
  assert.strictEqual(fed.rating, 70);
  assert.strictEqual(fed.beltName[1], 'World');
});

// ---- we-match-setup
const MS = require(path.join(JS, 'we-match-setup.js'));
check('match-setup: presets', () => {
  assert.strictEqual(MS.MATCH_TYPES[2].name, 'Singles');
  assert.strictEqual(MS.MATCH_TYPES[25].name, 'Hardcore');
  assert.strictEqual(Object.keys(MS.MATCH_TYPES).length, 26);
});

// ---- we-progress
const PR = require(path.join(JS, 'we-progress.js'));
check('progress: calendar', () => {
  assert.strictEqual(PR.monthOfWeek(48), 12);
  assert.strictEqual(PR.weekInMonth(48), 4);
  assert.strictEqual(PR.dateText(1, 2026), '1st week of January 2026');
  assert.strictEqual(PR.dateText(48, 2026), '4th week of December 2026');
  assert.strictEqual(PR.durationText(50), '1 year and 2 weeks');
  assert.strictEqual(PR.ordinal(11), '11th');
  assert.strictEqual(PR.ordinal(21), '21st');
});
check('progress: money quirk (faithful rounding)', () => {
  assert.strictEqual(PR.money('$', 1500000), '$2,000,000');
  assert.strictEqual(PR.money('$', 500), '$1,000');
  assert.strictEqual(PR.money('$', -500), '-$1,000');
});
check('progress: schedule + history', () => {
  const p = PR.createProgress({ date: 5, year: 2026 });
  PR.generateYear(p, 1, 1, rngHalf);
  assert.strictEqual(p.show[4], 2);
  assert.strictEqual(p.show[1], 1);
  assert.strictEqual(PR.showName(p, 1, 9), 'Training Session');
  p.show[1] = 1; p.match[1] = 2; p.opponent[1] = 7; p.result[1] = 1;
  p.show[2] = 1; p.match[2] = 2; p.opponent[2] = 8; p.result[2] = -1;
  p.show[3] = 1; p.match[3] = 2; p.opponent[3] = 9; p.result[3] = 1;
  p.show[4] = 2; p.match[4] = 2; p.opponent[4] = 10; p.result[4] = 1;
  assert.strictEqual(PR.winRateHistory(p), 75);
  assert.strictEqual(PR.winStreak(p), 2);
  assert.strictEqual(PR.lastResult(p, 0), 1);
  assert.strictEqual(PR.lastOpponent(p), 10);
});
check('progress: missions + trophies', () => {
  const p = PR.createProgress();
  p.mission = 9; p.missionTarget = 50000;
  assert.strictEqual(PR.missionText(p, 'your', 0, {}), 'amass a bank balance of $50,000');
  p.mission = 41; p.missionTarget = 42; p.fed = 1;
  assert.strictEqual(
    PR.missionText(p, 'your', 0, { charName: (id) => 'Char' + id, beltName: () => 'World' }),
    'crown Char42 as the World Champion');
  p.trophies[1][1] = 1;
  assert.strictEqual(PR.titleTrophies(p), 1);
  assert.strictEqual(PR.hallOfFameRank(p), 0);
});
check('progress: advanceWeek + pickers', () => {
  const p = PR.createProgress({ date: 5, year: 2026 });
  const r = PR.advanceWeek(p, { mode: 1, star: { stat: [0, 55, 60, 60, 60, 80, 75], health: 80, spirit: 40, platform: 0 } });
  assert.strictEqual(r.ok, true);
  assert.strictEqual(r.value.date, 6);
  const g = PR.pickGimmick(p, 6, { mode: 1, star: { id: 1, relationship: [0, 0, 0, 0, 0, 0, 0] }, opp: { id: 2 }, rng: rngHalf });
  assert.ok(Number.isInteger(g) && g >= 0);
  const m = PR.pickMatchType(p, 6, { mode: 1, star: { id: 1, relationship: [0, 0, 0, 0, 0, 0, 0] }, opp: { id: 2 }, rng: rngHalf });
  assert.ok(m >= 1 && m <= 25);
  const a = PR.assignPromo(p, {
    star: { id: 1, gender: 0, health: 100, spirit: 50, contract: 0, stat: [0, 55, 0, 0, 0, 0, 75], relationship: [0, 0, 0, 0, 0, 0, 0] },
    opp: { id: 2, gender: 0, health: 100, spirit: 50, contract: 0, stat: [0, 55, 0, 0, 0, 0, 75], relationship: [0, 0, 0, 0, 0, 0, 0] },
    rng: rngHalf
  });
  assert.strictEqual(a.partial, true);
  assert.strictEqual(a.rivalry, 2);
});

// ---- we-world
const WO = require(path.join(JS, 'we-world.js'));
check('world: locations + crowd + weather', () => {
  assert.strictEqual(WO.locationName(1), 'Classic Arena');
  assert.strictEqual(WO.locationName(1, 'the'), 'the arena');
  assert.strictEqual(WO.locationName(30), 'Location 30');
  assert.strictEqual(WO.locationExists(10), 0);
  assert.strictEqual(WO.locationExists(49), 1);
  assert.strictEqual(WO.locationCost(13), 100);
  assert.strictEqual(WO.lightName(-4), 'Blackout');
  assert.strictEqual(WO.crowdSize(0), 0);
  assert.strictEqual(WO.crowdSize(12000), 1);
  assert.strictEqual(WO.rollWeather(1, 12, rngHalf), 2);
  assert.strictEqual(WO.rollWeather(1, 6, rngZero), 1);
});
check('world: ring geometry (Chebyshev)', () => {
  const ring = WO.measureRing(0.9, 4);
  assert.strictEqual(ring.corners[1].x, 24.75);
  assert.strictEqual(ring.ropes[1].y, 17);
  assert.strictEqual(WO.nearestCorner(20, 20, ring), 1);
  assert.strictEqual(WO.nearestRope(0, 30, ring), 1);
  assert.strictEqual(WO.nearestRopeHeight(13, 1), 1);
  assert.strictEqual(WO.inRingSide(0, 0, 1, ring), 1);
  assert.strictEqual(WO.inRingSide(30, 0, 1, ring), 0);
  assert.strictEqual(WO.chebyshevDist(0, 0, 3, 4), 4);
});
check('world: attendance + arena', () => {
  assert.ok(WO.attendance(1, 5, { mode: 1, fedRating: 90, show: 1, rng: rngHalf }) > 0);
  assert.strictEqual(WO.attendance(9, 5, { mode: 1, fedRating: 65, show: 1, rng: rngHalf }), 0);
  const a = WO.generateArena(1, 4, { mode: 1, fed: 1, show: 2, fedRating: 70, rng: rngHalf });
  assert.strictEqual(a.location, -2);
  assert.strictEqual(a.ringPreset, 12);
  const a9 = WO.generateArena(9, 3, { mode: 1, fed: 9, show: 1, fedRating: 65, rng: rngHalf });
  assert.strictEqual(a9.location, 5);
  assert.strictEqual(a9.ringPreset, 1);
});

// ---- we-atlas
const AT = require(path.join(JS, 'we-atlas.js'));
check('atlas: names + adjacency + topics', () => {
  assert.strictEqual(AT.territoryName(1), 'Alaska');
  assert.strictEqual(AT.territoryName(46), 'Antarctica');
  assert.strictEqual(AT.territoryName(0), 'Parts Unknown');
  assert.strictEqual(AT.adjacency(1, 2), 1);
  assert.strictEqual(AT.adjacency(3, 6), 1); // asymmetric quirk kept
  assert.strictEqual(AT.adjacency(6, 3), 2);
  assert.strictEqual(AT.adjacency(1, 46), 0);
  assert.strictEqual(Object.keys(AT.ADJACENCY).length, 203);
  assert.strictEqual(AT.topicName(1), 'gore');
  assert.strictEqual(AT.topicName(6, 1), 'hot tags');
  assert.strictEqual(AT.topicName(6, -1), 'tag teams');
  assert.strictEqual(AT.topicName(19, -1), 'vanilla midgets');
});
check('atlas: resetMap + counts', () => {
  const a = AT.createAtlas();
  AT.resetMap(a, 0, 0, {
    fedHomes: { 1: 16, 2: 7, 3: 10, 4: 24, 5: 2, 6: 12, 7: 8, 8: 9 },
    attendance: (fed) => 1000 + fed * 100, rng: rngHalf
  });
  assert.strictEqual(a.owner[16], 1);
  assert.strictEqual(a.like[2], 25);
  assert.strictEqual(a.dislike[2], 15);
  assert.ok(a.fans[16] >= 550 && a.fans[16] <= 1100);
  assert.strictEqual(AT.territoryCount(a, 1), 1);
});

// ---- we-savedata
const SD = require(path.join(JS, 'we-savedata.js'));
check('savedata: schema + options round-trip', () => {
  const s = SD.createSaveData();
  assert.strictEqual(s.bestRating, 3000);
  assert.strictEqual(s.backButton, 3);
  const loaded = SD.loadOptions(s).value;
  assert.strictEqual(loaded.weapons, undefined); // dropped on load (faithful)
  SD.saveOptions(s, { difficulty: 3, violence: 4, weapons: 2, maxCast: 20, version: 1.8 });
  assert.strictEqual(s.optLevel, 3);
  assert.strictEqual(s.optLight, 2);
});
check('savedata: save/load progress + unlock repair', () => {
  const s = SD.createSaveData();
  const p = PR.createProgress({ date: 10, year: 2026, bank: 7000 });
  p.show[10] = 1; p.opponent[10] = 5; p.match[10] = 2;
  p.charUnlock = new Array(351).fill(1); p.charUnlock[0] = 0;
  SD.saveProgress(s, p, 1, { wrestler: 42 });
  const p2 = PR.createProgress();
  const r = SD.loadProgress(s, p2, 1, {});
  assert.strictEqual(r.ok, true);
  assert.strictEqual(p2.bank, 7000);
  assert.strictEqual(p2.show[10], 1);
  const s2 = SD.createSaveData();
  s2.charUnlock = new Array(351).fill(0);
  const p3 = PR.createProgress();
  SD.loadProgress(s2, p3, 1, { rng: () => 0.1 });
  assert.strictEqual(p3.charUnlock.slice(1).reduce((a, b) => a + b, 0), 350);
});
check('savedata: migrations + roster validation', () => {
  const s = SD.createSaveData({ optVersion: 1.03 });
  const chars = [null];
  for (let i = 1; i <= 350; i++) {
    chars.push({ id: i, height: 0.9, spirit: 20, promo: 5, fed: 0,
      costume: [null,
        { flesh: [0, 0, 3], texture: [0], shape: [0], r: [0], g: [0], b: [0] },
        { flesh: [0, 0, 0], texture: [0], shape: [0], r: [0], g: [0], b: [0] },
        { flesh: [0, 0, 0], texture: [0], shape: [0], r: [0], g: [0], b: [0] }] });
  }
  chars[1].costume[1].texture[23] = 7;
  const env = { chars, settings: {}, progress: PR.createProgress({ date: 5 }), atlas: null, wrestlerId: 0 };
  const m = SD.applyMigrations(s, env, 1.8).value;
  assert.ok(m.applied.includes(1.04) && m.applied.includes(1.38) && m.applied.includes(1.76));
  assert.strictEqual(chars[5].height, 1);
  assert.strictEqual(chars[1].spirit, 50);
  assert.strictEqual(chars[1].costume[1].texture[23], 0);
  assert.strictEqual(s.optVersion, 1.8);
});

// ---- we-select
const SE = require(path.join(JS, 'we-select.js'));
check('select: fed cycling + roster editor + picks', () => {
  assert.strictEqual(SE.cycleFed(10, 1), 0);
  assert.strictEqual(SE.cycleFed(0, -1), 10);
  assert.strictEqual(SE.canBrowseFeds(3, 1, false), 0);
  assert.strictEqual(SE.canBrowseFeds(3, 1, true), 1);
  assert.strictEqual(SE.canBrowseFeds(2, 2, true), 0);
  const fed = { home: 16, rating: 70, bank: 500000, beltName: ['', 'World', 'Inter', 'Light', 'Tag'] };
  assert.deepStrictEqual(SE.rosterEditorRange('bank', 2000000), { min: 0, max: 2000000, step: 10000, wrap: false });
  SE.stepRosterField(fed, 'rating', 1);
  assert.strictEqual(fed.rating, 71);
  assert.strictEqual(SE.fedMoveKey('0'), 10);
  assert.strictEqual(SE.fedMoveKey('-'), 0);
  assert.strictEqual(SE.cloneKeyAction('P', false), null);
  assert.strictEqual(SE.cloneKeyAction('P', true).action, 'costumes-all');
  const a = { id: 1, team: 0, relationship: [0, 0, 0, 0, 7, 0, 0] };
  const b = { id: 7, team: 0, relationship: [0, 0, 0, 0, 1, 0, 0] };
  SE.relationshipPick(a, b, 7, 2);
  assert.deepStrictEqual(a.relationship, [0, 0, 7, 0, 0, 0, 0]);
  assert.deepStrictEqual(b.relationship, [0, 0, 1, 0, 0, 0, 0]);
  assert.strictEqual(SE.pickOutcome(9, 3, { mode: 2 }).news, 1401);
  assert.strictEqual(SE.backOutScene(1, 2), 15);
});

// ---- bridges (Node harness: wire the ports onto `global` first)
global.WE_COSTUME = CO;
global.WE_CHARACTER = CH;
global.WE_EDITOR = ED;
global.WE_PROGRESS = PR;
global.WE_ROSTER = RO;
global.WE_WORLD = WO;
global.WE_ATLAS = AT;
global.WE_SAVEDATA = SD;
global.WE_MATCH_SETUP = MS;
global.WE_SELECT = SE;
const store = {};
global.localStorage = {
  getItem: (k) => (k in store ? store[k] : null),
  setItem: (k, v) => { store[k] = String(v); },
  removeItem: (k) => { delete store[k]; }
};
check('customize bridge: engine-absent then install + apply', () => {
  const CB = require(path.join(JS, 'we-customize-bridge.js'));
  assert.strictEqual(CB.install().reason, 'engine-absent');
  const providers = {};
  global.BANNON_CUSTOMIZE = {
    enabled: true,
    registerProvider: (kind, p) => { (providers[kind] = providers[kind] || []).push(p); return true; }
  };
  assert.strictEqual(CB.install().ok, true);
  const f = { name: 'Test Fighter' };
  assert.strictEqual(providers.face[0].list(f).length, 35);
  assert.strictEqual(providers.face[0].apply(f, 'we-face-tex-5').ok, true);
  assert.strictEqual(CB.getWeCostume(f).texture[17], 5);
  assert.strictEqual(providers.parts[0].apply(f, 'we-part-23-tex', 999).value, 116);
  assert.strictEqual(providers.body[0].apply(f, 'we-body-height', 1.1).ok, true);
  assert.strictEqual(CB.getWeChar(f).height, 1.1);
  assert.strictEqual(CB.applyVisual(f).reason, 'no-mesh-adapter');
  CB.registerMeshAdapter(() => {});
  assert.strictEqual(CB.applyVisual(f).ok, true);
});
check('godwithin bridge: career lifecycle + save round-trip', () => {
  const GW = require(path.join(JS, 'we-godwithin-bridge.js'));
  assert.strictEqual(GW.status().weReady, true);
  assert.strictEqual(GW.fedName(1), 'Wrestling Revolution');
  GW.setFedMap({ 1: { name: 'Bannon Championship Wrestling', shortName: 'BCW' } });
  assert.strictEqual(GW.fedName(1), 'Bannon Championship Wrestling');
  const started = GW.startCareer({ mode: 1, starName: 'Test Star', difficulty: 0, date: 1, year: 2026 });
  assert.strictEqual(started.ok, true);
  assert.strictEqual(started.value.fed, 9);
  const summary = GW.careerSummary().value;
  assert.strictEqual(summary.bank, 5000);
  assert.strictEqual(summary.dateText, '1st week of January 2026');
  const adv = GW.advanceWeek({});
  assert.strictEqual(adv.ok, true);
  assert.strictEqual(adv.value.date, 2);
  assert.strictEqual(GW.save().ok, true);
  assert.strictEqual(GW.hasSave(), true);
  assert.strictEqual(GW.load().value.date, 2);
  assert.strictEqual(GW.recordResult(1, 1).ok, true);
  assert.strictEqual(GW.clearSave().ok, true);
  assert.strictEqual(GW.careerSummary().reason, 'no-career');
});

console.log('\nALL ' + passed + ' CHECKS PASSED');
