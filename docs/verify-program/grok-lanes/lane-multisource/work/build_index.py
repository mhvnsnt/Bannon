#!/usr/bin/env python3
"""Lane F: build the multi-source per-wrestler index (hidden 25) + pull files.

Reads live repo data (No Mercy movesets, VPW2 hidden25 + manifest, KoC2 roster)
and the researched presence matrix, and emits:
  - assets/multisource/multisource-index.json   (the map; combined, one file)
  - assets/multisource/no-mercy-hidden25-movesets.json (pull: wiring-ready subset)
  - assets/multisource/vpw2-hidden25-models.json      (pull: wiring-ready manifest)
  - work/coverage-table.md (generated table, pasted into the summary doc)
"""
import json, os

WD = os.path.expanduser("~/workspace/grok-declined-items/lane-multisource")
OUT = os.path.join(WD, "staging")
os.makedirs(os.path.join(OUT, "assets/multisource"), exist_ok=True)
os.makedirs(os.path.join(OUT, "docs/multisource"), exist_ok=True)

# --- source data (read from lane workdirs = copies of what is live in the repos) ---
NM = json.load(open(os.path.expanduser(
    "~/workspace/no-mercy-reextract/push/western-heart/teardown/wwf-no-mercy/misc/wrestler-movesets-params.json")))
VPW2_DIR = os.path.expanduser(
    "~/workspace/grok-declined-items/lane-jp-sourcing/stage-wh/teardown/virtual-pro-wrestling-2")
H25 = json.load(open(os.path.join(VPW2_DIR, "roster/hidden25.json")))
MANIFEST = json.load(open(os.path.join(VPW2_DIR, "moveset/params_moveset_manifest.json")))
KOC2 = json.load(open(os.path.expanduser(
    "~/workspace/grok-declined-items/lane-koc2/stage-bannon/assets/moves/koc2-roster.json")))

NM_MS = {e["file_id"]: e for e in NM["movesets"]}
NM_PS = {e["file_id"]: e for e in NM["params"]}
BY_ID4 = {}
for p in MANIFEST["pairs"]:
    BY_ID4.setdefault(p["wrestler_id4"], {})[p["kind"]] = p["file_id"]
H25_BY_NAME = {w["real_name"]: w for w in H25["wrestlers"]}
KOC2_NAMES = {w["name"]: w.get("versions", []) for w in KOC2["wrestlers"]}

# The 25 in No Mercy fid order (0x2a6-0x2be), with KoC2 Japanese names where present.
WRESTLERS = [
    ("Jun Izumida", "0x2a6", "0x28d", "泉田　純"),
    ("Raven", "0x2a7", "0x28e", None),
    ("Atsushi Onita", "0x2a8", "0x28f", None),
    ("Jinsei Shinzaki", "0x2a9", "0x290", None),
    ("Hiroyoshi Tenzan", "0x2aa", "0x291", "天山　広吉"),
    ("Genichiro Tenryu", "0x2ab", "0x292", "天龍　源一郎"),
    ("Big Show", "0x2ac", "0x293", None),
    ("Jun Akiyama", "0x2ad", "0x294", "秋山　準"),
    ("Akira Taue", "0x2ae", "0x295", "田上　明"),
    ("Bruiser Brody", "0x2af", "0x296", None),
    ("Vader", "0x2b0", "0x297", None),
    ("Kenta Kobashi", "0x2b1", "0x298", "小橋　建太"),
    ("Mitsuharu Misawa", "0x2b2", "0x299", "三沢　光晴"),
    ("Satoshi Kojima", "0x2b3", "0x29a", "小島　聡"),
    ("Kendo Ka Shin", "0x2b4", "0x29b", "ケンドー・カシン"),
    ("Kazuo Yamazaki", "0x2b5", "0x29c", "山崎　一夫"),
    ("Masahiro Chono", "0x2b6", "0x29d", "蝶野　正洋"),
    ("Shinya Hashimoto", "0x2b7", "0x29e", "橋本　真也"),
    ("Akira Maeda", "0x2b8", "0x29f", None),
    ("Toshiaki Kawada", "0x2b9", "0x2a0", "川田　利明"),
    ("Hayabusa", "0x2ba", "0x2a1", None),
    ("Mil Mascaras", "0x2bb", "0x2a2", None),
    ("Great Sasuke", "0x2bc", "0x2a3", None),
    ("Shinjiro Ohtani", "0x2bd", "0x2a4", "大谷　晋二郎"),
    ("CIMA", "0x2be", "0x2a5", None),
]

# Presence: P = confirmed present, A = confirmed absent, U = unverified.
# Evidence key: NM/VPW2/KoC2 = repo data; WK1/WK2/TR4 = full roster fetched;
# ASPW1 = movelist FAQ; GG2000 = roster+FAQ; 2K = roster lists; WMXIX = official
# roster; AEW = roster guides; Revenge/ECW/JBI/RTWM = roster guides/FAQs;
# FPWW = no licensed roster (Workshop edits only); RR = all-female cast.
JP = {"Jun Izumida","Atsushi Onita","Jinsei Shinzaki","Hiroyoshi Tenzan","Genichiro Tenryu",
      "Jun Akiyama","Akira Taue","Bruiser Brody","Vader","Kenta Kobashi","Mitsuharu Misawa",
      "Satoshi Kojima","Kendo Ka Shin","Kazuo Yamazaki","Masahiro Chono","Shinya Hashimoto",
      "Akira Maeda","Toshiaki Kawada","Hayabusa","Mil Mascaras","Great Sasuke","Shinjiro Ohtani","CIMA"}
