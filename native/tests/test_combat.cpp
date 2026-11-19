#include "bannon_strike.h"
#include "bannon_grapple.h"
#include "bannon_weapon.h"
#include <cstdio>
#include <cstring>

using namespace bannon;

// ── STRUGGLE / BOTCH LIFT scenarios — the SAME scenarios tools/harness/lift_model_parity.cjs runs through
// the web build's BANNON_LIFTPHYS.model, so the two implementations are compared number for number.
static float srOf(float mA, float mV, float str) { return mA * (0.55f + 0.9f * str) / mV; }
struct LiftRun { LiftSim s; LiftFatigue m; float tReach = -1.f; };
static LiftRun runLift(const LiftInputs& in, LiftFatigue m0, float secs) {
    LiftRun r; r.m = m0; int n = (int)(secs / FIXED_DT + 0.5f);
    for (int i = 0; i < n; ++i) { bool ok = liftStep(r.s, r.m, in, FIXED_DT); if (r.s.reached && r.tReach < 0.f) r.tReach = r.s.t; if (!ok) break; }
    return r;
}
static LiftInputs liftIn(float mA, float mV, float str, float stam, float resist, float dur = 0.7f) {
    LiftInputs in; in.massA = mA; in.massV = mV; in.strengthRatio = srOf(mA, mV, str); in.stam01 = stam; in.resist01 = resist; in.liftDur = dur; return in;
}
static const char* OUTN[] = { "hoisting", "clean", "struggle", "dropped", "collapse", "crash", "stall" };
static void traceAll() {
    struct Sc { const char* id; float mA, mV, str, stam, res, mf, secs; };
    const Sc sc[] = {
        { "clean",      110, 80, 0.8f, 1.0f, 0.2f, 0.0f, 2.5f },
        { "struggle",   100, 125, 0.6f, 1.0f, 0.2f, 0.0f, 4.0f },
        { "stall",      90, 180, 0.6f, 1.0f, 0.5f, 0.0f, 4.0f },
        { "crash",      120, 110, 0.75f, 1.0f, 1.0f, 0.0f, 4.0f },
        { "collapse",   100, 100, 0.6f, 0.4f, 0.0f, 0.2f, 5.0f },
        { "dropped",    100, 120, 0.6f, 1.0f, 0.1f, 0.2f, 5.0f },
    };
    for (const Sc& c : sc) {
        LiftFatigue m; m.MF = c.mf; m.MR = 1.f - c.mf;
        LiftRun r = runLift(liftIn(c.mA, c.mV, c.str, c.stam, c.res), m, c.secs);
        printf("TRACE %s outcome=%s t=%.4f h=%.4f maxL=%.4f maxTeeter=%.4f MF=%.4f th=%.5f ph=%.5f\n",
               c.id, OUTN[r.s.outcome], r.s.t, r.s.h, r.s.maxL, r.s.maxTeeter, r.m.MF, r.s.th, r.s.ph);
    }
    BotchResult b = botchRelease(BOTCH_CRASH, 1.f, 0.1f, 0.8f, 0.02f, 0.1f, 1.f, 1.4f);
    printf("TRACE botch_crash vel=%.4f,%.4f,%.4f knock=%.4f dir=%.0f vdmg=%.1f ldmg=%.1f stam=%.1f\n",
           b.victimVel.x, b.victimVel.y, b.victimVel.z, b.lifterKnock, b.lifterDir, b.victimDmg, b.lifterDmg, b.staminaCost);
}

