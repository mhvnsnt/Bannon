#!/usr/bin/env python3
"""Push the WK1/WK2 models PR via the GitHub Data API (no clone).

Adapted from the locomotive lane's push_pr.py. Steps: verify the
wiring base matches the live muse/web-upgrade HEAD (refuses
otherwise — re-run the fetch + wiring first) -> create blobs
(base64) for every PR file -> create one tree on the HEAD tree ->
create a commit -> create branch muse/wk1-wk2-models -> open the
PR vs muse/web-upgrade. Do NOT merge (merge coordinator owns it).

Files (38): 26 rigged WK GLBs + model_sources.json + both HTMLs
(generator output on the fresh head) + 9 WK pipeline tools.

Token: GITHUB_PERSONAL_ACCESS_TOKEN from
~/workspace/mpersona-scaffold/.env (never printed). Repo: mhvnsnt/Bannon.

Usage: python3 push_pr.py [--dry-run]
"""
import base64, hashlib, json, os, sys, urllib.error, urllib.request

OWNER, REPO = 'mhvnsnt', 'Bannon'
BASE = 'muse/web-upgrade'
BRANCH = 'muse/wk1-wk2-models'
WORK = os.path.dirname(os.path.abspath(__file__))
DRY = '--dry-run' in sys.argv

# (repo path, local path relative to WORK)
FILES = []
# 24 rigged WK GLBs (from push_kit/assets, staged by build_wiring.WK)
import sys as _sys
_sys.path.insert(0, WORK)
from build_wiring import WK
for _wk_id, (_repo, _local, _h, _l) in sorted(WK.items()):
    FILES.append((_repo, os.path.join('push_kit', _repo)))
# wired engine (fresh head — see wiring_base.json)
FILES += [
    ('src/data/model_sources.json', 'model_sources_new.json'),
    ('BANNON_v150.html', 'wiring_repo/BANNON_v150.html'),
    ('BANNON_v150.src.html', 'wiring_repo/BANNON_v150.src.html'),
]
# WK pipeline tools
for _name in ['yobj_ps2.py', 'dip_extract.py', 'rtx3_decode2.py',
              'retarget_wk.py', 'wk_bip_to_j.json', 'core175.json',
              'strip_blood.py', 'repair_wk_chest.py', 'README_WK.md']:
    FILES.append((f'tools/yobj2glb/{_name}',
                  f'push_kit/tools/yobj2glb/{_name}'))

