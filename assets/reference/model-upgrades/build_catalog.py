"""Build the model-upgrade sourcing manifests from the coverage JSON.

Inputs:
  ../model-coverage/model_coverage.json (481 entries, coverage lane)
Outputs:
  ../model-upgrade-sourcing/manifests/parts_catalog.json
  ../model-upgrade-sourcing/manifests/internet_models.json
"""
import json
import re
import unicodedata
from pathlib import Path

HERE = Path(__file__).parent
LANE = Path("/home/hatch/workspace/bannon-verify-and-complete/lanes/model-upgrade-sourcing")
COV = Path("/home/hatch/workspace/bannon-verify-and-complete/lanes/model-coverage/model_coverage.json")

cov = json.load(open(COV))
entries = cov["entries"]

# ---------------------------------------------------------------- generic pools
GENERIC_POOLS = {
    "xix_caw_obj": {
        "source": "WrestleMania XIX CAW catalog (western-heart, branch w6/wmxix-caw-mesh, PR #1772)",
        "count": 1141,
        "usable_geometry": 1128,
        "format": "OBJ (strip, s16/64)",
        "categories": {"Man": {"Elbow": 10, "Face": 77, "Gears": 140, "Gloves": 24, "Hair": 76,
                               "Knee": 12, "Lower_Body": 63, "Shoes": 22, "Upper_Body": 238, "Wrist": 8},
                       "Woman": {"Elbow": 10, "Face": 76, "Gloves": 24, "Hair": 77,
                                 "Knee": 12, "Lower_Body": 57, "Shoes": 28, "Upper_Body": 238, "Wrist": 8}},
        "verts_total": 287044, "tris_total": 220321,
        "note": "GC-era low-poly but real creation parts. Usable as attire/body-part donors for ANY wrestler; needs re-rig to Bannon skeleton.",
    },
    "xix_caw_textures": {
        "source": "WrestleMania XIX CAW textures (western-heart, branch w6/wmxix-textures, PR #1773)",
        "count": 5613, "format": "PNG",
        "note": "Face/attire texture donors for any wrestler.",
    },
    "xix_wrestler_textures": {
        "source": "WrestleMania XIX wrestler textures (western-heart, branch w6/wmxix-textures, PR #1773)",
        "count": 3797, "slots": 77, "format": "PNG",
        "note": "77 slots; only slot 000 (Triple H) is confirmed identified.",
    },
    "xix_wrestler_obj": {
        "source": "WrestleMania XIX wrestler models (western-heart, branch w6/wmxix-clips-arenas-hhh, PR #1774)",
        "count": 126, "slots": 78, "format": "OBJ (re-triangulated strips)",
        "note": "Only slot 000 (Triple H, 499 verts / 383 tris) confirmed. Other 77 slots unidentified — a slot may match a 481 wrestler once identified.",
    },
    "nm_fragments": {
        "source": "WWF No Mercy full-ROM extraction (western-heart main, teardown/wwf-no-mercy/models/)",
        "count": 3586, "format": "OBJ fragments (max 63 verts, avg 23)",
        "by_dir": {"unlabeled": 2445, "backstage": 402, "arena": 264, "body_parts": 220,
                   "stage": 92, "lobby": 80, "face": 48, "weapon": 34, "attire_parts": 1},
        "note": "Micro-fragments, not assembled wrestlers. Body-part/face pools usable as parts reference after assembly work. 4 assembled GLBs exist (Angle, Rhyno, RVD, Austin) in bannon-glb-copy.",
    },
    "vpw2_fragments": {
        "source": "Virtual Pro Wrestling 2 (western-heart, branch muse/jp-sourcing, teardown/virtual-pro-wrestling-2/models/)",
        "count": 2470, "format": "OBJ fragments (max 64 verts, avg 23)",
        "by_dir": {"unlabeled": 1624, "face": 120, "neck": 120, "head": 120, "mask_sides": 41,
                   "mask_face": 24, "mask_neck": 12, "right_hand_model": 28, "left_hand_model": 26,
                   "ring_attire": 12, "weapon": 8, "prop": 1, "ring_post": 1},
        "note": "N64 display-list fragments. Face/head/neck triples + mask parts + ring attire are the per-wrestler build blocks; full-body part selection table is an open gap.",
    },
    "k19_glb_bodies": {
        "source": "WWE 2K19 (Bannon PR #121, branch muse/w4-2k19-glb, assets/reference/wwe2k19/)",
        "count": 2, "format": "GLB (glTF 2.0, no textures)",
        "models": [{"id": "ch10002", "likely": "The Rock", "verts": 25026, "tris": 45099,
                    "meshes": 23, "joints": 421, "bytes": 2169176},
                   {"id": "ch10102", "likely": "Stone Cold Steve Austin", "verts": 28129, "tris": 49308,
                    "meshes": 27, "joints": 433, "bytes": 2413048}],
        "note": "High-poly modern full bodies. Usable as generic male heavyweight base bodies for ANY wrestler's upgrade (re-skin/re-proportion), and as the quality bar. One animated GLB (ch10002-kick3, 110 frames) also exists.",
    },
    "k19_caw": {
        "source": "WWE 2K19 edit/ (Bannon PR #121, assets/reference/wwe2k19/extracted/edit/)",
        "count": 641, "format": "597 DDS textures + 34 .bin + 5 .cnpc + 5 .cnct",
        "note": "CAW textures + 2 big body .bin files (22.7MB + 23.4MB) + 24 fullbody_type .bin — likely CAW body model data, geometry NOT yet converted. No YOBJ meshes in edit/.",
    },
    "tekken7_fbx": {
        "source": "Tekken 7 (western-heart, branch assets/tekken7-models)",
        "models": [{"id": "king", "format": "FBX + 74 textures", "bytes": 963760, "note": "Big heavyweight build; jaguar head (mask ref)"},
                   {"id": "asuka", "format": "FBX zip", "bytes": 30300000},
                   {"id": "eddy", "format": "FBX zip", "bytes": 34500000},
                   {"id": "steve-fox", "format": "FBX zip", "bytes": 26900000, "note": "Boxer build"},
                   {"id": "xiaoyu", "format": "FBX zip", "bytes": 17400000}],
        "note": "Real high-poly models. Usable as body/reference parts (King = heavyweight; Steve Fox = boxer). Bannon also holds 383 Tekken clips + 3 skeleton JSONs (clips only, no meshes).",
    },
    "k22_mdl": {
        "source": "WWE 2K22 (Oracle VM /data/alt-sources/wwe2k22/, bf00 3.9GB + bf01 1.2GB + bf02 334MB)",
        "count": "73 unique characters, 92 .mdl in bf02",
        "format": ".mdl (JSFB-era) + .mtls + hair_ywa — NOT yet converted to GLB (separate queued job)",
        "note": "No CAW/edit dirs in bf00-bf02. Per-wrestler .mdl only for the 4 HIGH entries; other 2K22 characters are body/attire donors once conversion lands. No AJPW legends in 2K22. No Big Show in bf00-02.",
    },
    "firepro_design": {
        "source": "Fire Pro Wrestling World (sprite-based — NO 3D parts)",
        "note": "Contributes creation-system design + Workshop edit data (appearance params, moves, CPU logic) only. No 3D model parts exist for Fire Pro.",
    },
    "koc2_raw": {
        "source": "King of Colosseum 2 (VM /data/koc2/, 2.7GB; ~6,413 .mdl in KC2FIRE.001)",
        "note": "Geometry NOT decoded — needs a VIF interpreter + per-wrestler .mdl mapping (separate decoder lane). 401 of the 481 have a KoC2 model; once decoded these become attires AND upgrade references.",
    },
}

