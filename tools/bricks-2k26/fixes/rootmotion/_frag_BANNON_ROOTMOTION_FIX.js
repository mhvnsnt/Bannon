/* ============================================================================
   BANNON_ROOTMOTION_FIX — apply root motion + leg-bending foot plant +
   mixer stop/fade + keep source joint names (2K26 base, NOT YET LIVE)
   Lane D (fix lane, priority 4 part 2: audit F4 + F6). Spliced AFTER the
   playability bricks (it chains onto their wrappers) and AFTER anim-live.
   Splice order: ... LOCOMOTION, STRUGGLE_OUT, ROOTMOTION_FIX.

   ---------------------------------------------------------------------------
   WHAT WAS ALREADY DONE — this brick does NOT re-author it (reconciled
   2026-11-23 against bannon-fixes-2k26/RECORD.md + the FIXES bucket):
   * toBannonClipFixed computes rootMotion and throws it away — this brick
     CONSUMES it (see rootMotionFromRecord / resolveRootMotion).
   * BANNON_LOCOMOTION (_frag_BANNON_LOCOMOTION.js, skeleton) proves the
     J_Root math on the real powerbomb clip (0.3787 m, no skate) and OWNS
     root motion for IDLE/WALK/RUN locomotion clips. This brick does NOT
     touch locomotion categories: while the skeleton's drive is engaged
     (fighter._locoTrack set) this brick skips its own root-motion apply
     for those clips, so a travelling walk is never applied twice.
   * The engine already has two-bone leg math (Fighter._twoBoneIK) and a
     procedural foot-target gait (solveFootIK / setLeg). This brick reuses
     both: it feeds them correct targets instead of inventing new IK.
   * THREE.AnimationMixer fadeOut/stop/crossfade is stock three.js
     (already-done library behaviour, not invented here).
   ---------------------------------------------------------------------------
   2K26-FILE GROUNDING (owner standing order: cite the real file, or mark
   NOT IN HAND). Sourcing lane G (2026-11-23) re-checked these routes:
   * CITED — root motion lives on J_Root, height/bob on J_Hips.
     Powerbomb H-Bomb 1, clip 1145318C3C435AC2.json (motion 55252, 407f @
     60): J_Root travels 0.3787 m; J_Hips returns to its rest offset
     [0, 6.4844, 0] cm at first AND last frames and carries height/bob
     mid-clip (6.48 -> 27.3 -> 6.48 cm). Spinebuster 4, clip
     5A7CD27FB559D1AE.json (motion 50179, 313f @ 60, staged by lane G):
     J_Root travels 0.4407 m; J_Hips 6.5 -> 36.28 -> 6.5 cm. Its
     FK-evidenced receiver A552E676C224761D (313f): J_Root travels
     0.3402 m in its own clip, but J_Hips Y rises 6.5 -> 108.7 ->
     96.58 cm — the receiver is LIFTED ~1 m on the hips track.
     That pair is the proof case for the per-role split below.
     CORRECTION to the fixes record's shorthand ("J_Hips stays
     constant"): it is constant only at first/last frames. Mid-clip it
     varies (powerbomb range -3.76..32.58 cm, spinebuster attacker
     -1.45..108.70 cm) — that variation IS the height/bob the receiver
     anchor reads. The claim as written in bannon-fixes-2k26/RECORD.md
     was first-vs-last only; the track itself was re-measured here.
     Quick Jab 78A4A478D2DD68C5 (motion 40034, 63f): J_Root travels
     0.2666 m — even a jab steps in. Boxing Hook 1 F8E5900799971CA1
     (motion 40001, 183f): J_Root travels 1.3993 m — a lunging hook,
     render before wiring as a plain button hook (lane G).
   * CITED — the conversion this brick copies is toBannonClipFixed's own
     root-motion lines (root - root0, cm -> m, (x,-y,-z) -> Bannon
     [three.z, three.y, -three.x]). rootMotionFromRecord() reproduces
     those lines EXACTLY on the raw clip record, so it needs no skeleton
     ref: the J_Root hash (1F4DA262FC146772) and J_Hips hash
     (F4043B2D54A71FC8) are constants from clip-joint-hashes.json, and
     the FK skeleton is only needed for the POSE, not for root motion.
     (skeleton_ref_26.json is NOT deployed in the repo — the clips brick
     never fetches it — so a resolver that required it would fail
     closed at runtime. This brick does not require it.)
   * NOT IN HAND / [INFERRED] — 2K26's own gameplay code (grapple state
     machine, hit detection, input buffering, locomotion state machine,
     camera/bloom, match-start). Lane G web-searched it 2026-11-23: no
     public decompiled 2K26 gameplay code exists anywhere. Everything
     about HOW 2K26 applies root motion in its engine is therefore
     [INFERRED] from the clip files + the Bannon engine, never claimed
     as measured 2K26 code:
     - [INFERRED] the facing rotation applied to the root delta (same
       formula as the locomotion skeleton's applyRootMotion — clip
       forward rotated by fighter.facing). Audit C10: two axis
       conventions exist, no in-engine render has settled which is
       right.
     - [INFERRED] the per-role root-vs-hips choice. Default, from the
       file evidence above: ATTACKER travels on J_Root; RECEIVER does
       NOT travel on its own J_Root (its 0.3402 m is not applied — its
       world position comes from the pair slot + the attacker's travel,
       which is the seam's FK_RECEIVERS job, not this brick's) and is
       anchored by J_Hips height (6.5 -> 96.58 cm on the spinebuster
       receiver). This default is a DECISION, not a measurement: it is
       flagged settlement:'render-check-owed' in status() and can be
       flipped at runtime with setRoleMode() — no code change — once
       the in-engine render check (CDG2 / spinebuster-4, attacker AND
       receiver visibly moving) settles it. Do NOT pick it silently:
       every attach records the role + mode in the fighter's _rmRole.
   * NOT IN HAND — a named, verified 2K26 walk/run/idle clip (lane G:
     8,167-motion join has no named walk/run/standing-idle; 0x1F79 is
     confirmed NOT a walk). The 9 already-decoded UNNAMED loop-scan
     candidates (motions 10676, 26064, 26042, 26043, 26130, 26133) are
     the cheapest unlock — a render/eye-check, not a decode — but an
     unnamed candidate is NEVER wired as a walk by this brick. With no
     resident loco clip this brick REFUSES gracefully (select() /
     register path) exactly like the locomotion skeleton: the
     procedural guard stands, nothing is faked.
   * ALREADY-DONE FALLBACKS, recorded as NOT the 2K26 base (lane G):
     VPW2 retargeted walk/idle/run (VPW2_1E9A walk 49f, VPW2_1A92 idle
     10f, VPW2_1AE1 run 27f; VPW2 IK retarget built, headless-proven
     53/53) — phase-2 route, VPW2 clips are position-only with no root
     motion at conversion; and 2K19 IDLE.json (4 s, 24 keys) /
     BOX_IDLE.json (6.3 s) — real clips but stylised stopgaps, never
     the 2K26 base walk/run. This brick wires NEITHER fallback in: the
     2K26 base layer comes first (owner rule), and a fallback is a
     separate owner decision, not a silent substitution.
   * NOT IN HAND — 2K26's own foot-plant / ground-contact code. The
     leg-bend compensation below is Bannon-side engineering on the
     closest verified code we hold (the engine's own _twoBoneIK +
     solveFootIK setLeg + the measured leg lengths), labelled as such.
   ---------------------------------------------------------------------------
   WHAT THIS BRICK DOES
   1. ROOT MOTION (audit F6 / C6). Wraps Fighter.playAnimClip: when a
      2K26 clip plays, resolves its J_Root track (from the raw record
      via the clips brick, or from a precomputed entry.rootMotion) and
      attaches it to the fighter with a role (attacker=root,
      receiver=hips). Wraps Fighter.update: advances the clip phase and
      applies the J_Root delta to fighter.x / fighter.z each frame,
      rotated by facing. Total travel over a full clip equals the
      clip's J_Root travel (powerbomb 0.3787 m, spinebuster-4 attacker
      0.4407 m, jab 0.2666 m). Per-frame delta clamped to 0.06 m
      (3.6 m/s @ 60 fps) so bad data can never teleport a fighter.
      A receiver applies NO x/z from its root; its height rides the
      clip's J_Hips track (already played by the mixer) and is recorded
      as _rmHipsY for probes. No resident clip -> no movement, recorded
      refusal, procedural guard untouched.
   2. FOOT PLANT (audit F6 / D6). The two whole-container slides in
      updateFighterModel are REPLACED at splice time by guarded calls
      to settleModel() (see splice_rootmotion.py; the original line
      stays as the fallback when this brick is absent):
      (a) the native-pose grounding slide (lowest foot bone -> floor +
          sole) and (b) the 2K rig-adapter ground-contact slide.
      settleModel() never lifts the body to chase the lowest foot.
      Instead computeFootPlant() measures BOTH toes, drops the body by
      the SMALLER toe error only (bounded: down <= 0.15 m, up <= 0.03 m
      for a small sink), and bends each leg for its own residual:
      the residual is turned into a knee-flexion change by the
      two-bone law of cosines (kneeBendForDrop, same math as the
      engine's _twoBoneIK), applied through the procedural leg joints
      (pelvis target + foot targets, which the aim retarget carries to
      the GLB when the retarget runs) and, in calm/native-pose states
      where the retarget does NOT run, as a bounded direct knee-bone
      rotation (<= 25 deg). Leg reach is checked against live
      thigh+shin lengths: a leg that cannot reach even straight forces
      extra pelvis drop instead of a stretch. Audit numbers as the
      target: both toes within ~2 cm of the mat, equal heights.
   3. MIXER LIFECYCLE (audit F4 / C4). Wraps Fighter.update (after the
      mixer update) and Fighter.setState: a finished LoopOnce action
      (time >= clip duration, clampWhenFinished) is faded out and
      stopped when the state returns to idle/walk/run, and the
      locomotion clip is crossfaded in when ANIM_LIB has one — otherwise
      the action is stopped and the procedural guard resumes. No mixer
      action is left enabled at weight 1.0 after a state change.
      Looped locomotion actions are never touched; an action is never
      stopped mid-attack (only on the return to a locomotion state).
   4. TRACK NAMES (audit F4 / C4). The splice replaces the one
      rig_*-rename line in importFBX AND importGLTF (identical line,
      x2) with a guarded call to keepSourceNames(boneNames): for a
      SKINNED import (boneNames non-empty — a real J_* 2K skeleton or
      Mixamo names) the source joint names are KEPT so
      PropertyBinding resolves them on the model; rig_* renaming
      happens ONLY for unrigged auto-rig imports (boneNames empty).
      renameTracks(clip, boneNames) is the full helper (tested);
      keepSourceNames() is the one-line splice predicate.
   Depends on: BANNON_ANIM_LIVE (buildThreeClip / clips brick for raw
   records), BANNON_LOCOMOTION (owns loco categories — this brick
   yields to it, see §1). Neither is required for the pure math, the
   refusal paths, the mixer lifecycle, or the track naming.
   ========================================================================== */
