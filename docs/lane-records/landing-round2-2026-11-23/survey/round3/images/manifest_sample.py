#!/usr/bin/env python3
"""Cross-check S1's manifest-sha256 method on CURRENT arcade head:
fetch 6 .manifest.json blobs (3 b64-matches + 3 non-matches) via blob API,
compare their sha256 to the local v2 JPG sha256. Read-only."""
import base64, hashlib, json, os, urllib.request

API = "https://api.github.com"; REPO = "mhvnsnt/Bannon"
HERE = os.path.dirname(os.path.abspath(__file__))
def load_token():
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            if line.strip().startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("TOKEN MISSING")
TOKEN = load_token()
def api(path):
    req = urllib.request.Request(API + path, headers={
        "Authorization": "Bearer " + TOKEN, "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round3-images-survey"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

d = json.load(open(os.path.join(HERE, "jpg_analysis.json")))
v2 = d["v2"]
matches = [r for r in v2 if r["b64_match"]][:3]
nonmatches = [r for r in v2 if not r["b64_match"]][:3]
t = json.load(open(os.path.join(HERE, "_trees/tree_mc_arcade_14f9b18a7e.json")))["tree"]
man_sha = {e["path"]: e["sha"] for e in t if e["path"].endswith(".manifest.json")}
ok = 0
for r in matches + nonmatches:
    mp = "moveset-creator/" + r["key"] + ".manifest.json"
    # tree paths are relative to moveset-creator/
    rel = r["key"] + ".manifest.json"
    blob = api(f"/repos/{REPO}/git/blobs/{man_sha[rel]}")
    m = json.loads(base64.b64decode(blob["content"]))
    agree = (m["sha256"] == r["sha256"])
    print(f"{r['key']}: manifest sha256 {'AGREES' if agree else 'DIFFERS'} "
          f"(b64_match={r['b64_match']}, manifest size={m['size']}, local size={r['size']})")
    ok += (agree == r["b64_match"])
print(f"sample: {ok}/6 manifest-sha256 verdicts agree with b64-blob-sha verdicts")
