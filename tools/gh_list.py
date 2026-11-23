#!/usr/bin/env python3
"""List a GitHub repo path via the contents API. Usage: gh_list.py <repo> <path>"""
import json, os, re, sys, urllib.request

def token():
    p = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    for line in open(p):
        m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(\S+)", line.strip())
        if m:
            return m.group(1).strip('"').strip("'")
    raise SystemExit("token not found")

def main():
    repo, path = sys.argv[1], sys.argv[2]
    url = f"https://api.github.com/repos/mhvnsnt/{repo}/contents/{path}?per_page=100"
    req = urllib.request.Request(url, headers={
        "Authorization": f"Bearer {token()}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "muse-coordinator",
    })
    with urllib.request.urlopen(req, timeout=60) as r:
        d = json.load(r)
    if isinstance(d, dict):
        print("ERROR:", d.get("message"))
        return
    print(f"--- {repo}/{path}: {len(d)} entries ---")
    for e in d:
        print(f"{e['type']:4} {e.get('size', 0):>10}  {e['name']}")

main()
