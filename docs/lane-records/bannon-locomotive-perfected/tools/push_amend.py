#!/usr/bin/env python3
"""Push a follow-up commit to the locomotive-perfected PR branch (Data API).

Usage: python3 tools/push_amend.py [--dry-run]

Adds/updates the files in AMEND_FILES on top of the current PR head
(muse/locomotive-perfected), fast-forwarding the branch ref. Verifies
every blob by SHA before and after.
"""
import base64, hashlib, json, os, sys, urllib.request

OWNER, REPO = 'mhvnsnt', 'Bannon'
BRANCH = 'muse/locomotive-perfected'
WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DRY = '--dry-run' in sys.argv

# (repo path, local path relative to workdir, commit message)
AMEND_FILES = [
    ('tools/rigging/auto-rig/check_flip_symptoms.py', 'tools/check_flip_symptoms.py'),
    ('docs/model-mapping/auto-rig/locomotive-perfected-template.md', 'docs/locomotive-perfected-template-repo.md'),
]
MESSAGE = ('Add flip-bug symptom check (Stage 3b) + template doc\n\n'
           'flip_2k26.py\'s endswith-only L/R test missed 46 mid-name bones;\n'
           'this lane never runs that script (reference skeleton verbatim\n'
           'from the fixed converter\'s Cody, weights by exact name match)\n'
           'but the symptoms are worth checking on every retarget.\n'
           'check_flip_symptoms.py measures side/toe-stub/stub-weight/\n'
           'hand-thigh/face-spread with the same frame gate as the retarget.\n'
           'Locomotive: 7/7 outputs CLEAN (134/134 joints correctly sided;\n'
           'toe stubs exactly 0.253 m from their own foot).')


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
    br = api('GET', f'/branches/{BRANCH}')
    head_sha = br['commit']['sha']
    head_tree = br['commit']['commit']['tree']['sha']
    print(f'PR branch head: {head_sha}')
    print(f'PR branch tree: {head_tree}')

    blobs = []
    for repo_path, local_rel in AMEND_FILES:
        lp = os.path.join(WORK, local_rel)
        data = open(lp, 'rb').read()
        blobs.append((repo_path, data, git_blob_sha(data)))
        print(f'  {repo_path}: {len(data)} B, blob {git_blob_sha(data)[:12]}')
    if DRY:
        print('DRY RUN — no API writes')
        return 0

    entries = []
    for repo_path, data, expected in blobs:
        b = api('POST', '/git/blobs', {
            'content': base64.b64encode(data).decode(),
            'encoding': 'base64',
        })
        assert b['sha'] == expected, f'blob SHA mismatch for {repo_path}'
        entries.append({'path': repo_path, 'mode': '100644', 'type': 'blob', 'sha': b['sha']})
        print(f'  blob ok {repo_path}')

    tree = api('POST', '/git/trees', {'base_tree': head_tree, 'tree': entries})
    print(f'tree: {tree["sha"]}')
    commit = api('POST', '/git/commits', {
        'message': MESSAGE,
        'tree': tree['sha'],
        'parents': [head_sha],
    })
    print(f'commit: {commit["sha"]}')
    api('PATCH', f'/git/refs/heads/{BRANCH}', {'sha': commit['sha']})
    print(f'branch {BRANCH} fast-forwarded to {commit["sha"][:12]}')

    # verify on origin
    br2 = api('GET', f'/branches/{BRANCH}')
    assert br2['commit']['sha'] == commit['sha'], 'branch ref did not move'
    t2 = api('GET', f'/git/trees/{BRANCH}?recursive=1')
    on_origin = {t['path']: t['sha'] for t in t2['tree'] if t['type'] == 'blob'}
    for repo_path, _, expected in blobs:
        assert on_origin.get(repo_path) == expected, f'{repo_path} not verified on origin'
        print(f'  verified on origin: {repo_path}')
    print('AMEND VERIFIED')
    return 0

if __name__ == '__main__':
    sys.exit(main())
