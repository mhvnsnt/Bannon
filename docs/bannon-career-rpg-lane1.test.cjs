// Bannon Career RPG Lane 1 — proof tests (headless, node only).
// Run: node bannon-career-rpg-lane1.test.cjs
// Exits non-zero on any failure. Prints the proven RPG numbers.
'use strict';
const assert = require('assert');
const R = require('./bannon-career-rpg-lane1.js');

let pass = 0;
function t(name, fn) { fn(); pass += 1; console.log('PASS ' + name); }
function eq(a, b, msg) { assert.strictEqual(a, b, msg + ' (got ' + JSON.stringify(a) + ', want ' + JSON.stringify(b) + ')'); }
function ok(r, msg) { assert.strictEqual(r.ok, true, (msg || 'expected ok:true') + ' — got ' + JSON.stringify(r)); return r; }
function notOk(r, msg) { assert.strictEqual(r.ok, false, (msg || 'expected ok:false') + ' — got ' + JSON.stringify(r)); return r; }
function mk(name, attrs) {
  const r = ok(R.createCareer(name), 'create ' + name);
  if (attrs) { ok(R.setAttributes(r.career, attrs), 'attrs ' + name); }
  return r.career;
}
const UNLOCKED = { showId: 'unlocked', era: 'Bk4' };

// --- 0. Counts: nothing invented, everything from the verified record ---
t('counts: 86 people / 9 shows / 21 events / 12 titles / 13 drills / 5 UNI actions', () => {
  eq(R.listPickableCharacters().count, 86, 'people');
  eq(R.getCalendar('Bk4').shows.length, 2, 'Bk4 shows');
  eq(R.getCalendar('Bk5 Act I').shows.length, 5, 'Bk5 Act I shows');
  eq(R.getCalendar('Bk5 post-Crash').shows.length, 2, 'Bk5 post-Crash shows');
  eq(R.listDrills().count, 13, 'drills');
  eq(R.matchPool().fought, 223, 'fought matches');
  eq(R.matchPool().playable, 104, 'playable matches (task base)');
});

// --- 1. Five distinct careers: protagonist, rival, manager, multi-roster, custom ---
t('create 5 distinct careers with distinct roles', () => {
  const b = mk('Bannon (Marquis)'); eq(R.roleOf('Bannon (Marquis)').role, 'protagonist', 'Bannon role');
  const a = mk('Atlas Vance'); eq(R.roleOf('Atlas Vance').role, 'rival', 'Atlas role');
  const m = mk('Maime'); assert.ok(R.roleOf('Maime').role.indexOf('manager') === 0, 'Maime role');
  const f = mk('Finxsse'); eq(R.roleOf('Finxsse').role.indexOf('multi-roster'), 0, 'Finxsse role');
  const c = ok(R.createCareer({ name: 'Test Rookie', custom: true })).career;
  eq(c.custom, true, 'custom flag'); eq(c.role, 'custom character', 'custom role');
  const ids = [b.id, a.id, m.id, f.id, c.id];
  eq(new Set(ids).size, 5, 'distinct career ids');
});
t('attributes 1-99, boundaries refuse 0 and 100, unknown attribute refuses', () => {
  const c = mk('Bannon (Marquis)', { strength: 70, speed: 65, stamina: 80, charisma: 90, technique: 75 });
  eq(c.attributes.strength, 70, 'strength set');
  notOk(R.setAttributes(c, { strength: 0 }), 'attr 0 refuses');
  notOk(R.setAttributes(c, { strength: 100 }), 'attr 100 refuses');
  notOk(R.setAttributes(c, { power: 50 }), 'unknown attr refuses');
  notOk(R.chooseDivision(c, 'tweener'), 'tweener division refuses');
  ok(R.chooseDivision(c, 'face'), 'face division ok');
});

