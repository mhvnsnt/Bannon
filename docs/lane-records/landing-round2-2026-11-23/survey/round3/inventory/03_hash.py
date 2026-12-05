#!/usr/bin/env python3
"""Round-3 inventory reconciliation — step 3: git blob SHA1 for every inventory
file. Reuses the sweep's hash_results.tsv where the file is unchanged since the
sweep (size match + mtime <= sweep end); hashes the rest fresh. Read-only.
Checkpoints to hashes.tsv as it goes (resumable)."""
import os, sys, hashlib, json, random
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timezone

W = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/inventory")
HOME = "/home/hatch"
SWEEP_END = datetime(2026, 11, 24, 3, 54, 0, tzinfo=timezone.utc).timestamp()
HASH_OUT = os.path.join(W, "hashes.tsv")

def norm(p):
    p = p.strip()
    if p.startswith("workspace/"):
        p = p[len("workspace/"):]
    return p

def git_blob_sha(abspath):
    try:
        size = os.path.getsize(abspath)
    except OSError:
        return None
    h = hashlib.sha1()
    h.update(b"blob %d\x00" % size)
    try:
        with open(abspath, "rb") as f:
            while True:
                chunk = f.read(8 * 1024 * 1024)
                if not chunk:
                    break
                h.update(chunk)
    except OSError:
        return None
    return h.hexdigest()

def main():
    inv = {}
    with open(os.path.expanduser("~/workspace/bannon-sweep-6/inventory/arcade.tsv")) as f:
        for line in f:
            parts = line.rstrip("\n").split("\t")
            inv[norm(parts[1])] = int(parts[0])
    print(f"inventory: {len(inv)}")

    sweep = {}
    with open(os.path.expanduser("~/workspace/bannon-sweep-6/inventory/hash_results.tsv")) as f:
        for line in f:
            p, s = line.rstrip("\n").split("\t", 1)
            sweep[norm(p)] = s
    print(f"sweep hashes: {len(sweep)}")

    # resume: already-hashed rows
    done = {}
    if os.path.exists(HASH_OUT):
        with open(HASH_OUT) as f:
            for line in f:
                parts = line.rstrip("\n").split("\t")
                if len(parts) >= 4:
                    done[parts[0]] = (parts[1], parts[2], parts[3])
        print(f"resumed {len(done)} hashed rows")

    to_hash = []
    reused = 0
    missing = []
    results = dict(done)
    for path, size in inv.items():
        if path in done:
            continue
        ap = os.path.join(HOME, "workspace", path)
        try:
            st = os.stat(ap)
        except OSError:
            missing.append(path)
            results[path] = (str(size), "MISSING", "missing")
            continue
        if os.path.islink(ap):
            results[path] = (str(size), "SYMLINK", "symlink")
            continue
        if st.st_size != size:
            to_hash.append((path, st.st_size))
        elif path in sweep and st.st_mtime <= SWEEP_END:
            results[path] = (str(size), sweep[path], "reused")
            reused += 1
        else:
            to_hash.append((path, st.st_size))
    print(f"reused sweep hashes: {reused}; missing: {len(missing)}; to hash fresh: {len(to_hash)}")

    def hash_one(item):
        path, size = item
        sha = git_blob_sha(os.path.join(HOME, "workspace", path))
        return (path, str(size), sha if sha else "UNREADABLE", "fresh")

    BATCH = 2000
    with open(HASH_OUT, "a") as hf:
        # write non-hashed results first (only those not already on disk)
        for path, (size, sha, src) in sorted(results.items()):
            if path not in done:
                hf.write(f"{path}\t{size}\t{sha}\t{src}\n")
        hf.flush()
        done = dict(results)
        for i in range(0, len(to_hash), BATCH):
            batch = to_hash[i:i + BATCH]
            with ThreadPoolExecutor(max_workers=8) as ex:
                for path, size, sha, src in ex.map(hash_one, batch):
                    results[path] = (size, sha, src)
                    hf.write(f"{path}\t{size}\t{sha}\t{src}\n")
            hf.flush()
            print(f"hashed {min(i + BATCH, len(to_hash))}/{len(to_hash)}", flush=True)

    # spot-verify 200 reused hashes by re-hashing
    reused_paths = [p for p, (_, _, src) in results.items() if src == "reused"]
    random.seed(42)
    sample = random.sample(reused_paths, min(200, len(reused_paths)))
    bad = 0
    for p in sample:
        fresh = git_blob_sha(os.path.join(HOME, "workspace", p))
        if fresh != results[p][1]:
            bad += 1
            print(f"  MISMATCH reused-vs-fresh: {p}")
    print(f"spot-check reused hashes: {len(sample)} sampled, {bad} mismatches")

    report = {
        "inventory": len(inv),
        "reused": sum(1 for v in results.values() if v[2] == "reused"),
        "fresh": sum(1 for v in results.values() if v[2] == "fresh"),
        "missing": sum(1 for v in results.values() if v[2] == "missing"),
        "symlink": sum(1 for v in results.values() if v[2] == "symlink"),
        "unreadable": sum(1 for v in results.values() if v[1] == "UNREADABLE"),
        "spotcheck_sample": len(sample),
        "spotcheck_mismatches": bad,
    }
    json.dump(report, open(os.path.join(W, "hash_report.json"), "w"), indent=1)
    print("REPORT:", json.dumps(report))

if __name__ == "__main__":
    main()
