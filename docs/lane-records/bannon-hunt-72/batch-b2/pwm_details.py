import json, re, urllib.request, urllib.parse
src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*["\']([^"\']+)["\']', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"
def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)
PICKS = {
  "KRUSHA_P_chris_bey_2k26": "20261026165501295848",
  "PRINCE_carmelo_mitb_2k24": "c809dcbfd4e98c1baeefd6265d77a902",
  "PRINCE_carmelo_2k24_alt": "1f3d72fa37216548336c113de117429d",
  "PRINCE_kofi09_2k25_alt": "4b301335287cd247a8b52af2b32f9bbc",
  "CLUB_GOD_keithlee_2k25": "d3f5d51b013954a14ccb780d5b9518cb",
  "CLUB_GOD_keithlee_2k24_alt": "e183638cf7c35022ad74e4abf49292f1",
  "SLIME_trick_rr26_2k26": "20260423023456466",
}
out = {}
for key, tok in PICKS.items():
    try:
        d = api("/mod/" + tok)
        out[key] = d
        print(f"{key}: {d.get('title')} | {d.get('game')} | {d.get('platform')} | url={d.get('url')} | size={d.get('size')} | dl:{d.get('downloads')}")
    except Exception as e:
        print(f"{key}: FAILED {e}")
        out[key] = {"error": str(e)}
json.dump(out, open("pwm_details.json","w"), indent=1)
print("saved pwm_details.json")
