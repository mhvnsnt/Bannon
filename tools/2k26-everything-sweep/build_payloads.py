#!/usr/bin/env python3
"""Build the 2K26-everything sweep data payloads (JSON registries).

Authored by the 2k26-everything sweep lane (2026-11-20). Derives compact
registries from TEXT sources already in hand:
  - CAK catalog extracts (this workdir, from analyze_catalogs2.py)
  - clip-link lane catalogs (adefs-catalog.json, nonmove-motion-clips.json;
    full files already landed in Bannon PR #169 — this script derives
    SUMMARIES only, it does not copy them)
  - UI catalog (wwe2k26_ui_catalog.json, PR #170)
  - CAW catalog (wwe2k26-caw-catalog.json)
  - models index (models payload index.json)
No .jsfb binary is parsed here. Nothing is invented: fields whose values
live inside unextracted binaries are null with a `pending_file` note.
"""
import json, os, re
from collections import Counter, defaultdict

SWEEP = os.path.expanduser("~/workspace/bannon-2k26-everything/sweep")
PAYLOAD = os.path.join(SWEEP, "payload")
os.makedirs(PAYLOAD, exist_ok=True)

def load_json(p):
    with open(p) as f:
        return json.load(f)

def dump(name, obj):
    p = os.path.join(PAYLOAD, name)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w") as f:
        json.dump(obj, f, indent=1, sort_keys=False)
    print(f"  {name}: {os.path.getsize(p)/1024:.1f} KB")
    return p

def read_extract(name):
    out = []
    with open(os.path.join(SWEEP, name)) as f:
        for line in f:
            if line.startswith("["):
                m = re.match(r"\[(\d+)\] (\S+) \((\d+) B", line.strip())
                if m:
                    out.append((m.group(1), m.group(2), int(m.group(3))))
    return out

META = {
    "source_game": "WWE 2K26 v1.06 (FitGirl)",
    "generated": "2026-11-20",
    "lane": "bannon-2k26-everything/sweep",
    "note": ("Derived from CAK catalogs (6 of 14 CAKs extracted: 00/01/02/03/50/52), "
             "the clip-link lane catalogs (Bannon PR #169), the UI catalog (PR #170), "
             "the CAW catalog, and the models index. No .jsfb binary was parsed here; "
             "values that live inside unextracted binaries are null with pending_file."),
}

# ---------------------------------------------------------------- entrance
adefs = load_json(os.path.expanduser("~/workspace/bannon-2k26-clip-link/adefs-catalog.json"))
motions = {}
for entry in adefs["files"]:
    m = re.search(r"/(\d+)\.adefs$", entry["file"])
    if not m:
        continue
    motion_id = int(m.group(1)) - 1000000
    body = facial = camera = obj = None
    rclips, end_frame, body_events = [], None, None
    for d in entry.get("definitions", []):
        for st in d.get("states", []):
            name = st.get("name", "")
            clips = st.get("clips", [])
            if end_frame is None:
                end_frame = st.get("nodeEndFrame")
            if name.endswith("_0_0_0_0") and "_0_0_1_" not in name:
                body = clips[0] if clips else None
                body_events = st.get("events")
            elif "_0_0_1_P_0" in name:
                facial = clips[0] if clips else None
            elif "_10_0_0_0" in name:
                camera = clips[0] if clips else None
            elif "_12_0_0_0" in name:
                obj = clips[0] if clips else None
            elif re.search(r"_(\d+)_0_0_0$", name):
                # r-clips (ring-side / secondary): state numbers 13..22
                try:
                    num = int(name.split("_")[1])
                    if 13 <= num <= 59 and clips:
                        rclips.append(clips[0])
                except ValueError:
                    pass
    sfx = sorted({a["value"] for a in entry.get("arguments", [])
                  if a.get("value", "").startswith("Play_")})
    # Named wrestler: body clip like 6291_bianca_belair_00_wm
    named = None
    if body:
        mm = re.match(r"\d+_([a-z_]+?)_00_wm$", body)
        if mm and mm.group(1) not in ("a",):
            named = mm.group(1)
    motions[motion_id] = {
        "motion_id": motion_id,
        "adefs": entry["file"].split("/", 1)[1],
        "body_clip": body, "facial_clip": facial, "camera_clip": camera,
        "object_clip": obj, "r_clips": rclips,
        "end_frame": end_frame,
        "seconds": round(end_frame / 60, 1) if end_frame else None,
        "body_events": body_events,
        "sfx": sfx,
        "named": named,
    }
print(f"cae motions: {len(motions)} distinct from {len(adefs['files'])} .adefs files")

nonmove = load_json(os.path.expanduser("~/workspace/bannon-2k26-clip-link/nonmove-motion-clips.json"))
nonmove_summary = []
for k, v in sorted(nonmove.items(), key=lambda kv: int(kv[0])):
    clips = v.get("clips", [])
    frames = [c.get("frames", 0) for c in clips]
    nonmove_summary.append({
        "motion_id": int(k),
        "clip_count": len(clips),
        "frames_total": sum(frames),
        "frames_max": max(frames) if frames else 0,
        "seconds_max": round(max(frames) / 60, 1) if frames else 0,
        "files": sorted({c.get("file", "") for c in clips}),
    })
print(f"nonmove motions: {len(nonmove_summary)}")

# Titantrons: Movies/SS/<charid>_<NAME>_<YEAR>/
ss_files = read_extract("extract_movies_ss.txt")
titantrons = {}
for cak, p, s in ss_files:
    parts = p.split("/")
    if len(parts) < 3:
        continue
    slug = parts[2]
    m = re.match(r"(\d+)_(.+)_(\d{4})$", slug)
    if not m:
        continue
    cid, name, year = int(m.group(1)), m.group(2), int(m.group(3))
    t = titantrons.setdefault(cid, {"char_id": cid, "name": name, "years": [],
                                    "slugs": [], "files": 0})
    if year not in t["years"]:
        t["years"].append(year)
    if slug not in t["slugs"]:
        t["slugs"].append(slug)
    t["files"] += 1
for t in titantrons.values():
    t["years"].sort()
    t["slugs"].sort()
print(f"titantrons: {len(titantrons)} superstars, {len(ss_files)} files")

# LightShow chases: ChaseNNNN.jsfb
ls_files = read_extract("extract_lightshow.txt")
chase_nums = sorted({int(mm.group(1)) for _, p, _ in ls_files
                     if (mm := re.search(r"chase(\d+)\.jsfb", p, re.I))})
