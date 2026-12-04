#!/usr/bin/env python3
"""Lane (d3) PR merger: check mergeable, merge, verify on origin, delete branch.

Usage: GH_TOKEN=... python3 merge_pr.py <pr_number> <branch> [--verify-files f1 f2 ...]
Verifies after merge: base head == merge sha; the new clips + module blob
SHAs on the merged base match what the PR pushed (via the PR head tree).
Then deletes the branch.
"""
import json
import os
import sys
import time
import urllib.error
import urllib.request

REPO = 'mhvnsnt/Bannon'
BASE_BRANCH = 'muse/web-upgrade'
API = 'https://api.github.com'
TOKEN = os.environ.get('GH_TOKEN') or os.environ.get('GITHUB_PERSONAL_ACCESS_TOKEN')


def api(method, path, body=None):
    data = json.dumps(body).encode() if body is not None else None
    for attempt in range(5):
        req = urllib.request.Request(API + path, method=method)
        req.add_header('Authorization', 'Bearer ' + TOKEN)
        req.add_header('Accept', 'application/vnd.github+json')
        req.add_header('X-GitHub-Api-Version', '2022-11-28')
        if data:
            req.add_header('Content-Type', 'application/json')
        try:
            with urllib.request.urlopen(req, data=data, timeout=300) as r:
                return json.loads(r.read() or b'{}')
        except urllib.error.HTTPError as e:
            detail = e.read().decode('utf-8', 'replace')[:500]
            if e.code in (500, 502, 503, 504) and attempt < 4:
                time.sleep((5, 15, 30, 60)[attempt])
                continue
            raise SystemExit(f'API {method} {path} -> HTTP {e.code}: {detail}')
        except (urllib.error.URLError, TimeoutError, ConnectionError) as e:
            if attempt < 4:
                time.sleep((5, 15, 30, 60)[attempt])
                continue
            raise SystemExit(f'API {method} {path} -> network error: {e}')
    raise SystemExit(f'API {method} {path} failed after retries')


def main():
    pr_num = int(sys.argv[1])
    branch = sys.argv[2]
    verify_files = sys.argv[3:] if len(sys.argv) > 3 else []
    if not TOKEN:
        raise SystemExit('GH_TOKEN not set (source ~/workspace/mpersona-scaffold/.env)')

    # poll mergeable (GitHub computes it async; null means "not ready yet")
    pr = None
    for _ in range(12):
        pr = api('GET', f'/repos/{REPO}/pulls/{pr_num}')
        if pr.get('mergeable') is not None:
            break
        time.sleep(10)
    print(f'PR #{pr_num}: state={pr["state"]} mergeable={pr.get("mergeable")} '
          f'mergeable_state={pr.get("mergeable_state")} head={pr["head"]["sha"][:8]}')
    if pr['state'] != 'open':
        raise SystemExit(f'PR #{pr_num} is not open (state={pr["state"]})')
    if not pr.get('mergeable'):
        raise SystemExit(f'PR #{pr_num} not mergeable ({pr.get("mergeable_state")}) — resolve conflicts first')
    pr_head_sha = pr['head']['sha']

    merged = api('PUT', f'/repos/{REPO}/pulls/{pr_num}/merge', {'merge_method': 'merge'})
    if not merged.get('merged'):
        raise SystemExit(f'merge failed: {merged}')
    merge_sha = merged['sha']
    print(f'MERGED: {merge_sha}')

    # verify on origin: base head == merge sha (re-check once after a short
    # delay — the ref can lag ~15-25s per coordinator lessons)
    for _ in range(6):
        head = api('GET', f'/repos/{REPO}/git/ref/heads/{BASE_BRANCH}')
        if head['object']['sha'] == merge_sha:
            break
        time.sleep(10)
    assert head['object']['sha'] == merge_sha, \
        f'base head {head["object"]["sha"][:8]} != merge sha {merge_sha[:8]}'
    print(f'verified: {BASE_BRANCH} head == merge sha {merge_sha[:8]}')

    # verify the merged tree carries the PR's blobs for the given files
    if verify_files:
        tree = api('GET', f'/repos/{REPO}/git/trees/{merge_sha}?recursive=1')
        by_path = {e['path']: e['sha'] for e in tree.get('tree', [])}
        pr_tree = api('GET', f'/repos/{REPO}/git/trees/{pr_head_sha}?recursive=1')
        pr_by_path = {e['path']: e['sha'] for e in pr_tree.get('tree', [])}
        for f in verify_files:
            assert f in by_path, f'{f} missing from merged tree'
            assert by_path[f] == pr_by_path.get(f), f'{f} blob differs after merge'
            print(f'  verified blob {f}: {by_path[f][:8]}')

    api('DELETE', f'/repos/{REPO}/git/refs/heads/{branch}')
    print(f'branch {branch} deleted')
    print(f'\nPR #{pr_num} MERGED as {merge_sha}')
    return 0


if __name__ == '__main__':
    sys.exit(main())
