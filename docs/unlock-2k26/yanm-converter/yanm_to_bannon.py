#!/usr/bin/env python3
"""YANM -> Bannon clip JSON converter (v1).

Converts WWE 2K19 YANM animation clips (raw ``.yanm`` sections, or the
``.bin`` motion wrappers that hold 1+ YANM sections) into Bannon's
converted-clip JSON format -- the same schema as
``bannon-moveset-preview/stages/stage5/deploy/previews/2k26_*.json``::

    {"move", "fps": 60, "duration", "loop": false,
     "performers": [{"role": "performer",
                     "tracks": {"mixamorig:Hips": [{"t", "p", "q"}, ...],
                                "mixamorig:Spine1": [{"t", "q"}, ...], ...}}],
     "_retarget": {...}}

Decode basis (all validated 2026-11-19 on the 18,862-clip 2K19 moves pack,
see western-heart ``tools/wwe/yanm_decode.py`` / ``yanm_root.py`` /
``docs/YOBJ-YANM.md`` -- this file is an original implementation of the
documented format, stdlib only, no repo code imported or copied):

* YANM section: magic ``YANM``, u32 BE total length, u16 BE bone-entry
  count at 0x0A; entries follow at 0x10, chained by each entry's own
  header length (``count - 1`` entries).
* Bone entry: +0x00 u16 BE StartingID, +0x02 u16 BE header length,
  +0x04 i32 BE bone hash, +0x08 u32 BE Part A index, +0x0C u32 BE Part A
  length (4-byte units), +0x10/+0x14 Part B index/length (hlen >= 0x18).
  Part data starts at index + 8.
* Part A: 4-byte records (v0, v1, v2, dt). Signed-byte Euler angles,
  1 unit = 360/256 degrees; dt = frames until the next keyframe; the
  dts of a part sum to the clip's total frame count. Key i sits at
  frame sum(dt[0..i-1]).
  R_anim = Rx(v2) @ Ry(v0) @ Rz(v1) -- byte0 is the Y rotation, byte1
  the Z rotation, byte2 the X rotation.
* Elbow bones: bytes 0 and 2 are binary flags (-128 or 0), not
  rotations; -128 is treated as 0, leaving a clean 1-DOF hinge on byte1.
* Leg bones: byte2 (local-X twist) carries a 180-degree offset;
  adding 180 (mod 360) makes the feet point forward.
* J_Hips Part B (root motion, StartingID 0x4100): 8-byte BE records
  (i16 dx, i16 dy, i16 dz, u16 dt); the length field counts 8-byte
  records. Record 0 is (0,0,0,0). Value = root DISPLACEMENT over
  [frame, frame+dt); position at key i = forward cumulative sum of
  the values before i. Scale = first trailing float of the J_Hips
  entry (cm/unit); absolute start = next three trailing floats (cm).
  Trailing floats at +0x18 on 0x28-long entries. Coordinates (cm):
  x = lateral, y = vertical (+down), z = forward, 60 fps assumed.
  On StartingID 0x5100 hips entries the root motion is the third pair
  at +0x18 (index) / +0x1C (length), trailing floats at +0x20.
* Frame count = majority vote of the per-part dt sums.
* StartingID 0x0001 entries (knee blocks) are a different, undeciphered
  format -- skipped. Non-hips Part B tracks are undeciphered -- skipped.

Bannon mapping (v1):
* The 23 standard bones map 1:1 to Mixamo joint names (J_Spine1 ->
  mixamorig:Spine1; J_Clavicle -> mixamorig:Left/RightShoulder;
  J_Shoulder -> Left/RightArm; J_Elbow -> Left/RightForeArm;
  J_Wrist -> Left/RightHand; J_Leg -> Left/RightUpLeg; J_Knee ->
  Left/RightLeg (track absent: knee data undeciphered); J_Foot ->
  Left/RightFoot; J_Toe -> Left/RightToeBase).
* Rotations are emitted as the YANM animation rotation R_anim (Euler
  bytes -> quaternion). The rest-pose composition (R_rest @ R_anim, the
  YOBJ bind pose) is NOT done here -- it belongs to the retarget layer
  (Bannon ``tools/animation_bridge`` / ``retarget_animit.py``); the
  ``_retarget`` block says so explicitly. Do not play v1 output on a
  rest-posed rig and expect the source pose.
* Frame map: positions use G = diag(1,-1,-1) + cm -> m, the same frame
  map as the 2K26 ``.clips`` -> Bannon path; quats are conjugated by
  the same G (a 180-degree rotation about X: (x,y,z,w) -> (x,-y,-z,w)).
  In-engine verification of the frame map is still owed.
* ``vector`` / ``Ch_rotation`` / the unnamed ``0DAECC2D`` twin carry no
  joint rotation and are skipped (vector is used as a frame-count
  cross-check). Finger bones (62-bone entrance clips) are skipped in
  v1 -- the F0-F3 -> Mixamo 3-segment mapping is not yet validated.
* One JSON file per YANM section. A ``.bin`` wrapper can hold several
  sections; each becomes ``<stem>_s<index>.json`` with a single
  ``performer`` (which section is attacker vs receiver is not recorded
  in the wrapper -- pairing is follow-up work).

Usage:
  python3 yanm_to_bannon.py <clip.yanm | motion.bin>... --out DIR
  python3 yanm_to_bannon.py --self-test   # parse + validate the sample set
"""

