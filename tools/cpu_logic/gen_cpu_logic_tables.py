#!/usr/bin/env python3
"""Generate Bannon's default CPU Logic tables (native header + per-archetype JSON).

Source model: Fire Pro Wrestling World's AIParam (teardown/firepro, decompiled
Assembly-CSharp): 17 AIOpt_* option enums, LMH/LHF tier systems from
StaminaTable, LotOption 0-99 lottery. The PERCENTAGES here are BANNON-AUTHORED
archetype defaults — the decompile carries no default values (a new FP
wrestler's AIParam is all zeros; presets ship in save data) — built from the
option semantics + the public CPU Logic guides' archetype patterns. Every row
sums to 100, like the source's tables.

Layout: one BASE (Balanced) template of 34 rows + per-archetype overrides.
The generator validates every row (option count, sum == 100, tier keys) and
emits:
  native/include/bannon_cpu_logic_tables.h
  assets/data/cpu_logic/<archetype>.json   (one per archetype)

Run from the repo root: python3 tools/cpu_logic/gen_cpu_logic_tables.py
"""
import json, os, sys

REPO = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

# ── Situations: (bannon enum, option names in AIOpt_* order, tier rows) ──
# Tier keys: L = DMG_SML, M = DMG_MED, H = DMG_LRG, F = DMG_FATAL.
# Rows listed are the rows Fire Pro's runtime reads for that situation:
#   2-row LMH: L covers Low+Middle, H covers High.
#   2-row LHF: L covers Low+High, H covers Fatal.
#   3-row: exact per tier.  1-row: untiered.
SITUATIONS = {
    "FAR":      (["Grapple","AdjustDistance","GoAround","Atk_L","Atk_M","Atk_H_Dir","Atk_H","Atk_Sp"], ["L","H"]),
    "GRAPPLE":  (["Atk_L","Atk_L_U","Atk_L_LR","Atk_L_D","Atk_M","Atk_M_U","Atk_M_LR","Atk_M_D",
                  "Atk_H","Atk_H_U","Atk_H_LR","Atk_H_D","Atk_SP","HammerThrough","Headlock"], ["L","M","H"]),
    "BACK_GRAPPLE": (["Atk_L","Atk_M","Atk_H","Atk_H_UD","Atk_H_LR","Atk_Sp","HammerThrough"], ["L","H"]),
    "HAMMER_THROUGH": (["RunAtk_L","RunAtk_M","RunAtk_H","Counter_L","Counter_M","Counter_H","Faint"], ["L","H"]),
    "LEAN_ON_CORNER": (["CornerToCornerAtk","Grapple_U","Grapple_LR","Grapple_D"], ["L","H"]),
    "DOWN_NEAR_CORNER": (["Nothing","FlyAtk_L","FlyAtk_M","FlyAtk_H","FlyAtk_Sp","RunUpAndDive"], ["L","F"]),
    "DOWN_CENTER": (["Nothing","RunDownAtk","CornerToCornerMove"], ["L","H"]),
    "DOWN":     (["Raise","Reverse","Atk_Head_M","Atk_Foot_M","Atk_Head_H","Atk_Foot_H","Fall_Head","Fall_Foot"], ["L","H","F"]),
    "STUN_NEAR_CORNER": (["Nothing","FlyAtk_L","FlyAtk_M","FlyAtk_H","FlyAtk_Sp","RunUpAndFly","FlyFromApronToRing"], ["L","F"]),
    "STUN_CENTER": (["Nothing","RunAtk_L","RunAtk_M","RunAtk_H"], ["L","H"]),
    "STUN":     (["Grapple","BackGrapple","Atk_H_Dir","Atk_H","Atk_Sp"], ["L","H","F"]),
    "GUARD_POSITION": (["Atk_L","Atk_M","Atk_H"], ["L","H"]),
    "FACE_LOCK": (["Atk_L","Atk_M","Atk_H"], ["L","H"]),
    "BACK_MOUNT": (["Atk_L","Atk_M","Atk_H"], ["L","H"]),
    "BACK_REVERSAL": (["Reversal_L","Reversal_M"], ["U"]),
    "OPPONENT_OUT": (["Nothing","GoToOutOfRing","FlyFromApronToOutOfRing","RunToOutOfRing",
                      "FlyAtk_L","FlyAtk_M","FlyAtk_H","FlyAtk_Sp"], ["U"]),
    "PERFORMANCE": (["Nothing","Performance_1","Performance_2","Performance_3","Performance_4"], ["U"]),
}
# Bannon CpuSituation enum order (bannon_cpu_logic.h) — STANDING shares FAR.
SIT_ENUM = {"STANDING": 0, "FAR": 1, "GRAPPLE": 2, "BACK_GRAPPLE": 3, "HAMMER_THROUGH": 4,
            "DOWN": 5, "DOWN_CENTER": 6, "DOWN_NEAR_CORNER": 7, "STUN": 8, "STUN_CENTER": 9,
            "STUN_NEAR_CORNER": 10, "LEAN_ON_CORNER": 11, "FACE_LOCK": 12, "BACK_MOUNT": 13,
            "GUARD_POSITION": 14, "BACK_REVERSAL": 15, "OPPONENT_OUT": 16, "PERFORMANCE": 17}
