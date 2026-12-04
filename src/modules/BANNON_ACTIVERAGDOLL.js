// === BANNON_ACTIVERAGDOLL — BEGIN ===
/* ===== BANNON ACTIVE RAGDOLL — physics replacement brick v1.0.18 =====
 *
 * v1.0.1 (2026-11-22, RECONCILED — physics lane): v1.0.0 + three
 * integration fixes, nothing else. (1) ROPEFIX stuck-body re-anchor
 * ported into stepARNew from the LIVE engine stepAR (the #273 base
 * 2bf2c80e predates it — a verbatim v1.0.0 would lose the stuck-body
 * rebuild). (2) Rebuild re-attach: stepARNew calls _origBuildAR
 * directly, bypassing buildARWrap, so after ANY rebuild the recorded
 * joint handles are stale (knee motors point at removed joints);
 * ds.attached is now forced false on rebuild so attachMotors re-runs.
 * (3) Gravity also sets the engine's bare GRAVITY binding so a world
 * created after install is born at -9.81. The startGrab docking wraps
 * (opponent() fix) are byte-identical to v1.0.0. Companion:
 * BANNON_MOVEMENT v1.2.0 (reconciled; impulse layers removed).
 *
 * v1.0.2 (2026-11-22, LIVE-VERIFICATION FIX — run1): the v1.0.0 fall FSM
 * stuck: fall detection read the GHOST pelvis (a deep attack lunge
 * crouches it below 0.40 m = false fall), recovery needed ghost pelvis
 * > 0.55 m AND lean < 36 deg (a crouching ghost never satisfies it), so
 * the 'fallen' latch never cleared and the motors stayed limp (0.05)
 * forever — Viper lay prone for the whole match (falls 3, recoveries 0,
 * trackingErr 0.68 m). Fixed: (F1) fall detection reads the BODY pelvis
 * (Rapier) + BODY torso lean; (F2) recovery clears on BODY pelvis >
 * 0.55 m, no lean requirement; (F3) stand-up backstop — a fallen fighter
 * who is NOT ragdolled/down gets 0.5 s limp then the motors ramp back
 * to full over 1 s and stand the body up (the engine's getup only runs
 * via ragdoll/down states, which AR's 'fallen' never triggers); (F4) PD
 * torque capped at I_eff * 120 rad/s^2 (run1: 2702 govClamps from limbs
 * spinning to the 10 rad/s cap at large orientation errors).
 *
 * v1.0.3 (2026-11-22, LIVE-VERIFICATION FIX — run2/diag2): two bugs.
 * (B1) LEAN INVERSION: the BT convention is first-minus-second, so the
 * torso dir (pelvis-minus-chest) and the torso body's +Y both point DOWN
 * when standing — a standing torso has lean = acos(dir.y) = PI, so the
 * fall clause `lean > 1.05` was TRUE for every upright fighter and the
 * recovery clause could never fire (the latch was permanently tripped
 * from v1.0.0 on; diag2: fallen 257/303 rows at strength 1.0). Lean is
 * now measured from DOWN: acos(-dir.y) — standing = 0, folded 40 deg =
 * 0.7, upside-down = PI. (B2) CHAIN-AWARE PD + GRAVITY COMP: the PD
 * torque used the single-body inertia and the gc only the single body's
 * weight, but each joint must move its whole downstream chain (hip:
 * thigh+shin ~9x; waist: torso+head+arms ~6.5x; shoulder ~8x) — at full
 * strength the body collapsed forward and could not stand back up
 * (diag2: torso leaning 40 deg, hips 75-163 deg, knees straight — only
 * the native motors have solver authority). driveJoints now uses the
 * composite chain inertia (parallel axis) + the total chain gravity
 * torque about the joint anchor (readJointL).
 *
 * v1.0.4 (2026-11-22, LIVE-VERIFICATION FIX — run3): FALL DEBOUNCE. The
 * fall detector tripped 'fallen' on a single frame of the fall
 * condition; during stand-up/walking the torso transiently exceeds 60
 * deg lean (or the pelvis dips below 0.40 m) for a few frames, and each
 * transient dropped the motors to 5% for 0.5 s of limp, collapsing the
 * body into a stand-fall-stand limit cycle (run3: falls 100 /
 * recoveries 98, pelvis Y swinging 0.2-0.9 m, jitterIdx 0.23/0.17).
 * 'fallen' now trips only after the fall condition holds for
 * fallDebounceFrames (5) consecutive balanceStep calls (~0.08 s sim,
 * frame-counted so it is fps-independent). Real falls persist;
 * transients don't. Recovery is unchanged (instant on body-up).
 *
 * v1.0.5 (2026-11-22, LIVE-VERIFICATION FIX — run4): SPIN + BOUNCE.
 * Video: Viper horizontal in mid-air, log-rolling, for 100+ s, pelvis
 * spinning at the 10 rad/s governor cap. (S1) While fallen, the root
 * force's upward component is capped at 1.2x the pelvis weight — it
 * held a spinning body AIRBORNE at ghost height, so the spin never
 * dissipated (no floor contact). Now a fallen body settles to the mat,
 * dissipates spin, and stands on its legs with the 1.2g assist; full
 * root force resumes when the fall clears. (S2) TWIST DAMPING: the PD
 * damping only brakes velocity along the error axis — it is blind to
 * spin about the bone's long axis, so log-rolls persist indefinitely.
 * driveJoints adds a pure damping torque opposing the angular-velocity
 * component along the child's Y axis (kdTwist 20). (S3) Knees softened
 * (stiffness 1200 -> 600, damping 120 -> 100): the stiffest actuators,
 * prime whip suspects (run4's max-speed bodies are legs at the caps).
 *
 * v1.0.6 (2026-11-22, HANG FIX — run5): TWIST-DAMPING INSTABILITY.
 * v1.0.5 computed the twist torque from the CHAIN inertia but applied
 * it to the SINGLE body: effective damping ratio (I_chain/I_body) *
 * kdTwist * dt = 6.25 * 20/60 = 2.08 > 2 (explicit-integration limit),
 * so the damping overshot every step and the spin grew exponentially
 * until the body state went NaN/inf and the Rapier solver spun forever
 * (renderer 102% CPU, no frames, from the bell on). Twist damping now
 * uses the SINGLE-body inertia (ratio 20/60 = 0.33, stable) and is
 * capped at the PD accel cap (I_body * torqueCapAccel).
 *
 * v1.0.7 (2026-11-22, GET-UP FIX — run6): the v1.0.5 fallen lift cap
 * deadlocked get-up (bodies down 92% of the match): a prone body at
 * 1.2g cannot rise and its legs have no leverage from prone, so
 * fallen -> capped lift -> stays fallen forever. The cap now applies
 * ONLY while the body is AIRBORNE (fallen AND pelvis height above
 * fallenLiftHeight 0.4 m): a prone body gets full root force to stand
 * up; an airborne spinning body (the run4 failure) still gets capped
 * and settles. Twist damping brakes spin during the rise.
 *
 * v1.0.8 (2026-11-22, TUMBLE + SPRAWL FIX — run7): (P1) BANG-BANG PD —
 * v1.0.3's chain-inertia PD saturated at any error over 19 deg (cap
 * 120 rad/s^2 vs effective kp 360 at the hip), so the drive was a
 * relay oscillator, not a PD, and tumbled the body. The PD term (and
 * its cap) now use the SINGLE-body inertia (linear to 3 rad, zeta
 * 0.87 as designed); gravity comp keeps the CHAIN inertia (it holds
 * the downstream chain — the genuine v1.0.3 need). (P2) Fall debounce
 * 10 -> 5 frames: a 3 Hz tumble flips the fall condition faster than
 * the 10-frame window, so the latch never tripped (run7: fallen=False
 * at pelvis 0.23 m). (P3) Recovery lift boost x4 when fallen AND
 * prone (pelvis < 0.4 m): the pelvis-sized root force (0.45 N max)
 * cannot lift a sprawled 1.05 N ragdoll. Fades 0.20 -> 0.40 m;
 * bounded by maxRootForce.
 *
 * v1.0.9 (2026-11-22, DIAGNOSTICS ONLY — run8): run8 showed 2,280 AR
 * errors (ST.errors, was 0 in every prior run) with no visible
 * message — ST.lastError was recorded but never exported. This build
 * exports lastError in statsSummary so the probe can read the actual
 * error. No physics, cfg, or drive change.
 *
 * v1.0.10 (2026-11-22, DIAGNOSTICS ONLY — probe1): the error is
 * Rapier's "recursive use of an object detected which would lead to
 * unsafe aliasing in rust", once per live stepARNew call — but the
 * message does not name the call site. noteErr now captures the
 * stack (ST.lastErrorStack), exported in statsSummary.
 *
 * v1.0.11 (2026-11-22, STAND-UP FIX — run9): v1.0.8's single-body PD
 * is too WEAK for loaded leg extension (hips must accelerate a 9x
 * chain with a 1x torque) — bodies kneel frozen at pelvis 0.40 m,
 * up+upright 19/658 rows. Full-chain PD (v1.0.3) was too STRONG
 * (saturated into a bang-bang tumble). The PD term (and cap) now use
 * a BLEND: I_pd = I_body + pdChainBlend * (I_chain - I_body), blend
 * 0.5 (hip authority 5x single-body, effective kp 200, saturation
 * past 0.6 rad, damping ratio 0.92 stable, zeta ~1.95 overdamped).
 * Gravity comp keeps FULL chain inertia; twist keeps single-body I.
 *
 * v1.0.12 (2026-11-22, DEAD-ZONE KNEEL FIX — run10): v1.0.11 stands
 * bodies from prone, but after a collapse they sit at pelvis
 * 0.38-0.68 m for 60+ uc, af 1.0, ghost standing at 1.02 — neither
 * fallen (pelvis > fallPelvisY 0.40, lean < fallLean) nor up, so no
 * recoverBoost and the PD alone cannot extend the legs. (K1) KNEEL
 * ASSIST: not-fallen + body pelvis < 0.60 m + ghost pelvis > 0.75 m
 * lifts the pelvis with the x4 boost (fading 0.40 -> 0.60 m) WITHOUT
 * tripping the fallen latch — feet on the floor turn lift into leg
 * extension. (K2) Blend 0.5 -> 0.6 (hip 5.8x, saturation past 0.5
 * rad, damping ratio 1.06 stable, zeta ~2.1 overdamped).
 *
 * v1.0.13 (2026-11-22, LIFT-PATH FIX — run11): (L1) FALLEN 0.40-0.60
 * TRAP: a fallen body there got NEITHER boost (recoverBoost needs
 * pelvis < 0.40, kneel assist needed NOT fallen) AND the v1.0.7
 * airborne cap (fallen + pelvis > 0.40) capped its lift at 1.2x
 * pelvis weight — both bodies stuck at pelvis ~0.46, fallen, for
 * 230+ uc. Kneel assist now fires in the 0.40-0.60 band REGARDLESS
 * of fallen, and the airborne cap moves to fallenCapHeight 0.75 m
 * (a body at 0.46 is ON the mat; the run4 spinner sat at ~0.95).
 * (L2) Both boosts were vscale (x4 on the WHOLE force incl.
 * horizontal) — horizontal overshoot toppled idle bodies (25 falls
 * / 1540 live frames). Boosts now scale F.y ONLY.
 *
 * v1.0.14 (2026-11-22, WEIGHT COMP — run12): bodies sit at pelvis
 * 0.48/0.57 m while ghosts stand at 0.80-0.81 — f0 SMOOTHLY stuck
 * (max 0.59 all steady window), f1 bouncing. Root cause: the root
 * force only compensates PELVIS weight (+m*9.81 = 0.166 N) but must
 * carry the WHOLE body (1.051 N). At pelvis 0.48/ghost 0.81 the
 * boosted lift is 0.85 N < weight — 0.48 m IS the equilibrium.
 * (W1) ROOT WEIGHT COMP: F.y also carries (bodyMass - pelvisMass) *
 * 9.81 (live Rapier sum, cached in ds; SEG_L fallback 0.1072 kg).
 * At err 0 the force is exactly weight (holds); the PD only corrects
 * errors. Added BEFORE cap/strength/boosts so fallen-airborne still
 * settles and down bodies still stay down.
 *
 * v1.0.15 (2026-11-22, ADDITIVE BOOSTS — run13): f0's pelvis
 * oscillates 0.49-1.50 m (mean 1.06, ghost 0.81) in a slow limit
 * cycle all match. Root cause: the boosts are MULTIPLICATIVE
 * (F.y *= up to x4), sized when the base lift was ~0.3 N — with
 * v1.0.14's weight comp the base is already ~1.05 N, so the boost
 * gives up to 2.8 N (clamped 2.0): rocket up, coast to 1.4+, fall
 * back, fire again. (A1) Boosts are ADDITIVE: F.y += liftBoostN
 * (0.5 N) * fade. Prone: 1.85 N (fast rise); pelvis 0.55: 1.29 N
 * (gentle rise); 0.60+: none, equilibrium at err 0. No overshoot
 * mechanism. recoverBoost CFG key removed, replaced by liftBoostN.
 *
 * v1.0.16 (2026-11-22, CORE ROOT FORCE — run14): f0's pelvis rides
 * at mean 0.92 / max 1.42 m while its ghost stands at 0.81, and
 * f1's body slides 1.4 m from a stationary ghost (uc 430-454) and
 * is rescued by a ROPEFIX rebuild (uc 458) — the slide costs V1
 * (getup bell+348) and V3 (1.375 m snap). Root cause: the root PD
 * is sized by the PELVIS mass (0.0169 kg) but moves the WHOLE body
 * (0.1072 kg) — k = 0.42 N/m, zeta = 0.32 (underdamped): any comp
 * bias floats the body ~0.3 m, walk-follow chases overshoot and
 * grow. (C1) CORE ROOT FORCE: the PD term is sized by bodyMass
 * (k = 2.7 N/m, zeta = 0.80) and the force is SPLIT over the
 * pelvis+torso core by supported mass (pelvis carries pelvis+
 * legs, torso carries torso+head+arms), so each body still
 * accelerates at kp*err — no waist whip, no new topple mode. Caps
 * / strength / boosts still apply to the TOTAL force first.
 * CFG.rootCoreSplit=false restores pelvis-only (v1.0.15).
 *
 * v1.0.17 (2026-11-22, SOFTER CORE — run16): v1.0.16 fixes the
 * float (pelvis mean 0.78/0.75 vs ghosts 0.81/0.78) and the get-up
 * (V1 true), but the drive is over-aggressive — falls 33 (was 13),
 * govClamps 14041 (was 8127), f1 jitter 0.1822 vs the 0.10 bar.
 * The attacking body tips and collapses in a limit cycle (pelvis
 * 0.31-1.19 m vs a ghost pinned at 0.78): the 6.3x root force
 * yanks the pelvis back so hard on every tip that the recovery
 * overshoots into the next tip, and the torso share of a
 * horizontal chase force applies 0.3 m above the pelvis — a
 * tipping moment. (C2) CFG.rootMassFactor (0.5): the PD term uses
 * mRoot = bodyMass * 0.5 (k = 1.35 N/m, zeta = 0.57 — still 3.2x
 * v1.0.15's spring, half v1.0.16's yank). Weight comp stays FULL
 * bodyMass; the pelvis/torso split is unchanged.
 *
 * v1.0.18 (2026-11-22, EUPHORIA SEAM — lane j3d): two additive seams for
 * BANNON_EUPHORIA, zero behaviour change on their own. (1) readGhost calls
 * window.BANNON_AR_GHOST_HOOK(f, g) after the ghost positions are read and
 * before the dirs are derived, so the Euphoria layer may override ghost
 * joint targets (brace / writhe / flinch) and the motors, knee bend and
 * balance all read the modified ghost coherently. (2) strengthDial applies
 * f._euphStiff (clamped [0,10]) as a multiplier before the final clamp, so
 * the Euphoria layer can stiffen a downed fighter's struggle (0.05 x 4 =
 * 0.2) without touching the state-stiffness table. Neither seam fires when
 * BANNON_EUPHORIA is absent. EUPHORIA catalogue status: CatchFall /
 * ArmsBrace / Writhe / Stagger / HeadDodge are now LIVE via BANNON_EUPHORIA
 * (they live in that brick, not here); Tackle / FreeFall / Protect /
 * Shield / ReachForBody / ReachForWorld remain catalogue-only.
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
 */
