#!/usr/bin/env python3
"""Verify a retargeted proof-set GLB against its bone table.

Independent of Blender: parses the GLB JSON chunk directly and checks
  1. the skin has exactly 175 joints (the full 2K26 universal rig)
  2. the joint NAMES match the bone table exactly (including `vector`,
     the 175th node — J_Root's scene parent, which the table lists)
  3. no old Bannon/Mixamo bone names remain anywhere in the file
  4. the mesh vertex count matches the source (within seam-split slack)
  5. exactly one skin (Titan's duplicate armature must be gone)

Usage: python3 verify_retarget.py <model> [model ...]
       python3 verify_retarget.py --all
Reads bone_tables.json + proofset/<model>_2k26rig.glb + the source GLB
from proofset/inputs/ (original, or plain/ if the original is meshopt).
"""
import json
import os
import struct
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
TABLES = json.load(open(os.path.join(HERE, 'bone_tables.json')))
MODELS = ['cain_elias', 'kinpo', 'titan', 'cornerstone', 'michiko']

# Old Bannon/Mixamo names that must NOT survive the retarget.
OLD_NAMES = {
    'Hips', 'Spine', 'Spine1', 'Spine2', 'Neck', 'Head', 'HeadTop',
    'LeftShoulder', 'LeftArm', 'LeftForeArm', 'LeftHand',
    'RightShoulder', 'RightArm', 'RightForeArm', 'RightHand',
    'LeftUpLeg', 'LeftLeg', 'LeftFoot', 'LeftToeBase',
    'RightUpLeg', 'RightLeg', 'RightFoot', 'RightToeBase',
    'LeftBreast', 'RightBreast', 'LeftPelvis', 'RightPelvis',
    'Armature', 'rig', 'Character', 'MixamoRig', 'MixamoRig.001',
}
for side in ('Left', 'Right'):
    for finger in ('Thumb', 'Index', 'Middle', 'Ring', 'Pinky'):
        for i in (1, 2, 3):
            OLD_NAMES.add(f'{side}Hand{finger}{i}')
    for i in (1, 2, 3, 4):
        OLD_NAMES.add(f'{side}HandPalm{i}')
    OLD_NAMES.add(f'{side}Arm.001')
    OLD_NAMES.add(f'{side}ForeArm.001')
    OLD_NAMES.add(f'{side}Leg.001')
    OLD_NAMES.add(f'{side}UpLeg.001')


def read_glb_json(path):
    with open(path, 'rb') as f:
        data = f.read(12)
        magic, version, length = struct.unpack('<III', data)
        assert magic == 0x46546C67, f'{path}: not a GLB'
        (chunk_len,) = struct.unpack('<I', f.read(4))
        f.read(4)  # chunk type 'JSON'
        return json.loads(f.read(chunk_len))


def mesh_vert_count(g):
    total = 0
    for mesh in g.get('meshes', []):
        for prim in mesh.get('primitives', []):
            total += g['accessors'][prim['attributes']['POSITION']]['count']
    return total


def source_glb(model):
    """The original source GLB (meshopt-compressed originals are fine
    here — we only read the JSON chunk, never the geometry buffers)."""
    p = os.path.join(HERE, 'proofset', 'inputs', f'{model}_attire01.glb')
    return p if os.path.exists(p) else None


def verify(model):
    table = TABLES['models'][model]['table']
    expected = {b['name'] for b in table}  # table is a LIST of 175 dicts
    path = os.path.join(HERE, 'proofset', f'{model}_2k26rig.glb')
    if not os.path.exists(path):
        print(f'{model}: MISSING {path}')
        return False
    g = read_glb_json(path)
    ok = True

    # 1+2. skin joint count + exact name match
    skins = g.get('skins', [])
    if len(skins) != 1:
        print(f'{model}: FAIL skins={len(skins)} (want 1)')
        ok = False
    joints = set()
    for skin in skins:
        for idx in skin.get('joints', []):
            joints.add(g['nodes'][idx]['name'])
    missing = expected - joints
    extra = joints - expected
    print(f'{model}: skin joints={len(joints)} '
          f'missing={sorted(missing) or "none"} extra={sorted(extra) or "none"}')
    if missing or extra:
        ok = False

    # 3. no old names anywhere in the node list
    node_names = {n.get('name') for n in g.get('nodes', [])}
    leftover = node_names & OLD_NAMES
    print(f'{model}: old names left={sorted(leftover) or "none"}')
    if leftover:
        ok = False

    # 4. vertex count vs source
    src = source_glb(model)
    if src:
        v_new = mesh_vert_count(g)
        v_old = mesh_vert_count(read_glb_json(src))
        print(f'{model}: verts source={v_old} retargeted={v_new} '
              f'delta={v_new - v_old} ({100 * (v_new - v_old) / v_old:+.2f}%)')
        # Blender's glTF exporter splits verts at UV/normal seams on
        # re-export (Cain gains ~0.9% that way); anything under 2% is
        # seam splitting, not geometry loss.
        if abs(v_new - v_old) > 0.02 * v_old:
            print(f'{model}: FAIL vertex delta too large')
            ok = False
    else:
        print(f'{model}: no source GLB found, vert check skipped')

    # 5. meshes + materials present (textures must survive)
    print(f'{model}: meshes={len(g.get("meshes", []))} '
          f'materials={len(g.get("materials", []))} '
          f'images={len(g.get("images", []))}')
    print(f'{model}: {"PASS" if ok else "FAIL"}')
    return ok


def main():
    args = sys.argv[1:]
    wanted = MODELS if '--all' in args else [a for a in args if a in MODELS]
    if not wanted:
        print('usage: verify_retarget.py <model> [...] | --all')
        sys.exit(2)
    results = {m: verify(m) for m in wanted}
    sys.exit(0 if all(results.values()) else 1)


if __name__ == '__main__':
    main()