chase_files_n = len([1 for _, p, _ in ls_files if "/Chases/" in p])
pp = [p for _, p, _ in ls_files if "/PostProcess/" in p]
scenes = [p for _, p, _ in ls_files if "/Scenes/" in p]

# Particle: superstar FX + fireworks
pt_files = read_extract("extract_particle.txt")
ss_fx = sorted({p.split("/")[2] for _, p, _ in pt_files if p.startswith("Particle/Superstar/")})
fireworks = sorted({p for _, p, _ in pt_files if "firework" in p.lower()})
sparks = sorted({p for _, p, _ in pt_files if "spark" in p.lower()})

entrance = dict(META)
entrance.update({
    "cae_motions": [motions[k] for k in sorted(motions)],
    "cae_motion_count": len(motions),
    "cae_adefs_count": len(adefs["files"]),
    "nonmove_motions": nonmove_summary,
    "nonmove_motion_count": len(nonmove_summary),
    "titantrons": [titantrons[k] for k in sorted(titantrons)],
    "titantron_count": len(titantrons),
    "lightshow": {
        "chases": {"count": len(chase_nums), "files": chase_files_n,
                   "range": [chase_nums[0], chase_nums[-1]] if chase_nums else None,
                   "file_pattern": "LightShow/Chases/ChaseNNNN.jsfb (bakedfile01; 2 lowercase files: chase0000, chase4250)",
                   "note": "Numbered with gaps and clusters (1-265, 1300s-1900s, 2000s, 3000s, 3300s-3400s, 4100-4680, 9993-9999). Chase values (colors/timing) live inside the .jsfb files — not extracted."},
        "postprocess": {"count": len(pp), "files": pp[:10]},
        "scenes": scenes,
        "base": "LightShow/LightShowBase.jsfb",
        "cae_lightshow": "Cutscene/ListData/CAE_LightShow.jsfb",
    },
    "pyro": {
        "superstar_fx_groups": len(ss_fx),
        "superstar_fx_sample": ss_fx[:20],
        "fireworks": fireworks,
        "sparks": sparks,
        "pyro_sfx_data": "bakedfile01/Audio/PyroSFXData.jsfb (12,812 B, catalogued not extracted)",
        "particle_lists": ["Particle/2Kptcllist.jsfb", "Particle/gamejptclconfig.jsfb",
                           "Particle/GameObjects.jsfb"],
    },
    "cae_ui": {
        "screens": "UI/Screens/CAE/CAEScreens.jsfb",
        "flow": "StateMachine/UI/CAEntrance/CaeScreenFlow.jsfb",
        "hud": ["UI/Projects/ingame_HUD/Entrance_Dpad_Controls.jsfb",
                "UI/Projects/ingame_HUD/Entrance_Dpad_Warmup.jsfb"],
        "cutscene_files": "Cutscene/CaeAdvanced/*.jsfb — 8,793 files (catalogued; ~4,400 distinct motions, bf01+bf03 copies)",
    },
    "music": {
        "music_list": "bakedfile01/Audio/MusicList.jsfb (64,392 B, catalogued not extracted)",
        "roster_music": "bakedfile01/Audio/RosterExclusiveMusic.jsfb",
        "playlists": "bakedfile01/Audio/CustomPlaylists.jsfb",
        "note": "Entrance-theme names/assignments need MusicList.jsfb extracted.",
    },
    "full_linkage": "assets/moves/2k26/adefs-catalog.json + nonmove-motion-clips.json (Bannon PR #169)",
})
dump("assets/creation/wwe2k26-entrance-registry.json", entrance)

# ---------------------------------------------------------------- charid names
models_idx = load_json(os.path.expanduser("~/workspace/bannon-2k26-models/payload/assets/models/2k26/index.json"))
model_charids = {}
for slug, c in models_idx["characters"].items():
    for att in (c.get("attires") or {}).values():
        for f in att.get("files", []):
            m = re.search(r"Characters/(\d+)_", f)
            if m:
                model_charids[int(m.group(1))] = slug
charid_names = []
for cid in sorted(set(titantrons) | set(model_charids)):
    t = titantrons.get(cid)
    charid_names.append({
        "char_id": cid,
        "name": t["name"] if t else None,
        "years": t["years"] if t else [],
        "titantron": bool(t),
        "model_slug": model_charids.get(cid),
    })
dump("assets/data/wwe2k26-charid-names.json", dict(META, **{
    "note": ("charId -> name map from Movies/SS titantron slugs + the models-lane "
             "source paths. Closes part of the moveset charId gap (42 names known "
             "before; this file has names for every charId with a titantron). "
             "673 moveset charIds exist; names for the rest need Sdb/ENG.sdb."),
    "count": len(charid_names),
    "with_name": sum(1 for c in charid_names if c["name"]),
    "with_model": sum(1 for c in charid_names if c["model_slug"]),
    "charids": charid_names,
}))
print(f"charid names: {len(charid_names)} ({sum(1 for c in charid_names if c['name'])} named)")

# ---------------------------------------------------------------- championships
belt_files = read_extract("extract_belts.txt")
belts = defaultdict(lambda: Counter())
for _, p, _ in belt_files:
    parts = p.split("/")
    if len(parts) < 2:
        continue
    ext = p.rsplit(".", 1)[-1] if "." in p else ""
    belts[parts[1]][ext] += 1
belt_list = []
for bid in sorted(belts, key=lambda x: int(x) if x.isdigit() else 9999):
    c = belts[bid]
    belt_list.append({
        "belt_id": int(bid) if bid.isdigit() else bid,
        "files": sum(c.values()),
        "mcd": c.get("mcd", 0), "mtls": c.get("mtls", 0), "dds": c.get("dds", 0),
        "mskinfo": c.get("mskinfo", 0), "hkt": c.get("hkt", 0),
        "cacd": c.get("cacd", 0), "jsfb": c.get("jsfb", 0),
        "has_geometry": c.get("mcd", 0) > 0,
    })
logo_cac = read_extract("extract_logo_cac.txt")
logo_groups = Counter()
for _, p, _ in logo_cac:
    parts = p.split("/")
    if len(parts) >= 3:
        logo_groups[parts[2]] += 1
logo_group_list = [{"group": g, "files": n, "est_logos": n // 6,
                    "note": "6 files per logo (design.mskinfo + blur/color/mask/metal/normal .dds)"}
                   for g, n in sorted(logo_groups.items(), key=lambda kv: -kv[1])]
