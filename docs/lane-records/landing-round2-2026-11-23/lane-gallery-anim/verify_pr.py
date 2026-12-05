#!/usr/bin/env python3
"""Verify a landed branch via the compare API (base...head), checking every
expected file's blob SHA against locally computed git blob SHAs.

Usage: verify_pr.py <base_sha> <head_sha> <dest-prefix ...>
  e.g. verify_pr.py b7b60a185c <head> docs/gallery/
Reads gitshas.json from this lane's workdir. NEVER prints the token.
"""
import json, os, sys, urllib.request, urllib.error

def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("token not found")

TOKEN = load_token()
API = "https://api.github.com"
WORK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-gallery-anim")

def api(path):
    req = urllib.request.Request(API + path, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round2-verify",
    })
    with urllib.request.urlopen(req, timeout=120) as resp:
        return json.load(resp)

def main():
    if sys.argv[1] == "pr":
        # verify_pr.py pr <number> <prefix ...> — via the PR files endpoint
        # (compare API caps its files array at 300/page and does not paginate
        # it reliably; the PR files endpoint paginates cleanly to 793).
        pr_number, prefixes = sys.argv[2], sys.argv[3:]
        expected = {d: s for d, s in json.load(open(os.path.join(WORK, "gitshas.json"))).items()
                    if any(d.startswith(p) for p in prefixes)}
        print(f"expected files under {prefixes}: {len(expected)}")
        got = {}
        page = 1
        while True:
            fl = api(f"/repos/mhvnsnt/Bannon/pulls/{pr_number}/files?per_page=100&page={page}")
            if not fl:
                break
            for x in fl:
                got[x["filename"]] = (x["status"], x.get("sha"))
            page += 1
        print(f"PR files endpoint returned {len(got)} files")
        return check(expected, got)
    base, head, prefixes = sys.argv[1], sys.argv[2], sys.argv[3:]
    expected = {d: s for d, s in json.load(open(os.path.join(WORK, "gitshas.json"))).items()
                if any(d.startswith(p) for p in prefixes)}
    print(f"expected files under {prefixes}: {len(expected)}")
    # compare API, paginated (files capped per page)
    got = {}
    page = 1
    while True:
        d = api(f"/repos/mhvnsnt/Bannon/compare/{base}...{head}?per_page=300&page={page}")
        files = d.get("files", [])
        if not files:
            break
        for x in files:
            got[x["filename"]] = (x["status"], x.get("sha"))
        if len(files) < 300:
            break
        page += 1
    print(f"compare returned {len(got)} files, ahead_by={d.get('ahead_by')}, "
          f"total_commits={d.get('total_commits')}, status={d.get('status')}")
    return check(expected, got)

def check(expected, got):
    missing, mismatch, wrong_status = [], [], []
    for dest, sha in expected.items():
        if dest not in got:
            missing.append(dest)
        else:
            st, gsha = got[dest]
            if st != "added":
                wrong_status.append((dest, st))
            if gsha != sha:
                mismatch.append((dest, sha, gsha))
    extra = [p for p in got if p not in expected]
    print(f"OK (added, blob SHA match): {len(expected) - len(missing) - len(mismatch) - len(wrong_status)}")
    print(f"missing from compare: {len(missing)}")
    for m in missing[:20]:
        print("  MISSING", m)
    print(f"blob SHA mismatches: {len(mismatch)}")
    for m in mismatch[:20]:
        print("  MISMATCH", m)
    print(f"non-added status: {len(wrong_status)}")
    for m in wrong_status[:20]:
        print("  STATUS", m)
    print(f"extra files in compare (not in expected set): {len(extra)}")
    for m in extra[:20]:
        print("  EXTRA", m, got[m])
    sys.exit(1 if (missing or mismatch or wrong_status or extra) else 0)

if __name__ == "__main__":
    main()
