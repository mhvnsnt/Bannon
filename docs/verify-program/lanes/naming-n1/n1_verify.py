#!/usr/bin/env python3
"""N1 verify: edited files parse; diffs are only the intended lines;
base name fields unchanged; collision recount across the wired set = 0.
"""
import json, glob, os, re, difflib, collections

L = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/naming-n1')
D = os.path.join(L, 'data')
E = os.path.join(D, 'edited')
ok = True

def check(cond, msg):
    global ok
    print(('PASS  ' if cond else 'FAIL  ') + msg)
    if not cond:
        ok = False

def norm(s):
    return re.sub(r'\s+', ' ', s.strip()).casefold()

# ---------- 1. All edited JSON parses ----------
n_parsed = 0
for f in glob.glob(os.path.join(E, 'vpw2/**/*.json'), recursive=True):
    json.load(open(f, encoding='utf-8')); n_parsed += 1
json.load(open(os.path.join(E, 'm2/DT_BannonMoves_2K.json'), encoding='utf-8')); n_parsed += 1
json.load(open(os.path.join(E, 'index/move_name_index.json'), encoding='utf-8')); n_parsed += 1
check(n_parsed == 103, f'all edited JSON parses ({n_parsed} files)')

# ---------- 2. Diff discipline (linear checks; difflib is too slow on the registry) ----------
def pure_insertion_check(orig_path, edit_path, inserted_pred):
    """Edited file must equal original with only inserted lines, each matching
    inserted_pred. Returns (ok, n_inserted)."""
    with open(orig_path, encoding='utf-8') as f:
        orig = f.read().split('\n')
    with open(edit_path, encoding='utf-8') as f:
        edit = f.read().split('\n')
    oi = 0
    inserted = 0
    for ln in edit:
        if oi < len(orig) and ln == orig[oi]:
            oi += 1
        else:
            if not inserted_pred(ln):
                return False, inserted
            inserted += 1
    return oi == len(orig), inserted

# Per-wrestler: only added display_name lines
bad = []
added_total = 0
for f in sorted(glob.glob(os.path.join(D, 'vpw2/assets/moves/vpw2/*.json'))):
    base = os.path.basename(f)
    if base in ('moveset_sources_vpw2.json', 'vpw2_slot_map.json', 'vpw2_roster.json'):
        continue
    okf, n = pure_insertion_check(
        f, os.path.join(E, 'vpw2/assets/moves/vpw2', base),
        lambda ln: '"display_name":' in ln)
    added_total += n
    if not okf:
        bad.append(base)
check(not bad, f'per-wrestler diffs are only added display_name lines ({added_total} added)')
check(added_total == 2574, f'per-wrestler added lines = 2574 (got {added_total})')

# Registry: only added display_name lines
okf, n = pure_insertion_check(
    os.path.join(D, 'vpw2/assets/moves/vpw2/moveset_sources_vpw2.json'),
    os.path.join(E, 'vpw2/assets/moves/vpw2/moveset_sources_vpw2.json'),
    lambda ln: '"display_name":' in ln)
check(okf and n == 2574, f'registry diff = 2574 added display_name lines, 0 other changes (got {n}, pure={okf})')

# DT: line-by-line; only DisplayName value changes, 37 lines
with open(os.path.join(D, 'm2/DT_BannonMoves_2K.json'), encoding='utf-8') as f:
    olines = f.read().split('\n')
with open(os.path.join(E, 'm2/DT_BannonMoves_2K.json'), encoding='utf-8') as f:
    elines = f.read().split('\n')
check(len(olines) == len(elines), 'DT line count unchanged')
diff_pairs = [(a, b) for a, b in zip(olines, elines) if a != b]
check(len(diff_pairs) == 37 and
      all('"DisplayName":' in a and '"DisplayName":' in b for a, b in diff_pairs),
      f'DT diff = 37 DisplayName lines changed (got {len(diff_pairs)})')
check(all(b.endswith('(2K)",') for a, b in diff_pairs),
      'all new DT DisplayNames end with (2K)')

# README: only added lines (small file; difflib fine)
def diff_lines(a, b):
    return list(difflib.unified_diff(a.split('\n'), b.split('\n'), lineterm=''))
orig = open(os.path.join(D, 'vpw2/assets/moves/vpw2/README.md'), encoding='utf-8').read()
edit = open(os.path.join(E, 'vpw2/assets/moves/vpw2/README.md'), encoding='utf-8').read()
d = diff_lines(orig, edit)
dels = [ln for ln in d if ln.startswith('-') and not ln.startswith('---')]
check(len(dels) == 0, 'README diff = additions only (0 deletions)')

# Unchanged files byte-identical
for rel in ('assets/moves/vpw2/vpw2_slot_map.json', 'assets/moves/vpw2/vpw2_roster.json',
            'tools/moves/build_vpw2_movesets.py'):
    a = open(os.path.join(D, 'vpw2', rel), 'rb').read()
    b = open(os.path.join(E, 'vpw2', rel), 'rb').read()
    check(a == b, f'untouched file byte-identical: {rel}')

# ---------- 3. Base fields unchanged ----------
def vpw2_moves(path):
    d = json.load(open(path, encoding='utf-8'))
    return [(m.get('move_name'), m.get('clip'), m.get('move_id')) for m in d.get('moves', [])]

