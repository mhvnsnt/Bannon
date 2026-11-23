# Bannon — shows / Universe / Island + branding + phone/PWA lane record

**Date:** 2026-11-22 · **Lane:** wired-shows-branding-phone (this file)
**Sources read:** `bannon-2k26-show-universe-island.md`, `bannon-branding-measurements.md`,
`bannon-2k-quality-phone-pwa.md`, `bannon-HANDOFF-2K26-100-percent.md`, plus
`bannon-finish-here.md` and `bannon-branding/INDEX.md` for the state already on disk.
**Standing rules:** branch → PR → merge always, never push to main directly, no force pushes,
add-only zero-conflict PRs. CHECKPOINT.md first, update after every step.
**Deploy rule:** any asset loaded BY NAME at runtime goes in BOTH
`tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` **and** `scripts/bundle_apk_assets.cjs`,
or it 404s on phone/APK while working locally.

**Owner correction, 2026-11-22 (applies to this whole lane):** all the stuff said to be
underneath 2K quality is all the stuff to improve — improve EVERYTHING, because the combat,
the everything, is really underneath 2K quality right now as a whole. That is why we need
to get everything from 2K in and wired up, and all those other games. In this lane every
below-2K item (combat, animations, rings, arenas, textures, characters, UI, systems) is
in scope to improve to 2K level, not just the wiring items. **Source order: extract from
2K26 first, fold in other games second, build only what is genuinely not in the files.**

**Status labels:** **done** (verified in this lane or on disk with proof) ·
**prepared-for-VM** (exact command + inputs written down, cannot run in this workspace) ·
**blocked** (exact reason + next step) · **owner-gated** (owner decision needed, listed §8).

