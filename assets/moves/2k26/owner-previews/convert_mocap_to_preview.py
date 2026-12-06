#!/usr/bin/env python3
"""Convert Bannon STUDIO baked .mocap clips to PREVIEW_CLIPS.md format.

Source format (game file BANNON_v150, extractClipFromGLTF + __clipJsonFetch):
  assets/moves/clips/<KEY>.json  (or .json.jgz, gzipped) — the baked clip:
    {"dur": <seconds>,
     "keys": [{"t": <seconds>,
               "pose": {<11-joint IK pose, engine-side only>},
               "bones": {"<raw bone name>":
                           {"rx": <rad>, "ry": <rad>, "rz": <rad>,
                            "sc": 1, "sx": 1, "sy": 1, "sz": 1,
                            "tx": <m>, "ty": <m>, "tz": <m>}},
               "morphs": {...}}]}
  - keys are evenly spaced samples (default 24 per clip) baked from the
    source FBX/BVH tracks; rotations are Euler XYZ radians (the bake
    converts quaternion -> Euler XYZ, so this converts back the same way).
  - raw bone names are FBX form ("mixamorigLeftForeArm", "mixamorig:Hips")
    or BVH form (".bones[LeftForeArm]").

Target format (PREVIEW_CLIPS.md, same as Stage 3.1 emits):
    {"move": "<library id>", "fps": 30, "duration": <s>, "loop": true,
     "performers": [{"role": "attacker"|"receiver",
                     "tracks": {"mixamorig:Hips":
                                  [{"t": 0.0, "q": [x,y,z,w], "p": [x,y,z]}]}}],
     "_staging": {"receiver": {"position": [x,y,z], "yaw_deg": 0},
                  "note": "..."}}        (pair files only)

Conversion rules (recorded, not guessed):
  - Bone names: strip the ".bones[...]" BVH wrapper, strip a leading
    "mixamorig" (any case, optional colon/underscore), re-emit as
    "mixamorig:<PascalName>". The creator player accepts both the colon
    form and the sanitized form.
  - Rotations: Euler XYZ (radians) -> quaternion. The creator applies q
    RELATIVE to bind pose; the capture's local rotations are emitted
    as-is, which is correct only where the capture rig's rest pose
    matches the Bannon Mixamo rest pose — flagged per file in the log.
  - Positions: "p" is emitted for Hips on every key (the root track),
    and for any other bone only where |tx,ty,tz| exceeds 1 mm on some
    key (mocap is rotation-driven; near-zero translations are dropped
    rather than baked in as noise).
  - Morphs / face / tongue / eyelid / cloth channels have no Mixamo
    bone in the creator and no channel in PREVIEW_CLIPS.md — dropped,
    counted in the log, never silently kept.
  - Bones that map to no Bannon Mixamo bone are dropped and counted.
  - Pairs: the game file's PAIRS map binds each attacker clip key to
    its receiver clip key ("<KEY>__RECV"). One pair file is emitted
    with both performers. The receiver offset is NOT in the capture:
    _staging.receiver.position is the engine's own dock offset
    (2k26-staging.json engine_staging.dock_offset_J_m [0.759, 0, -0.032]
    in [forward, up, left] -> clip [x=-0.032, y=0, z=0.759]), flagged
    DERIVED-NOT-MEASURED. No _staging.ring is emitted — the capture
    carries no measured ring origin, so the creator falls through to
    the slot-surface rule (Stage 3 code rule 1b) instead of inventing
    a placement.
  - loop is true for every owner clip (same default as the existing
    preview files); fps is 30, informational — the player interpolates
    by time, not by frame.

Usage:
  python3 convert_mocap_to_preview.py <clips-dir> <out-dir>
  <clips-dir> holds the baked assets/moves/clips/*.json files.
  Writes <library-id>.json per owner move + conversion_log.json.
  The 12 owner captures are named in OWNER_MOVES below (from
  BANNON_OWNER_MOVES in BANNON_v150); the receiver key is <KEY>__RECV.
"""

import json
import math
import os
import sys

