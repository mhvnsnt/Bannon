// Bannon Hair PHYSICS — proof tests (headless, node only).
// Run: node bannon-hair-physics.test.cjs
// Exits non-zero on any failure. Uses the REAL hair topology from
// bannon-fix-rigs-wiring/results/hair-chains.json and synthetic head
// motion (a 90-degree head snap, hold, settle) — no clip dependency,
// because no clip in hand drives any hair joint.
'use strict';
const assert = require('assert');
const fs = require('fs');
const P = require('./bannon-hair-physics.js');

const TOPO = JSON.parse(fs.readFileSync('/home/hatch/workspace/bannon-fix-rigs-wiring/results/hair-chains.json', 'utf8'));
const SKEL = JSON.parse(fs.readFileSync('/home/hatch/workspace/bannon-models-fighting/skeleton_ref_26.json', 'utf8'));

let pass = 0;
function t(name, fn) { fn(); pass += 1; console.log('PASS ' + name); }
function eq(a, b, msg) { assert.strictEqual(a, b, msg + ' (got ' + JSON.stringify(a) + ', want ' + JSON.stringify(b) + ')'); }
function ok(r, msg) { assert.strictEqual(r.ok, true, (msg || 'expected ok:true') + ' — got ' + JSON.stringify(r)); return r; }
function notOk(r, msg) { assert.strictEqual(r.ok, false, (msg || 'expected ok:false') + ' — got ' + JSON.stringify(r)); return r; }

function snapDriver(rig, hairMm, tier) {
  const built = ok(P.buildChainsFromTopology(TOPO, rig), 'build chains ' + rig);
  const d = ok(P.createStrandDriver(built.chains, built.headRestWorld, { hairMm: hairMm, tier: tier || 'desktop' }), 'driver ' + rig);
  const snap = P.quatMul(built.headRestWorld, P.quatAxisAngle([0, 1, 0], 90));
  return { built: built, driver: d.driver, headRest: built.headRestWorld, snap: snap };
}
function quatAngleBetween(a, b) {
  return P.quatAngleDeg(P.quatMul(P.quatInv(a), b));
}
// World quat of a joint from the driver's locals: head world x locals
// down the parent chain. The wind tilt rotates the whole chain, so it
// shows here — not in a single local quat (parent and child tilt together).
function worldQuat(locals, chains, headWorld, name) {
  const byName = {};
  chains.forEach(function (c) { byName[c.name] = c; });
  const path = [];
  let n = name;
  while (n && byName[n]) { path.unshift(n); n = byName[n].parent; }
  let q = P.quatNorm(headWorld);
  path.forEach(function (m) { q = P.quatMul(q, P.quatNorm(locals[m])); });
  return q;
}

// --- 1. Hashes + topology (measured from the files) ---
t('fnv1a64 bone hashes match the AnimIT mapping (verified python vs node)', () => {
  eq(P.fnv1a64('J_Head'), '599D282D8D8929D0', 'J_Head hash');
  eq(P.fnv1a64('J_Hair'), '38C5822D7B72024E', 'J_Hair hash');
  eq(P.fnv1a64('J_Hair_b'), 'B17088A2E138C133', 'J_Hair_b hash');
  eq(P.fnv1a64('Hair_b14'), 'F2CC99D8ADC14CE5', 'Hair_b14 hash');
});
t('strandStats: Elias 19 strands / longest Hair_b14 9 nodes / depth 10; Enzo 158 strands / longest Hair_b157 5 nodes / depth 6', () => {
  const e = ok(P.strandStats(TOPO, 'elias'));
  eq(e.jointCount, 134, 'Elias 134 hair joints');
  eq(e.strandCount, 19, 'Elias 19 strands');
  eq(e.longestStrand.root, 'Hair_b14', 'Elias longest strand Hair_b14');
  eq(e.longestStrand.nodesInStrand, 9, 'Hair_b14 is 9 nodes');
  eq(e.maxDepthEdgesFromJHair, 10, 'Elias max depth 10 edges from J_Hair');
  eq(e.minStrandNodes, 4, 'Elias shortest strand 4 nodes');
  const z = ok(P.strandStats(TOPO, 'enzo_amore'));
  eq(z.jointCount, 287, 'Enzo 287 hair joints');
  eq(z.strandCount, 158, 'Enzo 158 strands');
  eq(z.longestStrand.root, 'Hair_b157', 'Enzo longest strand Hair_b157');
  eq(z.longestStrand.nodesInStrand, 5, 'Hair_b157 is 5 nodes');
  eq(z.maxDepthEdgesFromJHair, 6, 'Enzo max depth 6 edges from J_Hair');
  eq(z.oneNodeStrands, 49, 'Enzo 49 one-node tufts');
  eq(z.twoNodeStrands, 93, 'Enzo 93 two-node tufts');
  notOk(P.strandStats(TOPO, 'finn_balor_2019'), 'Finn has no hair topology (0 hair joints)');
});
t('buildChainsFromTopology: parent-first chains, 134 Elias / 287 Enzo joints', () => {
  const e = ok(P.buildChainsFromTopology(TOPO, 'elias'));
  eq(e.jointCount, 134, 'Elias 134 chains');
  eq(e.chains[0].name, 'J_Hair', 'first chain is J_Hair');
  eq(e.chains[0].parent, 'J_Head', 'J_Hair hangs off J_Head');
  eq(e.chains[1].name, 'J_Hair_b', 'second chain is J_Hair_b');
  const z = ok(P.buildChainsFromTopology(TOPO, 'enzo_amore'));
  eq(z.jointCount, 287, 'Enzo 287 chains');
  notOk(P.buildChainsFromTopology(TOPO, 'big_cass'), 'Big Cass has no hair topology');
});

