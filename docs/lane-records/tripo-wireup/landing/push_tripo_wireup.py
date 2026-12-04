#!/usr/bin/env python3
"""Push the Tripo/2K26 wire-up via the Git Data API (adapted from the
Titan-split push_split.py template).

New branch muse/tripo-wireup-2k26 off muse/web-upgrade @ b740b8b4 (verified
2026-11-22 ~04:24 UTC; merge of PR #296 wave 3i). One commit, 4 files:
  src/data/model_sources.json        (94 -> 102 characters)
  BANNON_v150.html                   (generator output)
  BANNON_v150.src.html               (generator output)
  tools/models/gen_model_wiring.py   (apply_bonemap tolerance fix — see message)

NO-SPARSE-COMMIT: the tree is built on the verified base tree SHA; the head
is re-fetched first and the push aborts if it moved. Blob SHAs are verified
locally (git blob hash) before the tree is built and again on origin after
the ref update (contents API). No force-push anywhere.
"""
import hashlib
import json
import sys
import time
import urllib.request
import urllib.error
import urllib.parse

REPO = "mhvnsnt/Bannon"
API = "https://api.github.com"
BASE_BRANCH = "muse/web-upgrade"
BRANCH = "muse/tripo-wireup-2k26"
BASE_HEAD = "b740b8b46efdb1f2914d2aeb47769cbcdb80be89"
BASE_TREE = "1dbdbba8585cbf5c9e08a5eeac4feeaf8ce4dc4d"

FILES = [
    ("src/data/model_sources.json", "model_sources_merged3.json"),
    ("BANNON_v150.html", "repo3/BANNON_v150.html"),
    ("BANNON_v150.src.html", "repo3/BANNON_v150.src.html"),
    ("tools/models/gen_model_wiring.py", "gen_model_wiring_fixed.py"),
]

MESSAGE = """Wire 19 unwired 2K26 models: 8 new characters + Punk/Roman attires

The gap audit found 120 of 198 2K26 GLBs unwired. 19 of them are whole,
rigged, playable models and now land as wiring (the other 101 are
duplicates, attire-only parts, staff, arena pieces, or props — see the
PR body for the full accounting):

NEW CHARACTERS (8, all status candidate, canon names TBD — Mars's call):
  ALEXA_BLISS, BIANCA_BELAIR, CODY_RHODES, IYO_SKY, JEY_USO, LIV_MORGAN,
  NIA_JAX, RHEA_RIPLEY — each with a real 2K26 default model + roster
  registration (archetype-template movesets via the generator brick).
  Bianca/Liv/Nia/Rhea default to their __bakedfile01 files: the plain
  files are attire-only (no M_Head/M_Body), the baked files are the
  COMPLETE models (verified by rig check + renders).

NEW ATTIRES: CM_PUNK +8 stock attires (ring2 Default Attire, entrance2
WM41 2025; default stays JOEMASHUPS), ROMAN_REIGNS +1 (ring2 WM41 2025;
default stays JOEMASHUPS). 6 Punk attires are MODEL_LIBRARY picker-only
(the generator emits alts from the 4 attire slots only).

GENERATOR FIX (tools/models/gen_model_wiring.py, apply_bonemap): the
one-time bonemap step asserted on the EXACT pre-fix Spine2 row string,
but the row has since gained a 'J_Chest' alias (PR #217's retarget map,
landed with #264) — so the assert failed with count 0 and the generator
could not run at all on current HEAD. Now recognizes the fix as applied
whenever 'Chest' is already in the Spine2 alias list. (The apply_alts
per-entry dedup fix this lane also found was independently landed by
wave 3i in PR #296 with identical logic — not re-done here.) Re-run is
byte-identical (idempotent).

Tripo side: NO wiring payload — the audit proved all 69 Tripo imports
are already wired and the 11 *_wh files are byte-level duplicates
(same Tripo UUID, triangle count, texture hashes). Undertaker: not
found anywhere in Bannon or western-heart (hunt/pull, not wire-up).

Gates: model-wiring audit --gate logic PASS (120 defaults, 0 phantom,
0 unreachable, all 8 new defaults exist in the tree + reachable);
touched script blocks node --check PASS; generator re-run byte-identical;
renders eye-checked (Bianca/Cody/Rhea/Punk/Nia in the lane workdir).
2K26 converted GLBs carry vertex colors only (no embedded textures) —
same as the already-wired 2K26 models; the game textures at runtime.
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
    # 0. Base head must still be the verified one.
    ref = api("GET", f"/repos/{REPO}/git/ref/heads/{BASE_BRANCH}")
    head = ref["object"]["sha"]
    if head != BASE_HEAD:
        raise SystemExit(
            f"BASE MOVED on {BASE_BRANCH}: {head} != verified {BASE_HEAD} — aborting, rebase first")
    commit = api("GET", f"/repos/{REPO}/git/commits/{head}")
    if commit["tree"]["sha"] != BASE_TREE:
        raise SystemExit(
            f"TREE MISMATCH on {BASE_BRANCH}: {commit['tree']['sha']} != {BASE_TREE} — aborting")
    print(f"base {head[:8]} tree {BASE_TREE[:8]} verified")

    # 0b. Create the branch at the base head (if it does not exist yet).
    try:
        existing = api("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
        if existing["object"]["sha"] != BASE_HEAD:
            raise SystemExit(
                f"branch {BRANCH} already exists at {existing['object']['sha'][:8]} "
                f"(not the base {BASE_HEAD[:8]}) — aborting, inspect first")
        print(f"branch {BRANCH} already exists at base head — continuing")
    except SystemExit as e:
        if "404" in str(e):
            api("POST", f"/repos/{REPO}/git/refs",
                {"ref": f"refs/heads/{BRANCH}", "sha": BASE_HEAD})
            print(f"branch {BRANCH} created at {BASE_HEAD[:8]}")
        else:
            raise

    # 1. Blobs (SHA verified locally first).
    entries = []
    expected = {}
    for repo_path, local in FILES:
        content = open(local, "rb").read()
        sha = git_blob_sha(content)
        expected[repo_path] = sha
        blob = api("POST", f"/repos/{REPO}/git/blobs",
                   {"content": content.decode("utf-8"), "encoding": "utf-8"})
        assert blob["sha"] == sha, f"blob SHA mismatch for {repo_path}"
        entries.append({"path": repo_path, "mode": "100644",
                        "type": "blob", "sha": blob["sha"]})
        print(f"  blob {repo_path} {blob['sha'][:8]} ({len(content)} B) VERIFIED")

    # 2. Tree on the verified base tree.
    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": BASE_TREE, "tree": entries})
    print(f"tree {tree['sha']}")

    # 3. Commit.
    new_commit = api("POST", f"/repos/{REPO}/git/commits",
                     {"message": MESSAGE, "tree": tree["sha"],
                      "parents": [BASE_HEAD]})
    print(f"commit {new_commit['sha']}")

    # 4. Update the ref (no force — fast-forward only).
    api("PATCH", f"/repos/{REPO}/git/refs/heads/{BRANCH}",
        {"sha": new_commit["sha"], "force": False})
    print(f"ref {BRANCH} -> {new_commit['sha'][:8]}")

    # 5. Verify every blob on origin via the contents API.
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
    print(f"NEW_COMMIT={new_commit['sha']}")


if __name__ == "__main__":
    main()
