#!/usr/bin/env python3
"""build_first_batch.py — map the 111 pinned 2K26 moves to VPW2/KoC2 clips.

Cross-game name matching (Mars's rule: moves from every game, freely
mixable — same move, real 3D performance, not faking). Strategy per pin:
  1. Normalize the 2K26 display name (strip '2K26 ' prefix, lowercase,
     strip punctuation, collapse spaces; also a base form with the
     trailing variant number stripped).
  2. Exact full-name lookup in the VPW2 name index, then KoC2.
  3. Base-name lookup in VPW2, then KoC2.
  4. No match = honest gap (reported, no clip).

Output: maps/first-batch.json — {move_id: {source, clip_move_id, match,
kind}} plus a gaps list. The conversion lane resolves clip_move_id
through vpw2-map.json / koc2-map.json.
"""
import json
import os
import re

HERE = os.path.dirname(os.path.abspath(__file__))
LIB = "/home/hatch/workspace/moveset-creator-features/app/data/library.json"


def norm(s):
    s = s.lower()
    s = re.sub(r"[^a-z0-9 ]+", " ", s)
    return re.sub(r"\s+", " ", s).strip()


def base_name(s):
    return re.sub(r"\s+\d+$", "", norm(s))


def strip_2k26(name):
    return re.sub(r"^2k26\s+", "", name, flags=re.I)


def main():
    lib = json.load(open(LIB))["moves"]
    pins = json.load(open(os.path.join(HERE, "pinned-193.json")))
    vpw2_idx = json.load(open(os.path.join(HERE, "vpw2-name-index.json")))
    koc2_idx = json.load(open(os.path.join(HERE, "koc2-name-index.json")))
    vpw2_map = json.load(open(os.path.join(HERE, "vpw2-map.json")))
    koc2_map = json.load(open(os.path.join(HERE, "koc2-map.json")))

    out = {}
    gaps = []
    for pid in pins:
        entry = lib.get(pid)
        if not entry:
            gaps.append({"move_id": pid, "reason": "not in library"})
            continue
        name = strip_2k26(entry["n"])
        full = norm(name)
        base = base_name(name)
        found = None
        for key, kind in ((full, "exact"), (base, "base")):
            for idx, src in ((vpw2_idx, "vpw2"), (koc2_idx, "koc2")):
                hits = idx.get(key)
                if hits:
                    # prefer a hit whose own normalized name equals the
                    # key (the index may map a base name to variants)
                    pick = hits[0]
                    for h in hits:
                        hname = lib.get(h, {}).get("n", "")
                        if norm(re.sub(r"^(vpw2|koc2)\s+", "", hname,
                                       flags=re.I)) == key:
                            pick = h
                            break
                    found = {"source": src, "clip_move_id": pick,
                             "match": kind, "key": key}
                    break
            if found:
                break
        if not found:
            gaps.append({"move_id": pid, "name": entry["n"],
                         "reason": "no VPW2/KoC2 name match"})
            continue
        # sanity: the clip move must exist in its source map
        smap = vpw2_map if found["source"] == "vpw2" else koc2_map
        if found["clip_move_id"] not in smap:
            gaps.append({"move_id": pid, "name": entry["n"],
                         "reason": "index hit not in source map: "
                         + found["clip_move_id"]})
            continue
        out[pid] = {"name": entry["n"], **found}

    by_src = {}
    for v in out.values():
        by_src[v["source"]] = by_src.get(v["source"], 0) + 1
    print(f"pins: {len(pins)}  mapped: {len(out)}  gaps: {len(gaps)}")
    print("by source:", by_src)
    print("match kinds:", {k: sum(1 for v in out.values()
                                  if v['match'] == k)
                           for k in ('exact', 'base')})
    for g in gaps:
        print("GAP:", g["move_id"], "-", g.get("name", ""), "-", g["reason"])
    json.dump({"mapped": out, "gaps": gaps},
              open(os.path.join(HERE, "first-batch.json"), "w"), indent=1)
    print("wrote maps/first-batch.json")


if __name__ == "__main__":
    main()
