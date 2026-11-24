// Bannon Hair + Beard Growth + Hair vs Hair — proof tests (headless, node only).
// Run: node bannon-hair-growth.test.cjs
// Exits non-zero on any failure. Prints the proven growth numbers.
// RDR2 CURVE (2026-11-22 wiring lane): the old linear 1.0/1.2 mm/day rate
// is gone. Days per stage 2,2,4,8,12,20,20; advanceDays BANKS days only;
// applyFade spends one stage-step per fade; beard stalls at long-beard
// and needs tonic (x2/x4/x8) for very-long-beard.
'use strict';
const assert = require('assert');
const R = require('./BANNON_HAIR_GROWTH.js');

let pass = 0;
function t(name, fn) { fn(); pass += 1; console.log('PASS ' + name); }
function eq(a, b, msg) { assert.strictEqual(a, b, msg + ' (got ' + JSON.stringify(a) + ', want ' + JSON.stringify(b) + ')'); }
function ok(r, msg) { assert.strictEqual(r.ok, true, (msg || 'expected ok:true') + ' — got ' + JSON.stringify(r)); return r; }
function notOk(r, msg) { assert.strictEqual(r.ok, false, (msg || 'expected ok:false') + ' — got ' + JSON.stringify(r)); return r; }
function mk(id, opts) {
  const o = Object.assign({ id: id, name: id }, opts || {});
  return ok(R.createCharacterHair(o), 'create ' + id).character;
}
function sessionWith(mode, chars) {
  const s = ok(R.createModeSession(mode), 'session ' + mode).session;
  (chars || []).forEach(function (c) { ok(R.registerCharacter(s, c), 'register ' + c.id); });
  return s;
}
// Bank days then spend them one stage-step per fade.
function grow(c, days, fades, fadeKind) {
  ok(R.advanceDays(c, days), 'bank ' + days + 'd');
  for (let i = 0; i < fades; i++) { ok(R.applyFade(c, fadeKind || 'sleep'), 'fade ' + (i + 1)); }
  return c;
}
function hs(c) { return ok(R.describeHair(c)).hairStage; }
function bs(c) { return ok(R.describeHair(c)).beardStage; }

// --- 1. Defaults + stages ---
t('defaults: short hair 15mm / clean-shaven, RDR2 curve tables, fresh banks at 0', () => {
  const c = mk('bannon');
  const d = ok(R.describeHair(c));
  eq(d.hairMm, 15, 'default hair 15mm'); eq(d.hairStage, 'short', 'default hair stage short');
  eq(d.beardMm, 0, 'default beard 0'); eq(d.beardStage, 'clean-shaven', 'default beard stage');
  eq(d.hairStyleId, 'short-crop', 'default style'); eq(d.naturalColor, 'brown', 'default natural colour');
  eq(R.HAIR_STAGES.length, 6, '6 hair stages'); eq(R.BEARD_STAGES.length, 6, '6 beard stages');
  eq(R.RDR2_DAYS_PER_STAGE.join(','), '2,2,4,8,12,20,20', 'RDR2 days per stage 2,2,4,8,12,20,20');
  eq(R.HAIR_STAGE_DAYS.join(','), '2,2,4,8,12', 'hair stage days 2,2,4,8,12');
  eq(R.BEARD_STAGE_DAYS.join(','), '2,2,4,8', 'beard natural stage days 2,2,4,8');
  eq(R.BEARD_STALL.naturalCapStageId, 'long-beard', 'beard stalls at long-beard');
  eq(R.TONIC_MULTIPLIERS[1], 2, 'tonic 1 dose x2'); eq(R.TONIC_MULTIPLIERS[2], 4, 'tonic 2 doses x4'); eq(R.TONIC_MULTIPLIERS[3], 8, 'tonic 3 doses x8');
  eq(d.pendingHairDays, 0, 'fresh pending hair bank 0'); eq(d.pendingBeardDays, 0, 'fresh pending beard bank 0');
  eq(d.tonicDoses, 0, 'fresh tonic 0'); eq(d.fades, 0, 'fresh fades 0'); eq(d.pomadeDaysLeft, 0, 'fresh pomade 0');
  assert.ok(R.GROWTH.source.indexOf('RDR2') === 0, 'curve source labelled RDR2');
  assert.ok(!('scalpMmPerDay' in R.GROWTH), 'linear scalpMmPerDay is gone');
  assert.ok(!('beardMmPerDay' in R.GROWTH), 'linear beardMmPerDay is gone');
});
t('create refuses bad length / unknown style / unknown colour', () => {
  notOk(R.createCharacterHair({ id: 'x', hairMm: -1 }), 'negative hair refuses');
  notOk(R.createCharacterHair({ id: 'x', hairMm: 301 }), 'hair over cap refuses');
  notOk(R.createCharacterHair({ id: 'x', beardMm: 151 }), 'beard over cap refuses');
  notOk(R.createCharacterHair({ id: 'x', hairStyleId: 'afro' }), 'unknown hair style refuses');
  notOk(R.createCharacterHair({ id: 'x', hairMm: 15, hairStyleId: 'long' }), 'long style on short hair refuses');
  notOk(R.createCharacterHair({ id: 'x', naturalColor: 'ultraviolet' }), 'unknown colour refuses');
  notOk(R.createCharacterHair({}), 'no id/name refuses');
});

