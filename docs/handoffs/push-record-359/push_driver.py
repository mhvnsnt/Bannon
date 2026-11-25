#!/usr/bin/env python3
"""Retry-lane driver: push staged batches via github push-files, verify, record.

Generalized from the sweep driver.py (multi-repo/branch). State lives in
~/workspace/sweep-binary-retry/retry-state.json (the sweep's own state is
never touched). One push-files call per batch; keep staged content <= ~2.5 MB
(the snapshot-push transport 413s above ~3.5 MB escaped).
"""
import hashlib
import json
import os
import re
import subprocess
import sys
import time

W = os.path.expanduser("~/workspace/arcade-handoffs-2026-11-22")
STATE = os.path.join(W, "push-state.json")
LOG = os.path.join(W, "push-progress.log")


def log(msg):
    line = f"{time.strftime('%H:%M:%S')} {msg}"
    print(line, flush=True)
    with open(LOG, "a") as f:
        f.write(line + "\n")


def git_blob_sha(path):
    data = open(path, "rb").read()
    return hashlib.sha1(b"blob %d\x00" % len(data) + data).hexdigest()


def gh_read(tool, args, timeout=90):
    last = None
    for _ in range(8):
        try:
            out = subprocess.run(
                ["/opt/hatch/bin/github", "call-read-tool", "--name", tool,
                 "--arguments-json", json.dumps(args)],
                capture_output=True, text=True, timeout=timeout)
            return json.loads(out.stdout)
        except Exception as e:
            last = e
            time.sleep(5)
    raise last


def recent_commits(owner, repo, branch, n=10):
    d = gh_read("list_commits", {"owner": owner, "repo": repo, "sha": branch,
                                 "perPage": n})
    return json.loads(d["result"]["content"][0]["text"])


def head(owner, repo, branch):
    c = recent_commits(owner, repo, branch, 1)[0]
    return c["sha"], c["commit"]["message"]


def dir_entries(owner, repo, branch, path):
    d = gh_read("get_file_contents", {"owner": owner, "repo": repo, "path": path,
                                      "ref": branch})
    t = d["result"]["content"][0]["text"]
    return {e["name"]: e for e in json.loads(t) if e.get("type") == "file"}


def file_sha(owner, repo, branch, path):
    d = gh_read("get_file_contents", {"owner": owner, "repo": repo, "path": path,
                                      "ref": branch})
    m = re.search(r"SHA: ([0-9a-f]{40})", d["result"]["content"][0]["text"])
    if not m:
        raise ValueError(f"no SHA in get_file_contents result for {path}")
    return m.group(1)


def verify_all(owner, repo, branch, stage_dir, paths):
    """Full SHA check of every pushed path via per-dir listings."""
    by_dir = {}
    for rel in paths:
        d = rel.rsplit("/", 1)[0] if "/" in rel else ""
        by_dir.setdefault(d, []).append(rel)
    checked, bad = 0, []
    for d, rels in by_dir.items():
        try:
            entries = dir_entries(owner, repo, branch, d) if d else {}
            if not d:
                # root dir: list via repo root
                entries = dir_entries(owner, repo, branch, "")
        except Exception as e:
            return False, f"dir list {d!r} failed: {e}"
        for rel in rels:
            name = rel.split("/")[-1]
            e = entries.get(name)
            if not e:
                bad.append(f"{rel} MISSING remotely")
                continue
            ls = git_blob_sha(os.path.join(stage_dir, rel))
            if e["sha"] != ls:
                bad.append(f"{rel} SHA mismatch remote={e['sha']} local={ls}")
            else:
                checked += 1
    if bad:
        return False, f"{checked} OK, {len(bad)} BAD: " + "; ".join(bad[:5])
    return True, f"{checked}/{len(paths)} blob SHAs OK"


def record(owner, repo, branch, stage_dir, commit_sha, paths):
    rec_path = stage_dir.rstrip("/") + ".muse-github-snapshot-sync.json"
    entries = []
    if os.path.exists(rec_path):
        entries = json.load(open(rec_path))
    entries.append({"owner": owner, "repo": repo, "branch": branch,
                    "source_dir": os.path.abspath(stage_dir),
                    "commit_sha": commit_sha, "paths": paths})
    tmp = rec_path + ".tmp-" + os.urandom(4).hex()
    with open(tmp, "w") as f:
        json.dump(entries, f, indent=2)
    os.replace(tmp, rec_path)
    return rec_path


def load_state():
    if os.path.exists(STATE):
        return json.load(open(STATE))
    return {"done": [], "results": {}}


def save_state(st):
    tmp = STATE + ".tmp"
    json.dump(st, open(tmp, "w"), indent=1)
    os.replace(tmp, STATE)


