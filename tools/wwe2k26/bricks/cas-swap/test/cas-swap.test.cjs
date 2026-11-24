'use strict';
/**
 * Headless tests for the BANNON CAS universal part-swap brick.
 * Run: node --test test/cas-swap.test.cjs   (no dependencies, no network)
 *
 * Honesty notes — what is real vs fixture in this file:
 *  - Every part id starting "finn-"/"cass-"/"elias-"/"enzo-"/"param-" is
 *    real inventory from src/inventory.js (verified GLB mesh names).
 *  - Every part id starting "fixture-" is a LABELLED TEST FIXTURE,
 *    registered only inside this test process. Fixtures exist ONLY to
 *    prove conflict / capacity *logic* for categories where no real
 *    geometry exists in hand (mask, face paint). A fixture
 *    passing a test proves the rule fires — it does NOT prove a real
 *    mask / face-paint part exists. (Beard is NOT fixture-only any
 *    more: real beard parts exist on the M_Combinations carrier —
 *    see inventory.js BEARD_CARRIER. The fixture-beard is still used
 *    for the clean-shaven-flag conflict logic test only.)
 */
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('fs');
const os = require('os');
const path = require('path');

const engine = require('../src/cas-swap');
const { MODELS, PARTS } = require('../src/inventory');
const persistence = require('../src/persistence');

function rosterWith(modelId, name) {
  const roster = engine.createRoster();
  const made = engine.createCharacter(roster, { name: name || 'Test', kind: 'model', sourceModel: modelId });
  assert.equal(made.ok, true, JSON.stringify(made));
  return { roster, id: made.character.id };
}

// ---- Fixtures: labelled, test-process-only (see header) ----
function fixturePart(id, category, subSlot) {
  // kind 'material' on M_Head so the existence check passes on all 4
  // real models; the point under test is the conflict/capacity logic.
  return { id, category, sourceModel: null, mesh: null, kind: 'material',
    subSlot, targetMeshes: ['M_Head'], fixture: true };
}
const FIXTURES = [
  fixturePart('fixture-mask', 'masks', 'mask'),
  fixturePart('fixture-face-paint', 'face paint', 'paint'),
  fixturePart('fixture-beard', 'beard/facial hair', 'beard'),
];

// ---------- Inventory: verified from the GLB files ----------

test('inventory: 4 models in hand with verified joint counts', () => {
  assert.deepEqual(Object.keys(MODELS).sort(),
    ['big_cass', 'elias', 'enzo_amore', 'finn_balor_2019']);
  assert.equal(MODELS.finn_balor_2019.joints, 177);
  assert.equal(MODELS.big_cass.joints, 175);
  assert.equal(MODELS.elias.joints, 310);
  assert.equal(MODELS.enzo_amore.joints, 462);
  assert.equal(MODELS.finn_balor_2019.hairJoints, 0);
  assert.equal(MODELS.big_cass.hairJoints, 0);
  assert.equal(MODELS.elias.hairJoints, 134);
  assert.equal(MODELS.enzo_amore.hairJoints, 287);
  assert.equal(MODELS.finn_balor_2019.meshes.length, 17);
  assert.equal(MODELS.big_cass.meshes.length, 14);
  assert.equal(MODELS.elias.meshes.length, 19);
  assert.equal(MODELS.enzo_amore.meshes.length, 20);
  for (const m of Object.values(MODELS)) {
    assert.equal(m.animations, 0, `${m.id} should have 0 embedded animations`);
    assert.ok(m.meshes.includes('M_Hair'), `${m.id} has M_Hair`);
    assert.ok(m.meshes.includes('M_EYE'), `${m.id} has M_EYE`);
    assert.ok(!m.meshes.some((x) => /beard|tattoo|mask|facepaint/i.test(x)),
      `${m.id} has no beard/tattoo/mask/face-paint mesh`);
  }
});