GAMES = {
    "no_mercy":  {"name": "WWF No Mercy", "platform": "Nintendo 64", "year": 2000, "developer": "AKI",
                  "engine": "AKI N64", "present": set(n for n, _, _, _ in WRESTLERS)},
    "vpw2":      {"name": "Virtual Pro Wrestling 2", "platform": "Nintendo 64", "year": 2000, "developer": "AKI",
                  "engine": "AKI N64", "present": JP},
    "koc2":      {"name": "King of Colosseum 2", "platform": "PlayStation 2", "year": 2004, "developer": "Spike",
                  "engine": "Spike PS2 (Fire Pro lineage)",
                  "present": {"Jun Izumida","Hiroyoshi Tenzan","Genichiro Tenryu","Jun Akiyama","Akira Taue",
                              "Kenta Kobashi","Mitsuharu Misawa","Satoshi Kojima","Kendo Ka Shin","Kazuo Yamazaki",
                              "Masahiro Chono","Shinya Hashimoto","Toshiaki Kawada","Shinjiro Ohtani"}},
    "wk1":       {"name": "Wrestle Kingdom", "platform": "Xbox 360 / PlayStation 2", "year": 2005, "developer": "Yuke's",
                  "engine": "Yuke's (Day of Reckoning lineage)",
                  "present": {"Hiroyoshi Tenzan","Satoshi Kojima","Mitsuharu Misawa","Kenta Kobashi","Jun Akiyama",
                              "Akira Taue","Toshiaki Kawada","Genichiro Tenryu","Shinya Hashimoto"}},
    "wk2":       {"name": "Wrestle Kingdom 2", "platform": "PlayStation 2", "year": 2007, "developer": "Yuke's",
                  "engine": "Yuke's",
                  "present": {"Akira Maeda","Atsushi Onita","Vader","Genichiro Tenryu","Hayabusa","Hiroyoshi Tenzan",
                              "Masahiro Chono","Satoshi Kojima","Shinya Hashimoto","Toshiaki Kawada"}},
    "tr4":       {"name": "Toukon Retsuden 4", "platform": "PlayStation / Dreamcast", "year": 1999, "developer": "Yuke's",
                  "engine": "Yuke's PS1",
                  "present": {"Shinya Hashimoto","Masahiro Chono","Hiroyoshi Tenzan","Satoshi Kojima","Genichiro Tenryu",
                              "Atsushi Onita","Shinjiro Ohtani","Kendo Ka Shin","Great Sasuke"}},
    "aspw1":     {"name": "All Star Pro Wrestling", "platform": "PlayStation 2", "year": 2000, "developer": "Square",
                  "engine": "Square PS2",
                  "present": {"Hiroyoshi Tenzan","Shinya Hashimoto","Kazuo Yamazaki","Masahiro Chono","Satoshi Kojima",
                              "Kendo Ka Shin","Shinjiro Ohtani"}},
    "aspw2":     {"name": "All Star Pro Wrestling II", "platform": "PlayStation 2", "year": 2001, "developer": "Square",
                  "engine": "Square PS2", "present": {"Kenta Kobashi","Mitsuharu Misawa"},
                  "unverified": JP - {"Kenta Kobashi","Mitsuharu Misawa"}},
    "aspw3":     {"name": "All Star Pro Wrestling III", "platform": "PlayStation 2", "year": 2003, "developer": "Square Enix",
                  "engine": "Square PS2", "present": set(),
                  "unverified": JP - {"Mil Mascaras","CIMA","Bruiser Brody"}},
    "gg2000":    {"name": "Giant Gram 2000: All Japan Pro Wrestling 3", "platform": "Dreamcast", "year": 2000, "developer": "Sega",
                  "engine": "Sega Dreamcast",
                  "present": {"Mitsuharu Misawa","Kenta Kobashi","Toshiaki Kawada","Akira Taue","Jun Akiyama","Vader"},
                  "unverified": {"Jun Izumida","Genichiro Tenryu"}},
    "wwe2k19":   {"name": "WWE 2K19", "platform": "PC / PS4 / Xbox One", "year": 2018, "developer": "Visual Concepts / Yuke's",
                  "engine": "Yuke's/2K", "steam_appid": 817130,
                  "present": {"Big Show","Vader"}},
    "wwe2k20":   {"name": "WWE 2K20", "platform": "PC / PS4 / Xbox One", "year": 2019, "developer": "Visual Concepts",
                  "engine": "2K", "steam_appid": 1015500,
                  "present": {"Big Show"}, "unverified": {"Vader"}},
    "wwe2k25":   {"name": "WWE 2K25", "platform": "PC / PS5 / Xbox Series", "year": 2025, "developer": "Visual Concepts",
                  "engine": "2K", "steam_appid": 2878960, "present": {"Vader"}},
    "wwe2k26":   {"name": "WWE 2K26", "platform": "PC / PS5 / Xbox Series / Switch 2", "year": 2026, "developer": "Visual Concepts",
                  "engine": "2K", "present": {"Vader"}},
    "wmxix":     {"name": "WWE WrestleMania XIX", "platform": "GameCube", "year": 2003, "developer": "Yuke's",
                  "engine": "Yuke's (YOBJ/YANM)", "present": {"Big Show"}},
    "aew_ff":    {"name": "AEW Fight Forever", "platform": "PC / PS4 / PS5 / Xbox / Switch", "year": 2023, "developer": "Yuke's",
                  "engine": "Yuke's", "steam_appid": 1913210, "present": {"Big Show"}},
    "revenge":   {"name": "WCW/nWo Revenge", "platform": "Nintendo 64", "year": 1998, "developer": "AKI",
                  "engine": "AKI N64", "present": {"Raven"}, "unverified": {"Big Show","Vader"}},
    "ecw_hr":    {"name": "ECW Hardcore Revolution", "platform": "N64 / PS1 / Dreamcast / GBC", "year": 2000, "developer": "Acclaim",
                  "engine": "Acclaim Attitude", "present": {"Raven"}, "unverified": {"Hayabusa"}},
    "smackdown_jbi": {"name": "WWF SmackDown! Just Bring It", "platform": "PlayStation 2", "year": 2001, "developer": "Yuke's",
                  "engine": "Yuke's PS2", "present": {"Raven"}, "unverified": {"Big Show"}},
    "road_to_wm": {"name": "WWF Road to WrestleMania", "platform": "Game Boy Advance", "year": 2001, "developer": "n-Space",
                  "engine": "GBA 2D", "present": {"Raven"}, "unverified": {"Big Show"}},
    "firepro":   {"name": "Fire Pro Wrestling World (Steam Workshop edits)", "platform": "PC / PS4", "year": 2017,
                  "developer": "Spike Chunsoft", "engine": "Unity (C#)",
                  "steam_appid": 564230, "present": set(n for n, _, _, _ in WRESTLERS),
                  "workshop_only": True},
    "rumble_roses": {"name": "Rumble Roses", "platform": "PlayStation 2", "year": 2004, "developer": "Yuke's",
                  "engine": "Yuke's PS2", "present": set()},
}

