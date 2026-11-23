#!/usr/bin/env python3
"""Build the ws6 Tripo3D inventory CSV + tier stats from all measurement JSONs.

Inputs (all in this workdir unless noted):
  tripo_measured_local69.json  - 69 import-log GLBs, measured locally
  measured_assets_models.json  - 500 assets/models GLBs, measured locally
  tripo_measured_remote.json   - 45 remote GLBs (Models tripo3d + Vain _wh + mocap)
  import-log-parsed.json       - (tripo-audit workdir) 69 files -> char/attire/source
Outputs:
  tripo-inventory.csv          - one row per Tripo file
  tripo_stats.json             - tier stats for TIER-LADDER.md / REPORT.md
"""
import csv
import json
import os
import statistics
import sys

sys.path.insert(0, "/home/hatch/workspace/newer-models-round2/ws6")
from measure_glb import read_glb_json_chunk, measure_file  # noqa: E402

WS = "/home/hatch/workspace/newer-models-round2/ws6"
REPO = "mhvnsnt/Bannon"
BRANCH = "muse/web-upgrade"
CLONE = "/home/hatch/workspace/bannon-movement/fix/repo"

# ---------------------------------------------------------------- helpers
def tripo_uuid(gltf):
    """Tripo model UUID from tripo_node_/tripo_mesh_ names, else ''."""
    for n in gltf.get("nodes", []):
        name = n.get("name", "")
        if name.startswith("tripo_node_") or name.startswith("tripo_mesh_"):
            return name.split("_", 2)[2]
    for m in gltf.get("meshes", []):
        name = m.get("name", "")
        if name.startswith("tripo_node_") or name.startswith("tripo_mesh_"):
            return name.split("_", 2)[2]
    return ""

def studio_url(uuid):
    return ("https://studio.tripo3d.ai/3d-model/" + uuid) if uuid else ""

def row(character, char_key, attire, location, verts, tris, rig, variant,
        source_note, uuid="", measured="measured"):
    return {
        "character": character, "char_key": char_key, "attire": attire,
        "file_location": location, "verts": verts, "polys": tris,
        "tris": tris, "rig": rig, "variant": variant,
        "tripo_uuid": uuid, "tripo_studio_url": studio_url(uuid),
        "measurement": measured, "source_note": source_note,
    }

def rig_str(m):
    if m.get("skins", 0) == 0:
        return "static (no skeleton)"
    return "%d-joint rig (%d skin%s)" % (
        m.get("joints", 0), m.get("skins", 0),
        "s" if m.get("skins", 0) != 1 else "")

rows = []

# ---------------------------------------------------------------- 1. characters/ 69
parsed = json.load(open(
    "/home/hatch/workspace/bannon-tripo-wireup/tripo-audit/import-log-parsed.json"))
local69 = json.load(open(os.path.join(WS, "tripo_measured_local69.json")))
CHARKEY = {
    "Awa Pop": "AWA_POP", "Bruno": "BRUNO", "Buffalo Bill": "BUFFALO_BILL",
    "Cain Elias": "CAIN_ELIAS", "Cornerstone": "CORNERSTONE",
    "Cornerstone (Ryuji Rock dir)": "CORNERSTONE",
    "Cyborg Stick-Up": "STICK_UP", "Doc Frank": "DOC_FRANK",
    "Edwin J. Kennedy": "EDWIN_KENNEDY", "Jager": "JAGER",
    "Kevin (the Master Soul)": "KEVIN", "Kiko \"The Ghost\" Tanaka": "KIKO_TANAKA",
    "King Tyrant": "KING_TYRANT", "Kinpo": "KINPO", "Kronos": "KRONOS",
    "Master Sensei": "MASTER_SENSEI", "Michiko": "MICHIKO", "Pablo": "PABLO",
    "Pantera": "PANTERA", "Purple Rain": "PURPLE_RAIN", "Scimitar": "SCIMITAR",
    "Silvertongue": "SILVERTONGUE", "Skull": "SKULL", "Star": "STAR",
    "Tarzanian Devil": "TARZANIAN_DEVIL", "Theory": "THEORY", "Titan": "TITAN",
    "Vain Abel": "VAIN_ABEL", "Wreck Patterson": "WRECK_PATTERSON",
    "Yukihyō": "YUKIHYO", "Zui": "ZUI",
}
# display-name normalization: one name per char_key
CHAR_DISPLAY = {"Cornerstone (Ryuji Rock dir)": "Cornerstone",
                "Cyborg Stick-Up": "Stick-Up"}
