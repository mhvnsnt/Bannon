#!/usr/bin/env python3
"""Lane (c): finalize the staged moveset library after decode_patch.py runs.
Adds sources/ (pre-patch dump + patch file) and updates index.json.
Idempotent (safe to re-run after a decode_patch.py regeneration).
"""
import json, os, shutil

WORK = os.path.dirname(os.path.abspath(__file__))
STAGE_LIB = os.path.join(WORK, 'staging', 'movesets')

os.makedirs(os.path.join(STAGE_LIB, 'sources'), exist_ok=True)
shutil.copy('/home/hatch/workspace/bannon-2k26-movesets/out/movesets_raw.json',
            os.path.join(STAGE_LIB, 'sources', 'movesets_raw.json'))
shutil.copy('/home/hatch/workspace/moveset-library-2k/work/vm-data/MoveSetPatch.jsfb',
            os.path.join(STAGE_LIB, 'sources', 'MoveSetPatch.jsfb'))

p = os.path.join(STAGE_LIB, 'index.json')
idx = json.load(open(p))
idx['files']['moveset-patch.json'] = 'MoveSetPatch.jsfb decoded (9 records) + application record (38 slot changes, 2026-11-22 lane (c))'
idx['files']['sources/movesets_raw.json'] = 'Pre-patch CharMoveSetDataTable dump (673 movesets, 5.5MB) — the record the patch applies to'
idx['files']['sources/MoveSetPatch.jsfb'] = "The game's patch file itself (536 bytes)"
idx['sources']['MoveSetPatch.jsfb'] = {'md5': 'f568d7fecadee0c23c3b147c19e9d860', 'records': 9,
    'path': 'bakedfile02/Roster/MoveSetPatch.jsfb',
    'note': 'Conditional patch folded into the moveset files 2026-11-22 (lane (c)); see moveset-patch.json'}
idx['moveset_patch'] = {'applied': '2026-11-22', 'records': 9, 'slot_changes': 38,
    'files_changed': 38, 'skipped_records': 3,
    'note': 'Conditional patch: a slot changes only when its current move equals the record expected move. The three slot-34 records did not apply (currents moved on). Wildcard record (no charId) applied to 33 wrestlers at slot 181.'}
idx['gaps']['G4_clip_linkage'] = 'CLOSED 2026-11-21/22: move->clip linkage landed (assets/moves/2k26/move-clip-linkage.json, 932 verified moves) + 97 decoded AnimIT clips (PR #231) + retargeter (PR #307).'
idx['landed'] = '2026-11-22, full-2K26-pull lane (c): full library + src/data/moveset2k26.ts + MovesetBrowser 2K26 panel (PR vs muse/web-upgrade)'
json.dump(idx, open(p, 'w'), indent=1)
print('library finalized:', STAGE_LIB)