TIER_ENUM = {"L": "DMG_SML", "M": "DMG_MED", "H": "DMG_LRG", "F": "DMG_FATAL", "U": "DMG_SML"}

# ── Option -> Bannon decision (moveset slot id from DT_BannonMovesetSlots_2K, ──
# or an ACT_* behaviour the AI controller executes directly). ──
DECISIONS = {
    "FAR": ["ACT_Grapple","ACT_AdjustDistance","ACT_GoAround","stand_light_neutral",
            "stand_heavy_neutral","stand_heavy_up","stand_heavy_neutral","sig_1"],
    "GRAPPLE": ["grapple_front_light","grapple_front_light","grapple_front_light","grapple_front_light",
                "grapple_front_light","grapple_front_light","grapple_front_light","grapple_front_light",
                "grapple_front_heavy","grapple_front_heavy","grapple_front_heavy","grapple_front_heavy",
                "sig_1","whip_normal","hold_stand_sub_1"],
    "BACK_GRAPPLE": ["grapple_back_light","grapple_back_light","grapple_back_heavy",
                     "grapple_back_heavy","grapple_back_heavy","sig_2","whip_normal"],
    "HAMMER_THROUGH": ["run_strike","run_grapple","whip_rebound_attack","run_strike",
                       "run_grapple","whip_rebound_attack","pre_taunt"],
    "LEAN_ON_CORNER": ["corner_running","corner_grapple_heavy","corner_grapple_light","corner_grapple_light"],
    "DOWN_NEAR_CORNER": ["ACT_None","dive_top_grounded","dive_middle_rope","dive_top_grounded","fin_1","spring_running"],
    "DOWN_CENTER": ["ACT_None","run_strike","corner_running"],
    "DOWN": ["leverage_pin_1","ACT_Reverse","ground_up_strike","ground_up_grapple_light",
             "ground_up_grapple_heavy","ground_up_grapple_heavy","ground_up_grapple_heavy","ground_up_strike"],
    "STUN_NEAR_CORNER": ["ACT_None","dive_top_standing","dive_middle_rope","dive_top_standing","fin_2",
                         "spring_corner","apron_strike_in"],
    "STUN_CENTER": ["ACT_None","run_strike","run_grapple","whip_rebound_attack"],
    "STUN": ["ACT_Grapple","ACT_BackGrapple","stand_heavy_up","stand_heavy_neutral","sig_1"],
    "GUARD_POSITION": ["hold_ground_sub_1","hold_ground_sub_2","ground_up_submission"],
    "FACE_LOCK": ["hold_stand_sub_1","hold_stand_sub_2","hold_ground_sub_1"],
    "BACK_MOUNT": ["hold_ground_sub_1","hold_ground_sub_2","ground_up_submission"],
    "BACK_REVERSAL": ["ACT_Reverse","ACT_Reverse"],
    "OPPONENT_OUT": ["ACT_None","ACT_GoOutOfRing","dive_outside","ACT_RunOutOfRing",
                     "dive_outside","spring_outside","dive_barricade","fin_3"],
    "PERFORMANCE": ["ACT_None","taunt_crowd","taunt_opponent","taunt_wakeup","taunt_favorite"],
}

