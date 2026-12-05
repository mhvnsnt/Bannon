#!/usr/bin/env python3
"""Create the PC-3 PR on western-heart, then PATCH the body with the real PR URL.
Usage: create_pr.py
  - reads head SHA from head_sha.txt (written by verify_branch.py)
  - creates the PR with pr_body_initial.md (Proof: commit SHA + plain-text URL note)
  - PATCHes the body with pr_body_final.md (Proof: commit SHA + real PR URL)
  - writes pr_number.txt
Uses the PAT the same way api_push.py does; never prints the token.
"""
import json, os, sys, urllib.request

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import load_token, API

REPO = "mhvnsnt/western-heart"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc3")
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
    title = "Land Urban Reign preview-clips work product (round 3, PC-3)"
    pr = call("POST", f"/repos/{REPO}/pulls",
              {"title": title, "head": "muse/land-urban-reign-r3", "base": "main", "body": initial})
    num = pr["number"]
    url = pr["html_url"]
    print(f"PR created: #{num} {url}")
    with open(os.path.join(LANE, "pr_number.txt"), "w") as f:
        f.write(f"{num}\n{url}\n")
    final = open(os.path.join(LANE, "pr_body_final.md")).read()
    assert "__COMMIT_SHA__" in final and "__PR_URL__" in final
    final = final.replace("__COMMIT_SHA__", head_sha).replace("__PR_URL__", url)
    call("PATCH", f"/repos/{REPO}/pulls/{num}", {"body": final})
    print(f"PR body PATCHed with real URL (gate re-runs on 'edited')")
    with open(os.path.join(LANE, "pr_body_live.md"), "w") as f:
        f.write(final)

if __name__ == "__main__":
    main()
