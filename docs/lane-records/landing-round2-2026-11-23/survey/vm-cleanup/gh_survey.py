#!/usr/bin/env python3
"""S5 read-only GitHub checks. Token loaded like api_push.py; never printed."""
import os, sys, json, urllib.request, urllib.error

def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")

TOKEN = load_token()
API = "https://api.github.com"

def req(path):
    r = urllib.request.Request(API + path, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round2-s5",
    })
    try:
        with urllib.request.urlopen(r, timeout=120) as resp:
            return json.load(resp)
    except urllib.error.HTTPError as e:
        return {"_error": e.code, "_body": e.read()[:300].decode("utf-8", "replace")}

if __name__ == "__main__":
    print("RATE:", req("/rate_limit")["resources"]["core"])
    # wrestling-arcade head + recursive tree
    b = req("/repos/mhvnsnt/Bannon/branches/muse/wrestling-arcade")
    print("WA HEAD:", b.get("commit", {}).get("sha"))
    tree = req("/repos/mhvnsnt/Bannon/git/trees/muse/wrestling-arcade?recursive=1")
    print("WA TREE truncated:", tree.get("truncated"), "entries:", len(tree.get("tree", [])))
    with open(os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/vm-cleanup/tree-wrestling-arcade.json"), "w") as f:
        json.dump(tree, f)
    # main head + alt-sources dir listing
    m = req("/repos/mhvnsnt/Bannon/branches/main")
    print("MAIN HEAD:", m.get("commit", {}).get("sha"))
    alt = req("/repos/mhvnsnt/Bannon/contents/alt-sources?ref=main")
    if isinstance(alt, list):
        print("ALT-SOURCES on main:", [(e["name"], e["type"]) for e in alt])
    else:
        print("ALT-SOURCES on main:", alt)
    # PR 399 files
    pr = req("/repos/mhvnsnt/Bannon/pulls/399/files?per_page=100")
    if isinstance(pr, list):
        print("PR399 files:", len(pr))
        for f in pr:
            print("  ", f["filename"], f["additions"], f["status"])
    else:
        print("PR399:", pr)
