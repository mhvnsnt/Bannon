#!/usr/bin/env python3
"""Build locomotive_moveset.json — LOCOMOTIVE (Matt Bloom, Albert 1999)
real moveset from No Mercy (primary) + 2K26 pooled library (gap-fillers only).

Fill values are SOURCE-BANK clip identifiers:
  - NM moves: NOMERCY_ANIM_<fid> (western-heart NPY bank, convertible via
    tools/aki/aki_to_bannon.py; 0/98 converted to Bannon AKI_ clips yet)
  - 2K26 moves: library_id (2k26-moves.json; move_id -> clip file via
    move-clip-linkage.json; file-known, extraction pending)
Every name is validated against the source tables; the script fails loudly
on any miss so no name is ever mistyped or invented.
"""
import json, os, sys

WD = os.path.expanduser("~/workspace/bannon-locomotive-perfected/moveset")
AKI = os.path.expanduser("~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five")
LIB2K = os.path.expanduser("~/workspace/bannon-2k26-movesets/out/library")
CLINK = os.path.expanduser("~/workspace/bannon-2k26-clip-link")

# ---------------------------------------------------------------- sources
nm_rows = json.load(open(f"{WD}/_nm_resolved.json"))
NM = {r["display_name"]: r for r in nm_rows}

lib2k = json.load(open(f"{LIB2K}/2k26-moves.json"))["moves"]
BY2K = {}
for rec in lib2k:
    if rec.get("display_name"):
        BY2K.setdefault(rec["display_name"], rec)
link = json.load(open(f"{CLINK}/move-clip-linkage.json"))

TWO_K = {
    # name -> (role note)
    "Sit-Out Powerbomb 1": "Baldo Bomb modern equivalent (Albert's real-life finisher; no Baldo Bomb in 2K26 library, no powerbomb in either AKI set)",
    "School Boy 1": "leverage pin (AKI has no pin moves)",
    "School Boy 3": "leverage pin (AKI has no pin moves)",
    "2K26 Small Package Hold": "leverage pin (AKI has no pin moves)",
}
for name in TWO_K:
    assert name in BY2K, f"2K26 move missing from library: {name}"
    mid = str(BY2K[name]["source"]["move_id"])
    assert mid in link, f"2K26 move missing from clip linkage: {name} ({mid})"

def clip_of(name):
    """Source-bank clip identifier for a move display name."""
    if name in NM:
        return NM[name]["clip_value"]
    if name in TWO_K:
        return BY2K[name]["library_id"]
    raise KeyError(f"UNKNOWN MOVE (not NM, not 2K26 gap-filler): {name!r}")

def prov_curated(slot, name):
    """Provenance record for a curated-109 slot."""
    if name in NM:
        r = NM[name]
        return {"move": name, "clip": r["clip_value"],
                "source": "no_mercy", "source_game": "WWF No Mercy (N64, 2000)",
                "anim_file_id": r["anim_file_id"], "anim_id": r["anim_id"],
                "frames": r["frames"], "damage": r["damage"],
                "categories": r["categories"],
                "clip_status": "linked (NPY in western-heart bank; Bannon conversion pending)"}
    r = BY2K[name]
    mid = str(r["source"]["move_id"])
    e = link[mid]
    return {"move": name, "clip": r["library_id"],
            "source": "2k26", "source_game": "WWE 2K26 v1.06 (FitGirl)",
            "library_id": r["library_id"], "move_id": r["source"]["move_id"],
            "record_index": r["source"]["record_index"],
            "clip_file": e.get("clip_file"),
            "clip_status": f"2K26 {e.get('status')} (clip file in CAK catalog, extraction pending)",
            "note": TWO_K[name]}

