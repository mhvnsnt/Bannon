#!/usr/bin/env python3
"""Build the UVPW wire-up commit with plumbing (no `git commit`).

`git commit` in this blob:none partial clone keeps fetching missing blobs one at
a time through the flaky sandbox proxy. This script builds the new tree bottom-up
from the BASE commit's verified tree SHAs with `git mktree --missing` (which never
checks blob existence) and creates the commit with `git commit-tree`. Fully
offline. Verifies the diff is exactly the 19 intended files (13 additions, 6
modifications, ZERO deletions) before moving the branch ref — per the repo's
ANTI-CLOBBER / NO-SPARSE-COMMIT laws, any unexpected deletion is a hard stop.
"""
import os
import subprocess
import sys

REPO = os.path.expanduser('~/workspace/uvpw-wireup/bannon')
BASE = 'e3f2d4b0986b3b0b592a09beec62c4719ca1b777'  # Bannon main head, verified via API
BRANCH = 'muse/owner-uvpw-reverse'

# path -> True if new file (addition), False if modification of a base file
CHANGED = {
    'docs/HANDOFF_CURRENT_WORK.md': False,
    'docs/northstars/NECKBREAKER_DEEP_DIVE.md': False,
    'docs/northstars/NORTHSTAR_SYSTEM_MAP.md': False,
    'docs/northstars/ULTRAVIOLENCE_DEEP_DIVE.md': False,
    'docs/northstars/UVPW_DESIGN.md': True,
    'native/CMakeLists.txt': False,
    'native/include/bannon_aimassist.h': True,
    'native/include/bannon_contraption.h': True,
    'native/include/bannon_downstate.h': True,
    'native/include/bannon_ghoul.h': True,
    'native/include/bannon_impalement.h': True,
    'native/include/bannon_reversal.h': True,
    'native/include/bannon_shotcaller.h': False,
    'native/include/bannon_stall.h': True,
    'native/include/bannon_stateffects.h': True,
    'native/include/bannon_surface.h': True,
    'native/tests/test_uvpw_core.cpp': True,
    'native/tests/test_uvpw_ghoul.cpp': True,
    'native/tests/test_uvpw_hazards.cpp': True,
}

MESSAGE = """UVPW reverse-engineering wire-up: design doc, deep-dive corrections, 9 native laws + 3 tests

- docs/northstars/UVPW_DESIGN.md: the full reverse-engineering design doc
  (27 sections, every claim sourced + dated; §25.1 records this wire-up's
  status). UVPW is CANCELLED (Gackdaw, May 8, 2026); no public files exist
  for UVPW or Neckbreaker anywhere (30+ sources checked) — docs + native
  laws + tests, no game files to commit.
- Corrections to ULTRAVIOLENCE_DEEP_DIVE.md, NECKBREAKER_DEEP_DIVE.md,
  NORTHSTAR_SYSTEM_MAP.md (targeted edits + a "Corrections (2026-11-19)"
  note atop each): Shot Caller attribution — UVPW had it first (Apr 2021
  unnamed, Apr 2022 named, Jun 2026 spot-caller thread), not Bannon's own
  idea; a stamina system IS documented; tournament modes WERE planned to
  ship; a private Steam page + Steam Deck-tested build exist (no public
  page/build ever did); Neckbreaker impalement mechanic ("Spike" plank),
  Oct 10 2026 post was a PAC tribute, project dates ~2020-2022.
- 9 native laws (header-only, native/include/): reversal meter (exactly 5
  segments), Gorlando/Tom and Jerry contraptions (Four Loko), impalement,
  down states (stamina/health-driven), helping-hand aim assist, stalling
  grapples + catch counters, surface-aware damage + persistent debris,
  ghoul meter/feed/finishers, stat effects / context tags. 3 new ctest
  suites (uvpw_core, uvpw_hazards, uvpw_ghoul).
- UE-side work is spec-only (no UE toolchain in the sandbox). No code
  change to Bannon's Shot Caller: reconciling its live in-match variant
  with UVPW's pre-match 3-spot form is a named follow-up (UVPW_DESIGN.md
  §25.1). Extends W5 (PRs #117/#118) without duplicating any symbol.

ctest: 21/21 pass locally (18 pre-existing + 3 new), cmake 3.28 / g++ 13.3.
No deletions.
"""


def git(*args, input=None):
    r = subprocess.run(['git'] + list(args), cwd=REPO, input=input,
                       capture_output=True, text=True)
    if r.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} failed: {r.stderr[:500]}")
    return r.stdout


def tree_key(name, typ):
    return name + ('/' if typ == 'tree' else '')


