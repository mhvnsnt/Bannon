#!/usr/bin/env python3
"""fbx_wrestling_to_bannon.py — convert the two-performer wrestling FBX JSONs
into Bannon clip JSONs.

Source: assets/moves/fbx/wrestling_*.json (staged from
mhvnsnt/wrestling-game moves/wrestling/): each file holds one clip,
{"clips": {name: {"dur", "times", "atk": {bone: [quat xyzw...]},
"vic": {bone: [quat xyzw...]}}}} — two performers, quaternion tracks,
Mixamo-style bone names, 24 fps, rotation only (no root translation).

Output: assets/moves/clips/WRESTLING_<MOVE>.json (attacker) +
WRESTLING_<MOVE>__RECV.json (victim) — the engine's established two-body
convention (see BANNON_v150.html PAIRS: JUNGLE_JUICE + __RECV, 14 pairs).

Conversion (mechanical, no re-interpretation):
  1. Split atk/vic into two single-performer tracks (D1: the engine is
     single-performer; the __RECV pair is how two-body plays).
  2. Quats -> Euler XYZ, matching the engine exactly: BANNON_v150.html
     applies clip bones as new THREE.Euler(rx, ry, rz, 'XYZ'), so the
     extraction below is three.js's setFromQuaternion 'XYZ' branch.
  3. Bone-map via tools/generative/retarget/mixamo_map.json (Mixamo names
     -> mixamorig: bones), colon stripped to the dominant no-colon form
     used by 574/973 clips (retarget_clip.cjs treats both as equivalent).
  4. Resample to <=32 keys, uniform across the duration including first
     and last frames (house style: median 24 keys, max 32 across the
     973-clip library). Numbers rounded to 4 decimals (bake_clips.cjs).
  5. Bones-only clips (no pose block): the source has no root translation,
     and 298 existing clips are bones-only. The engine's rest*clip
     default applies until clip_conventions.json carries a measured
     verdict for the new clips (run clip_convention_census.cjs).

Usage:
  python3 tools/moves/fbx_wrestling_to_bannon.py [--src DIR] [--out DIR]
Defaults: --src assets/moves/fbx, --out assets/moves/clips.

Validation: every converted key round-trips quat->euler->quat and the
max angular error is reported (must stay under 0.5 deg); outputs are
re-parsed as Bannon clips before the script exits 0.
"""
import argparse
import json
import math
import os
import sys

# FBX bone name -> Bannon mixamorig bone (no-colon form).
# From tools/generative/retarget/mixamo_map.json (BVH name -> mixamorig: bone):
# hips->Hips, spine->Spine, chest->Spine2, head->Head, upperArmL->LeftArm,
# lowerArmL->LeftForeArm, handL->LeftHand, upperLegL->LeftUpLeg,
# lowerLegL->LeftLeg, footL->LeftFoot (and R mirrored). The 16-bone FBX set
# has no neck, shoulders, Spine1, toes or fingers — those bones are simply
# absent from the converted clips (partial bone sets are normal: 89 clips
# use a 14-17 bone subset).
BONE_MAP = {
    "hips": "mixamorigHips",
    "spine": "mixamorigSpine",
    "chest": "mixamorigSpine2",
    "head": "mixamorigHead",
    "upperArmL": "mixamorigLeftArm",
    "lowerArmL": "mixamorigLeftForeArm",
    "handL": "mixamorigLeftHand",
    "upperArmR": "mixamorigRightArm",
    "lowerArmR": "mixamorigRightForeArm",
    "handR": "mixamorigRightHand",
    "upperLegL": "mixamorigLeftUpLeg",
    "lowerLegL": "mixamorigLeftLeg",
    "footL": "mixamorigLeftFoot",
    "upperLegR": "mixamorigRightUpLeg",
    "lowerLegR": "mixamorigRightLeg",
    "footR": "mixamorigRightFoot",
}

# Source clip key -> Bannon clip stem (the move name; german is the German suplex).
CLIP_NAMES = {
    "wrestling_suplex": "SUPLEX",
    "wrestling_brainbuster": "BRAINBUSTER",
    "wrestling_chokeslam": "CHOKESLAM",
    "wrestling_ddt": "DDT",
    "wrestling_german": "GERMAN_SUPLEX",
    "wrestling_tombstone": "TOMBSTONE",
}

MAX_KEYS = 32


def quat_to_matrix(q):
    """Unit quat [x, y, z, w] -> 3x3 rotation matrix (row-major)."""
    x, y, z, w = q
    return [
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)],
    ]


def quat_to_euler_xyz(q):
    """Quat [x, y, z, w] -> (rx, ry, rz) radians, THREE.Euler 'XYZ' order.

    This is three.js Euler.setFromQuaternion's 'XYZ' branch exactly:
    R = Rx * Ry * Rz, y = asin(R[0][2]), x = atan2(-R[1][2], R[2][2]),
    z = atan2(-R[0][1], R[0][0]), with the gimbal-lock branch at |R[0][2]| ~ 1.
    """
    r = quat_to_matrix(q)
    m13 = max(-1.0, min(1.0, r[0][2]))
    y = math.asin(m13)
    if abs(m13) < 0.9999999:
        x = math.atan2(-r[1][2], r[2][2])
        z = math.atan2(-r[0][1], r[0][0])
    else:
        x = math.atan2(r[2][1], r[1][1])
        z = 0.0
    return (x, y, z)


