#!/usr/bin/env python3
"""Minimal GitHub REST helper for the Bannon repo. Reads the PAT from
~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN) — never
prints it. Usage: ghapi.py <method> <path> [json-body-file]
Prints response JSON to stdout. Exits non-zero on HTTP errors.
"""
import json, os, sys, urllib.request

def token():
    env_path = os.path.expanduser('~/workspace/mpersona-scaffold/.env')
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
                return line.split('=', 1)[1].strip().strip('"').strip("'")
    raise SystemExit('GITHUB_PERSONAL_ACCESS_TOKEN not found in .env')

def call(method, path, body=None):
    url = 'https://api.github.com' + path
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header('Authorization', 'Bearer ' + token())
    req.add_header('Accept', 'application/vnd.github+json')
    req.add_header('User-Agent', 'bannon-2k26-boltin-pull-tiers')
    try:
        with urllib.request.urlopen(req) as r:
            raw = r.read().decode()
            return json.loads(raw) if raw else {}
    except urllib.error.HTTPError as e:
        sys.stderr.write(f'HTTP {e.code} {method} {path}\n')
        sys.stderr.write(e.read().decode()[:2000] + '\n')
        raise SystemExit(1)

if __name__ == '__main__':
    method, path = sys.argv[1], sys.argv[2]
    body = None
    if len(sys.argv) > 3:
        body = json.load(open(sys.argv[3]))
    print(json.dumps(call(method, path, body), indent=1)[:20000])
