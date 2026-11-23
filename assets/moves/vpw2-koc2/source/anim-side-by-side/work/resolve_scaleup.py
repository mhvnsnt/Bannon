#!/usr/bin/env python3
"""Resolve the scale-up: all 741 shared + 2,890 VPW2-only moves -> anims.

For each (wrestler, move) in side-by-side.json, resolve the VPW2 anim(s)
from decoded_movesets.json (slot re-map) + move_anim_map.json labels:
  - base anim from the moveset (disambiguated by category where the name
    repeats across categories)
  - 'attempt' anims (Irish Whip Grapple etc.): real pair is anim-2/anim-1
  - P1/P2 pairs (anim+1, verified same category+move_number, note P2)
  - multi-anim components: scan forward while (category, move_number)
    match (Loop / Finish Normal / Finish Submit / Finish Pinfall /
    Finish Breakup / Reversal / Block / Pin Landing / attempt)
Output: scaleup_resolution.json {moves: [...], anims: {anim_id: {...}}}
plus a counts + unresolved report on stdout. Does NOT convert clips.
"""
import json, os, re

WS = os.path.expanduser('~/workspace')
SBS = json.load(open(f'{WS}/koc2-vpw2-moveside/side-by-side.json'))
MS = json.load(open(f'{WS}/bannon-verify-and-complete/lanes/w2-jp-re/work/decoded_movesets.json'))
MAP = json.load(open(f'{WS}/grok-declined-items/wh-jp-clone/teardown/virtual-pro-wrestling-2/moveset/move_anim_map.json'))
OUT = os.path.dirname(os.path.abspath(__file__))

BY_SLOT = {w['slot']: w for w in MS['wrestlers']}
BY_AID = {e['anim_id']: e for e in MAP['animations']
          if e.get('anim_id') is not None}


def norm(n):
    return re.sub(r'[^a-z0-9]', '', n.lower())


# move_anim_map label suffix -> component name
def component_of(label, move_name):
    """'... - Camel Clutch Loop (P1)' -> 'loop'; base move -> 'base'."""
    m = re.search(r' - (.+?)(?: \((P1|P2)\))?$', label or '')
    if not m:
        return 'base'
    tail = m.group(1)
    if tail == move_name:
        return 'base'
    if tail.startswith(move_name + ' '):
        suf = tail[len(move_name) + 1:]
        return re.sub(r'[^a-z0-9]+', '_', suf.lower()).strip('_')
    return re.sub(r'[^a-z0-9]+', '_', tail.lower()).strip('_') or 'base'


def move_base_name(label):
    """'[...] 1 - Camel Clutch Loop (P1)' -> 'Camel Clutch' (strip suffix)."""
    m = re.search(r' - (.+?)(?: \((P1|P2)\))?$', label or '')
    if not m:
        return None
    tail = m.group(1)
    for suf in (' Loop', ' Finish Normal', ' Finish Submit',
                ' Finish Pinfall', ' Finish Special', ' Finish Breakup',
                ' Reversal', ' Block', ' Pin Landing', ' attempt',
                ' Push Reversal', ' Finish Combo'):
        if tail.endswith(suf):
            return tail[:-len(suf)]
    return tail


def collect_family(base_anim):
    """All anims of one move family: consecutive anims sharing
    (category, move_number) with the base, starting at the family's P1.
    Returns {anim_id: (component, side)} with side P1/P2/ATT/P1b."""
    e0 = BY_AID.get(base_anim)
    if not e0:
        return {}
    cat, num = e0.get('category'), e0.get('move_number')
    fam = {}
    # scan backward to the family start (base could be an 'attempt' entry
    # whose pair sits 2 before it, or a mid-family entry)
    start = base_anim
    while start - 1 in BY_AID:
        e = BY_AID[start - 1]
        if e.get('category') == cat and e.get('move_number') == num:
            start -= 1
        else:
            break
    # scan forward collecting the family
    a = start
    base_name = None
    while a in BY_AID:
        e = BY_AID[a]
        if e.get('category') != cat or e.get('move_number') != num:
            break
        lab = e.get('label') or ''
        if base_name is None:
            base_name = move_base_name(lab)
        comp = component_of(lab, base_name or '')
        note = e.get('note') or ''
        if 'attempt' in lab:
            side = 'ATT'
        elif note == 'P1':
            side = 'P1'
        elif note == 'P2':
            side = 'P2'
        elif comp in ('pin_landing',):
            side = 'P1b'
        else:
            side = 'P1' if a % 2 == 0 else 'P2'  # fallback (rare)
        fam[a] = (comp, side, lab)
        a += 1
        if a - start > 24:  # safety cap; biggest families are ~12
            break
    return fam


