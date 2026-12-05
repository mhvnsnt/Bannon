#!/usr/bin/env python3
"""Round-3 small-groups landing lane (R3-L1): build the 5 PR manifests.

Reads: S2 images manifest, S1 hidden manifest, S3 remainder plan (group rules).
Writes: lane-r3-small/pr{1..5}.tsv  (abs-src TAB dest TAB size) + pr5 notes.
Applies coordinator rulings F1-F5 + D8. No API calls here (offline); the
F1 identification uses the cached arcade tree (merges only add, so presence
holds) and is re-verified against a fresh fetch before pushing PR1.
"""
import csv, hashlib, json, os, sys

WS = os.path.expanduser("~/workspace")
LANE = os.path.join(WS, "landing-round2-2026-11-23", "lane-r3-small")
S2 = os.path.join(WS, "landing-round2-2026-11-23", "survey", "round3", "images", "manifest.tsv")
S1 = os.path.join(WS, "landing-round2-2026-11-23", "survey", "round3", "hidden", "manifest.tsv")
ARCADE_TREE = os.path.join(WS, "landing-round2-2026-11-23", "survey", "round3", "_trees", "bannon_arcade_full_14f9b18a7e.json")

def blob_sha(path):
    with open(path, "rb") as f:
        data = f.read()
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest(), len(data)

def load_tree_blobs():
    d = json.load(open(ARCADE_TREE))
    tree = d.get("tree", d) if isinstance(d, dict) else d
    blobs = {}  # path -> sha
    for e in tree:
        if e.get("type") == "blob":
            blobs[e["path"]] = e["sha"]
    return blobs

def write_tsv(name, rows):
    p = os.path.join(LANE, name)
    with open(p, "w") as f:
        for src, dest, size in rows:
            f.write(f"{src}\t{dest}\t{size}\n")
    return p

def check_exists(rows, label):
    missing = [s for s, _, _ in rows if not os.path.isfile(s)]
    if missing:
        print(f"  !! {label}: {len(missing)} MISSING on disk:")
        for m in missing[:10]:
            print("     ", m)
        sys.exit(1)

# ---------------- S2 manifest ----------------
s2 = list(csv.DictReader(open(S2), delimiter="\t"))
s2_land = [r for r in s2 if r["verdict"] == "LAND"]
s2_land_srcs = {r["src_path"] for r in s2_land}

arcade_blobs = load_tree_blobs()
print(f"cached arcade tree: {len(arcade_blobs)} blobs")
harness = {p: s for p, s in arcade_blobs.items()
           if p.startswith("docs/evidence/vm-sweep-2026-11-22-round2/preview-clips-harness/shots/")}
harness_shas = set(harness.values())
print(f"harness shots in cached tree: {len(harness)}")

# ---------------- PR 1: images arcade ----------------
pr1_src = [r for r in s2_land if r["dest_or_dupe"].startswith("arcade:")]
print(f"\nPR1 base: {len(pr1_src)} S2 LAND arcade rows")
f3 = [r for r in pr1_src if "shots-v12" in r["src_path"]]
f2 = [r for r in pr1_src if "urban-reign" in r["src_path"]]
# F1: preview-clips shots whose bytes are already in the harness shots dir
pc_rows = [r for r in pr1_src if r["src_path"].startswith("preview-clips/shots")]
f1 = []
for r in pc_rows:
    sha, _ = blob_sha(os.path.join(WS, r["src_path"]))
    if sha in harness_shas:
        f1.append(r)
print(f"  F3 v12 drops: {len(f3)} (expect 5)")
print(f"  F2 urban-reign drops: {len(f2)} (expect 9)")
print(f"  F1 in-repo drops: {len(f1)} (expect 10)")
for r in f1:
    print("    F1:", r["src_path"])
drop = {id(r) for r in f3 + f2 + f1}
pr1 = []
for r in pr1_src:
    if id(r) in drop:
        continue
    dest = r["dest_or_dupe"].split(":", 1)[1]
    src = os.path.join(WS, r["src_path"])
    pr1.append((src, dest, int(r["size_bytes"])))
# S2's flat dest layout collides for 11 v14 run1/run3 pairs (same basename,
# DIFFERENT bytes — distinct captures, both S2-LAND). Disambiguate the run3
# copies as v14-run3-<rest>.png so all 43 fight-move shots land (coordinator's
# 48 -> 43 count); recorded in the PR body + log.
from collections import Counter as _Counter
dup_dests = {d for d, n in _Counter(d for _, d, _ in pr1).items() if n > 1}
fixed = []
renames = []
for src, dest, size in pr1:
    if dest in dup_dests and "shots-v14-run3/" in src:
        base = os.path.basename(dest)
        assert base.startswith("v14-"), base
        dest = os.path.join(os.path.dirname(dest), "v14-run3-" + base[len("v14-"):])
        renames.append((src, dest))
    fixed.append((src, dest, size))
