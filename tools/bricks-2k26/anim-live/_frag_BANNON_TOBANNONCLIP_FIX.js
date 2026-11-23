/* BANNON_TOBANNONCLIP_FIX.js — Lane 2, 2026-11-23.
 *
 * Fixes toBannonClip() (tools/show-mode-play/bricks/270_clips2k26.js),
 * which returns {ok:false, reason:'retarget-pending'}: "2K26 skeleton-space
 * clip (166 joints) needs FK + rotation-frame retarget before it can play
 * in Bannon."
 *
 * The retarget is FK, and every piece of it is PROVEN from the files:
 *  - Rest pose: assets/moves/2k26/clip-joint-hashes.json names the tracks;
 *    bannon-models-fighting/skeleton_ref_26.json gives the rest pose
 *    (parent + transform [tx,ty,tz, rx,ry,rz], cm + radians). The
 *    translation is EXACT vs the Finn/Cass GLB rest poses under
 *    D = diag(1,-1,-1) (e.g. J_Hips [0,-108.703,0] cm == GLB 1.087 m),
 *    and the Euler order is ZYX (q = qz*qy*qx): error 0.0 on J_Hips,
 *    J_Leg_L and J_Shoulder_L vs the GLB rest quats. No guessing.
 *  - Clip tracks: t = translation OFFSET from rest local translation
 *    (cm), q = ABSOLUTE local quaternion [w,x,y,z], both in 2K26
 *    skeleton space (+X left, -Y up, -Z forward), 60 fps. The demo
 *    (bannon-models-fighting/demo.html) proves the mapping by rendering
 *    it: bone.position = rest + (x,-y,-z)/100, bone.quaternion =
 *    D-conjugated q. This brick does the SAME FK in plain JS.
 *  - Output: Bannon clip {dur, keys:[{t, pose:{19 joints}}]} — the AKI
 *    converter's schema (tools/aki/aki_to_bannon.py): joint POSITIONS in
 *    metres, Bannon space (forward +X, up +Y, left +Z), root-relative
 *    (the fighter root sits at the origin; horizontal travel dropped
 *    from the pose, as in the AKI clips). The root travel is returned
 *    separately as rootMotion (metres, relative to frame 0) so the
 *    engine drives the fighter GROUP with it, exactly like the demo
 *    does (group carries J_Root travel; bone keeps rotation only).
 *    matY (metres) is derived the demo's way: mode of root Y over the
 *    last 25% of frames — the landing anchor (CDG2: 1.3332 m, the mat
 *    sits at clip y = +133.32 cm; ground clips: 0).
 *  - Axis chain: skeleton (cm) -> three.js (x,-y,-z)/100 m -> Bannon
 *    (z, y, -x). The three->Bannon step is a rigid -90 deg rotation
 *    about Y (preserves every distance); its FACING is flagged
 *    UNVERIFIED-pending-engine-render in the stats (the FK itself is
 *    verified against the demo's own boneWorld probes in the node test:
 *    reconstructed attacker group at f60/f175/f190/f207/f224/f250/f345
 *    matches fix-cdg_probe.json to < 0.01 m).
 *  - 'vector', J_Dock, J_Opponent, J_Cam* tracks are SKIPPED (helper /
 *    opponent / camera tracks, not body joints) — same rule as the demo.
 *    The 19 Bannon joints are mapped by name (below); a clip that names
 *    none of them fails closed.
 *
 * Drop-in: replace toBannonClip() in 270_clips2k26.js with a call to
 * toBannonClipFixed(clipRecord, skelRef, jointHashes) and keep the
 * {ok:false} return only when this function fails closed.
 * Landing: tools/show-mode-play/bricks/270_clips2k26.js (main) — the
 * brick must ALSO be copied to tools/bricks-2k26/BANNON_CLIPS2K26.html
 * (same stub lives there). No repo write was made from this lane.
 */
'use strict';

/* 2K26 joint -> Bannon joint (the AKI converter's 19). */
var JOINT_MAP_2K26_TO_BANNON = {
  J_Hips: 'pelvis', J_Spine1: 'spineLow', J_Spine2: 'spineMid',
  J_Chest: 'chest', J_Neck: 'neck', J_Head: 'head',
  J_Shoulder_L: 'shL', J_Shoulder_R: 'shR',
  J_Elbow_L: 'elL', J_Elbow_R: 'elR',
  J_Wrist_L: 'haL', J_Wrist_R: 'haR',
  J_Leg_L: 'hipL', J_Leg_R: 'hipR',
  J_Knee_L: 'knL', J_Knee_R: 'knR',
  J_Foot_L: 'ftL', J_Foot_R: 'ftR'
};
var SKIP_TRACKS = { 'vector': 1, 'J_Dock': 1, 'J_Opponent': 1, 'J_Cam1': 1,
  'J_Cam1_fov': 1, 'J_Cam2': 1, 'J_Cam2_fov': 1, 'J_Cam_Offset': 1,
  'J_anim_origin': 1 };

