import json
from collections import Counter

rows = json.load(open('dcs_dialogue_resolved.json'))
# no-f3 breakdown for the final set
nodialog = [r for r in rows if 'dialogue' not in r]
kinds = Counter()
real_missing = []
for r in nodialog:
    p = r['play']
    if 'PLACEHOLDER' in p: kinds['placeholder'] += 1
    elif 'CUSTOM' in p: kinds['custom'] += 1
    elif 'SFX' in p: kinds['sfx'] += 1
    elif 'SILENCE' in p: kinds['silence'] += 1
    else:
        kinds['real_line_no_pointer'] += 1
        real_missing.append(p)
print('no-dialogue breakdown:', dict(kinds))
print('real lines without a pointer:', real_missing)

# speakers: count distinct
print('distinct speakers:', len(set(r['speaker'] for r in rows if r.get('speaker') is not None)))
print('files:', len(set(r['file'] for r in rows)))

out = {
    '_meta': {
        'source': 'WWE 2K26 v1.06 The Island DCS (.jsfb) files decoded by PR #226 (muse/island-jsfb-content @ ee88f9df); dialogue text from PR #227 ENG_Orion.sdb (muse/sdb-decrypted-strings @ 6f97f9e2)',
        'built': '2026-11-21',
        'built_by': 'bannon-sdb-namepass lane',
        'purpose': 'The Island dialogue words, joined onto the decoded DCS cutscene rows for God Within. PR #226 decoded the DCS files but found no dialogue text in them — the words live in ENG_Orion.sdb.',
        'join': 'DCS node f12.f3 (u32) IS the ENG_Orion SDB string id. Proven: every row carrying f3 resolves to real dialogue in ENG_Orion, and none of those ids exist in the main ENG.sdb — the Orion DBs are a separate string space for Island content.',
        'totals': {
            'dcs_files_decoded': 247,
            'dcs_files_with_play_rows': len(set(r['file'] for r in rows)),
            'play_rows': len(rows),
            'rows_with_dialogue': sum(1 for r in rows if 'dialogue' in r),
            'rows_without_dialogue': len(nodialog),
            'distinct_sdb_ids': len(set(r['f3'] for r in rows if r.get('f3'))),
            'distinct_dialogue_texts': len(set(r['dialogue'] for r in rows if 'dialogue' in r)),
            'dialogue_source': 'ENG_Orion.sdb (100% of resolved rows; 0 from main ENG.sdb)',
            'without_dialogue_breakdown': dict(kinds),
            'real_lines_without_pointer': real_missing,
        },
        'fields': {
            'file': 'source DCS .jsfb file (decoded JSON name)',
            'play': 'Play_ node name (cutscene line identifier)',
            'f3': 'ENG_Orion SDB string id (null when the row carries no dialogue pointer)',
            'speaker': 'speaker id (u16, from the DCS node; speaker names live in PR #226 characters.json where known)',
            'dialogue': 'the spoken line, verbatim from ENG_Orion.sdb',
            'dialogue_source': 'which SDB held the text',
            'rec_f0': 'parent DCS record id (u32)',
            'f0f2/f0f3/f0f10': 'u64 hashes from the DCS node (proven NOT per-line hashes; f0f2 is shared across different lines)',
        },
    },
    'rows': rows,
}
with open('dialogue-dcs.json', 'w') as f:
    json.dump(out, f)
import os
print('wrote dialogue-dcs.json:', os.path.getsize('dialogue-dcs.json'), 'bytes')
# sample
for r in rows:
    if 'dialogue' in r and 'CODY' in r['play']:
        print('SAMPLE:', r['play'], '->', repr(r['dialogue'])[:150])
        break
