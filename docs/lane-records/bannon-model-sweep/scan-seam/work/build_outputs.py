#!/usr/bin/env python3
"""build_outputs.py — S1 outputs: ranked_seam.json + fix batches + clean list.

Reads the merged results JSONL (all chunks), applies the fix threshold
(validated against pilot renders), and writes:
  ../ranked_seam.json          — every measured file, worst-first
  ../batches/seam_fix_bNN.csv  — sweep-owned fix batches (15-25 files)
  ../batches/seam_fix_128_bNN.csv — 128-lane-owned fix files (fix waits
                                   for that lane's report; measured here
                                   read-only, batched separately)
  ../clean_seam.csv            — measured files below threshold (no fix)
  ../eyecheck_seam.csv         — single-mesh / unposable files flagged
                                 for the eye-check pass (flips / no pose)

Fix queue = a coincident seam pair qualifies when mean_gap > 2.0 mm AND
max_gap > 5.0 mm (pilot-render validated, see REPORT.md: visible black
lines have mean 6.0-24 mm with 22-49 seam verts open; invisible
localized openings have mean 0.5-0.7 mm with 2-4 verts open. Max alone
over-flags: a 16 mm pinhole at 4 verts and 7 mm elbow nicks are
invisible at front+threeq.)
"""
import argparse
import csv
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
PARENT = os.path.dirname(HERE)