pr1 = fixed
print(f"  run3 dest renames (collision fix): {len(renames)} (expect 11)")
for s, d in renames:
    print(f"    {os.path.basename(s)} -> {d}")
print(f"  PR1 final: {len(pr1)} files (expect 70)")
from collections import Counter
print("   by dest top:", Counter(d.split("/")[0] + "/" + d.split("/")[1] for _, d, _ in pr1))
check_exists(pr1, "PR1")
write_tsv("pr1-images-arcade.tsv", pr1)

# ---------------- PR 2: images web-upgrade ----------------
pr2_src = [r for r in s2_land if r["dest_or_dupe"].startswith("web-upgrade:")]
print(f"\nPR2 base: {len(pr2_src)} S2 LAND web-upgrade rows")
f4 = [r for r in pr2_src if "lane-retargeter" in r["src_path"]]
f5 = [r for r in pr2_src if "lane-conversion" in r["src_path"]]
print(f"  F4 retargeter HELD: {len(f4)} (expect 200)")
print(f"  F5 FK screenshots HELD: {len(f5)} (expect 2)")
drop2 = {id(r) for r in f4 + f5}
pr2 = []
photos_json_row = None
for r in pr2_src:
    if id(r) in drop2:
        continue
    dest = r["dest_or_dupe"].split(":", 1)[1]
    src = os.path.join(WS, r["src_path"])
    if r["src_path"].endswith("photos.json"):
        photos_json_row = (src, dest, r)
        continue
    pr2.append((src, dest, int(r["size_bytes"])))
print(f"  PR2 files excl photos.json: {len(pr2)} (expect 34)")
# rewrite photos.json -> staged copy in workdir
src, dest, _ = photos_json_row
with open(src) as f:
    pj = json.load(f)
rewritten = {}
for name, apath in pj.items():
    base = os.path.basename(apath)
    rewritten[name] = f"docs/jp-sourcing/vpw2-hidden25/photos/{base}"
staged = os.path.join(LANE, "photos.json")
with open(staged, "w") as f:
    json.dump(rewritten, f, indent=1, sort_keys=True)
    f.write("\n")
print(f"  photos.json: {len(rewritten)} entries rewritten to repo-relative dest paths; staged at {staged}")
assert not any(v.startswith("/") for v in rewritten.values()), "absolute path left in photos.json!"
pr2.append((staged, dest, os.path.getsize(staged)))
print(f"  PR2 final: {len(pr2)} files (expect 35)")
check_exists(pr2, "PR2")
write_tsv("pr2-images-webup.tsv", pr2)

# ---------------- PR 3: spaces (SP-1 + H2) ----------------
pr3 = []
# SP-1a: ts-spaces non-hidden (skip dot entries + .space-build*)
for root, dirs, files in os.walk(os.path.join(WS, "ts-spaces")):
    dirs[:] = [d for d in dirs if not d.startswith(".")]
    for fn in files:
        if fn.startswith("."):
            continue
        full = os.path.join(root, fn)
        rel = os.path.relpath(full, WS)
        pr3.append((full, rel, os.path.getsize(full)))
sp1a = len(pr3)
# SP-1b: space-versions (skip dot entries)
for root, dirs, files in os.walk(os.path.join(WS, "space-versions")):
    dirs[:] = [d for d in dirs if not d.startswith(".")]
    for fn in files:
        if fn.startswith("."):
            continue
        full = os.path.join(root, fn)
        rel = os.path.relpath(full, WS)
        pr3.append((full, rel, os.path.getsize(full)))
sp1b = len(pr3) - sp1a
print(f"\nPR3 SP-1: ts-spaces non-hidden {sp1a} (expect 197), space-versions {sp1b} (expect 80)")
# H2 from S1 manifest: .harness + voices LAND rows.
# NOTE: S1's manifest TRUNCATES the .harness src/dest paths (space-name prefix
# cut off, e.g. '-research/.harness/...'), so build H2 from a disk walk and
# cross-check against S1's row counts (45 LAND .harness JSONs + 1 SKIP sock row)
# and the plan's "5 per space x 9 spaces" structure. Voices rows are intact.
s1 = list(csv.DictReader(open(S1), delimiter="\t"))
s1_harness_land = [r for r in s1 if "harness" in r["src"] and r["verdict"] == "LAND"]
print(f"  S1 .harness LAND rows: {len(s1_harness_land)} (expect 45)")
h2 = []
for root, dirs, files in os.walk(os.path.join(WS, "ts-spaces")):
    if ".harness" not in root:
        continue
    for fn in files:
        full = os.path.join(root, fn)
        if not os.path.isfile(full):
            continue  # skips the 9 probe-ui/sock Unix sockets (S1 SKIP)
        rel = os.path.relpath(full, WS)
        h2.append((full, rel, os.path.getsize(full)))
