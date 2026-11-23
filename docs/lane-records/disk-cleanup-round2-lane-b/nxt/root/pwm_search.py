import json, re, urllib.request, urllib.parse

# Token extracted programmatically from the existing lane script — never transcribed.
src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*"([^"]+)"', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

SEARCHES = {
    "husky_harris": "Husky Harris",
    "ryback": "Ryback",
    "skip_sheffield": "Skip Sheffield",
    "bray_wyatt": "Bray Wyatt",
    "fiend": "The Fiend",
    "luke_harper": "Luke Harper",
    "brodie_lee": "Brodie Lee",
    "trevor_lee": "Trevor Lee",
    "finn_balor": "Finn Balor",
    "damian_priest": "Damian Priest",
    "big_e_langston": "Big E Langston",
    "big_e": "Big E",
    "titus_oneil": "Titus O'Neil",
    "ricochet": "Ricochet",
    "wyatt_family": "Wyatt Family",
}

out = {}
for key, q in SEARCHES.items():
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=25")
        print(f"=== {key} ({q}) total={d.get('total')} ===")
        rows = []
        for m in d.get("data", []):
            row = {k: m.get(k) for k in ("id", "token", "title", "game", "platform", "category", "date", "downloads", "owner_name", "owner", "details")}
            rows.append(row)
            print(f"  - {m.get('title')} | {m.get('game')} | {m.get('date')} | dl:{m.get('downloads')} | {m.get('owner_name')} | token {m.get('token')}")
        out[key] = {"query": q, "total": d.get("total"), "results": rows}
    except Exception as e:
        print(f"=== {key} FAILED: {e} ===")
        out[key] = {"query": q, "error": str(e)}

json.dump(out, open("/home/hatch/workspace/bannon-nxt-hunt/pwm_search_results.json", "w"), indent=1)
print("saved pwm_search_results.json")
