#pragma once
// BANNON_BODY — the Body Description: one body data model drives the ragdoll, the IK,
// the grapple range, and the lift physics (S5, from S2 Casual Pro Wrestling §3).
//
// SOURCE: Casual Pro Wrestling's Community Content Creation Package (CCCP), MIT license,
// Codeberg CasualProWrestling/CCCP — the game's real shared code for the body/ragdoll
// system (BodyDescription, the 147-point POI enum, the 15-part ragdoll enum, the
// per-part mass-density table, the 64-scanner body fit). The numbers below are that
// public MIT-licensed code's numbers, reused with attribution; the Bannon code around
// them is original. S2 §3 is the teardown; this header is the wire-up.
//
// WHY IT EXISTS: today Bannon's ragdoll masses, grapple reach, and lift weights are
// hand-tuned per character (or flat constants). CPW derives ALL of them from the body
// geometry: scan the model once, and the ragdoll, the IK targets, the grapple range,
// and the lift cost all fall out of the same data. A heavyweight's limbs hit harder
// and fall harder because they ARE heavier — no per-character tuning table.
//
// THE 15 PARTS map 1:1 onto Bannon's existing 15-joint rig (bannon_core.h Joint):
// CPW Hips->J_PELVIS, Spine->J_CHEST, Head->J_HEAD, UpperArm->Shoulder, LowerArm->
// Elbow, Hand->Hand, UpperLeg->Hip, LowerLeg->Knee, Foot->Foot (ragdollPartForJoint).
// The torso is TWO boxes (upper/lower), which is what lets the body fold at the waist
// in ragdoll — the native rig already has that split (pelvis/chest).
//
// THE 64-SCANNER FIT (S2 §3.4) is a UE editor tool, not a native law: 64 scanners
// raycast the T-posed model, and the compiled output — the 15 part volumes, the
// segment lengths, and the POI positions — is what this header consumes
// (BodyDescription::fromScan). The scanner tool itself is a follow-up; the contract
// it must fill is the struct below. CAW builds the same description from its morphs.
//
// POI COUNT HONESTY: S2 §3.3 enumerates CPW's 147 points in prose; expanding that
// prose gives 146 named anchors here (the prose elides one name — the count is kept
// honest rather than inventing a name). Every anchor the laws consume (reach, height,
// core position, grapple points) is present.
#include "bannon_core.h"
#include <cmath>

