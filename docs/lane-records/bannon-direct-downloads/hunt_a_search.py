import json, urllib.request, urllib.parse

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

for q in ["Kevin Nash 2003", "The Rock 2002", "Chris Jericho '12", "Scott Steiner", "Cactus Jack", "Titus O'Neil", "Steven Borden"]:
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=10")
        print(f"=== '{q}' total={d.get('total')} ===")
        for m in d.get("data", []):
            print(f"  - {m.get('title')} | {m.get('token')} | dl:{m.get('downloads')} | {m.get('owner_name')}")
    except Exception as e:
        print(f"=== '{q}' FAILED: {e} ===")
