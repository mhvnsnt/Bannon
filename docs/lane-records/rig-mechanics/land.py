#!/usr/bin/env python3
"""Land the 2K26 Universal Rig + Mechanics program to Bannon via the
Git Data API: branch muse/2k26-rig-mechanics vs muse/web-upgrade,
PR, NO merges (Mars reviews first).

Stages (resumable — land_state.json records each completed commit;
re-running skips completed stages):
  1  docs + tools            (docs/rig-mechanics/, tools/rig-mechanics/)
  2  proof-set reports + renders (assets/retargeted-2k26rig/)
  3  cain_elias GLB chunks + REASSEMBLY.md
  4  kinpo GLB chunks + REASSEMBLY.md
  5  titan GLB chunks + REASSEMBLY.md
  6  cornerstone GLB chunks + REASSEMBLY.md
  7  michiko GLB chunks + REASSEMBLY.md
  8  open the PR (only after 1-7)

Usage: python3 land.py [--stage N] [--pr-only] [--check]
  --check: print the inventory + sizes + branch state, do nothing.
  --stage N: run only stage N (1-7).
  --pr-only: run only stage 8 (requires 1-7 recorded complete).

Rate limits: 0.3 s between blob POSTs; on HTTP 403/429 the script
backs off 60 s and retries up to 3 times, then STOPS (state file
preserved — re-run to resume). Never hammer the API.

The PR #173 movement docs are NOT landed here — they are already in
the repo at docs/movement/ (PR #173, merged into muse/web-upgrade);
landing copies would be dupes. The PR body links to them.
"""
import base64
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
STATE_PATH = os.path.join(HERE, 'land_state.json')
API = 'https://api.github.com/repos/mhvnsnt/Bannon'
BRANCH = 'muse/2k26-rig-mechanics'
BASE_BRANCH = 'muse/web-upgrade'
# Blob payload guard: base64 of a 2 MiB chunk is ~2.8 MB; refuse
# anything whose escaped payload would exceed ~3.2 MB.
MAX_B64 = 3_200_000

TOKEN = subprocess.check_output(
    ['bash', '-c',
     "grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' "
     '~/workspace/mpersona-scaffold/.env | cut -d= -f2-'],
    text=True).strip()

MODELS = ['cain_elias', 'kinpo', 'titan', 'cornerstone', 'michiko']

# (local path, repo path)
DOCS = [
    ('UNIVERSAL_RIG.md', 'docs/rig-mechanics/UNIVERSAL_RIG.md'),
    ('cody_rhodes_full_rig.md', 'docs/rig-mechanics/cody_rhodes_full_rig.md'),
    ('PROOFSET.md', 'docs/rig-mechanics/PROOFSET.md'),
    ('SKIN_HEALTH.md', 'docs/rig-mechanics/SKIN_HEALTH.md'),
    ('LANDING_PLAN.md', 'docs/rig-mechanics/LANDING_PLAN.md'),
    ('phase3/MECHANICS_FOUNDATION.md',
     'docs/rig-mechanics/MECHANICS_FOUNDATION.md'),
    ('phase3/ROTATION_FRAME.md', 'docs/rig-mechanics/ROTATION_FRAME.md'),
    ('phase4/EUPHORIA_ENDORPHIN_RESEARCH.md',
     'docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md'),
]
TOOLS = [
    ('compare_skeletons.py', 'tools/rig-mechanics/compare_skeletons.py'),
    ('dump_full_rig.py', 'tools/rig-mechanics/dump_full_rig.py'),
    ('dump_glb_skeleton.py', 'tools/rig-mechanics/dump_glb_skeleton.py'),
    ('fk_rest_check.py', 'tools/rig-mechanics/fk_rest_check.py'),
    ('ibm_bind_check.py', 'tools/rig-mechanics/ibm_bind_check.py'),
    ('verify_universal.py', 'tools/rig-mechanics/verify_universal.py'),
    ('verify_universal.json', 'tools/rig-mechanics/verify_universal.json'),
    ('skeleton_comparison.json',
     'tools/rig-mechanics/skeleton_comparison.json'),
    ('extract_rig_data.py', 'tools/rig-mechanics/extract_rig_data.py'),
    ('build_bone_tables.py', 'tools/rig-mechanics/build_bone_tables.py'),
    ('retarget_blender.py', 'tools/rig-mechanics/retarget_blender.py'),
    ('verify_retarget.py', 'tools/rig-mechanics/verify_retarget.py'),
    ('rerender_front.py', 'tools/rig-mechanics/rerender_front.py'),
    ('debug_facing.py', 'tools/rig-mechanics/debug_facing.py'),
    ('debug_objects.py', 'tools/rig-mechanics/debug_objects.py'),
    ('write_reassembly.py', 'tools/rig-mechanics/write_reassembly.py'),
    ('bone_tables.json', 'tools/rig-mechanics/bone_tables.json'),
    ('rig_data_male.json', 'tools/rig-mechanics/rig_data_male.json'),
    ('rig_data_female.json', 'tools/rig-mechanics/rig_data_female.json'),
    ('rig_data_fix.json', 'tools/rig-mechanics/rig_data_fix.json'),
    ('phase3/rotation_frame_search.js',
     'tools/rig-mechanics/phase3/rotation_frame_search.js'),
    ('phase3/rotation_frame_search.json',
     'tools/rig-mechanics/phase3/rotation_frame_search.json'),
    ('phase3/rotation_frame_search_f15.js',
     'tools/rig-mechanics/phase3/rotation_frame_search_f15.js'),
    ('phase3/rotation_frame_search_m25.js',
     'tools/rig-mechanics/phase3/rotation_frame_search_m25.js'),
    ('phase3/rotation_frame_search_m25.json',
     'tools/rig-mechanics/phase3/rotation_frame_search_m25.json'),
    ('phase3/rotation_frame_search_m25f0.js',
     'tools/rig-mechanics/phase3/rotation_frame_search_m25f0.js'),
    ('phase3/rotation_frame_search_m25f0.json',
     'tools/rig-mechanics/phase3/rotation_frame_search_m25f0.json'),
    ('phase3/pose_dump.js', 'tools/rig-mechanics/phase3/pose_dump.js'),
    ('phase3/hips_search.js', 'tools/rig-mechanics/phase3/hips_search.js'),
    ('phase3/entrance_check.js',
     'tools/rig-mechanics/phase3/entrance_check.js'),
]