dump("assets/creation/wwe2k26-championship-registry.json", dict(META, **{
    "belts": belt_list,
    "belt_count": len(belt_list),
    "belts_with_geometry": sum(1 for b in belt_list if b["has_geometry"]),
    "belt_files_total": len(belt_files),
    "cacd_count": sum(b["cacd"] for b in belt_list),
    "note_names": ("Belt display names live in Sdb strings / CAC data — NOT in the "
                   "catalogs. Belts are ID-only until ENG.sdb or the .cacd files are "
                   "decoded. Do not guess names from IDs."),
    "logo_groups": logo_group_list,
    "logo_files_total": len(logo_cac),
    "cac_ui": {
        "screens": "UI/Screens/CAC/CAC_Screens.jsfb",
        "state_machines": [
            "StateMachine/UI/CAC/26/ChampionshipModeUIMachine.jsfb",
            "StateMachine/UI/CAC/26/ChampionshipSidePlateAssignModeUIMachine.jsfb",
            "StateMachine/UI/CAC/26/ChampionshipSidePlateModeUIMachine.jsfb",
            "StateMachine/UI/CAC/26/PropsModeEditingUIMachine.jsfb",
            "StateMachine/UI/CAC/CACModelManager.jsfb",
            "StateMachine/UI/CAC/CACThumbnailManager.jsfb",
            "StateMachine/UI/CAC/CustomSideplateThumbnailManager.jsfb",
        ],
        "orion_championships": "UI/Screens/Orion/OrionChampionships_screen.jsfb",
        "cutscene_belt_projects": ["UI/Projects/cutscene_belt", "UI/Projects/cutscene_belt_fontanimation"],
    },
    "cac_data_folders": ["CAC/ (7 files, top level)", "Logo/CAC/ (4,232 files)"],
    "gmmode_belts": "GMMode/BeltsData.jsfb (1,108 B, bakedfile01)",
    "mitb": {
        "screens": "UI/Screens/CAMITB/CAMITB_Screens.jsfb",
        "state_machines": ["StateMachine/UI/CAMITB/26/MITBModeUIMachine.jsfb",
                           "StateMachine/UI/CAMITB/CAMITBThumbnailManager.jsfb"],
        "data_folder": "MITB/ (2 files, top level)",
        "hud": "UI/Projects/ingame_HUD/MITB_CashIn_Notification_Layout.jsfb",
    },
}))
print(f"belts: {len(belt_list)}, logo groups: {len(logo_group_list)}")

# ---------------------------------------------------------------- match types
mc = read_extract("extract_matchcreator.txt")
win_conds = sorted({p.split("/WinConditions/")[1].replace(".jsfb", "")
                    for _, p, _ in mc if "/WinConditions/" in p})
rule_settings = sorted({p.split("/RuleSettings/")[1].replace(".jsfb", "")
                        for _, p, _ in mc if "/RuleSettings/" in p})
env_settings = sorted({p.split("/EnvironmentSettings/")[1].replace(".jsfb", "")
                       for _, p, _ in mc if "/EnvironmentSettings/" in p})
gp = read_extract("extract_gameplay.txt")
roster = read_extract("extract_roster.txt")
ui_cat = load_json(os.path.expanduser("~/workspace/bannon-2k26-ui/research/wwe2k26_ui_catalog.json"))

