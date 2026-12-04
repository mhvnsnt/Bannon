// Jolt backend verification: runs the v2 ragdoll (bannon_jolt.h) against REAL Jolt
// Physics v5.7.0 — drop + settle, hit + blend recovery, hinge limits, grab weld
// lift + break, and the impact listener. Needs -DBANNON_USE_JOLT=ON and the Jolt
// submodule; without it, prints SKIP and exits 0 (CI without Jolt still passes).
//
//   cmake -B build -DBANNON_USE_JOLT=ON && cmake --build build && ./build/test_jolt [--csv out.csv]
//
// The --csv output (t, pelvisA_y, pelvisB_y, footImpactA) feeds the lane's plots.
// The impact channel reads the FOOT: in a clean drop the feet hit the mat at
// ~2.4 m/s and the chest never touches anything (an earlier version read the
// chest and only "passed" on contact noise from a mis-assembled ragdoll).
//
// PHYSICS SETTINGS: 20 velocity / 4 position solver steps (Jolt's 10/2 default
// is too loose for a 30-body two-ragdoll island under stiff PD drives — the
// hinge limits overshoot twice as far at 10/2). The step lambda runs the PD
// loop at 240 Hz: preStep(dt/2) + Update(dt/2) twice per FIXED_DT step (see
// JoltRagdoll::preStep — the gains are only stable with a 240 Hz feedback
// loop; at 120 Hz the capsule twist modes ring at ~40 rad/s).
#include <cstdio>
#include <cstring>
#include <cmath>

#ifndef BANNON_USE_JOLT
int main() { printf("SKIP test_jolt: BANNON_USE_JOLT not defined (Jolt submodule absent)\n"); return 0; }
#else

#include <Jolt/Jolt.h>
#include <Jolt/RegisterTypes.h>
#include <Jolt/Core/Factory.h>
#include <Jolt/Core/TempAllocator.h>
#include <Jolt/Core/JobSystemThreadPool.h>
#include <Jolt/Physics/PhysicsSystem.h>
#include <Jolt/Physics/Collision/Shape/BoxShape.h>
#include <Jolt/Physics/Body/BodyCreationSettings.h>
#include "bannon_jolt.h"

using namespace bannon;
using namespace JPH;
// Both namespaces define Vec3/Quat. The block-scope using-declarations inside
// main() pick Jolt's for the unqualified uses there; the bannon ones are spelled
// bannon::Vec3 / bannon::Quat everywhere.

// ── Jolt boilerplate (the standard HelloWorld layer setup, CC0) ─────────────────────
namespace BPLayers { static constexpr BroadPhaseLayer NON_MOVING(0); static constexpr BroadPhaseLayer MOVING(1); static constexpr uint NUM_LAYERS(2); }
class BPLayerInterfaceImpl final : public BroadPhaseLayerInterface {
public:
    BPLayerInterfaceImpl() {
        mObjectToBroadPhase[Layers::NON_MOVING] = BPLayers::NON_MOVING;
        mObjectToBroadPhase[Layers::MOVING] = BPLayers::MOVING;
    }
    uint GetNumBroadPhaseLayers() const override { return BPLayers::NUM_LAYERS; }
    BroadPhaseLayer GetBroadPhaseLayer(ObjectLayer l) const override { return mObjectToBroadPhase[l]; }
    const char* GetBroadPhaseLayerName(BroadPhaseLayer inLayer) const override {
        switch ((BroadPhaseLayer::Type)inLayer) {
        case (BroadPhaseLayer::Type)BPLayers::NON_MOVING: return "NON_MOVING";
        case (BroadPhaseLayer::Type)BPLayers::MOVING: return "MOVING";
        default: return "INVALID";
        }
    }
private:
    BroadPhaseLayer mObjectToBroadPhase[2];
};
class ObjectVsBroadPhaseLayerFilterImpl : public ObjectVsBroadPhaseLayerFilter {
public:
    bool ShouldCollide(ObjectLayer inLayer1, BroadPhaseLayer inLayer2) const override {
        if (inLayer1 == Layers::NON_MOVING) return inLayer2 == BPLayers::MOVING;
        return true;
    }
};
class ObjectLayerPairFilterImpl : public ObjectLayerPairFilter {
public:
    bool ShouldCollide(ObjectLayer inObject1, ObjectLayer inObject2) const override {
        if (inObject1 == Layers::NON_MOVING) return inObject2 == Layers::MOVING;
        return true;
    }
};

