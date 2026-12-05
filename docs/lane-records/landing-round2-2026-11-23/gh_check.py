#!/usr/bin/env python3
"""Rate-limit + repo-state checks. Loads the PAT the same way api_push.py does.
NEVER prints the token — only counts and SHAs."""
import os, sys, json, urllib.request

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
        "User-Agent": "landing-round2",
    })
    with urllib.request.urlopen(r, timeout=60) as resp:
        return json.load(resp)

if __name__ == "__main__":
    cmd = sys.argv[1] if len(sys.argv) > 1 else "rate"
    if cmd == "rate":
        d = req("/rate_limit")
        core = d["resources"]["core"]
        print(f"core remaining={core['remaining']} limit={core['limit']} reset={core['reset']}")
    elif cmd == "heads":
        for repo in ("mhvnsnt/Bannon", "mhvnsnt/western-heart"):
            for branch in ("main", "muse/web-upgrade", "muse/wrestling-arcade"):
                try:
                    d = req(f"/repos/{repo}/branches/{branch}")
                    print(f"{repo}@{branch} {d['commit']['sha'][:10]}")
                except Exception as e:
                    print(f"{repo}@{branch} ERROR {e}")
    elif cmd == "prs":
        # open PRs on Bannon, all bases
        d = req("/repos/mhvnsnt/Bannon/pulls?state=open&per_page=100")
        for p in d:
            print(f"#{p['number']} {p['base']['ref']} <- {p['head']['ref']} mergeable={p.get('mergeable')} draft={p['draft']} | {p['title'][:80]}")
        print(f"total open (page 1): {len(d)}")
