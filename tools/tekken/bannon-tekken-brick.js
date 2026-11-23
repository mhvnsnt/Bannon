/* Bannon — Tekken already-decoded wiring brick
 * Landed via PR #425 (branch lane/tekken-precracked-brick); NOT yet
 * appended to the engine and NOT proven in a live match (seam PR #130
 * still open). Headless-validated + render-proven on Finn/Cass only.
 *
 * Source: the 383 already-decoded Tekken clips in the Bannon repo,
 *   assets/moves/ik/tekken/ (383 IK/positioning JSONs + manifest.json +
 *   README.md, manifest generated 2026-11-19, lane K3) and the converted
 *   Bannon clips at assets/moves/clips/<CLIP>.json on branch
 *   muse/web-upgrade. NOTHING here was re-decoded this lane: the T3 divmot
 *   decode, the Devil Within keyframe curves and the T7 in-house packs
 *   were already solved; this brick only wires what already exists.
 *
 * Verified live this lane (2026-11-22, via the GitHub connector):
 *   - manifest.json: 383 clips, by source T3 230 / T7 96 / T5DW 54 / MADE 3;
 *     move_class signature 4 / strike 136 / throw 27 / mixed 63 / none 151 /
 *     special 2; coverage full 0 / partial 383 / gap 0.
 *   - 3 Bannon clip JSONs fetched from muse/web-upgrade and measured:
 *     T3_KING_R38, T7_KING_mokg_tkr_DVD, T5DW_PANTERA_ikdv_36_nage_y
 *     (see VERIFIED_CLIPS; staged at
 *     ~/workspace/bannon-precracked-pull-in-show/tekken/clips/).
 *   - 4 IK files fetched and read (R38, R127, DVD, DW nage_y):
 *     registry_moves carry damage/slot/startup/active_frames where the
 *     source pack had them; damage is null where the pack had none.
 *     bannon_library_move is null for every clip (README: "No clip is
 *     mapped to a named Bannon library move").
 *
 * Ground truth only. Damage/slot are filled ONLY where an IK file states
 * them. Every other entry has damage:null — do NOT invent numbers.
 *
 * Known limits (do not wire past them silently):
 *  - ALL 383 are PARTIAL: attacker IK + solo positioning only. Receiver
 *    positioning/reaction is ABSENT for every clip (receiver: null in
 *    every IK file). Tekken alone can NEVER give a two-performer move:
 *    pairing needs an AKI P1/P2 pair, a WMXIX clip once identified, or
 *    an authored reaction. Throws (27 move_class, 18 throw clips) are
 *    solo attacker motion only until a receiver exists.
 *  - Root horizontal travel is DROPPED in converter v1: pelvis X is
 *    exactly 0.0 in all 3 measured clips. Locomotion/physics must supply
 *    travel; do not read travel out of these clips.
 *  - T7_KING_mokg_tkr_DVD dips to minFootY -0.089 m (foot below the mat);
 *    DW nage_y to -0.014 m. Real data, not a render bug — the validator
 *    reports floor dips as warnings, it does not hide them.
 *  - T3_KING_R38 starts airborne (feet 0.81 m at f0, pelvis 1.44 m):
 *    u+1,1 is a jumping attack and the converted clip has no takeoff
 *    frames. Source-real, not a retarget error.
 *  - The 3 MADE clips are adaptations of decoded T3 clips, NOT decoded
 *    motion. They are listed, never wired as decoded Tekken.
 *  - King .tkmvst (the only real T7 fighter extraction, 2,787 moves) is
 *    still artifact-only (run 44858568891, expires 2027-02-19) and LZ4
 *    type 1, which tkmvst_to_wh.py refuses. CORRECTION to the prior
 *    lane's note: the converter's "--compression none" is NOT a
 *    headless flag — Kiloutre headless.md gives the codec as a POSITIONAL
 *    argument: build-disk-movesets-t7 TKDATA_BIN DIR [CODE,...|all]
 *    [CODEC], codecs none/lz4/lzma/compact-zstd, default lz4. The
 *    converter accepts type 0 (none) and type 2 (LZMA) natively, so
 *    re-extracting with codec `lzma` (or `none`) fixes it — and an
 *    offline `recompress INPUT OUTPUT [CODEC]` command also exists, so
 *    the King file can be re-wrapped without re-extraction. The
 *    generalised extraction workflow (King re-extract + Bryan/Heihachi/
 *    Jin/Yoshimitsu, codec lzma, matrix, PR-event trigger) is a separate
 *    western-heart PR; see ~/workspace/bannon-precracked-tekken.md §4.
 *  - No in-engine proof yet: needs landing PR + move-execution seam
 *    (Bannon PR #130, open) + viewer proof (Bannon PR #147, open).
 *    Headless validation + the Finn/Cass renders in
 *    ~/workspace/bannon-precracked-pull-in-show/tekken/renders/ are
 *    proof of the CLIPS, not proof of a live match. A clip is not
 *    "working in a match" until that seam lands.
 */

