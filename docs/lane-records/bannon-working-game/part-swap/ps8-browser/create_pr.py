#!/usr/bin/env python3
"""Create the PS-6 hair-chain copy + graft-guard PR via the GitHub REST API (gh api).

Usage: python3 create_pr.py (after api_push.py).
Prereq: GH_TOKEN env set. Never prints the token.
Base: main (web-upgrade was merged into main and deleted in sweep 5).
"""
import json
import os
import subprocess
import sys

WORKDIR = os.path.dirname(os.path.abspath(__file__))
TOKEN_ENV = "GH_" + "TOKEN"


def main():
    if not os.environ.get(TOKEN_ENV):
        print("GH_TOKEN not set — export it from the .env first", file=sys.stderr)
        sys.exit(1)
    with open(os.path.join(WORKDIR, "PR_BODY.md")) as f:
        body = f.read()
    title = body.splitlines()[0].lstrip("# ").strip()
    payload = {
        "title": title,
        "head": "muse/partswap-ps6-hair",
        "base": "main",
        "body": body,
    }
    r = subprocess.run(
        ["gh", "api", "/repos/mhvnsnt/Bannon/pulls", "--method", "POST",
         "--input", "-"],
        input=json.dumps(payload), capture_output=True, text=True, timeout=120)
    if r.returncode != 0:
        print(f"PR create FAILED:\n{r.stderr[:2000]}", file=sys.stderr)
        sys.exit(1)
    pr = json.loads(r.stdout)
    print("PR number:", pr["number"])
    print("PR URL:", pr["html_url"])
    print("State:", pr["state"], "| mergeable:", pr.get("mergeable"))
    print("Head SHA:", pr["head"]["sha"])


if __name__ == "__main__":
    main()
