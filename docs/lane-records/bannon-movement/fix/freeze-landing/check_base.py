#!/usr/bin/env python3
"""#309 lesson: verify the live head's engine-file blob SHAs still match the
base this patch was built from. Exit non-zero on any mismatch (aborts the push).
Usage: check_base.py staging/BASE.json"""
import json, os, sys, urllib.request
API = "https://api.github.com"; REPO = "mhvnsnt/Bannon"; BASE = "muse/web-upgrade"
def load_token():
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            if line.strip().startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.strip().split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("token not found")
TOKEN = load_token()
def api(path):
    req = urllib.request.Request(API + path, headers={"Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json", "User-Agent": "muse-freeze-landing"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.loads(r.read().decode("utf-8"))
want = json.load(open(sys.argv[1]))
br = api(f"/repos/{REPO}/branches/{BASE}")
head = br["commit"]["sha"]
commit = api(f"/repos/{REPO}/git/commits/{head}")
tree = api(f"/repos/{REPO}/git/trees/{commit['tree']['sha']}")
live = {e["path"]: e["sha"] for e in tree["tree"] if e["path"] in want["blobs"]}
print(f"live head: {head[:12]} (patched-from: {want['head'][:12]})")
ok = True
for path, sha in want["blobs"].items():
    match = live.get(path) == sha
    print(f"  {path}: {'UNCHANGED' if match else 'CHANGED — ' + str(live.get(path))}")
    ok = ok and match
if not ok:
    print("BASE ENGINE FILES MOVED — re-fetch and re-apply before pushing.")
    sys.exit(1)
print("BASE CHECK PASS — engine files unchanged since fetch.")
