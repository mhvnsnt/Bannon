#!/usr/bin/env python3
"""Resolve /mod/ details for lane 5 candidates."""
import json, urllib.request

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api"

def api(path):
    req = urllib.request.Request(BASE + path, headers={"X-API-Token": TOKEN, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

CANDS = {
    "flair_starrcade87_ego": "4d1bbf9c1e0e4bb0d0dcd4d4c5be4c1c",
    "flair_starrcade87_ego2": "4d99a3bd0e4b4e5ee8ff35a7b9ec1e1b",
    "flair_88_recolor_jeb": "6c1e3f0bcf4a49d1ae6e6f5d0a9cb6e3",
    "flair_88_2k22port": "7ce6b8e05cd04c0cb5fa3d8b2da0d5bd",
    "flair_seshead": "5bc8c6dd4a8b4ce2b7c8a4f5bb1a4b2b",
    "flair_tkn57": "b2b2e8cebcab407e8ba0b9c6c0ddcb2e",
    "flair_wm24": "bdcfd9f0c7a3442db2ff1c80e8b26a5d",
    "titus_biskii_pack": "19c46c8a6eb440a68ad37fcfa9a2c04a",
    "fenix_noone": "6ad01f414926344bef9ee2d359647912",
}
for key, tok in CANDS.items():
    try:
        d = api("/mod/" + tok)
        print(f"{key}: title={d.get('title')} | platform={d.get('platform')} | game={d.get('game')} | cat={d.get('category')} | dl={d.get('downloads')} | url={d.get('url')}")
        print(f"    desc: {(d.get('description') or '')[:200]}")
    except Exception as e:
        print(f"{key}: FAILED {e}")
