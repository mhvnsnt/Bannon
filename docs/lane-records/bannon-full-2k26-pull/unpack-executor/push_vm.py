#!/usr/bin/env python3
"""Lane (c): push a multi-commit manifest via the GitHub Data API.

Extension of push_data_api.py for the full clips bank: 13 per-bank commits
+ a final manifest/docs commit, all on one branch, with:
  - threaded blob upload (ThreadPoolExecutor, default 6 workers),
  - shared rate limiter (~70 req/min) + 403 rate-limit sleep-until-reset,
  - --no-check to skip the GET-existence probe per blob (new content),
  - per-commit checkpointing: the branch ref advances after EACH commit,
    so a crash/resume continues from the last good commit.
Manifest:
  {"branch": "muse/...", "base": "muse/web-upgrade",
   "checkpoint": "push-<name>.json", "workers": 6,
   "commits": [{"message": "...", "files": [{"repo": "...", "local": "..."}]}],
   "pr": {"title": "...", "body_file": "..."}}
Token from ~/workspace/mpersona-scaffold/.env at runtime, never printed.
"""
import base64, hashlib, json, os, re, sys, threading, time, urllib.request, urllib.error
from concurrent.futures import ThreadPoolExecutor, as_completed

def _load_token():
    t = os.environ.get('GITHUB_TOKEN')
    if t:
        return t
    cred = os.path.expanduser('~/.git-credentials')
    if os.path.exists(cred):
        for line in open(cred):
            m = re.search(r'https?://[^:]+:([^@]+)@github\.com', line.strip())
            if m:
                return m.group(1)
    env = '/home/hatch/workspace/mpersona-scaffold/.env'
    if os.path.exists(env):
        m = re.search(r'GITHUB_PERSONAL_ACCESS_TOKEN=(\S+)', open(env).read())
        if m:
            return m.group(1)
    raise SystemExit('no GitHub token: set GITHUB_TOKEN or arrange ~/.git-credentials')

TOKEN = _load_token()
REPO = os.environ.get('PUSH_REPO', 'mhvnsnt/Bannon')
API = 'https://api.github.com'
TREE_BATCH = 400

# shared rate limiter: max RATE_PER_MIN requests/minute across all threads
RATE_PER_MIN = 70
_rate_lock = threading.Lock()
_rate_times = []

def _throttle():
    with _rate_lock:
        now = time.time()
        while _rate_times and _rate_times[0] < now - 60:
            _rate_times.pop(0)
        if len(_rate_times) >= RATE_PER_MIN:
            sleep = 60 - (now - _rate_times[0]) + 0.5
            if sleep > 0:
                time.sleep(sleep)
            now = time.time()
            while _rate_times and _rate_times[0] < now - 60:
                _rate_times.pop(0)
        _rate_times.append(time.time())

def api(method, path, payload=None, expect=(200, 201, 204)):
    for attempt in range(5):
        _throttle()
        req = urllib.request.Request(
            API + path,
            data=json.dumps(payload).encode() if payload is not None else None,
            headers={'Authorization': 'Bearer ' + TOKEN,
                     'Accept': 'application/vnd.github+json',
                     'X-GitHub-Api-Version': '2022-11-28'},
            method=method)
        try:
            with urllib.request.urlopen(req, timeout=180) as r:
                return json.loads(r.read().decode()) if r.status != 204 else {}
        except urllib.error.HTTPError as e:
            body = e.read().decode()[:500]
            if e.code == 403 and 'rate limit' in body.lower():
                reset = e.headers.get('X-RateLimit-Reset')
                wait = int(reset) - int(time.time()) + 30 if reset else 300
                print(f'  RATE LIMITED: sleeping {wait}s until reset', flush=True)
                time.sleep(max(wait, 30))
                continue
            if e.code in (502, 503) and attempt < 4:
                time.sleep(5 * (attempt + 1))
                continue
            raise RuntimeError(f'{method} {path} -> HTTP {e.code}: {body}')
        except (urllib.error.URLError, TimeoutError) as e:
            if attempt < 4:
                time.sleep(5 * (attempt + 1))
                continue
            raise

def git_blob_sha(data: bytes) -> str:
    return hashlib.sha1(b'blob %d\x00' % len(data) + data).hexdigest()

