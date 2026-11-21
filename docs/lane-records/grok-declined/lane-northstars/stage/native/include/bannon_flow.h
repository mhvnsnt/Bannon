#pragma once
// BANNON_FLOW — combo / rhythm scoring (gap-plan P2).
//
// Design DNA: Ultra Violence Pro Wrestling's Tony Hawk-esque scoring layer, as described in
// docs/northstars/ULTRAVIOLENCE_DEEP_DIVE.md — link moves AND taunts into scored sequences.
// Arkham-lineage freeflow: rhythm strikes, chained in time, with the crowd as the judge.
// BANNON's own implementation from the described mechanic; no other game's code, art, or text.
//
// How it works: strikes, grapples, taunts, weapon hits, dives and reversals fed within a
// timing window chain together. Each link scores its base value weighted by the hit's
// kinetic multiplier (the BANNON_IMPACT idea: how hard it actually landed) times an
// escalating chain multiplier. A mistimed input — or silence past the window — breaks the
// chain and the multiplier resets. Taunts count as links (they're the showmanship tax:
// a taunt mid-chain is a risk that pays crowd heat, not just points).
//
// Sits on top of the move systems: the caller reports the KIND of input and the kinetic
// weight of the hit; this header never decides what a move is, only whether it chained.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

enum FlowKind {
    FLOW_STRIKE = 0, FLOW_GRAPPLE, FLOW_TAUNT, FLOW_WEAPON, FLOW_DIVE, FLOW_REVERSAL
};

// timing windows (seconds). Taunts get the wide window — showmanship takes a beat longer,
// and the crowd needs a moment to answer.
constexpr float FLOW_WINDOW       = 1.1f;
constexpr float FLOW_TAUNT_WINDOW = 1.6f;
constexpr float FLOW_MULT_STEP    = 0.15f;   // +15% per link
constexpr float FLOW_MULT_CAP     = 3.0f;

// base score per input kind. Dives and reversals pay most — they're the hardest to land.
inline float flowBaseScore(FlowKind k) {
    switch (k) {
        case FLOW_STRIKE:   return 10.0f;
        case FLOW_GRAPPLE:  return 15.0f;
        case FLOW_TAUNT:    return 15.0f;
        case FLOW_WEAPON:   return 20.0f;
        case FLOW_DIVE:     return 25.0f;
        case FLOW_REVERSAL: return 20.0f;
        default:            return 10.0f;
    }
}

struct FlowResult {
    bool  linked = false;     // this input joined the chain
    bool  broke = false;      // this input (or the silence before it) broke a chain
    int   chain = 0;          // chain length after this input
    float multiplier = 1.0f;  // chain multiplier after this input
    float scoreGained = 0.0f; // points from this input
    float heatBonus = 0.0f;   // crowd heat (taunt links only — feed to crowdReaction)
};

struct FlowChain {
    int   chain = 0;
    float multiplier = 1.0f;
    float score = 0.0f;
    float lastTime = 0.0f;
    bool  active = false;
    float windowSec = FLOW_WINDOW;

    void reset() {
        chain = 0; multiplier = 1.0f; active = false; windowSec = FLOW_WINDOW;
    }

    // register one input. `now` is the match clock (seconds); `impactMult` is the hit's
    // kinetic weight (1.0 = a plain hit, higher = harder landing — the BANNON_IMPACT idea).
    FlowResult registerInput(FlowKind kind, float now, float impactMult) {
        FlowResult r{};
        float window = (kind == FLOW_TAUNT) ? FLOW_TAUNT_WINDOW : FLOW_WINDOW;

        if (active && now - lastTime > windowSec) {
            // silence past the window: the chain was already dead when this input arrived
            r.broke = true;
            reset();
        }

        if (!active) {
            chain = 1;
            multiplier = 1.0f;
            active = true;
        } else {
            ++chain;
            multiplier = std::min(FLOW_MULT_CAP, 1.0f + FLOW_MULT_STEP * (float)(chain - 1));
        }
        lastTime = now;
        windowSec = window;

        float m = impactMult < 0.0f ? 0.0f : impactMult;
        r.linked = true;
        r.chain = chain;
        r.multiplier = multiplier;
        r.scoreGained = flowBaseScore(kind) * m * multiplier;
        score += r.scoreGained;
        if (kind == FLOW_TAUNT) r.heatBonus = 5.0f + (float)chain;   // taunts wake the crowd
        return r;
    }

    // call once per tick: a chain left hanging past its window breaks on its own, so the
    // HUD never shows a live chain the player already lost. Returns true if it broke.
    bool decay(float now) {
        if (active && now - lastTime > windowSec) {
            reset();
            return true;
        }
        return false;
    }
};

} // namespace bannon
