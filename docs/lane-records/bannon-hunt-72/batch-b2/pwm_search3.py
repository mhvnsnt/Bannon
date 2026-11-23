import json, re, urllib.request, urllib.parse
src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*["\']([^"\']+)["\']', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"
def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)
SEARCHES = {
    "carmelo_hayes": "Carmelo Hayes",
    "oba_femi": "Oba Femi",
    "cedric_alexander": "Cedric Alexander",
    "ashante_adonis": "Ashante Adonis",
    "top_dolla": "Top Dolla",
    "aj_francis": "AJ Francis",
    "anthony_bowens": "Anthony Bowens",
    "lee_johnson": "Lee Johnson",
    "lio_rush": "Lio Rush",
    "montez_ford": "Montez Ford",
    "apollo_crews": "Apollo Crews",
    "r_truth": "R-Truth",
    "shelton_benjamin": "Shelton Benjamin",
    "xavier_woods": "Xavier Woods",
    "kofi_kingston": "Kofi Kingston",
    "jevon_evans2": "Jevon Evans",
    "myles_borne": "Myles Borne",
    "jasper_troy": "Jasper Troy",
    "booker_t": "Booker T",
    "stevie_ray": "Stevie Ray",
}
out = {}
for key, q in SEARCHES.items():
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=25")
        rows = [{k: m.get(k) for k in ("id","token","title","game","platform","category","date","downloads","owner_name")} for m in d.get("data", [])]
        out[key] = {"query": q, "total": d.get("total"), "results": rows}
        chars = [r for r in rows if r.get("category")=="character" and r.get("game") and any(g in str(r.get("game")) for g in ("2K26","2K25","2K24","2k26","2k25","2k24"))]
        print(f"=== {key} total={d.get('total')} char-2k24/25/26={len(chars)} ===")
        for r in chars:
            print(f"  CHAR {r['title']} | {r['game']} | dl:{r['downloads']} | {r['owner_name']} | token {r['token']}")
    except Exception as e:
        print(f"=== {key} FAILED: {e} ===")
        out[key] = {"query": q, "error": str(e)}
json.dump(out, open("/home/hatch/workspace/bannon-hunt-72/batch-b2/pwm_search3.json","w"), indent=1)
print("saved pwm_search3.json")
