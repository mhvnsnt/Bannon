'use strict';
// Headless tests for BANNON_BRAWL_ARENAS — dependency-free, node:test only.
// Run: node --test BANNON_BRAWL_ARENAS.test.cjs
const test = require('node:test');
const assert = require('node:assert/strict');
const B = require('./BANNON_BRAWL_ARENAS.js');

const REQUIRED_24 = ['backstage', 'warehouse', 'parking-lot', 'locker-room', 'desert', 'strip-club', 'barroom', 'swamp', 'boiler-room', 'oval-office', 'white-house-lawn', 'lobby', 'hallway', 'casino-roof', 'dungeon', 'temple', 'banyan-ring', 'museum', 'ruins', 'bridge', 'graveyard', 'scaffold-crane', 'street', 'parking-garage'];

test('48 arenas are choosable, no refusals in the picker', () => {
  assert.equal(B.ARENAS.length, 48);
  assert.equal(B.pickerState().total, 48);
  assert.equal(B.pickerState().choosable, 48);
  assert.equal(B.pickerState().refused, 0);
  assert.deepEqual(B.validateAll(), []);
});

test('all 24 owner-named settings are present and choosable', () => {
  for (const id of REQUIRED_24) {
    assert.equal(B.isChoosable(id), true, id);
    assert.equal(B.getArena(id).id, id);
  }
});

test('ids are unique, lowercase kebab-case', () => {
  const ids = B.ARENAS.map((a) => a.id);
  assert.equal(new Set(ids).size, ids.length);
  for (const id of ids) assert.match(id, /^[a-z0-9]+(-[a-z0-9]+)*$/);
});

test('every arena has the required fields', () => {
  for (const a of B.ARENAS) {
    for (const f of ['id', 'name', 'setting', 'source', 'ring', 'crowd', 'weapons', 'lighting', 'collision', 'modesAllowed']) assert.ok(f in a, `${a.id} missing ${f}`);
    assert.equal(typeof a.name, 'string');
    assert.ok(a.name.length > 0);
    assert.equal(typeof a.setting, 'string');
    assert.ok(a.source.book && a.source.ref && a.source.file);
  }
});

test('every arena allows all four modes', () => {
  for (const a of B.ARENAS) assert.deepEqual([...a.modesAllowed].sort(), ['Career', 'Exhibition', 'Story', 'Universe']);
  for (const m of B.MODES) assert.equal(B.arenasForMode(m).length, 48, m);
});

test('no invented 2K26 path: glb/glbPath are null on every arena', () => {
  for (const a of B.ARENAS) {
    assert.equal(a.glb, null, a.id);
    assert.equal(a.glbPath, null, a.id);
    assert.equal(a.realGeometry, false, a.id);
  }
});

test('stand-in labelling is honest on every arena', () => {
  for (const a of B.ARENAS) assert.equal(a.isStandIn, true, a.id);
  const kinds = new Set(B.ARENAS.map((a) => a.geometryKind));
  assert.ok(kinds.has('stand-in'));
  assert.equal(B.getArena('the-pit').geometryKind, 'canon-spec');
  assert.equal(B.getArena('locker-room').geometryKind, 'island-spec');
  assert.equal(B.getArena('parking-lot').geometryKind, 'island-spec');
  assert.equal(B.getArena('street').geometryKind, 'island-spec');
  assert.equal(B.getArena('backstage').geometryKind, 'transition-only');
  assert.equal(B.getArena('hallway').geometryKind, 'transition-only');
  // Only The Pit has a canon spec in hand; everything else is stand-in geometry.
  assert.equal(B.ARENAS.filter((a) => a.geometryKind === 'canon-spec').length, 1);
});

test('ring flag: only banyan-ring and tower-of-babel have a ring', () => {
  assert.equal(B.getArena('banyan-ring').ring, true);
  assert.equal(B.getArena('tower-of-babel').ring, true);
  assert.equal(B.ARENAS.filter((a) => a.ring).length, 2);
  assert.equal(B.getArena('backstage').ring, false);
  assert.equal(B.getArena('parking-lot').ring, false);
});

