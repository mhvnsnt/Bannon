/* Headless test for bannon-tekken-brick.js. Run: node bannon-tekken-brick-test.cjs
 * Exit 0 = all pass. Clip JSONs are read from TEKKEN_CLIPS_DIR (default
 * ./clips); when the dir is absent (plain repo checkout — the converted
 * clips live at assets/moves/clips/ on branch muse/web-upgrade, not on
 * main), the file-based checks SKIP with a clear message and the
 * index/lookup checks still run. Stage the 3 clip JSONs into ./clips/
 * for the full validation. */
'use strict';
const fs = require('fs');
const path = require('path');
const brick = require('./bannon-tekken-brick.js');
const CLIPS_DIR = process.env.TEKKEN_CLIPS_DIR || path.join(__dirname, 'clips');
const CLIP_FILES = ['T3_KING_R38.json', 'T7_KING_mokg_tkr_DVD.json', 'T5DW_PANTERA_ikdv_36_nage_y.json'];
const clipsPresent = CLIP_FILES.every(f => fs.existsSync(path.join(CLIPS_DIR, f)));

let failures = 0;
function check(name, ok, detail) {
  console.log((ok ? 'PASS' : 'FAIL') + ' ' + name + (detail !== undefined ? ' — ' + detail : ''));
  if (!ok) failures++;
}

// 1. Index counts (manifest, verified live this lane).
check('index total 383', brick.TEKKEN_INDEX.total === 383);
check('index by-source sums to 383',
  brick.TEKKEN_INDEX.bySource.tekken3 + brick.TEKKEN_INDEX.bySource.tekken7 +
  brick.TEKKEN_INDEX.bySource.tekken5_dw + brick.TEKKEN_INDEX.bySource.made === 383,
  JSON.stringify(brick.TEKKEN_INDEX.bySource));
check('index by-source T3/T7/DW/MADE 230/96/54/3',
  brick.TEKKEN_INDEX.bySource.tekken3 === 230 && brick.TEKKEN_INDEX.bySource.tekken7 === 96 &&
  brick.TEKKEN_INDEX.bySource.tekken5_dw === 54 && brick.TEKKEN_INDEX.bySource.made === 3);
check('index coverage full 0 / partial 383',
  brick.TEKKEN_INDEX.coverage.full === 0 && brick.TEKKEN_INDEX.coverage.partial === 383);
check('throw list has 18 ids', brick.TEKKEN_THROW_CLIPS.length === 18);
check('throw list contains R127', brick.TEKKEN_THROW_CLIPS.includes('T3_KING_R127'));
check('spike exceptions 5', brick.TEKKEN_SPIKE_EXCEPTIONS.length === 5);
check('non-wrestling 5', brick.TEKKEN_NON_WRESTLING.length === 5);

// 2. Validate the 3 measured clips against the registry (skips cleanly
//    when the clip JSONs are not staged — see header).
let totalFrames = 0;
if (!clipsPresent) {
  console.log('SKIP clip validation — no clip JSONs in ' + CLIPS_DIR + ' (stage them for full validation)');
}
for (const entry of brick.TEKKEN_VERIFIED_CLIPS.filter(e => e.clipMeasured)) {
  if (!clipsPresent) break;
  const clip = JSON.parse(fs.readFileSync(path.join(CLIPS_DIR, entry.file), 'utf8'));
  const v = brick.validateTekkenClip(clip, entry);
  totalFrames += entry.frames;
  check('validate ' + entry.id + ' no errors', v.errors.length === 0, v.errors.join('; '));
  check('validate ' + entry.id + ' pelvisX all zero', v.stats.pelvisXAllZero === true);
  console.log('  info ' + entry.id + ': warnings=[' + v.warnings.join(' | ') + '] stats=' + JSON.stringify(v.stats));
}
if (clipsPresent) check('measured frames total 39+54+127=220', totalFrames === 220, String(totalFrames));