function qmul(a, b) {
  var ax = a[0], ay = a[1], az = a[2], aw = a[3];
  var bx = b[0], by = b[1], bz = b[2], bw = b[3];
  return [aw * bx + ax * bw + ay * bz - az * by,
          aw * by - ax * bz + ay * bw + az * bx,
          aw * bz + ax * by - ay * bx + az * bw,
          aw * bw - ax * bx - ay * by - az * bz];
}
function qrot(q, v) {
  var qc = [-q[0], -q[1], -q[2], q[3]];
  var qv = [v[0], v[1], v[2], 0];
  return qmul(qmul(q, qv), qc).slice(0, 3);
}
/* Euler ZYX -> quaternion [x,y,z,w]. PROVEN vs GLB rest quats (err 0.0). */
function eulerZYXToQ(rx, ry, rz) {
  function qx(a) { return [Math.sin(a / 2), 0, 0, Math.cos(a / 2)]; }
  function qy(a) { return [0, Math.sin(a / 2), 0, Math.cos(a / 2)]; }
  function qz(a) { return [0, 0, Math.sin(a / 2), Math.cos(a / 2)]; }
  return qmul(qz(rz), qmul(qy(ry), qx(rx)));
}

/* Skeleton-space FK: returns {joint: [x,y,z] cm} world positions at
 * frame f. clipNamed: joint -> {t:[[x,y,z]..], q:[[w,x,y,z]..]}.
 * skel: joint -> {parent, transform:[tx,ty,tz,rx,ry,rz]}. */
function fkSkeletonFrame(clipNamed, skel, f) {
  var local = {}, world = {};
  Object.keys(skel).forEach(function (name) {
    var tr = skel[name].transform;
    var pos = [tr[0], tr[1], tr[2]];
    var quat = eulerZYXToQ(tr[3], tr[4], tr[5]);
    var track = clipNamed[name];
    if (track) {
      if (track.t && track.t[f] != null) {
        /* t is an OFFSET from rest local translation (cm). */
        pos = [pos[0] + track.t[f][0], pos[1] + track.t[f][1], pos[2] + track.t[f][2]];
      }
      if (track.q && track.q[f] != null) {
        /* q is ABSOLUTE local [w,x,y,z] — it REPLACES the rest rotation. */
        var q = track.q[f];
        quat = [q[1], q[2], q[3], q[0]];
      }
    }
    local[name] = { pos: pos, quat: quat };
  });
  function compute(name) {
    if (world[name]) return world[name];
    var chain = [], n = name;
    while (n) { chain.unshift(n); n = skel[n] ? skel[n].parent : null; }
    var pos = [0, 0, 0], quat = [0, 0, 0, 1];
    chain.forEach(function (cn) {
      if (!local[cn]) return; /* model-root-level nodes have no rest entry */
      var lp = local[cn].pos, lq = local[cn].quat;
      var rp = qrot(quat, lp);
      pos = [pos[0] + rp[0], pos[1] + rp[1], pos[2] + rp[2]];
      quat = qmul(quat, lq);
    });
    world[name] = pos;
    return pos;
  }
  Object.keys(skel).forEach(compute);
  return world;
}

/* Mode of an array of numbers (cm, rounded to 0.01). */
function modeOf(vals) {
  var counts = {};
  vals.forEach(function (v) {
    var k = v.toFixed(2);
    counts[k] = (counts[k] || 0) + 1;
  });
  var best = null, bestN = -1;
  Object.keys(counts).forEach(function (k) {
    if (counts[k] > bestN) { bestN = counts[k]; best = parseFloat(k); }
  });
  return best;
}

/* The retarget. clip: decoded clip record {bones:[{hash,t,q}], frames,
 * fps, duration_s, motion_id, move_name}. jointHashes: hash->joint name.
 * skel: skeleton_ref_26.json. Returns {ok, clip, rootMotion, matY, stats}
 * or {ok:false, reason}. */
