#!/usr/bin/env python3
"""verify_splice.py — prove the hand-splice matches the generator exactly.

1. Import the NEW generator (SHINSUKE_NAKAMURA in NEW_CANON) and compare
   its Nakamura rows (default_row / library_row / alt_entries)
   byte-for-byte with the rows spliced into the .new engine files.
2. Run the generator's apply_* functions on the spliced text and confirm
   the ONLY Nakamura-related log line is the alts skip (no insertion).
3. Extract the <script> blocks containing the edits and node --check them.
Usage: python3 verify_splice.py
"""
import importlib.util
import json
import re
import subprocess
import sys

BASE = 'assets/models/2k19/shinsuke_nakamura/'
RING_GLB = BASE + 'shinsuke_nakamura_50602.glb'
ENTRANCE_GLB = BASE + 'shinsuke_nakamura_50604.glb'
ERA_GLB = BASE + 'shinsuke_nakamura_era_koc2.glb'

spec = importlib.util.spec_from_file_location(
    'gen_new', 'repo/tools/models/gen_model_wiring.new.py')
gen = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gen)

data = json.load(open('repo/model_sources.new.json', encoding='utf-8'))
chars = data['characters']
nak = next(c for c in chars if c['key'] == 'SHINSUKE_NAKAMURA')

# 1. Row-for-row comparison with the generator's own emitters.
exp_default = gen.default_row(nak)
exp_lib = [gen.library_row(nak, m) for m in nak['model_sources']]
exp_alts = gen.alt_entries(nak)
print('generator default_row :', exp_default)
print('generator library_rows:', exp_lib)
print('generator alt_entries :', exp_alts)
assert 'SHINSUKE_NAKAMURA' in gen.NEW_CANON, 'not in NEW_CANON'
assert exp_alts == [
    "{id:'SHINSUKE_NAKAMURA_entrance1',label:'2K23 Entrance',url:'%s'}"
    % ENTRANCE_GLB,
    "{id:'SHINSUKE_NAKAMURA_ring2',label:'KoC2 Era 2004',url:'%s'}" % ERA_GLB,
], exp_alts

ok = True
for fname in ('repo/BANNON_v150.html.new', 'repo/BANNON_v150.src.html.new'):
    text = open(fname, encoding='utf-8').read()
    for label, row in [('default', exp_default)] + \
            [('library', r) for r in exp_lib]:
        if row not in text:
            print('MISSING %s row in %s: %s' % (label, fname, row))
            ok = False
    alts_row = '  SHINSUKE_NAKAMURA: [ %s ],' % ', '.join(exp_alts)
    if alts_row not in text:
        print('MISSING alts row in %s: %s' % (fname, alts_row))
        ok = False
    # 2. Apply functions on the spliced text: no Nakamura insertion anywhere.
    log = []
    t2 = gen.apply_defaults(text, chars, log)
    t2 = gen.apply_library(t2, chars, log)
    t2 = gen.apply_alts(t2, chars, log)
    t2 = gen.apply_brick(t2, data, log)
    nak_logs = [l for l in log if 'SHINSUKE_NAKAMURA' in l]
    print('%s: generator log Nakamura lines: %s' % (fname, nak_logs))
    if nak_logs != ['alts: SHINSUKE_NAKAMURA already has new entries']:
        print('  UNEXPECTED Nakamura log lines in %s' % fname)
        ok = False
    for row in [exp_default] + exp_lib + [alts_row]:
        if row not in t2:
            print('  generator rebuild LOST row in %s: %s' % (fname, row))
            ok = False
    print('%s: row-for-row match + generator-stable' % fname)

# 3. node --check on the edited <script> blocks (from the .new dist file).
text = open('repo/BANNON_v150.html.new', encoding='utf-8').read()
scripts = [(m.start(), m.end()) for m in
           re.finditer(r'<script[^>]*>(.*?)</script>', text, re.S)]
print('script blocks in file:', len(scripts))
needles = ['window.BANNON_MODEL_SOURCES = {',
           'window.CHAR_ALT_MODELS = {',
           'const MODEL_LIBRARY = [',
           'const CHAR_MODEL_DEFAULTS = {']
checked = set()
for needle in needles:
    pos = text.index(needle)
    for i, (s, e) in enumerate(scripts):
        if s <= pos <= e:
            checked.add(i)
            break
    else:
        print('no script block contains:', needle)
        ok = False
print('edited script blocks:', sorted(checked))
for i in sorted(checked):
    s, e = scripts[i]
    body = text[s:e]
    body = re.sub(r'^<script[^>]*>', '', body)
    body = re.sub(r'</script>$', '', body)
    fn = 'check_script_%d.js' % i
    open(fn, 'w', encoding='utf-8').write(body)
    r = subprocess.run(['node', '--check', fn], capture_output=True, text=True)
    print('node --check %s (%d bytes): %s'
          % (fn, len(body), 'OK' if r.returncode == 0 else 'FAIL'))
    if r.returncode != 0:
        print(r.stderr[:2000])
        ok = False

print('VERIFY %s' % ('PASS' if ok else 'FAIL'))
sys.exit(0 if ok else 1)
