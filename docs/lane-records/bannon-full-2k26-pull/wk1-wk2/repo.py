#!/usr/bin/env python3
"""Small GitHub API helper for the WK1/WK2 lane. Token from
~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN) — never printed.
Usage: repo.py <METHOD> <path> [payload-file]  -> prints raw JSON result to stdout."""
import json, os, sys, urllib.error, urllib.request

API = "https://api.github.com"
REPO = "mhvnsnt/Bannon"


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                val = line.split("=", 1)[1].strip().strip('"').strip("'")
                if val:
                    return val
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


def api(method, path, payload=None):
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(API + path, data=data, method=method,
                                 headers={"Authorization": "Bearer " + load_token(),
                                          "Accept": "application/vnd.github+json",
                                          "User-Agent": "wk-lane"})
    try:
        with urllib.request.urlopen(req, timeout=120) as r:
            return r.status, json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        body = e.read().decode(errors="replace")
        try:
            return e.code, json.loads(body)
        except Exception:
            return e.code, {"raw": body[:500]}


if __name__ == "__main__":
    method, path = sys.argv[1], sys.argv[2]
    payload = None
    if len(sys.argv) > 3:
        with open(sys.argv[3]) as f:
            payload = json.load(f)
    status, result = api(method, path, payload)
    print(json.dumps({"status": status, "result": result}))
