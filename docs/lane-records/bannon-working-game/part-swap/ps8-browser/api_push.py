#!/usr/bin/env python3
"""Push the PS-6 hair-chain copy + graft-guard PR via the Git Data API (no local clone).

TWO commits, in order (the guard lands FIRST, per the brief):
  stage guard — tools/customize/graft_hair.py + test_graft_hair_guard.py
                (new files, from the workdir)
  stage chain — the spliced bricks + engines + harness + docs + proof
                doc + 16 renders (from api_tree/ + workdir)

Creates blobs -> tree (base_tree = parent commit's tree) -> commit ->
ref muse/partswap-ps6-hair. The PR itself is created by create_pr.py
afterwards. Base: main (web-upgrade was merged into main and deleted
in sweep 5; see fetch_base.py).

All API calls go through `gh api` (subprocess) — never urllib for large
POSTs (AGENTS.md: urllib fails on large POSTs through the sandbox proxy).
Blob payloads are passed via --input files, not argv.

BASE GUARDS: api_tree/ was built from a specific main HEAD (see
api_tree/BASE_SHA.txt, written by fetch_base.py). Stage guard ABORTS if
main has moved since — re-run fetch_base.py + splice.py and push again.
A stale tree would silently revert other lanes' merged changes to the
same files. Stage chain's parent is the CURRENT branch head, and it
verifies the guard files are already in the branch tree (so a re-run
after a stage-2 failure is safe); stage guard is skipped when the
branch already carries the guard commit (idempotent re-run).

Usage: python3 api_push.py [--stage guard|chain|all]  (default: all)
Prereqs: fetch_base.py + splice.py done, proof passed + renders eye-checked,
docs filled in. GH_TOKEN env set.
"""
import base64
import glob
import json
import os
import subprocess
import sys
import tempfile

WORK = os.path.dirname(os.path.abspath(__file__))
TREE = os.path.join(WORK, "api_tree")
BRANCH = "muse/partswap-ps6-hair"
BASE_BRANCH = "main"

# Token env name built by concatenation: the runtime secret-redactor
# injects <redacted> into fresh token-name literals (AGENTS.md).
TOKEN_ENV = "GH_" + "TOKEN"

FILES_GUARD = [
    ("tools/customize/graft_hair.py",
     os.path.join(WORK, "tools/customize/graft_hair.py")),
    ("tools/customize/test_graft_hair_guard.py",
     os.path.join(WORK, "tools/customize/test_graft_hair_guard.py")),
]

FILES_CHAIN = [
    ("tools/bricks-2k26/BANNON_CUSTOMIZE.html",
     os.path.join(TREE, "tools/bricks-2k26/BANNON_CUSTOMIZE.html")),
    ("tools/bricks-2k26/BANNON_BODY_MORPHS.html",
     os.path.join(TREE, "tools/bricks-2k26/BANNON_BODY_MORPHS.html")),
    ("BANNON_v150.html", os.path.join(TREE, "BANNON_v150.html")),
    ("BANNON_v150.src.html", os.path.join(TREE, "BANNON_v150.src.html")),
    ("tools/customize/harness.cjs",
     os.path.join(TREE, "tools/customize/harness.cjs")),
    ("docs/2K26-CUSTOMIZE.md",
     os.path.join(TREE, "docs/2K26-CUSTOMIZE.md")),
    ("docs/CUSTOMIZE-API.md",
     os.path.join(TREE, "docs/CUSTOMIZE-API.md")),
    ("docs/2k26-customize/PS6-HAIR-CHAIN-PROOF.md",
     os.path.join(WORK, "docs/2k26-customize/PS6-HAIR-CHAIN-PROOF.md")),
]

RENDER_DIR = os.path.join(WORK, "renders")

with open(os.path.join(WORK, "COMMIT_MSG_GUARD.txt")) as f:
    COMMIT_MSG_GUARD = f.read()
with open(os.path.join(WORK, "COMMIT_MSG_CHAIN.txt")) as f:
    COMMIT_MSG_CHAIN = f.read()


