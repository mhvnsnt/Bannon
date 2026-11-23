// BANNON clip resolver — workspace draft brick, 2026-11-22.
// Landing-ready draft for the repo; NOT merged, NOT pushed.
//
// Given a move id (from MOVESET_CREATOR_MOVES.json, 35 moves) it resolves to
// decoded clip JSON(s) by hash. It REFUSES with a named reason code — never a
// generic fallback — when:
//   - the move is unknown                       -> 'unknown-move'
//   - the move is defs-only (8 moves: .move + adefs only, reuses stock 2K26
//     clips by ID; no .clip files shipped)      -> 'defs-only'
//   - no decoded clip JSON exists for the move  -> 'no-decoded-clip'
//   - the clip's tracks do not map to the target rig (a REQUIRED bone has no
//     track, or the rig is unknown)             -> 'rig-mapping' / 'rig-unknown'
// Every refusal carries fallback:'none', exactly like the moveset creator's
// assignMove ('needs decode') and resolveFinisher (finisher slot starts
// EMPTY). Nothing here invents a clip: defs-only stock motion ids are listed
// as unresolved, and the resolver never substitutes another move's clip.
//
// Sources (verbatim, generated into resolver-data.mjs):
//   MOVESET_CREATOR_MOVES.json (35 moves, 27 decoded + 8 defs-only),
//   clips.json (bannon-models-fighting: longest-to-longest pairing, matY,
//   teleports), skeleton_ref_26.json (166-joint FNV-1a-64 name table),
//   decoded/raw (135 unique clip JSONs, verification 135/135 passed).
//
// Coordinate / clip facts reused from demo.html (bannon-models-fighting):
//   60 fps, cm, +X left, -Y up, -Z forward; t = offsets from rest local
//   translation; q = absolute local quaternions [w,x,y,z]; bone hashes are
//   FNV-1a-64 of the joint name. BANNON_K26 conversion (for the seam):
//   three_q = QD * q_clip * QD^-1 with QD = 180deg about X (x,y,z,w)=(1,0,0,0);
//   three_t = (x,-y,-z)/100; bone.position = rest + three_t.
//   J_Root stays on the mat; J_Opponent / J_Dock / J_anim_origin / J_Cam*
//   are skipped as driven bones (they are anchors, not body joints).
//   matY (clip-space cm of the mat) = median of J_Root Y over the last 25%
//   of frames, cross-checked vs J_Opponent Y at f0 (clips.json rule).
//
// Impact-frame detection (detectImpactFrame) works on real clip data with a
// small forward-kinematics pass over the leg/spine chains. Method, per move:
//   1. Segment cuts: 1-frame |dJ_Root Y| > 40 cm (the authored clips are
//      splices; CDG2 cuts at f175/f225, Rope Walk a000 at f190/f223, SSS at
//      f14, Stinger at f210/f211). The landing segment starts after the last
//      cut. Root-Y "steepest descent" is NOT impact — it is a cut.
//   2. Attacker-foot / receiver-body distance: FK world positions for
//      attacker feet/hips/chest and receiver hips/chest, receiver joined via
//      the attacker clip's J_Opponent anchor (or, when the attacker clip has
//      no J_Opponent track — all 64-track and 26-track clips — an ASSUMED
//      shared origin, flagged 'anchor-degraded'). Minimum over all
//      attacker-body -> receiver-body pairs per frame.
//   3. First attacker foot contact with mat level in the landing segment
//      (min-foot height < 15 cm — the foot bone sits ~8-10 cm above the
//      sole, so ~8 cm reads as sole contact). First contact, not the
//      absolute minimum: the absolute minimum can be a later step in the
//      cover (CDG2: right foot plants at 8.1 cm at f269, after the stomp).
//   4. Receiver hips-height drop onset (steepest single-frame drop of the
//      receiver hips world height). Recorded as a signal, NOT trusted blind:
//      for a downed receiver it gives nothing, and for the cross-slot CDG2
//      receiver it fires at f27 — the receiver clip falling from standing,
//      200 frames before the landing, not a reaction.
// Verdict rule: stem-matched receiver + a sharp V in the distance curve
// (min < 60% of the distance 40 frames either side) -> clear impact at the
// distance minimum. Otherwise first foot contact if sharp (feet above
// 100 cm before the contact, i.e. a real dive) -> best estimate, flagged
// not-clear. Otherwise the distance minimum -> best estimate, flagged
// not-clear. Contact range is <20 cm; NONE of the four staged moves reaches
// it, so only SSS is timed clearly — the other three are flagged NO CLEAR
// IMPACT FRAME in the table.