STAGE_MESSAGES = {
    1: ('rig-mechanics: Phase 1-4 docs + tools (universal rig, bone '
        'tables, retarget, rotation frame, Euphoria research)'),
    2: ('rig-mechanics: proof-set reports + front renders (5 models)'),
    3: 'rig-mechanics: cain_elias retargeted GLB (chunked, 45 parts)',
    4: 'rig-mechanics: kinpo retargeted GLB (chunked, 41 parts)',
    5: 'rig-mechanics: titan retargeted GLB (chunked, 5 parts)',
    6: 'rig-mechanics: cornerstone retargeted GLB (chunked, 52 parts)',
    7: 'rig-mechanics: michiko retargeted GLB (chunked, 51 parts)',
}


def call(method, url, payload=None, retries=3):
    data = json.dumps(payload).encode() if payload is not None else None
    for attempt in range(retries + 1):
        req = urllib.request.Request(API + url, method=method)
        req.add_header('Authorization', 'token ' + TOKEN)
        req.add_header('Accept', 'application/vnd.github+json')
        try:
            with urllib.request.urlopen(req, data) as r:
                return json.load(r)
        except urllib.error.HTTPError as e:
            body = e.read().decode(errors='replace')[:500]
            if e.code in (403, 429) and attempt < retries:
                print(f'  rate-limited ({e.code}), backing off 60 s '
                      f'(attempt {attempt + 1}/{retries})', flush=True)
                time.sleep(60)
                continue
            raise RuntimeError(f'{method} {url} -> HTTP {e.code}: {body}')
    raise RuntimeError('unreachable')


def load_state():
    if os.path.exists(STATE_PATH):
        return json.load(open(STATE_PATH))
    return {'base': None, 'stages': {}}


def save_state(state):
    with open(STATE_PATH, 'w') as f:
        json.dump(state, f, indent=1)


def stage_files(stage):
    if stage == 1:
        return DOCS + TOOLS
    if stage == 2:
        files = []
        for m in MODELS:
            files.append((f'proofset/{m}_report.json',
                          f'assets/retargeted-2k26rig/{m}_report.json'))
            for kind in ('orig_rest', '2k26rig_rest', '2k26rig_posed'):
                files.append((f'renders/{m}_{kind}_front.png',
                              f'assets/retargeted-2k26rig/renders/'
                              f'{m}_{kind}_front.png'))
        return files
    if 3 <= stage <= 7:
        m = MODELS[stage - 3]
        parts = sorted(f for f in os.listdir(os.path.join(HERE, 'chunks'))
                       if f.startswith(m + '_2k26rig.glb.part'))
        files = [(f'chunks/{p}', f'assets/retargeted-2k26rig/{p}')
                 for p in parts]
        files.append((f'chunks/{m}_REASSEMBLY.md',
                      f'assets/retargeted-2k26rig/{m}_REASSEMBLY.md'))
        return files
    raise ValueError(f'unknown stage {stage}')


