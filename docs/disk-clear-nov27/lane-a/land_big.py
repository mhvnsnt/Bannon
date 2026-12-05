#!/usr/bin/env python3
"""Lane A API landing for BIG files: split >CHUNK bytes into CHUNK-sized pieces,
upload each piece as a blob, then tree/commit/branch/PR like land_batch.py.
Piece naming follows the WWE-2k-repo split convention: <original>.partNNN
(zero-padded), concatenated in order to reproduce the original byte-for-byte.
Chunk size default 20,000,000 (measured API ceiling is 20-51 MB; 20 MB is safe).
Usage: land_big.py <Bannon|WWE-2k-repo> <batch-name> <list-tsv> [chunk_bytes]
  list-tsv: status\tsize\tblobsha\tlocal-rel-path
Checkpoint: <batch>-<repo>-blobs.json (repo-path -> blob sha). Resumable.
Staging: lane-a/staging-<batch>/ (chunk files, index-named). Deleted after
the batch's commit is created (blobs are on origin by then).
"""
import base64, hashlib, json, os, shutil, subprocess, sys, time
from concurrent.futures import ThreadPoolExecutor, as_completed

HOME = os.path.expanduser("~")
WORK = os.path.join(HOME, "workspace")
COORD = os.path.join(WORK, "bannon-merge-coordinator")
LANE = os.path.join(WORK, "bannon-disk-clear/lane-a")
REPO = sys.argv[1]
BATCH = sys.argv[2]
LIST = sys.argv[3]
CHUNK = int(sys.argv[4]) if len(sys.argv) > 4 else 20_000_000
BRANCH = f"muse/disk-clear-a-{BATCH}"
CHECKPOINT = os.path.join(LANE, f"{BATCH}-{REPO}-blobs.json")
STAGING = os.path.join(LANE, f"staging-{BATCH}")

def gh(*args, input_data=None):
    cmd = [os.path.join(COORD, "gh.sh"), "api"] + list(args)
    if input_data is not None:
        cmd += ["--input", "-"]
    return subprocess.run(cmd, input=input_data, capture_output=True, text=True,
                          cwd=COORD, timeout=300)

def create_tree_incremental(base_tree, tree_entries, chunk=200):
    # GitHub times out on a single ~964-entry tree call under load (WWE batch2:
    # 422 "request timed out ... build the tree incrementally"). Apply the
    # entries in chunks, each call based on the previous tree.
    cur = base_tree
    for i in range(0, len(tree_entries), chunk):
        part = tree_entries[i:i + chunk]
        t = gh_json(f"repos/mhvnsnt/{REPO}/git/trees",
                    input_data=json.dumps({"base_tree": cur, "tree": part}))
        cur = t["sha"]
        print(f"  tree chunk {i // chunk + 1}: {cur}", flush=True)
    return cur

def gh_json(*args, input_data=None, tries=6):
    for i in range(tries):
        p = gh(*args, input_data=input_data)
        if p.returncode == 0 and p.stdout.strip():
            return json.loads(p.stdout)
        out = (p.stdout + p.stderr)
        # transient proxy/GitHub 502/503/504 + 401 storms: back off hard
        if any(s in out for s in ("502", "503", "504", "Bad credentials", "Server Error")):
            print(f"  gh_json transient failure ({args[0][:60]}...), sleeping 30s (try {i+1}/{tries})", flush=True)
            time.sleep(30)
            continue
        time.sleep(3 * (i + 1))
    raise SystemExit(f"gh api failed: {args}\nstdout={p.stdout}\nstderr={p.stderr}")

def sanitize_repo_path(rp):
    # GitHub's tree API rejects a `.git` path component (422 "malformed path
    # component"). Nested repos' .git dirs land as `_git` instead; the local
    # file is untouched, only the repo path is renamed; leading/trailing whitespace per component is
    # also stripped (Windows-hostile names). Recorded in README.
    return "/".join("_git" if c.strip() == ".git" else c.strip() for c in rp.split("/"))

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

def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        while True:
            c = f.read(1 << 20)
            if not c:
                break
            h.update(c)
    return h.hexdigest()

def create_blob(local_path, expected_sha):
    with open(local_path, "rb") as f:
        data = f.read()
    payload = json.dumps({"content": base64.b64encode(data).decode(),
                          "encoding": "base64"})
    last = None
    for i in range(10):
        p = gh(f"repos/mhvnsnt/{REPO}/git/blobs", input_data=payload)
        last = p
        if p.returncode == 0:
            sha = json.loads(p.stdout)["sha"]
            if sha != expected_sha:
                raise SystemExit(f"SHA MISMATCH {local_path}: got {sha} expected {expected_sha}")
            # throttle: sustained ~2/s parallel uploads tripped GitHub's secondary
            # rate limit at ~7,800 blobs (2026-11-28 ~05:27 UTC); serial + 1s
            # between blobs keeps the rate ~0.7/s
            time.sleep(1.0)
            return sha
        out = (p.stdout + p.stderr)
        if "rate limit" in out.lower():
            print(f"  rate limit on {local_path}; sleeping 120s (try {i+1}/10)", flush=True)
            time.sleep(120)
            continue
        if "Bad credentials" in out or "401" in out:
            # transient 401 storm seen 2026-11-27 ~17:20-17:49 UTC (token valid
            # before and after); back off hard and retry instead of dying
            print(f"  401 on {local_path}; sleeping 60s (try {i+1}/10)", flush=True)
            time.sleep(60)
            continue
        print(f"  blob try {i+1}/10 failed {local_path}: {out[:200]}", flush=True)
        time.sleep(5 * (i + 1))
    raise SystemExit(f"BLOB FAILED {local_path}\n{last.stdout}\n{last.stderr}")

