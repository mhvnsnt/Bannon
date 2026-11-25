#!/usr/bin/env python3
"""Sequential sweep driver: push staged batches, verify head + spot-check SHAs, log progress.
Resumable via state.json. Stops on first failure (checks head first in case it landed)."""
import os, sys, json, subprocess, hashlib, time

S = os.path.expanduser("~/workspace/.sweep-staging")
sys.path.insert(0, S)
from stage import record

OWNER, REPO, BRANCH = "mhvnsnt", "Bannon", "muse/wrestling-arcade"
LOG = os.path.join(S, "progress.log")
STATE = os.path.join(S, "driver-state.json")

def log(msg):
    line = f"{time.strftime('%H:%M:%S')} {msg}"
    print(line, flush=True)
    with open(LOG, "a") as f: f.write(line + "\n")

def git_blob_sha(path):
    data = open(path, 'rb').read()
    return hashlib.sha1(b"blob %d\x00" % len(data) + data).hexdigest()

def gh_read(tool, args, timeout=60):
    last = None
    for _ in range(8):
        try:
            out = subprocess.run(["/opt/hatch/bin/github", "call-read-tool", "--name", tool,
                "--arguments-json", json.dumps(args)], capture_output=True, text=True, timeout=timeout)
            return json.loads(out.stdout)
        except Exception as e:
            last = e
            time.sleep(5)
    raise last

def recent_commits(n=10):
    d = gh_read("list_commits", {"owner": OWNER, "repo": REPO, "sha": BRANCH, "perPage": n})
    return json.loads(d["result"]["content"][0]["text"])

def head():
    c = recent_commits(1)[0]
    return c["sha"], c["commit"]["message"]

def recover_landed(name, stage_dir, paths, message):
    """A previous driver run may have died after a push landed but before
    recording it. If a recent commit carries this batch's exact message,
    verify its contents and record it instead of re-pushing."""
    try:
        commits = recent_commits(10)
    except Exception as e:
        log(f"RECOVER-CHECK {name} failed: {e}")
        return False
    for c in commits:
        if c["commit"]["message"].strip() == message.strip():
            sha = c["sha"]
            ok, detail = spot_check(stage_dir, paths)
            if not ok:
                log(f"RECOVER {name}: commit {sha[:8]} has our message but verification failed: {detail}; will re-push")
                return False
            record(stage_dir, sha, paths)
            st = load_state()
            if name not in st["done"]:
                st["done"].append(name)
            st["results"][name] = {"sha": sha, "files": len(paths), "verify": detail + " (recovered: landed before driver death)"}
            save_state(st)
            log(f"RECOVERED {name}: {sha} ({len(paths)} files, {detail})")
            return True
    return False

def dir_entries(path):
    d = gh_read("get_file_contents", {"owner": OWNER, "repo": REPO, "path": path, "ref": BRANCH})
    t = d["result"]["content"][0]["text"]
    return {e["name"]: e for e in json.loads(t) if e.get("type") == "file"}

def file_sha(path):
    """Blob SHA of one remote file via get_file_contents (no big dir listing)."""
    import re
    d = gh_read("get_file_contents", {"owner": OWNER, "repo": REPO, "path": path, "ref": BRANCH})
    m = re.search(r"SHA: ([0-9a-f]{40})", d["result"]["content"][0]["text"])
    if not m:
        raise ValueError(f"no SHA in get_file_contents result for {path}")
    return m.group(1)

def spot_check(stage_dir, paths):
    """Check up to 2 files' blob SHAs via per-file reads."""
    checked = 0
    for rel in paths[:2]:
        try:
            remote_sha = file_sha(rel)
        except Exception as e:
            return False, f"file read {rel} failed: {e}"
        local_sha = git_blob_sha(os.path.join(stage_dir, rel))
        if remote_sha != local_sha:
            return False, f"{rel} SHA mismatch remote={remote_sha} local={local_sha}"
        checked += 1
    return True, f"{checked} spot-checks OK"

def load_state():
    if os.path.exists(STATE):
        return json.load(open(STATE))
    return {"done": [], "results": {}}

def save_state(st):
    tmp = STATE + ".tmp"
    json.dump(st, open(tmp, "w"), indent=1)
    os.replace(tmp, STATE)

def push_batch(name, stage_dir, paths_file, message):
    st = load_state()
    if name in st["done"]:
        log(f"SKIP {name} (already done)")
        return True
    paths = [p for p in open(paths_file, 'rb').read().decode().split('\x00') if p]
    if recover_landed(name, stage_dir, paths, message):
        return True
    try:
        h0, m0 = head()
    except Exception as e:
        log(f"FAIL {name}: head check failed: {e}")
        return False
    log(f"PUSH {name}: {len(paths)} files, head={h0[:8]} msg={message!r}")
    try:
        out = subprocess.run(["/opt/hatch/bin/github", "push-files", "--owner", OWNER,
            "--repo", REPO, "--branch", BRANCH, "--message", message,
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
    # reconcile via head
    try:
        h1, m1 = head()
    except Exception as e:
        log(f"FAIL {name}: post-push head check failed: {e}")
        return False
    if sha is None:
        if h1 != h0 and m1 == message:
            sha = h1
            log(f"RECOVERED {name}: push landed despite unclear result, sha={sha[:8]}")
        else:
            log(f"FAIL {name}: no commit SHA and head unchanged ({h1[:8]}); NOT retrying automatically")
            return False
    if h1 != sha:
        log(f"FAIL {name}: head {h1[:8]} != push sha {sha[:8]} (another writer?); stopping")
        return False
    ok, detail = spot_check(stage_dir, paths)
    if not ok:
        log(f"FAIL {name}: landed as {sha[:8]} but verification failed: {detail}; stopping")
        return False
    record(stage_dir, sha, paths)
    st["done"].append(name)
    st["results"][name] = {"sha": sha, "files": len(paths), "verify": detail}
    save_state(st)
    log(f"OK {name}: {sha} ({len(paths)} files, {detail})")
    return True

def main():
    batches = []
    for i in range(1, 18):
        n = f"godwithin-b{i}"
        batches.append((n, os.path.join(S, n + "-stage"), os.path.join(S, n + ".paths"),
                        f"Sweep: godwithin sources (batch {i}/17)"))
    batches.append(("moveset-fill-main", os.path.join(S, "moveset-fill-main-stage"),
                    os.path.join(S, "moveset-fill-main.paths"),
                    "Sweep: moveset-fill scripts + reports"))
    for i in range(1, 10):
        n = f"moveset-fill-pooled-b{i}"
        batches.append((n, os.path.join(S, "moveset-fill-pooled-stage"), os.path.join(S, n + ".paths"),
                        f"Sweep: moveset-fill pooled_library split (batch {i}/9)"))
    for i in range(1, 56):
        n = f"moveset-fill-ms{i:02d}"
        batches.append((n, os.path.join(S, n + "-stage"), os.path.join(S, n + ".paths"),
                        f"Sweep: moveset-fill movesets (batch {i}/55)"))
    batches.append(("godwithin-followup", os.path.join(S, "godwithin-followup-stage"),
                    os.path.join(S, "godwithin-followup.paths"),
                    "Sweep: godwithin follow-up (UESP save-format docs + updated inventory)"))
    log(f"driver start: {len(batches)} batches")
    for name, sd, pf, msg in batches:
        if not push_batch(name, sd, pf, msg):
            log(f"DRIVER STOPPED at {name}")
            sys.exit(1)
    log("DRIVER COMPLETE: all batches pushed and verified")

if __name__ == "__main__":
    main()