// 3. Floor-dip warnings are reported, not hidden.
if (clipsPresent) {
  const dvd = brick.TEKKEN_VERIFIED_CLIPS.find(e => e.id === 'T7_KING_mokg_tkr_DVD');
  const clip = JSON.parse(fs.readFileSync(path.join(CLIPS_DIR, dvd.file), 'utf8'));
  const v = brick.validateTekkenClip(clip, dvd);
  check('DVD floor dip warned', v.warnings.some(w => w.includes('below floor')), v.warnings.join(' | '));
  check('DVD minFootY -0.089', Math.abs(v.stats.minFootY - (-0.089)) < 0.001, String(v.stats.minFootY));
  const r38 = brick.TEKKEN_VERIFIED_CLIPS.find(e => e.id === 'T3_KING_R38');
  const c38 = JSON.parse(fs.readFileSync(path.join(CLIPS_DIR, r38.file), 'utf8'));
  const v38 = brick.validateTekkenClip(c38, r38);
  check('R38 airborne-start warned', v38.warnings.some(w => w.includes('airborne')), v38.warnings.join(' | '));
  // Left-hand strike ground truth: haL extends, haR retracts at active f11.
  const haL = c38.keys[11].pose.haL[0] - c38.keys[0].pose.haL[0];
  const haR = c38.keys[11].pose.haR[0] - c38.keys[0].pose.haR[0];
  check('R38 haL extends / haR retracts at f11', haL > 0.1 && haR < -0.1,
    'haL ' + haL.toFixed(2) + ' haR ' + haR.toFixed(2));
} else {
  console.log('SKIP floor-dip / strike-direction checks — no clip JSONs staged');
}

// 4. Lookup semantics: verified values only, unknown -> null, never invents.
{
  const r38 = brick.lookupTekkenClip('T3_KING_R38');
  check('lookup R38 damage 7 confirmed', r38 && r38.damage === 7 && r38.damageConfirmed === true);
  check('lookup R38 slot stand_light_neutral', r38 && r38.slot === 'stand_light_neutral');
  check('lookup R38 receiver null', r38 && r38.receiver === null && r38.receiverFile === null);
  check('lookup R38 bannonLibraryMove null', r38 && r38.bannonLibraryMove === null);
  const dvd = brick.lookupTekkenClip('T7_KING_mokg_tkr_DVD');
  check('lookup DVD damage null (not invented)', dvd && dvd.damage === null && dvd.damageConfirmed === false);
  const r127 = brick.lookupTekkenClip('T3_KING_R127');
  check('lookup R127 damage 21 (throw, IK-verified)', r127 && r127.damage === 21 && r127.damageConfirmed === true);
  check('lookup R127 receiver null', r127 && r127.receiver === null);
  check('lookup R127 clipMeasured false', r127 && r127.clipMeasured === false);
  const unlistedThrow = brick.lookupTekkenClip('T3_KING_R276');
  check('lookup unlisted throw -> partial-throw-no-receiver',
    unlistedThrow && unlistedThrow.status === 'partial-throw-no-receiver' && unlistedThrow.receiver === null);
  check('lookup unknown id -> null', brick.lookupTekkenClip('T3_KING_R999') === null);
  check('lookup VPW2 id -> null', brick.lookupTekkenClip('VPW2_2FED') === null);
  check('lookup KoC2 id -> null', brick.lookupTekkenClip('KOC2_0001') === null);
  check('lookup MADE clip -> null (not decoded motion)', brick.lookupTekkenClip('MADE_PANTERA_battle_itself') === null);
}

// 5. IK-only entry cannot validate a clip it does not have.
{
  const r127 = brick.TEKKEN_VERIFIED_CLIPS.find(e => e.id === 'T3_KING_R127');
  const v = brick.validateTekkenClip({ dur: 0, keys: [] }, r127);
  check('IK-only R127 refuses validation', v.errors.length > 0, v.errors.join('; '));
}

console.log(failures === 0 ? 'ALL PASS' : failures + ' FAILURES');
process.exit(failures === 0 ? 0 : 1);
