#!/usr/bin/env python3
"""Push the 2K26-first movesets PR via the Git Data API.

Branch muse/movesets-2k26-first vs muse/web-upgrade (head fetched live).
6 NEW files only — no edits, no conflicts with in-flight PRs.
NO-SPARSE-COMMIT: tree built on the base tree SHA; blob SHAs verified
locally (git blob hash) and on origin before the PR is opened.
"""
import hashlib
import json
import sys
import time
import urllib.request
import urllib.error

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/movesets-2k26-first"
BASE_BRANCH = "muse/web-upgrade"
API = "https://api.github.com"

# (repo path, local file)
FILES = [
    ("assets/moves/moveset_2k26_index.json", "pr/assets/moves/moveset_2k26_index.json"),
    ("assets/moves/moveset_209_2k26.json", "pr/assets/moves/moveset_209_2k26.json"),
    ("assets/moves/moveset_priority.json", "pr/assets/moves/moveset_priority.json"),
    ("tools/moves/build_moveset_priority.py", "pr/tools/moves/build_moveset_priority.py"),
    ("docs/moves/MOVESET_SWITCHING.md", "pr/docs/moves/MOVESET_SWITCHING.md"),
    ("docs/moves/MOVESET_2K26_FIRST_REPORT.md", "pr/docs/moves/MOVESET_2K26_FIRST_REPORT.md"),
]

COMMIT_MESSAGE = """2K26-first movesets — 33 verified, 294 characters ordered

Mars 2026-11-21 ~17:20 + refinement ~17:27: 2K26 moves at the forefront
for WWE/2K persons; other games' characters keep their own movesets
fully; other games' moves are switchable alternatives (select /
pre-match / editor, NOT mid-match); hand-tooled/procedural moves last
(legacy). New files only — the registry is untouched so this cannot
conflict with PR #275.

moveset_2k26_index.json: 33 characters / 51 charIds with VERIFIED 2K26
movesets (CharMoveSetDataTable.jsfb, 673-moveset decode; slots assigned
+ curated-109 fill + provenance per charId). Titan split applied (Abyss
1347 + Khali 419 standalone; Titan has no 2K26 moveset). Canon audit
reflected: Cain cleared (book hybrid), Aerialist/Finxsse/Algorithm
flagged under_audit (Logan Paul 960 + Austin Theory 917 verified).
moveset_209_2k26.json: all 209 fill wrestlers (7 in 2K26, 44 verified
not in, 158 unchecked). moveset_priority.json: per-character source
priority for 294 characters (39 wwe_2k-first, 3 wwe_2k_legacy, 211
other-game-first, 20 original-first, 21 unclassified); the generator
reproduces it byte-identical. Slots are NEVER renumbered (109 curated
on 358 underlying). Docs: switch interface for the creator UI + audit
report. Honest limits: no 66MB library landing, no move pins, 158
unchecked + 21 unclassified guessed for nobody."""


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
    # 0. Fetch the CURRENT base head (the merge coordinator is merging).
    base_branch = api("GET", f"/repos/{REPO}/branches/{BASE_BRANCH}")
    base_sha = base_branch["commit"]["sha"]
    print(f"base {BASE_BRANCH} head {base_sha}")

    # 1. Base commit + tree
    base = api("GET", f"/repos/{REPO}/git/commits/{base_sha}")
    base_tree = base["tree"]["sha"]
    print(f"base commit {base_sha[:8]} tree {base_tree[:8]}")

    # 2. Create blobs (verify SHA locally first)
    entries = []
    for repo_path, local in FILES:
        content = open(local, "rb").read()
        expected = git_blob_sha(content)
        blob = api("POST", f"/repos/{REPO}/git/blobs",
                   {"content": content.decode("utf-8"), "encoding": "utf-8"})
        assert blob["sha"] == expected, (
            f"blob SHA mismatch for {repo_path}: api {blob['sha']} vs local {expected}")
        entries.append({"path": repo_path, "mode": "100644",
                        "type": "blob", "sha": blob["sha"]})
        print(f"  blob {repo_path} {blob['sha'][:8]} ({len(content)} B) VERIFIED")

    # 3. Create tree on the base tree
    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": base_tree, "tree": entries})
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

    # 6. Verify branch tree SHA + blob SHAs on origin
    br = api("GET", f"/repos/{REPO}/branches/{BRANCH}")
    assert br["commit"]["sha"] == commit["sha"], "branch head mismatch"
    br_commit = api("GET", f"/repos/{REPO}/git/commits/{commit['sha']}")
    assert br_commit["tree"]["sha"] == tree["sha"], "branch tree SHA mismatch"
    print(f"branch tree SHA matches created tree: {tree['sha'][:8]}")
    for repo_path, local in FILES:
        content = open(local, "rb").read()
        expected = git_blob_sha(content)
        info = api("GET", f"/repos/{REPO}/contents/{repo_path}?ref={BRANCH}")
        assert info["sha"] == expected, f"origin blob mismatch for {repo_path}"
    print(f"all {len(FILES)} blobs verified on origin via contents API")

    # 7. Open the PR
    body = open("pr-body.md", encoding="utf-8").read()
    pr = api("POST", f"/repos/{REPO}/pulls",
             {"title": "2K26-first movesets — 33 verified, 294 characters ordered",
              "head": BRANCH, "base": BASE_BRANCH, "body": body})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print(f"  state={pr['state']} mergeable={pr.get('mergeable')} "
          f"mergeable_state={pr.get('mergeable_state')} head={pr['head']['sha'][:8]}")
    print(f"  additions={pr.get('additions')} deletions={pr.get('deletions')} "
          f"changed_files={pr.get('changed_files')}")

    with open("PUSH_RECORD.json", "w", encoding="utf-8") as f:
        json.dump({"branch": BRANCH, "base": BASE_BRANCH, "base_sha": base_sha,
                   "tree_sha": tree["sha"], "commit_sha": commit["sha"],
                   "pr_number": pr["number"], "pr_url": pr["html_url"],
                   "mergeable": pr.get("mergeable"),
                   "mergeable_state": pr.get("mergeable_state"),
                   "files": [e["path"] for e in entries]}, f, indent=1)
    print("record written to PUSH_RECORD.json")


if __name__ == "__main__":
    main()
