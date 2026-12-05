#!/usr/bin/env python3
"""Push the PS-2 slot-proof PR via the Git Data API (no local clone).

Creates blobs -> tree (base_tree = web-upgrade HEAD) -> commit -> ref
muse/partswap-ps2-slots. The PR itself is created by create_pr.py afterwards.

All API calls go through `gh api` (subprocess) — never urllib for large
POSTs (AGENTS.md: urllib fails on large POSTs through the sandbox proxy).
Blob payloads are passed via --input files, not argv.

BASE GUARD: api_tree/ was built from a specific web-upgrade HEAD (see
api_tree/BASE_SHA.txt, written by fetch_base.py). If web-upgrade has moved
since (the merge coordinator is actively merging), this script ABORTS
instead of pushing a stale tree — re-run fetch_base.py + splice.py and
push again. A stale tree would silently revert other lanes' merged
changes to the same files.

Usage: python3 api_push.py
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
BRANCH = "muse/partswap-ps2-slots"
BASE_BRANCH = "muse/web-upgrade"

# (repo path, local path) — everything the PR carries
FILES = [
    ("tools/bricks-2k26/BANNON_CUSTOMIZE.html",
     os.path.join(TREE, "tools/bricks-2k26/BANNON_CUSTOMIZE.html")),
    ("tools/bricks-2k26/BANNON_BODY_MORPHS.html",
     os.path.join(TREE, "tools/bricks-2k26/BANNON_BODY_MORPHS.html")),
    ("BANNON_v150.html", os.path.join(TREE, "BANNON_v150.html")),
    ("BANNON_v150.src.html", os.path.join(TREE, "BANNON_v150.src.html")),
    ("assets/creation/wwe2k26-customize-slots.json",
     os.path.join(TREE, "assets/creation/wwe2k26-customize-slots.json")),
    ("tools/customize/harness.cjs",
     os.path.join(TREE, "tools/customize/harness.cjs")),
    ("tools/body-morphs/test_uint16.cjs",
     os.path.join(WORK, "tools/body-morphs/test_uint16.cjs")),
    ("docs/2K26-CUSTOMIZE.md",
     os.path.join(TREE, "docs/2K26-CUSTOMIZE.md")),
    ("docs/CUSTOMIZE-API.md",
     os.path.join(TREE, "docs/CUSTOMIZE-API.md")),
    ("src/data/customize-wiring.ts",
     os.path.join(TREE, "src/data/customize-wiring.ts")),
    ("docs/2k26-customize/PS2-SLOT-PROOF.md",
     os.path.join(WORK, "docs/PS2-SLOT-PROOF.md")),
]

RENDER_DIR = os.path.join(WORK, "renders")

with open(os.path.join(WORK, "COMMIT_MSG.txt")) as f:
    COMMIT_MSG = f.read()


def gh_api(path, data=None, method="GET"):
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
        print(f"gh api {method} {path} FAILED:\n{r.stderr[:2000]}", file=sys.stderr)
        sys.exit(1)
    return json.loads(r.stdout) if r.stdout.strip() else {}


def main():
    if not os.environ.get("GH_TOKEN"):
        print("GH_TOKEN not set — export it from the .env first", file=sys.stderr)
        sys.exit(1)
    files = list(FILES)
    renders = sorted(glob.glob(os.path.join(RENDER_DIR, "ps2-*.png")))
    assert renders, "no ps2 renders found — run the proof first"
    for p in renders:
        files.append((f"docs/2k26-customize/renders/{os.path.basename(p)}", p))
    total = sum(os.path.getsize(p) for _, p in files)
    print(f"pushing {len(files)} files, {total / 1e6:.1f} MB total")
    for rp, lp in files:
        assert os.path.exists(lp), f"missing: {lp}"

    with open(os.path.join(TREE, "BASE_SHA.txt")) as f:
        expected_base = f.read().strip()
    head = gh_api(f"/repos/mhvnsnt/Bannon/branches/{BASE_BRANCH}")
    base_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"base {BASE_BRANCH}: {base_sha[:12]} (api_tree built from {expected_base[:12]})")
    if base_sha != expected_base:
        print("BASE MOVED — ABORTING. Re-run fetch_base.py + splice.py, then push again.")
        raise SystemExit(3)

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
    print(f"tree {tree['sha'][:12]}")
    commit = gh_api("/repos/mhvnsnt/Bannon/git/commits",
                    {"message": COMMIT_MSG, "tree": tree["sha"],
                     "parents": [base_sha]}, method="POST")
    print(f"commit {commit['sha'][:12]}")
    try:
        gh_api("/repos/mhvnsnt/Bannon/git/refs",
               {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]},
               method="POST")
        print(f"branch {BRANCH} created at {commit['sha'][:12]}")
    except SystemExit:
        # gh_api already printed the error; check whether the branch exists
        # (422 already-exists) and fast-forward it instead.
        try:
            ref = gh_api(f"/repos/mhvnsnt/Bannon/git/refs/heads/{BRANCH}")
            gh_api(f"/repos/mhvnsnt/Bannon/git/refs/heads/{BRANCH}",
                   {"sha": commit["sha"], "force": False}, method="PATCH")
            print(f"branch {BRANCH} fast-forwarded to {commit['sha'][:12]}")
        except SystemExit:
            print("ref update failed; the commit exists at "
                  f"{commit['sha'][:12]} — create/move the branch by hand",
                  file=sys.stderr)
            raise SystemExit(1)

    # Verify blobs on origin: per-directory trees (the recursive tree
    # fetch truncates via the sandbox proxy — same failure as
    # fetch_base.py had before its per-directory rewrite).
    def tree_paths(tsha, prefix=""):
        t = gh_api(f"/repos/mhvnsnt/Bannon/git/trees/{tsha}")
        out = {}
        for e in t["tree"]:
            p = (prefix + e["path"]) if prefix else e["path"]
            if e["type"] == "blob":
                out[p] = e["sha"]
        return out, {e["path"]: e["sha"] for e in t["tree"] if e["type"] == "tree"}

    by_path, subdirs = tree_paths(tree["sha"])
    need_dirs = {"tools", "assets", "docs", "src"}
    for d in sorted(need_dirs & set(subdirs)):
        b2, s2 = tree_paths(subdirs[d], d + "/")
        by_path.update(b2)
        for dd, tsha in s2.items():
            if d + "/" + dd in ("tools/bricks-2k26", "tools/customize",
                                "tools/body-morphs", "assets/creation",
                                "src/data", "docs/2k26-customize"):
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
    print(f"blobs verified on origin: {len(files)}/{len(files)} MATCH")
    print("API PUSH DONE")


if __name__ == "__main__":
    main()
