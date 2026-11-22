#pragma once
// BANNON Jolt backend v2 — real rigid-body active ragdoll (industry-pull lane,
// 2026-11-19). Replaces the v1 header (sphere bodies + point constraints).
//
// WHAT CHANGED FROM v1 AND WHY:
//   - v1 gave every joint a SPHERE and connected bones with POINT constraints —
//     spheres roll, point constraints don't limit rotation, so the ragdoll could
//     fold through itself and limbs had no joint limits at all. v2 builds the
//     ragdoll properly: capsule shapes sized from the bone lengths, HINGE
//     constraints on elbows/knees/ankles (real flexion limits), SWING-TWIST
//     constraints on shoulders/hips/spine/neck (real cone + twist limits), and a
//     GroupFilterTable so the ragdoll's own parts never collide with each other.
//   - v1 drove the ragdoll with a FORCE toward position targets. v2 drives it the
//     way active ragdolls are actually driven: PD TORQUE toward animation target
//     ORIENTATIONS per body, plus a position force on the pelvis only (the root
//     follows the animation; the limbs follow their orientations; the constraints
//     carry the rest). This is the torque form of the native PDJoint (kp 900 /
//     kd 60 in bannon_ragdoll.h) — same idea, real rigid bodies.
//   - NEW: the grab weld (FixedConstraint, S5's weld joint) with an explicit
//     load estimate so the DECISION layer can break it at 20,000 N (Jolt has no
//     built-in breakable constraints — Bannon measures the load and breaks it
//     explicitly, which matches S5's design: the resolver decides, physics obeys).
//   - NEW: an impact listener that records per-body impact speed from real
//     contacts — velocity-based damage (S4) and crowd pops (bannon_universe.h)
//     read REAL solver telemetry, not guesses.
//
// PIN: JoltPhysics v5.7.0 (MIT), tag commit cf16769bb0ede9c45d57d06068ff0689e9702f5c,
// as a git submodule at native/third_party/JoltPhysics (see native/third_party/
// README.md + .gitmodules). API verified against the 5.7.0 source in this lane.
// Enable: -DBANNON_USE_JOLT=ON (CMake option already exists).
//
// BODIES: every body is created with IDENTITY rotation at its JOINT position, and
// the shape is placed with a RotatedTranslatedShape aligned to the bone — so
// BodyInterface::GetPosition() (the shape-frame origin, Body.h:271 — NOT the centre
// of mass) IS the joint position, and jointPos() is just GetPosition(). The centre
// of mass sits half a bone away from the joint (at the capsule centre), and THAT is
// what constraint local space is relative to (GetCenterOfMassTransform) — so the
// constraints are built in WorldSpace from the true joint positions and Jolt does
// the COM conversion itself. (The first version of this header built the
// constraints in local space as if local origin == joint; the ragdoll assembled
// ~15 cm wrong per joint and stretched apart on the first step. The debug harness
// in the lane dir proved it: hinge angles stayed in limits while joint-to-joint
// "bone lengths" read 1.4 m on a 0.21 m bone.)
#include "bannon_rig.h"
#include "bannon_arena.h"

#ifdef BANNON_USE_JOLT
#include <Jolt/Jolt.h>
#include <Jolt/Physics/PhysicsSystem.h>
#include <Jolt/Physics/Body/BodyCreationSettings.h>
#include <Jolt/Physics/Body/MotionProperties.h>
#include <Jolt/Physics/Collision/Shape/CapsuleShape.h>
#include <Jolt/Physics/Collision/Shape/SphereShape.h>
#include <Jolt/Physics/Collision/Shape/BoxShape.h>
#include <Jolt/Physics/Collision/Shape/RotatedTranslatedShape.h>
#include <Jolt/Physics/Collision/GroupFilterTable.h>
#include <Jolt/Physics/Constraints/HingeConstraint.h>
#include <Jolt/Physics/Constraints/SwingTwistConstraint.h>
#include <Jolt/Physics/Constraints/FixedConstraint.h>
#include <Jolt/Physics/Collision/ContactListener.h>

