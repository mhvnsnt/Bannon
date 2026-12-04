#!/usr/bin/env python3
"""Regenerate the BANNON_MODEL_SOURCES brick in both HTMLs from the
corrected model_sources.json, using the web-upgrade generator's own
brick_js() — surgically.

WHY SURGICAL: a full gen_model_wiring.py re-run on the web-upgrade HTMLs
produces a 150-line diff — 148 lines of pure row REORDERING (the base
HTMLs' defaults/library rows are not in JSON order) + a stale count-comment
fix ("23 new characters" -> "33") + the brick line. The canon split must
touch ONLY Logan/Theory/Ricochet lines, so only the brick's JSON literal
(the one place bios/canon_names live) is replaced, with the generator's
own output. The row ordering + stale count comment are pre-existing
web-upgrade generator-sync drift, out of scope here (flagged in the
report, not fixed by this lane).

Verification:
- diff vs base is exactly 1 line per file (the brick literal);
- the new brick literal parses to exactly the corrected JSON;
- old vs new brick JSON differ ONLY in LOGAN_PAUL / AUSTIN_THEORY /
  RICOCHET (bio + canon_name fields only).
"""
import importlib.util
import json
import re
import sys

W = '/home/hatch/workspace/bannon-canon-splits/algorithm/'

spec = importlib.util.spec_from_file_location(
    'gen_model_wiring', W + 'base/gen_model_wiring.py')
gen = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gen)


def brick_literal(html_text):
    m = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\nwindow\.CHAR_TARGET_HEIGHT',
                  html_text, re.S)
    assert m, 'brick not found'
    return m.group(0), m.group(1)


def main():
    data = json.load(open(W + 'model_sources.corrected.json', encoding='utf-8'))
    brick = gen.brick_js(data)
    # The generator's brick line for the literal:
    m = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n', brick, re.S)
    assert m, 'generator brick has no literal line'
    new_literal = m.group(1)
    assert json.loads(new_literal) == data, 'generator literal != corrected JSON'

    for fname in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        text = open(W + 'base/' + fname, encoding='utf-8').read()
        old_full, old_literal = brick_literal(text)
        old_data = json.loads(old_literal)
        base = json.load(open(W + 'base/model_sources.json', encoding='utf-8'))
        assert old_data == base, '%s brick does not match base JSON' % fname

        # Old vs new brick JSON must differ ONLY in the three characters,
        # bio/canon fields only.
        ok = {c['key']: c for c in old_data['characters']}
        nk = {c['key']: c for c in data['characters']}
        assert set(ok) == set(nk)
        differing = [k for k in ok if ok[k] != nk[k]]
        assert sorted(differing) == ['AUSTIN_THEORY', 'LOGAN_PAUL', 'RICOCHET'], differing
        for k in differing:
            fields = [f for f in ok[k] if ok[k][f] != nk[k][f]]
            assert fields == ['bio'] or fields == ['bio', 'canon_name'], (k, fields)

        new_text = text.replace(
            'window.BANNON_MODEL_SOURCES = ' + old_literal + ';',
            'window.BANNON_MODEL_SOURCES = ' + new_literal + ';', 1)
        assert new_text != text
        out_path = W + fname.replace('.html', '.corrected.html')
        open(out_path, 'w', encoding='utf-8').write(new_text)

        # Diff must be exactly one changed line.
        import difflib
        diff = [l for l in difflib.unified_diff(
            text.splitlines(), new_text.splitlines(), lineterm='')
            if l[:1] in '+-' and not l.startswith(('+++', '---'))]
        assert len(diff) == 2, (fname, len(diff))
        assert all('BANNON_MODEL_SOURCES' in l for l in diff), diff
        print('%s: 1 line changed (brick literal), %d bytes'
              % (fname, len(new_text.encode('utf-8'))))


if __name__ == '__main__':
    main()
