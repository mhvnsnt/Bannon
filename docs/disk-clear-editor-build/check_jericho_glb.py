#!/usr/bin/env python3
"""Match every .glb in bannon-jericho-eras against the two push manifests.

- push_crushfix_blobs.jsonl: 21 crush-fixed YOBJ GLBs (CURRENT branch versions).
- push_blobs.jsonl: 29 original GLBs (pre-crush-fix for the 21 YOBJ; current for 8 MCD).
Reports per file: CRUSHFIX (matches fixed SHA), ORIGINAL (matches original SHA),
or NO-MATCH. Also matches .prelat/.bak/.prepad/.prem000 backups by blob SHA.
"""
import os, json, hashlib

BASE = '/home/hatch/workspace/bannon-jericho-eras'
crush = {}
for line in open(os.path.join(BASE, 'push_crushfix_blobs.jsonl')):
    e = json.loads(line)
    crush[e['sha']] = (e['dest'], e['size'])
orig = {}
for line in open(os.path.join(BASE, 'push_blobs.jsonl')):
    e = json.loads(line)
    if e['dest'].endswith('.glb'):
        orig[e['sha']] = e['dest']

def blob_sha(path):
    with open(path, 'rb') as fh:
        data = fh.read()
    h = hashlib.sha1()
    h.update(b'blob %d\0' % len(data))
    h.update(data)
    return h.hexdigest(), len(data)

results = {'CRUSHFIX': [], 'ORIGINAL': [], 'NO-MATCH': []}
for root, dirs, files in os.walk(BASE):
    for fn in sorted(files):
        if not (fn.endswith('.glb') or '.glb.' in fn):
            continue
        p = os.path.join(root, fn)
        sha, size = blob_sha(p)
        rel = os.path.relpath(p, BASE)
        if sha in crush:
            results['CRUSHFIX'].append((rel, crush[sha][0], size))
        elif sha in orig:
            results['ORIGINAL'].append((rel, orig[sha], size))
        else:
            results['NO-MATCH'].append((rel, size))
for k in ('CRUSHFIX', 'ORIGINAL', 'NO-MATCH'):
    tot = sum(s for _, *rest, s in [(r[0], r[-1]) for r in results[k]]) if False else sum(r[-1] for r in results[k])
    print(f"== {k}: {len(results[k])} files, {tot} bytes ({tot/1024:.0f} KB)")
    for r in results[k]:
        print('  ', r)
with open('/home/hatch/workspace/disk-clear-editor-build/jericho_glb_match.json', 'w') as f:
    json.dump({k: v for k, v in results.items()}, f, indent=2, default=str)
