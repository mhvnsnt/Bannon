#!/usr/bin/env python3
"""Round-3 inventory reconciliation — step 7: per-group file lists
(api_push.py manifest format: src TAB dest TAB bytes) + detail breakdowns
for LANDING-PLAN.md."""
import os, json
from collections import Counter, defaultdict

W = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/inventory")
G = os.path.join(W, "groups")
os.makedirs(G, exist_ok=True)

verdicts = json.load(open(os.path.join(W, "verdicts.json")))
inv = {}
with open(os.path.expanduser("~/workspace/bannon-sweep-6/inventory/arcade.tsv")) as f:
    for line in f:
        parts = line.rstrip("\n").split("\t")
        inv[parts[1][len("workspace/"):]] = int(parts[0])

def emit(name, rows):
    """rows: list of (src_rel, dest_repo_path). Writes groups/<name>.tsv."""
    total = 0
    with open(os.path.join(G, f"{name}.tsv"), "w") as f:
        for src, dest in sorted(rows):
            b = inv[src]
            total += b
            f.write(f"{src}\t{dest}\t{b}\n")
    print(f"{name}: {len(rows)} files / {total} B")
    return len(rows), total

# --- PS2-REC: the 5 NEW files -> Bannon arcade docs/handoffs/ps2-player-push/
new = sorted(p for p, (v, _, _) in verdicts.items() if v == "LAND-GITHUB-NEW")
emit("PS2-REC", [(p, f"docs/handoffs/ps2-player-push/{os.path.basename(p)}") for p in new])

# --- PLANNED-PC2 subgroups -> WH main teardown/aki-n64/ ---
pc2 = sorted(p for p, (v, _, _) in verdicts.items() if v == "PLANNED-PC2")
def pc2_dest(p):
    rel = p[len("preview-clips/aki-n64/"):]
    return f"teardown/aki-n64/{rel}"
sub = defaultdict(list)
for p in pc2:
    rel = p[len("preview-clips/aki-n64/"):]
    if rel.startswith("clips/"):
        sub["PC2-clips"].append(p)
    elif rel.startswith("previews/"):
        sub["PC2-previews"].append(p)
    elif rel.startswith("banks/"):
        sub["PC2-banks"].append(p)
    elif rel.startswith("maps/"):
        sub["PC2-maps"].append(p)
    else:
        sub["PC2-toplevel"].append(p)
for name in ("PC2-clips", "PC2-previews", "PC2-banks", "PC2-maps", "PC2-toplevel"):
    emit(name, [(p, pc2_dest(p)) for p in sub[name]])

# --- LAND-DRIVE sets (Drive manifests; U6/U7 already exist in lane-drive-round3) ---
drv = sorted(p for p, (v, _, _) in verdicts.items() if v == "LAND-DRIVE")
d2 = [p for p in drv if p.startswith("preview-clips/aki-n64/intermediates/")]
d3 = [p for p in drv if p.startswith("preview-clips/urban-reign/intermediates/")]
emit("PC2D-intermediates-drive",
     [(p, f"Bannon/aki-n64-intermediates/{p[len('preview-clips/aki-n64/intermediates/'):]}") for p in d2])
emit("PC3D-intermediates-drive",
     [(p, f"Bannon/urban-reign-intermediates/{p[len('preview-clips/urban-reign/intermediates/'):]}") for p in d3])

# --- detail: main-map matches (any position) ---
main_hits = 0
with open(os.path.expanduser("~/workspace/bannon-sweep-6/inventory/repo_tree.tsv")) as f:
    main_shas = {line.split("\t")[0] for line in f}
hashes = {}
with open(os.path.join(W, "hashes.tsv")) as f:
    for line in f:
        p, size, sha, src = line.rstrip("\n").split("\t")
        hashes[p] = sha
for p, sha in hashes.items():
    if sha in main_shas:
        main_hits += 1
print(f"\ninventory files matching a Bannon-main blob (@74d6a41c): {main_hits}")
print("(expect 0: the sweep built arcade.tsv as NOT-in-main; any hit would be a sweep miss)")

# --- detail: the 2 push-staging SKIP files + other small SKIP sets ---
print("\n== push-staging SKIP files ==")
for p, (v, dest, ev) in sorted(verdicts.items()):
    if v == "SKIP" and "push-staging" in p:
        print(f"  {p} :: {dest[:120]}")
print("\n== godwithin-build SKIP files ==")
for p, (v, dest, ev) in sorted(verdicts.items()):
    if v == "SKIP" and p.startswith("godwithin-build/"):
        print(f"  {p} :: {dest[:120]}")
print("\n== ps2-arcade SKIP file ==")
for p, (v, dest, ev) in sorted(verdicts.items()):
    if v == "SKIP" and p.startswith("ps2-arcade/"):
        print(f"  {p} :: {dest[:120]}")
print("\n== urban-reign wh/ SKIP count + sample ==")
wh = [p for p, (v, _, _) in verdicts.items() if v == "SKIP" and p.startswith("preview-clips/urban-reign/wh/")]
print(f"  count: {len(wh)}")
for p in sorted(wh)[:5]:
    print(f"  {p}")
print("\n== aki-n64 SKIP composition ==")
ak = Counter()
for p, (v, dest, ev) in verdicts.items():
    if v == "SKIP" and p.startswith("preview-clips/aki-n64/"):
        rel = p[len("preview-clips/aki-n64/"):]
        ak[rel.split("/")[0]] += 1
print(f"  {dict(ak)}")
print("\n== moveside/sources SKIP composition (games reasons) ==")
import csv
games = {}
with open(os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/games/manifest.tsv"), newline="") as f:
    for row in csv.DictReader(f, delimiter="\t"):
        games[row["local_path"]] = row
ms = Counter()
for p, (v, dest, ev) in verdicts.items():
    if v == "SKIP" and p.startswith("koc2-vpw2-moveside/sources/"):
        g = games.get(p, {})
        ms[f"{g.get('status')}/{g.get('action')}"] += 1
print(f"  {dict(ms)}")
print("\n== uvpw SKIP (26) — games reasons ==")
uv = Counter()
for p, (v, dest, ev) in verdicts.items():
    if v == "SKIP" and p.startswith("uvpw-reverse-engineering/"):
        g = games.get(p, {})
        uv[f"{g.get('status')}/{g.get('action')}"] += 1
print(f"  {dict(uv)}")