namespace bannon {

// object layers (same as v1)
namespace Layers { static constexpr JPH::ObjectLayer MOVING = 1; static constexpr JPH::ObjectLayer NON_MOVING = 0; }

// ── per-part mass (kg) for the base 75 kg frame — scales with the wrestler ──────────
// Sums to 75.4 kg; massScale = wrestlerMass / 75.4. Same shape as the CPW per-part
// density table S5 wires in (bannon_body.h) — when S5 lands, this table is replaced
// by the scanned BodyDescription and the two agree by construction.
static const float JOLT_PART_MASS_KG[JOINT_COUNT] = {
    14.0f, 18.0f, 5.0f,                    // pelvis, chest, head
    3.0f, 2.0f, 0.7f, 3.0f, 2.0f, 0.7f,     // arms: upper, fore, hand ×2
    8.0f, 4.0f, 1.5f, 8.0f, 4.0f, 1.5f      // legs: thigh, shin, foot ×2
};
constexpr float JOLT_BASE_MASS_KG = 75.4f;

// capsule radius per body (m) — limbs are slim, torso is wide
static const float JOLT_PART_RADIUS_M[JOINT_COUNT] = {
    0.0f, 0.14f, 0.11f,                     // pelvis (box), chest, head (sphere)
    0.05f, 0.045f, 0.05f, 0.05f, 0.045f, 0.05f,
    0.075f, 0.055f, 0.05f, 0.075f, 0.055f, 0.05f
};

// ── joint limits (radians) — the physiology ─────────────────────────────────────────
// Hinge sign convention (bodies at identity, facing +Z, hinge axis +X): rotating
// about +X swings a downward limb BACKWARD (-Z). Elbows bend forward (negative),
// knees bend backward (positive). Verified by the drop test (test_jolt.cpp).
struct JoltJointLimit { float minRad, maxRad; };
static const JoltJointLimit JOLT_HINGE_LIMIT[JOINT_COUNT] = {
    {0, 0}, {0, 0}, {0, 0},                 // pelvis/chest/head: swing-twist, not hinge
    {0, 0}, {-2.53f, 0.05f}, {0, 0},         // elbow L: 0..-145°
    {0, 0}, {-2.53f, 0.05f}, {0, 0},         // elbow R
    {0, 0}, {-0.05f, 2.40f}, {-0.6f, 0.6f},  // knee L: 0..+137°, ankle L: ±35°
    {0, 0}, {-0.05f, 2.40f}, {-0.6f, 0.6f}   // knee R, ankle R
};
// Swing-twist: (normal half-cone, plane half-cone, twist min, twist max)
struct JoltSwingLimit { float coneN, coneP, twistMin, twistMax; };
static const JoltSwingLimit JOLT_SWING_LIMIT[JOINT_COUNT] = {
    {0, 0, 0, 0}, {0.44f, 0.35f, -0.7f, 0.7f}, {0.52f, 0.44f, -1.05f, 1.05f},  // spine, neck
    {1.22f, 1.05f, -1.4f, 1.4f}, {0, 0, 0, 0}, {0.52f, 0.52f, -0.9f, 0.9f},     // shoulder L, wrist L
    {1.22f, 1.05f, -1.4f, 1.4f}, {0, 0, 0, 0}, {0.52f, 0.52f, -0.9f, 0.9f},     // shoulder R, wrist R
    {1.05f, 0.79f, -0.79f, 0.79f}, {0, 0, 0, 0}, {0, 0, 0, 0},                 // hip L
    {1.05f, 0.79f, -0.79f, 0.79f}, {0, 0, 0, 0}, {0, 0, 0, 0}                  // hip R
};

// PD torque gains for the orientation drive. The DESIRED gain scales with the
// body's mass (reference: the 3 kg upper arm): a hand (0.7 kg) gets gentle
// torques, while the chest (18 kg) and thighs (8 kg) get the kilo-newton-metres
// they need to hold the body up and lift an opponent. A single global gain
// cannot do both — kp 120 left the arm folding under an 80 kg lift (the weld
// test proved it: A's hand rose 0.09 m while the pelvis rose 0.45 m).
//
// But a mass-scaled SCALAR gain is numerically unstable: a capsule's twist
// inertia is ~10x smaller than its swing inertia, so the gain that's right for
// the swing drives the twist mode past dt*sqrt(kp/I) = 2 and the limb spins
// (the upper arm hit 44 rad/s). So preStep runs the PD PER AXIS in the body's
// principal inertia frame (from Jolt's own MotionProperties): each axis gets
// kp = min(desired, I * OMEGA_MAX^2) — capped so dt*sqrt(kp/I) <= 1.0 — and
// critical damping kd = 2*sqrt(kp*I) per axis. Strong where the inertia
// supports it, gentle where it doesn't, stable everywhere.
constexpr float JOLT_TORQUE_KP_REF_KG = 3.0f;   // reference mass (upper arm)
constexpr float JOLT_TORQUE_KP = 500.0f;        // N m / rad at the reference mass
constexpr float JOLT_PD_OMEGA_MAX = 120.0f;     // rad/s: per-axis stability cap
constexpr float JOLT_PD_DAMPING_RATIO = 1.0f;   // 1.0 = critically damped
constexpr float JOLT_TORQUE_MAX = 1000.0f;      // N m cap at the reference mass
constexpr float JOLT_TORQUE_MAX_ABS = 2000.0f;  // absolute cap, any body
// Pelvis position drive: an ACCELERATION PD (F = totalMass * (kp*err - kd*vel)).
// The spring carries the whole assembly through the constraint chain, so it scales
// with TOTAL mass, not the pelvis part mass — otherwise a lift sags a metre.
// kp 100 / kd 16 sags ~10 cm under a full bodyweight lift (the lifter SHOULD sag —
// that's the struggle showing) and holds position within millimetres at rest.
constexpr float JOLT_ROOT_ACCEL_KP = 100.0f;
constexpr float JOLT_ROOT_ACCEL_KD = 16.0f;

// Grab weld break force (N) — S5's GRAB_BREAK_FORCE_N (bannon_grab.h, from HFF's
// 20,000 N weld). Defined here until S5 lands, then include bannon_grab.h and use
// the shared constant. Jolt has no breakable constraints: the resolver compares
// weldLoadEstimate() against this and calls breakWeld().
constexpr float JOLT_GRAB_BREAK_FORCE_N = 20000.0f;

// ── conversions ──────────────────────────────────────────────────────────────────────
inline JPH::Vec3 toJolt(const Vec3& v) { return JPH::Vec3(v.x, v.y, v.z); }
inline Vec3 fromJolt(const JPH::Vec3& v) { return Vec3(v.GetX(), v.GetY(), v.GetZ()); }
inline JPH::Quat toJolt(const Quat& q) { return JPH::Quat(q.x, q.y, q.z, q.w); }
inline Quat fromJolt(const JPH::Quat& q) { return Quat(q.GetX(), q.GetY(), q.GetZ(), q.GetW()); }

// ── impact listener: real contact speeds for velocity-based damage ───────────────────
// Records the hardest impact speed (m/s, along the contact normal) per body since
// the last clear(). The resolver reads it after each step: S4's velocity-based
// damage and the crowd-pop router (bannon_gamefeel.h) consume REAL telemetry.
// Fixed-size, no allocation in the callback (it runs inside PhysicsSystem::Update).
class JoltImpactListener : public JPH::ContactListener {
public:
    static constexpr int MAX_ENTRIES = 256;
    struct Entry { JPH::BodyID body; float speed = 0.0f; };
    Entry entries[MAX_ENTRIES];
    int count = 0;