# ---------------------------------------------------------------- internet finds
# status: obtained | in-game-only | login-gated | paid | dead-link | reference | obtainable
FINDS = [
    {"id": "yuichiro-2k26-cc", "title": "CAW Creator Yuichiro — Four Pillars + Three Musketeers + Liger in WWE 2K26 Community Creations",
     "creator": "Yuichiro (@Tarokiti9191 on X, 11K followers)",
     "url": "https://ko-fi.com/ccyuichiro",
     "source": "WWE 2K26 Community Creations (in-game) / Ko-fi",
     "format": "2K26 CC save data (in-game download only)",
     "quality": "Highest-quality Misawa/Kobashi/Kawada/Taue models known to exist; commenters call his Kobashi 'BEAST'",
     "status": "in-game-only",
     "usability": "Needs 2K26 running + platform account to download. Extracting the 3D data out of a CC download into Bannon needs PC 2K26 + save-extraction tooling (no verified path yet). Mars owns 2K26 on Xbox only (save not easily extractable). Ko-fi page returned 403 to curl — needs browser agent to check free vs paid.",
     "match": ["Mitsuharu Misawa", "Kenta Kobashi", "Toshiaki Kawada", "Akira Taue", "Masahiro Chono", "Shinya Hashimoto", "Keiji Mutoh", "Jushin Thunder Liger"]},
    {"id": "misawa-2k26-massivefiend", "title": "Misawa Community Creation by MassiveFiendUlt kevin-0538 (2K26)",
     "creator": "MassiveFiendUlt kevin-0538 (via Chris Jones on Facebook)",
     "url": "https://www.facebook.com/MegaChrisJ/posts/pfbid02LjwzSc3niGLd3CqytRFc54DgPJ32FhziSWVWMsjJ4wijeqEcxnX7BaeG58nAax5Nl",
     "source": "WWE 2K26 Community Creations (in-game)", "format": "2K26 CC save data (in-game download only)",
     "quality": "Diamond rank, 4 downloads (2026-06-12); green/silver tights, white boots, silver robe",
     "status": "in-game-only",
     "usability": "In-game download only; same extraction caveat as Yuichiro.",
     "match": ["Mitsuharu Misawa"]},
    {"id": "misterfiendx-2k26", "title": "MisterFiendx 2K26 CAWs — Minoru Suzuki, Terry Funk (+ Dalton Castle, Timothy Thatcher)",
     "creator": "MisterFiendx (@misterfiendx, Instagram 2026-10-09)",
     "url": "https://www.instagram.com/misterfiendx/",
     "source": "WWE 2K26 Community Creations (Xbox/PS5/Switch 2)", "format": "2K26 CC save data (in-game download only)",
     "quality": "Not stated", "status": "in-game-only",
     "usability": "In-game download only; same extraction caveat as Yuichiro.",
     "match": ["Minoru Suzuki", "Terry Funk", "Terrance Dee Funk"]},
    {"id": "inspired-patch-1.4", "title": "WWF SmackDown! 2: Know Your Role — Inspired Patch 1.4 memory cards (9 CAW memcards)",
     "creator": "Inspired (smackdown2modded@gmail.com)",
     "url": "https://www.mediafire.com/file/anjxfzyznsvtkc5/WWF_SmackDown%21_2_-_Inspired_Patch_1.4.rar/file",
     "source": "MediaFire (direct download, verified 2026-11-19/20)", "format": "PS1 memory card .mcd, 128KB each (CAW save data: appearance params + movesets)",
     "quality": "PS1-era CAW data (appearance recipes, not 3D meshes). 9 memcards: AJPW, NJPW, JAPAN MISC, NEW IN 1.4, WCW, WWF 1999-2000 (1)/(2), WWF 2001+, WWF WOMEN",
     "status": "obtained",
     "usability": "OBTAINED — 9 .mcd files + roster list in this lane (downloads/inspired-patch-1.4/). Load in DuckStation to view the CAWs in 3D and screenshot them; CAW params are exact appearance recipes (parts/colors) for the upgrade build. The RAR also contains a 712MB patched .bin (whole-game binary) — NOT extracted, NOT committed.",
     "match": ["Mitsuharu Misawa", "Kenta Kobashi", "Toshiaki Kawada", "Genichiro Tenryu", "Hayabusa", "Jinsei Shinzaki", "Jumbo Tsuruta", "Kodo Fuyuki", "Riki Choshu", "Stan Hansen", "Antonio Inoki", "The Great Muta", "Great Sasuke", "Masahiro Chono", "Naoya Ogawa", "Shinya Hashimoto", "Tatsumi Fujinami", "Atsushi Onita", "Shoichi Funaki", "Funaki", "TAKA Michinoku", "Taka Michinoku", "Buchanan", "D'Lo Brown", "Hulk Hogan", "Hollywood Hogan", "Ric Flair", "Sting", "Diamond Dallas Page", "DDP", "Chris Jericho", "Goldberg", "Kevin Nash", "Scott Hall", "Rob Van Dam", "Kane", "The Undertaker", "Undertaker", "Chyna", "Lita", "Trish Stratus", "Stephanie McMahon", "Shane McMahon", "Vince McMahon", "The Goodfather", "Val Venis", "Steven Richards", "Michael Hayes", "Sid Vicious", "Mosh", "Thrasher", "Brian Christopher", "Essa Rios", "Scott Taylor", "Chaz", "Debra", "Ivory", "Jacqueline", "The Kat", "Tori"]},
    {"id": "firepro-misawa-1527220454", "title": "Fire Pro Workshop: [DLC] Mitsuharu Misawa (item 1527220454)",
     "creator": "Steam user 76561197983164646",
     "url": "https://steamcommunity.com/sharedfiles/filedetails/?id=1527220454",
     "source": "Steam Workshop (Fire Pro Wrestling World, app 564230)", "format": "Fire Pro edit data (appearance params, moves, CPU logic), 17,865 bytes",
     "quality": "24 subscriptions", "status": "obtainable",
     "usability": "Downloadable via SteamCMD: workshop_download_item 564230 1527220454 (needs a machine with SteamCMD + disk; VM disk frozen, sandbox Steam blocked). steamworkshopdownloader.io needs JS — flag for browser agent as backup. Edit data is appearance reference, not 3D.",
     "match": ["Mitsuharu Misawa"]},
    {"id": "firepro-ajpw-1990-1992", "title": "Fire Pro Workshop collection: AJPW 1990-1992 (Misawa, Kawada, Taue, Kobashi, Akiyama early-90s)",
     "url": "https://steamcommunity.com/sharedfiles/filedetails/?id=1108457966",
     "source": "Steam Workshop collection 1108457966", "format": "Fire Pro edit data (per-item downloads)",
     "quality": "Not stated", "status": "obtainable",
     "usability": "Collections need per-item downloads; same SteamCMD/browser-agent path as the Misawa item.",
     "match": ["Mitsuharu Misawa", "Toshiaki Kawada", "Akira Taue", "Kenta Kobashi", "Jun Akiyama"]},
    {"id": "firepro-ajpw-1998-2000", "title": "Fire Pro Workshop collection: AJPW 1998-2000 (Kobashi/Akiyama late-90s, Kawada/Taue mid-late-90s)",
     "url": "https://steamcommunity.com/sharedfiles/filedetails/?id=1108381588",
     "source": "Steam Workshop collection 1108381588", "format": "Fire Pro edit data (per-item downloads)",
     "quality": "Not stated", "status": "obtainable",
     "usability": "Collections need per-item downloads; same SteamCMD/browser-agent path as the Misawa item.",
     "match": ["Kenta Kobashi", "Jun Akiyama", "Toshiaki Kawada", "Akira Taue"]},
    {"id": "texture-encyclopedia", "title": "Smacktalks Complete Texture Encyclopedia (topic 68599) — ~2.5GB, 400+ wrestlers, 17 games",
     "creator": "RaVeN_1515 (smacktalks.org, 2017)",
     "url": "https://www.smacktalks.org/forum/topic/68599-complete-texture-encyclopedia/",
     "source": "smacktalks.org", "format": "Face + attire textures (SvR 2006-2K17, NJPW 1/2, TNA, AAA, Day of Reckoning)",
     "quality": "Single most valuable texture source for the upgrades IF recovered — covers all five priority legends + Tenryu, Tenzan, Chono, Hashimoto, Kojima, Hayabusa",
     "status": "dead-link",
     "usability": "Download link is DEAD (thread comments Mar-Dec 2025: 'File is in trash?', 'link is broken'). Needs browser agent to check for mirrors/re-uploads or contact the author.",
     "match": ["Mitsuharu Misawa", "Kenta Kobashi", "Toshiaki Kawada", "Akira Taue", "Jun Akiyama", "Genichiro Tenryu", "Hiroyoshi Tenzan", "Masahiro Chono", "Shinya Hashimoto", "Satoshi Kojima", "Hayabusa"]},
    {"id": "koc2-reshax-skstylez", "title": "ResHax: skstylez — King of Colosseum 2 Model Format + TIM2 Compression (KOC2Models.zip, File1_mdl.zip)",
     "creator": "skstylez (reshax.com)",
     "url": "https://reshax.com/profile/12254-skstylez/",
     "source": "reshax.com (forum attachments)", "format": "OBJ conversions (2 KoC2 head models) + compression scripts",
     "quality": "Work in progress — converting KoC2 head models to OBJ; compression script works for textures, NOT yet for models",
     "status": "login-gated",
     "usability": "Directly relevant to decoding the VM's 23,537 raw KoC2 .bin files. Attachments typically need login — needs browser agent to pull them + the scripts. Feed to the KoC2 decoder lane.",
     "match": []},
    {"id": "mr-ag-2k19-caws", "title": "Mr.AG CAW thread (smacktalks, WWE 2K19): Taue, Kawada, Hayabusa, Shinzaki, Sasuke, Liger, Tiger Mask W, Great Muta late 80s",
     "creator": "Mr.AG (smacktalks.org)",
     "url": "https://www.smacktalks.org/forum/",
     "source": "WWE 2K19 Community Creations (servers shut down 2022)", "format": "2K19 CC save data",
     "quality": "Not stated", "status": "login-gated",
     "usability": "2K19 CC servers are shut down — only obtainable if someone still has the save files. Needs browser agent to check the thread for save-file shares. (Tiger Mask W in the thread has no match in the 481.)",
     "match": ["Akira Taue", "Toshiaki Kawada", "Hayabusa", "Jinsei Shinzaki", "Great Sasuke", "Jushin Thunder Liger", "The Great Muta"]},
    {"id": "rebel-yell-puroresu", "title": "RebelYellPain Puroresu CAWS (smacktalks 2018-2019): Manami Toyota uploaded; Misawa/Kobashi planned",
     "creator": "RebelYellPain (smacktalks.org)",
     "url": "https://www.smacktalks.org/forum/",
     "source": "WWE 2K19 Community Creations (servers shut down 2022)", "format": "2K19 CC save data",
     "quality": "Misawa/Kobashi were asterisked (unsure) on the planned list", "status": "login-gated",
     "usability": "Same 2K19 CC shutdown caveat; needs browser agent.",
     "match": ["Mitsuharu Misawa", "Kenta Kobashi"]},
    {"id": "grreatmatu-puroresu", "title": "GrreatMatu Puroresu Caws (smacktalks): Takayama + Inoki uploaded",
     "creator": "GrreatMatu (smacktalks.org)",
     "url": "https://www.smacktalks.org/forum/",
     "source": "WWE 2K19 Community Creations (servers shut down 2022)", "format": "2K19 CC save data",
     "quality": "Not stated", "status": "login-gated",
     "usability": "Same 2K19 CC shutdown caveat; needs browser agent.",
     "match": ["Yoshihiro Takayama", "Antonio Inoki"]},
    {"id": "cawctionary-kobashi", "title": "Cawctionary III (smacktalks topic 46069, 2013): Kobashi CAW by Itachi4937 + face texture by S1ckch1",
     "creator": "Itachi4937 / S1ckch1 (smacktalks.org)",
     "url": "https://www.smacktalks.org/forum/topic/46069-cawctionary-iii/",
     "source": "smacktalks.org (WWE 2K14-era)", "format": "CAW formula + face texture",
     "quality": "2K14-era; formula + texture, not a 3D model", "status": "login-gated",
     "usability": "Needs browser agent to retrieve the files from the thread. Face texture is directly usable as reference/donor.",
     "match": ["Kenta Kobashi"]},
    {"id": "scribd-2k19-slots", "title": "Scribd 'WWE 2K19 CAW Slot Roster List': slot 413 = Kobashi, slot 477 = Misawa (modded 2K19 roster)",
     "url": "https://www.scribd.com/document/618135086/WWE-2k19-slot-list",
     "source": "Scribd (WrestlePlus/X-Packer injected CAWs)", "format": "2K19 injected-character mod pack (implied)",
     "quality": "Implies 2K19 mod packs with Kobashi/Misawa exist as injected characters",
     "status": "reference",
     "usability": "Reference only — needs browser agent to trace the mod pack itself.",
     "match": ["Kenta Kobashi", "Mitsuharu Misawa"]},
    {"id": "shabbygamer-2k22", "title": "ShabbyGamer YouTube: Misawa vs Kobashi vs Kawada vs Riki Choshu vs Go Shiozaki (WWE 2K22)",
     "creator": "ShabbyGamer (YouTube)",
     "url": "https://www.youtube.com/results?search_query=ShabbyGamer+Misawa+Kobashi+Kawada+2K22",
     "source": "WWE 2K22 Community Creations (in-game)", "format": "2K22 CC save data (in-game download only)",
     "quality": "Video evidence that 2K22 CC versions of the pillars exist", "status": "in-game-only",
     "usability": "In-game download only (2K22 CC still live). Shiozaki is not in the 481.",
     "match": ["Mitsuharu Misawa", "Kenta Kobashi", "Toshiaki Kawada", "Riki Choshu"]},
    {"id": "cc-2k25-tsuruta-hayabusa", "title": "2K25 Community Creations by 'Misawa': Jumbo Tsuruta + Hayabusa (PS5/XBSX|S)",
     "creator": "Misawa (2K25 CC creator)",
     "url": "",
     "source": "WWE 2K25 Community Creations (in-game)", "format": "2K25 CC save data (in-game download only)",
     "quality": "Not stated", "status": "in-game-only",
     "usability": "In-game download only.",
     "match": ["Jumbo Tsuruta", "Hayabusa"]},
    {"id": "cawsushi-patreon", "title": "SUSHI @CawSushi — CAW textures (Patreon)",
     "creator": "SUSHI @CawSushi (2K followers)",
     "url": "https://www.patreon.com/cw/CAWSUSHI",
     "source": "Patreon", "format": "CAW textures",
     "quality": "Not stated", "status": "paid",
     "usability": "Likely paid/gated — needs browser agent to check; if paid, needs Mars's word.",
     "match": []},
    {"id": "retro-diva-stephanie", "title": "Retro Diva Mods (kelly658, Patreon): WWF No Mercy Stephanie McMahon 2K26 model — PAID MEMBERS",
     "creator": "Retro Diva Mods / kelly658",
     "url": "https://www.patreon.com/",
     "source": "Patreon (paid tier)", "format": "2K26 model (format not stated)",
     "quality": "'MODEL CREATED BY ME'", "status": "paid",
     "usability": "PAID — needs Mars's word before any purchase. Price not stated in the post; needs browser agent to confirm price + format.",
     "match": ["Stephanie McMahon"]},
    {"id": "hctp-movesets", "title": "WWE SmackDown! Here Comes the Pain (PS2, 2003): CAW-mode moveset names incl. Kawada, Tenryu, Vader, Misawa, Kobashi, Akiyama, Inoki, Ogawa, Hashimoto",
     "url": "",
     "source": "Here Comes the Pain (PS2)", "format": "Moveset names only (not models)",
     "quality": "Moveset reference", "status": "reference",
     "usability": "Moveset names only — useful for moveset accuracy, not for models.",
     "match": ["Toshiaki Kawada", "Genichiro Tenryu", "Vader", "Mitsuharu Misawa", "Kenta Kobashi", "Jun Akiyama", "Antonio Inoki", "Naoya Ogawa", "Shinya Hashimoto"]},
    {"id": "firepro-returns-heads", "title": "Fire Pro Wrestling Returns: built-in edit heads 052 Kawada, 071 Misawa, 072 Taue, 081 Kobashi",
     "url": "https://gamefaqs.gamespot.com/ps2/920097-fire-pro-wrestling-returns/faqs",
     "source": "Fire Pro Wrestling Returns (PS2, GameFAQs guides)", "format": "Sprite edit heads (2D)",
     "quality": "Sprite reference", "status": "reference",
     "usability": "2D sprite reference for face/appearance design only.",
     "match": ["Toshiaki Kawada", "Mitsuharu Misawa", "Akira Taue", "Kenta Kobashi"]},
]

