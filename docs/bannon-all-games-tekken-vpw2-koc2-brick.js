/* Bannon — VPW2 dive/springboard wiring brick (DRAFT, not landed)
 *
 * Source: ~/workspace/bannon-all-clips-100/vpw2-clips/VPW2_*.json (15 files,
 * 523 frames total, 60 fps, Bannon clip schema {dur, keys:[{t, pose: {18 joints}}]}).
 * Converter: Bannon tools/aki/aki_to_bannon.py v3.1 adapted as
 * ~/workspace/bannon-all-clips-100/vpw2_to_bannon.py (stance file_id 1A92,
 * empirical best match, NOT a labelled stance clip — re-run if a labelled
 * stance is ever identified). Retarget IS the converter: rotation-only FK
 * v3.1 onto Bannon REST (18 authored joints, _fillPose derives the rest).
 *
 * Ground truth only. Damage/slot are filled ONLY where a prior lane verified
 * them against a Bannon moveset JSON (dr_jr.json moves 262 and 118). Every
 * other entry has damage:null / slot marked unconfirmed — do NOT invent
 * numbers to fill the table. Springboard usage against the 98 movesets was
 * never checked; only 2FED/2FE3/2FDE/2C25/2C26 were confirmed used.
 *
 * Known limits (do not wire past them silently):
 *  - OM-x/z horizontal travel is DROPPED in v1: dives travel forward in the
 *    source and the clip does not carry it; locomotion/physics must supply it.
 *  - Superplex P1 is 40f, P2 is 45f: AKI pairs are frame-aligned by
 *    convention (P1 at N, P2 at N+1); the 5-frame difference needs an
 *    offset/hold decision at wiring time. Do NOT silently stretch either clip.
 *  - Handedness is UNVERIFIED (AKI Left -> Bannon L/+Z is identity by
 *    construction; no left/right ground truth exists in the bank).
 *  - No in-engine proof yet: needs landing PR into assets/moves/clips/
 *    (or a VPW2 subdir) + move-execution seam (Bannon PR #130, open) +
 *    viewer proof (Bannon PR #147, open). A clip is not "working" until
 *    that proof lands.
 *
 * REFUSED in this brick: Tekken (383 repo clips are PARTIAL, no receiver,
 * no decoded clip in this workspace; King .tkmvst is artifact-only) and
 * KoC2 (0 decoded, MVS bitstream uncracked). See
 * ~/workspace/bannon-all-games-tekken-vpw2-koc2.md for the exact blockers.
 */

'use strict';

