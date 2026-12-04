import json, urllib.request, urllib.parse, time
TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api/data/2km_uploads"
def q(params):
    url = BASE + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={"X-API-Token": TOKEN, "User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)
terms = ["from 2k26", "26 port", "mcd", "baseModel", "stock model",
         "extracted files", "2k26 files", "Rey Mysterio", "attire pack",
         "all attires", "2K26 Pack", "26 model", "2k26 to", "ported to 25",
         "ported to 2k25", "2k26 source", "model dump", "dump", "files",
         "2k26 update", "2k26 dlc", "2K26 sound", "entrance theme 2k26"]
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
