#!/usr/bin/env python3
"""Push the PS-9 swap-gate PR via the Git Data API (no local clone).

Single commit: verify_swap_gate.py + swap_gate_pool.json + the refactored
diag_skin_exposed_ray.py + the Stage C proof harness
(tools/customize/proof-ps9/) + PS9-SWAP-GATE.md + the PS-9 section in
docs/2K26-CUSTOMIZE.md + 70 proof renders.

Creates blobs -> tree (base_tree = parent commit's tree) -> commit ->
ref muse/partswap-ps9-gate. The PR itself is created afterwards with
`gh pr create`. Base: main.

Adapted from PS-7's api_push.py (same pattern). All API calls go through
the bannon-merge-coordinator gh.sh wrapper (subprocess) — never urllib
for large POSTs (AGENTS.md: urllib fails on large POSTs through the
sandbox proxy). Blob payloads are passed via --input files, not argv.
Per-blob POSTs are each one file (largest ~600 KB) — well under the
~3.5 MB transport limit.

BASE GUARD: the payload's two MODIFIED files (diag_skin_exposed_ray.py,
docs/2K26-CUSTOMIZE.md) were fetched from main @ EXPECTED_BASE. The push
ABORTS if main has moved since — re-fetch, re-apply, push again. A stale
tree would silently revert other lanes' merged changes to the same files.
Idempotent re-run: skipped when the branch already carries this commit
(matched by first commit-message line).

Usage: python3 api_push.py
Prereqs: proof passed + renders eye-checked, docs filled in.
"""
import base64
import json
import os
import subprocess
import sys
import tempfile

WORK = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.join(WORK, "repo")
BRANCH = "muse/partswap-ps9-gate"
BASE_BRANCH = "main"
EXPECTED_BASE = "07cb40b8b7d3ec0a71f528f09bf7e5c3801c540f"  # main @ #517
GH = os.path.expanduser("~/workspace/bannon-merge-coordinator/gh.sh")

with open(os.path.join(WORK, "COMMIT_MSG.txt")) as f:
    COMMIT_MSG = f.read()


def gh_api(path, data=None, method="GET", fatal=True):
    """gh api call; data (dict) goes via a temp --input file for POSTs."""
    cmd = [GH, "api", path, "--method", method]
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
    # tools/{mcd2glb,yobj2glb,customize/proof-ps9(+vendor)}
    if "tools" in subdirs:
        b2, s2 = tree_paths(subdirs["tools"], "tools/")
        by_path.update(b2)
        for dd in ("mcd2glb", "yobj2glb", "customize"):
            if dd in s2:
                b3, s3 = tree_paths(s2[dd], f"tools/{dd}/")
                by_path.update(b3)
                if dd == "customize" and "proof-ps9" in s3:
                    b4, s4 = tree_paths(s3["proof-ps9"], "tools/customize/proof-ps9/")
                    by_path.update(b4)
                    if "vendor" in s4:
                        b5, _ = tree_paths(s4["vendor"], "tools/customize/proof-ps9/vendor/")
                        by_path.update(b5)
    # docs + docs/2k26-customize(+renders)
    if "docs" in subdirs:
        b2, s2 = tree_paths(subdirs["docs"], "docs/")
        by_path.update(b2)
        if "2k26-customize" in s2:
            b3, s3 = tree_paths(s2["2k26-customize"], "docs/2k26-customize/")
            by_path.update(b3)
            if "renders" in s3:
                b4, _ = tree_paths(s3["renders"], "docs/2k26-customize/renders/")
                by_path.update(b4)
    want = {e["path"]: e["sha"] for e in entries}
    bad = [rp for rp, _ in files if by_path.get(rp) != want.get(rp)]
    if bad:
        print(f"BLOB VERIFY FAILED for: {bad}", file=sys.stderr)
        raise SystemExit(1)
    print(f"  blobs verified on origin: {len(files)}/{len(files)} MATCH")


def branch_head():
    ref = gh_api(f"/repos/mhvnsnt/Bannon/git/refs/heads/{BRANCH}", fatal=False)
    if not ref:
        return None
    return ref["object"]["sha"]


def main():
    head_sha = branch_head()
    if head_sha:
        commit = gh_api(f"/repos/mhvnsnt/Bannon/git/commits/{head_sha}")
        if commit["message"].splitlines()[0] == COMMIT_MSG.splitlines()[0]:
            print(f"branch already at the PS-9 commit {head_sha[:12]} — skipping")
            print("API PUSH DONE (already pushed) — branch", BRANCH)
            return
        print(f"  branch exists at {head_sha[:12]} with a different head — "
              "refusing to clobber; move or delete it by hand", file=sys.stderr)
        raise SystemExit(1)
    head = gh_api(f"/repos/mhvnsnt/Bannon/branches/{BASE_BRANCH}")
    base_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"base {BASE_BRANCH}: {base_sha[:12]} (expected {EXPECTED_BASE[:12]})")
    if base_sha != EXPECTED_BASE:
        print("BASE MOVED — ABORTING. Re-fetch the modified files, re-apply, push again.")
        raise SystemExit(3)
    files = []
    for root, _dirs, names in os.walk(REPO):
        for n in sorted(names):
            lp = os.path.join(root, n)
            rp = os.path.relpath(lp, REPO)
            files.append((rp, lp))
    files.sort()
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
                  {"base_tree": tree_sha, "tree": entries}, method="POST")
    print(f"  tree {tree['sha'][:12]}")
    commit = gh_api("/repos/mhvnsnt/Bannon/git/commits",
                    {"message": COMMIT_MSG, "tree": tree["sha"],
                     "parents": [base_sha]}, method="POST")
    print(f"  commit {commit['sha'][:12]}")
    gh_api("/repos/mhvnsnt/Bannon/git/refs",
           {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]},
           method="POST")
    print(f"  branch {BRANCH} created at {commit['sha'][:12]}")
    verify_blobs(tree["sha"], files, entries)
    print("API PUSH DONE — branch", BRANCH)


if __name__ == "__main__":
    main()
