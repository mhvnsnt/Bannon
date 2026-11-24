# God Within Sourcing — Phase 2: INVENTORY

Most recent Wrestling Empire (v1.8.0) + full Tekken 5 Devil Within.
Sourced 2026-11-20. Workdir: `~/workspace/godwithin-we-devilwithin/`
(15 MB total — docs, code, tools only; no game binaries, no ISOs).

Phase 1 (`~/workspace/godwithin-sources/`, 2026-11-20 ~10:47) pulled Wrestling
MPire 2008 Blitz3D source + Bethesda material + a Devil Within teardown. This
phase is what Mars actually ordered (~17:50 EST 2026-11-20): the MOST RECENT
Wrestling Empire, 100%, PLUS the FULL Devil Within content.

## Headline findings

1. **The most recent Wrestling Empire's full decompile was ALREADY in hand.**
   The game-reverse-engineering repo's `teardown/wrestling-empire/` (pulled
   2026-10-23, full depot 517 MB, decompiled with ilspycmd 8.2) is **v1.8.0** —
   proven from the code itself: `Characters.cs:10:
   public static float latestVersion = 1.8f;` (also `no_chars = 350`). The
   current Steam version is v1.8.0 (Steam community news, 19 Oct 2026:
   "v1.8.0 Mods"). Bannon PR #140's body saying "v1.77" is stale/wrong. No new
   Steam pull was needed. All 43 obfuscated classes are now identified (see §2).
2. **The October "no Tekken 5 tools exist" conclusion is OVERTURNED.** On
   2026-10-27, MrPrinceYL published a full static recompilation of Tekken 5 to
   Rust, including Devil Within as its own program (`devil.elf`, TK5DATA3 entry
   4), plus a 650-line technical doc, a co-op mod, and the full extraction
   pipeline. Separately, smb123w64gb/Tekken5_Tools (Sep–Oct 2026) has NUDP
   model tools + PS2 asset rip/inject. Devil Within's data archive (TK5DATA2,
   244 MB) is unencrypted and uncompressed.
3. **Devil Within's full content is documented here, not just torn down:**
   complete move lists with damage numbers (Jin + Devil Jin), the full mob list
   with HP/Force per level, all 5 stages + bosses, the rank/reward system, all
   40 Evil Symbol rewards, the story text, and the engine internals — in
   `sources/devilwithin/DEVIL_WITHIN_CONTENT.md`.

## 1. Wrestling Empire v1.8.0 — the decompile

Location: `sources/we-decompile/` (8.7 MB; fetched via GitHub API from
game-reverse-engineering repo `teardown/wrestling-empire/` — plain `git clone`
failed twice on auth even though `git ls-remote` works with the same
credential-helper config; the API raw-fetch route works).

- `decompiled/` — 86 `.cs` files, 212,870 lines (the full Assembly-CSharp
  decompile), + `Assembly-CSharp.csproj`.
- `docs/Manual.pdf` (2,605,815 B) + `docs/Manual.txt` (2,288 lines / 130,976 B,
  47 pages, extracted with pdftotext). Header: "Wrestling Empire v1.8.0
  Instruction Manual".
- `docs/Modding Guide (Creator).pdf` (922,950 B) + `.txt` (66 lines).
- `docs/Modding Guide (User).pdf` (91,145 B) + `.txt` (95 lines).
- `PULL.md` — pull record (app 1620340, depot 1620341, pulled 2026-10-23,
  full depot 517 MB, ilspycmd 8.2, 88 files).
- `v1.8.0-changelog.md` — the full Steam v1.8.0 changelog (19 Oct 2026) plus
  the changelogs back to Nov 2024, transcribed from Steam Community news.

### 1a. Version proof

- `Characters.cs:10`: `latestVersion = 1.8f`, `no_chars = 350`.
- `NEGAFEHECNL.cs` (dialogue engine) has version-gated lines for 1.77f and
  1.78f (`NAEEIFNFBBO.KJBJNGEKOGB == 1.77f`) — the code spans those versions
  with 1.8 as latest.
- Steam: v1.8.0 announced 19 Oct 2026 ("v1.8.0 Mods"); no newer version
  announced as of 2026-11-20.

