#!/usr/bin/env python3
"""ur_bank_to_bannon.py — convert Urban Reign wh-anim/1 packed banks to Bannon clips.

Source: assets/moves/urban-reign/anim-banks/ur-general-{normal,30frame,weapon}/
each holding clips.json (per-motion metadata) + rows.pack.json (base64 i16
quaternion rows, scale 32767, xyzw) + skeleton.json (21 generic bone_N names,
60 fps, root bone_12). Quats are delta-composed absolute locals
(q_local = q_bindlocal x q_euler), so they decode straight to per-bone local
rotations — the same thing a Bannon clip bone track holds.

THE BONE MAP IS MISSING — this tool refuses to convert without one.
The staged skeleton.json lists only generic bone_0..bone_36 names with no
parent hierarchy and no body-part labels; its `mapping` field is a one-line
provenance note, not a map. The real map (MB2NODE: motion bone -> GLB node
index) lives in western-heart's ur_skin_bake.py, which was NOT staged with
this payload. Guessing which bone_N is a hip or a thigh would ship wrong
animations, so conversion requires an explicit map file:

  {"bone_0": "mixamorigHips", "bone_1": "mixamorigSpine", ...}

covering all 21 bones in the bank's skeleton.json. Build it from the UR GLB
node names (ur_skin_bake.py MB2NODE + the GLB) and pass it with --map.
Unmapped bones are an error, not a skip.

Usage:
  # Validate the decode path without a map (decodes every row, checks quat
  # norms + frame counts against clips.json, writes nothing):
  python3 tools/moves/ur_bank_to_bannon.py --bank assets/moves/urban-reign/anim-banks/ur-general-normal --dry-run
  # Convert (needs the map):
  python3 tools/moves/ur_bank_to_bannon.py --bank <dir> --map <map.json> [--select ur_m000,ur_m001] [--out assets/moves/clips]

Conversion (mechanical, same house rules as fbx_wrestling_to_bannon.py):
  1. base64 i16 -> quats (xyzw, /32767), [frame][bone] order per skeleton.json.
  2. Quats -> Euler XYZ, three.js 'XYZ' branch (the engine applies clip bones
     as new THREE.Euler(rx, ry, rz, 'XYZ')).
  3. Bone-map via --map (mixamorig names, no-colon dominant form).
  4. Resample to <=32 keys, uniform incl. first + last frame; 4-decimal rounding.
  5. Bones-only clips (no pose block): the banks carry root translation
     (root_t) but no bind positions or hierarchy, so no FK pose can be built
     honestly. The engine's rest*clip default applies until
     clip_conventions.json carries a measured verdict (run
     clip_convention_census.cjs on converted clips).

Output names: UR_<BANK>_<CLIP>.json, e.g. UR_NORMAL_ur_m000.json. Named moves
(from assets/moves/urban-reign-named-moves.json) keep their ur_mNNN clip id
here; renaming a clip to its motdatName is the D5 decision (Mars's call).
"""
import argparse
import base64
import json
import math
import os
import struct
import sys

MAX_KEYS = 32


def quat_to_matrix(q):
    x, y, z, w = q
    return [
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)],
    ]


def quat_to_euler_xyz(q):
    """Quat [x, y, z, w] -> (rx, ry, rz) radians, THREE.Euler 'XYZ' order
    (three.js Euler.setFromQuaternion 'XYZ' branch; same formula as
    fbx_wrestling_to_bannon.py)."""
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


def decode_rows(b64, n_frames, n_bones):
    """base64 i16 quat rows -> list of frames; each frame is a list of n_bones
    [x, y, z, w] quats. Raises on length mismatch."""
    raw = base64.b64decode(b64)
    expect = n_frames * n_bones * 4 * 2
    if len(raw) != expect:
        raise ValueError(f"row bytes {len(raw)} != expected {expect} "
                         f"({n_frames} frames x {n_bones} bones x 4 x i16)")
    vals = struct.unpack(f"<{len(raw) // 2}h", raw)
    frames = []
    i = 0
    for _ in range(n_frames):
        frame = []
        for _ in range(n_bones):
            q = [vals[i + k] / 32767.0 for k in range(4)]
            i += 4
            frame.append(q)
        frames.append(frame)
    return frames


def resample_indices(n_frames, max_keys):
    if n_frames <= max_keys:
        return list(range(n_frames))
    return sorted({round(i * (n_frames - 1) / (max_keys - 1)) for i in range(max_keys)})


