#!/usr/bin/env python3
"""Compare skeletons across many GLBs: joint names/order/count + bind-pose translations.
Usage: python3 compare_skeletons.py <glb...> [--out FILE]
Writes a comparison report; prints summary to stdout.
"""
import json, struct, sys, os, hashlib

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
    # bind-pose translations for a few key joints
    t = {}
    for key in ('J_Hips', 'J_Spine1', 'J_Chest', 'J_Neck', 'J_Head',
                'J_Shoulder_R', 'J_Shoulder_L', 'J_Elbow_R', 'J_Elbow_L',
                'J_Hip_R', 'J_Hip_L', 'J_Knee_R', 'J_Knee_L', 'J_Ankle_R', 'J_Ankle_L'):
        if key in names:
            n = nodes[joints[names.index(key)]]
            t[key] = n.get('translation')
    # hierarchy: parent of each joint (by name)
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    hier = {}
    for ji, nidx in enumerate(joints):
        p = parent.get(nidx)
        hier[names[ji]] = nodes[p].get('name') if p is not None else None
    return {
        'path': path, 'names': names, 'count': len(names),
        'hash': hashlib.sha256('|'.join(names).encode()).hexdigest()[:16],
        'translations': t, 'hierarchy': hier,
        'mesh_count': len(j.get('meshes', [])),
        'node_count': len(nodes),
    }

def main():
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    out = None
    for i, a in enumerate(sys.argv):
        if a == '--out' and i + 1 < len(sys.argv):
            out = sys.argv[i + 1]
    results = []
    for p in args:
        try:
            s = skeleton(p)
            if s is None:
                print(f"NO SKIN: {p}")
                continue
            results.append(s)
            print(f"{os.path.basename(p)}: {s['count']} joints hash={s['hash']} meshes={s['mesh_count']}")
        except Exception as e:
            print(f"!!! {p}: {e}")
    if not results:
        return
    # universality check
    hashes = {}
    for r in results:
        hashes.setdefault(r['hash'], []).append(os.path.basename(r['path']))
    print(f"\n=== universality: {len(hashes)} distinct joint-list hashes across {len(results)} GLBs ===")
    for h, files in hashes.items():
        print(f"  {h}: {len(files)} files — {', '.join(files[:6])}{'...' if len(files) > 6 else ''}")
    # diff vs first
    base = results[0]
    for r in results[1:]:
        if r['names'] != base['names']:
            bset, rset = set(base['names']), set(r['names'])
            print(f"  DIFF {os.path.basename(r['path'])} vs {os.path.basename(base['path'])}: "
                  f"only-in-base={sorted(bset - rset)[:10]} only-in-this={sorted(rset - bset)[:10]}")
            # order check
            common = [n for n in base['names'] if n in rset]
            if [n for n in r['names'] if n in set(common)] != common:
                print("    ORDER differs on common joints")
    # translations comparison
    print("\n=== bind-pose translations (key joints) ===")
    keys = list(results[0]['translations'].keys())
    hdr = "joint".ljust(16) + "".join(os.path.basename(r['path'])[:18].ljust(20) for r in results[:6])
    print(hdr)
    for k in keys:
        row = k.ljust(16)
        for r in results[:6]:
            v = r['translations'].get(k)
            row += (str([round(x, 3) for x in v]) if v else "—").ljust(20)
        print(row)
    if out:
        with open(out, 'w') as f:
            json.dump({'results': results, 'hashes': {h: fs for h, fs in hashes.items()}},
                      f, indent=1)
        print(f"\nwrote {out}")

if __name__ == '__main__':
    main()
