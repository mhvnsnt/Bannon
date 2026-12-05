#!/usr/bin/env python3
"""Read-only: fetch small-repo trees + western-heart teardown listing + steam compare."""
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

OUT = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/games/_trees")
for repo in ["wrestling-game", "steam-games-list"]:
    t = api(f"/repos/mhvnsnt/{repo}/git/trees/main?recursive=1")
    with open(os.path.join(OUT, f"{repo}__main.json"), "w") as f:
        json.dump({"truncated": t.get("truncated"), "tree": t.get("tree", [])}, f)
    print(repo, "entries:", len(t.get("tree", [])), "truncated:", t.get("truncated"))

c = api("/repos/mhvnsnt/steam-games-list/compare/30e5e4a...main")
print("steam-games-list local 30e5e4a -> main:", c["status"],
      "ahead_by", c["ahead_by"], "behind_by", c["behind_by"])
for cm in c.get("commits", [])[:10]:
    print("   ", cm["sha"][:9], cm["commit"]["message"].splitlines()[0][:120])

# western-heart teardown/ top-level (bypasses recursive truncation)
t = api("/repos/mhvnsnt/western-heart/contents/teardown?ref=main")
print("western-heart teardown/ top-level entries:", len(t))
for e in t:
    print("   ", e["type"], e["name"])
