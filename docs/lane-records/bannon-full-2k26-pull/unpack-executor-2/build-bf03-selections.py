#!/usr/bin/env python3
"""Build bf03 remainder selections (lane k3).

Compares the bf03 catalog (7,800 entries) against the on-disk subset
list (3,521 files) and emits per-type selection JSONs in the
{"files": [...]} format cak-extract-plan.js expects (exact-name match
against the CAK's live file list).

Outputs (workdir):
  sel-bf03-clips.json, sel-bf03-mcds.json, sel-bf03-jsfb.json,
  sel-bf03-tex.json, sel-bf03-rest.json
  bf03-remainder-report.json  (counts + bytes per type + unpullable list)
"""
import gzip
import json
import os
from collections import Counter, defaultdict

WORKDIR = os.path.dirname(os.path.abspath(__file__))
CATALOG = "/home/hatch/workspace/bannon-full-2k26-pull/models/bakedfile03-catalog.json.gz"
ONDISK = os.path.join(WORKDIR, "k3-bf03-ondisk.txt")

with gzip.open(CATALOG, "rt") as f:
    catalog = json.load(f)
print(f"catalog entries: {len(catalog)}")

ondisk = set()
with open(ONDISK) as f:
    for line in f:
        line = line.strip()
        if line:
            ondisk.add(line)
print(f"on-disk files: {len(ondisk)}")

# Catalog name -> entry (only name-resolved entries have real paths)
by_name = {}
for e in catalog:
    if e.get("nameResolved"):
        by_name[e["name"]] = e

# On-disk files that match no catalog name (derived files, e.g. .dds conversions)
unmatched_disk = sorted(p for p in ondisk if p not in by_name)
print(f"on-disk files matching NO catalog name: {len(unmatched_disk)}")
for p in unmatched_disk[:20]:
    print("  disk-only:", p)

# Remainder: catalog entries not on disk
remainder = [e for e in catalog if e.get("nameResolved") and e["name"] not in ondisk]
print(f"remainder (name-resolved, not on disk): {len(remainder)}")
covered = len([e for e in catalog if e.get("nameResolved") and e["name"] in ondisk])
print(f"catalog entries covered on disk: {covered}")

# Unpullable remainder: extractable=false (external references etc.)
unpullable = [e for e in remainder if e.get("extractable") is False]
pullable = [e for e in remainder if e.get("extractable") is not False]
print(f"pullable remainder: {len(pullable)}; unpullable (extractable=false): {len(unpullable)}")
for e in unpullable:
    print("  UNPULLABLE:", e["name"], "| availability:", e.get("availability"))

# Also: name-unresolved entries (the 19 external refs) — never pullable
unresolved = [e for e in catalog if not e.get("nameResolved")]
print(f"name-unresolved catalog entries: {len(unresolved)} "
      f"(extractable=false: {sum(1 for e in unresolved if e.get('extractable') is False)})")

# Split pullable remainder by extension
def ext(name):
    base = name.rsplit("/", 1)[-1]
    return base.rsplit(".", 1)[-1].lower() if "." in base else "(noext)"

groups = defaultdict(list)
for e in pullable:
    groups[ext(e["name"])].append(e["name"])

print("\npullable remainder by extension:")
tot_bytes = 0
for k in sorted(groups, key=lambda k: -len(groups[k])):
    b = sum(by_name[n]["expandedSize"] for n in groups[k])
    tot_bytes += b
    print(f"  .{k}: {len(groups[k])} files, {b:,} B ({b/1e6:.1f} MB)")
print(f"TOTAL pullable: {len(pullable)} files, {tot_bytes:,} B ({tot_bytes/1e9:.2f} GB)")

# Selection splits
selections = {
    "clips": ["clips"],
    "mcds": ["mcd"],
    "jsfb": ["jsfb"],
    "tex": ["tex"],
}
rest_exts = sorted(set(groups) - {"clips", "mcd", "jsfb", "tex"})
print("\nrest extensions:", rest_exts)

for sel_name, exts in selections.items():
    files = sorted(n for ex in exts for n in groups.get(ex, []))
    path = os.path.join(WORKDIR, f"sel-bf03-{sel_name}.json")
    with open(path, "w") as f:
        json.dump({"files": files}, f, indent=1)
    b = sum(by_name[n]["expandedSize"] for n in files)
    print(f"wrote {path}: {len(files)} files, {b:,} B")

rest_files = sorted(n for ex in rest_exts for n in groups.get(ex, []))
path = os.path.join(WORKDIR, "sel-bf03-rest.json")
with open(path, "w") as f:
    json.dump({"files": rest_files}, f, indent=1)
b = sum(by_name[n]["expandedSize"] for n in rest_files)
print(f"wrote {path}: {len(rest_files)} files, {b:,} B")

# Sanity: selections must partition the pullable remainder exactly
all_sel = set()
for sel_name in ("clips", "mcds", "jsfb", "tex", "rest"):
    with open(os.path.join(WORKDIR, f"sel-bf03-{sel_name}.json")) as f:
        all_sel |= set(json.load(f)["files"])
assert all_sel == set(e["name"] for e in pullable), "selection partition mismatch!"
assert len(all_sel) == len(pullable)
print("\nPARTITION CHECK OK: selections cover all pullable remainder, no dupes")

report = {
    "catalog_entries": len(catalog),
    "ondisk_files": len(ondisk),
    "ondisk_no_catalog_match": len(unmatched_disk),
    "ondisk_no_catalog_match_sample": unmatched_disk[:50],
    "covered": covered,
    "remainder_total": len(remainder),
    "pullable": len(pullable),
    "unpullable_remainder": [e["name"] for e in unpullable],
    "unresolved_entries": len(unresolved),
    "by_ext": {k: {"files": len(v), "bytes": sum(by_name[n]["expandedSize"] for n in v)}
               for k, v in sorted(groups.items())},
    "total_pullable_bytes": tot_bytes,
    "selections": {s: len(json.load(open(os.path.join(WORKDIR, f"sel-bf03-{s}.json")))["files"])
                   for s in ("clips", "mcds", "jsfb", "tex", "rest")},
}
with open(os.path.join(WORKDIR, "bf03-remainder-report.json"), "w") as f:
    json.dump(report, f, indent=1)
print("wrote bf03-remainder-report.json")
