import json, re, urllib.request, urllib.parse

# Token extracted programmatically from the existing lane script — never transcribed.
src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*["\']([^"\']+)["\']', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

SEARCHES = {
    # D1 low-poly upgrade hunts (underlying real wrestler)
    "yamazaki": "Yamazaki",
    "ohtani": "Ohtani",
    "otani": "Otani",
    "johnny_smith": "Johnny Smith",
    "nakanishi": "Nakanishi",
    "y_sasaki": "Yoshihito Sasaki",
    "sasaki": "Sasaki",
    "chono": "Chono",
    "jamal": "Jamal",
    "umaga": "Umaga",
    # MAKE lookalikes
    "jinder_mahal": "Jinder Mahal",
    "veer": "Veer",
    "drew_mcintyre": "Drew McIntyre",
    "sgt_slaughter": "Sgt Slaughter",
    "stacy_keibler": "Stacy Keibler",
    "maryse": "Maryse",
    "tiffany_stratton": "Tiffany Stratton",
    "isla_dawn": "Isla Dawn",
    "lyra_valkyria": "Lyra Valkyria",
    "the_miz": "The Miz",
    "kilt": "kilt",
    "general": "General",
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

json.dump(out, open("/home/hatch/workspace/bannon-hunt-72/batch-d1/pwm_search_results.json", "w"), indent=1)
print("saved pwm_search_results.json")
