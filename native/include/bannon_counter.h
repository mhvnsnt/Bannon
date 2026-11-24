#pragma once
// BANNON_COUNTER — the counter formula, ported exactly (S5, from S2 §9).
//
// SOURCE: Casual Pro Wrestling's official manual, Countering Moves page — "as per
// version 0.14.20". The developer PUBLISHED the full formula; this header reimplements
// it with Bannon's own code (the teardown method: a published formula, reimplemented).
// S2 §9 is the teardown; this header is the wire-up. Every constant below is CPW's,
// except where marked BANNON TUNING.
//
// HOW COUNTERING WORKS: press Block as close as possible to a SWEET SPOT during the
// opponent's move. Sweet spots are move-specific (e.g. right after going into a
// standing headscissors for a powerbomb, or at the peak after being lifted). The
// system also applies to grapples being initiated. Two tests, in order:
//   1. ENERGY TEST — counters cost Energy; the amount depends on the counter spot of
//      the move, and on the weight difference between the wrestlers. Too little
//      Energy = automatic fail.
//   2. SUCCESS TEST — the formula below. Bounds: minimum 2% (everything wrong),
//      maximum 75% (everything perfect). The game rolls uniform [0,1); success if
//      roll < P(Success). The roll is the caller's (no RNG in the laws — the UE side
//      draws it, the AI draws its timing error from N(0, 0.2 s)).
//
//   P(Success) = 2/100 + 73/100 x P(Timing) x P(Mashing) x P(Skill) x P(Momentum)
//                x P(Dizzy) x P(AI)
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── the six biases (S2 §9.2) ────────────────────────────────────────────────────────
// P(Timing) = e^(-32 t^2), t = seconds between press and sweet spot. Perfect press
// (t=0) -> 1. Effective sigma ~0.125 s: at t=0.125 the bias is already 0.607.
inline float counterTimingBias(float tSec) {
    float t = tSec < 0.0f ? -tSec : tSec;
    return std::exp(-32.0f * t * t);
}

// P(Mashing) = (9/10)^(m-1), m = presses within 1/4 s of the last press. Mashing is
// PENALIZED; waiting >= 1/4 s between presses resets m to 1.
constexpr float COUNTER_MASH_WINDOW_SEC = 0.25f;
inline float counterMashBias(int pressesWithinWindow) {
    int m = pressesWithinWindow < 1 ? 1 : pressesWithinWindow;
    return std::pow(0.9f, (float)(m - 1));
}

// P(Skill) = 3/4 + 1/4 * S, S in [0,1] = your Skill (use effectiveSkill from
// bannon_condition.h — high momentum raises it).
inline float counterSkillBias(float skill01) {
    float s = skill01 < 0.0f ? 0.0f : (skill01 > 1.0f ? 1.0f : skill01);
    return 0.75f + 0.25f * s;
}

// P(Momentum) = 1/2 + 1/2 * min(M_you / (M_opp + 1/8), 1). No opponent -> M_opp = 1/2.
// Momenta here are CPW's 0..1-ish momentum magnitudes (use momentum01 from
// bannon_condition.h — Bannon's -1..+1 momentum normalized).
inline float counterMomentumBias(float myMomentum01, float oppMomentum01) {
    float r = myMomentum01 / (oppMomentum01 + 0.125f);
    if (r > 1.0f) r = 1.0f;
    return 0.5f + 0.5f * r;
}

// P(Dizzy) = 3/4 if dizzy, else 1 (see bannon_condition.h dizzyCounterMultiplier).
// P(AI) = 1 for humans; the AI "Counters" slider value for AI.
inline float counterDizzyBias(bool dizzy) { return dizzy ? 0.75f : 1.0f; }

// ── the formula ──────────────────────────────────────────────────────────────────────
struct CounterInputs {
    float timingErrorSec = 0.0f;   // |press - sweet spot|, seconds
    int   pressesWithinWindow = 1; // m: presses within 1/4 s of the last press
    float skill01 = 0.5f;          // effective skill (momentum-adjusted)
    float myMomentum01 = 0.5f;     // normalized momentum, 0..1 (0.5 = neutral)
    float oppMomentum01 = 0.5f;    // opponent's, same scale (0.5 when no opponent)
    bool  dizzy = false;
    float aiBias = 1.0f;           // 1 for humans; the AI Counters slider for AI
};

