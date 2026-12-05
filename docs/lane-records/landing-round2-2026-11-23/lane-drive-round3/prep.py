#!/usr/bin/env python3
"""Round-3 Drive-uploads lane: verify sources vs manifests, generate manifests, pack U1 slices."""
import hashlib, json, os, random, sys

WD = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-drive-round3")
WS = os.path.expanduser("~/workspace")
SURVEY = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey")
LOG = open(os.path.join(WD, "prep.log"), "w")

def log(*a):
    s = " ".join(str(x) for x in a)
    print(s, flush=True); LOG.write(s + "\n"); LOG.flush()

def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def read_manifest_tsv(path):
    rows = []
    for line in open(path, encoding="utf-8", errors="replace"):
        if line.startswith("#") or not line.strip():
            continue
        parts = line.rstrip("\n").split("\t")
        rows.append(parts)
    return rows  # first row is header

def check_bad_names(paths, label):
    bad = []
    for p in paths:
        name = os.path.basename(p)
        if any(ord(c) < 32 for c in name) or name != name.strip() or name.endswith("."):
            bad.append(p)
    # case-insensitive dupes in same dir
    seen = {}
    dupes = []
    for p in paths:
        key = (os.path.dirname(p).lower(), os.path.basename(p).lower())
        if key in seen and seen[key] != p:
            dupes.append((seen[key], p))
        seen[key] = p
    log(f"  [{label}] bad names: {len(bad)} {bad[:5]}")
    log(f"  [{label}] case-dupe pairs: {len(dupes)} {dupes[:5]}")
    return bad, dupes

# ---------------- U1: pwm-free vs repo manifest ----------------
log("== U1 pwm-free ==")
rows = read_manifest_tsv(os.path.join(WD, "pwm-free-manifest-repo.tsv"))
header, data = rows[0], rows[1:]
log(f"  manifest rows: {len(data)} (header: {header})")
base = os.path.join(WS, "joemashups-pull")
missing, sizemis = [], []
total = 0
files = []  # (rel_to_joemashups, size, sha)
for r in data:
    rel, size, sha = r[0], int(r[1]), r[2]
    p = os.path.join(base, rel)
    if not os.path.isfile(p):
        missing.append(rel); continue
    st = os.path.getsize(p)
    if st != size:
        sizemis.append((rel, size, st))
    total += size
    files.append((rel, size, sha))
log(f"  present: {len(files)}/{len(data)}  missing: {missing[:5]}  size-mismatch: {sizemis[:5]}")
log(f"  total bytes: {total} (expect 11105697383)")
# sha256 spot-check: 10 largest + 15 random
by_size = sorted(files, key=lambda x: -x[1])
sample = by_size[:10] + random.Random(42).sample(files, 15)
bad_hash = []
for rel, size, sha in sample:
    got = sha256(os.path.join(base, rel))
    if got != sha:
        bad_hash.append(rel)
    else:
        log(f"  sha OK: {size} {rel}")
log(f"  spot-check: {len(sample)-len(bad_hash)}/{len(sample)} OK; bad: {bad_hash}")

# slice packing: greedy first-fit-decreasing, cap 3.6 GiB, dest-relative paths
CAP = int(3.6 * (1 << 30))
slices = []  # list of (bytes, [(dest_rel, src_abs)])
def dest_rel(rel):
    # sources/pwm-free/X -> X ; sources/perry-saturn-.../RAR -> RAR (root)
    if rel.startswith("sources/pwm-free/"):
        return rel[len("sources/pwm-free/"):]
    return os.path.basename(rel)
for rel, size, sha in by_size:
    d = dest_rel(rel)
    placed = False
    for s in slices:
        if s[0] + size <= CAP:
            s[0] += size; s[1].append((d, os.path.join(base, rel))); placed = True; break
    if not placed:
        slices.append([size, [(d, os.path.join(base, rel))]])
log(f"  slices: {len(slices)}")
for i, (b, items) in enumerate(slices):
    log(f"    slice {i}: {len(items)} files, {b} B ({b/2**30:.2f} GiB)")
    # rsync --files-from list: paths relative to pwm-free/ root won't cover the RAR.
    # Instead write two lists: pwm-free-relative paths + rar flag.
    with open(os.path.join(WD, f"u1-slice{i}.lst"), "w") as f:
        for d, src in items:
            f.write(d + "\n")
    json.dump({"bytes": b, "files": [d for d, _ in items]},
              open(os.path.join(WD, f"u1-slice{i}.json"), "w"))
