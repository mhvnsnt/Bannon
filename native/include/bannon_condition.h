#pragma once
// BANNON_CONDITION — the 3-stat model + the Condition coefficient (S5, from S2 §4).
//
// SOURCE: Casual Pro Wrestling's official manual (Attributes & Stats page) — the
// developer's own published mechanics doc. S2 §4 is the teardown; this header is the
// wire-up. Where CPW's manual states a rule but no number (the Condition weights per
// scenario, the Energy-gate thresholds, the Momentum deltas), the numbers here are
// BANNON TUNING, marked as such — CPW's exact values live in the unrecovered game
// files (S2 §19) and are replaced by playtest, not by guessing silently.
//
// THE MODEL: three in-match stats feed ONE coefficient, Condition, that every roll
// in the game reads (move speed, fall-over chance, counter chance, botch chance,
// kickout presses). High momentum can alleviate low health or tiredness — that is
// the whole point of the coefficient: a hot wrestler on empty still fights.
//
//   Health   — starts full (scaled by Toughness), NEVER replenishes, only goes down.
//              By itself affects little; it is a factor in Condition. Higher Health
//              = faster Energy regen and less Energy lost when receiving damage.
//   Energy   — starts full (scaled by Stamina), spent on almost everything actively
//              done. Regenerates slowly when idle; the rate depends on Health and
//              Momentum. Bannon's Energy IS its Stamina (MAX_STAMINA 440) — this
//              header works in 0..1 fractions so both sides agree.
//   Momentum — starts neutral, rises on strikes/moves/taunts/counters, falls by the
//              same amount for the opponent (zero-sum-ish), decays back toward
//              neutral over time. Charisma governs how fast it fills/drains. High
//              momentum raises effective Skill (lower botch chance).
//
// BANNON MAPPING: Health = HP/MAX_HP, Energy = Stamina/MAX_STAMINA, Momentum is a
// new per-fighter value in [-1, +1] (0 = neutral) owned by the UE fighter state.
// The existing stamina regen (RegenStamina: idle 30/s, active 12/s) is KEPT — this
// header supplies the CPW multiplier that shapes it (health/momentum/resting), so
// the 30/12 numbers become the base rate, not the whole story.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── the three stats ──────────────────────────────────────────────────────────────────
struct FighterStats {
    float health01 = 1.0f;    // HP fraction — never regenerates within a match
    float energy01 = 1.0f;    // Stamina fraction
    float momentum = 0.0f;    // -1..+1, 0 = neutral
};

// Momentum as a 0..1 Condition input (0.5 = neutral).
inline float momentum01(float momentum) {
    float m = momentum < -1.0f ? -1.0f : (momentum > 1.0f ? 1.0f : momentum);
    return (m + 1.0f) * 0.5f;
}

// ── Condition — the combined coefficient (S2 §4.4) ──────────────────────────────────
// "How strongly Health, Energy and Momentum are weighed depends on the scenario."
// The weights below are BANNON TUNING (CPW's per-scenario weights are in the
// unrecovered files): counters lean on Energy (a tired man cannot reverse), botches
// lean on Health+Energy (a hurt, tired man fumbles), kickouts lean on Health (the
// body decides), move speed leans on Energy, fall-over leans on all three evenly.
enum ConditionScenario { COND_COUNTER = 0, COND_BOTCH, COND_KICKOUT, COND_MOVE_SPEED, COND_FALL_OVER };

struct ConditionWeights { float wHealth, wEnergy, wMomentum; };

inline ConditionWeights conditionWeights(ConditionScenario s) {
    switch (s) {
        case COND_COUNTER:    return ConditionWeights{0.25f, 0.50f, 0.25f};
        case COND_BOTCH:      return ConditionWeights{0.35f, 0.45f, 0.20f};
        case COND_KICKOUT:    return ConditionWeights{0.45f, 0.35f, 0.20f};
        case COND_MOVE_SPEED: return ConditionWeights{0.15f, 0.65f, 0.20f};
        case COND_FALL_OVER:  return ConditionWeights{0.34f, 0.33f, 0.33f};
        default:              return ConditionWeights{0.34f, 0.33f, 0.33f};
    }
}

inline float condition(const FighterStats& s, ConditionScenario scenario) {
    ConditionWeights w = conditionWeights(scenario);
    float c = w.wHealth * s.health01 + w.wEnergy * s.energy01 + w.wMomentum * momentum01(s.momentum);
    return c < 0.0f ? 0.0f : (c > 1.0f ? 1.0f : c);
}

// ── Momentum events + decay (S2 §4.3) ────────────────────────────────────────────────
// Deltas are BANNON TUNING (CPW states the directions, not the numbers): a strike
// is worth less than a full move, a counter is worth the most single event, a botch
// costs more than any gain. The opponent loses the same amount (zero-sum-ish) —
// the caller applies the mirror; this function returns the attacker's delta.
enum MomentumEvent { MOM_STRIKE = 0, MOM_MOVE, MOM_TAUNT, MOM_COUNTER, MOM_BOTCH };

