#!/usr/bin/env python3
"""Lane (d) fetch helper — Data API reads only, no writes.

Uses push.py's token loader + api() (same as the combat lane).
Never prints the token.

Usage:
  python3 fetch.py --head                 # live head of muse/web-upgrade
  python3 fetch.py --pr438                # PR #438 state
  python3 fetch.py --spec                 # docs/controls_and_mechanics_spec.md @ web-upgrade -> fetch/spec/
  python3 fetch.py --blob-shas            # blob SHAs of the 6 PR-2 files @ muse/k26-combat-engine-pr2
  python3 fetch.py --all                  # all of the above
"""
import argparse
import base64
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import push  # noqa: E402  (api_push.py copy; provides load_token + api)

REPO = "mhvnsnt/Bannon"
HERE = os.path.dirname(os.path.abspath(__file__))

PR2_FILES = [
    "BANNON_v150.html",
    "BANNON_v150.src.html",
    "assets/moves/combat_clip_map.json",
    "docs/K26-COMBAT.md",
    "tools/retarget/bricks/BANNON_K26_COMBAT.js",
    "tools/retarget/inject_k26_combat.py",
]


def get_branch_head(branch):
    _, b = push.api("GET", f"/repos/{REPO}/branches/{branch}")
    return b["commit"]["sha"]


def tree_entries(tree_sha):
    _, t = push.api("GET", f"/repos/{REPO}/git/trees/{tree_sha}")
    return {e["path"]: e for e in t["tree"]}


def blob_sha_at(ref, path):
    """Blob SHA for path at ref, via non-recursive tree walks (no big downloads)."""
    head_sha = get_branch_head(ref)
    _, commit = push.api("GET", f"/repos/{REPO}/git/commits/{head_sha}")
    tree_sha = commit["tree"]["sha"]
    parts = path.split("/")
    for part in parts[:-1]:
        entries = tree_entries(tree_sha)
        ent = entries.get(part)
        if not ent or ent["type"] != "tree":
            raise SystemExit(f"dir {part} not found under {path} at {ref}")
        tree_sha = ent["sha"]
    entries = tree_entries(tree_sha)
    ent = entries.get(parts[-1])
    if not ent or ent["type"] != "blob":
        raise SystemExit(f"blob {path} not found at {ref}")
    return ent["sha"]


def fetch_file(ref, path, out_path):
    """Download one file via the contents API (base64). Fine for docs/smaller files."""
    _, c = push.api("GET", f"/repos/{REPO}/contents/{path}?ref={ref}")
    if c.get("encoding") != "base64":
        raise SystemExit(f"unexpected encoding for {path}: {c.get('encoding')}")
    raw = base64.b64decode(c["content"])
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    with open(out_path, "wb") as f:
        f.write(raw)
    return len(raw), c["sha"]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--head", action="store_true")
    ap.add_argument("--pr438", action="store_true")
    ap.add_argument("--spec", action="store_true")
    ap.add_argument("--blob-shas", action="store_true")
    ap.add_argument("--all", action="store_true")
    args = ap.parse_args()
    push.TOKEN = push.load_token()
    do_all = args.all or not (args.head or args.pr438 or args.spec or args.blob_shas)

    if args.head or do_all:
        head = get_branch_head("muse/web-upgrade")
        print(f"HEAD muse/web-upgrade: {head}")

    if args.pr438 or do_all:
        _, pr = push.api("GET", f"/repos/{REPO}/pulls/438")
        print(f"PR #438: state={pr['state']} merged={pr.get('merged_at') is not None} "
              f"mergeable={pr.get('mergeable')} head={pr['head']['sha'][:12]} "
              f"base={pr['base']['sha'][:12]} title={pr['title']!r}")

    if args.spec or do_all:
        out = os.path.join(HERE, "fetch", "spec", "controls_and_mechanics_spec.md")
        n, sha = fetch_file("muse/web-upgrade",
                            "docs/controls_and_mechanics_spec.md", out)
        print(f"SPEC: {n} bytes, blob {sha[:12]} -> {out}")

    if args.blob_shas or do_all:
        ref = "muse/k26-combat-engine-pr2"
        out = {}
        for p in PR2_FILES:
            sha = blob_sha_at(ref, p)
            out[p] = sha
            print(f"BLOB {ref} {p}: {sha}")
        with open(os.path.join(HERE, "fetch438_blob_shas.json"), "w") as f:
            json.dump({"ref": ref, "blobs": out}, f, indent=2)


if __name__ == "__main__":
    main()
