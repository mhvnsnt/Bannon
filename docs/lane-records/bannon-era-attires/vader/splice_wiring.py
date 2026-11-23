#!/usr/bin/env python3
"""splice_wiring.py — hand-splice the VADER character into the wiring.

PR #318 pattern: minimal targeted edits, no full regen (head is NOT
generator-clean). PR #314 pattern for a NEW character: also add the key
to NEW_CANON in tools/models/gen_model_wiring.py, or the next generator
run silently drops the hand-spliced defaults row.

Edits (identical in BANNON_v150.html and BANNON_v150.src.html):
  1. src/data/model_sources.json: append VADER character (text splice).
  2. Embedded window.BANNON_MODEL_SOURCES JSON: append same object (compact).
  3. window.CHAR_TARGET_HEIGHT: append "VADER":1.94.
  4. CHAR_MODEL_DEFAULTS: VADER row (shared Cubist GLB).
  5. MODEL_LIBRARY: 2 VADER rows (default + era attire).
  6. CHAR_ALT_MODELS: VADER row with the era attire (ring2).
  7. tools/models/gen_model_wiring.py: 'VADER' into NEW_CANON.

Usage: python3 splice_wiring.py
Writes *.new files; does NOT overwrite the originals (push step copies).
"""
import json
import re
import sys

CUBIST_GLB = 'assets/models/2k26/the_cubist/the_cubist_vader_raw_12.glb'
ERA_GLB = 'assets/models/2k26/vader/vader_vpw2_2000.glb'

VADER = {
    'archetype': 'powerhouse',
    'astrology': None,
    'attires': {
        'ring1': {'glb': CUBIST_GLB, 'label': "Vader RAW '12"},
        'ring2': {'glb': ERA_GLB, 'label': 'VPW2 2000'},
    },
    'bio': (
        "Mammoth \u2014 Mars's book character (Vader, canon #11). Breezus's 2K26 "
        "'Vader RAW '12' mod (slot 337, 175-joint rig) is the default \u2014 "
        'shared with THE_CUBIST, whose book monster wears the same model. '
        'The VPW2 2000 attire puts the early-2000s unmasked Vader gear '
        '(bare chest, black trunks, red boots \u2014 Virtual Pro Wrestling 2, '
        '2000) on that same 2K26 model: mask + singlet hidden, trunks '
        'recolored black. NOTE: no 2K26 stock Vader .mcd is in hand '
        '(charId 337 model NOT-LOCATED, Tier 4 CAKs blocked) \u2014 the '
        'Breezus mod is the modern base. The 2K26 head is bald under the '
        'mask, so the VPW2 blond hair does not transfer. Gate 8/8 PASS on '
        'the era GLB; front + idle renders look-checked vs the VPW2 source.'
    ),
    'canon_name': 'Mammoth',
    'default_model': CUBIST_GLB,
    'faction': 'WWE 2K26',
    'key': 'VADER',
    'label': 'Big Van Vader',
    'legacy_default': None,
    'model_sources': [
        {
            'attire': "Vader RAW '12",
            'game': 'WWE 2K26 (Breezus mod)',
            'glb': CUBIST_GLB,
            'measured_height_m': 1.94,
            'rig': '175-joint 2K26',
            'rigged': True,
            'scale': 1.0,
            'status': 'rigged',
        },
        {
            'attire': 'VPW2 2000',
            'game': 'WWE 2K26 (Breezus mod) + Virtual Pro Wrestling 2 era look',
            'glb': ERA_GLB,
            'measured_height_m': 1.94,
            'rig': '175-joint 2K26',
            'rigged': True,
            'scale': 1.0,
            'status': 'rigged',
        },
    ],
    'name': 'Vader',
    'numerology': None,
    'parts': [],
    'proc': {
        'accent': 13369344,
        'attire': 'LONG_TIGHTS',
        'body': {'fat': 0.2, 'musc': 0.8},
        'col': 1710618,
        'hair': 'SHORT',
        'skin': 12618324,
    },
    'status': 'canon',
    'target_height_m': 1.94,
    'target_height_source': 'measured from the Breezus 2K26 GLB itself (bind pose)',
}


def splice_json_file():
    raw = open('model_sources.json', encoding='utf-8').read()
    data = json.loads(raw)
    assert all(c['key'] != 'VADER' for c in data['characters']), 'VADER already present'
    assert data['characters'][-1]['key'] == 'WADE_BARRETT', 'last char is not WADE_BARRETT'
    pretty = json.dumps(VADER, indent=2, sort_keys=True, ensure_ascii=False)
    # Characters sit at indent 4 in the file (keys at 6); re-indent +4.
    pretty = '\n'.join('    ' + ln if ln.strip() else ln for ln in pretty.split('\n'))
    anchor = '    }\n  ],\n  "version": 1\n}'
    assert raw.count(anchor) == 1, 'json tail anchor count != 1'
    new = raw.replace(anchor, '    },\n' + pretty + '\n  ],\n  "version": 1\n}', 1)
    new_data = json.loads(new)
    assert len(new_data['characters']) == 219, len(new_data['characters'])
    assert new_data['characters'][-1]['key'] == 'VADER'
    assert new_data['characters'][:-1] == data['characters']
    open('model_sources.new.json', 'w', encoding='utf-8').write(new)
    print('model_sources.json: 218 -> 219 chars, VADER appended')
    return new_data


