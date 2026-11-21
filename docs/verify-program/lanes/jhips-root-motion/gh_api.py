#!/usr/bin/env python3
"""GitHub API helper for the jhips-root-motion lane (curl-based).

Reads the PAT from ~/workspace/mpersona-scaffold/.env at runtime
(GITHUB_PERSONAL_ACCESS_TOKEN). Never prints the token.

urllib gets edge-blocked by GitHub from this sandbox (403 HTML page);
curl with the same token works, so this shells out to curl.

Usage:
  gh_api.py get <path>              # GET api.github.com/<path>, print JSON
  gh_api.py post <path> <jsonfile>  # POST with a JSON body from file
  gh_api.py patch <path> <jsonfile> # PATCH with a JSON body from file
"""
import json
import os
import subprocess
import sys
import time

ENV = os.path.expanduser("~/workspace/mpersona-scaffold/.env")


def token():
    for line in open(ENV):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


def call(method, path, body=None, retries=6):
    """GitHub's edge intermittently 403s requests from the sandbox
    egress proxy (shared IP). Retry with backoff; a 403 that survives
    6 tries is a real block."""
    last = None
    for attempt in range(retries):
        cmd = ["curl", "-s", "-w", "\n%{http_code}",
               "-H", "Authorization: Bearer " + token(),
               "-H", "Accept: application/vnd.github+json",
               "https://api.github.com/" + path.lstrip("/")]
        if method != "GET":
            cmd += ["-X", method]
        if body is not None:
            cmd += ["-H", "Content-Type: application/json",
                    "--data", json.dumps(body)]
        out = subprocess.run(cmd, capture_output=True, text=True, timeout=120)
        text, _, code = out.stdout.rpartition("\n")
        code = code.strip()
        if code.startswith("2"):
            return json.loads(text or "{}")
        last = (code, text[:300])
        if code == "403" and attempt + 1 < retries:
            time.sleep(2 ** attempt)
            continue
        break
    print("HTTP %s %s: %s" % (last[0], path, last[1]), file=sys.stderr)
    raise SystemExit(1)


if __name__ == "__main__":
    method, path = sys.argv[1], sys.argv[2]
    body = None
    if len(sys.argv) > 3:
        body = json.load(open(sys.argv[3]))
    print(json.dumps(call(method, path, body), indent=2))
