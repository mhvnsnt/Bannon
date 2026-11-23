#!/usr/bin/env python3
"""Apply Locomotive's engine wiring to a repo checkout (or a directory
holding the four wiring files), then run the generator.

Steps:
  1. model_sources.json — append the LOCOMOTIVE entry
     (engine/locomotive_entry.json: the #269 entry with all 7 rig fields
     updated to '175-joint 2K26 universal (named retarget, fixed-Cody
     donor)' + the perfected bio note). Round-trip is byte-identical
     (json.dumps indent=2, ensure_ascii=False, no trailing newline).
     If LOCOMOTIVE is already present (e.g. #269 merged first), the
     entry is REPLACED with this one (same key, updated rigs) — the
     retargeted GLBs supersede the wave GLBs.
  2. gen_model_wiring.py —
     a. NEW_CANON += 'LOCOMOTIVE' (canon characters need explicit rows;
        candidates/numbered get them automatically).
     b. the 1c skip-missing-key guard (from #269: a NEW_CANON character
        whose model PR hasn't merged yet SKIPS instead of crashing).
     c. apply_2k_bonemap — PR #264's engine-side 2K bone map, folded
        into the generator as an idempotent one-time edit (same pattern
        as apply_bonemap/apply_bindhook) so every future wiring run
        carries it. Without it a 2K model matches ZERO bones and holds
        its bind pose as a frozen statue while the physics skeleton
        moves (PR #264's finding, verified by this lane against the
        base engine: the base BONE_MAP_EXACT has no J_* candidates).
  3. Run the generator on both HTMLs (identically, every time).
  4. Verify: CHAR_MODEL_DEFAULTS row + 7 library rows + alt rows +
     BANNON_MODEL_SOURCES brick + BONE_MAP_EXACT J_* candidates, in
     BOTH HTMLs.

Usage: python3 apply_locomotive_wiring.py <repo_root> [--check]
  --check: report what WOULD change, write nothing.
  <repo_root> must contain: src/data/model_sources.json,
  tools/models/gen_model_wiring.py, BANNON_v150.html, BANNON_v150.src.html.
  The LOCOMOTIVE entry is read from engine/locomotive_entry.json next
  to this script's workdir (override with --entry PATH).
"""
import json, os, re, subprocess, sys

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

# --- PR #264's 2K bone map, as generator edits (verbatim from the PR) ---
BONEMAP_COMMENT = """// 2K RIG (BANNON_2K_RIG_MAP): the converted WWE 2K26 models ride the 175-joint universal rig with
// J_ names (J_Shoulder_L, J_Elbow_L, ...). Each entry's candidate list ends with its 2K bone, so the
// same retarget drives 2K models and Mixamo models — before this, a 2K model matched ZERO bones and
// held its bind pose as a frozen statue while the physics skeleton moved. The 2K spine maps
// J_Spine1->Spine, J_Spine2->Spine1, J_Chest->Spine2 (PR #217's retarget map).
"""
OLD_EXACT_ROWS = """  [['mixamorigLeftShoulder','LeftShoulder','shoulder_l','clavicle_l','L_Clavicle'],   'chest','shL'],
  [['mixamorigRightShoulder','RightShoulder','shoulder_r','clavicle_r','R_Clavicle'], 'chest','shR'],
  [['mixamorigLeftArm','LeftArm','upperarm_l','UpperArm_L'],     'shL','elL'],
  [['mixamorigRightArm','RightArm','upperarm_r','UpperArm_R'],   'shR','elR'],
  [['mixamorigLeftForeArm','LeftForeArm','lowerarm_l','ForeArm_L'],   'elL','haL'],
  [['mixamorigRightForeArm','RightForeArm','lowerarm_r','ForeArm_R'], 'elR','haR'],
  [['mixamorigLeftHand','LeftHand','hand_l','Hand_L'],   'wrL','haL'],
  [['mixamorigRightHand','RightHand','hand_r','Hand_R'], 'wrR','haR'],
  [['mixamorigLeftUpLeg','LeftUpLeg','thigh_l','UpLeg_L'],   'hipL','knL'],
  [['mixamorigRightUpLeg','RightUpLeg','thigh_r','UpLeg_R'], 'hipR','knR'],
  [['mixamorigLeftLeg','LeftLeg','calf_l','Leg_L'],   'knL','ftL'],
  [['mixamorigRightLeg','RightLeg','calf_r','Leg_R'], 'knR','ftR'],
  [['mixamorigLeftFoot','LeftFoot','foot_l','Foot_L'],   'ankL','ftL'],
  [['mixamorigRightFoot','RightFoot','foot_r','Foot_R'], 'ankR','ftR'],
  [['mixamorigSpine','Spine','spine_01'],   'pelvis','spineMid'],
  [['mixamorigSpine1','Spine1','spine_02'], 'spineLow','chest'],
  [['mixamorigSpine2','Spine2','spine_03','Chest'], 'spineMid','chest'],  // 'Chest' added web-upgrade models lane, 2026-11-19: Pantera's 22-joint WH rig names its chest bone 'Chest'
  [['mixamorigNeck','Neck','neck_01'],      'chest','head'],
  [['mixamorigHead','Head','head_01'],      'neck','head']"""
