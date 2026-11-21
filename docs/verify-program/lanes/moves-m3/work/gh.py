#!/usr/bin/env python3
"""Minimal GitHub API helper. Token from .env, never printed."""
import json, os, sys, urllib.request, urllib.error

def token():
    env = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env) as f:
        for line in f:
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.strip().split("=", 1)[1].strip("\"'")
    raise SystemExit("no token")

TOK = token()

def api(method, path, payload=None, raw=False):
    url = f"https://api.github.com{path}"
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Authorization", f"Bearer {TOK}")
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("User-Agent", "muse-m3-lane")
    try:
        with urllib.request.urlopen(req, timeout=120) as r:
            body = r.read()
            return body if raw else json.loads(body.decode())
    except urllib.error.HTTPError as e:
        raise SystemExit(f"API {method} {path} -> {e.code}: {e.read().decode()[:400]}")

if __name__ == "__main__":
    print(json.dumps(api("GET", sys.argv[1]), indent=1)[:4000])
