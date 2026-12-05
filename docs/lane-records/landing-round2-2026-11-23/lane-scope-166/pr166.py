#!/usr/bin/env python3
"""Read-only PR #166 scoping. Loads PAT like gh_check.py; never prints token."""
import os, sys, json, urllib.request, urllib.error, time

def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("PAT not found")

TOKEN = load_token()
API = "https://api.github.com"
REPO = "mhvnsnt/Bannon"
CALLS = [0]

def req(path, accept=None):
    CALLS[0] += 1
    h = {"Authorization": f"Bearer {TOKEN}", "Accept": accept or "application/vnd.github+json",
         "User-Agent": "scope-166"}
    r = urllib.request.Request(API + path, headers=h)
    try:
        with urllib.request.urlopen(r, timeout=120) as resp:
            return resp.status, resp.headers, json.load(resp)
    except urllib.error.HTTPError as e:
        body = e.read().decode(errors="replace")[:500]
        raise SystemExit(f"HTTP {e.code} on {path}: {body}")

def get(path):
    return req(path)[2]

if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "pr":
        p = get(f"/repos/{REPO}/pulls/166")
        out = {
            "number": p["number"], "state": p["state"], "draft": p["draft"],
            "title": p["title"], "user": p["user"]["login"],
            "created_at": p["created_at"], "updated_at": p["updated_at"],
            "head_ref": p["head"]["ref"], "head_sha": p["head"]["sha"],
            "base_ref": p["base"]["ref"], "base_sha": p["base"]["sha"],
            "mergeable": p.get("mergeable"), "mergeable_state": p.get("mergeable_state"),
            "merged": p["merged"], "merge_commit_sha": p.get("merge_commit_sha"),
            "commits": p["commits"], "additions": p["additions"],
            "deletions": p["deletions"], "changed_files": p["changed_files"],
            "body": p.get("body") or "",
            "labels": [l["name"] for l in p.get("labels", [])],
        }
        print(json.dumps(out, indent=2))
        with open("pr166-state.json", "w") as f:
            json.dump(out, f, indent=2)
    elif cmd == "rate":
        d = get("/rate_limit")["resources"]["core"]
        print(f"core remaining={d['remaining']} limit={d['limit']} reset={d['reset']}")
