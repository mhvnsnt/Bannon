#!/usr/bin/env python3
"""Build Lane A + Lane B2 manifests + slices for the fight/move final lane.
Also diffs the two selection-all-verified.json versions key-by-key and builds
the MERGED selection file (Lane A conversion fields + B2 retarget key).
Cross-checks the Lane A disk file list against lane-conversion/HANDOFF.md.
"""
import json, os, re

LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-fightmove-final")
CONV = os.path.expanduser("~/workspace/arcade-fight-move-2k26/lane-conversion/out")
RET = os.path.expanduser("~/workspace/arcade-fight-move-2k26/lane-retargeter")

# ---------- Lane A ----------
clip_dir = os.path.join(CONV, "assets/moves/2k26/clips-animit")
names = sorted(os.listdir(clip_dir))
assert all(n.endswith(".json") for n in names), "non-json in clip dir"
clips = [n for n in names if n not in ("clips-manifest.json", "decode-report.json")]
print(f"Lane A: {len(clips)} clips + 2 manifests in out dir")
rows_a = []
for n in clips:
    src = os.path.join(clip_dir, n)
    rows_a.append((src, f"assets/moves/2k26/clips-animit/{n}", os.path.getsize(src)))
for n in ("clips-manifest.json", "decode-report.json"):
    src = os.path.join(clip_dir, n)
    rows_a.append((src, f"assets/moves/2k26/clips-animit/{n}", os.path.getsize(src)))
sel_a_src = os.path.join(CONV, "tools/2k26-clips-animit/selection-all-verified.json")
rows_a.append((sel_a_src, "tools/2k26-clips-animit/selection-all-verified.json",
               os.path.getsize(sel_a_src)))
print(f"Lane A manifest rows: {len(rows_a)} (expect 7461)")
with open(os.path.join(LANE, "laneA.tsv"), "w") as f:
    for s, d, b in rows_a:
        f.write(f"{s}\t{d}\t{b}\n")

# Cross-check vs lane-conversion/HANDOFF.md file list (lines 119..7580)
handoff = open(os.path.expanduser(
    "~/workspace/arcade-fight-move-2k26/lane-conversion/HANDOFF.md")).read().splitlines()
listed = set()
for line in handoff[118:7580]:
    m = re.search(r"assets/moves/2k26/clips-animit/\S+\.json", line)
    if m:
        listed.add(m.group(0))
disk = {d for _, d, _ in rows_a if d.startswith("assets/moves/2k26/clips-animit/")}
print(f"HANDOFF.md listed dests: {len(listed)}; disk dests: {len(disk)}; "
      f"listed-not-on-disk: {len(listed - disk)}; disk-not-listed: {len(disk - listed)}")
for d in sorted(listed - disk)[:10]:
    print("  listed-not-on-disk:", d)
for d in sorted(disk - listed)[:10]:
    print("  disk-not-listed:", d)

# Slices: ~500 files each; the 3 modified files ride in the LAST slice.
SLICE = 500
slices_a = []
for i in range(0, len(rows_a), SLICE):
    chunk = rows_a[i:i + SLICE]
    slices_a.append({
        "id": f"a{i//SLICE + 1:02d}",
        "subgroup": "clips-animit",
        "start": i, "end": i + len(chunk),
        "files": len(chunk),
        "bytes": sum(b for _, _, b in chunk),
        "est_calls": len(chunk) + 15,
        "message": (f"Round 3 fight/move Lane A [a{i//SLICE + 1:02d}]: land converted "
                    f"2K26 AnimIT clips {i+1}-{i+len(chunk)} of {len(rows_a)} "
                    f"({len(chunk)} files)"),
    })
json.dump(slices_a, open(os.path.join(LANE, "slicesA.json"), "w"), indent=1)
print(f"Lane A slices: {len(slices_a)}; total est calls: {sum(s['est_calls'] for s in slices_a)}")

# ---------- Selection-file diff + merge ----------
sel_a = json.load(open(sel_a_src))
sel_b_src = os.path.join(RET, "code/selection-all-verified.json")
sel_b = json.load(open(sel_b_src))
keys_a, keys_b = set(sel_a), set(sel_b)
print(f"\nSelection keys: Lane A {len(keys_a)}, B2 {len(keys_b)}; "
      f"only-A: {sorted(keys_a - keys_b)}; only-B2: {sorted(keys_b - keys_a)}")
diffs = []
for k in sorted(keys_a & keys_b):
    if sel_a[k] != sel_b[k]:
        diffs.append(k)
        print(f"  differing shared key: {k}: A={sel_a[k]!r} B2={sel_b[k]!r}")
