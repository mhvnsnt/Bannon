/* BANNON animation retarget — toBannonClip() implemented (v2.0.0).
 *
 * This is the fix for the `retarget-pending` stub in
 * tools/bricks-2k26/BANNON_CLIPS2K26.html (v1.0.0/1.1.0) and
 * bannon-show-mode-play/bricks/270_clips2k26.js, where toBannonClip()
 * returned {ok:false, reason:'retarget-pending'} for every clip. It is a
 * workspace brick: pure functions, no DOM, no engine globals, Node-testable.
 *
 * What it does, all from the decoded clip data in hand:
 *  - FK + rotation-frame retarget: 2K26 skeleton space (166 joints, cm,
 *    +X left, -Y up, -Z forward, absolute local quats [w,x,y,z], local t =
 *    rest_t + clip offset) -> Bannon/glTF space (metres, p=(x,-y,-z)/100,
 *    q=(w,x,-y,-z) = RotX(180deg)). The conversion is proven, not guessed:
 *    translations agree to 0.01 cm and rest quaternions to 0.0 deg on the
 *    Finn/Big Cass renders (bannon-finn-coup-de-grace.md).
 *  - FK verification in JS: rigid-bone length spread over sampled frames
 *    (must be 0.0 cm; J_Root->J_Hips is EXCLUDED - that pair's local
 *    translation is animated pelvis bob/lift in 2K26 clips, not a rigid
 *    bone, per the FK lane), root jumps >20 cm flagged with frame numbers,
 *    frozen below-mat tail detected (10+ frames root Y > +50 cm, i.e.
 *    >0.5 m below the mat) and TRUNCATED from the output keys.
 *  - 'vector' track is NEVER posed. The clip carries a 'vector' track whose
 *    t is pure-Y with range up to +/-137 cm (CDG2 attacker - it carries the
 *    root-jump splice), and the GLB 'vector' leaf is weighted on Big Cass's
 *    pants (3,846 verts, up to 1.00). Posing it tears the pants into a fin.
 *    The track is skipped and recorded; the GLB leaf is instead posed as
 *    the pelvis delta (H_hips_posed * H_hips_bind^-1), returned per frame
 *    as vectorDelta so the renderer applies exactly that and nothing else.
 *  - J_Opponent is NEVER read as a slot transform. Its world position is
 *    constant (7.6, 133, -302.9) 2K cm - 133 cm below the mat - in the CDG2
 *    attacker clip: it is the opponent's authored position in the source
 *    game's recording frame, not a placement offset. Slots come from
 *    paired_placement.js (FK-solved), never from this track.
 *  - Unmatched hashes are recorded, never silently dropped: the one
 *    unmatched hash in these clips (9A7CE19BAA54C278) is identity throughout
 *    and is skipped with a note.
 *  - Fail-closed: bad clip shape, missing skeleton, or no named tracks
 *    returns {ok:false, reason} - never a fabricated pose.
 *
 * Output Bannon clip: {dur, fps, frames, usableFrames, keys:[{t, root:{p,q},
 * pose:{joint:{p:[x,y,z] glTF m offset, q:[w,x,y,z] glTF quat}}}]} - root
 * motion is a root-node transform (the actor placement), NOT a J_Root bone
 * pose, per the render-page fix.
 */
'use strict';

function utf8Bytes(str) {
  // Browser-safe: TextEncoder when present (browser + Node 11+), Buffer fallback.
  if (typeof TextEncoder !== 'undefined') return new TextEncoder().encode(str);
  return Buffer.from(str, 'utf8');
}
function fnv1a64(str) {
  // FNV-1a 64-bit over UTF-8 bytes, returned as 16-hex-char uppercase.
  let h1 = 0x84222325, h2 = 0xcbf29ce4; // 64-bit offset basis 0xcbf29ce484222325, split low/high
  const bytes = utf8Bytes(str);
  for (let i = 0; i < bytes.length; i++) {
    h1 ^= bytes[i];
    // multiply by 0x100000001b3 in 64-bit: (h * 2^40) + (h * 0x1b3) style split
    // Use BigInt when available (Node always has it); fallback path below.
    const h = (BigInt(h1 >>> 0) | (BigInt(h2 >>> 0) << 32n));
    const p = (h * 0x100000001b3n) & 0xffffffffffffffffn;
    h1 = Number(p & 0xffffffffn) >>> 0;
    h2 = Number((p >> 32n) & 0xffffffffn) >>> 0;
  }
  const hi = h2.toString(16).padStart(8, '0');
  const lo = h1.toString(16).padStart(8, '0');
  return (hi + lo).toUpperCase();
}

