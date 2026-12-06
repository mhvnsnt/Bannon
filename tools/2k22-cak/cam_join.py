#!/usr/bin/env python3
"""Corrected 2K22-vs-2K26 CAMMoveData join.

Fixes two bugs in the first pass:
 1. Name set: compare 2K22 raw CAM f0 names against 2K26 RAW CAM f0 names
    (cam26.tsv), NOT the repo library display names (2k26-display-names.txt),
    which carry Lane 3's added '2K26 ' prefixes / renumbering.
 2. f3 join key: normalise to a u64 int (raw 12-byte form = LE u64 of the
    first 8 bytes + 4 zero bytes); string comparison of raw-vs-int never
    matched. f1/f3 ID sets for 2K26 = TSV sets UNION the repo library's
    move_id / record_hash_u64 sets (the library extractor reads f1 where
    the schema-less walker returns empty).

Output: cam22-gone.json (distinct gone names with evidence tiers).
Tiers: A = f1 AND f3 present, both absent from 2K26.
       B = one of f1/f3 present, absent from 2K26.
       C = neither id present (name-only evidence).
"""
import csv
import json
import re
import sys


def load_tsv(path):
    with open(path) as f:
        return list(csv.DictReader(f, delimiter="\t"))


def norm_f3(s):
    if not s:
        return None
    if s.startswith("raw:"):
        b = bytes.fromhex(s[4:])
        return int.from_bytes(b[:8], "little")
    try:
        return int(s)
    except ValueError:
        return None


def is_numeric_name(nm):
    return bool(re.fullmatch(r"[0-9]+", nm.strip()))


def main():
    r22 = load_tsv("cam22.tsv")
    r26 = load_tsv("cam26.tsv")
    lib = json.load(open("2k26-moves.json"))

    raw26 = {x["name"].strip().lower() for x in r26
             if x["name"] and x["name"].strip().lower() != "tbd"
             and not is_numeric_name(x["name"])}
    print("raw 2K26 CAM names:", len(raw26))

    f1_26 = {x["f1"] for x in r26 if x["f1"]}
    f3_26 = {norm_f3(x["f3"]) for x in r26 if x["f3"]}
    f3_26.discard(None)
    lib_f1 = {str(m["source"]["move_id"]) for m in lib["moves"]
              if m["source"].get("move_id") is not None}
    lib_f3 = {m["source"]["record_hash_u64"] for m in lib["moves"]
              if m["source"].get("record_hash_u64") is not None}
    print("2K26 f1: tsv", len(f1_26), "lib", len(lib_f1),
          "union", len(f1_26 | lib_f1))
    print("2K26 f3: tsv", len(f3_26), "lib", len(lib_f3),
          "union", len(f3_26 | lib_f3))
    f1_26 |= lib_f1
    f3_26 |= lib_f3

    named22 = [x for x in r22 if x["name"]
               and x["name"].strip().lower() != "tbd"
               and not is_numeric_name(x["name"])]
    print("2K22 named recs:", len(named22))
    cand = [x for x in named22 if x["name"].strip().lower() not in raw26]
    print("name-missing vs RAW 2K26 names:", len(cand))
    surv, gone = [], []
    for x in cand:
        f1 = x["f1"] or None
        f3 = norm_f3(x["f3"])
        if (f1 and f1 in f1_26) or (f3 is not None and f3 in f3_26):
            surv.append(x)
        else:
            gone.append(x)
    print("survivors by id:", len(surv), "gone:", len(gone))
    gone2 = [g for g in gone if "DELETE" not in g["name"].upper()]
    print("gone after junk filter:", len(gone2),
          "junk:", len(gone) - len(gone2))
    seen = {}
    for g in gone2:
        seen.setdefault(g["name"], g)
    print("distinct gone names:", len(seen))

    def tier(g):
        has_f1 = bool(g["f1"])
        has_f3 = norm_f3(g["f3"]) is not None
        if has_f1 and has_f3:
            return "A"
        if has_f1 or has_f3:
            return "B"
        return "C"

    import collections
    print("tiers:", dict(collections.Counter(tier(g) for g in seen.values())))
    for nm in sorted(seen):
        g = seen[nm]
        print(tier(g), "|", repr(nm), "| f1=", g["f1"],
              "| f3=", norm_f3(g["f3"]))
    json.dump(
        {"gone": [{"name": nm, "tier": tier(seen[nm]),
                   "f1": seen[nm]["f1"],
                   "f3": norm_f3(seen[nm]["f3"]),
                   "idx": seen[nm]["index"]} for nm in sorted(seen)],
         "survivor_count": len(surv),
         "candidate_records": len(cand)},
        open("cam22-gone.json", "w"), indent=1)
    print("wrote cam22-gone.json")


if __name__ == "__main__":
    main()