namespace bannon {

// ── the 15-part ragdoll (S2 §3.1) ────────────────────────────────────────────────────
// Collider shapes: boxes for torso/head/hands/feet, cylinders for limbs. No separate
// chest, no finger/toe bodies, no neck body.
enum RagdollPart {
    PART_HIPS = 0, PART_SPINE, PART_HEAD,
    PART_UPPER_ARM_L, PART_LOWER_ARM_L, PART_HAND_L,
    PART_UPPER_ARM_R, PART_LOWER_ARM_R, PART_HAND_R,
    PART_UPPER_LEG_L, PART_LOWER_LEG_L, PART_FOOT_L,
    PART_UPPER_LEG_R, PART_LOWER_LEG_R, PART_FOOT_R,
    RAGDOLL_PART_COUNT
};

enum RagdollColliderShape { SHAPE_BOX = 0, SHAPE_CYLINDER };

// S2 §3.1: torso/head/hands/feet are boxes, limbs are cylinders.
inline RagdollColliderShape partColliderShape(RagdollPart p) {
    switch (p) {
        case PART_UPPER_ARM_L: case PART_LOWER_ARM_L:
        case PART_UPPER_ARM_R: case PART_LOWER_ARM_R:
        case PART_UPPER_LEG_L: case PART_LOWER_LEG_L:
        case PART_UPPER_LEG_R: case PART_LOWER_LEG_R:
            return SHAPE_CYLINDER;
        default:
            return SHAPE_BOX;
    }
}

// ── mass from volume x per-part density (S2 §3.2, MIT CCCP numbers) ─────────────────
// REFERENCE_MASS_CONCENTRATION, kg/m^3, in RagdollPart order. The densities are tuned
// so the sum matches a realistic human weight for the reference body: the low Spine
// density (235) compensates for the large UpperTorso box volume; the high Hips density
// (1082) compensates for the small LowerTorso box.
inline float partDensity(RagdollPart p) {
    switch (p) {
        case PART_HIPS:        return 1082.516f;
        case PART_SPINE:       return 235.2209f;
        case PART_HEAD:        return 518.8292f;
        case PART_UPPER_ARM_L: case PART_UPPER_ARM_R: return 355.604f;
        case PART_LOWER_ARM_L: case PART_LOWER_ARM_R: return 375.36f;
        case PART_HAND_L: case PART_HAND_R:           return 472.2133f;
        case PART_UPPER_LEG_L: case PART_UPPER_LEG_R: return 492.696f;
        case PART_LOWER_LEG_L: case PART_LOWER_LEG_R: return 411.2441f;
        case PART_FOOT_L: case PART_FOOT_R:           return 315.1693f;
        default:                                       return 0.0f;
    }
}

// Volume formulas (S2 §3.2): Box = x*y*z; Cylinder = pi*h*r^2; Sphere = 4/3*pi*r^3;
// Capsule = sphere + cylinder middle section.
inline float boxVolume(float x, float y, float z) { return x * y * z; }
inline float cylinderVolume(float r, float h) { return 3.14159265f * h * r * r; }
inline float sphereVolume(float r) { return 4.0f / 3.0f * 3.14159265f * r * r * r; }
inline float capsuleVolume(float r, float h) { return sphereVolume(r) + cylinderVolume(r, h); }

inline float partMass(RagdollPart p, float volumeM3) {
    return partDensity(p) * volumeM3;
}

// ── the points of interest (S2 §3.3) ─────────────────────────────────────────────────
// Named body anchors, parented to the humanoid bone in the UE-side Body Description
// asset (with the CPW fallbacks: eyes -> eye bone or head; throat -> neck -> upper
// chest -> chest -> spine; index tip -> index distal -> intermediate -> proximal ->
// hand). The game positions wrestlers and objects during animations using these points.
enum BodyPOI {
    // head (10)
    POI_HeadTop, POI_HeadForehead, POI_HeadBack, POI_HeadSideL, POI_HeadSideR,
    POI_TempleL, POI_TempleR, POI_Chin, POI_JawL, POI_JawR,
    // face (7)
    POI_EyeL, POI_EyeR, POI_EarL, POI_EarR, POI_NoseRadix, POI_NoseTip, POI_Mouth,
    // neck (4)
    POI_Throat, POI_NeckBack, POI_NeckSideL, POI_NeckSideR,
    // torso (28)
    POI_TrapeziusL, POI_TrapeziusR,
    POI_ShoulderFrontL, POI_ShoulderFrontR, POI_ShoulderBackL, POI_ShoulderBackR,
    POI_ShoulderLateralL, POI_ShoulderLateralR,
    POI_PectoralL, POI_PectoralR, POI_Sternum, POI_UpperSpine,
    POI_LateralL, POI_LateralR, POI_NippleL, POI_NippleR,
    POI_Stomach, POI_Thoracic, POI_Abdomen, POI_Belly, POI_Lumbar,
    POI_WaistL, POI_WaistR, POI_Groin, POI_ButtockL, POI_ButtockR,
    POI_Pelvis, POI_Perineum,
    // arms (17 per side)
    POI_ArmpitL, POI_UpperArmFrontL, POI_UpperArmBackL, POI_UpperArmLateralL, POI_UpperArmMedialL,
    POI_ElbowFrontL, POI_ElbowBackL, POI_ElbowLateralL, POI_ElbowMedialL,
    POI_LowerArmFrontL, POI_LowerArmBackL, POI_LowerArmLateralL, POI_LowerArmMedialL,
    POI_WristFrontL, POI_WristBackL, POI_WristLateralL, POI_WristMedialL,
    POI_ArmpitR, POI_UpperArmFrontR, POI_UpperArmBackR, POI_UpperArmLateralR, POI_UpperArmMedialR,
    POI_ElbowFrontR, POI_ElbowBackR, POI_ElbowLateralR, POI_ElbowMedialR,
    POI_LowerArmFrontR, POI_LowerArmBackR, POI_LowerArmLateralR, POI_LowerArmMedialR,
    POI_WristFrontR, POI_WristBackR, POI_WristLateralR, POI_WristMedialR,
    // hands (6 per side)
    POI_PalmL, POI_HandBackL, POI_HandSideL, POI_KnuckleL, POI_IndexTipL, POI_ThumbTipL,
    POI_PalmR, POI_HandBackR, POI_HandSideR, POI_KnuckleR, POI_IndexTipR, POI_ThumbTipR,
    // legs (12 per side)
    POI_ThighFrontL, POI_ThighBackL, POI_ThighLateralL, POI_ThighMedialL,
    POI_KneeFrontL, POI_KneeBackL, POI_KneeLateralL, POI_KneeMedialL,
    POI_ShinL, POI_CalfBackL, POI_CalfMedialL, POI_CalfLateralL,
    POI_ThighFrontR, POI_ThighBackR, POI_ThighLateralR, POI_ThighMedialR,
    POI_KneeFrontR, POI_KneeBackR, POI_KneeLateralR, POI_KneeMedialR,
    POI_ShinR, POI_CalfBackR, POI_CalfMedialR, POI_CalfLateralR,
    // feet (13 per side)
    POI_AnkleFrontL, POI_AnkleBackL, POI_AnkleMedialL, POI_AnkleLateralL,
    POI_InstepL, POI_FootBottomL, POI_FootMedialL, POI_FootLateralL,
    POI_HeelBackL, POI_HeelBottomL, POI_BallL, POI_ToesTopL, POI_ToeTipL,
    POI_AnkleFrontR, POI_AnkleBackR, POI_AnkleMedialR, POI_AnkleLateralR,
    POI_InstepR, POI_FootBottomR, POI_FootMedialR, POI_FootLateralR,
    POI_HeelBackR, POI_HeelBottomR, POI_BallR, POI_ToesTopR, POI_ToeTipR,
    // ground position
    POI_Base,
    BODY_POI_COUNT
};

// ── the body description ─────────────────────────────────────────────────────────────
// The compiled output of the body scan: per-part volumes (from the scanned dimensions),
// the segment lengths the reach/height derivations need, and the POI positions in
// body space (metres, T-pose, origin at the ground under the hips — POI_Base is (0,0,0)).
struct BodyDescription {
    float partVolumeM3[RAGDOLL_PART_COUNT] = {};
    float upperArmLenM = 0.0f, lowerArmLenM = 0.0f;   // arm segment lengths (scan)
    float upperLegLenM = 0.0f, lowerLegLenM = 0.0f;   // leg segment lengths (scan)
    Vec3  poi[BODY_POI_COUNT];                          // POI positions, body space

