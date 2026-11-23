#!/usr/bin/env python3
"""Merge the WAVE-3d mods (direct-download lane 2 follow-ups: The Miz '26 /
Gorgon x6 / Terry Funk / Chris Benoit x20 / Luke Gallows / Farooq / Bradshaw)
into src/data/model_sources.json (the file the engine's model wiring reads).
Run from the repo root after the GLBs land in assets/models/2k26/:

  python3 tools/models/merge_wave3d_models.py [--check]

Then re-run tools/models/gen_model_wiring.py to regenerate the engine bricks.

Adapted from tools/models/merge_wave3c_models.py. Differences (all deliberate):
  * Reads wave3d-index.json + roster-meta-wave3d.json (separate files,
    so this merge never touches the official-2K26, JOEMASHUPS, wave-2,
    wave-3a or wave-3c payloads' inputs). Eight index slugs -> seven roster
    entries: the two Benoit slugs share key CHRIS_BENOIT (the primary pack
    creates the entry, the 2006 pack appends via the merge() path, which
    never demotes the existing default).
  * Default attire is EXPLICIT per character (roster-meta default_attire):
    for book characters the OLDEST version is the default (Mars's rule).
    Gorgon defaults to Mabel (1993-96 = the hunt-list default); Gallows
    defaults to the 2010 SES look (in the 2007-2010 default window);
    Benoit defaults to the primary pack's Default (PLACEHOLDER - 1995-99
    WCW/ECW is the true default); Farooq defaults to APA '99 (PLACEHOLDER
    - 1996-97 Nation is the true default); Bradshaw defaults to Acolytes
    '99 (PLACEHOLDER - 1995-97 Justin 'Hawk' Bradshaw is the true default);
    Miz defaults to the Not Cursed look on THIS branch (the spiky hair is
    unmistakably The Miz; the short-hair '26 look is the second attire).
    Per Mars 2026-11-21 ~07:20/~07:32 the Miz is a NEW
    non-book character (the Saint/Savior's group, name TBD) - the Donny
    Jr. dual is WITHDRAWN, Ric Flair IS Donny Jr. PR #221's Miz '09 is
    being re-wired to the same new character; when the PRs merge, all
    three Miz models land on THE_MIZ and the default is Mars's call.
  * Terry Funk wires under his REAL name (status candidate, canon_name
    null): the books' Mangle is Jack Slade in a mask and Funk is the
    proposed Mangle ATTIRE for Slade - Mars's ruling pending. Until he
    rules, Funk stays his own entry and is NOT merged into Slade.
  * NEVER demotes an existing default: if a later merge appends to these
    entries, the wave-3d models fill FREE attire slots only.
  * Carries canon identity: canon_name (five of seven are book characters
    - Gorgon, Jack Crippler, Big LG, Maroon, The Secretary of Defense;
    The Miz is a new non-book character, Funk is real-name pending a
    ruling), numerology + astrology (null for book characters - the
    manifest has 0,0,0), status canon. When appending to an existing
    entry, canon fields are filled ONLY where the existing entry has them
    null - never overwritten. Status only ever moves toward
    canon/numbered, never away.
  * Canon names that are still PROPOSALS stay null in canon_name; the
    proposal lives in the bio + docs/WAVE3D_CANON.md, never as canon.
    (Wave 3d has no proposals - Funk is a real-name entry, not a proposal.)

MODEL-QUALITY HIERARCHY (Mars's standing rule): newest first for new-canon
characters, oldest first for book characters. Never replace: this script only
ADDS model_sources entries and only moves a previous default into
legacy_default (never deletes). Idempotent: re-running changes nothing.
"""
import json
import os
import re
import struct
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
INDEX = os.path.join(ROOT, 'assets', 'models', '2k26', 'wave3d-index.json')
META = os.path.join(ROOT, 'assets', 'models', '2k26', 'roster-meta-wave3d.json')
ROSTER = os.path.join(ROOT, 'src', 'data', 'model_sources.json')

GAME = 'WWE 2K26 (community mod)'
GAME_BY_SOURCE = {
    'breezus-2k26-pwm-free': 'WWE 2K26 (Breezus mod)',
    'breezus-2k25-pwm-free': 'WWE 2K25 (Breezus mod)',
    'tkn57-2k23-pwm-free': 'WWE 2K23 (tkn57 mod)',
    'themayorofawsometown-2k23-pwm-free': 'WWE 2K23 (Themayorofawsometown mod)',
    'alclegacy-2k25-pwm-free': 'WWE 2K25 (AlcLegacy mod)',
}
RIG_BY_SOURCE = {
    'breezus-2k25-pwm-free': '2K25',
    'tkn57-2k23-pwm-free': '2K23',
    'themayorofawsometown-2k23-pwm-free': '2K23',
    'alclegacy-2k25-pwm-free': '2K25',
}


