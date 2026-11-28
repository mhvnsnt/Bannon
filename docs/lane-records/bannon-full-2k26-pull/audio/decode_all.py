#!/usr/bin/env python3
"""Decode every usable .wem under extracted/ to .wav with vgmstream-cli.
Usage: decode_all.py [vgmstream-cli path] — writes wav/ mirroring extracted/.
Skips files whose .wav already exists and is non-empty.
"""
import os
import subprocess
import sys

ROOT = os.path.dirname(os.path.abspath(__file__))
CLI = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
    ROOT, 'tools/vgmstream/build/cli/vgmstream-cli')
SRC = os.path.join(ROOT, 'extracted')
DST = os.path.join(ROOT, 'wav')

fails = []
done = skipped = 0
for dirpath, _, files in os.walk(SRC):
    for fn in sorted(files):
        if not fn.endswith('.wem'):
            continue
        src = os.path.join(dirpath, fn)
        rel = os.path.relpath(src, SRC)
        dst = os.path.join(DST, rel[:-4] + '.wav')
        if os.path.exists(dst) and os.path.getsize(dst) > 0:
            skipped += 1
            continue
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        r = subprocess.run([CLI, '-o', dst, src],
                           stdout=subprocess.DEVNULL, stderr=subprocess.PIPE)
        if r.returncode != 0 or not os.path.exists(dst):
            fails.append((rel, r.stderr.decode('utf-8', 'replace')[:200]))
        else:
            done += 1
print(f'decoded={done} skipped={skipped} failed={len(fails)}')
for rel, err in fails[:20]:
    print('FAIL', rel, err.replace('\n', ' | '))
