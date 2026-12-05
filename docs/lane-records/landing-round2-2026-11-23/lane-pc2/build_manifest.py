#!/usr/bin/env python3
"""PC-2 manifest builder: intermediates-manifest.tsv + pc2.tsv push manifest
+ slices.json. Sources are the READY per-group lists from the inventory survey
(survey/round3/inventory/groups/PC2-*.tsv) — do not re-derive.

Order (per task): banks-neither + maps + top-level (+ manifest) FIRST, then
clips, then previews. Slices never cross subgroup boundaries.
"""
import hashlib, json, os

WS = os.path.expanduser("~/workspace")
BASE = os.path.join(WS, "landing-round2-2026-11-23")
LANE = os.path.join(BASE, "lane-pc2")
GROUPS = os.path.join(BASE, "survey/round3/inventory/groups")
AKI = os.path.join(WS, "preview-clips/aki-n64")
DEST = "teardown/aki-n64"

def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

# 1. Intermediates manifest (same format as the Drive lane's U6 manifest so the
#    Drive job can verify against the landed copy byte-for-byte).
im_dir = os.path.join(AKI, "intermediates")
im_files = sorted(os.path.relpath(os.path.join(r, f), im_dir)
                  for r, _, fs in os.walk(im_dir) for f in fs)
man_path = os.path.join(LANE, "intermediates-manifest.tsv")
with open(man_path, "w") as out:
    out.write("# U6-aki-n64-intermediates-manifest.tsv Drive manifest (generated 2026-11-24, round-3 drive lane)\n")
    out.write("# Source: ~/workspace/preview-clips/aki-n64/intermediates/\n")
    out.write("# Drive dest: Bannon/aki-n64-intermediates/ (mirror intermediates/ layout)\n")
    out.write("drive_path\tsize_bytes\tsha256\n")
    for rel in im_files:
        p = os.path.join(im_dir, rel)
        out.write(f"{rel}\t{os.path.getsize(p)}\t{sha256(p)}\n")
print(f"intermediates manifest: {len(im_files)} rows -> {man_path}")

# Diff vs the Drive lane's U6 manifest (cross-validation; do NOT silently
# overwrite on a diff — report it).
u6 = os.path.join(BASE, "lane-drive-round3/U6-aki-n64-intermediates-manifest.tsv")
a = open(man_path, "rb").read()
b = open(u6, "rb").read()
print(f"U6 cross-check: {'BYTE-IDENTICAL' if a == b else 'DIFFERS — investigate!'}")
if a != b:
    la, lb = a.decode().splitlines(), b.decode().splitlines()
    print(f"  mine: {len(la)} lines, U6: {len(lb)} lines")
    sa, sb = set(la), set(lb)
    print(f"  only in mine: {len(sa - sb)}, only in U6: {len(sb - sa)}")
    for r in sorted(sa - sb)[:5]:
        print(f"    mine-only: {r[:120]}")
    for r in sorted(sb - sa)[:5]:
        print(f"    U6-only: {r[:120]}")

# 2. Push manifest: src TAB dest TAB bytes, from the ready per-group lists.
order = ["PC2-banks.tsv", "PC2-maps.tsv", "PC2-toplevel.tsv",
         "PC2-clips.tsv", "PC2-previews.tsv"]
rows = []
counts = {}
for g in order:
    n = 0
    for line in open(os.path.join(GROUPS, g)):
        line = line.rstrip("\n")
        if not line:
            continue
        src, dest, size = line.split("\t")
        rows.append((src, dest, int(size)))
        n += 1
    counts[g] = n
    print(f"  {g}: {n} files")
# The manifest itself lands with the top-level slice (after the 18 top-level
# rows, before clips). Insert at position len(banks)+len(maps)+len(toplevel).
insert_at = counts["PC2-banks.tsv"] + counts["PC2-maps.tsv"] + counts["PC2-toplevel.tsv"]
man_rel = "landing-round2-2026-11-23/lane-pc2/intermediates-manifest.tsv"
rows.insert(insert_at, (man_rel, f"{DEST}/intermediates-manifest.tsv",
                        os.path.getsize(man_path)))
print(f"  intermediates-manifest.tsv: 1 file (inserted at row {insert_at})")

total_bytes = sum(r[2] for r in rows)
with open(os.path.join(LANE, "pc2.tsv"), "w") as out:
    for src, dest, size in rows:
        out.write(f"{src}\t{dest}\t{size}\n")
print(f"pc2.tsv: {len(rows)} rows, {total_bytes} bytes ({total_bytes/1e6:.1f} MB)")

# Sanity: no intermediates/ files, no previews-proof/, no banks in-WH subset
# (lists are the neither-subsets), no .pyc, no duplicate dests, all srcs exist.
assert all("/intermediates/" not in s and "/previews-proof/" not in s
           for s, _, _ in rows), "excluded dir leaked in"
assert all(not s.endswith(".pyc") for s, _, _ in rows), ".pyc leaked in"
assert len({d for _, d, _ in rows}) == len(rows), "duplicate dests"
missing = [s for s, _, _ in rows if not os.path.isfile(os.path.join(WS, s))]
assert not missing, f"missing srcs: {missing[:5]}"
print("sanity OK: no intermediates/ files, no proof dupes, no .pyc, "
      "no duplicate dests, all srcs on disk")

# 3. Slices ~1,000 files each (banks 6x~959, small 1x30, clips 13x~955,
#    previews 9x~998): 4 slices fit a 4,300-call usable window, and shorter
#    runs reduce SIGTERM exposure. est_calls = files + 15 (flat dirs: few
#    tree POSTs + commit/ref overhead).
slices = []
def add_slices(subgroup, start, total, n_slices, label):
    base, rem = divmod(total, n_slices)
    off = start
    for i in range(n_slices):
        n = base + (1 if i < rem else 0)
        sid = f"s{len(slices)+1:02d}"
        slices.append({
            "id": sid, "subgroup": subgroup, "start": off, "end": off + n,
            "files": n,
            "bytes": sum(r[2] for r in rows[off:off+n]),
            "est_calls": n + 15,
            "message": (f"Round 3 PC-2 [{sid}]: land aki-n64/{label} "
                        f"files {off-start+1}-{off-start+n} of {total} ({n} files)"),
        })
        off += n

nb = counts["PC2-banks.tsv"]
ns = counts["PC2-maps.tsv"] + counts["PC2-toplevel.tsv"] + 1  # + manifest
nc = counts["PC2-clips.tsv"]
np_ = counts["PC2-previews.tsv"]
add_slices("banks", 0, nb, 6, "banks")
add_slices("small", nb, ns, 1, "maps+top-level+manifest")
add_slices("clips", nb + ns, nc, 13, "clips")
add_slices("previews", nb + ns + nc, np_, 9, "previews")
assert slices[-1]["end"] == len(rows), "slice coverage gap"
with open(os.path.join(LANE, "slices.json"), "w") as f:
    json.dump(slices, f, indent=1)
tot_calls = sum(s["est_calls"] for s in slices)
print(f"slices.json: {len(slices)} slices, est total {tot_calls} calls")
for s in slices:
    print(f"  {s['id']} {s['subgroup']:9s} {s['files']:5d} files  ~{s['est_calls']} calls")
