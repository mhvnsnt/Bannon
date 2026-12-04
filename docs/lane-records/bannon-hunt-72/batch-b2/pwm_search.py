import json, re, urllib.request, urllib.parse

# Token extracted programmatically from the existing lane script — never transcribed.
src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*["\']([^"\']+)["\']', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

# Candidates per stand-in build. KRUSHA_P lean/tall; PRINCE slim athletic;
# CLUB_GOD heavyset; SLIME slim tall-ish athletic.
SEARCHES = {
    # lean / tall
    "orange_cassidy": "Orange Cassidy",
    "joey_janela": "Joey Janela",
    "mike_bailey": "Mike Bailey",
    "speedball": "Speedball",
    "ar_fox": "AR Fox",
    "blake_christian": "Blake Christian",
    "alec_price": "Alec Price",
    # slim athletic
    "chris_bey": "Chris Bey",
    "trey_miguel": "Trey Miguel",
    "ace_austin": "Ace Austin",
    "myron_reed": "Myron Reed",
    "amazing_red": "Amazing Red",
    "darby_allin": "Darby Allin",
    "bandido": "Bandido",
    # heavyset
    "willie_mack": "Willie Mack",
    "calvin_tankman": "Calvin Tankman",
    "shane_taylor": "Shane Taylor",
    "homicide": "Homicide",
    "bear_bronson": "Bear Bronson",
    "bear_boulder": "Bear Boulder",
    "mance_warner": "Mance Warner",
    "aj_gray": "AJ Gray",
    "kongo_kong": "Kongo Kong",
    "big_bill": "Big Bill",
    "big_damo": "Big Damo",
    # extra slim/athletic + lean
    "effy": "Effy",
    "danhausen": "Danhausen",
    "zachary_wentz": "Zachary Wentz",
    "dezmond_xavier": "Dezmond Xavier",
    "josh_alexander": "Josh Alexander",
    "jonathan_gresham": "Jonathan Gresham",
}

out = {}
for key, q in SEARCHES.items():
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q) + "&approved=1&per_page=25")
        rows = []
        for m in d.get("data", []):
            row = {k: m.get(k) for k in ("id", "token", "title", "game", "platform", "category", "date", "downloads", "owner_name")}
            rows.append(row)
        out[key] = {"query": q, "total": d.get("total"), "results": rows}
        chars = [r for r in rows if r.get("category") == "character" and r.get("game") and "2K2" in str(r.get("game")) and any(g in str(r.get("game")) for g in ("2K26", "2K25", "2K24", "2k26", "2k25", "2k24"))]
        print(f"=== {key} ({q}) total={d.get('total')} char-2k24/25/26={len(chars)} ===")
        for r in chars:
            print(f"  CHAR {r['title']} | {r['game']} | {r['date']} | dl:{r['downloads']} | {r['owner_name']} | token {r['token']}")
    except Exception as e:
        print(f"=== {key} FAILED: {e} ===")
        out[key] = {"query": q, "error": str(e)}

json.dump(out, open("/home/hatch/workspace/bannon-hunt-72/batch-b2/pwm_search.json", "w"), indent=1)
print("saved pwm_search.json")
