#include "bannon_rig.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

int main() {
    int fails = 0;

    // P4 acceptance: identical move at low vs. high kinetic multiplier shows visibly
    // different ragdoll takeover. The blend-weight curve, recorded:
    //   damage  0 -> motor 1.00 (no give)      ragdoll weight 0.00
    //   damage  2 -> motor 0.74                 ragdoll weight 0.26
    //   damage  6 -> motor 0.35 (the old flat constant, preserved as the reference point)
    //   damage 12 -> motor 0.16                 ragdoll weight 0.84
    //   damage 30 -> motor 0.05 (near-limp)     ragdoll weight 0.95
    float b0 = motorBlendAfterImpact(0.0f);
    float b2 = motorBlendAfterImpact(2.0f);
    float b6 = motorBlendAfterImpact(6.0f);
    float b12 = motorBlendAfterImpact(12.0f);
    float b30 = motorBlendAfterImpact(30.0f);
    printf("[info] blend curve: dmg 0->%.2f  2->%.2f  6->%.2f  12->%.2f  30->%.2f\n", b0, b2, b6, b12, b30);
    bool curve = (std::fabs(b0 - 1.0f) < 0.001f && std::fabs(b6 - 0.35f) < 0.01f &&
                  b30 < 0.1f && b0 > b2 && b2 > b6 && b6 > b12 && b12 > b30);
    printf("[%s] blend curve: monotonic, reference hit (6) still 0.35, finisher (30) near-limp\n",
           curve ? "ok" : "FAIL");
    if (!curve) fails++;

    // UE convention is the inverse: ragdoll weight 0 = animation, 1 = full ragdoll
    bool inverse = (std::fabs(ragdollWeightAfterImpact(6.0f) - (1.0f - b6)) < 0.001f &&
                    ragdollWeightAfterImpact(0.0f) == 0.0f);
    printf("[%s] ragdoll weight is the exact inverse of motor blend\n", inverse ? "ok" : "FAIL");
    if (!inverse) fails++;

    // applyHit now drives the blend from the impact: same joint, same impulse, light vs.
    // heavy damage -> different takeover, and both recover back to full motor control
    Ragdoll light, heavy;
    light.init(); heavy.init();
    light.applyHit(J_HAR, Vec3(-3.0f, 1.0f, 0.0f), 2.0f);
    heavy.applyHit(J_HAR, Vec3(-3.0f, 1.0f, 0.0f), 30.0f);
    bool differs = (std::fabs(light.joints[J_HAR].blend - heavy.joints[J_HAR].blend) > 0.5f);
    printf("[%s] applyHit blend: light hit %.2f vs heavy hit %.2f\n",
           differs ? "ok" : "FAIL", light.joints[J_HAR].blend, heavy.joints[J_HAR].blend);
    if (!differs) fails++;

    for (int f = 0; f < 240; ++f) { light.step(); heavy.step(); }
    bool recovered = (std::fabs(light.joints[J_HAR].blend - 1.0f) < 0.001f &&
                      std::fabs(heavy.joints[J_HAR].blend - 1.0f) < 0.001f);
    printf("[%s] both limbs recover to full motor control\n", recovered ? "ok" : "FAIL");
    if (!recovered) fails++;

    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
