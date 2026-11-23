#!/usr/bin/env python3
"""splice_i_iii.py — add Black Tiger I + III as ring3/ring4 attires on the
existing BLACK_TIGER character (stacked on PR #339).

PR #318/#339 hand-splice pattern: minimal targeted edits, no full regen
(head is NOT generator-clean). BLACK_TIGER already exists, so this edits
the existing entry rather than appending a character.

Edits:
  1. src/data/model_sources.json: BLACK_TIGER gains attires ring3/ring4,
     two model_sources entries, and a bio sentence (object-level text
     splice: the file has pre-existing key-order drift, so no round-trip).
  2. Embedded window.BANNON_MODEL_SOURCES JSON in both engine files:
     same BLACK_TIGER object replaced (compact serialization).
  3. MODEL_LIBRARY: 2 new BLACK_TIGER rows (I + III), after the IV row.
  4. CHAR_ALT_MODELS: BLACK_TIGER row extended with ring3 + ring4.
  5. tools/models/gen_model_wiring.py: alt_entries slots extended with
     ring3/ring4 (no character has ring3+ attires today, so this changes
     generator output ONLY for BLACK_TIGER — verified before splicing).
     Without this, the generator would never emit the ring3/ring4 alts.

No heights/defaults change (default stays Black Tiger II, 1.973 m).

Usage: python3 splice_i_iii.py   (run from the wiring/ dir)
Writes *.new files; does NOT overwrite the originals (push step copies).
"""
import copy
import json
import re

I_GLB = 'assets/models/2k22/black_tiger/black_tiger_i.glb'
III_GLB = 'assets/models/2k22/black_tiger/black_tiger_iii.glb'

BIO_ADD = (
    ' Era attires added 2026-11-22: Black Tiger I (Mark Rocco) and Black '
    'Tiger III (Silver King), same 2K22 Eddie base + DIMMA mask, painted '
    'singlets/tights per verified references (I: eBay trading card \u2014 '
    'black singlet, silver belt + waist triangle + tall leg triangles, '
    'silver boots; III: Fire Pro Wrestling Returns sprite \u2014 black '
    'singlet with silver chevron, red outer-thigh panels, gold boots). '
    'Gates 7/9 on both new GLBs (A3 waived: body texture intentionally '
    'repainted with the singlet; A4 waived: M_Hair intentionally removed, '
    'same as the II build).'
)


def new_model_source(attire, glb):
    return {
        'attire': attire,
        'game': 'WWE 2K22 (Zeyrox Eddie Guerrero SummerSlam 05 mod) + '
                'DIMMA Black Tiger mask (2K19)',
        'glb': glb,
        'measured_height_m': 1.973,
        'rig': '130-joint 2K22',
        'rigged': True,
        'scale': 1.0,
        'status': 'rigged',
    }


def modify_bt(bt):
    """Return a modified deep copy of the BLACK_TIGER character dict."""
    bt = copy.deepcopy(bt)
    assert set(bt['attires']) == {'ring1', 'ring2'}, bt['attires'].keys()
    assert len(bt['model_sources']) == 2
    bt['attires']['ring3'] = {'glb': I_GLB, 'label': 'Black Tiger I'}
    bt['attires']['ring4'] = {'glb': III_GLB, 'label': 'Black Tiger III'}
    bt['model_sources'].append(new_model_source('Black Tiger I', I_GLB))
    bt['model_sources'].append(new_model_source('Black Tiger III', III_GLB))
    bt['bio'] += BIO_ADD
    return bt


def pretty_bt(bt):
    s = json.dumps(bt, indent=2, sort_keys=True, ensure_ascii=False)
    return '\n'.join('    ' + ln if ln.strip() else ln for ln in s.split('\n'))


def compact_bt(bt):
    return json.dumps(bt, ensure_ascii=False, separators=(',', ':'),
                      sort_keys=True)


def splice_json_file():
    raw = open('model_sources.json', encoding='utf-8').read()
    data = json.loads(raw)
    bt = next(c for c in data['characters'] if c['key'] == 'BLACK_TIGER')
    new_bt = modify_bt(bt)
    old_s, new_s = pretty_bt(bt), pretty_bt(new_bt)
    assert raw.count(old_s) == 1, 'pretty BLACK_TIGER block count != 1'
    new = raw.replace(old_s, new_s, 1)
    new_data = json.loads(new)
    assert len(new_data['characters']) == 220
    # Everything except BLACK_TIGER must be untouched.
    for old_c, new_c in zip(data['characters'], new_data['characters']):
        if old_c['key'] == 'BLACK_TIGER':
            assert new_c == new_bt
        else:
            assert new_c == old_c
    open('model_sources.new.json', 'w', encoding='utf-8').write(new)
    print('model_sources.json: BLACK_TIGER gains ring3/ring4 + 2 model_sources')
    return data, new_data, bt, new_bt


