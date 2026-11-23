/* Headless test for bannon-all-games-tekken-vpw2-koc2-brick.js.
 * Loads the brick + all 15 decoded VPW2 clip JSONs from
 * ~/workspace/bannon-all-clips-100/vpw2-clips/ and checks:
 *  - registry has exactly 15 entries, ids/files unique, frames/dur match files
 *  - every clip passes validateVPW2Clip (18 joints, finite, t = i/60, feet >= floor)
 *  - Superplex pair resolves (P1 40f / P2 45f) and lookup returns null for unknowns
 *  - Tekken/KoC2 refusal: lookupVPW2DiveClip returns null for Tekken/KoC2 ids
 *    (this brick must never claim a Tekken or KoC2 clip)
 * Exit 0 = all pass, 1 = any failure. No repo, no network, no engine needed. */
'use strict';
var fs = require('fs');
var path = require('path');
var brick = require('./bannon-all-games-tekken-vpw2-koc2-brick.js');

var DIR = path.join(__dirname, 'bannon-all-clips-100', 'vpw2-clips');
var failures = [];
function check(cond, msg) { if (!cond) failures.push(msg); else console.log('ok - ' + msg); }

check(brick.VPW2_DIVE_CLIPS.length === 15, 'registry has 15 entries, got ' + brick.VPW2_DIVE_CLIPS.length);
var ids = brick.VPW2_DIVE_CLIPS.map(function (e) { return e.id; });
check(new Set(ids).size === 15, 'registry ids unique');
var files = brick.VPW2_DIVE_CLIPS.map(function (e) { return e.file; });
check(new Set(files).size === 15, 'registry files unique');

var totalFrames = 0;
brick.VPW2_DIVE_CLIPS.forEach(function (entry) {
  var p = path.join(DIR, entry.file);
  check(fs.existsSync(p), 'clip file exists: ' + entry.file);
  if (!fs.existsSync(p)) return;
  var clip = JSON.parse(fs.readFileSync(p, 'utf8'));
  var errs = brick.validateVPW2Clip(clip, entry);
  check(errs.length === 0, 'validate ' + entry.id + ' (' + entry.frames + 'f, ' + entry.dur + 's)' + (errs.length ? ' ERRORS: ' + errs.join('; ') : ''));
  totalFrames += entry.frames;
});
check(totalFrames === 523, 'total frames 523, got ' + totalFrames);

// Confirmed ground truth only: Frog Splash damage 25, Superplex damage 22.
var frog = brick.lookupVPW2DiveClip('VPW2_2FED');
check(frog && frog.damage === 25 && frog.damageConfirmed === true, 'Frog Splash damage 25 confirmed');
check(frog && frog.receiverFile === null, 'Frog Splash has no receiver');
var sup = brick.lookupVPW2DiveClip('VPW2_2C25');
check(sup && sup.damage === 22 && sup.receiverFile === 'VPW2_2C26_RECV.json', 'Superplex damage 22 + receiver VPW2_2C26_RECV.json');
var ssp = brick.lookupVPW2DiveClip('VPW2_2FE3');
check(ssp && ssp.damage === null && ssp.damageConfirmed === false, 'Shooting Star Press damage is null (not invented)');
check(brick.lookupVPW2DiveClip('VPW2_9999') === null, 'unknown VPW2 id returns null');
// Refusal: this brick must never answer for Tekken or KoC2.
check(brick.lookupVPW2DiveClip('T7_King_common_709') === null, 'Tekken clip id returns null (refused: no decoded Tekken clip in hand)');
check(brick.lookupVPW2DiveClip('KoC2_MVS_00001') === null, 'KoC2 clip id returns null (refused: 0 decoded)');

if (failures.length) {
  console.error('FAIL (' + failures.length + '):');
  failures.forEach(function (f) { console.error('  - ' + f); });
  process.exit(1);
}
console.log('ALL PASS: 15 VPW2 clips wired in draft brick, 523 frames, 0 failures.');
