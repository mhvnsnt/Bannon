#!/usr/bin/env python3
"""Push a single-parent commit to a branch via the GitHub Git Data API.

Usage: push_branch_commit.py <branch> <parent_sha> <entries_json> <message>
  entries_json: [{"path": "...", "local": "<local file path>"}, ...]
  Creates blobs from local files, builds a tree on the parent's tree,
  creates the commit, updates the branch ref (no force), verifies.

Auth: uses ~/workspace/bannon-merge-coordinator/gh.sh (PAT from .env).
"""
import base64
import json
import os
import subprocess
import sys

COORD = os.path.expanduser("~/workspace/bannon-merge-coordinator")


def gh(*args, input_json=None):
    cmd = ["./gh.sh", "api"] + list(args)
    if input_json is not None:
        cmd += ["--input", "-"]
    p = subprocess.run(cmd, input=json.dumps(input_json) if input_json is not None else None,
                       capture_output=True, text=True, cwd=COORD)
    if p.returncode != 0:
        print(f"GH FAILED: {' '.join(cmd)}\n{p.stdout}\n{p.stderr}", file=sys.stderr)
        sys.exit(1)
    return json.loads(p.stdout) if p.stdout.strip() else {}


def main():
    branch, parent_sha, entries_path, message = sys.argv[1:5]
    with open(entries_path) as f:
        entries = json.load(f)

    tree_entries = []
    for e in entries:
        with open(e["local"], "rb") as f:
            data = f.read()
        blob = gh("repos/mhvnsnt/Bannon/git/blobs",
                  input_json={"content": base64.b64encode(data).decode(),
                              "encoding": "base64"})
        print(f"blob {e['path']} ({len(data)} B) -> {blob['sha']}")
        tree_entries.append({"path": e["path"], "mode": "100644",
                             "type": "blob", "sha": blob["sha"]})

    parent = gh(f"repos/mhvnsnt/Bannon/git/commits/{parent_sha}")
    base_tree = parent["tree"]["sha"]
    print(f"parent tree: {base_tree}")

    tree = gh("repos/mhvnsnt/Bannon/git/trees",
              input_json={"base_tree": base_tree, "tree": tree_entries})
    print(f"new tree: {tree['sha']}")

    commit = gh("repos/mhvnsnt/Bannon/git/commits", input_json={
        "message": message,
        "tree": tree["sha"],
        "parents": [parent_sha],
    })
    new_sha = commit["sha"]
    print(f"new commit: {new_sha}")

    gh("-X", "PATCH", f"repos/mhvnsnt/Bannon/git/refs/heads/{branch}",
       input_json={"sha": new_sha, "force": False})
    print("ref updated")

    br = gh(f"repos/mhvnsnt/Bannon/branches/{branch}")
    assert br["commit"]["sha"] == new_sha, "branch head mismatch!"
    print(f"VERIFIED: {branch} @ {new_sha}")

    # Verify each blob on origin matches the local file's git hash.
    for e in entries:
        got = gh(f"repos/mhvnsnt/Bannon/contents/{e['path']}?ref={branch}")
        want = subprocess.run(["git", "hash-object", e["local"]],
                              capture_output=True, text=True).stdout.strip()
        assert got["sha"] == want, f"blob mismatch on {e['path']}: {got['sha']} != {want}"
        print(f"blob verified on origin: {e['path']} {want}")
    print("ALL VERIFIED")


if __name__ == "__main__":
    main()
