#!/usr/bin/env python3
"""Resolve ONE extra PWM mod (Finn Balor NXT Attire, landrajames, 2K19)
and MERGE it into mod_details.json — do not overwrite the existing file
(it holds the Nexus-sheet Drive entries added by hand)."""
import json, re, urllib.request

src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*["\']([^"\']+)["\']', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

idx = {}
for fn in ("pwm_search_results.json", "pwm_search_round2.json"):
    d = json.load(open("/home/hatch/workspace/bannon-nxt-hunt/" + fn))
    for k, v in d.items():
        for m in v.get("results", []):
            idx[(m["title"], m["owner_name"])] = m["token"]

key, title, owner = "finn_nxt_attire", "Finn Balor NXT Attire", "landrajames"
tok = idx.get((title, owner))
print("token found:", bool(tok))
d = api("/mod/" + tok)
details = json.load(open("/home/hatch/workspace/bannon-nxt-hunt/mod_details.json"))
details[key] = {"token": tok, "title": d.get("title"), "platform": d.get("platform"),
                "game": d.get("game"), "category": d.get("category"),
                "downloads": d.get("downloads"), "url": d.get("url"),
                "description": (d.get("description") or "")[:500]}
json.dump(details, open("/home/hatch/workspace/bannon-nxt-hunt/mod_details.json", "w"), indent=1)
print(f"{key}: {d.get('title')} | {d.get('platform')} | {d.get('game')} | url={d.get('url')}")
print("merged into mod_details.json")
