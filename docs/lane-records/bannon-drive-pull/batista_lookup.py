#!/usr/bin/env python3
"""Batista pack lookup: PWM API search + mod detail (token read from followup_lookups.py, never printed)."""
import json, re, urllib.request, urllib.parse

src = open("/home/hatch/workspace/bannon-direct-downloads/followup_lookups.py").read()
tok = re.search(r'TOKEN\s*=\s*"([^"]+)"', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": tok, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

d = api("/data/2km_uploads?search=" + urllib.parse.quote("Batista") + "&approved=1&per_page=30&sort=downloads")
print(f"search 'Batista' total={d.get('total')}")
cands = []
for m in d.get("data", []):
    print(f"  - {m.get('title')} | token={m.get('token')} | dl:{m.get('downloads')} | {m.get('owner_name')} | {m.get('platform')} | {m.get('created_at')}")
    if m.get("owner_name") == "nixonhbk27" or "BATISTA PACK" in (m.get("title") or "").upper():
        cands.append(m.get("token"))

for t in cands:
    try:
        m = api("/mod/" + t)
        print(f"=== {t}: {m.get('title')} ===")
        print(f"  url: {m.get('url')}")
        print(f"  platform: {m.get('platform')} | downloads: {m.get('downloads')} | owner: {m.get('owner_name')}")
        for k in ("description", "download_url", "file_url", "mirror_url"):
            if m.get(k):
                print(f"  {k}: {str(m.get(k))[:500]}")
        json.dump(m, open(f"/home/hatch/workspace/bannon-drive-pull/batista_mod_{t}.json", "w"), indent=1)
    except Exception as e:
        print(f"=== {t} FAILED: {e} ===")
