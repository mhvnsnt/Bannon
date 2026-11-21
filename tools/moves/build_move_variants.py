#!/usr/bin/env python3
"""build_move_variants.py — wire spec'd variants into library, maps, registry, roster.

Variant lane (2026-11-19). Reads tools/moves/variant_families.json and the
clips/index.json distinct flags written by derive_clip_variants.py, and
wires each DISTINCT variant into every place a move lives — idempotently,
additively, no renames, no deletions:

  1. assets/moves/bannon_move_library.json — a full move entry per variant
     (own name, pos, power, lineage fields) in the family's category, plus
     lineage fields + a variants list on the base entry.
  2. assets/moves/move_clip_map.json — name -> the variant's own clip
     (score 99, exact — the AKI hand-wired shape).
  3. assets/moves/combat_clip_map.json — UPPERCASE name -> clip
     (limb BODY, no traj, score 99, exact).
  4. assets/moves/fbx_move_map.json — catalog entries APPENDED AT THE END
     (clipFor returns the FIRST clip per engine key, so the base stays the
     default for its engine key; variant engine keys are CHOKESLAM_N).
  5. assets/moves/clips_available.json — variant keys added to names AND
     keys (both lists stay sorted; the file is NOT a clean filesystem
     listing — names are case-preserved filenames, keys are uppercased
     plus CORE/INDEX phantoms — so this is an append, never a regen).
  6. tools/mocap/variant_overrides.json — regen-safety: the two mappers
     (auto_map_moves.cjs, map_combat_moves.cjs) load this file, so a regen
     keeps the variant bindings. Same role as AKI_OVERRIDES, driven from
     the spec instead of hand-edited.
  7. assets/moves/moveset_sources.json — a "bannon" moveset for the
     registry wrestler, APPENDED after the existing movesets. It must NOT
     become first: merge_roster seeds roster defaults from the FIRST
     moveset, and no_mercy stays first for wildebeest.
  8. assets/moves/roster_movesets.json — variant clip keys appended to the
     configured roster buckets (string buckets become lists; missing
     buckets are created). The assignments count moves by exactly the
     number of clip refs added.

DISPLAY NAMES (Mars's rule, 2026-11-19): `name` stays the working name —
this lane renames nothing. `display_name` is COMPUTED from base_name +
source_game + collision state: when the same base name exists in more than
one source game, every entry in the group gets " (source game)" appended.
No conflict = no parenthetical. Bannon-original variations carry
source_game "Bannon". The computation lives in compute_display_names() and
--check enforces uniqueness over the computed display names of the WHOLE
library (plus that every registry/roster reference resolves).

REGEN ORDERING: build_moveset_sources.py rebuilds moveset_sources.json
from scratch, and gen_roster_movesets.cjs rebuilds roster_movesets.json
from scratch — either regen wipes this tool's patches to those two files.
After any regen of either file, re-run this tool to re-apply the variant
wiring (same pattern as merge_roster). The fbx_move_map catalog entries
are the roster pool's source, so a roster regen also re-seeds variant
clips into buckets on its own — the explicit patches here are the
guarantee for the two named characters.

Usage:
  python3 tools/moves/build_move_variants.py           # wire (then check)
  python3 tools/moves/build_move_variants.py --check   # validate only
  python3 tools/moves/build_move_variants.py --family Chokeslam
"""
import argparse
import json
import os
import sys
from datetime import date

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.abspath(os.path.join(HERE, '..', '..'))
MOVES = os.path.join(REPO, 'assets', 'moves')
CLIPS = os.path.join(MOVES, 'clips')
SPEC = os.path.join(HERE, 'variant_families.json')
TODAY = date.today().isoformat()
LIB_CATS = ['grapples', 'dives', 'submissions', 'strikes', 'ground', 'pins', 'taunts']


def rd(p):
    with open(p) as f:
        return json.load(f)


# Each data file keeps its own on-disk format — reformatting a 17k-line or
# single-line-minified file would drown the real change in diff noise.
# (library: indent 2, literal UTF-8; clips_available + roster: minified,
# no trailing newline, literal UTF-8; move_clip_map: indent 1, literal
# UTF-8; combat + fbx + registry: indent 1 with \u escapes — those three
# were last written by Python tools with ensure_ascii=True, so matching
# HEAD means escaping. The ascii flag is per-file, not a global choice.)
def wr(p, d, fmt='indent1', ascii=False):
    with open(p, 'w') as f:
        if fmt == 'minified':
            f.write(json.dumps(d, ensure_ascii=ascii, separators=(',', ':')))
        elif fmt == 'indent2':
            f.write(json.dumps(d, ensure_ascii=ascii, indent=2) + '\n')
        else:
            f.write(json.dumps(d, ensure_ascii=ascii, indent=1) + '\n')


