#!/usr/bin/env python3
"""Land the audio v2 brick as a PR vs muse/web-upgrade via the GitHub Data API.

Adapted from lane (d)'s land_pr.py. Differences for v2 (the module already
exists on the branch from PR #336):
  - the dist change REPLACES the exact v1 module bytes with v2 (splice2.py),
    aborting if the v1 bytes aren't found verbatim;
  - the manifest entry is UPDATED IN PLACE (lines + moduleSourceSha256) via
    a targeted textual replacement inside that entry's span — the rest of
    the manifest file is byte-identical;
  - clips-manifest.json is the FULL merged manifest (v1 rows fetched fresh
    from the base branch + the new v2 rows);
  - only NEW .ogg clips are pushed (v1 clips already live on the branch);
  - the base head is re-checked immediately before the branch create — if
    the head moved while we worked, we abort and re-run (cheap: all inputs
    are local by then).

Flow: fetch head of muse/web-upgrade + fresh dist + manifest + v1 module +
v1 clips-manifest -> splice2 -> manifest update -> merge manifests ->
create branch muse/audio-2k26-v2 -> blobs -> tree -> commit -> ref -> PR
-> verify PR head's dist blob SHA matches what we pushed.

Usage: GH_TOKEN=... python3 land_pr2.py [--dry-run]
Requires: repo-files/src/modules/BANNON_AUDIO_2K26.js (v2),
  repo-files/assets/audio/2k26/*.ogg (NEW clips only) + clips-manifest-v2.json,
  splice2.py (imported via subprocess).
"""
import base64
import hashlib
import json
import os
import re
import subprocess
import sys
import urllib.request

ROOT = os.path.dirname(os.path.abspath(__file__))
REPO = 'mhvnsnt/Bannon'
BASE_BRANCH = 'muse/web-upgrade'
BRANCH = 'muse/audio-2k26-v2'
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


def update_manifest_entry(manifest_raw, mod_sha256, mod_lines):
    """Update the BANNON_AUDIO_2K26 entry in place (lines + sha256 only).

    The manifest mixes escaped (\\u2014) and literal UTF-8, so this is a
    targeted textual replacement inside the entry's own span — every other
    byte of the file is untouched.
    """
    text = manifest_raw.decode('utf-8')
    marker = '"name": "BANNON_AUDIO_2K26"'
    start = text.find(marker)
    assert start > 0, 'BANNON_AUDIO_2K26 entry not found in manifest'
    # entry ends at the next entry's opening or the array close
    nxt = text.find('\n    {\n      "name":', start + 1)
    arr_close = text.find('\n  ]', start)
    end = min([x for x in (nxt, arr_close) if x > 0])
    span = text[start:end]
    assert '"moduleSourceSha256"' in span, 'sha field not in entry span'
    assert '"lines"' in span, 'lines field not in entry span'
    new_span = re.sub(r'"lines": \d+', f'"lines": {mod_lines}', span, count=1)
    new_span = re.sub(r'"moduleSourceSha256": "[0-9a-f]+"',
                      f'"moduleSourceSha256": "{mod_sha256}"', new_span, count=1)
    assert new_span != span, 'manifest entry unchanged by update (regex missed?)'
    out = (text[:start] + new_span + text[end:]).encode('utf-8')
    check = json.loads(out)
    entries = [m for m in check['modules'] if m['name'] == 'BANNON_AUDIO_2K26']
    assert len(entries) == 1, 'entry count wrong after update'
    assert entries[0]['lines'] == mod_lines, 'lines not updated'
    assert entries[0]['moduleSourceSha256'] == mod_sha256, 'sha not updated'
    before = json.loads(manifest_raw)
    assert len(check['modules']) == len(before['modules']), 'module count changed'
    return out


