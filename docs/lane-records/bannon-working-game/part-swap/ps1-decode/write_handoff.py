#!/usr/bin/env python3
"""PS-1: write HANDOFF-HASHES.md (144 unresolved morph hashes + match procedure)."""
import json

WD = '/home/hatch/workspace/bannon-working-game/part-swap/ps1-decode'
targets = json.load(open(f'{WD}/hash_targets.json'))['targets']

lines = []
lines.append('# BODY_MORPH HASH HANDOFF — for the (k2) bf03 lane and the full-pull bf100/fg-02 work')
lines.append('')
lines.append('Lane PS-1, 2026-11-23. 144 unresolved u64 hashes from the 2K26 CAS body-morph system.')
lines.append('Each hash is most likely the FNV-1a-64 of the lowercase native path of the file that')
lines.append('holds that morph target\'s geometry (proven: the CAK catalog hash IS FNV-1a-64 of the')
lines.append('lowercase native path — PS-1 REPORT.md section 4). Match procedure: compute the catalog hash')
lines.append('for every entry in a newly produced CAK catalog and look these values up directly.')
lines.append('Both byte orientations were already checked against bf01/bf02/bf03/bf50/bf52 — 0 hits.')
lines.append('')
lines.append('## How to use')
lines.append('1. When a new CAK catalog lands (bf100, fg-02, bf04-bf99, bf03 re-extract), load its')
lines.append('   entries and compare each entry hash field against the list below (exact string match).')
lines.append('2. On a hit, extract that entry and hand the file to the PS-4 lane with the')
lines.append('   region + channel index from the Source column.')
lines.append('3. If a catalog has NO hash field, compute FNV-1a-64(lowercase(nativeName)) per entry')
lines.append('   and compare. (FNV-1a-64: offset 0xcbf29ce484222325, prime 0x100000001b3.)')
lines.append('4. Do NOT re-run the 57,788-candidate name brute force — PS-1 already did (0 hits).')
lines.append('   New candidates should come from real catalog paths, not guesses.')
lines.append('')
lines.append('## Status by CAK (proven by PS-1)')
lines.append('- bakedfile01 (41,298 entries): 0 hits. Only morph files are the 25 pointer files.')
lines.append('- bakedfile02 (197 entries): 0 hits.')
lines.append('- bakedfile03 (full 7,800-entry catalog): 0 hits, 0 morph-named entries. (k2) lane:')
lines.append('  extraction will NOT resolve these hashes — the catalog already lists every bf03 file.')
lines.append('- bakedfile50 (89), bakedfile52 (2,515): 0 hits.')
lines.append('- jtable f13 hashes (14,404 catalog + 165 BODY/HEAD_TYPE): 0 hits.')
lines.append('- bf100 / fg-02 / bf04-bf99 (except 50/52): NO LOCAL CATALOG — the remaining candidates.')
lines.append('')
lines.append('## The 144 hashes')
lines.append('')
lines.append('| Hash (u64, big-endian hex) | Source | Region | Channel (f2-2) |')
lines.append('|---|---|---|---|')
region_order = ['Arms', 'Arms_Lower', 'Arms_Upper', 'Back', 'Buttocks', 'Chest',
                'Legs', 'Legs_Lower', 'Legs_Upper', 'Neck', 'Shoulders', 'Stomach']
rows = []
for h, srcs in sorted(targets.items()):
    s = srcs[0]
    if 'BodyMorphTypes' in s:
        rows.append((h, s, 'BodyMorphTypes', '--'))
    else:
        region = s.split('/')[0]
        ch = s.split('[')[1].rstrip(']')
        rows.append((h, s, region, ch))

def key(r):
    if r[2] == 'BodyMorphTypes':
        return (99, r[1])
    return (region_order.index(r[2]), int(r[3]))

for h, s, region, ch in sorted(rows, key=key):
    lines.append('| `' + h + '` | ' + s + ' | ' + region + ' | ' + ch + ' |')
open(f'{WD}/HANDOFF-HASHES.md', 'w').write('\n'.join(lines) + '\n')
print('wrote HANDOFF-HASHES.md with', len(rows), 'hashes')
