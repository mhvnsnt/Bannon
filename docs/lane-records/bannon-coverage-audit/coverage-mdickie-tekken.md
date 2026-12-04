# Coverage audit: MDickie + Tekken for Bannon

**Audited:** 2026-11-20 ~22:20–23:10 EST · **Auditor:** coverage subagent (read-only)
**Integration branch checked:** `mhvnsnt/Bannon` `muse/web-upgrade` @ `2bf2c80e`
(`BANNON_v150.html` 4,319,578 B, fetched via GitHub API and grepped).
**Method note:** "wired 100%" means present AND reachable in the
integration-branch engine. Content sitting only in an open, unmerged PR
counts as **0% wired** — it is not in the game the player gets. All sizes
measured with `du --apparent-size` (logical bytes), never `df`.

## Global caveat — read this before the percentages

Mars reported the web game **unplayable on his phone** on 2026-11-20
(procedural models showing first, invisible wrestlers, freeze on fight).
So "wired" in this audit means *present + referenced in the
integration-branch engine code*, verified by grep against the fetched
`BANNON_v150.html` and the repo tree — **not** "verified working in a live
play session." PR #186's own body states "no live-game verification yet,"
and the UI themes were verified via standalone probe + staged captures
only (live-fight HUD capture still owed — VM OOM killed both attempts).
Every % below is a code-presence score, not a play-tested score.

---

## 1. Wrestling Empire (MDickie, current v1.8.0)

