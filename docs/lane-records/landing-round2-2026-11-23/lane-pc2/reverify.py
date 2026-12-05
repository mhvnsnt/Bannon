#!/usr/bin/env python3
"""PC-2 push-time re-verify (task-critical): the banks-neither / previews-neither
lists were computed against cached trees. Re-check against FRESH trees:

  banks:    FRESH WH teardown/virtual-pro-wrestling-2/animations/clips/ +
            teardown/wwf-no-mercy/animations/clips/ subtrees (recursive).
            neither-list (5,755) must match 0 WH blobs; skipped set (15,753)
            must match ALL (they stay skipped).
  previews: FRESH Bannon muse/wrestling-arcade full tree (recursive).
            neither-list (8,978) must match 0 arcade blobs; skipped set (1,175,
            the #520 nm-deploy set) must match ALL.

Local hashes are git blob SHA1s, hashed fresh from disk. Any neither-file that
now matches a repo blob is DROPPED from pc2.tsv (rewritten + slices rebuilt)
and reported. Exits non-zero on any unexpected result.
"""
import hashlib, json, os, sys, time, urllib.error
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

WS = os.path.expanduser("~/workspace")
BASE = os.path.join(WS, "landing-round2-2026-11-23")
LANE = os.path.join(BASE, "lane-pc2")
WH = "mhvnsnt/western-heart"
BN = "mhvnsnt/Bannon"
AKI = os.path.join(WS, "preview-clips/aki-n64")

def blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(b"blob %d\0" % size)
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def tree_get(url, what):
    for attempt, wait in enumerate([0, 10, 30, 60, 120]):
        if wait:
            print(f"    {what}: retry {attempt}/4 after {wait}s...", flush=True)
            time.sleep(wait)
        try:
            return req(url)
        except urllib.error.HTTPError as e:
            if e.code >= 500 and attempt < 4:
                print(f"    {what}: HTTP {e.code} (transient?) — retrying", flush=True)
                continue
            raise
    raise SystemExit(f"{what}: failed after retries")

def subtree_blobs(repo, parent_path, name, ref="main"):
    """Blob-SHA set of a subtree, located via the contents API on its parent."""
    listing = req(f"/repos/{repo}/contents/{parent_path}?ref={ref}")
    sha = None
    for e in listing:
        if e["name"] == name and e["type"] == "dir":
            sha = e["sha"]
    assert sha, f"{parent_path}/{name} not found on {repo}@{ref}"
    tree = tree_get(f"/repos/{repo}/git/trees/{sha}?recursive=1",
                    f"{repo}:{parent_path}/{name}")
    assert not tree.get("truncated"), f"subtree tree truncated: {parent_path}/{name}"
    blobs = {t["sha"] for t in tree["tree"] if t["type"] == "blob"}
    print(f"  {repo}:{parent_path}/{name}: {len(blobs)} blobs (fresh)")
    return blobs

def walk_rel(subdir):
    """{relpath (preview-clips/aki-n64/...) : abspath} for all files under subdir."""
    out = {}
    d = os.path.join(AKI, subdir)
    for r, _, fs in os.walk(d):
        for f in fs:
            p = os.path.join(r, f)
            out[os.path.relpath(p, WS)] = p
    return out

def load_neither(tsv):
    return {l.split("\t")[0] for l in open(tsv) if l.strip()}