'use strict';

var TEKKEN_INDEX = {
  total: 383,
  bySource: { tekken3: 230, tekken7: 96, tekken5_dw: 54, made: 3 },
  moveClass: { signature: 4, strike: 136, throw: 27, mixed: 63, none: 151, special: 2 },
  coverage: { full: 0, partial: 383, gap: 0 },
  ikDir: 'assets/moves/ik/tekken/',
  clipDir: 'assets/moves/clips/',
  clipBranch: 'muse/web-upgrade',
  manifestGenerated: '2026-11-19',
  manifestSource: 'Bannon assets/moves/ik/tekken/manifest.json'
};

/* The 18 throw clips named in the manifest (throw_clip_count 18).
   Every one has receiver: null in its IK file. */
var TEKKEN_THROW_CLIPS = [
  'T3_KING_R127', 'T3_KING_R128', 'T3_KING_R148', 'T3_KING_R276',
  'T3_KING_R277', 'T3_KING_R278', 'T3_KING_R279', 'T3_KING_R280',
  'T3_KING_R281', 'T3_KING_R282', 'T3_KING_R283', 'T3_KING_R284',
  'T3_KING_R285', 'T3_KING_R286', 'T3_KING_R287', 'T3_KING_R288',
  'T3_KING_R415', 'T3_KING_R417'
];

/* Spike-exception clips (manifest): do not treat as ordinary strikes. */
var TEKKEN_SPIKE_EXCEPTIONS = [
  'MADE_PANTERA_battle_itself', 'T3_KING_R257', 'T3_KING_R264',
  'T5DW_PANTERA_ikdv_36_nage_y', 'T7_KING_mokg_tkr_DVD'
];

/* Non-wrestling motion (DW beam clips, manifest). */
var TEKKEN_NON_WRESTLING = [
  'T5DW_PANTERA_ikdv_all_beam', 'T5DW_PANTERA_ikdv_beam',
  'T5DW_PANTERA_ikdv_d_beam', 'T5DW_PANTERA_ikdv_d_nagi_beam',
  'T5DW_PANTERA_ikdv_jump_beam'
];

/* Clips measured/verified live this lane. clipMeasured=false means only
   the IK file was read (registry values verified); the Bannon clip JSON
   itself was not fetched/measured. */
