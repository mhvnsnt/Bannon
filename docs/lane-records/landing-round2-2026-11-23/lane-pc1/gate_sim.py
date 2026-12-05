#!/usr/bin/env python3
"""Simulate the WH instruction gate locally on a PR body file, using the repo's
own gate script (lane-games/instruction_gate.py) with a PAT-backed resolver.
Usage: gate_sim.py <body_file>
Exits non-zero if the gate would fail.
"""
import os, sys, urllib.request, json
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-games"))
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from instruction_gate import check
from gh_check import load_token, API

REPO = "mhvnsnt/western-heart"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc1")
TOKEN = load_token()

def resolve(kind, ref):
    if kind == "commit":
        urls = [f"/repos/{REPO}/commits/{ref}"]
    else:
        urls = [f"/repos/{REPO}/git/ref/tags/{ref}", f"/repos/{REPO}/releases/tags/{ref}",
                f"/repos/{REPO}/branches/{ref}"]
    for u in urls:
        r = urllib.request.Request(API + u, headers={"Authorization": f"Bearer {TOKEN}",
                                                     "Accept": "application/vnd.github+json",
                                                     "User-Agent": "landing-round2"})
        try:
            with urllib.request.urlopen(r, timeout=30) as resp:
                if resp.status == 200:
                    return True
        except Exception:
            continue
    return False

def main():
    body = open(sys.argv[1]).read()
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, "pc1.tsv"))]
    changed = [d for _, d, _ in rows]
    errs = check(body, changed, ".", [], "mhvnsnt", resolve)
    if errs:
        print("GATE SIMULATION: FAIL")
        for e in errs:
            print(f"  - {e}")
        sys.exit(1)
    print("GATE SIMULATION: PASS")

if __name__ == "__main__":
    main()
