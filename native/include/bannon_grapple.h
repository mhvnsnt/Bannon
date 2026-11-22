#pragma once
// BANNON native grappling — real physics limb-lock. The defender's locked joint is kinematically driven
// to the attacker's grip point (weight transfers into the hold), grip tension drains over time and with
// the defender's mashing, leverage swings on the stamina differential, and the hold breaks on tension-out
// or a leverage reversal. This is the Masson/2K-style active grapple: no canned animation, pure state.
#include "bannon_rig.h"
#include "bannon_solvers.h"
#include <cmath>
#include <algorithm>

namespace bannon {

struct Grapple {
    int   attackerJoint = J_HAR;   // attacker's controlling hand
    int   defenderJoint = J_HAL;   // locked joint on the defender
    float gripTension   = 100.0f;
    float leverage      = 0.0f;    // + = attacker winning, - = defender reversing
    bool  active        = false;
};

struct GrappleSolver {
    Grapple g;
    float escapeThreshold = 85.0f;

    void engage(int atkJoint, int defJoint) {
        g.attackerJoint = atkJoint; g.defenderJoint = defJoint;
        g.gripTension = 100.0f; g.leverage = 0.0f; g.active = true;
    }

    // one fixed step. Returns true while the hold persists.
    // atkStam/defStam 0..1, mashRate 0..1 (defender's escape input this step).
    bool step(Ragdoll& atk, Ragdoll& def, float atkStam, float defStam, float mashRate) {
        if (!g.active) return false;

        // kinematic lock: defender's locked joint is driven onto the attacker's grip point (weight into the hold)
        def.joints[g.defenderJoint].target = atk.jointPos(g.attackerJoint);
        def.joints[g.defenderJoint].blend  = 1.0f;

        // leverage tracks the stamina differential; tension drains over time and with mashing
        g.leverage    += (atkStam - defStam) * 6.0f * FIXED_DT;
        g.gripTension -= (2.5f + mashRate * 35.0f) * FIXED_DT;
        // attacker spends stamina holding; defender loses poise while controlled
        atk.state.stamina = std::max(0.0f, atk.state.stamina - 8.0f * FIXED_DT);
        def.state.poise   = std::max(0.0f, def.state.poise   - 3.0f * FIXED_DT);

        if (g.gripTension <= 0.0f || g.leverage < -escapeThreshold) {
            g.active = false;
            def.joints[g.defenderJoint].blend = 0.6f;   // released — limb springs back
            return false;
        }
        return true;
    }