| Dimension | Evidence |
|---|---|
| **Files in hand** | Full decompile, **v1.8.0 proven** (`Characters.cs:10: latestVersion = 1.8f`, `no_chars = 350`). Local copy `~/workspace/godwithin-we-devilwithin/sources/we-decompile/` — **97 files, 9,985,071 B**: 86 `.cs` files, 212,870 lines + `Assembly-CSharp.csproj`; `docs/Manual.pdf` (2,605,815 B, header "Wrestling Empire v1.8.0 Instruction Manual") + `Manual.txt`; 2 Modding Guide PDFs; `PULL.md` (Steam app 1620340, depot 1620341, pulled 2026-10-23, full depot 517 MB, ilspycmd 8.2); `v1.8.0-changelog.md`. **43 obfuscated classes identified** (`notes-we-class-scan.json`, 86 entries) incl. free-roam world builder `GIMNNPMAKNJ.cs` (7,760 lines), contracts `HJMNFNHBABO.cs`, screen-flow `LIPNHOMGGHF.cs`, camera `BLNKDHIGFAN.cs`, weapons+vehicles `GDFKEAMIOAG.cs`. Game-reverse-engineering repo `teardown/wrestling-empire/`: 93 files / 88 `.cs` (tree API was truncated, so these are lower bounds; local copy has 86 `.cs` — 2-file discrepancy, unreconciled). No WE game assets (models/textures/audio) pulled — code only. |
| **In the repo** | Decompile lives in **game-reverse-engineering** (landed). In **Bannon** `muse/web-upgrade`: only 2 reference files — `assets/reference/other-games/gre-wrestling-empire/INDEX-decompiled.csv` + `PULL.md` (3,939 B total). WE wiring PRs all **open, unmerged**: **#119** (Atlas + CPU logic, `muse/w3-mdickie` @ 370b262e, 18 files, +14,120) — native C++ only; **#120** (UE wiring, `muse/w3-mdickie-ue` @ af9ce752, 26 files) — UE only; **#140** (WE match engine, `muse/w3b-we-match-engine` @ 4e62ba21, 17 files, `bannon_we_match.h`, `bannon_we_promo.h`, `assets/data/we/moves.json`, `docs/WE_MATCH_ENGINE.md`) — native + UE only. **None of #119/#120/#140's files exist on `muse/web-upgrade`** (verified via recursive tree API — 0 hits for `bannon_we_match`, `bannon_atlas`, `WE_MATCH_ENGINE`, `assets/data/we/`). **PR #186** (God Within WE v1.8.0 + Devil Within, `muse/godwithin-we-dw` @ c160aef9, open, 7 files, +2,845/−2): brick `tools/godwithin-we-dw/BANNON_GODWITHIN_WE_DW.js` (728 lines, verified on-branch: `camType` ×13, `gauge` ×30, `gauntlet` ×38, Evil Symbols ×8, `DAEMON_DMG` ×4), `assets/data/godwithin/we-v180.json` (11,720 B), `devilwithin.json` (26,511 B), `docs/GOD_WITHIN_WE_DEVILWITHIN.md`, harness (65/65 claimed in PR body — **not independently re-run by this audit**), +733 lines into both HTML files. **PR #181** (`muse/ui-themes` @ 5241ffcf, open, 43 files) holds the 8th theme `we` (current WE v1.8.0, palette file-verified from `LIPNHOMGGHF.cs`/`DLNHHGFNIIG.cs`/`AKFIIKOMPLL.cs`); **PR #182** (`muse/menu-layouts` @ d6daf8fa, open, 24 files) holds the `we` menu layout — the rate-limited follow-up **did land** (commit `d6daf8fa` "Menu layouts v1.1: add Wrestling Empire (v1.8.0) as the 8th layout"). |
| **Wired 100% in game** | **Partial — the WE *systems* are largely wired in original-code JS bricks on the integration branch; the v1.8.0 *deltas* are not.** Verified in `BANNON_v150.html` @ `2bf2c80e`: `BANNON_LIFE` ×34 (clock, needs, money, 65 places, travel, arrest, hospital, sleep), `BANNON_UNIVERSE` ×63 (contracts, promos, rivalries, turns, teams), `BANNON_LEGACY` ×8 (per-stat training, meetings), `BANNON_GODWITHIN` ×16 + `OPEN_WORLD` ×2 (roam spine, home-location start), `BANNON_WORLD` ×19 (loads `assets/models/env/mdickie/world/venues.json`; CITY tiles `city_block.glb`, JAIL = The Yard `jail_cell.glb`). MDickie env assets in repo: **322 GLBs, 212,661,851 B** (303 under `world/`, incl. 137 `ht3/`). **NOT on the integration branch** (`GODWITHIN_WE_DW` ×0, `BANNON_UI_THEMES` ×0, `BANNON_MENU_LAYOUTS` ×0, `camType` ×0): v1.8.0 junction/suburbs/trailer park, vehicles, rentable houses, plane access, the 12 contract clauses, Devil gauge, camType selector, WE theme + layout — all in open PRs #186/#181/#182 only. **Live bug on the branch:** `BANNON_GODWITHIN` returns `{start, stop, talk, challenge, isActive}` — `nearestNPC` is **not** exported, so `OPEN_WORLD`'s TALK (QUEST) and BRAWL buttons (lines 44749–44756) silently do nothing. PR #186 fixes it; the fix is unmerged. |
| **% wired** | **~55%** — method: mean of the 6 God Within build-plan steps scored on the integration branch only (1 hub 80%, 2 populated world 70%, 3 daemon core 40%, 4 backstage-as-space 75%, 5 persistence 60%, 6 camera 50% = 62%), discounted for unmerged v1.8.0 deltas + zero live-play verification. |
| **What's missing** | Merge #186 (v1.8.0 zones/vehicles/houses/clauses/gauge/camType + nearestNPC fix), #181 + #182 (WE theme/layout), #119/#120/#140 (native/UE match engine + Atlas — different engine, not the web game); WE game assets (models/textures/audio) never pulled; live-play verification of all of it. |

## 2. Hard Time (MDickie, PC 2007)

