#pragma once
// BANNON_SHOTCALLER — the live spot-calling layer (gap-plan P1, the signature mechanic).
//
// Design DNA: Ultra Violence Pro Wrestling's SHOT CALLER — UVPW documented it first
// (Apr 2021 Dre41 interview, unnamed: 3 spots pre-match, shared 3-slot bar, promoter
// bonus; Apr 2022 @UVWPRO, named "Shot Caller"; Jun 2026 spot-caller thread: shared
// match-points bucket, dynamic load-in), so the spot-calling layer is UVPW's documented
// mechanic, not Bannon's own idea. BANNON's implementation is original code from the
// described mechanic — a live in-match variant (one spot at a time) rather than UVPW's
// pre-match 3-spot form; see docs/northstars/UVPW_DESIGN.md §8 and §25.1 for the source
// spec and the delta check. No wrestling game SHIPS anything like it (UVPW was cancelled
// May 8, 2026, unreleased); no other game's code, art, or text was used (none was ever
// obtained).
//
// How it works: before/during a match, a SPOT — an ordered sequence of steps, e.g.
// "whip -> corner -> turnbuckle smash" — is CALLED (by the player or the AI booker).
// Executing the called steps in order banks crowd heat and, on completion, a score
// multiplier. Improvising off the called sequence is allowed but FORFEITS the banked
// bonus and raises chaos (the match gets less predictable: wider impact variance, the
// AI stops cooperating — see bannon_universe.h friction politics for the same idea at
// the locker-room level). A spot left unexecuted past its window times out the same way.
//
// BOTH FORMS (owner, 2026-11-19): spots are called TWO ways, and both are real.
//   - LIVE (Bannon's form): callSpot during the match — impromptu, one at a time.
//   - PLANNED (UVPW's form): planSpot BEFORE the match queues the card's spots;
//     startPlannedSpot activates the next one (at the bell, or after a planned spot
//     completes). A planned spot's window does not run until it activates. The queue
//     is match setup, not match state: resetting for a new match clears it, so the
//     booking flow plans the card after the reset. The law underneath is the same —
//     a planned spot is still activated through callSpot, it just waited its turn.
//
// Sits on top of the move systems, not beside them: a step matches a move by KIND
// (whip, dive, taunt...) and, when a specific move is wanted, by MOVE-LIBRARY ROW ID.
// The row ids are owned by the AKI / 2K / VPW2 / King of Colosseum 2 move data arriving
// via the other lanes — this header never invents moves, it only names slots for them.
// moveId -1 means "any move of this kind".
//
// Feel target (owner, 2026-11-19): everything WWE games have always been missing, on a
// commercial industry standard — the classic moves/systems driven by Bannon physics,
// with this layer on top. Shot Caller + Flow ARE that top layer.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── spot vocabulary ──────────────────────────────────────────────────────────────────────────────
enum SpotStepKind {
    STEP_ANY = 0, STEP_WHIP, STEP_CORNER, STEP_TURNBUCKLE, STEP_DIVE, STEP_STRIKE,
    STEP_GRAPPLE, STEP_TAUNT, STEP_PIN, STEP_WEAPON, STEP_ROPE_RUN, STEP_SUBMISSION
};

enum SpotZone {
    ZONE_ANY = 0, ZONE_CORNER, ZONE_ROPES, ZONE_APRON, ZONE_TOP_ROPE, ZONE_OUTSIDE, ZONE_CENTER
};

struct SpotStep {
    SpotStepKind kind = STEP_ANY;
    SpotZone     zone = ZONE_ANY;
    int          moveId = -1;   // move-library row id, or -1 for "any move of this kind"
};

constexpr int MAX_SPOT_STEPS = 6;
constexpr int MAX_PLANNED_SPOTS = 8;   // pre-match plan: up to 8 called spots per card

struct Spot {
    SpotStep steps[MAX_SPOT_STEPS];
    int      stepCount = 0;
    int      caller = 0;        // 0 = player, 1 = AI booker
    float    windowSec = 20.0f; // whole spot must finish inside this window
    float    calledAt = 0.0f;   // match clock when called (set on activation, not on planning)
    bool     planned = false;   // true when this spot was planned pre-match (UVPW's form)
};

