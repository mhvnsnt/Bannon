#!/usr/bin/env python3
"""Surgical HTML update for the canon-splits retarget (Algorithm-lane
precedent — see its build_htmls.py).

WHY SURGICAL: a full gen_model_wiring.py re-run on the web-upgrade HTMLs
produces ~150 lines of pure row REORDERING (the base HTMLs' library rows
are not in JSON order — merges appended without regen) AND regresses 4
display names (the merge hand-fixed the Ospreay library rows to
"WILL OSPREAY · ..."; the generator would re-emit "RICOCHET · ..." from
c['name']) AND fixes a stale brick count comment ("23 new characters" ->
"36"). All pre-existing web-upgrade generator-sync drift, out of scope
for a canon split. So only the split's own lines change, computed with
the generator's own functions (brick_js, default_row, library_row,
alt_entries) from the corrected JSON:

  * brick literal (BANNON_MODEL_SOURCES) + heights literal — replaced
    with the generator's output for the corrected JSON;
  * CHAR_MODEL_DEFAULTS — OSPREAY row inserted after DAMIAN_PRIEST
    (the last NEW_CANON key, where the generator would emit it);
  * MODEL_LIBRARY — the 4 Ospreay rows re-keyed RICOCHET -> OSPREAY
    in place (names already "WILL OSPREAY · ...");
  * CHAR_ALT_MODELS — the RICOCHET row replaced in place by the
    OSPREAY row (same 3 Ospreay URLs, OSPREAY_* ids).

Verification: the brick + heights parse to exactly the corrected JSON;
the line-multiset diff vs the original is exactly the expected lines,
every one an Aerialist line; node --check matches old exactly.
"""
import importlib.util
import json
import re
import subprocess
import sys
from collections import Counter

W = '/home/hatch/workspace/bannon-canon-splits/retarget/'
OUT = W + 'out/'
HTMLS = ('BANNON_v150.html', 'BANNON_v150.src.html')

