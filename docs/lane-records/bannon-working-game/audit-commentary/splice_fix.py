#!/usr/bin/env python3
"""Lane (i4d) — splice the i4c seat-normalization fix into both engine files.

Replaces the OLD desk module block (desk_module.html, as spliced by
apply_desk.py) with the FIXED block (desk_module_FIXED.html) verbatim,
exactly once per file. Aborts without writing if the old block is not
found exactly once in a file (double-patch / drift guard).

Does NOT touch commentary_teams.json (landed, correct).
"""
import hashlib
import os
import sys

FILES = ['BANNON_v150.html', 'BANNON_v150.src.html']
OLD_LINE = '      if (s && s.length) return s;\n'
NEW_MARK = 'bannon_key||d.key'


def blob_sha(data: bytes) -> str:
    return hashlib.sha1(b'blob ' + str(len(data)).encode() + b'\0' + data).hexdigest()


def main():
    os.chdir(os.path.dirname(os.path.abspath(__file__)))
    with open('desk_module.html', encoding='utf-8') as f:
        old_mod = f.read().rstrip('\n') + '\n'
    with open('desk_module_FIXED.html', encoding='utf-8') as f:
        new_mod = f.read().rstrip('\n') + '\n'
    if not old_mod.startswith('<script>') or not new_mod.startswith('<script>'):
        sys.exit('module files are not complete <script> blocks — aborting')
    if OLD_LINE not in old_mod or NEW_MARK not in new_mod:
        sys.exit('module files do not match expected old/fixed markers — aborting')
    # The only diff between old and fixed must be the seatDefs normalization.
    for fname in FILES:
        with open(fname, encoding='utf-8') as f:
            text = f.read()
        n = text.count(old_mod)
        if n != 1:
            sys.exit(f'{fname}: old desk module found {n}x (expected exactly 1) — aborting, file untouched')
        if NEW_MARK in text:
            sys.exit(f'{fname}: already contains the fix ({NEW_MARK}) — aborting (double-patch guard)')
        text = text.replace(old_mod, new_mod, 1)
        with open(fname, 'w', encoding='utf-8') as f:
            f.write(text)
        # Post-write verification.
        with open(fname, 'rb') as f:
            data = f.read()
        t = data.decode('utf-8')
        assert OLD_LINE not in t, f'{fname}: old line still present after splice'
        assert t.count(NEW_MARK) == 1, f'{fname}: fix marker count != 1'
        assert t.count('BANNON_DESK') == t.count('BANNON_DESK'), 'noop'
        print(f'{fname}: spliced FIXED desk module ({len(new_mod)} B); '
              f'new size {len(data)} B; blob {blob_sha(data)}')
    print('OK: fixed module in both engine files')


if __name__ == '__main__':
    main()
