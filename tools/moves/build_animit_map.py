#!/usr/bin/env python3
"""build_animit_map.py — Lane (h) ANIMAP: full-bank AnimIT clip mapping for WWE 2K26.

Builds the move -> clip mapping tables that lane (c) consumes as its
conversion input, from every mapping source in hand:

  library.json (moveset-creator-features) .... 13,499 pooled moves; 8,321 are 2k26_*
  move-clip-linkage.json (working-game fetch) . CAMMoveData + MotionAreaData linkage, 8,167 motions
  clip-catalog.json (working-game fetch) ...... 151 .clips files parsed, 11,343 records
  nonmove-motion-clips.json ................... 292 non-CAM motions with clips
  adefs-catalog.json .......................... CaeAdvanced .adefs: clip names -> FNV-1a-64 -> clip ID
  2k26-moves.json (lane c staging) ............ 14,999 CAM records
  movesets/2k26/*.json (lane c staging) ....... 673 wrestlers x 358 slots
  slot-map.json ............................... slot -> situation (slots 38-47 = signatures/finishers)
  motion-names.json (lane c staging) .......... 8,459 motion-ID -> name
  decode-report-full.json (lane c staging) .... 13 in-hand banks, 5,277 decoded clips
  landed-97.json .............................. 97 landed clip hashes (PR #231)
  clips-manifest.json (lane c staging/clips) .. 5,263 decoded skeleton clips + file names
  k26-equivalence.json (preview-clips/maps) ... 1,952 2K26 moves -> VPW2/KoC2 preview equivalents
  wwe2k26-character-assembly.json (lane f) .... 567 charId -> name
  CAK catalogs (lane f, #326) ................. 5 catalogs; .clips census + FNV-1a-64 join check

Outputs (out/):
  animit-move-map.json     one row per library move (8,321)
  animit-motion-map.json   one row per motion ID (8,167 CAM + 292 nonmove)
  animit-clip-map.json     one row per distinct clip hash (catalog + decode-report union)
  animit-move-slots.json   motion_id -> [[charId, slot], ...] full assignment index
  animit-coverage.json     machine-readable coverage stats

Lane (h) workdir: ~/workspace/bannon-full-2k26-pull/mapping/
Inputs are read from their owners' workdirs (read-only); nothing is written
outside this lane's workdir.
"""
import gzip
import json
import os
import glob
from collections import Counter, defaultdict

W = os.path.expanduser("~/workspace")
FETCH = f"{W}/bannon-working-game/combat/fetch"
MOVES = f"{W}/bannon-full-2k26-pull/moves/staging"
DATACODE = f"{W}/bannon-full-2k26-pull/data-code/stage/assets"
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "out")
os.makedirs(OUT, exist_ok=True)

SENTINEL = 65535
SIG_SLOTS = set(range(38, 48)) | {179, 180}  # signatures/finishers + tag finishers


def load(path):
    with open(path) as f:
        return json.load(f)


def fnv1a64(data: bytes) -> int:
    h = 0xCBF29CE484222325
    for b in data:
        h ^= b
        h = (h * 0x100000001B3) & 0xFFFFFFFFFFFFFFFF
    return h


def canon_hash(h: str) -> str:
    """Canonical clip hash: lowercase hex, no 0x."""
    h = h.lower()
    if h.startswith("0x"):
        h = h[2:]
    return h


def kind_of(path: str) -> str:
    if "MotionArea" in path:
        return "MotionArea"
    if "CaeAdvanced" in path:
        return "CaeAdvanced"
    if "reversals" in path:
        return "reversals"
    if ".clips" in path:
        return "animbank"
    return "other"


print("== loading inputs ==")
library = load(f"{W}/moveset-creator-features/app/data/library.json")["moves"]
lib26 = {k: v for k, v in library.items() if k.startswith("2k26_")}
print("library 2k26 entries:", len(lib26))

linkage = load(f"{FETCH}/move-clip-linkage.json")
print("linkage motions:", len(linkage))

