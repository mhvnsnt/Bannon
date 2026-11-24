// S5 physics wire-up pins (verify-and-complete lane S5): one check per new law —
// Body Description mass/reach, Condition, the counter formula, the kickout mash,
// botch gates, the weld grab + lift-by-force, impulse-KO + velocity damage, the rope
// verlet sim + over-the-top detection, the safety governors, and the animation<->ragdoll
// state switch with the torque-authority dial. Every expected value is computed from
// the cited source formula (see docs/physics/S5_PHYSICS_DESIGN.md §7 for the worked
// examples); HFF-sourced constants are marked [HFF-PROVISIONAL] in the headers.
#include "bannon_body.h"
#include "bannon_condition.h"
#include "bannon_counter.h"
#include "bannon_kickout.h"
#include "bannon_botch.h"
#include "bannon_grab.h"
#include "bannon_ko.h"
#include "bannon_rope.h"
#include "bannon_safety.h"
#include "bannon_stateswitch.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

static bool near(float a, float b, float tol = 1e-3f) { return std::fabs(a - b) <= tol; }

int main() {
    int fails = 0;

    // --- BODY DESCRIPTION: 15 parts, density x volume mass, POIs, reach/height/core ---
    {
        BodyDescription b = referenceBodyDescription();
        bool ok = RAGDOLL_PART_COUNT == 15 && BODY_POI_COUNT == 146;
        ok = ok && near(b.massOf(PART_HIPS), 20.5765f, 0.001f);
        ok = ok && near(b.totalMassKg(), 57.5902f, 0.01f);
        ok = ok && near(b.reachM(), 0.77f, 0.001f);
        ok = ok && near(b.heightM(), 1.82f, 0.001f);
        Vec3 core = b.corePosition();
        ok = ok && near(core.y, 1.25f, 0.001f);
        ok = ok && ragdollPartForJoint(J_PELVIS) == PART_HIPS
               && ragdollPartForJoint(J_CHEST) == PART_SPINE
               && ragdollPartForJoint(J_HAL) == PART_HAND_L
               && ragdollPartForJoint(J_KNR) == PART_LOWER_LEG_R;
        ok = ok && partColliderShape(PART_HIPS) == SHAPE_BOX
               && partColliderShape(PART_UPPER_ARM_L) == SHAPE_CYLINDER
               && partColliderShape(PART_FOOT_R) == SHAPE_BOX;
        ok = ok && near(grappleRangeM(0.77f, 0.77f), 1.4399f, 0.001f);
        printf("[%s] body: 15 parts, 146 POIs, hips %.4f kg, total %.4f kg, reach %.2f m, grapple range %.4f m\n",
               ok ? "ok" : "FAIL", b.massOf(PART_HIPS), b.totalMassKg(), b.reachM(), grappleRangeM(0.77f, 0.77f));
        if (!ok) fails++;
    }

    // --- CONDITION: the combined coefficient + momentum + energy gates + dizziness ---
    {
        FighterStats fresh{1.0f, 1.0f, 0.0f};
        FighterStats wreckedHot{0.2f, 0.1f, 0.8f};   // momentum 0.8 -> 0.9 normalized
        FighterStats wreckedCold{0.2f, 0.1f, -0.8f}; // momentum -0.8 -> 0.1 normalized
        bool ok = near(condition(fresh, COND_COUNTER), 0.875f)
               && near(condition(wreckedHot, COND_COUNTER), 0.325f)
               && near(condition(wreckedCold, COND_COUNTER), 0.125f);
        // high momentum alleviates low health/tiredness: same body, hot vs cold
        ok = ok && condition(wreckedHot, COND_COUNTER) > condition(wreckedCold, COND_COUNTER);
        ok = ok && near(momentumDelta(MOM_STRIKE, 0.5f), 0.06f)
               && near(momentumDelta(MOM_BOTCH, 0.5f), -0.15f);
        ok = ok && near(momentumDecay(0.5f, 10.0f, 0.5f), 0.3f);
        ok = ok && near(effectiveSkill(0.5f, 1.0f), 0.6f)
               && near(effectiveSkill(0.5f, -1.0f), 0.4f);
        ok = ok && near(energyRegenMultiplier(1.0f, 0.0f, false, false), 1.0f)
               && near(energyRegenMultiplier(0.0f, -1.0f, false, false), 0.375f)
               && near(energyRegenMultiplier(1.0f, 0.0f, true, false), 1.5f);
        ok = ok && canDodge(0.10f) && !canDodge(0.09f) && !canDrag(0.10f) && canDrag(0.15f)
               && blockHolds(0.5f, 0.3f) && !blockHolds(0.2f, 0.3f);
        ok = ok && near(dizzinessAfterHit(4.0f, 8.0f, DMG_HEAVY), 5.0f)
               && near(dizzinessAfterHit(7.0f, 8.0f, DMG_HEAVY), 8.0f)   // capped at reset
               && near(dizzinessAfterHit(4.0f, 8.0f, DMG_WEAK), 4.0f);   // weak never touches it
        printf("[%s] condition: fresh %.3f, wrecked-hot %.3f, wrecked-cold %.3f\n", ok ? "ok" : "FAIL",
               condition(fresh, COND_COUNTER), condition(wreckedHot, COND_COUNTER), condition(wreckedCold, COND_COUNTER));
        if (!ok) fails++;
    }

    // --- COUNTER FORMULA: CPW's published formula, exact (S2 §9) ---
    {
        CounterInputs perfect{0.0f, 1, 1.0f, 1.0f, 0.5f, false, 1.0f};
        CounterInputs worst{1.0f, 5, 0.0f, 0.0f, 1.0f, true, 1.0f};
        CounterInputs mid{0.1f, 2, 0.5f, 0.5f, 0.5f, true, 1.0f};
        CounterInputs nearPerfect{0.05f, 1, 1.0f, 1.0f, 0.5f, false, 1.0f};
        bool ok = near(counterSuccessChance(perfect), 0.75f)          // max: everything perfect
               && near(counterSuccessChance(worst), 0.02f)            // min: everything wrong
               && near(counterSuccessChance(mid), 0.30178f, 0.0005f)  // worked example
               && near(counterSuccessChance(nearPerfect), 0.69387f, 0.0005f);
        ok = ok && near(counterTimingBias(0.125f), 0.60653f, 0.0005f)
               && near(counterMashBias(3), 0.81f)
               && near(counterMomentumBias(1.0f, 1.0f), 0.94444f, 0.0005f);
        ok = ok && counterRollSucceeds(0.5f, 0.49f) && !counterRollSucceeds(0.5f, 0.5f);
        // energy test: countering a man twice your weight costs twice the base
        ok = ok && near(counterEnergyCost(0.10f, 100.0f, 200.0f), 0.20f)
               && near(counterEnergyCost(0.10f, 100.0f, 50.0f), 0.05f)
               && !counterEnergyTest(0.15f, 0.20f) && counterEnergyTest(0.25f, 0.20f);
        // Irish Whip from a lock-up: +10%, capped at the 75% ceiling
        ok = ok && near(counterChanceWithWhipBonus(0.70f, true), 0.75f)
               && near(counterChanceWithWhipBonus(0.30f, true), 0.40f)
               && near(counterChanceWithWhipBonus(0.30f, false), 0.30f);
        // chain wrestling window: fresh+skilled wide, wrecked novice a sliver
        ok = ok && near(chainWindowWidth(1.0f, 1.0f), 0.85f)
               && near(chainWindowWidth(0.0f, 0.0f), 0.15f)
               && near(chainWindowWidth(0.5f, 0.5f), 0.50f);
        printf("[%s] counter: perfect %.2f, worst %.2f, mid %.5f, near-perfect %.5f\n", ok ? "ok" : "FAIL",
               counterSuccessChance(perfect), counterSuccessChance(worst),
               counterSuccessChance(mid), counterSuccessChance(nearPerfect));
        if (!ok) fails++;
    }

    // --- KICKOUT MASH: 8 taps/s cap, Condition-based presses, mash feeds the burst ---
    {
        bool ok = kickoutPressesNeeded(1.0f) == 6 && kickoutPressesNeeded(0.5f) == 15
               && kickoutPressesNeeded(0.0f) == 24 && kickoutPressesNeeded(0.875f) == 8;
        KickoutMash m;
        m.begin(0.5f);   // 15 presses needed
        // 20 taps at 0.1 s intervals: only every other one registers (0.125 s minimum)
        int registered = 0;
        for (int i = 0; i < 20; ++i) if (m.tap(i * 0.1f)) ++registered;
        ok = ok && registered == 10 && !m.complete();
        // 5 more at legal spacing complete it
        for (int i = 0; i < 5; ++i) m.tap(2.0f + i * 0.2f);
        ok = ok && m.complete() && near(m.progress01(), 1.0f);
        // the mash feeds the kinetic burst: a gassed wrestler (reserve 0.10) cannot kick
        // out bare (need 0.18), but a full mash lifts the reserve to 0.40 and escapes
        KickoutResult bare = pinKickout(0.1f, 0.1f, 1.0f, 1.0f);
        KickoutResult mashed = pinKickoutWithMash(0.1f, 0.1f, 1.0f, 1.0f, 1.0f);
        ok = ok && !bare.escaped && mashed.escaped && near(mashed.burstVel, 1.52f, 0.01f);
        ok = ok && !pinAllowed(1.0f) && pinAllowed(0.99f);   // no pins at full health
        ok = ok && near(submissionResistWithMash(0.5f, 1.0f), 0.75f)
               && submissionRopeBreak(0.5f) && !submissionRopeBreak(0.7f)
               && submissionHolderExhausted(0.01f) && !submissionHolderExhausted(0.5f);
        printf("[%s] kickout: presses 6/15/24, 20 fast taps -> %d registered, mash escapes (burst %.2f)\n",
               ok ? "ok" : "FAIL", registered, mashed.burstVel);
        if (!ok) fails++;
    }

    // --- BOTCH GATES: skill, rope-run, springboard — all low, all-ragdoll on failure ---
    {
        bool ok = near(skillBotchChance(0.5f, 70.0f, 0.0f), 0.10f)
               && near(skillBotchChance(0.8f, 70.0f, 0.0f), 0.0f)     // meets the requirement
               && near(skillBotchChance(0.5f, 70.0f, 1.0f), 0.05f);   // momentum helps
        ok = ok && near(ropeRunBotchChance(0.0f), 0.35f)
               && near(ropeRunBotchChance(0.125f), 0.175f)
               && near(ropeRunBotchChance(0.25f), 0.0f)
               && near(springboardBotchChance(0.0f), 0.40f);
        BotchCheck b1 = evaluateBotch(BOTCH_SKILL, 0.10f, 0.05f, 0.5f);
        BotchCheck b2 = evaluateBotch(BOTCH_SKILL, 0.10f, 0.15f, 0.5f);
        ok = ok && b1.botched && b1.allRagdoll && near(b1.momentumLoss, 0.15f) && !b2.botched;
        printf("[%s] botch: skill 50 vs 70 = %.2f, rope-run empty = %.2f, botch = all-ragdoll\n",
               ok ? "ok" : "FAIL", skillBotchChance(0.5f, 70.0f, 0.0f), ropeRunBotchChance(0.0f));
        if (!ok) fails++;
    }

    // --- WELD GRAB + LIFT-BY-FORCE + THROW ---
    {
        bool ok = near(GRAB_BREAK_FORCE_N, 20000.0f) && near(GRAB_MAX_HAND_CHEST_DIST_M, 2.45f);
        ok = ok && near(grabRegrabDelaySec(0.0f), 0.10f)
               && near(grabRegrabDelaySec(40.0f), 0.17f)
               && near(grabRegrabDelaySec(80.0f), 0.24f);
        // anti-mat: standing, static floor, normal facing away -> blocked; human -> allowed
        ok = ok && !grabAntiMatAllows(true, false, false, true, 0.5f, 0.3f)
               && grabAntiMatAllows(true, false, false, true, 0.8f, 0.3f)
               && grabAntiMatAllows(true, true, false, true, 0.0f, 0.0f)
               && grabAntiMatAllows(false, false, false, true, 0.0f, 0.0f);
        ok = ok && near(grabDrainPerSec(GRAB_DRAIN_SLOW), 5.0f)
               && near(grabDrainPerSec(GRAB_DRAIN_FAST), 50.0f)
               && near(grabDrainPerSec(GRAB_PERMANENT), 0.0f);
        LiftForce f1 = liftForceFor(100.0f, 0.0f, 1.0f);
        LiftForce f2 = liftForceFor(50.0f, 1.0f, 0.5f);
        ok = ok && near(f1.pushN, 200.0f) && near(f1.liftN, 500.0f);
        ok = ok && near(f2.pushN, 75.0f) && near(f2.liftN, 93.75f);
        ok = ok && near(liftMassFactor(0.0f), 0.5f) && near(liftMassFactor(100.0f), 1.0f)
               && near(liftDistanceFalloff(1.0f), 0.5f);
        Vec3 tv = throwReleaseVelocity(Vec3(2, 0, 0), Vec3(1, 0, 0), Vec3(0, 0, 1), 500.0f, 100.0f);
        ok = ok && near(tv.x, 3.0f) && near(tv.z, 5.0f);
        printf("[%s] grab: break %.0f N, regrab 0.10/0.17/0.24 s, lift 200/500 N, throw (3,0,5)\n",
               ok ? "ok" : "FAIL", GRAB_BREAK_FORCE_N);
        if (!ok) fails++;
    }

    // --- KO: velocity damage, impulse threshold, two-trigger down, recovery ramps ---
    {
        bool ok = near(velocityDamage(5.0f, 1.0f, DMG_PART_CHEST, DMG_TYPE_PUNCH), 6.0f)   // the reference hit
               && near(velocityDamage(5.0f, 1.0f, DMG_PART_HEAD, DMG_TYPE_PUNCH), 7.5f)   // weak point 1.25x
               && near(velocityDamage(8.0f, 1.0f, DMG_PART_HEAD, DMG_TYPE_DIVING_HEADBUTT), 26.25f)
               && near(velocityDamage(0.8f, 1.0f, DMG_PART_CHEST, DMG_TYPE_PUNCH), 0.0f); // below the 1 m/s floor
        KOImpulseWindow w;
        ok = ok && !w.feed(20.0f) && w.feed(15.0f);   // two-frame window: 20 + 15 = 35 > 30
        KOImpulseWindow w2;
        ok = ok && !w2.feed(20.0f) && !w2.feed(0.0f) && !w2.feed(15.0f);  // window slides: no KO
        ok = ok && near(koImpulsePartMultiplier(DMG_PART_HEAD), 2.0f)
               && near(koImpulsePartMultiplier(DMG_PART_CHEST), 1.0f)
               && near(koImpulsePartMultiplier(DMG_PART_LIMB), 0.0f);
        ok = ok && koSpikeTriggers(20.1f) && !koSpikeTriggers(20.0f);  // strictly more than 40 poise
        KnockoutState ko;
        ko.knockOut();
        ok = ok && near(ko.downTimeLeftSec, 3.0f);   // 1st KO = 3 s
        ok = ok && ko.tick(3.0f, 0.0f);              // wakes at the timer
        ko.knockOut();
        ok = ok && near(ko.downTimeLeftSec, 4.0f);   // 2nd KO = 4 s
        ko.tick(4.0f, 0.0f);
        ko.knockOut(); ko.tick(5.0f, 0.0f);
        ko.knockOut();
        ok = ok && near(ko.downTimeLeftSec, 6.0f);   // 4th KO = 6 s (cap)
        ko.tick(6.0f, 0.0f);
        ko.tick(60.0f, 0.0f);                        // 60 s awake fully resets the escalation
        ko.knockOut();
        ok = ok && near(ko.downTimeLeftSec, 3.0f);
        // mashing wakes faster: 3 s down time, full mash ticks at 2x
        KnockoutState ko2;
        ko2.knockOut();
        ok = ok && !ko2.tick(1.0f, 1.0f) && ko2.tick(1.0f, 1.0f);  // woke in 2 s, not 3
        ok = ok && near(ko2.postWakeDamageMultiplier(), 0.0f);     // hard invuln at wake
        ko2.tick(3.0f, 0.0f);
        ok = ok && near(ko2.postWakeDamageMultiplier(), 0.5f);     // fading back
        ko2.tick(1.0f, 0.0f);
        ok = ok && near(ko2.postWakeDamageMultiplier(), 1.0f);
        ok = ok && near(koTonusRamp(0.5f), 0.5f) && near(koTonusRamp(1.5f), 1.0f)
               && near(koLiftRamp(1.5f), 0.5f) && near(koLiftRamp(3.0f), 1.0f);
        printf("[%s] ko: vel-dmg ref 6.0, impulse window 20+15 KOs, down 3/4/6 s, mash wakes in 2 s\n",
               ok ? "ok" : "FAIL");
        if (!ok) fails++;
    }

    // --- ROPE: verlet length conservation, sag, over-the-top, hold-on chances ---
    {
        VerletRope taut;
        taut.init(Vec3(0, 2, 0), Vec3(6, 2, 0));   // 6 m span, rest 5.88 m (taut)
        for (int i = 0; i < 120; ++i) taut.step(FIXED_DT);
        bool ok = near(taut.totalLengthM(), 6.0f, 0.03f) && taut.midSagM() < 0.05f;
        VerletRope slack;
        slack.init(Vec3(0, 2, 0), Vec3(6, 2, 0));
        slack.restLenM = 0.65f;   // rest 6.5 m > 6 m span: a hanging rope sags
        for (int i = 0; i < 240; ++i) slack.step(FIXED_DT);
        ok = ok && near(slack.totalLengthM(), 6.5f, 0.065f) && slack.midSagM() > 0.1f;
        ok = ok && ROPE_SEGMENTS == 10 && near(ROPE_JOINT_LIMIT_DEG, 20.0f);
        OverTopTracker ot;
        ok = ok && !ot.update(2.1f, 2.0f, false, 0.1f);   // past the plane, not yet confirmed
        ok = ok && !ot.update(2.1f, 2.0f, false, 0.1f);
        ok = ok && ot.update(2.1f, 2.0f, false, 0.1f);    // 0.3 s past -> confirmed
        OverTopTracker ot2;
        ok = ok && !ot2.update(1.5f, 2.0f, true, 0.1f);   // animation confirms, still needs the window
        ok = ok && ot2.update(1.5f, 2.0f, true, 0.2f);
        ok = ok && near(ropeHoldOnChance(false), 0.25f) && near(ropeHoldOnChance(true), 0.70f)
               && near(cornerStopChance(false), 0.30f) && near(cornerStopChance(true), 0.70f);
        printf("[%s] rope: taut len %.3f m sag %.3f m, slack len %.3f m sag %.3f m, over-top needs 0.25 s\n",
               ok ? "ok" : "FAIL", taut.totalLengthM(), taut.midSagM(), slack.totalLengthM(), slack.midSagM());
        if (!ok) fails++;
    }

    // --- SAFETY GOVERNORS: angular cap, velocity-delta clamp, NaN/huge rejection ---
    {
        bool ok = near(clampAngularVelocity(20.0f), 7.0f)
               && near(clampAngularVelocity(-20.0f), -7.0f)
               && near(clampAngularVelocity(5.0f), 5.0f);
        Vec3 clamped = clampVelocityDelta(Vec3(0, 0, 0), Vec3(50, 0, 0), FIXED_DT);
        ok = ok && near(clamped.x, 8.3333f, 0.001f);   // 1000 m/s^2 x 1/120 s
        Vec3 bounce = clampVelocityDelta(Vec3(10, 0, 0), Vec3(-10, 0, 0), FIXED_DT);
        ok = ok && near(bounce.x, -10.0f);   // a reversal is a bounce, not an explosion
        ok = ok && safeForceOk(Vec3(100000, 0, 0)) && !safeForceOk(Vec3(1000000, 0, 0));
        float nan = std::nan("");
        ok = ok && !safeForceOk(Vec3(nan, 0, 0)) && !safeTorqueOk(Vec3(0, nan, 0));
        ok = ok && safeTorqueOk(Vec3(100000, 0, 0)) && !safeTorqueOk(Vec3(1000000, 0, 0));
        ok = ok && near(PHYSICS_GRAVITY_SCALE, 2.0f) && PHYSICS_SOLVER_ITERATIONS == 8;
        printf("[%s] safety: angular cap 7 rad/s, vel-delta clamp %.4f m/s/step, NaN + huge forces dropped\n",
               ok ? "ok" : "FAIL", clamped.x);
        if (!ok) fails++;
    }

    // --- STATE SWITCH: animated <-> ragdoll, torque authority, tonus, steering, roll-out ---
    {
        bool ok = near(torqueAuthorityForState(BODY_ANIMATED), 1.0f)
               && near(torqueAuthorityForState(BODY_RAGDOLL), 0.0f)
               && near(torqueAuthorityForState(BODY_SELLING, 6.0f), 0.3525f, 0.001f);
        ok = ok && near(BodyStateMachine::recoveryTimeFor(1.0f), 1.5f)
               && near(BodyStateMachine::recoveryTimeFor(0.0f), 6.0f)
               && near(BodyStateMachine::recoveryTimeFor(0.5f), 3.75f);
        BodyStateMachine sm;
        sm.onMoveLanded(6.0f);
        ok = ok && sm.isRagdoll() && !sm.isConscious();
        ok = ok && near(sm.tick(0.1f, 1.0f, false), 0.0f);   // down time not served: stays ragdoll
        float auth = sm.tick(0.1f, 1.0f, true);              // down time served: recovering
        ok = ok && sm.state == BODY_RECOVERING && near(auth, 0.0f, 0.05f);
        // half-way through a 1.5 s recovery (5 x 0.15 s): authority ~0.44 (wobbly,
        // finding its feet) — t=0.5, tonus=0.75 -> 0.25 + 0.75*0.5*0.5 = 0.4375
        for (int i = 0; i < 5; ++i) auth = sm.tick(0.15f, 1.0f, true);
        ok = ok && near(auth, 0.4375f, 0.001f);
        for (int i = 0; i < 5; ++i) auth = sm.tick(0.15f, 1.0f, true);
        ok = ok && sm.state == BODY_ANIMATED && near(auth, 1.0f);
        ok = ok && near(grabbedTonusFactor(1.0f, 1.0f), 1.0f)
               && near(grabbedTonusFactor(0.0f, 0.0f), 0.2f)
               && near(grabbedTonusFactor(0.5f, 0.5f), 0.6f);
        ok = ok && fallHeightRagdolls(1.5f) && !fallHeightRagdolls(1.49f);
        ok = ok && ragdollBodyIsWeapon(1.0f, 100.0f) && !ragdollBodyIsWeapon(0.4f, 100.0f)
               && !ragdollBodyIsWeapon(1.0f, 40.0f);
        ok = ok && near(rollOutChance(0.0f, 1.0f), 0.0f) && near(rollOutChance(4.0f, 1.0f), 1.0f)
               && near(rollOutChance(2.0f, 1.0f), 0.5f) && near(rollOutChance(4.0f, 0.0f), 0.0f);
        ok = ok && near(sellingFlinchStrength(6.0f), 1.0f) && near(sellingFlinchStrength(3.0f), 0.5f);
        printf("[%s] stateswitch: authority 1.0/0.0/0.35, recovery 1.5-6 s, grabbed tonus 1.0/0.2\n",
               ok ? "ok" : "FAIL");
        if (!ok) fails++;
    }

    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