var TEKKEN_VERIFIED_CLIPS = [
  { id: 'T3_KING_R38', file: 'T3_KING_R38.json', source: 'tekken3',
    clipMeasured: true, dur: 0.65, frames: 39, fps: 60,
    pelvisY: [0.738, 1.661], minFootY: 0.038, pelvisXAllZero: true,
    bannonLibraryMove: null,
    receiver: null,
    receiverNote: 'None in IK file — single-fighter source. Throw pairing N/A (strike).',
    registry: [
      { wrestler: 'pantera', moveset: 'tekken3', input: 'u+1,1',
        name: 'KING u+1,1 (T3 king r38)', slot: 'stand_light_neutral',
        slotConfirmed: true, damage: 7, damageConfirmed: true,
        moveClass: 'strike', limb: 'armL', isThrow: false,
        startup: 0.183, activeFrames: [11, 12], streamFrames: 39 },
      { wrestler: 'yukihyo', moveset: 'tekken3', input: '1',
        name: 'Jab', displayName: 'Jab (Tekken)', slot: 'stand_light_neutral',
        slotConfirmed: true, damage: 3, damageConfirmed: true,
        moveClass: 'strike', limb: 'armL', isThrow: false,
        startup: 0.167, activeFrames: [11, 12], streamFrames: 39 }
    ],
    motionCheck: 'haL extends +0.18 m forward at f11, haR retracts -0.32 m — left-hand strike, matches limb armL; render eye-check PASS (see renders/).',
    limits: 'Starts airborne (feet 0.81 m at f0): jumping attack, no takeoff frames in the converted clip.' },
  { id: 'T7_KING_mokg_tkr_DVD', file: 'T7_KING_mokg_tkr_DVD.json', source: 'tekken7',
    clipMeasured: true, dur: 0.9, frames: 54, fps: 60,
    pelvisY: [0.615, 0.823], minFootY: -0.089, pelvisXAllZero: true,
    bannonLibraryMove: null,
    receiver: null,
    receiverNote: 'None in IK file — single-fighter source.',
    registry: [
      { wrestler: 'pantera', moveset: 'tekken7', input: 'f,F+4',
        name: 'Kg_tkr01', slot: 'run_strike', slotConfirmed: true,
        damage: null, damageConfirmed: false,
        moveClass: null, limb: null, isThrow: null,
        startup: null, activeFrames: [15, 15], streamFrames: null },
      { wrestler: 'yukihyo', moveset: 'tekken7', input: 'f,F+4',
        name: 'Kg_tkr01', slot: 'run_strike', slotConfirmed: true,
        damage: null, damageConfirmed: false,
        moveClass: null, limb: null, isThrow: null,
        startup: null, activeFrames: [15, 15], streamFrames: null }
    ],
    motionCheck: 'Spike-exception clip (manifest). Floor dip to -0.089 m — real data defect, reported not hidden.',
    limits: 'Damage/move_class absent in the IK file (null, not invented).' },
  { id: 'T5DW_PANTERA_ikdv_36_nage_y', file: 'T5DW_PANTERA_ikdv_36_nage_y.json', source: 'tekken5_dw',
    clipMeasured: true, dur: 2.1167, frames: 127, fps: 60,
    pelvisY: [0.152, 1.31], minFootY: -0.014, pelvisXAllZero: true,
    bannonLibraryMove: null,
    receiver: null,
    receiverNote: 'None in IK file — single-fighter source. Name token "nage" = throw, but no receiver exists.',
    registry: [
      { wrestler: 'pantera', moveset: 'tekken5_dw', input: '2+4',
        name: '2+4', slot: 'stand_light_neutral', slotConfirmed: true,
        damage: null, damageConfirmed: false,
        moveClass: null, limb: null, isThrow: null,
        startup: null, activeFrames: null, streamFrames: null }
    ],
    motionCheck: 'Longest measured Tekken clip (127f, 2.12 s). Floor dip to -0.014 m.',
    limits: 'Damage/move_class absent in the IK file (null, not invented).' },
  { id: 'T3_KING_R127', file: 'T3_KING_R127.json', source: 'tekken3',
    clipMeasured: false, dur: null, frames: null, fps: 60,
    pelvisY: null, minFootY: null, pelvisXAllZero: null,
    bannonLibraryMove: null,
    receiver: null,
    receiverNote: 'None in IK file. This is a THROW with no receiver — the headline gap: it cannot play as a two-person move.',
    registry: [
      { wrestler: 'pantera', moveset: 'tekken3', input: '1+3',
        name: 'PANTERA 1+3 throw (T3 king r127)', slot: 'grapple_front_heavy',
        slotConfirmed: true, damage: 21, damageConfirmed: true,
        moveClass: 'throw', limb: 'legL', isThrow: true,
        startup: 0.433, activeFrames: [26, 26], streamFrames: 20 },
      { wrestler: 'pantera', moveset: 'tekken3', input: 'd/f+1+2_r17',
        name: 'PANTERA d/f+1+2_r17 (T3 king r127)', slot: 'stand_heavy_neutral',
        slotConfirmed: true, damage: 21, damageConfirmed: true,
        moveClass: 'throw', limb: 'both', isThrow: false,
        startup: 0.433, activeFrames: [26, 26], streamFrames: 20 },
      { wrestler: 'yukihyo', moveset: 'tekken3', input: 'd/f+1+2',
        name: 'YUKIHYO d/f+1+2 throw (T3 king r127)', slot: 'grapple_front_heavy',
        slotConfirmed: true, damage: 21, damageConfirmed: true,
        moveClass: 'throw', limb: 'armR', isThrow: true,
        startup: 0.433, activeFrames: [26, 26], streamFrames: 20 },
      { wrestler: 'yukihyo', moveset: 'tekken3', input: 'd/f+1+2_r17',
        name: 'YUKIHYO d/f+1+2_r17 (T3 king r127)', slot: 'stand_heavy_neutral',
        slotConfirmed: true, damage: 21, damageConfirmed: true,
        moveClass: 'throw', limb: 'both', isThrow: false,
        startup: 0.433, activeFrames: [26, 26], streamFrames: 20 }
    ],
    motionCheck: 'IK file only this lane — Bannon clip JSON not fetched/measured. Do not cite frames/dur for this clip.',
    limits: 'Throw with no receiver. Front assumed — packs do not mark front/back throws (IK slot_rule).' }
];