BATCH_SIZE = 20


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--results", required=True)
    ap.add_argument("--mean-threshold", type=float, default=2.0)
    ap.add_argument("--max-threshold", type=float, default=5.0)
    args = ap.parse_args()

    recs = []
    seen = set()
    for path in args.results.split(","):
        for line in open(path):
            line = line.strip()
            if not line:
                continue
            r = json.loads(line)
            if r["shipped"] in seen:
                continue
            seen.add(r["shipped"])
            recs.append(r)
    print(f"{len(recs)} unique records from {args.results}")

    def worst(r):
        w = r.get("worst_max_mm")
        return w if isinstance(w, (int, float)) else -1.0

    ranked = []
    for r in recs:
        pairs = r.get("pairs") or []
        coinc = [p for p in pairs if p.get("seam_class") == "coincident"]
        for p in coinc:
            p["qualifies"] = (p["mean_gap_mm"] > args.mean_threshold
                              and p["max_gap_mm"] > args.max_threshold)
        n_fix_pairs = sum(1 for p in coinc if p["qualifies"])
        fix = (r.get("status") == "OK" and n_fix_pairs > 0)
        # Headline pair: the worst QUALIFYING pair for fix files (the pair
        # the fix lane repairs first); the worst pair overall otherwise.
        # (A file can qualify via a high-mean pair while its max pair is a
        # localized pinhole — headlining the pinhole would mislead.)
        head_pool = ([p for p in coinc if p["qualifies"]] if fix else coinc)
        head_pool = sorted(head_pool, key=lambda p: -p["max_gap_mm"])
        head = head_pool[0] if head_pool else None
        ranked.append({
            "shipped": r["shipped"],
            "owner": r.get("owner", ""),
            "body_type": r.get("body_type"),
            "status": r.get("status"),
            "reason": r.get("reason", ""),
            "meshopt": r.get("meshopt", False),
            "worst_pair": head["pair"] if head else None,
            "worst_max_mm": (head["max_gap_mm"] if head
                             else r.get("worst_max_mm")),
            "worst_mean_mm": head["mean_gap_mm"] if head else None,
            "n_coincident_pairs": r.get("n_coincident_pairs", 0),
            "n_fix_pairs": n_fix_pairs,
            "pairs": [{k: p[k] for k in
                       ("pair", "seam_class", "bind_mean_mm", "bind_max_mm",
                        "mean_gap_mm", "p90_gap_mm", "max_gap_mm",
                        "n_over_5mm", "n_over_10mm", "region", "side",
                        "n_seam_verts", "qualifies")
                       if k in p} for p in coinc],
            "total_flips": r.get("total_flips"),
            "flips": r.get("flips"),
            "fix": fix,
        })
    ranked.sort(key=lambda x: -(x["worst_max_mm"]
                                if isinstance(x["worst_max_mm"], (int, float))
                                else -1.0))
    with open(os.path.join(PARENT, "ranked_seam.json"), "w") as f:
        json.dump({"mean_threshold_mm": args.mean_threshold,
                   "max_threshold_mm": args.max_threshold,
                   "rule": ("fix iff a coincident pair has mean_gap > "
                            "mean_threshold AND max_gap > max_threshold"),
                   "n_measured": len(ranked),
                   "n_fix": sum(1 for x in ranked if x["fix"]),
                   "files": ranked}, f, indent=1)
    print(f"ranked_seam.json: {len(ranked)} files, "
          f"{sum(1 for x in ranked if x['fix'])} need fixing")

    fixq = [x for x in ranked if x["fix"]]
    sweep_fix = [x for x in fixq if not x["owner"].startswith("128")]
    lane128_fix = [x for x in fixq if x["owner"].startswith("128")]
    bdir = os.path.join(PARENT, "batches")
    os.makedirs(bdir, exist_ok=True)
    # clear old batch files
    for fn in os.listdir(bdir):
        if fn.startswith("seam_fix_"):
            os.remove(os.path.join(bdir, fn))

    def write_batches(items, prefix):
        files = []
        for i in range(0, len(items), BATCH_SIZE):
            chunk = items[i:i + BATCH_SIZE]
            fn = f"{prefix}_b{len(files) + 1:02d}.csv"
            with open(os.path.join(bdir, fn), "w", newline="") as f:
                w = csv.writer(f)
                w.writerow(["shipped", "owner", "body_type", "worst_pair",
                            "worst_max_mm", "worst_mean_mm",
                            "n_fix_pairs", "n_coincident_pairs",
                            "total_flips"])
                for x in chunk:
                    w.writerow([x["shipped"], x["owner"], x["body_type"],
                                x["worst_pair"], x["worst_max_mm"],
                                x["worst_mean_mm"], x["n_fix_pairs"],
                                x["n_coincident_pairs"], x["total_flips"]])
            files.append(fn)
        return files

    fb = write_batches(sweep_fix, "seam_fix")
    f128 = write_batches(lane128_fix, "seam_fix_128")
    print(f"batches: sweep={fb} 128-lane={f128}")

    clean = [x for x in ranked if not x["fix"]]
    with open(os.path.join(PARENT, "clean_seam.csv"), "w", newline="") as f:
        w = csv.writer(f)
        w.writerow(["shipped", "owner", "body_type", "status",
                    "worst_max_mm", "total_flips"])
        for x in clean:
            w.writerow([x["shipped"], x["owner"], x["body_type"],
                        x["status"], x["worst_max_mm"], x["total_flips"]])
    print(f"clean_seam.csv: {len(clean)} files")

    # eye-check pass: single-mesh files (flips are the black-line cause
    # there) + unposable multi-mesh files (couldn't measure gaps) +
    # pinhole class (a coincident pair opens >10 mm max but mean < 2 mm:
    # invisible at front+threeq idle, but worth an eye-check).
    def pinhole(x):
        return any(p["max_gap_mm"] > 10.0 and not p["qualifies"]
                   for p in x["pairs"])
    eye = [x for x in ranked
           if (x["body_type"] in ("single_mbody", "single_other",
                                  "tripo_single", "multi_other")
               and x["status"] in ("OK", "NA", "UNPOSABLE"))
           or x["status"] == "UNPOSABLE"
           or (x["status"] == "OK" and not x["fix"] and pinhole(x))]
    # Priority: unmeasured (UNPOSABLE) first, then most flipped first —
    # flips are the black-line cause on single-mesh files.
    eye.sort(key=lambda x: (0 if x["status"] == "UNPOSABLE" else 1,
                            -(x["total_flips"] or 0)))
    with open(os.path.join(PARENT, "eyecheck_seam.csv"), "w", newline="") as f:
        w = csv.writer(f)
        w.writerow(["shipped", "owner", "body_type", "status", "reason",
                    "worst_max_mm", "total_flips"])
        for x in eye:
            w.writerow([x["shipped"], x["owner"], x["body_type"],
                        x["status"], x["reason"], x["worst_max_mm"],
                        x["total_flips"]])
    print(f"eyecheck_seam.csv: {len(eye)} files")


if __name__ == "__main__":
    main()