def main():
    manifest_path = sys.argv[1]
    no_check = '--no-check' in sys.argv
    man = json.load(open(manifest_path))
    branch, base = man['branch'], man['base']
    workers = man.get('workers', 6)
    ckpt_path = man.get('checkpoint', 'push-checkpoint.json')
    ckpt = json.load(open(ckpt_path)) if os.path.exists(ckpt_path) else {'blobs': {}, 'commits_done': []}
    commits = man['commits']
    all_files = [f for c in commits for f in c['files']]
    print(f'push: {len(all_files)} files in {len(commits)} commits -> branch {branch} (base {base})')

    base_ref = api('GET', f'/repos/{REPO}/git/ref/heads/{base}')
    base_sha = base_ref['object']['sha']
    base_commit = api('GET', f'/repos/{REPO}/git/commits/{base_sha}')
    base_tree = base_commit['tree']['sha']
    print(f'base head: {base_sha[:12]} tree {base_tree[:12]}')
    if ckpt.get('base_sha') and ckpt['base_sha'] != base_sha:
        print('WARNING: base moved since checkpoint; blobs are content-addressed '
              'so uploads are reused, but new commits build on the NEW head.')

    # branch: create if missing; resume if at base or at the last done commit
    done = ckpt.get('commits_done', [])
    expected = done[-1] if done else base_sha
    try:
        br = api('GET', f'/repos/{REPO}/git/ref/heads/{branch}')
        br_sha = br['object']['sha']
        if br_sha != expected and br_sha != base_sha:
            print(f'branch exists at {br_sha[:12]} (expected {expected[:12]} or base) — refusing')
            sys.exit(1)
        if br_sha == base_sha and done:
            print('branch at base but checkpoint has commits — reusing commit SHAs, ref will re-advance')
        else:
            print(f'branch at {br_sha[:12]}; resuming with {len(done)} commits done')
    except RuntimeError as e:
        if 'HTTP 404' not in str(e):
            raise
        api('POST', f'/repos/{REPO}/git/refs', {'ref': f'refs/heads/{branch}', 'sha': base_sha})
        print(f'branch created at {base_sha[:12]}')

    # ---- blobs (threaded) ----
    blobs = ckpt.get('blobs', {})
    ckpt_lock = threading.Lock()
    todo = []
    for f in all_files:
        h = hashlib.sha1()
        size = os.path.getsize(f['local'])
        h.update(b'blob %d\x00' % size)
        with open(f['local'], 'rb') as fh:
            while True:
                chunk = fh.read(1 << 20)
                if not chunk:
                    break
                h.update(chunk)
        sha = h.hexdigest()
        if blobs.get(f['repo']) == sha:
            continue
        todo.append((f, sha))
    print(f'blobs: {len(blobs)} already up, {len(todo)} to upload')
    uploaded = [0]
    def upload_one(item):
        f, sha = item
        data = open(f['local'], 'rb').read()
        if not no_check:
            try:
                api('GET', f'/repos/{REPO}/git/blobs/{sha}')
            except RuntimeError as e:
                if 'HTTP 404' not in str(e):
                    raise
                api('POST', f'/repos/{REPO}/git/blobs',
                    {'content': base64.b64encode(data).decode(), 'encoding': 'base64'})
        else:
            api('POST', f'/repos/{REPO}/git/blobs',
                {'content': base64.b64encode(data).decode(), 'encoding': 'base64'})
        with ckpt_lock:
            blobs[f['repo']] = sha
            uploaded[0] += 1
            if uploaded[0] % 100 == 0 or uploaded[0] == len(todo):
                ckpt.update({'base_sha': base_sha, 'blobs': blobs, 'commits_done': done})
                json.dump(ckpt, open(ckpt_path, 'w'))
                print(f'  blobs {uploaded[0]}/{len(todo)}', flush=True)
        return f['repo']
    if todo:
        with ThreadPoolExecutor(max_workers=workers) as ex:
            futs = [ex.submit(upload_one, t) for t in todo]
            for fut in as_completed(futs):
                fut.result()  # raises on failure
    ckpt.update({'base_sha': base_sha, 'blobs': blobs, 'commits_done': done})
    json.dump(ckpt, open(ckpt_path, 'w'))
    print(f'all {len(blobs)} blobs on server')

    # ---- commits (sequential, ref advances after each) ----
    parent_sha = base_sha
    tree_sha = base_tree
    # re-derive the running tree/parent from done commits (resume)
    if done:
        last = api('GET', f'/repos/{REPO}/git/commits/{done[-1]}')
        parent_sha = done[-1]
        tree_sha = last['tree']['sha']
    for ci, c in enumerate(commits):
        if ci < len(done):
            continue
        entries = [{'path': f['repo'], 'mode': '100644', 'type': 'blob', 'sha': blobs[f['repo']]}
                   for f in c['files']]
        tsha = tree_sha
        for bi in range(0, len(entries), TREE_BATCH):
            batch = entries[bi:bi + TREE_BATCH]
            t = api('POST', f'/repos/{REPO}/git/trees', {'base_tree': tsha, 'tree': batch})
            tsha = t['sha']
        commit = api('POST', f'/repos/{REPO}/git/commits',
                     {'message': c['message'], 'tree': tsha, 'parents': [parent_sha]})
        commit_sha = commit['sha']
        api('PATCH', f'/repos/{REPO}/git/refs/heads/{branch}', {'sha': commit_sha})
        # verify parent + sample blob
        got = api('GET', f'/repos/{REPO}/git/commits/{commit_sha}')
        assert got['parents'][0]['sha'] == parent_sha, 'parent mismatch!'
        mid = c['files'][len(c['files']) // 2]
        cc = api('GET', f"/repos/{REPO}/contents/{mid['repo']}?ref={branch}")
        assert cc['sha'] == blobs[mid['repo']], f"blob mismatch for {mid['repo']}"
        parent_sha, tree_sha = commit_sha, tsha
        done.append(commit_sha)
        ckpt.update({'commits_done': done})
        json.dump(ckpt, open(ckpt_path, 'w'))
        print(f'commit {ci + 1}/{len(commits)}: {commit_sha[:12]} ({len(c["files"])} files) verified', flush=True)

    if 'pr' in man and not ckpt.get('pr_number'):
        pr = man['pr']
        body = open(pr['body_file']).read() if pr.get('body_file') else ''
        p = api('POST', f'/repos/{REPO}/pulls',
                {'title': pr['title'], 'head': branch, 'base': base, 'body': body})
        print(f"PR #{p['number']}: {p['html_url']} mergeable={p.get('mergeable')} state={p.get('mergeable_state')}")
        ckpt['pr_number'] = p['number']
        json.dump(ckpt, open(ckpt_path, 'w'))
    elif ckpt.get('pr_number'):
        print(f"PR already created: #{ckpt['pr_number']}")
    print('DONE')

if __name__ == '__main__':
    main()