def main():
    # --- fresh trees ---
    print("fetching fresh WH clips subtrees...")
    wh_blobs = set()
    wh_blobs |= subtree_blobs(WH, "teardown/virtual-pro-wrestling-2/animations", "clips")
    wh_blobs |= subtree_blobs(WH, "teardown/wwf-no-mercy/animations", "clips")
    print(f"  WH clips subtrees total: {len(wh_blobs)} distinct blobs")
    print("fetching fresh Bannon arcade full tree...")
    arc = tree_get(f"/repos/{BN}/git/trees/muse/wrestling-arcade?recursive=1",
                   "Bannon arcade tree")
    assert not arc.get("truncated"), "arcade tree truncated!"
    arc_blobs = {t["sha"] for t in arc["tree"] if t["type"] == "blob"}
    print(f"  arcade tree: {len(arc_blobs)} blobs (fresh)")

    # --- local hashes ---
    banks_disk = walk_rel("banks")
    prev_disk = walk_rel("previews")
    print(f"local disk: banks {len(banks_disk)} files, previews {len(prev_disk)} files")
    banks_neither = load_neither(os.path.join(BASE, "survey/round3/inventory/groups/PC2-banks.tsv"))
    prev_neither = load_neither(os.path.join(BASE, "survey/round3/inventory/groups/PC2-previews.tsv"))
    print(f"neither lists: banks {len(banks_neither)}, previews {len(prev_neither)}")
    banks_skip = set(banks_disk) - banks_neither
    prev_skip = set(prev_disk) - prev_neither
    print(f"skipped sets: banks {len(banks_skip)} (expect 15753), "
          f"previews {len(prev_skip)} (expect 1175)")
    assert len(banks_skip) == 15753, f"banks skipped count moved: {len(banks_skip)}"
    assert len(prev_skip) == 1175, f"previews skipped count moved: {len(prev_skip)}"
    assert banks_neither <= set(banks_disk), "banks neither-list has files not on disk!"
    assert prev_neither <= set(prev_disk), "previews neither-list has files not on disk!"

    print("hashing local banks + previews (fresh git blob SHA1s)...")
    t0 = time.time()
    hashes = {}
    for rel, p in list(banks_disk.items()) + list(prev_disk.items()):
        hashes[rel] = blob_sha(p)
    print(f"  hashed {len(hashes)} files in {time.time()-t0:.0f}s")
    json.dump(hashes, open(os.path.join(LANE, "reverify_hashes.json"), "w"))

    # --- banks checks ---
    banks_now_in_wh = [r for r in banks_neither if hashes[r] in wh_blobs]
    banks_skip_missing = [r for r in banks_skip if hashes[r] not in wh_blobs]
    print(f"banks neither-list now matching WH: {len(banks_now_in_wh)} "
          f"(must be 0 — else drop from manifest)")
    print(f"banks skipped-set NOT in WH: {len(banks_skip_missing)} "
          f"(must be 0 — else the skip was wrong)")
    for r in banks_now_in_wh[:10]:
        print(f"  !! banks neither now in WH: {r}")
    for r in banks_skip_missing[:10]:
        print(f"  !! banks skipped NOT in WH: {r} — LAND IT? (was skipped)")

    # --- previews checks ---
    prev_now_in_arc = [r for r in prev_neither if hashes[r] in arc_blobs]
    prev_skip_missing = [r for r in prev_skip if hashes[r] not in arc_blobs]
    print(f"previews neither-list now matching arcade: {len(prev_now_in_arc)} (must be 0)")
    print(f"previews skipped-set NOT in arcade: {len(prev_skip_missing)} (must be 0)")
    for r in prev_now_in_arc[:10]:
        print(f"  !! previews neither now in arcade: {r}")
    for r in prev_skip_missing[:10]:
        print(f"  !! previews skipped NOT in arcade: {r} — LAND IT? (was skipped)")

    # --- drops: neither-files that now match a repo blob ---
    drops = set(banks_now_in_wh) | set(prev_now_in_arc)
    if drops:
        print(f"DROPPING {len(drops)} files from pc2.tsv (now in a repo)")
        rows = [l.rstrip("\n").split("\t")
                for l in open(os.path.join(LANE, "pc2.tsv"))]
        kept = [r for r in rows if r[0] not in drops]
        with open(os.path.join(LANE, "pc2.tsv"), "w") as f:
            for r in kept:
                f.write("\t".join(r) + "\n")
        json.dump(sorted(drops), open(os.path.join(LANE, "reverify_drops.json"), "w"), indent=1)
        print(f"pc2.tsv rewritten: {len(rows)} -> {len(kept)} rows. "
              "REBUILD slices.json before pushing (re-run build_manifest.py "
              "after removing the dropped rows from the group lists — manual).")
        sys.exit(3)

    # --- skipped-but-missing: files the surveys said were in-repo but aren't ---
    # These would be LAND candidates the neither-lists excluded. Report loudly;
    # do NOT auto-add (the task says trust the lists; a miss here needs a
    # coordinator decision because it contradicts two surveys).
    if banks_skip_missing or prev_skip_missing:
        print("!! SKIPPED-BUT-MISSING files found — the surveys said these were "
              "in-repo, but the fresh trees disagree. NOT auto-added; report to "
              "coordinator.")
        json.dump({"banks": sorted(banks_skip_missing),
                   "previews": sorted(prev_skip_missing)},
                  open(os.path.join(LANE, "reverify_skip_missing.json"), "w"), indent=1)
        sys.exit(4)

    print("REVERIFY OK — neither-lists confirmed against fresh trees; "
          "no drops, no skipped-but-missing.")

if __name__ == "__main__":
    main()
