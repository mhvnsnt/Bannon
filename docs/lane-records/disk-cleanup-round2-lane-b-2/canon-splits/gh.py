#!/usr/bin/env python3
"""Shared GitHub API helper for the Algorithm canon-split lane.

Token is read from ~/workspace/mpersona-scaffold/.env and NEVER printed.
"""
import base64
import json
import os
import time
import urllib.error
import urllib.parse
import urllib.request

REPO = "mhvnsnt/Bannon"
API = "https://api.github.com"


def get_token():
    with open("/home/hatch/workspace/mpersona-scaffold/.env") as f:
        for line in f:
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip("\"'").strip()
    raise SystemExit("TOKEN MISSING")


TOKEN = get_token()


def api(method, path, payload=None, retries=2, timeout=300):
    url = API + path
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    for attempt in range(retries + 1):
        req = urllib.request.Request(url, data=data, method=method)
        req.add_header("Authorization", "Bearer " + TOKEN)
        req.add_header("Accept", "application/vnd.github+json")
        if data is not None:
            req.add_header("Content-Type", "application/json")
        try:
            with urllib.request.urlopen(req, timeout=timeout) as r:
                raw = r.read()
                if not raw:
                    return None
                return json.loads(raw.decode("utf-8"))
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", "replace")
            if e.code in (408, 502, 503) and attempt < retries:
                print(f"  transient HTTP {e.code} on {method} {path}, retrying...")
                time.sleep(5)
                continue
            raise SystemExit(f"HTTP {e.code} on {method} {path}: {body[:500]}")


def get_head(branch):
    ref = api("GET", f"/repos/{REPO}/git/ref/heads/{branch}")
    head = ref["object"]["sha"]
    commit = api("GET", f"/repos/{REPO}/git/commits/{head}")
    return head, commit["tree"]["sha"]


def fetch_file(repo_path, ref, dest):
    """Fetch a file's raw bytes via the contents API (handles >1MB via blob)."""
    q = urllib.parse.quote(repo_path)
    got = api("GET", f"/repos/{REPO}/contents/{q}?ref={urllib.parse.quote(ref)}")
    if isinstance(got, list):
        raise SystemExit(f"{repo_path} is a directory on {ref}")
    if "content" in got and got.get("encoding") == "base64":
        raw = base64.b64decode(got["content"])
    else:
        blob = api("GET", f"/repos/{REPO}/git/blobs/{got['sha']}")
        raw = base64.b64decode(blob["content"])
    os.makedirs(os.path.dirname(dest) or ".", exist_ok=True)
    with open(dest, "wb") as f:
        f.write(raw)
    return got["sha"], len(raw)
