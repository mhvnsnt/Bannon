#pragma once
// BANNON_STATESWITCH — the animation<->ragdoll state switch + the torque-authority dial
// (S5, from S2 §2, S4 §4.4/§12, S3 §4.6/§4.7).
//
// SOURCES: Casual Pro Wrestling (S2 §2 — animation while conscious, ragdoll when
// incapacitated, blend back; explicitly NOT active ragdoll), Gang Beasts (S4 §4.4 —
// zero joint motors, torque authority is the stiffness dial; §12 — recovery is
// re-applied pose torques with ramping authority, no get-up animation), Human Fall
// Flat (S3 §4.6 — grabbed-body tonus; §4.7 — tonus/lift recovery ramps).
//
// THIS HEADER IS THE RECONCILIATION. The three source games disagree about what a
// wrestler IS, and Bannon takes one model from each — in the layer where it belongs:
//   - MOVE EXECUTION is CPW's STATE SWITCH. The wrestler is ANIMATED (conscious) or
//     RAGDOLL (incapacitated), with a blend transition between them. The resolver
//     decides the transition (a move lands -> the victim ragdolls; recovery is
//     stat-driven; the blend back is smooth). Bannon's moves are animation-driven
//     with physics on top (M5's seam) — the state switch is what lets precise move
//     execution and ragdoll chaos coexist in one body.
//   - The animated state's POSE comes from GB's TORQUE-ALIGNMENT model: pose targets
//     + torque alignment on the ragdoll, zero joint motors. Bannon's PD controllers
//     (bannon_ragdoll.h PDJoint, kp 900 / kd 60) ARE the torque aligners — the
//     `blend` on each joint IS the torque-authority dial. Full authority during posed
//     move phases, near-zero during sells and KO (pure ragdoll), ramping during
//     recovery. Floppy vs stiff is a dial on torque authority, not joint stiffness.
//   - GRAB / CLIMB / LOOSE PLAY is HFF's FORCE LAYER (bannon_grab.h), executed
//     UNDER Bannon's BANNON_LIFTPHYS decision layer — HFF has no stamina/strength
//     gating, and Bannon's is the decision layer HFF never had. The state switch
//     still governs: a grabbed wrestler is ANIMATED-with-reduced-tonus (S3 §4.6),
//     not ragdoll — the tonus drop is the grabbed-body rule below.
// One model, three layers, no competing architectures. The full write-up is in
// docs/physics/S5_PHYSICS_DESIGN.md §2.
#include "bannon_core.h"
#include "bannon_ragdoll.h"
#include "bannon_condition.h"
#include "bannon_ko.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── the states (S2 §2) ───────────────────────────────────────────────────────────────
enum BodyState {
    BODY_ANIMATED = 0,   // conscious — animation-driven, full torque authority
    BODY_SELLING,        // conscious but reeling — hit reaction, reduced authority
    BODY_RAGDOLL,        // incapacitated — full ragdoll, zero authority
    BODY_RECOVERING      // coming back — authority ramping, wobbly
};

// Torque authority per state (S4 §4.4/W4 — the floppy dial). This multiplies the PD
// gains (kp/kd) — it IS PDJoint::blend's target value. 1.0 = fully motored to
// animation, 0.0 = fully limp. The SELLING state's authority comes from the impact
// curve (motorBlendAfterImpact) — a light tap barely loosens the body, a finisher
// drops it near-limp — so the state and the blend agree by construction.
inline float torqueAuthorityForState(BodyState s, float impactDamage = 0.0f) {
    switch (s) {
        case BODY_ANIMATED:   return 1.0f;
        case BODY_SELLING:    return motorBlendAfterImpact(impactDamage);
        case BODY_RAGDOLL:    return 0.0f;   // GB Unconscious: zero forces, pure ragdoll
        case BODY_RECOVERING: return 0.5f;   // midpoint — the ramp below shapes it over time
        default:              return 1.0f;
    }
}

