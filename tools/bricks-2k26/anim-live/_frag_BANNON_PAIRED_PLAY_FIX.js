/* BANNON_PAIRED_PLAY_FIX.js — Lane 2, 2026-11-23.
 *
 * Paired-play pairing fix for the 2K26 mod moves, derived from the REAL
 * 2K26 commercial files (the mod packs' own .clip + .adef/.move data) and
 * proven by FK audit (pairing-fk-audit.json in this lane dir; FK code in
 * pairing_fk_audit.py, validated EXACTLY against the live demo's own
 * boneWorld probes: fix2-cds-sweep f0 attGrp/recGrp match to 0.001 m).
 *
 * WHAT WAS WRONG (measured, not guessed):
 *  1. CROSS-SLOT PAIRING. clips.json pairs by motion_id, not by adef slot.
 *     The demo plays CDS slot-3 attacker (56168a000, 561f) with the slot-0
 *     receiver (56066b000, D2F81396E38A8DE0). In clip space their roots sit
 *     mean 4.71 m apart (max 8.15 m) — the "attacker ends 4.2 m away" error,
 *     reproduced from the files. Same-slot pairs stay in grapple range:
 *     CDS slot 0 mean 1.04 m (max 2.55), slot 1 mean 1.13 m (max 1.94),
 *     Stinger slot 25 mean 1.70 m (max 1.98). And slot 3 HAS NO RECEIVER
 *     in the pack: no 60213_3_1_0 adef, no 56168b000 clip file.
 *     FIX: pair ONLY same-slot _0/_1 (adef slot number). No same-slot
 *     receiver -> paired play is REFUSED (attacker-only or bind pose),
 *     never silently cross-paired. resolvePair() enforces this.
 *  2. FAKE ANCHOR. The demo anchors the receiver at the attacker's
 *     J_Opponent bone every frame. J_Opponent exists ONLY in CDG2 (both
 *     clips), Stinger slot 25 (both clips) and CDS slots 4/80. It does
 *     NOT exist in CDS slots 0/1/2/3 or Stinger slot 1. Where it is
 *     absent the bone sits at rest identity under J_Root, so the "anchor"
 *     is just the attacker root — and the receiver is glued to the
 *     attacker root + spawn offset (CDS root distance constant 0.673 m,
 *     Stinger constant 0.011 m). FIX: anchor mode is per-slot (table
 *     below). 'j_opponent' where the track exists; 'shared-space' where
 *     it does not — same-slot clips are authored in ONE shared move
 *     space, so both groups are placed ONCE from one shared base using
 *     each clip's own root (single positioning each; no per-frame
 *     re-anchoring, no double placement).
 *  3. STRIPPED RECEIVER ROOT Y. The demo strips the receiver's J_Root
 *     translation entirely. Horizontal stripping is right (the receiver
 *     clip's root travel is bookkeeping, up to 5 m). Vertical stripping
 *     is WRONG: during a lift/throw the receiver clip's root Y carries
 *     real height. CDS receiver f289: root Y -112.0 cm vs f0; stripping
 *     it puts the receiver's feet 0.89 m UNDER the mat (measured).
 *     Stinger f210: root Y -131.6 cm vs f0; feet -0.74 m under.
 *     FIX: receiverRootY() strips X/Z but KEEPS Y relative to f0.
 *     After the fix the CDS worst foot is -0.89 + 1.12 = +0.23 m and
 *     Stinger f210 is -0.74 + 1.32 = +0.57 m (node test asserts this).
 *  4. TELEPORT POPS. Every cut is almost purely VERTICAL (Y): CDS f338
 *     -110.0 cm, f402 +68.6 cm; Stinger f210 -32.7, f211 -53.2 cm; CDG2
 *     f175 -66.7, f225 +94.7 cm (XZ <= 16.3 cm). The demo SNAPs (sets the
 *     group absolutely) — a 1.10 m one-frame pop for CDS at f338 (group y
 *     0.01 -> 1.11). FIX: blendAcrossCuts() eases the GROUP path over
 *     +/-2 frames around each cut (presentation smoothing only; the
 *     authored heights are kept). Node test: max 1-frame group step at
 *     CDS f338 drops 1.10 m -> <= 0.40 m.
 *  5. VECTOR. The 'vector' helper track is ALREADY skipped in the
 *     current demo (applyPose: vector translation never posed, bone sits
 *     at J_Root, rotation = J_Root * J_Hips). Its clip rotation differs
 *     from J_Root by up to ~179 deg and its translation jumps 99.8 cm in
 *     one frame (CDG2 attacker, measured) — posing it is the tear/spike.
 *     This brick KEEPS that rule (vectorRule() asserts it) — the brief's
 *     "demo applies vector motion" describes the OLD demo, not the
 *     current one. The live CDS/Stinger failures are items 1-4, not
 *     vector.
 *  6. IMPACT TIMING. Clip-driven, from FK: CDG2 feet-to-torso first
 *     < 0.15 m at f223 (min 0.141 m at f226); the adef receiver events
 *     sit at f223-226 and AGREE; the sfx event at f274 does NOT (it is
 *     51 frames / 0.85 s late — never use it for damage). CDS throw
 *     impact = first frame after the throw segment where receiver hips
 *     y < 0.25 m (f402, at the cut — flagged, re-derive after blending).
 *     Stinger splash contact f210 (feet-to-torso 0.273 m, pre-tail min).
 *
 * This file is PURE (no DOM, no three.js): it operates on clip data and
 * the audit numbers. The demo wires it in; the engine seam (PR #130)
 * calls resolvePair() before any paired play.
 */
