#!/usr/bin/env python3
"""Check AGENTS.md existence for every mhvnsnt repo. Appends incrementally to agents-check.tsv."""
import json, subprocess, threading
from concurrent.futures import ThreadPoolExecutor

repos = []
with open('/home/hatch/workspace/predecoded-rule-rollout/repos-all.tsv') as f:
    for line in f:
        parts = line.rstrip('\n').split('\t')
        if len(parts) >= 2:
            repos.append((parts[0], parts[1]))

# plus Lyra/UnrealEngine (missing from search results — verify directly)
repos.append(('Lyra', 'main'))
repos.append(('UnrealEngine', 'main'))

out_path = '/home/hatch/workspace/predecoded-rule-rollout/agents-check.tsv'
lock = threading.Lock()
done = set()
try:
    with open(out_path) as f:
        for line in f:
            done.add(line.split('\t')[0])
except FileNotFoundError:
    pass

def check(repo_branch):
    repo, branch = repo_branch
    if repo in done:
        return
    args = ['/opt/hatch/bin/github', 'call-read-tool', '--name', 'get_file_contents',
            '--arguments-json', json.dumps({'owner': 'mhvnsnt', 'repo': repo, 'path': 'AGENTS.md', 'ref': branch})]
    try:
        p = subprocess.run(args, capture_output=True, text=True, timeout=120)
        d = json.loads(p.stdout)
        content = d.get('result', {}).get('content', [{}])[0].get('text', '')
        if d.get('result', {}).get('isError') or 'does not exist' in content or 'not found' in content.lower():
            status = 'MISSING'
            detail = ''
        else:
            status = 'EXISTS'
            detail = str(len(content))
    except Exception as e:
        status = 'ERROR'
        detail = str(e)[:100]
    with lock:
        with open(out_path, 'a') as out:
            out.write(f'{repo}\t{branch}\t{status}\t{detail}\n')
        print(f'{repo}: {status}', flush=True)

with ThreadPoolExecutor(max_workers=1) as ex:
    list(ex.map(check, repos))
print('DONE')