import { RESOLVER_DATA } from './resolver-data.mjs';

export const FALLBACK_NONE = 'none';
export const CONTACT_RANGE_CM = 20;
export const CUT_JUMP_CM = 40;

export const RIGS = {
  'finn-2019': {
    id: 'finn-2019', label: 'Finn Balor 2019 (attacker rig, demo)',
    joints: 177, nameTable: 'skeleton_ref_26.json (166 joints)',
    note: 'GLB carries 177 skin joints; the workspace name table covers 166. '
      + 'The 11 GLB-only joints are not verifiable from workspace data and are '
      + 'not assumed — the check covers the 166-name table.',
  },
  'big-cass': {
    id: 'big-cass', label: 'Big Cass (receiver rig, demo)',
    joints: 175, nameTable: 'skeleton_ref_26.json (166 joints)',
    note: 'GLB carries 175 skin joints; same 166-name-table limitation as Finn.',
  },
};

// Bones a clip MUST drive for the seam to play it on a rig. (J_Opponent is
// deliberately NOT required: 64-track and 26-track clips have no J_Opponent
// track, and the seam degrades to the shared-origin join instead of refusing
// the whole move. J_FootIK tracks are all-zero t in the decoded data and are
// not required either.)
export const REQUIRED_BONES = [
  'J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest',
  'J_Leg_L', 'J_Leg_R', 'J_Knee_L', 'J_Knee_R', 'J_Foot_L', 'J_Foot_R',
];

// FK chains (bone order root -> tip). Rest translations come from
// skeleton_ref_26.json via resolver-data.mjs, verbatim.
export const CHAINS = {
  hips: ['J_Root', 'J_Hips'],
  chest: ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest'],
  footL: ['J_Root', 'J_Hips', 'J_Leg_L', 'J_Knee_L', 'J_Foot_L'],
  footR: ['J_Root', 'J_Hips', 'J_Leg_R', 'J_Knee_R', 'J_Foot_R'],
  toeL: ['J_Root', 'J_Hips', 'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L'],
  toeR: ['J_Root', 'J_Hips', 'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R'],
  opp: ['J_Root', 'J_Opponent'],
  head: ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head'],
};

// Bones the clip must NEVER drive as body joints (BANNON_K26 rule): anchors
// and cameras are skipped when applying a clip to a rig.
export const SKIPPED_BONES = [
  'J_Opponent', 'J_Dock', 'J_anim_origin', 'J_Cam_Offset',
  'J_Cam1', 'J_Cam1_fov', 'J_Cam2', 'J_Cam2_fov',
];

// The one unmapped track every decoded clip carries. It names no joint in
// skeleton_ref_26.json; it is skipped and counted, never a refusal reason.
export const UNMAPPED_TRACK_HASH = '9A7CE19BAA54C278';

// ---------------------------------------------------------------- FNV-1a-64
export function fnv1a64(str) {
  let h = 0xcbf29ce484222325n;
  for (const b of new TextEncoder().encode(str)) {
    h ^= BigInt(b);
    h = (h * 0x100000001b3n) & 0xffffffffffffffffn;
  }
  return h.toString(16).toUpperCase().padStart(16, '0');
}

// ------------------------------------------------------------------ quaternions
// Quaternions are [w, x, y, z], matching the decoded clip layout.
export function qmul(a, b) {
  const [aw, ax, ay, az] = a, [bw, bx, by, bz] = b;
  return [
    aw * bw - ax * bx - ay * by - az * bz,
    aw * bx + ax * bw + ay * bz - az * by,
    aw * by - ax * bz + ay * bw + az * bx,
    aw * bz + ax * by - ay * bx + az * bw,
  ];
}
export function qnorm(q) {
  const l = Math.hypot(q[0], q[1], q[2], q[3]) || 1;
  return [q[0] / l, q[1] / l, q[2] / l, q[3] / l];
}
export function qrot(q, v) {
  const [w, x, y, z] = q, [vx, vy, vz] = v;
  const tx = 2 * (y * vz - z * vy), ty = 2 * (z * vx - x * vz), tz = 2 * (x * vy - y * vx);
  return [vx + w * tx + (y * tz - z * ty), vy + w * ty + (z * tx - x * tz), vz + w * tz + (x * ty - y * tx)];
}