def compute_display_names(library):
    """name -> display_name for every library entry, per Mars's rule.

    Group by base_name (or name when no base_name is recorded). A group
    collides when it carries more than one distinct source_game: every
    sourced entry in it gets ' (source game)'. Unsourced entries keep
    their base name (they are legacy entries whose source is unrecorded;
    a sourced entry can never collide with an unsourced one, because the
    parenthetical makes them differ). Returns (display, collisions) where
    collisions lists base_names that got parentheticals.
    """
    groups = {}
    for cat in LIB_CATS:
        for m in library.get(cat, []):
            if not isinstance(m, dict) or 'name' not in m:
                continue
            bn = m.get('base_name') or m['name']
            groups.setdefault(bn, []).append(m)
    display = {}
    collisions = []
    for bn, members in groups.items():
        sources = {m.get('source_game') for m in members if m.get('source_game')}
        if len(sources) > 1:
            collisions.append((bn, sorted(sources)))
            for m in members:
                sg = m.get('source_game')
                display[m['name']] = '%s (%s)' % (bn, sg) if sg else bn
        else:
            for m in members:
                display[m['name']] = bn
    return display, collisions


def active_families(spec, only=None):
    out = []
    for fam in spec['families']:
        if fam.get('status') != 'active':
            continue
        if only and fam['family'].lower() != only.lower():
            continue
        out.append(fam)
    return out


def variant_entries(fam, index):
    """(name, clip, entry-data) for each DISTINCT variant in the family."""
    out = []
    for v in fam.get('variants', []):
        key = '%s_%d' % (fam['base_clip'], v['number'])
        meta = index.get(key, {})
        if not meta.get('distinct'):
            print('    %-14s #%d (%s) NOT distinct in index.json — skipped, not wired'
                  % (fam['family'], v['number'], v['kind']))
            continue
        name = '%s %d' % (fam['base_name'], v['number'])
        out.append((name, key, v))
    return out


def wire_library(lib, fam, variants):
    cat = fam['category']
    arr = lib.setdefault(cat, [])
    changed = 0
    for name, key, v in variants:
        entry = {
            'name': name,
            'base_name': name,
            'display_name': name,  # recomputed below once all families are in
            'pos': '%s_%d' % (fam['base_pos'], v['number']),
            'mode': fam['mode'],
            'from': fam['from'],
            'style': list(fam['style']),
            'deliver': fam['deliver'],
            'power': v['power'],
            'source_game': 'Bannon',
            'variant_of': fam['base_move'],
            'variant_number': v['number'],
            'variant_kind': v['kind'],
            'base_move': fam['base_move'],
            'base_clip': fam['base_clip'],
            'provenance': v['provenance'],
            'desc': '%s — variant of %s (%s derivation of the %s capture)'
                    % (name, fam['base_move'], v['kind'], fam['base_clip']),
        }
        for i, m in enumerate(arr):
            if isinstance(m, dict) and m.get('name') == name:
                if m != entry:
                    arr[i] = entry
                    changed += 1
                break
        else:
            arr.append(entry)
            changed += 1
    # base entry: lineage fields + variants list (idempotent update)
    base_names = [n for n, _, _ in variants]
    for c in LIB_CATS:
        for m in lib.get(c, []):
            if isinstance(m, dict) and m.get('name') == fam['base_move']:
                m['base_name'] = fam['base_name']
                m['source_game'] = fam['base_source_game']
                m['variants'] = sorted(set(m.get('variants', [])) | set(base_names))
                changed += 1
    return changed


def finalize_display_names(lib):
    """Recompute display_name on every sourced entry (variants + bases)."""
    display, collisions = compute_display_names(lib)
    for cat in LIB_CATS:
        for m in lib.get(cat, []):
            if isinstance(m, dict) and m.get('source_game'):
                m['display_name'] = display.get(m['name'], m['name'])
    return collisions


