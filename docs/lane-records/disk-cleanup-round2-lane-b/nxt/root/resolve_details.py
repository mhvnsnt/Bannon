import json, re, urllib.request

src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*"([^"]+)"', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

# Tokens pulled from the saved search JSONs by title match — never transcribed.
want = {
    "ryback_2013_2016": ("Ryback 2013 & 2016", "Breezus"),
    "skip_sheffield_10": ("Skip Sheffield \\'10 (Nexus)", "Breezus"),
    "fiend_2k25port_mal": ("The Fiend 2K25 Port + Mallet", "MJey"),
    "bray_2016": ("Bray Wyatt 2016", "Breezus"),
    "bray_13": ("Bray Wyatt \\'13", "Breezus"),
    "bray_pack_joe": ("Bray Wyatt Pack", "Joe"),
    "fiend_joe": ("The Fiend", "Joe"),
    "harper_bladez": ("LUKE HARPER. (WAYS DEAD)", "bladez"),
    "harper_zeepybee": ("LUKE HARPER", "zeepybee"),
    "brodie_joe": ("Brodie Lee", "Joe"),
    "brodie_don_grix": ("Brodie Lee - Double Or Nothing", "Grix"),
    "trevor_lee": ("Trevor Lee TNA \\'18", "gg"),
    "big_e_12": ("Big E \\'12", "brad"),
    "demon_finn_20": ('"Demon" Finn Bálor \'20', "NeoArmstrongCycloneJetArmstrong"),
    "finn_takeover31": ("Finn Bálor NXT TakeOver 31", "landrajames"),
    "ryback_13_jj": ("Ryback \\'13", "JJ2001"),
    "nexus_pack_joe": ("Nexus Pack", "Joe"),
    "bray_23": ("Bray Wyatt \\'23", "Breezus"),
}

idx = {}
for fn in ("pwm_search_results.json", "pwm_search_round2.json"):
    d = json.load(open("/home/hatch/workspace/bannon-nxt-hunt/" + fn))
    for k, v in d.items():
        for m in v.get("results", []):
            idx[(m["title"], m["owner_name"])] = m["token"]

out = {}
for key, (title, owner) in want.items():
    tok = idx.get((title, owner))
    if not tok:
        print(f"{key}: TOKEN NOT FOUND in search JSONs")
        out[key] = {"error": "token not found"}
        continue
    try:
        d = api("/mod/" + tok)
        out[key] = {"token": tok, "title": d.get("title"), "platform": d.get("platform"),
                    "game": d.get("game"), "category": d.get("category"),
                    "downloads": d.get("downloads"), "url": d.get("url"),
                    "description": (d.get("description") or "")[:500]}
        print(f"{key}: {d.get('title')} | {d.get('platform')} | {d.get('game')} | url={d.get('url')}")
        print(f"    desc: {(d.get('description') or '')[:300]}")
    except Exception as e:
        print(f"{key}: FAILED {e}")
        out[key] = {"token": tok, "error": str(e)}

json.dump(out, open("/home/hatch/workspace/bannon-nxt-hunt/mod_details.json", "w"), indent=1)
print("saved mod_details.json")