    void clear() { count = 0; }

    float impactSpeed(JPH::BodyID b) const {
        for (int i = 0; i < count; ++i) if (entries[i].body == b) return entries[i].speed;
        return 0.0f;
    }

    void OnContactAdded(const JPH::Body& b1, const JPH::Body& b2,
                        const JPH::ContactManifold& manifold,
                        JPH::ContactSettings& /*ioSettings*/) override {
        JPH::Vec3 rel = b1.GetLinearVelocity() - b2.GetLinearVelocity();
        float speed = std::abs(rel.Dot(manifold.mWorldSpaceNormal));
        record(b1.GetID(), speed);
        record(b2.GetID(), speed);
    }

private:
    void record(JPH::BodyID b, float speed) {
        for (int i = 0; i < count; ++i)
            if (entries[i].body == b) { if (speed > entries[i].speed) entries[i].speed = speed; return; }
        if (count < MAX_ENTRIES) { entries[count].body = b; entries[count].speed = speed; count++; }
    }
};

// ── the ragdoll ──────────────────────────────────────────────────────────────────────
class JoltRagdoll {
public:
    // groupId: unique per ragdoll in the scene (parts of one ragdoll never collide
    // with each other; different ragdolls DO collide — that's how grapples work).
    // massKg: the wrestler's mass; part masses scale from the 75.4 kg base table.
    void init(JPH::PhysicsSystem* sys, JPH::uint32 groupId, float massKg = JOLT_BASE_MASS_KG,
              const Vec3& origin = Vec3()) {
        mSys = sys;
        mGroupId = groupId;
        mTotalMass = massKg;
        float massScale = massKg / JOLT_BASE_MASS_KG;
        JPH::BodyInterface& bi = sys->GetBodyInterface();

        // one group filter per ragdoll: NO pair of its own parts collides
        mGroupFilter = new JPH::GroupFilterTable(JOINT_COUNT);
        for (int i = 0; i < JOINT_COUNT; ++i)
            for (int j = i + 1; j < JOINT_COUNT; ++j)
                mGroupFilter->DisableCollision(i, j);

        for (int i = 0; i < JOINT_COUNT; ++i) {
            Vec3 p = JOINT_REST[i] + origin;
            JPH::RefConst<JPH::Shape> shape = makeShape(i, origin);
            JPH::BodyCreationSettings bcs(shape, JPH::RVec3(p.x, p.y, p.z), JPH::Quat::sIdentity(),
                                          JPH::EMotionType::Dynamic, Layers::MOVING);
            bcs.mOverrideMassProperties = JPH::EOverrideMassProperties::CalculateInertia;
            bcs.mMassPropertiesOverride.mMass = JOLT_PART_MASS_KG[i] * massScale;
            mPartMass[i] = JOLT_PART_MASS_KG[i] * massScale;
            bcs.mCollisionGroup.SetGroupFilter(mGroupFilter);
            bcs.mCollisionGroup.SetGroupID(groupId);
            bcs.mCollisionGroup.SetSubGroupID(i);
            bcs.mAllowSleeping = false;   // a sleeping wrestler never wakes for a pin
            bcs.mFriction = 0.6f;         // skin/mat grip (not ice, not glue)
            bcs.mRestitution = 0.0f;      // bodies don't bounce
            JPH::Body* b = bi.CreateBody(bcs);
            bi.AddBody(b->GetID(), JPH::EActivation::Activate);
            bi.SetUserData(b->GetID(), ((JPH::uint64)groupId << 8) | (JPH::uint64)i);
            mBodyPtr[i] = b; mBody[i] = b->GetID();
            // principal inertia frame for the per-axis PD (see preStep)
            const JPH::MotionProperties* mp = b->GetMotionProperties();
            mInvInertiaDiag[i] = fromJolt(mp->GetInverseInertiaDiagonal());
            mInertiaRot[i] = fromJolt(mp->GetInertiaRotation());
            mTargetPos[i] = p; mTargetRot[i] = Quat();
            mBlend[i] = 1.0f;   // motors fully on from birth: do NOT use
                                // `= {1}` on the member — that sets ONLY
                                // mBlend[0] and leaves the rest at 0, so every
                                // limb starts limp for 0.5 s while the blend
                                // ramps up (the drop test caught it: arms
                                // flopped on landing and never re-settled).
        }
        // constraints along the hierarchy: hinge where the joint is a hinge,
        // swing-twist where it's a ball joint, with the limits above.
        for (int i = 0; i < JOINT_COUNT; ++i) {
            int par = JOINT_PARENT[i];
            if (par < 0) continue;
            JPH::TwoBodyConstraint* c = makeConstraint(par, i, origin);
            if (c) { mSys->AddConstraint(c); mConstraint[i] = c; }
        }
    }

