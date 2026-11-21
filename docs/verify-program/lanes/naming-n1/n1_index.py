#!/usr/bin/env python3
"""N1 index: build assets/moves/move_name_index.json (cross-source).
Reads only JSON data files. Output goes to data/edited/index/move_name_index.json
(staged for the m1 branch as assets/moves/move_name_index.json).
"""
import json, glob, os, re, collections

L = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/naming-n1')
D = os.path.join(L, 'data')

def norm(s):
    return re.sub(r'\s+', ' ', s.strip()).casefold()

# ---------- Load all sources (same loaders as n1_collisions.py) ----------
vpw2_names = collections.Counter(); vpw2_rep = {}
for f in sorted(glob.glob(os.path.join(D, 'vpw2/assets/moves/vpw2/*.json'))):
    if os.path.basename(f) in ('moveset_sources_vpw2.json', 'vpw2_slot_map.json', 'vpw2_roster.json'):
        continue
    d = json.load(open(f))
    for m in d.get('moves', []):
        nm = m.get('move_name')
        if nm and nm.strip():
            vpw2_names[norm(nm)] += 1
            vpw2_rep.setdefault(norm(nm), nm)

dt = json.load(open(os.path.join(D, 'm2/DT_BannonMoves_2K.json')))
dt_names = collections.Counter(); dt_rep = {}; dt_pos = {}
for k, r in dt.items():
    dn = r.get('DisplayName')
    if dn:
        dt_names[norm(dn)] += 1
        dt_rep.setdefault(norm(dn), dn)
        if r.get('MoveClass') == 'Position':
            dt_pos[norm(dn)] = {'move_id': k, 'display': dn}

nm = json.load(open(os.path.expanduser(
    '~/workspace/bannon-verify-and-complete/lanes/moves-m2/work/moves-nm.json')))
nm_names = collections.Counter(); nm_rep = {}
for f in nm['files']:
    for e in f.get('entries', []):
        n = e.get('name')
        if n and n.strip() and n != 'None':
            nm_names[norm(n)] += 1
            nm_rep.setdefault(norm(n), n)

t = json.load(open(os.path.join(D, 'tekken/moveset_sources.json')))
tek_names = collections.Counter(); tek_rep = {}; tek_titles = collections.defaultdict(set)
sib_nm_names = collections.Counter(); sib_nm_rep = {}
sib_wh_names = collections.Counter(); sib_wh_rep = {}
for w in t['wrestlers'].values():
    for mk, md in w.get('movesets', {}).items():
        for m in md.get('moves', []):
            if mk.startswith('tekken'):
                n = m.get('name')
                if n and n.strip():
                    tek_names[norm(n)] += 1
                    tek_rep.setdefault(norm(n), n)
                    tek_titles[norm(n)].add(md.get('source_game', mk))
            elif mk == 'no_mercy':
                n = m.get('move')
                if n and n.strip():
                    sib_nm_names[norm(n)] += 1
                    sib_nm_rep.setdefault(norm(n), n)
            elif mk == 'western_heart':
                n = m.get('move')
                if n and n.strip():
                    sib_wh_names[norm(n)] += 1
                    sib_wh_rep.setdefault(norm(n), n)

sets = {'VPW2': set(vpw2_names), '2K': set(dt_names), 'No Mercy': set(nm_names),
        'Tekken': set(tek_names), 'Sibling-NM': set(sib_nm_names),
        'Sibling-WH': set(sib_wh_names)}
counts = {'VPW2': vpw2_names, '2K': dt_names, 'No Mercy': nm_names,
          'Tekken': tek_names, 'Sibling-NM': sib_nm_names, 'Sibling-WH': sib_wh_names}
reps = {'VPW2': vpw2_rep, '2K': dt_rep, 'No Mercy': nm_rep, 'Tekken': tek_rep,
        'Sibling-NM': sib_nm_rep, 'Sibling-WH': sib_wh_rep}
labels = {'VPW2': 'VPW2', '2K': '2K', 'No Mercy': 'No Mercy', 'Tekken': 'Tekken'}

def disp(n):
    for s in ('VPW2', '2K', 'No Mercy', 'Tekken', 'Sibling-NM', 'Sibling-WH'):
        if n in reps[s]:
            return reps[s][n]
    return n

allnames = set().union(*sets.values())
collisions = {}
for n in sorted(allnames):
    srcs = [s for s in ('VPW2', '2K', 'No Mercy', 'Tekken', 'Sibling-NM', 'Sibling-WH')
            if n in sets[s]]
    if len(srcs) >= 2:
        collisions[n] = srcs

# ---------- Within-source flags ----------
vpw2_within_detail = json.load(open(os.path.join(D, 'vpw2_within_detail.json')))
vpw2_flags = {}
for n, clips in sorted(vpw2_within_detail.items()):
    pairs = set()
    for c, v in clips.items():
        for cat, slot in v:
            pairs.add((cat, slot))
    vpw2_flags[n] = {
        'display': disp(n),
        'clips': sorted(clips.keys()),
        'clip_count': len(clips),
        'same_category_and_slot': len(pairs) == 1,
        'categories': sorted({c for c, s in pairs}),
    }
