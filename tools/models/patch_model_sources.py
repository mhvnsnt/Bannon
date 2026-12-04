#!/usr/bin/env python3
"""Add the 9 original-cast characters to src/data/model_sources.json.

Coverage lane (web-upgrade-coverage): BANNON, VIPER, KAGE, BRUTUS, ZEPHYR,
MORTUS, GOLEM, RONIN, ATLAS_VANCE. TITAN + CAIN_ELIAS are already covered by
the models lane; this also adds TITAN's three legacy GLBs as back-of-line
attires. Bios/labels/factions/archetypes are verbatim from the engine
(CHAR_META in BANNON_v150.html; _addChar in index.html for ATLAS_VANCE, per
the models lane's CAIN_ELIAS precedent). canon_name stays null until Mars
approves a name. Status 'original' (new — see model_sources.ts).

Heights for the six built models are measured from the built GLBs at patch
time (probe logic: max Y span of POSITION accessors, same as /tmp/probe_glb.py).
Legacy heights were probed 2026-11-19 from assets/models/ (see handoff).

Successor-lane corrections (2026-11-19, verified against the repo + GitHub):
  * ATLAS_VANCE is BUILT, not MAIME: MAIME is Bannon's alter-ego (Book 3:
    "the voice of self-suppression, doubt, and monstrous aggression ... within
    Bannon"; engine MODEL_LIBRARY rows charKey:'MAIME'), not Atlas Vance.
    No ATLAS_VANCE GLB exists in Bannon, in western-heart's roster (98 dirs,
    no bf-atlas*), or anywhere else in the workspace.
  * VIPER's 'western-heart' attire (assets/characters/viper/viper_attire02.glb)
    does not exist in Bannon HEAD and western-heart's bf-viper has only
    attire1 — dropped, so the wiring never points at a missing file.

Usage: python3 patch_model_sources.py <repo-root> [--dry-run]
"""
import json, struct, sys, os

ROOT = sys.argv[1]
DRY = '--dry-run' in sys.argv
JSON_PATH = os.path.join(ROOT, 'src/data/model_sources.json')
BUILT_DIR = os.path.join(ROOT, 'assets/models')

# (key, name, label, bio, faction, archetype, engine_canon, target, target_source)
META = {
    'BANNON': ('Bannon', 'The Broken Architect',
               'Marquis Whitacre\u2019s defense mechanism made flesh \u2014 the free agent who adapts across every plane.',
               'Independent Variable', 'freeAgent', True, 1.88, 'measured BANNON_rigged.glb'),
    'VIPER': ('Viper', 'Southpaw \u00b7 Ice',
              'A long, cold counter-striker who freezes the tempo and picks you apart from range.',
              'Agents of Chaos', 'technician', False, 1.80, 'measured VIPER.glb (1.799)'),
    'KAGE': ('Kage', 'Karate \u00b7 Shadow',
             'A karate phantom \u2014 blitzing entries, head kicks out of the dark.',
             'Agents of Temptation', 'highFlyer', False, 1.88, 'ROSTER_SPEC heightScale 1.00 x 1.88, proposal'),
    'BRUTUS': ('Brutus', 'Brawler \u00b7 Iron',
               'Heavy iron hands; walks through fire to land the one that ends it.',
               'Corporate Structure', 'brawler', False, 1.88, 'measured BRUTUS_repaired.glb (1.878)'),
    'ZEPHYR': ('Zephyr', 'Capoeira \u00b7 Wind',
               'The ginga never settles \u2014 a windstorm of inverted kicks and feints.',
               'Agents of Chaos', 'highFlyer', False, 1.80, 'ROSTER_SPEC heightScale 0.96 x 1.88, proposal'),
    'MORTUS': ('Mortus', 'Grappler \u00b7 Bone',
               'A bone-collector grappler who turns the mat into a morgue.',
               'Agents of Temptation', 'powerhouse', False, 1.97, 'ROSTER_SPEC heightScale 1.05 x 1.88, proposal'),
    'GOLEM': ('Golem', 'The Clay Colossus',
              'A construct of stone and clay \u2014 the biggest frame in the building, unmoved and unmaking.',
              'Independent Variable', 'powerhouse', False, 2.22, 'ROSTER_SPEC heightScale 1.18 x 1.88, proposal'),
    'RONIN': ('Ronin', 'Wanderer \u00b7 Steel',
              'A masterless technician selling his blade match to match \u2014 clean, surgical, gone.',
              'Independent Variable', 'technician', False, 1.88, 'ROSTER_SPEC heightScale 1.00 x 1.88, proposal'),
    'ATLAS_VANCE': ('Atlas Vance', 'The Anchor',
                    'Moral structure \u2014 integrity that withstands structural attack. Counter-wrestling, submissions.',
                    'Alliance', 'technician', True, 1.88, 'proposal: 1.00 x 1.88 (ATLAS_VANCE not in ROSTER_SPEC)'),
}

