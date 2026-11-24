#pragma once
// BANNON_ROPE — the ring ropes: a segmented verlet sim + over-the-top detection
// (S5, from S3 §4.10 and S2 §12).
//
// SOURCES: Human Fall Flat (S3 §4.10 — ropes as chains of rigidbody capsules joined
// by limited joints, Target-tagged for grab priority, spline render through the
// physics bones) and Casual Pro Wrestling (S2 §12 — the verlet-style rope sim, bend
// under load, over-the-top-rope detection on the torso core, rope-hold-on and
// corner-stop chances). S3 §4.10 and S2 §12 are the teardowns; this header is the
// wire-up.
//
// TWO VIEWS, ONE ROPE: HFF builds ropes from rigidbody capsules + limited joints
// (a PhysX chain); CPW's is a verlet-style chain in a dedicated rope-physics library.
// Bannon's ring already has UBannonVerletRopesComponent on the match manager — the
// verlet view is the native law here (engine-agnostic, testable), and the HFF joint
// parameters are the tuning reference for the Chaos-side construction (segment count,
// joint limits, projection). The visual rope is a spline through the physics bones
// (HFF §4.10) — never the other way around.
//
// OVER-THE-TOP (S2 §12.2): track the torso CORE (between the thoracic-spine and
// stomach POIs — bannon_body.h corePosition) against the top-rope plane, accounting
// for rope bend; confirm on the fall-over animation; debounce while ragdolling on the
// apron (ragdoll inaccuracy used to prematurely revoke the decision).
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── rope construction (S3 §4.10, S2 §12.1) ──────────────────────────────────────────
// HFF: default 10 rigid segments, each a capsule rigidbody of 20 kg [HFF-PROVISIONAL],
// drag/angularDrag 0.1, joined by ConfigurableJoints: linear all Locked; angular all
// Limited to ±20° with limit springs (spring 100, damper 10) and angular drives
// (positionSpring 50); joint projection PositionAndRotation at 0.02 m (hard projection
// keeps the chain from stretching). A ring rope is TAUTER than HFF's hanging rope —
// fewer segments or tighter limits — but the construction is identical. S3 W5 says
// 8–12 segments for a ring rope; Bannon takes 10.
constexpr int   ROPE_SEGMENTS = 10;
constexpr float ROPE_SEGMENT_MASS_KG = 20.0f;      // [HFF-PROVISIONAL]
constexpr float ROPE_JOINT_LIMIT_DEG = 20.0f;      // [HFF-PROVISIONAL] ±20° angular
constexpr float ROPE_LIMIT_SPRING = 100.0f;        // [HFF-PROVISIONAL]
constexpr float ROPE_LIMIT_DAMPER = 10.0f;         // [HFF-PROVISIONAL]
constexpr float ROPE_ANGULAR_DRIVE_SPRING = 50.0f; // [HFF-PROVISIONAL]
constexpr float ROPE_PROJECTION_M = 0.02f;         // [HFF-PROVISIONAL] joint projection
constexpr float ROPE_SEGMENT_DRAG = 0.1f;          // [HFF-PROVISIONAL]

// Verlet tuning (BANNON TUNING — the sim below): 8 constraint iterations per step is
// the standard that keeps a 10-segment chain within 1% of rest length under load.
constexpr int   ROPE_CONSTRAINT_ITERATIONS = 8;
constexpr float ROPE_GRAVITY_MS2 = 9.81f;
// A ring rope is under tension: the verlet sim models it as a chain with both ends
// pinned (turnbuckle to turnbuckle) and a rest length slightly SHORTER than the span,
// so it hangs nearly straight and snaps back when displaced.
constexpr float ROPE_TENSION_SLACK = 0.98f;        // rest length = 98% of the span

// ── the verlet rope (S2 §12.1) ──────────────────────────────────────────────────────
// Positions + previous positions; gravity integrates, constraints pull segment pairs
// back to rest length. Pinned ends (turnbuckles) never move. Engine-agnostic: the UE
// side maps this to the verlet ropes component (or a Chaos cable) with the same
// parameters. Ropes BEND under load (S2 §12.1) — the bend is the sag, and the
// over-the-top detection reads it.
struct VerletRope {
    static constexpr int MAX_SEGMENTS = 12;
    int   segments = ROPE_SEGMENTS;      // 10 segments -> 11 points
    Vec3  pos[MAX_SEGMENTS + 1];
    Vec3  prev[MAX_SEGMENTS + 1];
    float restLenM = 0.6f;               // per-segment rest length (10 x 0.6 = 6 m span)
    bool  pinnedStart = true, pinnedEnd = true;

