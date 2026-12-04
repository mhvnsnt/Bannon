#pragma once
// BANNON native solvers — a first batch of the "bricks 245–444" active-ragdoll directives ported into
// the real C++ core (not the src/engine speculative stubs). Each is a pure, testable function that
// builds on bannon_math / bannon_core / bannon_ragdoll. Brick numbers reference the owner's spec list.
#include "bannon_ragdoll.h"
#include "bannon_core.h"
#include <vector>

namespace bannon {

// ── Brick 247 — BLUNT FORCE KINETIC SHOCKWAVE PROPAGATION ─────────────────────────────────────────
// Bleed a strike's force down a bone chain (e.g. shoulder→elbow→wrist), attenuating per hop, and push
// each body along `dir`. Returns the force that reaches the chain's end (what the mat/next body feels).
inline float propagateShockwave(std::vector<RigidBody*>& chain, float impact, const Vec3& dir,
                                float attenPerHop = 0.55f) {
    float f = impact;
    Vec3 d = dir.normalized();
    for (RigidBody* b : chain) {
        b->force += d * (f * 0.02f);     // same impulse scale as resolveStrike
        f *= attenPerHop;                // energy dissipates down the chain
    }
    return f;
}

// ── Brick 246 / 321 — DYNAMIC SPINAL TORSION & TWISTING LIMITER ───────────────────────────────────
// Clamp a joint's target rotation to within `maxRad` of its rest — kills 360° spin/flip artifacts and
// enforces physiological range on multi-axis twisting grapples. (Quaternion "clamp toward rest".)
inline Quat clampJointRotation(const Quat& q, const Quat& rest, float maxRad) {
    // relative rotation rest^-1 * q
    Quat rel = rest.conjugate() * q;
    rel.normalize();
    float w = rel.w < -1.0f ? -1.0f : (rel.w > 1.0f ? 1.0f : rel.w);
    float ang = 2.0f * std::acos(w);
    if (ang <= maxRad || ang < 1e-6f) return q;
    float t = maxRad / ang;                 // scale the relative rotation down
    // slerp rest -> q by t  (nlerp is fine at these angles, then renormalize)
    Quat out(rest.x + (q.x - rest.x) * t, rest.y + (q.y - rest.y) * t,
             rest.z + (q.z - rest.z) * t, rest.w + (q.w - rest.w) * t);
    out.normalize();
    return out;
}

// ── Brick 298 — DYNAMIC IMPACT FORCE SCALING PER BODY ZONE ────────────────────────────────────────
// Route raw force through a per-zone multiplier: head is fragile, torso soaks, limbs middling.
inline float zoneImpactMultiplier(int joint) {
    switch (joint) {
        case J_HEAD:                       return 1.5f;   // head/neck — whiplash prone
        case J_CHEST: case J_PELVIS:       return 1.0f;   // core — reference
        case J_SHL: case J_SHR:
        case J_HIPL: case J_HIPR:          return 0.85f;  // proximal limb roots
        default:                           return 0.7f;   // distal limbs — least damage transfer
    }
}

// ── Brick 290 — DYNAMIC MASS RATIO THROW STABILIZER ───────────────────────────────────────────────
// A lifter's COM destabilizes when hoisting a heavier opponent unless momentum compensates.
// Returns a stability scalar in [0,1]; canLift() thresholds it. (Mirrors the web canLiftOpponent.)
inline float liftStability(float lifterMass, float targetMass, float momentum /*0..1*/) {
    if (targetMass < 1e-3f) return 1.0f;
    float ratio = lifterMass / targetMass;            // >1 = lifter heavier (easy)
    float s = ratio - 1.0f + momentum * 0.6f + 0.15f; // momentum + a small base allowance
    return s < 0.0f ? 0.0f : (s > 1.0f ? 1.0f : s);
}
inline bool canLift(float lifterMass, float targetMass, float momentum) {
    return liftStability(lifterMass, targetMass, momentum) > 0.05f;
}

// ── LIFT EXERTION (struggle lifts / botched lifts) — the muscle side of a lift ────────────────────
// Mirrored 1:1 by window.BANNON_LIFTPHYS.model in BANNON_v150.html (tools/harness/lift_model_parity.cjs
// runs both and compares). liftStability()/canLift() above stay as they are; this is the layer under them.
//
// FATIGUE = the Xia & Frey-Law three-compartment motor-unit model (J Biomech 2008,
// doi:10.1016/j.jbiomech.2008.07.013): motor units are Resting (MR), Active (MA) or Fatigued (MF);
// a bounded proportional controller C(t) recruits MR->MA toward the target load, F moves MA->MF and
// R returns MF->MR. F and R are the "General" row of Frey-Law et al. 2012, Table 1 (PMC3397684).
// MF recovers ten times slower than it builds, so a grinding lift leaves exhaustion that carries into
// the next one. LIFT_TIME_COMPRESSION is the one game-tuning number: a match runs a lift in seconds,
// the paper's rates are per second of a held contraction.
constexpr float LIFT_F = 0.00970f, LIFT_R = 0.00091f;     // Frey-Law 2012 Table 1, "General"
constexpr float LIFT_TIME_COMPRESSION = 6.0f;             // GAME TUNING (documented, not from a paper)
constexpr float LIFT_LD = 10.0f, LIFT_LR = 10.0f;          // controller gains, Xia & Frey-Law 2008
constexpr float LIFT_LOAD_SCALE = 0.62f;   // equal mass, average strength, fresh, no resistance = 57% MVC
constexpr float LIFT_HILL_K = 0.25f;       // Hill (1938) curvature a/F0
constexpr float LIFT_L_REF  = 0.60f;       // load fraction at which the hoist plays at its authored speed
constexpr float LIFT_SINK   = 1.6f;        // eccentric slip rate once the load beats the lifter
// Stamina drained per second per unit of active motor units during a hoist (MAX_STAMINA 440
// scale). From docs/STRUGGLE_LIFT_RESEARCH.md section 6 — homed here (M5) so UE + web share
// it; it was web-only before, and the UE move-execution seam integrates it over the hoist.
constexpr float LIFT_STAMINA_DRAIN_PER_SEC = 16.0f;

struct LiftFatigue { float MA = 0.0f, MR = 1.0f, MF = 0.0f; };

inline float liftClamp(float v, float lo, float hi) { return v < lo ? lo : (v > hi ? hi : v); }

// one fixed step of the three-compartment model toward target load TL (fraction of max voluntary force)
inline void fatigueStep(LiftFatigue& m, float TL, float dt) {
    TL = liftClamp(TL, 0.0f, 1.0f);
    float C;
    if (m.MA < TL) C = (m.MR > TL - m.MA) ? LIFT_LD * (TL - m.MA) : LIFT_LD * m.MR;
    else           C = LIFT_LR * (TL - m.MA);
    const float F = LIFT_F * LIFT_TIME_COMPRESSION, R = LIFT_R * LIFT_TIME_COMPRESSION;
    float dMA = C - F * m.MA, dMR = -C + R * m.MF, dMF = F * m.MA - R * m.MF;
    m.MA = liftClamp(m.MA + dMA * dt, 0.0f, 1.0f);
    m.MR = liftClamp(m.MR + dMR * dt, 0.0f, 1.0f);
    m.MF = liftClamp(m.MF + dMF * dt, 0.0f, 1.0f);
    float s = m.MA + m.MR + m.MF;                       // the three compartments always sum to 1
    if (s > 1e-6f) { m.MA /= s; m.MR /= s; m.MF /= s; }
}
inline float liftAvailable(const LiftFatigue& m) { return m.MA + m.MR; }   // = 1 - MF

// Strength-weighted mass parity: the lifter's mass times his strength factor over the
// target's mass. The same formula BANNON_REACH.liftCheck uses (and the test's srOf) —
// one home, so the UE seam, the tests, and the web can never drift apart. str01 is the
// lifter's strength 0..1; 0.6 is league-average (the LIFT_LOAD_SCALE comment's arithmetic:
// equal mass, str 0.6, fresh, no resistance = 57% MVC).
inline float liftStrengthRatio(float massA, float massV, float str01) {
    float mv = massV < 1.0f ? 1.0f : massV;
    return massA * (0.55f + 0.9f * liftClamp(str01, 0.f, 1.f)) / mv;
}

// target load as a fraction of the lifter's max force. strengthRatio = lifterMass*(0.55+0.9*str)/targetMass
// (the same strength-weighted mass parity BANNON_REACH.liftCheck uses); stamina and the target's
// resistance raise it.
inline float liftTargetLoad(float strengthRatio, float stam01, float resist01) {
    float sr = strengthRatio < 0.05f ? 0.05f : strengthRatio;
    return LIFT_LOAD_SCALE * (1.0f + 0.45f * liftClamp(resist01, 0.f, 1.f))
         / (sr * (0.72f + 0.28f * liftClamp(stam01, 0.f, 1.f)));
}

// how hard the held man fights it. A knocked-out body is dead weight with no resistance; poise and
// stamina decide how much a conscious one can fight, and mashing adds to it.
inline float liftResistance(float poise01, float stam01, bool conscious, float mash01) {
    if (!conscious) return 0.0f;
    return liftClamp(0.6f * liftClamp(poise01, 0.f, 1.f) * (0.35f + 0.65f * liftClamp(stam01, 0.f, 1.f))
                     + 0.4f * liftClamp(mash01, 0.f, 1.f), 0.0f, 1.0f);
}

// Hill force-velocity: the heavier the load relative to what the muscles can give right now
// (L = load / available), the slower it rises; at L = 1 it stalls; past it the load wins and comes
// down. Normalised so L <= LIFT_L_REF plays at the authored speed (1.0) — clean lifts never slow down.
inline float hillLiftRate(float L) {
    if (L < 1.0f) {
        float v    = (1.0f - L) / (1.0f + L / LIFT_HILL_K);
        float vref = (1.0f - LIFT_L_REF) / (1.0f + LIFT_L_REF / LIFT_HILL_K);
        return v / vref > 1.0f ? 1.0f : v / vref;
    }
    float s = -LIFT_SINK * (L - 1.0f);
    return s < -1.5f ? -1.5f : s;
}

// ── Brick 250 — ACTIVE RAGDOLL TENSION RECOVERY INTERPOLATOR ──────────────────────────────────────
// Blend a joint from limp (blend→0 after a hit) back to fully motored (1.0) — the "heap of canvas back
// to structural muscle tension" transition. Mutates and returns the new blend.
inline float recoverTension(float blend, float dt, float rate = 2.2f) {
    blend += (1.0f - blend) * (rate * dt);
    return blend > 1.0f ? 1.0f : blend;
}

// ── Brick 270 — DYNAMIC KNEE BUCKLING COLLAPSE ────────────────────────────────────────────────────
// Vertical load beyond the leg's remaining integrity triggers a buckle (knee flexes / fighter drops).
inline bool kneeBuckles(float verticalLoad, float legDamage01 /*0 fresh .. 1 destroyed*/) {
    float threshold = MAX_BODY_VEL * (1.0f - 0.6f * legDamage01);  // damaged legs give sooner
    return verticalLoad > threshold;
}

// ── Brick 425 / 430 — PROCEDURAL KICKOUT / PIN CONSTRAINT BREAKER ─────────────────────────────────
// Upward explosive impulse that dislodges a pinning attacker, driven by the pinned fighter's remaining
// health + stamina. Below a floor it fails (the pin holds → the count continues).
inline float kickoutImpulse(float hpFrac /*0..1*/, float stamFrac /*0..1*/) {
    float e = hpFrac * 0.5f + stamFrac * 0.5f;
    return e < 0.18f ? 0.0f : e * MAX_BODY_VEL;   // <0.18 combined reserve => no kickout
}

} // namespace bannon
