#!/usr/bin/env python3
"""Follow-up lane PWM API lookups: resolve host URLs for all targets."""
import json, urllib.request, urllib.parse

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

TOKENS = {
    "viscera1999": "20260615013237064",
    "acolytes99": "0b8dd2313ff6ef5324ef63cf4661630e",
    "gallows": "9afac3767db0f038acdf37cacb2ec45c",
    "jbl_jd04": "4ccb2304cb2917dc21586ec7fa9680dd",
    "miz26": "20260916214442810",
    "vpack": "f61a7182d904e137b8932654557e107b",
    "funk": "6aefbecc5a10b703070e34e1bc2b5657",
    "crowd_2k25": "f8d3977053f94269c954e676ce6ec4b4",
    "crowd_2k24sep": "3d4b8101bb0112087bb03e70c8b0ba87",
    "crowd_2k24may": "51694a5a95053e92140acddbe6fc01bc",
    "crowd_2k23": "e5105531e7ce1a20b74643ca8fceb5cd",
    "crowd_2k22rawsd": "9768304b8b9f4735c3ffc489375333c7",
    "crowd_2k22nxt": "0df9819fbd60d74077d0921318fce6f6",
    "signs_funny": "dce55eddbf0427fcbabef48fc92107e0",
    "signs_mini": "0e2b0c41cd20f7ef2df74142624738c4",
}

for key, tok in TOKENS.items():
    try:
        d = api("/mod/" + tok)
        print(f"{key}: {d.get('title')} | {d.get('platform')} | {d.get('url')}")
    except Exception as e:
        print(f"{key}: FAILED {e}")

for q in ["Fenix", "Chris Benoit"]:
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=15&sort=downloads")
        print(f"=== search '{q}' total={d.get('total')} ===")
        for m in d.get("data", []):
            print(f"  - {m.get('title')} | {m.get('token')} | dl:{m.get('downloads')} | {m.get('owner_name')} | {m.get('platform')}")
    except Exception as e:
        print(f"=== search '{q}' FAILED: {e} ===")
