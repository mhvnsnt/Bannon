#!/usr/bin/env python3
"""Round-3 inventory reconciliation — step 1: load arcade.tsv + all survey
manifests, report join coverage (which inventory rows each manifest covers).
Read-only. No API calls."""
import csv, json, os
from collections import Counter, defaultdict

W = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/inventory")
BASE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey")
HOME = "/home/hatch"

def norm(p):
    """Normalize a workspace path: strip leading workspace/ or ~/workspace/."""
    p = p.strip()
    if p.startswith("/home/hatch/workspace/"):
        p = p[len("/home/hatch/workspace/"):]
    elif p.startswith("~/workspace/"):
        p = p[len("~/workspace/"):]
    elif p.startswith("workspace/"):
        p = p[len("workspace/"):]
    return p

# --- inventory ---
inv = {}  # normpath -> size
with open(os.path.expanduser("~/workspace/bannon-sweep-6/inventory/arcade.tsv")) as f:
    for line in f:
        parts = line.rstrip("\n").split("\t")
        size, path = parts[0], parts[1]
        inv[norm(path)] = int(size)
print(f"inventory rows: {len(inv)}")

def load_tsv(path, path_col, verdict_col=None, extra_cols=()):
    rows = {}
    with open(path, newline="") as f:
        r = csv.DictReader(f, delimiter="\t")
        for row in r:
            p = row.get(path_col)
            if not p or p.startswith("#") or p == "(repo-only)":
                continue
            rows[norm(p)] = row
    return rows

manifests = {}
manifests["creator"] = load_tsv(f"{BASE}/creator/manifest.tsv", "local_path")
manifests["games"] = load_tsv(f"{BASE}/games/manifest.tsv", "local_path")
manifests["hunts"] = load_tsv(f"{BASE}/hunts-docs/manifest.tsv", "local_path")
manifests["gallery"] = load_tsv(f"{BASE}/gallery-anim/manifest.tsv", "local_path")
manifests["s1hidden"] = load_tsv(f"{BASE}/round3/hidden/manifest.tsv", "src")
manifests["s2images"] = load_tsv(f"{BASE}/round3/images/manifest.tsv", "src_path")

# S3 remainder: group-level manifest + per-file neither lists
s3_groups = []
with open(f"{BASE}/round3/remainder/manifest.tsv", newline="") as f:
    r = csv.DictReader(f, delimiter="\t")
    for row in r:
        s3_groups.append(row)
with open(f"{BASE}/round3/remainder/aki_banks_neither.json") as f:
    banks_neither = json.load(f)
with open(f"{BASE}/round3/remainder/aki_previews_neither.json") as f:
    previews_neither = json.load(f)
print(f"aki_banks_neither: {len(banks_neither)} entries, sample: {banks_neither[:2]}")
print(f"aki_previews_neither: {len(previews_neither)} entries, sample: {previews_neither[:2]}")

# PC-1 lane manifest (converted/ -> WH dest, in push order)
pc1 = []
with open(os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc1/pc1.tsv")) as f:
    for line in f:
        src, dest, size = line.rstrip("\n").split("\t")
        pc1.append((norm(src), dest, int(size)))
print(f"pc1.tsv rows: {len(pc1)}")

# games _matched.json (repo locations for 'same' files)
with open(f"{BASE}/games/_matched.json") as f:
    matched = json.load(f)
print(f"games _matched.json type: {type(matched).__name__}, len: {len(matched)}")
if isinstance(matched, dict):
    k = next(iter(matched))
    print(f"  sample key: {k!r} -> {str(matched[k])[:300]}")
elif isinstance(matched, list) and matched:
    print(f"  sample: {str(matched[0])[:300]}")

# coverage report
for name, m in manifests.items():
    hit = sum(1 for p in inv if p in m)
    print(f"manifest {name:10s} rows={len(m):6d} inventory-hits={hit:6d}")

# S3 per-file lists coverage
bn = {norm(p) if isinstance(p, str) else norm(p.get("path", p.get("src", ""))) for p in banks_neither}
pv = {norm(p) if isinstance(p, str) else norm(p.get("path", p.get("src", ""))) for p in previews_neither}
print(f"banks-neither in inventory: {sum(1 for p in bn if p in inv)}/{len(bn)}")
print(f"previews-neither in inventory: {sum(1 for p in pv if p in inv)}/{len(pv)}")

pc1paths = {p for p, _, _ in pc1}
print(f"pc1 paths in inventory: {sum(1 for p in pc1paths if p in inv)}/{len(pc1paths)}")

# which inventory rows are covered by ANY per-file manifest?
covered = set()
for m in manifests.values():
    covered |= (set(m) & set(inv))
covered |= (bn & set(inv)) | (pv & set(inv)) | (pc1paths & set(inv))
print(f"inventory covered by >=1 per-file manifest/list: {len(covered)}/{len(inv)}")

uncovered = sorted(set(inv) - covered)
print(f"uncovered: {len(uncovered)}")
top = Counter(p.split("/")[0] + ("/" + p.split("/")[1] if "/" in p else "") for p in uncovered)
for k, v in top.most_common(40):
    print(f"  uncovered {k:60s} {v}")

# verdict distributions within covered rows (per manifest)
for name, m in manifests.items():
    vc = Counter()
    for p in inv:
        if p in m:
            row = m[p]
            v = row.get("status") or row.get("verdict") or row.get("action") or "?"
            if name == "games":
                v = f"{row.get('status')}/{row.get('action')}"
            vc[v] += 1
    print(f"--- {name} verdicts on inventory rows ---")
    for v, c in vc.most_common():
        print(f"    {v:40s} {c}")

json.dump({"covered": len(covered), "uncovered": len(uncovered)},
          open(f"{W}/coverage_summary.json", "w"), indent=1)
with open(f"{W}/uncovered_paths.txt", "w") as f:
    for p in uncovered:
        f.write(f"{inv[p]}\t{p}\n")
print("WROTE coverage_summary.json + uncovered_paths.txt")
