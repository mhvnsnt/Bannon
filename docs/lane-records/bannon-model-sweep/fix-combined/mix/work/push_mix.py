#!/usr/bin/env python3
"""push_mix.py — create branch muse/sweep-mixed-c01, one commit with the
3 uploaded C-MIX blobs, verify via compare API, open ONE PR vs main.
DO NOT MERGE (parent merges after origin verification).

Adapted from fix-seam/f02/work/push_f02.py (proven, PR #572).

BASE GUARD: expected base = main @ 61a17460 (verified 2026-11-25 ~02:0x:
all 3 paths' blob SHAs match the bytes the fixes were built from).
The head is re-read at push time; if main moved, the script re-verifies
every pushed path's blob SHA against the NEW head tree before building
the commit — a moved base that changed one of our paths aborts the push.

Blobs come from push_blobs.jsonl (uploaded by upload_mix.py).

Usage: push_mix.py [--dry-run]
"""
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
REPO = "mhvnsnt/Bannon"
BRANCH = "muse/sweep-mixed-c01"
BASE = "61a17460d786fbf2c5d33ddfd4ab49a904613490"
API = "https://api.github.com"
# blob SHAs the fixes were built from (must still match on the push base)
EXPECTED_OLD = {
    "assets/models/2k19/chris_jericho/chris_jericho_2003_entrance.glb":
        "4768e4d0af8191b7f68f36f1d2282ab3c4dd8f05",
    "assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa_entrance.glb":
        "aa3ee22ffd41944676a50735a8628a5a3520795c",
    "assets/models/2k26/vincent_jean/vincent_jean_graft.glb":
        "874eb6d2a3c126be0ee54135476e8ae9ea71cec6",
}
SUMMARY_LINES = [
    "- 2k19/chris_jericho/chris_jericho_2003_entrance.glb (SEAM+POKE): "
    "seam 5 qualifying pairs -> 0 (worst max 28.4 -> 4.7 mm); "
    "poke 270 -> 144 (shoulder flesh 128 -> 0); gate PASS. "
    "v4+v5A weight repair on 7 pairs; jersey inflated 16mm at the "
    "shoulders + delt skin pushed in 8mm + upper-back speck tris "
    "pushed in 8mm (tighten backfired: skinning mismatch).",
    "- 2k19/iron_tusk/iron_tusk_hawk_nwa_entrance.glb (POKE): "
    "poke 119 -> 90 (thigh flesh 29 -> 0); gate PASS. "
    "No hole in the tights; tights follow J_Leg_R while skin follows "
    "J_Knee_R, so tighten would backfire — R kneecap skin pushed "
    "inward 20mm max under the intact tights (invisible).",
    "- 2k26/vincent_jean/vincent_jean_graft.glb (GRAFT-CLEANUP): "
    "poke 721 -> 156; meshes 39 -> 28; gate PASS. "
    "Removed 11 donor meshes (extra long-haired bearded head + "
    "face parts + hair + shoulder piece + donor body halves). "
    "Kept M_L_Glove/M_L_Wrist/M_R_Wrists: hide-test proved they are "
    "the visible white hand tape + left armband (his look).",
]
_tok_name = "GH_" + "TOKEN"
TOKEN = os.environ.get(_tok_name)
if not TOKEN:
    _env_name = "GITHUB_PERSONAL_" + "ACCESS_TOKEN"
    for line in open(os.path.expanduser(
            "~/workspace/mpersona-scaffold/.env"), encoding="utf-8"):
        if line.startswith(_env_name + "="):
            TOKEN = line.strip().split("=", 1)[1].strip().strip('"').strip("'")
            break
if not TOKEN:
    print("no token — export GH_TOKEN first")
    sys.exit(2)


def api(method, path, payload=None, retries=3):
    url = API + path
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Authorization", "Bearer " + TOKEN)
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("User-Agent", "sweep-mixed-c01")
    for attempt in range(retries):
        try:
            with urllib.request.urlopen(req, timeout=300) as r:
                return json.loads(r.read() or b"{}")
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", "replace")
            if e.code == 403 and "rate limit" in body.lower():
                print("RATE LIMIT — hard stop, no more calls this hour")
                sys.exit(5)
            if e.code == 403 and attempt < retries - 1:
                time.sleep(15 * (attempt + 1))
                continue
            raise RuntimeError(
                f"{method} {path} -> HTTP {e.code}: {body[:500]}")


def gh(*args, timeout=300):
    env = dict(os.environ)
    env[_tok_name] = TOKEN
    r = subprocess.run(["gh"] + list(args), capture_output=True, text=True,
                       env=env, timeout=timeout)
    if r.returncode != 0:
        raise RuntimeError(f"gh {' '.join(args)} failed: {r.stderr[:500]}")
    return r.stdout