nm_within = json.load(open(os.path.join(D, 'nm_within.json')))
nm_flags = {}
for n, anims in sorted(nm_within.items()):
    nm_flags[n] = {'display': disp(n), 'anim_ids': anims, 'anim_count': len(anims)}

# ---------- Build the index ----------
names = {}
for n in sorted(allnames):
    srcs = [s for s in ('VPW2', '2K', 'No Mercy', 'Tekken', 'Sibling-NM', 'Sibling-WH')
            if n in sets[s]]
    names[n] = {
        'display': disp(n),
        'sources': srcs,
        'counts': {s: counts[s][n] for s in srcs},
        'colliding': len(srcs) >= 2,
    }

coll_out = {}
for n, srcs in sorted(collisions.items()):
    dns = {}
    for s in srcs:
        if s in labels:
            dns[s] = f"{reps[s][n]} ({labels[s]})"
    coll_out[n] = {
        'display': disp(n),
        'sources': srcs,
        'counts': {s: counts[s][n] for s in srcs},
        'display_names': dns,
    }

index = {
    '_note': (
        'Cross-source move-name index (N1 lane, 2026-11-19). Mars\'s rule: '
        'moves pulled from other games KEEP their original names; when the same '
        'move name exists in 2+ source games, the DISPLAY name gains the source '
        'game in parentheses, e.g. "Chokeslam (VPW2)". The base name field '
        '(move_name / MoveID / move) is NEVER modified. Future lanes: look up a '
        'new name\'s normalized form in `names` before wiring it in — if it is '
        'already there with 1+ sources, it collides and needs a parenthetical.'
    ),
    'version': 1,
    'generated': '2026-11-19',
    'generator': 'N1 move-naming lane (Bannon verify-and-complete)',
    'rule': {
        'statement': 'Pulled moves keep their original names. Same name in 2+ sources -> display name is base name + " (Source)". No two moves in the library may share a display name.',
        'decided': '2026-11-19 (Mars)',
        'normalization': 'Names match when equal after casefold + whitespace collapse (strip ends, internal runs to one space). Number padding is NOT normalized: "Stomp 1" and "Stomp 01" are different names (see near_misses).',
        'labels': {'VPW2': 'VPW2', '2K': '2K (specific title not recorded in the DataTable)', 'No Mercy': 'No Mercy', 'Tekken': 'Tekken', 'WMXIX': 'WMXIX', 'KoC2': 'KoC2'},
        'fields': {
            'VPW2': 'base = move_name (per-wrestler files) / move (registry); display = display_name (new field, only on colliding moves)',
            '2K': 'base identity = MoveID (never modified); display = DisplayName (already the display field; parenthetical added in place on colliding rows)',
        },
    },
    'sources': {
        'VPW2': {
            'label': 'VPW2', 'full_name': 'Virtual Pro Wrestling 2 (N64, 2000)',
            'ref': 'Bannon PR #128, assets/moves/vpw2/ (98 wrestlers)',
            'distinct_names': len(vpw2_names), 'occurrences': sum(vpw2_names.values()),
            'unnamed_moves': 3546,
            'status': 'wired; display_name added on 2,574 colliding records',
        },
        '2K': {
            'label': '2K',
            'full_name': '2K library (specific title NOT recorded in the DataTable; every row SourceGame=TwoKLibrary, no 2K19/2K22 string anywhere in the file)',
            'ref': 'Bannon PR #127, unreal/Content/Bannon/Data/DT_BannonMoves_2K.json',
            'distinct_names': len(dt_names), 'occurrences': sum(dt_names.values()),
            'moves': 175, 'positions': 6,
            'status': 'wired; DisplayName parenthetical added on 37 colliding rows (0 of the 6 position rows collide)',
        },
        'No Mercy': {
            'label': 'No Mercy', 'full_name': 'WWF No Mercy (N64, 2000)',
            'ref': 'western-heart main, teardown/wwf-no-mercy/moves/moves.json (1,682 entries, 138 files)',
            'distinct_names': len(nm_names), 'occurrences': sum(nm_names.values()),
            'status': 'reference only — the move table is not yet wired into Bannon as move records; its names still force parentheticals on the wired sources, and No Mercy display names get "(No Mercy)" when wired',
        },
        'Tekken': {
            'label': 'Tekken', 'full_name': 'Tekken 3 / 5 Devil Within / 7 / 8 (King movesets)',
            'ref': 'Bannon branch muse/web-upgrade (READ-ONLY), assets/moves/moveset_sources.json, tekken3/tekken5_dw/tekken7/tekken8 movesets, `name` field',
            'distinct_names': len(tek_names), 'occurrences': sum(tek_names.values()),
            'distinct_clips': 379,
            'note': 'Most Tekken names are generated labels (KING <input> (T3 king rNN), Kg_* anim ids, surge:*), not real move names; only a handful are real English move names. Those real names participate in collisions. The sibling file was NOT modified (read-only).',
            'status': 'reference only (sibling branch, read-only)',
        },
        'Sibling-NM': {
            'label': None, 'full_name': "Sibling web-game lane's authored No Mercy moveset names (custom Bannon names on No Mercy clips)",
            'ref': 'Bannon branch muse/web-upgrade (READ-ONLY), assets/moves/moveset_sources.json, no_mercy movesets, `move` field',
            'distinct_names': len(sib_nm_names), 'occurrences': sum(sib_nm_names.values()),
            'status': 'reference only (sibling branch, read-only); 0 collisions',
        },
        'Sibling-WH': {
            'label': None, 'full_name': "Sibling web-game lane's Western Heart (owner originals) moveset names",
            'ref': 'Bannon branch muse/web-upgrade (READ-ONLY), assets/moves/moveset_sources.json, western_heart movesets, `move` field',
            'distinct_names': len(sib_wh_names), 'occurrences': sum(sib_wh_names.values()),
            'status': 'reference only (sibling branch, read-only); 0 collisions',
        },
        'KoC2': {
            'label': 'KoC2', 'full_name': 'King of Colosseum II (PS2)',
            'distinct_names': 0, 'occurrences': 0,
            'note': '271 slots decoded; the move-name location in the game data is still unknown (2026-11-19) — nothing to name yet. The rule applies when names land.',
            'status': 'no names yet',
        },
        'WMXIX': {
            'label': 'WMXIX', 'full_name': 'WWE WrestleMania XIX (GameCube, 2003)',
            'ref': 'Bannon PR #126, assets/moves/wmxix/clips.json',
            'distinct_names': 0, 'occurrences': 0,
            'note': '1,905 clips, 0 assigned move names (clips_assigned_move_name: 0, verified 2026-11-19). The rule applies when W7 assigns names.',
            'status': 'no names yet',
        },
    },
    'totals': {
        'distinct_names_universe': len(allnames),
        'colliding_names': len(collisions),
        'collisions_by_combination': {
            'No Mercy + VPW2': 101, '2K + No Mercy': 16,
            '2K + No Mercy + VPW2': 14, '2K + VPW2': 7,
            'No Mercy + Tekken + VPW2': 2, 'Tekken + VPW2': 2,
            'No Mercy + Tekken': 1,
        },
    },
    'collisions': coll_out,
    'names': names,
    'position_rows_2k': {
        'note': 'The 2K DataTable has 6 Position rows, not moves. None of their names collide, so they stay bare.',
        'rows': [dt_pos[n] for n in sorted(dt_pos)],
    },
    'within_source_flags': {
        'note': ('Same name + same clip = the same move in two slots (one library '
                 'entry, no action). Same name + DIFFERENT clip within one source '
                 'is flagged here for Mars to rule on — NO disambiguator invented.'),
        'VPW2': {
            'note': ('95 names map to 2+ clips. 85 differ by category (same name, '
                     'different position/context — expected: the anim varies by slot). '
                     '10 share one category+slot; 8 of those partition by wrestler '
                     '(per-wrestler versions); 2 are same-wrestler same-slot: '
                     '"step jab" (Ogawa) and "vader hammer" (Vader). 394 '
                     'per-wrestler same-name-multi-clip cases overall — the pattern '
                     'is systematic in VPW2, not rare.'),
            'names': vpw2_flags,
        },
        'No Mercy': {
            'note': ('209 names map to 2+ anim_ids in the move table (same name in '
                     'different menu categories). No Mercy is not wired yet; flagged '
                     'for when it lands.'),
            'names': nm_flags,
        },
    },
    'near_misses': {
        'note': ('Same move modulo zero-padding of a trailing number. Display '
                 'strings differ, so no collision today and no parenthetical '
                 'added; flagged for Mars to rule whether padding-insensitive '
                 'matching should apply.'),
        'stomp 1': {'VPW2': 'Stomp 1', 'No Mercy': 'Stomp 01'},
        'stomp 2': {'VPW2': 'Stomp 2', 'No Mercy': 'Stomp 02'},
    },
}

outdir = os.path.join(D, 'edited/index')
os.makedirs(outdir, exist_ok=True)
out = os.path.join(outdir, 'move_name_index.json')
with open(out, 'w', encoding='utf-8') as f:
    json.dump(index, f, indent=1, ensure_ascii=False)
    f.write('\n')
print(f'index written: {out} ({os.path.getsize(out)} bytes)')
print(f'names: {len(names)}, collisions: {len(collisions)}')
# sanity: verify the by-combination counts match the computed collisions
import itertools
bc = collections.Counter(tuple(sorted(v)) for v in collisions.values())
print('computed by-combination:', dict(bc))
