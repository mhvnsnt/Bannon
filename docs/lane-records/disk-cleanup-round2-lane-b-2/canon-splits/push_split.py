#!/usr/bin/env python3
"""Push the Algorithm canon split via the Git Data API.

One new branch (muse/canon-split-algorithm) from the verified web-upgrade
head, ONE commit, then a PR vs muse/web-upgrade.

NO-SPARSE-COMMIT: the tree is built on the branch head's verified tree
SHA; the head is re-fetched first and the push aborts if it moved.
Blob SHAs are verified locally (git blob hash) before the tree is built
and again on origin after the ref update (contents API).
"""
import hashlib
import json
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

REPO = "mhvnsnt/Bannon"
API = "https://api.github.com"

BRANCH = "muse/canon-split-algorithm"
BASE_BRANCH = "muse/web-upgrade"

W = "/home/hatch/workspace/bannon-canon-splits/algorithm/"

# Base files the corrected files were built from — their blob SHAs must
# match the head we branch from, verified at push time.
BASE_FILES = {
    "src/data/model_sources.json": "base/model_sources.json",
    "BANNON_v150.html": "base/BANNON_v150.html",
    "BANNON_v150.src.html": "base/BANNON_v150.src.html",
    "assets/moves/moveset_sources.json": "base/moveset_sources.json",
    "tools/moves/build_moveset_sources.py": "base/build_moveset_sources.py",
    "tools/models/gen_model_wiring.py": "base/gen_model_wiring.py",
}

FILES = [
    ("src/data/model_sources.json", "model_sources.corrected.json"),
    ("BANNON_v150.html", "BANNON_v150.corrected.html"),
    ("BANNON_v150.src.html", "BANNON_v150.src.corrected.html"),
    ("assets/moves/moveset_sources.json", "moveset_sources.corrected.json"),
    ("tools/moves/build_moveset_sources.py", "build_moveset_sources.corrected.py"),
    ("docs/characters/algorithm/the-algorithm.md", "docs/the-algorithm.md"),
    ("docs/characters/algorithm/austin-theory.md", "docs/austin-theory.md"),
    ("docs/characters/algorithm/ricochet.md", "docs/ricochet.md"),
]

MESSAGE = """Canon split — Logan Paul IS The Algorithm; Theory + Ricochet are their own characters (Mars 2026-11-21)

Mars ruled ~19:00-19:01: Logan Paul STAYS The Algorithm; Austin Theory
splits out as his OWN character (canon name TBD — Mars's call); Will
Ospreay IS The Aerialist, so Ricochet splits out as his OWN character
(canon name TBD — Mars's call).

model_sources.json (86 chars): AUSTIN_THEORY canon_name -> null, bio
rewritten (own character); LOGAN_PAUL keeps canon "The Algorithm", bio
updated (he IS The Algorithm); RICOCHET canon_name -> null, bio
rewritten (own character; the four FKR 2K19 Ospreay models are wired
here meanwhile and move to the OSPREAY key via a separate lane).
Canon + bio ONLY — no GLB, attire, or default touched for any of the
three keys. The duplicate canon_name is gone: "The Algorithm" now
belongs to Logan Paul alone.

Registry: the_algorithm (Logan Paul, charId 960, 22 defining moves from
270/358 slots) + austin_theory (Theory, charId 917, 16 defining moves
from 258/358 slots) added from the real 2K26 moveset data, in the #275
registry-entry format (finishers + signatures + dives + genuine
submissions; full 358-slot sets stay in the 2K26 library). 15 -> 17
wrestlers, 1,244 -> 1,282 moves; the other 15 wrestlers byte-identical.
build_moveset_sources.py gains the CANON_SPLIT_ALGORITHM table (round-
trip verified: the table reproduces the registry entries exactly).
Theory is NOT merged with the roster 'theory' entry (identity
unconfirmed).

HTMLs: BANNON_MODEL_SOURCES brick regenerated with the web-upgrade gen
tooling (brick_js) — 1 line each, only the three characters' bio/canon
fields; dist passes node --check, src fails identically to base
(pre-existing top-level await in the Rapier loader).

Docs: docs/characters/algorithm/ — the-algorithm.md (Logan Paul as The
Algorithm, LP 11/Exp 3/SU 5), austin-theory.md (own character, LP 9/
Exp 4/SU 5), ricochet.md (own character, LP 11/Exp 2/SU 9), in the #275
wave3b doc format with D3 numbers."""

