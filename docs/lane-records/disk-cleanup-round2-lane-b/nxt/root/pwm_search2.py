import json, re, urllib.request, urllib.parse

src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*"([^"]+)"', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

SEARCHES = {
    "husky": "Husky",
    "nexus": "Nexus",
    "finn_nxt": "Finn Balor NXT",
    "demon_nxt": "Demon NXT",
    "priest_nxt": "Damian Priest NXT",
    "punishment_martinez": "Punishment Martinez",
    "ricochet_nxt": "Ricochet NXT",
    "titus_nxt": "Titus NXT",
    "firefly": "Firefly Fun House",
    "bray_2013": "Bray Wyatt 2013",
    "erick_rowan": "Erick Rowan",
    "bo_dallas": "Bo Dallas",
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
            print(f"  - {m.get('title')} | {m.get('game')} | {m.get('date')} | dl:{m.get('downloads')} | {m.get('owner_name')} | {m.get('token')}")
        out[key] = {"query": q, "total": d.get("total"), "results": rows}
    except Exception as e:
        print(f"=== {key} FAILED: {e} ===")
        out[key] = {"query": q, "error": str(e)}

json.dump(out, open("/home/hatch/workspace/bannon-nxt-hunt/pwm_search_round2.json", "w"), indent=1)
print("saved pwm_search_round2.json")