// --- 2. RDR2 growth: bank days, spend one step per fade ---
t('RDR2 curve: shaved->buzz 2d, short 4d, medium 8d, long 16d, very-long 28d (one step per fade)', () => {
  const c = mk('grower', { hairMm: 0, hairStyleId: 'bald', beardMm: 0 });
  let r = ok(R.advanceDays(c, 2));
  eq(r.hairStage, 'bald', 'banking 2d changes NOTHING until a fade');
  eq(r.pendingHairDays, 2, '2 days banked');
  r = ok(R.applyFade(c, 'sleep'));
  eq(r.hairStage, 'buzz', 'buzz after 1 fade'); eq(r.beardStage, 'stubble', 'stubble after 1 fade');
  eq(r.stepsTaken.join(','), 'hair:bald->buzz,beard:clean-shaven->stubble', 'one step per track per fade');
  grow(c, 2, 1);
  eq(c.hairMm, 15, 'hair 15mm at 4d total'); eq(hs(c), 'short', 'short at 4d');
  eq(c.beardMm, 10, 'beard 10mm at 4d'); eq(bs(c), 'short-beard', 'short beard at 4d');
  grow(c, 4, 1);
  eq(c.hairMm, 60, 'hair 60mm at 8d'); eq(hs(c), 'medium', 'medium at 8d');
  eq(c.beardMm, 30, 'beard 30mm at 8d'); eq(bs(c), 'medium-beard', 'medium beard at 8d');
  grow(c, 8, 1);
  eq(c.hairMm, 150, 'hair 150mm at 16d'); eq(hs(c), 'long', 'long at 16d');
  eq(c.beardMm, 80, 'beard 80mm at 16d'); eq(bs(c), 'long-beard', 'long beard at 16d');
  eq(c.day, 16, 'day counter 16'); eq(c.fades, 4, '4 fades taken');
});
t('fade rule: 100 banked days still buys ONE step per fade; unknown fade kind refuses', () => {
  const c = mk('patient', { hairMm: 0, hairStyleId: 'bald', beardMm: 0 });
  ok(R.advanceDays(c, 100));
  const r = ok(R.applyFade(c, 'match-end'));
  eq(r.hairStage, 'buzz', '100 banked days = still only buzz after one fade');
  eq(r.pendingHairDays, 98, '98 days stay banked');
  eq(c.hairMm, 3, 'hair 3mm after one fade');
  notOk(R.applyFade(c, 'mid-match'), 'mid-match is not a fade kind');
  notOk(R.applyFade(c, 'shower'), 'shower is not a fade kind');
  notOk(R.applyFade(null, 'sleep'), 'null character refuses');
  // At the cap a fade spends nothing and changes nothing.
  const top = mk('top', { hairMm: 300, hairStyleId: 'very-long', beardMm: 80, beardStyleId: 'long-beard' });
  ok(R.advanceDays(top, 50));
  const r2 = ok(R.applyFade(top, 'sleep'));
  eq(r2.stepsTaken.length, 0, 'no step at the hair cap and a stalled beard');
  eq(top.hairMm, 300, 'hair stays capped at 300');
});
t('beard stall: long-beard is the natural cap; tonic x2/x4/x8 unlocks very-long-beard, then is spent', () => {
  const c = mk('beardy', { hairMm: 0, hairStyleId: 'bald', beardMm: 0 });
  grow(c, 16, 4); // hair long, beard long-beard
  eq(bs(c), 'long-beard', 'beard at long-beard after 16d');
  ok(R.advanceDays(c, 20));
  const stalled = ok(R.applyFade(c, 'sleep'));
  eq(stalled.beardStage, 'long-beard', 'no tonic = beard stays stalled');
  eq(stalled.tonicUsed, false, 'no tonic used');
  eq(ok(R.daysNeededForNext('beard', c)).tonicRequired, true, 'next beard step reports tonicRequired');
  notOk(R.applyTonic(c, 0), '0 tonic doses refuses');
  notOk(R.applyTonic(c, 4), '4 tonic doses refuses');
  let tr = ok(R.applyTonic(c, 1));
  eq(tr.multiplier, 2, '1 dose = x2');
  eq(ok(R.daysNeededForNext('beard', c)).days, 10, 'stalled step at x2 = 10 days');
  const freed = ok(R.applyFade(c, 'sleep'));
  eq(freed.beardStage, 'very-long-beard', 'tonic unlocks very-long-beard');
  eq(freed.beardMm, 150, 'beard capped at 150mm');
  eq(freed.tonicUsed, true, 'tonic spent on the step');
  eq(c.tonicDoses, 0, 'tonic doses reset after the step');
  // Tonic also halves a normal step: 2 doses on a bald head, buzz in 1 banked day.
  const d = mk('tonic-hair', { hairMm: 0, hairStyleId: 'bald', beardMm: 0 });
  ok(R.applyTonic(d, 2));
  eq(ok(R.daysNeededForNext('hair', d)).days, 1, 'bald->buzz at x4 = ceil(2/4) = 1 day');
  ok(R.advanceDays(d, 1));
  ok(R.applyFade(d, 'sleep'));
  eq(hs(d), 'buzz', 'buzz after 1 banked day on x4 tonic');
  eq(d.tonicDoses, 0, 'tonic spent');
});
t('growth caps at 300mm hair / 150mm beard; advanceDays refuses bad input', () => {
  const c = mk('cap', { hairMm: 295, hairStyleId: 'long', beardMm: 148, beardStyleId: 'long-beard' });
  const r = ok(R.advanceDays(c, 100));
  eq(r.hairMm, 295, 'banking changes nothing');
  eq(r.stagesChanged.length, 0, 'no stage change from banking');
  const f = ok(R.applyFade(c, 'sleep'));
  eq(f.hairMm, 300, 'hair capped 300 after the fade'); eq(f.beardMm, 148, 'stalled beard unchanged');
  eq(f.stepsTaken.join(','), 'hair:long->very-long', 'stage change recorded on the fade');
  notOk(R.advanceDays(c, -1), 'negative days refuse');
  notOk(R.advanceDays(c, 1.5), 'fractional days refuse');
  notOk(R.advanceDays(c, 3651), 'over-10-years refuse');
  notOk(R.advanceDays(null, 1), 'null character refuses');
});
t('daysToStage + regrowth table from bald (RDR2 cumulative days)', () => {
  const c = mk('timer', { hairMm: 0, hairStyleId: 'bald', beardMm: 0 });
  eq(ok(R.daysToStage(c, 'hair', 'medium')).days, 8, '8d to medium hair');
  eq(ok(R.daysToStage(c, 'hair', 'very-long')).days, 28, '28d to very-long hair');
  eq(ok(R.daysToStage(c, 'beard', 'short-beard')).days, 4, '4d to short beard');
  eq(ok(R.daysToStage(c, 'beard', 'long-beard')).days, 16, '16d to long beard');
  const vl = ok(R.daysToStage(c, 'beard', 'very-long-beard'));
  eq(vl.tonicRequired, true, 'very-long beard needs tonic');
  eq(vl.tonicDays.x2, 10, 'tonic x2 stalled step 10d'); eq(vl.tonicDays.x4, 5, 'x4 5d'); eq(vl.tonicDays.x8, 3, 'x8 3d');
  eq(ok(R.daysToStage(c, 'hair', 'bald')).days, 0, 'already bald = 0d');
  eq(ok(R.daysToStage(c, 'hair', 'bald')).alreadyThere, true, 'alreadyThere flag');
  notOk(R.daysToStage(c, 'hair', 'afro'), 'unknown stage refuses');
  notOk(R.daysToStage(c, 'moustache', 'short'), 'unknown kind refuses');
  const g = ok(R.regrowthTable(0, 0));
  eq(g.hairDaysFromMm.buzz, 2, 'regrow buzz 2d'); eq(g.hairDaysFromMm.short, 4, 'regrow short 4d');
  eq(g.hairDaysFromMm.medium, 8, 'regrow medium 8d'); eq(g.hairDaysFromMm.long, 16, 'regrow long 16d');
  eq(g.hairDaysFromMm['very-long'], 28, 'regrow very-long 28d');
  eq(g.beardDaysFromMm['long-beard'], 16, 'regrow long beard 16d');
  eq(g.beardDaysFromMm['very-long-beard'].tonicRequired, true, 'regrow very-long beard needs tonic');
  eq(g.beardDaysFromMm['very-long-beard'].tonicDays.x2, 10, 'tonic x2 10d');
});
t('Witcher freeze (§2c, concurrent lane): a NAMED style locks the track; letItGrow / clean shave restarts it', () => {
  const c = mk('frozen', { hairMm: 60, hairStyleId: 'medium', beardMm: 30, beardStyleId: 'full-beard' });
  ok(R.trimBeard(c, 'goatee'));
  eq(c.growthFrozenBeard, true, 'goatee (named look) freezes beard growth');
  eq(c.growthFrozenHair, false, 'hair not frozen by a beard trim');
  grow(c, 8, 1);
  eq(c.beardMm, 10, 'frozen beard does not grow on fades');
  eq(c.hairMm, 150, 'unfrozen hair still grows');
  ok(R.letItGrow(c, 'beard'));
  eq(c.growthFrozenBeard, false, 'letItGrow lifts the freeze');
  grow(c, 8, 1);
  eq(c.beardMm, 30, 'beard grows again after letItGrow');
  const h = mk('frozen-hair', { hairMm: 150, hairStyleId: 'long' });
  ok(R.cutHair(h, 'mohawk'));
  eq(h.growthFrozenHair, true, 'mohawk (named look) freezes hair growth');
  ok(R.shaveHead(h));
  eq(h.growthFrozenHair, false, 'clean shave lifts the freeze');
  notOk(R.freezeGrowth(c, 'moustache'), 'bad freeze kind refuses');
  notOk(R.letItGrow(c, 'all'), 'bad letItGrow kind refuses');
});
t('RDR2 beard zones (§2c): trim one zone down, it regrows on fades; bald-start audit (§2d)', () => {
  const c = mk('zones', { hairMm: 15, beardMm: 30, beardStyleId: 'full-beard' });
  let r = ok(R.trimBeardZone(c, 'mustache', 5));
  eq(r.beardZones.mustacheMm, 5, 'mustache trimmed to 5mm');
  eq(c.beardMm, 30, 'overall beard stays 30mm (longest zone sets the stage)');
  notOk(R.trimBeardZone(c, 'mustache', 10), 'cannot trim a zone UP');
  notOk(R.trimBeardZone(c, 'soul', 5), 'unknown zone refuses');
  grow(c, 8, 1);
  eq(c.beardZones.mustacheMm, 5, 'trimmed zone stays behind on the fade');
  eq(c.beardMm, 80, 'overall beard grew to long-beard');
  const counts = ok(R.baldStartCounts());
  eq(counts.totalBookNamed, 86, '86 book-named characters audited');
  eq(counts.scalp.neverGrows, 0, '0 book-named scalp never-grows (no book evidence)');
  eq(counts.beard.neverGrows, 0, '0 book-named beard never-grows');
  const a = ok(R.classifyBaldStart('Finn Balor'));
  assert.ok(['can-grow', 'unknown', 'never-grows'].indexOf(a.scalp) !== -1, 'audit returns a known rule');
  notOk(R.setBaldStartRule(c, 'scalp', 'never-grows', 'test'), 'cannot set never-grows while hair exists');
});
t('pomade: barber 5 days, self 2 days, counts down on advanceDays', () => {
  const c = mk('slick', { hairMm: 60, hairStyleId: 'medium' });
  let r = ok(R.applyPomade(c, 'barber'));
  eq(r.pomadeDaysLeft, 5, 'barber pomade 5 days');
  ok(R.advanceDays(c, 3));
  eq(c.pomadeDaysLeft, 2, '3 days used, 2 left');
  ok(R.advanceDays(c, 2));
  eq(c.pomadeDaysLeft, 0, 'pomade expired'); eq(c.pomadeSource, null, 'pomade source cleared');
  r = ok(R.applyPomade(c, 'self'));
  eq(r.pomadeDaysLeft, 2, 'self pomade 2 days');
  notOk(R.applyPomade(c, 'salon'), 'unknown pomade source refuses');
  notOk(R.applyPomade(null, 'barber'), 'null character refuses');
});

