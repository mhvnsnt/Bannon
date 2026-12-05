#!/usr/bin/env python3
"""Lane C: land a local dir into a GitHub repo via the Git Data API
(snapshot-push), avoiding git's pack negotiation (which breaks on
partial/shallow clones of huge repos: it tries to enumerate all 110k objects).
Method: create blobs (stdin bodies, parallel), create trees bottom-up with
base_tree (so only deltas are sent), create commit, create branch ref.
Usage: land_api.py <owner/repo> <base_commit_sha> <src_dir> <dest_repo_path> <branch> <message_file>
Prints blob/tree/commit SHAs. Uses gh.sh (approved GH_TOKEN flow).
"""
import base64
import concurrent.futures
import hashlib
import json
import os
import subprocess
import sys

GH = "/home/hatch/workspace/bannon-merge-coordinator/gh.sh"

def gh_api_retry(method, path, payload=None, tries=5):
    """gh_api with retries on transient failures (timeouts, 422, empty JSON, 5xx)."""
    import time
    last = None
    TRANSIENT = ("timed out", "422", "unexpected end of JSON input",
                 "502", "503", "504", "connection reset", "EOF",
                 "failed to connect", "Temporary failure")
    for attempt in range(tries):
        try:
            return gh_api(method, path, payload)
        except RuntimeError as e:
            last = e
            if any(t in str(e) for t in TRANSIENT):
                time.sleep(8 * (attempt + 1))
                continue
            raise
    raise last

def gh_api(method, path, payload=None):
    """Call gh api with optional JSON payload on stdin. Returns parsed JSON."""
    cmd = [GH, "api", path]
    if method:
        cmd += ["-X", method]
    inp = None
    if payload is not None:
        inp = json.dumps(payload)
        cmd += ["-H", "Content-Type: application/json", "--input", "-"]
    r = subprocess.run(cmd, input=inp, capture_output=True, text=True)
    if r.returncode != 0:
        raise RuntimeError(f"gh api {method} {path} failed: {r.stderr.strip()[:500]}")
    return json.loads(r.stdout) if r.stdout.strip() else {}

def git_blob_sha(data: bytes) -> str:
    h = hashlib.sha1()
    h.update(b"blob %d\x00" % len(data))
    h.update(data)
    return h.hexdigest()