# model sources: (game, glb, attire, rig, rigged, measured_height_m, status)
SOURCES = {
    'BANNON': [
        ('Bannon', 'assets/models/BANNON_rigged.glb', 'Rigged (UniRig)', '58-joint Mixamo-style', True, 1.88, 'rigged'),
        ('Bannon', 'assets/models/BANNON_repaired.glb', 'Repaired rig', '58-joint Mixamo-style', True, 1.88, 'rigged'),
        ('Bannon', 'assets/models/BANNON_muscular_skinned.glb', 'Muscular skinned', '58-joint Mixamo-style', True, 1.849, 'rigged'),
        ('Bannon', 'assets/models/BANNON_muscular_rig28.glb', 'Muscular rig28', '58-joint Mixamo-style', True, 1.0, 'rigged'),
        ('Bannon', 'assets/models/BANNON_muscular.glb', 'Muscular (static)', None, False, 1.0, 'static-needs-rig'),
        ('Bannon', 'assets/models/BANNON_muscular_rigready.glb', 'Muscular rig-ready (static)', None, False, 1.0, 'static-needs-rig'),
        ('Bannon', 'assets/models/BANNON.glb', 'Base (static)', None, False, 1.88, 'static-needs-rig'),
    ],
    'VIPER': [
        ('Bannon', 'assets/models/VIPER.glb', 'Rigged', '58-joint Mixamo-style', True, 1.799, 'rigged'),
    ],
    'BRUTUS': [
        ('Bannon', 'assets/models/BRUTUS_repaired.glb', 'Repaired rig', '58-joint Mixamo-style', True, 1.878, 'rigged'),
        ('Bannon', 'assets/models/BRUTUS.glb', 'Rigged (meshopt)', '58-joint Mixamo-style', True, 1.878, 'rigged'),
    ],
}

# attires: (slot, glb, label) — rigged only; statics are display-only, never in-ring
ATTIRES = {
    'BANNON': [
        ('ring1', 'assets/models/BANNON_rigged.glb', 'Rigged (UniRig)'),
        ('ring2', 'assets/models/BANNON_repaired.glb', 'Repaired'),
        ('entrance1', 'assets/models/BANNON_muscular_skinned.glb', 'Muscular'),
        ('entrance2', 'assets/models/BANNON_muscular_rig28.glb', 'Muscular Rig28'),
    ],
    'VIPER': [
        ('ring1', 'assets/models/VIPER.glb', 'Rigged'),
    ],
    'BRUTUS': [
        ('ring1', 'assets/models/BRUTUS_repaired.glb', 'Repaired'),
        ('ring2', 'assets/models/BRUTUS.glb', 'Rigged'),
    ],
}

BUILT = {
    # key: (donor, caw face, attire label)
    'KAGE': ('Triple H (No Mercy) + CAW short hair', 'No Mercy + CAW parts-mix, CPU-rigged'),
    'ZEPHYR': ('Shawn Michaels (No Mercy) + CAW afro', 'No Mercy + CAW parts-mix, CPU-rigged'),
    'MORTUS': ('Scott Hall (No Mercy) + CAW rounded head', 'No Mercy + CAW parts-mix, CPU-rigged'),
    'GOLEM': ('Kevin Nash (No Mercy) + CAW short hair', 'No Mercy + CAW parts-mix, CPU-rigged'),
    'RONIN': ('The Rock (No Mercy) + CAW long hair', 'No Mercy + CAW parts-mix, CPU-rigged'),
    'ATLAS_VANCE': ('Rhino (No Mercy) + CAW flat-top', 'No Mercy + CAW parts-mix, CPU-rigged'),
}

CANON_NOTES = {
    'ATLAS_VANCE': ('No legacy GLB exists for Atlas Vance anywhere (Bannon, '
                    'western-heart roster, workspace-wide search 2026-11-19). '
                    'MAIME is NOT his model: Book 3 and the engine both make '
                    'Maime Bannon\u2019s alter-ego, so Atlas is a No Mercy + CAW '
                    'parts-mix like the other five built originals. If Mars '
                    'knows a real Atlas Vance model, it replaces this build.'),
}


def probe_height(glb_path):
    """Measured height in metres (max Y span of POSITION accessors)."""
    with open(glb_path, 'rb') as f:
        data = f.read()
    jlen, _ = struct.unpack('<II', data[12:20])
    js = json.loads(data[20:20 + jlen])
    lo, hi = 1e9, -1e9
    for m in js.get('meshes', []):
        for prim in m['primitives']:
            acc = js['accessors'][prim['attributes']['POSITION']]
            if 'min' in acc and 'max' in acc:
                lo = min(lo, acc['min'][1])
                hi = max(hi, acc['max'][1])
    if hi < lo:
        return None
    return round(hi - lo, 4)


