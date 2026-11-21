import sys
sys.path.insert(0, 'tools')
from yanm_decode import load
BASE = '/home/hatch/workspace/pac-toolchain/unpack-moves/ingame/motion/body/'
cases = [('P1 suplex1', BASE + '50_mpc/49A7B83B6A6A23E8/C3D5/00000000.yanm'),
         ('P2 suplex1', BASE + '50_mpc/49A7B83B6A6A23E8/C3D5/00000001.yanm'),
         ('P1 chokeslam', BASE + '50_mpc/49A7B83B6A6A23E8/C417/00000000.yanm')]
for label, path in cases:
    try:
        y = load(path)
    except FileNotFoundError:
        print(label, 'FILE NOT FOUND', path); continue
    print(f'=== {label}: {y.frame_count} frames')
    for b in y.bones:
        h = b['bone_hash']
        nm = b['bone'] or f"hash_{h:08X}"
        if h in (0x0DAECC2D, 0x0DAECC2E) or nm in ('vector', 'J_Hips'):
            ka = y.track(b, 'part_a'); kb = y.track(b, 'part_b')
            def summ(keys):
                if not keys: return 'none'
                vs = [v for _, *v in keys]
                mins = [min(c) for c in zip(*vs)]; maxs = [max(c) for c in zip(*vs)]
                return f"{len(keys)} keys first={keys[0]} last={keys[-1]} min={mins} max={maxs}"
            print(f'  {nm} (hash {h:08X}): A: {summ(ka)}')
            print(f'  {nm}: B: {summ(kb)}')
            if h == 0x0DAECC2D and ka:
                print(f'    2D-A sample every 5th: {[ka[i] for i in range(0, len(ka), 5)]}')