# community leads not tied to a specific wrestler (hunt tasks, not per-wrestler finds)
COMMUNITY_LEADS = [
    {"id": "prowrestlingmods-io", "title": "prowrestlingmods.io — 2K26 mod site (successor to 2kmodz.com)",
     "url": "https://prowrestlingmods.io", "status": "login-gated",
     "note": "Nuxt SPA; public API probing failed (routes 404). Needs a browser agent to search the site for Misawa/Kobashi/Kawada/Taue/Akiyama. No search-engine hits for the AJPW names on the site."},
    {"id": "2kmodz-com", "title": "2kmodz.com — older 2K mod site (direct file links work)",
     "url": "https://2kmodz.com", "status": "reference",
     "note": "Pastebin 2K19-mods list (https://pastebin.com/w2UK3qNf) catalogs many 2kmodz files; no AJPW names found in it. No search hits for the pillars on 2kmodz."},
    {"id": "nexus-2k22", "title": "Nexus Mods — WWE 2K22", "url": "https://www.nexusmods.com/wwe2k22",
     "status": "reference", "note": "Only 5 WWE 2K22 mods total — negligible."},
    {"id": "defract-cawmunity", "title": "Defract @Defract — CAW community hub (Patreon + Discord 'CAWmunity')",
     "url": "https://x.com/Defract", "status": "login-gated",
     "note": "Discord needs a browser agent. 26K followers."},
    {"id": "rebelcaws", "title": "RebelCaws @RebelCaws — WWE 2K26 CAW Creator / 3D Artist",
     "url": "https://x.com/RebelCaws", "status": "reference", "note": "10K followers. Creator lead — check their CC uploads."},
    {"id": "bantam-patreon", "title": "Bantam (Patreon) — Lio Rush 2K26 CAW praised for tattoos/likeness",
     "url": "https://www.patreon.com/", "status": "paid",
     "note": "Paid Patreon. Lio Rush is not in the 481; listed as a quality-bar creator lead."},
    {"id": "vpw-studio", "title": "VPW-Studio (freem) — VPW2 modding tool; VPW2 Freem Edition",
     "url": "https://vpw.ajworld.net/vpwstudio/", "status": "reference",
     "note": "Importing models/textures into AKI games is possible but manual. VPW2 Freem Edition adds wrestlers + English translation."},
    {"id": "aki-discords", "title": "AKI/VPW2 Discord servers: VPW2 Freem, AKI Outsiders, MPire Mall",
     "url": "", "status": "login-gated",
     "note": "Names from community text (low-trust source page, corroborated only by context). Login-gated; needs a browser agent."},
    {"id": "sketchfab-generic", "title": "Sketchfab — generic free wrestler/sumo base bodies (CC-BY)",
     "url": "https://sketchfab.com/search?q=wrestler&type=models",
     "status": "reference",
     "note": "NO Misawa/Kobashi/Kawada wrestler models on Sketchfab. Generic bases exist ('Sumo wrestler' by 3dUVpro, CC-BY, 182.8k tris; 'Wrestler [Lowpoly Mixamo Rigged Character]', free). Downloads need a free account — flag for browser agent if a generic base body is wanted."},
    {"id": "models-resource", "title": "The Models Resource — no N64 wrestling models found",
     "url": "https://www.models-resource.com/", "status": "reference",
     "note": "No VPW2/No Mercy/KoC2 entries surfaced via search."},
    {"id": "aewff-ruled-out", "title": "AEW Fight Forever — RULED OUT (no CAW upload/download at all)",
     "url": "", "status": "reference",
     "note": "Creations are local-only; the Natsuwo Suplex Kobashi-vs-Misawa video was a local CAW."},
    {"id": "op-sports-attributes", "title": "Operation Sports Hype/DC Attributes Edit Project (2K19/2K20) — attribute requests for Brody, Kobashi, Misawa, Kawada",
     "url": "", "status": "reference", "note": "Stats data, not models."},
]