window.BANNON_ACTIVERAGDOLL = (function(){
'use strict';
const NS = 'AR';
const VERSION = '1.0.18';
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
  kneeStiffness: 600, kneeDamping: 100,   // v1.0.5: softened from 1200/120 (whip suspects)
  kdTwist: 20,               // v1.0.5: twist (long-axis spin) damping, driveJoints
  fallenLiftG: 1.2,          // v1.0.5: while fallen AND airborne, root-force lift capped at this x pelvis weight
  fallenLiftHeight: 0.4,     // v1.0.7: lift cap applies only above this pelvis height (prone ~0.2 m, standing ~0.95 m)
  liftBoostN: 0.5,           // v1.0.15: ADDITIVE lift (newtons) added to F.y by the recovery + kneel assists (faded by height). Replaces the v1.0.8 multiplicative recoverBoost (x4) — with v1.0.14 weight comp the base lift is already ~1.05 N, so x4 launched the body into a limit cycle (run13: pelvis 0.49-1.50 m). 0.5 N: prone total 1.85 N (fast rise), no overshoot.
  pdChainBlend: 0.6,         // v1.0.11: PD inertia blend — I_pd = I_body + this*(I_chain - I_body) (0 = v1.0.8 single-body, too weak to stand; 1 = v1.0.3 chain, saturates into a tumble); v1.0.12: 0.5 -> 0.6 for leg-extension authority
  kneelAssistHeight: 0.60,  // v1.0.12: kneel assist fires while not-fallen AND body pelvis below this (the 0.40-0.55 dead zone, plus margin)
  kneelGhostMin: 0.75,      // v1.0.12: kneel assist requires the GHOST pelvis above this (ghost standing) — never fight a legitimate crouch
  fallenCapHeight: 0.75,    // v1.0.13: the v1.0.7 airborne lift cap applies only above this pelvis height (a fallen body at 0.40-0.60 is ON the mat, not airborne; the run4 spinner sat at ghost height ~0.95)
  rootWeightComp: 1.0,      // v1.0.14: fraction of the NON-pelvis body weight the root force compensates (1.0 = full — the root carries the whole body; without it the lift equilibrates at pelvis ~0.48 m, run12)
  rootCoreSplit: true,      // v1.0.16: split the root force over the pelvis+torso core by supported mass (pelvis carries pelvis+legs, torso carries torso+head+arms) — the PD term is sized by bodyMass, so the split keeps each body's acceleration at kp*err (no waist whip). False = pelvis-only (v1.0.15 behaviour).
  rootMassFactor: 0.5,      // v1.0.17: the PD term uses bodyMass * this (0.5 = half the v1.0.16 yank — run16's full-bodyMass PD tipped the attacking body into a fall/recover limit cycle: falls 33, govClamps 14041, f1 jitter 0.1822). k = 1.35 N/m, zeta = 0.57. The weight comp stays FULL bodyMass (it must cancel gravity exactly).
  kneeLimits: [-2.6, 0.15],  // engine buildAR limits (rad, motor coords)
  // strength dial clamps
  strengthMin: 0.05, strengthMax: 1.0,
  // balance (Layer B) — see EUPHORIA.Balance for the sourced defaults
  balanceEnabled: true,
  stepTrigger: 0.15,         // CoM-to-support (m) that triggers a recovery step
  fallDebounceFrames: 5,     // v1.0.4: 10; v1.0.8: 5 — a 3 Hz tumble flips the fall condition faster than a 10-frame window, so the latch never tripped (run7); 5 still filters single-frame transients
  fallPelvisY: 0.40,         // BODY pelvis below this = fallen (Euphoria giveUpHeight 0.5, scaled)
  fallLean: 1.05,            // BODY torso lean (rad, ~60 deg) = fallen (Euphoria MaxAngle 60 deg)
  fallLimpS: 0.5,            // v1.0.2: limp time after a fall before the stand-up ramp (s, wall)
  fallRecoverS: 1.0,         // v1.0.2: stand-up ramp duration, limp -> full strength (s, wall)
  torqueCapAccel: 120,       // v1.0.2: PD torque cap, rad/s^2 (I_eff * this); gravity comp uncapped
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
  docks: 0, dockFails: 0, errors: 0, lastError: null, lastErrorStack: null,
  balanceAmount: 1, comToSupport: 0, trackingErr: 0
};
function log(){ try{ if(CFG.debug && typeof console!=='undefined' && console.log) console.log.apply(console, ['[AR]'].concat([].slice.call(arguments))); }catch(e){} }
function warn(){ try{ if(typeof console!=='undefined' && console.warn) console.warn.apply(console, ['[AR]'].concat([].slice.call(arguments))); }catch(e){} }
function noteErr(e){ ST.errors++; ST.lastError = (e && e.message) || String(e); try{ ST.lastErrorStack = (e && e.stack) || null; }catch(_){} }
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
// v1.0.3: descendant chains for the chain-aware PD + gravity comp (B2).
// Each PD joint must move its whole downstream chain, not just the child
// body: hip lifts thigh+shin (~9x the thigh's I), waist lifts
// torso+head+arms (~6.5x), shoulder lifts upper+lower arm (~8x).
// ANCHOR_JOINT gives the readJointL joint at each PD pair's anchor.
const CHAIN = {
  torso: ['torso','head','uArmL','lArmL','uArmR','lArmR'],
  head: ['head'],
  uArmL: ['uArmL','lArmL'], lArmL: ['lArmL'],
  uArmR: ['uArmR','lArmR'], lArmR: ['lArmR'],
  uLegL: ['uLegL','lLegL'], lLegL: ['lLegL'],
  uLegR: ['uLegR','lLegR'], lLegR: ['lLegR']
};
const ANCHOR_JOINT = {
  'pelvis|torso': 'pelvis', 'torso|head': 'neck',
  'torso|uArmL': 'shL', 'uArmL|lArmL': 'elL',
  'torso|uArmR': 'shR', 'uArmR|lArmR': 'elR',
  'pelvis|uLegL': 'hipL', 'pelvis|uLegR': 'hipR'
};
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
}
/* ---------------- per-fighter drive state ---------------- */
function newDriveState(){
  return {
    attached: false, joints: {}, knees: {}, buildBend: {},
    com: null, comVel: null, prevCom: null, prevComT: 0,
    balanceAmount: 1, fallen: false, fallT: 0, fallFrames: 0, stepCount: 0,
    swingLeg: null, stepTarget: null, stepT: 0,
    rootVel: null, prevRootPos: null, prevRootT: 0,
    curveStart: null, // {x,z,facing} at clip start for curve frame transform
    lastGhostPelvis: null, lastLive: false,
    strength: 1, errSum: 0, errN: 0
  };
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
  if(f._euphStiff!=null) s *= clamp(f._euphStiff, 0, 10); // v1.0.18: EUPHORIA strength seam (writhe/brace)
  return clamp(s, CFG.strengthMin, CFG.strengthMax);
}
  // v1.0.18: EUPHORIA ghost hook — BANNON_EUPHORIA may override ghost joint
  // targets (brace/writhe/flinch) before the dirs are derived from them.
  // Never fires when the Euphoria brick is absent; never throws into readGhost.
  try{ if(typeof W.BANNON_AR_GHOST_HOOK==='function') W.BANNON_AR_GHOST_HOOK(f, g); }catch(e){}
  for(const seg in BT_L){
    const m = BT_L[seg];
    if(m[0]===m[1]){ g.dir[seg] = null; continue; }
    const a = g.pos[m[0]], b = g.pos[m[1]];
    if(a && b) g.dir[seg] = vnorm(vsub(a, b)); // +Y end = first joint
    else g.dir[seg] = null;
  }
  ds.prevCom = com; ds.prevComT = now; ds.com = com;
  const comVel = ds.comVel || v3(0,0,0);
  // torso lean (rad from vertical). v1.0.3: the BT convention is
  // first-minus-second, so g.dir.torso = pelvis-minus-chest = DOWN when
  // standing — lean must be measured from DOWN (acos(-y)), not from up.
  // v1.0.0 measured acos(y), which is PI for a standing torso, so the
  // fall clause was true for every upright fighter and recovery could
  // never fire. Standing = 0, folded 40 deg = 0.7, upside-down = PI.
  const spineDir = g.dir.torso || {x:0,y:-1,z:0};
  const lean = Math.acos(clamp(-spineDir.y, -1, 1));
  const dSup = supportDistance(com, g.pos.ftL, g.pos.ftR);
  ST.comToSupport = dSup;
  // --- fall detection (Euphoria: GiveUpHeight / BalanceAbortThreshold) ---
  // v1.0.2: falling is a property of the BODY, not the animation. v1.0.0
  // read the GHOST pelvis here — a deep attack lunge crouches the ghost
  // below 0.40 m and false-tripped 'fallen', and the recovery condition
  // (ghost pelvis > 0.55 m AND lean < 36 deg) never cleared for a
  // crouching ghost, so the latch stuck and the motors stayed limp
  // forever (run1: Viper prone the whole match, falls 3 / recoveries 0).
  // The BODY pelvis (Rapier) + BODY torso lean are the signals now; the
  // ghost pelvis stays the target, never the fall signal. Falls back to
  // the ghost pelvis if the body is unavailable (first frames).
  const floorY = ((typeof RING!=='undefined' && RING.floorY)||0) + (f.zoneY||0);
  let bodyPelvisY = null, bodyLean = null;
  try{
    const by = f._ar && f._ar.byName;
    if(by && by.pelvis) bodyPelvisY = by.pelvis.translation().y - floorY;
    if(by && by.torso){ const ty = bodyYWorld(by.torso); bodyLean = Math.acos(clamp(-ty.y, -1, 1)); } // v1.0.3: torso +Y points DOWN when standing (buildAR rotates +Y to _boneDir = first-minus-second), so lean is measured from DOWN
  }catch(e){}
  if(bodyPelvisY == null && g.pos.pelvis) bodyPelvisY = g.pos.pelvis.y - floorY;
  if(bodyLean == null) bodyLean = lean;
  const isFallen = (bodyPelvisY != null && bodyPelvisY < CFG.fallPelvisY && !f.grappling && f.state!=='getup') || bodyLean > CFG.fallLean;
  // v1.0.4: debounce — a transient lean/pelvis dip during stand-up or
  // walking must not trip 'fallen' (each trip drops the motors to 5%
  // for 0.5 s of limp and collapses the body — the run3 limit cycle).
  // Real falls persist; require fallDebounceFrames consecutive frames.
  if(isFallen) ds.fallFrames = (ds.fallFrames || 0) + 1; else ds.fallFrames = 0;
  if(isFallen && ds.fallFrames >= CFG.fallDebounceFrames && !ds.fallen){ ds.fallen = true; ds.fallT = now; ST.falls++; log('HasFallen', f.name||''); }
  // v1.0.2: recovery clears on the BODY standing back up (hysteresis:
  // fall < 0.40, recover > 0.55) — no lean requirement, no ghost test.
  if(!isFallen && ds.fallen && bodyPelvisY != null && bodyPelvisY > CFG.fallPelvisY + 0.15){
    ds.fallen = false; ST.recoveries++; log('HasRecoveredBalance', f.name||'');
  }