    void init(const Vec3& start, const Vec3& end) {
        for (int i = 0; i <= segments; ++i) {
            float t = (float)i / (float)segments;
            pos[i] = start + (end - start) * t;
            prev[i] = pos[i];
        }
        restLenM = (end - start).length() * ROPE_TENSION_SLACK / (float)segments;
    }
    float totalLengthM() const {
        float l = 0.0f;
        for (int i = 0; i < segments; ++i) l += (pos[i + 1] - pos[i]).length();
        return l;
    }
    float restTotalLengthM() const { return restLenM * (float)segments; }
    // Sag at the middle point: how far the rope's midpoint hangs below the straight
    // line between its ends (the bend the over-the-top detection accounts for).
    float midSagM() const {
        Vec3 mid = (pos[0] + pos[segments]) * 0.5f;
        Vec3 ropeMid = pos[segments / 2];
        return mid.y - ropeMid.y;   // positive = sagging below the line
    }
    // One verlet step: integrate gravity, then satisfy the distance constraints.
    // An external impulse (a body hitting the rope) is applied by displacing points
    // before the step — the caller owns the collision, the rope owns the response.
    void step(float dt) {
        Vec3 gravity(0.0f, -ROPE_GRAVITY_MS2 * dt * dt, 0.0f);
        for (int i = 0; i <= segments; ++i) {
            if ((i == 0 && pinnedStart) || (i == segments && pinnedEnd)) continue;
            Vec3 next = pos[i] + (pos[i] - prev[i]) * 0.99f + gravity;  // 1% damping
            prev[i] = pos[i];
            pos[i] = next;
        }
        for (int iter = 0; iter < ROPE_CONSTRAINT_ITERATIONS; ++iter) {
            for (int i = 0; i < segments; ++i) {
                Vec3 d = pos[i + 1] - pos[i];
                float len = d.length();
                if (len < 1e-6f) continue;
                float diff = (len - restLenM) / len * 0.5f;
                bool p0 = (i == 0 && pinnedStart), p1 = (i + 1 == segments && pinnedEnd);
                if (!p0 && !p1)      { pos[i] += d * diff;       pos[i + 1] -= d * diff; }
                else if (p0 && !p1) { pos[i + 1] -= d * diff * 2.0f; }
                else if (!p0 && p1) { pos[i] += d * diff * 2.0f; }
            }
        }
    }
};

// ── over-the-top-rope detection (S2 §12.2) ─────────────────────────────────────────
// The evaluated "core position" is between the thoracic spine and the stomach POIs
// (bannon_body.h corePosition). The wrestler is over the top rope when the core
// crosses the top-rope plane — accounting for the rope's bend (the sag lowers the
// effective plane at the crossing point) — and the decision is CONFIRMED on the
// fall-over animation (even if visually not over it — fixes small-body edge cases).
// Debounce: while ragdolling on the apron the decision must hold for the confirmation
// window (0.25 s, BANNON TUNING) or it is revoked — ragdoll inaccuracy used to flip
// the call (S2 §12.2).
constexpr float OVER_TOP_CONFIRM_SEC = 0.25f;

struct OverTopTracker {
    bool  over = false;
    float overTimeSec = 0.0f;   // how long the core has been past the plane

    // coreY = the wrestler's core height; ropeTopY = the top rope's height at the
    // crossing point MINUS the rope's sag there (the bend lowers the plane).
    // confirmedByAnimation = the fall-over animation is playing (S2 §12.2: over
    // whenever the animation plays, even if visually not over it).
    bool update(float coreY, float ropeTopY, bool confirmedByAnimation, float dt) {
        bool past = confirmedByAnimation || (coreY > ropeTopY);
        if (past) overTimeSec += dt;
        else      overTimeSec = 0.0f;
        over = overTimeSec >= OVER_TOP_CONFIRM_SEC;
        return over;
    }
    void reset() { over = false; overTimeSec = 0.0f; }
};

// ── rope-hold-on + corner-stop (S2 §7) ─────────────────────────────────────────────
// Holding Block while whipped into a rope INCREASES the chance to hold on; holding
// Block while whipped into a corner INCREASES the chance to stop. Base chances and
// Block bonuses are BANNON TUNING (CPW states the rule, not the numbers).
constexpr float ROPE_HOLD_ON_BASE = 0.25f;
constexpr float ROPE_HOLD_ON_BLOCK_BONUS = 0.45f;
constexpr float CORNER_STOP_BASE = 0.30f;
constexpr float CORNER_STOP_BLOCK_BONUS = 0.40f;

inline float ropeHoldOnChance(bool holdingBlock) {
    return ROPE_HOLD_ON_BASE + (holdingBlock ? ROPE_HOLD_ON_BLOCK_BONUS : 0.0f);
}
inline float cornerStopChance(bool holdingBlock) {
    return CORNER_STOP_BASE + (holdingBlock ? CORNER_STOP_BLOCK_BONUS : 0.0f);
}

} // namespace bannon