# ---------------------------------------------------------------- curated 109
# One move per slot (first-fit curated view, same rule as the 2K26 build).
CURATED = {
    "stand_light_neutral": "Chop 03",
    "stand_light_up": "No Mercy Elbow Strike",
    "stand_light_down": "No Mercy Front Kick 01",
    "stand_light_left": "No Mercy Front Kick 05",
    "stand_light_right": "No Mercy Stomp 2",
    "stand_heavy_neutral": "Pimp Lariat",
    "stand_heavy_up": "Backhand Blow 02",
    "stand_heavy_down": "Spinning Wheel Kick 02",
    "stand_heavy_left": "No Mercy Jumping Front Dropkick",
    "stand_heavy_right": "No Mercy Throat Thrust 01",
    "run_strike": "No Mercy Clothesline L 02",
    "run_grapple": "No Mercy Swinging Neck Breaker",
    "grapple_front_light": "No Mercy Scoop Slam",
    "grapple_front_heavy": "No Mercy Michinoku Driver",
    "grapple_back_light": "No Mercy Back Rake",
    "grapple_back_heavy": "No Mercy Sideslam",
    "rear_strike": None,
    "carry_powerbomb": None,
    "carry_cradle": None,
    "carry_firemans": None,
    "carry_shoulder": None,
    "carry_throw": None,
    "carry_slam": None,
    "foot_catch": None,
    "leverage_pin_1": "School Boy 1",
    "leverage_pin_2": "School Boy 3",
    "leverage_pin_3": "2K26 Small Package Hold",
    "ground_up_strike": "Stomp 01 2",
    "ground_up_grapple_light": "No Mercy Choke Hold",
    "ground_up_grapple_heavy": None,
    "ground_up_deadlift": None,
    "ground_up_submission": "No Mercy Figure 4 Leg Lock",
    "ground_down_strike": "No Mercy Elbow Drop 06",
    "ground_down_grapple_light": "No Mercy Rear Naked Choke /Delay",
    "ground_down_grapple_heavy": None,
    "ground_down_deadlift": None,
    "ground_down_submission": "No Mercy Reverse Achilles Lock",
    "ground_seated_strike": "No Mercy Double Axe Handle 2",
    "ground_seated_grapple": "No Mercy Camel Clutch 2",
    "corner_grapple_light": "Multiple Chops",
    "corner_grapple_heavy": "No Mercy Mudhole Stomping",
    "corner_strike": "No Mercy Multiple Clothesline",
    "corner_running": "No Mercy Body Attack",
    "corner_choke": None,
    "corner_avalanche_front": None,
    "corner_avalanche_rear": None,
    "corner_tree_of_woe": None,
    "rope_lean_strike": None,
    "rope_lean_grapple": None,
    "rope_rebound_strike": "No Mercy Running Headbutt",
    "rope_rebound_grapple": "Rock Spinebuster",
    "rope_slingshot": None,
    "whip_normal": None,
    "whip_strong": None,
    "whip_corner": None,
    "whip_rebound_attack": "Powerslam 01",
    "apron_strike_in": None,
    "apron_grapple_in": None,
    "apron_strike_out": "No Mercy Middle Kick",
    "apron_suplex_out": None,
    "apron_drag": "No Mercy Club to Chest",
    "sig_1": "No Mercy Michinoku Driver",
    "sig_2": "No Mercy Double Arm DDT",
    "sig_3": "No Mercy Knee Smash",
    "sig_4": "No Mercy Front Face Pancake",
    "sig_5": "Rock Spinebuster",
    "fin_1": "Sit-Out Powerbomb 1",
    "fin_2": "Tiger Suplex '85 Pin",
    "fin_3": "No Mercy Diving Moonsault",
    "fin_4": None,
    "fin_5": None,
    "super_finisher": None,
    "dive_top_standing": "No Mercy Diving Moonsault",
    "dive_top_grounded": "No Mercy Diving Elbow 3",
    "dive_middle_rope": None,
    "dive_outside": "No Mercy Asai Moonsault",
    "dive_barricade": None,
    "spring_standing": None,
    "spring_running": None,
    "spring_corner": None,
    "spring_outside": None,
    "hold_stand_sub_1": "No Mercy Guillotine Choke",
    "hold_stand_sub_2": None,
    "hold_ground_sub_1": "No Mercy Sleeper Hold 3",
    "hold_ground_sub_2": "No Mercy Rear Naked Choke /Delay",
    "hold_working_1": "No Mercy Choke Hold",
    "hold_working_2": None,
    "hold_limb_arm": "No Mercy Arm Breaker",
    "hold_limb_leg": "No Mercy Reverse Achilles Lock",
    "match_ladder": None,
    "match_cage": None,
    "match_table": None,
    "match_weapons": None,
    "match_rumble": None,
    "other_run_strike": "Front Round Dropkick",
    "other_run_grapple": "No Mercy Bulldog 2",
    "other_comeback": "No Mercy Jumping Side Hook Kick",
    "other_show_1": "Pimp Lariat",
    "other_show_2": None,
    "other_dirty_1": "No Mercy Back Rake",
    "other_dirty_2": None,
    "other_drag_attack": "No Mercy Stomp 3",
    "pre_taunt": "No Mercy Taunt 001 3",
    "pre_attack": None,
    "pre_pose": "Taunt 091",
    "taunt_crowd": "No Mercy Taunt 001 4",
    "taunt_opponent": "No Mercy Taunt 001 6",
    "taunt_wakeup": "No Mercy Taunt 008",
    "taunt_favorite": "No Mercy Taunt 019",
}
assert len(CURATED) == 109, f"curated slots: {len(CURATED)} != 109"

