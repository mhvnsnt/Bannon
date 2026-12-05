#!/usr/bin/env python3
"""Disk-clear lane: cross-check stage1b manifest vs lane-conversion/out/ local files.
Reads only; computes git blob SHAs (sha1 of 'blob <len>\\0' + content) for sample files.
Writes results to out_manifest_check.json in this workdir.
"""
import json, os, hashlib

OUT = "/home/hatch/workspace/arcade-fight-move-2k26/lane-conversion/out/assets/moves/2k26/clips-animit"
MAN = "/home/hatch/workspace/bannon-moveset-preview/stages/stage1b/manifest-main-7692.json"

def blob_sha(path):
    with open(path, "rb") as f:
        data = f.read()
    h = hashlib.sha1()
    h.update(b"blob %d\0" % len(data))
    h.update(data)
    return h.hexdigest(), len(data)

man = json.load(open(MAN))
entries = {e["file"]: e for e in man["entries"]}
print("manifest entries:", len(entries), "manifest total_bytes:", man["total_bytes"])

local = {}
for fn in os.listdir(OUT):
    p = os.path.join(OUT, fn)
    local[fn] = os.path.getsize(p)
print("local files:", len(local), "local bytes:", sum(local.values()))

# cross-check: name + size
missing_local = [f for f in entries if f not in local]
extra_local = [f for f in local if f not in entries]
size_mismatch = [f for f in entries if f in local and entries[f]["bytes"] != local[f]]
print("in manifest but NOT local:", len(missing_local))
print("local but NOT in manifest:", len(extra_local))
print("size mismatches:", len(size_mismatch))
print("sample missing:", missing_local[:5])
print("sample extra:", extra_local[:5])
print("sample size mismatch:", size_mismatch[:5])

# blob SHAs for a deterministic sample: first 10 sorted local files
sample = sorted(local)[:10]
shas = {}
for fn in sample:
    s, n = blob_sha(os.path.join(OUT, fn))
    shas[fn] = {"blob_sha": s, "bytes": n}
print("sample blob SHAs:")
for fn, v in shas.items():
    print(" ", fn, v["blob_sha"], v["bytes"])

json.dump({
    "manifest_entries": len(entries),
    "manifest_total_bytes": man["total_bytes"],
    "local_files": len(local),
    "local_bytes": sum(local.values()),
    "missing_local": missing_local,
    "extra_local": extra_local,
    "size_mismatch": size_mismatch,
    "sample_shas": shas,
}, open("out_manifest_check.json", "w"), indent=1)
print("wrote out_manifest_check.json")
