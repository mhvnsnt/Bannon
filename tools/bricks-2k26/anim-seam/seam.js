/* BANNON move-execution seam v2 — clip-driven impact, dives, submissions (v2.0.0).
 *
 * Extends bannon-fix-sweep-100/move_execution_seam.js (v1, PR #130's
 * workspace seam: moveTimeline / executeMove / pairedFrame / locomotionState).
 * v1 is required, not copied: this file requires it and adds the libraries
 * on top, so v1's fail-closed rules stay in force.
 *
 * What v2 adds:
 *  1. STRIKE/SLAM LIBRARY (strike_slam_library.json, built by
 *     build_library.py from the moveset registry + impact_audit.json +
 *     paired_placements.json): all 27 decoded mod-pack moves with a
 *     clip-driven impact frame and a trust mark. 20 clean, 4 computed-rule
 *     (the paired moves), 3 contaminated, 8 defs-only with no clip at all.
 *     - trust 'clean' / 'computed-*': damage tick fires at the frame.
 *     - trust 'contaminated': the max-velocity frame sits within +/-2
 *       frames of a >20 cm root-jump splice (audit: 14 of 135 mod clips).
 *       The tick still fires - the move is playable - but the result
 *       carries warning 'CONTAMINATED_IMPACT' so it is never silently
 *       trusted. (CDG2's old f227 is the textbook case: the splice is
 *       f225; the real impact is f213 by feet-cross.)
 *     - trust 'missing' / no clip: NO damage tick, 'MISSING_IMPACT'
 *       (v1 behaviour). The seam never invents an impact frame.
 *  2. DIVE LIBRARY: clip-driven dives replace procedural poseDive for the
 *     moves that HAVE clips. VPW2 dives (Frog Splash 2FED f13, Shooting
 *     Star 2FE3 f11, Moonsault 2FDE f11, springboards 30D9-30E2 - all CLEAN
 *     per the audit, converter output has no splice mechanism) + the mod
 *     dives CDG2 f213 and Kamigoye f233. poseDive survives ONLY as an
 *     explicit refusal for moves with no dive clip: {ok:false,
 *     reason:'NO_DIVE_CLIP'} - a null clip is a refusal, never a
 *     stand-in animation (owner rule: no generic moves).
 *  3. SUBMISSION SPEC: poseHold / poseSub are specified, not faked.
 *     No submission clip is in hand anywhere in the workspace (no
 *     poseHold/poseSub data in any decoded clip, VPW2 set, or 2K19 bank
 *     in hand). The seam refuses submissions with
 *     'MISSING_SUBMISSION_CLIP' + the exact fetch spec (2K26 bank
 *     name-search for submission clips on the repo/VM, then decode).
 *     The spec records the two poses the engine needs so the fetch has
 *     a target: poseHold (attacker applying the hold, receiver trapped,
 *     crank >= resist x 0.8 to lock, PR #130 submissionStep net) and
 *     poseSub (receiver struggling / tapping / rope-crawl).
 *  4. LOCOMOTION: idle is WIRED since a sibling lane landed it while
 *     this lane ran (bannon-vpw2-batch, 2026-11-23 ~01:00 UTC): VPW2
 *     anim_1A92 -> VPW2_1A92.json, 10 frames, pelvis height constant
 *     0.9167 m, loop_gap 0 - and v1's locomotionState(0) now returns
 *     ok:true for idle. Walk/run slots are still EMPTY (no walk/run clip
 *     in hand anywhere in the workspace) and still refuse with the same
 *     fetch specs. This file re-exports v1's locomotionState, so it
 *     inherits the idle wiring automatically; nothing here overrides it.
 *
 * What still plays in a real match vs headless only: NOTHING new plays in
 * a live match from this brick alone. The brick is workspace code,
 * node --check clean, headless-tested (test.cjs). Landing into the repo
 * (branch -> PR -> muse/web-upgrade), splicing into BANNON_v150.html and
 * deploying is VM-lane work - the connector is text-only and cannot push
 * binaries or splice the 8 MB live HTML. PR #130 stays open (stacked on
 * #117); this brick is the implementation that lands under it.
 */
