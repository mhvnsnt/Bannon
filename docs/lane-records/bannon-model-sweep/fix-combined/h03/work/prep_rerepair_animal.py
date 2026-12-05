#!/usr/bin/env python3
"""prep_rerepair_animal.py — stage the Animal re-repair (C-S3).

Shipwright lesson: the first repair (near-miss sub00<>sub02 only) pulled
two adjacent coincident pairs apart:
  sub01<>sub02 0.58/5.97 -> 1.31/10.07
  sub00<>sub01 0.35/3.71 -> 0.69/7.41
Re-repair from pristine bytes with all three pairs together.

This script:
  1. adds the two worsened pairs to the targets supplement lists
     (both Animal files — same body, same regression expected)
  2. resets both results records to BEFORE_DONE (keeps scan_before,
     drops scan_after/gate_after/repair_log) so run_batch_h03.py
     --mode repair picks them up
Then run:
  python3 run_batch_h03.py --mode repair --only <both animal slugs>
"""
import json
import os

WORK = os.path.dirname(os.path.abspath(__file__))
TARGETS = os.path.join(WORK, "targets_h03.json")
RESULTS = os.path.join(WORK, "results.jsonl")

ANIMALS = [
    "assets/models/2k19/the_animal/the_animal_nwa.glb",
    "assets/models/2k19/the_animal/the_animal_nwa_entrance.glb",
]
ADD = ["sub01_yCS_skin <> sub02_yCS_skin|regression",
       "sub00_yCS_skin <> sub01_yCS_skin|regression"]


def main():
    targets = json.load(open(TARGETS))
    for shipped in ANIMALS:
        supp = targets[shipped].setdefault("supplement", [])
        for a in ADD:
            if a not in supp:
                supp.append(a)
        print(shipped, "supplement now:", supp)
    json.dump(targets, open(TARGETS, "w"), indent=1)

    recs = {}
    for l in open(RESULTS):
        r = json.loads(l)
        recs[r["shipped"]] = r
    for shipped in ANIMALS:
        r = recs[shipped]
        assert r.get("scan_before"), f"no scan_before for {shipped}"
        for k in ("scan_after", "gate_after", "repair_log", "repair_dry",
                  "pairs_still_qualifying", "pairs_worsened",
                  "pairs_newly_qualifying", "flips_after", "fixed_local"):
            r.pop(k, None)
        r["status"] = "BEFORE_DONE"
        r["rerepair_note"] = ("first repair regressed sub01<>sub02 and "
                              "sub00<>sub01; re-repairing from pristine "
                              "with all 3 pairs together")
        print(shipped, "-> BEFORE_DONE, staged for repair mode")
    with open(RESULTS, "w") as f:
        for shipped in sorted(recs):
            f.write(json.dumps(recs[shipped]) + "\n")
    print("DONE")


if __name__ == "__main__":
    main()