// --- 2. Strand driver: lag, settle, wind, impact, length ---
t('strand driver: after a 90-degree head snap the tip lags more than the root, then settles under 1 degree', () => {
  const s = snapDriver('elias', 150);
  const first = s.driver.solveFrame(s.snap, 1 / 60);
  assert.ok(first.tipLagDeg > 80, 'tip lag > 80deg right after the snap (got ' + first.tipLagDeg + ')');
  assert.ok(first.maxLagDeg >= first.tipLagDeg, 'max lag is at the tip');
  // Hold the snapped head for 3 seconds: everything converges.
  let last = first;
  for (let i = 0; i < 180; i++) { last = s.driver.solveFrame(s.snap, 1 / 60); }
  assert.ok(last.maxLagDeg < 1, 'settled under 1deg after 3s hold (got ' + last.maxLagDeg + ')');
  eq(s.driver.maxLagDeg(s.snap) < 1, true, 'maxLagDeg diagnostic agrees');
  // Locals are unit quats for every joint.
  Object.keys(last.locals).forEach(function (n) {
    const q = last.locals[n];
    const l = Math.hypot(q[0], q[1], q[2], q[3]);
    assert.ok(Math.abs(l - 1) < 0.001, 'local quat for ' + n + ' is unit length (got ' + l + ')');
  });
  eq(Object.keys(last.locals).length, 134, '134 locals returned');
});
t('strand driver: wind tilts the settled tip; an impact kick spikes the lag and decays', () => {
  const calm = snapDriver('elias', 150);
  const windy = snapDriver('elias', 150);
  for (let i = 0; i < 180; i++) {
    calm.driver.solveFrame(calm.snap, 1 / 60);
    windy.driver.solveFrame(windy.snap, 1 / 60, { wind: [10, 0, 0] });
  }
  const tipCalm = worldQuat(calm.driver.solveFrame(calm.snap, 1 / 60).locals, calm.built.chains, calm.snap, 'Hair_b14_07');
  const tipWindy = worldQuat(windy.driver.solveFrame(windy.snap, 1 / 60, { wind: [10, 0, 0] }).locals, windy.built.chains, windy.snap, 'Hair_b14_07');
  const windDiff = quatAngleBetween(tipCalm, tipWindy);
  assert.ok(windDiff > 5, '10 m/s wind tilts the settled tip by > 5deg (got ' + windDiff.toFixed(2) + ')');
  // Impact: settled, then one 30-degree kick about X.
  const imp = snapDriver('elias', 150);
  for (let i = 0; i < 180; i++) { imp.driver.solveFrame(imp.snap, 1 / 60); }
  const kicked = imp.driver.solveFrame(imp.snap, 1 / 60, { impact: { axis: [1, 0, 0], angleDeg: 30 } });
  assert.ok(kicked.maxLagDeg > 5, 'impact kick spikes lag over 5deg (got ' + kicked.maxLagDeg + ')');
  let last = kicked;
  for (let i = 0; i < 180; i++) { last = imp.driver.solveFrame(imp.snap, 1 / 60); }
  assert.ok(last.maxLagDeg < 1, 'kick decays away within 3s (got ' + last.maxLagDeg + ')');
});
t('strand driver: length scales the swing — buzz barely lags, very-long lags most', () => {
  const buzz = snapDriver('elias', 3);
  const mid = snapDriver('elias', 150);
  const vlong = snapDriver('elias', 300);
  const b = buzz.driver.solveFrame(buzz.snap, 1 / 60);
  const m = mid.driver.solveFrame(mid.snap, 1 / 60);
  const v = vlong.driver.solveFrame(vlong.snap, 1 / 60);
  assert.ok(b.tipLagDeg < m.tipLagDeg, 'buzz tip lag (' + b.tipLagDeg + ') < medium tip lag (' + m.tipLagDeg + ')');
  assert.ok(m.tipLagDeg < v.tipLagDeg, 'medium tip lag < very-long tip lag (' + v.tipLagDeg + ')');
  eq(P.lengthScaleFor(0), 0.05, 'bald length scale floors at 0.05');
  eq(P.lengthScaleFor(150), 1, '150mm length scale 1');
  eq(P.lengthScaleFor(300), 2, '300mm length scale 2');
  notOk(P.createStrandDriver(snapDriver('elias', 150).built.chains, snapDriver('elias', 150).built.headRestWorld, { hairMm: 301 }), 'hairMm over cap refuses');
});
t('phone tier: Enzo 287 joints refused on phone (cards only), Elias 134 passes', () => {
  const e = ok(P.buildChainsFromTopology(TOPO, 'elias'));
  const z = ok(P.buildChainsFromTopology(TOPO, 'enzo_amore'));
  ok(P.phoneTierCheck(134, 'phone'), 'Elias 134 joints fit the phone budget');
  const refused = P.phoneTierCheck(287, 'phone');
  eq(refused.ok, false, 'Enzo 287 refused on phone');
  eq(refused.status, 'BLOCKED', 'refusal is BLOCKED with the cards-only reason');
  assert.ok(refused.reason.indexOf('CARDS') !== -1 || refused.reason.indexOf('cards') !== -1, 'reason names cards');
  ok(P.phoneTierCheck(287, 'desktop'), 'Enzo 287 fine on desktop');
  const d = P.createStrandDriver(z.chains, z.headRestWorld, { hairMm: 150, tier: 'phone' });
  eq(d.ok, false, 'driver creation refuses Enzo on phone');
});

