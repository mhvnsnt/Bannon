"""Build Bannon-side refs (moveset_sources + move_clip_map) and naming-rule
display names for all 175 DT moves."""
import json, re
from collections import defaultdict

def norm(s):
    return re.sub(r'[^a-z0-9]+', '', (s or '').lower())

dt = json.load(open('DT_BannonMoves_2K.json'))
POS = {'irish_whip','strong_irish_whip','collar_and_elbow_lockup','toss_from_ring','roll_into_ring','apron_drag_out'}
moves = {k: v for k, v in dt.items() if k not in POS}

# --- Bannon-side refs: moveset_sources.json (muse/web-upgrade) ---
ms = json.load(open('moveset_sources.json'))
lib_by_norm = defaultdict(list)
for wname, w in ms['wrestlers'].items():
    for setname, s in w.get('movesets', {}).items():
        for mv in s.get('moves', []):
            lm = mv.get('library_move')
            if lm:
                lib_by_norm[norm(lm)].append({
                    'wrestler': wname, 'moveset': setname,
                    'slot': mv.get('slot'), 'move': mv.get('move'),
                    'library_move': lm, 'clip': mv.get('clip'),
                    'recv': mv.get('recv'), 'kind': mv.get('kind')})
print('library_move entries:', sum(len(v) for v in lib_by_norm.values()))

# --- Bannon-side refs: move_clip_map.json ---
mcm = json.load(open('move_clip_map.json'))
mcm_by_norm = {}
for name, v in mcm['map'].items():
    mcm_by_norm[norm(name)] = {'display_name': name, **v}
print('move_clip_map entries:', len(mcm_by_norm))

# --- Naming-rule inputs: VPW2 + No Mercy name sets ---
vpw2 = json.load(open('moveset_sources_vpw2.json'))
vpw2_names = set()
def collect_names(o):
    if isinstance(o, dict):
        for k, v in o.items():
            if k in ('library_move', 'move', 'name') and isinstance(v, str) and v:
                vpw2_names.add(v)
            collect_names(v)
    elif isinstance(o, list):
        for v in o:
            collect_names(v)
collect_names(vpw2)
nm = json.load(open('moves-nm.json'))
nm_names = set()
for f in nm.get('files', []):
    for e in f.get('entries', []):
        if e.get('name'):
            nm_names.add(e['name'])
vpw2_norm = {norm(n): n for n in vpw2_names}
nm_norm = {norm(n): n for n in nm_names}
print('VPW2 distinct names:', len(vpw2_names), '| NM distinct names:', len(nm_names))

# --- matched-move base names (2K19 motion names) ---
p5 = json.load(open('primaries.json'))
p4 = json.load(open('primaries_fourth.json'))
p6 = json.load(open('primaries_fifth.json'))
base_name = {}
for _p in (p5, p4, p6):
    for mid, p in _p.items():
        if p.get('primary'):
            base_name[mid] = p['primary_name']

refs, naming = {}, {}
for mid, row in sorted(moves.items()):
    disp = row.get('DisplayName') or mid
    # Bannon refs
    lib = lib_by_norm.get(norm(disp), [])
    mcm_entry = mcm_by_norm.get(norm(disp))
    refs[mid] = {
        'library_move_refs': lib,
        'move_clip_map': mcm_entry,
        'status': 'wired' if lib else ('mapped' if mcm_entry else 'none'),
    }
    # naming
    base = base_name.get(mid) or disp
    bn = norm(base)
    collides = []
    if bn in vpw2_norm:
        collides.append({'source': 'VPW2', 'name': vpw2_norm[bn]})
    if bn in nm_norm:
        collides.append({'source': 'No Mercy', 'name': nm_norm[bn]})
    if mid in base_name and collides:
        display = f"{base} (2K19)"
    else:
        display = base
    naming[mid] = {'base_name': base, 'display_name': display,
                   'is_2k19_match': mid in base_name,
                   'collisions': collides}
json.dump(refs, open('bannon_refs.json', 'w'), indent=1)
json.dump(naming, open('naming.json', 'w'), indent=1)
print()
print('Bannon wired (library_move):', sum(1 for v in refs.values() if v['status'] == 'wired'))
print('Bannon mapped (move_clip_map only):', sum(1 for v in refs.values() if v['status'] == 'mapped'))
print('Bannon none:', sum(1 for v in refs.values() if v['status'] == 'none'))
print('display names with (2K19):', sum(1 for v in naming.values() if '(2K19)' in v['display_name']))
for mid, v in sorted(naming.items()):
    if '(2K19)' in v['display_name']:
        print('  ', mid, '->', v['display_name'], '| collides:', v['collisions'])
print()
print('gap moves with VPW2/NM collisions (for N1):')
for mid, v in sorted(naming.items()):
    if not v['is_2k19_match'] and v['collisions']:
        print('  ', mid, '->', v['base_name'], '| collides:', v['collisions'])
print()
print('library_move refs that did NOT match any DT move:')
dt_norms = {norm(r.get('DisplayName') or k) for k, r in moves.items()}
for n, entries in sorted(lib_by_norm.items()):
    if n not in dt_norms:
        print('  ', entries[0]['library_move'], entries[0]['wrestler'])
