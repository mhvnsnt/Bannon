#!/usr/bin/env python3
"""Lane (d3) generic audio lander: module vN + new clips as a PR vs muse/web-upgrade.

Adapted from lane (d2)'s land_pr4.py. Differences:
  - generic: --version/--branch/--repo-files/--manifest/--commit-msg/--pr-title/--pr-body
  - api() uses the api_push.py rate-limit pattern: sleep-until-reset ONLY
    when X-RateLimit-Remaining is actually 0, else 60s backoff; 5xx +
    network errors retried with backoff.
  - dist blob tracked by path, not by tree-entry index.

Flow: fetch head + fresh dist/manifest/prev-module/prev-clips-manifest ->
splice2 (byte-exact prev module -> new module) -> manifest entry update ->
merge clip manifests -> push-time head re-check (abort + re-run if moved)
-> branch -> blobs -> tree -> commit -> ref -> PR -> verify.

Usage:
  GH_TOKEN=... python3 land_pr.py --version v5 --branch muse/audio-2k26-v5 \
    --repo-files repo-files-v5 --manifest clips-manifest-v5.json \
    --commit-msg "..." --pr-title "..." --pr-body "..." [--dry-run]
Requires: <repo-files>/src/modules/BANNON_AUDIO_2K26.js,
  <repo-files>/assets/audio/2k26/*.ogg (NEW clips only) + <manifest>,
  splice2.py (imported via subprocess).
"""
import argparse
import base64
import hashlib
import json
import os
import re
import subprocess
import sys
import time
import urllib.error
import urllib.request

ROOT = os.path.dirname(os.path.abspath(__file__))
REPO = 'mhvnsnt/Bannon'
BASE_BRANCH = 'muse/web-upgrade'
API = 'https://api.github.com'
TOKEN = os.environ.get('GH_TOKEN') or os.environ.get('GITHUB_PERSONAL_ACCESS_TOKEN')
RATE = {'remaining': 99999, 'reset': 0}


def api(method, path, body=None, expect=(200, 201)):
    """GitHub API call with api_push.py-style rate-limit handling."""
    data = json.dumps(body).encode() if body is not None else None
    backoff = (5, 15, 30, 60)
    last_err = None
    for attempt in range(5):
        req = urllib.request.Request(API + path, method=method)
        req.add_header('Authorization', 'Bearer ' + TOKEN)
        req.add_header('Accept', 'application/vnd.github+json')
        req.add_header('X-GitHub-Api-Version', '2022-11-28')
        if data:
            req.add_header('Content-Type', 'application/json')
        try:
            with urllib.request.urlopen(req, data=data, timeout=300) as r:
                try:
                    RATE['remaining'] = int(r.headers.get('X-RateLimit-Remaining', RATE['remaining']))
                    RATE['reset'] = int(r.headers.get('X-RateLimit-Reset', RATE['reset']))
                except (TypeError, ValueError):
                    pass
                return json.loads(r.read() or b'{}')
        except urllib.error.HTTPError as e:
            detail = e.read().decode('utf-8', 'replace')[:500]
            if e.code == 403 and 'rate limit' in detail.lower():
                try:
                    rem = int(e.headers.get('X-RateLimit-Remaining', '99999'))
                except (TypeError, ValueError):
                    rem = 99999
                if rem > 0:
                    print(f'Secondary/flapping rate limit (remaining={rem}) — sleeping 60s', flush=True)
                    time.sleep(60)
                    continue
                wait = max(0, RATE['reset'] - int(time.time())) + 10
                print(f'RATE LIMITED — sleeping {wait}s until reset', flush=True)
                time.sleep(wait)
                continue
            if e.code in (500, 502, 503, 504) and attempt < 4:
                last_err = e
                time.sleep(backoff[attempt])
                continue
            raise SystemExit(f'API {method} {path} -> HTTP {e.code}: {detail}')
        except (urllib.error.URLError, TimeoutError, ConnectionError) as e:
            if attempt < 4:
                last_err = e
                time.sleep(backoff[attempt])
                continue
            raise SystemExit(f'API {method} {path} -> network error: {e}')
    raise SystemExit(f'API {method} {path} failed after retries: {last_err}')


