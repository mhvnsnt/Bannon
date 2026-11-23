#!/usr/bin/env python3
"""Validate a retarget_named.py output against its source + reference.

Checks (all numeric; run BEFORE the Blender renders):
  V1  175 joints, names == core175 set (order = ref order).
  V2  IBMs byte-identical to the reference.
  V3  weight rows sum to 1.0 (+/-1e-3), no NaN/inf, indices in range.
  V4  mesh POSITION bytes identical to the source (geometry untouched).
  V5  A7 skin-complete: every primitive has JOINTS_0/WEIGHTS_0; every
      vertex has >=1 nonzero weight.
  V6  joint-centroid check (ABSOLUTE — meaningful now the skeleton is
      upright): distance from each joint's rest position to its
      weighted-vert centroid. Gate: median < 150 mm (auto-rig V11
      absolute). Per-joint worst list reported.
  V7  rest identity: skinning at rest reproduces the mesh exactly
      (max delta < 1e-5 m) — proves J x IBM == I for every joint.
  V8  truncation report (from the .map.json).
  V9  morph targets byte-identical to src (per primitive, per target, per
      attribute) — catches un-remapped target accessor indices.

Usage:
  python3 validate_retarget.py <ref.glb> <src.glb> <out.glb>
      [--core core175.json] [--map out.glb.map.json]
Exit 0 = all gates pass. V6 median gate is a WARNING (bulkier bodies
sit further from the Cody template) — the posed renders are the arbiter.
"""
import json, struct, sys, os
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from retarget_named import load_glb, acc_array, quat_to_mat, joint_world_positions


