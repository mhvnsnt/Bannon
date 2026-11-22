#pragma once
// BANNON native pose blending — blend, layer, and mirror whole poses on the 15-joint
// rig (industry-pull lane, 2026-11-19).
//
// WHY IT EXISTS: the engine blends ragdoll↔animation per joint (bannon_ragdoll.h) and
// retargets clips (tools/generative/retarget), but there is no native POSE algebra —
// no way to blend two poses, layer an additive flinch over a locomotion pose, mask a
// blend to the upper body, or mirror a move to the other side. Every animation system
// in a shipping game has these four operations (UE's BlendSpace/layered blend per
// bone, Unity's AvatarMask + additive layers); this header is Bannon's native set.
//
// A Pose is root position + root rotation + one LOCAL rotation per joint. Local
// rotations compose with the JOINT_PARENT hierarchy (bannon_rig.h) to give world
// orientations; the anim bridge (rollStableAim) turns world joint positions into bone
// aims at render time. Keeping poses as rotations (not positions) is what makes
// blending correct across different body sizes — the same blend works for a
// cruiserweight and a heavyweight because bone lengths never enter the math.
//
// MIRRORING: a mirrored move (e.g. "Chokeslam 1" done with the left arm instead of
// the right) is a NEW MOVE with a NEW NAME per Mars's variant rule — mirrorPose is
// the tool that builds it from the original clip's pose stream, not a runtime cheat.
#include "bannon_core.h"
#include "bannon_rig.h"
#include <cmath>

namespace bannon {

// ── quaternion helpers (bannon_math.h has no slerp — these live here) ────────────────
inline Quat quatNlerp(const Quat& a, const Quat& b, float t) {
    float d = a.x * b.x + a.y * b.y + a.z * b.z + a.w * b.w;
    float s = (d < 0.0f) ? -1.0f : 1.0f;   // take the short arc
    Quat q(a.x + (s * b.x - a.x) * t, a.y + (s * b.y - a.y) * t,
           a.z + (s * b.z - a.z) * t, a.w + (s * b.w - a.w) * t);
    q.normalize();
    return q;
}

inline Quat quatSlerp(const Quat& a, const Quat& b, float t) {
    float d = a.x * b.x + a.y * b.y + a.z * b.z + a.w * b.w;
    float s = 1.0f;
    if (d < 0.0f) { d = -d; s = -1.0f; }
    if (d > 0.9995f) return quatNlerp(a, b, t);   // near-identical: nlerp is fine
    float th = std::acos(d);
    float sinTh = std::sin(th);
    float wa = std::sin((1.0f - t) * th) / sinTh;
    float wb = std::sin(t * th) / sinTh * s;
    Quat q(a.x * wa + b.x * wb, a.y * wa + b.y * wb, a.z * wa + b.z * wb, a.w * wa + b.w * wb);
    q.normalize();
    return q;
}

// raise a rotation to a fractional power: q^w is the same axis, w× the angle.
// This is what makes additive layers and partial blends exact instead of approximate.
inline Quat quatPow(const Quat& q, float w) {
    float ww = q.w < -1.0f ? -1.0f : (q.w > 1.0f ? 1.0f : q.w);
    float halfAng = std::acos(ww);
    if (halfAng < 1e-6f) return Quat();
    float s = std::sin(halfAng);
    float k = std::sin(halfAng * w) / s;
    Quat r(q.x * k, q.y * k, q.z * k, std::cos(halfAng * w));
    r.normalize();
    return r;
}

// ── the pose ─────────────────────────────────────────────────────────────────────────
struct Pose {
    Vec3 rootPos;                  // pelvis world position
    Quat rootRot;                  // pelvis world rotation
    Quat local[JOINT_COUNT];       // local rotation per joint (identity = rest pose)

