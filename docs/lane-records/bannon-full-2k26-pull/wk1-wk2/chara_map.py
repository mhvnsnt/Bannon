#!/usr/bin/env python3
"""Summarize chara/NNN contents from a dip_list.txt (tab-separated)."""
import re, sys, collections

recs = []
for line in open(sys.argv[1]):
    parts = line.rstrip('\n').split('\t')
    if len(parts) == 4:
        recs.append((int(parts[0]), int(parts[1]), int(parts[2]), parts[3]))

kids = collections.defaultdict(list)
for idx, a, b, path in recs:
    m = re.match(r'root/chara/(\d{3})/(.+)$', path)
    if m:
        kids[m.group(1)].append((a, b, m.group(2)))

for nnn in sorted(kids):
    items = kids[nnn]
    top = [x for x in items if '/' not in x[2]]
    sub = [x for x in items if '/' in x[2]]
    subdirs = sorted(set(x[2].split('/')[0] for x in sub))
    desc = ', '.join('%s(%s)' % (x[2], 'D' if x[0] == 0 else x[1]) for x in top)
    print('%s: %d top, %d deeper, subdirs=%s | %s' % (nnn, len(top), len(sub), subdirs, desc[:200]))