### 1b. The 43 obfuscated classes — all identified

Method: string-literal + method scan of every file; results saved in
`notes-we-class-scan.json`. Identifications are verified by distinctive string
literals in each file. (The community's rename mappings — SWEAR/CLWEAR, Google
Apps Script endpoint — could cross-check these, but the endpoint is behind a
Google JS interstitial that curl can't pass; see §6 gaps.)

**The God Within core files (read these first):**

| File | Lines | What it is | Build-plan step |
|---|---|---|---|
| GIMNNPMAKNJ.cs | 7,760 | **Free-roam world builder** (`public static class`). "Measuring blocks for location=", "Divided by block", ringShape, Arcade/Cage/Deck/Fence/Fryer/House/Jukebox/Lockers/Oven/PayPhone/Podium/Punchbag. THE step-1 file. | 1 |
| World.cs | 5,673 | World/promotions (readable class) | 1, 2 |
| NEGAFEHECNL.cs | 35,625 | Promo/meeting/dialogue engine | 2, 3 |
| Character.cs | 3,419 | Character data (readable) | 2, 3 |
| Progress.cs | 3,129 | Career progression (readable) | 3, 5 |
| HJMNFNHBABO.cs | 1,441 | **Contracts system** (`static`). Full clause text: Creative Control, Downside Guarantee, Health Insurance, no-compete, pay structures. | 3 |
| LIPNHOMGGHF.cs | 3,565 | Global menu/screen-flow controller (`static`). "> Roam >", "> Card >", "> Upgrade >", screen/tab/page/musicMain/news. | 1, 4 |
| BLNKDHIGFAN.cs | 1,613 | Camera system ("Camera Focal Point", "Photo BG", "Photo Overlay") | 6 |
| GLPGLJAJJOP.cs | 203 | Save-data bootstrap ("Booted with no version data", "Generating default exhibition", "Restoring user data") | 5 |
| SaveData.cs | 1,287 | Save data (readable) | 5 |

**In-ring + systems:**

| File | Lines | What it is |
|---|---|---|
| DFOGOCNBECG.cs | 93,060 | Per-wrestler in-ring engine |
| FFCEGMEAIBP.cs | 5,682 | Match rules/finish singleton |
| MBLIOKEDHHB.cs | 2,285 | Move database |
| NJBJIIIACEP.cs | 1,008 | Scene/actor manager |
| GDFKEAMIOAG.cs | 4,665 | Weapons + vehicles (Barbed Bat, Baseball Bat, Brass Knucks, Axels/FrontWheels — v1.8.0 added cars/van/bicycle) |
| GGKBLABCJFN.cs | 4,178 | World props/furniture (Announce Desk, Bicycle, Cardboard Box, Computer Desk) |
| BFBKLJHKKGE.cs | 3,039 | News/gossip generator ("A fight erupted backstage between", "Apology Tour", "Attendance Record") |
| IMNHOCBFGHJ.cs | 2,552 | Post-show results/news (contains the real seize check) |
| BAMPCDDGJDM.cs | 2,064 | Taunt/gesture library, one method ("Beat Chest", "Belt Around Waist", "Bicep Flex", "Apply First Aid", "Ask The Question") |
| JFLEBEBCGFA.cs | 1,519 | Weapons stock/prop manager |
| HAPFAOIMGOL.cs | 1,351 | Inventory/stock ("Generating stock for first time", "Stacking") |
| BJMGCKGNCHO.cs | 1,421 | Input mapping |
| HKJOAJOKOIJ.cs | 865 | Input devices (DualSense, Joystick, Keyboard) |
| CHLPMKEGJBJ.cs | 1,176 | Audio manager (Applause, Crowd Noise, CarDoor01, Chainsaw) |
| ALIGLHEIAGO.cs | 374 | Particle manager (Cloud, Explosion, Firework, Thumbtacks, Puddle, Shards) |
| MEHJAJJNHLL.cs | 863 | Hazard/effect entity ("hitting tacks with limb", "Explosion pain", "Creating stain", "Pissing on P", "Treating") |
| DLNHHGFNIIG.cs | 375 | HUD meters (Health/Spirit Meter) |
| PFKAPGFJKHH.cs | 915 | Character creation/body parts (Faces, Hair, Hands, Legs/Footwear, Necks, Scars, "Big Jaw", "Big Nose") |
| AKFIIKOMPLL.cs | 810 | UI theme editor (Background, Border, Sheen, Slider, "Theme Speed") |
| MCDCDEBALPI.cs | 404 | UI assets/guide loader (Bundles/, Guide01–12, "Loading sprites") |
| MOIHOCAMOOE.cs | 485 | Virtual keyboard |
| NAEEIFNFBBO.cs | 920 | Global utility/random (holds the version float KJBJNGEKOGB; difficulty names Extremely Hard/Moderate/Very Hard; "Game Journalist") |
| KBNFBEFCJGO.cs | 560 | Punchbag/training-bag interactive object ("Hitting bag at hangAngle") |
| JMEDFLEMDAD.cs | 116 | Chain/rope FX (Particles/Chain_x5, Particles/Rope_x5) |
| OGAJMOPCPLJ.cs | 306 | World-object data record, no strings; referenced by GIMNNPMAKNJ as array FBEMAEDLBLN |
| JBGEBIDPBOK.cs | 58 | World trigger zone (bounds check + audio/particle on trigger + material swap) |

**Stubs / obfuscator infrastructure (no game logic):**

| File | What it is |
|---|---|
| BBADEALDKKD.cs | Enum flags (Transferable, IsConnected) |
| CMLLPNGKCKH.cs | Enum flags (Left/Right/Middle/Forward/Back) |
| CNJIOCEAADC.cs | XOR string deobfuscator (64-byte key, splits on \ue44f) |
| CPKPEEICEBJ.cs | Obfuscator stub (empty methods) |
| JACFHHDBILF.cs + OHMEJGDNGCO.cs | Unity Purchasing obfuscator (DeObfuscate with base64 blob — key material, in the repo already, do not reproduce) |
| JJDJHFJLEOJ.cs / JLHLCHCABPO.cs | Obfuscator stub types |
| LPCGIBCKCLO.cs + LPDBINKMCPP.cs | Stub classes (empty methods) |

**Readable scene classes (line counts):** Scene_Match_Setup 2,515,
Scene_Editor 1,840, Costume 1,449, Atlas 1,418, Characters 1,298 (roster data),
Scene_Calendar 894, Scene_Select_Char 806, Scene_Card 651, Roster 651,
Scene_Options 602, Scene_Database 545, Scene_Meeting 517, Card 425, Stock 418,
Scene_News 413, Scene_Finances 344, Scene_Controllers 343, Scene_Titles 338,
Scene_Game 307, Scene_Roster_Editor 303, Scene_Loading 227, Scene_Atlas 152,
Scene_Framer 138, Scene_Charts 132, SteamManager 124, Scene_Calibration 95,
Scene_Gripper 80, Scene_Trophies 71, Scene_Upgrade 69, Scene_NextWeek 69,
Scene_Map 34, Scene_Save 34, Segment 27, Clock 25, Store 5.

### 1c. v1.8.0 — what changed (Steam, 19 Oct 2026)

Full text in `sources/we-decompile/v1.8.0-changelog.md`. Headlines for God Within:
- **Expanded outside world**: 4-way junction, houses in the suburbs, trailer
  park — rentable for less than a hotel.
- **New vehicles**: every type of car, a van, a bicycle.
- Airport parks the plane further out (more roam space); plane access $100.
- New "Ripcord" and "Short Arm" move family incl. Chris Denker's "Taste Of
  Danger"; new "Devil's Horn" head move; new pointing gestures incl. a "Curse".
- "Most Falls Wins" fixed with "Intervals" for Clockwork Carnage (+5 min after
  last entrant, then Sudden Death).
- AI half as likely to leave the ring for no reason; pins harder vs popular
  healthy opponents; more moderate long-term stat changes; improved 60fps timing.

### 1d. WE modding community (GitHub, searched 2026-11-20 — 26 repos)

- `sources/IngoHHacks_SWEAR/` — SWEAR (Simple Wrestling Empire Assembly
  Renamer), BepInEx patcher. Patcher.cs read in full: renames 11-char
  all-uppercase type/method/parameter/field/property/event names using mappings
  downloaded from a Google Apps Script URL (modes `?mode=version`,
  `?mode=column&column=A/C`), cached to mappings.txt + version.txt.
- `sources/IngoHHacks_CLWEAR/` — CLWEAR (Command Line Wrestling Empire
  Assembly Remapper). Program.cs read in full: same endpoint, columns B (dev)
  / A (prod, `-p` flag) + C; renames via dnlib, adds OriginalNameAttribute.
- Notable others (NOT cloned — recorded for the build lane): JustSomeGuy1234/
  WrestlingEmpireCustomMusic (10 stars, custom character themes); IngoHHacks/
  WrestlingEmpireTemplateMod (3 stars, BepInEx template); IngoHHacks/WECCL;
  IngoHHacks/WrestlingEmpireCameraControls; DyloreAquino/
  WrestlingEmpireBookingAssistant; CassiCalamity/Wresslin-Card (card generator);
  liibang/WrestlingEmpireChineseLocalizationScript; Mrakbrlalhzar/
  Wrestling-empire-patcher. Thunderstore has a wrestling-empire ecosystem
  (thunderstore-io/ecosystem-schema has wrestling-empire.yml) + r2modman/gale
  support. The game ships BepInEx mod support.

### 1e. Bannon-side WE wiring already done (do NOT redo)

- PR #119: CPU logic tables + Atlas (bannon_atlas.h, bannon_cpu_logic.h,
  cpu_logic JSONs, gen_cpu_logic_tables.py).
