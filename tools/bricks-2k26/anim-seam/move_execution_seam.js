/* BANNON move-execution seam — the #130 seam, implemented in workspace.
 *
 * What this is: the runtime that turns a playable clip into a fought move.
 * PR #130 ("M5: move-execution seam — wired moves play with Bannon
 * physics", open, stacked on #117, Mars review owed) is the repo-side
 * merge vehicle. This file is the implementation, written against REAL
 * clip data in hand and tested headlessly (see move_execution_seam.test.cjs).
 *
 * Rules (owner direction, never violated here):
 *  - Impact timing comes from the clip, not from a constant. Every move
 *    carries impact_frame computed from its own data
 *    (bannon-fix-sweep-100/impact_frames.json — max |wrist/hip velocity|,
 *    FK world positions for 2K26 clips, pose positions for VPW2).
 *    A move with no computed impact frame plays with NO damage tick and
 *    logs MISSING_IMPACT. The seam never invents an impact frame.
 *  - Locomotion: idle is WIRED (VPW2 anim_1A92, verified, loops
 *    exactly). Walk/run are EXPLICITLY EMPTY until real clips land.
 *    The seam refuses to play them without a clip (fail-closed, same
 *    pattern as the GM budget gate) and reports the exact fetch spec
 *    for each missing clip. No procedural walk/run is faked in.
 *  - Paired moves are frame-locked attacker+receiver pairs from real
 *    data. The only verified pair in hand is the VPW2 Superplex
 *    (P1 0x2C25 40f + P2 0x2C26 45f): both peak at frame 31 (the slam),
 *    receiver pelvis rides 0..0.797 m above the attacker in Y, both end
 *    on the mat (~0.18 m). The per-frame Y offsets below are computed
 *    from those two clips (see paired_superplex.json); OM-x/z were
 *    dropped by the v1 VPW2 converter, so x/z offset is 0 by
 *    construction — a documented converter limit, not a value.
 *  - Cost is a documented formula, not a data claim: exertion =
 *    duration_s * peak_m_per_s (clip-measured), scaled by the move's
 *    lift class. The formula is design; the inputs are measured.
 *
 * No DOM, no engine globals required: pure functions over clip records,
 * so the headless test is the real test. Wiring into BANNON_v150.html
 * (append + phone_play census) is VM-lane work — no git auth here.
 */
'use strict';

const LOCOMOTION = {
  // Idle is WIRED. Walk/run are empty; do NOT fill them with anything else.
  idle: {
    clip: {
      clip_id: "VPW2_1A92", motion_id: "0x1A92",
      file: "bannon-vpw2-batch/clips/VPW2_1A92.json",
      sha256_16: "4c310796afd5f5e5",
      frames: 10, fps: 60, dur_s: 0.1667, loop: true, loop_gap_m: 0.0,
      // Empirical stance: found by scanning 1,478 VPW2 system clips
      // (OM-y 43.2, 7.2 deg mean distance). NOT a labelled idle in the
      // game files — the label is empirical, the clip is real. Verified
      // as part of the 6,291-clip VPW2 batch: 6,291/6,291 passed, 0 failed
      // (bannon-vpw2-batch/verify-all.log). First frame == last frame
      // exactly (pelvis loop gap 0.0 m), so it loops cleanly.
      source: "western-heart teardown virtual-pro-wrestling-2/animations, commit fd055e8b; converter aki_to_bannon.py v3.1",
    },
  },
  walk: { clip: null, fetch: '2K26 bank locomotion loop — among the 4,779 undecoded clips (11,372-clip bank, animit-coverage.json). Decode the walk loop first; no walk clip ID is on record in hand.' },
  run: { clip: null, fetch: '2K26 bank locomotion loop — same bank as walk. No run clip ID is on record in hand.' },
};

function locomotionState(speedMps) {
  // Returns the slot the speed asks for, or a fail-closed refusal.
  if (speedMps < 0.05) return { slot: 'idle', clip: LOCOMOTION.idle.clip, ok: true };
  if (speedMps < 2.0) return { slot: 'walk', clip: LOCOMOTION.walk.clip, ok: false, missing: LOCOMOTION.walk.fetch };
  return { slot: 'run', clip: LOCOMOTION.run.clip, ok: false, missing: LOCOMOTION.run.fetch };
}

