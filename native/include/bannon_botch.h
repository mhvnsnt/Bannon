#pragma once
// BANNON_BOTCH — the botch gates: skill-gated moves, rope-run and springboard botches
// (S5, from S2 §5).
//
// SOURCE: Casual Pro Wrestling's manual + changelog. S2 §5 is the teardown; this
// header is the wire-up. The LIFT half of CPW's botch system is already in Bannon
// (BANNON_LIFTPHYS via the w3-mdickie lane: liftStep outcomes Clean/Struggle/Dropped/
// Collapse/Crash/Stall, all-ragdoll on failure). This header adds the NON-LIFT gates
// CPW has and Bannon lacks: the Skill gate on complex moves, the rope-run botch, the
// springboard botch.
//
// THE RULES (CPW, stated):
//   - Some maneuvers require a certain skill and may be botched if said requirement
//     is not met. (FBannonMoveRow.RequiredTechnicalSkill already carries the per-move
//     requirement — this law reads it.)
//   - A very tired wrestler running the ropes may simply fall through; springboarding
//     may be botched (0.15.0).
//   - When a move is botched, all involved wrestlers immediately ragdoll. Shown with
//     a "NOPE" text popup.
//   - Botching costs momentum; high momentum raises effective Skill and lowers botch
//     chance.
//   - 0.19.1: "Dramatically lowered the chance of botching a lifting action —
//     including, but not limited to a fix of the botch chance computation, which was
//     wrongly computed higher than intended." CPW's own lesson: keep botch rates LOW.
//     Every chance below is capped low on purpose.
//
// DETERMINISM: every botch check takes the caller's uniform roll (0..1) — no RNG in
// the laws. The UE side draws the roll; the result is all-ragdoll for everyone
// involved (the state switch in bannon_stateswitch.h) + the momentum loss.
#include "bannon_core.h"
#include "bannon_condition.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── the skill gate (S2 §5) ───────────────────────────────────────────────────────────
// A move's RequiredTechnicalSkill (0..100, FBannonMoveRow) against the wrestler's
// effective Skill (momentum-adjusted — see bannon_condition.h effectiveSkill).
// Meeting the requirement = zero botch chance from skill. Below it, the chance rises
// linearly with the shortfall, capped at 25% — CPW's 0.19.1 lesson is that botches
// must stay rare even for an unskilled wrestler attempting a hard move. The 0.5
// slope and the 0.25 cap are BANNON TUNING (CPW states the gate, not the curve).
constexpr float SKILL_BOTCH_SLOPE = 0.5f;
constexpr float SKILL_BOTCH_CAP = 0.25f;

inline float skillBotchChance(float skill01, float requiredSkill0to100, float momentum) {
    float eff = effectiveSkill(skill01, momentum) * 100.0f;
    float shortfall = requiredSkill0to100 - eff;
    if (shortfall <= 0.0f) return 0.0f;
    float c = (shortfall / 100.0f) * SKILL_BOTCH_SLOPE;
    return c > SKILL_BOTCH_CAP ? SKILL_BOTCH_CAP : c;
}

// ── rope-run + springboard botches (S2 §5, §7) ───────────────────────────────────────
// A very tired wrestler running the ropes may fall through instead of rebounding;
// a springboard may be botched. Both scale with Energy: full tank = no botch, empty
// tank = the cap. Curves are BANNON TUNING (CPW states the gates, not the curves).
constexpr float ROPE_RUN_BOTCH_CAP = 0.35f;    // empty tank, running the ropes
constexpr float SPRINGBOARD_BOTCH_CAP = 0.40f; // empty tank, springboarding
constexpr float BOTCH_ENERGY_FLOOR = 0.25f;    // above 25% energy, no botch from fatigue

inline float ropeRunBotchChance(float energy01) {
    if (energy01 >= BOTCH_ENERGY_FLOOR) return 0.0f;
    return ROPE_RUN_BOTCH_CAP * (1.0f - energy01 / BOTCH_ENERGY_FLOOR);
}

inline float springboardBotchChance(float energy01) {
    if (energy01 >= BOTCH_ENERGY_FLOOR) return 0.0f;
    return SPRINGBOARD_BOTCH_CAP * (1.0f - energy01 / BOTCH_ENERGY_FLOOR);
}

// ── the botch roll + result (S2 §5) ─────────────────────────────────────────────────
// One roll per attempt; the caller draws it. A botch is all-ragdoll for everyone
// involved + a momentum loss for the botcher (MOM_BOTCH, bannon_condition.h).
enum BotchKind { BOTCH_NONE = 0, BOTCH_SKILL, BOTCH_ROPE_RUN, BOTCH_SPRINGBOARD, BOTCH_LIFT };

inline bool botchRollSucceeds(float chance01, float roll01) {
    return roll01 < chance01;
}

// The "NOPE" moment: a botch is a visible event (CPW shows a "NOPE" popup). The UE
// side presents it — the law just names it so the presentation layer has one place
// to key off. (Mars's no-flashing-score rule: the NOPE is a small, diegetic beat —
// the crowd groans, the commentary notes it — not a giant arcade popup.)
struct BotchCheck {
    bool botched = false;
    BotchKind kind = BOTCH_NONE;
    bool allRagdoll = false;   // every involved wrestler ragdolls immediately
    float momentumLoss = 0.0f; // for the botcher (apply via momentumDelta MOM_BOTCH)
};

inline BotchCheck evaluateBotch(BotchKind kind, float chance01, float roll01, float charisma01) {
    BotchCheck r;
    r.kind = kind;
    r.botched = botchRollSucceeds(chance01, roll01);
    if (r.botched) {
        r.allRagdoll = true;
        r.momentumLoss = -momentumDelta(MOM_BOTCH, charisma01);  // positive loss value
    }
    return r;
}

} // namespace bannon