def wire_move_clip_map(mcm, variants):
    added = 0
    for name, key, v in variants:
        entry = {'clip': key, 'engine': v['_engine'], 'score': 99, 'exact': True}
        if mcm['map'].get(name) != entry:
            if name not in mcm['map']:
                added += 1
            mcm['map'][name] = entry
    mcm['count'] = mcm.get('count', 0) + added
    mcm['generated'] = TODAY
    return added


def wire_combat_map(ccm, variants):
    added = 0
    for name, key, v in variants:
        entry = {'clip': key, 'limb': 'BODY', 'traj': '', 'score': 99, 'exact': True}
        if ccm['map'].get(name.upper()) != entry:
            if name.upper() not in ccm['map']:
                added += 1
            ccm['map'][name.upper()] = entry
    ccm['mapped'] = ccm.get('mapped', 0) + added
    ccm['generated'] = TODAY
    return added


def wire_fbx_map(fbx, fam, variants):
    added = 0
    have = {c.get('clip') for c in fbx.get('clips', [])}
    for name, key, v in variants:
        if key in have:
            continue
        fbx['clips'].append({
            'clip': key,
            'cat': 'grapple',
            'pos': fam['from'],
            'engine': v['_engine'],
            'style': ['powerhouse', 'technical'],
            'source': 'variant',
            'variant_of': fam['base_clip'],
            'variant_kind': v['kind'],
            'variant_number': v['number'],
            'base_move': fam['base_move'],
        })
        have.add(key)
        added += 1
    if added:
        fbx['counts']['grapple'] = fbx['counts'].get('grapple', 0) + added
        fbx['counts']['total'] = fbx['counts'].get('total', 0) + added
    return added


def wire_clips_available(avail, clip_keys):
    added = 0
    for k in clip_keys:
        new_key = k not in avail['keys']
        for lst in ('names', 'keys'):
            if k not in avail[lst]:
                avail[lst].append(k)
                avail[lst].sort()
        if new_key:
            added += 1
    avail['count'] = avail.get('count', 0) + added
    avail['generated'] = TODAY
    return added


def wire_registry(reg, fam, variants):
    w = fam['registry']['wrestler']
    src = fam['registry']['source']
    wrestler = reg['wrestlers'].get(w)
    if not wrestler:
        print('    registry: no wrestler %s — skipped' % w)
        return 0
    moves = []
    for name, key, v in variants:
        moves.append({
            'slot': fam['registry']['slot'],
            'move': name,
            'library_move': name,
            'clip': key,
            'recv': key + '__RECV',
            'kind': None,
            'variant_of': fam['base_move'],
            'variant_kind': v['kind'],
        })
    ms = wrestler.setdefault('movesets', {})
    if src in ms and ms[src].get('moves') == moves:
        return 0
    # dict insertion order keeps 'bannon' AFTER the existing movesets —
    # it must not become first (merge_roster seeds from the first).
    ms[src] = {
        'source_game': fam['registry']['source_game'],
        'source_ref': fam['registry']['source_ref'],
        'moves': moves,
    }
    return len(moves)


def wire_roster(roster, fam, variants):
    clip_keys = [key for _, key, _ in variants]
    added = 0
    for char in fam['roster']:
        sets = roster['sets'].get(char)
        if sets is None:
            print('    roster: no character %s — skipped' % char)
            continue
        for slot in fam['roster_slots']:
            cur = sets.get(slot)
            if cur is None:
                sets[slot] = list(clip_keys)
                added += len(clip_keys)
            elif isinstance(cur, str):
                lst = [cur] + [k for k in clip_keys if k != cur]
                sets[slot] = lst
                added += len(lst) - 1
            elif isinstance(cur, list):
                for k in clip_keys:
                    if k not in cur:
                        cur.append(k)
                        added += 1
    roster['assignments'] = roster.get('assignments', 0) + added
    return added


