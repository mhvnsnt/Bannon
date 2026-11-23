#!/usr/bin/env python3
"""Build the NM + 2K19 + WMXIX supplemental CAW catalog for BANNON_CUSTOMIZE.

Inputs (stage/src/, fetched from western-heart @ 9c3461db):
  - teardown/wwf-no-mercy/caw/caw-categories.json (15 cats, 243 ROM string runs)
  - teardown/wmxix/caw-parts/files.tsv (2,690 rows; Bannon already holds a
    byte-identical copy at assets/creation/wmxix-caw-catalog.tsv — read, not copied)
  - teardown/wwe2k19/extracted/edit/ch/*/F423F.cnct (5 CAW texture-slot tables)

Outputs (data/, mirrors repo paths):
  - assets/creation/nm-2k19-caw-parts.json  (CUSTOMIZE catalog shape)
  - assets/creation/nm-2k19-slots.json      (supplemental slot map)
  - assets/creation/2k19-cnct-slots.json    (parsed CNCT slot tables)

Honesty rules (do not weaken):
  - cas_id values are namespaced (nm_/wmxix_/k19_) and cas_id_verified=false:
    they are NOT 2K26 SDB ids. The key scheme is documented in _meta.
  - geometry_status is per-part and never upgraded without a mesh in hand.
  - NM ROM string runs are carried raw+clean; runs that concatenate several
    menu strings (the ROM packs them without separators) are flagged
    name_scheme 'nm-rom-string-run' and NOT split by guessing.
"""
import json
import os
import re

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(WORK, "stage", "src", "western-heart")
OUT = os.path.join(WORK, "data", "assets", "creation")
os.makedirs(OUT, exist_ok=True)

PARTS = []


def add_part(cat, cas_id, name, **kw):
    p = {"cat": cat, "cas_id": cas_id, "cas_id_verified": False,
         "cas_id_source": "nm-2k19-pull", "name": name}
    p.update(kw)
    PARTS.append(p)


# ---------- 1. No Mercy CAW menu options ----------
NM_CATMAP = {
    "body_type": ("NM_BODY_TYPE", "body"),
    "elbow_pad": ("NM_ELBOW_PAD", "attire"),
    "masks_etc_1": ("NM_MASKS_ETC", "attire"),
    "entrance_attire": ("NM_ENTRANCE_ATTIRE", "attire"),
    "gloves": ("NM_GLOVES", "attire"),
    "feet": ("NM_FEET", "attire"),
    "wrist_band": ("NM_WRIST_BAND", "attire"),
    "hair": ("NM_HAIR", "hair"),
    "front_hair": ("NM_FRONT_HAIR", "hair"),
    "facial_hair": ("NM_FACIAL_HAIR", "hair"),
    "hats_caps": ("NM_HATS_CAPS", "attire"),
    "knee_pad": ("NM_KNEE_PAD", "attire"),
    "masks": ("NM_MASKS", "attire"),
    "accessories": ("NM_ACCESSORIES", "attire"),
    "ring_attire": ("NM_RING_ATTIRE", "attire"),
}
nm_cats = json.load(open(os.path.join(
    SRC, "teardown/wwf-no-mercy/caw/caw-categories.json")))
nm_count = 0
for src_cat, data in nm_cats.items():
    cat, section = NM_CATMAP.get(src_cat, ("NM_" + src_cat.upper(), "attire"))
    for i, run in enumerate(data.get("runs", [])):
        clean = (run.get("clean") or "").strip()
        raw = run.get("raw") or ""
        # A run that concatenates several menu strings has no separators and
        # reads as one long token; flag it, never split it by guessing.
        looks_concat = bool(clean) and len(clean) > 24 and " " not in clean
        name = clean if clean else (raw if raw else f"{src_cat} option {i}")
        add_part(cat, f"nm_{src_cat}_{i:03d}", name,
                 name_scheme="nm-rom-string-run" if looks_concat else "nm-rom-string",
                 geometry_status="menu-option-only",
                 source="No Mercy (N64, AKI)",
                 source_file="assets/creation/nm-caw-categories.json",
                 rom_offset=run.get("offset"), rom_len=run.get("len"),
                 rom_raw=raw if raw != clean else None,
                 section=section)
        nm_count += 1

