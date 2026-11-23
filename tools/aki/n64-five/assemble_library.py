#!/usr/bin/env python3
"""Assemble the AKI N64 Five move library (Tier 0b) in the PR #165 shape.

Inputs (all in this workdir, built by aki_extract.py / bitpack_decode.py /
akitext_decode.py / twin_match.py):
  *-decoded.json          bit-packed movesets decoded (wm2k, nomercy)
  *-movesets-params.json  raw moveset/params files (all five games)
  *-anims.json            animation manifests (bone hashes, frames)
  *-twinmap.json          early-game twin names (worldtour, vpw64, revenge)
  named-anim-maps.json    NM + WM2000 anim->name maps
  wm2k-akitext-*.json     WM2000 names (0x95/0x96) + categories (0x99)
  pr165-catmap.json       category -> (bannon_2k_row, bannon_2k_kind)
  collision-universe.json PR #165 + Bannon name universes

Outputs (under output/aki-n64-five/):
  move_library.json, source_clip_map.json, move_clip_map_additions.json,
  crossref.json, <game>/<slug>.json per-wrestler files, README.md, gaps.md

Naming: Mars's prefix scheme. A name is prefixed with its game
("No Mercy Elbow") when its normalized form appears in 2+ of the five
games or collides with the PR #165 / Bannon universes. Numbered only if
the prefixed form still collides. Recount must be 0.
"""
import json
import os
import re
import struct
from collections import Counter, defaultdict

from aki_extract import AKIRom, GAMES

WORK = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WORK, "output", "aki-n64-five")

GAMES5 = ["worldtour", "vpw64", "revenge", "wm2k", "nomercy"]
GAME_TAG = {"worldtour": "World Tour", "vpw64": "VPW64", "revenge": "Revenge",
            "wm2k": "WM2000", "nomercy": "No Mercy"}
GAME_SHORT = {"worldtour": "worldtour", "vpw64": "vpw64", "revenge": "revenge",
              "wm2k": "wm2k", "nomercy": "nomercy"}

JUNK_NAMES = {"", "None", "none", "(( no name OK ))", "ＷＷＦでは使わない"}


def norm_name(s):
    return re.sub(r"[^a-z0-9]", "", s.lower())


def slugify(s):
    s = re.sub(r"[^a-z0-9]+", "_", s.lower()).strip("_")
    return s or "unknown"


def clean_wrestler_name(label, game):
    """'Wrestler Moveset 0001 (The Rock)' -> 'The Rock'.
    '[Moveset] Johnny Ace' -> 'Johnny Ace'. Keeps '?' (inferred names)."""
    m = re.search(r"\((.*)\)\s*$", label)
    if m:
        return m.group(1).strip()
    m = re.search(r"\[Moveset\]\s*(.*)$", label)
    if m:
        return m.group(1).strip()
    m = re.search(r"\(hidden wrestler moveset\s*(.*?)\)\s*$", label)
    if m:
        return m.group(1).strip()
    if "Default CAW Moveset" in label:
        return "Default CAW"
    if "Edit Wrestler Moveset" in label:
        return "Edit Wrestler " + label.split("(")[-1].rstrip(")")
    return label.strip()


# ---------------- category normalization ----------------
# Canonical categories are the VPW2-style names from PR #165's map.
CATMAP = json.load(open(os.path.join(WORK, "pr165-catmap.json")))


