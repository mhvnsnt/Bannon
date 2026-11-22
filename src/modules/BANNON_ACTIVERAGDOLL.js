/* ===== BANNON ACTIVE RAGDOLL — physics replacement brick v1.0.0 =====
 *
 * REPLACES (Mars's order, 2026-11-21): the BROKEN hand-tooled physics in
 * BPHYS.stepAR — the open-loop velocity servo (RATE=30, CAP=22 setLinvel /
 * setAngvel overrides chasing clip targets) that produced THE LAUNCH
 * (root radius 19.36m, animPelvisY 10.83m), the 3x-gravity collapse
 * (world gravity -30), and the bypassed state-stiffness table.
 *
 * REPLACEMENT (2K26's ragdoll + industry physics):
 *  - Layer A — twin-body active ragdoll (the ghost = f.animJoint(), the
 *    EXISTING kinematic animated pose in world space; NO second skeleton).
 *    Force-level PD drive: per-joint torque couples via Rapier addTorque
 *    (ForceBased motor law applied directly — saturates gracefully inside
 *    the solver, unlike setLinvel/setAngvel velocity overrides) + native
 *    ForceBased position motors on the 2 knee revolute joints
 *    (configureMotorPosition). Gravity-compensation torque per limb.
 *  - Layer B — SIMBICON balance FSM (ported params, SimbiconJS MIT) +
 *    Euphoria Balance behaviour architecture (ported parameter set, see
 *    EUPHORIA below): CoM-over-support monitoring, recovery stepping with
 *    two-bone IK foot placement, stance-leg pelvis-height support,
 *    torso-upright assist, fall detection (HasFallen / HasRecoveredBalance).
 *  - Root-motion drive from decoded 2K26 J_Root curves (motion 24 seed
 *    table embedded; kinematic fallback = smoothed, teleport-guarded root
 *    velocity from the validated positions-only channel).
 *  - Per-joint strength dial driven by LIFTPHYS fatigue (read-only):
 *    fresh 1.0, gassed ~0.4, KO/sell ~0.05. Multiplies motor stiffness.
 *  - Grapple docking: dock FIRST (receiver root to the attacker's
 *    J_Opponent anchor), physics second — wraps Fighter.startGrab /
 *    startGroundLift so linkGrab runs on an already-aligned pair.
 *  - Gravity: world gravity set to -9.81 at install (restored on disable).
 *
 * KEPT (not broken): LIFTPHYS model, the 973-clip move system, the
 * selling/stagger state machine, procedural layers (poseAttack kinetic
 * chain, poseGetup), v1.0.8's rebase, the stepAR render tail (_arV sync,
 * stretch clamp, self-collision pushout — carried over verbatim).
 *
 * PROVENANCE (honest accounting — see docs/physics/EUPHORIA_EVIDENCE.md):
 *  - Real Euphoria BEHAVIOUR LAYER wired: Balance behaviour architecture +
 *    parameter set ported from NaturalMotion Morpheme Runtime 5.2 SDK
 *    (euphoriaCore / euphoriaCoreBehaviours source, read as reference);
 *    Endorphin Learning Edition 2.7.1 behaviour library (UserGuide Ch.18)
 *    as the brick's behaviour catalogue; GTA V NM message defaults
 *    (ScriptHookVDotNet EuphoriaHelpers) as tuning vocabulary.
 *  - The real Euphoria RUNTIME (C++ DMS core) cannot run in a browser;
 *    the physics execution layer is Rapier 0.14 + SIMBICON (open
 *    equivalents) driven by the real behaviour architecture. Do NOT claim
 *    "Euphoria installed" — the behaviour layer is ported, the runtime
 *    is not.
 *  - Open equivalents pulled WITH attribution (Mars's rule): mattvb91/
 *    rapierjs-ragdoll, epol1/trr (joint-frame audit: explicit frames,
 *    native limits, connected-body contacts disabled, CCD + 120Hz),
 *    mfirmin/SimbiconJS (MIT — walk preset + COM-feedback law),
 *    sergioabreu-g/active-ragdolls (Apache-2.0 — PD motor pattern).
 *  - 2K26 data: motion 24 root curve (fk-bake/motion24_root.json,
 *    validated 2026-11-20). Locomotion root curves await the MotionArea
 *    extraction (disk-blocked, not this lane) — kinematic fallback live.
 *
 * GATING: the new drive runs ONLY while combat is live (window.__combatLive
 * or the movement brick's isMatchLive). During entrances/menu the ORIGINAL
 * stepAR runs (proven safe there; the base game stages clean). On the
 * false->true gate transition all per-fighter drive state is reset
 * (the v1.0.8 H2 stale-state root cause — see BANNON_MOVEMENT v1.0.9).
 *
 * PLACEMENT: src/modules module (spliced raw by scripts/build_web.cjs at
 * <!--@BANNON_MODULES@-->) — also safe as an appended <script> block:
 * engine globals JOINTS/BONES are read defensively with local fallbacks,
 * LIFTPHYS is read lazily per frame (it is defined AFTER the module
 * marker in the source file), BPHYS is wrapped at install with a
 * watchdog re-wrap.
 *
 * Rapier 0.14.0 API notes (verified from @dimforge/rapier3d-compat@0.14.0
 * .d.ts, 2026-11-21): motors (configureMotorPosition/Velocity/Model)
 * and setLimits exist ONLY on UnitImpulseJoint (revolute/prismatic);
 * spherical joints are plain ImpulseJoint with NO motor/limit API — hence
 * PD torques for all spherical joints + native motors ONLY on the knees
 * (the only revolute joints; elbows are forced spherical in buildAR due
 * to the hinge-axis bug). ImpulseJoint.setContactsEnabled exists (trr
 * pattern: connected-body contacts disabled). World.impulseJoints is an
 * ImpulseJointSet with forEach/get/forEachJointHandleAttachedToRigidBody.
 * World.gravity is settable at runtime. RigidBody.addTorque/addForce/
 * resetTorques/resetForces/mass()/translation()/rotation()/linvel()/
 * angvel() all exist.
 *
 * Kill switch: window.BANNON_ACTIVERAGDOLL_OFF = true (restores the
 * original stepAR + gravity -30 on next frame). Also BANNON_AR_OFF.
 */