WH_MAIN = "western-heart/main"
WH_JP = "western-heart/muse/jp-sourcing"
BN_JP = "Bannon/muse/owner-jp-sourcing"
BN_KOC2 = "Bannon/muse/owner-koc2"
WH_KOC2 = "western-heart/muse/koc2"
GRE_MAIN = "game-reverse-engineering/main"

def slug(name):
    return name.lower().replace(" ", "-")

def status(present=None, path=None, note=None, route=None, evidence="FETCH-VERIFIED"):
    d = {"status": present}
    if path: d["path"] = path
    if note: d["note"] = note
    if route: d["route"] = route
    d["evidence"] = evidence
    return d

def build_sources(name, nm_ms_fid, nm_ps_fid, koc2_jp):
    """Per-game model/moveset/parts for one wrestler."""
    S = {}
    h = H25_BY_NAME.get(name)
    vpw2 = h and "vpw2_id4" in h
    # --- No Mercy (all 25) ---
    S["no_mercy"] = {
        "present": True, "evidence": "FETCH-VERIFIED",
        "model": status("none_in_game", note="Hidden 25 exist ONLY as moveset+params in No Mercy; no model/costume in the game."),
        "moveset": status("in_repo", path=f"{WH_MAIN}:teardown/wwf-no-mercy/misc/wrestler-movesets-params.json",
                          note=f"moveset fid {nm_ms_fid} (184 B, u16 array) + params fid {nm_ps_fid}. Raw data; decoded move list partial (58-row AnimID map)."),
        "parts": status("none_in_game", note="No costume/part data for hidden wrestlers in No Mercy."),
    }
    # --- VPW2 (23/25) ---
    if vpw2:
        files = BY_ID4.get(h["vpw2_id4"], {})
        hm = h["head_models"]
        base = "teardown/virtual-pro-wrestling-2"
        S["vpw2"] = {
            "present": True, "evidence": "FETCH-VERIFIED",
            "vpw2_slot": h["vpw2_slot"], "vpw2_id4": h["vpw2_id4"], "vpw2_name": h["vpw2_name"],
            "height_cm": h["height_cm"], "weight_kg": h["weight_kg"],
            "model": status("in_repo", path=f"{WH_JP}:{base}/models/",
                            note=f"Head triple verified on disk: {hm['face_obj']}, {hm['neck_obj']}, {hm['head_obj']} (fids {hm['face_fid']}/{hm['neck_fid']}/{hm['head_fid']}). Full body assembly needs the unlabeled body-part selection table (gap)."),
            "moveset": status("in_repo_raw",
                              path=f"{WH_JP}:{base}/moveset/params_moveset_manifest.json",
                              note=f"params fid {files.get('params')}, moveset fid {files.get('moveset')} (bit-packed, 176 B moveset / 30 B params). Manifest + JSONs live; raw .bin files pending git+PAT push; NO bit-packed parser exists yet, so the decoded move list is a gap."),
            "parts": status("in_repo", path=f"{WH_JP}:{base}/roster/costumes.json",
                            note=f"4 costume slots {h['costume_slots']} (49 fields each, resolved to names); ring-attire fids {h['ring_attire_models'] or 'none (uses body-type default)'}; masked={h['masked']}" + (f"; mask number {h['mask_models']['mask_number']} ({h['mask_models']['mask_number_name']}), mask part fids in hidden25.json" if h["masked"] else "") + ". Body-part (torso/limb/hair) selection table undocumented — gap."),
        }
    else:
        S["vpw2"] = {"present": False, "evidence": "FETCH-VERIFIED",
                     "note": "NOT in VPW2's roster (no FAQ or Wikipedia entry). Do not force a match.",
                     "model": status("absent"), "moveset": status("absent"), "parts": status("absent")}
    # --- KoC2 ---
    if koc2_jp:
        versions = KOC2_NAMES.get(koc2_jp, [])
        extra = ""
        for n, v in KOC2_NAMES.items():
            if koc2_jp.split("　")[0] in n and n != koc2_jp and "仮面" in n or (koc2_jp == "天山　広吉" and "ツノ天山" in n) or (koc2_jp == "橋本　真也" and "ハチマキ" in n) or (koc2_jp == "小橋　建太" and "小橋　健太" in n):
                extra += f" Also in roster as {n}."
        S["koc2"] = {
            "present": True, "evidence": "FETCH-VERIFIED", "koc2_name": koc2_jp,
            "versions": versions, "note": ("Roster entry confirmed in koc2-roster.json (363 distinct wrestlers)." + extra).strip(),
            "model": status("gap", route="KoC2 ISO archives contain .mdl model files, but .mdl vertex/face/bone layout is an OPEN RE item (TEARDOWN.md §5/§9); binaries live in lane workdir only, not in a repo.",
                            note="Model files exist in the ISO; geometry undecodable today."),
            "moveset": status("gap", route="Per-wrestler movesets live in binary file 02010 (32-byte records); record layout is an OPEN RE item (western-heart muse/koc2 TEARDOWN.md §9).",
                              note="Roster + 271 moveset slots + 363-wrestler roster JSONs are in the repos; per-wrestler move assignments are not."),
            "parts": status("gap", route="Same .mdl / 02010 RE as model+moveset; no part catalog decoded yet."),
        }
    else:
        S["koc2"] = {"present": False, "evidence": "FETCH-VERIFIED",
                     "note": "Not in the KoC2 roster (checked against koc2-roster.json, 363 distinct wrestlers, Japanese-name match).",
                     "model": status("absent"), "moveset": status("absent"), "parts": status("absent")}
    # --- Games with no extraction yet (roster presence from research) ---
    GAP_ROUTES = {
        "wk1": ("PS2 ISO via archive.org + Yuke's teardown (Day of Reckoning engine family; WMXIX YOBJ/YANM knowledge may transfer). No extraction exists yet.", "SEARCH-VERIFIED"),
        "wk2": ("PS2 ISO via archive.org + Yuke's teardown. No extraction exists yet.", "SEARCH-VERIFIED"),
        "tr4": ("PS1/Dreamcast disc via archive.org + Yuke's PS1-era teardown (new RE). No extraction exists yet.", "FETCH-VERIFIED"),
        "aspw1": ("PS2 ISO via archive.org + Square PS2 teardown (new RE). No extraction exists yet. Per-wrestler movelists exist in Jerrold Ng's FAQ (public text reference).", "FETCH-VERIFIED"),
        "aspw2": ("PS2 ISO via archive.org + Square PS2 teardown (new RE). No extraction exists yet.", "SEARCH-VERIFIED"),
        "aspw3": ("PS2 ISO via archive.org + Square PS2 teardown (new RE). No extraction exists yet.", "SEARCH-VERIFIED"),
        "gg2000": ("Dreamcast GD-ROM via archive.org + Sega teardown (new RE). No extraction exists yet.", "SEARCH-VERIFIED"),
        "revenge": ("N64 ROM via archive.org. AKI engine — same family as No Mercy/VPW2, so the AKI extraction pipeline transfers directly. No extraction exists yet.", "SEARCH-VERIFIED"),
        "ecw_hr": ("N64/PS1/Dreamcast via archive.org. Acclaim Attitude engine (new RE). No extraction exists yet.", "SEARCH-VERIFIED"),
        "smackdown_jbi": ("PS2 ISO via archive.org. Yuke's SmackDown engine (YOBJ/YANM family — WMXIX knowledge may transfer). No extraction exists yet.", "SEARCH-VERIFIED"),
        "road_to_wm": ("GBA ROM via archive.org. 2D sprites — no 3D model; moveset data is small. No extraction exists yet.", "SEARCH-VERIFIED"),
    }
    for gid in ["wk1","wk2","tr4","aspw1","aspw2","aspw3","gg2000","revenge","ecw_hr","smackdown_jbi","road_to_wm"]:
        g = GAMES[gid]
        route, ev = GAP_ROUTES[gid]
        if name in g["present"]:
            model_note = "Model exists in-game; not extracted." if gid != "road_to_wm" else "2D sprites only — no 3D model in this game."
            S[gid] = {"present": True, "evidence": ev,
                      "model": status("gap", route=route, note=model_note),
                      "moveset": status("gap", route=route, note="Moveset exists in-game; not extracted."),
                      "parts": status("gap", route=route, note="Parts exist in-game (attires/CAW); not extracted.")}
        elif name in g.get("unverified", set()):
            S[gid] = {"present": "unverified", "evidence": "UNVERIFIED",
                      "note": "Roster presence not verified in this run — full roster check pending.",
                      "model": status("unverified"), "moveset": status("unverified"), "parts": status("unverified")}
        else:
            S[gid] = {"present": False, "evidence": ev,
                      "note": f"Not on the {g['name']} roster (full roster checked).",
                      "model": status("absent"), "moveset": status("absent"), "parts": status("absent")}
    # --- 2K19 / 2K20 ---
    S["wwe2k19"] = {
        "present": name in GAMES["wwe2k19"]["present"], "evidence": "SEARCH-VERIFIED",
        "model": status("gap", route="More PAC batches via western-heart tools/wwe/pac_unpack.py (PR #1763, merged to main). Steam app 817130, depot 817131 (owner license). Batch 1 pulled CAW parts + motion only; per-wrestler ch/ models not yet identified (ch10002/ch10102 unidentified).",
                        note="In-game model exists; not extracted per-wrestler.") if name in GAMES["wwe2k19"]["present"] else status("absent"),
        "moveset": status("gap", route="Same PAC route; per-wrestler moveset files not yet identified in the PAC set.",
                          note="In-game moveset exists; not extracted per-wrestler.") if name in GAMES["wwe2k19"]["present"] else status("absent"),
        "parts": status("partial", path=f"{WH_MAIN}:teardown/wwe2k19/extracted/edit/ + Bannon muse/owner-2k-unreal DT_BannonCreationParts_2K19.json",
                        note="Generic 2K19 CAW part library IS in the repos (45-entry DataTable + 1,678 extracted files: edit/body, edit/ch, edit/head, edit/fullbody_type). Not per-wrestler — shared pool usable for any wrestler's custom version.") if name in GAMES["wwe2k19"]["present"] else status("absent"),
    }
    if name == "Big Show":
        S["wwe2k20"] = {"present": True, "evidence": "SEARCH-VERIFIED",
            "model": status("gap", route="Steam app 1015500. No 2K20 extraction exists; PAC toolchain may transfer (same engine generation). NOTE: no price in the Steam API response as of 2026-11-19 — the game may be delisted; verify before planning a purchase."),
            "moveset": status("gap", route="Same Steam route as model."),
            "parts": status("gap", route="Same Steam route as model.")}
    elif name == "Vader":
        S["wwe2k20"] = {"present": "unverified", "evidence": "UNVERIFIED",
            "note": "2K20 roster presence not verified in this run.",
            "model": status("unverified"), "moveset": status("unverified"), "parts": status("unverified")}
    else:
        S["wwe2k20"] = {"present": False, "evidence": "SEARCH-VERIFIED",
            "note": "Not on the WWE 2K20 roster (WWE-only roster).",
            "model": status("absent"), "moveset": status("absent"), "parts": status("absent")}
    # --- 2K25 / 2K26 (Vader only; Steam-gated, do NOT buy) ---
    for gid, price in [("wwe2k25", "$59.99"), ("wwe2k26", "price not checked — Mars owns the Xbox copy, not Steam")]:
        g = GAMES[gid]
        if name in g["present"]:
            S[gid] = {"present": True, "evidence": "SEARCH-VERIFIED",
                "model": status("gap", route=f"Steam app {g.get('steam_appid', 'not verified this run')} ({price}). STEAM-GATED: needs a Steam purchase + download on the Oracle VM. Do NOT buy without Mars's word. Mars owns 2K26 on Xbox only — the Xbox copy cannot be extracted.",
                                note="Newest available model+moveset for this wrestler; not extracted."),
                "moveset": status("gap", route="Same Steam route as model."),
                "parts": status("gap", route="Same Steam route as model.")}
        elif name == "Big Show":
            S[gid] = {"present": False, "evidence": "SEARCH-VERIFIED",
                "note": f"Not on the {g['name']} roster — left WWE for AEW in 2021.",
                "model": status("absent"), "moveset": status("absent"), "parts": status("absent")}
        else:
            S[gid] = {"present": False, "evidence": "SEARCH-VERIFIED",
                "note": f"Not on the {g['name']} roster (WWE-only roster).",
                "model": status("absent"), "moveset": status("absent"), "parts": status("absent")}
    # --- WrestleMania XIX (Big Show only) ---
    if name == "Big Show":
        S["wmxix"] = {"present": True, "evidence": "SEARCH-VERIFIED",
            "model": status("in_repo_unidentified", path=f"{WH_MAIN}:teardown/wmxix/wrestlers/",
                            note="127 wrestler OBJs extracted and in the repo, BUT slot-to-wrestler identity is UNMAPPED (WRESTLER-IDENTITY-MAP.md: needs owner visual ID). Big Show is one of the 127 — his slot is unknown."),
            "moveset": status("gap", route="The .mpc container is fully decoded (870 motion IDs -> 1,905 YANM clips, WMXIX-MPC-INDEX.json) but the wrestler-to-motion assignment table was NOT found (WMXIX-MPC-ASSIGNMENT-DECODE-2026-10-21.md). Open RE item.",
                              note="Per-wrestler moveset not assignable today; generic 169-move WMXIX library exists (WMXIX-MOVES.json)."),
            "parts": status("partial", path=f"{WH_MAIN}:teardown/wmxix/caw-parts/",
                            note="CAW parts catalog is in the repo (generic pool); per-wrestler parts tied to the unidentified slot.")}
    else:
        S["wmxix"] = {"present": False, "evidence": "SEARCH-VERIFIED",
            "note": "Not on the WrestleMania XIX roster (official THQ roster checked; WWF 2003 only).",
            "model": status("absent"), "moveset": status("absent"), "parts": status("absent")}
    # --- AEW Fight Forever (Big Show as Paul Wight) ---
    if name == "Big Show":
        S["aew_ff"] = {"present": True, "evidence": "SEARCH-VERIFIED",
            "note": "Playable as Paul Wight (hidden unlockable character).",
            "model": status("gap", route="Steam app 1913210. STEAM-GATED: needs the Steam download on the Oracle VM (Mars's Steam login + Guard code). No extraction exists yet."),
            "moveset": status("gap", route="Same Steam route as model."),
            "parts": status("gap", route="Same Steam route as model.")}
    else:
        S["aew_ff"] = {"present": False, "evidence": "SEARCH-VERIFIED",
            "note": "Not on the AEW Fight Forever roster.",
            "model": status("absent"), "moveset": status("absent"), "parts": status("absent")}
    # --- Fire Pro (Workshop edits for all 25; format available, data not pulled) ---
    S["firepro"] = {"present": True, "evidence": "FETCH-VERIFIED", "workshop_only": True,
        "note": "Fire Pro Wrestling World has NO licensed real wrestlers — the 25 exist only as community Steam Workshop edits (fan-made). The edit format IS decoded in the decompile.",
        "model": status("not_applicable", note="Fire Pro is 2D sprites + CAW parts — no 3D model to pull. Appearance comes through parts."),
        "moveset": status("gap", route="Steam Workshop edits for this wrestler (Steam app 564230, $29.99; Workshop download needs the game owned on Steam) + decompile format: game-reverse-engineering/main teardown/firepro/decompiled/Assembly-CSharp/EditWrestlerData.cs + WrestlerParam.cs (moveset slots) + PadDataSerializer.cs.",
                          note="Format available (FETCH-VERIFIED); per-wrestler edit files not pulled."),
        "parts": status("gap", route="Same Workshop route; appearance parts live in EditWrestlerData.appearanceData (CostumeData.cs / FormPartsData.cs in the decompile).",
                        note="Format available; per-wrestler edit files not pulled.")}
    # --- Rumble Roses (nobody) ---
    S["rumble_roses"] = {"present": False, "evidence": "SEARCH-VERIFIED",
        "note": "Rumble Roses has an all-female fictional cast (22 characters) — none of the 25 appear.",
        "model": status("absent"), "moveset": status("absent"), "parts": status("absent")}
    return S

