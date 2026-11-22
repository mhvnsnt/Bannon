#include "bannon_ragdoll.h"
#include "bannon_crowd.h"
#include "bannon_shotcaller.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

// W5 wiring pins: the exact native numbers the UE wiring in
// unreal/Source/BannonCore relies on. If the curves move, these fail LOUDLY
// instead of silently changing how a dodge or a grapple grab feels in-game.
//
//   - ABannonFighter::ExecuteReversal (Dodge) calls
//     ImpactBlendFromKinetic(1.6): the old flat ImpactBlend(0.2f) must keep
//     meaning "barely loosen the body".
//   - ABannonFighter::GrappleGrab calls ImpactBlendFromKinetic(30.0): the
//     old flat ImpactBlend(1.0f) was a full takeover for the hold; the curve
//     asymptotes to 1.0, so the finisher-level 30 lands at 0.95 — near-full
//     takeover, and the physics takeover underneath (SetAllBodiesBelowSimulatePhysics)
//     is what actually holds the body, so the 0.05 visual delta is not load-bearing.
//   - UBannonCombatResolver reads GetOutgoingDamageMult (hot room 1.10x) and
//     the GAS spot-bonus window reuses the same 1.10 ceiling — the crowd law
//     is the single home of that number.
//   - UBannonCombatResolver::MoveIdForRow feeds AKI AnimIds straight into
//     ShotCaller steps: a called step naming a real move id must match ONLY
//     that move, and -1 must match any move of the kind.

int main() {
    int fails = 0;

    // dodge: damage 1.6 -> ragdoll weight 0.20 (the old flat 0.2f)
    float dodge = ragdollWeightAfterImpact(1.6f);
    bool dodgeOk = std::fabs(dodge - 0.20f) < 0.01f;
    printf("[%s] dodge pin: damage 1.6 -> ragdoll weight %.3f (was flat 0.20)\n",
           dodgeOk ? "ok" : "FAIL", dodge);
    if (!dodgeOk) fails++;

    // grapple grab: damage 30 -> ragdoll weight 0.95 (near the old flat 1.0)
    float grab = ragdollWeightAfterImpact(30.0f);
    bool grabOk = std::fabs(grab - 0.95f) < 0.01f;
    printf("[%s] grab pin: damage 30 -> ragdoll weight %.3f (was flat 1.00)\n",
           grabOk ? "ok" : "FAIL", grab);
    if (!grabOk) fails++;

    // the two pins are far apart: a dodge must never read as a takeover
    bool apart = (grab - dodge) > 0.5f;
    printf("[%s] dodge (%.2f) vs grab (%.2f) differ by >0.5\n",
           apart ? "ok" : "FAIL", dodge, grab);
    if (!apart) fails++;

    // crowd law is the single home of the 1.10 damage ceiling (resolver + GAS spot bonus)
    CrowdMods hot = crowdPerformanceMods(1.0f, 1.0f);
    CrowdMods dead = crowdPerformanceMods(0.0f, 0.0f);
    bool ceiling = std::fabs(hot.damageMult - 1.10f) < 0.001f &&
                   std::fabs(dead.damageMult - 0.95f) < 0.001f &&
                   std::fabs(hot.crowdFavor - 1.0f) < 0.001f &&
                   std::fabs(dead.crowdFavor - 0.0f) < 0.001f;
    printf("[%s] crowd damage ceiling 1.10x hot / 0.95x dead; crowdFavor 1.0 / 0.0\n",
           ceiling ? "ok" : "FAIL");
    if (!ceiling) fails++;

    // ShotCaller move-id matching: a named move id matches ONLY that move;
    // -1 matches any move of the kind (the 2K-library case until row ids land)
    ShotCaller sc{};
    Spot s{};
    s.stepCount = 1;
    s.steps[0] = SpotStep{STEP_STRIKE, ZONE_ANY, 1234};  // an AKI AnimId
    s.windowSec = 20.0f;
    sc.callSpot(s, 0.0f);
    SpotReportResult wrong = sc.reportMove(STEP_STRIKE, 9999, ZONE_CENTER, 1.0f, 2.0f);
    bool wrongBreaks = (wrong.report == SPOT_BROKEN);
    printf("[%s] named move id: wrong AnimId breaks the spot\n", wrongBreaks ? "ok" : "FAIL");
    if (!wrongBreaks) fails++;

    ShotCaller sc2{};
    sc2.callSpot(s, 0.0f);
    SpotReportResult right = sc2.reportMove(STEP_STRIKE, 1234, ZONE_CENTER, 1.0f, 2.0f);
    bool rightCompletes = (right.report == SPOT_COMPLETED);
    printf("[%s] named move id: matching AnimId completes the spot\n", rightCompletes ? "ok" : "FAIL");
    if (!rightCompletes) fails++;

    ShotCaller sc3{};
    Spot sAny{};
    sAny.stepCount = 1;
    sAny.steps[0] = SpotStep{STEP_STRIKE, ZONE_ANY, -1};  // any move of the kind
    sAny.windowSec = 20.0f;
    sc3.callSpot(sAny, 0.0f);
    SpotReportResult any = sc3.reportMove(STEP_STRIKE, -1, ZONE_CENTER, 1.0f, 2.0f);
    bool anyCompletes = (any.report == SPOT_COMPLETED);
    printf("[%s] move id -1: any strike of the kind completes the step\n", anyCompletes ? "ok" : "FAIL");
    if (!anyCompletes) fails++;

    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