// ── outcomes ─────────────────────────────────────────────────────────────────────────────────────
enum SpotReport {
    SPOT_NO_SPOT = 0,   // no spot is active; the move just happened
    SPOT_STEP_HIT,      // this move was the next called step
    SPOT_COMPLETED,     // this move finished the spot — heat + multiplier banked
    SPOT_BROKEN,        // off-script move (or timeout) — bonus forfeited, chaos up
};

struct SpotReportResult {
    SpotReport report = SPOT_NO_SPOT;
    int    stepsDone = 0;
    float  heatGained = 0.0f;   // crowd heat from this report (feed to crowdReaction)
    float  multiplier = 1.0f;   // score multiplier on completion (1.0 otherwise)
    float  chaos = 0.0f;        // chaos level after this report (0..1)
};

// ── match record ─────────────────────────────────────────────────────────────────────────────────
enum SpotLogType { LOG_CALLED = 0, LOG_STEP, LOG_COMPLETED, LOG_BROKEN_OFFSCRIPT, LOG_BROKEN_TIMEOUT };
struct SpotLogEntry {
    SpotLogType type = LOG_CALLED;
    float time = 0.0f;
    int   stepsDone = 0;
    float heat = 0.0f;
};
constexpr int MAX_SPOT_LOG = 16;

// ── the caller ───────────────────────────────────────────────────────────────────────────────────
struct ShotCaller {
    Spot active;
    bool hasSpot = false;
    int  stepIndex = 0;
    float heatBanked = 0.0f;    // heat earned by hit steps; forfeited if the spot breaks
    float chaos = 0.0f;         // 0..1 — off-script behaviour makes the match less predictable
    SpotLogEntry log[MAX_SPOT_LOG];
    int logCount = 0;

    void logEvent(SpotLogType t, float now, int done, float heat) {
        if (logCount >= MAX_SPOT_LOG) return;   // record keeps the first 16 entries of the match
        log[logCount++] = SpotLogEntry{t, now, done, heat};
    }

    // call a spot. Returns false if the spot is empty or one is already running (finish or break
    // the active one first — a match has one called sequence at a time).
    bool callSpot(const Spot& s, float now) {
        if (s.stepCount <= 0 || s.stepCount > MAX_SPOT_STEPS || hasSpot) return false;
        active = s;
        active.calledAt = now;
        hasSpot = true;
        stepIndex = 0;
        heatBanked = 0.0f;
        logEvent(LOG_CALLED, now, 0, 0.0f);
        return true;
    }

    // ── PLANNED SPOTS (UVPW's form — the card is called before the match) ────────────────
    // The plan is a queue of up to 8 spots. Planning never starts a window: a planned
    // spot's clock starts when startPlannedSpot activates it. A planned spot that
    // completes hands off to the next planned one (the UE layer starts it — see
    // UBannonShotCaller::ReportMove); a planned spot that BREAKS does not auto-advance
    // (the plan is dead — the booker calls a fresh live spot, or restarts the plan).
    Spot planned[MAX_PLANNED_SPOTS];
    int  plannedCount = 0;

    // Queue a spot called before the match. Returns false if the plan is full or the
    // spot is empty / over 6 steps. The spot is marked planned so the log, the UI, and
    // the auto-advance can tell a planned spot from a live call.
    bool planSpot(const Spot& s) {
        if (s.stepCount <= 0 || s.stepCount > MAX_SPOT_STEPS || plannedCount >= MAX_PLANNED_SPOTS) return false;
        Spot p = s;
        p.planned = true;
        p.calledAt = 0.0f;   // the window starts at activation, not at planning
        planned[plannedCount++] = p;
        return true;
    }

    // Activate the next planned spot (at the bell, or after a planned spot completes).
    // Returns false when no spot is planned or one is already running.
    bool startPlannedSpot(float now) {
        if (plannedCount <= 0 || hasSpot) return false;
        Spot next = planned[0];
        for (int i = 1; i < plannedCount; ++i) planned[i - 1] = planned[i];
        --plannedCount;
        return callSpot(next, now);
    }

