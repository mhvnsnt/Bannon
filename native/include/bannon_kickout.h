#pragma once
// BANNON_KICKOUT — the kickout mash system, one shared system for pins, submissions,
// and mounts (S5, from S2 §11).
//
// SOURCE: Casual Pro Wrestling's manual + 0.15.2 "Kickout Update". S2 §11 is the
// teardown; this header is the wire-up. CPW's numbers are used where stated; the
// presses-vs-Condition curve is BANNON TUNING (CPW's curve is in the unrecovered
// files, S2 §19).
//
// THE SYSTEM (CPW 0.15.2): the pinned/held wrestler must ACTIVELY kick out by tapping
// buttons. Maximum registered mash rate: 8 taps/second — "the closer you get to
// exactly that, the faster you will kick out"; mashing faster is useless. Presses
// needed depend on the wrestler's Condition. Pins default to just last — a wrestler
// can opt to let himself be pinned, and wrestlers can no longer simply stand up from
// a ragdoll pinfall. Submissions can alternatively be escaped by moving toward the
// ropes (rope break/crawl) or end automatically if the HOLDER's energy is exhausted.
// Mounts use the same system.
//
// HOW IT FITS BANNON'S EXISTING LAW: Bannon already has pinKickout (bannon_referee.h)
// — a kinetic burst law (reserve + count-tier), and an owner veto that the SUBMISSION
// tap-out is organic (constraint failure), never a timing minigame. This header does
// NOT replace either. It adds the INPUT layer CPW proved:
//   - PINS/MOUNTS: the mash fills a kickout reserve; pinKickoutWithMash adds the
//     mash bonus to the reserve pinKickout evaluates. The burst is still kinetic;
//     the mash is how the player earns it. No mash = the bare law (the pin holds
//     unless the reserve alone carries it — "pins default to just last").
//   - SUBMISSIONS: the mash feeds the defender's RESISTANCE in submissionStep (the
//     organic law still decides the tap — the mash is input energy, not a minigame
//     verdict). The rope crawl and holder-energy exhaustion are the other two
//     escapes, exactly as CPW has them.
#include "bannon_core.h"
#include "bannon_condition.h"
#include "bannon_referee.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── the mash (S2 §11.1) ─────────────────────────────────────────────────────────────
// Maximum registered mash rate: 8 taps/second. Faster mashing is ignored.
constexpr float KICKOUT_MAX_TAPS_PER_SEC = 8.0f;
constexpr float KICKOUT_MIN_TAP_INTERVAL_SEC = 1.0f / KICKOUT_MAX_TAPS_PER_SEC;  // 0.125 s

// Presses needed depend on the wrestler's Condition. BANNON TUNING curve: a fresh
// wrestler (Condition 1.0) needs 6 taps (0.75 s at the cap); a wrecked one (0.0)
// needs 24 (3.0 s at the cap — a full count's worth of mashing).
inline int kickoutPressesNeeded(float condition01) {
    float c = condition01 < 0.0f ? 0.0f : (condition01 > 1.0f ? 1.0f : condition01);
    return (int)std::lround(24.0f - 18.0f * c);
}

// One kickout attempt: the mash state. The caller feeds taps with their timestamps;
// taps inside the 0.125 s minimum interval are dropped (faster mashing is useless).
struct KickoutMash {
    int   pressesNeeded = 15;
    int   presses = 0;
    float lastTapTimeSec = -1.0f;
    bool  started = false;

    void begin(float condition01) {
        pressesNeeded = kickoutPressesNeeded(condition01);
        presses = 0;
        lastTapTimeSec = -1.0f;
        started = true;
    }
    // Returns true when this tap registered (false = too fast, dropped).
    bool tap(float nowSec) {
        if (!started) return false;
        if (lastTapTimeSec >= 0.0f && (nowSec - lastTapTimeSec) < KICKOUT_MIN_TAP_INTERVAL_SEC)
            return false;   // faster than 8/s — ignored
        lastTapTimeSec = nowSec;
        ++presses;
        return true;
    }
    float progress01() const {
        if (pressesNeeded <= 0) return 1.0f;
        float p = (float)presses / (float)pressesNeeded;
        return p > 1.0f ? 1.0f : p;
    }
    bool complete() const { return started && presses >= pressesNeeded; }
};

// ── pins/mounts: the mash feeds the kinetic burst (S2 §11.1 + bannon_referee.h) ─────
// The mash bonus adds up to +0.30 reserve (a fully-mashed kickout at low reserve
// still needs the body to have something left — the mash amplifies the reserve, it
// does not replace it). The count-tier burst then comes from pinKickout unchanged.
constexpr float KICKOUT_MASH_MAX_RESERVE_BONUS = 0.30f;

inline KickoutResult pinKickoutWithMash(float hpFrac, float stamFrac, float kickTime,
                                        float massDelta, float mashProgress01) {
    float bonus = KICKOUT_MASH_MAX_RESERVE_BONUS * mashProgress01;
    // Feed the boosted reserve through the existing law by lifting both fractions
    // equally (the law's reserve is their mean, so +bonus on each lifts it by bonus).
    float hp2 = std::min(1.0f, hpFrac + bonus);
    float st2 = std::min(1.0f, stamFrac + bonus);
    return pinKickout(hp2, st2, kickTime, massDelta);
}

// ── pin gating (S2 §11.2) ───────────────────────────────────────────────────────────
// Pinfalls are not possible at full health. (Bannon's pin path should check this
// before the count starts — a fresh wrestler cannot be pinned, full stop.)
inline bool pinAllowed(float hpFrac) { return hpFrac < 1.0f; }

// ── submissions: the mash feeds resistance, the organic law decides (S2 §11.3) ──────
// The mash adds to the defender's resistance in submissionStep (up to +0.25 at full
// mash) — the tap-out stays organic (limb HP / constraint failure), the mash just
// buys time. Rope crawl and holder-energy exhaustion are the other two escapes.
constexpr float SUB_MASH_MAX_RESIST_BONUS = 0.25f;

inline float submissionResistWithMash(float baseResist01, float mashProgress01) {
    float r = baseResist01 + SUB_MASH_MAX_RESIST_BONUS * mashProgress01;
    return r > 1.0f ? 1.0f : r;
}

// Rope crawl: the victim escapes by moving toward the ropes. Returns true when the
// victim's position is within reach of a rope (the caller supplies the distance).
constexpr float SUB_ROPE_REACH_M = 0.60f;   // within 60 cm of a rope = rope break
inline bool submissionRopeBreak(float distanceToRopeM) {
    return distanceToRopeM <= SUB_ROPE_REACH_M;
}

// Holder-energy exhaustion: the hold ends automatically when the holder's energy
// runs out (S2 §11.1). The threshold is BANNON TUNING (CPW states the rule).
constexpr float SUB_HOLDER_ENERGY_FLOOR = 0.02f;   // below 2% the hold collapses
inline bool submissionHolderExhausted(float holderEnergy01) {
    return holderEnergy01 <= SUB_HOLDER_ENERGY_FLOOR;
}

} // namespace bannon