inline float counterSuccessChance(const CounterInputs& in) {
    float p = 0.02f + 0.73f
        * counterTimingBias(in.timingErrorSec)
        * counterMashBias(in.pressesWithinWindow)
        * counterSkillBias(in.skill01)
        * counterMomentumBias(in.myMomentum01, in.oppMomentum01)
        * counterDizzyBias(in.dizzy)
        * in.aiBias;
    // The formula's own bounds: 2% floor, 75% ceiling (the biases can only shrink
    // the 0.73 term, and the AI bias can only shrink it further — the clamp is a
    // guard, not a behaviour change).
    if (p < 0.02f) p = 0.02f;
    if (p > 0.75f) p = 0.75f;
    return p;
}

// The roll: success if roll < P(Success). The caller draws the uniform roll.
inline bool counterRollSucceeds(float chance01, float roll01) {
    return roll01 < chance01;
}

// ── the energy test (S2 §9.2) ────────────────────────────────────────────────────────
// Counters cost Energy; the amount depends on the counter spot of the move, and some
// counters require more or less Energy depending on the weight difference between the
// wrestlers. The weight scaling is BANNON TUNING (CPW states the dependence, not the
// curve): countering a man twice your weight costs twice the base; countering a man
// half your weight costs half. Too little Energy = automatic fail (before the roll).
inline float counterEnergyCost(float baseCost01, float myMassKg, float oppMassKg) {
    float ratio = oppMassKg / (myMassKg < 1.0f ? 1.0f : myMassKg);
    if (ratio < 0.5f) ratio = 0.5f;
    if (ratio > 2.0f) ratio = 2.0f;
    return baseCost01 * ratio;
}

inline bool counterEnergyTest(float energy01, float cost01) {
    return energy01 >= cost01;
}

// ── per-move counter windows (S2 §9.3) ───────────────────────────────────────────────
// Sweet spots live in the move data: a time offset within the move timeline + the
// energy cost of that spot. A move may have several (the powerbomb has one at the
// headscissors entry and one at the lift peak). Irish Whip from a lock-up has a 10%
// higher counter chance (0.14.18) — applied as a +0.10 additive bonus to the chance,
// capped at the 75% ceiling.
struct CounterWindow {
    float sweetSpotSec = 0.0f;   // offset into the move timeline
    float energyCost01 = 0.10f;  // base energy cost of this spot (0..1 tank)
};

constexpr float COUNTER_IRISH_WHIP_LOCKUP_BONUS = 0.10f;

inline float counterChanceWithWhipBonus(float chance01, bool irishWhipFromLockup) {
    if (!irishWhipFromLockup) return chance01;
    float c = chance01 + COUNTER_IRISH_WHIP_LOCKUP_BONUS;
    return c > 0.75f ? 0.75f : c;
}

// ── AI counters (S2 §9.2 + §14) ─────────────────────────────────────────────────────
// AI timing error is drawn from N(0, 0.2 s) at every counter opportunity (the UE/AI
// side draws it — the law takes the drawn error as an input). P(AI) is the AI
// "Counters" slider value (1.0 = Normal mode).
constexpr float COUNTER_AI_TIMING_SIGMA_SEC = 0.2f;

// ── chain wrestling (S2 §8.3) ────────────────────────────────────────────────────────
// From a lock-up, A + direction starts chain wrestling. 0.19.0 replaced mashing with
// a TIMED BUTTON-PRESS minigame: press a button when the cursor is in the "good" area.
// Whoever beats it first advances or counters the hold. The difficulty (width of the
// "good" area) is determined by the wrestler's condition and skill attribute. The
// window width here is BANNON TUNING (CPW states the inputs, not the curve): a fresh,
// skilled wrestler gets a wide window, a wrecked novice gets a sliver. The window is
// a fraction of the cursor's sweep (0..1).
inline float chainWindowWidth(float condition01, float skill01) {
    float w = 0.15f + 0.45f * condition01 + 0.25f * skill01;
    if (w < 0.10f) w = 0.10f;   // never impossible
    if (w > 0.85f) w = 0.85f;   // never free
    return w;
}

} // namespace bannon