import json
import math
import os
import struct
import sys
from collections import Counter

VERSION = "yanm-to-bannon v1 (2026-12-05)"
FPS = 60.0
STEP_DEG = 360.0 / 256.0  # 1 Euler unit, per yanm_decode.py

# Bone hashes: WrestleMINUS YANMBone enum (yanm.py) + position-mapped
# right-side / leg hashes (yanm_decode.py docstring).
BONE_HASHES = {
    0x0C5879E5: "vector",
    0xF91A7A26: "J_Hips",
    0x0DAECC2E: "Ch_rotation",
    0x0DAECC2D: "Ch_position?",  # unnamed twin of Ch_rotation; likely the
    0x3D185308: "J_Spine1",     # character-position twin. Meaning unproven.
    0xF9D973BE: "J_Head",
    0xF91972B1: "J_Neck",
    0xD153E363: "J_Clavicle_L",
    0xA46A2F43: "J_Shoulder_L",
    0x6742F8AA: "J_Elbow_L",
    0xD4C2705A: "J_Wrist_L",
    0xB10CEB4C: "J_MiddleF0_L",
    0xB10CAB4C: "J_MiddleF1_L",
    0xB10C6B4C: "J_MiddleF2_L",
    0xB10C2B4C: "J_MiddleF3_L",
    0xD153E37D: "J_Clavicle_R",
    0xA46A2F5D: "J_Shoulder_R",
    0x6742F8B4: "J_Elbow_R",
    0xD4C27044: "J_Wrist_R",
    0xCCB8C530: "J_Leg_L",
    0xEC2C1192: "J_Knee_L",
    0xFD6851FA: "J_Foot_L",
    0x4DF84531: "J_Toe_L",
    0xCCB8C52E: "J_Leg_R",
    0xEC2C118C: "J_Knee_R",
    0xFD6851E4: "J_Foot_R",
    0x4DF8452F: "J_Toe_R",
}

# 2K19 bone -> Mixamo joint. J_Knee_* maps here but its data is the
# undeciphered 0x0001 block, so knee tracks are absent from v1 output.
MIXAMO_MAP = {
    "J_Hips": "mixamorig:Hips",
    "J_Spine1": "mixamorig:Spine1",
    "J_Head": "mixamorig:Head",
    "J_Neck": "mixamorig:Neck",
    "J_Clavicle_L": "mixamorig:LeftShoulder",
    "J_Clavicle_R": "mixamorig:RightShoulder",
    "J_Shoulder_L": "mixamorig:LeftArm",
    "J_Shoulder_R": "mixamorig:RightArm",
    "J_Elbow_L": "mixamorig:LeftForeArm",
    "J_Elbow_R": "mixamorig:RightForeArm",
    "J_Wrist_L": "mixamorig:LeftHand",
    "J_Wrist_R": "mixamorig:RightHand",
    "J_Leg_L": "mixamorig:LeftUpLeg",
    "J_Leg_R": "mixamorig:RightUpLeg",
    "J_Knee_L": "mixamorig:LeftLeg",
    "J_Knee_R": "mixamorig:RightLeg",
    "J_Foot_L": "mixamorig:LeftFoot",
    "J_Foot_R": "mixamorig:RightFoot",
    "J_Toe_L": "mixamorig:LeftToeBase",
    "J_Toe_R": "mixamorig:RightToeBase",
}