catalog = load(f"{FETCH}/clip-catalog.json")
print("catalog files:", catalog["fileCount"], "records:", catalog["totalRecords"])

nonmove = load(f"{FETCH}/nonmove-motion-clips.json")
print("nonmove motions:", len(nonmove))

adefs = load(f"{FETCH}/adefs-catalog.json")
print("adefs files:", adefs["fileCount"])

cam = load(f"{MOVES}/movesets/2k26-moves.json")
cam_records = cam["moves"]
print("CAM records:", len(cam_records))

motion_names = load(f"{MOVES}/motion-names.json")
print("motion-names:", len(motion_names))

decode = load(f"{MOVES}/decode-report-full.json")
print("decode-report clips:", len(decode["clips"]), "banks:", len(decode["banks"]))

landed97 = set(canon_hash(h) for h in load(f"{MOVES}/landed-97.json"))
print("landed-97:", len(landed97))

manifest = load(f"{MOVES}/clips/clips-manifest.json")
manifest_file = {canon_hash(e["clip_hash"]): e["file"] for e in manifest["entries"]}
print("manifest entries:", len(manifest_file))

equiv = load(f"{W}/preview-clips/maps/k26-equivalence.json")
equiv_mapped = equiv["mapped"]
equiv_gaps = equiv["gaps"]
if isinstance(equiv_gaps, list):
    equiv_gaps = {g["move_id"]: g for g in equiv_gaps if isinstance(g, dict) and "move_id" in g}
print("equivalence mapped:", len(equiv_mapped), "gaps:", len(equiv_gaps))

assembly = load(f"{DATACODE}/data/wwe2k26-character-assembly.json")
char_names = {c["charId"]: c["name"] for c in assembly["characters"]}
print("assembly char names:", len(char_names))

slot_map = load(f"{MOVES}/movesets/slot-map.json")
slot_situation = {s["slot"]: s["situation"] for s in slot_map["slots"]}

# ---- movesets: slot index -------------------------------------------------
print("== scanning 673 movesets ==")
slots_by_motion = defaultdict(list)   # motion_id -> [(charId, slot)]
users_by_motion = defaultdict(set)    # motion_id -> {charId}
for path in sorted(glob.glob(f"{MOVES}/movesets/movesets/2k26/*.json")):
    d = load(path)
    cid = d["char_id_2k26"]
    for s in d["moveset_2k26_shape"]["slots"]:
        mid = s["move_id"]
        slots_by_motion[mid].append((cid, s["slot"]))
        users_by_motion[mid].add(cid)
print("motions used in movesets:", len(slots_by_motion),
      "total assignments:", sum(len(v) for v in slots_by_motion.values()))

# ---- CAM records by motion -------------------------------------------------
cam_by_motion = defaultdict(list)
for rec in cam_records:
    cam_by_motion[rec["source"]["move_id"]].append(rec)


def cam_name_status(mid):
    """Best name info for a CAM motion: (display_name or None, status, n_records)."""
    recs = cam_by_motion.get(mid, [])
    named = [r for r in recs if r["name_status"] == "named" and r["display_name"]]
    if named:
        return named[0]["display_name"], "named", len(recs)
    if recs:
        return None, recs[0]["name_status"], len(recs)
    return None, None, 0


def motion_display_name(mid):
    """Best display name for a motion ID from any source."""
    name, status, _ = cam_name_status(mid)
    if name:
        return name
    mn = motion_names.get(str(mid))
    if mn and not mn.startswith("motion "):
        return mn
    return None


# ---- library entries by motion ---------------------------------------------
lib_by_motion = defaultdict(list)
for lid, v in lib26.items():
    lib_by_motion[v["k26"]].append(lid)

# ---- adefs: clip name -> FNV-1a-64 -> clip ID -------------------------------
print("== building adefs name->hash map ==")
adefs_name = {}   # hash(int) -> name
adefs_state = {}  # hash(int) -> (state name, kind)
for f in adefs["files"]:
    for d in (f.get("definitions") or []):
        for st in d.get("states", []):
            for c in st.get("clips", []):
                h = fnv1a64(c.encode())
                adefs_name.setdefault(h, c)
                kind = "facial" if c.endswith("_facial") else (
                    "camera" if "_c0" in c or c.endswith("_c0") else "skeleton")
                adefs_state.setdefault(h, (st.get("name"), kind))
