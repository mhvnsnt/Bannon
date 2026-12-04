"""Search PWM for body-morph mods/tools. Token read from the lane's saved
script file (never printed, never transcribed)."""
import json, re, urllib.request, urllib.parse

src = open('/home/hatch/workspace/bannon-direct-downloads/lane5_search.py').read()
TOKEN = re.search(r'TOKEN\s*=\s*["\']([^"\']+)["\']', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

results = {}
for q in ["morph", "body morph", "Blender Tools", "Model Format", "morph targets"]:
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=25&sort=downloads")
        results[q] = d
        print(f"=== search '{q}' total={d.get('total')} ===")
        for m in d.get("data", [])[:15]:
            print(f"  - {m.get('title')} | dl:{m.get('downloads')} | {m.get('owner_name')} | {m.get('platform')} | {m.get('created_at')}")
    except Exception as e:
        print(f"=== search '{q}' FAILED: {e} ===")
json.dump(results, open('pwm_morph_search_results.json', 'w'), indent=1)
print("saved pwm_morph_search_results.json")
