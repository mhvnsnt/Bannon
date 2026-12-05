#!/usr/bin/env python3
"""READ-ONLY: fetch current heads + moveset-creator recursive subtree trees
for Bannon main / muse/web-upgrade / muse/wrestling-arcade.
Saves to _trees/. Token loaded like api_push.py; never printed."""
import json, os, sys, urllib.request

API = "https://api.github.com"
REPO = "mhvnsnt/Bannon"
HERE = os.path.dirname(os.path.abspath(__file__))

def load_token():
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                v = line.split("=", 1)[1].strip().strip('"').strip("'")
                if v:
                    return v
    raise SystemExit("TOKEN MISSING")

TOKEN = load_token()
CALLS = [0]

def api(path):
    CALLS[0] += 1
    req = urllib.request.Request(API + path, headers={
        "Authorization": "Bearer " + TOKEN,
        "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round3-images-survey",
    })
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.load(r)

def subtree_tree(branch, subpath):
    """Root tree via branch ref, then the named subtree recursively."""
    root = api(f"/repos/{REPO}/git/trees/{branch}")  # branch as tree-ish
    entry = next((e for e in root["tree"] if e["path"] == subpath and e["type"] == "tree"), None)
    if entry is None:
        return None, root.get("truncated")
    t = api(f"/repos/{REPO}/git/trees/{entry['sha']}?recursive=1")
    return t, root.get("truncated")

def main():
    heads = {}
    for branch in ("main", "muse/web-upgrade", "muse/wrestling-arcade"):
        d = api(f"/repos/{REPO}/branches/{branch}")
        heads[branch] = d["commit"]["sha"]
        print(f"head {branch} {d['commit']['sha']}")
    for branch, tag in (("muse/wrestling-arcade", "arcade"),
                        ("muse/web-upgrade", "webup"),
                        ("main", "main")):
        t, rtrunc = subtree_tree(branch, "moveset-creator")
        if t is None:
            print(f"{tag}: moveset-creator ABSENT (root truncated={rtrunc})")
            continue
        fn = os.path.join(HERE, "_trees", f"tree_mc_{tag}_{heads[branch][:10]}.json")
        json.dump({"head": heads[branch], "branch": branch, "tree": t["tree"],
                   "truncated": t.get("truncated")}, open(fn, "w"))
        nblob = sum(1 for e in t["tree"] if e["type"] == "blob")
        print(f"{tag}: {len(t['tree'])} entries, {nblob} blobs, truncated={t.get('truncated')} -> {fn}")
    print(f"API calls used: {CALLS[0]}")

if __name__ == "__main__":
    main()
