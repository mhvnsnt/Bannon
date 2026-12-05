#!/usr/bin/env python3
"""Lane i4i — fetch files from a pinned ref via contents+blobs API, blob-SHA verified.
Usage: python3 fetch_i4i.py <ref> <manifest.json>
Manifest: {"ref": "...", "files": {"repo/path": "local/path", ...}}
Skips files already on disk with matching size+sha (recorded in manifest progress file).
Progress: <manifest>.progress.json — resume-safe across daemon restarts.
"""
import base64
import hashlib
import json
import os
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gh import api


def blob_sha(data: bytes) -> str:
    return hashlib.sha1(b'blob ' + str(len(data)).encode() + b'\0' + data).hexdigest()


def api_retry(method, path, tries=4):
    """api() with retries on transient network errors (RemoteDisconnected etc.)."""
    last = None
    for attempt in range(tries):
        try:
            return api(method, path)
        except Exception as e:  # noqa: BLE001 - transient network errors
            last = e
            time.sleep(2 * (attempt + 1))
    raise last


def fetch_one(ref, repo_path, local, expect_sha=None):
    if expect_sha:
        # Skip if local file already matches expected blob sha.
        if os.path.exists(local):
            with open(local, 'rb') as f:
                data = f.read()
            if blob_sha(data) == expect_sha:
                return {'status': 'cached', 'sha': expect_sha, 'size': len(data)}
    info, st = api_retry('GET', f'contents/{repo_path}?ref={ref}')
    if st != 200:
        return {'status': 'error', 'http': st, 'body': str(info)[:300]}
    sha = info['sha']
    if os.path.exists(local):
        with open(local, 'rb') as f:
            data = f.read()
        if blob_sha(data) == sha:
            return {'status': 'cached', 'sha': sha, 'size': len(data)}
    blob, st = api_retry('GET', f'git/blobs/{sha}')
    if st != 200:
        return {'status': 'error', 'http': st, 'body': str(blob)[:300]}
    data = base64.b64decode(blob['content'])
    got = blob_sha(data)
    if got != sha:
        return {'status': 'error', 'body': f'blob mismatch {got} != {sha}'}
    os.makedirs(os.path.dirname(local) or '.', exist_ok=True)
    with open(local, 'wb') as f:
        f.write(data)
    return {'status': 'ok', 'sha': sha, 'size': len(data)}


def main():
    ref = sys.argv[1]
    manifest_path = sys.argv[2]
    with open(manifest_path) as f:
        manifest = json.load(f)
    progress_path = manifest_path + '.progress.json'
    progress = {}
    if os.path.exists(progress_path):
        with open(progress_path) as f:
            progress = json.load(f)
    files = manifest['files']
    total = len(files)
    done = sum(1 for v in progress.values() if v.get('status') in ('ok', 'cached'))
    print(f'REF {ref} — {total} files, {done} already done')
    for i, (repo_path, local) in enumerate(files.items()):
        prev = progress.get(repo_path)
        if prev and prev.get('status') in ('ok', 'cached'):
            continue
        try:
            res = fetch_one(ref, repo_path, local,
                            expect_sha=prev.get('sha') if prev else None)
        except Exception as e:  # noqa: BLE001 - record + continue, never kill the run
            res = {'status': 'error', 'body': f'{type(e).__name__}: {e}'[:300]}
        progress[repo_path] = res
        with open(progress_path, 'w') as f:
            json.dump(progress, f, indent=2)
        print(f'[{i+1}/{total}] {repo_path} -> {res.get("status")} '
              f'{res.get("size", "")} {res.get("sha", "")[:12]} '
              f'{res.get("body", "")[:120]}', flush=True)
        time.sleep(0.15)  # gentle on the shared PAT rate limit
    ok = sum(1 for v in progress.values() if v.get('status') in ('ok', 'cached'))
    bad = {k: v for k, v in progress.items() if v.get('status') == 'error'}
    print(f'DONE: {ok}/{total} ok, {len(bad)} errors')
    if bad:
        print(json.dumps(bad, indent=2)[:3000])


if __name__ == '__main__':
    main()
