#!/usr/bin/env python3
"""Replace the v1 BANNON_AUDIO_2K26 module block in BANNON_v150.html with v2.

Unlike lane (d)'s splice.py (insert), v2 REPLACES: the v1 module bytes are
already in the dist (PR #336). We locate the EXACT v1 module bytes in the
dist and swap them for the v2 bytes — nothing else moves. If the v1 bytes
aren't found verbatim (another lane edited the block, or the branch
reconciled src/dist), we ABORT rather than guessing at boundaries.

Usage: splice2.py <dist-in> <module-v1> <module-v2> <dist-out>
Verifies: v1 bytes found exactly once; prefix/suffix byte-identical;
v2 bytes identical at the replacement point; line delta == v2lines-v1lines.
"""
import sys


def main():
    dist_in, v1_path, v2_path, dist_out = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4]
    dist = open(dist_in, 'rb').read()
    v1 = open(v1_path, 'rb').read()
    v2 = open(v2_path, 'rb').read()
    assert v2.endswith(b'\n'), 'v2 module file must end with newline'
    assert v1 != v2, 'v1 and v2 module bytes are identical — nothing to replace'
    pos = dist.find(v1)
    assert pos > 0, 'v1 module bytes NOT found verbatim in dist — refusing to guess (head moved?)'
    assert dist.find(v1, pos + 1) < 0, 'v1 module bytes found TWICE in dist — ambiguous, aborting'
    new = dist[:pos] + v2 + dist[pos + len(v1):]
    assert new[:pos] == dist[:pos], 'prefix changed'
    assert new[pos + len(v2):] == dist[pos + len(v1):], 'suffix changed'
    assert new[pos:pos + len(v2)] == v2, 'v2 module bytes differ at insertion'
    old_lines = dist.count(b'\n')
    new_lines = new.count(b'\n')
    assert new_lines - old_lines == v2.count(b'\n') - v1.count(b'\n'), 'line delta mismatch'
    open(dist_out, 'wb').write(new)
    print(f'replaced v1 {len(v1)} B / {v1.count(bytes([10]))} lines with '
          f'v2 {len(v2)} B / {v2.count(bytes([10]))} lines at dist offset {pos}')
    print(f'dist {len(dist)} -> {len(new)} B; lines {old_lines} -> {new_lines} '
          f'({new_lines - old_lines:+d})')
    print('prefix/suffix byte-identical; v2 module bytes identical at insertion')
    return 0


if __name__ == '__main__':
    sys.exit(main())
