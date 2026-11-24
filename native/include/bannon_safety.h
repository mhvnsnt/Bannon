#pragma once
// BANNON_SAFETY — the global safety governors + the physics baseline (S5, from S3 §3
// and S4 §3).
//
// SOURCES: Human Fall Flat (S3 §3 — angular cap, velocity-delta clamp, NaN/huge-force
// rejection) and Gang Beasts (S4 §3 — global physics settings: double gravity, 50 Hz,
// solver iterations, angular cap). S3 §3 and S4 §3 are the teardowns; this header is
// the wire-up.
//
// WHY GOVERNORS EXIST: a physics game lives or dies by its worst frame. One NaN force,
// one runaway spin, one 100 m/s body and the match is a fireworks show. Both source
// games ship hard governors that make a single bad frame harmless — Bannon takes them
// as LAW, applied to every force the S5 package adds (W1–W9 in S3's spec all route
// through these) and to the existing PD/solvers where they touch bodies.
//
// THE ANGULAR CAP RECONCILIATION: HFF caps every body part at 10 rad/s
// [HFF-PROVISIONAL]; Gang Beasts caps the whole sim at 7 rad/s (OBSERVED,
// PhysicsManager — "a quiet hero: it keeps thrown bodies from spinning absurdly").
// Bannon takes the STRICTER 7 rad/s as the one cap — it shipped in the game closest
// to wrestling, and a wrestler spinning faster than ~1.1 revolutions/second reads as
// broken, not athletic. HFF's 10 is noted as the looser ceiling it replaces.
//
// TIMESTEP: Gang Beasts runs 50 Hz fixed; Bannon already runs 120 Hz (FIXED_DT).
// 50 Hz is the floor the governors assume, not a target — Bannon keeps 120 Hz, and
// the per-step velocity-delta clamp scales with dt, so it is correct at either rate.
// GRAVITY: Gang Beasts runs -20 m/s^2 (double Earth) — "the single biggest feel
// number". Bannon's gravity scale is a TUNING TARGET (start at 2x, tune to taste —
// Chaos != PhysX, so do not copy blindly); the native laws use 9.81 where a number
// is needed (the rope sim, the lift model) and the gravity scale lives in the UE
// project settings, not here.
#include "bannon_core.h"
#include <cmath>

namespace bannon {

// ── angular velocity cap (S4 §3 — the reconciled choice; S3 §3's 10 rad/s noted) ───
constexpr float MAX_ANGULAR_VEL_RAD_S = 7.0f;    // GB OBSERVED (PhysicsManager)
constexpr float MAX_ANGULAR_VEL_HFF_RAD_S = 10.0f; // HFF [HFF-PROVISIONAL] — the looser ceiling

inline float clampAngularVelocity(float omegaRadS) {
    if (omegaRadS > MAX_ANGULAR_VEL_RAD_S) return MAX_ANGULAR_VEL_RAD_S;
    if (omegaRadS < -MAX_ANGULAR_VEL_RAD_S) return -MAX_ANGULAR_VEL_RAD_S;
    return omegaRadS;
}

// ── velocity-delta clamp (S3 §3) ───────────────────────────────────────────────────
// Every frame, each body's velocity delta is clamped to 1000 x dt (≈20 m/s per 50 Hz
// step at 1000 m/s^2 max acceleration), with a special case that ignores velocity
// reversals (a body bouncing off a wall doesn't eat its whole budget on the reversal).
// This is a global anti-explosion governor. [HFF-PROVISIONAL]
constexpr float MAX_VELOCITY_DELTA_ACCEL_MS2 = 1000.0f;   // [HFF-PROVISIONAL]

// Clamp a velocity change to the per-step budget. Returns the allowed new velocity.
// A pure reversal (new velocity opposite in direction to old, same magnitude class)
// is exempt — bouncing off a wall is not an explosion.
inline Vec3 clampVelocityDelta(const Vec3& oldVel, const Vec3& newVel, float dt) {
    Vec3 dv = newVel - oldVel;
    float budget = MAX_VELOCITY_DELTA_ACCEL_MS2 * dt;
    float len = dv.length();
    if (len <= budget || len < 1e-6f) return newVel;
    // Reversal exemption: if the new velocity points opposite to the old one, the
    // change is a bounce, not a runaway — let it through.
    if (oldVel.dot(newVel) < 0.0f) return newVel;
    return oldVel + dv * (budget / len);
}

// ── NaN / huge-force rejection (S3 §3) ─────────────────────────────────────────────
// All muscle forces go through SafeAddForce/SafeAddTorque, which drop any force
// containing NaN or with magnitude^2 > 2.5e11 (≈500,000 N) and any torque with
// magnitude^2 > 1e10 (≈100,000 N*m). A single bad frame can never launch a body to
// infinity. [HFF-PROVISIONAL thresholds]
constexpr float SAFE_FORCE_MAX_SQ = 2.5e11f;    // ≈500,000 N — [HFF-PROVISIONAL]
constexpr float SAFE_TORQUE_MAX_SQ = 1.0e10f;   // ≈100,000 N*m — [HFF-PROVISIONAL]

inline bool safeForceOk(const Vec3& f) {
    if (std::isnan(f.x) || std::isnan(f.y) || std::isnan(f.z)) return false;
    float m2 = f.x * f.x + f.y * f.y + f.z * f.z;
    return m2 <= SAFE_FORCE_MAX_SQ;
}
inline bool safeTorqueOk(const Vec3& t) {
    if (std::isnan(t.x) || std::isnan(t.y) || std::isnan(t.z)) return false;
    float m2 = t.x * t.x + t.y * t.y + t.z * t.z;
    return m2 <= SAFE_TORQUE_MAX_SQ;
}

// ── the global physics baseline (S4 §3, W1) ────────────────────────────────────────
// Tuning targets for the UE/Chaos project settings, stated once so the two builds
// agree. Gravity scale 2x Earth (≈ -20 m/s^2 equivalent); solver iterations >= 8 /
// velocity >= 5 (or the Chaos equivalent: substeps + high solver quality); sleep
// threshold low (0.01) so still bodies sleep; bounce threshold 2.0 m/s (impacts below
// this don't bounce); max depenetration velocity 10. Bannon's linear cap (MAX_BODY_VEL
// 3.8 m/s) is far stricter than GB's per-segment suppressor (100 m/s) — the native
// cap governs bodies, the suppressor is a backstop that should never fire.
constexpr float PHYSICS_GRAVITY_SCALE = 2.0f;        // GB -20 m/s^2, as a scale
constexpr float PHYSICS_GRAVITY_MS2 = 20.0f;         // GB OBSERVED gravity magnitude
constexpr int   PHYSICS_SOLVER_ITERATIONS = 8;       // GB OBSERVED (Unity default 6)
constexpr int   PHYSICS_SOLVER_VELOCITY_ITERATIONS = 5; // GB OBSERVED (Unity default 1)
constexpr float PHYSICS_SLEEP_THRESHOLD = 0.01f;     // GB OBSERVED
constexpr float PHYSICS_BOUNCE_THRESHOLD_MS = 2.0f;  // GB OBSERVED
constexpr float PHYSICS_MAX_DEPENETRATION_VEL_MS = 10.0f; // GB OBSERVED
constexpr float PHYSICS_SEGMENT_SUPPRESSOR_MS = 100.0f;  // GB SegmentSuppressor (backstop)

} // namespace bannon