    // report a move that actually happened in the ring. kind/zone come from the move that
    // resolved; moveId is its move-library row id (or -1 if the caller doesn't track one).
    SpotReportResult reportMove(SpotStepKind kind, int moveId, SpotZone zone, float now, float impactVel) {
        SpotReportResult r{};
        r.chaos = chaos;
        if (!hasSpot) return r;

        // the window ran out: the spot dies unexecuted, same penalty as going off-script
        if (now - active.calledAt > active.windowSec) {
            heatBanked = 0.0f;
            chaos = std::min(1.0f, chaos + 0.15f);
            r.report = SPOT_BROKEN;
            r.chaos = chaos;
            logEvent(LOG_BROKEN_TIMEOUT, now, stepIndex, 0.0f);
            hasSpot = false;
            return r;
        }

        const SpotStep& want = active.steps[stepIndex];
        bool kindOk = (want.kind == STEP_ANY || want.kind == kind);
        bool zoneOk = (want.zone == ZONE_ANY || want.zone == zone);
        bool moveOk = (want.moveId < 0 || want.moveId == moveId);
        if (!kindOk || !zoneOk || !moveOk) {
            // improvising is allowed — it just costs the bonus and adds chaos
            heatBanked = 0.0f;
            chaos = std::min(1.0f, chaos + 0.25f);
            r.report = SPOT_BROKEN;
            r.chaos = chaos;
            logEvent(LOG_BROKEN_OFFSCRIPT, now, stepIndex, 0.0f);
            hasSpot = false;
            return r;
        }

        // the called step landed: bank heat scaled by how hard it actually hit
        float v = impactVel > MAX_BODY_VEL ? MAX_BODY_VEL : impactVel;
        float heat = 5.0f + v * 2.0f;
        heatBanked += heat;
        ++stepIndex;
        r.stepsDone = stepIndex;
        r.heatGained = heat;
        logEvent(LOG_STEP, now, stepIndex, heat);

        if (stepIndex >= active.stepCount) {
            // completed: the banked heat pays out plus a completion bonus, and the score
            // multiplier scales with the spot's length (longer call = bigger payoff)
            float bonus = 10.0f * (float)active.stepCount;
            r.report = SPOT_COMPLETED;
            r.heatGained = heatBanked + bonus;
            r.multiplier = 1.0f + 0.25f * (float)active.stepCount;
            logEvent(LOG_COMPLETED, now, stepIndex, r.heatGained);
            hasSpot = false;
            heatBanked = 0.0f;
            return r;
        }
        r.report = SPOT_STEP_HIT;
        return r;
    }

    // chaos decays slowly when the match runs clean — a broken spot is not a life sentence
    void decayChaos(float dt) {
        chaos = std::max(0.0f, chaos - 0.02f * dt);
    }
};

// ── AI booker: pick a spot for the match state ───────────────────────────────────────────────────
// Three built-in templates. The booker reads the room: a cold crowd gets the showboat spot
// (taunts wake a crowd up), a gassed wrestler gets the short spot, otherwise the corner
// punishment — the workhorse. `seed` breaks ties deterministically (no RNG in the laws).
inline Spot spotTemplate(int index) {
    Spot s{};
    s.windowSec = 20.0f;
    if (index == 0) {        // corner punishment: whip -> corner -> turnbuckle smash
        s.stepCount = 3;
        s.steps[0] = SpotStep{STEP_WHIP, ZONE_ANY, -1};
        s.steps[1] = SpotStep{STEP_CORNER, ZONE_CORNER, -1};
        s.steps[2] = SpotStep{STEP_TURNBUCKLE, ZONE_CORNER, -1};
    } else if (index == 1) { // high risk: rope run -> dive off the top
        s.stepCount = 2;
        s.steps[0] = SpotStep{STEP_ROPE_RUN, ZONE_ROPES, -1};
        s.steps[1] = SpotStep{STEP_DIVE, ZONE_TOP_ROPE, -1};
    } else {                 // showboat: strike -> taunt -> pin attempt
        s.stepCount = 3;
        s.steps[0] = SpotStep{STEP_STRIKE, ZONE_ANY, -1};
        s.steps[1] = SpotStep{STEP_TAUNT, ZONE_CENTER, -1};
        s.steps[2] = SpotStep{STEP_PIN, ZONE_CENTER, -1};
    }
    return s;
}

inline Spot suggestSpot(float crowdHeat01, float stam01, int seed) {
    int pick;
    if (crowdHeat01 < 0.3f)      pick = 2;              // cold crowd: showboat wakes it up
    else if (stam01 < 0.35f)     pick = 1;              // gassed: the short spot
    else                         pick = (seed % 2 == 0) ? 0 : 1;
    Spot s = spotTemplate(pick);
    s.caller = 1;                                       // the AI booker called it
    return s;
}

} // namespace bannon
