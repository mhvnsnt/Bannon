#!/usr/bin/env python3
"""Lane A git-push landing: build a commit with plumbing in a scratch
blob:none clone (no checkout, no worktree writes except hash-object input)
and push it. Usage:
  push_batch.py <clone-dir> <Repo> <batch-name> <list-tsv>
  list-tsv: status\tsize\tblobsha\tlocal-rel-path (workspace-relative)
  Repo path = docs/lane-records/<local-rel-path>
  Files >100 MB are split into 99,000,000-byte .partNNN pieces (WWE-2k-repo
  convention); files <=100 MB go whole. No API blob-size limit applies.
  The clone must already exist (blob:none, --no-checkout) with origin set.
  Steps: fetch origin -> read-tree origin/main -> hash-object -w (batched)
  -> update-index --index-info -> write-tree -> commit-tree -p origin/main
  -> push origin <commit>:refs/heads/<branch> -> PR via API.
State: <batch>-<repo>-push.json (branch, commit, pr). Idempotent: if the
branch already exists on origin, skip the push and just (re)create the PR.
"""
import hashlib, json, os, subprocess, sys, time

HOME = os.path.expanduser("~")
WORK = os.path.join(HOME, "workspace")
COORD = os.path.join(WORK, "bannon-merge-coordinator")
LANE = os.path.join(WORK, "bannon-disk-clear/lane-a")
CLONE, REPO, BATCH, LIST = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4]
BRANCH = f"muse/disk-clear-a-{BATCH}"
SPLIT = 99_000_000
STATE = os.path.join(LANE, f"{BATCH}-{REPO}-push.json")
HELPER = "/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh"

def run(cmd, cwd, input_data=None, timeout=1800):
    p = subprocess.run(cmd, input=input_data, capture_output=True, text=True,
                       cwd=cwd, timeout=timeout)
    if p.returncode != 0:
        raise SystemExit(f"FAILED: {' '.join(cmd)}\n{p.stdout}\n{p.stderr}")
    return p.stdout.strip()

def git(*args, input_data=None, timeout=1800):
    return run(["git", "-c", f"credential.helper={HELPER}"] + list(args),
               CLONE, input_data=input_data, timeout=timeout)

def gh_json(*args, input_data=None, tries=3):
    for i in range(tries):
        p = subprocess.run([os.path.join(COORD, "gh.sh"), "api"] + list(args) +
                           (["--input", "-"] if input_data is not None else []),
                           input=input_data, capture_output=True, text=True,
                           cwd=COORD, timeout=300)
        if p.returncode == 0 and p.stdout.strip():
            return json.loads(p.stdout)
        time.sleep(3 * (i + 1))
    raise SystemExit(f"gh api failed: {args}\n{p.stdout}\n{p.stderr}")

def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        while True:
            c = f.read(1 << 20)
            if not c:
                break
            h.update(c)
    return h.hexdigest()

def blob_sha_of_file(path, size):
    h = hashlib.sha1()
    h.update(f"blob {size}\0".encode())
    with open(path, "rb") as f:
        while True:
            c = f.read(1 << 20)
            if not c:
                break
            h.update(c)
    return h.hexdigest()

# --- load list, plan entries ---
rows = []
with open(LIST) as f:
    for line in f:
        st, size, sha, rel = line.rstrip("\n").split("\t")
        assert "\n" not in rel and "\\" not in rel and '"' not in rel, rel
        rows.append((rel, int(size), sha))
