#!/usr/bin/env python3
"""Phase 2: pool the per-wrestler moves into the PR #165-shaped library.

Reads per-wrestler-all.json (phase 1). Writes under output/aki-n64-five/:
  move_library.json, source_clip_map.json, move_clip_map_additions.json,
  crossref.json, <game>/<slug>.json, README.md, gaps.md

Identity: a distinct move is (game, normalized name, anim file) for named
moves, (game, anim file) for unnamed ones. Same name + different anim in
one game = different moves (numbered). Same name across games (or vs the
PR #165 / Bannon universes) = prefixed with the game ("No Mercy Elbow").
Recount of display-name collisions must be 0.
"""
import json
import os
import re
from collections import Counter, defaultdict

WORK = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WORK, "output", "aki-n64-five")

GAMES5 = ["worldtour", "vpw64", "revenge", "wm2k", "nomercy"]
GAME_TAG = {"worldtour": "World Tour", "vpw64": "VPW64", "revenge": "Revenge",
            "wm2k": "WM2000", "nomercy": "No Mercy"}

NM_CLIP_DIR = "teardown/wwf-no-mercy/animations/clips"


def norm_name(s):
    return re.sub(r"[^a-z0-9]", "", s.lower())


def slugify(s):
    s = re.sub(r"[^a-z0-9]+", "_", s.lower()).strip("_")
    return s or "unknown"