# ── BASE template (Balanced): every row sums to 100. ──
BASE = {
    ("FAR","L"):      [30,10,10,25,15,5,5,0],
    ("FAR","H"):      [25,5,5,15,20,10,15,5],
    ("GRAPPLE","L"):  [25,5,5,5,15,5,5,5,5,2,2,1,0,15,5],
    ("GRAPPLE","M"):  [15,3,3,4,20,7,7,6,10,3,3,2,2,10,5],
    ("GRAPPLE","H"):  [5,2,2,1,10,4,4,2,25,8,8,4,10,10,5],
    ("BACK_GRAPPLE","L"): [40,25,10,5,5,0,15],
    ("BACK_GRAPPLE","H"): [15,20,30,10,10,10,5],
    ("HAMMER_THROUGH","L"): [30,20,10,15,10,5,10],
    ("HAMMER_THROUGH","H"): [15,25,25,5,10,10,10],
    ("LEAN_ON_CORNER","L"): [30,20,25,25],
    ("LEAN_ON_CORNER","H"): [40,25,20,15],
    ("DOWN_NEAR_CORNER","L"): [20,25,20,15,0,20],
    ("DOWN_NEAR_CORNER","F"): [5,10,20,30,25,10],
    ("DOWN_CENTER","L"): [30,50,20],
    ("DOWN_CENTER","H"): [10,60,30],
    ("DOWN","L"): [10,10,20,20,10,10,10,10],
    ("DOWN","H"): [20,5,15,15,15,15,7,8],
    ("DOWN","F"): [40,0,10,10,10,10,10,10],
    ("STUN_NEAR_CORNER","L"): [20,25,20,15,0,10,10],
    ("STUN_NEAR_CORNER","F"): [5,10,20,30,25,5,5],
    ("STUN_CENTER","L"): [20,30,30,20],
    ("STUN_CENTER","H"): [5,15,30,50],
    ("STUN","L"): [30,15,20,30,5],
    ("STUN","H"): [20,15,20,30,15],
    ("STUN","F"): [10,10,15,30,35],
    ("GUARD_POSITION","L"): [50,35,15],
    ("GUARD_POSITION","H"): [20,35,45],
    ("FACE_LOCK","L"): [50,35,15],
    ("FACE_LOCK","H"): [20,35,45],
    ("BACK_MOUNT","L"): [50,35,15],
    ("BACK_MOUNT","H"): [20,35,45],
    ("BACK_REVERSAL","U"): [60,40],
    ("OPPONENT_OUT","U"): [30,20,5,10,10,10,10,5],
    ("PERFORMANCE","U"): [40,20,15,15,10],
}

