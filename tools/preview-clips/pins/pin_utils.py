#!/usr/bin/env python3
"""Pin worker utilities: reuse-copy intermediates, gate-check previews.

Reuse-copy: an intermediate keyed by SOURCE clip name (intermediates/)
becomes a pin intermediate keyed by the 2K26 pin id (pins/intermediates/)
with the "move" field rewritten — the assembler names outputs by input
filename and stamps inter["move"] into the preview, so both must be the
pin id.
"""
import json
import os
import sys

WORK = "/home/hatch/workspace/preview-clips"


def reuse_intermediate(src_path, pin_id, dst_dir):
    """Copy a source-keyed intermediate to pins/intermediates/<pin>.json
    with the move field rewritten to the pin id. Returns dst path."""
    inter = json.load(open(src_path))
    inter["move"] = pin_id
    inter.setdefault("_pin_reuse", {})["source_intermediate"] = \
        os.path.basename(src_path)
    os.makedirs(dst_dir, exist_ok=True)
    dst = os.path.join(dst_dir, pin_id + ".json")
    with open(dst, "w") as f:
        json.dump(inter, f, separators=(",", ":"))
    return dst


def gate_check(path, expect_move=None, expect_receiver=None):
    """Validate a final preview JSON against the clip contract gates.
    Returns (ok, [problems], info)."""
    problems = []
    info = {}
    size = os.path.getsize(path)
    info["size_kb"] = round(size / 1024, 1)
    if size <= 5 * 1024:
        problems.append(f"file too small: {size} B (<=5KB)")
    try:
        d = json.load(open(path))
    except Exception as e:
        return False, [f"unparseable JSON: {e}"], info
    if expect_move and d.get("move") != expect_move:
        problems.append(f"move field {d.get('move')!r} != {expect_move!r}")
    if d.get("fps") != 30:
        problems.append(f"fps {d.get('fps')} != 30")
    if not isinstance(d.get("duration"), (int, float)) \
            or d.get("duration", 0) <= 0:
        problems.append(f"bad duration {d.get('duration')!r}")
    if d.get("loop") is not True:
        problems.append("loop != true")
    perfs = d.get("performers", [])
    roles = [p.get("role") for p in perfs]
    if "attacker" not in roles:
        problems.append("no attacker performer")
    if expect_receiver is True and "receiver" not in roles:
        problems.append("expected receiver performer, missing")
    if expect_receiver is False and "receiver" in roles:
        problems.append("unexpected receiver performer on solo move")
    n_tracks = 0
    for p in perfs:
        tracks = p.get("tracks", {})
        n_tracks += len(tracks)
        for bone, keys in tracks.items():
            if ":" in bone or " " in bone or "." in bone \
                    or "[" in bone or "/" in bone:
                problems.append(f"unsanitized bone name {bone!r}")
            ts = [k.get("t") for k in keys]
            if ts != sorted(ts):
                problems.append(f"keys unsorted by t in {bone}")
            for k in keys:
                q = k.get("q")
                if not q or len(q) != 4:
                    problems.append(f"bad q in {bone} @{k.get('t')}")
                    break
        hips = tracks.get("mixamorigHips")
        if not hips:
            problems.append(f"{p.get('role')}: no mixamorigHips track")
        else:
            ps = [k.get("p") for k in hips]
            if any(pp is None or len(pp) != 3 for pp in ps):
                problems.append(f"{p.get('role')}: Hips keys missing p")
            else:
                ys = [pp[1] for pp in ps]
                info[f"{p.get('role')}_hips_y"] = (
                    round(min(ys), 3), round(max(ys), 3))
                info[f"{p.get('role')}_hips_p0"] = ps[0]
                info[f"{p.get('role')}_hips_pN"] = ps[-1]
                # Grounding sanity: hips p_y = pelvis_y - 0.165 - 0.94.
                # A standing pelvis (~1.0 m) gives p_y ~ -0.1; a grounded
                # pin (pelvis ~0.15) gives ~ -0.95. Anything below -1.3
                # means the body is sunk under the mat; above +1.6 means
                # floating higher than any throw in this set.
                if min(ys) < -1.3:
                    problems.append(
                        f"{p.get('role')}: hips p_y min {min(ys):.3f} "
                        f"< -1.3 (sunk under mat?)")
                if max(ys) > 1.6:
                    problems.append(
                        f"{p.get('role')}: hips p_y max {max(ys):.3f} "
                        f"> 1.6 (floating?)")
    info["n_tracks"] = n_tracks
    info["roles"] = roles
    info["duration"] = d.get("duration")
    if n_tracks < 40:
        problems.append(f"only {n_tracks} tracks (<40: bone limiting?)")
    return (not problems), problems, info


if __name__ == "__main__":
    # CLI: gate-check one or more preview files.
    ok_all = True
    for path in sys.argv[1:]:
        ok, probs, info = gate_check(path)
        print(f"{'OK  ' if ok else 'FAIL'} {path} {info}")
        for pr in probs:
            print(f"      - {pr}")
        ok_all = ok_all and ok
    sys.exit(0 if ok_all else 1)
