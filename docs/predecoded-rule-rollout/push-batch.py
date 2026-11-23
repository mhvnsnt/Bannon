#!/usr/bin/env python3
"""Push the PRE-MADE PARTS FIRST AGENTS.md change + open a PR for each repo named on argv.
Per repo: manifest -> push-files -> sync record -> verify remote file -> create PR.
Failures are logged as PENDING and the script moves on (no retry on timeouts; one retry
only for a post-approval 'Connection refused' transport error, verified by branch check)."""
import json, os, subprocess, sys

BASE = '/home/hatch/workspace/predecoded-rule-rollout'
BRANCH = 'muse/pre-decoded-first-rule'
MSG = 'Add PRE-MADE PARTS FIRST rule to AGENTS.md (Mars, 2026-11-20)'
PR_BODY = ("Adds Mars's PRE-MADE PARTS FIRST rule (2026-11-20) to AGENTS.md: don't hand-build "
           "what already exists and works well — go get the pre-made part (commercial games, "
           "open source, teardowns, fan translations, modding community, decomps/recomps, "
           "community knowledge) and work FROM it. Only build from scratch what nobody has "
           "already built.\n\nPart of the rollout of this rule to all of Mars's non-game repos "
           "(game repos covered from the Bannon side).")

defaults = {}
with open(f'{BASE}/in-scope.tsv') as f:
    for line in f:
        line = line.strip()
        if not line or line.startswith('#'):
            continue
        repo, branch, action, prio = line.split('|')
        defaults[repo] = branch

log = open(f'{BASE}/push-log.tsv', 'a')

def record(repo, status, detail=''):
    line = f'{repo}\t{status}\t{detail}\n'
    try:
        log.write(line)
        log.flush()
    except OSError as e:
        print(f'LOG-WRITE-FAILED ({e}); line was: {line.strip()}', flush=True)
    print(f'{repo}: {status} {detail}', flush=True)

def read_tool(tool, args):
    p = subprocess.run(['/opt/hatch/bin/github', 'call-read-tool', '--name', tool,
                        '--arguments-json', json.dumps(args)],
                       capture_output=True, text=True, timeout=180)
    return json.loads(p.stdout)

def branch_head(repo):
    d = read_tool('list_commits', {'owner': 'mhvnsnt', 'repo': repo, 'sha': BRANCH, 'perPage': 1})
    if d.get('result', {}).get('isError'):
        return None
    try:
        return json.loads(d['result']['content'][0]['text'])[0]['sha']
    except Exception:
        return None

def do_push(repo):
    src = f'{BASE}/staging/{repo}'
    man = f'{BASE}/manifests/{repo}.manifest'
    with open(man, 'wb') as f:
        f.write(b'AGENTS.md\x00')
    p = subprocess.run(['/opt/hatch/bin/github', 'push-files', '--owner', 'mhvnsnt', '--repo', repo,
                        '--branch', BRANCH, '--message', MSG, '--source-dir', src, '--paths-file', man],
                       capture_output=True, text=True)
    out = p.stdout
    try:
        d = json.loads(out)
        text = d['result']['content'][0]['text']
        ref = json.loads(text)
        return ref['object']['sha'], None
    except Exception:
        return None, out[:200]

def do_pr(repo):
    p = subprocess.run(['/opt/hatch/bin/github', 'call-tool', '--name', 'create_pull_request',
                        '--arguments-json', json.dumps({
                            'owner': 'mhvnsnt', 'repo': repo,
                            'title': 'Add PRE-MADE PARTS FIRST rule to AGENTS.md',
                            'head': BRANCH, 'base': defaults[repo], 'body': PR_BODY})],
                       capture_output=True, text=True)
    try:
        d = json.loads(p.stdout)
        text = d['result']['content'][0]['text']
        return json.loads(text)['url'], None
    except Exception:
        return None, p.stdout[:200]

for repo in sys.argv[1:]:
    # Idempotency: if the branch already exists (e.g. a previous run pushed
    # but crashed before the PR), reuse its head instead of pushing again.
    sha = branch_head(repo)
    if sha:
        print(f'{repo}: branch already exists at {sha[:12]}, skipping push', flush=True)
    else:
        sha, err = do_push(repo)
        if sha is None:
            # verify state before concluding: maybe it landed despite the error
            sha = branch_head(repo)
            if sha is None and err and 'Connection refused' in err:
                print(f'{repo}: transport error after approval, one retry', flush=True)
                sha, err = do_push(repo)
                if sha is None:
                    sha = branch_head(repo)
    if sha is None:
        record(repo, 'PUSH-PENDING', (err or 'unknown error').replace('\n', ' ')[:150])
        continue
    # sync record (atomic); a transient write failure must not kill the batch
    entry = {'owner': 'mhvnsnt', 'repo': repo, 'branch': BRANCH,
             'source_dir': f'{BASE}/staging/{repo}', 'commit_sha': sha, 'paths': ['AGENTS.md']}
    tmp = f'{BASE}/staging/{repo}.muse-github-snapshot-sync.json.tmp-x1'
    try:
        with open(tmp, 'w') as f:
            f.write(json.dumps([entry], indent=1))
        os.replace(tmp, f'{BASE}/staging/{repo}.muse-github-snapshot-sync.json')
    except OSError as e:
        print(f'{repo}: sync-record write failed ({e}); SHA is in the push log', flush=True)
    # verify remote file
    d = read_tool('get_file_contents', {'owner': 'mhvnsnt', 'repo': repo, 'path': 'AGENTS.md', 'ref': BRANCH})
    ok = False
    for b in d.get('result', {}).get('content', []):
        res = b.get('resource')
        if res and res.get('text') is not None:
            ok = 'PRE-MADE PARTS FIRST (Mars, 2026-11-20)' in res['text']
    if not ok:
        record(repo, 'PUSHED-UNVERIFIED', sha)
        continue
    url, pr_err = do_pr(repo)
    if url:
        record(repo, 'DONE', f'{sha[:12]} {url}')
    else:
        record(repo, 'PUSHED-PR-PENDING', f'{sha[:12]} err={(pr_err or "").replace(chr(10), " ")[:120]}')

log.close()
print('BATCH DONE')
