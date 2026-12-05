#!/usr/bin/env python3
"""Create the fight/move final lane PR (Bannon, base muse/web-upgrade).
Usage: create_pr.py A | B2
Reads head_sha_<phase>.txt + pr_body_<phase>.md, substitutes __HEAD_SHA__,
creates the PR, writes pr_number_<phase>.txt. On a 502/5xx, checks whether
the PR was created anyway (head query) before failing — never create a dupe.
"""
import json, os, sys, urllib.error, urllib.request

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import load_token, API, req

REPO = "mhvnsnt/Bannon"
BASE = "muse/web-upgrade"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-fightmove-final")
TOKEN = load_token()

PHASES = {
    "A": dict(branch="muse/land-conversion-7458-r3",
              title="Land converted 2K26 AnimIT clips — Lane A (7,458 clips, round 3)"),
    "B2": dict(branch="muse/land-retarget-batch-r3",
               title="Land retargeted 2K26 AnimIT batch — B2 (232 clips + 89 pairs + Mixamo, round 3)"),
}

def call(method, path, payload):
    r = urllib.request.Request(API + path, data=json.dumps(payload).encode(),
                               headers={"Authorization": f"Bearer {TOKEN}",
                                        "Accept": "application/vnd.github+json",
                                        "Content-Type": "application/json",
                                        "User-Agent": "landing-round2"},
                               method=method)
    with urllib.request.urlopen(r, timeout=60) as resp:
        return json.load(resp)

def find_pr_for_head(branch):
    prs = req(f"/repos/{REPO}/pulls?state=open&head=mhvnsnt:{branch}")
    return prs[0] if prs else None

def main():
    phase = sys.argv[1]
    cfg = PHASES[phase]
    existing = find_pr_for_head(cfg["branch"])
    if existing:
        print(f"PR already exists for {cfg['branch']}: #{existing['number']} {existing['html_url']}")
        with open(os.path.join(LANE, f"pr_number_{phase}.txt"), "w") as f:
            f.write(f"{existing['number']}\n{existing['html_url']}\n")
        return
    head_sha = open(os.path.join(LANE, f"head_sha_{phase}.txt")).read().strip()
    body = open(os.path.join(LANE, f"pr_body_{phase}.md")).read()
    assert "__HEAD_SHA__" in body
    body = body.replace("__HEAD_SHA__", head_sha)
    try:
        pr = call("POST", f"/repos/{REPO}/pulls",
                  {"title": cfg["title"], "head": cfg["branch"], "base": BASE, "body": body})
    except urllib.error.HTTPError as e:
        print(f"PR create HTTP {e.code} — checking whether it went through anyway...")
        found = find_pr_for_head(cfg["branch"])
        if found:
            print(f"PR HAD been created: #{found['number']} {found['html_url']}")
            pr = found
        else:
            raise
    num, url = pr["number"], pr["html_url"]
    print(f"PR created: #{num} {url}")
    with open(os.path.join(LANE, f"pr_number_{phase}.txt"), "w") as f:
        f.write(f"{num}\n{url}\n")

if __name__ == "__main__":
    main()
