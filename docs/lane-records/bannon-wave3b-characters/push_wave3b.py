#!/usr/bin/env python3
"""Push wave 3b characters PR via the Git Data API.

Branch muse/wave3b-characters vs muse/web-upgrade @ e49bde1b.
Mars approved proceeding past the execution-risk flag 2026-11-21 ~17:00.
NO-SPARSE-COMMIT: tree built on the base tree SHA; blob SHAs verified
locally (git blob hash) and on origin before the PR is opened.
"""
import hashlib
import json
import re
import sys
import time
import urllib.request
import urllib.error

REPO = "mhvnsnt/Bannon"
BASE_SHA = "e49bde1b17cf4fcac0ad8fd3776166ec09394d77"
BRANCH = "muse/wave3b-characters"
BASE_BRANCH = "muse/web-upgrade"
API = "https://api.github.com"

# (repo path, local file)
FILES = [
    ("docs/characters/wave3b/chyna.md", "characters/chyna.md"),
    ("docs/characters/wave3b/the-matador.md", "characters/the-matador.md"),
    ("docs/characters/wave3b/kiko-tanaka.md", "characters/kiko-tanaka.md"),
    ("docs/characters/wave3b/the-titan.md", "characters/the-titan.md"),
    ("docs/characters/wave3b/the-animal.md", "characters/the-animal.md"),
    ("docs/characters/wave3b/mokk-gnarly.md", "characters/mokk-gnarly.md"),
    ("docs/characters/wave3b/sam-kennedy.md", "characters/sam-kennedy.md"),
    ("docs/characters/wave3b/sombra-negra.md", "characters/sombra-negra.md"),
    ("docs/characters/wave3b/the-aerialist.md", "characters/the-aerialist.md"),
    ("docs/characters/wave3b/WAVE3B_CHARACTERS.md", "WAVE3B_CHARACTERS.md"),
    ("assets/moves/moveset_sources.json", "merged_moveset_sources.json"),
    ("tools/moves/build_moveset_sources.py", "extended_build_moveset_sources.py"),
]

COMMIT_MESSAGE = """Wave 3b full character treatment — all ten wrestlers

Canon character, numbers, astrology, bio + moveset from real game data
for all ten wave-3b wrestlers (docs/characters/wave3b/). Registry gains
8 wrestlers / 12 movesets / 217 moves in assets/moves/moveset_sources.json
(2K26 + AKI data-only, clip: null + clip_status); build_moveset_sources.py
carries the WAVE3B table so regeneration reproduces the merge, and
merge_roster skips wave-3b keys. Chyna's canon name is Mars's call (not
invented). The Animal's moveset + Ospreay half + Matt/Shane finishers are
owed (no source data) — flagged, not faked. roster_movesets.json untouched."""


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
    # 1. Base commit + tree
    base = api("GET", f"/repos/{REPO}/git/commits/{BASE_SHA}")
    base_tree = base["tree"]["sha"]
    print(f"base commit {BASE_SHA[:8]} tree {base_tree[:8]}")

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
                  "parents": [BASE_SHA]})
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
             {"title": "Wave 3b full character treatment — all ten wrestlers",
              "head": BRANCH, "base": BASE_BRANCH, "body": body})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print(f"  state={pr['state']} mergeable={pr.get('mergeable')} "
          f"mergeable_state={pr.get('mergeable_state')} head={pr['head']['sha'][:8]}")
    print(f"  additions={pr.get('additions')} deletions={pr.get('deletions')} "
          f"changed_files={pr.get('changed_files')}")

    with open("PUSH_RECORD.json", "w", encoding="utf-8") as f:
        json.dump({"branch": BRANCH, "base": BASE_BRANCH, "base_sha": BASE_SHA,
                   "tree_sha": tree["sha"], "commit_sha": commit["sha"],
                   "pr_number": pr["number"], "pr_url": pr["html_url"],
                   "mergeable": pr.get("mergeable"),
                   "mergeable_state": pr.get("mergeable_state"),
                   "files": [e["path"] for e in entries]}, f, indent=1)
    print("record written to PUSH_RECORD.json")


if __name__ == "__main__":
    main()
