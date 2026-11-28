#!/usr/bin/env python3
"""Land the audio brick as a PR vs muse/web-upgrade via the GitHub Data API.

Flow (all Data API, no git checkout — the NO-SPARSE-COMMIT LAW):
  1. fetch head of muse/web-upgrade + fresh BANNON_v150.html + manifest.json
  2. re-run the hand-splice on the FRESH dist (aborts if the anchor moved
     or the module is already present) + append the manifest entry
     (sha256 computed from the final module file)
  3. create branch muse/audio-2k26-v1 from head
  4. create blobs for: module, manifest, spliced dist, all clips +
     clips-manifest.json (each blob its own API call; dist ~6.8 MB is
     under the 25 MB piece limit)
  5. create tree (base_tree=head tree, ~27 entries) -> commit -> ref
  6. create PR, verify the PR head's dist blob SHA matches what we pushed

Usage: GH_TOKEN=... python3 land_pr.py [--dry-run]
Requires: repo-files/src/modules/BANNON_AUDIO_2K26.js,
  repo-files/assets/audio/2k26/*.ogg + clips-manifest.json,
  manifest-entry.json, splice.py (imported).
"""
import base64
import hashlib
import json
import os
import subprocess
import sys
import urllib.request

ROOT = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ROOT)
REPO = 'mhvnsnt/Bannon'
BASE_BRANCH = 'muse/web-upgrade'
BRANCH = 'muse/audio-2k26-v1'
API = 'https://api.github.com'
TOKEN = os.environ.get('GH_TOKEN') or os.environ.get('GITHUB_PERSONAL_ACCESS_TOKEN')


def api(method, path, body=None, expect=(200, 201)):
    req = urllib.request.Request(API + path, method=method)
    req.add_header('Authorization', 'Bearer ' + TOKEN)
    req.add_header('Accept', 'application/vnd.github+json')
    req.add_header('X-GitHub-Api-Version', '2022-11-28')
    data = json.dumps(body).encode() if body is not None else None
    if data:
        req.add_header('Content-Type', 'application/json')
    try:
        with urllib.request.urlopen(req, data=data, timeout=300) as r:
            return json.loads(r.read() or b'{}')
    except urllib.error.HTTPError as e:
        detail = e.read().decode('utf-8', 'replace')[:500]
        raise SystemExit(f'API {method} {path} -> HTTP {e.code}: {detail}')


def get_blob_bytes(path, ref):
    """Fetch a file's raw bytes via the contents API with the raw media type.

    The JSON contents response caps `content` at 1 MB (the 6.8 MB dist
    comes back empty); the raw Accept header returns the bytes directly.
    """
    req = urllib.request.Request(API + f'/repos/{REPO}/contents/{path}?ref={ref}', method='GET')
    req.add_header('Authorization', 'Bearer ' + TOKEN)
    req.add_header('Accept', 'application/vnd.github.raw')
    req.add_header('X-GitHub-Api-Version', '2022-11-28')
    try:
        with urllib.request.urlopen(req, timeout=300) as r:
            return r.read()
    except urllib.error.HTTPError as e:
        detail = e.read().decode('utf-8', 'replace')[:300]
        raise SystemExit(f'GET contents {path} -> HTTP {e.code}: {detail}')


