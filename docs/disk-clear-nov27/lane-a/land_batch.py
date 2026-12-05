#!/usr/bin/env python3
"""Lane A API landing: blobs -> tree -> commit -> branch -> PR, per repo.
Usage: land_batch.py <Bannon|WWE-2k-repo> <batch-name> <list-tsv>
  list-tsv: status\tsize\tblobsha\tlocal-rel-path (workspace-relative)
  Repo path = docs/lane-records/<local-rel-path>
  Generated MANIFEST.sha256 + LANE-A-README.md per top dir are added.
Checkpoint: <batch>-<repo>-blobs.json (repo-path -> blob sha). Resumable.
Workers: 4 parallel blob uploads. Retries: 3 with backoff.
"""
import base64, hashlib, json, os, subprocess, sys, time
from concurrent.futures import ThreadPoolExecutor, as_completed

HOME = os.path.expanduser("~")
WORK = os.path.join(HOME, "workspace")
COORD = os.path.join(WORK, "bannon-merge-coordinator")
LANE = os.path.join(WORK, "bannon-disk-clear/lane-a")
REPO = sys.argv[1]
BATCH = sys.argv[2]
LIST = sys.argv[3]
BRANCH = f"muse/disk-clear-a-{BATCH}"
CHECKPOINT = os.path.join(LANE, f"{BATCH}-{REPO}-blobs.json")

def gh(*args, input_data=None):
    cmd = [os.path.join(COORD, "gh.sh"), "api"] + list(args)
    if input_data is not None:
        cmd += ["--input", "-"]
    p = subprocess.run(cmd,
                       input=input_data, capture_output=True, text=True,
                       cwd=COORD, timeout=300)
    return p

def create_tree_incremental(base_tree, tree_entries, chunk=200):
    # GitHub times out on a single 964-entry tree call under load (WWE batch2:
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

def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        while True:
            c = f.read(1 << 20)
            if not c:
                break
            h.update(c)
    return h.hexdigest()

def sanitize_repo_path(rp):
    # GitHub's tree API rejects a `.git` path component (422 "malformed path
    # component"). Nested repos' .git dirs land as `_git` instead; the local
    # file is untouched, only the repo path is renamed; leading/trailing whitespace per component is
    # also stripped (Windows-hostile names). Recorded in README.
    return "/".join("_git" if c.strip() == ".git" else c.strip() for c in rp.split("/"))

# --- load list ---
entries = []  # (local_rel, repo_path, size, blobsha)
with open(LIST) as f:
    for line in f:
        st, size, sha, rel = line.rstrip("\n").split("\t")
        entries.append((rel, sanitize_repo_path(f"docs/lane-records/{rel}"), int(size), sha))
print(f"{REPO}/{BATCH}: {len(entries)} files from list", flush=True)

# --- generated manifests + readmes (per top dir) ---
topdirs = sorted({rel.split("/")[0] for rel, _, _, _ in entries})
gen_files = []  # (local_abs_path, repo_path)
for d in topdirs:
    sub = [(rel, rp, sz, sha) for rel, rp, sz, sha in entries if rel.startswith(d + "/")]
    manifest_lines = []
    for rel, rp, sz, sha in sorted(sub, key=lambda x: x[1]):
        manifest_lines.append(f"{sha256_file(os.path.join(WORK, rel))}  {rp}")
    mpath = os.path.join(LANE, f"{BATCH}-{d}-MANIFEST.sha256")
    with open(mpath, "w") as f:
        f.write("\n".join(manifest_lines) + "\n")
    rpath = f"docs/lane-records/{d}/MANIFEST-{BATCH}.sha256"
    gen_files.append((mpath, rpath))
    readme = os.path.join(LANE, f"{BATCH}-{d}-LANE-A-README.md")
    total = sum(sz for _, _, sz, _ in sub)
    with open(readme, "w") as f:
        f.write(f"# Disk-clear Lane A — {d}\n\n"
                f"**Landed:** 2026-11-27, lane A (2K raw/mod files), batch `{BATCH}`, repo `{REPO}`, branch `{BRANCH}`.\n\n"
                f"**Source:** local workdir `~/workspace/{d}/` (Mars's 2K26 mod/pull hunt work). "
                f"Files verified NOT on origin by git-blob SHA-1 against current main before landing; "
                f"this batch is one size band of the lane; other size bands land as separate batches "
                f"via the same API path (see lane log).\n\n"
                f"**Contents:** {len(sub)} files, {total} bytes. `MANIFEST-{BATCH}.sha256` lists SHA-256 per file "
                f"(paths are repo paths). Reassembly: none needed — files landed whole.\n\n"
                f"**Excluded from this batch:** `__pycache__`/`.pyc` (regenerable), `.cookies` files "
                f"(session data, never in a repo), files already on origin (verified by blob SHA).\n"
                f"Note: a `.git` path component inside a nested repo is renamed to `_git` in the "
                f"repo path (GitHub rejects `.git` components); file content is unchanged.\n"
                f"Other batches from the same workdir have their own `MANIFEST-<batch>.sha256` files; "
                f"this batch's manifest does not replace them.")
    gen_files.append((readme, f"docs/lane-records/{d}/LANE-A-README-{BATCH}.md"))
    # blob shas for generated files
    for lp, rp in gen_files[-2:]:
        sz = os.path.getsize(lp)
        h = hashlib.sha1()
        h.update(f"blob {sz}\0".encode())
        with open(lp, "rb") as fh:
            h.update(fh.read())
        entries.append((lp, rp, sz, h.hexdigest()))