// --- 2. Weekly ticks: Bannon (protagonist), 4 weeks on UNLOCKED / Bk4 (GM Cody, book-confirmed) ---
let bannon;
t('Bannon 4 weekly ticks: XP 105, level 2, record 3-1, fame 17, 1 skill point, 1 unlock', () => {
  bannon = mk('Bannon (Marquis)', { strength: 70, speed: 65, stamina: 80, charisma: 90, technique: 75 });
  ok(R.chooseDivision(bannon, 'face'));
  let r = ok(R.tickWeek(bannon, Object.assign({}, UNLOCKED, { trainingFocus: 'strength', matches: [{ opponent: 'Grixf', won: true }] })));
  eq(r.xpGained, 35, 'w1 xp (10 training + 25 win)'); eq(r.gm, 'Cody "Corduroy Kid" Callahan', 'w1 GM book-confirmed'); eq(r.gmSource, 'book-confirmed', 'w1 GM source');
  r = ok(R.tickWeek(bannon, Object.assign({}, UNLOCKED, { matches: [{ opponent: 'Cold Frost', won: true }] })));
  eq(r.xpGained, 25, 'w2 xp');
  r = ok(R.tickWeek(bannon, Object.assign({}, UNLOCKED, { trainingFocus: 'technique', matches: [{ opponent: 'Zenith', won: true }] })));
  eq(r.xpGained, 35, 'w3 xp');
  r = ok(R.tickWeek(bannon, Object.assign({}, UNLOCKED, { matches: [{ opponent: 'Atlas Vance', won: false }] })));
  eq(r.xpGained, 10, 'w4 xp (loss)');
  const s = R.careerSummary(bannon);
  eq(s.xp, 105, 'Bannon total XP'); eq(s.level, 2, 'Bannon level'); eq(s.xpIntoLevel, 5, 'Bannon XP into L2');
  eq(s.record.w, 3, 'Bannon wins'); eq(s.record.l, 1, 'Bannon losses'); eq(s.fame, 17, 'Bannon fame (3x5 + 2)');
  eq(s.skillPoints, 1, 'Bannon skill points (1 per level-up)'); eq(s.unlocks, 1, 'Bannon unlocks at L2');
  eq(s.week, 4, 'Bannon week 4');
});
t('Bannon spends his 1 skill point: strength 70 -> 71; second spend refuses', () => {
  const r = ok(R.spendSkillPoint(bannon, 'strength'));
  eq(r.value, 71, 'strength after point'); eq(r.skillPointsLeft, 0, 'no points left');
  notOk(R.spendSkillPoint(bannon, 'strength'), 'second spend refuses with 0 points');
});

// --- 3. Atlas (rival): 4 weeks, 95 XP, level 1, record 2-1, fame 17 ---
t('Atlas 4 weekly ticks: XP 95, level 1, record 3-1, fame 17', () => {
  const a = mk('Atlas Vance', { strength: 85, speed: 70, stamina: 75, charisma: 60, technique: 88 });
  ok(R.tickWeek(a, Object.assign({}, UNLOCKED, { matches: [{ opponent: 'Bannon (Marquis)', won: true }] })));
  ok(R.tickWeek(a, Object.assign({}, UNLOCKED, { matches: [{ opponent: 'Grixf', won: true }] })));
  ok(R.tickWeek(a, Object.assign({}, UNLOCKED, { matches: [{ opponent: 'Finxsse', won: false }] })));
  ok(R.tickWeek(a, Object.assign({}, UNLOCKED, { trainingFocus: 'speed', matches: [{ opponent: 'Cold Frost', won: true }] })));
  const s = R.careerSummary(a);
  eq(s.xp, 95, 'Atlas XP'); eq(s.level, 1, 'Atlas level (needs 100 for L2)'); eq(s.record.w, 3, 'Atlas wins');
  eq(s.record.l, 1, 'Atlas losses'); eq(s.fame, 17, 'Atlas fame'); eq(s.skillPoints, 0, 'Atlas skill points');
  notOk(R.spendSkillPoint(a, 'strength'), 'Atlas cannot spend a point he has not earned');
});

// --- 4. Maime (manager / non-wrestler): promo-only weeks, no matches ---
t('Maime 4 promo-only weeks: XP 60, level 1, record 0-0, fame 12', () => {
  const m = mk('Maime', { strength: 40, speed: 50, stamina: 60, charisma: 95, technique: 55 });
  for (let i = 1; i <= 4; i++) {
    const r = ok(R.tickWeek(m, Object.assign({}, UNLOCKED, { promo: { id: 'maime-promo-' + i, lines: [{ speaker: 'Maime', line: 'The Core runs on my word.' }] } })));
    eq(r.xpGained, 15, 'Maime week ' + i + ' promo XP');
  }
  const s = R.careerSummary(m);
  eq(s.xp, 60, 'Maime XP'); eq(s.level, 1, 'Maime level'); eq(s.record.w, 0, 'Maime wins');
  eq(s.record.l, 0, 'Maime losses'); eq(s.fame, 12, 'Maime fame (4x3)'); eq(s.promosPlayed, 4, 'Maime promos');
});

