#!/usr/bin/env python3
"""Lane B general Git Data API pusher — VM ADAPTATION (lane k5).

Identical to reconvert-waves/tools/api_push.py except load_token():
GITHUB_TOKEN env -> ~/.git-credentials PAT -> local .env fallback.
Token is never printed.

Blobs -> trees (BOTTOM-UP: leaf subtrees first, then parents, then root —
a single flat tree times out on large sets) -> commit -> branch ref -> PR
(optional, last batch only).

Reads local files as plain bytes; no git commands, no local clone.
Token from ~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN).
Never prints the token.

Manifest: TSV, one file per line: <source_path>\t<dest_path>[\t<size_bytes>]
Source paths may be absolute or relative to --src-root (default ~/workspace).

Usage:
  python3 api_push.py --repo mhvnsnt/Bannon --base muse/web-upgrade \
    --branch muse/sweep-verify-canon --manifest batches/b1.tsv \
    --message "Sweep: ..." [--create-pr --pr-title T --pr-body-file F] [--resume]

  --resume: branch may already exist; use its tip as the parent commit
    (for multi-commit pushes). Without --resume the branch must NOT exist.
  --create-pr: open the PR after this commit (use on the LAST batch only).
"""
import argparse
import base64
import http.client
import json
import os
import sys
import threading
import time
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed
from datetime import datetime, timezone

API = "https://api.github.com"
AUTHOR_NAME = "mhvnsnt"
AUTHOR_EMAIL = "197314870+mhvnsnt@users.noreply.github.com"
TOKEN = None
RATE = {"remaining": 99999, "reset": 0}
RATE_LOCK = threading.Lock()


def load_token():
    """VM adaptation (lane k5): GITHUB_TOKEN env -> ~/.git-credentials PAT
    (the VM's Data API auth, per lane (k)) -> local .env fallback."""
    import re as _re
    t = os.environ.get("GITHUB_TOKEN")
    if t:
        return t
    cred = os.path.expanduser("~/.git-credentials")
    if os.path.exists(cred):
        for line in open(cred):
            m = _re.search(r'https?://[^:]+:([^@]+)@github\.com', line.strip())
            if m:
                return m.group(1)
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    if os.path.exists(env_path):
        with open(env_path) as f:
            for line in f:
                line = line.strip()
                if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                    val = line.split("=", 1)[1].strip().strip('"').strip("'")
                    if val:
                        return val
    raise SystemExit("no GitHub token: set GITHUB_TOKEN or arrange ~/.git-credentials")


def api(method, path, payload=None):
    global RATE
    url = API + path
    data = None
    headers = {
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "muse-sweep-lane-b",
    }
    if payload is not None:
        data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    last_err = None
    backoff = (5, 15, 30, 60)
    for attempt in range(5):
        try:
            with urllib.request.urlopen(req, timeout=180) as resp:
                try:
                    with RATE_LOCK:
                        RATE["remaining"] = int(resp.headers.get("X-RateLimit-Remaining", RATE["remaining"]))
                        RATE["reset"] = int(resp.headers.get("X-RateLimit-Reset", RATE["reset"]))
                except (TypeError, ValueError):
                    pass
                body = resp.read().decode("utf-8")
                return resp.status, json.loads(body) if body else {}
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", "replace")
            if e.code == 403 and "rate limit" in body.lower():
                # Secondary limits flap and their message variants don't always
                # contain the word "secondary". Trust the remaining budget:
                # sleep-until-reset ONLY when remaining is actually 0.
                try:
                    rem = int(e.headers.get("X-RateLimit-Remaining", "99999"))
                except (TypeError, ValueError):
                    rem = 99999
                if rem > 0:
                    print(f"Secondary/flapping rate limit (remaining={rem}) — sleeping 60s", flush=True)
                    time.sleep(60)
                    continue
                with RATE_LOCK:
                    reset = RATE["reset"]
                wait = max(0, reset - int(time.time())) + 10
                print(f"RATE LIMITED — sleeping {wait}s until reset", flush=True)
                time.sleep(wait)
                continue
            if e.code in (500, 502, 503, 504) and attempt < 4:
                last_err = e
                time.sleep(backoff[attempt])
                continue
            raise SystemExit(f"API {method} {path} -> HTTP {e.code}: {body[:800]}")
        except (urllib.error.URLError, TimeoutError,
                http.client.HTTPException, ConnectionError) as e:
            if attempt < 4:
                last_err = e
                time.sleep(backoff[attempt])
                continue
            raise SystemExit(f"API {method} {path} -> network error: {e}")
    raise SystemExit(f"API {method} {path} failed after retries: {last_err}")


