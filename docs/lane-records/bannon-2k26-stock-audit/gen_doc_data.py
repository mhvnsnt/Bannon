#!/usr/bin/env python3
"""Expand the STOCK coverage into a per-charId table for the audit doc.

Merges match_person charIds with persona-group members and hand-verified
extras (Undertaker Big Evil 210, which the group keying misses), then
attaches model status + CAK sources per charId.
"""
import json, os, collections

OUT = os.path.expanduser("~/workspace/bannon-2k26-stock-audit")
inv_data = json.load(open(os.path.join(OUT, "inventory.json")))
inv = {int(k): v for k, v in inv_data["inventory"].items()}
pg = inv_data["persona_groups"]
cov = json.load(open(os.path.join(OUT, "coverage.json")))
results = cov["results"]

# person -> persona-group key (group keys are normalized person keys)
GROUP_KEYS = {
    "The Undertaker": "undertaker", "Kane": "kane", "The Rock (Dwayne Johnson)": "rock",
    "Eddie Guerrero": "eddie guerrero", "Brock Lesnar": "brock lesnar",
    "Scott Steiner": "scott steiner", "Road Dogg (Brian James)": "road dogg",
}
# hand-verified extras the group keying misses (slug search, 2026-11-21)
HAND_EXTRAS = {
    "The Undertaker": [210],  # UNDERTAKER_BIG_EVIL
}
# Foley is four separate personas in stock, all confirmed by slug
FOLEY_NOTE = "All four Foley personas are in stock: Mick Foley 144, Cactus Jack 245, Mankind 246, Dude Love 247."

stock_rows = []
for person, r in sorted(results.items()):
    if r["status"] != "STOCK":
        continue
    cids = set(r["char_ids"])
    gk = GROUP_KEYS.get(person)
    if gk and gk in pg:
        cids |= set(pg[gk])
    cids |= set(HAND_EXTRAS.get(person, []))
    chars = []
    for c in sorted(cids):
        e = inv[c]
        chars.append({
            "char_id": c, "name": e["name"], "slug": e["slug"],
            "model": e["model"], "model_caks": e.get("model_caks", []),
            "model_files": e.get("model_files", 0),
            "years": e.get("years", []), "has_moveset": e["has_moveset"],
            "has_titantron": e["has_titantron"],
            "in_myGM": e["in_myGM"],
        })
    stock_rows.append({"person": person, "note": r["note"],
                       "book_chars": r["book_chars"], "sources": r["sources"],
                       "chars": chars})

# aggregates over STOCK charIds
all_stock_cids = [ch["char_id"] for row in stock_rows for ch in row["chars"]]
model_counts = collections.Counter(
    inv[c]["model"] for c in all_stock_cids)
cak_counts = collections.Counter()
for c in all_stock_cids:
    for ck in inv[c].get("model_caks", []):
        cak_counts[ck] += 1
in_hand_people = sorted({row["person"] for row in stock_rows
                         if any(ch["model"] == "IN-HAND" for ch in row["chars"])})

# overall inventory aggregates for the doc header
inv_all = list(inv.values())
overall = {
    "char_ids_total": len(inv),
    "named": sum(1 for e in inv_all if e["slug"] or e["gm_short_name"]),
    "unnamed": sum(1 for e in inv_all if not e["slug"] and not e["gm_short_name"]),
    "mygm": sum(1 for e in inv_all if e["in_myGM"]),
    "movesets": sum(1 for e in inv_all if e["has_moveset"]),
    "profiles": sum(1 for e in inv_all if e["in_profiles"]),
    "titantrons": sum(1 for e in inv_all if e["has_titantron"]),
    "model_status": dict(collections.Counter(e["model"] for e in inv_all)),
    "persona_groups": len(pg),
    "persona_charids": sum(len(v) for v in pg.values()),
    "distinct_named_persons": inv_data.get("distinct_named_persons"),
    "years": inv_data.get("years"),
}
# IN-HAND slots: which people (for the extraction-priority list)
in_hand = [(c, e["name"], e["slug"]) for c, e in sorted(inv.items()) if e["model"] == "IN-HAND"]
in_cak = [(c, e["name"], e["slug"], e.get("model_caks", [])) for c, e in sorted(inv.items())
          if e["model"] == "IN-CATALOGUED-CAK"]
bf02_only = [x for x in in_cak if x[3] == ["bakedfile02"]]
bf02_any = [x for x in in_cak if "bakedfile02" in x[3]]

out = {"stock_rows": stock_rows,
       "stock_char_ids_total": len(all_stock_cids),
       "stock_model_counts": dict(model_counts),
       "stock_model_caks": dict(cak_counts),
       "in_hand_people": in_hand_people,
       "overall": overall,
       "in_hand_slots": in_hand,
       "in_cak_slots": in_cak,
       "bf02_only_count": len(bf02_only),
       "bf02_any_count": len(bf02_any),
       "foley_note": FOLEY_NOTE}
json.dump(out, open(os.path.join(OUT, "stock_table.json"), "w"), indent=1, default=str)

print("STOCK people:", len(stock_rows), "| STOCK charIds (expanded):", len(all_stock_cids))
print("STOCK model status:", dict(model_counts))
print("STOCK model CAKs:", dict(cak_counts))
print("STOCK people with a model IN-HAND:", in_hand_people)
print("overall:", json.dumps(overall, indent=1, default=str))
print("IN-HAND slots:", len(in_hand), "| IN-CAK slots:", len(in_cak),
      "| bf02-only:", len(bf02_only), "| bf02-any:", len(bf02_any))
print()
for row in stock_rows:
    print(f"{row['person']} [{row['note']}] book={row['book_chars']}")
    for ch in row["chars"]:
        print(f"    {ch['char_id']:>5} {ch['name']:<32} {str(ch['slug']):<28} {ch['model']} {ch['model_caks']} yrs={ch['years']}")
