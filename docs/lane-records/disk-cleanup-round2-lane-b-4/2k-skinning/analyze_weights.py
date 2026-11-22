"""Measure what the converter LOSES when it truncates 2K skins to top-4 influences.

Questions:
1. How many influences per vertex does 2K store (N)? Distribution per model.
2. Do the u8 weights sum to 255 per vertex (normalized source) or not?
3. When truncating to top-4 + renormalizing (what mcd2glb.py does), how much
   weight mass is dropped, and WHICH bones does the dropped mass belong to
   (J_ keyframed vs H_ helper vs hair/cloth)?
4. What is the aux block (nv*4 u8)? Statistical structure.
5. Skin index semantics: palette-relative or direct bone indices?
"""
import sys, os, struct, collections
sys.path.insert(0, os.path.expanduser('~/workspace/joemashups-convert-wave3c'))
from mcd import MCD

FILES = [
    '~/workspace/bannon-2k26-models/mcd-pull/samples/cody_baseModel.mcd',
    '~/workspace/bannon-2k26-models/mcd-pull/samples/cm_punk_baseModel.mcd',
    '~/workspace/bannon-2k26-models/mcd-pull/samples/cody_attire.mcd',
    '~/workspace/bannon-2k26-models/mcd-pull/samples/cm_punk_attire.mcd',
]

def bone_kind(name):
    if name.startswith('H_'):
        return 'H_helper'
    if name.startswith('J_'):
        return 'J_keyframed'
    if name.startswith('Hair') or name.startswith('Ct_'):
        return 'hair_cloth'
    return 'other:' + name[:20]

for f in FILES:
    f = os.path.expanduser(f)
    print('=' * 100)
    print(os.path.basename(f))
    try:
        m = MCD(f)
    except Exception as e:
        print('  PARSE ERROR:', e)
        continue
    print(f"  bones={len(m.bones)} (hdr {m.bone_count_hdr}, missing={sum(1 for b in m.bones if b.get('missing'))}) models={len(m.models)}")
    names = [b['name'] for b in m.bones]
    for mod in m.models:
        s = mod.get('skin')
        if not s:
            print(f"  [{mod['index']}] {mod['name']}: verts={mod['verts']} NO SKIN")
            continue
        nv = mod['verts']; n = s['influences']
        idx, w = m.skin_data(mod)
        # weight sums (raw u8)
        sums = [sum(int(round(x * 255)) for x in row) for row in w]
        sc = collections.Counter(sums)
        # top-4 dropped mass
        dropped = []
        dropped_by_kind = collections.Counter()
        dropped_mass_by_kind = collections.Counter()
        total_mass_by_kind = collections.Counter()
        max_idx_seen = 0
        for v in range(nv):
            row = w[v]; irow = idx[v]
            tot = sum(row)
            order = sorted(range(len(row)), key=lambda k: -row[k])
            top4 = sum(row[k] for k in order[:4])
            dropped.append(tot - top4)
            for k in order[4:]:
                if row[k] > 0:
                    bi = irow[k]
                    max_idx_seen = max(max_idx_seen, bi)
                    kind = bone_kind(names[bi]) if bi < len(names) else 'OOB'
                    dropped_by_kind[kind] += 1
                    dropped_mass_by_kind[kind] += row[k]
            for k in range(len(row)):
                if row[k] > 0:
                    bi = irow[k]
                    kind = bone_kind(names[bi]) if bi < len(names) else 'OOB'
                    total_mass_by_kind[kind] += row[k]
        nd = len(dropped)
        avg_drop = sum(dropped) / nd if nd else 0
        p50 = sorted(dropped)[nd // 2] if nd else 0
        p95 = sorted(dropped)[int(nd * 0.95)] if nd else 0
        pmax = max(dropped) if dropped else 0
        nz = sum(1 for d in dropped if d > 0.001)
        print(f"  [{mod['index']}] {mod['name']}: verts={nv} N={n} pal={s['palette']} "
              f"skin_remainder={mod.get('skin_remainder')} maxSkinIdx={max_idx_seen}")
        print(f"      weight-sum histogram (u8): {dict(sorted(sc.items())[:8])}"
              + (f" ... {len(sc)} distinct" if len(sc) > 8 else ""))
        print(f"      dropped mass (top-4 trunc): mean={avg_drop:.4f} p50={p50:.4f} p95={p95:.4f} max={pmax:.4f} "
              f"verts_with_drop={nz}/{nd} ({100.0*nz/nd:.1f}%)")
        print(f"      dropped influence count by bone kind: {dict(dropped_by_kind)}")
        print(f"      dropped mass by bone kind: {dict((k, round(v, 1)) for k, v in dropped_mass_by_kind.items())}")
        print(f"      TOTAL mass by bone kind: {dict((k, round(v, 1)) for k, v in total_mass_by_kind.items())}")
        # aux block analysis
        d = m.d
        aux_off = s['aux_off']
        aux = d[aux_off:aux_off + nv * 4]
        b0 = collections.Counter(aux[0::4]); b1 = collections.Counter(aux[1::4])
        b2 = collections.Counter(aux[2::4]); b3 = collections.Counter(aux[3::4])
        print(f"      aux bytes: distinct b0={len(b0)} b1={len(b1)} b2={len(b2)} b3={len(b3)}; "
              f"b0 top={b0.most_common(3)} b1 top={b1.most_common(3)} b2 top={b2.most_common(3)} b3 top={b3.most_common(3)}")
        print(f"      aux all-zero: {all(x == 0 for x in aux)}")