print("distinct adefs clip names:", len(adefs_name))

# ---- clip universe: catalog records deduped by hash, merged with decode ----
print("== building clip universe ==")
clips = {}  # hash -> row dict (partial)
for f in catalog["files"]:
    for r in f["records"]:
        h = canon_hash(r["id"])
        row = clips.get(h)
        if row is None:
            row = clips[h] = {
                "clip_id": h,
                "files": [],
                "kind": kind_of(f["file"]),
                "motion_id": None,
                "frames": r.get("frameValue"),
                "tracks": r.get("trackCount"),
                "bytes": r.get("length"),
                "sources": set(["catalog"]),
            }
        row["files"].append(f["file"])
        mid = r.get("motionId")
        if mid is not None and mid != SENTINEL:
            if row["motion_id"] is None:
                row["motion_id"] = mid
            elif row["motion_id"] != mid:
                row.setdefault("motion_conflict", set()).add(mid)
print("distinct catalog hashes:", len(clips))

# decode-report merge
in_hand_banks = set(decode["banks"].keys())
print("in-hand banks:", sorted(in_hand_banks))
for c in decode["clips"]:
    h = canon_hash(c["clip_hash"])
    row = clips.get(h)
    if row is None:
        src = c.get("source_file", "")
        k = kind_of(src)
        if k == "animbank" and src[:-len(".clips")].isdigit():
            k = "CaeAdvanced"  # numeric .clips basenames are CaeAdvanced sets
        row = clips[h] = {
            "clip_id": h,
            "files": [],
            "kind": k,
            "motion_id": None,
            "frames": c.get("frames"),
            "tracks": c.get("tracks"),
            "bytes": c.get("bytes"),
            "sources": set(),
        }
    row["sources"].add("decode-report")
    row["decoded"] = True
    row["decoded_class"] = c.get("class")
    row["decoded_motion"] = c.get("motion_id")
    row["decoded_name"] = c.get("move_name")
    if c.get("source_file"):
        row.setdefault("decode_source", c["source_file"])
        # decode-only rows have no catalog path: reconstruct it from the
        # archive + the kind directory (all MA files live under
        # Animation/Acts/Basic/, all CAE files under Animation/CaeAdvanced/).
        if c["source_file"].startswith("MotionArea_"):
            row["files"].append("%s/Animation/Acts/Basic/%s" % (
                c.get("source_archive", "bakedfile01"), c["source_file"]))
        elif c["source_file"][:-len(".clips")].isdigit():
            row["files"].append("%s/Animation/CaeAdvanced/%s" % (
                c.get("source_archive", "bakedfile01"), c["source_file"]))
    if row["motion_id"] is None and c.get("motion_id") not in (None, SENTINEL):
        row["motion_id"] = c["motion_id"]
print("clip universe after decode merge:", len(clips))

# hash-twin motion resolution is already handled above (MA header wins because
# catalog rows carry it; decode-report fills the rest). Now adefs names for CAE.
for h, row in clips.items():
    if row["kind"] == "CaeAdvanced":
        name = adefs_name.get(int(h, 16))
        if name:
            row["adefs_name"] = name
            st = adefs_state.get(int(h, 16))
            if st:
                row["adefs_state"], row["adefs_kind"] = st