| Dimension | Evidence |
|---|---|
| **Files in hand** | **18 `.bb` files, 798,182 B** in `~/workspace/godwithin-sources/sources/mdickie/extracted/games/hardtime/` (`Crimes.bb`, `Missions.bb`, `World.bb`, `Menus.bb`, `Gameplay.bb`, `Promos.bb`, `Moves.bb`, `Weapons.bb`, …). Part of the 28-game pull (see §3). Hard Time III (Unity era): no source — only the catalog `assets/mdickie_extracted/hard_time_iii_catalog.json` in the Bannon repo + 137 extracted `ht3/` world GLBs. |
| **In the repo** | **No Hard Time (2007) files in Bannon at all** — 0 `.bb` files in the repo (policy, see §3), no Hard Time ASTs in `tools/bbparse/out/` (the 16 ASTs are wm2008ce files), no `hardtime` paths on `muse/web-upgrade`. Its only repo presence is the UI theme `hardtime` + menu layout in open PRs **#181/#182** (colors file-verified from `hardtime/Menus.bb` + `Gameplay.bb`; evidence PNGs `hud-hardtime.png`, `menu-hardtime.png` in both PRs) and the Hard Time III catalog + GLBs. |
| **Wired 100% in game** | **Hard Time (2007) systems: 0%.** Nothing from `Crimes.bb`/`Missions.bb`/prison-schedule is wired. What IS wired is Hard Time III's *world assets*: JAIL = The Yard (`jail_cell.glb` tiled ×3) and CITY streets are live God Within roam locations via `BANNON_WORLD` (see §1). The `hardtime` theme/layout exist only in unmerged PRs. |
| **% wired** | **~15%** — method: the 2007 game's systems (crime/missions/schedule) 0%; HT3 world assets wired (~80% of the "world" half); UI skin exists but unmerged. |
| **What's missing** | Any wiring of the 2007 prison systems (crime, missions, schedule-driven NPC life in a facility — the closest MDickie analogue to a populated roam world); merge #181/#182 for the theme/layout; Hard Time III source was never released (Unity extraction only). |

## 3. The 28-game MDickie Blitz3D source pull

