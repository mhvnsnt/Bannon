import json, urllib.request, urllib.parse

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

SEARCHES = {
    "matt": "Matt Hardy",
    "chyna": "Chyna",
    "lita": "Lita",
    "stephanie": "Stephanie McMahon",
    "shane": "Shane McMahon",
    "roaddogg": "Road Dogg",
    "billygunn": "Billy Gunn",
    "xpac": "X-Pac",
    "waltman": "Sean Waltman",
    "kid": "1-2-3 Kid",
}

for key, q in SEARCHES.items():
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=15")
        print(f"=== {key} ({q}) total={d.get('total')} ===")
        for m in d.get("data", []):
            print(f"  - {m.get('title')} | {m.get('platform')} | {m.get('token')} | dl:{m.get('downloads')} | {m.get('owner_name')}")
    except Exception as e:
        print(f"=== {key} FAILED: {e} ===")
