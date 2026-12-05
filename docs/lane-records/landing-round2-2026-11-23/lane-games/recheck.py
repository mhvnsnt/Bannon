#!/usr/bin/env python3
"""L4 games lane: re-verify dests against FRESH base trees right before pushing.
Usage: recheck.py <branch-letter>  (A/B/C/D)
Reports absent / same-SHA (skip) / differs (review). READ-ONLY.
Token never printed. Writes recheck-<letter>.json in this workdir."""
import json
import os
import sys
import urllib.error

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/hunts-docs"))
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from fetch_trees import fetch_subtree, probe_file  # noqa: E402
from gh_check import req  # noqa: E402

WORK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-games")
B = "mhvnsnt/Bannon"
WH = "mhvnsnt/western-heart"

# branch -> (repo, base, branch-name, [subtrees to fetch], [files to probe])
CONF = {
    "D": (B, "muse/wrestling-arcade", "muse/land-games-d-r2",
          ["arcade/research", "arcade/emulatorjs"],
          []),
    "C": (B, "muse/web-upgrade", "muse/land-games-c-r2",
          ["docs/2k26-preextracted-hunt", "docs/2k26-arena-extraction", "2k26-raw"],
          []),
    "B": (WH, "main", "muse/land-games-b-r2",
          ["teardown/king-of-colosseum-2",
           "teardown/virtual-pro-wrestling-2/english-complete",
           "teardown/wwf-no-mercy/tools", "teardown/wwf-no-mercy/misc",
           "teardown/toukon-retsuden/work"],
          []),
    "A": (B, "muse/web-upgrade", "muse/land-games-a-r2",
          ["assets/moves/vpw2-koc2", "docs/godwithin-sources",
           "docs/2k26-newer-models", "docs/evidence/vm-sweep-2026-11-21",
           "docs/northstars", "tools/pac-toolchain", "tools/godwithin-we-dw"],
          ["assets/moves/wmxix-specials-99.md", "assets/moves/wmxix-dedupe-note.md",
           "assets/moves/wmxix-animations-FORMAT.md",
           "assets/creation/wmxix-caw-note.md", "tools/gh_list.py"]),
}


def main():
    letter = sys.argv[1].upper()
    repo, base, branch, subtrees, probes = CONF[letter]
    b = req(f"/repos/{repo}/branches/{base}")
    base_sha = b["commit"]["sha"]
    print(f"BASE {repo}@{base} head: {base_sha}", flush=True)
    try:
        br = req(f"/repos/{repo}/branches/{branch}")
        print(f"BRANCH {branch} ALREADY EXISTS at {br['commit']['sha']}", flush=True)
        branch_exists = True
    except urllib.error.HTTPError as e:
        if e.code == 404:
            print(f"BRANCH {branch}: free (404)", flush=True)
            branch_exists = False
        else:
            raise
    store = {"trees": {}}
    roots = {}
    repo_files = {}
    for st in subtrees:
        fetch_subtree(repo, base, st, st, store["trees"], roots)
        t = store["trees"][st]
        if t.get("exists"):
            assert not t.get("truncated"), f"subtree {st} TRUNCATED — cannot trust absence"
            repo_files.update(t["files"])
    for p in probes:
        sha = probe_file(repo, base, p)
        print(f"probe {p}: {sha[:10] if sha else None}", flush=True)
        if sha:
            repo_files[p] = sha
    print(f"fresh repo files known: {len(repo_files)}", flush=True)

    gitshas = json.load(open(os.path.join(WORK, f"gitshas-{letter.lower()}.json")))
    absent, same, differs = [], [], []
    for dest, sha in sorted(gitshas.items()):
        if dest not in repo_files:
            absent.append(dest)
        elif repo_files[dest] == sha:
            same.append(dest)
        else:
            differs.append((dest, repo_files[dest], sha))
    print(f"dests: {len(gitshas)} | absent: {len(absent)} | same-SHA (skip): "
          f"{len(same)} | differs (REVIEW): {len(differs)}", flush=True)
    for d in same:
        print("  SKIP-SAME", d, flush=True)
    for d, repo_sha, my_sha in differs:
        print(f"  DIFFERS {d} repo={repo_sha} mine={my_sha}", flush=True)
    with open(os.path.join(WORK, f"recheck-{letter.lower()}.json"), "w") as f:
        json.dump({"base_sha": base_sha, "branch_exists": branch_exists,
                   "repo_files_known": len(repo_files), "dests": len(gitshas),
                   "absent": absent, "same": same,
                   "differs": [{"dest": d, "repo": r, "mine": m}
                               for d, r, m in differs]}, f, indent=1)
    print(f"wrote recheck-{letter.lower()}.json", flush=True)


if __name__ == "__main__":
    main()
