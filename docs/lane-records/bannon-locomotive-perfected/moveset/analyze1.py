#!/usr/bin/env python3
"""Stage 1: resolve Albert's No Mercy moves to banked Bannon clips.
Outputs analysis tables into the workdir.
"""
import json, glob, os

WD = os.path.expanduser("~/workspace/bannon-locomotive-perfected/moveset")
AKI = os.path.expanduser("~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five")
CLIPS = os.path.expanduser("~/workspace/bannon-upgrade/assets/moves/clips")

nm = json.load(open(f"{AKI}/nomercy/albert.json"))
wm = json.load(open(f"{AKI}/wm2k/albert.json"))
scm = json.load(open(f"{AKI}/source_clip_map.json"))["map"]

# banked AKI clips: file_id -> [clip names]
fid2clip = {}
for f in sorted(glob.glob(f"{CLIPS}/*.json")):
    try:
        d = json.load(open(f))
    except Exception:
        continue
    a = d.get("_aki") or {}
    fid = (a.get("file_id") or "").upper()
    if fid:
        fid2clip.setdefault(fid, []).append(os.path.basename(f)[:-5])
json.dump(fid2clip, open(f"{WD}/_fid2clip.json", "w"), indent=1)
print("banked clips with _aki file_id:", sum(len(v) for v in fid2clip.values()),
      "distinct fids:", len(fid2clip))

# clips_available names
avail = json.load(open(os.path.expanduser(
    "~/workspace/bannon-upgrade/assets/moves/clips_available.json")))
print("clips_available count:", avail.get("count"), "names:", len(avail.get("names", [])))

# resolve each NM move
rows = []
banked = 0
for m in nm["moves"]:
    fid = "0x" + m["anim_file_id"].upper()
    sc = scm.get(m["display_name"], {})
    banked_names = fid2clip.get(fid, [])
    # prefer P1 (performer) over __RECV
    p1 = [c for c in banked_names if "__RECV" not in c]
    recv = [c for c in banked_names if "__RECV" in c]
    clip = p1[0] if p1 else (sc.get("clip") if sc.get("clip") else None)
    if p1:
        banked += 1
    rows.append({
        "display_name": m["display_name"],
        "categories": m["categories"],
        "row": m["bannon_2k_row"],
        "kind": m["bannon_2k_kind"],
        "anim_file_id": m["anim_file_id"],
        "anim_id": m["anim_id"],
        "frames": m["frames"],
        "damage": m["damage"],
        "clip_status": m["clip_status"],
        "npy_clip": sc.get("clip"),
        "recv_fid": sc.get("recv_anim_file_id"),
        "banked_clip": p1[0] if p1 else None,
        "banked_recv": recv[0] if recv else None,
        "clip_value": clip,
    })
json.dump(rows, open(f"{WD}/_nm_resolved.json", "w"), indent=1)
print(f"NM moves: {len(rows)}; with banked AKI_ clip: {banked}; "
      f"NPY-only (need aki_to_bannon): {len(rows) - banked}")

# WM2K cross-check: which WM2K moves are NOT in NM by name?
nm_names = {m["display_name"] for m in nm["moves"]}
wm_only = [m for m in wm["moves"] if m["display_name"] not in nm_names]
print(f"WM2K moves: {len(wm['moves'])}; WM2K-only names (not in NM): {len(wm_only)}")
for m in wm_only:
    print("  WM-only:", m["display_name"], "|", m["categories"], "|",
          m["bannon_2k_row"], m["bannon_2k_kind"], "| fid", m["anim_file_id"],
          "| clip_status", m["clip_status"])
json.dump(wm_only, open(f"{WD}/_wm2k_only.json", "w"), indent=1)

# print full NM table
print()
print("=== FULL NM ALBERT TABLE ===")
for r in rows:
    print(f"{r['display_name']:38s} | {';'.join(r['categories'])[:44]:44s} | "
          f"{r['row']:8s} {r['kind']:9s} | fid {r['anim_file_id']} dmg {r['damage']:3d} "
          f"| {r['clip_value']}")
