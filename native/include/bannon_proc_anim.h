#pragma once
// BANNON procedural animation — flinch/recoil, emergent get-up, struggle wobble
// (industry-pull lane, 2026-11-19).
//
// WHY IT EXISTS: Bannon's moves come from real clips (AKI / 2K / Tekken banks), but
// the moments BETWEEN clips are procedural or nothing: the half-second after a punch
// lands, the scramble back to the feet, the shake in a lift that's about to fail.
// Shipping games fill those gaps with procedural layers, not more clips — and the
// S4 Gang Beasts teardown shows the purest form of it: NO get-up clip exists at all,
// the character torques itself upright and the spring-ball re-centers under the hips,
// so recovery LOOKS like a struggle because it IS one (S4 §1.8, OBSERVED in
// disassembly: Stand() torques the torso upright; Unconscious applies zero forces).
//
// This header is the teardown-rebuild of that idea for Bannon: original code, with
// the S4-observed structures and numbers cited where they come from. It layers on top
// of the clip-driven pose (bannon_pose.h additivePose) and the PD ragdoll
// (bannon_ragdoll.h) — it never replaces a real clip, it fills the seams between them.
#include "bannon_core.h"
#include "bannon_rig.h"
#include "bannon_pose.h"
#include <cmath>

namespace bannon {

// ── FLINCH / RECOIL ──────────────────────────────────────────────────────────────────
// A hit lands: the struck body jerks along the hit direction, then settles. The offset
// is an impulse-decay — sharp at t=0, gone in ~0.35 s — layered additively on the
// chest/head so the flinch reads on the torso without fighting the legs.
// Magnitude scales with damage through the same curve as the ragdoll blend
// (motorBlendAfterImpact) so a tap barely moves the head and a finisher snaps it.
struct Flinch {
    Vec3 dir;        // hit direction (world, unit)
    float mag = 0.0f; // peak offset in metres
    float t = 0.0f;   // seconds since the hit
    bool active = false;
};

inline void flinchStart(Flinch& f, const Vec3& hitDir, float damage) {
    f.dir = hitDir.normalized();
    // peak chest offset: 2 cm for a jab, ~14 cm for a finisher-level hit
    float d = damage < 0.0f ? 0.0f : damage;
    f.mag = 0.02f + 0.12f * (1.0f - 1.0f / (1.0f + d * 0.25f));
    f.t = 0.0f;
    f.active = true;
}

// current offset to add to the chest/head targets; call every step, then layer it
// with additivePose or add it straight to the PD targets. Decays to ~0 in 0.4 s.
inline Vec3 flinchOffset(Flinch& f, float dt) {
    if (!f.active) return Vec3();
    f.t += dt;
    // impulse-decay: exp(-9t) is under 3% by 0.4 s; the sin term is the single
    // overshoot-and-settle wobble (one half-cycle, ~0.25 s period)
    float env = std::exp(-9.0f * f.t);
    float wob = 1.0f + 0.35f * std::sin(f.t * 25.0f) * std::exp(-6.0f * f.t);
    if (env < 0.02f) { f.active = false; return Vec3(); }
    return f.dir * (f.mag * env * wob);
}

// ── EMERGENT GET-UP (S4 Gang Beasts teardown-rebuild) ────────────────────────────────
// No get-up clip: when conscious and down, the body torques its torso upright and
// re-centers its support under its hips. The SAME weak torque authority that makes
// the ragdoll floppy is what makes recovery look like a struggle — the torque is
// deliberately too weak to snap upright, so the body rocks, overshoots, and settles.
// (S4 §1.8 / §5: Stand() torques torso upright; spring-ball re-centers under hips;
//  Unconscious state applies ZERO forces — a KO'd body never tries to get up.)
//
// getUpTorque returns the torque (about the pelvis) to apply this step. The caller
// feeds it to the PD motors (bannon_ragdoll.h) or the Jolt SixDOF motors
// (bannon_jolt.h) as an extra drive term while the get-up state is active.
struct GetUpDrive {
    float strength = 1.0f;   // 1 = fresh, 0 = gassed flat (torque scales with stamina)
    bool conscious = true;   // false = KO'd: zero torque, pure ragdoll (S4 OBSERVED)
};

// spineDir = current pelvis->chest direction (world, unit); up = world up (0,1,0).
// Returns torque about the pelvis in the direction that rights the spine. The
// magnitude is a PD law on the tilt angle: strong when flat on the mat, gentle near
// upright, damped so it doesn't oscillate forever. The 0.55 base gain is the S4
// "weak torque authority" — deliberately under-powered, on purpose.
inline Vec3 getUpTorque(const Vec3& spineDir, float angVelAboutAxis, const GetUpDrive& g) {
    if (!g.conscious || g.strength <= 0.0f) return Vec3();
    Vec3 up(0, 1, 0);
    Vec3 s = spineDir.normalized();
    float cosTilt = s.dot(up);
    cosTilt = cosTilt < -1.0f ? -1.0f : (cosTilt > 1.0f ? 1.0f : cosTilt);
    float tilt = std::acos(cosTilt);                 // 0 = upright, ~90° = flat on the mat
    if (tilt < 0.02f) return Vec3();                 // already upright
    Vec3 axis = s.cross(up);                         // rotate spine toward up about this axis
    if (axis.lengthSq() < 1e-8f) axis = Vec3(1, 0, 0);
    axis = axis.normalized();
    float kp = 0.55f * g.strength;                   // S4 weak-authority gain
    float kd = 0.18f * g.strength;                   // damping: one rock, then settle
    float mag = kp * tilt - kd * angVelAboutAxis;
    if (mag < 0.0f) mag = 0.0f;
    return axis * mag;
}

// Support re-center: where the pelvis WANTS to be horizontally — over the midpoint
// of the feet (the Gang Beasts spring-ball, S4 §1.4, re-expressed as a target, not a
// hidden body). The locomotion layer walks the pelvis toward this point while
// getting up; the distance is the "how far from standing" measure.
inline Vec3 getUpSupportTarget(const Vec3& footL, const Vec3& footR) {
    return (footL + footR) * 0.5f;
}

// ── STRUGGLE WOBBLE (the LIFTPHYS sine struggle, as a pose layer) ────────────────────
// The sine-wave struggle lift (the physics the upgrade team is restoring — see PR
// #131, the regression investigation) shakes the LIFTED body sideways as the lifter
// fights the load. This is the same wobble as a pose-space layer, so the web/UE side
// can show it even where the native lift sim isn't driving: the wobble's frequency
// RISES as the lifter's stamina falls (a fresh lifter holds steady, a gassed one
// shakes fast and small), and its amplitude grows with the load fraction.
inline float struggleWobble(float phase, float stam01, float loadFrac) {
    float st = stam01 < 0.0f ? 0.0f : (stam01 > 1.0f ? 1.0f : stam01);
    float lf = loadFrac < 0.0f ? 0.0f : (loadFrac > 1.0f ? 1.0f : loadFrac);
    // 2 Hz fresh -> 7 Hz gassed; amplitude 1 cm light -> 6 cm at full load
    float freq = 2.0f + 5.0f * (1.0f - st);
    float amp = 0.01f + 0.05f * lf;
    return amp * std::sin(phase * freq * 6.2831853f);
}

// Apply the wobble as a lateral chest offset on a pose (call per frame with the
// running phase = elapsed lift time). `side` is the lifter's lateral axis.
inline void applyStruggleWobble(Pose& p, float phase, float stam01, float loadFrac,
                                const Vec3& side) {
    float w = struggleWobble(phase, stam01, loadFrac);
    p.rootPos = p.rootPos + side * w;
    // the chest leans INTO the wobble slightly (the body counter-balances)
    p.local[J_CHEST] = p.local[J_CHEST] *
        Quat::fromAxisAngle(Vec3(0, 0, 1), w * 0.8f);
}

} // namespace bannon