# ── Per-archetype overrides (rows that differ from Balanced) + personality. ──
# Personality order: ukemiLow, ukemiMed, ukemiHigh, showmanship, discretion,
# flexibility, cooperation, outsideReturn, touchwork, weapons, secondInterference.
ARCHETYPES = {
    "Balanced":   {"personality": [30,50,70, 50,70,90,50,40,70,5,5], "overrides": {},
                   "links": [("grapple_front_heavy","leverage_pin_1",60,80),
                             ("ground_up_grapple_heavy","leverage_pin_1",50,70)]},
    "Powerhouse": {"personality": [20,40,60, 40,60,60,40,30,50,10,10],
                   "overrides": {
                     ("FAR","L"): [40,5,5,20,15,5,10,0],
                     ("FAR","H"): [30,5,5,10,20,10,15,5],
                     ("GRAPPLE","L"): [15,3,3,4,15,5,5,5,15,5,5,5,0,10,5],
                     ("GRAPPLE","M"): [10,2,2,1,10,5,5,5,25,7,7,6,5,5,5],
                     ("GRAPPLE","H"): [2,1,1,1,8,2,2,2,35,10,10,6,10,5,5],
                     ("BACK_GRAPPLE","L"): [25,25,25,5,5,0,15],
                     ("BACK_GRAPPLE","H"): [5,15,40,15,10,10,5],
                     ("DOWN","L"): [5,10,15,15,20,15,10,10],
                     ("DOWN","F"): [50,0,5,5,15,15,5,5],
                     ("OPPONENT_OUT","U"): [50,15,0,10,5,5,10,5],
                     ("PERFORMANCE","U"): [60,15,10,10,5]},
                   "links": [("grapple_front_heavy","leverage_pin_1",70,90),
                             ("grapple_back_heavy","leverage_pin_1",70,90)]},
    "Technician": {"personality": [40,60,80, 60,80,95,60,60,80,5,5],
                   "overrides": {
                     ("FAR","L"): [25,20,15,20,10,5,5,0],
                     ("GRAPPLE","L"): [20,5,5,5,15,5,5,5,5,2,2,1,0,10,15],
                     ("GRAPPLE","H"): [5,2,2,1,10,4,4,2,20,8,8,4,10,10,10],
                     ("GUARD_POSITION","L"): [30,40,30],
                     ("GUARD_POSITION","H"): [10,30,60],
                     ("FACE_LOCK","L"): [30,40,30],
                     ("FACE_LOCK","H"): [10,30,60],
                     ("BACK_MOUNT","L"): [30,40,30],
                     ("BACK_MOUNT","H"): [10,30,60],
                     ("STUN","L"): [40,20,15,20,5],
                     ("BACK_REVERSAL","U"): [40,60]},
                   "links": [("hold_stand_sub_1","hold_ground_sub_1",40,60),
                             ("grapple_front_light","hold_stand_sub_1",30,50)]},
    "Brawler":    {"personality": [20,40,60, 70,40,50,30,50,40,40,30],
                   "overrides": {
                     ("FAR","L"): [20,5,5,35,20,5,10,0],
                     ("FAR","H"): [15,5,5,20,25,10,15,5],
                     ("HAMMER_THROUGH","L"): [40,25,10,10,5,0,10],
                     ("HAMMER_THROUGH","H"): [20,30,30,5,5,5,5],
                     ("STUN","L"): [15,10,25,40,10],
                     ("STUN","H"): [10,10,25,40,15],
                     ("DOWN","L"): [5,10,30,25,10,5,10,5],
                     ("OPPONENT_OUT","U"): [10,35,5,25,5,5,10,5],
                     ("PERFORMANCE","U"): [20,25,25,15,15]},
                   "links": [("stand_heavy_neutral","stand_heavy_neutral",40,40),
                             ("run_strike","ground_up_strike",30,50)]},
    "HighFlyer":  {"personality": [40,60,80, 90,50,80,50,70,60,5,5],
                   "overrides": {
                     ("FAR","H"): [20,5,5,10,20,10,15,15],
                     ("DOWN_NEAR_CORNER","L"): [5,20,25,25,10,15],
                     ("DOWN_NEAR_CORNER","F"): [0,5,15,35,35,10],
                     ("STUN_NEAR_CORNER","L"): [5,20,25,25,10,10,5],
                     ("STUN_NEAR_CORNER","F"): [0,5,15,35,35,5,5],
                     ("STUN_CENTER","H"): [0,10,25,65],
                     ("OPPONENT_OUT","U"): [10,10,20,10,15,15,15,5],
                     ("PERFORMANCE","U"): [25,25,20,15,15]},
                   "links": [("dive_top_grounded","leverage_pin_1",70,90),
                             ("spring_running","leverage_pin_1",60,80)]},
    "Luchador":   {"personality": [40,60,80, 85,55,85,65,75,75,5,5],
                   "overrides": {
                     ("FAR","L"): [25,10,15,25,15,5,5,0],
                     ("GRAPPLE","L"): [30,10,10,10,10,5,5,5,2,1,1,1,0,5,5],
                     ("HAMMER_THROUGH","L"): [35,25,10,10,10,5,5],
                     ("HAMMER_THROUGH","H"): [20,30,25,5,10,5,5],
                     ("DOWN_NEAR_CORNER","L"): [5,15,20,20,10,30],
                     ("DOWN_NEAR_CORNER","F"): [0,5,15,30,30,20],
                     ("STUN_NEAR_CORNER","L"): [5,15,20,20,10,20,10],
                     ("STUN_NEAR_CORNER","F"): [0,5,15,30,30,15,5],
                     ("OPPONENT_OUT","U"): [10,10,25,10,15,15,10,5],
                     ("DOWN_CENTER","L"): [10,40,50],
                     ("DOWN_CENTER","H"): [0,40,60]},
                   "links": [("spring_running","leverage_pin_1",60,80),
                             ("whip_normal","run_strike",50,50)]},
    "Striker":    {"personality": [30,50,70, 60,60,70,40,50,50,15,10],
                   "overrides": {
                     ("FAR","L"): [15,10,5,35,20,5,10,0],
                     ("FAR","H"): [10,5,5,20,25,10,20,5],
                     ("GRAPPLE","L"): [20,5,5,5,10,5,5,5,5,2,2,1,0,25,5],
                     ("GRAPPLE","H"): [5,2,2,1,10,4,4,2,20,8,8,4,5,20,5],
                     ("STUN","L"): [10,5,30,45,10],
                     ("STUN","H"): [5,5,25,50,15],
                     ("STUN","F"): [5,5,20,40,30],
                     ("DOWN","L"): [5,10,30,30,5,5,10,5],
                     ("DOWN","H"): [15,5,25,25,10,5,10,5]},
                   "links": [("stand_heavy_neutral","stand_heavy_neutral",50,50),
                             ("ground_up_strike","ground_up_strike",40,40)]},
    "Shooter":    {"personality": [50,70,90, 30,85,100,70,60,85,0,0],
                   "overrides": {
                     ("FAR","L"): [40,20,10,15,10,5,0,0],
                     ("GRAPPLE","L"): [15,5,5,5,15,5,5,5,5,2,2,1,0,5,25],
                     ("GRAPPLE","M"): [10,3,3,4,15,7,7,6,10,3,3,2,2,5,20],
                     ("GUARD_POSITION","L"): [20,40,40],
                     ("GUARD_POSITION","H"): [5,25,70],
                     ("FACE_LOCK","L"): [20,40,40],
                     ("FACE_LOCK","H"): [5,25,70],
                     ("BACK_MOUNT","L"): [20,40,40],
                     ("BACK_MOUNT","H"): [5,25,70],
                     ("STUN","L"): [45,30,10,10,5],
                     ("STUN","H"): [35,25,15,20,5],
                     ("DOWN","L"): [5,15,15,15,15,15,10,10],
                     ("PERFORMANCE","U"): [70,10,10,5,5]},
                   "links": [("hold_ground_sub_1","ground_up_submission",40,60),
                             ("grapple_front_light","hold_stand_sub_1",40,60)]},
}

