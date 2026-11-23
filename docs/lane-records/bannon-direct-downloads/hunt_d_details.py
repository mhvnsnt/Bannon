import json, urllib.request, urllib.parse

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

TOKENS = {
    "animal": "40aa153914bdd6d99e2ef1004e636c2d",
    "muta": "0139b75f98590683ffa9c2f517e5ec7f",
    "priest": "dfd2d006f9483864466900396893af2e",
    "batista": "20260317170833863",
    "khali": "7b5f00c6fa788b4710e604d4c8e78a87",
    "abyss": "a97bab05daa9ac30cb3d25ae85a086ce",
}
for key, tok in TOKENS.items():
    try:
        d = api("/mod/" + tok)
        print(f"{key}: {d.get('title')} | {d.get('platform')} | {d.get('url')}")
    except Exception as e:
        print(f"{key}: FAILED {e}")

for q in ["Fenix", "Will Ospreay"]:
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=15&sort=downloads")
        print(f"=== '{q}' sorted by downloads, total={d.get('total')} ===")
        for m in d.get("data", []):
            print(f"  - {m.get('title')} | {m.get('token')} | dl:{m.get('downloads')} | {m.get('owner_name')}")
    except Exception as e:
        print(f"=== '{q}' FAILED: {e} ===")