int main(int argc, char** argv) {
    if (argc > 1 && !strcmp(argv[1], "--trace")) { traceAll(); return 0; }
    int fails = 0;

    // --- STRIKE: a hard strike drives poise down; repeated strikes crumple, HP tracks separately ---
    Ragdoll def; def.init();
    Vec3 pose[JOINT_COUNT]; for (int i = 0; i < JOINT_COUNT; ++i) pose[i] = JOINT_REST[i];
    def.setPose(pose); for (int f = 0; f < 60; ++f) def.step();
    float hp0 = def.state.hp, poise0 = def.state.poise;
    Strike jab{ J_HEAD, 6.0f, 5.0f };            // headshot, fast limb
    for (int n = 0; n < 30; ++n) { resolveStrike(def, jab, Vec3(-1, 0.2f, 0)); for (int f = 0; f < 8; ++f) def.step(); }
    printf("[%s] strike->poise/hp: hp %.0f->%.0f  poise %.0f->%.0f  crumpled=%d\n",
           (def.state.hp < hp0 && def.state.crumpled) ? "ok" : "FAIL", hp0, def.state.hp, poise0, def.state.poise, def.state.crumpled);
    if (!(def.state.hp < hp0 && def.state.crumpled)) fails++;

    // --- GRAPPLE: attacker stronger + defender not mashing -> hold persists; then heavy mash -> escape ---
    Ragdoll atk; atk.init(Vec3(0.5f, 0, 0)); Ragdoll vic; vic.init();
    atk.setPose(pose); vic.setPose(pose);
    GrappleSolver gs; gs.engage(J_HAR, J_HAL);
    bool held = true;
    for (int f = 0; f < 120 && held; ++f) { held = gs.step(atk, vic, /*atkStam*/0.9f, /*defStam*/0.5f, /*mash*/0.0f); atk.step(); vic.step(); }
    bool stillHeld = gs.g.active;
    // victim's locked hand should be pulled toward attacker's grip hand
    float lockDist = (vic.jointPos(J_HAL) - atk.jointPos(J_HAR)).length();
    printf("[%s] grapple hold: active=%d  lockedHand->grip dist=%.3f  tension=%.0f\n",
           (stillHeld && lockDist < 0.25f) ? "ok" : "FAIL", stillHeld, lockDist, gs.g.gripTension);
    if (!(stillHeld && lockDist < 0.25f)) fails++;

    // now the victim mashes hard -> tension drains -> escape
    bool escaped = false;
    for (int f = 0; f < 400; ++f) { if (!gs.step(atk, vic, 0.4f, 0.9f, 1.0f)) { escaped = true; break; } atk.step(); vic.step(); }
    printf("[%s] grapple escape on mash: escaped=%d  tension=%.0f\n", escaped ? "ok" : "FAIL", escaped, gs.g.gripTension);
    if (!escaped) fails++;


    // --- LIFT: strong fresh man vs a light body = clean, at the authored speed, no teeter to speak of ---
    { LiftRun r = runLift(liftIn(110, 80, 0.8f, 1.0f, 0.2f), LiftFatigue{}, 2.5f);
      bool ok = r.s.outcome == LIFT_CLEAN && r.tReach > 0.f && r.tReach < 0.75f && r.s.maxTeeter < 0.35f;
      printf("[%s] clean lift: outcome=%s reach=%.2fs (authored 0.70) maxL=%.2f teeter=%.2f\n", ok ? "ok" : "FAIL", OUTN[r.s.outcome], r.tReach, r.s.maxL, r.s.maxTeeter);
      if (!ok) fails++; }

    // --- LIFT: outweighed + resisted = a STRUGGLE: it still goes up, but slower, with a bigger teeter ---
    { LiftRun c = runLift(liftIn(110, 80, 0.8f, 1.0f, 0.2f), LiftFatigue{}, 2.5f);
      LiftRun r = runLift(liftIn(100, 125, 0.6f, 1.0f, 0.2f), LiftFatigue{}, 4.0f);
      bool ok = r.s.outcome == LIFT_STRUGGLE && r.tReach > 1.5f * 0.7f && r.s.maxTeeter > c.s.maxTeeter;
      printf("[%s] struggle lift: outcome=%s reach=%.2fs maxL=%.2f teeter=%.2f (clean %.2f)\n", ok ? "ok" : "FAIL", OUTN[r.s.outcome], r.tReach, r.s.maxL, r.s.maxTeeter, c.s.maxTeeter);
      if (!ok) fails++; }

    // --- LIFT: botches are the model failing — each outcome reached by physics, none by a roll ---
    { LiftFatigue tired; tired.MF = 0.2f; tired.MR = 0.8f;
      LiftRun stall = runLift(liftIn(90, 180, 0.6f, 1.0f, 0.5f), LiftFatigue{}, 4.0f);   // can't get a giant off the mat
      LiftRun crash = runLift(liftIn(120, 110, 0.75f, 1.0f, 1.0f), LiftFatigue{}, 4.0f); // up, then he fights off the balance
      LiftRun coll  = runLift(liftIn(100, 100, 0.6f, 0.4f, 0.0f), tired, 5.0f);          // gassed: the legs go under it
      LiftRun drop  = runLift(liftIn(100, 120, 0.6f, 1.0f, 0.1f), tired, 5.0f);          // tired: it slides back out
      bool ok = stall.s.outcome == LIFT_STALL && crash.s.outcome == LIFT_CRASH && coll.s.outcome == LIFT_COLLAPSE && drop.s.outcome == LIFT_DROPPED;
      printf("[%s] botch outcomes: giant=%s resisted=%s gassed=%s tired=%s\n", ok ? "ok" : "FAIL",
             OUTN[stall.s.outcome], OUTN[crash.s.outcome], OUTN[coll.s.outcome], OUTN[drop.s.outcome]);
      if (!ok) fails++; }

    // --- EXHAUSTION CARRIES OVER: a grinding lift leaves fatigue that recovers ~10x slower than it built,
    //     so the same lift attempted again soon after is heavier (higher L) ---
    { LiftRun a = runLift(liftIn(100, 110, 0.6f, 1.0f, 0.2f), LiftFatigue{}, 3.0f);
      LiftFatigue carry = a.m; for (int i = 0; i < 120 * 5; ++i) fatigueStep(carry, 0.f, FIXED_DT);   // 5 s breather
      float mfAfter = carry.MF;
      LiftRun b = runLift(liftIn(100, 110, 0.6f, 1.0f, 0.2f), carry, 3.0f);
      bool ok = a.m.MF > 0.05f && mfAfter > 0.8f * a.m.MF && b.s.maxL > a.s.maxL;
      printf("[%s] exhaustion carry-over: MF after lift=%.3f after 5s rest=%.3f  maxL first=%.2f second=%.2f\n", ok ? "ok" : "FAIL", a.m.MF, mfAfter, a.s.maxL, b.s.maxL);
      if (!ok) fails++; }

    // --- HILL: never faster than authored, stalls at L=1, sinks past it; resistance raises the load ---
    { bool ok = hillLiftRate(0.3f) == 1.0f && hillLiftRate(0.9f) < 0.3f && hillLiftRate(1.0f) == 0.0f && hillLiftRate(1.2f) < 0.0f
             && liftTargetLoad(1.0f, 1.0f, 1.0f) > liftTargetLoad(1.0f, 1.0f, 0.0f)
             && liftResistance(1.f, 1.f, false, 1.f) == 0.0f;
      printf("[%s] hill/load/resistance: v(0.3)=%.2f v(0.9)=%.2f v(1.0)=%.2f v(1.2)=%.2f KO resist=%.1f\n", ok ? "ok" : "FAIL",
             hillLiftRate(0.3f), hillLiftRate(0.9f), hillLiftRate(1.0f), hillLiftRate(1.2f), liftResistance(1.f, 1.f, false, 1.f));
      if (!ok) fails++; }

    // --- BOTCH RELEASE respects MAX_BODY_VEL and a crash falls the way the lean was going ---
    { BotchResult f = botchRelease(BOTCH_CRASH, 1.f, 0.1f, 9.0f, 0.0f, 0.0f, 1.f, 1.4f);
      BotchResult b = botchRelease(BOTCH_CRASH, 1.f, -0.1f, -1.0f, 0.0f, 0.0f, 1.f, 1.4f);
      BotchResult d = botchRelease(BOTCH_DROPPED, -1.f, 0.f, 0.f, 0.f, 0.f, 0.6f, 1.3f);
      bool ok = f.victimVel.length() <= MAX_BODY_VEL + 1e-4f && f.lifterDir > 0 && b.lifterDir < 0 && d.lifterKnock == 0.f && d.victimVel.y < 0.f;
      printf("[%s] botch release: |v|=%.2f (cap %.1f) fwdDir=%.0f backDir=%.0f dropKnock=%.1f\n", ok ? "ok" : "FAIL", f.victimVel.length(), MAX_BODY_VEL, f.lifterDir, b.lifterDir, d.lifterKnock);
      if (!ok) fails++; }

    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