/* v1.0.3 chain helper (B2): composite inertia + gravity compensation for
 * one PD joint's downstream chain, about the joint anchor.
 * Returns { I, gc }: I = sum of (body inertia + m*d^2) over descendants
 * (parallel axis); gc = the COMPENSATING torque = -sum(r x m*g) over
 * descendants, where r is the true anchor->COM vector. (v1.0.0's
 * single-body gc had the right sign only because its r was inverted;
 * here r is the true vector, so the compensation is the negation.)
 * Exported for selfTest.
 */
function chainInertiaAndGc(by, child, anchor){
  const G = 9.81;
  let I = 0, gcX = 0, gcY = 0, gcZ = 0;
  const members = CHAIN[child] || [child];
  for(const nm of members){
    const b = by[nm]; if(!b) continue;
    const m = b.mass ? b.mass() : 0.02;
    const p = b.translation();
    const r = vsub(p, anchor);
    I += inertiaOf(b, SEG_HALF[nm] || [0.1,0.1,0.1]) + m * vdot(r, r);
    const tq = vcross(r, {x:0, y:-m*G*CFG.gravComp, z:0});
    gcX -= tq.x; gcY -= tq.y; gcZ -= tq.z; // compensation = -gravity torque
  }
  return { I: Math.max(1e-6, I), gc: {x:gcX, y:gcY, z:gcZ} };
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
    // v1.0.3 (B2) + v1.0.8 (P1): chain gravity comp + SINGLE-body PD.
    // The joint's gravity load is its whole downstream chain (see
    // chainInertiaAndGc), so the gravity comp uses the chain inertia.
    // But the PD term uses the SINGLE-body inertia: v1.0.3 sized the
    // PD by the chain inertia, making the effective stiffness 9x the
    // design value at the hip (kp 40 -> 360) — and the torque cap then
    // saturated at any error over 19 deg, turning the drive into a
    // bang-bang relay oscillator that tumbled the body (run7 video).
    // Single-body PD saturates only past 3 rad and keeps zeta 0.87.
    // Anchor from readJointL; falls back to the child body center.
    let anchor = null;
    try{ const aj = ANCHOR_JOINT[key]; if(aj) anchor = readJointL(by, aj); }catch(e){}
    if(!anchor) anchor = bChild.translation();
    const chain = chainInertiaAndGc(by, child, anchor);
    const Ibody = inertiaOf(bChild, SEG_HALF[child] || [0.1,0.1,0.1]);
    // v1.0.11: PD inertia BLEND — single-body (v1.0.8) cannot extend
    // the legs under load (bodies kneel at pelvis 0.40 m, run9);
    // full-chain (v1.0.3) saturates into a bang-bang tumble (run7).
    // I_pd sits between: 5x single-body authority at the hip, linear
    // to 0.6 rad, damping ratio 0.92 (stable), zeta ~1.95 (settles).
    const Ipd = Ibody + CFG.pdChainBlend * (chain.I - Ibody);
    const av = bChild.angvel();
    const wAlong = vdot(av, err.axis);
    const ang = Math.max(0, err.angle - 0.06); // deadzone taper
    // v1.0.2: cap the PD torque magnitude (run1: at large orientation
    // errors the uncapped law spun limbs to the governor's 10 rad/s cap
    // every frame — 2702 govClamps). Small-error tracking is identical;
    // only the large-error spin is limited. Gravity comp (below) is NOT
    // capped — it must cancel gravity fully.
    let mag = Ipd * (kp*ang - kd*wAlong) * strength;
    const maxTau = Ipd * CFG.torqueCapAccel;
    if(mag > maxTau) mag = maxTau; else if(mag < -maxTau) mag = -maxTau;
    const tau = vscale(err.axis, mag);
    // v1.0.5 (S2) + v1.0.6: twist damping — brake spin about the bone's
    // long (Y) axis, which the PD damping term cannot see (it only
    // brakes along the error axis). A log-roll otherwise persists
    // indefinitely at the governor cap (run4 video: Viper horizontal,
    // rolling, 100+ s). Single-body torque (like Rapier's angular
    // damping), not a couple. v1.0.6: uses the SINGLE-body inertia —
    // v1.0.5 used the chain inertia, whose damping ratio
    // (I_chain/I_body)*kdTwist*dt = 2.08 exceeded the explicit-
    // integration stability limit and hung the renderer (run5). Also
    // capped at the PD accel cap, like the PD term.
    const wY = vdot(av, curY);
    // Ibody is hoisted above (v1.0.8 P1: the PD term shares it).
    let twMag = Ibody * CFG.kdTwist * wY;
    const twMax = Ibody * CFG.torqueCapAccel;
    if(twMag > twMax) twMag = twMax; else if(twMag < -twMax) twMag = -twMax;
    const tauTwist = vscale(curY, -twMag);
    // v1.0.3 (B2): chain gravity compensation from chainInertiaAndGc
    // (replaces the single-body gc, which left ~85% of the chain weight
    // uncompensated at the hip/waist/shoulder).
    const gc = chain.gc;
    const tauTotal = vadd(vadd(tau, gc), tauTwist);
    try{ bChild.addTorque(tauTotal, true); }catch(e){ noteErr(e); }
    try{ bParent.addTorque(vscale(tauTotal, -1), true); }catch(e){}
  }
  // head: keep the head upright-ish toward the ghost neck->head dir is already
  // covered by the torso->head pair above (child=head). No extra work.
}
function driveRoot(f, ds, g, strength, bal, rmv, dt){
  const by = f._ar.byName;
  const pel = by.pelvis; if(!pel) return;
  const tgt = g.pos.pelvis; if(!tgt) return;
  const p = pel.translation(), v = pel.linvel();
  const m = pel.mass ? pel.mass() : 0.04;
  // v1.0.16 (C1): CORE ROOT FORCE — the PD term is sized by the WHOLE
  // body mass (cached live Rapier sum, as v1.0.14's weight comp), not
  // the pelvis mass. Sized by the pelvis (0.0169 kg) the spring is
  // k = 0.42 N/m moving a 0.107 kg body: zeta = 0.32 (underdamped)
  // and any comp bias floats the body ~0.3 m above the ghost (run14
  // f0: pelvis mean 0.92, max 1.42, ghost 0.81) while walk-follow
  // chases overshoot and grow (run14 f1: 1.4 m slide -> ROPEFIX
  // rebuild). Sized by bodyMass: k = 2.7 N/m, zeta = 0.80. The force
  // is SPLIT over the pelvis+torso core by supported mass (pelvis
  // carries pelvis+legs, torso carries torso+head+arms) so each body
  // still accelerates at kp*err — no waist whip, no new topple mode.
  // bodyMass + supported masses are computed BEFORE F now (v1.0.14
  // computed bodyMass after F; the PD needs it first).
  if(ds.bodyMass == null){
    ds.bodyMass = 0;
    for(const _k in by){ try{ const _mm = by[_k].mass ? by[_k].mass() : 0; if(_mm > 0) ds.bodyMass += _mm; }catch(e){} }
    if(!(ds.bodyMass > 0.05)) ds.bodyMass = 0.1072; // SEG_L sum fallback
    // supported masses: what each core body carries (live masses;
    // SEG_L fallbacks pelvis+legs 0.0415, torso+head+arms 0.0657)
    const _bm = (k)=>{ try{ const b = by[k]; return (b && b.mass) ? b.mass() : 0; }catch(e){ return 0; } };
    ds.mPelSup = _bm('pelvis') + _bm('uLegL') + _bm('lLegL') + _bm('uLegR') + _bm('lLegR');
    ds.mTorSup = _bm('torso') + _bm('head') + _bm('uArmL') + _bm('lArmL') + _bm('uArmR') + _bm('lArmR');
    if(!(ds.mPelSup > 0.02)) ds.mPelSup = 0.0415;
    if(!(ds.mTorSup > 0.03)) ds.mTorSup = 0.0657;
  }
  const mRoot = ds.bodyMass * CFG.rootMassFactor; // v1.0.17 (C2): half the v1.0.16 PD mass — full bodyMass tipped the attacking body into a fall/recover limit cycle (run16: falls 33, jitter 0.1822); the weight comp below stays FULL bodyMass
  // position PD toward the ghost pelvis
  const err = vsub(tgt, p);
  const errLen = vlen(err);
  if(errLen < 0.018) { /* inside deadzone: hold with gravity comp only */ }
  const tv = rmv || {vx:0, vy:0, vz:0};
  const verr = {x: v.x-tv.vx, y: v.y-tv.vy, z: v.z-tv.vz};
  let F = { x: mRoot*(CFG.kpRoot*err.x - CFG.kdRoot*verr.x),
            y: mRoot*(CFG.kpRoot*err.y - CFG.kdRoot*verr.y) + m*9.81,
            z: mRoot*(CFG.kpRoot*err.z - CFG.kdRoot*verr.z) };
  // v1.0.14 (W1): ROOT WEIGHT COMP — the root carries the WHOLE body,
  // not just the pelvis (without it the lift equilibrates at pelvis
  // ~0.48 m for a ghost at 0.81, run12). bodyMass is computed above
  // (v1.0.16 moved it before F so the PD term can use it). Added
  // BEFORE the airborne cap / strength scale / boosts so a fallen
  // airborne body still settles (cap), a down body still stays down
  // (strength 0.05 -> 0.335x comp), and the maxRootForce clamp still
  // bounds the total.
  F.y += (ds.bodyMass - m) * 9.81 * CFG.rootWeightComp;
  // balance pelvis support: extra upward force when sagging
  if(bal.pelvisSupport > 0) F.y += m*9.81*bal.pelvisSupport*0.8;
  // v1.0.5 (S1) + v1.0.7: while fallen AND AIRBORNE (pelvis above
  // fallenLiftHeight), cap the UPWARD root force at fallenLiftG x
  // pelvis weight — the full force held a spinning body airborne at
  // ghost height (run4 video), so the spin never dissipated. Capped,
  // the body settles to the mat. v1.0.7: a PRONE body (pelvis ~0.2 m)
  // gets FULL force — the v1.0.5 unconditional cap deadlocked get-up
  // (run6: bodies down 92% of the match) because 1.2g cannot raise a
  // prone body and the legs have no leverage from prone. (The cap
  // applies to the lift ABOVE weight: F.y includes +m*g already, so
  // cap total F.y at m*g*fallenLiftG.)
  // v1.0.13 (L1): the cap applies only above fallenCapHeight (0.75 m)
  // — a fallen body at 0.40-0.60 m is ON the mat, not airborne, and
  // capping its lift at 1.2x pelvis weight traps it there (run11:
  // both bodies stuck at pelvis ~0.46, fallen, 230+ uc). The run4
  // spinner the cap was built for sat at ghost height ~0.95 m.
  if(bal.fallen && p.y > CFG.fallenCapHeight){
    const maxLiftY = m * 9.81 * CFG.fallenLiftG;
    if(F.y > maxLiftY) F.y = maxLiftY;
  }
  // scale by strength (a gassed fighter's root drive weakens; the body sags)
  F = vscale(F, 0.3 + 0.7*strength);
  // v1.0.8 (P3): recovery lift boost — when fallen AND prone (pelvis
  // below fallenLiftHeight), the pelvis-sized root force (0.45 N max)
  // cannot lift the sprawled ragdoll (~1.05 N), so the body lies flat
  // forever (run7 f0: pelvis 0.24 m, unmoving, 100+ rows). Boost x4,
  // fading 0.20 -> 0.40 m; above 0.40 m the v1.0.7 airborne cap owns
  // the force (no boost). Bounded by the maxRootForce clamp below.
  if(bal.fallen && p.y < CFG.fallenLiftHeight){
    const bt = clamp((CFG.fallenLiftHeight - p.y) / 0.20, 0, 1);
    // v1.0.15 (A1): ADDITIVE lift — the v1.0.8 multiplicative x4 (kept
    // vertical-only in v1.0.13) launched the body into a limit cycle
    // once v1.0.14's weight comp made the base lift ~1.05 N (run13:
    // pelvis 0.49-1.50 m). +0.5 N faded: prone total 1.85 N.
    F.y += CFG.liftBoostN * bt;
  }
  // v1.0.12 (K1): kneel assist — a body upright but LOW (pelvis
  // 0.40-0.60 m, not fallen) sits in a dead zone: the fall latch
  // never trips (pelvis > fallPelvisY 0.40, lean < fallLean), so no
  // recoverBoost, and the blended PD alone cannot extend the legs
  // from a kneel (run10 f1: pelvis 0.38-0.50 for 60+ uc, af 1.0,
  // ghost standing at 1.02). Lift the pelvis with the same x4 boost,
  // fading 0.40 -> kneelAssistHeight, WITHOUT tripping the fallen
  // latch (no limp, no strength cut). Only when the GHOST is
  // standing (tgt.y > kneelGhostMin) — a crouching ghost means a
  // legitimate crouch, and the assist must not fight the animation.
  // Feet on the floor turn pelvis lift into leg extension, and
  // unloading the knees lets the PD extend them. Bounded by the
  // maxRootForce clamp below.
  // v1.0.13 (L1): fires in the 0.40-0.60 band REGARDLESS of fallen —
  // the v1.0.12 !fallen requirement + the v1.0.7 cap trapped fallen
  // bodies at pelvis ~0.46 (run11). Prone fallen bodies (pelvis <
  // fallenLiftHeight) get recoverBoost only — no stacking.
  // (L2): lift ONLY (F.y), not vscale — see recoverBoost above.
  if(p.y >= CFG.fallenLiftHeight && p.y < CFG.kneelAssistHeight && tgt.y > CFG.kneelGhostMin){
    const kt = clamp((CFG.kneelAssistHeight - p.y) / 0.20, 0, 1);
    // v1.0.15 (A1): ADDITIVE (see recoverBoost above).
    F.y += CFG.liftBoostN * kt;
  }
  const fLen = vlen(F);
  if(fLen > CFG.maxRootForce) F = vscale(F, CFG.maxRootForce/fLen);
  // v1.0.16 (C1): split the root force over the pelvis+torso core by
  // supported mass — both subsystems accelerate at kp*err together,
  // so the waist joint carries ~no inter-subsystem force (no whip,
  // no topple). Torso missing or flag off -> pelvis-only (v1.0.15).
  try{
    const tor = by.torso;
    if(CFG.rootCoreSplit && tor){
      const shP = ds.mPelSup / ds.bodyMass, shT = ds.mTorSup / ds.bodyMass;
      pel.addForce(vscale(F, shP), true);
      tor.addForce(vscale(F, shT), true);
    } else pel.addForce(F, true);
  }catch(e){ noteErr(e); }
  // yaw torque toward the ghost root yaw (from the facing)
}
  try{
    if(!f._arV || !f._arSeed){ if(typeof f._arInit==='function') f._arInit(); }
    const pel = f.animJoint('pelvis');
    let _rebuilt = false;
    if(!f._ar){ if(_origBuildAR){ _origBuildAR(f); _rebuilt = true; } }
    else { const p=f._ar.byName.pelvis.translation(); if(Math.hypot(p.x-pel.x,p.y-pel.y,p.z-pel.z)>1.4){ if(_origBuildAR){ _origBuildAR(f); _rebuilt = true; } } }
    if(!f._ar) return;
    // ROPEFIX (v1.0.1 — ported VERBATIM from the live engine stepAR; the
    // #273 base predates it). A body far from its anim target AND nearly
    // still AND sustained is stuck, not lagging — rebuild it at the anim
    // pelvis instead of dragging it through the ropes for 5+ s. Gated to
    // locomotion states only, never while grabbed, never in ragdoll.
    if(f._ar){ const _pp=f._ar.byName.pelvis.translation(), _pv=f._ar.byName.pelvis.linvel();
      const _perr=Math.hypot(_pp.x-pel.x,_pp.y-pel.y,_pp.z-pel.z);
      const _pspd=Math.hypot(_pv.x,_pv.y,_pv.z);
      const _loco=(f.state==='idle'||f.state==='walk'||f.state==='guard'||f.state==='block');
      const _grabbed=!!(f.grabbedBy||f.grabTarget||(f._grabHang>0));
      if(_perr>0.9 && _pspd<0.3 && _loco && !_grabbed){
        const _now=(typeof performance!=='undefined'?performance.now():Date.now());
        if(!f._arStuckSince) f._arStuckSince=_now;
        else if(_now-f._arStuckSince>500){ if(_origBuildAR){ _origBuildAR(f); _rebuilt = true; } f._arStuckSince=0; }
      } else { f._arStuckSince=0; } }
    if(!f._ar) return;
    // v1.0.1: a rebuild invalidates every joint handle attachMotors
    // recorded (knee motors point at removed joints) — force a re-attach.
    if(_rebuilt) ds2.attached = false;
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
    // fallen: motors go limp (Euphoria FallType RampDownStiffness) — BUT
    // only while the engine owns the recovery (ragdoll/down/ko/getup).
    // A fallen fighter who is NOT ragdolled gets the stand-up backstop
    // (v1.0.2): 0.5 s limp to sell the fall, then the motors ramp back to
    // full strength over 1 s and stand the body back up to the ghost.
    // Without this the latch + limp deadlock (run1): limp motors can
    // never lift the body, so the body never rises, so the latch never
    // clears — the fighter lies prone while the state machine attacks.
    let effStrength = strength;
    if(bal.fallen){
      const engineOwns = f.ragdoll || f.state==='down' || f.state==='ko' ||
        f.state==='pinned' || f.state==='pinnedDown' || f.state==='getup';
      if(engineOwns) effStrength = CFG.strengthMin;
      else{
        const tFall = now - (ds2.fallT || now);
        if(tFall < CFG.fallLimpS) effStrength = CFG.strengthMin;
        else effStrength = CFG.strengthMin + (strength - CFG.strengthMin) *
          clamp((tFall - CFG.fallLimpS)/CFG.fallRecoverS, 0, 1);
      }
    }
    driveJoints(f, ds2, g, effStrength, bal, dt);
    const rmv = rootMotionVelocity(f, ds2, g, dt, now);
    driveRoot(f, ds2, g, effStrength, bal, rmv, dt);
    renderTail(f);
  }catch(e){ noteErr(e); if(CFG.debug) warn('stepARNew error', e); }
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
let _savedGravityY = -30, _gravitySet = false, _gravityBindingSet = false;
function setEarthGravity(){
  try{
    // v1.0.1: also set the engine's bare GRAVITY binding (global lexical
    // `let` in the engine script) so a world created AFTER install is born
    // at -9.81 instead of -30. Runs before the world check on purpose.
    // Guarded: if the binding is unreachable, the w.gravity.y set below
    // + the watchdog retry still cover the live world.
    if(!_gravityBindingSet){
      try{ if(typeof GRAVITY!=='undefined'){ if(GRAVITY !== -9.81) _savedGravityY = GRAVITY; GRAVITY = -9.81; _gravityBindingSet = true; } }catch(e){}
    }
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
    if(_gravityBindingSet){ try{ if(typeof GRAVITY!=='undefined') GRAVITY = _savedGravityY; }catch(e){} _gravityBindingSet = false; }
    const w = W.__bpw;
    if(!w || !_gravitySet) return;
    if(w.gravity) w.gravity.y = _savedGravityY;
    _gravitySet = false;
  }catch(e){}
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
  // v1.0.18 EUPHORIA seam: _euphStiff multiplies before the final clamp
  const wr = {stamina: 100, state: 'down', _euphStiff: 4};
  chk('strengthDial v1.0.18 _euphStiff 4x on down = 0.2', Math.abs(strengthDial(wr)-0.2)<1e-9);
  const wrCap = {stamina: 100, state: 'idle', _euphStiff: 99};
  chk('strengthDial v1.0.18 _euphStiff clamps at 1.0', Math.abs(strengthDial(wrCap)-1)<1e-9);
  const wrZero = {stamina: 100, state: 'idle', _euphStiff: 0};
  chk('strengthDial v1.0.18 _euphStiff 0 -> min 0.05', Math.abs(strengthDial(wrZero)-0.05)<1e-9);
  // v1.0.2 fall FSM: body-based detection + recovery + no ghost false-positive
  (function(){
    const dsF = newDriveState();
    // v1.0.3: standing = torso +Y DOWN (BT first-minus-second): the fake
    // torso rotation is 180 deg about X, quaternion (1,0,0,0), and the
    // fake ghost torso dir is (0,-1,0). Identity rotation = +Y up =
    // UPSIDE-DOWN body.
    const fakeG = { pos: { pelvis: {x:0,y:0.9,z:0}, chest: {x:0,y:1.25,z:0}, ftL: {x:0.1,y:0,z:0}, ftR: {x:-0.1,y:0,z:0} },
                    dir: { torso: {x:0,y:-1,z:0} } };
    const mkF = (bodyY, rot) => ({ state: 'idle', zoneY: 0,
      _ar: { byName: { pelvis: { translation: function(){ return {x:0, y:bodyY, z:0}; } },
                       torso: { rotation: function(){ return rot || {x:1,y:0,z:0,w:0}; } } } } });
    // body prone (0.2 m) while the ghost stands tall -> FALLEN (body signal).
    // v1.0.4: sustained 12 frames (the debounce needs 10 consecutive).
    let b1 = null;
    for(let k = 0; k < 12; k++) b1 = balanceStep(mkF(0.2), dsF, fakeG, 1/60, 100 + k);
    chk('v1.0.2 prone body = fallen', b1.fallen === true && dsF.fallen === true);
    // body back up (0.9 m) -> RECOVERED (latch clears on the body)
    const b2 = balanceStep(mkF(0.9), dsF, fakeG, 1/60, 101);
    chk('v1.0.2 stood body = recovered', b2.fallen === false && dsF.fallen === false);
    // ghost crouch (pelvis 0.3 m) with the body standing -> NOT fallen
    // (the v1.0.0 false positive: a deep lunge tripped 'fallen')
    const dsG = newDriveState();
    const crouchG = { pos: { pelvis: {x:0,y:0.3,z:0}, chest: {x:0,y:0.65,z:0}, ftL: {x:0.1,y:0,z:0}, ftR: {x:-0.1,y:0,z:0} },
                      dir: { torso: {x:0,y:-1,z:0} } };
    const b3 = balanceStep(mkF(0.9), dsG, crouchG, 1/60, 102);
    chk('v1.0.2 ghost crouch, body up = not fallen', b3.fallen === false && dsG.fallen === false);
  })();
  chk('v1.0.2 fall ramp cfg', CFG.fallLimpS===0.5 && CFG.fallRecoverS===1.0 && CFG.torqueCapAccel===120);
  // v1.0.3 lean convention: upright torso (+Y down) is NOT fallen; an
  // upside-down torso (+Y up, identity rotation) IS fallen via the lean
  // clause even with the pelvis high (the v1.0.0/v1.0.2 inversion had
  // this exactly backwards — every upright fighter read as fallen).
  (function(){
    const fakeG3 = { pos: { pelvis: {x:0,y:0.9,z:0}, chest: {x:0,y:1.25,z:0}, ftL: {x:0.1,y:0,z:0}, ftR: {x:-0.1,y:0,z:0} },
                     dir: { torso: {x:0,y:-1,z:0} } };
    const mkF3 = function(bodyY, rot){ return { state: 'idle', zoneY: 0,
      _ar: { byName: { pelvis: { translation: function(){ return {x:0, y:bodyY, z:0}; } },
                       torso: { rotation: function(){ return rot || {x:1,y:0,z:0,w:0}; } } } } }; };
    const dsU = newDriveState();
    const bU = balanceStep(mkF3(0.9), dsU, fakeG3, 1/60, 200);
    chk('v1.0.3 upright torso (+Y down) = not fallen', bU.fallen === false && dsU.fallen === false);
    const dsD = newDriveState();
    let bD = null; // v1.0.4: sustained 12 frames (the debounce needs 10 consecutive)
    for(let k = 0; k < 12; k++) bD = balanceStep(mkF3(0.9, {x:0,y:0,z:0,w:1}), dsD, fakeG3, 1/60, 201 + k);
    chk('v1.0.3 upside-down torso (+Y up) = fallen', bD.fallen === true && dsD.fallen === true);
  })();
  // v1.0.3 chain maps: every PD child has a chain; the waist chain holds
  // head + both arms; the hip chain holds the shin.
  chk('v1.0.3 CHAIN covers PD children', JOINT_PAIRS.every(function(p){ return CHAIN[p[1]] && CHAIN[p[1]].indexOf(p[1]) >= 0; }));
  chk('v1.0.3 waist chain', CHAIN.torso.indexOf('head') >= 0 && CHAIN.torso.indexOf('uArmL') >= 0 && CHAIN.torso.indexOf('lArmR') >= 0);
  chk('v1.0.3 hip chain', CHAIN.uLegL.indexOf('lLegL') >= 0 && CHAIN.uLegR.indexOf('lLegR') >= 0);
  // v1.0.3 chain math: composite I exceeds the single-body I by the
  // parallel-axis term, and the gc opposes gravity (negative of the
  // gravity torque) for a horizontal chain.
  (function(){
    const mkB = function(x, y, z, m){ return { translation: function(){ return {x:x,y:y,z:z}; }, mass: function(){ return m; } }; };
    const by = { torso: mkB(0, 1.2, 0, 0.04), head: mkB(0, 1.65, 0, 0.012),
                 uArmL: mkB(0.3, 1.3, 0, 0.004), lArmL: mkB(0.3, 1.0, 0, 0.003),
                 uArmR: mkB(-0.3, 1.3, 0, 0.004), lArmR: mkB(-0.3, 1.0, 0, 0.003) };
    const single = inertiaOf(by.torso, SEG_HALF.torso);
    const ch = chainInertiaAndGc(by, 'torso', {x:0, y:1.0, z:0});
    chk('v1.0.3 chain I > single I', ch.I > single * 2);
    // horizontal torso chain: COMs to the +x side of the anchor, gravity
    // pulls -y; gravity torque is -z (clockwise), so the compensation
    // must be +z.
    const byH = { torso: mkB(0.2, 1.0, 0, 0.04), head: mkB(0.5, 1.0, 0, 0.012),
                  uArmL: mkB(0.2, 1.0, 0, 0.004), lArmL: mkB(0.2, 1.0, 0, 0.003),
                  uArmR: mkB(0.2, 1.0, 0, 0.004), lArmR: mkB(0.2, 1.0, 0, 0.003) };
    const chH = chainInertiaAndGc(byH, 'torso', {x:0, y:1.0, z:0});
    chk('v1.0.3 chain gc opposes gravity', chH.gc.z > 0);
  // v1.0.4 fall debounce: a 1-frame fall condition does NOT trip
  // 'fallen'; a sustained (12-frame) condition DOES.
  (function(){
    const fakeG4 = { pos: { pelvis: {x:0,y:0.9,z:0}, chest: {x:0,y:1.25,z:0}, ftL: {x:0.1,y:0,z:0}, ftR: {x:-0.1,y:0,z:0} },
                     dir: { torso: {x:0,y:-1,z:0} } };
    const mkF4 = function(bodyY){ return { state: 'idle', zoneY: 0,
      _ar: { byName: { pelvis: { translation: function(){ return {x:0, y:bodyY, z:0}; } },
                       torso: { rotation: function(){ return {x:1,y:0,z:0,w:0}; } } } } }; };
    const dsT = newDriveState();
    balanceStep(mkF4(0.2), dsT, fakeG4, 1/60, 300); // 1 frame prone
    chk('v1.0.4 1-frame fall does not trip', dsT.fallen === false);
    const dsS = newDriveState();
    for(let k = 0; k < 12; k++) balanceStep(mkF4(0.2), dsS, fakeG4, 1/60, 300 + k);
    chk('v1.0.4 sustained fall trips', dsS.fallen === true);
    chk('v1.0.4 debounce cfg', CFG.fallDebounceFrames === 5); // v1.0.8: 10 -> 5 (tumble latch)
  chk('v1.0.5 spin cfg', CFG.kdTwist === 20 && CFG.fallenLiftG === 1.2 && CFG.kneeStiffness === 600 && CFG.kneeDamping === 100);
  // v1.0.6: twist damping ratio (single-body I) must stay well under the
  // explicit-integration stability limit of 2 (v1.0.5's chain-I ratio
  // was 2.08 and hung the renderer). kdTwist * dt at 60 fps = 0.33.
  chk('v1.0.6 twist damping stable', CFG.kdTwist * (1/60) < 1.0);
  // v1.0.7: lift cap is airborne-only — threshold between prone (~0.2)
  // and standing (~0.95) pelvis heights.
  chk('v1.0.7 lift cap airborne-only', CFG.fallenLiftHeight === 0.4);
  // v1.0.8: recovery boost present; PD split is structural (code-level).
  chk('v1.0.8 recover boost cfg', CFG.liftBoostN === 0.5); // v1.0.15: multiplicative recoverBoost (x4) replaced by additive liftBoostN (0.5 N)
  chk('v1.0.16 core root force cfg', CFG.rootCoreSplit === true && Math.abs((0.0415 + 0.0657) - 0.1072) < 1e-9); // supported-mass fallbacks sum to the SEG_L body mass
  { const _mR = 0.1072*CFG.rootMassFactor, _kR = _mR*CFG.kpRoot, _cR = _mR*CFG.kdRoot, _zR = _cR/(2*Math.sqrt(_kR*0.1072));
    chk('v1.0.16 root damping ratio', _zR > 0.4 && _zR < 0.8); } // v1.0.17: factor-0.5 root spring: zeta ~0.57 (full bodyMass was 0.80 but tipped the attacker, run16; pelvis-sized was 0.32 — float + chase growth, run14)
  chk('v1.0.17 root mass factor cfg', CFG.rootMassFactor === 0.5);
  // v1.0.11: blend between single-body (0) and chain (1); 0.5 keeps the
  // discrete damping ratio under the stability limit at the hip (9x):
  // (1+0.5*8)*kdJoint/60 = 5*11/60 = 0.92 < 2.
  chk('v1.0.11 pd blend cfg', CFG.pdChainBlend === 0.6 && (1 + CFG.pdChainBlend*8) * CFG.kdJoint / 60 < 2.0); // v1.0.12: 0.5 -> 0.6 (5.8*11/60 = 1.06 < 2)
  // v1.0.12: kneel assist spans the dead zone (fall trip 0.40 to
  // recovery clear 0.55, plus margin) and only fires for a standing
  // ghost (a lunging ghost crouches below 0.40).
  chk('v1.0.12 kneel assist cfg', CFG.kneelAssistHeight === 0.60 && CFG.kneelGhostMin === 0.75 && CFG.kneelAssistHeight > CFG.fallPelvisY + 0.15 && CFG.kneelGhostMin > CFG.kneelAssistHeight);
  // v1.0.13: the airborne cap sits ABOVE the kneel-assist band, so a
  // fallen body at 0.40-0.60 gets full lift; the cap still catches a
  // body held at ghost height (~0.95).
  chk('v1.0.13 lift path cfg', CFG.fallenCapHeight === 0.75 && CFG.fallenCapHeight > CFG.kneelAssistHeight && CFG.fallenCapHeight < 0.95);
  // v1.0.14: weight comp on; the SEG_L total (density-1 cuboids) is
  // 0.1072 kg — the fallback if live masses ever read as 0.
  chk('v1.0.14 weight comp cfg', CFG.rootWeightComp === 1.0 && Math.abs(SEG_L.reduce((a, sg) => a + 8*sg[2][0]*sg[2][1]*sg[2][2], 0) - 0.1072) < 0.001);
  })();
  })();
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
    chk('stepARNew carries ROPEFIX', stepARNew.toString().indexOf('_arStuckSince')>=0);
  }
}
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
const API = {
  version: VERSION, cfg: CFG, stats: ST,
  selfTest: selfTest, install: installAll, enable: enable, disable: disable,
  isLive: isLive, strengthDial: strengthDial, balanceStep: balanceStep,
  readGhost: readGhost, ikLeg: ikLeg, kneeBendMotor: kneeBendMotor, chainInertiaAndGc: chainInertiaAndGc,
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
      lastError: ST.lastError, // v1.0.9: export the recorded message
      lastErrorStack: ST.lastErrorStack, // v1.0.10: export the stack
      balanceAmount: ST.balanceAmount, comToSupport: ST.comToSupport,
      trackingErr: ST.trackingErr };
  }
};
// boot: install now if BPHYS is already there, else watchdog retries.
try{ installAll(); }catch(e){ noteErr(e); }
try{ startWatchdog(); }catch(e){}
return API;
})();
// === BANNON_ACTIVERAGDOLL — END ===
