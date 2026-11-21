#!/usr/bin/env python3
"""Push W2 files to western-heart branches with plumbing (no `git commit`).

Pattern from the lane's mktree_vpw2.py: hash new files, build trees
bottom-up with `git mktree --missing`, commit with `git commit-tree`,
verify the diff is pure-addition, update the branch ref, push with PAT
via a credential helper (token never in argv or logs).

Usage: push_wh.py <branch> <file:repo-path>... --message <msg>
  file paths are local files; repo-path is the path in the repo.
"""
import os
import subprocess
import sys

REPO = os.path.expanduser("~/workspace/grok-declined-items/wh-jp-clone")


def git(*args, input=None, env=None):
    e = dict(os.environ)
    if env:
        e.update(env)
    r = subprocess.run(["git"] + list(args), cwd=REPO, input=input,
                       capture_output=True, text=True, env=e)
    if r.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} failed: {r.stderr[:800]}")
    return r.stdout


def tree_key(name, typ):
    return name + ("/" if typ == "tree" else "")


def ls_tree(rev, path):
    if path == "":
        out = git("ls-tree", rev)
    else:
        try:
            out = git("ls-tree", f"{rev}:{path}")
        except RuntimeError:
            return []
    entries = []
    for line in out.splitlines():
        if not line:
            continue
        meta, name = line.split("\t", 1)
        mode, typ, sha = meta.split(" ")
        entries.append((mode, typ, sha, name))
    return entries


def mktree(entries):
    entries = sorted(entries, key=lambda e: tree_key(e[3], e[1]))
    text = "".join(f"{m} {t} {s}\t{n}\n" for m, t, s, n in entries)
    return git("mktree", "--missing", input=text).strip()


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    for line in open(env_path):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise RuntimeError("PAT not found in .env")


def main():
    args = sys.argv[1:]
    if "--message" not in args:
        print("usage: push_wh.py <branch> <local:repo-path>... --message <msg>")
        sys.exit(1)
    mi = args.index("--message")
    branch = args[0]
    pairs = args[1:mi]
    message = args[mi + 1]
    files = []
    for pair in pairs:
        local, repo_path = pair.split(":", 1)
        files.append((local, repo_path))
    tip = git("rev-parse", f"refs/heads/{branch}").strip()
    print(f"branch {branch} tip: {tip}")
    # hash new blobs
    staged = []
    for local, repo_path in files:
        local = os.path.abspath(os.path.expanduser(local))
        sha = git("hash-object", "-w", local).strip()
        staged.append(("100644", sha, repo_path))
        print(f"  blob {sha[:12]} {repo_path}")
    by_dir = {}
    for mode, sha, path in staged:
        d = os.path.dirname(path)
        by_dir.setdefault(d, []).append((mode, sha, os.path.basename(path)))
    dirs = set(by_dir)
    for d in list(dirs):
        parts = d.split("/")
        for i in range(1, len(parts)):
            dirs.add("/".join(parts[:i]))
    dirs.add("")
    new_trees = {}

    def depth(d):
        return 0 if d == "" else d.count("/") + 1

    for d in sorted(dirs, key=lambda x: -depth(x)):
        entries = ls_tree(tip, d)
        names_new = {base for _m, _s, base in by_dir.get(d, [])}
        subdirs = [sd for sd in new_trees if os.path.dirname(sd) == d]
        for sd in subdirs:
            names_new.add(os.path.basename(sd))
        entries = [e for e in entries if e[3] not in names_new]
        for mode, sha, base in by_dir.get(d, []):
            entries.append((mode, "blob", sha, base))
        for sd in subdirs:
            entries.append(("040000", "tree", new_trees[sd],
                            os.path.basename(sd)))
        new_trees[d] = mktree(entries)
    new_root = new_trees[""]
    commit = git("commit-tree", new_root, "-p", tip, "-m", message).strip()
    print(f"commit: {commit}")
    diff = git("diff", "--name-status", tip, commit)
    kinds = {}
    for line in diff.splitlines():
        kinds[line[0]] = kinds.get(line[0], 0) + 1
    print(f"diff kinds: {kinds}")
    if set(kinds) - {"A", "M"} or sum(kinds.values()) != len(files):
        print("ERROR: diff is not exactly the expected additions/modifications; "
              "NOT updating the branch ref")
        print(diff)
        sys.exit(1)
    git("update-ref", f"refs/heads/{branch}", commit)
    print(f"branch {branch} -> {commit}")
    token = load_token()
    helper = "!f() { echo username=x-access-token; echo password=$GH_TOKEN; }; f"
    env = {"GH_TOKEN": token,
           "GIT_CONFIG_COUNT": "1",
           "GIT_CONFIG_KEY_0": "credential.helper",
           "GIT_CONFIG_VALUE_0": helper}
    out = git("push", "origin", f"{branch}:{branch}", env=env)
    print(out)


if __name__ == "__main__":
    main()
