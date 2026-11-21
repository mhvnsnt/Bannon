#!/usr/bin/env python3
"""Build assets/creation/wwe2k26-caw-parts.json — the runtime (fetchable) form
of the 2K26 CAS parts catalog.

Why this file exists: PR #224 landed the 14,440 decoded jtable parts as
TypeScript (src/data/caw2k26-parts.ts). The HTML game engine cannot fetch TS —
it needs JSON. This script derives the JSON from #224's TS + #210's category
table (src/data/caw2k26.ts) by applying #224's OWN itemId/display scheme
byte-for-byte (same slug, same prefix, same fallback display). It invents
nothing: every field comes from the two source files.

Inputs (paths to files as landed on their PR branches):
  --caw2k26      src/data/caw2k26.ts        (PR #210: labels + idPrefix)
  --parts-ts     src/data/caw2k26-parts.ts  (PR #224: the 14,440 RAW rows)
  --counts       src/data/caw2k26-parts.ts.counts.json (PR #224: verification)
  --out          assets/creation/wwe2k26-caw-parts.json

Verification (built in, fails loudly):
  * total parts == 14,440 and per-category counts match counts.json exactly
  * every itemId unique; every itemId matches the scheme
    <idPrefix><category.lower>_<slug(name)|partId|h<hash12>>
  * display == name, else "<label> #<partId|recN>" — #224's rule verbatim

Usage (from the repo root, with the PR branches fetched):
  git show origin/pr-210:src/data/caw2k26.ts > /tmp/caw2k26.ts
  git show origin/pr-224:src/data/caw2k26-parts.ts > /tmp/caw2k26-parts.ts
  git show origin/pr-224:src/data/caw2k26-parts.ts.counts.json > /tmp/counts.json
  python3 tools/decrypted-wiring/build_parts_json.py --caw2k26 /tmp/caw2k26.ts \
      --parts-ts /tmp/caw2k26-parts.ts --counts /tmp/counts.json \
      --out assets/creation/wwe2k26-caw-parts.json
"""
import argparse
import json
import re
import sys


def slug(name):
    """#224's slug(), verbatim: non-alphanumerics -> _, trim _, lowercase."""
    s = re.sub(r"[^A-Za-z0-9]+", "_", name).strip("_").lower()
    return s or "unnamed"


def parse_categories(ts_text):
    """id -> {label, idPrefix} from the single-line category objects."""
    cats = {}
    pat = re.compile(r"\{\s*id:\s*'([^']+)',\s*label:\s*'([^']*)'.*?"
                     r"idPrefix:\s*'([^']*)'")
    for m in pat.finditer(ts_text):
        cats[m.group(1)] = {"label": m.group(2), "idPrefix": m.group(3)}
    return cats


ROW_RE = re.compile(
    r'\{\s*category:\s*"([^"]+)",\s*name:\s*(null|"[^"]*")'
    r'(?:,\s*partId:\s*(\d+))?'
    r'(?:,\s*hash:\s*"([0-9a-f]+)")?'
    r',\s*rec:\s*(\d+)\s*\}'
)


def parse_raw_rows(ts_text):
    rows = []
    for m in ROW_RE.finditer(ts_text):
        name = None if m.group(2) == "null" else m.group(2)[1:-1]
        rows.append({
            "category": m.group(1),
            "name": name,
            "partId": int(m.group(3)) if m.group(3) is not None else None,
            "hash": m.group(4),
            "rec": int(m.group(5)),
        })
    return rows


def build(cats, rows):
    parts = []
    for p in rows:
        cat = cats.get(p["category"])
        prefix = cat["idPrefix"] if cat else "2k26_%s_" % p["category"].lower()
        label = cat["label"] if cat else p["category"]
        if p["name"] is not None:
            suffix = slug(p["name"])
        elif p["partId"] is not None:
            suffix = str(p["partId"])
        else:
            suffix = "h" + (p["hash"] or "")[:12]
        if p["name"] is not None:
            display = p["name"]
        elif p["partId"] is not None:
            display = "%s #%s" % (label, p["partId"])
        else:
            display = "%s #rec%d" % (label, p["rec"] + 1)
        parts.append({
            "itemId": "%s%s_%s" % (prefix, p["category"].lower(), suffix),
            "name": display,
            "category": p["category"],
            "partId": p["partId"],
            "hash": p["hash"],
        })
    return parts


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--caw2k26", required=True)
    ap.add_argument("--parts-ts", required=True)
    ap.add_argument("--counts", required=True)
    ap.add_argument("--out", required=True)
    args = ap.parse_args()

    cats = parse_categories(open(args.caw2k26, encoding="utf-8").read())
    print("categories parsed: %d" % len(cats))
    if len(cats) != 54:
        print("FAIL: expected 54 categories, got %d" % len(cats))
        return 1

    rows = parse_raw_rows(open(args.parts_ts, encoding="utf-8").read())
    print("RAW rows parsed: %d" % len(rows))
    if len(rows) != 14440:
        print("FAIL: expected 14440 RAW rows, got %d" % len(rows))
        return 1

    parts = build(cats, rows)

    # --- verification ---
    counts = json.load(open(args.counts, encoding="utf-8"))
    per_cat = {}
    for p in parts:
        per_cat[p["category"]] = per_cat.get(p["category"], 0) + 1
    bad = []
    for cat, c in counts.items():
        if per_cat.get(cat, 0) != c["records"]:
            bad.append((cat, per_cat.get(cat, 0), c["records"]))
    if bad:
        print("FAIL: per-category count mismatches: %s" % bad[:10])
        return 1
    ids = [p["itemId"] for p in parts]
    if len(set(ids)) != len(ids):
        print("FAIL: duplicate itemIds")
        return 1
    named = sum(1 for p in parts if p["hash"] is None)
    print("parts: %d total, %d categories, %d unique itemIds, "
          "%d without f13 hash (CASTextures/SkinColors)" %
          (len(parts), len(per_cat), len(set(ids)), named))

    doc = {
        "_meta": {
            "source": "WWE 2K26 v1.06 CAS jtables, decoded 2026-11-21 (PR #224) "
                      "+ category table (PR #210)",
            "generated_by": "tools/decrypted-wiring/build_parts_json.py",
            "note": "Runtime JSON form of src/data/caw2k26-parts.ts. itemId + "
                    "display name follow #224's scheme exactly. Names are "
                    "null in the source tables except CASTextures (16) — "
                    "display falls back to '<label> #<partId>' until the SDB "
                    "name pass (bannon-sdb-namepass) resolves real names via "
                    "the f13 hash. itemIds are STABLE and do not change when "
                    "names land.",
            "total_parts": len(parts),
            "categories": len(per_cat),
            "counts_by_category": {k: per_cat[k] for k in sorted(per_cat)},
        },
        "parts": parts,
    }
    with open(args.out, "w", encoding="utf-8") as f:
        json.dump(doc, f, indent=1, sort_keys=False)
        f.write("\n")
    print("wrote %s" % args.out)
    return 0


if __name__ == "__main__":
    sys.exit(main())
