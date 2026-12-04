#!/usr/bin/env node
/* repair_roster.cjs — ONE-OFF repair for assets/moves/roster_movesets.json on
 * muse/claude-pickup-integration. Implements REPAIR_PLAN.md §5 exactly:
 *   - phantom entry -> main's SAME-INDEX value if it is a real clip (upgrade)
 *   - otherwise drop the reference
 *   - drop single-value slots left empty; refill the 8 empty BS_GU_BASE lists
 *     with ["Kip Up"] (plan §6 option A, decision already made)
 *   - pin IDs (PN_*) are NEVER touched; a PN_* value not in the catalogue aborts
 *   - header: assignments = new total, generated = repair date, _note appended
 * Deterministic + idempotent: a second run changes nothing (asserted by counts).
 * NOT committed to the repo — lives in the coordinator workdir only.
 *
 * Usage: node repair_roster.cjs <worktree-root> [--write]
 *   Without --write: dry run (counts only, no file change).
 *   With --write: writes the repaired file, but ONLY if the counts match the
 *   plan's expected numbers exactly (2934/820/382/8) — otherwise aborts.
 */
const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

const REPO = process.argv[2];
if (!REPO) { console.error('usage: node repair_roster.cjs <worktree-root> [--write]'); process.exit(2); }
const WRITE = process.argv.includes('--write');

const rosterPath = path.join(REPO, 'assets/moves/roster_movesets.json');
const clipsDir = path.join(REPO, 'assets/moves/clips');
const pinPath = path.join(REPO, 'assets/moves/pin_moves.json');

// gate's exact existence test
const have = new Set(fs.readdirSync(clipsDir).filter(f => f.endsWith('.json')).map(f => f.slice(0, -5)));
const key = n => String(n).toUpperCase().replace(/[^A-Z0-9]/g, '_');
const haveKeys = new Set([...have].map(key));
const exists = c => have.has(c) || haveKeys.has(key(c));

const pins = new Set((JSON.parse(fs.readFileSync(pinPath, 'utf8')).pins || []).map(p => p.id));
console.log('pins in catalogue:', pins.size);

const raw = fs.readFileSync(rosterPath, 'utf8');
const roster = JSON.parse(raw);
// Formatting guard: the file must be exactly compact JSON.stringify with no
// trailing newline (verified on the web-upgrade file) — write-back must match.
if (raw !== JSON.stringify(roster)) {
  console.error('ABORT: input file is not exactly JSON.stringify(parsed) — formatting differs from expectation, refusing to rewrite.');
  process.exit(1);
}
const sets = roster.sets || {};

const mainRaw = execSync('git show main:assets/moves/roster_movesets.json', { cwd: REPO, encoding: 'utf8', maxBuffer: 64 * 1024 * 1024 });
const mainSets = (JSON.parse(mainRaw).sets) || {};

// "Kip Up" must be a real clip before it can be the §6-A refill.
if (!exists('Kip Up')) { console.error('ABORT: "Kip Up" does not resolve to a clip file.'); process.exit(1); }

let upgrade = 0, drop = 0, droppedSingle = 0, refilled = 0, pinKept = 0, fakePin = [];
const dropReason = {};
const refilledSlots = [];
const upgraded = {}; // phantom name -> count, for the report

