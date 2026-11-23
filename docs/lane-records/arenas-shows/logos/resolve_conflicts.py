#!/usr/bin/env python3
"""Resolve the 5 reconcile conflicts by taking the DIST side for each.

Justification (verified by inspection, see WORKLOG):
- C1, C3, C4: dist has _repaired.glb model URLs; src has plain .glb. Dist ships.
- C2: dist has JAGER_repaired.glb; src has characters/jager/jager_attire01.glb
  (a different lane's unshipped model-mapping work). Dist ships; the src-side
  move belongs in that lane's own PR against the reconciled src.
- C5: the dist side (3,703 lines) is a strict superset of the src side
  (1,622 lines) — diff shows the src side equals the dist side's suffix
  except 2 blank lines — plus 6 dist-only bricks (APPEARANCE,
  APPEARANCE_STUDIO, SCULPT, LATE_BODIES, POSTWARM, PHASE). Taking dist
  loses nothing from either side.

Outputs resolved.html, then reports diffs vs dist.html (must be only
src-only additions the merge auto-kept) and vs srcbuild.html.
"""
import re, subprocess

SRC = '/home/hatch/workspace/bannon-arenas-shows/logos/proof/merged_with_conflicts.html'
OUT = '/home/hatch/workspace/bannon-arenas-shows/logos/proof/resolved.html'

lines = open(SRC).read().split('\n')
out = []
i = 0
n = 0
while i < len(lines):
    if lines[i].startswith('<<<<<<< dist'):
        n += 1
        # dist side: lines until ||||||| base
        j = i + 1
        dist_lines = []
        while not lines[j].startswith('||||||| base'):
            dist_lines.append(lines[j]); j += 1
        # skip base side (until =======) and src side (until >>>>>>> src-build)
        while not lines[j].startswith('======='):
            j += 1
        j += 1
        while not lines[j].startswith('>>>>>>> src-build'):
            j += 1
        out.extend(dist_lines)
        i = j + 1
    else:
        out.append(lines[i]); i += 1
print('conflicts resolved:', n)
assert n == 5, n
text = '\n'.join(out)
assert '<<<<<<< ' not in text and '>>>>>>> ' not in text and '|||||||' not in text
open(OUT, 'w').write(text)
print('wrote', OUT, len(text), 'bytes,', text.count(chr(10)) + 1, 'lines')

def diffcount(a, b):
    r = subprocess.run(['diff', a, b], capture_output=True, text=True)
    add = sum(1 for l in r.stdout.split('\n') if l.startswith('>'))
    dele = sum(1 for l in r.stdout.split('\n') if l.startswith('<'))
    return add, dele, r.stdout

P = '/home/hatch/workspace/bannon-arenas-shows/logos/proof/'
add, dele, d = diffcount(P + 'dist.html', OUT)
print(f'resolved vs committed dist: +{add} -{dele}')
add2, dele2, _ = diffcount(P + 'srcbuild.html', OUT)
print(f'resolved vs fresh src build: +{add2} -{dele2}')
open('/tmp/resolved_vs_dist.diff', 'w').write(d)
print('diff vs dist saved to /tmp/resolved_vs_dist.diff')
