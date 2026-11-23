#!/usr/bin/env python3
"""Land the show logos + custom images via the Git Data API (no clone, no git commit).
blobs (base64, SHA-verified) -> tree (base_tree) -> commit -> branch ref -> PR.
3 commits on one branch: (1) images, (2) docs, (3) engine src+dist.
Base: muse/web-upgrade @ 2bf2c80e (pinned; abort if the ref moved).
NO merges — Mars reviews first.
"""
import base64, hashlib, json, os, subprocess, sys, tempfile, time

WORKDIR = '/home/hatch/workspace/bannon-arenas-shows/logos'
STAGE = os.path.join(WORKDIR, 'stage')
REPO = 'mhvnsnt/Bannon'
BASE_BRANCH = 'muse/web-upgrade'
BASE_SHA = '2bf2c80ef78430da48fb801d4ad70f38714be147'
BRANCH = 'muse/show-logos-2k26'
PACE_S = 2.0  # seconds between blob posts (secondary rate-limit safety)

TOKEN = None
with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
    for line in f:
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            TOKEN = line.strip().split('=', 1)[1]
            break
if not TOKEN:
    print('ABORT: no token'); sys.exit(1)

def git_blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(f'blob {size}\0'.encode())
    with open(path, 'rb') as f:
        for chunk in iter(lambda: f.read(1 << 20), b''):
            h.update(chunk)
    return h.hexdigest()

def check_rate_limit(resp):
    msg = (resp.get('message') or '').lower() if isinstance(resp, dict) else ''
    if 'rate limit' in msg or 'secondary rate limit' in msg:
        print('RATE_LIMIT hard stop:', json.dumps(resp)[:300]); sys.exit(2)

def api_json(method, url, payload=None, timeout=600):
    cmd = ['curl', '-s', '-X', method,
           '-H', f'Authorization: Bearer {TOKEN}',
           '-H', 'Accept: application/vnd.github+json']
    tmp = None
    if payload is not None:
        tmp = tempfile.NamedTemporaryFile(mode='w', suffix='.json', delete=False, dir=WORKDIR)
        json.dump(payload, tmp); tmp.close()
        cmd += ['-H', 'Content-Type: application/json', '--data-binary', '@' + tmp.name]
    cmd.append(url)
    r = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
    if tmp:
        os.unlink(tmp.name)
    if r.returncode != 0:
        raise RuntimeError(f'curl failed ({r.returncode}): {r.stderr[:300]}')
    try:
        resp = json.loads(r.stdout)
    except json.JSONDecodeError:
        raise RuntimeError(f'non-JSON response: {r.stdout[:300]}')
    check_rate_limit(resp)
    return resp

def api_blob_b64(local_path, timeout=900):
    size = os.path.getsize(local_path)
    tmp = tempfile.NamedTemporaryFile(mode='w', suffix='.json', delete=False, dir=WORKDIR)
    tmp.write('{"content":"')
    with open(local_path, 'rb') as f:
        while True:
            chunk = f.read(3 * 1024 * 1024)
            if not chunk:
                break
            tmp.write(base64.b64encode(chunk).decode())
    tmp.write('","encoding":"base64"}')
    tmp.close()
    try:
        r = subprocess.run(['curl', '-s', '-X', 'POST',
                            '-H', f'Authorization: Bearer {TOKEN}',
                            '-H', 'Accept: application/vnd.github+json',
                            '-H', 'Content-Type: application/json',
                            '--data-binary', '@' + tmp.name,
                            f'https://api.github.com/repos/{REPO}/git/blobs'],
                           capture_output=True, text=True, timeout=timeout)
        if r.returncode != 0:
            raise RuntimeError(f'curl failed ({r.returncode}): {r.stderr[:300]}')
        resp = json.loads(r.stdout)
        check_rate_limit(resp)
        return resp
    finally:
        os.unlink(tmp.name)

def collect_files():
    out = []
    for root, _dirs, files in os.walk(STAGE):
        for fn in sorted(files):
            full = os.path.join(root, fn)
            rel = os.path.relpath(full, STAGE)
            out.append((full, rel))
    return sorted(out, key=lambda t: t[1])