# finalize clip rows
clip_rows = []
for h in sorted(clips):
    row = clips[h]
    files = sorted(set(row["files"]))
    basenames = {os.path.basename(p) for p in files}
    if row.get("decode_source"):
        basenames.add(row["decode_source"])
    in_hand = bool(basenames & in_hand_banks) or row.get("decoded", False)
    decoded = row.get("decoded", False)
    cls = row.get("decoded_class")
    if cls is None:
        if row.get("adefs_kind") in ("facial", "camera"):
            cls = row["adefs_kind"]
        elif row["kind"] in ("MotionArea", "reversals"):
            cls = "unknown-skeleton-likely" if row["kind"] == "MotionArea" else "unknown"
        else:
            cls = "unknown"
    mid = row["motion_id"]
    move_name = None
    if mid is not None and mid != SENTINEL:
        move_name = motion_display_name(mid) or row.get("decoded_name")
    # convertible verdict
    if decoded and cls == "skeleton":
        convertible, block = "yes", None
    elif decoded and cls in ("facial", "camera", "non_skeleton"):
        convertible, block = "no", "non-skeleton clip (%s)" % cls
    elif decoded and cls == "partial":
        convertible, block = "partial", "partial decode (lane c)"
    elif in_hand and not decoded:
        convertible, block = "pending", "bank in hand, not yet decoded on this copy"
    elif row["kind"] == "CaeAdvanced" and cls in ("facial", "camera"):
        convertible, block = "no", "non-skeleton clip (%s)" % cls
    else:
        convertible, block = "no", "bank not extracted (VM pull needed)"
    out = {
        "clip_id": h,
        "files": files,
        "kind": row["kind"],
        "motion_id": mid,
        "move_name": move_name,
        "adefs_name": row.get("adefs_name"),
        "frames": row.get("frames"),
        "tracks": row.get("tracks"),
        "bytes": row.get("bytes"),
        "class": cls,
        "in_hand": in_hand,
        "decoded": decoded,
        "landed": h in landed97,
        "decoded_file": manifest_file.get(h),
        "convertible": convertible,
        "block_reason": block,
        "sources": sorted(row["sources"]),
    }
    if "motion_conflict" in row:
        out["motion_conflict"] = sorted(row["motion_conflict"])
    clip_rows.append(out)

# clip hashes by motion (for move/motion rows)
hashes_by_motion = defaultdict(list)
for r in clip_rows:
    if r["motion_id"] is not None and r["motion_id"] != SENTINEL:
        hashes_by_motion[r["motion_id"]].append(r["clip_id"])

print("clip rows:", len(clip_rows))

# ---- signature / slot summary per motion ------------------------------------
def slot_summary(mid):
    slots = slots_by_motion.get(mid, [])
    users = users_by_motion.get(mid, set())
    sig = []
    for cid, slot in slots:
        if slot in SIG_SLOTS:
            sig.append({"char_id": cid, "name": char_names.get(cid),
                        "slot": slot, "situation": slot_situation.get(slot)})
    sig.sort(key=lambda x: (x["char_id"], x["slot"]))
    slot_nums = [s for _, s in slots]
    sole = None
    if len(users) == 1:
        sole = next(iter(users))
    return {
        "wrestlers": len(users),
        "slots_total": len(slots),
        "slot_range": [min(slot_nums), max(slot_nums)] if slot_nums else None,
        "signature": sig,
        "sole_user": {"char_id": sole, "name": char_names.get(sole)} if sole is not None else None,
    }


