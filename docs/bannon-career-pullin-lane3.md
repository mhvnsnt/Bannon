# Bannon — Career Mode RPG pull-in inventory (Lane 3)

- Date: 2026-11-22 (owner order 2026-11-22; written 2026-11-23).
- Task: what 2K26 + other commercial games material makes Career work, what is in hand vs missing.
- Read first: `bannon-career-gm-universe-100.md` (§1 inventory + §2 wiring bricks + §3 modification plan). All counts below come from workspace records — `bannon-career-gm-universe-100.md`, `bannon-other-wrestling-games-survey.md`, `bannon-gap-other-games.md`, `bannon-all-animations-clips-sources.md`, `bannon-all-games-tekken-vpw2-koc2-brick.js`, `bannon-show-mode-systems-100.md`. Nothing is invented as game content.
- Definitions (from the Career/GM/Universe record, do NOT conflate): **Career Mode** = renamed WWE 2K26 MyCareer/MyRISE, pick ANY character MDickie style, plays like 2K26 first, then re-skinned to OTTR. It is NOT Story Mode (Showcase renamed, OTTR books) and NOT God Within (Island is part of God Within).
- Scoring rule (same as the record): **2** = values decoded + wired into the playable build + playability proof. **1** = structure inventoried + registry and/or brick exists (values may be decoded in repo but not wired — still 1). **0** = no structure in Bannon and/or no source in hand. Decoding alone never scores 2.
- "Cracked" = already decoded / extracted only. Nothing bought, no paywall bypass, no leaked SDKs in this lane.

## 0. Headline

- **No RPG system scores 2.** Of 11 Career RPG systems: **10 score 1, 1 scores 0 (money)**.
- Career already has a working skeleton: `BANNON_CAREER_MODE` (`bannon-career-mode.js`, 23,511 B) — pick-any-character (any of the 86 book-named people, or explicit custom), attributes 1–99, face/heel division, pivotal choices (caller-supplied), Bannon act skeleton, weekly tick + Bannon-defined XP/level ladder (100 XP to level 2), caller-supplied cutscenes. Tested: 116 passed / 0 failed (`test-wiring-bricks.cjs`). Everything 2K26-valued underneath that skeleton is still MISSING.
- The single biggest hole is **money**: no money/currency value exists in any source in hand — not 2K26, not Def Jam, not HCTP, not SvR. Every money function in this lane refuses.
- The second hole is **KoC2: 0 decoded**. Its RPG systems (Match Maker, Audience rubric, Dojo) exist in this lane only as described design, never as decoded values.
- The most wireable non-2K26 material is **Wrestling Empire's resolver numbers** (10,000 HP, pain 0–10, adrenaline) — real decoded numbers, now wired — plus **HCTP body-part states**, **Def Jam's 5 styles + two-layer health rule**, **2K14's Rivalry Manager rules**, and **VPW2's Spirit Meter**.

## 1. RPG systems scoreboard

| # | RPG system | Score | Decoded | Wired | What moves it to 2 |
|---|---|---|---|---|---|
| 1 | Attributes / stats | 1 | Structure only (5 attrs 1–99 in Career brick; Def Jam money→attributes rule; Fire Pro edit parts structure) | `setAttributes` wired + tested; no 2K26 attribute values decoded | Decode CharProfileTable values (VM-only outputs) into Career; decode Def Jam upgrade amounts |
| 2 | Progression / XP / level | 1 | Bannon-defined ladder only (100 XP to level 2) | `earnXP` + `tickWeek` wired + tested | Decode 2K26 XP values (MyRISE chapters) or Island `*XPDataTable.jsfb` (NO SOURCE) |
| 3 | Face/heel + pivotal choices | 1 | Structure only (2 division storylines; CareerPivotalChoiceOverride M/F) | `chooseDivision` + `makePivotalChoice` (caller-supplied) wired + tested | Decode pivotal-choice contents (unextracted `.jsfb`) |
| 4 | Relationships / alliances / rivalries / personality | 1 | 2K14 Rivalry Manager rules + 8 PPV themes; Universe 5 named UNI_Actions; Fire Pro CPU Logic shape; 2K16 personality-slider concept | `rivalry2k14` + Universe rivalries wired (this lane + `BANNON_UNIVERSE_SIM`); `setPersonality` slot wired (caller-supplied names/values) | Decode Fire Pro CPU Logic tables; decode 2K16 slider names/values; name the 162 UNI_Actions |
| 5 | Training / drills / Dojo / Performance Center | 1 | List only: 13 PC drills; KoC2 Dojo concept; BANNON_WARM 4 minigames play but are NOT the 13 drills | `performanceCenter` drill logging + Bannon-defined +10 XP wired (this lane) | Extract all 13 drill contents; decode KoC2 Dojo values |
| 6 | Money / economy / contracts / shops | **0** | **No money/currency values in any source in hand** | Nothing — GM budget refuses, Def Jam upgrade refuses, ShopZone refuses | Decode MyGM budget/currency values (unextracted `.jsfb`); or decode Def Jam money amounts; or owner-set number |
| 7 | Injuries / health / fatigue / wellness | 1 | WE resolver numbers in hand (10,000 HP, pain 0–10, adrenaline); HCTP body-part states (blue→red, head red = bleed); Def Jam two-layer rule; 2K16 injury-as-storyline rule | `mdickieHealth` + `applyDamage` + `setPain` + `bodyPartDamage` + `defJamHealth` wired (this lane) | Decode 2K26 injury values; build WE Animator-clip pipeline (injury animations) |
| 8 | Unlockables / achievements / rewards | 1 | Framework structure only; Island OrionRewards 861 rows decoded (registries 12/12) | Unlock categories listed (arenas, attires, wrestlers, book chapters); reward rows NOT wired into Career | Decode MyRISE unlock values; wire OrionRewards into Career (needs charId name joins) |
| 9 | Story / chapters / promos / cutscenes / RTR | 1 | Structure + GhostWriter table structure documented; Sdb 714,104 strings decoded + wired + live (score 2, shared) | Caller-supplied cutscenes play (`playCutscene`); 2K26 RTR/chapters/subtitles refuse | Extract MyRISE chapter contents; `Subtitle_Career.jsfb` 19 KB; CutsceneAssembly contents (12,728 files); GhostWriter 22 files |
| 10 | Match rating / audience / popularity / momentum | 1 | KoC2 rubric categories (9) + Match Maker dual goals (structure); MDickie 5-star factors (named, no weights); 2K19 5-star concept | Rubric list + Match Maker goal tracker wired (this lane); star rating NOT wired | Decode KoC2 rubric weights; decode 2K19 5-star conditions |
| 11 | Management crossover (GM / booker) | 1 | MyGM 30 tables structure; 479 stars + 63 phrases decoded; SvR 2006 GM rules (draft 20, contracts, budgets, rivalries) | `BANNON_GM_SEASON` workspace draft (50-week season, budget refuses); no live season-sim | Decode MyGM Dramas (358,372 B) + PowerCards (70 KB) + 28 tables; build live season-sim |