// --- 3. Barber ---
t('barber: cut reduces length and resets the bank, too-short refuses, shave resets to 0', () => {
  const c = mk('barber', { hairMm: 60, hairStyleId: 'medium', beardMm: 30, beardStyleId: 'full-beard' });
  ok(R.advanceDays(c, 5));
  let r = ok(R.cutHair(c, 'buzz'));
  eq(r.fromMm, 60, 'cut from 60'); eq(r.toMm, 3, 'cut to 3'); eq(c.hairStyleId, 'buzz', 'style buzz');
  eq(c.pendingHairDays, 0, 'cut resets the banked days');
  notOk(R.cutHair(c, 'long'), 'cannot cut UP to long from 3mm');
  notOk(R.cutHair(c, 'afro'), 'unknown style refuses');
  r = ok(R.trimBeard(c, 'goatee'));
  eq(r.toMm, 10, 'goatee trims to 10mm');
  notOk(R.trimBeard(c, 'long-beard'), 'cannot trim UP to long beard');
  r = ok(R.shaveBeard(c));
  eq(r.toMm, 0, 'shave beard to 0'); eq(c.beardStyleId, 'clean-shaven', 'beard style reset');
  r = ok(R.shaveHead(c));
  eq(r.toMm, 0, 'shave head to 0'); eq(c.hairStyleId, 'bald', 'hair style bald');
  eq(c.history.length, 5, '5 history events (cut, goatee trim + its freeze event, shave beard, shave head)');
});
t('barber: dye + remove dye, dye refuses natural/unknown', () => {
  const c = mk('dyer', { hairMm: 15, beardMm: 10, beardStyleId: 'short-beard' });
  let r = ok(R.dyeHair(c, 'blue'));
  eq(r.to, 'blue', 'hair dyed blue'); eq(c.hairColor, 'blue', 'hair colour blue');
  r = ok(R.dyeBeard(c, 'red'));
  eq(c.beardColor, 'red', 'beard dyed red');
  notOk(R.dyeHair(c, 'natural'), "dye 'natural' refuses (use removeDye)");
  notOk(R.dyeHair(c, 'ultraviolet'), 'unknown dye refuses');
  r = ok(R.removeDye(c));
  eq(r.to, 'brown', 'dye removed back to natural brown');
  eq(c.hairColor, 'brown', 'hair back to natural'); eq(c.beardColor, 'brown', 'beard back to natural');
  eq(R.listHairStyles().count, 10, '10 hair styles'); eq(R.listBeardStyles().count, 10, '10 beard styles');
  eq(R.listDyeColors().count, 11, '11 dye colours');
  assert.ok(R.listHairStyles().source.indexOf('Bannon-original') === 0, 'styles labelled Bannon-original');
});
t('barberVisit: validate-first — a failing visit applies nothing', () => {
  const c = mk('visit', { hairMm: 15, hairStyleId: 'short-crop', beardMm: 0 });
  let r = ok(R.barberVisit(c, { hairStyleId: 'buzz', dyeHair: 'purple' }));
  eq(r.applied.length, 2, '2 ops applied'); eq(c.hairMm, 3, 'buzz cut applied'); eq(c.hairColor, 'purple', 'dye applied');
  const before = JSON.stringify(c);
  notOk(R.barberVisit(c, { hairStyleId: 'long', dyeHair: 'green' }), 'visit with impossible cut refuses');
  eq(JSON.stringify(c), before, 'failed visit changed nothing (no dye either)');
  notOk(R.barberVisit(c, {}), 'empty visit refuses');
});

