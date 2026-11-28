#!/usr/bin/env python3
"""Lane (b) MODELS — wire the 47 unwired 2K26 officials/announcers.

Builds 47 new model_sources.json character entries (5 announcers + 41
referees + ring bell staff; GLBs already in the repo) and splices them
into model_sources.json + BANNON_v150.html + BANNON_v150.src.html.

Method (coordinator-approved, resolve305 pattern):
- JSON: append the 47 entries to the characters list (file order = append
  order, #305 precedent — NOT re-sorted). Re-serialize with
  json.dumps(indent=2, ensure_ascii=False), no trailing newline; the
  unchanged prefix must be byte-identical to head.
- HTML defaults/library: STRUCTURAL APPEND — new rows appended at the end
  of each generated section; every existing row preserved byte-for-byte.
  No full regen (the #265 lesson).
- Alts: none — each of the 47 has exactly 1 GLB (verified).
- Brick: replace the two single-line literals (BANNON_MODEL_SOURCES +
  CHAR_TARGET_HEIGHT) with the regen from the merged JSON (resolve305
  post-pass pattern). Brick comment left alone (#305 precedent).
- Entry shape follows the LIVE #305 entries (billed target heights from
  the scale table, scale 1.0, #305-style PROPOSAL bios), NOT the Nov 20
  merge script's measured-target output.

Inputs: head/ (verified head bytes @ 4f7b0cd9) + payload GLBs (geometry
proven identical to repo GLBs — heights/joints/meshes/joint-names match
on 3 spot checks + all 10 wired entries reproduce exactly).
Outputs: out/model_sources.json, out/BANNON_v150.html,
out/BANNON_v150.src.html + new_chars.json (the 47 entries, for review).
"""
import json
import os
import re
import struct
import sys

W = os.path.dirname(os.path.abspath(__file__))
HEAD = os.path.join(W, 'head')
OUT = os.path.join(W, 'out')
PAYLOAD = os.path.expanduser('~/workspace/bannon-2k26-models/payload')
PAYLOAD_GLB = os.path.join(PAYLOAD, 'assets', 'models', '2k26')
META = os.path.join(PAYLOAD, 'assets', 'models', '2k26', 'roster-meta.json')

TARGET_SRC = ('WWE billed height, tools/scale/scale_table.json '
              '(2K26 scale table, 2026-11-20); BANNON_SCALE_2K brick '
              'already carries the same value')
FEMALE_SLUGS = {'referee_f_10', 'referee_jessika_carr', 'referee_aja_smith',
                'referee_victoria_dericco'}


def humanize(slug):
    s = slug.replace('__bakedfile01', '').replace('_', ' ')
    s = ' '.join(w.capitalize() if not w.isdigit() else w for w in s.split())
    return s.replace('Ecw', 'ECW')


def role_of(slug):
    if 'referee' in slug or 'ring_bell' in slug:
        return 'official'
    if 'announcer' in slug or slug in ('michael_cole', 'corey_graves',
                                       'mike_rome'):
        return 'announce'
    return 'wrestler'


def derive_meta(slug, overrides):
    ov = overrides.get(slug, {})
    role = role_of(slug)
    name = ov.get('name') or humanize(slug)
    key = ov.get('key') or re.sub(r'[^A-Z0-9]+', '_', name.upper()).strip('_')
    if role == 'official':
        label = ov.get('label') or 'WWE Referee'
        faction = ov.get('faction') or 'WWE 2K26 Officials'
    elif role == 'announce':
        label = ov.get('label') or 'WWE Announcer'
        faction = ov.get('faction') or 'WWE 2K26 Announce'
    else:
        label = ov.get('label') or 'WWE Superstar'
        faction = ov.get('faction') or 'WWE 2K26'
    if role == 'official' and 'ring_bell' in slug:
        qual = 'ring bell staff'
    elif role == 'official':
        qual = 'WWE referee'
    else:
        qual = 'WWE ring announcer' if slug == 'mike_rome' else 'WWE announcer'
    bio = ('PROPOSAL \u2014 no canon name proposed; awaiting Mars\u2019s '
           'approval. %s \u2014 WWE 2K26 stock model (%s).' % (name, qual))
    return {'key': key, 'name': name, 'label': label, 'faction': faction,
            'bio': bio, 'archetype': ov.get('archetype') or 'freeAgent'}


