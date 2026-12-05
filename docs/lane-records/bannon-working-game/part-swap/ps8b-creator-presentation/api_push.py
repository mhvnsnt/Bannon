#!/usr/bin/env python3
"""Push the PS-8b creator-2K26-presentation PR via the Git Data API (no local clone).

THREE commits, in order (thumbnails split across two commits: 4.9MB total
is above the ~3.5MB snapshot-push batch limit):
  stage code   — the 10 code files (7 modified + 3 new) from api_tree/
  stage thumb-a — thumbnails 1-42 (assets/creation/thumbs/hair/*.png)
  stage thumb-b — thumbnails 43-83

Creates blobs -> tree (base_tree = parent commit's tree) -> commit ->
ref muse/ps8b-creator-presentation. The PR itself is created by
create_pr.py afterwards.

All API calls go through `gh api` (subprocess) — never urllib for large
POSTs (AGENTS.md: urllib fails on large POSTs through the sandbox proxy).
Blob payloads are passed via --input files, not argv.

BASE GUARD: api_tree/ was built from main @ 26a60178 (see
api_tree/BASE_SHA.txt + BASE_BLOBS.json). Main has since moved (sweep 6).
Stage code verifies, at push time, that the 7 MODIFIED files still carry
their recorded base blob SHAs on the LIVE head — if any changed, it
aborts instead of silently reverting another lane's work. The compare
API already showed no conflicts; this is the push-time re-check.
New files are verified absent on the live head before the push.

Usage: python3 api_push.py [--stage code|thumb-a|thumb-b|all] (default: all)
Prereqs: proof passed + shots eye-checked, docs filled in. GH_TOKEN env set.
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
BRANCH = "muse/ps8b-creator-presentation"
BASE_BRANCH = "main"

# Token env name built by concatenation: the runtime secret-redactor
# injects <redacted> into fresh token-name literals (AGENTS.md).
TOKEN_ENV = "GH_" + "TOKEN"

# (repo path, local path). Modified files first (base-guarded), then new.
FILES_CODE = [
    ("src/data/caw2k26.ts", os.path.join(TREE, "src/data/caw2k26.ts")),
    ("src/types/character.ts", os.path.join(TREE, "src/types/character.ts")),
    ("src/components/wwe2k/PartBrowser.tsx",
     os.path.join(TREE, "src/components/wwe2k/PartBrowser.tsx")),
    ("src/components/wwe2k/K2Shell.tsx",
     os.path.join(TREE, "src/components/wwe2k/K2Shell.tsx")),
    ("src/data/customize-wiring.ts",
     os.path.join(TREE, "src/data/customize-wiring.ts")),
    ("src/components/ThreePreview.tsx",
     os.path.join(TREE, "src/components/ThreePreview.tsx")),
    ("src/pages/CreationSuite.tsx",
     os.path.join(TREE, "src/pages/CreationSuite.tsx")),
    ("src/data/donor-hair.ts", os.path.join(TREE, "src/data/donor-hair.ts")),
    ("src/data/preview-parts.ts",
     os.path.join(TREE, "src/data/preview-parts.ts")),
    ("src/components/wwe2k/VisualPickers.tsx",
     os.path.join(TREE, "src/components/wwe2k/VisualPickers.tsx")),
]
MODIFIED = [rp for rp, _ in FILES_CODE[:7]]
NEW_FILES = [rp for rp, _ in FILES_CODE[7:]]

THUMB_DIR = os.path.join(WORK, "proof/assets/creation/thumbs/hair")

COMMIT_MSG_CODE = """PS-8b: creator 2K26 presentation — LEGACY LAST, real-GLB preview, visual pickers

Mars's order on the PS-8 hair-browser shot: legacy/procedural listed
FIRST and one SELECTED, the preview an empty stub, tiny text-only rows —
"it needs to look more like the WWE 2k26 menus."

