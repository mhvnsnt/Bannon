#!/usr/bin/env python3
"""Merge the WAVE-3I mods (NXT / early-career hunt — 8 new characters,
30 character GLBs + The Fiend's mallet prop) into
src/data/model_sources.json (the file the engine's model wiring reads).
Run from the repo root after the GLBs land in assets/models/2k26/ and
assets/models/2k19/:

  python3 tools/models/merge_wave3i_models.py [--check]

Then re-run tools/models/gen_model_wiring.py to regenerate the engine bricks.

Adapted from tools/models/merge_wave3b_models.py. Differences (all deliberate):
  * Reads wave3i-index.json + roster-meta-wave3i.json. The index nests
    characters under a "characters" key; the YOBJ attires (Brodie Lee x4,
    Skip Sheffield 90902/90904) live under assets/models/2k19/.
  * META_BY_SLUG: the index slug is "fiend" but the roster-meta key is
    "the_fiend" (the character key is THE_FIEND).
  * finn_balor + big_e are NOT in roster-meta-wave3i.json: they are
    EXISTING characters (FINN_BALOR / BIG_E) gaining ONE alt attire each
    (Demon '20 / NXT 2012). The merge appends their model_sources entry
    and fills a free attire slot; their defaults are UNCHANGED (no
    promote flag — the wave-3i attires are non-default alts).
  * NO slot-normalize pass: wave 3b normalized so promoted defaults land
    in ring1, but wave 3i promotes nothing — existing characters keep
    their slot order and the new alt fills the first free slot.
  * Game/era labels are derived per attire from the source file path
    (by_<modder>_2K<yy>), because one modder's files span games
    (Breezus: 2K22/2K24/2K25/2K26). Falls back to the per-source map.
  * The Fiend's mallet is a PROP, not an attire: it rides as a GLB in
    assets/models/2k26/fiend/ (the wave-3c Cena towel precedent) and is
    NOT a model_sources entry — the THE_FIEND bio mentions it.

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
INDEX = os.path.join(ROOT, 'assets', 'models', '2k26', 'wave3i-index.json')
META = os.path.join(ROOT, 'assets', 'models', '2k26', 'roster-meta-wave3i.json')
ROSTER = os.path.join(ROOT, 'src', 'data', 'model_sources.json')

GAME = 'WWE 2K26 (community mod)'
GAME_BY_SOURCE = {
    'mjey-pwm-free': 'WWE 2K26 (MJey mod)',
    'joemashups-pwm-free': 'WWE 2K23 (JOEMASHUPS mod)',
    'breezus-pwm-free': 'WWE 2K26 (Breezus mod)',
    'jj2001-pwm-free': 'WWE 2K25 (JJ2001 mod)',
    'bladez-pwm-free': 'WWE 2K24 (Bladez mod)',
    'zeepybee-pwm-free': 'WWE 2K22 (zeepybee mod)',
    'gg-pwm-free': 'WWE 2K24 (gg mod)',
    'brad-pwm-free': 'WWE 2K24 (brad mod)',
    'neoarmstrong-pwm-free': 'WWE 2K26 (NeoArmstrong mod)',
    'joemashups-2k19': 'WWE 2K19 (JOEMASHUPS mod)',
    'grix-2k19': 'WWE 2K19 (Grix mod)',
    'breezus-2k19': 'WWE 2K19 (Breezus mod)',
}
RIG_BY_SOURCE = {
    'joemashups-pwm-free': '2K23',
    'jj2001-pwm-free': '2K25',
    'bladez-pwm-free': '2K24',
    'zeepybee-pwm-free': '2K22',
    'gg-pwm-free': '2K24',
    'brad-pwm-free': '2K24',
    'joemashups-2k19': '2K19',
    'grix-2k19': '2K19',
    'breezus-2k19': '2K19',
}
# Index slug -> roster-meta key (they differ for The Fiend).
META_BY_SLUG = {'fiend': 'the_fiend'}

# by_<modder>_2K<yy> in the source file path, e.g.
# BRAY_WYATT_13_by_Breezus_2K24/... or BRODIE_LEE_by_JOEMASHUPS_2K19/...
VERSION_RE = re.compile(r'by_([A-Za-z0-9]+)_2K(\d\d)')


def game_for(rec):
    """Game label for one attire, from its source file path first
    (per-attire accurate), falling back to the per-source map."""
    for f in rec.get('files', []):
        m = VERSION_RE.search(f)
        if m:
            return 'WWE 2K%s (%s mod)' % (m.group(2), m.group(1))
    for s in rec.get('sources', []):
        if s in GAME_BY_SOURCE:
            return GAME_BY_SOURCE[s]
    return GAME


def rig_for(rec, joints):
    """Rig label for one attire ('NNN-joint 2K26' / 'NNN-joint 2K19')."""
    if not joints:
        return None
    era = '2K26'
    for f in rec.get('files', []):
        m = VERSION_RE.search(f)
        if m:
            era = '2K%s' % m.group(2)
            break
    else:
        for s in rec.get('sources', []):
            if s in RIG_BY_SOURCE:
                era = RIG_BY_SOURCE[s]
                break
    return '%d-joint %s' % (joints, era)


STATUS_RANK = {'canon': 0, 'candidate': 1, 'numbered': 2}
SLOT_NAMES = ['ring1', 'entrance1', 'ring2', 'entrance2']

PROC_BODY = {
    'powerhouse': {'musc': 0.9, 'fat': 0.2},
    'brawler': {'musc': 0.85, 'fat': 0.18},
    'striker': {'musc': 0.75, 'fat': 0.12},
    'technician': {'musc': 0.8, 'fat': 0.12},
    'highFlyer': {'musc': 0.7, 'fat': 0.1},
    'freeAgent': {'musc': 0.7, 'fat': 0.15},
}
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
    ov = overrides.get(META_BY_SLUG.get(slug, slug), {})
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
        'attire_order': ov.get('attire_order'),
        'promote_default': bool(ov.get('promote_default')),
    }


def repo_glb(index_glb):
    # Any assets/models/ path passes through (2k26 AND 2k19); a bare
    # filename still defaults to the 2k26 dir (wave-2 behaviour).
    if index_glb.startswith('assets/models/'):
        return index_glb
    return 'assets/models/2k26/' + index_glb


ACRONYMS = {'Nxt': 'NXT', 'Wm42': 'WM42', 'Wm41': 'WM41', 'Snme': 'SNME',
            'Rko': 'RKO', 'Nwo': 'nWo', 'Pwg': 'PWG', 'Wm': 'WM',
            'Kotr': 'KOTR', 'Ffh': 'FFH', 'Mgs': 'MGS', 'Tna18': 'TNA 18'}


def attire_label(attire_name):
    if attire_name == 'default':
        return 'Default'
    label = humanize(attire_name)
    for plain, abbr in ACRONYMS.items():
        label = label.replace(plain, abbr)
    return label


def order_attires(attires, default_attire, order=None):
    """Explicit default first, then the roster-meta order list (used when a
    character has more attires than the 4 slots, so the ring attires slot
    before the rest), then alphabetical."""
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
            'attire': rec.get('label') or attire_label(name),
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
    slottable = [n for n in attires if n in heights]
    for slot, name in zip(SLOT_NAMES, slottable):
        slots[slot] = {'glb': repo_glb(entry['attires'][name]['glb']),
                       'label': entry['attires'][name].get('label')
                       or attire_label(name)}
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
        'target_height_source': 'measured from the wave-3i GLB itself (bind pose)',
    }
    return char


def _rescale_against(existing, entries):
    """Recompute appended entries' scales against the existing entry's
    target height (build_character scaled them against the wave-3i
    default's own height, which is wrong for appends)."""
    target = existing.get('target_height_m')
    if not target:
        return
    for m in entries:
        if m.get('measured_height_m'):
            m['scale'] = round(target / m['measured_height_m'], 3)


def merge(roster, new_char, promote, log):
    """Add a character or append wave-3i models to an existing one. Never
    deletes; never demotes an existing default (wave 3i promotes nothing).
    Wave-3i models fill FREE attire slots only — existing slot order is
    preserved."""
    key = new_char['key']
    existing = next((c for c in roster['characters'] if c['key'] == key), None)
    if existing is None:
        roster['characters'].append(new_char)
        log.append('  + %s (new, %d models, default %s)'
                   % (key, len(new_char['model_sources']), new_char['default_model']))
        return
    have = {m['glb'] for m in existing.get('model_sources', [])}
    added = []
    for m in new_char['model_sources']:
        if m['glb'] not in have:
            existing.setdefault('model_sources', []).append(m)
            added.append(m)
    _rescale_against(existing, added)
    slots = existing.setdefault('attires', {})
    for slot in SLOT_NAMES:
        if slot in slots:
            continue
        for name, ref in new_char['attires'].items():
            if ref['glb'] not in {r['glb'] for r in slots.values()}:
                slots[slot] = ref
                break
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
               % (key, len(added),
                  '; filled ' + ','.join(filled) if filled else ''))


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
        merge(roster, char, meta['promote_default'], log)
        n_new += len(roster['characters']) - before
        n_models += len(char['model_sources'])
    # NO re-sort: the roster keeps its loaded order and new characters
    # append at the end (in slug order). Preserving order keeps the diff
    # reviewable and re-runs byte-stable.
    print('WAVE-3I mods (NXT / early-career): %d characters, %d model entries'
          % (len(index['characters']), n_models))
    print('new roster entries: %d' % n_new)
    for line in log:
        print(line)
    if check:
        print('--check: wrote nothing')
        return
    with open(ROSTER, 'w', encoding='utf-8') as f:
        # No sort_keys: key order is the loaded order (plus new keys
        # appended), matching how the file was last written. No trailing
        # newline: the base file has none.
        json.dump(roster, f, indent=2, ensure_ascii=False)
    print('WROTE %s' % ROSTER)


if __name__ == '__main__':
    main()
