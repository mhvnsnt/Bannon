#!/usr/bin/env python3
"""Create the JOEMASHUPS PR via the GitHub REST API.

Reads the PAT from ~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN).
Never prints the token. Usage: python3 create_pr.py
"""
import json
import os
import re
import urllib.request

WORKDIR = os.path.expanduser("~/workspace/joemashups-wireup")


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
        "head": "muse/joemashups-2k26",
        "base": "muse/web-upgrade",
        "body": body,
    }).encode()
    req = urllib.request.Request(
        "https://api.github.com/repos/mhvnsnt/Bannon/pulls",
        data=payload,
        headers={
            "Authorization": f"Bearer {token}",
            "Accept": "application/vnd.github+json",
            "Content-Type": "application/json",
            "User-Agent": "muse-joemashups-lane",
        },
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=120) as resp:
        pr = json.load(resp)
    print("PR number:", pr["number"])
    print("PR URL:", pr["html_url"])
    print("State:", pr["state"], "| mergeable:", pr.get("mergeable"))
    print("Head SHA:", pr["head"]["sha"])
    print("Files will be verified separately via the API.")


if __name__ == "__main__":
    main()
