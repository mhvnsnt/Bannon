#!/usr/bin/env python3
"""Verify full-influence GLBs (item 1): JOINTS_1/WEIGHTS_1 presence,
per-vertex influence histogram across all sets, weight sums == 1.0,
joint count / rest pose identical to the old 4-influence GLB."""
import json, struct, sys, math
from collections import Counter

def load_glb(path):
    d = open(path, 'rb').read()
    assert d[:4] == b'glTF'
    ln = struct.unpack_from('<I', d, 12)[0]
    js = json.loads(d[20:20 + ln])
    boff = 20 + ln + 8
    return js, d[boff:]

def acc_data(js, bin_, acc_idx):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    n = acc['count']
    comp = acc['componentType']
    typ = acc['type']
    ncomp = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4}[typ]
    fmt = {5121: 'B', 5123: 'H', 5125: 'I', 5126: 'f'}[comp]
    size = struct.calcsize('<' + fmt)
    return [struct.unpack_from('<' + fmt * ncomp, bin_, off + i * ncomp * size)
            for i in range(n)], acc

OLD = {
    'finn_balor_2019': '/home/hatch/workspace/bannon-list3-work/glb/finn_balor_2019.glb',
    'big_cass': '/home/hatch/workspace/bannon-list3-work/glb/big_cass.glb',
    'enzo_amore': '/home/hatch/workspace/bannon-list3-work/glb/enzo_amore.glb',
    'elias': '/home/hatch/workspace/bannon-list3-work/glb/elias.glb',
}
NEW = {
    'finn_balor_2019': '/home/hatch/workspace/bannon-fix-rigs-wiring/glb16/finn_balor_2019-16inf.glb',
    'big_cass': '/home/hatch/workspace/bannon-fix-rigs-wiring/glb16/big_cass-16inf.glb',
    'enzo_amore': '/home/hatch/workspace/bannon-fix-rigs-wiring/glb16/enzo_amore-16inf.glb',
    'elias': '/home/hatch/workspace/bannon-fix-rigs-wiring/glb16/elias-16inf.glb',
}

results = {}
for name in OLD:
    js_old, bin_old = load_glb(OLD[name])
    js, bin_ = load_glb(NEW[name])
    hist = Counter()
    wsum_min, wsum_max = 1e9, -1e9
    bad_sum = 0
    prims_with_j1 = 0
    prims_total = 0
    prims_with_j2 = 0
    total_verts = 0
    for mesh in js['meshes']:
        for prim in mesh['primitives']:
            prims_total += 1
            attrs = prim['attributes']
            sets = [i for i in range(4) if f'JOINTS_{i}' in attrs]
            if 1 in sets:
                prims_with_j1 += 1
            if 2 in sets:
                prims_with_j2 += 1
            # read all sets
            all_j, all_w = [], []
            for si in sets:
                j, _ = acc_data(js, bin_, attrs[f'JOINTS_{si}'])
                w, _ = acc_data(js, bin_, attrs[f'WEIGHTS_{si}'])
                all_j.append(j)
                all_w.append(w)
            nv = len(all_j[0])
            total_verts += nv
            for v in range(nv):
                infl = 0
                s = 0.0
                for si in range(len(sets)):
                    for k in range(4):
                        wv = all_w[si][v][k]
                        if wv > 0:
                            infl += 1
                            s += wv
                hist[infl] += 1
                wsum_min = min(wsum_min, s)
                wsum_max = max(wsum_max, s)
                if abs(s - 1.0) > 1e-5:
                    bad_sum += 1
    # joints + rest pose vs old
    old_nodes = {n['name']: n for n in js_old['nodes'] if 'name' in n}
    new_nodes = {n['name']: n for n in js['nodes'] if 'name' in n}
    max_tdiff = 0.0
    max_qdiff = 0.0
    missing = [n for n in old_nodes if n not in new_nodes]
    extra = [n for n in new_nodes if n not in old_nodes]
    for n, on in old_nodes.items():
        if n not in new_nodes:
            continue
        nn = new_nodes[n]
        ot = on.get('translation', [0, 0, 0])
        nt = nn.get('translation', [0, 0, 0])
        max_tdiff = max(max_tdiff, max(abs(a - b) for a, b in zip(ot, nt)))
        oq = on.get('rotation', [0, 0, 0, 1])
        nq = nn.get('rotation', [0, 0, 0, 1])
        max_qdiff = max(max_qdiff, max(abs(a - b) for a, b in zip(oq, nq)))
    old_skin_joints = len(js_old['skins'][0]['joints']) if js_old.get('skins') else 0
    new_skin_joints = len(js['skins'][0]['joints']) if js.get('skins') else 0
    over4 = sum(c for d, c in hist.items() if d > 4)
    res = {
        'verts': total_verts,
        'primitives': prims_total,
        'primitives_with_JOINTS_1': prims_with_j1,
        'primitives_with_JOINTS_2': prims_with_j2,
        'influence_hist': {str(k): v for k, v in sorted(hist.items())},
        'max_influences': max(hist),
        'verts_over_4': over4,
        'verts_over_4_pct': round(100.0 * over4 / total_verts, 2),
        'weight_sum_min': round(wsum_min, 6),
        'weight_sum_max': round(wsum_max, 6),
        'verts_weight_sum_off': bad_sum,
        'skin_joints_old': old_skin_joints,
        'skin_joints_new': new_skin_joints,
        'nodes_old': len(old_nodes), 'nodes_new': len(new_nodes),
        'nodes_missing_in_new': missing, 'nodes_extra_in_new': extra,
        'max_rest_translation_diff_m': round(max_tdiff, 8),
        'max_rest_rotation_diff': round(max_qdiff, 8),
    }
    results[name] = res
    print(f"{name}: verts={total_verts} prims={prims_total} with_J1={prims_with_j1} "
          f"with_J2={prims_with_j2} max_infl={max(hist)} over4={over4} "
          f"({100.0*over4/total_verts:.2f}%) wsum=[{wsum_min:.6f},{wsum_max:.6f}] "
          f"bad_sum={bad_sum} joints {old_skin_joints}->{new_skin_joints} "
          f"rest_tdiff={max_tdiff:.2e} rest_qdiff={max_qdiff:.2e} "
          f"missing_nodes={missing} extra_nodes={extra}")

json.dump(results, open('/home/hatch/workspace/bannon-fix-rigs-wiring/results/glb16-verify.json', 'w'), indent=1)
print('wrote results/glb16-verify.json')
