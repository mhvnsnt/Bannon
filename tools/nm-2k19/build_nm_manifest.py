#!/usr/bin/env python3
"""Build the No Mercy full-bank clips manifest for the Bannon move library.

Inputs:
  - stage/src/western-heart/teardown/wwf-no-mercy/animations/manifest.json
    (5,787 clips, W3c-corrected bank)
  - stage/src/western-heart/teardown/wwf-no-mercy/moves/moves-enriched.json
    (1,682 moves with anim_file_id -> move name/category)
  - stage/bannon-assets_moves_no-mercy_batch-manifest.json (499 converted)
  - stage/bannon-assets_moves_no-mercy_already-wired.json (46 sibling clips)
  - western-heart tree (blob SHAs per clip file, for provenance)

Output: data/assets/moves/nm/clips-manifest.json

The .npy clip bytes are NOT in Bannon (see pack_status). Converted clips
live at assets/moves/no-mercy/clips/NM_*.json (M3 lane) and
assets/moves/clips/AKI_*.json (sibling lane) — this manifest POINTS at
them; it does not duplicate them.
"""
import json
import os

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(WORK, "stage", "src", "western-heart",
                   "teardown", "wwf-no-mercy")
WH_TREE_DIR = os.path.expanduser("~/workspace/bannon-pullin-all/western-heart")
OUT = os.path.join(WORK, "data", "assets", "moves", "nm")
os.makedirs(OUT, exist_ok=True)

wh_manifest = json.load(open(os.path.join(SRC, "animations", "manifest.json")))
moves = json.load(open(os.path.join(SRC, "moves", "moves-enriched.json")))
batch = json.load(open(os.path.join(
    WORK, "stage", "bannon-assets_moves_no-mercy_batch-manifest.json")))
wired = json.load(open(os.path.join(
    WORK, "stage", "bannon-assets_moves_no-mercy_already-wired.json")))

# blob SHAs from the WH tree (provenance per clip file)
tree = json.load(open(os.path.join(WH_TREE_DIR, "tree-td-wwf-no-mercy.json")))
blob_sha = {}
for e in tree.get("tree", []):
    if e.get("type") == "blob" and e["path"].startswith("animations/clips/"):
        blob_sha[e["path"].split("/")[-1]] = e["sha"]

# move names per anim_file_id (lowercase hex, e.g. '0x33a9')
moves_by_fid = {}
for m in moves:
    fid = (m.get("anim_file_id") or "").lower()
    if not fid:
        continue
    moves_by_fid.setdefault(fid, []).append({
        "name": m.get("name"),
        "category": m.get("category"),
        "menu_label": m.get("menu_label"),
        "anim_id": m.get("anim_id"),
        "master_move_id": m.get("master_move_id"),
    })

# converted clips: file_id (bare hex, upper) -> converted clip file
converted = {}
for name, fid in batch.items():
    converted[fid.upper()] = {
        "clip": name,
        "file": f"assets/moves/no-mercy/clips/{name}.json",
        "converted_by": "M3 lane",
    }
for name, rec in wired.items():
    fid = (rec.get("file_id") or "").replace("0x", "").upper()
    if fid and fid not in converted:
        converted[fid] = {
            "clip": name,
            "file": f"assets/moves/clips/{name}.json",
            "converted_by": "sibling web-game lane",
        }

entries = []
n_move = n_system = n_converted = 0
for c in wh_manifest["clips"]:
    fid = c["file_id"]  # '0x2dd9'
    bare = fid.replace("0x", "").upper()
    fname = c["file"].split("/")[-1]
    conv = converted.get(bare)
    if c.get("kind") == "move":
        n_move += 1
    else:
        n_system += 1
    if conv:
        n_converted += 1
    entries.append({
        "clip_id": f"NM_{bare}",
        "file_id": fid,
        "file": c["file"],
        "nframes": c.get("nframes"),
        "kind": c.get("kind"),
        "anim_id": c.get("anim_id"),
        "toki2": c.get("toki2"),
        "moves": moves_by_fid.get(fid.lower(), []),
        "converted": bool(conv),
        "converted_clip": conv["clip"] if conv else None,
        "converted_file": conv["file"] if conv else None,
        "converted_by": conv["converted_by"] if conv else None,
        "pack_offset": None,
        "pack_status": "pending",
        "source_blob_sha": blob_sha.get(fname),
        "source_file": f"teardown/wwf-no-mercy/animations/clips/{fname}",
    })

out = {
    "_meta": {
        "source": "WWF No Mercy (USA) (Rev-A) AKI animation bank, W3c-corrected re-extraction (western-heart PR #1755)",
        "built_by": "tools/nm-2k19/build_nm_manifest.py",
        "rom": wh_manifest.get("rom"),
        "format": wh_manifest.get("format"),
        "format_doc": "assets/moves/nm/FORMAT.md",
        "move_anim_base": wh_manifest.get("move_anim_base"),
        "range": wh_manifest.get("range"),
        "counts": {"clips": len(entries), "move_clips": n_move,
                   "system_clips": n_system, "converted": n_converted,
                   "unconverted": len(entries) - n_converted},
        "converted_sources": {
            "m3_batch": "assets/moves/no-mercy/batch-manifest.json (499 clips)",
            "sibling": "assets/moves/no-mercy/already-wired.json (46 clips)",
        },
        "pack_status": "pending",
        "pack_note": ("The raw .npy clip bytes are NOT in Bannon yet. The pack builder "
                      "(tools/nm-2k19/build_nm_clip_pack.py) fetches the 5,787 .npy files "
                      "from western-heart and packs them into assets/moves/nm/clips.pack "
                      "with offsets — held by an execution-risk flag on the bulk binary "
                      "fetch (2026-11-21). Until the pack lands, unconverted clips resolve "
                      "through this manifest to their WH source file + blob SHA, and the "
                      "lookup brick reports pack-pending honestly. Converted clips play "
                      "from their Bannon JSON files today."),
        "move_linkage": ("moves[] joins moves-enriched.json on anim_file_id; the full "
                         "1,626-move assignment universe (with phases) lives at "
                         "assets/moves/no-mercy/no-mercy-move-assignments.json."),
    },
    "joints": wh_manifest.get("joints", []),
    "entries": entries,
}
with open(os.path.join(OUT, "clips-manifest.json"), "w") as f:
    json.dump(out, f, indent=1)
print(f"NM manifest: {len(entries)} clips ({n_move} move + {n_system} system), "
      f"{n_converted} converted, {len(entries) - n_converted} unconverted")
