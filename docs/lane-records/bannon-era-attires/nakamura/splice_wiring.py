#!/usr/bin/env python3
"""splice_wiring.py — hand-splice SHINSUKE_NAKAMURA into the wiring.

PR #318 pattern (via the Vader lane's splice_wiring.py, PR #331):
minimal targeted edits, no full regen (head is NOT generator-clean).
PR #314 pattern for a NEW character: also add the key to NEW_CANON in
tools/models/gen_model_wiring.py, or the next generator run silently
drops the hand-spliced defaults row.

Edits (identical in BANNON_v150.html and BANNON_v150.src.html):
  1. src/data/model_sources.json: append SHINSUKE_NAKAMURA (text splice).
  2. Embedded window.BANNON_MODEL_SOURCES JSON: append same object (compact).
  3. window.CHAR_TARGET_HEIGHT: append "SHINSUKE_NAKAMURA":1.964.
  4. CHAR_MODEL_DEFAULTS: SHINSUKE_NAKAMURA row (2K23 ring).
  5. MODEL_LIBRARY: 3 SHINSUKE_NAKAMURA rows (ring + entrance + era).
  6. CHAR_ALT_MODELS: SHINSUKE_NAKAMURA row (entrance1 + ring2 era).
  7. tools/models/gen_model_wiring.py: 'SHINSUKE_NAKAMURA' into NEW_CANON.

Usage: python3 splice_wiring.py
Reads repo/*, writes *.new files next to them; does NOT overwrite the
originals (push step copies).
"""
import json
import re

BASE = 'assets/models/2k19/shinsuke_nakamura/'
RING_GLB = BASE + 'shinsuke_nakamura_50602.glb'
ENTRANCE_GLB = BASE + 'shinsuke_nakamura_50604.glb'
ERA_GLB = BASE + 'shinsuke_nakamura_era_koc2.glb'
HEIGHT = 1.964

NAKAMURA = {
    'archetype': 'striker',
    'astrology': None,
    'attires': {
        'ring1': {'glb': RING_GLB, 'label': '2K23 Ring'},
        'entrance1': {'glb': ENTRANCE_GLB, 'label': '2K23 Entrance'},
        'ring2': {'glb': ERA_GLB, 'label': 'KoC2 Era 2004'},
    },
    'bio': (
        'Hamlet True \u2014 Mars\u2019s book character (Shinsuke Nakamura, '
        'canon #297). ScorPioNIXX\u2019s 2K23 port (2K19 .pac, ch50602 ring '
        '+ ch50604 entrance jacket) is the modern base \u2014 728-joint '
        'YOBJ rig, fully textured. The KoC2 Era 2004 attire puts the '
        'young Nakamura look (short hair, orange boots, silver pants '
        '\u2014 King of Colosseum II, 2004) on that same model: hair '
        'trimmed to a short crop, boots recolored to the KoC2 burnt '
        'orange, tights recolored silver. NOTE: no 2K26 stock Nakamura '
        '.mcd is in hand (charId 630 model NOT-LOCATED, Tier 4 CAKs '
        'blocked) \u2014 the 2K23 port is the modern base until the 2K26 '
        'file is recovered. The 2K23 face keeps its beard (baked into '
        'the head texture) and the shaved-side hairline; the era hair '
        'is a short crop, not a full 2004 restyle. YOBJ gate PASS on '
        'all three GLBs; bind + idle renders look-checked vs the KoC2 '
        'source.'
    ),
    'canon_name': 'Hamlet True',
    'default_model': RING_GLB,
    'faction': 'WWE 2K26',
    'key': 'SHINSUKE_NAKAMURA',
    'label': 'The King of Strong Style',
    'legacy_default': None,
    'model_sources': [
        {
            'attire': '2K23 Ring',
            'game': 'WWE 2K23 port (ScorPioNIXX mod, 2K19 .pac)',
            'glb': RING_GLB,
            'measured_height_m': HEIGHT,
            'rig': '728-joint 2K19',
            'rigged': True,
            'scale': 1.0,
            'status': 'rigged',
        },
        {
            'attire': '2K23 Entrance',
            'game': 'WWE 2K23 port (ScorPioNIXX mod, 2K19 .pac)',
            'glb': ENTRANCE_GLB,
            'measured_height_m': HEIGHT,
            'rig': '728-joint 2K19',
            'rigged': True,
            'scale': 1.0,
            'status': 'rigged',
        },
        {
            'attire': 'KoC2 Era 2004',
            'game': ('WWE 2K23 port (ScorPioNIXX mod) + King of '
                     'Colosseum II era look'),
            'glb': ERA_GLB,
            'measured_height_m': HEIGHT,
            'rig': '728-joint 2K19',
            'rigged': True,
            'scale': 1.0,
            'status': 'rigged',
        },
    ],
    'name': 'Shinsuke Nakamura',
    'numerology': None,
    'parts': [],
    'proc': {
        'accent': 13369344,
        'attire': 'LONG_TIGHTS',
        'body': {'fat': 0.12, 'musc': 0.75},
        'col': 1710618,
        'hair': 'LONG',
        'skin': 9260820,
    },
    'status': 'canon',
    'target_height_m': HEIGHT,
    'target_height_source': 'measured from the 2K23-port GLB itself (bind pose)',
}