for char, entries in parsed.items():
    disp = CHAR_DISPLAY.get(char, char)
    for e in entries:
        rel = "assets/characters/" + e["file"]
        m = local69[rel]
        uuid = ""
        try:
            uuid = tripo_uuid(read_glb_json_chunk(os.path.join(CLONE, rel)))
        except Exception:
            pass
        rows.append(row(disp, CHARKEY.get(char, ""), e["attire"],
                        "%s:%s:%s" % (REPO, BRANCH, rel),
                        m["verts"], m["tris"], rig_str(m), "primary",
                        "Import log 2026-11-19; source %s; height %sm; %s"
                        % (e["source"], e.get("height", "?"), e.get("notes", "")),
                        uuid))

# ---------------------------------------------------------------- 2. theory_attire01_rigged (local copy)
m = measure_file("/home/hatch/workspace/bannon-upgrade-theory-renders/theory_attire01_rigged.glb")
rows.append(row("Theory", "THEORY", "Attire 1 auto-rigged build (Theory's DEFAULT)",
                "%s:%s:assets/characters/theory/theory_attire01_rigged.glb"
                % (REPO, BRANCH),
                m["verts"], m["tris"], rig_str(m),
                "derivative (auto-rig of theory_attire01.glb; same mesh)",
                "Auto-rigged build landed after the import log; same Tripo mesh as "
                "theory_attire01 (tripo 588251b2); measured from workspace copy "
                "bannon-upgrade-theory-renders/theory_attire01_rigged.glb",
                "588251b2-d547-4a55-adf1-a79b6eddda0c"))

# ---------------------------------------------------------------- 3. _wh duplicates (Cain local, Vain remote)
cain_wh = {
    "assets/characters/cain_elias/cain_elias_attire01_rigged_wh.glb":
        (992141, 1931623, "1 skin / 50 joints"),
    "assets/characters/cain_elias/cain_elias_attire01_rigged_cdn_wh.glb":
        (992387, 1931623, "1 skin / 50 joints"),
    "assets/characters/cain_elias/cain_elias_attire01_unrigged_wh.glb":
        (992141, 1931623, "static (no skeleton)"),
}
for rel, (v, t, r) in cain_wh.items():
    rows.append(row("Cain Elias", "CAIN_ELIAS",
                    "Attire 1 _wh variant (%s)" % rel.split("_")[-1].replace(".glb", ""),
                    "%s:%s:%s" % (REPO, BRANCH, rel), v, t, r,
                    "DUPLICATE — do not wire (same Tripo model as wired attire01)",
                    "Same Tripo model ef8dc448 (same tris/textures/joints as wired "
                    "attire01); measured from tripo-audit workdir copy",
                    "ef8dc448-eeac-4b2f-91aa-020cabbb42b0"))
remote = json.load(open(os.path.join(WS, "tripo_measured_remote.json")))
for rel in sorted(remote):
    if "_wh.glb" not in rel:
        continue
    m = remote[rel]
    if "error" in m:
        continue
    att = rel.split("/")[-1].replace("vain_abel_", "").replace(".glb", "")
    twin = att.replace("_rigged_wh", "").replace("_unrigged_wh", "")
    uuid = (m.get("tripo_nodes") or [""])[0].replace("tripo_node_", "")
    rows.append(row("Vain Abel", "VAIN_ABEL", "Attire %s _wh variant" % twin[-2:],
                    "%s:%s:%s" % (REPO, BRANCH, rel),
                    m["verts"], m["tris"], rig_str(m),
                    "DUPLICATE — do not wire (same Tripo model as wired %s)" % twin,
                    "Tri count identical to wired %s.glb; same Tripo UUID" % twin,
                    uuid))