def resolve_move(slot, name, categories):
    """Resolve one (wrestler, move name) -> list of {anim_id, category}.
    Returns (resolved_list, notes)."""
    w = BY_SLOT[slot]
    cands = [m for m in w['moves'] if m.get('move_name') == name]
    notes = []
    if not cands:
        # try '<name> attempt' (Irish Whip Grapple movesets point at it)
        cands = [m for m in w['moves']
                 if m.get('move_name') == name + ' attempt']
        if cands:
            notes.append('resolved via "<name> attempt" moveset entry')
    if not cands:
        # normalized fallback
        cands = [m for m in w['moves']
                 if m.get('move_name') and norm(m['move_name']) == norm(name)]
        if cands:
            notes.append('resolved via normalized-name match')
    if not cands:
        return [], ['UNRESOLVED: no moveset entry'] + notes
    # disambiguate by category when the side-by-side lists them
    if categories and len(cands) > 1:
        by_cat = [m for m in cands if m.get('category') in categories]
        if by_cat:
            cands = by_cat
            notes.append(f'category-filtered to {len(cands)}')
    out = []
    seen = set()
    for m in cands:
        if m['anim_id'] in seen:
            continue
        seen.add(m['anim_id'])
        out.append({'anim_id': m['anim_id'], 'file_id': m['file_id'],
                    'category': m.get('category'),
                    'menu_item': m.get('menu_item')})
    return out, notes


def main():
    moves_out = []
    anims = {}   # anim_id -> {file_id, label, category, component, side}
    unresolved = []
    stats = {'shared': 0, 'vpw2_only': 0, 'instances': 0,
             'multi_anim_moves': 0, 'attempt_moves': 0}
    for w in SBS['wrestlers']:
        if 'comparison' not in w:
            # the 3 Pancrase wrestlers (no KoC2 moveset): not in the 44
            print(f"skip {w['name']}: no comparison (Pancrase cut)")
            continue
        slot = w['vpw2']['slot']
        wname = w['name']
        vpw2_moves = w['vpw2'].get('moves', {})
        todo = []
        for n in w['comparison'].get('shared_exact', []):
            todo.append((n, 'shared_exact'))
        for pair in w['comparison'].get('shared_family', []):
            todo.append((pair[0], 'shared_family'))
        for n in w['comparison'].get('vpw2_only', []):
            todo.append((n, 'vpw2_only'))
        for name, kind in todo:
            cats = None
            vm = vpw2_moves.get(norm(name))
            if vm:
                cats = vm.get('categories')
            resolved, notes = resolve_move(slot, name, cats)
            if not resolved:
                unresolved.append({'wrestler': wname, 'slot': slot,
                                   'move': name, 'kind': kind,
                                   'notes': notes})
                continue
            stats['instances'] += 1
            stats['shared' if kind.startswith('shared') else 'vpw2_only'] += 1
            clips = []
            for r in resolved:
                fam = collect_family(r['anim_id'])
                if len(fam) > 2:
                    stats['multi_anim_moves'] += 1
                if any(s == 'ATT' for _, s, _ in fam.values()):
                    stats['attempt_moves'] += 1
                for aid, (comp, side, lab) in sorted(fam.items()):
                    clips.append({'anim_id': aid,
                                  'file_id': f'{0x2056 + aid:04X}',
                                  'component': comp, 'side': side})
                    if aid not in anims:
                        e = BY_AID.get(aid, {})
                        anims[aid] = {'file_id': f'{0x2056 + aid:04X}',
                                      'label': lab,
                                      'category': e.get('category'),
                                      'component': comp, 'side': side}
            moves_out.append({'wrestler': wname, 'slot': slot, 'move': name,
                              'kind': kind, 'categories': cats,
                              'moveset_anims': resolved,
                              'notes': notes, 'clips': clips})
    res = {'moves': moves_out, 'anims': {str(k): v for k, v in anims.items()},
           'unresolved': unresolved, 'stats': stats}
    p = os.path.join(OUT, 'scaleup_resolution.json')
    json.dump(res, open(p, 'w'), indent=1)
    print(f'wrote {p}')
    print('stats:', json.dumps(stats, indent=1))
    print(f"unique anims needed: {len(anims)}")
    print(f"unresolved moves: {len(unresolved)}")
    for u in unresolved[:20]:
        print('  UNRESOLVED:', u['wrestler'], '|', u['move'], '|', u['kind'],
              '|', u['notes'])


if __name__ == '__main__':
    main()