var TEKKEN_JOINTS = ['pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
  'shL', 'shR', 'elL', 'elR', 'haL', 'haR', 'hipL', 'hipR', 'knL', 'knR', 'ftL', 'ftR'];

/* Validate one measured Bannon clip JSON against its registry entry.
 * Returns {errors:[], warnings:[], stats:{}} — floor dips are WARNINGS
 * (real data), never silently dropped. */
function validateTekkenClip(clip, entry) {
  var out = { errors: [], warnings: [], stats: {} };
  if (!clip || typeof clip !== 'object') { out.errors.push('clip is not an object'); return out; }
  if (entry.clipMeasured === false) { out.errors.push('entry is IK-only; no measured clip to validate'); return out; }
  if (Math.abs(clip.dur - entry.dur) > 0.01) out.errors.push('dur ' + clip.dur + ' != registry ' + entry.dur);
  if (!Array.isArray(clip.keys) || clip.keys.length !== entry.frames) {
    out.errors.push('keys length ' + (clip.keys && clip.keys.length) + ' != registry frames ' + entry.frames);
    return out;
  }
  var minFoot = Infinity, pelvisMin = Infinity, pelvisMax = -Infinity, pelvisXZero = true;
  for (var i = 0; i < clip.keys.length; i++) {
    var k = clip.keys[i];
    if (Math.abs(k.t - i / 60) > 0.001) { out.errors.push('key ' + i + ' t=' + k.t); break; }
    var joints = Object.keys(k.pose || {});
    if (joints.length !== 18) { out.errors.push('key ' + i + ' has ' + joints.length + ' joints, want 18'); break; }
    for (var j = 0; j < TEKKEN_JOINTS.length; j++) {
      var p = k.pose[TEKKEN_JOINTS[j]];
      if (!p || p.length !== 3 || !p.every(Number.isFinite)) { out.errors.push('key ' + i + ' joint ' + TEKKEN_JOINTS[j] + ' not finite [x,y,z]'); break; }
    }
    if (out.errors.length) break;
    if (k.pose.pelvis[0] !== 0) pelvisXZero = false;
    pelvisMin = Math.min(pelvisMin, k.pose.pelvis[1]);
    pelvisMax = Math.max(pelvisMax, k.pose.pelvis[1]);
    minFoot = Math.min(minFoot, k.pose.ftL[1], k.pose.ftR[1]);
  }
  out.stats = { minFootY: minFoot, pelvisY: [pelvisMin, pelvisMax], pelvisXAllZero: pelvisXZero };
  if (Math.abs(minFoot - entry.minFootY) > 0.001) out.errors.push('minFootY ' + minFoot + ' != registry ' + entry.minFootY);
  if (Math.abs(pelvisMin - entry.pelvisY[0]) > 0.001 || Math.abs(pelvisMax - entry.pelvisY[1]) > 0.001) {
    out.errors.push('pelvisY range mismatch: measured [' + pelvisMin + ', ' + pelvisMax + '] vs registry [' + entry.pelvisY + ']');
  }
  if (!pelvisXZero) out.warnings.push('pelvis X is not all zero — root travel present, contradicts converter-v1 record');
  else if (!entry.pelvisXAllZero) out.warnings.push('pelvis X all zero in clip but registry says otherwise');
  if (minFoot < 0) out.warnings.push('foot dips below floor: minFootY ' + minFoot.toFixed(3) + ' m (real data, not a render bug)');
  if (clip.keys[0].pose.ftL[1] > 0.3 || clip.keys[0].pose.ftR[1] > 0.3) out.warnings.push('clip starts airborne (feet ' + Math.min(clip.keys[0].pose.ftL[1], clip.keys[0].pose.ftR[1]).toFixed(2) + ' m at f0)');
  return out;
}

