/* BANNON paired-move placement — adef slot transforms, FK-solved (v1.0.0).
 *
 * Source of truth: bannon-anim-seam/paired_placements.json, computed by
 * fk_paired.py from the decoded clips (FK, glTF metres, x180 conversion).
 * Do NOT edit the numbers here by hand - re-run fk_paired.py.
 *
 * What "slot" means here, precisely:
 *  - A slot is ONE static group transform for the receiver (translation +
 *    yaw), applied ONCE at the receiver group level, never per-bone and
 *    never per-frame. applySlotOnce() enforces exactly-once: a second call
 *    for the same fighter refuses with 'slot-already-applied'. (Double
 *    application was the receiver-tear mechanism: the receiver's root
 *    motion applied at group level AND at bone level, or the 'vector'
 *    helper track posed on top of the group placement.)
 *  - The 'vector' track is never part of a slot. retarget.js skips it;
 *    the GLB 'vector' leaf is posed only as the pelvis delta. vectorTearGuard()
 *    below asserts a retargeted clip carries no vector pose.
 *  - J_Opponent is never a slot source (its world position is constant
 *    133 cm below the mat in the CDG2 attacker clip - see retarget.js).
 *  - Dive-stomp (Coup De Grace 2): the slot puts the attacker's feet over
 *    the receiver's torso centroid at the impact frame (f213). Solved
 *    value reproduces the prior eye-checked staging to 0.16 m.
 *  - Suplex / press (Chaotic, Stinger, Kamigoye): the a/b pair was
 *    authored in ONE space - the grapple hold already connects at common
 *    origin (attacker wrist to receiver torso centroid 0.19-0.44 m), so
 *    the slot is (0,0,0). A suplex lands the receiver BESIDE the attacker,
 *    not under his feet; dragging the receiver under the feet would be wrong.
 *  - Impact frames are clip-driven (fk_paired.py rules): CDG2 f213
 *    (feet-cross after airborne apex f198, 1.02 m); Chaotic f124, Stinger
 *    f247, Kamigoye f233 (receiver-hips max downward velocity). The old
 *    max-wrist-velocity numbers are rejected for these clips - they peak
 *    at the root-jump splices (CDG2 f225, Stinger f211).
 */
'use strict';

const PAIRED = {
  'coup-de-grace-2': {
    move: 'Coup De Grace 2', motion_id: 54889, kind: 'dive-stomp',
    attacker: { hash: '3F4D42E950B75DE4', bracket: '45139a000', frames: 346 },
    receiver: { hash: '44702D8ACFA6B6F9', bracket: '45000b050', frames: 268 },
    usableFrames: 225, impactFrame: 213,
    impactRule: 'feet-cross after apex f198 (1.02 m)',
    attackerGroup: [-2.9, 0.0, 0.3], receiverGroup: [-0.168, 0.0, 2.124],
    yawDeg: 51, feetToTorsoGapMAtImpact: 0.02,
  },
  'chaotic-dragon-suplex': {
    move: 'Chaotic Dragon Suplex', motion_id: 60213, kind: 'suplex',
    attacker: { hash: '0B92C15F0B5CC4A5', bracket: '51515a000', frames: 278 },
    receiver: { hash: 'ABFA8D6761EF8976', bracket: '51515b000', frames: 278 },
    usableFrames: 278, impactFrame: 124,
    impactRule: 'receiver-hips max downward velocity (4.0 m/s); head reaches mat f125; 68 cm horizontal root splice at f124 flagged',
    attackerGroup: [0.0, 0.0, 0.0], receiverGroup: [0.0, 0.0, 0.0],
    yawDeg: 0, holdWristToTorsoMinM: 0.34, holdWristToTorsoMinFrame: 108,
  },
  'stinger-splash-butterfly-suplex': {
    move: 'Stinger Splash + Butterfly Suplex', motion_id: 55257, kind: 'suplex',
    attacker: { hash: 'E0E6FC6D94613BC7', bracket: '50200a000', frames: 410 },
    receiver: { hash: '2AE93855CB63B874', bracket: '50200b000', frames: 410 },
    usableFrames: 410, impactFrame: 247,
    impactRule: 'receiver-hips max downward velocity (4.6 m/s); 22 cm splice at f249, 2 frames away - frame is +/-3',
    attackerGroup: [0.0, 0.0, 0.0], receiverGroup: [0.0, 0.0, 0.0],
    yawDeg: 0, holdWristToTorsoMinM: 0.19, holdWristToTorsoMinFrame: 78,
  },
  'kamigoye': {
    move: 'Standing Shooting Star Press Kamigoye', motion_id: 55256, kind: 'press',
    attacker: { hash: 'E19FE150CC7A0B29', bracket: '55155a000', frames: 411 },
    receiver: { hash: '420C6D574BB0479A', bracket: '55155b000', frames: 411 },
    usableFrames: 411, impactFrame: 233,
    impactRule: 'receiver-hips max downward velocity (3.1 m/s); wrist-velocity f230 corroborates; zero root jumps in either clip - the only uncontaminated pair',
    attackerGroup: [0.0, 0.0, 0.0], receiverGroup: [0.0, 0.0, 0.0],
    yawDeg: 0, holdWristToTorsoMinM: 0.36, holdWristToTorsoMinFrame: 46,
  },
};

