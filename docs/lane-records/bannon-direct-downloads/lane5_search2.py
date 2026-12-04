#!/usr/bin/env python3
"""Lane 5: dump full search records (game + url included) to JSON, no transcription."""
import json, urllib.request, urllib.parse
TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api"
def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

out = {}
for q in ["Ric Flair", "Titus", "Fenix"]:
    d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=25&sort=downloads")
    out[q] = d.get("data", [])
    print(f"=== {q}: {len(out[q])} records ===")
    for m in out[q]:
        if m.get("category") == "character":
            print(f"  CHAR | {m.get('title')} | game={m.get('game')} | dl={m.get('downloads')} | by {m.get('owner_name')} | token={m.get('token')} | url={m.get('url')}")
json.dump(out, open("lane5_search_results.json", "w"), indent=1)
print("saved lane5_search_results.json")
