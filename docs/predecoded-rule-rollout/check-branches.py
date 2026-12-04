#!/usr/bin/env python3
"""Check branch muse/pre-decoded-first-rule absence + record default-branch head for all in-scope repos."""
import json, subprocess

BASE = '/home/hatch/workspace/predecoded-rule-rollout'
BRANCH = 'muse/pre-decoded-first-rule'

repos = []
with open(f'{BASE}/in-scope.tsv') as f:
    for line in f:
        line = line.strip()
        if not line or line.startswith('#'):
            continue
        repo, branch, action, prio = line.split('|')
        repos.append((repo, branch, int(prio)))
repos.sort(key=lambda r: r[2])

def call(tool, args):
    p = subprocess.run(['/opt/hatch/bin/github', 'call-read-tool', '--name', tool,
                        '--arguments-json', json.dumps(args)],
                       capture_output=True, text=True, timeout=180)
    return json.loads(p.stdout)

out = open(f'{BASE}/branch-check.tsv', 'w')
for repo, default_branch, prio in repos:
    if repo == 'MPersona':
        out.write(f'{repo}\tDONE-pushed\t7e53534132ab16850231c45c71a776ad326f3422\n')
        out.flush()
        continue
    d = call('list_commits', {'owner': 'mhvnsnt', 'repo': repo, 'sha': BRANCH, 'perPage': 1})
    if d.get('result', {}).get('isError'):
        branch_status = 'ABSENT'
    else:
        branch_status = 'EXISTS-ALREADY'
    d2 = call('list_commits', {'owner': 'mhvnsnt', 'repo': repo, 'sha': default_branch, 'perPage': 1})
    try:
        head = json.loads(d2['result']['content'][0]['text'])[0]['sha']
    except Exception:
        head = 'UNKNOWN'
    out.write(f'{repo}\t{branch_status}\t{head}\n')
    out.flush()
    print(f'{repo}: {branch_status} head={head[:12]}', flush=True)
out.close()
print('DONE')
