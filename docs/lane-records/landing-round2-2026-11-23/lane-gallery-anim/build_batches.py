#!/usr/bin/env python3
"""Build api_push.py batch manifests from the S2 survey manifest.

Reads manifest.tsv fully, validates every GitHub-bound ('missing') row
(local file exists, size + sha256 match), splits into push batches,
and pre-computes git blob SHAs for post-push verification.
"""
import hashlib, json, os, sys

WS = os.path.expanduser("~/workspace")
SURVEY = os.path.join(WS, "landing-round2-2026-11-23/survey/gallery-anim")
WORK = os.path.join(WS, "landing-round2-2026-11-23/lane-gallery-anim")
BATCH = os.path.join(WORK, "batches")
os.makedirs(BATCH, exist_ok=True)

rows = []
with open(os.path.join(SURVEY, "manifest.tsv")) as f:
    header = f.readline().rstrip("\n").split("\t")
    assert header == ["local_path", "size_bytes", "sha256",
                      "recommended_destination", "status", "note"], header
    for ln, line in enumerate(f, 2):
        parts = line.rstrip("\n").split("\t")
        assert len(parts) == 6, f"line {ln}: {len(parts)} fields"
        rows.append(parts)
print(f"manifest rows: {len(rows)}")

missing = [r for r in rows if r[4] == "missing"]
print(f"missing (GitHub-bound): {len(missing)}")

# --- validate every missing row ---
problems = []
dests = {}
gitshas = {}  # dest -> git blob sha
for local, size, sha256, dest, status, note in missing:
    if dest == "UNCLASSIFIED" or dest.startswith(("DRIVE", "HOLD", "—")):
        problems.append(f"BAD DEST {dest} <- {local}")
        continue
    if dest in dests:
        problems.append(f"DUP DEST {dest} <- {local} and {dests[dest]}")
    dests[dest] = local
    p = os.path.join(WS, local)
    if not os.path.isfile(p):
        problems.append(f"MISSING LOCAL {local}")
        continue
    got_size = os.path.getsize(p)
    if got_size != int(size):
        problems.append(f"SIZE CHANGED {local}: manifest {size} disk {got_size}")
    h256 = hashlib.sha256(); h1 = hashlib.sha1()
    h1.update(b"blob %d\0" % got_size)
    with open(p, "rb") as fh:
        for c in iter(lambda: fh.read(1 << 20), b""):
            h256.update(c); h1.update(c)
    if h256.hexdigest() != sha256:
        problems.append(f"SHA256 MISMATCH {local}")
    gitshas[dest] = h1.hexdigest()

if problems:
    print("PROBLEMS:")
    for p in problems:
        print("  " + p)
    sys.exit(1)
print("validation: all local files exist, sizes + sha256 match, no dup dests")

# --- split into batches ---
def dest_of(r):
    return r[3]

def write_batch(name, rs):
    path = os.path.join(BATCH, name + ".tsv")
    total = sum(int(r[1]) for r in rs)
    with open(path, "w") as f:
        for local, size, sha256, dest, status, note in sorted(rs, key=lambda r: r[3]):
            f.write(f"{local}\t{dest}\t{size}\n")
    print(f"{name}: {len(rs)} files, {total/1048576:.1f} MB")
    return path

gallery = [r for r in missing if r[3].startswith("docs/gallery/")]
anim = [r for r in missing if not r[3].startswith("docs/gallery/")]
assert len(gallery) + len(anim) == len(missing)
print(f"gallery: {len(gallery)}, anim: {len(anim)}")
assert len(gallery) == 150, len(gallery)
assert len(anim) == 793, len(anim)

# PR-A batches
a1 = [r for r in gallery if r[3].startswith("docs/gallery/renders-src/")]
a2 = [r for r in gallery if r[3].startswith("docs/gallery/previews/")]
a3 = [r for r in gallery if r not in a1 and r not in a2]
write_batch("a1-renders-src", a1)
write_batch("a2-previews", a2)
write_batch("a3-rest", a3)

# PR-B batches
b1 = [r for r in anim if r[3].startswith("docs/evidence/anim-proof/")
      and (r[3].count("/") == 3 or "/checks/perfect-check/" in r[3]
           or "/checks/real-check/" in r[3] or "/checks/proof-check/" in r[3])]
rigs = [r for r in anim if "/rigs/" in r[3]]
ronye = [r for r in rigs if int(r[1]) > 20_000_000]
rigs_rest = [r for r in rigs if r not in ronye]
print(f"ronye big GLBs: {[(r[0], int(r[1])/1048576) for r in ronye]}")
b4 = [r for r in anim if r[3].startswith("tools/animation/anim-retarget/")]
b5 = [r for r in anim if r[3].startswith("docs/evidence/anim-proof/")
      and r not in b1 and r not in rigs]
b6 = [r for r in anim if r[3].startswith("docs/evidence/nakamura-sbs/")]
covered = set(id(r) for r in b1 + rigs + b4 + b5 + b6)
uncovered = [r for r in anim if id(r) not in covered]
if uncovered:
    print("UNCOVERED ANIM ROWS:")
    for r in uncovered:
        print("  ", r[0], "->", r[3])
    sys.exit(1)
write_batch("b1-videos-checks", b1)
write_batch("b2-ronye", ronye)
write_batch("b3-rigs-rest", rigs_rest)
write_batch("b4-retarget", b4)
write_batch("b5-evidence", b5)
write_batch("b6-nakamura", b6)

# --- save git blob SHAs for verification ---
with open(os.path.join(WORK, "gitshas.json"), "w") as f:
    json.dump(gitshas, f, indent=0, sort_keys=True)
print(f"gitshas.json: {len(gitshas)} entries")
print("TOTAL files:", len(missing),
      "TOTAL MB:", sum(int(r[1]) for r in missing) / 1048576)