    // Weight estimate = SUM density[i] x Volume[i] over the 15 parts (S2 §3.2).
    float totalMassKg() const {
        float m = 0.0f;
        for (int i = 0; i < RAGDOLL_PART_COUNT; ++i)
            m += partMass((RagdollPart)i, partVolumeM3[i]);
        return m;
    }
    float massOf(RagdollPart p) const { return partMass(p, partVolumeM3[p]); }

    // Reach = upper-arm length + lower-arm length + distance(hand, index tip)
    // (S2 §3.3). The hand->index-tip leg comes from the POIs, so a long-fingered
    // wrestler genuinely reaches further.
    float reachM() const {
        Vec3 d = poi[POI_IndexTipL] - poi[POI_PalmL];
        return upperArmLenM + lowerArmLenM + d.length();
    }

    // Height = HeadTop.y (S2 §3.3).
    float heightM() const { return poi[POI_HeadTop].y; }

    // Core position = between the thoracic spine and the stomach POIs (S2 §3.3) —
    // the point the over-the-top-rope detection tracks (see bannon_rope.h).
    Vec3 corePosition() const {
        return (poi[POI_Thoracic] + poi[POI_Stomach]) * 0.5f;
    }
};

// The native 15-joint rig IS the 15-part ragdoll, one joint per part.
inline RagdollPart ragdollPartForJoint(int joint) {
    switch (joint) {
        case J_PELVIS: return PART_HIPS;
        case J_CHEST:  return PART_SPINE;
        case J_HEAD:   return PART_HEAD;
        case J_SHL:    return PART_UPPER_ARM_L;
        case J_ELL:    return PART_LOWER_ARM_L;
        case J_HAL:    return PART_HAND_L;
        case J_SHR:    return PART_UPPER_ARM_R;
        case J_ELR:    return PART_LOWER_ARM_R;
        case J_HAR:    return PART_HAND_R;
        case J_HIPL:   return PART_UPPER_LEG_L;
        case J_KNL:    return PART_LOWER_LEG_L;
        case J_FTL:    return PART_FOOT_L;
        case J_HIPR:   return PART_UPPER_LEG_R;
        case J_KNR:    return PART_LOWER_LEG_R;
        case J_FTR:    return PART_FOOT_R;
        default:       return PART_HIPS;
    }
}

// ── grapple range (S2 §8.1) ────────────────────────────────────────────────────────
// Grappling is COLLISION-BASED: a grapple attempt plays an animation, and the grapple
// only connects when the attacker's HANDS collide with the victim (the hand POIs /
// colliders from the Body Description are the hit test — the resolver owns the
// collision, this law owns the range). Grapple range = 93.5% of the COMBINED reach
// (both wrestlers' Reach, §3.3) within a 120° field-of-view cone (raised from 85% /
// 105° in 0.14.9). The collision rule kills the "freeze-then-snap" feel and makes
// dodging a grapple a real skill.
constexpr float GRAPPLE_RANGE_FRACTION = 0.935f;   // of combined reach (S2 §8.1)
constexpr float GRAPPLE_FOV_DEG = 120.0f;          // (S2 §8.1)

inline float grappleRangeM(float reachA, float reachB) {
    return GRAPPLE_RANGE_FRACTION * (reachA + reachB);
}

// ── the reference body (the test body — NOT a wrestler) ─────────────────────────────
// Plausible adult-male segment dims, used by the tests to pin the mass arithmetic.
// Total mass comes out ~57.6 kg: the CPW density table is tuned to CPW's reference
// body (larger torso boxes), so Bannon's body-scan pass calibrates the table against
// real scanned wrestlers before it drives gameplay masses. The LAW (mass = density
// x volume) is what this pins, not the total.
inline BodyDescription referenceBodyDescription() {
    BodyDescription b;
    b.partVolumeM3[PART_HIPS]  = boxVolume(0.36f, 0.24f, 0.22f);
    b.partVolumeM3[PART_SPINE] = boxVolume(0.40f, 0.50f, 0.24f);
    b.partVolumeM3[PART_HEAD]  = boxVolume(0.22f, 0.26f, 0.24f);
    b.partVolumeM3[PART_UPPER_ARM_L] = b.partVolumeM3[PART_UPPER_ARM_R] = cylinderVolume(0.055f, 0.30f);
    b.partVolumeM3[PART_LOWER_ARM_L] = b.partVolumeM3[PART_LOWER_ARM_R] = cylinderVolume(0.045f, 0.28f);
    b.partVolumeM3[PART_HAND_L] = b.partVolumeM3[PART_HAND_R] = boxVolume(0.09f, 0.19f, 0.04f);
    b.partVolumeM3[PART_UPPER_LEG_L] = b.partVolumeM3[PART_UPPER_LEG_R] = cylinderVolume(0.085f, 0.42f);
    b.partVolumeM3[PART_LOWER_LEG_L] = b.partVolumeM3[PART_LOWER_LEG_R] = cylinderVolume(0.06f, 0.40f);
    b.partVolumeM3[PART_FOOT_L] = b.partVolumeM3[PART_FOOT_R] = boxVolume(0.10f, 0.26f, 0.09f);
    b.upperArmLenM = 0.30f; b.lowerArmLenM = 0.28f;
    b.upperLegLenM = 0.42f; b.lowerLegLenM = 0.40f;
    // POIs the derivations read (body space, origin at ground under the hips).
    b.poi[POI_HeadTop] = Vec3(0.0f, 1.82f, 0.0f);
    b.poi[POI_PalmL] = Vec3(-0.30f, 0.95f, 0.05f);
    b.poi[POI_IndexTipL] = Vec3(-0.30f, 0.76f, 0.05f);   // 0.19 m hand->index tip
    b.poi[POI_Thoracic] = Vec3(0.0f, 1.35f, 0.0f);
    b.poi[POI_Stomach]  = Vec3(0.0f, 1.15f, 0.0f);
    return b;
}

} // namespace bannon