def canon_category(raw):
    """Normalize any game's category string to a canonical VPW2-style
    category name. Returns (canonical, row, kind)."""
    if not raw:
        return ("Unknown", "OTHER", "special")
    s = raw
    # strip "[Move Names] " prefix, template markers [$...], "(A)"/"(B)"
    s = re.sub(r"^\[Move Names\]\s*", "", s)
    s = re.sub(r"\s*\[[^\]]*\]", "", s)
    s = s.strip()
    # "(Irish Whip) Front Grapple Weak" -> Irish Whip Grapple
    if s.lower().startswith("(irish whip)"):
        rest = s[len("(irish whip)"):].strip()
        if "special" in rest.lower():
            return ("Special Irish Whip Grapple",) + tuple(CATMAP["Special Irish Whip Grapple"])
        return ("Irish Whip Grapple",) + tuple(CATMAP["Irish Whip Grapple"])
    # reorder "Front Grapple Weak (A)" -> "Front Weak Grapple A"
    m = re.match(r"^(Front|Back|Corner)\s+Grapple\s+(Weak|Strong|Special|Maximum)"
                 r"(?:\s*\((\w)\))?$", s, re.I)
    if m:
        pos, strength, ab = m.group(1), m.group(2), m.group(3)
        if ab:
            cand = f"{pos} {strength} Grapple {ab}"
        else:
            cand = f"{pos} {strength} Grapple"
        if cand in CATMAP:
            return (cand,) + tuple(CATMAP[cand])
        # fall back without the A/B
        cand2 = f"{pos} {strength} Grapple"
        if cand2 in CATMAP:
            return (cand2,) + tuple(CATMAP[cand2])
    # "front weak grapple" (WM2000 0x99, lowercase) -> title case
    titled = " ".join(w.capitalize() for w in s.split())
    # fix "Grapple A/B" ordering for "[Front Weak A Grapple]" style
    m = re.match(r"^(Front|Back)\s+(Weak|Strong|Special)\s+([AB])\s+Grapple$", titled, re.I)
    if m:
        titled = f"{m.group(1)} {m.group(2)} Grapple {m.group(3)}"
    if titled in CATMAP:
        return (titled,) + tuple(CATMAP[titled])
    # keyword fallback
    low = s.lower()
    if "taunt" in low or "stance" in low or "introduction" in low:
        return ("Waiting Stance", "OTHER", "stance")
    if "reversal" in low or "counter" in low:
        return (titled or "Counter", "DEFENCE", "reversal")
    if "double team" in low or "tag" in low:
        return (titled or "Double Team", "TAG", "tag")
    if "diving" in low or "dive" in low or "plancha" in low or "tope" in low \
            or "moonsault" in low or "splash attack" in low:
        return (titled or "Diving Attack", "DIVING", "dive")
    if "springboard" in low:
        return (titled or "Springboard", "SPRINGBOARD", "dive")
    if "corner" in low:
        kind = "strike" if "strik" in low else "grapple"
        return (titled or "Corner", "CORNER", kind)
    if "apron" in low:
        kind = "strike" if "strik" in low else "grapple"
        return (titled or "Apron", "APRON", kind)
    if "submission" in low or "stretch" in low or "hold" in low:
        return (titled or "Submission", "SUBMISSIONS", "submission")
    if "ground" in low or "downed" in low or "face up" in low \
            or "face down" in low or "sitting" in low or "lying" in low:
        kind = "strike" if "strik" in low else "grapple"
        return (titled or "Ground", "GROUND", kind)
    if "irish whip" in low or "whip" in low:
        return ("Irish Whip Grapple", "IRISH_WHIP", "grapple")
    if "rope" in low:
        return (titled or "Rope", "ROPE", "strike")
    if "running" in low:
        kind = "strike" if ("strik" in low or "kick" in low or "chop" in low) else "grapple"
        return (titled or "Running", "STANDING", kind)
    if "strik" in low or "punch" in low or "kick" in low or "chop" in low \
            or "elbow" in low or "slap" in low:
        return (titled or "Striking", "STANDING", "strike")
    if "grapple" in low:
        return (titled or "Grapple", "STANDING", "grapple")
    return (titled or "Unknown", "OTHER", "special")


# ---------------- loaders ----------------
def load_json(name):
    return json.load(open(os.path.join(WORK, name)))