PR_BODY = """## Canon split — The Algorithm + Ricochet (Mars 2026-11-21 ~19:00–19:01)

Mars ruled: **Logan Paul IS The Algorithm**; **Austin Theory is his own character** (canon name TBD — Mars's call); **Will Ospreay IS The Aerialist**, so **Ricochet is his own character** (canon name TBD — Mars's call). This is the Titan-split pattern applied to the Algorithm/Aerialist folds (see the canon audit, `~/workspace/bannon-canon-audit/REPORT.md` §1–§2).

### What changed (8 files, 1 commit)

**`src/data/model_sources.json`** — canon + bio ONLY for the three keys (86 characters):
- `AUSTIN_THEORY`: canon_name → `null`, bio rewritten (own character, canon TBD).
- `LOGAN_PAUL`: keeps canon `"The Algorithm"`, bio updated (he IS The Algorithm; Theory is his own character now).
- `RICOCHET`: canon_name → `null`, bio rewritten (own character; the four FKR 2K19 Ospreay models are wired here meanwhile and move to the `OSPREAY` key via a separate lane).
- No GLB, attire, or default touched for any of the three keys. The duplicate canon_name is gone — "The Algorithm" now belongs to Logan Paul alone. Diff: exactly 10 lines.

**`assets/moves/moveset_sources.json` + `tools/moves/build_moveset_sources.py`** — two new registry entries built from the real WWE 2K26 moveset data, in the #275 registry-entry format (finishers + signatures + dives + genuine submissions; the full 358-slot sets stay in the 2K26 library):
- `the_algorithm` — Logan Paul, charId 960, 22 defining moves from 270/358 slots (finishers: Paul-Verizer, Frog Splash 9, Frog Splash 10, Right Cross; signature: Titanium Punch).
- `austin_theory` — Austin Theory, charId 917, 16 defining moves from 258/358 slots (finishers: ATL, Ataxia; signature: Cross-Legged Patella Brainbuster).
- 15 → 17 wrestlers, 1,244 → 1,282 moves; the other 15 wrestlers byte-identical. The build script gains the `CANON_SPLIT_ALGORITHM` table (round-trip verified: the table reproduces the registry entries exactly).
- Theory is **NOT** merged with the roster `theory` entry (identity unconfirmed, per the #278 lane).

**`BANNON_v150.html` + `BANNON_v150.src.html`** — `BANNON_MODEL_SOURCES` brick regenerated with the web-upgrade gen tooling (`brick_js`): 1 line each, only the three characters' bio/canon fields. (A full `gen_model_wiring.py` re-run produces a 150-line diff of pure row reordering + a stale count-comment fix — pre-existing generator-sync drift on web-upgrade, not pulled in here; see flags below.)

**`docs/characters/algorithm/`** (new) — `the-algorithm.md` (Logan Paul as The Algorithm, LP 11/Exp 3/SU 5, Aries/Wood Pig), `austin-theory.md` (own character, LP 9/Exp 4/SU 5, Leo/Fire Ox), `ricochet.md` (own character, LP 11/Exp 2/SU 9, Libra/Earth Dragon), in the #275 wave3b doc format with D3 numbers.

### Verification
- All 8 blobs verified on origin via the contents API (SHA match).
- model_sources diff: 10 lines, only the three characters' bio/canon lines; no duplicate canon_name remains.
- Registry round-trip: the `CANON_SPLIT_ALGORITHM` table reproduces the registry entries exactly; other 15 wrestlers byte-identical.
- HTMLs: dist passes `node --check`; src fails identically to the base file (pre-existing top-level await in the Rapier loader).
- Gitleaks: 52 findings, all pre-existing false positives (`generic-api-key` on game brick keys like `brick54.heavy_punch_ufc`) — the identical 52 exist in the base HTMLs at the same lines; zero new findings.

### Follow-ups (not in this PR)
- **Ricochet moveset re-home owed:** his 2K26 moveset still lives under `the_aerialist` in the registry (the Ricochet half, charId 822) — it needs re-homing to a `ricochet` key, since Ospreay IS The Aerialist now.
- **Ospreay models** move to the `OSPREAY` key via a separate lane (they're wired under `RICOCHET` meanwhile).
- **Moveset-index flags:** the `under_audit` / `algorithm_pending` flags on `logan_paul` / `austin_theory` in `moveset_2k26_index.json` get cleared in a follow-up after #278 merges (that file lives on #278's branch; untouched here).
- **Pre-existing HTML generator drift (flagged, not fixed):** the web-upgrade HTMLs' defaults/library rows are not in JSON order (a full regen reorders 148 lines) and the brick's count comment is stale ("23 new characters" vs 33 in the data). A reconcile lane owns that normalization — this PR deliberately does not pull it in.
"""


def get_token():
    with open("/home/hatch/workspace/mpersona-scaffold/.env") as f:
        for line in f:
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip("\"'").strip()
    raise SystemExit("TOKEN MISSING")


TOKEN = get_token()


