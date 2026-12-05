#!/usr/bin/env python3
"""Match local inventory against repo trees by git blob sha1 + basename."""
import json, os, collections

BASE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/games")
TREES = {
    "Bannon@main": ("_trees/Bannon__main.json", False),
    "Bannon@muse/web-upgrade": ("_trees/Bannon__muse_web-upgrade.json", True),
    "Bannon@muse/wrestling-arcade": ("_trees/Bannon__muse_wrestling-arcade.json", False),
    "western-heart@main": ("_trees/western-heart__main.json", True),
    "western-heart@muse/koc2-raw": ("_trees/western-heart__muse_koc2-raw.json", True),
    "wrestling-game@main": ("_trees/wrestling-game__main.json", False),
    "steam-games-list@main": ("_trees/steam-games-list__main.json", False),
    "western-heart@main:subtree-vpw2": ("_trees/western-heart__main__teardown_virtual-pro-wrestling-2.json", False),
    "western-heart@main:subtree-nomercy": ("_trees/western-heart__main__teardown_wwf-no-mercy.json", False),
    "western-heart@main:subtree-wmxix": ("_trees/western-heart__main__teardown_wmxix.json", False),
    "western-heart@main:subtree-wwe-xix": ("_trees/western-heart__main__teardown_wwe-wrestlemania-xix.json", False),
    "western-heart@main:subtree-wwe2k19": ("_trees/western-heart__main__teardown_wwe2k19.json", False),
    "western-heart@main:subtree-urban-reign": ("_trees/western-heart__main__teardown_urban-reign.json", False),
}

inv = json.load(open(os.path.join(BASE, "_inventory.json")))
print("inventory files:", len(inv))

sha_index = collections.defaultdict(list)   # gitsha -> [(tree, path)]
base_index = collections.defaultdict(list)  # basename -> [(tree, path)]
tree_blobs = {}
for name, (fn, trunc) in TREES.items():
    d = json.load(open(os.path.join(BASE, fn)))
    blobs = {t["path"]: t for t in d["tree"] if t["type"] == "blob"}
    tree_blobs[name] = blobs
    for p, t in blobs.items():
        sha_index[t["sha"]].append((name, p))
        base_index[os.path.basename(p)].append((name, p))
    print(f"{name}: {len(blobs)} blobs trunc={trunc}")

local_shas = set(x["gitsha"] for x in inv)
results = []
for x in inv:
    g = x["gitsha"]
    if g in sha_index:
        status = "same"
        locs = sha_index[g]
    elif os.path.basename(x["path"]) in base_index:
        status = "differs"
        locs = base_index[os.path.basename(x["path"])]
    else:
        status = "missing"
        locs = []
    results.append({**x, "status": status,
                    "repo_locs": ["%s:%s" % (t, p) for t, p in locs[:8]],
                    "repo_loc_count": len(locs)})

with open(os.path.join(BASE, "_matched.json"), "w") as f:
    json.dump(results, f)

# per-group summary
print("\n%-28s %6s %6s %6s %6s %12s %12s" % ("group", "total", "same", "differs", "missing", "miss_bytes", "same_bytes"))
tot = collections.Counter()
for g in sorted(set(x["group"] for x in results)):
    rows = [x for x in results if x["group"] == g]
    c = collections.Counter(x["status"] for x in rows)
    mb = sum(x["size"] for x in rows if x["status"] == "missing")
    sb = sum(x["size"] for x in rows if x["status"] == "same")
    tot.update(c)
    print("%-28s %6d %6d %6d %6d %12d %12d" % (g, len(rows), c["same"], c["differs"], c["missing"], mb, sb))
print("TOTAL", dict(tot), "missing bytes:",
      sum(x["size"] for x in results if x["status"] == "missing"),
      "differs bytes:", sum(x["size"] for x in results if x["status"] == "differs"))

# repo-only analysis for relevant subtrees
RELEVANT = ["arcade/", "raw/", "teardown/toukon-retsuden/", "teardown/virtual-pro-wrestling-2/",
            "teardown/wwf-no-mercy/", "teardown/wmxix/", "teardown/wwe-wrestlemania-xix/",
            "teardown/wwe2k19/", "teardown/urban-reign/", "docs/godwithin-sources/",
            "docs/northstars/sources/uvpw/", "docs/GOD_WITHIN_WE_DEVILWITHIN.md",
            "assets/data/godwithin/", "2k26-raw/", "alt-sources/wwe2k19/", "alt-sources/wwe2k22/",
            "docs/lane-records/uvpw-wireup/"]
print("\n== repo-only (repo blob sha not in local inventory) in relevant subtrees ==")
for name, blobs in tree_blobs.items():
    sub = collections.Counter()
    sub_bytes = collections.Counter()
    for p, t in blobs.items():
        if t["sha"] in local_shas:
            continue
        for pref in RELEVANT:
            if p.startswith(pref):
                key = pref
                sub[key] += 1
                sub_bytes[key] += t.get("size", 0) or 0
                break
    if sub:
        print(f" {name}:")
        for k in sorted(sub):
            print(f"    {sub[k]:6d} files {sub_bytes[k]:>14d} bytes  {k}")
