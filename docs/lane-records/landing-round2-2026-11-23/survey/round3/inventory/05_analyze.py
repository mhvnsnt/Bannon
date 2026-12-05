#!/usr/bin/env python3
"""Round-3 inventory reconciliation — step 5: analyze verdicts (breakdowns,
anomaly details, PC-1 sub-status, NEW-file dest proposals)."""
import os, json
from collections import Counter, defaultdict

W = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/inventory")

verdicts = json.load(open(os.path.join(W, "verdicts.json")))
inv = {}
with open(os.path.expanduser("~/workspace/bannon-sweep-6/inventory/arcade.tsv")) as f:
    for line in f:
        parts = line.rstrip("\n").split("\t")
        p = parts[1][len("workspace/"):]
        inv[p] = int(parts[0])

# --- ALREADY-IN-REPO by branch ---
branch = Counter()
for p, (vd, dest, ev) in verdicts.items():
    if vd == "ALREADY-IN-REPO":
        # dest lists locations like Bannon@muse/wrestling-arcade:path; ...
        for loc in dest.split("; "):
            if "@" in loc:
                branch[loc.split(":")[0]] += 1
                break
print("== ALREADY-IN-REPO by first-listed branch ==")
for k, c in branch.most_common():
    print(f"  {k:45s} {c}")

# --- converted/ files that hit ALREADY-IN-REPO (PC-1 dupes) ---
print("\n== converted/ files ALREADY-IN-REPO (PC-1 byte-dupes) ==")
n = 0
for p, (vd, dest, ev) in sorted(verdicts.items()):
    if p.startswith("preview-clips/converted/") and vd == "ALREADY-IN-REPO":
        n += 1
        if n <= 10:
            print(f"  {p} -> {dest[:150]}")
print(f"  total: {n}")

# --- IN-FLIGHT-PC1 sub-status ---
print("\n== IN-FLIGHT-PC1 sub-status ==")
pc1 = Counter()
for p, (vd, dest, ev) in verdicts.items():
    if vd == "IN-FLIGHT-PC1":
        # dest: WH main:... [sXX/subgroup status]
        st = dest.rsplit("[", 1)[1].rstrip("]") if "[" in dest else "?"
        pc1[st] += 1
for k, c in sorted(pc1.items()):
    print(f"  {k:30s} {c}")

# --- anomalies detail ---
print("\n== anomalies (from anomalies.tsv) ==")
with open(os.path.join(W, "anomalies.tsv")) as f:
    print(f.read())

# --- LAND-GITHUB-NEW detail ---
print("== LAND-GITHUB-NEW files ==")
for p, (vd, dest, ev) in sorted(verdicts.items()):
    if vd == "LAND-GITHUB-NEW":
        print(f"  {p}  ({inv[p]} B)")

# --- LAND-GITHUB? detail ---
print("== LAND-GITHUB? files ==")
for p, (vd, dest, ev) in sorted(verdicts.items()):
    if vd == "LAND-GITHUB?":
        print(f"  {p}  ({inv[p]} B)  {dest}")

# --- HOLD detail ---
print("== HOLD files ==")
for p, (vd, dest, ev) in sorted(verdicts.items()):
    if vd.startswith("HOLD"):
        print(f"  {p}  ({inv[p]} B)  {dest[:100]}")

# --- SKIP breakdown by reason-prefix ---
print("\n== SKIP by reason ==")
sk = Counter()
skbytes = Counter()
for p, (vd, dest, ev) in verdicts.items():
    if vd == "SKIP":
        reason = dest.split(":")[0][:60]
        sk[reason] += 1
        skbytes[reason] += inv[p]
for k, c in sk.most_common():
    print(f"  {c:6d}  {skbytes[k]:12d} B  {k}")

# --- SKIP file listing by topdir ---
print("\n== SKIP by topdir ==")
skt = Counter()
for p, (vd, dest, ev) in verdicts.items():
    if vd == "SKIP":
        skt[p.split("/")[0] + "/" + (p.split("/")[1] if "/" in p else "")] += 1
for k, c in skt.most_common():
    print(f"  {c:6d}  {k}")

# --- app-copy differs: in inventory? verdicts? ---
print("\n== app-copy differs (12) — inventory presence + verdict ==")
ac = json.load(open(os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/remainder/appcopy_compare.json")))
for rel in ac["differs"]:
    p = f"preview-clips/app-copy/{rel}"
    if p in verdicts:
        print(f"  IN-INV {p}: {verdicts[p][0]} :: {verdicts[p][1][:120]}")
    else:
        print(f"  NOT-IN-INV {p} (not in arcade.tsv)")

# --- verdict x topdir matrix ---
print("\n== verdict x topdir ==")
mat = defaultdict(Counter)
for p, (vd, dest, ev) in verdicts.items():
    mat[p.split("/")[0]][vd] += 1
for top in sorted(mat):
    print(f"  {top:35s} " + ", ".join(f"{k}={v}" for k, v in sorted(mat[top].items())))

# --- MISSING check ---
miss = [p for p, (vd, _, _) in verdicts.items() if vd == "MISSING"]
print(f"\nMISSING: {len(miss)}")

# --- size-changed files (current size != inventory size) ---
hashes = {}
with open(os.path.join(W, "hashes.tsv")) as f:
    for line in f:
        p, size, sha, src = line.rstrip("\n").split("\t")
        hashes[p] = int(size)
changed = [(p, inv[p], hashes[p]) for p in inv if hashes.get(p) != inv[p]]
print(f"size-changed since sweep: {len(changed)}")
for p, a, b in changed[:20]:
    print(f"  {p}: inventory {a} -> now {b} :: {verdicts[p][0]}")