- PR #120: UE wiring (BookMatch, Atlas, AI controller, WazaCraft;
  docs/MDICKIE_UE_MAP.md, WE_MODDING_SAVE_FORMAT.md).
- PR #140: WE match engine decompile + wiring (docs/WE_MATCH_ENGINE.md,
  native/include/bannon_we_match.h, bannon_we_promo.h, assets/data/we/moves.json,
  UE BannonWeMatchRules). Its body says "v1.77" — stale; the decompile is v1.8.0.
- All open, unmerged.

## 2. Tekken 5 Devil Within — full content

### 2a. The recomp (MrPrinceYL, published 2026-10-27)

- `sources/MrPrinceYL_tekken5-recomp/` (1.8 MB, cloned): "Static recompilation
  of Tekken 5 (PS2) to Rust + Bevy. Arcade History WIP." Main game playable.
  README.md (9,270 B, read in full), plan.md (9,177 B, read — GPU rasterizer
  plan, done 14 Oct), bugs.md (24,365 B, noted not read in full), play.sh/bat,
  rust/, tools/.
- `sources/MrPrinceYL_devilwithin-coop/` (2.1 MB, cloned): "Devil Within
  (Tekken 5) recompiled to Rust with local co-op, mod menu and dev menus."
  DevilWithin.md (49,341 B, 652 lines, **read in full**), README.md (8,415 B),
  coop.md (12,329 B, **read in full**), play.sh/bat, run/, rust/, tools/.