NEW_EXACT_ROWS = """  [['J_Clavicle_L','mixamorigLeftShoulder','LeftShoulder','shoulder_l','clavicle_l','L_Clavicle'],   'chest','shL'],
  [['J_Clavicle_R','mixamorigRightShoulder','RightShoulder','shoulder_r','clavicle_r','R_Clavicle'], 'chest','shR'],
  [['mixamorigLeftArm','LeftArm','upperarm_l','UpperArm_L','J_Shoulder_L'],     'shL','elL'],
  [['mixamorigRightArm','RightArm','upperarm_r','UpperArm_R','J_Shoulder_R'],   'shR','elR'],
  [['mixamorigLeftForeArm','LeftForeArm','lowerarm_l','ForeArm_L','J_Elbow_L'],   'elL','haL'],
  [['mixamorigRightForeArm','RightForeArm','lowerarm_r','ForeArm_R','J_Elbow_R'], 'elR','haR'],
  [['mixamorigLeftHand','LeftHand','hand_l','Hand_L','J_Wrist_L'],   'wrL','haL'],
  [['mixamorigRightHand','RightHand','hand_r','Hand_R','J_Wrist_R'], 'wrR','haR'],
  [['mixamorigLeftUpLeg','LeftUpLeg','thigh_l','UpLeg_L','J_Leg_L'],   'hipL','knL'],
  [['mixamorigRightUpLeg','RightUpLeg','thigh_r','UpLeg_R','J_Leg_R'], 'hipR','knR'],
  [['mixamorigLeftLeg','LeftLeg','calf_l','Leg_L','J_Knee_L'],   'knL','ftL'],
  [['mixamorigRightLeg','RightLeg','calf_r','Leg_R','J_Knee_R'], 'knR','ftR'],
  [['mixamorigLeftFoot','LeftFoot','foot_l','Foot_L','J_Foot_L'],   'ankL','ftL'],
  [['mixamorigRightFoot','RightFoot','foot_r','Foot_R','J_Foot_R'], 'ankR','ftR'],
  [['mixamorigSpine','Spine','spine_01','J_Spine1'],   'pelvis','spineMid'],
  [['mixamorigSpine1','Spine1','spine_02','J_Spine2'], 'spineLow','chest'],
  [['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest'], 'spineMid','chest'],  // 'Chest' added web-upgrade models lane, 2026-11-19: Pantera's 22-joint WH rig names its chest bone 'Chest'
  [['mixamorigNeck','Neck','neck_01','J_Neck'],      'chest','head'],
  [['mixamorigHead','Head','head_01','J_Head'],      'neck','head']"""
OLD_PASS2 = "    for(const [tok,fromJ,toJ] of useMap){ let b=null; for(const nm in bones){ if(nm.includes(tok) && !_taken.has(bones[nm])){ b=bones[nm]; break; } } if(b){ _taken.add(b); mapped.push({bone:b, fromJ, toJ}); } }"
NEW_PASS2 = "    for(const [tok,fromJ,toJ] of useMap){ let b=null; for(const nm in bones){ if(nm.startsWith('h_')) continue; if(nm.includes(tok) && !_taken.has(bones[nm])){ b=bones[nm]; break; } } if(b){ _taken.add(b); mapped.push({bone:b, fromJ, toJ}); } }"