// ── the state machine ────────────────────────────────────────────────────────────────
// Transitions (S2 §2): a wrestler ragdolls when incapacitated — "always after a
// wrestling maneuver such as a suplex"; heavy strikes stagger (catch or ragdoll);
// recovery is stat-driven and ends with a smooth blend back to animation. Selling
// animations are LAYERED on top of the ragdoll while it is simulated (a procedural
// flinch toward a sell pose — see sellingFlinch below), and there is no fixed
// ground-lay animation: a downed wrestler's pose is whatever the physics produced.
struct BodyStateMachine {
    BodyState state = BODY_ANIMATED;
    float stateTimeSec = 0.0f;     // time in the current state
    float recoveryTotalSec = 0.0f; // how long this recovery takes (stat-driven)
    float lastImpactDamage = 0.0f;

    // Recovery time from Condition (S2 §2: "How long this takes depends on their
    // Stats"). BANNON TUNING curve: a fresh wrestler is back in 1.5 s, a wrecked one
    // takes 6 s. The KO down-time (bannon_ko.h, 3–6 s) is the extreme end — a KO'd
    // wrestler's recovery runs AFTER the KO timer, not instead of it.
    static float recoveryTimeFor(float condition01) {
        float c = condition01 < 0.0f ? 0.0f : (condition01 > 1.0f ? 1.0f : condition01);
        return 6.0f - 4.5f * c;
    }

    // A move landed on this wrestler: the victim ragdolls (S2 §2 — always after a
    // maneuver). The impact damage sets the selling depth on the way down.
    void onMoveLanded(float impactDamage) {
        lastImpactDamage = impactDamage;
        state = BODY_RAGDOLL;
        stateTimeSec = 0.0f;
    }
    // A heavy strike: stagger — the wrestler catches themselves (SELLING) or ragdolls.
    // The caller decides which by the strike's weight; this is the stagger entry.
    void onHeavyStrike(float impactDamage, bool ragdolls) {
        lastImpactDamage = impactDamage;
        state = ragdolls ? BODY_RAGDOLL : BODY_SELLING;
        stateTimeSec = 0.0f;
    }
    // A KO (either trigger in bannon_ko.h) drops the body to full ragdoll.
    void onKnockOut() { state = BODY_RAGDOLL; stateTimeSec = 0.0f; }

    // One tick. In RAGDOLL, the recovery clock runs once the down-time is served (the
    // caller passes downTimeServed — the KO timer or the move's down duration); in
    // RECOVERING, the authority ramps 0 -> 1 over the recovery time (GB §12: no get-up
    // animation — the struggle IS the recovery, and the wobble is the feature).
    // Returns the current torque authority (0..1) for the PD drives.
    float tick(float dt, float condition01, bool downTimeServed) {
        stateTimeSec += dt;
        switch (state) {
            case BODY_ANIMATED: return 1.0f;
            case BODY_SELLING: {
                // A sell decays back to animated over ~1 s (the flinch passes).
                if (stateTimeSec > 1.0f) { state = BODY_ANIMATED; stateTimeSec = 0.0f; }
                return motorBlendAfterImpact(lastImpactDamage);
            }
            case BODY_RAGDOLL: {
                if (downTimeServed) {
                    state = BODY_RECOVERING;
                    stateTimeSec = 0.0f;
                    recoveryTotalSec = recoveryTimeFor(condition01);
                }
                return 0.0f;
            }
            case BODY_RECOVERING: {
                // Ramping authority, shaped by the HFF tonus ramp (1 s) inside the
                // longer recovery: the body finds its feet fast, then steadies slow.
                float t = recoveryTotalSec > 0.0f ? stateTimeSec / recoveryTotalSec : 1.0f;
                if (t >= 1.0f) { state = BODY_ANIMATED; stateTimeSec = 0.0f; return 1.0f; }
                float tonus = koTonusRamp(stateTimeSec);   // 0 -> 1 over the first second
                return t * 0.5f + tonus * 0.5f * t;        // wobbly start, firm finish
            }
            default: return 1.0f;
        }
    }
    bool isRagdoll() const { return state == BODY_RAGDOLL; }
    bool isConscious() const { return state == BODY_ANIMATED || state == BODY_SELLING; }
};

