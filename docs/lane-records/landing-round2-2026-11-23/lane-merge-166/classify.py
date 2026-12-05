#!/usr/bin/env python3
"""Classify every #166 diff file vs main + web-upgrade trees (local only)."""
import json, collections

def load_tree(fn):
    with open(fn) as f:
        d = json.load(f)
    assert d.get("truncated") in (False, None), f"{fn} TRUNCATED"
    return {e["path"]: e for e in d["tree"] if e["type"] == "blob"}

def load_subtree(fn, prefix):
    with open(fn) as f:
        d = json.load(f)
    assert d.get("truncated") in (False, None), f"{fn} TRUNCATED"
    return {prefix + "/" + e["path"]: e for e in d["tree"] if e["type"] == "blob"}

arc = load_tree("tree-arcade.json")
base = load_tree("tree-mergebase.json")
diff = json.load(open("diffset.json"))

main = {}
for d in ("arcade", "docs", "moveset-creator", "tools"):
    main.update(load_subtree(f"tree-main-{d}.json", d))
webup = {}
for d in ("arcade", "docs", "moveset-creator", "tools"):
    webup.update(load_subtree(f"tree-webup-{d}.json", d))

print(f"main blobs (4 touched dirs): {len(main)}  webup blobs: {len(webup)}")

rows = []  # (path, kind, size, cls, note)
counts = collections.Counter()
bytes_ = collections.Counter()
for kind in ("added", "modified", "deleted"):
    for p in diff[kind]:
        a = arc.get(p)
        size = a.get("size", 0) if a else 0
        b = base.get(p)
        m = main.get(p)
        w = webup.get(p)
        if kind == "deleted":
            cls, note = "DELETED-IN-166", ""
        elif m is not None and m["sha"] == a["sha"]:
            cls, note = "ALREADY-ON-MAIN", ""
        elif m is not None and m["sha"] != a["sha"]:
            if kind == "added":
                cls, note = "CONFLICTING", "both-added, different blob"
            else:
                if b is not None and m["sha"] == b["sha"]:
                    cls, note = "CLEAN-APPLY", "main untouched since merge-base"
                else:
                    cls, note = "CONFLICTING", "both-modified, different blob"
        elif w is not None and w["sha"] == a["sha"]:
            cls, note = "ON-WEB-UPGRADE-ONLY", ""
        elif w is not None and w["sha"] != a["sha"]:
            cls, note = "WEBUP-DIFFERS", "web-upgrade has a different version"
        else:
            cls, note = "ARCADE-ONLY", ""
        rows.append((p, kind, size, cls, note))
        counts[cls] += 1
        bytes_[cls] += size

print("\nCLASS COUNTS (files / bytes):")
for cls, n in counts.most_common():
    print(f"  {cls}: {n} files, {bytes_[cls]/1e6:.1f} MB")
print(f"  TOTAL: {sum(counts.values())} files, {sum(bytes_.values())/1e6:.1f} MB")

# breakdown of each class by top-level dir
for cls in sorted(counts):
    c = collections.Counter(p.split("/")[0] for p, k, s, cl, n in rows if cl == cls)
    print(f"\n{cls} by top dir: {dict(c.most_common())}")

# the interesting small classes in full
for cls in ("CONFLICTING", "CLEAN-APPLY", "WEBUP-DIFFERS", "ALREADY-ON-MAIN"):
    print(f"\n=== {cls} ({counts[cls]}) ===")
    for p, k, s, cl, n in sorted(rows):
        if cl == cls:
            print(f"  {k:8} {s:>10,} B  {p}  {n}")

with open("classification.json", "w") as f:
    json.dump([{"path": p, "kind": k, "size": s, "class": cl, "note": n} for p, k, s, cl, n in rows], f)

# top 30 diff files by size
print("\n=== TOP 30 DIFF FILES BY SIZE ===")
for p, k, s, cl, n in sorted(rows, key=lambda r: -r[2])[:30]:
    print(f"  {s:>12,} B  {cl:20} {p}")
