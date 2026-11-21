#include "bannon_shotcaller.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

int main() {
    int fails = 0;

    // P1 acceptance: calling a 3-move spot and executing it in order yields a visible
    // heat/multiplier gain vs. the same moves uncalled.
    ShotCaller sc;
    Spot spot = spotTemplate(0);   // whip -> corner -> turnbuckle smash
    bool called = sc.callSpot(spot, 0.0f);
    printf("[%s] call spot accepted\n", called ? "ok" : "FAIL");
    if (!called) fails++;

    SpotReportResult r1 = sc.reportMove(STEP_WHIP, -1, ZONE_ANY, 1.0f, 2.0f);
    SpotReportResult r2 = sc.reportMove(STEP_CORNER, -1, ZONE_CORNER, 3.0f, 2.0f);
    SpotReportResult r3 = sc.reportMove(STEP_TURNBUCKLE, -1, ZONE_CORNER, 5.0f, 2.0f);
    // step heat = 5 + 2*2 = 9 each (27 banked) + completion bonus 10*3 = 30 -> 57 total
    // multiplier = 1 + 0.25*3 = 1.75
    bool complete = (r1.report == SPOT_STEP_HIT && r2.report == SPOT_STEP_HIT &&
                     r3.report == SPOT_COMPLETED && std::fabs(r3.multiplier - 1.75f) < 0.001f &&
                     std::fabs(r3.heatGained - 57.0f) < 0.01f);
    printf("[%s] 3-step spot completes: heat=%.1f (vs 0 uncalled) mult=%.2f\n",
           complete ? "ok" : "FAIL", r3.heatGained, r3.multiplier);
    if (!complete) fails++;

    // the same three moves with no spot called: no heat, no multiplier
    ShotCaller bare;
    SpotReportResult b1 = bare.reportMove(STEP_WHIP, -1, ZONE_ANY, 1.0f, 2.0f);
    SpotReportResult b2 = bare.reportMove(STEP_CORNER, -1, ZONE_CORNER, 3.0f, 2.0f);
    SpotReportResult b3 = bare.reportMove(STEP_TURNBUCKLE, -1, ZONE_CORNER, 5.0f, 2.0f);
    bool noBonus = (b1.report == SPOT_NO_SPOT && b2.report == SPOT_NO_SPOT && b3.report == SPOT_NO_SPOT &&
                    b3.heatGained == 0.0f && b3.multiplier == 1.0f);
    printf("[%s] same moves uncalled: heat=0 mult=1.0\n", noBonus ? "ok" : "FAIL");
    if (!noBonus) fails++;

    // going off-script mid-spot forfeits the banked bonus and raises chaos
    ShotCaller off;
    off.callSpot(spotTemplate(0), 0.0f);
    off.reportMove(STEP_WHIP, -1, ZONE_ANY, 1.0f, 2.0f);
    SpotReportResult br = off.reportMove(STEP_DIVE, -1, ZONE_TOP_ROPE, 2.0f, 3.0f);
    bool broken = (br.report == SPOT_BROKEN && br.heatGained == 0.0f && br.chaos > 0.2f);
    printf("[%s] off-script breaks spot: chaos=%.2f heat forfeited\n", broken ? "ok" : "FAIL", br.chaos);
    if (!broken) fails++;

    // a spot left unexecuted past its window times out the same way
    ShotCaller late;
    late.callSpot(spotTemplate(1), 0.0f);
    SpotReportResult to = late.reportMove(STEP_ROPE_RUN, -1, ZONE_ROPES, 25.0f, 2.0f);
    bool timedOut = (to.report == SPOT_BROKEN && to.chaos > 0.1f);
    printf("[%s] window timeout breaks spot (25s > 20s window)\n", timedOut ? "ok" : "FAIL");
    if (!timedOut) fails++;

    // a specific move id is required when the step names one — wrong move, same kind, breaks
    ShotCaller specific;
    Spot named{}; named.stepCount = 1; named.windowSec = 20.0f;
    named.steps[0] = SpotStep{STEP_STRIKE, ZONE_ANY, 42};   // move-library row 42
    specific.callSpot(named, 0.0f);
    SpotReportResult wrong = specific.reportMove(STEP_STRIKE, 7, ZONE_ANY, 1.0f, 2.0f);
    bool idMatters = (wrong.report == SPOT_BROKEN);
    printf("[%s] named-move step rejects the wrong move id\n", idMatters ? "ok" : "FAIL");
    if (!idMatters) fails++;

    // the AI booker reads the room: cold crowd -> showboat, gassed -> short spot
    Spot cold = suggestSpot(0.1f, 1.0f, 0);
    Spot gassed = suggestSpot(0.8f, 0.2f, 0);
    bool booker = (cold.steps[1].kind == STEP_TAUNT && gassed.stepCount == 2 &&
                   cold.caller == 1 && gassed.caller == 1);
    printf("[%s] AI booker: cold crowd gets showboat (taunt), gassed gets short spot\n", booker ? "ok" : "FAIL");
    if (!booker) fails++;

    // the match record logs calls, steps, and the completion
    bool logged = (sc.logCount >= 5 && sc.log[0].type == LOG_CALLED &&
                   sc.log[sc.logCount - 1].type == LOG_COMPLETED);
    printf("[%s] match record: %d entries, called -> ... -> completed\n", logged ? "ok" : "FAIL", sc.logCount);
    if (!logged) fails++;

    // chaos decays on a clean match — a broken spot is not a life sentence
    float before = off.chaos;
    off.decayChaos(10.0f);
    bool decayed = (off.chaos < before);
    printf("[%s] chaos decays: %.2f -> %.2f over 10s\n", decayed ? "ok" : "FAIL", before, off.chaos);
    if (!decayed) fails++;

    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