window.BANNON_ACTIVERAGDOLL = (function(){
'use strict';
const NS = 'AR';
const VERSION = '1.0.0';
const W = (typeof window !== 'undefined') ? window : (typeof globalThis !== 'undefined' ? globalThis : {});

/* ---------------- config ---------------- */
const CFG = {
  enabled: true,
  earthGravity: true,        // set world gravity to -9.81 at install
  solverIterations: 8,       // keep the movement brick's proven value
  // PD motor law (per-joint torque couples). kp/kd are per-second^2 / per-second;
  // torque = I_eff * (kp*angleErr - kd*angVelAlongAxis) * strength. I_eff is
  // computed per body from body.mass() and the SEG half-extents at runtime
  // (segment masses are TINY, ~0.01-0.04 kg at density 1 — never assume
  // human masses; torque scales must come from the live bodies).
  kpJoint: 40, kdJoint: 11,  // near-critically-damped (kd ~ 2*sqrt(kp)*0.9)
  kpTorso: 55, kdTorso: 13,  // torso upright is stiffer (Euphoria chest assist)
  kpPelvisYaw: 20, kdPelvisYaw: 6,
  gravComp: 1.0,             // Euphoria opposeGravityLegs/Ankles = 1.0
  // root (pelvis) PD force: F = m*(kp*posErr - kd*velErr) + m*g (comp)
  kpRoot: 25, kdRoot: 8, maxRootForce: 2.0,
  // native knee motors (ForceBased): stiffness/damping in Rapier units
  kneeStiffness: 1200, kneeDamping: 120,
  kneeLimits: [-2.6, 0.15],  // engine buildAR limits (rad, motor coords)
  // strength dial clamps
  strengthMin: 0.05, strengthMax: 1.0,
  // balance (Layer B) — see EUPHORIA.Balance for the sourced defaults
  balanceEnabled: true,
  stepTrigger: 0.15,         // CoM-to-support (m) that triggers a recovery step
  fallPelvisY: 0.40,         // pelvis below this = fallen (Euphoria giveUpHeight 0.5, scaled)
  fallLean: 1.05,            // torso lean (rad, ~60 deg) = fallen (Euphoria MaxAngle 60 deg)
  // root-motion drive
  rootMotion: true,
  // grapple docking
  dockDist: 0.62,            // receiver root distance from attacker (m)
  // debug
  debug: false
};

/* ---------------- stats ---------------- */
const ST = {
  installed: false, frames: 0, liveFrames: 0, nonLiveFrames: 0,
  motorsAttached: 0, kneesMotored: 0, steps: 0, falls: 0, recoveries: 0,
  docks: 0, dockFails: 0, errors: 0, lastError: null,
  balanceAmount: 1, comToSupport: 0, trackingErr: 0
};
function log(){ try{ if(CFG.debug && typeof console!=='undefined' && console.log) console.log.apply(console, ['[AR]'].concat([].slice.call(arguments))); }catch(e){} }
function warn(){ try{ if(typeof console!=='undefined' && console.warn) console.warn.apply(console, ['[AR]'].concat([].slice.call(arguments))); }catch(e){} }
function noteErr(e){ ST.errors++; ST.lastError = (e && e.message) || String(e); }

/* ---------------- math (plain objects, node-safe) ---------------- */
function v3(x,y,z){ return {x:x||0, y:y||0, z:z||0}; }
function vadd(a,b){ return {x:a.x+b.x, y:a.y+b.y, z:a.z+b.z}; }
function vsub(a,b){ return {x:a.x-b.x, y:a.y-b.y, z:a.z-b.z}; }
function vscale(a,s){ return {x:a.x*s, y:a.y*s, z:a.z*s}; }
function vdot(a,b){ return a.x*b.x + a.y*b.y + a.z*b.z; }
function vcross(a,b){ return {x:a.y*b.z-a.z*b.y, y:a.z*b.x-a.x*b.z, z:a.x*b.y-a.y*b.x}; }
function vlen(a){ return Math.hypot(a.x,a.y,a.z); }
function vnorm(a){ const l=vlen(a)||1; return {x:a.x/l, y:a.y/l, z:a.z/l}; }
function vdist(a,b){ return Math.hypot(a.x-b.x, a.y-b.y, a.z-b.z); }
function clamp(x,lo,hi){ return x<lo?lo:(x>hi?hi:x); }
function lerp(a,b,t){ return a+(b-a)*t; }
function qConj(q){ return {x:-q.x, y:-q.y, z:-q.z, w:q.w}; }
function qRot(q,v){ // rotate vector v by quaternion q (port of BPHYS _qRot)
  const ix=q.w*v.x+q.y*v.z-q.z*v.y, iy=q.w*v.y+q.z*v.x-q.x*v.z,
        iz=q.w*v.z+q.x*v.y-q.y*v.x, iw=-q.x*v.x-q.y*v.y-q.z*v.z;
  return { x: ix*q.w+iw*-q.x+iy*-q.z-iz*-q.y,
           y: iy*q.w+iw*-q.y+iz*-q.x-ix*-q.z,
           z: iz*q.w+iw*-q.z+ix*-q.y-iy*-q.x };
}
function qFromYto(d){ // quaternion rotating local +Y to unit dir d (port of BPHYS _qFromYto)
  d=vnorm(d); const dot=d.y;
  if(dot>0.999999) return {x:0,y:0,z:0,w:1};
  if(dot<-0.999999) return {x:1,y:0,z:0,w:0};
  const ax={x:d.z,y:0,z:-d.x};
  const q={x:ax.x,y:ax.y,z:ax.z,w:1+dot}, l=Math.hypot(q.x,q.y,q.z,q.w)||1;
  return {x:q.x/l,y:q.y/l,z:q.z/l,w:q.w/l};
}
function axisAngleToVec(axis, angle){ return {x:axis.x*angle, y:axis.y*angle, z:axis.z*angle}; }
/* orientation error between current +Y (world) and target dir: returns
 * {axis, angle} — the shortest-arc rotation taking cur to tgt. */
function yError(curY, tgtDir){
  const c=vnorm(curY), t=vnorm(tgtDir);
  const d=clamp(vdot(c,t),-1,1), ang=Math.acos(d);
  let ax=vcross(c,t); const al=vlen(ax);
  if(al<1e-6){ if(d<0){ // anti-parallel: pick any perpendicular axis
      const ref = Math.abs(t.x)<0.9 ? {x:1,y:0,z:0} : {x:0,y:1,z:0};
      ax=vnorm(vcross(ref,t)); return {axis:ax, angle:Math.PI};
    } return {axis:{x:0,y:0,z:0}, angle:0}; }
  return {axis:vscale(ax,1/al), angle:ang};
}
/* two-bone IK for a leg: hip H, foot target F, lengths L1/L2, knee-hint
 * direction (unit, the direction the knee should point — from the ghost).
 * Returns {thighDir, shinDir, bend} where bend is the signed knee flexion
 * (rad, about the hinge axis H = normalize(cross(thighDir, shinDir))). */
function ikLeg(H, F, L1, L2, kneeHint){
  const d0=vsub(F,H); let d=vlen(d0);
  const maxD=(L1+L2)*0.999, minD=Math.abs(L1-L2)*1.001+0.01;
  d=clamp(d, minD, maxD);
  const dir=vnorm(d0);
  // knee offset direction: component of kneeHint perpendicular to dir
  let kh=vsub(kneeHint, vscale(dir, vdot(kneeHint,dir)));
  if(vlen(kh)<1e-4) kh={x:0,y:0,z:1}; kh=vnorm(kh);
  const a1=(L1*L1 - L2*L2 + d*d)/(2*d);            // along dir from hip
  const h=Math.sqrt(Math.max(0, L1*L1 - a1*a1));   // perpendicular offset
  const K=vadd(vadd(H, vscale(dir,a1)), vscale(kh,h));
  const thighDir=vnorm(vsub(K,H)), shinDir=vnorm(vsub(F,K));
  const Hx=vcross(thighDir, shinDir);
  const ref=vcross(thighDir, kneeHint);
  const sgn=vdot(Hx,ref)>=0 ? 1 : -1;
  const bend=sgn*Math.atan2(vlen(Hx), clamp(vdot(thighDir,shinDir),-1,1));
  return {thighDir:thighDir, shinDir:shinDir, bend:bend, knee:K};
}

/* ---------------- EUPHORIA behaviour layer (ported parameter sets) ----------------
 * Sourced from the real artifacts (see docs/physics/EUPHORIA_EVIDENCE.md):
 *  - Balance.behaviour defaults: Morpheme Runtime 5.2 SDK, euphoriaCoreBehaviours
 *  - GTA V ConfigureBalance defaults: ScriptHookVDotNet EuphoriaHelpers.cs
 *  - Behaviour catalogue + Balance/Stagger/BodyStiffness: Endorphin LE 2.7.1
 *    UserGuide Ch.18 (Behaviour Library). Live in this brick: Balance,
 *    BodyStiffness (as the strength dial), Stagger (as the stagger state
 *    mapping). Tackle / CatchFall / Writhe are NAMED here as the behaviour
 *    catalogue for the follow-up lanes (grapple throws, knockdowns) — they
 *    are NOT live yet and must not be claimed as such.
 */
const EUPHORIA = {
  Balance: {
    // Stand (Balance.behaviour)
    FootBalanceAmount: 481.19, DecelerationAmount: 0.549, MaxAngle: 60,
    FootLength: 0.392, LowerPelvisDistanceWhenFootLifts: 0.457,
    // Step (Balance.behaviour)
    StepPredictionTimeForward: 0.127, StepPredictionTimeBackward: 0.409,
    StepUpDistance: 0.703, StepDownDistance: 0.945, MaxStepLength: 2.0,
    StepDownSpeed: 0.942, FootSeparationFraction: 0.8,
    LowerPelvisAmount: 0.355, StrengthScale: 1.6, DampingRatioScale: 1.135,
    SteppingGravityCompensation: 0.042,
    // Step to Recover (Balance.behaviour)
    RecoverTrigger: 0.15, TimeBeforeShiftingWeight: 0.2, WeightShiftingTime: 0.5,
    // Pose Clamping (Balance.behaviour) — pelvis pitch -45/+25, roll +/-30,
    // yaw +/-45 deg; height 0.4-1.0 m; timescales 0.3 s pos / 0.4 s orient
    PelvisPitchMin: -45, PelvisPitchMax: 25, PelvisRollMax: 30, PelvisYawMax: 45,
    PelvisHeightMin: 0.4, PelvisHeightMax: 1.0,
    // GTA V ConfigureBalance defaults (ScriptHookVDotNet)
    StepHeight: 0.1, LegStiffness: 12.0, PredictionTime: 0.2,
    PredictionTimeHip: 0.3, BalanceAbortThreshold: 0.6, GiveUpHeight: 0.5,
    MaxSteps: 100, MaxBalanceTime: 50.0, LegsApartRestep: 0.2,
    LegsTogetherRestep: 1.0, LegsApartMax: 2.0, OpposeGravityLegs: 1.0,
    OpposeGravityAnkles: 1.0, HipLeanAcc: 0.5, LeanAccMax: 5.0,
    ResistAcc: 0.5, ResistAccMax: 3.0, StableLinSpeedThresh: 0.3
  },
  BodyStiffness: { // Endorphin UserGuide Ch.18: per-part stiffness 0-1, default 0.6
    defaultStiffness: 0.6, pelvis: 0.8, torso: 0.7, head: 0.5,
    upperArm: 0.6, lowerArm: 0.5, upperLeg: 0.7, lowerLeg: 0.6
  },
  Stagger: { // Endorphin UserGuide Ch.18: max steps 5, arms speed 0.8, arms strength 0.6
    maxSteps: 5, armsSpeed: 0.8, armsStrength: 0.6
  },
  // Behaviour catalogue (Endorphin Ch.18 + Morpheme euphoriaCoreBehaviours).
  // status: 'live' = implemented in this brick; 'catalogue' = named for
  // follow-up lanes, NOT implemented here.
  Catalogue: {
    Balance: 'live', BodyStiffness: 'live', Stagger: 'live',
    Tackle: 'catalogue', CatchFall: 'catalogue', Writhe: 'catalogue',
    ArmsBrace: 'catalogue', ArmsWindmill: 'catalogue', HeadDodge: 'catalogue',
    Protect: 'catalogue', Shield: 'catalogue', ReachForBody: 'catalogue',
    ReachForWorld: 'catalogue', FreeFall: 'catalogue', IdleAwake: 'catalogue'
  }
};

/* ---------------- SIMBICON (Layer B) — walk preset, SimbiconJS (MIT) ----------------
 * Ported from mfirmin/SimbiconJS static/simbicon.js. The COM-feedback law:
 *   swingHipTarget = cde*d + cve*com_vel  (sagittal) / cdo*d + cvo*com_vel
 * where d = COM - stance ankle. 4-phase FSM: phases 0/2 timed (dt), phases
 * 1/3 end on foot-contact. Here the FSM corrects the GHOST's foot targets
 * (recovery stepping) rather than replacing the clip gait — the clip's own
 * walk IS the gait; SIMBICON only intervenes when balance is threatened.
 */
const SIMBICON = {
  dt: 0.3, cde: 0, cdo: -2.2, cve: -0.2, cvo: 0, tor: 0,
  swhe: -0.4, swho: 0.7, swke: 1.1, swko: 0.05, stke: 0.05, stko: 0.1,
  ankle: -0.2, torsoKp: 300, torsoKd: 30, waistKp: 600, waistKd: 60
};

/* ---------------- engine tables (local copies; engine globals read defensively) ----------------
 * JOINTS/BONES are top-level consts in the engine script — visible by bare
 * name in the same global lexical environment, but this brick does NOT
 * depend on that: it reads them defensively and falls back to these copies
 * (copied verbatim from BANNON_v150.src.html lines 2730/2779 at base
 * commit 2bf2c80e). SEG/BT/rot/readJoint are BPHYS closure internals, so
 * they are ported here (buildAR lines 14049-14249).
 */
const SEG_L = [
  ['pelvis',[0,0,0],[0.16,0.11,0.12]],
  ['torso',[0,0.33,0],[0.19,0.20,0.13]],
  ['head',[0,0.71,0],[0.11,0.12,0.11]],
  ['uArmL',[0.30,0.41,0],[0.06,0.15,0.06]], ['lArmL',[0.30,0.11,0],[0.05,0.15,0.05]],
  ['uArmR',[-0.30,0.41,0],[0.06,0.15,0.06]], ['lArmR',[-0.30,0.11,0],[0.05,0.15,0.05]],
  ['uLegL',[0.10,-0.29,0],[0.07,0.18,0.07]], ['lLegL',[0.10,-0.67,0],[0.06,0.18,0.06]],
  ['uLegR',[-0.10,-0.29,0],[0.07,0.18,0.07]], ['lLegR',[-0.10,-0.67,0],[0.06,0.18,0.06]]
];
const SEG_HALF = {}; for(const s of SEG_L) SEG_HALF[s[0]] = s[2];
// bone map: segment -> [proximal joint, distal joint] (ghost bone direction)
const BT_L = {
  pelvis:['pelvis','pelvis'], torso:['pelvis','chest'], head:['neck','head'],
  uArmL:['shL','elL'], lArmL:['elL','haL'], uArmR:['shR','elR'], lArmR:['elR','haR'],
  uLegL:['hipL','knL'], lLegL:['knL','ftL'], uLegR:['hipR','knR'], lLegR:['knR','ftR']
};
// joint pairs (parent segment -> child segment) for the 10 ragdoll joints
const JOINT_PAIRS = [
  ['pelvis','torso'], ['torso','head'],
  ['torso','uArmL'], ['uArmL','lArmL'], ['torso','uArmR'], ['uArmR','lArmR'],
  ['pelvis','uLegL'], ['uLegL','lLegL'], ['pelvis','uLegR'], ['uLegR','lLegR']
];
const KNEE_JOINTS = { 'uLegL|lLegL': 'knL', 'uLegR|lLegR': 'knR' }; // revolute (native motors)
const JOINTS_FALLBACK = [
  'pelvis','spineLow','spineMid','chest','neck','head',
  'clavL','clavR','shL','shR','scapL','scapR',
  'elL','elR','faTwL','faTwR','wrL','wrR','haL','haR',
  'hipL','hipR','knL','knR','ankL','ankR','ftL','ftR'
];
const BONES_FALLBACK = [
  ['pelvis','spineLow'],['spineLow','spineMid'],['spineMid','chest'],['chest','neck'],['neck','head'],
  ['chest','clavL'],['chest','clavR'],['clavL','shL'],['clavR','shR'],['clavL','scapL'],['clavR','scapR'],
  ['shL','elL'],['shR','elR'],['elL','faTwL'],['elR','faTwR'],['faTwL','wrL'],['faTwR','wrR'],
  ['wrL','haL'],['wrR','haR'],
  ['pelvis','hipL'],['pelvis','hipR'],['hipL','knL'],['hipR','knR'],['knL','ankL'],['knR','ankR'],
  ['ankL','ftL'],['ankR','ftR'],
  ['shL','shR'],['hipL','hipR'],['pelvis','shL'],['pelvis','shR'],['clavL','clavR'],['scapL','scapR']
];
function engineJOINTS(){ try{ if(typeof JOINTS!=='undefined' && JOINTS && JOINTS.length) return JOINTS; }catch(e){} return JOINTS_FALLBACK; }
function engineBONES(){ try{ if(typeof BONES!=='undefined' && BONES && BONES.length) return BONES; }catch(e){} return BONES_FALLBACK; }
// rot(b, ox,oy,oz): world position of a body-local offset (port of BPHYS rot)
function rotB(b, ox, oy, oz){
  const t=b.translation(), q=b.rotation();
  const p=qRot(q, {x:ox,y:oy,z:oz});
  return {x:t.x+p.x, y:t.y+p.y, z:t.z+p.z};
}
function lerp3(a,b,t){ return {x:lerp(a.x,b.x,t), y:lerp(a.y,b.y,t), z:lerp(a.z,b.z,t)}; }
// readJoint: world position of a named joint from the live bodies
// (verbatim port of BPHYS readJoint, lines 14195-14243).
function readJointL(by, j){
  switch(j){
    case 'pelvis': return rotB(by.pelvis,0,0,0);  case 'chest': return rotB(by.torso,0,0,0);  case 'head': return rotB(by.head,0,0.10,0);
    case 'shL': return rotB(by.uArmL,0,0.15,0); case 'elL': return rotB(by.uArmL,0,-0.15,0); case 'haL': return rotB(by.lArmL,0,-0.15,0);
    case 'shR': return rotB(by.uArmR,0,0.15,0); case 'elR': return rotB(by.uArmR,0,-0.15,0); case 'haR': return rotB(by.lArmR,0,-0.15,0);
    case 'hipL': return rotB(by.uLegL,0,0.18,0); case 'knL': return rotB(by.uLegL,0,-0.18,0); case 'ftL': return rotB(by.lLegL,0,-0.18,0);
    case 'hipR': return rotB(by.uLegR,0,0.18,0); case 'knR': return rotB(by.uLegR,0,-0.18,0); case 'ftR': return rotB(by.lLegR,0,-0.18,0);
    case 'spineLow': return lerp3(rotB(by.pelvis,0,0,0), rotB(by.torso,0,0,0), 0.38);
    case 'spineMid': return lerp3(rotB(by.pelvis,0,0,0), rotB(by.torso,0,0,0), 0.80);
    case 'neck':     return lerp3(rotB(by.torso,0,0,0), rotB(by.head,0,0.10,0), 0.52);
    case 'clavL':    return lerp3(rotB(by.torso,0,0,0), readJointL(by,'shL'), 0.55);
    case 'clavR':    return lerp3(rotB(by.torso,0,0,0), readJointL(by,'shR'), 0.55);
    case 'scapL':    return lerp3(rotB(by.torso,0,0,0), readJointL(by,'shL'), 0.48);
    case 'scapR':    return lerp3(rotB(by.torso,0,0,0), readJointL(by,'shR'), 0.48);
    case 'faTwL':    return lerp3(readJointL(by,'elL'), readJointL(by,'haL'), 0.46);
    case 'faTwR':    return lerp3(readJointL(by,'elR'), readJointL(by,'haR'), 0.46);
    case 'wrL':      return lerp3(readJointL(by,'elL'), readJointL(by,'haL'), 0.79);
    case 'wrR':      return lerp3(readJointL(by,'elR'), readJointL(by,'haR'), 0.79);
    case 'ankL':     return lerp3(readJointL(by,'knL'), readJointL(by,'ftL'), 0.83);
    case 'ankR':     return lerp3(readJointL(by,'knR'), readJointL(by,'ftR'), 0.83);
  }
  return rotB(by.pelvis,0,0,0);
}

/* ---------------- 2K26 root-motion seed: motion 24 ----------------
 * Ground Attack Reversal - Head, 111 frames @60fps, 1.85 s.
 * Source: fk-bake/motion24_root.json (validated 2026-11-20): root travel
 * 225.9 cm, hipsY 94.58 cm standing -> 3.3 cm at contact frame 69, net yaw
 * 1.571 rad, peak root speed 451.2 cm/s. Phases: anticipation 0-15, snap
 * 15-18, burst 18-24, fall_slide 24-69, contact 69, settle 69-95,
 * hold 95-110. Compact table: [x_m, z_m, yaw_rad, hipsY_m] per frame.
 * The curve is in the clip's LOCAL frame (starts at origin, faces -Z... the
 * raw data runs z 0 -> -2.228 m); at drive time it is rotated into world
 * by the fighter's facing at clip start and translated to the start pos.
 * Locomotion (walk/run) curves are NOT decoded yet — see kinematic fallback.
 */
// Motion 24 root curve (compact, generated from fk-bake/motion24_root.json)
// [x_m, z_m, yaw_rad, hipsY_m] per frame @60fps, 111 frames
const M24_FRAMES=[[0.0,0.0,0,0.946],[-0.004,-0.002,-0.029,0.942],[-0.011,-0.009,-0.058,0.939],[-0.02,-0.02,-0.087,0.938],[-0.031,-0.035,-0.116,0.939],[-0.041,-0.053,-0.145,0.941],[-0.051,-0.074,-0.174,0.942],[-0.057,-0.095,-0.204,0.944],[-0.061,-0.112,-0.233,0.944],[-0.064,-0.13,-0.262,0.944],[-0.066,-0.152,-0.291,0.944],[-0.068,-0.176,-0.32,0.943],[-0.07,-0.203,-0.349,0.941],[-0.07,-0.229,-0.524,0.938],[-0.072,-0.25,-0.698,0.934],[-0.074,-0.281,-0.873,0.93],[-0.079,-0.301,0.698,0.922],[-0.086,-0.315,0.698,0.904],[-0.089,-0.332,0.698,0.873],[-0.089,-0.362,0.698,0.832],[-0.086,-0.407,0.698,0.785],[-0.087,-0.465,0.698,0.735],[-0.091,-0.541,0.698,0.689],[-0.096,-0.608,0.698,0.659],[-0.1,-0.674,0.698,0.639],[-0.104,-0.738,0.698,0.623],[-0.106,-0.792,0.698,0.612],[-0.107,-0.836,0.698,0.6],[-0.107,-0.871,0.698,0.587],[-0.104,-0.915,0.698,0.573],[-0.101,-0.961,0.698,0.56],[-0.097,-1.004,0.698,0.548],[-0.092,-1.046,0.698,0.537],[-0.086,-1.087,0.698,0.527],[-0.08,-1.13,0.698,0.516],[-0.074,-1.171,0.707,0.502],[-0.068,-1.211,0.716,0.487],[-0.06,-1.25,0.724,0.473],[-0.055,-1.29,0.733,0.461],[-0.05,-1.33,0.742,0.448],[-0.045,-1.37,0.75,0.433],[-0.043,-1.408,0.759,0.421],[-0.042,-1.446,0.768,0.412],[-0.041,-1.482,0.777,0.403],[-0.04,-1.517,0.785,0.392],[-0.039,-1.55,0.857,0.38],[-0.037,-1.581,0.928,0.365],[-0.035,-1.61,1.0,0.347],[-0.032,-1.638,1.071,0.328],[-0.029,-1.667,1.142,0.31],[-0.026,-1.693,1.214,0.291],[-0.022,-1.716,1.285,0.273],[-0.019,-1.739,1.357,0.255],[-0.015,-1.761,1.428,0.236],[-0.012,-1.782,1.499,0.218],[-0.008,-1.803,1.571,0.2],[-0.005,-1.824,1.571,0.183],[-0.0,-1.844,1.571,0.168],[0.003,-1.864,1.571,0.153],[0.004,-1.882,1.571,0.138],[0.004,-1.899,1.571,0.121],[0.002,-1.917,1.571,0.105],[-0.0,-1.933,1.571,0.089],[-0.002,-1.95,1.571,0.073],[-0.004,-1.966,1.571,0.06],[-0.006,-1.983,1.571,0.048],[-0.006,-2.0,1.571,0.042],[-0.006,-2.016,1.571,0.037],[-0.005,-2.032,1.571,0.034],[-0.003,-2.047,1.571,0.033],[-0.002,-2.062,1.571,0.033],[-0.001,-2.075,1.571,0.034],[0.0,-2.088,1.571,0.036],[0.0,-2.101,1.571,0.038],[-0.0,-2.115,1.571,0.041],[-0.001,-2.126,1.571,0.044],[-0.0,-2.133,1.571,0.046],[0.001,-2.138,1.571,0.049],[0.002,-2.144,1.571,0.053],[0.002,-2.15,1.571,0.056],[0.002,-2.156,1.571,0.06],[0.002,-2.162,1.571,0.063],[0.003,-2.169,1.571,0.067],[0.003,-2.175,1.571,0.07],[0.004,-2.182,1.571,0.074],[0.004,-2.188,1.571,0.077],[0.005,-2.194,1.571,0.08],[0.005,-2.2,1.571,0.083],[0.004,-2.206,1.571,0.086],[0.004,-2.211,1.571,0.088],[0.004,-2.216,1.571,0.089],[0.003,-2.22,1.571,0.091],[0.003,-2.223,1.571,0.092],[0.002,-2.226,1.571,0.093],[0.002,-2.227,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094],[0.001,-2.228,1.571,0.094]];
const ROOT_CURVES = {
  // keyed by clip-name match (substring, case-insensitive). The clip-name
  // plumbing is owned by the 2K-clip wiring lane; rootCurveFor() checks the
  // known fighter fields and falls back to kinematic drive when no curve
  // matches — the brick is fully functional without any curve loaded.
  'motion24': { frames: M24_FRAMES, fps: 60, phases: {anticipation:[0,15],snap:[15,18],burst:[18,24],fall_slide:[24,69],contact:69,settle:[69,95],hold:[95,110]} },
  'ground attack reversal': { frames: M24_FRAMES, fps: 60, phases: {anticipation:[0,15],snap:[15,18],burst:[18,24],fall_slide:[24,69],contact:69,settle:[69,95],hold:[95,110]} }
};
function clipNameOf(f){
  try{
    const c = f._clipName || f.clipName || f._curClip || (f.attackData && f.attackData.name) || (f._move && f._move.name) || '';
    return String(c || '');
  }catch(e){ return ''; }
}
function rootCurveFor(f){
  const nm = clipNameOf(f).toLowerCase();
  if(!nm) return null;
  for(const k in ROOT_CURVES){ if(nm.indexOf(k)>=0) return ROOT_CURVES[k]; }
  return null;
}
/* root-motion velocity from a curve at frame f (m/s, local frame) + hipsY.
 * Returns null outside the table. */
function rootCurveSample(curve, frame){
  const fr = curve.frames;
  const i = clamp(Math.floor(frame), 0, fr.length-2);
  const a = fr[i], b = fr[i+1], dt = 1/(curve.fps||60);
  return { vx:(b[0]-a[0])/dt, vz:(b[1]-a[1])/dt, yaw:b[2], hipsY:b[3],
           vy:(b[3]-a[3])/dt, frame:i };
}

/* ---------------- per-fighter drive state ---------------- */
function newDriveState(){
  return {
    attached: false, joints: {}, knees: {}, buildBend: {},
    com: null, comVel: null, prevCom: null, prevComT: 0,
    balanceAmount: 1, fallen: false, fallT: 0, stepCount: 0,
    swingLeg: null, stepTarget: null, stepT: 0,
    rootVel: null, prevRootPos: null, prevRootT: 0,
    curveStart: null, // {x,z,facing} at clip start for curve frame transform
    lastGhostPelvis: null, lastLive: false,
    strength: 1, errSum: 0, errN: 0
  };
}
function driveState(f){
  if(!f._arDrive) f._arDrive = newDriveState();
  return f._arDrive;
}
function resetDriveState(f){
  // Gate-transition reset: no stale state crosses the entrance->combat
  // boundary (the v1.0.8 H2 root cause). Called when combat goes live.
  f._arDrive = newDriveState();
  try{ f._mvRootV = null; f._mvSup = null; }catch(e){}
  try{ if(f._footAnchorL) f._footAnchorL = null; if(f._footAnchorR) f._footAnchorR = null; }catch(e){}
}

/* ---------------- combat-live gate ---------------- */
function isLive(){
  try{ if(W.__combatLive) return true; }catch(e){}
  try{ if(W.BANNON_MOVEMENT && W.BANNON_MOVEMENT.isMatchLive && W.BANNON_MOVEMENT.isMatchLive()) return true; }catch(e){}
  try{ if(typeof gameState!=='undefined' && gameState && gameState.inMatch) return true; }catch(e){}
  return false;
}

/* ---------------- strength dial (LIFTPHYS -> motor strength) ----------------
 * LIFTPHYS STAYS as the fatigue model; its output becomes motor strength
 * instead of servo gain. Fresh = 1.0, gassed ~0.4, KO/sell ~0.05.
 * LIFTPHYS is read LAZILY (window.BANNON_LIFTPHYS is defined after the
 * module marker): available(m) = MA + MR of f._exert; the movement brick's
 * AF schedule (f._mvAF) is folded in when present.
 */
function stamina01(f){
  if(f.stamina==null) return 1;
  const s = f.stamina>1.5 ? f.stamina/100 : f.stamina;
  return clamp(s, 0, 1);
}
function liftAvailable(f){
  try{
    const L = W.BANNON_LIFTPHYS;
    if(L && L.model && typeof L.model.available==='function' && f._exert)
      return clamp(L.model.available(f._exert), 0, 1);
    if(f._exert && f._exert.MA!=null) return clamp((f._exert.MA||0)+(f._exert.MR||0), 0, 1);
  }catch(e){}
  return 1;
}
function strengthDial(f){
  let s = liftAvailable(f);                       // 1.0 fresh -> 0 gassed
  s = s * (0.4 + 0.6*stamina01(f));               // stamina sag (matches old servo's intent)
  if(f._mvAF!=null) s *= clamp(f._mvAF, 0, 1);    // movement brick AF schedule (GB applyedForce)
  const st = f.state;
  if(st==='ko' || st==='down' || f.ragdoll) s = Math.min(s, 0.05);   // KO/sell: limp
  else if(st==='rocked' || f._staggerT>0) s = Math.min(s, 0.5);      // stagger: half strength
  else if(f.airborne || f.state==='air') s = Math.min(s, 0.7);       // airborne: loose
  if(f._grabHang>0) s *= f._grabHang;             // grabbed: the grip joint leads
  return clamp(s, CFG.strengthMin, CFG.strengthMax);
}

/* ---------------- ghost read ----------------
 * The ghost is f.animJoint() — the EXISTING kinematic animated pose in
 * world space. No second skeleton. readGhost returns the bone directions
 * and joint positions the motors target, plus the balance inputs.
 */
const GHOST_JOINTS = ['pelvis','chest','neck','head','shL','shR','elL','elR','haL','haR','hipL','hipR','knL','knR','ftL','ftR','ankL','ankR'];
function readGhost(f){
  const g = { pos: {}, dir: {} };
  for(const j of GHOST_JOINTS){
    try{ const p = f.animJoint(j); g.pos[j] = {x:p.x, y:p.y, z:p.z}; }
    catch(e){ g.pos[j] = null; }
  }
  for(const seg in BT_L){
    const m = BT_L[seg];
    if(m[0]===m[1]){ g.dir[seg] = null; continue; }
    const a = g.pos[m[0]], b = g.pos[m[1]];
    if(a && b) g.dir[seg] = vnorm(vsub(a, b)); // +Y end = first joint
    else g.dir[seg] = null;
  }
  return g;
}
/* signed knee bend in MOTOR coordinates (rad). H = thigh local +Z in world
 * (the revolute axis frame — see the header note on the 180deg build flip:
 * the thigh body's local +Z points along world -Z when the leg hangs down,
 * so flexion is NEGATIVE in motor coords, matching limits [-2.6, 0.15]).
 * bend = atan2(dot(cross(T,S),H), dot(T,S)) with T = thigh dir, S = shin dir.
 */
function kneeBendMotor(thighDir, shinDir, hingeWorld){
  const cr = vcross(thighDir, shinDir);
  return Math.atan2(vdot(cr, hingeWorld), clamp(vdot(thighDir, shinDir), -1, 1));
}
function hingeWorldOf(thighBody){
  try{ return vnorm(qRot(thighBody.rotation(), {x:0,y:0,z:1})); }
  catch(e){ return {x:0,y:0,z:1}; }
}
/* ghost knee bend for one leg (uses the thigh body's hinge frame). */
function ghostKneeBend(f, g, side){
  const thigh = side==='L' ? 'uLegL' : 'uLegR';
  const b = f._ar && f._ar.byName ? f._ar.byName[thigh] : null;
  const H = b ? hingeWorldOf(b) : {x:0,y:0,z:1};
  const T = g.dir[thigh], S = g.dir[side==='L'?'lLegL':'lLegR'];
  if(!T || !S) return 0;
  return kneeBendMotor(T, S, H);
}

/* ---------------- balance (Layer B): SIMBICON + Euphoria Balance ----------------
 * Monitors CoM vs the support segment (ghost feet), corrects the motor
 * targets when balance is threatened. Outputs: balanceAmount (0-1),
 * HasFallen / HasRecoveredBalance events (Euphoria emitted messages),
 * a recovery step target (foot placement via ikLeg) when the CoM exits
 * the support, and a torso-upright assist when the lean is large.
 * During normal walking the ghost's own feet are the targets — the clip
 * gait is the gait; SIMBICON intervenes only on imbalance.
 */
function supportDistance(com, ftL, ftR){
  // horizontal distance from CoM to the foot support segment (m)
  if(!ftL || !ftR) return 0;
  const ax=ftL.x, az=ftL.z, bx=ftR.x, bz=ftR.z, px=com.x, pz=com.z;
  const abx=bx-ax, abz=bz-az, abl2=abx*abx+abz*abz||1e-9;
  let t=((px-ax)*abx+(pz-az)*abz)/abl2; t=clamp(t,0,1);
  const cx=ax+abx*t, cz=az+abz*t;
  return Math.hypot(px-cx, pz-cz);
}
function balanceStep(f, ds, g, dt, now){
  const out = { balanceAmount: 1, fallen: ds.fallen, stepTarget: null, swingLeg: null,
                torsoAssist: 0, pelvisSupport: 0 };
  if(!CFG.balanceEnabled || !g.pos.pelvis || !g.pos.chest) return out;
  // CoM proxy: pelvis->chest lerp (Euphoria uses the body COM; this tracks it
  // within a few cm for a standing/walking wrestler).
  const com = lerp3(g.pos.pelvis, g.pos.chest, 0.3);
  if(ds.prevCom && ds.prevComT){
    const dtc = Math.max(1e-3, now - ds.prevComT);
    const v = vscale(vsub(com, ds.prevCom), 1/dtc);
    if(vlen(v) < 10) ds.comVel = v; // teleport guard
  }
  ds.prevCom = com; ds.prevComT = now; ds.com = com;
  const comVel = ds.comVel || v3(0,0,0);
  // torso lean (rad from vertical)
  const spineDir = g.dir.torso || {x:0,y:1,z:0};
  const lean = Math.acos(clamp(spineDir.y, -1, 1));
  const dSup = supportDistance(com, g.pos.ftL, g.pos.ftR);
  ST.comToSupport = dSup;
  // --- fall detection (Euphoria: GiveUpHeight / BalanceAbortThreshold) ---
  const pelvisY = g.pos.pelvis.y - ((typeof RING!=='undefined' && RING.floorY)||0) - (f.zoneY||0);
  const isFallen = (pelvisY < CFG.fallPelvisY && !f.grappling && f.state!=='getup') || lean > CFG.fallLean;
  if(isFallen && !ds.fallen){ ds.fallen = true; ds.fallT = now; ST.falls++; log('HasFallen', f.name||''); }
  if(!isFallen && ds.fallen && pelvisY > CFG.fallPelvisY + 0.15 && lean < CFG.fallLean*0.6){
    ds.fallen = false; ST.recoveries++; log('HasRecoveredBalance', f.name||'');
  }
  out.fallen = ds.fallen;
  // balance amount: 1 deep inside support, 0 at/ past the abort threshold
  const abort = EUPHORIA.Balance.BalanceAbortThreshold;
  out.balanceAmount = clamp(1 - dSup/abort, 0, 1);
  if(ds.fallen) out.balanceAmount = 0;
  ds.balanceAmount = out.balanceAmount;
  ST.balanceAmount = out.balanceAmount;
  // --- recovery step (Euphoria Step to Recover trigger 0.15 m) ---
  if(!ds.fallen && dSup > CFG.stepTrigger && ds.stepT <= 0){
    // capture point: CoM + v * prediction time (Euphoria 0.127 fwd / 0.409 back;
    // use the GTA PredictionTime 0.2 s as the blended default, hip 0.3 s).
    const pt = EUPHORIA.Balance.PredictionTime;
    const cap = { x: com.x + comVel.x*pt, y: 0, z: com.z + comVel.z*pt };
    // swing leg = the foot FARTHER from the capture point (it has to move)
    const dL = g.pos.ftL ? vdist({x:cap.x,y:0,z:cap.z},{x:g.pos.ftL.x,y:0,z:g.pos.ftL.z}) : 0;
    const dR = g.pos.ftR ? vdist({x:cap.x,y:0,z:cap.z},{x:g.pos.ftR.x,y:0,z:g.pos.ftR.z}) : 0;
    const swing = dL > dR ? 'L' : 'R';
    // step target: capture point, clamped to MaxStepLength from the stance foot
    const stanceFt = swing==='L' ? g.pos.ftR : g.pos.ftL;
    let tgt = {x:cap.x, z:cap.z};
    if(stanceFt){
      const dx=tgt.x-stanceFt.x, dz=tgt.z-stanceFt.z, dl=Math.hypot(dx,dz);
      const maxL = EUPHORIA.Balance.MaxStepLength;
      if(dl > maxL){ tgt.x = stanceFt.x + dx/dl*maxL; tgt.z = stanceFt.z + dz/dl*maxL; }
    }
    // SIMBICON COM-feedback refinement on the step direction (cde/cdo/cve/cvo):
    // swingHipTarget = cde*d + cve*com_vel (sagittal) — applied as a small
    // correction along the CoM-to-stance-ankle vector.
    if(stanceFt){
      const dvec = {x: com.x-stanceFt.x, z: com.z-stanceFt.z};
      tgt.x += SIMBICON.cde*dvec.x + SIMBICON.cve*comVel.x*0.1;
      tgt.z += SIMBICON.cdo*dvec.z*0.1 + SIMBICON.cvo*comVel.z*0.1;
    }
    ds.swingLeg = swing; ds.stepTarget = tgt; ds.stepT = 0.35; // step duration (s)
    ST.steps++;
    log('recovery step', swing, 'to', tgt.x.toFixed(2), tgt.z.toFixed(2), 'dSup', dSup.toFixed(2));
  }
  if(ds.stepT > 0){
    ds.stepT -= dt;
    out.stepTarget = ds.stepTarget; out.swingLeg = ds.swingLeg;
    if(ds.stepT <= 0){ ds.swingLeg = null; ds.stepTarget = null; }
  }
  // --- torso-upright assist (Euphoria ChestToPelvisRatio 0.5): extra torso
  // stiffness when leaning, scaled by how far past 15 deg the lean is.
  out.torsoAssist = clamp((lean - 0.26) / 0.5, 0, 1);
  // --- stance-leg pelvis support: extra upward force when the pelvis sags
  // below the ghost target (Euphoria Balance holds pelvis height).
  const pelBody = f._ar && f._ar.byName ? f._ar.byName.pelvis : null;
  if(pelBody){
    const py = pelBody.translation().y;
    const sag = g.pos.pelvis.y - py;
    if(sag > 0.03) out.pelvisSupport = clamp(sag/0.15, 0, 1);
  }
  return out;
}

/* ---------------- joint attach (buildAR wrap) ----------------
 * After the original buildAR creates the 11 bodies + 10 joints, enumerate
 * the world's impulse joints, match them to the fighter's body pairs,
 * disable connected-body contacts (trr pattern — self-collision between
 * joined bodies is a jitter source), and configure the 2 knee revolute
 * joints with native ForceBased motors (stiffness 0 at attach = parked;
 * enabled only during live drive). Record the build-time knee bend so the
 * motor target is the DELTA from the build pose (motor angle 0 = build pose).
 */
function attachMotors(f){
  const ds = driveState(f);
  const w = W.__bpw;
  if(!w || !f._ar || !f._ar.byName) return false;
  const by = f._ar.byName;
  const handleOf = {}; for(const nm in by){ try{ handleOf[by[nm].handle] = nm; }catch(e){} }
  ds.joints = {}; ds.knees = {}; ds.buildBend = {};
  let found = 0;
  try{
    const set = w.impulseJoints;
    if(!set || typeof set.forEach!=='function') return false;
    set.forEach(function(j){
      try{
        if(!j || !j.isValid || !j.isValid()) return;
        const b1 = j.body1(), b2 = j.body2();
        if(!b1 || !b2) return;
        const n1 = handleOf[b1.handle], n2 = handleOf[b2.handle];
        if(!n1 || !n2) return; // not this fighter's joint (grapple links etc.)
        const key = n1+'|'+n2;
        ds.joints[key] = j; found++;
        try{ j.setContactsEnabled(false); }catch(e){} // trr: no self-collision
        if(KNEE_JOINTS[key]){
          try{
            if(typeof j.configureMotorModel==='function' && typeof RAPIER!=='undefined')
              j.configureMotorModel(RAPIER.MotorModel.ForceBased);
            if(typeof j.configureMotorPosition==='function')
              j.configureMotorPosition(0, 0, 0); // parked until live drive
            ds.knees[key] = j;
          }catch(e){ noteErr(e); }
        }
      }catch(e){ noteErr(e); }
    });
  }catch(e){ noteErr(e); return false; }
  // record build-time knee bends (ghost pose at build)
  try{
    const g = readGhost(f);
    for(const key in ds.knees){
      const side = KNEE_JOINTS[key]==='knL' ? 'L' : 'R';
      ds.buildBend[key] = ghostKneeBend(f, g, side);
    }
  }catch(e){ noteErr(e); }
  ds.attached = found >= 10;
  ST.motorsAttached = found; ST.kneesMotored = Object.keys(ds.knees).length;
  log('attached', found, 'joints,', ST.kneesMotored, 'knee motors', f.name||'');
  return ds.attached;
}

/* ---------------- drive (Layer A): PD torque couples + knee motors + root force ----------------
 * Force-level drive. Every frame (live only):
 *  1. resetTorques/resetForces on all 11 bodies (torques are per-frame).
 *  2. Per-joint PD torque: child body +tau, parent body -tau (proper joint
 *     motor pair — conserves angular momentum, matches how ForceBased
 *     motors act inside the solver). tau = I_eff*(kp*angle - kd*w).
 *     I_eff from live body.mass() + SEG half-extents (cuboid inertia).
 *  3. Gravity compensation per limb (Euphoria GravityCompensation pattern):
 *     tau_gc = r x (m*g), r = joint anchor -> body COM.
 *  4. Knees: native ForceBased motor (configureMotorPosition) — target =
 *     ghost bend delta from build pose, clamped to the anatomical limits.
 *     The knee PD torque is SKIPPED (no double drive).
 *  5. Pelvis: PD force toward the ghost pelvis + root-motion velocity
 *     target + gravity comp + balance pelvis support; yaw torque toward
 *     the ghost root yaw.
 * Deadzones (from the old servo's proven values): orientation deadzone
 * 0.06 rad, linear deadzone 0.018 m — below these the drive tapers to 0
 * (kills idle seizure jitter).
 */
function inertiaOf(body, half){
  // cuboid inertia about the body's local axes, averaged (scalar I_eff)
  const m = body.mass ? body.mass() : 0.02;
  const hx=half[0], hy=half[1], hz=half[2];
  const ix = m*(hy*hy+hz*hz)/3, iy = m*(hx*hx+hz*hz)/3, iz = m*(hx*hx+hy*hy)/3;
  return Math.max(1e-6, (ix+iy+iz)/3);
}
function bodyYWorld(body){
  const q = body.rotation();
  return vnorm(qRot(q, {x:0,y:1,z:0}));
}
function driveJoints(f, ds, g, strength, bal, dt){
  const by = f._ar.byName;
  // reset torques/forces (per-frame accumulation)
  for(const nm in by){ try{ by[nm].resetTorques(true); by[nm].resetForces(true); }catch(e){} }
  const G = 9.81;
  // per-joint PD torque couples
  for(const pair of JOINT_PAIRS){
    const parent = pair[0], child = pair[1];
    const key = parent+'|'+child;
    const bChild = by[child], bParent = by[parent];
    if(!bChild || !bParent) continue;
    // knees: native motor only (no PD torque — no double drive)
    if(ds.knees[key]){
      let target;
      if(bal.swingLeg && ((bal.swingLeg==='L' && key==='uLegL|lLegL') || (bal.swingLeg==='R' && key==='uLegR|lLegR')) && bal.ikBend!=null && bal.ikBend[key]!=null){
        target = bal.ikBend[key] - (ds.buildBend[key]||0);
      } else {
        const side = KNEE_JOINTS[key]==='knL' ? 'L' : 'R';
        target = ghostKneeBend(f, g, side) - (ds.buildBend[key]||0);
      }
      target = clamp(target, CFG.kneeLimits[0], CFG.kneeLimits[1]);
      try{
        const stiff = CFG.kneeStiffness * strength;
        const damp = CFG.kneeDamping * strength;
        ds.knees[key].configureMotorPosition(target, stiff, damp);
      }catch(e){ noteErr(e); }
      continue;
    }
    // target bone direction: ghost, or IK override during a recovery step
    let tgtDir = g.dir[child];
    if(bal.swingLeg && bal.ikDir && bal.ikDir[child]) tgtDir = bal.ikDir[child];
    if(!tgtDir) continue;
    const curY = bodyYWorld(bChild);
    const err = yError(curY, tgtDir);
    if(err.angle < 0.06 && !bal.torsoAssist) {
      // inside the deadzone: still apply gravity comp (holds the pose)
    }
    const isTorso = child==='torso';
    const kp = (isTorso ? CFG.kpTorso : CFG.kpJoint) * (isTorso ? (1 + bal.torsoAssist*0.8) : 1);
    const kd = isTorso ? CFG.kdTorso : CFG.kdJoint;
    const I = inertiaOf(bChild, SEG_HALF[child] || [0.1,0.1,0.1]);
    const av = bChild.angvel();
    const wAlong = vdot(av, err.axis);
    const ang = Math.max(0, err.angle - 0.06); // deadzone taper
    const mag = I * (kp*ang - kd*wAlong) * strength;
    const tau = vscale(err.axis, mag);
    // gravity compensation: tau = r x (m*g), r = joint anchor -> COM.
    // Anchor is at the child's +Y end (+halfY along the bone); COM at center.
    const halfY = (SEG_HALF[child]||[0,0.15,0])[1];
    const r = vscale(curY, -halfY);
    const m = bChild.mass ? bChild.mass() : 0.02;
    const gc = vcross(r, {x:0, y:-m*G*CFG.gravComp, z:0});
    const tauTotal = vadd(tau, gc);
    try{ bChild.addTorque(tauTotal, true); }catch(e){ noteErr(e); }
    try{ bParent.addTorque(vscale(tauTotal, -1), true); }catch(e){}
  }
  // head: keep the head upright-ish toward the ghost neck->head dir is already
  // covered by the torso->head pair above (child=head). No extra work.
}
function rootMotionVelocity(f, ds, g, dt, now){
  // Returns {vx, vy, vz, yaw} target velocity for the pelvis, or null.
  // Priority: (1) 2K root curve for the current clip; (2) kinematic fallback
  // (smoothed ghost-root velocity, teleport-guarded).
  const curve = CFG.rootMotion ? rootCurveFor(f) : null;
  if(curve){
    // frame index from clip progress: use the fighter's clip clock if present
    let frame = 0;
    try{
      if(f._clipFrame!=null) frame = f._clipFrame;
      else if(f._clipT!=null) frame = f._clipT*(curve.fps||60);
      else if(f._clipDriveAt!=null) frame = (now - f._clipDriveAt)*(curve.fps||60);
    }catch(e){}
    const s = rootCurveSample(curve, frame);
    if(s){
      // rotate the local (vx,vz) into world by the facing at clip start
      const cs = ds.curveStart || {x:0, z:0, facing: f.facing||0};
      const fx = -Math.cos(cs.facing), fz = Math.sin(cs.facing); // forward
      const rx = -fz, rz = fx; // right (90 deg CCW from forward in xz)
      // local frame: clip +x = right, +z = backward (data runs z 0 -> -2.2
      // for a forward reversal); map local -z to forward.
      const vx = rx*s.vx - fx*s.vz;
      const vz = rz*s.vx - fz*s.vz;
      return {vx:vx, vy:s.vy, vz:vz, yaw:s.yaw, hipsY:s.hipsY, fromCurve:true};
    }
  }
  // kinematic fallback: smoothed ghost-root velocity (validated positions-only
  // channel; teleport-guarded at 10 m/s like the movement brick).
  const pel = g.pos.pelvis;
  if(!pel) return null;
  if(ds.prevRootPos && ds.prevRootT){
    const dtc = Math.max(1e-3, now - ds.prevRootT);
    const v = vscale(vsub(pel, ds.prevRootPos), 1/dtc);
    if(vlen(v) < 10){
      if(!ds.rootVel) ds.rootVel = v;
      else { const a = 0.25; ds.rootVel = {x:lerp(ds.rootVel.x,v.x,a), y:lerp(ds.rootVel.y,v.y,a), z:lerp(ds.rootVel.z,v.z,a)}; }
    }
  }
  ds.prevRootPos = pel; ds.prevRootT = now;
  if(!ds.rootVel) return null;
  return {vx:ds.rootVel.x, vy:ds.rootVel.y, vz:ds.rootVel.z, yaw: f.facing||0, hipsY: pel.y, fromCurve:false};
}
function driveRoot(f, ds, g, strength, bal, rmv, dt){
  const by = f._ar.byName;
  const pel = by.pelvis; if(!pel) return;
  const tgt = g.pos.pelvis; if(!tgt) return;
  const p = pel.translation(), v = pel.linvel();
  const m = pel.mass ? pel.mass() : 0.04;
  // position PD toward the ghost pelvis
  const err = vsub(tgt, p);
  const errLen = vlen(err);
  if(errLen < 0.018) { /* inside deadzone: hold with gravity comp only */ }
  const tv = rmv || {vx:0, vy:0, vz:0};
  const verr = {x: v.x-tv.vx, y: v.y-tv.vy, z: v.z-tv.vz};
  let F = { x: m*(CFG.kpRoot*err.x - CFG.kdRoot*verr.x),
            y: m*(CFG.kpRoot*err.y - CFG.kdRoot*verr.y) + m*9.81,
            z: m*(CFG.kpRoot*err.z - CFG.kdRoot*verr.z) };
  // balance pelvis support: extra upward force when sagging
  if(bal.pelvisSupport > 0) F.y += m*9.81*bal.pelvisSupport*0.8;
  // scale by strength (a gassed fighter's root drive weakens; the body sags)
  F = vscale(F, 0.3 + 0.7*strength);
  const fLen = vlen(F);
  if(fLen > CFG.maxRootForce) F = vscale(F, CFG.maxRootForce/fLen);
  try{ pel.addForce(F, true); }catch(e){ noteErr(e); }
  // yaw torque toward the ghost root yaw (from the facing)
  try{
    const yawT = f.facing!=null ? f.facing : 0;
    // current pelvis yaw from its rotation
    const q = pel.rotation();
    const fwd = vnorm(qRot(q, {x:0,y:0,z:1})); // pelvis local +Z as facing proxy
    const tgtFwd = {x:-Math.cos(yawT), y:0, z:Math.sin(yawT)};
    const yawErr = Math.atan2(vcross(fwd,tgtFwd).y, clamp(vdot(fwd,tgtFwd),-1,1));
    const I = inertiaOf(pel, SEG_HALF.pelvis);
    const av = pel.angvel();
    const ty = I*(CFG.kpPelvisYaw*yawErr - CFG.kdPelvisYaw*av.y)*strength;
    pel.addTorque({x:0, y:ty, z:0}, true);
  }catch(e){ noteErr(e); }
  // tracking error stat (pelvis |body - ghost|)
  ds.errSum += errLen; ds.errN++;
  if(ds.errN >= 60){ ST.trackingErr = ds.errSum/ds.errN; ds.errSum = 0; ds.errN = 0; }
}

/* ---------------- stepAR replacement ----------------
 * Replaces BPHYS.stepAR. Same call site (Fighter.update, RK_BODY && ready),
 * same prologue (ready check, _arInit seed, buildAR + re-anchor), same
 * render tail (carried over verbatim). The DRIVE is replaced:
 *  - non-live (entrances/menu): the ORIGINAL stepAR (proven safe there).
 *  - live: PD torque couples + knee motors + root force + balance.
 * On the gate transition (non-live -> live) the drive state is reset.
 */
let _origStepAR = null, _origBuildAR = null;
function renderTail(f){
  // _arV sync + stretch clamp + self-collision pushout — VERBATIM port of
  // the original stepAR tail (lines 14355-14430), with local readJoint/JOINTS/BONES.
  const JOINTS = engineJOINTS(), BONES = engineBONES();
  if(f._arV){ const _fy=((typeof RING!=='undefined'&&RING.floorY)||0)+(f.zoneY||0)+0.015, _MAXSTEP=0.26;
    const _fast=(f.grappling||f.grabbedBy||f.state==='deliver'||f.state==='grabbed'||f.ragdoll||f.state==='getup');
    for(const j of JOINTS){ const v=f._arV[j]; if(!v) continue; const p=readJointL(f._ar.byName,j); if(!p) continue;
      let nx=p.x, ny=p.y, nz=p.z;
      if(!_fast){ const dx=nx-v.pos.x, dy=ny-v.pos.y, dz=nz-v.pos.z, dd=Math.hypot(dx,dy,dz);
        if(dd>_MAXSTEP && dd<1.0){ const sc=_MAXSTEP/dd; nx=v.pos.x+dx*sc; ny=v.pos.y+dy*sc; nz=v.pos.z+dz*sc; }
        if(ny<_fy) ny=_fy; }
      v.pos.x=nx; v.pos.y=ny; v.pos.z=nz; } }
  if(f._arV && f.boneLen){ const _MX=(W.RK_STRETCH_MAX!=null?W.RK_STRETCH_MAX:1.12);
    for(let _pass=0;_pass<2;_pass++){ for(let bi=0;bi<BONES.length;bi++){ const _a=BONES[bi][0],_c=BONES[bi][1],_rest=f.boneLen[bi]; const A=f._arV[_a],C=f._arV[_c]; if(!A||!C||!_rest) continue;
      const ex=C.pos.x-A.pos.x,ey=C.pos.y-A.pos.y,ez=C.pos.z-A.pos.z,d=Math.hypot(ex,ey,ez)||1e-6;
      if(d>_rest*_MX){ const s=(_rest*_MX)/d; C.pos.x=A.pos.x+ex*s; C.pos.y=A.pos.y+ey*s; C.pos.z=A.pos.z+ez*s; } } } }
  if(f._arV && f._arV.pelvis && f._arV.head && !(f.grappling||f.grabbedBy||f.state==='deliver'||f.state==='grabbed'||f.ragdoll)){
    const _R=0.15, _ax=f._arV.pelvis.pos, _bx=f._arV.head.pos;
    const _abx=_bx.x-_ax.x, _aby=_bx.y-_ax.y, _abz=_bx.z-_ax.z, _abl2=(_abx*_abx+_aby*_aby+_abz*_abz)||1e-6;
    for(const _lj of ['haL','haR','ftL','ftR']){ const _J=f._arV[_lj]; if(!_J) continue;
      let _t=((_J.pos.x-_ax.x)*_abx+(_J.pos.y-_ax.y)*_aby+(_J.pos.z-_ax.z)*_abz)/_abl2; _t=_t<0?0:_t>1?1:_t;
      const _cx=_ax.x+_abx*_t, _cy=_ax.y+_aby*_t, _cz=_ax.z+_abz*_t;
      const _ox=_J.pos.x-_cx, _oy=_J.pos.y-_cy, _oz=_J.pos.z-_cz, _od=Math.hypot(_ox,_oy,_oz)||1e-6;
      if(_od<_R){ const _ps=(_R-_od)/_od; _J.pos.x+=_ox*_ps; _J.pos.y+=_oy*_ps; _J.pos.z+=_oz*_ps; } } }
}
function stepARNew(f){
  ST.frames++;
  const live = isLive();
  const ds = driveState(f);
  if(live && !ds.lastLive){ resetDriveState(f); }
  const ds2 = driveState(f); // resetDriveState replaces f._arDrive
  ds2.lastLive = live;
  if(!live){
    ST.nonLiveFrames++;
    if(_origStepAR){ try{ _origStepAR(f); }catch(e){ noteErr(e); } }
    return;
  }
  ST.liveFrames++;
  try{
    if(!f._arV || !f._arSeed){ if(typeof f._arInit==='function') f._arInit(); }
    const pel = f.animJoint('pelvis');
    if(!f._ar){ if(_origBuildAR) _origBuildAR(f); }
    else { const p=f._ar.byName.pelvis.translation(); if(Math.hypot(p.x-pel.x,p.y-pel.y,p.z-pel.z)>1.4){ if(_origBuildAR) _origBuildAR(f); } }
    if(!f._ar) return;
    if(!ds2.attached) attachMotors(f);
    const now = (typeof performance!=='undefined' ? performance.now() : Date.now())/1000;
    const dt = 1/60;
    const g = readGhost(f);
    const strength = strengthDial(f);
    ds2.strength = strength;
    const bal = balanceStep(f, ds2, g, dt, now);
    // recovery-step IK: override the swing leg's bone targets + knee bend
    if(bal.stepTarget && bal.swingLeg){
      const side = bal.swingLeg;
      const hip = g.pos[side==='L'?'hipL':'hipR'];
      const kn = g.pos[side==='L'?'knL':'knR'];
      const ft = g.pos[side==='L'?'ftL':'ftR'];
      if(hip && kn && ft){
        const L1 = Math.max(0.05, vdist(hip, kn)), L2 = Math.max(0.05, vdist(kn, ft));
        const floorY = ((typeof RING!=='undefined'&&RING.floorY)||0)+(f.zoneY||0);
        const F = {x:bal.stepTarget.x, y:floorY+0.05+EUPHORIA.Balance.StepHeight*0.5, z:bal.stepTarget.z};
        const kneeHint = vnorm(vsub(kn, hip)); // ghost knee direction
        const ik = ikLeg(hip, F, L1, L2, kneeHint);
        bal.ikDir = bal.ikDir || {};
        bal.ikDir[side==='L'?'uLegL':'uLegR'] = ik.thighDir;
        bal.ikDir[side==='L'?'lLegL':'lLegR'] = ik.shinDir;
        bal.ikBend = bal.ikBend || {};
        const thighB = f._ar.byName[side==='L'?'uLegL':'uLegR'];
        const H = thighB ? hingeWorldOf(thighB) : {x:0,y:0,z:1};
        bal.ikBend[side==='L'?'uLegL|lLegL':'uLegR|lLegR'] = kneeBendMotor(ik.thighDir, ik.shinDir, H);
      }
    }
    // fallen: motors go limp (Euphoria FallType RampDownStiffness)
    const effStrength = bal.fallen ? CFG.strengthMin : strength;
    driveJoints(f, ds2, g, effStrength, bal, dt);
    const rmv = rootMotionVelocity(f, ds2, g, dt, now);
    driveRoot(f, ds2, g, effStrength, bal, rmv, dt);
    renderTail(f);
  }catch(e){ noteErr(e); if(CFG.debug) warn('stepARNew error', e); }
}
stepARNew.__activeragdoll = 1; // marker: the movement brick's selfTest checks ownership

/* ---------------- buildAR wrap ----------------
 * Call the original buildAR, then attach motors. Also records the clip
 * start frame for root-motion curve transforms.
 */
function buildARWrap(f){
  let r;
  if(_origBuildAR){ try{ r = _origBuildAR(f); }catch(e){ noteErr(e); } }
  try{
    if(f._ar) {
      const ds = driveState(f);
      ds.attached = false;
      attachMotors(f);
      // curve frame anchor: the fighter's root at build time
      try{ const p = f.animJoint('pelvis'); ds.curveStart = {x:p.x, z:p.z, facing: f.facing||0}; }catch(e){}
    }
  }catch(e){ noteErr(e); }
  return r;
}

/* ---------------- grapple docking ----------------
 * Dock FIRST, physics second. Wraps Fighter.prototype.startGrab and
 * startGroundLift: before the original runs (which calls linkGrab and
 * ties the bodies wherever they happen to be), snap the receiver's root
 * to the attacker's J_Opponent anchor — receiver at attacker pos +
 * facing * dockDist, receiver facing = attacker facing + PI, receiver
 * horizontal velocity zeroed, ragdoll dropped so it rebuilds at the
 * docked pose, stale movement state reset. linkGrab then couples an
 * already-aligned pair.
 * NOTE: there is no J_Opponent/J_Dock concept in the engine yet — the
 * anchor here is computed from the attacker's root + facing (the
 * J_Opponent anchor the foundation doc specifies). The 2K-clip wiring
 * lane may later supply a per-move dock offset; dockOffsetFor() is the
 * seam (returns null = default anchor).
 */
function dockOffsetFor(a, d){
  try{
    if(W.BANNON_DOCK_OFFSETS && a.grapplePos && W.BANNON_DOCK_OFFSETS[a.grapplePos])
      return W.BANNON_DOCK_OFFSETS[a.grapplePos];
  }catch(e){}
  return null;
}
function dockReceiver(a, d){
  try{
    if(!a || !d || !a.root || !d.root) return false;
    const off = dockOffsetFor(a, d) || {dist: CFG.dockDist, angle: 0};
    const fx = -Math.cos(a.facing||0), fz = Math.sin(a.facing||0);
    const ax = a.root.position.x, az = a.root.position.z;
    const dist = off.dist!=null ? off.dist : CFG.dockDist;
    const tx = ax + fx*dist, tz = az + fz*dist;
    // receiver faces the attacker
    const nFacing = (a.facing||0) + Math.PI;
    d.root.position.x = tx; d.root.position.z = tz;
    d.root.rotation.y = nFacing;
    d.facing = nFacing;
    if(d._mvRootV) d._mvRootV = null;
    if(d._mvSup) d._mvSup = null;
    try{ if(d._footAnchorL) d._footAnchorL = null; if(d._footAnchorR) d._footAnchorR = null; }catch(e){}
    // drop the receiver's ragdoll so it rebuilds at the docked pose
    try{ if(W.BPHYS && W.BPHYS.dropAR) W.BPHYS.dropAR(d); }catch(e){}
    try{ if(d._arDrive) d._arDrive.attached = false; }catch(e){}
    ST.docks++;
    return true;
  }catch(e){ noteErr(e); ST.dockFails++; return false; }
}
let _origStartGrab = null, _origStartGroundLift = null;
// The engine's startGrab/startGroundLift take NO arguments — they resolve
// the defender via this.opponent() internally. An earlier version of this
// wrap assumed a defender parameter (function(d){...}), so `d` was ALWAYS
// undefined at every call site (p.startGrab() / f.startGrab()) and
// dockReceiver silently no-op'd (its !d guard) — the whole docking feature
// was dead. Resolve the defender here with the same opponent() call, and
// guard the dock with the range check so a FAILED grab (out of range, wrong
// state) does not teleport the receiver for nothing.
function _dockTarget(a, maxDist){
  try{
    if(!a || typeof a.opponent!=='function') return null;
    if(a.grappling || a.ragdoll || a.state==='grab' || a.state==='deliver' || a.state==='getup') return null;
    const d = a.opponent();
    if(!d) return null;
    if(typeof d.isDown==='function' && d.isDown()) return null;
    if((d.invuln||0)>0 || d.state==='grabbed') return null;
    if(Math.hypot((d.x||0)-(a.x||0), (d.z||0)-(a.z||0)) > maxDist) return null;
    return d;
  }catch(e){ return null; }
}
function wrapGrabs(){
  try{
    if(typeof Fighter==='undefined' || !Fighter.prototype) return false;
    if(Fighter.prototype.startGrab && !_origStartGrab){
      _origStartGrab = Fighter.prototype.startGrab;
      Fighter.prototype.startGrab = function(){
        try{ const d = _dockTarget(this, 1.6); if(d) dockReceiver(this, d); }catch(e){ noteErr(e); }
        return _origStartGrab.call(this);
      };
    }
    if(Fighter.prototype.startGroundLift && !_origStartGroundLift){
      _origStartGroundLift = Fighter.prototype.startGroundLift;
      Fighter.prototype.startGroundLift = function(){
        // startGroundLift takes a DOWNED opponent (startGrab rejects them),
        // so the dock target here is the downed opponent in lift range.
        try{
          let d = null;
          if(typeof this.opponent==='function'){
            const o = this.opponent();
            if(o && typeof o.isDown==='function' && o.isDown() &&
               Math.hypot((o.x||0)-(this.x||0), (o.z||0)-(this.z||0)) <= 1.9) d = o;
          }
          if(d) dockReceiver(this, d);
        }catch(e){ noteErr(e); }
        return _origStartGroundLift.call(this);
      };
    }
    return true;
  }catch(e){ noteErr(e); return false; }
}

/* ---------------- gravity + solver ---------------- */
let _savedGravityY = -30, _gravitySet = false;
function setEarthGravity(){
  try{
    const w = W.__bpw;
    if(!w || !CFG.earthGravity) return false;
    if(w.gravity){ _savedGravityY = w.gravity.y; w.gravity.y = -9.81; }
    else if(w.setGravity){ w.setGravity({x:0,y:-9.81,z:0}); }
    if(w.integrationParameters) w.integrationParameters.numSolverIterations = CFG.solverIterations;
    _gravitySet = true;
    return true;
  }catch(e){ noteErr(e); return false; }
}
function restoreGravity(){
  try{
    const w = W.__bpw;
    if(!w || !_gravitySet) return;
    if(w.gravity) w.gravity.y = _savedGravityY;
    _gravitySet = false;
  }catch(e){}
}

/* ---------------- props / weapons API (the weapons lane's seam) ----------------
 * Breakable props and weapons are plain Rapier rigid bodies in the shared
 * world (window.__bpw). The weapons lane creates them; this API is the
 * documented plug-in surface: world access, body registration (so the
 * active ragdoll knows a body is a prop, not a fighter segment), and
 * impulse helpers. The ragdoll bodies are density-1 cuboids; a prop that
 * should shove a fighter needs a comparable mass or an explicit impulse.
 */
const PROPS = { bodies: [], byHandle: {} };
function world(){ return W.__bpw || null; }
function registerProp(body, opts){
  opts = opts || {};
  if(!body) return null;
  try{
    PROPS.bodies.push(body);
    PROPS.byHandle[body.handle] = { body: body, name: opts.name||('prop'+PROPS.bodies.length), breakable: !!opts.breakable };
    return PROPS.byHandle[body.handle];
  }catch(e){ noteErr(e); return null; }
}
function applyPropImpulse(body, impulse, point){
  // impulse {x,y,z} (N*s) at world point (optional). Use for weapon hits /
  // prop throws so the force flows through the solver, not setLinvel.
  try{
    if(!body) return false;
    if(point) body.applyImpulseAtPoint(impulse, point, true);
    else body.applyImpulse(impulse, true);
    return true;
  }catch(e){ noteErr(e); return false; }
}
function propImpulseToFighter(f, impulse, segName){
  // shove one fighter segment (e.g. a chair shot to the torso/head).
  try{
    if(!f || !f._ar || !f._ar.byName) return false;
    const b = f._ar.byName[segName||'torso'];
    if(!b) return false;
    b.applyImpulse(impulse, true);
    return true;
  }catch(e){ noteErr(e); return false; }
}

/* ---------------- selfTest (node-safe) ---------------- */
function selfTest(){
  const R = [];
  function chk(n, ok){ R.push([n, !!ok]); }
  // math
  const a = vnorm({x:3,y:0,z:0}); chk('vnorm', Math.abs(a.x-1)<1e-9 && a.y===0);
  chk('vcross', vcross({x:1,y:0,z:0},{x:0,y:1,z:0}).z===1);
  const q = qFromYto({x:0,y:-1,z:0}); chk('qFromYto 180', Math.abs(q.x-1)<1e-9 && q.w===0);
  const r = qRot({x:0,y:0,z:0,w:1},{x:1,y:2,z:3}); chk('qRot identity', r.x===1&&r.y===2&&r.z===3);
  const e = yError({x:0,y:1,z:0},{x:0,y:0,z:1}); chk('yError 90deg', Math.abs(e.angle-Math.PI/2)<1e-9);
  // IK: straight leg (hip 0,0.9,0; foot 0,0.05,0; L1=0.45 L2=0.4) -> nearly
  // straight (the 0.999 reach clamp leaves a small residual bend ~0.1 rad)
  const ik = ikLeg({x:0,y:0.9,z:0},{x:0,y:0.05,z:0},0.45,0.4,{x:1,y:0,z:0});
  chk('ikLeg straight bend~0', Math.abs(ik.bend)<0.15);
  chk('ikLeg thigh down', ik.thighDir.y < -0.9);
  // IK: foot forward+up (a reachable step target) -> knee bends clearly
  const ik2 = ikLeg({x:0,y:0.9,z:0},{x:0.2,y:0.35,z:0},0.45,0.4,{x:1,y:0,z:0});
  chk('ikLeg step bends', Math.abs(ik2.bend) > 0.3);
  // knee bend sign: flexion (shin back, +x) about hinge -Z (thigh local +Z in
  // world when the leg hangs down) is NEGATIVE in motor coords.
  const bend = kneeBendMotor({x:0,y:-1,z:0}, {x:0.5,y:-0.866,z:0}, {x:0,y:0,z:-1});
  chk('kneeBendMotor flexion negative', bend < -0.3 && bend > -0.7);
  // root curve table
  chk('M24 frames 111', M24_FRAMES.length===111);
  chk('M24 start hipsY ~0.95', Math.abs(M24_FRAMES[0][3]-0.946)<0.01);
  chk('M24 contact f69 hipsY ~0.03', Math.abs(M24_FRAMES[69][3]-0.033)<0.01);
  chk('M24 net yaw ~1.571', Math.abs(M24_FRAMES[110][2]-1.571)<0.01);
  const s = rootCurveSample(ROOT_CURVES['motion24'], 20);
  chk('rootCurveSample burst speed', s && Math.hypot(s.vx,s.vz) > 1);
  // strength dial (pure: fake fighter, no LIFTPHYS)
  const fake = {stamina: 100, state: 'idle'};
  chk('strengthDial fresh ~1', Math.abs(strengthDial(fake)-1)<1e-9);
  const gassed = {stamina: 10, state: 'idle'};
  chk('strengthDial gassed <0.6', strengthDial(gassed) < 0.6);
  const ko = {stamina: 100, state: 'ko'};
  chk('strengthDial KO 0.05', Math.abs(strengthDial(ko)-0.05)<1e-9);
  // Euphoria data present
  chk('EUPHORIA Balance defaults', EUPHORIA.Balance.StepPredictionTimeForward===0.127 && EUPHORIA.Balance.MaxStepLength===2.0);
  chk('SIMBICON preset', SIMBICON.cdo===-2.2 && SIMBICON.swke===1.1);
  chk('SEG 11 bodies', SEG_L.length===11);
  chk('JOINT_PAIRS 10', JOINT_PAIRS.length===10);
  chk('JOINTS fallback 28', JOINTS_FALLBACK.length===28);
  chk('BONES fallback 33', BONES_FALLBACK.length===33);
  // browser-only checks (only when the engine is actually present — skipped
  // in node even with a window shim, where BPHYS does not exist)
  if(typeof window!=='undefined' && W.BPHYS){
    chk('BPHYS present', !!(W.BPHYS));
    chk('stepAR replaced', !!(W.BPHYS && W.BPHYS.stepAR===stepARNew));
    chk('buildAR wrapped', !!(W.BPHYS && W.BPHYS.buildAR===buildARWrap));
    chk('gravity -9.81', !!(W.__bpw && W.__bpw.gravity && Math.abs(W.__bpw.gravity.y+9.81)<0.01));
    chk('startGrab wrapped', !!(typeof Fighter!=='undefined' && Fighter.prototype.startGrab && _origStartGrab));
  }
  const pass = R.filter(function(x){return x[1];}).length;
  return { pass: pass, fail: R.length-pass, total: R.length, results: R, version: VERSION };
}

/* ---------------- install ---------------- */
let _installed = false, _watchdog = null;
function installAll(){
  if(_installed) return true;
  if(W.BANNON_ACTIVERAGDOLL_OFF || W.BANNON_AR_OFF){ log('kill switch set, not installing'); return false; }
  try{
    if(!W.BPHYS || typeof W.BPHYS.stepAR!=='function') return false; // too early; watchdog retries
    if(!_origStepAR) _origStepAR = W.BPHYS.stepAR;
    if(!_origBuildAR && typeof W.BPHYS.buildAR==='function') _origBuildAR = W.BPHYS.buildAR;
    W.BPHYS.stepAR = stepARNew;
    if(_origBuildAR) W.BPHYS.buildAR = buildARWrap;
    wrapGrabs();
    // gravity: the world may not exist yet (built lazily) — retry in watchdog
    setEarthGravity();
    _installed = true; ST.installed = true;
    log('installed v'+VERSION+' (stepAR replaced, buildAR wrapped, grabs wrapped)');
    return true;
  }catch(e){ noteErr(e); warn('install failed', e); return false; }
}
function disable(){
  try{
    if(_origStepAR && W.BPHYS) W.BPHYS.stepAR = _origStepAR;
    if(_origBuildAR && W.BPHYS) W.BPHYS.buildAR = _origBuildAR;
    if(_origStartGrab && typeof Fighter!=='undefined') Fighter.prototype.startGrab = _origStartGrab;
    if(_origStartGroundLift && typeof Fighter!=='undefined') Fighter.prototype.startGroundLift = _origStartGroundLift;
    // park knee motors (stiffness 0) so no stale motor target fights the old servo
    try{
      const w = W.__bpw;
      if(w && w.impulseJoints) w.impulseJoints.forEach(function(j){
        try{ if(j && j.isValid && j.isValid() && j.type && j.type()==='revolute' && j.configureMotorPosition) j.configureMotorPosition(0,0,0); }catch(e){}
      });
    }catch(e){}
    restoreGravity();
    _installed = false; ST.installed = false;
    log('disabled — original physics restored');
  }catch(e){ noteErr(e); }
  return true;
}
function enable(){
  try{ W.BANNON_ACTIVERAGDOLL_OFF = false; W.BANNON_AR_OFF = false; }catch(e){}
  _installed = false;
  return installAll();
}
// watchdog: re-install if a later brick overwrote the wraps; retry gravity
// once the world exists.
function startWatchdog(){
  if(_watchdog || typeof setInterval==='undefined') return;
  _watchdog = setInterval(function(){
    try{
      if(W.BANNON_ACTIVERAGDOLL_OFF || W.BANNON_AR_OFF){ if(_installed) disable(); return; }
      if(!_installed){ installAll(); return; }
      if(W.BPHYS && W.BPHYS.stepAR!==stepARNew){ W.BPHYS.stepAR = stepARNew; log('watchdog re-wrapped stepAR'); }
      if(_origBuildAR && W.BPHYS && W.BPHYS.buildAR!==buildARWrap){ W.BPHYS.buildAR = buildARWrap; log('watchdog re-wrapped buildAR'); }
      if(!_gravitySet) setEarthGravity();
      if(typeof Fighter!=='undefined' && _origStartGrab && Fighter.prototype.startGrab && Fighter.prototype.startGrab.toString().indexOf('dockReceiver')<0){
        // startGrab was replaced by something else — re-wrap around the current one
        // (same no-arg signature: the defender comes from this.opponent(), not a parameter)
        const cur = Fighter.prototype.startGrab;
        Fighter.prototype.startGrab = function(){ try{ const d = _dockTarget(this, 1.6); if(d) dockReceiver(this, d); }catch(e){} return cur.call(this); };
        log('watchdog re-wrapped startGrab');
      }
    }catch(e){ noteErr(e); }
  }, 4000);
}

const API = {
  version: VERSION, cfg: CFG, stats: ST,
  selfTest: selfTest, install: installAll, enable: enable, disable: disable,
  isLive: isLive, strengthDial: strengthDial, balanceStep: balanceStep,
  readGhost: readGhost, ikLeg: ikLeg, kneeBendMotor: kneeBendMotor,
  rootCurveFor: rootCurveFor, rootCurveSample: rootCurveSample,
  dockReceiver: dockReceiver, attachMotors: attachMotors,
  // props / weapons seam
  world: world, registerProp: registerProp,
  applyPropImpulse: applyPropImpulse, propImpulseToFighter: propImpulseToFighter,
  props: PROPS,
  // data (for tuning / verification)
  EUPHORIA: EUPHORIA, SIMBICON: SIMBICON, ROOT_CURVES: ROOT_CURVES,
  statsSummary: function(){
    return { version: VERSION, installed: ST.installed, frames: ST.frames,
      liveFrames: ST.liveFrames, nonLiveFrames: ST.nonLiveFrames,
      motorsAttached: ST.motorsAttached, kneesMotored: ST.kneesMotored,
      steps: ST.steps, falls: ST.falls, recoveries: ST.recoveries,
      docks: ST.docks, dockFails: ST.dockFails, errors: ST.errors,
      balanceAmount: ST.balanceAmount, comToSupport: ST.comToSupport,
      trackingErr: ST.trackingErr };
  }
};
// boot: install now if BPHYS is already there, else watchdog retries.
try{ installAll(); }catch(e){ noteErr(e); }
try{ startWatchdog(); }catch(e){}
return API;
})();
