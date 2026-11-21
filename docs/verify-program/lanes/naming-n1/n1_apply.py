#!/usr/bin/env python3
"""N1 apply: add display_name parentheticals (text-level insertion).
Edits COPIES under data/edited/ — originals in data/ stay pristine for diffing.
- VPW2 per-wrestler: insert "display_name": "<name> (VPW2)" after "move_name".
- VPW2 registry: insert "display_name": "<name> (VPW2)" after "move".
- 2K DT: replace DisplayName value with "<name> (2K)" for colliding rows.
  (DT has no move_name field: MoveID is the untouched identity, DisplayName
  is already the display field — the parenthetical is presentation.)
- VPW2 README: add a short Display-names section.
"""
import json, glob, os, re, shutil

L = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/naming-n1')
D = os.path.join(L, 'data')
E = os.path.join(D, 'edited')

def norm(s):
    return re.sub(r'\s+', ' ', s.strip()).casefold()

coll = json.load(open(os.path.join(D, 'collisions.json')))
COLLIDING = set(coll['collisions'].keys())
print(f'colliding names: {len(COLLIDING)}')

# Fresh copies
if os.path.exists(E):
    shutil.rmtree(E)
os.makedirs(os.path.join(E, 'vpw2'), exist_ok=True)
os.makedirs(os.path.join(E, 'm2'), exist_ok=True)
shutil.copytree(os.path.join(D, 'vpw2'), os.path.join(E, 'vpw2'), dirs_exist_ok=True)
shutil.copy2(os.path.join(D, 'm2/DT_BannonMoves_2K.json'),
             os.path.join(E, 'm2/DT_BannonMoves_2K.json'))

def insert_display_after_key(path, key, label):
    """Insert "display_name" lines after "<key>": "<name>", lines where the
    name collides. Returns (inserted, total_named_lines, total_key_lines)."""
    with open(path, encoding='utf-8') as f:
        lines = f.read().split('\n')
    out = []
    inserted = 0
    named = 0
    keylines = 0
    pat = re.compile(r'^(\s*)"' + re.escape(key) + r'": (.*)$')
    for line in lines:
        m = pat.match(line)
        if not m:
            out.append(line)
            continue
        keylines += 1
        indent, rest = m.group(1), m.group(2)
        has_comma = rest.endswith(',')
        val_src = rest[:-1] if has_comma else rest
        try:
            val = json.loads(val_src)
        except Exception:
            out.append(line)
            continue
        if not isinstance(val, str) or not val.strip():
            out.append(line)
            continue
        named += 1
        if norm(val) not in COLLIDING:
            out.append(line)
            continue
        disp = json.dumps(val + f' ({label})', ensure_ascii=False)
        if has_comma:
            out.append(line)
            out.append(f'{indent}"display_name": {disp},')
        else:
            out.append(line + ',')
            out.append(f'{indent}"display_name": {disp}')
        inserted += 1
    with open(path, 'w', encoding='utf-8') as f:
        f.write('\n'.join(out))
    return inserted, named, keylines

# ---- VPW2 per-wrestler files ----
tot_ins = tot_named = tot_key = 0
files = sorted(glob.glob(os.path.join(E, 'vpw2/assets/moves/vpw2/*.json')))
files = [f for f in files if os.path.basename(f) not in (
    'moveset_sources_vpw2.json', 'vpw2_slot_map.json', 'vpw2_roster.json')]
per_file = {}
for f in files:
    ins, named, key = insert_display_after_key(f, 'move_name', 'VPW2')
    per_file[os.path.basename(f)] = ins
    tot_ins += ins
    tot_named += named
    tot_key += key
print(f'VPW2 per-wrestler: {tot_ins} display_name inserted, '
      f'{tot_named} named move_name lines, {tot_key} move_name lines total')
print(f'  files changed: {sum(1 for v in per_file.values() if v > 0)} / {len(files)}')

# ---- Registry ----
reg = os.path.join(E, 'vpw2/assets/moves/vpw2/moveset_sources_vpw2.json')
ins, named, key = insert_display_after_key(reg, 'move', 'VPW2')
print(f'REGISTRY: {ins} display_name inserted, {named} named move lines, '
      f'{key} move lines total')

# ---- 2K DT ----
dt_path = os.path.join(E, 'm2/DT_BannonMoves_2K.json')
dt = json.load(open(dt_path, encoding='utf-8'))
collide_rows = {k: r['DisplayName'] for k, r in dt.items()
                if r.get('DisplayName') and norm(r['DisplayName']) in COLLIDING}
print(f'DT colliding rows: {len(collide_rows)}')
with open(dt_path, encoding='utf-8') as f:
    dt_lines = f.read().split('\n')
replaced = 0
for rowkey, old in sorted(collide_rows.items()):
    # Find the MoveID line, then the DisplayName line right after it.
    mid = f'"MoveID": "{rowkey}",'
    idx = next(i for i, ln in enumerate(dt_lines) if mid in ln)
    dln = dt_lines[idx + 1]
    assert '"DisplayName":' in dln, f'DisplayName not after MoveID for {rowkey}'
    assert json.dumps(old, ensure_ascii=False) in dln, f'stale value {rowkey}'
    new = json.dumps(old + ' (2K)', ensure_ascii=False)
    dt_lines[idx + 1] = dln.replace(json.dumps(old, ensure_ascii=False), new, 1)
    replaced += 1
with open(dt_path, 'w', encoding='utf-8') as f:
    f.write('\n'.join(dt_lines))
print(f'DT DisplayName replacements: {replaced}')

# ---- README note ----
readme = os.path.join(E, 'vpw2/assets/moves/vpw2/README.md')
with open(readme, encoding='utf-8') as f:
    text = f.read()
section = '''
## Display names (N1, 2026-11-19)

Mars's rule: moves pulled from other games KEEP their original names.
When the same move name exists in two or more source games, the DISPLAY
name gains the source game in parentheses — e.g. `Chokeslam (VPW2)`.
The base name is never modified: per-wrestler files keep the original
in `move_name`, the registry keeps it in `move`, and the parenthetical
form lives in a NEW `display_name` field right after it. Names unique
to VPW2 stay bare (no `display_name` field at all).

126 VPW2 names collide with No Mercy, the 2K library, and/or Tekken
(2,574 move records carry `display_name` here and in the registry).
The full cross-source index — every name, which sources it appears in,
and which display name each source uses — is
`assets/moves/move_name_index.json` (same branch). Check a new name
there before wiring it in.

Caveat: `tools/moves/build_vpw2_movesets.py` does not yet read the
index, so regenerating from scratch would drop the `display_name`
fields. Until the generator consumes the index, re-run the N1 step
after a regeneration (or keep edits in place).
'''
anchor = '## Wrestler names'
assert anchor in text
text = text.replace(anchor, section.strip('\n') + '\n\n' + anchor, 1)
with open(readme, 'w', encoding='utf-8') as f:
    f.write(text)
print('README section added')

json.dump({'vpw2_per_wrestler_inserted': tot_ins,
           'registry_inserted': ins,
           'dt_replaced': replaced,
           'dt_colliding_rows': sorted(collide_rows.keys())},
          open(os.path.join(D, 'apply_counts.json'), 'w'), indent=1)
print('saved apply_counts.json')
