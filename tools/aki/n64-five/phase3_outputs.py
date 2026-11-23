#!/usr/bin/env python3
"""Phase 3: source_clip_map, move_clip_map_additions, crossref,
per-wrestler files, README.md, gaps.md."""
import json
import os
import re
from collections import Counter

WORK = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WORK, "output", "aki-n64-five")

GAMES5 = ["worldtour", "vpw64", "revenge", "wm2k", "nomercy"]
GAME_TAG = {"worldtour": "World Tour", "vpw64": "VPW64", "revenge": "Revenge",
            "wm2k": "WM2000", "nomercy": "No Mercy"}
ROM_SHA = {
    "worldtour": ("WCW vs. nWo - World Tour (USA) (Rev-A).z64",
                  "3711c8838b18374d1c7be0192ad824082d33978f00b886d145bc55a782325d4d"),
    "vpw64": ("Virtual Pro Wrestling 64 (Japan).z64",
              "8b7191ae5489fc71c7a18c05a0afba035a88d8f22a2b047253dd9c524fb88921"),
    "revenge": ("WCW-nWo Revenge (Unlocked).z64",
                "fd9996c73d07229d1ebbd56e00e4bceeacb10b1cece8226fe7ae55b6c0bbf1fb"),
    "wm2k": ("WWF WrestleMania 2000 (U) (V1.2).z64",
             "4dc9e53624bef813ecff12729dfa94129f4804917249bb300614dd31358676bc"),
    "nomercy": ("WWF No Mercy (USA) (Rev-A).z64",
                "fc561fce443010b114cc8ea41226772b7b2a2d33055be163fad91ac9c3b096cb"),
}


def norm_name(s):
    return re.sub(r"[^a-z0-9]", "", s.lower())


