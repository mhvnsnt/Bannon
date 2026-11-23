#!/usr/bin/env python3
"""Commit A verification + HTML regen for #259.

1. MERGE REPLAY (control + corrected): run tools/models/merge_wave3b_models.py
   in a scratch repo layout (Titan lane's 34-char pre-3b base + fetched
   osprey/chyna GLBs + wave3b-index). Control: original roster-meta +
   original script must reproduce the branch's RICOCHET/CHYNA blocks
   exactly. Corrected: corrected roster-meta + corrected script must
   reproduce the corrected OSPREAY/CHYNA blocks exactly. Other slugs
   SKIP (no GLBs on disk) — only osprey + chyna build.
2. HTML REGEN: run the corrected gen_model_wiring.py on the corrected
   model_sources.json + the branch HTMLs in a scratch repo root.
3. HTML DIFF AUDIT: the two giant literal lines (BANNON_MODEL_SOURCES
   brick + CHAR_TARGET_HEIGHT) are compared as parsed JSON, not text —
   only the OSPREAY/RICOCHET/CHYNA entries may differ. Every other
   changed line must mention only Aerialist/Melissa tokens.
4. IDEMPOTENCY: a second generator run must be byte-identical.
5. node --check: extract inline <script> bodies from old + new HTMLs and
   check both; new must match old's pass/fail exactly.

Writes huntbd/BANNON_v150.corrected.html + BANNON_v150.src.corrected.html.
"""
import json
import os
import re
import shutil
import subprocess
import sys

W = '/home/hatch/workspace/bannon-canon-splits/aerialist-melissa/'
H = W + 'huntbd/'
TITAN = '/home/hatch/workspace/bannon-titan-split/huntbd/'
BASE = TITAN + 'model_sources.base.json'  # 34-char pre-3b base


def sh(cmd, cwd=None):
    r = subprocess.run(cmd, cwd=cwd, capture_output=True, text=True)
    if r.returncode != 0:
        raise SystemExit('FAILED %s\n%s\n%s' % (cmd, r.stdout, r.stderr))
    return r.stdout


def replay(tag, roster_meta_src, merge_src, expect_keys):
    """Run the merge in a scratch layout; return the built blocks."""
    root = W + 'replay_merge_%s/' % tag
    shutil.rmtree(root, ignore_errors=True)
    os.makedirs(root + 'src/data', exist_ok=True)
    os.makedirs(root + 'assets/models/2k26', exist_ok=True)
    os.makedirs(root + 'assets/models/2k19/osprey', exist_ok=True)
    os.makedirs(root + 'assets/models/2k26/chyna', exist_ok=True)
    os.makedirs(root + 'tools/models', exist_ok=True)
    shutil.copy(BASE, root + 'src/data/model_sources.json')
    shutil.copy(H + 'wave3b-index.json',
                root + 'assets/models/2k26/wave3b-index.json')
    shutil.copy(roster_meta_src,
                root + 'assets/models/2k26/roster-meta-wave3b.json')
    shutil.copy(merge_src, root + 'tools/models/merge_wave3b_models.py')
    for g in ('osprey_default.glb', 'osprey_white_purple.glb',
              'osprey_entrance_rb.glb', 'osprey_entrance_wp.glb'):
        shutil.copy(H + 'glbs/' + g, root + 'assets/models/2k19/osprey/' + g)
    shutil.copy(H + 'glbs/chyna_default.glb',
                root + 'assets/models/2k26/chyna/chyna_default.glb')
    out = sh([sys.executable, root + 'tools/models/merge_wave3b_models.py'])
    print('--- replay %s ---' % tag)
    print(out)
    data = json.load(open(root + 'src/data/model_sources.json',
                          encoding='utf-8'))
    got = {c['key']: c for c in data['characters'] if c['key'] in expect_keys}
    assert set(got) == set(expect_keys), (set(got), set(expect_keys))
    return got


def extract_scripts(html):
    """Inline <script> bodies (no src=), concatenated like the Titan lane."""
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
    # Strip the file path (old/new filenames differ by construction);
    # compare return code + line number + message only.
    first = (r.stderr or '').strip().split('\n')[0]
    first = re.sub(r'^.*?\.check\.js', 'FILE', first)
    return r.returncode, first[:200]


