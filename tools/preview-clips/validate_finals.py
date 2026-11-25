#!/usr/bin/env python3
"""Validate assembled preview finals at scale.

Gates (per the task):
  - 52 bones per performer
  - quaternion norms within 1e-3 of 1
  - Hips p present
  - no NaN in any track value
  - no >5 m jump between adjacent Hips keys
Also reports Hips p_y range per performer (for the spot-check bands).

Usage: python3 validate_finals.py [--glob previews/vpw2_*.json]
       [--out logs/validate-finals-vpw2.json]
"""
import argparse
import glob
import json
import math
import os

BONES = 52
QNORM_TOL = 1e-3
MAX_JUMP = 5.0
# Bone names are SANITIZED in the assembled finals (three.js gotcha):
# "mixamorig:Hips" -> "mixamorigHips" (colon stripped). Use the
# sanitized name here.


def validate(path):
    d = json.load(open(path))
    errs = []
    stats = {}
    perfs = d.get("performers", [])
    if not perfs:
        return ["no performers"], {}
    for pi, perf in enumerate(perfs):
        tracks = perf.get("tracks", {})
        if len(tracks) != BONES:
            errs.append(f"P{pi}: {len(tracks)} bones (want {BONES})")
        worst_q = 0.0
        hips = tracks.get("mixamorigHips")
        if hips is None:
            errs.append(f"P{pi}: no Hips track")
            continue
        if not any("p" in k for k in hips):
            errs.append(f"P{pi}: Hips has no p")
        prev = None
        max_jump = 0.0
        ys = []
        for bone, keys in tracks.items():
            for k in keys:
                q = k.get("q")
                if q is not None:
                    n = math.sqrt(sum(x * x for x in q))
                    worst_q = max(worst_q, abs(n - 1))
                    if any(math.isnan(x) or math.isinf(x) for x in q):
                        errs.append(f"P{pi}/{bone}: NaN/Inf in q")
                        break
                p = k.get("p")
                if p is not None and any(
                        math.isnan(x) or math.isinf(x) for x in p):
                    errs.append(f"P{pi}/{bone}: NaN/Inf in p")
                    break
        for k in hips:
            p = k.get("p")
            if p is None:
                continue
            ys.append(p[1])
            if prev is not None:
                j = math.dist(p, prev)
                max_jump = max(max_jump, j)
            prev = p
        if worst_q > QNORM_TOL:
            errs.append(f"P{pi}: worst |q|-1 = {worst_q:.2e}")
        if max_jump > MAX_JUMP:
            errs.append(f"P{pi}: max Hips jump {max_jump:.2f} m")
        stats[f"P{pi}"] = {
            "bones": len(tracks),
            "worst_q": round(worst_q, 6),
            "max_hips_jump": round(max_jump, 3),
            "hips_py": [round(min(ys), 2), round(max(ys), 2)] if ys else None,
            "nkeys": len(hips),
        }
    return errs, stats


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--glob", default="previews/*.json")
    ap.add_argument("--out", default=None)
    args = ap.parse_args()
    files = sorted(glob.glob(args.glob))
    passed = failed = 0
    failures = {}
    worst_q = 0.0
    worst_jump = 0.0
    worst_jump_file = None
    for f in files:
        try:
            errs, stats = validate(f)
        except Exception as e:  # noqa: BLE001
            failed += 1
            failures[os.path.basename(f)] = [f"load/validate error: {e}"]
            continue
        for s in stats.values():
            worst_q = max(worst_q, s["worst_q"])
            if s["max_hips_jump"] > worst_jump:
                worst_jump = s["max_hips_jump"]
                worst_jump_file = os.path.basename(f)
        if errs:
            failed += 1
            failures[os.path.basename(f)] = errs
        else:
            passed += 1
    print(f"VALIDATED {len(files)} files: {passed} PASS, {failed} FAIL")
    print(f"worst |q|-1: {worst_q:.2e} (limit 1e-3)")
    print(f"worst Hips jump: {worst_jump:.2f} m in {worst_jump_file} "
          f"(limit 5 m)")
    if failures:
        print(f"failures ({len(failures)}):")
        for name, errs in list(failures.items())[:20]:
            print(f"  {name}: {errs}")
    if args.out:
        json.dump({"files": len(files), "passed": passed,
                   "failed": failed, "worst_q": worst_q,
                   "worst_hips_jump": worst_jump,
                   "worst_hips_jump_file": worst_jump_file,
                   "failures": failures},
                  open(args.out, "w"), indent=1)
        print(f"wrote {args.out}")
    return 0 if failed == 0 else 1


if __name__ == "__main__":
    raise SystemExit(main())