def ls_tree(rev, path):
    """Entries of dir `path` at `rev`: list of (mode, type, sha, name). Tree-only, offline."""
    if path == '':
        out = git('ls-tree', rev)
    else:
        out = git('ls-tree', f'{rev}:{path}')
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
    head = git('rev-parse', 'HEAD').strip()
    assert head == BASE, f'HEAD {head} != BASE {BASE} — STOP, the clone moved'
    branch = git('branch', '--show-current').strip()
    assert branch == BRANCH, f'on branch {branch}, expected {BRANCH}'

    # hash the working-tree files into the object store (no index involved)
    blob_by_path = {}
    for path in CHANGED:
        full = os.path.join(REPO, path)
        assert os.path.isfile(full), f'missing working-tree file: {path}'
        sha = git('hash-object', '-w', path).strip()
        blob_by_path[path] = sha
        print(f'blob {sha[:8]} {path}')

    # group changes by directory, deepest first
    by_dir = {}
    for path in CHANGED:
        d = os.path.dirname(path)
        by_dir.setdefault(d, []).append(path)
    dirs = sorted(by_dir, key=lambda d: d.count('/'), reverse=True)
    # rebuild every affected dir bottom-up; new_tree[dir] = rebuilt tree sha
    new_tree = {}
    for d in dirs:
        entries = ls_tree(BASE, d)
        by_name = {name: (mode, typ, sha) for mode, typ, sha, name in entries}
        for path in by_dir[d]:
            name = os.path.basename(path)
            by_name[name] = ('100644', 'blob', blob_by_path[path])
        # a child dir rebuilt in an earlier (deeper) iteration replaces its tree sha
        for child, sha in list(new_tree.items()):
            if os.path.dirname(child) == d:
                cname = os.path.basename(child)
                assert cname in by_name and by_name[cname][1] == 'tree', \
                    f'child dir {child} not a tree entry in {d}'
                by_name[cname] = ('040000', 'tree', sha)
        entries = [(m, t, s, n) for n, (m, t, s) in by_name.items()]
        new_tree[d] = mktree(entries)
        print(f'tree {new_tree[d][:8]} {d}/ ({len(entries)} entries)')

    # root tree: replace the top-level subtrees that changed
    root_entries = ls_tree(BASE, '')
    by_name = {name: (mode, typ, sha) for mode, typ, sha, name in root_entries}
    for child, sha in new_tree.items():
        if '/' not in child:  # top-level dir (docs, native)
            assert child in by_name and by_name[child][1] == 'tree'
            by_name[child] = ('040000', 'tree', sha)
    root = mktree([(m, t, s, n) for n, (m, t, s) in by_name.items()])
    print(f'root tree {root}')

    # sanity: the root tree must differ from base only in the docs + native subtrees
    base_root = git('rev-parse', f'{BASE}^{{tree}}').strip()
    assert root != base_root, 'root tree unchanged — nothing to commit?'

    commit = git('commit-tree', root, '-p', BASE, input=MESSAGE).strip()
    print(f'commit {commit}')

    # ── ANTI-CLOBBER verification (tree-only, no blob reads) ──
    status = git('diff-tree', '--name-status', '-r', BASE, commit)
    lines = [l for l in status.splitlines() if l]
    added = [l[2:] for l in lines if l.startswith('A\t')]
    modified = [l[2:] for l in lines if l.startswith('M\t')]
    deleted = [l[2:] for l in lines if l.startswith('D\t')]
    other = [l for l in lines if not l.startswith(('A\t', 'M\t', 'D\t'))]
    print(f'diff-tree: {len(added)} added, {len(modified)} modified, {len(deleted)} deleted')
    assert not deleted, f'DELETIONS FOUND — HARD STOP: {deleted}'
    assert not other, f'unexpected diff entries: {other}'
    assert set(added) == {p for p, is_new in CHANGED.items() if is_new}, \
        f'added mismatch: {set(added) ^ {p for p, is_new in CHANGED.items() if is_new}}'
    assert set(modified) == {p for p, is_new in CHANGED.items() if not is_new}, \
        f'modified mismatch: {set(modified) ^ {p for p, is_new in CHANGED.items() if not is_new}}'

    # full-tree cross-check: new listing == base listing + 13 files, 6 shas changed
    base_list = git('ls-tree', '-r', BASE).splitlines()
    new_list = git('ls-tree', '-r', commit).splitlines()
    assert len(new_list) == len(base_list) + 13, \
        f'file count: base {len(base_list)}, new {len(new_list)} (expected +13)'
    base_paths = {l.split('\t', 1)[1] for l in base_list}
    new_paths = {l.split('\t', 1)[1] for l in new_list}
    assert new_paths - base_paths == {p for p, is_new in CHANGED.items() if is_new}, \
        'new paths mismatch'
    assert not (base_paths - new_paths), f'paths LOST: {base_paths - new_paths}'
    print('VERIFIED: 13 additions, 6 modifications, 0 deletions, 0 paths lost.')

    git('update-ref', f'refs/heads/{BRANCH}', commit)
    print(f'branch {BRANCH} -> {commit}')
    print(commit)


if __name__ == '__main__':
    main()