## 2. WWE 2K26 — the Career base

### 2.1 MyRISE (score 1 — structure only; chapter contents missing)

| Item | Status |
|---|---|
| Source | **2,451 CurrentYear files** + CareerChapters + CareerPivotalChoiceOverride (M/F) + Prototype 26 + PreviousYear 24 + CareerHUB/InGame screens. 2K26: **2 new division-based storylines** where heel/babyface decisions impact the MyPLAYER "like never before" as part of a comeback story; keep playing after the main stories, more unlockables/achievements. |
| In hand | Structure wired in modes brick (live); maps onto `BANNON_CAREER` + `BANNON_STORY` Acts. File counts inventoried, not decoded. |
| Missing | Chapter contents inside unextracted `.jsfb` — ALL of them. No MyRISE career path playable. The 2 division-based storylines exist only as a structural mapping (Book 1 Face Run / Heel Run in the modification plan §3.3 — plan only, owner decisions D4/D5 open); no chapter values, no pivotal-choice values. |
| Blocker | VM / CAK extraction, disk-gated (VM was at 100% disk 2026-11-20; 7 unknown CAKs bf51/56/57/60/61/80/100, 95.94 GB stored, uncatalogued). |

### 2.2 Performance Center — 13 drills (score 1 — list only)

| Item | Status |
|---|---|
| Source | **13 drills** (26 files): OUNCE_SJC_Tutorial, PC_BigSlams, PC_Final, PC_FreePlay, PC_Grabs, PC_HighFlying, PC_IQuit, PC_Running, PC_SpecialTechs, PC_Strikes, PC_TechWrestling, PC_ThirdPerson, PC_Weapons + Master + DrillsList. |
| In hand | List wired in modes brick (live); maps onto `BANNON_WARM` / training. The 4 Bannon training minigames that play are NOT the 13 2K26 drills. |
| Missing | Drill contents missing (all 13). |
| Wired this lane | `performanceCenter(career, drill)` — accepts only the 13 named drills, logs to `career.trainingLog`, +10 XP at the Bannon-defined training rate from `tickWeek`. Drill steps refuse by omission: the function logs the drill, it does not claim to play it. |
| Blocker | VM extraction of drill contents (same disk-gated CAK pull as MyRISE). |

### 2.3 Promos — 11 files (score 1)

| Item | Status |
|---|---|
| Source | 11 files: Self, Callout, SelfPromoInterrupt, IssueOpenChallenge, AcceptOpenChallenge, PostMatchInterview, PostMatchInterviewInterrupt + Talk screens (`Features/MyCAREER/Promo/`). New in 2K26: Self-Promos (turn hero/heel, switch division, set challenges, leave a show); Call-Out/Interrupt (challenger picks match type or title, champion picks a show for title matches). |
| In hand | Structure wired in modes brick (live). |
| Missing | `Subtitle_Promo.jsfb` **329 KB** — the biggest subtitle file, still missing. Self-Promo / Call-Out / Interrupt types not built as systems. |
| Blocker | VM extraction, bf01. |

### 2.4 RTR / cutscene engine — CutsceneAssembly 12,728 files (score 1 — refs only)

| Item | Status |
|---|---|
| Source | CutsceneAssembly 3,610 files + CdefDatabase + CsaDatabase + Lights 246 + Sequences 19 + ListData 35 (Cutscene/ total **12,728 files**). |
| In hand | Refs wired in modes brick (live). Adjacent (not 2K values): VO/music picks landed (Kokoro-82M, Qwen3-TTS, Gemini Flash TTS; ACE-Step 1.5, Stable Audio) for Bannon-original cutscenes. |
| Missing | Assembly contents missing. Story/Career RTR cutscenes have no engine path yet. Largest remaining pull in this scope. |
| Wired this lane | `playRTR2K26` delegates to the Career brick and returns MISSING; caller-supplied Bannon scripts still play via `playCutscene`. |
| Blocker | VM extraction, disk-gated. RTR is gated on clips; MP4s + voiceovers are not (modification plan §3.7). |

### 2.5 GhostWriter story system — 22 files (score 0)

| Item | Status |
|---|---|
| Source | 22 files — CameraPresets, CameraZooms, Cameras, Costumes, GlobalFlagOption, HubPresets, Locations, MatchIDs, StorySystemAnimations; Talk DataTables; MoveSlotPresets. ~500 KB, bf01. |
| In hand | Documented table structure ONLY. Referenced in `assets/modes/wwe2k26-modes-registry.json`. |
| Missing | **All 22 files missing entirely.** Highest-value missing piece for God Within story work as well as Career. |
| Blocker | VM extraction, bf01 — cheapest extraction on the missing list (~500 KB), first in the critical path. If extraction fails, build the Bannon equivalent on the documented table structure. |

