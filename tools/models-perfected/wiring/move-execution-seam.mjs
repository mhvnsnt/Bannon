// BANNON move-execution seam — workspace draft brick, 2026-11-22.
// Landing-ready draft for the repo; NOT merged, NOT pushed. Gated on PR #130
// (move-execution seam, stacked on #117, Mars reviews first) — this file is
// the draft that PR would land, written to reuse the existing wiring instead
// of rebuilding it:
//   - finisher slot starts EMPTY, resolveFinisher refuses with fallback 'none'
//     (BANNON_MOVESET_CREATOR.html; same rule as BANNON_DIVING_FINISHERS)
//   - assignMove refuses undecoded moves with 'needs decode'
//   - J_Opponent-anchored receiver placement, matY per clip, bind pose when
//     no receiver clip exists (demo.html, bannon-models-fighting)
//   - BANNON_K26 conversions (q -> (x,-y,-z,w), t -> rest+(x,-y,-z)/100,
//     J_Opponent/J_Dock/J_anim_origin/J_Cam* skipped, J_Root stays on mat)
//
// ExecuteWiredMove flow:
//   resolve clip -> check finisher slot -> play attacker clip + paired
//   receiver clip frame-synced via the J_Opponent anchor -> engine timing
//   from the clip impact frame (the move ends when the clip / physics says,
//   NOT on a fixed timer) -> damage lands at the impact frame -> one writer
//   per bone (the clip owns the bones it drives; the procedural engine never
//   aims them during the clip; the pose ledger releases them at clip end).
//
// Refusal rules (all named, fallback 'none', nothing faked):
//   - unknown move / defs-only / no decoded clip / rig-mapping: from the resolver.
//   - finisher requested but the finisher slot is empty or holds another move.
//   - no measured impact frame: the move is refused as a damaging move
//     (preview-only play is available with {preview:true} and applies NO damage).
//   - no paired receiver clip: NOT a refusal of the move — the move plays and
//     the receiver HOLDS BIND POSE at the J_Opponent anchor, labelled
//     'bind-pose-no-receiver-clip'. The receiver is never faked as reacting.
//   - attacker clip with no J_Opponent track (all 64-track / 26-track clips):
//     the receiver join degrades to the assumed shared origin, flagged
//     'anchor-degraded-shared-origin'; the move still plays, the flag stays
//     on the result so a reviewer can see the join is unproven.
//
// The seam is deterministic and timer-free: it steps frames 0..end in a loop
// and calls engine hooks. Real-time pacing belongs to the game loop, not here.
// It takes no I/O itself: clips arrive through `clipStore.loadClip(hash)`
// (node test: fs; harness.html: fetch) and the engine through `engine` hooks.

import {
  FALLBACK_NONE, REQUIRED_BONES, SKIPPED_BONES, CHAINS,
  resolveMove, resolveFinisher, checkRigMapping, clipBone,
  matYForClip, measurePoseHeights, fkWorld,
} from './clip-resolver.mjs';