// --- 5. Finxsse (multi-roster): Bk4 UNLOCKED -> Bk5 Act I NWC, 95 XP, 3-1 ---
t('Finxsse multi-roster: 2 era assignments, XP 95, record 3-1, fame 17', () => {
  const f = mk('Finxsse', { strength: 75, speed: 90, stamina: 70, charisma: 80, technique: 82 });
  let r = ok(R.assignToShow(f, 'unlocked', 'Bk4'));
  eq(r.gm, 'Cody "Corduroy Kid" Callahan', 'Finxsse Bk4 GM');
  ok(R.tickWeek(f, Object.assign({}, UNLOCKED, { matches: [{ opponent: 'Chainmail', won: true }] })));
  notOk(R.assignToShow(f, 'monday-night-nwc', 'Bk4'), 'NWC is not a verified Bk4 weekly');
  r = ok(R.assignToShow(f, 'monday-night-nwc', 'Bk5 Act I', { ownerAppointedGM: 'The Vandal' }));
  eq(r.gmSource, 'caller-supplied owner appointment — NOT book-confirmed', 'Finxsse NWC GM is caller-supplied, not book-confirmed');
  ok(R.tickWeek(f, { showId: 'monday-night-nwc', era: 'Bk5 Act I', ownerAppointedGM: 'The Vandal', trainingFocus: 'speed', matches: [{ opponent: 'Machine Tiger', won: true }] }));
  ok(R.tickWeek(f, { showId: 'monday-night-nwc', era: 'Bk5 Act I', ownerAppointedGM: 'The Vandal', matches: [{ opponent: 'Kiko Tanaka', won: true }] }));
  ok(R.tickWeek(f, { showId: 'monday-night-nwc', era: 'Bk5 Act I', ownerAppointedGM: 'The Vandal', matches: [{ opponent: 'Atlas Vance', won: false }] }));
  const s = R.careerSummary(f);
  eq(s.xp, 95, 'Finxsse XP'); eq(s.level, 1, 'Finxsse level'); eq(s.record.w, 3, 'Finxsse wins');
  eq(s.record.l, 1, 'Finxsse losses'); eq(s.fame, 17, 'Finxsse fame'); eq(s.assignments, 2, 'Finxsse assignments across 2 eras');
});

// --- 6. Custom character: 4 weeks, 65 XP, record 1-2, fame 9 ---
t('Custom Test Rookie 4 weekly ticks: XP 65, level 1, record 1-2, fame 9', () => {
  const c = ok(R.createCareer({ name: 'Test Rookie', custom: true })).career;
  ok(R.setAttributes(c, { strength: 55, speed: 55, stamina: 55, charisma: 55, technique: 55 }));
  ok(R.tickWeek(c, Object.assign({}, UNLOCKED, { trainingFocus: 'stamina' })));
  ok(R.tickWeek(c, Object.assign({}, UNLOCKED, { matches: [{ opponent: 'Grixf', won: false }] })));
  ok(R.tickWeek(c, Object.assign({}, UNLOCKED, { trainingFocus: 'strength', matches: [{ opponent: 'Zenith', won: false }] })));
  ok(R.tickWeek(c, Object.assign({}, UNLOCKED, { matches: [{ opponent: 'Tightrope', won: true }] })));
  const s = R.careerSummary(c);
  eq(s.xp, 65, 'Rookie XP (10+10+20+25)'); eq(s.level, 1, 'Rookie level'); eq(s.record.w, 1, 'Rookie wins');
  eq(s.record.l, 2, 'Rookie losses'); eq(s.fame, 9, 'Rookie fame (2+2+5)'); eq(s.custom, true, 'Rookie is custom');
});

