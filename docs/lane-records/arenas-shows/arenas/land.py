#!/usr/bin/env python3
"""land.py — land the BANNON_ARENAS_2K26 payload via the Git Data API.

Usage:
  python3 land.py <manifest.json> <branch> <base_sha> <commit_message>
Manifest: JSON list of {"local": "<path>", "repo": "<path in repo>"}.
The PAT is read from ~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN)
and never printed. Blobs are content-addressed: re-running is idempotent.
Prints the new commit SHA + the blob SHA of every file for verification.
"""
import json, base64, os, subprocess, sys, urllib.request

OWNER, REPO = "mhvnsnt", "Bannon"
API = f"https://api.github.com/repos/{OWNER}/{REPO}"

def get_token():
    env = {}
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            env[k.strip()] = v.strip().strip('"').strip("'")
    tok = env.get("GITHUB_PERSONAL_ACCESS_TOKEN") or env.get("GH_PERSONAL_ACCESS_TOKEN")
    assert tok, "no PAT in .env"
    return tok

TOKEN = get_token()

def api(method, path, payload=None):
    req = urllib.request.Request(API + path, method=method,
        data=json.dumps(payload).encode() if payload is not None else None,
        headers={"Authorization": f"Bearer {TOKEN}",
                 "Accept": "application/vnd.github+json",
                 "X-GitHub-Api-Version": "2022-11-28",
                 "Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=300) as r:
            return json.loads(r.read() or b"{}")
    except urllib.error.HTTPError as e:
        body = e.read().decode()[:500]
        raise SystemExit(f"API {method} {path} -> HTTP {e.code}: {body}")

def git_sha(path):
    return subprocess.check_output(["git", "hash-object", path], text=True).strip()

def main():
    manifest_path, branch, base_sha, message = sys.argv[1:5]
    manifest = json.load(open(manifest_path))
    # 1. branch (create if missing)
    try:
        api("POST", "/git/refs", {"ref": f"refs/heads/{branch}", "sha": base_sha})
        print(f"branch {branch} created at {base_sha[:8]}")
    except SystemExit as e:
        if "Reference already exists" in str(e):
            print(f"branch {branch} already exists (reusing)")
        else:
            raise
    # 2. base tree
    base_commit = api("GET", f"/git/commits/{base_sha}")
    base_tree = base_commit["tree"]["sha"]
    # 3. blobs
    entries = []
    for item in manifest:
        local, repo = item["local"], item["repo"]
        raw = open(local, "rb").read()
        local_sha = git_sha(local)
        resp = api("POST", "/git/blobs",
                   {"content": base64.b64encode(raw).decode(), "encoding": "base64"})
        assert resp["sha"] == local_sha, f"SHA mismatch for {repo}: api {resp['sha']} vs local {local_sha}"
        entries.append({"path": repo, "mode": "100644", "type": "blob", "sha": resp["sha"]})
        print(f"blob ok {repo} {resp['sha'][:12]} ({len(raw)} bytes)")
    # 4. tree + commit + ref update
    tree = api("POST", "/git/trees", {"base_tree": base_tree, "tree": entries})
    commit = api("POST", "/git/commits",
                 {"message": message, "tree": tree["sha"], "parents": [base_sha]})
    api("PATCH", f"/git/refs/heads/{branch}", {"sha": commit["sha"], "force": False})
    print(f"COMMIT {commit['sha']}")
    print(f"branch {branch} now at {commit['sha'][:8]}")

if __name__ == "__main__":
    main()