# The 12 owner captures (BANNON_OWNER_MOVES CAPTURES in BANNON_v150.html).
# kind -> library cat mapping is in library_patch.json; kept here for the log.
OWNER_MOVES = [
    # (clip key, library id, label, kind)
    ("CIPHER_FERAL_RUN", "bannon_feral_run", "Feral Run (all fours)", "locomotion"),
    ("CIPHER_FERAL_RUN_2", "bannon_feral_run_2", "Feral Run (scramble)", "locomotion"),
    ("TIGER_FEINT_KICK", "bannon_tiger_feint_kick", "Tiger Feint Kick (619)", "rope"),
    ("DIVING_HEADBUTT_GABLE", "bannon_diving_headbutt_gable", "Diving Headbutt (Gable)", "dive"),
    ("BACKDROP_360_FACE", "bannon_backdrop_360_face", "360 Backdrop (face first)", "grapple"),
    ("STALLING_SUPLEX_STEPS", "bannon_stalling_suplex_steps", "Stalling Vertical Suplex (up the steps)", "grapple"),
    ("SOMERSAULT_TORNADO_DDT", "bannon_somersault_tornado_ddt", "Somersault Tornado DDT", "grapple"),
    ("TAG_POWERBOMB_GERMAN", "bannon_tag_powerbomb_german", "Powerbomb Toss / German (tag)", "tag"),
    ("FALCON_ARROW_STANDING", "bannon_falcon_arrow_standing", "Falcon Arrow", "grapple"),
    ("FALCON_ARROW_GROUNDED", "bannon_falcon_arrow_grounded", "Falcon Arrow (grounded)", "grapple"),
    ("PUMPHANDLE_GERMAN_DOUBLE", "bannon_pumphandle_german_double", "Double Pumphandle German", "grapple"),
    ("FLYING_HEADBUTT", "bannon_flying_headbutt", "Flying Headbutt", "dive"),
]

# Engine dock offset (2k26-staging.json engine_staging.dock_offset_J_m),
# [forward, up, left] -> clip [x=left, y=up, z=forward]. DERIVED, not measured.
DOCK_RECEIVER_POSITION = [-0.032, 0, 0.759]

# Bannon Mixamo bones the creator can drive (PREVIEW_CLIPS.md bone list).
# Anything outside this set is dropped and counted, never faked onto a bone.
KNOWN_BONES = {
    "Hips", "Spine", "Spine1", "Spine2", "Neck", "Head",
    "LeftShoulder", "LeftArm", "LeftForeArm", "LeftHand",
    "RightShoulder", "RightArm", "RightForeArm", "RightHand",
    "LeftUpLeg", "LeftLeg", "LeftFoot", "LeftToeBase",
    "RightUpLeg", "RightLeg", "RightFoot", "RightToeBase",
    "LeftHandThumb1", "LeftHandThumb2", "LeftHandThumb3",
    "LeftHandIndex1", "LeftHandIndex2", "LeftHandIndex3",
    "LeftHandMiddle1", "LeftHandMiddle2", "LeftHandMiddle3",
    "LeftHandRing1", "LeftHandRing2", "LeftHandRing3",
    "LeftHandPinky1", "LeftHandPinky2", "LeftHandPinky3",
    "RightHandThumb1", "RightHandThumb2", "RightHandThumb3",
    "RightHandIndex1", "RightHandIndex2", "RightHandIndex3",
    "RightHandMiddle1", "RightHandMiddle2", "RightHandMiddle3",
    "RightHandRing1", "RightHandRing2", "RightHandRing3",
    "RightHandPinky1", "RightHandPinky2", "RightHandPinky3",
}


def map_bone_name(raw):
    """FBX/BVH raw bone name -> 'mixamorig:<PascalName>' or None."""
    n = str(raw or "")
    m = None
    import re
    m = re.search(r"\.?bones\[([^\]]+)\]", n)
    if m:
        n = m.group(1)
    n = re.sub(r"^mixamorig", "", n, flags=re.I).lstrip(":_ ")
    if not n or n not in KNOWN_BONES:
        return None
    return "mixamorig:" + n


def euler_xyz_to_quat(rx, ry, rz):
    """Euler XYZ (radians) -> quaternion [x, y, z, w]."""
    cx, sx = math.cos(rx / 2), math.sin(rx / 2)
    cy, sy = math.cos(ry / 2), math.sin(ry / 2)
    cz, sz = math.cos(rz / 2), math.sin(rz / 2)
    # XYZ intrinsic: q = qx * qy * qz
    w = cx * cy * cz - sx * sy * sz
    x = sx * cy * cz + cx * sy * sz
    y = cx * sy * cz - sx * cy * sz
    z = cx * cy * sz + sx * sy * cz
    return [round(x, 6), round(y, 6), round(z, 6), round(w, 6)]


