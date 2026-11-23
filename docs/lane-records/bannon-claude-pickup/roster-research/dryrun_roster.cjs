#!/usr/bin/env node
/* dryrun_roster.cjs — READ-ONLY census of the roster repair. Replicates the shipping gate's
 * PHANTOM CLIPS check (scripts/verify_shipping.cjs §3) EXACTLY, then classifies every phantom
 * occurrence the way the repair does. Prints the numbers the repair plan expects; exits 0 always.
 *
 * Worktree use (repair child, from the repo root of muse/claude-pickup-integration):
 *   node /path/to/dryrun_roster.cjs            # reads assets/moves/roster_movesets.json,
 *                                              # assets/moves/clips/, and main's roster via
 *                                              # `git show main:assets/moves/roster_movesets.json`
 * Test overrides (env): ROSTER_FILE, CLIPS_DIR, MAIN_ROSTER_FILE, PIN_FILE.
 */
const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

const REPO = process.argv[2] || process.cwd();
const rosterPath = process.env.ROSTER_FILE || path.join(REPO, 'assets/moves/roster_movesets.json');
const clipsDir = process.env.CLIPS_DIR || path.join(REPO, 'assets/moves/clips');
const pinPath = process.env.PIN_FILE || path.join(REPO, 'assets/moves/pin_moves.json');
const mainRosterPath = process.env.MAIN_ROSTER_FILE;

// ---- the gate's exact existence test (verify_shipping.cjs §3, verbatim logic) ----
const have = new Set(fs.readdirSync(clipsDir).filter(f => f.endsWith('.json')).map(f => f.slice(0, -5)));
const key = n => String(n).toUpperCase().replace(/[^A-Z0-9]/g, '_');
const haveKeys = new Set([...have].map(key));
const exists = c => have.has(c) || haveKeys.has(key(c));

const roster = JSON.parse(fs.readFileSync(rosterPath, 'utf8'));
const sets = roster.sets || {};
let mainSets = {};
if (mainRosterPath) {
  mainSets = (JSON.parse(fs.readFileSync(mainRosterPath, 'utf8')).sets) || {};
} else {
  try {
    const raw = execSync('git show main:assets/moves/roster_movesets.json', { cwd: REPO, encoding: 'utf8', maxBuffer: 64 * 1024 * 1024 });
    mainSets = (JSON.parse(raw).sets) || {};
  } catch (e) { console.error('WARN: could not read main roster via git show main:... — upgrade/drop split skipped'); }
}
const pins = fs.existsSync(pinPath) ? new Set((JSON.parse(fs.readFileSync(pinPath, 'utf8')).pins || []).map(p => p.id)) : new Set();

// ---- gate census (distinct phantom names, pin vs non-pin) ----
const counts = {};      // phantom name -> occurrences (gate counts DISTINCT names)
let totalEntries = 0, totalSlots = 0, pinEntries = 0;
for (const who of Object.keys(sets)) {
  for (const [slot, v] of Object.entries(sets[who])) {
    if (slot.startsWith('_')) continue;              // metadata slots skipped — same as the gate
    totalSlots++;
    for (const c of (Array.isArray(v) ? v : [v])) {
      if (typeof c !== 'string') continue;
      totalEntries++;
      if (c.startsWith('PN_')) pinEntries++;
      if (!exists(c)) counts[c] = (counts[c] || 0) + 1;
    }
  }
}
const miss = Object.keys(counts).sort((a, b) => counts[b] - counts[a]);
const pinMiss = miss.filter(c => c.startsWith('PN_'));
const clipMiss = miss.filter(c => !c.startsWith('PN_'));
const occ = list => list.reduce((n, c) => n + counts[c], 0);

// ---- repair split (Claude's rule, verified): upgrade iff main's SAME-INDEX value is a real clip ----
let upgrade = 0, drop = 0, emptySingle = 0, emptyList = 0;
const dropReason = {};
const emptyListSlots = [];
for (const who of Object.keys(sets)) {
  for (const [slot, v] of Object.entries(sets[who])) {
    if (slot.startsWith('_')) continue;
    const vals = Array.isArray(v) ? v : [v];
    const mslot = (mainSets[who] || {})[slot];
    const mvals = Array.isArray(mslot) ? mslot : (typeof mslot === 'string' ? [mslot] : null);
    let survives = false;
    for (let i = 0; i < vals.length; i++) {
      const c = vals[i];
      if (typeof c !== 'string') { survives = true; continue; }
      if (c.startsWith('PN_') || exists(c)) { survives = true; continue; }
      if (mvals && i < mvals.length && typeof mvals[i] === 'string' && exists(mvals[i])) { upgrade++; survives = true; }
      else {
        drop++;
        const r = !(who in mainSets) ? 'char-not-in-main' : (mvals === null ? 'slot-not-in-main' : (i >= mvals.length ? 'main-slot-shorter' : 'main-same-index-not-real'));
        dropReason[r] = (dropReason[r] || 0) + 1;
      }
    }
    if (!survives) {
      if (Array.isArray(v)) { emptyList++; emptyListSlots.push(who + ' :: ' + slot + ' = ' + JSON.stringify(v)); }
      else emptySingle++;
    }
  }
}

console.log('ROSTER DRY-RUN CENSUS');
console.log('  roster file            : ' + rosterPath);
console.log('  characters             : ' + Object.keys(sets).length + ' (header: ' + roster.characters + ', generated ' + roster.generated + ')');
console.log('  clips on disk          : ' + have.size);
console.log('  non-meta slots         : ' + totalSlots);
console.log('  total string entries   : ' + totalEntries + ' (header assignments: ' + roster.assignments + ')');
console.log('  pin-ID entries (PN_*)  : ' + pinEntries + ' (catalogue has ' + pins.size + ' pins)');
console.log('  GATE HITS (distinct phantom names): ' + miss.length);
console.log('    of which pin IDs     : ' + pinMiss.length + ' (' + occ(pinMiss) + ' occurrences — FALSE POSITIVES, pins are not clips)');
console.log('    of which real phantoms: ' + clipMiss.length + ' (' + occ(clipMiss) + ' occurrences)');
console.log('  REAL entries kept      : ' + (totalEntries - occ(clipMiss)));
console.log('  REPAIR SPLIT (same-index rule):');
console.log('    upgrade to main clip : ' + upgrade);
console.log('    drop the reference   : ' + drop + '  ' + JSON.stringify(dropReason));
console.log('    slots left empty     : ' + (emptySingle + emptyList) + ' (' + emptySingle + ' single-value + ' + emptyList + ' list)');
console.log('  POST-REPAIR entries    : ' + (totalEntries - drop));
console.log('  POST-REPAIR slots      : ' + (totalSlots - emptySingle - emptyList) + ' (if all empty slots dropped)');
if (clipMiss.length) {
  console.log('\n  non-pin phantom names (name x occurrences):');
  clipMiss.forEach(c => console.log('    ' + JSON.stringify(c) + ' x' + counts[c]));
}
if (emptyListSlots.length) {
  console.log('\n  list slots that would empty (DECISION: drop, leave [], or refill — see REPAIR_PLAN.md §6):');
  emptyListSlots.forEach(s => console.log('    ' + s));
}
