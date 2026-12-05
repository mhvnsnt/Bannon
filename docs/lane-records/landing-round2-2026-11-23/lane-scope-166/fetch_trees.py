#!/usr/bin/env python3
"""Fetch recursive trees for the four refs. Saves raw JSON to workdir."""
import sys, json
sys.path.insert(0, '.')
from pr166 import get

SPECS = {
    "arcade": "muse/wrestling-arcade",
    "mergebase": "e8ba2804ca79bcfe1e64ba970e7f8ada94c62036",
    "main": "main",
    "webup": "muse/web-upgrade",
}

def fetch(name, ref):
    print(f"fetching {name} ({ref})...", flush=True)
    d = get(f"/repos/mhvnsnt/Bannon/git/trees/{ref}?recursive=1")
    fn = f"tree-{name}.json"
    with open(fn, "w") as f:
        json.dump(d, f)
    n = len(d.get("tree", []))
    blobs = sum(1 for e in d["tree"] if e["type"] == "blob")
    print(f"{name}: sha={d['sha'][:12]} truncated={d.get('truncated')} entries={n} blobs={blobs}", flush=True)
    return d

if __name__ == "__main__":
    for name in sys.argv[1:]:
        fetch(name, SPECS[name])
