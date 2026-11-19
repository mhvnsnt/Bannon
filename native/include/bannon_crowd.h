#pragma once
// BANNON crowd-momentum coupling (gap-plan P8) — the crowd feeds the wrestlers, not just
// the speakers.
//
// Design DNA: Neckbreaker's Crowd Momentum — "feel the energy of the crowd rise and fall
// with the match. The unique system influences your performance" (Steam feature list,
// docs/northstars/NECKBREAKER_DEEP_DIVE.md). Verified 2026-11-19: BANNON's crowd state
// (UBannonCrowd Excitement/Investment, native crowdReaction) was read ONLY by crowd
// visuals/audio — nothing fed it back into wrestler stats. The loop was open. This
// header closes it: crowd energy applies small, bounded performance modifiers.
//
// Same idea from the other direction: King of Colosseum 2's crowd-psychology system,
// where pleasing the crowd advances you. crowdFavor (0..1) is the shared currency — the
// number a career/booker layer can spend on advancement, and the number this header
// spends on in-match performance. One crowd, two directions.
//
// The modifiers are deliberately SMALL: a hot crowd is an edge, not a god mode. A dead
// crowd is a drag, not a death sentence.
#include "bannon_core.h"
#include "bannon_referee.h"
#include <cmath>
#include <algorithm>

namespace bannon {

struct CrowdMods {
    float staminaRegenMult = 1.0f;   // 0.80 (dead room) .. 1.40 (arena on its feet)
    float damageMult       = 1.0f;   // 0.95 .. 1.10 — a hot crowd makes hits land harder
    float kickoutBonus     = 0.0f;   // 0 .. 0.15 added to pin-kickout reserve
    float crowdFavor       = 0.0f;   // 0..1 — the KoC2-style "please the crowd" value
};

// excitement = the instant pop (0..1), investment = the slow match-long arc (0..1) —
// the same two signals UBannonCrowd tracks. Energy is their average; everything else
// is a bounded linear map off it, so a designer can read the table in one glance.
inline CrowdMods crowdPerformanceMods(float excitement, float investment) {
    float e = excitement < 0.0f ? 0.0f : (excitement > 1.0f ? 1.0f : excitement);
    float inv = investment < 0.0f ? 0.0f : (investment > 1.0f ? 1.0f : investment);
    float energy = 0.5f * (e + inv);
    CrowdMods m;
    m.staminaRegenMult = 0.8f + 0.6f * energy;
    m.damageMult       = 0.95f + 0.15f * energy;
    m.kickoutBonus     = 0.15f * energy;
    m.crowdFavor       = energy;
    return m;
}

// pin kickout with the crowd behind the pinned wrestler. pinKickout's reserve is
// 0.5*hp + 0.5*stam, so the bonus rides in as +2*bonus on the hp fraction (clamped) —
// no referee-law edit, no duplicated tier logic. A wrestler who would stay down in a
// silent room can kick out when the arena is standing.
inline KickoutResult pinKickoutCrowd(float hpFrac, float stamFrac, float kickTime, float massDelta,
                                     float excitement, float investment) {
    CrowdMods m = crowdPerformanceMods(excitement, investment);
    float hpBoosted = hpFrac + 2.0f * m.kickoutBonus;
    if (hpBoosted > 1.0f) hpBoosted = 1.0f;
    return pinKickout(hpBoosted, stamFrac, kickTime, massDelta);
}

// Pin fatigue, crowd variant (P9): the crowd's boost applies first, then the
// fatigue eats the boosted reserve — a hot room can still save a tired wrestler,
// but not a wrung-out one. Reuses pinKickoutFatigued (bannon_referee.h).
inline KickoutResult pinKickoutCrowdFatigued(float hpFrac, float stamFrac, float kickTime, float massDelta,
                                             float excitement, float investment, float fatigue01) {
    CrowdMods m = crowdPerformanceMods(excitement, investment);
    float hpBoosted = hpFrac + 2.0f * m.kickoutBonus;
    if (hpBoosted > 1.0f) hpBoosted = 1.0f;
    return pinKickoutFatigued(hpBoosted, stamFrac, kickTime, massDelta, fatigue01);
}

} // namespace bannon