base_ok = True
for f in sorted(glob.glob(os.path.join(D, 'vpw2/assets/moves/vpw2/*.json'))):
    base = os.path.basename(f)
    if base in ('moveset_sources_vpw2.json', 'vpw2_slot_map.json', 'vpw2_roster.json'):
        continue
    if vpw2_moves(f) != vpw2_moves(os.path.join(E, 'vpw2/assets/moves/vpw2', base)):
        base_ok = False; print('  BASE CHANGED', base)
check(base_ok, 'per-wrestler move_name/clip/move_id unchanged')
# Registry base fields
ro = json.load(open(os.path.join(D, 'vpw2/assets/moves/vpw2/moveset_sources_vpw2.json'), encoding='utf-8'))
re_ = json.load(open(os.path.join(E, 'vpw2/assets/moves/vpw2/moveset_sources_vpw2.json'), encoding='utf-8'))
def reg_moves(r):
    out = []
    for w, wd in r['wrestlers'].items():
        for m in wd['movesets']['vpw2']['moves']:
            m2 = dict(m); m2.pop('display_name', None)
            out.append((w, json.dumps(m2, sort_keys=True)))
    return out
check(reg_moves(ro) == reg_moves(re_), 'registry moves unchanged apart from display_name')
# DT base fields (everything except DisplayName)
dto = json.load(open(os.path.join(D, 'm2/DT_BannonMoves_2K.json'), encoding='utf-8'))
dte = json.load(open(os.path.join(E, 'm2/DT_BannonMoves_2K.json'), encoding='utf-8'))
dt_base_ok = True
for k in dto:
    a = dict(dto[k]); b = dict(dte[k])
    a.pop('DisplayName'); b.pop('DisplayName')
    if a != b:
        dt_base_ok = False; print('  DT BASE CHANGED', k)
check(dt_base_ok, 'DT rows unchanged apart from DisplayName')
check(set(dto.keys()) == set(dte.keys()), 'DT row keys unchanged')

# Registry <-> per-wrestler display_name consistency
def disp_counter_per_wrestler():
    c = collections.Counter()
    for f in sorted(glob.glob(os.path.join(E, 'vpw2/assets/moves/vpw2/*.json'))):
        base = os.path.basename(f)
        if base in ('moveset_sources_vpw2.json', 'vpw2_slot_map.json', 'vpw2_roster.json'):
            continue
        d = json.load(open(f, encoding='utf-8'))
        for m in d.get('moves', []):
            if m.get('display_name'):
                c[m['display_name']] += 1
    return c
def disp_counter_registry():
    c = collections.Counter()
    for w, wd in re_['wrestlers'].items():
        for m in wd['movesets']['vpw2']['moves']:
            if m.get('display_name'):
                c[m['display_name']] += 1
    return c
check(disp_counter_per_wrestler() == disp_counter_registry(),
      'registry display_name multiset == per-wrestler display_name multiset')

# ---------- 4. Collision recount on EFFECTIVE display names ----------
coll = json.load(open(os.path.join(D, 'collisions.json')))
COLLIDING = set(coll['collisions'].keys())

eff = collections.defaultdict(set)  # display-norm -> sources
# VPW2 edited
for f in sorted(glob.glob(os.path.join(E, 'vpw2/assets/moves/vpw2/*.json'))):
    base = os.path.basename(f)
    if base in ('moveset_sources_vpw2.json', 'vpw2_slot_map.json', 'vpw2_roster.json'):
        continue
    d = json.load(open(f, encoding='utf-8'))
    for m in d.get('moves', []):
        nm = m.get('display_name') or m.get('move_name')
        if nm and nm.strip():
            eff[norm(nm)].add('VPW2')
# DT edited
for k, r in dte.items():
    if r.get('DisplayName'):
        eff[norm(r['DisplayName'])].add('2K')
# Sibling file as-is (read-only)
t = json.load(open(os.path.join(D, 'tekken/moveset_sources.json'), encoding='utf-8'))
for w in t['wrestlers'].values():
    for mk, md in w.get('movesets', {}).items():
        for m in md.get('moves', []):
            n = m.get('name') if mk.startswith('tekken') else m.get('move')
            if n and n.strip():
                eff[norm(n)].add('Tekken' if mk.startswith('tekken') else mk)
# NM future display names (what they will be when wired)
nm = json.load(open(os.path.expanduser(
    '~/workspace/bannon-verify-and-complete/lanes/moves-m2/work/moves-nm.json')))
for f in nm['files']:
    for e in f.get('entries', []):
        n = e.get('name')
        if n and n.strip() and n != 'None':
            disp = n + ' (No Mercy)' if norm(n) in COLLIDING else n
            eff[norm(disp)].add('No Mercy')
remaining = {n: s for n, s in eff.items() if len(s) >= 2}
check(len(remaining) == 0, f'collision recount across wired+future display names = 0 (got {len(remaining)})')
for n, s in sorted(remaining.items()):
    print('  REMAINING', n, sorted(s))

# ---------- 5. Index self-consistency ----------
idx = json.load(open(os.path.join(E, 'index/move_name_index.json'), encoding='utf-8'))
check(set(idx['collisions'].keys()) == COLLIDING, 'index collision keys match computed set')
check(len(idx['names']) == 2876, 'index universe = 2876 names')

print()
print('ALL CHECKS PASSED' if ok else 'CHECKS FAILED')
raise SystemExit(0 if ok else 1)