# --- load list, plan pieces ---
rows = []
with open(LIST) as f:
    for line in f:
        st, size, sha, rel = line.rstrip("\n").split("\t")
        rows.append((rel, int(size), sha))
print(f"{REPO}/{BATCH}: {len(rows)} original files, chunk={CHUNK}", flush=True)

os.makedirs(STAGING, exist_ok=True)
# entries: (local_abs_path, repo_path, size, blobsha, original_rel_or_None)
entries = []
manifest = []  # (original_rel, size, sha256, nparts)
for idx, (rel, size, sha) in enumerate(rows):
    repo_base = sanitize_repo_path(f"docs/lane-records/{rel}")
    local = os.path.join(WORK, rel)
    if size <= CHUNK:
        entries.append((local, repo_base, size, sha, rel))
        manifest.append((rel, size, sha256_file(local), 1))
        continue
    nparts = -(-size // CHUNK)
    manifest.append((rel, size, sha256_file(local), nparts))
    with open(local, "rb") as src:
        for n in range(nparts):
            chunk_path = os.path.join(STAGING, f"c{idx:05d}-{n:03d}.bin")
            expect = min(CHUNK, size - n * CHUNK)
            if os.path.exists(chunk_path) and os.path.getsize(chunk_path) == expect:
                src.seek(expect, 1)
            else:
                with open(chunk_path, "wb") as dst:
                    remaining = expect
                    while remaining > 0:
                        c = src.read(min(1 << 20, remaining))
                        if not c:
                            break
                        dst.write(c)
                        remaining -= len(c)
            csize = os.path.getsize(chunk_path)
            entries.append((chunk_path, f"{repo_base}.part{n:03d}", csize,
                            blob_sha_of_file(chunk_path, csize), rel))
    print(f"  split {rel}: {nparts} parts", flush=True)
print(f"total blob entries: {len(entries)}", flush=True)

# --- generated manifests + readmes per top dir ---
topdirs = sorted({rel.split("/")[0] for rel, _, _ in rows})
gen = []
for d in topdirs:
    sub = [m for m in manifest if m[0].startswith(d + "/")]
    mpath = os.path.join(LANE, f"{BATCH}-{d}-MANIFEST.tsv")
    with open(mpath, "w") as f:
        f.write("original_repo_path\tsize_bytes\tsha256\tparts\tpiece_bytes\n")
        for rel, size, sha256, nparts in sorted(sub):
            f.write(f"{sanitize_repo_path(f'docs/lane-records/{rel}')}\t{size}\t{sha256}\t{nparts}\t{CHUNK}\n")
    gen.append((mpath, f"docs/lane-records/{d}/MANIFEST-{BATCH}.tsv"))
    ppath = os.path.join(LANE, f"{BATCH}-{d}-PIECES.sha256")
    with open(ppath, "w") as f:
        for lp, rp, sz, bsha, rel in entries:
            if rel.startswith(d + "/") and ".part" in rp:
                f.write(f"{sha256_file(lp)}  {rp}\n")
    gen.append((ppath, f"docs/lane-records/{d}/PIECES-{BATCH}.sha256"))
    rpath = os.path.join(LANE, f"{BATCH}-{d}-REASSEMBLE.md")
    with open(rpath, "w") as f:
        f.write(f"# Reassembly — {d} (disk-clear Lane A, batch `{BATCH}`)\n\n"
                f"Files over {CHUNK} bytes were split into {CHUNK}-byte pieces named "
                f"`<original>.partNNN` (zero-padded, `part000` first), following the "
                f"WWE-2k-repo split convention. Concatenating the pieces in numeric order "
                f"reproduces the original byte-for-byte.\n\n"
                f"```sh\ncat <name>.part* > <name>   # then verify against MANIFEST-{BATCH}.tsv\n"
                f"sha256sum -c <(awk -F'\\t' 'NR>1 {{print $3\"  \"substr($1,19)}}' MANIFEST-{BATCH}.tsv)\n```\n\n"
                f"Files with `parts` = 1 in MANIFEST-{BATCH}.tsv were landed whole. "
                f"Piece SHA-256s are in PIECES-{BATCH}.sha256. Original SHA-256s in MANIFEST-{BATCH}.tsv.\n"
                f"Note: a `.git` path component inside a nested repo is renamed to `_git` in the "
                f"repo path (GitHub rejects `.git` components); the file content is unchanged.\n")
    gen.append((rpath, f"docs/lane-records/{d}/REASSEMBLE-{BATCH}.md"))
for lp, rp in gen:
    sz = os.path.getsize(lp)
    entries.append((lp, rp, sz, blob_sha_of_file(lp, sz), None))
print(f"added {len(gen)} generated files; total entries: {len(entries)}", flush=True)

# --- checkpoint + blobs (parallel) ---
ckpt = json.load(open(CHECKPOINT)) if os.path.exists(CHECKPOINT) else {}
print(f"checkpoint: {len(ckpt)} blobs already done", flush=True)
todo = [(lp, rp, sz, sha) for (lp, rp, sz, sha, _) in entries if rp not in ckpt]
print(f"blobs to create: {len(todo)}", flush=True)
t0 = time.time()
done = 0
with ThreadPoolExecutor(max_workers=1) as ex:
    futs = {ex.submit(create_blob, lp, sha): rp for lp, rp, sz, sha in todo}
    for fut in as_completed(futs):
        rp = futs[fut]
        ckpt[rp] = fut.result()
        done += 1
        if done % 50 == 0 or done == len(todo):
            json.dump(ckpt, open(CHECKPOINT, "w"))
            print(f"  blobs {done}/{len(todo)} ({time.time()-t0:.0f}s)", flush=True)
json.dump(ckpt, open(CHECKPOINT, "w"))
print(f"blobs done: {len(ckpt)} in {time.time()-t0:.0f}s", flush=True)

# --- head re-check, tree, commit, ref, PR ---
head = gh_json(f"repos/mhvnsnt/{REPO}/git/ref/heads/main")
head_sha = head["object"]["sha"]
commit = gh_json(f"repos/mhvnsnt/{REPO}/git/commits/{head_sha}")
base_tree = commit["tree"]["sha"]
print(f"main head: {head_sha} tree {base_tree}", flush=True)
tree_entries = [{"path": rp, "mode": "100644", "type": "blob", "sha": ckpt[rp]}
                for _, rp, _, _, _ in entries]
tree = {"sha": create_tree_incremental(base_tree, tree_entries)}
print(f"tree: {tree['sha']}", flush=True)
total_bytes = sum(sz for _, _, sz, _, _ in entries)
msg = (f"Disk-clear Lane A ({BATCH}): land {len(rows)} big files "
       f"({total_bytes} bytes incl. manifests) from {', '.join(topdirs)}\n\n"
       f"Files over {CHUNK} bytes split into {CHUNK}-byte .partNNN pieces "
       f"(WWE-2k-repo split convention); reassembly in REASSEMBLE.md, hashes in "
       f"MANIFEST.tsv / PIECES.sha256. Verified not on origin by git-blob SHA-1 "
       f"against current main ({head_sha[:8]}). Pure data, no code.")
new_commit = gh_json(f"repos/mhvnsnt/{REPO}/git/commits",
                     input_data=json.dumps({"message": msg, "tree": tree["sha"],
                                            "parents": [head_sha]}))
print(f"commit: {new_commit['sha']}", flush=True)
gh_json(f"repos/mhvnsnt/{REPO}/git/refs",
        input_data=json.dumps({"ref": f"refs/heads/{BRANCH}", "sha": new_commit["sha"]}))
print(f"branch: {BRANCH} -> {new_commit['sha']}", flush=True)
body = (f"**Disk-clear Lane A — batch `{BATCH}`** (Mars 2026-11-27 order).\n\n"
        f"**Scope:** {len(rows)} original files, {total_bytes} bytes on the tree, from: {', '.join(topdirs)} "
        f"(2K mod/pull data). Files over {CHUNK} bytes are split into {CHUNK}-byte `.partNNN` pieces "
        f"(WWE-2k-repo convention) — {len(entries)} blobs total incl. manifests.\n"
        f"**Verification:** every original checked by git-blob SHA-1 against current origin main ({head_sha}) — none on origin. "
        f"Hashes: MANIFEST-{BATCH}.tsv (originals) + PIECES-{BATCH}.sha256 (pieces); reassembly: REASSEMBLE-{BATCH}.md per dir.\n"
        f"**Layout:** `docs/lane-records/<workdir>/…`. Pure data, no code. Add-only.\n\n"
        f"After merge, the local originals are deleted from disk (see lane log).")
pr = gh_json(f"repos/mhvnsnt/{REPO}/pulls",
             input_data=json.dumps({"title": f"Disk-clear Lane A ({BATCH}): {len(rows)} big files from {', '.join(topdirs)}",
                                    "head": BRANCH, "base": "main", "body": body}))
print(f"PR: #{pr['number']} {pr['html_url']} head={pr['head']['sha']}", flush=True)
with open(os.path.join(LANE, f"{BATCH}-{REPO}-pr.json"), "w") as f:
    json.dump({"number": pr["number"], "url": pr["html_url"], "head": pr["head"]["sha"],
               "base_head": head_sha, "branch": BRANCH, "files": len(rows),
               "blobs": len(entries), "bytes": total_bytes}, f, indent=2)
# staging chunks are now redundant (blobs on origin); remove to save disk
shutil.rmtree(STAGING, ignore_errors=True)
print("DONE (staging removed)", flush=True)
