#!/usr/bin/env python3
"""Build Blender export job files from converted KoC2 clips.

Input: converted/koc2/<move_id>__full__P1.json (+ __P2.json for pairs).
Output: jobs-koc2-batch<N>.json (100 jobs each) + jobs-koc2-all.json.
Job move_id = the move's own library id (same-game move).

Usage: python3 build_koc2_jobs.py [--batch-size 100]
"""
import argparse
import glob
import json
import os

W = os.path.dirname(os.path.abspath(__file__))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--batch-size", type=int, default=100)
    args = ap.parse_args()
    moves = {}
    for f in glob.glob(os.path.join(W, "converted", "koc2", "*.json")):
        base = os.path.basename(f)[:-5]
        if base.endswith("__full__P1"):
            moves.setdefault(base[:-10], {})["p1"] = f
        elif base.endswith("__full__P2"):
            moves.setdefault(base[:-10], {})["p2"] = f
    jobs = []
    for mid in sorted(moves):
        e = moves[mid]
        if "p1" not in e:
            print(f"WARN: {mid} has P2 but no P1 — skipping")
            continue
        jobs.append({"move_id": mid, "p1": e["p1"],
                     "p2": e.get("p2")})
    print(f"KoC2 jobs: {len(jobs)} (pairs "
          f"{sum(1 for j in jobs if j['p2'])}, solos "
          f"{sum(1 for j in jobs if not j['p2'])})")
    b = args.batch_size
    for i in range(0, len(jobs), b):
        chunk = jobs[i:i + b]
        n = i // b + 1
        p = os.path.join(W, f"jobs-koc2-batch{n}.json")
        json.dump({"jobs": chunk}, open(p, "w"), indent=1)
        print(f"  batch {n}: {len(chunk)} jobs -> {p}")
    json.dump({"jobs": jobs},
              open(os.path.join(W, "jobs-koc2-all.json"), "w"), indent=1)


if __name__ == "__main__":
    main()
