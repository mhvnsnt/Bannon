#!/usr/bin/env python3
"""Push the moveset-index gap fix via the Git Data API.

Branch muse/moveset-index-gap vs muse/web-upgrade, STACKED on
muse/movesets-2k26-first (PR #278's branch, head e99d71ec) — the index
file does not exist on web-upgrade yet (#278 still open), so branching
from web-upgrade would duplicate-add the file and guarantee a conflict
with #278. Stacked: if #278 merges first, this PR's diff vs
web-upgrade is exactly the 4 new entries; if this merges first, it
supersedes #278 (same 6 files + the fix).

1 file changed: assets/moves/moveset_2k26_index.json (33 -> 37 chars,
51 -> 55 charIds). NO-SPARSE-COMMIT: tree built on the base tree SHA;
blob SHA verified locally (git blob hash) and on origin before the PR
is opened.
"""
import hashlib
import json
import sys
import time
import urllib.request
import urllib.error

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/moveset-index-gap"
STACK_BASE = "muse/movesets-2k26-first"  # PR #278's branch (the file lives here)
PR_BASE = "muse/web-upgrade"
API = "https://api.github.com"
LOCAL = "/home/hatch/workspace/bannon-index-gap/moveset_2k26_index.json"
REPO_PATH = "assets/moves/moveset_2k26_index.json"

COMMIT_MESSAGE = """2K26 moveset index — add the 4 missing fill-209 entries

The index covered only 2 of the 6 distinct 2K26 charIds in the 209
(1117 via Kiko Tanaka, 337 via Vader). The other four have verified
movesets per moveset_209_2k26.json but no index entry:

- shinsuke-nakamura — charId 630 — 248 slots / 79 curated
- akira (Akira Tozawa) — charId 707 — 263 / 77
- jamal — charId 1301 — 261 / 76
- d-lo-brown — charId 1328 — 269 / 76

All numbers from the 673-moveset CharMoveSetDataTable.jsfb decode
(roster-2k26.json), cross-checked against moveset_209_2k26.json;
names verbatim from the stock-audit inventory (PR #234); signature
evidence from moveset-variants 2k26-mapping.json. Keys are the 209
slugs so build_moveset_priority.py re-runs reproduce the priority
file semantically identical (verified: 294 chars, same counts, same
values — no duplicates). Format unchanged (indent=1 + trailing
newline; the original file round-trips byte-identical). Counts
33 -> 37 characters, 51 -> 55 charIds. moveset_priority.json
untouched (2K26-first ordering already wired)."""


def get_token():
    with open("/home/hatch/workspace/mpersona-scaffold/.env") as f:
        for line in f:
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip("\"'").strip()
    raise SystemExit("TOKEN MISSING")


TOKEN = get_token()


def api(method, path, payload=None, retries=2):
    url = API + path
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    for attempt in range(retries + 1):
        req = urllib.request.Request(url, data=data, method=method)
        req.add_header("Authorization", "Bearer " + TOKEN)
        req.add_header("Accept", "application/vnd.github+json")
        if data is not None:
            req.add_header("Content-Type", "application/json")
        try:
            with urllib.request.urlopen(req, timeout=120) as r:
                return json.loads(r.read().decode("utf-8"))
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", "replace")
            if e.code in (408, 502, 503) and attempt < retries:
                print(f"  transient HTTP {e.code} on {method} {path}, retrying...")
                time.sleep(5)
                continue
            raise SystemExit(f"HTTP {e.code} on {method} {path}: {body[:500]}")


def git_blob_sha(content_bytes):
    h = hashlib.sha1()
    h.update(f"blob {len(content_bytes)}\0".encode("ascii"))
    h.update(content_bytes)
    return h.hexdigest()