inline float momentumDelta(MomentumEvent e, float charisma01) {
    // Charisma governs how fast momentum fills AND drains (S2 §4.1): 0.5x..1.5x.
    float c = 0.5f + charisma01;
    switch (e) {
        case MOM_STRIKE:  return  0.06f * c;
        case MOM_MOVE:    return  0.10f * c;
        case MOM_TAUNT:   return  0.08f * c;
        case MOM_COUNTER: return  0.12f * c;
        case MOM_BOTCH:   return -0.15f * c;
        default:          return  0.0f;
    }
}

// Decay back toward neutral over time (S2 §4.3). 0.02/s at average Charisma — a
// full meter bleeds out in ~50 s of dead air, so momentum is earned, not banked.
inline float momentumDecay(float momentum, float dt, float charisma01) {
    float rate = 0.02f * (0.5f + charisma01);
    float m = momentum;
    if (m > 0.0f) m = std::max(0.0f, m - rate * dt);
    else          m = std::min(0.0f, m + rate * dt);
    return m;
}

// High momentum raises effective Skill (S2 §4.3) — the botch/counter input.
inline float effectiveSkill(float skill01, float momentum) {
    return std::max(0.0f, std::min(1.0f, skill01 + momentum * 0.10f));
}

// ── Energy regen shaping (S2 §4.3) ───────────────────────────────────────────────────
// Multiplier on the base regen rate (Bannon's RegenStamina 12/s active, 30/s idle).
// Higher Health = faster regen; higher Momentum = faster regen; standing still /
// walking / sitting / crouching for 3+ seconds boosts it; ragdolling boosts it
// (0.16.1). The 30/12 idle/active split in RegenStamina is the base — this shapes it.
inline float energyRegenMultiplier(float health01, float momentum, bool resting3s, bool ragdolling) {
    float m = (0.5f + 0.5f * health01) * (0.75f + 0.5f * momentum01(momentum));
    if (resting3s)  m *= 1.5f;
    if (ragdolling) m *= 1.5f;
    return m;
}

// A fraction of incoming damage (determined by Health) is also applied to Energy
// (S2 §4.5, 0.14.10). Lower Health = more of the hit eats the tank.
inline float energyDamageFromHit(float damageImpact, float health01) {
    return damageImpact * (0.10f + 0.30f * (1.0f - health01));
}

// ── Energy gates (S2 §4.5) ──────────────────────────────────────────────────────────
// Things that stop working when tired. Thresholds are BANNON TUNING (CPW states the
// gates, not the numbers): dodge/drag/slide need a minimum tank; blocking spends the
// blocked damage as Energy and FAILS if too little Energy is left.
constexpr float ENERGY_GATE_DODGE = 0.10f;   // cannot dodge below 10% energy
constexpr float ENERGY_GATE_DRAG  = 0.15f;   // cannot drag opponents below 15%
constexpr float ENERGY_GATE_SLIDE = 0.10f;   // cannot slide under the ropes below 10%

inline bool canDodge(float energy01)  { return energy01 >= ENERGY_GATE_DODGE; }
inline bool canDrag(float energy01)   { return energy01 >= ENERGY_GATE_DRAG; }
inline bool canSlide(float energy01)  { return energy01 >= ENERGY_GATE_SLIDE; }

// Block: the blocked damage is spent as Energy (in 0..1 tank units); the block fails
// outright when the tank cannot cover it.
inline bool blockHolds(float energy01, float blockedDamage01) {
    return energy01 >= blockedDamage01;
}

// ── Dizziness (S2 §6) ────────────────────────────────────────────────────────────────
// Two-tier damage: WEAK damage (e.g. stomps) CANNOT cause dizziness and does not
// affect the dizziness timer. HEAVY damage (chairs, running/flying moves) increases
// the remaining dizziness time by 25% — but at most resets it (it never fully
// refreshes the clock, so a dizzy man under attack still gets up eventually).
enum DamageTier { DMG_WEAK = 0, DMG_HEAVY };

inline float dizzinessAfterHit(float remainingSec, float fullDurationSec, DamageTier tier) {
    if (tier == DMG_WEAK) return remainingSec;   // weak damage never touches the timer
    float extended = remainingSec * 1.25f;        // heavy damage: +25% of what is left
    return extended > fullDurationSec ? fullDurationSec : extended;  // capped at a reset
}

// Being dizzy multiplies counter success by 3/4 (S2 §9) — the counter law reads this.
inline float dizzyCounterMultiplier(bool dizzy) { return dizzy ? 0.75f : 1.0f; }

} // namespace bannon