def load_bank(bank_dir):
    with open(os.path.join(bank_dir, "skeleton.json")) as fh:
        skel = json.load(fh)
    with open(os.path.join(bank_dir, "clips.json")) as fh:
        clips = json.load(fh)["clips"]
    with open(os.path.join(bank_dir, "rows.pack.json")) as fh:
        pack = json.load(fh)
    return skel, clips, pack


def dry_run(bank_dir):
    skel, clips, pack = load_bank(bank_dir)
    bones = skel["bones"]
    print(f"bank: {bank_dir}")
    print(f"  format {skel['format']}, {skel['fps']} fps, {len(bones)} bones, root {skel['root_bone']}")
    print(f"  clips: {len(clips)}, rows: {len(pack['rows'])}, encoding: {pack['encoding']}")
    worst_norm_err = 0.0
    checked = 0
    for meta in clips:
        name = meta["name"]
        frames = decode_rows(pack["rows"][name], meta["frames"], len(bones))
        for fr in frames:
            for q in fr:
                n = math.sqrt(sum(v * v for v in q))
                worst_norm_err = max(worst_norm_err, abs(n - 1.0))
        checked += 1
    print(f"  decoded {checked} clips; worst |quat|-1 error: {worst_norm_err:.5f}")
    if worst_norm_err > 0.01:
        print("  FAIL: quats are not unit quats — decode is wrong, investigate")
        return 1
    print("  decode OK (quats unit, frame counts match clips.json)")
    return 0


def convert(bank_dir, map_path, out_dir, select):
    with open(map_path) as fh:
        bmap = json.load(fh)
    skel, clips, pack = load_bank(bank_dir)
    bones = skel["bones"]
    missing = [b for b in bones if b not in bmap]
    if missing:
        print(f"ERROR: map {map_path} is missing bones: {missing}")
        print("Every bone in skeleton.json needs a Bannon bone name. No guessing.")
        return 1
    bank_tag = os.path.basename(bank_dir).replace("ur-general-", "").upper()
    names = set(select) if select else None
    wrote = []
    for meta in clips:
        name = meta["name"]
        if names is not None and name not in names:
            continue
        frames = decode_rows(pack["rows"][name], meta["frames"], len(bones))
        idxs = resample_indices(meta["frames"], MAX_KEYS)
        keys = []
        for fi in idxs:
            bones_out = {}
            for bi, b in enumerate(bones):
                q = frames[fi][bi]
                n = math.sqrt(sum(v * v for v in q)) or 1.0
                rx, ry, rz = quat_to_euler_xyz([v / n for v in q])
                bones_out[bmap[b]] = {"rx": round(rx, 4), "ry": round(ry, 4), "rz": round(rz, 4)}
            keys.append({"t": round(fi / skel["fps"], 4), "bones": bones_out})
        out_name = f"UR_{bank_tag}_{name}.json"
        out_path = os.path.join(out_dir, out_name)
        with open(out_path, "w") as fh:
            json.dump({"dur": meta["duration_s"], "keys": keys}, fh)
        with open(out_path) as fh:
            chk = json.load(fh)
        assert chk["dur"] == meta["duration_s"] and len(chk["keys"]) == len(keys)
        wrote.append(out_name)
    print(f"wrote {len(wrote)} clips -> {out_dir}")
    return 0


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--bank", required=True)
    ap.add_argument("--map", default=None)
    ap.add_argument("--out", default=None)
    ap.add_argument("--select", default=None, help="comma-separated clip names, e.g. ur_m000,ur_m001")
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()
    repo = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
    if args.dry_run:
        return dry_run(args.bank)
    if not args.map:
        print("ERROR: --map is required. The staged skeleton.json has only generic")
        print("bone_N names; the MB2NODE bone map lives in western-heart's")
        print("ur_skin_bake.py and was not staged. Build a map file")
        print('  {"bone_0": "mixamorigHips", ...}  (all 21 bones)')
        print("from the UR GLB node names and pass it with --map. This tool will")
        print("not guess a bone map. Use --dry-run to validate the decode path.")
        return 1
    out_dir = args.out or os.path.join(repo, "assets", "moves", "clips")
    os.makedirs(out_dir, exist_ok=True)
    select = [s.strip() for s in args.select.split(",")] if args.select else None
    return convert(args.bank, args.map, out_dir, select)


if __name__ == "__main__":
    sys.exit(main())