def main():
    lib = json.load(open(os.path.join(OUT, "move_library.json")))
    pw = json.load(open(os.path.join(WORK, "per-wrestler-all.json")))

    # ---- source_clip_map ----
    smap = {}
    for m in lib["moves"]:
        if m["clip_status"] == "linked":
            smap[m["display_name"]] = {
                "clip": m["clip"],
                "clip_file": m["clip_file"],
                "anim_id": m["anim_id"],
                "file_id": m["anim_file_id"],
                "frames": m["frames"],
                "recv": m.get("recv"),
                "recv_file": m.get("recv_file"),
                "source_game": m["source_game"],
                "note": ("SOURCE clip (western-heart No Mercy NPY bank) — not "
                         "a Bannon runtime clip. Convert via the AKI retarget "
                         "pipeline (tools/aki/aki_to_bannon.py) to play in-engine."),
            }
        else:
            smap[m["display_name"]] = {
                "clip": None,
                "anim_file_id": m["anim_file_id"],
                "anim_id": m["anim_id"],
                "frames": m["frames"],
                "recv_anim_file_id": m.get("recv_anim_file_id"),
                "recv_frames": m.get("recv_frames"),
                "bone_sha256": m["bone_sha256"],
                "source_game": m["source_game"],
                "clip_gap": m["clip_gap"]["reason"] if m.get("clip_gap") else None,
            }
    json.dump({
        "_note": ("SOURCE-game clip map (NOT the runtime move_clip_map). "
                  "No Mercy clips are western-heart NPY files; the other four "
                  "games' clips are gaps with the route recorded (ROM anim "
                  "file + frames + hash are all here). Runtime-playable "
                  "additions live in move_clip_map_additions.json."),
        "generated": "2026-11-20",
        "count": len(smap),
        "map": smap,
    }, open(os.path.join(OUT, "source_clip_map.json"), "w"), indent=1)
    print(f"source_clip_map.json: {len(smap)} entries")

    # ---- move_clip_map_additions (playable now) ----
    # Bannon banks 7 exact AKI clips, ALL from the No Mercy NPY bank
    # (their _aki.file_id fields prove it). A batch move plays NOW iff its
    # animation is byte-identical to one of those 7 No Mercy anims — by
    # anim file (No Mercy moves) or by bone-stream hash (other games'
    # twins). Name matching alone is NOT enough: Revenge has 12 different
    # anims all labeled "Frog Splash", and only a byte-identical twin of
    # the banked 0x40DF clip plays.
    BANKED_NM_ANIMS = {  # No Mercy anim file -> (clip id, engine)
        "40DF": ("AKI_FROG_SPLASH_P1", "SWANTON"),
        "3BBA": ("AKI_SPEAR_P1", "STRIKE_RUN"),
        "3A67": ("AKI_SPINEBUSTER_P1", "SPINEBUSTER"),
        "4078": ("AKI_ANKLE_LOCK_P1", "SUBMISSION"),
        "40AE": ("AKI_SENTON_SPLASH_P1", "STRIKE_RUN"),
        "38AA": ("AKI_GERMAN_SUPLEX_PIN_P1", "GERMAN_PIN"),
        "3995": ("AKI_ROLLING_GERMANS_REPEAT", "ROLLING_GERMANS"),
    }
    bannon_map = json.load(open(
        "/home/hatch/workspace/bannon-allmoves/bannon/assets/moves/move_clip_map.json"))["map"]
    nm_man = {a["fid"]: a for a in
              json.load(open(os.path.join(WORK, "nomercy-anims.json")))["anims"]}
    banked_hashes = {}
    for fid, (clip, engine) in BANKED_NM_ANIMS.items():
        h = nm_man.get(f"0x{fid.lower()}", {}).get("bone_sha256")
        if h:
            banked_hashes[h] = (clip, engine, fid)
    additions = {}
    for m in lib["moves"]:
        hit = None
        if m["source_game"] == "nomercy" and m["anim_file_id"] in BANKED_NM_ANIMS:
            clip, engine = BANKED_NM_ANIMS[m["anim_file_id"]]
            hit = (clip, engine, m["anim_file_id"], "same No Mercy anim file")
        elif m.get("bone_sha256") in banked_hashes:
            clip, engine, fid = banked_hashes[m["bone_sha256"]]
            hit = (clip, engine, fid, "byte-identical twin of the banked No Mercy anim")
        if hit and m["display_name"] not in bannon_map:
            clip, engine, fid, why = hit
            additions[m["display_name"]] = {
                "clip": clip,
                "engine": engine,
                "score": 99,
                "exact": True,
                "note": (f"AKI N64 five batch: {why} 0x{fid} "
                         f"(banked as {clip} in Bannon)."),
            }
    json.dump({
        "_note": ("Entries to merge into assets/moves/move_clip_map.json — new "
                  "display names whose same-named exact AKI clip is already "
                  "banked in Bannon, so these play NOW. Keys are display names "
                  "from this batch that do not already exist in move_clip_map.json."),
        "generated": "2026-11-20",
        "count": len(additions),
        "map": additions,
    }, open(os.path.join(OUT, "move_clip_map_additions.json"), "w"), indent=1)
    print(f"move_clip_map_additions.json: {len(additions)} playable now")
    # update the library counts + bannon_clip fields (clear any stale
    # bannon_clip from an earlier run first)
    for m in lib["moves"]:
        m["bannon_clip"] = None
        if m["display_name"] in additions:
            m["bannon_clip"] = additions[m["display_name"]]["clip"]
    lib["counts"]["bannon_clip_playable_now"] = len(additions)
    lib["counts"]["move_clip_map_additions"] = len(additions)
    json.dump(lib, open(os.path.join(OUT, "move_library.json"), "w"), indent=1)

    # ---- per-wrestler files (deduped by (name, anim), slots listed) ----
    display_by_key = {}
    for m in lib["moves"]:
        # rebuild the pooled key: (game, norm name, anim)
        key = (m["source_game"], norm_name(m["name"]) if m["name"] else "",
               m["anim_file_id"])
        display_by_key[key] = m["display_name"]
    crossref_wrestlers = []
    total_files = 0
    for game in GAMES5:
        gdir = os.path.join(OUT, game)
        os.makedirs(gdir, exist_ok=True)
        seen_slugs = Counter()
        for w in pw[game]:
            # dedup moves by (name, anim)
            ded = {}
            for m in w["moves"]:
                key = (m["name"], m["anim_file_id"])
                slot = m.get("slot", m.get("move_id_num"))
                if key not in ded:
                    lib_key = (game, norm_name(m["name"]) if m["name"] else "",
                               m["anim_file_id"])
                    ded[key] = {
                        "display_name": display_by_key.get(lib_key),
                        "name": m["name"],
                        "name_source": m["name_source"],
                        "categories": m["categories"],
                        "bannon_2k_row": m["bannon_2k_row"],
                        "bannon_2k_kind": m["bannon_2k_kind"],
                        "anim_file_id": m["anim_file_id"],
                        "anim_id": m.get("anim_id"),
                        "frames": m.get("frames"),
                        "slots": [],
                        "clip_status": m["clip_status"],
                    }
                    if m.get("damage") is not None:
                        ded[key]["damage"] = m["damage"]
                    if m.get("damage_index") is not None:
                        ded[key]["damage_index"] = m["damage_index"]
                    if m.get("menu_item") is not None:
                        ded[key]["menu_item"] = m["menu_item"]
                    if m.get("role"):
                        ded[key]["role"] = m["role"]
                if slot is not None and slot not in ded[key]["slots"]:
                    ded[key]["slots"].append(slot)
            moves = sorted(ded.values(), key=lambda x: (x["display_name"] or "").lower())
            slug = w["slug"]
            seen_slugs[slug] += 1
            if seen_slugs[slug] > 1:
                slug = f"{slug}_{seen_slugs[slug]}"
            doc = {
                "wrestler": w["wrestler"],
                "slug": slug,
                "source_game": game,
                "moveset_file_id": w["moveset_file_id"],
                "label": w["label"],
                "style": w["style"],
                "source": f"{GAME_TAG[game]} ROM moveset file {w['moveset_file_id']}",
                "counts": {
                    "moves_distinct": len(moves),
                    "moves_slots": len(w["moves"]),
                    "moves_named": sum(1 for x in moves if x["name"]),
                    "moves_unnamed": sum(1 for x in moves if not x["name"]),
                },
                "moves": moves,
            }
            json.dump(doc, open(os.path.join(gdir, f"{slug}.json"), "w"), indent=1)
            total_files += 1
            crossref_wrestlers.append({
                "wrestler": w["wrestler"], "slug": slug, "source_game": game,
                "moveset_file_id": w["moveset_file_id"],
                "moves_distinct": len(moves), "moves_slots": len(w["moves"]),
            })
    print(f"per-wrestler files: {total_files}")

    json.dump({
        "_note": "Per-wrestler index for the AKI N64 five batch.",
        "generated": "2026-11-20",
        "wrestlers": crossref_wrestlers,
    }, open(os.path.join(OUT, "crossref.json"), "w"), indent=1)
    print(f"crossref.json: {len(crossref_wrestlers)} wrestlers")
    return lib


if __name__ == "__main__":
    main()
