#!/usr/bin/env python3
"""Re-verify the #166 diff/classification against CURRENT heads (read-only).
Re-runs the scope lane's method with fresh fetches. Saves all raw JSON here.
Usage: python3 reverify.py
"""
import sys, json, collections
sys.path.insert(0, '.')
from pr166 import get, REPO

def save(name, obj):
    with open(name, "w") as f:
        json.dump(obj, f)

def blobs(tree_json):
    return {e["path"]: e for e in tree_json["tree"] if e["type"] == "blob"}

def fetch_tree(ref, label):
    d = get(f"/repos/{REPO}/git/trees/{ref}?recursive=1")
    print(f"{label}: sha={d['sha'][:12]} truncated={d.get('truncated')} entries={len(d.get('tree', []))}", flush=True)
    assert d.get("truncated") in (False, None), f"{label} TRUNCATED — cannot trust"
    return d

def fetch_root(ref, label):
    d = get(f"/repos/{REPO}/git/trees/{ref}")
    print(f"{label} root: sha={d['sha'][:12]} entries={len(d.get('tree', []))}", flush=True)
    return d

# 1. Current heads
main_ref = get(f"/repos/{REPO}/git/refs/heads/main")
arc_ref = get(f"/repos/{REPO}/git/refs/heads/muse/wrestling-arcade")
webup_ref = get(f"/repos/{REPO}/git/refs/heads/muse/web-upgrade")
main_head = main_ref["object"]["sha"]
arc_head = arc_ref["object"]["sha"]
webup_head = webup_ref["object"]["sha"]
print(f"main head:    {main_head}")
print(f"arcade head:  {arc_head}")
print(f"web-upgrade head: {webup_head}")
save("heads.json", {"main": main_head, "arcade": arc_head, "web-upgrade": webup_head})

# 2. Compare -> merge-base + ahead/behind
cmp = get(f"/repos/{REPO}/compare/{main_head}...{arc_head}")
mb = cmp["merge_base_commit"]["sha"]
print(f"merge-base:   {mb} (ahead={cmp['ahead_by']} behind={cmp['behind_by']} status={cmp['status']})")
save("compare.json", {"merge_base": mb, "ahead_by": cmp["ahead_by"],
                      "behind_by": cmp["behind_by"], "status": cmp["status"]})

# 3. Recursive trees: arcade + merge-base
arc_t = fetch_tree(arc_head, "arcade")
save("tree-arcade.json", arc_t)
mb_t = fetch_tree(mb, "merge-base")
save("tree-mergebase.json", mb_t)

# 4. Diffset: arcade vs merge-base
arc = blobs(arc_t)
base = blobs(mb_t)
added, modified, deleted = [], [], []
for p, e in arc.items():
    if p not in base:
        added.append(p)
    elif base[p]["sha"] != e["sha"]:
        modified.append(p)
for p in base:
    if p not in arc:
        deleted.append(p)
print(f"arcade blobs: {len(arc)}  merge-base blobs: {len(base)}")
print(f"ADDED: {len(added)}  MODIFIED: {len(modified)}  DELETED: {len(deleted)}  TOTAL: {len(added)+len(modified)+len(deleted)}")
save("diffset2.json", {"added": added, "modified": modified, "deleted": deleted})
touched = sorted({p.split("/")[0] for p in added + modified + deleted})
print("TOUCHED TOP DIRS:", touched)
save("touched-dirs2.json", touched)

# 5. Main + web-upgrade: root trees, then recursive subtrees for touched dirs present
def collect_side(ref, label):
    root = fetch_root(ref, f"{label}")
    save(f"tree-{label}-root.json", root)
    entries = {e["path"]: e for e in root["tree"]}
    side = {}
    for d in touched:
        e = entries.get(d)
        if e is None or e["type"] != "tree":
            print(f"  {label}: top dir {d}/ ABSENT")
            continue
        sub = fetch_tree(e["sha"], f"{label}/{d}")
        save(f"tree-{label}-{d}.json", sub)
        for p, b in blobs(sub).items():
            side[d + "/" + p] = b
    # root-level blobs (files with no slash) come from the root tree itself
    for e in root["tree"]:
        if e["type"] == "blob":
            side[e["path"]] = e
    print(f"{label}: {len(side)} blobs across touched dirs + root")
    return side

main = collect_side(main_head, "main")
webup = collect_side(webup_head, "webup")

# 6. Classify every diff file vs current main + web-upgrade
rows = []
counts = collections.Counter()
bytes_ = collections.Counter()
for kind in ("added", "modified", "deleted"):
    for p in {"added": added, "modified": modified, "deleted": deleted}[kind]:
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
        rows.append({"path": p, "kind": kind, "size": size, "class": cls, "note": note})
        counts[cls] += 1
        bytes_[cls] += size

print("\nCLASS COUNTS (files / bytes):")
for cls, n in counts.most_common():
    print(f"  {cls}: {n} files, {bytes_[cls]/1e6:.1f} MB")
print(f"  TOTAL: {sum(counts.values())} files, {sum(bytes_.values())/1e6:.1f} MB")
for cls in ("CONFLICTING", "CLEAN-APPLY", "WEBUP-DIFFERS", "ALREADY-ON-MAIN", "ON-WEB-UPGRADE-ONLY", "DELETED-IN-166"):
    lst = [r for r in rows if r["class"] == cls]
    if lst:
        print(f"\n=== {cls} ({len(lst)}) ===")
        for r in sorted(lst, key=lambda r: r["path"]):
            print(f"  {r['kind']:8} {r['size']:>10,} B  {r['path']}  {r['note']}")

# 7. Specific checks
hd = [p for p in added if p.startswith("docs/handoffs/round2-round3/")]
print(f"\nHandoff-docs additions (docs/handoffs/round2-round3/): {len(hd)}")
sp = [r for r in rows if r["path"].split("/")[0] in ("ts-spaces", "space-versions", "voices")]
print(f"Spaces files in diff: {len(sp)} classes={collections.Counter(r['class'] for r in sp)}")
save("classification2.json", rows)
with open("manifest2.tsv", "w") as f:
    f.write("path\tkind\tsize\tclass\tnote\n")
    for r in sorted(rows, key=lambda r: r["path"]):
        f.write(f"{r['path']}\t{r['kind']}\t{r['size']}\t{r['class']}\t{r['note']}\n")
print("\nSaved: heads.json compare.json tree-*.json diffset2.json classification2.json manifest2.tsv")
