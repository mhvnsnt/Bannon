#!/usr/bin/env python3
"""Preview-clips lane verification (READ-ONLY).
Primary: fetch the destination subtree arcade/moveset/data/previews/ recursively
from the branch head and compare every blob SHA against locally computed git
blob SHAs (4,831 files). Secondary: paginated PR files endpoint (caps at 3,000).
Also reports PR state. Token never printed.
Usage: verify_clips.py [pr_number]  (pr_number optional; finds PR by head branch)
"""
import hashlib
import json
import os
import sys

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/hunts-docs"))
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from fetch_trees import fetch_subtree  # noqa: E402
from gh_check import req  # noqa: E402

WORK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-clips")
KIT = os.path.expanduser("~/workspace/disk-cleanup-round2/lane-b-local/preview-clips-kit")
REPO = "mhvnsnt/Bannon"
BRANCH = "muse/preview-clips-bank"
BASE = "muse/wrestling-arcade"
DEST = "arcade/moveset/data/previews"
GITSHA_PATH = os.path.join(WORK, "gitshas-clips.json")


def git_blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(f"blob {size}\0".encode())
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def load_expected():
    if os.path.isfile(GITSHA_PATH):
        d = json.load(open(GITSHA_PATH))
        print(f"expected SHAs loaded from cache: {len(d)}", flush=True)
        return d
    expected = {}
    for b in range(1, 14):
        with open(os.path.join(KIT, f"batch-manifests/b{b:02d}.tsv")) as f:
            for line in f:
                line = line.rstrip("\n")
                if not line:
                    continue
                src, dest = line.split("\t")[:2]
                expected[dest] = git_blob_sha(src)
    json.dump(expected, open(GITSHA_PATH, "w"), indent=0, sort_keys=True)
    print(f"expected SHAs computed + cached: {len(expected)}", flush=True)
    return expected


def main():
    pr_number = int(sys.argv[1]) if len(sys.argv) > 1 else None
    expected = load_expected()
    assert len(expected) == 4831, f"expected {len(expected)} != 4831"

    b = req(f"/repos/{REPO}/branches/{BRANCH}")
    head = b["commit"]["sha"]
    print(f"branch {BRANCH} head: {head}", flush=True)

    store = {"trees": {}}
    roots = {}
    fetch_subtree(REPO, BRANCH, DEST, "previews", store["trees"], roots)
    t = store["trees"]["previews"]
    assert t.get("exists"), "destination subtree MISSING on branch"
    assert not t.get("truncated"), "subtree fetch TRUNCATED"
    branch_files = t["files"]
    print(f"branch subtree blobs: {len(branch_files)}", flush=True)

    missing, mismatch, extra = [], [], []
    for dest, sha in sorted(expected.items()):
        if dest not in branch_files:
            missing.append(dest)
        elif branch_files[dest] != sha:
            mismatch.append((dest, sha, branch_files[dest]))
    for dest in branch_files:
        if dest not in expected:
            extra.append(dest)
    ok = len(expected) - len(missing) - len(mismatch)
    print(f"SUBTREE VERIFY: {ok}/4831 match, {len(missing)} missing, "
          f"{len(mismatch)} mismatch, {len(extra)} extra", flush=True)
    for d in missing[:10]:
        print(f"  MISSING: {d}", flush=True)
    for d, want, got in mismatch[:10]:
        print(f"  MISMATCH: {d} want {want[:10]} got {got[:10]}", flush=True)
    for d in extra[:10]:
        print(f"  EXTRA: {d}", flush=True)

    # PR state + files endpoint (caps at 3,000).
    if pr_number is None:
        prs = req(f"/repos/{REPO}/pulls?state=open&head=mhvnsnt:{BRANCH}&per_page=5")
        if prs:
            pr_number = prs[0]["number"]
    if pr_number:
        pr = req(f"/repos/{REPO}/pulls/{pr_number}")
        print(f"PR #{pr_number}: state={pr['state']} merged={pr.get('merged')} "
              f"mergeable={pr.get('mergeable')} mergeable_state={pr.get('mergeable_state')} "
              f"base={pr['base']['ref']} head={pr['head']['ref']} "
              f"commits={pr['commits']} changed_files={pr.get('changed_files')} "
              f"+{pr['additions']}/-{pr['deletions']}", flush=True)
        n, added, modified, deleted, bad = 0, 0, 0, 0, []
        page = 1
        while True:
            fl = req(f"/repos/{REPO}/pulls/{pr_number}/files?per_page=100&page={page}")
            if not fl:
                break
            for x in fl:
                n += 1
                if x["status"] == "added":
                    added += 1
                elif x["status"] == "modified":
                    modified += 1
                elif x["status"] == "removed":
                    deleted += 1
                if x["filename"] not in expected:
                    bad.append(("extra", x["filename"]))
                elif x.get("sha") and x["sha"] != expected[x["filename"]]:
                    bad.append(("sha-mismatch", x["filename"]))
            page += 1
        print(f"PR FILES ENDPOINT: {n} returned (cap 3000), {added} added, "
              f"{modified} modified, {deleted} deleted, {len(bad)} bad", flush=True)
        for kind, fn in bad[:10]:
            print(f"  BAD {kind}: {fn}", flush=True)
    else:
        print("No open PR found for head branch.", flush=True)

    result = {"head": head, "subtree_ok": ok, "missing": len(missing),
              "mismatch": len(mismatch), "extra": len(extra),
              "subtree_total": len(branch_files)}
    json.dump(result, open(os.path.join(WORK, "verify-clips.json"), "w"), indent=2)
    print("RESULT:", json.dumps(result), flush=True)


if __name__ == "__main__":
    main()