    // feed one animation pose frame: world target positions (pelvis drives position)
    // and world target orientations (every body drives orientation toward its own).
    void setPose(const Vec3 targets[JOINT_COUNT], const Quat rotations[JOINT_COUNT]) {
        for (int i = 0; i < JOINT_COUNT; ++i) { mTargetPos[i] = targets[i]; mTargetRot[i] = rotations[i]; }
    }
    void setPose(const Vec3 targets[JOINT_COUNT]) {
        for (int i = 0; i < JOINT_COUNT; ++i) mTargetPos[i] = targets[i];
    }

    // an impact impulse on one joint, plus poise/HP; the hit limb's motor blend drops
    // on the impact curve (same as the positional path — motorBlendAfterImpact).
    void applyHit(int joint, const Vec3& impulse, float damage) {
        mSys->GetBodyInterface().AddImpulse(mBody[joint], toJolt(impulse));
        mBlend[joint] = motorBlendAfterImpact(damage);
        applyImpact(state, damage);
    }

    // PD drive, called before each physics step: torque toward target orientation
    // per body (scaled by that joint's motor blend), plus a position force on the
    // pelvis. Blend recovers toward 1 over ~0.5 s (same 2/s rate as the positional path).
    //
    // CALL RATE: the PD feedback loop must run at 240 Hz for the gains to be
    // stable (dt*omega < 0.83 at critical damping) — call preStep(dt/2) +
    // Update(dt/2) twice per FIXED_DT step, with a preStep before EACH substep.
    // Calling preStep once per 120 Hz Update and letting Jolt subdivide
    // (Update(dt, 2)) does NOT work: the torque is held constant over both
    // substeps, so the feedback loop still runs at 120 Hz and the low-inertia
    // twist modes ring at ~40 rad/s (measured). Pass the substep dt so the
    // blend recovery advances at the right rate.
    void preStep(float dt = FIXED_DT) {
        JPH::BodyInterface& bi = mSys->GetBodyInterface();
        for (int i = 0; i < JOINT_COUNT; ++i) {
            float blend = mBlend[i];
            if (blend > 0.001f) {
                JPH::Quat cur = bi.GetRotation(mBody[i]);
                JPH::Quat tgt = toJolt(mTargetRot[i]);
                // rotation error as a rotation vector (axis * angle)
                JPH::Quat err = tgt * cur.Conjugated();
                float w = err.GetW();
                w = w < -1.0f ? -1.0f : (w > 1.0f ? 1.0f : w);
                float ang = 2.0f * std::acos(std::fabs(w));
                JPH::Vec3 axis = err.GetXYZ();
                float alen = axis.Length();
                JPH::Vec3 rotVec = (alen > 1e-6f && ang > 1e-6f)
                    ? axis / alen * ang : JPH::Vec3::sZero();
                // shortest arc: if w < 0 the long way round is shorter the other way
                if (w < 0.0f) rotVec = -rotVec;
                JPH::Vec3 angVel = bi.GetAngularVelocity(mBody[i]);
                // Per-axis PD in the body's principal inertia frame (see the
                // constants above): the desired gain is mass-scaled, but each
                // axis is capped so dt*sqrt(kp/I) <= 1.0, with critical
                // damping per axis. A scalar gain is unstable here — the
                // capsule twist inertia is ~10x its swing inertia, and the
                // full gain spun the upper arm at 44 rad/s.
                JPH::Quat toPrincipal = toJolt(mInertiaRot[i]).Conjugated() * cur.Conjugated();
                JPH::Vec3 errP = toPrincipal * rotVec;
                JPH::Vec3 velP = toPrincipal * angVel;
                float g = mPartMass[i] / JOLT_TORQUE_KP_REF_KG;
                float kpDes = JOLT_TORQUE_KP * g * blend;
                float eA[3] = {errP.GetX(), errP.GetY(), errP.GetZ()};
                float wA[3] = {velP.GetX(), velP.GetY(), velP.GetZ()};
                Vec3 invD = mInvInertiaDiag[i];
                float invA[3] = {invD.x, invD.y, invD.z};
                float tqA[3];
                for (int a = 0; a < 3; ++a) {
                    float I = invA[a] > 1e-9f ? 1.0f / invA[a] : 1.0f;
                    float kpA = kpDes;
                    float kpCap = I * JOLT_PD_OMEGA_MAX * JOLT_PD_OMEGA_MAX;
                    if (kpA > kpCap) kpA = kpCap;
                    float kdA = 2.0f * JOLT_PD_DAMPING_RATIO * std::sqrt(kpA * I);
                    tqA[a] = kpA * eA[a] - kdA * wA[a];
                }
                JPH::Quat fromPrincipal = cur * toJolt(mInertiaRot[i]);
                JPH::Vec3 torque = fromPrincipal * JPH::Vec3(tqA[0], tqA[1], tqA[2]);
                float cap = JOLT_TORQUE_MAX * g;
                if (cap > JOLT_TORQUE_MAX_ABS) cap = JOLT_TORQUE_MAX_ABS;
                float tlen = torque.Length();
                if (tlen > cap) torque = torque / tlen * cap;
                bi.AddTorque(mBody[i], torque);
            }
            if (i == J_PELVIS) {
                Vec3 p = jointPos(i);
                JPH::Vec3 v = bi.GetLinearVelocity(mBody[i]);
                Vec3 err = mTargetPos[i] - p;
                Vec3 accel = err * (JOLT_ROOT_ACCEL_KP * blend)
                           - Vec3(v.GetX(), v.GetY(), v.GetZ()) * (JOLT_ROOT_ACCEL_KD * blend);
                bi.AddForce(mBody[i], toJolt(accel * mTotalMass));
            }
            if (mBlend[i] < 1.0f) mBlend[i] = std::min(1.0f, mBlend[i] + 2.0f * dt);
        }
    }

