#!/usr/bin/env python3
"""Lane 4 zip verification: CRC-check (testzip) + list contents, no disk writes."""
import sys, zipfile

def check(path):
    print(f"=== {path} ===")
    try:
        z = zipfile.ZipFile(path)
    except Exception as e:
        print(f"  OPEN FAILED: {e}")
        return
    names = z.namelist()
    infos = z.infolist()
    total = sum(i.file_size for i in infos)
    print(f"  entries: {len(names)}  uncompressed: {total} B")
    bad = z.testzip()
    print(f"  testzip: {'CLEAN (0 bad)' if bad is None else 'BAD FILE: ' + bad}")
    # interesting files
    for i in infos:
        n = i.filename
        low = n.lower()
        if ('basemodel' in low or '_attire' in low or low.endswith(('.mcd', '.mdl', '.pac'))
                or low.endswith(('.png', '.jpg', '.jpeg'))):
            print(f"    {n} ({i.file_size} B)")
    # counts by extension
    from collections import Counter
    c = Counter()
    for i in infos:
        ext = i.filename.rsplit('.', 1)[-1].lower() if '.' in i.filename else '(no ext)'
        c[ext] += 1
    print(f"  by extension: {dict(c)}")
    # top-level dirs (slot / game hints)
    tops = sorted({n.split('/')[0] for n in names if '/' in n})
    print(f"  top-level dirs: {tops[:12]}")

for p in sys.argv[1:]:
    check(p)