UNFILLED_109_REASONS = {
    "rear_strike": "No rear strike in Albert's No Mercy set (his rear game is all grapples); no principled 2K26 pick.",
    "carry_powerbomb": "AKI has no carry-position system; no powerbomb carry in either AKI set.",
    "carry_cradle": "AKI has no carry-position system; no cradle carry in either AKI set.",
    "carry_firemans": "AKI has no carry-position system; no fireman's carry in either AKI set.",
    "carry_shoulder": "AKI has no carry-position system; no shoulder carry in either AKI set.",
    "carry_throw": "AKI has no carry-position system; no carry throw in either AKI set.",
    "carry_slam": "AKI has no carry-position system; no carry slam in either AKI set.",
    "foot_catch": "No foot-catch move in Albert's No Mercy set (his kick counters are reversals, not catches).",
    "ground_up_grapple_heavy": "No heavy face-up ground grapple in his set (face-up ground game is Choke Hold + Figure 4 + strikes).",
    "ground_up_deadlift": "No deadlift move in either AKI set.",
    "ground_down_grapple_heavy": "No heavy face-down ground grapple in his set (face-down ground game is Rear Naked Choke + Reverse Achilles Lock + strikes).",
    "ground_down_deadlift": "No deadlift move in either AKI set.",
    "corner_choke": "No dirty corner choke in either AKI set.",
    "corner_avalanche_front": "No avalanche (top-rope throw) in either AKI set.",
    "corner_avalanche_rear": "No avalanche (top-rope throw) in either AKI set.",
    "corner_tree_of_woe": "No tree-of-woe move in either AKI set.",
    "rope_lean_strike": "No rope-lean strike in either AKI set (his rope game is rebound/whip, not leaning).",
    "rope_lean_grapple": "No rope-lean grapple in either AKI set.",
    "rope_slingshot": "No slingshot move in either AKI set.",
    "whip_normal": "The whip throw itself is a system action, not a moveset move in AKI; engine default whip applies.",
    "whip_strong": "The whip throw itself is a system action, not a moveset move in AKI; engine default whip applies.",
    "whip_corner": "The whip throw itself is a system action, not a moveset move in AKI; engine default whip applies.",
    "apron_strike_in": "No from-ring strike vs an apron opponent in either AKI set (his apron strikes are all from the apron).",
    "apron_grapple_in": "No from-ring grapple vs an apron opponent in either AKI set (his apron grapples are all from the apron).",
    "apron_suplex_out": "No apron-to-floor suplex in either AKI set.",
    "fin_4": "No fourth finisher-grade move in his set; not padding with non-finishers.",
    "fin_5": "No fifth finisher-grade move in his set; not padding with non-finishers.",
    "super_finisher": "No super-finisher (3-stock, setup-specific) move in his set.",
    "dive_middle_rope": "No middle-rope dive in either AKI set.",
    "dive_barricade": "No barricade dive in either AKI set.",
    "spring_standing": "No springboard moves in either AKI set (Albert does not springboard).",
    "spring_running": "No springboard moves in either AKI set (Albert does not springboard).",
    "spring_corner": "No springboard moves in either AKI set (Albert does not springboard).",
    "spring_outside": "No springboard moves in either AKI set (Albert does not springboard).",
    "hold_stand_sub_2": "Only one standing submission (Guillotine Choke) in his set.",
    "hold_working_2": "Only one working hold assigned (Choke Hold); not duplicating further.",
    "match_ladder": "No ladder-match move in either AKI set.",
    "match_cage": "No cage-match move in either AKI set.",
    "match_table": "No table-match move in either AKI set.",
    "match_weapons": "No weapon move in either AKI set.",
    "match_rumble": "No rumble-specific move in either AKI set (eliminations use his throw/clothesline in the 439 view).",
    "other_show_2": "Only one showmanship move assigned (Pimp Lariat); no second showy move in his set.",
    "other_dirty_2": "Only one dirty move in his set (Back Rake); no second dirty move (WM2000 Low Blow / Eye Rake are clip-gap, unusable).",
    "pre_attack": "No distinct pre-match attack in either AKI set.",
}
assert set(UNFILLED_109_REASONS) == {k for k, v in CURATED.items() if v is None}, \
    "unfilled-109 reasons must cover exactly the None slots"