def splice_engine(fname, orig_data, new_data, bt, new_bt):
    text = open(fname, encoding='utf-8').read()
    orig = text

    # 2. Embedded BANNON_MODEL_SOURCES JSON (compact).
    m = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n', text, re.S)
    assert m, '%s: brick not found' % fname
    emb = m.group(1)
    assert json.loads(emb) == orig_data, '%s: embedded != model_sources.json' % fname
    old_s, new_s = compact_bt(bt), compact_bt(new_bt)
    assert emb.count(old_s) == 1, '%s: compact BLACK_TIGER count != 1' % fname
    new_emb = emb.replace(old_s, new_s, 1)
    text = text.replace(emb, new_emb, 1)

    # 3. MODEL_LIBRARY rows (after the BLACK_TIGER IV row).
    l_anchor = ("  { name:'BLACK TIGER \u00b7 Black Tiger IV (KoC2)', "
                "url:'assets/models/koc2/black_tiger/black_tiger_iv.glb', "
                "charKey:'BLACK_TIGER' },\n")
    assert text.count(l_anchor) == 1, '%s: library anchor count != 1' % fname
    l_rows = ("  { name:'BLACK TIGER \u00b7 Black Tiger I', url:'%s', charKey:'BLACK_TIGER' },\n"
              "  { name:'BLACK TIGER \u00b7 Black Tiger III', url:'%s', charKey:'BLACK_TIGER' },\n"
              % (I_GLB, III_GLB))
    text = text.replace(l_anchor, l_anchor + l_rows, 1)

    # 4. CHAR_ALT_MODELS row: extend the BLACK_TIGER array.
    a_anchor = ("  BLACK_TIGER: [ {id:'BLACK_TIGER_ring2',label:'Black Tiger IV (KoC2)',"
                "url:'assets/models/koc2/black_tiger/black_tiger_iv.glb'} ],\n")
    assert text.count(a_anchor) == 1, '%s: alts anchor count != 1' % fname
    a_row = ("  BLACK_TIGER: [ {id:'BLACK_TIGER_ring2',label:'Black Tiger IV (KoC2)',"
             "url:'assets/models/koc2/black_tiger/black_tiger_iv.glb'}, "
             "{id:'BLACK_TIGER_ring3',label:'Black Tiger I',url:'%s'}, "
             "{id:'BLACK_TIGER_ring4',label:'Black Tiger III',url:'%s'} ],\n"
             % (I_GLB, III_GLB))
    text = text.replace(a_anchor, a_row, 1)

    # Verify: embedded JSON parses and equals the new model_sources.json.
    m2 = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n', text, re.S)
    assert m2, '%s: brick not found after splice' % fname
    assert json.loads(m2.group(1)) == new_data, \
        '%s: embedded JSON != new model_sources.json' % fname
    # Verify: library rows + alts row.
    assert len(re.findall(r"charKey:'BLACK_TIGER' \},", text)) == 4, \
        '%s: library BLACK_TIGER rows != 4' % fname
    assert a_row in text, '%s: alts row missing' % fname

    open(fname + '.new', 'w', encoding='utf-8').write(text)
    added = text.count('\n') - orig.count('\n')
    print('%s: spliced (3 edits, +%d lines)' % (fname, added))
    return text


def splice_generator():
    text = open('gen_model_wiring.py', encoding='utf-8').read()
    anchor = "    for slot in ('ring1', 'entrance1', 'ring2', 'entrance2'):\n"
    assert text.count(anchor) == 1, 'alt_entries slots anchor count != 1'
    new = text.replace(
        anchor,
        "    # ring3/ring4 added by the Black Tiger I+III era-attires lane\n"
        "    # (2026-11-22): BLACK_TIGER is the only character with ring3+\n"
        "    # attires, so this changes generator output only for it.\n"
        "    for slot in ('ring1', 'entrance1', 'ring2', 'entrance2',\n"
        "                 'ring3', 'ring4'):\n", 1)
    compile(new, 'gen_model_wiring.py', 'exec')
    open('gen_model_wiring.new.py', 'w', encoding='utf-8').write(new)
    print('gen_model_wiring.py: alt_entries slots += ring3, ring4')
    return new


def main():
    orig_data, new_data, bt, new_bt = splice_json_file()
    for fname in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        splice_engine(fname, orig_data, new_data, bt, new_bt)
    splice_generator()
    print('ALL SPLICES OK')


if __name__ == '__main__':
    main()