wrestlers_out = []
for name, ms_fid, ps_fid, koc2_jp in WRESTLERS:
    assert ms_fid in NM_MS, f"No Mercy moveset {ms_fid} missing for {name}"
    assert ps_fid in NM_PS, f"No Mercy params {ps_fid} missing for {name}"
    sources = build_sources(name, ms_fid, ps_fid, koc2_jp)
    n_present = sum(1 for s in sources.values() if s.get("present") is True)
    n_models = sum(1 for s in sources.values()
                   if isinstance(s.get("model"), dict) and s["model"].get("status") in ("in_repo", "in_repo_unidentified"))
    n_movesets = sum(1 for s in sources.values()
                     if isinstance(s.get("moveset"), dict) and s["moveset"].get("status") in ("in_repo", "in_repo_raw"))
    n_parts = sum(1 for s in sources.values()
                  if isinstance(s.get("parts"), dict) and s["parts"].get("status") in ("in_repo", "partial"))
    wrestlers_out.append({
        "slug": slug(name),
        "real_name": name,
        "no_mercy_moveset_fid": ms_fid,
        "no_mercy_params_fid": ps_fid,
        # Canon fields are BLANK by design — naming is Mars's call, list by list.
        # The coordinator owns CANONIZATION_LIST.md; this index is the source of
        # truth for the "what we got" columns.
        "canon": {"canon_name": None, "bio": None, "numerology": None, "astrology": None,
                  "status": "awaiting Mars naming"},
        "counts": {"games_present": n_present,
                   "models_in_repo": n_models,
                   "movesets_in_repo": n_movesets,
                   "parts_in_repo": n_parts},
        "sources": sources,
    })