    bool broken() const { return !g.active; }
};

// ── STRUGGLE LIFT / BOTCHED LIFT — the hoist and the balance of a lift, as physics ──────────────────
// Mirrored 1:1 by window.BANNON_LIFTPHYS.model.step in BANNON_v150.html.
//  HOIST: progress h (0 = feet on the mat, 1 = at the hold) rises at hillLiftRate(load/available).
//         It never plays faster than authored; a heavy or resisted load grinds slowly; an overloaded
//         one sinks back down.
//  BALANCE: the lifter+load combined centre of mass is an inverted pendulum (one per axis, fore/aft
//         and side to side). The lifter's correction is a PD law on the lean (SIMBICON-style balance
//         feedback, Yin et al. 2007) whose output is the centre-of-pressure offset, so it is SATURATED
//         by the feet: half a foot fore/aft, half the stance sideways. Spare strength decides how much of
//         that range he can actually use. The held man's resistance pushes on it. Leaving the support
//         polygon is a crash (CoM over support, Hof 2005 / Euphoria's balance-abort).
//  The teeter is this pendulum's motion, not a canned wobble; a botch is this model failing.
enum LiftOutcome { LIFT_HOISTING = 0, LIFT_CLEAN, LIFT_STRUGGLE, LIFT_DROPPED, LIFT_COLLAPSE, LIFT_CRASH, LIFT_STALL };

constexpr float LIFT_G = 9.81f;
constexpr float LIFT_FOOT_HALF = 0.13f, LIFT_STANCE_HALF = 0.17f;   // m — support polygon half-extents
constexpr float LIFT_KP = 2.2f, LIFT_KD = 1.4f;                       // normalised PD gains (Kp > 1 to stand)

struct LiftInputs {
    float massA = 95.f, massV = 95.f;   // kg
    float strengthRatio = 1.0f;         // lifterMass*(0.55+0.9*str)/targetMass
    float stam01 = 1.0f;                // lifter stamina fraction (live)
    float resist01 = 0.0f;              // liftResistance() of the held man (live)
    float liftDur = 0.7f;               // authored hoist duration (s)
};

struct LiftSim {
    float h = 0.f, th = 0.f, thd = 0.f, ph = 0.f, phd = 0.f, t = 0.f;
    float peakH = 0.f, overT = 0.f, L = 0.f, maxL = 0.f, teeter = 0.f, maxTeeter = 0.f, hc = 1.f;
    bool  reached = false;
    int   outcome = LIFT_HOISTING;
    bool  failed() const { return outcome >= LIFT_DROPPED; }
};

inline bool liftStep(LiftSim& s, LiftFatigue& m, const LiftInputs& in, float dt) {
    if (s.failed()) return false;
    s.t += dt;
    const float TL = liftTargetLoad(in.strengthRatio, in.stam01, in.resist01);
    const float avail = liftAvailable(m) < 0.02f ? 0.02f : liftAvailable(m);
    s.L = TL / avail; if (s.L > s.maxL) s.maxL = s.L;
    fatigueStep(m, s.h < 1.0f ? TL * 1.15f : TL, dt);              // hoisting costs more than holding
    const float rate = hillLiftRate(s.L);
    const float T = in.liftDur < 0.2f ? 0.2f : in.liftDur;
    if (s.h < 1.0f || rate < 0.0f) s.h = liftClamp(s.h + rate * dt / T, 0.0f, 1.0f);
    if (s.h > s.peakH) s.peakH = s.h;
    // balance: combined CoM height rises with the load
    const float M = in.massA + in.massV;
    s.hc = (in.massA * 0.95f + in.massV * (1.05f + 0.85f * s.h)) / M;
    const float w0sq = LIFT_G / s.hc, w0 = std::sqrt(w0sq);
    const float ths = LIFT_FOOT_HALF / s.hc, phs = LIFT_STANCE_HALF / s.hc;
    const float spare = liftClamp((1.0f - s.L) / 0.4f, 0.35f, 1.0f);
    const float share = in.massV / M;
    const float legs = liftClamp(s.h / 0.3f, 0.0f, 1.0f);           // his feet are still on the mat below h=0.3
    const float A = ths * (0.10f + 0.85f * liftClamp(in.resist01, 0.f, 1.f)) * share * 2.0f * legs;
    const float t = s.t;
    const float dth = A * (std::sin(2.3f * t) + 0.6f * std::sin(3.7f * t + 1.1f) + 0.3f * std::sin(6.1f * t + 2.3f)) / 1.9f;
    const float dph = A * 0.8f * (std::sin(1.7f * t + 0.4f) + 0.5f * std::sin(4.3f * t + 2.0f)) / 1.5f;
    float u = liftClamp(LIFT_KP * s.th + LIFT_KD * s.thd / w0, -ths * spare, ths * spare);
    s.thd += w0sq * (s.th - u + dth) * dt; s.th += s.thd * dt;
    float v = liftClamp(LIFT_KP * s.ph + LIFT_KD * s.phd / w0, -phs * spare, phs * spare);
    s.phd += w0sq * (s.ph - v + dph) * dt; s.ph += s.phd * dt;
    s.teeter = std::max(std::fabs(s.th) / ths, std::fabs(s.ph) / phs);
    if (s.teeter > s.maxTeeter) s.maxTeeter = s.teeter;
    // outcomes — every one is the model failing, never a dice roll
    if (s.L >= 1.0f) s.overT += dt; else s.overT = std::max(0.0f, s.overT - 2.0f * dt);
    if (s.teeter > 1.0f)                                  { s.outcome = LIFT_CRASH;    return false; }
    if (s.h >= 0.5f && (s.L >= 1.25f || s.overT > 0.6f))  { s.outcome = LIFT_COLLAPSE; return false; }
    if (s.peakH > 0.3f && s.h < 0.12f)                    { s.outcome = LIFT_DROPPED;  return false; }
    if (s.peakH <= 0.3f && s.overT > 1.5f)                { s.outcome = LIFT_STALL;    return false; }
    if (!s.reached && s.h >= 1.0f) {
        s.reached = true;
        s.outcome = (s.maxL > LIFT_L_REF + 0.05f || s.maxTeeter > 0.35f) ? LIFT_STRUGGLE : LIFT_CLEAN;
    }
    return true;
}

// ── ROPE TANGLE + ROPE-BREAK ESCAPE (P6) ─────────────────────────────────────────────────────────
// Running INTO the ropes slow (or gassed) doesn't rebound — you flop in and tangle. The tangle
// threshold rises as stamina falls: a fresh wrestler bounces off anything above a walk, a gassed
// one tangles at a jog. The escape reuses the cornerEscapeStep shape (bannon_turnbuckle.h): mash
// AND stamina set the rate, but the rope wrap adds distance — a deep tangle needs more progress.
inline bool ropeTangles(float approachVel, float stam01) {
    float stam = stam01 < 0.f ? 0.f : (stam01 > 1.f ? 1.f : stam01);
    float threshold = 1.0f + (1.0f - stam) * 1.5f;   // fresh 1.0 m/s, gassed 2.5 m/s
    return approachVel < threshold;
}
inline bool ropeEscapeStep(float& progress, float mash01, float stam01, float dt, float wrapDepth01 = 0.5f) {
    float mash = mash01 < 0.0f ? 0.0f : (mash01 > 1.0f ? 1.0f : mash01);
    float stam = stam01 < 0.0f ? 0.0f : (stam01 > 1.0f ? 1.0f : stam01);
    float wrap = wrapDepth01 < 0.0f ? 0.0f : (wrapDepth01 > 1.0f ? 1.0f : wrapDepth01);
    float rate = (0.25f + mash * 1.2f) * (0.4f + 0.6f * stam);   // same shape as cornerEscapeStep
    progress += rate * dt;
    return progress >= 1.0f + wrap;                               // deeper wrap = more to work through
}

} // namespace bannon
