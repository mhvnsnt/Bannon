# Mod-Content Hunt — Bannon Verify-and-Complete

**Lane:** mod-content-hunt · **Date:** 2026-11-19 · **Author:** Muse (subagent)
**Scope:** everything from wrestling-game modding communities EXCEPT wrestler models
(sibling lane `model-upgrade-sourcing` owns those — see `MODELS_FOR_SIBLING.md`).
**Priority order:** WWE 2K26 / 2K25 first, then every other wrestling game.

**Headline:** 1,406 unique mods catalogued from Pro Wrestling Mods (9,355 mods
searched), 154 files staged locally (~5.7 GB), plus GENESIS, smacktalks, No Mercy/AKI,
Fire Pro Workshop, Wrestling Empire, and a dozen smaller communities surveyed.
**The named target — a WWE 2K26 six-sided ring mod file — does not exist anywhere
public.** Bannon's six-sided ring is therefore original geometry built by this lane
from the real TNA dimensions (see §1), wired as a Bannon arena following PR #141.

## Contents

1. [The six-sided ring](#1-the-six-sided-ring---named-target)
2. [Pro Wrestling Mods — the main haul](#2-pro-wrestling-mods--the-main-haul)
3. [Other communities surveyed](#3-other-communities-surveyed)
4. [Formats found + how each converts to Bannon](#4-formats-found--how-each-converts-to-bannon)
5. [Login-gated — needs a browser agent](#5-login-gated--needs-a-browser-agent)
6. [Paid — needs Mars's word](#6-paid--needs-marss-word)
7. [Dead links + blocked items](#7-dead-links--blocked-items)
8. [What was NOT obtained, and why](#8-what-was-not-obtained-and-why)
9. [Files in this PR / staged locally](#9-files-in-this-pr--staged-locally)

---

## 1. The six-sided ring — named target

### 1.1 What the hunt found: no 2K26 six-sided ring mod file exists publicly

Searched everywhere a 2K26 six-sided ring mod could live:

| Source | Search | Result |
|---|---|---|
| Pro Wrestling Mods (9,355 mods, API) | "six sided", "six-sided", "hexagon", "hexagonal", "6 sided", "Impact Zone" | **0 results each** |
| Pro Wrestling Mods | "TNA" | 183 results — wrestler models (sibling's) + TNA show GFX packs (catalogued, §2) |
| Web search | 2K22/2K23/2K24/2K25/2K26 six-sided ring mod | No download found anywhere |
| WhatCulture (2022) | WWE 2K22 Create-an-Arena | Creating TNA's six-sided ring "is not available in WWE 2K22" |
| YouTube | six-sided ring mod | One Shorts clip: "WWE SVR 08 With The Six Sided Ring Mod" (https://www.youtube.com/shorts/Ib-WBXnf6qE) — **SVR 2008, not 2K26** |

**Why it doesn't exist (best explanation):** a true six-sided ring needs custom
geometry *and* custom Havok collision — Create-an-Arena can't change the ring
shape, and the 2K modding tools (CakeTools, Tribute) inject content into the
existing four-sided ring system. Nobody has published a working hexagonal ring
replacement for any 2K game.

### 1.2 The two real sources, compared

| | TNA iMPACT! (PS2, 2008) | WWE 2K26 mod scene |
|---|---|---|
| Six-sided ring | **Native** — the game ships with it | No mod file exists |
| Where it is | Oracle VM: `/home/ubuntu/sourcing/tna/tna-impact-ps2.rar` (3,516,743,481 B, RAR 5, one file: `TNA impact - Total Nonstop Action Wrestling.iso`, 3,780,509,696 B, dated 2015-10-02) | n/a |
| Status | **Blocked by the VM disk freeze** (99% full, 3.2 GB free) — extraction is follow-up work once disk is relieved | n/a |
| What it offers Bannon | The authentic TNA ring geometry + textures + match data, straight from the game that built its identity around the hexagon | Nothing for the ring itself — but the 2K26 scene *does* have TNA GFX packs, the Ultimate X match mod (staged), and Impact championship belts (staged) |

### 1.3 What Bannon got instead: an original six-sided ring

Since no mod file exists, this lane built Bannon's hexagonal ring from the
published real-world dimensions of the TNA ring:

- **18 ft corner-to-corner** inside the ropes (548.64 cm), **9 ft (274.3 cm)
  per side** — TNA used an 18 ft ring vs WWE's 20 ft (Wikipedia, "Wrestling
  ring"). Hexagon history: first regular use Toryumon 2000 Project (2001);
  TNA Jun 2004–Jan 2010, returned Jun 2014, dropped Jan 2018. AAA uses similar
  rings for Triplemania.
- **Mat 40 in (101.6 cm)** above the floor; **apron 12 in (30.5 cm)** beyond
  the ropes; **3 ropes at 20/38/56 in** (50.8/96.5/142.2 cm); **6 posts**,
  6 in dia, 60 in above the mat — the same heights Bannon already uses for
  four-sided rings.
- Kurt Angle (Sep 2026 interview): the six-sided ring is "really stiff... a
  lot smaller... you have six sides instead of four" for corners. Matt Hardy:
  each side is shorter; corners are not 90-degree. The geometry reflects that.

**Deliverables (in this PR):**

| File | What it is |
|---|---|
| `assets/reference/modhunt/glb/rings/sixsided_ring.glb` | Original procedural GLB: 6 meshes (mat, skirt, 6 posts, 6 turnbuckle pads, 18 rope segments, steel steps), 2,592 verts, 864 tris, 76,972 B, untextured PBR, Bannon orange ropes/pads. Validated with the A1 `validate_glb.py`. |
| `assets/reference/modhunt/glb/rings/build_sixsided_ring.py` | The builder script (pure Python + numpy, writes glTF 2.0 directly) — regenerate or tweak from here. |
| `assets/reference/modhunt/renders/sixsided_ring.png` | Blender EEVEE validation render (1280×720). |
| `unreal/Content/Data/Arenas/modhunt_six_sided_ring.json` | Wired arena definition, modeled on PR #141's `wwe2k19_raw.json`. Ring `"shape": "SixSided"`, `insideRopesCm` 548.64. |
| `unreal/Content/Data/Arenas/venues/modhunt_six_sided_ring.json` | Venue shell (TNA Impact Zone-style soundstage, scaled to an 8,000-capacity Bannon arena). |

**How it wires in:** Bannon's engine already supports it — `EBannonRingShape`
in `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h` is
`{ FourSided, SixSided, Octagon, None }`, and `octagon.json` is the existing
non-four-sided precedent. The arena JSON follows PR #141's pattern exactly
(same top-level keys, same ring/apron/rope structure); the four standard apron
side keys map onto the hexagon's faces, with the two extra faces reusing the
Crowd styling (noted in the JSON's canon notes). The GLB uses the same
convention as the A1 2K19 arena GLBs: ring at origin, glTF Y-up metres,
importer applies the Y-up → UE Z-up conversion.

**Follow-up (not this lane):** once the VM disk freeze lifts, extract the TNA
PS2 ISO and pull the authentic TNA ring geometry to compare against — and
upgrade — this original geometry.

![Six-sided ring render](renders/sixsided_ring.png)

---

## 2. Pro Wrestling Mods — the main haul

**Source:** https://prowrestlingmods.io — the main hub for WWE 2K modding
(9,355 mods). Searched via its public API
(`https://api.prowrestlingmods.io/api/data/2km_uploads`, public client token
embedded in the site's own HTML config). **1,406 unique items** seen;
**1,241 non-character entries** in `catalog.json` (165 character/wrestler items
handed to the sibling lane).

Download hosts across the haul: drive.google.com 455, mega.nz 367,
mediafire.com 235, patreon.com 30, others (j.gs, docs.google.com,
dl.foltzyyy.com, 1drv.ms, pixeldrain, gofile, easyupload, vynx.dev).

### 2.1 Staged locally (154 files, ~5.7 GB)

Downloaded to `~/workspace/bannon-verify-and-complete/lanes/mod-content-hunt/downloads/`
— **staged only, NOT committed** (downloaded mod binaries stay out of the repo
per the execution-risk rule). Full SHA-256 list in `manifest.json`. Inner
contents were listed metadata-only (`unzip -l` / `7z l`); nothing was
extracted or run.

**Arenas — 2K26 (6):**

| File | Size | Inner format |
|---|---|---|
| WrestleMania 42 (heisenfick, 1,123 dl) | 41.6 MB | `.cak` 239 MB + 4 `.arenaprofile` (Sat/Sun afternoon/night) |
| ERAS 2K26 (B4G.TV, 766 dl) | 126.6 MB | `.cak` + 14 `.arenaprofile` — Boston Garden 88, Collision in Korea 95, Raw 93, WCW Bash at the Beach 95, Halloween Havoc 98/99, WCW MGM, Saturday Night 94/95, Starrcade 93, World War 3, WM 10/11 |
| ARENAS FREE PACK #1 (Rev Studio, 717 dl) | 120.3 MB | `.cak` 532 MB + 7 `.arenaprofile` + `.propmaps` (Raw/SmackDown 2026, Elimination Chamber 2026) |
| WrestleMania 20 | 54.9 MB | `.cak` 94 MB + `.propmaps` |
| THE COLOSSEUM (Xeno) | 54.0 MB | `.cak` 277 MB (fbx_Colosseum_Flat) |
| gm_construct (MJey) | 24.0 MB | `.cak` 24 MB + `.arenaprofile` (Garry's Mod map as a 2K26 arena) |

**Tools (10):**

| File | Size | Inner format / what it does |
|---|---|---|
| Mod Injector v1.0.0 (DC37, 9,425 dl) | 410 KB | .NET exe + `Database/*.xml` — dataBelts/dataCharacters/dataGFX/dataRenders (the 2K data schemas, useful reference) |
| GFX Injector 2023 v1.0 (DC37, 9,141 dl) | 1.4 MB | .NET exe + database.xml |
| GFX Converter Tools [2K25] (HotavioH, 9,224 dl) | 69.5 MB | bk2Conversion v1.0.1.exe + WWE2k25 GFX Reformatter v1.0.2.exe |
| Full 60 FPS Unlock (sixZzRipZz, 3,738 dl) | 320 B | Cheat Engine table (`60 FPS Fix.CT`) |
| BoothLab 2K26 (ChucketCharls64) | 14.4 MB | BoothLab.exe 1.1.1_beta + BoothSwap manual (announce-booth editor) |
| AudienceLab 2K26 (ChucketCharls64) | 41.6 MB | AudienceLab.exe + texconv.exe (crowd/audience editor) |
| AltBelts 2K26 (ChucketCharls64) | 43.6 MB | AltBelts.exe 2.1.5_beta (championship-belt editor) |
| First Person Camera 2K26 (TheAceThatRunsThePlace, v0.1.2) | 646 KB | CakeHook plugin `fp_headcam.dlp` + `.ini` (requires CakeHook; tested on patch 1.20) |
| ToFromDDS V2 (Waldoocs) | 30.7 MB | ToFromDDS.exe (Python 3.12 bundle) + ImageMagick installer (DDS texture converter) |
| GFX Injector XML PLACEHOLDERS | 6.9 KB | XML placeholder templates |
| 2k26 Backporter (detourne_me) | 16.2 MB | Standalone .exe (2K26 → older backporter) |

**Moves (2):**

| File | Size | Inner format |
|---|---|---|
| Unlocked Moves+ 1.2 (AlexStyles, 2K25, 1,840 dl) | 42.2 MB | `.cak` 21 MB + `ratanim.adefs` 20 MB + `CAMMoveData.jsfb` 6 MB |
| Dexters Move Pack 2K26 (DEXTER, Nov 15 2026) | 1.8 MB | Per-move folders: `.move` + `Clips/*.clip` + `Defs/*.json` — 10 moves: Chaotic Dragon Suplex, Coup De Grace 2, CX '02, GourdBuster Knee Strike 2, Helluva Kick - Blue Thunder Bomb, Kyle Fletcher Scoop Slam, Powerbomb H-Bomb 1&2, Standing Shooting Star Kamigoye, Stinger Splash - Butterfly Suplex |

**Matches (3):**

| File | Size | Inner format |
|---|---|---|
| PUNJABI PRISON 2K25 (ChucketCharls64, 1,667 dl) | 4.1 MB | Bake Me: `.mcd` cage meshes + `.mtls` + `.dds` textures (bamboo cage) |
| Ultimate X 2K24 (IlSombrero) | 7.9 MB | Bake Me: `Arena/Match_types/Ladder` + textures (TNA's Ultimate X match) |
| Simple Light Tube Deathmatch Propset 2K26 (WILDJUMBO2K) | 5.3 KB | `.jsfb` propset + `LIGHTTUBE.cak` |

**Championships (2):** WWE Championship '13-'14 (2K26, 63.3 MB), IWGP
Heavyweight Championship V4 (2K25, 10.0 MB).
**Weapons (3):** JUMBO'S DEATHMATCH STARTER PACK vol.1 (WILDJUMBO2K, 17.6 MB),
GOLDEN MODDERS Move/Weapon Pack, ICEPICK RULZ! Weapons Pack.

### 2.2 Catalogued, not downloaded (1,176 items)

The full list is in `catalog.json` with page URL, download URL/host, game,
category, author, downloads, date, and Bannon-usability notes. Highlights by
category:

- **2K26 arenas (36 total):** WrestleMania 42, ERAS 2K26, ARENAS FREE PACK #1,
  WrestleMania 20, TLC 2009, CM GRIMY ARENAS PACK, WM30, gm_construct, Hell In
  A Cell 2009, Wrestlepalooza Perth 2026, Backlash 2024, Survivor Series 2009,
  One Night Stand 2008, 2K25→26 Arena Ports I/II/III (QuietTry), 2K23→26 and
  2K24→26 ports, nWo Souled Out 1997, SummerSlam 2022/2023, WM33 2K26 (JDD36),
  Backlash 2023, Night of Champions 2023 + Elimination Chamber 2022, Great
  Balls Of Fire 2017, CleanSuds Stardom Arena Pack #1, Custom Metallica Build,
  Halloween Havoc '97, JCW Arena (T-MAX-X-H), Clash of Champions '16-'17, NXT
  2023, WCW 1996 Arena Pack, NXT STAGE RAMP, THE COLOSSEUM.
- **2K25 arenas (56):** WrestleMania 34 (7,289 dl), SmackDown! vs. Raw
  (7,134), Royal Rumble 2013 (7,061), AEW Dynamite 2024 (6,621), REV'S ARENAS
  FREE PACKS #1–6, RUTHLESS AGGRESSION PACK, WCW THUNDER + NITRO BUNDLE, GRAND
  SLAM MEXICO, LUCHA UNDERGROUND TEMPLE, TRIPLEMANIA 1, AAA ORIGENES, ARENA
  MEXICO (all ChucketCharls64), ERAS GOLDEN EDITION, ATTITUDE ARENA PACK.
- **2K26 animation (12):** Tribute Move Boizzz Big Move Pack — The Ports Pack!
  (Part 1) (2,038 dl, 426 MB) and 9-9 Game Update Match (2,000 dl, 317.5 MB)
  — the biggest 2K26 move packs; Enzo Amore & Big Cass 2K18 Entrance & Victory
  Ports, Finn Bálor 2K19-2K20 Entrance Port, Elias 2K22 Stage & Ring
  Performance Ports (Foltzyyy); Brock Lesnar Entrance Pack + WWE '13 F5,
  Batista SVR 2008 Entrance, Kane 2K15 Entrance, Goldberg HCTP Entrance
  (Obi bookanobi); Brothers of Destruction Lighting Fix, Vader Mastodon
  Entrance fix (Kreator); Too Cool Victory V1.
- **2K26 GFX (125):** TNA iMPACT! '25 Show GFX, TNA iMPACT '06 Show GFX, AEW
  Show GFX Pack, Arena Logos, GFX & CALL NAMES FOR WWE2K25/2K26 (LIONHAWK),
  Monday Night Wars UI Mod, RETRO JOSHI PACK, RUMBLE ROSES GFX PACK, Mirrorball
  GFX Compilation 2, plus many per-wrestler GFX/nameplates.
- **2K26 championships (22):** AAA Championship Pack, IWGP Heavyweight
  Championship V4, Lucha Underground Championship Pack, Impact X-Division /
  World '21 / Tag Team Championships (ViciousPrism/PJ316), ECW BELT PACK.
- **2K26 weapons (11):** Chair Variants (meowfin — 42 files, 35 MB: DDS
  textures + PNGs + .mtls), 2K26 Lightsaber Pack (Reave), RUNNING WITH
  SCISSORS Weapons Pack, Halloween Pumpkin Weapon Prop, IRL BakeMe Folder.
- **Matches (18):** HIAC DEATHMATCH 2K24, Punjabi Prison 2K22/2K23,
  Elimination Chamber all arenas 2K22, Dumpster Match 2K25/2K24
  (ViciousPrism), Darby Allin Casket Match 2K23, CLASSIC STEEL CAGE MOD V2
  2K22, AEW FF Match Mods, WCW WAR GAMES 2000 V1 2K19, steel cage variants
  2K19 (Chainsaw Gnarly).
- **Moves (14) + POFO movesets (126, all 2K19):** HCTP New Moves Parts 1–7
  (a7med7assan5, YouTube links only), Antonic's pastebin moves (DomiDriver,
  Tiger Death, Spiked Michinoku Driver). POFO top: CM Punk Pofo/Moveset
  (4,087 dl), Cody Rhodes, Kenny Omega, Dominik Mysterio movesets.
- **Tools (34 total):** CakeTools 2K22 (16,655 dl — blocked, §7), Sound Editor
  (10,886 dl — dead link), TRIBUTE 2.3 (3,084 dl — dead link), TRIBUTE
  Character Adder (2,838), WWE 2K22 60 FPS Unlock Beta, Roster Modifier
  (Meta 2), Quick-Port Blender Plugin (Vynx.dev, https://vynx.dev/QuickPort),
  AUTO POSER, EVP ID & Name Editor, PSound
  (http://snailrush.online.fr/PSound/PSound201.zip), WWE 2K19 Trainer, Arena
  Builder (Vynx.dev, https://www.vynx.dev/ArenaBuilder, 282 dl), CTG Media
  Extraction Tool (SourceForge).
- **First Person Camera mod 2K26** (TheAceThatRunsThePlace, v0.1.2, tested on
  patch 1.20, requires CakeHook — free CakeHook works; CakeView 26 on Patreon).
  Page: https://prowrestlingmods.io/file/20261018231427315.
- **GFX CHAMP MAKER** (CAB2K) — free browser tool at
  https://app.gfxchampmaker.workers.dev/ — exports PNG sequences for RAD→BK2,
  titles/nameplates.
- **Keyword totals** (PWM API): arena 710, ring 534, moveset 291, titantron
  878, entrance 707, stage 335, apron 525, cage 58, weapon 118, referee 47,
  crowd 84, championship 309, belt 297, camera 27, physics 14, move pack 9.

### 2.3 MEGA batch 2 — DIED 2026-11-20 ~01:34 UTC, re-run spawned

A second MEGA batch was in flight when this report was written (T-MAX JCW
Arena, then the two Tribute move packs — 426 MB + 317.5 MB — entrance ports,
TNA GFX packs, belts, Chair Variants). **UPDATE (coordinator, 2026-11-20
~01:40 UTC): the batch never completed. It was killed mid-download at
~01:34 UTC by a platform restart (the same event that killed the
industry-pull agent and a coordinator exec in the same minute): the log
(`downloads/mega_batch2.log`) ends with an IncompleteRead on the JCW Arena
at 664,280,645 / 2,154,564,170 bytes, and /tmp (tmpfs) was wiped, taking
the script, megadl.py, and the venv with it. Its only success,
WWE2K_Backporter.exe, was already in the manifest — nothing new landed, so
no manifest/catalog push was owed and PR #146 head stayed 103cd64a. The
batch's first failure was a re-attempt of CakeTools (EiJmADqD), already
known MEGA-blocked (§7) — the re-run skips it. A re-run agent was spawned
to rebuild the tooling in this lane dir (never /tmp again) and finish the
tail; the manifest/catalog update lands with its follow-up commit.**
**UPDATE (re-run agent, 2026-11-20): the tail finished. 127 new file(s) landed (~4.8 GB), bringing the staged total to 154 files (~5.7 GB); the catalog now marks 49 items staged. All 20 tail items landed. Tooling rebuilt in this lane dir (`tools/` — venv + scripts + state), never /tmp again.**
The catalog already lists every item with its URL.

---

## 3. Other communities surveyed

### 3.1 GENESIS by 2KLive (WWE 2K19 all-in-one suite)

https://github.com/2KLive/Genesis — Pofo, Moveset, GFX injection, Smart-Regen,
Mod Package Manager with "Modding Militia Essential Arenas — 60+ arenas"
one-click install, Arena Editor in beta, JSON portability. No license stated.
v1.1.3 released 2026-11-18 ("Titantron fix, arena imports, CAWLESS/CH
Expansion safety"), 970 MB — **catalogued only, not downloaded** (budget).
README + User Guide PDF (961,920 B) staged in `downloads/genesis/`. By 2KLive
(Patreon https://patreon.com/2KLive).

### 3.2 smacktalks.org

The old-guard 2K modding forum. **My fetch was rate-limited (HTTP 429) — do
not retry blindly.** Via search results: "Get The F Back In 2K19!" Full Arena
Conversion Mod (1998–2003, replaces every WWE arena + 65+ updated movesets
and entrances — **login-gated attachments, needs browser agent**); X-Packer
(paid tool, separate license per game year — **needs Mars's word**); arena
modding wiki + hovathagod32's spreadsheet referenced.

### 3.3 No Mercy / AKI modding community

- **VPW Studio** (by freem + AKI-Club) — ROM-based modding tool, runs on real
  N64 hardware.
- **No Mercy Plus v3** (Patreon; already in the console).
- **Project Outsider / Outsider Plus** — online patcher
  https://patcher.aki.guide/outsider.html (replaces characters with legends,
  changes arenas).
- **Showdown 64** (total overhaul, extensive roster + arenas),
  **WWF Legends: Challenge 64**, **ECW overhaul** (barbed-wire matches,
  working tables), **WrestleMania X 64**
  (https://patcher.aki.guide/wmx64.html), WCW overhauls.
- Hubs: Old Skool Reunion (primary), Nextwave 64, No Mercy Zone, WldFb's
  Hacking Archive, r/N64WrestlingGames, NeoSeeker, Impact Forums. **CAWs.ws**
  (CAW instructions + forum + archive; arena modifier GameShark codes).
  Fandom community page: https://wwfnomercy.fandom.com/wiki/Community.

### 3.4 Fire Pro Wrestling World — Steam Workshop

**Move Craft DLC** (free, Steam app 1120540, June 17 2020) — build custom
moves. Workshop has thousands of custom moves (Buckshot Lariat, Meltzer
Driver, Codebreaker, Cattle Mutilation, Judas Elbow, etc. with full damage
params), edit parts (Pentagon chest base, kickpads, tattoos), rings/logos
(AEW Dynamite apron etc.), collections e.g.
https://steamcommunity.com/sharedfiles/filedetails/?id=2149091435 (FPWW League)
and ?id=2165520508 (Villain Collection). Downloading Workshop items without
Steam needs a workshop downloader — **follow-up work**.

### 3.5 Wrestling Empire (MDickie) — Steam Workshop

MOP's Underground Fight Club collection
(https://steamcommunity.com/sharedfiles/filedetails/?id=3587409922) — custom
arenas (convenience store, backstage 3-room, fancy hall, AEW Collision 2025),
No Mercy texture packs ported to Wrestling Empire, ECW pack. PC Modding
Discord: https://discord.gg/mH56AhUwPR (**login-gated**).

### 3.6 Other sites + scenes

- **rigmodels.com** — login-gated downloads (free account). WWE search: 66
  results incl. WWE War Games Cage, WWE Weekly Stage - 2021 (311,212 polys),
  WWE Smackdown Arena 2003- (462,861 polys), Wrestling Ring (719,269 polys),
  Wrestling/Boxing Ring (54,867 polys), Def Jam Arena (11,874 polys).
  Wrestler models there → sibling handoff. **Needs browser agent.**
- **Sketchfab** — "WWE Monday Night Raw Ring" by FoxnomBoy, CC Attribution,
  15.5k tris, published Nov 6 2026 —
  https://sketchfab.com/3d-models/wwe-monday-night-raw-ring-98430b81b24a4550b38a6944453e9a23.
  Download needs a Sketchfab login — **needs browser agent.**
- **Nexus Mods** — WWE 2K26 section has only "a handful of files". AEW: Fight
  Forever Nexus has CAA texture packs — e.g. WWF Attitude Era CAA pack
  (https://www.nexusmods.com/aewfightforever/mods/31; turnbuckle/apron/titantron
  textures, chunk 37, needs Hanley's mod launcher
  https://github.com/nothanley/AEW-FF-Mod-Bypass/releases/).
- **ModDB (WWE tag)** — WWE 2k14: 2k15-17 Attitude Arena Backports (Xbox 360
  RGH), Mugen Ikemen Go WWF Warzone, WWE PACK, WWAR (Hell in a Cell map).
- **GameBanana** — no WWE 2K section surfaced; 2K modding is concentrated on
  PWM + smacktalks + Patreon, not GameBanana/Nexus.
- **Daz3D wrestling** — The Fighting Ring, Z Combat Ring and Poses (Genesis
  3/8), wrestling poses — Daz store items (paid; Mars has Daz 3D Genesis
  access — check his Daz library / needs Mars's word).
- **Cults3D** — 1:12 scale wrestling arena circular truss STL, $7.99 (paid,
  3D-print file, marginal).
- **HCTP 2K26 mod community (YouTube/Discord)** — Aguila316 (tools/mods),
  Ps2 eater, Modding Generation (mods, arenas), Ranjay (arenas) — HCTP 2K26
  mod with Times Square street-fight arena; download links in pinned
  comments/Discord — **needs browser agent.**
- **WR3D 2K26 mod** (MDickie Wrestling Revolution 3D) — 320 MB, updated 2K26
  roster, new moves/textures/arenas; links via arolinks/shrinkme shorteners
  (YouTube https://www.youtube.com/watch?v=_gKSmvePkF4) — shortener links, treat
  cautiously, **needs browser agent** to resolve safely.
- **PPSSPP 2K25/2K26 mods** — fan-made PSP mods (Hady Modder et al.), ISO
  ~1.9–5.24 GB + textures — whole-game ISOs, NOT to be committed; texture
  packs potentially useful but the ISOs are out of scope for the PR.
- **discovery.onl** — link hub for mods (submissions by MrHumphrey, Grix,
  Jakey seen in YouTube descriptions) — not yet investigated.
- **PWM Discord** — early-access entrance animations (Joe) — **login-gated.**
- **Tribute / CakeView installers** — Operation Sports guide says most mod
  installers (Tribute, CakeView) require Patreon subscription; "unaware of any
  free installer similar to Tribute or CakeView" at time of writing. Note:
  TRIBUTE 2.3 was listed free on PWM but its Drive link is dead (404).

---

## 4. Formats found + how each converts to Bannon

| Format | Where it appears | What it is | Bannon conversion path |
|---|---|---|---|
| `.cak` | 2K25/2K26 mods (arenas, moves, belts, weapons) | CAK mod package — the current 2K mod container | CAK extraction (CAK Foundry / sourcing lane), then YOBJ→GLB like the 2K19 arenas |
| `.arenaprofile` | 2K26 arena mods | Tiny (~500 B) arena config | Read as JSON-ish config; map to Bannon arena JSON fields |
| `.propmaps` | 2K26 arena mods | Arena prop placement | Map to Bannon `props[]` |
| `.mcd` + `.mtls` | Bake Me folders (cages, weapons) | Mesh + material | Convert mesh to GLB; `.mtls` → PBR materials |
| `.dds` | Textures everywhere | DirectDraw Surface textures | ToFromDDS (staged) or texconv |
| `.bk2` | GFX/video (Titantrons) | Bink 2 video | bk2Conversion (in GFX Converter Tools, staged) |
| `.clip` + `.move` + `Defs/*.json` | 2K26 move packs (Dexter's) | Per-move animation clips + definitions | Retarget clips to Bannon skeleton; JSON defs → move library entries |
| `.adefs` (`ratanim.adefs`) | Unlocked Moves+ | Animation definitions (20 MB) | Decode with the ADefs tooling (ADefs Decompresser link is dead — see §7) |
| `.jsfb` | Move data, propsets | 2K data files (CAMMoveData, PropsSet) | Parse; move data → move library, propsets → arena props |
| `.dlp` | CakeHook plugins (First Person Camera) | CakeHook plugin binary | Reference only — Bannon's camera is its own system; study the approach |
| `.iggy` | 2K GFX (older) | Scaleform/GFX UI files | GFX Injector tooling |
| POFO | 2K19 movesets | 2K19 moveset format | Reference for move data; GENESIS suite handles it |
| `.pac` | 2K19 arenas | 2K19 arena container | Already solved by the A1 lane (YOBJ→GLB) |

---

## 5. Login-gated — needs a browser agent

| Item | Where | What's believed there |
|---|---|---|
| smacktalks.org — "Get The F Back In 2K19!" Full Arena Conversion Mod | https://smacktalks.org (forums) | Full 1998–2003 arena conversion + 65+ movesets/entrances; attachments need an account |
| smacktalks.org — arena modding wiki + hovathagod32's spreadsheet | https://smacktalks.org | Arena modding reference data |
| rigmodels.com — WWE/WWF/WCW arenas + rings | https://rigmodels.com | WWE War Games Cage, WWE Weekly Stage 2021, Smackdown Arena 2003-, Wrestling Ring (719k polys), Def Jam Arena — free account signup needed |
| Sketchfab — WWE Monday Night Raw Ring (FoxnomBoy, CC-BY) | https://sketchfab.com/3d-models/wwe-monday-night-raw-ring-98430b81b24a4550b38a6944453e9a23 | 15.5k-tri ring model, CC Attribution — downloadable with a free login |
| HCTP 2K26 mod community | YouTube (Aguila316, Modding Generation, Ranjay) + Discord | HCTP 2K26 mod, Times Square street-fight arena, tools; links in pinned comments/Discord |
| WR3D 2K26 mod | https://www.youtube.com/watch?v=_gKSmvePkF4 | 320 MB mod, 2K26 roster/moves/textures/arenas; shortener links need safe resolution |
| Wrestling Empire PC Modding Discord | https://discord.gg/mH56AhUwPR | Custom arenas, texture packs, ECW pack |
| PWM Discord — early-access entrance animations (Joe) | Pro Wrestling Mods Discord | Entrance animations not yet on the public site |
| Fire Pro Workshop downloads | Steam Workshop | Custom moves/parts/rings need a workshop downloader or Steam |

---

## 6. Paid — needs Mars's word

Nothing was bought. All paid items are recorded only.

| Item | Price | URL / source |
|---|---|---|
| Prince's Patreon — 2K26 arenas (Nuketown, Rust MW2, 2002 Raw/SmackDown climbable arenas, bracelet tacks weapon) | $10/month tier | Patreon (via GameRant, July 29 2026) |
| Titavius — AEW All In London '26 arena | Patreon | patreon.com (Titavius) |
| Believe That Arena — Velocity 2003 arena | Patreon | patreon.com/u39673393 |
| PWMods / Joe Mashups — character mods | Patreon | patreon.com/PWMods |
| WWE2KGFX — GFX | Patreon | patreon.com (WWE2KGFX) |
| rgn_3321 — The Rock 1999 pack | Patreon | patreon.com (rgn_3321) |
| MirrorballGFX — Hardy Boyz custom GFX | Patreon | patreon.com (MirrorballGFX) |
| PJ316 — AEW World Championship v3.1 (1,507 dl), WWE Speed Championship | Patreon | via Pro Wrestling Mods |
| JustSMash — Blood & Ash (1,561 dl), DUST Weapons Pack, Halloween Hardware | Patreon | via Pro Wrestling Mods |
| CakeView 26 (camera tool) | Patreon | https://www.patreon.com/PWMods/posts/cakeview-26-156735503 |
| X-Packer (smacktalks tool) | Paid, separate license per game year | smacktalks.org |
| Tribute / CakeView installers | Patreon subscription (per Operation Sports guide) | — |
| Daz3D — The Fighting Ring, Z Combat Ring and Poses | Daz store (paid; Mars has Daz Genesis access — check his library first) | daz3d.com |
| Cults3D — 1:12 wrestling arena truss STL | $7.99 | cults3d.com |
| 32 Patreon-linked items in `catalog.json` | Various | See `catalog.json` (`status: paid_patreon`) |

---

## 7. Dead links + blocked items

Confirmed dead — do not re-attempt without new info:

| Item | Failure |
|---|---|
| Sound Editor (TheVisitorX, 10,886 dl) | Google Drive 404 |
| TRIBUTE 2.3 (Robert, 3,084 dl) | Google Drive 404 |
| ADefs Decompresser (heelmods) | Google Drive 404 |
| OG Elimination Chamber (fixed cak) 2K26 (PrinceRare, 506 dl) | Google Drive 404 |
| 2k19 movesets & pofos megapack (BlackBen83, 3,708 dl) | MEGA folder API error -9 (not found) |

Blocked for now:

| Item | Failure |
|---|---|
| CakeTools 2K22 (sixZzRipZz, 16,655 dl — the most-downloaded 2K tool) | MEGA `EBLOCKED, User blocked` (twice, 2026-11-19). Other MEGA files download fine, so this file is likely flagged on MEGA's side. Retry later, or via a MEGA account / browser agent. |

Removed for disk budget (re-downloadable from the catalogued URLs):

| Item | Note |
|---|---|
| CleanSuds Stardom Arena Pack #1 | Download killed at ~640 MB — too big for the 2 GB lane budget |
| GFX & CALL NAMES FOR WWE2K25/2K26 (117 MB) | Downloaded, then removed to make room for the Tribute move packs |
| Monday Night Wars UI Mod (118 MB) | Downloaded, then removed to make room for the Tribute move packs |

---

## 8. What was NOT obtained, and why

- **A 2K26 six-sided ring mod file** — doesn't exist publicly (see §1). Solved
  with original Bannon geometry instead.
- **GENESIS v1.1.3 (970 MB)** — too big for the lane budget alongside the
  Tribute move packs; catalogued with URL, README + User Guide staged.
- **CakeTools 2K22** — MEGA-blocked (§7).
- **Login-gated content** — §5 (needs a browser agent; this lane has no live
  browser).
- **Paid content** — §6 (needs Mars's word).
- **TNA PS2 ring geometry** — VM disk freeze blocks extraction (§1.2).
- **Fire Pro Workshop items** — need a workshop downloader or Steam.
- **The MEGA batch 2 tail** (Tribute packs etc.) — the batch DIED
  2026-11-20 ~01:34 UTC in a platform restart (see §2.3); a re-run agent
  was spawned to finish it, and the manifest/catalog update lands with
  its follow-up commit.

---

## 9. Files in this PR / staged locally

**In the PR** (`muse/mod-content-hunt`, no merge):

| Path | What |
|---|---|
| `assets/reference/modhunt/catalog.json` | 1,241-item catalog (PWM, non-character) with URLs, formats, status, Bannon-use notes |
| `assets/reference/modhunt/manifest.json` | SHA-256 + size manifest for the 27 staged files |
| `assets/reference/modhunt/MOD_CONTENT_HUNT.md` | This report |
| `assets/reference/modhunt/MODELS_FOR_SIBLING.md` | Wrestler-model handoff to the sibling lane |
| `assets/reference/modhunt/glb/rings/sixsided_ring.glb` | Original six-sided ring GLB |
| `assets/reference/modhunt/glb/rings/build_sixsided_ring.py` | Ring builder script |
| `assets/reference/modhunt/renders/sixsided_ring.png` | Ring render (Blender EEVEE) |
| `unreal/Content/Data/Arenas/modhunt_six_sided_ring.json` | Wired six-sided ring arena |
| `unreal/Content/Data/Arenas/venues/modhunt_six_sided_ring.json` | Venue shell |

**Staged locally only** (NOT in the PR — downloaded mod binaries stay out of
the repo): `~/workspace/bannon-verify-and-complete/lanes/mod-content-hunt/downloads/`
(154 files, ~5.7 GB; see `manifest.json`). Lane workdir also holds the raw PWM
API JSONs (`api/`, 49 files), the ring builder (`ring/`), and this report.

**Sibling handoff:** `MODELS_FOR_SIBLING.md` + `MODELS_FOR_SIBLING.json`
(165 PWM character items + rigmodels lists) — the sibling model lane owns the
chase.