def build_per_wrestler():
    """Returns {game: [wrestler dicts]} with full move lists."""
    manifests = {g: {a["fid"]: a for a in load_json(f"{g}-anims.json")["anims"]}
                 for g in GAMES5}
    twinmaps = {g: load_json(f"{g}-twinmap.json")
                for g in ("worldtour", "vpw64", "revenge")}

    # No Mercy name/damage data
    enr = json.load(open("/home/hatch/workspace/no-mercy-reextract/full-rom/"
                         "extracted/moves/moves-enriched.json"))
    nm_by_dmg = {}
    for e in enr:
        if e.get("damage_index") is not None:
            nm_by_dmg[e["damage_index"]] = e
    nm_damage = json.load(open("/home/hatch/workspace/no-mercy-reextract/full-rom/"
                               "extracted/moves/move-damage.json"))
    nm_dmg_by_idx = {r["damage_index"]: r for r in nm_damage}

    # WM2000 name/category data
    n95 = load_json("wm2k-akitext-95.json")
    n96 = load_json("wm2k-akitext-96.json")
    wm_names = {}
    for e in n95:
        wm_names[e["index"]] = e["text"]
    for e in n96:
        wm_names[1024 + e["index"]] = e["text"]
    c99 = load_json("wm2k-akitext-99.json")
    wm_cats = {e["index"]: e["text"] for e in c99}
    wm_rom = AKIRom("wm2k", os.path.join(WORK, "WWF WrestleMania 2000 (U) (V1.2).z64"))
    wm_dmg_raw = wm_rom.get(0x03AD)

    out = {}
    # ---- bit-packed games ----
    for game in ("wm2k", "nomercy"):
        dec = load_json(f"{game}-decoded.json")
        wrestlers = []
        for w in dec["wrestlers"]:
            name = clean_wrestler_name(w["label"], game)
            slug = slugify(name)
            if name in ("????", "") or name.startswith("?"):
                slug = slugify(w["label"]) or f"unknown_{w['file_id']}"
            moves = []
            for m in w["moves"]:
                if not m["mod_value"]:
                    continue
                if game == "nomercy":
                    e = nm_by_dmg.get(m["damage_index"], {})
                    nm = e.get("name") or ""
                    cat_raw = e.get("menu_label", "")
                    dmg_rec = nm_dmg_by_idx.get(m["damage_index"], {})
                    damage = dmg_rec.get("damage")
                    spirit_gain = dmg_rec.get("spirit_gain")
                    spirit_drain = dmg_rec.get("spirit_drain")
                    name_source = "in-game menu"
                else:
                    nm = wm_names.get(m["damage_index"]) or ""
                    cat_raw = wm_cats.get(m["menu_item"], "")
                    di = m["damage_index"]
                    rec = wm_dmg_raw[di * 32:(di + 1) * 32] if di is not None else b""
                    damage = rec[6] if len(rec) > 6 else None
                    spirit_gain = rec[7] if len(rec) > 7 else None
                    spirit_drain = rec[8] if len(rec) > 8 else None
                    name_source = "in-game AkiText"
                if nm in JUNK_NAMES:
                    nm = ""
                    name_source = "unnamed"
                cat, row, kind = canon_category(cat_raw)
                fid = ("0x" + m["anim_file_id"].lower()) if m["anim_file_id"] else None
                man = manifests[game].get(fid, {}) if fid else {}
                clip_status = "linked" if game == "nomercy" else "gap"
                moves.append({
                    "move_id_num": m["move_id"],
                    "menu_item": m["menu_item"],
                    "slot": m["slot"],
                    "mod_value": m["mod_value"],
                    "flags": m["flags"],
                    "anim_id": m["anim_id"],
                    "anim_file_id": m["anim_file_id"],
                    "frames": man.get("frames"),
                    "bone_sha256": man.get("bone_sha256"),
                    "damage_index": m["damage_index"],
                    "damage": damage,
                    "spirit_gain": spirit_gain,
                    "spirit_drain": spirit_drain,
                    "name": nm,
                    "name_source": name_source,
                    "categories": [cat] if cat != "Unknown" else [],
                    "category_raw": cat_raw,
                    "bannon_2k_row": row,
                    "bannon_2k_kind": kind,
                    "clip_status": clip_status,
                })
            wrestlers.append({
                "wrestler": name,
                "slug": slug,
                "moveset_file_id": w["file_id"],
                "label": w["label"],
                "style": w["style"],
                "moves": moves,
            })
        out[game] = wrestlers

    # ---- early games (plain u16 movesets) ----
    for game in ("worldtour", "vpw64", "revenge"):
        src = load_json(f"{game}-movesets-params.json")
        fma = GAMES[game]["first_move_anim"]
        wrestlers = []
        for ms in src["movesets"]:
            name = clean_wrestler_name(ms["label"], game)
            slug = slugify(name)
            if not name or name == "?":
                slug = f"unknown_{ms['file_id']}"
            raw = bytes.fromhex(ms["hex"])
            u16 = struct.unpack(f">{len(raw) // 2}H", raw)
            moves = []
            for slot, val in enumerate(u16):
                if not val:
                    continue
                fid = f"0x{fma + val:x}"
                man = manifests[game].get(fid, {})
                tw = twinmaps[game].get(fid, {})
                status = tw.get("status")
                nm, name_source, cat_raw, role = "", "unnamed", "", None
                if status in ("named-both", "named-nomercy", "named-wm2k"):
                    pick = tw.get("nm_name") or tw.get("wm_name")
                    nm = pick[0]
                    cat_raw = pick[1] or ""
                    name_source = "twin in-game (No Mercy)" if tw.get("nm_name") \
                        else "twin in-game (WM2000)"
                    if status == "named-both" and tw.get("wm_name") \
                            and tw["wm_name"][0] != tw["nm_name"][0]:
                        name_source += f"; WM2000 twin names it {tw['wm_name'][0]!r}"
                elif status == "named-label":
                    lab = tw.get("nm_label") or tw.get("wm_label")
                    nm = lab["name"]
                    # "Unused Move" is a placeholder, not a name
                    if nm == "Unused Move" or (lab.get("category") or "") == "Unused Master Move":
                        nm = ""
                        name_source = "unnamed (VPWStudio label is 'Unused Move')"
                    else:
                        # keep the qualifier: "Brainbuster (Reversal 1)" is a
                        # different move from "Brainbuster (Reversal 3)"
                        if lab.get("qualifier"):
                            nm = f"{nm} ({lab['qualifier']})"
                        cat_raw = lab.get("category") or ""
                        role = lab.get("role")
                        name_source = "twin community label (VPWStudio FileTableDB)"
                if nm and nm in JUNK_NAMES:
                    nm = ""
                    name_source = "unnamed"
                cat, row, kind = canon_category(cat_raw)
                moves.append({
                    "slot": slot,
                    "anim_offset": val,
                    "anim_id": val,
                    "anim_file_id": fid[2:].upper(),
                    "frames": man.get("frames"),
                    "bone_sha256": man.get("bone_sha256"),
                    "name": nm,
                    "name_source": name_source,
                    "role": role,
                    "categories": [cat] if cat != "Unknown" else [],
                    "category_raw": cat_raw,
                    "bannon_2k_row": row,
                    "bannon_2k_kind": kind,
                    "clip_status": "gap",
                })
            wrestlers.append({
                "wrestler": name,
                "slug": slug,
                "moveset_file_id": ms["file_id"],
                "label": ms["label"],
                "style": "plain-u16",
                "moves": moves,
            })
        out[game] = wrestlers
    return out


if __name__ == "__main__":
    pw = build_per_wrestler()
    for g in GAMES5:
        n_moves = sum(len(w["moves"]) for w in pw[g])
        n_named = sum(1 for w in pw[g] for m in w["moves"] if m["name"])
        print(f"{g}: {len(pw[g])} wrestlers, {n_moves} move instances, "
              f"{n_named} named ({100*n_named/max(n_moves,1):.1f}%)")
    json.dump(pw, open(os.path.join(WORK, "per-wrestler-all.json"), "w"), indent=1)
    print("wrote per-wrestler-all.json")