def main():
    dry_run = '--dry-run' in sys.argv
    if not TOKEN:
        raise SystemExit('GH_TOKEN not set (source ~/workspace/mpersona-scaffold/.env)')
    module_v2 = open(os.path.join(ROOT, 'repo-files/src/modules/BANNON_AUDIO_2K26.js'), 'rb').read()
    mod_sha256 = hashlib.sha256(module_v2).hexdigest()
    mod_lines = module_v2.count(b'\n')
    print(f'module v2: {len(module_v2)} B, {mod_lines} lines, sha256 {mod_sha256[:16]}...')

    head = api('GET', f'/repos/{REPO}/git/ref/heads/{BASE_BRANCH}')
    head_sha = head['object']['sha']
    print(f'head {BASE_BRANCH} = {head_sha}')
    head_commit = api('GET', f'/repos/{REPO}/git/commits/{head_sha}')
    base_tree = head_commit['tree']['sha']

    # fresh base files (v1 module bytes from ORIGIN — ground truth for splice2)
    dist = get_blob_bytes('BANNON_v150.html', BASE_BRANCH)
    manifest_raw = get_blob_bytes('src/modules/manifest.json', BASE_BRANCH)
    module_v1 = get_blob_bytes('src/modules/BANNON_AUDIO_2K26.js', BASE_BRANCH)
    clips_v1 = json.loads(get_blob_bytes('assets/audio/2k26/clips-manifest.json', BASE_BRANCH))
    print(f'fresh dist: {len(dist)} B; fresh manifest: {len(manifest_raw)} B; '
          f'v1 module: {len(module_v1)} B; v1 clips manifest: {len(clips_v1)} rows')

    # splice2 (replace v1 bytes with v2 bytes)
    tmp = os.path.join(ROOT, '.land-tmp')
    os.makedirs(tmp, exist_ok=True)
    dist_in = os.path.join(tmp, 'dist-in.html')
    v1_file = os.path.join(tmp, 'module-v1.js')
    dist_out = os.path.join(tmp, 'dist-out.html')
    open(dist_in, 'wb').write(dist)
    open(v1_file, 'wb').write(module_v1)
    r = subprocess.run([sys.executable, os.path.join(ROOT, 'splice2.py'), dist_in, v1_file,
                        os.path.join(ROOT, 'repo-files/src/modules/BANNON_AUDIO_2K26.js'),
                        dist_out], capture_output=True, text=True)
    print(r.stdout.strip())
    if r.returncode != 0:
        raise SystemExit(f'splice2 FAILED (head moved?): {r.stderr[-800:]}')
    new_dist = open(dist_out, 'rb').read()

    new_manifest = update_manifest_entry(manifest_raw, mod_sha256, mod_lines)
    print(f'manifest: BANNON_AUDIO_2K26 entry updated in place '
          f'(lines={mod_lines}, sha256={mod_sha256[:12]}...)')

    # merge clip manifests (v1 rows + new v2 rows, no dup clip ids)
    clip_dir = os.path.join(ROOT, 'repo-files/assets/audio/2k26')
    clip_files = sorted(f for f in os.listdir(clip_dir) if f.endswith('.ogg'))
    assert clip_files, 'no new clips in repo-files/assets/audio/2k26/'
    clips_v2 = json.load(open(os.path.join(clip_dir, 'clips-manifest-v2.json')))
    v1_ids = {m['clip'] for m in clips_v1}
    assert not (v1_ids & {m['clip'] for m in clips_v2}), 'v2 clip id collides with v1'
    merged = clips_v1 + clips_v2
    merged_bytes = json.dumps(merged, indent=1).encode('utf-8')
    print(f'clips: {len(clip_files)} new .ogg; manifest {len(clips_v1)} -> {len(merged)} rows')

    files = {
        'src/modules/BANNON_AUDIO_2K26.js': module_v2,
        'src/modules/manifest.json': new_manifest,
        'BANNON_v150.html': new_dist,
        'assets/audio/2k26/clips-manifest.json': merged_bytes,
    }
    for f in clip_files:
        files[f'assets/audio/2k26/{f}'] = open(os.path.join(clip_dir, f), 'rb').read()
    total = sum(len(v) for v in files.values())
    print(f'payload: {len(files)} files, {total / 1e6:.2f} MB total')
    if dry_run:
        print('DRY RUN — stopping before any API write')
        return 0

    # PUSH-TIME head re-check: abort if the base moved while we worked
    head2 = api('GET', f'/repos/{REPO}/git/ref/heads/{BASE_BRANCH}')
    if head2['object']['sha'] != head_sha:
        raise SystemExit(f'base moved during landing ({head_sha[:8]} -> '
                         f'{head2["object"]["sha"][:8]}) — re-run to rebuild on the new head')
    print(f'base head verified unchanged at push time: {head_sha[:8]}')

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

    from collections import Counter
    roles = Counter(m['role'] for m in clips_v2)
    role_str = ', '.join(f'{v} {k}' for k, v in sorted(roles.items()))
    commit = api('POST', f'/repos/{REPO}/git/commits', {
        'message': (f'Audio v2: commentary lines, crowd chants, superstar VO, more themes\n\n'
                    f'Extends BANNON_AUDIO_2K26 (PR #336) with {len(clips_v2)} new clips '
                    f'({role_str}) decoded from the next fg-03 selective pulls. '
                    'Commentary stingers fire on big moments (finisher connects, '
                    'winner, huge pops) with a cooldown; chant beds layer in at high '
                    'heat; superstar VO plays on entrances; the ring bell (if found) '
                    'sounds on declareWinner. Dist change is a byte-exact module '
                    'replacement (v1 bytes -> v2 bytes, prefix/suffix identical).'),
        'tree': tree['sha'], 'parents': [head_sha]})
    print(f'commit {commit["sha"]}')
    api('PATCH', f'/repos/{REPO}/git/refs/heads/{BRANCH}', {'sha': commit['sha'], 'force': False})
    print(f'branch {BRANCH} -> {commit["sha"][:8]}')

    pr = api('POST', f'/repos/{REPO}/pulls', {
        'title': 'Audio v2: commentary lines, crowd chants, superstar VO, more themes',
        'head': BRANCH, 'base': BASE_BRANCH,
        'body': ('Lane (d2) AUDIO, full 2K26 pull — v2, extending PR #336.\n\n'
                 f'**What:** {len(clips_v2)} new clips ({role_str}) + module v2. '
                 'Commentary stingers on big moments (finisher connects, winner, '
                 'huge pops, 8 s cooldown, beds duck under lines); chant beds layer '
                 'in at high heat; superstar VO on entrances; ring bell on '
                 'declareWinner (if found in this pull).\n\n'
                 '**Sources:** fg-03 selective pulls (see lane workdir PLAN.md for '
                 'the batch list). Decoded on the VM with vgmstream (Vorbis) + '
                 'opusww2ogg.py (Wwise Opus).\n\n'
                 '**Verification:** node --check + vm harness checks '
                 '(`harness-audio2k.cjs`, extended for v2). Live browser check '
                 '(sound plays, no console errors, no 404s) is queued with the '
                 'coordinator — this lane has no browser access.\n\n'
                 '**Known gaps:** commentary lines are content-unlabeled (hashed '
                 'Wwise IDs — stingers are picked by duration/energy, not by '
                 'transcript); themes remain pool-random (no per-superstar mapping).')})
    print(f'PR #{pr["number"]}: {pr["html_url"]}')

    pr_head = api('GET', f'/repos/{REPO}/git/ref/heads/{BRANCH}')
    assert pr_head['object']['sha'] == commit['sha'], 'branch ref mismatch after push'
    dist_blob = api('GET', f'/repos/{REPO}/git/blobs/{tree_entries[2]["sha"]}')
    assert dist_blob['sha'] == tree_entries[2]['sha']
    print('verified: branch ref == commit; dist blob present on origin')
    print(f'\nNext: check mergeable, then PUT /pulls/{pr["number"]}/merge')
    return 0


if __name__ == '__main__':
    sys.exit(main())