def gh_api(path, data=None, method="GET", fatal=True):
    """gh api call; data (dict) goes via a temp --input file for POSTs."""
    cmd = ["gh", "api", path, "--method", method]
    tmp = None
    if data is not None:
        tmp = tempfile.NamedTemporaryFile("w", suffix=".json", delete=False)
        json.dump(data, tmp)
        tmp.close()
        cmd += ["--input", tmp.name]
        cmd += ["-H", "Content-Type: application/json"]
    try:
        r = subprocess.run(cmd, capture_output=True, text=True, timeout=900)
    finally:
        if tmp:
            os.unlink(tmp.name)
    if r.returncode != 0:
        if not fatal:
            return None
        print(f"gh api {method} {path} FAILED:\n{r.stderr[:2000]}", file=sys.stderr)
        sys.exit(1)
    return json.loads(r.stdout) if r.stdout.strip() else {}


def tree_paths(tsha, prefix=""):
    t = gh_api(f"/repos/mhvnsnt/Bannon/git/trees/{tsha}")
    out = {}
    for e in t["tree"]:
        p = (prefix + e["path"]) if prefix else e["path"]
        if e["type"] == "blob":
            out[p] = e["sha"]
    return out, {e["path"]: e["sha"] for e in t["tree"] if e["type"] == "tree"}


def verify_blobs(tree_sha, files, entries):
    """Verify the pushed blobs on origin via per-directory trees (the
    recursive tree fetch truncates via the sandbox proxy)."""
    by_path, subdirs = tree_paths(tree_sha)
    for d in ["tools", "docs"]:
        if d in subdirs:
            b2, s2 = tree_paths(subdirs[d], d + "/")
            by_path.update(b2)
            for dd, tsha in s2.items():
                if d + "/" + dd in ("tools/bricks-2k26", "tools/customize",
                                    "docs/2k26-customize"):
                    b3, s3 = tree_paths(tsha, d + "/" + dd + "/")
                    by_path.update(b3)
                    if d + "/" + dd == "docs/2k26-customize" and "renders" in s3:
                        b4, _ = tree_paths(s3["renders"], "docs/2k26-customize/renders/")
                        by_path.update(b4)
    bad = [rp for rp, lp in files
           if by_path.get(rp) != next(e["sha"] for e in entries if e["path"] == rp)]
    if bad:
        print(f"BLOB VERIFY FAILED for: {bad}", file=sys.stderr)
        raise SystemExit(1)
    print(f"  blobs verified on origin: {len(files)}/{len(files)} MATCH")


def push_stage(files, commit_msg, parent_sha, parent_tree_sha, create_branch):
    total = sum(os.path.getsize(p) for _, p in files)
    print(f"pushing {len(files)} files, {total / 1e6:.1f} MB total")
    for rp, lp in files:
        assert os.path.exists(lp), f"missing: {lp}"
    entries = []
    for rp, lp in files:
        with open(lp, "rb") as f:
            raw = f.read()
        blob = gh_api("/repos/mhvnsnt/Bannon/git/blobs",
                      {"content": base64.b64encode(raw).decode(),
                       "encoding": "base64"}, method="POST")
        entries.append({"path": rp, "mode": "100644", "type": "blob",
                        "sha": blob["sha"]})
        print(f"  blob {rp} ({len(raw)} bytes -> {blob['sha'][:12]})")
    tree = gh_api("/repos/mhvnsnt/Bannon/git/trees",
                  {"base_tree": parent_tree_sha, "tree": entries}, method="POST")
    print(f"  tree {tree['sha'][:12]}")
    commit = gh_api("/repos/mhvnsnt/Bannon/git/commits",
                    {"message": commit_msg, "tree": tree["sha"],
                     "parents": [parent_sha]}, method="POST")
    print(f"  commit {commit['sha'][:12]}")
    if create_branch:
        gh_api("/repos/mhvnsnt/Bannon/git/refs",
               {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]},
               method="POST")
        print(f"  branch {BRANCH} created at {commit['sha'][:12]}")
    else:
        gh_api(f"/repos/mhvnsnt/Bannon/git/refs/heads/{BRANCH}",
               {"sha": commit["sha"], "force": False}, method="PATCH")
        print(f"  branch {BRANCH} fast-forwarded to {commit['sha'][:12]}")
    verify_blobs(tree["sha"], files, entries)
    return commit["sha"]