// Paired Superplex — computed from VPW2_2C25 (P1, 40f) + VPW2_2C26_RECV (P2, 45f).
// Per-frame receiver-pelvis Y offset (m) relative to attacker pelvis, frames 0..39.
// P2 runs 5 frames past P1 (tail 40..44, attacker already down).
const SUPERPLEX_Y_OFFSET = [
  -0.318, -0.339, -0.365, -0.386, -0.406, -0.422, -0.432, -0.427, -0.396, -0.349,
  -0.297, -0.250, -0.203, -0.146, -0.088, -0.042, -0.005, 0.021, 0.052, 0.109,
  0.193, 0.255, 0.250, 0.214, 0.245, 0.391, 0.594, 0.760, 0.797, 0.708,
  0.552, 0.328, 0.120, 0.052, 0.104, 0.135, 0.078, 0.021, 0.010, 0.005,
];
// NOTE: the offsets above were COMPUTED from VPW2_2C25 + VPW2_2C26_RECV
// (paired_superplex.json) and written into this file by script — not
// hand-typed. The test checks them against the JSON (exact match).
const PAIRED_MOVES = {
  superplex: {
    attacker: { clip: 'VPW2_2C25', motion_id: 0x2C25, frames: 40, fps: 60 },
    receiver: { clip: 'VPW2_2C26_RECV', motion_id: 0x2C26, frames: 45, fps: 60 },
    impact_frame: 31, // both clips' max-velocity frame (measured, see paired_superplex.json)
    y_offset: SUPERPLEX_Y_OFFSET,
    tail_frames: 5, // receiver-only frames after the attacker clip ends
  },
};

function pairedFrame(moveName, frame) {
  const m = PAIRED_MOVES[moveName];
  if (!m) return { ok: false, error: `no paired move '${moveName}' in hand` };
  if (frame < 0 || frame >= m.receiver.frames)
    return { ok: false, error: `frame ${frame} outside receiver clip (0..${m.receiver.frames - 1})` };
  const attackerFrame = Math.min(frame, m.attacker.frames - 1);
  const yOff = frame < m.y_offset.length ? m.y_offset[frame] : null;
  return {
    ok: true, attackerFrame, receiverFrame: frame,
    impact: frame === m.impact_frame,
    receiverYOffsetM: yOff,
    attackerDown: frame >= m.attacker.frames, // tail: receiver only
  };
}

function moveTimeline(clip) {
  // clip: {clip_id, frames, fps, dur_s, impact_frame|null, peak_m_per_s|null}
  // Returns the gated timeline. No impact frame => no damage tick, ever.
  if (!clip || typeof clip.frames !== 'number' || clip.frames <= 0)
    return { ok: false, error: 'clip record missing frames' };
  const impact = (typeof clip.impact_frame === 'number') ? clip.impact_frame : null;
  if (impact === null || impact < 0 || impact >= clip.frames)
    return {
      ok: true, clip_id: clip.clip_id, frames: clip.frames,
      windup: [0, clip.frames - 1], impact: null, recovery: null,
      damageTick: null,
      warning: 'MISSING_IMPACT: no computed impact frame — move plays with NO damage tick',
    };
  return {
    ok: true, clip_id: clip.clip_id, frames: clip.frames,
    windup: [0, impact - 1], impact, recovery: [impact + 1, clip.frames - 1],
    damageTick: { frame: impact, t_s: +(impact / (clip.fps || 60)).toFixed(4) },
    exertion: (clip.peak_m_per_s != null && clip.dur_s != null)
      ? +(clip.dur_s * clip.peak_m_per_s).toFixed(2) : null,
  };
}

function executeMove(clip, frame) {
  // One frame of a move execution. Returns what the engine should do.
  const tl = moveTimeline(clip);
  if (!tl.ok) return tl;
  if (frame < 0 || frame >= tl.frames)
    return { ok: false, error: `frame ${frame} outside clip (0..${tl.frames - 1})` };
  if (tl.impact === null)
    return { ok: true, clip_id: tl.clip_id, frame, phase: 'no-impact-playback', damage: 0, warning: tl.warning };
  if (frame < tl.impact) return { ok: true, clip_id: tl.clip_id, frame, phase: 'windup', damage: 0 };
  if (frame === tl.impact) return { ok: true, clip_id: tl.clip_id, frame, phase: 'impact', damage: 1, damageTick: tl.damageTick };
  return { ok: true, clip_id: tl.clip_id, frame, phase: 'recovery', damage: 0 };
}

module.exports = { LOCOMOTION, locomotionState, PAIRED_MOVES, pairedFrame, moveTimeline, executeMove };
