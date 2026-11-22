#!/usr/bin/env python3
"""Push the canon-split corrections via the Git Data API (Titan pattern).

ONE commit per branch, on top of the verified branch head. NO-SPARSE-COMMIT:
the tree is built on the branch head's verified tree SHA; the head is
re-fetched first and the push aborts if it moved. No force. Every blob is
verified on origin via the contents API after the ref update.

STATUS 2026-11-21 ~20:40: PRs #259 and #275 were MERGED by the merge
coordinator DURING this lane (merged 20:00 + 20:07 EST) — their branches
are dead and their commits are HELD (see PUSH_RECORD.json for the retarget
plan). ONLY --branch hunt3e is pushable from this script; huntbd/chars
raise unless the coordinator re-authorizes them.
"""
import argparse
import hashlib
import json
import sys
import time
import urllib.request
import urllib.error

REPO = "mhvnsnt/Bannon"
API = "https://api.github.com"

W = "/home/hatch/workspace/bannon-canon-splits/aerialist-melissa/"

# Verified heads/trees at build time (2026-11-21 ~20:40):
#   muse/wave3b-huntbd     head 547d81fc7d551d2fda8f5051b32ae16513cfef72
#                          tree c14202839cc01e48589a93a2297585344ffd9e79
#                          PR #259 MERGED 2026-11-22T01:00:34Z — HELD.
#   muse/wave3b-characters head 7d9fe1561956260907568b2c35fc0cd0f4da01a9
#                          tree 2746c7c639205b5b5e570211b192d7c1d757655f
#                          PR #275 MERGED 2026-11-22T01:07:07Z — HELD.
#   muse/wave3e-huntb      head dfadabdc838c0b4515aa91f46c205db37172c59e
#                          tree bfeff9ceb3b55ece02b75c43f2099afb26f9a7a8
#                          PR #262 OPEN — pushable.

BRANCHES = {
    "hunt3e": {
        "branch": "muse/wave3e-huntb",
        "head": "dfadabdc838c0b4515aa91f46c205db37172c59e",
        "tree": "bfeff9ceb3b55ece02b75c43f2099afb26f9a7a8",
        "files": [
            ("src/data/model_sources.json", "hunt3e/model_sources.corrected.json"),
            ("assets/models/2k26/roster-meta-wave3e.json", "hunt3e/roster-meta-wave3e.corrected.json"),
            ("BANNON_v150.html", "hunt3e/BANNON_v150.corrected.html"),
            ("BANNON_v150.src.html", "hunt3e/BANNON_v150.src.corrected.html"),
        ],
        "message": """Melissa split — Stephanie bio: Melissa IS Stephanie with a Chyna-type build (Mars 2026-11-21)

Mars's order 2026-11-21 ~19:01: Melissa Kennedy is Stephanie McMahon
with a Chyna-type build via 2K26 body morphing (PR #268) — not the old
Chyna/Stephanie dual archetype; Chyna is her own character now (canon
name TBD — Mars's call). The STEPHANIE_MCMAHON bio drops all dual
language ("shares the character", "no Chyna model yet" — Chyna's model
exists on web-upgrade now). Canon stays "Melissa Kennedy"; models and
default UNCHANGED. Roster-meta bio + _doc sentence match; both HTMLs'
brick literals carry the new bio (1 line each). No converter files
touched. (The merge script's docstring + WAVE3E_CANON.md still carry
the old dual/blend language — flagged for a follow-up, out of scope
for this bio-only correction.)""",
    },
}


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
    ap = argparse.ArgumentParser()
    ap.add_argument("--branch", required=True, choices=BRANCHES.keys())
    args = ap.parse_args()
    cfg = BRANCHES[args.branch]
    branch = cfg["branch"]

    # 0. Head must still be the verified one.
    ref = api("GET", f"/repos/{REPO}/git/ref/heads/{branch}")
    head = ref["object"]["sha"]
    if head != cfg["head"]:
        raise SystemExit(f"HEAD MOVED on {branch}: {head} != verified {cfg['head']} — aborting")
    commit = api("GET", f"/repos/{REPO}/git/commits/{head}")
    if commit["tree"]["sha"] != cfg["tree"]:
        raise SystemExit(f"TREE MISMATCH on {branch}: {commit['tree']['sha']} != {cfg['tree']} — aborting")
    print(f"head {head[:8]} tree {cfg['tree'][:8]} verified — pushing to {branch}")

    # 1. Blobs (SHA verified locally first).
    entries = []
    expected = {}
    for repo_path, local in cfg["files"]:
        content = open(W + local, "rb").read()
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
               {"base_tree": cfg["tree"], "tree": entries})
    print(f"tree {tree['sha']}")

    # 3. Commit.
    new_commit = api("POST", f"/repos/{REPO}/git/commits",
                     {"message": cfg["message"], "tree": tree["sha"],
                      "parents": [head]})
    print(f"commit {new_commit['sha']}")

    # 4. Update the ref (no force — fast-forward only).
    api("PATCH", f"/repos/{REPO}/git/refs/heads/{branch}",
        {"sha": new_commit["sha"], "force": False})
    print(f"ref {branch} -> {new_commit['sha'][:8]}")

    # 5. Verify every blob on origin via the contents API.
    import urllib.parse
    ok = True
    for repo_path, sha in expected.items():
        q = urllib.parse.quote(repo_path)
        got = api("GET", f"/repos/{REPO}/contents/{q}?ref={branch}")
        match = got.get("sha") == sha
        ok = ok and match
        print(f"  origin {'OK ' if match else 'FAIL'} {repo_path} sha {got.get('sha', '?')[:8]}")
    ref2 = api("GET", f"/repos/{REPO}/git/ref/heads/{branch}")
    print(f"head now: {ref2['object']['sha'][:8]} (expected {new_commit['sha'][:8]})")
    if not ok or ref2["object"]["sha"] != new_commit["sha"]:
        raise SystemExit("ORIGIN VERIFICATION FAILED")
    print("PUSH VERIFIED — all blobs on origin match")


if __name__ == "__main__":
    main()
