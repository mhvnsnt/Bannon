#!/usr/bin/env python3
"""Merge a PR via the Data API (PUT /pulls/{n}/merge). Usage: merge_pr.py <repo> <pr_number> [merge_method]
Loads the PAT the same way api_push.py does. NEVER prints the token."""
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

def req(method, path, body=None):
    data = json.dumps(body).encode() if body is not None else None
    r = urllib.request.Request(API + path, data=data, method=method, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round2",
    })
    try:
        with urllib.request.urlopen(r, timeout=120) as resp:
            return resp.status, json.load(resp)
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode() or "{}")

if __name__ == "__main__":
    repo = sys.argv[1]
    n = sys.argv[2]
    method = sys.argv[3] if len(sys.argv) > 3 else "merge"
    status, p = req("GET", f"/repos/{repo}/pulls/{n}")
    print(f"PR #{n} pre-merge: state={p.get('state')} merged_at={p.get('merged_at')} mergeable={p.get('mergeable')} mstate={p.get('mergeable_state')} draft={p.get('draft')}")
    if p.get("merged_at"):
        print(f"PR #{n} ALREADY MERGED at {p['merged_at']} — not re-merging.")
        sys.exit(0)
    if p.get("state") != "open" or not p.get("mergeable") or p.get("draft"):
        print(f"PR #{n} NOT mergeable right now — aborting.")
        sys.exit(2)
    status, res = req("PUT", f"/repos/{repo}/pulls/{n}/merge", {"merge_method": method})
    print(f"merge call: HTTP {status} merged={res.get('merged')} sha={res.get('sha')} message={res.get('message')}")
    if res.get("merged"):
        print(f"PR #{n} MERGED: {res['sha']}")
    else:
        # A failed call sometimes ran anyway — re-check state before concluding.
        status2, p2 = req("GET", f"/repos/{repo}/pulls/{n}")
        if p2.get("merged_at"):
            print(f"PR #{n} actually merged despite the error (merged_at={p2['merged_at']}). Re-check head.")
            sys.exit(0)
        print(f"PR #{n} merge FAILED: {res}")
        sys.exit(3)