test('inventory: 16 categories; beard parts exist on M_Combinations, tattoo/mask/face-paint/eyebrow still have none', () => {
  assert.equal(engine.CATEGORIES.length, 16);
  for (const cat of ['tattoos', 'masks', 'face paint', 'eyebrows']) {
    assert.equal(PARTS.filter((p) => p.category === cat).length, 0, `no real part in ${cat}`);
  }
  // RECONCILED 2026-11-22: beard geometry EXISTS (M_Combinations carrier
  // + painted head_color). Four beard parts, one per model, all on
  // M_Combinations — the old "no beard part exists" claim was wrong.
  const beards = PARTS.filter((p) => p.category === 'beard/facial hair');
  assert.equal(beards.length, 4);
  assert.ok(beards.every((p) => p.mesh === 'M_Combinations'));
  assert.deepEqual(engine.BEARD_CARRIER.beardZoneVerts,
    { finn_balor_2019: 460, big_cass: 334, elias: 1360, enzo_amore: 1145 });
  // Elias eyeshadow is face/eyeshadow, NOT face paint.
  const shadow = PARTS.find((p) => p.id === 'elias-eyeshadow');
  assert.equal(shadow.category, 'face');
  assert.equal(shadow.subKind, 'eyeshadow');
});

// ---------- Layer model ----------

test('layer model: 60 attire + 40 head/body layers, 200 base slots, 10,000 Bannon cap', () => {
  assert.deepEqual(engine.LAYER_POOLS, { attire: 60, headBody: 40 });
  assert.equal(engine.CAS_SLOTS_BASE, 200);
  assert.equal(engine.CAS_SLOTS_BANNON_CAP, 10000);
  assert.deepEqual(engine.ATTIRE_SLOTS, ['in-ring', 'entrance']);
});

test('slot tiers: slots 1-200 are 2K26 base, 201+ are Bannon extension', () => {
  const roster = engine.createRoster();
  const first = engine.createCharacter(roster, { name: 'One', kind: 'model', sourceModel: 'finn_balor_2019' });
  assert.equal(first.character.slot, 1);
  assert.match(first.character.slotTier, /2K26 base/);
  for (let i = 2; i <= 201; i++) {
    engine.createCharacter(roster, { name: `C${i}`, kind: 'model', sourceModel: 'finn_balor_2019' });
  }
  const c201 = roster.characters['cas-201'];
  assert.equal(c201.slot, 201);
  assert.match(c201.slotTier, /Bannon extension/);
});

test('slot cap: 10,001st character refuses SLOT_CAP', () => {
  const roster = engine.createRoster();
  for (let i = 0; i < 10000; i++) {
    const r = engine.createCharacter(roster, { name: `C${i}`, kind: 'model', sourceModel: 'finn_balor_2019' });
    assert.equal(r.ok, true);
  }
  const over = engine.createCharacter(roster, { name: 'TooMany', kind: 'model', sourceModel: 'finn_balor_2019' });
  assert.equal(over.ok, false);
  assert.equal(over.code, 'SLOT_CAP');
});

// ---------- Cross-character swaps that WORK ----------

test('cross-character: shared-slot parts work — hair mesh, shoes, bottoms, combinations', () => {
  const { roster, id } = rosterWith('big_cass', 'Cass');
  assert.equal(engine.applyPart(roster, id, 'finn-hair').ok, true);
  assert.equal(engine.applyPart(roster, id, 'elias-bottoms').ok, true); // M_Bottoms shared
  assert.equal(engine.applyPart(roster, id, 'enzo-shoes').ok, true); // M_Shoes shared
  assert.equal(engine.applyPart(roster, id, 'finn-combinations').ok, true); // M_Combinations shared
});

