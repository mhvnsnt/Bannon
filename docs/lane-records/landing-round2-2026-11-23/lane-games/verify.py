#!/usr/bin/env python3
"""L4 games lane: verify a landed PR via the PAGINATED PR files endpoint,
checking every expected file's blob SHA against locally computed git blob SHAs.
Usage: verify.py <letter> <pr-number>
Reads gitshas-<letter>.json. Also reports PR state (open/merged, mergeable,
draft) and branch head. Token never printed."""
import json
import os
import sys
import urllib.request

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))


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
WORK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-games")
REPOS = {"A": "mhvnsnt/Bannon", "B": "mhvnsnt/western-heart",
         "C": "mhvnsnt/Bannon", "D": "mhvnsnt/Bannon"}
BRANCHES = {"A": "muse/land-games-a-r2", "B": "muse/land-games-b-r2",
            "C": "muse/land-games-c-r2", "D": "muse/land-games-d-r2"}


def api(path):
    req = urllib.request.Request(API + path, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round2-verify",
    })
    with urllib.request.urlopen(req, timeout=120) as resp:
        return json.load(resp)


def main():
    letter, pr_number = sys.argv[1].upper(), sys.argv[2]
    repo = REPOS[letter]
    expected = json.load(open(os.path.join(WORK, f"gitshas-{letter.lower()}.json")))
    # D's VERSION.md is a modification; A/B's updates too — allowed statuses:
    allowed = {"added", "modified"}
    print(f"expected files: {len(expected)}")
    got = {}
    page = 1
    while True:
        fl = api(f"/repos/{repo}/pulls/{pr_number}/files?per_page=100&page={page}")
        if not fl:
            break
        for x in fl:
            got[x["filename"]] = (x["status"], x.get("sha"))
        page += 1
    print(f"PR files endpoint returned {len(got)} files over {page - 1} pages")
    missing, mismatch, wrong_status = [], [], []
    for dest, sha in expected.items():
        if dest not in got:
            missing.append(dest)
        else:
            st, gsha = got[dest]
            if st not in allowed:
                wrong_status.append((dest, st))
            if gsha != sha:
                mismatch.append((dest, sha, gsha))
    extra = [p for p in got if p not in expected]
    ok = len(expected) - len(missing) - len(mismatch) - len(wrong_status)
    print(f"OK (blob SHA match): {ok}/{len(expected)}")
    print(f"missing: {len(missing)}")
    for m in missing[:20]:
        print("  MISSING", m)
    print(f"blob SHA mismatches: {len(mismatch)}")
    for m in mismatch[:20]:
        print("  MISMATCH", m)
    print(f"unexpected status: {len(wrong_status)}")
    for m in wrong_status[:20]:
        print("  STATUS", m)
    print(f"extra files in PR (not expected): {len(extra)}")
    for m in extra[:20]:
        print("  EXTRA", m, got[m])
    pr = api(f"/repos/{repo}/pulls/{pr_number}")
    br = api(f"/repos/{repo}/branches/{BRANCHES[letter]}")
    print(f"PR #{pr_number}: state={pr['state']} merged={pr['merged']} "
          f"mergeable={pr.get('mergeable')} mergeable_state={pr.get('mergeable_state')} "
          f"draft={pr['draft']} commits={pr['commits']} "
          f"+{pr['additions']}/-{pr['deletions']}")
    print(f"branch head: {br['commit']['sha']}")
    print(f"base: {pr['base']['ref']} @ {pr['base']['sha']}")
    out = {"pr": int(pr_number), "expected": len(expected), "ok": ok,
           "missing": missing, "mismatch": mismatch, "wrong_status": wrong_status,
           "extra": extra, "state": pr["state"], "merged": pr["merged"],
           "mergeable": pr.get("mergeable"), "mergeable_state": pr.get("mergeable_state"),
           "draft": pr["draft"], "commits": pr["commits"],
           "additions": pr["additions"], "deletions": pr["deletions"],
           "head": br["commit"]["sha"], "base_ref": pr["base"]["ref"],
           "base_sha": pr["base"]["sha"]}
    with open(os.path.join(WORK, f"verify-{letter.lower()}.json"), "w") as f:
        json.dump(out, f, indent=1)
    sys.exit(1 if (missing or mismatch or wrong_status or extra) else 0)


if __name__ == "__main__":
    main()
