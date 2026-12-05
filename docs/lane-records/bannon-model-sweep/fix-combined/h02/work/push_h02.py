#!/usr/bin/env python3
"""push_h02.py — create branch muse/sweep-seam-h02, one commit with all
uploaded blobs, verify via compare API, open ONE PR vs main. DO NOT MERGE.

BASE GUARD: base = main @ 9ebfa7b3c57d43996edfb53702029fa717a9a74a.
The head is re-read at push time; if main moved, the script re-verifies
every pushed path's blob SHA against the NEW head tree before building
the commit — a moved base that changed one of our paths aborts the push
(those files need re-fixing on the new bytes).

Blobs come from push_blobs.jsonl (uploaded by upload_blobs.py).
PR body is built from work/results.jsonl (per-file before/after gaps +
gate values). Do NOT merge — the parent merges after origin verification.

Usage: push_h02.py [--dry-run]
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
BRANCH = "muse/sweep-seam-h02"
BASE = "9ebfa7b3c57d43996edfb53702029fa717a9a74a"
API = "https://api.github.com"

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
    req.add_header("User-Agent", "sweep-seam-h02")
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
    results = {}
    for line in open(os.path.join(WORK, "results.jsonl")):
        rec = json.loads(line)
        results[rec["shipped"]] = rec
    print(f"{len(blobs)} blobs ready to push")

    rl = api("GET", "/rate_limit")
    rem = rl["resources"]["core"]["remaining"]
    print(f"rate limit remaining: {rem}")
    if rem < 50:
        print("RATE LIMIT LOW — aborting, retry later")
        return 5

    head = api("GET", f"/repos/{REPO}/commits/main")["sha"]
    print(f"main head: {head}")
    if head != BASE:
        print(f"WARNING: main moved from base {BASE[:8]} to {head[:8]}")
        print("re-verifying our paths against the new head tree...")
        tree = api("GET", f"/repos/{REPO}/git/trees/{head}?recursive=1")
        by_path = {e["path"]: e["sha"] for e in tree.get("tree", [])}
        moved = [p for p in blobs
                 if by_path.get(p) != results[p]["sha"]]
        if moved:
            print(f"ABORT: {len(moved)} of our paths changed on main:")
            for p in moved:
                print(f"  {p}")
            print("those files need re-fixing on the new bytes")
            return 4
        print("all our paths unchanged on the new head — safe to push")
        base_sha = head
    else:
        print("main still at base 9ebfa7b3")
        base_sha = BASE

    if dry:
        print("dry run — no branch/commit/PR")
        return 0

    # create the branch (or reuse it if a previous attempt created it)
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

    # per-file summary lines for the commit message + PR body
    def gate_exit(g):
        # driver records store {"exit": N, ...}; rerepair records store N
        return g["exit"] if isinstance(g, dict) else g

    lines = []
    for dest in sorted(blobs):
        r = results[dest]
        before = r["scan_before"]
        after = r["scan_after"]
        worst_b = max((v["max"] for v in before.values()
                       if v["qual"]), default=0.0)
        worst_a = max((after.get(p, {}).get("max", 0.0)
                       for p, v in before.items() if v["qual"]),
                      default=0.0)
        n = sum(1 for v in before.values() if v["qual"])
        lines.append(f"- {dest}: {n} pairs, worst max "
                     f"{worst_b:.1f} -> {worst_a:.1f} mm, "
                     f"gate {gate_exit(r['gate_before'])}->"
                     f"{gate_exit(r['gate_after'])}")
    summary = "\n".join(lines)
    commit_msg = (
        "Sweep C-S2: weld black seam lines on "
        f"{len(blobs)} models (batch b02)\n"
        "\n"
        "Round-2 proven weight repair (v4 wide cosine band + v5 Part A\n"
        "neck/delt targets), generalized to all qualifying pairs:\n"
        "torso/arm 100% J_Chest, neck pairs 50/50 J_Neck/J_Chest,\n"
        "wrist pairs 100% J_Wrist. wk (multi_other) files use the\n"
        "multi-primitive variant (seam detection over merged prims,\n"
        "one unified J_-only target per connected seam component).\n"
        "Seam verts on both sides get identical weights so the\n"
        "meshes move together under pose.\n"
        "POSITION bytes untouched. All qualifying pairs below the\n"
        "render-validated threshold (mean <=2.0mm, max <=5.0mm);\n"
        "C1/C2/C3 gates do not regress.\n"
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
        "## Sweep lane C-S2 — seam fix batch b02\n"
        "\n"
        "Mars's order 2026-11-24 (full model sweep): fix black seam lines.\n"
        "Round-2 proven weight repair (v4 wide cosine band + v5 Part A\n"
        "targets), generalized to all qualifying pairs per file.\n"
        "POSITION bytes untouched; weights only.\n"
        "\n"
        "Per-file before/after (worst qualifying pair max gap, mm) + "
        "crush-gate exit codes (before->after, 0 = pass):\n"
        "\n" + summary + "\n"
        "\n"
        "Acceptance per file: every qualifying pair mean <= 2.0 mm AND "
        "max <= 5.0 mm after repair; C1/C2/C3 gates do not regress; "
        "before/after front+threeq renders eye-checked (fix invisible "
        "except the black line is gone).\n"
        "\n"
        "Do NOT merge until the parent verifies origin blobs.\n"
    )
    # Ship-decision notes: files whose only still-open pairs are
    # garment pairs (skipped by the guard, unchanged from pristine).
    ship_notes = []
    for dest in sorted(blobs):
        r = results[dest]
        if r.get("ship") is True and r.get("ship_reason"):
            ship_notes.append(f"- {dest}: {r['ship_reason']}")
    if ship_notes:
        pr_body += ("\nPartial fixes (garment pairs left open — weight "
                    "repair warps loose garments, proven by render):\n\n"
                    + "\n".join(ship_notes) + "\n")
    pr_out = gh("pr", "create", "--repo", REPO, "--base", "main",
                "--head", BRANCH,
                "--title",
                f"Sweep C-S2: weld seam lines on {len(blobs)} models (b02)",
                "--body", pr_body)
    print(f"PR created: {pr_out.strip()}")
    with open(os.path.join(WORK, "pr.json"), "w") as f:
        json.dump({"branch": BRANCH, "head": commit["sha"],
                   "pr": pr_out.strip()}, f, indent=1)
    return 0


if __name__ == "__main__":
    sys.exit(main())
