#!/usr/bin/env python3
"""validate_rigged.py — NUMERIC validation of a transfer_rig.py twin-mode output.

Usage:
  python3 validate_rigged.py <out.glb> <twin_plain.glb> <twin_orig.glb> <unrigged_plain.glb>

Checks (all must PASS; any FAIL exits 1 with the reason):
  V1  output has exactly 1 skin; joint count == twin's joint count
  V2  joint node NAMES (in skin order) identical to twin_orig (verbatim copy)
  V3  joint node TRS identical to twin_orig (verbatim copy, float-exact)
  V4  IBM matrices: finite, sane determinants, EQUAL to the plain twin's
      IBM re-expressed for the baked space (IBM_new = IBM_old @ M^-1 @
      S2S3^-1, with S2S3 read from the output's own root matrix)
  V5  JOINTS_0 max index < n_joints; WEIGHTS_0 row sums in [250, 255]
  V6  JOINTS_0/WEIGHTS_0 count == POSITION count == unrigged POSITION count
  V7  POSITION bounds identical to the unrigged source (mesh untouched)
  V8  mesh node has skin=0; scene root is the armature root; all joint
      children references valid; no animations (dropped by design)
  V9  skin weight coverage: every joint influences >= 1 vertex (warn only —
      some helper joints legitimately have zero weights)
  V10 skeleton aligns with the mesh: every joint's world position (root
      matrix included) lies inside the target mesh bbox expanded by 10 cm,
      and the Hips joint sits in the mesh's middle height band — catches
      the verbatim-copy 90-degree pivot bug the 2026-11-20 pose test found
  V11 each weighted joint sits near the centroid of the verts it influences
      (median < 150 mm absolute, max no worse than the TWIN's own max +
      20 mm — THE gate for twisted-twin skeleton placement: a clean
      transfer measures 50-100 mm, a skeleton rotated off the mesh
      200-670 mm. The max is twin-relative because Tripo's source rigs
      carry sloppy weights: Cain's twin itself measures max 319 mm and
      the output tracks it exactly — an absolute 300 mm max would fail a
      faithful transfer for inherited source damage.)
"""
import json
import os
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942


def read_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == GLB_MAGIC, f'{path}: not a GLB'
    jlen, jtype = struct.unpack('<II', data[12:20])
    assert jtype == CHUNK_JSON
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blob = b''
    if off < len(data):
        blen, btype = struct.unpack('<II', data[off:off + 8])
        assert btype == CHUNK_BIN
        blob = data[off + 8:off + 8 + blen]
    return js, blob


def acc_data(js, blob, acc_idx, dtype, comps):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    n = acc['count'] * comps
    return np.frombuffer(blob, dtype=dtype, count=n, offset=off).reshape(-1, comps).copy()


def acc_mat4(js, blob, acc_idx):
    # glTF MAT4 accessors are COLUMN-major — transpose on read.
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    raw = np.frombuffer(blob, dtype=np.float32, count=acc['count'] * 16,
                        offset=off).reshape(-1, 4, 4)
    return raw.transpose(0, 2, 1).copy()


