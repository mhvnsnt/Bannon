#!/usr/bin/env python3
"""Inject the ANIMFIX bricks into BOTH live HTML files (identical bytes in each).
Idempotent: the block between each brick's BEGIN/END markers is replaced; otherwise it is
appended at the end. The two HTML files are never rebuilt from each other — each gets the
same additive blocks. Order matters: BANNON_ROLEMAP first (the full role map, baked in),
then BANNON_CORNER (corner lean/slump + apron climb + knocked-down chain + lying_idle
watchdog; reads window.BANNON_ROLEMAP lazily), then BANNON_ANIMFIX (reads window.BANNON_ROLEMAP
lazily; falls back to its REACT top-3 without it; calls window.BANNON_CORNER lazily, guarded),
then BANNON_PAIR (shared anchor + root motion as one unit + move lock; hooks startGrab /
grappleAdvance / grappleDeliver / _releaseSlam / poseGrabbed / updateAI / applyDamage).
Wiring lane A added the ROLEMAP brick; wiring lane B added the CORNER brick; wiring lane C
added the PAIR brick.
Placement: a brick whose markers are missing is inserted immediately BEFORE the next brick
in BRICKS order (so ROLEMAP lands before ANIMFIX), or appended at the end if no later brick
block exists yet. Re-running is a no-op (marker replacement with identical bytes).
"""
import pathlib, sys
ROOT = pathlib.Path(__file__).resolve().parents[2]
BRICKS = [
    ('BANNON_ROLEMAP', 'tools/retarget/bricks/BANNON_ROLEMAP.js'),
    ('BANNON_CORNER', 'tools/retarget/bricks/BANNON_CORNER.js'),
    ('BANNON_ANIMFIX', 'tools/retarget/bricks/BANNON_ANIMFIX.js'),
    ('BANNON_PAIR', 'tools/retarget/bricks/BANNON_PAIR.js'),
]
for name in ('BANNON_v150.html', 'BANNON_v150.src.html'):
    p = ROOT / name; s = p.read_text()
    for bi, (marker, rel) in enumerate(BRICKS):
        brick = (ROOT / rel).read_text()
        BEGIN = '<!-- ' + marker + ':BEGIN (canonical: ' + rel + '; inject: tools/retarget/inject_animfix.py) -->'
        END = '<!-- ' + marker + ':END -->'
        block = BEGIN + '\n<script>\n' + brick.rstrip('\n') + '\n</script>\n' + END + '\n'
        if BEGIN in s and END in s:
            a = s.index(BEGIN); b = s.index(END) + len(END) + 1
            s = s[:a] + block + s[b:]
        else:
            # missing: insert before the next brick's block if it already exists, else append at end
            placed = False
            for marker2, rel2 in BRICKS[bi + 1:]:
                BEGIN2 = '<!-- ' + marker2 + ':BEGIN (canonical: ' + rel2 + '; inject: tools/retarget/inject_animfix.py) -->'
                if BEGIN2 in s:
                    s = s[:s.index(BEGIN2)] + block + '\n' + s[s.index(BEGIN2):]
                    placed = True; break
            if not placed:
                s = s.rstrip('\n') + '\n\n' + block
        print('injected', marker, 'into', name, len(block), 'bytes')
    p.write_text(s)
