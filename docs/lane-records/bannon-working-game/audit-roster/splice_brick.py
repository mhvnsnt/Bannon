#!/usr/bin/env python3
"""Splice ONLY the BANNON_MODEL_SOURCES brick into the two engine HTMLs.

Uses the fetched gen_model_wiring.py's own apply_brick() (imported, not
copied) with the NEW model_sources.json. Everything outside the brick stays
byte-identical — the full regen would also reorder the MODEL_LIBRARY +
CHAR_MODEL_DEFAULTS sections (the current HTMLs are out of sync with the
current JSON in section ORDER, a pre-existing merge artifact, not this
lane's change to land).

Outputs: new_BANNON_v150.html, new_BANNON_v150.src.html
Asserts: the diff vs current is confined to the brick span; the new brick
contains all 722 characters; CHAR_TARGET_HEIGHT covers all 722 keys.
"""
import importlib.util
import json
import re
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
spec = importlib.util.spec_from_file_location("gen_model_wiring", WD + "gen_model_wiring.py")
gen = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gen)

data = json.load(open(WD + 'new_model_sources.json'))
n_chars = len(data['characters'])
print(f'new model_sources: {n_chars} characters')

for src_name, out_name in [('current_BANNON_v150.html', 'new_BANNON_v150.html'),
                           ('current_BANNON_v150.src.html', 'new_BANNON_v150.src.html')]:
    text = open(WD + src_name, encoding='utf-8').read()
    log = []
    new_text = gen.apply_brick(text, data, log)
    print(src_name, '->', log)
    assert new_text != text, 'brick splice produced no change?!'
    # the diff must be confined to the brick span
    s = text.index(gen.BRICK_START)
    assert text[:s] == new_text[:s], 'content BEFORE the brick changed!'
    e_old = text.index('</script>', s) + len('</script>')
    e_new = new_text.index('</script>', s) + len('</script>')
    # after the brick's </script> comes the FRONTEND brick + </html>; apply_brick
    # preserves that suffix verbatim (separator + rest).
    assert text[e_old:] == new_text[e_new:], 'content AFTER the brick changed!'
    assert new_text[e_new:].startswith('\n\n\n<script>\n// === BANNON_FRONTEND'), 'frontend brick separator changed'
    # brick content checks
    brick = new_text[s:e_new]
    assert f'"key":"ANONYMOUS_GM"' in brick, 'ANONYMOUS_GM missing from brick'
    assert f'"key":"2K26_106"' in brick, '2K26_106 missing from brick'
    assert f'"key":"SHINSUKE_NAKAMURA"' in brick, 'SHINSUKE_NAKAMURA missing from brick'
    assert '"key":"SHINSUKE"' not in brick, 'stale SHINSUKE key in brick!'
    assert f'"key":"KEVIN_335"' in brick and f'"key":"BRUTUS_1028"' in brick
    # count characters in the blob: the literal is compact JSON; count "key": occurrences
    blob = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\nwindow\.CHAR_TARGET_HEIGHT',
                     brick, re.S).group(1)
    blob_data = json.loads(blob)
    assert len(blob_data['characters']) == n_chars, f"blob has {len(blob_data['characters'])} chars, expected {n_chars}"
    hlit = re.search(r'window\.CHAR_TARGET_HEIGHT = (\{.*?\});', brick, re.S).group(1)
    heights = json.loads(hlit)
    assert len(heights) == n_chars, f"heights cover {len(heights)} keys, expected {n_chars}"
    assert heights['ANONYMOUS_GM'] == 1.88 and heights['2K26_106'] == 1.88
    assert heights['SHINSUKE_NAKAMURA'] == 1.964
    # no new CHAR_MODEL_DEFAULTS rows (model-less chars have no default_model)
    assert 'ANONYMOUS_GM:' not in new_text[:s], 'unexpected defaults row for a model-less char'
    # comment count
    m = re.search(r'Registers the (\d+) new characters \((\d+) roster candidates \+ (\d+) Numbered\)', brick)
    print(f'  brick comment: {m.group(0)}')
    open(WD + out_name, 'w', encoding='utf-8').write(new_text)
    print(f'  wrote {out_name} ({len(new_text)} bytes, was {len(text)})')
print('BRICK SPLICE OK')