check_bad_names([d for _, items in slices for d, _ in items], "U1")

# ---------------- U2: gallery-anim ----------------
log("== U2 gallery-anim ==")
rows = read_manifest_tsv(os.path.join(SURVEY, "gallery-anim/manifest.tsv"))
drive_rows = [r for r in rows[1:] if len(r) > 4 and r[4] == "drive"]
log(f"  drive rows: {len(drive_rows)}")
missing, sizemis, hashmis = [], [], []
total = 0
man_lines = ["# U2 gallery-anim Drive manifest (generated 2026-11-24, round-3 drive lane)",
             "# Source: ~/workspace/{anim-perfect-rigs,anim-real-models,nakamura-side-by-side,vpw2-hidden25-renders}/",
             "# Drive dest: Bannon/gallery-anim-drive/ (mirror local paths)",
             "drive_path\tsize_bytes\tsha256"]
rsync_list = []
for r in drive_rows:
    rel, size, sha = r[0], int(r[1]), r[2]
    p = os.path.join(WS, rel)
    if not os.path.isfile(p):
        missing.append(rel); continue
    st = os.path.getsize(p)
    if st != size:
        sizemis.append((rel, size, st)); continue
    got = sha256(p)
    if got != sha:
        hashmis.append(rel); continue
    total += size
    man_lines.append(f"{rel}\t{size}\t{got}")
    rsync_list.append(rel)
log(f"  verified: {len(rsync_list)}/{len(drive_rows)}  missing: {missing[:5]}  size-mismatch: {sizemis[:5]}  hash-mismatch: {hashmis[:5]}")
log(f"  total bytes: {total} (expect 460559149)")
open(os.path.join(WD, "U2-gallery-anim-manifest.tsv"), "w").write("\n".join(man_lines) + "\n")
open(os.path.join(WD, "u2-files.lst"), "w").write("\n".join(rsync_list) + "\n")
check_bad_names(rsync_list, "U2")

# ---------------- U3: KoC2 renders vs repo manifest ----------------
log("== U3 creator-koc2-renders ==")
rows = read_manifest_tsv(os.path.join(WD, "g5-DRIVE-MANIFEST-repo.tsv"))
data = rows[1:]
log(f"  manifest rows: {len(data)}")
base3 = os.path.join(WS, "creator-koc2-renders")
missing, sizemis, hashmis = [], [], []
total = 0
for r in data:
    rel, size, sha = r[0], int(r[1]), r[2]
    p = os.path.join(base3, rel)
    if not os.path.isfile(p):
        missing.append(rel); continue
    st = os.path.getsize(p)
    if st != size:
        sizemis.append((rel, size, st)); continue
    got = sha256(p)
    if got != sha:
        hashmis.append(rel); continue
    total += size
log(f"  verified: {len(data)-len(missing)-len(sizemis)-len(hashmis)}/{len(data)}  missing: {missing[:5]}  size-mismatch: {sizemis[:5]}  hash-mismatch: {hashmis[:5]}")
log(f"  total bytes: {total} (expect 304560923)")
check_bad_names([r[0] for r in data], "U3")

# ---------------- U4: games ----------------
log("== U4 games ==")
rows = read_manifest_tsv(os.path.join(SURVEY, "games/manifest.tsv"))
drive_rows = [r for r in rows[1:] if len(r) > 4 and r[4] == "drive"]
log(f"  drive rows: {len(drive_rows)}")
TWIN_SKIP = "no-mercy-reextract/run/WWF No Mercy (USA) (Rev-A).z64"  # twin of no-mercy-rom/...z64 (sha fc561fce...)
SHARED_U5 = {"no-mercy-rom/no-mercy-rev-a.zip",
             "vpw2-english-complete/vpw2-english-beta3.zip",
             "vpw2-english-complete/vpw2-english-complete.zip"}