# ── Validation ──
def validate():
    assert len(BASE) == 34, f"base template must have 34 rows, has {len(BASE)}"
    for (sit, tier), w in BASE.items():
        opts, tiers = SITUATIONS[sit]
        assert tier in tiers, f"{sit}/{tier}: tier not in {tiers}"
        assert len(w) == len(opts), f"{sit}/{tier}: {len(w)} weights for {len(opts)} options"
        assert sum(w) == 100, f"{sit}/{tier}: weights sum to {sum(w)}, not 100"
        assert all(0 <= x <= 100 for x in w), f"{sit}/{tier}: weight out of range"
    for name, arch in ARCHETYPES.items():
        assert len(arch["personality"]) == 11, f"{name}: personality must have 11 values"
        assert all(0 <= x <= 100 for x in arch["personality"]), f"{name}: personality out of range"
        for (sit, tier), w in arch["overrides"].items():
            assert (sit, tier) in BASE, f"{name}: override for unknown row {sit}/{tier}"
            opts, _ = SITUATIONS[sit]
            assert len(w) == len(opts), f"{name} {sit}/{tier}: {len(w)} weights for {len(opts)} options"
            assert sum(w) == 100, f"{name} {sit}/{tier}: weights sum to {sum(w)}, not 100"
        for trig, foll, lo, hi in arch["links"]:
            assert 0 <= lo <= 100 and 0 <= hi <= 100, f"{name}: link chance out of range"
    # Every decision id must be a real moveset slot or an ACT_* action.
    slots_path = os.path.join(REPO, "unreal/Content/Bannon/Data/DT_BannonMovesetSlots_2K.json")
    if os.path.exists(slots_path):
        slots = set(json.load(open(slots_path)).keys())
        for sit, decs in DECISIONS.items():
            for d in decs:
                assert d.startswith("ACT_") or d in slots, f"{sit}: decision {d} is not a slot or action"
    print("validation OK: 34 base rows, %d archetypes, all rows sum to 100" % len(ARCHETYPES))

