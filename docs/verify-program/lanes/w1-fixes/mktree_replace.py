#!/usr/bin/env python3
"""Build a new git tree from a base tree with path replacements/additions.

Usage: mktree_replace.py <base-tree-ish> <path=blob-sha> [<path=blob-sha> ...]
Prints the new root tree SHA. Works offline in a blob:none clone
(`git mktree --missing` never checks blob existence). Blob SHAs must
already exist as objects (via `git hash-object -w` or from the repo).
"""
import subprocess
import sys


def git(*args, inp=None):
    r = subprocess.run(['git'] + list(args), input=inp,
                       capture_output=True, text=True)
    if r.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} failed: {r.stderr[:400]}")
    return r.stdout


def ls_tree(treeish, path=''):
    try:
        out = git('ls-tree', treeish if not path else f'{treeish}:{path}')
    except RuntimeError:
        return []
    entries = []
    for line in out.splitlines():
        if not line:
            continue
        meta, name = line.split('\t', 1)
        mode, typ, sha = meta.split(' ')
        entries.append([mode, typ, sha, name])
    return entries


def tree_key(e):
    return e[3] + ('/' if e[1] == 'tree' else '')


def mktree(entries):
    entries = sorted(entries, key=tree_key)
    text = ''.join(f'{m} {t} {s}\t{n}\n' for m, t, s, n in entries)
    return git('mktree', '--missing', inp=text).strip()


def build(base_tree, changes, path=''):
    """changes: dict relpath -> blob sha (relpath relative to `path` dir).
    Returns new tree SHA for dir `path`."""
    entries = ls_tree(base_tree, path)
    by_name = {e[3]: e for e in entries}
    # direct file changes in this dir
    subdirs = {}
    for rel, sha in changes.items():
        parts = rel.split('/')
        if len(parts) == 1:
            by_name[parts[0]] = ['100644', 'blob', sha, parts[0]]
        else:
            subdirs.setdefault(parts[0], {})['/'.join(parts[1:])] = sha
    for sub, subchanges in subdirs.items():
        if sub in by_name and by_name[sub][1] == 'tree':
            new_sub = build(base_tree, subchanges, f'{path}/{sub}' if path else sub)
        else:
            # brand-new directory: build from scratch
            new_sub = build_new(subchanges)
        by_name[sub] = ['040000', 'tree', new_sub, sub]
    return mktree(list(by_name.values()))


def build_new(changes):
    entries = {}
    subdirs = {}
    for rel, sha in changes.items():
        parts = rel.split('/')
        if len(parts) == 1:
            entries[parts[0]] = ['100644', 'blob', sha, parts[0]]
        else:
            subdirs.setdefault(parts[0], {})['/'.join(parts[1:])] = sha
    for sub, subchanges in subdirs.items():
        entries[sub] = ['040000', 'tree', build_new(subchanges), sub]
    return mktree(list(entries.values()))


def main():
    base = sys.argv[1]
    changes = {}
    for spec in sys.argv[2:]:
        path, sha = spec.split('=', 1)
        changes[path] = sha
    print(build(base, changes))


if __name__ == '__main__':
    main()
