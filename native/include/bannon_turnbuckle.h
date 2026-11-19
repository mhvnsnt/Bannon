#pragma once
// BANNON turnbuckle law (gap-plan P3) — the corner as a weapon.
//
// Design DNA: Neckbreaker's "smash your opponent into turnbuckles" (Steam feature list,
// docs/northstars/NECKBREAKER_DEEP_DIVE.md) — the environment as a weapon. BANNON's own
// implementation from the described mechanic.
//
// The gap plan flagged that the doc-named functions (exposeTurnbuckle / trapInCorner /
// climbTurnbuckle) never existed in code — verified 2026-11-19: the UE turnbuckle
// component was an empty stub (ctor + BeginPlay only) and the corner state machine likewise.
// This header is the real law those components now wrap: padded vs. exposed damage,
// deformation that accumulates until the pad knocks loose, and the corner-trap escape
// struggle (the BANNON_LIFT_CHECK idea — stamina decides whether you get out — applied
// to a corner trap instead of a lift).
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

enum Corner { CORNER_NW = 0, CORNER_NE, CORNER_SW, CORNER_SE };
constexpr int CORNER_COUNT = 4;

// damage model: a body driven into the corner at speed. Base scales on impact velocity
// and mass; the pad absorbs more than half; an exposed steel buckle more than doubles it.
constexpr float TURNBUCKLE_PAD_ABSORB   = 0.55f;   // padded: 45% of the hit gets through
constexpr float TURNBUCKLE_EXPOSED_MULT = 2.2f;    // exposed steel: 2.2x the raw hit
constexpr float TURNBUCKLE_DAMAGE_CAP   = 120.0f;

inline float turnbuckleDamage(float impactVel, float massKg, bool exposed) {
    float v = impactVel < 0.0f ? 0.0f : impactVel;
    float massFactor = 0.5f + (massKg < 0.0f ? 0.0f : massKg) / 100.0f;
    float raw = v * massFactor * 2.0f;
    float dmg = exposed ? raw * TURNBUCKLE_EXPOSED_MULT : raw * TURNBUCKLE_PAD_ABSORB;
    return std::min(TURNBUCKLE_DAMAGE_CAP, dmg);
}

// deformation: every smash bends the buckle a little more. Past the loose threshold the
// pad is hanging off and the next smash lands on steel whether anyone exposed it or not.
constexpr float TURNBUCKLE_LOOSE_AT = 0.8f;

inline float deformationAfterHit(float deform, float impactVel) {
    float v = impactVel < 0.0f ? 0.0f : impactVel;
    return std::min(1.0f, deform + v * 0.08f);
}

inline bool padKnockedLoose(float deform) { return deform >= TURNBUCKLE_LOOSE_AT; }

// exposed steel at real speed opens a cut — the bleed hook for the damage/bleed systems
inline bool turnbuckleBleedRisk(bool exposed, float impactVel) {
    return exposed && impactVel > 2.5f;
}

struct TurnbuckleState {
    bool  exposed = false;
    float deformation = 0.0f;   // 0 = fresh, 1 = destroyed
};

struct TurnbuckleSet {
    TurnbuckleState corners[CORNER_COUNT];

    bool valid(int c) const { return c >= 0 && c < CORNER_COUNT; }

    void expose(int c) { if (valid(c)) corners[c].exposed = true; }
    bool isExposed(int c) const { return valid(c) && (corners[c].exposed || padKnockedLoose(corners[c].deformation)); }
    void reset(int c) { if (valid(c)) corners[c] = TurnbuckleState{}; }
    void resetAll() { for (int i = 0; i < CORNER_COUNT; ++i) corners[i] = TurnbuckleState{}; }
};

// ── corner-trap escape struggle ────────────────────────────────────────────────────────────────
// The trapped wrestler mashes to escape while the attacker holds them in the corner.
// Progress rate scales on mash input AND stamina: a gassed wrestler barely moves the
// needle (the overexertion idea, applied to a corner instead of a lift). Returns true
// the step the escape completes.
inline bool cornerEscapeStep(float& progress, float mash01, float stam01, float dt) {
    float mash = mash01 < 0.0f ? 0.0f : (mash01 > 1.0f ? 1.0f : mash01);
    float stam = stam01 < 0.0f ? 0.0f : (stam01 > 1.0f ? 1.0f : stam01);
    float rate = (0.25f + mash * 1.2f) * (0.4f + 0.6f * stam);
    progress += rate * dt;
    return progress >= 1.0f;
}

} // namespace bannon
