/* Headless tests for the Bannon animation seam + retarget + paired moves.
 * Runs against REAL decoded clips (no mocks): Coup De Grace 2 attacker
 * 3F4D42E950B75DE4 (346f, 73 tracks), Kamigoye attacker E19FE150CC7A0B29
 * (411f), Chaotic Dragon Suplex attacker 0B92C15F0B5CC4A5 (278f), Stinger
 * receiver 2AE93855CB63B874 (410f).
 * Usage: node test.cjs  — exit 0 only if every assertion passes.
 */
'use strict';
const fs = require('fs');
const path = require('path');
const assert = require('assert');
const retarget = require('./retarget.js');
const paired = require('./paired_placement.js');
const seam = require('./seam.js');

const WS = path.join(__dirname, '..');
const DEC = path.join(WS, 'bannon-modded-move-packs', 'decoded');
const SKEL = JSON.parse(fs.readFileSync(path.join(WS, 'bannon-modded-move-packs', 'tools', 'skeleton_ref_26.json'), 'utf8'));

let pass = 0;
function check(name, fn) {
  try { fn(); pass++; console.log('  ok', name); }
  catch (e) { console.log('  FAIL', name, '-', e.message); process.exitCode = 1; }
}
function loadClip(hash) {
  return JSON.parse(fs.readFileSync(path.join(DEC, hash + '.json'), 'utf8'));
}
function approx(a, b, tol) { return Math.abs(a - b) <= tol; }

console.log('bannon-anim-seam tests:');

// --- 1. toBannonClip: CDG2 attacker (the hard clip: splices + broken tail) ---
const cdg2 = retarget.toBannonClip(loadClip('3F4D42E950B75DE4'), SKEL);
check('retarget CDG2: ok, 346f -> 225 usable (tail truncated at f225)', () => {
  assert.ok(cdg2.ok, JSON.stringify(cdg2).slice(0, 200));
  assert.strictEqual(cdg2.frames, 346);
  assert.strictEqual(cdg2.usableFrames, 225);
  assert.strictEqual(cdg2.keys.length, 225);
  assert.strictEqual(cdg2.verification.tailStart, 225);
});
check('retarget CDG2: rigid bones 0.0 cm spread, root jumps f175+f225 flagged', () => {
  assert.ok(cdg2.verification.rigidBoneMaxSpreadCm < 0.001,
    'spread ' + cdg2.verification.rigidBoneMaxSpreadCm);
  const jf = cdg2.verification.rootJumps.map(j => j.frame);
  assert.deepStrictEqual(jf, [175, 225]);
  assert.ok(cdg2.warnings.some(w => w.includes('root jumps')));
});
check('retarget CDG2: vector skipped, unmatched only 9A7CE19BAA54C278', () => {
  assert.strictEqual(cdg2.tracks.vectorSkipped, true);
  assert.deepStrictEqual(cdg2.tracks.unmatched, ['9A7CE19BAA54C278']);
  assert.strictEqual(cdg2.tracks.named, 70); // 73 - vector - J_Opponent - unmatched
  assert.strictEqual(cdg2.vectorDelta.length, 225);
});
check('retarget CDG2: root at f213 matches Python FK (0.079, 0.726, 2.178) m', () => {
  const k = cdg2.keys[213];
  assert.ok(approx(k.root.p[0], 0.079, 0.01), 'root x ' + k.root.p[0]);
  assert.ok(approx(k.root.p[1], 0.726, 0.01), 'root y ' + k.root.p[1]);
  assert.ok(approx(k.root.p[2], 2.178, 0.01), 'root z ' + k.root.p[2]);
  // J_Hips offset cancels rest at f213 (hips sit at root in the dive phase)
  assert.ok(approx(k.pose.J_Hips.p[1], -1.087, 0.01), 'hips offset y ' + k.pose.J_Hips.p[1]);
});
check('retarget CDG2: bad shape fails closed', () => {
  assert.ok(!retarget.toBannonClip({ bones: [] }, SKEL).ok);
  assert.ok(!retarget.toBannonClip(loadClip('3F4D42E950B75DE4'), null).ok);
  assert.ok(!retarget.toBannonClip(loadClip('3F4D42E950B75DE4'), {}).ok);
});

// --- 2. toBannonClip: clean pair (Kamigoye, zero root jumps) ---
const kami = retarget.toBannonClip(loadClip('E19FE150CC7A0B29'), SKEL);
check('retarget Kamigoye: ok, 411 usable, no root jumps, spread 0.0', () => {
  assert.ok(kami.ok);
  assert.strictEqual(kami.usableFrames, 411);
  assert.strictEqual(kami.verification.rootJumps.length, 0);
  assert.ok(kami.verification.rigidBoneMaxSpreadCm < 0.001);
  assert.strictEqual(kami.verification.tailStart, null);
});
check('retarget Chaotic attacker: ok, 278 usable, no attacker root jumps', () => {
  const c = retarget.toBannonClip(loadClip('0B92C15F0B5CC4A5'), SKEL);
  assert.ok(c.ok && c.usableFrames === 278 && c.verification.rootJumps.length === 0);
});