def game_for(rec):
    """Game label for one attire, from its index sources list."""
    for s in rec.get('sources', []):
        if s in GAME_BY_SOURCE:
            return GAME_BY_SOURCE[s]
    return GAME


def rig_for(rec, joints):
    """Rig label for one attire ('NNN-joint 2K26' / 'NNN-joint 2K24')."""
    if not joints:
        return None
    era = '2K26'
    for s in rec.get('sources', []):
        if s in RIG_BY_SOURCE:
            era = RIG_BY_SOURCE[s]
            break
    return '%d-joint %s' % (joints, era)
STATUS_RANK = {'canon': 0, 'candidate': 1, 'numbered': 2}

# Fallback-only procedural body, used ONLY if the GLB fails to load.
PROC_BODY = {
    'powerhouse': {'musc': 0.9, 'fat': 0.2},
    'brawler': {'musc': 0.85, 'fat': 0.18},
    'striker': {'musc': 0.75, 'fat': 0.12},
    'technician': {'musc': 0.8, 'fat': 0.12},
    'highFlyer': {'musc': 0.7, 'fat': 0.1},
    'freeAgent': {'musc': 0.7, 'fat': 0.15},
}
# Status upgrades allowed when appending to an existing entry: only toward
# canon/numbered, never away. candidate -> canon/numbered is an upgrade;
# canon -> numbered and numbered -> canon are lateral (not applied).
STATUS_UPGRADE = {('candidate', 'canon'), ('candidate', 'numbered')}


def humanize(slug):
    s = slug.replace('_', ' ')
    return ' '.join(w.capitalize() if not w.isdigit() else w for w in s.split())


def glb_metrics(path):
    """(height_m, joint_count) from a GLB file, read from its JSON chunk."""
    with open(path, 'rb') as f:
        header = f.read(12)
        magic, _ver, _total = struct.unpack('<III', header)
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


def derive_meta(slug, overrides):
    """Identity for a slug: overrides win, the rest is derived from the slug."""
    ov = overrides.get(slug, {})
    name = ov.get('name') or humanize(slug)
    key = ov.get('key') or re.sub(r'[^A-Z0-9]+', '_', name.upper()).strip('_')
    return {
        'key': key,
        'name': name,
        'label': ov.get('label') or 'WWE Superstar',
        'faction': ov.get('faction') or 'WWE 2K26',
        'bio': ov.get('bio') or (
            'PROPOSAL — not canon until Mars approves. %s, as they appear in '
            'WWE 2K26 — community free mod.' % name),
        'archetype': ov.get('archetype') or 'freeAgent',
        'canon_name': ov.get('canon_name'),
        'numerology': ov.get('numerology'),
        'astrology': ov.get('astrology'),
        'status': ov.get('status') or 'candidate',
        'default_attire': ov.get('default_attire'),
    }


def repo_glb(index_glb):
    if index_glb.startswith('assets/models/2k26/'):
        return index_glb
    return 'assets/models/2k26/' + index_glb


ACRONYMS = {'Nxt': 'NXT', 'Wm42': 'WM42', 'Wm41': 'WM41', 'Snme': 'SNME',
            'Rko': 'RKO', 'Nwo': 'nWo', 'Pwg': 'PWG'}


def attire_label(attire_name):
    if attire_name == 'default':
        return 'Default'
    label = humanize(attire_name)
    for plain, abbr in ACRONYMS.items():
        label = label.replace(plain, abbr)
    return label


def order_attires(attires, default_attire, order=None):
    """Explicit default first, then alphabetical. The default is Mars's call
    per character (oldest for book characters, newest for new canon).
    An explicit `order` list (from roster-meta) overrides the alphabetical
    tail — used when a character has more attires than the 4 slots, so the
    ring attires slot before the street/entrance ones."""
    if order:
        rank_map = {name: i for i, name in enumerate(order)}
        def rank(name):
            return (0 if name == default_attire else 1,
                    rank_map.get(name, len(rank_map)), name)
        return sorted(attires, key=rank)
    def rank(name):
        return (0 if name == default_attire else 1, name)
    return sorted(attires, key=rank)