def main():
    out_path, twin_plain_path, twin_orig_path, unrigged_path = sys.argv[1:5]
    fails, warns = [], []

    def check(name, ok, detail=''):
        print(f"{'PASS' if ok else 'FAIL'}  {name}  {detail}")
        if not ok:
            fails.append(name)

    def warn(name, detail=''):
        print(f'WARN  {name}  {detail}')
        warns.append(name)

    jo, bo = read_glb(out_path)
    jp, bp = read_glb(twin_plain_path)
    jt, bt = read_glb(twin_orig_path)
    ju, bu = read_glb(unrigged_path)

    # V1: skin + joint count
    n_skins = len(jo.get('skins', []))
    n_joints_out = len(jo['skins'][0]['joints']) if n_skins else 0
    n_joints_twin = len(jt['skins'][0]['joints'])
    check('V1 skins/joints', n_skins == 1 and n_joints_out == n_joints_twin,
          f'skins={n_skins} joints_out={n_joints_out} joints_twin={n_joints_twin}')

    # V2/V3: joint nodes verbatim from twin_orig
    orig_joints = jt['skins'][0]['joints']
    out_joints = jo['skins'][0]['joints']
    names_ok = True
    trs_ok = True
    for k, (oj, nj) in enumerate(zip(orig_joints, out_joints)):
        on, nn = jt['nodes'][oj], jo['nodes'][nj]
        if on.get('name') != nn.get('name'):
            names_ok = False
            print(f'  name mismatch joint {k}: {on.get("name")} vs {nn.get("name")}')
        for key in ('translation', 'rotation', 'scale', 'matrix'):
            if on.get(key) != nn.get(key):
                trs_ok = False
                print(f'  TRS mismatch joint {k} ({on.get("name")}) key {key}')
    check('V2 joint names verbatim', names_ok)
    check('V3 joint TRS verbatim', trs_ok)

    # V4: IBM — finite, sane dets, EQUAL to plain twin IBM re-expressed
    # for the baked space: IBM_new = IBM_old @ M^-1 @ S2S3^-1 (the general
    # three-space formula; S2S3 is the output's own Armature root matrix,
    # M = J x IBM from the plain twin). The IBMs must NOT equal the plain
    # twin's IBMs verbatim.
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    from transfer_rig import rest_skin_map, trs_matrix, joint_world_matrices
    M = rest_skin_map(jp, bp)
    root_idx = jo['scenes'][jo.get('scene', 0)]['nodes'][0]
    S2S3 = trs_matrix(jo['nodes'][root_idx])
    ibm_out = acc_mat4(jo, bo, jo['skins'][0]['inverseBindMatrices'])
    ibm_plain = acc_mat4(jp, bp, jp['skins'][0]['inverseBindMatrices'])
    ibm_expect = ibm_plain @ np.linalg.inv(M) @ np.linalg.inv(S2S3)
    finite = bool(np.isfinite(ibm_out).all())
    dets = np.linalg.det(ibm_out)
    det_ok = bool((np.abs(dets) > 1e-6).all() and (np.abs(dets) < 1e6).all())
    max_diff = float(np.abs(ibm_out - ibm_expect).max()) if ibm_out.shape == ibm_expect.shape else float('inf')
    check('V4 IBM finite/sane/re-expressed-for-S3', finite and det_ok and max_diff < 1e-4,
          f'finite={finite} det_range=[{dets.min():.4g},{dets.max():.4g}] '
          f'max_diff_vs_expected={max_diff:.3g} shape={ibm_out.shape}')

    # V5/V6: joints + weights
    mu = jo['meshes'][0]['primitives'][0]
    n_pos = jo['accessors'][mu['attributes']['POSITION']]['count']
    joints = acc_data(jo, bo, mu['attributes']['JOINTS_0'], np.uint8, 4)
    weights = acc_data(jo, bo, mu['attributes']['WEIGHTS_0'], np.uint8, 4)
    wsum = weights.astype(np.int32).sum(1)
    check('V5 joints/weights valid',
          int(joints.max()) < n_joints_out and int(wsum.min()) >= 250 and int(wsum.max()) <= 255,
          f'max_joint={int(joints.max())} wsum=[{int(wsum.min())},{int(wsum.max())}]')
    check('V6 counts agree', len(joints) == len(weights) == n_pos,
          f'joints={len(joints)} weights={len(weights)} pos={n_pos}')

    # V7: POSITION bounds == unrigged source
    p_out = acc_data(jo, bo, mu['attributes']['POSITION'], np.float32, 3)
    mu_u = ju['meshes'][0]['primitives'][0]
    p_u = acc_data(ju, bu, mu_u['attributes']['POSITION'], np.float32, 3)
    bdiff = max(float(np.abs(p_out.min(0) - p_u.min(0)).max()),
                float(np.abs(p_out.max(0) - p_u.max(0)).max()))
    n_u = ju['accessors'][mu_u['attributes']['POSITION']]['count']
    check('V7 mesh untouched (bounds/count)', n_pos == n_u and bdiff < 1e-6,
          f'pos={n_pos} vs unrigged={n_u} bounds_diff={bdiff:.3g}')

    # V8: skin linkage + scene + no animations
    mesh_node = next(i for i, n in enumerate(jo['nodes']) if 'mesh' in n)
    skin_ok = jo['nodes'][mesh_node].get('skin') == 0
    scene_nodes = jo['scenes'][0]['nodes']
    root_ok = len(scene_nodes) == 1 and jo['nodes'][scene_nodes[0]].get('skin') is None
    children_ok = True
    for i, n in enumerate(jo['nodes']):
        for c in n.get('children', []):
            if not (0 <= c < len(jo['nodes'])):
                children_ok = False
    check('V8 skin/scene/children/no-anim',
          skin_ok and root_ok and children_ok and 'animations' not in jo,
          f'mesh_node_skin={jo["nodes"][mesh_node].get("skin")} scene_root={scene_nodes} '
          f'children_ok={children_ok} has_anim={"animations" in jo}')

    # V9: weight coverage per joint (warn only)
    used = np.unique(joints[weights > 0])
    unused = sorted(set(range(n_joints_out)) - set(used.tolist()))
    if unused:
        unames = [jo['nodes'][out_joints[u]].get('name') for u in unused[:10]]
        warn('V9 zero-weight joints', f'{len(unused)}/{n_joints_out} joints influence no vertex: {unames}')
    else:
        print(f'PASS  V9 weight coverage  all {n_joints_out} joints influence >= 1 vertex')

    # V10: skeleton aligns with the mesh (root matrix included).
    # Zero-weight joints are SKIPPED: their position cannot affect the mesh
    # (no vertex is bound to them), and the source rigs carry known damage
    # there (Cain's RightHandThumb3 sits 45 cm outside the body in the
    # TWIN itself — inherited, not introduced by the transfer).
    W = joint_world_matrices(jo)
    jpos = np.array([W[j][:3, 3] for j in out_joints])
    bmin, bmax = p_out.min(0) - 0.10, p_out.max(0) + 0.10
    inside = ((jpos >= bmin) & (jpos <= bmax)).all(1)
    weighted = np.zeros(len(out_joints), dtype=bool)
    weighted[list(used)] = True
    check_idx = [k for k in range(len(out_joints)) if weighted[k]]
    bad = [jo['nodes'][out_joints[k]].get('name') for k in check_idx if not inside[k]]
    skipped = [jo['nodes'][out_joints[k]].get('name') for k in range(len(out_joints)) if not weighted[k]]
    hips_i = next((k for k, j in enumerate(out_joints)
                   if jo['nodes'][j].get('name') == 'Hips'), None)
    hips_ok = True
    hips_detail = ''
    if hips_i is not None:
        hy = jpos[hips_i][1]
        y0, y1 = p_out[:, 1].min(), p_out[:, 1].max()
        hips_ok = (y0 + 0.3 * (y1 - y0)) <= hy <= (y0 + 0.7 * (y1 - y0))
        hips_detail = f'hips_y={hy:.3f} mesh_y=[{y0:.3f},{y1:.3f}]'
    check('V10 skeleton aligns with mesh',
          not bad and hips_ok,
          f'weighted joints inside bbox={len(check_idx) - len(bad)}/{len(check_idx)} '
          f'skipped zero-weight={skipped} {hips_detail}')
    if bad:
        print(f'  weighted joints outside bbox: {bad[:10]}')

    # V11: each weighted joint sits near the centroid of the verts it
    # influences (THE gate for twisted-twin skeleton placement: a clean
    # transfer measures 50-100 mm on major joints — the centroid is a
    # segment center, not the joint — while a skeleton rotated off the
    # mesh measures 200-670 mm, as the a3 twin itself does).
    # The gate is TWIN-RELATIVE on the max: Tripo's source rigs carry
    # sloppy weights (a thumb joint with tiny weights across the whole
    # hand), so the twin ITSELF can exceed any absolute max — Cain's twin
    # measures max 319 mm, and the output tracks it EXACTLY (319 mm,
    # same joints, same order). The transfer is faithful if it is no
    # worse than its source; the absolute median gate (< 150 mm) is what
    # catches a skeleton genuinely rotated off the mesh.
    p_out64 = p_out.astype(np.float64)
    dists = {}
    for k in check_idx:
        m = (joints == k) & (weights > 0)
        rows = np.where(m.any(axis=1))[0]
        if len(rows) >= 1000:
            cen = p_out64[rows].mean(0)
            dists[jo['nodes'][out_joints[k]].get('name')] = float(np.linalg.norm(cen - jpos[k]))
    # Twin's own distances, same metric (skinned rest mesh in S2 via M).
    mp_t = jp['meshes'][0]['primitives'][0]
    p_twin = acc_data(jp, bp, mp_t['attributes']['POSITION'], np.float32, 3).astype(np.float64)
    j_twin = acc_data(jp, bp, mp_t['attributes']['JOINTS_0'], np.uint8, 4)
    w_twin = acc_data(jp, bp, mp_t['attributes']['WEIGHTS_0'], np.uint8, 4)
    p_twin_s2 = (p_twin @ M[:3, :3].T) + M[:3, 3]
    Wt = joint_world_matrices(jp)
    twin_joints = jp['skins'][0]['joints']
    jpos_t = np.array([Wt[j][:3, 3] for j in twin_joints])
    dists_t = {}
    for k in range(len(twin_joints)):
        m = (j_twin == k) & (w_twin > 0)
        rows = np.where(m.any(axis=1))[0]
        if len(rows) >= 1000:
            cen = p_twin_s2[rows].mean(0)
            dists_t[jp['nodes'][twin_joints[k]].get('name')] = float(np.linalg.norm(cen - jpos_t[k]))
    if dists:
        dvals = np.array(list(dists.values()))
        twin_max = float(max(dists_t.values())) if dists_t else float('inf')
        worst = sorted(dists.items(), key=lambda kv: -kv[1])[:3]
        check('V11 joints near their weighted verts',
              float(np.median(dvals)) < 0.150 and float(dvals.max()) <= twin_max + 0.020,
              f'median={float(np.median(dvals)) * 1000:.0f} mm max={float(dvals.max()) * 1000:.0f} mm '
              f'twin_max={twin_max * 1000:.0f} mm '
              f'worst={[(n, round(d * 1000)) for n, d in worst]} n={len(dvals)}')
    else:
        warn('V11 joints near their weighted verts', 'no joint has >= 1000 weighted verts')

    print(f'\nRESULT: {"ALL PASS" if not fails else "FAILURES: " + ",".join(fails)}'
          f'  ({len(warns)} warnings)')
    sys.exit(0 if not fails else 1)


if __name__ == '__main__':
    main()