def splice_json_file():
    raw = open('repo/model_sources.json', encoding='utf-8').read()
    data = json.loads(raw)
    assert all(c['key'] != 'SHINSUKE_NAKAMURA'
               for c in data['characters']), 'already present'
    assert data['characters'][-1]['key'] == 'WADE_BARRETT', \
        'last char is not WADE_BARRETT'
    pretty = json.dumps(NAKAMURA, indent=2, sort_keys=True,
                        ensure_ascii=False)
    pretty = '\n'.join('    ' + ln if ln.strip() else ln
                       for ln in pretty.split('\n'))
    anchor = '    }\n  ],\n  "version": 1\n}'
    assert raw.count(anchor) == 1, 'json tail anchor count != 1'
    new = raw.replace(anchor, '    },\n' + pretty +
                      '\n  ],\n  "version": 1\n}', 1)
    new_data = json.loads(new)
    # Base at re-fetch (head f81ca1de, 2026-11-22 ~14:40) has 219 chars
    # (a merged lane added one since the 218-char base) -> 220 after splice.
    assert len(new_data['characters']) == 220, len(new_data['characters'])
    assert new_data['characters'][-1]['key'] == 'SHINSUKE_NAKAMURA'
    assert new_data['characters'][:-1] == data['characters']
    open('repo/model_sources.new.json', 'w', encoding='utf-8').write(new)
    print('model_sources.json: %d -> %d chars, SHINSUKE_NAKAMURA appended'
          % (len(data['characters']), len(new_data['characters'])))
    return new_data