    void identity() {
        rootPos = JOINT_REST[J_PELVIS];
        rootRot = Quat();
        for (int i = 0; i < JOINT_COUNT; ++i) local[i] = Quat();
    }
};

// Blend two poses: t=0 is `a`, t=1 is `b`. Root lerps, joints slerp.
inline void blendPose(const Pose& a, const Pose& b, float t, Pose& out) {
    t = t < 0.0f ? 0.0f : (t > 1.0f ? 1.0f : t);
    out.rootPos = a.rootPos + (b.rootPos - a.rootPos) * t;
    out.rootRot = quatSlerp(a.rootRot, b.rootRot, t);
    for (int i = 0; i < JOINT_COUNT; ++i) out.local[i] = quatSlerp(a.local[i], b.local[i], t);
}

// Masked blend: per-joint weights (0 = `a`, 1 = `b`). The classic use is an
// upper-body layer over a lower-body base — e.g. a taunt's arms over a walk's legs —
// which is UE's "layered blend per bone" / Unity's AvatarMask. Root uses weights[0]
// (pelvis) so the body never splits from its own root.
inline void blendPoseMasked(const Pose& a, const Pose& b, const float weights[JOINT_COUNT], Pose& out) {
    float wr = weights[J_PELVIS] < 0.0f ? 0.0f : (weights[J_PELVIS] > 1.0f ? 1.0f : weights[J_PELVIS]);
    out.rootPos = a.rootPos + (b.rootPos - a.rootPos) * wr;
    out.rootRot = quatSlerp(a.rootRot, b.rootRot, wr);
    for (int i = 0; i < JOINT_COUNT; ++i) {
        float w = weights[i] < 0.0f ? 0.0f : (weights[i] > 1.0f ? 1.0f : weights[i]);
        out.local[i] = quatSlerp(a.local[i], b.local[i], w);
    }
}

// Fill a mask for the upper body (chest/head/arms = 1, pelvis/legs = 0) or lower body.
inline void upperBodyMask(float weights[JOINT_COUNT]) {
    for (int i = 0; i < JOINT_COUNT; ++i) weights[i] = 0.0f;
    weights[J_CHEST] = weights[J_HEAD] = 1.0f;
    weights[J_SHL] = weights[J_ELL] = weights[J_HAL] = 1.0f;
    weights[J_SHR] = weights[J_ELR] = weights[J_HAR] = 1.0f;
    weights[J_PELVIS] = 0.5f;   // pelvis half-blends so the torso doesn't shear off the hips
}
inline void lowerBodyMask(float weights[JOINT_COUNT]) {
    for (int i = 0; i < JOINT_COUNT; ++i) weights[i] = 0.0f;
    weights[J_PELVIS] = weights[J_HIPL] = weights[J_KNL] = weights[J_FTL] = 1.0f;
    weights[J_HIPR] = weights[J_KNR] = weights[J_FTR] = 1.0f;
}

// Additive layer: apply `delta` (a pose of RELATIVE rotations, e.g. a flinch or a
// breathing layer) on top of `base` at strength `w`. delta rotations are raised to
// the power w so 0.5 means "half the flinch", exactly. Root position adds scaled.
inline void additivePose(const Pose& base, const Pose& delta, float w, Pose& out) {
    out.rootPos = base.rootPos + (delta.rootPos - JOINT_REST[J_PELVIS]) * w;
    out.rootRot = base.rootRot * quatPow(delta.rootRot, w);
    for (int i = 0; i < JOINT_COUNT; ++i) out.local[i] = base.local[i] * quatPow(delta.local[i], w);
}

// Mirror a pose across the sagittal (left/right) plane: left and right joints swap,
// and each rotation is reflected (axis x stays, y/z flip — the conjugation of a
// rotation by the x=0 reflection). mirrorPose(mirrorPose(p)) == p. Root x flips sign.
inline void mirrorPose(const Pose& in, Pose& out) {
    static const int MIRROR_JOINT[JOINT_COUNT] = {
        J_PELVIS, J_CHEST, J_HEAD,
        J_SHR, J_ELR, J_HAR, J_SHL, J_ELL, J_HAL,   // L arm <-> R arm
        J_HIPR, J_KNR, J_FTR, J_HIPL, J_KNL, J_FTL  // L leg <-> R leg
    };
    auto mirrorQ = [](const Quat& q) { Quat r(q.x, -q.y, -q.z, q.w); r.normalize(); return r; };
    out.rootPos = Vec3(-in.rootPos.x, in.rootPos.y, in.rootPos.z);
    out.rootRot = mirrorQ(in.rootRot);
    for (int i = 0; i < JOINT_COUNT; ++i) out.local[i] = mirrorQ(in.local[MIRROR_JOINT[i]]);
}

// World joint positions for a pose: forward-kinematics through the hierarchy using
// the rest bone lengths. This is what the IK solvers consume (solve on FK positions,
// then write the solved rotations back through the anim bridge).
inline void poseWorldPositions(const Pose& p, Vec3 out[JOINT_COUNT]) {
    // world rotation per joint, then walk the hierarchy placing each joint at its
    // parent's position + rotated rest offset.
    Quat worldRot[JOINT_COUNT];
    for (int i = 0; i < JOINT_COUNT; ++i) {
        int par = JOINT_PARENT[i];
        Quat parentRot = (par < 0) ? p.rootRot : worldRot[par];
        worldRot[i] = parentRot * p.local[i];
    }
    for (int i = 0; i < JOINT_COUNT; ++i) {
        int par = JOINT_PARENT[i];
        if (par < 0) { out[i] = p.rootPos; continue; }
        Vec3 restOff = JOINT_REST[i] - JOINT_REST[par];
        out[i] = out[par] + worldRot[par].rotate(restOff);
    }
}

} // namespace bannon
