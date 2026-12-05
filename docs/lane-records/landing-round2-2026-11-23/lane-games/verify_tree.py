#!/usr/bin/env python3
"""L4 games lane: verify a landed branch by fetching the DESTINATION SUBTREES
on the branch itself and comparing every expected dest's blob SHA.
Needed when the PR files endpoint caps at 3,000 files (Branch A: 3,700).
Usage: verify_tree.py <letter>
Reads gitshas-<letter>.json + recheck.py's CONF for subtree/probe lists.
Also reports PR state. Token never printed."""
import json
import os
import sys

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/hunts-docs"))
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-games"))
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from fetch_trees import fetch_subtree, probe_file  # noqa: E402
from gh_check import req  # noqa: E402
from recheck import CONF  # noqa: E402

WORK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-games")
PRS = {"A": 515, "B": 1854, "C": 509, "D": 508}


def main():
    letter = sys.argv[1].upper()
    repo, base, branch, subtrees, probes = CONF[letter]
    b = req(f"/repos/{repo}/branches/{branch}")
    head = b["commit"]["sha"]
    print(f"branch {branch} head: {head}", flush=True)
    store = {"trees": {}}
    roots = {}
    branch_files = {}
    for st in subtrees:
        fetch_subtree(repo, branch, st, st, store["trees"], roots)
        t = store["trees"][st]
        if t.get("exists"):
            assert not t.get("truncated"), f"subtree {st} TRUNCATED"
            branch_files.update(t["files"])
    for p in probes:
        sha = probe_file(repo, branch, p)
        print(f"probe {p}: {sha[:10] if sha else None}", flush=True)
        if sha:
            branch_files[p] = sha
    print(f"branch files known: {len(branch_files)}", flush=True)
    gitshas = json.load(open(os.path.join(WORK, f"gitshas-{letter.lower()}.json")))
    missing, mismatch = [], []
    for dest, sha in sorted(gitshas.items()):
        if dest not in branch_files:
            missing.append(dest)
        elif branch_files[dest] != sha:
            mismatch.append((dest, sha, branch_files[dest]))
    ok = len(gitshas) - len(missing) - len(mismatch)
    print(f"OK (blob SHA match on branch): {ok}/{len(gitshas)}")
    print(f"missing: {len(missing)}")
    for m in missing[:20]:
        print("  MISSING", m)
    print(f"mismatches: {len(mismatch)}")
    for m in mismatch[:20]:
        print("  MISMATCH", m)
    pr = req(f"/repos/{repo}/pulls/{PRS[letter]}")
    print(f"PR #{PRS[letter]}: state={pr['state']} merged={pr['merged']} "
          f"mergeable={pr.get('mergeable')} mergeable_state={pr.get('mergeable_state')} "
          f"draft={pr['draft']} commits={pr['commits']} "
          f"+{pr['additions']}/-{pr['deletions']}")
    print(f"base: {pr['base']['ref']} @ {pr['base']['sha']}")
    out = {"pr": PRS[letter], "expected": len(gitshas), "ok": ok,
           "missing": missing, "mismatch": mismatch, "state": pr["state"],
           "merged": pr["merged"], "mergeable": pr.get("mergeable"),
           "mergeable_state": pr.get("mergeable_state"), "draft": pr["draft"],
           "commits": pr["commits"], "additions": pr["additions"],
           "deletions": pr["deletions"], "head": head,
           "base_ref": pr["base"]["ref"], "base_sha": pr["base"]["sha"]}
    with open(os.path.join(WORK, f"verify-tree-{letter.lower()}.json"), "w") as f:
        json.dump(out, f, indent=1)
    sys.exit(1 if (missing or mismatch) else 0)


if __name__ == "__main__":
    main()
