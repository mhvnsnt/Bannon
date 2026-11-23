#!/usr/bin/env python3
"""Apply the pin plan (pin_preview.json) to copies of the 7 creator files.

Writes creator-v5/wrestlers/<id>.json (compact, converter-identical format)
+ creator-v5/roster.json (updated slots_n/unslotted_n + recomputed meta,
exactly as build_data_v2.py computes it) + apply_log.json.

Does NOT touch the live creator data in moveset-creator-v2/app/data/ — the
updated files are pushed to the repo from here (branch + PR).

Unslotted maintenance (converter semantics):
  - a pinned move that was in unslotted is removed from unslotted;
  - a displaced move that is no longer in any slot is added to unslotted.
fin/sig are NOT changed: no finisher vector exists in the decoded 2K26
data (f1/f3/f5/f6 hold no move IDs; f2 is the 36 combo moves), so the
finisher/signature designations stay as the fill built them (own-game
identity). The finisher-BLOCK slots now carry the real 2K26 moves.
"""
import json
import os
import re

W = '/home/hatch/workspace/moveset-variants'
CREATOR = '/home/hatch/workspace/moveset-creator-v2/app/data'
OUT = W + '/creator-v5'
os.makedirs(OUT + '/wrestlers', exist_ok=True)

lib = json.load(open(CREATOR + '/library.json'))['moves']
plan = json.load(open(W + '/pin_preview.json'))['plan']
roster = json.load(open(CREATOR + '/roster.json'))

def base_name(n):
    n = (n or '').strip()
    n = re.sub(r"\s+'?\d+$", '', n)
    return n.lower()

log = []
tot_before = tot_after = 0
for slug, p in sorted(plan.items()):
    src = json.load(open(f'{CREATOR}/wrestlers/{slug}.json'))
    slots = {int(k): v for k, v in src['slots'].items()}
    unslotted = list(src.get('unslotted', []))
    n_before = len(slots)
    tot_before += n_before
    applied = []
    warnings = []
    displaced = []
    for pin in p['pins']:
        if not pin['action'].startswith('PIN'):
            continue
        s, lid = pin['slot'], pin['library_id']
        real_name = pin.get('name') or ''
        lib_name = lib[lid]['n'] if lid in lib else '?MISSING?'
        if base_name(real_name) != base_name(lib_name):
            warnings.append(
                f"slot {s}: real {real_name!r} vs library {lib_name!r} "
                f"(mid {pin['mid']}, {lid})")
        old = slots.get(s)
        if old is not None and old != lid:
            displaced.append(old)
        slots[s] = lid
        applied.append({'slot': s, 'mid': pin['mid'], 'name': real_name,
                        'library_id': lid, 'action': pin['action'],
                        'replaces': old})
    # unslotted maintenance
    slotted_now = set(slots.values())
    unsl_set = set(unslotted)
    for a in applied:
        if a['library_id'] in unsl_set:
            unslotted.remove(a['library_id'])
            unsl_set.discard(a['library_id'])
    for d in displaced:
        if d not in slotted_now and d not in unsl_set:
            unslotted.append(d)
            unsl_set.add(d)
    out = {'id': slug,
           'slots': {str(k): v for k, v in sorted(slots.items())},
           'unslotted': unslotted}
    with open(f'{OUT}/wrestlers/{slug}.json', 'w') as fh:
        json.dump(out, fh, separators=(',', ':'))
    tot_after += len(slots)
    log.append({'wrestler': slug, 'char_id_2k26': p['char_id'],
                'pins_applied': len(applied),
                'slots_before': n_before, 'slots_after': len(slots),
                'unslotted_before': len(src.get('unslotted', [])),
                'unslotted_after': len(unslotted),
                'warnings': warnings, 'pins': applied})
    print(f"{slug}: {len(applied)} pins | slots {n_before} -> {len(slots)} "
          f"| unslotted {len(src.get('unslotted', []))} -> {len(unslotted)}"
          + (f" | WARNINGS: {warnings}" if warnings else ""))

# ---- roster.json: update the 7 entries + recompute meta (converter math) ----
by_id = {l['wrestler']: l for l in log}
slot_counts = []
total_slotted = total_unslotted = 0
clip_linked_slots = 0
for w in roster['wrestlers']:
    wid = w['id']
    if wid in by_id:
        path = f'{OUT}/wrestlers/{wid}.json'
    else:
        path = f'{CREATOR}/wrestlers/{wid}.json'
    d = json.load(open(path))
    n = len(d['slots'])
    slot_counts.append(n)
    total_slotted += n
    total_unslotted += len(d.get('unslotted', []))
    clip_linked_slots += sum(
        1 for mid in d['slots'].values() if lib.get(mid, {}).get('clip'))
    if wid in by_id:
        w['slots_n'] = n
        w['unslotted_n'] = len(d.get('unslotted', []))

old_meta = roster['meta']['counts']
roster['meta']['counts'] = {
    'wrestlers': len(roster['wrestlers']),
    'moves_total': len(lib),
    'moves_in_movesets': total_slotted + total_unslotted,
    'slots_total': 358,
    'slots_filled': total_slotted,
    'slots_min': min(slot_counts),
    'slots_max': max(slot_counts),
    'system_slots': old_meta['system_slots'],
    'clip_linked_moves': sum(1 for m in lib.values() if m.get('clip')),
    'clip_linked_slots': clip_linked_slots,
}
roster['meta']['source'] = (
    'moveset-fill (fill_movesets.py) run #4 + move-variants pinning pass '
    '(2026-11-21): 193 real 2K26 moves pinned into 7 wrestlers with 2K26 '
    'counterparts; 209 wrestlers at '
    f"{min(slot_counts)}-{max(slot_counts)}/358")
roster['meta']['built'] = '2026-11-21'
with open(OUT + '/roster.json', 'w') as fh:
    json.dump(roster, fh, separators=(',', ':'))
json.dump(log, open(W + '/apply_log.json', 'w'), indent=1)

print(f"\nTOTAL pins applied: {sum(l['pins_applied'] for l in log)}")
print(f"7 wrestlers: slots {tot_before} -> {tot_after} "
      f"(+{tot_after - tot_before})")
print(f"ALL 209: slots_filled {old_meta['slots_filled']} -> {total_slotted} "
      f"(+{total_slotted - old_meta['slots_filled']})")
print(f"moves_in_movesets {old_meta['moves_in_movesets']} -> "
      f"{total_slotted + total_unslotted} "
      f"(+{total_slotted + total_unslotted - old_meta['moves_in_movesets']})")
print(f"clip_linked_slots {old_meta['clip_linked_slots']} -> "
      f"{clip_linked_slots} ({clip_linked_slots - old_meta['clip_linked_slots']:+d})")
print(f"slots range {old_meta['slots_min']}-{old_meta['slots_max']} -> "
      f"{min(slot_counts)}-{max(slot_counts)}")
print(f"moves_total {old_meta['moves_total']} -> {len(lib)} (unchanged: "
      f"0 library additions)")