# ---------- 2. WMXIX CAW parts (from the TSV; file already in Bannon) ----------
WMXIX_CATMAP = {
    "COL": ("WMXIX_COLOR", "attire"),
    "Man": ("WMXIX_MAN", "body"),
    "Woman": ("WMXIX_WOMAN", "body"),
    "Face": ("WMXIX_FACE", "face"),
    "Face_op": ("WMXIX_FACE_OP", "face"),
    "Upper_Body": ("WMXIX_UPPER_BODY", "attire"),
    "Lower_Body": ("WMXIX_LOWER_BODY", "attire"),
    "Gears": ("WMXIX_GEARS", "attire"),
    "Shoes": ("WMXIX_SHOES", "attire"),
    "Hair": ("WMXIX_HAIR", "hair"),
    "Wrist": ("WMXIX_WRIST", "attire"),
    "Gloves": ("WMXIX_GLOVES", "attire"),
    "Knee": ("WMXIX_KNEE", "attire"),
    "Elbow": ("WMXIX_ELBOW", "attire"),
    "common": ("WMXIX_COMMON", "attire"),
    "64gara": ("WMXIX_64GARA", "attire"),
}
wx_count = 0
wx_by_cat = {}
tsv_path = os.path.join(SRC, "teardown/wmxix/caw-parts/files.tsv")
with open(tsv_path) as f:
    header = f.readline()
    assert header.startswith("path"), header
    for line in f:
        fields = line.rstrip("\n").split("\t")
        if len(fields) < 3:
            continue
        path, size, sig = fields[0], fields[1], fields[2]
        # path: edit_data/<BRANCH>/<CATEGORY>/.../<file> where BRANCH is
        # TEX (textures) | MODEL (geometry) | COL (color tables, no subcat).
        # The category is the 3rd segment (Man/Woman/Face/Upper_Body/...).
        parts = path.split("/")
        branch = parts[1] if len(parts) > 1 else "common"
        subcat = parts[2] if len(parts) > 3 else branch
        cat, section = WMXIX_CATMAP.get(subcat, ("WMXIX_" + re.sub(r"[^A-Z0-9]+", "_", subcat.upper()), "attire"))
        n = wx_by_cat.get(cat, 0)
        wx_by_cat[cat] = n + 1
        fname = parts[-1]
        ext = fname.rsplit(".", 1)[-1].lower() if "." in fname else ""
        if sig.startswith("YOBJ"):
            gstatus = "ymg-geometry-pending"
            note = "YOBJ part geometry; needs YMG decode (tools/nm-2k19/convert_wmxix_ymg.py)"
        elif sig.startswith("DUMY"):
            gstatus = "placeholder-no-geometry"
            note = "DUMY placeholder carries no geometry"
        elif ext in ("tex", "tpl", "tga", "tm2", "tpg", "psd"):
            gstatus = "texture-only"
            note = "Texture part (GameCube TPL/.tex decode via decode_tpl.py)"
        else:
            gstatus = "undecoded"
            note = f"Signature {sig}; part identity not yet decoded"
        add_part(cat, f"wmxix_{subcat.lower()}_{n:05d}", fname,
                 name_scheme="wmxix-filename",
                 geometry_status=gstatus,
                 geometry_note=note,
                 source="WrestleMania XIX (GameCube, Yuke's)",
                 source_file="assets/creation/wmxix-caw-catalog.tsv",
                 iso_path=path, iso_branch=branch,
                 size_bytes=int(size) if size.isdigit() else None,
                 signature=sig, section=section)
        wx_count += 1

# ---------- 3. 2K19 CNCT texture slots ----------
SLOT_RE = re.compile(r"^_?[a-z][a-z0-9_]*$")
cnct_dir = os.path.join(SRC, "teardown/wwe2k19/extracted/edit/ch")
chars = []
slot_chars = {}
for ch in sorted(os.listdir(cnct_dir)):
    sub = os.path.join(cnct_dir, ch)
    h = os.listdir(sub)[0]
    cnct = [f for f in os.listdir(os.path.join(sub, h)) if f.endswith(".cnct")][0]
    data = open(os.path.join(sub, h, cnct), "rb").read()
    strs = [s.decode() for s in re.findall(rb"[\x20-\x7e]{3,}", data)]
    slots = sorted({s for s in strs if SLOT_RE.match(s) and s != "cnct"})
    chars.append({"ch": ch, "cnct_file": cnct, "slots": slots,
                  "source": f"teardown/wwe2k19/extracted/edit/ch/{ch}/{h}/{cnct}"})
    for s in slots:
        slot_chars.setdefault(s, []).append(ch)
k19_count = 0
for slot in sorted(slot_chars):
    add_part("K19_TEXTURE", f"k19_{slot}", slot,
             name_scheme="k19-cnct-slot",
             geometry_status="texture-only",
             geometry_note="2K19 CAW texture slot (CNCT); textures are the 597 DDS in WH, not pulled",
             source="WWE 2K19 (Yuke's)",
             source_file="assets/creation/2k19-cnct-slots.json",
             characters=slot_chars[slot], section="texture")
    k19_count += 1