test('cross-character: model-specific clothing REFUSES — the mesh does not exist on the target', () => {
  // M_Tops exists only on Elias, M_Jacket / M_Underwear only on Finn,
  // M_Socks / M_Outfit only on Enzo. The strict same-mesh rule refuses;
  // no refit geometry is invented.
  const cases = [
    ['big_cass', 'elias-tops', 'M_Tops'],
    ['elias', 'finn-jacket', 'M_Jacket'],
    ['finn_balor_2019', 'cass-bottoms', 'M_Bottoms'],
    ['elias', 'enzo-socks', 'M_Socks'],
    ['finn_balor_2019', 'enzo-outfit', 'M_Outfit'],
  ];
  for (const [model, part, mesh] of cases) {
    const { roster, id } = rosterWith(model);
    const r = engine.applyPart(roster, id, part);
    assert.equal(r.ok, false, `${part} onto ${model} must refuse`);
    assert.equal(r.code, 'MISSING_MESH');
    assert.ok(r.reason.includes(`"${mesh}"`), `reason must name missing mesh ${mesh}: ${r.reason}`);
    assert.equal(engine.listApplied(roster, id, 'in-ring').length, 0);
  }
});

test('cross-character: eyes / teeth / eyelashes / head / body swap all-to-all (sample matrix)', () => {
  const pairs = [
    ['big_cass', 'finn-eyes'], ['big_cass', 'finn-teeth'], ['big_cass', 'finn-head'],
    ['finn_balor_2019', 'cass-body'], ['finn_balor_2019', 'elias-eyes'],
    ['elias', 'enzo-teeth'], ['enzo_amore', 'elias-eyelashes'],
    ['enzo_amore', 'cass-head'], ['finn_balor_2019', 'enzo-body'],
  ];
  for (const [model, part] of pairs) {
    const { roster, id } = rosterWith(model);
    const r = engine.applyPart(roster, id, part);
    assert.equal(r.ok, true, `${part} onto ${model}: ${JSON.stringify(r)}`);
  }
});

test('cross-character: accessories — only shared-mesh ones transfer (wrist Finn↔Elias)', () => {
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  assert.equal(engine.applyPart(roster, id, 'elias-wrist-l').ok, true); // M_L_Wrist shared
  assert.equal(engine.applyPart(roster, id, 'elias-wrist-r').ok, true); // M_R_Wrist shared
  // The rest are model-specific meshes and refuse. Note the case trap:
  // Cass has "M_U_acce", Elias/Enzo have "M_U_Acce" — different strings,
  // treated as different meshes, not silently matched.
  const refuses = [
    ['big_cass', 'finn-elbowpad-r', 'M_R_Elbowpad'],
    ['finn_balor_2019', 'enzo-pierce', 'M_Pierce'],
    ['finn_balor_2019', 'cass-acc-upper', 'M_U_acce'],
    ['finn_balor_2019', 'elias-acc-upper', 'M_U_Acce'],
    ['finn_balor_2019', 'enzo-acc-arm-l', 'M_L_A_Acce'],
  ];
  for (const [model, part, mesh] of refuses) {
    const t = rosterWith(model);
    const r = engine.applyPart(t.roster, t.id, part);
    assert.equal(r.ok, false, `${part} onto ${model} must refuse`);
    assert.equal(r.code, 'MISSING_MESH');
    assert.ok(r.reason.includes(`"${mesh}"`));
  }
});

test('cross-character: full outfit from mixed sources coexists (different subSlots, shared meshes)', () => {
  // Target Elias: tops (own), bottoms (Cass, M_Bottoms shared),
  // shoes (Finn, M_Shoes shared), combinations (Enzo, M_Combinations shared).
  const { roster, id } = rosterWith('elias', 'Elias');
  for (const part of ['elias-tops', 'cass-bottoms', 'finn-shoes', 'enzo-combinations']) {
    const r = engine.applyPart(roster, id, part);
    assert.equal(r.ok, true, `${part}: ${JSON.stringify(r)}`);
  }
  assert.equal(engine.listApplied(roster, id, 'in-ring').length, 4);
});

test('material params: skin tone, two-tone hair colour, eye colour apply to all 4 models', () => {
  for (const model of Object.keys(MODELS)) {
    const { roster, id } = rosterWith(model);
    assert.equal(engine.applyPart(roster, id, 'param-skin-tone', { value: { tone: '#8a5a3b' } }).ok, true);
    assert.equal(engine.applyPart(roster, id, 'param-hair-colour', { value: { primary: '#111111', secondary: '#aa0000' } }).ok, true);
    assert.equal(engine.applyPart(roster, id, 'param-eye-colour', { value: { colour: '#3366ff' } }).ok, true);
  }
});

