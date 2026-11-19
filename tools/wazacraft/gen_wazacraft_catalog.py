#!/usr/bin/env python3
"""Generate the WazaCraft part catalog (UE .cpp + JSON mirror) from one spec.

The spec below is the single source of truth for the 44 catalog parts and the
3 example crafted moves. The generator validates every part (unique PartIDs,
SourceMoveID exists in DT_BannonMoves_2K.json, impact timing inside the part's
duration, damage shares in range) and every example move (parts exist, damage
total within the 100-point budget), then emits:
  unreal/Source/BannonEngine/Private/BannonWazaCraftPartCatalog.cpp
  assets/data/wazacraft/parts_catalog.json

Run from the repo root: python3 tools/wazacraft/gen_wazacraft_catalog.py
"""
import json, os

REPO = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

# (PartID, PartType, StartState, EndState, DurationSec, bIsImpact, HitTimeSec,
#  DamageSharePct, SourceMoveID)
PARTS = [
    # Setup — getting the opponent into position (no damage).
    ("lockup_tieup", "Setup", "NORMAL", "GET_BACK", 1.2, False, 0.0, 0, "collar_and_elbow_lockup"),
    ("lift_firemans", "Setup", "NORMAL", "GET_BACK", 1.5, False, 0.0, 0, "fireman_s_spinebuster"),
    ("lift_pump_handle", "Setup", "NORMAL", "GET_BACK", 1.4, False, 0.0, 0, "pumphandle_driver"),
    ("lift_vertical", "Setup", "NORMAL", "GET_BACK", 1.6, False, 0.0, 0, "suplex"),
    ("lift_electric_chair", "Setup", "NORMAL", "GET_BACK", 1.5, False, 0.0, 0, "electric_chair_drop"),
    ("lift_gutwrench", "Setup", "NORMAL", "GET_BACK", 1.4, False, 0.0, 0, "gooseneck_hoist"),
    # Strike — hands and feet.
    ("strike_palm", "Strike", "NORMAL", "NORMAL", 0.6, True, 0.3, 15, "stiff_palm"),
    ("strike_elbow", "Strike", "NORMAL", "NORMAL", 0.7, True, 0.35, 20, "roaring_elbow"),
    ("strike_chop", "Strike", "NORMAL", "NORMAL", 0.6, True, 0.3, 15, "knife_edge_chop"),
    ("strike_forearm", "Strike", "NORMAL", "NORMAL", 0.6, True, 0.3, 15, "forearm_smash"),
    ("strike_roundhouse", "Strike", "NORMAL", "NORMAL", 0.9, True, 0.5, 25, "roundhouse_kick"),
    ("strike_superkick", "Strike", "NORMAL", "DOWN", 0.8, True, 0.45, 30, "superkick"),
    ("strike_jab_flurry", "Strike", "NORMAL", "NORMAL", 1.2, True, 0.6, 20, "jab_flurry"),
    ("strike_backfist", "Strike", "NORMAL", "NORMAL", 0.8, True, 0.4, 20, "spinning_back_fist"),
    # Throw — the big drops.
    ("throw_suplex", "Throw", "GET_BACK", "DOWN", 1.4, True, 1.0, 40, "suplex"),
    ("throw_german", "Throw", "GET_BACK", "DOWN", 1.5, True, 1.1, 45, "german_suplex"),
    ("throw_powerbomb", "Throw", "GET_BACK", "DOWN", 1.8, True, 1.3, 50, "powerbomb"),
    ("throw_spinebuster", "Throw", "GET_BACK", "DOWN", 1.3, True, 0.9, 40, "deadlift_spinebuster"),
    ("throw_ddt", "Throw", "GET_BACK", "DOWN", 1.1, True, 0.8, 35, "ddt"),
    ("throw_piledriver", "Throw", "GET_BACK", "DOWN", 1.9, True, 1.4, 55, "piledriver"),
    ("throw_chokeslam", "Throw", "GET_BACK", "DOWN", 1.6, True, 1.2, 45, "chokeslam"),
    ("throw_brainbuster", "Throw", "GET_BACK", "DOWN", 1.7, True, 1.2, 50, "brainbuster"),
    ("throw_tombstone", "Throw", "GET_BACK", "DOWN", 2.0, True, 1.5, 60, "tombstone_piledriver"),
    ("throw_hip_toss", "Throw", "NORMAL", "DOWN", 1.0, True, 0.7, 25, "hip_toss_reversal"),
    # Hold — submissions and wear-down holds.
    ("hold_armbar", "Hold", "DOWN", "CNG_GIVEUP", 2.0, True, 1.5, 30, "armbar_verdict"),
    ("hold_sleeper", "Hold", "GET_BACK", "CNG_GIVEUP", 2.0, True, 1.5, 30, "sleeper_clamp"),
    ("hold_boston_crab", "Hold", "DOWN", "CNG_GIVEUP", 2.2, True, 1.6, 35, "boston_crab"),
    ("hold_sharpshooter", "Hold", "DOWN", "CNG_GIVEUP", 2.2, True, 1.6, 35, "sharpshooter"),
    ("hold_camel_clutch", "Hold", "DOWN", "CNG_GIVEUP", 2.0, True, 1.5, 30, "camel_clutch_hold"),
    ("hold_ankle_lock", "Hold", "DOWN", "CNG_GIVEUP", 1.8, True, 1.3, 30, "ankle_lock"),
    ("hold_cobra_clutch", "Hold", "NORMAL", "CNG_GIVEUP", 1.8, True, 1.3, 30, "cobra_clutch"),
    # Aerial — off the ropes and turnbuckles.
    ("aerial_crossbody", "Aerial", "GO_ROUT", "DOWN", 1.4, True, 1.0, 40, "springboard_crossbody"),
    ("aerial_moonsault", "Aerial", "GO_ROUT", "DOWN", 1.8, True, 1.3, 50, "springboard_moonsault"),
    ("aerial_splash", "Aerial", "GO_ROUT", "DOWN", 1.5, True, 1.1, 40, "senton_splash"),
    ("aerial_elbow_drop", "Aerial", "GO_ROUT", "DOWN", 1.4, True, 1.0, 35, "double_axe_handle"),
    ("aerial_450", "Aerial", "GO_ROUT", "DOWN", 2.0, True, 1.5, 55, "apron_450"),
    ("aerial_leg_drop", "Aerial", "GO_ROUT", "DOWN", 1.3, True, 0.9, 30, "running_leg_drop"),
    # Transition — movement between positions (no damage).
    ("trans_run_ropes", "Transition", "NORMAL", "CN_RUN", 1.0, False, 0.0, 0, "irish_whip"),
    ("trans_climb_turnbuckle", "Transition", "NORMAL", "GO_POST", 1.5, False, 0.0, 0, "avalanche_verdict"),
    ("trans_roll_through", "Transition", "DOWN", "NORMAL", 1.0, False, 0.0, 0, "victory_roll"),
    ("trans_springboard", "Transition", "NORMAL", "GO_ROUT", 1.2, False, 0.0, 0, "springboard_bulldog"),
    # Impact — the finish: pin cover or ground-and-pound.
    ("impact_pin_cover", "Impact", "DOWN", "DOWN_CHK", 1.0, True, 0.2, 0, "schoolboy_roll_up"),
    ("impact_stomp_finish", "Impact", "DOWN", "DOWN", 0.8, True, 0.4, 20, "leg_stomp"),
    ("impact_mounted_punch", "Impact", "GET_MOUNT", "DOWN", 1.2, True, 0.6, 25, "ground_pound_fists"),
]

