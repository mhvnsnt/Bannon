/* _frag_BANNON_SKELETON_FIX.js — Lane C (fix lane, F3/F5/F7), v1.0.0, 2026-11-23.
 *
 * SKELETON + CLIP AUTHORITY. Workspace only — NOT live, NOT in the repo.
 * Spliced by tools/bricks-2k26/skeleton/splice_skeleton_fix.py (marker
 * BANNON_SKELETON_FIX), after the anim-live + playability + performance
 * bricks. Rerun is a no-op (marker guard + __skeletonFix flags).
 *
 * WHAT WAS WRONG (audit ~/workspace/bannon-in-game-model-audit.md, C3/C5/C7/C8):
 *  (C3) The skeleton retarget is an aim-only partial map — 19 bone segments,
 *       the pelvis (J_Hips) is never driven, the spine rows skip a segment
 *       each (J_Spine1 pelvis->spineMid, J_Spine2 spineLow->chest), damped
 *       0.4/0.3 slerp per frame. VIPER's walk bends him double.
 *  (C5) Studio clips move only named joints/bones; the 52 baked Mixamo bone
 *       tracks per key resolve to NOTHING on 2K GLBs (__boneOf has no
 *       Mixamo<->J_ alias: mixamorigLeftArm -> 'leftarm', J_Shoulder_L ->
 *       'shoulderl'); clip authority lasts only a fixed 120 ms, so clips
 *       die at the exact frames where contact happens — and at the owner's
 *       <1 FPS the frame gap alone exceeds 120 ms, so authority lapses
 *       between two consecutive driven frames.
 *  (C7) Calm-state native-pose hold leaves non-2K skinned GLBs in bind pose
 *       (arms-out statue look).
 *  (C8) The +PI yaw correction for canon models is commented in code but
 *       never applied (yawOffset: one use site, zero assignments).
 *
 * WHAT THIS BRICK DOES (and what the splice script does beside it):
 *  [F3] Rotation copy becomes the primary driver for 2K models:
 *       - The mixer path ALREADY is rotation copy: the anim-live shim's
 *         buildThreeClip writes D-conjugated quaternion tracks bound to
 *         J_* bone names (incl. J_Hips.quaternion) and the THREE mixer
 *         writes them absolutely after the procedural update. Verified in
 *         test_skeleton_fix.cjs §M (real CDG2 clip). Nothing to author
 *         there — only the proof.
 *       - The studio path becomes rotation copy once __boneOf resolves:
 *         the clip block (updateFighterModel) already applies clipBones
 *         as rest*clip / absolute copy; the 52 Mixamo tracks were dead
 *         only because no alias connected them to J_ bones. This brick
 *         adds that alias (see MIXAMO_J_ALIAS).
 *       - toBannonClipBones() (below) emits the same real rotations for a
 *         decoded 2K26 clip: D-conjugated absolute local Euler per joint,
 *         sampled as studio-format keys, so a 2K26 clip can drive the
 *         studio clip block the same way a baked Mixamo clip does.
 *       - The damped aim stays ONLY as the fallback: for bones no clip
 *         drives, and for rigs with no clip resident. The splice script
 *         fixes its spine rows (pelvis->spineLow, spineLow->spineMid,
 *         spineMid->chest) and adds the missing J_Hips row
 *         (pelvis->spineLow) in BONE_MAP_EXACT, and this brick marks the
 *         J_Hips entry spine-like (isLimb=false) at bind.
 *  [F5] Mixamo<->J_ alias map in __buildBoneNorm (runtime wrap; the
 *       table is derived from BONE_MAP_EXACT + MOCAP_BONE_MAP, both
 *       already in the engine — no invented names). Clip authority is
 *       now STATE-based: __clipDriving(f) is true while the fighter's
 *       state is unchanged since the last drive, with a backstop of the
 *       clip's remaining time + 500 ms (a stalled state machine must not
 *       freeze the body on a dead clip). The splice script swaps the six
 *       120 ms / 60 ms read sites to this helper (with the old rule as
 *       fallback if this brick is absent). The fade is kept, but floored:
 *       clip weight never drops below 0.35 while the clip is mid-play
 *       (phase strictly inside (0,1)), so contact frames keep the clip
 *       (window.CLIP_FADE_FLOOR tunes it; 0 restores the old fade).
 *  [F7] Never hold bind pose as stance: the splice script makes the
 *       native-pose hold opt-in only (window.GLB_NATIVE_POSE===true);
 *       calm states now run the retarget (guard pose) for every skinned
 *       GLB, 2K or not. This brick sets yawOffset at bind: the model's
 *       authored front is MEASURED from its jaw + toe bones (world
 *       positions at bind) and corrected onto the engine's assumed
 *       forward (+X); the canon batch (front on -X) measures +PI, as the
 *       engine comment always said. A canon-batch basename list is the
 *       fallback only when a model has no jaw/toe bones to measure.
 *       window.BANNON_YAW_DETECT=false restores the old behaviour
 *       (yawOffset untouched).
 *
 * [INFERRED] — 2K26's own in-engine retarget path is NOT in hand: no
 * 2K26 executable gameplay source or decompilation exists anywhere
 * public (sourcing lane G searched: web, GitHub, PWM/AuroraForge
 * community — 0 repos, 0 code; see RECORD.md §Sourcing). The FK math
 * here is Bannon's own (the demo's D-conjugation + the engine's clip
 * block), proven against the demo's bone probes to <0.01 m — it is NOT
 * presented as 2K26's own code. The facing convention is still OPEN
 * (audit C10): the shim's convertQ/convertT and toBannonClipFixed's
 * three->Bannon chain are two conventions for the same source data and
 * no in-engine render has settled which is right. This brick picks
 * NEITHER: the emitter reuses the shim's conversion (the one the mixer
 * path already plays), and the record names the exact settling check
 * (one CDG2 render against the demo's boneWorld probes, then delete the
 * other convention). Do not wire an unnamed loop-scan candidate as a
 * walk (sourcing lane G: 0x1F79 is NOT a walk; the 9 unnamed candidates
 * need a render/eye-check first).
 *
 * ROUTES (owner redirect 2026-11-23 09:21 — already-done first):
 *  - Mixamo<->J_ map: ALREADY-DONE source — BONE_MAP_EXACT +
 *    MOCAP_BONE_MAP in the engine itself (see RECORD.md §Sourcing).
 *  - Rotation copy (mixer): ALREADY-DONE — anim-live shim buildThreeClip
 *    + decoded clip JSONs in hand.
 *  - Rotation copy (studio bones): ALREADY-DONE — baked core.json clips
 *    (52 Mixamo tracks/key) + the engine's clip block; only the alias
 *    was missing.
 *  - Spinebuster proof case: ALREADY-DONE, FK-evidenced pair staged by
 *    sourcing lane G (attacker 5A7CD27FB559D1AE + receiver
 *    A552E676C224761D, motion 50179).
 *  - Walk/run/idle 2K26 clips: FROM-SCRATCH (no named, verified clip in
 *    the 8,167-motion join); fallbacks staged by lane G are VPW2
 *    retargeted walk/idle/run (phase-2 route, NOT the 2K26 base) and
 *    2K19 IDLE/BOX_IDLE (stylised stopgap only). This brick wires no
 *    locomotion clip; lane B (F1) owns that.
 *  - 2K26 gameplay code: FROM-SCRATCH, nothing public exists.
 */