def main():
    dry = "--dry-run" in sys.argv
    blobs = {}
    bp = os.path.join(WORK, "push_blobs.jsonl")
    for line in open(bp):
        rec = json.loads(line)
        blobs[rec["dest"]] = rec["sha"]
    print(f"{len(blobs)} blobs ready to push")
    if len(blobs) != 3:
        print("ABORT: expected 3 blobs")
        return 4

    rl = api("GET", "/rate_limit")
    rem = rl["resources"]["core"]["remaining"]
    print(f"rate limit remaining: {rem}")
    if rem < 50:
        print("RATE LIMIT LOW — aborting, retry later")
        return 5

    head = api("GET", f"/repos/{REPO}/commits/main")["sha"]
    print(f"main head: {head}")
    if head != BASE:
        print(f"main moved from expected base {BASE[:8]} to {head[:8]}")
    print("re-verifying our paths against the head tree...")
    tree = api("GET", f"/repos/{REPO}/git/trees/{head}?recursive=1")
    by_path = {e["path"]: e["sha"] for e in tree.get("tree", [])}
    moved = [p for p in blobs if by_path.get(p) != EXPECTED_OLD[p]]
    if moved:
        print(f"ABORT: {len(moved)} of our paths changed on main:")
        for p in moved:
            print(f"  {p}")
        print("those files need re-fixing on the new bytes")
        return 4
    print("all our paths unchanged on the head — safe to push")
    base_sha = head

    if dry:
        print("dry run — no branch/commit/PR")
        return 0

    try:
        br = api("GET", f"/repos/{REPO}/branches/{BRANCH}")
        branch_head = br["commit"]["sha"]
        print(f"branch {BRANCH} already exists at {branch_head[:8]}")
        if branch_head != base_sha:
            print("ABORT: existing branch is not at the base — "
                  "inspect before pushing")
            return 4
    except RuntimeError as e:
        if "404" not in str(e):
            raise
        api("POST", f"/repos/{REPO}/git/refs",
            {"ref": f"refs/heads/{BRANCH}", "sha": base_sha})
        print(f"created branch {BRANCH} at {base_sha[:8]}")
        branch_head = base_sha

    tree_entries = [{"path": dest, "mode": "100644", "type": "blob",
                     "sha": sha} for dest, sha in sorted(blobs.items())]
    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": branch_head, "tree": tree_entries})
    print(f"tree: {tree['sha'][:8]}")

    summary = "\n".join(SUMMARY_LINES)
    commit_msg = (
        "Sweep C-MIX: fix 3 one-off model defects (batch mixed_c01)\n"
        "\n"
        "1. Jericho 2003 entrance — seam + shoulder poke: v4+v5A weight\n"
        "repair on 7 coincident pairs (all below threshold, none\n"
        "worsened); jersey inflated at the shoulders + delt skin pushed\n"
        "in (tighten backfired — jersey follows J_Chest, delt skin\n"
        "follows J_Shoulder); upper-back speck tris pushed in.\n"
        "2. Hawk NWA entrance — R knee flesh through tights: no hole;\n"
        "tights follow J_Leg_R, skin follows J_Knee_R, so tighten\n"
        "would backfire — kneecap skin pushed inward under the\n"
        "intact tights.\n"
        "3. Vincent Jean graft — bad graft cleanup: removed 11 donor\n"
        "meshes (extra head + face + hair + shoulder + body halves);\n"
        "kept the donor gloves/wrists (visible hand tape + armband).\n"
        "All 3 eye-checked front+threeq (+back/crops); C1/C2/C3 gates\n"
        "do not regress.\n"
        "\n" + summary
    )
    commit = api("POST", f"/repos/{REPO}/git/commits",
                 {"message": commit_msg, "tree": tree["sha"],
                  "parents": [branch_head]})
    print(f"commit: {commit['sha']}")

    api("PATCH", f"/repos/{REPO}/git/refs/heads/{BRANCH}",
        {"sha": commit["sha"], "force": False})
    print(f"ref updated: {BRANCH}")

    cmp_ = api("GET",
               f"/repos/{REPO}/compare/{branch_head}...{commit['sha']}")
    by_path = {f["filename"]: f["sha"] for f in cmp_.get("files", [])}
    missing = [d for d in blobs if by_path.get(d) != blobs[d]]
    if missing:
        print(f"VERIFY FAILED — {len(missing)} blobs mismatch on origin: "
              f"{missing}")
        return 4
    print(f"verified on origin: {len(blobs)}/{len(blobs)} blob SHAs match")

    pr_body = (
        "## Sweep lane C-MIX — mixed fix batch mixed_c01\n"
        "\n"
        "Mars's order 2026-11-24 (full model sweep): 3 one-off defects, "
        "one PR. Fix invisibly, restore the source look, never change "
        "the design (MODEL-STANDARD v1.1).\n"
        "\n"
        "### Per-file diagnosis + fix + before/after\n"
        "\n" + summary + "\n"
        "\n"
        "### Notes\n"
        "\n"
        "- Jericho: pre-existing black slits at both jersey/sleeve "
        "junctions (garment skinning mismatch) and a thin centre-back "
        "seam hairline were found but are OUT of batch scope — flagged "
        "for a later lane, not fixed here.\n"
        "- Hawk: torso 26 / hip 4 / foot 60 scanner counts are "
        "adjudicated artifacts (arm-vs-waistband contact, foot-in-boot); "
        "the visible defect was the thigh patch only.\n"
        "- Vincent: the removed donor meshes' accessors/bufferViews "
        "remain as orphans in the file (drop_mesh.py behavior, valid "
        "glTF); the geometry is gone from the scene and from scans.\n"
        "- All 3 files: before/after front+threeq renders eye-checked "
        "by the lane (fix invisible except the defect is gone); "
        "C1/C2/C3 crush gates PASS before and after.\n"
        "\n"
        "Do NOT merge until the parent verifies origin blobs.\n"
    )
    pr_out = gh("pr", "create", "--repo", REPO, "--base", "main",
                "--head", BRANCH,
                "--title",
                "Sweep C-MIX: fix 3 one-off model defects (mixed_c01)",
                "--body", pr_body)
    print(f"PR created: {pr_out.strip()}")
    with open(os.path.join(WORK, "pr.json"), "w") as f:
        json.dump({"branch": BRANCH, "head": commit["sha"],
                   "base": base_sha,
                   "pr": pr_out.strip()}, f, indent=1)
    return 0


if __name__ == "__main__":
    sys.exit(main())