'use strict';
const fs = require('fs');
const path = require('path');
// v1 lives in the workspace at ../bannon-fix-sweep-100/; in the repo it is
// landed co-located as ./move_execution_seam.js (same file, verbatim).
// Either location works; neither is silently substituted.
let seamV1 = null;
for (const cand of ['../bannon-fix-sweep-100/move_execution_seam.js', './move_execution_seam.js']) {
  try { seamV1 = require(cand); break; } catch (e) { /* try next */ }
}
if (!seamV1) throw new Error('move_execution_seam.js (v1, PR #130 workspace seam) not found in ../bannon-fix-sweep-100/ or ./ - cannot build seam v2');

const LIB = JSON.parse(fs.readFileSync(path.join(__dirname, 'strike_slam_library.json'), 'utf8'));
const PAIRED = require('./paired_placement.js').PAIRED;

const LIBRARY = {};
for (const m of LIB.moves) LIBRARY[m.move] = m;

const DIVE_LIBRARY = {
  // VPW2 dives: converter output, no splice mechanism, audit CLEAN.
  'frog-splash': { clip: 'VPW2_2FED', motion_id: 0x2FED, frames: 15, impactFrame: 13, trust: 'clean', source: 'VPW2' },
  'shooting-star-press': { clip: 'VPW2_2FE3', motion_id: 0x2FE3, frames: 13, impactFrame: 11, trust: 'clean', source: 'VPW2' },
  'moonsault': { clip: 'VPW2_2FDE', motion_id: 0x2FDE, frames: 14, impactFrame: 11, trust: 'clean', source: 'VPW2' },
  'springboard-dropkick': { clip: 'VPW2_30D9', motion_id: 0x30D9, frames: 46, impactFrame: 31, trust: 'clean', source: 'VPW2' },
  'springboard-missile-dropkick': { clip: 'VPW2_30DA', motion_id: 0x30DA, frames: 35, impactFrame: 22, trust: 'clean', source: 'VPW2' },
  'springboard-kneel-kick': { clip: 'VPW2_30DB', motion_id: 0x30DB, frames: 36, impactFrame: 21, trust: 'clean', source: 'VPW2' },
  'springboard-shoulder': { clip: 'VPW2_30DC', motion_id: 0x30DC, frames: 22, impactFrame: 14, trust: 'clean', source: 'VPW2' },
  'springboard-sky-high': { clip: 'VPW2_30DD', motion_id: 0x30DD, frames: 37, impactFrame: 23, trust: 'clean', source: 'VPW2' },
  'springboard-tope': { clip: 'VPW2_30DE', motion_id: 0x30DE, frames: 24, impactFrame: 10, trust: 'clean', source: 'VPW2' },
  'springboard-leg-drop': { clip: 'VPW2_30E0', motion_id: 0x30E0, frames: 37, impactFrame: 17, trust: 'clean', source: 'VPW2' },
  'springboard-elbowdrop': { clip: 'VPW2_30DF', motion_id: 0x30DF, frames: 116, impactFrame: 96, trust: 'clean', source: 'VPW2' },
  'rebound-moonsault': { clip: 'VPW2_30E1', motion_id: 0x30E1, frames: 21, impactFrame: 15, trust: 'clean', source: 'VPW2' },
  'rebound-elbow': { clip: 'VPW2_30E2', motion_id: 0x30E2, frames: 22, impactFrame: 14, trust: 'clean', source: 'VPW2' },
  // Mod-pack dives, clip-driven (paired placements).
  'coup-de-grace-2': { clip: '3F4D42E950B75DE4', motion_id: 54889, frames: 346, usableFrames: 225, impactFrame: 213, trust: 'computed-feet-cross', source: '2K26-modpack' },
  'kamigoye': { clip: 'E19FE150CC7A0B29', motion_id: 55256, frames: 411, usableFrames: 411, impactFrame: 233, trust: 'computed-receiver-hips', source: '2K26-modpack' },
};