games_out = {}
for gid, g in GAMES.items():
    games_out[gid] = {k: (sorted(v) if isinstance(v, set) else v) for k, v in g.items() if k != "present"}
    games_out[gid]["wrestlers_present_count"] = len(g["present"])
    games_out[gid]["wrestlers_present"] = sorted(g["present"])
    if "unverified" in g:
        games_out[gid]["wrestlers_unverified"] = sorted(g["unverified"])

index = {
    "meta": {
        "title": "Multi-source models + movesets + parts per wrestler — Hidden 25 (No Mercy)",
        "version": "1.0",
        "date": "2026-11-19",
        "lane": "Lane F (Grok-declined-items coordinator)",
        "branch": "Bannon muse/owner-multisource",
        "rule": "Mars's rule (2026-11-19): for each wrestler, pull MODELS and MOVESETS (and PARTS) from EVERY game they appear in. Multiple models per guy, multiple movesets per guy, mix and match freely across games — a model from one game + a moveset from another is fine.",
        "canon_note": "Pulled-in wrestlers do NOT keep their real names in Bannon — they get custom canon names. Canon fields in this index are blank by design; naming is Mars's call. The coordinator owns CANONIZATION_LIST.md; this index feeds its 'what we got' columns.",
        "evidence_labels": {
            "FETCH-VERIFIED": "Checked live against a repo file, a fetched page, or the Steam API in this run.",
            "SEARCH-VERIFIED": "Confirmed via web search results (roster lists, guides) in this run.",
            "UNVERIFIED": "Not confirmed in this run — needs a roster/file check."
        },
        "status_values": {
            "in_repo": "Data is in a repo at the given path, usable as-is.",
            "in_repo_raw": "Raw data is in a repo, but needs decoding (no parser yet).",
            "in_repo_unidentified": "Data is in a repo, but which file belongs to this wrestler is unknown.",
            "partial": "A shared/generic pool is in a repo; not per-wrestler.",
            "gap": "The wrestler is in the game, but the data is not extracted. See route.",
            "none_in_game": "The game does not have this kind of data for this wrestler.",
            "not_applicable": "The concept does not apply to this game (e.g. 2D sprites have no 3D model).",
            "absent": "The wrestler is not in this game.",
            "unverified": "Presence not verified in this run."
        },
        "repos": {
            "western-heart main": "No Mercy movesets/params, 2K19 batch 1, WMXIX teardown, PAC toolchain (tools/wwe/).",
            "western-heart muse/jp-sourcing": "VPW2 full extraction (text live; binaries pending git+PAT).",
            "western-heart muse/koc2": "KoC2 teardown + parsed data (binaries in lane workdir only).",
            "Bannon muse/owner-jp-sourcing": "VPW2 moveset-layer spec + Hidden 25 record.",
            "Bannon muse/owner-koc2": "KoC2 roster/moveset-slots/systems JSONs.",
            "Bannon wwe2k-wireup": "2K moveset system: 139-move library + slots (generic, NOT per-wrestler).",
            "Bannon muse/owner-2k-unreal": "UE 175-move DataTable + 108 slots + 2K19 CAW parts (generic).",
            "game-reverse-engineering main": "Fire Pro Wrestling World C# decompile (edit-data format)."
        },
        "key_finding": "Mars's hunch was half right: we have MORE movesets than No Mercy alone (VPW2 raw movesets for 23/25), but NO per-wrestler 2K movesets exist yet for any of the 25 — the 2K work is a generic move library + editor slots. The newest per-wrestler movesets available anywhere are 2K19/2K25/2K26 for Big Show and Vader only, and those are Steam-gated extractions still to do."
    },
    "games": games_out,
    "shared_pools": [
        {"name": "2K moveset system (generic, not per-wrestler)",
         "path": "Bannon wwe2k-wireup: assets/moves/bannon_move_library.json (139 moves) + src/data/moveset2k.ts (17 categories); Bannon muse/owner-2k-unreal: DT_BannonMoves_2K.json (175 moves) + DT_BannonMovesetSlots_2K.json (108 slots) + DefaultMoveset_2K.json",
         "note": "The editor, slots, combos, paybacks and AI settings exist. No per-wrestler 2K moveset for any of the 25 is filled in — that is the gap the 2K19/2K25/2K26 extractions would fill."},
        {"name": "VPW2 animation bank + feel data (shared by all wrestlers)",
         "path": "western-heart muse/jp-sourcing: teardown/virtual-pro-wrestling-2/animations/ (6,291 clips) + moveset/move_anim_map.json (4,813 move anims) + moveset/move_damage.json (2,302 records) + moveset/reversals.json",
         "note": "toki1.json (per-move timing, 5.0 MB) did NOT land in the text pushes — pending git+PAT. The anim bank + damage tables are the shared move data any wrestler's moveset points at."},
        {"name": "2K19 CAW parts (generic pool)",
         "path": "western-heart main: teardown/wwe2k19/extracted/edit/ (1,678 files) + Bannon muse/owner-2k-unreal: DT_BannonCreationParts_2K19.json (45 entries, DecodeStatus Undecoded)",
         "note": "Parts exist as data (CNPC/YOBJ); not decoded to meshes yet."},
        {"name": "WMXIX CAW parts + move library (generic pool)",
         "path": "western-heart main: teardown/wmxix/caw-parts/ + moveset-library/movesets/WMXIX-MOVES.json (169 moves) + moveset-library/animations/WMXIX-CLIP-INDEX.json (170 clips)",
         "note": "Generic pools; per-wrestler assignment is the open item."},
        {"name": "No Mercy animation bank + move map",
         "path": "western-heart main: teardown/wwf-no-mercy/ (5,787 clips; move->AnimID map, 58 rows)",
         "note": "The hidden 25's No Mercy movesets point at this bank."},
    ],
    "wrestlers": wrestlers_out,
}