# ---------------------------------------------------------------- matching
def norm(s):
    if not s:
        return ""
    s = unicodedata.normalize("NFKD", s)
    s = "".join(c for c in s if not unicodedata.combining(c))
    s = s.lower()
    s = re.sub(r"[^a-z0-9]+", " ", s)
    return re.sub(r"\s+", " ", s).strip()

# index entries by normalized identity / real_source / canon_title
by_name = {}
for e in entries:
    for field in ("identity", "real_source", "canon_title"):
        n = norm(e.get(field))
        if n:
            by_name.setdefault(n, []).append(e["canon"])

# attach finds
find_by_id = {}
for f in FINDS:
    f = dict(f)
    matched = sorted({c for name in f["match"] for c in by_name.get(norm(name), [])})
    f["canon"] = matched
    f["match_unresolved"] = [name for name in f["match"] if norm(name) not in by_name]
    find_by_id[f["id"]] = f

# per-entry internet finds
entry_finds = {e["canon"]: [] for e in entries}
for f in find_by_id.values():
    for c in f["canon"]:
        entry_finds[c].append(f["id"])

# ---------------------------------------------------------------- per-wrestler parts
def model_of(e, game):
    for m in e.get("models", []):
        if m.get("game") == game:
            return m
    return None

def build_entry(e):
    canon = e["canon"]
    tier = e.get("best_tier")
    parts = {"in_hand": {}, "generic_pools": [], "gaps": []}
    in_hand = parts["in_hand"]

    vpw2 = model_of(e, "Virtual Pro Wrestling 2")
    if vpw2 and vpw2.get("status") == "in_repo":
        in_hand["vpw2"] = {
            "tier": "LOW", "slot": vpw2.get("vpw2_slot"), "id4": vpw2.get("vpw2_id4"),
            "appearance_index": vpw2.get("appearance_index"),
            "costume_slots": vpw2.get("costume_slots"),
            "height_cm": vpw2.get("height_cm"), "weight_kg": vpw2.get("weight_kg"),
            "head_triple": bool(vpw2.get("head_triple")),
            "parts": "head triple (face/neck/head OBJ) + costume parts from the 2,470-OBJ VPW2 pool; ring_attire meshes (12) for trunks/tights",
            "note": "Kept as an attire. Full-body part selection table undocumented (open gap).",
        }
    koc2 = model_of(e, "King of Colosseum 2")
    if koc2 and koc2.get("status") == "present_undecodable":
        in_hand["koc2"] = {
            "tier": "UNDECODABLE", "usable": False,
            "versions": koc2.get("versions"),
            "note": "Geometry not decoded — needs VIF interpreter + per-wrestler .mdl mapping (decoder lane). Becomes an attire + upgrade reference once decoded.",
        }
    nm = model_of(e, "WWF No Mercy")
    if nm and nm.get("status") == "in_repo":
        in_hand["no_mercy"] = {
            "tier": "MEDIUM",
            "note": "Regular-roster defs in repo. Face OBJs are generic ('[Face] Male N') — exact per-wrestler face unmapped. Body parts from the 3,586-fragment NM pool.",
        }
    elif nm and nm.get("status") == "moveset_only_no_model":
        parts["gaps"].append("No Mercy: moveset + params only, no model/costume.")
    k22 = model_of(e, "WWE 2K22")
    if k22 and k22.get("status") == "in_hand":
        in_hand["wwe2k22"] = {
            "tier": "HIGH", "cak": k22.get("cak"), "label": k22.get("label"),
            "files": k22.get("files"), "has_base_model": k22.get("has_base_model"),
            "location": k22.get("location"),
            "note": ".mdl (JSFB-era) NOT yet converted to GLB — conversion is a separate queued job.",
        }
    xix = model_of(e, "WrestleMania XIX")
    if xix and xix.get("status") == "unconfirmed_lead":
        in_hand["wmxix_hint"] = {"tier": None, "note": xix.get("note", "")}
    # Fire Pro route
    fp = [r for r in e.get("other_routes", []) if "Fire Pro" in r.get("game", "")]
    if fp:
        in_hand["firepro_edit"] = {
            "tier": None,
            "note": "Fire Pro Workshop edit(s) exist (appearance params + moves + CPU logic) — appearance reference, NOT 3D parts.",
        }
    # pending extractions (2K26/2K25/2K20)
    pend = []
    for g in ("WWE 2K26", "WWE 2K25", "WWE 2K20"):
        m = model_of(e, g)
        if m and m.get("status") == "pending_extraction":
            pend.append(g)
    if pend:
        in_hand["pending_extraction"] = {"games": pend, "note": "Present in these games; extraction queued (2K26 -> 2K25 -> 2K24 -> 2K23 -> 2K20)."}

    # generic pools apply to everyone (with a note for Originals)
    parts["generic_pools"] = ["xix_caw_obj", "xix_caw_textures", "xix_wrestler_textures",
                              "nm_fragments", "vpw2_fragments", "k19_glb_bodies",
                              "k19_caw", "tekken7_fbx"]
    if 101 <= canon <= 132:
        parts["gaps"].append("Original (blank VPW2 CAW template, slots 98-129, shared appearance 392) — no real counterpart to upgrade TO; upgrade is a design decision, not sourcing.")

    # same-person borrow
    borrow = []
    for other in e.get("same_person_as", []):
        oe = next((x for x in entries if x["canon"] == other), None)
        if oe:
            borrow.append({"canon": other, "identity": oe.get("identity"),
                           "best_tier": oe.get("best_tier"),
                           "best": (oe.get("best") or {}).get("game"),
                           "internet_finds": entry_finds.get(other, [])})
    # model references (Fire-Pro-model entries: upgrade references only, do NOT inherit)
    refs = []
    for r in e.get("model_references", []):
        refs.append(r)
    for mp in e.get("model_person_entries", []):
        oe = next((x for x in entries if x["canon"] == mp), None)
        if oe:
            refs.append({"canon": mp, "identity": oe.get("identity"),
                         "best_tier": oe.get("best_tier"),
                         "best": (oe.get("best") or {}).get("game"),
                         "note": "Upgrade reference only — this entry does NOT inherit the model person's model."})

    # strategy line
    finds = entry_finds.get(canon, [])
    obtained = [f for f in finds if find_by_id[f]["status"] == "obtained"]
    ingame = [f for f in finds if find_by_id[f]["status"] == "in-game-only"]
    if tier == "HIGH":
        strategy = "Best version already in hand (2K22 .mdl) — convert to GLB, keep older versions as attires."
    elif tier == "MEDIUM":
        strategy = "No Mercy defs in hand — assemble from NM fragment pool + XIX CAW parts; re-check 2K19 batch 2 / 2K22 bf03-07 for a newer version."
    elif tier == "PENDING":
        strategy = "No model in hand — 2K20/2K19 extraction queued; meanwhile build from 2K19 GLB base body + XIX CAW parts."
    elif tier == "NONE":
        strategy = "No model anywhere — cheapest route is WCW/nWo Revenge (N64, AKI pipeline transfers); meanwhile build from 2K19 GLB base body + XIX CAW parts."
    elif tier == "UNDECODABLE":
        strategy = "KoC2 model exists but undecodable — rebuild from KoC2 appearance data + VPW2/XIX parts, or wait for the KoC2 decoder lane."
    else:  # LOW
        strategy = "VPW2 low-poly in hand (kept as attire) — upgrade from 2K19 GLB base body + XIX CAW parts + Tekken FBX reference."
    if obtained:
        strategy += " Internet CAW data OBTAINED (SmackDown 2 memcards) — exact appearance recipe in hand."
    elif ingame:
        strategy += " High-quality 2K Community Creation(s) exist in-game — extraction path TBD."
    if borrow:
        better = [b for b in borrow if b["best_tier"] in ("HIGH", "MEDIUM")]
        if better:
            strategy += f" Same-person variant(s) with a better model: {', '.join('#'+str(b['canon']) for b in better)}."

    return {
        "canon": canon,
        "section": e.get("section"),
        "canon_title": e.get("canon_title"),
        "identity": e.get("identity"),
        "suggested_canon_name": e.get("suggested_canon_name"),
        "best_tier": tier,
        "best": e.get("best"),
        "upgrade_needed": e.get("upgrade_needed"),
        "needs_model": e.get("needs_model"),
        "parts": parts,
        "internet_finds": finds,
        "same_person_borrow": borrow,
        "model_references": refs,
        "leads": e.get("leads", []),
        "strategy": strategy,
    }