SKIP_BONES = {"vector", "Ch_rotation", "Ch_position?"}  # no joint rotation


def _u16be(b, o):
    return struct.unpack_from(">H", b, o)[0]


def _u32be(b, o):
    return struct.unpack_from(">I", b, o)[0]


def _i16be(b, o):
    return struct.unpack_from(">h", b, o)[0]


def _f32be(b, o):
    return struct.unpack_from(">f", b, o)[0]


def _s8(v):
    return v - 256 if v >= 128 else v


def euler_to_quat(x_deg, y_deg, z_deg):
    """R = Rx(x) @ Ry(y) @ Rz(z); returns (x, y, z, w)."""
    hx, hy, hz = (math.radians(a) / 2.0 for a in (x_deg, y_deg, z_deg))
    cx, sx = math.cos(hx), math.sin(hx)
    cy, sy = math.cos(hy), math.sin(hy)
    cz, sz = math.cos(hz), math.sin(hz)
    # q = qx * qy * qz (apply z first, then y, then x)
    # qx=(sx,0,0,cx) qy=(0,sy,0,cy) qz=(0,0,sz,cz)
    x = sx * cy * cz + cx * sy * sz
    y = cx * sy * cz - sx * cy * sz
    z = cx * cy * sz + sx * sy * cz
    w = cx * cy * cz - sx * sy * sz
    return (x, y, z, w)


def quat_norm(q):
    n = math.sqrt(sum(c * c for c in q))
    return tuple(c / n for c in q) if n > 0 else (0.0, 0.0, 0.0, 1.0)


def conjugate_g(q):
    """Conjugate by G = diag(1,-1,-1) (180 deg about X): (x,y,z,w)->(x,-y,-z,w)."""
    x, y, z, w = q
    return (x, -y, -z, w)


def find_yanm_sections(data):
    """All YANM sections in a buffer (raw .yanm or .bin wrapper)."""
    sections = []
    start = 0
    while True:
        i = data.find(b"YANM", start)
        if i < 0:
            break
        if i + 8 <= len(data):
            total = _u32be(data, i + 4)
            if 0x40 <= total <= len(data) - i:
                sections.append((i, data[i:i + total]))
        start = i + 4
    return sections


class YanmSection:
    """One parsed YANM section (structure only; decode in convert())."""

    def __init__(self, data, offset):
        if data[:4] != b"YANM":
            raise ValueError("not a YANM section")
        self.data = data
        self.offset = offset
        self.total_length = _u32be(data, 4)
        self.count_field = _u16be(data, 0x0A)
        self.bones = []
        off = 0x10
        for _ in range(self.count_field - 1):
            if off + 0x10 > len(data):
                break
            sid = _u16be(data, off)
            hlen = _u16be(data, off + 2)
            bone_hash = _u32be(data, off + 4)
            pa_idx = _u32be(data, off + 8)
            pa_len = _u32be(data, off + 0x0C)
            pb_idx = pb_len = 0
            if hlen >= 0x18:
                pb_idx = _u32be(data, off + 0x10)
                pb_len = _u32be(data, off + 0x14)
            entry = {
                "offset": off,
                "starting_id": sid,
                "header_len": hlen,
                "bone_hash": bone_hash,
                "bone": BONE_HASHES.get(bone_hash, "hash_%08X" % bone_hash),
                "part_a": (pa_idx, pa_len),
                "part_b": (pb_idx, pb_len),
                "special": sid == 0x0001,
            }
            # Range-check parts against the section's declared length.
            limit = self.total_length or len(data)
            entry["part_a_ok"] = (pa_len == 0 or
                                  pa_idx + 8 + pa_len * 4 <= limit)
            entry["part_b_ok"] = (pb_len == 0 or
                                  pb_idx + 8 + pb_len * 4 <= limit)
            self.bones.append(entry)
            if hlen < 0x10 or hlen > 0x100:
                break
            off += hlen


