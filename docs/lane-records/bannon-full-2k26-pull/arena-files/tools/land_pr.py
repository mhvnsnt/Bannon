#!/usr/bin/env python3
"""Generic Data-API lander for lane (f) data-code PRs.

Usage: land_pr.py <branch> <message-file> <file...> <landing-json-out>

Files are repo paths relative to the stage/ dir (stage/<path> must exist).
Pattern copied from the proven jtable-run/land.py (PR #224 era):
blobs via POST /git/blobs (SHA verified locally), trees built bottom-up,
commit, branch ref, verify via contents API.

The base head is fetched LIVE and printed; the caller must have verified it
is the expected head (the #309 lesson: re-check base file SHAs at push time).
"""
import base64, hashlib, json, os, sys, urllib.request

REPO = 'mhvnsnt/Bannon'
BASE_BRANCH = 'muse/web-upgrade'
WORKDIR = os.path.expanduser('~/workspace/bannon-full-2k26-pull/arena-files')
STAGE = os.path.join(WORKDIR, 'stage')

def get_token():
    for line in open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')):
        if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
            return line.split('=', 1)[1].strip().strip('"').strip("'")
    raise SystemExit('PAT not found in .env')

TOKEN = get_token()
API = 'https://api.github.com/repos/' + REPO

def api(method, path, payload=None, expect=(200, 201)):
    url = API + path
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method, headers={
        'Authorization': 'Bearer ' + TOKEN,
        'Accept': 'application/vnd.github+json',
        'Content-Type': 'application/json',
    })
    try:
        with urllib.request.urlopen(req) as r:
            return r.status, json.loads(r.read() or b'{}')
    except urllib.error.HTTPError as e:
        body = e.read().decode(errors='replace')
        print(f'HTTP {e.code} on {method} {path}: {body[:500]}')
        if e.code in expect:
            return e.code, json.loads(body or '{}')
        raise SystemExit(f'API call failed: {method} {path} -> {e.code}')

def blob_sha(content: bytes) -> str:
    return hashlib.sha1(b'blob %d\0' % len(content) + content).hexdigest()

def main():
    branch, msg_file, out_json = sys.argv[1], sys.argv[2], sys.argv[-1]
    files = sys.argv[3:-1]
    message = open(msg_file).read()
    # 1. Base head (live).
    _, br = api('GET', f'/branches/{BASE_BRANCH}')
    head = br['commit']['sha']
    print('base head now:', head)
    # 2. Branch must not already exist.
    try:
        _, ref = api('GET', f'/git/ref/heads/{branch}', expect=(200, 404))
    except SystemExit:
        ref = None
    if ref and ref.get('object'):
        raise SystemExit(f'branch {branch} already exists at '
                         f"{ref['object']['sha']} — refusing to overwrite")
    print(f'branch {branch} does not exist yet — good')
    # 3. Base tree SHAs for every directory we touch (walk down from root).
    _, commit = api('GET', f'/git/commits/{head}')
    root_sha = commit['tree']['sha']
    dirs = set()
    for f in files:
        d = os.path.dirname(f)
        while True:
            dirs.add(d)
            if not d:
                break
            d = os.path.dirname(d)
    base_shas = {'': root_sha}
    tree_cache = {}
    def get_tree(sha):
        if sha not in tree_cache:
            _, t = api('GET', f'/git/trees/{sha}')
            tree_cache[sha] = {e['path']: e for e in t['tree']}
        return tree_cache[sha]
    for d in sorted(dirs, key=lambda x: x.count('/')):
        if d == '':
            continue
        parent, name = os.path.dirname(d), os.path.basename(d)
        parent_sha = base_shas.get(parent)
        if parent_sha is None:
            base_shas[d] = None
            continue
        entries = get_tree(parent_sha)
        e = entries.get(name)
        base_shas[d] = e['sha'] if e and e['type'] == 'tree' else None
    print('base dirs:', {d: (s[:8] if s else None) for d, s in base_shas.items()})
    # 4. Blobs.
    blob = {}
    for rel in files:
        content = open(os.path.join(STAGE, rel), 'rb').read()
        want = blob_sha(content)
        _, res = api('POST', '/git/blobs', {
            'content': base64.b64encode(content).decode(), 'encoding': 'base64'})
        got = res['sha']
        ok = 'OK' if got == want else 'MISMATCH'
        print(f'blob {rel} ({len(content)} B): {got[:12]} local {want[:12]} {ok}')
        assert got == want, f'blob SHA mismatch for {rel}'
        blob[rel] = got
    # 5. Trees bottom-up.
    def make_tree(entries, base=None):
        payload = {'tree': entries}
        if base:
            payload['base_tree'] = base
        _, res = api('POST', '/git/trees', payload)
        return res['sha']
    def bent(path, sha):
        return {'path': path, 'mode': '100644', 'type': 'blob', 'sha': sha}
    def tent(path, sha):
        return {'path': path, 'mode': '040000', 'type': 'tree', 'sha': sha}
    files_by_dir = {}
    for rel in files:
        files_by_dir.setdefault(os.path.dirname(rel), []).append(rel)
    new_shas = {}
    # Deepest first, root ('') LAST — '' has no files of its own and an
    # empty entries list 422s ("Invalid tree info") if it runs early.
    def depth_key(d):
        return -len(d.split('/')) if d else 0
    for d in sorted(dirs, key=depth_key):
        entries = [bent(os.path.basename(f), blob[f]) for f in files_by_dir.get(d, [])]
        for sub in sorted(dirs):
            if os.path.dirname(sub) == d and sub in new_shas:
                entries.append(tent(os.path.basename(sub), new_shas[sub]))
        new_shas[d] = make_tree(entries, base=base_shas.get(d))
        print(f'tree {d or "/"}: {new_shas[d][:12]}')
    root_new = new_shas['']
    # 6. Commit.
    _, cm = api('POST', '/git/commits', {
        'message': message, 'tree': root_new, 'parents': [head]})
    commit_sha = cm['sha']
    print('commit:', commit_sha)
    # 7. Branch ref.
    _, rf = api('POST', '/git/refs', {
        'ref': f'refs/heads/{branch}', 'sha': commit_sha})
    print('branch created:', rf['ref'], '->', rf['object']['sha'])
    # 8. Verify landed files via contents API.
    for rel in files:
        _, c = api('GET', f'/contents/{rel}?ref={branch}')
        assert c['sha'] == blob[rel], f"landed SHA mismatch for {rel}"
        print(f'verified on origin: {rel} sha {c["sha"][:12]} size {c["size"]}')
    json.dump({'branch': branch, 'base_head': head, 'commit': commit_sha,
               'blobs': blob}, open(out_json, 'w'), indent=1)
    print('LANDING COMPLETE — commit', commit_sha)
    return commit_sha

if __name__ == '__main__':
    main()
