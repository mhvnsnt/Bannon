#pragma once
// BANNON impalement — spiked objects lodge in a wrestler's back
// (UVPW reverse-engineering wire-up, 2026-11-19).
//
// Design DNA: Neckbreaker: Visceral Pro Wrestling's impalement mechanic. A SmackTalks
// news video (early Apr 2025) reports Masson added a feature mimicking the Jon Moxley
// spot from AEW Dynamite (Mar 19, 2025): Moxley suplexed onto "Spike," Cope's spiked
// wooden plank, with the spikes lodging in his back — see
// docs/northstars/UVPW_DESIGN.md §24. No released wrestling game has an impalement
// mechanic. BANNON's own implementation from the described mechanic; no other game's
// code, art, or text. Confidence note (design doc §26): the object identification is
// high-confidence; the exact mechanic wording rests on a second-hand summary, so the
// numbers below are BANNON's tuning, pinned by native/tests/test_uvpw_hazards.cpp.
//
// How it works: a spiked object driven into a wrestler's BACK with enough force lodges
// there. While lodged it deals persistent damage-over-time (bleeding around the spikes)
// and the victim cannot just shake it off — pulling it out is a struggle (the
// cornerEscapeStep shape from bannon_turnbuckle.h), and yanking spikes out of a back
// deals a final burst of damage. Front hits and glancing blows never impale: the
// spikes have to go into the back.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── attach ─────────────────────────────────────────────────────────────────────────────────────
// The attach threshold is a force: the spike has to be DRIVEN in, not laid on. 150 N
// is a firm suplex onto a spiked board (a 100 kg body at 1.5 m/s); a bump that merely
// brushes the spikes does not lodge them.
constexpr float IMPALE_FORCE_N = 150.0f;

// attach condition: the object is spiked, the hit landed on the back, and the force
// clears the threshold. All three, or no impalement.
inline bool tryImpalement(float forceN, bool hitBack, bool spiked) {
    return spiked && hitBack && forceN >= IMPALE_FORCE_N;
}

enum ImpaledObject {
    IMPALED_SPIKE_PLANK = 0,  // the "Spike" plank: nails through a board
    IMPALED_BARBED_BOARD,     // barbed-wire-wrapped board
    IMPALED_GLASS_SHARD,      // a large shard driven in (smaller, nastier)
};

// ── the lodged state ───────────────────────────────────────────────────────────────────────────
struct Impalement {
    bool lodged = false;
    ImpaledObject object = IMPALED_SPIKE_PLANK;
    float dotPerSec = 0.0f;    // persistent damage while lodged (bleeding)
    float removalProgress = 0.0f;  // 0..1 — the pull-out struggle
    float timeLodged = 0.0f;

    void reset() { *this = Impalement{}; }
};

// damage-over-time while lodged (BANNON tuning): the Spike plank bleeds hardest —
// nails through a board keep the wounds open. Glass shards bleed slower but hurt more
// to remove (see removalBurstDamage).
inline float impalementDotFor(ImpaledObject object) {
    switch (object) {
        case IMPALED_SPIKE_PLANK:  return 40.0f;
        case IMPALED_BARBED_BOARD: return 30.0f;
        case IMPALED_GLASS_SHARD:  return 25.0f;
        default:                   return 30.0f;
    }
}

inline void lodgeImpalement(Impalement& imp, ImpaledObject object) {
    imp.lodged = true;
    imp.object = object;
    imp.dotPerSec = impalementDotFor(object);
    imp.removalProgress = 0.0f;
    imp.timeLodged = 0.0f;
}

// one tick of the lodged state: returns the damage-over-time damage this tick. The
// bleed does not taper — lodged spikes keep bleeding until they come out.
inline float impalementTick(Impalement& imp, float dt) {
    if (!imp.lodged || dt <= 0.0f) return 0.0f;
    imp.timeLodged += dt;
    return imp.dotPerSec * dt;
}

// ── removal ────────────────────────────────────────────────────────────────────────────────────
// Pulling the object out is a struggle: progress scales on mash input, and a gassed
// wrestler works slower (the overexertion idea, same shape as cornerEscapeStep).
// Returns true the step the object comes free.
inline bool impalementRemovalStep(Impalement& imp, float mash01, float stam01, float dt) {
    if (!imp.lodged) return false;
    float mash = mash01 < 0.0f ? 0.0f : (mash01 > 1.0f ? 1.0f : mash01);
    float stam = stam01 < 0.0f ? 0.0f : (stam01 > 1.0f ? 1.0f : stam01);
    float rate = (0.20f + mash * 1.0f) * (0.4f + 0.6f * stam);
    imp.removalProgress += rate * dt;
    if (imp.removalProgress >= 1.0f) {
        imp.lodged = false;
        return true;
    }
    return false;
}

// yanking spikes out tears the wounds open: a final burst of damage on removal, plus
// a bleed risk the damage/bleed systems can hook. Glass shards tear worst on the way
// out — they are jagged in every direction.
inline float removalBurstDamage(ImpaledObject object) {
    switch (object) {
        case IMPALED_SPIKE_PLANK:  return 120.0f;
        case IMPALED_BARBED_BOARD: return 100.0f;
        case IMPALED_GLASS_SHARD:  return 150.0f;
        default:                   return 100.0f;
    }
}

inline float removalBleedRisk(ImpaledObject /*object*/) {
    return 0.80f;  // pulling anything spiked out of a back opens a bad cut
}

} // namespace bannon
