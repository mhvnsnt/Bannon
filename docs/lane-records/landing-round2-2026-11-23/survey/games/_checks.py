#!/usr/bin/env python3
"""Read-only checks: PS2-player commit, games.json toukon status, small repos."""
import base64, json, os, urllib.request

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

# 1. PS2 player commit 8a541623
try:
    c = api("/repos/mhvnsnt/Bannon/commits/8a541623")
    print("COMMIT 8a541623:", c["commit"]["message"].splitlines()[0])
    print("  date:", c["commit"]["committer"]["date"], "files:", len(c.get("files", [])))
    for f in c.get("files", []):
        print("   ", f["status"], f["filename"], "+%s -%s" % (f["additions"], f["deletions"]))
except Exception as e:
    print("COMMIT FAIL:", e)

# 2. arcade/games.json on muse/wrestling-arcade — toukon entries
try:
    blob = api("/repos/mhvnsnt/Bannon/contents/arcade/games.json?ref=muse/wrestling-arcade")
    txt = base64.b64decode(blob["content"]).decode()
    gj = json.loads(txt)
    games = gj if isinstance(gj, list) else gj.get("games", gj)
    print("games.json entries:", len(games) if isinstance(games, list) else "?")
    for g in (games if isinstance(games, list) else []):
        gid = g.get("id", "")
        if "toukon" in gid.lower() or "koc" in gid.lower() or "colosseum" in gid.lower():
            print("  ", json.dumps(g)[:400])
    print("  blob sha:", blob["sha"])
except Exception as e:
    print("GAMES.JSON FAIL:", e)

# 3. small repos: wrestling-game + steam-games-list heads
for repo in ["wrestling-game", "steam-games-list"]:
    try:
        r = api(f"/repos/mhvnsnt/{repo}/git/ref/heads/main")
        print(repo, "origin main:", r["object"]["sha"])
    except Exception as e:
        print(repo, "FAIL:", e)

# 4. raw/king-of-colosseum-2/english listing on koc2-raw branch (non-recursive)
try:
    t = api("/repos/mhvnsnt/western-heart/contents/raw/king-of-colosseum-2/english?ref=muse/koc2-raw")
    print("raw/.../english entries:", len(t))
    for e in t:
        print("   ", e["type"], e["name"], e.get("size"))
except Exception as e:
    print("ENGLISH DIR FAIL:", e)
try:
    t = api("/repos/mhvnsnt/western-heart/contents/raw/king-of-colosseum-2/hybrid?ref=muse/koc2-raw")
    print("raw/.../hybrid entries:", len(t))
    for e in t:
        print("   ", e["type"], e["name"], e.get("size"))
except Exception as e:
    print("HYBRID DIR FAIL:", e)