test('eye colour composes with (does not replace) an eyes mesh swap', () => {
  const { roster, id } = rosterWith('big_cass', 'Cass');
  assert.equal(engine.applyPart(roster, id, 'finn-eyes').ok, true);
  const r = engine.applyPart(roster, id, 'param-eye-colour', { value: { colour: '#00aa55' } });
  assert.equal(r.ok, true);
  const applied = engine.listApplied(roster, id, 'in-ring').map((e) => e.partId);
  assert.ok(applied.includes('finn-eyes') && applied.includes('param-eye-colour'));
});

test('RECONCILED hair rule: Finn/Cass (J_Head-only) hair swaps all-to-all; Elias/Enzo rigged hair fits only its own model', () => {
  // Finn/Cass M_Hair is driven by J_Head only — it transplants anywhere.
  for (const model of Object.keys(MODELS)) {
    const { roster, id } = rosterWith(model);
    assert.equal(engine.applyPart(roster, id, 'finn-hair').ok, true, `finn-hair onto ${model}`);
    const t2 = rosterWith(model);
    assert.equal(engine.applyPart(t2.roster, t2.id, 'cass-hair').ok, true, `cass-hair onto ${model}`);
  }
  // Elias/Enzo M_Hair IS the rigged mesh (same mesh, same strand weights)
  // — there is no unrigged fallback. Cross-model refuses MISSING_JOINTS;
  // own-model fits, for both the plain id and the -rigged alias.
  for (const [model, part] of [
    ['finn_balor_2019', 'elias-hair'], ['big_cass', 'elias-hair'],
    ['enzo_amore', 'elias-hair'], ['finn_balor_2019', 'enzo-hair'],
    ['elias', 'enzo-hair'],
  ]) {
    const { roster, id } = rosterWith(model);
    const r = engine.applyPart(roster, id, part);
    assert.equal(r.ok, false, `${part} onto ${model} must refuse`);
    assert.equal(r.code, 'MISSING_JOINTS');
    assert.match(r.reason, /no unrigged version/);
  }
  const { roster, id } = rosterWith('elias', 'Elias');
  assert.equal(engine.applyPart(roster, id, 'elias-hair').ok, true);
  assert.equal(engine.applyPart(roster, id, 'elias-hair-rigged').ok, false); // same layer already occupied
  const { roster: r2, id: id2 } = rosterWith('enzo_amore', 'Enzo');
  assert.equal(engine.applyPart(r2, id2, 'enzo-hair').ok, true);
  assert.equal(engine.applyPart(r2, id2, 'enzo-hair-rigged').ok, false); // same layer already occupied
});

test('beard: M_Combinations beard parts swap shared-slot on all 4 models', () => {
  for (const model of Object.keys(MODELS)) {
    const { roster, id } = rosterWith(model);
    assert.equal(engine.applyPart(roster, id, 'enzo-beard').ok, true, `enzo-beard onto ${model}`);
  }
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  assert.equal(engine.applyPart(roster, id, 'finn-beard').ok, true);
});

// ---------- Refusals: missing geometry, never invented ----------

test('refusal: tattoo / mask / face-paint / eyebrow requests refuse (no such part/mesh); beard is NOT in this list any more', () => {
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  for (const bad of ['tattoo-dragon', 'mask-lucha', 'face-paint-war', 'eyebrows-thick']) {
    const r = engine.applyPart(roster, id, bad);
    assert.equal(r.ok, false, bad);
    assert.equal(r.code, 'UNKNOWN_PART');
    assert.match(r.reason, /No geometry was invented/);
  }
  // A made-up beard part id still refuses — but a REAL beard part exists
  // now (M_Combinations carrier), so the bare category id is UNKNOWN_PART
  // (name a beard part), not "no beard geometry".
  const r0 = engine.applyPart(roster, id, 'beard-1');
  assert.equal(r0.ok, false);
  assert.equal(r0.code, 'UNKNOWN_PART');
  const r = engine.applyPart(roster, id, 'beard/facial hair');
  assert.equal(r.ok, false);
  assert.equal(r.code, 'UNKNOWN_PART');
  assert.match(r.reason, /no part with id/);
  // Elias eyeshadow existing does NOT make face paint exist.
  const r2 = engine.applyPart(roster, id, 'face paint');
  assert.equal(r2.ok, false);
  assert.equal(r2.code, 'MISSING_MESH');
});

