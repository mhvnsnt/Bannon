#!/usr/bin/env python3
"""GORE method-proof: full frame-by-frame study of the Gore/Spear from the
real clip data on BOTH sides, plus the move vocabulary.

2K19 side: full-frame FK (all 270 frames x 22 joints, attacker + receiver)
  from the YANM clips via K2's validated fk_extract math (imported, not
  copied). The 22-bone skeleton IS the fullest the YANM data supports:
  the clips carry Part A tracks for exactly those 20 bones (+ Spine2/
  Chest rest-only); the YOBJ's other ~400 bones are face/finger/helper
  bones with no clip tracks.
AKI side: all frames of AKI_SPEAR_P1 (26f) + __RECV (12f) from the
  converted clip JSONs (18 pose joints) + the raw 26-channel bank data
  (anim_3BBA/anim_3BB9.npy) for OM travel + all 19 PR rotation channels.

Outputs (workdir):
  gore_frames_2k19.json — every frame, both performers, 22 joints (cm)
  gore_frames_aki.json   — every key, both performers, 18 joints (m) + OM
  gore_vocab.json        — phases, contact, wrap, sell metrics
Prints the vocabulary summary to stdout.
"""
import json, math, os, sys
import numpy as np

sys.path.insert(0, os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/moves-k2/work"))
sys.path.insert(0, os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/moves-k2/work/tools"))
sys.path.insert(0, "/home/hatch/workspace/bannon-verify-and-complete/lanes/w4-2k19/wh-tools-wwe")
import fk_extract as fk

WORK = os.path.dirname(os.path.abspath(__file__))
PAC = "/home/hatch/workspace/pac-toolchain"
BANK = "/home/hatch/workspace/no-mercy-reextract/push/western-heart/teardown/wwf-no-mercy/animations"
BONES22 = [n for n, _ in fk.CHAIN]
FPS = 60.0

# ---------------------------------------------------------------- 2K19 side
ATT = f"{PAC}/unpack-moves/ingame/motion/body/42_mpc/DE23F2C1E49E5C52/A448/00100000.yanm"
REC = f"{PAC}/unpack-moves/ingame/motion/body/42_mpc/DE23F2C1E49E5C52/A448/00100001.yanm"

def series(P, name):
    return P[name]

def incl_series(P):
    up = np.array([0.0, -1.0, 0.0])
    spine = P["J_Neck"] - P["J_Hips"]
    return np.degrees(np.arccos(np.clip(
        (spine @ up) / np.maximum(np.linalg.norm(spine, axis=1), 1e-9), -1, 1)))

def angle(a, b, c):
    u, v = a - b, c - b
    cos = np.sum(u * v, axis=1) / np.maximum(
        np.linalg.norm(u, axis=1) * np.linalg.norm(v, axis=1), 1e-9)
    return np.degrees(np.arccos(np.clip(cos, -1, 1)))

def analyze_2k19():
    out = {}
    for label, path in (("attacker", ATT), ("receiver", REC)):
        r = fk.fk_clip(path)
        P = r["pos"]
        n = r["frames"]
        incl = incl_series(P)
        frames = []
        for f in range(n):
            frames.append({b: [round(float(v), 1) for v in P[b][f]] for b in BONES22})
        # per-frame derived series
        foot_y = (P["J_Foot_L"][:, 1] + P["J_Foot_R"][:, 1]) / 2  # ~0 on ground, <0 airborne
        foot_lift = -foot_y  # cm above ground (up = -Y)
        head_h = -(P["J_Head"][:, 1])  # head height above ground
        sh_y = -((P["J_Shoulder_L"][:, 1] + P["J_Shoulder_R"][:, 1]) / 2)
        wrist_spread = np.linalg.norm(P["J_Wrist_L"] - P["J_Wrist_R"], axis=1)
        wrist_chest = (np.linalg.norm(P["J_Wrist_L"] - P["J_Chest"], axis=1) +
                       np.linalg.norm(P["J_Wrist_R"] - P["J_Chest"], axis=1)) / 2
        out[label] = {
            "frames": n, "dur_s": round(n / FPS, 2),
            "flip_applied": r["hips_flip_applied"],
            "root_frame_scores": r["root_frame_scores"],
            "root_frame_ambiguous": r["root_frame_ambiguous"],
            "toe_test_end": r["toe_test_end"],
            "key_counts": r["key_counts"],
            "data": frames,
            "_series": {
                "incl": incl, "foot_lift": foot_lift, "head_h": head_h,
                "sh_y": sh_y, "wrist_spread": wrist_spread,
                "wrist_chest": wrist_chest,
                "elbow_L": angle(P["J_Shoulder_L"], P["J_Elbow_L"], P["J_Wrist_L"]),
                "elbow_R": angle(P["J_Shoulder_R"], P["J_Elbow_R"], P["J_Wrist_R"]),
                "hip_flex_L": angle(P["J_Knee_L"], P["J_Leg_L"], P["J_Neck"]),
                "hip_flex_R": angle(P["J_Knee_R"], P["J_Leg_R"], P["J_Neck"]),
                "knee_L": angle(P["J_Leg_L"], P["J_Knee_L"], P["J_Foot_L"]),
            },
        }
    return out

def summarize(name, x):
    return {"min": round(float(x.min()), 1), "max": round(float(x.max()), 1),
            "frame_of_max": int(x.argmax()), "frame_of_min": int(x.argmin()),
            "start": round(float(x[0]), 1), "end": round(float(x[-1]), 1)}

# ---------------------------------------------------------------- AKI side
AKI_JOINTS = ['Pelvis', 'OverallMovement', 'LowerAb', 'LowerAbMovement',
    'UpperBody', 'UpperBodyMovement', 'Neck', 'Head',
    'LowerLeftLeg', 'UpperLeftLeg', 'LeftLegMovement', 'LeftFoot',
    'LeftHand', 'LeftFingers', 'LowerLeftArm', 'UpperLeftArm',
    'LeftArmMovement', 'LowerRightLeg', 'UpperRightLeg',
    'RightLegMovement', 'RightFoot', 'LowerRightArm', 'RightHand',
    'RightFingers', 'UpperRightArm', 'RightArmMovement']

def analyze_aki():
    out = {}
    for label, fid, clipfile in (
            ("attacker", "3BBA", "AKI_SPEAR_P1.json"),
            ("receiver", "3BB9", "AKI_SPEAR_P1__RECV.json")):
        raw = np.load(f"{BANK}/clips/anim_{fid}.npy").astype(float)
        n = raw.shape[0]
        conv = json.load(open(os.path.join(WORK, "aki_clips", clipfile)))
        # OM channel (index 1): overall movement. Units: raw int16; the
        # converter uses OM-y for pelvis height. Report OM x/y/z ranges
        # and per-frame deltas (travel signal) raw + scaled by the
        # pelvis-height calibration (OM-y range vs pelvis y range).
        om = raw[:, 1, :]
        pelvis_y = np.array([k["pose"]["pelvis"][1] for k in conv["keys"]])
        # calibrate OM-y units -> metres using pelvis height range
        omy_span = om[:, 1].max() - om[:, 1].min()
        py_span = pelvis_y.max() - pelvis_y.min()
        scale = (py_span / omy_span) if omy_span > 0 else 0.0
        om_m = om * scale
        travel = np.linalg.norm(np.diff(om_m[:, [0, 2]], axis=0), axis=1)
        # PR rotation ranges (channel 1 = the rotation channel per converter)
        pr_ranges = {}
        for i, jn in enumerate(AKI_JOINTS):
            if jn in ("OverallMovement",) or jn.endswith("Movement"):
                continue
            ch = raw[:, i, 1]
            pr_ranges[jn] = {"range_raw": round(float(ch.max() - ch.min()), 1),
                             "frame_of_max": int(ch.argmax()),
                             "frame_of_min": int(ch.argmin())}
        out[label] = {
            "file_id": "0x" + fid, "frames": n, "dur_s": conv["dur"],
            "keys": conv["keys"],
            "om_units_per_metre": round(1.0 / scale, 1) if scale else None,
            "om_travel_total_m": round(float(travel.sum()), 3),
            "om_travel_per_frame_m": [round(float(x), 3) for x in travel],
            "om_x_range_m": [round(float(om_m[:, 0].min()), 3), round(float(om_m[:, 0].max()), 3)],
            "om_z_range_m": [round(float(om_m[:, 2].min()), 3), round(float(om_m[:, 2].max()), 3)],
            "pelvis_height_m": [round(float(x), 3) for x in pelvis_y],
            "pr_rotation_ranges": pr_ranges,
        }
    return out

def main():
    print("== 2K19 frame-by-frame FK (Spear 42/A448 var 10) ==")
    k19 = analyze_2k19()
    A, R = k19["attacker"], k19["receiver"]
    print(f"attacker {A['frames']}f flip={A['flip_applied']} scores={A['root_frame_scores']} amb={A['root_frame_ambiguous']}")
    print(f"receiver {R['frames']}f flip={R['flip_applied']} scores={R['root_frame_scores']} amb={R['root_frame_ambiguous']}")

    # ---- phase detection (attacker inclination + receiver fall) ----
    ai, ri = A["_series"]["incl"], R["_series"]["incl"]
    r_fall = int(np.where(ri > 45)[0][0])
    a_fall = int(np.where(ai > 45)[0][0])
    print(f"attacker incl>45 at f{a_fall} ({a_fall/FPS:.2f}s); receiver fall onset f{r_fall} ({r_fall/FPS:.2f}s)")
    print(f"attacker incl max {ai.max():.1f} at f{int(ai.argmax())}; receiver incl max {ri.max():.1f} at f{int(ri.argmax())}")
    print(f"attacker end incl {ai[-1]:.1f} (end state); receiver end incl {ri[-1]:.1f}")
    # foot lift (airborne?)
    print("attacker foot lift (cm):", summarize("lift", A["_series"]["foot_lift"]))
    print("receiver foot lift (cm):", summarize("lift", R["_series"]["foot_lift"]))
    # shoulder height at receiver fall onset (contact frame) vs receiver torso
    f0 = r_fall
    print(f"at impact f{f0}: attacker shoulder height {A['_series']['sh_y'][f0]:.0f}cm, "
          f"head {A['_series']['head_h'][f0]:.0f}cm, incl {ai[f0]:.0f}deg; "
          f"receiver shoulder height {R['_series']['sh_y'][f0]:.0f}cm, head {R['_series']['head_h'][f0]:.0f}cm")
    print(f"attacker shoulder height: start {A['_series']['sh_y'][0]:.0f} -> min {A['_series']['sh_y'].min():.0f} at f{int(A['_series']['sh_y'].argmin())} -> end {A['_series']['sh_y'][-1]:.0f}")
    # arm wrap: wrist spread + wrist-to-chest
    print("attacker wrist spread (cm):", summarize("spread", A["_series"]["wrist_spread"]))
    print("attacker wrist-to-chest (cm):", summarize("w2c", A["_series"]["wrist_chest"]))
    print("receiver wrist spread (cm):", summarize("spread", R["_series"]["wrist_spread"]))
    # shared event frames (from K2 fk file)
    fkf = json.load(open(os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/moves-k2/work/fk/gore.json")))
    print("shared event frames:", json.dumps(fkf["pair"]["shared_event_frames"]))
    print("facing at fractions:", json.dumps(fkf["pair"]["facing_at_fractions"]))

    print("\n== AKI frame-by-frame (No Mercy Spear P1 0x3BBA / RECV 0x3BB9) ==")
    aki = analyze_aki()
    for label in ("attacker", "receiver"):
        a = aki[label]
        print(f"{label}: {a['frames']}f dur={a['dur_s']}s OM travel total={a['om_travel_total_m']}m "
              f"OM x range={a['om_x_range_m']} z range={a['om_z_range_m']}")
        print(f"  pelvis height m: {a['pelvis_height_m']}")
    # biggest PR rotations (the drivers of the move)
    for label in ("attacker", "receiver"):
        pr = aki[label]["pr_rotation_ranges"]
        top = sorted(pr.items(), key=lambda kv: -kv[1]["range_raw"])[:6]
        print(f"{label} top PR rotations:", [(k, v["range_raw"]) for k, v in top])

    # ---- write outputs ----
    k19_out = {k: {kk: vv for kk, vv in v.items() if not kk.startswith("_")}
               for k, v in k19.items()}
    json.dump(k19_out, open(os.path.join(WORK, "gore_frames_2k19.json"), "w"))
    json.dump(aki, open(os.path.join(WORK, "gore_frames_aki.json"), "w"))
    print("\nwrote gore_frames_2k19.json (%d KB), gore_frames_aki.json (%d KB)" % (
        os.path.getsize(os.path.join(WORK, "gore_frames_2k19.json")) // 1024,
        os.path.getsize(os.path.join(WORK, "gore_frames_aki.json")) // 1024))

    # ---- vocabulary ----
    vocab = {
        "move": "Gore (Bannon) = Spear (2K19 42/A448 var 10; No Mercy AKI_SPEAR_P1 0x3BBA)",
        "grapple_type": "Running shoulder tackle / spear — attacker runs, drops the shoulder into the receiver's midsection, drives through, both go down.",
        "sources": {
            "2k19": {"motion": "Spear 42/A448 var 10", "frames": A["frames"], "dur_s": A["dur_s"],
                     "take": fkf["performers"]["attacker"]["take"]},
            "aki": {"clip": "AKI_SPEAR_P1 0x3BBA", "frames": aki["attacker"]["frames"],
                    "dur_s": aki["attacker"]["dur_s"],
                    "recv": "AKI_SPEAR_P1__RECV 0x3BB9"},
        },
        "phases_2k19": {},
        "contact": {},
        "arm_wrap": {},
        "receiver_sell": {},
        "aki_notes": [],
    }
    # phases from the curves (frame numbers filled by hand after reading output)
    vocab["phases_2k19"] = {
        "receiver_fall_onset_frame": r_fall,
        "attacker_incl_over_45_frame": a_fall,
        "attacker_max_incl_frame": int(ai.argmax()),
        "receiver_max_incl_frame": int(ri.argmax()),
        "shared_event_frames": fkf["pair"]["shared_event_frames"],
    }
    vocab["contact"] = {
        "impact_frame": f0,
        "attacker_shoulder_height_cm_at_impact": round(float(A["_series"]["sh_y"][f0]), 1),
        "attacker_head_height_cm_at_impact": round(float(A["_series"]["head_h"][f0]), 1),
        "attacker_incl_deg_at_impact": round(float(ai[f0]), 1),
        "receiver_shoulder_height_cm_at_impact": round(float(R["_series"]["sh_y"][f0]), 1),
        "receiver_head_height_cm_at_impact": round(float(R["_series"]["head_h"][f0]), 1),
    }
    vocab["arm_wrap"] = {
        "attacker_wrist_spread_cm": summarize("spread", A["_series"]["wrist_spread"]),
        "attacker_wrist_to_chest_cm": summarize("w2c", A["_series"]["wrist_chest"]),
    }
    vocab["receiver_sell"] = {
        "fall_onset_frame": r_fall, "fall_onset_s": round(r_fall / FPS, 2),
        "max_incl_deg": round(float(ri.max()), 1), "max_incl_frame": int(ri.argmax()),
        "end_incl_deg": round(float(ri[-1]), 1),
        "end_state": "down" if ri[-1] >= 60 else ("bent" if ri[-1] >= 30 else "upright"),
        "sell_duration_frames": A["frames"] - r_fall,
        "foot_lift_cm": summarize("lift", R["_series"]["foot_lift"]),
        "toe_test_end": R["toe_test_end"],
    }
    vocab["aki_notes"] = [
        f"AKI P1 is the IMPACT PHASE ONLY ({aki['attacker']['frames']}f, {aki['attacker']['dur_s']}s) — no run-up in this clip; the run-up lives in the run/approach clips, not P1.",
        f"AKI attacker OM travel in P1: {aki['attacker']['om_travel_total_m']}m total (drive-through distance in the impact phase).",
        f"AKI receiver OM travel in P1: {aki['receiver']['om_travel_total_m']}m.",
        "AKI converter drops OM-x/z (travel) from the clip JSON — travel is recovered here from the raw bank .npy OM channel.",
    ]
    json.dump(vocab, open(os.path.join(WORK, "gore_vocab.json"), "w"), indent=1)
    print("wrote gore_vocab.json")

if __name__ == "__main__":
    main()
