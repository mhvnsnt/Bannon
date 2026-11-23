#!/usr/bin/env python3
"""Wave 2 — cutscene follow-up: numeric ID ranges/gaps, ListData/Sequences
names, and full listings for the odd-path clusters (MyCAREER Prototype +
PreviousYear, TBD arenas, 2K21 leftovers, Deprecated sets, test files).
"""
import gzip, json, re
from collections import Counter

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
cat = json.load(gzip.open(f"{BASE}/inputs/bakedfile01-catalog.json.gz", "rt"))
names = [r["name"] for r in cat]

# --- cutscene numeric ID analysis
cs = [n for n in names if n.startswith("Cutscene/")]
for sub in ("CaeAdvanced", "CutsceneAssembly", "Lights", "ListData", "Sequences"):
    sub_names = [n for n in cs if n.startswith(f"Cutscene/{sub}/")]
    ids = []
    nonnum = []
    for n in sub_names:
        leaf = n.rsplit("/", 1)[-1].rsplit(".", 1)[0]
        # strip common prefixes like lightObjects
        m = re.search(r"(\d+)", leaf)
        if m and leaf.replace(m.group(1), "").strip("_") in ("", "lightObjects"):
            ids.append(int(m.group(1)))
        else:
            nonnum.append(n)
    ids = sorted(set(ids))
    gaps = []
    if ids:
        full = set(range(ids[0], ids[-1] + 1))
        gaps = sorted(full - set(ids))
    print(f"{sub}: files={len(sub_names)} numeric_ids={len(ids)} "
          f"range={ids[0] if ids else None}-{ids[-1] if ids else None} "
          f"gaps={len(gaps)}" + (f" gap_samples={gaps[:20]}" if gaps else ""))
    if nonnum:
        print(f"  non-numeric names ({len(nonnum)}): {nonnum[:10]}")

print("\nCutscene root files:")
for n in cs:
    if n.count("/") == 1:
        print("  ", n)
print("\nCutscene/ListData files:")
for n in sorted(n for n in cs if n.startswith("Cutscene/ListData/")):
    print("  ", n)
print("\nCutscene/Sequences files:")
for n in sorted(n for n in cs if n.startswith("Cutscene/Sequences/")):
    print("  ", n)

# --- odd-path clusters (full listings, capped)
def show(title, pred, cap=40):
    hits = sorted(n for n in names if pred(n))
    print(f"\n== {title}: {len(hits)} ==")
    for h in hits[:cap]:
        print("  ", h)
    if len(hits) > cap:
        print(f"  ... +{len(hits) - cap} more")

show("MyCAREER Prototype", lambda n: "MyCAREER/Prototype" in n)
show("MyCAREER PreviousYear", lambda n: "MyCAREER/PreviousYear" in n)
show("MyCAREER TestFiles", lambda n: "TestFiles" in n)
show("TBD paths", lambda n: "TBD" in n)
show("2K21 leftovers", lambda n: "2K21" in n)
show("2K20 leftovers", lambda n: "2K20" in n)
show("Deprecated", lambda n: "Deprecated" in n)
show("OLD arena parts", lambda n: "_OLD" in n)
show("Legacy", lambda n: "Legacy" in n)
show("test_anim / TestCAS", lambda n: "test_anim" in n.lower() or "TestCAS" in n)
show("debug menu / debug files", lambda n: "debug" in n.lower())

# filename-extension scan (from the name, not the type field)
exts = Counter(n.rsplit(".", 1)[-1].lower() if "." in n.rsplit("/", 1)[-1] else "<noext>"
               for n in names)
print("\nfilename extensions (rare ones):")
for e, c in sorted(exts.items(), key=lambda kv: kv[1]):
    if c <= 20:
        print(f"  .{e}: {c}")
        for n in names:
            if n.rsplit(".", 1)[-1].lower() == e and "." in n.rsplit("/", 1)[-1]:
                print(f"     {n}")
                if c > 10:
                    break