def euler_xyz_to_quat(rx, ry, rz):
    """(rx, ry, rz) 'XYZ' -> quat [x, y, z, w]. Same formula as the census
    tool's quatOfEuler (tools/model_diag/clip_convention_census.cjs)."""
    cx, sx = math.cos(rx / 2), math.sin(rx / 2)
    cy, sy = math.cos(ry / 2), math.sin(ry / 2)
    cz, sz = math.cos(rz / 2), math.sin(rz / 2)
    return [
        sx * cy * cz + cx * sy * sz,
        cx * sy * cz - sx * cy * sz,
        cx * cy * sz + sx * sy * cz,
        cx * cy * cz - sx * sy * sz,
    ]


def quat_angle_deg(a, b):
    """Angle between two quats in degrees (double-cover aware)."""
    d = abs(sum(x * y for x, y in zip(a, b)))
    return 2 * math.degrees(math.acos(min(1.0, d)))


def resample_indices(n_frames, max_keys):
    """Uniform frame indices, count <= max_keys, always incl. 0 and last."""
    if n_frames <= max_keys:
        return list(range(n_frames))
    idx = sorted({round(i * (n_frames - 1) / (max_keys - 1)) for i in range(max_keys)})
    return idx


def convert_track(times, track, max_keys=MAX_KEYS):
    """One performer's {bone: [quat...]} -> Bannon keys[] + max round-trip error."""
    bones = sorted(track.keys())
    n_frames = len(times)
    idxs = resample_indices(n_frames, max_keys)
    keys = []
    max_err = 0.0
    for fi in idxs:
        bones_out = {}
        for b in bones:
            q = track[b][fi]
            n = math.sqrt(sum(v * v for v in q)) or 1.0
            qn = [v / n for v in q]
            rx, ry, rz = quat_to_euler_xyz(qn)
            # round-trip check on the ROUNDED values (what actually ships)
            rrx, rry, rrz = round(rx, 4), round(ry, 4), round(rz, 4)
            q2 = euler_xyz_to_quat(rrx, rry, rrz)
            err = quat_angle_deg(qn, q2)
            if err > max_err:
                max_err = err
            bones_out[BONE_MAP[b]] = {"rx": rrx, "ry": rry, "rz": rrz}
        keys.append({"t": round(times[fi], 4), "bones": bones_out})
    return keys, max_err


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--src", default=None)
    ap.add_argument("--out", default=None)
    args = ap.parse_args()
    repo = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
    src_dir = args.src or os.path.join(repo, "assets", "moves", "fbx")
    out_dir = args.out or os.path.join(repo, "assets", "moves", "clips")
    files = sorted(f for f in os.listdir(src_dir) if f.startswith("wrestling") and f.endswith(".json"))
    if not files:
        print(f"no wrestling_*.json found in {src_dir}")
        return 1
    worst = 0.0
    wrote = []
    for fn in files:
        with open(os.path.join(src_dir, fn)) as fh:
            data = json.load(fh)
        clips = data["clips"]
        assert len(clips) == 1, f"{fn}: expected 1 clip, got {len(clips)}"
        src_key, clip = next(iter(clips.items()))
        stem = CLIP_NAMES.get(src_key)
        if stem is None:
            print(f"SKIP {fn}: unknown clip key {src_key!r} (no Bannon name mapped)")
            continue
        dur, times = clip["dur"], clip["times"]
        for who, suffix in (("atk", ""), ("vic", "__RECV")):
            track = clip[who]
            missing = [b for b in track if b not in BONE_MAP]
            if missing:
                print(f"SKIP {fn} {who}: unmapped bones {missing}")
                return 1
            keys, err = convert_track(times, track)
            worst = max(worst, err)
            out = {"dur": dur, "keys": keys}
            name = f"WRESTLING_{stem}{suffix}.json"
            path = os.path.join(out_dir, name)
            with open(path, "w") as fh:
                json.dump(out, fh)
            # re-parse check: it must load as a Bannon clip
            with open(path) as fh:
                chk = json.load(fh)
            assert chk["dur"] == dur and len(chk["keys"]) == len(keys)
            wrote.append((name, dur, len(keys), len(track)))
    for name, dur, nk, nb in wrote:
        print(f"  {name}: dur {dur}s, {nk} keys, {nb} bones")
    print(f"max round-trip error over all converted keys: {worst:.4f} deg")
    if worst > 0.5:
        print("FAIL: round-trip error over 0.5 deg — conversion is lossy, investigate")
        return 1
    print(f"wrote {len(wrote)} clips -> {out_dir}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