man_lines = ["# U4 games Drive manifest (generated 2026-11-24, round-3 drive lane)",
             "# Source: ~/workspace/{koc2-english,no-mercy-rom,no-mercy-reextract,vpw2-english-complete}/",
             "# Drive dest: Bannon/games-drive/ (mirror local paths)",
             "# DEDUPES (uploaded once, recorded here):",
             "#  - no-mercy-reextract/run/WWF No Mercy (USA) (Rev-A).z64 is byte-identical (sha256 fc561fce443010b114cc8ea41226772b7b2a2d33055be163fad91ac9c3b096cb) to no-mercy-rom/WWF No Mercy (USA) (Rev-A).z64 — uploaded once as the no-mercy-rom/ copy (33,554,432 B saved).",
             "#  - no-mercy-rom/no-mercy-rev-a.zip, vpw2-english-complete/vpw2-english-beta3.zip, vpw2-english-complete/vpw2-english-complete.zip are byte-identical to files in Bannon/arcade-roms/ (U5) — uploaded once there (77,754,283 B saved).",
             "drive_path\tsize_bytes\tsha256\tstatus"]
total = 0; upload = []
for r in drive_rows:
    rel, size, sha = r[0], int(r[1]), r[2]
    p = os.path.join(WS, rel)
    ok = os.path.isfile(p) and os.path.getsize(p) == size and sha256(p) == sha
    if not ok:
        log(f"  !! VERIFY FAIL: {rel}"); continue
    if rel == TWIN_SKIP:
        man_lines.append(f"{rel}\t{size}\t{sha}\tdeduped-twin-of:no-mercy-rom/WWF No Mercy (USA) (Rev-A).z64")
    elif rel in SHARED_U5:
        man_lines.append(f"{rel}\t{size}\t{sha}\tdeduped-to:Bannon/arcade-roms/{os.path.basename(rel)}")
    else:
        man_lines.append(f"{rel}\t{size}\t{sha}\tuploaded")
        total += size; upload.append(rel)
log(f"  upload: {len(upload)} files, {total} B (expect 9 files / 607121634 B)")
open(os.path.join(WD, "U4-games-manifest.tsv"), "w").write("\n".join(man_lines) + "\n")
open(os.path.join(WD, "u4-files.lst"), "w").write("\n".join(upload) + "\n")
check_bad_names(upload, "U4")

# ---------------- U5: roms manifest from roms.sha256 ----------------
log("== U5 roms ==")
man_lines = ["# U5 arcade-roms Drive manifest (generated 2026-11-24, round-3 drive lane)",
             "# Source: Oracle VM /var/www/arcade/roms/ (hashes from round-3 S4 survey roms.sha256, computed on the VM)",
             "# Drive dest: Bannon/arcade-roms/",
             "drive_path\tsize_bytes\tsha256"]
total = 0; n = 0
for line in open(os.path.join(SURVEY, "round3/vm-drive/roms.sha256")):
    sha, size, name = line.rstrip("\n").split("\t")
    man_lines.append(f"{name}\t{size}\t{sha}")
    total += int(size); n += 1
log(f"  rows: {n}  total bytes: {total} (expect 14 / 1806907389)")
open(os.path.join(WD, "U5-arcade-roms-manifest.tsv"), "w").write("\n".join(man_lines) + "\n")

# ---------------- U6/U7: intermediates ----------------
def walk_manifest(subdir, dest, fname):
    log(f"== {fname} ==")
    root = os.path.join(WS, "preview-clips", subdir)
    entries = []
    for dp, dn, fn in os.walk(root):
        dn.sort()
        for f in sorted(fn):
            p = os.path.join(dp, f)
            rel = os.path.relpath(p, root)
            entries.append((rel, p))
    man = [f"# {fname} Drive manifest (generated 2026-11-24, round-3 drive lane)",
           f"# Source: ~/workspace/preview-clips/{subdir}/",
           f"# Drive dest: Bannon/{dest}/ (mirror intermediates/ layout)",
           "drive_path\tsize_bytes\tsha256"]
    total = 0
    for rel, p in entries:
        size = os.path.getsize(p)
        man.append(f"{rel}\t{size}\t{sha256(p)}")
        total += size
    log(f"  files: {len(entries)}  total bytes: {total}")
    open(os.path.join(WD, fname), "w").write("\n".join(man) + "\n")
    check_bad_names([e[0] for e in entries], fname)

walk_manifest("aki-n64/intermediates", "aki-n64-intermediates", "U6-aki-n64-intermediates-manifest.tsv")
walk_manifest("urban-reign/intermediates", "urban-reign-intermediates", "U7-urban-reign-intermediates-manifest.tsv")

log("PREP DONE")
LOG.close()