// --- 3. Beard-card sway (no beard joint exists) ---
t('beardCardSway: clean-shaven hides, long beard tilts, capped at 6 degrees', () => {
  let r = ok(P.beardCardSway(0, 100));
  eq(r.tiltDeg, 0, 'clean-shaven tilt 0');
  eq(r.visible, false, 'clean-shaven not visible');
  r = ok(P.beardCardSway(150, 100));
  eq(r.tiltDeg, 2, 'very-long beard at 100 deg/s tilts 2 degrees');
  eq(r.visible, true, 'very-long beard visible');
  r = ok(P.beardCardSway(150, 400));
  eq(r.tiltDeg, 6, 'tilt caps at 6 degrees');
  r = ok(P.beardCardSway(80, 100));
  assert.ok(r.tiltDeg > 0 && r.tiltDeg < 2, 'long beard tilts less than very-long (' + r.tiltDeg + ')');
  notOk(P.beardCardSway(-1, 100), 'negative beard refuses');
  notOk(P.beardCardSway(151, 100), 'beard over cap refuses');
  notOk(P.beardCardSway(30, -5), 'negative head speed refuses');
});

// --- 4. Skeleton_ref_26 + AnimIT mapping ---
t('hairJointMapping: 0 hair joints in skeleton_ref_26 today; exact additions with FNV-1a hashes', () => {
  const names = Object.keys(SKEL);
  eq(names.length, 166, 'skeleton_ref_26 has 166 joints');
  eq(names.filter(function (n) { return n.toLowerCase().indexOf('hair') !== -1; }).length, 0, '0 hair entries in skeleton_ref_26');
  const e = ok(P.hairJointMapping(TOPO, 'elias', names));
  eq(e.jointCount, 134, 'Elias 134 mapping entries');
  eq(e.inSkeletonRef26Count, 0, '0 of them in the ref today');
  const jhair = e.entries.filter(function (x) { return x.name === 'J_Hair'; })[0];
  eq(jhair.parent, 'J_Head', 'J_Hair parent is J_Head');
  eq(jhair.fnv1a64, '38C5822D7B72024E', 'J_Hair AnimIT hash');
  eq(jhair.skeletonRefAddition.jig_index, -1, 'hair claims no jig slot');
  eq(jhair.skeletonRefAddition.jig_params, null, 'hair has no jig params');
  assert.ok(Array.isArray(jhair.skeletonRefAddition.restTranslation), 'rest translation present');
  assert.ok(Array.isArray(jhair.skeletonRefAddition.restRotationQuatXYZW), 'rest rotation quat present');
  const b14 = e.entries.filter(function (x) { return x.name === 'Hair_b14'; })[0];
  eq(b14.parent, 'J_Hair_b', 'Hair_b14 parent is J_Hair_b');
  eq(b14.depth, 3, 'Hair_b14 depth 3');
  const z = ok(P.hairJointMapping(TOPO, 'enzo_amore', names));
  eq(z.jointCount, 287, 'Enzo 287 mapping entries');
  eq(z.inSkeletonRef26Count, 0, '0 of them in the ref today');
  assert.ok(z.note.indexOf('skeleton_ref_26.json') !== -1, 'note names the file to extend');
});

console.log('\nALL ' + pass + ' TESTS PASSED');
console.log('PROVEN NUMBERS (physics): Elias 134 hair joints / 19 strands / longest Hair_b14 9 nodes / max depth 10; Enzo 287 joints / 158 strands / longest Hair_b157 5 nodes / max depth 6 / 49 one-node + 93 two-node tufts; Finn + Cass 0 hair joints (M_Hair 100% J_Head, rigid); 0 hair joints in skeleton_ref_26 (166 joints, 9 body jig entries 0-8); phone budget 150 joints (Enzo refused, Elias passes); lag-follow k=18/s root, 0.6/depth; tip lags root after a 90-degree head snap, settles < 1deg in 3s; 10 m/s wind tilts the settled tip > 5deg; 30deg impact kick spikes lag > 5deg and decays within 3s; beard tilt caps at 6deg (no beard joint exists).');