def main():
    branch = json.load(open(H + 'model_sources.json', encoding='utf-8'))
    corrected = json.load(open(H + 'model_sources.corrected.json',
                               encoding='utf-8'))
    b_by = {c['key']: c for c in branch['characters']}
    c_by = {c['key']: c for c in corrected['characters']}

    # 1. Merge replay — control + corrected.
    control = replay('control', H + 'roster-meta-wave3b.json',
                     H + 'merge_wave3b_models.py', ('RICOCHET', 'CHYNA'))
    assert control['RICOCHET'] == b_by['RICOCHET'], 'control RICOCHET mismatch'
    assert control['CHYNA'] == b_by['CHYNA'], 'control CHYNA mismatch'
    print('CONTROL replay reproduces branch RICOCHET/CHYNA blocks exactly')
    fixed = replay('fixed', H + 'roster-meta-wave3b.corrected.json',
                   H + 'merge_wave3b_models.corrected.py', ('OSPREAY', 'CHYNA'))
    assert fixed['OSPREAY'] == c_by['OSPREAY'], 'corrected OSPREAY mismatch'
    assert fixed['CHYNA'] == c_by['CHYNA'], 'corrected CHYNA mismatch'
    print('CORRECTED replay reproduces corrected OSPREAY/CHYNA blocks exactly')

    # 2. HTML regen in a scratch repo root.
    root = W + 'regen_a/'
    shutil.rmtree(root, ignore_errors=True)
    os.makedirs(root + 'src/data', exist_ok=True)
    os.makedirs(root + 'tools/models', exist_ok=True)
    shutil.copy(H + 'model_sources.corrected.json',
                root + 'src/data/model_sources.json')
    shutil.copy(H + 'gen_model_wiring.corrected.py',
                root + 'tools/models/gen_model_wiring.py')
    for f in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        shutil.copy(H + f, root + f)
    out = sh([sys.executable, root + 'tools/models/gen_model_wiring.py', root])
    print('--- gen run 1 ---')
    print(out)
    assert 'pruned 1 stale rows (RICOCHET)' in out, out
    assert 'RICOCHET not in model_sources.json yet (skipped)' in out, out
    first = {}
    for f in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        first[f] = open(root + f, 'rb').read()
    out2 = sh([sys.executable, root + 'tools/models/gen_model_wiring.py', root])
    for f in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        assert open(root + f, 'rb').read() == first[f], \
            'generator NOT idempotent on %s' % f
    print('IDEMPOTENT: second run byte-identical')
    for f in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        dest = H + f.replace('.html', '.corrected.html')
        shutil.copy(root + f, dest)
        print('WROTE %s (%d bytes)' % (dest, len(first[f])))

    # 3. HTML diff audit.
    TOKENS = ('RICOCHET', 'OSPREAY', 'Ospreay', 'OSPREY', 'osprey',
              'Aerialist', 'AERIALIST', 'Ricochet', 'CHYNA', 'Chyna',
              'Melissa', 'MELISSA')
    for f in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        old = open(H + f, encoding='utf-8').read()
        new = open(H + f.replace('.html', '.corrected.html'),
                   encoding='utf-8').read()
        old_lines = old.split('\n')
        new_lines = new.split('\n')
        # The brick + heights literals are single giant lines; compare as JSON.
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
        assert set(o_by) - set(n_by) == {'RICOCHET'}, set(o_by) - set(n_by)
        assert set(n_by) - set(o_by) == {'OSPREAY'}, set(n_by) - set(o_by)
        for k in set(o_by) & set(n_by):
            if k == 'CHYNA':
                assert o_by[k] != n_by[k]
                assert n_by[k]['canon_name'] is None
                assert n_by[k]['bio'] == c_by['CHYNA']['bio']
                for fld in o_by[k]:
                    if fld not in ('canon_name', 'bio'):
                        assert o_by[k][fld] == n_by[k][fld], fld
            else:
                assert o_by[k] == n_by[k], 'brick drift on %s' % k
        assert n_by['OSPREAY'] == c_by['OSPREAY']
        assert set(old_h) - set(new_h) == {'RICOCHET'}
        assert set(new_h) - set(old_h) == {'OSPREAY'}
        assert new_h['OSPREAY'] == old_h['RICOCHET'] == 1.981
        for k in set(old_h) & set(new_h):
            assert old_h[k] == new_h[k], 'height drift on %s' % k
        # Line diff: every changed line (other than the 2 literal lines)
        # must be an Aerialist/Melissa line.
        import difflib
        sm = difflib.SequenceMatcher(a=old_lines, b=new_lines, autojunk=False)
        changed = 0
        for tag, i1, i2, j1, j2 in sm.get_opcodes():
            if tag == 'equal':
                continue
            for line in old_lines[i1:i2] + new_lines[j1:j2]:
                if len(line) > 5000:
                    # brick / heights literal — already audited as JSON
                    assert ('BANNON_MODEL_SOURCES' in line
                            or 'CHAR_TARGET_HEIGHT' in line), line[:120]
                    continue
                changed += 1
                assert any(t in line for t in TOKENS), \
                    'NON-AERIALIST/MELISSA line changed in %s: %r' % (f, line[:200])
        assert 'RICOCHET' not in new, 'RICOCHET survives in %s' % f
        print('%s: brick+heights audited as JSON; %d short changed lines, '
              'all Aerialist/Melissa; RICOCHET fully gone' % (f, changed))

    # 4. node --check on extracted scripts, old vs new.
    for f in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        for tag, path in (('old', H + f),
                          ('new', H + f.replace('.html', '.corrected.html'))):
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


if __name__ == '__main__':
    main()