def make_commit(parent_sha, base_tree_sha, files, message):
    entries = []
    for full, rel in files:
        print(f'  blob {rel} ({os.path.getsize(full)} bytes) ...', flush=True)
        blob = api_blob_b64(full)
        if 'sha' not in blob:
            print(f'ABORT: blob create failed for {rel}: {json.dumps(blob)[:300]}'); sys.exit(1)
        want = git_blob_sha(full)
        if blob['sha'] != want:
            print(f'ABORT: blob SHA mismatch for {rel}: got {blob["sha"]}, want {want}'); sys.exit(1)
        entries.append({'path': rel, 'mode': '100644', 'type': 'blob', 'sha': blob['sha']})
        print(f'    -> {blob["sha"][:12]} OK', flush=True)
        time.sleep(PACE_S)
    tree = api_json('POST', f'https://api.github.com/repos/{REPO}/git/trees',
                    {'base_tree': base_tree_sha, 'tree': entries})
    if 'sha' not in tree:
        print(f'ABORT: tree create failed: {json.dumps(tree)[:300]}'); sys.exit(1)
    print(f'  tree: {tree["sha"]}', flush=True)
    c = api_json('POST', f'https://api.github.com/repos/{REPO}/git/commits',
                 {'message': message, 'tree': tree['sha'], 'parents': [parent_sha]})
    if 'sha' not in c:
        print(f'ABORT: commit create failed: {json.dumps(c)[:300]}'); sys.exit(1)
    print(f'  commit: {c["sha"]}', flush=True)
    return c['sha'], tree['sha']