def recover_landed(owner, repo, branch, name, stage_dir, paths, message):
    try:
        commits = recent_commits(owner, repo, branch, 10)
    except Exception as e:
        log(f"RECOVER-CHECK {name} failed: {e}")
        return False
    for c in commits:
        if c["commit"]["message"].strip() == message.strip():
            sha = c["sha"]
            ok, detail = verify_all(owner, repo, branch, stage_dir, paths)
            if not ok:
                log(f"RECOVER {name}: commit {sha[:8]} has our message but "
                    f"verification failed: {detail}; will re-push")
                return False
            record(owner, repo, branch, stage_dir, sha, paths)
            st = load_state()
            if name not in st["done"]:
                st["done"].append(name)
            st["results"][name] = {"sha": sha, "files": len(paths),
                                   "verify": detail + " (recovered)"}
            save_state(st)
            log(f"RECOVERED {name}: {sha} ({len(paths)} files, {detail})")
            return True
    return False


def push_batch(owner, repo, branch, name, stage_dir, paths_file, message,
               full_verify=True):
    st = load_state()
    if name in st["done"]:
        log(f"SKIP {name} (already done)")
        return True
    paths = [p for p in open(paths_file, "rb").read().decode().split("\x00") if p]
    if recover_landed(owner, repo, branch, name, stage_dir, paths, message):
        return True
    try:
        h0, m0 = head(owner, repo, branch)
    except Exception as e:
        log(f"FAIL {name}: head check failed: {e}")
        return False
    total = sum(os.path.getsize(os.path.join(stage_dir, p)) for p in paths)
    log(f"PUSH {name}: {len(paths)} files, {total/1e6:.2f} MB, "
        f"head={h0[:8]} msg={message!r}")
    try:
        out = subprocess.run(
            ["/opt/hatch/bin/github", "push-files", "--owner", owner,
             "--repo", repo, "--branch", branch, "--message", message,
             "--source-dir", stage_dir, "--paths-file", paths_file],
            capture_output=True, text=True, timeout=3600)
        raw = out.stdout
    except subprocess.TimeoutExpired:
        log(f"TIMEOUT {name}: push call timed out; checking head")
        raw = None
    sha = None
    if raw:
        try:
            d = json.loads(raw)
            txt = d["result"]["content"][0]["text"]
            sha = json.loads(txt)["object"]["sha"]
        except Exception as e:
            log(f"FAIL {name}: could not parse push result: {e} :: {raw[:500]}")
    try:
        h1, m1 = head(owner, repo, branch)
    except Exception as e:
        log(f"FAIL {name}: post-push head check failed: {e}")
        return False
    if sha is None:
        if h1 != h0 and m1 == message:
            sha = h1
            log(f"RECOVERED {name}: push landed despite unclear result, "
                f"sha={sha[:8]}")
        else:
            log(f"FAIL {name}: no commit SHA and head unchanged ({h1[:8]}); "
                f"NOT retrying automatically")
            return False
    if h1 != sha:
        log(f"FAIL {name}: head {h1[:8]} != push sha {sha[:8]} "
            f"(another writer?); stopping")
        return False
    if full_verify:
        ok, detail = verify_all(owner, repo, branch, stage_dir, paths)
    else:
        ok, detail = True, "spot-check skipped"
    if not ok:
        log(f"FAIL {name}: landed as {sha[:8]} but verification failed: "
            f"{detail}; stopping")
        return False
    record(owner, repo, branch, stage_dir, sha, paths)
    st["done"].append(name)
    st["results"][name] = {"sha": sha, "files": len(paths), "verify": detail}
    save_state(st)
    log(f"OK {name}: {sha} ({len(paths)} files, {detail})")
    return True


def stage_files(name, mapping, root=None):
    """Copy files into a stage dir laid out as repo paths; write NUL manifest.
    mapping: list of (src_abs, repo_rel_path). Returns (stage_dir, manifest)."""
    import shutil
    sd = os.path.join(root or W, name + "-stage")
    os.makedirs(sd, exist_ok=True)
    paths = []
    for src, rel in mapping:
        dst = os.path.join(sd, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copyfile(src, dst)
        paths.append(rel)
    mf = os.path.join(root or W, name + ".paths")
    with open(mf, "wb") as f:
        for p in paths:
            f.write(p.encode("utf-8") + b"\x00")
    return sd, mf, paths


# --- arcade handoffs: renders + switcher push ---
OWNER, REPO = "mhvnsnt", "Bannon"
BRANCH = "muse/creator-renders-switcher"
STAGE = os.path.join(W, "push-staging")
BATCHES = [
    ("text", "Creator renders + switcher: live app.js (v10), index, priority data"),
    ("img-1", "Creator renders: portraits + headshots, base64 chunks (part 1 of 3)"),
    ("img-2", "Creator renders: portraits + headshots, base64 chunks (part 2 of 3)"),
    ("img-3", "Creator renders: portraits + headshots, base64 chunks (part 3 of 3)"),
]


def main():
    ok_all = True
    for name, msg in BATCHES:
        ok = push_batch(OWNER, REPO, BRANCH, name, STAGE,
                        os.path.join(W, f"batch-{name}.paths"), msg)
        if not ok:
            log(f"STOPPING after failed batch {name}")
            ok_all = False
            break
    return 0 if ok_all else 1


if __name__ == "__main__":
    sys.exit(main())