for (const who of Object.keys(sets)) {
  for (const slot of Object.keys(sets[who])) {
    if (slot.startsWith('_')) continue;
    const v = sets[who][slot];
    const vals = Array.isArray(v) ? v : [v];
    const mslot = (mainSets[who] || {})[slot];
    const mvals = Array.isArray(mslot) ? mslot : (typeof mslot === 'string' ? [mslot] : null);
    const out = [];
    for (let i = 0; i < vals.length; i++) {
      const c = vals[i];
      if (typeof c !== 'string') { out.push(c); continue; }
      if (c.startsWith('PN_')) {
        if (!pins.has(c)) { fakePin.push(who + ' :: ' + slot + ' = ' + c); continue; }
        pinKept++; out.push(c); continue;
      }
      if (exists(c)) { out.push(c); continue; }
      // real phantom
      if (mvals && i < mvals.length && typeof mvals[i] === 'string' && exists(mvals[i])) {
        out.push(mvals[i]); upgrade++; upgraded[c] = (upgraded[c] || 0) + 1;
      } else {
        drop++;
        const r = !(who in mainSets) ? 'char-not-in-main' : (mvals === null ? 'slot-not-in-main' : (i >= mvals.length ? 'main-slot-shorter' : 'main-same-index-not-real'));
        dropReason[r] = (dropReason[r] || 0) + 1;
      }
    }
    if (out.length === 0) {
      if (Array.isArray(v)) {
        // §6-A: empty LIST slot — must be one of the 8 BS_GU_BASE slots; refill.
        if (slot !== 'BS_GU_BASE') {
          console.error('ABORT: empty list slot is not BS_GU_BASE: ' + who + ' :: ' + slot + ' = ' + JSON.stringify(v));
          process.exit(1);
        }
        sets[who][slot] = ['Kip Up']; refilled++; refilledSlots.push(who + ' :: ' + slot);
      } else {
        delete sets[who][slot]; droppedSingle++;
      }
    } else if (Array.isArray(v)) {
      sets[who][slot] = out;
    } else {
      sets[who][slot] = out[0];
    }
  }
}

if (fakePin.length) {
  console.error('ABORT: fake pin IDs found (PN_* values NOT in the catalogue):');
  fakePin.forEach(s => console.error('  ' + s));
  process.exit(1);
}

// Recount entries post-repair.
let totalEntries = 0, totalSlots = 0;
for (const who of Object.keys(sets)) {
  for (const [slot, v] of Object.entries(sets[who])) {
    if (slot.startsWith('_')) continue;
    totalSlots++;
    for (const c of (Array.isArray(v) ? v : [v])) if (typeof c === 'string') totalEntries++;
  }
}

console.log('REPAIR RESULT');
console.log('  upgrades (phantom -> main same-index clip):', upgrade);
console.log('  drops (phantom refs removed):', drop, JSON.stringify(dropReason));
console.log('  single-value slots dropped:', droppedSingle);
console.log('  BS_GU_BASE list slots refilled with ["Kip Up"]:', refilled);
refilledSlots.forEach(s => console.log('    refilled: ' + s));
console.log('  pin-ID entries kept (untouched):', pinKept);
console.log('  post-repair entries:', totalEntries, '(expected 78363 with §6-A refill)');
console.log('  post-repair non-meta slots:', totalSlots, '(expected 46041)');
console.log('  distinct phantom names upgraded:', Object.keys(upgraded).length);

const EXPECTED = { upgrade: 2934, drop: 820, droppedSingle: 382, refilled: 8, pinKept: 3599, totalEntries: 78363, totalSlots: 46041 };
const bad = Object.entries(EXPECTED).filter(([k, v]) => ({ upgrade, drop, droppedSingle, refilled, pinKept, totalEntries, totalSlots }[k]) !== v);
if (bad.length) {
  console.error('ABORT: counts do NOT match the plan — ' + bad.map(([k, v]) => k + ' got ' + ({ upgrade, drop, droppedSingle, refilled, pinKept, totalEntries, totalSlots }[k]) + ', expected ' + v).join('; '));
  process.exit(1);
}
console.log('  counts match the plan exactly.');

if (!WRITE) { console.log('DRY RUN — no file written. Re-run with --write to apply.'); process.exit(0); }

roster.assignments = totalEntries;
roster.generated = '2026-11-20';
roster._note += ' 2026-11-20: repaired 3754 phantom references to 30 clip names with no file (2934 upgraded to main\'s same-slot same-index clip, 820 dropped, 382 empty single slots dropped, 8 BS_GU_BASE base get-ups refilled with "Kip Up"); 3599 pin-ID entries kept (pins are not clips).';
fs.writeFileSync(rosterPath, JSON.stringify(roster));
console.log('WROTE ' + rosterPath + ' (' + fs.statSync(rosterPath).size + ' bytes)');