def splice_engine(fname, new_data):
    text = open(fname, encoding='utf-8').read()
    orig = text

    # 2. Embedded BANNON_MODEL_SOURCES JSON (compact, sorted keys — the
    # generator's brick_js serialization).
    compact = json.dumps(VADER, ensure_ascii=False, separators=(',', ':'), sort_keys=True)
    anchor = '}],"version":1};'
    assert text.count(anchor) == 1, '%s: brick tail anchor count != 1' % fname
    text = text.replace(anchor, '},' + compact + '],"version":1};', 1)
    # NOTE: the anchor's leading '}' closes the last character object; the
    # replacement re-opens with '},' + compact — i.e. insert ',' + compact
    # between the last object and the array close. Verify by parse below.

    # 3. Heights literal.
    h_anchor = '"WADE_BARRETT":2.01};'
    assert text.count(h_anchor) == 1, '%s: heights anchor count != 1' % fname
    text = text.replace(h_anchor, '"WADE_BARRETT":2.01,"VADER":1.94};', 1)

    # 4. CHAR_MODEL_DEFAULTS row (after the WADE_BARRETT row).
    d_anchor = ("  WADE_BARRETT:{url:'assets/models/2k26/wade_barrett_announcer/announcer_attire.glb',"
                "name:'WADE BARRETT · Announcer Attire'},\n")
    assert text.count(d_anchor) == 1, '%s: defaults anchor count != 1' % fname
    d_row = ("  VADER:{url:'%s',name:'VADER · Vader RAW \\'12'},\n" % CUBIST_GLB)
    text = text.replace(d_anchor, d_anchor + d_row, 1)

    # 5. MODEL_LIBRARY rows (after the WADE_BARRETT row).
    l_anchor = ("  { name:'WADE BARRETT · Announcer Attire', url:'assets/models/2k26/wade_barrett_announcer/announcer_attire.glb', "
                "charKey:'WADE_BARRETT' },\n")
    assert text.count(l_anchor) == 1, '%s: library anchor count != 1' % fname
    l_rows = ("  { name:'VADER · Vader RAW \\'12', url:'%s', charKey:'VADER' },\n"
              "  { name:'VADER · VPW2 2000', url:'%s', charKey:'VADER' },\n" % (CUBIST_GLB, ERA_GLB))
    text = text.replace(l_anchor, l_anchor + l_rows, 1)

    # 6. CHAR_ALT_MODELS row (after the NIA_JAX row).
    a_anchor = ("  NIA_JAX: [ {id:'NIA_JAX_entrance1',label:'Queen of the Ring 2024',"
                "url:'assets/models/2k26/nia_jax_2019/queen_of_the_ring_2024__bakedfile01.glb'} ],\n")
    assert text.count(a_anchor) == 1, '%s: alts anchor count != 1' % fname
    a_row = ("  VADER: [ {id:'VADER_ring2',label:'VPW2 2000',url:'%s'} ],\n" % ERA_GLB)
    text = text.replace(a_anchor, a_anchor + a_row, 1)

    # Verify: embedded JSON parses and equals the new model_sources.json.
    m = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n', text, re.S)
    assert m, '%s: brick not found after splice' % fname
    emb = json.loads(m.group(1))
    assert emb == new_data, '%s: embedded JSON != new model_sources.json' % fname
    # Verify: heights literal parses and has VADER.
    m2 = re.search(r'window\.CHAR_TARGET_HEIGHT = (\{.*?\});', text, re.S)
    assert m2, '%s: heights not found' % fname
    heights = json.loads(m2.group(1))
    assert heights.get('VADER') == 1.94, heights.get('VADER')
    assert len(heights) == 219, len(heights)
    # Verify: exactly one VADER row in each section.
    for pat, n in [(r"^[ \t]*VADER:\{url:'", 1),
                   (r"charKey:'VADER' \},", 2),
                   (r"^[ \t]*VADER: \[ ", 1)]:
        assert len(re.findall(pat, text, re.M)) == n, '%s: %s count wrong' % (fname, pat)

    open(fname + '.new', 'w', encoding='utf-8').write(text)
    added = text.count('\n') - orig.count('\n')
    print('%s: spliced (5 edits, +%d lines)' % (fname, added))
    return text


def splice_generator():
    text = open('gen_model_wiring.py', encoding='utf-8').read()
    anchor = "             'LADY_RHIANNON', 'LION_OF_PUNJAB']\n"
    assert text.count(anchor) == 1, 'NEW_CANON anchor count != 1'
    new = text.replace(
        anchor,
        "             'LADY_RHIANNON', 'LION_OF_PUNJAB',\n"
        "             'VADER']  # era attires (2026-11-22): Vader/Mammoth, canon #11\n", 1)
    compile(new, 'gen_model_wiring.py', 'exec')
    open('gen_model_wiring.new.py', 'w', encoding='utf-8').write(new)
    print('gen_model_wiring.py: VADER added to NEW_CANON')
    return new


def main():
    new_data = splice_json_file()
    for fname in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        splice_engine(fname, new_data)
    splice_generator()
    print('ALL SPLICES OK')


if __name__ == '__main__':
    main()