// BANNON_K26 conversion, clip space -> three.js space (Y-up, metres).
// q -> (x,-y,-z,w) conjugated by QD = 180deg about X; t -> rest+(x,-y,-z)/100.
// Kept as pure functions so the seam and the headless test can use them
// without three.js.
export function convertClipQ([qw, qx, qy, qz]) {
  // QD=(1,0,0,0) in (x,y,z,w); QD * q * QD^-1 with q=(qx,qy,qz,qw).
  // Conjugation by 180deg about X negates the y and z components.
  return { x: qx, y: -qy, z: -qz, w: qw };
}
export function convertClipT([tx, ty, tz], rest) {
  return {
    x: rest[0] + tx / 100,
    y: rest[1] + -ty / 100,
    z: rest[2] + -tz / 100,
  };
}

// ------------------------------------------------------------------ clip access
export function clipBone(clip, jointName) {
  const want = fnv1a64(jointName);
  return (clip.bones || []).find((b) => b.hash === want) || null;
}
export function clipBoneHashes(clip) {
  return new Set((clip.bones || []).map((b) => b.hash));
}

// matY (cm, clip space) for a clip: median of J_Root Y over the last 25% of
// frames — the clips.json rule. Falls back to 0 when no J_Root track exists.
export function matYForClip(clip) {
  const root = clipBone(clip, 'J_Root');
  if (!root || !root.t || root.t.length === 0) return 0;
  const tail = root.t.slice(Math.floor(root.t.length * 0.75)).map((t) => t[1]).sort((a, b) => a - b);
  return tail[Math.floor(tail.length / 2)];
}

// Segment cuts: frames where |dJ_Root Y| between consecutive frames exceeds
// CUT_JUMP_CM. Returns the cut frame indices (the first frame AFTER the jump).
export function segmentCuts(clip) {
  const root = clipBone(clip, 'J_Root');
  if (!root || !root.t) return [];
  const cuts = [];
  for (let f = 1; f < root.t.length; f++) {
    if (Math.abs(root.t[f][1] - root.t[f - 1][1]) > CUT_JUMP_CM) cuts.push(f);
  }
  return cuts;
}

// ------------------------------------------------------------------ rig mapping
export function checkRigMapping(clip, rigId) {
  const rig = RIGS[rigId];
  if (!rig) {
    return {
      ok: false, code: 'rig-unknown', rig: rigId, fallback: FALLBACK_NONE,
      reason: `unknown rig '${rigId}' — refusing, NOT guessing a rig mapping.`,
    };
  }
  if (!clip || !clip.ok || !Array.isArray(clip.bones)) {
    return {
      ok: false, code: 'rig-mapping', rig: rigId, fallback: FALLBACK_NONE,
      reason: 'clip data is missing or failed verification (ok !== true) — refusing.',
    };
  }
  const hashes = clipBoneHashes(clip);
  const missingRequired = REQUIRED_BONES.filter((name) => !hashes.has(fnv1a64(name)));
  // Mapped = the hash names a joint in the full 166-joint skeleton_ref_26
  // name table (RESOLVER_DATA.jointNames). The one unmapped track every
  // decoded clip carries (9A7CE19BAA54C278) names no joint there.
  const jointHashes = new Set((RESOLVER_DATA.jointNames || []).map((n) => fnv1a64(n)));
  const unmapped = [...hashes].filter((h) => !jointHashes.has(h));
  if (missingRequired.length > 0) {
    return {
      ok: false, code: 'rig-mapping', rig: rigId, fallback: FALLBACK_NONE,
      reason: `clip ${clip.clip_hash} does not map to rig ${rigId}: required `
        + `bone(s) ${missingRequired.join(', ')} have no track — refusing, NOT playing a partial rig.`,
      missingRequired, mapped: hashes.size - unmapped.length, unmapped,
    };
  }
  return {
    ok: true, rig: rigId, mapped: hashes.size - unmapped.length,
    unmapped, tracks: hashes.size, hasJOpponent: hashes.has(fnv1a64('J_Opponent')),
  };
}

