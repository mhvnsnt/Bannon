#!/usr/bin/env python3
"""Batch: blood-strip + chest repair + gates for all WK2 rigged GLBs.

Skips wk2_015 (already fixed + validated as the pilot). For each other
wk2_rigged/*.glb: strip_blood.py (no-op if no blood mesh) ->
repair_wk_chest.py -> validate_retarget.py (V1-V9) ->
check_flip_symptoms.py. Prints one compact line per file.
Usage: batch_fix_wk2.py (run from this dir)
"""
import glob, json, os, subprocess, sys

HERE = os.path.dirname(os.path.abspath(__file__))
REF = '/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb'
SKIP = {'wk2_015_rigged'}


def run(cmd):
    r = subprocess.run(cmd, capture_output=True, text=True, cwd=HERE)
    return r.returncode, (r.stdout + r.stderr).strip()


def main():
    files = sorted(glob.glob(os.path.join(HERE, 'wk2_rigged', '*.glb')))
    print(f'{len(files)} rigged WK2 GLBs')
    results = {}
    for path in files:
        name = os.path.splitext(os.path.basename(path))[0]
        if name in SKIP:
            print(f'{name}: SKIP (pilot, already fixed)')
            results[name] = 'pilot'
            continue
        src_name = name.replace('_rigged', '')
        src = os.path.join(HERE, 'wk2_glbs', src_name + '.glb')
        rc1, o1 = run([sys.executable, 'strip_blood.py', path])
        blood = o1.split(':')[-1].strip() if rc1 == 0 else f'ERR {o1[-100:]}'
        rc2, o2 = run([sys.executable, 'repair_wk_chest.py', path])
        if rc2 != 0:
            print(f'{name}: REPAIR FAILED: {o2[-200:]}')
            results[name] = 'repair-fail'
            continue
        chest = o2.strip().split('touched=')[-1]
        rc3, o3 = run([sys.executable, 'validate_retarget.py', REF, src,
                       path, '--core', 'core175.json',
                       '--map', path + '.map.json'])
        vpass = 'VALIDATE PASS' in o3
        v6 = [l for l in o3.splitlines() if 'V6 joint-centroid' in l]
        v6s = v6[0].split('median=')[1].split(' ')[0] if v6 else '?'
        rc4, o4 = run([sys.executable, 'check_flip_symptoms.py', path])
        flip = 'CLEAN' in o4 and 'RESULT: ALL CLEAN' in o4
        status = 'OK' if (vpass and flip) else 'GATE-FAIL'
        print(f'{name}: blood[{blood}] chest[touched={chest}] '
              f'validate[{"PASS" if vpass else "FAIL"} V6med={v6s}] '
              f'flip[{"CLEAN" if flip else "FLAG"}] -> {status}')
        results[name] = status
    bad = [k for k, v in results.items() if v not in ('OK', 'pilot')]
    print(f'DONE: {sum(1 for v in results.values() if v in ("OK", "pilot"))}'
          f'/{len(results)} ok; failures: {bad if bad else "none"}')
    json.dump(results, open(os.path.join(HERE, 'fix_manifest.json'), 'w'),
              indent=1)


if __name__ == '__main__':
    main()
