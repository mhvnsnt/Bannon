#!/usr/bin/env python3
"""Write per-model REASSEMBLY.md files for the chunked proof-set GLBs.

Verifies each model's chunks reassemble to the recorded SHA-256 first.
"""
import hashlib
import os

HERE = os.path.dirname(os.path.abspath(__file__))
MODELS = {
    'cain_elias': 'd6b434b0295b73a84371e3644e6fe2aa4452080713947e0d5e2a9ac83e9d8618',
    'kinpo': 'df711ea5bb01078d555f6f03c87fe6e23a6445e47e3cda73db0f83acf403870e',
    'titan': '3220247bd998baaf64b714f00c0e9a4581de51f848f8afa335b47b3f9a82b959',
    'cornerstone': 'f5f2eba0c414ddee7acbfec8f4214ba6a163847063ac4703eb0efca70c235f83',
    'michiko': '4ccd61515147af608aba154191d6967dbab621022f2dc1cf436e3befffd4bccf',
}

for m, sha in MODELS.items():
    parts = sorted(f for f in os.listdir(os.path.join(HERE, 'chunks'))
                   if f.startswith(m + '_2k26rig.glb.part'))
    size = os.path.getsize(os.path.join(HERE, 'proofset',
                                        f'{m}_2k26rig.glb'))
    h = hashlib.sha256()
    for p in parts:
        with open(os.path.join(HERE, 'chunks', p), 'rb') as f:
            h.update(f.read())
    assert h.hexdigest() == sha, f'{m}: split mismatch!'
    body = (
        f'# {m} — retargeted 2K26-rig GLB (reassembly)\n'
        f'\n'
        f'The retargeted GLB is split into {len(parts)} chunks of ≤2 MiB\n'
        f'(the Git Data API transport 413s above ~3.5 MB escaped, so the '
        f'file\n'
        f'cannot land whole). Reassemble losslessly:\n'
        f'\n'
        f'    cat {m}_2k26rig.glb.part* > {m}_2k26rig.glb\n'
        f'    sha256sum {m}_2k26rig.glb\n'
        f'\n'
        f'Expected SHA-256: `{sha}`\n'
        f'Expected size: {size} bytes ({size / 1048576:.1f} MiB)\n'
        f'Chunks: {len(parts)} (`{parts[0]}` … `{parts[-1]}`)\n'
        f'\n'
        f'The GLB is the Bannon model retargeted onto the 2K26 universal '
        f'rig\n'
        f'(175 joints, verified — see `{m}_report.json` in this directory '
        f'and\n'
        f'`docs/rig-mechanics/PROOFSET.md`). Rest pose is the clean A-pose\n'
        f'bind; the game poses the fighter from it using the move clips.\n'
    )
    with open(os.path.join(HERE, 'chunks', f'{m}_REASSEMBLY.md'), 'w') as f:
        f.write(body)
    print(f'{m}: {len(parts)} chunks, reassembly SHA OK')
