#!/usr/bin/env python3
"""L2 (hunts-docs) batch builder.

Reads the FRESH survey manifest (re-verified against moved heads), selects the
PR-1/2/3 (+moves-grok, staged) file sets with the task's hard exclusions,
validates every local file (exists, size, sha256), computes git blob SHAs,
checks each dest against the FRESH repo trees (must be absent; same-blob ->
skip; differs -> exclude + flag), generates the two Drive manifests, and
writes api_push.py batch TSVs (<=150 files each) + gitshas.json.
"""
import hashlib
import json
import os
import sys

WS = os.path.expanduser("~/workspace")
SURVEY = os.path.join(WS, "landing-round2-2026-11-23/survey/hunts-docs")
WORK = os.path.join(WS, "landing-round2-2026-11-23/lane-hunts-docs")
BATCH = os.path.join(WORK, "batches")
GEN = os.path.join(WORK, "generated")
os.makedirs(BATCH, exist_ok=True)
os.makedirs(GEN, exist_ok=True)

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

trees = json.load(open(os.path.join(SURVEY, "repo_trees.json")))["trees"]
wu_docs = trees["docs@web-upgrade"]["files"]          # dest -> blob sha
wa_docs = trees["docs@wrestling-arcade"]["files"]
assert trees["docs@web-upgrade"].get("truncated") is False
assert trees["docs@wrestling-arcade"].get("truncated") is False

def dest_of(r):
    d = r[3]
    if not d.startswith("Bannon:"):
        return ""  # no repo destination (sidecars etc.) — never selected
    return d[len("Bannon:"):].split("@")[0]

def blob_sha_of(path):
    size = os.path.getsize(path)
    h256 = hashlib.sha256()
    h1 = hashlib.sha1()
    h1.update(b"blob %d\0" % size)
    with open(path, "rb") as fh:
        for c in iter(lambda: fh.read(1 << 20), b""):
            h256.update(c)
            h1.update(c)
    return size, h256.hexdigest(), h1.hexdigest()

# --- selection ---
def is_sidecar(r):
    return (r[0].startswith("hall-nash-hunt/media-generation-")
            and r[0].endswith(".json"))

pr1 = [r for r in rows if r[4] == "missing" and (
    dest_of(r).startswith("docs/hunts/hall-nash-hunt/")
    or dest_of(r).startswith("docs/hunts/keychain-liger-hunt/")
    or dest_of(r).startswith("docs/hunts/newer-models-round2/")
    or dest_of(r).startswith("docs/joemashups-pull/"))]
pr1_sidecars = [r for r in pr1 if is_sidecar(r)]
pr1 = [r for r in pr1 if not is_sidecar(r)]

pr2 = [r for r in rows if r[4] == "missing" and (
    dest_of(r).startswith("docs/claude-handoff-pickup/")
    or dest_of(r).startswith("docs/research-notes/")
    or dest_of(r).startswith("docs/github-evaluation/")
    or dest_of(r).startswith("docs/gpu-inventory/")
    or dest_of(r).startswith("docs/predecoded-rule-rollout/")
    or dest_of(r).startswith("docs/predone-rule-repos/")
    or dest_of(r).startswith("docs/sourcing-rule-repos/"))]

pr3 = [r for r in rows if r[4] == "missing"
       and dest_of(r).startswith("docs/handoffs/push-record-359/")]

moves = [r for r in rows if r[4] == "missing" and (
    dest_of(r).startswith("docs/expanded-moves-pull/")
    or dest_of(r).startswith("docs/grok-declined-items/"))]

print(f"PR-1 hunts: {len(pr1)} (+{len(pr1_sidecars)} sidecars excluded)")
print(f"PR-2 reports: {len(pr2)}")
print(f"PR-3 handoffs: {len(pr3)}")
print(f"moves-grok (staged): {len(moves)}")
assert len(pr1) == 314, len(pr1)
assert len(pr2) == 360, len(pr2)
assert len(pr3) == 12, len(pr3)
assert len(moves) == 2007, len(moves)

