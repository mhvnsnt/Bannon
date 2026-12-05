#!/usr/bin/env python3
"""Survey lane 3: read-only GitHub tree fetch for Bannon + western-heart."""
import json, os, sys, urllib.request

API = "https://api.github.com"

def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    key = "GITHUB_" + "PERSONAL_ACCESS_" + "TOKEN"
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith(key + "="):
                val = line.split("=", 1)[1].strip().strip('"').strip("'")
                if val:
                    return val
    raise SystemExit("token not found")

TOKEN = load_token()

def api(path):
    req = urllib.request.Request(API + path, headers={
        "Authorization": "Bearer " + TOKEN,
        "Accept": "application/vnd.github+json",
        "User-Agent": "survey-lane3-readonly",
    })
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

OUT = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/games/_trees")
os.makedirs(OUT, exist_ok=True)

jobs = [
    ("mhvnsnt", "Bannon", "main"),
    ("mhvnsnt", "Bannon", "muse/web-upgrade"),
    ("mhvnsnt", "Bannon", "muse/wrestling-arcade"),
    ("mhvnsnt", "western-heart", "main"),
    ("mhvnsnt", "western-heart", "muse/koc2-raw"),
]
for owner, repo, branch in jobs:
    try:
        ref = api(f"/repos/{owner}/{repo}/git/ref/heads/{branch}")
        sha = ref["object"]["sha"]
        tree = api(f"/repos/{owner}/{repo}/git/trees/{sha}?recursive=1")
        name = f"{repo}__{branch.replace('/', '_')}.json"
        with open(os.path.join(OUT, name), "w") as f:
            json.dump({"head": sha, "truncated": tree.get("truncated"),
                       "tree": tree.get("tree", [])}, f)
        print(f"{repo}@{branch} head={sha[:12]} truncated={tree.get('truncated')} entries={len(tree.get('tree', []))}")
    except Exception as e:
        print(f"FAIL {repo}@{branch}: {e}", file=sys.stderr)

# PR #1814 on western-heart
try:
    pr = api("/repos/mhvnsnt/western-heart/pulls/1814")
    print("PR1814 state=%s mergeable=%s head=%s base=%s title=%r" % (
        pr["state"], pr.get("mergeable"), pr["head"]["sha"][:12],
        pr["base"]["ref"], pr["title"]))
    print("PR1814 files:")
    files = api("/repos/mhvnsnt/western-heart/pulls/1814/files?per_page=100")
    for fl in files:
        print("  ", fl["status"], fl["filename"], fl.get("additions"), fl.get("deletions"))
except Exception as e:
    print(f"PR1814 FAIL: {e}", file=sys.stderr)
