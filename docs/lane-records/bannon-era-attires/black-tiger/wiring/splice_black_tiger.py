#!/usr/bin/env python3
"""splice_black_tiger.py — hand-splice the BLACK_TIGER character into the wiring.

PR #318 pattern (via the Vader lane's splice_wiring.py, PR #331): minimal
targeted edits, no full regen (head is NOT generator-clean). PR #314 pattern
for a NEW character: also add the key to NEW_CANON in
tools/models/gen_model_wiring.py, or the next generator run silently drops
the hand-spliced defaults row.

Edits (identical in BANNON_v150.html and BANNON_v150.src.html):
  1. src/data/model_sources.json: append BLACK_TIGER character (text splice).
  2. Embedded window.BANNON_MODEL_SOURCES JSON: append same object (compact).
  3. window.CHAR_TARGET_HEIGHT: append "BLACK_TIGER":1.973.
  4. CHAR_MODEL_DEFAULTS: BLACK_TIGER row (2K22 Black Tiger II GLB).
  5. MODEL_LIBRARY: 2 BLACK_TIGER rows (default II + KoC2 IV alternate).
  6. CHAR_ALT_MODELS: BLACK_TIGER row with the KoC2 IV attire (ring2).
  7. tools/models/gen_model_wiring.py: 'BLACK_TIGER' into NEW_CANON.

Usage: python3 splice_black_tiger.py   (run from the wiring/ dir)
Writes *.new files; does NOT overwrite the originals (push step copies).
"""
import json
import re

DEFAULT_GLB = 'assets/models/2k22/black_tiger/black_tiger.glb'
IV_GLB = 'assets/models/koc2/black_tiger/black_tiger_iv.glb'

BLACK_TIGER = {
    'archetype': 'highFlyer',
    'astrology': None,
    'attires': {
        'ring1': {'glb': DEFAULT_GLB, 'label': 'Black Tiger II'},
        'ring2': {'glb': IV_GLB, 'label': 'Black Tiger IV (KoC2)'},
    },
    'bio': (
        'Onyx Stripe \u2014 Black Tiger, canon #234. Black Tiger II was Eddie '
        'Guerrero, so the modern base is Eddie\u2019s model wearing the Black '
        'Tiger look: DIMMA\u2019s black-and-gold 2K19 mask grafted on, red '
        'tights with a black-and-gold scorpion painted on each thigh (no '
        'source scorpion graphic exists anywhere \u2014 the scorpions are '
        'drawn, from the UV-probed front-thigh centres). No full Black Tiger '
        'mod exists on any 2K game (PWM + web hunt, 2026-11-22) \u2014 only '
        'the DIMMA mask \u2014 so the look was built. NOTE: no 2K26 Eddie '
        'stock .mcd is in hand (charIds 118/957 NOT-LOCATED, Tier 4 CAKs '
        'blocked) \u2014 the base is the repo\u2019s 2K22 Eddie .mdl '
        '(SummerSlam 2005 attire, bare chest), textured from Zeyrox\u2019s '
        '2K22 Eddie mod (byte-identical .mdl files, so the textures are '
        'guaranteed UV-compatible). The KoC2 Black Tiger IV look (white '
        'singlet/tights, silver mask) is the alternate attire. Gate 8/9 '
        'PASS on the default GLB (A4 waived: M_Hair intentionally removed, '
        'the mask covers the head); bind + idle renders look-checked.'
    ),
    'canon_name': 'Onyx Stripe',
    'default_model': DEFAULT_GLB,
    'engine_canon': None,
    'faction': 'Independent',
    'key': 'BLACK_TIGER',
    'label': 'Black Tiger II',
    'legacy_default': None,
    'model_sources': [
        {
            'attire': 'Black Tiger II',
            'game': 'WWE 2K22 (Zeyrox Eddie Guerrero SummerSlam 05 mod) + '
                    'DIMMA Black Tiger mask (2K19)',
            'glb': DEFAULT_GLB,
            'measured_height_m': 1.973,
            'rig': '130-joint 2K22',
            'rigged': True,
            'scale': 1.0,
            'status': 'rigged',
        },
        {
            'attire': 'Black Tiger IV (KoC2)',
            'game': 'King of Colosseum II (KoC2)',
            'glb': IV_GLB,
            'measured_height_m': 1.884,
            'rig': '52-joint KoC2',
            'rigged': True,
            'scale': 1.0,
            'status': 'rigged',
        },
    ],
    'name': 'Black Tiger',
    'numerology': None,
    'parts': [],
    'proc': {
        'accent': 13938487,
        'attire': 'LONG_TIGHTS',
        'body': {'fat': 0.1, 'musc': 0.8},
        'col': 14569905,
        'hair': 'BALD',
        'skin': 11369059,
    },
    'status': 'canon',
    'target_height_m': 1.973,
    'target_height_source': 'measured from the 2K22 Black Tiger GLB itself (bind pose)',
}