// --- 4. Attire slots ---
t('attire: 2K26 base VERIFIED — 2 attire slots per superstar, 200 CAS slots, 2000 image slots', () => {
  const base = ok(R.getAttireBase());
  eq(base.baseSlotCount2K26, 2, '2K26 base slot count is 2 (in-ring + entrance)');
  assert.ok(base.baseStatus.indexOf('VERIFIED') === 0, 'base labelled VERIFIED');
  eq(base.casSlotsTotal2K26, 200, '200 CAS slots total');
  eq(base.imageSlots2K26, 2000, '2000 image slots');
  eq(base.extensionCap, 10000, 'extension cap 10000');
  const w = ok(R.createAttireWardrobe('bannon')).wardrobe;
  for (let i = 0; i < 5; i++) { ok(R.addAttireSlot(w, { name: 'Attire ' + (i + 1), kind: i === 0 ? 'ring' : 'entrance' }), 'add slot ' + i); }
  const list = ok(R.listAttireSlots(w));
  eq(list.count, 5, '5 slots'); eq(list.slots[0].origin, 'bannon-extension', 'slots are extension until base verified');
  eq(list.activeSlotId, 'attire-1', 'first slot active by default');
  notOk(R.addAttireSlot(w, { kind: 'pyjamas' }), 'unknown kind refuses');
  notOk(R.addAttireSlot(w, { hairStyleId: 'afro' }), 'unknown pinned style refuses');
});
t('attire: rename/duplicate/delete/active + setBaseSlotCount re-labels first n', () => {
  const w = ok(R.createAttireWardrobe('bannon')).wardrobe;
  ok(R.addAttireSlot(w, { name: 'Ring Gear' }));
  ok(R.addAttireSlot(w, { name: 'Entrance' }));
  ok(R.addAttireSlot(w, { name: 'Street' }));
  ok(R.renameAttireSlot(w, 'attire-2', 'Big Entrance'));
  eq(ok(R.listAttireSlots(w)).slots[1].name, 'Big Entrance', 'renamed');
  const dup = ok(R.duplicateAttireSlot(w, 'attire-1'));
  eq(dup.slot.name, 'Ring Gear (copy)', 'duplicate named'); eq(dup.count, 4, '4 after duplicate');
  ok(R.setActiveAttireSlot(w, 'attire-3'));
  eq(ok(R.getActiveAttireSlot(w)).slot.id, 'attire-3', 'active is attire-3');
  notOk(R.setActiveAttireSlot(w, 'attire-99'), 'unknown active slot refuses');
  const reb = ok(R.setBaseSlotCount(w, 2));
  eq(reb.baseSlotCount2K26, 2, 'base set to 2'); eq(reb.relabelled, 2, '2 relabelled');
  const slots = ok(R.listAttireSlots(w)).slots;
  eq(slots[0].origin, '2k26-base', 'slot 1 now base'); eq(slots[2].origin, 'bannon-extension', 'slot 3 stays extension');
  notOk(R.setBaseSlotCount(w, 99), 'cannot label more base slots than exist');
  notOk(R.setBaseSlotCount(w, -1), 'negative base count refuses');
  const del = ok(R.deleteAttireSlot(w, 'attire-3'));
  eq(del.count, 3, '3 after delete'); eq(del.activeSlotId, 'attire-1', 'active falls back to first slot');
  notOk(R.deleteAttireSlot(w, 'attire-99'), 'delete unknown refuses');
});
t('attire look: pinned long style is LOCKED until hair regrows (16 banked days + 4 fades)', () => {
  const w = ok(R.createAttireWardrobe('bald-guy')).wardrobe;
  ok(R.addAttireSlot(w, { name: 'Long Hair Gear', hairStyleId: 'long' }));
  const c = mk('bald-guy', { hairMm: 0, hairStyleId: 'bald' });
  let look = ok(R.resolveAttireLook(w, c, 'attire-1'));
  eq(look.available, false, 'long look not available while bald');
  eq(look.hairLocked.daysToGrow, 16, '16 banked days to regrow long (RDR2 curve)');
  eq(look.hairStyleId, 'bald', 'falls back to live bald look');
  assert.ok(look.fallbackNote, 'fallback note present');
  grow(c, 16, 4);
  look = ok(R.resolveAttireLook(w, c, 'attire-1'));
  eq(look.available, true, 'long look available after regrowth');
  eq(look.hairStyleId, 'long', 'pinned long style shown');
  notOk(R.resolveAttireLook(w, c, 'attire-99'), 'unknown slot refuses');
});