PR_BODY = """## Wrestle Kingdom 1 + 2 models — 11 of the 16 targets wired

PS2-era Yuke's models (Wrestle Kingdom 2005 + Wrestle Kingdom 2 2007)
extracted, converted to textured GLBs, re-rigged onto the 2K26
universal 175-joint rig, and wired in. This is the ONLY route
upgrading these names — none of them has a newer model anywhere
(round-2 hunt, WS2). WK sits above KoC2 and below any 2K model, so
for the 15 it becomes the FRONT attire (ahead of KoC2/VPW2).

### What this PR carries
- **26 rigged WK GLBs** — 11 wrestlers, 11 characters:
  - Misawa (ZENITH, WK1 — his entry's new front; KoC2 kept as legacy alt)
  - Arashi (NEW candidate, WK1)
  - Nakanishi (GREAT_WHITE_NORTH, WK2 front + WK2 alt + WK1 alt)
  - Inoue (SLICK_WILLY, WK2 x3)
  - Tenryu (RYUJI_TATSU, WK2 x2 — WK2 takes precedence per the brief)
  - Kea, Murakami, Yamamoto, Hansen, Tanaka (NEW candidates, WK2 x2 each)
  - Nishimura (NEW candidate, WK2 x4 + WK1 x2)
- **Engine wiring** — model_sources.json (745 characters, +7 new
  candidates), regenerated HTMLs (defaults + library + alts + brick
  verified: 26/26 WK GLB refs in both HTMLs). New entries are
  candidates (canon_name null, PROPOSAL bios — canon naming is
  Mars's call only). No NEW_CANON rows (canon only).
  Generator note: the head HTMLs were out of sync with the live
  model_sources.json (library rows reordered + a few rows joined on
  one line), so the regeneration also re-orders ~110 library rows
  into JSON order and splits 2 joined rows — no rows added or
  removed except the WK ones. The generator's Melissa Kennedy
  mislabel (rows renamed to the donor name) was hand-restored to
  MELISSA KENNEDY after generation, per the standing rule.
- **Pipeline tools** (`tools/yobj2glb/`) — the WK1/WK2 converter
  (`yobj_ps2.py` + DIP reader + RTX3 decoder), the universal-rig
  retarget adaptor (`retarget_wk.py` + `wk_bip_to_j.json`), the two
  gate-repair scripts (`strip_blood.py`, `repair_wk_chest.py`), and
  `README_WK.md` documenting the reverse-engineered formats. No
  dedicated WK extractor existed on GitHub — this was built from
  the game bytes (xMcacutt YOBJ doc as the starting point).

### Verification
- Converter: WK1 29/29 YOBJs, WK2 128/132 .mdl (4 have no YOBJ —
  package fragments, not models). Textures decoded from the RTX3
  blobs (face/karada/attire PNGs eye-checked; Tenzan's face and
  Misawa's NOAH green verified in renders).
- Re-rig: validate V1–V9 PASS on 50/50 files (29/29 WK1, 21/21 WK2);
  the 2 flip-check flags (wk1_002_088, wk2_032) are source-geometry
  FACE-SPREAD (long tris in the PS2 mesh, present in the unrigged
  source — not a rigging defect). Pose test PASS on the pre-fix set
  (l); post-fix, the idle renders below are the pose arbiter (the
  idle is the pose that tore the chest). 0 stripped mass; 0
  zero-weight verts. Rigid fingers (WK finger weights go to the
  wrist — per-finger weights splay into spikes under pose because
  the WK hand sits ~0.12 m from Cody's finger pivots; the KoC2-style
  shoulder repose is COUNTERPRODUCTIVE for WK — it moves the elbow
  away from Cody's elbow — and is not used).
- Gate fixes (l2): the first gate renders found two systematic WK2
  defects, both fixed and re-gated. (1) WHITE FACE: 12 WK2 GLBs
  carried an untextured `blood` face-front mesh (in-game bleeding
  overlay) rendered opaque white over the real face — stripped by
  `strip_blood.py` (one file, wk2_062_c, needed --keep-mesh: its
  blood mesh sits mid-list and dropping it broke V4's index-based
  compare). The converter now skips `blood` submeshes. (2) CHEST
  TEAR under the idle: WK chest verts were skinned mostly onto
  J_Neck/J_Head/J_Shoulder — fixed by `repair_wk_chest.py` (v6-style
  gradual transfer to J_Chest/J_Spine2/J_Spine1; smoothing was tried
  and REJECTED — it broke multi-mesh seam coherence). Residual on
  the pilot: a mild sternum groove, same class as the v6 lane's
  accepted minor. All 21 WK2 GLBs re-validated PASS + flip CLEAN
  after the fixes (except 032's pre-existing source-geometry flag).
- Renders: bind + real-2K26-idle (Entrance 8407 f=1355), front +
  3/4, eye-checked PASS — 78/78 frames on disk, QC 0 flagged.
  WK1 fronts (Misawa's NOAH green, Arashi's All Japan shirt) +
  flip-flagged 088 (red/white coat, GHC belt) + WK1 alt binds all
  PASS. WK2 fronts (Nakanishi, Inoue, Tenryu, Kea, Murakami,
  Nishimura, Yamamoto, Hansen, Tanaka) + flip-flagged 032 (black
  coat, gold lapels, red kanji) all PASS post-fix: real faces
  everywhere, chests read as pecs with no torn spikes, legs clean,
  no accessory explosions. All 11 WK2 alt binds PASS (incl.
  Hansen's cowboy-hat/chaps attire, 058_c's long coat — its sleeves
  read white-lined in the T-pose bind, source garment). Known
  minors: Tanaka's mild sternum groove (see gate-fixes note above);
  Inoue's white top shows mild shoulder creasing in the idle.

### Honest limits (do not merge expecting these to be done)
- **Akiyama + Taue: NO WK model exists.** All 29 WK1 YOBJs are
  identified/classified and neither is among them; neither is in
  WK2 (no NOAH/AJPW). They return to the gap lane's build list.
  (The round-2 lead's "WK1 holds 11 names" is wrong for these two —
  they're roster members without standalone YOBJs.)
- **Fuchi + Hase: NO WK2 model found.** No obj0, no name in the
  DIP, no face/render match. They return to the gap lane.
- **Super Strong Machine: UNIDENTIFIED.** The only unidentified
  masked WK2 wrestler is the white-masked man (wk2_002/013); his
  mask renders white because its 'blood' material has no texture
  (true color unknown from the data) and his trunks don't match
  SSM's classic look. NOT wired — needs a ruling on whether this
  is SSM. NEW EVIDENCE (l2): the white face may be the same
  blood-plate artifact fixed in this PR (an untextured face-front
  mesh rendering opaque white over a real face) — he may not be
  masked at all. Strip the blood mesh from wk2_002/013 and
  re-render before ruling; a face reveal is the deciding evidence.
- WK1's 3 Box02 models (014_109/all/all_b) are untextured props
  (mats=0), not wrestlers — not wired.
- The 2 flip-flagged models (088, 032) ship with the source
  geometry as-is; the long tris are PS2 mesh artifacts.

### Sources
Both ISOs free from archive.org `ps2-isos-and-translations`
(WK1 SLPM-66401 md5 294c5b7e89ada4767ffc0ad1a1856364; WK2
SLPM-66714 md5 247c80fd05d398e2bfc4899760e20ead). Nothing bought.
"""


def token():
    with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
        for line in f:
            if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
                return line.strip().split('=', 1)[1]
    raise SystemExit('no token in .env')


TOK = token()


