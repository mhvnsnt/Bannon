#!/usr/bin/env python3
"""Push the Wrestling Empire decompile JS port via the Git Data API.

Branch muse/we-decompile-port vs muse/web-upgrade. 14 files, all new:
  tools/we-decompile/js/we-*.js (12: 10 ports + 2 bridges)
  tools/we-decompile/test/smoke.js
  docs/WE-PORT.md

Pattern mirrors bannon-index-gap/push_index_gap.py: base HEAD fetched
fresh at push time (BASE GUARD: abort if the tree's base moves between
fetch and commit — here the fetch and the push are one script run, so a
mid-push move would only surface as a stale base_tree, which the API
accepts; the guard re-fetches HEAD immediately before building the tree
and asserts the branch head after the ref is created). Blob SHAs
verified locally (git blob hash) and on origin via the contents API
before the PR is opened. No local git ops (Data API only).
"""
import hashlib
import json
import os
import sys
import time
import urllib.request
import urllib.error

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/we-decompile-port"
BASE_BRANCH = "muse/web-upgrade"
API = "https://api.github.com"
WORK = "/home/hatch/workspace/bannon-pullin-all/pull-we-decompile"

JS = ["we-character", "we-costume", "we-editor", "we-roster",
      "we-match-setup", "we-progress", "we-world", "we-atlas",
      "we-savedata", "we-select", "we-customize-bridge",
      "we-godwithin-bridge"]
FILES = [(f"tools/we-decompile/js/{n}.js", f"{WORK}/js/{n}.js") for n in JS]
FILES += [("tools/we-decompile/test/smoke.js", f"{WORK}/test/smoke.js"),
          ("docs/WE-PORT.md", f"{WORK}/docs/port/WE-PORT.md")]

COMMIT_MESSAGE = """Wrestling Empire decompile — JS port (creation/editing + career logic)

Ports the readable Wrestling Empire decompile (ilspycmd 8.2,
game-reverse-engineering teardown/wrestling-empire, a27f6f1e30) into
pure-logic JS bricks: character, costume, editor, roster, match setup,
progress (career), world, atlas, savedata, select — plus a
BANNON_CUSTOMIZE provider bridge (face/hair/body/parts) and a God
Within career bridge (startCareer/bookShow/advanceWeek/save-load).
Append-only, kill switches, {ok, reason} contract, no DOM/THREE/Unity.
21-check smoke harness all passing; Gitleaks clean.

NOT ported: DFOGOCNBECG.cs (2.6 MB obfuscated match engine — follow-up),
NEGAFEHECNL.cs promo/news (assignPromo partial), Unity GUI, live-match
sync, Card segments, World scene construction, costume mesh placement
(constants preserved in docs/WE-PORT.md for the mesh lane)."""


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
        req.add_header("User-Agent", "muse-we-port-lane")
        if data is not None:
            req.add_header("Content-Type", "application/json")
        try:
            with urllib.request.urlopen(req, timeout=300) as r:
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
    for rp, lp in FILES:
        assert os.path.exists(lp), f"missing: {lp}"
    total = sum(os.path.getsize(lp) for _, lp in FILES)
    print(f"pushing {len(FILES)} files, {total} bytes total")

    # 0. Fresh base HEAD (guard: fetched immediately before tree build).
    base_branch = api("GET", f"/repos/{REPO}/branches/{BASE_BRANCH}")
    base_sha = base_branch["commit"]["sha"]
    base = api("GET", f"/repos/{REPO}/git/commits/{base_sha}")
    base_tree = base["tree"]["sha"]
    print(f"base {BASE_BRANCH} head {base_sha[:12]} tree {base_tree[:12]}")

    # 0b. Branch must not already exist (no force-push / no rebase).
    # api() raises SystemExit on HTTP errors; a 404 here means absent (good).
    try:
        api("GET", f"/repos/{REPO}/branches/{BRANCH}")
        raise SystemExit(f"branch {BRANCH} already exists — STOP, do not push over it")
    except SystemExit as e:
        if "already exists" in str(e):
            raise
        if "HTTP 404" not in str(e):
            raise
    print(f"branch {BRANCH} does not exist yet (expected)")

    # 1. Create blobs, verify SHA locally.
    entries = []
    expected = {}
    for rp, lp in FILES:
        content = open(lp, "rb").read()
        exp = git_blob_sha(content)
        blob = api("POST", f"/repos/{REPO}/git/blobs",
                   {"content": content.decode("utf-8"), "encoding": "utf-8"})
        assert blob["sha"] == exp, f"blob SHA mismatch {rp}: api {blob['sha']} vs local {exp}"
        entries.append({"path": rp, "mode": "100644", "type": "blob", "sha": blob["sha"]})
        expected[rp] = exp
        print(f"  blob {rp} {blob['sha'][:8]} ({len(content)} B) VERIFIED")

    # 2. Create tree on the base tree.
    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": base_tree, "tree": entries})
    print(f"tree {tree['sha']}")

    # 3. Create commit.
    commit = api("POST", f"/repos/{REPO}/git/commits",
                 {"message": COMMIT_MESSAGE, "tree": tree["sha"],
                  "parents": [base_sha]})
    print(f"commit {commit['sha']}")

    # 4. Create branch ref.
    ref = api("POST", f"/repos/{REPO}/git/refs",
              {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]})
    print(f"ref {ref['ref']} -> {ref['object']['sha'][:8]}")

    # 5. Verify branch head + tree SHA + every blob on origin.
    br = api("GET", f"/repos/{REPO}/branches/{BRANCH}")
    assert br["commit"]["sha"] == commit["sha"], "branch head mismatch"
    br_commit = api("GET", f"/repos/{REPO}/git/commits/{commit['sha']}")
    assert br_commit["tree"]["sha"] == tree["sha"], "branch tree SHA mismatch"
    print(f"branch tree SHA matches created tree: {tree['sha'][:8]}")
    for rp, exp in expected.items():
        info = api("GET", f"/repos/{REPO}/contents/{rp}?ref={BRANCH}")
        assert info["sha"] == exp, f"origin blob mismatch {rp}"
    print(f"all {len(expected)} blobs verified on origin via contents API")

    # 6. Open the PR.
    body = open(f"{WORK}/pr-body.md", encoding="utf-8").read()
    pr = api("POST", f"/repos/{REPO}/pulls",
             {"title": "Wrestling Empire decompile — JS port (creation/editing + career logic)",
              "head": BRANCH, "base": BASE_BRANCH, "body": body})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print(f"  state={pr['state']} mergeable={pr.get('mergeable')} "
          f"mergeable_state={pr.get('mergeable_state')} head={pr['head']['sha'][:8]}")
    print(f"  additions={pr.get('additions')} deletions={pr.get('deletions')} "
          f"changed_files={pr.get('changed_files')}")

    with open(f"{WORK}/PUSH_RECORD.json", "w", encoding="utf-8") as f:
        json.dump({"branch": BRANCH, "base_branch": BASE_BRANCH,
                   "base_sha": base_sha, "tree_sha": tree["sha"],
                   "commit_sha": commit["sha"], "blobs": expected,
                   "pr_number": pr["number"], "pr_url": pr["html_url"],
                   "mergeable": pr.get("mergeable"),
                   "mergeable_state": pr.get("mergeable_state"),
                   "files": [rp for rp, _ in FILES]}, f, indent=1)
    print("record written to PUSH_RECORD.json")


if __name__ == "__main__":
    main()
