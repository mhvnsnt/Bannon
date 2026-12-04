import json, urllib.request, urllib.parse

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

TOKENS = {
    "nash": "f13f1f7e14c527545085524f36e1c329",
    "rock": "20260914012458493",
    "jericho": "5c341bdab8f469ec7d2b605937021e8f",
    "titus": "612f842cb11cafc802fe2afb6787573a",
    "steiner_2003": "c345ee3594a6737a592810ade9a9e41e",
    "steiner_2k25bp": "e14e0bc63c32228834b607bf1f78d53b",
    "steiner_wwe": "d6bc17ef026d6fb9bbedb02cbe6f8a20",
    "steiner_final": "dd273e7fa0e5ac6601eb98736c444184",
    "steiner_bpp": "9cb2fe20dbb00474020890c4e9b0e346",
    "cactus_1": "39fe2304ee409b827bee1a601928e8f5",
    "cactus_2": "c20ba40f95e7359017b6ac371d418e74",
    "cactus_00": "3191d322c1daa0ecc9b2f6b014866af3",
    "foley_pack": "d3ebe25e580b631b83ed2e656e53526c",
}
for key, tok in TOKENS.items():
    try:
        d = api("/mod/" + tok)
        print(f"{key}: {d.get('title')} | {d.get('platform')} | {d.get('url')}")
    except Exception as e:
        print(f"{key}: FAILED {e}")

# Sting: page through the fuzzy search for character mods
for p in [1, 2, 3]:
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote("Sting") + f"&approved=1&per_page=15&page={p}")
        print(f"=== 'Sting' page {p} (total={d.get('total')}) ===")
        for m in d.get("data", []):
            print(f"  - {m.get('title')} | {m.get('token')} | dl:{m.get('downloads')} | {m.get('owner_name')}")
    except Exception as e:
        print(f"=== 'Sting' p{p} FAILED: {e} ===")