- **Both repos have NO license ("None") — reference only** (same treatment as
  BAE in phase 1).
- Pipeline (from the READMEs): `tools/ps2_extract.py` (ISO9660 → files);
  `tools/tk5data.py` (TK5DATA3.BIN table of contents, LZ decompression of
  entries 0..6; **entry 4 = Devil Within**); `tools/make_elfs.py` (one ELF per
  program: main, Arcade History titles, Devil Within as devil.elf, loader);
  `tools/iop_modules.py` (IRX modules in TK5DATA3 entry 6); Ghidra 12.1.4 +
  ghidra-cli → sheets (CSVs are the single source of truth) → Rust. Requires
  the user's own Tekken 5 (USA, SLUS-21059) ISO. No game files in the repos.
- Key engine facts (DevilWithin.md): Devil Within is its own program
  (`devil.elf`, build stamp `Feb 6 2005 16:12:50`, dev path
  `sim:/home/teg/work/data/_master/`); its data archive TK5DATA2.BIN (LBA
  2059640, 244,426,640 B) is **unencrypted and uncompressed** with a built-in
  326-entry directory; package format BDPK; textures TIM2 with GIDX marker;
  60 character profiles in char_prof.bin; enemies share the player's input path
  (AI writes into the same input buffer the pad fills); teams at figure data
  +0x300A; debug menus present but text-stripped in release; co-op mod adds
  local 2-player + split screen (engine natively supports up to 4 views).

