#pragma once
// BANNON native IK — two-bone analytic IK + FABRIK, the solvers that USE the move-study
// data (industry-pull lane, 2026-11-19).
//
// WHY IT EXISTS: lanes K1/K2/K3 derived per-move IK targets (hand/foot positions, pole
// directions, receiver reactions) from the real AKI / 2K19 / Tekken clips — but the
// native engine had NO inverse-kinematics solver to consume them. The web side has
// three.js's CCDIKSolver (assets/vendor/CCDIKSolver.js, MIT) and the anim bridge has
// roll-stable bone aim (bannon_anim_bridge.h), but nothing in native turns a target
// into a solved limb. This header is that solver, engine-agnostic and testable.
//
// ALGORITHMS (public, standard — original implementation, no vendored code):
//   - Two-bone analytic IK: the law-of-cosines solution every game engine ships
//     (UE "Two Bone IK", Unity's Animation Rigging two-bone constraint). Exact, one
//     pass, O(1). Used for arms and legs.
//   - FABRIK (Forward And Backward Reaching Inverse Kinematics): Aristidou & Lasenby,
//     "FABRIK: A fast, iterative solver for the Inverse Kinematics problem", Graphical
//     Models 73 (2011). Used for multi-joint chains (spine, grapple reaches, rope
//     grabs). Pole vectors snap the bend plane each iteration (the standard FABRIK
//     pole treatment used in UE's FABRIK node).
//
// POLE VECTORS: a pole is the direction the middle joint bends TOWARD — elbows point
// back/down, knees point forward. The move-study lanes record pole directions per move
// (K1 §4); feed them here and the solved limb bends the way the source clip bent.
//
// WIRING: solveArm/solveLeg take the live 15-joint rig positions (bannon_rig.h) and
// write solved joint positions back. The caller then re-aims bones with
// rollStableAim (bannon_anim_bridge.h) — positions in, rotations out. The Jolt side
// (bannon_jolt.h) feeds the same solved positions to the SixDOF motors as targets.
#include "bannon_core.h"
#include "bannon_rig.h"
#include <cmath>