'use strict';

var PAIRING_TABLE = {
  /* move: { slot: entry } — entry.anchor: 'j_opponent' | 'shared-space' */
  'Coup De Grace 2': {
    0: { attacker: '3F4D42E950B75DE4', receiver: '44702D8ACFA6B6F9',
         anchor: 'j_opponent', spawnRootTcm: [0, 0, 0],
         teleports: [175, 225], impactFrame: 223, lastGoodFrame: 224,
         matYcm: 133.3, note: 'J_Opponent in both clips; dive anchored.' }
  },
  'Chaotic Dragon Suplex': {
    /* slot 3 (the 561f primary) has NO receiver in the pack. */
    3: { attacker: 'C239B878CC95726E', receiver: null,
         anchor: 'shared-space', spawnRootTcm: null,
         teleports: [338, 402], impactFrame: 402, lastGoodFrame: 401,
         matYcm: 0.0, note: 'NO RECEIVER: no 60213_3_1_0 adef, no 56168b000 clip. Paired play refused.' },
    0: { attacker: 'F20977B1BCCEDE93', receiver: 'D2F81396E38A8DE0',
         anchor: 'shared-space', spawnRootTcm: [-6.3125, 0, 66.97656],
         teleports: [], impactFrame: null, lastGoodFrame: 500,
         matYcm: 0.0, note: 'Complete same-slot pair (56066a/b). Play THIS as CDS, not slot 3.' },
    1: { attacker: '0B92C15F0B5CC4A5', receiver: 'ABFA8D6761EF8976',
         anchor: 'shared-space', spawnRootTcm: null,
         teleports: [], impactFrame: null, lastGoodFrame: 277,
         matYcm: 0.0, note: 'Complete same-slot pair (51515a/b).' }
  },
  'Stinger Splash + Butterfly Suplex': {
    25: { attacker: '8747AFF0872088DF', receiver: 'D0E4B9E792E0E40C',
          anchor: 'j_opponent', spawnRootTcm: [-0.015625, 0, -1.0546875],
          teleports: [21], impactFrame: null, lastGoodFrame: 286,
          matYcm: 150.6, note: 'Splash approach (corner, 150.6 cm). J_Opponent in both clips (+/-150.55 cm y, mirrored). Chain 25 -> 1.' },
    1: { attacker: 'E0E6FC6D94613BC7', receiver: '2AE93855CB63B874',
         anchor: 'shared-space', spawnRootTcm: [-0.015625, 0, -1.0546875],
         teleports: [210, 211], impactFrame: 210, lastGoodFrame: 241,
         matYcm: 0.0, note: 'Suplex segment. No J_Opponent; shared space. Splash contact f210.' }
  }
};

/* Same-slot pairing only. Returns {ok, entry} or {ok:false, reason}. */
function resolvePair(move, slot) {
  var m = PAIRING_TABLE[move];
  if (!m) return { ok: false, reason: 'unknown-move:' + move };
  var e = m[slot];
  if (!e) return { ok: false, reason: 'no-slot:' + move + ':' + slot };
  if (!e.receiver) return { ok: false, reason: 'no-receiver-in-pack',
    detail: e.note, entry: e };
  return { ok: true, entry: e };
}

