import sys, os, glob
sys.path.insert(0, 'repo/tools/mcd2glb')
import verify_gate as vg

def run(path):
    js, binary = vg.load_glb(path)
    log = []
    vg.check_indices(js, binary, log)
    name, ok, detail = log[0]
    return ok, detail

targets = [
    ('NEGATIVE (pre-fix C_00, expect FAIL)', '/home/hatch/workspace/bannon-real-crowd-arena/converted/C_00.glb', False),
    ('LANE FIXED LOD0 (expect PASS)', '/home/hatch/workspace/bannon-real-crowd-arena/converted/C_00_fixed.glb', True),
    ('LOD0 head-unindexed (expect FAIL)', '/home/hatch/workspace/bannon-real-crowd-arena/converted/C_00_LOD0.glb', False),
    ('MY FULL FIXED (expect PASS)', 'verify/C_00_new_full.glb', True),
    ('MY LOD0 (expect PASS)', 'verify/C_00_new_lod0.glb', True),
    ('MY GABLE (expect PASS)', 'verify/gable_new.glb', True),
]
fails = 0
for label, path, expect in targets:
    ok, detail = run(path)
    verdict = 'PASS' if ok else 'FAIL'
    match = 'OK' if ok == expect else '** MISMATCH **'
    if ok != expect: fails += 1
    print(f"[{verdict}] {label}: {detail} {match}")

print("\n=== REGRESSION: 31 render-fixed GLBs (all must PASS A0) ===")
glbs = sorted(glob.glob('/home/hatch/workspace/joemashups-wireup/converted-textured/*.glb'))
print(f"found {len(glbs)} GLBs")
npass = 0
for g in glbs:
    ok, detail = run(g)
    if not ok:
        print(f"[FAIL] {os.path.basename(g)}: {detail}")
    npass += ok
print(f"A0 regression: {npass}/{len(glbs)} PASS")
if fails or npass != len(glbs):
    sys.exit(1)
print("\nALL GATE CHECKS AS EXPECTED")