namespace bannon {

// ── small helpers ────────────────────────────────────────────────────────────────────
inline Vec3 ikClampLen(const Vec3& v, float maxLen) { return v.clampedLength(maxLen); }

// any unit vector perpendicular to `d` (stable pick: least-parallel axis)
inline Vec3 ikAnyPerp(const Vec3& d) {
    Vec3 n = d.normalized();
    float ax = std::fabs(n.x), ay = std::fabs(n.y), az = std::fabs(n.z);
    Vec3 ref = (ax <= ay && ax <= az) ? Vec3(1, 0, 0) : (ay <= az) ? Vec3(0, 1, 0) : Vec3(0, 0, 1);
    return n.cross(ref).normalized();
}

// ── TWO-BONE ANALYTIC IK ─────────────────────────────────────────────────────────────
// Solves root -> mid -> end so `end` lands on `target`, with the middle joint bending
// toward `pole`. Lengths a (root->mid) and b (mid->end) are FIXED (bone lengths).
// Returns false only if the chain is degenerate (zero-length bone). If the target is
// out of reach, the limb stretches straight toward it (end lands at max reach, not at
// the target — the caller can read `reached` to know).
struct TwoBoneResult {
    Vec3 mid;       // solved middle-joint position (elbow / knee)
    Vec3 end;       // solved end position (hand / foot)
    bool reached;   // true when the target was within reach
};

inline TwoBoneResult solveTwoBone(const Vec3& root, const Vec3& midRest, const Vec3& endRest,
                                  const Vec3& target, const Vec3& pole) {
    TwoBoneResult r;
    float a = (midRest - root).length();
    float b = (endRest - midRest).length();
    if (a < 1e-6f || b < 1e-6f) { r.mid = midRest; r.end = endRest; r.reached = false; return r; }

    Vec3 toT = target - root;
    float d = toT.length();
    float maxReach = a + b - 1e-4f;              // epsilon keeps the elbow off the singular straight line
    float minReach = std::fabs(a - b) + 1e-4f;   // too-close target: fold, don't invert
    r.reached = (d <= maxReach && d >= minReach);
    float dc = d > maxReach ? maxReach : (d < minReach ? minReach : d);
    Vec3 dir = (d < 1e-6f) ? Vec3(0, -1, 0) : toT * (1.0f / d);
    Vec3 aimTarget = root + dir * dc;

    // bend plane: pole's component perpendicular to the aim direction
    Vec3 polePerp = pole - dir * pole.dot(dir);
    if (polePerp.lengthSq() < 1e-8f) polePerp = ikAnyPerp(dir);
    polePerp = polePerp.normalized();

    // law of cosines: angle at the root between the aim direction and the first bone
    float cosA = (a * a + dc * dc - b * b) / (2.0f * a * dc);
    cosA = cosA < -1.0f ? -1.0f : (cosA > 1.0f ? 1.0f : cosA);
    float sinA = std::sqrt(1.0f - cosA * cosA);
    r.mid = root + dir * (a * cosA) + polePerp * (a * sinA);
    r.end = aimTarget;
    return r;
}

// ── FABRIK ───────────────────────────────────────────────────────────────────────────
// Iterative solver for a chain of N+1 points with fixed segment lengths. `pts` holds
// the chain (pts[0] = root, fixed in place; pts[N] = end effector). `lengths[i]` is
// the rest length of segment i (pts[i] -> pts[i+1]). Solves IN PLACE.
// `pole` (optional, pass nullptr to skip) snaps every intermediate joint's bend into
// the pole plane each iteration — the same pole-vector behaviour as the two-bone solver.
// Returns the number of iterations run; `endErr` receives the final |end - target|.
// Unreachable target: the chain stretches straight toward it (same as two-bone).
inline int solveFabrik(Vec3* pts, const float* lengths, int nSegs, const Vec3& target,
                       const Vec3* pole, int maxIters, float tol, float& endErr) {
    if (nSegs < 1) { endErr = 0.0f; return 0; }
    Vec3 root = pts[0];
    float totalLen = 0.0f;
    for (int i = 0; i < nSegs; ++i) totalLen += lengths[i];

    // unreachable: stretch straight at the target
    if ((target - root).length() >= totalLen) {
        Vec3 dir = (target - root).normalized();
        for (int i = 0; i < nSegs; ++i) pts[i + 1] = pts[i] + dir * lengths[i];
        endErr = (pts[nSegs] - target).length();
        return 0;
    }

    int it = 0;
    for (; it < maxIters; ++it) {
        // pole snap FIRST: rotate each intermediate joint around the root->end axis
        // so its bend offset points at the pole (keeps elbows/knees bending the
        // right way). It runs before the passes because the snap moves joints off
        // their exact segment lengths; the passes that follow restore them, so the
        // final state has exact lengths AND the right bend plane.
        if (pole) {
            Vec3 axis = pts[nSegs] - pts[0];
            float al = axis.length();
            if (al > 1e-6f) {
                axis = axis * (1.0f / al);
                Vec3 pp = *pole - axis * pole->dot(axis);
                if (pp.lengthSq() > 1e-8f) {
                    pp = pp.normalized();
                    for (int i = 1; i < nSegs; ++i) {
                        Vec3 rel = pts[i] - pts[0];
                        float along = rel.dot(axis);
                        Vec3 off = rel - axis * along;
                        float ol = off.length();
                        if (ol < 1e-6f) continue;
                        Vec3 offDir = off * (1.0f / ol);
                        float c = offDir.dot(pp);
                        c = c < -1.0f ? -1.0f : (c > 1.0f ? 1.0f : c);
                        float ang = std::acos(c);
                        if (ang < 1e-4f) continue;
                        // rotate the offset around the axis toward the pole (Rodrigues)
                        Vec3 k = offDir.cross(pp);
                        if (k.lengthSq() < 1e-10f) continue;   // exactly opposite: no unique rotation, leave it
                        k = k.normalized();
                        float s = std::sin(ang), cc = std::cos(ang);
                        Vec3 rot = offDir * cc + k.cross(offDir) * s + k * (k.dot(offDir) * (1.0f - cc));
                        pts[i] = pts[0] + axis * along + rot * ol;
                    }
                }
            }
        }
        // backward: pin the end at the target, pull each joint toward its child
        pts[nSegs] = target;
        for (int i = nSegs - 1; i >= 0; --i) {
            Vec3 d = pts[i] - pts[i + 1];
            float l = d.length();
            pts[i] = (l < 1e-8f) ? pts[i + 1] : pts[i + 1] + d * (lengths[i] / l);
        }
        // forward: pin the root, push each joint away from its parent
        pts[0] = root;
        for (int i = 0; i < nSegs; ++i) {
            Vec3 d = pts[i + 1] - pts[i];
            float l = d.length();
            pts[i + 1] = (l < 1e-8f) ? pts[i] : pts[i] + d * (lengths[i] / l);
        }
        endErr = (pts[nSegs] - target).length();
        if (endErr <= tol) { ++it; break; }
    }
    endErr = (pts[nSegs] - target).length();
    return it;
}

// ── RIG WRAPPERS (the 15-joint rig) ──────────────────────────────────────────────────
// All wrappers read/write plain Vec3[JOINT_COUNT] position arrays (the rig's live
// joint positions, or JOINT_REST for a T-pose solve). They do NOT move the pelvis —
// the root stays where the locomotion/physics put it; only the limb chain moves.

// Arm: shoulder -> elbow -> hand. Pole: elbow points back-and-down in a neutral
// grapple stance; the move-study lanes supply the per-move pole.
inline TwoBoneResult solveArm(Vec3 pos[JOINT_COUNT], int shoulder, int elbow, int hand,
                              const Vec3& target, const Vec3& pole) {
    TwoBoneResult r = solveTwoBone(pos[shoulder], pos[elbow], pos[hand], target, pole);
    pos[elbow] = r.mid; pos[hand] = r.end;
    return r;
}

// Leg: hip -> knee -> foot. Pole: knees point forward (the fighter's facing).
inline TwoBoneResult solveLeg(Vec3 pos[JOINT_COUNT], int hip, int knee, int foot,
                              const Vec3& target, const Vec3& pole) {
    TwoBoneResult r = solveTwoBone(pos[hip], pos[knee], pos[foot], target, pole);
    pos[knee] = r.mid; pos[foot] = r.end;
    return r;
}

// Foot plant: plant a foot flat on the ground at (x, z), keeping the ankle at its
// rest height above the ground (the foot bone is short; the sole sits on the mat).
// `facing` is the fighter's forward — the knee pole. Returns the two-bone result.
// ANATOMY NOTE: the leg is 0.87 m long and the hip sits at 0.92 m in the rest pose,
// so the foot can only reach the ground when the pelvis is lowered (a crouch/step)
// — the locomotion layer owns the pelvis height, this solver only places the foot.
// If the target is out of reach the leg stretches toward it and `reached` is false.
inline TwoBoneResult plantFoot(Vec3 pos[JOINT_COUNT], int hip, int knee, int foot,
                               float groundX, float groundZ, float groundY,
                               const Vec3& facing) {
    float ankleH = JOINT_REST[foot].y - 0.05f;   // sole on the mat, ankle just above it
    if (ankleH < 0.02f) ankleH = 0.02f;
    return solveLeg(pos, hip, knee, foot, Vec3(groundX, groundY + ankleH, groundZ), facing);
}

// Spine chain (pelvis -> chest -> head) via FABRIK: aim the head at a look target
// while the pelvis stays put. Useful for taunt look-at, submission head cranks, and
// the "watch the opponent" idle. `pole` = the direction the chest leans (usually up/back).
inline int solveSpine(Vec3 pos[JOINT_COUNT], const Vec3& headTarget, const Vec3& pole,
                      float& endErr) {
    Vec3 pts[3] = { pos[J_PELVIS], pos[J_CHEST], pos[J_HEAD] };
    float len[2] = { (JOINT_REST[J_CHEST] - JOINT_REST[J_PELVIS]).length(),
                     (JOINT_REST[J_HEAD] - JOINT_REST[J_CHEST]).length() };
    int it = solveFabrik(pts, len, 2, headTarget, &pole, 20, 1e-3f, endErr);
    pos[J_CHEST] = pts[1]; pos[J_HEAD] = pts[2];
    return it;
}

// Grapple hand: drive a hand to a point on the OPPONENT (a POI from bannon_body.h —
// e.g. the wrist, the waist, the back of the neck) so the grab visually connects
// instead of floating in air. The pole keeps the elbow out of the opponent's body:
// default pole = away from the opponent's chest, slightly down.
inline TwoBoneResult grappleHand(Vec3 pos[JOINT_COUNT], int shoulder, int elbow, int hand,
                                 const Vec3& opponentPoint, const Vec3& opponentChest) {
    Vec3 pole = (pos[shoulder] - opponentChest); pole.y -= 0.4f;
    if (pole.lengthSq() < 1e-6f) pole = Vec3(0, -1, 0);
    return solveArm(pos, shoulder, elbow, hand, opponentPoint, pole.normalized());
}

} // namespace bannon
