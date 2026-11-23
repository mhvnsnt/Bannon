#!/usr/bin/env python3
"""Batch C round 4 — MARQUIS replacements (Trevor Lee is TAKEN by wave 3i,
same gg 2K24 mod, already wired as TREVOR_LEE) + BLUE_P6 lead details."""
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


print("### ROUND 4 — MARQUIS replacements ###")
r4 = {}
for q in ["Jonathan Gresham", "Kushida", "Josh Alexander", "El Phantasmo",
          "Kushida 2K"]:
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q)
                + "&approved=1&per_page=25&sort=downloads")
        rows = [{k: m.get(k) for k in (
            "id", "token", "title", "game", "platform", "category",
            "date", "downloads", "owner_name", "details")}
            for m in d.get("data", [])]
        r4[q] = {"total": d.get("total"), "results": rows}
        chars = [m for m in rows if m.get("category") == "character"]
        print(f"=== '{q}' total={d.get('total')} character={len(chars)} ===")
        for m in chars:
            print(f"  CHARACTER: {m.get('title')} | {m.get('game')} | "
                  f"dl:{m.get('downloads')} | {m.get('owner_name')} | "
                  f"token {m.get('token')}")
    except Exception as e:
        print(f"=== '{q}' FAILED: {e} ===")
        r4[q] = {"error": str(e)}
json.dump(r4, open("pwm_hunt4_results.json", "w"), indent=1)

print("### DETAILS — BLUE_P6 leads ###")
PICKS = {
    "bluep6_keithlee_2k24": ("BLUE_P6", "e183638cf7c35022ad74e4abf49292f1"),
    "bluep6_keithlee_2k25": ("BLUE_P6", "d3f5d51b013954a14ccb780d5b9518cb"),
    "bluep6_fatu_2k25": ("BLUE_P6", "20260323082516334"),
    "bluep6_wardlow_2k23": ("BLUE_P6", "44dfe54e035767d3c775fac37af2f1fa"),
}
out = {}
for key, (char, tok) in PICKS.items():
    try:
        r = api("/mod/" + tok)
        out[key] = {"character": char, "token": tok,
                    "title": r.get("title"), "platform": r.get("platform"),
                    "url": r.get("url"), "downloads": r.get("downloads"),
                    "owner_name": r.get("owner_name"),
                    "details": r.get("details")}
        print(f"{key}: {r.get('title')} | {r.get('platform')} | "
              f"dl:{r.get('downloads')} | {r.get('owner_name')}")
        print(f"   url={r.get('url')}")
    except Exception as e:
        print(f"{key}: FAILED {e}")
        out[key] = {"character": char, "token": tok, "error": str(e)}
json.dump(out, open("pwm_bluep6_details.json", "w"), indent=1)
print("saved pwm_hunt4_results.json + pwm_bluep6_details.json")
