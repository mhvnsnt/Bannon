#!/usr/bin/env python3
"""Build the Lane 5 verdict-doc commit with git plumbing only.

No checkout, no hooks, no filters: reads trees from the bare repo,
hashes the verdict file, rebuilds docs/unlock-2k26/ -> docs/ -> root,
and creates one commit on top of Bannon main. Push + PR are separate steps.
"""
import os
import subprocess
import sys

REPO = "/home/hatch/workspace/verdict-doc-push/bannon-bare.git"
SRC = "/home/hatch/workspace/unlock-2k26/lane5-koc2-vpw2/VERDICT-REPORT.md"
NEWNAME = "lane5-koc2-vpw2-verdict.md"


def git(*args, inp=None, env=None):
    e = dict(os.environ)
    if env:
        e.update(env)
    r = subprocess.run(["git", "-C", REPO] + list(args),
                       input=inp, capture_output=True, env=e)
    if r.returncode != 0:
        print("FAILED:", args, r.stderr.decode()[:800], file=sys.stderr)
        sys.exit(1)
    return r.stdout.decode().strip()


def ls_tree(t):
    return git("ls-tree", t).splitlines()


def mktree(lines):
    # --missing: the fetch was blob-less, so existing file blobs are not
    # present locally; the server already has them and the push only sends
    # the new objects. mktree must not require them to exist here.
    return git("mktree", "--missing", inp=("\n".join(lines) + "\n").encode())


main = git("rev-parse", "origin/main")
sub = git("rev-parse", "origin/main:docs/unlock-2k26")
docs = git("rev-parse", "origin/main:docs")
root = git("rev-parse", "origin/main^{tree}")

with open(SRC, "rb") as f:
    data = f.read()
blob = git("hash-object", "-w", "--stdin", inp=data)
print("blob:", blob, "bytes:", len(data))

# New docs/unlock-2k26/ tree: existing entries + new file (sorted: lane5- sorts last).
entries = ls_tree(sub)
entries.append("100644 blob %s\t%s" % (blob, NEWNAME))
new_sub = mktree(entries)
print("new sub tree:", new_sub)

# New docs/ tree: same entries, unlock-2k26 replaced.
dentries = []
for line in ls_tree(docs):
    meta, name = line.split("\t", 1)
    mode, typ, sha = meta.split()
    if name == "unlock-2k26":
        sha = new_sub
    dentries.append("%s %s %s\t%s" % (mode, typ, sha, name))
new_docs = mktree(dentries)
print("new docs tree:", new_docs)

# New root tree: same entries, docs replaced.
rentries = []
for line in ls_tree(root):
    meta, name = line.split("\t", 1)
    mode, typ, sha = meta.split()
    if name == "docs":
        sha = new_docs
    rentries.append("%s %s %s\t%s" % (mode, typ, sha, name))
new_root = mktree(rentries)
print("new root tree:", new_root)

msg = ("Lane 5: land KoC2/VPW2 verdict report\n\n"
       "Unlock-2k26 Lane 5 verdict: which KoC2/VPW2 moves match the 2K\n"
       "standard and which do not (VPW2 German Suplex matches; KoC2\n"
       "German matches; the other four sampled moves do not).\n"
       "Source: unlock-2k26/lane5-koc2-vpw2/VERDICT-REPORT.md.\n")
env = {"GIT_AUTHOR_NAME": "Muse", "GIT_AUTHOR_EMAIL": "muse@bannon.local",
       "GIT_COMMITTER_NAME": "Muse", "GIT_COMMITTER_EMAIL": "muse@bannon.local"}
commit = git("commit-tree", new_root, "-p", main, "-m", msg, env=env)
print("commit:", commit)
print("parent:", main)
