#!/usr/bin/env python3
"""Fetch AGENTS.md for in-scope EDIT repos, apply the PRE-MADE PARTS FIRST insertion, save to staging.
Also copies the template for CREATE repos. Logs every decision to prepare-log.tsv.
Sequential (the github CLI breaks under parallel calls)."""
import json, os, re, subprocess, shutil

BASE = '/home/hatch/workspace/predecoded-rule-rollout'
STAGING = os.path.join(BASE, 'staging')
RULE = open(os.path.join(BASE, 'rule-text.txt')).read().strip()
TEMPLATE = open(os.path.join(BASE, 'AGENTS-template.md')).read()

SECTION_RE = re.compile(r'^#{1,6}\s+.*(sourc|build|teardown|decod|reverse|decomp|pull|revers|engineer)', re.I)
HEADING_RE = re.compile(r'^#{1,6}\s+')
PR_RE = re.compile(r'pull request|PRs only|never push to main|feature branch|no direct (push|commit)', re.I)

log_path = os.path.join(BASE, 'prepare-log.tsv')
log = open(log_path, 'a')

def record(repo, status, detail=''):
    log.write(f'{repo}\t{status}\t{detail}\n')
    log.flush()
    print(f'{repo}: {status} {detail}', flush=True)

def fetch(repo, branch):
    args = ['/opt/hatch/bin/github', 'call-read-tool', '--name', 'get_file_contents',
            '--arguments-json', json.dumps({'owner': 'mhvnsnt', 'repo': repo, 'path': 'AGENTS.md', 'ref': branch})]
    p = subprocess.run(args, capture_output=True, text=True, timeout=180)
    d = json.loads(p.stdout)
    if d.get('result', {}).get('isError'):
        return None
    for block in d.get('result', {}).get('content', []):
        res = block.get('resource')
        if res and res.get('text') is not None:
            return res['text']
    return None

def insert_rule(content):
    """Returns (new_content, method)."""
    lines = content.split('\n')
    # (a) relevant section heading?
    for i, line in enumerate(lines):
        if SECTION_RE.match(line):
            # insert rule paragraph right after the heading line
            new = lines[:i+1] + ['', RULE, ''] + lines[i+1:]
            return '\n'.join(new), f'under-heading:{line.strip()[:60]}'
    # (b) first ## heading -> new section before it
    for i, line in enumerate(lines):
        if line.startswith('## '):
            new = lines[:i] + ['## PRE-MADE PARTS FIRST', '', RULE, ''] + lines[i:]
            return '\n'.join(new), 'new-section-before-first-h2'
    # (c) after first paragraph
    # find end of first non-empty block (skip title lines)
    idx = 0
    while idx < len(lines) and lines[idx].strip() == '':
        idx += 1
    # skip title line(s)
    while idx < len(lines) and lines[idx].startswith('#'):
        idx += 1
    while idx < len(lines) and lines[idx].strip() == '':
        idx += 1
    end = idx
    while end < len(lines) and lines[end].strip() != '':
        end += 1
    new = lines[:end] + ['', RULE, ''] + lines[end:]
    return '\n'.join(new), 'after-first-paragraph'

repos = []
with open(os.path.join(BASE, 'in-scope.tsv')) as f:
    for line in f:
        line = line.strip()
        if not line or line.startswith('#'):
            continue
        repo, branch, action, prio = line.split('|')
        repos.append((repo, branch, action, int(prio)))
repos.sort(key=lambda r: r[3])

for repo, branch, action, prio in repos:
    dest = os.path.join(STAGING, repo)
    os.makedirs(dest, exist_ok=True)
    if action == 'create':
        with open(os.path.join(dest, 'AGENTS.md'), 'w') as out:
            out.write(TEMPLATE)
        record(repo, 'CREATED', 'template')
        continue
    content = fetch(repo, branch)
    if content is None:
        record(repo, 'FETCH-FAILED', '')
        continue
    with open(os.path.join(dest, 'AGENTS.md.orig'), 'w') as out:
        out.write(content)
    if 'PRE-MADE PARTS FIRST' in content or 'PRE-DECODED FIRST' in content:
        record(repo, 'ALREADY-PRESENT', 'rule text already in file')
        continue
    new_content, method = insert_rule(content)
    with open(os.path.join(dest, 'AGENTS.md'), 'w') as out:
        out.write(new_content)
    pr = 'PR-REQUIRED?' if PR_RE.search(content) else 'no-PR-rule-found'
    record(repo, 'PREPARED', f'{method} | {pr} | orig_bytes={len(content)} new_bytes={len(new_content)}')

log.close()
print('DONE')
