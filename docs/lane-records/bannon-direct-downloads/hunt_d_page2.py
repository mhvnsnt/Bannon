import json, urllib.request, urllib.parse

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

for q, pages in [("Fenix", [2]), ("Will Ospreay", [2])]:
    for p in pages:
        try:
            d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + f"&approved=1&per_page=15&page={p}")
            print(f"=== '{q}' page {p} (total={d.get('total')}, last={d.get('last_page')}) ===")
            for m in d.get("data", []):
                print(f"  - {m.get('title')} | {m.get('token')} | dl:{m.get('downloads')} | {m.get('owner_name')}")
        except Exception as e:
            print(f"=== '{q}' p{p} FAILED: {e} ===")
