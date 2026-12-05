#!/usr/bin/env python3
"""Lane i4k: GitHub API helper — full JSON to file, no truncation."""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gh import api

if __name__ == '__main__':
    method, path = sys.argv[1], sys.argv[2]
    outpath = sys.argv[3] if len(sys.argv) > 3 else None
    payload = json.loads(sys.argv[4]) if len(sys.argv) > 4 else None
    out, status = api(method, path, payload)
    print(f'STATUS {status}')
    text = json.dumps(out, indent=2)
    if outpath:
        with open(outpath, 'w') as f:
            f.write(text)
        print(f'wrote {len(text)} bytes -> {outpath}')
    else:
        print(text[:6000])