test('one mesh, one application: M_Combinations cannot be held as both clothing and beard', () => {
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  assert.equal(engine.applyPart(roster, id, 'finn-combinations').ok, true);
  const r = engine.applyPart(roster, id, 'finn-beard');
  assert.equal(r.ok, false);
  assert.equal(r.code, 'CONFLICT');
  assert.match(r.reason, /already applied as part "finn-combinations"/);
  assert.equal(engine.removePart(roster, id, 'finn-combinations', 'in-ring').ok, true);
  assert.equal(engine.applyPart(roster, id, 'finn-beard').ok, true);
});

test('refusal: rigged hair onto a model without that hair rig names the missing joints', () => {
  const cases = [
    ['finn_balor_2019', 'elias-hair-rigged'],
    ['big_cass', 'elias-hair-rigged'],
    ['finn_balor_2019', 'enzo-hair-rigged'],
    ['elias', 'enzo-hair-rigged'], // Enzo rig needs Hair_b19+; Elias stops at b18
    ['enzo_amore', 'elias-hair-rigged'], // Elias rig needs Hair_b00_00 etc.; Enzo lacks them
  ];
  for (const [model, part] of cases) {
    const { roster, id } = rosterWith(model);
    const r = engine.applyPart(roster, id, part);
    assert.equal(r.ok, false, `${part} onto ${model} must refuse`);
    assert.equal(r.code, 'MISSING_JOINTS');
    assert.ok(r.missingJoints.length > 0);
    assert.match(r.reason, /hair-rig joints/);
    assert.match(r.reason, /missing \d+ of them/);
    assert.match(r.reason, /No joints were invented/);
    assert.equal(engine.listApplied(roster, id, 'in-ring').length, 0, 'refusal leaves nothing applied');
  }
});

test('refusal: book-named person (no model) refuses with NO_MODEL; custom refuses mesh parts', () => {
  const roster = engine.createRoster();
  const book = engine.createCharacter(roster, { name: 'Marquis Whitacre', kind: 'book-named' });
  assert.equal(book.ok, true);
  const r = engine.applyPart(roster, book.character.id, 'finn-hair');
  assert.equal(r.ok, false);
  assert.equal(r.code, 'NO_MODEL');
  assert.match(r.reason, /no model in hand/);
  const custom = engine.createCharacter(roster, { name: 'My CAW', kind: 'custom' });
  const r2 = engine.applyPart(roster, custom.character.id, 'finn-hair');
  assert.equal(r2.ok, false);
  assert.equal(r2.code, 'MISSING_MESH');
  assert.match(r2.reason, /no source mesh in hand/);
  // Custom characters CAN record material parameters (CAS values, not geometry).
  const r3 = engine.applyPart(roster, custom.character.id, 'param-skin-tone', { value: { tone: '#c09060' } });
  assert.equal(r3.ok, true);
});

test('refusal: unknown character / part / attire slot', () => {
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  assert.equal(engine.applyPart(roster, 'cas-9999', 'finn-hair').code, 'UNKNOWN_CHARACTER');
  assert.equal(engine.applyPart(roster, id, 'finn-hair', { attireSlot: 'backstage' }).code, 'INVALID_ATTIRE_SLOT');
});

// ---------- Conflicts: resolve by explicit replace, never silently ----------

