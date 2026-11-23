// Tests for BANNON_CAS_PICKER_WIRING — headless, no network.
// Run: node bannon-cas-picker-wiring.test.cjs
// NOTE (repo layout): when this file lands under
// tools/bricks-2k26/ in the repo, the require paths below are rewritten
// to ../../bannon-cas-swap/..., ../../bannon-cas-parts/... etc. and the
// test is re-run from the staged repo layout before landing.
'use strict';
var W = require('./bannon-cas-picker-wiring.js');
var Swap = require('../../bannon-cas-swap/src/cas-swap.js');
var Inv = require('../../bannon-cas-swap/src/inventory.js');
var Parts = require('../../bannon-cas-parts/bannon-cas-parts.js');
var Hair = require('../../bannon-hair-growth-bricks/bannon-hair-growth.js');
var Caw = require('../../bannon-caw-infinite/bannon-caw-infinite.js');

var passed = 0, failed = 0;
function check(name, cond, extra) {
  if (cond) { passed++; }
  else { failed++; console.log('FAIL: ' + name + (extra ? ' :: ' + JSON.stringify(extra) : '')); }
}

var ALL = { casSwap: Swap, casSwapInventory: Inv, casParts: Parts, hairGrowth: Hair, cawInfinite: Caw };

// --- registration ---
check('4 screens listed', W.listScreens().length === 4);
var reg = W.registerPicker(ALL);
check('register all bricks: ok, 4/4 live', reg.ok && reg.liveScreens.length === 4, reg);
check('register with no bricks refuses MISSING',
  W.registerPicker({}).ok === false && W.registerPicker({}).status === 'MISSING');
var noHair = W.registerPicker({ casSwap: Swap, casSwapInventory: Inv, casParts: Parts, cawInfinite: Caw });
check('register without hairGrowth: barber + attire MISSING, CAS screens live',
  noHair.ok && noHair.screens.barber.status === 'MISSING' && noHair.screens.attire.status === 'MISSING' &&
  noHair.screens['create-a-superstar'].status === 'live' && noHair.screens.barber.supply.indexOf('hair-growth') !== -1, noHair);
check('unknown screen fails', W.listChoosable(ALL, 'nope', 'finn_balor_2019').ok === false);

// --- CAS picker listing (Finn) ---
var finn = W.listChoosable(ALL, 'create-a-superstar', 'finn_balor_2019');
check('CAS choosable for Finn ok', finn.ok === true, finn);
check('CAS choosable includes finn-hair (mesh on Finn)',
  finn.choosable.some(function (p) { return p.id === 'finn-hair'; }));
check('CAS choosable includes Bannon beard style (catalog bannon)',
  finn.choosable.some(function (p) { return p.id === 'bannon-beard-goatee'; }));
check('CAS choosable includes finn-beard (M_Combinations carrier on Finn)',
  finn.choosable.some(function (p) { return p.id === 'finn-beard'; }));
check('CAS refused lists SF Ryu Top with DLC supply',
  finn.refused.some(function (p) { return p.id === 'sf-ryu-top' && p.supply.indexOf('Street Fighter Elite Pack') !== -1; }));
check('CAS refused lists elias-tops for Finn (M_Tops not on Finn)',
  finn.refused.some(function (p) { return p.id === 'elias-tops' && p.reason.indexOf('does not exist on finn_balor_2019') !== -1; }));
check('CAS slots for unknown model refuses',
  W.listChoosable(ALL, 'create-a-superstar', 'john_cena').status === 'MISSING');

// --- barber listing ---
var barber = W.listChoosable(ALL, 'barber');
check('barber lists 10 hair + 10 beard + 11 dye = 31 choosable',
  barber.ok && barber.choosable.length === 31, barber);

// --- attire listing ---
var attire = W.listChoosable(ALL, 'attire');
check('attire lists 2K26 base 2 slots + 10000 cap',
  attire.ok && attire.choosable[0].baseSlots2K26 === 2 && attire.choosable[0].extensionCap === 10000, attire);

// --- pick: CAS mesh part applies through the roster engine ---
var roster = Swap.createRoster();
var made = Swap.createCharacter(roster, { name: 'Cass', kind: 'model', sourceModel: 'big_cass' });
check('pick finn-hair onto Cass ok',
  W.pickForScreen(ALL, 'create-a-wrestler', { roster: roster, characterId: made.character.id, partId: 'finn-hair' }).ok === true);
check('pick elias-tops onto Cass refuses (shared-slot strict)',
  W.pickForScreen(ALL, 'create-a-wrestler', { roster: roster, characterId: made.character.id, partId: 'elias-tops' }).ok === false);
check('pick SF Ryu Top refuses MISSING with DLC supply',
  (function () { var r = W.pickForScreen(ALL, 'create-a-superstar', { roster: roster, characterId: made.character.id, partId: 'sf-ryu-top' }); return !r.ok && r.status === 'MISSING' && !!r.supply; })());
check('pick Bannon beard style ok (catalog path)',
  W.pickForScreen(ALL, 'create-a-superstar', { roster: roster, characterId: made.character.id, partId: 'bannon-beard-goatee' }).ok === true);

// --- pick: barber ---
var hs = Hair.createCharacterHair({ id: 'test', hairMm: 60, beardMm: 30, hairStyleId: 'medium', beardStyleId: 'full-beard' }).character;
check('barber cut to buzz ok',
  W.pickForScreen(ALL, 'barber', { hairState: hs, ops: { hairStyleId: 'buzz' } }).ok === true);
check('barber cut to long refuses (hair too short after buzz)',
  W.pickForScreen(ALL, 'barber', { hairState: hs, ops: { hairStyleId: 'long' } }).ok === false);

// --- pick: attire slot ---
var wardrobe = Hair.createAttireWardrobe('test').wardrobe;
check('attire add slot ok',
  W.pickForScreen(ALL, 'attire', { wardrobe: wardrobe, slot: { name: 'Entrance', kind: 'entrance' } }).ok === true &&
  wardrobe.slots.length === 1);

console.log('CAS picker wiring tests: ' + passed + ' passed, ' + failed + ' failed');
process.exit(failed ? 1 : 0);