def decode_part_a(section, entry):
    """4-byte records (v0, v1, v2, dt) -> list of (frame, v0, v1, v2).

    Key i sits at frame sum(dt[0..i-1]); total frames = sum of all dt.
    Zero-dt records share a frame; the later value wins (dict by frame).
    """
    idx, n = entry["part_a"]
    raw = section.data[idx + 8: idx + 8 + n * 4]
    keys = {}
    frame = 0
    for j in range(0, len(raw) - 3, 4):
        v0, v1, v2, dt = _s8(raw[j]), _s8(raw[j + 1]), _s8(raw[j + 2]), raw[j + 3]
        keys[frame] = (v0, v1, v2)
        frame += dt
    return sorted(keys.items()), frame


def decode_hips_root(section, entry):
    """J_Hips root motion -> (keys, total_frames, scale, start, saturated).

    keys: list of (frame, (x, y, z)) in centimetres, shared pair frame
    (x lateral, y vertical +down, z forward). Position at key i is the
    forward cumulative sum of the displacements before i, plus the
    absolute start from the entry's trailing floats.
    """
    sid = entry["starting_id"]
    hlen = entry["header_len"]
    base = entry["offset"]
    if sid == 0x5100:
        # Root motion is the third pair at +0x18/+0x1C; floats at +0x20.
        idx = _u32be(section.data, base + 0x18)
        n = _u32be(section.data, base + 0x1C)
        fbase = base + 0x20
    else:  # 0x4100 (and friends): Part B is root motion, floats at +0x18.
        idx, n = entry["part_b"]
        fbase = base + 0x18
    scale = _f32be(section.data, fbase)
    start = tuple(_f32be(section.data, fbase + 4 + 4 * k) for k in range(3))
    raw = section.data[idx + 8: idx + 8 + n * 8]
    keys = {}
    pos = [0.0, 0.0, 0.0]
    frame = 0
    saturated = 0
    for j in range(0, len(raw) - 7, 8):
        dx = _i16be(raw, j)
        dy = _i16be(raw, j + 2)
        dz = _i16be(raw, j + 4)
        dt = _u16be(raw, j + 6)
        if max(abs(dx), abs(dy), abs(dz)) == 32766:
            saturated += 1
        keys[frame] = tuple(pos)
        pos[0] += dx
        pos[1] += dy
        pos[2] += dz
        frame += dt
    total = frame
    out = [(f, (start[0] + scale * p[0],
                start[1] + scale * p[1],
                start[2] + scale * p[2])) for f, p in sorted(keys.items())]
    return out, total, scale, start, saturated


