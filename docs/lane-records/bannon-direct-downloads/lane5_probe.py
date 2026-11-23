#!/usr/bin/env python3
import json, urllib.request, urllib.parse
TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api"
def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)
# 1) known-good token from an earlier lane
try:
    d = api("/mod/f13f1f7e14c527545085524f36e1c329")
    print("KNOWN-GOOD nash:", d.get('title'), "|", d.get('platform'), "|", d.get('url'))
except Exception as e:
    print("KNOWN-GOOD nash FAILED:", e)
# 2) full JSON of one search hit
d = api("/data/2km_uploads?search=" + urllib.parse.quote("Ric Flair") + "&approved=1&per_page=3&sort=downloads")
print("=== full search record keys ===")
print(json.dumps(d["data"][0], indent=1)[:2000])
