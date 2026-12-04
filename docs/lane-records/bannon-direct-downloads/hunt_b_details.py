import json, urllib.request, urllib.parse

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

TOKENS = {
    "matt_tna26": "20261018204532191",
    "chyna_ss2000": "20260828135501343",
    "lita_2001": "58b79955b772e4f025ca0e2b5b8aa7b4",
    "steph_2002": "42d4cec6a7fc2e1a081dc39b83195d85",
    "steph_wm16": "51319f6e5fd3a7eacedfac8be4338223",
    "shane_attitude": "20261101212153709224",
    "roaddogg_dx99": "f342d46a46e0b2c75bfc38f915d7e48d",
    "billygunn": "7a477f3a0f786ba19160189287f6a565",
}

for key, tok in TOKENS.items():
    try:
        d = api("/mod/" + tok)
        print(f"{key}: {d.get('title')} | {d.get('platform')} | {d.get('url')}")
    except Exception as e:
        print(f"{key}: FAILED {e}")

# X-Pac targeted searches
for q in ["X-PAC 6-PACK", "Sean Waltman", "1-2-3 Kid"]:
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=10")
        print(f"=== search '{q}' total={d.get('total')} ===")
        for m in d.get("data", []):
            print(f"  - {m.get('title')} | {m.get('token')} | dl:{m.get('downloads')} | {m.get('owner_name')}")
    except Exception as e:
        print(f"=== search '{q}' FAILED: {e} ===")
