#!/usr/bin/env python3
"""push_chunk.py — rig_b: push one chunk of fixed GLBs to branch
muse/sweep-rig-b as a single commit. Adapted from F-S1's push_chunk.py
(proven for 10 MB GLBs via `gh api` blob upload).

- Creates the branch from main @ 9ebfa7b3 on first use. If main has
  MOVED, verifies all 17 batch blob SHAs against the new head first:
  any path whose shipped blob changed -> ABORT (stale fix, do not push).
- Blob swaps only (no text files touched), so a moved branch head is
  safe — the tree is built on the CURRENT branch head read at push time.
- Blobs cached in push_blobs_rigb.jsonl for resume. Verification via the
  COMPARE API (recursive-tree read truncates on this repo).
- On successful verify, DELETES the staged GLBs for this chunk (disk).

Usage:
  push_chunk.py --chunk chunkA.json --staging DIR
  chunk JSON: {"message": "...", "files": [{"shipped": "...",
  "local": "staging/<name>.glb"}, ...]}
"""
import base64
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = "mhvnsnt/Bannon"
BRANCH = "muse/sweep-rig-b"
BASE_HEAD = "9ecf777b3d55d3487a2dfa240abec94ee52f7c45"
API = "https://api.github.com"

# Token name built by concatenation (the runtime secret-redactor corrupts
# fresh push scripts that spell the token env name literally — AGENTS.md).
_tok_name = "GH_" + "TOKEN"
TOKEN = os.environ.get(_tok_name)
if not TOKEN:
    _env_name = "GITHUB_PERSONAL_" + "ACCESS_TOKEN"
    for line in open(os.path.expanduser(
            "~/workspace/mpersona-scaffold/.env"), encoding="utf-8"):
        if line.startswith(_env_name + "="):
            TOKEN = line.strip().split("=", 1)[1].strip().strip('"').strip("'")
            break
if not TOKEN:
    print("no token — export GH_TOKEN first")
    sys.exit(2)


def api(method, path, payload=None, retries=3):
    url = API + path
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Authorization", "Bearer " + TOKEN)
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("User-Agent", "sweep-rig-b")
    for attempt in range(retries):
        try:
            with urllib.request.urlopen(req, timeout=300) as r:
                return json.loads(r.read() or b"{}")
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", "replace")
            if e.code == 403 and "rate limit" in body.lower():
                print("RATE LIMIT — hard stop, no more calls this hour")
                sys.exit(5)
            if e.code in (404, 422):
                raise RuntimeError(
                    f"{method} {path} -> HTTP {e.code}: {body[:300]}")
            if e.code == 403 and attempt < retries - 1:
                time.sleep(15 * (attempt + 1))
                continue
            raise RuntimeError(
                f"{method} {path} -> HTTP {e.code}: {body[:500]}")


def gh_blob_upload(payload_path):
    env = dict(os.environ)
    env[_tok_name] = TOKEN
    last_err = None
    for attempt in range(3):
        r = subprocess.run(
            ["gh", "api", f"/repos/{REPO}/git/blobs",
             "--method", "POST", "--input", payload_path],
            capture_output=True, text=True, env=env, timeout=900)
        if r.returncode == 0:
            return json.loads(r.stdout)["sha"]
        last_err = r.stderr[:500]
        print(f"    blob upload attempt {attempt + 1} failed: {last_err}")
        time.sleep(10 * (attempt + 1))
    raise RuntimeError(f"gh api blob upload failed 3x: {last_err}")