# ---------------------------------------------------------------- 4. assets/models/ Tripo files
models = json.load(open(os.path.join(WS, "measured_assets_models.json")))
NON_TRIPO_TOP = {
    "assets/models/SOMBRA_NEGRA.glb",  # Sketchfab (2K22 Damian Priest rip)
    "assets/models/O_GODD_DAMME_rigged.glb", "assets/models/PERK_SPANGLED_rigged.glb",
    "assets/models/STONE_CORE_rigged.glb", "assets/models/WILDEBEEST_rigged.glb",
    "assets/models/wrestler_base.glb", "assets/models/wrestler_base_rig28.glb",
    "assets/models/xbot.glb",
}
CHARS = [
    ("CAIN_ELIAS", "Cain Elias", "CAIN_ELIAS"),
    ("EDWIN_KENNEDY", "Edwin J. Kennedy", "EDWIN_KENNEDY"),
    ("EL_TORO_DE_ORO", "El Toro de Oro", "EL_TORO_DE_ORO"),
    ("HALL_NIGHTER", "Hall Nighter", "HALL_NIGHTER"),
    ("MASTER_SENSEI", "Master Sensei", "MASTER_SENSEI"),
    ("NPC_FINXSSE", "Finxsse", "FINXSSE"),
    ("STAN_COMBS", 'Stan "Honey" Combs', "STAN_COMBS"),
    ("TARZANIAN_DEVIL", "Tarzanian Devil", "TARZANIAN_DEVIL"),
    ("TRIPLE_XXX", "Triple XXX", "TRIPLE_XXX"),
    ("WRECK_PATTERSON", "Wreck Patterson", "WRECK_PATTERSON"),
    ("AARON_RUBEN", "Aaron Ruben", "AARON_RUBEN"),
    ("BANNON", "Bannon", "BANNON"),
    ("BRUTUS", "Brutus", "BRUTUS"),
    ("CIPHER", "Cipher", "CIPHER"),
    ("CODY", "Cody", "CODY"),
    ("ECHO", "Echo", "ECHO"),
    ("HOLLOW", "Hollow", "HOLLOW"),
    ("JAGER", "Jager", "JAGER"),
    ("KOBRA", "Kobra", "KOBRA"),
    ("MAIME", "Maime", "MAIME"),
    ("ONYX", "Onyx", "ONYX"),
    ("PABLO", "Pablo", "PABLO"),
    ("STATIC", "Static", "STATIC"),
    ("STICKUP", "Stick-Up", "STICK_UP"),
    ("TITAN", "Titan", "TITAN"),
    ("TYNESHIA", "Queen Tyneshia", "TYNESHIA"),
    ("VIPER", "Viper", "VIPER"),
]
ATTIRE_LABEL = {
    "muscular": "Muscular alt", "tattered": "Tattered alt",
    "corset": "Corset/Vamp", "street": "Street", "straightjacket": "Straightjacket",
    "ring": "Ring/Entrance (leather coat)", "snakeskin": "Snakeskin",
    "godwithin": "God Within", "gear": "Wrestling gear",
    "feral": "Feral", "feral_v2": "Feral v2", "minion": "Minion",
    "sober": "Sober", "stressed": "Stressed",
    "unchained": "Unchained", "unchained_v2": "Unchained v2",
    "rose": "Rose", "blackreign": "Black Reign", "goldenbull": "Golden Bull",
    "unmasked": "Unmasked", "white": "White/Masked", "v2": "v2", "white_v2": "White v2",
    "suit": "Suit/Manager", "tights": "Tights", "trunks": "Trunks",
    "attire2": "Attire 2", "attire3": "Attire 3",
    "beard": "Beard", "coat": "Trench coat", "dec": "Decimated build",
    "alt": "Attire 2", "HQ": "HQ full-density original", "v3": "v3",
}
for rel in sorted(models):
    if rel.count("/") != 2 or rel in NON_TRIPO_TOP:
        continue
    m = models[rel]
    base = rel.split("/")[-1][:-4]
    char = key = None
    for prefix, cname, ckey in CHARS:
        if base == prefix or base.startswith(prefix + "_"):
            char, key = cname, ckey
            rest = base[len(prefix):].lstrip("_")
            break
    if char is None:
        continue
    # variant classification
    if rest.endswith("_repaired"):
        variant = "repaired duplicate (geometry-identical to original)"
        rest2 = rest[:-len("_repaired")]
    elif rest.endswith("_rigready"):
        variant = "rigready split (same mesh, 15 named parts)"
        rest2 = rest[:-len("_rigready")]
    elif rest.endswith("_rig28"):
        variant = "re-skinned derivative (same mesh, 58j rig)"
        rest2 = rest[:-len("_rig28")]
    elif rest.endswith("_skinned"):
        variant = "skinned derivative (same mesh)"
        rest2 = rest[:-len("_skinned")]
    elif rest.endswith("_rigged"):
        variant = "rigged build (same mesh)"
        rest2 = rest[:-len("_rigged")]
    else:
        variant = "primary"
        rest2 = rest
    attire = ATTIRE_LABEL.get(rest2, rest2.replace("_", " ").title() if rest2 else "Default")
    uuid = ""
    try:
        uuid = tripo_uuid(read_glb_json_chunk(os.path.join(CLONE, rel)))
    except Exception:
        pass
    note = ("Canon Tripo model (CANON_MODELS.md / owner-drop pipeline: Tripo "
            "generation + auto-skin + decimate-to-18k).")
    if base.startswith("STICKUP_HQ"):
        note = "Full-density Tripo original of Stick-Up (TRIPPEDD rig_repair)."
    if base.startswith("CODY_gear") and variant == "primary":
        note = "Tripo original (tripo_node d82d220f); full-density source is " \
               "models/Models tripo3d/codywrestlinggear1.glb."
    if base.startswith("TARZANIAN_DEVIL_dec"):
        note = "Tripo (tripo_node ef2f5f80); decimated build."
    rows.append(row(char, key, attire, "%s:%s:%s" % (REPO, BRANCH, rel),
                    m["verts"], m["tris"], rig_str(m), variant, note, uuid))

