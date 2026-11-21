#!/usr/bin/env python3
"""Verify the 2K26 universal-rig claim across EVERY local GLB.
- Reference core = Cody Rhodes default_attire.glb joint set (175 joints).
- For each GLB: does its joint set CONTAIN the full core? (subset check)
- For each GLB: does the hierarchy (parent name) agree with Cody on core joints?
- Male vs female: compare bind translations + rotations on core joints
  between Cody (male ref) and each female GLB; report the differing joint set.
Usage: python3 verify_universal.py [--out FILE]
"""
import json, struct, sys, os, glob, math

PAYLOAD = '/home/hatch/workspace/bannon-2k26-models/payload/assets/models/2k26'
JOE = '/home/hatch/workspace/joemashups-wireup/converted'
REF = os.path.join(PAYLOAD, 'cody_rhodes/default_attire.glb')

def load_glb_json(path):
    with open(path, 'rb') as f:
        magic, ver, length = struct.unpack('<III', f.read(12))
        assert magic == 0x46546C67, f"{path}: not a GLB"
        clen, ctype = struct.unpack('<II', f.read(8))
        assert ctype == 0x4E4F534A, f"{path}: first chunk not JSON"
        return json.loads(f.read(clen))

def skeleton(path):
    j = load_glb_json(path)
    nodes = j.get('nodes', [])
    skins = j.get('skins', [])
    if not skins:
        return None
    joints = skins[0].get('joints', [])
    names = [nodes[n].get('name', f'node{n}') for n in joints]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    hier = {}
    trs = {}
    for ji, nidx in enumerate(joints):
        p = parent.get(nidx)
        hier[names[ji]] = nodes[p].get('name') if p is not None else None
        n = nodes[nidx]
        trs[names[ji]] = (n.get('translation'), n.get('rotation'))
    return {'path': path, 'names': names, 'set': set(names),
            'hier': hier, 'trs': trs, 'count': len(names)}

def close(a, b, tol=1e-4):
    if a is None or b is None:
        return a == b
    return all(abs(x - y) <= tol for x, y in zip(a, b))

def quat_close(a, b, tol=1e-3):
    if a is None or b is None:
        return a == b
    # quaternions: q and -q are the same rotation
    d1 = sum((x - y) ** 2 for x, y in zip(a, b))
    d2 = sum((x + y) ** 2 for x, y in zip(a, b))
    return min(d1, d2) <= tol * tol * 4

def main():
    out = None
    for i, a in enumerate(sys.argv):
        if a == '--out' and i + 1 < len(sys.argv):
            out = sys.argv[i + 1]
    ref = skeleton(REF)
    core = ref['set']
    print(f"reference: {REF} — {ref['count']} joints")
    files = sorted(glob.glob(os.path.join(PAYLOAD, '*/*.glb')))
    files = [f for f in files if 'bakedfile01' not in f]
    files += sorted(glob.glob(os.path.join(JOE, '*.glb')))
    print(f"checking {len(files)} GLBs (payload + JOEMASHUPS, no bakedfile01 dups)")
    results = []
    missing_core = []
    hier_mismatch = []
    no_skin = []
    for p in files:
        try:
            s = skeleton(p)
        except Exception as e:
            print(f"!!! {p}: {e}")
            continue
        if s is None:
            no_skin.append(p)
            continue
        miss = sorted(core - s['set'])
        extra = sorted(s['set'] - core)
        hm = [n for n in core & s['set'] if s['hier'].get(n) != ref['hier'].get(n)]
        results.append({'path': p, 'count': s['count'], 'missing': miss,
                        'n_extra': len(extra), 'extra_sample': extra[:8],
                        'hier_mismatch': hm})
        if miss:
            missing_core.append((p, miss))
        if hm:
            hier_mismatch.append((p, hm))
    print(f"\n=== subset check: {len(results)} skinned GLBs ===")
    print(f"  GLBs missing core joints: {len(missing_core)}")
    for p, m in missing_core:
        print(f"    {os.path.basename(p)}: missing {len(m)} — {m[:12]}")
    print(f"  GLBs with hierarchy mismatch on core joints: {len(hier_mismatch)}")
    for p, hm in hier_mismatch:
        print(f"    {os.path.basename(p)}: {hm[:12]}")
    print(f"  GLBs with no skin: {len(no_skin)}")
    for p in no_skin:
        print(f"    {p}")
    counts = sorted(set(r['count'] for r in results))
    print(f"  joint counts seen: {counts}")
    # male vs female variant: compare bind TRS on core joints
    print("\n=== male vs female bind-pose diff (Cody vs each female GLB) ===")
    females = [f for f in files if any(k in f for k in
               ('alexa_bliss', 'bianca_belair', 'iyo_sky', 'liv_morgan',
                'nia_jax', 'rhea_ripley', 'kelly_kelly'))]
    diff_sets = {}
    for f in females:
        s = skeleton(f)
        if s is None:
            continue
        diffs = []
        for n in sorted(core & s['set']):
            rt, rr = ref['trs'][n]
            st, sr = s['trs'][n]
            if not close(rt, st) or not quat_close(rr, sr):
                diffs.append(n)
        diff_sets[os.path.basename(f)] = diffs
        print(f"  {os.path.basename(f)}: {len(diffs)} core joints differ from Cody")
    # intersection: joints that differ in ALL females
    if diff_sets:
        common = set.intersection(*[set(v) for v in diff_sets.values()])
        print(f"  joints differing in ALL {len(diff_sets)} female GLBs: {len(common)}")
        print(f"    {sorted(common)}")
        # union
        union = set.union(*[set(v) for v in diff_sets.values()])
        print(f"  union of differing joints: {len(union)}")
        per_file_extra = {k: sorted(set(v) - common) for k, v in diff_sets.items()}
        for k, v in per_file_extra.items():
            if v:
                print(f"    {k} extra diffs beyond common set: {v}")
    # male vs male: Cody vs other males (face-only expectation)
    print("\n=== male vs male bind-pose diff (Cody vs other male GLBs) ===")
    males = [f for f in files if any(k in f for k in
             ('cm_punk', 'roman_reigns', 'jey_uso', 'big_e', 'rusev',
              'booker_t', 'corey_graves', 'michael_cole', 'mike_rome',
              'referee_', 'pac_26'))]
    for f in males[:12]:
        s = skeleton(f)
        if s is None:
            continue
        diffs = []
        for n in sorted(core & s['set']):
            rt, rr = ref['trs'][n]
            st, sr = s['trs'][n]
            if not close(rt, st) or not quat_close(rr, sr):
                diffs.append(n)
        print(f"  {os.path.basename(f)}: {len(diffs)} diffs — {diffs[:14]}")
    if out:
        with open(out, 'w') as fh:
            json.dump({'results': results, 'female_diffs': diff_sets}, fh, indent=1)
        print(f"\nwrote {out}")

if __name__ == '__main__':
    main()