(function(){
'use strict';
var VERSION = '1.0.0';

/* ------------------------------------------------------------------ */
/* Pure data + pure functions (node-testable, no window/THREE needed). */
/* ------------------------------------------------------------------ */

/* The 18 retarget joints (audit joint-count map; same 18 as
 * toBannonClipFixed's JOINT_MAP_2K26_TO_BANNON, J_Hips included). */
var JOINTS_18 = ['J_Hips','J_Spine1','J_Spine2','J_Chest','J_Neck','J_Head',
  'J_Shoulder_L','J_Shoulder_R','J_Elbow_L','J_Elbow_R','J_Wrist_L','J_Wrist_R',
  'J_Leg_L','J_Leg_R','J_Knee_L','J_Knee_R','J_Foot_L','J_Foot_R'];
var SKIP_TRACKS = { 'vector':1, 'J_Dock':1, 'J_Opponent':1, 'J_Cam1':1,
  'J_Cam1_fov':1, 'J_Cam2':1, 'J_Cam2_fov':1, 'J_Cam_Offset':1,
  'J_anim_origin':1 };

/* Mixamo<->J_ alias, on __normBoneKey-stripped keys (lowercase, no
 * punctuation; the 'mixamorig'/'j' prefixes already stripped by
 * __buildBoneNorm/__boneOf). Derived, not invented:
 *  - spine rows: BONE_MAP_EXACT (mixamorigSpine=J_Spine1,
 *    mixamorigSpine1=J_Spine2, mixamorigSpine2=J_Chest) and
 *    MOCAP_BONE_MAP (spine->spineLow, spine1->spineMid, spine2->chest).
 *  - limbs: BONE_MAP_EXACT rows (mixamorigLeftArm=J_Shoulder_L,
 *    mixamorigLeftForeArm=J_Elbow_L, mixamorigLeftHand=J_Wrist_L,
 *    mixamorigLeftUpLeg=J_Leg_L, mixamorigLeftLeg=J_Knee_L,
 *    mixamorigLeftFoot=J_Foot_L, mixamorigLeftShoulder=J_Clavicle_L).
 *  - hips/neck/head already resolve without an alias (hips->hips,
 *    neck->neck, head->head); listed for completeness, no-ops.
 *  - toes: MOCAP_BONE_MAP lefttoebase->ftL; J_Toe_L is the 2K toe bone.
 * Fingers are deliberately absent: the 28-joint rig has no finger bones,
 * so the 30 finger tracks (5 x 3 x 2 hands) legitimately miss. Expected
 * resolution on a 2K GLB: 22 of the 52 Mixamo tracks/key. */
var MIXAMO_J_ALIAS = {
  'spine':'spine1', 'spine1':'spine2', 'spine2':'chest',
  'leftshoulder':'claviclel', 'rightshoulder':'clavicler',
  'leftarm':'shoulderl', 'rightarm':'shoulderr',
  'leftforearm':'elbowl', 'rightforearm':'elbowr',
  'lefthand':'wristl', 'righthand':'wristr',
  'leftupleg':'legl', 'rightupleg':'legr',
  'leftleg':'kneel', 'rightleg':'kneer',
  'leftfoot':'footl', 'rightfoot':'footr',
  'lefttoebase':'toel', 'righttoebase':'toer',
  'hips':'hips', 'neck':'neck', 'head':'head'
};

/* Fill a __buildBoneNorm index with the alias, both directions, only
 * where the key is missing (never overwrites a bone the model owns). */
function applyMixamoJAlias(NX){
  if(!NX) return NX;
  var k, a, b;
  for(k in MIXAMO_J_ALIAS){
    a = MIXAMO_J_ALIAS[k];
    if(a === k) continue;
    if(NX[a] && !NX[k]) NX[k] = NX[a];
    if(NX[k] && !NX[a]) NX[a] = NX[k];
  }
  return NX;
}

/* Clip authority, state-based (F5). f is a Fighter. nowMs optional
 * (tests drive it); defaults to performance.now() / Date.now().
 * True while the fighter's state is unchanged since the last drive.
 * Backstop: the clip's remaining time + 500 ms after the last drive, so
 * a stalled state machine cannot freeze the body on a dead clip. When
 * the wrapper never stamped (a foreign _clipDriveAt), the backstop is
 * last-stamp + 2000 ms — generous at the owner's frame rate, bounded. */
function clipDriving(f, nowMs){
  if(!f || f._clipDriveAt == null) return false;
  var now = (nowMs != null) ? nowMs :
    ((typeof performance !== 'undefined' && performance.now) ? performance.now() : Date.now());
  if(f._clipDriveState != null && f.state != null && f.state !== f._clipDriveState) return false;
  var until = (f._clipDriveUntil != null) ? f._clipDriveUntil : (f._clipDriveAt + 2000);
  if(now > until) return false;
  return true;
}

/* Fade weight with a floor (F5). fadeFn is the engine's clipFadeWeight
 * (window.__clipFadeWeight); floor defaults to 0.35, tunable via
 * window.CLIP_FADE_FLOOR (0 restores the old fade). The floor applies
 * only strictly inside (0,1): at phase 0 and 1 the weight is still 0,
 * so a clip still starts/ends cleanly — it just never sits at ~0 while
 * it is mid-play, where contact happens. */
function clipWeightWithFloor(phase, fadeFn, floor){
  var fl = (floor != null) ? floor : 0.35;
  var w = fadeFn ? fadeFn(phase) : 1;
  if(fl > 0 && phase > 0 && phase < 1 && w < fl) return fl;
  return w;
}

/* Quaternion [x,y,z,w] -> Euler XYZ radians, three.js r128
 * Euler.setFromQuaternion 'XYZ' order (the same order the clip block
 * uses when it builds a quaternion from rx/ry/rz). Via the rotation
 * matrix, so q and -q (same rotation) give the same Euler. */
function quatToEulerXYZ(q){
  var x = q[0], y = q[1], z = q[2], w = q[3];
  var m11 = 1 - 2*(y*y + z*z), m12 = 2*(x*y - z*w), m13 = 2*(x*z + y*w);
  var m23 = 2*(y*z - x*w), m33 = 1 - 2*(x*x + y*y);
  var sy = m13; if(sy > 1) sy = 1; if(sy < -1) sy = -1;
  return [Math.atan2(-m23, m33), Math.asin(sy), Math.atan2(-m12, m11)];
}

/* The shim's D-conjugation (anim-live _frag_BANNON_ANIM_LIVE.js,
 * convertQ no-THREE branch), copied verbatim: clip [w,x,y,z] ->
 * three [x,y,z,w]. q and -q are the same rotation, so the -w sign
 * is immaterial once quatToEulerXYZ goes through the matrix. */
function convertQD(q){
  return [q[1], -q[2], -q[3], -q[0]];
}

/* Hold-last densify, same rule as toBannonClipFixed: never snap back
 * to rest mid-clip. Mutates the named tracks in place (as the fix does). */
function densifyNamed(named){
  Object.keys(named).forEach(function(n){
    ['t','q'].forEach(function(k){
      var arr = named[n][k];
      if(!arr) return;
      var last = null;
      for(var i = 0; i < arr.length; i++){
        if(arr[i] != null) last = arr[i];
        else if(last != null) arr[i] = last;
      }
    });
  });
}

/* Real rotation copy for a decoded 2K26 clip (F3). Returns studio-format
 * keys: [{t, bones:{J_Hips:{rx,ry,rz}, ...}}], sampled evenly
 * (default 24 samples, like extractClipFromGLTF). Rotations are
 * ABSOLUTE local (three space, D-conjugated) — the consumer must play
 * them with clipAbs=true (copy, not rest*clip); see the record.
 * FACING is unverified (audit C10, open check) — same caveat as
 * toBannonClipFixed; this reuses the shim's conversion, it does not
 * settle the convention. */
function toBannonClipBones(clip, jointHashes, opts){
  opts = opts || {};
  if(!clip || !clip.bones || !clip.bones.length)
    return { ok:false, reason:'bad-shape' };
  var named = {}, namedCount = 0;
  clip.bones.forEach(function(b){
    var name = jointHashes ? jointHashes[b.hash] : null;
    if(!name || SKIP_TRACKS[name]) return;
    named[name] = b; namedCount++;
  });
  var mapped = JOINTS_18.filter(function(j){
    return named[j] && named[j].q && named[j].q.length;
  });
  if(!mapped.length)
    return { ok:false, reason:'no-mappable-joints',
             detail: namedCount + ' named tracks, 0 of the 18 rotation joints' };
  var frames = clip.frames || (named[mapped[0]].q || []).length;
  var fps = clip.fps || 60;
  densifyNamed(named);
  var sampleCount = Math.max(2, opts.sampleCount || 24);
  var keys = [];
  for(var s = 0; s < sampleCount; s++){
    var f = Math.min(frames - 1, Math.round(s * (frames - 1) / (sampleCount - 1)));
    var bones = {};
    mapped.forEach(function(j){
      var q = named[j].q[f];
      if(!q) return;
      var e = quatToEulerXYZ(convertQD(q));
      bones[j] = { rx:e[0], ry:e[1], rz:e[2] };
    });
    keys.push({ t: f / fps, bones: bones });
  }
  return { ok:true, dur: frames / fps, fps: fps, frames: frames,
    keys: keys, absolute: true,
    stats: { mappedJoints: mapped.length, sampleCount: sampleCount,
      note: 'rotations are ABSOLUTE local (three space, D-conjugated) — consume with clipAbs=true. FACING unverified (C10).' } };
}

/* Yaw: map a measured authored-front direction onto the engine's assumed
 * forward (+X). front = [x, z] horizontal direction in model-local
 * space (jaw-head / toe-foot at bind). Returns the yawOffset in radians,
 * or null when there is nothing to measure. Canon batch (front -X)
 * measures +PI, as the engine comment always said. */
function measureYawOffset(front){
  if(!front) return null;
  var x = front[0], z = front[1];
  if(!isFinite(x) || !isFinite(z)) return null;
  if(Math.hypot(x, z) < 1e-6) return null;
  return Math.atan2(z, x);
}

/* Canon-batch basenames (fallback only, when a model has no jaw/toe
 * bones to measure). From assets/models/CANON_MODELS.md (Bucket E):
 * the 5 distinct meshes + Batch 2/3/4 additions. Derivatives
 * (_repaired/_rigged/_rigready/_rig28/_skinned/_v2) share the stem. */
var CANON_BATCH_STEMS = ['bannon','maime','onyx','cain_elias','stickup',
  'cipher','echo','cody','hall_nighter','static'];
function canonBatchYaw(url, name){
  var s = String((name || url || '')).toLowerCase();
  var base = s.split('/').pop().replace(/\.glb$/,'');
  for(var i = 0; i < CANON_BATCH_STEMS.length; i++){
    if(base.indexOf(CANON_BATCH_STEMS[i]) === 0) return Math.PI;
  }
  return null;
}

/* ------------------------------------------------------------------ */
/* Browser installers (each fail-closed, recorded in status()).        */
/* ------------------------------------------------------------------ */
function W(){
  return (typeof window !== 'undefined') ? window : null;
}
var INSTALL = { boneNormAlias:false, clipAuthority:false, bindYaw:false,
  playAnimClipStamp:false, notes:[] };

function installBoneNormAlias(){
  var w = W();
  if(!w || typeof w.__buildBoneNorm !== 'function'){
    INSTALL.notes.push('boneNormAlias: __buildBoneNorm missing — alias not installed');
    return false;
  }
  if(w.__buildBoneNorm.__skeletonFix) { INSTALL.boneNormAlias = true; return true; }
  var orig = w.__buildBoneNorm;
  var wrapped = function(bones){
    var NX = orig(bones);
    try{ applyMixamoJAlias(NX); }catch(e){}
    return NX;
  };
  wrapped.__skeletonFix = true;
  w.__buildBoneNorm = wrapped;
  /* Already-bound models predate the alias and their __boneMemo caches
   * the misses — rebuild the index and drop the memo. */
  try{
    var fighters = w.fighters || [];
    for(var i = 0; i < fighters.length; i++){
      var m = fighters[i] && fighters[i].model;
      if(m && m.userData && m.userData.boneByName){
        try{ delete m.userData.__boneMemo;
              m.userData.boneNorm = wrapped(m.userData.boneByName); }catch(e){}
      }
    }
  }catch(e){}
  INSTALL.boneNormAlias = true;
  return true;
}

function installClipAuthority(){
  var w = W();
  if(!w || typeof w.studioApplyClipPose !== 'function'){
    INSTALL.notes.push('clipAuthority: studioApplyClipPose missing — authority stamp not installed');
    return false;
  }
  if(w.studioApplyClipPose.__skeletonFix) { INSTALL.clipAuthority = true; return true; }
  var prev = w.studioApplyClipPose;
  /* NOTE: do NOT copy prev.__owner/__bridge onto this wrapper. Those
   * flags are install-guards for the paired-receiver hook and the pose
   * counter; carrying them would make those installers skip and lose
   * their hooks. This wrapper sits inside their chain either way (both
   * forward `arguments`), so install order does not matter. */
  var wrapped = function(f, clip, phase, weight){
    var floor = (w.CLIP_FADE_FLOOR != null) ? w.CLIP_FADE_FLOOR : 0.35;
    var effWeight = weight;
    if(weight == null && typeof phase === 'number' && w.__clipFadeWeight){
      try{ effWeight = clipWeightWithFloor(phase, w.__clipFadeWeight, floor); }catch(e){ effWeight = weight; }
    }
    var r = prev.call(this, f, clip, phase, effWeight);
    /* Stamp AFTER a successful drive: the state the clip drove in, and
     * the backstop (remaining clip time + 500 ms). */
    try{
      var now = (typeof performance !== 'undefined' && performance.now) ? performance.now() : Date.now();
      if(f){
        f._clipDriveState = f.state;
        var dur = (clip && clip.dur) || 1;
        var remain = 0;
        if(typeof phase === 'number' && isFinite(phase) && isFinite(dur) && dur > 0)
          remain = Math.max(0, 1 - phase) * dur * 1000;
        f._clipDriveUntil = now + remain + 500;
      }
    }catch(e){}
    return r;
  };
  wrapped.__skeletonFix = true;
  w.studioApplyClipPose = wrapped;
  INSTALL.clipAuthority = true;
  return true;
}

function installPlayAnimClipStamp(){
  var w = W();
  if(!w || !w.Fighter || !w.Fighter.prototype ||
     typeof w.Fighter.prototype.playAnimClip !== 'function'){
    INSTALL.notes.push('playAnimClipStamp: Fighter.prototype.playAnimClip missing — mixer clips do not stamp authority (studio path still covered)');
    return false;
  }
  if(w.Fighter.prototype.playAnimClip.__skeletonFix) { INSTALL.playAnimClipStamp = true; return true; }
  var orig = w.Fighter.prototype.playAnimClip;
  var wrapped = function(categoryKey, opts){
    var r = orig.call(this, categoryKey, opts);
    /* Mixer clips never stamped _clipDriveAt, so poseGuard and the
     * springs fought every mixer strike. Stamp the same authority the
     * studio path gets (state + backstop). Loop clips own the pose
     * until the state changes; one-shots until clip end + 500 ms.
     * This does NOT stop/fade a finished LoopOnce action (F4's lane);
     * it only stops the procedural pose fighting it while it plays. */
    try{
      var o = opts || {};
      var now = (typeof performance !== 'undefined' && performance.now) ? performance.now() : Date.now();
      this._clipDriveState = this.state;
      var entry = null;
      try{
        var lib = w.ANIM_LIB || [];
        var nm = this.name || null;
        for(var i = 0; i < lib.length; i++){
          if(lib[i].category === categoryKey && (lib[i].fighter === nm || !lib[i].fighter)){ entry = lib[i]; break; }
        }
      }catch(e){}
      var dur = (entry && entry.clip && entry.clip.duration) || 1;
      var loop = (o.loop != null) ? o.loop : false;
      this._clipDriveUntil = now + (loop ? 3600000 : (dur * 1000 + 500));
    }catch(e){}
    return r;
  };
  wrapped.__skeletonFix = true;
  w.Fighter.prototype.playAnimClip = wrapped;
  INSTALL.playAnimClipStamp = true;
  return true;
}

/* Measure a bound model's authored front and set yawOffset (F7).
 * posOf(name) -> [x,y,z] world position at bind, or null. Bones are
 * resolved through __boneOf with Mixamo + J_ candidates (the alias
 * makes both spellings work on either rig). */
function yawForModel(model, posOf){
  var dirs = [];
  function dir(a, b){
    var pa = posOf(a), pb = posOf(b);
    if(!pa || !pb) return;
    var dx = pb[0]-pa[0], dz = pb[2]-pa[2];
    var len = Math.hypot(dx, dz);
    if(len > 1e-6) dirs.push([dx/len, dz/len]);
  }
  dir(['J_Head','Head','mixamorigHead'], ['J_Jaw','Jaw','mixamorigJaw']);
  dir(['J_Foot_L','LeftFoot','mixamorigLeftFoot'], ['J_Toe_L','LeftToeBase','mixamorigLeftToeBase']);
  dir(['J_Foot_R','RightFoot','mixamorigRightFoot'], ['J_Toe_R','RightToeBase','mixamorigRightToeBase']);
  if(!dirs.length) return null;
  var x = 0, z = 0, i;
  for(i = 0; i < dirs.length; i++){ x += dirs[i][0]; z += dirs[i][1]; }
  var len = Math.hypot(x, z);
  if(len < 1e-6) return null;
  return measureYawOffset([x/len, z/len]);
}

function installBindYaw(){
  var w = W();
  if(!w || typeof w._bindFighterGltf !== 'function'){
    INSTALL.notes.push('bindYaw: _bindFighterGltf missing — yawOffset not set at bind');
    return false;
  }
  if(w._bindFighterGltf.__skeletonFix) { INSTALL.bindYaw = true; return true; }
  var orig = w._bindFighterGltf;
  var wrapped = function(side, url, name, gltf, reqFighter, reqId){
    var r = orig.apply(this, arguments);
    if(w.BANNON_YAW_DETECT === false) return r;
    try{
      var f = reqFighter || null;
      var m = (f && f.model) || null;
      if(!m || !m.userData) return r;
      if(m.userData.yawOffset != null) return r; /* already set — do not fight it */
      var measured = null;
      try{
        if(m.updateMatrixWorld) m.updateMatrixWorld(true);
        var V = null;
        if(w.THREE && w.THREE.Vector3) V = new w.THREE.Vector3();
        var posOf = function(cands){
          if(!w.__boneOf || !V) return null;
          for(var i = 0; i < cands.length; i++){
            var b = null;
            try{ b = w.__boneOf(m, cands[i]); }catch(e){}
            if(b && b.getWorldPosition){
              try{ b.getWorldPosition(V); return [V.x, V.y, V.z]; }catch(e){}
            }
          }
          return null;
        };
        measured = yawForModel(m, posOf);
      }catch(e){ measured = null; }
      if(measured == null) measured = canonBatchYaw(url, name);
      if(measured != null){
        m.userData.yawOffset = Math.round(measured * 1000) / 1000;
        m.userData.yawMeasured = true;
        m.userData.yawFront = measured;
      }
      /* Pelvis entries are spine-like, not limb-like: the bind pass
       * marks isLimb from toJ, and the J_Hips row's toJ is spineLow.
       * Widening its clamp to the limb 170 deg would let the pelvis
       * flop; keep the spine clamp. */
      try{
        var mapped = m.userData.mapped || [];
        for(var i = 0; i < mapped.length; i++){
          var mp = mapped[i];
          if(mp && mp.fromJ === 'pelvis' && mp.toJ === 'spineLow' &&
             mp.bone && /^(J_Hips|mixamorigHips|Hips)$/i.test(mp.bone.name || '')){
            mp.isLimb = false;
          }
        }
      }catch(e){}
    }catch(e){}
    return r;
  };
  wrapped.__skeletonFix = true;
  w._bindFighterGltf = wrapped;
  INSTALL.bindYaw = true;
  return true;
}

function status(){
  var w = W();
  return {
    version: VERSION,
    live: false, /* set true only by the deploy step, never by this brick */
    installs: {
      boneNormAlias: INSTALL.boneNormAlias,
      clipAuthority: INSTALL.clipAuthority,
      playAnimClipStamp: INSTALL.playAnimClipStamp,
      bindYaw: INSTALL.bindYaw
    },
    notes: INSTALL.notes.slice(),
    gates: [
      'Facing convention (C10) OPEN: shim convertQ/convertT vs toBannonClipFixed three->Bannon chain — settle with one CDG2 render against the demo boneWorld probes, then delete the other convention. This brick picks neither.',
      '2K26 in-engine retarget path NOT IN HAND — the FK math here is Bannon\'s own [INFERRED], proven vs the demo, not 2K26\'s code.',
      'No named, verified 2K26 walk/run/idle clip exists (sourcing lane G) — this brick wires no locomotion clip; lane B (F1) owns that. Do not wire an unnamed loop-scan candidate as a walk.',
      'Finished LoopOnce mixer actions still freeze at their last frame (C4/F4) — this brick stops the procedural pose fighting a playing clip; stopping/fading the finished action is F4\'s lane.'
    ]
  };
}

var API = {
  VERSION: VERSION,
  JOINTS_18: JOINTS_18,
  MIXAMO_J_ALIAS: MIXAMO_J_ALIAS,
  applyMixamoJAlias: applyMixamoJAlias,
  __clipDriving: clipDriving,
  clipWeightWithFloor: clipWeightWithFloor,
  quatToEulerXYZ: quatToEulerXYZ,
  convertQD: convertQD,
  toBannonClipBones: toBannonClipBones,
  measureYawOffset: measureYawOffset,
  yawForModel: yawForModel,
  canonBatchYaw: canonBatchYaw,
  status: status
};

if(typeof window !== 'undefined'){
  window.BANNON_SKELETON_FIX = API;
  try{ installBoneNormAlias(); }catch(e){}
  try{ installClipAuthority(); }catch(e){}
  try{ installPlayAnimClipStamp(); }catch(e){}
  try{ installBindYaw(); }catch(e){}
  /* Late installers re-wrap studioApplyClipPose / _bindFighterGltf after
   * this fragment (the paired-receiver hook, the pose counter). They
   * forward `arguments`, so this brick stays in the chain — but if one
   * of them ever REPLACED the function instead of wrapping, re-install
   * once after load. Cheap, once. */
  try{
    setTimeout(function(){
      try{ installClipAuthority(); }catch(e){}
      try{ installBindYaw(); }catch(e){}
      try{ installBoneNormAlias(); }catch(e){}
    }, 2000);
  }catch(e){}
}
if(typeof module !== 'undefined' && module.exports) module.exports = API;
})();