allowed = {"clips_not_yet_landed"}
assert set(diffs) <= allowed, f"UNEXPECTED selection diffs: {diffs}"
# Only-A keys must be EXACTLY Lane A's conversion-extension fields (verified
# by name + value: converted_banks = 33 bank names, converted_by names the
# lane, converted_clips = 7458, landed_clips_total = 7692).
CONV_KEYS = {"converted_banks", "converted_by", "converted_clips", "landed_clips_total"}
assert keys_a - keys_b == CONV_KEYS, f"unexpected only-A keys: {keys_a - keys_b}"
assert sel_a["converted_by"].startswith("arcade lane-conversion")
assert len(sel_a["converted_banks"]) == 32 and sel_a["landed_clips_total"] == 7692
assert keys_b - keys_a == {"retarget"}, f"unexpected only-B2 keys: {keys_b - keys_a}"
assert sel_a["clips_not_yet_landed"] == 0 and sel_b["clips_not_yet_landed"] == 4779
assert sel_a["converted_clips"] == 7458
merged = dict(sel_a)
merged["retarget"] = sel_b["retarget"]
merged_path = os.path.join(LANE, "selection-all-verified-MERGED.json")
json.dump(merged, open(merged_path, "w"), indent=2)
# verify merged parses + contains all keys from both
chk = json.load(open(merged_path))
assert set(chk) == keys_a | keys_b
assert chk["clips_not_yet_landed"] == 0 and chk["converted_clips"] == 7458
assert chk["retarget"] == sel_b["retarget"]
print(f"MERGED selection file OK: {len(chk)} keys (A {len(keys_a)} + retarget), "
      f"written to {merged_path}")
print(f"  retarget key: {json.dumps(sel_b['retarget'])[:400]}")

# ---------- Lane B2 ----------
rows_b = []
def add_dir(src_dir, dest_prefix, exclude=()):
    n = 0
    for fn in sorted(os.listdir(src_dir)):
        if fn in exclude or not fn.endswith(".json"):
            continue
        src = os.path.join(src_dir, fn)
        rows_b.append((src, f"{dest_prefix}/{fn}", os.path.getsize(src)))
        n += 1
    return n

n1 = add_dir(os.path.join(RET, "clips/retargeted"),
             "assets/moves/2k26/clips-animit-retargeted",
             exclude=("_retarget-log.json", "clips-manifest.json"))
# manifest separately (same dest dir)
man = os.path.join(RET, "clips/retargeted/clips-manifest.json")
rows_b.append((man, "assets/moves/2k26/clips-animit-retargeted/clips-manifest.json",
               os.path.getsize(man)))
n2 = add_dir(os.path.join(RET, "moves"),
             "assets/moves/2k26/clips-animit-retargeted/moves")
mm = os.path.join(RET, "code/moveid_map.json")
rows_b.append((mm, "assets/moves/2k26/clips-animit-retargeted/moveid-map.json",
               os.path.getsize(mm)))
n3 = add_dir(os.path.join(RET, "clips/retargeted-mixamo"),
             "assets/moves/2k26/clips-animit-retargeted/mixamo",
             exclude=("_retarget-log.json",))
n4 = add_dir(os.path.join(RET, "moves-mixamo"),
             "assets/moves/2k26/clips-animit-retargeted/mixamo/moves")
rows_b.append((merged_path, "tools/2k26-clips-animit/selection-all-verified.json",
               os.path.getsize(merged_path)))
print(f"\nLane B2: universal clips {n1}, pairs {n2}, mixamo clips {n3}, "
      f"mixamo pairs {n4}, + manifest + moveid-map + merged selection")
print(f"Lane B2 manifest rows: {len(rows_b)} (expect 645)")
assert len(rows_b) == 645, len(rows_b)
with open(os.path.join(LANE, "laneB2.tsv"), "w") as f:
    for s, d, b in rows_b:
        f.write(f"{s}\t{d}\t{b}\n")
slices_b = []
for i in range(0, len(rows_b), 400):
    chunk = rows_b[i:i + 400]
    slices_b.append({
        "id": f"b{i//400 + 1:02d}",
        "subgroup": "clips-animit-retargeted",
        "start": i, "end": i + len(chunk),
        "files": len(chunk),
        "bytes": sum(b for _, _, b in chunk),
        "est_calls": len(chunk) + 15,
        "message": (f"Round 3 fight/move B2 [b{i//400 + 1:02d}]: land retargeted "
                    f"2K26 AnimIT batch {i+1}-{i+len(chunk)} of {len(rows_b)} "
                    f"({len(chunk)} files)"),
    })
json.dump(slices_b, open(os.path.join(LANE, "slicesB2.json"), "w"), indent=1)
print(f"Lane B2 slices: {len(slices_b)}; total est calls: {sum(s['est_calls'] for s in slices_b)}")
print("BUILD OK")
