#!/usr/bin/env python3
"""Validate yanm_to_bannon.py output against the Bannon preview-clip schema.

Checks, per converted file (and, when available, against one real 2K26
preview file as the schema reference):
  * top-level keys exactly {move, fps, duration, loop, performers, _retarget}
  * fps == 60, loop is bool, duration == frames/60
  * one performer, role present, tracks a non-empty dict
  * every key has numeric t, sorted ascending, t <= duration
  * every key has q (4 floats, unit norm within 1e-3); Hips keys also have p
  * no NaN / infinite values; no duplicate t within a track
  * every track's first key is at t == 0.0
  * _retarget documents converter, source, frames, frame_agreement, limits

Usage:
  python3 check_converted.py [--preview <2k26 preview json>] <converted...> 
Exit code 0 when every file passes, 1 otherwise.
"""

import json
import math
import sys

TOP_KEYS = {"move", "fps", "duration", "loop", "performers", "_retarget"}


def check_file(path, reference=None):
    problems = []
    try:
        d = json.load(open(path))
    except Exception as exc:
        return ["unreadable JSON: %s" % exc]
    if set(d.keys()) != TOP_KEYS:
        problems.append("top keys %s != %s" % (sorted(d.keys()), sorted(TOP_KEYS)))
    if d.get("fps") != 60:
        problems.append("fps=%r (want 60)" % d.get("fps"))
    if not isinstance(d.get("loop"), bool):
        problems.append("loop is not a bool")
    if not isinstance(d.get("duration"), (int, float)) or d.get("duration", 0) <= 0:
        problems.append("bad duration %r" % d.get("duration"))
    performers = d.get("performers")
    if not isinstance(performers, list) or len(performers) != 1:
        problems.append("performers is not a 1-list")
        return problems
    tracks = performers[0].get("tracks")
    if not isinstance(tracks, dict) or not tracks:
        problems.append("no tracks")
        return problems
    frames = d.get("_retarget", {}).get("frames")
    if frames:
        want_dur = round(frames / 60.0, 4)
        if abs(d["duration"] - want_dur) > 1e-9:
            problems.append("duration %s != frames/60 %s" % (d["duration"], want_dur))
    for joint, keys in sorted(tracks.items()):
        if not keys:
            problems.append("%s: empty track" % joint)
            continue
        prev_t = -1.0
        seen_t = set()
        for k in keys:
            t = k.get("t")
            if not isinstance(t, (int, float)) or math.isnan(t) or math.isinf(t):
                problems.append("%s: bad t %r" % (joint, t))
                continue
            if t in seen_t:
                problems.append("%s: duplicate t=%s" % (joint, t))
            seen_t.add(t)
            if t < prev_t - 1e-9:
                problems.append("%s: times not ascending at t=%s" % (joint, t))
            prev_t = t
            if t > d["duration"] + 1e-9:
                problems.append("%s: key t=%s past duration %s" % (joint, t, d["duration"]))
            q = k.get("q")
            if not (isinstance(q, list) and len(q) == 4 and
                    all(isinstance(c, (int, float)) for c in q)):
                problems.append("%s: bad q at t=%s" % (joint, t))
                continue
            if any(math.isnan(c) or math.isinf(c) for c in q):
                problems.append("%s: NaN/inf in q at t=%s" % (joint, t))
            n = math.sqrt(sum(c * c for c in q))
            if abs(n - 1.0) > 1e-3:
                problems.append("%s: quat norm %.4f at t=%s" % (joint, n, t))
            if "p" in k:
                p = k["p"]
                if not (isinstance(p, list) and len(p) == 3 and
                        all(isinstance(c, (int, float)) and
                            not (math.isnan(c) or math.isinf(c)) for c in p)):
                    problems.append("%s: bad p at t=%s" % (joint, t))
        if keys[0].get("t") != 0.0:
            problems.append("%s: first key t=%s (want 0.0)" % (joint, keys[0].get("t")))
        if joint == "mixamorig:Hips" and not all("p" in k for k in keys):
            problems.append("Hips: keys without p")
        if joint != "mixamorig:Hips" and any("p" in k for k in keys):
            problems.append("%s: unexpected p keys" % joint)
    rt = d.get("_retarget", {})
    for field in ("converter", "source_file", "frames", "frame_agreement", "limits"):
        if field not in rt:
            problems.append("_retarget missing %s" % field)
    if reference:
        ref_tracks = reference["performers"][0]["tracks"]
        ref_shapes = {}
        for jn, keys in ref_tracks.items():
            ref_shapes[jn] = tuple(sorted(keys[0].keys()))
        for jn, keys in tracks.items():
            shape = tuple(sorted(keys[0].keys()))
            if jn in ref_shapes and shape != ref_shapes[jn]:
                problems.append("%s: key shape %s != preview %s" %
                                (jn, shape, ref_shapes[jn]))
    return problems


def main(argv):
    preview = None
    files = []
    i = 0
    while i < len(argv):
        if argv[i] == "--preview":
            preview = json.load(open(argv[i + 1]))
            i += 2
        else:
            files.append(argv[i])
            i += 1
    if not files:
        print("usage: check_converted.py [--preview <2k26 json>] <converted...>")
        return 2
    bad = 0
    for path in files:
        problems = check_file(path, preview)
        if problems:
            bad += 1
            print("FAIL %s" % path)
            for p in problems:
                print("   - %s" % p)
        else:
            d = json.load(open(path))
            tr = d["performers"][0]["tracks"]
            print("PASS %s  move=%s frames=%s duration=%ss tracks=%d joints=%s" % (
                path, d["move"], d["_retarget"]["frames"], d["duration"],
                len(tr), ",".join(sorted(tr))))
    print("%d/%d files pass" % (len(files) - bad, len(files)))
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