# ---------------------------------------------------------------- fill 439
# Lists of move display names per fill slot. Single-move slots serialize as a
# plain string (fill convention); multi-move slots as lists.
FILL = {
    "ST_F_LIGHT": ["Chop 03", "No Mercy Elbow Strike", "No Mercy Front Kick 01",
                   "No Mercy Front Kick 05", "No Mercy Stomp 2"],
    "ST_F_HEAVY": ["Backhand Blow 02", "No Mercy Jumping Front Dropkick",
                   "No Mercy Throat Thrust 01", "Pimp Lariat", "Spinning Wheel Kick 02"],
    "ST_F_LGRAP": ["Head Butt 02", "No Mercy Club to Neck", "No Mercy Overhand Punch",
                   "No Mercy Scoop Slam", "No Mercy Drop Suplex 02", "No Mercy Gordbuster 02",
                   "No Mercy Hip Toss", "No Mercy Piledriver 01", "No Mercy Piledriver 03",
                   "No Mercy Rib Breaker", "No Mercy Stall Suplex"],
    "ST_F_HGRAP": ["No Mercy Double Arm DDT", "No Mercy Falling Neck Breaker 2",
                   "No Mercy Front Face Pancake", "No Mercy Guillotine Choke",
                   "No Mercy Knee Smash", "No Mercy Michinoku Driver"],
    "ST_F_RUN_L": ["Front Round Dropkick", "No Mercy Running Headbutt"],
    "ST_F_RUN_H": ["No Mercy Clothesline L 02"],
    "ST_F_RUN_G": ["No Mercy Swinging Neck Breaker"],
    "ST_R_LGRAP": ["No Mercy Atomic Drop", "No Mercy Back Drop", "No Mercy Back Rake",
                   "No Mercy Sideslam"],
    "ST_R_HGRAP": ["Tiger Suplex '85 Pin"],
    "ST_R_WAIST": ["No Mercy Atomic Drop", "No Mercy Back Drop", "No Mercy Sideslam"],
    "ST_R_RUN_G": ["No Mercy Bulldog 2"],
    "FC_REV": ["No Mercy Back Kick Sweep Counter", "No Mercy Elbow Crush Counter",
              "No Mercy Unnamed Move 0x3C5E"],
    "CT_COUNTER_STRK": ["Strong Attack [B]", "No Mercy Front Special Grapple",
                        "No Mercy Boot to Face"],
    "CT_COUNTER_GRAP": ["No Mercy Counter Back Flip", "No Mercy Counter Grapple",
                        "Special Back Grapple"],
    "CT_COUNTER_REAR": ["No Mercy Super Back Drop"],
    "PN_RU_SMALLPKG": ["2K26 Small Package Hold"],
    "PN_RR_SCHOOLBOY": ["School Boy 1", "School Boy 3"],
    "GS_UP_ATK": ["Stomp 01 2", "No Mercy Elbow Drop 06"],
    "GS_UP_GRAP": ["No Mercy Choke Hold"],
    "GS_SD_ATK": ["Stomp 01 2"],
    "GS_LO_ATK": ["No Mercy Stomp"],
    "GS_LO_GRAP": ["No Mercy Figure 4 Leg Lock"],
    "GS_RUN": ["No Mercy Elbow Drop 01 2", "No Mercy Stomp", "No Mercy Stomp 3"],
    "GP_UP_ATK": ["No Mercy Elbow Drop 06"],
    "GP_UP_GRAP": ["No Mercy Rear Naked Choke /Delay"],
    "GP_SD_ATK": ["Stomp 01 2"],
    "GP_LO_ATK": ["No Mercy Stomp"],
    "GP_LO_GRAP": ["No Mercy Reverse Achilles Lock"],
    "GT_F_HEAVY": ["No Mercy Jumping Punch", "No Mercy Double Axe Handle 2"],
    "GT_F_GRAP": ["No Mercy Camel Clutch 2", "No Mercy Sleeper Hold 3"],
    "CN_F_LIGHT": ["Multiple Chops", "Flury"],
    "CN_F_HEAVY": ["No Mercy Thump 2", "No Mercy Multiple Clothesline"],
    "CN_F_HGRAP": ["No Mercy Mudhole Stomping", "No Mercy Rack Em Up"],
    "CN_F_RUN_H": ["No Mercy Body Attack"],
    "CN_F_MOUNT": ["Multiple Chops"],
    "CN_R_HEAVY": ["No Mercy Forearm Smash 3"],
    "CN_R_HGRAP": ["No Mercy Forearm Smash 3"],
    "IW_ACTION": ["Powerslam 01", "Rock Spinebuster"],
    "IW_R_LIGHT": ["Front Round Dropkick"],
    "IW_R_HEAVY": ["No Mercy Clothesline L 02"],
    "IW_R_GRAP": ["Back Toss 01", "No Mercy Double Handed Choke Lift",
                  "No Mercy Samoan Drop 02", "Powerslam 01"],
    "IW_R_DUCK": ["No Mercy Cartwheel"],
    "AP_TR_HEAVY": ["No Mercy Middle Kick"],
    "AP_TR_GRAP": ["No Mercy Arm Breaker", "No Mercy Guillotine"],
    "AP_RS_STAND": ["No Mercy Strong Kick"],
    "AP_RS_SUP": ["No Mercy Asai Moonsault"],
    "AP_DRAG": ["No Mercy Club to Chest"],
    "DV_TR_L": ["No Mercy Diving Elbow 3"],
    "DV_TR_H": ["No Mercy Diving Moonsault"],
    "DV_TR_H_SUP": ["No Mercy Diving Elbow 3"],
    "DV_TR_OUT": ["No Mercy Asai Moonsault"],
    "DV_TH_SUICIDE": ["No Mercy Baseball Slide"],
    "SUB_STAND": ["No Mercy Guillotine Choke"],
    "SUB_UPPER": ["No Mercy Choke Hold"],
    "SUB_LOWER": ["No Mercy Figure 4 Leg Lock"],
    "SUB_PRONE": ["No Mercy Rear Naked Choke /Delay"],
    "SUB_REST": ["No Mercy Choke Hold", "No Mercy Camel Clutch 2"],
    "SUB_T_ARM": ["No Mercy Arm Breaker"],
    "SUB_T_LEG": ["No Mercy Figure 4 Leg Lock", "No Mercy Reverse Achilles Lock"],
    "SUB_T_NECK": ["No Mercy Guillotine Choke", "No Mercy Sleeper Hold 3"],
    "SUB_T_BACK": ["No Mercy Camel Clutch 2"],
    "SIG_RING": ["No Mercy Michinoku Driver", "No Mercy Double Arm DDT",
                 "No Mercy Knee Smash", "No Mercy Front Face Pancake", "Rock Spinebuster"],
    "SIG_SIDE": ["No Mercy Asai Moonsault", "No Mercy Baseball Slide"],
    "SIG_CORNER": ["No Mercy Mudhole Stomping", "No Mercy Rack Em Up"],
    "SIG_TOP": ["No Mercy Diving Moonsault", "No Mercy Diving Elbow 3"],
    "FIN_RING": ["Sit-Out Powerbomb 1", "Tiger Suplex '85 Pin"],
    "FIN_TAG": ["No Mercy Doomsday Device", "Dudley Death Drop(3D)"],
    "FIN_TOP": ["No Mercy Diving Moonsault"],
    "MT_TAG_ATK": ["Dudley Death Drop(3D)", "No Mercy Double Face Crusher",
                   "No Mercy Double Piledriver"],
    "MT_TAG_FIN": ["No Mercy Doomsday Device"],
    "MT_DOUBLE": ["Dudley Death Drop(3D)", "No Mercy Double Face Crusher",
                  "No Mercy Double Piledriver", "No Mercy Doomsday Device"],
    "OA_COMEBACK": ["No Mercy Jumping Side Hook Kick"],
    "PM_WARMUP": ["No Mercy Taunt 001 3", "Taunt 091", "Taunt 152"],
    "PM_STAREDOWN": ["No Mercy Taunt 008", "No Mercy Taunt 019"],
    "BS_WALK": ["GENERIC 01"],
    "BS_DODGE": ["No Mercy Cartwheel"],
    "BS_WIN": ["Taunt 161", "No Mercy Taunt 019"],
    "BS_CELEBRATE": ["Taunt 152", "No Mercy Taunt 001 6"],
    "TC_STAND": ["No Mercy Taunt 001 3", "No Mercy Taunt 001 4",
                 "No Mercy Taunt 001 6", "No Mercy Taunt 008"],
    "TC_CORNER": ["Taunt 091", "Taunt 152"],
    "TO_STAND": ["No Mercy Taunt 019", "Taunt 161"],
    "TW_RING": ["No Mercy Taunt 008"],
    "TS_SIG": ["No Mercy Taunt 001 3"],
    "TS_FIN": ["Taunt 091"],
    "TS_MOCK": ["No Mercy Taunt 001 6"],
    "DF_ROLL": ["No Mercy Cartwheel"],
    "DF_BRK_L": ["Strong Attack [B]"],
    "DF_BRK_H": ["No Mercy Front Special Grapple"],
    "DF_BRK_GRAP": ["No Mercy Counter Grapple", "No Mercy Counter Back Flip"],
    "DF_PARRY": ["No Mercy Elbow Crush Counter", "No Mercy Back Kick Sweep Counter"],
    "GG_CORN_STRK": ["Multiple Chops", "No Mercy Thump 2"],
    "GG_CORN_GRAP": ["No Mercy Mudhole Stomping", "No Mercy Rack Em Up"],
    "GG_BENT_STRK": ["No Mercy Throat Thrust 01", "Backhand Blow 02"],
    "GG_BENT_GRAP": ["No Mercy Front Face Pancake", "No Mercy Double Arm DDT",
                     "No Mercy Falling Neck Breaker 2"],
    "GG_STUN_STRK": ["Pimp Lariat", "Spinning Wheel Kick 02"],
    "GG_STUN_GRAP": ["No Mercy Knee Smash", "No Mercy Guillotine Choke"],
    "GG_STUN_FIN": ["Tiger Suplex '85 Pin"],
    "RS_F_LIGHT": ["Chop 03", "No Mercy Elbow Strike"],
    "RS_F_HEAVY": ["Pimp Lariat", "Backhand Blow 02"],
    "RS_F_TIEUP": ["No Mercy Scoop Slam", "No Mercy Hip Toss",
                   "No Mercy Drop Suplex 02", "No Mercy Stall Suplex"],
    "RS_R_TIEUP": ["No Mercy Atomic Drop", "No Mercy Back Drop",
                   "No Mercy Sideslam", "No Mercy Back Rake"],
    "RS_F_SUB": ["No Mercy Guillotine Choke", "No Mercy Choke Hold"],
    "RS_G_STRK": ["Stomp 01 2", "No Mercy Elbow Drop 06"],
    "RS_G_GRAP": ["No Mercy Figure 4 Leg Lock", "No Mercy Choke Hold"],
    "TG_DOUBLE": ["Dudley Death Drop(3D)", "No Mercy Double Face Crusher",
                  "No Mercy Double Piledriver", "No Mercy Doomsday Device"],
    "TG_SAVE": ["No Mercy Pinning Reversal"],
    "TG_FIN_STAND": ["No Mercy Doomsday Device", "Dudley Death Drop(3D)"],
    "RB_ELIM_GRAP": ["Back Toss 01"],
    "RB_ELIM_STRK": ["No Mercy Clothesline L 02"],
    "PN_LV_COUNTER": [],  # placeholder removed below
}
del FILL["PN_LV_COUNTER"]

