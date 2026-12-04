#!/usr/bin/env python3
"""Minimal GitHub API helper for the D1 lane. Token from
~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN) — never printed.
No git commands. Usage: ghapi.py <METHOD> <path> [json-payload-file]"""
import json
import os
import sys
import urllib.error
import urllib.request

API = "https://api.github.com"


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


TOKEN = load_token()


def api(method, path, payload=None):
    url = API + path
    data = None
    headers = {
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "muse-d1-lane",
    }
    if payload is not None:
        data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=180) as resp:
            body = resp.read()
            return resp.status, json.loads(body) if body else None
    except urllib.error.HTTPError as e:
        body = e.read()
        try:
            return e.code, json.loads(body) if body else None
        except Exception:
            return e.code, {"raw": body[:500].decode("utf-8", "replace")}


if __name__ == "__main__":
    method, path = sys.argv[1], sys.argv[2]
    payload = None
    if len(sys.argv) > 3:
        with open(sys.argv[3]) as f:
            payload = json.load(f)
    status, result = api(method, path, payload)
    print(json.dumps({"status": status, "result": result}, indent=1)[:20000])