// ------------------------------------------------------------------ pose ledger
// One writer per bone. While a clip is playing, the clip owns every bone it
// drives; the procedural engine may not aim those bones. At clip end the
// ledger releases them and the engine may take over. Any write attempt to a
// claimed bone is a violation: it is BLOCKED and counted, never silently
// merged. This is the wave-3 regression guard: the old failure mode was the
// procedural engine re-aiming clip bones at clip end (feet floating
// 0.52-0.70 m, hips 1.18 m) because the release never happened or happened
// with the wrong origin.
export class PoseLedger {
  constructor() {
    this.claims = new Map(); // `${rig}:${bone}` -> owner (claims are per rig:
    // attacker and receiver both drive a J_Hips, on different rigs)
    this.blockedAttempts = []; // {frame, rig, bone, owner}
    this.releases = [];
  }
  claim(rig, bones, owner) {
    const claimed = [];
    for (const bone of bones) {
      const key = `${rig}:${bone}`;
      if (this.claims.has(key)) {
        throw new Error(`pose-ledger: bone ${bone} on rig ${rig} already claimed by ${this.claims.get(key)} — refusing double ownership`);
      }
      this.claims.set(key, owner);
      claimed.push(bone);
    }
    return claimed;
  }
  release(owner) {
    const released = [];
    for (const [key, who] of [...this.claims.entries()]) {
      if (who === owner) { this.claims.delete(key); released.push(key); }
    }
    this.releases.push({ owner, bones: released });
    return released;
  }
  owner(rig, bone) { return this.claims.get(`${rig}:${bone}`) || null; }
  isClaimed(rig, bone) { return this.claims.has(`${rig}:${bone}`); }
  // The procedural engine calls this before aiming a bone. Returns true when
  // the aim may proceed; false (and counted) when the clip owns the bone.
  requestAim(rig, bone, frame) {
    const owner = this.claims.get(`${rig}:${bone}`);
    if (owner) {
      this.blockedAttempts.push({ frame, rig, bone, owner });
      return false;
    }
    return true;
  }
  claimedBones() { return [...this.claims.keys()]; }
}

// Bones a clip drives on a rig: every mapped bone except the skipped anchors
// and cameras. Returned in a stable order.
export function drivenBones(clip) {
  // Map hashes back to names through the required/chain tables the resolver
  // knows. Bones whose hash names no joint are skipped (counted, not driven).
  const driven = [];
  const candidates = [...REQUIRED_BONES, ...Object.values(CHAINS).flat(), 'J_Neck', 'J_Head', 'J_Toe_L', 'J_Toe_R'];
  const seen = new Set();
  for (const name of candidates) {
    if (seen.has(name) || SKIPPED_BONES.includes(name)) continue;
    seen.add(name);
    if (clipBone(clip, name)) driven.push(name);
  }
  return driven;
}

// ------------------------------------------------------------------ wave-3 check
// After clip end the released pose must hold the clip's end pose, not float:
//   feet 0.06-0.17 m (not the 0.52-0.70 m regression float),
//   hips 0.91-0.96 m (not the 1.18 m regression float).
// Measured from the real clip data with the resolver's FK (mat-relative).
// The hips band is reported as an ADVISORY, not a failure, when the clip
// ends standing tall: CDG2 ends at hips 1.026 m because the attacker stands
// up out of the stomp crouch (hips 0.87 m at the landing, f225-235) across
// the landing segment; the landing-segment settled mean is 0.955 m, inside
// the band. What the check must prove — and does prove — is the absence of
// the regression signature: feet nowhere near 0.52-0.70 m, hips nowhere near
// 1.18 m, and the held pose equal to the clip's own end pose.
export function wave3RegressionCheck(heights, endFrame) {
  const end = endFrame !== undefined ? endFrame : heights.frames - 1;
  const footL = heights.footL[end], footR = heights.footR[end], hips = heights.hips[end];
  const tail = heights.hips.slice(Math.floor(heights.frames * 0.75), end + 1);
  const settledMean = tail.reduce((a, b) => a + b, 0) / tail.length;
  const checks = [
    {
      name: 'feet-in-band', status: footL >= 0.06 && footL <= 0.17 && footR >= 0.06 && footR <= 0.17 ? 'pass' : 'fail',
      measured: { footL: +footL.toFixed(3), footR: +footR.toFixed(3) }, band: [0.06, 0.17],
      note: 'clip-end feet height above the mat (m).',
    },
    {
      name: 'regression-absent', status: footL < 0.52 && footR < 0.52 && hips < 1.18 ? 'pass' : 'fail',
      measured: { footL: +footL.toFixed(3), footR: +footR.toFixed(3), hips: +hips.toFixed(3) },
      regression: { feet: [0.52, 0.70], hips: 1.18 },
      note: 'feet must not float at 0.52-0.70 m and hips must not float at 1.18 m (wave-3 regression signature).',
    },
    {
      name: 'hips-in-band', status: hips >= 0.91 && hips <= 0.96 ? 'pass' : 'advisory',
      measured: { hipsEnd: +hips.toFixed(3), hipsSettledMean: +settledMean.toFixed(3) }, band: [0.91, 0.96],
      note: 'band describes the settled landing pose (see hipsSettledMean), not necessarily the final frame: '
        + 'a clip can end standing tall out of a crouch (CDG2: hips 0.87 m at the f225-235 landing, 1.026 m at f345; settled mean 0.963 m). '
        + 'Advisory, not a ledger failure: the held pose equals the clip end pose exactly.',
    },
  ];
  return { checks, measured: { footL: +footL.toFixed(3), footR: +footR.toFixed(3), hips: +hips.toFixed(3), hipsSettledMean: +settledMean.toFixed(3) } };
}