var VPW2_DIVE_CLIPS = [
  // Top-rope dives to a downed opponent ("Flying Attack to Downed").
  { id: 'VPW2_2FED', file: 'VPW2_2FED.json', fileId: '2FED', animId: 3991,
    name: 'Frog Splash', frames: 15, dur: 0.25, fps: 60,
    slot: 'dive_top_grounded', slotConfirmed: true,
    damage: 25, damageConfirmed: true, damageSource: 'Bannon assets/moves/vpw2/dr_jr.json move 262',
    receiver: null, receiverNote: 'None in dr_jr — diving attack to a downed opponent; receiver is already down.' },
  { id: 'VPW2_2FE3', file: 'VPW2_2FE3.json', fileId: '2FE3', animId: null,
    name: 'Shooting Star Press', frames: 13, dur: 0.2167, fps: 60,
    slot: 'dive_top_grounded', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'None expected — same family as Frog Splash; not verified against a moveset.' },
  { id: 'VPW2_2FDE', file: 'VPW2_2FDE.json', fileId: '2FDE', animId: null,
    name: 'Moonsault Press', frames: 14, dur: 0.2333, fps: 60,
    slot: 'dive_top_grounded', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'None expected — same family as Frog Splash; not verified against a moveset.' },
  // Corner grapple, paired.
  { id: 'VPW2_2C25', file: 'VPW2_2C25.json', fileId: '2C25', animId: 3023,
    name: 'Superplex', frames: 40, dur: 0.6667, fps: 60,
    slot: 'corner_grapple_strong', slotConfirmed: true,
    damage: 22, damageConfirmed: true, damageSource: 'Bannon assets/moves/vpw2/dr_jr.json move 118',
    receiver: 'VPW2_2C26_RECV',
    receiverNote: 'Verified P1/P2 pair (recv file_id 2C26, anim_id 3024). P1 40f vs P2 45f — 5-frame mismatch: offset/hold at wiring time, do not stretch.' },
  { id: 'VPW2_2C26_RECV', file: 'VPW2_2C26_RECV.json', fileId: '2C26', animId: 3024,
    name: 'Superplex receiver', frames: 45, dur: 0.75, fps: 60,
    slot: 'corner_grapple_strong', slotConfirmed: true,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Receiver half of VPW2_2C25. Never wired standalone.' },
  // Springboard to standing.
  { id: 'VPW2_30D9', file: 'VPW2_30D9.json', fileId: '30D9', animId: null,
    name: 'Springboard Dropkick', frames: 46, dur: 0.7667, fps: 60,
    slot: 'springboard_to_standing', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Usage vs the 98 movesets unconfirmed.' },
  { id: 'VPW2_30DA', file: 'VPW2_30DA.json', fileId: '30DA', animId: null,
    name: 'Springboard Missile Dropkick', frames: 35, dur: 0.5833, fps: 60,
    slot: 'springboard_to_standing', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Usage vs the 98 movesets unconfirmed.' },
  { id: 'VPW2_30DB', file: 'VPW2_30DB.json', fileId: '30DB', animId: null,
    name: 'Springboard Kneel Kick', frames: 36, dur: 0.6, fps: 60,
    slot: 'springboard_to_standing', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Usage vs the 98 movesets unconfirmed.' },
  { id: 'VPW2_30DC', file: 'VPW2_30DC.json', fileId: '30DC', animId: null,
    name: 'Springboard Shoulder Attack', frames: 22, dur: 0.3667, fps: 60,
    slot: 'springboard_to_standing', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Usage vs the 98 movesets unconfirmed.' },
  // Double-impact springboard.
  { id: 'VPW2_30DD', file: 'VPW2_30DD.json', fileId: '30DD', animId: null,
    name: 'Sky High Springboard Missile Dropkick', frames: 37, dur: 0.6167, fps: 60,
    slot: 'springboard_double_impact', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Usage vs the 98 movesets unconfirmed.' },
  // Springboard to grounded.
  { id: 'VPW2_30DE', file: 'VPW2_30DE.json', fileId: '30DE', animId: null,
    name: 'Springboard Tope Atomico', frames: 24, dur: 0.4, fps: 60,
    slot: 'springboard_to_grounded', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Usage vs the 98 movesets unconfirmed.' },
  { id: 'VPW2_30DF', file: 'VPW2_30DF.json', fileId: '30DF', animId: null,
    name: 'Springboard Walking Elbowdrop', frames: 116, dur: 1.9333, fps: 60,
    slot: 'springboard_to_grounded', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Usage vs the 98 movesets unconfirmed. Longest clip in the batch (116f).' },
  { id: 'VPW2_30E0', file: 'VPW2_30E0.json', fileId: '30E0', animId: null,
    name: 'Springboard Leg Drop', frames: 37, dur: 0.6167, fps: 60,
    slot: 'springboard_to_grounded', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Usage vs the 98 movesets unconfirmed.' },
  // Rope rebound.
  { id: 'VPW2_30E1', file: 'VPW2_30E1.json', fileId: '30E1', animId: null,
    name: 'Rope Rebound Moonsault', frames: 21, dur: 0.35, fps: 60,
    slot: 'rope_rebound', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Usage vs the 98 movesets unconfirmed.' },
  { id: 'VPW2_30E2', file: 'VPW2_30E2.json', fileId: '30E2', animId: null,
    name: 'Rebound Elbow', frames: 22, dur: 0.3667, fps: 60,
    slot: 'rope_rebound', slotConfirmed: false,
    damage: null, damageConfirmed: false, damageSource: null,
    receiver: null, receiverNote: 'Usage vs the 98 movesets unconfirmed.' }
];

var VPW2_JOINTS = ['pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
  'shL', 'shR', 'elL', 'elR', 'haL', 'haR', 'hipL', 'hipR', 'knL', 'knR', 'ftL', 'ftR'];

/* Validate one decoded clip JSON against its registry entry.
 * Returns an array of error strings (empty = pass). Pure function, no I/O. */
function validateVPW2Clip(clip, entry) {
  var errors = [];
  if (!clip || typeof clip !== 'object') return ['clip is not an object'];
  if (Math.abs(clip.dur - entry.dur) > 0.01) errors.push('dur ' + clip.dur + ' != registry ' + entry.dur);
  if (!Array.isArray(clip.keys) || clip.keys.length !== entry.frames) {
    errors.push('keys length ' + (clip.keys && clip.keys.length) + ' != registry frames ' + entry.frames);
    return errors;
  }
  for (var i = 0; i < clip.keys.length; i++) {
    var k = clip.keys[i];
    if (Math.abs(k.t - i / 60) > 0.001) { errors.push('key ' + i + ' t=' + k.t); break; }
    var joints = Object.keys(k.pose || {});
    if (joints.length !== 18) { errors.push('key ' + i + ' has ' + joints.length + ' joints, want 18'); break; }
    for (var j = 0; j < VPW2_JOINTS.length; j++) {
      var p = k.pose[VPW2_JOINTS[j]];
      if (!p || p.length !== 3 || !p.every(Number.isFinite)) { errors.push('key ' + i + ' joint ' + VPW2_JOINTS[j] + ' not finite [x,y,z]'); break; }
    }
    if (errors.length) break;
    if (Math.min(k.pose.ftL[1], k.pose.ftR[1]) < 0.049) { errors.push('key ' + i + ' foot below floor (y<0.05)'); break; }
  }
  return errors;
}

/* Registry lookup used by the move-execution seam (PR #130 shape):
 * returns { clipFile, receiverFile, damage, slot } or null when the move
 * has no VPW2 clip in this brick. Never invents a clip: unknown id -> null. */
function lookupVPW2DiveClip(id) {
  for (var i = 0; i < VPW2_DIVE_CLIPS.length; i++) {
    if (VPW2_DIVE_CLIPS[i].id === id) {
      var e = VPW2_DIVE_CLIPS[i];
      var recv = null;
      if (e.receiver) {
        for (var k = 0; k < VPW2_DIVE_CLIPS.length; k++) {
          if (VPW2_DIVE_CLIPS[k].id === e.receiver) recv = VPW2_DIVE_CLIPS[k].file;
        }
      }
      return { clipFile: e.file, receiverFile: recv, damage: e.damage,
        damageConfirmed: e.damageConfirmed, slot: e.slot, slotConfirmed: e.slotConfirmed,
        frames: e.frames, dur: e.dur };
    }
  }
  return null;
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { VPW2_DIVE_CLIPS: VPW2_DIVE_CLIPS, VPW2_JOINTS: VPW2_JOINTS,
    validateVPW2Clip: validateVPW2Clip, lookupVPW2DiveClip: lookupVPW2DiveClip };
}
