# Bannon — Weapons, Cages, Match Types, Menus

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357).
Owner, 2026-11-22: we should already have a bunch of different things — a UFC octagon, a bunch of different weapons, all the weapons from the 2K26 files, all the weapons and stuff from all the other different games, all the different cages and Hell in a Cell and the Elimination Chamber, all of Money in the Bank, all the different match types from WWE 2K26 plus all the other ones we had built — need to get all the menus and systems more closer to WWE 2K26 without sacrificing too much of our innovative stuff.

Owner correction, 2026-11-22: **you don't have to build most of that stuff. Most of that stuff comes straight from the WWE 2K26 files.** Re-prioritised throughout: **extract first, build only what is genuinely NOT in the 2K26 files.** Do not build a 2K26 item from scratch when the file is in hand.

Parts: [part-weapons](sandbox://workspace/bannon-weapons-cages-matchtypes-menus-part-weapons.md) · [part-matchtypes](sandbox://workspace/bannon-weapons-cages-matchtypes-menus-part-matchtypes.md) · [part-menus](sandbox://workspace/bannon-weapons-cages-matchtypes-menus-part-menus.md)

Status labels: **IN 2K26 FILES** = extract/decode, do not build · **IN REPO** = already in Bannon, usually unmerged · **BUILD ONLY** = genuinely not in any 2K26 file · **MISSING** = catalogued, not extracted/decoded yet.

Honest scope note: "in the 2K26 files" ≠ "in hand as a usable GLB". Whole-game: mapped 38.5%, extracted ≤1.8%, decoded ≤0.2% (COVERAGE.md v1.06, 2026-11-20). Most stock items are in the bakedfiles, extraction pending.

## 1. What is already in hand

### 1.1 UFC octagon, six-sided, eight-sided rings
- UFC octagon CAGE — **built GLB, in hand**: `bannon-rings-6-8/glb/eightsided_cage.glb`, 60,308 B / 660 tris, translucent dark fence panels, 914.4 cm / 30 ft across (UE spec `octagon.json`). **NO — build only (done).** Wire into creator/collision/camera; do not rebuild.
- Eight-sided RING (roped) — **built GLB**: `bannon-rings-6-8/glb/eightsided_ring.glb`, 100,628 B / 1,140 tris, 30 ft corner-to-corner, mat 1.067 m. **NO — build only (done).**
- Six-sided ring ×3 looks — **built GLBs**: `bannon-rings-6-8/glb/sixsided_{aaa,impact,bannon}.glb`, ~77 KB / 864 tris each, 18 ft corner-to-corner, mat 1.016 m, 3 ropes at 20/38/56 in. **NO — build only (done).** Owner: "They're not in the WWE 2K files." Rebrand AAA/IMPACT looks to Bannon canon (LUCHA six-sided owner-confirmed).
- Def Jam Face Club six-sided — **built GLBs**: `bannon-rings-6-8/glb/faceclub_ring.glb` (76K) + `faceclub_arena.glb` (607K), from Def Jam Vendetta recomp GPL-3.0, `arena.json` 6 sides, rope distance 35 dm, mat 10.5 dm. Licence-mark derived code.
- TNA six-sided ring — archive in hand, not decoded: `bannon-tna-impact-ps2/staging/teardown/tna-impact/tna-impact-ps2.rar`, 3,516,743,481 B, 36 pieces, SHA-256 `edc27224…`, PR #382 DRAFT. **NO (TNA, not 2K26)** — decode PS2 archive → extract; six-sided GLBs are the stand-in.
- ChucketCharls64 2K26 six-sided mod (AAA/IMPACT look) — real, **paywalled $5/mo Patreon + Discord, no public download found anywhere. Do NOT bypass. Owner call.**

### 1.2 Weapons — 13 distinct 2K26-format meshes in hand (convert, do not rebuild)
Deduped prop IDs: 0005 table, 0046 safety cone / barbed-wire trampoline, 4112 kendo stick, 4124 clown horn / icepick, 4125 clown shoe, 4128 juggling pin / crowbar, 4328 Royal Rumble chair, 4412 large door, 6333 Elias guitar, 9299 casket, 9426 thumbtack, 9431 thumbtacks pouch, 7962 microphone.

| Pack | File | Size | Contents |
|---|---|---|---|
| GOLDENMODDERS Move/Weapon Pack (WILDJUMBO2K/Armitage, free Patreon post 2026-11-02) | `bannon-mods/golden-modders-move-weapon-pack.zip` | 132,247,001 B, 533 entries | Table chair bundle ±Legos (0005, 10,977,216 / 2,281,792 B), barbed-wire trampoline (0046, 7,271,812 B), Elias guitar (6333, 3,042,568 B), barbed-wire casket (9299, 3,898,008 B), board/door (4412, 7,969,712 B) |
| Jumbo Deathmatch Starter Pack vol.1 (WILDJUMBO2K, free) | `bannon-mods/jumbo-deathmatch-starter-pack-vol1.zip` | 17,591,751 B | Light-tube table (0005, 8,871,252 B), light-tube door (4412, 6,055,340 B), Royal Rumble chair ×3 colours (4328, 710,540 B ×3), light-tube crutch/guitar (6333, 1,152,172 B) |
| Icepick Rulz (WILDJUMBO2K, free) | `bannon-mods/icepick-rulz-weapons-pack.zip` | 14,160,934 B | Kendo stick ×2 (4112, 257,392 B ×2), icepick/clown horn (4124, 52,656 B), crowbar (4128, 16,848 B) |
| Running With Scissors (WILDJUMBO2K, free) | `bannon-mods/running-with-scissors-weapons-pack.zip` | 7,576,807 B | Clown shoe (4125, 188,000 B), large door (4412, 9,219,980 B) |
| Halloween Pumpkin (WILDJUMBO2K, free) | `bannon-mods/halloween-pumpkin-weapon-prop.zip` | 2,625,646 B | Large door (4412, 1,652,808 B) |
| IRL BakeMe thumbtacks (JackCrimsonCAWs, free) | `bannon-mods/irl-bakeme-folder.zip` | 2,660,682 B | Thumbtack (9426, 12,984 B), thumbtacks pouch (9431, 64,856 B) |
| Enzo & Cass ports (Foltzyyy, free) | `EnzoAndCassPorts.zip` | 1,087,078,576 B | Microphone (7962, 26,632 B) |

Stock 2K26 weapons, **YES — extract** (no GLB yet, in bakedfiles): steel chair, table, ladder, kendo, sledgehammer, baseball bat, barbwire bat, shovel, steel steps, announce desk, wood crate, cardboard box, guardrail/barricade (barricade GLB already extracted: `barricade_modern_led.glb` 10,537,400 B / 48,448 tris, from `bakedfile01.cak`). `BANNON_WEAPONS` has 10 data entries; meshes pending. Conversion path: `.mcd` → GLB, `.dds` → WebP, `.hkt` → Rapier collider (rebuild, do not ship Havok).

Not yet in hand, pullable free: **DUST Weapons Pack** (SMashZ, free Patreon post — Unreal Table, Dominik's Hammer, Flash Grenade, Attitude Era Ladder; table/ladder are stock, hammer/grenade have no stock equivalent; needs logged-in browser fetch — parent to arrange, no paywall to bypass). Mega batch (free, needs Mega client): Chair Variants, Lightsaber Pack, JCW Arena+Weapons, Tribute move packs.
Chainsaw Gnarly set — no direct URL found; **NO — build only** as composites from in-hand chair/bat/thumbtack/barricade; spiked 2×4 + skewers only if unpullable. Do not buy unasked.
Other games' weapons: **none in hand as meshes** — Def Jam / AKI / Tekken / 2K14/2K16 are code/tools only (recomps, GPL-3.0 / BSD-3-Clause; VPW2-decomp no licence, reference only). Design reference only; 2K26 covers the weapon set.

### 1.3 Cages — in hand as .cak / profile, extraction pending
| Cage | In hand | In 2K26 files? | Step |
|---|---|---|---|
| Hell in a Cell | `bannon-mods/hell-in-a-cell-2009.zip` 72 MB → `RedWolf_5_HIAC09.cak` 75,634,723 B + `.arenaprofile` 509 B | **YES — extract** | CAK Foundry → GLB; rules from `MatchCreatorTables.jsfb` (73 KB, Tier 0). No HIAC HUD/minigame file exists in the registry — win is plain pin/submission inside the cell, do not invent one. |
| Elimination Chamber | `bannon-mods/arenas-free-pack-1-rev.zip` 509 MB → `ELIMINATION CHAMBER 2026_byRev.arenaprofile` 566 B (slot 183) + `Rev_Free_Pack_2026.cak` 532,799,912 B; props `2511_Elimination_Chamber` + `6312_Elimination_Chamber2017` | **YES — extract** | CAK → GLB; entry interval from `MatchCreatorTables.jsfb`. OG fixed zip is dead HTML 1,652 B, Drive 404 — **do not re-attempt**. |
| Steel cage (classic) | No separate file; stock in bakedfiles | **YES — extract** | Extract stock cage; fallback CLASSIC STEEL CAGE MOD V2 (not pulled). |
| TLC | `bannon-mods/tlc-2009-ses.zip` 121 MB RAR5 → `TLC2009_SEs.cak` 148,970,023 B + `.arenaprofile` + `.propsprofile` (placement rows already readable) | **YES — extract** | CAK → GLB; reuse `.propsprofile` placements. |
| Punjabi Prison / Ultimate X / Dumpster / War Games | Not pulled; 2K25/2K24 mods on Mega | **NO — build only / pull mod** | Pull via Mega, or build from HIAC/hex geometry; War Games: check bakedfiles first. |

### 1.4 Money in the Bank
**IN 2K26 FILES:** `mitb_ladder` (GrabHangingObject), `Ladder_Minigame.jsfb`, `MITB_CashIn_Notification_Layout.jsfb`; `MITB/MITB_PresetBriefcaseThumbnails.jsfb` (112 B) + `MITB/MrMoneySettings.jsfb` (84 B, bf01); `CAMITB_Screens.jsfb`; Universe `UNI_Action_0146–0148` Cash-In + `universe_briefcase.jsfb`; up to 2 briefcases / 8 titles per show. Briefcase geometry in bf01/02/03 (2.3 GB, not extracted) — **extract, do not model a briefcase**.
**In Bannon:** ladder weapon entry (procedural, no climb/grab check), brick default `{pin:false, grabHanging:true}`, entrance poses `mitb-briefcase` / `mitb-cashin` only.
**BUILD ONLY:** holder persistence + cash-in flow in `BANNON_UNIVERSE` (sim first), live ladder-climb/grab win check (after live multi-man).

## 2. Match types — full 2K26 list (exact, from the files)

Source: `assets/matchtypes/wwe2k26-match-types.json` (22 KB, 2026-11-20, derived from CAK catalogs 6/14 CAKs + HUD layouts; no `.jsfb` parsed). **33 types:** Singles, Tag Team, 6-Man Tag, Handicap Tag 2v3, Triple Threat, Fatal 4-Way, 5-Man, 6-Man, 7-Man, 8-Man, Royal Rumble, Elimination Chamber, WarGames, Money in the Bank / Ladder, Steel Cage, Hell in a Cell, Inferno, Ambulance, Casket, Last Man Standing, I Quit, Iron Man, 3 Stages of Hell, First Blood, Table, Finisher Match, Gauntlet, Dumpster, Underground, Submission, Falls Count Anywhere, Battle Royal, Extreme Rules.
15 win conditions: PinSubmission, OverTheTopRope, GrabHangingObject, ClimbOutOfTheCage, ForceOutOfTheCage, TrapInObject, TableBreak, FirstBlood, CatchOnFire, IQuit, Ironman, LastManStanding, KO, Falls, FinisherMatch. 16 rule-setting names, 5 env settings (DefaultFinisher, DefaultHealth, HIACType, SteelCageType, UndergroundSpectators), 11 minigames, 9 online match-data files.
Per-type rule **values** are NOT in that file — they are in `MatchCreatorTables.jsfb` (73,280 B, bf02, Tier 0). **Decode it first; do not invent values.** MyGM's 8 new match types: names inside undecoded `GMMode/` tables — do not guess.

**Bannon's own:** native engine only 2 — `standard` (DQ/count-out on) and `hardcore` (falls-count-anywhere, DQ/count-out/rope-break off). 2K26 layer: `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` (PR #174, open, merged? — brick on open PR #174, **unmerged, not appended**) registers all 33 + `applyToMatch`; definition-only defaults for 17 types, rest `rulesPending2k26`. Live play is 1v1 only; other 32 exist as card types and simulate via `simMatch`/`applyResult`. Win checks for GrabHangingObject, cage-escape, TrapInObject, TableBreak, FirstBlood, CatchOnFire, IQuit, Ironman, LMS 10-count, over-the-top elimination are names only, not live implementations.

**BUILD ONLY (match types, complete list):** (1) live multi-man engine (tag, triple threat, fatal 4-way, 5–8-man, Rumble timed entries, Chamber pods, WarGames two-ring); (2) live win-condition checks per win condition; (3) cage/cell/chamber colliders + interaction wiring (Rapier enclosure, climb, fight-on-top, fall-through, pod doors, ladder climb); (4) MITB cash-in state + flow; (5) Bannon-canon reskins + Bannon-only presentation. Everything else is extract/decode/merge.

## 3. Menus / systems — closer to 2K26, Bannon innovations kept

### 3.1 Headline
- 2K26 UI in the files: **8,073 UI paths, 83 screens, 96 project groups, 29 state-machine flows** (`tools/frontend/data/wwe2k26_ui_paths.txt`). Only **one** UI `.jsfb` ever extracted+parsed: `CAS_Screens.jsfb` (159,872 B, 199 entries, 332 strings). Everything else catalogued, not extracted (VM disk-blocked).
- **Merged ≠ live is the biggest gap:** PRs #169/#170/#174/#178/#186/#188/#196 merged into main (`eb352e4`), but `BANNON_CREATE_SHOW_2K26`, `BANNON_2K26_MODES`, `BANNON_GODWITHIN_ISLAND` exist only under `tools/` + docs — **not appended** to `BANNON_v150.html`. Only ring kit (PR #351) + chop clip 4662 (PR #353) are live. First work is the append, not building.
- Show/Universe/Island: 12/28 systems at score 1, **0/28 at score 2**, 16/28 at 0.

### 3.2 Gap table (condensed; full per-row file/verdict/step in part-menus §1)
| System | 2K26 has | Bannon has | Verdict |
|---|---|---|---|
| Main menu | 48 tiles (`MM_Tile_*`), HOME/CREATE/EXTRAS/ONLINE | `K2MainMenu.tsx` (31 tiles mapped), engine `#mainMenu/#playMenu/#pauseMenu/#winnerMenu`, 8 layout picker | IN-FILES — check against `MainMenu_Screens.jsfb` once extracted; do not redesign |
| Match creation | `MatchCreator_Screens.jsfb`; `MatchCreatorTables.jsfb` 73 KB; 33 types / 15 win / 16 rules | `BANNON_2K26_MATCHTYPES.html` (types only, values missing; merged, not appended); React `MatchCreator.tsx`; engine `playMatch` 1v1 only | IN-FILES — decode Tier 0 `MatchCreatorTables.jsfb` first |
| Pause | `PauseMenu_Screens.jsfb` (+ Orion) | `#pauseMenu` + SETTINGS button | IN-FILES — copy row order once extracted |
| Results / replay | `match_result`, `replay` projects; Highlight Reel 189 files; HUD states (Finisher/Limb/Kick-Out/Pin-Mash/Reversal/Cage/Ladder/I-Quit/Referee/Inferno/Manager) | `#winnerMenu` shell only; no results-stats, replay, or Highlight Reel player; `MyStats_Database.db` 139 KB missing | IN-FILES — extract `match_result`/`replay`/Highlight Reel |
| Options | Gameplay/Presentation/Balancing/Controls/Audio; hub tiles STORE/ROSTER/EXTRAS/JUKEBOX/CONTROLS/GAMEPLAY/PC/AUDIO | `K2Options.tsx` + settings store; wired: difficulty, musicVolume, matchMusic, lowerThird/subtitles; stored-only: blood, cameraShake, hardcore, graphicsQuality; not in Bannon: weight detection, stamina, minigames, trading blows, chain wrestling, rope break, balancing sliders, targeting, vibration | IN-FILES (schema) + BUILD-ONLY (missing engine mechanics behind those rows) |
| In-match HUD | `ingame_HUD`: 69 layouts, one per match type + `_managers` variants | `HUD2K.tsx` 2K26 two-meter layout, mapped onto 1 momentum + 3-stock `_finBank`; 1v1 shape only | IN-FILES (layouts) + BUILD-ONLY (second engine meter: 5 sigs + 5 finishers, independent) |
| Create-A-Show | 9 sections inside Universe; `CreateShow/` 42 files + `ShowPresentation.jsfb`; **no `.showprofile` in 2K** | `BANNON_CREATE_SHOW_2K26` (all 9, merged, not appended) vs React `ShowCreator.tsx` (6 sections, not merged) | IN-FILES (structure) + BUILD-ONLY (`.showprofile` format itself — Bannon-defined) |
| Universe | 558 files, 167 `UNI_Action` actions; `UniverseData.jsfb` 238 KB; Draft / Wizard / Watch Show (new in 2K26) | 167-action registry + `BANNON_UNIVERSE`; **no Wizard/Draft/Watch Show** | IN-FILES (core — decode `UniverseData.jsfb`) + BUILD-ONLY (Wizard/Draft/Watch as implementations) |
| MyGM / MyRISE / Showcase / Island / MyFACTION / Tournament / PC / Promos / Jukebox / Championships | MyGM 30 tables; MyRISE 2,451 files; Showcase 89; Island 808; MyFACTION 757 UI paths; Tournament 16; PC 13 drills; Promos 11; `MusicList.jsfb` 64 KB; 99 belts | Registries + bricks for all (merged, not appended); Island decoded 408 `.jsfb`, 861 OrionRewards rows; Sdb encrypted (0 decoded, no dialogue words); Story_* / Ranks / Towers NO SOURCE | IN-FILES throughout — decode Tier 0 + Sdb + extract NO SOURCE files; live-service parts get offline equivalents |
| Creation Suite (CAS/CAE/CAC/CAM/CAMITB/CAVID/CAVictory/CAA/Image/Sign/Moveset) | 11 creators, 29 flows, `2K21_CREATE` 97 projects; CAS slots 200, Image slots 2,000; `create_moveset/*.jsfb` 13 files (authoritative slot map, in bf01/bf03 catalogs, **neither extracted subset**) | 12 K2-kit creators, all saving to `bannon_<kind>_v1`; CAA brick with 37 `.arenaprofile`s (community mod packs, **not CAK data**) + 88 PropsSets | IN-FILES — "creators are the shelves; extracted content is what goes on them"; pull the 13 moveset files before further moveset-UI work |

### 3.3 BUILD-ONLY — genuinely not in the 2K26 files (menus/systems)
`.showprofile` format; Wizard/Draft/Watch Show as implementations; second engine meter; Options mechanics (weight detection, stamina, minigames, trading blows, chain wrestling, rope break, balancing sliders, targeting, vibration); live tag/multi-way play; animated entrance playback + video rendering; live-service offline equivalents (`BANNON_CARDS`, localStorage saves, local seasons/leaderboards, offline reward track, local co-op tag); Showcase canon subject; GhostWriter equivalent **only if extraction fails**; per-screen show-graphics pickers (only beyond what `MatchUp` files cover).

### 3.4 Bannon-only innovations — must NOT be sacrificed
1. **Bannon Arcade / Universal Console** — 30 games, EmulatorJS 4.2.3, live at 132.145.194.139, merged 2026-11-19, no ROMs in repo. Not abandoned.
2. **Creator freedom beyond 2K26** — free move/rotate/scale on *every* part, drag-to-move in 3D, 128 props with physics.
3. **Ring size + shape picker** — 14–20 ft + free slider, 4/6/octagon/none; 2K26 has no such picker.
4. **Rope types 2K26 lacks** — cable/barbed/fence, diameter, per-side × per-tier colours; steel cable for The Pit; per-post LED, single corner pad.
5. **Active ragdoll on the 2K26 base** — 2K26 clips as base layer, Rapier 0.14.0 (pinned, do not bump) on top; dial A vs B still owner-open; layer, don't replace.
6. **God Within** — Island folds in, *not* a separate mode; 30 zones / 16 quests, harness 127/127; no Island menu entry.
7. **OTTR canon** — 17 brands + 7 weekly shows (Book 5 verbatim names), reskin rule (no WWE/AAA/IMPACT branding ships); LUCHA six-sided owner-confirmed.
8. **Ring types beyond 2K26** — six-sided, eight-sided, UFC-style octagon, any mod ring type.
9. **Universal animations** — every animation, every game, every rig (not 2K26-only).
10. **Menu layouts + UI themes as independent mix-and-match slots** — 8 layouts × 7 themes; 2K26 is the default, not the only look.
11. **Search + sort + filter on every list** (2K26 lists have no sorting).
12. **Props 128 drag-to-move + `.arenaprofile` import/export + `.showprofile`; 2K19 GLB sets under 2K26 profiles (35/37); mobile-first light budget + `phone_play` gate.**
13. **Bannon engine systems the bricks hook into** — `BANNON_UNIVERSE` / `BANNON_SEASON` / `BANNON_CAREER` / `BANNON_STORY` / `BANNON_CARDS` / `BANNON_JUKEBOX` / `BANNON_ENTRANCE` / `BANNON_TRON` / `BANNON_WARM` / `BANNON_LIFE` / `BANNON_RING_2K` / `BANNON_K26`.

## 4. Re-prioritised work order (extract-first)
1. **Batch A1 — Tier 0 decode** (~1.1 MB, already extracted in bf02): `MatchCreatorTables.jsfb` 73 KB + `UniverseData.jsfb` 238 KB + `EntranceListData.jsfb` 375 KB + `SuperStarTronSetup.jsfb` 19 KB + `VictoryListData.jsfb` 30 KB + `TeamsTable.jsfb` 14 KB + `GMMode/stars.jsfb` 59 KB + DCGs, via `tools/2k26-pull-tiers/jsfb-walk.js` (PR #197). Land compact JSONs. Cheapest unlock — clears per-type rule values for all 33, Universe match tables, MITB cash-in values.
2. **Decode the tiny MITB files:** `MITB_PresetBriefcaseThumbnails.jsfb` (112 B) + `MITB_MrMoneySettings.jsfb` (84 B), bf01.
3. **CAK extraction lane — cages first:** Rev Free Pack `.cak` (Chamber) → HIAC 2009 `.cak` → TLC 2009 `.cak` → WM42/20/30 + Colosseum → ERAS resume (`curl -C -`, ~1.06 GB left). Aurora CAK Foundry / `unarc`; YOBJ→GLB; per-mesh tri dump, decimation, re-skin to Bannon canon. Do not commit raw `.cak`s.
4. **`.mcd` → GLB conversion (13 distinct meshes):** light-tube table/door, Royal Rumble chair, guitar, kendo, crowbar, clown shoe, thumbtacks first. `.dds`→WebP, `.hkt`→Rapier collider. Map onto the 10 `BANNON_WEAPONS` entries.
5. **Stock weapon extraction (bf01/02/03):** chair/table/ladder/sledgehammer/baseball bat/shovel/steel steps/announce desk/crate/box + MITB briefcase + belt geometry (2.3 GB). One CAK at a time, 13–22 GB free each.
6. **Merge PR #174** (33-type brick + registries) and **A2/A3: merge #369/#352/#356, then the append** (`append_bricks.py` + deploy-tree check in BOTH lists + fresh `phone_play` census + `report.json`) — this moves live % off 0%.
7. **DUST pull** (browser task, Patreon login, free attachment) — only hammer + grenade are unavailable elsewhere. **Mega batch** when a Mega client is set up (Chair Variants, Lightsaber, JCW, Tribute move packs).
8. **BUILD ONLY, in order:** live multi-man → win checks (ladder-grab and cage-escape first) → colliders on extracted geometry → MITB cash-in state/flow → reskins as each structure lands → Wizard/Draft/Watch Show → second engine meter → Options mechanics → entrance playback/video rendering → live-service offline equivalents.
9. **Do NOT do:** remodel any stock 2K26 weapon/cage; re-attempt the dead OG Chamber zip; bypass the ChucketCharls64 six-sided Patreon ($5/mo — owner call) or any paywall; buy anything unasked; copy Def Jam / AKI / Tekken / VPW2-decomp code or assets.

## 5. Still missing / open
- DUST pack (browser fetch, Patreon login-gated, free attachment); Mega packs (Mega client needed); ERAS `.cak` truncated, resume ~1.06 GB.
- Sdb encrypted (0 decoded) — blocks all names, belt display names, Island dialogue. Check sibling SDB lane first.
- MyGM 8 new match types — names inside undecoded `GMMode/` tables; do not guess.
- Chamber → OCTAGON and HIAC → any brand assignments — proposed only, not owner-confirmed.
- `HIACType` variants — read from the MatchCreatorTables decode, do not assume one cell.
- Owner decisions open: 10 missing weekly show names; six-sided BANNON vs RISING vs SHINOBI (only LUCHA owner-confirmed); steps left/right label + stage-side axis; ragdoll dial A/B and escape system; Showcase subject; 6 canon companies' names/palettes.
