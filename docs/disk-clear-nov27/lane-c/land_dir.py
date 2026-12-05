#!/usr/bin/env python3
"""Lane C: build a commit via pure git plumbing (no working tree, no index,
no promisor fetch). Proven method (vector-strip lane): hash-object + mktree
+ commit-tree + push. Used for landing data dirs into Bannon main.
Usage: land_dir.py <repo_dir> <src_dir> <dest_repo_path> <branch> <message_file>
- repo_dir: the landing clone (partial, blob:none, has main head + trees)
- src_dir: local dir whose files land at dest_repo_path
- dest_repo_path: e.g. docs/lane-records/merge-coordinator
- branch: branch to push (created from HEAD)
- message_file: commit message text file
Prints the new commit SHA. Push is done separately by the caller.
"""
import os
import subprocess
import sys

def git(repo, *args, input_text=None):
    r = subprocess.run(["git", "-C", repo] + list(args),
                       input=input_text, capture_output=True, text=True)
    if r.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} failed: {r.stderr.strip()}")
    return r.stdout

def ls_tree(repo, treeish):
    """Return list of (mode, type, sha, name) for a tree."""
    out = git(repo, "ls-tree", treeish)
    entries = []
    for line in out.splitlines():
        meta, _, name = line.partition("\t")
        mode, typ, sha = meta.split()
        entries.append((mode, typ, sha, name))
    return entries

def main():
    repo, src_dir, dest, branch, msg_file = sys.argv[1:6]
    src_dir = os.path.abspath(src_dir)
    with open(msg_file) as f:
        message = f.read()
    head = git(repo, "rev-parse", "HEAD").strip()
    root_tree = git(repo, "rev-parse", "HEAD^{tree}").strip()

    # 1. Hash all files under src_dir, build the dest subtree bottom-up.
    # Collect relative paths.
    rel_files = []
    for root, _, files in os.walk(src_dir):
        for fn in files:
            full = os.path.join(root, fn)
            rel = os.path.relpath(full, src_dir)
            rel_files.append((rel, full))
    rel_files.sort()
    # Build nested dict of path -> blob sha
    def hash_file(full):
        out = git(repo, "hash-object", "-w", full)
        return out.strip()
    # Build tree recursively from a dict: {name: ('blob', sha) or ('tree', {..})}
    tree_map = {}
    for rel, full in rel_files:
        parts = rel.split(os.sep)
        node = tree_map
        for part in parts[:-1]:
            node = node.setdefault(part, {})
        node[parts[-1]] = ("blob", hash_file(full))
    def build_tree(node):
        lines = []
        for name in sorted(node):
            val = node[name]
            if val[0] == "blob":
                lines.append(f"100644 blob {val[1]}\t{name}")
            else:
                sub_sha = build_tree(val)
                lines.append(f"040000 tree {sub_sha}\t{name}")
        out = git(repo, "mktree", "--missing", input_text="\n".join(lines) + "\n")
        return out.strip()
    dest_tree_sha = build_tree(tree_map)

    # 2. Splice dest subtree into the main tree, walking down dest's parents.
    parts = dest.split("/")
    # Walk from root: keep a stack of (tree_sha, name) for each level.
    cur_tree = root_tree
    stack = []  # (parent_tree_sha, child_name, child_tree_sha or None)
    for part in parts[:-1]:
        entries = ls_tree(repo, cur_tree)
        found = [e for e in entries if e[3] == part and e[1] == "tree"]
        if not found:
            raise RuntimeError(f"path component {part} not a tree in {cur_tree}")
        stack.append((cur_tree, part, found[0][2]))
        cur_tree = found[0][2]
    # cur_tree is the parent of the final component; rebuild it with dest entry.
    parent_entries = ls_tree(repo, cur_tree)
    final_name = parts[-1]
    new_entries = [(m, t, s, n) for (m, t, s, n) in parent_entries if n != final_name]
    new_entries.append(("040000", "tree", dest_tree_sha, final_name))
    new_entries.sort(key=lambda e: e[3])
    lines = [f"{m} {t} {s}\t{n}" for (m, t, s, n) in new_entries]
    cur_sha = git(repo, "mktree", "--missing", input_text="\n".join(lines) + "\n").strip()
    # Walk back up.
    for parent_tree, child_name, _old in reversed(stack):
        entries = ls_tree(repo, parent_tree)
        new_entries = [(m, t, s, n) for (m, t, s, n) in entries if n != child_name]
        new_entries.append(("040000", "tree", cur_sha, child_name))
        new_entries.sort(key=lambda e: e[3])
        lines = [f"{m} {t} {s}\t{n}" for (m, t, s, n) in new_entries]
        cur_sha = git(repo, "mktree", "--missing", input_text="\n".join(lines) + "\n").strip()
    new_root_tree = cur_sha

    # 3. Commit.
    commit = git(repo, "commit-tree", new_root_tree, "-p", head, input_text=message).strip()
    print(f"new commit: {commit}")
    print(f"parent: {head}")
    print(f"files: {len(rel_files)} -> {dest}")
    # Create/update the branch ref.
    git(repo, "update-ref", f"refs/heads/{branch}", commit)
    print(f"branch {branch} now at {commit}")

if __name__ == "__main__":
    main()