### 2.6 MyStats (score 0)

| Item | Status |
|---|---|
| Source | `MyStats_Database.db` **139 KB**. |
| In hand | Catalogued only. |
| Missing | Whole database — Career stats/records schema not in hand. `myStats()` in this lane returns MISSING. |
| Blocker | VM extraction, bf01. |

### 2.7 Unlockables / achievements (score 1 — framework only)

| Item | Status |
|---|---|
| Source | MyRISE "keep playing after the main stories, more unlockables/achievements" (2K26 feature line — no values in hand). |
| In hand | Framework structure (modification plan §3.6: unlocks re-pointed to arenas, attires, wrestlers, book chapters). Island OrionRewards **861 rows** decoded (registries 12/12; type 8 = 113/113 CAS-part join, type 11 = 17/17 weapon-prop join, type 10 = 5/6 superstar rewards = charIds 1465–1469: Bobby Newton 1465, Marshall Thompson 1466, Odette Beaumont 1467, Dahlia Hex 1468, Delilah Hex 1469). |
| Missing | MyRISE unlock values; OrionRewards charId names are MISSING (counts/IDs only); OrionRewards not wired into Career. |
| Blocker | MyRISE chapter decode (values); Sdb name join for the 5 reward charIds. |

### 2.8 2K26 supporting systems Career leans on

| System | Score | Career relevance | Status |
|---|---|---|---|
| MyGM season engine (30 tables, 479 stars) | 1 | Career↔GM boundary: Act 3 JPCW handover / founding The Core (owner decision D8 open) | 479 stars + 63 phrases decoded; Dramas 358,372 B + PowerCards 70 KB + 28 tables values MISSING; no season-sim function; budget refuses |
| Universe sim (29 shows, 167 actions, 5 named) | 1 | Career weeks run on weekly shows; rivalries via UNI_Action | 29 show names decoded (Tier 0 JSON); only 5 of 167 actions named (Disrespect, Ambush, Attack, Brawl, Reversal); `Subtitle_Universe.jsfb` 118 KB missing (bf01) |
| String DBs (Sdb) | **2** | Dialogue words for everything Career will say | 714,104 strings decoded + wired + live — the ONLY score 2 in the 28-system audit |
| Championships + MITB (99 belts) | 1 | Career title chases | 99 belts registered; belt-name hash join open; belt art/geometry 2.3 GB not extracted; no MITB cash-in flow |
| Stables / tag teams (40 teams) | 1 | Career tag runs | 40 teams decoded; 0 of 40 names in hand (hash join open) |

## 3. Other games in hand — what RPG systems they offer Career

### 3.1 Wrestling Empire / MDickie (survey §7; gap §7) — the resolver + the universe

**In hand:** decompiled C# in the Bannon repo (`docs/verify-program/lanes/w3b-we-engine/`, `docs/WE_MATCH_ENGINE.md`): `DFOGOCNBECG` **92,013 lines / 379 methods** (per-wrestler in-ring engine), `NEGAFEHECNL` **35,595 lines** (promo/dialogue), `FFCEGMEAIBP` match rules, `MBLIOKEDHHB` move database **2,240 lines**. PR **#140 open, stacked on #120, Mars reviews first**.

**RPG systems (design + numbers, from the survey — not invented here):**