def api(method, path, payload=None, retries=2, timeout=300):
    url = API + path
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    for attempt in range(retries + 1):
        req = urllib.request.Request(url, data=data, method=method)
        req.add_header("Authorization", "Bearer " + TOKEN)
        req.add_header("Accept", "application/vnd.github+json")
        if data is not None:
            req.add_header("Content-Type", "application/json")
        try:
            with urllib.request.urlopen(req, timeout=timeout) as r:
                raw = r.read()
                if not raw:
                    return None
                return json.loads(raw.decode("utf-8"))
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
    # 0. Fetch the CURRENT head + tree, then verify every base file's blob
    # SHA matches it. The branch is created at exactly this SHA, so a head
    # move after this point cannot invalidate the push (the PR's base is
    # just one merge behind — fine).
    ref = api("GET", f"/repos/{REPO}/git/ref/heads/{BASE_BRANCH}")
    HEAD = ref["object"]["sha"]
    commit = api("GET", f"/repos/{REPO}/git/commits/{HEAD}")
    TREE = commit["tree"]["sha"]
    print(f"head {HEAD[:8]} tree {TREE[:8]}")
    for repo_path, local in BASE_FILES.items():
        content = open(W + local, "rb").read()
        local_sha = git_blob_sha(content)
        q = urllib.parse.quote(repo_path)
        got = api("GET", f"/repos/{REPO}/contents/{q}?ref={HEAD}")
        if got.get("sha") != local_sha:
            raise SystemExit(
                f"BASE DRIFT on {repo_path}: origin {got.get('sha', '?')[:8]} "
                f"!= local base {local_sha[:8]} — re-fetch and rebuild, aborting")
        print(f"  base OK {repo_path} {local_sha[:8]}")
    try:
        api("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
        raise SystemExit(f"BRANCH ALREADY EXISTS: {BRANCH} — aborting")
    except SystemExit as e:
        if "ALREADY EXISTS" in str(e):
            raise
        print(f"branch {BRANCH} does not exist yet — creating")

    # 1. Create the branch ref at the verified head.
    api("POST", f"/repos/{REPO}/git/refs",
        {"ref": f"refs/heads/{BRANCH}", "sha": HEAD})
    print(f"branch {BRANCH} created at {HEAD[:8]}")

    # 2. Blobs (SHA verified locally first).
    entries = []
    expected = {}
    for repo_path, local in FILES:
        content = open(W + local, "rb").read()
        sha = git_blob_sha(content)
        expected[repo_path] = sha
        blob = api("POST", f"/repos/{REPO}/git/blobs",
                   {"content": content.decode("utf-8"), "encoding": "utf-8"})
        assert blob["sha"] == sha, f"blob SHA mismatch for {repo_path}"
        entries.append({"path": repo_path, "mode": "100644",
                        "type": "blob", "sha": blob["sha"]})
        print(f"  blob {repo_path} {blob['sha'][:8]} ({len(content)} B) VERIFIED")

    # 3. Tree on the verified base tree.
    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": TREE, "tree": entries})
    print(f"tree {tree['sha']}")

    # 4. Commit.
    new_commit = api("POST", f"/repos/{REPO}/git/commits",
                     {"message": MESSAGE, "tree": tree["sha"],
                      "parents": [HEAD]})
    print(f"commit {new_commit['sha']}")

    # 5. Update the new branch ref (fast-forward only).
    api("PATCH", f"/repos/{REPO}/git/refs/heads/{BRANCH}",
        {"sha": new_commit["sha"], "force": False})
    print(f"ref {BRANCH} -> {new_commit['sha'][:8]}")

    # 6. Verify every blob on origin via the contents API.
    ok = True
    for repo_path, sha in expected.items():
        q = urllib.parse.quote(repo_path)
        got = api("GET", f"/repos/{REPO}/contents/{q}?ref={BRANCH}")
        match = got.get("sha") == sha
        ok = ok and match
        print(f"  origin {'OK ' if match else 'FAIL'} {repo_path} sha {got.get('sha', '?')[:8]}")
    ref2 = api("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
    print(f"head now: {ref2['object']['sha'][:8]} (expected {new_commit['sha'][:8]})")
    if not ok or ref2["object"]["sha"] != new_commit["sha"]:
        raise SystemExit("ORIGIN VERIFICATION FAILED")
    print("PUSH VERIFIED — all blobs on origin match")

    # 7. Open the PR.
    pr = api("POST", f"/repos/{REPO}/pulls",
             {"title": "Canon split — Logan Paul IS The Algorithm; Theory + Ricochet are their own characters",
              "head": BRANCH, "base": BASE_BRANCH, "body": PR_BODY})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print(f"mergeable: {pr.get('mergeable')}, state: {pr.get('state')}")

    record = {
        "branch": BRANCH, "base": BASE_BRANCH, "base_head": HEAD,
        "commit": new_commit["sha"], "tree": tree["sha"],
        "pr": pr["number"], "pr_url": pr["html_url"],
        "files": [p for p, _ in FILES],
        "blobs_verified": len(expected),
    }
    json.dump(record, open(W + "PUSH_RECORD.json", "w"), indent=1)
    print("PUSH_RECORD.json written")


if __name__ == "__main__":
    main()
