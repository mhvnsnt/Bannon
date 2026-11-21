#!/usr/bin/env python3
"""Fetch the v2 deploy payload on the Oracle VM via the Git Blobs API.
Reads the GitHub token from the VM's own ~/.git-credentials (never prints it).
Verifies every file against its blob SHA with git hash-object.
Usage: python3 fetch_on_vm.py fetch-list.json /home/ubuntu/bannon-v2-payload
"""
import json, os, subprocess, sys, time, urllib.request, urllib.error
from urllib.parse import urlparse

REPO = 'mhvnsnt/Bannon'

def token():
    for line in open(os.path.expanduser('~/.git-credentials')):
        line = line.strip()
        if 'github.com' not in line:
            continue
        u = urlparse(line)
        # forms: https://x-access-token:TOKEN@github.com  or  https://TOKEN@github.com
        if u.password:
            return u.password
        if u.username and u.username != 'x-access-token':
            return u.username
    raise SystemExit('no github token in ~/.git-credentials')

TOKEN = token()

def get_blob_raw(sha, tries=3):
    url = f'https://api.github.com/repos/{REPO}/git/blobs/{sha}'
    last = None
    for i in range(tries):
        req = urllib.request.Request(url)
        req.add_header('Authorization', 'Bearer ' + TOKEN)
        req.add_header('Accept', 'application/vnd.github.raw')
        req.add_header('User-Agent', 'bannon-deploy-v2')
        try:
            with urllib.request.urlopen(req, timeout=300) as r:
                return r.read()
        except urllib.error.HTTPError as e:
            last = f'HTTP {e.code}'
            if e.code in (403, 429):
                time.sleep(60)
            else:
                time.sleep(5)
        except Exception as e:
            last = str(e)[:80]
            time.sleep(5)
    raise IOError(f'blob {sha[:12]} failed: {last}')

def main():
    lst = json.load(open(sys.argv[1]))
    out = sys.argv[2]
    os.makedirs(out, exist_ok=True)
    ok, fail, skipped, total = 0, [], 0, 0
    for i, f in enumerate(lst, 1):
        p, sha = f['path'], f['sha']
        dest = os.path.join(out, p)
        if os.path.exists(dest):
            got = subprocess.run(['git', 'hash-object', dest], capture_output=True, text=True).stdout.strip()
            if got == sha:
                skipped += 1
                total += os.path.getsize(dest)
                continue
        try:
            data = get_blob_raw(sha)
        except IOError as e:
            print(f'  FAIL {p}: {e}', flush=True)
            fail.append(p)
            continue
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        with open(dest, 'wb') as fh:
            fh.write(data)
        got = subprocess.run(['git', 'hash-object', dest], capture_output=True, text=True).stdout.strip()
        if got != sha:
            print(f'  SHA MISMATCH {p}: got {got[:12]} want {sha[:12]}', flush=True)
            fail.append(p)
            continue
        ok += 1
        total += len(data)
        if i % 25 == 0:
            print(f'  ... {i}/{len(lst)} ({total/1048576:.1f} MB)', flush=True)
        time.sleep(0.3)
    print(f'DONE: {ok} fetched, {skipped} already-verified, {len(fail)} failed, {total/1048576:.1f} MB total')
    if fail:
        print('FAILED:', fail)
        sys.exit(1)

main()
