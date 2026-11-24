#!/usr/bin/env python3
"""Probe .mcd skin blocks: per-model influence count N, per-vertex distinct
influence histogram after duplicate-merge, weight sums. Proves whether
16-influence data exists in the source files (item 1)."""
import sys, os, json
sys.path.insert(0, '/home/hatch/workspace/bannon-list3-work/mcd2glb')
from mcd import MCD

PAIRS = {
    'finn_balor_2019': [
        '/home/hatch/workspace/bannon-list3-work/mcd-stage/FinnBalorEntrancePort/Files/Characters/576_Finn_Balor_2019/BaseModel/baseModel.mcd',
        '/home/hatch/workspace/bannon-list3-work/mcd-stage/FinnBalorEntrancePort/Files/Characters/576_Finn_Balor_2019/576_Default_Attire/576_Attire.mcd',
    ],
    'big_cass': [
        '/home/hatch/workspace/bannon-list3-work/mcd-stage/EnzoAndCassPorts/Characters/BigCass/BaseModel/baseModel.mcd',
        '/home/hatch/workspace/bannon-list3-work/mcd-stage/EnzoAndCassPorts/Characters/BigCass/Attire/Attire.mcd',
    ],
    'enzo_amore': [
        '/home/hatch/workspace/bannon-list3-work/mcd-stage/EnzoAndCassPorts/Characters/EnzoAmore/BaseModel/baseModel.mcd',
        '/home/hatch/workspace/bannon-list3-work/mcd-stage/EnzoAndCassPorts/Characters/EnzoAmore/575_Default_Attire/575_Attire.mcd',
    ],
    'elias': [
        '/home/hatch/workspace/bannon-list3-work/mcd-stage/EliasPorts/Characters/Elias/BaseModel/baseModel.mcd',
        '/home/hatch/workspace/bannon-list3-work/mcd-stage/EliasPorts/Characters/Elias/Attire/Attire.mcd',
    ],
}

out = {}
for name, paths in PAIRS.items():
    tot_verts = 0
    hist = {}          # distinct influences per vertex -> count
    max_distinct = 0
    wsum_min, wsum_max = 1e9, -1e9
    zero_w = 0
    per_file = []
    for p in paths:
        m = MCD(p)
        f_verts = 0
        f_hist = {}
        f_n = set()
        for mod in m.models:
            s = mod.get('skin')
            if not s:
                continue
            f_n.add(s['influences'])
            sidx, sw = m.skin_data(mod)
            if sidx is None:
                continue
            for v in range(mod['verts']):
                merged = {}
                for k in range(len(sidx[v])):
                    merged[sidx[v][k]] = merged.get(sidx[v][k], 0.0) + sw[v][k]
                d = len([x for x in merged.values() if x > 0])
                hist[d] = hist.get(d, 0) + 1
                f_hist[d] = f_hist.get(d, 0) + 1
                max_distinct = max(max_distinct, d)
                ssum = sum(merged.values())
                wsum_min = min(wsum_min, ssum)
                wsum_max = max(wsum_max, ssum)
                if ssum == 0:
                    zero_w += 1
                f_verts += 1
        tot_verts += f_verts
        per_file.append({'file': os.path.basename(p), 'bones': len(m.bones),
                         'models': len(m.models), 'skinned_verts': f_verts,
                         'skin_N_values': sorted(f_n),
                         'distinct_hist': {str(k): v for k, v in sorted(f_hist.items())}})
    over4 = sum(c for d, c in hist.items() if d > 4)
    over8 = sum(c for d, c in hist.items() if d > 8)
    out[name] = {'total_skinned_verts': tot_verts,
                 'distinct_hist': {str(k): v for k, v in sorted(hist.items())},
                 'max_distinct_influences': max_distinct,
                 'verts_over_4_influences': over4,
                 'verts_over_4_pct': round(100.0 * over4 / tot_verts, 2) if tot_verts else 0,
                 'verts_over_8_influences': over8,
                 'weight_sum_min': round(wsum_min, 4), 'weight_sum_max': round(wsum_max, 4),
                 'zero_weight_verts': zero_w,
                 'files': per_file}
    print(f"{name}: verts={tot_verts} max_distinct={max_distinct} "
          f"over4={over4} ({100.0*over4/tot_verts:.2f}%) over8={over8} "
          f"wsum=[{wsum_min:.4f},{wsum_max:.4f}] zero_w={zero_w}")
    for f in per_file:
        print(f"   {f['file']}: bones={f['bones']} models={f['models']} "
              f"skinned_verts={f['skinned_verts']} N={f['skin_N_values']}")

json.dump(out, open('/home/hatch/workspace/bannon-fix-rigs-wiring/results/mcd-skin-probe.json', 'w'), indent=1)
print('wrote results/mcd-skin-probe.json')
