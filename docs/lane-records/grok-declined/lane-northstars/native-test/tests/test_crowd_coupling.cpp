#include "bannon_crowd.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

int main() {
    int fails = 0;

    // P8 acceptance: identical wrestler, high vs. low crowd energy, measured stat delta.
    // Dead room (0,0): regen 0.80x, damage 0.95x, kickout +0.00. Arena on its feet (1,1):
    // regen 1.40x, damage 1.10x, kickout +0.15.
    CrowdMods dead = crowdPerformanceMods(0.0f, 0.0f);
    CrowdMods hot = crowdPerformanceMods(1.0f, 1.0f);
    bool delta = (std::fabs(dead.staminaRegenMult - 0.8f) < 0.001f &&
                  std::fabs(hot.staminaRegenMult - 1.4f) < 0.001f &&
                  std::fabs(dead.damageMult - 0.95f) < 0.001f &&
                  std::fabs(hot.damageMult - 1.10f) < 0.001f &&
                  std::fabs(dead.kickoutBonus - 0.0f) < 0.001f &&
                  std::fabs(hot.kickoutBonus - 0.15f) < 0.001f);
    printf("[%s] dead room: regen %.2fx dmg %.2fx kick +%.2f | hot room: regen %.2fx dmg %.2fx kick +%.2f\n",
           delta ? "ok" : "FAIL",
           dead.staminaRegenMult, dead.damageMult, dead.kickoutBonus,
           hot.staminaRegenMult, hot.damageMult, hot.kickoutBonus);
    if (!delta) fails++;

    // the modifiers are small and bounded — a hot crowd is an edge, not a god mode
    CrowdMods mid = crowdPerformanceMods(0.5f, 0.5f);
    bool bounded = (mid.staminaRegenMult > 1.0f && mid.staminaRegenMult < 1.4f &&
                    mid.damageMult > 1.0f && mid.damageMult < 1.1f);
    printf("[%s] mid crowd sits between the poles (regen %.2fx, dmg %.2fx)\n",
           bounded ? "ok" : "FAIL", mid.staminaRegenMult, mid.damageMult);
    if (!bounded) fails++;

    // crowd favor is the shared 0..1 currency (the KoC2 "please the crowd" value)
    bool favor = (std::fabs(dead.crowdFavor - 0.0f) < 0.001f &&
                  std::fabs(hot.crowdFavor - 1.0f) < 0.001f &&
                  std::fabs(mid.crowdFavor - 0.5f) < 0.001f);
    printf("[%s] crowdFavor 0.0 / 0.5 / 1.0 across dead / mid / hot\n", favor ? "ok" : "FAIL");
    if (!favor) fails++;

    // the kickout that decides a match: hp 0.20 + stam 0.10 -> reserve 0.15, need 0.18.
    // In a dead room he stays down; with the arena standing, the crowd lifts him out.
    KickoutResult staysDown = pinKickoutCrowd(0.2f, 0.1f, 2.0f, 1.0f, 0.0f, 0.0f);
    KickoutResult getsUp = pinKickoutCrowd(0.2f, 0.1f, 2.0f, 1.0f, 1.0f, 1.0f);
    bool comeback = (!staysDown.escaped && getsUp.escaped && getsUp.burstVel > 0.0f);
    printf("[%s] same pin, same wrestler: dead room stays down, hot room kicks out (burst %.2f m/s)\n",
           comeback ? "ok" : "FAIL", getsUp.burstVel);
    if (!comeback) fails++;

    // inputs clamp — garbage in, bounded numbers out
    CrowdMods wild = crowdPerformanceMods(5.0f, -3.0f);
    bool clamped = (wild.staminaRegenMult >= 0.8f && wild.staminaRegenMult <= 1.4f &&
                    wild.crowdFavor >= 0.0f && wild.crowdFavor <= 1.0f);
    printf("[%s] out-of-range crowd inputs clamp to the table\n", clamped ? "ok" : "FAIL");
    if (!clamped) fails++;

    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
