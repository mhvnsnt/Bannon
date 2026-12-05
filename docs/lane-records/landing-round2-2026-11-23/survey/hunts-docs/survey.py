#!/usr/bin/env python3
"""SURVEY LANE 4 (hunts + reports + docs + misc) — read-only inventory.

Part A: walk scope dirs, compute size + sha256 + git-blob-sha1 per file.
Skips runtime junk (__pycache__, .git, node_modules, *.pyc, caches).
mpersona-scaffold: aggregate stats only (69k files, paused work) — no per-file rows.
Writes inventory.json to this script's dir.
"""
import hashlib
import json
import os
import sys

WS = os.path.expanduser("~/workspace")
OUT = os.path.dirname(os.path.abspath(__file__))

SKIP_DIRS = {"__pycache__", ".git", "node_modules", ".cache", ".venv", "venv",
             ".mypy_cache", ".pytest_cache", ".tox", "dist", "build", ".eggs"}
SKIP_SUFFIXES = (".pyc", ".pyo", ".DS_Store")

# scope dir -> proposed repo destination (prefix in target repo)
SCOPE = {
    "google-pro-max": ("Bannon", "docs/full-sweep-2026-11-21", "muse/web-upgrade"),
    "kishin-references": ("Bannon", "docs/kishin-references", "muse/web-upgrade"),
    "hall-nash-hunt": ("Bannon", "docs/hunts/hall-nash-hunt", "muse/web-upgrade"),
    "keychain-liger-hunt": ("Bannon", "docs/hunts/keychain-liger-hunt", "muse/web-upgrade"),
    "joemashups-pull": ("DRIVE", "joemashups-pull (Drive + manifest in repo)", "-"),
    "newer-models-round2": ("Bannon", "docs/hunts/newer-models-round2", "muse/web-upgrade"),
    "expanded-moves-pull": ("Bannon", "docs/expanded-moves-pull", "muse/web-upgrade"),
    "research_notes": ("Bannon", "docs/research-notes", "muse/web-upgrade"),
    "arcade-handoffs-2026-11-22": ("Bannon", "docs/handoffs", "muse/wrestling-arcade"),
    "claude-handoff-pickup": ("Bannon", "docs/claude-handoff-pickup", "muse/web-upgrade"),
    "predecoded-rule-rollout": ("Bannon", "docs/predecoded-rule-rollout", "muse/web-upgrade"),
    "predone-rule-repos": ("Bannon", "docs/predone-rule-repos", "muse/web-upgrade"),
    "sourcing-rule-repos": ("Bannon", "docs/sourcing-rule-repos", "muse/web-upgrade"),
    "western-heart-sourcing-rule": ("western-heart", "<repo-root working docs>", "main"),
    "github-evaluation": ("Bannon", "docs/github-evaluation", "muse/web-upgrade"),
    "gpu-inventory": ("Bannon", "docs/gpu-inventory", "muse/web-upgrade"),
    "grok-declined-items": ("Bannon", "docs/grok-declined-items", "muse/web-upgrade"),
    "gta-mods": ("DRIVE", "gta-mods (Drive + manifest in repo)", "-"),
    "concretedragon-itch": ("PAUSED", "concretedragon-itch (paused side project)", "-"),
    "money-machine": ("PAUSED", "money-machine (paused side project)", "-"),
    "nwc-souled-out-study": ("Bannon", "docs/nwc-souled-out-study", "muse/web-upgrade"),
    # survey-only conversion waves (Bannon-side via central wiring; no GLB landing planned)
    "joemashups-convert-wave2": ("SURVEY-ONLY", "joemashups-convert-wave2", "-"),
    "joemashups-convert-wave3b": ("SURVEY-ONLY", "joemashups-convert-wave3b", "-"),
}

TOPLEVEL_GLOBS = [
    "claude-handoff-*.md", "mpersona-batch*.txt", "mpersona-v*.txt",
    "muse-backup-staging*.manifest",
    "koc2-english-push.muse-github-snapshot-sync.json",
    "western-heart-coverage.muse-github-snapshot-sync.json",
]


def git_blob_sha1(path, size):
    h = hashlib.sha1()
    h.update(b"blob %d\x00" % size)
    with open(path, "rb") as f:
        while True:
            b = f.read(1 << 20)
            if not b:
                break
            h.update(b)
    return h.hexdigest()


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        while True:
            b = f.read(1 << 20)
            if not b:
                break
            h.update(b)
    return h.hexdigest()


def hash_both(path, size):
    """One pass, both digests."""
    s = hashlib.sha256()
    g = hashlib.sha1()
    g.update(b"blob %d\x00" % size)
    with open(path, "rb") as f:
        while True:
            b = f.read(1 << 20)
            if not b:
                break
            s.update(b)
            g.update(b)
    return s.hexdigest(), g.hexdigest()


def walk_group(root):
    rows = []
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in SKIP_DIRS]
        for fn in sorted(filenames):
            if fn.endswith(SKIP_SUFFIXES):
                continue
            p = os.path.join(dirpath, fn)
            rel = os.path.relpath(p, WS)
            try:
                size = os.path.getsize(p)
            except OSError:
                continue
            rows.append((rel, p, size))
    return rows


def main():
    inv = {"groups": {}, "toplevel": []}
    import glob as globmod
    for name, (repo, dest, base) in sorted(SCOPE.items()):
        root = os.path.join(WS, name)
        if not os.path.isdir(root):
            inv["groups"][name] = {"repo": repo, "dest": dest, "base": base,
                                   "exists": False, "files": [], "total_bytes": 0}
            continue
        files = walk_group(root)
        total = sum(s for _, _, s in files)
        rows = []
        for rel, p, size in files:
            sha256, blob = hash_both(p, size)
            rows.append({"path": rel, "size": size, "sha256": sha256, "blob_sha": blob})
        inv["groups"][name] = {"repo": repo, "dest": dest, "base": base,
                               "exists": True, "files": rows, "total_bytes": total}
        print(f"{name}: {len(rows)} files, {total/1048576:.2f} MiB", flush=True)
    # top-level files
    for pat in TOPLEVEL_GLOBS:
        for p in sorted(globmod.glob(os.path.join(WS, pat))):
            size = os.path.getsize(p)
            sha256, blob = hash_both(p, size)
            inv["toplevel"].append({"path": os.path.relpath(p, WS), "size": size,
                                    "sha256": sha256, "blob_sha": blob})
    print(f"toplevel: {len(inv['toplevel'])} files", flush=True)
    with open(os.path.join(OUT, "inventory.json"), "w") as f:
        json.dump(inv, f, indent=1)
    print("wrote inventory.json", flush=True)


if __name__ == "__main__":
    main()