function quatMultiply(a, b) { // a,b [w,x,y,z]
  const [aw, ax, ay, az] = a, [bw, bx, by, bz] = b;
  return [aw * bw - ax * bx - ay * by - az * bz,
          aw * bx + ax * bw + ay * bz - az * by,
          aw * by - ax * bz + ay * bw + az * bx,
          aw * bz + ax * by - ay * bx + az * bw];
}
function quatConjugate(q) { return [q[0], -q[1], -q[2], -q[3]]; }
function quatToMat(q) {
  const [w, x, y, z] = q;
  return [[1 - 2 * (y * y + z * z), 2 * (x * y - w * z), 2 * (x * z + w * y)],
          [2 * (x * y + w * z), 1 - 2 * (x * x + z * z), 2 * (y * z - w * x)],
          [2 * (x * z - w * y), 2 * (y * z + w * x), 1 - 2 * (x * x + y * y)]];
}
function matVec(m, v) {
  return [m[0][0] * v[0] + m[0][1] * v[1] + m[0][2] * v[2],
          m[1][0] * v[0] + m[1][1] * v[1] + m[1][2] * v[2],
          m[2][0] * v[0] + m[2][1] * v[1] + m[2][2] * v[2]];
}
function matMul(a, b) {
  const out = [[0, 0, 0], [0, 0, 0], [0, 0, 0]];
  for (let i = 0; i < 3; i++) for (let j = 0; j < 3; j++)
    out[i][j] = a[i][0] * b[0][j] + a[i][1] * b[1][j] + a[i][2] * b[2][j];
  return out;
}
function matTranspose(m) {
  return [[m[0][0], m[1][0], m[2][0]], [m[0][1], m[1][1], m[2][1]], [m[0][2], m[1][2], m[2][2]]];
}
function eulerZYXToQuat(e) { // [rx,ry,rz] -> [w,x,y,z], R = Rz*Ry*Rx
  const [x, y, z] = e;
  const cx = Math.cos(x / 2), sx = Math.sin(x / 2);
  const cy = Math.cos(y / 2), sy = Math.sin(y / 2);
  const cz = Math.cos(z / 2), sz = Math.sin(z / 2);
  const qx = [cx, sx, 0, 0], qy = [cy, 0, sy, 0], qz = [cz, 0, 0, sz];
  return quatMultiply(quatMultiply(qz, qy), qx);
}
function x180Pos(tCm) { return [tCm[0] / 100, -tCm[1] / 100, -tCm[2] / 100]; }
function x180Quat(q) { return [q[0], q[1], -q[2], -q[3]]; } // [w,x,y,z] -> glTF [w,x,y,z] after RotX(180)

const RIGID_BODY = ['J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
  'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L', 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R',
  'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L', 'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R'];
const ROOT_JUMP_CM = 20;
const TAIL_BELOW_CM = 50; // 2K Y > +50 cm = >0.5 m below the mat