// --- 5. Hair vs Hair ---
t('Hair vs Hair: loser shaved bald, beard untouched, winner untouched, regrowth table returned', () => {
  const a = mk('longhair', { hairMm: 150, hairStyleId: 'long', beardMm: 30, beardStyleId: 'full-beard' });
  const b = mk('rival', { hairMm: 60, hairStyleId: 'medium', beardMm: 10, beardStyleId: 'short-beard' });
  const m = ok(R.createHairVsHairMatch({ id: 'hvh-1', participantA: 'longhair', participantB: 'rival', event: 'Test PPV' })).match;
  eq(m.status, 'scheduled', 'match scheduled');
  const r = ok(R.resolveHairVsHair(m, 'rival', 'longhair', { longhair: a, rival: b }));
  eq(r.loser.afterHairMm, 0, 'loser hair 0mm'); eq(r.loser.afterStyle, 'bald', 'loser bald');
  eq(r.loser.beforeHairMm, 150, 'loser had 150mm'); eq(r.loser.beardMmUnchanged, 30, 'loser beard untouched at 30mm');
  eq(a.beardMm, 30, 'beard still 30mm on the character'); eq(a.beardStyleId, 'full-beard', 'beard style untouched');
  eq(r.winner.hairMmUnchanged, 60, 'winner hair untouched');
  eq(r.regrowthDaysFromBald.medium, 8, 'regrow medium 8d (RDR2)'); eq(r.regrowthDaysFromBald.long, 16, 'regrow long 16d');
  eq(m.status, 'resolved', 'match resolved');
  eq(ok(R.listHairVsHairHistory(a)).count, 1, 'loser has 1 HvH history event');
  eq(ok(R.listHairVsHairHistory(b)).count, 1, 'winner has 1 HvH history event');
  // Loser regrows the slow way: 8 banked days + 3 fades to medium.
  grow(a, 8, 3);
  eq(a.hairMm, 60, 'loser regrew to 60mm medium in 8 banked days + 3 fades');
});
t('Hair vs Hair: refusals — same participant, non-participant, double resolve, already bald', () => {
  notOk(R.createHairVsHairMatch({ participantA: 'x', participantB: 'x' }), 'same wrestler both sides refuses');
  notOk(R.createHairVsHairMatch({ participantA: 'x' }), 'missing participant refuses');
  const a = mk('aa', { hairMm: 15 });
  const b = mk('bb', { hairMm: 15 });
  const m = ok(R.createHairVsHairMatch({ id: 'hvh-2', participantA: 'aa', participantB: 'bb' })).match;
  notOk(R.resolveHairVsHair(m, 'cc', 'aa', { aa: a, bb: b }), 'non-participant winner refuses');
  notOk(R.resolveHairVsHair(m, 'aa', 'aa', { aa: a, bb: b }), 'winner == loser refuses');
  notOk(R.resolveHairVsHair(m, 'aa', 'bb', { aa: a }), 'missing loser state refuses');
  const bald = mk('baldloser', { hairMm: 0, hairStyleId: 'bald' });
  const m2 = ok(R.createHairVsHairMatch({ id: 'hvh-3', participantA: 'aa', participantB: 'baldloser' })).match;
  const r2 = ok(R.resolveHairVsHair(m2, 'aa', 'baldloser', { aa: a, baldloser: bald }));
  eq(r2.loser.cutApplied, false, 'already-bald loser: no cut applied');
  assert.ok(r2.loser.alreadyBaldNote, 'already-bald note present');
  notOk(R.resolveHairVsHair(m2, 'aa', 'baldloser', { aa: a, baldloser: bald }), 'double resolve refuses');
  const rules = ok(R.listHairVsHairRules());
  eq(rules.rules.winBy.join('+'), 'pinfall+submission', 'win by pinfall or submission');
  assert.ok(rules.rules.source.indexOf('Bannon-defined') === 0, 'rules labelled Bannon-defined');
});
t('Hair vs Hair shaving ceremony: needs a resolved match + bald loser, 5 steps, once only', () => {
  const a = mk('cer-loser', { hairMm: 150, hairStyleId: 'long' });
  const b = mk('cer-winner', { hairMm: 60, hairStyleId: 'medium' });
  const m = ok(R.createHairVsHairMatch({ id: 'hvh-cer', participantA: 'cer-loser', participantB: 'cer-winner' })).match;
  notOk(R.shavingCeremony(m, 'cer-winner', 'cer-loser', { 'cer-loser': a, 'cer-winner': b }), 'ceremony before the match resolves refuses');
  ok(R.resolveHairVsHair(m, 'cer-winner', 'cer-loser', { 'cer-loser': a, 'cer-winner': b }));
  const cer = ok(R.shavingCeremony(m, 'cer-winner', 'cer-loser', { 'cer-loser': a, 'cer-winner': b }));
  eq(cer.steps.length, 5, '5 ceremony steps');
  assert.ok(cer.steps[0].indexOf('stool centre-ring') !== -1, 'step 1 is the stool centre-ring');
  assert.ok(cer.steps[1].indexOf('first lock') !== -1, 'step 2 cuts the first lock');
  eq(cer.loserHairMm, 0, 'loser bald on camera');
  eq(cer.durationMin, 3, 'ceremony runs ~3 minutes (Bannon-defined)');
  notOk(R.shavingCeremony(m, 'cer-winner', 'cer-loser', { 'cer-loser': a, 'cer-winner': b }), 'second ceremony refuses');
  const evs = a.history.filter(function (h) { return h.type === 'hair-vs-hair-ceremony'; });
  eq(evs.length, 1, '1 ceremony event in loser history');
});

