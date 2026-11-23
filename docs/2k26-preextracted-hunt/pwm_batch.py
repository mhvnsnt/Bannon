import json, urllib.request, urllib.parse, time

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api/data/2km_uploads"

def q(params):
    url = BASE + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={"X-API-Token": TOKEN, "User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

terms = [
    "2K26 port", "port pack", "base model", "stock", "extracted",
    "2K26 to 2K25", "Complete Port", "decrypted", "jsfb",
    "Mick Foley", "Cactus Jack", "Mankind", "Dude Love", "Kurt Angle",
    "Steve Austin", "RVD", "Abyss", "New Jack", "Khali", "Muta",
    "Boogeyman", "Lita", "Rey Fenix", "Elias", "2K26 model",
    "port 2K26", "2K25 port", "2K24 port", "model pack", "sound",
    "texture pack", "all models", "roster pack", "unlock",
]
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
    time.sleep(0.5)