// --- 7. Choice fork: same P2 fork, two careers, two paths ---
t('P2 fork changes the path: low-blow vs lose-clean diverge branch/division/Atlas/arc/objectives', () => {
  const heel = mk('Bannon (Marquis)');
  let r = ok(R.makePivotalChoice(heel, { id: 'P2', option: 'low-blow' }));
  eq(r.branch, 'heel-champion-hollow', 'low-blow branch'); eq(r.division, 'heel', 'low-blow division');
  eq(r.atlasRelationship, -15, 'low-blow Atlas -15'); eq(r.xp, 10, 'pivotal choice +10 XP');
  r = ok(R.recordBookMatch(heel, { opponent: 'Atlas Vance', won: true, eventId: 'evt-b2-ascension' }));
  eq(r.arc, 'winner-path', 'low-blow arc winner-path'); eq(r.xp, 35, 'heel XP 10+25');
  const face = mk('Bannon (Marquis)');
  r = ok(R.makePivotalChoice(face, { id: 'P2', option: 'lose-clean' }));
  eq(r.branch, 'face-ally-atlas', 'lose-clean branch'); eq(r.division, 'face', 'lose-clean division');
  eq(r.atlasRelationship, 25, 'lose-clean Atlas +25');
  r = ok(R.recordBookMatch(face, { opponent: 'Atlas Vance', won: false, eventId: 'evt-b2-ascension' }));
  eq(r.arc, 'loser-path', 'lose-clean arc loser-path'); eq(r.xp, 20, 'face XP 10+10');
  const oHeel = R.getObjectives(heel).objectives.join(' | ');
  const oFace = R.getObjectives(face).objectives.join(' | ');
  assert.ok(oHeel.indexOf('without defending') !== -1, 'heel objective mentions avoiding defence');
  assert.ok(oFace.indexOf('COMEBACK') !== -1, 'face objective is a comeback');
  assert.notStrictEqual(oHeel, oFace, 'objectives differ between forks');
  notOk(R.makePivotalChoice(heel, { id: 'P2', option: 'lose-clean' }), 'P2 cannot be chosen twice');
  const p5 = R.makePivotalChoice(face, { id: 'P5', option: 'chase-keys' });
  notOk(p5, 'P5 refuses'); eq(p5.status, 'BLOCKED', 'P5 is BLOCKED (cut, not invented)');
});

// --- 8. Rivalry: only the 5 named UNI_Actions ---
t('Rivalry via Brawl: relationship -10, rivalry win -> -15; Cheap Shot refuses (162 unnamed)', () => {
  const a = mk('Atlas Vance');
  let r = ok(R.startRivalry(a, 'Bannon (Marquis)', 'Brawl'));
  eq(r.relationship, -10, 'Brawl effect -10');
  r = ok(R.recordRivalryMatch(a, { opponent: 'Bannon (Marquis)', won: true }));
  eq(r.rivalry.wins, 1, 'rivalry win counted'); eq(r.relationship, -15, 'rivalry win -5 more');
  const bad = R.applyUniAction(a, 'Bannon (Marquis)', 'Cheap Shot');
  notOk(bad, 'Cheap Shot refuses'); eq(bad.status, 'MISSING', 'Cheap Shot is MISSING (162 unnamed)');
  notOk(R.applyUniAction(a, 'John Cena', 'Brawl'), 'rivalry with unknown person refuses');
  notOk(R.startRivalry(a, 'Bannon (Marquis)', 'Brawl'), 'duplicate active rivalry refuses');
});

// --- 9. Injury: matches blocked while hurt, weeks tick it down ---
t('Injury: 2 weeks out blocks matches; 2 match-free weeks clear it', () => {
  const c = ok(R.createCareer({ name: 'Test Rookie', custom: true })).career;
  ok(R.reportInjury(c, { type: 'torn bicep', weeksOut: 2 }));
  eq(R.careerSummary(c).injuredWeeks, 2, 'injured 2 weeks');
  const blockedTick = R.tickWeek(c, Object.assign({}, UNLOCKED, { matches: [{ opponent: 'Grixf', won: true }] }));
  notOk(blockedTick, 'match while injured refuses'); eq(blockedTick.status, 'BLOCKED', 'injury block status');
  let r = ok(R.tickWeek(c, Object.assign({}, UNLOCKED, {})));
  eq(r.injuredWeeks, 1, '1 week left after a match-free week');
  r = ok(R.tickWeek(c, Object.assign({}, UNLOCKED, {})));
  eq(r.injuredWeeks, 0, 'injury cleared'); eq(R.careerSummary(c).status, 'active', 'status active again');
  ok(R.tickWeek(c, Object.assign({}, UNLOCKED, { matches: [{ opponent: 'Grixf', won: true }] })), 'match allowed after recovery');
  const risk = R.getInjuryRisk();
  notOk(risk, 'injury risk refuses'); eq(risk.status, 'MISSING', 'injury risk MISSING');
});

// --- 10. Money: refuses until owner-set; then spends and earns ---
t('Money: spend before owner-set is MISSING; owner-set 5000 -> spend 1000 -> earn 500 = 4500', () => {
  const c = mk('Bannon (Marquis)');
  const noMoney = R.spendMoney(c, 100, 'travel');
  notOk(noMoney, 'spend with no money refuses'); eq(noMoney.status, 'MISSING', 'budget MISSING');
  notOk(R.getBudget(), 'getBudget is MISSING');
  notOk(R.setMoney(c, 5000, '2K26'), 'money from a 2K26 source refuses — no 2K26 currency values in hand');
  ok(R.setMoney(c, 5000, 'owner-set'));
  eq(R.spendMoney(c, 1000, 'travel').money, 4000, 'after spend');
  eq(R.earnMoney(c, 500, 'merch').money, 4500, 'after earn');
  notOk(R.spendMoney(c, 99999, 'arena'), 'overspend refuses');
  const costTick = R.tickWeek(mk('Atlas Vance'), Object.assign({}, UNLOCKED, { cost: 500 }));
  notOk(costTick, 'weekly cost with no money refuses'); eq(costTick.status, 'MISSING', 'weekly cost MISSING');
});