// --- 6. Mode persistence ---
t('modes: story/career/universe persistent, exhibition session-only', () => {
  eq(R.isPersistentMode('story'), true, 'story persistent');
  eq(R.isPersistentMode('career'), true, 'career persistent');
  eq(R.isPersistentMode('universe'), true, 'universe persistent');
  eq(R.isPersistentMode('exhibition'), false, 'exhibition not persistent');
  eq(R.isSessionOnlyMode('exhibition'), true, 'exhibition session-only');
  notOk(R.createModeSession('myrise'), 'unknown mode refuses');
  notOk(R.createModeSession('online'), 'online mode refuses (not in the owner order)');
  const lm = ok(R.listModes());
  eq(lm.persistent.length, 3, '3 persistent modes'); eq(lm.sessionOnly.length, 1, '1 session-only mode');
});
t('Story mode: banked days PERSIST, fades commit the growth immediately', () => {
  const c = mk('story-guy', { hairMm: 60, hairStyleId: 'medium' });
  const s = sessionWith('story', [c]);
  let r = ok(R.advanceTime(s, 'story-guy', 8));
  eq(r.persisted, true, 'story advance persisted');
  eq(r.storedIn.indexOf('committed'), 0, 'stored in committed');
  eq(ok(R.getHair(s, 'story-guy')).character.hairMm, 60, 'banking alone grows nothing yet');
  eq(ok(R.getHair(s, 'story-guy')).character.pendingHairDays, 8, '8 days banked in the save');
  eq(ok(R.getHair(s, 'story-guy')).fromOverlay, false, 'not from overlay');
  r = ok(R.applyFadeInMode(s, 'story-guy', 'match-end'));
  eq(ok(R.getHair(s, 'story-guy')).character.hairMm, 150, 'one fade commits long hair in story');
  r = ok(R.applyHairChange(s, 'story-guy', (ch) => R.cutHair(ch, 'buzz'), 'buzz cut'));
  eq(r.character.hairMm, 3, 'cut to buzz in story');
  const end = ok(R.endSession(s));
  eq(end.discarded.length, 0, 'story endSession discards nothing');
  eq(ok(R.getHair(s, 'story-guy')).character.hairMm, 3, 'buzz cut still there after session end');
});
t('Exhibition: banked days + fades do NOT stick — endSession reverts to the durable save', () => {
  const c = mk('ex-guy', { hairMm: 60, hairStyleId: 'medium' });
  const s = sessionWith('exhibition', [c]);
  let r = ok(R.advanceTime(s, 'ex-guy', 8));
  eq(r.persisted, false, 'exhibition advance not persisted');
  assert.ok(r.storedIn.indexOf('overlay') === 0, 'stored in overlay');
  eq(ok(R.getHair(s, 'ex-guy')).character.pendingHairDays, 8, 'overlay shows 8 banked days');
  eq(ok(R.getHair(s, 'ex-guy')).fromOverlay, true, 'view is from overlay');
  ok(R.applyFadeInMode(s, 'ex-guy', 'match-end'));
  eq(ok(R.getHair(s, 'ex-guy')).character.hairMm, 150, 'fade shows 150mm during session');
  r = ok(R.applyHairChange(s, 'ex-guy', (ch) => R.cutHair(ch, 'buzz'), 'buzz cut'));
  eq(r.character.hairMm, 3, 'buzz cut shows during session');
  const end = ok(R.endSession(s));
  eq(end.discarded.length, 1, '1 character discarded');
  eq(end.committedUnchanged, true, 'committed unchanged');
  eq(ok(R.getHair(s, 'ex-guy')).character.hairMm, 60, 'hair back to 60mm after session end');
  eq(ok(R.getHair(s, 'ex-guy')).character.hairStyleId, 'medium', 'style back to medium');
});
t('Hair vs Hair in Exhibition does NOT stick; in Story it DOES (+ ceremony persists in Story)', () => {
  const a = mk('ex-loser', { hairMm: 150, hairStyleId: 'long' });
  const b = mk('ex-winner', { hairMm: 60, hairStyleId: 'medium' });
  const ex = sessionWith('exhibition', [a, b]);
  const m1 = ok(R.createHairVsHairMatch({ id: 'hvh-ex', participantA: 'ex-loser', participantB: 'ex-winner' })).match;
  const r1 = ok(R.resolveHairVsHairInMode(ex, m1, 'ex-winner', 'ex-loser'));
  eq(r1.persisted, false, 'exhibition HvH not persisted');
  eq(r1.loser.afterHairMm, 0, 'loser bald during session');
  ok(R.endSession(ex));
  eq(ok(R.getHair(ex, 'ex-loser')).character.hairMm, 150, 'loser hair restored after exhibition ends');
  eq(ok(R.getHair(ex, 'ex-loser')).character.hairStyleId, 'long', 'loser style restored');

  const c = mk('story-loser', { hairMm: 150, hairStyleId: 'long' });
  const d = mk('story-winner', { hairMm: 60, hairStyleId: 'medium' });
  const st = sessionWith('story', [c, d]);
  const m2 = ok(R.createHairVsHairMatch({ id: 'hvh-st', participantA: 'story-loser', participantB: 'story-winner' })).match;
  const r2 = ok(R.resolveHairVsHairInMode(st, m2, 'story-winner', 'story-loser'));
  eq(r2.persisted, true, 'story HvH persisted');
  assert.ok(r2.storedIn.indexOf('committed') === 0, 'stored in committed');
  const cer = ok(R.shavingCeremonyInMode(st, m2, 'story-winner', 'story-loser'));
  eq(cer.persisted, true, 'story ceremony persisted');
  eq(cer.steps.length, 5, '5 ceremony steps in story');
  ok(R.endSession(st));
  eq(ok(R.getHair(st, 'story-loser')).character.hairMm, 0, 'story loser still bald after session end');
  eq(ok(R.getHair(st, 'story-loser')).character.hairStyleId, 'bald', 'story loser still bald style');
  // ...and the story loser must now regrow the slow way: 8 banked days + 3 fades to medium.
  ok(R.advanceTime(st, 'story-loser', 8));
  ok(R.applyFadeInMode(st, 'story-loser', 'sleep'));
  ok(R.applyFadeInMode(st, 'story-loser', 'sleep'));
  ok(R.applyFadeInMode(st, 'story-loser', 'sleep'));
  eq(ok(R.getHair(st, 'story-loser')).character.hairMm, 60, 'story loser regrew to medium in 8 days + 3 fades');
});
t('Career + Universe persist like Story; session guards refuse bad input', () => {
  ['career', 'universe'].forEach(function (mode) {
    const c = mk(mode + '-guy', { hairMm: 15 });
    const s = sessionWith(mode, [c]);
    ok(R.applyHairChange(s, mode + '-guy', (ch) => R.shaveHead(ch), 'shave'));
    eq(ok(R.getHair(s, mode + '-guy')).character.hairMm, 0, mode + ' shave persisted');
    eq(ok(R.sessionSummary(s)).committedCharacters, 1, mode + ' 1 committed character');
    eq(ok(R.sessionSummary(s)).overlayCharacters, 0, mode + ' 0 overlay characters');
  });
  const s = sessionWith('exhibition', [mk('guard', { hairMm: 15 })]);
  notOk(R.getHair(s, 'nobody'), 'unregistered character refuses');
  notOk(R.applyHairChange(s, 'guard', 'not-a-function'), 'non-function change refuses');
  notOk(R.applyHairChange(s, 'guard', (ch) => R.cutHair(ch, 'long')), 'failing change propagates the refusal');
  eq(ok(R.getHair(s, 'guard')).character.hairMm, 15, 'failed change left hair untouched');
  notOk(R.registerCharacter(s, { hairMm: 15 }), 'register without id refuses');
  notOk(R.applyFadeInMode(s, 'guard', 'mid-match'), 'bad fade kind refuses through the mode gate');
});