def convert_section(section, move_name, source_label):
    """YANM section -> (Bannon clip JSON dict, stats dict)."""
    stats = {"bones": len(section.bones), "tracks": 0, "skipped": Counter(),
             "elbow_flags_fixed": 0, "leg_twist_fixed": 0,
             "saturated_root_records": 0, "frame_votes": Counter(),
             "vector_check": None, "root_scale_cm_per_unit": None}
    dt_sums = []
    tracks = {}
    hips_entry = None

    for entry in section.bones:
        name = entry["bone"]
        if entry["special"]:
            stats["skipped"]["special_0x0001(%s)" % name] += 1
            continue
        if name in SKIP_BONES:
            if name == "vector":
                idx, n = entry["part_a"]
                raw = section.data[idx + 8: idx + 8 + n * 4]
                dt_sums.append(sum(raw[j + 3] for j in range(0, len(raw) - 3, 4)))
                stats["vector_check"] = dt_sums[-1]
            else:
                stats["skipped"][name] += 1
            continue
        if name not in MIXAMO_MAP:
            stats["skipped"]["unmapped(%s)" % name] += 1
            continue
        if not entry["part_a_ok"] or entry["part_a"][1] == 0:
            stats["skipped"]["no_part_a(%s)" % name] += 1
            continue
        if name == "J_Hips":
            hips_entry = entry
        keys, total = decode_part_a(section, entry)
        dt_sums.append(total)
        joint = MIXAMO_MAP[name]
        # Euler bytes -> R_anim quats, with elbow/leg fixes.
        qkeys = {}
        prev = None
        for frame, (v0, v1, v2) in keys:
            if name in ("J_Elbow_L", "J_Elbow_R"):
                fixed = 0
                if v0 == -128:
                    v0 = 0
                    fixed += 1
                if v2 == -128:
                    v2 = 0
                    fixed += 1
                stats["elbow_flags_fixed"] += fixed
            if name in ("J_Leg_L", "J_Leg_R"):
                # 180-degree twist offset (feet point forward).
                v2 = (v2 + 128) % 256
                if v2 >= 128:
                    v2 -= 256
                stats["leg_twist_fixed"] += 1
            q = quat_norm(euler_to_quat(v2 * STEP_DEG, v0 * STEP_DEG,
                                        v1 * STEP_DEG))
            q = conjugate_g(q)
            if prev is not None:
                dot = sum(a * b for a, b in zip(q, prev))
                if dot < 0:
                    q = tuple(-c for c in q)
            prev = q
            qkeys[frame] = q
        tracks[joint] = [{"t": round(f / FPS, 4),
                          "q": [round(c, 5) for c in q]}
                         for f, q in sorted(qkeys.items())]
        stats["tracks"] += 1

    # Root motion onto the Hips track.
    root_total = None
    if hips_entry is not None and hips_entry["part_b_ok"] \
            and hips_entry["part_b"][1] > 0:
        try:
            rkeys, root_total, scale, start, saturated = decode_hips_root(
                section, hips_entry)
            stats["root_scale_cm_per_unit"] = scale
            stats["saturated_root_records"] = saturated
            dt_sums.append(root_total)
            hips_joint = MIXAMO_MAP["J_Hips"]
            if hips_joint in tracks:
                pos_by_frame = {}
                for f, (x, y, z) in rkeys:
                    # cm -> m, G = diag(1,-1,-1).
                    pos_by_frame[f] = (round(x / 100.0, 5),
                                       round(-y / 100.0, 5),
                                       round(-z / 100.0, 5))
                # Merge rotation keys and root keys onto one frame grid.
                # Every Hips key carries both p and q (the shape the
                # Bannon previews use); missing values hold the last one.
                merged = {}
                for k in tracks[hips_joint]:
                    f = int(round(k["t"] * FPS))
                    merged.setdefault(f, {})["q"] = k["q"]
                for f, p in pos_by_frame.items():
                    merged.setdefault(f, {})["p"] = list(p)
                rebuilt = []
                last_p = last_q = None
                for f in sorted(merged):
                    vals = merged[f]
                    if "p" in vals:
                        last_p = vals["p"]
                    if "q" in vals:
                        last_q = vals["q"]
                    if last_p is None or last_q is None:
                        continue
                    rebuilt.append({"t": round(f / FPS, 4),
                                    "p": last_p, "q": last_q})
                tracks[hips_joint] = rebuilt
        except (struct.error, IndexError, ValueError) as exc:
            stats["skipped"]["root_motion_error(%s)" % exc] += 1

    # Frame count = majority vote of the per-part dt sums.
    vote = Counter(dt_sums)
    frames, votes = vote.most_common(1)[0] if vote else (0, 0)
    stats["frame_votes"] = dict(vote)
    stats["frames"] = frames
    stats["frame_agreement"] = "%d/%d parts" % (votes, len(dt_sums))
    stats["root_total_frames"] = root_total
    stats["duration_s"] = round(frames / FPS, 4) if frames else 0.0

    clip = {
        "move": move_name,
        "fps": 60,
        "duration": stats["duration_s"],
        "loop": False,
        "performers": [{"role": "performer", "tracks": tracks}],
        "_retarget": {
            "converter": VERSION,
            "source_file": source_label,
            "source_format": "WWE 2K19 YANM (Yuke's Animation)",
            "decode_basis": "Part A signed-byte Euler, 1 unit = 360/256 deg; "
                            "R_anim = Rx(v2) @ Ry(v0) @ Rz(v1); "
                            "J_Hips Part B root motion (8-byte records, "
                            "forward cumulative displacement)",
            "frame_map": "G = diag(1,-1,-1) + cm->m on root positions; "
                         "quats conjugated by the same G "
                         "(same frame map as the 2K26 .clips path)",
            "rest_pose": "NOT composed: tracks carry R_anim only. Compose "
                         "with the target rig's rest pose in the retarget "
                         "layer (tools/animation_bridge) before play.",
            "frames": frames,
            "frame_agreement": stats["frame_agreement"],
            "tracks": stats["tracks"],
            "limits": [
                "no knee bend (StartingID 0x0001 blocks undeciphered)",
                "non-hips Part B tracks not applied (meaning open)",
                "no finger tracks in v1 (F0-F3 -> Mixamo mapping unvalidated)",
                "60 fps assumed (2K19 simulation rate)",
                "rest pose not composed (see rest_pose)",
                "frame map assumed same as 2K26 path; in-engine check owed",
            ],
            "stats": {k: (dict(v) if isinstance(v, Counter) else v)
                      for k, v in stats.items() if k != "frame_votes"},
            "frame_votes": stats["frame_votes"],
        },
    }
    return clip, stats