APPLY_2K_BONEMAP_FN = '''
def apply_2k_bonemap(text, log):
    """2K RIG bone map (PR #264's engine fix, folded into the generator so
    every wiring run carries it): the converted WWE 2K26 models ride the
    175-joint universal rig with J_ names. Each BONE_MAP_EXACT row gains
    its 2K bone (J_Clavicle FIRST on the shoulder rows; spine
    J_Spine1->Spine, J_Spine2->Spine1, J_Chest->Spine2 per PR #217), and
    the PASS 2 substring loop skips h_* helper bones so H_Elbow_* can't
    hijack a token. Without this a 2K model matches ZERO bones and holds
    its bind pose as a frozen statue while the physics skeleton moves.
    Idempotent: skips when the 2K candidates are already present."""
    if "'J_Shoulder_L'" in text and "'J_Clavicle_L'" in text:
        log.append('2k-bonemap: already applied')
        return text
    anchor = "// Each row is [ [candidate names...], fromJoint, toJoint ]; the bone points from -> to.\\n"
    assert text.count(anchor) == 1, 'BONE_MAP_EXACT anchor count != 1'
    assert OLD_EXACT_ROWS in text, 'BONE_MAP_EXACT rows not in expected form'
    text = text.replace(anchor, anchor + BONEMAP_COMMENT, 1)
    text = text.replace(OLD_EXACT_ROWS, NEW_EXACT_ROWS, 1)
    assert text.count(OLD_PASS2) == 1, 'PASS 2 line count != 1'
    text = text.replace(OLD_PASS2, NEW_PASS2, 1)
    log.append('2k-bonemap: added 2K J_* candidates to BONE_MAP_EXACT + h_ guard in PASS 2')
    return text
'''