catalog = [build_entry(e) for e in entries]

# ---------------------------------------------------------------- write outputs
outdir = LANE / "manifests"
outdir.mkdir(parents=True, exist_ok=True)

parts_doc = {
    "meta": {
        "title": "Bannon model-upgrade parts catalog — 481 canon-list wrestlers",
        "date": "2026-11-19",
        "lane": "model-upgrade-sourcing",
        "coverage_source": "lanes/model-coverage/model_coverage.json (2026-11-19)",
        "method": "Mars's upgrade method: build each upgrade from a MIX of parts from ALL games (incl. Tekken) + ALL character-creation stuff (2K creation suite, No Mercy CAW pool, XIX CAW catalog, Fire Pro parts) + modded/high-quality internet models. Old-school models are KEPT as attires; the best version is the default.",
        "generic_pools": GENERIC_POOLS,
        "counts": {
            "total": len(catalog),
            "upgrade_needed": sum(1 for c in catalog if c["upgrade_needed"]),
            "with_internet_finds": sum(1 for c in catalog if c["internet_finds"]),
            "with_obtained_internet": sum(1 for c in catalog if any(find_by_id[f]["status"] == "obtained" for f in c["internet_finds"])),
            "with_ingame_cc": sum(1 for c in catalog if any(find_by_id[f]["status"] == "in-game-only" for f in c["internet_finds"])),
        },
    },
    "entries": catalog,
}
json.dump(parts_doc, open(outdir / "parts_catalog.json", "w"), indent=1, ensure_ascii=False)