    // ── grab weld (S5's weld joint, Jolt side) ─────────────────────────────────────
    // Welds this ragdoll's `joint` to `other` ragdoll's `otherJoint` at their CURRENT
    // relative transform (WorldSpace + auto-detect point = freeze where they are).
    // Returns false if a weld is already active on this joint. The DECISION layer
    // (S5 grab gates / LIFTPHYS) decides WHEN to weld and when to break — this class
    // only executes. One weld per ragdoll at a time (a hand holds one thing).
    bool weldGrab(JoltRagdoll& other, int joint, int otherJoint) {
        if (mWeld) return false;
        JPH::FixedConstraintSettings s;
        s.mSpace = JPH::EConstraintSpace::WorldSpace;
        s.mAutoDetectPoint = true;
        mWeld = s.Create(*mBodyPtr[joint], *other.mBodyPtr[otherJoint]);
        mWeldOther = &other;
        mWeldJoint = joint; mWeldOtherJoint = otherJoint;
        mSys->AddConstraint(mWeld);
        return true;
    }

    // Estimated DYNAMIC load on the weld right now (N): relative speed of the two
    // welded bodies × their reduced TOTAL mass, over one fixed step. Total masses,
    // not part masses — a yank on a hand pulls the whole body behind it. The
    // resolver compares this against JOLT_GRAB_BREAK_FORCE_N (20,000 N) and calls
    // breakWeld() when the weld should fail. Returns 0 when no weld is active.
    // What this measures: RIPS (throws, slams, pile-ups). It deliberately does NOT
    // measure the static load: a body just hanging from a weld loads it by its
    // weight (~750 N), far below the break force — a weld never breaks from
    // holding a body, only from being ripped apart. That matches the S5 rule that
    // the weld "only breaks in extreme physics pile-ups, never in normal play".
    float weldLoadEstimate() const {
        if (!mWeld || !mWeldOther) return 0.0f;
        JPH::BodyInterface& bi = mSys->GetBodyInterface();
        JPH::Vec3 v1 = bi.GetLinearVelocity(mBody[mWeldJoint]);
        JPH::Vec3 v2 = bi.GetLinearVelocity(mWeldOther->mBody[mWeldOtherJoint]);
        float relSpeed = (v1 - v2).Length();
        float reduced = (mTotalMass * mWeldOther->mTotalMass) / (mTotalMass + mWeldOther->mTotalMass);
        return relSpeed * reduced / FIXED_DT;
    }