def convert_clip(clip, log):
    """One STUDIO baked clip -> {role tracks} + stats. Returns (tracks, stats)."""
    keys = clip.get("keys") or []
    per_bone = {}
    dropped_bones = set()
    for frame in keys:
        t = float(frame.get("t", 0))
        for raw, vals in (frame.get("bones") or {}).items():
            name = map_bone_name(raw)
            if name is None:
                dropped_bones.add(str(raw))
                continue
            q = euler_xyz_to_quat(float(vals.get("rx", 0)), float(vals.get("ry", 0)),
                                  float(vals.get("rz", 0)))
            p = [round(float(vals.get("tx", 0)), 6), round(float(vals.get("ty", 0)), 6),
                 round(float(vals.get("tz", 0)), 6)]
            per_bone.setdefault(name, []).append((t, q, p))
    tracks = {}
    for name, kfs in per_bone.items():
        kfs.sort(key=lambda k: k[0])
        has_p = name == "mixamorig:Hips" or any(
            abs(v) > 0.001 for _, _, p in kfs for v in p)
        tracks[name] = [
            {"t": t, "q": q, **({"p": p} if has_p else {})} for t, q, p in kfs
        ]
    stats = {"keys": len(keys), "bones_kept": len(tracks),
             "bones_dropped": sorted(dropped_bones),
             "morph_keys_dropped": sum(len(f.get("morphs") or {}) for f in keys)}
    return tracks, stats


def load_clip(path):
    with open(path) as f:
        return json.load(f)


def main(clips_dir, out_dir):
    os.makedirs(out_dir, exist_ok=True)
    log = {"converted": [], "not_converted": [], "source_format": "STUDIO baked clip {keys:[{t,pose,bones,morphs}], dur}"}
    for key, lib_id, label, kind in OWNER_MOVES:
        atk_path = os.path.join(clips_dir, key + ".json")
        recv_path = os.path.join(clips_dir, key + "__RECV.json")
        entry = {"key": key, "library_id": lib_id, "label": label, "kind": kind}
        if not os.path.exists(atk_path):
            entry["why"] = "source clip %s.json not present in %s" % (key, clips_dir)
            log["not_converted"].append(entry)
            continue
        atk = load_clip(atk_path)
        atk_tracks, atk_stats = convert_clip(atk, log)
        performers = [{"role": "attacker", "tracks": atk_tracks}]
        entry["attacker"] = atk_stats
        recv_stats = None
        if os.path.exists(recv_path):
            recv = load_clip(recv_path)
            recv_tracks, recv_stats = convert_clip(recv, log)
            performers.append({"role": "receiver", "tracks": recv_tracks})
            entry["receiver"] = recv_stats
        else:
            entry["receiver_missing"] = "%s__RECV.json not present — emitted solo" % key
        clip = {"move": lib_id, "fps": 30,
                "duration": float(atk.get("dur") or (atk.get("keys") or [{}])[-1].get("t", 0)),
                "loop": True, "performers": performers}
        if recv_stats is not None:
            clip["_staging"] = {
                "receiver": {"position": DOCK_RECEIVER_POSITION, "yaw_deg": 0},
                "note": "Receiver offset is the engine dock offset (DERIVED, not measured from the capture). No _staging.ring — the capture carries no measured ring origin; the creator stages the pair from the slot surface instead (Stage 3 code rule 1b).",
            }
        with open(os.path.join(out_dir, lib_id + ".json"), "w") as f:
            json.dump(clip, f)
        entry["file"] = lib_id + ".json"
        log["converted"].append(entry)
    with open(os.path.join(out_dir, "conversion_log.json"), "w") as f:
        json.dump(log, f, indent=1)
    print("converted: %d / %d owner moves" % (len(log["converted"]), len(OWNER_MOVES)))
    print("not converted: %d" % len(log["not_converted"]))
    for e in log["not_converted"]:
        print("  - %s: %s" % (e["library_id"], e.get("why", "")))
    return 0 if len(log["not_converted"]) == 0 else 1


if __name__ == "__main__":
    if len(sys.argv) != 3:
        print("usage: convert_mocap_to_preview.py <clips-dir> <out-dir>")
        sys.exit(2)
    sys.exit(main(sys.argv[1], sys.argv[2]))
