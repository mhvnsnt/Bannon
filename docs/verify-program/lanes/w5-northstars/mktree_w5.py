#!/usr/bin/env python3
"""W5 commit builder: build a commit from a sparse checkout WITHOUT committing
from it (repo NO-SPARSE-COMMIT LAW — never `git add`/`git commit` from a
sparse/partial tree; a commit built from the working tree would silently
delete everything the sparse checkout cannot see).

Usage (run from the clone root):
  python3 mktree_w5.py <base-ref> <branch> <message-file> <file> [<file> ...]

- <base-ref>: the commit the new commit's parent is (e.g. origin/main, or the
  branch head for a follow-up commit).
- <branch>: the branch ref to move (e.g. muse/w5-northstars-wiring).
- <message-file>: path to a file holding the commit message.
- <file> ...: repo-relative paths whose NEW CONTENT is read from the working
  tree (edited or brand-new files). Deletions are NOT supported by this tool
  (W5 deletes nothing; if a deletion is ever needed, do it explicitly).

Mechanics: hash-object -w each file, rebuild each affected directory tree
bottom-up with `git mktree` (from the base tree, replacing/inserting only the
listed entries), then `git commit-tree` and `git update-ref`. Verifies the
result: prints `git diff --stat base new` and FAILS if the diff contains any
deletion or any file outside the listed set.
"""
import os
import subprocess
import sys

def run(args, inp=None, check=True):
    r = subprocess.run(args, input=inp, capture_output=True, text=True)
    if check and r.returncode != 0:
        print(f"FAILED: {' '.join(args)}\n{r.stdout}\n{r.stderr}", file=sys.stderr)
        sys.exit(1)
    return r.stdout

def ls_tree(ref_tree):
    """Return list of (mode, type, sha, name) for one tree level."""
    out = run(["git", "ls-tree", ref_tree])
    entries = []
    for line in out.splitlines():
        if not line.strip():
            continue
        meta, name = line.split("\t", 1)
        mode, typ, sha = meta.split(" ")
        entries.append([mode, typ, sha, name])
    return entries

def tree_key(e):
    return e[3] + ("/" if e[1] == "tree" else "")

def build_tree(base_tree_ref, dir_rel, changes):
    """Rebuild the tree for dir_rel ('' = root). changes: {relpath: blob_sha}
    for files under this dir (recursive). Returns the new tree SHA."""
    entries = ls_tree(base_tree_ref) if base_tree_ref else []
    by_name = {e[3]: e for e in entries}
    # direct file changes in this dir
    subdirs = {}
    for relpath, blob in changes.items():
        parts = relpath.split("/")
        if len(parts) == 1:
            by_name[parts[0]] = ["100644", "blob", blob, parts[0]]
        else:
            subdirs.setdefault(parts[0], {})["/".join(parts[1:])] = blob
    for sub, subchanges in subdirs.items():
        if sub in by_name and by_name[sub][1] == "tree":
            sub_base = by_name[sub][2]
        else:
            sub_base = None  # new directory (empty base)
        new_sub = build_tree(sub_base, sub, subchanges) if sub_base else build_tree_from_scratch(subchanges)
        by_name[sub] = ["040000", "tree", new_sub, sub]
    ordered = sorted(by_name.values(), key=tree_key)
    text = "".join(f"{m} {t} {s}\t{n}\n" for m, t, s, n in ordered)
    return run(["git", "mktree"], inp=text).strip()

def build_tree_from_scratch(changes):
    """Build a brand-new directory tree (no base) from {relpath: blob_sha}."""
    entries = {}
    subdirs = {}
    for relpath, blob in changes.items():
        parts = relpath.split("/")
        if len(parts) == 1:
            entries[parts[0]] = ["100644", "blob", blob, parts[0]]
        else:
            subdirs.setdefault(parts[0], {})["/".join(parts[1:])] = blob
    for sub, subchanges in subdirs.items():
        entries[sub] = ["040000", "tree", build_tree_from_scratch(subchanges), sub]
    ordered = sorted(entries.values(), key=tree_key)
    text = "".join(f"{m} {t} {s}\t{n}\n" for m, t, s, n in ordered)
    return run(["git", "mktree"], inp=text).strip()

def main():
    if len(sys.argv) < 5:
        print(__doc__, file=sys.stderr)
        sys.exit(2)
    base_ref, branch, msg_file = sys.argv[1], sys.argv[2], sys.argv[3]
    files = sys.argv[4:]
    base_sha = run(["git", "rev-parse", base_ref]).strip()
    base_tree = run(["git", "rev-parse", f"{base_sha}^{{tree}}"]).strip()
    with open(msg_file, "r") as f:
        message = f.read()
    # hash every file's working-tree content into a blob
    changes = {}
    for path in files:
        if not os.path.isfile(path):
            print(f"ERROR: not a file on disk: {path}", file=sys.stderr)
            sys.exit(1)
        blob = run(["git", "hash-object", "-w", "--", path]).strip()
        changes[path] = blob
        print(f"blob {blob[:12]}  {path}")
    new_tree = build_tree(base_tree, "", changes)
    print(f"tree {new_tree}")
    # Author/committer come from the repo's git config (Muse <muse@users.noreply.github.com>
    # in this clone) — commit-tree reads them itself; never force an identity here.
    env = dict(os.environ)
    r = subprocess.run(["git", "commit-tree", new_tree, "-p", base_sha, "-m", message],
                       capture_output=True, text=True, env=env)
    if r.returncode != 0:
        print(r.stdout + r.stderr, file=sys.stderr)
        sys.exit(1)
    new_commit = r.stdout.strip()
    print(f"commit {new_commit}")
    # VERIFY: diff base..new must touch ONLY the listed files, with ZERO deletions
    stat = run(["git", "diff", "--stat", base_sha, new_commit])
    print(stat)
    names = run(["git", "diff", "--name-status", base_sha, new_commit])
    touched = set()
    for line in names.splitlines():
        if not line.strip():
            continue
        status, name = line.split("\t", 1)
        if status.startswith("D"):
            print(f"ERROR: diff DELETES {name} — refusing to move the branch.", file=sys.stderr)
            sys.exit(1)
        touched.add(name)
    extra = touched - set(files)
    missing = set(files) - touched
    if extra:
        print(f"ERROR: diff touches unlisted files: {sorted(extra)}", file=sys.stderr)
        sys.exit(1)
    if missing:
        print(f"WARNING: listed files with no diff (identical content?): {sorted(missing)}")
    run(["git", "update-ref", f"refs/heads/{branch}", new_commit])
    print(f"branch {branch} -> {new_commit}")

if __name__ == "__main__":
    main()