    void breakWeld() {
        if (!mWeld) return;
        mSys->RemoveConstraint(mWeld);
        mWeld = nullptr; mWeldOther = nullptr;
    }
    bool hasWeld() const { return mWeld != nullptr; }

    // The joint position: GetPosition() returns the shape-frame origin (Body.h),
    // and the body was created with that origin AT the joint — so this is the
    // joint, not the centre of mass (which sits half a bone away, at the capsule
    // centre). Do NOT "correct" this by the COM offset: that was tried, and it
    // moved every joint half a bone off.
    Vec3 jointPos(int i) const {
        JPH::RVec3 p = mSys->GetBodyInterface().GetPosition(mBody[i]);
        return Vec3((float)p.GetX(), (float)p.GetY(), (float)p.GetZ());
    }
    Quat jointRot(int i) const { return fromJolt(mSys->GetBodyInterface().GetRotation(mBody[i])); }
    // Current angle of a hinge joint (rad), straight from the Jolt constraint —
    // the ground truth for limit checks. A position-derived angle is NOT a
    // substitute: when the parent bone swings at its own joint, the bone-vector
    // angle and the hinge angle diverge by up to ~0.5 rad. Returns 0 for
    // non-hinge joints.
    float hingeAngle(int i) const {
        if (!mConstraint[i] || mConstraint[i]->GetSubType() != JPH::EConstraintSubType::Hinge) return 0.0f;
        return static_cast<JPH::HingeConstraint*>(mConstraint[i])->GetCurrentAngle();
    }
    JPH::BodyID bodyId(int i) const { return mBody[i]; }
    float blend(int i) const { return mBlend[i]; }

