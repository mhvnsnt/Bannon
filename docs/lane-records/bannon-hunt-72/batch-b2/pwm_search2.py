import json, re, urllib.request, urllib.parse

src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*["\']([^"\']+)["\']', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

SEARCHES = {
    "swerve": "Swerve Strickland",
    "keith_lee": "Keith Lee",
    "dante_martin": "Dante Martin",
    "darius_martin": "Darius Martin",
    "nick_wayne": "Nick Wayne",
    "max_caster": "Max Caster",
    "marq_quen": "Marq Quen",
    "isiah_kassidy": "Isiah Kassidy",
    "action_andretti": "Action Andretti",
    "lee_moriarty": "Lee Moriarty",
    "adam_cole": "Adam Cole",
    "kyle_fletcher": "Kyle Fletcher",
    "zack_sabre": "Zack Sabre",
    "eddie_kingston": "Eddie Kingston",
    "jeff_cobb": "Jeff Cobb",
    "shingo": "Shingo Takagi",
    "hiromu": "Hiromu Takahashi",
    "dijak": "Dijak",
    "ethan_page": "Ethan Page",
    "trick_williams": "Trick Williams",
    "jevon_evans": "Je'Von Evans",
    "mansoor": "Mansoor",
    "miro": "Miro",
    "hobbs": "Powerhouse Hobbs",
    "wardlow": "Wardlow",
    "brian_cage": "Brian Cage",
    "evil_uno": "Evil Uno",
    "ortiz": "Ortiz",
    "santana": "Santana",
    "rush": "Rush",
    "komander": "Komander",
    "vikingo": "Vikingo",
    "gringo_loco": "Gringo Loco",
    "jack_cartwheel": "Jack Cartwheel",
    "dante_leon": "Dante Leon",
    "kushida": "KUSHIDA",
    "robbie_eagles": "Robbie Eagles",
    "mark_briscoe": "Mark Briscoe",
    "jay_briscoe": "Jay Briscoe",
    "roderick_strong": "Roderick Strong",
    "kyle_oreilly": "Kyle O'Reilly",
    "takeshita": "Takeshita",
    "yota_tsuji": "Yota Tsuji",
    "shota_umino": "Shota Umino",
    "great_o_khan": "Great-O-Khan",
    "kenta": "KENTA",
    "marufuji": "Marufuji",
    "kenoh": "Kenoh",
    "go_shiozaki": "Go Shiozaki",
    "nakajima": "Nakajima",
    "dragon_bane": "Dragon Bane",
    "alpha_wolf": "Alpha Wolf",
    "wagner_jr": "Dr. Wagner",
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
        chars = [r for r in rows if r.get("category") == "character"]
        print(f"=== {key} ({q}) total={d.get('total')} chars={len(chars)} ===")
        for r in chars:
            print(f"  CHAR {r['title']} | {r['game']} | {r['date']} | dl:{r['downloads']} | {r['owner_name']} | token {r['token']}")
    except Exception as e:
        print(f"=== {key} FAILED: {e} ===")
        out[key] = {"query": q, "error": str(e)}

json.dump(out, open("/home/hatch/workspace/bannon-hunt-72/batch-b2/pwm_search2.json", "w"), indent=1)
print("saved pwm_search2.json")
