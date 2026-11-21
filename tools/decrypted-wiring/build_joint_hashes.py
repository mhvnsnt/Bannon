#!/usr/bin/env python3
"""Build assets/moves/2k26/clip-joint-hashes.json — FNV-1a-64 hash -> 2K26
joint name, so AnimIT clip tracks (which carry ONLY hashes) resolve to
named joints.

Why: a decoded 2K26 clip's tracks are keyed by the FNV-1a-64 of the joint
name (16 hex digits, AnimIT's k26.py). The clip JSONs carry no names.
This map is the lookup the clip brick uses to name tracks.

Joint names: the 175-joint 2K26 universal rig (PR #217), as verified on
Cody Rhodes' rig — the same names the retargeted Bannon models carry.
Provenance: bannon-2k26-rig-mechanics/bone_tables.json (cain_elias table),
embedded here so the script is reproducible from the repo alone.
Verified 2026-11-21: FNV-1a-64 over these plain names resolves 25/26
tracks on motion 24 (Ground Attack Reversal - Head); the one miss is
4914E7A0F409752C, the known unnamed prop/IK track (see PR #231).

Usage:
  python3 tools/decrypted-wiring/build_joint_hashes.py \
      --out assets/moves/2k26/clip-joint-hashes.json
"""
import argparse
import json
import sys

# The 175 joint names of the 2K26 universal rig (PR #217, Cody Rhodes rig).
# Order: the bone-table order (parents before children where the table has it).
JOINT_NAMES = [
 "vector",
 "J_Root",
 "J_Dock",
 "J_Opponent",
 "J_Cam_Offset",
 "J_Cam1",
 "J_Cam1_fov",
 "J_Cam2",
 "J_Cam2_fov",
 "J_FootIK_R",
 "J_FootIK_L",
 "J_anim_origin",
 "J_Hips",
 "J_Spine1",
 "J_Spine2",
 "J_Chest",
 "J_Neck",
 "J_Head",
 "J_Jaw",
 "J_Tongue1",
 "J_Tongue2",
 "J_Tongue3",
 "J_Tongue4",
 "J_lowerTeeth",
 "J_Eye_L",
 "J_Eye_R",
 "H_Neck_L_2",
 "H_Neck_R_2",
 "J_upperTeeth",
 "H_Neck_tw",
 "H_Trap_L",
 "H_Trap_R",
 "J_Clavicle_L",
 "J_Shoulder_L",
 "J_Elbow_L",
 "J_Wrist_L",
 "J_IndexF0_L",
 "J_IndexF1_L",
 "J_IndexF2_L",
 "J_IndexF3_L",
 "J_IndexF3_L_stub",
 "J_PinkyF0_L",
 "J_PinkyF1_L",
 "J_PinkyF2_L",
 "J_PinkyF3_L",
 "J_PinkyF3_L_stub",
 "J_MiddleF0_L",
 "J_MiddleF1_L",
 "J_MiddleF2_L",
 "J_MiddleF3_L",
 "J_MiddleF3_L_stub",
 "J_RingF0_L",
 "J_RingF1_L",
 "J_RingF2_L",
 "J_RingF3_L",
 "J_RingF3_L_stub",
 "J_ThumbF1_L",
 "J_ThumbF2_L",
 "J_ThumbF3_L",
 "J_ThumbF3_L_stub",
 "H_Elbow_L_tw01",
 "H_Elbow_L_tw02",
 "H_Ebw_Out_L",
 "H_Bicep_L_1",
 "H_Delt_L_1",
 "H_Delt_L_2",
 "H_Shld_Pad_L",
 "J_Clavicle_R",
 "J_Shoulder_R",
 "J_Elbow_R",
 "J_Wrist_R",
 "J_MiddleF0_R",
 "J_MiddleF1_R",
 "J_MiddleF2_R",
 "J_MiddleF3_R",
 "J_MiddleF3_R_stub",
 "J_IndexF0_R",
 "J_IndexF1_R",
 "J_IndexF2_R",
 "J_IndexF3_R",
 "J_IndexF3_R_stub",
 "J_RingF0_R",
 "J_RingF1_R",
 "J_RingF2_R",
 "J_RingF3_R",
 "J_RingF3_R_stub",
 "J_PinkyF0_R",
 "J_PinkyF1_R",
 "J_PinkyF2_R",
 "J_PinkyF3_R",
 "J_PinkyF3_R_stub",
 "J_ThumbF1_R",
 "J_ThumbF2_R",
 "J_ThumbF3_R",
 "J_ThumbF3_R_stub",
 "H_Elbow_R_tw01",
 "H_Elbow_R_tw02",
 "H_Ebw_Out_R",
 "H_Bicep_R_1",
 "H_Delt_R_1",
 "H_Delt_R_2",
 "H_Shld_Pad_R",
 "H_Lat_Jig_L",
 "H_Lat_Jig_R",
 "H_Pec_Jig_L",
 "H_Pec_Jig_R",
 "J_Collar_RBF_1",
 "H_Collar_RBF_1",
 "J_Collar_RBF_2",
 "H_Collar_RBF_2",
 "J_Collar_RBF_3",
 "H_Collar_RBF_3",
 "J_Collar_RBF_4",
 "H_Collar_RBF_4",
 "J_Collar_RBF_5",
 "H_Collar_RBF_5",
 "J_Collar_RBF_6",
 "H_Collar_RBF_6",
 "J_Collar_RBF_7",
 "H_Collar_RBF_7",
 "J_Collar_RBF_8",
 "H_Collar_RBF_8",
 "H_Pec_L_1",
 "H_Pec_L_2",
 "H_Pec_L_3",
 "H_Pec_R_1",
 "H_Pec_R_2",
 "H_Pec_R_3",
 "H_Neck_L_1",
 "H_Neck_R_1",
 "H_Lat_L_1",
 "H_Lat_L_2",
 "H_Lat_L_3",
 "H_Lat_R_1",
 "H_Lat_R_2",
 "H_Lat_R_3",
 "H_Gut_Jig_C",
 "H_Gut_Jig_L",
 "H_Gut_Jig_R",
 "H_Leg_Vol_C_L",
 "H_Leg_Vol_C_R",
 "J_Leg_L",
 "J_Knee_L",
 "J_Foot_L",
 "J_Toe_L",
 "J_Toe_L_stub",
 "H_Foot_L",
 "H_Toe_L",
 "H_Toe_L_stub",
 "H_Knee_Lower_L",
 "H_Hip_L_OS1",
 "H_Kn_L_OS02",
 "H_Kn_L_OS01",
 "H_Quad_Jig_L",
 "H_Knee_Upper_L",
 "J_Leg_R",
 "J_Knee_R",
 "J_Foot_R",
 "J_Toe_R",
 "J_Toe_R_stub",
 "H_Foot_R",
 "H_Toe_R",
 "H_Toe_R_stub",
 "H_Knee_Lower_R",
 "H_Kn_R_OS02",
 "H_Kn_R_OS01",
 "H_Hip_R_OS1",
 "H_Quad_Jig_R",
 "H_Knee_Upper_R",
 "H_Leg_Vol_B_R",
 "H_Leg_Vol_S_R",
 "H_Leg_Vol_F_R",
 "H_Leg_Vol_B_L",
 "H_Leg_Vol_S_L",
 "H_Leg_Vol_F_L"
]


