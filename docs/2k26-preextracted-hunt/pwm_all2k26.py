import json, urllib.request, urllib.parse
TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api/data/2km_uploads"
def q(params):
    url = BASE + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={"X-API-Token": TOKEN, "User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)
# try game filter variants
for params in [{"game": "WWE 2K26", "approved": 1, "per_page": 100},
               {"game": "wwe 2k26", "approved": 1, "per_page": 5}]:
    try:
        d = q(params)
        print("params", params, "-> total", d.get("total"), "fetched", len(d.get("data", [])))
        if d.get("total"):
            json.dump(d, open("raw/pwm_all_2k26.json", "w"))
            for it in d["data"]:
                print(f"  {str(it.get('date'))[:10]} | {it.get('title')} | {it.get('category')} | dl={it.get('downloads')} | id={it.get('id')}")
            break
    except Exception as e:
        print("params", params, "ERROR", e)
