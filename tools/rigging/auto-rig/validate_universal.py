#!/usr/bin/env python3
"""validate_universal.py — NUMERIC validation of a transfer_rig.py universal-mode output.

Usage:
  python3 validate_universal.py <out.glb> <reference.glb> <unrigged.glb>

Checks (all must PASS; any FAIL exits 1 with the reason):
  V1  output has exactly 1 skin; joint count == reference's joint count
  V2  joint node NAMES (in skin order) identical to the reference (verbatim copy)
  V3  joint node TRS + children identical to the reference (verbatim copy)
  V4  IBM matrices: BYTE-IDENTICAL to the reference's IBMs (verbatim copy),
      finite, sane determinants
  V5  JOINTS_0 max index < n_joints; WEIGHTS_0 row sums in [0.99, 1.01];
      zero verts with zero total weight
  V6  JOINTS_0/WEIGHTS_0 count == POSITION count == unrigged POSITION count,
      per primitive
  V7  mesh untouched: POSITION/NORMAL/TEXCOORD_0/indices accessor BYTES
      identical to the unrigged source, per primitive; materials/images
      unchanged
  V8  every mesh node has skin=0; scene root valid; all children refs valid;
      skeleton set and in the joint list; no animations
  V9  weight coverage: the zero-weight joint SET matches the reference's
      (helpers legitimately have zero weights — the donor itself has ~53);
      warn on any difference
  V10 donor-relative skeleton placement: per-joint weighted centroid on the
      output vs on the reference (same joint, mesh space) — median < 50 mm,
      p90 < 100 mm. ABSOLUTE V10/V11 (joint world pos vs centroid) FAIL BY
      DESIGN on 2K files: the Y-down skeleton puts J_Head 1.45 m from its
      weighted centroid on the REFERENCE itself (ROTATION_FRAME.md). The
      donor-relative check is the meaningful one: the transfer is faithful
      if Sting's weights sit where Cody's weights sit.
  V11 rest identity: numpy skinning at rest reproduces the mesh positions
      (max delta < 1e-5 m) — proves the skin assembly (accessor wiring,
      joint order, IBM alignment) is correct.
"""
import json
import os
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942

_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}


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


def acc_bytes(js, blob, acc_idx):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    return blob[off:off + bv['byteLength']]


def acc_data(js, blob, acc_idx, dtype, comps):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    n = acc['count'] * comps
    return np.frombuffer(blob, dtype=dtype, count=n, offset=off).reshape(-1, comps).copy()


def acc_typed(js, blob, acc_idx):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    dt = _COMP_DTYPES[acc['componentType']]
    n = acc['count'] * _COMP_N[acc['type']]
    return np.frombuffer(blob, dtype=dt, count=n, offset=off).reshape(
        -1, _COMP_N[acc['type']]).copy()


def acc_mat4(js, blob, acc_idx):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    raw = np.frombuffer(blob, dtype=np.float32, count=acc['count'] * 16,
                        offset=off).reshape(-1, 4, 4)
    return raw.transpose(0, 2, 1).copy()


def iter_prims(js):
    for mi, m in enumerate(js.get('meshes', [])):
        for pi, p in enumerate(m['primitives']):
            yield mi, m.get('name', f'mesh{mi}'), pi, p


