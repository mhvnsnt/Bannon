#!/usr/bin/env python3
"""Fetch the CURRENT main base files for the PS-8 lane into
api_tree/ via the Git Data API (gh api), and record the base SHA + blob SHAs.

PS-6 base decision (2026-11-23): web-upgrade was merged into main and
deleted during sweep 5 (Phase 4, ~17:07), and #511 (PS-3) is merged —
main is 362 commits ahead of 50a04d06, 0 behind, and every file PS-6
touches (both bricks, harness, both docs) is byte-identical between
the PS-3 branch head and main. So the PR bases on main directly. The
ENGINES differ (later merges touched them), so they are fetched from
main here.

Files: the two engine HTMLs (~9.1 MB / ~8.1 MB — blob API, not the 1 MB-capped
contents API) + the two bricks + the slots file + the docs + the harnesses.

Writes api_tree/BASE_SHA.txt (the main HEAD this tree was built
from) and api_tree/BASE_BLOBS.json (per-file blob SHAs). splice.py and
api_push.py abort if main has moved past it — re-run this script +
splice.py and push again. A stale tree would silently revert other lanes'
merged changes to the same files.

Usage: python3 fetch_base.py
Prereq: GH_TOKEN env (from ~/workspace/mpersona-scaffold/.env
GITHUB_PERSONAL_ACCESS_TOKEN) — never printed.
"""
import base64
import json
import os
import subprocess
import sys

WORK = os.path.dirname(os.path.abspath(__file__))
TREE = os.path.join(WORK, "api_tree")
BASE_BRANCH = "main"
WANT = [
    "package.json",
    "vite.config.ts",
    "tsconfig.json",
    "index.html",
    "src/main.tsx",
    "src/App.tsx",
    "tools/bricks-2k26/BANNON_CUSTOMIZE.html",
    "docs/CUSTOMIZE-API.md",
    "docs/2K26-CUSTOMIZE.md",
    "assets/creation/wwe2k26-part-donors.json",
    "src/data/customize-wiring.ts",
    "src/data/caw2k26.ts",
    "src/data/caw2k26-parts.ts",
    "src/data/caw2k26-parts-wiring.ts",
    "src/data/layers.ts",
    "src/data/schemas.ts",
    "src/data/model_sources.ts",
    "src/data/model_sources.json",
    "src/pages/CreationSuite.tsx",
    "src/types/character.ts",
    "src/components/ThreePreview.tsx",
    "src/components/wwe2k/BodyPartsScreen.tsx",
    "src/components/wwe2k/UpperBodyScreen.tsx",
    "src/components/wwe2k/LowerBodyScreen.tsx",
    "src/components/wwe2k/AttireScreen.tsx",
    "src/components/wwe2k/PartBrowser.tsx",
    "src/components/wwe2k/PlacementPanel.tsx",
    "src/components/wwe2k/LayerStackPanel.tsx",
    "src/components/wwe2k/K2Shell.tsx",
    "src/components/wwe2k/K2CategoryList.tsx",
    "src/components/wwe2k/K2SearchSort.tsx",
    "src/components/wwe2k/k2Theme.ts",
]


def gh_api(path, method="GET"):
    cmd = ["gh", "api", path, "--method", method]
    r = subprocess.run(cmd, capture_output=True, text=True, timeout=900)
    if r.returncode != 0:
        print(f"gh api {path} FAILED:\n{r.stderr[:2000]}", file=sys.stderr)
        sys.exit(1)
    return json.loads(r.stdout)


def main():
    if not os.environ.get("GH_TOKEN"):
        print("GH_TOKEN not set — export it from the .env first", file=sys.stderr)
        sys.exit(1)
    os.makedirs(TREE, exist_ok=True)
    head = gh_api(f"/repos/mhvnsnt/Bannon/branches/{BASE_BRANCH}")
    base_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"base {BASE_BRANCH}: {base_sha}")
    # Per-directory trees (non-recursive): the repo's recursive tree is
    # too big for the sandbox proxy (truncated JSON). Walk only the
    # directories the wanted files live in.
    def tree_paths(tsha, prefix=""):
        t = gh_api(f"/repos/mhvnsnt/Bannon/git/trees/{tsha}")
        out = {}
        for e in t["tree"]:
            p = (prefix + e["path"]) if prefix else e["path"]
            if e["type"] == "blob":
                out[p] = e["sha"]
        return out, {e["path"]: e["sha"] for e in t["tree"] if e["type"] == "tree"}

    by_path, subdirs = tree_paths(tree_sha)
    for d in ["tools", "assets", "docs", "src"]:
        if d in subdirs:
            b2, s2 = tree_paths(subdirs[d], d + "/")
            by_path.update(b2)
            for dd, tsha in s2.items():
                if d + "/" + dd in ("tools/bricks-2k26", "tools/customize",
                                    "assets/creation", "src/data",
                                    "src/components", "src/pages",
                                    "src/types"):
                    b3, s3 = tree_paths(tsha, d + "/" + dd + "/")
                    by_path.update(b3)
                    for ddd, tsha3 in s3.items():
                        if d + "/" + dd + "/" + ddd == "src/components/wwe2k":
                            b4, _ = tree_paths(tsha3, d + "/" + dd + "/" + ddd + "/")
                            by_path.update(b4)
    blobs = {}
    for name in WANT:
        sha = by_path.get(name)
        if not sha:
            print(f"  SKIP {name}: not in the base tree")
            continue
        blob = gh_api(f"/repos/mhvnsnt/Bannon/git/blobs/{sha}")
        assert blob.get("encoding") == "base64", blob.get("encoding")
        raw = base64.b64decode(blob["content"])
        out = os.path.join(TREE, name)
        os.makedirs(os.path.dirname(out), exist_ok=True)
        with open(out, "wb") as f:
            f.write(raw)
        blobs[name] = sha
        print(f"  {name}: {len(raw)} bytes (blob {sha[:12]})")
    with open(os.path.join(TREE, "BASE_SHA.txt"), "w") as f:
        f.write(base_sha + "\n")
    with open(os.path.join(TREE, "BASE_BLOBS.json"), "w") as f:
        json.dump({"base_sha": base_sha, "blobs": blobs}, f, indent=1)
    print("BASE_SHA.txt + BASE_BLOBS.json written — now run splice.py")


if __name__ == "__main__":
    main()