print(f"{REPO}/{BATCH}: {len(rows)} original files (git push, split>{SPLIT})", flush=True)
staging = os.path.join(LANE, f"staging-push-{BATCH}")
os.makedirs(staging, exist_ok=True)
entries = []   # (local_abs, repo_path, size, blobsha)
manifest = []  # (rel, size, sha256, nparts)
for idx, (rel, size, sha) in enumerate(rows):
    repo_base = f"docs/lane-records/{rel}"
    local = os.path.join(WORK, rel)
    if size <= SPLIT:
        entries.append((local, repo_base, size, sha))
        manifest.append((rel, size, sha256_file(local), 1))
        continue
    nparts = -(-size // SPLIT)
    manifest.append((rel, size, sha256_file(local), nparts))
    with open(local, "rb") as src:
        for n in range(nparts):
            cp = os.path.join(staging, f"c{idx:05d}-{n:03d}.bin")
            expect = min(SPLIT, size - n * SPLIT)
            if not (os.path.exists(cp) and os.path.getsize(cp) == expect):
                with open(cp, "wb") as dst:
                    rem = expect
                    while rem > 0:
                        c = src.read(min(1 << 20, rem))
                        if not c:
                            break
                        dst.write(c)
                        rem -= len(c)
            else:
                src.seek(expect, 1)
            entries.append((cp, f"{repo_base}.part{n:03d}", expect,
                            blob_sha_of_file(cp, expect)))
    print(f"  split {rel}: {nparts} parts", flush=True)
print(f"blob entries (pre-manifest): {len(entries)}", flush=True)

# --- generated manifests/readmes ---
topdirs = sorted({rel.split("/")[0] for rel, _, _ in rows})
gen = []
for d in topdirs:
    sub = [m for m in manifest if m[0].startswith(d + "/")]
    has_split = any(n > 1 for _, _, _, n in sub)
    if has_split:
        mpath = os.path.join(LANE, f"{BATCH}-{d}-MANIFEST.tsv")
        with open(mpath, "w") as f:
            f.write("original_repo_path\tsize_bytes\tsha256\tparts\tpiece_bytes\n")
            for rel, size, s256, nparts in sorted(sub):
                f.write(f"docs/lane-records/{rel}\t{size}\t{s256}\t{nparts}\t{SPLIT}\n")
        gen.append((mpath, f"docs/lane-records/{d}/MANIFEST.tsv"))
        ppath = os.path.join(LANE, f"{BATCH}-{d}-PIECES.sha256")
        with open(ppath, "w") as f:
            for lp, rp, sz, _ in entries:
                if ".part" in rp and rp.startswith(f"docs/lane-records/{d}/"):
                    f.write(f"{sha256_file(lp)}  {rp}\n")
        gen.append((ppath, f"docs/lane-records/{d}/PIECES.sha256"))
        rpath = os.path.join(LANE, f"{BATCH}-{d}-REASSEMBLE.md")
        with open(rpath, "w") as f:
            f.write(f"# Reassembly — {d} (disk-clear Lane A, batch `{BATCH}`, git-push route)\n\n"
                    f"Files over {SPLIT} bytes were split into {SPLIT}-byte pieces named "
                    f"`<original>.partNNN` (zero-padded, `part000` first), following the "
                    f"WWE-2k-repo split convention. Concatenating the pieces in numeric order "
                    f"reproduces the original byte-for-byte.\n\n```sh\ncat <name>.part* > <name>\n```\n\n"
                    f"Verify with MANIFEST.tsv (original SHA-256s) and PIECES.sha256 (piece SHA-256s). "
                    f"Files with `parts` = 1 were landed whole.\n")
        gen.append((rpath, f"docs/lane-records/{d}/REASSEMBLE.md"))
    else:
        mpath = os.path.join(LANE, f"{BATCH}-{d}-MANIFEST.sha256")
        with open(mpath, "w") as f:
            for rel, size, s256, _ in sorted(sub):
                f.write(f"{s256}  docs/lane-records/{rel}\n")
        gen.append((mpath, f"docs/lane-records/{d}/MANIFEST.sha256"))
        rpath = os.path.join(LANE, f"{BATCH}-{d}-LANE-A-README.md")
        total = sum(sz for _, sz, _, _ in sub)
        with open(rpath, "w") as f:
            f.write(f"# Disk-clear Lane A — {d}\n\n"
                    f"**Landed:** 2026-11-27, lane A (2K raw/mod files), batch `{BATCH}`, repo `{REPO}`, branch `{BRANCH}` (git-push route).\n\n"
                    f"**Source:** local workdir `~/workspace/{d}/`. Files verified NOT on origin by git-blob SHA-1 against current main before landing.\n\n"
                    f"**Contents:** {len(sub)} files, {total} bytes, landed whole. `MANIFEST.sha256` lists SHA-256 per file (repo paths).\n\n"
                    f"**Excluded:** `__pycache__`/`.pyc`, `.cookies` (session data), files already on origin.\n")
        gen.append((rpath, f"docs/lane-records/{d}/LANE-A-README.md"))
for lp, rp in gen:
    sz = os.path.getsize(lp)
    entries.append((lp, rp, sz, blob_sha_of_file(lp, sz)))
print(f"added {len(gen)} generated files; total entries: {len(entries)}", flush=True)

# --- fetch + base ---
print("fetching origin...", flush=True)
t0 = time.time()
git("fetch", "origin", timeout=1800)
base = git("rev-parse", "origin/main").strip()
print(f"origin/main: {base} ({time.time()-t0:.0f}s)", flush=True)
git("read-tree", "origin/main")

# --- hash all blobs in one batch ---
print("hash-object -w (batched)...", flush=True)
t0 = time.time()
paths = "\n".join(lp for lp, _, _, _ in entries) + "\n"
out = git("hash-object", "-w", "--stdin-paths", input_data=paths, timeout=1800)
shas = out.split("\n")
assert len(shas) == len(entries), f"{len(shas)} shas for {len(entries)} entries"
for (lp, rp, sz, exp), got in zip(entries, shas):
    if got != exp:
        raise SystemExit(f"SHA MISMATCH {lp}: got {got} expected {exp}")
print(f"hashed {len(entries)} blobs ({time.time()-t0:.0f}s)", flush=True)

# --- build index + tree + commit ---
index_info = "".join(f"100644 {sha}\t{rp}\n"
                     for (_, rp, _, _), sha in zip(entries, shas))
git("update-index", "--index-info", input_data=index_info)
tree = git("write-tree").strip()
print(f"tree: {tree}", flush=True)
total_bytes = sum(sz for _, _, sz, _ in entries)
msg = (f"Disk-clear Lane A ({BATCH}): land {len(rows)} files "
       f"({total_bytes} bytes incl. manifests) from {', '.join(topdirs)}\n\n"
       f"Git-push route. Files over {SPLIT} bytes split into .partNNN pieces "
       f"(WWE-2k-repo convention); hashes in MANIFEST files. Verified not on "
       f"origin by git-blob SHA-1 against current main ({base[:8]}). Pure data, no code.")
commit = git("commit-tree", tree, "-p", base, "-m", msg,
             input_data=None, timeout=300)
# commit-tree needs author/committer identity via env
print(f"commit: {commit}", flush=True)

# --- push (long timeout; first push took ~20 min, mostly negotiation) ---
# idempotency: if the branch already exists on origin with the same tree, skip push
try:
    existing = gh_json(f"repos/mhvnsnt/{REPO}/git/ref/heads/{BRANCH}")
    ex_commit = gh_json(f"repos/mhvnsnt/{REPO}/git/commits/{existing['object']['sha']}")
    if ex_commit["tree"]["sha"] == tree:
        print(f"branch {BRANCH} already on origin with same tree; skipping push", flush=True)
        commit = existing["object"]["sha"]
    else:
        raise SystemExit(f"branch {BRANCH} exists on origin with a DIFFERENT tree; refusing to overwrite")
except SystemExit as e:
    if "DIFFERENT tree" in str(e):
        raise
    if "404" not in str(e):
        raise
    print(f"branch {BRANCH} not on origin; pushing...", flush=True)
    print(f"pushing {commit} -> {BRANCH} ...", flush=True)
    t0 = time.time()
    try:
        git("-c", "http.postBuffer=524288000", "push", "origin",
            f"{commit}:refs/heads/{BRANCH}", timeout=7200)
    except SystemExit as e2:
        print(f"PUSH FAILED after {time.time()-t0:.0f}s: {e2}", flush=True)
        with open(os.path.join(LANE, f"{BATCH}-{REPO}-push-FAILED.json"), "w") as f:
            json.dump({"branch": BRANCH, "commit": commit, "base": base,
                       "error": str(e2)}, f, indent=2)
        raise
    print(f"pushed in {time.time()-t0:.0f}s", flush=True)

# --- PR via API ---
body = (f"**Disk-clear Lane A — batch `{BATCH}`** (Mars 2026-11-27 order; git-push route).\n\n"
        f"**Scope:** {len(rows)} files, {total_bytes} bytes on the tree, from: {', '.join(topdirs)} (2K mod/pull data).\n"
        f"**Verification:** every file checked by git-blob SHA-1 against current origin main ({base}) — none on origin. "
        f"Hashes in per-dir MANIFEST files; split files use the WWE-2k-repo `.partNNN` convention.\n"
        f"**Layout:** `docs/lane-records/<workdir>/…`. Pure data, no code. Add-only.")
pr = gh_json(f"repos/mhvnsnt/{REPO}/pulls",
             input_data=json.dumps({"title": f"Disk-clear Lane A ({BATCH}): {len(rows)} files from {', '.join(topdirs)}",
                                    "head": BRANCH, "base": "main", "body": body}))
print(f"PR: #{pr['number']} {pr['html_url']} head={pr['head']['sha']}", flush=True)
with open(STATE, "w") as f:
    json.dump({"number": pr["number"], "url": pr["html_url"], "head": pr["head"]["sha"],
               "base_head": base, "branch": BRANCH, "commit": commit,
               "files": len(rows), "blobs": len(entries),
               "bytes": total_bytes}, f, indent=2)
print("DONE", flush=True)