TOKENS = ('RICOCHET', 'OSPREAY', 'Ospreay', 'OSPREY', 'osprey',
          'Aerialist', 'AERIALIST', 'Ricochet', 'CHYNA', 'Chyna',
          'Melissa', 'MELISSA')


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
    spec = importlib.util.spec_from_file_location(
        'gen_model_wiring', OUT + 'gen_model_wiring.py')
    gen = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(gen)

    orig = json.load(open(W + 'wu/model_sources.json', encoding='utf-8'))
    data = json.load(open(OUT + 'model_sources.json', encoding='utf-8'))
    o_by = {c['key']: c for c in orig['characters']}
    n_by = {c['key']: c for c in data['characters']}
    osp = n_by['OSPREAY']
    ric = n_by['RICOCHET']

    # Generator-computed new content.
    brick = gen.brick_js(data)
    m = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n', brick, re.S)
    assert m, 'generator brick has no literal line'
    new_literal = m.group(1)
    assert json.loads(new_literal) == data
    h = re.search(r'window\.CHAR_TARGET_HEIGHT = (\{.*?\});', brick)
    assert h, 'generator brick has no heights line'
    new_hlit = h.group(1)
    assert json.loads(new_hlit) == {c['key']: c['target_height_m']
                                    for c in data['characters']}
    osp_default_row = gen.default_row(osp)
    osp_lib_rows = [gen.library_row(osp, mod) for mod in osp['model_sources']]
    osp_alt_row = '  OSPREAY: [ %s ],' % ', '.join(gen.alt_entries(osp))
    assert osp_default_row == (
        "  OSPREAY:{url:'assets/models/2k19/osprey/osprey_default.glb',"
        "name:'WILL OSPREAY · Default'},"), osp_default_row
    print('generator-computed rows:')
    print('  defaults:', osp_default_row)
    print('  alts:', osp_alt_row)
    for r in osp_lib_rows:
        print('  library:', r)

    for fname in HTMLS:
        text = open(W + 'wu/' + fname, encoding='utf-8').read()
        # --- Preconditions: brick + heights in sync with the original JSON.
        bm = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n',
                       text, re.S)
        assert bm, 'brick not found in %s' % fname
        old_literal = bm.group(1)
        assert json.loads(old_literal) == orig, \
            '%s brick does not match original JSON' % fname
        hm = re.search(r'window\.CHAR_TARGET_HEIGHT = (\{.*?\});', text)
        assert hm, 'heights not found in %s' % fname
        old_hlit = hm.group(1)
        assert json.loads(old_hlit) == {c['key']: c['target_height_m']
                                        for c in orig['characters']}, \
            '%s heights do not match original JSON' % fname
        # No OSPREAY *key* yet (the only "OSPREAY" hits are the "WILL
        # OSPREAY" display names in the 4 library rows, hand-fixed by
        # the merge — those stay, re-keyed below).
        assert "charKey:'OSPREAY'" not in text
        assert '  OSPREAY:' not in text
        assert '"key":"OSPREAY"' not in text

        # --- 1. Brick + heights literals.
        new_text = text.replace(
            'window.BANNON_MODEL_SOURCES = ' + old_literal + ';',
            'window.BANNON_MODEL_SOURCES = ' + new_literal + ';', 1)
        assert new_text != text
        new_text = new_text.replace(
            'window.CHAR_TARGET_HEIGHT = ' + old_hlit + ';',
            'window.CHAR_TARGET_HEIGHT = ' + new_hlit + ';', 1)

        # --- 2. Defaults: insert OSPREAY after DAMIAN_PRIEST (last
        # NEW_CANON key — where the generator emits it on a rebuild).
        dam = re.search(r"^  DAMIAN_PRIEST:\{[^}]*\},\n", new_text, re.M)
        assert dam, 'DAMIAN_PRIEST defaults row not found in %s' % fname
        assert new_text.count(dam.group(0)) == 1
        ins_at = dam.end()
        new_text = (new_text[:ins_at] + osp_default_row + '\n'
                    + new_text[ins_at:])

        # --- 3. Library: re-key the 4 Ospreay rows in place.
        lib_by_url = {r.split("url:'")[1].split("'")[0]: r
                      for r in osp_lib_rows}
        assert len(lib_by_url) == 4
        n_lib = 0
        for url, row in lib_by_url.items():
            pat = re.compile(r"^  \{ name:'WILL OSPREAY · [^']*', "
                             r"url:'%s', charKey:'RICOCHET' \},$" % re.escape(url),
                             re.M)
            found = pat.findall(new_text)
            assert len(found) == 1, (fname, url, len(found))
            # The generator's row must differ from the current line ONLY
            # in charKey (the merge already fixed the display names).
            assert found[0].replace("charKey:'RICOCHET'",
                                    "charKey:'OSPREAY'") == row, \
                (fname, found[0], row)
            new_text = pat.sub(lambda _: row, new_text, count=1)
            n_lib += 1
        assert n_lib == 4

        # --- 4. Alts: replace the RICOCHET row in place with OSPREAY's.
        apat = re.compile(r"^  RICOCHET: \[.*\],$", re.M)
        old_alt = apat.findall(new_text)
        assert len(old_alt) == 1, (fname, len(old_alt))
        # Same 3 Ospreay URLs, ids re-keyed RICOCHET_* -> OSPREAY_*.
        old_urls = sorted(re.findall(r"url:'([^']*)'", old_alt[0]))
        new_urls = sorted(re.findall(r"url:'([^']*)'", osp_alt_row))
        assert old_urls == new_urls, (old_urls, new_urls)
        assert old_alt[0].replace('RICOCHET_', 'OSPREAY_').replace(
            '  RICOCHET: [', '  OSPREAY: [') == osp_alt_row, \
            (old_alt[0], osp_alt_row)
        new_text = apat.sub(lambda _: osp_alt_row, new_text, count=1)

        open(OUT + fname, 'w', encoding='utf-8').write(new_text)

        # --- Verification: line-multiset diff must be exactly the
        # expected lines, all Aerialist lines.
        old_lines = text.split('\n')
        new_lines = new_text.split('\n')
        assert len(new_lines) == len(old_lines) + 1, \
            (fname, len(old_lines), len(new_lines))  # +1 defaults row
        co, cn = Counter(old_lines), Counter(new_lines)
        only_old = list((co - cn).elements())
        only_new = list((cn - co).elements())
        # Expected: brick literal, heights literal, 4 library rows,
        # 1 alts row out (7); same 7 in, + 1 defaults row (8).
        assert len(only_old) == 7, (fname, len(only_old), only_old)
        assert len(only_new) == 8, (fname, len(only_new), only_new)
        for l in only_old + only_new:
            if len(l) > 5000:
                assert ('BANNON_MODEL_SOURCES' in l
                        or 'CHAR_TARGET_HEIGHT' in l), l[:120]
                continue
            assert any(t in l for t in TOKENS), \
                'NON-AERIALIST line changed in %s: %r' % (fname, l[:200])
        # Brick + heights parse to the corrected JSON.
        bm2 = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n',
                        new_text, re.S)
        assert json.loads(bm2.group(1)) == data
        hm2 = re.search(r'window\.CHAR_TARGET_HEIGHT = (\{.*?\});', new_text)
        assert json.loads(hm2.group(1)) == {c['key']: c['target_height_m']
                                            for c in data['characters']}
        # Row counts.
        assert len(re.findall(r"charKey:'RICOCHET'", new_text)) == 1
        assert len(re.findall(r"charKey:'OSPREAY'", new_text)) == 4
        assert "  RICOCHET: [" not in new_text
        assert osp_alt_row in new_text
        assert osp_default_row in new_text
        assert ("  RICOCHET:{url:'assets/models/2k26/ricochet/ricochet_pwg.glb',"
                "name:'RICOCHET · PWG'}," in new_text)
        print('%s: 7 lines out / 8 lines in, all Aerialist; brick+heights '
              'parse to corrected JSON (%d bytes)'
              % (fname, len(new_text.encode('utf-8'))))

    # --- node --check old vs new.
    import os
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
    print('SURGICAL HTML UPDATE VERIFIED')


if __name__ == '__main__':
    main()
