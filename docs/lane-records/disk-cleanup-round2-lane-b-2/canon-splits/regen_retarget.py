#!/usr/bin/env python3
"""Retarget HTML regen + verification (adapted from the held regen_a.py).

0. CORRECTED generator on ORIGINAL JSON + HTMLs: must be byte-identical
   (proves the alts prune fires on nothing pre-split).
1. BASELINE: ORIGINAL generator on ORIGINAL JSON + HTMLs: must be
   byte-identical (proves the web-upgrade HTMLs are in sync).
2. REGEN: CORRECTED generator on CORRECTED JSON + HTMLs.
3. IDEMPOTENCY: second run byte-identical.
4. DIFF AUDIT: brick + heights compared as parsed JSON (only RICOCHET /
   OSPREAY may differ); every other changed line must be an
   Aerialist/Melissa line.
5. node --check: new must match old exactly (both files).

Writes out/BANNON_v150.html + out/BANNON_v150.src.html.
"""
import difflib
import json
import os
import re
import shutil
import subprocess
import sys

W = '/home/hatch/workspace/bannon-canon-splits/retarget/'
OUT = W + 'out/'

HTMLS = ('BANNON_v150.html', 'BANNON_v150.src.html')


def sh(cmd, cwd=None):
    r = subprocess.run(cmd, cwd=cwd, capture_output=True, text=True)
    if r.returncode != 0:
        raise SystemExit('FAILED %s\n%s\n%s' % (cmd, r.stdout, r.stderr))
    return r.stdout


def setup(root, gen_src, ms_src):
    shutil.rmtree(root, ignore_errors=True)
    os.makedirs(root + 'src/data', exist_ok=True)
    os.makedirs(root + 'tools/models', exist_ok=True)
    shutil.copy(ms_src, root + 'src/data/model_sources.json')
    shutil.copy(gen_src, root + 'tools/models/gen_model_wiring.py')
    for f in HTMLS:
        shutil.copy(W + 'wu/' + f, root + f)


def extract_scripts(html):
    bodies = []
    for m in re.finditer(r'<script(?:\s[^>]*)?>(.*?)</script>',
                         html, re.S | re.I):
        tag = m.group(0)[:200]
        if 'src=' in tag.split('>', 1)[0]:
            continue
        bodies.append(m.group(1))
    return '\n;\n'.join(bodies)


def node_check(js_path):
    r = subprocess.run(['node', '--check', js_path],
                       capture_output=True, text=True)
    first = (r.stderr or '').strip().split('\n')[0]
    first = re.sub(r'^.*?\.check\.js', 'FILE', first)
    return r.returncode, first[:200]