// ------------------------------------------------------------------ resolution
export function findMove(moveId) {
  return RESOLVER_DATA.moves.find((m) => m.id === moveId) || null;
}
export function listMoves() {
  return RESOLVER_DATA.moves.map((m) => ({
    id: m.id, move_name: m.move_name, status: m.status, category: m.category,
    motion_id: m.motion_id, attacker_hash: m.attacker_hash,
    receiver_hash: m.receiver_hash, receiver_basis: m.receiver_basis,
  }));
}

// resolveMove: the resolver. `clip` (optional) is loaded clip JSON for the
// resolved attacker — when supplied, rig mapping is checked now; when
// omitted, mapping is deferred to the seam (which always checks before play).
// Returns {ok:true, ...} or {ok:false, code, reason, fallback:'none', ...}.
export function resolveMove(moveId, opts = {}) {
  const rigId = opts.rig || 'finn-2019';
  const move = findMove(moveId);
  if (!move) {
    return {
      ok: false, code: 'unknown-move', moveId, fallback: FALLBACK_NONE,
      reason: `unknown move '${moveId}' — no such move in MOVESET_CREATOR_MOVES.json. Refusing, NOT falling back to a generic move.`,
    };
  }
  if (move.status === 'defs-only' || !move.attacker_hash) {
    return {
      ok: false, code: 'defs-only', moveId, move: move.move_name,
      stock_motion_id: move.stock_motion_id, fallback: FALLBACK_NONE,
      reason: `${move.move_name} is defs-only: no .clip files shipped, it reuses `
        + `stock 2K26 clip(s) by ID (motion ${move.stock_motion_id}); no decoded clip is in hand. `
        + `Refusing, NOT inventing a clip and NOT falling back to a generic move.`,
    };
  }
  if (!move.decoded_clip_hashes || move.decoded_clip_hashes.length === 0) {
    return {
      ok: false, code: 'no-decoded-clip', moveId, move: move.move_name,
      motion_id: move.motion_id, fallback: FALLBACK_NONE,
      reason: `${move.move_name} (motion ${move.motion_id}) has no decoded clip JSON in hand. Refusing, NOT falling back to a generic move.`,
    };
  }
  const impact = RESOLVER_DATA.impact[moveId] || null;
  const base = {
    ok: true, moveId, move: move.move_name, pack: move.pack,
    category: move.category, motion_id: move.motion_id,
    attacker: {
      hash: move.attacker_hash, frames: move.attacker_frames,
      tracks: move.attacker_tracks, basis: move.attacker_basis,
      note: move.attacker_note || null,
      path: `decoded/raw/${move.attacker_hash}.json`,
      hasJOpponent: move.has_j_opponent,
    },
    receiver: move.receiver_hash ? {
      hash: move.receiver_hash, frames: move.receiver_frames,
      basis: move.receiver_basis,
      path: `decoded/raw/${move.receiver_hash}.json`,
    } : null,
    receiverMode: move.receiver_hash ? 'paired-clip' : 'bind-pose-no-receiver-clip',
    decoded_clip_hashes: move.decoded_clip_hashes,
    impact: impact ? {
      frame: impact.frame, method: impact.method, confidence: impact.confidence,
      clear: impact.clear, flag: impact.flag, signals: impact.signals,
    } : { frame: null, method: 'not-measured', confidence: 'none', clear: false,
      flag: 'Impact frame not measured for this move (only the 4 staged moves were measured). Damage timing must be measured before this move is used in a match.', signals: {} },
  };
  if (opts.clip) {
    const mapping = checkRigMapping(opts.clip, rigId);
    if (!mapping.ok) return { ...mapping, moveId, move: move.move_name };
    base.rigMapping = mapping;
  }
  return base;
}

