#!/usr/bin/env python3
"""Twin-matching: name early-game (World Tour / VPW64 / Revenge) animations
by byte-identical bone streams against No Mercy + WM2000 named animations.

Method (Marty Monero's, exact tier only): two animations are the same move
iff bytes 4+ of the animation file (the bone stream) are byte-identical.
The early games carry no move names in-game; No Mercy and WM2000 do.
A twin inherits the named game's name + category. No similarity matching
here — anything without a byte-identical twin stays unnamed-with-clip
(honest gap, never a guess).

Name maps (built from decoded movesets, so side-variant anims resolve):
- No Mercy: damage_index -> (name, category) from the re-extract lane's
  moves-enriched.json (10,984/10,984 decoded moves join, 100%).
- WM2000: damage_index -> name from AkiText 0x95 (0-1023) + 0x96
  (1024-1701); category from AkiText 0x99[menu_item].
"""
import json
import re
import sys

from aki_extract import AKIRom, GAMES, parse_filetable_db
from bitpack_decode import load_lookup

DB_DIR = ("/home/hatch/workspace/koc2-vpw2-moveside/sources/aki/github/"
          "VPWStudio/VPWStudio/VPWStudio/FileTableDB")

LABEL_RE = re.compile(r"^\[(.+?)\]\s+(.+?)(?:\s+P([12]))?(?:\s+\((.+)\))?$")


def build_label_names(game, dbfile):
    """Tier-2 names from VPWStudio FileTableDB animation labels:
    '[Category] Move Name P1/P2 (qualifier)'. Community labels, NOT
    in-game text — provenance is recorded on every use."""
    db = parse_filetable_db(f"{DB_DIR}/{dbfile}")
    out = {}
    for fid, (t, label) in db.items():
        if t != "AkiAnimation" or not label:
            continue
        m = LABEL_RE.match(label)
        if m:
            out[f"0x{fid:x}"] = {"name": m.group(2), "category": m.group(1),
                                 "role": ("P" + m.group(3)) if m.group(3) else None,
                                 "qualifier": m.group(4), "label": label}
        else:
            out[f"0x{fid:x}"] = {"name": label, "category": None,
                                 "role": None, "qualifier": None, "label": label}
    return out


def load_manifest(path):
    d = json.load(open(path))
    return {a["fid"]: a for a in d["anims"]}


def build_nm_anim_names():
    """Full No Mercy anim->name map: (a) menu files directly (anim_file_id
    -> name, 1,666 anims) + (b) mod-value inversion: every mod_value v
    gives (anim_id, damage_index) via files 0x01F0/0x01F1; damage_index
    -> name via moves-enriched. (b) catches side-variant anims the menus
    list only in base form."""
    enr = json.load(open("/home/hatch/workspace/no-mercy-reextract/full-rom/"
                         "extracted/moves/moves-enriched.json"))
    by_dmg = {}
    anim_names = {}
    for e in enr:
        if e.get("damage_index") is not None and e.get("name"):
            by_dmg[e["damage_index"]] = (e["name"], e["menu_label"])
        if e.get("anim_file_id") and e.get("name"):
            anim_names[e["anim_file_id"]] = (e["name"], e["menu_label"])
    rom = AKIRom("nomercy", "/home/hatch/workspace/no-mercy-rom/WWF No Mercy (USA) (Rev-A).z64")
    anim_vals, prop_vals, _, _ = load_lookup(rom)
    fma = GAMES["nomercy"]["first_move_anim"]
    conflicts = 0
    for v in range(0, len(anim_vals), 10):
        dmg = prop_vals[v] if v < len(prop_vals) else None
        anim = anim_vals[v] if v < len(anim_vals) else None
        if dmg is None or anim is None or dmg not in by_dmg:
            continue
        fid = f"0x{fma + anim:x}"
        nm = by_dmg[dmg]
        if fid in anim_names and anim_names[fid][0] != nm[0]:
            conflicts += 1
        else:
            anim_names.setdefault(fid, nm)
    print(f"  NM inversion conflicts (same anim, 2 names): {conflicts}")
    return anim_names, by_dmg


def build_wm_anim_names():
    """Full WM2000 anim->name map: AkiText names by damage_index + the same
    mod-value inversion via files 0x03AE/0x03AF."""
    n95 = json.load(open("wm2k-akitext-95.json"))
    n96 = json.load(open("wm2k-akitext-96.json"))
    c99 = json.load(open("wm2k-akitext-99.json"))
    names = {}
    for e in n95:
        names[e["index"]] = e["text"]
    for e in n96:
        names[1024 + e["index"]] = e["text"]
    cats = {e["index"]: e["text"] for e in c99}
    rom = AKIRom("wm2k", "WWF WrestleMania 2000 (U) (V1.2).z64")
    anim_vals, prop_vals, _, _ = load_lookup(rom)
    fma = GAMES["wm2k"]["first_move_anim"]
    anim_names = {}
    conflicts = 0
    for v in range(0, len(anim_vals), 10):
        dmg = prop_vals[v] if v < len(prop_vals) else None
        anim = anim_vals[v] if v < len(anim_vals) else None
        if dmg is None or anim is None:
            continue
        nm = names.get(dmg)
        if not nm:
            continue
        fid = f"0x{fma + anim:x}"
        if fid in anim_names and anim_names[fid][0] != nm:
            conflicts += 1
        else:
            anim_names.setdefault(fid, (nm, ""))
    # categories from decoded movesets (menu_item -> 0x99 label)
    dec = json.load(open("wm2k-decoded.json"))
    for w in dec["wrestlers"]:
        for m in w["moves"]:
            if m["mod_value"] and m["anim_file_id"]:
                fid = "0x" + m["anim_file_id"].lower()
                if fid in anim_names:
                    cat = cats.get(m["menu_item"], "")
                    anim_names[fid] = (anim_names[fid][0], cat or anim_names[fid][1])
    print(f"  WM inversion conflicts (same anim, 2 names): {conflicts}")
    return anim_names, names, cats