# ── Emit the native header ──
def emit_header():
    rows_order = sorted(BASE.keys(), key=lambda k: (SIT_ENUM[k[0]], k[1]))
    lines = []
    lines.append("#pragma once")
    lines.append("// BANNON native — CPU LOGIC DEFAULT TABLES (one profile per archetype).")
    lines.append("//")
    lines.append("// GENERATED by tools/cpu_logic/gen_cpu_logic_tables.py — do not hand-edit.")
    lines.append("// Re-run the generator to change a number; it validates every row (option")
    lines.append("// count, sum == 100) before it writes. The JSON mirrors live in")
    lines.append("// assets/data/cpu_logic/<archetype>.json for the web build and UE data.")
    lines.append("//")
    lines.append("// MODEL (decompile-verified, W3 2026-11-19): Fire Pro's AIParam shape —")
    lines.append("// 17 situations, each with L/M/H or L/H or L/H/F rows per the runtime's")
    lines.append("// tier system (PlayerController_AI.cs), weights as 0-100 percentages")
    lines.append("// summing to 100 per row, picked by a 0-99 lottery (MatchMisc.LotOption).")
    lines.append("// The DECISION ids are Bannon moveset slots (DT_BannonMovesetSlots_2K.json)")
    lines.append("// or ACT_* behaviours the AI controller executes directly.")
    lines.append("//")
    lines.append("// The PERCENTAGES are BANNON-AUTHORED archetype defaults: the decompile")
    lines.append("// carries no default values (a new FP wrestler's AIParam is all zeros;");
    lines.append("// presets ship in save data). They follow the option semantics + the")
    lines.append("// public CPU Logic guides' archetype patterns. Per-wrestler profiles from")
    lines.append("// the Steam Workshop are the follow-up (see docs/MDICKIE_UE_MAP.md §2).")
    lines.append("#include \"bannon_cpu_logic.h\"")
    lines.append("")
    lines.append("namespace bannon {")
    lines.append("")
    lines.append("// ── DECISION IDS ──────────────────────────────────────────────────────────")
    lines.append("// What a picked option MEANS: a moveset slot to perform, or a behaviour.")
    lines.append("// Slots are the DT_BannonMovesetSlots_2K keys; actions are ACT_* names.")
    # Collect decision ids in first-seen order.
    decisions = []
    for sit in SITUATIONS:
        for d in DECISIONS[sit]:
            if d not in decisions:
                decisions.append(d)
    lines.append("enum CpuDecisionId {")
    lines.append("    CPU_DEC_NONE = 0,")
    for i, d in enumerate(decisions, 1):
        enum = "CPU_DEC_" + d.upper().replace("ACT_", "ACT_")
        lines.append(f"    {enum} = {i},")
    lines.append(f"    CPU_DECISION_COUNT = {len(decisions) + 1}")
    lines.append("};")
    lines.append("inline const char* cpuDecisionName(int id) {")
    lines.append("    switch (id) {")
    lines.append("        case CPU_DEC_NONE: return \"ACT_None\";")
    for i, d in enumerate(decisions, 1):
        enum = "CPU_DEC_" + d.upper().replace("ACT_", "ACT_")
        lines.append(f"        case {enum}: return \"{d}\";")
    lines.append("        default: return \"ACT_None\";")
    lines.append("    }")
    lines.append("}")
    lines.append("inline int cpuDecisionIdByName(const char* name) {")
    for i, d in enumerate(decisions, 1):
        enum = "CPU_DEC_" + d.upper().replace("ACT_", "ACT_")
        lines.append(f"    if (std::strcmp(name, \"{d}\") == 0) return {enum};")
    lines.append("    return CPU_DEC_NONE;")
    lines.append("}")
    lines.append("")
    lines.append("// ── OPTION COUNTS + RESOLVER ────────────────────────────────────────────")
    lines.append("// How many options a situation has (the AIOpt_* enum sizes), and what")
    lines.append("// decision each option maps to. STANDING shares FAR's table.")
    lines.append("inline int cpuSituationOptionCount(int situation) {")
    lines.append("    switch (situation) {")
    for sit, (opts, _) in SITUATIONS.items():
        lines.append(f"        case CPU_{sit}: return {len(opts)};")
    lines.append("        case CPU_STANDING: return 8;  // shares FAR")
    lines.append("        default: return 0;")
    lines.append("    }")
    lines.append("}")
    lines.append("// Resolve (situation, optionIndex) to a decision id. Returns CPU_DEC_NONE")
    lines.append("// for an out-of-range option.")
    lines.append("inline int cpuResolveOption(int situation, int option) {")
    lines.append("    if (situation == CPU_STANDING) situation = CPU_FAR;")
    lines.append("    switch (situation) {")
    for sit, decs in DECISIONS.items():
        lines.append(f"        case CPU_{sit}: {{")
        lines.append("            static const int k[] = { " + ", ".join(
            "CPU_DEC_" + d.upper().replace("ACT_", "ACT_") for d in decs) + " };")
        lines.append(f"            if (option < 0 || option >= {len(decs)}) return CPU_DEC_NONE;")
        lines.append("            return k[option];")
        lines.append("        }")
    lines.append("        default: return CPU_DEC_NONE;")
    lines.append("    }")
    lines.append("}")
    lines.append("")
    lines.append("// ── ROW TIER FALLBACK ───────────────────────────────────────────────────")
    lines.append("// Which row key to look up for (situation, tier). Mirrors the runtime:")
    lines.append("// 2-row LMH situations read the L row at Low AND Middle; 2-row LHF")
    lines.append("// situations read the L row at Low AND High; untiered situations always")
    lines.append("// read their single row (keyed SML). CRITICAL/FATAL read the top row.")
    lines.append("inline CpuDamageTier cpuTableRowTier(int situation, CpuDamageTier tier) {")
    lines.append("    switch (situation) {")
    lines.append("        case CPU_GRAPPLE:  // 3-row LMH")
    lines.append("            if (tier == DMG_CRITICAL || tier == DMG_FATAL) return DMG_LRG;")
    lines.append("            return tier;")
    lines.append("        case CPU_DOWN:     // 3-row LHF")
    lines.append("        case CPU_STUN:")
    lines.append("            if (tier == DMG_CRITICAL) return DMG_FATAL;")
    lines.append("            if (tier == DMG_MED) return DMG_LRG;")
    lines.append("            return tier;")
    lines.append("        case CPU_DOWN_NEAR_CORNER:  // 2-row LHF")
    lines.append("        case CPU_STUN_NEAR_CORNER:")
    lines.append("            if (tier == DMG_FATAL || tier == DMG_CRITICAL) return DMG_FATAL;")
    lines.append("            return DMG_SML;")
    lines.append("        case CPU_BACK_REVERSAL:  // untiered")
    lines.append("        case CPU_OPPONENT_OUT:")
    lines.append("        case CPU_PERFORMANCE:")
    lines.append("            return DMG_SML;")
    lines.append("        default:  // 2-row LMH")
    lines.append("            if (tier == DMG_LRG || tier == DMG_FATAL || tier == DMG_CRITICAL) return DMG_LRG;")
    lines.append("            return DMG_SML;")
    lines.append("    }")
    lines.append("}")
    lines.append("")
    lines.append("// ── ARCHETYPE PROFILES ──────────────────────────────────────────────────")
    lines.append("constexpr int CPU_ARCHETYPE_ROWS = 34;")
    lines.append("constexpr int CPU_ARCHETYPE_LINKS = 4;")
    lines.append("struct CpuTableRow {")
    lines.append("    int situation = CPU_STANDING;  // CpuSituation")
    lines.append("    int tier = DMG_SML;            // CpuDamageTier key (see cpuTableRowTier)")
    lines.append("    CpuLogicRow row;               // moveId = optionIndex+1, weight = %")
    lines.append("};")
    lines.append("struct CpuArchetypeProfile {")
    lines.append("    const char* name = \"\";")
    lines.append("    CpuPersonality personality;")
    lines.append("    CpuTableRow rows[CPU_ARCHETYPE_ROWS];")
    lines.append("    CpuPriorityLink links[CPU_ARCHETYPE_LINKS];")
    lines.append("    int linkCount = 0;")
    lines.append("};")
    lines.append("enum CpuArchetype {")
    for i, name in enumerate(ARCHETYPES):
        lines.append(f"    CPU_ARCH_{name.upper()} = {i},")
    lines.append(f"    CPU_ARCHETYPE_COUNT = {len(ARCHETYPES)}")
    lines.append("};")
    lines.append("inline const char* cpuArchetypeName(int a) {")
    lines.append("    switch (a) {")
    for i, name in enumerate(ARCHETYPES):
        lines.append(f"        case CPU_ARCH_{name.upper()}: return \"{name}\";")
    lines.append("        default: return \"Balanced\";")
    lines.append("    }")
    lines.append("}")
    lines.append("")
    # Emit one builder per archetype.
    for name, arch in ARCHETYPES.items():
        rows = dict(BASE)
        rows.update(arch["overrides"])
        lines.append(f"inline CpuArchetypeProfile cpuArchetype{name}() {{")
        lines.append("    CpuArchetypeProfile p;")
        lines.append(f"    p.name = \"{name}\";")
        pers = arch["personality"]
        lines.append(f"    p.personality.ukemiLow = {pers[0]}; p.personality.ukemiMed = {pers[1]}; p.personality.ukemiHigh = {pers[2]};")
        lines.append(f"    p.personality.showmanship = {pers[3]}; p.personality.discretion = {pers[4]}; p.personality.flexibility = {pers[5]};")
        lines.append(f"    p.personality.cooperation = {pers[6]}; p.personality.outsideReturn = {pers[7]}; p.personality.touchwork = {pers[8]};")
        lines.append(f"    p.personality.weapons = {pers[9]}; p.personality.secondInterference = {pers[10]};")
        for ri, (sit, tier) in enumerate(rows_order):
            w = rows[(sit, tier)]
            opts = SITUATIONS[sit][0]
            lines.append(f"    // {sit} / {tier}: " + ", ".join(f"{o} {x}" for o, x in zip(opts, w) if x > 0))
            lines.append(f"    p.rows[{ri}].situation = CPU_{sit}; p.rows[{ri}].tier = {TIER_ENUM[tier]};")
            lines.append(f"    p.rows[{ri}].row.count = {len(w)};")
            ids = ", ".join(str(i + 1) for i in range(len(w)))
            wts = ", ".join(str(x) for x in w)
            lines.append(f"    {{ static const int ids[] = {{ {ids} }}; static const int wts[] = {{ {wts} }};")
            lines.append(f"      for (int i = 0; i < {len(w)}; i++) {{ p.rows[{ri}].row.moveId[i] = ids[i]; p.rows[{ri}].row.weight[i] = wts[i]; }} }}")
        lines.append(f"    p.linkCount = {len(arch['links'])};")
        for li, (trig, foll, lo, hi) in enumerate(arch["links"]):
            t_enum = "CPU_DEC_" + trig.upper().replace("ACT_", "ACT_")
            f_enum = "CPU_DEC_" + foll.upper().replace("ACT_", "ACT_")
            lines.append(f"    p.links[{li}] = {{ {t_enum}, {f_enum}, {lo}, {hi} }};")
        lines.append("    return p;")
        lines.append("}")
        lines.append("")
    lines.append("inline CpuArchetypeProfile cpuArchetypeProfile(int archetype) {")
    lines.append("    switch (archetype) {")
    for name in ARCHETYPES:
        lines.append(f"        case CPU_ARCH_{name.upper()}: return cpuArchetype{name}();")
    lines.append("        default: return cpuArchetypeBalanced();")
    lines.append("    }")
    lines.append("}")
    lines.append("")
    lines.append("// ── DECIDE ──────────────────────────────────────────────────────────────")
    lines.append("// The full decision, native-side: priority chains first (a sequenced")
    lines.append("// follow-up beats the table), otherwise the row lottery for the")
    lines.append("// situation+tier. Returns a CpuDecisionId (a moveset slot or an ACT_*),")
    lines.append("// or CPU_DEC_NONE when the profile has no row for the situation.")
    lines.append("// lastDecisionId is the decision just performed (0 = none); the chain")
    lines.append("// trigger compares against it, and the hit flag gates the chain.")
    lines.append("inline int cpuDecideMove(const CpuArchetypeProfile& profile, int situation,")
    lines.append("                         float oppHpFrac, bool bOppTookCritical, int lastDecisionId,")
    lines.append("                         bool bLastMoveHit, float roll01) {")
    lines.append("    const CpuDamageTier tier = damageTierForSituation(situation, oppHpFrac, bOppTookCritical);")
    lines.append("    const int chained = followPriorityChain(profile.links, profile.linkCount,")
    lines.append("                                            lastDecisionId, bLastMoveHit, tier, roll01);")
    lines.append("    if (chained != 0) return chained;")
    lines.append("    const int sit = (situation == CPU_STANDING) ? CPU_FAR : situation;")
    lines.append("    const CpuDamageTier rowTier = cpuTableRowTier(sit, tier);")
    lines.append("    for (int i = 0; i < CPU_ARCHETYPE_ROWS; i++) {")
    lines.append("        const CpuTableRow& tr = profile.rows[i];")
    lines.append("        if (tr.situation != sit || tr.tier != (int)rowTier) continue;")
    lines.append("        const int opt = pickFromRow(tr.row, roll01);")
    lines.append("        if (opt == 0) return CPU_DEC_NONE;")
    lines.append("        return cpuResolveOption(sit, opt - 1);")
    lines.append("    }")
    lines.append("    return CPU_DEC_NONE;")
    lines.append("}")
    lines.append("")
    lines.append("} // namespace bannon")
    out = os.path.join(REPO, "native/include/bannon_cpu_logic_tables.h")
    with open(out, "w") as f:
        f.write("\n".join(lines) + "\n")
    print(f"wrote {out} ({os.path.getsize(out)} bytes)")