# ---- move map: one row per library entry (8,321) -----------------------------
print("== building move map ==")
move_rows = []
for lid in sorted(lib26):
    v = lib26[lid]
    mid = v["k26"]
    lk = linkage.get(str(mid))
    name, name_status, n_cam = cam_name_status(mid)
    if lk:
        clip_status = lk["status"]
        clip_file = lk.get("clip_file")
        clip_caks = lk.get("clip_file_caks")
    else:
        clip_status = "no-linkage"
        clip_file = None
        clip_caks = None
    hashes = hashes_by_motion.get(mid, [])
    ss = slot_summary(mid)
    eq = equiv_mapped.get(lid)
    if eq:
        equiv_preview = {"clip": eq.get("clip_move_id"), "clip_name": eq.get("clip_name"),
                         "source": eq.get("source"), "confidence": eq.get("confidence")}
    else:
        equiv_preview = None
    # confidence on the AnimIT identity (NOT the preview equivalence)
    if mid == SENTINEL:
        confidence = "unmapped"
    elif clip_status in ("verified", "file-known", "cae-only") and name_status == "named":
        confidence = "confirmed"
    elif clip_status in ("verified", "file-known", "cae-only"):
        confidence = "partial"
    else:
        confidence = "unmapped"
    sources = ["library", "cam", "linkage", "movesets"]
    if equiv_preview:
        sources.append("equivalence")
    if hashes:
        sources.append("clip-catalog")
    move_rows.append({
        "library_id": lid,
        "name": v.get("n"),
        "cat": v.get("cat"),
        "motion_id": mid,
        "name_status": name_status or ("sentinel" if mid == SENTINEL else "non-cam"),
        "cam_records": n_cam,
        "clip_status": clip_status,
        "clip_file": clip_file,
        "clip_caks": clip_caks,
        "clip_records": len(hashes),
        "clip_hashes": sorted(hashes),
        "wrestlers": ss["wrestlers"],
        "slots_total": ss["slots_total"],
        "slot_range": ss["slot_range"],
        "signature": ss["signature"],
        "sole_user": ss["sole_user"],
        "equiv_preview": equiv_preview,
        "confidence": confidence,
        "sources": sources,
    })
print("move rows:", len(move_rows))

# ---- motion map: one row per motion ID (CAM + nonmove) -----------------------
print("== building motion map ==")
motion_rows = []
all_motions = set(int(k) for k in linkage.keys()) | set(int(k) for k in nonmove.keys())
for mid in sorted(all_motions):
    lk = linkage.get(str(mid))
    nm = nonmove.get(str(mid))
    name, name_status, n_cam = cam_name_status(mid)
    if name is None and nm is None:
        name = motion_display_name(mid)
    kind = "cam" if lk is not None else "nonmove"
    if lk:
        clip_status = lk["status"]
        clip_file = lk.get("clip_file")
        clip_caks = lk.get("clip_file_caks")
    elif nm:
        clip_status = "verified"
        clip_file = None
        clip_caks = None
    else:
        clip_status = "unknown"
        clip_file = None
        clip_caks = None
    hashes = hashes_by_motion.get(mid, [])
    if nm and not hashes:
        hashes = [canon_hash(c["clip_id"]) for c in nm.get("clips", [])]
    ss = slot_summary(mid)
    motion_rows.append({
        "motion_id": mid,
        "kind": kind,
        "names": (lk or {}).get("names") if lk else ([name] if name else []),
        "display_name": name,
        "name_status": name_status or ("nonmove" if nm else "unknown"),
        "cam_records": n_cam,
        "library_ids": sorted(lib_by_motion.get(mid, [])),
        "in_library": mid in lib_by_motion,
        "clip_status": clip_status,
        "clip_file": clip_file,
        "clip_caks": clip_caks,
        "clip_records": len(hashes),
        "wrestlers": ss["wrestlers"],
        "slots_total": ss["slots_total"],
        "slot_range": ss["slot_range"],
        "signature": ss["signature"],
        "sole_user": ss["sole_user"],
    })
print("motion rows:", len(motion_rows))

# ---- slot index ---------------------------------------------------------------
slot_index = {str(mid): sorted(slots) for mid, slots in slots_by_motion.items()}

# ---- CAK census + FNV verification + full-bank estimate -----------------------
print("== CAK census ==")
census = {"clips_entries": 0, "distinct_files": {}, "fnv_checked": 0, "fnv_ok": 0}
for cak in ["bakedfile01", "bakedfile02", "bakedfile03", "bakedfile50", "bakedfile52"]:
    d = json.load(gzip.open(f"{DATACODE}/reference/wwe2k26/{cak}-catalog.json.gz", "rt"))
    entries = d["files"] if isinstance(d, dict) else d
    for e in entries:
        if isinstance(e, str):
            n, sz, h = e, 0, None
        else:
            n = e.get("name") or e.get("nativeName") or ""
            sz = e.get("expandedSize", 0)
            h = e.get("hash")
        if not n.endswith(".clips"):
            continue
        census["clips_entries"] += 1
        base = n.split("/")[-1]
        prev = census["distinct_files"].get(base)
        if prev is None or sz > prev["bytes"]:
            census["distinct_files"][base] = {"path": n, "bytes": sz, "caks": set()}
        census["distinct_files"][base]["caks"].add(cak)
        if h:
            census["fnv_checked"] += 1
            if fnv1a64(n.lower().encode()) == int(h, 16):
                census["fnv_ok"] += 1