    WrestlerState state;

private:
    // shape for joint i: capsule along the bone to its child (or sphere/box for
    // the end bodies). The child joint is the one whose parent is i; end bodies
    // (hands, feet, head) and the pelvis have no child bone.
    JPH::RefConst<JPH::Shape> makeShape(int i, const Vec3& origin) {
        (void)origin;
        if (i == J_PELVIS) {
            return new JPH::BoxShape(JPH::Vec3(0.15f, 0.09f, 0.10f));
        }
        if (i == J_HEAD) {
            return new JPH::SphereShape(0.11f);
        }
        if (i == J_CHEST) {
            // torso: the chest body spans the PARENT bone (pelvis->chest), not a
            // child bone — the chest has three children (head, both shoulders)
            Vec3 bone = JOINT_REST[J_CHEST] - JOINT_REST[J_PELVIS];
            float r = JOLT_PART_RADIUS_M[i];
            float halfH = bone.length() * 0.5f - r;
            if (halfH < 0.01f) halfH = 0.01f;
            JPH::RefConst<JPH::Shape> cap = new JPH::CapsuleShape(halfH, r);
            JPH::Quat rot = JPH::Quat::sFromTo(JPH::Vec3::sAxisY(), toJolt(bone.normalized()));
            return new JPH::RotatedTranslatedShape(toJolt(bone * -0.5f), rot, cap);
        }
        // find the child joint (first joint whose parent is i)
        int child = -1;
        for (int j = 0; j < JOINT_COUNT; ++j) if (JOINT_PARENT[j] == i) { child = j; break; }
        if (child < 0) {   // hands, feet: spheres at the joint
            return new JPH::SphereShape(JOLT_PART_RADIUS_M[i]);
        }
        Vec3 bone = JOINT_REST[child] - JOINT_REST[i];
        float len = bone.length();
        float r = JOLT_PART_RADIUS_M[i];
        float halfH = len * 0.5f - r;
        if (halfH < 0.01f) halfH = 0.01f;
        JPH::RefConst<JPH::Shape> cap = new JPH::CapsuleShape(halfH, r);
        // capsule axis is Y; rotate it onto the bone direction, center on the midpoint
        JPH::Quat rot = JPH::Quat::sFromTo(JPH::Vec3::sAxisY(), toJolt(bone.normalized()));
        JPH::Vec3 mid = toJolt(bone * 0.5f);
        return new JPH::RotatedTranslatedShape(mid, rot, cap);
    }