// --- 7b. Beard geometry — verified from the actual files (2026-11-22) ---
t('beard inventory: painted beard on all 4 fighters, M_Combinations cards, no M_Beard mesh, no beard joints', () => {
  const inv = ok(R.getBeardInventory()).inventory;
  eq(inv.scannedSuperstarBeard.fightersChecked, 4, '4 fighters checked');
  eq(inv.scannedSuperstarBeard.fightersWithBeard, 4, '4 of 4 have a painted beard in head_color.dds');
  eq(inv.scannedSuperstarBeard.carrier, 'head_color.dds painted onto M_Head (2048x2048)', 'beard carrier is the head texture');
  eq(inv.casFacialHairCards.textured.join(','), 'enzo_amore', 'only Enzo has textured M_Combinations strand cards');
  eq(inv.casFacialHairCards.flat.length, 3, 'Finn/Cass/Elias carry M_Combinations flat');
  eq(inv.beardJoints.count, 0, 'no beard joints in any model');
  eq(inv.namedBeardMesh.count, 0, 'no mesh named M_Beard anywhere');
  eq(inv.perStageVariants.count, 0, 'no per-stage beard variants in hand');
  const cas = ok(R.getCasFacialHairCategories()).cas;
  eq(cas.categories.length, 5, '5 verified 2K26 CAS facial-hair categories');
  assert.ok(cas.categories.indexOf('FACIAL HAIR (FULL BEARD)') !== -1, 'FULL BEARD category present');
  assert.ok(cas.categories.indexOf('FACIAL HAIR (GOATEE)') !== -1, 'GOATEE category present');
  eq(cas.numberedFormats.length, 5, '5 numbered facial-hair formats');
  assert.ok(cas.colorRule.indexOf('two colors') !== -1, 'two-colour rule present');
  eq(cas.matchTypeString, 'Mask vs. Hair Match (SDB string present)', 'Mask vs Hair string present');
});
t('beardVisualFor: carrier + variant-needed honesty; booking check refuses hairless men', () => {
  const c = mk('beardy', { hairMm: 60, beardMm: 30, beardStyleId: 'full-beard' });
  const v = ok(R.beardVisualFor(c, 'elias'));
  eq(v.beardStage, 'medium-beard', 'medium beard stage');
  assert.ok(v.carrier.indexOf('head_color.dds') === 0, 'carrier is the head texture');
  eq(v.defaultPaintedBeard, 'full dark beard, painted', 'Elias default painted beard named');
  eq(v.variantNeeded, true, 'per-stage variant still needed (only the default texture exists)');
  const clean = mk('clean', { hairMm: 15, beardMm: 0 });
  eq(ok(R.beardVisualFor(clean, 'finn_balor_2019')).variantNeeded, true, 'clean-shaven also needs a variant authored');
  notOk(R.beardVisualFor(null, 'elias'), 'null character refuses');
  const a = mk('hvh-a', { hairMm: 150, hairStyleId: 'long' });
  const b = mk('hvh-b', { hairMm: 60, hairStyleId: 'medium' });
  ok(R.checkHairVsHairBooking(a, b), 'booking OK when both have hair worth losing');
  const bald = mk('hvh-bald', { hairMm: 0, hairStyleId: 'bald' });
  notOk(R.checkHairVsHairBooking(a, bald), 'booking refuses a bald man — nothing worth losing');
  notOk(R.checkHairVsHairBooking(bald, b), 'booking refuses when the other side is bald');
  notOk(R.checkHairVsHairBooking(a, null), 'booking needs both wrestlers');
});
t('beard growth visual: real carriers — head_color variant per stage + M_Combinations card scale/opacity', () => {
  const clean = mk('bg-clean', { hairMm: 15, beardMm: 0 });
  let card = ok(R.beardCardTransform(clean));
  eq(card.visible, false, 'clean-shaven: cards hidden');
  eq(card.opacity, 0, 'clean-shaven opacity 0');
  let vis = ok(R.beardGrowthVisual(clean, 'elias'));
  eq(vis.headColorVariant, 'head_color_clean-shaven.dds', 'clean-shaven variant name');
  eq(vis.variantNeeded, true, 'variant still needs authoring');
  eq(vis.cardTransform.scaleY, 0.35, 'clean-shaven card scale floor 0.35');
  const stub = mk('bg-stub', { hairMm: 15, beardMm: 1, beardStyleId: 'stubble' });
  card = ok(R.beardCardTransform(stub));
  eq(card.opacity, 0.35, 'stubble cards faint at 0.35');
  eq(card.visible, true, 'stubble cards visible');
  const lng = mk('bg-long', { hairMm: 150, hairStyleId: 'long', beardMm: 80, beardStyleId: 'long-beard' });
  card = ok(R.beardCardTransform(lng));
  eq(card.scaleY, 0.7, 'long beard card scaleY 0.7 (0.35 + 0.65 * 80/150)');
  eq(card.opacity, 1, 'long beard cards fully opaque');
  eq(card.swayDeg, 6, 'long beard sway 6 degrees (stage 4 x 1.5)');
  vis = ok(R.beardGrowthVisual(lng, 'enzo_amore'));
  eq(vis.headColorVariant, 'head_color_long-beard.dds', 'long-beard variant name');
  assert.ok(vis.carrier.indexOf('head_color.dds') === 0, 'carrier is the head texture');
  notOk(R.beardCardTransform(null), 'null character refuses');
  notOk(R.beardGrowthVisual(null, 'elias'), 'null character refuses');
});

// --- 7. Missing map labels everything not in hand ---
t('missing(): attire count + dye + beard geometry now verified, growth/barber prices still MISSING', () => {
  const m = R.missing();
  assert.ok(m.attireSlotCount2K26.indexOf('VERIFIED') === 0, 'attire count VERIFIED (was TBD)');
  assert.ok(m.growthRate2K26.indexOf('MISSING') === 0, 'growth rate MISSING');
  assert.ok(m.growthRate2K26.indexOf('RDR2') !== -1, 'growth note names the RDR2 curve that replaced the linear rate');
  assert.ok(m.barberStyles2K26.indexOf('PARTIAL') === 0, 'barber styles PARTIAL (categories verified, counts not in hand)');
  assert.ok(m.dye2K26.indexOf('VERIFIED') === 0, 'dye verified as a 2K26 feature');
  assert.ok(m.hairVsHairRules2K26.indexOf('PARTIAL') === 0, 'HvH rules PARTIAL (Mask vs Hair string in hand)');
  assert.ok(m.hairMeshes.indexOf('CORRECTED') === 0, 'beard geometry CORRECTED — beard exists, painted + cards');
});

