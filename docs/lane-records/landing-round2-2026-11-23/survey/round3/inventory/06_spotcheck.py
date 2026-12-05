#!/usr/bin/env python3
"""Round-3 inventory reconciliation — step 6: spot-checks.
The task asks for 20-file samples on the 5 largest LAND-GITHUB groups; there
is exactly ONE new LAND-GITHUB group (5 files), so: verify all 5 NEW files,
plus 20-file samples of the largest not-in-repo verdict groups (PLANNED-PC2,
IN-FLIGHT-PC1, LAND-DRIVE), plus a 20-file ALREADY-IN-REPO positive control.
Every sampled file is RE-HASHED fresh from disk (bypassing hashes.tsv) and
re-looked-up in the saved fresh trees — proving absence verdicts are not
stale-tree artifacts and presence verdicts are real."""
import os, json, hashlib, random
from collections import defaultdict

W = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/inventory")
HOME = "/home/hatch"
TREES = os.path.join(W, "_trees")

def git_blob_sha(abspath):
    size = os.path.getsize(abspath)
    h = hashlib.sha1()
    h.update(b"blob %d\x00" % size)
    with open(abspath, "rb") as f:
        while True:
            chunk = f.read(8 * 1024 * 1024)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()

def load_tree_file(fn, prefix, blobmap):
    with open(os.path.join(TREES, fn)) as f:
        d = json.load(f)
    if isinstance(d, dict) and "blobmap" in d:
        items = d["blobmap"].items()
    else:
        items = [(e["path"], e["sha"]) for e in d.get("tree", []) if e.get("type") == "blob"]
    for p, sha in items:
        blobmap.setdefault(sha, []).append(f"{prefix}{p}")

allmap = {}
load_tree_file("Bannon__arcade_full.json", "arcade:", allmap)
load_tree_file("WH__koc2raw__raw__king-of-colosseum-2__jp.json", "koc2raw:raw/king-of-colosseum-2/jp/", allmap)
for fn in sorted(os.listdir(TREES)):
    if fn.startswith("Bannon__webup__") and fn.endswith(".json"):
        sub = fn[len("Bannon__webup__"):-len(".json")].replace("__", "/")
        load_tree_file(fn, f"webup:{sub}/", allmap)
    if fn.startswith("WH__main__teardown__") and fn.endswith(".json"):
        sub = "teardown/" + fn[len("WH__main__teardown__"):-len(".json")].replace("__", "/")
        load_tree_file(fn, f"WH:{sub}/", allmap)
with open(os.path.expanduser("~/workspace/bannon-sweep-6/inventory/repo_tree.tsv")) as f:
    for line in f:
        sha, size, path = line.rstrip("\n").split("\t")
        allmap.setdefault(sha, []).append(f"main:{path}")
with open(os.path.join(TREES, "Bannon__main_delta_blobs.json")) as f:
    for sha, paths in json.load(f).items():
        for p in paths:
            allmap.setdefault(sha, []).append(f"main(delta):{p}")
print(f"combined tree blobs: {len(allmap)}")

verdicts = json.load(open(os.path.join(W, "verdicts.json")))
hashes = {}
with open(os.path.join(W, "hashes.tsv")) as f:
    for line in f:
        p, size, sha, src = line.rstrip("\n").split("\t")
        hashes[p] = sha

random.seed(7)
groups = {}
for vd in ("PLANNED-PC2", "IN-FLIGHT-PC1", "LAND-DRIVE"):
    pool = sorted(p for p, (v, _, _) in verdicts.items() if v == vd)
    groups[vd] = random.sample(pool, 20)
groups["LAND-GITHUB-NEW"] = sorted(p for p, (v, _, _) in verdicts.items() if v == "LAND-GITHUB-NEW")
groups["ALREADY-IN-REPO (positive control)"] = random.sample(
    sorted(p for p, (v, _, _) in verdicts.items() if v == "ALREADY-IN-REPO"), 20)

results = {}
for gname, paths in groups.items():
    expect_absent = "positive control" not in gname
    ok = 0
    fails = []
    for p in paths:
        fresh = git_blob_sha(os.path.join(HOME, "workspace", p))
        if fresh != hashes[p]:
            fails.append((p, "HASH-DRIFT", fresh, hashes[p]))
            continue
        found = fresh in allmap
        if expect_absent and found:
            fails.append((p, "UNEXPECTEDLY-PRESENT", allmap[fresh][:2], ""))
        elif not expect_absent and not found:
            fails.append((p, "UNEXPECTEDLY-ABSENT", "", ""))
        else:
            ok += 1
    results[gname] = {"sampled": len(paths), "pass": ok, "fail": len(fails), "fails": fails}
    print(f"{gname:35s} sampled={len(paths):3d} pass={ok:3d} fail={len(fails)}")
    for f in fails:
        print(f"    FAIL {f}")

json.dump(results, open(os.path.join(W, "spotcheck.json"), "w"), indent=1)
total_fail = sum(r["fail"] for r in results.values())
print(f"\nTOTAL: {sum(r['sampled'] for r in results.values())} sampled, "
      f"{sum(r['pass'] for r in results.values())} pass, {total_fail} fail")
print("WROTE spotcheck.json")