def main():
    argv = sys.argv[1:]
    if len(argv) < 3:
        print(__doc__)
        sys.exit(2)
    ref_path, src_path, out_path = argv[:3]
    core_path = '/home/hatch/workspace/bannon-sting-rig/core175.json'
    map_path = out_path + '.map.json'
    i = 3
    while i < len(argv):
        if argv[i] == '--core':
            core_path = argv[i+1]; i += 2
        elif argv[i] == '--map':
            map_path = argv[i+1]; i += 2
        else:
            i += 1
    core175 = set(json.load(open(core_path)))
    rj, rbin = load_glb(ref_path)
    sj, sbin = load_glb(src_path)
    oj, obin = load_glb(out_path)
    fails = []
    warns = []

    # V1 — joints
    oskin = oj['skins'][0]
    onames = [oj['nodes'][k].get('name', '?') for k in oskin['joints']]
    ok = len(onames) == 175 and set(onames) == core175
    print(f"V1 joints: {len(onames)} joints, == core175 set: {set(onames)==core175}")
    if not ok:
        fails.append('V1')

    # V2 — IBMs byte-identical to ref
    def ibm_bytes(j, b, skin):
        a = j['accessors'][skin['inverseBindMatrices']]
        bv = j['bufferViews'][a['bufferView']]
        off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
        return b[off:off + a['count']*64]
    ribm = ibm_bytes(rj, rbin, rj['skins'][0])
    oibm = ibm_bytes(oj, obin, oskin)
    print(f"V2 IBMs byte-identical to ref: {ribm == oibm}")
    if ribm != oibm:
        fails.append('V2')

    # V3 + V5 — weights
    worst_sum = 0.0
    nan_found = False
    zero_verts = 0
    total_verts = 0
    for m in oj['meshes']:
        for p in m['primitives']:
            if 'JOINTS_0' not in p['attributes']:
                fails.append(f"V5: primitive in {m.get('name')} has no JOINTS_0")
                continue
            W = acc_array(oj, obin, p['attributes']['WEIGHTS_0']).astype(np.float64)
            J = acc_array(oj, obin, p['attributes']['JOINTS_0'])
            if not np.isfinite(W).all():
                nan_found = True
            if J.max() >= 175 or J.min() < 0:
                fails.append(f"V3: joint index out of range in {m.get('name')}")
            s = W.sum(axis=1)
            total_verts += len(s)
            zero_verts += int((s <= 0).sum())
            worst_sum = max(worst_sum, float(np.abs(s[s > 0] - 1.0).max()) if (s > 0).any() else 0.0)
    print(f"V3 weights: {total_verts} verts, max |sum-1| = {worst_sum:.2e}, nan={nan_found}")
    if worst_sum > 1e-3 or nan_found:
        fails.append('V3')
    print(f"V5 A7 skin-complete: zero-weight verts = {zero_verts}")
    if zero_verts:
        fails.append('V5')

    # V4 — POSITION bytes identical to src
    pos_ok = True
    for mi, m in enumerate(oj['meshes']):
        for pi, p in enumerate(m['primitives']):
            oa = oj['accessors'][p['attributes']['POSITION']]
            sa = sj['accessors'][sj['meshes'][mi]['primitives'][pi]['attributes']['POSITION']]
            if oa['count'] != sa['count']:
                pos_ok = False
                continue
            ob = acc_array(oj, obin, p['attributes']['POSITION']).tobytes()
            sb = acc_array(sj, sbin, sj['meshes'][mi]['primitives'][pi]['attributes']['POSITION']).tobytes()
            if ob != sb:
                pos_ok = False
    print(f"V4 mesh POSITION bytes identical to src: {pos_ok}")
    if not pos_ok:
        fails.append('V4')

    # V9 — morph targets byte-identical to src (per primitive, per target).
    # Catches un-remapped target accessor indices (2026-11-21 .pac bug:
    # targets pointed at source indices after the replaced accessors were
    # removed, so Blender died importing the retargeted .pac attires).
    morph_ok = True
    n_targets = 0
    for mi, m in enumerate(oj['meshes']):
        for pi, p in enumerate(m['primitives']):
            sp = sj['meshes'][mi]['primitives'][pi]
            ot = p.get('targets', [])
            st = sp.get('targets', [])
            if len(ot) != len(st):
                morph_ok = False
                continue
            for ti, (otg, stg) in enumerate(zip(ot, st)):
                for k in stg:
                    n_targets += 1
                    if k not in otg:
                        morph_ok = False
                        continue
                    ob = acc_array(oj, obin, otg[k]).tobytes()
                    sb = acc_array(sj, sbin, stg[k]).tobytes()
                    if ob != sb:
                        morph_ok = False
    print(f"V9 morph targets byte-identical to src: {morph_ok} ({n_targets} target attrs)")
    if not morph_ok:
        fails.append('V9')

    # V6 + V7 — FK + skinning on the output
    world = joint_world_positions(oj)
    joint_pos = {}
    for k, ni in enumerate(oskin['joints']):
        joint_pos[k] = world[ni][:3, 3]
    ibm = acc_array(oj, obin, oskin['inverseBindMatrices']).astype(np.float64)
    # IBMs are column-major in glTF; reshape to (175, 4, 4) with F order.
    ibm_m = np.array([ibm[k].reshape(4, 4, order='F') for k in range(175)])
    rest_m = np.zeros((175, 4, 4))
    for k, ni in enumerate(oskin['joints']):
        rest_m[k] = world[ni]
    # skin matrices at rest: J_world x IBM — should be ~identity
    skin_m = rest_m @ ibm_m
    ident_err = float(np.abs(skin_m - np.eye(4)).max())
    print(f"V7 rest skin-matrix max |J*IBM - I| = {ident_err:.2e}")
    if ident_err > 1e-4:
        fails.append('V7')

    # V6 centroids (absolute)
    cents = {}
    masses = {}
    max_disp = 0.0
    for m in oj['meshes']:
        for p in m['primitives']:
            pos = acc_array(oj, obin, p['attributes']['POSITION']).astype(np.float64)
            J = acc_array(oj, obin, p['attributes']['JOINTS_0'])
            W = acc_array(oj, obin, p['attributes']['WEIGHTS_0']).astype(np.float64)
            # rest-identity check on actual verts: skinned pos == pos
            skinned = np.zeros_like(pos)
            for k in range(4):
                w = W[:, k]
                jk = J[:, k]
                # v' = M_k x v  (homogeneous)
                v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
                M = skin_m[jk]                      # (n,4,4)
                sv = np.einsum('nij,nj->ni', M, v4)[:, :3]
                skinned += w[:, None] * sv
            d = np.linalg.norm(skinned - pos, axis=1)
            max_disp = max(max_disp, float(d.max()))
            for k in range(4):
                jk = J[:, k]; wk = W[:, k]
                for ji in np.unique(jk):
                    msk = jk == ji
                    wsum = float(wk[msk].sum())
                    if wsum <= 0:
                        continue
                    wpos = (pos[msk] * wk[msk, None]).sum(axis=0)
                    if ji in cents:
                        cents[ji] += wpos; masses[ji] += wsum
                    else:
                        cents[ji] = wpos; masses[ji] = wsum
    print(f"V7 rest-identity max vertex delta = {max_disp*1000:.4f} mm")
    if max_disp > 1e-5:
        fails.append('V7-rest')
    dists = []
    worst = []
    for ji, mass in masses.items():
        if mass < 1.0:
            continue
        cen = cents[ji] / mass
        d = float(np.linalg.norm(cen - joint_pos[ji]))
        dists.append(d)
        worst.append((d, onames[ji], round(mass, 1)))
    dists = np.array(dists)
    worst.sort(reverse=True)
    print(f"V6 joint-centroid: n={len(dists)} median={np.median(dists)*1000:.1f} mm "
          f"p90={np.percentile(dists,90)*1000:.1f} mm max={dists.max()*1000:.1f} mm")
    print('   worst 8:', [(f'{d*1000:.0f}mm', n, m) for d, n, m in worst[:8]])
    if np.median(dists) > 0.150:
        warns.append('V6-median>150mm')

    # V8 — truncation report
    if os.path.exists(map_path):
        rep = json.load(open(map_path))
        print(f"V8 truncation: {rep['truncated_verts']} verts, "
              f"{rep['truncated_mass']:.1f} mass redistributed, "
              f"stripped mass {rep['stripped_mass']:.1f} / {rep['total_mass']:.0f}")

    if fails:
        print(f"VALIDATE FAIL: {fails}")
        if warns:
            print(f"warnings: {warns}")
        sys.exit(1)
    print(f"VALIDATE PASS ({'warnings: ' + str(warns) if warns else 'no warnings'})")


if __name__ == '__main__':
    main()
