#pragma once
// BANNON_GRAB — the weld grab, lift-by-force, and throw (S5, from S3 §4.1/§4.4/§4.6
// and S4 §6/§7).
//
// SOURCES: Human Fall Flat (S3 — the weld joint, the re-grab delay, the anti-mat
// rule, lift-by-force) and Gang Beasts (S4 — grab types, stamina drains, the throw).
// S3 §4 and S4 §6–§7 are the teardowns; this header is the wire-up.
//
// ⚠️ PROVISIONAL NUMBERS (S3 scope note): the HFF constants below come from a public
// decompilation mirror (github.com/2837164889/HumanFallFlat), NOT re-verified against
// the sourced build's DLL — the download is only 54% partial. Every HFF-sourced
// constant is marked [HFF-PROVISIONAL] and must be re-checked against the completed
// download (S3 §6.1) before it is treated as final. The STRUCTURES (weld, gates,
// force routing) are the wire-up; the constants are starting tunes.
//
// THE ONE RULE THAT MATTERS: HFF's grab never tires, never fails on weight, and has
// no strength stat — any body can lift any body forever. Bannon MUST NOT copy that.
// HFF supplies the FORCE LAYER (how a grab/lift executes physically); BANNON_LIFTPHYS
// supplies the DECISION LAYER (whether it is allowed, how it goes, what it costs).
// The weld below is what the resolver drives AFTER the lift/struggle/exertion gates
// (M5's seam) have decided the outcome. A grab that the decision layer refused never
// forms; a lift the decision layer botched releases the weld into a fall.
//
// THE WELD (HFF §4.1): grabbing creates a joint with ALL 6 degrees of freedom Locked
// — the hand and the grabbed object become one rigid assembly until release or until
// the break force is exceeded. 20,000 N [HFF-PROVISIONAL] is effectively "never breaks
// in normal play" (a body weighs hundreds of newtons); Gang Beasts' grab joint breaks
// at ~15,000 [S4 §6.1, INFERRED from one mulss]. Bannon takes HFF's 20,000 N as the
// default and notes GB's 15,000 as the tune-down candidate — both agree the joint
// should only break in extreme physics pile-ups, never in normal play.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── the weld joint (S3 §4.1, S4 §6.1) ───────────────────────────────────────────────
constexpr float GRAB_BREAK_FORCE_N = 20000.0f;    // [HFF-PROVISIONAL] weld break force
constexpr float GRAB_BREAK_TORQUE_NM = 20000.0f;  // [HFF-PROVISIONAL] weld break torque
// GB's candidate, kept as the tune-down: S4 §6.1 INFERRED 15,000 from `mulss 15000`.
constexpr float GRAB_BREAK_FORCE_GB_N = 15000.0f;

// Over-extension auto-release (S3 §4.1): if a hand gets further than sqrt(6) ≈ 2.45 m
// from the chest, the grab input is forced off — the game lets go rather than
// dislocating the shoulder. [HFF-PROVISIONAL]
constexpr float GRAB_MAX_HAND_CHEST_DIST_M = 2.45f;

// ── grab gates (S3 §4.1) ────────────────────────────────────────────────────────────
// Contact grab: on collision, if the grab button is held and the contact point is
// within 0.5 m of the hand's target position, the joint forms at the contact.
// [HFF-PROVISIONAL]
constexpr float GRAB_CONTACT_RANGE_M = 0.5f;

// THE ANTI-MAT RULE (S3 §4.1): while the character is on the ground, grabbing a
// non-Target-tagged, non-human object requires the contact normal to face the hand:
// dot(normal, hand->target) >= 0.7 for static objects / 0.4 for rigidbodies, and a
// minimum approach depth of 0.2 m static / 0.05 m rigidbody. Without this, pressing
// grab while standing welds your hands to the floor under your feet. In Bannon this
// is the rule that keeps "grab" from becoming "glue yourself to the mat". Grabbed
// humans are EXEMPT — you can always grab another wrestler. [HFF-PROVISIONAL]
constexpr float GRAB_ANTI_MAT_DOT_STATIC = 0.7f;
constexpr float GRAB_ANTI_MAT_DOT_RIGIDBODY = 0.4f;
constexpr float GRAB_ANTI_MAT_DEPTH_STATIC_M = 0.2f;
constexpr float GRAB_ANTI_MAT_DEPTH_RIGIDBODY_M = 0.05f;