# Match types: each grounded in a HUD layout file and/or a win-condition file.
# Rule VALUES (e.g. DQ on/off per type) live in MatchCreatorTables.jsfb — NOT in hand.
MT = [
    ("singles", "Singles", ["PinSubmission"], ["UI/Projects/ingame_HUD/2K18_1on1.jsfb"]),
    ("tag_2v2", "Tag Team", ["PinSubmission"], ["UI/Projects/ingame_HUD/2K18_2on2.jsfb"]),
    ("tag_3v3", "6-Man Tag", ["PinSubmission"], ["UI/Projects/ingame_HUD/2K18_3on3.jsfb"]),
    ("tag_2v3", "Handicap Tag 2v3", ["PinSubmission"], ["UI/Projects/ingame_HUD/2K18_2on3.jsfb"]),
    ("triple_threat", "Triple Threat", ["PinSubmission"], ["UI/Projects/ingame_HUD/2K18_3threat.jsfb"]),
    ("fatal_4way", "Fatal 4-Way", ["PinSubmission"], ["UI/Projects/ingame_HUD/2K18_4way.jsfb"]),
    ("multi_5man", "5-Man", ["PinSubmission", "OverTheTopRope"], ["UI/Projects/ingame_HUD/2K18_5man.jsfb"]),
    ("multi_6man", "6-Man", ["PinSubmission", "OverTheTopRope"], ["UI/Projects/ingame_HUD/2K18_6man.jsfb"]),
    ("multi_7man", "7-Man", ["PinSubmission", "OverTheTopRope"], ["UI/Projects/ingame_HUD/2K18_7man.jsfb"]),
    ("multi_8man", "8-Man", ["PinSubmission", "OverTheTopRope"], ["UI/Projects/ingame_HUD/2K18_8man.jsfb"]),
    ("royal_rumble", "Royal Rumble", ["OverTheTopRope"], ["UI/Projects/ingame_HUD/2K18_royalrumble_count.jsfb", "UI/Projects/ingame_HUD/2K18_royalrumble_name.jsfb", "UI/Projects/ingame_HUD/2K18_royalrumble_PIP.jsfb", "UI/Projects/2k22_HUD/royal_rumble_meter.jsfb", "UI/Projects/2k22_HUD/RoyalRumbleMinigameTest.jsfb"]),
    ("elimination_chamber", "Elimination Chamber", ["PinSubmission"], ["UI/Projects/ingame_HUD/2K18_chamber_count.jsfb", "Props/2511_Elimination_Chamber", "Props/6312_Elimination_Chamber2017"]),
    ("wargames", "WarGames", ["PinSubmission"], ["UI/Projects/ingame_HUD/WarGames_count.jsfb", "UI/Projects/ingame_HUD/WarGames_Generic_Count.jsfb", "UI/Projects/2K23_WarGames"]),
    ("mitb_ladder", "Money in the Bank / Ladder", ["GrabHangingObject"], ["UI/Projects/2k22_HUD/Ladder_Minigame.jsfb", "UI/Projects/ingame_HUD/MITB_CashIn_Notification_Layout.jsfb"]),
    ("steel_cage", "Steel Cage", ["ClimbOutOfTheCage", "ForceOutOfTheCage", "PinSubmission"], ["UI/Projects/2k22_HUD/cage_escape_meter.jsfb", "UI/Projects/2k22_HUD/cage_elimination_meter.jsfb", "UI/Projects/2k22_HUD/CageEscapeMinigameTest.jsfb", "MatchCreator/DisabledSettings/EnvironmentSettings/SteelCageType.jsfb"]),
    ("hiac", "Hell in a Cell", ["PinSubmission"], ["MatchCreator/DisabledSettings/EnvironmentSettings/HIACType.jsfb"]),
    ("inferno", "Inferno", ["CatchOnFire"], ["UI/Projects/ingame_HUD/inferno_meter.jsfb", "Gameplay/MatchTypes/Inferno/PostProcess_Inferno.jsfb"]),
    ("ambulance", "Ambulance", ["TrapInObject"], ["UI/Projects/2k22_HUD/ambulance_rules.jsfb"]),
    ("casket", "Casket", ["TrapInObject"], ["UI/Projects/2k22_HUD/casket_rules.jsfb"]),
    ("last_man_standing", "Last Man Standing", ["LastManStanding", "KO"], ["UI/Projects/2k22_HUD/lastmanstanding_minigame.jsfb"]),
    ("i_quit", "I Quit", ["IQuit"], ["MatchCreator/DisabledSettings/WinConditions/IQuit.jsfb"]),
    ("iron_man", "Iron Man", ["Ironman"], ["UI/Projects/ingame_HUD/2K18_ironman_time.jsfb"]),
    ("three_stages_of_hell", "3 Stages of Hell", ["PinSubmission"], ["UI/Projects/2k22_HUD/UI_3SoH_InBetweenMatchReport.jsfb"]),
    ("first_blood", "First Blood", ["FirstBlood"], ["MatchCreator/DisabledSettings/WinConditions/FirstBlood.jsfb"]),
    ("table", "Table", ["TableBreak"], ["MatchCreator/DisabledSettings/WinConditions/TableBreak.jsfb"]),
    ("finisher_match", "Finisher Match", ["FinisherMatch"], ["MatchCreator/DisabledSettings/WinConditions/FinisherMatch.jsfb"]),
    ("gauntlet", "Gauntlet", ["PinSubmission"], ["UI/Projects/ingame_HUD/Gauntlet_Count.jsfb", "UI/Projects/ingame_HUD/Gauntlet_Name.jsfb", "UI/Projects/2k22_HUD/Gauntlet_Rules.jsfb"]),
    ("dumpster", "Dumpster", ["TrapInObject"], ["UI/Projects/2k22_HUD/Dumpster_Rules.jsfb"]),
    ("underground", "Underground", ["KO"], ["UI/Projects/2k22_HUD/Underground_Rules.jsfb", "Gameplay/MatchTypes/Underground/PostProcess_Underground.jsfb", "MatchCreator/DisabledSettings/EnvironmentSettings/UndergroundSpectators.jsfb"]),
    ("submission_match", "Submission", ["PinSubmission"], ["UI/Projects/2k22_HUD/submission_meters.jsfb", "UI/Projects/2k22_HUD/SubmissionMinigameTest.jsfb", "UI/Projects/2k22_HUD/encroachment_submission_meters.jsfb"]),
    ("falls_count_anywhere", "Falls Count Anywhere", ["Falls", "PinSubmission"], ["MatchCreator/DisabledSettings/WinConditions/Falls.jsfb", "MatchCreator/DisabledSettings/RuleSettings/Falls.jsfb"]),
    ("battle_royal", "Battle Royal", ["OverTheTopRope"], ["MatchCreator/DisabledSettings/WinConditions/OverTheTopRope.jsfb"]),
    ("extreme_rules", "Extreme Rules", ["PinSubmission"], ["MatchCreator/DisabledSettings/RuleSettings/DQ.jsfb", "MatchCreator/DisabledSettings/Weapons/Weapons.jsfb"]),
]
match_types = []
for mid, name, wins, ev in MT:
    match_types.append({
        "id": mid, "name": name, "win_conditions": wins,
        "evidence": ev,
        "rules_pending": "Per-type rule values (DQ, count-out, rope break, time limit, ...) live in bakedfile02/MatchCreator/MatchCreatorTables.jsfb (73,280 B) — catalogued, not extracted. Option NAMES are in hand (rule_settings below); VALUES are not.",
    })