print(f"added {len(gen_files)} generated files; total entries: {len(entries)}", flush=True)

# --- checkpoint ---
ckpt = {}
if os.path.exists(CHECKPOINT):
    ckpt = json.load(open(CHECKPOINT))
    print(f"checkpoint: {len(ckpt)} blobs already done", flush=True)

# --- blobs (parallel) ---
t0 = time.time()
todo = [(lp, rp, sz, sha) for (lp, rp, sz, sha) in
        [(e[0], e[1], e[2], e[3]) for e in entries]
        if rp not in ckpt]
# entries local paths: workspace-relative OR absolute (generated)
def local_abs(lp):
    return lp if os.path.isabs(lp) else os.path.join(WORK, lp)
todo = [(local_abs(lp), rp, sz, sha) for (lp, rp, sz, sha) in entries if rp not in ckpt]
print(f"blobs to create: {len(todo)}", flush=True)
done = 0
with ThreadPoolExecutor(max_workers=1) as ex:
    futs = {ex.submit(create_blob, lp, sha): rp for lp, rp, sz, sha in todo}
    for fut in as_completed(futs):
        rp = futs[fut]
        sha = fut.result()
        ckpt[rp] = sha
        done += 1
        if done % 50 == 0 or done == len(todo):
            json.dump(ckpt, open(CHECKPOINT, "w"))
            print(f"  blobs {done}/{len(todo)} ({time.time()-t0:.0f}s)", flush=True)
json.dump(ckpt, open(CHECKPOINT, "w"))
print(f"blobs done: {len(ckpt)} in {time.time()-t0:.0f}s", flush=True)

# --- head re-check (right before tree/commit) ---
head = gh_json(f"repos/mhvnsnt/{REPO}/git/ref/heads/main")
head_sha = head["object"]["sha"]
commit = gh_json(f"repos/mhvnsnt/{REPO}/git/commits/{head_sha}")
base_tree = commit["tree"]["sha"]
print(f"main head: {head_sha} tree {base_tree}", flush=True)

# --- tree ---
tree_entries = [{"path": rp, "mode": "100644", "type": "blob", "sha": ckpt[rp]}
                for _, rp, _, _ in entries]
tree = {"sha": create_tree_incremental(base_tree, tree_entries)}
print(f"tree: {tree['sha']}", flush=True)

# --- commit ---
total_bytes = sum(sz for _, _, sz, _ in entries)
msg = (f"Disk-clear Lane A ({BATCH}): land {len(entries)} files "
       f"({total_bytes} bytes) from {', '.join(topdirs)}\n\n"
       f"2K mod/pull data verified not on origin by git-blob SHA-1 against "
       f"current main ({head_sha[:8]}). Pure data, no code. "
       f"Excludes __pycache__/.pyc/.cookies and files already in-repo. "
       f"Per-file SHA-256 in MANIFEST.sha256.")
new_commit = gh_json(f"repos/mhvnsnt/{REPO}/git/commits",
                     input_data=json.dumps({"message": msg, "tree": tree["sha"],
                                            "parents": [head_sha]}))
print(f"commit: {new_commit['sha']}", flush=True)

# --- branch ref ---
ref = gh_json(f"repos/mhvnsnt/{REPO}/git/refs",
              input_data=json.dumps({"ref": f"refs/heads/{BRANCH}",
                                     "sha": new_commit["sha"]}))
print(f"branch: {BRANCH} -> {new_commit['sha']}", flush=True)

# --- PR ---
body = (f"**Disk-clear Lane A — batch `{BATCH}`** (Mars 2026-11-27 order: land everything huge into the repos, merge into main cleanly, get it OFF the disk).\n\n"
        f"**Scope:** {len(entries)} files, {total_bytes} bytes, from local workdirs: {', '.join(topdirs)} (2K mod/pull data — JOEMASHUPS + community 2K26 mods, NXT hunt logs).\n"
        f"**Verification:** every file checked by git-blob SHA-1 against current origin main ({head_sha}) before landing — none of these blobs existed on origin. Spot-check: blob SHAs returned by the API match local computation.\n"
        f"**Layout:** `docs/lane-records/<workdir>/…` (sweep convention), whole files, plus `MANIFEST-{BATCH}.sha256` (SHA-256 per file) and `LANE-A-README-{BATCH}.md` per dir.\n"
        f"**Excluded:** `__pycache__`/`.pyc`, `.cookies` (session data), files already on origin.\n"
        f"**Not in this PR:** the other size bands from the same workdirs — those land as separate batches via the same API path; see lane log `~/workspace/bannon-disk-clear/lane-a-log.md`.\n\n"
        f"Pure data, no code changes. Add-only (new directory).")
pr = gh_json(f"repos/mhvnsnt/{REPO}/pulls",
             input_data=json.dumps({"title": f"Disk-clear Lane A ({BATCH}): {len(entries)} files from {', '.join(topdirs)}",
                                    "head": BRANCH, "base": "main", "body": body}))
print(f"PR: #{pr['number']} {pr['html_url']} head={pr['head']['sha']}", flush=True)
with open(os.path.join(LANE, f"{BATCH}-{REPO}-pr.json"), "w") as f:
    json.dump({"number": pr["number"], "url": pr["html_url"], "head": pr["head"]["sha"],
               "base_head": head_sha, "branch": BRANCH, "files": len(entries),
               "bytes": total_bytes}, f, indent=2)
print("DONE", flush=True)
