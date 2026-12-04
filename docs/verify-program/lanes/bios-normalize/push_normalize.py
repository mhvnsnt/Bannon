#!/usr/bin/env python3
"""Push normalized Section A + B bios as follow-up commits on their EXISTING
branches via the Git Data API (no clone). NO merges, NO new PRs.

Guards: refuses to push if the branch head moved since the snapshot, or if
the PR is not open. Verifies PR state + mergeable after each push.
Token read from ~/workspace/mpersona-scaffold/.env (never printed).
"""
import json
import re
import sys
import urllib.request
from pathlib import Path

LANE = Path.home() / "workspace" / "bannon-verify-and-complete" / "lanes" / "bios-normalize"
OUT = LANE / "out"
SNAP = LANE / "snapshots"
REPO = "mhvnsnt/Bannon"

env = Path.home() / "workspace" / "mpersona-scaffold" / ".env"
TOKEN = re.search(r"^GITHUB_PERSONAL_ACCESS_TOKEN=(.+)$",
                  env.read_text(), re.MULTILINE).group(1).strip()
API = "https://api.github.com"


def call(method, path, payload=None):
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(
        API + path, data=data, method=method,
        headers={"Authorization": f"Bearer {TOKEN}",
                 "Accept": "application/vnd.github+json",
                 "Content-Type": "application/json",
                 "User-Agent": "BannonCanonBot/1.0"})
    with urllib.request.urlopen(req, timeout=180) as r:
        return json.load(r)


SECTIONS = [
    {"sec": "section-a", "branch": "muse/d4a-bios-a", "pr": 132,
     "msg": ("Normalize Section A bios to the common union schema (Section C schema)\n\n"
             "All 111 bios now carry the same 26 top-level keys, 9-key numerology\n"
             "block, and 3-key astrology block as Section C (PR #138). No names,\n"
             "numbers, caveats, or flags changed: every triple verified unchanged\n"
             "against the pre-normalization files and the L1 landed numbers\n"
             "(PR #134). Added: canon_name_source/canon_name_why (Why lines from\n"
             "CANON_NAMES_SUGGESTIONS.md v2; null for #40/#81/#117, whose bio names\n"
             "differ from the v2 suggestion), source_game (VPW2; No Mercy for #2\n"
             "Nevermore and #7 Colossus, the two moveset-only entries),\n"
             "character_type (from group), astrology block (Sun sign only),\n"
             "numerology.status. The 32 Originals' numerology is now a full\n"
             "pending object instead of null + numerology_status (status text\n"
             "preserved verbatim as the pending method). Still null (not derivable\n"
             "from the bios): source_name_jp, source_name_romaji, source_link,\n"
             "suggested_style. See the normalization note in the section README\n"
             "and lanes/bios-normalize/NORMALIZE_BIOS.md.")},
    {"sec": "section-b", "branch": "muse/d4b-bios-b", "pr": 133,
     "msg": ("Normalize Section B bios to the common union schema (Section C schema)\n\n"
             "All 137 bios now carry the same 26 top-level keys, 9-key numerology\n"
             "block, and 3-key astrology block as Section C (PR #138). No names,\n"
             "numbers, caveats, or flags changed: every triple verified unchanged\n"
             "against the pre-normalization files and the L1 landed numbers\n"
             "(PR #134). Added: section, source_identity ({jp} (KoC2)), group,\n"
             "book_match (null) + book_match_note; source_game normalized to KoC2;\n"
             "source_link.status from the L1 landed status (137/137); numerology\n"
             "gained sun_sign, soul_urge_display, working, master_part_alternative\n"
             "(derived with the validated D3 engine from the birth data already in\n"
             "each bio, cross-checked against L1: 104 working blocks, 27\n"
             "master-part alternatives, 0 mismatches); the 33 NO-SOURCE bios'\n"
             "astrology is now a full pending object instead of null. vpw2_slot /\n"
             "vpw2_stable / size are null (KoC2 entries, not VPW2). See the\n"
             "normalization note in the section README and\n"
             "lanes/bios-normalize/NORMALIZE_BIOS.md.")},
]


def main():
    results = {}
    for s in SECTIONS:
        sec, branch, pr_no = s["sec"], s["branch"], s["pr"]
        snap_head = json.loads((SNAP / sec / "HEAD.json").read_text())["head"]
        # Guard 1: PR still open, head matches snapshot.
        pr = call("GET", f"/repos/{REPO}/pulls/{pr_no}")
        assert pr["state"] == "open", f"PR #{pr_no} is {pr['state']}, refusing to push"
        ref = call("GET", f"/repos/{REPO}/git/refs/heads/{branch}")
        head = ref["object"]["sha"]
        assert head == snap_head, (
            f"{branch} moved since snapshot: {head[:12]} != {snap_head[:12]} — STOP")
        print(f"{sec}: PR #{pr_no} open, mergeable={pr.get('mergeable')}, "
              f"head {head[:12]} matches snapshot")
        # Build tree from out/ files.
        files = sorted((OUT / sec).iterdir())
        assert all(f.suffix in (".json", ".md") for f in files), files
        commit = call("GET", f"/repos/{REPO}/git/commits/{head}")
        tree = call("POST", f"/repos/{REPO}/git/trees",
                    {"base_tree": commit["tree"]["sha"],
                     "tree": [{"path": f"canon/bios/{sec}/{f.name}", "mode": "100644",
                               "type": "blob", "content": f.read_text(encoding="utf-8")}
                              for f in files]})
        print(f"{sec}: new tree {tree['sha'][:12]} ({len(files)} files)")
        new_commit = call("POST", f"/repos/{REPO}/git/commits",
                          {"message": s["msg"], "tree": tree["sha"], "parents": [head]})
        print(f"{sec}: new commit {new_commit['sha']}")
        call("PATCH", f"/repos/{REPO}/git/refs/heads/{branch}",
             {"sha": new_commit["sha"]})
        print(f"{sec}: branch {branch} updated")
        # Verify PR state after push.
        pr2 = call("GET", f"/repos/{REPO}/pulls/{pr_no}")
        print(f"{sec}: PR #{pr_no} after push: state={pr2['state']} "
              f"mergeable={pr2.get('mergeable')} head={pr2['head']['sha'][:12]}")
        assert pr2["state"] == "open", f"PR #{pr_no} not open after push!"
        assert pr2["head"]["sha"] == new_commit["sha"], "PR head != new commit!"
        results[sec] = {"branch": branch, "pr": pr_no,
                        "old_head": head, "new_head": new_commit["sha"],
                        "mergeable": pr2.get("mergeable")}
    (LANE / "push_results.json").write_text(json.dumps(results, indent=2))
    print("DONE:", json.dumps(results, indent=2))


if __name__ == "__main__":
    main()