def splice_engine(fname, new_data):
    text = open(fname, encoding='utf-8').read()
    orig = text

    # 2. Embedded BANNON_MODEL_SOURCES JSON (compact, sorted keys).
    compact = json.dumps(NAKAMURA, ensure_ascii=False,
                         separators=(',', ':'), sort_keys=True)
    anchor = '}],"version":1};'
    assert text.count(anchor) == 1, '%s: brick tail anchor count != 1' % fname
    text = text.replace(anchor, '},' + compact + '],"version":1};', 1)

    # 3. Heights literal.
    h_anchor = '"WADE_BARRETT":2.01};'
    assert text.count(h_anchor) == 1, '%s: heights anchor count != 1' % fname
    text = text.replace(h_anchor,
                        '"WADE_BARRETT":2.01,"SHINSUKE_NAKAMURA":1.964};', 1)

    # 4. CHAR_MODEL_DEFAULTS row (after the WADE_BARRETT row).
    d_anchor = ("  WADE_BARRETT:{url:'assets/models/2k26/wade_barrett_announcer/announcer_attire.glb',"
                "name:'WADE BARRETT · Announcer Attire'},\n")
    assert text.count(d_anchor) == 1, '%s: defaults anchor count != 1' % fname
    d_row = ("  SHINSUKE_NAKAMURA:{url:'%s',name:'SHINSUKE NAKAMURA · 2K23 Ring'},\n"
             % RING_GLB)
    text = text.replace(d_anchor, d_anchor + d_row, 1)

    # 5. MODEL_LIBRARY rows (after the WADE_BARRETT row).
    l_anchor = ("  { name:'WADE BARRETT · Announcer Attire', url:'assets/models/2k26/wade_barrett_announcer/announcer_attire.glb', "
                "charKey:'WADE_BARRETT' },\n")
    assert text.count(l_anchor) == 1, '%s: library anchor count != 1' % fname
    l_rows = ("  { name:'SHINSUKE NAKAMURA · 2K23 Ring', url:'%s', charKey:'SHINSUKE_NAKAMURA' },\n"
              "  { name:'SHINSUKE NAKAMURA · 2K23 Entrance', url:'%s', charKey:'SHINSUKE_NAKAMURA' },\n"
              "  { name:'SHINSUKE NAKAMURA · KoC2 Era 2004', url:'%s', charKey:'SHINSUKE_NAKAMURA' },\n"
              % (RING_GLB, ENTRANCE_GLB, ERA_GLB))
    text = text.replace(l_anchor, l_anchor + l_rows, 1)

    # 6. CHAR_ALT_MODELS row (after the NIA_JAX row).
    a_anchor = ("  NIA_JAX: [ {id:'NIA_JAX_entrance1',label:'Queen of the Ring 2024',"
                "url:'assets/models/2k26/nia_jax_2019/queen_of_the_ring_2024__bakedfile01.glb'} ],\n")
    assert text.count(a_anchor) == 1, '%s: alts anchor count != 1' % fname
    a_row = ("  SHINSUKE_NAKAMURA: [ {id:'SHINSUKE_NAKAMURA_entrance1',label:'2K23 Entrance',url:'%s'}, "
             "{id:'SHINSUKE_NAKAMURA_ring2',label:'KoC2 Era 2004',url:'%s'} ],\n"
             % (ENTRANCE_GLB, ERA_GLB))
    text = text.replace(a_anchor, a_anchor + a_row, 1)

    # Verify: embedded JSON parses and equals the new model_sources.json.
    m = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n', text, re.S)
    assert m, '%s: brick not found after splice' % fname
    emb = json.loads(m.group(1))
    assert emb == new_data, '%s: embedded JSON != new model_sources.json' % fname
    # Verify: heights literal parses and has the key.
    m2 = re.search(r'window\.CHAR_TARGET_HEIGHT = (\{.*?\});', text, re.S)
    assert m2, '%s: heights not found' % fname
    heights = json.loads(m2.group(1))
    assert heights.get('SHINSUKE_NAKAMURA') == 1.964, heights.get('SHINSUKE_NAKAMURA')
    assert len(heights) == 220, len(heights)
    # Verify: exactly the expected rows in each section.
    for pat, n in [(r"^[ \t]*SHINSUKE_NAKAMURA:\{url:'", 1),
                   (r"charKey:'SHINSUKE_NAKAMURA' \},", 3),
                   (r"^[ \t]*SHINSUKE_NAKAMURA: \[ ", 1)]:
        assert len(re.findall(pat, text, re.M)) == n, \
            '%s: %s count wrong' % (fname, pat)

    open(fname + '.new', 'w', encoding='utf-8').write(text)
    added = text.count('\n') - orig.count('\n')
    print('%s: spliced (5 edits, +%d lines)' % (fname, added))
    return text


def splice_generator():
    text = open('repo/tools/models/gen_model_wiring.py',
                encoding='utf-8').read()
    anchor = "             'LADY_RHIANNON', 'LION_OF_PUNJAB']\n"
    assert text.count(anchor) == 1, 'NEW_CANON anchor count != 1'
    new = text.replace(
        anchor,
        "             'LADY_RHIANNON', 'LION_OF_PUNJAB',\n"
        "             'SHINSUKE_NAKAMURA']  # era attires (2026-11-22): "
        "Nakamura/Hamlet True, canon #297\n", 1)
    compile(new, 'gen_model_wiring.py', 'exec')
    open('repo/tools/models/gen_model_wiring.new.py', 'w',
         encoding='utf-8').write(new)
    print('gen_model_wiring.py: SHINSUKE_NAKAMURA added to NEW_CANON')
    return new


def main():
    new_data = splice_json_file()
    for fname in ('repo/BANNON_v150.html', 'repo/BANNON_v150.src.html'):
        splice_engine(fname, new_data)
    splice_generator()
    print('ALL SPLICES OK')


if __name__ == '__main__':
    main()
