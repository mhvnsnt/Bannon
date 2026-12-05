#!/usr/bin/env python3
"""Lane i4k: splice the ANNOUNCE_DESK spawn move into BOTH engine files.

Move: ['ANNOUNCE_DESK',0,0,-5.4] -> ['ANNOUNCE_DESK',0,0,5.45].
The old -5.4 was the v1 desk spot (wrong side); the real 2K26 desk is at
(0,0,+6.525) and 5.45 centers the MDickie desk in the 1.19 m slot between
TABLE's back edge (4.85) and the 0006 front face (6.044). Also updates the
three comments that named the old spawn. Every old string must occur
EXACTLY ONCE per file or the script aborts.
"""
import sys

EDITS = [
    # E1: BANNON_DESK header comment.
    ("// desk (BANNON_WEAPONS SPAWNS: 0,0,-5.4) during matches. Roles + models come",
     "// desk at the v1 spot (0,0,-5.4) during matches. Roles + models come"),
    # E2: DESK_POS comment.
    ("  var DESK_POS = { x:0, z:-5.4 };      // BANNON_WEAPONS ANNOUNCE_DESK spawn",
     "  var DESK_POS = { x:0, z:-5.4 };      // v1 standing-team anchor (the ANNOUNCE_DESK weapon spawn moved to the real desk at +Z; #440 re-seats the team there)"),
    # E3a: measurement comment above SPAWNS.
    ("  var SPAWNS=[ ['STEEL_CHAIR',4.6,0,2.6], ['BASEBALL_BAT',-4.6,0,2.6], ['BARBWIRE_BAT',-4.6,0,-2.6], ['SHOVEL',4.6,0,-2.6],",
     "  // ANNOUNCE_DESK at (0,0,5.45): in front of the real 2K26 desk (0006 front face\n"
     "  // z=6.044), centered in the 1.19 m slot between TABLE's back edge (4.85) and the\n"
     "  // desk — 8 cm clear each side. NOT at the desk's own (0,0,6.525): the MDickie\n"
     "  // desk (1.8 x 0.28 x 1.03 m) would sit inside the real table (2.489 x 0.778 x\n"
     "  // 1.155 m). The old (0,0,-5.4) was the v1 desk spot, on the wrong side. (i4k)\n"
     "  var SPAWNS=[ ['STEEL_CHAIR',4.6,0,2.6], ['BASEBALL_BAT',-4.6,0,2.6], ['BARBWIRE_BAT',-4.6,0,-2.6], ['SHOVEL',4.6,0,-2.6],"),
    # E3b: the spawn itself.
    ("['ANNOUNCE_DESK',0,0,-5.4]",
     "['ANNOUNCE_DESK',0,0,5.45]"),
    # E4: ARENA_PARTS header comment (line number differs dist vs src; text identical).
    ("     KNOWN FOLLOW-UP (lane i): BANNON_DESK still seats the commentary team\n"
     "     at the MDickie weapon desk (0,0,-5.4); the team needs re-seating behind",
     "     KNOWN FOLLOW-UP (lane i): BANNON_DESK still seats the commentary team\n"
     "     at the old v1 spot (0,0,-5.4); the team needs re-seating behind"),
]


def splice(path_in, path_out):
    with open(path_in, 'r', encoding='utf-8') as f:
        text = f.read()
    for i, (old, new) in enumerate(EDITS, 1):
        n = text.count(old)
        if n != 1:
            sys.exit(f'{path_in}: edit E{i} old-string occurs {n}x (need exactly 1) — ABORT')
        text = text.replace(old, new)
        print(f'  {path_in}: E{i} applied')
    with open(path_out, 'w', encoding='utf-8') as f:
        f.write(text)
    print(f'  wrote {path_out} ({len(text)} chars)')


if __name__ == '__main__':
    splice('i4k/head_BANNON_v150.html', 'i4k/new_BANNON_v150.html')
    splice('i4k/head_BANNON_v150.src.html', 'i4k/new_BANNON_v150.src.html')
    print('OK: both files spliced')
