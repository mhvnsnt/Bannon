#!/usr/bin/env python3
"""Patch roster.json (root) and src/data/roster.json with the imported-model
fields, from src/data/model_sources.json (canonical data).

- The 7 entries that already exist (titan, cain_elias, stick_up + 4 Numbered):
  ADD model fields only; every existing field is left untouched.
  Re-running after model_sources.json changes UPDATES the model fields from
  the canonical JSON (theory lane 2026-11-19) — they are derived data, not
  hand-maintained; non-model fields are still never touched.
- The 27 missing entries (9 canon + 18 candidates): ADD full entries. Their
  stats are DERIVED, not invented, and the derivation is recorded in each
  entry's stats_source field:
    hp / speed / strength <- the HTML engine's _ARCH_STATS archetype table
      (hp = maxHp*100, speed = speedMultiplier*100, strength = powerMultiplier*100)
    poise = 85 (neutral placeholder — no archetype source exists)
    physicsScale = target_height_m / 1.88 (1.88 m is the engine's reference)
    payback = "None" (no payback assigned yet), dna = "{KEY}_V1" (placeholder)
  The 2K `attires` array keeps its existing shape ({id,name,color,accent});
  model attires (GLB slots) go in `model_attires` so the two never collide.
  Candidate bios carry the PROPOSAL prefix, same as the HTML engine.
Usage: python3 tools/models/patch_roster.py [repo_root]
"""
import json
import sys

ARCH = {
    'powerhouse': {'maxHp': 120, 'speedMultiplier': 0.86, 'powerMultiplier': 1.26},
    'brawler': {'maxHp': 110, 'speedMultiplier': 0.94, 'powerMultiplier': 1.14},
    'striker': {'maxHp': 96, 'speedMultiplier': 1.14, 'powerMultiplier': 1.0},
    'technician': {'maxHp': 104, 'speedMultiplier': 1.02, 'powerMultiplier': 1.02},
    'highFlyer': {'maxHp': 86, 'speedMultiplier': 1.24, 'powerMultiplier': 0.86},
    'freeAgent': {'maxHp': 100, 'speedMultiplier': 1.0, 'powerMultiplier': 1.05},
}

# Engine CHAR_META colours for the canon cast (verbatim from BANNON_v150.html
# _addChar lines; JAGER's first _addChar wins — _addChar only sets meta if absent).
# ATLAS_VANCE uses the index.html _addChar (select screen), per the models
# lane's CAIN_ELIAS precedent (coverage lane 2026-11-19).
CANON_COLORS = {
    'EDWIN_KENNEDY': (0x1c1c24, 0x8899aa), 'TARZANIAN_DEVIL': (0xb8863b, 0xcc2200),
    'JAGER': (0x1b1b20, 0xe8c33a), 'KIKO_TANAKA': (0xe8e8ee, 0x1a1a1a),
    'BUFFALO_BILL': (0x0a0c14, 0xc8a028), 'PABLO': (0x2a1810, 0xc8a020),
    'MASTER_SENSEI': (0xd4af37, 0xff33cc), 'WRECK_PATTERSON': (0x2a1a3a, 0xc0c0c8),
    'VAIN_ABEL': (0x1a1a1a, 0x8b0000),
    'ATLAS_VANCE': (0x24303c, 0x88a8c8),
}

STATS_SRC = ('engine _ARCH_STATS archetype table (hp=maxHp*100, '
             'speed=speedMultiplier*100, strength=powerMultiplier*100); '
             'poise 85 neutral placeholder; physicsScale=target_height_m/1.88; '
             'payback None, dna {KEY}_V1 placeholder — web-upgrade models lane, '
             '2026-11-19; tune before treating as final')


def hexcol(n):
    return '#%06x' % n


def model_fields(c):
    return {
        'status': c['status'],
        'canon_name': c['canon_name'],
        'numerology': c['numerology'],
        'astrology': c['astrology'],
        'target_height_m': c['target_height_m'],
        'model_sources': c['model_sources'],
        'default_model': c['default_model'],
        'model_attires': c['attires'],
        'parts': c['parts'],
    }


def new_entry(c):
    a = ARCH[c['archetype']]
    if c.get('proc'):
        col, acc = c['proc']['col'], c['proc']['accent']
    else:
        col, acc = CANON_COLORS[c['key']]
    e = {
        'id': c['key'].lower(),
        'name': c['name'],
        'dna': '%s_V1' % c['key'],
        'role': 'Wrestler',
        'poise': 85,
        'hp': a['maxHp'] * 100,
        'speed': round(a['speedMultiplier'] * 100),
        'strength': round(a['powerMultiplier'] * 100),
        'physicsScale': round(c['target_height_m'] / 1.88, 2),
        'payback': 'None',
        'manager': 'None',
        'bio': c['bio'],
        'group': c['faction'],
        'attires': [{'id': 'default', 'name': 'Default',
                     'color': hexcol(col), 'accent': hexcol(acc)}],
        'stats_source': STATS_SRC,
    }
    e.update(model_fields(c))
    return e


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else '.'
    data = json.load(open(root + '/src/data/model_sources.json', encoding='utf-8'))
    chars = {c['key']: c for c in data['characters']}
    for rel in ('roster.json', 'src/data/roster.json'):
        path = root + '/' + rel
        roster = json.load(open(path, encoding='utf-8'))
        by_id = {e['id']: e for e in roster}
        updated, added, changed = [], [], []
        for key, c in chars.items():
            rid = key.lower()
            if rid in by_id:
                e = by_id[rid]
                for k, v in model_fields(c).items():
                    # Model fields are DERIVED from model_sources.json
                    # (canonical); a re-run after the JSON changes updates
                    # them (theory lane 2026-11-19: Theory gained a rigged
                    # default). The old assert blocked exactly that.
                    # model_sources.json is canonical; roster.json's model
                    # fields are DERIVED. A stale derived value (e.g. TITAN's
                    # model_sources after the coverage lane added his legacy
                    # GLBs) is overwritten from the canonical source and
                    # logged — the old assert crashed the run instead.
                    if k in e and e[k] != v:
                        changed.append('%s.%s' % (rid, k))
                        print('  %s: %s overwritten from canonical model_sources.json (was stale)' % (rid, k))

                    e[k] = v
                if 'group' not in e:
                    e['group'] = c['faction']
                updated.append(rid)
            else:
                roster.append(new_entry(c))
                added.append(rid)
        json.dump(roster, open(path, 'w', encoding='utf-8'), indent=2,
                  ensure_ascii=False)
        print('%s: %d entries (updated %d, added %d, model-fields changed %d)' % (rel, len(roster), len(updated), len(added), len(changed)))
        print('  added: %s' % ', '.join(added))
        if changed:
            print('  model-fields updated from canonical JSON: %s' % ', '.join(changed))


if __name__ == '__main__':
    main()
