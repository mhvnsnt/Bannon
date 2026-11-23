#!/usr/bin/env python3
"""D2 landing helper: read-only GitHub API access (no git commands).

Token from ~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN),
same source as the sibling lanes' api_push.py. Never prints the token.
"""
import base64
import json
import os
import sys
import urllib.error
import urllib.request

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


TOKEN = load_token()


def api(method, path, payload=None):
    url = API + path
    data = None
    headers = {
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "muse-hunt72-d2-landing",
    }
    if payload is not None:
        data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=180) as resp:
            body = resp.read().decode("utf-8")
            return resp.status, json.loads(body) if body else {}
    except urllib.error.HTTPError as e:
        body = e.read().decode("utf-8", "replace")
        raise SystemExit(f"API {method} {path} -> HTTP {e.code}: {body[:500]}")


def get_branch_head(branch):
    _, br = api("GET", f"/repos/{REPO}/branches/{branch}")
    return br["commit"]["sha"]


def get_file_bytes(path, ref):
    """Fetch a file's raw bytes via the contents API (handles >1MB via blob)."""
    _, meta = api("GET", f"/repos/{REPO}/contents/{path}?ref={ref}")
    if isinstance(meta, list):
        raise SystemExit(f"{path} is a directory")
    if meta.get("encoding") == "base64" and meta.get("content"):
        return base64.b64decode(meta["content"]), meta["sha"]
    # Large file: contents API omits content; fetch the blob directly.
    _, blob = api("GET", f"/repos/{REPO}/git/blobs/{meta['sha']}")
    return base64.b64decode(blob["content"]), meta["sha"]


def list_dir(path, ref):
    _, items = api("GET", f"/repos/{REPO}/contents/{path}?ref={ref}")
    return [(it["name"], it["type"], it["size"] if it["type"] == "file" else 0)
            for it in items]


if __name__ == "__main__":
    head = get_branch_head("muse/web-upgrade")
    print("web-upgrade head:", head)
    print("root listing:")
    for name, typ, size in list_dir("", head):
        print(f"  {typ:4} {name} {size if typ=='file' else ''}")
