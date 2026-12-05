#!/usr/bin/env python3
"""check_regressions.py — F-S2 steer: all-pairs regression check for
files fixed BEFORE the patched fix_one.py existed (no full before/after
scan tables in their records).

For each shipped path: re-fetch pristine bytes (SHA-verified), run the
full seam scan on pristine AND on fixed/<slug>.glb, compare EVERY pair
present in both scans, and flag any pair whose mean rose >0.1mm or max
rose >0.5mm. Seam-like pairs (coincident, or bind < 1.5mm) are
ACTIONABLE (shipwright class — would need a re-repair with the pair
included); contact/layered shifts are reported but not actionable
(they separate normally under pose; welding them would be wrong).

Work GLBs are deleted after each file (disk is full).

Usage: check_regressions.py <shipped> [<shipped> ...]
Output: JSON summary to stdout + check_regressions.json in the f03 dir.
"""
import json
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
F03 = os.path.dirname(HERE)
GH = os.path.expanduser("~/workspace/bannon-merge-coordinator/gh.sh")
SCAN = os.path.expanduser("~/workspace/bannon-model-sweep/scan-seam/work/scan_seam.py")
REPO = "mhvnsnt/Bannon"
RESULTS = os.path.join(F03, "results.jsonl")


def slug(shipped):
    n = shipped
    for prefix in ("assets/models/", "assets/characters/"):
        if n.startswith(prefix):
            n = n[len(prefix):]
            break
    return n.replace("/", "__").replace(".glb", "")


def run(cmd, **kw):
    return subprocess.run(cmd, capture_output=True, text=True, **kw)


def scan(glb, shipped):
    p = run(["python3", SCAN, glb, "--shipped", shipped], timeout=600)
    if p.returncode != 0:
        raise RuntimeError(f"scan failed: {p.stderr[-400:]}")
    return json.loads(p.stdout)


def full(scan_rec):
    return {g["pair"]: {
        "mean": g["mean_gap_mm"], "max": g["max_gap_mm"],
        "seam_class": g.get("seam_class"),
        "bind_mean": g.get("bind_mean_mm"),
        "n_seam": g.get("n_seam_verts")}
        for g in scan_rec.get("pairs", [])}


def main():
    recs = {}
    for line in open(RESULTS):
        r = json.loads(line)
        recs[r["shipped"]] = r
    out = {}
    for shipped in sys.argv[1:]:
        s = slug(shipped)
        print(f"=== {shipped} ===", flush=True)
        fixed = os.path.join(F03, "fixed", s + ".glb")
        assert os.path.exists(fixed), f"no fixed GLB for {s}"
        exp = recs[shipped]["expected_sha"]
        tmp = os.path.join(HERE, f"regcheck_{s}.glb")
        try:
            with open(tmp, "wb") as f:
                p2 = subprocess.run(
                    [GH, "api", "-H", "Accept: application/vnd.github.raw",
                     f"repos/{REPO}/contents/{shipped}?ref=main"],
                    stdout=f, stderr=subprocess.PIPE, timeout=600)
            assert p2.returncode == 0, "fetch failed"
            h = run(["git", "hash-object", tmp]).stdout.strip()
            assert h == exp, f"SHA mismatch {h} != {exp}"
            before = full(scan(tmp, shipped))
            after = full(scan(fixed, shipped))
            regressed, actionable = [], []
            for name, b in before.items():
                a = after.get(name)
                if a is None:
                    continue
                if (a["mean"] > b["mean"] + 0.1
                        or a["max"] > b["max"] + 0.5):
                    entry = {"pair": name,
                             "before_mean": b["mean"],
                             "after_mean": a["mean"],
                             "before_max": b["max"],
                             "after_max": a["max"],
                             "seam_class": b.get("seam_class"),
                             "bind_mean": b.get("bind_mean")}
                    regressed.append(entry)
                    seam_like = (b.get("seam_class") == "coincident"
                                 or (b.get("bind_mean") is not None
                                     and b["bind_mean"] < 1.5))
                    if seam_like:
                        actionable.append(entry)
            out[shipped] = {"regressed": regressed,
                            "actionable": actionable,
                            "n_pairs_before": len(before),
                            "n_pairs_after": len(after)}
            print(f"  pairs {len(before)}->{len(after)}, "
                  f"regressed {len(regressed)}, "
                  f"actionable {len(actionable)}", flush=True)
            for e in regressed:
                print(f"    {e['pair']}: {e['before_mean']}/"
                      f"{e['before_max']} -> {e['after_mean']}/"
                      f"{e['after_max']} ({e['seam_class']})", flush=True)
        finally:
            if os.path.exists(tmp):
                os.remove(tmp)
    with open(os.path.join(F03, "check_regressions.json"), "w") as f:
        json.dump(out, f, indent=1)
    print("wrote check_regressions.json")
    return 0


if __name__ == "__main__":
    sys.exit(main())
