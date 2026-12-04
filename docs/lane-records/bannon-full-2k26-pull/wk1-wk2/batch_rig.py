#!/usr/bin/env python3
"""Batch re-rig WK GLBs onto the universal 175-joint rig + gates.

Pipeline (proven on 086): retarget_wk.py --rigid-fingers, then
validate_retarget.py (V1-V9), check_flip_symptoms.py, pose_test.py.
No repose (counterproductive for WK — see LANE_LOG.md).

Usage: batch_rig.py <glb_dir> <out_dir> [--limit N] [--only NAME]
Resumable: skips GLBs whose rigged output + manifest entry exist.
Writes rig_manifest.json in OUTDIR.
"""
import glob, json, os, subprocess, sys

HERE = os.path.dirname(os.path.abspath(__file__))
REF = '/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb'
CORE = os.path.join(HERE, 'core175.json')


def run(cmd):
    r = subprocess.run(cmd, capture_output=True, text=True, cwd=HERE)
    return r.returncode, (r.stdout + r.stderr).strip()


def main():
    glb_dir, out_dir = sys.argv[1], sys.argv[2]
    limit = 0
    only = None
    if '--limit' in sys.argv:
        limit = int(sys.argv[sys.argv.index('--limit') + 1])
    if '--only' in sys.argv:
        only = sys.argv[sys.argv.index('--only') + 1]
    os.makedirs(out_dir, exist_ok=True)
    mpath = os.path.join(out_dir, 'rig_manifest.json')
    manifest = json.load(open(mpath)) if os.path.exists(mpath) else {}
    files = sorted(glob.glob(os.path.join(glb_dir, '*.glb')))
    print(f'{len(files)} source GLBs in {glb_dir}')
    done = 0
    for src in files:
        name = os.path.splitext(os.path.basename(src))[0]
        if only and only not in name:
            continue
        out = os.path.join(out_dir, f'{name}_rigged.glb')
        if os.path.exists(out) and manifest.get(name, {}).get('validate') == 'PASS':
            print(f'SKIP {name} (rigged + PASS)')
            continue
        print(f'== {name}')
        entry = manifest.get(name, {})
        # 1. retarget
        rc, log = run(['python3', 'retarget_wk.py', REF, src, out,
                       '--core', CORE, '--map-out', out + '.map.json',
                       '--rigid-fingers'])
        if rc != 0:
            print(f'  RETARGET FAILED: {log[-300:]}')
            entry['status'] = f'RETARGET FAILED: {log[-200:]}'
            manifest[name] = entry
            json.dump(manifest, open(mpath, 'w'), indent=1)
            continue
        # 2. validate
        rc, vlog = run(['python3', 'validate_retarget.py', REF, src, out,
                        '--core', CORE, '--map', out + '.map.json'])
        entry['validate'] = 'PASS' if rc == 0 else 'FAIL'
        entry['validate_log'] = vlog
        # 3. flip check
        rc, flog = run(['python3', 'check_flip_symptoms.py', out])
        entry['flip'] = 'CLEAN' if rc == 0 else 'FAIL'
        entry['flip_log'] = flog
        # 4. pose test
        rc, plog = run(['python3', 'pose_test.py', out])
        entry['pose'] = 'PASS' if rc == 0 else 'FAIL'
        entry['pose_summary'] = [ln for ln in plog.splitlines()
                                 if 'FULL POSE' in ln]
        entry['status'] = 'ok' if (entry['validate'] == 'PASS' and
                                   entry['flip'] == 'CLEAN' and
                                   entry['pose'] == 'PASS') else 'GATE FAIL'
        print(f"  validate={entry['validate']} flip={entry['flip']} "
              f"pose={entry['pose']}")
        manifest[name] = entry
        json.dump(manifest, open(mpath, 'w'), indent=1)
        done += 1
        if limit and done >= limit:
            break
    nok = len([v for v in manifest.values() if v.get('status') == 'ok'])
    print(f'done: {nok} ok / {len(manifest)} entries in {mpath}')


if __name__ == '__main__':
    main()
