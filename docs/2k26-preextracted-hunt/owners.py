import json, urllib.request, urllib.parse, time
TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api/data/2km_uploads"
def q(params):
    url = BASE + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={"X-API-Token": TOKEN, "User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

# owners of the 2K26 backports + backporter tool, from raw files
import glob
seen = {}
for f in glob.glob("raw/pwm_*.json"):
    d = json.load(open(f))
    for it in d.get("data", []):
        seen[it["id"]] = it
targets = [14533, 14498, 14197, 14196, 14195, 14089, 14633]
owners = {}
for tid in targets:
    it = seen.get(tid)
    if it:
        owners.setdefault(it.get("owner"), []).append((tid, it.get("title")))
        print(f"id={tid} owner={it.get('owner')} title={it.get('title')!r} game={it.get('game')}")
print()
for owner, items in owners.items():
    try:
        data = q({"owner": owner, "approved": 1, "per_page": 100})
        tot = data.get("total")
        print(f"=== owner {owner} total={tot} (owns: {[t for _,t in items]}) ===")
        for it in data.get("data", []):
            print(f"  {str(it.get('date'))[:10]} | {it.get('title')} | {it.get('game')} | {it.get('category')} | dl={it.get('downloads')} | id={it.get('id')}")
    except Exception as e:
        print(f"owner {owner}: ERROR {e}")
    time.sleep(0.5)