/* Registry lookup for the move-execution seam (PR #130 shape).
 * Returns { clipFile, receiverFile, damage, slot, ... } for a VERIFIED
 * clip, { status:'partial-throw-no-receiver', ... } for a manifest throw
 * clip with no verified entry, or null. Never invents a clip, a receiver,
 * damage, or a slot: unknown id -> null. */
function lookupTekkenClip(id) {
  for (var i = 0; i < TEKKEN_VERIFIED_CLIPS.length; i++) {
    if (TEKKEN_VERIFIED_CLIPS[i].id === id) {
      var e = TEKKEN_VERIFIED_CLIPS[i];
      return { clipFile: e.file, receiverFile: null, receiver: null,
        damage: e.registry.length ? e.registry[0].damage : null,
        damageConfirmed: e.registry.length ? e.registry[0].damageConfirmed : false,
        slot: e.registry.length ? e.registry[0].slot : null,
        slotConfirmed: e.registry.length ? e.registry[0].slotConfirmed : false,
        frames: e.frames, dur: e.dur, clipMeasured: e.clipMeasured,
        source: e.source, bannonLibraryMove: null };
    }
  }
  if (TEKKEN_THROW_CLIPS.indexOf(id) !== -1) {
    return { clipFile: id + '.json', receiverFile: null, receiver: null,
      damage: null, damageConfirmed: false, slot: null, slotConfirmed: false,
      frames: null, dur: null, clipMeasured: false, source: null,
      bannonLibraryMove: null, status: 'partial-throw-no-receiver',
      note: 'Manifest throw clip; IK file not read this lane; receiver is null by manifest coverage (all 383 partial).' };
  }
  return null;
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { TEKKEN_INDEX: TEKKEN_INDEX,
    TEKKEN_THROW_CLIPS: TEKKEN_THROW_CLIPS,
    TEKKEN_SPIKE_EXCEPTIONS: TEKKEN_SPIKE_EXCEPTIONS,
    TEKKEN_NON_WRESTLING: TEKKEN_NON_WRESTLING,
    TEKKEN_VERIFIED_CLIPS: TEKKEN_VERIFIED_CLIPS,
    TEKKEN_JOINTS: TEKKEN_JOINTS,
    validateTekkenClip: validateTekkenClip,
    lookupTekkenClip: lookupTekkenClip };
}