h2_voices = []
for r in s1:
    if r["verdict"] == "LAND" and r["src"].startswith("voices/"):
        dest = r["dest"]
        assert dest.startswith("Bannon:"), dest
        dest = dest[len("Bannon:"):].split("@")[0]
        h2_voices.append((os.path.join(WS, r["src"]), dest, int(r["bytes"])))
print(f"  H2 from disk walk: {len(h2)} .harness JSONs (expect 45), "
      f"{len(h2_voices)} voices (expect 3)")
assert len(h2) == len(s1_harness_land) == 45, "H2 .harness count mismatch vs S1"
assert len(h2_voices) == 3
pr3 += h2 + h2_voices
print(f"  PR3 final: {len(pr3)} files (expect 325)")
# D8 delta check: what are the 9 non-image .previews files S1 lists?
prev = [r for r in s1 if ".previews/" in r["src"]]
print(f"  D8 check: S1 .previews rows: {len(prev)}; non-image:")
for r in prev:
    if not r["src"].lower().endswith((".png", ".jpg", ".jpeg", ".webp", ".gif")):
        print(f"    {r['src']} ({r['bytes']} B, {r['verdict']}) :: {r['notes'][:120]}")
check_exists(pr3, "PR3")
write_tsv("pr3-spaces.tsv", pr3)

# ---------------- PR 4: PC-4 ----------------
PC = os.path.join(WS, "preview-clips")
pr4 = []
def add_walk(subdir, dest_prefix, exclude_names=()):
    n0 = len(pr4)
    base = os.path.join(PC, subdir) if subdir else PC
    if subdir:
        for root, dirs, files in os.walk(base):
            dirs[:] = [d for d in dirs if d not in ("__pycache__",) and not d.startswith(".")]
            for fn in files:
                if fn.endswith(".pyc") or fn.startswith("."):
                    continue
                full = os.path.join(root, fn)
                rel = os.path.relpath(full, base)
                pr4.append((full, f"{dest_prefix}/{rel}", os.path.getsize(full)))
    else:
        for fn in sorted(os.listdir(base)):
            full = os.path.join(base, fn)
            if not os.path.isfile(full) or fn in exclude_names:
                continue
            pr4.append((full, f"{dest_prefix}/{fn}", os.path.getsize(full)))
    return len(pr4) - n0

n_top = add_walk("", "tools/preview-clips", exclude_names=("check-clips-vm.js",))
n_maps = add_walk("maps", "tools/preview-clips/maps")
n_man = add_walk("manifests", "tools/preview-clips/manifests")
n_exp = add_walk("export", "tools/preview-clips/export")
n_es = add_walk("expanded-survey", "tools/preview-clips/expanded-survey")
n_pins = add_walk("pins", "tools/preview-clips/pins")
print(f"\nPR4 PC-4: top {n_top} (expect 60), maps {n_maps} (19), manifests {n_man} (3), "
      f"export {n_exp} (11), expanded-survey {n_es} (2), pins {n_pins} (285)")
print(f"  PR4 final: {len(pr4)} files (expect 380)")
# verify check-clips-vm.js is in the repo (cached tree) — don't re-push
cc = "docs/evidence/vm-sweep-2026-11-22-round2/preview-clips-harness/check-clips-vm.js"
print(f"  check-clips-vm.js in cached arcade tree: {cc in arcade_blobs}")
sha, _ = blob_sha(os.path.join(PC, "check-clips-vm.js"))
print(f"  local blob sha == repo blob sha: {arcade_blobs.get(cc) == sha}")
check_exists(pr4, "PR4")
write_tsv("pr4-pc4.tsv", pr4)

# ---------------- PR 5: FM-1 + MS-1 minus S2-LAND join ----------------
FM = os.path.join(WS, "arcade-fight-move-2k26")
# lane-proof exclusions (S3 manifest, exact)
lp_skip = {
    "PREVIEW_CLIPS-v10-live.md", "PREVIEW_CLIPS-v11.md", "PREVIEW_CLIPS-v12.md",
    "app-v10-live.js", "app-v11.js", "app-v12.js", "app-v13.js",
    "index-live.html", "index-v11.html", "index-v12.html", "index-v13.html",
    "chrome.log", "baseline-check.log",
    "deploy/PREVIEW_CLIPS.md", "deploy/app.js", "deploy/index.html",
    "shots-baseline/nonpractice-t12.png", "shots-baseline/nonpractice-t25.png",
    "shots-baseline/practice-t25.png",
    "shots-v13/v13-practice-faceoff.png", "shots-v13/v13-practice-tap-2k26.png",
    "shots-v13/v13-practice-vader-mid.png",
    # verify-v12.js is the 15th v11/v12-superseded file: S3 counts 15, and the
    # v11/v12-named files are exactly 6 top-level + 8 shots-v12 + this one.
    "verify-v12.js",
}
lp_skip_dirs = {"shots-v12"}  # v11/v12 superseded
lp = []
for root, dirs, files in os.walk(os.path.join(FM, "lane-proof")):
    dirs[:] = [d for d in dirs if d not in lp_skip_dirs]
    for fn in files:
        full = os.path.join(root, fn)
        rel = os.path.relpath(full, os.path.join(FM, "lane-proof"))
        if rel in lp_skip:
            continue
        lp.append((full, f"docs/evidence/fight-move-proof/v13/{rel}", os.path.getsize(full)))
