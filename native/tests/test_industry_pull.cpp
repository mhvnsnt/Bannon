// Industry-pull lane tests: IK (two-bone + FABRIK), pose blending, procedural
// animation, game-feel (hit-stop + trauma shake), rivalry memory, dynamic difficulty.
// Run with --trace to print TRACE lines for tools/harness/ik_parity.cjs.
#include "bannon_ik.h"
#include "bannon_pose.h"
#include "bannon_proc_anim.h"
#include "bannon_gamefeel.h"
#include "bannon_rivalry.h"
#include "bannon_dyn_diff.h"
#include "bannon_ragdoll.h"
#include <cstdio>
#include <cstring>
#include <cmath>

using namespace bannon;

static bool near(float a, float b, float eps) { return std::fabs(a - b) <= eps; }
static bool near3(const Vec3& a, const Vec3& b, float eps) {
    return near(a.x, b.x, eps) && near(a.y, b.y, eps) && near(a.z, b.z, eps);
}

int main(int argc, char** argv) {
    bool trace = argc > 1 && std::strcmp(argv[1], "--trace") == 0;
    int fails = 0;
    char b[256];
    auto check = [&](const char* name, bool ok, const char* detail) {
        printf("[%s] %s %s\n", ok ? "ok" : "FAIL", name, detail); if (!ok) fails++;
    };

    // ── IK: two-bone, known answer ───────────────────────────────────────────────
    // root (0,0,0), mid (0,-1,0), end (0,-2,0); target (1,-1,0); pole +z.
    // a=b=1, d=sqrt(2): cosA=0.7071 -> elbow (0.5,-0.5,0.7071), end = target.
    {
        TwoBoneResult r = solveTwoBone(Vec3(0,0,0), Vec3(0,-1,0), Vec3(0,-2,0),
                                       Vec3(1,-1,0), Vec3(0,0,1));
        bool ok = r.reached && near3(r.mid, Vec3(0.5f,-0.5f,0.7071f), 1e-3f)
                  && near3(r.end, Vec3(1,-1,0), 1e-4f)
                  && near((r.mid - Vec3(0,0,0)).length(), 1.0f, 1e-4f)
                  && near((r.end - r.mid).length(), 1.0f, 1e-4f);
        snprintf(b, sizeof b, "mid=(%.3f,%.3f,%.3f) end=(%.3f,%.3f,%.3f)",
                 r.mid.x, r.mid.y, r.mid.z, r.end.x, r.end.y, r.end.z);
        check("ik-twobone-known-answer", ok, b);
        if (trace) printf("TRACE twobone mid=%.4f,%.4f,%.4f end=%.4f,%.4f,%.4f reached=%d\n",
                          r.mid.x, r.mid.y, r.mid.z, r.end.x, r.end.y, r.end.z, (int)r.reached);
    }
    // two-bone, unreachable: stretches straight toward the target at max reach.
    {
        TwoBoneResult r = solveTwoBone(Vec3(0,0,0), Vec3(0,-1,0), Vec3(0,-2,0),
                                       Vec3(0,-5,0), Vec3(0,0,1));
        bool ok = !r.reached && near3(r.end, Vec3(0,-2,0), 1e-3f);
        snprintf(b, sizeof b, "reached=%d end=(%.3f,%.3f,%.3f)", (int)r.reached, r.end.x, r.end.y, r.end.z);
        check("ik-twobone-unreachable", ok, b);
    }
    // FABRIK: 3-segment chain (1,1,1) from origin, target (1.5,1,0): end lands on
    // target, all segment lengths preserved, converges in < 20 iterations.
    {
        Vec3 pts[4] = { Vec3(0,0,0), Vec3(0,-1,0), Vec3(0,-2,0), Vec3(0,-3,0) };
        float len[3] = { 1, 1, 1 };
        Vec3 pole(0, 0, 1);
        float err = 0;
        int it = solveFabrik(pts, len, 3, Vec3(1.5f, 1, 0), &pole, 20, 1e-3f, err);
        bool lensOk = true;
        for (int i = 0; i < 3; ++i) if (!near((pts[i+1]-pts[i]).length(), 1.0f, 1e-3f)) lensOk = false;
        bool ok = err < 1e-3f && lensOk && it <= 20 && near3(pts[0], Vec3(0,0,0), 1e-6f);
        snprintf(b, sizeof b, "iters=%d err=%.5f lensOk=%d", it, err, (int)lensOk);
        check("ik-fabrik-converges", ok, b);
        if (trace) printf("TRACE fabrik iters=%d err=%.5f p1=%.4f,%.4f,%.4f p2=%.4f,%.4f,%.4f end=%.4f,%.4f,%.4f\n",
                          it, err, pts[1].x, pts[1].y, pts[1].z, pts[2].x, pts[2].y, pts[2].z,
                          pts[3].x, pts[3].y, pts[3].z);
    }
    // FABRIK with pole: the middle joints bend toward the pole (+z), not away.
    {
        Vec3 pts[4] = { Vec3(0,0,0), Vec3(0,-1,0), Vec3(0,-2,0), Vec3(0,-3,0) };
        float len[3] = { 1, 1, 1 };
        Vec3 pole(0, 0, 1);
        float err = 0;
        solveFabrik(pts, len, 3, Vec3(1.5f, 1, 0), &pole, 20, 1e-3f, err);
        bool ok = pts[1].z > 0.1f && pts[2].z > 0.1f;   // both middle joints bent +z
        snprintf(b, sizeof b, "p1.z=%.3f p2.z=%.3f", pts[1].z, pts[2].z);
        check("ik-fabrik-pole", ok, b);
    }
    // Rig wrappers: plant the left foot on the ground in front of the body; the foot
    // lands at the target and the knee bends forward (pole = facing). The pelvis is
    // lowered 8 cm first — a real step crouches (see the plantFoot anatomy note).
    {
        Vec3 pos[JOINT_COUNT];
        for (int i = 0; i < JOINT_COUNT; ++i) pos[i] = JOINT_REST[i];
        for (int i = 0; i < JOINT_COUNT; ++i) pos[i].y -= 0.08f;   // crouch
        TwoBoneResult r = plantFoot(pos, J_HIPL, J_KNL, J_FTL, 0.25f, 0.15f, 0.0f, Vec3(0, 0, 1));
        bool ok = r.reached && near(pos[J_FTL].y, 0.02f, 0.01f)
                  && near(pos[J_FTL].x, 0.25f, 0.01f) && pos[J_KNL].z > pos[J_HIPL].z;
        snprintf(b, sizeof b, "foot=(%.3f,%.3f,%.3f) knee.z=%.3f hip.z=%.3f",
                 pos[J_FTL].x, pos[J_FTL].y, pos[J_FTL].z, pos[J_KNL].z, pos[J_HIPL].z);
        check("ik-plant-foot", ok, b);
    }
    // Grapple hand: left hand reaches a point on the opponent (chest-to-chest
    // grapple range — the arm is 0.55 m, so the opponent must be within it); elbow
    // stays out of the opponent's chest (pole = away from opponent).
    {
        Vec3 pos[JOINT_COUNT];
        for (int i = 0; i < JOINT_COUNT; ++i) pos[i] = JOINT_REST[i];
        Vec3 oppChest(0, 1.32f, 0.45f), oppPoint(0.05f, 1.15f, 0.35f);
        TwoBoneResult r = grappleHand(pos, J_SHL, J_ELL, J_HAL, oppPoint, oppChest);
        float elbowToChest = (pos[J_ELL] - oppChest).length();
        bool ok = r.reached && near3(pos[J_HAL], oppPoint, 1e-3f) && elbowToChest > 0.25f;
        snprintf(b, sizeof b, "hand=(%.3f,%.3f,%.3f) elbow-chest=%.3f",
                 pos[J_HAL].x, pos[J_HAL].y, pos[J_HAL].z, elbowToChest);
        check("ik-grapple-hand", ok, b);
    }
    // Spine FABRIK: head aims at a look target while the pelvis stays put. The
    // spine chain is 0.75 m, so the target must be within 0.75 m of the pelvis.
    {
        Vec3 pos[JOINT_COUNT];
        for (int i = 0; i < JOINT_COUNT; ++i) pos[i] = JOINT_REST[i];
        float err = 0;
        solveSpine(pos, Vec3(0.25f, 1.45f, 0.35f), Vec3(0, 0, -1), err);
        bool ok = err < 1e-3f && near3(pos[J_PELVIS], JOINT_REST[J_PELVIS], 1e-6f);
        snprintf(b, sizeof b, "err=%.5f head=(%.3f,%.3f,%.3f)", err, pos[J_HEAD].x, pos[J_HEAD].y, pos[J_HEAD].z);
        check("ik-spine-look", ok, b);
    }

    // ── POSE ─────────────────────────────────────────────────────────────────────
    // blend: t=0 is a, t=1 is b, t=0.5 is halfway (90° chest twist -> 45°).
    {
        Pose a, b2, out; a.identity(); b2.identity();
        b2.local[J_CHEST] = Quat::fromAxisAngle(Vec3(0,1,0), 1.5707963f);
        blendPose(a, b2, 0.5f, out);
        float ang = 2.0f * std::acos(out.local[J_CHEST].w);
        bool ok = near(ang, 0.7853982f, 1e-3f);
        snprintf(b, sizeof b, "half-blend chest twist=%.3f rad (want 0.785)", ang);
        check("pose-blend-half", ok, b);
    }
    // masked blend: upper-body mask blends the chest but leaves the legs at `a`.
    {
        Pose a, b2, out; a.identity(); b2.identity();
        b2.local[J_CHEST] = Quat::fromAxisAngle(Vec3(0,1,0), 1.0f);
        b2.local[J_KNL] = Quat::fromAxisAngle(Vec3(1,0,0), 1.0f);
        float w[JOINT_COUNT]; upperBodyMask(w);
        blendPoseMasked(a, b2, w, out);
        float chestAng = 2.0f * std::acos(out.local[J_CHEST].w);
        float kneeAng = 2.0f * std::acos(out.local[J_KNL].w);
        bool ok = near(chestAng, 1.0f, 1e-3f) && near(kneeAng, 0.0f, 1e-3f);
        snprintf(b, sizeof b, "chest=%.3f knee=%.3f", chestAng, kneeAng);
        check("pose-masked-upper", ok, b);
    }
    // additive: half-strength delta = half the angle.
    {
        Pose base, delta, out; base.identity(); delta.identity();
        delta.local[J_HEAD] = Quat::fromAxisAngle(Vec3(1,0,0), 0.6f);
        additivePose(base, delta, 0.5f, out);
        float ang = 2.0f * std::acos(out.local[J_HEAD].w);
        bool ok = near(ang, 0.3f, 1e-3f);
        snprintf(b, sizeof b, "half-additive head pitch=%.3f (want 0.300)", ang);
        check("pose-additive-half", ok, b);
    }
    // mirror: mirror of mirror is identity; a Y-twist mirrors to the opposite twist;
    // left/right joints swap.
    {
        Pose p, m1, m2; p.identity();
        p.local[J_CHEST] = Quat::fromAxisAngle(Vec3(0,1,0), 0.5f);
        p.local[J_SHL] = Quat::fromAxisAngle(Vec3(1,0,0), 0.4f);
        p.rootPos = Vec3(0.2f, 0.95f, 0.1f);
        mirrorPose(p, m1); mirrorPose(m1, m2);
        bool roundtrip = near3(m2.rootPos, p.rootPos, 1e-5f)
            && near(m2.local[J_CHEST].y, p.local[J_CHEST].y, 1e-5f);
        float mAng = 2.0f * std::asin(m1.local[J_CHEST].y);   // mirrored twist is -0.5
        bool flip = near(mAng, -0.5f, 1e-3f);
        bool swapped = near(m1.local[J_SHR].x, p.local[J_SHL].x, 1e-5f);  // L shoulder -> R
        bool rootFlip = near(m1.rootPos.x, -0.2f, 1e-6f);
        snprintf(b, sizeof b, "roundtrip=%d mirrorTwist=%.3f swapped=%d rootFlip=%d",
                 (int)roundtrip, mAng, (int)swapped, (int)rootFlip);
        check("pose-mirror", roundtrip && flip && swapped && rootFlip, b);
    }
    // FK: identity pose reproduces the rest layout exactly.
    {
        Pose p; p.identity();
        Vec3 wpos[JOINT_COUNT];
        poseWorldPositions(p, wpos);
        bool ok = true;
        for (int i = 0; i < JOINT_COUNT; ++i) if (!near3(wpos[i], JOINT_REST[i], 1e-5f)) ok = false;
        check("pose-fk-identity", ok, "identity pose == JOINT_REST");
    }

    // ── PROCEDURAL ANIMATION ─────────────────────────────────────────────────────
    // flinch: starts at peak magnitude, decays to ~0 within 0.4 s, inactive after.
    {
        Flinch f; flinchStart(f, Vec3(1, 0, 0), 6.0f);
        Vec3 o0 = flinchOffset(f, 0.0f);
        Vec3 oMid; for (int i = 0; i < 24; ++i) oMid = flinchOffset(f, FIXED_DT);
        Vec3 oEnd; for (int i = 0; i < 60; ++i) oEnd = flinchOffset(f, FIXED_DT);
        bool ok = o0.x > 0.05f && oMid.length() < o0.length() && !f.active
                  && oEnd.length() < 1e-6f;
        snprintf(b, sizeof b, "peak=%.3f mid=%.3f end=%.5f active=%d",
                 o0.length(), oMid.length(), oEnd.length(), (int)f.active);
        check("proc-flinch-decay", ok, b);
    }
    // get-up: flat on the mat (spine horizontal) -> strong righting torque; upright
    // -> zero; KO'd -> zero (S4: Unconscious applies zero forces).
    {
        GetUpDrive g; g.strength = 1.0f; g.conscious = true;
        Vec3 flat = getUpTorque(Vec3(1, 0, 0), 0.0f, g);
        Vec3 up = getUpTorque(Vec3(0, 1, 0), 0.0f, g);
        GetUpDrive ko; ko.conscious = false;
        Vec3 koT = getUpTorque(Vec3(1, 0, 0), 0.0f, ko);
        bool ok = flat.length() > 0.5f && up.length() < 1e-6f && koT.length() < 1e-6f;
        snprintf(b, sizeof b, "flatTorque=%.3f upright=%.4f ko=%.4f",
                 flat.length(), up.length(), koT.length());
        check("proc-getup-torque", ok, b);
    }
    // struggle wobble: gassed lifter shakes faster and bigger than a fresh one.
    {
        // max amplitude over a sweep: gassed max must exceed fresh max.
        float fmax = 0, gmax = 0;
        for (int i = 0; i < 200; ++i) {
            float ph = i * 0.01f;
            float a = std::fabs(struggleWobble(ph, 1.0f, 0.5f));
            float c = std::fabs(struggleWobble(ph, 0.1f, 1.0f));
            if (a > fmax) fmax = a;
            if (c > gmax) gmax = c;
        }
        bool ok = gmax > fmax && near(fmax, 0.035f, 0.002f) && near(gmax, 0.06f, 0.002f);
        snprintf(b, sizeof b, "freshMax=%.4f gassedMax=%.4f (want 0.035 / 0.060)", fmax, gmax);
        check("proc-struggle-wobble", ok, b);
    }

    // ── GAME FEEL ────────────────────────────────────────────────────────────────
    // hit-stop: reference hit (damage 6) freezes ~4 frames; a finisher KO caps at 12.
    {
        float ref = hitStopFrames(6.0f, false, false);
        float fin = hitStopFrames(20.0f, true, true);
        float jab = hitStopFrames(1.0f, false, false);
        bool ok = near(ref, 4.1f, 0.01f) && near(fin, 12.0f, 0.01f) && near(jab, 2.35f, 0.01f);
        snprintf(b, sizeof b, "jab=%.2f ref=%.2f finisherKO=%.2f frames", jab, ref, fin);
        check("feel-hitstop-curve", ok, b);
    }
    // clock: trigger arms a freeze, a shorter re-trigger doesn't extend it, update
    // counts it down to full speed; the HitStop struct fills with live values.
    {
        HitStopClock c;
        hitStopTrigger(c, 6.0f, false, false);
        float first = c.remaining;
        hitStopTrigger(c, 1.0f, false, false);   // shorter — must NOT extend
        bool noExtend = near(c.remaining, first, 1e-6f) && c.timeScale == 0.0f;
        hitStopUpdate(c, first + 0.01f);
        bool done = c.remaining == 0.0f && c.timeScale == 1.0f;
        hitStopTrigger(c, 20.0f, true, true);
        // stand-in for the real HitStop struct (BannonPhysicsLaws.h can't be
        // co-included — it redefines Vec3/Quat; the template fills any struct
        // with these two fields, including the real one).
        struct HitStopStandIn { float durationFrames = 0.0f; float timeDilation = 1.0f; };
        HitStopStandIn hs; hitStopFillStruct(c, hs);
        bool filled = hs.durationFrames > 0.0f && near(hs.timeDilation, 0.08f, 1e-6f);
        snprintf(b, sizeof b, "noExtend=%d done=%d struct(frames=%.1f dil=%.2f)",
                 (int)noExtend, (int)done, hs.durationFrames, hs.timeDilation);
        check("feel-hitstop-clock", noExtend && done && filled, b);
    }
    // trauma shake: amplitude is trauma² — double trauma is 4× the shake; trauma
    // decays to zero; samples are smooth (no frame-to-frame snaps).
    {
        TraumaShake s; shakeAddTrauma(s, 0.5f);
        ShakeOffset o1 = shakeSample(s, 0.0f);
        float amp05 = std::sqrt(o1.x*o1.x + o1.y*o1.y);
        TraumaShake s2; shakeAddTrauma(s2, 1.0f);
        ShakeOffset o2 = shakeSample(s2, 0.0f);
        float amp10 = std::sqrt(o2.x*o2.x + o2.y*o2.y);
        // same noise phase (time 0), so the ratio must be ~4:1 (1² vs 0.5²)
        bool squared = near(amp10 / (amp05 + 1e-9f), 4.0f, 0.05f);
        // smoothness = continuity: sampled fine (240 Hz), no single step jumps.
        // (At 60 Hz the shake is MEANT to jitter — that's what makes it feel like
        // impact — but it must never teleport.)
        float prevX = o2.x; bool smooth = true;
        for (int i = 0; i < 120; ++i) {
            ShakeOffset o = shakeSample(s2, 1.0f/240.0f);
            if (std::fabs(o.x - prevX) > 0.2f) smooth = false;
            prevX = o.x;
        }
        for (int i = 0; i < 60; ++i) shakeSample(s2, 1.0f/60.0f);   // let it decay
        bool decayed = s2.trauma < 0.05f;
        snprintf(b, sizeof b, "amp(0.5)=%.3f amp(1.0)=%.3f ratio=%.2f smooth=%d decayed=%d",
                 amp05, amp10, amp10/(amp05+1e-9f), (int)smooth, (int)decayed);
        check("feel-trauma-square", squared && smooth && decayed, b);
    }
    // router: a finisher KO out-feels a jab on every channel.
    {
        FeelPackage jab = routeImpact(1.0f, 1.0f, false, false);
        FeelPackage fin = routeImpact(20.0f, 8.0f, true, true);
        bool ok = fin.hitStopFramesOut > jab.hitStopFramesOut
                  && fin.traumaAdd > jab.traumaAdd && fin.crowdExcite > jab.crowdExcite
                  && fin.crowdExcite <= 1.0f;
        snprintf(b, sizeof b, "jab(fs=%.1f tr=%.2f pop=%.2f) fin(fs=%.1f tr=%.2f pop=%.2f)",
                 jab.hitStopFramesOut, jab.traumaAdd, jab.crowdExcite,
                 fin.hitStopFramesOut, fin.traumaAdd, fin.crowdExcite);
        check("feel-router", ok, b);
    }

    // ── RIVALRY ──────────────────────────────────────────────────────────────────
    // Losers hold grudges: a loss adds more heat than a win; a title loss flips the
    // promo to TITLE_GRUDGE; repeated losses push heat past the vendetta line.
    {
        Grudge g;
        recordMatch(g, true, false, BEAT_PIN, 0.5f);
        float afterWin = g.heat;
        recordMatch(g, false, false, BEAT_PIN, 0.5f);
        float afterLoss = g.heat;
        bool loserHotter = (afterLoss - afterWin) > 0.10f;
        Grudge t;
        recordMatch(t, false, false, BEAT_TITLE_CHANGE, 0.8f);
        bool titlePromo = rivalryPromo(t) == PROMO_TITLE_GRUDGE;
        Grudge v;
        for (int i = 0; i < 4; ++i) recordMatch(v, false, true, BEAT_PIN, 0.9f);
        bool vendetta = v.vendetta && rivalryStakes(v) == 2
                        && rivalryPromo(v) == PROMO_VENDETTA;
        RivalryMods m = rivalryMods(v);
        bool mods = m.aggression > 1.2f && m.riskTaking > 1.25f && m.targetBias > 0.4f;
        grudgeDecay(v, 20.0f);
        bool cooled = v.heat < 0.2f && !v.vendetta;
        snprintf(b, sizeof b, "winHeat=%.2f lossHeat=%.2f titlePromo=%d vendetta=%d cooled=%d",
                 afterWin, afterLoss, (int)titlePromo, (int)vendetta, (int)cooled);
        check("rivalry-grudge", loserHotter && titlePromo && vendetta && mods && cooled, b);
    }

    // ── DYNAMIC DIFFICULTY ───────────────────────────────────────────────────────
    // Flat for a .500 player; steps up on a win streak; eases off on a loss streak;
    // never moves more than ±15%; off switch returns flat; label matches the state.
    {
        DynDiff flat;
        DynDiffMods mf = dynDiffMods(flat);
        bool isFlat = mf.adapting == 0.0f && std::strcmp(dynDiffLabel(mf), "Standard") == 0;
        DynDiff hot;
        for (int i = 0; i < 6; ++i) dynDiffRecordMatch(hot, true, 100.0f, 40.0f);
        DynDiffMods mh = dynDiffMods(hot);
        bool stepsUp = mh.adapting > 0.05f && mh.aggression > 1.05f
                       && mh.aggression <= 1.15f + 1e-6f
                       && std::strcmp(dynDiffLabel(mh), "AI stepping up") == 0;
        DynDiff cold;
        for (int i = 0; i < 6; ++i) dynDiffRecordMatch(cold, false, 40.0f, 100.0f);
        DynDiffMods mc = dynDiffMods(cold);
        bool eases = mc.adapting < -0.05f && mc.damageOut < 1.0f && mc.damageOut >= 0.925f - 1e-6f
                     && std::strcmp(dynDiffLabel(mc), "AI easing off") == 0;
        hot.enabled = false;
        DynDiffMods off = dynDiffMods(hot);
        bool offFlat = off.adapting == 0.0f && off.aggression == 1.0f;
        snprintf(b, sizeof b, "flat=%.2f hot=%.2f cold=%.2f off=%.2f",
                 mf.adapting, mh.adapting, mc.adapting, off.adapting);
        check("dyndiff-bounds", isFlat && stepsUp && eases && offFlat, b);
    }

    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
