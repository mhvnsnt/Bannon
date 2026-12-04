#!/usr/bin/env python3
"""Assemble locomotive_moveset.json + SOURCES.md from build_part1 tables."""
import json, os, sys
sys.path.insert(0, os.path.expanduser("~/workspace/bannon-locomotive-perfected/moveset"))
import build_part1 as P  # noqa: E402  (runs validation + prints counts)

WD = P.WD
NM, BY2K, link, TWO_K = P.NM, P.BY2K, P.link, P.TWO_K
CURATED, FILL = P.CURATED, P.FILL

schema = json.load(open(f"{WD}/moveset_schema.json"))
schema_slots = {}
schema_cat = {}
for c in schema["cats"]:
    for g in c["groups"]:
        for s in g["slots"]:
            schema_slots[s["id"]] = s
            schema_cat[s["id"]] = (c["id"], g["label"], s["label"])

# ------------------------------------------------------- unfilled-439 reasons
EXACT_439 = {
    "ST_F_COMBO": "No combo-chain data in AKI (No Mercy has no 2K-style combos).",
    "ST_F_ENDER_SQ": "No combo-ender data in AKI.",
    "ST_F_ENDER_X": "No combo-ender data in AKI.",
    "ST_F_ENDER_O": "No combo-ender data in AKI.",
    "ST_F_CHAIN": "No chain-wrestling sequence in either AKI set.",
    "ST_F_STRUGGLE": "No collar-and-elbow struggle move in either AKI set.",
    "ST_R_HEAVY": "No rear strike in his No Mercy set.",
    "ST_R_RUN_L": "No running rear strike in his set (his running attacks are vs a front opponent).",
    "ST_R_RUN_H": "No running rear strike in his set (his running attacks are vs a front opponent).",
    "FC_LIGHT": "No foot-catch light attack in his set.",
    "FC_HEAVY": "No foot-catch heavy attack in his set.",
    "FC_SUB": "No foot-catch submission in his set.",
    "FC_SPIN": "No foot-catch spin-out in his set.",
    "CT_CATCH_DIVE": "No catch-a-diver move in either AKI set.",
    "CT_CATCH_RUN": "No catch-a-runner move in either AKI set.",
    "GS_UP_LIMB": "No limb-targeting ground attack in his set.",
    "GS_SD_LIMB": "No limb-targeting ground attack in his set.",
    "GS_LO_LIMB": "No limb-targeting ground attack in his set.",
    "GP_UP_LIMB": "No limb-targeting ground attack in his set.",
    "GP_SD_LIMB": "No limb-targeting ground attack in his set.",
    "GP_LO_LIMB": "No limb-targeting ground attack in his set.",
    "GS_SD_GRAP": "No side ground grapple distinguished in his set (his ground grapples are upper/lower body).",
    "GP_SD_GRAP": "No side ground grapple distinguished in his set (his ground grapples are upper/lower body).",
    "GS_MOUNT": "No mounted strikes in his set.",
    "GP_TURN": "No turn-them-over move in his set.",
    "GT_F_RUN": "No running attack vs a seated opponent in his set.",
    "GT_R_HEAVY": "No rear seated attack in his set.",
    "GT_R_GRAP": "No rear seated grapple in his set.",
    "GC_VS_GROUND": "No corner-vs-grounded attack in his set.",
    "CN_F_RUN_L": "No light running corner attack (his running corner attack is the heavy Body Attack).",
    "CN_F_RUN_G": "No running corner grapple in his set.",
    "CN_R_RUN": "No running rear-corner attack in his set.",
    "CN_R_LIGHT": "No light rear-corner attack in his set (his only rear-corner move is the heavy Forearm Smash 3).",
    "CN_TF_HEAVY": "No top-rope-stunned (avalanche) move in either AKI set.",
    "CN_TF_GRAP": "No top-rope-stunned (avalanche) move in either AKI set.",
    "CN_TR_HEAVY": "No top-rope-stunned (avalanche) move in either AKI set.",
    "CN_TR_GRAP": "No top-rope-stunned (avalanche) move in either AKI set.",
    "CN_S_HEAVY": "No seated-corner attack in his set.",
    "CN_S_GRAP": "No seated-corner grapple in his set.",
    "CN_S_RUN": "No seated-corner running attack in his set.",
    "CN_TW_HEAVY": "No tree-of-woe move in either AKI set.",
    "CN_TW_RUN": "No tree-of-woe move in either AKI set.",
    "CN_EX_EXPOSE": "No exposed-buckle move in his set.",
    "CN_EX_RAM": "No exposed-buckle ram in his set.",
    "IW_P_LIGHT": "No pullback move in his set.",
    "IW_P_HEAVY": "No pullback move in his set.",
    "IW_H_CORNER": "The whip throw itself is a system action, not a moveset move in AKI.",
    "IW_H_STEPS": "The whip throw itself is a system action, not a moveset move in AKI.",
    "IW_H_BARR": "The whip throw itself is a system action, not a moveset move in AKI.",
    "AP_FR_HEAVY": "No from-ring attack vs an apron opponent (his apron moves are all from the apron).",
    "AP_FR_HGRAP": "No from-ring grapple vs an apron opponent (his apron grapples are all from the apron).",
    "AP_FR_GRAP": "No from-ring grapple vs an apron opponent (his apron grapples are all from the apron).",
    "AP_FR_REAR": "No from-ring rear grapple vs an apron opponent in his set.",
    "AP_UNDER_GET": "No under-ring move in his set.",
    "AP_UNDER_PULL": "No under-ring move in his set.",
    "DV_TR_L_SUP": "No light top-rope dive vs a supine opponent in his set.",
    "DV_TH_TOPE": "No tope (through-ropes dive) in his set — his through-ropes dive is the Baseball Slide (DV_TH_SUICIDE).",
    "DV_TH_TOPCON": "No tope con hilo in his set.",
    "SUB_REAR": "No standing rear submission (his Rear Naked Choke is the ground version).",
    "SUB_FOOT": "No foot-catch submission in his set.",
    "SUB_SIDE": "No side ground submission distinguished in his set.",
    "SUB_ROPE": "No rope-break hold in his set.",
    "SIG_GROUND": "No ground signature in his set.",
    "FIN_SIDE": "No ringside finisher in his set.",
    "FIN_LADDER": "No ladder finisher in his set.",
    "FIN_TABLE": "No table finisher in his set.",
    "FIN_RUMBLE": "No rumble finisher in his set.",
    "FIN_SUB": "No submission finisher (his holds are not finisher-grade).",
    "FIN_1V2": "No 1v2 finisher in his set.",
    "FIN_CATCH": "No catching finisher in his set.",
    "FIN_LEDGE": "No ledge finisher in his set.",
    "FIN_CELL": "No cell-wall finisher in his set.",
    "MT_MIX_ATK": "No mixed-tag-specific moves in his set.",
    "MT_MIX_FIN": "No mixed-tag-specific finishers in his set.",
    "MT_TAG_LIFT": "No assisted-lift tag move in his set.",
    "MT_TAG_HOTTAG": "No hot-tag sequence in his set.",
    "OA_CHOKE": "No dirty choke (his Choke Hold is a legal ground grapple, not a dirty choke).",
    "OA_LOWBLOW": "No low blow in his No Mercy set (WM2000 has one but it is clip-gap — no WM2000 NPY bank).",
    "OA_EYE": "No eye rake in his No Mercy set (WM2000 Eye Rake on Ropes is clip-gap).",
    "OA_FREEZE": "No freeze sequence in his set.",
    "OA_HULK": "No second-wind (hulk-up) sequence in his set.",
    "PM_TITLE_C": "No title-match-specific warmup in his set.",
    "PM_TITLE_X": "No title-match-specific warmup in his set.",
    "PM_LOCKUP": "No opening lock-up move in his set.",
    "BS_STANCE": "AMBIGUOUS — 8 Waiting Stance anims in his set, none identified as the fighting stance vs the taunts; needs the stance slot resolved from moveset file 0x246. Engine default stance applies meanwhile.",
    "BS_IDLE_T": "No taunting-idle anim in his set.",
    "BS_IDLE_H": "No hurt-idle anim in his set.",
    "BS_IDLE_G": "No groggy-idle anim in his set.",
    "BS_IDLE_W": "No winded-idle anim in his set.",
    "BS_RUN": "No running-style anim in his moveset file — system locomotion, engine default.",
    "BS_SPRINT": "No sprint-style anim in his moveset file — system locomotion, engine default.",
    "BS_STRAFE": "No strafe/circle anim in his moveset file — system locomotion, engine default.",
    "BS_BACK": "No backpedal anim in his moveset file — system locomotion, engine default.",
    "BS_HURT_WALK": "No injured-walk anim in his moveset file — system locomotion, engine default.",
    "BS_CRAWL": "No crawl anim in his moveset file — system locomotion, engine default.",
    "BS_RING_IN": "Ring entry is system animation, not in his moveset file — engine default.",
    "BS_RING_OUT": "Ring exit is system animation, not in his moveset file — engine default.",
    "BS_ROLL_IN": "Roll-in is system animation, not in his moveset file — engine default.",
    "BS_SLIDE_OUT": "Slide-out is system animation, not in his moveset file — engine default.",
    "BS_CLIMB": "Top-rope climb is system animation, not in his moveset file — engine default.",
    "BS_APRON_UP": "Climb-to-apron is system animation, not in his moveset file — engine default.",
    "BS_GU_BASE": "No get-up anim in his moveset file — engine default get-ups apply.",
    "BS_GU_KIP": "No kip-up anim in his moveset file — engine default get-ups apply.",
    "BS_GU_HAND": "No handspring get-up in his moveset file — engine default get-ups apply.",
    "BS_GU_ZOMBIE": "No sit-up (zombie) get-up in his moveset file — engine default get-ups apply.",
    "BS_GU_ROPE": "No rope-assisted get-up in his moveset file — engine default get-ups apply.",
    "BS_GU_CORNER": "No corner crawl-up in his moveset file — engine default get-ups apply.",
    "BS_GU_SLOW": "No groggy get-up in his moveset file — engine default get-ups apply.",
    "BS_GU_KNEE": "No to-one-knee get-up in his moveset file — engine default get-ups apply.",
    "BS_GU_ROLL": "No roll-away get-up in his moveset file — engine default get-ups apply.",
    "BS_GU_INSTANT": "No instant-recovery anim in his moveset file — engine default get-ups apply.",
    "BS_SELL_L": "No light sell/reaction anim in his moveset file — engine default reactions apply.",
    "BS_SELL_H": "No heavy sell/reaction anim in his moveset file — engine default reactions apply.",
    "BS_SELL_STUN": "No stagger/stun anim in his moveset file — engine default reactions apply.",
    "BS_SELL_KO": "No knockdown anim in his moveset file — engine default reactions apply.",
    "BS_BLOCK": "No block pose in his set.",
    "BS_LOSE": "No losing pose in his set.",
    "DF_DUCK": "No duck evasion in his set (his evasion is the Cartwheel, in DF_ROLL).",
    "DF_LEAPFROG": "No leapfrog evasion in his set (his evasion is the Cartwheel, in DF_ROLL).",
    "DF_SIDESTEP": "No sidestep evasion in his set (his evasion is the Cartwheel, in DF_ROLL).",
    "DF_BACKSTEP": "No back-step evasion in his set (his evasion is the Cartwheel, in DF_ROLL).",
    "DF_DROPDOWN": "No drop-down evasion in his set (his evasion is the Cartwheel, in DF_ROLL).",
    "DF_BRK_SUB": "No submission breaker in his set.",
    "DF_BLK_HIGH": "No high-block pose in his set.",
    "DF_BLK_LOW": "No low-block pose in his set.",
    "DF_CATCH": "No catch-and-hold in his set.",
    "GG_CORN_SET": "No corner-setup/perch move in his set.",
    "GG_BENT_CARRY": "No bent-over lift-to-carry (no carry system in AKI).",
    "RS_G_PIN": "No floor pin in his set.",
    "TG_CORNER": "No corner tag tandem in his set (his 4 tag moves are standing double-teams).",
    "TG_GROUND": "No vs-grounded double-team in his set.",
    "TG_ASSIST": "No assisted-lift tag move in his set.",
    "TG_LAUNCH": "No launch/catapult tag move in his set.",
    "TG_HOTTAG": "No hot-tag sequence in his set.",
    "TG_ISOLATE": "No isolation sequence in his set.",
    "TG_FIN_CORNER": "No corner tag finisher in his set.",
    "RB_ELIM_TEAM": "No team-elimination move in his set.",
    "RB_SUR_APRON": "No apron-survival defence in his set.",
    "RB_SUR_SKIN": "No skin-of-the-teeth save in his set.",
    "RB_SUR_HANG": "No rope-hang recovery in his set.",
}
PREFIX_439 = [
    ("AI_", "AI tendency slider, not a move — no roster entry fills these."),
    ("CAF_", "Create-A-Finisher part, not a source move — no CAF data for Albert."),
    ("CARRY_", "No carry-position system in AKI; no carry move in either AKI set."),
    ("PN_LATERAL", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_LEG_HOOK", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_DBL_LEG", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_JACKKNIFE", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_GRAPEVINE", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_KNEE", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_ARM_HOOK", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_PRONE", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_FOOT", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_ONE_ARM", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_SEATED", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_PUSHUP", "Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies."),
    ("PN_RU_", "No such front roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26)."),
    ("PN_RR_", "No such rear roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26)."),
    ("PN_LV_", "No such leverage pin in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26)."),
    ("PN_IL_", "No illegal pin move in either AKI set."),
    ("GK_", "No vs-kneeling-opponent moves in AKI (no kneeling situation in his set)."),
    ("RP_", "No rope-lean / middle-rope / tangled move in either AKI set."),
    ("DV_MR_", "No middle-rope dive in either AKI set."),
    ("DV_LG_", "No ledge dive in either AKI set."),
    ("DV_EB_", "No equipment-box dive in either AKI set."),
    ("DV_BR_", "No barricade dive in either AKI set."),
    ("SB_", "No springboard moves in either AKI set (Albert does not springboard)."),
    ("MT_TABLE", "No table-match move in either AKI set."),
    ("MT_LADDER", "No ladder-match move in either AKI set."),
    ("MT_RUMBLE", "No rumble-match move in either AKI set."),
    ("MT_CAGE_", "No cage-match move in either AKI set."),
    ("MT_HIAC_", "No Hell in a Cell move in either AKI set."),
    ("MT_DM_", "No deathmatch move in either AKI set."),
    ("OA_BAR_", "No barricade move in either AKI set."),
    ("OA_STEPS", "No steel-steps move in either AKI set."),
    ("OA_POST", "No ring-post move in either AKI set."),
    ("OA_CROWD", "No into-the-crowd move in either AKI set."),
    ("OA_TABLE_FIN", "No announce-table finisher in either AKI set."),
    ("OA_LEDGE_FIN", "No ledge finisher in either AKI set."),
    ("OA_WEAP_", "No weapon move in either AKI set."),
    ("OA_BITE", "No bite in either AKI set."),
    ("OA_HAIR", "No hair pull in either AKI set."),
    ("OA_REF", "No shove-the-ref move in either AKI set."),
    ("TC_TOP", "No top-rope taunt distinguished in his set (his 8 taunts are standing taunts)."),
    ("TC_MID", "No middle-rope taunt distinguished in his set (his 8 taunts are standing taunts)."),
    ("TC_AP_", "No apron taunt distinguished in his set (his 8 taunts are standing taunts)."),
    ("TO_GROUND", "No taunt-vs-grounded-opponent distinguished in his set."),
    ("TO_CORNER", "No corner taunt-vs-opponent distinguished in his set."),
    ("TO_TOP", "No top-rope taunt distinguished in his set (his 8 taunts are standing taunts)."),
    ("TO_MID", "No middle-rope taunt distinguished in his set (his 8 taunts are standing taunts)."),
    ("TO_AP_", "No apron taunt distinguished in his set (his 8 taunts are standing taunts)."),
    ("TW_CORNER", "No corner wake-up taunt distinguished in his set."),
    ("TW_TOP_", "No top-rope wake-up taunt distinguished in his set."),
    ("TW_MID", "No middle-rope wake-up taunt distinguished in his set."),
    ("TW_AP_", "No apron wake-up taunt distinguished in his set."),
    ("GG_ROPE_", "No rope-groggy move in his set."),
    ("EL_", "No cage / cell-roof / ladder-top / ledge move in either AKI set."),
    ("NC_", "No referee / manager move in his set."),
]
def reason_439(slot):
    if slot in EXACT_439:
        return EXACT_439[slot]
    for prefix, reason in PREFIX_439:
        if slot.startswith(prefix):
            return reason
    return None

unfilled439 = {}
for slot in sorted(schema_slots):
    if slot not in FILL:
        r = reason_439(slot)
        assert r, f"no unfilled reason for slot {slot}"
        unfilled439[slot] = {"label": schema_cat[slot][2],
                             "category": schema_cat[slot][0],
                             "reason": r}
print(f"unfilled 439 slots: {len(unfilled439)} (filled {len(FILL)}, total {len(schema_slots)})")

# ------------------------------------------------------- build the entry
entry = {}
entry["_note"] = (
    "LOCOMOTIVE (Matt Bloom, Albert 1999) — REAL moveset, hand-built from his "
    "WWF No Mercy moveset (ROM file 0x246, 98 moves, all clip-linked) + 4 WWE 2K26 "
    "pooled-library gap-fillers (Baldo Bomb as Sit-Out Powerbomb 1; 3 leverage pins). "
    "WM2000 cross-checked (42 shared / 51 WM2K-only, all WM2K moves clip-gap, NM preferred). "
    "MERGE: replace sets.LOCOMOTIVE in assets/moves/roster_movesets.json with this object "
    "MINUS the _curated109 / _unfilled109 / _unfilled439 / _move_clip_map / _counts sections "
    "(those are this file's documentation, not fill data). VALUES ARE SOURCE-BANK CLIP IDS, "
    "not Bannon runtime clips yet: NOMERCY_ANIM_<fid> = western-heart NPY bank "
    "(convert with tools/aki/aki_to_bannon.py — 0/98 converted so far); 2k26_<library_id> = "
    "2K26 pooled library (clip file known via move-clip-linkage.json, extraction pending). "
    "Do NOT run the clip audit expecting these to resolve until conversion lands. "
    "PR #278 alignment: Bloom has NO 2K26 charId (verified in moveset_2k26_index.json); "
    "LOCOMOTIVE is absent from moveset_priority.json (294 chars) — recommended class "
    "wwe_2k_legacy (WWE person, no 2K26 set in hand, own-game moves first), same as "
    "wildebeest / mokk_gnarly / sam_kennedy. See SOURCES.md for full provenance."
)
entry["_style"] = "POWERHOUSE"
entry["_styleVia"] = "moveset"
entry["_archetype"] = "powerhouse"
entry["_sources"] = ["no_mercy", "2k26"]
entry["_stance"] = "WIDE"
entry["_gait"] = "HEAVY"
entry["_gaitRun"] = "DELIBERATE"
entry["_gaitHurt"] = "DELIBERATE"
entry["_pbMajor"] = "PB_FREEZE"
entry["_pbMajorV"] = "FZ_TAPE"
entry["_pbMinor"] = "PB_OPPORTUNIST"

for slot in sorted(FILL):
    clips = [P.clip_of(n) for n in FILL[slot]]
    entry[slot] = clips[0] if len(clips) == 1 else clips

# curated 109 with provenance
curated_out = {}
for slot in sorted(CURATED):
    name = CURATED[slot]
    curated_out[slot] = P.prov_curated(slot, name) if name else None
entry["_curated109"] = curated_out
entry["_unfilled109"] = {s: P.UNFILLED_109_REASONS[s]
                         for s in sorted(P.UNFILLED_109_REASONS)}
entry["_unfilled439"] = unfilled439

# move_clip_map additions (for assets/moves/move_clip_map.json wiring)
mcm = {}
used = set()
for names in FILL.values():
    used.update(names)
for name in CURATED.values():
    if name:
        used.add(name)
for name in sorted(used):
    if name in NM:
        r = NM[name]
        mcm[name] = {
            "clip": r["clip_value"],
            "source_game": "no_mercy",
            "anim_file_id": r["anim_file_id"],
            "anim_id": r["anim_id"],
            "frames": r["frames"],
            "clip_status": "linked — NPY in western-heart bank (teardown/wwf-no-mercy/animations/clips/anim_%s.npy); convert with tools/aki/aki_to_bannon.py; no Bannon AKI_ clip banked yet" % r["anim_file_id"],
        }
    else:
        r = BY2K[name]
        mid = str(r["source"]["move_id"])
        e = link[mid]
        mcm[name] = {
            "clip": r["library_id"],
            "source_game": "2k26",
            "library_id": r["library_id"],
            "move_id": r["source"]["move_id"],
            "clip_file": e.get("clip_file"),
            "clip_status": "2K26 %s — clip file in CAK catalog, extraction pending (AnimIT)" % e.get("status"),
            "note": TWO_K[name],
        }
entry["_move_clip_map"] = mcm

nm_used = sorted(n for n in used if n in NM)
k2_used = sorted(n for n in used if n in TWO_K)
n_assign = sum(len(v) for v in FILL.values())
entry["_counts"] = {
    "curated_109_filled": sum(1 for v in CURATED.values() if v),
    "curated_109_total": 109,
    "fill_slots_filled": len(FILL),
    "fill_slots_total": 439,
    "fill_move_slots_total": 421,
    "fill_assignments": n_assign,
    "distinct_moves": len(used),
    "distinct_moves_no_mercy": len(nm_used),
    "distinct_moves_2k26": len(k2_used),
    "no_mercy_moves_unused": sorted(set(NM) - set(used)),
    "clip_status": {
        "no_mercy_linked_npy": len(nm_used),
        "no_mercy_banked_bannon_aki_clip": 0,
        "2k26_file_known": len(k2_used),
        "2k26_verified": 0,
    },
}
json.dump(entry, open(f"{WD}/locomotive_moveset.json", "w"), indent=1)
print("wrote locomotive_moveset.json")
print(json.dumps(entry["_counts"], indent=1))