    // Constraint between parent body and child body, at the child joint point.
    // Built in WORLD space from the true joint position: Jolt converts the point
    // into each body's COM-relative local frame itself (HingeConstraint.cpp: the
    // inverse COM transform), which is the conversion the first version of this
    // header got wrong by hand. Bodies are identity-rotated at creation, so the
    // world axes below are also the local axes.
    JPH::TwoBodyConstraint* makeConstraint(int par, int i, const Vec3& origin) {
        Vec3 bone = JOINT_REST[i] - JOINT_REST[par];   // parent joint -> child joint
        Vec3 jp = JOINT_REST[i] + origin;              // the joint point, world space
        JPH::RVec3 pWorld(jp.x, jp.y, jp.z);
        const JoltJointLimit& hl = JOLT_HINGE_LIMIT[i];
        if (hl.minRad != 0.0f || hl.maxRad != 0.0f) {
            // hinge: axis +X (lateral), normal +Y (up) — see the sign note above
            JPH::HingeConstraintSettings s;
            s.mSpace = JPH::EConstraintSpace::WorldSpace;
            s.mPoint1 = s.mPoint2 = pWorld;
            s.mHingeAxis1 = s.mHingeAxis2 = JPH::Vec3::sAxisX();
            s.mNormalAxis1 = s.mNormalAxis2 = JPH::Vec3::sAxisY();
            s.mLimitsMin = hl.minRad; s.mLimitsMax = hl.maxRad;
            return s.Create(*mBodyPtr[par], *mBodyPtr[i]);
        }
        const JoltSwingLimit& sl = JOLT_SWING_LIMIT[i];
        if (sl.coneN != 0.0f || sl.twistMax != 0.0f) {
            // swing-twist: twist axis = the bone direction (child hangs off parent),
            // plane axis = forward (+Z, the facing direction)
            JPH::SwingTwistConstraintSettings s;
            s.mSpace = JPH::EConstraintSpace::WorldSpace;
            s.mPosition1 = s.mPosition2 = pWorld;
            JPH::Vec3 twist = toJolt(bone.normalized());
            s.mTwistAxis1 = s.mTwistAxis2 = twist;
            s.mPlaneAxis1 = s.mPlaneAxis2 = JPH::Vec3::sAxisZ();
            s.mNormalHalfConeAngle = sl.coneN;
            s.mPlaneHalfConeAngle = sl.coneP;
            s.mTwistMinAngle = sl.twistMin;
            s.mTwistMaxAngle = sl.twistMax;
            return s.Create(*mBodyPtr[par], *mBodyPtr[i]);
        }
        return nullptr;   // no limits defined for this joint (shouldn't happen)
    }

    JPH::PhysicsSystem* mSys = nullptr;
    JPH::uint32 mGroupId = 0;
    float mTotalMass = JOLT_BASE_MASS_KG;
    float mPartMass[JOINT_COUNT] = {0};
    Vec3 mInvInertiaDiag[JOINT_COUNT];   // principal inverse inertias (per-axis PD)
    Quat mInertiaRot[JOINT_COUNT];       // principal-frame -> body-frame rotation
    JPH::Ref<JPH::GroupFilterTable> mGroupFilter;
    JPH::BodyID mBody[JOINT_COUNT];
    JPH::Body*  mBodyPtr[JOINT_COUNT] = {nullptr};
    JPH::TwoBodyConstraint* mConstraint[JOINT_COUNT] = {nullptr};
    Vec3  mTargetPos[JOINT_COUNT];
    Quat  mTargetRot[JOINT_COUNT];
    float mBlend[JOINT_COUNT] = {};   // set to 1.0f per joint in init()
    JPH::TwoBodyConstraint* mWeld = nullptr;
    JoltRagdoll* mWeldOther = nullptr;
    int mWeldJoint = -1, mWeldOtherJoint = -1;
};

} // namespace bannon
#endif // BANNON_USE_JOLT
