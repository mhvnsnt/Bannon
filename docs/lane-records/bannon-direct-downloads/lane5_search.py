#!/usr/bin/env python3
"""Lane 5 PWM API searches: young Ric Flair, Titus O'Neil, Fenix."""
import json, urllib.request, urllib.parse

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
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

for q in ["Ric Flair", "Flair", "Titus O'Neil", "Titus", "Fenix", "Rey Fenix"]:
    try:
        search(q)
    except Exception as e:
        print(f"=== search '{q}' FAILED: {e} ===")