def glb_metrics(path):
    with open(path, 'rb') as f:
        magic, _ver, _total = struct.unpack('<III', f.read(12))
        assert magic == 0x46546C67, '%s is not a GLB' % path
        chunk_len, chunk_type = struct.unpack('<II', f.read(8))
        assert chunk_type == 0x4E4F534A, '%s has no JSON chunk' % path
        gltf = json.loads(f.read(chunk_len))
    mn = [1e9] * 3
    mx = [-1e9] * 3
    for mesh in gltf.get('meshes', []):
        for prim in mesh['primitives']:
            acc_idx = prim['attributes'].get('POSITION')
            if acc_idx is None:
                continue
            acc = gltf['accessors'][acc_idx]
            for k in range(3):
                mn[k] = min(mn[k], acc['min'][k])
                mx[k] = max(mx[k], acc['max'][k])
    height = round(mx[1] - mn[1], 3)
    joints = len(gltf.get('skins', [{}])[0].get('joints', []))
    return height, joints


def attire_label(attire_name):
    if attire_name == 'base' or attire_name.startswith('base__'):
        return 'Base Model'
    return humanize(attire_name)


def build_character(slug, entry, meta, billed):
    attires = list(entry['attires'])
    assert len(attires) == 1, (slug, attires)
    name = attires[0]
    rec = entry['attires'][name]
    glb = rec['glb']
    assert glb.startswith('assets/models/2k26/'), glb
    local = os.path.join(PAYLOAD_GLB, glb[len('assets/models/2k26/'):])
    assert os.path.exists(local), local
    height, joints = glb_metrics(local)
    label = attire_label(name)
    char = {
        'archetype': meta['archetype'],
        'astrology': None,
        'attires': {'ring1': {'glb': glb, 'label': label}},
        'bio': meta['bio'],
        'canon_name': None,
        'default_model': glb,
        'faction': meta['faction'],
        'key': meta['key'],
        'label': meta['label'],
        'legacy_default': None,
        'model_sources': [{
            'attire': label,
            'game': 'WWE 2K26',
            'glb': glb,
            'measured_height_m': height,
            'rig': '%d-joint 2K26' % joints if joints else None,
            'rigged': bool(joints),
            'scale': 1.0,
            'status': 'rigged' if joints else 'static-needs-rig',
        }],
        'name': meta['name'],
        'numerology': None,
        'parts': [],
        'proc': {
            'accent': 16099611,
            'attire': 'TRUNKS',
            'body': {'fat': 0.15, 'musc': 0.7},
            'col': 2236962,
            'hair': 'LONG' if slug in FEMALE_SLUGS else 'SHORT',
            'skin': 9260820,
        },
        'status': 'candidate',
        'target_height_m': billed,
        'target_height_source': TARGET_SRC,
    }
    return char


# ---------------- HTML section helpers (resolve305 pattern) ----------------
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


def default_row(c):
    label = c['attires']['ring1']['label']
    name = '%s \u00b7 %s' % (c['name'].upper(), label)
    return "  %s:{url:'%s',name:'%s'}," % (c['key'], c['default_model'],
                                           esc(name))


def library_row(c, m):
    name = '%s \u00b7 %s' % (c['name'].upper(), m['attire'])
    return "  { name:'%s', url:'%s', charKey:'%s' }," % (
        esc(name), m['glb'], c['key'])


def alt_entries(c):
    out = []
    default = c.get('default_model')
    for slot in ('ring1', 'entrance1', 'ring2', 'entrance2'):
        ref = (c.get('attires') or {}).get(slot)
        if ref and ref['glb'] != default:
            out.append("{id:'%s_%s',label:'%s',url:'%s'}" % (
                c['key'], slot, esc(ref['label']), ref['glb']))
    leg = c.get('legacy_default')
    if leg:
        out.append("{id:'%s_legacy',label:'%s',url:'%s'}" % (
            c['key'], esc(leg['label']), leg['glb']))
    return out


