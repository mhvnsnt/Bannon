#!/usr/bin/env python3
"""Scale-up converter: all resolved VPW2 anims -> Bannon clip JSONs.
Writes to /tmp/vpw2-scaleup/ (workdir writes blocked by disk quota 2026-11-20).
Move to ~/workspace/koc2-vpw2-moveside/anim-side-by-side/vpw2-clips/ when
quota clears: anims/ + scaleup_resolution.json + manifest_full.json.
Re-run (once quota clears) with OUTDIR pointed at the workdir to reproduce.
"""
import json, os, sys

WORK = os.path.expanduser('~/workspace/koc2-vpw2-moveside/anim-side-by-side/work')
OUTDIR = sys.argv[1] if len(sys.argv) > 1 else '/tmp/vpw2-scaleup'
BANK = os.path.expanduser('~/workspace/grok-declined-items/wh-jp-clone/teardown/virtual-pro-wrestling-2/animations')
sys.path.insert(0, WORK)
import vpw2_to_bannon as v2b

# --- recompute the resolution in-memory (same code as resolve_scaleup.py)
src = open(os.path.join(WORK, 'resolve_scaleup.py')).read()
src = src.replace(
    "    for w in SBS['wrestlers']:\n        slot = w['vpw2']['slot']",
    "    for w in SBS['wrestlers']:\n        if 'comparison' not in w:\n            continue\n        slot = w['vpw2']['slot']")
src = src.replace(
    "    p = os.path.join(OUT, 'scaleup_resolution.json')\n    json.dump(res, open(p, 'w'), indent=1)\n    print(f'wrote {p}')",
    "    globals()['RES'] = res")
ns = {'__name__': '__main__', '__file__': 'resolve_scaleup.py'}
exec(compile(src, 'resolve_scaleup_mem', 'exec'), ns)
res = ns['RES']
print(f"resolution: {len(res['moves'])} moves, {len(res['anims'])} unique anims, "
      f"{len(res['unresolved'])} unresolved", flush=True)

# --- convert each unique anim once
anim_dir = os.path.join(OUTDIR, 'anims')
os.makedirs(anim_dir, exist_ok=True)
stance = v2b.StanceRef(BANK)
print(f"stance 1A90: {stance.nframes}f OM-y {stance.om_y:.1f}", flush=True)
fails = []
done = 0
for aid_s, info in sorted(res['anims'].items(), key=lambda kv: int(kv[0])):
    aid = int(aid_s)
    fid = info['file_id']
    try:
        clip = v2b.load_clip(BANK, fid)
        frames = v2b.fk_clip(clip, stance)
        extra = {'label': info['label'], 'category': info['category'],
                 'component': info['component'], 'side': info['side'],
                 'source': 'VPW2 (Virtual Pro Wrestling 2, N64)'}
        cj = v2b.author_clip(frames, fid, anim_id=aid, extra_meta=extra)
        json.dump(cj, open(os.path.join(anim_dir, f'{fid}.json'), 'w'))
        done += 1
        if done % 500 == 0:
            print(f'  ...{done}/{len(res["anims"])}', flush=True)
    except Exception as e:
        fails.append((aid, fid, str(e)))
        print(f'FAIL anim {aid} file {fid}: {e}', flush=True)
print(f'converted {done}/{len(res["anims"])} anims, {len(fails)} failures', flush=True)

# --- write resolution + full manifest
json.dump(res, open(os.path.join(OUTDIR, 'scaleup_resolution.json'), 'w'), indent=1)
manifest = {
    'bank': 'VPW2 decode (6,291 clips, wh-jp-clone teardown)',
    'converter': 'vpw2_to_bannon.py v1 (rotation-only FK)',
    'stance_file_id': '0x1A90',
    'clips_dir': 'anims/',
    'note': ('One clip JSON per unique VPW2 anim (deduplicated across '
             'wrestlers). Per-wrestler moves below reference anims/*.json. '
             'The 10-move proof set lives separately in the per-wrestler '
             'dirs with manifest.json.'),
    'stats': res['stats'],
    'unique_anims': len(res['anims']),
    'moves': res['moves'],
    'unresolved': res['unresolved'],
}
json.dump(manifest, open(os.path.join(OUTDIR, 'manifest_full.json'), 'w'), indent=1)
print(f'wrote {OUTDIR}/scaleup_resolution.json + manifest_full.json', flush=True)