print("clips entries:", census["clips_entries"],
      "distinct files:", len(census["distinct_files"]),
      "FNV ok:", census["fnv_ok"], "/", census["fnv_checked"])

distinct = census["distinct_files"]
ma_paths = {k: v for k, v in distinct.items() if "MotionArea" in v["path"]}
cae_paths = {k: v for k, v in distinct.items() if "CaeAdvanced" in v["path"]}
other_paths = {k: v for k, v in distinct.items()
               if "MotionArea" not in v["path"] and "CaeAdvanced" not in v["path"]}
ma_bytes = sum(v["bytes"] for v in ma_paths.values())
ma_files = list(ma_paths)
cae_files = list(cae_paths)
other_files = list(other_paths)
other_bytes = sum(v["bytes"] for v in other_paths.values())
cae_bytes = sum(v["bytes"] for v in cae_paths.values())
total_distinct_bytes = sum(v["bytes"] for v in distinct.values())

# files contributing hashes to the clip universe (catalog files + decode banks)
contrib_bases = set()
for f in catalog["files"]:
    contrib_bases.add(f["file"].split("/")[-1])
for b in in_hand_banks:
    contrib_bases.add(b)
contrib_ma = [b for b in contrib_bases if "MotionArea" in b]
contrib_ma_bytes = sum(distinct[b]["bytes"] for b in contrib_ma if b in distinct)
ma_distinct_hashes = sum(1 for r in clip_rows if r["kind"] == "MotionArea")
# bytes-scaled MA estimate (distinct hashes)
ma_estimate = int(ma_distinct_hashes * ma_bytes / contrib_ma_bytes) if contrib_ma_bytes else None
# per-motion cross-check v2: motions whose linkage area file is a contributing file
contrib_set = set(contrib_bases)
motions_covered = 0
for mid_s, lk in linkage.items():
    cf = (lk.get("clip_file") or "").split("/")[-1]
    if cf in contrib_set:
        motions_covered += 1
ma_motions = {r["motion_id"] for r in clip_rows
              if r["kind"] == "MotionArea" and r["motion_id"] not in (None, SENTINEL)}
per_motion = ma_distinct_hashes / motions_covered if motions_covered else 0
ma_estimate_motions = int(per_motion * len(all_motions))
# other animbanks estimate via MA bytes/hash rate (very rough: 0/41 parsed),
# cross-checked at the reversals.clips rate (62,299,576 B / 2,432 records = 25,617 B/record)
ma_rate = ma_distinct_hashes / contrib_ma_bytes if contrib_ma_bytes else 0
rev_rate = 2432 / 62299576
other_estimate = int(other_bytes * ma_rate)
other_estimate_rev_rate = int(other_bytes * rev_rate)
cae_hashes = sum(1 for r in clip_rows if r["kind"] == "CaeAdvanced")
rev_hashes = sum(1 for r in clip_rows if r["kind"] == "reversals")
total_estimate_lo = (min(ma_estimate, ma_estimate_motions) + cae_hashes + rev_hashes
                     + min(other_estimate, other_estimate_rev_rate))
total_estimate_hi = (max(ma_estimate, ma_estimate_motions) + cae_hashes + rev_hashes
                     + max(other_estimate, other_estimate_rev_rate))