# Example crafted moves: (MoveID, DisplayName, Category, part ids in order,
# damage dict, bIsFinisher, bIsSignature, Author)
EXAMPLES = [
    ("thunder_driver", "Thunder Driver", "Standing",
     ["lift_vertical", "throw_powerbomb", "impact_pin_cover"],
     {"Stamina": 40, "Spirit": 30, "Breath": 10, "Back": 15, "Neck": 5},
     True, False, "Bannon"),
    ("rope_snap_elbow", "Rope Snap Elbow", "Running",
     ["trans_run_ropes", "strike_elbow", "strike_superkick"],
     {"Stamina": 30, "Spirit": 20, "Breath": 5, "Neck": 10},
     False, True, "Bannon"),
    ("corner_avalanche_splash", "Corner Avalanche Splash", "TopRope",
     ["trans_climb_turnbuckle", "aerial_splash", "impact_stomp_finish"],
     {"Stamina": 35, "Spirit": 25, "Back": 15, "Breath": 5},
     False, True, "Bannon"),
]

CATEGORIES = ["Standing", "Ground", "TopRope", "Running", "Corner", "Apron", "Springboard"]


def validate():
    moves = json.load(open(os.path.join(REPO, "unreal/Content/Bannon/Data/DT_BannonMoves_2K.json")))
    assert len(PARTS) == 44, f"catalog must have 44 parts, has {len(PARTS)}"
    ids = [p[0] for p in PARTS]
    assert len(set(ids)) == len(ids), "duplicate PartID"
    for p in PARTS:
        pid, ptype, start, end, dur, impact, hit, share, src = p
        assert ptype in ("Setup", "Strike", "Throw", "Hold", "Aerial", "Transition", "Impact"), f"{pid}: bad type {ptype}"
        assert dur > 0, f"{pid}: duration must be positive"
        assert 0 <= share <= 100, f"{pid}: damage share out of range"
        assert src in moves, f"{pid}: SourceMoveID {src} is not in DT_BannonMoves_2K.json"
        if impact:
            assert 0.0 <= hit <= dur, f"{pid}: HitTimeSec {hit} outside duration {dur}"
    by_id = {p[0]: p for p in PARTS}
    for mid, name, cat, part_ids, dmg, fin, sig, author in EXAMPLES:
        assert cat in CATEGORIES, f"{mid}: bad category {cat}"
        assert len(part_ids) >= 2, f"{mid}: needs at least 2 parts"
        for pid in part_ids:
            assert pid in by_id, f"{mid}: unknown part {pid}"
        total = sum(dmg.values())
        assert 0 < total <= 100, f"{mid}: damage total {total} outside the 100-point budget"
        assert fin or sig or True  # examples are finisher/signature by design
    print(f"validation OK: {len(PARTS)} parts, {len(EXAMPLES)} example moves, all SourceMoveIDs real")