| Dimension | Evidence |
|---|---|
| **Files in hand** | `~/workspace/godwithin-sources/` — **89,221,223 B total** (86 MB), **~1,197 files** (SHA256 manifest covers 1,133 — manifest predates later additions). MDickie portion: **44,898,532 B**; Bethesda portion 44,122,406 B (xEdit etc., not this audit's games). The 28 games in `sources/mdickie/extracted/games/` (28 dirs): **436 `.bb` files, case-insensitive** (388 lowercase `.bb` + 48 uppercase `.BB` — the inventory's 436 is correct; a lowercase-only count reads 388), **~614,197 lines** (510,335 lowercase-only). Flagship: `wm2008ce`/`wm2008me` (29 files each) with the four base-logic files `World.bb` (1,886 lines), `Meetings.bb` (4,912), `Promos.bb` (4,467), `Career.bb` (1,736). Original archives kept: `mdickie_sourcecodes.rar` (4,746,075 B) + `MDickie Source Code Archives.rar` (4,557,423 B) + `hardtime_code.zip` (144,326 B). Also the official Unity modding guide PDF (1,064,320 B, Wrestling Empire + Hard Time III). Licence: author-released for **modding and study only**. |
| **In the repo** | **0 `.bb` files in Bannon — deliberate.** `tools/bbparse/README.md` states: "we do NOT commit the `.bb` files — they're a third party's copyrighted game. We keep the transformative, factual structural data." What IS in the repo (`tools/bbparse/`, `muse/web-upgrade`, 20 paths, `out/` 17 files / 186,460 B): the `bbparse.mjs` ingester + `gen_mdickie_moves.cjs`, **16 ASTs** (AI, Anims, Attacks, Career, Gameplay, Meetings, Moves, Negotiations, News, Promos, Teams, Tournaments, Values, World + `_index.json`), `moves_catalog.json` (**191 moves** with frame ranges + position tags), `surrounding_systems.json`. All 16 ASTs are **wm2008ce files only** — 16 of its 29 files; the other 27 games have no ASTs. **Policy flag:** this no-`.bb` rule predates Mars's 2026-11-20 ~13:30 rule change ("raw files CAN go in the repo, split into ≤100MB pieces" — the old no-whole-game-binaries line was AI-written, not his, and is removed). Under the current rule the `.bb` source *could* land; nobody has landed it. |
| **Wired 100% in game** | **wm2008ce partially; the other 27 games effectively 0%.** Wired from wm2008ce: the move taxonomy (191-move catalog → the engine's move DB/routing), the Promos.bb allegiance model (visible in `BANNON_UNIVERSE.allegianceOf`: "Alliance = faces, Corporate/Agents = heels"), the Meetings/Career/World concepts behind LIFE/UNIVERSE/LEGACY. UI themes `wm2008` + `wencore` (colors file-verified from `Menus.bb`/`Gameplay.bb`) exist only in unmerged PRs #181/#182. The other 27 games (Remix, Encore, Reach, Popscene, Prophet, etc.) are **studied only** — inventory table + file counts, no ASTs, no wiring. |
| **% wired** | **~10%** — method: 16 of 436 `.bb` files distilled into the repo (4%) + wm2008ce's systems partially wired in the engine, 27 of 28 games at 0%. |
| **What's missing** | AST/distillation of the other 27 games (esp. Remix 2011, the most refined Blitz3D version, and Hard Time — see §2); a decision on landing the raw `.bb` under Mars's current repo-in-pieces rule; merge #181/#182 for the wm2008/wencore themes. |

## 4. Tekken 5 — incl. Devil Within mode

| Dimension | Evidence |
|---|---|
| **Files in hand** | **NO Tekken 5 ISO in hand — the blocker (see below).** What exists, all in `~/workspace/godwithin-we-devilwithin/sources/` (workdir total 13,778,928 B): **MrPrinceYL static recompilation** — `MrPrinceYL_tekken5-recomp/` (113 files, 1,567,347 B: README, plan, bugs, `rust/`, `tools/` — extract → Ghidra → sheets → Rust pipeline; Devil Within is its own program, `devil.elf`, TK5DATA3 entry 4) + `MrPrinceYL_devilwithin-coop/` (123 files, 1,806,705 B: `DevilWithin.md` 652 lines read in full, co-op mod, dev menus). Both repos have **no licence — reference only**. **Tekken5_Tools** — `smb123w64gb_Tekken5_Tools/` (21 files, 64,897 B: NUDP model tools `model_nudp.py`/`nudp2obj.py`, `TK5AssetRipPS2.py`/`TK5AssetInjectPS2.py`, file-table getters; the 152 KB `LutWatch/pine_c.dll` binary was NOT fetched). **Content doc** — `sources/devilwithin/DEVIL_WITHIN_CONTENT.md` (27,254 B): full move lists with damage (Jin 22 moves, Devil Jin 24), Devil gauge system, combo Force table, all 5 stages + bosses, full mob list with HP/Force per level (30 mobs), rank formula `(Force + 5,000) × multiplier`, all 40 Evil Symbol rewards, story text, cut content. Engine facts: TK5DATA2.BIN (244,426,640 B) is unencrypted/uncompressed with a 326-entry directory; BDPK packages; NUDP models; `gym_*` motion files have **no public converter**. (Per task constraint, nothing under `sources/MrPrinceYL_*/` or `sources/IngoHHacks_*/` was run, built, imported or executed — read and counted only.) |
| **In the repo** | **Devil Within moveset wired for one wrestler:** `assets/moves/moveset_sources.json` (467,221 B, `muse/web-upgrade`) — Pantera `tekken5_dw`: **54 moves, 54 baked clips, 100% clip coverage** (verified: every clip ref resolves to a file in `assets/moves/clips/`, 54 `T5DW_PANTERA_*.json` files). `tools/tekken/` (7 files, 171,323 B): `skeletons/t5_dw.json` (21-joint DW rig) + `whanim_to_bannon.py` converter (handles `wh-dw-moves/1` packs; gates T1–T5 all PASS 2026-11-19). **The DW *mode* is PR-only:** PR **#186** (open) adds `assets/data/godwithin/devilwithin.json` (26,511 B — moves+damage, stages+bosses, 30 mobs, rank tables, 40 Evil Symbols) + the gauntlet/gauge in the `BANNON_GODWITHIN_WE_DW` brick. No `devilwithin` paths exist on `muse/web-upgrade`. |
| **Wired 100% in game** | **Moves: yes, for Pantera only. Mode: no. Models: no.** Pantera's 54 DW moves animate through the `BANNON_MOVESET_SOURCES` brick (registry → variety pools → `loadClipFor` → baked clip JSONs; all 54 clips resolve). The 5-stage gauntlet, mobs, bosses, Devil gauge, Evil Symbols exist only in unmerged PR #186 — and there they are **data + Bannon-body stand-ins**, because real DW models need the ISO. The 1.5x daemon damage in #186 is a flag (`window.BANNON_DAEMON_DMG_MULT`), not patched into the hit path. Yukihyō has no DW moveset. |
| **% wired** | **~35%** — method: the DW surface split three ways — moves 100% (1 wrestler), mode systems 0% on the branch (PR-only), models/motions 0% (ISO-blocked). |
| **What's missing** | **THE ISO — the single hard blocker.** Mars's own Tekken 5 (USA, SLUS-21059) disc/ISO was asked for and is still unanswered. Without it: no DW models (NUDP in TK5DATA2), no motions (`gym_*` files, and no public converter exists anyway), no running the recomp pipeline. Also: merge #186; extend the DW moveset beyond Pantera; build the `gym_*` motion converter (build-lane work, no public tool exists). |

## 5. Tekken 7

| Dimension | Evidence |
|---|---|
| **Files in hand** | **game-reverse-engineering** `teardown/tekken7-steam/`: **9,550 files** (tree API truncated — lower bound). From the repo README (verified against the tree): **216 GLB skeletal meshes** (README: 200 from pakchunk0 — base 1P costume for 38 character codes, incl. King, Jin, Kazuya, Heihachi, Yoshimitsu, Alisa, Lee, Bob; 207–233 joints per mesh, the richest rig in the program), **1,138 textures** (character + UI flash textures: CharacterSelect, StageSelect, HUD_Gauge, Title, MainMenu, Result), **621 tkdata files** (full movesets for every T7 character incl. DLC — `mothead/bin/<code>mot.bin`, command lists, character/stage/customization tables), **103 motbin JSONs** (merged GRE PR **#61** — Master Raven + Lucky Chloe — and **#63** — all characters, batch decode). Source: owner's Steam purchase (app 389730, depot 389731); extraction pipeline in **western-heart** `tools/extract/t7/` (15 files: `extract_pak.sh`, `t7_decrypt.py`, `t7_tkdata.py`, `t7_motbin_to_json.py`, `convert.py` — repak + UModel + glTF→GLB; T7 paks are UE4 pak V3, unencrypted index, AES key public). 15 meshes failed in UModel. `pakchunk1_P` (18.2 GB, patches/DLC) extraction was in progress 2026-10-28 — status not re-verified. |
| **In the repo** | **Bannon** (`muse/web-upgrade`): T7 King movesets in `moveset_sources.json` — Pantera **166 moves** + Yukihyō **166 moves**, **96 distinct baked clips, 100% coverage** (verified: every clip ref resolves; moves share clips). `tools/tekken/skeletons/t7_king.json` (21-joint T7 King rig) + converter + `tekken_manifest.json` (119,098 B, 383-clip batch). T7 clips in repo: 96 `T7_KING_*.json` files. **The 216 T7 GLB models are NOT in the Bannon repo** (they live in GRE) and no T7 model is wired as a fighter model. UI theme `tekken7` + layout in open PRs **#181/#182** only (theme source: the real extraction — 622 flash UI textures + `T7-UI-LAYOUT.md`). |
| **Wired 100% in game** | **Moves: yes, King only, for 2 wrestlers.** Pantera's + Yukihyō's T7 King sets animate via `BANNON_MOVESET_SOURCES` (verified clip resolution, 100%). **Models: no** — Pantera/Yukihyō fight as Bannon bodies; no T7 GLB is loaded by the engine. **Stages/collision/camera: no** — they live in tkdata/motbin, still pending per the GRE README. **UI: no** — theme/layout unmerged. |
| **% wired** | **~40%** — method: moves 100% × weight 0.4 (King's set only — 1 character's moveset of ~50), models 0% × 0.3, stages 0% × 0.2, UI 0% (unmerged) × 0.1. |
| **What's missing** | Wire T7 GLB models in (216 in GRE, 0 in Bannon — the 207–233-joint rig is the "most bones" preferred rig and is unused); movesets beyond King (all characters' motbin JSONs exist in GRE); stages/collision/camera; merge #181/#182 for the T7 theme/layout; `pakchunk1_P` extraction status. |

## 6. Tekken 8

| Dimension | Evidence |
|---|---|
| **Files in hand** | **2 ninja mods, JUST landed, verified on disk** in `~/workspace/tekken-mods/` (147,410,149 B total): `Ninja_For_Everyone_ESNOL_Tekken8.zip` (**24,841 B**) — 63 files = 21 characters × (`.pak` + `.ucas` + `.utoc`); the `.pak` files are **339 bytes each — redirectors, not models** (the Raven ninja mesh lives in the base T8 game files, which are NOT in hand); UE5 IO-store format (`.utoc`/`.ucas`). `T3_Yoshimitsu_fertexhid_Tekken8.rar` (**147,385,308 B**, RAR v5) — from-scratch ninja model; **contents unlisted** (no unrar/bsdtar/7z on this VM) and **not extracted**. Both are for **Trap Shinobi's ninja form**. Conversion lane just started: `~/workspace/bannon-tekken-convert/` (27,334 B, created 2026-11-21 ~03:14) — `ninja_for_everyone/` holds the extracted zip (63 files); `t3_yoshimitsu/` is **empty**; **no converter script exists yet**. |
| **In the repo** | Almost nothing. `moveset_sources.json`: T8 moves are **data-only** — Pantera 9 moves + Yukihyō 73 moves, **0 clips** (`clip: null`, `clip_status: "t8-data-only"`). `docs/game-soul/tekken-8.md` only. No T8 skeleton in `tools/tekken/skeletons/` (only t3/t7/t5_dw); the converter handles T3/T7/T5DW packs only. No T8 paths in the repo tree besides the doc. |
| **Wired 100% in game** | **0% as models/attires.** No ninja model is converted to GLB or wired to Trap Shinobi (no `shinobi` model paths in the repo — only arena preset images + a UE arena JSON). The T8 moveset rows exist but cannot animate (no clips). |
| **% wired** | **~5%** — method: moves data present but unplayable (0 clips), models 0%, pipeline 0%; the 5% is the data-only moveset rows + the design doc. |
| **What's missing** | **A Tekken 8 `.pak` → GLB pipeline — none exists anywhere in the workspace.** The T7 pipeline (western-heart `tools/extract/t7/`: repak + UModel) is UE4 pak V3; T8 is UE5 IO-store (`.utoc`/`.ucas`) — a different format needing FModel/umodel-class tooling; no repak/umodel/FModel binary or script was found in the workspace (searched filenames + converter dirs). Also missing: the base T8 game files the Ninja swap redirects to (the 25 KB zip contains no mesh); the Yoshimitsu RAR still unextracted (needs an unrar tool); conversion + wiring to Trap Shinobi as main attire (lane running, Mars's 2026-11-20 ~22:18 wire-up order). Note: the 2K `.mcd` pipeline does not apply here. |