/* Receiver group Y: anchor Y + receiver root-Y travel RELATIVE to f0
 * (three.js metres; rootTY is the receiver clip's J_Root t.y series in
 * clip cm, three-space oy = -t.y/100). X/Z come from the anchor alone. */
function receiverGroupY(anchorY, recvRootTYcm, f) {
  if (!recvRootTYcm || !recvRootTYcm.length) return anchorY;
  var y0 = recvRootTYcm[0], yf = recvRootTYcm[Math.min(f, recvRootTYcm.length - 1)];
  return anchorY + (-(yf - y0) / 100);
}

/* Ease the group path across teleport cuts (+/-radius frames, cosine
 * ease). Presentation smoothing only: heights/positions outside the
 * window are bit-exact. Input: array of [x,y,z] per frame (metres). */
function blendAcrossCuts(path, cuts, radius) {
  radius = radius == null ? 2 : radius;
  var out = path.map(function (p) { return p.slice(); });
  cuts.forEach(function (c) {
    if (c <= 0 || c >= path.length) return;
    var before = path[c - 1], after = path[c];
    for (var k = -radius; k <= radius; k++) {
      var f = c + k;
      if (f < 0 || f >= path.length) continue;
      /* t: 0 at cut-radius .. 1 at cut+radius; ease the step. */
      var t = (k + radius + 1) / (2 * radius + 2);
      var e = (1 - Math.cos(t * Math.PI)) / 2; /* smoothstep-ish */
      /* blend from the pre-cut line toward the post-cut line */
      for (var i = 0; i < 3; i++) {
        var pre = before[i], post = after[i];
        out[f][i] = pre + (post - pre) * e;
      }
    }
  });
  return out;
}

/* Max one-frame step (m) of a path — the teleport-pop metric. */
function maxStep(path) {
  var m = 0;
  for (var i = 1; i < path.length; i++) {
    var d = Math.hypot(path[i][0] - path[i - 1][0], path[i][1] - path[i - 1][1], path[i][2] - path[i - 1][2]);
    if (d > m) m = d;
  }
  return m;
}

/* Clip-driven impact frame: first frame where feet-to-torso distance
 * drops below threshold (metres). Returns -1 if never. */
function impactFrameFromFK(feetToTorso, threshold) {
  for (var i = 0; i < feetToTorso.length; i++)
    if (feetToTorso[i] < threshold) return i;
  return -1;
}

/* Ring bound (posts +-3.35 / +-2.35 m). Clamps x/z only, flags when hit. */
function ringClamp(p) {
  var hit = false, q = p.slice();
  if (q[0] > 3.35) { q[0] = 3.35; hit = true; }
  if (q[0] < -3.35) { q[0] = -3.35; hit = true; }
  if (q[2] > 2.35) { q[2] = 2.35; hit = true; }
  if (q[2] < -2.35) { q[2] = -2.35; hit = true; }
  return { pos: q, clamped: hit };
}

/* The vector rule, as an assertion the demo/engine must hold:
 * the 'vector' clip track is NEVER posed (translation or rotation).
 * The bone sits at J_Root's position with J_Root * J_Hips rotation. */
function vectorRule() {
  return { poseVectorTrack: false, vectorPosition: 'J_Root',
           vectorRotation: 'J_Root*J_Hips',
           reason: 'vector clip rotation differs from J_Root by up to ~179 deg; translation jumps 99.8 cm/frame (CDG2 attacker).' };
}

if (typeof window !== 'undefined') window.BANNON_PAIRED_PLAY_FIX = { PAIRING_TABLE: PAIRING_TABLE, resolvePair: resolvePair, receiverGroupY: receiverGroupY, blendAcrossCuts: blendAcrossCuts, maxStep: maxStep, impactFrameFromFK: impactFrameFromFK, ringClamp: ringClamp, vectorRule: vectorRule };
if (typeof module !== 'undefined') module.exports = { PAIRING_TABLE: PAIRING_TABLE, resolvePair: resolvePair, receiverGroupY: receiverGroupY, blendAcrossCuts: blendAcrossCuts, maxStep: maxStep, impactFrameFromFK: impactFrameFromFK, ringClamp: ringClamp, vectorRule: vectorRule };
