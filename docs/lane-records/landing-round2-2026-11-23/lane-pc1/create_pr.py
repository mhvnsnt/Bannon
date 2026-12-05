#!/usr/bin/env python3
"""Create the PC-1 PR on western-heart with the initial body (Proof: commit SHA
+ plain-text URL note). Writes pr_number.txt. The final body (with the real PR
URL) is PATCHed afterwards by patch_pr.py, AFTER gate_sim.py passes on it.
Usage: create_pr.py
Uses the PAT the same way api_push.py does; never prints the token.
"""
import json, os, sys, urllib.request

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import load_token, API

REPO = "mhvnsnt/western-heart"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc1")
TOKEN = load_token()

def call(method, path, payload):
    r = urllib.request.Request(API + path, data=json.dumps(payload).encode(),
                               headers={"Authorization": f"Bearer {TOKEN}",
                                        "Accept": "application/vnd.github+json",
                                        "Content-Type": "application/json",
                                        "User-Agent": "landing-round2"},
                               method=method)
    with urllib.request.urlopen(r, timeout=60) as resp:
        return json.load(resp)

def main():
    head_sha = open(os.path.join(LANE, "head_sha.txt")).read().strip()
    initial = open(os.path.join(LANE, "pr_body_initial.md")).read()
    assert "__COMMIT_SHA__" in initial
    initial = initial.replace("__COMMIT_SHA__", head_sha)
    title = "Land preview-clips converted/ master bank (round 3, PC-1)"
    pr = call("POST", f"/repos/{REPO}/pulls",
              {"title": title, "head": "muse/land-converted-r3", "base": "main", "body": initial})
    num = pr["number"]
    url = pr["html_url"]
    print(f"PR created: #{num} {url}")
    with open(os.path.join(LANE, "pr_number.txt"), "w") as f:
        f.write(f"{num}\n{url}\n")
    print("Next: gate-sim the final body with the real URL, then patch_pr.py")

if __name__ == "__main__":
    main()
