#!/usr/bin/env python3
"""Fetch current muse/web-upgrade head + the two engine files via GitHub Data API.
Writes base files to staging/ and prints head SHA + blob SHAs + git blob SHA check.
Usage: fetch_head.py [outdir]"""
import base64, hashlib, json, os, sys, urllib.request

API = "https://api.github.com"
REPO = "mhvnsnt/Bannon"
BASE = "muse/web-upgrade"

def load_token():
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("token not found")

TOKEN = load_token()

def api(method, path, payload=None):
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(API + path, data=data, method=method, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "muse-freeze-landing",
        "Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=180) as r:
        return json.loads(r.read().decode("utf-8"))

def git_blob_sha(content: bytes) -> str:
    return hashlib.sha1(b"blob %d\0" % len(content) + content).hexdigest()

def main():
    outdir = sys.argv[1] if len(sys.argv) > 1 else "staging"
    os.makedirs(outdir, exist_ok=True)
    br = api("GET", f"/repos/{REPO}/branches/{BASE}")
    head = br["commit"]["sha"]
    print(f"HEAD {BASE}: {head}")
    commit = api("GET", f"/repos/{REPO}/git/commits/{head}")
    tree_sha = commit["tree"]["sha"]
    tree = api("GET", f"/repos/{REPO}/git/trees/{tree_sha}")
    want = {"BANNON_v150.html": None, "BANNON_v150.src.html": None}
    for e in tree["tree"]:
        if e["path"] in want:
            want[e["path"]] = e["sha"]
    for path, sha in want.items():
        if not sha:
            raise SystemExit(f"{path} NOT FOUND in head tree")
        blob = api("GET", f"/repos/{REPO}/git/blobs/{sha}")
        content = base64.b64decode(blob["content"])
        local_sha = git_blob_sha(content)
        status = "OK" if local_sha == sha else "MISMATCH"
        print(f"{path}: blob {sha} size {len(content)} git-sha-check {status}")
        if local_sha != sha:
            raise SystemExit(f"blob SHA mismatch for {path}")
        with open(os.path.join(outdir, path), "wb") as f:
            f.write(content)
    with open(os.path.join(outdir, "BASE.json"), "w") as f:
        json.dump({"head": head, "blobs": want}, f, indent=2)
    print("BASE.json written")

if __name__ == "__main__":
    main()