# validate every fill slot id against the schema + every move name
schema = json.load(open(f"{WD}/moveset_schema.json"))
schema_slots = {}
for c in schema["cats"]:
    for g in c["groups"]:
        for s in g["slots"]:
            schema_slots[s["id"]] = s
for slot in FILL:
    assert slot in schema_slots, f"fill slot not in schema: {slot}"
for slot, names in FILL.items():
    assert names, f"empty fill slot: {slot}"
    for n in names:
        clip_of(n)  # raises on unknown name
for slot, name in CURATED.items():
    if name is not None:
        clip_of(name)

print(f"fill slots filled: {len(FILL)}")
print(f"fill assignments: {sum(len(v) for v in FILL.values())}")
print(f"curated filled: {sum(1 for v in CURATED.values() if v)} / 109")

# distinct moves used
used = set()
for names in FILL.values():
    used.update(names)
for name in CURATED.values():
    if name:
        used.add(name)
nm_used = sorted(n for n in used if n in NM)
k2_used = sorted(n for n in used if n in TWO_K)
unused_nm = sorted(set(NM) - set(used))
print(f"distinct moves used: {len(used)} (NM {len(nm_used)}, 2K26 {len(k2_used)})")
print(f"NM moves NOT used anywhere: {len(unused_nm)}: {unused_nm}")
json.dump({"used": sorted(used), "unused_nm": unused_nm},
          open(f"{WD}/_usage.json", "w"), indent=1)