# ---------------------------------------------------------------- 5. models/Models tripo3d/
MT = {
    "330f70aa-1686-4807-85b9-2138fd29f7bc.glb": ("Onyx", "ONYX", "Corset/Vamp (raw Tripo export)",
        "Raw Tripo export; same file as onyxcorsetandvamppaint.glb (identical bytes/counts)."),
    "BANNON_alt_rigready (1).glb": ("Maime", "MAIME", "Rigready split (mislabeled BANNON_alt)",
        "CANON_MODELS.md: mat efcf3606 = MAIME, not Bannon; same mesh as MAIME_v1_rigready."),
    "BANNON_alt_rigready.glb": ("Maime", "MAIME", "Rigready (EMPTY 0-byte file)",
        "0-byte placeholder in the repo; no mesh. (1) copy holds the real file."),
    "BANNON_masked_rigready.glb": ("Maime", "MAIME", "Tattered rigready split (mislabeled BANNON_masked)",
        "CANON_MODELS.md: mat 816d669b = MAIME Tattered; same mesh as MAIME_v4_rigready."),
    "BANNON_v1_clean.glb": ("Bannon", "BANNON", "v1 clean (tripo 386f14fb)",
        "Trimesh-cleaned Tripo export of the canon Bannon mesh."),
    "BANNON_v1_rigready.glb": ("Bannon", "BANNON", "v1 rigready split (15 parts)",
        "Rigready split of BANNON_v1_clean (same tris)."),
    "BANNON_v2_split.glb": ("Bannon", "BANNON", "Muscular v2 split (partial, 10,442 tris)",
        "Tripo mesh f8bae5d8 (Muscular); single-part split, lower density than v3."),
    "BANNON_v3_split.glb": ("Bannon", "BANNON", "Muscular v3 split (21,390 tris)",
        "Tripo mesh f8bae5d8 (Muscular); single-part split."),
    "MAIME_v1_clean.glb": ("Maime", "MAIME", "v1 clean (tripo efcf3606)",
        "Trimesh-cleaned Tripo export of the canon Maime mesh."),
    "MAIME_v1_rigready.glb": ("Maime", "MAIME", "v1 rigready split (15 parts)",
        "Rigready split of MAIME_v1_clean (same tris); same file as BANNON_alt_rigready (1)."),
    "MAIME_v2_rigready.glb": ("Maime", "MAIME", "Tattered v2 rigready split",
        "Same mesh as assets/models/MAIME_tattered.glb (identical counts)."),
    "MAIME_v2_split.glb": ("Maime", "MAIME", "Tattered v2 split",
        "Tripo mesh 816d669b (Tattered)."),
    "MAIME_v3_rigready.glb": ("Maime", "MAIME", "Tattered v3 rigready split",
        "Tattered variant, 6,058 tris."),
    "MAIME_v3_split.glb": ("Maime", "MAIME", "Tattered v3 split",
        "Tripo mesh 816d669b (Tattered)."),
    "MAIME_v4_rigready.glb": ("Maime", "MAIME", "Tattered v4 rigready split",
        "Same mesh as BANNON_masked_rigready (identical counts)."),
    "MAIME_v4_split.glb": ("Maime", "MAIME", "Tattered v4 split",
        "Tripo mesh 816d669b (Tattered)."),
    "cfa62ce5-4acd-4f1a-b04b-0a2d892fa2d1.glb": ("Maime", "MAIME", "Raw Tripo export (tripo efcf3606)",
        "Raw Tripo export; near-twin of MAIME_v1_clean (47,944 vs 47,815 tris)."),
    "cody sober.glb": ("Cody", "CODY", "Sober (full-density Tripo original)",
        "Full-density Tripo original of CODY_sober (18k decimated in assets/models)."),
    "codystressedamdcoked.glb": ("Cody", "CODY", "Stressed (full-density Tripo original)",
        "Full-density Tripo original of CODY_stressed."),
    "codywrestlinggear1.glb": ("Cody", "CODY", "Wrestling gear (full-density Tripo original)",
        "Full-density Tripo original of CODY_gear (same tripo_node d82d220f)."),
    "onyxcholafacepaintans spiked bodysuit.glb": ("Onyx", "ONYX", "Chola/Spiked (raw Tripo export)",
        "Raw Tripo export tripo 2554cf43; source of assets/models/ONYX.glb."),
    "onyxcorsetandvamppaint.glb": ("Onyx", "ONYX", "Corset/Vamp (raw Tripo export)",
        "Raw Tripo export tripo 7079dc00; source of assets/models/ONYX_corset.glb; same file as 330f70aa."),
    "onyxstraightjacketskirt.glb": ("Onyx", "ONYX", "Straightjacket (full-density Tripo original)",
        "Full-density Tripo original of ONYX_straightjacket. NOTE: CANON_MODELS.md says the Drive copy was truncated; repo copy JSON chunk parses OK (full BIN integrity not verified)."),
    "onyxstreetgear.glb": ("Onyx", "ONYX", "Street (full-density Tripo original)",
        "Full-density Tripo original of ONYX_street."),
}
for fname, (char, key, attire, note) in MT.items():
    rel = "models/Models tripo3d/" + fname
    m = remote.get(rel, {})
    if "error" in m or not m:
        rows.append(row(char, key, attire, "%s:%s:%s" % (REPO, BRANCH, rel),
                        "", "", "n/a (empty file)", "EMPTY FILE — no mesh",
                        note + " Fetch returned 0 bytes (repo size 0).", "",
                        measured="n/a (empty)"))
        continue
    uuid = (m.get("tripo_nodes") or [""])[0]
    uuid = uuid.replace("tripo_node_", "").replace("tripo_mesh_", "")
    variant = "raw upload-bank file (source; not wired as an attire)"
    if "rigready" in fname:
        variant = "rigready split (same mesh; upload-bank copy)"
    if "split" in fname:
        variant = "split export (same mesh; upload-bank copy)"
    if fname in ("330f70aa-1686-4807-85b9-2138fd29f7bc.glb",
                 "cfa62ce5-4acd-4f1a-b04b-0a2d892fa2d1.glb"):
        variant = "raw Tripo export (UUID filename; upload-bank copy)"
    rows.append(row(char, key, attire, "%s:%s:%s" % (REPO, BRANCH, rel),
                    m["verts"], m["tris"], rig_str(m), variant, note, uuid))

