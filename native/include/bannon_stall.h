#pragma once
// BANNON stalling grapples + catch counters (UVPW reverse-engineering wire-up, 2026-11-19).
//
// Design DNA: Ultra Violence Pro Wrestling, May 2021 (via The Movement "10 Clips"
// quoting Gackdaw's tweets) — see docs/northstars/UVPW_DESIGN.md §5 and §14.
//   - Stalling grapples: "Moves know what their context is, so in a heavy grapple
//     slot, you can stall and hold the move for more options." Shown with a military
//     press carried from the ring to the outside through a table.
//   - Catch counters: "Here's a development on what I bashed out on stream, catch
//     counters... There's a lot of pretty big systems in this clip all working
//     together." Shown: a catching powerbomb straight through a table.
// BANNON's own implementation from the described mechanics; no other game's code, art,
// or text. The UVPW sources document the shape (stall for options; catch an airborne
// opponent into a counter) but not the numbers — the numbers below are BANNON's
// tuning, pinned by native/tests/test_uvpw_core.cpp.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── stalling grapples ──────────────────────────────────────────────────────────────────────────
// A heavy grapple can be HELD instead of executed immediately. Holding costs stamina
// (the holder is carrying a body) and unlocks options as the hold lengthens: redirect
// the move, then carry the victim, then place them exactly where you want them — the
// military-press-to-the-outside play is a carry + place. The hold cannot last forever:
// past the max hold the holder's grip gives out and the hold collapses (both wrestlers
// reset, no move executed). The victim can also break the hold by mashing against the
// holder's stamina — a gassed holder loses the grip faster.
constexpr float STALL_MAX_HOLD_SEC   = 3.0f;   // the grip gives out past this
constexpr float STALL_DRAIN_PER_SEC  = 20.0f;  // holder stamina per second (of MAX_STAMINA 440)
constexpr float STALL_REDIRECT_AT    = 0.5f;   // options unlock as the hold lengthens
constexpr float STALL_CARRY_AT       = 1.5f;
constexpr float STALL_PLACE_AT       = 2.5f;

enum StallOption {
    STALL_OPT_NONE     = 0,
    STALL_OPT_REDIRECT = 1 << 0,  // aim the move somewhere else
    STALL_OPT_CARRY    = 1 << 1,  // walk/run with the victim (powerbomb carry)
    STALL_OPT_PLACE    = 1 << 2,  // set the victim down exactly (on a table, in glass)
};

inline int stallOptionsUnlocked(float heldSec) {
    int opts = STALL_OPT_NONE;
    if (heldSec >= STALL_REDIRECT_AT) opts |= STALL_OPT_REDIRECT;
    if (heldSec >= STALL_CARRY_AT)    opts |= STALL_OPT_CARRY;
    if (heldSec >= STALL_PLACE_AT)    opts |= STALL_OPT_PLACE;
    return opts;
}

enum StallState { STALL_HOLDING = 0, STALL_RELEASED, STALL_BROKEN, STALL_COLLAPSED };

struct StallHold {
    bool  active = false;
    float heldSec = 0.0f;
    float breakProgress = 0.0f;  // victim's escape progress, 0..1

    void start() { active = true; heldSec = 0.0f; breakProgress = 0.0f; }
};

// one tick of a stall. `holderStam01` is the holder's stamina fraction (the drain is
// applied by the caller via STALL_DRAIN_PER_SEC — this function only reads stamina to
// decide whether the victim's mash breaks the grip). `victimMash01` is the victim's
// escape input. Returns the hold's state after the tick. RELEASED means the holder
// chose to execute (the caller sets it by ending the hold — see stallRelease);
// COLLAPSED means the grip gave out at the max hold; BROKEN means the victim mashed
// free. A fresh holder's grip is hard to break; a gassed holder's grip slips fast.
inline StallState stallStep(StallHold& h, float holderStam01, float victimMash01, float dt) {
    if (!h.active || dt <= 0.0f) return STALL_HOLDING;
    h.heldSec += dt;
    float stam = holderStam01 < 0.0f ? 0.0f : (holderStam01 > 1.0f ? 1.0f : holderStam01);
    float mash = victimMash01 < 0.0f ? 0.0f : (victimMash01 > 1.0f ? 1.0f : victimMash01);
    // escape rate: mash-driven, and a gassed holder loses the grip up to 2.5x faster
    float rate = mash * 0.8f * (1.0f + 1.5f * (1.0f - stam));
    h.breakProgress += rate * dt;
    if (h.breakProgress >= 1.0f) {
        h.active = false;
        return STALL_BROKEN;
    }
    if (h.heldSec >= STALL_MAX_HOLD_SEC) {
        h.active = false;
        return STALL_COLLAPSED;
    }
    return STALL_HOLDING;
}

// the holder executes the stalled move: returns the state the caller should resolve
// the move from (the options unlocked by the hold time decide what the move can be).
inline StallState stallRelease(StallHold& h) {
    if (!h.active) return STALL_HOLDING;
    h.active = false;
    return STALL_RELEASED;
}

// ── catch counters ─────────────────────────────────────────────────────────────────────────────
// An airborne opponent diving toward the catcher can be CAUGHT — a brief window opens
// as they arrive, and a catch inside it converts their dive into the catcher's move
// (the catching powerbomb). The catch needs the catcher facing the dive and the
// opponent actually airborne; a grounded opponent cannot be caught. Catching through
// a table is the payoff: the table shatters under the victim and the damage multiplies.
constexpr float CATCH_WINDOW_SEC = 0.35f;  // the catch window, in seconds

inline bool catchWindowOpen(float timeToImpactSec) {
    return timeToImpactSec >= 0.0f && timeToImpactSec <= CATCH_WINDOW_SEC;
}

inline bool tryCatch(bool facingDiver, bool diverAirborne, float timeToImpactSec) {
    return facingDiver && diverAirborne && catchWindowOpen(timeToImpactSec);
}

// catch damage: the diver's own momentum does the work — damage scales on the diver's
// impact velocity and mass (the turnbuckle law's mass factor). Through a table the
// damage multiplies by 1.8x and the table shatters (the caller breaks the table);
// without a table it is a plain catch slam.
constexpr float CATCH_TABLE_MULT = 1.8f;

inline float catchDamage(float diverVel, float diverMassKg, bool throughTable) {
    float v = diverVel < 0.0f ? 0.0f : diverVel;
    float m = diverMassKg < 0.0f ? 0.0f : diverMassKg;
    float dmg = v * (0.5f + m / 100.0f) * 2.0f;
    if (throughTable) dmg *= CATCH_TABLE_MULT;
    return dmg;
}

} // namespace bannon