def main():
    out_path, ref_path, unrigged_path = sys.argv[1:4]
    fails, warns = [], []

    def check(name, ok, detail=''):
        print(f"{'PASS' if ok else 'FAIL'}  {name}  {detail}")
        if not ok:
            fails.append(name)

    def warn(name, detail=''):
        print(f'WARN  {name}  {detail}')
        warns.append(name)

    jo, bo = read_glb(out_path)
    jr, br = read_glb(ref_path)
    ju, bu = read_glb(unrigged_path)

    # V1
    n_skins = len(jo.get('skins', []))
    n_joints_out = len(jo['skins'][0]['joints']) if n_skins else 0
    n_joints_ref = len(jr['skins'][0]['joints'])
    check('V1 skins/joints', n_skins == 1 and n_joints_out == n_joints_ref,
          f'skins={n_skins} joints_out={n_joints_out} joints_ref={n_joints_ref}')

    # V2/V3: joint nodes verbatim from the reference
    ref_joints = jr['skins'][0]['joints']
    out_joints = jo['skins'][0]['joints']
    names_ok, trs_ok, child_ok = True, True, True
    ref_name_of = {}
    for k, oj in enumerate(ref_joints):
        ref_name_of[oj] = jr['nodes'][oj].get('name')
    for k, (oj, nj) in enumerate(zip(ref_joints, out_joints)):
        on, nn = jr['nodes'][oj], jo['nodes'][nj]
        if on.get('name') != nn.get('name'):
            names_ok = False
            print(f'  name mismatch joint {k}: {on.get("name")} vs {nn.get("name")}')
        for key in ('translation', 'rotation', 'scale', 'matrix'):
            if on.get(key) != nn.get(key):
                trs_ok = False
                print(f'  TRS mismatch joint {k} ({on.get("name")}) key {key}')
        oc = [ref_name_of[c] for c in on.get('children', [])]
        nc = [jo['nodes'][c].get('name') for c in nn.get('children', [])]
        if oc != nc:
            child_ok = False
            print(f'  children mismatch joint {k} ({on.get("name")}): {oc} vs {nc}')
    check('V2 joint names verbatim', names_ok)
    check('V3 joint TRS + children verbatim', trs_ok and child_ok)

    # V4: IBM byte-identical to the reference
    ibm_out_b = acc_bytes(jo, bo, jo['skins'][0]['inverseBindMatrices'])
    ibm_ref_b = acc_bytes(jr, br, jr['skins'][0]['inverseBindMatrices'])
    ibm_out = acc_mat4(jo, bo, jo['skins'][0]['inverseBindMatrices'])
    finite = bool(np.isfinite(ibm_out).all())
    dets = np.linalg.det(ibm_out)
    det_ok = bool((np.abs(dets) > 1e-6).all() and (np.abs(dets) < 1e6).all())
    check('V4 IBM byte-identical/finite/sane',
          ibm_out_b == ibm_ref_b and finite and det_ok,
          f'bytes_equal={ibm_out_b == ibm_ref_b} finite={finite} '
          f'det_range=[{dets.min():.4g},{dets.max():.4g}]')

    # V5/V6/V7 per primitive
    v5_ok, v6_ok, v7_ok = True, True, True
    tot_verts = 0
    zero_w_verts = 0
    used_joints = set()
    mesh_names_out = [m.get('name') for m in jo['meshes']]
    mesh_names_u = [m.get('name') for m in ju['meshes']]
    if mesh_names_out != mesh_names_u:
        v7_ok = False
        print('  mesh name list differs from unrigged source')
    prims_out = list(iter_prims(jo))
    prims_u = list(iter_prims(ju))
    if len(prims_out) != len(prims_u):
        v6_ok = False
        print(f'  primitive count differs: out={len(prims_out)} unrigged={len(prims_u)}')
    for (mi, mname, pi, p), (_, _, _, pu) in zip(prims_out, prims_u):
        n_pos = jo['accessors'][p['attributes']['POSITION']]['count']
        n_pos_u = ju['accessors'][pu['attributes']['POSITION']]['count']
        tot_verts += n_pos
        if n_pos != n_pos_u:
            v6_ok = False
            print(f'  {mname}: POSITION count {n_pos} vs unrigged {n_pos_u}')
        if 'JOINTS_0' not in p['attributes'] or 'WEIGHTS_0' not in p['attributes']:
            v5_ok = False
            print(f'  {mname}: missing JOINTS_0/WEIGHTS_0')
            continue
        joints = acc_data(jo, bo, p['attributes']['JOINTS_0'], np.uint8, 4)
        weights = acc_data(jo, bo, p['attributes']['WEIGHTS_0'], np.float32, 4)
        if len(joints) != n_pos or len(weights) != n_pos:
            v6_ok = False
            print(f'  {mname}: skin counts {len(joints)}/{len(weights)} vs pos {n_pos}')
        wsum = weights.astype(np.float64).sum(1)
        if int(joints.max()) >= n_joints_out or wsum.min() < 0.99 or wsum.max() > 1.01:
            v5_ok = False
            print(f'  {mname}: max_joint={int(joints.max())} '
                  f'wsum=[{wsum.min():.4f},{wsum.max():.4f}]')
        zero_w_verts += int((wsum == 0).sum())
        used_joints |= set(np.unique(joints[weights > 0]).tolist())
        # V7: mesh accessor bytes identical
        for key in ('POSITION', 'NORMAL', 'TEXCOORD_0'):
            if key in p['attributes'] or key in pu['attributes']:
                if key not in p['attributes'] or key not in pu['attributes']:
                    v7_ok = False
                    print(f'  {mname}: {key} presence differs')
                elif acc_bytes(jo, bo, p['attributes'][key]) != acc_bytes(
                        ju, bu, pu['attributes'][key]):
                    v7_ok = False
                    print(f'  {mname}: {key} bytes differ from unrigged source')
        if ('indices' in p) != ('indices' in pu):
            v7_ok = False
            print(f'  {mname}: indices presence differs')
        elif 'indices' in p and acc_bytes(jo, bo, p['indices']) != acc_bytes(
                ju, bu, pu['indices']):
            v7_ok = False
            print(f'  {mname}: indices bytes differ from unrigged source')
        if p.get('material') != pu.get('material'):
            v7_ok = False
            print(f'  {mname}: material differs')
    check('V5 joints/weights valid', v5_ok and zero_w_verts == 0,
          f'zero-weight verts={zero_w_verts} total verts={tot_verts}')
    check('V6 counts agree', v6_ok)
    check('V7 mesh untouched (accessor bytes)',
          v7_ok and len(jo.get('materials', [])) == len(ju.get('materials', []))
          and len(jo.get('images', [])) == len(ju.get('images', []))
          and len(jo.get('textures', [])) == len(ju.get('textures', [])),
          f'materials={len(jo.get("materials", []))} '
          f'images={len(jo.get("images", []))} '
          f'textures={len(jo.get("textures", []))}')

    # V8: skin linkage + scene + skeleton + no animations
    mesh_nodes = [i for i, n in enumerate(jo['nodes']) if 'mesh' in n]
    skin_ok = all(jo['nodes'][i].get('skin') == 0 for i in mesh_nodes)
    children_ok = True
    for i, n in enumerate(jo['nodes']):
        for c in n.get('children', []):
            if not (0 <= c < len(jo['nodes'])):
                children_ok = False
    skel = jo['skins'][0].get('skeleton')
    skel_ok = skel is not None and skel in out_joints
    scene_ok = len(jo['scenes']) >= 1 and all(
        0 <= n < len(jo['nodes']) for n in jo['scenes'][0]['nodes'])
    check('V8 skin/scene/skeleton/no-anim',
          skin_ok and children_ok and skel_ok and scene_ok
          and 'animations' not in jo,
          f'mesh_nodes_skinned={len(mesh_nodes)} skeleton={skel} '
          f'children_ok={children_ok} has_anim={"animations" in jo}')

    # V9: zero-weight joint set vs the reference's
    used_ref = set()
    for _, _, _, p in iter_prims(jr):
        at = p['attributes']
        if 'JOINTS_0' not in at:
            continue
        j = acc_data(jr, br, at['JOINTS_0'], np.uint8, 4)
        w = acc_data(jr, br, at['WEIGHTS_0'], np.float32, 4)
        used_ref |= set(np.unique(j[w > 0]).tolist())
    unused_out = set(range(n_joints_out)) - used_joints
    unused_ref = set(range(n_joints_ref)) - used_ref
    if unused_out == unused_ref:
        print(f'PASS  V9 zero-weight joint set matches reference  '
              f'({len(unused_out)}/{n_joints_out} zero-weight, same set)')
    else:
        warn('V9 zero-weight joint set differs from reference',
             f'out-only={[jo["nodes"][out_joints[k]].get("name") for k in sorted(unused_out - unused_ref)][:8]} '
             f'ref-only={[jr["nodes"][ref_joints[k]].get("name") for k in sorted(unused_ref - unused_out)][:8]}')

    # V10: donor-relative weighted centroids (the meaningful placement gate
    # for 2K files — see the module docstring).
    def centroids(js, blob):
        """joint index -> (centroid (3,), vert count) over all prims."""
        acc_c = {}
        for _, _, _, p in iter_prims(js):
            at = p['attributes']
            if 'JOINTS_0' not in at:
                continue
            pos = acc_typed(js, blob, at['POSITION']).astype(np.float64)
            j = acc_data(js, blob, at['JOINTS_0'], np.uint8, 4)
            w = acc_data(js, blob, at['WEIGHTS_0'], np.float32, 4).astype(np.float64)
            for c in range(4):
                m = w[:, c] > 0
                if not m.any():
                    continue
                for k in np.unique(j[m, c]):
                    sel = m & (j[:, c] == k)
                    wsel = w[sel, c]
                    s, n = acc_c.get(int(k), (np.zeros(3), 0.0))
                    acc_c[int(k)] = (s + (pos[sel] * wsel[:, None]).sum(0),
                                     n + float(wsel.sum()))
        return {k: (s / n, n) for k, (s, n) in acc_c.items() if n > 0}

    c_out = centroids(jo, bo)
    c_ref = centroids(jr, br)
    dists = {}
    for k in sorted(set(c_out) & set(c_ref)):
        if c_out[k][1] >= 100 and c_ref[k][1] >= 100:
            dists[jo['nodes'][out_joints[k]].get('name')] = float(
                np.linalg.norm(c_out[k][0] - c_ref[k][0]))
    if dists:
        dvals = np.array(list(dists.values()))
        worst = sorted(dists.items(), key=lambda kv: -kv[1])[:5]
        check('V10 centroids donor-relative',
              float(np.median(dvals)) < 0.050
              and float(np.percentile(dvals, 90)) < 0.100,
              f'median={float(np.median(dvals)) * 1000:.0f} mm '
              f'p90={float(np.percentile(dvals, 90)) * 1000:.0f} mm '
              f'max={float(dvals.max()) * 1000:.0f} mm '
              f'worst={[(n, round(d * 1000)) for n, d in worst]} n={len(dvals)}')
    else:
        warn('V10 centroids donor-relative', 'no joint has >= 100 weighted verts on both')

    # V11: rest identity — numpy skinning at rest reproduces positions.
    # (J x IBM = I for every joint, weights sum to 1, so this is exact by
    # construction; it catches accessor wiring / joint order / IBM errors.)
    sys.path.insert(0, os.path.expanduser('~/workspace/bannon-auto-rig'))
    from transfer_rig import joint_world_matrices
    W = joint_world_matrices(jo)
    ibm = acc_mat4(jo, bo, jo['skins'][0]['inverseBindMatrices'])
    skin_mats = np.stack([W[j] @ ibm[k] for k, j in enumerate(out_joints)])
    max_delta = 0.0
    for _, mname, _, p in iter_prims(jo):
        at = p['attributes']
        pos = acc_typed(jo, bo, at['POSITION']).astype(np.float64)
        j = acc_data(jo, bo, at['JOINTS_0'], np.uint8, 4)
        w = acc_data(jo, bo, at['WEIGHTS_0'], np.float32, 4).astype(np.float64)
        v_h = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
        out = np.zeros((len(pos), 3))
        for c in range(4):
            M = skin_mats[j[:, c]]  # (n,4,4)
            t = np.einsum('nij,nj->ni', M, v_h)[:, :3]
            out += t * w[:, c][:, None]
        max_delta = max(max_delta, float(np.abs(out - pos).max()))
    check('V11 rest identity (numpy skinning)', max_delta < 1e-5,
          f'max |skinned - rest| = {max_delta:.3g} m')

    print(f'\nRESULT: {"ALL PASS" if not fails else "FAILURES: " + ",".join(fails)}'
          f'  ({len(warns)} warnings)')
    sys.exit(0 if not fails else 1)


if __name__ == '__main__':
    main()