# --- generate the two Drive manifests (PR-1) ---
pwm_rows = [r for r in rows if r[4] == "drive" and r[0].startswith("joemashups-pull/")]
gta_rows = [r for r in rows if r[4] == "drive" and r[0].startswith("gta-mods/")]
print(f"pwm-free/perry-saturn drive rows: {len(pwm_rows)}; gta drive rows: {len(gta_rows)}")
assert len(pwm_rows) == 615, len(pwm_rows)
assert len(gta_rows) == 2, len(gta_rows)

pwm_path = os.path.join(GEN, "pwm-free-manifest.tsv")
with open(pwm_path, "w") as f:
    f.write("# pwm-free + perry-saturn Drive manifest\n")
    f.write("# Source: ~/workspace/joemashups-pull/ (614 pwm-free files, 10.34 GiB + 1 perry-saturn RAR, 74.8 MiB)\n")
    f.write("# The binaries live on the 5TB Google Drive (marquiswhitacre@gmail.com); this manifest is the repo record.\n")
    f.write("# 21 files exceed GitHub's 100 MB limit (largest 548 MB) — GitHub is impossible for the full set.\n")
    f.write("# Generated 2026-11-23 by landing lane L2 (round 2) from survey manifest sha256 values.\n")
    f.write("relative_path\tsize_bytes\tsha256\n")
    for r in sorted(pwm_rows, key=lambda r: r[0]):
        rel = r[0][len("joemashups-pull/"):]
        f.write(f"{rel}\t{r[1]}\t{r[2]}\n")

gta_path = os.path.join(GEN, "gta-mods-manifest.tsv")
with open(gta_path, "w") as f:
    f.write("# gta-mods Drive manifest\n")
    f.write("# Source: ~/workspace/gta-mods/ (2 GTA5 ped-mod RARs, 27.4 MiB)\n")
    f.write("# The binaries live on the 5TB Google Drive (marquiswhitacre@gmail.com); this manifest is the repo record.\n")
    f.write("# GitHub would fit (<100 MB each) but Drive keeps third-party mod binaries out of the repo.\n")
    f.write("# Generated 2026-11-23 by landing lane L2 (round 2) from survey manifest sha256 values.\n")
    f.write("relative_path\tsize_bytes\tsha256\n")
    for r in sorted(gta_rows, key=lambda r: r[0]):
        rel = r[0][len("gta-mods/"):]
        f.write(f"{rel}\t{r[1]}\t{r[2]}\n")
print(f"generated {pwm_path} + {gta_path}")

# --- validate + fresh-tree check ---
gitshas = {}
problems = []
skipped_same = []
excluded_differs = []

def process(rs, tree, label, extra=()):
    """Validate rows, check dests against the fresh tree. Returns file list
    of (src, dest, size) for api_push manifests. extra: (abs_src, dest)."""
    out = []
    seen = set()
    for r in rs:
        local, size, sha256, dest_field, status, note = r
        dest = dest_of(r)
        if dest in seen:
            problems.append(f"DUP DEST {dest} <- {local}")
        seen.add(dest)
        p = os.path.join(WS, local)
        if not os.path.isfile(p):
            problems.append(f"MISSING LOCAL {local}")
            continue
        got_size, got_sha256, blob = blob_sha_of(p)
        if got_size != int(size):
            problems.append(f"SIZE CHANGED {local}: manifest {size} disk {got_size}")
        if got_sha256 != sha256:
            problems.append(f"SHA256 MISMATCH {local}")
        if dest in tree:
            if tree[dest] == blob:
                skipped_same.append((label, dest, "already in repo, blob-identical"))
            else:
                excluded_differs.append((label, dest, "repo blob differs — excluded, needs review"))
            continue
        gitshas[dest] = blob
        out.append((local, dest, got_size))
    for abs_src, dest in extra:
        if dest in seen:
            problems.append(f"DUP DEST {dest} <- generated {abs_src}")
        seen.add(dest)
        got_size, _, blob = blob_sha_of(abs_src)
        if dest in tree:
            if tree[dest] == blob:
                skipped_same.append((label, dest, "already in repo, blob-identical"))
            else:
                excluded_differs.append((label, dest, "repo blob differs — excluded, needs review"))
            continue
        gitshas[dest] = blob
        out.append((abs_src, dest, got_size))
    return out

