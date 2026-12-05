#!/usr/bin/env python3
"""PC-3 manifest builder: intermediates-manifest.tsv + pc3.tsv push manifest.
Sources (from survey manifest.tsv, group PC-3):
  preview-clips/urban-reign/clips/      -> teardown/urban-reign/preview-clips/clips/
  preview-clips/urban-reign/previews/   -> teardown/urban-reign/preview-clips/previews/
  preview-clips/urban-reign/ top-level  -> teardown/urban-reign/preview-clips/
  preview-clips/urban-reign/shots/      -> teardown/urban-reign/preview-clips/shots/
  + generated intermediates-manifest.tsv -> teardown/urban-reign/preview-clips/intermediates-manifest.tsv
Excluded: wh/ (stale clone snapshot), intermediates/ files themselves (Drive-bound).
"""
import hashlib, os

WS = os.path.expanduser("~/workspace")
LANE = os.path.join(WS, "workspace/landing-round2-2026-11-23/lane-pc3") if False else os.path.expanduser(
    "~/workspace/landing-round2-2026-11-23/lane-pc3")
UR = os.path.join(WS, "preview-clips/urban-reign")
DEST = "teardown/urban-reign/preview-clips"

def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

# 1. Intermediates manifest (same format as the Drive lane's U7 manifest so the
#    Drive job can verify against the landed copy byte-for-byte).
im_dir = os.path.join(UR, "intermediates")
im_files = sorted(os.path.relpath(os.path.join(r, f), im_dir)
                  for r, _, fs in os.walk(im_dir) for f in fs)
man_path = os.path.join(LANE, "intermediates-manifest.tsv")
with open(man_path, "w") as out:
    out.write("# U7-urban-reign-intermediates-manifest.tsv Drive manifest (generated 2026-11-24, round-3 drive lane)\n")
    out.write("# Source: ~/workspace/preview-clips/urban-reign/intermediates/\n")
    out.write("# Drive dest: Bannon/urban-reign-intermediates/ (mirror intermediates/ layout)\n")
    out.write("drive_path\tsize_bytes\tsha256\n")
    for rel in im_files:
        p = os.path.join(im_dir, rel)
        out.write(f"{rel}\t{os.path.getsize(p)}\t{sha256(p)}\n")
print(f"intermediates manifest: {len(im_files)} rows -> {man_path}")

# Diff vs the Drive lane's U7 manifest (cross-validation).
u7 = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-drive-round3/U7-urban-reign-intermediates-manifest.tsv")
a = open(man_path, "rb").read()
b = open(u7, "rb").read()
print(f"U7 cross-check: {'BYTE-IDENTICAL' if a == b else 'DIFFERS — investigate!'}")

# 2. Push manifest: src TAB dest TAB bytes.
rows = []
def add_dir(sub, dest_sub):
    d = os.path.join(UR, sub)
    n = 0
    for r, _, fs in os.walk(d):
        for f in sorted(fs):
            p = os.path.join(r, f)
            rel = os.path.relpath(p, d)
            rows.append((p, f"{DEST}/{dest_sub}/{rel}".replace("\\", "/"), os.path.getsize(p)))
            n += 1
    print(f"  {sub}/: {n} files")
    return n

add_dir("clips", "clips")
add_dir("previews", "previews")
add_dir("shots", "shots")
# Top-level work product: files directly in urban-reign/ (no subdirs).
n = 0
for f in sorted(os.listdir(UR)):
    p = os.path.join(UR, f)
    if os.path.isfile(p):
        rows.append((p, f"{DEST}/{f}", os.path.getsize(p)))
        n += 1
print(f"  top-level: {n} files")
# The manifest itself.
rows.append((man_path, f"{DEST}/intermediates-manifest.tsv", os.path.getsize(man_path)))
print(f"  intermediates-manifest.tsv: 1 file")

total_bytes = sum(r[2] for r in rows)
with open(os.path.join(LANE, "pc3.tsv"), "w") as out:
    for src, dest, size in rows:
        out.write(f"{src}\t{dest}\t{size}\n")
print(f"pc3.tsv: {len(rows)} rows, {total_bytes} bytes ({total_bytes/1e6:.1f} MB)")
# Sanity: no wh/, no intermediates/ files, no .pyc, no duplicates.
assert all("/wh/" not in s and "/intermediates/" not in s for s, _, _ in rows), "excluded dir leaked in"
assert all(not s.endswith(".pyc") for s, _, _ in rows), ".pyc leaked in"
assert len({d for _, d, _ in rows}) == len(rows), "duplicate dests"
print("sanity OK: no wh/, no intermediates/ files, no .pyc, no duplicate dests")