# Coverage summary
tot_present = sum(w["counts"]["games_present"] for w in wrestlers_out)
tot_models = sum(w["counts"]["models_in_repo"] for w in wrestlers_out)
tot_movesets = sum(w["counts"]["movesets_in_repo"] for w in wrestlers_out)
tot_parts = sum(w["counts"]["parts_in_repo"] for w in wrestlers_out)
index["coverage_summary"] = {
    "wrestlers": 25,
    "games_tracked": len(GAMES),
    "total_present_appearances": tot_present,
    "models_in_repo_total": tot_models,
    "movesets_in_repo_total": tot_movesets,
    "parts_in_repo_total": tot_parts,
    "per_game_present_counts": {gid: len(g["present"]) for gid, g in GAMES.items()},
    "in_repo_breakdown": {
        "no_mercy_movesets": "25/25 (moveset+params, western-heart main)",
        "vpw2_models": "23/25 (face/neck/head OBJs verified; Raven + Big Show not in VPW2)",
        "vpw2_movesets_raw": "23/25 (bit-packed files; manifest live, raw .bin pending git+PAT, no parser yet)",
        "vpw2_parts": "23/25 (4 costume slots each + ring attire + masks)",
        "koc2_roster_presence": "14/25 (models+movesets+parts all gaps — .mdl + file 02010 RE open)",
        "per_wrestler_2k_movesets": "0/25 (generic library + slots only)",
    },
}