def create_blob(local_path):
    with open(os.path.join(HERE, local_path), 'rb') as f:
        content = f.read()
    b64 = base64.b64encode(content).decode()
    if len(b64) > MAX_B64:
        raise RuntimeError(f'{local_path}: base64 {len(b64)} exceeds '
                           f'{MAX_B64} — split it smaller first')
    blob = call('POST', '/git/blobs',
                {'content': b64, 'encoding': 'base64'})
    time.sleep(0.3)
    return blob['sha']


def run_stage(stage, head_sha):
    files = stage_files(stage)
    print(f'--- stage {stage}: {len(files)} files', flush=True)
    for local_path, _ in files:
        p = os.path.join(HERE, local_path)
        assert os.path.exists(p), f'missing local file: {local_path}'
    entries = []
    for i, (local_path, repo_path) in enumerate(files):
        sha = create_blob(local_path)
        entries.append({'path': repo_path, 'mode': '100644',
                        'type': 'blob', 'sha': sha})
        if (i + 1) % 25 == 0 or i + 1 == len(files):
            print(f'  blobs {i + 1}/{len(files)}', flush=True)
    commit = call('GET', f'/git/commits/{head_sha}')
    tree = call('POST', '/git/trees',
                {'base_tree': commit['tree']['sha'], 'tree': entries})
    new_commit = call('POST', '/git/commits',
                      {'message': STAGE_MESSAGES[stage],
                       'tree': tree['sha'], 'parents': [head_sha]})
    call('PATCH', f'/git/refs/heads/{BRANCH}',
         {'sha': new_commit['sha'], 'force': False})
    print(f'  commit {new_commit["sha"][:10]}', flush=True)
    return new_commit['sha']


def ensure_branch(state):
    try:
        ref = call('GET', f'/git/refs/heads/{BRANCH}')
        head = ref['object']['sha']
        print(f'branch {BRANCH} exists at {head[:10]}', flush=True)
        if state.get('base') is None:
            state['base'] = head
            save_state(state)
        return head
    except RuntimeError as e:
        if 'HTTP 404' not in str(e):
            raise
    base = call('GET', f'/git/refs/heads/{BASE_BRANCH}')
    head = base['object']['sha']
    print(f'base {BASE_BRANCH} head: {head[:10]}', flush=True)
    call('POST', '/git/refs',
         {'ref': f'refs/heads/{BRANCH}', 'sha': head})
    print(f'branch {BRANCH} created at {head[:10]}', flush=True)
    state['base'] = head
    save_state(state)
    return head


