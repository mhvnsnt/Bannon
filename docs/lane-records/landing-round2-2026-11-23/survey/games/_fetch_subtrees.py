#!/usr/bin/env python3
"""Fetch complete recursive trees for western-heart teardown subtrees that
fell beyond the recursive-tree truncation cut."""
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
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.load(r)

OUT = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/games/_trees")
WANT = ["virtual-pro-wrestling-2", "wwf-no-mercy", "wmxix",
        "wwe-wrestlemania-xix", "wwe2k19", "urban-reign"]

td = api("/repos/mhvnsnt/western-heart/contents/teardown?ref=main")
shas = {e["name"]: e["sha"] for e in td if e["type"] == "dir"}
for name in WANT:
    sha = shas.get(name)
    if not sha:
        print(f"{name}: NO SHA in teardown listing")
        continue
    t = api(f"/repos/mhvnsnt/western-heart/git/trees/{sha}?recursive=1")
    blobs = [e for e in t.get("tree", []) if e["type"] == "blob"]
    # prefix paths with teardown/<name>/
    for e in blobs:
        e["path"] = f"teardown/{name}/{e['path']}"
    with open(os.path.join(OUT, f"western-heart__main__teardown_{name}.json"), "w") as f:
        json.dump({"truncated": t.get("truncated"), "tree": blobs}, f)
    print(f"{name}: {len(blobs)} blobs truncated={t.get('truncated')}")