---

## Group summary

| Game | % wired | Basis (one line) |
|---|---|---|
| Wrestling Empire v1.8.0 | ~55% | Systems wired in original-code bricks; v1.8.0 deltas + theme/layout + match engine all in open PRs |
| Hard Time (2007) | ~15% | 2007 systems 0%; HT3 world assets wired; theme unmerged |
| 28-game Blitz3D source | ~10% | 16/436 files distilled (wm2008ce only); 27 games studied-only |
| Tekken 5 / Devil Within | ~35% | Pantera's 54 DW moves animate; mode PR-only; models ISO-blocked |
| Tekken 7 | ~40% | King's moveset animates for 2 wrestlers; 216 GLB models unwired |
| Tekken 8 | ~5% | 2 mods in hand, 0 converted, no UE5 pipeline exists |

**Overall for this group: ~27% wired** (simple mean of the six; a file-count-weighted
figure would be misleading because the largest pile — Tekken 7's 9,550 files —
is 0% wired as models).

**Single biggest gap: the merge gap.** The work is largely *done* — PRs
**#119/#120/#140** (WE native/UE), **#186** (WE v1.8.0 + Devil Within brick),
**#181/#182** (8 UI themes + 8 menu layouts incl. `we`, `hardtime`,
`tekken7`) are all open and unmerged, so the integration branch is missing
the v1.8.0 zones/vehicles/houses/clauses/gauge/camType, the DW gauntlet, all
eight themes/layouts, and the `nearestNPC` fix for the dead TALK/BRAWL
buttons. Merging those six PRs is the largest single step toward 100% for
this group. The second gap is a hard blocker, not a merge: **no Tekken 5 ISO**,
which gates all real Devil Within models and motions. Third: **no Tekken 8
UE5 pipeline**, which gates both ninja mods.