def main():
    # 0. Fetch the CURRENT stack-base head (must be #278's head).
    base_branch = api("GET", f"/repos/{REPO}/branches/{STACK_BASE}")
    base_sha = base_branch["commit"]["sha"]
    print(f"stack base {STACK_BASE} head {base_sha}")
    assert base_sha == "e99d71ec3a2d139abf7357d6b7e536434345f4e3", (
        f"#278 branch moved! head is {base_sha}, expected e99d71ec — STOP, re-check")

    # 0b. Confirm #278 is still open (if it merged, this stack is wrong).
    pr278 = api("GET", f"/repos/{REPO}/pulls/278")
    assert pr278["state"] == "open" and not pr278["merged"], (
        f"PR #278 is {pr278['state']}/merged={pr278['merged']} — STOP, re-check")
    print("PR #278 still open, unmerged — stack is correct")

    # 1. Base commit + tree
    base = api("GET", f"/repos/{REPO}/git/commits/{base_sha}")
    base_tree = base["tree"]["sha"]
    print(f"base commit {base_sha[:8]} tree {base_tree[:8]}")

    # 2. Create blob (verify SHA locally first)
    content = open(LOCAL, "rb").read()
    expected = git_blob_sha(content)
    blob = api("POST", f"/repos/{REPO}/git/blobs",
               {"content": content.decode("utf-8"), "encoding": "utf-8"})
    assert blob["sha"] == expected, (
        f"blob SHA mismatch: api {blob['sha']} vs local {expected}")
    print(f"  blob {REPO_PATH} {blob['sha'][:8]} ({len(content)} B) VERIFIED")

    # 3. Create tree on the base tree (single-file edit)
    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": base_tree, "tree": [
                   {"path": REPO_PATH, "mode": "100644",
                    "type": "blob", "sha": blob["sha"]}]})
    print(f"tree {tree['sha']}")

    # 4. Create commit
    commit = api("POST", f"/repos/{REPO}/git/commits",
                 {"message": COMMIT_MESSAGE, "tree": tree["sha"],
                  "parents": [base_sha]})
    print(f"commit {commit['sha']}")

    # 5. Create branch ref
    ref = api("POST", f"/repos/{REPO}/git/refs",
              {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]})
    print(f"ref {ref['ref']} -> {ref['object']['sha'][:8]}")

    # 6. Verify branch tree SHA + blob SHA on origin
    br = api("GET", f"/repos/{REPO}/branches/{BRANCH}")
    assert br["commit"]["sha"] == commit["sha"], "branch head mismatch"
    br_commit = api("GET", f"/repos/{REPO}/git/commits/{commit['sha']}")
    assert br_commit["tree"]["sha"] == tree["sha"], "branch tree SHA mismatch"
    print(f"branch tree SHA matches created tree: {tree['sha'][:8]}")
    info = api("GET", f"/repos/{REPO}/contents/{REPO_PATH}?ref={BRANCH}")
    assert info["sha"] == expected, "origin blob mismatch"
    print("blob verified on origin via contents API")

    # 7. Open the PR
    body = open("/home/hatch/workspace/bannon-index-gap/pr-body.md",
                encoding="utf-8").read()
    pr = api("POST", f"/repos/{REPO}/pulls",
             {"title": "2K26 moveset index — add the 4 missing fill-209 entries (630/707/1301/1328)",
              "head": BRANCH, "base": PR_BASE, "body": body})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print(f"  state={pr['state']} mergeable={pr.get('mergeable')} "
          f"mergeable_state={pr.get('mergeable_state')} head={pr['head']['sha'][:8]}")
    print(f"  additions={pr.get('additions')} deletions={pr.get('deletions')} "
          f"changed_files={pr.get('changed_files')}")

    with open("/home/hatch/workspace/bannon-index-gap/PUSH_RECORD.json",
              "w", encoding="utf-8") as f:
        json.dump({"branch": BRANCH, "stack_base": STACK_BASE,
                   "stack_base_sha": base_sha, "pr_base": PR_BASE,
                   "tree_sha": tree["sha"], "commit_sha": commit["sha"],
                   "blob_sha": blob["sha"],
                   "pr_number": pr["number"], "pr_url": pr["html_url"],
                   "mergeable": pr.get("mergeable"),
                   "mergeable_state": pr.get("mergeable_state"),
                   "files": [REPO_PATH]}, f, indent=1)
    print("record written to PUSH_RECORD.json")


if __name__ == "__main__":
    main()