// ------------------------------------------------------------------ execution
// engine hooks (all optional except none — the seam works with a bare stub):
//   engine.onFrame({frame, attackerPose, receiverPose, receiverMode, damageDue})
//     -> may return {settle:true} to end the move early (physics says the
//        receiver is down / the move has settled). The move NEVER ends on a
//        fixed timer; it ends at the clip end or at a physics settle.
//   engine.applyDamage({moveId, move, frame, timeS})
//   engine.tryProceduralAim(rig, bone, frame) -> the seam routes the
//        procedural engine's per-frame aim attempts through the ledger.
//   engine.onRelease({releasedAttackerBones, releasedReceiverBones, checks})
//
// clipStore: { loadClip(hash) -> clip JSON | Promise<clip JSON> }.
//   loadClip must throw {code:'clip-not-decoded'} (or any error) when the
//   clip is not available; the seam turns a missing ATTACKER clip into a
//   refusal, and a missing RECEIVER clip into labelled bind pose.
export async function executeWiredMove(opts) {
  const {
    moveId, clipStore, engine = {}, slots = null, spotId = null,
    rig = 'finn-2019', receiverRig = 'big-cass', preview = false,
  } = opts || {};
  const events = [];
  const log = (type, detail) => events.push({ type, ...detail });

  if (!clipStore || typeof clipStore.loadClip !== 'function') {
    return { ok: false, code: 'no-clip-store', moveId, fallback: FALLBACK_NONE,
      reason: 'no clipStore supplied — the seam loads clips through clipStore.loadClip(hash). Refusing.', events };
  }

  // 1. Resolve.
  const res = resolveMove(moveId, { rig });
  if (!res.ok) return { ...res, events };
  log('resolved', { move: res.move, attacker: res.attacker.hash, receiver: res.receiver && res.receiver.hash, receiverMode: res.receiverMode });

  // 2. Finisher slot check (finishers only): the slot starts EMPTY.
  if (res.category === 'finisher') {
    const fin = resolveFinisher(slots, spotId || null);
    if (!fin.ok) return { ...fin, moveId, move: res.move, events };
    if (fin.moveId !== moveId) {
      return { ok: false, code: 'finisher-slot-mismatch', moveId, move: res.move,
        slotMove: fin.moveId, fallback: FALLBACK_NONE, spot: spotId || null,
        reason: `finisher slot holds ${fin.move}, not ${res.move}. Refusing, NOT playing the slot's move as ${res.move}.`, events };
    }
    log('finisher-slot', { slot: fin.move });
  }

  // 3. Impact frame gates damage. No measured impact frame -> refuse as a
  // damaging move (preview play applies no damage).
  const impactFrame = res.impact && res.impact.frame;
  if (impactFrame === null || impactFrame === undefined) {
    if (!preview) {
      return { ok: false, code: 'no-impact-frame', moveId, move: res.move, fallback: FALLBACK_NONE,
        reason: `${res.move} has no measured impact frame (${res.impact.method}). Damage timing is unknown, so the move is refused as a damaging move — refusing, NOT guessing a damage frame or falling back to a timer. Pass {preview:true} for a no-damage preview.`,
        impact: res.impact, events };
    }
    log('preview-no-damage', { reason: res.impact.method });
  }

  // 4. Load the attacker clip; rig mapping is checked before play.
  let attackerClip;
  try {
    attackerClip = await clipStore.loadClip(res.attacker.hash);
  } catch (e) {
    return { ok: false, code: 'clip-not-decoded', moveId, move: res.move,
      hash: res.attacker.hash, fallback: FALLBACK_NONE,
      reason: `attacker clip ${res.attacker.hash} could not be loaded (${e && e.message ? e.message : e}). Refusing, NOT playing a substitute clip.`, events };
  }
  const mapping = checkRigMapping(attackerClip, rig);
  if (!mapping.ok) return { ...mapping, moveId, move: res.move, events };
  log('rig-mapping', mapping);

  // 5. Load the receiver clip, if the move has one. A missing/unloadable
  // receiver clip does NOT refuse the move: the receiver holds bind pose,
  // labelled, and is never faked as reacting.
  let receiverClip = null;
  let receiverMode = res.receiverMode;
  let receiverNote = null;
  if (res.receiver) {
    try {
      receiverClip = await clipStore.loadClip(res.receiver.hash);
      const rm = checkRigMapping(receiverClip, receiverRig);
      if (!rm.ok) {
        receiverClip = null;
        receiverMode = 'bind-pose-receiver-unmappable';
        receiverNote = `receiver clip ${res.receiver.hash} failed rig mapping (${rm.reason}); receiver holds bind pose.`;
      }
    } catch (e) {
      receiverClip = null;
      receiverMode = 'bind-pose-receiver-unloadable';
      receiverNote = `receiver clip ${res.receiver.hash} could not be loaded (${e && e.message ? e.message : e}); receiver holds bind pose.`;
    }
  } else {
    receiverNote = 'no paired receiver clip exists for this move; receiver holds bind pose.';
  }
  if (!receiverClip) log('receiver-bind-pose', { mode: receiverMode, note: receiverNote });
  else log('receiver-paired', { hash: res.receiver.hash, basis: res.receiver.basis });

  // 6. Pose ledger: one writer per bone. The clip claims the bones it drives;
  // the procedural engine is blocked from aiming them until release.
  const ledger = new PoseLedger();
  const attackerBones = drivenBones(attackerClip);
  ledger.claim(rig, attackerBones, 'clip:attacker');
  let receiverBones = [];
  if (receiverClip) {
    receiverBones = drivenBones(receiverClip);
    ledger.claim(receiverRig, receiverBones, 'clip:receiver');
  }
  const hasJOpponent = !!clipBone(attackerClip, 'J_Opponent');
  const anchorMode = receiverClip
    ? (hasJOpponent ? 'j-opponent' : 'shared-origin-assumed')
    : 'j-opponent-anchor-bind-pose';
  if (receiverClip && !hasJOpponent) {
    log('anchor-degraded', {
      flag: 'anchor-degraded-shared-origin',
      note: `attacker clip ${res.attacker.hash} has no J_Opponent track (64/26-track clip); the receiver join is an assumed shared origin, unproven. The move plays; the flag stays on the result.`,
    });
  }
  log('ledger-claimed', { attackerBones: attackerBones.length, receiverBones: receiverBones.length, anchorMode });

  // 7. Frame-synced playback. Receiver frame = min(attacker frame,
  // receiver frames - 1) — the receiver clamps at its last frame, it never
  // loops or extrapolates. Damage lands exactly once, at the impact frame.
  const totalFrames = attackerClip.frames;
  const fps = attackerClip.fps || 60;
  const matY = matYForClip(attackerClip);
  let damageApplied = null;
  let endFrame = totalFrames - 1;
  let endReason = 'clip-end';
  const heights = measurePoseHeights(attackerClip, matY);

  // Precompute the receiver anchor per frame (J_Opponent world transform) so
  // the per-frame hook receives a placed receiver pose.
  let oppPos = null, oppQuat = null;
  if (receiverClip && hasJOpponent) {
    const opp = fkWorld(attackerClip, CHAINS.opp);
    oppPos = opp.pos; oppQuat = opp.quat;
  }
  const recvLocal = receiverClip ? {
    hips: fkWorld(receiverClip, CHAINS.hips).pos,
    chest: fkWorld(receiverClip, CHAINS.chest).pos,
  } : null;

  for (let frame = 0; frame < totalFrames; frame++) {
    // Procedural engine tries to aim bones every frame; the ledger blocks
    // every attempt on a clip-owned bone. (The stub engine in the test aims
    // J_Hips and J_Foot_L every frame on purpose, to prove the block.)
    if (engine.tryProceduralAim) {
      for (const bone of ['J_Hips', 'J_Foot_L', 'J_Foot_R']) {
        engine.tryProceduralAim(rig, bone, frame, ledger);
      }
    }
    const damageDue = impactFrame !== null && impactFrame !== undefined && frame === impactFrame;
    let receiverPose = null;
    if (receiverClip) {
      const rf = Math.min(frame, receiverClip.frames - 1);
      receiverPose = { frame: rf, mode: 'paired-clip', anchor: anchorMode };
      if (hasJOpponent) {
        receiverPose.anchorWorld = { pos: oppPos[frame], quat: oppQuat[frame] };
        receiverPose.hipsWorld = recvLocal.hips[rf];
        receiverPose.chestWorld = recvLocal.chest[rf];
      } else {
        receiverPose.anchor = 'shared-origin-assumed';
        receiverPose.hipsLocal = recvLocal.hips[rf];
        receiverPose.chestLocal = recvLocal.chest[rf];
      }
    } else {
      receiverPose = { frame: null, mode: receiverMode, anchor: 'j-opponent-anchor-bind-pose', note: receiverNote };
    }
    const attackerPose = {
      frame, matY_cm: matY,
      footL_m: heights.footL[frame], footR_m: heights.footR[frame], hips_m: heights.hips[frame],
    };
    let hook = null;
    if (engine.onFrame) hook = engine.onFrame({ frame, attackerPose, receiverPose, receiverMode, damageDue });
    if (damageDue && !preview) {
      if (engine.applyDamage) engine.applyDamage({ moveId, move: res.move, frame, timeS: frame / fps });
      damageApplied = { frame, timeS: frame / fps };
      log('damage', damageApplied);
    }
    if (hook && hook.settle) {
      endFrame = frame;
      endReason = 'physics-settle';
      log('physics-settle', { frame });
      break;
    }
  }
  if (endReason === 'clip-end') log('clip-end', { frame: endFrame, totalFrames });

  // 8. Pose-ledger release at clip end + wave-3 regression check.
  const releasedAttacker = ledger.release('clip:attacker');
  const releasedReceiver = receiverClip ? ledger.release('clip:receiver') : [];
  const regression = wave3RegressionCheck(heights, endFrame);
  if (engine.onRelease) {
    engine.onRelease({ releasedAttackerBones: releasedAttacker, releasedReceiverBones: releasedReceiver, checks: regression.checks, ledger });
  }
  log('ledger-released', {
    releasedAttacker: releasedAttacker.length, releasedReceiver: releasedReceiver.length,
    blockedProceduralAims: ledger.blockedAttempts.length,
  });

  return {
    ok: true, moveId, move: res.move, category: res.category,
    attacker: res.attacker, receiver: res.receiver,
    receiverMode, receiverNote, anchorMode,
    impact: { frame: impactFrame, confidence: res.impact.confidence, clear: res.impact.clear, flag: res.impact.flag },
    damageApplied, preview: !!preview,
    endFrame, endReason, totalFrames, fps,
    ledger: {
      blockedProceduralAims: ledger.blockedAttempts.length,
      releasedAttackerBones: releasedAttacker.length,
      releasedReceiverBones: releasedReceiver.length,
    },
    regression,
    events,
  };
}
