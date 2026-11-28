#!/usr/bin/env python3
"""Lane (i) PERSONAS — wire Penta '26 (thirteen, PWM 14379) as a third
attire for PENTAGON_JR (The Matador).

Structural splice only (lane (b) build_wiring.py pattern, resolve305):
- model_sources.json: modify the EXISTING PENTAGON_JR row in place
  (attires.ring2 + model_sources entry + bio sentence). JSON re-serializes
  byte-identically to head except for that row.
- Engine files: library APPEND 1 row; alts row APPEND 1 entry inside the
  existing PENTAGON_JR [...] list; defaults UNTOUCHED (LU-era default
  stays — the '26 is +35% tris but the default is a canon call, flagged
  in the PR body for Mars/coordinator).
- Brick: BANNON_MODEL_SOURCES regen from merged JSON; CHAR_TARGET_HEIGHT
  regen must be byte-identical (target stays 1.962).
"""
import json
import os
import re
import sys

W = os.path.dirname(os.path.abspath(__file__))
HEAD = os.path.join(W, 'head')
OUT = os.path.join(W, 'out')

GLB = 'assets/models/2k26/penta/penta_26.glb'
KEY = 'PENTAGON_JR'
LABEL = "'26"
MEASURED_H = 1.963
JOINTS = 175

LIB_RE2 = re.compile(r"\{ name:'((?:[^'\\]|\\.)*)', url:'([^']+)', "
                     r"charKey:'([^']+)' \}")
DEF_COMPACT = re.compile(r"^  ([A-Z0-9_]+):\{url:'([^']+)',"
                         r"name:'((?:[^'\\]|\\.)*)'\},?$")
DEF_SPACED = re.compile(r"^  ([A-Z0-9_]+):\s*\{\s*url:'([^']+)',\s*"
                        r"name:'((?:[^'\\]|\\.)*)'\s*\},?$")
ATT_RE2 = re.compile(r"^  ([A-Z0-9_]+):\s+\[ ")


def section_spans(text):
    out = {}
    for name, start_marker, end_marker in [
            ('lib', 'const MODEL_LIBRARY = [', '\n];'),
            ('defs', 'CHAR_MODEL_DEFAULTS = {', '\n};'),
            ('alts', 'window.CHAR_ALT_MODELS = {', '\n};')]:
        s = text.find(start_marker)
        assert s != -1, name
        s = text.find('\n', s) + 1
        e = text.find(end_marker, s)
        assert e != -1, name
        out[name] = (s, e)
    return out


def parse_lib_block(block_text):
    pairs = {}
    for l in block_text.split('\n'):
        m = LIB_RE2.search(l)
        if m:
            pairs.setdefault((m.group(3), m.group(2)), []).append(l)
    return pairs


def parse_defs_block(block_text):
    defs = {}
    for l in block_text.split('\n'):
        m = DEF_COMPACT.match(l) or DEF_SPACED.match(l)
        if m:
            defs[m.group(1)] = (m.group(2), l)
    return defs


def parse_alts_block(block_text):
    alts = {}
    for l in block_text.split('\n'):
        m = ATT_RE2.match(l)
        if m:
            alts[m.group(1)] = l
    return alts


def esc(s):
    return s.replace('\\', '\\\\').replace("'", "\\'")


def append_rows(text, spans, name, rows):
    s, e = spans[name]
    interior = text[s:e]
    n_blank = len(interior) - len(interior.rstrip('\n'))
    lines = interior.split('\n')
    while lines and lines[-1].strip() == '':
        lines.pop()
    assert lines, name
    if not lines[-1].rstrip().endswith(','):
        lines[-1] = lines[-1] + ','
    lines.extend(rows)
    body = '\n'.join(lines) + '\n' * n_blank
    return text[:s] + body + text[e:]


