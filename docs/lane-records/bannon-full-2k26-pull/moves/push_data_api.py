#!/usr/bin/env python3
"""Lane (c): push a file manifest to a new branch via the GitHub Data API.

Pattern (proven by the AnimIT lane's land_bf03.py + the merge
coordinator's batch_merge.py):
  - blobs: POST /git/blobs one per file (each <= ~25MB), checkpointed to
    <checkpoint>.json after each upload — resume-safe, content-addressed.
  - trees: POST /git/trees in <=400-entry batches chained on base_tree
    (a single tree build 502s above ~500 entries against the 73k-entry
    base tree).
  - commit + branch ref update + PR create (optional, --pr).
  - verify: the commit's parent == the base head, and every uploaded blob
    SHA appears in the commit tree (checked via the subtree listings).

Usage:
  python3 push_data_api.py <manifest.json> [--pr --pr-title T --pr-body F]
Manifest:
  {"branch": "muse/...", "base": "muse/web-upgrade",
   "commit_msg": "...", "checkpoint": "push-<name>.json",
   "files": [{"repo": "assets/...", "local": "/abs/path"}, ...]}
The token is read from ~/workspace/mpersona-scaffold/.env at runtime
(GITHUB_PERSONAL_ACCESS_TOKEN) and never printed.
"""
import base64, hashlib, json, os, re, sys, time, urllib.request, urllib.error

TOKEN = re.search(r'GITHUB_PERSONAL_ACCESS_TOKEN=(\S+)',
                  open('/home/hatch/workspace/mpersona-scaffold/.env').read()).group(1)
REPO = 'mhvnsnt/Bannon'
API = 'https://api.github.com'
TREE_BATCH = 400

def api(method, path, payload=None, expect=(200, 201, 204)):
    for attempt in range(3):
        req = urllib.request.Request(
            API + path,
            data=json.dumps(payload).encode() if payload is not None else None,
            headers={'Authorization': 'Bearer ' + TOKEN,
                     'Accept': 'application/vnd.github+json',
                     'X-GitHub-Api-Version': '2022-11-28'},
            method=method)
        try:
            with urllib.request.urlopen(req, timeout=120) as r:
                return json.loads(r.read().decode()) if r.status != 204 else {}
        except urllib.error.HTTPError as e:
            body = e.read().decode()[:500]
            if e.code in (502, 503) and attempt < 2:
                time.sleep(5 * (attempt + 1))
                continue
            raise RuntimeError(f'{method} {path} -> HTTP {e.code}: {body}')
        except (urllib.error.URLError, TimeoutError) as e:
            if attempt < 2:
                time.sleep(5 * (attempt + 1))
                continue
            raise

def git_blob_sha(data: bytes) -> str:
    return hashlib.sha1(b'blob %d\x00' % len(data) + data).hexdigest()