with open(os.path.join(OUT, "assets/multisource/multisource-index.json"), "w") as f:
    json.dump(index, f, indent=1, ensure_ascii=False)
print("index bytes:", os.path.getsize(os.path.join(OUT, "assets/multisource/multisource-index.json")))

# --- Pull 1: No Mercy hidden-25 movesets (wiring-ready subset) ---
nm_pull = {
    "meta": {
        "title": "No Mercy hidden-25 movesets + params (wiring-ready subset)",
        "source": "western-heart/main teardown/wwf-no-mercy/misc/wrestler-movesets-params.json (99 movesets + 99 params); this file is the 25 hidden entries only.",
        "date": "2026-11-19", "lane": "Lane F",
        "note": "Movesets are 184-byte u16 arrays (bit-packed move data); params are 30-byte records. Decoded move lists are partial — the No Mercy move->AnimID map (58 rows) lives in the same teardown dir. Labels carry '?' because the names are the No Mercy lane's tentative identification, confirmed for 23/25 by the VPW2 mapping (Raven + Big Show have no VPW2 counterpart).",
    },
    "wrestlers": [],
}
for name, ms_fid, ps_fid, _ in WRESTLERS:
    nm_pull["wrestlers"].append({
        "real_name": name, "slug": slug(name),
        "moveset": NM_MS[ms_fid], "params": NM_PS[ps_fid],
    })
with open(os.path.join(OUT, "assets/multisource/no-mercy-hidden25-movesets.json"), "w") as f:
    json.dump(nm_pull, f, indent=1, ensure_ascii=False)
print("nm pull bytes:", os.path.getsize(os.path.join(OUT, "assets/multisource/no-mercy-hidden25-movesets.json")))