def branch_head():
    ref = gh_api(f"/repos/mhvnsnt/Bannon/git/refs/heads/{BRANCH}", fatal=False)
    if not ref:
        return None
    return ref["object"]["sha"]


def stage_guard():
    print("== stage guard: graft_hair.py + regression test ==")
    head_sha = branch_head()
    if head_sha:
        # Idempotent re-run: is the guard already on the branch?
        commit = gh_api(f"/repos/mhvnsnt/Bannon/git/commits/{head_sha}")
        if commit["message"].splitlines()[0] == COMMIT_MSG_GUARD.splitlines()[0]:
            print(f"  branch already at the guard commit {head_sha[:12]} — skipping")
            return head_sha
        print(f"  branch exists at {head_sha[:12]} with a different head — "
              "refusing to clobber; move or delete it by hand", file=sys.stderr)
        raise SystemExit(1)
    with open(os.path.join(TREE, "BASE_SHA.txt")) as f:
        expected_base = f.read().strip()
    head = gh_api(f"/repos/mhvnsnt/Bannon/branches/{BASE_BRANCH}")
    base_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"  base {BASE_BRANCH}: {base_sha[:12]} (api_tree built from {expected_base[:12]})")
    if base_sha != expected_base:
        print("BASE MOVED — ABORTING. Re-run fetch_base.py + splice.py, then push again.")
        raise SystemExit(3)
    return push_stage(list(FILES_GUARD), COMMIT_MSG_GUARD,
                      base_sha, tree_sha, create_branch=True)


def stage_chain():
    print("== stage chain: bricks + engines + harness + docs + proof ==")
    head_sha = branch_head()
    if not head_sha:
        print("branch does not exist — run stage guard first", file=sys.stderr)
        raise SystemExit(1)
    commit = gh_api(f"/repos/mhvnsnt/Bannon/git/commits/{head_sha}")
    if commit["message"].splitlines()[0] == COMMIT_MSG_CHAIN.splitlines()[0]:
        print(f"  branch already at the chain commit {head_sha[:12]} — skipping")
        return head_sha
    # Guard: the guard files must already be in the branch tree.
    by_path, subdirs = tree_paths(commit["tree"]["sha"])
    if "tools" in subdirs:
        b2, s2 = tree_paths(subdirs["tools"], "tools/")
        by_path.update(b2)
        if "customize" in s2:
            b3, _ = tree_paths(s2["customize"], "tools/customize/")
            by_path.update(b3)
    import hashlib
    for rp, lp in FILES_GUARD:
        with open(lp, "rb") as f:
            raw = f.read()
        want = "blob " + str(len(raw)) + "\0"
        blob_sha = hashlib.sha1(want.encode() + raw).hexdigest()
        if by_path.get(rp) != blob_sha:
            print(f"  guard file {rp} NOT in the branch tree — run stage guard first",
                  file=sys.stderr)
            raise SystemExit(1)
    print(f"  parent: branch head {head_sha[:12]} (guard commit present)")
    files = list(FILES_CHAIN)
    renders = sorted(glob.glob(os.path.join(RENDER_DIR, "ps6-*.png")))
    assert renders, "no ps6 renders found — run the proof first"
    for p in renders:
        files.append((f"docs/2k26-customize/renders/{os.path.basename(p)}", p))
    return push_stage(files, COMMIT_MSG_CHAIN,
                      head_sha, commit["tree"]["sha"], create_branch=False)


def main():
    if not os.environ.get(TOKEN_ENV):
        print("GH_TOKEN not set — export it from the .env first", file=sys.stderr)
        sys.exit(1)
    stage = "all"
    if "--stage" in sys.argv:
        stage = sys.argv[sys.argv.index("--stage") + 1]
    if stage not in ("guard", "chain", "all"):
        print("usage: --stage guard|chain|all", file=sys.stderr)
        sys.exit(2)
    if stage in ("guard", "all"):
        stage_guard()
    if stage in ("chain", "all"):
        stage_chain()
    print("API PUSH DONE — branch", BRANCH)


if __name__ == "__main__":
    main()