def main():
    dry_run = '--dry-run' in sys.argv
    if not TOKEN:
        raise SystemExit('GH_TOKEN not set (source ~/workspace/mpersona-scaffold/.env)')
    module = open(os.path.join(ROOT, 'repo-files/src/modules/BANNON_AUDIO_2K26.js'), 'rb').read()
    mod_sha256 = hashlib.sha256(module).hexdigest()
    mod_lines = module.count(b'\n')
    print(f'module: {len(module)} B, {mod_lines} lines, sha256 {mod_sha256[:16]}...')

    head = api('GET', f'/repos/{REPO}/git/ref/heads/{BASE_BRANCH}')
    head_sha = head['object']['sha']
    print(f'head {BASE_BRANCH} = {head_sha}')
    head_commit = api('GET', f'/repos/{REPO}/git/commits/{head_sha}')
    base_tree = head_commit['tree']['sha']

    # fresh base files
    dist = get_blob_bytes('BANNON_v150.html', BASE_BRANCH)
    manifest_raw = get_blob_bytes('src/modules/manifest.json', BASE_BRANCH)
    print(f'fresh dist: {len(dist)} B; fresh manifest: {len(manifest_raw)} B')

    # splice (reuse splice.py's logic via subprocess on temp files)
    tmp = os.path.join(ROOT, '.land-tmp')
    os.makedirs(tmp, exist_ok=True)
    dist_in = os.path.join(tmp, 'dist-in.html')
    dist_out = os.path.join(tmp, 'dist-out.html')
    open(dist_in, 'wb').write(dist)
    r = subprocess.run([sys.executable, os.path.join(ROOT, 'splice.py'), dist_in,
                        os.path.join(ROOT, 'repo-files/src/modules/BANNON_AUDIO_2K26.js'),
                        dist_out], capture_output=True, text=True)
    print(r.stdout.strip())
    if r.returncode != 0:
        raise SystemExit(f'splice FAILED (head moved?): {r.stderr[-800:]}')
    new_dist = open(dist_out, 'rb').read()

    # manifest append — TEXTUAL insert, not a redump: the file mixes escaped
    # (\\u2014 in the header comment) and literal UTF-8 (em-dashes in the
    # entries), so any full-file json.dumps would reformat part of it.
    manifest = json.loads(manifest_raw)
    names = [m['name'] for m in manifest['modules']]
    if 'BANNON_AUDIO_2K26' in names:
        raise SystemExit('manifest already contains BANNON_AUDIO_2K26 — aborting')
    entry = json.load(open(os.path.join(ROOT, 'manifest-entry.json')))
    entry['moduleSourceSha256'] = mod_sha256
    entry['lines'] = mod_lines
    entry_text = json.dumps(entry, indent=2, ensure_ascii=False)
    indented = '\n'.join('    ' + line for line in entry_text.split('\n'))
    close = manifest_raw.rfind(b'\n  ]')
    assert close > 0, 'modules array close not found in manifest'
    assert manifest_raw[close - 1:close] == b'}' or manifest_raw[close - 2:close] == b'}\n', \
        'unexpected bytes before modules array close'
    new_manifest = manifest_raw[:close] + b',\n' + indented.encode() + manifest_raw[close:]
    check = json.loads(new_manifest)
    assert len(check['modules']) == len(names) + 1, 'manifest module count wrong after insert'
    assert check['modules'][-1]['name'] == 'BANNON_AUDIO_2K26', 'appended entry is not last'
    assert check['modules'][:-1] == manifest['modules'], 'existing entries changed'
    print(f'manifest: {len(names)} -> {len(names) + 1} modules (textual append, existing bytes untouched)')

    # collect clips
    clip_dir = os.path.join(ROOT, 'repo-files/assets/audio/2k26')
    clip_files = sorted(f for f in os.listdir(clip_dir) if f.endswith('.ogg'))
    assert clip_files, 'no clips in repo-files/assets/audio/2k26/'
    assert os.path.exists(os.path.join(clip_dir, 'clips-manifest.json')), 'clips-manifest.json missing'
    print(f'clips: {len(clip_files)} .ogg files')

    files = {
        'src/modules/BANNON_AUDIO_2K26.js': module,
        'src/modules/manifest.json': new_manifest,
        'BANNON_v150.html': new_dist,
        'assets/audio/2k26/clips-manifest.json': open(os.path.join(clip_dir, 'clips-manifest.json'), 'rb').read(),
    }
    for f in clip_files:
        files[f'assets/audio/2k26/{f}'] = open(os.path.join(clip_dir, f), 'rb').read()
    total = sum(len(v) for v in files.values())
    print(f'payload: {len(files)} files, {total / 1e6:.2f} MB total')
    if dry_run:
        print('DRY RUN — stopping before any API write')
        return 0

    # branch (create or reuse if it already points at head)
    try:
        api('POST', f'/repos/{REPO}/git/refs',
            {'ref': f'refs/heads/{BRANCH}', 'sha': head_sha})
        print(f'branch {BRANCH} created at {head_sha[:8]}')
    except SystemExit as e:
        if 'Reference already exists' in str(e):
            cur = api('GET', f'/repos/{REPO}/git/ref/heads/{BRANCH}')
            if cur['object']['sha'] != head_sha:
                raise SystemExit(f'branch {BRANCH} exists at a different commit — delete it first')
            print(f'branch {BRANCH} already exists at head — reusing')
        else:
            raise

    # blobs
    tree_entries = []
    for path, content in files.items():
        blob = api('POST', f'/repos/{REPO}/git/blobs',
                   {'content': base64.b64encode(content).decode(), 'encoding': 'base64'})
        tree_entries.append({'path': path, 'mode': '100644', 'type': 'blob', 'sha': blob['sha']})
        print(f'  blob {path}: {len(content)} B -> {blob["sha"][:8]}')

    tree = api('POST', f'/repos/{REPO}/git/trees',
               {'base_tree': base_tree, 'tree': tree_entries})
    print(f'tree {tree["sha"][:8]}')

    n_themes = len([f for f in clip_files if f.startswith('theme_')])
    commit = api('POST', f'/repos/{REPO}/git/commits', {
        'message': (f'Audio: real WWE 2K26 samples — crowd beds, hits, pops, {n_themes} entrance themes\n\n'
                    'First real audio samples in the game (decoded from the 2K26 fg-03\n'
                    'sound banks with vgmstream + a new Wwise-Opus demuxer). BANNON_AUDIO_2K26\n'
                    'module: crowd beds crossfaded by live match heat, tiered hit sounds\n'
                    'on registerHit connects, crowd pops on crowdReaction, winner pop on\n'
                    'declareWinner, 2K26 themes registered into the jukebox + the missing\n'
                    'playEntrance()/entranceFor() APIs the Universe shell already calls.\n'
                    'Dist change is a byte-exact hand-splice (+N/-0) at the module block.'),
        'tree': tree['sha'], 'parents': [head_sha]})
    print(f'commit {commit["sha"]}')
    api('PATCH', f'/repos/{REPO}/git/refs/heads/{BRANCH}', {'sha': commit['sha'], 'force': False})
    print(f'branch {BRANCH} -> {commit["sha"][:8]}')

    pr = api('POST', f'/repos/{REPO}/pulls', {
        'title': 'Audio: real WWE 2K26 samples (crowd beds, hits, pops, entrance themes)',
        'head': BRANCH, 'base': BASE_BRANCH,
        'body': ('Lane (d) AUDIO, full 2K26 pull — v1.\n\n'
                 '**What:** first real audio samples in the game. New module '
                 '`BANNON_AUDIO_2K26` (hand-spliced into the dist, +N/-0) + '
                 f'{len(clip_files)} clips under `assets/audio/2k26/`.\n\n'
                 '- **Crowd beds** — 3 heat tiers (quiet/med/loud) crossfaded by live '
                 'match heat (`__crowdHype` + `Crowd.momentum` + hit rate)\n'
                 '- **Hit sounds** — tiered by move power/limb, fired only when '
                 '`registerHit` flips `hitConnected` false→true (whiffs stay silent)\n'
                 '- **Crowd pops** — swell-and-fade reactions from `crowdReaction`, '
                 'scaled by intensity; winner pop on `declareWinner`\n'
                 f'- **Entrance themes** — {n_themes} real 2K26 themes registered into '
                 '`BANNON_JUKEBOX` (entrance pool; per-superstar mapping needs the '
                 'event-name pass) + the missing `playEntrance()`/`entranceFor()` APIs '
                 'the Universe shell already calls (themes silently never played)\n\n'
                 '**Sources:** fg-03 sound banks (crowds_1.pck, sfx banks, music_1/2.pck), '
                 'decoded with vgmstream (Vorbis) + a new Wwise-Opus demuxer '
                 '(`opusww2ogg.py`, in the lane workdir). 18/90 fg-03 .pck pulled '
                 '(~354 MB of 27.36 GB); the rest is disk-blocked (see lane BLOCKED.md).\n\n'
                 '**Verification:** node --check + 29/29 vm harness checks '
                 '(`harness-audio2k.cjs`: hooks chain, hits/pops/beds/heat/jukebox). '
                 'Live browser check (sound plays, no console errors, no 404s) is '
                 'queued with the coordinator — this lane has no browser access.\n\n'
                 '**Known gaps:** no ring bell found in the pulled set; themes are '
                 'pool-random (no per-superstar mapping yet); 465 music IDs still in '
                 'music_3..8 (unpulled).')})
    print(f'PR #{pr["number"]}: {pr["html_url"]}')

    # verify the PR head's dist blob matches what we pushed
    pr_head = api('GET', f'/repos/{REPO}/git/ref/heads/{BRANCH}')
    assert pr_head['object']['sha'] == commit['sha'], 'branch ref mismatch after push'
    dist_blob = api('GET', f'/repos/{REPO}/git/blobs/{tree_entries[2]["sha"]}')
    assert dist_blob['sha'] == tree_entries[2]['sha']
    print('verified: branch ref == commit; dist blob present on origin')
    print(f'\nNext: check mergeable, then PUT /pulls/{pr["number"]}/merge')
    return 0


if __name__ == '__main__':
    sys.exit(main())