**Re-scored baseline carried forward (2026-11-22 ~13:45 ET, handoff §2 — not re-audited
in this lane):** content ~10% (style/parity), structure 12/28 ≈ 43%, files mapped 38.5% /
extracted ≤1.8% / decoded ≤0.2%, code 0/28 systems at score 2, appended/live 0%.
Live footholds (do not re-wire, build on them): ring kit (PR #351) + chop clip 4662
(PR #353). Retired lines — do not repeat: "zero 2K26 data live"; "0% merged"
(7 show/mode PRs #169/#170/#174/#178/#186/#188/#196 merged 2026-11-21);
"#309/#310/#311 dirty/conflicted" (all three merged True 2026-11-22);
"abandoned arcade" (Bannon Arcade is live, merged 2026-11-19, 30 games).

---

## §1 — Shows / Universe / Island (per-system status + next step)

### 1.1 Show-creator merge — BLOCKED (needs a repo checkout; prepared)

- **State:** two show creators, unmerged. React `ShowCreator.tsx` (`bannon_show_v1`, PR #170
  merged) has 6 sections (Details, Music/JUKEBOX, Locations/towns-arenas, Bumpers, Graphics,
  Saved) — no roster/participants, no championships, no divisions, no power rankings, no
  match table, no GM, no day-of-week. In-engine `BANNON_CREATE_SHOW_2K26` mirrors all 9
  2K26 sections one-for-one (Show Details, General Manager, Participants, Number of Matches,
  Match Table, Edit Championships and MITB, Edit Divisions, Edit Power Rankings, Day) +
  Saved + card; RUN SHOW plays match 1 live through the real fight engine
  (`BANNON_UNIVERSE.playMatch` → `MATCH_SETUP` + `startFight`); PLAY MATCH runs one match;
  SIM SHOW resolves through the Universe sim (`simMatch`/`applyResult` — records, momentum,
  title changes land in the Universe). `.showprofile` saves upsert a compat entry in
  `bannon_show_v1` so the React creator lists them once PR #170 lands.
- **Next step (prepared-for-VM, Batch A4):** merge into one editor keeping the `.showprofile`
  round-trip (48 checks in `test_show_logic.cjs` must stay green) and the `bannon_show_v1`
  compat upsert. In 2K26 custom shows are made **inside Universe mode**, not in the Creation
  Suite — the merged editor must live on that structure. No `.showprofile` format exists in
  2K (shows live in save data); Bannon's 19-field format is Bannon-defined, modelled on
  `.arenaprofile`. Extraction target for it is `CreateShow/` (42 files) +
  `ShowPresentation.jsfb` + the two UI screen files, checked against the editor.

### 1.2 The 7 weekly shows (Book 5, verbatim names — no renames) — PREPARED, not shipped

One `.showprofile` (19 fields) + one arena preset + one reskin plan per show; each proven by
RUN SHOW (live match 1) + SIM SHOW on the hosted build. Per show: up to 8 championships +
up to 2 MITB; divisions + power rankings drive card generation and sim boosts (top 3 ranked
get a sim boost + show up more on generated cards). Two Mondays + two Wednesdays is canon
(Act I lineup vs post-Crash lineup), not a mistake.

| Show | Day | Brand | Arena | Slogan | Colours |
|---|---|---|---|---|---|
| MONDAY NIGHT NWC | Monday | NWC | NWC_2K | "They fight for honor. We fight for equity." | `#7a3ad0` / `#22ff88` |
| WEDNESDAY NIGHT SLAUGHTERHOUSE | Wednesday | STICKUP | STICKUP_2K | "Blood for the Martyr." | `#ff2222` / `#1e1e1e` |
| FRIDAY NIGHT JPCW | Friday | JPCW | JPCW_2K | "We are the bone-breakers. We are the architects of pain." | `#2c3e78` / `#33ccff` |
| SATURDAY NIGHT LEVEL 99 | Saturday | SHINOBI | SHINOBI_2K | "I am the meta. I am the frame rate." | `#39ff14` / `#0a0a0a` |
| SUNDAY NIGHT CORE UNLOCKED | Sunday | BUC | BANNON_2K | "You can't delete the root directory." | `#ffcf33` / `#111111` |
| MONDAY NIGHT IRON | Monday | IRONDOJO | IRONDOJO_2K | "We don't fight for ratings. We fight for rations." | `#8895a5` / `#34495e` |
| WEDNESDAY NIGHT VOGUE | Wednesday | HOLLYWOOD | HOLLYWOOD_2K | "Tonight we don't wrestle. We perform." | `#d4af37` / `#111111` |

**Status: prepared-for-VM (Batch A4, after A1–A3).** Blocked on: Tier 0 decodes (A1),
the append (A3 — bricks are merged but not in `BANNON_v150.html`), and the show-creator
merge (§1.1). No show file ships before RUN SHOW + SIM SHOW pass on the hosted build.

### 1.3 The 10 brands still without weekly show names — OWNER-GATED (listed, not invented)

**AWE, BANNON, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING.**
The books name supercards/tournaments, not weekly TV. Book supercards/PLEs can ship as
event shows on the same `.showprofile` structure, flagged as events (Life in Limbo,
Ascension Tournament, Tower of Babel, THE CRASH, King of the Pit, The Last Bell &
Kayfabe Protocol, etc.). No weekly names are invented here. The 6 canon companies'
names/palettes are also still pending (`docs/ARENA_MAP_WWE.md`) — no show can be branded
for them until the owner names them.

### 1.4 The 28 systems — status + next step (score: 0 missing, 1 structure/registry, 2 values decoded + wired + playable)

| # | System | Score | Status / next step |
|---|---|---|---|
| 1 | Create-A-Show (9 sections) | 1 | Editor mirrors all 9; no real 2K26 show data file in hand. Next: extract `CreateShow/` + `ShowPresentation.jsfb` (§5.3 — needs disk relief if in an unextracted CAK; check bf02 first), then §1.1 merge. |
| 2 | Universe (167 story actions) | 1 | 167 UNI_Action inventoried + registry + brick drives `BANNON_UNIVERSE.rivalry`; `UniverseData.jsfb` 238 KB (bf02, Tier 0) missing; subtitles missing. Next: A1 decode → wire values into `BANNON_UNIVERSE` (rivalries, divisions, power rankings as data). |
| 3 | Universe Wizard | 0 | None in Bannon. Next: build Bannon-original on the 2K26 structure (pick weekly shows + PLEs, assign superstars + champions, choose start month). Build-only — no 2K code for it in the files. |
| 4 | WWE Draft | 0 | None in Bannon. Next: build Bannon-original (trade between shows over a week, max 8 drafted per playthrough, rules/timeslot customisable or removable). Build-only. |
| 5 | Watch Show mode | 0 | None in Bannon. Next: build Bannon-original (pure sim watch). Build-only. |
| 6 | Promos (11 files) | 1 | Structure wired; `Subtitle_Promo.jsfb` 329 KB missing (biggest subtitle file). Next: extract + decode subtitles; add Self-Promo (turn hero/heel, switch division, set challenges, leave a show) + Call-Out/Interrupt types. |
| 7 | MyGM (30 tables) | 1 | 30 tables inventoried + registry; values in unextracted `.jsfb` missing; stars/DCGs missing (bf02). Next: A1 stars/DCGs + Dramas table (358 KB) → Bannon GM system, 50-week season, Power Cards toggleable, 3 new GMs as Bannon promoters (General Manager → Promoter). |
| 8 | MyRISE (2,451 files) | 1 | Structure wired, maps onto `BANNON_CAREER` + `BANNON_STORY`; chapter contents in unextracted `.jsfb` missing; subtitles missing. Next: decode chapter contents → 2 division-based storylines as Bannon career paths (heel/babyface decisions); keep playing after the main stories. |
| 9 | Showcase: Punked (89 files) | 1 | Structure wired; ShowcaseMaster/Config values missing; subtitles missing. Next: decode values → build the structure as a Bannon showcase with Bannon canon characters/story. **Owner-gated:** canon subject (book character / Bannon himself?). The Punk footage/story is 2K's — structure is the pull, not the footage. |
| 10 | MyFACTION (757 UI paths) | 1 | Structure wired; Bannon equivalent is `BANNON_CARDS` (offline only); card values in unextracted MyF files missing. Next: card values from MyF files once extracted; Quick Swap as a Bannon team mode. Live-service server is not replicable offline — offline equivalent by design. |
| 11 | Tournament (16 files) | 1 | Structure wired; flow/values missing. Next: extract + decode flow/values. |
| 12 | The Island / Orion (808 files) | 1 | 408 `.jsfb` decoded (registries 12/12, OrionRewards 861 rows — see §1.5); quest `Story_*.jsfb` no source; Sdb blocked (encrypted); ranks/towers/events/badges no source. Next: Sdb first (§1.6), then pull the NO SOURCE files (§1.5). Island folds into God Within — no separate Island menu/mode (owner rule). |
| 13 | Performance Center (13 drills) | 1 | List wired; drill contents missing. Next: drill contents → `BANNON_WARM` / The Training Ground (Performance Center → The Training Ground). |
| 14 | GhostWriter story system (22 files) | 0 | Missing entirely — highest value for God Within story work. Next: extract + decode; if unextractable, build the Bannon equivalent on its documented table structure (CameraPresets, Locations, MatchIDs, StorySystemAnimations). |
| 15 | Cutscene engine (12,728 files) | 1 | Refs wired; assembly contents missing. Next: extract/decode assembly contents (CutsceneAssembly 3,610 files + Cdef/Csa databases). |
| 16 | Highlight Reel (189 files) | 1 | Refs wired; contents missing. Next: extract/decode contents. |
| 17 | Jukebox / music | 1 | Engine has `BANNON_JUKEBOX`; track list missing (`MusicList.jsfb` 64 KB). Next: extract + decode track list. |
| 18 | Championships + MITB (99 belts) | 1 | Registry wired (99 belts, 12 logo groups); belt display names missing (Sdb); belt art/geometry missing (2.3 GB in bf01/02/03). Next: Sdb for names; bf01/02/03 extraction for art/geometry. |
| 19 | Match types (33) + rules | 1 | 33 types, 15 win conditions, 16 rule settings wired; per-type rule VALUES missing (`MatchCreatorTables.jsfb` 73 KB, bf02 Tier 0). Next: A1 decode → wire values. |
| 20 | Stables / tag teams | 0 | `TeamsTable.jsfb` 14 KB missing (bf02 Tier 0). Next: A1 decode. |
| 21 | MyStats | 0 | `MyStats_Database.db` 139 KB missing. Next: extract + decode. |
| 22 | Director (camera) | 0 | `director2_wwe.iff` 1.78 MB missing. Next: extract. |
| 23 | Post effects / palettes | 0 | Missing (bf01). Next: extract from bf01. |
| 24 | Hide/culling | 0 | HideCtrlData 6.8 MB missing. Next: extract. |
| 25 | Tutorials / FTUE | 0 | `TutorialModes.jsfb` + FTUE subtitles missing. Next: extract + decode. |
| 26 | Community Creations (27 files) | 0 | Category data reusable; upload/download is live-service, not replicable offline. Next: Bannon offline equivalent only. |
| 27 | Online (94 files) | 0 | Live-service; rule/lobby config tables reusable offline, not yet pulled. Next: pull config tables only; no server replication. |
| 28 | String DBs (Sdb, 12 + 6 Orion) | 0 | 12 extracted, 0 decoded — encrypted (whole-file outer layer). Next: §1.6. |

**Totals: 12 at 1, 0 at 2, 16 at 0.** A batch counts as done only when merged **and**
appended **and** phone-verified. Decoding alone does not score 2.

### 1.5 Island — decoded content (done) vs NO SOURCE (blocked)

**Done (2026-11-21 lane, verified):** 408 `.jsfb` walked (12 local bf02-full/Orion/ + 396 VM
bakedfile03/Features/Orion/, 1.7 MB; 637 KB compact tables in
`assets/data/godwithin/island/`). Registries 12/12: Superstars rewards = 5 charIds
1465–1469, all named (Bobby Newton 1465, Marshall Thompson 1466, Odette Beaumont 1467,
Dahlia Hex 1468, Delilah Hex 1469 — the five Chapter 1 quest-reward unlocks);
CAS parts Available 1,617 / Purchasable 1,096 / Rewards 122 / DLC 2; weapon props
21 reward props. **OrionRewards.jsfb DONE (861 rows):** type 8 = CAS part reward
(113/113 join), type 11 = weapon prop reward (17/17 join), type 10 = superstar reward
(5/6 are charIds 1465–1469). Quests: `quests.jsfb` (24 rows) + `QuestMessages.jsfb`
(34 rows, speakers verified 34/34 in the 922-profile charId set, incl. CM Punk 312,
Rhea Ripley 816, Cody Rhodes 1025, Liv Morgan 734) + all 251 Features/Orion DCS scene
files. DCS speaker profiles corrected the v1 faction assignment: 101A Tradition
(Cody 87 lines + Odette 45), 102A Shadows (Rhea 95 + Hex twins 56), 110A/111A/112A
Tradition, 130A/131A/132A Anarchy (Bobby Newton); 103A Anarchy and 120A/121A/122A
Shadows confirmed. Fold-in v1 wired into God Within (30 zones, 16 quests; headless
harness 127/127 pass; PR #196 merged, brick not appended — see A3).
**Blocked — NO SOURCE in any extracted subset:** quest `Story_*.jsfb` files (16),
`QuestStoryLines.jsfb`, `Orion/Ranks/*`, `Orion/Prestige/*`, `Orion/*XPDataTable.jsfb`,
`Orion/TowerMode/*`, `Orion/Events/*`, `Orion/Badges/*`, `Orion/Boosts/*`,
`Orion/ModsAndStips/*`, `Subtitle_Orion.jsfb` (not found anywhere — searched local
bf02-full, bf01–bf03, whole VM tree). Quest names come from the public guide; the
name→Story_-id mapping is not established by any decoded file. Public-guide facts only:
prestige Recruit → Disruptor → Blueprint → Legend; towers small/medium/large.
**Next step:** Sdb first (§1.6), then pull the NO SOURCE files from further CAK extraction
(§5.3). Wire decoded content into `BANNON_GODWITHIN_ISLAND` + `assets/data/godwithin/island/`,
replacing Bannon-assignment stand-ins (5-node towers, numeric faction assignment) with real
values where the files earn them; keep the "Bannon assignment" label where they do not.
Live-service Island systems get offline equivalents, not server replication: MyTAG → local
co-op tag, Seasonal Ranked Play → local seasons + leaderboards in localStorage,
Ringside Pass → offline reward track, shops → `LIFE.buy` / `LIFE.stock`.
Verify: walk the full 30-zone path (harness BFS 127/127 green), complete a Chapter 1
questline per faction, earn a reward unlock through play. The Island's 3 factions
(Tradition/Shadows/Anarchy) are 2K26's, not Bannon's — Bannon's factions are the OTTR ones;
Island quest content is re-skinned to God Within beats, not shipped as WWE content.

### 1.6 Sdb — the single highest-value decode after Tier 0 — BLOCKED

12 `.sdb` + 6 Orion `.sdb` already extracted; **0 decoded — encrypted** (whole-file outer
layer; `ENG_Orion.sdb` "is encrypted … Not cracked by this lane"). Unlocks: TBD move names
(5,596 TBD + 887 unnamed records), belt display names, all UI strings, entrance motion
names, Island dialogue words. Until Sdb lands, every name stays ID-only and **no dialogue
words exist anywhere** in the Island.
**Exact next step:** check the sibling SDB lane's result first — do not start a fresh crack
from scratch — or find a community-decrypted copy. Owner direction (§0.4 of the show plan):
where a system cannot be pulled directly, build the closest equivalent that exists.
No leaked SDKs and no pirated game copies are sought anywhere (owner's "cracked"
clarification: "cracked" = already cracked/decoded/extracted, NOT cracked/leaked SDKs).

### 1.7 Universe verification target (Batch A5)

UniverseData values (A1) → `BANNON_UNIVERSE`. `Subtitle_Universe.jsfb` 118 KB (bf01) —
extract + decode. Matchmaking sliders (card sorting, scoring, title-match/rivalry/match-type
bonuses) + blank-canvas option (remove all default rivalries). Improved MITB cash-ins.
Verify: a full Universe week (all 7 shows + 1 PLE) sims and plays on the hosted build;
a draft moves a superstar between shows and the rosters update everywhere.
Exit: Universe, Wizard, Draft, Watch Show, Promos → 2 (+5 systems).

### 1.8 Batches in order — do not skip ahead

- **A1 — Tier 0 bf02 decodes, DO FIRST, on the VM** (~1.1 MB, already extracted; see §6.1).
  Exit: up to +5 systems at score 2 (Universe, Match types, Stables, MyGM, entrances) —
  only after wiring + playability.
- **A2 — Merge #369 (steps) → #352 (150 clips) → #356 (bf02+bf50 CAKs)**, Mars review each,
  CHECKPOINT first, no force. #369 first (fixes a live-build wrong placement, 4.56 m off):
  28/88 PropsSets place TWO stairs at (+304.4, 0, ±304.4) cm → Bannon (+3.044, 0, ±3.044),
  yaw 45°/135°, tall end toward ring centre. Then #358 (936-charId audit), #371
  (commentary desk), #372, #198 (Joemashups), #374 (fg-04 launcher, 166 files, ~785 MB),
  #375 (Audio v4), in dependency order, then animation seam #148 → #130 → #147.
  Open PRs at last re-check: 28 (grown since — PR #389 is now newest; PR #376 handoff open).
- **A3 — The append (first batch that moves live % off 0%).** Run in order:
  `tools/bricks-2k26/append_bricks.py` + `append_bricks_modes.py` + `append_bricks_creation.py`
  (idempotent, skip bricks whose marker is present). Deploy-tree check in BOTH lists in the
  same PR. Fresh `phone_play` census (§3). Exit: the seven already-merged show/mode PRs
  become playable for the first time; re-score §1.4 with the new census attached.
  A merge without the append does not move the live percent.
- **A4 — Show-creator merge + 7 weekly shows** (§1.1–1.2).
- **A5 — Universe** (§1.7). **A6 — Island / Sdb** (§1.5–1.6). **A7 — Remaining modes**
  (§1.4 rows 7–11, 13, 15–25). **A8 — Remaining extraction** (§5.3; raises the ceiling,
  not the live count): full 4,779-clip decode run (idle/walk/run first, then strikes,
  grapples, slams, reversals — one move, one proof, one PR), VPW2 NPY conversion (PR #128),
  Tekken receiver pairing (383 clips, all PARTIAL — no Tekken move is FULL until it has a
  receiver), WE Animator-clip pipeline (new), KoC2 MVS crack (last — longest pole).
  Deliverable: re-scored COVERAGE table. Live % moves only when a batch above wires it in.

---

## §2 — Branding (images)

**Owner direction:** get ALL branded rings (AAA, IMPACT, WWE Raw/SmackDown/etc.) and change
ALL branding images/logos to match Bannon canon — the OTTR books universe and the BANNON
game. No WWE/AAA/IMPACT branding stays on a ring in Bannon. Reskin pipeline:
`src/data/arena_reskin.ts` (`ReskinPlan` + `LogoSwap` mat/apron/tron/barricade/stage +
`NameSwap` + `TrimSwap`); the `.arenaprofile` logo field ([33]) is rewritten to NONE on
export. Registry: `assets/images/bannon_show_images.json` v1.0.0, 73 slots, 17 brands
(logo 512×512 PNG transparent + SVG; apron; titantron 1024×512; floor/wall 1024×1024 for
6 brands: BUC, BANNON, AWE, SHINOBI, STICKUP, LUCHA).

### 2.1 Measured targets — DONE (spec, not generation)

`bannon-branding-measurements.md` §4: 20 surfaces with exact target px. The generation
rule going forward: the generator must be told the exact target px + aspect per surface
before each image. Key rulings: apron **1024×256** (4:1) — ruling C1, the 17 registry
apron PNGs at 1024×128 are undersized in height; tron art always **1024×512** (2:1),
display size is per-arena (2K26 RAW-style tron measured 19.544×5.954 m; Bannon spec
default 16.76×7.62 m; registry 8.4×4.2 m note is unattributed — do not use until sourced);
mat-centre **1024×1024** = the full mat (no sub-zone exists — UVs span the full texture,
§6 #2 resolved); wall has two different slots (stage-wall 1024×512 vs registry wall
1024×1024, ruling C4 — keep separate). Announce table: live number is the Bannon UE slot
default 240×75×76 cm — **never** quote as "2K26 mesh measured" until the .mcd step runs
(§6.1, VM-only). Floor/wall art exists for **6 brands, not 3** (ruling C5; rebrand file
§2.3 corrected in the prior lane).

### 2.2 Counts — verified in this lane with PIL

- **Base set: 97/340 generated** (20 per brand × 17 brands). Per-brand: BUC 8, BANNON 8,
  AWE 4, JPCW 8, NWC 4, LUCHA 4, RISING 8, MAPLE 4, IRONDOJO 4, SANDLOT 4, OCTAGON 8,
  LEGACY 8, NETFED 8, PROVING 8, STICKUP 1, HOLLYWOOD 4, SHINOBI 4. No brand is complete.
- **Resize pass: DONE** (prior lane, re-verified this lane — all 26 files in
  `~/workspace/bannon-branding/resized/<brand>/` at exact target px: 15 logos 1600² →
  512×512, 11 mat-centres 1600² → 1024×1024, LANCZOS). Originals untouched.
- **Re-makes: 8/71 DONE at exact target px (PIL-verified).** Batch 1 (prior lane):
  STICKUP 05 apron-side → 1024×256 (was portrait 1280×1920, the worst file in the set),
  RISING 01 logo → 512×512, BUC 03 mat-centre → 1024×1024, MAPLE 03 mat-centre →
  1024×1024. **Batch 2 (this lane):** NETFED 03, SANDLOT 03, SHINOBI 03 mat-centres →
  1024×1024; BUC 02 wordmark-lockup → 2048×512 (generator native 3200×800, LANCZOS
  downscale). All 5 wrong-aspect mat-centres are now fixed. Old wrong-aspect files moved
  (not deleted) to `<brand>/superseded-wrong-aspect/` (8 files there now). No rate-limit
  hit in either batch. Note: generator filenames arrived with a doubled
  `media-generation-media-generation-` prefix and were renamed to the standard stem
  before downscaling.
- **Still to do: 63 re-makes + 243 new images (surfaces 09–20).** Next batch, worst-first:
  all 02 wordmarks (15 left) at 2048×512, then all 04 apron-fronts at 1024×256, then
  05/06/07/08. Then surfaces 09–20 at §4 targets from the start.
- **Registry fix (open):** re-make the 17 registry apron PNGs at 1024×256 (ruling C1),
  or file a correction to the registry note with a cited source. Do NOT stretch
  1024×128 → 1024×256 — that distorts the art.
- **Per-brand missing lists:** `bannon-branding/INDEX.md` (updated this lane with batch 2).

### 2.3 Resume plan — DO NOT retry through a rate limit (hard stop)

The media pipeline hit HTTP 429 during the original 97-image run (each brand agent
stopped after its first 4–8 images). Rule: **batches of 4, target px in every prompt,
PIL verification before counting a file as done; if a 429 (or any rate-limit error)
appears, stop that turn — do not retry, do not work around it, record the batch as
blocked and resume in a fresh run.** Do not regenerate the 97 on disk or any file already
at the right aspect — resize only. STICKUP note: surfaces 01–04 failed first with a
`privsep transport failed … Broken pipe` error; in a fresh run they may be retried, but
confirm first; surface 05 apron-side is the only STICKUP file on disk (now re-made at
1024×256 in batch 1). The 429s have cleared for now (batches 1–2 ran clean), but that is
a per-run observation, not a guarantee — the hard-stop rule stands for every future batch.

### 2.4 Branding quality bar (owner correction §4 applied)

Every branding image must be at the measured target px **and** read as Bannon canon at
2K quality: real brand marks, correct colours/taglines per brand (see §2.2 / INDEX.md),
no WWE/AAA/IMPACT/TNA branding in any prompt or output. A wrong-aspect file is not a
finished file even if it looks good — it is a re-make. Grey/untextured renders are not
shown (see §4.3).

---

## §3 — Phone / PWA

### 3.1 The budget (measured — do not exceed it)

- **Current measured phone state (Wave 5, stated — no `report.json` in the repo):**
  **617,185 tris / 77 skinned / 75 shader programs** (412×915 phone). Budget: **~150k
  tris total, skinned = wrestlers + ref only, <60 shader programs.** Cut needed: ~467k
  (~76%). The stated 323k + 233k + 198k = 754k does **not** add up to 617k — do not
  allocate from 754k. Re-run `phone_play.cjs` first and read `census.groups` +
  `census.heaviest`; that is the only honest per-group breakdown.
- **Proposed allocation (to be reset from the fresh census):** fighters + ref 54k (18k each,
  `decimate_rigs.cjs --target 18000`) + ring kit ≤40k + Raw arena ≤30k + crowd ≤30k ≈
  154k — already at budget with no slack for UI / props / stage. If the fresh census shows
  fighters are already low-poly in the phone run, reallocate that headroom to the ring/arena
  instead of cutting them further.
- **Placed ring total, recomputed from the measured reference set: 121,076 tris / ~135
  meshes** (rope 12×4,145 = 49,740 + barricade 48,448 + turnbuckles 12×842 = 10,104 +
  covers 12×346 = 4,152 + LED posts 3,876 + LED apron 4×432 = 1,728 + mat 464 + floor
  1,197 + mattress 1,003 + titantron 364). The ring-kit plan's 120,080 was borrowed from
  the re-converted index set; the measured reference set is 996 tris heavier. Re-base all
  decimation targets on the measured 121,076, not the index 120,080. Per-file drift:
  rope 4,145 vs 4,064 (+81), LED corner post 3,876 vs 3,852 (+24), arena chair 632 vs 352
  (+280), stadium chair 212 vs 152 (+60).
- **Ring phone targets (keep the look, cut the cost):** rope 49,740 → 4,800 (400/span,
  `optimize_gltf --mode=simplify --tris=400`, error 0.001, `lockBorder: true`, fingerprint
  verify — 26 joints, 2 prims, `_root` identity); barricade 48,448 → 8,000 (only after the
  per-mesh dump names the heavy meshes — do NOT swap in `barricade_full_a/b`, a flat LED
  strip, not a barricade); turnbuckles 10,104 → 3,600; covers 4,152 → 1,800; LED posts
  3,876 → 2,000; LED apron/mat/floor/mattress/titantron keep (mat and floor are colliders
  fighters stand on — do not decimate them). Ring total → ~25k. Rope + barricade alone
  save ~85k. Mesh count does not fall with simplify — draw-call / skinned-mesh reduction
  is a separate plan (fewer clones, merged static meshes, non-skinned rope); do not claim
  a draw-call win from decimation alone. After every decimation re-run
  `ring_2k_truth.cjs` (68/68) + `rope_2k_truth.cjs` + a live fight check (Rapier colliders
  bake from the decimated mesh; barricade/turnbuckle/post/apron/mat decimation changes the
  collider — playtest a body thrown into the barricade for tunnelling / phantom edge).
- **Textures (the phone cost nobody budgeted):** ~30 MB embedded images in the 17 kit GLBs,
  mostly normal-map PNGs (`ring_mat_nrm` 2048² = 4.87 MB; barricade straight-panel normal
  2048² = 5.67 MB; apron normal 2048×512 = 2.14 MB). Rules: `optimize_gltf --mode=texture
  --max=1024` on shipped GLBs (WebP; **KTX2 is not wired** — do not claim KTX2 until it is);
  normal maps downscale to 1024 max on phone, keep 2048 for desktop/Unreal; colour JPEGs
  stay (already small); emissive maps stay at 256²; GI-bake proxies (`_GI_`, `_caa_scroll`,
  `_rope_low`) are removed by `dress()` already — do not ship them to the phone at all.
  Ship phone GLBs as a **separate, decimated set** (e.g. `assets/models/2k26/phone/`), not
  as an overwrite of the full-quality reference set.
- **Arena shells (2K19):** bake the 23 skinned pieces to static (skinned 77 → ~54; baking
  loses their motion — phone trade-off, gate on look-check, keep full versions for
  desktop/Unreal); decimate the big static pieces (ceiling light 116,237, `fleetcenter_new`
  43,092, fence 37,102, curtain 10,872, header 8,784). Target: arena ≤30k tris, 0 skinned.
- **Crowd:** instanced (32 instanced meshes, 0 skinned in the hosted census). FIX 3
  (~110 tris/fan, touch default low 1,500) is **unverified in the live brick** — measure
  per-fan tris from the next census, don't trust the bullet. Far fans: impostors/billboards
  (~20 tris/fan); near fans (r ≤ 16 m) stay articulated. Target: crowd ≤30k tris.
  **No impostor/billboard code exists today — it must be built.** Crowd must be textured
  (24-colour shirt palette + 4×4 pattern atlas, 8 skin tones, 7 hair colours) — a grey
  crowd is the same failure as a grey arena.
- **Fighters / ref:** `tools/assets/decimate_rigs.cjs --target 18000`, skinqa + validate,
  Toxin-vs-Locomotive probe. Target: 2 fighters + ref ≤54k tris. Never decimate the whole
  80-attire library in one PR; do the match bodies first.
- **Shader programs 75 → <60:** the census counts programs, not files. The 2K19 shells'
  148–216 materials each are a program problem — merge materials when the shells are
  textured (one material per surface type, not per mesh).

### 3.2 Fresh phone_play census — PREPARED, not run (VM-only)

**Exact command (on the VM / machine with the checkout + Playwright/Chromium + hosted build):**

```
node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html
```

Save `report.json` in `<dir>`. **What `report.json` must show before any budget claim is
made:** `census.groups` + `census.heaviest` (the honest per-group breakdown — the 323k/233k/
198k split does not sum to 617k and must be replaced by the census); total tris (target
~150k); skinned count (target: wrestlers + ref only); shader programs (target <60);
draws/frame; stick-control time (Wave 5 baseline: 8.66 s); attacks-landing (Wave 5
baseline: 4 tapped attacks hurt); page errors (Wave 5 baseline: 0). **Live phone
look-check (textured, at 2K look, on the phone screen):** ropes, LED apron, mat, crowd
distance, tron. A phone render that looks grey, flat, or faceted fails the gate even if
the tris are under budget. **Do not merge on a local census alone** — the deploy tree only
ships literally-named / listed folders, and the last two regressions were deploy-only (404s).
**Blocked in this workspace:** needs a VM checkout + Playwright/Chromium + hosted build.
No Wave 5 `report.json` exists in the repo — do not claim any tris saving as measured
until a fresh census exists.

### 3.3 Deploy rule — OPEN GAP (flagged, not fixed)

`WHOLE_DIRS` at head `eb352e4` is still just `["assets/moves/clips", "assets/mocap"]` —
neither the 2K26 kit dir nor any rings dir is listed, despite HANDOFF/CLAUDE.md claiming
"all six dirs" were added. The wiring patch (PR #389, open) adds the rings dir; the 2K kit
gap is flagged, not fixed. **Every new asset path goes in BOTH lists in the same PR.**
Variants loaded but never placed cost load time, not drawn tris: fabric apron ×4, classic
posts ×4, `apron01_sd2024`, chairs (never placed by the ring brick) — lazy-load or exclude
them on phone; do not "fix" them by decimating.

### 3.4 Phone/PWA blockers (exact reason + next step)

| Item | Status | Next step |
|---|---|---|
| Fresh `phone_play` census | blocked — VM-only | §3.2 command on the VM. |
| Per-mesh dump of the reference ring set (Step 0, ring-kit plan) | blocked — not done | Rope `_rope_low` split, barricade heavy meshes unnamed, `apron01_sd2024` tri count unmeasured in the reference set. Blocks the rope/barricade decimation from being claimed. Run on the VM against the reference GLBs. |
| Deploy-list gap (§3.3) | blocked — open | 2K kit dir into BOTH lists in the same PR as its wiring. |
| Rope-skinned question | owner-gated | If "skinned = wrestlers + ref" is strict, the 12 skinned ropes must become segmented rigid meshes driven by the live chain transforms. Owner call before building the segmented-rope version. |
| No LOD system, no impostor code, no KTX2 | blocked — none exists | All three must be built / wired; none exists today. Do not claim any of them as done. (`lod_chain.py` is generative-pipeline only, not wired in.) |
| CI / Pages frozen | blocked — owner-gated | CI down for billing; Pages frozen at run #213 (Oct 14); `dist/` empty since Oct 8. Merging to main does NOT currently update the Pages PWA. Testable surface is the hosted VM build. Owner-gated fix: make the repo public (free runners) or set up a self-hosted runner. Not re-verified 2026-11-22. |

---

## §4 — Expanded scope: EVERYTHING below 2K quality (owner correction, 2026-11-22)

The 2K quality bar (§4 of the quality doc, stated once): (1) real geometry from a real
game file / real community model, not hand-built from parameters (hand-built = stand-in,
labelled as such, never presented as a real asset); (2) real textures, embedded — colour +
normal (+ emissive where the 2K file has one), at 2K resolutions — a file with 0 embedded
images is below the bar and **must not be rendered/shown** until textured from a real
source (grey = not finished); (3) 2K scale, 1:1 metres (mat top 1.067 m, posts ±2.943 m,
ropes 0.46 / 0.91 / 1.37 m, barricade ±6.2 / +8.6 / −8.5 m); (4) correct placement —
centred on the ring origin, mat top at the right height, ropes/posts/turnbuckles at the 2K
positions, steps tall-end toward the ring centre; (5) phone/PWA-ready without dropping
below the bar — look stays 2K, cost cut by decimation of invisible/over-tessellated
geometry, texture compression, instancing and LOD — never by deleting textures, normal
maps, or visible detail.

Source order for every item below: **2K26 first, other games second, build only what is
genuinely not in the files.** "Build" items are named explicitly; everything else has a
named extraction source.

### 4.1 Combat — BELOW 2K (the headline gap under the owner correction)

| Item | 2K bar | Current state | Source / next step |
|---|---|---|---|
| Moves live in a match | Full 2K26 move library driving the engine | **1 clip live:** chop 4662 ('Reach – Chop', 138f, 73 tracks) via `BANNON_K26.play` / `K26_AUTO` (PR #353). Stance is frame 0 of that chop. | **2K26 first:** full 4,779-clip decode run (A8) — idle/walk/run loops + strike/slam library first, then grapples, slams, reversals; one move, one proof, one PR. 169 decoded / 932 verified moves so far; 4,779 not yet decoded. |
| Paired moves | Attacker + receiver in sync (2K paired-move data) | Owed: paired moves via `J_Opponent` not wired. | **2K26 first:** decode paired-move records, wire `J_Opponent`. |
| Attack timing | Engine attack timing driven by clip impact frame | Not wired — timing is not driven by clip impact frame. | **2K26 first:** impact-frame data from the decoded clips → engine timing. |
| Dive moves | Real dive clips | Gap: dive-clip gap (poseDive procedural, Frog Splash data-only). | **2K26 first:** decode dive clips; **other games second** if 2K26 lacks a variant. |
| Submissions | Real submission clips | Gap: no `poseHold`/`poseSub`. | **2K26 first:** decode submission clips; **other games second.** |
| Live tag / multi-way play | 2K tag / Triple Threat / Fatal 4-Way live | Card types exist and simulate; **only singles play live** (engine `playMatch` is 1v1). | **Build-only** (engine work, no file to extract): extend `playMatch` past 1v1. Follow-up, not a blocker for shows that sim. MyTAG → local co-op tag (offline equivalent). |
| Escape system | One 2K-style escape mechanic | **Owner-gated:** pick exactly one (button-mash vs timed-press vs reversal meter). No build until the call. | Owner decision (§8). |
| Ragdoll / falls | Euphoria/Endorphin-type falls and ragdolls | Owner direction: 2K26 animation as base layer, Bannon active ragdoll on top, Rapier as physics world. | **Build-only on top of extracted clips:** twin-body Rapier active ragdoll on web; UE5 Physical Animation + Physics Control + Game Animation Sample 5.8 Ragdoll Pawn (free on Fab) on UE. **Owner-gated:** ragdoll dial A (current blend, safest on phone) vs B (Neckbreaker direction, physics on every grapple/slam/strike). |
| Combat feel overall | 2K26 engine behaviour | Engine to work more like the WWE 2K26 engine but with all Bannon engine stuff built in (owner direction, verbatim intent). | Extract first (clips, match-type rule values via `MatchCreatorTables.jsfb`, A1), then engine work on top. |

### 4.2 Animations — BELOW 2K (only the chop is live)

- **Counts:** 97 clips landed (26 motions, 71.1 MB), 169 decoded, 932 verified moves,
  4,829 clips in 26 banks, 4,779 not yet decoded. Owner wants ALL 2K26 animations working,
  and all animations from all games working — 2K19, 2K26, Wrestling Empire, VPW2, KoC2 and
  others — 100% in, wired, merged to main, on the deployable testable build, working
  perfectly on ALL rigs/models universally.
- **2K26 first:** A8 decode run (above); A2 merge #352 (150 baked STUDIO clips, `.jgz`
  9.20 MB; JSON 59.95 MB — data half only, engine half is PR #130 M5 seam, open, stacked
  on #117); animation seam #148 → #130 → #147 in dependency order.
- **Other games second:** VPW2 NPY conversion (PR #128); Tekken receiver pairing (383
  clips, all PARTIAL — no Tekken move is FULL until it has a receiver); WE Animator-clip
  pipeline (new); KoC2 MVS crack (last — longest pole). Study design/systems only for
  unreleased games (Casual Pro Wrestling is $14.99 on Steam, not free; Neckbreaker /
  Ultra Violence may never release — study them so heavily Bannon feels like they shipped).
  Do-not-copy: UPW animations (reported as extracted from other companies' titles) — use
  Bannon's own 2K26 bank + VPW2 + No Mercy/VPW2 recomps.
- **Build-only:** nothing in the animation pipeline is built from scratch while
  undecoded clips exist; the pipeline is decode → wire → prove (one move, one proof, one PR).

### 4.3 Rings — BELOW 2K except the 2K26 four-sided kit

| Item | 2K bar | Current state | Source / next step |
|---|---|---|---|
| 2K26 ring kit (4-sided) | §1a: colour+normal+emissive, skinned, 1.067 m mat | **AT BAR** (121,076 tris placed, measured). Problems are phone-cost only (§3). | No quality fix. Phone-cost fix only (§3.1). |
| Six-sided ring (LUCHA canon, owner-confirmed) | Real TNA/ChucketCharls64 geometry + real TNA textures + 2K scale + skinned ropes | 864-tri flat-colour stand-ins (AAA/IMPACT/BANNON), 0 textures, 0 joints, ~0.9 m too wide (6.369 m vs 18 ft / 5.486 m corner-to-corner), off-centre +0.09 m, TNA rope heights not 2K (0.508/0.965/1.422 vs 0.46/0.91/1.37). | **2K26/other-games first:** real TNA ring via PHM decode (VM/Ghidra on `TNAPOV.ELF` — geometry locked, 160 TIM textures already decoded as real PNGs; fallback PCSX2 + Ninja Ripper frame capture) or ChucketCharls64 mod (**owner call, $5/mo Patreon — do not bypass, do not buy unasked**). Interim: texture from TNA TIM PNGs, add 26-joint rope spans, centre, rescale to 5.486 m / mat 1.067 m. Label stand-in until replaced. |
| Eight-sided cage (OCTAGON) | Real MMA octagon + real textures + 9.144 m / fence 1.753 m | 660-tri flat-colour stand-in, fence 2.40 m, off-centre +0.23 m. | **Other games second:** real Sketchfab MMA Octagon (wesamtufail, CC-BY, 3.7k tris — needs a free Sketchfab login, browser task, parent to arrange), rescale fence 2.40→1.753 m, re-skin to OCTAGON canon, centre. **Owner-gated:** cage fence 2.40 m (GLB) vs 1.753 m spec. |
| Eight-sided roped ring | 2K-quality ropes/apron/mat textures + skinned ropes + 9.144 m | 1,140-tri flat-colour stand-in, 0 textures, 0 joints, 10.034 m wide. | **Build-only — no real source anywhere found.** Bannon-original, labelled. Texture from real 2K26 textures, add 26-joint rope spans, centre, rescale to 9.144 m. |
| Face Club ring (Def Jam) | Real parameters + real textures | 864-tri flat-colour rebuild, 0 textures. Authentic scale kept (side 4.041 m, corner-to-corner 8.083 m, mat 1.05 m, ropes 1.36/0.88/0.40 m) — do not rescale real geometry; gameplay adaptation DJV_SCALE ×1.20, labelled. | **Other games second:** texture from the Face Club / TNA texture sets. Correction: Face Club is materially bigger than TNA dimensions (side 4.041 m vs 2.743 m) — the "agrees with TNA" claim was wrong. |
| Bannon's own ring | 2K kit quality, 2K scale, textured pieces | 11,610 tris, 60 meshes, 0 textures, bbox 7.1×6.7×5.1 m, centred with y −3.35…+3.35 m — wrong frame, does not drop into 2K placement. | **Build-only fix:** re-frame to the 2K origin (mat top 1.067 m, centred), texture from the real 2K26 kit textures, split into §1d pieces — or retire in favour of the 2K26 kit as the canonical four-sided ring and keep the Bannon ring as a canon reskin of that kit. |
| Ring types overall | Four/six/eight-sided, UFC-style octagon, any other ring types/sides that exist as mods | PR #389 (open, awaiting Mars review + GLB push) wires N-sided rings: brick `BANNON_RING_NSIDED.html`, Size/Shape/Variant picker, `18ft-hex` + `octagon-rope` rows, N-gon `BuildRing` in UE, both deploy lists add `assets/reference/modhunt/glb/rings`. 7 GLBs (~1.2 MB) NOT in the PR (binaries cannot go through text push) — VM git-push follow-up (§6.3). | Owner-confirmed: LUCHA six-sided is canon. Only LUCHA is owner-confirmed — the 17-brand artifact's LUCHA + RISING + SHINOBI six-sided / IRONDOJO eight-sided lineup is a builder's choice, not book-grounded, and its 'owner-confirmed canon' footer overstates it. **Owner-gated:** the other one or two six-sided brands; roped-octagon brand (RISING vs IRONDOJO). |
| Hex scale | True 18 ft hex containing the 7×5 m gameplay rect | **Owner-gated — blocking decision.** True 18 ft hex does not contain the rect (rect corner 4.30 m vs hex apothem 2.376 m). Options recomputed 2026-11-22: A) scale ×1.75 (31.5 ft) — short by 0.123 m, inside the 0.42 m rope-catch inset, works in practice; B) scale ×1.20 — does NOT work on the TNA hex (short by 1.436 m); only works on the Face Club ring (short by 0.081 m); C) shrink the gameplay rect to 5.486×4.752 m (−25.5% area). Recommendation: ship two variants (true-scale authentic + ×1.75 playable). The brick defaults to true 18 ft and does not choose. | Owner decision (§8). |

### 4.4 Arenas — BELOW 2K (grey shells must not be shown)

| Item | 2K bar | Current state | Source / next step |
|---|---|---|---|
| 2K19 arena shells (RAW/SD/WM bowl/NXT) | Real geometry + real 2K19 textures + baked static + merged materials | Real geometry, **0 textures**, 148–216 materials, 11–31 skins each, ceiling light 116,237 tris. Render grey. **Do not show again until textured.** | **Other games second (2K19):** re-attach the real 2K19 PAC textures (or 2K26 equivalents where the surface is the same). No lane has done it yet. Then bake skins, merge materials, decimate ceiling (§3.1). |
| 2K26 arena profiles (37) | Real `.arenaprofile` arenas live in the game | 37 decoded (community mod packs), brick on merged PR #188, **0 live** (not appended). | **2K26 first:** A3 append, then prove on the hosted build. |
| Face Club arena | Real geometry + mapped GS textures | Real geometry (7,719 tris), 1 vertex-colour material, 0 images, unmapped. Real textures exist as `@22BE.png` (512×512, Def Jam SOUTH hex mat logo) and `@23F7.png` (768×768, tiled floor with hex ring shadow) but are **not yet mapped** (recomp maps by GS slot, not filename; `djarena_to_glb.py` drops the batch material field). **Do not show the Face Club renders again until this mapping is done.** | **Other games second:** read batch material slots from `faceclub_batches.pkl`, match to GS addresses 0x22BE / 0x23F7, split into one material per GS texture, embed the PNGs, re-render and verify by eye (SOUTH logo on the mat, tiled floor with hex shadow). Re-skin the Def Jam SOUTH logo to Bannon canon before it ships as a Bannon arena, or keep it labelled as the Def Jam original. VM / go-ahead lane. |
| Titantron / stage / ramp | 2K26 tron 19.544×5.954 m, colour+normal+emissive 1024² | 2K26 tron GLB AT BAR (364 tris, 7 images). Stage/ramp from 2K19 entrances are untextured (see 2K19 shells). | Tron: no fix. Stage/ramp: texture from the 2K19/2K26 entrance textures before showing. Per-arena 2K26 trons (NXT/SD/WM/ERAS) need the remaining arena GLBs extracted from the CAKs (§5.3). |
| Announce table | 2K26 `.mcd` props (0006 table + 0007 cover, separate meshes) + 1024×256 canvas, 240×75×76 cm slot default | Bannon UE slot default only; `.mcd` meshes not extracted to GLB yet. | **2K26 first:** §6.1 exact VM step (Aurora → `mcd2glb` → `measure_glb.py` → PropConfig decode → cover DDS headers). |
| Crowd | 2K-style: articulated near fans, impostors far, instanced, 32 draw calls | Procedural fans on real 2K19 bowl profiles; FIX 3 unverified; no impostor code exists. | §3.1 crowd plan. **Build-only:** impostor/billboard code. |
| Actual arenas rendered | Textured renders from real game files | 24 PNGs (1280×720) from verified GLBs (RAW_2K boot arena, SmackDown, WrestleMania bowl, NXT stage, 2K26 ring kit as placed by BANNON_RING_2K, procedural six-sided ring, Bannon's own ring GLB) + all 37 2K26 arena profiles as data only. AAA/IMPACT six-sided rings are video-only, no file found. | **Do not re-show the grey ones** (2K19 shells, Face Club, stand-in rings) until §4.3–4.4 fixes land. |

### 4.5 Textures — BELOW 2K wherever a surface is flat-colour or missing

- **2K26 kit (at bar, §1a):** every visible part carries colour + normal maps; emissive where
  the part glows (LED barricade / LED apron / LED posts / titantron carry emissive texture +
  `emissiveFactor` — a flat-colour LED panel is not 2K quality); skinning on anything that
  moves (apron 66 joints, rope 26, mat 19, turnbuckle 3, cover 2, LED posts 5) — any
  decimation must carry JOINTS_0/WEIGHTS_0 through (meshopt simplify, `lockBorder: true`,
  fingerprint verify). Texture resolutions are part of the spec: mat 2048², apron 2048×512,
  barricade straight panel 2048², titantron 1024², rope 512×256, turnbuckle/cover 512²,
  LED bulb 256². A re-made texture below these resolutions is below the bar unless the
  phone budget forces it and the look-check passes (§3).
- **2K19 shells:** 0 embedded images — texture source is the real 2K19 PAC textures (§4.4).
- **Stand-in rings:** 0 textures — texture from real sources only: TNA TIM PNGs (160 real
  PNGs in hand) for the six-sided mat/apron/turnbuckles; 2K26 rope/apron/mat textures for
  the eight-sided ring; 2K26 LED/barricade textures for the cage panels. **No hand-painted
  textures.**
- **Weapons (13 GLBs converted, prior lane — see §5):** `.dds` → WebP textures not done;
  no DDS decoder was exercised — prove it on `tac_color.dds` (699,192 B) first.
- **Face Club:** §4.4 GS-slot mapping. **Barricade per-panel image canvas (2K side):**
  unknown — `CANVAS_SIZES` has no barricade entry; Bannon-defined 1024×768 stands until a
  2K canvas surfaces (same CAK/PAC extraction as the announce-table step, or the 2K23
  community size list updated for 2K26).

### 4.6 Characters — BELOW 2K (audit open, texturing open)

- **2K26 first:** 936-charId audit (PR #358, open) — `assets/data/wwe2k26-charid-names.json`
  has 255 charIds, 225 named. Texturing 80 stock character GLBs (open PR, 2026-11-22).
  2K26 extraction tooling (open PR, 2026-11-22). Character profiles via
  `Roster/CharProfileTable.jsfb` (A1 — check bf02 listing at pull time).
- **Other games second:** TNA Impact! PS2 teardown → Bannon PR #382 (36 pieces, 99 MB;
  staging in `~/workspace/bannon-tna-impact-ps2/staging/teardown/`, 18 batched commits via
  `teardown/tna-impact/push-batches.sh` — VM-only; do NOT delete the Western Heart source
  until #382 is merged AND verified). Elias/Enzo/Finn ports on disk (75/71/74 MB).
- **Build-only:** nothing — no character is hand-modelled while extracted models exist.
  Expanded MySUPERSTAR builder with face-scan importing is a 2K26 Island feature; Bannon
  equivalent is not defined — owner decision if it is wanted at all (§8, MyTAG/Ranked/
  Ringside Pass online-vs-local covers the same live-service question).
- **Phone:** decimate match bodies first (`decimate_rigs.cjs --target 18000`); never the
  whole 80-attire library in one PR.

### 4.7 UI — BELOW 2K (style/parity only, no 2K data live in the UI)

- **Show creator:** §1.1 (React 6 sections vs brick 9 sections, unmerged).
- **Show graphics:** match-up screen, transition, replay, overlay designs are a theme
  select in v1, not per-screen pickers. **Build-only** (no 2K file gives per-screen pickers
  as data — the 2K26 `CreateShow/` screens are the reference to check against, §1.1).
- **HUD / entrance order:** style/parity only from merged #96/#102/#106. Entrance data:
  `EntranceListData.jsfb` (375 KB), `SuperStarTronSetup.jsfb` (19 KB),
  `VictoryListData.jsfb` (30 KB) — all A1 Tier 0. Entrance motion names need Sdb (§1.6).
- **Menus / weapons / cages / MITB:** bricks exist in workdir
  (`bannon-wiring-weapons-cages-mitb/`: `BANNON_WEAPONS_2K26.html`, `BANNON_CAGES.html`,
  `BANNON_MITB.html`) — review against the 13 new weapon GLBs + cage CAK plan; the
  append itself is VM-only (A3 pattern).
- **Modes hub:** `BANNON_2K26_MODES.html` (13.3 KB) merged (#174) but not appended (A3).
- **Live-service UI that cannot be replicated offline:** Store/DLC purchases, locker codes,
  Community Creations upload/download, online play — Bannon offline equivalents by design
  (§1.4 rows 26–27). No WWE branding ships in any UI (renames: Superstar → Wrestler,
  MySUPERSTAR → Your Wrestler, General Manager → Promoter, Performance Center → The
  Training Ground).

### 4.8 Systems — BELOW 2K (0/28 at score 2)

See §1.4 for the full table. The systems gap is, in order: (a) merging/appending what
already exists (~40 open PRs across the program — "merging what already exists is worth
more than any new extraction"); (b) the Tier 0 bf02 decodes (~1.1 MB, already extracted);
(c) Sdb decryption; (d) disk relief + the 7 unknown CAKs; (e) the genuinely missing
systems (Wizard, Draft, Watch Show, GhostWriter) — **build-only, on the 2K26
table/structure, no 2K code copied**. Definition of 100% for this scope: every one of the
28 systems scores 2 (values decoded + wired + playable in the hosted build) for systems
that can be replicated offline; live-service-only systems score as "Bannon offline
equivalent shipped"; and every promotion has a show (`.showprofile` + arena + reskin plan)
that RUNs and SIMs on the hosted build. Re-score with the §1.4 table after each phase.

---

## §5 — Anything else in the records listed as not done / blocked

### 5.1 Done in a prior lane this day (verified in this lane where noted)

- **PR #389 — rings N-sided wiring, OPEN, awaiting Mars review + GLB push**
  (branch `muse/rings-nsided-wiring`, from `muse/web-upgrade` @ `3e65f2ab`, commit
  `0ca9b326ae7cd9f3ea7933467052ea26756affa8`). 13 text files; `py_compile` clean,
  `node --check` clean; one fix applied on landing (`octagon_roped.json` `matHeightCm`
  91.4 → 106.7). **Not in the PR:** the 7 GLBs (~1.2 MB) — VM git-push follow-up (§6.3).
  Still unverified: in-browser test, `tsc`, UE compile, live-match camera, `phone_play`.
- **13 weapon meshes converted to GLB** (`~/workspace/bannon-weapons-glb/glb/`, 20,543,216 B):
  0005 table 40,989 tris · 0046 safety cone 142,433 · 4112 kendo 3,728 · 4124 icepick 1,312 ·
  4128 crowbar 272 · 4125 clown shoe 4,126 · 4328 RR chair 13,922 · 4412 large door 146,073 ·
  6333 guitar 70,703 · 9299 casket 46,054 · 9426 thumbtack 109 · 9431 pouch 596 ·
  7962 microphone 412. Converted with the repo's own `tools/mcd2glb/mcd2glb.py` + `mcd.py`.
  Real defect found and fixed: the casket `.mcd` carries two models both named `Casket_b`;
  the stock tool's last-wins dedup silently dropped the main mesh (first GLB was 1,030 tris
  vs 46,054 in the file); local converter copy keeps duplicates as `Casket_b_dup2`.
  **Upstream gap to file:** same-file duplicate mesh names must not last-win
  (`tools/mcd2glb/mcd2glb.py`, `seen` dict). Local fix lived in `/tmp/rings-verify/` and
  will NOT persist — re-derive from `bannon-weapons-glb/INVENTORY.md` if needed.
  Not done: `.dds` → WebP textures, `.hkt` → Rapier colliders, decimation for phone (0046
  cone 142k and 4412 door 146k are each ~23% of the 617k live-build tri budget), mapping
  onto the 10 `BANNON_WEAPONS` entries, VM git-push + append + `phone_play`. Variants not
  converted: 0005 with-Legos, light-tube table/door, 4328 blue/brown chairs, 4112 v2 darker,
  6333 light-tube crutch — same pipeline, same command.
- **Actual-arenas artifact handoff prepared** (`bannon-rings-6-8/artifact-handoff-actual-arenas.md`):
  7 GLBs (1,221,368 B), 14 renders (1280×720), viewer path + scenes. Builder instructions:
  replace/extend the artifact's existing `id="sixsided"` section (old procedural render —
  do not leave both claiming to be the six-sided ring); label AAA/IMPACT as mod replicas,
  not canon; flag the cage fence 2.40 m vs 1.753 m mismatch; Face Club textures unmapped.
- **Mods on disk:** ~3.0 GB in `~/workspace/bannon-mods/`; all 9 previously-failed packs now
  real archives (arenas-free-pack 533 MB, eras 533 MB, WM42 214 MB, altbelts 43.6 MB,
  audiencelab 41.6 MB, golden-modders 132 MB, hell-in-a-cell 74.7 MB, colosseum 262.6 MB,
  TLC 126.6 MB, plus Elias/Enzo/Finn ports). Only `og-elimination-chamber-fixed.zip` is
  still a 1,652 B HTML warning page, dead — do NOT re-attempt it. ERAS 2K26 resume
  (~1.06 GB left) is the only outstanding download. Verify each file with `file` +
  `unzip -l` before counting it as pulled.
- **Steps default:** CONFIRMED by owner (two staircases, 3 treads each, stage side, one per
  corner — left entry corner from the ramp, right far corner near the announce table) and
  re-based onto the PR #369 PropsSet measurement (§1.8/A2). Steps are an ARENA part
  (`ring.steelSteps`), not a ring-kit GLB; freely moveable in the creator. Other placements
  saved as starter options. Which PropsSet corner is 'stage side' is still unresolved
  (-Z vs -X stage-axis conflict).
- **Creator freedom (owner decision):** arena/show creator must let you move and place
  ANYTHING freely, scale the ring bigger/smaller, customize everything — way MORE freedom
  than WWE 2K26's arena/show creator, but get EVERYTHING from it 100%.
- **Bannon fans:** owner approved all 5 fan-optimization steps; implementation plan saved
  to `~/workspace/bannon-fans-implementation-plan.md`. Real 2K26 crowd geometry cannot be
  executed literally today (2K26 CAKs need 8–25 GB each to extract, VM disk-blocked; 2K19
  PACs have only crowdseats textures, no crowd people).
- **UE never compiled:** the UE data model (`FBannonArenaSpec`) fields every 2K category
  plus Bannon-only ones, but UE 5.8 is not installed — no UE show/arena work can be proven
  until a UE 5.8 build machine exists. UE5 5.8 not downloaded here (needs Epic account; this
  VM is below Epic's Linux minimum, 7.7 GB RAM vs 32 GB required) — Phase 0 build machine
  is the blocker.

### 5.2 Blocked / not done (exact reason + next step)

| Item | Reason blocked | Next step |
|---|---|---|
| GitHub write access from this VM | `git clone https://github.com/mhvnsnt/Bannon.git` fails here ("could not read Username", private repo, `gh` not logged in — re-verified this lane). Write-capable GitHub MCP tools exist but need approval per call; a browser task to create a fine-grained PAT ("Muse Bannon VM") is in flight and waiting on the owner's GitHub login (secure card in chat). | Parent: run the branch → PR via the MCP write path (§7) or the VM PAT once the owner signs in. **No branch/PR was pushed from this lane** — §7 is prepared text, not a pushed PR. |
| Batch A1 Tier 0 decodes | VM-only: inputs on the Oracle VM (`/data/2k/extracted/2k26-subsets/bakedfile02/`); walker lib at the VM clip-link workdir; `~/workspace/bannon-2k26-boltin/pull-tiers/decoded/` and `~/workspace/bannon-2k26-clip-link/` do not exist here. | §6.1 exact commands. Check VM disk first. |
| Batch A3 append + `phone_play` | VM-only: needs a checkout + hosted build + Playwright/Chromium. | §3.2 / §6.2 exact commands. |
| CAK extraction (7 unknown CAKs + 15th Steam CAK) | VM disk was at 100% (3.6 MB free) 2026-11-20; each unknown CAK needs 13–22 GB free, one at a time; `unarc` not on `PATH` at present. 7 CAKs (bf51/56/57/60/61/80/100 — 95.94 GB stored, 87.6% of all CAK stored bytes) not even catalogued; 15th Steam CAK ~12 GB, number/contents not public. | §5.3 below. Community CAK readers only (Aurora CAK Foundry, BakeIT.Core) — no hand-rolled CAK parsing. Do not seek cracked/pirated game copies. |
| Sdb decryption | Encrypted, 0 decoded (§1.6). | Check sibling SDB lane first. |
| Steam login (prowrestlingmods.io) | Browser task waiting on owner's Steam login (secure card in chat). Only for future mod pulls — all 9 packs have landed. | Owner signs in, or find the 6 remaining packs from another public source (owner: "don't let anything be a blocker, go find them somewhere else"). Verify every landing file with `file` + `unzip -l`. |
| Sketchfab downloads | Need a free Sketchfab login, browser task (parent lane): MMA Octagon (wesamtufail, CC-BY, 3.7k tris), WWE Raw Ring (FoxnomBoy, CC-BY, 15.5k tris). | Parent to arrange the browser task. |
| DUST Weapons Pack | Needs logged-in browser fetch (Patreon, free attachment). Only the Unreal Table / Dominik's Hammer / Flash Grenade matter (table/ladder are stock; hammer/grenade have no stock equivalent). | Parent to arrange. |
| Mega batch (Chair Variants, Lightsaber, JCW, Tribute) | Needs a Mega client set up on the VM. | Set up Mega client on the VM, pull the free packs, convert `.mcd` → GLB with the §5.1 pipeline. |
| TNA PHM vertex decode | Needs Ghidra + `TNAPOV.ELF` (PS2 MIPS) on the VM. | §6.4. Fallback: PCSX2 + Ninja Ripper frame capture on a GPU host. |
| Face Club texture mapping | Needs a VM / go-ahead lane; a tool result in the REAL_SOURCES lane failed an execution-risk check and that lane did no processing. Owner's plain-words go-ahead for this task covers this lane's work; the mapping step itself is VM-only. | §4.4 exact mapping (GS slots from `faceclub_batches.pkl`). |
| Announce-table .mcd measurement | Files inside bakedfile01 on the owner's 2K26 install. | §6.1. |
| Six-sided / eight-sided ring surface sizes | No hex/octagon GLB measured; hex scales are procedural (×1.20 DJV / ×1.75 TNA). | Generalise `assets/reference/modhunt/glb/rings/build_sixsided_ring.py` to emit an 8-sided ring, measure its AABBs with `measure_glb.py`, then re-run the branding-measurements §1 for hex/octagon aprons, mats and LED aprons (6 or 8 faces, not 4). |
| Apron canvas ceiling in 2K26 | 1.07 patch reduced the image scale limiter; the 2K23 list (1024×256) may be stale. | Verify against a live 2K26 install: Create-an-Arena → Ring → apron image, attempt a 2048×512 upload and see if it is accepted at full res. |
| Execution-risk checks on cloned SDK content | Several SDK lanes stopped clone/extract/build work when a check fired on cloned-repo content. A fresh plain-words go-ahead from the owner is needed each time a new batch is processed — do not treat an earlier approval as covering a new batch. | This task carries the owner's plain-words go-ahead for this lane; a new batch needs a fresh one. |

### 5.3 Disk relief + the 7 unknown CAKs (exact plan)

Extract → TOC-read (`tools/2k26-coverage/catcak.js`) → delete the CAK → next. The
kinshasa lane proved the path (2026-11-20: `unarc` pulled `bakedfile03.cak`, 2.04 GB, out
of `fg-01` in 17 minutes, then TOC-read it). `unarc` is not on `PATH` at present — locate
or reinstall before the run. Community identification first (PortIT `CakeSource.cs`):
bf51/bf80 high-res textures, bf61/bf100 smaller textures (bf100 updates bf61); bf56/57/60
fully unknown. CAK extraction lane order — cages first: Rev Chamber `.cak` → HIAC 2009
`.cak` → TLC 2009 `.cak` → WM42/20/30 → Colosseum → ERAS resume (`curl -C -`, ~1.06 GB
left). YOBJ→GLB, per-mesh tri dump, decimate, re-skin to Bannon canon. Do not commit raw
`.cak`s. All percentages in the records are v1.06 (14 CAKs / 90 `.pck` / 128.35 GiB);
post-v1.06 SteamDB depot 3717071 manifest (25 Aug 2026) shows 15 CAKs / 113.90 GiB,
95 `.pck` / 27.16 GiB, 142.03 GiB total.

### 5.4 SDKs / recomps in hand (for the "other games second" source order)

N64Recomp (MIT), PS2Recomp (GPL-3.0), N64ModernRuntime (GPL-3.0), RT64 (MIT), No Mercy
recomp v0.3.2, VPW2Recomp v0.3.2 (GPL-3.0), VPWStudio (MIT, 71 MB), vpw2-decomp (42 MB,
**no licence — reference only, do not copy**), HCTP recomp v0.3.7 (GPL-3.0), Def Jam
Vendetta recomp v0.7.3 (GPL-3.0, 51 MB zip), Tekken 3 recomp v0.1.4 (PolyForm-NC), Tekken
Dark Resurrection (MIT), Tekken 6 recomp v0.9.4 (**no licence at all**), 2K14 recomp
v1.0.1 (BSD-3), 2K16 recomp (**no top-level licence**), ReXGlue SDK (BSD-3, fork
`HollywoodAkeem/rexglue-sdk-yukes` @ `987593c`, via 2K14 BUILDING.md), Godot 4.7.2 (MIT,
verified complete 77,860,424 B), Rapier 0.14.0 (Apache-2.0, pinned — do NOT bump) +
Jolt 5.7.0 + UE Chaos. **No public WWE 2K26 decomp/recomp exists** — the 2K26 route is
CAK extraction (Aurora CAK Foundry v1.7.5, free, licence unverified, tool only).
PSXRecomp: GitHub NOASSERTION, repo's own LICENSE states PolyForm Noncommercial 1.0.0 —
build-machine tool use, non-commercial only, do not vendor as if licensed.
Closed/closed-source/unbuyable (owner direction): get ALL of it 100% wired up anyway
possible — find the closest thing to it that's out there. Euphoria → UE5 Physical
Animation + Physics Control + Game Animation Sample 5.8 Ragdoll Pawn (free on Fab) on UE,
twin-body Rapier active ragdoll on web; Endorphin → Cascadeur (free $0 tier first);
Morpheme/Havok Behavior → UE5 AnimGraph/Pose Search; Havok Physics ($50k/title) → Rapier
0.14.0 pinned + Jolt 5.7.0 + UE Chaos, do not buy Havok; PuppetMaster → steal the Baker
concept, build on Rapier, do not buy the Unity-only asset. **$0 spent where a free version
exists. No purchase, no payment.** (Owner-gated spends are in §8, not spent here.)

---

## §6 — Prepared-for-VM work (exact commands — nothing here can run these)

### 6.1 Batch A1 — Tier 0 bf02 decodes

Base: `/data/2k/extracted/2k26-subsets/bakedfile02/`. Walker:
`tools/2k26-pull-tiers/jsfb-walk.js` (PR #197 walker, on main at `eb352e4`, SHA d5c50122)
+ `summarize.js` + `analyze-tier0.js`. Branch `muse/tier0-bf02-decodes` → PR vs
`muse/web-upgrade`, CHECKPOINT.md first, Mars review where required. Check VM disk first.
Per file: `node tools/2k26-pull-tiers/jsfb-walk.js <file.jsfb> <out.json>`, land as compact
JSONs next to the `assets/data/godwithin/island/` pattern (408 Island `.jsfb` → 637 KB
compact tables). If a file is not in bf02 after all, record its actual CAK and move it to
Batch A1B — do not invent its location. Verification per file: decode proof → registry
proof → brick proof (`test_show_logic.cjs` 48 checks green) → live-match proof →
`phone_play`.

| File (VM `.../bakedfile02/`) | Size | Unlocks |
|---|---|---|
| `Universe/DataTables/UniverseData.jsfb` | 238,456 B | Universe data values |
| `Entrances/EntranceListData.jsfb` | 375,016 B | Entrance assignments |
| `Entrances/SuperStarTronSetup.jsfb` | 19,092 B | Titantron setup per superstar |
| `Entrances/VictoryListData.jsfb` | 30,736 B | Victory assignments |
| `MatchCreator/MatchCreatorTables.jsfb` | 73,280 B | Per-type rule VALUES |
| `Stable/TeamsTable.jsfb` | 14,608 B | Stables / tag teams |
| `Roster/CharProfileTable.jsfb` | check bf02 listing at pull time | Character profiles |
| `GMMode/stars.jsfb` + `GMMode/DCGs/` | 59 KB + | MyGM stars / DCG phrases |

### 6.2 Batch A3 — the append + census

On the VM, from a checkout: run `tools/bricks-2k26/append_bricks.py` +
`append_bricks_modes.py` + `append_bricks_creation.py` in order (idempotent, skip bricks
whose marker is present). Deploy-tree check in BOTH lists in the same PR. Then the §3.2
`phone_play` command, save `report.json`, re-score §1.4 with the new census attached.

### 6.3 GLB pushes (binaries — text push cannot carry them)

- **PR #389 (7 ring GLBs, ~1.2 MB):** on the VM, from a `mhvnsnt/Bannon` checkout on
  `muse/rings-nsided-wiring`:
  `cp ~/workspace/bannon-rings-6-8/glb/{sixsided_aaa,sixsided_impact,sixsided_bannon,eightsided_ring,eightsided_cage,faceclub_ring,faceclub_arena}.glb assets/reference/modhunt/glb/rings/ && git add assets/reference/modhunt/glb/rings/*.glb && git commit -m "rings: six/eight-sided + Face Club GLBs" && git push origin muse/rings-nsided-wiring`
  (~1.2 MB, no LFS needed). Then verify on origin and mark PR #389 ready. Do not merge
  past the GLB push without noting it — the brick 404s on deploy until the files land.
- **13 weapon GLBs (20.5 MB):** new branch from `muse/web-upgrade` (do NOT stack on the
  rings branch — different review), same `cp` + `git add/commit/push` pattern into
  `assets/reference/weapons/` (or the path `BANNON_WEAPONS` expects). Decimate 0046/4412
  first (see §5.1).
- **TNA Impact! 36 pieces → Bannon PR #382:** on the VM, copy
  `~/workspace/bannon-tna-impact-ps2/staging/teardown/` in, run
  `teardown/tna-impact/push-batches.sh` (18 batched commits), verify all 36 pieces +
  reassembled hash vs MANIFEST, mark PR #382 ready. Do NOT delete the Western Heart source
  until #382 is merged AND verified.

### 6.4 Announce-table .mcd measurement (VM, exact)

(a) On the VM against the owner's 2K26 install, extract bakedfile01 with Aurora CAK
Foundry and pull `Props/0006_Announcer_Table/0006_Announcer_Table.mcd` +
`Props/0007_Announcer_Table_Cover/0007_Announcer_Table_Cover.mcd` (+ the 4407–4409 '22 set).
(b) Convert with the repo's own tool `tools/mcd2glb/mcd.py` (verified .mcd v4 parser; the
MDL! header carries a 6-float bbox, so the size is readable even before full conversion).
(c) Measure with `tools/scale/measure_glb.py` — same method as `2K26-SCALE.md` (GLB units
are metres). (d) Decode `0006_PropConfig.jsfb` / `0007_PropConfig.jsfb` with
`tools/2k26-pull-tiers/jsfb-walk.js` (may carry scale/placement). (e) Read the cover DDS
headers (`ji_top_color.dds`, bytes 12–16 = height/width) for the true cover-texture px —
do NOT derive px from file size. (f) Per-arena placement/count:
`assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` on `muse/web-upgrade`
(1,066,622 B, SHA `d7ddd2ca…`, head `94bc8a30`) holds all 88 PropsSets — grep it on a
checkout for Prop 6/7 placements per arena. Until (b)–(c) run: quote 240×75×76 cm as
"Bannon UE slot default", never as "2K26 mesh measured".

### 6.5 TNA PHM decode + CAK lane (VM)

Install Ghidra, load `extracted/iso/TNAPOV.ELF`, find the PHM loader (chunk-magic compare
+ `0x80000000` fixups), recover the vertex record layout, decode
`phm/ORLANDO1_ORLANDO.phm` → `glb/tna_sixsided_ring.glb` (mat top 1.067 m, 18 ft,
3 ropes at 20/38/56 in as cylinders — ropes are procedural capsules in-game). Fallback:
PCSX2 + Ninja Ripper frame capture on a GPU host. CAK lane order: §5.3.

---

## §7 — Branch / PR plan + CHECKPOINT (prepared — NOT pushed from this lane)

**Why prepared, not pushed:** `gh` is not logged in on this VM and `git clone` of the
private repo fails here (§5.2). The parent agent runs this via the GitHub MCP write path
or the VM PAT once the owner signs in. Branch base: `muse/web-upgrade` (main head =
web-upgrade head; last re-checked head `eb352e4`, PR #357 merged 2026-11-22 16:45 UTC —
re-check the head before branching, PR #389 was cut from `3e65f2ab` after PR #385 merged
2026-11-22 21:10 UTC, so the head has moved since `eb352e4`).

**Proposed PR for this lane (text only — no binaries in it):**
- Branch: `muse/wired-shows-branding-phone` (from current `muse/web-upgrade` head).
- Files: `docs/WIRED_SHOWS_BRANDING_PHONE.md` (this record, adapted to repo path) +
  `CHECKPOINT.md` update (entry below). Add-only, zero-conflict, no force.
- The branding PNGs (resized 26 + re-made 8 + superseded 8) live in
  `~/workspace/bannon-branding/`; they go to the repo only when a VM git-push carries
  them (same pattern as §6.3) — they are NOT in this text PR.
- PR target: `muse/web-upgrade`. Mars review where required.

**CHECKPOINT.md entry to add in that PR (verbatim):**

> ## Current checkpoint — 2026-11-22: Wired shows / branding / phone lane
> - **What:** `docs/WIRED_SHOWS_BRANDING_PHONE.md` — shows/Universe/Island per-system
>   status (28 systems: 12 at 1, 0 at 2, 16 at 0), Sdb blocked (0 decoded, encrypted),
>   branding 97/340 with 26 resized + 8/71 re-makes at exact target px (batches 1–2,
>   PIL-verified, no 429), phone/PWA budget + prepared `phone_play` census command.
>   Owner correction applied: EVERYTHING below 2K quality is in scope (combat,
>   animations, rings, arenas, textures, characters, UI, systems) — 2K26 first, other
>   games second, build only what's genuinely not in the files.
> - **Next step (do this first): Batch A1 — Tier 0 bf02 decodes, on the VM** (§6.1).
>   After A1: A2 (#369 → #352 → #356), then A3 (the append — first batch that moves
>   live % off 0%), then A4 (show-creator merge + 7 weekly shows).
> - **Blocked in this lane (not skipped, recorded):** no GitHub write from this VM
>   (`gh` not logged in; PAT task waiting on owner's login); A1/A3/CAK work VM-only;
>   Sdb encrypted; CI/Pages frozen (owner-gated: repo public vs self-hosted runner);
>   63 branding re-makes + 243 new images remain (batches of 4, 429 hard-stop rule).
> - **Standing rules:** branch → PR → merge always, never push to main directly, no
>   force pushes, add-only zero-conflict PRs. Any asset loaded BY NAME at runtime must
>   be added to BOTH `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` and
>   `scripts/bundle_apk_assets.cjs`, or it 404s on phone.

---

## §8 — Owner decisions still open (do not guess these)

1. Weekly show names for the 10 brands without one (AWE, BANNON, LUCHA, RISING, MAPLE,
   SANDLOT, OCTAGON, LEGACY, NETFED, PROVING).
2. Six-sided house ring: LUCHA is owner-confirmed; the other one or two six-sided brands
   are still the owner's pick (SHINOBI via the Face Club ring is the leading candidate).
   RISING/IRONDOJO artifact discrepancy (builder's choice, not canon).
3. Hex scale: ×1.75 playable vs true 18 ft authentic vs shrink the gameplay rect (§4.3).
4. Face Club → SHINOBI or keep as its own variant?
5. WM1–12 / WM20 / WM30 split: AWE vs HOLLYWOOD for historic WrestleManias (proposal:
   WM42 = Hollywood, historic WM = AWE).
6. Elimination Chamber 2026: OCTAGON variant or BUC big-event variant?
7. JCW Lunacy → NETFED? GM Construct → PROVING GROUND? Nuketown → SANDLOT? (proposals).
8. The 6 canon companies: names + palettes pending.
9. Faction-specific shows/rings: no repo source gives factions separate shows.
10. Repo public vs self-hosted runner (CI/Pages frozen).
11. Sdb crack vs already-decrypted copy — check the sibling lane first.
12. MyTAG / Ranked Play / Ringside Pass: local equivalents are the plan; real online
    multiplayer is a separate project with a server, not a pull-in lane.
13. Showcase content: Punked structure is the pull; Bannon's showcase needs its own canon
    subject — owner picks it.
14. Active-ragdoll dial A (current blend, safest on phone) vs B (Neckbreaker direction,
    physics on every grapple/slam/strike).
15. Escape system — pick exactly one (button-mash vs timed-press vs reversal meter).
16. The abandoned game's name (still empty).
17. Cascadeur spend ($96/yr Indie, Phase 13, owner's word first); CPW purchase
    ($14.99 Steam, only if the owner wants one in hand); ChucketCharls64 six-sided mod
    ($5/mo Patreon + Discord — do not bypass, do not buy unasked).
18. MyGM-lite timing; the Island's three faction names (not found in any source checked).
19. Rope-skinned question (12 skinned ropes vs segmented rigid meshes, §3.4).
20. Cage fence 2.40 m (GLB) vs 1.753 m spec; one vs two staircases (GLBs bake one centred
    set; square default is two); octagon mat 106.7 cm everywhere (recommended — matches
    the 2K kit; PR #389 already moves the catalog row, `octagon.json` itself still says 91.4).
21. LUCHA rebrand + roped-octagon brand (RISING vs IRONDOJO — only LUCHA six-sided is
    owner-confirmed).

---

## §9 — Files produced / changed in this lane

- [bannon-wired-shows-branding-phone.md](sandbox://workspace/bannon-wired-shows-branding-phone.md) (this file)
- Branding re-make batch 2 (4 images at exact target px, PIL-verified) + 4 old files retired
  to `<brand>/superseded-wrong-aspect/`:
  `bannon-branding/netfed/media-generation-03-mat-centre-0-62f03e72-e19f-4e8c-bd47-a64c82532d66.png`
  (1024×1024), `bannon-branding/sandlot/media-generation-03-mat-centre-0-83fb0078-c190-446f-ab8c-c6d637a5ed53.png`
  (1024×1024), `bannon-branding/shinobi/media-generation-03-mat-centre-0-91e7489e-eb64-491e-83df-990e187021ab.png`
  (1024×1024), `bannon-branding/buc/media-generation-02-wordmark-lockup-0-1708d74d-4ac2-4805-9d5b-0ecb43f86574.png`
  (2048×512)
- `bannon-branding/INDEX.md` — batch 2 note appended (re-makes now 8/71; 63 remain + 243 new)
- Verified (not changed): `bannon-branding/resized/` — all 26 keepers at exact target px;
  batch 1 re-makes still at target px (STICKUP 05 1024×256, RISING 01 512×512, BUC 03 and
  MAPLE 03 1024×1024). Total PNGs in `bannon-branding/`: 131 (97 originals + 26 resized +
  8 re-makes; superseded files are moves of originals, not new files — the count includes
  the 8 superseded files still on disk under `superseded-wrong-aspect/`).
