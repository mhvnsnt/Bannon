#!/usr/bin/env python3
"""Hand-splice BANNON_AUDIO_2K26.js into BANNON_v150.html (dist).

Replicates scripts/build_web.cjs for this one module WITHOUT rebuilding
(the committed src is ~2,920 lines behind the dist; a fresh build would
delete ~2,751 lines of real engine work — pre-existing drift).

Splice point: end of the inlined module block in the dist = right before
the BANNON_RULES header comment, which immediately follows the last
inlined module (BANNON_WH_PHYSICS). Verified by asserting the bytes
before the splice point end with the WH_PHYSICS END marker.

Usage: splice.py <dist-in> <module> <dist-out>
Verifies: +N/-0 (only the module's lines added), module bytes identical
at the insertion point, everything else byte-identical.
"""
import sys


def main():
    dist_in, module_path, dist_out = sys.argv[1], sys.argv[2], sys.argv[3]
    dist = open(dist_in, 'rb').read()
    mod = open(module_path, 'rb').read()
    assert mod.endswith(b'\n'), 'module file must end with newline'
    anchor = b'/* ===== AI-Studio module: BANNON_RULES'
    pos = dist.find(anchor)
    assert pos > 0, 'BANNON_RULES anchor not found in dist'
    # the inlined module block must end exactly here (WH_PHYSICS is last in the dist)
    tail = dist[pos - 60:pos]
    assert tail.endswith(b'// === BANNON_WH_PHYSICS \xe2\x80\x94 END ===\n'), \
        f'unexpected block tail: {tail!r}'
    assert mod not in dist, 'module already present in dist — refusing double-splice'
    new = dist[:pos] + mod + dist[pos:]
    # verification
    assert new[:pos] == dist[:pos], 'prefix changed'
    assert new[pos + len(mod):] == dist[pos:], 'suffix changed'
    assert new[pos:pos + len(mod)] == mod, 'module bytes differ at insertion'
    old_lines = dist.count(b'\n')
    new_lines = new.count(b'\n')
    assert new_lines - old_lines == mod.count(b'\n'), 'line delta mismatch'
    open(dist_out, 'wb').write(new)
    print(f'spliced {len(mod)} B / {mod.count(chr(10).encode())} lines at dist offset {pos}')
    print(f'dist {len(dist)} -> {len(new)} B; lines {old_lines} -> {new_lines} '
          f'(+{new_lines - old_lines}/-0)')
    print('prefix/suffix byte-identical; module bytes identical at insertion')
    return 0


if __name__ == '__main__':
    sys.exit(main())
