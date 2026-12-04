#!/usr/bin/env python3
"""Batch C PWM hunt — Mars's 2026-11-21 ~20:09 rulings: attach the closest
indie wrestler with a 2K26/25/24 mod (or Tatanka-type for Red Cloud) before
falling back to donor-blend builds. Token read programmatically from the
existing lane script (never printed, never transcribed)."""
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


# character -> queries (in priority order)
SEARCHES = {
    "RED_CLOUD": ["Tatanka", "Wahoo McDaniel", "Jay Strongbow"],
    "MARQUIS": ["Mike Bailey", "Speedball", "Blake Christian",
                "Trevor Lee", "Alex Shelley", "Chris Sabin"],
    "SOLARIS_JUSTICE": ["Bandido", "Komander", "Will Ospreay",
                        "Dragon Lee", "Mascara Dorada"],
    "BRISK_CJ": ["Ninja Mack", "Jack Cartwheel", "Myron Reed",
                 "Blake Christian"],
    "CIERRA": ["Kris Statlander", "Willow Nightingale", "Billie Starkz",
               "Kylie Rae", "Trish Adora", "Maki Itoh"],
    "NEXUS_PRIME": ["Mecha Wolf", "Mecha", "robot", "cyborg"],
    "BLUE_P6": ["Calvin Tankman", "Mance Warner", "Hoodfoot",
                "Bobby Orlando"],
    "CASSIAN_THORNE": ["Zack Sabre", "Timothy Thatcher", "Daniel Garcia",
                       "Bryan Danielson", "Hechicero"],
}

out = {}
for char, queries in SEARCHES.items():
    out[char] = {}
    for q in queries:
        try:
            d = api("/data/2km_uploads?search=" + urllib.parse.quote(q)
                    + "&approved=1&per_page=25&sort=downloads")
            rows = []
            for m in d.get("data", []):
                rows.append({k: m.get(k) for k in (
                    "id", "token", "title", "game", "platform", "category",
                    "date", "downloads", "owner_name", "details")})
            out[char][q] = {"total": d.get("total"), "results": rows}
            print(f"=== {char} / '{q}' total={d.get('total')} ===")
            for m in rows[:12]:
                print(f"  - {m.get('title')} | {m.get('game')} | "
                      f"{m.get('date')} | dl:{m.get('downloads')} | "
                      f"{m.get('owner_name')} | {m.get('platform')} | "
                      f"token {m.get('token')}")
        except Exception as e:
            print(f"=== {char} / '{q}' FAILED: {e} ===")
            out[char][q] = {"error": str(e)}

json.dump(out, open("pwm_hunt_results.json", "w"), indent=1)
print("saved pwm_hunt_results.json")
