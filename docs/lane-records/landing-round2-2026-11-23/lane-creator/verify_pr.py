#!/usr/bin/env python3
"""Verify a landing PR: paginated PR files endpoint (NOT compare API),
each file's blob SHA vs gitshas.json; report PR state + counts.
Usage: verify_pr.py <pr_number> <group-prefix>  (group-prefix: g1/g2/g3;
matches batch filenames to select the expected dest set)."""
import json
import os
import sys
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.expanduser("~/workspace/landing-round2-2026-11-23")
sys.path.insert(0, ROOT)
from gh_check import req, TOKEN  # noqa: E402

API = "https://api.github.com"
REPO = "mhvnsnt/Bannon"


def req_pages(path):
    out = []
    url = API + path
    while url:
        r = urllib.request.Request(url, headers={
            "Authorization": f"Bearer {TOKEN}",
            "Accept": "application/vnd.github+json",
            "User-Agent": "landing-round2-verify",
        })
        with urllib.request.urlopen(r, timeout=120) as resp:
            out.extend(json.load(resp))
            link = resp.headers.get("Link", "")
        nxt = None
        for part in link.split(","):
            if 'rel="next"' in part:
                nxt = part.split(";")[0].strip().strip("<>")
        url = nxt
    return out


def main():
    pr = int(sys.argv[1])
    prefix = sys.argv[2]
    gitshas = json.load(open(os.path.join(HERE, "gitshas.json")))
    batches = json.load(open(os.path.join(HERE, "batches.json")))[prefix]
    expected = {}
    for b in batches:
        for line in open(b):
            src, dest, size = line.rstrip("\n").split("\t")
            expected[dest] = gitshas[dest]
    print(f"PR #{pr} group {prefix}: expected {len(expected)} files")

    p = req(f"/repos/{REPO}/pulls/{pr}")
    print(f"state={p['state']} draft={p['draft']} mergeable={p.get('mergeable')} "
          f"head={p['head']['sha']} base={p['base']['ref']}@{p['base']['sha'][:10]} "
          f"files(api)={p.get('changed_files')} +{p.get('additions')}/-{p.get('deletions')}")

    files = req_pages(f"/repos/{REPO}/pulls/{pr}/files?per_page=100")
    print(f"PR files endpoint returned {len(files)} files")
    ok = bad = missing = extra = 0
    for f in files:
        fn, sha, st = f["filename"], f["sha"], f["status"]
        if fn not in expected:
            print("  EXTRA:", fn, st)
            extra += 1
        elif expected[fn] != sha:
            print("  SHA MISMATCH:", fn, "expected", expected[fn][:10],
                  "got", sha[:10])
            bad += 1
        elif st != "added":
            print("  NOT-ADDED:", fn, st)
            bad += 1
        else:
            ok += 1
    seen = {f["filename"] for f in files}
    for fn in expected:
        if fn not in seen:
            print("  MISSING FROM PR:", fn)
            missing += 1
    print(f"RESULT PR #{pr}: ok={ok} bad={bad} missing={missing} extra={extra}")
    sys.exit(0 if (bad == 0 and missing == 0 and extra == 0
                   and ok == len(expected)) else 1)


main()
