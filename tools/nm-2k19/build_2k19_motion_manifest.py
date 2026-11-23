#!/usr/bin/env python3
"""Build the WWE 2K19 motion manifest for the Bannon move library.

Inputs:
  - western-heart tree (teardown/wwe2k19/extracted/ingame/motion: 1,000 .bin)
  - stage/src/western-heart/teardown/wwe2k19/FILES-SHA256.txt (sha256 per file)

Output: data/assets/moves/2k19/motion-manifest.json

The motion .bin bytes are NOT pulled (22.4 MB of opaque YANM blobs whose
keyframe VALUES are not decoded yet — yanm.py reads structure only).
This manifest indexes them by path/size/sha256 with honest status, so the
lookup brick can resolve a motion id to its WH source and the YANM
keyframe-decode follow-up has its work list.
"""
import hashlib
import json
import os

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(WORK, "stage", "src", "western-heart", "teardown", "wwe2k19")
WH_TREE_DIR = os.path.expanduser("~/workspace/bannon-pullin-all/western-heart")
OUT = os.path.join(WORK, "data", "assets", "moves", "2k19")
os.makedirs(OUT, exist_ok=True)

tree = json.load(open(os.path.join(WH_TREE_DIR, "tree-td-wwe2k19.json")))
motion = {}
for e in tree.get("tree", []):
    if e.get("type") == "blob" and e["path"].startswith("extracted/ingame/motion/"):
        motion[e["path"]] = {"size": e.get("size", 0), "blob_sha": e["sha"]}

# FILES-SHA256.txt: sha256sum-style lines ("<sha>  <path>" or "<sha> *<path>")
sha_by_path = {}
sha_path = os.path.join(SRC, "FILES-SHA256.txt")
if os.path.exists(sha_path):
    with open(sha_path) as f:
        for line in f:
            line = line.rstrip("\n")
            if len(line) < 66:
                continue
            sha, _, rest = line[:64], line[64:66], line[66:]
            p = rest.lstrip("*").strip()
            sha_by_path[p] = sha
    # paths in FILES-SHA256 are "./"-prefixed, relative to extracted/
    # (e.g. "./ingame/motion/body/50_mpc/.../C352.bin")
    print(f"FILES-SHA256: {len(sha_by_path)} entries")

entries = []
n_empty = 0
for path in sorted(motion):
    info = motion[path]
    rel = path  # already relative to teardown/wwe2k19/
    # FILES-SHA256 keys look like "./ingame/motion/..."; our path is
    # "extracted/ingame/motion/...".
    sha = sha_by_path.get("./" + rel[len("extracted/"):])
    if info["size"] == 0:
        n_empty += 1
    # motion id: the C###.bin stem, e.g. C350
    stem = os.path.basename(path).rsplit(".", 1)[0]
    entries.append({
        "motion_id": stem,
        "file": path,
        "size_bytes": info["size"],
        "sha256": sha,
        "source_blob_sha": info["blob_sha"],
        "source": f"teardown/wwe2k19/{path}",
        "status": "empty" if info["size"] == 0 else "yanm-keyframes-pending",
        "yanm": {"parsed": False,
                 "reason": ("empty file" if info["size"] == 0
                            else "YANM keyframe values not decoded yet — "
                                 "tools/nm-2k19/yanm.py reads structure only; "
                                 "see tools/nm-2k19/YOBJ-YANM.md build plan")},
    })

out = {
    "_meta": {
        "source": "WWE 2K19 extracted ingame motion (western-heart teardown/wwe2k19, batch-1 extraction, PRs #1480/#1481/#1483)",
        "built_by": "tools/nm-2k19/build_2k19_motion_manifest.py",
        "parser": "tools/nm-2k19/yanm.py (structure only — bone entries, channels, frame counts; keyframe VALUES not decoded)",
        "counts": {"motions": len(entries), "empty_files": n_empty,
                   "non_empty": len(entries) - n_empty,
                   "total_bytes": sum(e["size_bytes"] for e in entries)},
        "status": "yanm-keyframes-pending",
        "note": ("Motion .bin bytes stay in western-heart (referenced, not copied): "
                 "pulling 22.4 MB of opaque blobs Bannon cannot play yet adds nothing. "
                 "When the YANM keyframe decode lands, this manifest is the work list "
                 "and the lookup brick resolves motion ids to converted clips."),
        "coordination": ("Bannon's existing 2K pipes are 2K26 CAK/AnimIT (a different "
                         "format family). This Yuke's PAC/YOBJ/YANM toolchain is "
                         "complementary, not a second 2K pipeline — it handles the "
                         "2K19-era Yuke's formats Bannon's pipes do not."),
    },
    "entries": entries,
}
with open(os.path.join(OUT, "motion-manifest.json"), "w") as f:
    json.dump(out, f, indent=1)
print(f"2K19 motion manifest: {len(entries)} entries ({n_empty} empty), "
      f"{sum(e['size_bytes'] for e in entries)/1e6:.2f} MB total")
