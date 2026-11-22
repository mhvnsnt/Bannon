#!/usr/bin/env python3
"""Push the DLC + persona movesets PR via the Git Data API.

Branch muse/dlc-movesets-index vs muse/web-upgrade (head fetched live).
3 NEW files only — no edits, no conflicts with in-flight PRs.
NO-SPARSE-COMMIT: tree built on the base tree SHA; blob SHAs verified
locally (git blob hash) and on origin before the PR is opened.
"""
import hashlib
import json
import time
import urllib.request
import urllib.error

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/dlc-movesets-index"
BASE_BRANCH = "muse/web-upgrade"
API = "https://api.github.com"

FILES = [
    ("assets/moves/moveset_dlc_index.json",
     "/home/hatch/workspace/bannon-dlc-personas/movesets/moveset_dlc_index.json"),
    ("tools/moves/build_moveset_dlc_index.py",
     "/home/hatch/workspace/bannon-dlc-personas/movesets/build_dlc_index.py"),
    ("docs/moves/DLC_MOVESETS_REPORT.md",
     "/home/hatch/workspace/bannon-dlc-personas/movesets/DLC_MOVESETS_REPORT.md"),
]

COMMIT_MESSAGE = """DLC + persona 2K26 movesets — 130 characters / 33,625 slots

Mars 2026-11-21 ~19:38: get ALL the DLC and season pass moves from WWE
2K26 + the Street Fighter stuff + all the persona models. This lands the
moveset half of what is actually in hand (snapshot is v1.06).

moveset_dlc_index.json: 130 characters / 130 charIds / 33,625 assigned
slots, all REAL 2K26 movesets from CharMoveSetDataTable.jsfb (673-move
set decode). Unions with moveset_2k26_index.json (PR #278) — the 50
charIds already covered there are excluded here (181 combined). Season 1
DLC (4) + Joe Hendry (1) are the only CONFIRMED-DLC movesets in v1.06;
59 personas (15 named era + 44 MyFACTION short-name-only); 66 more are
2026-only-titantron proxy-grouped (NOT confirmed DLC — the report says
so). Seasons 2-6, the Street Fighter pack, the Persona Card packs and
the WM42 pack are NOT in v1.06 and are NOT invented here; they need a
newer snapshot (15th CAK / DODI, queued behind the Oracle expansion)
or community mods for the models. New files only — the #278 index is
untouched (the index-gap lane owns it)."""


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
    base_branch = api("GET", f"/repos/{REPO}/branches/{BASE_BRANCH}")
    base_sha = base_branch["commit"]["sha"]
    print(f"base {BASE_BRANCH} head {base_sha}")

    base = api("GET", f"/repos/{REPO}/git/commits/{base_sha}")
    base_tree = base["tree"]["sha"]
    print(f"base commit {base_sha[:8]} tree {base_tree[:8]}")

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

    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": base_tree, "tree": entries})
    print(f"tree {tree['sha']}")

    commit = api("POST", f"/repos/{REPO}/git/commits",
                 {"message": COMMIT_MESSAGE, "tree": tree["sha"],
                  "parents": [base_sha]})
    print(f"commit {commit['sha']}")

    ref = api("POST", f"/repos/{REPO}/git/refs",
              {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]})
    print(f"ref {ref['ref']} -> {ref['object']['sha'][:8]}")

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

    body = open("/home/hatch/workspace/bannon-dlc-personas/movesets/pr-body.md",
                encoding="utf-8").read()
    pr = api("POST", f"/repos/{REPO}/pulls",
             {"title": "DLC + persona 2K26 movesets — 130 characters / 33,625 slots",
              "head": BRANCH, "base": BASE_BRANCH, "body": body})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print(f"  state={pr['state']} mergeable={pr.get('mergeable')} "
          f"mergeable_state={pr.get('mergeable_state')} head={pr['head']['sha'][:8]}")
    print(f"  additions={pr.get('additions')} deletions={pr.get('deletions')} "
          f"changed_files={pr.get('changed_files')}")

    with open("/home/hatch/workspace/bannon-dlc-personas/movesets/PUSH_RECORD.json",
              "w", encoding="utf-8") as f:
        json.dump({"branch": BRANCH, "base": BASE_BRANCH, "base_sha": base_sha,
                   "tree_sha": tree["sha"], "commit_sha": commit["sha"],
                   "pr_number": pr["number"], "pr_url": pr["html_url"],
                   "mergeable": pr.get("mergeable"),
                   "mergeable_state": pr.get("mergeable_state"),
                   "files": [e["path"] for e in entries]}, f, indent=1)
    print("record written to PUSH_RECORD.json")


if __name__ == "__main__":
    main()