# ---------------------------------------------------------------- write CSV
fieldnames = ["character", "char_key", "attire", "file_location", "verts",
              "polys", "tris", "rig", "variant", "tripo_uuid",
              "tripo_studio_url", "measurement", "source_note"]
with open(os.path.join(WS, "tripo-inventory.csv"), "w", newline="") as f:
    w = csv.DictWriter(f, fieldnames=fieldnames)
    w.writeheader()
    for r in rows:
        w.writerow(r)

# ---------------------------------------------------------------- stats
def nums(rs):
    return [r["tris"] for r in rs if isinstance(r["tris"], int)]

stats = {}
stats["total_tripo_files"] = len(rows)
stats["characters"] = sorted(set(r["character"] for r in rows))
stats["n_characters"] = len(stats["characters"])
by_loc = {}
for r in rows:
    loc = r["file_location"].split(":")[2].split("/")[0] + "/" + \
        r["file_location"].split(":")[2].split("/")[1]
    by_loc.setdefault(loc, []).append(r)
for loc, rs in sorted(by_loc.items()):
    t = nums(rs)
    stats[loc] = {"files": len(rs), "tris_mean": round(statistics.mean(t), 1) if t else None,
                  "tris_median": statistics.median(t) if t else None,
                  "tris_min": min(t) if t else None,
                  "tris_max": max(t) if t else None}
