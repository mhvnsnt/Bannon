#!/usr/bin/env node
/* gate_tests.cjs — adversarial tests for the corrected PHANTOM CLIPS gate
 * (REPAIR_PLAN.md §8). Mutates a scratch copy of the roster in place, runs the
 * REAL gate (node scripts/verify_shipping.cjs), restores the repaired file
 * byte-identical after each test (sha256 verified). Judged by the PHANTOM
 * CLIPS line only — the overall exit code is 1 in this sparse worktree because
 * VENDORED SCRIPTS fails on files absent from the sparse set (pre-existing
 * artifact, files exist in the repo tree).
 *
 * Usage: node gate_tests.cjs <worktree-root>
 * Exits 0 iff every test matches its expected verdict.
 */
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { execSync } = require('child_process');

const REPO = process.argv[2];
if (!REPO) { console.error('usage: node gate_tests.cjs <worktree-root>'); process.exit(2); }
const rosterPath = path.join(REPO, 'assets/moves/roster_movesets.json');
const backup = fs.readFileSync(rosterPath);
const sha0 = crypto.createHash('sha256').update(backup).digest('hex');
console.log('repaired roster sha256: ' + sha0);

function runGate() {
  let out = '';
  try { out = execSync('node scripts/verify_shipping.cjs', { cwd: REPO, encoding: 'utf8' }); }
  catch (e) { out = (e.stdout || '') + (e.stderr || ''); }
  const line = out.split('\n').find(l => l.includes('PHANTOM CLIPS')) || '(no PHANTOM CLIPS line)';
  return { line: line.trim(), pass: line.includes('ok   PHANTOM CLIPS') };
}
function mutate(fn) {
  const r = JSON.parse(backup.toString('utf8'));
  fn(r);
  fs.writeFileSync(rosterPath, JSON.stringify(r));
}
function restore() {
  fs.writeFileSync(rosterPath, backup);
  const sha = crypto.createHash('sha256').update(fs.readFileSync(rosterPath)).digest('hex');
  if (sha !== sha0) { console.error('RESTORE FAILED — sha mismatch after restore!'); process.exit(1); }
}
const results = [];
function test(n, name, expect, fn) {
  if (fn) mutate(fn);
  const g = runGate();
  if (fn) restore();
  const verdict = (g.pass === expect) ? 'PASS' : '*** UNEXPECTED ***';
  results.push({ n, name, expect, got: g.pass, verdict });
  console.log(`\n[${n}] ${name}`);
  console.log(`    expected gate: ${expect ? 'PASS (ok)' : 'FAIL'}  |  got: ${g.pass ? 'PASS (ok)' : 'FAIL'}  => ${verdict}`);
  console.log(`    gate line: ${g.line}`);
}

// 1. Fake clip in a normal slot — MUST FAIL.
test(1, 'fake clip FAKE_CLIP_XYZ_123 in AARON_REINER.ST_F_LIGHT — MUST FAIL', false,
  r => { r.sets.AARON_REINER.ST_F_LIGHT.push('FAKE_CLIP_XYZ_123'); });
// 2. Fake pin ID in a normal slot — MUST FAIL.
test(2, 'fake pin PN_FAKE_TEST_123 in AARON_REINER.ST_F_LIGHT — MUST FAIL', false,
  r => { r.sets.AARON_REINER.ST_F_LIGHT.push('PN_FAKE_TEST_123'); });
// 3. Fake pin ID in a pin-named slot — MUST FAIL.
test(3, 'fake pin PN_FAKE_TEST_123 in its own slot PN_FAKE_TEST_123 — MUST FAIL', false,
  r => { r.sets.AARON_REINER.PN_FAKE_TEST_123 = 'PN_FAKE_TEST_123'; });
// 4. Real pin ID in its own slot (targeted) — MUST PASS.
test(4, 'real pin PN_PRONE added to a character lacking it — MUST PASS', true,
  r => {
    const who = Object.keys(r.sets).find(w => !r.sets[w].PN_PRONE);
    if (!who) throw new Error('no character lacks PN_PRONE');
    console.log('    (added to ' + who + ')');
    r.sets[who].PN_PRONE = 'PN_PRONE';
  });
// 5. Repaired data, unmodified — MUST PASS.
test(5, 'repaired data, unmodified — MUST PASS', true, null);
// 6. Negative control: fake clip in __fakeslot — MUST PASS by design.
test(6, 'fake clip in __fakeslot (metadata skip) — MUST PASS by design', true,
  r => { r.sets.AARON_REINER.__fakeslot = ['FAKE_CLIP_XYZ_123']; });
// 7. Idempotence — re-run the repair in dry-run mode on repaired data.
console.log('\n[7] idempotence — repair dry-run on repaired data must find 0 upgrades / 0 drops');
let idem = '';
try {
  idem = execSync('node ' + path.join(__dirname, 'repair_roster.cjs') + ' ' + REPO, { encoding: 'utf8' });
} catch (e) {
  // Expected on repaired data: the repair script's count-guard aborts (exit 1)
  // because 0/0/0/0 != the plan's 2934/820/382/8. Its stdout still carries the
  // counts, which are the idempotence evidence.
  idem = (e.stdout || '') + (e.stderr || '');
}
console.log(idem.split('\n').map(l => '    ' + l).join('\n'));
const idemOk = /upgrades \(phantom -> main same-index clip\): 0/.test(idem) &&
  /drops \(phantom refs removed\): 0/.test(idem) &&
  /single-value slots dropped: 0/.test(idem) &&
  /refilled with \["Kip Up"\]: 0/.test(idem);
let status = '';
try { status = execSync('git status --short', { cwd: REPO, encoding: 'utf8' }); } catch (e) { status = 'git status failed'; }
const cleanOk = status.trim() === '';
results.push({ n: 7, name: 'idempotence', expect: true, got: idemOk && cleanOk, verdict: (idemOk && cleanOk) ? 'PASS' : '*** UNEXPECTED ***' });
console.log('    dry-run finds nothing to do: ' + idemOk + ' | working tree clean after: ' + cleanOk + ' => ' + ((idemOk && cleanOk) ? 'PASS' : '*** UNEXPECTED ***'));

console.log('\n==== SUMMARY ====');
results.forEach(r => console.log(`  [${r.n}] ${r.name} => ${r.verdict}`));
const bad = results.filter(r => r.verdict !== 'PASS');
console.log(bad.length ? `\n${bad.length} TEST(S) DID NOT MATCH EXPECTATION` : '\nALL 7 TESTS MATCH EXPECTATION');
process.exit(bad.length ? 1 : 0);
