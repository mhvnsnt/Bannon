#!/usr/bin/env python3
"""Convert the VPW2 proof set (.npy -> Bannon clip JSONs).

Proof set (8 shared moves, attacker+receiver pairs):
  Chono: German Suplex, Powerbomb Pin, Bodyslam, Camel Clutch (full chain)
  Misawa: Tiger Driver, Frog Splash (+ pin landing; no dedicated P2 exists)
  Tenzan: Mountain Bomb (+ attempt anim; moveset points at the attempt)
  Kobashi: Powerbomb

Anim IDs resolved from decoded_movesets.json (slot re-map) + the game's own
move_anim_map.json labels (P1/P2/component names). See PROOF_SET.md.

Output: ../vpw2-clips/<wrestler>/<move>__<comp>__<P1|P2>.json + manifest.json
"""
import json, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
WORKDIR = os.path.dirname(HERE)
sys.path.insert(0, HERE)
import vpw2_to_bannon as v2b

BANK = os.path.expanduser(
    '~/workspace/grok-declined-items/wh-jp-clone/teardown/'
    'virtual-pro-wrestling-2/animations')
OUT = os.path.join(WORKDIR, 'vpw2-clips')

# (wrestler slug, wrestler display, move slug, move display, category,
#  [(component, anim_id, side), ...])
# side: 'P1' attacker, 'P2' receiver, 'P1b' attacker continuation (pin landing),
#       'ATT' attempt (whiff/setup anim, attacker only)
PROOF = [
    ('chono', 'Masahiro Chono', 'german_suplex', 'German Suplex',
     'Back Strong Grapple',
     [('base', 1938, 'P1'), ('base', 1939, 'P2')]),
    ('chono', 'Masahiro Chono', 'powerbomb_pin', 'Powerbomb Pin',
     'Front Strong Grapple',
     [('base', 1028, 'P1'), ('base', 1029, 'P2')]),
    ('chono', 'Masahiro Chono', 'bodyslam', 'Bodyslam',
     'Front Weak Grapple A',
     [('base', 704, 'P1'), ('base', 705, 'P2')]),
    ('chono', 'Masahiro Chono', 'camel_clutch', 'Camel Clutch',
     'Sitting Head Submission Face Down',
     [('base', 3536, 'P1'), ('base', 3537, 'P2'),
      ('loop', 3538, 'P1'), ('loop', 3539, 'P2'),
      ('finish_normal', 3540, 'P1'), ('finish_normal', 3541, 'P2'),
      ('finish_submit', 3542, 'P1'), ('finish_submit', 3543, 'P2'),
      ('finish_breakup', 3544, 'P1'), ('finish_breakup', 3545, 'P2')]),
    ('misawa', 'Mitsuharu Misawa', 'tiger_driver', 'Tiger Driver',
     'Front Strong Grapple',
     [('base', 1132, 'P1'), ('base', 1133, 'P2')]),
    ('misawa', 'Mitsuharu Misawa', 'frog_splash', 'Frog Splash',
     'Diving Attack to Ground',
     [('base', 3991, 'P1'), ('pin_landing', 3992, 'P1b')]),
    ('tenzan', 'Hiroyoshi Tenzan', 'mountain_bomb', 'Mountain Bomb',
     'Irish Whip Grapple',
     [('base', 2343, 'P1'), ('base', 2344, 'P2'),
      ('attempt', 2345, 'ATT')]),
    ('kobashi', 'Kenta Kobashi', 'powerbomb', 'Powerbomb',
     'Front Strong Grapple',
     [('base', 1290, 'P1'), ('base', 1291, 'P2')]),
]

MOVE_ANIM_BASE = 0x2056


def fid_of(anim_id):
    return f'{MOVE_ANIM_BASE + anim_id:04X}'


def main():
    stance = v2b.StanceRef(BANK)
    print(f'stance 1A90: {stance.nframes}f OM-y {stance.om_y:.1f} '
          f'scale_y {stance.scale_y:.5f}')
    manifest = {'bank': 'VPW2 decode (6,291 clips, wh-jp-clone teardown)',
                'converter': 'vpw2_to_bannon.py v1 (rotation-only FK)',
                'stance_file_id': '0x1A90',
                'moves': []}
    n = 0
    for wslug, wname, mslug, mname, cat, comps in PROOF:
        wdir = os.path.join(OUT, wslug)
        os.makedirs(wdir, exist_ok=True)
        entry = {'wrestler': wname, 'wrestler_slug': wslug,
                 'move': mname, 'move_slug': mslug, 'category': cat,
                 'clips': []}
        for comp, anim_id, side in comps:
            fid = fid_of(anim_id)
            clip = v2b.load_clip(BANK, fid)
            frames = v2b.fk_clip(clip, stance)
            extra = {'wrestler': wname, 'move': mname, 'component': comp,
                     'side': side, 'category': cat,
                     'source': 'VPW2 (Virtual Pro Wrestling 2, N64)'}
            cj = v2b.author_clip(frames, fid, anim_id=anim_id,
                                 extra_meta=extra)
            fn = f'{mslug}__{comp}__{side}.json'
            path = os.path.join(wdir, fn)
            json.dump(cj, open(path, 'w'))
            entry['clips'].append({
                'component': comp, 'side': side, 'anim_id': anim_id,
                'file_id': f'0x{fid}', 'nframes': len(frames),
                'dur': cj['dur'], 'file': f'{wslug}/{fn}'})
            n += 1
            print(f'{wslug}/{fn}: anim {anim_id} {len(frames)}f '
                  f'dur {cj["dur"]}s')
        manifest['moves'].append(entry)
    mpath = os.path.join(OUT, 'manifest.json')
    json.dump(manifest, open(mpath, 'w'), indent=1)
    print(f'\n{n} clips -> {OUT} (+ manifest.json)')


if __name__ == '__main__':
    main()