const SUBMISSION_SPEC = {
  poseHold: {
    purpose: 'attacker applying the submission hold; receiver trapped in it',
    needsClip: 'a 2K26 submission-hold clip (attacker + receiver pair) - NONE in hand',
    lockRule: 'submissionStep net: crank >= resist x 0.8 locks the hold (PR #130)',
    fetch: 'On the repo/VM: name-search the 2K26 bank manifests (selection-all-verified.json / clip-catalog.json) for submission holds, decode hits with the AnimIT harness, land as <clip_hash>.json. No clip in the workspace substitutes.',
  },
  poseSub: {
    purpose: 'receiver struggling in the hold / tapping out / crawling to the ropes',
    needsClip: 'the matching receiver clip for the same submission - NONE in hand',
    fetch: 'Same bank search as poseHold (receiver half of the pair). Rope-break crawl comes from the 2K14 recomp per the diving-finishers caveats, not from a 2K26 clip.',
  },
  status: 'MISSING_SUBMISSION_CLIP',
};

function libraryMove(moveName) {
  const m = LIBRARY[moveName];
  if (!m) return { ok: false, error: "no move '" + moveName + "' in the strike/slam library" };
  return { ok: true, move: m };
}

/* Execute one frame of a library move with trust-aware impact.
 * clip: {clip_id, frames, fps, dur_s, peak_m_per_s} - impact_frame and
 * trust come from the library entry, not from the caller. */
function executeLibraryMove(moveName, frame) {
  const m = LIBRARY[moveName];
  if (!m) return { ok: false, error: "no move '" + moveName + "' in the library" };
  if (!m.primary_clip)
    return { ok: false, error: 'MISSING_CLIP: ' + moveName + ' is defs-only - no clip in hand, move refused' };
  const clip = { clip_id: m.primary_clip, frames: m.usableFrames || m.frames, fps: 60,
                 dur_s: (m.usableFrames || m.frames) / 60,
                 impact_frame: (m.impact_frame === null || m.impact_frame === undefined) ? null : m.impact_frame,
                 peak_m_per_s: null };
  const r = seamV1.executeMove(clip, frame);
  if (!r.ok) return r;
  if (m.impact_trust === 'contaminated' && r.phase === 'impact')
    r.warning = 'CONTAMINATED_IMPACT: impact frame ' + m.impact_frame + ' sits within +/-2 frames of a >20cm root-jump splice - tick fires, frame not silently trusted';
  if (m.impact_trust === 'contaminated' && r.phase !== 'impact')
    r.impactTrust = 'contaminated';
  if (String(m.impact_trust).indexOf('computed') === 0) r.impactTrust = m.impact_trust;
  return r;
}

function diveMove(diveName) {
  const d = DIVE_LIBRARY[diveName];
  if (!d) return { ok: false, reason: 'NO_DIVE_CLIP: no dive clip for "' + diveName + '" - procedural poseDive is refused, not used as a stand-in',
                   fetch: 'Decode a dive clip for this move (2K26 bank name-search, or the VPW2 dive set) and add it to DIVE_LIBRARY.' };
  return { ok: true, dive: diveName, clip: d.clip, motion_id: d.motion_id,
           frames: d.frames, usableFrames: d.usableFrames || d.frames,
           impactFrame: d.impactFrame, impactTrust: d.trust, source: d.source };
}

function submissionMove() {
  return { ok: false, reason: 'MISSING_SUBMISSION_CLIP: no poseHold/poseSub clip in hand',
           poseHold: SUBMISSION_SPEC.poseHold, poseSub: SUBMISSION_SPEC.poseSub };
}

module.exports = {
  seamV1, LIBRARY, DIVE_LIBRARY, SUBMISSION_SPEC,
  libraryMove, executeLibraryMove, diveMove, submissionMove,
  locomotionState: seamV1.locomotionState, LOCOMOTION: seamV1.LOCOMOTION,
  pairedFrame: seamV1.pairedFrame, PAIRED_MOVES: seamV1.PAIRED_MOVES,
  moveTimeline: seamV1.moveTimeline, executeMove: seamV1.executeMove,
};