// resolveFinisher: mirrors BANNON_MOVESET_CREATOR.resolveFinisher. The
// finisher slot starts EMPTY (null) and stays empty until a DECODED finisher
// is assigned. `slots` is { finisher: moveId|null }. Never falls back.
export function resolveFinisher(slots, spotId) {
  const finisherId = slots ? slots.finisher : null;
  if (!finisherId) {
    return {
      ok: false, code: 'no-finisher-assigned', fallback: FALLBACK_NONE, spot: spotId || null,
      reason: 'no finisher assigned — finisher slot is EMPTY. Refusing, NOT falling back to a generic move.',
    };
  }
  const move = findMove(finisherId);
  if (!move) {
    return {
      ok: false, code: 'unknown-move', moveId: finisherId, fallback: FALLBACK_NONE, spot: spotId || null,
      reason: 'finisher slot points at an unknown move — refusing.',
    };
  }
  if (move.status !== 'decoded' || !move.attacker_hash) {
    return {
      ok: false, code: 'needs-decode', move: move.move_name, fallback: FALLBACK_NONE, spot: spotId || null,
      reason: `finisher ${move.move_name} needs decode — no decoded clip JSON yet. Refusing, NOT falling back to a generic move.`,
    };
  }
  return {
    ok: true, moveId: move.id, move: move.move_name, spot: spotId || null,
    attacker_hash: move.attacker_hash, receiver_hash: move.receiver_hash,
  };
}

// ------------------------------------------------------------------ forward kinematics
// fkWorld(clip, chain): world positions (clip space, cm) of the chain tip for
// every frame. Local transform per bone = T(rest + t_clip) * R(q_clip); the
// clip q is absolute-local, so no rest-rotation table is needed for tracked
// bones. A bone with no track holds rest (t=0, q=identity) and is reported.
export function fkWorld(clip, chain) {
  const frames = clip.frames;
  const rest = RESOLVER_DATA.rest;
  const pos = Array.from({ length: frames }, () => [0, 0, 0]);
  const quat = Array.from({ length: frames }, () => [1, 0, 0, 0]);
  const missing = [];
  for (const name of chain) {
    const bone = clipBone(clip, name);
    if (!bone) { missing.push(name); continue; }
    const r = rest[name] || [0, 0, 0];
    for (let f = 0; f < frames; f++) {
      const t = bone.t[f], q = qnorm(bone.q[f]);
      const local = [r[0] + t[0], r[1] + t[1], r[2] + t[2]];
      const rotated = qrot(quat[f], local);
      pos[f] = [pos[f][0] + rotated[0], pos[f][1] + rotated[1], pos[f][2] + rotated[2]];
      quat[f] = qnorm(qmul(quat[f], q));
    }
  }
  return { pos, quat, missing };
}

function dist3(a, b) {
  return Math.hypot(a[0] - b[0], a[1] - b[1], a[2] - b[2]);
}

// measurePoseHeights(clip, matYcm): foot/hips heights above the mat in
// metres, per frame, from FK. height = (matY - worldY) / 100 (clip space:
// down is +Y, the mat sits at Y = matY).
export function measurePoseHeights(clip, matYcm) {
  const matY = matYcm !== undefined ? matYcm : matYForClip(clip);
  const footL = fkWorld(clip, CHAINS.footL).pos;
  const footR = fkWorld(clip, CHAINS.footR).pos;
  const hips = fkWorld(clip, CHAINS.hips).pos;
  const frames = clip.frames;
  const out = { matY_cm: matY, frames, footL: [], footR: [], hips: [], minFoot: [] };
  for (let f = 0; f < frames; f++) {
    const fl = (matY - footL[f][1]) / 100;
    const fr = (matY - footR[f][1]) / 100;
    out.footL.push(fl); out.footR.push(fr);
    out.hips.push((matY - hips[f][1]) / 100);
    out.minFoot.push(Math.min(fl, fr));
  }
  return out;
}