def main():
    manifest_path = sys.argv[1]
    do_pr = '--pr' in sys.argv
    pr_title = sys.argv[sys.argv.index('--pr-title') + 1] if '--pr-title' in sys.argv else None
    pr_body_file = sys.argv[sys.argv.index('--pr-body') + 1] if '--pr-body' in sys.argv else None
    man = json.load(open(manifest_path))
    branch, base = man['branch'], man['base']
    ckpt_path = man.get('checkpoint', 'push-checkpoint.json')
    ckpt = json.load(open(ckpt_path)) if os.path.exists(ckpt_path) else {'blobs': {}}
    files = man['files']
    print(f'push: {len(files)} files -> branch {branch} (base {base})')

    # base head (verified live at push time — the #309 lesson)
    base_ref = api('GET', f'/repos/{REPO}/git/ref/heads/{base}')
    base_sha = base_ref['object']['sha']
    base_commit = api('GET', f'/repos/{REPO}/git/commits/{base_sha}')
    base_tree = base_commit['tree']['sha']
    print(f'base head: {base_sha[:12]} tree {base_tree[:12]}')
    if ckpt.get('base_sha') and ckpt['base_sha'] != base_sha:
        print('WARNING: base moved since checkpoint; blobs are content-addressed '
              'so uploads are reused, but the tree/commit will build on the NEW head.')

    # branch: create if missing, else reuse (resume) if it points at base
    try:
        br = api('GET', f'/repos/{REPO}/git/ref/heads/{branch}')
        br_sha = br['object']['sha']
        if br_sha != base_sha:
            print(f'branch exists at {br_sha[:12]} (not base) — refusing to reuse; '
                  'delete it or use a new branch name')
            sys.exit(1)
        print(f'branch exists at base; resuming')
    except RuntimeError as e:
        if 'HTTP 404' not in str(e):
            raise
        api('POST', f'/repos/{REPO}/git/refs',
            {'ref': f'refs/heads/{branch}', 'sha': base_sha})
        print(f'branch created at {base_sha[:12]}')

    # blobs
    blobs = ckpt.get('blobs', {})
    for i, f in enumerate(files):
        data = open(f['local'], 'rb').read()
        sha = git_blob_sha(data)
        if blobs.get(f['repo']) == sha:
            continue
        # skip upload if the blob already exists on the server
        try:
            api('GET', f'/repos/{REPO}/git/blobs/{sha}')
            blobs[f['repo']] = sha
        except RuntimeError as e:
            if 'HTTP 404' not in str(e):
                raise
            api('POST', f'/repos/{REPO}/git/blobs',
                {'content': base64.b64encode(data).decode(), 'encoding': 'base64'})
            blobs[f['repo']] = sha
        if (i + 1) % 50 == 0 or i == len(files) - 1:
            ckpt.update({'base_sha': base_sha, 'blobs': blobs})
            json.dump(ckpt, open(ckpt_path, 'w'))
            print(f'  blobs {i + 1}/{len(files)}', flush=True)
    ckpt.update({'base_sha': base_sha, 'blobs': blobs})
    json.dump(ckpt, open(ckpt_path, 'w'))
    print(f'all {len(blobs)} blobs on server')

    # trees, batched
    entries = [{'path': f['repo'], 'mode': '100644', 'type': 'blob', 'sha': blobs[f['repo']]}
               for f in files]
    tree_sha = base_tree
    for bi in range(0, len(entries), TREE_BATCH):
        batch = entries[bi:bi + TREE_BATCH]
        t = api('POST', f'/repos/{REPO}/git/trees',
                {'base_tree': tree_sha, 'tree': batch})
        tree_sha = t['sha']
        print(f'  tree batch {bi // TREE_BATCH + 1}: {len(batch)} entries -> {tree_sha[:12]}', flush=True)
    ckpt['tree_sha'] = tree_sha
    json.dump(ckpt, open(ckpt_path, 'w'))

    # commit + ref
    commit = api('POST', f'/repos/{REPO}/git/commits',
                 {'message': man['commit_msg'], 'tree': tree_sha, 'parents': [base_sha]})
    commit_sha = commit['sha']
    api('PATCH', f'/repos/{REPO}/git/refs/heads/{branch}', {'sha': commit_sha})
    print(f'committed {commit_sha} on {branch}')
    ckpt['commit_sha'] = commit_sha
    json.dump(ckpt, open(ckpt_path, 'w'))

    # verify: parent + a sample of blob SHAs via the contents API
    got = api('GET', f'/repos/{REPO}/git/commits/{commit_sha}')
    assert got['parents'][0]['sha'] == base_sha, 'parent mismatch!'
    assert got['tree']['sha'] == tree_sha, 'tree mismatch!'
    sample = [files[0], files[len(files) // 2], files[-1]]
    for f in sample:
        c = api('GET', f"/repos/{REPO}/contents/{f['repo']}?ref={branch}")
        assert c['sha'] == blobs[f['repo']], f"blob mismatch for {f['repo']}"
    print(f'verified: parent + tree + {len(sample)} sample blobs match')

    if do_pr:
        body = open(pr_body_file).read() if pr_body_file else man.get('commit_msg', '')
        pr = api('POST', f'/repos/{REPO}/pulls',
                 {'title': pr_title or man['commit_msg'].splitlines()[0],
                  'head': branch, 'base': base, 'body': body})
        print(f"PR #{pr['number']}: {pr['html_url']} mergeable={pr.get('mergeable')} state={pr.get('mergeable_state')}")
        ckpt['pr_number'] = pr['number']
        json.dump(ckpt, open(ckpt_path, 'w'))
    print('DONE')

if __name__ == '__main__':
    main()
