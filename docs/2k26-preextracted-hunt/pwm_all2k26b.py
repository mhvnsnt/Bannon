import json, urllib.request, urllib.parse, re
TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api/data/2km_uploads"
def q(params):
    url = BASE + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={"X-API-Token": TOKEN, "User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)
all_items = json.load(open("raw/pwm_all_2k26.json"))["data"]
for page in (2,3,4,5):
    d = q({"game": "WWE 2K26", "approved": 1, "per_page": 100, "page": page})
    all_items += d.get("data", [])
    print(f"page {page}: {len(d.get('data', []))} total-so-far {len(all_items)}")
json.dump(all_items, open("raw/pwm_all_2k26_full.json","w"))
print("TOTAL 2K26 mods:", len(all_items))
kw = re.compile(r"extract|resource|base ?model|stock|jsfb|dump|unlock|hidden|librar|complete|all |sound|theme|tool| moves|move ?pack|entrance.*pack|pack", re.I)
print("\n=== keyword hits (title match) ===")
for it in all_items:
    t = it.get("title") or ""
    if kw.search(t):
        print(f"  {str(it.get('date'))[:10]} | {t} | {it.get('category')} | dl={it.get('downloads')} | id={it.get('id')}")
print("\n=== category counts ===")
import collections
print(collections.Counter((i.get("category") or "?") for i in all_items))
print("\n=== tools ===")
for it in all_items:
    if it.get("category") == "tool":
        print(f"  {str(it.get('date'))[:10]} | {it.get('title')} | dl={it.get('downloads')} | id={it.get('id')} | {it.get('url')}")
print("\n=== sound category ===")
for it in all_items:
    if it.get("category") == "sound":
        print(f"  {str(it.get('date'))[:10]} | {it.get('title')} | dl={it.get('downloads')} | id={it.get('id')} | {it.get('url')}")