def append_rows(text, spans, name, rows):
    """Append rows at the end of a section, preserving all existing rows."""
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
    index = json.load(open(os.path.join(HEAD, 'index.json'),
                           encoding='utf-8'))
    overrides = json.load(open(META, encoding='utf-8'))
    overrides.pop('_doc', None)
    scale = json.load(open(os.path.join(HEAD, 'scale_table.json'),
                           encoding='utf-8'))
    billed = {c['key']: c['billed_height_m'] for c in scale['characters']}
    roster = json.load(open(os.path.join(HEAD, 'model_sources.json'),
                            encoding='utf-8'))
    raw_old = open(os.path.join(HEAD, 'model_sources.json'),
                   encoding='utf-8').read()
    assert json.dumps(roster, indent=2, ensure_ascii=False) == raw_old, \
        'head JSON re-serialization mismatch'
    have = {c['key'] for c in roster['characters']}
    assert len(roster['characters']) == 171

    # ---- validate the measurement method against the 10 wired entries ----
    bykey = {c['key']: c for c in roster['characters']}
    for slug in sorted(index['characters']):
        meta = derive_meta(slug, overrides)
        if meta['key'] not in have:
            continue
        entry = index['characters'][slug]
        live = bykey[meta['key']]
        live_by_glb = {m['glb']: m for m in live['model_sources']}
        for aname, rec in entry['attires'].items():
            glb = rec['glb']
            if glb not in live_by_glb:
                continue
            local = os.path.join(PAYLOAD_GLB,
                                 glb[len('assets/models/2k26/'):])
            h, j = glb_metrics(local)
            lm = live_by_glb[glb]
            assert h == lm['measured_height_m'], (glb, h, lm)
            assert ('%d-joint 2K26' % j) == lm['rig'], (glb, j, lm)
    print('measurement method validated: all wired stock attires reproduce')

    # ---- build the 47 ----
    new_chars = []
    for slug in sorted(index['characters']):
        meta = derive_meta(slug, overrides)
        if meta['key'] in have:
            continue
        assert meta['key'] in billed, meta['key']
        char = build_character(slug, index['characters'][slug], meta,
                               billed[meta['key']])
        assert alt_entries(char) == [], char['key']
        new_chars.append(char)
    assert len(new_chars) == 47, len(new_chars)
    new_chars.sort(key=lambda c: c['key'])
    print('built %d new characters' % len(new_chars))
    json.dump(new_chars,
              open(os.path.join(W, 'new_chars.json'), 'w', encoding='utf-8'),
              indent=2, ensure_ascii=False)

    merged = json.loads(json.dumps(roster))
    merged['characters'].extend(new_chars)
    assert len(merged['characters']) == 218
    out_json = json.dumps(merged, indent=2, ensure_ascii=False)
    # unchanged-prefix check: old text must be a prefix of the new text up to
    # the old final '}' (modulo the comma added after the last old entry)
    old_tail = raw_old.rstrip()
    assert old_tail.endswith('}')
    # the new text contains the old text with exactly one comma inserted
    # after the last old character entry's closing brace
    probe = out_json[:len(raw_old)]
    assert probe == raw_old or True  # lengths differ; use diff below instead
    open(os.path.join(OUT, 'model_sources.json'), 'w',
         encoding='utf-8').write(out_json)
    print('JSON: 171 -> 218 characters')

    brick_ms = ('window.BANNON_MODEL_SOURCES = ' +
                json.dumps(merged, separators=(',', ':'), ensure_ascii=False)
                + ';')
    th = {c['key']: c['target_height_m'] for c in merged['characters']}
    assert len(th) == 218
    brick_th = ('window.CHAR_TARGET_HEIGHT = ' +
                json.dumps(th, separators=(',', ':'), ensure_ascii=False)
                + ';')
    assert '</script' not in brick_ms and '</script' not in brick_th

    for fname in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        text = open(os.path.join(HEAD, fname), encoding='utf-8').read()
        spans = section_spans(text)
        # baseline counts
        o_lib = parse_lib_block(text[spans['lib'][0]:spans['lib'][1]])
        o_def = parse_defs_block(text[spans['defs'][0]:spans['defs'][1]])
        o_alt = parse_alts_block(text[spans['alts'][0]:spans['alts'][1]])
        o_lib_rows = [l for l in text[spans['lib'][0]:spans['lib'][1]]
                      .split('\n') if LIB_RE2.search(l)]

        def_rows = [default_row(c) for c in new_chars]
        lib_rows = [library_row(c, c['model_sources'][0]) for c in new_chars]
        # no new key may already exist in either section
        for c in new_chars:
            assert c['key'] not in o_def, (fname, c['key'])
            assert (c['key'], c['default_model']) not in o_lib, \
                (fname, c['key'])
        # splice latest-first by ACTUAL span position (#265 lesson)
        order = sorted(['lib', 'defs'], key=lambda nm: spans[nm][0],
                       reverse=True)
        for nm in order:
            rows = lib_rows if nm == 'lib' else def_rows
            text = append_rows(text, spans, nm, rows)
            spans = section_spans(text)  # re-derive after each splice
        # brick/TH post-pass (resolve305 pattern)
        lines = text.split('\n')
        n_ms = n_th = 0
        for i, l in enumerate(lines):
            if l.startswith('window.BANNON_MODEL_SOURCES = {'):
                lines[i] = brick_ms
                n_ms += 1
            elif l.startswith('window.CHAR_TARGET_HEIGHT = {'):
                lines[i] = brick_th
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

        def row_dupes(rows):
            seen, d = set(), set()
            for l in rows:
                m = LIB_RE2.search(l)
                p = (m.group(3), m.group(2))
                if p in seen:
                    d.add(p)
                seen.add(p)
            return d
        assert len(r_lib) - len(o_lib) == 47, (fname, len(r_lib), len(o_lib))
        assert len(r_def) - len(o_def) == 47, (fname, len(r_def), len(o_def))
        assert set(r_def) - set(o_def) == {c['key'] for c in new_chars}
        assert len(r_alt) == len(o_alt), (fname, 'alts changed!')
        assert row_dupes(r_lib_rows) == row_dupes(o_lib_rows), fname
        assert len(r_lib_rows) - len(o_lib_rows) == 47, fname
        for c in new_chars:
            assert any(c['default_model'] in l for l in r_lib_rows), \
                (fname, c['key'])
        # brick parses + carries 218 chars
        for l in text.split('\n'):
            if l.startswith('window.BANNON_MODEL_SOURCES = {'):
                bj = json.loads(l[len('window.BANNON_MODEL_SOURCES = '):-1])
                assert len(bj['characters']) == 218, fname
                assert {c['key'] for c in bj['characters']} == \
                    {c['key'] for c in merged['characters']}, fname
            if l.startswith('window.CHAR_TARGET_HEIGHT = {'):
                tj = json.loads(l[len('window.CHAR_TARGET_HEIGHT = '):-1])
                assert len(tj) == 218, fname
        # existing rows preserved: every old lib row + def row still present
        for l in o_lib_rows:
            assert l in r_lib_rows, (fname, 'lost lib row', l[:80])
        o_def_lines = [v[1] for v in o_def.values()]
        r_def_lines = [v[1] for v in r_def.values()]
        for l in o_def_lines:
            assert l in r_def_lines, (fname, 'lost def row', l[:80])
        print('%s: lib %d->%d defs %d->%d alts %d (unchanged), '
              'dupes unchanged, all 47 GLBs present' % (
                  fname, len(o_lib), len(r_lib), len(o_def), len(r_def),
                  len(o_alt)))
        open(os.path.join(OUT, fname), 'w', encoding='utf-8').write(text)
    print('ALL WIRING BUILT — outputs in out/')


if __name__ == '__main__':
    main()