dump("assets/matchtypes/wwe2k26-match-types.json", dict(META, **{
    "match_types": match_types,
    "match_type_count": len(match_types),
    "win_conditions": win_conds,
    "rule_settings": rule_settings,
    "environment_settings": env_settings,
    "weapons_setting": "MatchCreator/DisabledSettings/Weapons/Weapons.jsfb (108 B)",
    "match_creator_tables": "bakedfile02/MatchCreator/MatchCreatorTables.jsfb (73,280 B, catalogued not extracted)",
    "online_match_data": [
        "UI/Screens/OnlineMenu/MatchData/OnlineMatchData.jsfb",
        "UI/Screens/OnlineMenu/MatchData/OnlineMatchOptions.jsfb",
        "UI/Screens/OnlineMenu/MatchData/OnlineMatchOptionValues.jsfb",
        "UI/Screens/OnlineMenu/MatchData/FilterOnlineMatchOptions.jsfb",
        "UI/Screens/OnlineMenu/MatchData/OnlineLobbyConfig.jsfb",
        "UI/Screens/OnlineMenu/MatchData/OnlineRuleTypeToArenaData.jsfb",
        "UI/Screens/OnlineMenu/MatchData/OnlineRuleTypeToLobbyConfig.jsfb",
        "UI/Screens/OnlineMenu/MatchData/RuleTypeToDisabledOptions.jsfb",
        "UI/Screens/OnlineMenu/MatchData/ControlledPartnersMatchTypes.jsfb",
    ],
    "minigames": {
        "pin": ["UI/Projects/2k22_HUD/Pin_MiniGame_Prompt.jsfb", "UI/Projects/2k22_HUD/PinfallMinigame_Test.jsfb", "UI/Projects/2k22_HUD/kick_out_meter.jsfb"],
        "submission": ["UI/Projects/2k22_HUD/submission_meters.jsfb", "UI/Projects/2k22_HUD/SubmissionMinigameTest.jsfb"],
        "ladder": ["UI/Projects/2k22_HUD/Ladder_Minigame.jsfb"],
        "cage_escape": ["UI/Projects/2k22_HUD/cage_escape_meter.jsfb", "UI/Projects/2k22_HUD/CageEscapeMinigameTest.jsfb"],
        "royal_rumble": ["UI/Projects/2k22_HUD/royal_rumble_meter.jsfb", "UI/Projects/2k22_HUD/RoyalRumbleMinigameTest.jsfb"],
        "comeback": ["UI/Projects/2k22_HUD/ComebackMinigame.jsfb"],
        "trading_blows": ["UI/Projects/2k22_HUD/tradingblows.jsfb", "UI/Projects/2k22_HUD/TradingBlows_Test.jsfb"],
        "last_man_standing": ["UI/Projects/2k22_HUD/lastmanstanding_minigame.jsfb"],
        "quit_match": ["UI/Projects/ingame_HUD/Quit_Match_Minigame.jsfb"],
        "super_finisher": ["UI/Projects/ingame_HUD/Super_Finisher_Prompt.jsfb"],
        "hotspot": ["UI/Projects/2k22_HUD/Hotspot_Minigame_ActionEarn.jsfb", "UI/Projects/2k22_HUD/Hotspot_Minigame_ActionSelect.jsfb"],
    },
    "mechanics": {
        "reversal": ["Gameplay/Reversal/MajorReversalList.jsfb (792 B)", "Gameplay/Reversal/MajorReversalLv.jsfb (100 B)", "UI/Projects/2k22_HUD/ReversalPrompt_Large.jsfb"],
        "rope_break": ["UI/Projects/ingame_HUD/2K18_ropebreak.jsfb"],
        "referee": ["UI/Projects/ingame_HUD/referee_meter.jsfb", "Roster/RefereeSelect.jsfb (3,200 B, bakedfile01)"],
        "run_in": ["UI/Projects/ingame_HUD/2K18_run_in.jsfb", "UI/Projects/ingame_HUD/2K18_run_in_weapon_select.jsfb", "RuleSettings: EntranceRunIn / MidMatchRunIn / PostMatchRunIn"],
        "managers": ["HUD *_managers.jsfb variants (1on1..8man)"],
        "stamina": ["UI/Projects/2k22_HUD/stamina_meter.jsfb"],
        "blood_fx": ["UI/Projects/2k22_HUD/FX_Blood.jsfb", "UI/Projects/2k22_HUD/FX_Danger.jsfb", "UI/Projects/2k22_HUD/FX_DangerPersistent.jsfb"],
        "match_rating": ["UI/Projects/2k22_HUD/MatchRating_Test.jsfb"],
        "spectator_help": ["UI/Projects/ingame_HUD/Gameplay_SpectatorHelp.jsfb"],
        "break_out": ["UI/Projects/ingame_HUD/2K18_break_out.jsfb"],
        "mirror_moves": ["Gameplay/MotionParameter/MirrorMoves.jsfb (1,356 B)"],
        "character_positioner": ["Gameplay/CharacterPositioner/CharacterPositionerData.jsfb (4,168 B)", "Gameplay/CharacterPositioner/CharacterPositionerPresets.jsfb (3,216 B)"],
        "led_glitch": ["Gameplay/EnvironmentalEffects/LEDGlitch/LEDGlitchAnimationPresets.jsfb", "Gameplay/EnvironmentalEffects/LEDGlitch/LEDGlitchEffectPresets.jsfb"],
        "party_mode": ["Gameplay/PartyMode/PartyModefx.jsfb (888 B)", "UI/Projects/NS2_2K26_PartyMode"],
    },
    "gameplay_data_files": [p for _, p, _ in gp],
    "roster_files": [p for _, p, _ in roster],
    "weight_classes": "Roster/WeightClassData.jsfb (316 B, bakedfile01)",
    "locations": ["Roster/LocationsData.jsfb (25,744 B)", "Roster/LocationsInfoData.jsfb (9,248 B)"],
    "default_roster": "Roster/PlayerDefaultRoster.jsfb (760 B)",
    "tag_finishers": "Roster/TagFinisherData.jsfb (552 B, bakedfile02) — SPEC gap G10, unexamined",
    "combo_linkers": "Roster/MoveSetComboLinkersTable.jsfb (5,304 B) — 118 sets, in movesets lane",
    "hud_layouts": {"ingame_2k18": len(ui_cat["ingame_hud_layouts_jsfb"]),
                    "hud_2k22": len(ui_cat["hud_2k22_layouts_jsfb"])},
}))
print(f"match types: {len(match_types)}, win conditions: {len(win_conds)}, rule settings: {len(rule_settings)}")