def check_all(lib, mcm, ccm, fbx, avail, reg, roster, fams, index):
    """Validate the wired state. Returns a list of failure strings."""
    fails = []
    ok = lambda msg: print('  ok  %s' % msg)
    bad = lambda msg: fails.append(msg)

    # 1. display-name uniqueness over the WHOLE library
    display, collisions = compute_display_names(lib)
    seen = {}
    for name, d in display.items():
        if d in seen and seen[d] != name:
            bad('DISPLAY COLLISION: %r and %r both display as %r'
                % (seen[d], name, d))
        seen.setdefault(d, name)
    if not any('DISPLAY COLLISION' in f for f in fails):
        ok('display names unique across %d library moves (%d collision group(s) parenthesized)'
           % (len(display), len(collisions)))

    for fam in fams:
        variants = variant_entries(fam, index)
        if not variants:
            bad('%s: no distinct variants to check' % fam['family'])
            continue
        # 2. base is an original, never a derivation
        base_meta = index.get(fam['base_clip'], {})
        if base_meta.get('derivedFrom'):
            bad('%s: base clip %s is itself derived from %s'
                % (fam['family'], fam['base_clip'], base_meta['derivedFrom']))
        else:
            ok('%s: base %s is an original capture' % (fam['family'], fam['base_clip']))
        for name, key, v in variants:
            # 3. clip files exist (P1 + RECV) and are distinct
            for kk in (key, key + '__RECV'):
                if not os.path.exists(os.path.join(CLIPS, kk + '.json')):
                    bad('%s: clip file missing: %s.json' % (name, kk))
            # 4. library entry exists with lineage
            found = None
            for c in LIB_CATS:
                for m in lib.get(c, []):
                    if isinstance(m, dict) and m.get('name') == name:
                        found = m
            if not found:
                bad('%s: no library entry' % name)
            elif found.get('variant_of') != fam['base_move'] or found.get('base_clip') != fam['base_clip']:
                bad('%s: library entry lacks lineage (variant_of/base_clip)' % name)
            # 5. maps point at the variant clip, not the base
            if mcm['map'].get(name, {}).get('clip') != key:
                bad('%s: move_clip_map does not point at %s' % (name, key))
            if ccm['map'].get(name.upper(), {}).get('clip') != key:
                bad('%s: combat_clip_map does not point at %s' % (name, key))
            cat = [c for c in fbx.get('clips', []) if c.get('clip') == key]
            if not cat:
                bad('%s: no fbx_move_map catalog entry for %s' % (name, key))
            elif cat[0].get('engine') != v['_engine']:
                bad('%s: catalog engine %r != %r' % (name, cat[0].get('engine'), v['_engine']))
            if key not in avail['keys'] or key not in avail['names']:
                bad('%s: %s missing from clips_available.json' % (name, key))
            # 6. registry entry resolves to the library move + existing clips
            w = fam['registry']['wrestler']
            src = fam['registry']['source']
            ms = reg.get('wrestlers', {}).get(w, {}).get('movesets', {}).get(src, {})
            rm = [m for m in ms.get('moves', []) if m.get('move') == name]
            if not rm:
                bad('%s: no registry entry in %s/%s' % (name, w, src))
            elif rm[0].get('clip') != key or rm[0].get('recv') != key + '__RECV':
                bad('%s: registry entry points at the wrong clips' % name)
            # 7. roster buckets carry the clip
            for char in fam['roster']:
                for slot in fam['roster_slots']:
                    bucket = roster.get('sets', {}).get(char, {}).get(slot)
                    vals = [bucket] if isinstance(bucket, str) else (bucket or [])
                    if key not in vals:
                        bad('%s: %s not in %s %s' % (name, key, char, slot))
        ok('%s: %d variant(s) wired library+maps+catalog+avail+registry+roster'
           % (fam['family'], len(variants)))
    return fails


