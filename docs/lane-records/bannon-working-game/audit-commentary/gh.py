#!/usr/bin/env python3
"""Lane i4e helper: GitHub API via urllib, token read from .env (never printed)."""
import json
import os
import sys
import urllib.request

REPO = 'mhvnsnt/bannon'


def token():
    with open(os.path.expanduser('~/workspace/mpersona-scaffold/.env')) as f:
        for line in f:
            if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
                return line.strip().split('=', 1)[1].strip().strip('"').strip("'")
    sys.exit('PAT not found in .env')


def api(method, path, payload=None):
    url = f'https://api.github.com/repos/{REPO}/{path}'
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header('Authorization', f'Bearer {token()}')
    req.add_header('Accept', 'application/vnd.github+json')
    if data:
        req.add_header('Content-Type', 'application/json')
    try:
        with urllib.request.urlopen(req) as r:
            body = r.read().decode()
            return json.loads(body) if body.strip() else {}, r.status
    except urllib.error.HTTPError as e:
        body = e.read().decode()
        try:
            out = json.loads(body)
        except json.JSONDecodeError:
            out = {'raw': body}
        return out, e.code


if __name__ == '__main__':
    # Quick CLI: python3 gh.py GET path
    method = sys.argv[1]
    path = sys.argv[2]
    payload = json.loads(sys.argv[3]) if len(sys.argv) > 3 else None
    out, status = api(method, path, payload)
    print(f'STATUS {status}')
    print(json.dumps(out, indent=2)[:4000])
