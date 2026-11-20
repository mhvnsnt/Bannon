#!/usr/bin/env python3
"""Build the easy-family map from K2 per-move JSONs.

Groups the 175 moves into Mars's easy families (spear, powerbomb,
piledriver, chokeslam, suplex, fallaway, clothesline/lariat, big boot,
punches, strikes, elbows) by display name + shared_motion_with, and
reports per-family coverage / Bannon status / flags.
Output: family_map.json + a markdown table printed to stdout.
"""
import json, glob, os, re

K2 = os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/moves-k2/work/out/ik/2k")
OUT = os.path.dirname(os.path.abspath(__file__))

FAMILIES = [
    ("spear",       ["spear", "gore", "shoulder tackle"]),
    ("powerbomb",   ["powerbomb", "power bomb"]),
    ("piledriver",  ["piledriver", "pile driver", "tombstone"]),
    ("chokeslam",   ["chokeslam", "choke slam", "gooseneck"]),
    ("suplex",      ["suplex"]),
    ("fallaway",    ["fallaway", "fall away"]),
    ("clothesline", ["clothesline", "lariat"]),
    ("big_boot",    ["big boot"]),
    ("punch",       ["punch", "jab", "hook", "uppercut", "backfist", "back fist"]),
    ("strike",      ["kick", "chop", "forearm", "knee", "stomp", "strike", "slap", "headbutt"]),
    ("elbow",       ["elbow"]),
]

def ban_status(d):
    bc = d.get("bannon_clip") or {}
    st = bc.get("status")
    if st in ("wired", "mapped", "none"):
        return st
    return "mapped" if d.get("mapping") else "none"

def main():
    recs = {}
    for f in glob.glob(os.path.join(K2, "*.json")):
        d = json.load(open(f))
        recs[d["move_id"]] = d
    fam = {name: [] for name, _ in FAMILIES}
    other = []
    for mid, d in sorted(recs.items()):
        name = (d.get("display_name") or mid).lower()
        hit = None
        for fname, pats in FAMILIES:
            if any(p in name for p in pats):
                hit = fname
                break
        if hit:
            fam[hit].append(mid)
        else:
            other.append(mid)
    out = {"families": {}, "other_count": len(other), "other": other}
    for fname, _ in FAMILIES:
        members = []
        for mid in fam[fname]:
            d = recs[mid]
            members.append({
                "move_id": mid,
                "display_name": d.get("display_name"),
                "coverage": d.get("coverage"),
                "bannon": ban_status(d),
                "shared_motion_with": d.get("shared_motion_with") or [],
                "flags": d.get("flags") or [],
                "source": (d.get("source") or {}),
            })
        out["families"][fname] = members
    json.dump(out, open(os.path.join(OUT, "family_map.json"), "w"), indent=1)
    # markdown summary
    print("| family | n | coverage | bannon | shared-motion groups |")
    print("|---|---|---|---|---|")
    for fname, _ in FAMILIES:
        ms = out["families"][fname]
        cov = {}
        ban = {}
        for m in ms:
            cov[m["coverage"]] = cov.get(m["coverage"], 0) + 1
            ban[m["bannon"]] = ban.get(m["bannon"], 0) + 1
        shared = sorted({tuple(sorted([m["move_id"]] + m["shared_motion_with"])) for m in ms if m["shared_motion_with"]})
        print(f"| {fname} | {len(ms)} | {cov} | {ban} | {len(shared)} groups |")
    print()
    print("=== members ===")
    for fname, _ in FAMILIES:
        print(f"\n## {fname}")
        for m in out["families"][fname]:
            print(f"- {m['move_id']} ({m['display_name']}) cov={m['coverage']} ban={m['bannon']} shared={m['shared_motion_with']} flags={m['flags']}")

if __name__ == "__main__":
    main()
