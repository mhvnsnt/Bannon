import json, urllib.request, urllib.parse, time
TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api/data/2km_uploads"
def q(params):
    url = BASE + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={"X-API-Token": TOKEN, "User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)
terms = ["backport", "2k26 backport", "26 backport", "ported from 2k26",
         "2k26 ported", "2k26 attire", "2k26 resource", "resource pack",
         "CAK", "bakedfile", "2k26 modding", "2k26 tool", "extracted 2k26",
         "2k26 files", "2k26 data", "2k26 rip", "ripped", "2k26 unlock",
         "all superstars", "full roster", "roster unlock", "hidden",
         "2k26 hidden", "DLC unlock", "2k26 pack", "2k26 collection"]
for term in terms:
    try:
        data = q({"search": term, "approved": 1, "per_page": 100})
        items = data.get("data", [])
        slug = term.replace(" ", "_").replace("/", "_")
        with open(f"raw/pwm_{slug}.json", "w") as f:
            json.dump(data, f)
        print(f"{term!r}: total={data.get('total')} fetched={len(items)}")
    except Exception as e:
        print(f"{term!r}: ERROR {e}")
    time.sleep(0.4)