def src_entry(game, glb, attire, rig, rigged, measured, target, status):
    # key order is alphabetical (file convention), NOT sort_keys on write
    return {
        'attire': attire,
        'game': game,
        'glb': glb,
        'measured_height_m': measured,
        'rig': rig,
        'rigged': rigged,
        'scale': round(target / measured, 3),
        'status': status,
    }


def build_entry(key):
    name, label, bio, faction, archetype, engine_canon, target, tsrc = META[key]
    sources = []
    if key in SOURCES:
        for (game, glb, attire, rig, rigged, measured, status) in SOURCES[key]:
            sources.append(src_entry(game, glb, attire, rig, rigged, measured, target, status))
        default = SOURCES[key][0][1]
    else:
        glb_path = os.path.join(BUILT_DIR, f'{key}_rigged.glb')
        measured = probe_height(glb_path)
        if measured is None:
            raise SystemExit(f'cannot measure {glb_path} (no POSITION min/max?)')
        donor, attire = BUILT[key]
        sources.append(src_entry('No Mercy', f'assets/models/{key}_rigged.glb', attire,
                                 '22-joint Mixamo-style (Blender rigid-part rig)',
                                 True, measured, target, 'rigged'))
        default = f'assets/models/{key}_rigged.glb'
        print(f'{key}: built model measured {measured} m, target {target}, scale {round(target / measured, 3)}')
    attires = {}
    if key in ATTIRES:
        for slot, glb, label2 in sorted(ATTIRES[key]):
            attires[slot] = {'glb': glb, 'label': label2}
    else:
        attires['ring1'] = {'glb': default, 'label': 'No Mercy + CAW'}
    # key order: alphabetical, with engine_canon / canon_note LAST (the file's
    # convention — those two were appended by the models lane after the fact)
    entry = {
        'archetype': archetype,
        'astrology': None,
        'attires': attires,
        'bio': bio,
        'canon_name': None,
        'default_model': default,
        'faction': faction,
        'key': key,
        'label': label,
        'legacy_default': None,
        'model_sources': sources,
        'name': name,
        'numerology': None,
        'parts': [],
        'status': 'original',
        'target_height_m': target,
        'target_height_source': tsrc,
        'engine_canon': engine_canon,
    }
    if key in CANON_NOTES:
        entry['canon_note'] = CANON_NOTES[key]
    return entry


def main():
    data = json.load(open(JSON_PATH))
    chars = data['characters']
    by_key = {c['key']: c for c in chars}
    for key in META:
        if key in by_key:
            print(f'{key}: ALREADY PRESENT — skipping (not overwriting)')
            continue
        entry = build_entry(key)
        chars.append(entry)
        print(f'{key}: added ({len(entry["model_sources"])} sources, default {entry["default_model"]})')
    # TITAN: add the three legacy GLBs as back-of-line attires
    titan = by_key.get('TITAN')
    if titan:
        have = {s['glb'] for s in titan['model_sources']}
        for glb, attire, measured in [
            ('assets/models/TITAN.glb', 'Legacy (masked)', 1.999),
            ('assets/models/TITAN_white.glb', 'Legacy (white mask)', 1.999),
            ('assets/models/TITAN_unmasked.glb', 'Legacy (unmasked)', 1.998),
        ]:
            if glb not in have:
                titan['model_sources'].append(src_entry(
                    'Bannon', glb, attire, '58-joint Mixamo-style', True,
                    measured, titan['target_height_m'], 'rigged'))
                print(f'TITAN: added source {glb}')
        if 'ring2' not in titan['attires']:
            titan['attires']['ring2'] = {'glb': 'assets/models/TITAN.glb', 'label': 'Legacy'}
            print('TITAN: added attire ring2 (Legacy)')
        if 'entrance2' not in titan['attires']:
            titan['attires']['entrance2'] = {'glb': 'assets/models/TITAN_white.glb', 'label': 'Legacy White Mask'}
            print('TITAN: added attire entrance2 (Legacy White Mask)')
    print(f'total characters: {len(chars)}')
    if DRY:
        print('DRY RUN — not writing')
        return
    with open(JSON_PATH, 'w') as f:
        # file convention (verified byte-identical on re-serialize): indent=2,
        # literal UTF-8 (ensure_ascii=False), insertion order, no trailing newline
        json.dump(data, f, indent=2, ensure_ascii=False)
    print(f'wrote {JSON_PATH}')


if __name__ == '__main__':
    main()