def rate_guard():
    """Pause if the remaining budget is low."""
    with RATE_LOCK:
        remaining, reset = RATE["remaining"], RATE["reset"]
    if remaining < 100 and reset:
        wait = max(0, reset - int(time.time())) + 10
        print(f"Rate budget low ({remaining} left) — sleeping {wait}s", flush=True)
        time.sleep(wait)


def main():
    global TOKEN
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", required=True)
    ap.add_argument("--base", required=True)
    ap.add_argument("--branch", required=True)
    ap.add_argument("--manifest", required=True)
    ap.add_argument("--message", required=True)
    ap.add_argument("--src-root", default=os.path.expanduser("~/workspace"))
    ap.add_argument("--create-pr", action="store_true")
    ap.add_argument("--pr-title", default="")
    ap.add_argument("--pr-body-file", default="")
    ap.add_argument("--resume", action="store_true")
    ap.add_argument("--state-file", default="")
    ap.add_argument("--blob-state", default="",
                    help="JSONL file recording uploaded blobs (dest -> sha); "
                    "lets a failed push resume without re-uploading.")
    ap.add_argument("--workers", type=int, default=1,
                    help="Concurrent blob-upload threads (default 1). "
                    "Use 4 for very large sets (8k+ files).")
    args = ap.parse_args()
    TOKEN = load_token()

    # 1. Read manifest + pre-flight: every source file must exist.
    files = []  # (src_abs, dest, size)
    with open(args.manifest) as f:
        for ln, line in enumerate(f, 1):
            line = line.rstrip("\n")
            if not line or line.startswith("#"):
                continue
            parts = line.split("\t")
            if len(parts) < 2:
                raise SystemExit(f"Manifest line {ln}: need src<TAB>dst")
            src, dest = parts[0], parts[1]
            src_abs = src if os.path.isabs(src) else os.path.join(args.src_root, src)
            if not os.path.isfile(src_abs):
                raise SystemExit(f"Manifest line {ln}: MISSING source file: {src_abs}")
            size = os.path.getsize(src_abs)
            if len(parts) >= 3 and parts[2].strip():
                want = int(parts[2])
                if want != size:
                    print(f"WARNING line {ln}: size changed {want} -> {size}: {src}")
            files.append((src_abs, dest, size))
    total = sum(s for _, _, s in files)
    print(f"Manifest: {len(files)} files, {total/1048576:.1f} MB", flush=True)

    # 2. Parent commit: branch tip (--resume) or base tip (new branch).
    _, base_branch = api("GET", f"/repos/{args.repo}/branches/{args.base}")
    base_sha = base_branch["commit"]["sha"]
    parent_sha = base_sha
    branch_exists = False
    try:
        _, br = api("GET", f"/repos/{args.repo}/branches/{args.branch}")
        branch_exists = True
        parent_sha = br["commit"]["sha"]
    except SystemExit as e:
        if "HTTP 404" not in str(e):
            raise
    if branch_exists and not args.resume:
        raise SystemExit(f"Branch {args.branch} already exists — pass --resume to append.")
    if not branch_exists and args.resume:
        print(f"Branch {args.branch} does not exist yet — creating from base.")
    print(f"Parent commit: {parent_sha[:12]} ({'branch tip' if branch_exists else 'base ' + args.base})", flush=True)
    _, parent_commit = api("GET", f"/repos/{args.repo}/git/commits/{parent_sha}")
    parent_tree = parent_commit["tree"]["sha"]

    # 3. Blobs (resumable via --blob-state; GitHub's git API occasionally
    # returns a spurious 404 on blob creation — retry those).
    done = {}
    if args.blob_state and os.path.isfile(args.blob_state):
        with open(args.blob_state) as f:
            for line in f:
                line = line.strip()
                if line:
                    rec = json.loads(line)
                    done[rec["dest"]] = rec["sha"]
        print(f"Blob state: {len(done)} already uploaded, resuming.", flush=True)
    state_fh = open(args.blob_state, "a") if args.blob_state else None
    state_lock = threading.Lock()
    results = {}  # dest -> sha (for uploads done in this run)
    progress_lock = threading.Lock()
    progress = {"n": 0}

    def upload_one(src_abs, dest):
        rate_guard()
        with open(src_abs, "rb") as f:
            content = base64.b64encode(f.read()).decode("ascii")
        blob = None
        for attempt in range(4):
            try:
                _, blob = api("POST", f"/repos/{args.repo}/git/blobs",
                              {"content": content, "encoding": "base64"})
                break
            except SystemExit as e:
                if "HTTP 404" in str(e) and attempt < 3:
                    wait = (5, 15, 30)[attempt]
                    print(f"  blob 404 (transient?) for {dest} — retry {attempt+1}/3 after {wait}s", flush=True)
                    time.sleep(wait)
                    continue
                raise
        if state_fh:
            with state_lock:
                state_fh.write(json.dumps({"dest": dest, "sha": blob["sha"]}) + "\n")
                state_fh.flush()
        with progress_lock:
            progress["n"] += 1
            n = progress["n"]
        total_todo = len(files) - len(done)
        if n % 100 == 0 or n == total_todo:
            with RATE_LOCK:
                left = RATE["remaining"]
            print(f"  blobs {n}/{total_todo} uploaded (rate left: {left})", flush=True)
        return dest, blob["sha"]

    todo = [(src, dest) for src, dest, _ in files if dest not in done]
    if args.workers > 1 and todo:
        with ThreadPoolExecutor(max_workers=args.workers) as ex:
            futs = {ex.submit(upload_one, src, dest): dest for src, dest in todo}
            for fut in as_completed(futs):
                dest, sha = fut.result()  # raises on failure, aborting the run
                results[dest] = sha
    else:
        for i, (src_abs, dest) in enumerate(todo, 1):
            d, sha = upload_one(src_abs, dest)
            results[d] = sha
    if state_fh:
        state_fh.close()
    entries = []
    for src_abs, dest, size in files:
        sha = done.get(dest) or results.get(dest)
        if not sha:
            raise SystemExit(f"Internal error: no blob SHA for {dest}")
        entries.append({"path": dest, "mode": "100644", "type": "blob", "sha": sha})
    print(f"  blobs done: {len(entries)} total ({len(done)} resumed + {len(results)} uploaded)", flush=True)

    # 4. Tree — BOTTOM-UP, not flat. A single flat tree with 773 entries
    # against the ~13k-entry base tree times out (HTTP 422, 2026-11-20).
    # Build leaf subtrees first (small, fast), then parents, then root.
    # Directory SHAs in the base are looked up lazily (cached), so this
    # works even when the recursive tree listing would be truncated.
    tree_cache = {}   # tree SHA -> {name: (type, sha)}
    dir_sha_cache = {"": parent_tree}

    def fetch_tree(sha):
        if sha not in tree_cache:
            _, t = api("GET", f"/repos/{args.repo}/git/trees/{sha}")
            tree_cache[sha] = {e["path"]: (e["type"], e["sha"]) for e in t["tree"]}
        return tree_cache[sha]

    def get_dir_sha(path):
        """Base-tree SHA for a directory path, or None if it doesn't exist."""
        if path in dir_sha_cache:
            return dir_sha_cache[path]
        parent, _, name = path.rpartition("/")
        parent_sha = get_dir_sha(parent)
        if parent_sha is None:
            dir_sha_cache[path] = None
            return None
        entries_map = fetch_tree(parent_sha)
        ent = entries_map.get(name)
        sha = ent[1] if ent and ent[0] == "tree" else None
        dir_sha_cache[path] = sha
        return sha

    # Group blob entries by directory; collect every ancestor dir.
    import posixpath
    files_by_dir = {}
    all_dirs = set()
    for ent in entries:
        d = posixpath.dirname(ent["path"])
        files_by_dir.setdefault(d, []).append(ent)
        while d:
            all_dirs.add(d)
            d = posixpath.dirname(d)
    built = {}  # dir path -> new tree SHA

    def create_tree(payload, label):
        """POST a tree with 404 retries (GitHub's git API 404s spuriously).
        On final failure, print the failing subtree's entries for diagnosis."""
        for attempt in range(4):
            try:
                _, t = api("POST", f"/repos/{args.repo}/git/trees", payload)
                return t["sha"]
            except SystemExit as e:
                if "HTTP 404" in str(e) and attempt < 3:
                    wait = (5, 15, 30)[attempt]
                    print(f"  tree 404 (transient?) for {label} — retry {attempt+1}/3 after {wait}s", flush=True)
                    time.sleep(wait)
                    continue
                print(f"  TREE CREATE FAILED for {label}: {e}", flush=True)
                print(f"  base_tree: {payload.get('base_tree')}", flush=True)
                for ent in payload["tree"][:20]:
                    print(f"    {ent['type']} {ent['sha']} {ent['path']}", flush=True)
                if len(payload["tree"]) > 20:
                    print(f"    ... +{len(payload['tree'])-20} more entries", flush=True)
                raise

    for d in sorted(all_dirs, key=lambda p: p.count("/"), reverse=True):
        sub = []
        for ent in files_by_dir.get(d, []):
            sub.append({"path": posixpath.basename(ent["path"]), "mode": "100644",
                        "type": "blob", "sha": ent["sha"]})
        for child in sorted(all_dirs):
            if posixpath.dirname(child) == d and child in built:
                sub.append({"path": posixpath.basename(child), "mode": "040000",
                            "type": "tree", "sha": built[child]})
        payload = {"tree": sub}
        base_sha = get_dir_sha(d)
        if base_sha:
            payload["base_tree"] = base_sha
        built[d] = create_tree(payload, d or "(root)")
    # Root tree: top-level dirs + any root-level files.
    root_entries = []
    for ent in files_by_dir.get("", []):
        root_entries.append({"path": ent["path"], "mode": "100644",
                             "type": "blob", "sha": ent["sha"]})
    for d in sorted(all_dirs):
        if "/" not in d and d in built:
            root_entries.append({"path": d, "mode": "040000",
                                 "type": "tree", "sha": built[d]})
    root_sha = create_tree({"base_tree": parent_tree, "tree": root_entries}, "(root)")
    tree = {"sha": root_sha}
    print(f"Tree: {tree['sha']} (bottom-up, {len(all_dirs)} subtrees)", flush=True)

    # 5. Commit.
    now = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    who = {"name": AUTHOR_NAME, "email": AUTHOR_EMAIL, "date": now}
    _, commit = api("POST", f"/repos/{args.repo}/git/commits", {
        "message": args.message, "tree": tree["sha"],
        "parents": [parent_sha], "author": who, "committer": who,
    })
    new_sha = commit["sha"]
    print(f"Commit: {new_sha}", flush=True)
    # Verify the commit actually persisted — on 2026-11-20 GitHub returned
    # a commit SHA and then the object 404'd (lost in a backend hiccup).
    # Never PATCH a ref to a phantom commit.
    try:
        api("GET", f"/repos/{args.repo}/git/commits/{new_sha}")
    except SystemExit as e:
        raise SystemExit(f"Commit {new_sha} did not persist (GET failed: {e}) — "
                         "re-run; blobs/trees are content-determined and safe to redo.")

    # 6. Ref (create or update).
    if branch_exists:
        api("PATCH", f"/repos/{args.repo}/git/refs/heads/{args.branch}",
            {"sha": new_sha, "force": False})
        print(f"Branch {args.branch} updated.", flush=True)
    else:
        api("POST", f"/repos/{args.repo}/git/refs",
            {"ref": f"refs/heads/{args.branch}", "sha": new_sha})
        print(f"Branch {args.branch} created.", flush=True)

    if args.state_file:
        with open(args.state_file, "a") as f:
            f.write(f"{args.branch}\t{new_sha}\t{len(files)}\t{total}\n")

    # 7. PR (last batch only).
    if args.create_pr:
        body = ""
        if args.pr_body_file:
            with open(args.pr_body_file) as f:
                body = f.read()
        _, pr = api("POST", f"/repos/{args.repo}/pulls", {
            "title": args.pr_title or args.message.split("\n")[0],
            "head": args.branch, "base": args.base, "body": body,
        })
        print(f"PR created: #{pr['number']} {pr['html_url']}", flush=True)
        # Verify file counts (paginate).
        n_files, added, modified, deleted = 0, 0, 0, 0
        page = 1
        while True:
            _, fl = api("GET", f"/repos/{args.repo}/pulls/{pr['number']}/files?per_page=100&page={page}")
            if not fl:
                break
            for x in fl:
                n_files += 1
                if x["status"] == "added":
                    added += 1
                elif x["status"] == "modified":
                    modified += 1
                elif x["status"] == "removed":
                    deleted += 1
            page += 1
        print(f"PR files: {n_files} total, {added} added, {modified} modified, {deleted} deleted", flush=True)
        if deleted:
            print("WARNING: deletions present — inspect before merging.", flush=True)
        if args.state_file:
            with open(args.state_file, "a") as f:
                f.write(f"PR\t{pr['number']}\t{pr['html_url']}\t{n_files}\t{added}\t{modified}\t{deleted}\n")


if __name__ == "__main__":
    main()
