// M5 move-execution seam pins (verify-and-complete lane M5): the exact native numbers
// and behaviours the UE seam relies on — the planned Shot Caller spots (pre-match form),
// the botch unit conversion (HP scale -> impact scale), the submission lock-on
// arithmetic, the strength-ratio helper, and the canLift diagnostic boundary.
#include "bannon_shotcaller.h"
#include "bannon_solvers.h"
#include "bannon_grapple.h"
#include "bannon_weapon.h"
#include "bannon_referee.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

static Spot twoStep(int moveId) {
    Spot s{};
    s.stepCount = 2;
    s.steps[0] = SpotStep{STEP_GRAPPLE, ZONE_ANY, moveId};
    s.steps[1] = SpotStep{STEP_PIN, ZONE_CENTER, -1};
    s.windowSec = 20.0f;
    return s;
}

int main() {
    int fails = 0;

    // --- PLANNED SPOTS: plan 2, run the first to completion, run the second, break it ---
    {
        ShotCaller sc;
        bool ok = sc.planSpot(twoStep(1360)) && sc.planSpot(twoStep(191))
               && sc.plannedCount == 2 && !sc.hasSpot;
        ok = ok && sc.startPlannedSpot(0.0f) && sc.hasSpot && sc.active.planned
               && sc.plannedCount == 1 && sc.active.calledAt == 0.0f;
        SpotReportResult r1 = sc.reportMove(STEP_GRAPPLE, 1360, ZONE_CENTER, 5.0f, 2.0f);
        SpotReportResult r2 = sc.reportMove(STEP_PIN, -1, ZONE_CENTER, 8.0f, 1.0f);
        ok = ok && r1.report == SPOT_STEP_HIT && r2.report == SPOT_COMPLETED
               && std::fabs(r2.multiplier - 1.5f) < 1e-4f && !sc.hasSpot;
        ok = ok && sc.startPlannedSpot(10.0f) && sc.active.planned && sc.plannedCount == 0;
        SpotReportResult r3 = sc.reportMove(STEP_STRIKE, -1, ZONE_ANY, 12.0f, 1.0f);
        ok = ok && r3.report == SPOT_BROKEN && sc.chaos > 0.0f;
        printf("[%s] planned spots: plan 2, complete first (mult %.2f), run second, break it (chaos %.2f)\n",
               ok ? "ok" : "FAIL", r2.multiplier, sc.chaos);
        if (!ok) fails++;
    }

    // --- PLANNED SPOTS: the window does NOT run while a spot is planned ---
    {
        ShotCaller sc;
        sc.planSpot(twoStep(1360));
        // 60 s pass before the bell — the plan is untouched (no window, no timeout).
        bool ok = sc.plannedCount == 1 && sc.startPlannedSpot(60.0f) && sc.hasSpot;
        // ...but once activated, the 20 s window runs: a late first step times out.
        SpotReportResult r = sc.reportMove(STEP_GRAPPLE, 1360, ZONE_CENTER, 85.0f, 1.0f);
        ok = ok && r.report == SPOT_BROKEN;
        printf("[%s] planned window: no timeout before activation, timeout 25s after it\n", ok ? "ok" : "FAIL");
        if (!ok) fails++;
    }

    // --- PLANNED SPOTS: limits — 8th plans, 9th refuses, empty refuses, start rules ---
    {
        ShotCaller sc;
        bool ok = true;
        for (int i = 0; i < MAX_PLANNED_SPOTS; ++i) ok = ok && sc.planSpot(twoStep(100 + i));
        ok = ok && !sc.planSpot(twoStep(999)) && sc.plannedCount == MAX_PLANNED_SPOTS;
        Spot empty{};
        ok = ok && !sc.planSpot(empty);
        ShotCaller sc2;
        ok = ok && !sc2.startPlannedSpot(0.0f);                 // nothing planned
        ok = ok && sc2.planSpot(twoStep(1360));
        ok = ok && sc2.callSpot(twoStep(191), 0.0f);            // a live spot is running
        ok = ok && !sc2.startPlannedSpot(1.0f) && sc2.plannedCount == 1;  // so no planned start
        printf("[%s] planned limits: 8 plan, 9th refused, empty refused, start rules hold\n", ok ? "ok" : "FAIL");
        if (!ok) fails++;
    }

    // --- PLANNED SPOTS: a fresh ShotCaller clears the plan (the ordering contract —
    //     ResetForMatch wipes the queue, so the booking flow plans the card AFTER it) ---
    {
        ShotCaller sc;
        sc.planSpot(twoStep(1360));
        sc = ShotCaller{};
        bool ok = sc.plannedCount == 0 && !sc.hasSpot;
        printf("[%s] plan reset: fresh caller has no planned spots\n", ok ? "ok" : "FAIL");
        if (!ok) fails++;
    }

    // --- STRENGTH RATIO: the lift model's input, one home (was srOf in the test + a
    //     comment in the header + the web's liftCheck — now liftStrengthRatio) ---
    {
        float a = liftStrengthRatio(100.0f, 100.0f, 0.6f);   // equal mass, average strength
        float b = liftStrengthRatio(110.0f, 80.0f, 0.8f);
        float c = liftStrengthRatio(90.0f, 180.0f, 0.6f);    // outweighed two-to-one
        bool ok = std::fabs(a - 1.09f) < 1e-4f && std::fabs(b - 1.74625f) < 1e-4f
               && std::fabs(c - 0.545f) < 1e-4f;
        printf("[%s] strength ratio: avg=%.4f (1.09) big=%.4f (1.74625) outweighed=%.4f (0.545)\n",
               ok ? "ok" : "FAIL", a, b, c);
        if (!ok) fails++;
    }

    // --- HOIST DRAIN RATE: 16/s per unit of active motor units (the lift doc's number,
    //     homed in the header so UE + web share it) ---
    {
        bool ok = std::fabs(LIFT_STAMINA_DRAIN_PER_SEC - 16.0f) < 1e-6f;
        printf("[%s] hoist drain rate: %.1f/s x MA\n", ok ? "ok" : "FAIL", LIFT_STAMINA_DRAIN_PER_SEC);
        if (!ok) fails++;
    }

    // --- BOTCH UNIT CONVERSION: botchRelease returns HP-scale damage; the seam divides
    //     by DMG_SCALE before ApplyImpact (which multiplies by DMG_SCALE itself). The
    //     Degraded-vs-Botched split rides lifterKnock: dropped = 0 (attacker stays up),
    //     collapse/crash > 0 (both men go down) ---
    {
        BotchResult d = botchRelease(BOTCH_DROPPED, 1.f, 0.f, 0.f, 0.f, 0.f, 1.f, 1.4f);
        BotchResult c = botchRelease(BOTCH_COLLAPSE, 1.f, 0.f, 0.f, 0.f, 0.f, 1.f, 1.4f);
        BotchResult x = botchRelease(BOTCH_CRASH, 1.f, 0.1f, 0.8f, 0.02f, 0.1f, 1.f, 1.4f);
        float droppedImpact = d.victimDmg / DMG_SCALE;
        bool ok = std::fabs(d.victimDmg - 320.0f) < 1e-3f && std::fabs(droppedImpact - 40.0f) < 1e-3f
               && d.lifterKnock == 0.0f && c.lifterKnock == 1.0f && x.lifterKnock > 0.0f
               && d.staminaCost == 14.0f && c.staminaCost == 22.0f && x.staminaCost == 26.0f;
        printf("[%s] botch units: dropped victim %0.f HP = %.0f impact, knocks %.1f/%.1f/%.2f, costs %.0f/%.0f/%.0f\n",
               ok ? "ok" : "FAIL", d.victimDmg, droppedImpact, d.lifterKnock, c.lifterKnock, x.lifterKnock,
               d.staminaCost, c.staminaCost, x.staminaCost);
        if (!ok) fails++;
    }

    // --- SUBMISSION LOCK-ON: the seam's comparison is the submissionStep law's own net
    //     (crank - resist*0.8). A fresh attacker cranks a resisting victim; a gassed one
    //     cannot; at net 0 the hold is on but does not progress ---
    {
        SubJoint j1{0.0f, 1.0f, 1000.0f}; float s1 = MAX_STAMINA;
        for (int i = 0; i < 30; ++i) submissionStep(j1, 1.0f, 0.6f, s1, FIXED_DT);
        SubJoint j2{0.0f, 1.0f, 1000.0f}; float s2 = MAX_STAMINA;
        for (int i = 0; i < 30; ++i) submissionStep(j2, 0.2f, 0.6f, s2, FIXED_DT);
        SubJoint j3{0.0f, 1.0f, 1000.0f}; float s3 = MAX_STAMINA;
        for (int i = 0; i < 30; ++i) submissionStep(j3, 0.48f, 0.6f, s3, FIXED_DT);
        bool ok = j1.rotation > 0.0f && j2.rotation == 0.0f && j3.rotation == 0.0f;
        printf("[%s] sub lock-on: fresh crank rot=%.3f, gassed rot=%.3f, net-zero rot=%.3f\n",
               ok ? "ok" : "FAIL", j1.rotation, j2.rotation, j3.rotation);
        if (!ok) fails++;
    }

    // --- CANLIFT DIAGNOSTIC: the old BANNON_LIFT_CHECK verdict the seam records (never
    //     acts on). Equal mass lifts; half the mass does not ---
    {
        bool ok = canLift(100.0f, 100.0f, 0.0f) && !canLift(60.0f, 120.0f, 0.0f)
               && std::fabs(liftStability(100.0f, 100.0f, 0.0f) - 0.15f) < 1e-4f;
        printf("[%s] canLift: equal mass lifts (stability 0.15), half mass does not\n", ok ? "ok" : "FAIL");
        if (!ok) fails++;
    }

    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
