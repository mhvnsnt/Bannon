#!/usr/bin/env python3
"""Lane 6: resolve /mod/ details for Matt Bloom candidates.
Tokens pulled from lane6_search_results.json programmatically."""
import json, re, urllib.request

_src = open("lane5_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*"([^"]+)"', _src).group(1)
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

res = json.load(open("lane6_search_results.json"))
# collect unique mods by token across all searches
mods = {}
for q, d in res.items():
    for m in d.get("data", []):
        mods[m["token"]] = m

WANT_TITLES = ["Lord Tensai", "Giant Bernard", "Albert W/ 2 attires",
               "Prince Albert", "Albert", "PRINCE ALBERT RETRO GFX",
               "Giant Bernard GFX"]
cands = {}
for tok, m in mods.items():
    t = m.get("title", "")
    if t in WANT_TITLES or t.startswith("Lord Tensai"):
        cands[t] = tok
print("candidates:", cands)

details = {}
for title, tok in sorted(cands.items()):
    try:
        d = api("/mod/" + tok)
        details[title] = d
        print(f"{title}: platform={d.get('platform')} | game={d.get('game')} | cat={d.get('category')} | dl={d.get('downloads')} | created={d.get('created_at')}")
        print(f"    url={d.get('url')}")
        print(f"    desc: {(d.get('description') or '')[:300]}")
    except Exception as e:
        print(f"{title}: FAILED {e}")
        details[title] = {"error": str(e)}

json.dump(details, open("lane6_details.json", "w"), indent=1)
print("saved lane6_details.json")