# ---------------------------------------------------------------- creation extended
caw = load_json(os.path.expanduser("~/workspace/bannon-2k26-caw/payload/assets/creation/wwe2k26-caw-catalog.json"))
sys_files = [s["file"] if isinstance(s, dict) else s for s in caw["system_files"]]
dump("assets/creation/wwe2k26-creation-suite-extended.json", dict(META, **{
    "note_scope": ("Everything in 2K26's creation suite BEYOND the CAW lane's 54 "
                   "jtable categories (assets/creation/wwe2k26-caw-catalog.json, "
                   "branch muse/2k26-caw staged). The 54 categories are NOT repeated here."),
    "cas_adjacent_inventoried_unwired": {
        "defaults_archetypes_personas": [d["file"] for d in caw["defaults"]],
        "system_files": sys_files,
        "system_file_count": len(sys_files),
        "body_morph_regions": [r["region"] for r in caw["body_morph_regions"]],
        "morph_sliders_missing_in_bannon": ["back", "buttocks", "armsUpper", "armsLower", "legsUpper", "legsLower"],
        "face_deformation_tables": [f["file"] for f in caw["face_deformation_tables"]],
        "key_systems": {
            "paint_brushes": "CAS/FullBodyPaintingBrushes.jsfb — the body-paint brush set",
            "materials": ["CAS/PartMaterialData.jsfb", "CAS/SuperstarHairMaterialData.jsfb"],
            "cameras_poses": ["CAS/CameraOffsets.jsfb", "CAS/CameraPresets.jsfb", "CAS/CameraTripods.jsfb", "CAS/CasMenuPoseList.jsfb"],
            "bodytype_matrix": ["CAS/BodyTypeMatrixData.jsfb", "CAS/BodyTypeThumbnails.jsfb"],
            "part_tags": ["CAS/CASPartCategories.jsfb", "CAS/CASPartTags.jsfb"],
            "licensed_items": "CAS/LicensedItemTable.jsfb",
            "samples": ["CAS/SampleDataGlobalRetainByCategory.jsfb", "CAS/SampleData.sample.jsfb (bakedfile02)"],
            "correlation": "CAS/CorrelationControl.jsfb (bakedfile02)",
            "superstar_data": "CAS/SuperstarDataTable.jsfb (bakedfile02) — CAS-to-roster link",
            "master_lookup": "CAS/jtables/_MasterLookupList",
            "global": ["CAS/_Global/CasGlobalData.jsfb", "CAS/_Global/SafeParts", "CAS/_Global/Textures (60 .dds)"],
            "ngss": ["CAS/NGSS_Setting.jsfb", "CAS/NGSS_Setting_FTC.jsfb"],
            "thumbnails": ["CAS/FemaleAttirePresetThumbnails.jsfb", "CAS/FemaleBodyPoseThumbnails.jsfb", "CAS/FemaleFacePoseThumbnails.jsfb", "CAS/FemaleHandPoseThumbnails.jsfb", "CAS/MaleAttirePresetThumbnails.jsfb", "CAS/MaleBodyPoseThumbnails.jsfb", "CAS/MaleFacePoseThumbnails.jsfb", "CAS/MaleHandPoseThumbnails.jsfb"],
            "body_adjust": ["CAS/CASBodyAdjustments.jsfb", "CAS/CASBodySetDefinitions.jsfb"],
            "face_structure": ["CAS/CASFaceStructure.jsfb", "CAS/CASFacialParts.jsfb", "CAS/CASFacialPartsTemplates.jsfb"],
            "general": ["CAS/GeneralSettings.jsfb", "CAS/DefaultCASData.jsfb"],
        },
    },
    "other_creation_editors": {
        "create_entrance": {"ref": "assets/creation/wwe2k26-entrance-registry.json", "ui": "UI/Screens/CAE/CAEScreens.jsfb"},
        "create_championship": {"ref": "assets/creation/wwe2k26-championship-registry.json", "ui": "UI/Screens/CAC/CAC_Screens.jsfb"},
        "create_mitb": {"screens": "UI/Screens/CAMITB/CAMITB_Screens.jsfb",
                        "flow": ["StateMachine/UI/CAMITB/26/MITBModeUIMachine.jsfb", "StateMachine/UI/CAMITB/CAMITBThumbnailManager.jsfb"],
                        "data": "MITB/ (2 files)"},
        "create_video": {"screens": "UI/Screens/CAVID/CAVID_Screens.jsfb",
                         "flow": ["StateMachine/UI/CAVID/CAVIDThumbnailManagerMachine.jsfb"],
                         "data": "CAV/ (8 files)", "ui_paths": 13},
        "create_victory": {"screens": "UI/Screens/CAVictory/CAVictoryScreens.jsfb",
                           "flow": ["StateMachine/UI/CAVictory/CavMenuFlow.jsfb"], "ui_paths": 4},
        "create_sign": {"note": "Main-menu tile MM_Tile_Create_Sign exists; no dedicated UI/Screens path found in the 8,073 UI paths — sign creation likely lives inside CommunityCreations / CAS image flow. Needs the remaining CAKs or a UI .jsfb decode to pin down.",
                        "ui_paths": 0},
        "create_image": {"screens": "UI/Screens/Creations/Image/ScreenList.jsfb",
                         "image_slots": 2000,
                         "note": "2,000 custom-image slots (official 2K26 limit). Bannon equivalent: image upload into the creation suite."},
        "create_prop": {"data": "CAProp/ (3 files)", "note": "Create-A-Prop — new 2K26 creation surface; only 3 data files catalogued. Needs extraction to detail."},
        "create_arena": {"ref": "arenas lane (muse/2k26-arenas staged): 37 .arenaprofile presets + Create-A-Arena brick"},
        "create_show": {"ref": "arena-show sibling lane owns; data: CreateShow/ (42 files) + UI/Screens/CreateShow/CreateShow_Screens.jsfb"},
        "create_moveset": {"ref": "movesets lane (muse/2k26-movesets staged): 358-slot model; UI files catalogued not extracted (13 files under UI/Projects/2K21_CREATE/create_moveset/)"},
    },
    "limits_2k26_official": caw["limits_2k26_official"],
}))
print("creation-ext done")

# ---------------------------------------------------------------- modes
feat = read_extract("extract_features.txt")
uni_actions = sorted({re.sub(r"\.jsfb$", "", p.split("/")[-1])
                      for _, p, _ in feat if p.startswith("Features/Universe/UNI_Action_")})
showcase_2k26_files = len([1 for _, p, _ in feat if p.startswith("Features/Showcase/2K26/")])
showcase_2k26 = sorted({p for _, p, _ in feat if p.startswith("Features/Showcase/2K26/")})
drills = sorted({p.split("/")[-1].replace(".jsfb", "")
                 for _, p, _ in feat if p.startswith("Features/PerformanceCenter/Drills/")})