def main():
    pw = json.load(open(os.path.join(WORK, "per-wrestler-all.json")))
    universe = json.load(open(os.path.join(WORK, "collision-universe.json")))
    ext_names = set()
    for k in ("pr165", "clip_map", "bannon_lib"):
        ext_names.update(norm_name(n) for n in universe[k])

    # ---- pool distinct moves per game ----
    # key: (game, norm_name, anim_file_id) named; (game, "", anim) unnamed
    pooled = {}  # key -> entry accumulator
    instances_total = 0
    for game in GAMES5:
        for w in pw[game]:
            for m in w["moves"]:
                instances_total += 1
                nm = m["name"]
                key = (game, norm_name(nm) if nm else "", m["anim_file_id"])
                e = pooled.get(key)
                if e is None:
                    e = {
                        "game": game, "name": nm, "anim_file_id": m["anim_file_id"],
                        "anim_id": m.get("anim_id"), "frames": m.get("frames"),
                        "bone_sha256": m.get("bone_sha256"),
                        "name_source": m["name_source"],
                        "categories": set(m["categories"]),
                        "rows": Counter(), "kinds": Counter(),
                        "wrestlers": set(), "instances": 0,
                        "damage": set(), "damage_index": set(),
                        "roles": set(), "clip_status": m["clip_status"],
                        "variants": set(),
                    }
                    pooled[key] = e
                e["instances"] += 1
                e["wrestlers"].add(w["wrestler"])
                e["categories"].update(m["categories"])
                e["rows"][m["bannon_2k_row"]] += 1
                e["kinds"][m["bannon_2k_kind"]] += 1
                if m.get("damage") is not None:
                    e["damage"].add(m["damage"])
                if m.get("damage_index") is not None:
                    e["damage_index"].add(m["damage_index"])
                if m.get("role"):
                    e["roles"].add(m["role"])
                if nm and nm != e["name"]:
                    e["variants"].add(nm)

    print(f"pooled distinct moves: {len(pooled)} from {instances_total} instances")

    # ---- merge P1/P2 pairs into single moves ----
    # A move has two halves: the attacker's clip (P1) and the receiver's
    # clip (P2). The early-game movesets hold both in different slots, and
    # the twin labels mark the role. Same (game, name) + same frame count
    # + one P1-side + one P2-side entry = ONE move with clip + recv.
    # In-game-tier entries have no role and are P1-side by construction
    # (the mod-value inversion only produces attacker anims).
    by_name = defaultdict(list)
    for key in pooled:
        if key[1]:  # named only
            by_name[(key[0], key[1])].append(key)
    merged_recv = {}  # p1 key -> p2 entry (absorbed)
    absorbed = set()
    pairs_merged = 0
    for (game, nn), keys in by_name.items():
        if len(keys) < 2:
            continue
        p1side = [k for k in keys if "P2" not in pooled[k]["roles"]]
        p2side = [k for k in keys if pooled[k]["roles"] == {"P2"}]
        if not p1side or not p2side:
            continue
        # pair by frame count, in file-id order
        p1_by_frames = defaultdict(list)
        for k in sorted(p1side, key=lambda k: k[2]):
            p1_by_frames[pooled[k]["frames"]].append(k)
        for k2 in sorted(p2side, key=lambda k: k[2]):
            fr = pooled[k2]["frames"]
            cands = p1_by_frames.get(fr, [])
            if not cands:
                continue
            k1 = cands.pop(0)
            merged_recv[k1] = pooled[k2]
            absorbed.add(k2)
            pairs_merged += 1
    for k1, e2 in merged_recv.items():
        e1 = pooled[k1]
        e1["recv_anim"] = e2["anim_file_id"]
        e1["recv_frames"] = e2["frames"]
        e1["recv_sha256"] = e2["bone_sha256"]
        e1["wrestlers"] |= e2["wrestlers"]
        e1["instances"] += e2["instances"]
        e1["categories"] |= e2["categories"]
        e1["roles"] |= e2["roles"]
        for r, c in e2["rows"].items():
            e1["rows"][r] += c
        for k, c in e2["kinds"].items():
            e1["kinds"][k] += c
    pooled = {k: v for k, v in pooled.items() if k not in absorbed}
    print(f"P1/P2 pairs merged: {pairs_merged}; distinct moves now: {len(pooled)}")

    # ---- naming: prefix on collision ----
    # normalized name -> set of games it appears in (named moves only)
    name_games = defaultdict(set)
    for (game, nn, anim) in pooled:
        if nn:
            name_games[nn].add(game)
    # display name assignment
    display = {}  # key -> display_name
    prefixed = numbered = 0
    for key, e in pooled.items():
        game, nn, anim = key
        if not e["name"]:
            display[key] = f"{GAME_TAG[game]} Unnamed Move 0x{anim}"
            continue
        multi_game = len(name_games[nn]) > 1
        ext_collision = nn in ext_names
        if multi_game or ext_collision:
            display[key] = f"{GAME_TAG[game]} {e['name']}"
            prefixed += 1
        else:
            display[key] = e["name"]
    # number within-game same-display-name collisions (same name, diff anim)
    by_display = defaultdict(list)
    for key, d in display.items():
        by_display[d].append(key)
    for d, keys in by_display.items():
        if len(keys) > 1:
            # sort by anim file for stable numbering; first keeps the name
            keys.sort(key=lambda k: k[2])
            for i, key in enumerate(keys[1:], start=2):
                display[key] = f"{d} {i}"
                numbered += 1
    # recount
    final = Counter(display.values())
    collisions = {d: c for d, c in final.items() if c > 1}
    print(f"prefixed: {prefixed}, numbered: {numbered}, "
          f"display collisions after: {len(collisions)}")
    assert not collisions, f"collisions remain: {list(collisions)[:5]}"

    # ---- shared_with via byte-identical anims + same name ----
    # anim hash -> keys using it (across games)
    hash_keys = defaultdict(set)
    for key, e in pooled.items():
        if e["bone_sha256"]:
            hash_keys[e["bone_sha256"]].add(key)
    shared = {}  # key -> (shared_with display, kind)
    for key, e in pooled.items():
        game, nn, anim = key
        partners = set()
        if e["bone_sha256"]:
            for k2 in hash_keys[e["bone_sha256"]]:
                if k2[0] != game:
                    partners.add(k2)
        if not partners:
            continue
        # exact: same normalized name; family: different name, same anim
        exact = [k2 for k2 in partners if k2[1] == nn and nn]
        if exact:
            other = sorted(exact, key=lambda k: display[k])[0]
            shared[key] = (display[other], "exact")
        else:
            other = sorted(partners, key=lambda k: display[k])[0]
            shared[key] = (display[other], "family")

    # ---- build library entries ----
    moves = []
    clip_linked = clip_gap = 0
    for key, e in sorted(pooled.items(), key=lambda kv: display[kv[0]].lower()):
        game, nn, anim = key
        dname = display[key]
        row = e["rows"].most_common(1)[0][0] if e["rows"] else "OTHER"
        kind = e["kinds"].most_common(1)[0][0] if e["kinds"] else "special"
        if e["clip_status"] == "linked":
            clip_linked += 1
            clip = f"NOMERCY_ANIM_{anim}"
            clip_file = f"{NM_CLIP_DIR}/anim_{anim}.npy"
            clip_gap_obj = None
        else:
            clip_gap += 1
            clip = None
            clip_file = None
            clip_gap_obj = {
                "reason": (f"{GAME_TAG[game]} has no NPY animation bank yet "
                           f"— the clip data exists in the ROM (anim file "
                           f"0x{anim}, {e['frames']} frames) but has not "
                           f"been decoded to the western-heart NPY format."),
                "route": ("Run the AKI animation reader (same 4 B header + "
                          "98 B frames format as No Mercy; see "
                          "no-mercy-reextract/full-rom/tools/anim_extract.py) "
                          f"over the {GAME_TAG[game]} ROM's animation files "
                          "and bank the NPYs under "
                          f"teardown/<game>/animations/clips/."),
            }
        sh = shared.get(key, (None, None))
        moves.append({
            "move_id": f"{game}:{slugify(e['name']) + '_' + anim.lower() if e['name'] else 'unnamed_' + anim.lower()}",
            "display_name": dname,
            "name": e["name"],
            "name_variants": sorted(e["variants"]),
            "name_source": e["name_source"],
            "unnamed": not bool(e["name"]),
            "source_game": game,
            "categories": sorted(e["categories"]),
            "bannon_2k_row": row,
            "bannon_2k_kind": kind,
            "wrestlers": sorted(e["wrestlers"]),
            "wrestler_count": len(e["wrestlers"]),
            "instances": e["instances"],
            "shared_with": sh[0],
            "shared_kind": sh[1],
            "finisher_of": [],
            "signature_of": [],
            "special_grapple_of": [],
            "clip_status": e["clip_status"],
            "clip": clip,
            "clip_file": clip_file,
            "clip_alternates": [],
            "recv": (f"NOMERCY_ANIM_{e['recv_anim']}" if e.get("recv_anim") and game == "nomercy" else None),
            "recv_file": (f"{NM_CLIP_DIR}/anim_{e['recv_anim']}.npy" if e.get("recv_anim") and game == "nomercy" else None),
            "recv_anim_file_id": e.get("recv_anim"),
            "recv_frames": e.get("recv_frames"),
            "anim_file_id": anim,
            "anim_id": e["anim_id"],
            "frames": e["frames"],
            "bone_sha256": e["bone_sha256"],
            "roles": sorted(e["roles"]),
            "damage": sorted(e["damage"]),
            "damage_index": sorted(e["damage_index"]),
            "bannon_clip": None,
            "clip_gap": clip_gap_obj,
        })

    counts = {
        "wrestlers": sum(len(pw[g]) for g in GAMES5),
        "wrestlers_by_game": {g: len(pw[g]) for g in GAMES5},
        "move_instances_total": instances_total,
        "move_instances_by_game": {g: sum(len(w["moves"]) for w in pw[g]) for g in GAMES5},
        "distinct_moves_total": len(moves),
        "distinct_moves_by_game": {g: sum(1 for m in moves if m["source_game"] == g) for g in GAMES5},
        "distinct_named": sum(1 for m in moves if m["name"]),
        "distinct_unnamed": sum(1 for m in moves if not m["name"]),
        "display_names_prefixed": prefixed,
        "display_names_numbered": numbered,
        "display_name_collisions": 0,
        "clip_linked": clip_linked,
        "clip_gap": clip_gap,
        "shared_exact_pairs": sum(1 for m in moves if m["shared_kind"] == "exact"),
        "shared_family_pairs": sum(1 for m in moves if m["shared_kind"] == "family"),
        "bannon_clip_playable_now": 0,
    }
    lib = {
        "_note": ("AKI N64 five — World Tour, VPW64, Revenge, WrestleMania 2000, "
                  "No Mercy — movesets extracted from the ROMs with the same "
                  "format VPW2 uses. No Mercy + WM2000 names are in-game; "
                  "early-game names come from byte-identical twins in No Mercy "
                  "/ WM2000 (in-game names first, VPWStudio community labels "
                  "second). Unnamed moves keep their ROM anim file + frames; "
                  "nothing is guessed."),
        "generated": "2026-11-20",
        "source": ("Tier 0b extraction (bannon-tier0-moves/aki-n64-five/): "
                   "aki_extract.py + bitpack_decode.py + akitext_decode.py + "
                   "twin_match.py. ROM hashes in README.md."),
        "naming": ("Mars's prefix form governs this batch ('No Mercy Elbow' / "
                   "'Revenge Elbow'). Numbered ('No Mercy Elbow 2') only when "
                   "the prefixed form still collides."),
        "counts": counts,
        "moves": moves,
    }
    os.makedirs(OUT, exist_ok=True)
    json.dump(lib, open(os.path.join(OUT, "move_library.json"), "w"), indent=1)
    print(f"move_library.json: {len(moves)} moves, "
          f"{counts['distinct_named']} named, {counts['distinct_unnamed']} unnamed")
    print(f"clip_linked: {clip_linked}, clip_gap: {clip_gap}")
    json.dump({"pooled_keys": [list(k) for k in pooled],
               "display": {f"{k[0]}|{k[1]}|{k[2]}": v for k, v in display.items()}},
              open(os.path.join(WORK, "pooling.json"), "w"), indent=1)
    return lib, pw, pooled, display


if __name__ == "__main__":
    main()
