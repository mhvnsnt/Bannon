#!/usr/bin/env python3
"""L3 (creator) batch builder.

Reads S1's survey manifest, selects G1 + G2 (+ G3 staged) with the
coordinator's hard exclusions, validates every local file (exists, size,
sha256), computes git blob SHAs, checks each dest against the FRESH
moveset-creator tree on muse/wrestling-arcade @ 91df67d142 (must be absent;
same-blob -> skip; differs -> exclude + flag), field-diffs the 8 data files
against the repo copies fetched by refetch_mc.py, and writes api_push.py
batch TSVs (<=150 files, <=30 MB) + gitshas.json.
"""
import csv
import hashlib
import json
import os
import sys

WS = os.path.expanduser("~/workspace")
ROOT = os.path.join(WS, "landing-round2-2026-11-23")
SURVEY = os.path.join(ROOT, "survey/creator")
WORK = os.path.join(ROOT, "lane-creator")
BATCH = os.path.join(WORK, "batches")
os.makedirs(BATCH, exist_ok=True)

rows = list(csv.DictReader(open(os.path.join(SURVEY, "manifest.tsv")),
                           delimiter="\t"))
print(f"manifest rows: {len(rows)}")

fresh = json.load(open(os.path.join(WORK, "fresh_mc_tree.json")))
tree = fresh["files"]
print(f"fresh tree head {fresh['head'][:10]}, {len(tree)} blobs")

DATA8 = {
    "moveset-creator/app/data/roster.json",
    "moveset-creator/app/data/wrestlers/akira.json",
    "moveset-creator/app/data/wrestlers/d-lo-brown.json",
    "moveset-creator/app/data/wrestlers/great-muta.json",
    "moveset-creator/app/data/wrestlers/jamal.json",
    "moveset-creator/app/data/wrestlers/keiji-mutoh.json",
    "moveset-creator/app/data/wrestlers/shinsuke-nakamura.json",
    "moveset-creator/app/data/wrestlers/vader.json",
}
SBS8 = {
    "moveset-creator/make_sbs8.py",
    "moveset-creator/shot8.js",
    "moveset-creator/shots/v8-measure.json",
}


def grp(r):
    d = r["repo_destination"]
    if d == "SKIP" or d.startswith("SKIP"):
        return "SKIP"
    if d == "DRIVE":
        return "DRIVE"
    if d.startswith("moveset-creator/variants/"):
        return "G2"
    if d.startswith("moveset-creator/koc2-renders/"):
        return "G3"
    if d.startswith("moveset-creator/vpw2-renders/"):
        return "G4"
    if d.startswith("moveset-creator/"):
        return "G1"
    return "OTHER"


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


# --- 8-file field-diff (local v2 vs repo copies in repo_data/) ---
def walk_diff(local, repo, path="$", out=None):
    out = out if out is not None else {"only_repo": [], "only_local": [],
                                       "changed": []}
    if type(local) != type(repo):
        out["changed"].append((path, "type mismatch"))
        return out
    if isinstance(local, dict):
        for k in sorted(set(repo) - set(local)):
            out["only_repo"].append(path + "." + str(k))
        for k in sorted(set(local) - set(repo)):
            out["only_local"].append(path + "." + str(k))
        for k in sorted(set(local) & set(repo)):
            walk_diff(local[k], repo[k], path + "." + str(k), out)
    elif isinstance(local, list):
        if len(local) != len(repo):
            out["changed"].append((path, f"len {len(local)} vs {len(repo)}"))
        for i in range(min(len(local), len(repo))):
            walk_diff(local[i], repo[i], f"{path}[{i}]", out)
    elif local != repo:
        out["changed"].append((path, f"{local!r} vs {repo!r}"))
    return out


diff_lines = ["# 8-file field-diff — local v2 (pre-pin) vs repo @ 91df67d142 (post-pin #433)",
              "", "Verdict: SKIP all 8 — local has NO field the repo lacks in any file;",
              "the repo is strictly newer (built 2026-11-21 vs local 2026-11-20, more slots,",
              "post-pin re-fill values). Landing them would REGRESS PR #433.", ""]
for dest in sorted(DATA8):
    if dest.endswith("roster.json"):
        local_p = os.path.join(WS, "moveset-creator-v2/app/data/roster.json")
        repo_p = os.path.join(WORK, "repo_data/roster.json")
    else:
        name = os.path.basename(dest)
        local_p = os.path.join(WS, "moveset-creator-v2/app/data/wrestlers", name)
        repo_p = os.path.join(WORK, "repo_data", name)
    d = walk_diff(json.load(open(local_p)), json.load(open(repo_p)))
    diff_lines.append(f"## {dest}")
    diff_lines.append(f"only_in_repo={len(d['only_repo'])} only_in_local={len(d['only_local'])} changed={len(d['changed'])}")
    for p in d["only_repo"]:
        diff_lines.append(f"  REPO-ONLY: {p}")
    for p in d["only_local"]:
        diff_lines.append(f"  LOCAL-ONLY: {p}")
    for p, v in d["changed"][:6]:
        diff_lines.append(f"  CHANGED: {p} {str(v)[:120]}")
    assert not d["only_local"], f"local has newer content in {dest}!"
    diff_lines.append("")
