#!/usr/bin/env python3
"""Fetch the canonical converter + gate + wiring tools from PR #215's branch
(muse/wave2-models @ 4e0a5ff6) via the GitHub API. Never prints the token."""
import base64
import json
import os
import re
import urllib.request

WORK = os.path.expanduser("~/workspace/joemashups-convert-wave3c")
OUT = os.path.join(WORK, "tools")
BRANCH = "muse/wave2-models"
API = "https://api.github.com/repos/mhvnsnt/Bannon"


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("token not found")


def api_get(path, token):
    req = urllib.request.Request(
        API + path,
        headers={"Authorization": f"Bearer {token}",
                 "Accept": "application/vnd.github+json",
                 "User-Agent": "muse-wave3c-lane"})
    with urllib.request.urlopen(req, timeout=120) as resp:
        return json.load(resp)


def main():
    token = load_token()
    # 1. List PR #215's files to learn exact paths.
    files = api_get("/pulls/215/files?per_page=100", token)
    print("PR #215 files (%d):" % len(files))
    for f in files:
        print("  ", f["filename"], f["status"], f.get("additions", 0), "add")
    # 2. Fetch the tool files we need.
    want = [
        "tools/mcd2glb/mcd.py",
        "tools/mcd2glb/mcd2glb.py",
        "tools/mcd2glb/dds_load.py",
        "tools/mcd2glb/verify_gate.py",
        "tools/mcd2glb/texture_glbs.py",
        "tools/models/gen_model_wiring.py",
        "tools/models/merge_wave2_models.py",
    ]
    os.makedirs(OUT, exist_ok=True)
    for path in want:
        try:
            blob = api_get("/contents/%s?ref=%s" % (path, BRANCH), token)
            data = base64.b64decode(blob["content"])
            dest = os.path.join(OUT, os.path.basename(path))
            with open(dest, "wb") as fh:
                fh.write(data)
            print("FETCHED %s -> %s (%d B, blob %s)"
                  % (path, dest, len(data), blob["sha"]))
        except Exception as e:
            print("MISS %s: %s" % (path, e))


if __name__ == "__main__":
    main()
