#!/usr/bin/env python3
"""Lane (d3) harness generator: adapt harness-audio2k-v4.cjs for version vN.

Usage: make_harness.py <version> <repo-files-dir> <theme-count> [--pop-pool]
  --pop-pool: pop_huge is now an array pool (deterministic random 0.5 picks
    index 1 of a 2-element pool, i.e. pop_5) — accept pop_4 or pop_5.
Writes harness-audio2k-<version>.cjs next to this script.
"""
import re
import sys

ROOT = __import__('os').path.dirname(__import__('os').path.abspath(__file__))

version = sys.argv[1]
rfdir = sys.argv[2]
n_themes = int(sys.argv[3])
pop_pool = '--pop-pool' in sys.argv

text = open(f'{ROOT}/harness-audio2k-v4.cjs').read()
text = text.replace('repo-files-v4', rfdir)
text = text.replace("/* Node harness for BANNON_AUDIO_2K26.js v2 — runs the module",
                    f"/* Node harness for BANNON_AUDIO_2K26.js {version} — runs the module")
text = text.replace('check(\'theme table holds 20 themes\', NS._themes.length === 20, NS._themes.length + \' themes\');',
                    f'check(\'theme table holds {n_themes} themes\', NS._themes.length === {n_themes}, NS._themes.length + \' themes\');')
if pop_pool:
    old = ("  const hasHuge = !!NS._clips.pop_huge;\n"
           "  check(hasHuge ? 'huge pop played on 0.9 (v2 tier)' : 'big pop played on 0.9',\n"
           "    playLog.some((u) => u.includes(hasHuge ? 'pop_4' : 'pop_big')));")
    new = ("  const hasHuge = !!NS._clips.pop_huge;\n"
           "  check(hasHuge ? 'huge pop played on 0.9 (v2 tier)' : 'big pop played on 0.9',\n"
           "    playLog.some((u) => u.includes('pop_4') || u.includes('pop_5') || (!hasHuge && u.includes('pop_big'))));")
    assert old in text, 'huge-pop check anchor not found'
    text = text.replace(old, new)

out = f'{ROOT}/harness-audio2k-{version}.cjs'
open(out, 'w').write(text)
print(f'wrote {out} (themes={n_themes}, pop_pool={pop_pool})')