def main():
    corrected = json.load(open(OUT + 'model_sources.json', encoding='utf-8'))
    c_by = {c['key']: c for c in corrected['characters']}

    # 0. Corrected generator on ORIGINAL JSON: prune must not fire.
    root = W + 'regen_corrected_orig/'
    setup(root, OUT + 'gen_model_wiring.py', W + 'wu/model_sources.json')
    out = sh([sys.executable, root + 'tools/models/gen_model_wiring.py', root])
    print('--- corrected gen on ORIGINAL json ---')
    print(out)
    assert 'removed empty row' not in out and 'dropped' not in out, out
    for f in HTMLS:
        assert open(root + f, 'rb').read() == open(W + 'wu/' + f, 'rb').read(), \
            'corrected generator changed %s on the ORIGINAL json' % f
    print('OK: corrected generator is a no-op on the original JSON '
          '(prune fires on nothing pre-split)')

    # 1. Baseline: original generator on original files.
    root = W + 'regen_baseline/'
    setup(root, W + 'wu/gen_model_wiring.py', W + 'wu/model_sources.json')
    out = sh([sys.executable, root + 'tools/models/gen_model_wiring.py', root])
    print('--- baseline (original gen, original json) ---')
    print(out)
    for f in HTMLS:
        assert open(root + f, 'rb').read() == open(W + 'wu/' + f, 'rb').read(), \
            'BASELINE NOT IDEMPOTENT on %s — web-upgrade HTMLs out of sync' % f
    print('OK: baseline idempotent (web-upgrade HTMLs in sync with the '
          'original generator)')

    # 2. Regen: corrected generator on corrected JSON.
    root = W + 'regen_a/'
    setup(root, OUT + 'gen_model_wiring.py', OUT + 'model_sources.json')
    out = sh([sys.executable, root + 'tools/models/gen_model_wiring.py', root])
    print('--- regen run 1 (corrected gen, corrected json) ---')
    print(out)
    assert 'removed empty row for RICOCHET (3 stale items)' in out, out
    first = {}
    for f in HTMLS:
        first[f] = open(root + f, 'rb').read()
    out2 = sh([sys.executable, root + 'tools/models/gen_model_wiring.py', root])
    for f in HTMLS:
        assert open(root + f, 'rb').read() == first[f], \
            'generator NOT idempotent on %s' % f
    print('IDEMPOTENT: second run byte-identical')
    for f in HTMLS:
        shutil.copy(root + f, OUT + f)
        print('WROTE out/%s (%d bytes)' % (f, len(first[f])))

    # 3. Diff audit.
    TOKENS = ('RICOCHET', 'OSPREAY', 'Ospreay', 'OSPREY', 'osprey',
              'Aerialist', 'AERIALIST', 'Ricochet', 'CHYNA', 'Chyna',
              'Melissa', 'MELISSA')
    for f in HTMLS:
        old = open(W + 'wu/' + f, encoding='utf-8').read()
        new = open(OUT + f, encoding='utf-8').read()
        old_lines = old.split('\n')
        new_lines = new.split('\n')

        def literals(text):
            m = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n',
                          text, re.S)
            assert m, 'brick not found in %s' % f
            h = re.search(r'window\.CHAR_TARGET_HEIGHT = (\{.*?\});', text)
            assert h, 'heights not found in %s' % f
            return json.loads(m.group(1)), json.loads(h.group(1))

        old_data, old_h = literals(old)
        new_data, new_h = literals(new)
        o_by = {c['key']: c for c in old_data['characters']}
        n_by = {c['key']: c for c in new_data['characters']}
        assert set(o_by) == set(n_by) - {'OSPREAY'}, \
            (set(o_by) ^ set(n_by))
        assert set(n_by) - set(o_by) == {'OSPREAY'}
        assert n_by['OSPREAY'] == c_by['OSPREAY']
        assert n_by['RICOCHET'] == c_by['RICOCHET']
        assert n_by['CHYNA'] == o_by['CHYNA'], 'CHYNA changed in the brick'
        for k in set(o_by) & set(n_by):
            if k in ('RICOCHET',):
                continue
            assert o_by[k] == n_by[k], 'brick drift on %s' % k
        assert set(new_h) - set(old_h) == {'OSPREAY'}
        assert new_h['OSPREAY'] == 1.981
        assert new_h['RICOCHET'] == old_h['RICOCHET'] == 1.962
        for k in set(old_h) & set(new_h):
            assert old_h[k] == new_h[k], 'height drift on %s' % k
        # No osprey GLB may remain attached to RICOCHET outside the brick:
        # check the CHAR_ALT_MODELS + defaults + library rows.
        alts = re.search(r'window\.CHAR_ALT_MODELS = \{(.*?)\n\};',
                         new, re.S).group(1)
        assert 'RICOCHET:' not in alts, 'RICOCHET alts row survives'
        assert 'OSPREAY: [ ' in alts, 'OSPREAY alts row missing'
        osp_row = re.search(r'OSPREAY: \[(.*?)\]', alts, re.S).group(1)
        assert osp_row.count('osprey') == 3, osp_row
        assert "RICOCHET:{url:'assets/models/2k26/ricochet/ricochet_pwg.glb'" in new
        assert "OSPREAY:{url:'assets/models/2k19/osprey/osprey_default.glb'" in new
        lib_ric = re.findall(r"charKey:'RICOCHET'", new)
        assert len(lib_ric) == 1, len(lib_ric)  # PWG only
        lib_osp = re.findall(r"charKey:'OSPREAY'", new)
        assert len(lib_osp) == 4, len(lib_osp)
        # Line diff: every changed line (other than the 2 literal lines)
        # must be an Aerialist/Melissa line.
        sm = difflib.SequenceMatcher(a=old_lines, b=new_lines, autojunk=False)
        changed = 0
        for tag, i1, i2, j1, j2 in sm.get_opcodes():
            if tag == 'equal':
                continue
            for line in old_lines[i1:i2] + new_lines[j1:j2]:
                if len(line) > 5000:
                    assert ('BANNON_MODEL_SOURCES' in line
                            or 'CHAR_TARGET_HEIGHT' in line), line[:120]
                    continue
                changed += 1
                assert any(t in line for t in TOKENS), \
                    'NON-AERIALIST/MELISSA line changed in %s: %r' % (f, line[:200])
        print('%s: brick+heights audited as JSON; %d short changed lines, '
              'all Aerialist/Melissa' % (f, changed))

    # 4. node --check on extracted scripts, old vs new.
    os.makedirs(W + 'verify', exist_ok=True)
    for f in HTMLS:
        for tag, path in (('old', W + 'wu/' + f), ('new', OUT + f)):
            js = extract_scripts(open(path, encoding='utf-8').read())
            js_path = W + 'verify/%s.%s.check.js' % (f, tag)
            open(js_path, 'w', encoding='utf-8').write(js)
            rc, err = node_check(js_path)
            print('%s %s: node --check rc=%d %s' % (f, tag, rc, err))
            if tag == 'old':
                old_rc, old_err = rc, err
            else:
                assert rc == old_rc and err == old_err, \
                    'node --check CHANGED for %s: %d %r vs %d %r' % (
                        f, rc, err, old_rc, old_err)
    print('node --check: new matches old exactly (both files)')
    print('REGEN VERIFIED')


if __name__ == '__main__':
    main()