# ---- coverage stats ------------------------------------------------------------
print("== coverage stats ==")
cov = {
    "generated": "2026-11-22",
    "schema": "bannon/2k26-animit-map/v1",
    "bank_reconciliation": {
        "library_2k26_moves": len(lib26),
        "library_distinct_motion_ids": len(lib_by_motion),
        "cam_distinct_motion_ids": len(linkage),
        "cam_records": len(cam_records),
        "cam_motions_with_no_library_entry": len([m for m in linkage if int(m) not in lib_by_motion]),
        "nonmove_motions": len(nonmove),
        "note": ("8,321 is the 2K26 LIBRARY move count (moveset-creator-features library.json), "
                 "not a clip count. 1,952 is the count of those moves with a VPW2/KoC2 PREVIEW "
                 "equivalent (preview-clips/maps), not AnimIT-mapped clips. The AnimIT clip "
                 "universe is counted below in clip records."),
    },
    "move_map": {
        "rows": len(move_rows),
        "by_confidence": dict(Counter(r["confidence"] for r in move_rows)),
        "by_clip_status": dict(Counter(r["clip_status"] for r in move_rows)),
        "by_name_status": dict(Counter(r["name_status"] for r in move_rows)),
        "with_clip_records": sum(1 for r in move_rows if r["clip_records"] > 0),
        "with_signature": sum(1 for r in move_rows if r["signature"]),
        "with_sole_user": sum(1 for r in move_rows if r["sole_user"]),
        "in_movesets": sum(1 for r in move_rows if r["slots_total"] > 0),
        "with_equiv_preview": sum(1 for r in move_rows if r["equiv_preview"]),
        "sentinel_65535_rows": sum(1 for r in move_rows if r["motion_id"] == SENTINEL),
    },
    "motion_map": {
        "rows": len(motion_rows),
        "cam": sum(1 for r in motion_rows if r["kind"] == "cam"),
        "nonmove": sum(1 for r in motion_rows if r["kind"] == "nonmove"),
        "by_clip_status": dict(Counter(r["clip_status"] for r in motion_rows)),
        "by_name_status": dict(Counter(r["name_status"] for r in motion_rows)),
        "with_clip_records": sum(1 for r in motion_rows if r["clip_records"] > 0),
        "in_library": sum(1 for r in motion_rows if r["in_library"]),
        "in_movesets": sum(1 for r in motion_rows if r["slots_total"] > 0),
        "with_signature": sum(1 for r in motion_rows if r["signature"]),
    },
    "clip_map": {
        "rows": len(clip_rows),
        "by_kind": dict(Counter(r["kind"] for r in clip_rows)),
        "by_convertible": dict(Counter(r["convertible"] for r in clip_rows)),
        "by_class": dict(Counter(r["class"] for r in clip_rows)),
        "by_block_reason": dict(Counter(r["block_reason"] or "convertible" for r in clip_rows)),
        "motion_resolved": sum(1 for r in clip_rows if r["motion_id"] not in (None, SENTINEL)),
        "motion_unresolved": sum(1 for r in clip_rows if r["motion_id"] in (None, SENTINEL)),
        "unresolved_cae_adefs_named": sum(1 for r in clip_rows
                                          if r["motion_id"] in (None, SENTINEL) and r.get("adefs_name")),
        "unresolved_reversals_no_name": sum(1 for r in clip_rows
                                            if r["kind"] == "reversals" and r["motion_id"] in (None, SENTINEL)),
        "adefs_named": sum(1 for r in clip_rows if r.get("adefs_name")),
        "in_hand": sum(1 for r in clip_rows if r["in_hand"]),
        "decoded": sum(1 for r in clip_rows if r["decoded"]),
        "landed": sum(1 for r in clip_rows if r["landed"]),
        "reversals_file_distinct_hashes": sum(1 for r in clip_rows
                                              if any("reversals.clips" in p for p in r["files"])),
        "reversals_file_identified": sum(1 for r in clip_rows
                                         if any("reversals.clips" in p for p in r["files"])
                                         and r["motion_id"] not in (None, SENTINEL)),
        "unidentified_reversals": sum(1 for r in clip_rows
                                      if r["kind"] == "reversals" and r["motion_id"] in (None, SENTINEL)),
        "identified_reversals": sum(1 for r in clip_rows
                                    if r["kind"] == "reversals" and r["motion_id"] not in (None, SENTINEL)),
    },
    "cak_census": {
        "clips_entries_bf01_bf03": census["clips_entries"],
        "distinct_clips_files": len(distinct),
        "distinct_motionarea_files": len(ma_files),
        "distinct_cae_files": len(cae_files),
        "distinct_other_animbank_files": len(other_files),
        "distinct_clips_bytes": total_distinct_bytes,
        "distinct_motionarea_bytes": ma_bytes,
        "distinct_cae_bytes": cae_bytes,
        "distinct_other_animbank_bytes": other_bytes,
        "fnv1a64_path_hash_verified": "%d/%d" % (census["fnv_ok"], census["fnv_checked"]),
        "parsed_distinct_files": len(contrib_bases),
        "parsed_distinct_motionarea_files": len(contrib_ma),
        "contributing_motionarea_bytes": contrib_ma_bytes,
        "motions_in_contributing_areas": motions_covered,
    },
    "full_bank_estimate": {
        "method": ("Bytes-scaled: parsed MotionArea distinct hashes x (total MA bytes / contributing MA bytes); "
                   "cross-checked per-motion: parsed MA hashes per motion covered by contributing areas "
                   "x all motions (8,459). Other animbanks scaled at the MA bytes/hash rate AND at the "
                   "reversals.clips rate (25,617 B/record, the one parsed animbank file) — very rough: 0/41 parsed. "
                   "CAE + reversals are fully parsed (actuals)."),
        "motionarea_records_bytes_scaled": ma_estimate,
        "motionarea_records_per_motion": ma_estimate_motions,
        "other_animbank_records_estimate": other_estimate,
        "other_animbank_records_rev_rate": other_estimate_rev_rate,
        "cae_records_actual": cae_hashes,
        "reversals_records_actual": rev_hashes,
        "total_distinct_clips_low": total_estimate_lo,
        "total_distinct_clips_high": total_estimate_hi,
        "parsed_distinct_clips": len(clip_rows),
        "note": ("ESTIMATE, not a count: bytes/record varies across banks and variant counts vary "
                 "per motion; the other-animbank figure includes facial/camera/crowd clips, not all "
                 "skeleton. Exact total requires extracting all 393 MotionArea + 41 animbank files "
                 "(VM pull, disk-gated)."),
    },
    "in_hand_banks": sorted(in_hand_banks),
}