catalog = {
    "_meta": {
        "source": "No Mercy + WrestleMania XIX + WWE 2K19 CAW data (pull-nm-2k19 lane)",
        "built_by": "tools/nm-2k19/build_caw_catalog.py",
        "key_scheme": ("cas_id values are namespaced nm_/wmxix_/k19_ and are NOT "
                       "2K26 SDB ids (cas_id_verified=false on every entry). They are "
                       "stable within this catalog only."),
        "catalog_shape": "CUSTOMIZE catalog shape ({parts:[{cat, cas_id, name, ...}]}) so the provider brick can merge it into BANNON_CUSTOMIZE.catalog",
        "counts": {"nm_caw_options": nm_count, "wmxix_caw_parts": wx_count,
                   "k19_cnct_slots": k19_count, "total": len(PARTS)},
        "not_duplicated": [
            "No Mercy mesh pool (3,570 entries) already indexed at assets/creation/nomercy-mesh-pool-index.json — the provider brick reads that file, it is not copied here.",
            "WMXIX CAW file catalog already at assets/creation/wmxix-caw-catalog.tsv (byte-identical to the WH source) — referenced, not copied.",
        ],
        "geometry_honesty": ("No pulled part is directly appliable by setPart today: "
                             "NM/WMXIX parts are unrigged OBJs or undecoded YMG; 2K19 slots are "
                             "texture names. geometry_status says so per part; the provider "
                             "apply() returns {ok:false} with the specific reason."),
    },
    "parts": PARTS,
}
with open(os.path.join(OUT, "nm-2k19-caw-parts.json"), "w") as f:
    json.dump(catalog, f, indent=1)
print(f"catalog: {len(PARTS)} parts ({nm_count} NM + {wx_count} WMXIX + {k19_count} 2K19)")

# ---------- slot map ----------
slots = {}
for cat in sorted({p["cat"] for p in PARTS}):
    sample = next(p for p in PARTS if p["cat"] == cat)
    if cat.startswith("NM_"):
        kind, status, note = ("unmapped", "catalog-only",
                              "NM CAW menu options; geometry is the referenced OBJ mesh pool (unrigged) — no donor GLB")
        sec = sample.get("section", "attire")
    elif cat.startswith("WMXIX_"):
        kind, status, note = ("unmapped", "catalog-only",
                              "WMXIX CAW parts; YMG geometry decode pending (tools/nm-2k19/convert_wmxix_ymg.py)")
        sec = sample.get("section", "attire")
    else:
        kind, status, note = ("texture", "catalog-only",
                              "2K19 CNCT texture slots; textures not pulled (597 DDS in WH)")
        sec = "texture"
    slots[cat] = {"kind": kind, "status": status, "s": sec, "v": "nm-2k19",
                  "t": cat.lower(), "note": note,
                  "partCount": sum(1 for p in PARTS if p["cat"] == cat)}
slotmap = {
    "_meta": {
        "source": "pull-nm-2k19 lane (supplement to wwe2k26-customize-slots.json)",
        "built_by": "tools/nm-2k19/build_caw_catalog.py",
        "note": ("Supplemental slot map for the NM/WMXIX/2K19 catalog. The provider brick "
                 "merges it into BANNON_CUSTOMIZE.slots. All entries are catalog-only until "
                 "their geometry conversion lands; nothing here claims a swappable mesh."),
    },
    "slots": slots,
}
with open(os.path.join(OUT, "nm-2k19-slots.json"), "w") as f:
    json.dump(slotmap, f, indent=1)
print(f"slot map: {len(slots)} categories")

# ---------- CNCT slot tables ----------
cnct_out = {
    "_meta": {
        "source": "WWE 2K19 extracted/edit/ch/*/F423F.cnct (western-heart teardown/wwe2k19, batch-1 extraction)",
        "built_by": "tools/nm-2k19/build_caw_catalog.py",
        "note": ("CNCT files are the CAW texture-slot tables for 5 CAW characters "
                 "(hash-named; no readable wrestler names in the extraction). Slots are "
                 "texture-map names (_n normal, _mr metal-rough, _pm ?, _p2 ?, _ov overlay, "
                 "dye variants). The raw CNCT/CNPC files ship at assets/creation/2k19/. "
                 "CNPC (24,016 B each) is a binary part-parameter table with no parser yet — "
                 "decode owed, not guessed."),
        "characters": len(chars),
        "unique_slots": len(slot_chars),
    },
    "characters": chars,
    "slots_unique": sorted(slot_chars),
    "slot_characters": slot_chars,
}
with open(os.path.join(OUT, "2k19-cnct-slots.json"), "w") as f:
    json.dump(cnct_out, f, indent=1)
print(f"CNCT: {len(chars)} characters, {len(slot_chars)} unique slots")