# --- Pull 2: VPW2 hidden-25 models manifest (wiring-ready) ---
vpw2_pull = {
    "meta": {
        "title": "VPW2 hidden-25 models + parts manifest (wiring-ready)",
        "source": "western-heart/muse/jp-sourcing teardown/virtual-pro-wrestling-2/roster/hidden25.json + moveset/params_moveset_manifest.json (this file is the compact per-wrestler model/parts view).",
        "date": "2026-11-19", "lane": "Lane F",
        "model_base_path": "western-heart/muse/jp-sourcing:teardown/virtual-pro-wrestling-2/models/",
        "costumes_path": "western-heart/muse/jp-sourcing:teardown/virtual-pro-wrestling-2/roster/costumes.json",
        "note": "Head triples (face/neck/head OBJ) are verified on disk for all 23. Full-body assembly needs the unlabeled body-part selection table (1,589 body-part models extracted, per-wrestler selection undocumented — gap). Mask part fids are listed per masked wrestler; the per-number mask selection is game code VPWStudio does not document. Raw moveset/params .bin files are pending the git+PAT binary push; the manifest below gives their fids.",
        "unmapped": ["Raven", "Big Show"],
    },
    "wrestlers": [],
}
for name, ms_fid, _, _ in WRESTLERS:
    h = H25_BY_NAME.get(name)
    if not h or "vpw2_id4" not in h:
        vpw2_pull["wrestlers"].append({"real_name": name, "slug": slug(name),
            "no_mercy_moveset_fid": ms_fid, "vpw2": None,
            "note": "NOT in VPW2. Do not force a match."})
        continue
    files = BY_ID4.get(h["vpw2_id4"], {})
    hm = h["head_models"]
    entry = {
        "real_name": name, "slug": slug(name),
        "no_mercy_moveset_fid": ms_fid,
        "vpw2_slot": h["vpw2_slot"], "vpw2_id4": h["vpw2_id4"],
        "vpw2_name": h["vpw2_name"], "vpw2_name_short": h["vpw2_name_short"],
        "height_cm": h["height_cm"], "weight_kg": h["weight_kg"],
        "evidence": h["evidence"],
        "models": {
            "face_obj": "models/" + hm["face_obj"], "face_fid": hm["face_fid"],
            "neck_obj": "models/" + hm["neck_obj"], "neck_fid": hm["neck_fid"],
            "head_obj": "models/" + hm["head_obj"], "head_fid": hm["head_fid"],
            "head_shape": hm["head_shape"], "hair": hm["hair"],
            "files_verified": h["model_files_verified"], "files_missing": h["model_files_missing"],
        },
        "moveset_files": {"params_fid": files.get("params"), "moveset_fid": files.get("moveset"),
                          "note": "Bit-packed; no parser yet. Raw .bin pending git+PAT push."},
        "parts": {
            "costume_slots": h["costume_slots"],
            "costume_slot0": h["costume_slot0"],
            "ring_attire_model_fids": h["ring_attire_models"],
            "masked": h["masked"],
        },
    }
    if h["masked"]:
        entry["parts"]["mask"] = {
            "mask_number": h["mask_models"]["mask_number"],
            "mask_number_name": h["mask_models"]["mask_number_name"],
            "mask_head_shape": h["mask_models"]["mask_head_shape"],
            "mask_hair_type": h["mask_models"]["mask_hair_type"],
            "mask_face_fids": h["mask_models"]["mask_face_fids"],
            "mask_sides_fids": h["mask_models"]["mask_sides_fids"],
            "mask_neck_fids": h["mask_models"]["mask_neck_fids"],
            "note": h["mask_models"]["note"],
        }
    vpw2_pull["wrestlers"].append(entry)
with open(os.path.join(OUT, "assets/multisource/vpw2-hidden25-models.json"), "w") as f:
    json.dump(vpw2_pull, f, indent=1, ensure_ascii=False)
print("vpw2 pull bytes:", os.path.getsize(os.path.join(OUT, "assets/multisource/vpw2-hidden25-models.json")))

# --- Generated coverage table (for the summary doc) ---
GAME_COLS = ["no_mercy","vpw2","koc2","wk1","wk2","tr4","aspw1","aspw2","aspw3","gg2000",
             "wwe2k19","wwe2k20","wwe2k25","wwe2k26","wmxix","aew_ff","revenge","ecw_hr",
             "smackdown_jbi","road_to_wm","firepro","rumble_roses"]
HDR = {"no_mercy":"NM","vpw2":"VPW2","koc2":"KoC2","wk1":"WK1","wk2":"WK2","tr4":"TR4",
       "aspw1":"ASPW1","aspw2":"ASPW2","aspw3":"ASPW3","gg2000":"GG2K","wwe2k19":"2K19",
       "wwe2k20":"2K20","wwe2k25":"2K25","wwe2k26":"2K26","wmxix":"XIX","aew_ff":"AEW",
       "revenge":"Rev","ecw_hr":"ECW","smackdown_jbi":"JBI","road_to_wm":"GBA","firepro":"FPW",
       "rumble_roses":"RR"}
def cell(s):
    p = s.get("present")
    if p is True:
        mo = s.get("model", {}).get("status"); ms = s.get("moveset", {}).get("status"); pa = s.get("parts", {}).get("status")
        have = []
        if mo in ("in_repo","in_repo_unidentified"): have.append("model")
        if ms in ("in_repo","in_repo_raw"): have.append("moveset")
        if pa in ("in_repo","partial"): have.append("parts")
        if not have: return "GAP"
        return "+".join(have)
    if p == "unverified": return "?"
    return "-"
lines = []
lines.append("| Wrestler | " + " | ".join(HDR[g] for g in GAME_COLS) + " | Games |")
lines.append("|---|" + "---|" * len(GAME_COLS) + "---|")
for w in wrestlers_out:
    row = [cell(w["sources"][g]) for g in GAME_COLS]
    lines.append(f"| {w['real_name']} | " + " | ".join(row) + f" | {w['counts']['games_present']} |")
lines.append("")
lines.append("Legend: `model` / `moveset` / `parts` = that piece is in a repo (see the index for the path). `GAP` = the wrestler is in the game but nothing is extracted yet. `?` = presence unverified. `-` = not in the game. Fire Pro (FPW) is Workshop edits only — format available, files not pulled.")
with open(os.path.join(WD, "work/coverage-table.md"), "w") as f:
    f.write("\n".join(lines) + "\n")
print("coverage table written")
print("TOTAL present appearances:", tot_present)