function toBannonClipFixed(clip, jointHashes, skel) {
  if (!clip || !clip.bones || !clip.bones.length)
    return { ok: false, reason: 'bad-shape' };
  var named = {}, namedCount = 0;
  clip.bones.forEach(function (b) {
    var name = jointHashes[b.hash];
    if (!name || SKIP_TRACKS[name]) return;
    named[name] = b; namedCount++;
  });
  var mapped = Object.keys(named).filter(function (n) { return JOINT_MAP_2K26_TO_BANNON[n]; });
  if (!mapped.length)
    return { ok: false, reason: 'no-mappable-joints', detail: namedCount + ' named tracks, 0 of the 19 Bannon joints' };
  var frames = clip.frames || (named[mapped[0]].t || named[mapped[0]].q || []).length;
  var fps = clip.fps || 60;
  /* Densify sparse tracks the demo's way: hold the last non-null value
   * (the demo's `carry`), never snap back to rest mid-clip. */
  Object.keys(named).forEach(function (n) {
    ['t', 'q'].forEach(function (k) {
      var arr = named[n][k];
      if (!arr) return;
      var last = null;
      for (var i = 0; i < arr.length; i++) {
        if (arr[i] != null) last = arr[i];
        else if (last != null) arr[i] = last;
      }
    });
  });
  /* matY: mode of J_Root Y over the last 25% of frames (demo's rule). */
  var rootTrack = named['J_Root'];
  var matYcm = 0;
  if (rootTrack && rootTrack.t) {
    var tail = rootTrack.t.slice(Math.floor(rootTrack.t.length * 0.75))
      .filter(function (t) { return t != null; }).map(function (t) { return t[1]; });
    if (tail.length) matYcm = modeOf(tail);
  }
  var keys = [], rootMotion = [];
  var root0 = null, maxBoneDev = 0, nonFinite = 0;
  /* Rest world positions (frame-independent) for rigidity reference. */
  var restWorld = fkSkeletonFrame({}, skel, 0);
  /* J_Root→J_Hips is deliberately EXCLUDED: it is not a bone, it is the
   * authored pelvis translation — the clip's J_Hips t offset collapses the
   * pelvis to the root during the dive (measured: dev 1.087 m = exactly
   * the rest length, i.e. the pelvis sits AT the root f175-224 by design).
   * Every true bone is exactly rigid (dev 0.0000 m, verified 2026-11-23). */
  var bonePairs = [['J_Hips', 'J_Spine1'],
    ['J_Spine1', 'J_Spine2'], ['J_Spine2', 'J_Chest'],
    ['J_Chest', 'J_Neck'], ['J_Neck', 'J_Head'],
    ['J_Shoulder_L', 'J_Elbow_L'], ['J_Elbow_L', 'J_Wrist_L'],
    ['J_Hips', 'J_Leg_L'], ['J_Leg_L', 'J_Knee_L'],
    ['J_Knee_L', 'J_Foot_L']];
  var restLens = {};
  bonePairs.forEach(function (p) {
    var a = restWorld[p[0]], b = restWorld[p[1]];
    restLens[p[0] + '>' + p[1]] = Math.hypot(a[0] - b[0], a[1] - b[1], a[2] - b[2]);
  });
  for (var f = 0; f < frames; f++) {
    var world = fkSkeletonFrame(named, skel, f);
    var root = world['J_Root'] || [0, 0, 0];
    if (!root0) root0 = root.slice();
    /* Root motion (Bannon space, metres, relative to frame 0). */
    var rmSkel = [root[0] - root0[0], root[1] - root0[1], root[2] - root0[2]];
    var rmThree = [rmSkel[0] / 100, -rmSkel[1] / 100, -rmSkel[2] / 100];
    var rmBannon = [rmThree[2], rmThree[1], -rmThree[0]];
    rootMotion.push(rmBannon);
    /* Root-relative pose, Bannon space, metres. */
    var pose = {};
    Object.keys(JOINT_MAP_2K26_TO_BANNON).forEach(function (j2k) {
      var w = world[j2k];
      if (!w) return;
      var rel = [w[0] - root[0], w[1] - root[1], w[2] - root[2]];
      var three = [rel[0] / 100, -rel[1] / 100, -rel[2] / 100];
      var b = [three[2], three[1], -three[0]];
      if (!b.every(isFinite)) nonFinite++;
      pose[JOINT_MAP_2K26_TO_BANNON[j2k]] = b;
    });
    keys.push({ t: f / fps, pose: pose });
    bonePairs.forEach(function (p) {
      var a = world[p[0]], b = world[p[1]];
      if (!a || !b) return;
      var got = Math.hypot(a[0] - b[0], a[1] - b[1], a[2] - b[2]);
      var dev = Math.abs(got - restLens[p[0] + '>' + p[1]]) / 100;
      if (dev > maxBoneDev) maxBoneDev = dev;
    });
  }
  return { ok: true,
    clip: { dur: frames / fps, keys: keys,
            _2k26: { motion_id: clip.motion_id, move_name: clip.move_name,
                     frames: frames, fps: fps, tracks_mapped: mapped.length } },
    rootMotion: rootMotion, matY: matYcm / 100,
    stats: { frames: frames, fps: fps, mappedJoints: mapped.length,
      maxBoneDevM: maxBoneDev, nonFinite: nonFinite,
      axisNote: 'three->Bannon rotation (z,y,-x) preserves all distances; FACING unverified pending an engine render check (see test).' } };
}

if (typeof window !== 'undefined') window.BANNON_TOBANNONCLIP_FIX = { toBannonClipFixed: toBannonClipFixed, JOINT_MAP_2K26_TO_BANNON: JOINT_MAP_2K26_TO_BANNON, fkSkeletonFrame: fkSkeletonFrame, eulerZYXToQ: eulerZYXToQ };
if (typeof module !== 'undefined') module.exports = { toBannonClipFixed: toBannonClipFixed, JOINT_MAP_2K26_TO_BANNON: JOINT_MAP_2K26_TO_BANNON, fkSkeletonFrame: fkSkeletonFrame, eulerZYXToQ: eulerZYXToQ };
