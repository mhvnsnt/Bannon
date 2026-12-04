#!/usr/bin/env python3
"""Fetch repo tool files via the GitHub Data API (contents endpoint).

Reads the PAT from ~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN).
Never prints the token. Usage: python3 fetch_tools.py <manifest.json>
Manifest: {"ref": "<branch>", "paths": ["tools/mcd2glb", ...]} — dirs are listed
recursively and every file under them is downloaded; plain files are downloaded.
Output: <workdir>/tools/<repo-path>.
"""
import base64
import json
import os
import re
import sys
import urllib.request

WORKDIR = os.path.expanduser("~/workspace/bannon-hunt-72/batch-u5")
API = "https://api.github.com"


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


TOKEN = load_token()


def api_get(path):
    req = urllib.request.Request(
        API + path,
        headers={
            "Authorization": f"Bearer {TOKEN}",
            "Accept": "application/vnd.github+json",
            "User-Agent": "muse-hunt72-u5",
        },
    )
    with urllib.request.urlopen(req, timeout=120) as resp:
        return json.load(resp)


def fetch_file(repo_path, ref):
    data = api_get(f"/repos/mhvnsnt/Bannon/contents/{repo_path}?ref={ref}")
    if isinstance(data, list):
        return None  # directory
    content = base64.b64decode(data["content"])
    dest = os.path.join(WORKDIR, "tools", repo_path)
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    with open(dest, "wb") as f:
        f.write(content)
    print(f"  fetched {repo_path} ({len(content)} B, sha {data['sha'][:12]})")
    return dest


def fetch_dir(repo_path, ref):
    data = api_get(f"/repos/mhvnsnt/Bannon/contents/{repo_path}?ref={ref}")
    if not isinstance(data, list):
        return fetch_file(repo_path, ref)
    for entry in data:
        if entry["type"] == "dir":
            fetch_dir(entry["path"], ref)
        elif entry["type"] == "file":
            fetch_file(entry["path"], ref)


def main():
    manifest = json.load(open(sys.argv[1]))
    for item in manifest["fetch"]:
        ref = item["ref"]
        for path in item["paths"]:
            print(f"== {path} @ {ref}")
            fetch_dir(path, ref)
    print("FETCH DONE")


if __name__ == "__main__":
    main()
