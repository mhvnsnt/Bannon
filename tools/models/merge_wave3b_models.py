#!/usr/bin/env python3
"""Merge the WAVE-3B mods (Hunt B/D remainder — 10 mods, 18 GLBs) into
src/data/model_sources.json (the file the engine's model wiring reads).
Run from the repo root after the GLBs land in assets/models/2k26/ and
assets/models/2k19/:

  python3 tools/models/merge_wave3b_models.py [--check]

Then re-run tools/models/gen_model_wiring.py to regenerate the engine bricks.

Adapted from tools/models/merge_wave2_models.py. Differences (all deliberate):
  * Reads wave3b-index.json + roster-meta-wave3b.json. The index nests
    characters under a "characters" key; the Ospreay entry is the only
    2K19 one (its GLBs live under assets/models/2k19/osprey/).
  * repo_glb() accepts ANY assets/models/ path (the wave-2 version only
    accepted assets/models/2k26/ and would have mangled a 2k19 path into
    assets/models/2k26/assets/models/2k19/...).
  * GAME_BY_SOURCE / RIG_BY_SOURCE cover all ten wave-3b sources
    (2K26/2K25/2K24/2K23/2K22/2K19).
  * PROMOTE (roster-meta promote_default): for KIKO_TANAKA the new
    community mod becomes the DEFAULT, because the existing default is
    generic (Tripo) and Mars's quality hierarchy puts a community mod of
    the actual character above a generic. The old default moves to
    legacy_default (only if that slot is empty) and to a later attire
    slot; nothing is deleted. SAFETY: promotion REFUSES if the current
    default's game looks like an official 2K26 model (the wave-2
    never-demote rule stands for official defaults) — it then falls back
    to a plain append. NOTE (2026-11-21): TITAN was promoted the same way
    in the original wave-3b merge (Abyss over AshLanev2); Mars overruled
    it the same day — Abyss + Great Khali are standalone characters, not
    Titan attires (Titan split; see roster-meta-wave3b.json).
  * SLOT-NORMALIZE (second pass): after all merges, every touched
    character's attire slots are re-derived as wave-3b models first (in
    the order this merge added them), then pre-existing models in their
    original slot order. E.g. KIKO reads Muta / attire02 / attire01.
    (The original example cited TITAN reading Abyss / Khali / attire01 /
    attire02 — superseded by the 2026-11-21 Titan split: Abyss + Khali
    are standalone characters.) model_sources is reordered the same way
    so the library list matches the slots.
  * Scales for models appended to an EXISTING character are recomputed
    against that character's target_height_m (the wave-2 builder scales
    against the new default's own height, which is right for new
    characters but wrong for appends).
  * derive_meta() passes attire_order + promote_default through (the
    wave-2 version dropped attire_order — dead code there).
  * OSPREAY / The Aerialist SPLIT NOTE (Mars 2026-11-21 ~19:00 — this
    SUPERSEDES the old RICOCHET merge-order note): Ospreay IS The
    Aerialist and is keyed OSPREAY (roster-meta key, not RICOCHET);
    Ricochet is his own character (canon name TBD — Mars's call)
    whose PWG model stays under RICOCHET on web-upgrade (PR #215).
    PR #259 merged the fold first (Ospreay's models appended onto
    RICOCHET as free-slot attires); the canon-splits retarget split
    them out to OSPREAY the same day — do NOT append Ospreay's
    models onto RICOCHET.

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
INDEX = os.path.join(ROOT, 'assets', 'models', '2k26', 'wave3b-index.json')
META = os.path.join(ROOT, 'assets', 'models', '2k26', 'roster-meta-wave3b.json')
ROSTER = os.path.join(ROOT, 'src', 'data', 'model_sources.json')

GAME = 'WWE 2K26 (community mod)'
GAME_BY_SOURCE = {
    'jeb-pwm-free': 'WWE 2K26 (Jeb mod)',
    'breezus-pwm-free': 'WWE 2K26 (Breezus mod)',
    'j_m_s-pwm-free': 'WWE 2K25 (j_m_s mod)',
    'divadash-pwm-free': 'WWE 2K26 (DivaDash mod)',
    'thirteen-pwm-free': 'WWE 2K26 (thirteen mod)',
    'thagreatmuta-pwm-free': 'WWE 2K25 (ThaGreatMuta mod)',
    'jj2001-pwm-free': 'WWE 2K23 (JJ2001 mod)',
    'felipevaldebbnn-pwm-free': 'WWE 2K24 (felipevaldebbnn mod)',
    'tkn57-pwm-free': 'WWE 2K22 (tkn57 mod)',
    'jebuscrisps-pwm-free': 'WWE 2K25 (Jebuscrisps mod)',
    'fkr-pwm-free': 'WWE 2K19 (FKR mod)',
}
RIG_BY_SOURCE = {
    'j_m_s-pwm-free': '2K25',
    'thagreatmuta-pwm-free': '2K25',
    'jebuscrisps-pwm-free': '2K25',
    'jj2001-pwm-free': '2K23',
    'felipevaldebbnn-pwm-free': '2K24',
    'tkn57-pwm-free': '2K22',
    'fkr-pwm-free': '2K19',
}


def game_for(rec):
    """Game label for one attire, from its index sources list."""
    for s in rec.get('sources', []):
        if s in GAME_BY_SOURCE:
            return GAME_BY_SOURCE[s]
    return GAME


def rig_for(rec, joints):
    """Rig label for one attire ('NNN-joint 2K26' / 'NNN-joint 2K19')."""
    if not joints:
        return None
    era = '2K26'
    for s in rec.get('sources', []):
        if s in RIG_BY_SOURCE:
            era = RIG_BY_SOURCE[s]
            break
    return '%d-joint %s' % (joints, era)


STATUS_RANK = {'canon': 0, 'candidate': 1, 'numbered': 2}
SLOT_NAMES = ['ring1', 'entrance1', 'ring2', 'entrance2']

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
            'Kotr': 'KOTR'}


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
            # Explicit index label wins (e.g. ABYSS's 'default' attire
            # is labeled 'Abyss' from the index, not 'Default').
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
        'target_height_source': 'measured from the wave-3b GLB itself (bind pose)',
    }
    return char


def _rescale_against(existing, entries):
    """Recompute appended entries' scales against the existing entry's
    target height (build_character scaled them against the wave-3b
    default's own height, which is wrong for appends)."""
    target = existing.get('target_height_m')
    if not target:
        return
    for m in entries:
        if m.get('measured_height_m'):
            m['scale'] = round(target / m['measured_height_m'], 3)


def _promote(existing, new_char, log):
    """Make the wave-3b default the character's default. Only called when
    the roster-meta sets promote_default. Refuses (returns False) if the
    current default looks like an official 2K26 model — the never-demote
    rule stands for those."""
    old_default = existing.get('default_model')
    new_default = new_char['default_model']
    if old_default == new_default:
        return True  # already promoted (idempotent re-run)
    old_src = next((m for m in existing.get('model_sources', [])
                    if m.get('glb') == old_default), None)
    if old_src and (old_src.get('game') or '').startswith('WWE 2K26'):
        log.append('  ! %s: promotion REFUSED — current default is an '
                   'official 2K26 model (%s); appending instead'
                   % (existing['key'], old_src.get('game')))
        return False
    if existing.get('legacy_default') is None and old_default:
        old_label = None
        for ref in existing.get('attires', {}).values():
            if ref.get('glb') == old_default:
                old_label = ref.get('label')
                break
        if old_label is None and old_src:
            old_label = old_src.get('attire')
        existing['legacy_default'] = {'glb': old_default,
                                      'label': old_label or 'Legacy'}
    existing['default_model'] = new_default
    log.append('  ^ %s: promoted %s to default (was %s)'
               % (existing['key'], new_default, old_default))
    return True


def merge(roster, new_char, promote, log, touched):
    """Add a character or append wave-3b models to an existing one. Never
    deletes; never demotes an existing default UNLESS promote is set (and
    the safety check in _promote passes)."""
    key = new_char['key']
    existing = next((c for c in roster['characters'] if c['key'] == key), None)
    if existing is None:
        roster['characters'].append(new_char)
        touched[key] = [m['glb'] for m in new_char['model_sources']]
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
    touched.setdefault(key, []).extend(m['glb'] for m in added)
    if promote:
        _promote(existing, new_char, log)
    # Wave-3b models fill FREE attire slots only (the slot-normalize pass
    # re-derives the full slot order afterwards, so this is just a
    # first-cut placement for characters the normalize pass never touches).
    slots = existing.setdefault('attires', {})
    for slot in SLOT_NAMES:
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
    log.append('  ~ %s: +%d models (default %s)%s'
               % (key, len(added),
                  new_char['default_model'] if promote else 'unchanged',
                  '; filled ' + ','.join(filled) if filled else ''))


def normalize_slots(roster, touched, pre_attires, new_refs, log):
    """Second pass: for every character this merge touched, re-derive the
    attire slots as wave-3b models first (in the order this merge added
    them), then pre-existing models in their original slot order; reorder
    model_sources the same way. New characters are unaffected (their order
    is already the index order). Idempotent: re-running derives the same
    order."""
    for key, added_glbs in touched.items():
        char = next((c for c in roster['characters'] if c['key'] == key), None)
        if char is None:
            continue
        # Wave-3b refs first, in added order (skip any glb that has no
        # ref — e.g. a 5th attire past the 4-slot cap has no slot ref).
        ordered = []
        seen = set()
        for glb in added_glbs:
            ref = new_refs.get(glb)
            if ref is not None and glb not in seen:
                ordered.append({'glb': glb, 'label': ref['label']})
                seen.add(glb)
        # Pre-existing refs in original slot order.
        for slot in SLOT_NAMES:
            ref = pre_attires.get(key, {}).get(slot)
            if ref is not None and ref['glb'] not in seen:
                ordered.append({'glb': ref['glb'], 'label': ref['label']})
                seen.add(ref['glb'])
        # Any other current slot refs not covered above (defensive).
        for slot in SLOT_NAMES:
            ref = char.get('attires', {}).get(slot)
            if ref is not None and ref['glb'] not in seen:
                ordered.append({'glb': ref['glb'], 'label': ref['label']})
                seen.add(ref['glb'])
        char['attires'] = {slot: ref for slot, ref in
                           zip(SLOT_NAMES, ordered[:4])}
        # Reorder model_sources to match: wave-3b entries first (added
        # order), then the rest in original order.
        rank = {glb: i for i, glb in enumerate(added_glbs)}
        char['model_sources'] = sorted(
            char.get('model_sources', []),
            key=lambda m: (0, rank[m['glb']]) if m['glb'] in rank
            else (1, 0))
        log.append('  = %s slots: %s'
                   % (key, ' / '.join('%s=%s' % (s, r['glb'].split('/')[-1])
                                      for s, r in char['attires'].items())))


def main():
    check = '--check' in sys.argv
    index = json.load(open(INDEX, encoding='utf-8'))
    overrides = json.load(open(META, encoding='utf-8'))
    overrides.pop('_doc', None)
    roster = json.load(open(ROSTER, encoding='utf-8'))
    log = []
    n_new = n_models = 0
    # Snapshot pre-existing attire orders BEFORE any merge mutates them.
    pre_attires = {}
    for c in roster['characters']:
        pre_attires[c['key']] = {s: dict(r) for s, r in
                                 c.get('attires', {}).items()}
    touched = {}
    new_refs = {}
    for slug in sorted(index['characters']):
        entry = index['characters'][slug]
        meta = derive_meta(slug, overrides)
        before = len(roster['characters'])
        char = build_character(slug, entry, meta, log)
        if char is None:
            continue
        for ref in char['attires'].values():
            new_refs[ref['glb']] = ref
        merge(roster, char, meta['promote_default'], log, touched)
        n_new += len(roster['characters']) - before
        n_models += len(char['model_sources'])
    normalize_slots(roster, touched, pre_attires, new_refs, log)
    # NO re-sort: the roster keeps its loaded order and new characters
    # append at the end (in slug order). The wave-2 script sorted by
    # (status, key) + sort_keys=True, which reflowed the whole file
    # (~2600 lines) and buried the real changes; preserving order keeps
    # the diff reviewable and re-runs byte-stable.
    print('WAVE-3B mods (Hunt B/D remainder): %d characters, %d model entries'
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