# ---- write outputs ---------------------------------------------------------------
def write(name, obj):
    path = os.path.join(OUT, name)
    with open(path, "w") as f:
        json.dump(obj, f, separators=(",", ":"))
    print("wrote", name, os.path.getsize(path), "bytes")


write("animit-move-map.json", {
    "schema": "bannon/2k26-animit-move-map/v1",
    "source": "WWE 2K26 v1.06 (FitGirl) — library.json + CAMMoveData + move-clip-linkage + 673 movesets + equivalence",
    "generated": "2026-11-22",
    "counts": cov["move_map"],
    "rows": move_rows,
})
write("animit-motion-map.json", {
    "schema": "bannon/2k26-animit-motion-map/v1",
    "source": "WWE 2K26 v1.06 (FitGirl) — CAMMoveData (8,167 motions) + nonmove motions (292)",
    "generated": "2026-11-22",
    "counts": cov["motion_map"],
    "rows": motion_rows,
})
write("animit-clip-map.json", {
    "schema": "bannon/2k26-animit-clip-map/v1",
    "source": "WWE 2K26 v1.06 (FitGirl) — clip-catalog (151 files) + lane (c) decode-report (13 banks)",
    "generated": "2026-11-22",
    "counts": cov["clip_map"],
    "rows": clip_rows,
})
write("animit-move-slots.json", {
    "schema": "bannon/2k26-animit-move-slots/v1",
    "source": "CharMoveSetDataTable.jsfb — 673 wrestlers x 358 slots (156,905 assignments)",
    "generated": "2026-11-22",
    "motions": len(slot_index),
    "assignments": sum(len(v) for v in slot_index.values()),
    "index": slot_index,
})
write("animit-coverage.json", cov)

print(json.dumps(cov, indent=1))
print("DONE")