test('crowd is a boolean and only some arenas have one', () => {
  for (const a of B.ARENAS) assert.equal(typeof a.crowd, 'boolean', a.id);
  assert.equal(B.getArena('strip-club').crowd, true);
  assert.equal(B.getArena('desert').crowd, false);
  assert.ok(B.ARENAS.some((a) => a.crowd) && B.ARENAS.some((a) => !a.crowd));
});

test('weapons are non-empty lists on every arena', () => {
  for (const a of B.ARENAS) {
    assert.ok(Array.isArray(a.weapons) && a.weapons.length >= 2, a.id);
    for (const w of a.weapons) assert.equal(typeof w, 'string');
  }
  assert.ok(B.getArena('scaffold-crane').weapons.includes('rebar'));
  assert.ok(B.getArena('museum').weapons.some((w) => /spray paint|frame|sculpture/i.test(w)));
  assert.ok(B.getArena('oval-office').weapons.some((w) => /Resolute Desk/i.test(w)));
});

test('lighting rig present on every arena', () => {
  for (const a of B.ARENAS) {
    assert.ok(a.lighting.rig && typeof a.lighting.rig === 'string', a.id);
    assert.ok(Array.isArray(a.lighting.fixtures) && a.lighting.fixtures.length > 0, a.id);
    assert.ok(['none', 'light', 'heavy'].includes(a.lighting.fog), a.id);
  }
});

test('collision bounds are valid (min < max on every axis) on every arena', () => {
  for (const a of B.ARENAS) {
    const { min, max } = a.collision.bounds;
    assert.ok(min[0] < max[0] && min[1] < max[1] && min[2] < max[2], a.id);
    assert.equal(a.collision.floorY, 0, a.id);
    assert.ok(a.collision.playableWidth > 0 && a.collision.playableDepth > 0, a.id);
    assert.equal(typeof a.collision.fallOff, 'boolean', a.id);
  }
  assert.equal(B.getArena('scaffold-crane').collision.fallOff, true);
  assert.equal(B.getArena('casino-roof').collision.fallOff, true);
  assert.equal(B.getArena('tower-of-babel').collision.fallOff, true);
  assert.equal(B.getArena('locker-room').collision.fallOff, false);
});

test('getArena is case/space tolerant; unknown id throws and lists choosable ids', () => {
  assert.equal(B.getArena('Parking Lot').id, 'parking-lot');
  assert.equal(B.getArena('OVAL_OFFICE').id, 'oval-office');
  assert.throws(() => B.getArena('wwe-arena-99'), /Unknown brawl arena id/);
  assert.throws(() => B.getArena('wwe-arena-99'), /parking-lot/);
  assert.equal(B.isChoosable('nope'), false);
  assert.equal(B.isChoosable('desert'), true);
});

test('buildStandInStage is deterministic and headless (primitives + lighting + collision, no GLB)', () => {
  const s1 = B.buildStandInStage('desert');
  const s2 = B.buildStandInStage('desert');
  assert.deepEqual(s1, s2);
  assert.equal(s1.kind, 'procedural-stand-in');
  assert.equal(s1.isStandIn, true);
  assert.equal(s1.glb, null);
  assert.equal(s1.glbPath, null);
  assert.ok(s1.primitives.length >= 5);
  assert.ok(s1.primitives.some((p) => p.type === 'floor'));
  assert.ok(s1.primitives.some((p) => p.type === 'prop'));
  assert.ok(s1.lighting.rig);
  assert.ok(s1.collision.bounds);
  assert.match(s1.label, /STAND-IN/);
  const ring = B.buildStandInStage('banyan-ring');
  assert.ok(ring.primitives.some((p) => p.type === 'ring'));
  const noRing = B.buildStandInStage('swamp');
  assert.ok(!noRing.primitives.some((p) => p.type === 'ring'));
});

test('playBrawl plays headless in every mode for every arena', () => {
  for (const a of B.ARENAS) {
    for (const m of B.MODES) {
      const r = B.playBrawl({ arenaId: a.id, mode: m, participants: ['Bannon', 'Finxsse'] });
      assert.equal(r.status, 'playable-headless', `${a.id}/${m}`);
      assert.equal(r.playable, true);
      assert.equal(r.refused, false);
      assert.equal(r.arena.id, a.id);
      assert.ok(r.stage.primitives.length >= 5);
      assert.ok(r.weapons.length >= 2);
    }
  }
});