// ── selling overlay (S2 §2) ──────────────────────────────────────────────────────────
// When a ragdoll takes damage, a procedural flinch/sell is added on top of the
// simulated ragdoll — a joint-motor impulse toward a sell pose — rather than a canned
// animation, so the physics stays continuous. The flinch strength scales with the
// damage (a light tap is a twitch, a chair shot is a full-body jerk) and decays fast.
inline float sellingFlinchStrength(float damageImpact) {
    float s = damageImpact / 6.0f;   // the reference hit (damage 6) is a full flinch
    return s > 1.0f ? 1.0f : s;
}

// ── grabbed-body tonus (S3 §4.6, W8) ────────────────────────────────────────────────
// A grabbed wrestler's muscle tonus DROPS, scaled by the victim's stamina/poise: a
// fresh victim fights the carry (high tonus, high resistance — the inverse of this
// drop is the `resist` term in BANNON_LIFTPHYS); a gassed victim goes limp in the
// hold. A falling grabbed body holds its carried pose instead of flailing (HFF's
// "grabbed = Idle torso" trick). The 0.2 floor keeps a minimum of shape — a body
// with zero tonus clips through the carrier.
inline float grabbedTonusFactor(float victimStam01, float victimPoise01) {
    float f = 0.5f * victimStam01 + 0.5f * victimPoise01;
    return 0.2f + 0.8f * (f < 0.0f ? 0.0f : (f > 1.0f ? 1.0f : f));
}

// ── fall-height ragdoll threshold (S2 §3.5) ─────────────────────────────────────────
// "Wrestlers now ragdoll when falling down a certain height" (0.19.0). CPW's value is
// in the unrecovered files; S2 suggests ~1.5–2 m. Bannon takes 1.5 m as the starting
// tune — a fall from the apron (~1 m) does not ragdoll you, a fall off the top rope
// or a scaffold does.
constexpr float FALL_RAGDOLL_HEIGHT_M = 1.5f;
inline bool fallHeightRagdolls(float fallHeightM) {
    return fallHeightM >= FALL_RAGDOLL_HEIGHT_M;
}

// ── ragdoll-as-weapon gate (S2 §3.5, §6) ────────────────────────────────────────────
// A ragdoll body only counts as a weapon above BOTH a velocity floor and an impulse
// floor — this prevents heavy bodies resting on someone from registering constant
// hits. The velocity floor is 1.0 m/s (the same floor as velocity damage, S4 §9 —
// two sources agree). The impulse floor is BANNON TUNING (CPW's value is in the
// unrecovered files): 50 kg*m/s — a 100 kg body at 0.5 m/s does not count, at 1 m/s
// it does (100 kg*m/s).
constexpr float RAGDOLL_WEAPON_MIN_VEL_MS = 1.0f;
constexpr float RAGDOLL_WEAPON_MIN_IMPULSE_KGMS = 50.0f;

inline bool ragdollBodyIsWeapon(float bodyVelMs, float bodyMassKg) {
    return bodyVelMs >= RAGDOLL_WEAPON_MIN_VEL_MS
        && bodyVelMs * bodyMassKg >= RAGDOLL_WEAPON_MIN_IMPULSE_KGMS;
}

// ── ragdoll steering + roll-out (S2 §7, §8.4) ───────────────────────────────────────
// Ragdoll steering: the player can slightly steer a ragdolling wrestler with the Left
// Stick — a small force on the upper body, enough to somewhat control the direction
// of the fall. Cheap to build, big feel win, keeps the player engaged while down.
// The force is BANNON TUNING (CPW states the mechanic, not the magnitude).
constexpr float RAGDOLL_STEER_FORCE_N = 30.0f;

// Roll-out: while grounded/ragdolling, hold Block + a direction to roll to sitting
// (from prone) or all-fours (from supine). Success chance depends on how long the
// wrestler has been lying; FULLY RESTED = GUARANTEED. One check per attempt
// (re-attempt by returning the stick to neutral first — CPW's 0.15.2 fix stopped
// per-frame re-rolls inflating the chance). Requires Energy; unavailable when fully
// fatigued. The rest-time curve is BANNON TUNING.
inline float rollOutChance(float lyingTimeSec, float energy01) {
    if (energy01 <= 0.0f) return 0.0f;   // fully fatigued: no roll-out
    float c = lyingTimeSec / 4.0f;       // 4 s lying down = fully rested = guaranteed
    return c > 1.0f ? 1.0f : c;
}

} // namespace bannon