static bool finite3(const bannon::Vec3& v) { return std::isfinite(v.x) && std::isfinite(v.y) && std::isfinite(v.z); }

int main(int argc, char** argv) {
    using JPH::Vec3;
    using JPH::Quat;
    const char* csvPath = nullptr;
    for (int i = 1; i + 1 < argc; ++i) if (std::strcmp(argv[i], "--csv") == 0) csvPath = argv[i + 1];
    FILE* csv = csvPath ? std::fopen(csvPath, "w") : nullptr;
    if (csv) std::fprintf(csv, "t,pelvisA_y,pelvisB_y,footImpactA\n");

    int fails = 0;
    char b[256];
    auto check = [&](const char* name, bool ok, const char* detail) {
        printf("[%s] %s %s\n", ok ? "ok" : "FAIL", name, detail); if (!ok) fails++;
    };

    fprintf(stderr, "test_jolt: RegisterDefaultAllocator\n");
    RegisterDefaultAllocator();
    fprintf(stderr, "test_jolt: Factory\n");
    Factory::sInstance = new Factory();
    fprintf(stderr, "test_jolt: RegisterTypes\n");
    RegisterTypes();
    TempAllocatorImpl tempAllocator(10 * 1024 * 1024);
    JobSystemThreadPool jobSystem(cMaxPhysicsJobs, cMaxPhysicsBarriers, 2);
    BPLayerInterfaceImpl bpInterface;
    ObjectVsBroadPhaseLayerFilterImpl ovbFilter;
    ObjectLayerPairFilterImpl olpFilter;
    PhysicsSystem physics;
    fprintf(stderr, "test_jolt: Init\n");
    physics.Init(1024, 0, 1024, 1024, bpInterface, ovbFilter, olpFilter);
    physics.SetGravity(Vec3(0, -9.81f, 0));
    // Ragdoll solver settings: 20 velocity / 4 position steps. Jolt's 10/2
    // default leaves the hinge limits overshooting twice as far and the weld
    // stretching under load on a 30-body island.
    PhysicsSettings ps = physics.GetPhysicsSettings();
    ps.mNumVelocitySteps = 20;
    ps.mNumPositionSteps = 4;
    physics.SetPhysicsSettings(ps);

    JoltImpactListener listener;
    physics.SetContactListener(&listener);

    // the mat: static floor, top surface at y=0
    {
        BodyCreationSettings floor(new BoxShape(Vec3(10, 0.5f, 10)), RVec3(0, -0.5f, 0),
                                   Quat::sIdentity(), EMotionType::Static, Layers::NON_MOVING);
        Body* f = physics.GetBodyInterface().CreateBody(floor);
        physics.GetBodyInterface().AddBody(f->GetID(), EActivation::DontActivate);
    }

    // ragdoll A drops 0.3 m and must settle standing; ragdoll B stands 0.6 m away.
    fprintf(stderr, "test_jolt: init ragdoll A\n");
    JoltRagdoll A, B;
    A.init(&physics, 1, 100.0f, bannon::Vec3(0, 0.3f, 0));       // 100 kg heavyweight
    fprintf(stderr, "test_jolt: init ragdoll B\n");
    B.init(&physics, 2, 80.0f, bannon::Vec3(0.60f, 0.0f, 0.0f)); // 80 kg cruiserweight
    fprintf(stderr, "test_jolt: ragdolls created\n");
    bannon::Vec3 restPos[JOINT_COUNT];
    bannon::Quat restRot[JOINT_COUNT];
    for (int i = 0; i < JOINT_COUNT; ++i) { restPos[i] = JOINT_REST[i]; restRot[i] = bannon::Quat(); }
    A.setPose(restPos, restRot);
    bannon::Vec3 restPosB[JOINT_COUNT];
    for (int i = 0; i < JOINT_COUNT; ++i) restPosB[i] = JOINT_REST[i] + bannon::Vec3(0.60f, 0.0f, 0.0f);
    B.setPose(restPosB, restRot);

    // 240 Hz PD loop: preStep + half-step Update, twice per FIXED_DT step. The
    // PD gains are only stable with a 240 Hz feedback loop (see preStep).
    auto step = [&](float dt) {
        for (int s = 0; s < 2; ++s) {
            A.preStep(dt * 0.5f);
            B.preStep(dt * 0.5f);
            physics.Update(dt * 0.5f, 1, &tempAllocator, &jobSystem);
        }
    };

    // ── 1. drop + settle (2 s) ───────────────────────────────────────────────────
    float maxImpactA = 0.0f;
    float pelvisMin = 1e9f, pelvisMax = -1e9f;
    for (int i = 0; i < 240; ++i) {
        if (i % 60 == 0) fprintf(stderr, "test_jolt: settle step %d pelvisY=%.3f\n", i, A.jointPos(J_PELVIS).y);
        step(FIXED_DT);
        float imp = listener.impactSpeed(A.bodyId(J_FTL));   // the foot hits the mat
        if (imp > maxImpactA) maxImpactA = imp;
        float py = A.jointPos(J_PELVIS).y;
        if (i >= 180) { if (py < pelvisMin) pelvisMin = py; if (py > pelvisMax) pelvisMax = py; }
        if (csv) std::fprintf(csv, "%.4f,%.4f,%.4f,%.3f\n", i * FIXED_DT, py, B.jointPos(J_PELVIS).y, imp);
    }
    {
        bool finite = true;
        for (int i = 0; i < JOINT_COUNT; ++i) if (!finite3(A.jointPos(i)) || !finite3(B.jointPos(i))) finite = false;
        float py = A.jointPos(J_PELVIS).y;
        bool standing = py > 0.80f && py < 1.05f;
        bool stable = (pelvisMax - pelvisMin) < 0.03f;
        bool bonesOk = true;
        for (int i = 0; i < JOINT_COUNT; ++i) {
            int p = JOINT_PARENT[i];
            if (p < 0) continue;
            float rest = (JOINT_REST[i] - JOINT_REST[p]).length();
            float now = (A.jointPos(i) - A.jointPos(p)).length();
            if (std::fabs(now - rest) > 0.05f * rest + 0.01f) bonesOk = false;
        }
        snprintf(b, sizeof b, "pelvisY=%.3f stableRange=%.4f footImpact=%.2fm/s bonesOk=%d finite=%d",
                 py, pelvisMax - pelvisMin, maxImpactA, (int)bonesOk, (int)finite);
        check("jolt-drop-settle", finite && standing && stable && bonesOk && maxImpactA > 0.5f, b);
    }

    // ── 2. hit: chest impulse drops the motor blend, then it recovers ─────────────
    // The shove goes -X, AWAY from B (who stands at +0.60): an earlier version
    // shoved A into B, and B ended the test perched 9 cm high on the aftermath,
    // which polluted the weld test's starting height.
    {
        A.applyHit(J_CHEST, bannon::Vec3(-60, 0, 0), 20.0f);
        float blendHit = A.blend(J_CHEST);
        for (int i = 0; i < 120; ++i) step(FIXED_DT);
        float blendRec = A.blend(J_CHEST);
        bool finite = finite3(A.jointPos(J_CHEST)) && finite3(A.jointPos(J_PELVIS));
        snprintf(b, sizeof b, "blendAfterHit=%.3f blendAfter1s=%.3f finite=%d",
                 blendHit, blendRec, (int)finite);
        check("jolt-hit-blend", blendHit < 0.15f && blendRec > 0.9f && finite, b);
    }

    // ── 3. hinge limits: torque the elbow both ways on a motorless ragdoll ─────────
    // Zero gravity, so the test measures the HINGE, not the fall (an earlier
    // version let the ragdoll fall and the floor impacts drove the angle past
    // the limit — the limit was fine, the test was measuring the fall). The
    // angle comes from the hinge constraint itself (JoltRagdoll::hingeAngle),
    // not from joint positions: when the parent bone swings, the bone-vector
    // angle and the hinge angle diverge by up to ~0.5 rad.
    // Torque is 100 N m — a strong realistic maximum (a human elbow manages
    // ~70-100 N m). Thresholds allow the solver's measured compliance under
    // that sustained load (hinge overshoots ~0.20 rad past the +0.05 limit,
    // ~0.02 past the -2.53 limit; without limits it would spin to +/-3.14).
    // A and B stay DRIVEN during this test (their preStep runs every substep):
    // physics.Update steps every body, so an earlier version that only
    // stepped C let A and B collapse limp to the floor for 1.5 s — and the
    // weld test then started from a tangled heap instead of two standing
    // wrestlers.
    {
        JoltRagdoll C;
        C.init(&physics, 3, 80.0f, bannon::Vec3(-1.5f, 0.0f, 0));
        BodyInterface& bi = physics.GetBodyInterface();
        for (int i = 0; i < JOINT_COUNT; ++i) bi.SetGravityFactor(C.bodyId(i), 0.0f);
        auto stepTorqued = [&](float dt, float torqueX) {
            for (int s = 0; s < 2; ++s) {
                A.preStep(dt * 0.5f);
                B.preStep(dt * 0.5f);
                bi.AddTorque(C.bodyId(J_ELL), Vec3(torqueX, 0, 0));
                physics.Update(dt * 0.5f, 1, &tempAllocator, &jobSystem);
            }
        };
        float worstHyper = -1e9f, worstFlex = 1e9f;
        // +X torque = hyperextension (forbidden past +0.05 rad)
        for (int i = 0; i < 60; ++i) {
            stepTorqued(FIXED_DT, 100.0f);
            float a = C.hingeAngle(J_ELL);
            if (a > worstHyper) worstHyper = a;
        }
        // -X torque = flexion (allowed to -2.53 rad)
        for (int i = 0; i < 120; ++i) {
            stepTorqued(FIXED_DT, -100.0f);
            float a = C.hingeAngle(J_ELL);
            if (a < worstFlex) worstFlex = a;
        }
        snprintf(b, sizeof b, "worstHyper=%.3f rad (limit +0.05) worstFlex=%.3f rad (limit -2.53)",
                 worstHyper, worstFlex);
        check("jolt-elbow-limits", worstHyper < 0.45f && worstFlex > -2.85f, b);
    }

    // ── 4. weld: lift B by the weld, then break it ───────────────────────────────
    // A grabs B's near hip with the left hand (a waistlock grip — the hand
    // settles ~0.25 m from the hip, close enough that the lift pulls along the
    // arm instead of swinging B sideways; an earlier chest grab 0.76 m away
    // just swung B like a pendulum). B goes LIMP for the lift (no motor
    // drive): a lifted wrestler's pelvis motor must not anchor them to the
    // floor, or no lift can work — and limp-B proves the weld alone carries
    // the weight. Checks: the weld stays rigid (hand-hip distance barely
    // changes), B's hip rises, B's body displaces, the load estimate is
    // quiet when calm and spikes on a yank, and breaking the weld drops B
    // back to the mat while A stays up.
    {
        bool welded = A.weldGrab(B, J_HAL, J_HIPR);
        float dist0 = (A.jointPos(J_HAL) - B.jointPos(J_HIPR)).length();
        // calm: 1 s to settle, then the mean load over the last 0.5 s. The
        // load estimate is a velocity-difference signal, so the first half
        // second after welding (the transient) is discarded.
        float calmSum = 0.0f;
        for (int i = 0; i < 120; ++i) {
            step(FIXED_DT);
            if (i >= 60) calmSum += A.weldLoadEstimate();
        }
        float loadCalm = calmSum / 60.0f;
        // lift: A's pelvis target rises 0.6 m for 1 s, B limp — the weld
        // alone carries B. Track the peak hip rise, peak pelvis displacement,
        // and the worst weld stretch.
        bannon::Vec3 liftPos[JOINT_COUNT];
        for (int i = 0; i < JOINT_COUNT; ++i) liftPos[i] = restPos[i];
        liftPos[J_PELVIS].y += 0.6f;
        A.setPose(liftPos, restRot);
        auto stepLimp = [&](float dt) {
            for (int s = 0; s < 2; ++s) {
                A.preStep(dt * 0.5f);
                physics.Update(dt * 0.5f, 1, &tempAllocator, &jobSystem);
            }
        };
        float bHipBefore = B.jointPos(J_HIPR).y;
        bannon::Vec3 bPelvisBefore = B.jointPos(J_PELVIS);
        float maxHipRise = 0.0f, maxPelvisDisp = 0.0f, maxStretch = 0.0f;
        for (int i = 0; i < 120; ++i) {
            stepLimp(FIXED_DT);
            float hipRise = B.jointPos(J_HIPR).y - bHipBefore;
            if (hipRise > maxHipRise) maxHipRise = hipRise;
            float disp = (B.jointPos(J_PELVIS) - bPelvisBefore).length();
            if (disp > maxPelvisDisp) maxPelvisDisp = disp;
            float stretch = std::fabs((A.jointPos(J_HAL) - B.jointPos(J_HIPR)).length() - dist0);
            if (stretch > maxStretch) maxStretch = stretch;
            if (csv) std::fprintf(csv, "%.4f,%.4f,%.4f,%.3f\n", 4.0f + i * FIXED_DT,
                                  A.jointPos(J_PELVIS).y, B.jointPos(J_PELVIS).y, 0.0f);
        }
        // yank: a hard shove on B while welded must spike the load estimate
        physics.GetBodyInterface().AddImpulse(B.bodyId(J_PELVIS), Vec3(0, 0, 400));
        float loadYank = 0.0f;
        for (int i = 0; i < 12; ++i) { stepLimp(FIXED_DT); float l = A.weldLoadEstimate(); if (l > loadYank) loadYank = l; }
        // break: B falls back to the mat while A stays up (B driven again)
        A.breakWeld();
        for (int i = 0; i < 120; ++i) step(FIXED_DT);
        float bPelvisAfter = B.jointPos(J_PELVIS).y;
        float aPelvisAfter = A.jointPos(J_PELVIS).y;
        snprintf(b, sizeof b, "welded=%d calm=%.0fN yank=%.0fN hipRise=%.2fm pelvisDisp=%.2fm stretch=%.3fm B: %.2f -> %.2f A: %.2f",
                 (int)welded, loadCalm, loadYank, maxHipRise, maxPelvisDisp, maxStretch,
                 bPelvisBefore.y, bPelvisAfter, aPelvisAfter);
        check("jolt-weld-lift-break",
              welded && loadCalm < 2000.0f && loadYank > 5000.0f && loadYank > 3.0f * loadCalm
              && maxHipRise > 0.15f && maxPelvisDisp > 0.15f && maxStretch < 0.05f
              && std::fabs(bPelvisAfter - bPelvisBefore.y) < 0.10f && aPelvisAfter > 1.2f, b);
    }

    if (csv) std::fclose(csv);
    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
#endif // BANNON_USE_JOLT
