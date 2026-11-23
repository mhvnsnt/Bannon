#!/usr/bin/env python3
"""Lane 6 PWM API searches: Matt Bloom in all forms.
Tensai, Matt Bloom, A-Train, Prince Albert, Giant Bernard (+ Albert, Lord Tensai).
Token is read from lane5_search.py programmatically - never transcribed."""
import json, re, urllib.request, urllib.parse

_src = open("lane5_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*"([^"]+)"', _src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

def search(q, per_page=25):
    d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=%d&sort=downloads" % per_page)
    print(f"=== search '{q}' total={d.get('total')} ===")
    for m in d.get("data", []):
        print(f"  - {m.get('title')} | token={m.get('token')} | dl:{m.get('downloads')} | {m.get('owner_name')} | {m.get('platform')} | {m.get('created_at')}")
    return d

results = {}
for q in ["Tensai", "Lord Tensai", "Matt Bloom", "A-Train", "A Train", "Prince Albert", "Albert", "Giant Bernard", "Bernard"]:
    try:
        results[q] = search(q)
    except Exception as e:
        print(f"=== search '{q}' FAILED: {e} ===")
        results[q] = {"error": str(e)}

json.dump(results, open("lane6_search_results.json", "w"), indent=1)
print("saved lane6_search_results.json")
