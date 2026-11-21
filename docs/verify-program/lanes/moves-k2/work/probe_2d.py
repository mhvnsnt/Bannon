import sys
sys.path.insert(0, 'tools')
from yanm_decode import load
BASE = '/home/hatch/workspace/pac-toolchain/unpack-moves/ingame/motion/body/'
P1 = BASE + '50_mpc/49A7B83B6A6A23E8/C3D5/00000000.yanm'
P2 = BASE + '50_mpc/49A7B83B6A6A23E8/C3D5/00000001.yanm'
for label, path in [('P1 suplex1', P1), ('P2 suplex1', P2)]:
    y = load(path)
    print(f'=== {label}: {y.frame_count} frames, {len(y.bones)} bones')
    for b in y.bones:
        nm = b['bone'] or f"hash_{b['bone_hash']:08X}"
        if nm in ('0DAECC2D', 'Ch_rotation', 'J_Hips', 'vector'):
            ka = y.track(b, 'part_a')
            kb = y.track(b, 'part_b')
            def summ(keys):
                if not keys: return 'none'
                vs = [v for _, *v in keys]
                import builtins
                mins = [min(c) for c in zip(*vs)]; maxs = [max(c) for c in zip(*vs)]
                return f"{len(keys)} keys first={keys[0]} last={keys[-1]} min={mins} max={maxs}"
            print(f'  {nm}: A: {summ(ka)}')
            print(f'  {nm}: B: {summ(kb)}')
    # hips B raw
    for b in y.bones:
        if b['bone'] == 'J_Hips':
            hb = y.hips_b_track(b)
            print(f'  J_Hips Part B raw: {len(hb)} recs first5={hb[:5]} last3={hb[-3:]}')
            xs = [r[0] for r in hb]; ys = [r[1] for r in hb]; zs = [r[2] for r in hb]; us = [r[3] for r in hb]
            print(f'    x range {min(xs)}..{max(xs)} y {min(ys)}..{max(ys)} z {min(zs)}..{max(zs)} u16 sum={sum(us)} (frames={y.frame_count})')
