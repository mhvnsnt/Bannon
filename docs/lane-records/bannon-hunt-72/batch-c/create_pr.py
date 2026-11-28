#!/usr/bin/env python3
"""Create the hunt-72 Batch C PR via the GitHub REST API.

Reads the PAT from ~/workspace/mpersona-scaffold/.env
(GITHUB_PERSONAL_ACCESS_TOKEN). Never prints the token.
Usage: python3 create_pr.py (after api_push.py).

Defensive: POST /pulls returns a dict (an earlier lane's script crashed
treating it as a list). If a PR already exists for the branch, prints the
existing PR instead of creating a duplicate.
"""
import json
import os
import re
import urllib.error
import urllib.request

WORKDIR = os.path.dirname(os.path.abspath(__file__))
BRANCH = "muse/hunt72-originals"
BASE = "muse/web-upgrade"


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


def main():
    token = load_token()
    with open(os.path.join(WORKDIR, "PR_BODY.md")) as f:
        body = f.read()
    title = body.splitlines()[0].lstrip("# ").strip()
    payload = json.dumps({
        "title": title,
        "head": BRANCH,
        "base": BASE,
        "body": body,
    }).encode()
    req = urllib.request.Request(
        "https://api.github.com/repos/mhvnsnt/Bannon/pulls",
        data=payload,
        headers={
            "Authorization": f"Bearer {token}",
            "Accept": "application/vnd.github+json",
            "Content-Type": "application/json",
            "User-Agent": "muse-hunt72-batchc",
        },
        method="POST",
    )
    try:
        with urllib.request.urlopen(req, timeout=120) as resp:
            pr = json.load(resp)
    except urllib.error.HTTPError as e:
        err = json.loads(e.read().decode() or "{}")
        errors = err.get("errors", [])
        if e.code == 422 and any("already exists" in str(x.get("message", ""))
                                 for x in errors):
            # find the existing PR for this branch
            q = urllib.request.Request(
                "https://api.github.com/repos/mhvnsnt/Bannon/pulls"
                f"?head=mhvnsnt:{BRANCH}&state=open",
                headers={"Authorization": f"Bearer {token}",
                         "Accept": "application/vnd.github+json",
                         "User-Agent": "muse-hunt72-batchc"})
            with urllib.request.urlopen(q, timeout=120) as resp:
                existing = json.load(resp)
            if existing:
                pr = existing[0]
                print("PR already exists for this branch:")
            else:
                raise SystemExit(f"422 but no open PR found: {err}")
        else:
            raise SystemExit(f"PR create failed ({e.code}): {err}")
    assert isinstance(pr, dict), f"unexpected PR response: {type(pr)}"
    print("PR number:", pr["number"])
    print("PR URL:", pr["html_url"])
    print("State:", pr["state"], "| mergeable:", pr.get("mergeable"))
    print("Head SHA:", pr["head"]["sha"])


if __name__ == "__main__":
    main()
