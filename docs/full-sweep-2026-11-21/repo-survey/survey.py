#!/usr/bin/env python3
"""Survey detail-set repos: recent commits + open PRs, in parallel."""
import json, subprocess, sys, os
from concurrent.futures import ThreadPoolExecutor

GH = "/opt/hatch/bin/github"
OUT = os.path.expanduser("~/workspace/google-pro-max/repo-survey/data")
os.makedirs(OUT, exist_ok=True)

repos = json.load(open(os.path.expanduser("~/workspace/google-pro-max/repo-survey/repos.json")))

EXCLUDE_PREFIX = ("cn-gigaleak-", "teardown-", "brutalfistgrokversion")
EXCLUDE_EXACT = {
 "brutalfist11","scarlett-work-archive","madelyn-work-archive","genex-archive",
 "ts-spaces-archive","toon-mash-studio-archive","concrete-dragon-launch-archive",
 "animation-techniques-archive","3d-toolkit-archive","steal-like-artist-archive",
 "box-storage","box-orphans","clouddog-storage","chimera-roms","chimera-rom-nomercy",
 "pokebw2-private-reference","Mochiichao-Diamond-Version-2d--mirror","disney-tva-bbb-pulls",
 "AshLane-prototype","dream-girl-disapproved-art","agent-memory","Moneymachine-private",
 "M-OS-Daywalker-private","Tekken3Recompiled-private","vendor-tools","torbox-range-runner",
 "google-drive-repo","drive-storage","wizard-gang-storage","mochiichao-staging-vault",
 "cn-gigaleak-chowder",
}
detail = [r["name"] for r in repos
          if not r["name"].startswith(EXCLUDE_PREFIX) and r["name"] not in EXCLUDE_EXACT]
print("detail repos:", len(detail), flush=True)

def call(tool, args, fname):
    p = os.path.join(OUT, fname)
    if os.path.exists(p) and os.path.getsize(p) > 50:
        return fname, "cached"
    try:
        r = subprocess.run([GH, "call-read-tool", "--name", tool,
                            "--arguments-json", json.dumps(args)],
                           capture_output=True, text=True, timeout=120)
        open(p, "w").write(r.stdout or r.stderr)
        return fname, "ok" if r.returncode == 0 else f"exit{r.returncode}"
    except Exception as e:
        return fname, f"err {e}"

jobs = []
for name in detail:
    jobs.append(("list_commits",
                 {"owner": "mhvnsnt", "repo": name, "perPage": 5,
                  "fields": ["sha", "commit", "author"]},
                 f"{name}__commits.json"))
    jobs.append(("list_pull_requests",
                 {"owner": "mhvnsnt", "repo": name, "state": "open", "perPage": 30,
                  "fields": ["number", "title", "created_at", "updated_at", "head", "base", "draft"]},
                 f"{name}__prs.json"))

# READMEs for repos with no description in the detail set
nodesc = [r["name"] for r in repos
          if r["name"] in detail and not (r.get("description") or "").strip()]
for name in nodesc:
    jobs.append(("get_file_contents",
                 {"owner": "mhvnsnt", "repo": name, "path": "README.md"},
                 f"{name}__readme.json"))

print("jobs:", len(jobs), flush=True)
with ThreadPoolExecutor(max_workers=8) as ex:
    for fname, st in ex.map(lambda j: call(*j), jobs):
        if st != "ok":
            print(fname, st, flush=True)
print("DONE", flush=True)