def fnv1a64(s):
    h = 14695981039346656037
    for b in s.encode("utf-8"):
        h ^= b
        h = (h * 1099511628211) & 0xFFFFFFFFFFFFFFFF
    return "%016X" % h


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", required=True)
    args = ap.parse_args()
    if len(JOINT_NAMES) != 175:
        print("FAIL: expected 175 joint names, got %d" % len(JOINT_NAMES))
        return 1
    mapping = {}
    for name in JOINT_NAMES:
        h = fnv1a64(name)
        if h in mapping and mapping[h] != name:
            print("FAIL: FNV collision %s -> %s vs %s" % (h, mapping[h], name))
            return 1
        mapping[h] = name
    doc = {
        "_meta": {
            "source": "WWE 2K26 universal rig joint names (PR #217, Cody Rhodes "
                      "rig verification); FNV-1a-64 over the plain joint name, "
                      "UTF-8 bytes, uppercase hex — AnimIT's k26.py convention.",
            "generated_by": "tools/decrypted-wiring/build_joint_hashes.py",
            "joints": len(JOINT_NAMES),
            "note": "AnimIT clip tracks carry only this hash. One hash per clip "
                    "(4914E7A0F409752C or 9A7CE19BAA54C278) is NOT a skeleton "
                    "joint — probably a prop/IK target; consumers ignore "
                    "unknown hashes. The AnimIT skeleton has 166 joints vs the "
                    "universal rig's 175 — the 9 extra names here simply never "
                    "match a track hash.",
        },
        "hash_to_joint": mapping,
    }
    with open(args.out, "w", encoding="utf-8") as f:
        json.dump(doc, f, indent=1, sort_keys=True)
        f.write("\n")
    print("wrote %s (%d hashes)" % (args.out, len(mapping)))
    return 0


if __name__ == "__main__":
    sys.exit(main())
