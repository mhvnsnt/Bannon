#!/usr/bin/env python3
"""A9/A10 audit probe for reconvert-waves lane.
Runs bone-twist lane's check_skeleton_upright (A9) + check_no_vector_weight (A10)
from verify_gate.py on every GLB under audit/, plus reports J_Head/J_Foot heights.
Usage: python3 audit_probe.py [audit_dir] [out_tsv]
"""
import sys, os, json, struct

sys.path.insert(0, '/home/hatch/workspace/bannon-full-2k26-pull/bone-twist/tools')
import verify_gate as vg

def probe(path):
    js, binary = vg.load_glb(path)
    # world positions for head/foot numbers
    wp = vg._node_world_positions(js)
    nodes = js.get('nodes', [])
    name_to_i = {n.get('name'): i for i, n in enumerate(nodes)}
    head_y = foot_y = None
    for cand in ('J_Head',):
        if cand in name_to_i:
            head_y = wp[name_to_i[cand]][1]
    for cand in ('J_Foot_L', 'J_Foot_R', 'J_Foot'):
        if cand in name_to_i:
            foot_y = wp[name_to_i[cand]][1]
            break
    njoints = 0
    for sk in js.get('skins', []):
        njoints = max(njoints, len(sk.get('joints', [])))
    log = []
    vg.check_skeleton_upright(js, binary, log)
    vg.check_no_vector_weight(js, binary, log)
    a9 = next((ok for name, ok, _ in log if name.startswith('A9')), None)
    a10 = next((ok for name, ok, _ in log if name.startswith('A10')), None)
    detail = '; '.join(d for _, _, d in log)
    return a9, a10, head_y, foot_y, njoints, detail

def main():
    audit_dir = sys.argv[1] if len(sys.argv) > 1 else 'audit'
    out_path = sys.argv[2] if len(sys.argv) > 2 else 'audit_results.tsv'
    rows = []
    for root, _, files in os.walk(audit_dir):
        for f in sorted(files):
            if f.endswith('.glb'):
                p = os.path.join(root, f)
                rel = os.path.relpath(p, audit_dir)
                try:
                    a9, a10, hy, fy, nj, detail = probe(p)
                    rows.append((rel, a9, a10, hy, fy, nj, detail))
                    print(f"{rel}\tA9={a9}\tA10={a10}\thead={hy if hy is None else round(hy,3)}\tfoot={fy if fy is None else round(fy,3)}\tjoints={nj}", flush=True)
                except Exception as e:
                    rows.append((rel, None, None, None, None, None, f'ERROR {e}'))
                    print(f"{rel}\tERROR {e}", flush=True)
    with open(out_path, 'w') as out:
        for r in rows:
            out.write('\t'.join('' if x is None else str(x) for x in r) + '\n')
    nfail = sum(1 for r in rows if r[1] is False or r[2] is False)
    print(f'TOTAL {len(rows)} FAIL(A9 or A10) {nfail}')

if __name__ == '__main__':
    main()