PR_BODY = """## 2K26 Universal Rig + Mechanics Program

Upgrades Bannon's rigs to 2K26's universal skeleton, then layers 2K26's mechanics + Euphoria/Endorphin-type ragdoll underneath our hand-tooled prototypes as their foundation. **Layer, don't replace** — nothing of ours is deleted; it gets a solid base under it. Built on the movement lane's diagnosis (PR #173, `docs/movement/`) + the LIFTPHYS struggle system.

### Phase 1 — The universal rig (verified)
2K26 has ONE 175-joint skeleton for every character. Verified across **93/93 character GLBs** (~40 distinct characters): the full 175-joint core is present in every one. Male vs female differ on exactly 70 joints (fingers, shoulders, face, torso helpers); 105 joints are identical. Older games' rigs are a subset (the 2K15-era Orton ports lack only the 26 `H_*` helper bones). See `docs/rig-mechanics/UNIVERSAL_RIG.md` + `cody_rhodes_full_rig.md`.

### Phase 2 — Our models retargeted (proof set 5/5)
Five models spanning body types retargeted onto the 175-joint rig by rename-in-place (rest pose preserved by construction) + derived bones fitted to each model's own skeleton. **All 5 verified**: 175/175 skin joints, exact name match, no old Mixamo names, rest-pose vertex delta 0.0000 m, pose tests move cleanly. Renders in `assets/retargeted-2k26rig/renders/` (front views, look-checked).

| model | bones | rest Δ | pose test |
|---|---|---|---|
| cain_elias | 175 | 0.0000 m | 0.964 m |
| kinpo | 175 | 0.0000 m | 0.559 m |
| titan | 175 | 0.0000 m | 0.081 m (spine-only skin — see below) |
| cornerstone | 175 | 0.0000 m | 0.453 m |
| michiko | 175 | 0.0000 m | 0.912 m |

GLBs are split into ≤2 MiB chunks (API transport limit) with a `REASSEMBLY.md` per model (SHA-256 + `cat` command). Rest pose in the exported files is the clean A-pose bind — the game poses the fighter from it using the move clips (the source's authored stride/T-pose is baked out by the exporter, by design).

**Source-skin findings (not retarget defects):** Titan's source skin is spine-only (4/52 joints weighted — limbs can't pose until re-skinned); Cornerstone's hands are unweighted (fingers can't articulate); Kinpo's skirt stretches when the leg bends (Tripo3D auto-weights). All documented in `docs/rig-mechanics/SKIN_HEALTH.md` + `PROOFSET.md`. Re-skinning happens on the retargeted rigs — no retarget re-run needed.

### Phase 3 — Mechanics as foundation
`docs/rig-mechanics/MECHANICS_FOUNDATION.md` maps 12 mechanics (idle, walk/run, turning/weight shift, strikes, grappling, throws, damage reactions, getting up, balance/falling, weight-class scaling, ropes/ring, stamina) as: (a) the 2K26 foundation, (b) our prototype on top, (c) what's broken + how the foundation fixes it. **Rotation frame SOLVED** (`ROTATION_FRAME.md`): the FK bake is unblocked — YZX intrinsic Euler, rest translations flipped, rotations as clip-first deltas, left-side joints Y-mirror-conjugated. Validated on two motions (24 + 25).

### Phase 4 — Euphoria / Endorphin research
`docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md`: Euphoria can't be bought (Zynga acquisition, licensing ceased) and Endorphin is discontinued — but every mechanism has a usable open equivalent. Recommended foundation: **Layer A** active ragdoll (twin-body ghost + Rapier PD motors) + **Layer B** SIMBICON balance controller (both web-now, pre-made parts) + **Layer C** motion matching (later). UE5 later needs no purchase (Pose Search + Physical Animation are built in).

### Mars decisions needed
- (a) Approve the foundation build (Phase 4 layers A+B under our prototypes — deletes nothing).
- (b) Cascadeur Indie evaluation only if offline physics-authored clips are ever wanted (~$19/mo — no spend without his word).
- (c) No Euphoria/Endorphin purchase is possible (closed/discontinued), so no decision needed there.
- (d) The 5 proof-set retargets are ready for his look-check (renders in this PR) — the full-roster retarget runs the same script over all models once he approves the proof set.
"""


def open_pr():
    pr = call('POST', '/pulls', {
        'title': ('2K26 universal rig + mechanics: 175-joint rig verified, '
                  '5 models retargeted, rotation frame solved, '
                  'Euphoria/Endorphin research'),
        'head': BRANCH, 'base': BASE_BRANCH, 'body': PR_BODY})
    print(f"PR #{pr['number']}: {pr['html_url']}", flush=True)
    return pr


def main():
    args = sys.argv[1:]
    state = load_state()
    if '--check' in args:
        print(f'branch: {BRANCH} vs {BASE_BRANCH}')
        print(f'state: {json.dumps(state, indent=1)}')
        for s in range(1, 8):
            files = stage_files(s)
            total = sum(os.path.getsize(os.path.join(HERE, p))
                        for p, _ in files)
            print(f'stage {s}: {len(files)} files, {total / 1048576:.1f} MiB')
        return
    head = ensure_branch(state)
    if '--pr-only' in args:
        missing = [s for s in range(1, 8) if str(s) not in state['stages']]
        assert not missing, f'stages not landed yet: {missing}'
        open_pr()
        return
    only = None
    if '--stage' in args:
        only = int(args[args.index('--stage') + 1])
    stages = [only] if only else list(range(1, 8))
    for s in stages:
        if str(s) in state['stages']:
            print(f'--- stage {s}: already landed '
                  f"({state['stages'][str(s)][:10]}), skipping", flush=True)
            head = state['stages'][str(s)]
            continue
        # sanity: branch head must be the last landed commit (or base)
        head = run_stage(s, head)
        state['stages'][str(s)] = head
        save_state(state)
    if only is None:
        open_pr()


if __name__ == '__main__':
    main()