print(f"\nPR5 lane-proof LAND subset: {len(lp)} (expect 29)")
lpv_skip = {
    "app-v14.js", "index-v14.html", "pair_4022.json",
    "deploy/PREVIEW_CLIPS.md", "deploy/app.js", "deploy/index.html",
    "shots-v14/v14-pair-t10.png",
    "shots-v14-run3/v14-nonpractice.png", "shots-v14-run3/v14-pair-final.png",
    "shots-v14-run3/v14-pair-t10.png", "shots-v14-run3/v14-practice-faceoff.png",
    "shots-photos/v14-final-a.png", "shots-photos/v14-final-b.png",
    "shots-photos/v14-final-c.png",
}
lpv = []
for root, dirs, files in os.walk(os.path.join(FM, "lane-proof-v14")):
    for fn in files:
        full = os.path.join(root, fn)
        rel = os.path.relpath(full, os.path.join(FM, "lane-proof-v14"))
        if rel in lpv_skip:
            continue
        lpv.append((full, f"docs/evidence/fight-move-proof/v14/{rel}", os.path.getsize(full)))
print(f"  lane-proof-v14 LAND subset: {len(lpv)} (expect 45)")
mech = []
for fn in ("HANDOFF.md", "LOG.md", "gh_read.py", "jsfb_walk.py"):
    full = os.path.join(FM, "lane-mechanics", fn)
    mech.append((full, f"docs/2k26-mechanics/{fn}", os.path.getsize(full)))
top = []
for fn in ("HANDOFF.md", "FIGHT-MOVE-LOG.md"):
    full = os.path.join(FM, fn)
    top.append((full, f"docs/evidence/fight-move-proof/{fn}", os.path.getsize(full)))
ms1 = []
for g in ("aki", "koc2"):
    full = os.path.join(WS, "koc2-vpw2-moveside", "sources", g, "SOURCES.md")
    ms1.append((full, f"assets/moves/vpw2-koc2/source/sources/{g}/SOURCES.md", os.path.getsize(full)))
fm1 = lp + lpv + mech + top
print(f"  FM-1 total before S2 join: {len(fm1)} (expect 80); MS-1: {len(ms1)} (expect 2)")
# join: drop any FM-1 file S2's manifest marks LAND (it lands in PR1/PR2)
joined_out = []
pr5 = []
for src, dest, size in fm1:
    rel = os.path.relpath(src, WS)
    if rel in s2_land_srcs:
        joined_out.append((rel, dest))
    else:
        pr5.append((src, dest, size))
pr5 += ms1
print(f"  S2-LAND join drops: {len(joined_out)} (expect 43: the canonical proof shots landing in PR1)")
for rel, dest in joined_out:
    print(f"    joined-out: {rel}")
print(f"  PR5 final: {len(pr5)} files (expect 39 = 80-43+2)")
check_exists(pr5, "PR5")
write_tsv("pr5-fightmove.tsv", pr5)

# ---------------- global sanity: dest uniqueness per PR + no overlap across PRs ----------------
print("\nSanity:")
for name, rows in (("PR1", pr1), ("PR2", pr2), ("PR3", pr3), ("PR4", pr4), ("PR5", pr5)):
    dests = [d for _, d, _ in rows]
    srcs = [s for s, _, _ in rows]
    assert len(set(dests)) == len(dests), f"{name}: duplicate dests!"
    assert len(set(srcs)) == len(srcs), f"{name}: duplicate srcs!"
    print(f"  {name}: {len(rows)} files, dests unique, srcs unique, "
          f"bytes={sum(s for _,_,s in rows):,}")
all_srcs = [s for rows in (pr1, pr2, pr3, pr4, pr5) for s, _, _ in rows]
# photos.json staged copy is derived from the original; the original src is not in any PR
print(f"  total files across 5 PRs: {len(all_srcs)}; unique srcs: {len(set(all_srcs))}")
print("BUILD OK")