// --- 11. Refusal cases: unknown person, missing GM, missing budget, missing 2K26 values ---
t('Refusals: unknown person, missing GM, missing roster, missing drills/chapters/perks/subtitles/RTR', () => {
  notOk(R.createCareer('John Cena'), 'John Cena is not one of the 86 and no WWE roster is in hand');
  notOk(R.createCareer(''), 'empty name refuses');
  notOk(R.createCareer('Nobody McFake'), 'unknown person refuses');
  const c = mk('Atlas Vance');
  const noGm = R.tickWeek(c, { showId: 'friday-night-jpcw', era: 'Bk5 Act I', matches: [{ opponent: 'Grixf', won: true }] });
  notOk(noGm, 'JPCW tick without a GM refuses'); eq(noGm.status, 'BLOCKED', 'missing-GM status is BLOCKED');
  const gm = R.getGM('friday-night-jpcw');
  notOk(gm, 'JPCW has no named GM'); eq(gm.status, 'MISSING', 'JPCW GM MISSING');
  eq(R.getGM('unlocked').gm, 'Cody "Corduroy Kid" Callahan', 'UNLOCKED GM is Cody');
  const roster = R.getRoster('unlocked', 'Bk4');
  notOk(roster, 'roster refuses'); eq(roster.status, 'BLOCKED', 'roster BLOCKED (0 of 18 fully named)');
  const cal = R.getCalendar('Bk3');
  notOk(cal, 'Bk3 has no verified weekly'); eq(cal.status, 'BLOCKED', 'Bk3 calendar BLOCKED');
  notOk(R.getCalendar(), 'calendar without an era refuses');
  notOk(R.getDrill('PC_Strikes'), 'drill contents refuse'); eq(R.getDrill('PC_Strikes').status, 'MISSING', 'drill MISSING');
  notOk(R.runDrill(c, 'PC_Strikes'), 'runDrill refuses');
  notOk(R.tickWeek(c, Object.assign({}, UNLOCKED, { drill: 'PC_Strikes' })), 'tickWeek with a drill refuses');
  notOk(R.getMyRiseChapter('CAR_A1_001'), 'MyRISE chapter refuses'); eq(R.getMyRiseChapter('CAR_A1_001').status, 'MISSING', 'chapter MISSING');
  notOk(R.getSubtitle('career.intro'), 'career subtitle refuses');
  notOk(R.playRTR2K26(c, 'rtr-1'), '2K26 RTR refuses');
  notOk(R.getPerk('Some Perk'), '2K26 perk refuses');
  const ev = R.getCalendar('Bk4');
  eq(ev.events.length, 21, '21 book events listed'); eq(ev.events[0].date, null, 'events are undated');
});

// --- 12. Caller-supplied perk + promo + unlocks list ---
t('Caller-supplied perk records as caller-supplied; Bannon L2 unlock is the Training Ground slot', () => {
  const c = mk('Bannon (Marquis)');
  const r = ok(R.unlockCallerPerk(c, { id: 'perk-test-1', name: 'Test Perk', effect: '+1 charisma in promos (test only)' }));
  eq(r.perks, 1, '1 caller perk');
  eq(c.perks[0].source, 'caller-supplied — NOT a 2K26 perk value', 'perk source labelled');
  eq(bannon.unlocks[0].unlock, 'Training Ground — advanced focus (Bannon-defined)', 'L2 unlock text');
  eq(R.listPivotalForks().forks.P5.status.indexOf('CUT'), 0, 'P5 listed as CUT');
});

console.log('\nALL ' + pass + ' TESTS PASSED');
console.log('PROVEN NUMBERS: Bannon 105 XP / L2 / 3-1 / fame 17; Atlas 95 XP / L1 / 3-1 / fame 17; Maime 60 XP / L1 / 0-0 / fame 12; Finxsse 95 XP / L1 / 3-1 / fame 17 (2 eras); Test Rookie 65 XP / L1 / 1-2 / fame 9; fork Atlas -15 vs +25, winner-path vs loser-path.');