test('conflict: second part on an occupied layer refuses and leaves the first untouched', () => {
  const { roster, id } = rosterWith('big_cass', 'Cass');
  assert.equal(engine.applyPart(roster, id, 'finn-hair').ok, true);
  const r = engine.applyPart(roster, id, 'cass-hair');
  assert.equal(r.ok, false);
  assert.equal(r.code, 'LAYER_OCCUPIED');
  assert.equal(r.conflictWith, 'finn-hair');
  assert.deepEqual(engine.listApplied(roster, id, 'in-ring').map((e) => e.partId), ['finn-hair']);
});

test('conflict: replace:true replaces explicitly and names the replaced part', () => {
  const { roster, id } = rosterWith('big_cass', 'Cass');
  engine.applyPart(roster, id, 'finn-hair');
  const r = engine.applyPart(roster, id, 'cass-hair', { replace: true });
  assert.equal(r.ok, true);
  assert.equal(r.replaced, 'finn-hair');
  assert.deepEqual(engine.listApplied(roster, id, 'in-ring').map((e) => e.partId), ['cass-hair']);
});

test('conflict: bald flag vs hairstyle refuses (real parts, no fixture)', () => {
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  assert.equal(engine.setFlag(roster, id, 'bald', true).ok, true);
  const r = engine.applyPart(roster, id, 'cass-hair');
  assert.equal(r.ok, false);
  assert.equal(r.code, 'CONFLICT');
  assert.match(r.reason, /bald/);
  assert.equal(engine.listApplied(roster, id, 'in-ring').length, 0);
});

test('conflict: mask vs face paint refuses (FIXTURE parts — proves the rule, not the geometry)', () => {
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  assert.equal(engine.applyPart(roster, id, 'fixture-mask', {}, FIXTURES).ok, true);
  const r = engine.applyPart(roster, id, 'fixture-face-paint', {}, FIXTURES);
  assert.equal(r.ok, false);
  assert.equal(r.code, 'CONFLICT');
  assert.equal(r.conflictWith, 'fixture-mask');
  assert.match(r.reason, /faceOverlay/);
  // Explicit replace resolves it and records the removal.
  const r2 = engine.applyPart(roster, id, 'fixture-face-paint', { replace: true }, FIXTURES);
  assert.equal(r2.ok, true);
  assert.equal(r2.replaced, 'fixture-mask');
});

test('conflict: clean-shaven flag vs beard refuses (FIXTURE beard — proves the rule only)', () => {
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  assert.equal(engine.setFlag(roster, id, 'cleanShaven', true).ok, true);
  const r = engine.applyPart(roster, id, 'fixture-beard', {}, FIXTURES);
  assert.equal(r.ok, false);
  assert.equal(r.code, 'CONFLICT');
  assert.match(r.reason, /clean-shaven/);
});

// ---------- Layer capacity ----------

test('capacity: 61st attire layer refuses LAYER_FULL (FIXTURE fill — proves the cap logic)', () => {
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  const fill = [];
  for (let i = 0; i < 61; i++) fill.push(fixturePart(`fixture-fill-${i}`, 'clothing', `fill-${i}`));
  for (let i = 0; i < 60; i++) {
    assert.equal(engine.applyPart(roster, id, `fixture-fill-${i}`, {}, fill).ok, true);
  }
  const r = engine.applyPart(roster, id, 'fixture-fill-60', {}, fill);
  assert.equal(r.ok, false);
  assert.equal(r.code, 'LAYER_FULL');
  assert.match(r.reason, /60\/60/);
});

// ---------- Attire isolation ----------

test('attires: in-ring and entrance are independent; a part never leaks across', () => {
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  assert.equal(engine.applyPart(roster, id, 'finn-jacket', { attireSlot: 'in-ring' }).ok, true);
  assert.equal(engine.applyPart(roster, id, 'cass-shoes', { attireSlot: 'entrance' }).ok, true);
  assert.deepEqual(engine.listApplied(roster, id, 'in-ring').map((e) => e.partId), ['finn-jacket']);
  assert.deepEqual(engine.listApplied(roster, id, 'entrance').map((e) => e.partId), ['cass-shoes']);
});