### 2b. The content doc (synthesized here)

`sources/devilwithin/DEVIL_WITHIN_CONTENT.md` (27 KB) — the full Devil Within
design reference for the build lane, synthesized from CJ800's GameFAQs FAQ
v2.30a (13 Oct 2006), Tekken Wiki / Tekkenpedia, and the recomp docs:
- Controls + movement extras (double jump, couch dash, sidesteps, rolls).
- **Complete move lists with damage**: Jin (22 moves) + Devil Jin (24 moves,
  incl. Hellfire Blast, Roundhouse Hellfire Blast, Infernal Destruction).
- **Devil gauge system**: fills from fighting/taking hits; transform = 1.5x
  damage + 2x Force, drains health + gauge; transform pushback as escape;
  gauge resets per stage. (The daemon-core template.)
- **Combo bonus table** (5–100+ hits → 10–1,800 Force).
- **All 5 stages + bosses**: Lab A / Modified Gun Jack; Lab B / Clone-Heihachi;
  Egypt A / Ogre; Blue Ruins A / Soul Sphere arena boss (core, crystals,
  satellites, barrier + waves — this is why there is no boss4); Blue Ruins B /
  Ogre then True Ogre.
- **Objects/puzzles**: access controls, cracks, crates/towers, doors (mini-map
  colours), energy, Evil Symbols, floor switches, hover carts, pendulums,
  collapsing stone tiles.
- **Full mob list with HP/Force per level**: Droids (Adam & Eve), JACKs/JILLs,
  Super Soldiers (Duke/Regal), Ancients (Bald/Spike/Brawler Punks, Higer,
  Karura, El Diablo) — 4 groups, levels lv1–lv4, with the recomp's internal
  IDs (`tk_*`/`mon_*`) and texture-group level system.
- **Result screen**: 7 ranked aspects (clear time, Force, combo max, K.O. rate,
  total damage, boss battle, retry); rank multiplier table (S–D × Easy–Very
  Hard, 1.0–4.6); formula (Force + 5,000) × multiplier = gold.
- **Unlockables**: clear-game rewards (Devil Jin in Tekken 5, Cathedral/Final
  Stage/Final Stage 2, 1,000,000 gold, Stage Select); permanent-Devil-Jin trick
  (beat on Medium, hold L2+Select+R3); all 40 Evil Symbol → customization item
  rewards with locations; StarBlade hidden item (Stage 4-2).
- **Story**: prologue + interludes + ending (full text is FAQ §14 / recomp
  `devTextEtc/story.txt`).
- **Cut content** (verified against the disc): no boss4, cut Ogre attacks,
  missing boss5 lv2 AI, cut 2-player mode hints (`bhb_mo_multi_start` script +
  2P voice setting), test maps incl. a forest area with no files, Makino's test
  room (complete, playable), unused life-L + "luminous" items.
- The FAQ's room-by-room walkthroughs (§§08–12, ~3,200 lines) are NOT copied
  here — link kept in the doc (copyrighted FAQ text; the recomp's warp-list +
  room files give the structure).

### 2c. Tekken 5 asset tools (smb123w64gb/Tekken5_Tools)

`sources/smb123w64gb_Tekken5_Tools/` (112 KB, 21 files, fetched via GitHub API
raw; the 152 KB `LutWatch/pine_c.dll` binary was NOT fetched):
- ModelMagic: `model_nudp.py` (NUDP model format), `nudp2obj.py` (NUDP → OBJ),
  `fileRW.py`, `vifMaker.py`, `nudpReadTest.py`, `nudpReadTestHotSwap.py`.
- `NUDP.hexpat` + `BoneFIle.hexpat` (ImHex patterns).
- `TK5AssetRipPS2.py` / `TK5AssetInjectPS2.py` (rip/inject PS2 assets),
  `FileTableGetPS2.py` / `FileTableGetPS3.py` / `FileTableGet2x6.py` /
  `FileTableGet.py`, `package_fmt_pkg.py`, `decNLZ1.py`, `tk5inject.py`,
  `Tekken3Pack.py`, `tk5psp_crypt.py` / `tk5psp_dec.py`, `LutWatch/LutWatch.py`.
