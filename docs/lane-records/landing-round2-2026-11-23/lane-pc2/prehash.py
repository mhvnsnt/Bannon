#!/usr/bin/env python3
"""Pre-build local_shas.json (dest -> git blob SHA1) for verify_branch.py,
reusing the fresh reverify_hashes.json for banks+previews and hashing the rest
(clips/maps/toplevel/manifest) fresh. Run during a push/wait window so the
final verify is fast. Safe to re-run (rebuilds the cache from scratch).
"""
import hashlib, json, os

WS = os.path.expanduser("~/workspace")
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc2")

def blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(b"blob %d\0" % size)
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def main():
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, "pc2.tsv"))]
    reuse = {}
    rp = os.path.join(LANE, "reverify_hashes.json")
    if os.path.isfile(rp):
        reuse = json.load(open(rp))
        print(f"reusing {len(reuse)} fresh hashes from reverify")
    want, hashed, reused = {}, 0, 0
    for src, dest, _ in rows:
        if src in reuse:
            want[dest] = reuse[src]
            reused += 1
        else:
            p = src if os.path.isabs(src) else os.path.join(WS, src)
            want[dest] = blob_sha(p)
            hashed += 1
    assert len(want) == len(rows)
    json.dump(want, open(os.path.join(LANE, "local_shas.json"), "w"))
    print(f"local_shas.json: {len(want)} entries ({reused} reused, {hashed} hashed fresh)")

if __name__ == "__main__":
    main()