def main():
    ap = argparse.ArgumentParser(description='Wire spec\'d move variants into the library, maps, registry and roster.')
    ap.add_argument('--family', help='wire only this family (default: all active)')
    ap.add_argument('--check', action='store_true', help='validate only, write nothing')
    args = ap.parse_args()

    spec = rd(SPEC)
    index = rd(os.path.join(CLIPS, 'index.json'))
    fams = active_families(spec, args.family)
    if not fams:
        print('no active families (use --family to select one)')
        return 1

    lib = rd(os.path.join(MOVES, 'bannon_move_library.json'))
    mcm = rd(os.path.join(MOVES, 'move_clip_map.json'))
    ccm = rd(os.path.join(MOVES, 'combat_clip_map.json'))
    fbx = rd(os.path.join(MOVES, 'fbx_move_map.json'))
    avail = rd(os.path.join(MOVES, 'clips_available.json'))
    reg = rd(os.path.join(MOVES, 'moveset_sources.json'))
    roster = rd(os.path.join(MOVES, 'roster_movesets.json'))

    # per-variant engine key (the variant's grapple position)
    for fam in fams:
        for v in fam.get('variants', []):
            v['_engine'] = '%s_%d' % (fam['base_pos'], v['number'])

    if args.check:
        print('checking (no writes)...')
        fails = check_all(lib, mcm, ccm, fbx, avail, reg, roster, fams, index)
        if fails:
            print('\n%d FAILURE(S):' % len(fails))
            for f in fails:
                print('  FAIL  %s' % f)
            return 1
        print('\nall checks passed')
        return 0

    total = {}
    for fam in fams:
        variants = variant_entries(fam, index)
        if not variants:
            print('%s: no distinct variants — nothing to wire' % fam['family'])
            continue
        print('%s: wiring %d variant(s)' % (fam['family'], len(variants)))
        n = wire_library(lib, fam, variants)
        total['library'] = total.get('library', 0) + n
        print('  library: %d entries written/updated' % n)
        n = wire_move_clip_map(mcm, variants)
        total['move_clip_map'] = total.get('move_clip_map', 0) + n
        print('  move_clip_map: %d new' % n)
        n = wire_combat_map(ccm, variants)
        total['combat_clip_map'] = total.get('combat_clip_map', 0) + n
        print('  combat_clip_map: %d new' % n)
        n = wire_fbx_map(fbx, fam, variants)
        total['fbx_move_map'] = total.get('fbx_move_map', 0) + n
        print('  fbx_move_map: %d catalog entries appended' % n)
        clip_keys = []
        for _, key, _ in variants:
            clip_keys += [key, key + '__RECV']
        n = wire_clips_available(avail, clip_keys)
        total['clips_available'] = total.get('clips_available', 0) + n
        print('  clips_available: %d keys added (count now %d)' % (n, avail['count']))
        n = wire_registry(reg, fam, variants)
        total['registry'] = total.get('registry', 0) + n
        print('  registry: %d moves in %s/%s' % (n, fam['registry']['wrestler'], fam['registry']['source']))
        n = wire_roster(roster, fam, variants)
        total['roster'] = total.get('roster', 0) + n
        print('  roster: %d clip refs added (assignments now %d)' % (n, roster['assignments']))

    collisions = finalize_display_names(lib)
    if collisions:
        print('  display-name collisions parenthesized: %s' % collisions)
    else:
        print('  display names: no collisions — no parentheticals needed')

    # regen-safety overrides for the two mappers
    overrides = {'_note': 'AUTO-GENERATED by tools/moves/build_move_variants.py — variant move -> own clip. Loaded by tools/mocap/auto_map_moves.cjs and tools/mocap/map_combat_moves.cjs so a mapper regen keeps the variant bindings (same role as AKI_OVERRIDES, driven from variant_families.json instead of hand-edited).',
                 'generated': TODAY, 'move_clip_map': {}, 'combat_clip_map': {}}
    for fam in fams:
        for name, key, v in variant_entries(fam, index):
            overrides['move_clip_map'][name] = {'clip': key, 'engine': v['_engine'], 'score': 99, 'exact': True}
            overrides['combat_clip_map'][name.upper()] = {'clip': key, 'limb': 'BODY', 'traj': '', 'score': 99, 'exact': True}

    wr(os.path.join(MOVES, 'bannon_move_library.json'), lib, 'indent2')
    wr(os.path.join(MOVES, 'move_clip_map.json'), mcm)
    wr(os.path.join(MOVES, 'combat_clip_map.json'), ccm, ascii=True)
    wr(os.path.join(MOVES, 'fbx_move_map.json'), fbx, ascii=True)
    wr(os.path.join(MOVES, 'clips_available.json'), avail, 'minified')
    wr(os.path.join(MOVES, 'moveset_sources.json'), reg, ascii=True)
    wr(os.path.join(MOVES, 'roster_movesets.json'), roster, 'minified')
    wr(os.path.join(REPO, 'tools', 'mocap', 'variant_overrides.json'), overrides)
    print('wrote 8 files')

    print('verifying...')
    fails = check_all(lib, mcm, ccm, fbx, avail, reg, roster, fams, index)
    if fails:
        print('\n%d FAILURE(S) after wiring:' % len(fails))
        for f in fails:
            print('  FAIL  %s' % f)
        return 1
    print('\nall checks passed')
    return 0


if __name__ == '__main__':
    sys.exit(main())