- No README at repo root; no licence file found in the tree. Created
  2026-09-13, pushed 2026-10-07, 2 stars.
- Other T5 GitHub finds (not pulled): gtapcfan/Tekken-5-Remix (revamp mod,
  9 stars, README is just a Discord link — thin); VictorSelkovtsk/
  Tekken5-SkinStudio (costume texture swapper, PS2 USA 1.00); MrPrinceYL/
  tekken5-t3-merge (Tekken 3 characters in the T5 recomp, WIP).

## 3. Mapping to the GOD_WITHIN build-plan steps

(From Bannon repo docs/GOD_WITHIN_mode.md via phase 1's INVENTORY.md.)

| Step | What it needs | Phase 2 source |
|---|---|---|
| 1. Open hub map (locker room → arena → parking lot → street, MDickie block-load style) | Block-based world building, location definitions, outside areas, vehicles | **GIMNNPMAKNJ.cs** (world builder: blocks, ringShape, props) + World.cs + GGKBLABCJFN.cs (props) + GDFKEAMIOAG.cs (vehicles — v1.8.0 cars/van/bicycle) + v1.8.0 changelog (4-way junction, suburbs, trailer park, rentable houses) + WE Manual (roam controls) |
| 2. Populated world (NPCs with schedule/attitude) | NPC AI, schedules, interactions, dialogue | **NEGAFEHECNL.cs** (dialogue/promo engine, 35,625 lines) + Character.cs + BFBKLJHKKGE.cs (news/gossip) + IMNHOCBFGHJ.cs (post-show results) + Progress.cs + Devil Within enemy AI (shared input path, team system, AI records — DEVIL_WITHIN_CONTENT.md §5) |
| 3. Daemon core (persona, quests, allegiance, turns escalate the daemon) | Transform meter, escalation, contracts, relationships | **Devil gauge system** (DEVIL_WITHIN_CONTENT.md §3 — fill/transform/drain/reset) + **HJMNFNHBABO.cs** (contracts: Creative Control, Downside Guarantee, Health Insurance, no-compete) + Progress.cs (career) + BAMPCDDGJDM.cs (taunts/gestures incl. "Curse") |
| 4. Backstage as space (walkable locker room/office) | Walkable interiors, props, interactions | GIMNNPMAKNJ.cs (Lockers, etc.) + GGKBLABCJFN.cs (furniture) + HAPFAOIMGOL.cs (inventory/stock) + JFLEBEBCGFA.cs (weapons stock) + KBNFBEFCJGO.cs (training punchbag) + Devil Within room/object systems (DEVIL_WITHIN_CONTENT.md §4 — doors, crates, switches, hover carts) |
| 5. Persistence (roam progress saved) | Save/load, career state, unlocks | **GLPGLJAJJOP.cs** (save bootstrap) + SaveData.cs + Progress.cs + Devil Within save rooms / checkpoints / Evil Symbol collectibles / rank system (DEVIL_WITHIN_CONTENT.md §§4, 6, 7) |
| 6. Follow-cam camType (hard-cam / follow-behind / MDickie roam) | Camera system | **BLNKDHIGFAN.cs** (camera: focal point, photo BG/overlay) + Devil Within camera facts (follows player figure; distance/height scale with body size; native multi-view support — DEVIL_WITHIN_CONTENT.md §§5, 9) |

Cross-cutting: LIPNHOMGGHF.cs (screen flow: Roam/Card/Upgrade), CHLPMKEGJBJ.cs
(audio), MEHJAJJNHLL.cs + ALIGLHEIAGO.cs (hazards/particles), DLNHHGFNIIG.cs
(HUD meters), PFKAPGFJKHH.cs (character creation), MBLIOKEDHHB.cs (move DB),
DFOGOCNBECG.cs + FFCEGMEAIBP.cs (in-ring engine + rules — already wired in
PR #140).

## 4. What is in this workdir (file counts)

| Path | Contents |
|---|---|
| `sources/we-decompile/decompiled/` | 86 .cs files, 212,870 lines + Assembly-CSharp.csproj |
| `sources/we-decompile/docs/` | Manual.pdf + Manual.txt, 2 Modding Guide PDFs + TXTs |
| `sources/we-decompile/PULL.md` | Pull record |
| `sources/we-decompile/v1.8.0-changelog.md` | Steam changelogs (this phase) |
| `sources/MrPrinceYL_tekken5-recomp/` | Full public repo clone (README, plan, bugs, play scripts, rust/, tools/) |
| `sources/MrPrinceYL_devilwithin-coop/` | Full public repo clone (DevilWithin.md, coop.md, README, play scripts, run/, rust/, tools/) |
| `sources/smb123w64gb_Tekken5_Tools/` | 21 files (NUDP + asset tools; no DLL) |
| `sources/IngoHHacks_SWEAR/` | Full public repo clone (Patcher.cs etc.) |
| `sources/IngoHHacks_CLWEAR/` | Full public repo clone (Program.cs etc.) |
| `sources/devilwithin/DEVIL_WITHIN_CONTENT.md` | Synthesized full-content doc (this phase) |
| `notes-we-class-scan.json` | The 43-class identification scan |
| `INVENTORY.md`, `PROVENANCE.md`, `WORKLOG.md`, `SHA256SUMS` | This phase's records |

Total: ~15 MB. No game binaries, no ISOs, no copyrighted game assets.

## 5. Gaps — what could NOT be sourced, and the next-best source

1. **No Tekken 5 ISO in hand.** Running the recomp pipeline (extract → Ghidra
   → sheets → Rust) or ripping Devil Within models needs the user's own Tekken 5
   (USA, SLUS-21059) ISO. Tekken 5 is NOT on Steam. Next-best: the recomp docs +
   tools + content doc here cover everything except running code and extracted
   models. Sourcing the ISO is the parent's call.
2. **TK5DATA0.BIN assets unopened.** The recomp covers code (TK5DATA3) and
   Devil Within data (TK5DATA2). TK5DATA0 (~2 GB main asset archive) has no
   public documentation. Devil Within models live in TK5DATA2 (NUDP in BDPK
   packages) — reachable once the ISO exists, via Tekken5_Tools + the recomp's
   `dw_extract.py`.
3. **Devil Within motion conversion.** `gym_*` motion files are named in the
   lists, but no public tool converts them to a modern format yet. NUDP work
   covers models; motion conversion is build-lane work.
4. **SWEAR/CLWEAR community rename mappings.** The mappings live behind a
   Google Apps Script endpoint
   (`script.google.com/macros/s/AKfycbwdvLOUsw2MfSr0itlvvqT9tk4Pn_okIMeXA-tRKUsWCYszuf5YgPhhiXHa7_hD7zBjIA/exec`,
   `?mode=version`, `?mode=column&column=A/B/C`). curl gets Google's JS
   interstitial even with redirect-following — it needs a real browser. A
   browser task can fetch columns A (prod obfuscated) / B (dev obfuscated) /
   C (readable names) and cross-check the 43 class identifications in §1b.
   The endpoint is public (the tools themselves call it unauthenticated).
   My identifications stand on their own evidence (string literals); the
   mappings would only confirm/refine names.
5. **FAQ room-by-room walkthroughs not copied.** CJ800's FAQ §§08–12 (~3,200
   lines) are copyrighted text; the live URL is recorded in
   DEVIL_WITHIN_CONTENT.md. The recomp's warp-list + room files give the
   structure; the FAQ gives the play order.
6. **WE decompile is code only.** No WE game assets (models, textures, audio)
   were pulled — the 517 MB depot pull in game-reverse-engineering is the
   decompile source; re-pulling the depot for assets is possible (Steam app
   1620340, depot 1620341, owned — 71.4 hrs played) but was out of scope for
   this sourcing phase and the VM disk is tight. The Modding Guide (Creator)
   documents the asset/mod formats.
7. **bugs.md (tekken5-recomp) not read in full.** 24 KB of recomp bug reports;
   skimmed only. Low value for sourcing; the build lane can read it when
   running the pipeline.
