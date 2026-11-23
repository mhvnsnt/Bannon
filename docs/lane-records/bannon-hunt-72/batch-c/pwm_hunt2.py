#!/usr/bin/env python3
"""Batch C PWM hunt round 2 — fill the gaps (BRISK_CJ + BLUE_P6 had zero
character mods; NEXUS_PRIME + RED_CLOUD need backup options)."""
import json
import re
import urllib.parse
import urllib.request

src = open("/home/hatch/workspace/bannon-direct-downloads/hunt_b_search.py").read()
TOKEN = re.search(r'TOKEN\s*=\s*["\']([^"\']+)["\']', src).group(1)
BASE = "https://api.prowrestlingmods.io/api"


def api(path):
    req = urllib.request.Request(
        BASE + path,
        headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)


SEARCHES = {
    "BRISK_CJ": ["Dante Martin", "Lio Rush", "Ace Austin", "Trey Miguel",
                 "Action Andretti", "Darius Martin"],
    "BLUE_P6": ["Ace Romero", "Bear Boulder", "Bear Bronson",
                "Madman Fulton", "Big Damo", "Moses"],
    "NEXUS_PRIME": ["Cibernetico", "Mecha Wolf 450", "Super Crazy"],
    "RED_CLOUD": ["Cherokee", "Native", "Tatanka 2K"],
    "CIERRA": ["Masha Slamovich", "Jordynne Grace"],
}

out = {}
for char, queries in SEARCHES.items():
    out[char] = {}
    for q in queries:
        try:
            d = api("/data/2km_uploads?search=" + urllib.parse.quote(q)
                    + "&approved=1&per_page=25&sort=downloads")
            rows = [{k: m.get(k) for k in (
                "id", "token", "title", "game", "platform", "category",
                "date", "downloads", "owner_name", "details")}
                for m in d.get("data", [])]
            out[char][q] = {"total": d.get("total"), "results": rows}
            chars = [m for m in rows if m.get("category") == "character"]
            print(f"=== {char} / '{q}' total={d.get('total')} character={len(chars)} ===")
            for m in chars:
                print(f"  CHARACTER: {m.get('title')} | {m.get('game')} | "
                      f"dl:{m.get('downloads')} | {m.get('owner_name')} | "
                      f"token {m.get('token')}")
            if not chars:
                for m in rows[:4]:
                    print(f"  - {m.get('title')} | {m.get('game')} | "
                          f"cat={m.get('category')} | dl:{m.get('downloads')}")
        except Exception as e:
            print(f"=== {char} / '{q}' FAILED: {e} ===")
            out[char][q] = {"error": str(e)}

json.dump(out, open("pwm_hunt2_results.json", "w"), indent=1)
print("saved pwm_hunt2_results.json")