def main():
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    check = '--check' in sys.argv
    entry_path = os.path.join(WORK, 'engine', 'locomotive_entry.json')
    i = 1
    while i < len(sys.argv):
        if sys.argv[i] == '--entry':
            entry_path = sys.argv[i + 1]
            i += 2
        else:
            i += 1
    if not args:
        print(__doc__)
        sys.exit(2)
    root = args[0]
    entry = json.load(open(entry_path, encoding='utf-8'))

    # 1. model_sources.json
    ms_path = os.path.join(root, 'src/data/model_sources.json')
    data = json.load(open(ms_path, encoding='utf-8'))
    keys = [c['key'] for c in data['characters']]
    if 'LOCOMOTIVE' in keys:
        idx = keys.index('LOCOMOTIVE')
        data['characters'][idx] = entry
        print('model_sources: LOCOMOTIVE already present — REPLACED with the retargeted entry')
    else:
        data['characters'].append(entry)
        print(f"model_sources: appended LOCOMOTIVE ({len(keys)} -> {len(data['characters'])} chars)")
    if not check:
        out = json.dumps(data, ensure_ascii=False, indent=2)
        open(ms_path, 'w', encoding='utf-8').write(out)
        print(f'  WROTE {ms_path} ({len(out.encode("utf-8"))} bytes)')

    # 2. gen_model_wiring.py
    gen_path = os.path.join(root, 'tools/models/gen_model_wiring.py')
    gen = open(gen_path, encoding='utf-8').read()
    orig_gen = gen
    # 2a. NEW_CANON += LOCOMOTIVE (the list closes mid-line: 'STING']  # ...)
    if "'LOCOMOTIVE'" in gen:
        print('generator: LOCOMOTIVE already in NEW_CANON')
    else:
        m = re.search(r"(NEW_CANON = \[(?:.|\n)*?)(\])(\s*#.*)?\n", gen)
        assert m, 'NEW_CANON list not found'
        old_comment = m.group(3) or ''
        new_text = (m.group(1).rstrip() + ',' + old_comment +
                    "\n             'LOCOMOTIVE']"
                    "  # locomotive-perfected (2026-11-21)\n")
        gen = gen[:m.start()] + new_text + gen[m.end():]
        print('generator: added LOCOMOTIVE to NEW_CANON')
    # 2b. 1c skip-missing-key guard
    old_1c = """    missing = [k for k in new_keys
               if not re.search(r"^[ \\t]*%s[ \\t]*:" % k, block, re.M)]"""
    new_1c = """    missing = [k for k in new_keys
               if k in by_key
               and not re.search(r"^[ \\t]*%s[ \\t]*:" % k, block, re.M)]
    skipped = [k for k in new_keys
               if k not in by_key
               and not re.search(r"^[ \\t]*%s[ \\t]*:" % k, block, re.M)]
    if skipped:
        # Same as the 1b guard: a NEW_CANON character whose model PR
        # hasn't merged yet (wave 3c on a pre-#221 branch) -- skip,
        # don't crash. The row lands when that merge runs this script.
        log.append('defaults: %s not in model_sources.json (skipped)' %
                   ', '.join(skipped))"""
    if 'skipped = [k for k in new_keys' in gen:
        print('generator: 1c guard already present')
    elif old_1c in gen:
        gen = gen.replace(old_1c, new_1c, 1)
        print('generator: applied 1c skip-missing-key guard')
    else:
        print('generator: WARNING — 1c anchor not found, guard NOT applied')
    # 2c. apply_2k_bonemap
    if 'def apply_2k_bonemap' in gen:
        print('generator: apply_2k_bonemap already present')
    else:
        anchor = 'BRICK_START = '
        assert anchor in gen, 'BRICK_START anchor not found'
        # constants + function go right before BRICK_START
        consts = ('\n# --- 2K bone map constants (PR #264, verbatim) ---\n'
                  'BONEMAP_COMMENT = ' + repr(BONEMAP_COMMENT) + '\n'
                  'OLD_EXACT_ROWS = ' + repr(OLD_EXACT_ROWS) + '\n'
                  'NEW_EXACT_ROWS = ' + repr(NEW_EXACT_ROWS) + '\n'
                  'OLD_PASS2 = ' + repr(OLD_PASS2) + '\n'
                  'NEW_PASS2 = ' + repr(NEW_PASS2) + '\n')
        gen = gen.replace(anchor, consts + APPLY_2K_BONEMAP_FN + '\n' + anchor, 1)
        call_old = "        text = apply_bindhook(text, log)\n"
        assert gen.count(call_old) == 1, 'apply_bindhook call count != 1'
        gen = gen.replace(call_old, call_old + "        text = apply_2k_bonemap(text, log)\n", 1)
        print('generator: added apply_2k_bonemap (+ constants + main() call)')
    # 2d. apply_bonemap #264-form guard. PR #264 merged the 2K bone map, so
    # the Spine2 row on the new base already reads
    # [['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest'], ...] —
    # neither apply_bonemap's `old` (no 'Chest') nor its `new` (no
    # 'J_Chest') matches, and the bare assert aborts EVERY wiring run on
    # the #264 base. Treat the #264 form as already-applied.
    if "#264 form" in gen:
        print('generator: apply_bonemap #264-form guard already present')
    else:
        anchor_2d = ("    if new in text:\n"
                     "        log.append('bonemap: already applied')\n"
                     "        return text\n")
        assert gen.count(anchor_2d) == 1, 'apply_bonemap anchor count != 1'
        guard_2d = (anchor_2d +
                    "    # #264 form: PR #264 merged the 2K bone map, so the Spine2 row\n"
                    "    # already carries 'Chest' AND 'J_Chest' — the Chest addition is\n"
                    "    # satisfied; do not re-add or assert.\n"
                    "    new264 = \"[['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest'], 'spineMid','chest'],\"\n"
                    "    if new264 in text:\n"
                    "        log.append('bonemap: already applied (#264 form)')\n"
                    "        return text\n")
        gen = gen.replace(anchor_2d, guard_2d, 1)
        print('generator: added apply_bonemap #264-form guard')
    if gen != orig_gen and not check:
        open(gen_path, 'w', encoding='utf-8').write(gen)
        print(f'  WROTE {gen_path}')
    if check:
        print('CHECK MODE — nothing written')
        return

    # 3. run the generator
    print('running gen_model_wiring.py ...')
    r = subprocess.run([sys.executable, gen_path, root],
                       capture_output=True, text=True)
    print(r.stdout)
    if r.returncode != 0:
        print(r.stderr)
        sys.exit(f'generator FAILED (exit {r.returncode})')

    # 4. verify both HTMLs
    ok = True
    for fname in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        text = open(os.path.join(root, fname), encoding='utf-8').read()
        checks = {
            'CHAR_MODEL_DEFAULTS row': "LOCOMOTIVE:{url:'assets/models/2k26/locomotive/locomotive_albert_1999.glb'" in text,
            'library rows (7)': text.count("charKey:'LOCOMOTIVE'") == 7,
            'alt rows': 'LOCOMOTIVE_ring1' in text or 'LOCOMOTIVE_entrance1' in text,
            'brick': '"key":"LOCOMOTIVE"' in text,
            '2K bonemap': "'J_Shoulder_L'" in text and "'J_Clavicle_L'" in text,
            'h_ guard': "startsWith('h_')" in text,
        }
        for name, good in checks.items():
            print(f'  {fname}: {"ok " if good else "BAD"} {name}')
            ok = ok and good
    print('WIRING ' + ('PASS' if ok else 'FAIL'))
    sys.exit(0 if ok else 1)


if __name__ == '__main__':
    main()
