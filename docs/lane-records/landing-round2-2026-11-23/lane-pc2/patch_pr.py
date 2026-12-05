#!/usr/bin/env python3
"""PATCH the PC-2 PR body with the final version (Proof: commit SHA + real PR URL).
Run AFTER gate_sim.py passes on the substituted final body.
Usage: patch_pr.py
Reads pr_number.txt + head_sha.txt; writes pr_body_live.md.
Uses the PAT the same way api_push.py does; never prints the token.
"""
import json, os, sys, urllib.request

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import load_token, API

REPO = "mhvnsnt/western-heart"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc2")
TOKEN = load_token()

def main():
    head_sha = open(os.path.join(LANE, "head_sha.txt")).read().strip()
    num, url = open(os.path.join(LANE, "pr_number.txt")).read().split()
    final = open(os.path.join(LANE, "pr_body_final.md")).read()
    assert "__COMMIT_SHA__" in final and "__PR_URL__" in final
    final = final.replace("__COMMIT_SHA__", head_sha).replace("__PR_URL__", url)
    r = urllib.request.Request(API + f"/repos/{REPO}/pulls/{num}",
                               data=json.dumps({"body": final}).encode(),
                               headers={"Authorization": f"Bearer {TOKEN}",
                                        "Accept": "application/vnd.github+json",
                                        "Content-Type": "application/json",
                                        "User-Agent": "landing-round2"},
                               method="PATCH")
    with urllib.request.urlopen(r, timeout=60) as resp:
        json.load(resp)
    print(f"PR #{num} body PATCHed with real URL (gate re-runs on 'edited')")
    with open(os.path.join(LANE, "pr_body_live.md"), "w") as f:
        f.write(final)

if __name__ == "__main__":
    main()
