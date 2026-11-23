import json, re, urllib.request, urllib.parse

src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*["\']([^"\']+)["\']', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)

# (label, target character, token)
TOKENS = {
    "umaga_2k26": ("AKON_WARRIOR", "20260828134328874"),
    "umaga_green_2k22": ("AKON_WARRIOR", "22aa8120d94421892cb6f4aae3743ad8"),
    "umaga_2k19_cawlife": ("AKON_WARRIOR", "496036b70cb21c91fb3eec442fa8567d"),
    "chono_2k23": ("FINANCE_DEMON", "a7d24a72a580632babac713f00ab7fe7"),
    "jinder_2k22_red": ("LION_OF_PUNJAB", None),  # resolve below
    "jinder_2k19_joe": ("LION_OF_PUNJAB", None),
    "veer_2k26": ("LION_OF_PUNJAB", "20260523221455189"),
    "drew_kilt_2k19": ("CELTIC_FURY", None),
    "stacy_2k22": ("ASTRID", "078913b2d9dc90519d4ed8d9ca6f9c3e"),
    "maryse_kelly_2k26": ("ASTRID/RHIANNON", "20261120082124255904"),
    "tiffany_2k22_joe": ("ASTRID", "0b1e359310698a68b585e16446b6b851"),
    "miz_26": ("CHIP/DICE/AUDITORS", "20260916214442810"),
    "kurt_gm_2k19": ("GENERAL_VANCE", "adafb62fc49eff6a0552dff71e9293cc"),
    "misfits_2k25": ("GENERAL_VANCE", "6e4a66d3513b5172fa67a19aa6ed2f3a"),
    "isla_roh26": ("LADY_RHIANNON", "20261031090848381941"),
}

# Resolve the None tokens from the search results file
d = json.load(open("/home/hatch/workspace/bannon-hunt-72/batch-d1/pwm_search_results.json"))
for m in d["jinder_mahal"]["results"]:
    t = m.get("title", "")
    if t.startswith("Jinder Mahal '23"):
        TOKENS["jinder_2k22_red"] = ("LION_OF_PUNJAB", m["token"])
    if t.startswith("JINDER MAHAL '21"):
        TOKENS["jinder_2k19_joe"] = ("LION_OF_PUNJAB", m["token"])
for m in d["kilt"]["results"]:
    if "Kilt" in m.get("title", ""):
        TOKENS["drew_kilt_2k19"] = ("CELTIC_FURY", m["token"])

out = {}
for key, (char, tok) in TOKENS.items():
    if not tok:
        print(f"{key}: NO TOKEN RESOLVED")
        out[key] = {"character": char, "error": "no token"}
        continue
    try:
        r = api("/mod/" + tok)
        print(f"{key} [{char}]: {r.get('title')} | {r.get('platform')} | url={r.get('url')} | dl:{r.get('downloads')}")
        out[key] = {"character": char, "token": tok, "title": r.get("title"),
                    "platform": r.get("platform"), "url": r.get("url"),
                    "downloads": r.get("downloads"), "details": r.get("details"),
                    "owner_name": r.get("owner_name")}
    except Exception as e:
        print(f"{key}: FAILED {e}")
        out[key] = {"character": char, "token": tok, "error": str(e)}

json.dump(out, open("/home/hatch/workspace/bannon-hunt-72/batch-d1/pwm_details.json", "w"), indent=1)
print("saved pwm_details.json")
