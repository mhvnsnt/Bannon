// Lane E pure-logic tests (node, no browser). Run: node test_lane_E_pure.cjs
// Asserts the numbers in _frag_E1_CAMERA_BLOOM_ENTRANCE.js.
'use strict';
const assert = require('assert');
const E = require('../_frag_E1_CAMERA_BLOOM_ENTRANCE.js');

let n = 0;
function check(name, fn) { n++; fn(); console.log('PASS ' + name); }

// --- E-CAM: match camera ---
check('matchDist sep 2 -> 4.5', () => assert.strictEqual(E.matchDist(2, false, false), 4.5));
check('matchDist sep 0 clamps to 4.0', () => assert.strictEqual(E.matchDist(0, false, false), 4.0));
check('matchDist sep 10 clamps to 6.5', () => assert.strictEqual(E.matchDist(10, false, false), 6.5));
check('matchDist portrait +2.6', () => assert.strictEqual(E.matchDist(2, true, false), 7.1));
check('matchDist lowAction +0.5', () => assert.strictEqual(E.matchDist(2, false, true), 5.0));
check('hardZ(4.5) = 5.075', () => assert.ok(Math.abs(E.hardZ(4.5) - 5.075) < 1e-9, E.hardZ(4.5)));
check('frameFraction new camera ~0.37 at 5.15 m', () => {
  const f = E.frameFraction(5.15);
  assert.ok(f > 0.34 && f < 0.40, 'got ' + f);
});
check('frameFraction old camera ~0.21 at 9.3 m', () => {
  const f = E.frameFraction(9.3);
  assert.ok(f > 0.19 && f < 0.23, 'got ' + f);
});
check('new camera more than 1.6x the old frame fraction', () => {
  assert.ok(E.frameFraction(5.15) / E.frameFraction(9.3) > 1.6);
});

// --- E-ENT: entrance shots ---
check('entrance: every shot py >= 1.6 (above seated heads)', () => {
  for (const k of Object.keys(E.ENTRANCE_SHOTS)) {
    assert.ok(E.ENTRANCE_SHOTS[k].py >= 1.6, k + ' py=' + E.ENTRANCE_SHOTS[k].py);
  }
});
check('entrance: RAMP lateral 1.4 inside ramp corridor (rampHalf 1.9)', () => {
  assert.ok(Math.abs(E.ENTRANCE_SHOTS.RAMP.px) < 1.9);
});
check('entrance: RING raised from 0.85 to 1.6', () => {
  assert.strictEqual(E.ENTRANCE_SHOTS.RING.py, 1.6);
});

// --- E-BLOOM + E-ROPE ---
check('bloom retune: strength down, threshold up', () => {
  assert.ok(E.BLOOM.strength < 1.35 && E.BLOOM.strength > 0.5, E.BLOOM.strength);
  assert.ok(E.BLOOM.threshold > 0.72 && E.BLOOM.threshold <= 0.9, E.BLOOM.threshold);
  assert.ok(E.BLOOM.radius < 0.52, E.BLOOM.radius);
});
check('rope emissive 0.7, below both old values (2.2 / 1.4)', () => {
  assert.strictEqual(E.ROPE_EMISSIVE, 0.7);
});

// --- E-PROPS: placement ---
const UNCHANGED = {
  BARBWIRE_BAT: [-4.6, 0, -2.6], SHOVEL: [4.6, 0, -2.6],
  STEEL_STEPS: [6.4, 0, 4.2], ANNOUNCE_DESK: [0, 0, -5.4],
  WOOD_CRATE: [5.6, 0, -4.2], CARDBOARD_BOX: [-6.4, 0, -4.4]
};
check('props: no moved item in the hard-cam corridor', () => {
  for (const k of Object.keys(E.PROP_SPAWNS)) {
    const p = E.PROP_SPAWNS[k];
    assert.strictEqual(E.propInCameraCorridor(p[0], p[2]), false, k);
  }
});
check('props: all moved items clear of the ramp corridor |x|<2', () => {
  for (const k of Object.keys(E.PROP_SPAWNS)) {
    assert.ok(Math.abs(E.PROP_SPAWNS[k][0]) >= 4.2, k);
  }
});
check('props: min pairwise spacing across all 10 spawns >= 1.0 m', () => {
  const all = Object.assign({}, UNCHANGED, E.PROP_SPAWNS);
  const keys = Object.keys(all);
  let min = Infinity, pair = null;
  for (let i = 0; i < keys.length; i++) for (let j = i + 1; j < keys.length; j++) {
    const a = all[keys[i]], b = all[keys[j]];
    const d = Math.hypot(a[0] - b[0], a[2] - b[2]);
    if (d < min) { min = d; pair = keys[i] + '/' + keys[j]; }
  }
  console.log('   min spacing ' + min.toFixed(2) + ' m (' + pair + ')');
  assert.ok(min >= 1.0, 'min ' + min + ' at ' + pair);
});
check('props: corridor predicate flags the OLD table position', () => {
  assert.strictEqual(E.propInCameraCorridor(0, 3.9), true);
});

// --- E-CROWD: P1-6 completion spec ---
check('crowd fix spec names the three missing pieces', () => {
  assert.ok(E.CROWD_FIX.specBucket.indexOf('billboard: []') !== -1);
  assert.ok(E.CROWD_FIX.material.indexOf('billboard') !== -1);
  assert.ok(E.CROWD_FIX.material.indexOf('DoubleSide') !== -1);
  assert.ok(E.CROWD_FIX.aPatternKinds.indexOf('billboard') !== -1);
});

console.log('ALL LANE E PURE TESTS PASSED: ' + n + ' checks');
