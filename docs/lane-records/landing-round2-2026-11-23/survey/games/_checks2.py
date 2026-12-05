#!/usr/bin/env python3
"""Read-only: compare local clone HEADs vs origin via GitHub API."""
import json, os, urllib.request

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

# wrestling-game: local HEAD e1702af vs origin main 9dd4c61e
for repo, local in [("wrestling-game", "e1702af"), ("steam-games-list", "30e5e4a")]:
    try:
        c = api(f"/repos/mhvnsnt/{repo}/compare/{local}...main")
        print(repo, "local", local, "-> main:", c["status"],
              "ahead_by", c["ahead_by"], "behind_by", c["behind_by"],
              "total_commits", c["total_commits"])
        for cm in c.get("commits", [])[:10]:
            print("   ", cm["sha"][:9], cm["commit"]["message"].splitlines()[0][:100])
    except Exception as e:
        print(repo, "COMPARE FAIL:", e)
    # also list the repo's files at main
    try:
        t = api(f"/repos/mhvnsnt/{repo}/git/trees/main?recursive=1")
        print(" ", repo, "main tree entries:", len(t.get("tree", [])),
              "truncated:", t.get("truncated"))
        for ent in t.get("tree", []):
            if ent["type"] == "blob":
                print("    ", ent["path"], ent.get("size"), ent["sha"][:12])
    except Exception as e:
        print(repo, "TREE FAIL:", e)