pr1_files = process(pr1, wu_docs, "PR-1", extra=[
    (pwm_path, "docs/joemashups-pull/pwm-free-manifest.tsv"),
    (gta_path, "docs/gta-mods-manifest.tsv"),
])
pr2_files = process(pr2, wu_docs, "PR-2")
pr3_files = process(pr3, wa_docs, "PR-3")
moves_files = process(moves, wu_docs, "moves-grok")

if problems:
    print("PROBLEMS:")
    for p in problems:
        print("  " + p)
    sys.exit(1)
print("validation: all local files exist, sizes + sha256 match, no dup dests")
print(f"skipped (already in repo, identical): {len(skipped_same)}")
for s in skipped_same:
    print("  SKIP", s)
print(f"excluded (repo blob differs): {len(excluded_differs)}")
for s in excluded_differs:
    print("  EXCLUDE", s)

# --- split into batches (<=150 files, <=30 MB) ---
def write_batches(prefix, files, splitter=None):
    """splitter: optional fn(file)->group key for named batches; else chunked."""
    made = []
    if splitter:
        groups = {}
        for fl in files:
            groups.setdefault(splitter(fl), []).append(fl)
        for name in sorted(groups):
            made.extend(chunk(prefix + "-" + name, sorted(groups[name], key=lambda x: x[1])))
    else:
        made.extend(chunk(prefix, sorted(files, key=lambda x: x[1])))
    return made

def chunk(name, files):
    made = []
    cur, cur_bytes = [], 0
    idx = 1
    def flush(chunk_files, n):
        path = os.path.join(BATCH, f"{name}{'-' + str(n) if n else ''}.tsv")
        total = sum(s for _, _, s in chunk_files)
        with open(path, "w") as f:
            for src, dest, size in chunk_files:
                f.write(f"{src}\t{dest}\t{size}\n")
        print(f"{os.path.basename(path)}: {len(chunk_files)} files, {total/1048576:.1f} MB")
        made.append(path)
    for fl in files:
        if cur and (len(cur) >= 150 or cur_bytes + fl[2] > 30 * 1048576):
            flush(cur, idx if len(files) > 150 or True else 0)
            idx += 1
            cur, cur_bytes = [], 0
        cur.append(fl)
        cur_bytes += fl[2]
    if cur:
        flush(cur, idx if idx > 1 else 0)
    return made

print("\n--- batches ---")
def pr1_group(fl):
    d = fl[1]
    if d.startswith("docs/hunts/hall-nash-hunt/"):
        return "hall-nash"
    if d.startswith("docs/hunts/keychain-liger-hunt/"):
        return "keychain"
    if d.startswith("docs/hunts/newer-models-round2/"):
        return "newer-models"
    return "joemashups"
pr1_batches = write_batches("h", pr1_files, pr1_group)

def pr2_group(fl):
    d = fl[1]
    if d.startswith("docs/claude-handoff-pickup/"):
        return "pickup"
    if d.startswith("docs/research-notes/"):
        return "research"
    if d.startswith("docs/predecoded-rule-rollout/"):
        return "predecoded"
    return "rest"
pr2_batches = write_batches("r", pr2_files, pr2_group)

pr3_batches = write_batches("p", pr3_files)

def moves_group(fl):
    d = fl[1]
    return "expanded" if d.startswith("docs/expanded-moves-pull/") else "grok"
moves_batches = write_batches("m", moves_files, moves_group)

with open(os.path.join(WORK, "gitshas.json"), "w") as f:
    json.dump(gitshas, f, indent=0, sort_keys=True)
print(f"\ngitshas.json: {len(gitshas)} entries")
for label, fl in (("PR-1", pr1_files), ("PR-2", pr2_files), ("PR-3", pr3_files),
                  ("moves", moves_files)):
    print(f"{label}: {len(fl)} files, {sum(s for _, _, s in fl)/1048576:.1f} MB")
json.dump({"pr1": pr1_batches, "pr2": pr2_batches, "pr3": pr3_batches,
           "moves": moves_batches},
          open(os.path.join(WORK, "batches.json"), "w"), indent=1)
print("batches.json written")