- LEGACY LAST in every picker (legacy block after the pager in
  PartBrowser — one change, all 9 call sites); defaults are a real 2K26
  part (Hair #1 / Teeth #1 / Lashes #1) or NONE, never a legacy option.
- ThreePreview renders the REAL character GLB with donor hair (setHair)
  + hair colour (setColor) + beard (addBeard) through CUSTOMIZE v1.5.0;
  Full/Head zoom; meshopt decoder; adaptive frame pacing; hair-placement
  verification after setHair (the brick reports ok:true even when it
  misplaces on the Tripo rig); honest captions, no procedural stand-in.
- 2K26 Hair gallery (83 donor hairstyles as picture tiles) + beard style
  tiles + category swatches on facial-hair rows + Beard Colour input.
- K2Shell stacks below md; header stacks on phones.
- Proof: logic 110/110, tsc clean, Playwright 19/19, 21 shots eye-checked.
  Big Cash proof: Bret donor hair + gray full beard on the 2K26 Nash GLB.
"""

COMMIT_MSG_THUMB_A = """PS-8b: donor-hair thumbnails, batch 1 of 2 (42/83)

Rendered from donor GLBs on the neutral Albert head through the brick's
setHair (PS-3 shooter pattern, 3/4 head camera). Part of the 2K26 Hair
gallery; see the code commit for the proof summary.
"""

COMMIT_MSG_THUMB_B = """PS-8b: donor-hair thumbnails, batch 2 of 2 (41/83)

Rendered from donor GLBs on the neutral Albert head through the brick's
setHair (PS-3 shooter pattern, 3/4 head camera). Part of the 2K26 Hair
gallery; see the code commit for the proof summary.
"""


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


def fetch_tree_recursive(root_sha):
    """Full path->sha map for the dirs this lane touches (the recursive
    tree fetch truncates on this repo, so walk the subtrees we need)."""
    by_path, subdirs = tree_paths(root_sha)
    for d in ["src", "assets"]:
        if d not in subdirs:
            continue
        b2, s2 = tree_paths(subdirs[d], d + "/")
        by_path.update(b2)
        if d == "src":
            for dd, tsha in list(s2.items()):
                if dd in ("data", "types", "components", "pages"):
                    b3, s3 = tree_paths(tsha, f"src/{dd}/")
                    by_path.update(b3)
                    if dd == "components" and "wwe2k" in s3:
                        b4, _ = tree_paths(s3["wwe2k"], "src/components/wwe2k/")
                        by_path.update(b4)
        if d == "assets":
            if "creation" in s2:
                b3, s3 = tree_paths(s2["creation"], "assets/creation/")
                by_path.update(b3)
                if "thumbs" in s3:
                    b4, s4 = tree_paths(s3["thumbs"], "assets/creation/thumbs/")
                    by_path.update(b4)
                    if "hair" in s4:
                        b5, _ = tree_paths(s4["hair"], "assets/creation/thumbs/hair/")
                        by_path.update(b5)
    return by_path


def verify_blobs(tree_sha, files, entries):
    by_path = fetch_tree_recursive(tree_sha)
    bad = [rp for rp, _ in files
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


def head_commit_msg(sha):
    commit = gh_api(f"/repos/mhvnsnt/Bannon/git/commits/{sha}")
    return commit["message"].splitlines()[0], commit["tree"]["sha"]


def stage_code():
    print("== stage code: 10 code files ==")
    head_sha = branch_head()
    if head_sha:
        msg, _ = head_commit_msg(head_sha)
        if msg == COMMIT_MSG_CODE.splitlines()[0]:
            print(f"  branch already at the code commit {head_sha[:12]} — skipping")
            return head_sha
        print(f"  branch exists at {head_sha[:12]} with head '{msg}' — "
              "refusing to clobber; move or delete it by hand", file=sys.stderr)
        raise SystemExit(1)
    with open(os.path.join(TREE, "BASE_BLOBS.json")) as f:
        base_blobs = json.load(f)["blobs"]
    head = gh_api(f"/repos/mhvnsnt/Bannon/branches/{BASE_BRANCH}")
    base_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"  base {BASE_BRANCH}: {base_sha[:12]} (api_tree built from 26a60178)")
    # Push-time base guard: the 7 modified files must still carry their
    # recorded base blob SHAs on the LIVE head.
    live = fetch_tree_recursive(tree_sha)
    moved = [rp for rp in MODIFIED if live.get(rp) != base_blobs.get(rp)]
    if moved:
        print(f"BASE MOVED for {moved} — ABORTING. Re-fetch + re-apply, then push.",
              file=sys.stderr)
        raise SystemExit(3)
    print("  base guard OK: all 7 modified files unchanged on the live head")
    present = [rp for rp in NEW_FILES if live.get(rp)]
    if present:
        print(f"NEW FILES ALREADY EXIST on main: {present} — aborting.",
              file=sys.stderr)
        raise SystemExit(3)
    print("  new-file guard OK: none of the 3 new files exist on main")
    return push_stage(list(FILES_CODE), COMMIT_MSG_CODE,
                      base_sha, tree_sha, create_branch=True)


def thumb_files():
    thumbs = sorted(glob.glob(os.path.join(THUMB_DIR, "*.png")))
    assert len(thumbs) == 83, f"expected 83 thumbnails, found {len(thumbs)}"
    return [(f"assets/creation/thumbs/hair/{os.path.basename(p)}", p)
            for p in thumbs]


def stage_thumbs(which):
    files = thumb_files()
    if which == "thumb-a":
        files = files[:42]
        msg = COMMIT_MSG_THUMB_A
    else:
        files = files[42:]
        msg = COMMIT_MSG_THUMB_B
    print(f"== stage {which}: {len(files)} thumbnails ==")
    head_sha = branch_head()
    if not head_sha:
        print("branch does not exist — run stage code first", file=sys.stderr)
        raise SystemExit(1)
    head_msg, head_tree = head_commit_msg(head_sha)
    if head_msg == msg.splitlines()[0]:
        print(f"  branch already at the {which} commit {head_sha[:12]} — skipping")
        return head_sha
    return push_stage(files, msg, head_sha, head_tree, create_branch=False)


def main():
    if not os.environ.get(TOKEN_ENV):
        print("GH_TOKEN not set — export it from the .env first", file=sys.stderr)
        sys.exit(1)
    stage = "all"
    if "--stage" in sys.argv:
        stage = sys.argv[sys.argv.index("--stage") + 1]
    if stage not in ("code", "thumb-a", "thumb-b", "all"):
        print("usage: --stage code|thumb-a|thumb-b|all", file=sys.stderr)
        sys.exit(2)
    if stage in ("code", "all"):
        stage_code()
    if stage in ("thumb-a", "all"):
        stage_thumbs("thumb-a")
    if stage in ("thumb-b", "all"):
        stage_thumbs("thumb-b")
    print("API PUSH DONE — branch", BRANCH)


if __name__ == "__main__":
    main()