inline bool grabAntiMatAllows(bool grounded, bool targetIsHuman, bool targetIsTargetTagged,
                              bool targetIsStatic, float normalDot, float approachDepthM) {
    if (!grounded) return true;                    // airborne: no mat underfoot to glue to
    if (targetIsHuman) return true;                // humans are always grabbable
    if (targetIsTargetTagged) return true;         // Target-tagged surfaces are meant to be grabbed
    float dotMin = targetIsStatic ? GRAB_ANTI_MAT_DOT_STATIC : GRAB_ANTI_MAT_DOT_RIGIDBODY;
    float depthMin = targetIsStatic ? GRAB_ANTI_MAT_DEPTH_STATIC_M : GRAB_ANTI_MAT_DEPTH_RIGIDBODY_M;
    return normalDot >= dotMin && approachDepthM >= depthMin;
}

// ── re-grab delay (S3 §4.1) ─────────────────────────────────────────────────────────
// After a hand releases, it cannot grab again until
//   grabTime > 0.1 + 0.14 x |pitch change since release| / 80 seconds
// (the sensor's grab flag needs twice that). So re-grab takes ~0.2–0.48 s depending
// on how much the camera pitched. The dev added this when multiplayer shipped to kill
// the "swing climb" exploit. In Bannon the delay also paces the lockup game — a
// dropped hold cannot be instantly re-grabbed. [HFF-PROVISIONAL]
inline float grabRegrabDelaySec(float pitchChangeDeg) {
    float p = pitchChangeDeg < 0.0f ? -pitchChangeDeg : pitchChangeDeg;
    return 0.1f + 0.14f * p / 80.0f;
}

// ── grab types + stamina drain (S4 §6.2) ────────────────────────────────────────────
// GB's per-target grab-type table. Drain rates are S4-INFERRED (5/20/50 from the
// DrainSlow/Medium/Fast enum + the mulss constants in UpdateGrab) — starting values,
// tune live. All beast body parts are DrainSlow, so holding a wrestler drains ~5/s
// (100 stamina ≈ 20 s max hold on a fresh meter). Holding drains ALWAYS — even with
// feet on the floor (GB 1.13: "to prevent people from getting into exploitable
// positions where they can hang on forever"). At zero stamina the grip auto-releases,
// and zero stamina also cuts the LIFT force, not just the grip (GB 1.13 bug fix).
enum GrabType { GRAB_IGNORE = 0, GRAB_BREAK, GRAB_DRAIN_SLOW, GRAB_DRAIN_MEDIUM, GRAB_DRAIN_FAST, GRAB_PERMANENT };

inline float grabDrainPerSec(GrabType t) {
    switch (t) {
        case GRAB_DRAIN_SLOW:   return 5.0f;
        case GRAB_DRAIN_MEDIUM: return 20.0f;
        case GRAB_DRAIN_FAST:   return 50.0f;
        default:                return 0.0f;   // Ignore/Break/Permanent drain nothing
    }
}

// Grab targeting priority (S4 §6.1): the aim assist steers hands at the good targets
// — head/stomach/crotch Highest, chest/waist/hips/leftHand High, everything else
// Medium. Without this, grabbing with floppy arms would be unplayable.
enum GrabPriority { GRAB_PRIO_MEDIUM = 3, GRAB_PRIO_HIGH = 4, GRAB_PRIO_HIGHEST = 5 };

