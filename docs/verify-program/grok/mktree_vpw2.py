#!/usr/bin/env python3
"""Build the VPW2 binary commit with plumbing (no `git commit`).

`git commit` in this blob:none partial clone keeps fetching missing blobs
one at a time through the flaky sandbox proxy (d44cdd8c, d83ad2eb, ...),
each attempt hanging for up to ~77 min. This script builds the new tree
bottom-up from the staged index entries with `git mktree --missing`
(which never checks blob existence) and creates the commit with
`git commit-tree`. Fully offline. Verifies the diff is pure-addition
before moving the branch ref.
"""
import os
import subprocess
import sys

REPO = os.path.expanduser('~/workspace/grok-declined-items/wh-jp-clone')
PREFIX = 'teardown/virtual-pro-wrestling-2/'
EXPECTED = 23306
MESSAGE = """VPW2 teardown: binaries + Toki1 timing data (23,306 files)

- 6,291 animation clips (NPY), 2,390 textures (PNG), 516 sounds (WAV),
  14,067 raw/archive binaries, Sng blobs + manifests
- moveset/toki1.json (4.8 MB - push-files 413s above ~5 MB, so it rides
  with the git+PAT binary push)
- All files SHA256-hashed in FILES-SHA256.txt (pushed in the text batch).
  ROM never committed; extracted data only."""


def git(*args, input=None):
    r = subprocess.run(['git'] + list(args), cwd=REPO, input=input,
                       capture_output=True, text=True)
    if r.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} failed: {r.stderr[:500]}")
    return r.stdout


def tree_key(name, typ):
    return name + ('/' if typ == 'tree' else '')


def ls_tree(rev, path):
    """Existing entries of dir `path` at `rev`: list of (mode, type, sha, name)."""
    if path == '':
        out = git('ls-tree', rev)
    else:
        try:
            out = git('ls-tree', f'{rev}:{path}')
        except RuntimeError:
            return []  # dir doesn't exist at tip (new dir)
    entries = []
    for line in out.splitlines():
        if not line:
            continue
        meta, name = line.split('\t', 1)
        mode, typ, sha = meta.split(' ')
        entries.append((mode, typ, sha, name))
    return entries


def mktree(entries):
    entries = sorted(entries, key=lambda e: tree_key(e[3], e[1]))
    text = ''.join(f'{m} {t} {s}\t{n}\n' for m, t, s, n in entries)
    return git('mktree', '--missing', input=text).strip()


def main():
    tip = git('rev-parse', 'HEAD').strip()
    print(f'tip: {tip}')
    # Blob SHAs come from the index (ls-files -s lists ALL tip entries too),
    # but the new files are exactly the staged-addition diff vs the tip.
    sha_by_path = {}
    for line in git('ls-files', '-s').splitlines():
        meta, path = line.split('\t', 1)
        mode, sha, _stage = meta.split(' ')
        sha_by_path[path] = (mode, sha)
    staged = []
    for path in git('diff', '--cached', '--name-only',
                    '--diff-filter=A').splitlines():
        if not path.startswith(PREFIX):
            continue
        mode, sha = sha_by_path[path]
        staged.append((mode, sha, path))
    print(f'staged files under {PREFIX}: {len(staged)}')
    if len(staged) != EXPECTED:
        print(f'ERROR: expected {EXPECTED} staged files, got {len(staged)}')
        sys.exit(1)
    by_dir = {}
    for mode, sha, path in staged:
        d = os.path.dirname(path)
        by_dir.setdefault(d, []).append((mode, sha, os.path.basename(path)))
    dirs = set(by_dir)
    for d in list(dirs):
        parts = d.split('/')
        for i in range(1, len(parts)):
            dirs.add('/'.join(parts[:i]))
    dirs.add('')  # root
    new_trees = {}

    def depth(d):
        # Root must sort last (it is built after all its subdirectories).
        return 0 if d == '' else d.count('/') + 1

    for d in sorted(dirs, key=lambda x: -depth(x)):
        entries = ls_tree(tip, d)
        names_new = {base for _m, _s, base in by_dir.get(d, [])}
        subdirs = [sd for sd in new_trees if os.path.dirname(sd) == d]
        for sd in subdirs:
            names_new.add(os.path.basename(sd))
        entries = [e for e in entries if e[3] not in names_new]
        for mode, sha, base in by_dir.get(d, []):
            entries.append((mode, 'blob', sha, base))
        for sd in subdirs:
            entries.append(('040000', 'tree', new_trees[sd],
                            os.path.basename(sd)))
        new_trees[d] = mktree(entries)
        print(f'tree {d or "(root)"}: {new_trees[d]} ({len(entries)} entries)')
    new_root = new_trees['']
    commit = git('commit-tree', new_root, '-p', tip, '-m', MESSAGE).strip()
    print(f'commit: {commit}')
    diff = git('diff', '--name-status', tip, commit)
    kinds = {}
    for line in diff.splitlines():
        kinds[line[0]] = kinds.get(line[0], 0) + 1
    print(f'diff kinds: {kinds}')
    if set(kinds) != {'A'} or kinds.get('A', 0) != EXPECTED:
        print('ERROR: diff is not exactly 23,306 additions; '
              'NOT updating the branch ref')
        sys.exit(1)
    git('update-ref', 'refs/heads/muse/jp-sourcing', commit)
    print(f'branch muse/jp-sourcing -> {commit}')


if __name__ == '__main__':
    main()