# full-density Tripo (characters/ primaries)
prim = [r for r in rows if r["variant"] == "primary"
        and "assets/characters/" in r["file_location"]]
t = nums(prim)
stats["characters_primary"] = {"files": len(prim),
    "tris_mean": round(statistics.mean(t), 1), "tris_median": statistics.median(t),
    "tris_min": min(t), "tris_max": max(t)}
hi = [r for r in prim if r["tris"] > 1000000]
t_hi = nums(hi)
stats["family_full_density_WH"] = {"files": len(hi),
    "tris_mean": round(statistics.mean(t_hi), 1),
    "tris_median": statistics.median(t_hi),
    "tris_min": min(t_hi), "tris_max": max(t_hi)}
lo = [r for r in prim if 1000 < r["tris"] <= 200000]
t_lo = nums(lo)
stats["family_decimated_ashlane_drive"] = {"files": len(lo),
    "tris_mean": round(statistics.mean(t_lo), 1),
    "tris_median": statistics.median(t_lo),
    "tris_min": min(t_lo), "tris_max": max(t_lo)}
stats["characters_full_density_gt1M"] = len(hi)
stats["characters_decimated_lt200k"] = len(lo)
# 18k decimated canon set
canon18 = [r for r in rows if "assets/models/" in r["file_location"]
           and isinstance(r["tris"], int) and 17000 <= r["tris"] <= 19000]
stats["canon_18k_files"] = len(canon18)
# distinct (character, attire) pairs = distinct attires across all files
stats["distinct_char_attire_pairs"] = len(
    set((r["char_key"], r["attire"]) for r in rows))
# distinct meshes estimate: group by (char, tris, uuid-or-attire-base)
seen = set()
for r in rows:
    if not isinstance(r["tris"], int):
        continue
    key = (r["character"], r["tris"],
           r["tripo_uuid"] or r["attire"].split(" (")[0])
    seen.add(key)
stats["distinct_mesh_signatures_char_tris_uuid"] = len(seen)
json.dump(stats, open(os.path.join(WS, "tripo_stats.json"), "w"), indent=1)
print("rows:", len(rows))
print(json.dumps(stats, indent=1))
