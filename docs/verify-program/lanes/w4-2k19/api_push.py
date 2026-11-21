#!/usr/bin/env python3
"""Push files to a GitHub repo branch via the Git Data API (no clone).

Usage: api_push.py <repo> <base_branch> <new_branch> <commit_msg>
         <path=localfile> [<path=localfile> ...]
         [--pr-title T --pr-body B --pr-base BASE]

Creates blobs for each file, one tree on top of the base branch's
tree, one commit, and (re)creates the branch ref. With --pr-title,
also opens a pull request from the new branch to --pr-base
(default: the base branch).

Auth: GITHUB_PERSONAL_ACCESS_TOKEN in the environment (or
~/workspace/mpersona-scaffold/.env).
"""
import base64
import json
import os
import subprocess
import sys
import urllib.request

OWNER = "mhvnsnt"


def token():
    t = os.environ.get("GITHUB_PERSONAL_ACCESS_TOKEN")
    if t:
        return t
    # Fall back to the .env file (parse only the token line).
    env = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env) as f:
        for line in f:
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.strip().split("=", 1)[1].strip("\"'")
    raise SystemExit("no GITHUB_PERSONAL_ACCESS_TOKEN found")


TOK = token()


def api(method, path, payload=None):
    url = f"https://api.github.com{path}"
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Authorization", f"Bearer {TOK}")
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("User-Agent", "muse-w4-lane")
    try:
        with urllib.request.urlopen(req, timeout=120) as r:
            return json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        body = e.read().decode()
        raise SystemExit(f"API {method} {path} -> {e.code}: {body[:500]}")


def main():
    args = sys.argv[1:]
    pr_title = pr_body = None
    pr_base = None
    rest = []
    i = 0
    while i < len(args):
        if args[i] == "--pr-title":
            pr_title = args[i + 1]; i += 2
        elif args[i] == "--pr-body":
            pr_body = args[i + 1]; i += 2
        elif args[i] == "--pr-base":
            pr_base = args[i + 1]; i += 2
        else:
            rest.append(args[i]); i += 1
    if len(rest) < 5:
        raise SystemExit(__doc__)
    repo, base_branch, new_branch, msg = rest[:4]
    specs = rest[4:]

    ref = api("GET", f"/repos/{OWNER}/{repo}/git/ref/heads/{base_branch}")
    base_commit = ref["object"]["sha"]
    commit = api("GET", f"/repos/{OWNER}/{repo}/git/commits/{base_commit}")
    base_tree = commit["tree"]["sha"]
    print(f"base {base_branch}@{base_commit[:8]} tree {base_tree[:8]}")

    entries = []
    for spec in specs:
        path, local = spec.split("=", 1)
        with open(os.path.expanduser(local), "rb") as f:
            raw = f.read()
        blob = api("POST", f"/repos/{OWNER}/{repo}/git/blobs",
                   {"content": base64.b64encode(raw).decode(),
                    "encoding": "base64"})
        entries.append({"path": path, "mode": "100644",
                        "type": "blob", "sha": blob["sha"]})
        print(f"  blob {path} ({len(raw)} bytes) -> {blob['sha'][:8]}")

    tree = api("POST", f"/repos/{OWNER}/{repo}/git/trees",
               {"base_tree": base_tree, "tree": entries})
    print(f"tree -> {tree['sha'][:8]}")
    new_commit = api("POST", f"/repos/{OWNER}/{repo}/git/commits",
                     {"message": msg, "tree": tree["sha"],
                      "parents": [base_commit]})
    print(f"commit -> {new_commit['sha'][:8]}")

    # Create or update the branch ref.
    try:
        api("POST", f"/repos/{OWNER}/{repo}/git/refs",
            {"ref": f"refs/heads/{new_branch}",
             "sha": new_commit["sha"]})
        print(f"branch {new_branch} created")
    except SystemExit as e:
        if "Reference already exists" in str(e):
            api("PATCH",
                f"/repos/{OWNER}/{repo}/git/refs/heads/{new_branch}",
                {"sha": new_commit["sha"], "force": True})
            print(f"branch {new_branch} force-updated")
        else:
            raise

    if pr_title:
        pr = api("POST", f"/repos/{OWNER}/{repo}/pulls",
                 {"title": pr_title, "head": new_branch,
                  "base": pr_base or base_branch,
                  "body": pr_body or ""})
        print(f"PR #{pr['number']}: {pr['html_url']}")


if __name__ == "__main__":
    main()