def build_character(slug, entry, meta, log):
    attires = order_attires(list(entry['attires']), meta['default_attire'],
                            meta.get('attire_order'))
    default_name = attires[0]
    sources = []
    heights = {}
    for name in attires:
        rec = entry['attires'][name]
        glb = repo_glb(rec['glb'])
        full = os.path.join(ROOT, glb)
        if not os.path.exists(full):
            log.append('  SKIP %s/%s: %s not on disk' % (slug, name, glb))
            continue
        height, joints = glb_metrics(full)
        heights[name] = height
        rig = rig_for(rec, joints)
        sources.append({
            'attire': attire_label(name),
            'game': game_for(rec),
            'glb': glb,
            'measured_height_m': height,
            'rig': rig,
            'rigged': bool(joints),
            'scale': 1.0,
            'status': 'rigged' if joints else 'static-needs-rig',
        })
    if not sources:
        log.append('  SKIP %s: no GLBs on disk' % slug)
        return None
    if default_name not in heights:
        default_name = next(n for n in attires if n in heights)
    default_glb = repo_glb(entry['attires'][default_name]['glb'])
    target = heights[default_name]
    for s in sources:
        s['scale'] = round(target / s['measured_height_m'], 3) if s['measured_height_m'] else 1.0
    slots = {}
    slot_names = ['ring1', 'entrance1', 'ring2', 'entrance2']
    slottable = [n for n in attires if n in heights]
    for slot, name in zip(slot_names, slottable):
        slots[slot] = {'glb': repo_glb(entry['attires'][name]['glb']),
                       'label': attire_label(name)}
    char = {
        'archetype': meta['archetype'],
        'astrology': meta['astrology'],
        'attires': slots,
        'bio': meta['bio'],
        'canon_name': meta['canon_name'],
        'default_model': default_glb,
        'faction': meta['faction'],
        'key': meta['key'],
        'label': meta['label'],
        'legacy_default': None,
        'model_sources': sources,
        'name': meta['name'],
        'numerology': meta['numerology'],
        'parts': [],
        'proc': {
            'accent': 16099611,
            'attire': 'TRUNKS',
            'body': PROC_BODY.get(meta['archetype'], PROC_BODY['freeAgent']),
            'col': 2236962,
            'hair': 'SHORT',
            'skin': 9260820,
        },
        'status': meta['status'],
        'target_height_m': target,
        'target_height_source': 'measured from the wave-3d GLB itself (bind pose)',
    }
    return char


def merge(roster, new_char, log):
    """Add a character or append wave-2 models to an existing one. Never
    deletes, never demotes an existing default."""
    key = new_char['key']
    existing = next((c for c in roster['characters'] if c['key'] == key), None)
    if existing is None:
        roster['characters'].append(new_char)
        log.append('  + %s (new, %d models, default %s)'
                   % (key, len(new_char['model_sources']), new_char['default_model']))
        return
    have = {m['glb'] for m in existing.get('model_sources', [])}
    added = 0
    for m in new_char['model_sources']:
        if m['glb'] not in have:
            existing.setdefault('model_sources', []).append(m)
            added += 1
    # Wave-3d models fill FREE attire slots only — the existing default
    # (official 2K26 model) is never demoted.
    slots = existing.setdefault('attires', {})
    for slot in ('ring1', 'entrance1', 'ring2', 'entrance2'):
        if slot in slots:
            continue
        for name, ref in new_char['attires'].items():
            if ref['glb'] not in {r['glb'] for r in slots.values()}:
                slots[slot] = ref
                break
    # Fill canon identity only where the existing entry has none.
    filled = []
    for field in ('canon_name', 'numerology', 'astrology'):
        if existing.get(field) is None and new_char.get(field) is not None:
            existing[field] = new_char[field]
            filled.append(field)
    old_status, new_status = existing.get('status'), new_char.get('status')
    if (old_status, new_status) in STATUS_UPGRADE:
        existing['status'] = new_status
        filled.append('status->%s' % new_status)
    log.append('  ~ %s: +%d models (default unchanged)%s'
               % (key, added, '; filled ' + ','.join(filled) if filled else ''))


def main():
    check = '--check' in sys.argv
    index = json.load(open(INDEX, encoding='utf-8'))
    overrides = json.load(open(META, encoding='utf-8'))
    overrides.pop('_doc', None)
    roster = json.load(open(ROSTER, encoding='utf-8'))
    log = []
    n_new = n_models = 0
    for slug in sorted(index['characters']):
        entry = index['characters'][slug]
        meta = derive_meta(slug, overrides)
        before = len(roster['characters'])
        char = build_character(slug, entry, meta, log)
        if char is None:
            continue
        merge(roster, char, log)
        n_new += len(roster['characters']) - before
        n_models += len(char['model_sources'])
    roster['characters'].sort(key=lambda c: (STATUS_RANK.get(c.get('status'), 9), c['key']))
    print('WAVE-3d mods (Miz 26 / Gorgon / Funk / Benoit / Gallows / Farooq / Bradshaw): %d slugs, %d model entries'
          % (len(index['characters']), n_models))
    print('new roster entries: %d' % n_new)
    for line in log:
        print(line)
    if check:
        print('--check: wrote nothing')
        return
    with open(ROSTER, 'w', encoding='utf-8') as f:
        json.dump(roster, f, indent=2, sort_keys=True, ensure_ascii=False)
        f.write('\n')
    print('WROTE %s' % ROSTER)


if __name__ == '__main__':
    main()