| RPG system | What WE offers | Decoded / wired | Blocked by |
|---|---|---|---|
| Health / injuries | Damage **10,000 HP**, pain **0–10**, limb-targeted damage, injury-DoT-after-match, fall damage, dismemberment | Numbers in hand; **wired this lane** (`mdickieHealth`, `applyDamage`, `setPain`) | No WE clip bank — injury *animations* need a new Unity Animator → Bannon clip pipeline (not built) |
| Momentum / finisher | Adrenaline meter (full = 10% stronger + finisher available, cannot be countered, lasts seconds); Spirit mental-health meter | Rule in hand; **wired** as Spirit 0–100, full = finisher (`setSpirit`) | Adrenaline duration in seconds is a rule, not a tuned value — no per-move table decoded |
| Reversal / pin economy | Reversal-hold strength, pin/count-out ticks, DQ-witness rule (DQ only if ref sees it), referee bias (fast-count friends, slow-count enemies, refs can quit), rope break | Rules in hand; **not wired** (resolver lane is PR #140, not this lane) | PR #140 merge (Mars review, stacked on #120) |
| Career (wrestler) | School, contracts, Creative Control, popularity, **finances, health/sleep/diet, politics, retirement** — one shared universe | Design in hand; **not wired** (no numeric values decoded from the decomp in any workspace record) | Values need a decode/inventory pass over the decomp; game copy not in hand |
| Career (booker) | Roster up to 35, sign/release, storylines, ratings, territory | Design in hand; overlaps MyGM (30 tables) — fold rules into MyGM, don't rebuild | Same as above; era snapshot owner call |
| Roaming / life-sim | Real-time backstage life: gym/hotel/bar/hospital, train, Spirit meter, random encounters, locker-room ambushes; Hard Time lineage adds hourly schedule, hunger/sleep/happiness, relationships with 100+ NPCs, gangs | Design in hand; **not wired** | No values; no Roaming build exists |
| Match rating | 5-star match formula — factors named: hardcore violence, audience patience, face/heel chemistry, rivalries, popularity, balance | Factors in hand; **weights MISSING** — no star rating computed in this lane | Weights not decoded anywhere |
| Money | Finances are a named career system; **no amounts in hand** | **Score 0** — `money()` refuses | Game copy / decode; $19.99 Steam purchase is an open owner decision — do not buy unasked |
| Rules-as-toggles (WECCL) | Free loader (needs BepInEx 5.4.21), 1,952 Workshop entries; Ladder Match (2–6), Hell in a Cell, Violent Entrances, Count Out Correctly, Increased Fall Damage, More Injuries, Time Bomb, Career/Booker Winrate Tracker, Career Match Ratings, Entrance Videos, Promo Generator | Rules list in hand; **not wired** (port the rule, not the C# DLL — one PR per rule, proved on phone) | PR #140 first; then one toggle PR at a time |

**Missing / locked:** no WE game copy in hand; **no WE clip bank was found** (WE animations are Unity Animator clips — no Bannon clip bank from WE exists); finances/health/sleep/diet numeric values not decoded.

### 3.2 VPW2 / AKI (survey §1; gap §2) — 6,291 clips, Spirit Meter, branching stories

**In hand:** repo data, PR **#128 open, unmerged** (branch `muse/m1-vpw2-movesets`, commit `ff6f34b6`, Mars reviews first): **98 wrestlers, 14,118 moves, 10,765 linked to a clip, 3,353 unlinked, 5,291 with verified receiver (P2) clip; 6,291 clips total (4,813 move + 1,478 system), 1,101 used by the 98 movesets, 5,190 unused.** Names + IDs in hand (`editmoveid.s`). 15 converted VPW2 clip JSONs in workspace `bannon-all-clips-100/vpw2-clips/` (523 frames, 60 fps). No Mercy + VPW2 recomps v0.3.2 GPL-3.0 in `bannon-sdks/aki/` (not built). VPWStudio MIT (use before writing any new VPW2 parser).

**RPG systems:**

| RPG system | What VPW2/AKI offers | Decoded / wired | Blocked by |
|---|---|---|---|
| Momentum / finisher | **Spirit Meter** (full = finisher/special) | Rule in hand; **wired** (`setSpirit`, shared with WE adrenaline) | Nothing — wireable now (done) |
| Story / branching | No Mercy branching Championship stories (**7 belts**, win/loss branches); Road to WrestleMania (WM2000, 12-month season); Royal Road Succession / League / Tournament / Rally / Ranking (VPW2) | Structure in hand; **not wired as Career chapters** (reuse MyRISE/Universe scaffolding per survey) | PR #128 merge; chapter mapping is a content lane, not a decode |
| Attributes / CAW | CAW (No Mercy: female wrestlers, organised clothing; VPW2: mask creation, 1,000+ moves); weak/strong grapple, timed reversals, MMA grapple, double-teams | Design in hand; moveset JSONs in repo (not playable clips) | NPY → Bannon clip conversion + retarget (VM-only) |
| Match clips as Career moves | Dives verified: Frog Splash 0x2FED, Shooting Star 0x2FE3, Moonsault 0x2FDE, Superplex 0x2C25 + 20 top-rope variants, springboard 0x30D9–0x30E2 | **Only 2 damage numbers verified** vs a moveset: Frog Splash **25** (dr_jr.json move 262), Superplex **22** (move 118). Listed in this lane's brick (`vpw2DiveClips`); **playback refuses BLOCKED** | PR #128 merge (Mars review); NPY conversion for the 1,101 used clips, then the 5,190 unused; retarget VPW2 skeleton → Bannon rig |
| Training / progression | League / Tournament / Ranking modes (VPW2); Survival mode | Structure only | Same conversion blocker |

**Missing / locked:** 0 clips playable in a match; damage numbers except 2FED/2C25; World Tour / Revenge / WM2000 / VPW64 have no dedicated recomp in hand (unverified clones in `bannon-sdks-free/aki/` — batch stopped by execution-risk check, do NOT count as landed).

### 3.3 Tekken (survey §2/§11; gap §3) — 383 clips, Rage, frame grammar

**In hand:** **383 clips** in Bannon format (`assets/moves/ik/tekken/` — 230 T3 + 96 T7 + 54 DW + 3 MADE), **PARTIAL for all 383** (IK + solo positioning per clip). King `.tkmvst` **15.7 MB, 2,787 moves**, TKM21.0, CRC32 ok — lives ONLY as a GitHub Actions artifact (run 44858568891, artifact `king-tkmvst` 13.7 MB, sha256 `613826d7…`, file `T7_King.tkmvst` 15,773,258 B), NOT in the repo on main and NOT in a release. Tekken3Recompiled v0.1.4 PolyForm-NC, tkdr-recomp MIT, Tekken3Remake PolyForm-NC in `bannon-sdks/tekken/` (none built, none wired).

**RPG systems:**

| RPG system | What Tekken offers | Decoded / wired | Blocked by |
|---|---|---|---|
| Comeback / finisher | **Rage** (low health = increased damage) | Rule in hand; **flag wired** (`setRage`); bonus % refuses MISSING | Rage damage bonus % not in hand; King `.tkmvst` artifact-only |
| Combat grammar (feeds Career matches) | Sidestep + tracking, juggle/bound, throw escapes, frame advantage, 4-button limb system | Design in hand; only source with real decoded frame-level movesets | 383 clips have no receiver + no root x/z; no clip mapped to a named Bannon library move |
| Modes | Tekken Force (beat-'em-up), Team Battle, Time Attack, Survival, Practice | Names only | No Tekken mode values in Bannon |

**Missing / locked:** receiver + reaction for every one of the 383 clips (single-fighter only); root horizontal travel (converter v1 drops root x/z; lives in the western-heart source pack); King `.tkmvst` durable home undecided — **artifact expires ~2027-02-19** (90-day default, no retention-days set); generalisation needs `--compression none` (extracted `.tkmvst` is LZ4 type 1, `tkmvst_to_wh.py` refuses it) + PR-event trigger (workflow_dispatch returns 403); Bryan next (expected code `bry`, unverified), then Heihachi, Jin, Yoshimitsu.

### 3.4 WWE 2K19 (survey §8; gap §1) — 973 clips, Payback, Towers, 5-star, Buzz

**In hand:** **973 clips** banked in Bannon format (`assets/moves/clips/*.json`, pose-key format), sampled by the engine (`loadClipFor`, `samplePose` / `sampleBones`). **279 YANM clips** (hinge tracks on ycg rig). Move study, 175 moves: **FULL 3 / PARTIAL 138 / GAP 34**. 285 MB animation packs (34 motion PACs + 445 entrance PACs) secured on `mhvnsnt/wrestling-game` release, not staged.

**RPG systems:**

| RPG system | What 2K19 offers | Decoded / wired | Blocked by |
|---|---|---|---|
| Comeback economy | **Payback System** (multi-tier defensive, damage unlocks abilities — direct ancestor of 2K25 Bloodline Rules run-in-as-Payback) | Concept in hand; tier values NOT decoded; `payback2k19()` refuses MISSING | No 2K19 recomp in hand; Payback values need a 2K19 teardown |
| Arcade ladder | **Towers** (Gauntlet / Steps, modifiers) | Names in hand; **tracker wired** (`tower2k19` Gauntlet/Steps, steps caller-supplied); step values MISSING | Same teardown blocker |
| Match rating | **5-star match scoring** (dozens of conditions + results breakdown) | Concept in hand; conditions NOT decoded; `matchRating2k19()` refuses MISSING | Same teardown blocker |
| Career progression | **MyCAREER Buzz** | Concept only in workspace records; `buzz2k19()` refuses MISSING | Same teardown blocker |
| Clips as Career moves | 973 clips in Bannon format; 5-Man/6-Man/8-Man matrices, Women's Royal Rumble, HIAC true-to-life size, Steel Cage revamp, MITB holder/briefcase customisation (game features) | 973 in format, **0 live in a match** (root motion #148 open) | PR #148 (open: J_Hips root motion decode, 138 PARTIAL → FULL, so FULL 141 / GAP 34; 8-byte big-endian records, validated on 279 clips) + PR #147 (viewer + Gore proof) need Mars review; PAC unpacker (`tools/wwe/pac_unpack.py`) **missing from every repo** — re-port first (VM-only tooling lane); PR #116 (move_clip_map 249 → 235), PR #121 (converted GLBs) open |

### 3.5 WWE 2K14 (survey §8; gap §11) — Rivalry Manager, recomp in hand

**In hand:** `wwe2k14-recomp` **v1.0.1 BSD-3-Clause** in `bannon-sdks/wwe2k/`; ReXGlue fork `HollywoodAkeem/rexglue-sdk-yukes` @ `987593c0`. (Note: v1.6.1 is cited in `bannon-sdks-decomp-recomp.md`; on-disk v1.0.1 is the value used here.)

**RPG systems:**

| RPG system | What 2K14 offers | Decoded / wired | Blocked by |
|---|---|---|---|
| Relationships / rivalries | **Universe Rivalry Manager** (rivalry length in weeks; PPV Themes: King of the Ring / No Man's Land / Breaking Point / Outnumbered / Endurance / TLC / HIAC / Inferno / Survivor Series) | Rules + 8 themes in hand; **wired** (`rivalry2k14` — weeks caller-supplied, theme must be one of the 8) | Recomp not built; no 2K14 game files / decoded values in hand |
| Story | 30 Years of WrestleMania (45 matches, 5 eras); Defeat/Defend The Streak | Structure only | Same blocker |
| Combat (feeds Career matches) | Slobberknocker, Catapult Finishers, 7 OMG Moments, chain reversals → offensive attacks, near-fall system | Design only | Recomp build needs owner's own game + Title Update 1.0.3 + build machine (Ubuntu 24.04 + LLVM 20 per ReXGlue BUILDING.md) |

### 3.6 Def Jam (survey §2; gap §4) — 5 styles, money→attributes, two-layer health

**In hand:** Vendetta recomp **v0.7.3 GPL-3.0** (`bannon-mods/def-jam-vendetta-recomp-main.zip`, 49 MB zip / 51 MB / 459 files uncompressed, SHA-256 `7bbf8ad2…e616c`) + in `bannon-sdks/defjam-hctp/`; FFNY HCTP recomp **v0.3.7 GPL-3.0** (`bannon-sdks/defjam-hctp/hctp-recomp`). No retail game copy/ISO in hand; price unknown. Face Club six-sided ring wired as fallback (`FACE_CLUB_6` / `SIXSIDED_BANNON`) from the Vendetta recomp — ring only, not Career.

**RPG systems:**

| RPG system | What Def Jam offers | Decoded / wired | Blocked by |
|---|---|---|---|
| Fighter class | **5 fighting styles** (Kickboxing, Streetfighting, Martial Arts, Wrestling, Submissions), pick 1–3 per fighter, each with its own KO-in-danger finisher | Styles list in hand; **wired** (`defJamStyles`, 1–3 of the 5); finisher names NOT decoded (slot left empty) | Recomp unbuilt; finisher names need the game running or a teardown |
| Attributes / progression | **Money upgrades attributes** | Rule in hand; **amounts MISSING** — `defJamMoneyUpgrade()` refuses | No retail copy; no money amounts anywhere |
| Health | **Two-layer health**: consciousness (recovers, capped by wellness) + physical wellness (does not recover) | Rule in hand; **wired** (`defJamHealth`, 100 caps Bannon-defined and labelled) | Numeric caps not decoded — caps are Bannon-defined, not Def Jam values |
| Momentum / charisma | Momentum / Charisma / Blazin' (Charisma stat set via clothes/tattoos/jewellery changes fill rate); Blazin' = Bannon's second meter / finisher stock (survey fold-in) | Rule in hand; **not wired** (Charisma fill-rate numbers not in hand) | Fill rates not decoded |
| Brawl / environment | Environment as weapon (wall/door/SUV slams); crowd as a system (shoves back in, holds fighter in full nelson, offers weapons, double-team slam); shops; turf war vs Crow; create-a-fighter via police sketch | Design in hand | Recomp unbuilt (needs owner's own SLUS-20639 disc + build machine); GPL-3.0 — study mechanics, do not vendor GPL code into a closed build without a licence decision |

### 3.7 King of Colosseum II (survey §9; gap §9) — 0 decoded, longest pole

**In hand:** raw files in Western Heart PR **#1814** (open, 81,672 files; 4 ISOs in 47×99 MB pieces each, SHAs verified: JP original `7daa1f8c…`, kactusken v0.2 English `8184f07a…`, Our M2 English `e3febfb1…`, Our M3 hybrid `45193305…`); decoded-data teardown (49,214 files decoded, Spike LZSS cracked; binaries ~2.7 GB, home undecided); `tools/` (incl. `koc2_lang_toggle.py`); `work/` (02010/02008/01999 translations — 4,018 + 3,019 + 1,733 fields); format docs (`FILE-02010-FORMAT.md`, `MOVESET-FORMAT.md`, `MVS-FORMAT.md`).

**RPG systems:**

| RPG system | What KoC2 offers | Decoded / wired | Blocked by |
|---|---|---|---|
| Booker / GM | **Match Maker** — booker, 1 of 5 promotions, each show has **2 goals: attendance + average match rating**; star ratings drive card position; champions randomised from 3 sets (IWGP/GHC/Triple Crown families); A-rating a show gives bonus wrestler + bonus show | Design in hand; **goal tracker wired** (`koc2MatchMaker`, goals caller-supplied); numbers NOT decoded | **0 decoded — MVS bitstream uncracked (longest pole)** |
| Match rating | **Audience ranking** — scored rubric: time, finishers/signatures, appeals/taunts, criticals, seconds-kill, bleeding, breathing, interference, home-promotion win/loss | **Categories in hand (9)**; **weights MISSING** — `scoreAudience()` refuses | Same MVS blocker |
| Training | **Dojo training** | Concept in hand; **slot wired** (`dojoTraining`, drill name caller-supplied) | Same MVS blocker |
| Story / unlocks | Survival Road (story, unlock wrestlers/rings/templates/outfits); Title Match (real belts: IWGP Heavyweight, Triple Crown, etc.); Series Mode (G1 Climax, Champion Carnival, create your own tournament); Edit (create wrestler/promotion) | Concepts only | Same MVS blocker |
| Combat grammar | Clutch System (timed second press; early big-move attempts get reversed); Powerball / Super Strong Attacks; Hammer Throw; Fatigue (winded, recover standing still + L1); per-wrestler AI | Design only | Same MVS blocker |

**Blocker (exact, from the gap record):** crack the MVS bitstream first — (1) disassemble the ELF MotionBase loader (xref `0x1189B8`, PS2 MIPS64), or (2) known-plaintext attack — **no candidate plaintext identified**. Then crack file 01999 interior (2,285-byte wrestler records) to map slots → MVS files → move names. **Do not schedule KoC2 clips before the MVS decode lands.** VM-only.

### 3.8 Fire Pro Wrestling (survey §4; gap §8) — specs only, inventory owed

**In hand:** specs + CPU logic only (`docs/MDICKIE_QUEUE.md`, `docs/MDICKIE_BASES.md`, `tools/bbparse/gen_mdickie_moves.cjs`; PRs #103 MDickie world + Fire Pro CPU logic, #106, #107 — all logic/specs, not clips). **No decoded clip count found in the investigation.** No Fire Pro game/SDK/teardown in workspace or Bannon repo. No Fire Pro decomp found. PWGR (Pro Wrestling Game Revolution, Mike DG) — no repo URL/licence verified, lead only. Parts Craft DLC $29.99 (Steam app 1120550) — price verified, **not bought**.

**RPG systems:**

| RPG system | What Fire Pro offers | Decoded / wired | Blocked by |
|---|---|---|---|
| AI / relationships | **CPU Logic** (per-wrestler behavioural percentages by situation) — "the single most portable system: implement as data tables on Bannon fighters, not a new engine" | Shape in hand; **slot wired** (`fireProLogic`, caller-supplied {situation: 0–100}); **tables MISSING** | Inventory first (count moves with actual animation data vs logic-only), then pick a decode path |
| Progression | **Fighting Road** (story, rating determines development); **Fire Promoter** DLC (management sim, $19.99 — not bought) | Concepts only | Game not in hand |
| Match psychology | Move-tier psychology (basic → middle → high, early finisher weak/wrong); Exchange Blows; Okite Yaburi (once per match, use opponent's finisher); breathing recovery / Ukemi | Design only | Same blocker |
| Edit / sharing | Edit Mode (wrestlers, referees, teams, organisations, rings, belts, move rename); Parts Craft / Move Craft DLC; Steam Workshop | Design only | Same blocker; Parts Craft $29.99 not bought — do not buy unasked |

Reference numbers (survey, not Bannon data): Fire Pro Returns (PS2 2005/2007): 327 roster + 500 CAW, 1,648 moves. Fire Pro World base $29.99 Steam verified; DLCs $2.99–$29.99.

### 3.9 Neighbouring 2K lineage (survey §8) — not in the task list, carried for completeness

These were not asked for per-game, but Career inherits from them directly; one line each, from the survey:

- **2K16** (IN HAND: `wwe2k16-pc`, NO general licence — reference only): MyCareer **personality / alliance / rivalry**; Universe multi-show assignment, NXT bookable, **personality sliders, injuries as storyline driver**. Sliders/injury values NOT decoded — `setPersonality` takes caller-supplied slider names/values; `recordInjury` flags `storylineDriver: true` (the 2K16 rule).
- **SvR 2006–2008** (NOT in hand): GM Mode debut (draft 20, contracts, budgets, email, rivalries/feuds, PPV-specific main events, superstar specialties, steal fans); **2008 Fighting Style System (8 styles, Primary + Secondary, each with a Primary ability)** — the survey's cleanest class-system candidate (owner decision open: SvR 8 vs TNA 3 classes vs Def Jam 5 styles); 24/7 Mode; Hall of Fame mode; Struggle Submission minigame (gated by the owner escape-system decision: button-mash vs timed-press vs reversal meter).
- **HCTP** (NOT in hand as the Yuke's game; the `hctp-recomp` in hand is the FFNY HCTP mod): Season Mode (Apr–Mar, GM favour, backstage decisions, locker room, **ShopZone SD$**); grapple categories Fast/Submission/Power/Signature; **body-part damage** (head/body/arms/leg blue→red, head red = bleed, submissions easier on damaged part) — **wired this lane**; **weight detection** (small cannot Powerbomb much heavier) — refuses, no weights in hand; SmackDown! Meter → finisher/special.
- **2K22–2K25** (NOT in hand as recomps): 2K22 combo + Breaker grammar; 2K23 WarGames + MyGM shake-ups/trades; 2K24 Ambulance/Casket/Gauntlet/Special Guest Referee + Trading Blows; 2K25 Underground / Bloodline Rules / Chain Wrestling / Match Creator. Verify in Bannon's 2K26 base whether these are actually wired — do not assume.

## 4. What was wired this lane

**Brick:** `bannon-career-pullin.js` (495 lines, 35,969 B, `BANNON_CAREER_PULLIN`) — DRAFT, workspace only, not merged, not appended, not live. Reuses `BANNON_CAREER_MODE` (`bannon-career-mode.js`) via `require('./bannon-career-mode.js')` in Node / `window.BANNON_CAREER_MODE` in browser, plus explicit `attach(careerApi)`. `node --check` clean.

**Test:** `bannon-career-pullin-test.cjs` — **79 passed, 0 failed** (exit 0). Loads both bricks in vm sandboxes, `node --check` first. Fixture careers are test-only (book-named people from the Career brick's own 86-person list + explicit custom). Every MISSING/BLOCKED refusal is itself a checked behaviour.

**Wired (works now, headless-tested):**

| Function | What it wires | Provenance of the numbers |
|---|---|---|
| `mdickieHealth` / `applyDamage` / `setPain` | WE health: 10,000 HP, pain 0–10, damage clamps at 0 | WE decompiled C#, PR #140 (survey §7) |
| `setSpirit` | AKI Spirit 0–100; 100 = finisher available; WE adrenaline note (full = 10% stronger + finisher, cannot be countered) | Survey §§1, 7 |
| `defJamStyles` | 1–3 of the 5 Def Jam styles | Survey §2 |
| `defJamHealth` | Two-layer health (consciousness recovers capped by wellness; wellness does not recover); 100 caps Bannon-defined, labelled | Survey §2 (rule); caps labelled Bannon-defined |
| `bodyPartDamage` / `damagePart` | HCTP head/body/arms/leg fresh→blue→red; head red = bleed | Survey §3 |
| `fireProLogic` | CPU Logic slot: caller-supplied {situation: 0–100}, validated | Survey §4 (shape only; tables MISSING) |
| `rivalry2k14` | 2K14 Rivalry Manager: weeks caller-supplied, theme one of the 8 PPV themes | Survey §8 |
| `setPersonality` / `recordInjury` | 2K16 sliders slot (caller-supplied names/values 0–100); injury with `storylineDriver: true` | Survey §8 |
| `performanceCenter` | 13 named PC drills only; logs to `trainingLog`; +10 XP at the Bannon-defined training rate from `tickWeek` | Record §1.3.2 (list); rate from Career brick |
| `dojoTraining` | KoC2 Dojo slot (drill name caller-supplied) | Survey §9 (structure only) |
| `koc2MatchMaker` | Match Maker dual goals (attendance + avg rating, caller-supplied) | Survey §9 |
| `koc2AudienceRubric` | 9 rubric categories listed | Survey §9 |
| `vpw2DiveClips` | 5 VPW2 dive clips listed; only 2FED damage 25 + 2C25 damage 22 confirmed | All-games brick / `dr_jr.json` moves 262/118 |
| `setRage` | Tekken Rage flag (boolean) | Survey §11 (rule only) |
| `tower2k19` | 2K19 Towers Gauntlet/Steps tracker (steps caller-supplied) | Survey §8 |
| `inventory` / `scores` / `score` / `pullinStatus` / `missing` / `pullinSummary` | Full per-source + per-system registry (9 sources, 11 systems) | This file |

**Refuses (checked in tests — refuse rather than invent):** `defJamMoneyUpgrade`, `weightCheck`, `scoreAudience`, `payback2k19`, `matchRating2k19`, `buzz2k19`, `money`, `myStats`, `vpw2Clip` (BLOCKED — PR #128), `tekkenClip` (BLOCKED — 383 PARTIAL), `rageBonus`, `myriseChapter` / `subtitleCareer` / `playRTR2K26` (delegated to the Career brick's MISSING).

**Not wired (deliberately):** the WE resolver rules (reversal-hold strength, DQ-witness, referee bias, pin ticks) — that is PR #140's lane, not this one. No 2K26 chapter/promo/cutscene values — none exist in hand to wire. No money anywhere — no values exist in hand. No KoC2 values — 0 decoded.

## 5. Still blocked — plain words

1. **2K26 chapter words don't exist in hand.** MyRISE's 2,451 files, the 13 drill contents, the 329 KB promo subtitles, the 19 KB career subtitles, the 12,728 cutscene files, and GhostWriter's 22 files all need VM/CAK extraction, and the VM was at 100% disk on 2026-11-20. Cheapest first: GhostWriter (~500 KB), then the four subtitle files, GameTypeData, MusicList, MyStats (139 KB).
2. **No money anywhere.** No budget/currency value exists in any source in hand. MyGM budget, Def Jam upgrade amounts, HCTP ShopZone SD$ values, SvR 2006 budgets — all missing or not in hand. Career money cannot be built until one of those is decoded or the owner sets a number.
3. **KoC2 is 0 decoded.** The MVS bitstream is uncracked and no candidate plaintext has been identified. Everything KoC2 — Match Maker numbers, Audience weights, Dojo values, all motion — waits on that crack, then file 01999.
4. **VPW2 clips aren't playable.** PR #128 is open and unmerged (Mars reviews first); the NPY → Bannon clip conversion for 1,101 used clips and the skeleton retarget don't exist yet (VM-only).
5. **Tekken clips are all PARTIAL.** All 383 have no receiver and no root travel; King `.tkmvst` (2,787 moves) lives only as an expiring GitHub Actions artifact (~2027-02-19) with no durable home decided.
6. **2K19 clips aren't playable.** PR #148 (root motion) + PR #147 (viewer) need Mars review; the PAC unpacker is missing from every repo and must be re-ported before the 285 MB packs can be used.
7. **Recomps are on disk, not built.** 2K14 (BSD-3), Def Jam Vendetta + FFNY HCTP (GPL-3.0), No Mercy + VPW2 (GPL-3.0), Tekken (PolyForm-NC / MIT) — all need the owner's own game copy/disc/ROM + a build machine. 2K16-PC has no general licence (reference only). The second SDK batch (`bannon-sdks-free/`) was stopped by an execution-risk check and is NOT verified — do not count any of it as landed.
8. **Wrestling Empire needs a review and a purchase decision.** PR #140 is stacked on #120 (Mars reviews first); the $19.99 Steam purchase is an open owner decision — do not buy unasked. The Animator-clip pipeline is a new build.
9. **Fire Pro needs an inventory first.** No game, no teardown, no decomp, no clip count anywhere. Count moves with actual animation data vs logic-only specs before scheduling anything.
10. **Rosters are 0 fully named, and that gates Career too.** Pick-any-character works in the brick, but a fixed Career roster needs the era snapshot owner call (Bk3 / Bk4 / Bk5 Act I / Bk5 post-Crash / Bk5 Pt 2); 13 people sit on two-plus rosters across eras. GMs for 8 of 9 weeklies are still owed (only UNLOCKED has a named GM, Cody Callahan).
11. **Owner decisions owed (from the modification plan §3.12 — do NOT decide here):** D1 created-wrestler vs pick-any-character; D3 Book 7 / New Game Plus boundary (Career NG+ vs God Within handoff); D4 what the 2 division-based storylines are; D5 M/F pivotal-choice override; D8 Bannon-as-owner beats (Career vs GM); D14 Career calendar; D16 LP/astrology as gameplay stats.

## 6. Critical path (in order)

1. Extract GhostWriter (22 files, ~500 KB) + the four subtitle files + GameTypeData + MusicList + MyStats — cheapest VM pulls; unblocks Career story + stats.
2. Merge PR #128 (VPW2, Mars review) → NPY conversion + retarget → VPW2 clips become Career moves (Spirit Meter already wired).
3. Merge PR #148 + #147 (2K19, Mars review) → re-port PAC unpacker → 2K19 clips + Payback/Towers/5-star values become available.
4. Decide the King `.tkmvst` durable home before ~2027-02-19; pair the 383 Tekken clips (AKI P1/P2 or authored reactions).
5. Crack KoC2 MVS bitstream, then file 01999 — longest pole, last.
6. Build recomps on the build machine from the owner's own copies (2K14 → Def Jam → AKI → Tekken 3) — only after the owner confirms the copies.
7. Re-score with this same method after each phase. Career reaches 2 per system only when values are decoded + wired + proven playable — structure + this brick is score 1, and money stays 0 until a currency value exists anywhere.

## 7. Sources

- `bannon-career-gm-universe-100.md` — §1 inventory (MyRISE 2,451 files; PC 13 drills; promos 11; CutsceneAssembly 12,728; GhostWriter 22 files score 0; MyStats 139 KB score 0; Sdb score 2; MyGM 30 tables / 479 stars; Universe 29 shows / 167 actions / 5 named), §2 wiring bricks (`BANNON_CAREER_MODE`, 116 tests), §3 modification plan (re-write/re-skin/new counts, P1–P6 forks, D1–D17 owner decisions).
- `bannon-other-wrestling-games-survey.md` — §§1–9, 11: AKI/VPW2, Def Jam, HCTP/WMXIX, Fire Pro, SvR 2006–2008, TNA, MDickie/WE, 2K series, KoC2, Japanese games, fighting systems; Tier 3 systems table; buy list + watchlist (nothing bought).
- `bannon-gap-other-games.md` — §§1–3, 7–9, 11: 2K19 973 clips + PRs #148/#147/#116/#121; VPW2 6,291 clips + PR #128; Tekken 383 PARTIAL; WE decomp line counts + PR #140; Fire Pro specs-only; KoC2 0 decoded + MVS blocker; SDKs on disk, not built, second batch unverified.
- `bannon-all-animations-clips-sources.md` — §3: 2K26 AnimIT bank (932 moves / 4,829 clips, 169 decoded, 97 landed, only chop 4662 live); 2K19 973; VPW2 6,291; mod packs 35 moves / 137 clips, 0 decoded.
- `bannon-all-games-tekken-vpw2-koc2-brick.js` — 15 VPW2 clip JSONs (523 frames); Frog Splash damage 25 / Superplex damage 22 verified vs `dr_jr.json`; Tekken + KoC2 refused in that brick.
- `bannon-show-mode-systems-100.md` — 28-system audit (1 at 2, 16 at 1, 11 at 0); MyStats row.
- **Not a source:** any attribute value, XP rate, money amount, damage number, rubric weight, or dialogue line not cited above. Those are MISSING, labelled as such throughout, and the brick refuses them.