// ------------------------------------------------------------------ impact detection
// detectImpactFrame(attackerClip, receiverClip|null, opts):
//   opts.join: 'via-opponent' (default when the attacker clip has a
//     J_Opponent track) or 'shared-origin' (64/26-track clips).
//   opts.stemMatched: true when the receiver is a bracket-stem match.
// Returns {frame, method, confidence, clear, flag, signals:{...}}.
// The recorded IMPACT table in resolver-data.mjs is authoritative for the 4
// staged moves (measured with this same math in Python); this function
// recomputes the signals from whatever clip data it is handed, so the
// headless test can cross-check recomputation against the table.
export function detectImpactFrame(attackerClip, receiverClip, opts = {}) {
  const frames = attackerClip.frames;
  const matY = opts.matY_cm !== undefined ? opts.matY_cm : matYForClip(attackerClip);
  const cuts = segmentCuts(attackerClip);
  const landingStart = cuts.length ? cuts[cuts.length - 1] : 0;

  const attFootL = fkWorld(attackerClip, CHAINS.footL).pos;
  const attFootR = fkWorld(attackerClip, CHAINS.footR).pos;
  const attHips = fkWorld(attackerClip, CHAINS.hips).pos;
  const attChest = fkWorld(attackerClip, CHAINS.chest).pos;
  const heights = measurePoseHeights(attackerClip, matY);

  // Foot-height signal: the FIRST frame in the landing segment where a sole
  // reaches mat level (min-foot height < 15 cm). First contact, not the
  // absolute minimum: the absolute minimum can be a later step in the cover
  // (CDG2: footR plants at 8.1 cm at f269, long after the stomp lands).
  // footMaxBefore is the highest the feet get before that contact — a sharp
  // descent (dive) reads >100 cm; a running splash reads <20 cm (Stinger).
  let footFirstContact = null, footFirstContactCm = null;
  let footAbsMinFrame = landingStart, footAbsMin = Infinity;
  for (let f = landingStart; f < frames; f++) {
    const cm = heights.minFoot[f] * 100;
    if (cm < footAbsMin) { footAbsMin = cm; footAbsMinFrame = f; }
    if (footFirstContact === null && cm < 15) { footFirstContact = f; footFirstContactCm = cm; }
  }
  const footMaxBefore = footFirstContact === null ? 0
    : Math.max(...heights.minFoot.slice(0, footFirstContact).map((v) => v * 100), 0);
  const footSharp = footFirstContact !== null && footMaxBefore > 100;

  const signals = {
    matY_cm: matY, segmentCuts: cuts, landingSegmentStart: landingStart,
    footHeightFirstContactFrame: footFirstContact,
    footHeightFirstContactCm: footFirstContactCm === null ? null : +footFirstContactCm.toFixed(1),
    footHeightAbsMinFrame: footAbsMinFrame, footHeightAbsMinCm: +footAbsMin.toFixed(1),
    footHeightMaxBeforeCm: +footMaxBefore.toFixed(1), footHeightSharp: footSharp,
    minDistCm: null, minDistFrame: null, minDistPair: null, distSharp: false,
    receiverHipsDropFrame: null, receiverHipsDropCmPerFrame: null,
  };

  let receiverWorld = null;
  let join = 'none';
  if (receiverClip) {
    const rFrames = receiverClip.frames;
    const idx = (f) => Math.min(f, rFrames - 1);
    const recvLocal = {
      hips: fkWorld(receiverClip, CHAINS.hips).pos,
      chest: fkWorld(receiverClip, CHAINS.chest).pos,
    };
    if (opts.join === 'shared-origin' || !clipBone(attackerClip, 'J_Opponent')) {
      join = 'shared-origin-assumed';
      receiverWorld = {
        hips: Array.from({ length: frames }, (_, f) => recvLocal.hips[idx(f)]),
        chest: Array.from({ length: frames }, (_, f) => recvLocal.chest[idx(f)]),
      };
    } else {
      join = 'via-opponent';
      const opp = fkWorld(attackerClip, CHAINS.opp);
      receiverWorld = {
        hips: Array.from({ length: frames }, (_, f) => {
          const lp = recvLocal.hips[idx(f)];
          const rotated = qrot(opp.quat[f], lp);
          return [opp.pos[f][0] + rotated[0], opp.pos[f][1] + rotated[1], opp.pos[f][2] + rotated[2]];
        }),
        chest: Array.from({ length: frames }, (_, f) => {
          const lp = recvLocal.chest[idx(f)];
          const rotated = qrot(opp.quat[f], lp);
          return [opp.pos[f][0] + rotated[0], opp.pos[f][1] + rotated[1], opp.pos[f][2] + rotated[2]];
        }),
      };
    }
    signals.join = join;
    // Minimum over attacker-body -> receiver-body pairs, per frame.
    const attParts = { footL: attFootL, footR: attFootR, hips: attHips, chest: attChest };
    const recvParts = { hips: receiverWorld.hips, chest: receiverWorld.chest };
    let best = Infinity, bestFrame = null, bestPair = null;
    const perFrameMin = new Array(frames).fill(Infinity);
    for (let f = 0; f < frames; f++) {
      for (const [ak, ap] of Object.entries(attParts)) {
        for (const [rk, rp] of Object.entries(recvParts)) {
          const d = dist3(ap[f], rp[f]);
          if (d < perFrameMin[f]) perFrameMin[f] = d;
          if (d < best) { best = d; bestFrame = f; bestPair = `${ak}->receiver ${rk}`; }
        }
      }
    }
    signals.minDistCm = +best.toFixed(1);
    signals.minDistFrame = bestFrame;
    signals.minDistPair = bestPair;
    const lo = perFrameMin[Math.max(0, bestFrame - 40)];
    const hi = perFrameMin[Math.min(frames - 1, bestFrame + 40)];
    signals.distSharp = best < 0.6 * Math.min(lo, hi);
    // Receiver hips-height drop onset: steepest single-frame drop of the
    // receiver hips world height (height above mat, metres -> cm/frame).
    let worst = 0, worstFrame = null;
    for (let f = 1; f < frames; f++) {
      const hPrev = (matY - receiverWorld.hips[f - 1][1]) / 100;
      const hNow = (matY - receiverWorld.hips[f][1]) / 100;
      const dH = (hNow - hPrev) * 100;
      if (dH < worst) { worst = dH; worstFrame = f - 1; }
    }
    signals.receiverHipsDropFrame = worstFrame;
    signals.receiverHipsDropCmPerFrame = +worst.toFixed(1);
  }

  const stemMatched = !!opts.stemMatched;
  if (receiverClip && stemMatched && signals.distSharp) {
    return {
      frame: signals.minDistFrame, confidence: 'medium', clear: true, flag: null,
      method: 'minimum over all attacker-body -> receiver-body FK distances, '
        + `${signals.join} join, true slot-matched pair; sharp V in the distance curve`,
      signals,
    };
  }
  if (footSharp) {
    return {
      frame: footFirstContact, confidence: 'low', clear: false,
      flag: 'NO CLEAR IMPACT FRAME: first foot contact is the best estimate, but '
        + (receiverClip
          ? 'the receiver distance minimum disagrees or never reaches contact range (<20 cm).'
          : 'no paired receiver clip exists to confirm contact.'),
      method: 'first attacker foot contact with mat level in the post-cut landing segment',
      signals,
    };
  }
  if (receiverClip && signals.minDistFrame !== null) {
    return {
      frame: signals.minDistFrame, confidence: 'low', clear: false,
      flag: 'NO CLEAR IMPACT FRAME: distance minimum sits on a flat plateau (no V-shaped dip) '
        + 'and never reaches contact range (<20 cm).',
      method: 'attacker-body -> receiver-body closest approach (plateau, not an event)',
      signals,
    };
  }
  return {
    frame: null, confidence: 'none', clear: false,
    flag: 'NO IMPACT FRAME: no paired receiver clip and no sharp foot-height signal.',
    method: 'none — no signal',
    signals,
  };
}

// Summary counts, for the log and the harness.
export function resolverSummary() {
  const moves = RESOLVER_DATA.moves;
  const resolved = moves.filter((m) => m.attacker_hash);
  const refused = moves.filter((m) => !m.attacker_hash);
  return {
    total: moves.length,
    resolved: resolved.length,
    refused: refused.length,
    refusedDefsOnly: refused.filter((m) => m.status === 'defs-only').length,
    refusedMoves: refused.map((m) => ({ id: m.id, move: m.move_name, stock_motion_id: m.stock_motion_id })),
    withReceiver: resolved.filter((m) => m.receiver_hash).length,
    withoutReceiver: resolved.filter((m) => !m.receiver_hash).length,
    withJOpponent: resolved.filter((m) => m.has_j_opponent).length,
    withoutJOpponent: resolved.filter((m) => !m.has_j_opponent).length,
  };
}