// --- 8. Per-stage beard variants (§2c, this lane) ---
t('per-stage beard variants: 6 stages, distinct, named assets, 0 authored', () => {
  const d = ok(R.beardVariantDistinctness());
  eq(d.allDistinct, true, 'every stage differs from its neighbour in 2+ visible fields');
  eq(d.transitions.length, 5, '5 stage transitions checked');
  assert.ok(d.transitions.every(function (tr) { return tr.distinct; }), 'all transitions distinct');
  const list = ok(R.listBeardVariants('elias'));
  eq(list.count, 6, '6 stages per fighter');
  eq(list.variants[0].stage, 'clean-shaven', 'stage 1 clean-shaven');
  eq(list.variants[0].cardSetId, 'elias_comb_none', 'clean-shaven hides the cards');
  eq(list.variants[0].cardOpacity, 0, 'clean-shaven card opacity 0');
  eq(list.variants[5].stage, 'very-long-beard', 'stage 6 very-long-beard');
  eq(list.variants[5].cardSetId, 'elias_comb_very-long', 'very-long card set');
  eq(list.variants[5].cardScaleY, 1, 'very-long cards at full scale');
  eq(list.status, 'to-author', '0 variants authored — spec only');
  notOk(R.listBeardVariants('john_cena'), 'unknown fighter refuses (no verified carrier)');
  notOk(R.listBeardVariants(), 'missing fighterId refuses');
  const c = mk('var-med', { hairMm: 15, beardMm: 30, beardStyleId: 'full-beard' });
  const vf = ok(R.beardVariantFor(c, 'elias'));
  eq(vf.beardStage, 'medium-beard', 'variant follows the current beard stage');
  eq(vf.variant.headColorVariant, 'elias_head_color_medium-beard.dds', 'variant head_color name');
  eq(vf.status, 'to-author', 'variant is a spec, not an asset in hand');
  eq(vf.liveCardTransform.scaleY, 0.48, 'live card scaleY matches the variant table (medium 0.48)');
  notOk(R.beardVariantFor(null, 'elias'), 'null character refuses');
  notOk(R.beardVariantFor(c), 'missing fighterId refuses');
  const man = ok(R.beardVariantAuthoringManifest('enzo_amore'));
  eq(man.totalAssets, 12, '12 assets per fighter (6 head_color + 6 card sets)');
  assert.ok(man.sourceCards.indexOf('combinations_color.dds') !== -1, 'Enzo starts from its textured strand cards');
  const manFinn = ok(R.beardVariantAuthoringManifest('finn_balor_2019'));
  assert.ok(manFinn.sourceCards.indexOf('FLAT') !== -1, 'Finn is flat — Enzo atlas is the template');
  notOk(R.beardVariantAuthoringManifest('john_cena'), 'unknown fighter manifest refuses');
});
t('bald-start audit + never-grows engine (§2d, this lane)', () => {
  const counts = ok(R.baldStartCounts());
  eq(counts.totalBookNamed, 86, '86 book-named people audited');
  eq(counts.scalp.canGrow, 16, '16 scalp can-grow (book evidence)');
  eq(counts.scalp.neverGrows, 0, '0 scalp never-grows — no book evidence');
  eq(counts.scalp.unknown, 70, '70 scalp unknown — owner calls');
  eq(counts.beard.canGrow, 6, '6 beard can-grow (book evidence)');
  eq(counts.beard.neverGrows, 0, '0 beard never-grows');
  eq(counts.beard.unknown, 80, '80 beard unknown — owner calls');
  eq(counts.fightersInHand.canGrowBoth, 4, '4 fighters in hand can-grow both');
  eq(R.classifyBaldStart('Jager').scalp, 'can-grow', 'Jager grows hair (mohawk longer in the books)');
  eq(R.classifyBaldStart('Triple X').beard, 'can-grow', 'Triple X grows a mustache');
  eq(R.classifyBaldStart('Cain Elias').beard, 'can-grow', 'Cain Elias heavy beard');
  eq(R.classifyBaldStart('Locomotive').scalp, 'unknown', 'Locomotive bald NOW, nature unknown — owner call');
  eq(R.classifyBaldStart('Z').scalp, 'unknown', 'single letter does not substring-match Razor');
  eq(R.classifyBaldStart('elias').scalp, 'can-grow', 'fighter Elias can-grow (model evidence, not Cain Elias)');
  // Never-grows engine: banks nothing, fades skip, no next step, refusals.
  const nb = ok(R.createCharacterHair({ id: 'ng', name: 'NG', hairMm: 0, hairStyleId: 'bald', beardMm: 0, beardStyleId: 'clean-shaven', baldStart: { scalp: 'never-grows', beard: 'never-grows' } }));
  const nbc = nb.character;
  eq(nbc.baldStart.scalp, 'never-grows', 'never-grows recorded');
  ok(R.advanceDays(nbc, 100));
  eq(nbc.pendingHairDays, 0, 'never-grows banks no hair days');
  eq(nbc.pendingBeardDays, 0, 'never-grows banks no beard days');
  const f = ok(R.applyFade(nbc, 'match-end'));
  eq(f.stepsTaken.length, 0, 'never-grows takes no step on a fade');
  eq(f.neverGrowsSkipped.length, 2, 'both tracks reported skipped');
  eq(R.daysNeededForNext('hair', nbc).neverGrows, true, 'no next hair step for never-grows');
  notOk(R.createCharacterHair({ id: 'ng2', name: 'NG2', hairMm: 15, baldStart: { scalp: 'never-grows' } }), 'never-grows cannot start with hair — shave first');
  const c = mk('bsr', { hairMm: 15, beardMm: 0 });
  notOk(R.setBaldStartRule(c, 'scalp', 'never-grows', 'test'), 'cannot set never-grows while hair exists');
  ok(R.shaveHead(c));
  ok(R.setBaldStartRule(c, 'scalp', 'never-grows', 'test'));
  eq(c.baldStart.scalp, 'never-grows', 'rule set after shaving');
  eq(c.baldStart.source.indexOf('owner/player override') === 0, true, 'override source labelled');
  // Frozen track reports frozen in daysNeededForNext + applyFade.
  const fr = mk('frz', { hairMm: 60, hairStyleId: 'medium', beardMm: 30, beardStyleId: 'full-beard' });
  ok(R.trimBeard(fr, 'goatee'));
  eq(R.daysNeededForNext('beard', fr).frozen, true, 'frozen beard reports frozen');
  ok(R.advanceDays(fr, 8));
  const ff = ok(R.applyFade(fr, 'match-end'));
  eq(ff.frozenSkipped.length, 1, 'frozen beard reported skipped on the fade');
  eq(ff.frozenSkipped[0], 'beard', 'beard is the frozen track');
  const d = R.describeHair(fr);
  eq(d.beardZones.chinMm, 10, 'describeHair exposes beard zones');
  eq(d.growthFrozenBeard, true, 'describeHair exposes the freeze');
  eq(d.baldStart.scalp, 'unknown', 'describeHair exposes the bald-start rule');
});

console.log('\nALL ' + pass + ' TESTS PASSED');
console.log('PROVEN NUMBERS (RDR2 curve): days per stage 2,2,4,8,12,20,20; hair buzz 2d, short 4d, medium 8d, long 16d, very-long 28d; beard stubble 2d, short 4d, medium 8d, long 16d, very-long STALLED (tonic x2: 10d, x4: 5d, x8: 3d); advanceDays banks only, one stage-step per fade; tonic consumed on the next step; pomade barber 5d / self 2d; caps hair 300mm / beard 150mm; 10 hair styles, 10 beard styles, 11 dye colours; 2K26 attire base VERIFIED 2 slots/superstar, 200 CAS slots, 2000 image slots, extension cap 10000; HvH loser 150mm->0 bald, beard untouched, regrow medium 8d + 3 fades; ceremony 5 steps, ~3 min, once only; Story/Career/Universe persist, Exhibition reverts on endSession. CORRECTED 2026-11-22: beard EXISTS — painted in head_color.dds on all 4 fighters (eye-checked) + M_Combinations strand cards (Enzo textured); 5 verified 2K26 CAS facial-hair categories; no M_Beard mesh, no beard joints, no per-stage variants in hand.');
