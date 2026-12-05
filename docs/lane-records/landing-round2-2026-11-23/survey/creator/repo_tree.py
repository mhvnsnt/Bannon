#!/usr/bin/env python3
"""READ-ONLY GitHub Data API survey helper for landing round 2, creator lane.
Fetches repo trees (no writes). Token from ~/workspace/mpersona-scaffold/.env.
Never prints the token."""
import json, os, sys, urllib.request

API = "https://api.github.com"
REPO = "mhvnsnt/Bannon"

def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                val = line.split("=", 1)[1].strip().strip('"').strip("'")
                if val:
                    return val
    raise SystemExit("TOKEN MISSING")

TOKEN = load_token()

def api(path):
    req = urllib.request.Request(API + path, headers={
        "Authorization": "Bearer " + TOKEN,
        "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round2-survey",
    })
    with urllib.request.urlopen(req) as r:
        return json.load(r)

def get_branch_sha(branch):
    return api(f"/repos/{REPO}/branches/{branch}")["commit"]["sha"]

def get_tree(sha, recursive=False):
    q = "?recursive=1" if recursive else ""
    return api(f"/repos/{REPO}/git/trees/{sha}{q}")

def contents(path, ref):
    return api(f"/repos/{REPO}/contents/{path}?ref={ref}")

if __name__ == "__main__":
    branch = sys.argv[1] if len(sys.argv) > 1 else "muse/wrestling-arcade"
    sha = get_branch_sha(branch)
    print("branch", branch, "head", sha)
    commit = api(f"/repos/{REPO}/git/commits/{sha}")
    root = get_tree(commit["tree"]["sha"])
    print("root truncated:", root.get("truncated"))
    for e in root["tree"]:
        print(e["type"], e["path"])