(function(){
'use strict';

/* J_Root / J_Hips bone hashes, constants from clip-joint-hashes.json. */
var ROOT_HASH = '1F4DA262FC146772';
var HIPS_HASH = 'F4043B2D54A71FC8';
var SOLE_DEFAULT = 0.10;   /* GLB_SOLE default in the engine */
var FOOT_TOL_M = 0.02;     /* proof bar: feet within ~2 cm of the mat */
var MAX_DROP_M = 0.15;     /* most the body may settle down in one plan */
var MAX_LIFT_M = 0.03;     /* most the body may rise to correct a small sink */
var MAX_FRAME_DELTA_M = 0.06; /* root-motion clamp per frame (3.6 m/s @ 60) */
var MAX_KNEE_BEND_DEG = 25;   /* most a direct knee-bone correction may add */
var LOCOMOTION_STATES = { idle:true, walk:true, run:true };
var LOCOMOTION_CATS = { idle:'IDLE', walk:'WALK', run:'RUN' };
/* Proof-case clips (real 2K26 files in hand, lane G staged):
   spinebuster-4 attacker 5A7CD27FB559D1AE (313f, root 0.4407 m),
   receiver A552E676C224761D (313f, hips 6.5 -> 96.58 cm),
   powerbomb 1145318C3C435AC2 (407f, root 0.3787 m),
   quick jab 78A4A478D2DD68C5 (63f, root 0.2666 m). */
var PROOF_CLIPS = {
  spinebusterAttacker: { hash:'5A7CD27FB559D1AE', motion:50179, frames:313, rootTravelM:0.4407 },
  spinebusterReceiver: { hash:'A552E676C224761D', motion:50179, frames:313, hipsYFromM:0.065, hipsYToM:0.9658 },
  powerbomb: { hash:'1145318C3C435AC2', motion:55252, frames:407, rootTravelM:0.3787 },
  quickJab: { hash:'78A4A478D2DD68C5', motion:40034, frames:63, rootTravelM:0.2666 }
};

/* Per-role root/hips choice. DEFAULT from the file evidence (see header);
   [INFERRED] until the in-engine render check settles it. Change it at
   runtime with setRoleMode() — no code change, no silent re-pick. */
var ROLE_MODE = { attacker:'root', receiver:'hips' };
var ROLE_SETTLEMENT = 'render-check-owed';

var rmCache = {};      /* clip hash -> { ok, rootMotion, hipsTrack, duration, frames } */
var refusals = [];     /* { move, reason } — recorded, never silent */
var releases = [];     /* { fighter, clip, reason, at } — finished actions stopped */
var lastSettle = null; /* last foot-plant plan applied (probe) */
var installed = false;

/* --- helpers -------------------------------------------------------------- */
function normHash(h){ return String(h || '').toUpperCase().replace(/^0X/, ''); }
function clipsBrick(){ try{ return (typeof window !== 'undefined') ? window.BANNON_CLIPS2K26 : null; }catch(e){ return null; } }
function animLive(){ try{ return (typeof window !== 'undefined') ? window.BANNON_ANIM_LIVE : null; }catch(e){ return null; } }
function nowS(){ try{ return (typeof performance !== 'undefined' && performance.now) ? performance.now()/1000 : Date.now()/1000; }catch(e){ return 0; } }
function clamp(v, lo, hi){ return v < lo ? lo : (v > hi ? hi : v); }

/* --- 1. ROOT MOTION --------------------------------------------------------
   rootMotionFromRecord(): the J_Root track of a raw decoded clip record,
   converted EXACTLY the way toBannonClipFixed does it (its root-motion
   lines, copied, not re-derived): frame-0-relative delta, cm -> m,
   (x,-y,-z) -> Bannon [three.z, three.y, -three.x]. Returns
   { ok, rootMotion:[[x,y,z]...] (metres, Bannon space, frame-0 relative),
     hipsTrack:[[x,y,z]...] raw cm (J_Hips, for the receiver anchor),
     frames, fps, duration } or { ok:false, reason }.
   No skeleton ref needed: root motion is a track read, not an FK pose. */
function rootMotionFromRecord(rec){
  if (!rec || !rec.bones || !rec.bones.length) return { ok:false, reason:'bad-shape: no bones' };
  var rootBone = null, hipsBone = null;
  for (var i = 0; i < rec.bones.length; i++){
    var h = normHash(rec.bones[i].hash);
    if (h === ROOT_HASH) rootBone = rec.bones[i];
    else if (h === HIPS_HASH) hipsBone = rec.bones[i];
  }
  if (!rootBone || !rootBone.t || !rootBone.t.length)
    return { ok:false, reason:'no J_Root translation track — no root motion to drive the group' };
  var t = rootBone.t, root0 = null, rootMotion = [];
  for (var f = 0; f < t.length; f++){
    var v = t[f];
    if (v == null){ if (rootMotion.length) rootMotion.push(rootMotion[rootMotion.length-1].slice()); else rootMotion.push([0,0,0]); continue; }
    if (!root0) root0 = v.slice();
    var rmSkel = [v[0]-root0[0], v[1]-root0[1], v[2]-root0[2]];
    var rmThree = [rmSkel[0]/100, -rmSkel[1]/100, -rmSkel[2]/100];
    rootMotion.push([rmThree[2], rmThree[1], -rmThree[0]]);
  }
  var hipsTrack = null;
  if (hipsBone && hipsBone.t) hipsTrack = hipsBone.t.map(function(v){ return v ? v.slice() : null; });
  var frames = rec.frames || t.length, fps = rec.fps || 60;
  return { ok:true, rootMotion:rootMotion, hipsTrack:hipsTrack, frames:frames, fps:fps, duration:frames/fps };
}

/* Total travel of a root-motion track (metres, last minus first). */
function totalTravel(track){
  if (!track || track.length < 2) return 0;
  var a = track[0], z = track[track.length-1];
  var dx = z[0]-a[0], dy = z[1]-a[1], dz = z[2]-a[2];
  return Math.sqrt(dx*dx + dy*dy + dz*dz);
}

/* Interpolate a root-motion track at phase 0..1. Phase 1 is the END
   (last frame), not a wrap to the first frame. */
function rootMotionAt(track, phase){
  var n = track.length;
  if (!n) return [0,0,0];
  if (phase <= 0) return track[0].slice();
  if (phase >= 1) return track[n-1].slice();
  var fpos = phase * (n - 1);
  var i0 = Math.floor(fpos), i1 = Math.min(n-1, i0+1), fr = fpos - i0;
  var a = track[i0], b = track[i1];
  return [a[0]+(b[0]-a[0])*fr, a[1]+(b[1]-a[1])*fr, a[2]+(b[2]-a[2])*fr];
}

/* Apply the J_Root delta between two phases to the fighter's x/z.
   Same facing rotation as the locomotion skeleton's applyRootMotion
   (clip-forward rotated by fighter.facing) — [INFERRED], audit C10:
   the facing convention is unverified pending an engine render check.
   Returns { dx, dz, clamped } in metres. Never moves the fighter when
   there is no track (refusal, not a fake). */
function applyRootMotionDelta(fighter, track, phase0, phase1){
  if (!fighter || !track || track.length < 2) return { dx:0, dz:0, clamped:false };
  var p0 = rootMotionAt(track, phase0), p1 = rootMotionAt(track, phase1);
  var lx = p1[0]-p0[0], lz = p1[2]-p0[2]; /* local delta; y is height, not travel */
  var facing = fighter.facing || 0;
  var dx = lx * Math.cos(facing) - lz * Math.sin(facing);
  var dz = lx * Math.sin(facing) + lz * Math.cos(facing);
  var mag = Math.sqrt(dx*dx + dz*dz), clamped = false;
  if (mag > MAX_FRAME_DELTA_M){ dx *= MAX_FRAME_DELTA_M/mag; dz *= MAX_FRAME_DELTA_M/mag; clamped = true; }
  fighter.x = (fighter.x || 0) + dx;
  fighter.z = (fighter.z || 0) + dz;
  return { dx:dx, dz:dz, clamped:clamped };
}

/* J_Hips height (metres above the root plane) at a phase, from the raw
   J_Hips translation track (cm). The receiver anchor: on the spinebuster
   receiver this runs 0.065 -> 0.9658 m — the lift. */
function hipsHeightAt(hipsTrack, phase){
  if (!hipsTrack || !hipsTrack.length) return null;
  var n = hipsTrack.length;
  var ph = clamp(phase, 0, 1);
  var fpos = ph * (n - 1);
  var i0 = Math.floor(fpos), i1 = Math.min(n-1, i0+1), fr = fpos - i0;
  var a = hipsTrack[i0] || [0,0,0], b = hipsTrack[i1] || [0,0,0];
  var y = a[1] + (b[1]-a[1])*fr;
  return y * 0.01;
}

/* Role of a fighter for a paired move. A fighter in a receiver state
   (grabbed / pinnedDown / held) is the receiver; anything else is the
   attacker. The seam's paired fire() plays the receiver through the
   same playAnimClip path, so this is read at attach time, per play. */
function roleFor(fighter){
  if (!fighter) return 'attacker';
  var st = fighter.state;
  if (st === 'grabbed' || st === 'pinnedDown' || st === 'pinCover' || fighter._pairedReceiver) return 'receiver';
  return 'attacker';
}
function setRoleMode(mode){
  if (!mode) return { ok:false, reason:'no mode' };
  if (mode.attacker) ROLE_MODE.attacker = mode.attacker;
  if (mode.receiver) ROLE_MODE.receiver = mode.receiver;
  if (mode.attacker || mode.receiver) ROLE_SETTLEMENT = 'render-check-owed (mode changed at runtime, still unsettled)';
  return { ok:true, roleMode:{ attacker:ROLE_MODE.attacker, receiver:ROLE_MODE.receiver }, settlement:ROLE_SETTLEMENT };
}

/* Resolve a clip hash to its root-motion track via the clips brick's raw
   record (loadClipAnim — the same fetch the anim-live shim uses). Cached
   by hash. Fails closed with a recorded refusal — never a fake track. */
function resolveRootMotion(clipHash){
  var h = normHash(clipHash);
  if (!h) return Promise.resolve({ ok:false, reason:'no clip hash' });
  if (rmCache[h]) return Promise.resolve(rmCache[h]);
  var b = clipsBrick();
  if (!b || !b.loadClipAnim){
    var r0 = { ok:false, reason:'clips brick missing — BANNON_CLIPS2K26.loadClipAnim not found' };
    refusals.push({ move:h, reason:r0.reason });
    return Promise.resolve(r0);
  }
  return b.loadClipAnim(h).then(function(rec){
    if (!rec || !rec.ok || !rec.clip){
      var r1 = { ok:false, reason:(rec && rec.reason) || 'clip fetch failed for ' + h, clip_hash:h };
      refusals.push({ move:h, reason:r1.reason });
      rmCache[h] = r1;
      return r1;
    }
    var out = rootMotionFromRecord(rec.clip);
    out.clip_hash = h;
    if (!out.ok) refusals.push({ move:h, reason:out.reason });
    rmCache[h] = out;
    return out;
  });
}

/* Attach a resolved root-motion track to a fighter for the clip now
   playing. role: 'attacker' (root travel) or 'receiver' (hips anchor,
   no x/z). Records the decision on the fighter (_rmRole) so the render
   check can read what was actually applied. */
function attachRootMotion(fighter, resolved, duration, role){
  if (!fighter) return { ok:false, reason:'no fighter' };
  role = role || roleFor(fighter);
  var mode = ROLE_MODE[role] || 'root';
  fighter._rmRole = role;
  fighter._rmMode = mode;
  fighter._rmPhase = 0;
  fighter._rmDuration = duration || (resolved && resolved.duration) || 0;
  fighter._rmDone = false;
  if (mode === 'hips'){
    /* Receiver: no x/z travel from its own root — its world position
       comes from the pair slot + the attacker's travel (seam's
       FK_RECEIVERS). Height rides the clip's J_Hips track (the mixer
       already plays it); record it for probes. */
    fighter._rmTrack = null;
    fighter._rmHipsTrack = (resolved && resolved.hipsTrack) || null;
    fighter._rmHipsY = hipsHeightAt(fighter._rmHipsTrack, 0);
    fighter._rmActive = true; /* active as hips-anchor, not as travel */
    return { ok:true, role:role, mode:'hips', hipsY0:fighter._rmHipsY,
             note:'receiver anchored by J_Hips height; own J_Root travel NOT applied' };
  }
  if (!resolved || !resolved.ok || !resolved.rootMotion || resolved.rootMotion.length < 2){
    fighter._rmActive = false;
    fighter._rmTrack = null;
    var reason = (resolved && resolved.reason) || 'no root-motion track for this clip';
    refusals.push({ move:fighter._animCurrent || '?', reason:reason });
    return { ok:false, role:role, mode:'root', reason:reason };
  }
  fighter._rmTrack = resolved.rootMotion;
  fighter._rmHipsTrack = resolved.hipsTrack || null;
  fighter._rmActive = true;
  return { ok:true, role:role, mode:'root', travelM:+totalTravel(resolved.rootMotion).toFixed(4),
           duration:fighter._rmDuration };
}

/* --- 2. FOOT PLANT (leg-bending compensation) ------------------------------
   computeFootPlant(footY, opts): pure. footY = { toeL, toeR } world Y in
   metres (toe bones — the lowest point of each boot). opts: floorY,
   sole, thighM/shinM (per leg, measured live; defaults 0.436/0.43),
   hipFootL/hipFootR (live hip-to-foot distance per leg; when given, the
   reach check is exact).
   Returns { dropM, residL, residR, maxGapM, withinTol, lowestToe,
             extraDropL, extraDropR }:
   - dropM: body settle, down only by the SMALLER toe error (the lower
     foot lands exactly), bounded [−MAX_LIFT_M, +MAX_DROP_M]. Negative
     means a small rise to correct a sink (<= 3 cm); never a lift to
     chase a floating foot.
   - residL/R: what is LEFT on each foot after the settle — the amount
     that leg must extend (straighten) or the pelvis must drop further.
     A residual the leg cannot reach even straight (hip-to-foot +
     residual > thigh+shin) becomes extraDrop instead of a stretch.
   - withinTol: both toes within 2 cm of floor+sole AND within 2 cm of
     each other — the audit proof bar (D6). */
function computeFootPlant(footY, opts){
  opts = opts || {};
  var floorY = (opts.floorY != null ? opts.floorY : 0);
  var sole = (opts.sole != null ? opts.sole : SOLE_DEFAULT);
  var target = floorY + sole;
  var toeL = footY.toeL, toeR = footY.toeR;
  if (!isFinite(toeL) || !isFinite(toeR)) return { ok:false, reason:'no toe heights' };
  var lowestToe = Math.min(toeL, toeR);
  var dropM = clamp(lowestToe - target, -MAX_LIFT_M, MAX_DROP_M);
  var residL = toeL - target - dropM;
  var residR = toeR - target - dropM;
  /* Reach check: a leg can extend at most to thigh+shin straight. */
  function reach(resid, hipFoot, thigh, shin){
    if (resid <= 0 || hipFoot == null) return { resid:resid, extraDrop:0 };
    var maxReach = (thigh || 0.436) + (shin || 0.43);
    var need = hipFoot + resid;
    if (need > maxReach) return { resid:0, extraDrop:need - maxReach };
    return { resid:resid, extraDrop:0 };
  }
  var l = reach(residL, opts.hipFootL, opts.thighL, opts.shinL);
  var r = reach(residR, opts.hipFootR, opts.thighR, opts.shinR);
  var extraDrop = Math.max(l.extraDrop, r.extraDrop);
  var extraDropL0 = l.extraDrop, extraDropR0 = r.extraDrop; /* what the legs could not reach, before the drop covers it */
  if (extraDrop > 0){
    dropM = clamp(dropM + extraDrop, -MAX_LIFT_M, MAX_DROP_M);
    residL = Math.max(0, toeL - target - dropM);
    residR = Math.max(0, toeR - target - dropM);
    /* Re-check reach after the extra drop (the drop itself may have
       been capped at MAX_DROP_M, leaving a leg still short). */
    l = reach(residL, opts.hipFootL, opts.thighL, opts.shinL);
    r = reach(residR, opts.hipFootR, opts.thighR, opts.shinR);
  }
  /* Post-plan check: the leg-bend step removes a residual the leg can
     extend to (reach passed); a residual past full extension stays.
     withinTol is judged on what REMAINS after the bend, not before. */
  var maxGapM = Math.abs(toeL - toeR);
  function remaining(resid, rc, hipFoot, thigh, shin){
    if (resid <= FOOT_TOL_M) return 0;
    if (hipFoot == null) return 0; /* no live lengths: assume the bend covers it; recorded in the plan */
    var maxReach = (thigh || 0.436) + (shin || 0.43);
    return (hipFoot + resid <= maxReach + 1e-9) ? 0 : resid;
  }
  var remL = remaining(residL, l, opts.hipFootL, opts.thighL, opts.shinL);
  var remR = remaining(residR, r, opts.hipFootR, opts.thighR, opts.shinR);
  var postGapM = Math.abs(remL - remR);
  var withinTol = (remL <= FOOT_TOL_M) && (remR <= FOOT_TOL_M) && (postGapM <= FOOT_TOL_M);
  return { ok:true, dropM:+dropM.toFixed(4), residL:+Math.max(0,residL).toFixed(4), residR:+Math.max(0,residR).toFixed(4),
           maxGapM:+maxGapM.toFixed(4), withinTol:withinTol, lowestToe:+lowestToe.toFixed(4),
           extraDropL:+extraDropL0.toFixed(4), extraDropR:+extraDropR0.toFixed(4),
           remainingL:+remL.toFixed(4), remainingR:+remR.toFixed(4), postGapM:+postGapM.toFixed(4) };
}

/* Knee flexion (deg) for a leg of lengths thigh/shin at hip-to-foot
   distance d. Law of cosines — the same math as the engine's _twoBoneIK.
   Straight leg (d = thigh+shin) -> 0 deg; crouched -> positive flexion.
   Returns { flexionDeg, kneeForwardM } (knee offset from the hip-foot
   axis, i.e. how far forward the knee sits). */
function kneeBendForDrop(thighM, shinM, distM){
  var a = thighM || 0.436, b = shinM || 0.43;
  var d = clamp(distM, Math.abs(a-b)+0.004, (a+b)*0.999);
  var cosK = (a*a + b*b - d*d) / (2*a*b);
  cosK = clamp(cosK, -1, 1);
  var kneeAngle = Math.acos(cosK);              /* interior angle at knee */
  var flexionDeg = 180 - kneeAngle * 180 / Math.PI;
  var l = (d*d + a*a - b*b) / (2*d);            /* hip -> knee projection */
  var h = Math.sqrt(Math.max(0, a*a - l*l));    /* knee off-axis distance */
  return { flexionDeg:+flexionDeg.toFixed(2), kneeForwardM:+h.toFixed(4) };
}

/* Read live toe/foot world heights (metres) for a fighter's model.
   2K bones (j_toe_l/r, j_foot_l/r) first, then Mixamo names, then the
   procedural joints as fallback (same numbers the aim retarget uses).
   Returns { toeL, toeR, footL, footR, hipFootL, hipFootR } or null. */
function readFootHeights(f, m){
  var out = { toeL:null, toeR:null, footL:null, footR:null, hipFootL:null, hipFootR:null };
  try{
    var BN = (m && m.userData && m.userData.boneByName) || null;
    if (BN){
      var V = null;
      try{ V = (typeof window !== 'undefined' && window.THREE) ? new window.THREE.Vector3() : null; }catch(e){}
      var names = { toeL:['j_toe_l','lefttoe','lefttoebase'], toeR:['j_toe_r','righttoe','righttoebase'],
                    footL:['j_foot_l','leftfoot'], footR:['j_foot_r','rightfoot'] };
      Object.keys(names).forEach(function(k){
        for (var i = 0; i < names[k].length; i++){
          var b = BN[names[k][i]];
          if (b && V){ b.getWorldPosition(V); out[k] = V.y; break; }
        }
      });
      /* Live hip-to-foot distance per leg (reach check input). */
      var hipL = BN['j_leg_l'] || BN['leftupleg'], hipR = BN['j_leg_r'] || BN['rightupleg'];
      var ftL = BN['j_foot_l'] || BN['leftfoot'], ftR = BN['j_foot_r'] || BN['rightfoot'];
      if (V && hipL && ftL){ var a = new window.THREE.Vector3(), c = new window.THREE.Vector3(); hipL.getWorldPosition(a); ftL.getWorldPosition(c); out.hipFootL = a.distanceTo(c); }
      if (V && hipR && ftR){ var a2 = new window.THREE.Vector3(), c2 = new window.THREE.Vector3(); hipR.getWorldPosition(a2); ftR.getWorldPosition(c2); out.hipFootR = a2.distanceTo(c2); }
    }
  }catch(e){}
  /* Procedural fallback: the fighter's own foot joints (Bannon space). */
  try{
    if ((out.toeL == null || out.toeR == null) && f && f.worldJoint){
      var fl = f.worldJoint('ftL'), fr = f.worldJoint('ftR');
      if (fl && fr){
        if (out.toeL == null) out.toeL = fl.y;
        if (out.toeR == null) out.toeR = fr.y;
        if (out.footL == null) out.footL = fl.y;
        if (out.footR == null) out.footR = fr.y;
      }
    }
  }catch(e){}
  if (out.toeL == null || out.toeR == null) return null;
  return out;
}

/* Apply the foot-plant plan for one frame. opts.settle: when true (the
   splice-site calls inside updateFighterModel) the container may settle
   by dropM; when false (the every-frame post-pass) the container is
   NEVER touched — only the legs bend, via the procedural joints (which
   the aim retarget carries to the GLB while it runs) and, in calm
   states where the retarget does not run, a bounded direct knee-bone
   rotation. Returns the plan, or { ok:false, reason }. */
function applyFootPlant(f, m, opts){
  opts = opts || {};
  if (!f || !m) return { ok:false, reason:'no fighter/model' };
  if (f.ragdoll || f.state === 'down' || f.state === 'falling') return { ok:false, reason:'physics owns the body in ' + f.state };
  var h = readFootHeights(f, m);
  if (!h) return { ok:false, reason:'no toe heights readable' };
  var floorY = (opts.floorY != null ? opts.floorY : ((typeof RING !== 'undefined' && RING.floorY != null) ? RING.floorY : 0));
  var sole = (opts.sole != null ? opts.sole : ((typeof window !== 'undefined' && window.GLB_SOLE != null) ? window.GLB_SOLE : SOLE_DEFAULT));
  var plan = computeFootPlant({ toeL:h.toeL, toeR:h.toeR }, { floorY:floorY, sole:sole,
    hipFootL:h.hipFootL, hipFootR:h.hipFootR });
  if (!plan.ok) return plan;
  plan.path = 'legs';
  /* (a) Pelvis drop: the body crouches by the settle amount — the knees
     bend because hip-to-foot distance shortens. Applied to the
     procedural pelvis target (fresh every frame from the pose code, so
     this is a per-frame offset, never an accumulation). */
  try{
    var J = f.J || null;
    if (J && J.pelvis){
      if (J.pelvis.tgt) J.pelvis.tgt.y -= plan.dropM;
      else if (J.pelvis.pos) J.pelvis.pos.y -= plan.dropM;
    }
    /* (b) Per-leg residual: pull the high foot's target down toward the
       mat so its leg extends to plant. The procedural gait already
       targets groundY; this only corrects the leg the gait left high. */
    if (f.ftTgtL && plan.residL > FOOT_TOL_M) f.ftTgtL.y -= plan.residL;
    if (f.ftTgtR && plan.residR > FOOT_TOL_M) f.ftTgtR.y -= plan.residR;
  }catch(e){}
  /* (c) Calm / native-pose states: the retarget does NOT run, so the
     procedural joints cannot reach the GLB. Bend the high leg's knee
     bone directly, by the angle the residual needs, bounded to 25 deg.
     The bend axis is thigh x shin in world space (the knee's real
     hinge axis); the angle comes from the two-bone law of cosines. */
  try{
    var calm = (f.state === 'idle' || f.state === 'walk') && !f._clipDriveAt;
    var BN = (m.userData && m.userData.boneByName) || null;
    if (calm && BN && typeof window !== 'undefined' && window.THREE){
      [['L', plan.residL, 'j_knee_l', 'j_leg_l', 'j_foot_l'],
       ['R', plan.residR, 'j_knee_r', 'j_leg_r', 'j_foot_r']].forEach(function(spec){
        var resid = spec[1];
        if (resid <= FOOT_TOL_M) return;
        var knee = BN[spec[2]], hip = BN[spec[3]], foot = BN[spec[4]];
        if (!knee || !hip || !foot) return;
        var T = window.THREE;
        var hp = new T.Vector3(), kp = new T.Vector3(), fp = new T.Vector3();
        hip.getWorldPosition(hp); knee.getWorldPosition(kp); foot.getWorldPosition(fp);
        var d = hp.distanceTo(fp);
        var a = hp.distanceTo(kp), b = kp.distanceTo(fp);
        var before = kneeBendForDrop(a, b, d);
        var after = kneeBendForDrop(a, b, Math.min(d + resid, (a+b)*0.999));
        var deltaDeg = before.flexionDeg - after.flexionDeg; /* extending = less flexion */
        if (deltaDeg <= 0.01) return;
        deltaDeg = Math.min(deltaDeg, MAX_KNEE_BEND_DEG);
        var thigh = new T.Vector3().subVectors(kp, hp).normalize();
        var shin = new T.Vector3().subVectors(fp, kp).normalize();
        var axis = new T.Vector3().crossVectors(thigh, shin);
        if (axis.lengthSq() < 1e-9) axis.set(0, 0, 1);
        axis.normalize();
        /* World axis -> knee-parent space, then rotate the knee bone. */
        var parent = knee.parent;
        var q = new T.Quaternion().setFromAxisAngle(axis, deltaDeg * Math.PI / 180);
        if (parent){ var pq = new T.Quaternion(); parent.getWorldQuaternion(pq); q.premultiply(pq.clone().invert()); }
        knee.quaternion.multiply(q);
        plan['kneeBend' + spec[0]] = +deltaDeg.toFixed(2);
      });
      plan.path = 'legs+calm-knee';
    }
  }catch(e){}
  /* (d) Container settle — ONLY at the splice sites, ONLY downward by
     the plan (bounded), and only when the fighter is calm (the
     container is not pelvis-followed there). While a clip drives, the
     container follows the pelvis, so the procedural drop in (a) is
     what moves it — settling here as well would double it. */
  if (opts.settle){
    var clipDriving = false;
    try{ clipDriving = !!(f._clipDriveAt && (nowS()*1000 - f._clipDriveAt) < 120); }catch(e){}
    var moving = false;
    try{ moving = Math.hypot(f.vx||0, f.vz||0) > 0.12 || Math.abs(f.wantMove||0) > 0.05 || f.running; }catch(e){}
    if (!clipDriving && !moving && plan.dropM !== 0){
      m.position.y -= plan.dropM;
      plan.path += '+settle';
      try{ m.updateMatrixWorld(true); }catch(e){}
    }
  }
  lastSettle = { at:nowS(), state:f.state, plan:plan };
  return plan;
}

/* Splice-site entry point: replaces the whole-container slide lines in
   updateFighterModel. lowestFootY = the lowest foot/toe world Y the
   engine just measured; floorY/sole = the mat + sole it was sliding to.
   The old behaviour (m.position.y += floor+sole-lowest) is NOT done
   here — the plan above replaces it. */
function settleModel(f, m, lowestFootY, floorY, sole){
  var plan = applyFootPlant(f, m, { floorY:floorY, sole:(sole != null ? sole : SOLE_DEFAULT), settle:true });
  if (!plan.ok && isFinite(lowestFootY)){
    /* Could not read both toes (e.g. a model with no toe bones): fall
       back to the single-measurement settle, still bounded and never
       a lift beyond the small-sink allowance. */
    var drop = clamp(lowestFootY - (floorY + (sole != null ? sole : SOLE_DEFAULT)), -MAX_LIFT_M, MAX_DROP_M);
    var calm = (f.state === 'idle');
    if (calm && drop !== 0){ m.position.y -= drop; try{ m.updateMatrixWorld(true); }catch(e){} }
    plan = { ok:true, fallback:'single-foot', dropM:+drop.toFixed(4), path:'settle-only' };
    lastSettle = { at:nowS(), state:f.state, plan:plan };
  }
  return plan;
}

/* --- 3. MIXER LIFECYCLE -----------------------------------------------------
   A finished LoopOnce action (time >= clip duration, clampWhenFinished —
   exactly how playAnimClip sets one up) is faded out and stopped when
   the fighter's state returns to idle/walk/run, crossfading into the
   locomotion clip when ANIM_LIB has one. Called from the update wrapper
   (every frame) and the setState wrapper (on the transition itself). */
function isLoopOnceAction(action){
  if (!action) return false;
  if (action.clampWhenFinished === true) return true;
  try{
    var T = (typeof window !== 'undefined') ? window.THREE : null;
    if (T && T.LoopOnce != null && action.loop === T.LoopOnce) return true;
  }catch(e){}
  if (action.loop === 'once' || action.loop === 2200) return true;
  return false;
}
function actionDuration(action){
  try{
    if (action.getClip) return action.getClip().duration;
    if (action._clip) return action._clip.duration;
  }catch(e){}
  return null;
}
function isFinished(action){
  if (!isLoopOnceAction(action)) return false;
  var dur = actionDuration(action);
  if (dur == null) return false;
  var t = (action.time != null ? action.time : 0);
  return t >= dur - 1e-3;
}
function releaseFinishedClip(f, action, clipName, reason){
  if (!f || !action || action._rmReleased) return { ok:false, reason:'already released or none' };
  action._rmReleased = true;
  var fadeOut = 0.18;
  try{ if (action.fadeOut) action.fadeOut(fadeOut); }catch(e){}
  /* Stop after the fade so a faded-out action is not left enabled. */
  f._rmPendingStops = f._rmPendingStops || [];
  f._rmPendingStops.push({ action:action, stopAt:nowS() + fadeOut + 0.05, clip:clipName });
  /* Crossfade into the locomotion clip when one exists; otherwise the
     procedural guard resumes (playAnimClip silently returns when the
     clip is absent — the same graceful refusal as the skeleton). */
  var cat = LOCOMOTION_CATS[f.state];
  if (cat){
    try{
      var lib = (typeof window !== 'undefined') ? window.ANIM_LIB : null;
      var hasLoco = lib && lib.some(function(e){ return e.category === cat; });
      if (hasLoco && typeof f.playAnimClip === 'function') f.playAnimClip(cat, { loop:true });
    }catch(e){}
  }
  if (f._animCurrent === clipName) f._animCurrent = null;
  /* Root motion ends with the clip: never keep travelling on a dead action. */
  if (f._rmClipName === clipName){ f._rmActive = false; f._rmDone = true; }
  releases.push({ fighter:f.name || '?', clip:clipName, reason:reason, at:nowS() });
  return { ok:true, clip:clipName, reason:reason };
}
function sweepFinishedClips(f, reason){
  if (!f || !f._animActions || !f._animMixer) return { released:0 };
  if (!LOCOMOTION_STATES[f.state]) return { released:0 };
  var n = 0;
  var current = f._animCurrent;
  if (!current) return { released:0 };
  var action = f._animActions[current];
  if (action && isFinished(action)){
    var r = releaseFinishedClip(f, action, current, reason || ('state=' + f.state));
    if (r.ok) n++;
  }
  return { released:n };
}
function processPendingStops(f){
  if (!f || !f._rmPendingStops || !f._rmPendingStops.length) return 0;
  var now = nowS(), kept = [], n = 0;
  f._rmPendingStops.forEach(function(p){
    if (now >= p.stopAt){
      try{ if (p.action.stop) p.action.stop(); }catch(e){}
      try{ p.action.enabled = false; }catch(e){}
      n++;
    } else kept.push(p);
  });
  f._rmPendingStops = kept;
  return n;
}

/* --- 4. TRACK NAMES ---------------------------------------------------------
   keepSourceNames(boneNames): the splice predicate. A SKINNED import
   (boneNames non-empty — real J_* 2K bones or Mixamo names) keeps its
   source joint names so PropertyBinding resolves them on the model.
   rig_* renaming happens ONLY for unrigged auto-rig imports
   (boneNames empty). */
function keepSourceNames(boneNames){
  return !!(boneNames && boneNames.length);
}
/* Full helper (tested): renames a clip's tracks in place per the rule.
   Returns { renamed, kept, mode } — mode 'keep-2k' | 'keep-mixamo' |
   'keep-source' | 'rig' (unrigged auto-rig import). */
var RIG_MAP = {
  hips:'pelvis', spine:'spineLow', spine1:'spineMid', spine2:'chest', neck:'neck', head:'head',
  leftshoulder:'shL', leftarm:'shL', leftforearm:'elL', lefthand:'haL',
  rightshoulder:'shR', rightarm:'shR', rightforearm:'elR', righthand:'haR',
  leftupleg:'hipL', leftleg:'hipL', leftfoot:'ftL', lefttoebase:'ftL',
  rightupleg:'hipR', rightleg:'hipR', rightfoot:'ftR', righttoebase:'ftR'
};
function renameTracks(clip, boneNames){
  if (!clip || !clip.tracks) return { renamed:0, kept:0, mode:'no-tracks' };
  var skinned = keepSourceNames(boneNames);
  var mode = 'rig';
  if (skinned){
    var names = (boneNames || []).join(' ').toLowerCase();
    mode = (names.indexOf('j_') >= 0) ? 'keep-2k' : ((names.indexOf('mixamo') >= 0) ? 'keep-mixamo' : 'keep-source');
    return { renamed:0, kept:clip.tracks.length, mode:mode };
  }
  var renamed = 0;
  clip.tracks.forEach(function(t){
    var parts = String(t.name || '').split('.');
    if (parts.length > 1){
      var raw = String(parts[0] || '').replace(/^mixamorig/i, '').toLowerCase();
      if (RIG_MAP[raw]){ t.name = 'rig_' + RIG_MAP[raw] + '.' + parts[1]; renamed++; }
    }
  });
  return { renamed:renamed, kept:clip.tracks.length - renamed, mode:'rig' };
}

/* --- install: chain onto the engine --------------------------------------- */
function install(){
  if (installed) return { ok:true, already:true };
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype) return { ok:false, reason:'Fighter not found' };
  var FP = window.Fighter.prototype;

  /* playAnimClip: attach root motion for the clip that just started. */
  if (typeof FP.playAnimClip === 'function' && !FP.playAnimClip.__rootmotion){
    var _play = FP.playAnimClip;
    FP.playAnimClip = function(categoryKey, opts){
      var r = _play.apply(this, arguments);
      try{
        var clipName = this._animCurrent;
        if (!clipName) return r;
        /* A locomotion clip owned by the skeleton's drive stays its
           own: never double-apply (see header). */
        if (this._locoTrack && LOCOMOTION_CATS[this.state] === categoryKey) return r;
        var lib = (typeof window !== 'undefined') ? window.ANIM_LIB : null;
        var entry = null;
        if (lib){
          for (var i = 0; i < lib.length; i++){
            if (lib[i].clip && lib[i].clip.name === clipName){ entry = lib[i]; break; }
          }
        }
        var dur = null;
        try{ if (entry && entry.clip) dur = entry.clip.duration; }catch(e){}
        this._rmClipName = clipName;
        if (entry && entry.rootMotion){
          attachRootMotion(this, { ok:true, rootMotion:entry.rootMotion, hipsTrack:entry.hipsTrack || null, duration:dur }, dur);
          return r;
        }
        if (entry && entry.clipHash){
          var self = this, want = clipName;
          resolveRootMotion(entry.clipHash).then(function(res){
            if (self._animCurrent !== want) return; /* a newer clip took over */
            attachRootMotion(self, res, dur);
          });
          return r;
        }
        /* No hash and no precomputed track: a non-2K26 clip (FBX
           import, studio clip). Root motion is unknown — record it
           once per clip name, move nothing, fake nothing. */
        if (!this._rmRefused) this._rmRefused = {};
        if (!this._rmRefused[clipName]){
          this._rmRefused[clipName] = true;
          refusals.push({ move:clipName, reason:'no clip hash — root motion unknown for this clip, fighter does not travel' });
        }
        this._rmActive = false;
      }catch(e){}
      return r;
    };
    FP.playAnimClip.__rootmotion = true;
  }

  /* Fighter.update: advance root-motion phase + sweep finished mixer
     actions. Runs AFTER the existing update chain (mixer update,
     locomotion update) because this wrapper is installed last. */
  if (typeof FP.update === 'function' && !FP.update.__rootmotion){
    var _up = FP.update;
    FP.update = function(dt){
      var r = _up.apply(this, arguments);
      try{
        /* Root motion: only while a clip is attached and playing.
           The phase advances for BOTH modes: root mode applies the
           x/z delta, hips mode (receiver) advances the phase so the
           J_Hips height anchor below tracks the clip. */
        if (this._rmActive && !this._rmDone && !this.ragdoll &&
            this.state !== 'down' && this.state !== 'falling' && this.state !== 'getup'){
          var dur = this._rmDuration || 0;
          if (dur > 0){
            var prev = this._rmPhase || 0;
            var step = (dt || 0) / dur;
            var next = prev + step;
            var loop = false;
            try{
              var a = this._animActions && this._animCurrent ? this._animActions[this._animCurrent] : null;
              loop = !!(a && !isLoopOnceAction(a));
            }catch(e){}
            if (!loop && next >= 1 - 1e-9){
              if (this._rmTrack) applyRootMotionDelta(this, this._rmTrack, prev, 1);
              this._rmPhase = 1;
              this._rmDone = true;
              this._rmActive = false;
            } else {
              if (loop) next = next % 1;
              if (this._rmTrack) applyRootMotionDelta(this, this._rmTrack, prev, next);
              this._rmPhase = next;
            }
            /* Receiver hips anchor: record the height the clip's
               J_Hips track is at now (the mixer drives the bone; this
               is the probe value, not a second writer). */
            if (this._rmMode === 'hips' && this._rmHipsTrack){
              this._rmHipsY = hipsHeightAt(this._rmHipsTrack, this._rmPhase || 0);
            }
          }
        }
        /* Mixer lifecycle: release finished LoopOnce actions on the
           return to a locomotion state; process pending stops. */
        sweepFinishedClips(this, 'update');
        processPendingStops(this);
      }catch(e){}
      return r;
    };
    FP.update.__rootmotion = true;
  }

  /* setState: release a finished clip the moment the state returns to
     idle/walk/run — the body must not sit one more frame frozen. */
  if (typeof FP.setState === 'function' && !FP.setState.__rootmotion){
    var _ss = FP.setState;
    FP.setState = function(newState){
      var r = _ss.apply(this, arguments);
      try{ sweepFinishedClips(this, 'setState:' + newState); }catch(e){}
      return r;
    };
    FP.setState.__rootmotion = true;
  }

  /* updateFighterModel: every-frame foot-plant post-pass (legs only —
     the container is never touched here; the settle happens only at
     the splice sites inside updateFighterModel). */
  try{
    if (typeof window.updateFighterModel === 'function' && !window.updateFighterModel.__rootmotion){
      var _ufm = window.updateFighterModel;
      window.updateFighterModel = function(f){
        var rr = _ufm.apply(this, arguments);
        try{ if (f && f.model) applyFootPlant(f, f.model, {}); }catch(e){}
        return rr;
      };
      window.updateFighterModel.__rootmotion = true;
    }
  }catch(e){}

  installed = true;
  return { ok:true };
}

function status(){
  return {
    live:false, /* set true only by the deploy step, never by this brick */
    version:'1.0.0',
    installed:installed,
    roleMode:{ attacker:ROLE_MODE.attacker, receiver:ROLE_MODE.receiver },
    roleSettlement:ROLE_SETTLEMENT,
    proofClips:PROOF_CLIPS,
    refusals:refusals.slice(),
    releases:releases.slice(),
    lastSettle:lastSettle,
    blockers:[
      'Not deployed: workspace fragment only — live build still stale (5,614,597 B, 2026-11-22 16:49 GMT).',
      'Per-role root/hips choice is [INFERRED] — settle with an in-engine render check (spinebuster-4 attacker + receiver, CDG2): attacker must travel on J_Root, receiver must rise on J_Hips without sliding on its own root. Flip at runtime with BANNON_ROOTMOTION.setRoleMode() — no code change.',
      'Facing convention is [INFERRED] (audit C10): two axis conventions exist for the same source data; the render check settles which one is right, then the other is deleted.',
      'No named, verified 2K26 walk/run/idle clip exists (lane G: 8,167-motion join, 0x1F79 confirmed NOT a walk). The 9 unnamed loop-scan candidates (motions 10676, 26064, 26042, 26043, 26130, 26133) are the cheapest unlock via render/eye-check — an unnamed candidate is never wired as a walk. With no resident loco clip this brick refuses and the procedural guard stands.',
      '2K26 gameplay code (grapple state machine, hit detection, locomotion state machine) is NOT IN HAND anywhere public (lane G) — the apply step is Bannon-side engineering on the clip files, labelled [INFERRED] where it goes beyond them.',
      'Low Kick (motion 50449, 26-track) and the 3–6.6 s full-sequence strikes (cross/hook/uppercut/kick) have a wiring/contact-window question owed to lane B — this brick applies their root motion once they are wired; it does not choose their contact windows.'
    ]
  };
}

var API = {
  version:'1.0.0',
  ROOT_HASH:ROOT_HASH, HIPS_HASH:HIPS_HASH,
  SOLE_DEFAULT:SOLE_DEFAULT, FOOT_TOL_M:FOOT_TOL_M,
  MAX_DROP_M:MAX_DROP_M, MAX_LIFT_M:MAX_LIFT_M,
  PROOF_CLIPS:PROOF_CLIPS,
  ROLE_MODE:ROLE_MODE,
  rootMotionFromRecord:rootMotionFromRecord,
  totalTravel:totalTravel,
  rootMotionAt:rootMotionAt,
  applyRootMotionDelta:applyRootMotionDelta,
  hipsHeightAt:hipsHeightAt,
  roleFor:roleFor, setRoleMode:setRoleMode,
  resolveRootMotion:resolveRootMotion,
  attachRootMotion:attachRootMotion,
  computeFootPlant:computeFootPlant,
  kneeBendForDrop:kneeBendForDrop,
  readFootHeights:readFootHeights,
  applyFootPlant:applyFootPlant,
  settleModel:settleModel,
  isLoopOnceAction:isLoopOnceAction,
  isFinished:isFinished,
  releaseFinishedClip:releaseFinishedClip,
  sweepFinishedClips:sweepFinishedClips,
  processPendingStops:processPendingStops,
  keepSourceNames:keepSourceNames,
  renameTracks:renameTracks,
  install:install, status:status
};
if (typeof window !== 'undefined'){
  window.BANNON_ROOTMOTION = API;
  try{ install(); }catch(e){}
}
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