// ── lift-by-force execution (S3 §4.4) ───────────────────────────────────────────────
// A grabbed object is lifted/carried by FORCES, not by parenting. The object stays a
// free rigidbody; the hands push/pull it toward where the camera points. This is the
// execution layer under BANNON_LIFTPHYS's decision layer (see the header comment):
// the hoist RATE still follows the Hill curve (bannon_solvers.h hillLiftRate) — the
// forces below are HOW the lift is applied, not how fast it is allowed to go.
// [HFF-PROVISIONAL throughout this section]
//
//   Lift force: horizontal = liftDirection.XZ x 200 N (maxPushForce),
//               vertical   = max(0, liftDirection.y) x 500 N (maxLiftForce).
//               Looking up lifts; looking down does not push down.
//   Mass factor: 0.5 + 0.5 x InverseLerp(0, 100, mass) — a 100+ kg object gets the
//               full force, a light object gets half. (Counter-intuitive but observed:
//               heavier objects get MORE lift force, up to the cap — the dev
//               compensates for weight so heavy objects remain liftable. Bannon keeps
//               this AND the Hill slowdown: the INTENT force scales with the load
//               while the ACHIEVED hoist rate follows Hill.)
//   Distance falloff: force x halfDistance / (halfDistance + distance-to-hand),
//               default halfDistance 1 m — at arm's length the force fades out.
//   Reaction: the hand and chest each take -50% of the lift force — lifting a heavy
//               object drags your own body down/forward. This is the physical source
//               of Bannon's teeter: the load literally pulls the lifter off-balance.
constexpr float LIFT_PUSH_FORCE_N = 200.0f;    // [HFF-PROVISIONAL]
constexpr float LIFT_LIFT_FORCE_N = 500.0f;    // [HFF-PROVISIONAL]
constexpr float LIFT_HALF_DISTANCE_M = 1.0f;   // [HFF-PROVISIONAL]

inline float liftMassFactor(float massKg) {
    float t = massKg / 100.0f;
    if (t < 0.0f) t = 0.0f;
    if (t > 1.0f) t = 1.0f;
    return 0.5f + 0.5f * t;
}

inline float liftDistanceFalloff(float distanceToHandM) {
    float d = distanceToHandM < 0.0f ? 0.0f : distanceToHandM;
    return LIFT_HALF_DISTANCE_M / (LIFT_HALF_DISTANCE_M + d);
}

// Lift force on the held body, split into horizontal (push) and vertical (lift)
// components. liftDirY is the y of the (normalized) lift direction: looking up lifts,
// looking down does not push down (vertical term clamps at 0).
struct LiftForce { float pushN = 0.0f, liftN = 0.0f; };
inline LiftForce liftForceFor(float massKg, float distanceToHandM, float liftDirY) {
    float f = liftMassFactor(massKg) * liftDistanceFalloff(distanceToHandM);
    LiftForce out;
    out.pushN = LIFT_PUSH_FORCE_N * f;
    out.liftN = LIFT_LIFT_FORCE_N * f * (liftDirY > 0.0f ? liftDirY : 0.0f);
    return out;
}

// ── throw = release + impulse (S3 §4.6, S4 §7) ──────────────────────────────────────
// HFF has no throw button: you throw by swinging the grabbed body and releasing at
// the right moment — the body's velocity at release IS the throw. A wrestling game
// needs an explicit throw IMPULSE on release (Bannon's X=Throw / Y=Toss inputs
// already define this at the input layer). The release velocity is inherited, plus a
// resolver-computed impulse along the input direction (scaled by throw strength and
// by the lifter's strength-vs-victim-mass ratio — the BANNON_LIFTPHYS decision again).
// Spinning adds rotational velocity (GB §7).
inline Vec3 throwReleaseVelocity(const Vec3& carrierVel, const Vec3& limbVel,
                                 const Vec3& throwDir, float throwImpulseN,
                                 float victimMassKg, float throwStrengthMul = 1.0f) {
    Vec3 v = carrierVel + limbVel;
    float m = victimMassKg < 1.0f ? 1.0f : victimMassKg;
    // Impulse -> velocity change: dv = J / m (the throw impulse is an impulse in N*s).
    v += throwDir.normalized() * (throwImpulseN * throwStrengthMul / m);
    return v;
}

// ── grab-as-signal (S3 §4.12) ───────────────────────────────────────────────────────
// Grabbing is an event the world reacts to: OnGrab()/OnRelease() on every grabbable
// (opponent body parts, weapons, ropes, turnbuckle pads). The native side names the
// events; the UE side implements the IGrabbable-equivalent interface. The "joint
// target resets to its current position on release" trick (HFF JointParamsOnGrab) is
// how a bent turnbuckle or a moved ladder behaves: it stays where you left it.
enum GrabEvent { GRAB_EVENT_GRAB = 0, GRAB_EVENT_RELEASE };

// Carry tracking (S3 §4.1): on release, if the object moved > 0.1 m horizontally, it
// counts as a carry (stats/achievements). [HFF-PROVISIONAL]
constexpr float GRAB_CARRY_MIN_DIST_M = 0.1f;

} // namespace bannon