def convert_file(path, out_dir, prefix="2k19"):
    """Convert every YANM section in one file; returns list of (out, stats)."""
    with open(path, "rb") as f:
        data = f.read()
    if not data:
        return [("<empty file>", {"error": "empty file"})]
    sections = find_yanm_sections(data)
    if not sections:
        return [("<no YANM>", {"error": "no YANM magic found"})]
    stem = os.path.splitext(os.path.basename(path))[0]
    results = []
    for i, (off, sec) in enumerate(sections):
        try:
            parsed = YanmSection(sec, off)
        except ValueError as exc:
            results.append(("<section@%d" % off, {"error": str(exc)}))
            continue
        move = "%s_%s_s%d" % (prefix, stem, i)
        clip, stats = convert_section(parsed, move, "%s#section@%d" % (stem, off))
        out_path = os.path.join(out_dir, move + ".json")
        with open(out_path, "w") as f:
            json.dump(clip, f)
        results.append((out_path, stats))
    return results


def main(argv):
    argv = argv[1:]  # drop program name
    if "--self-test" in argv:
        return self_test()
    out_dir = None
    args = []
    i = 0
    while i < len(argv):
        if argv[i] == "--out":
            out_dir = argv[i + 1]
            i += 2
        elif argv[i].startswith("--"):
            i += 1
        else:
            args.append(argv[i])
            i += 1
    if not args or not out_dir:
        print(__doc__)
        print("usage: yanm_to_bannon.py <clip.yanm|motion.bin>... --out DIR")
        return 2
    os.makedirs(out_dir, exist_ok=True)
    for path in args:
        for out, stats in convert_file(path, out_dir):
            print("%s -> %s" % (path, out))
            print("   frames=%s agreement=%s tracks=%s skipped=%s" % (
                stats.get("frames"), stats.get("frame_agreement"),
                stats.get("tracks"), dict(stats.get("skipped", {}))))
    return 0


def self_test():
    """Convert the /tmp/yanm-samples set and validate the outputs."""
    import glob
    import subprocess
    samples = sorted(glob.glob("/tmp/yanm-samples/*.bin"))
    if not samples:
        print("self-test: no samples in /tmp/yanm-samples (fetch .bin files "
              "from western-heart teardown/wwe2k19/extracted/ingame/motion "
              "via the GitHub API first)")
        return 2
    out_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                           "converted")
    os.makedirs(out_dir, exist_ok=True)
    rc = main(["yanm_to_bannon.py"] + samples + ["--out", out_dir])
    if rc:
        return rc
    converted = sorted(glob.glob(os.path.join(out_dir, "*.json")))
    ref = "/home/hatch/workspace/bannon-moveset-preview/stages/stage5/" \
          "deploy/previews/2k26_201_facebreaker.json"
    cmd = ["python3",
           os.path.join(os.path.dirname(os.path.abspath(__file__)),
                        "check_converted.py")]
    if os.path.exists(ref):
        cmd += ["--preview", ref]
    cmd += converted
    return subprocess.call(cmd)


if __name__ == "__main__":
    sys.exit(main(sys.argv))