test('removePart removes only the named part', () => {
  const { roster, id } = rosterWith('finn_balor_2019', 'Finn');
  engine.applyPart(roster, id, 'finn-jacket');
  assert.equal(engine.removePart(roster, id, 'finn-jacket', 'in-ring').ok, true);
  assert.equal(engine.listApplied(roster, id, 'in-ring').length, 0);
  assert.equal(engine.removePart(roster, id, 'finn-jacket', 'in-ring').code, 'PART_NOT_APPLIED');
});

// ---------- Persistence: Story/Career/Universe persist, Exhibition does not ----------

function tmpStore() {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'bannon-cas-swap-'));
  return { dir, file: path.join(dir, 'save.json') };
}

test('persistence: Story mode persists across reload; Exhibition does NOT stick', () => {
  const { dir, file } = tmpStore();
  const store = new persistence.DurableStore(file);
  const roster = engine.createRoster();
  const made = engine.createCharacter(roster, { name: 'Finn', kind: 'model', sourceModel: 'finn_balor_2019' });
  const cid = made.character.id;
  const cass = engine.createCharacter(roster, { name: 'Cass', kind: 'model', sourceModel: 'big_cass' });
  const cassId = cass.character.id;

  // Story: apply + save, reload, still there.
  const story = persistence.beginSession(store, 'story', roster);
  assert.equal(story.ok, true);
  const s1 = persistence.applyInSession(story.session, cid, 'cass-hair');
  assert.equal(s1.ok, true);
  assert.equal(s1.persisted, true);
  persistence.endSession(story.session);
  const loaded1 = store.load();
  assert.equal(loaded1.ok, true);
  assert.equal(loaded1.mode, 'story');
  assert.ok(engine.listApplied(loaded1.roster, cid, 'in-ring').some((e) => e.partId === 'cass-hair'));

  // Exhibition: apply in session, visible in the overlay, gone after endSession.
  const before = fs.readFileSync(file, 'utf8');
  const ex = persistence.beginSession(store, 'exhibition', loaded1.roster);
  assert.equal(ex.session.persistent, false);
  const x1 = persistence.applyInSession(ex.session, cassId, 'finn-shoes');
  assert.equal(x1.ok, true);
  assert.equal(x1.persisted, false);
  assert.equal(x1.overlayOnly, true);
  assert.ok(engine.listApplied(ex.session.roster, cassId, 'in-ring').some((e) => e.partId === 'finn-shoes'));
  const ended = persistence.endSession(ex.session);
  assert.equal(ended.discarded, true);
  assert.equal(ended.persisted, false);
  assert.equal(fs.readFileSync(file, 'utf8'), before, 'exhibition must not touch the durable file');
  const loaded2 = store.load();
  assert.equal(engine.listApplied(loaded2.roster, cassId, 'in-ring').length, 0,
    'exhibition jacket must not be in the durable save');  assert.ok(engine.listApplied(loaded2.roster, cid, 'in-ring').some((e) => e.partId === 'cass-hair'),
    'earlier Story change must survive the exhibition session');

  fs.rmSync(dir, { recursive: true, force: true });
});

test('persistence: Career and Universe persist; Exhibition cannot save directly', () => {
  const { dir, file } = tmpStore();
  const store = new persistence.DurableStore(file);
  const roster = engine.createRoster();
  const made = engine.createCharacter(roster, { name: 'Elias', kind: 'model', sourceModel: 'elias' });
  const perMode = { career: 'enzo-shoes', universe: 'cass-bottoms' };
  for (const mode of ['career', 'universe']) {
    const s = persistence.beginSession(store, mode, roster);
    const r = persistence.applyInSession(s.session, made.character.id, perMode[mode]);
    assert.equal(r.ok, true, mode);
    assert.equal(r.persisted, true, mode);
    persistence.endSession(s.session);
    assert.equal(store.load().mode, mode);
  }
  assert.equal(store.save(roster, 'exhibition').ok, false);
  assert.equal(store.save(roster, 'exhibition').code, 'NOT_PERSISTENT_MODE');
  assert.equal(persistence.beginSession(store, 'arcade').code, 'INVALID_MODE');
  fs.rmSync(dir, { recursive: true, force: true });
});
