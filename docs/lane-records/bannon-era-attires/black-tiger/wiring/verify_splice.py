#!/usr/bin/env python3
"""verify_splice.py — prove the hand-splice matches the generator exactly.

1. Import the NEW generator (BLACK_TIGER in NEW_CANON) and compare its BLACK_TIGER
   rows (default_row / library_row / alt_entries) byte-for-byte with the
   rows spliced into BANNON_v150.html.new / .src.html.new.
2. Run the generator's apply_* functions on the spliced text and confirm
   the ONLY BLACK_TIGER-related log line is the alts skip (no BLACK_TIGER insertion).
3. Extract the <script> blocks containing the edits and node --check them.
Usage: python3 verify_splice.py
"""
import importlib.util
import json
import re
import subprocess
import sys

CUBIST_GLB = 'assets/models/2k22/black_tiger/black_tiger.glb'
ERA_GLB = 'assets/models/koc2/black_tiger/black_tiger_iv.glb'

spec = importlib.util.spec_from_file_location('gen_new', 'gen_model_wiring.new.py')
gen = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gen)

data = json.load(open('model_sources.new.json', encoding='utf-8'))
chars = data['characters']
black_tiger = next(c for c in chars if c['key'] == 'BLACK_TIGER')

# 1. Row-for-row comparison with the generator's own emitters.
exp_default = gen.default_row(black_tiger)
exp_lib = [gen.library_row(black_tiger, m) for m in black_tiger['model_sources']]
exp_alts = gen.alt_entries(black_tiger)
print('generator default_row :', exp_default)
print('generator library_rows:', exp_lib)
print('generator alt_entries :', exp_alts)
assert 'BLACK_TIGER' in gen.NEW_CANON, 'BLACK_TIGER not in NEW_CANON'
assert exp_alts == ["{id:'BLACK_TIGER_ring2',label:'Black Tiger IV (KoC2)',url:'%s'}" % ERA_GLB]

ok = True
for fname in ('BANNON_v150.html.new', 'BANNON_v150.src.html.new'):
    text = open(fname, encoding='utf-8').read()
    for label, row in [('default', exp_default)] + \
            [('library', r) for r in exp_lib]:
        if row not in text:
            print('MISSING %s row in %s: %s' % (label, fname, row))
            ok = False
    alts_row = '  BLACK_TIGER: [ %s ],' % ', '.join(exp_alts)
    if alts_row not in text:
        print('MISSING alts row in %s: %s' % (fname, alts_row))
        ok = False
    # 2. Apply functions on the spliced text: no BLACK_TIGER insertion anywhere.
    log = []
    t2 = gen.apply_defaults(text, chars, log)
    t2 = gen.apply_library(t2, chars, log)
    t2 = gen.apply_alts(t2, chars, log)
    t2 = gen.apply_brick(t2, data, log)
    black_tiger_logs = [l for l in log if 'BLACK_TIGER' in l]
    print('%s: generator log BLACK_TIGER lines: %s' % (fname, black_tiger_logs))
    # The alts apply must SKIP BLACK_TIGER (row already present); defaults/library
    # rebuild whole sections, so their logs never name BLACK_TIGER.
    if black_tiger_logs != ['alts: BLACK_TIGER already has new entries']:
        print('  UNEXPECTED BLACK_TIGER log lines in %s' % fname)
        ok = False
    # And the generator's rebuilt output must still contain the same BLACK_TIGER rows.
    for row in [exp_default] + exp_lib + [alts_row]:
        if row not in t2:
            print('  generator rebuild LOST row in %s: %s' % (fname, row))
            ok = False
    print('%s: row-for-row match + generator-stable' % fname)

# 3. node --check on the edited <script> blocks (from the .new dist file).
text = open('BANNON_v150.html.new', encoding='utf-8').read()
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
    print('node --check %s (%d bytes): %s' % (fn, len(body), 'OK' if r.returncode == 0 else 'FAIL'))
    if r.returncode != 0:
        print(r.stderr[:2000])
        ok = False

print('VERIFY %s' % ('PASS' if ok else 'FAIL'))
sys.exit(0 if ok else 1)