## Caveats & flags for the coordinator

1. **Deploy caveat:** `moveset_sources.json` + all baked clips live on
   `muse/web-upgrade`, **not on `main`** (registry 404s on `main`). The
   engine's CDN fallback URL points at `main`, so the fallback is dead —
   the game only works when served from a `web-upgrade` checkout. If the
   arcade deploy serves `main`, the Tekken movesets silently fall back to
   procedural.
2. **bbparse policy conflict:** `tools/bbparse/README.md` says "we do NOT
   commit the `.bb` files" — written before Mars's 2026-11-20 ~13:30 rule
   change allowing raw files in-repo split ≤100MB. The 28-game source could
   land now; it hasn't.
3. **GRE tree truncation:** the game-reverse-engineering recursive tree API
   returned `truncated: true` at 51,775 entries, so the T7 (9,550 files /
   216 GLB) and WE (93 files / 88 `.cs`) counts are lower bounds. The WE
   `.cs` count differs from the local copy (88 vs 86) — unreconciled.
4. **PR #186's 65/65 harness claim** was taken from the PR body, not
   re-run (read-only audit). Its "no live-game verification yet" limit is
   stated in the PR itself.
5. **No execution** was performed under `sources/MrPrinceYL_*/` or
   `sources/IngoHHacks_*/` (execution-risk flag) — those were read and
   counted only. No repo writes, no downloads, no big copies were made;
   the only writes are this report and ephemeral `/tmp` fetches (one
   `/tmp` wipe by a runtime restart was re-fetched).
6. **Workdir counts drifted slightly during the audit** (godwithin-sources
   read 1,195 then 1,197 files) — other lanes are writing concurrently;
   counts are as of ~03:15 UTC 2026-11-21.