def api(method, path, payload=None):
    url = f'https://api.github.com/repos/{OWNER}/{REPO}{path}'
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header('Authorization', f'token {TOK}')
    req.add_header('Accept', 'application/vnd.github+json')
    if data:
        req.add_header('Content-Type', 'application/json')
    with urllib.request.urlopen(req, timeout=300) as r:
        return json.loads(r.read().decode())


def git_blob_sha(data: bytes) -> str:
    h = hashlib.sha1()
    h.update(f'blob {len(data)}\0'.encode())
    h.update(data)
    return h.hexdigest()


def main():
    # 1. live head check vs the wiring base
    br = api('GET', f'/branches/{BASE}')
    head_sha = br['commit']['sha']
    head_tree = br['commit']['commit']['tree']['sha']
    print(f'base {BASE} head: {head_sha}')
    base_file = os.path.join(WORK, 'wiring_base.json')
    if not os.path.exists(base_file):
        print('REFUSING: wiring_base.json missing — re-run the fetch + wiring first')
        return 1
    recorded = json.load(open(base_file))
    if recorded.get('head') != head_sha:
        print(f"REFUSING: wiring was built on {recorded.get('head')}, "
              f"live head is {head_sha}")
        print('Re-fetch the base files + re-run build_wiring.py + the generator.')
        return 1
    print('wiring base matches live head — OK')

    # 2. read + hash every file
    blobs = []
    for repo_path, local_rel in FILES:
        lp = os.path.join(WORK, local_rel)
        if not os.path.exists(lp):
            print(f'MISSING LOCAL FILE: {lp}')
            return 1
        data = open(lp, 'rb').read()
        blobs.append((repo_path, data, git_blob_sha(data)))
        print(f'  {repo_path}: {len(data)} B, blob {git_blob_sha(data)[:12]}')
    total = sum(len(d) for _, d, _ in blobs)
    print(f'{len(blobs)} files, {total} B total')
    if DRY:
        print('DRY RUN — no API writes')
        return 0

    # 3. create blobs
    entries = []
    for repo_path, data, expected in blobs:
        b = api('POST', '/git/blobs', {
            'content': base64.b64encode(data).decode(),
            'encoding': 'base64',
        })
        if b['sha'] != expected:
            print(f'BLOB SHA MISMATCH for {repo_path}: api {b["sha"]} '
                  f'vs local {expected}')
            return 1
        entries.append({'path': repo_path, 'mode': '100644',
                        'type': 'blob', 'sha': b['sha']})
        print(f'  blob ok {repo_path[:60]}')

    # 4. tree on the base tree
    tree = api('POST', '/git/trees',
               {'base_tree': head_tree, 'tree': entries})
    print(f'tree: {tree["sha"]}')

    # 5. commit
    commit = api('POST', '/git/commits', {
        'message': ('Wrestle Kingdom 1 + 2 models: 26 rigged GLBs, 11 '
                    'wrestlers wired (Misawa, Arashi, Nakanishi, Inoue, '
                    'Tenryu, Kea, Murakami, Nishimura, Yamamoto, Hansen, '
                    'Tanaka)\n\n'
                    'PS2 YOBJ extraction + RTX3 textures + universal '
                    '175-joint re-rig (rigid fingers). WK becomes the '
                    'front attire ahead of KoC2/VPW2. 7 new candidate '
                    'entries (canon_name null); 4 existing entries get '
                    'WK fronts with KoC2 kept as legacy alts. Pipeline '
                    'tools in tools/yobj2glb/ (yobj_ps2.py + retarget_wk.py '
                    '+ README_WK.md). Akiyama/Taue/Fuchi/Hase have no WK '
                    'model (see PR body); SSM unidentified.'),
        'tree': tree['sha'],
        'parents': [head_sha],
    })
    print(f'commit: {commit["sha"]}')

    # 6. branch ref (create, or update if it already exists)
    try:
        api('POST', '/git/refs',
            {'ref': f'refs/heads/{BRANCH}', 'sha': commit['sha']})
        print(f'branch {BRANCH} created')
    except urllib.error.HTTPError as e:
        if e.code == 422:
            api('PATCH', f'/git/refs/heads/{BRANCH}',
                {'sha': commit['sha'], 'force': True})
            print(f'branch {BRANCH} updated (force)')
        else:
            raise

    # 7. PR
    pr = api('POST', '/pulls', {
        'title': ('Wrestle Kingdom 1 + 2 models: 26 rigged GLBs, 11 '
                  'wrestlers wired (Misawa, Arashi, Nakanishi, Inoue, '
                  'Tenryu, Kea, Murakami, Nishimura, Yamamoto, Hansen, '
                  'Tanaka)'),
        'head': BRANCH,
        'base': BASE,
        'body': PR_BODY,
    })
    print(f'PR #{pr["number"]}: {pr["html_url"]} '
          f'mergeable={pr.get("mergeable")} state={pr.get("state")}')
    print(f'mergeable_state={pr.get("mergeable_state")}')
    return 0


if __name__ == '__main__':
    sys.exit(main())
