#!/usr/bin/env python3
"""2K22 CAK subset selector — mirrors the bf00 subset exactly.

Validated against bf00-listing.json: yields 7,679 files (14 Roster + 5 MoveData
+ 5,571 Arena non-tex + 413 Animation Acts/animbanks + 214 Characters non-tex
+ 124 Belts incl. .tex + 1,173 Props non-tex + 165 Havok).

Usage: subset22.py <listing.json> <out-filelist.txt>
Prints: subset: N files, est_expanded=X.XX GB, compressed=Y.YY GB
"""
import sys, json

listing_path, out_path = sys.argv[1], sys.argv[2]
d = json.load(open(listing_path))
KEEP_TOP = {'Roster', 'MoveData', 'Arena', 'Characters', 'Props', 'Havok'}
sel = []
est = 0.0
comp = 0.0
for e in d['paths']:
    path = e['path']
    top = path.split('/')[0]
    if top == 'Belts':
        pass  # all of Belts, incl .tex (tiny; matches bf00)
    elif path.lower().endswith('.tex'):
        continue
    elif top in KEEP_TOP:
        pass
    elif top == 'Animation':
        parts = path.split('/')
        if len(parts) < 2 or parts[1] not in ('Acts', 'animbanks'):
            continue
    else:
        continue
    sel.append(path)
    est += e['exp'] if e['exp'] > 0 else e['comp']
    comp += e['comp']
with open(out_path, 'w') as f:
    f.write('\n'.join(sel) + ('\n' if sel else ''))
print(f"subset: {len(sel)} files, est_expanded={est/1e9:.2f} GB, compressed={comp/1e9:.2f} GB")
