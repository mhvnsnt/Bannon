import json, re
from collections import defaultdict

# --- name sets for the collision check ---
vpw2 = json.load(open('moveset_sources_vpw2.json'))
vpw2_names = set()
for wk, wv in vpw2['wrestlers'].items():
    for mk, mv in wv.get('movesets', {}).items():
        for m in mv.get('moves', []):
            for f in ('move', 'library_move'):
                if m.get(f):
                    vpw2_names.add(m[f])
print('VPW2 distinct move names:', len(vpw2_names))

nm = json.load(open('moves-nm.json'))
nm_names = set()
for f in nm['files']:
    for e in f['entries']:
        if e.get('name') and e['name'] != 'None':
            nm_names.add(e['name'])
print('NM distinct move names:', len(nm_names))

def norm_full(s):
    return re.sub(r'[^a-z0-9]+', '', s.lower())
def norm_fuzzy(s):
    s = s.lower()
    s = re.sub(r'\s+\d+$', '', s)
    return re.sub(r'[^a-z0-9]+', '', s)

vpw2_norm = {norm_full(n): n for n in vpw2_names}
nm_norm = {norm_full(n): n for n in nm_names}

# --- 2K19 motions ---
m5 = json.load(open('motion_match_v5.json'))
motions = m5['motions']
present = {tuple(k.split('|')): set(tuple(x) for x in v) for k, v in m5['present'].items()}
def has_pair(cat, hx):
    s = present.get((cat, hx), set())
    return any((v, 0) in s and (v, 1) in s for v, _ in s)
name2keys_fuzzy = defaultdict(list)
name2keys_full = defaultdict(list)
for key, m in motions.items():
    if m['name']:
        name2keys_fuzzy[norm_fuzzy(m['name'])].append(key)
        name2keys_full[norm_full(m['name'])].append(key)

# --- second pass: M2's 31 NM-linked moves, NM name -> 2K19 name ---
links = json.load(open('link_report.json'))
print()
print('=== SECOND PASS: NM name -> 2K19 motion ===')
second = {}
if isinstance(links, dict):
    link_list = links.get('links', links)
else:
    link_list = links
print('link_report type:', type(links), list(links.keys())[:8] if isinstance(links, dict) else len(links))
for l in (link_list if isinstance(link_list, list) else []):
    mid = l.get('move_id') or l.get('MoveID')
    nm_name = l.get('nm_move') or l.get('no_mercy_move') or l.get('nm_name')
    if not mid or not nm_name:
        print('  SKIP unparsed link row:', str(l)[:150]); continue
    hits = name2keys_full.get(norm_full(nm_name), [])
    hits_fz = name2keys_fuzzy.get(norm_fuzzy(nm_name), [])
    allhits = sorted(set(hits + hits_fz))
    withpair = [k for k in allhits if has_pair(*k.split('/'))]
    print(f"  {mid}: NM {nm_name!r} -> 2K19: {allhits} (with pair: {withpair})")
    if withpair:
        second[mid] = {'via': 'nm_chain', 'nm_name': nm_name, 'keys': withpair}

# targeted: senton splash / multiple german / german pin / backslide pin / small package / standing armbar
print()
print('=== TARGETED ===')
for q in ['Senton Splash', 'Multiple German Suplex', 'German Suplex Pin',
          'Backslide Pin', 'Small Package', 'Standing Armbar', 'Stone Cold Stunner',
          'Dragon Sleeper Hold', 'Full Nelson Face Drop', 'Guillotine Drop',
          'Reverse Suplex', 'Camel Clutch Hold', 'Figure Four', 'Piledriver',
          'Spinebuster', 'Vertical Suplex', 'Hip Toss', 'Arm Drag', 'Bulldog',
          'Neckbreaker', 'Hurricanrana', 'Moonsault', 'Corkscrew Senton']:
    hits = sorted(set(name2keys_full.get(norm_full(q), []) + name2keys_fuzzy.get(norm_fuzzy(q), [])))
    withpair = [k for k in hits if has_pair(*k.split('/'))]
    print(f"  {q!r}: {hits} (with pair: {withpair})")

json.dump({'vpw2_names': sorted(vpw2_names), 'nm_names': sorted(nm_names),
           'second': second}, open('second_pass.json', 'w'), indent=1)