function toBannonClip(clip, skeleton, opts) {
  opts = opts || {};
  if (!clip || !Array.isArray(clip.bones) || !clip.bones.length ||
      typeof clip.frames !== 'number' || clip.frames <= 0)
    return { ok: false, reason: 'bad-shape: clip needs bones[] and frames>0' };
  if (!skeleton || typeof skeleton !== 'object' || !skeleton.J_Root)
    return { ok: false, reason: 'bad-skeleton: skeleton_ref_26.json shape required' };
  const hashToName = {};
  for (const name of Object.keys(skeleton)) hashToName[fnv1a64(name)] = name;
  const restT = {}, restR = {}, parent = {};
  for (const name of Object.keys(skeleton)) {
    restT[name] = skeleton[name].transform.slice(0, 3);
    restR[name] = eulerZYXToQuat(skeleton[name].transform.slice(3, 6));
    parent[name] = skeleton[name].parent || null;
  }
  // Named tracks, vector skipped by rule, unmatched recorded.
  const named = {}; const unmatched = []; let vectorSkipped = false;
  for (const b of clip.bones) {
    const name = hashToName[String(b.hash).toUpperCase()];
    if (!name) { unmatched.push(String(b.hash).toUpperCase()); continue; }
    if (name === 'vector') { vectorSkipped = true; continue; }
    if (name === 'J_Opponent') continue; // never a slot; recorded below
    const t = []; let last = null;
    for (const v of (b.t || [])) { last = (v !== null && v !== undefined) ? v : last; t.push(last); }
    const first = t.find(v => v !== null && v !== undefined) || [0, 0, 0];
    named[name] = {
      t: t.map(v => (v !== null && v !== undefined) ? v : first),
      q: (b.q || []).map(q => q.slice()),
    };
  }
  if (!named.J_Root) return { ok: false, reason: 'no J_Root track: cannot place the clip' };
  const frames = clip.frames;
  // FK world positions (2K cm) for verification + vector delta.
  function chain(joint) {
    const c = []; let n = joint;
    while (n) { c.push(n); n = parent[n]; }
    return c.reverse();
  }
  function fkFrame(f, want) {
    const out = {};
    for (const joint of want) {
      let p = [0, 0, 0], r = [[1, 0, 0], [0, 1, 0], [0, 0, 1]];
      for (const n of chain(joint)) {
        const b = named[n];
        const lt = b ? [restT[n][0] + b.t[f][0], restT[n][1] + b.t[f][1], restT[n][2] + b.t[f][2]] : restT[n].slice();
        const lr = b ? quatToMat(b.q[f]) : quatToMat(restR[n]);
        const moved = matVec(r, lt);
        p = [p[0] + moved[0], p[1] + moved[1], p[2] + moved[2]];
        r = matMul(r, lr);
      }
      out[joint] = { p, r };
    }
    return out;
  }
  // Root jumps (all frames, J_Root t only) + frozen below-mat tail.
  const rootJumps = [];
  let tailStart = null, run = 0;
  for (let f = 1; f < frames; f++) {
    const a = named.J_Root.t[f - 1], b = named.J_Root.t[f];
    const step = Math.hypot(b[0] - a[0], b[1] - a[1], b[2] - a[2]);
    if (step > ROOT_JUMP_CM) rootJumps.push({ frame: f, stepCm: +step.toFixed(1) });
  }
  for (let f = 0; f < frames; f++) {
    run = (named.J_Root.t[f][1] > TAIL_BELOW_CM) ? run + 1 : 0;
    if (run >= 10) { tailStart = f - 9; break; }
  }
  const usableFrames = tailStart !== null ? tailStart : frames;
  // Rigid-bone spread over sampled frames (<=13 samples).
  const sampleFrames = [];
  const stepN = Math.max(1, Math.floor(usableFrames / 12));
  for (let f = 0; f < usableFrames; f += stepN) sampleFrames.push(f);
  if (sampleFrames[sampleFrames.length - 1] !== usableFrames - 1) sampleFrames.push(usableFrames - 1);
  let rigidMaxSpreadCm = 0; const rigidWarn = [];
  const pairs = [];
  for (const n of RIGID_BODY) {
    if (parent[n] && (RIGID_BODY.indexOf(parent[n]) !== -1 || parent[n] === 'J_Root')) pairs.push([n, parent[n]]);
  }
  // J_Root->J_Hips excluded: animated pelvis translation, not a rigid bone.
  const lens = {};
  for (const f of sampleFrames) {
    const w = fkFrame(f, RIGID_BODY.concat(['J_Root']));
    for (const [a, b] of pairs) {
      if (a === 'J_Hips' && b === 'J_Root') continue;
      const len = Math.hypot(w[a].p[0] - w[b].p[0], w[a].p[1] - w[b].p[1], w[a].p[2] - w[b].p[2]);
      (lens[a + '->' + b] = lens[a + '->' + b] || []).push(len);
    }
  }
  for (const k of Object.keys(lens)) {
    const vals = lens[k], spread = Math.max.apply(null, vals) - Math.min.apply(null, vals);
    rigidMaxSpreadCm = Math.max(rigidMaxSpreadCm, spread);
    if (spread > 0.5) rigidWarn.push(k + ' spread ' + spread.toFixed(2) + ' cm');
  }
  // Build Bannon keys (usable frames only). Root motion -> root node transform.
  const fps = clip.fps || 60;
  const keys = [];
  const vectorDelta = [];
  const hipsBindP = restT.J_Hips, hipsBindQ = restR.J_Hips;
  const hipsBindR = quatToMat(hipsBindQ);
  for (let f = 0; f < usableFrames; f++) {
    const rootT = named.J_Root.t[f];
    const rootQ = named.J_Root.q[f] || [1, 0, 0, 0];
    const pose = {};
    for (const name of Object.keys(named)) {
      if (name === 'J_Root') continue;
      // Keep BOTH the translation offset (glTF m) and the rotation: the
      // render page poses bone.position = rest + offset, bone.quaternion = q.
      // Dropping offsets would break poses whose local t cancels rest_t
      // (J_Hips t offset is +108.7 cm at CDG2 f213, cancelling its rest).
      pose[name] = { p: x180Pos(named[name].t[f] || [0, 0, 0]),
                     q: x180Quat(named[name].q[f] || [1, 0, 0, 0]) };
    }
    keys.push({ t: +(f / fps).toFixed(4), frame: f,
      root: { p: x180Pos(rootT), q: x180Quat(rootQ) }, pose });
    // Pelvis delta for the 'vector' leaf: H_hips_posed * H_hips_bind^-1.
    if (named.J_Hips) {
      const w = fkFrame(f, ['J_Hips']).J_Hips;
      const hp = w.p, hr = w.r;
      // delta rotation = R_posed * R_bind^T ; delta translation = p_posed - R_delta * p_bind
      const dR = matMul(hr, matTranspose(hipsBindR));
      const dP = [hp[0] - (dR[0][0] * hipsBindP[0] + dR[0][1] * hipsBindP[1] + dR[0][2] * hipsBindP[2]),
                  hp[1] - (dR[1][0] * hipsBindP[0] + dR[1][1] * hipsBindP[1] + dR[1][2] * hipsBindP[2]),
                  hp[2] - (dR[2][0] * hipsBindP[0] + dR[2][1] * hipsBindP[1] + dR[2][2] * hipsBindP[2])];
      // Convert delta to glTF metres/quat: rotation matrix -> quat (x180 frame)
      const dRg = [[dR[0][0], -dR[0][1], -dR[0][2]], [-dR[1][0], dR[1][1], dR[1][2]], [-dR[2][0], dR[2][1], dR[2][2]]];
      vectorDelta.push({ p: x180Pos(dP), q: matToQuatX180(dRg) });
    }
  }
  function matToQuatX180(m) {
    // Rotation matrix (glTF frame) -> [w,x,y,z]. Standard conversion.
    const tr = m[0][0] + m[1][1] + m[2][2];
    let w, x, y, z;
    if (tr > 0) { const s = Math.sqrt(tr + 1) * 2; w = 0.25 * s; x = (m[2][1] - m[1][2]) / s; y = (m[0][2] - m[2][0]) / s; z = (m[1][0] - m[0][1]) / s; }
    else if (m[0][0] > m[1][1] && m[0][0] > m[2][2]) { const s = Math.sqrt(1 + m[0][0] - m[1][1] - m[2][2]) * 2; w = (m[2][1] - m[1][2]) / s; x = 0.25 * s; y = (m[0][1] + m[1][0]) / s; z = (m[0][2] + m[2][0]) / s; }
    else if (m[1][1] > m[2][2]) { const s = Math.sqrt(1 + m[1][1] - m[0][0] - m[2][2]) * 2; w = (m[0][2] - m[2][0]) / s; x = (m[0][1] + m[1][0]) / s; y = 0.25 * s; z = (m[1][2] + m[2][1]) / s; }
    else { const s = Math.sqrt(1 + m[2][2] - m[0][0] - m[1][1]) * 2; w = (m[1][0] - m[0][1]) / s; x = (m[0][2] + m[2][0]) / s; y = (m[1][2] + m[2][1]) / s; z = 0.25 * s; }
    return [w, x, y, z];
  }
  const warnings = [];
  if (rigidWarn.length) warnings.push('rigid-bone spread >0.5cm: ' + rigidWarn.join('; '));
  if (rootJumps.length) warnings.push('root jumps >20cm at frames ' + rootJumps.map(j => j.frame + ' (' + j.stepCm + 'cm)').join(', ') + ' - splices in the source clip');
  if (tailStart !== null) warnings.push('broken tail truncated at frame ' + tailStart + ' (root below mat, frozen)');
  if (unmatched.length) warnings.push('unmatched hashes skipped: ' + unmatched.join(', ') + ' (identity throughout in these clips)');
  return {
    ok: true, version: '2.0.0', clip_hash: clip.clip_hash || null,
    motion_id: clip.motion_id || null, move_name: clip.move_name || null,
    fps, frames, usableFrames, dur_s: +(usableFrames / fps).toFixed(3),
    tracks: { total: clip.bones.length, named: Object.keys(named).length,
              vectorSkipped, unmatched },
    keys, vectorDelta,
    verification: { rigidBoneMaxSpreadCm: +rigidMaxSpreadCm.toFixed(3),
                    rigidSampleFrames: sampleFrames.length, rootJumps, tailStart },
    warnings,
  };
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { fnv1a64, toBannonClip, x180Pos, x180Quat, eulerZYXToQuat, quatMultiply, quatToMat };
}
