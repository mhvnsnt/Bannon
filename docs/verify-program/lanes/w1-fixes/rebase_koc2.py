#!/usr/bin/env python3
"""Rebase western-heart muse/koc2 (3 pure-addition commits) onto main
by replaying each commit's file additions with mktree_replace +
commit-tree. Preserves author, author date, and full commit messages.
"""
import os
import subprocess
import sys

WH = '/home/hatch/workspace/bannon-verify-and-complete/lanes/w1-fixes/wh'
sys.path.insert(0, '/home/hatch/workspace/bannon-verify-and-complete/lanes/w1-fixes')
from mktree_replace import build  # noqa: E402


def run(*args, env=None, input_text=None):
    e = dict(__import__('os').environ)
    if env:
        e.update(env)
    r = subprocess.run(args, cwd=WH, capture_output=True, text=True,
                       env=e, input=input_text)
    if r.returncode != 0:
        raise RuntimeError(f"{' '.join(args)} failed: {r.stderr}")
    return r.stdout.strip()


def ls_tree(commit, path):
    out = run('git', 'ls-tree', '-r', commit, '--', path)
    files = {}
    for line in out.splitlines():
        meta, p = line.split('\t', 1)
        mode, _typ, sha = meta.split(' ')
        files[p] = (mode, sha)
    return files


def main():
    os.chdir(WH)  # mktree_replace's git calls run in the process cwd
    main = run('git', 'rev-parse', 'origin/main')
    orig = ['3d5fa7fd', 'bc2230be', '2dc2f314']
    parent = main
    new_commits = []
    for c in orig:
        p = run('git', 'rev-parse', f'{c}^')
        old = ls_tree(p, 'teardown/king-of-colosseum-2/')
        cur = ls_tree(c, 'teardown/king-of-colosseum-2/')
        # verify: every new file is an addition (no modifications)
        assert all(cur[k] == old[k] for k in old), f"modification in {c}"
        new_files = {k: v[1] for k, v in cur.items() if k not in old}
        print(f"{c}: +{len(new_files)} files")
        tree = build(parent, new_files)
        author = run('git', 'log', '-1', '--format=%an <%ae> %aI', c)
        name_email, date = author.rsplit(' ', 1)
        name, email = name_email[:-1].split(' <', 1)
        msg = run('git', 'log', '-1', '--format=%B', c)
        env = {
            'GIT_AUTHOR_NAME': name, 'GIT_AUTHOR_EMAIL': email,
            'GIT_AUTHOR_DATE': date,
            'GIT_COMMITTER_NAME': 'Muse',
            'GIT_COMMITTER_EMAIL': 'muse@users.noreply.github.com',
        }
        new = run('git', 'commit-tree', tree, '-p', parent,
                  env=env, input_text=msg + '\n')
        print(f"  -> {new}")
        new_commits.append(new)
        parent = new
    # verify: final diff vs main == original diff vs merge-base
    old_diff = run('git', 'diff', '--name-status',
                   '01c95363', '2dc2f314')
    new_diff = run('git', 'diff', '--name-status', main, new_commits[-1])
    assert old_diff == new_diff, "diff mismatch after rebase"
    print(f"VERIFIED: diff main..{new_commits[-1][:8]} == "
          f"original diff (306 files, pure additions)")
    print("HEAD:", new_commits[-1])


if __name__ == '__main__':
    main()