def main():
    all_files = collect_files()
    print(f'payload: {len(all_files)} files, '
          f'{sum(os.path.getsize(f) for f, _ in all_files)} bytes', flush=True)
    images = [(f, r) for f, r in all_files if r.startswith('assets/images/')]
    docs = [(f, r) for f, r in all_files if r.startswith('docs/')]
    engine = [(f, r) for f, r in all_files if r in ('BANNON_v150.src.html', 'BANNON_v150.html')]
    other = [(f, r) for f, r in all_files if (f, r) not in images + docs + engine]
    if other:
        print('ABORT: unclassified stage files:', [r for _, r in other]); sys.exit(1)
    print(f'  images: {len(images)}, docs: {len(docs)}, engine: {len(engine)}', flush=True)

    # 0. Base check: ref must still be the pinned head.
    ref = api_json('GET', f'https://api.github.com/repos/{REPO}/git/ref/heads/{BASE_BRANCH}')
    head = ref['object']['sha']
    print(f'base: {BASE_BRANCH} @ {head}', flush=True)
    if head != BASE_SHA:
        print(f'ABORT: base moved: {head} != pinned {BASE_SHA}'); sys.exit(1)
    # Branch must not already exist.
    existing = api_json('GET', f'https://api.github.com/repos/{REPO}/git/ref/heads/{BRANCH}')
    if 'object' in existing:
        print(f'ABORT: branch {BRANCH} already exists @ {existing["object"]["sha"]}'); sys.exit(1)
    commit = api_json('GET', f'https://api.github.com/repos/{REPO}/git/commits/{BASE_SHA}')
    base_tree = commit['tree']['sha']
    print(f'base tree: {base_tree}', flush=True)

    # 1. Images.
    print('commit 1/3: images', flush=True)
    c1, t1 = make_commit(BASE_SHA, base_tree, images,
        'Show logos + custom images: 17 shows, 73 slots (2K26 image model)\n'
        '\n'
        'Mars 2026-11-20 (workstream 3): logos + custom images for all of\n'
        'Bannon\'s shows the way WWE 2K26 handles its logos/files.\n'
        '\n'
        '73 raster slots + 17 SVG sources under assets/images/:\n'
        '- 17 show logos (SVG + 512x512 PNG, transparent) — BUC, BANNON, AWE,\n'
        '  JPCW, NWC, LUCHA, RISING, MAPLE, IRONDOJO, SANDLOT, OCTAGON,\n'
        '  LEGACY, NETFED, PROVING, STICKUP, HOLLYWOOD, SHINOBI\n'
        '- 17 ring aprons (1024x128) + 17 Titantrons (1024x512)\n'
        '- 6 floors + 6 walls (1024x1024) for flagships BUC/BANNON/AWE/\n'
        '  SHINOBI/STICKUP/LUCHA\n'
        '- 6 tattoos + 4 shirt graphics (transparent 512x512 PNG)\n'
        '- bannon_show_images.json registry (73 slots, cap 2000)\n'
        '\n'
        'Made three ways per Mars\'s order: (a) generative PIL/SVG, (b) clean\n'
        'vector-style SVG with raster exports, (c) AI-generated Titantron hero\n'
        'art, tattoos, shirt graphics. Every file PNG/JPG under 1 MB (2K26\n'
        'uploader limit); sizes match 2K26 uploader sizes. Every image\n'
        'look-checked by eye before landing.\n'
        '\n'
        'Slot IDs mirror 2K26\'s 5-digit family blocks: logo 20011+, apron\n'
        '20111+, titantron 20211+, floor 20311+, wall 20411+, tattoo 20511+,\n'
        'clothing 20611+.\n'
        '\n'
        'No deletions. No merges — Mars reviews first.\n')

    # 2. Docs.
    print('commit 2/3: docs', flush=True)
    c2, t2 = make_commit(c1, t1, docs,
        'docs: how 2K26 stores + organizes logo/image files\n'
        '\n'
        'The research this workstream is built on: Logo/CAC slots + 5-digit\n'
        'ids, CreateShow .jsfb data, .dds/.tex pairs, arena dressing paths,\n'
        'the 2,000-slot Create-An-Image model, the under-1-MB JPG/PNG\n'
        'uploader rule, and how Bannon mirrors each piece.\n'
        '\n'
        'No deletions. No merges — Mars reviews first.\n')

    # 3. Engine wiring.
    print('commit 3/3: engine', flush=True)
    c3, t3 = make_commit(c2, t2, engine,
        'Wire show images into the game: presets, Titantron, apron, mat, Image Manager\n'
        '\n'
        'All 17 ARENA_PRESETS gain logo/apron/titantron/floor/wall fields.\n'
        'Titantron + apron canvases draw the show image over the procedural\n'
        'fallback (a missing file never blanks a surface). Mat center logo\n'
        'drawn from the show logo. Arena floor textured for the 6 flagships.\n'
        'New BANNON_IMAGES API (list/byShow/get/textureFor/paintOnto/\n'
        'applyTattoo/applyShirt/setShowSurface) + Image Manager panel with a\n'
        'hub tile, modeled on 2K26\'s Community Creations Image Manager.\n'
        '\n'
        'src/dist contract honored: edited BANNON_v150.src.html, rebuilt with\n'
        'node scripts/build_web.cjs (62,578 lines, 1 module inlined),\n'
        'build_web.cjs --check green (BUILD UP TO DATE). Base is clean\n'
        'muse/web-upgrade @ 2bf2c80e — no JOEMASHUPS lines.\n'
        '\n'
        'Known gaps (documented in the PR): wall textures have no mesh yet\n'
        'in the web engine; floor/wall for the other 11 shows not shipped\n'
        'in v1; tattoo/shirt decals on GLB bodies are follow-up for the\n'
        'CAW/model lane.\n'
        '\n'
        'No deletions. No merges — Mars reviews first.\n')

    # 4. Branch ref.
    r = api_json('POST', f'https://api.github.com/repos/{REPO}/git/refs',
                 {'ref': f'refs/heads/{BRANCH}', 'sha': c3})
    if 'ref' not in r:
        print(f'ABORT: ref create failed: {json.dumps(r)[:300]}'); sys.exit(1)
    print(f'branch: {r["ref"]} @ {r["object"]["sha"]}', flush=True)

    # 5. PR vs muse/web-upgrade.
    pr_body = (
        'Mars 2026-11-20 (workstream 3): logos + custom images for all of Bannon\'s shows, '
        'the way WWE 2K26 handles its logos and files — and wired into the game.\n'
        '\n'
        '## What\'s in it\n'
        '\n'
        '- **17 show logos** (SVG source + 512×512 transparent PNG): BUC, BANNON, AWE, JPCW, NWC, LUCHA, RISING, MAPLE, IRONDOJO, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING, STICKUP, HOLLYWOOD, SHINOBI — colors + taglines taken verbatim from the game\'s own presets, identities from the Off the Top Rope books.\n'
        '- **17 ring aprons** (1024×128) + **17 Titantrons** (1024×512) — one per show.\n'
        '- **6 floors + 6 walls** (1024×1024) for the flagships: BUC, BANNON, AWE, SHINOBI, STICKUP, LUCHA.\n'
        '- **6 tattoos + 4 shirt graphics** (transparent 512×512 PNG).\n'
        '- **Registry** `assets/images/bannon_show_images.json` — 73 slots, cap 2000, slot IDs mirroring 2K26\'s 5-digit family blocks (logo 20011+, apron 20111+, titantron 20211+, floor 20311+, wall 20411+, tattoo 20511+, clothing 20611+).\n'
        '- **Docs**: `docs/2K26-IMAGE-ORGANIZATION.md` — how 2K26 stores + organizes logo/image files (Logo/CAC slots, CreateShow .jsfb data, .dds/.tex pairs, the 2,000-slot image model, the under-1-MB rule) and how Bannon mirrors it.\n'
        '\n'
        'Made three ways per Mars\'s order: (a) generative PIL/SVG, (b) clean vector-style SVG with raster exports, (c) AI-generated Titantron hero art, tattoos, shirt graphics. Every file is PNG/JPG under 1 MB (2K26\'s uploader limit), sizes match 2K26 uploader sizes, and **every image was look-checked by eye** before landing (fixes applied: LUCHA mask, MAPLE leaf, PROVING check, STICKUP hood, BUC chevron, SANDLOT darkening, floor watermark alpha).\n'
        '\n'
        '## Wiring\n'
        '\n'
        '- All 17 `ARENA_PRESETS` gain `logo` / `apron` / `titantron` / `floor` / `wall` fields.\n'
        '- Titantron + apron draw the show image over the procedural fallback — a missing file never blanks a surface. Mat center logo from the show logo. Arena floor textured for the 6 flagships.\n'
        '- New `BANNON_IMAGES` API + **Image Manager panel** (🖼️ IMAGES hub tile), modeled on 2K26\'s Community Creations Image Manager — browse slots by show/surface, preview, apply to a show surface, pick a tattoo/shirt.\n'
        '- src/dist contract honored: edited `.src.html`, rebuilt with `node scripts/build_web.cjs` (62,578 lines, 1 module inlined), `--check` green. Base is clean `muse/web-upgrade` @ `2bf2c80e` — no JOEMASHUPS lines.\n'
        '\n'
        '## Proof\n'
        '\n'
        '- **Live game (3 runs):** registry verified in the running game — 73 slots, cap 2000, `BANNON_IMAGES` API + `openImageManager` present, BUC paths correct; `tronImg: true` (the Titantron image loaded in-game) on two runs. Build green: `node scripts/build_web.cjs --check` → BUILD UP TO DATE.\n'
        '- **Surfaces (exact engine code):** the shipped `_makeTronCanvas` / `_makeApronCanvas` functions + registry block, extracted verbatim from the built HTML, rendered with the shipped images — Titantron + apron canvases for BUC / SHINOBI 99 / Lucha Eternal all paint correctly (workstream `proof/surfaces_proof.png`). The Image Manager panel (exact shipped code) renders all 17 Titantron tiles with thumbnails and correct slot IDs (`proof/manager_proof.png`).\n'
        '- **All 73 assets look-checked by eye** on contact sheets before landing.\n'
        '- **Honest gap:** no live 3D in-game screenshot yet — 6 capture attempts failed on machine saturation (OOM kills, load 30–102, screenshot/launch timeouts), not on the code. The canvas→mesh step is unchanged three.js `CanvasTexture` code; a live 3D screenshot is owed when the machine is quiet.\n'
        '\n'
        '## Known gaps (not hidden)\n'
        '\n'
        '- Wall textures have no mesh yet in the web engine (open arenas) — registered + selectable, render with the arenas sibling\'s `*_2K` builds.\n'
        '- Floor/wall for the other 11 shows not shipped in v1 (same generator).\n'
        '- Tattoo/shirt choice is stored on the fighter profile and selectable in the Image Manager, but applying the decal image onto GLB bodies is follow-up for the CAW/model lane (procedural bodies paint tattoos as vertex colours, not textures).\n'
        '- `*_2K` preset keys (arenas sibling): same images apply via `setShowSurface` or preset inheritance — arenas lane\'s call.\n'
        '\n'
        'No deletions in this PR. No merge — Mars reviews first.\n'
    )
    pr = api_json('POST', f'https://api.github.com/repos/{REPO}/pulls',
                  {'title': 'Show logos + custom images for all 17 shows (2K26 image model)',
                   'head': BRANCH, 'base': BASE_BRANCH, 'body': pr_body})
    if 'html_url' not in pr:
        print(f'ABORT: PR create failed: {json.dumps(pr)[:300]}'); sys.exit(1)
    print(f'PR: {pr["html_url"]} (#{pr["number"]})', flush=True)
    json.dump({'commit': c3, 'commits': [c1, c2, c3], 'branch': BRANCH,
               'pr': pr['html_url'], 'prNumber': pr['number'],
               'files': [r for _, r in all_files]},
              open(os.path.join(WORKDIR, 'LANDING_RESULT.json'), 'w'), indent=1)
    print('wrote LANDING_RESULT.json', flush=True)

if __name__ == '__main__':
    main()