// --- 3. Paired slots (FK-solved values) ---
check('pairedSlot CDG2: impact f213, recv group [-0.168, 0, 2.124], yaw 51', () => {
  const s = paired.pairedSlot('coup-de-grace-2');
  assert.ok(s.ok && s.impactFrame === 213 && s.yawDeg === 51);
  assert.deepStrictEqual(s.attackerGroup, [-2.9, 0.0, 0.3]);
  assert.deepStrictEqual(s.receiverGroup, [-0.168, 0.0, 2.124]);
});
check('pairedSlot Chaotic f124 / Stinger f247 / Kamigoye f233, slots (0,0,0)', () => {
  assert.strictEqual(paired.pairedSlot('chaotic-dragon-suplex').impactFrame, 124);
  assert.strictEqual(paired.pairedSlot('stinger-splash-butterfly-suplex').impactFrame, 247);
  assert.strictEqual(paired.pairedSlot('kamigoye').impactFrame, 233);
  for (const k of ['chaotic-dragon-suplex', 'stinger-splash-butterfly-suplex', 'kamigoye'])
    assert.deepStrictEqual(paired.pairedSlot(k).receiverGroup, [0.0, 0.0, 0.0]);
  assert.ok(!paired.pairedSlot('no-such-move').ok);
});
check('applySlotOnce: first placement ok, second refused (exactly-once)', () => {
  const fighter = {};
  const r1 = paired.applySlotOnce(fighter, [-0.168, 0.0, 2.124], 51);
  assert.ok(r1.ok && fighter.group.position[0] === -0.168);
  const r2 = paired.applySlotOnce(fighter, [0, 0, 0], 0);
  assert.ok(!r2.ok && r2.reason.includes('slot-already-applied'));
  assert.deepStrictEqual(fighter.group.position, [-0.168, 0.0, 2.124]);
});
check('vectorTearGuard: retargeted CDG2 passes; a posed vector is refused', () => {
  assert.ok(paired.vectorTearGuard(cdg2).ok);
  const bad = JSON.parse(JSON.stringify(cdg2));
  bad.keys[0].pose.vector = { p: [0, 0, 0], q: [1, 0, 0, 0] };
  assert.ok(!paired.vectorTearGuard(bad).ok);
});

// --- 4. Seam v2: library, trust-aware ticks, dives, submissions, locomotion ---
check('library: 35 moves (27 with clips, 8 defs-only)', () => {
  assert.strictEqual(Object.keys(seam.LIBRARY).length, 35);
  assert.strictEqual(seam.LIBRARY['Coup De Grace 2'].impact_frame, 213);
  assert.strictEqual(seam.LIBRARY['Coup De Grace 2'].impact_trust, 'computed-feet-cross');
  assert.strictEqual(seam.LIBRARY['Standing Shooting Star Press Kamigoye'].impact_frame, 233);
  assert.strictEqual(seam.LIBRARY['Middle Rope Bomaye'].primary_clip, null);
});
check('executeLibraryMove CDG2: single damage tick at f213, nowhere else', () => {
  let hits = 0;
  for (let f = 0; f < 225; f++) {
    const r = seam.executeLibraryMove('Coup De Grace 2', f);
    assert.ok(r.ok, 'frame ' + f);
    if (r.phase === 'impact') { hits++; assert.strictEqual(f, 213); assert.strictEqual(r.damage, 1); }
    else assert.strictEqual(r.damage, 0);
  }
  assert.strictEqual(hits, 1);
});
check('executeLibraryMove contaminated (Rope Walk): tick fires WITH warning', () => {
  const m = seam.LIBRARY['Rope Walking Coup De Grace'];
  assert.strictEqual(m.impact_trust, 'contaminated');
  const r = seam.executeLibraryMove('Rope Walking Coup De Grace', m.impact_frame);
  assert.strictEqual(r.phase, 'impact');
  assert.ok(r.warning && r.warning.includes('CONTAMINATED_IMPACT'), 'warning: ' + r.warning);
});
check('executeLibraryMove defs-only (Middle Rope Bomaye): refused, no tick', () => {
  const r = seam.executeLibraryMove('Middle Rope Bomaye', 0);
  assert.ok(!r.ok && r.error.includes('MISSING_CLIP'));
});
check('diveMove: Frog Splash f13 + CDG2 f213 clip-driven; unknown dive refused', () => {
  assert.strictEqual(seam.diveMove('frog-splash').impactFrame, 13);
  assert.strictEqual(seam.diveMove('coup-de-grace-2').impactFrame, 213);
  const bad = seam.diveMove('swanton-off-ladder');
  assert.ok(!bad.ok && bad.reason.includes('NO_DIVE_CLIP'));
});
check('submissionMove: refused with poseHold/poseSub fetch spec', () => {
  const s = seam.submissionMove();
  assert.ok(!s.ok && s.reason.includes('MISSING_SUBMISSION_CLIP'));
  assert.ok(s.poseHold.fetch.includes('2K26 bank'));
  assert.ok(s.poseSub.fetch.length > 20);
});
check('locomotion: idle WIRED (VPW2_1A92, sibling lane), walk/run still refuse', () => {
  const idle = seam.locomotionState(0);
  assert.strictEqual(idle.ok, true, 'idle must be wired now');
  assert.strictEqual(idle.clip.clip_id, 'VPW2_1A92');
  assert.strictEqual(idle.clip.frames, 10);
  assert.ok(fs.existsSync(path.join(WS, 'bannon-vpw2-batch', 'clips', 'VPW2_1A92.json')));
  for (const speed of [1.0, 5.0]) {
    const s = seam.locomotionState(speed);
    assert.strictEqual(s.ok, false);
    assert.strictEqual(s.clip, null);
  }
});
check('seam v1 still intact: VPW2 superplex pairedFrame f31 impact', () => {
  const f31 = seam.pairedFrame('superplex', 31);
  assert.ok(f31.ok && f31.impact);
});

console.log(pass + ' passed, ' + (process.exitCode ? 'FAILURES PRESENT' : '0 failed'));
