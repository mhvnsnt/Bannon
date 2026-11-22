#!/usr/bin/env python3
"""push_pr.py — assemble the Toxin PR via the GitHub Data API.

One blob per file -> one tree (based on the base branch's tree) -> one
commit -> branch ref -> PR. Then VERIFIES every file on origin by
re-fetching the branch tree and comparing blob SHAs + sizes.

Usage:
  python3 push_pr.py --manifest MANIFEST.json --branch BRANCH
                     --base muse/web-upgrade --title TITLE --body BODY.md
                     [--dry-run]

Manifest: JSON list of {"local": "<path>", "repo": "<path in repo>"}.
Local paths are relative to the workdir (~/workspace/bannon-toxin-perfected)
unless absolute. Repo paths are relative to the repo root.

The PAT comes from ~/workspace/mpersona-scaffold/.env (same as gh_api.py)
and is never printed. Blobs are created one per API call — a ~4.3 MB GLB
becomes ~5.7 MB of base64, well under the blob API's 100 MB limit.
(The ~3.5 MB snapshot-push limit applies to the snapshot-sync transport,
not the Data API blob endpoint — wave 3a pushed the same GLBs this way.)

Safety: branch + PR only, never a merge; never force-pushes (creates the
ref fresh — fails if the branch already exists, so re-runs need a new
branch name or a manual delete).
"""
import argparse
import base64
import hashlib
import json
import os
import sys
import urllib.request

WORK = os.path.expanduser('~/workspace/bannon-toxin-perfected')
REPO = 'mhvnsnt/Bannon'


def token():
    for line in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')):
        line = line.strip()
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            return line.split('=', 1)[1].strip().strip('"').strip("'")
    raise SystemExit('PAT not found in .env')


TOK = None


def api(path, method='GET', data=None):
    req = urllib.request.Request(
        'https://api.github.com' + path,
        method=method,
        data=json.dumps(data).encode() if data is not None else None,
        headers={'Authorization': 'Bearer ' + TOK,
                 'Accept': 'application/vnd.github+json',
                 'User-Agent': 'bannon-toxin-perfected'})
    with urllib.request.urlopen(req, timeout=300) as r:
        return json.load(r)


def git_blob_sha(content_bytes):
    h = hashlib.sha1()
    h.update(b'blob %d\x00' % len(content_bytes))
    h.update(content_bytes)
    return h.hexdigest()


def main():
    global TOK
    TOK = token()
    ap = argparse.ArgumentParser()
    ap.add_argument('--manifest', required=True)
    ap.add_argument('--branch', required=True)
    ap.add_argument('--base', default='muse/web-upgrade')
    ap.add_argument('--title', required=True)
    ap.add_argument('--body', required=True)
    ap.add_argument('--dry-run', action='store_true')
    args = ap.parse_args()

    manifest = json.load(open(args.manifest))
    body_text = open(args.body).read()
    print(f'{len(manifest)} files -> branch {args.branch} (base {args.base})')

    # 1. base head + tree
    base = api(f'/repos/{REPO}/branches/{args.base}')
    base_sha = base['commit']['sha']
    base_tree = base['commit']['commit']['tree']['sha']
    print(f'base head {base_sha[:12]} tree {base_tree[:12]}')

    # 2. blobs
    entries = []
    for item in manifest:
        local = item['local']
        if not os.path.isabs(local):
            local = os.path.join(WORK, local)
        content = open(local, 'rb').read()
        expect = git_blob_sha(content)
        size = len(content)
        if args.dry_run:
            print(f'  [dry] {item["repo"]} {size}B sha={expect[:12]}')
            entries.append({'path': item['repo'], 'mode': '100644',
                            'type': 'blob', 'sha': expect, 'size': size})
            continue
        blob = api(f'/repos/{REPO}/git/blobs', 'POST', {
            'content': base64.b64encode(content).decode(), 'encoding': 'base64'})
        if blob['sha'] != expect:
            print(f'  MISMATCH {item["repo"]}: api {blob["sha"][:12]} '
                  f'!= local {expect[:12]} — aborting')
            sys.exit(1)
        print(f'  blob {item["repo"]} {size}B sha={expect[:12]}')
        entries.append({'path': item['repo'], 'mode': '100644',
                        'type': 'blob', 'sha': expect, 'size': size})
    if args.dry_run:
        print('dry run OK — no changes made')
        return

    # 3. tree
    tree = api(f'/repos/{REPO}/git/trees', 'POST',
               {'base_tree': base_tree, 'tree': entries})
    print(f'tree {tree["sha"][:12]}')

    # 4. commit
    commit = api(f'/repos/{REPO}/git/commits', 'POST', {
        'message': args.title + '\n\n' + body_text.split('\n\n')[0],
        'tree': tree['sha'], 'parents': [base_sha]})
    print(f'commit {commit["sha"][:12]}')

    # 5. branch ref
    ref = api(f'/repos/{REPO}/git/refs', 'POST',
              {'ref': f'refs/heads/{args.branch}', 'sha': commit['sha']})
    print(f'branch {args.branch} -> {commit["sha"][:12]}')

    # 6. PR
    pr = api(f'/repos/{REPO}/pulls', 'POST', {
        'title': args.title, 'head': args.branch, 'base': args.base,
        'body': body_text})
    print(f'PR #{pr["number"]}: {pr["html_url"]}')

    # 7. verify every file on origin
    got = api(f'/repos/{REPO}/git/trees/{args.branch}?recursive=1')
    by_path = {t['path']: t for t in got['tree']}
    bad = 0
    for e in entries:
        t = by_path.get(e['path'])
        if not t or t['sha'] != e['sha'] or t['size'] != e['size']:
            print(f'  VERIFY FAIL {e["path"]}: '
                  f'{"missing" if not t else t["sha"][:12] + " " + str(t["size"])}')
            bad += 1
    if bad:
        print(f'VERIFY: {bad} failures — check the PR before reporting it')
        sys.exit(1)
    print(f'VERIFY: all {len(entries)} files match on origin')


if __name__ == '__main__':
    main()
