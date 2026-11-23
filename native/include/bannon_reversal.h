#pragma once
// BANNON reversal meter (UVPW reverse-engineering wire-up, 2026-11-19).
//
// Design DNA: Ultra Violence Pro Wrestling's reversal meter, as documented in the
// SmackTalks gameplay reveal (Sep 2021; audio recovered via Kenny Bomb's May 2023
// reaction transcript) — see docs/northstars/UVPW_DESIGN.md §7. The yellow meter is
// "broken into five segments"; each successful reversal uses one slot; slots refill
// over time, and performing moves speeds up the refill (WWE 2K-like). Counters are
// contextual — they depend on the grapple type (e.g. an Irish whip counter) — corner
// grapples show a brief counter-button window, and countering near the END of the
// window earns more XP, Gears-of-War active-reload style. BANNON's own
// implementation from the described mechanic; no other game's code, art, or text.
//
// This is a distinct system from the Flow combo scorer (bannon_flow.h): a meter with
// exactly five slots, time-based refill accelerated by move performance. The UVPW
// sources document the shape (five segments, time refill, move-accelerated refill,
// late-window timing bonus) but not the tuning numbers — the numbers below are
// BANNON's, pinned by native/tests/test_uvpw_core.cpp.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── the meter: exactly five segments (UVPW Sep 2021 source value) ──────────────────────────────
constexpr int REVERSAL_SEGMENTS = 5;

// Refill tuning (BANNON's): one slot every 6 s at rest; each performed move adds a
// quarter of a slot immediately, so an active wrestler refills roughly twice as fast
// as a passive one. Slots refill fractionally under the hood; a reversal costs one
// WHOLE slot, so the meter's usable count is the floor of the stored value.
constexpr float REVERSAL_REFILL_SEC  = 6.0f;   // one slot per 6 s at rest
constexpr float REVERSAL_MOVE_REFILL = 0.25f;  // each performed move: +1/4 slot

struct ReversalMeter {
    float slots = (float)REVERSAL_SEGMENTS;  // fractional while refilling

    void reset() { slots = (float)REVERSAL_SEGMENTS; }

    // usable reversals right now (whole slots only — a half-filled slot is not a reversal)
    int wholeSlots() const { return (int)std::floor(slots); }

    bool canReverse() const { return slots >= 1.0f; }

    // spend one slot on a successful reversal. Returns false when empty — the
    // reversal attempt still happened (and can still whiff), it just had no meter.
    bool useReversal() {
        if (!canReverse()) return false;
        slots -= 1.0f;
        return true;
    }

    // time-based refill, called once per tick
    void tick(float dt) {
        if (dt <= 0.0f) return;
        slots = std::min((float)REVERSAL_SEGMENTS, slots + dt / REVERSAL_REFILL_SEC);
    }

    // performing a move speeds the refill (UVPW Sep 2021: "performing moves speeds
    // up the refill"). Call once per performed move — strikes, grapples, dives, taunts.
    void onMovePerformed() {
        slots = std::min((float)REVERSAL_SEGMENTS, slots + REVERSAL_MOVE_REFILL);
    }
};

// ── contextual counter windows ────────────────────────────────────────────────────────────────
// The counter available depends on the incoming move (UVPW Sep 2021: counters depend
// on the grapple type). Each incoming kind gets its own window: corner grapples show
// a BRIEF window (the Sep 2021 reveal shows the prompt flash on corner grapples),
// whips get the wide window (the run gives the defender time to read it).
enum ReversalIncoming {
    REV_INCOMING_STRIKE = 0, REV_INCOMING_GRAPPLE, REV_INCOMING_WHIP,
    REV_INCOMING_CORNER, REV_INCOMING_DIVE
};

inline float reversalWindowFor(ReversalIncoming incoming) {
    switch (incoming) {
        case REV_INCOMING_CORNER:  return 0.35f;  // brief counter-button window
        case REV_INCOMING_STRIKE:  return 0.45f;
        case REV_INCOMING_GRAPPLE: return 0.60f;
        case REV_INCOMING_DIVE:    return 0.70f;
        case REV_INCOMING_WHIP:    return 0.90f;  // the run gives time to read it
        default:                   return 0.60f;
    }
}

// is a counter attempt at `atSec` into the window still valid? (0 = the window just
// opened; windowSec = its last frame — a counter AT the last frame still counts.)
inline bool reversalInWindow(float atSec, float windowSec) {
    return atSec >= 0.0f && atSec <= windowSec;
}

// ── timing bonus (Gears-style active reload) ──────────────────────────────────────────────────
// Countering near the END of the window earns more XP than countering the instant it
// appears (UVPW Sep 2021: "works in a similar manner to the ACT [active reload] seen
// in Gears of War"). The bonus is a multiplier on the counter's XP: 1.0x for an
// instant counter, 2.0x for a last-frame counter, linear between.
inline float reversalTimingBonus(float atSec, float windowSec) {
    if (windowSec <= 0.0f) return 1.0f;
    float f = atSec / windowSec;
    if (f < 0.0f) f = 0.0f;
    if (f > 1.0f) f = 1.0f;
    return 1.0f + f;
}

} // namespace bannon