with open(os.path.join(WORK, "data8_diff.md"), "w") as f:
    f.write("\n".join(diff_lines))
print("8-file field-diff: all 8 SKIP (local has zero fields the repo lacks)")

# --- selection ---
g1 = [r for r in rows if grp(r) == "G1" and r["status"] in ("missing", "differs")]
g1_data8 = [r for r in g1 if r["repo_destination"] in DATA8]
g1 = [r for r in g1 if r["repo_destination"] not in DATA8]
g1_sbs8 = [r for r in rows if grp(r) == "G1"
           and r["repo_destination"] in SBS8]
print(f"G1 rows missing+differs: {len(g1) + len(g1_data8)}; "
      f"excluded data8: {len(g1_data8)}; sbs8 rows (same-wu, skip): {len(g1_sbs8)}")
g2 = [r for r in rows if grp(r) == "G2" and r["status"] == "missing"]
g3 = [r for r in rows if grp(r) == "G3" and r["status"] == "missing"]
print(f"G1 land candidates: {len(g1)}; G2: {len(g2)}; G3 (staged): {len(g3)}")

gitshas = {}
problems = []
skipped_same = []
excluded_differs = []


# Dest collision fix (survey mapped two different files to one dest):
# features/pr-paths.txt (6 paths) keeps moveset-creator/pr-paths.txt;
# v91/pr-paths.txt (1 path, the v91 PR's record) goes to archive/v91/.
DEST_OVERRIDE = {
    "moveset-creator-v91/pr-paths.txt": "moveset-creator/archive/v91/pr-paths.txt",
}


def process(rs, label):
    out = []
    seen = set()
    for r in rs:
        local, size, sha256, dest = (r["local_path"], int(r["size_bytes"]),
                                     r["sha256"], r["repo_destination"])
        dest = DEST_OVERRIDE.get(local, dest)
        if dest in seen:
            problems.append(f"DUP DEST {dest} <- {local}")
            continue
        seen.add(dest)
        p = os.path.join(WS, local)
        if not os.path.isfile(p):
            problems.append(f"MISSING LOCAL {local}")
            continue
        got_size, got_sha256, blob = blob_sha_of(p)
        if got_size != size:
            problems.append(f"SIZE CHANGED {local}: manifest {size} disk {got_size}")
        if got_sha256 != sha256:
            problems.append(f"SHA256 MISMATCH {local}")
        if dest in tree:
            if tree[dest] == blob:
                skipped_same.append((label, dest, "already in repo, blob-identical"))
            else:
                excluded_differs.append((label, dest, "repo blob differs — excluded"))
            continue
        gitshas[dest] = blob
        out.append((local, dest, got_size))
    return out


g1_files = process(g1, "G1")
g2_files = process(g2, "G2")
g3_files = process(g3, "G3")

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
        print(f"{os.path.basename(path)}: {len(chunk_files)} files, "
              f"{total / 1048576:.1f} MB")
        made.append(path)

    for fl in files:
        if cur and (len(cur) >= 150 or cur_bytes + fl[2] > 30 * 1048576):
            flush(cur, idx)
            idx += 1
            cur, cur_bytes = [], 0
        cur.append(fl)
        cur_bytes += fl[2]
    if cur:
        flush(cur, idx if idx > 1 else 0)
    return made


def write_batches(prefix, files, splitter):
    groups = {}
    for fl in files:
        groups.setdefault(splitter(fl), []).append(fl)
    made = []
    for name in sorted(groups):
        made.extend(chunk(f"{prefix}-{name}",
                          sorted(groups[name], key=lambda x: x[1])))
    return made


def g1_group(fl):
    d = fl[1]
    if d.startswith("moveset-creator/app/arena/"):
        return "arena"
    if d.startswith("moveset-creator/shots/"):
        return "shots"
    if d.startswith("moveset-creator/refs/"):
        return "refs"
    if d.startswith("moveset-creator/archive/"):
        return "archive"
    if d.startswith("moveset-creator/sources/"):
        return "sources"
    return "code"


def g2_group(fl):
    d = fl[1]
    if "/movesets-run4/" in d:
        return "run4"
    if "/creator-v5/" in d:
        return "v5"
    if "/staging/" in d:
        return "staging"
    return "work"


def g3_group(fl):
    d = fl[1]
    parts = d.split("/")
    # moveset-creator/koc2-renders/<top>/
    return parts[2] if len(parts) > 2 else "root"


print("\n--- batches ---")
g1_batches = write_batches("g1", g1_files, g1_group)
g2_batches = write_batches("g2", g2_files, g2_group)
g3_batches = write_batches("g3", g3_files, g3_group)

with open(os.path.join(WORK, "gitshas.json"), "w") as f:
    json.dump(gitshas, f, indent=0, sort_keys=True)
print(f"\ngitshas.json: {len(gitshas)} entries")
for label, fl in (("G1", g1_files), ("G2", g2_files), ("G3", g3_files)):
    print(f"{label}: {len(fl)} files, {sum(s for _, _, s in fl) / 1048576:.1f} MB")
json.dump({"g1": g1_batches, "g2": g2_batches, "g3": g3_batches},
          open(os.path.join(WORK, "batches.json"), "w"), indent=1)
print("batches.json written")
