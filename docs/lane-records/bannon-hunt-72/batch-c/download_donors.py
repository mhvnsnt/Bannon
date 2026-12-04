#!/usr/bin/env python3
"""Download donor GLBs from muse/web-upgrade via the raw API and verify
each on disk by size + git-blob SHA1 (computed in pure Python, no git)."""
import hashlib
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ghapi import raw_download

WORK = os.path.dirname(os.path.abspath(__file__))

WANT = {
    "assets/models/BANNON_rigged.glb": "donors/BANNON_rigged.glb",
    "assets/models/TYNESHIA_repaired.glb": "donors/TYNESHIA_repaired.glb",
    "assets/models/mdickie_char/MDICKIE_tinted.glb": "donors/MDICKIE_tinted.glb",
    "assets/models/STONE_CORE_rigged.glb": "donors/STONE_CORE_rigged.glb",
    "assets/models/2k26/ricochet/ricochet_pwg.glb": "donors/ricochet_pwg.glb",
    "assets/characters/cyborg_stick_up/cyborg_stick_up_attire01.glb": "donors/stick_up_attire01.glb",
    "assets/models/2k26/aj_styles/aj_styles_default.glb": "donors/aj_styles_default.glb",
    "assets/models/2k26/kelly_kelly/kelly_kelly_default.glb": "donors/kelly_kelly_default.glb",
}


def git_blob_sha(data):
    h = hashlib.sha1()
    h.update(b"blob %d\0" % len(data))
    h.update(data)
    return h.hexdigest()


def main():
    tree = json.load(open(os.path.join(WORK, "tree_webupgrade.json")))
    by = {e["path"]: e for e in tree["tree"]}
    ok = True
    for src, rel in WANT.items():
        dst = os.path.join(WORK, rel)
        exp = by[src]
        if os.path.exists(dst) and os.path.getsize(dst) == exp["size"]:
            data = open(dst, "rb").read()
            if git_blob_sha(data) == exp["sha"]:
                print(f"OK (cached) {rel} {len(data)} bytes")
                continue
            print(f"STALE {rel} — re-downloading")
        n = raw_download("muse/web-upgrade", src, dst)
        data = open(dst, "rb").read()
        sha = git_blob_sha(data)
        status = "OK" if (n == exp["size"] and sha == exp["sha"]) else "MISMATCH"
        if status != "OK":
            ok = False
        print(f"{status} {rel}: {n} bytes (expect {exp['size']}), "
              f"sha {sha[:12]} (expect {exp['sha'][:12]})")
    print("ALL VERIFIED" if ok else "FAILURES PRESENT")
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()