def moveset_played_anims(game):
    """Distinct anim file ids referenced by the game's movesets."""
    fma = GAMES[game]["first_move_anim"]
    src = json.load(open(f"{game}-movesets-params.json"))
    import struct
    played = {}
    for ms in src["movesets"]:
        raw = bytes.fromhex(ms["hex"])
        u16 = struct.unpack(f">{len(raw) // 2}H", raw)
        for slot, val in enumerate(u16):
            if val:
                fid = f"0x{fma + val:x}"
                played.setdefault(fid, []).append((ms["label"], slot))
    return played


def main():
    nm_names, _ = build_nm_anim_names()
    wm_names, _, _ = build_wm_anim_names()
    nm_labels = build_label_names("nomercy", "NoMercy.txt")
    wm_labels = build_label_names("wm2k", "WM2K.txt")
    print(f"No Mercy anim->name map: {len(nm_names)} anims (in-game)")
    print(f"WM2000 anim->name map: {len(wm_names)} anims (in-game)")
    print(f"No Mercy FileTableDB labels: {len(nm_labels)} anims")
    print(f"WM2000 FileTableDB labels: {len(wm_labels)} anims")

    nm_man = load_manifest("nomercy-anims.json")
    wm_man = load_manifest("wm2k-anims.json")
    # bone hash -> (game, fid)
    hash_to_nm = {a["bone_sha256"]: fid for fid, a in nm_man.items()}
    hash_to_wm = {a["bone_sha256"]: fid for fid, a in wm_man.items()}
    print(f"No Mercy manifest: {len(nm_man)} anims, {len(hash_to_nm)} distinct hashes")
    print(f"WM2000 manifest: {len(wm_man)} anims, {len(hash_to_wm)} distinct hashes")

    out = {}
    for game in ("worldtour", "vpw64", "revenge"):
        man = load_manifest(f"{game}-anims.json")
        played = moveset_played_anims(game)
        print(f"\n{game}: {len(man)} anims in ROM, {len(played)} distinct moveset-played")
        twin_nm = twin_wm = twin_both = twin_label = unnamed = 0
        results = {}
        for fid, users in played.items():
            a = man.get(fid)
            if not a:
                unnamed += 1
                results[fid] = {"status": "no-anim-file", "users": len(users)}
                continue
            h = a["bone_sha256"]
            nm_fid = hash_to_nm.get(h)
            wm_fid = hash_to_wm.get(h)
            nm_name = nm_names.get(nm_fid) if nm_fid else None
            wm_name = wm_names.get(wm_fid) if wm_fid else None
            nm_label = nm_labels.get(nm_fid) if nm_fid else None
            wm_label = wm_labels.get(wm_fid) if wm_fid else None
            if nm_name and wm_name:
                twin_both += 1
                results[fid] = {"status": "named-both", "nm": nm_fid,
                                "nm_name": nm_name, "wm": wm_fid,
                                "wm_name": wm_name, "frames": a["frames"],
                                "users": len(users)}
            elif nm_name:
                twin_nm += 1
                results[fid] = {"status": "named-nomercy", "nm": nm_fid,
                                "nm_name": nm_name, "frames": a["frames"],
                                "users": len(users)}
            elif wm_name:
                twin_wm += 1
                results[fid] = {"status": "named-wm2k", "wm": wm_fid,
                                "wm_name": wm_name, "frames": a["frames"],
                                "users": len(users)}
            elif nm_label or wm_label:
                # tier 2: community label on the twin (not in-game text)
                twin_label += 1
                results[fid] = {"status": "named-label",
                                "nm": nm_fid, "nm_label": nm_label,
                                "wm": wm_fid, "wm_label": wm_label,
                                "frames": a["frames"], "users": len(users)}
            else:
                unnamed += 1
                results[fid] = {"status": "unnamed",
                                "nm_twin": nm_fid, "wm_twin": wm_fid,
                                "frames": a["frames"], "users": len(users)}
        named = twin_nm + twin_wm + twin_both
        print(f"  named via in-game twins: {named} ({100*named/len(played):.1f}%) "
              f"[NM-only {twin_nm}, WM-only {twin_wm}, both {twin_both}]")
        print(f"  named via community label on twin: {twin_label} "
              f"({100*twin_label/len(played):.1f}%)")
        print(f"  unnamed (no named twin): {unnamed} ({100*unnamed/len(played):.1f}%)")
        out[game] = results
        json.dump(results, open(f"{game}-twinmap.json", "w"), indent=1)
    json.dump({"nm_anim_names": nm_names, "wm_anim_names": wm_names},
              open("named-anim-maps.json", "w"), indent=1)
    print("\nwrote twin maps + named-anim-maps.json")


if __name__ == "__main__":
    main()