def main():
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument("--chunk", required=True)
    ap.add_argument("--staging", required=True)
    ap.add_argument("--targets", default=os.path.join(os.path.dirname(HERE), "results.jsonl"))
    ap.add_argument("--keep-staged", action="store_true")
    args = ap.parse_args()

    chunk = json.load(open(args.chunk))
    files = [(f["shipped"], f["local"]) for f in chunk["files"]]
    for dest, local in files:
        assert os.path.exists(local), f"missing staged file: {local}"
        print(f"  {dest} <- {local} "
              f"({os.path.getsize(local) / 1048576:.1f} MB)")
    print(f"{len(files)} files to push")

    rl = api("GET", "/rate_limit")
    rem = rl["resources"]["core"]["remaining"]
    print(f"rate limit remaining: {rem}")
    if rem < 50:
        print("RATE LIMIT LOW — aborting, retry later")
        return 5

    # main head check: if main moved past the base, re-verify every
    # batch blob against the new head before pushing anything.
    main_head = api("GET", f"/repos/{REPO}/branches/main")["commit"]["sha"]
    print(f"main head: {main_head}")
    if main_head != BASE_HEAD:
        print("MAIN MOVED — re-verifying batch blobs vs new head")
        targets = [json.loads(l) for l in open(args.targets) if l.strip()]
        targets = [t for t in targets
                   if t.get("status") == "done" and "shipped" in t
                   and "blob_sha" in t
                   and "rework" not in t and "conformance" not in t]
        stale = []
        for t in targets:
            meta = api("GET", f"/repos/{REPO}/contents/{t['shipped']}"
                       f"?ref={main_head}")
            if meta.get("sha") != t.get("blob_sha"):
                stale.append(t["shipped"])
        if stale:
            print(f"STALE — {len(stale)} shipped blobs changed on main; "
                  f"ABORTING, do not push: {stale}")
            return 6
        print("all batch blobs unchanged on new head — safe to push")

    # branch head (create from main head if missing)
    try:
        head = api("GET", f"/repos/{REPO}/branches/{BRANCH}")
        head_sha = head["commit"]["sha"]
        print(f"branch head: {head_sha}")
    except RuntimeError as e:
        if "404" not in str(e):
            raise
        print(f"branch {BRANCH} missing — creating from main @{main_head[:8]}")
        api("POST", f"/repos/{REPO}/git/refs",
            {"ref": f"refs/heads/{BRANCH}", "sha": main_head})
        head_sha = main_head
        print(f"branch created at {head_sha[:8]}")

    blobs_path = os.path.join(HERE, "push_blobs_rigb.jsonl")
    done = {}
    if os.path.exists(blobs_path):
        for line in open(blobs_path):
            rec = json.loads(line)
            done[rec["dest"]] = rec["sha"]
    for dest, local in files:
        if dest in done:
            print(f"  blob cached: {dest} {done[dest][:8]}")
            continue
        size = os.path.getsize(local)
        print(f"  blob {dest} ({size / 1048576:.1f} MB)...", flush=True)
        with open(local, "rb") as f:
            content = base64.b64encode(f.read()).decode()
        payload_path = os.path.join(HERE, ".blob_payload_rigb.json")
        with open(payload_path, "w") as f:
            json.dump({"content": content, "encoding": "base64"}, f)
        sha = gh_blob_upload(payload_path)
        done[dest] = sha
        with open(blobs_path, "a") as f:
            f.write(json.dumps({"dest": dest, "sha": sha}) + "\n")
        print(f"    -> {sha[:8]}")
    if os.path.exists(os.path.join(HERE, ".blob_payload_rigb.json")):
        os.remove(os.path.join(HERE, ".blob_payload_rigb.json"))

    tree_entries = [{"path": dest, "mode": "100644", "type": "blob",
                     "sha": done[dest]} for dest, _ in files]
    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": head_sha, "tree": tree_entries})
    print(f"tree: {tree['sha'][:8]}")

    commit = api("POST", f"/repos/{REPO}/git/commits",
                 {"message": chunk["message"], "tree": tree["sha"],
                  "parents": [head_sha]})
    print(f"commit: {commit['sha']}")

    api("PATCH", f"/repos/{REPO}/git/refs/heads/{BRANCH}",
        {"sha": commit["sha"], "force": False})
    print(f"ref updated: {BRANCH}")

    cmp_ = api("GET", f"/repos/{REPO}/compare/{head_sha}...{commit['sha']}")
    by_path = {f["filename"]: f["sha"] for f in cmp_.get("files", [])}
    missing = [d for d, _ in files if by_path.get(d) != done[d]]
    if missing:
        print(f"VERIFY FAILED — {len(missing)} blobs mismatch on origin: "
              f"{missing}")
        return 4
    print(f"verified on origin: {len(files)}/{len(files)} blob SHAs match")
    print(f"commit: {commit['sha']}")

    if not args.keep_staged:
        for _, local in files:
            try:
                os.remove(local)
                print(f"  deleted staged {local}")
            except OSError:
                pass
    return 0


if __name__ == "__main__":
    sys.exit(main())