def main():
    os.makedirs(OUT, exist_ok=True)
    raw_old = open(os.path.join(HEAD, 'model_sources.json'),
                   encoding='utf-8').read()
    roster = json.loads(raw_old)
    assert json.dumps(roster, indent=2, ensure_ascii=False) == raw_old, \
        'head JSON re-serialization mismatch'
    print('model_sources.json: %d characters, re-serialization exact'
          % len(roster['characters']))

    bykey = {c['key']: c for c in roster['characters']}
    assert KEY in bykey, KEY
    penta = bykey[KEY]
    assert 'ring2' not in (penta.get('attires') or {}), 'ring2 exists already'
    assert all(m['glb'] != GLB for m in penta['model_sources']), 'GLB wired already'
    assert penta['default_model'].endswith('penta_default.glb')
    assert penta['target_height_m'] == 1.962

    penta['attires']['ring2'] = {'glb': GLB, 'label': LABEL}
    penta['model_sources'].append({
        'attire': LABEL,
        'game': 'WWE 2K26 (thirteen mod)',
        'glb': GLB,
        'measured_height_m': MEASURED_H,
        'rig': '%d-joint 2K26' % JOINTS,
        'rigged': True,
        'scale': 1.0,
        'status': 'rigged',
    })
    penta['bio'] += (" thirteen's Penta '26 (2K26, red gear + black jacket) "
                     "is the third attire.")
    out_json = json.dumps(roster, indent=2, ensure_ascii=False)
    open(os.path.join(OUT, 'model_sources.json'), 'w',
         encoding='utf-8').write(out_json)
    # structural diff: ONLY the PENTAGON_JR row may differ, and only in
    # attires / model_sources / bio
    old_roster = json.loads(raw_old)
    new_roster = json.loads(out_json)
    assert len(old_roster['characters']) == len(new_roster['characters'])
    for oc, nc in zip(old_roster['characters'], new_roster['characters']):
        assert oc['key'] == nc['key'], 'character order changed'
        if oc['key'] != KEY:
            assert oc == nc, ('untouched character changed', oc['key'])
        else:
            assert set(oc) == set(nc)
            for k in oc:
                if k not in ('attires', 'model_sources', 'bio'):
                    assert oc[k] == nc[k], ('PENTAGON_JR field changed', k)
            assert set(nc['attires']) - set(oc['attires']) == {'ring2'}
            assert len(nc['model_sources']) - len(oc['model_sources']) == 1
            assert nc['model_sources'][-1]['glb'] == GLB
            assert nc['bio'].startswith(oc['bio'])
    print('JSON splice OK: only the PENTAGON_JR row changed '
          '(attires/model_sources/bio)')

    brick_ms = ('window.BANNON_MODEL_SOURCES = ' +
                json.dumps(roster, separators=(',', ':'), ensure_ascii=False)
                + ';')
    th = {c['key']: c['target_height_m'] for c in roster['characters']}
    brick_th = ('window.CHAR_TARGET_HEIGHT = ' +
                json.dumps(th, separators=(',', ':'), ensure_ascii=False)
                + ';')
    assert '</script' not in brick_ms and '</script' not in brick_th

    lib_row = ("  { name:'PENTAGON JR. \\u00b7 %s', url:'%s', charKey:'%s' },"
               % (esc(LABEL), GLB, KEY))
    alt_entry = ("{id:'%s_ring2',label:'%s',url:'%s'}"
                 % (KEY, esc(LABEL), GLB))

    for fname in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        text = open(os.path.join(HEAD, fname), encoding='utf-8').read()
        spans = section_spans(text)
        o_lib = parse_lib_block(text[spans['lib'][0]:spans['lib'][1]])
        o_def = parse_defs_block(text[spans['defs'][0]:spans['defs'][1]])
        o_alt = parse_alts_block(text[spans['alts'][0]:spans['alts'][1]])
        o_lib_rows = [l for l in text[spans['lib'][0]:spans['lib'][1]]
                      .split('\n') if LIB_RE2.search(l)]
        assert (KEY, GLB) not in o_lib, (fname, 'GLB already in library')
        assert KEY in o_alt, (fname, 'no alts row for PENTAGON_JR')
        assert GLB not in o_alt[KEY], (fname, 'GLB already in alts row')
        old_th_line = [l for l in text.split('\n')
                       if l.startswith('window.CHAR_TARGET_HEIGHT = {')]
        assert len(old_th_line) == 1, fname

        # 1. library append (latest-first by span position: lib vs alts —
        #    splice the LATER span first so offsets don't shift)
        order = sorted(['lib', 'alts'], key=lambda nm: spans[nm][0],
                       reverse=True)
        for nm in order:
            if nm == 'lib':
                text = append_rows(text, spans, nm, [lib_row])
            else:
                # append the entry inside the existing PENTAGON_JR [...] list
                s, e = spans['alts']
                block = text[s:e]
                old_row = o_alt[KEY]
                assert old_row.rstrip().endswith('],'), old_row
                new_row = old_row.rstrip()[:-2] + ', ' + alt_entry + ' ],'
                assert block.count(old_row) == 1, (fname, 'alts row not unique')
                block = block.replace(old_row, new_row)
                text = text[:s] + block + text[e:]
            spans = section_spans(text)

        # 2. brick post-pass — MS line only. The TH line is left
        # byte-identical: no target height changed (PENTAGON_JR stays
        # 1.962), and head's TH key order does NOT match the JSON
        # character order (TRAP_SHINOBI drift), so regenerating it would
        # introduce a gratuitous order-only diff.
        lines = text.split('\n')
        n_ms = n_th = 0
        for i, l in enumerate(lines):
            if l.startswith('window.BANNON_MODEL_SOURCES = {'):
                lines[i] = brick_ms
                n_ms += 1
            elif l.startswith('window.CHAR_TARGET_HEIGHT = {'):
                assert l == old_th_line[0], (fname, 'TH line moved!')
                n_th += 1
        assert n_ms == 1 and n_th == 1, (fname, n_ms, n_th)
        text = '\n'.join(lines)

        # ---- assertions ----
        r_spans = section_spans(text)
        r_lib = parse_lib_block(text[r_spans['lib'][0]:r_spans['lib'][1]])
        r_def = parse_defs_block(text[r_spans['defs'][0]:r_spans['defs'][1]])
        r_alt = parse_alts_block(text[r_spans['alts'][0]:r_spans['alts'][1]])
        r_lib_rows = [l for l in text[r_spans['lib'][0]:r_spans['lib'][1]]
                      .split('\n') if LIB_RE2.search(l)]
        assert len(r_lib) - len(o_lib) == 1, (fname, 'lib delta')
        assert set(r_lib) - set(o_lib) == {(KEY, GLB)}, fname
        assert r_def == o_def, (fname, 'defaults changed!')
        assert set(r_alt) == set(o_alt), (fname, 'alts keys changed!')
        assert r_alt[KEY] != o_alt[KEY] and GLB in r_alt[KEY], fname
        for k in o_alt:
            if k != KEY:
                assert r_alt[k] == o_alt[k], (fname, 'alts row changed', k)
        for l in o_lib_rows:
            assert l in r_lib_rows, (fname, 'lost lib row', l[:80])
        assert lib_row in r_lib_rows, (fname, 'new lib row missing')
        # brick parses + carries the new attire
        for l in text.split('\n'):
            if l.startswith('window.BANNON_MODEL_SOURCES = {'):
                bj = json.loads(l[len('window.BANNON_MODEL_SOURCES = '):-1])
                assert len(bj['characters']) == len(roster['characters'])
                bp = [c for c in bj['characters'] if c['key'] == KEY][0]
                assert bp['attires']['ring2']['glb'] == GLB, fname
                assert len(bp['model_sources']) == 3, fname
        print('%s: lib %d->%d, defs unchanged (%d), alts row +1 entry, '
              'TH identical, brick parses' % (
                  fname, len(o_lib), len(r_lib), len(o_def)))
        open(os.path.join(OUT, fname), 'w', encoding='utf-8').write(text)
    print('ALL WIRING BUILT — outputs in out/')


if __name__ == '__main__':
    main()