function pairedSlot(moveKey) {
  const p = PAIRED[moveKey];
  if (!p) return { ok: false, error: "no paired move '" + moveKey + "' in hand" };
  return { ok: true, move: p.move, motion_id: p.motion_id, kind: p.kind,
    attacker: p.attacker, receiver: p.receiver,
    usableFrames: p.usableFrames, impactFrame: p.impactFrame, impactRule: p.impactRule,
    attackerGroup: p.attackerGroup.slice(), receiverGroup: p.receiverGroup.slice(),
    yawDeg: p.yawDeg };
}

/* Position a fighter's group exactly once. fighter is any object that will
 * carry the placement ({group:{position:[x,y,z], yawDeg}, _slotApplied}).
 * Returns {ok:false, reason:'slot-already-applied'} on a second call -
 * the caller must not apply the slot again (that was the tear). */
function applySlotOnce(fighter, group, yawDeg) {
  if (!fighter || typeof fighter !== 'object')
    return { ok: false, reason: 'applySlotOnce needs a fighter object' };
  if (fighter._slotApplied)
    return { ok: false, reason: 'slot-already-applied: receiver positioned once already; refusing a second placement',
             firstPlacement: fighter._slotApplied };
  if (!Array.isArray(group) || group.length !== 3 || typeof yawDeg !== 'number')
    return { ok: false, reason: 'slot needs group [x,y,z] (glTF m) and yawDeg' };
  fighter.group = { position: group.slice(), yawDeg };
  fighter._slotApplied = { group: group.slice(), yawDeg };
  return { ok: true, group: group.slice(), yawDeg };
}

/* Guard for the vector-tear fix: a retargeted clip (retarget.js output)
 * must carry no 'vector' pose - the track is skipped there and the GLB
 * leaf is posed only as the pelvis delta (vectorDelta). If a clip object
 * still has a vector pose, the tear is back: refuse it. */
function vectorTearGuard(bannonClip) {
  if (!bannonClip || !Array.isArray(bannonClip.keys))
    return { ok: false, reason: 'vectorTearGuard needs a retargeted clip {keys:[...]}' };
  for (let i = 0; i < bannonClip.keys.length; i++) {
    const pose = bannonClip.keys[i].pose || {};
    if (Object.prototype.hasOwnProperty.call(pose, 'vector'))
      return { ok: false, reason: "vector track posed in key " + i + " - tear risk; retarget must skip it" };
    if (Object.prototype.hasOwnProperty.call(pose, 'J_Opponent'))
      return { ok: false, reason: "J_Opponent posed in key " + i + " - never a slot source" };
  }
  return { ok: true, keysChecked: bannonClip.keys.length,
    vectorDeltaFrames: Array.isArray(bannonClip.vectorDelta) ? bannonClip.vectorDelta.length : 0,
    note: 'vector track skipped; GLB vector leaf follows pelvis delta only' };
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { PAIRED, pairedSlot, applySlotOnce, vectorTearGuard };
}
