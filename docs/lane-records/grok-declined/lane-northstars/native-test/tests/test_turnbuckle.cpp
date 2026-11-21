#include "bannon_turnbuckle.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

int main() {
    int fails = 0;

    // P3 acceptance: padded vs. exposed is measurably different — exposed lands 4x the
    // padded hit at the same speed (2.2 / 0.55). Impact 3.0 m/s, 100 kg body.
    float padded = turnbuckleDamage(3.0f, 100.0f, false);
    float exposed = turnbuckleDamage(3.0f, 100.0f, true);
    bool diff = (std::fabs(padded - 4.95f) < 0.01f && std::fabs(exposed - 19.8f) < 0.01f &&
                 std::fabs(exposed / padded - 4.0f) < 0.01f);
    printf("[%s] padded %.2f vs exposed %.2f (4x) at 3 m/s / 100 kg\n",
           diff ? "ok" : "FAIL", padded, exposed);
    if (!diff) fails++;

    // damage scales with impact velocity — a whip lands harder than a shove
    float soft = turnbuckleDamage(1.0f, 100.0f, true);
    float hard = turnbuckleDamage(3.0f, 100.0f, true);
    bool scales = (hard > soft * 2.0f);
    printf("[%s] damage scales with velocity: %.2f @1 m/s vs %.2f @3 m/s\n",
           scales ? "ok" : "FAIL", soft, hard);
    if (!scales) fails++;

    // deformation accumulates per smash; past 0.8 the pad hangs loose and the corner
    // counts as exposed even without anyone peeling the pad off
    TurnbuckleSet set;
    float deform = 0.0f;
    for (int i = 0; i < 4; ++i) deform = deformationAfterHit(deform, 3.0f);
    set.corners[CORNER_NE].deformation = deform;
    bool loose = (padKnockedLoose(deform) && set.isExposed(CORNER_NE) && !set.isExposed(CORNER_NW));
    printf("[%s] 4 smashes: deform %.2f, pad loose, corner reads exposed\n",
           loose ? "ok" : "FAIL", deform);
    if (!loose) fails++;

    // expose / reset round-trips per corner
    set.expose(CORNER_SW);
    bool exposedFlag = set.isExposed(CORNER_SW);
    set.reset(CORNER_SW);
    bool resetOk = (!set.isExposed(CORNER_SW) && set.corners[CORNER_SW].deformation == 0.0f);
    printf("[%s] expose + reset round-trips\n", (exposedFlag && resetOk) ? "ok" : "FAIL");
    if (!(exposedFlag && resetOk)) fails++;

    // exposed steel at real speed is a bleed risk; padded is not
    bool bleed = turnbuckleBleedRisk(true, 3.0f) && !turnbuckleBleedRisk(false, 3.0f) &&
                 !turnbuckleBleedRisk(true, 1.0f);
    printf("[%s] bleed risk only on exposed steel at speed\n", bleed ? "ok" : "FAIL");
    if (!bleed) fails++;

    // corner-trap escape: a fresh wrestler mashing escapes in ~0.7s; a gassed one takes ~1.5s
    float fresh = 0.0f, gassed = 0.0f;
    bool freshOut = false, gassedOut = false;
    for (int i = 0; i < 80; ++i) {   // 80 x 0.01s = 0.8s of mashing
        if (!freshOut) freshOut = cornerEscapeStep(fresh, 1.0f, 1.0f, 0.01f);
        if (!gassedOut) gassedOut = cornerEscapeStep(gassed, 1.0f, 0.1f, 0.01f);
    }
    bool staminaMatters = (freshOut && !gassedOut);
    printf("[%s] escape in 0.8s of mashing: fresh %s, gassed %s\n",
           staminaMatters ? "ok" : "FAIL", freshOut ? "out" : "stuck", gassedOut ? "out" : "stuck");
    if (!staminaMatters) fails++;

    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