test('Exhibition does NOT persist changes; Story/Career/Universe do', () => {
  const ex = B.playBrawl({ arenaId: 'barroom', mode: 'Exhibition', persist: true });
  assert.equal(ex.persistent, false);
  assert.deepEqual(ex.persistedChanges, []);
  assert.match(ex.persistenceNote, /does NOT persist/);
  for (const m of ['Story', 'Career', 'Universe']) {
    const r = B.playBrawl({ arenaId: 'barroom', mode: m });
    assert.equal(r.persistent, true, m);
    assert.equal(r.persistedChanges.length, 1, m);
  }
  const ex2 = B.exhibitionBrawl('desert', ['Bannon']);
  assert.equal(ex2.persistent, false);
  assert.deepEqual(ex2.persistedChanges, []);
});

test('playBrawl requires an arena and a known mode', () => {
  assert.throws(() => B.playBrawl({}), /arenaId is required/);
  assert.throws(() => B.playBrawl({ arenaId: 'desert', mode: 'Arcade' }), /unknown mode/);
  assert.throws(() => B.playBrawl({ arenaId: 'nope' }), /Unknown brawl arena/);
});

test('storyModeBrawl wires Story segments to their book arena', () => {
  const r = B.storyModeBrawl('B5-A35', null, ['Bannon', 'El Toro de Oro']);
  assert.equal(r.arena.id, 'oval-office');
  assert.equal(r.mode, 'Story');
  assert.equal(r.persistent, true);
  assert.equal(r.segmentId, 'B5-A35');
  assert.equal(B.storyModeBrawl('B6-A01', null, []).arena.id, 'strip-club');
  assert.equal(B.storyModeBrawl('B6-A02', null, []).arena.id, 'desert');
  assert.equal(B.storyModeBrawl('B5-A27', null, []).arena.id, 'boiler-room');
  assert.equal(B.storyModeBrawl('B5-A36', null, []).arena.id, 'banyan-ring');
  assert.equal(B.storyModeBrawl('B6-A05', null, []).arena.id, 'dungeon');
  assert.equal(B.storyModeBrawl('B6-B07', null, []).arena.id, 'casino-roof');
  // Explicit override: any choosable arena can replace the mapped one.
  assert.equal(B.storyModeBrawl('B5-A35', 'swamp', []).arena.id, 'swamp');
  assert.throws(() => B.storyModeBrawl('B9-XXX', null, []), /no arena given/);
});

test('Career / Universe / Exhibition wrappers route to the right mode', () => {
  assert.equal(B.careerBrawl('warehouse', []).mode, 'Career');
  assert.equal(B.careerBrawl('warehouse', []).persistent, true);
  assert.equal(B.universeBrawl('street', []).mode, 'Universe');
  assert.equal(B.universeBrawl('street', []).persistent, true);
  assert.equal(B.exhibitionBrawl('museum', []).mode, 'Exhibition');
  assert.equal(B.exhibitionBrawl('museum', []).persistent, false);
});

test('searchArenas finds by setting, name, weapon and book ref', () => {
  assert.ok(B.searchArenas('desert').some((a) => a.id === 'desert'));
  assert.ok(B.searchArenas('rebar').some((a) => a.id === 'scaffold-crane'));
  assert.ok(B.searchArenas('B6-A01').some((a) => a.id === 'strip-club'));
  assert.equal(B.searchArenas('').length, 48);
  assert.equal(B.searchArenas('zzzz-no-match').length, 0);
});

test('pickerState lists every arena with its choosability flags', () => {
  const p = B.pickerState('Story');
  assert.equal(p.mode, 'Story');
  assert.equal(p.arenas.length, 48);
  for (const a of p.arenas) {
    assert.equal(a.isStandIn, true);
    assert.deepEqual(a.modesAllowed, B.MODES);
  }
  assert.throws(() => B.pickerState('Arcade'), /Unknown mode/);
});

test('validateArena catches a fabricated GLB path', () => {
  const bad = { ...B.getArena('desert'), glbPath: '2k26/arena/desert.pac' };
  assert.ok(B.validateArena(bad).some((e) => /glb/i.test(e)));
  const bad2 = { ...B.getArena('desert'), isStandIn: false };
  assert.ok(B.validateArena(bad2).some((e) => /isStandIn/i.test(e)));
});