def get_blob_bytes(path, ref):
    backoff = (5, 15, 30, 60)
    for attempt in range(5):
        req = urllib.request.Request(API + f'/repos/{REPO}/contents/{path}?ref={ref}', method='GET')
        req.add_header('Authorization', 'Bearer ' + TOKEN)
        req.add_header('Accept', 'application/vnd.github.raw')
        req.add_header('X-GitHub-Api-Version', '2022-11-28')
        try:
            with urllib.request.urlopen(req, timeout=300) as r:
                return r.read()
        except urllib.error.HTTPError as e:
            detail = e.read().decode('utf-8', 'replace')[:300]
            if e.code in (403, 500, 502, 503, 504) and attempt < 4:
                time.sleep(backoff[attempt])
                continue
            raise SystemExit(f'GET contents {path} -> HTTP {e.code}: {detail}')
        except (urllib.error.URLError, TimeoutError, ConnectionError) as e:
            if attempt < 4:
                time.sleep(backoff[attempt])
                continue
            raise SystemExit(f'GET contents {path} -> network error: {e}')
    raise SystemExit(f'GET contents {path} failed after retries')


def update_manifest_entry(manifest_raw, mod_sha256, mod_lines):
    """Update the BANNON_AUDIO_2K26 entry in place (lines + sha256 only)."""
    text = manifest_raw.decode('utf-8')
    marker = '"name": "BANNON_AUDIO_2K26"'
    start = text.find(marker)
    assert start > 0, 'BANNON_AUDIO_2K26 entry not found in manifest'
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
    ap = argparse.ArgumentParser()
    ap.add_argument('--version', required=True)
    ap.add_argument('--branch', required=True)
    ap.add_argument('--repo-files', required=True)
    ap.add_argument('--manifest', required=True)
    ap.add_argument('--commit-msg', required=True)
    ap.add_argument('--pr-title', required=True)
    ap.add_argument('--pr-body', required=True)
    ap.add_argument('--dry-run', action='store_true')
    args = ap.parse_args()
    version = args.version
    branch = args.branch
    rf = os.path.join(ROOT, args.repo_files)

    if not TOKEN:
        raise SystemExit('GH_TOKEN not set (source ~/workspace/mpersona-scaffold/.env)')
    module_new = open(os.path.join(rf, 'src/modules/BANNON_AUDIO_2K26.js'), 'rb').read()
    mod_sha256 = hashlib.sha256(module_new).hexdigest()
    mod_lines = module_new.count(b'\n')
    print(f'module {version}: {len(module_new)} B, {mod_lines} lines, sha256 {mod_sha256[:16]}...')

    head = api('GET', f'/repos/{REPO}/git/ref/heads/{BASE_BRANCH}')
    head_sha = head['object']['sha']
    print(f'head {BASE_BRANCH} = {head_sha}')
    head_commit = api('GET', f'/repos/{REPO}/git/commits/{head_sha}')
    base_tree = head_commit['tree']['sha']

    dist = get_blob_bytes('BANNON_v150.html', BASE_BRANCH)
    manifest_raw = get_blob_bytes('src/modules/manifest.json', BASE_BRANCH)
    module_prev = get_blob_bytes('src/modules/BANNON_AUDIO_2K26.js', BASE_BRANCH)
    clips_prev = json.loads(get_blob_bytes('assets/audio/2k26/clips-manifest.json', BASE_BRANCH))
    print(f'fresh dist: {len(dist)} B; fresh manifest: {len(manifest_raw)} B; '
          f'prev module: {len(module_prev)} B; prev clips manifest: {len(clips_prev)} rows')

    tmp = os.path.join(ROOT, '.land-tmp')
    os.makedirs(tmp, exist_ok=True)
    dist_in = os.path.join(tmp, 'dist-in.html')
    prev_file = os.path.join(tmp, 'module-prev.js')
    dist_out = os.path.join(tmp, 'dist-out.html')
    open(dist_in, 'wb').write(dist)
    open(prev_file, 'wb').write(module_prev)
    r = subprocess.run([sys.executable, os.path.join(ROOT, 'splice2.py'), dist_in, prev_file,
                        os.path.join(rf, 'src/modules/BANNON_AUDIO_2K26.js'),
                        dist_out], capture_output=True, text=True)
    print(r.stdout.strip())
    if r.returncode != 0:
        raise SystemExit(f'splice2 FAILED (head moved?): {r.stderr[-800:]}')
    new_dist = open(dist_out, 'rb').read()

    new_manifest = update_manifest_entry(manifest_raw, mod_sha256, mod_lines)
    print(f'manifest: BANNON_AUDIO_2K26 entry updated in place '
          f'(lines={mod_lines}, sha256={mod_sha256[:12]}...)')

    clip_dir = os.path.join(rf, 'assets/audio/2k26')
    clip_files = sorted(f for f in os.listdir(clip_dir) if f.endswith('.ogg'))
    assert clip_files, f'no new clips in {clip_dir}/'
    clips_new = json.load(open(os.path.join(clip_dir, args.manifest)))
    prev_ids = {m['clip'] for m in clips_prev}
    assert not (prev_ids & {m['clip'] for m in clips_new}), 'new clip id collides with prev'
    merged = clips_prev + clips_new
    merged_bytes = json.dumps(merged, indent=1).encode('utf-8')
    print(f'clips: {len(clip_files)} new .ogg; manifest {len(clips_prev)} -> {len(merged)} rows')

    files = {
        'src/modules/BANNON_AUDIO_2K26.js': module_new,
        'src/modules/manifest.json': new_manifest,
        'BANNON_v150.html': new_dist,
        'assets/audio/2k26/clips-manifest.json': merged_bytes,
    }
    for f in clip_files:
        files[f'assets/audio/2k26/{f}'] = open(os.path.join(clip_dir, f), 'rb').read()
    total = sum(len(v) for v in files.values())
    print(f'payload: {len(files)} files, {total / 1e6:.2f} MB total')
    if args.dry_run:
        print('DRY RUN — stopping before any API write')
        return 0

    # PUSH-TIME head re-check: abort if the base moved while we worked
    head2 = api('GET', f'/repos/{REPO}/git/ref/heads/{BASE_BRANCH}')
    if head2['object']['sha'] != head_sha:
        raise SystemExit(f'base moved during landing ({head_sha[:8]} -> '
                         f'{head2["object"]["sha"][:8]}) — re-run to rebuild on the new head')
    print(f'base head verified unchanged at push time: {head_sha[:8]}')

    try:
        api('POST', f'/repos/{REPO}/git/refs',
            {'ref': f'refs/heads/{branch}', 'sha': head_sha})
        print(f'branch {branch} created at {head_sha[:8]}')
    except SystemExit as e:
        if 'Reference already exists' in str(e):
            cur = api('GET', f'/repos/{REPO}/git/ref/heads/{branch}')
            if cur['object']['sha'] != head_sha:
                raise SystemExit(f'branch {branch} exists at a different commit — delete it first')
            print(f'branch {branch} already exists at head — reusing')
        else:
            raise

    tree_entries = []
    dist_sha = None
    for path, content in files.items():
        blob = api('POST', f'/repos/{REPO}/git/blobs',
                   {'content': base64.b64encode(content).decode(), 'encoding': 'base64'})
        tree_entries.append({'path': path, 'mode': '100644', 'type': 'blob', 'sha': blob['sha']})
        if path == 'BANNON_v150.html':
            dist_sha = blob['sha']
        print(f'  blob {path}: {len(content)} B -> {blob["sha"][:8]}')

    tree = api('POST', f'/repos/{REPO}/git/trees',
               {'base_tree': base_tree, 'tree': tree_entries})
    print(f'tree {tree["sha"][:8]}')

    commit = api('POST', f'/repos/{REPO}/git/commits', {
        'message': args.commit_msg, 'tree': tree['sha'], 'parents': [head_sha]})
    print(f'commit {commit["sha"]}')
    api('PATCH', f'/repos/{REPO}/git/refs/heads/{branch}', {'sha': commit['sha'], 'force': False})
    print(f'branch {branch} -> {commit["sha"][:8]}')

    pr = api('POST', f'/repos/{REPO}/pulls', {
        'title': args.pr_title, 'head': branch, 'base': BASE_BRANCH, 'body': args.pr_body})
    print(f'PR #{pr["number"]}: {pr["html_url"]}')

    pr_head = api('GET', f'/repos/{REPO}/git/ref/heads/{branch}')
    assert pr_head['object']['sha'] == commit['sha'], 'branch ref mismatch after push'
    dist_blob = api('GET', f'/repos/{REPO}/git/blobs/{dist_sha}')
    assert dist_blob['sha'] == dist_sha
    print('verified: branch ref == commit; dist blob present on origin')
    print(f'\nNext: merge_pr.py {pr["number"]} {branch}')
    return 0


if __name__ == '__main__':
    sys.exit(main())
