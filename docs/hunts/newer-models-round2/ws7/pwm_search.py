import json, sys, urllib.request, urllib.parse

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api/data/2km_uploads"

def search(q, per_page=50):
    url = BASE + "?search=" + urllib.parse.quote(q) + "&approved=1&per_page=%d" % per_page
    req = urllib.request.Request(url, headers={"X-API-Token": TOKEN, "User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

terms = sys.argv[1:]
for t in terms:
    try:
        d = search(t)
    except Exception as e:
        print("ERR", t, e); continue
    items = d.get("data") or d.get("items") or []
    total = d.get("total", len(items))
    print("=== %s: total=%s returned=%d ===" % (t, total, len(items)))
    out = []
    for it in items:
        rec = {k: it.get(k) for k in ("id","token","title","name","game","category","owner","owner_id","steamid","date","created_at","downloads","url","link","download_url","description")}
        out.append(rec)
        print(json.dumps(rec, ensure_ascii=False))
    fn = "pwm_" + t.lower().replace(" ", "_") + ".json"
    with open(fn, "w") as f:
        json.dump(items, f, indent=1)