def splice_json_file():
    raw = open('model_sources.json', encoding='utf-8').read()
    data = json.loads(raw)
    assert all(c['key'] != 'BLACK_TIGER' for c in data['characters']), 'BLACK_TIGER already present'
    assert data['characters'][-1]['key'] == 'WADE_BARRETT', 'last char is not WADE_BARRETT'
    pretty = json.dumps(BLACK_TIGER, indent=2, sort_keys=True, ensure_ascii=False)
    # Characters sit at indent 4 in the file (keys at 6); re-indent +4.
    pretty = '\n'.join('    ' + ln if ln.strip() else ln for ln in pretty.split('\n'))
    anchor = '    }\n  ],\n  "version": 1\n}'
    assert raw.count(anchor) == 1, 'json tail anchor count != 1'
    new = raw.replace(anchor, '    },\n' + pretty + '\n  ],\n  "version": 1\n}', 1)
    new_data = json.loads(new)
    assert len(new_data['characters']) == 220, len(new_data['characters'])
    assert new_data['characters'][-1]['key'] == 'BLACK_TIGER'
    assert new_data['characters'][:-1] == data['characters']
    open('model_sources.new.json', 'w', encoding='utf-8').write(new)
    print('model_sources.json: 219 -> 220 chars, BLACK_TIGER appended')
    return new_data


def splice_engine(fname, new_data):
    text = open(fname, encoding='utf-8').read()
    orig = text

    # 2. Embedded BANNON_MODEL_SOURCES JSON (compact, sorted keys — the
    # generator's brick_js serialization).
    compact = json.dumps(BLACK_TIGER, ensure_ascii=False, separators=(',', ':'), sort_keys=True)
    anchor = '}],"version":1};'
    assert text.count(anchor) == 1, '%s: brick tail anchor count != 1' % fname
    text = text.replace(anchor, '},' + compact + '],"version":1};', 1)

    # 3. Heights literal.
    h_anchor = '"WADE_BARRETT":2.01};'
    assert text.count(h_anchor) == 1, '%s: heights anchor count != 1' % fname
    text = text.replace(h_anchor, '"WADE_BARRETT":2.01,"BLACK_TIGER":1.973};', 1)

    # 4. CHAR_MODEL_DEFAULTS row (after the WADE_BARRETT row).
    d_anchor = ("  WADE_BARRETT:{url:'assets/models/2k26/wade_barrett_announcer/announcer_attire.glb',"
                "name:'WADE BARRETT · Announcer Attire'},\n")
    assert text.count(d_anchor) == 1, '%s: defaults anchor count != 1' % fname
    d_row = ("  BLACK_TIGER:{url:'%s',name:'BLACK TIGER · Black Tiger II'},\n" % DEFAULT_GLB)
    text = text.replace(d_anchor, d_anchor + d_row, 1)

    # 5. MODEL_LIBRARY rows (after the WADE_BARRETT row).
    l_anchor = ("  { name:'WADE BARRETT · Announcer Attire', url:'assets/models/2k26/wade_barrett_announcer/announcer_attire.glb', "
                "charKey:'WADE_BARRETT' },\n")
    assert text.count(l_anchor) == 1, '%s: library anchor count != 1' % fname
    l_rows = ("  { name:'BLACK TIGER · Black Tiger II', url:'%s', charKey:'BLACK_TIGER' },\n"
              "  { name:'BLACK TIGER · Black Tiger IV (KoC2)', url:'%s', charKey:'BLACK_TIGER' },\n"
              % (DEFAULT_GLB, IV_GLB))
    text = text.replace(l_anchor, l_anchor + l_rows, 1)

    # 6. CHAR_ALT_MODELS row (after the NIA_JAX row).
    a_anchor = ("  NIA_JAX: [ {id:'NIA_JAX_entrance1',label:'Queen of the Ring 2024',"
                "url:'assets/models/2k26/nia_jax_2019/queen_of_the_ring_2024__bakedfile01.glb'} ],\n")
    assert text.count(a_anchor) == 1, '%s: alts anchor count != 1' % fname
    a_row = ("  BLACK_TIGER: [ {id:'BLACK_TIGER_ring2',label:'Black Tiger IV (KoC2)',url:'%s'} ],\n" % IV_GLB)
    text = text.replace(a_anchor, a_anchor + a_row, 1)

    # Verify: embedded JSON parses and equals the new model_sources.json.
    m = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n', text, re.S)
    assert m, '%s: brick not found after splice' % fname
    emb = json.loads(m.group(1))
    assert emb == new_data, '%s: embedded JSON != new model_sources.json' % fname
    # Verify: heights literal parses and has BLACK_TIGER.
    m2 = re.search(r'window\.CHAR_TARGET_HEIGHT = (\{.*?\});', text, re.S)
    assert m2, '%s: heights not found' % fname
    heights = json.loads(m2.group(1))
    assert heights.get('BLACK_TIGER') == 1.973, heights.get('BLACK_TIGER')
    assert len(heights) == 220, len(heights)
    # Verify: exactly one BLACK_TIGER row in each section.
    for pat, n in [(r"^[ \t]*BLACK_TIGER:\{url:'", 1),
                   (r"charKey:'BLACK_TIGER' \},", 2),
                   (r"^[ \t]*BLACK_TIGER: \[ ", 1)]:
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
        "             'BLACK_TIGER']  # era attires (2026-11-22): Black Tiger/Onyx Stripe, canon #234\n", 1)
    compile(new, 'gen_model_wiring.py', 'exec')
    open('gen_model_wiring.new.py', 'w', encoding='utf-8').write(new)
    print('gen_model_wiring.py: BLACK_TIGER added to NEW_CANON')
    return new


def main():
    new_data = splice_json_file()
    for fname in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        splice_engine(fname, new_data)
    splice_generator()
    print('ALL SPLICES OK')


if __name__ == '__main__':
    main()
