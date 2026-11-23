#!/usr/bin/env python3
"""Batch C: round-3 BLUE_P6 searches + /mod/ details (download URLs) for
all lead + backup picks."""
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


print("### ROUND 3 — BLUE_P6 ###")
r3 = {}
for q in ["Hammerstone", "Jacob Fatu", "Keith Lee", "Wardlow",
          "Powerhouse Hobbs"]:
    try:
        d = api("/data/2km_uploads?search=" + urllib.parse.quote(q)
                + "&approved=1&per_page=25&sort=downloads")
        rows = [{k: m.get(k) for k in (
            "id", "token", "title", "game", "platform", "category",
            "date", "downloads", "owner_name", "details")}
            for m in d.get("data", [])]
        r3[q] = {"total": d.get("total"), "results": rows}
        chars = [m for m in rows if m.get("category") == "character"]
        print(f"=== '{q}' total={d.get('total')} character={len(chars)} ===")
        for m in chars:
            print(f"  CHARACTER: {m.get('title')} | {m.get('game')} | "
                  f"dl:{m.get('downloads')} | {m.get('owner_name')} | "
                  f"token {m.get('token')}")
    except Exception as e:
        print(f"=== '{q}' FAILED: {e} ===")
        r3[q] = {"error": str(e)}
json.dump(r3, open("pwm_hunt3_results.json", "w"), indent=1)

print("### DETAILS — lead + backup picks ###")
PICKS = {
    "red_cloud_tatanka_2k19": ("RED_CLOUD", "b0d39e8b569c7abd18c4335f58f66758"),
    "marquis_trevorlee_2k24": ("MARQUIS", "66a24cd3d1012f21ec6a053bf571b9c6"),
    "marquis_shelley_2k23": ("MARQUIS", "ecc10094ac5449b4d08ccf661bb5d62d"),
    "solaris_dragonlee_2k24": ("SOLARIS_JUSTICE", "5a317da2d996e1c75cc306ffcfb254d5"),
    "solaris_komander_2k23": ("SOLARIS_JUSTICE", "fdc7b1bc9b7d41a18f93ccf343b938ce"),
    "brisk_liorush_2k22": ("BRISK_CJ", "311b9c24eec6887f445eed2bdb427aa8"),
    "brisk_liorush_2k23": ("BRISK_CJ", "9efc1233c98a3f2442a1d67a36cee86f"),
    "cierra_statlander_2k24": ("CIERRA", "7585f10ed538cf7fb9d09959959bc1c6"),
    "cierra_jordynne_2k26": ("CIERRA", "20261001183424562"),
    "nexus_nanao_2k25": ("NEXUS_PRIME", "20260130015558096"),
    "cassian_danielson_2k22": ("CASSIAN_THORNE", "483bf399be87d346de970e5ebf3460bb"),
    "cassian_garcia_2k22": ("CASSIAN_THORNE", "20932e5680b3a3110151eb32d0e9af0f"),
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
        print(f"{key} [{char}]: {r.get('title')} | {r.get('platform')} | "
              f"dl:{r.get('downloads')} | {r.get('owner_name')}")
        print(f"   url={r.get('url')}")
    except Exception as e:
        print(f"{key}: FAILED {e}")
        out[key] = {"character": char, "token": tok, "error": str(e)}
json.dump(out, open("pwm_pick_details.json", "w"), indent=1)
print("saved pwm_hunt3_results.json + pwm_pick_details.json")