drill_files = len([1 for _, p, _ in feat if p.startswith("Features/PerformanceCenter/Drills/")])
promo = sorted({p for _, p, _ in feat if p.startswith("Features/Promo/")})
orion = read_extract("extract_orion.txt")
orion_worlds = sorted({p for _, p, _ in orion if "/Worlds/" in p})
orion_quests = sorted({p for _, p, _ in orion if "/Quests/" in p})
gm = read_extract("extract_gmmode.txt")
dump("assets/modes/wwe2k26-modes-registry.json", dict(META, **{
    "universe": {
        "screens": ["UI/Screens/Universe/Universe_Screens.jsfb", "UI/Screens/Universe/UniverseDraft_Screens.jsfb",
                    "UI/Screens/Universe/UniverseShowPresentation_Screens.jsfb", "UI/Screens/Universe/UniverseEditSuperstar/UniverseEditSuperstar_Screens.jsfb"],
        "projects": ["UI/Projects/2K20_UNIVERSE", "UI/Projects/2K22_UNIVERSE", "UI/Projects/2K23_Universe"],
        "actions": uni_actions,
        "action_count": len(uni_actions),
        "action_note": "UNI_Action_NNNN_<Verb>.jsfb — Universe story/cutscene actions (Disrespect, Ambush, Attack, Brawl, ...). Full list in this file; values inside the .jsfb files need extraction.",
        "ui_paths": 196,
        "bannon_hook": "BANNON_UNIVERSE (advanceWeek/applyResult/rivalries/teams/sign) — this registry adds 2K26's action vocabulary + draft/show-presentation/edit-superstar screens.",
    },
    "mygm": {
        "tables": sorted({p for _, p, _ in gm}),
        "table_count": len({p for _, p, _ in gm}),
        "screens": "UI/Screens/MyGM/MyGM_Screens.jsfb",
        "flow": "StateMachine/UI/MyGM/MyGMFlow.jsfb",
        "projects": ["UI/Projects/MyGM"],
        "ui_paths": 492,
        "systems": ["Brands", "Booking", "Dramas (358 KB)", "PowerCards (70 KB)", "Perks + SuperstarPerkLibrary",
                    "ShakeUps", "Scouting", "Trades", "HallOfFame", "Logistics", "Managers",
                    "CommissionerGoalData", "DCGs (dialogue/content generation)", "stars.jsfb (59 KB)", "AI/AIModelData"],
        "bannon_hook": "NEW in Bannon (engine has 5 MyGM mentions, no system). BANNON_PROMOTIONS + BANNON_CARDS + BANNON_SEASON are the nearest neighbours.",
    },
    "myrise": {
        "career_files": len([1 for _, p, _ in feat if p.startswith("Features/MyCAREER/CurrentYear/")]),
        "career_chapters": "Features/MyCAREER/CareerChapters.jsfb",
        "pivotal_choices": ["Features/MyCAREER/CareerPivotalChoiceOverride.jsfb", "Features/MyCAREER/CareerPivotalChoiceOverride_Female.jsfb"],
        "prototype": len([1 for _, p, _ in feat if p.startswith("Features/MyCAREER/Prototype/")]),
        "previous_year": len([1 for _, p, _ in feat if p.startswith("Features/MyCAREER/PreviousYear/")]),
        "screens": ["UI/Screens/Career/CareerHUBScreens.jsfb", "UI/Screens/Career/CareerInGameScreens.jsfb"],
        "projects": ["UI/Projects/2K20_myCareer", "UI/Projects/2K22_myCareer", "UI/Projects/2K23_MyRise", "UI/Projects/career", "UI/Projects/MyPlayerWizard"],
        "promo": promo,
        "talk_screens": "UI/Screens/Talk/Talk_Screens.jsfb",
        "bannon_hook": "BANNON_CAREER (PARTS/ageWeek/injure) + BANNON_STORY + BANNON_GODWITHIN — MyRISE chapters/pivotal choices map onto Bannon's story Acts.",
    },
    "myfaction": {
        "ui_paths": 757,
        "screens": "UI/Screens/MyFaction/MyFactionFlow_Screens.jsfb",
        "projects": ["UI/Projects/2K22_MyFaction", "UI/Projects/2K23_MyFaction", "UI/Projects/MyFaction"],
        "data": "MyFMode/ (9 files)",
        "battle_pass": "BattlePass/ (6 files)",
        "note": "Live-service card-collection mode (packs, seasons, online). Bannon equivalent: BANNON_CARDS (card system already in the engine) + offline pack/collection rules. No server component can be replicated.",
    },
    "showcase": {
        "files_2k26": showcase_2k26_files,
        "files_2k26_distinct": len(showcase_2k26),
        "files_sample": showcase_2k26[:12],
        "master": ["Features/Showcase/ShowcaseMaster.jsfb", "Features/Showcase/ShowcaseModeConfig.jsfb"],
        "screens": ["UI/Screens/Showcase/Showcase_Screens.jsfb", "UI/Screens/Showcase/ShowcaseInGameScreens.jsfb"],
        "projects": ["UI/Projects/2K22_showcase", "UI/Projects/2K23_Showcase"],
        "ui_paths": 172,
        "bannon_hook": "NEW in Bannon (2 showcase mentions, no system). Showcase = historical match replays with objectives — maps onto BANNON_STORY objectives.",
    },
    "tournament": {
        "screens": "UI/Screens/Tournament/TournamentFlow_Screens.jsfb",
        "projects": ["UI/Projects/2K21_TOURNAMENT"],
        "files": 16,
        "ui_paths": 13,
        "bannon_hook": "BANNON_CARDS / match setup — tournament brackets are a match-flow addition.",
    },
    "orion_island": {
        "files_total": len(orion),
        "worlds": len(orion_worlds),
        "worlds_sample": orion_worlds[:10],
        "quests": len(orion_quests),
        "quests_sample": orion_quests[:10],
        "systems": {"challenges": 4, "events": 3, "ranks": 3, "tower_mode": 3, "matches": 2,
                    "rewards": 2, "superstar_registry": 2, "cas_parts_registry": 4,
                    "props": 19, "game_objects": 7, "state_machines": 8, "ui_files": 178,
                    "features_orion": 396},
        "screens": ["UI/Screens/Orion/Orion_Screens.jsfb", "UI/Screens/Orion/OrionChampionships_screen.jsfb",
                    "UI/Screens/Orion/OrionCompetitiveMenu_Screens.jsfb", "UI/Screens/Orion/OrionEventsMenu_Screens.jsfb",
                    "UI/Screens/Orion/OrionPauseMenu_Screens.jsfb", "UI/Screens/Orion/OrionPauseCharacterEdit_Screens.jsfb",
                    "UI/Screens/Orion/OrionStoreMenu_Screens.jsfb", "UI/Screens/Orion/OrionSuperstarMenu_Screens.jsfb",
                    "UI/Screens/Orion/OrionTaunts_screen.jsfb", "UI/Screens/Orion/OrionTowers_Screens.jsfb",
                    "UI/Screens/Orion/OrionWhosOnlineMenu_Screens.jsfb", "UI/Screens/Orion/CharacterBuilder/OrionCharacterBuilder_Screens.jsfb"],
        "strings": "Sdb/*_Orion.sdb (6 languages, ~0.5-0.7 MB each, bakedfile03)",
        "ui_paths": 214,
        "bannon_hook": "Mars: The Island mixes into Bannon's God Within free roam (BANNON_GODWITHIN + BANNON_MDICKIE). Orion's Worlds/Quests/Challenges/Ranks/Towers are the Island's data model — the roam-mode build target.",
    },
    "performance_center": {
        "drills": drills,
        "drill_count": len(drills),
        "drill_files": drill_files,
        "master": ["Features/PerformanceCenter/PerformanceCenterMaster.jsfb", "Features/PerformanceCenter/PerformanceCenterDrillsList.jsfb"],
        "screens": ["UI/Screens/FTUE/PerformanceCenter/PerformanceCenterScreens.jsfb", "UI/Screens/FTUE/PerformanceCenter/PerformanceCenterData.jsfb", "UI/Screens/FTUE/FTUE_Screens.jsfb"],
        "projects": ["UI/Projects/2K22_FTUE", "UI/Projects/2K21_TUTORIALS"],
        "ui_paths": 9,
        "bannon_hook": "BANNON_WARM (warmup) + training labels in the menu — drills are the tutorial content.",
    },
    "promo_system": {
        "files": promo,
        "master": "Features/Promo/PromoMaster.jsfb",
        "scripts": "Features/Promo/PromoScripts.jsfb",
        "bannon_hook": "BANNON_STORY + BANNON_MDICKIE (Promos.bb lineage in godwithin-sources) — promo types: Self, Callout, SelfPromoInterrupt, PostMatchInterview, ...",
    },
    "highlight_reel": {
        "files": 189,
        "screens": "UI/Screens/Game/HighlightReel_Screens.jsfb",
        "projects": ["UI/Projects/highlight_reel", "UI/Projects/replay"],
        "ui_paths": 5,
    },
    "stables": {"data": "Stable/ (3 files)", "note": "Tag-team/stable definitions."},
    "cutscene_engine": {
        "assemblies": "Cutscene/CutsceneAssembly/*.jsfb — 3,610 files (catalogued)",
        "databases": ["Cutscene/CdefDatabase.jsfb", "Cutscene/CsaDatabase.jsfb"],
        "lights": "Cutscene/Lights/ (246 files)",
        "sequences": "Cutscene/Sequences/ (19 files)",
        "list_data": "Cutscene/ListData/ (35 files, incl. CAE_LightShow.jsfb)",
        "note": "The story cutscene engine behind MyRISE/Showcase/Universe. Bannon equivalent: BANNON_STORY cutscenes.",
    },
}))
print("modes done")