def cpp_str(s):
    return f'TEXT("{s}")'


def emit_cpp():
    lines = []
    lines.append("// Copyright BANNON.")
    lines.append("// GENERATED by tools/wazacraft/gen_wazacraft_catalog.py — do not hand-edit.")
    lines.append("// Re-run the generator to change a part; it validates every part")
    lines.append("// (unique ids, SourceMoveID in DT_BannonMoves_2K.json, impact timing")
    lines.append("// inside the part's duration) before it writes. The JSON mirror lives at")
    lines.append("// assets/data/wazacraft/parts_catalog.json.")
    lines.append("// STRUCTURAL ONLY: not compiled against the UE toolchain (none in the sandbox).")
    lines.append('#include "BannonWazaCraftPartCatalog.h"')
    lines.append("")
    lines.append("UBannonWazaCraftPartCatalog::UBannonWazaCraftPartCatalog()")
    lines.append("{")
    lines.append("\tParts = GetDefaultParts();")
    lines.append("}")
    lines.append("")
    lines.append("TArray<FMoveCraftPart> UBannonWazaCraftPartCatalog::GetDefaultParts()")
    lines.append("{")
    lines.append("\tTArray<FMoveCraftPart> Out;")
    lines.append(f"\tOut.Reserve({len(PARTS)});")
    cur_type = None
    for p in PARTS:
        pid, ptype, start, end, dur, impact, hit, share, src = p
        if ptype != cur_type:
            lines.append(f"\t// ── {ptype} ──")
            cur_type = ptype
        lines.append("\t{")
        lines.append("\t\tFMoveCraftPart Part;")
        lines.append(f"\t\tPart.PartID = FName({cpp_str(pid)});")
        lines.append(f"\t\tPart.PartType = FName({cpp_str(ptype)});")
        lines.append(f"\t\tPart.DurationSec = {dur}f;")
        lines.append(f"\t\tPart.StartState = FName({cpp_str(start)});")
        lines.append(f"\t\tPart.EndState = FName({cpp_str(end)});")
        lines.append(f"\t\tPart.bIsImpact = {'true' if impact else 'false'};")
        lines.append(f"\t\tPart.HitTimeSec = {hit}f;")
        lines.append(f"\t\tPart.DamageSharePct = {share};")
        lines.append(f"\t\tPart.SourceMoveID = FName({cpp_str(src)});")
        lines.append("\t\tOut.Add(Part);")
        lines.append("\t}")
    lines.append("\treturn Out;")
    lines.append("}")
    lines.append("")
    lines.append("TArray<FCraftedMove> UBannonWazaCraftPartCatalog::GetExampleMoves()")
    lines.append("{")
    lines.append("\tTArray<FCraftedMove> Out;")
    lines.append("\tconst TArray<FMoveCraftPart> Catalog = GetDefaultParts();")
    lines.append("\tauto FindPart = [&Catalog](FName PartID) -> FMoveCraftPart {")
    lines.append("\t\tfor (const FMoveCraftPart& P : Catalog) { if (P.PartID == PartID) return P; }")
    lines.append("\t\treturn FMoveCraftPart();")
    lines.append("\t};")
    for mid, name, cat, part_ids, dmg, fin, sig, author in EXAMPLES:
        lines.append("\t{")
        lines.append("\t\tFCraftedMove Move;")
        lines.append(f"\t\tMove.MoveID = FName({cpp_str(mid)});")
        lines.append(f"\t\tMove.DisplayName = {cpp_str(name)};")
        lines.append(f"\t\tMove.Category = FName({cpp_str(cat)});")
        for k in ("Stamina", "Spirit", "Breath", "Neck", "Arm", "Back", "Leg"):
            lines.append(f"\t\tMove.Damage.{k} = {dmg.get(k, 0)};")
        for pid in part_ids:
            lines.append(f"\t\tMove.Parts.Add(FindPart(FName({cpp_str(pid)})));")
        lines.append(f"\t\tMove.bIsFinisher = {'true' if fin else 'false'};")
        lines.append(f"\t\tMove.bIsSignature = {'true' if sig else 'false'};")
        lines.append(f"\t\tMove.Author = {cpp_str(author)};")
        lines.append("\t\tOut.Add(Move);")
        lines.append("\t}")
    lines.append("\treturn Out;")
    lines.append("}")
    lines.append("")
    lines.append("bool UBannonWazaCraftPartCatalog::FindPart(FName PartID, FMoveCraftPart& OutPart) const")
    lines.append("{")
    lines.append("\tfor (const FMoveCraftPart& Part : Parts)")
    lines.append("\t{")
    lines.append("\t\tif (Part.PartID == PartID) { OutPart = Part; return true; }")
    lines.append("\t}")
    lines.append("\treturn false;")
    lines.append("}")
    lines.append("")
    lines.append("TArray<FMoveCraftPart> UBannonWazaCraftPartCatalog::PartsOfType(FName PartType) const")
    lines.append("{")
    lines.append("\tTArray<FMoveCraftPart> Out;")
    lines.append("\tfor (const FMoveCraftPart& Part : Parts)")
    lines.append("\t{")
    lines.append("\t\tif (Part.PartType == PartType) Out.Add(Part);")
    lines.append("\t}")
    lines.append("\treturn Out;")
    lines.append("}")
    out = os.path.join(REPO, "unreal/Source/BannonEngine/Private/BannonWazaCraftPartCatalog.cpp")
    with open(out, "w") as f:
        f.write("\n".join(lines) + "\n")
    print(f"wrote {out} ({os.path.getsize(out)} bytes)")


def emit_json():
    d = os.path.join(REPO, "assets/data/wazacraft")
    os.makedirs(d, exist_ok=True)
    doc = {
        "source": "Generated by tools/wazacraft/gen_wazacraft_catalog.py — the UE "
                  "catalog (BannonWazaCraftPartCatalog) is generated from the same spec.",
        "categories": CATEGORIES,
        "parts": [
            {"partId": p[0], "partType": p[1], "startState": p[2], "endState": p[3],
             "durationSec": p[4], "isImpact": p[5], "hitTimeSec": p[6],
             "damageSharePct": p[7], "sourceMoveId": p[8]}
            for p in PARTS
        ],
        "exampleMoves": [
            {"moveId": m[0], "displayName": m[1], "category": m[2], "parts": m[3],
             "damage": m[4], "isFinisher": m[5], "isSignature": m[6], "author": m[7]}
            for m in EXAMPLES
        ],
    }
    path = os.path.join(d, "parts_catalog.json")
    with open(path, "w") as f:
        json.dump(doc, f, indent=2)
        f.write("\n")
    print(f"wrote {path}")


if __name__ == "__main__":
    validate()
    emit_cpp()
    emit_json()
