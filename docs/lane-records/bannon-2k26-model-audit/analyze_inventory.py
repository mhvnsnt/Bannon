#!/usr/bin/env python3
"""Wave-1 inventory analysis for the 2K26 full model audit.
Reads inputs/inventory.json (PR #234, 936 charIds) and produces a structured
breakdown: named categories, persona groups, unnamed ranges, special ranges,
background characters, DLC-era slots, and hidden-find candidates.
Output: output/inventory_analysis.json + printed summary.
"""
import json, re
from collections import Counter, defaultdict

W = "/home/hatch/workspace/bannon-2k26-model-audit"
inv = json.load(open(f"{W}/inputs/inventory.json"))
items = inv["inventory"]
pg = inv["persona_groups"]

def cid(k):
    return int(k)

named = {k: v for k, v in items.items() if v.get("name")}
unnamed = {k: v for k, v in items.items() if not v.get("name")}

# ---- categorize named entries by name/slug patterns ----
def category(v):
    n = (v.get("name") or "").lower()
    s = (v.get("slug") or "").lower()
    if "referee" in n or n.startswith("ref "):
        return "referee"
    if "announcer" in n or n in ("michael cole", "corey graves", "wade barrett", "booker t"):
        return "announcer"
    if any(x in n for x in ("ring bell", "ring announcer", "timekeeper")):
        return "staff_ring"
    if "trainer" in n or "coach" in n:
        return "trainer"
    if any(x in n for x in ("general manager", "gm ", "pearce", "deville", "william regal")):
        return "gm_staff"
    if "taunt" in n:
        return "non_person_taunt"
    if n.startswith("team ") or "stable" in n or "tag team" in n:
        return "tag_team_entry"
    if "intro" in n:
        return "intro_record"
    return "wrestler"

cats = defaultdict(list)
for k, v in named.items():
    cats[category(v)].append((cid(k), v.get("name"), v.get("slug")))

# ---- persona groups with resolved names ----
pg_named = {}
for g, ids in pg.items():
    members = []
    for i in ids:
        v = items.get(str(i))
        members.append({"char_id": i, "name": v.get("name") if v else None,
                        "slug": v.get("slug") if v else None,
                        "model": v.get("model") if v else None,
                        "has_moveset": v.get("has_moveset") if v else None})
    pg_named[g] = members

# ---- unnamed ranges ----
def ranges(ids):
    ids = sorted(ids)
    out = []
    start = prev = ids[0]
    for i in ids[1:]:
        if i == prev + 1:
            prev = i
        else:
            out.append((start, prev))
            start = prev = i
    out.append((start, prev))
    return out

unnamed_ids = sorted(cid(k) for k in unnamed)
unnamed_ranges = ranges(unnamed_ids)

# unnamed with data signals
unnamed_signals = {
    "with_moveset": sorted(cid(k) for k, v in unnamed.items() if v.get("has_moveset")),
    "with_profile": sorted(cid(k) for k, v in unnamed.items() if v.get("in_profiles")),
    "in_myGM": sorted(cid(k) for k, v in unnamed.items() if v.get("in_myGM")),
    "with_titantron": sorted(cid(k) for k, v in unnamed.items() if v.get("has_titantron")),
}

# ---- special ranges ----
special = {}
for label, lo, hi in [("tag_team_6000", 6000, 6999), ("tag_team_10000", 10000, 10999),
                      ("intro_2100s", 2100, 2199), ("caw_3000s", 3000, 3199),
                      ("near_sentinel_65528", 65528, 65534), ("dlc_1400s", 1400, 1506)]:
    members = [(cid(k), v.get("name"), v.get("slug"), v.get("has_moveset"), v.get("model"))
               for k, v in items.items() if lo <= cid(k) <= hi]
    special[label] = {"count": len(members), "members": members}

# ---- background characters: search names ----
bg_terms = ["pearce", "adam", "general manager", "trainer", "coach", "announcer",
            "cole", "graves", "barrett", "booker", "rome", "mckenzie", "byron",
            "saxton", "samantha", "irvin", "alicia", "taylor", "funaki", "doctor",
            "physio", "security", "producer", "official"]
bg_hits = []
for k, v in named.items():
    n = (v.get("name") or "").lower()
    if any(t in n for t in bg_terms):
        bg_hits.append({"char_id": cid(k), "name": v.get("name"), "slug": v.get("slug"),
                        "model": v.get("model"), "has_moveset": v.get("has_moveset"),
                        "in_myGM": v.get("in_myGM"), "has_titantron": v.get("has_titantron")})

# ---- DLC-era: 2026-only titantron charIds ----
y2026_only = [(cid(k), v.get("name"), v.get("slug"))
              for k, v in items.items() if v.get("years") == [2026]]
y2025_only = [(cid(k), v.get("name")) for k, v in items.items() if v.get("years") == [2025]]

# ---- in-hand models ----
inhand = [(cid(k), v.get("name"), v.get("model"), v.get("model_files"))
          for k, v in items.items() if v.get("model") == "IN-HAND"]
in_cat = [(cid(k), v.get("name"), v.get("model"), v.get("model_files"))
          for k, v in items.items() if v.get("model", "").startswith("IN-CATALOGUED")]

# ---- named without moveset / without profile ----
named_no_moveset = sorted(cid(k) for k, v in named.items() if not v.get("has_moveset"))
named_no_profile = sorted(cid(k) for k, v in named.items() if not v.get("in_profiles"))

out = {
    "counts": inv["counts"],
    "named_categories": {c: len(v) for c, v in cats.items()},
    "named_by_category": {c: sorted(v) for c, v in cats.items()},
    "persona_groups_named": pg_named,
    "unnamed_total": len(unnamed),
    "unnamed_ranges": unnamed_ranges,
    "unnamed_signals": unnamed_signals,
    "special_ranges": special,
    "background_hits": sorted(bg_hits, key=lambda x: x["char_id"]),
    "y2026_only": sorted(y2026_only),
    "y2026_only_count": len(y2026_only),
    "y2025_only_count": len(y2025_only),
    "inhand": sorted(inhand),
    "in_catalogued_cak": sorted(in_cat),
    "named_no_moveset": named_no_moveset,
    "named_no_profile": named_no_profile,
}
json.dump(out, open(f"{W}/output/inventory_analysis.json", "w"), indent=1)

print("NAMED CATEGORIES:")
for c, n in sorted(out["named_categories"].items(), key=lambda x: -x[1]):
    print(f"  {c}: {n}")
print("\nBACKGROUND HITS:", len(bg_hits))
for h in sorted(bg_hits, key=lambda x: x["char_id"]):
    print(f"  {h['char_id']}: {h['name']} | model={h['model']} moveset={h['has_moveset']}")
print("\nPERSONA GROUPS:", len(pg_named))
for g, m in sorted(pg_named.items()):
    names = [f"{x['char_id']}:{x['name'] or '?'}" for x in m]
    print(f"  {g}: {names}")
print("\nUNNAMED RANGES:", unnamed_ranges)
print("\nSPECIAL RANGES:")
for label, d in special.items():
    print(f"  {label}: {d['count']}")
    for m in d["members"][:12]:
        print(f"    {m}")
print("\nY2026-ONLY count:", len(y2026_only))
print("IN-HAND:", len(inhand), " IN-CATALOGUED:", len(in_cat))
print("named_no_moveset:", len(named_no_moveset), " named_no_profile:", len(named_no_profile))