internet_doc = {
    "meta": {
        "title": "Bannon internet-model manifest — modded / high-quality wrestler models found on the internet",
        "date": "2026-11-19",
        "lane": "model-upgrade-sourcing",
        "note": "Free downloads only. Paid items are flagged 'paid — needs Mars's word'. Login-gated items are flagged 'needs browser agent'. Nothing was bought.",
    },
    "finds": list(find_by_id.values()),
    "community_leads": COMMUNITY_LEADS,
}
json.dump(internet_doc, open(outdir / "internet_models.json", "w"), indent=1, ensure_ascii=False)

# ---------------------------------------------------------------- diagnostics
print("entries:", len(catalog))
print("upgrade_needed:", parts_doc["meta"]["counts"]["upgrade_needed"])
print("with internet finds:", parts_doc["meta"]["counts"]["with_internet_finds"])
print("with obtained:", parts_doc["meta"]["counts"]["with_obtained_internet"])
print("with in-game CC:", parts_doc["meta"]["counts"]["with_ingame_cc"])
print()
for f in find_by_id.values():
    print(f"{f['id']}: canon={f['canon']} unresolved={f['match_unresolved']}")
print()
# which hidden-25 have finds?
print("hidden 25 finds:")
for c in catalog[:25]:
    if c["internet_finds"]:
        print(" #", c["canon"], c["identity"], "->", c["internet_finds"])