# ---------------------------------------------------------------- audio
aud = read_extract("extract_audio.txt")
b50 = [l.strip() for l in open(os.path.join(SWEEP, "extract_bakedfile50.txt"))
       if l.strip() and not l.startswith("#")]
def audio_entry(p):
    return p
dump("assets/audio/wwe2k26-audio-registry.json", dict(META, **{
    "music": {
        "music_list": "bakedfile01/Audio/MusicList.jsfb (64,392 B; bakedfile03 copy 60,648 B)",
        "roster_exclusive_music": "bakedfile01/Audio/RosterExclusiveMusic.jsfb (28 B)",
        "custom_playlists": "bakedfile01/Audio/CustomPlaylists.jsfb (52 B) — the Jukebox playlist file",
        "roster_converter": "bakedfile01/Audio/RosterConverter.jsfb (22,508 B)",
        "note": "Track names + per-superstar theme assignments need MusicList.jsfb extracted.",
    },
    "move_audio": {
        "file": "bakedfile01/Audio/AudioMoveData.jsfb (479,324 B; bakedfile03 copy 481,580 B)",
        "note": "Per-move audio — SPEC §1.3 catalogued-not-pulled. Needs extraction to join move IDs to sounds.",
    },
    "commentary": {
        "line_banks": sorted({p for _, p, _ in aud if "/LINES" in p or "/Lines" in p}),
        "booths": "bakedfile01/Audio/CommentatorBooths.jsfb (340 B)",
        "subtitle_asset_ids": "bakedfile01/Audio/CommentatorSubtitleAssetIds.jsfb (308 B)",
        "voice_types": "bakedfile01/Audio/VoiceTypes.jsfb (1,044 B)",
        "wwise_events": "bakedfile01/Audio/WwiseEvents.jsfb (16,160 B)",
        "bank_config": "bakedfile01/Audio/bank_config.audioquery (8,897 B)",
        "bank_pack_data": "bakedfile01/Audio/Generated/BnkPckData.jsfb (5,492 B)",
        "note": "Commentary is Wwise voice-line banks (LINES_*) + subtitle IDs. The actual audio lives in bakedfile50 sound/*.pck (~24.9 GB expanded) — extraction + Wwise decode is a separate job.",
    },
    "crowd": {
        "chant_listings": ["Audio/CROWDCHANTS_LINES/directory_listing.adb2 (1,400 B)", "Audio/CROWDCHANTS_LINES_PS/directory_listing.adb2 (5,684 B)"],
        "banks": [b for b in b50 if "crowd" in b],
    },
    "ring_announcer": {
        "line_banks": sorted({p for _, p, _ in aud if "/RA_LINES" in p}),
        "data": ["Audio/RingAnnouncer.jsfb (104 B)", "Audio/GCOM/RingAnnouncerData.jsfb (1,780 B)"],
    },
    "superstar_vo": ["Audio/SSVO_LINES/directory_listing.adb2 (10,220 B)", "Audio/SSVO_LINES_PS/directory_listing.adb2 (28 B)"],
    "pyro_sfx": "bakedfile01/Audio/PyroSFXData.jsfb (12,812 B)",
    "creation_sfx": ["Audio/AudioCABSoundIds.jsfb (1,412 B)", "Audio/AudioCASSoundIds.jsfb (33,316 B)"],
    "havok_audio": ["Audio/HavokSoundTagData.jsfb (660 B)", "Audio/HavokSoundTags.jsfb (1,236 B)", "Audio/CharAudioMaterials.jsfb (72 B)"],
    "acm": ["Audio/ACM/ACMData.jsfb (10,392 B)", "Audio/ACM/ACMOverrideData.jsfb (2,292 B)", "Audio/ACM/AudioCommands.jsfb (11,856 B)", "Audio/ACM/OverrideCommands.jsfb (56 B)"],
    "voltage": "Audio/Voltage/VoltageData.jsfb (14,740 B)",
    "sound_banks_bakedfile50": b50,
    "sound_bank_count": len(b50),
    "subtitles": "Subtitles/ (13 files, top level — catalogued)",
    "bannon_hook": "BANNON_JUKEBOX (cfg/entranceFor/openManager/playEntrance/playVictory/setMatchMusic/setVolume) + BANNON_TRON — this registry adds 2K26's music list, per-move audio, commentary banks, crowd chants, and pyro SFX as the data behind them.",
}))
print("audio done")

# ---------------------------------------------------------------- summary copy
import shutil
os.makedirs(os.path.join(PAYLOAD, "assets/reference/wwe2k26"), exist_ok=True)
shutil.copy(os.path.join(SWEEP, "catalog_area_summary.json"),
            os.path.join(PAYLOAD, "assets/reference/wwe2k26/catalog-area-summary.json"))
print("copied catalog_area_summary.json")
print("ALL PAYLOADS BUILT")