def main():
    repo, base, src_dir, dest, branch, msg_file = sys.argv[1:7]
    src_dir = os.path.abspath(src_dir)
    with open(msg_file) as f:
        message = f.read()
    # Collect files.
    rel_files = []
    for root, _, files in os.walk(src_dir):
        for fn in files:
            full = os.path.join(root, fn)
            rel_files.append((os.path.relpath(full, src_dir), full))
    rel_files.sort()
    print(f"{len(rel_files)} files -> {dest} on {repo} (base {base[:8]})", flush=True)

    # 1. Create blobs in parallel. Files >2 MB raw are split into <=2 MB
    # chunks (API transport 413s above ~3.5 MB escaped) with a reassembly note.
    CHUNK = 2000000
    # Expand rel_files into (rel, data) upload units.
    units = []  # (rel, data)
    for rel, full in rel_files:
        with open(full, "rb") as f:
            data = f.read()
        if len(data) <= CHUNK:
            units.append((rel, data))
        else:
            n = (len(data) + CHUNK - 1) // CHUNK
            sha256 = hashlib.sha256(data).hexdigest()
            for i in range(n):
                units.append((f"{rel}.part{i:02d}", data[i * CHUNK:(i + 1) * CHUNK]))
            note = (f"Split of {rel} (original {len(data)} bytes, sha256 {sha256}, "
                    f"{n} chunks of <= {CHUNK} bytes).\n"
                    f"Reassemble with: cat {rel}.part* > {rel}\n"
                    f"Then verify: sha256sum {rel} == {sha256}\n")
            units.append((f"{rel}.REASSEMBLY.txt", note.encode()))
    print(f"{len(rel_files)} files -> {len(units)} upload units (split >2 MB)", flush=True)

    def make_blob(item):
        rel, data = item
        expect = git_blob_sha(data)
        try:
            res = gh_api_retry("POST", f"repos/{repo}/git/blobs",
                         {"content": base64.b64encode(data).decode(), "encoding": "base64"})
        except RuntimeError as e:
            raise RuntimeError(f"blob POST failed for {rel} ({len(data)} bytes): {e}")
        sha = res["sha"]
        if sha != expect:
            raise RuntimeError(f"blob SHA mismatch for {rel}: api {sha} != local {expect}")
        return rel, sha
    blobs = {}
    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as ex:
        for rel, sha in ex.map(make_blob, units):
            blobs[rel] = sha
    print(f"blobs created: {len(blobs)}", flush=True)

    # 2. Build the dest subtree bottom-up (local tree assembly, then one API call).
    # tree_map: nested dict
    tree_map = {}
    for rel, sha in blobs.items():
        parts = rel.split(os.sep)
        node = tree_map
        for part in parts[:-1]:
            node = node.setdefault(part, {})
        node[parts[-1]] = sha
    def api_tree(node, base_tree=None, label=""):
        # Build a tree, chunking to <=100 entries per API call (GitHub's tree
        # API times out on large single trees). Chunks chain via base_tree.
        entries = []
        for name in sorted(node):
            v = node[name]
            if isinstance(v, dict):
                sub = api_tree(v, label=label + "/" + name)
                entries.append({"path": name, "mode": "040000", "type": "tree", "sha": sub})
            else:
                entries.append({"path": name, "mode": "100644", "type": "blob", "sha": v})
        CH = 100
        cur_base = base_tree
        sha = None
        n_chunks = (len(entries) + CH - 1) // CH
        for i in range(0, len(entries), CH):
            chunk = entries[i:i + CH]
            payload = {"tree": chunk}
            if cur_base:
                payload["base_tree"] = cur_base
            print(f"  tree {label or '/'}: chunk {i//CH + 1}/{n_chunks} ({len(chunk)} entries, base={'yes' if cur_base else 'no'})", flush=True)
            res = gh_api_retry("POST", f"repos/{repo}/git/trees", payload)
            sha = res["sha"]
            print(f"  tree {label or '/'}: chunk {i//CH + 1}/{n_chunks} -> {sha[:12]}", flush=True)
            cur_base = sha
        return sha
    dest_tree_sha = api_tree(tree_map)
    print(f"dest tree {dest}: {dest_tree_sha}", flush=True)

    # 3. Splice up to root using base_tree (fetch base tree SHAs via API).
    base_commit = gh_api_retry(None, f"repos/{repo}/git/commits/{base}")
    cur_tree = base_commit["tree"]["sha"]
    parts = dest.split("/")
    # Walk down to the parent of dest, recording tree SHAs.
    stack = []
    for part in parts[:-1]:
        t = gh_api_retry(None, f"repos/{repo}/git/trees/{cur_tree}")
        entry = [e for e in t["tree"] if e["path"] == part and e["type"] == "tree"]
        if not entry:
            raise RuntimeError(f"{part} not a tree in {cur_tree}")
        stack.append((cur_tree, part))
        cur_tree = entry[0]["sha"]
    # cur_tree is the parent tree of the final component.
    new_sha = gh_api_retry("POST", f"repos/{repo}/git/trees",
                     {"base_tree": cur_tree,
                      "tree": [{"path": parts[-1], "mode": "040000", "type": "tree", "sha": dest_tree_sha}]})["sha"]
    for parent_tree, child_name in reversed(stack):
        new_sha = gh_api_retry("POST", f"repos/{repo}/git/trees",
                         {"base_tree": parent_tree,
                          "tree": [{"path": child_name, "mode": "040000", "type": "tree", "sha": new_sha}]})["sha"]
    root_tree = new_sha
    print(f"root tree: {root_tree}", flush=True)

    # 4. Commit + branch ref.
    commit = gh_api_retry("POST", f"repos/{repo}/git/commits",
                    {"message": message, "tree": root_tree, "parents": [base]})
    commit_sha = commit["sha"]
    print(f"commit: {commit_sha}", flush=True)
    ref = gh_api_retry("POST", f"repos/{repo}/git/refs",
                 {"ref": f"refs/heads/{branch}", "sha": commit_sha})
    print(f"branch {branch} -> {ref['object']['sha']}", flush=True)

if __name__ == "__main__":
    main()
