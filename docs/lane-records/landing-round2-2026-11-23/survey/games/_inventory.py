#!/usr/bin/env python3
"""Inventory the 24 lane-3 workdirs: path, size, sha256, git-blob-sha1."""
import hashlib, json, os, sys

WS = os.path.expanduser("~/workspace")
DIRS = ["ps2-arcade","ps2-player-push","toukon-english","vpw2-english-complete",
 "koc2-english","koc2-vpw2-moveside","no-mercy-reextract","no-mercy-rom",
 "duckstation","emulatorjs-upstream","godwithin-sources","godwithin-build",
 "godwithin-we-devilwithin","uvpw-reverse-engineering","wrestling-full-pull",
 "wrestling-game-coverage","2k26-extraction","2k26-preextracted-hunt",
 "pac-toolchain","steam-games-list","koc2-disk-decision","koc2-download-link",
 "koc2-newer-models","koc2-bodytex-map"]
SKIP_DIRS = {"__pycache__", ".git", "node_modules", ".cache", ".venv", "venv"}
SKIP_SUFFIX = (".pyc", ".pyo")

def hash_file(path):
    h256 = hashlib.sha256()
    h1 = hashlib.sha1()
    size = os.path.getsize(path)
    h1.update(b"blob %d\x00" % size)
    with open(path, "rb") as f:
        while True:
            b = f.read(1 << 20)
            if not b:
                break
            h256.update(b)
            h1.update(b)
    return size, h256.hexdigest(), h1.hexdigest()

out = []
skipped = 0
for d in DIRS:
    root = os.path.join(WS, d)
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [x for x in dirnames if x not in SKIP_DIRS]
        for fn in filenames:
            if fn.endswith(SKIP_SUFFIX) or fn in (".DS_Store", "Thumbs.db"):
                skipped += 1
                continue
            p = os.path.join(dirpath, fn)
            rel = os.path.relpath(p, WS)
            try:
                size, s256, gsha = hash_file(p)
            except OSError as e:
                print("ERR", rel, e, file=sys.stderr)
                continue
            out.append({"group": d, "path": rel, "size": size,
                        "sha256": s256, "gitsha": gsha})
    print("done", d, file=sys.stderr)

outp = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/games/_inventory.json")
with open(outp, "w") as f:
    json.dump(out, f)
print("files:", len(out), "skipped junk:", skipped,
      "total bytes:", sum(x["size"] for x in out))