# ── Emit the JSON mirrors ──
def emit_json():
    d = os.path.join(REPO, "assets/data/cpu_logic")
    os.makedirs(d, exist_ok=True)
    for name, arch in ARCHETYPES.items():
        rows = dict(BASE)
        rows.update(arch["overrides"])
        out_rows = []
        for (sit, tier) in sorted(rows.keys(), key=lambda k: (SIT_ENUM[k[0]], k[1])):
            opts = SITUATIONS[sit][0]
            decs = DECISIONS[sit]
            out_rows.append({
                "situation": sit, "tier": tier,
                "options": [{"option": o, "weight": w, "decision": dd}
                            for o, w, dd in zip(opts, rows[(sit, tier)], decs)],
            })
        pers_keys = ["ukemiLow","ukemiMed","ukemiHigh","showmanship","discretion",
                     "flexibility","cooperation","outsideReturn","touchwork","weapons",
                     "secondInterference"]
        doc = {
            "archetype": name,
            "source": "Bannon-authored defaults from the Fire Pro AIParam model "
                      "(decompile-verified shape; percentages are Bannon's, not "
                      "Fire Pro preset values — see tools/cpu_logic/gen_cpu_logic_tables.py)",
            "personality": dict(zip(pers_keys, arch["personality"])),
            "rows": out_rows,
            "priorityLinks": [{"trigger": t, "follow": f, "chancePct": lo, "chancePctHigh": hi}
                              for (t, f, lo, hi) in arch["links"]],
        }
        path = os.path.join(d, f"{name.lower()}.json")
        with open(path, "w") as f:
            json.dump(doc, f, indent=2)
            f.write("\n")
        print(f"wrote {path}")
    # Index file.
    idx = {"archetypes": sorted(ARCHETYPES.keys()),
           "situations": {s: {"options": o, "tiers": t} for s, (o, t) in SITUATIONS.items()},
           "note": "One default CPU Logic profile per archetype. Generated by "
                   "tools/cpu_logic/gen_cpu_logic_tables.py — re-run it to change data."}
    with open(os.path.join(d, "index.json"), "w") as f:
        json.dump(idx, f, indent=2)
        f.write("\n")
    print("wrote index.json")

if __name__ == "__main__":
    validate()
    emit_header()
    emit_json()
