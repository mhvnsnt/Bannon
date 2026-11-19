# MDickie / Wrestling Empire → Bannon UE Map

**Date:** 2026-11-19 · **Lane:** B (owner-assigned; Grok Bot declined this item in
`HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`) · **Branch:** `muse/owner-mdickie`
· **Target:** UE5.8 + Lyra, mobile-first. The Three.js web build
(`BANNON_v150.html`) is legacy; this doc maps the MDickie world to the UE side.

**Verification labels used here** (repo evidence labels): FETCH-VERIFIED = bytes
fetched this run; SEARCH-VERIFIED = page text seen, no artifact bytes;
STRUCTURALLY_VERIFIED = reviewed + stub-syntax-checked, not compiled in UE;
GATED = needs the Steam downloads (Oracle VM + Mars's Steam login).

---

## 1. The world half: promotions, seasons, storylines

| MDickie source (reference) | Bannon home (work) |
|---|---|
| Wrestling Empire decompile, `Progress.cs` / `Card.cs` / `Roster.cs` / `Characters.cs` / `Atlas.cs` / `Scene_*` screens — FETCH-VERIFIED 2026-11-19, 43 files, `mhvnsnt/game-reverse-engineering` `teardown/wrestling-empire/decompiled/Assembly-CSharp/` | `native/include/bannon_mdickie_world.h` + `native/tests/test_mdickie_world.cpp` + `unreal/Source/BannonEngine/Public|Private/BannonPromotionManager.{h,cpp}` |

The world is a **48-week season** of weekly dates. Shows are typed: TV Taping,
Pay-Per-View, Tournament, Inter-Promotional Contest, Charity Event, Memorial
(named after the most recently lost wrestler); a date can also be Injured or a
Court Case. Cards are 6 segments (TV) or 10 (PPV). Each segment has a rating,
and the show rating is the **slot-weighted sum** — slot 1 (main event) carries
0.20 on a 10-card, 0.30 on a 6-card; the weights sum to 1.0. The main event is
gated: slot 1 needs a champion, or popularity at/above the fed rating, or
popularity at/above the champion's, or clause 8; school trainees never book
slots 1–3.

Measured curves, re-implemented in Bannon's own code (no decompiled code
copied; source file + member cited in every comment):

- **Attendance** = (rating − 40)⁴ × 0.05, rounded to the nearest 100; fed 10
  doubles it; rating ≤ 40 draws nothing.
- **Payroll**: worked = 0 → base salary; worked > 0 → salary × worked;
  worked < 0 → half salary; payable only when worked ≠ 0, clause 4
  (appearance pay), or injured + clause 5 (injury pay).
- **Rivalry "risking a match"**: booking a grudge match is a 1-in-N roll;
  inter-promotional doubles the denominator.
- **Hall of Fame score**: weeks + win% + titles + stats + wealth/100; the
  lowest of the 10 HOF slots is the bar to beat.
- **Missions**: wrestler missions 1–14 (stat targets, win rate, win a title,
  get out of debt / amass $X, sign with a major promotion, buy a Pro License,
  put someone over, gain/lose weight to X lbs); booker missions 20–39 (fed
  ratings, average stats, talent, average age, money, roster grow/shrink,
  sign/release a named wrestler, 50% face/heel ratio, employ N women, seize
  territory).
- **Atlas**: 46 territories, each with an owner, fans, like/dislike — BUILT
  (Lane W3, 2026-11-19): `native/include/bannon_atlas.h` (territory model,
  fan formula, like/dislike rolls, full 46×46 directed adjacency with the
  source's three asymmetric pairs, territory share, seize rules) +
  `native/tests/test_atlas.cpp` + the promotion manager's Atlas state
  (`Territories`, `InitializeAtlas`, `GetTerritoryOwner`, `SeizeTerritory`,
  `TerritoryShare`, mission 38/39 completion). Seize rules come from the
  Manual v1.8.0 (see `docs/WE_MODDING_SAVE_FORMAT.md` §6) — CORRECTED by
  lane W3b (2026-11-19) from the v1.77 decompile
  (`IMNHOCBFGHJ.LEHPBNDOJAP`, the post-show results processor): the fans
  array IS the record — a show whose attendance beats the territory's fans
  sets fans = attendance and seizes the territory when it belonged to
  another fed. There is no separate record array in the source, and no
  adjacency test in the seize check itself (adjacency governs where a fed
  can book a show, not the seize test). The war path (win an
  inter-promotional war, seize regardless of attendance, border still
  required) is unchanged. See §9 and `docs/WE_MATCH_ENGINE.md`.

`BannonPromotionManager` wraps the native header: it generates the season
(TV weekly, PPV every 4th date, tournament every 12th), books matches with the
main-event gate, scores cards, pays payroll, and tracks rivalries, storylines,
missions, titles and the HOF. Lyra Experiences drive it (see
`docs/LYRA_EXPERIENCES_MDICKIE.md`). `BookMatch` is real now (Lane W3):
`BookMatchOnCard` places a match on a card segment and enforces the gates —
slot 1 needs `canMainEvent` on at least one wrestler, slots 1–3 refuse school
trainees (`canOpenCard`) — and the old 3-arg `BookMatch` is a wrapper that
books the next free date's first free slot. The GameMode owns the season
(`ABannonGameMode::BeginPlay` spawns the manager, builds the Atlas, generates
the schedule; `AdvanceSeasonWeek` steps the calendar, cools idle rivalries,
expires missions, and runs the seize check for the week's show).

**Verification:** native header + tests — **ctest 21/21 pass** (Lane W3b run,
2026-11-19: 20 pre-existing + `we_match`). UE side —
STRUCTURALLY_VERIFIED (not compiled in UE; no toolchain in the sandbox).

## 2. CPU AI: Fire Pro's logic tables

| MDickie source (reference) | Bannon home (work) |
|---|---|
| Fire Pro decompile filename list (`AIOpt_*`, `Cpu_Fight.cs`, `Dialog_CpuLogic.cs`, …) — FETCH-VERIFIED 2026-11-19, `fp-list.txt`, 995 files listed | `native/include/bannon_cpu_logic.h` + `native/tests/test_cpu_logic.cpp` + `unreal/Source/BannonCore/Public|Private/BannonCpuLogic.{h,cpp}` + `BannonAIBrain` link |
| Public CPU Logic documentation — SEARCH-VERIFIED 2026-11-19: saintcross "Bible of CPU Logic" (Steam guide 2838953982); "Fire Pro Wrestling World: AI & Moveset Guide" (Steam guide 973746385); SCFL "GUIDE: CPU Logic in Fire Pro Wrestling Wold" (scflfirepro.com, read in full) | same |

A CPU wrestler decides from **per-situation percentage tables**, split by how
hurt the **opponent** is. There are TWO tier systems, and which one a
situation uses is data from the runtime (`PlayerController_AI.cs`), not a
guess: **LMH** (Low ≥75% HP, Middle ≥36%, High <36%) for most situations, and
**LHF** (Low ≥60%, High ≥18%, **Fatal** <18%) for Down, Down Near Corner, Stun
and Stun Near Corner — the thresholds come from the game's stamina table data
(`StaminaTable_22572.csv`, parsed by `COMLevelDataManager`), and the old
0.66/0.33 thresholds were wrong. The 18 situations: Standing, Far, Front
Grapple, Back Grapple, Irish Whip, Down, Down Near Center, Down Near Corner,
Opponent Dazed, Dazed Near Center, Dazed Near Corner, Lean On Corner, Face
Lock, Back Mount, Guard Position, Back Reversal, Opponent Out Of Ring,
Performance. Each row's weights are shares of 100; the pick is Fire Pro's
`LotOption` lottery — roll an int 0–99, walk the cumulative weights, first
slot whose running total exceeds the roll wins, and a roll at or past the
total takes the LAST slot (so an all-zero row still returns its last slot).

Around the tables, the psychology that makes it feel like a real match:

- **King's Road pacing**: small moves build to big moves to a finish. A big
  move too early is countered more often (extra reversal risk) and doesn't
  fit the tier. **BANNON-ORIGINAL** — no decompile basis was found for the
  pacing gate, the 0.60 counter risk, or the 0.85 finisher decay; they are
  kept, labelled as Bannon's own, in the native header.
- **Move sizes**: SML (short downtime), MED, BIG (opponent left standing
  dazed), SML+MED (longest downtime).
- **Finisher decay**: a finisher or special loses damage each time it is
  repeated in a match (0.85× per use). BANNON-ORIGINAL (see above).
- **Priority chains**: a move can sequence into a follow-up with a % chance
  (big move → pin; knee → top rope → pin; taunt chains). Fire Pro's semantics
  (`CheckPriAct`): scan all 12 links in order; a link fires only when its
  trigger was the last move **and the last move hit**; each link has its own
  L/H chance; a failed roll continues to the next link instead of stopping
  the scan.
- **Personality traits** (0–100, decompile formulas): Ukemi is per damage
  tier — Low/Med/High (the editor's three breakFall values, "purposely
  taking a hit"); Showmanship; Discretion (breath thresholds: seek a
  breather below 8192 + discretion×163 BP, hold off below 32768 +
  discretion×163); Flexibility (rule-break chance, shoot-style adaptation,
  level = flexibility/33); Cooperation (tag cutoffs at cooperation/2%,
  tag cooperation above 33, double-teams above 20); Outside Return (the
  re-entry count is deterministic: (100 − value)/5 + 1, 21 = counted out);
  Touchwork (tag-out timing: base 89s + (100 − touchwork)×1.3 ± 37s, plus an
  HP+SP margin check); Weapons (grab roll only after being down 64+ frames);
  Second Interference (heels only, gated on value > 50).

**Default tables (Lane W3):** the engine used to ship with every row empty,
so `DecideMove()` returned None for everything. It now ships one authored
profile per archetype — Balanced, Powerhouse, Technician, Brawler, HighFlyer,
Luchador, Striker, Shooter — 34 rows each, every row summing to 100, generated
from `tools/cpu_logic/gen_cpu_logic_tables.py` (which validates every row
before it writes) into `native/include/bannon_cpu_logic_tables.h` + JSON
mirrors at `assets/data/cpu_logic/<archetype>.json`. The table SHAPE is
decompile-verified (17 situations, option lists from the `AIOpt_*` enums, tier
systems, lottery); the PERCENTAGES are BANNON-AUTHORED — the decompile
carries no default values (a new Fire Pro wrestler's AIParam is all zeros;
presets ship in save data). Per-wrestler profiles from the Steam Workshop
edit-sharing community are the follow-up. `UBannonCpuLogic::LoadArchetypeDefaults`
builds the UE rows from the native tables (merging options that resolve to
the same moveset slot); `UBannonAIBrain::InitCpuLogic` wires a brain in one
call; the AI controller (`ABannonFighterAIController`) derives the situation
each tick from fighter state and ring geometry and feeds the brain.

`UBannonCpuLogic` holds the tables as editable UE data and calls the native
header for the tier/gate/chain/personality math; the weighted pick and chain
lookup run in the wrapper because Bannon move ids are FNames and the native
header uses ints — same algorithm, adapted id type, not a second system.
`UBannonAIBrain` gains a `CpuLogic` link and `DecideNextAction`, which
delegates to the tables; its desperation behaviour now records real intent
flags (`bWantsToFlee` / `bWantsDesperationMove` / `bDesperationIsFoul`) that
the AI controller acts on, instead of the old comment-only branches.

> **Cross-check result (Lane W3, 2026-11-19 — the queued check is DONE):**
> the decompile was pulled via a blob:none clone of
> `mhvnsnt/game-reverse-engineering` (`teardown/firepro/decompiled/
> Assembly-CSharp/`, 1,669 files + `teardown/firepro/data/` CSVs). What it
> changed: (1) **tier thresholds corrected** — 0.75/0.36 LMH and 0.60/0.18
> LHF from the stamina table data, replacing the guessed 0.66/0.33, with a
> new Fatal tier; (2) **the lottery corrected** to the exact LotOption
> 0–99 semantics (roll ≥ total → last slot); (3) **priority chains rewritten**
> to Fire Pro's scan-all-links, needs-a-hit, per-link L/H-chance semantics;
> (4) **traits rewritten to the decompile's formulas** (ukemi triple,
> rule-break chance, breath thresholds, deterministic outside-return count,
> tag-out timing, weapon/second gates); (5) **two corrections to the record**:
> `Cpu_Fight.cs` is the Fire Promoter CPU-vs-CPU match SIMULATOR, not the
> in-ring AI (the in-ring runtime is `PlayerController_AI.cs`, 6,439 lines),
> and there are no "real percentage tables" in the decompile to pull —
> per-wrestler values live in saves/Workshop edits, so the defaults are
> Bannon-authored; (6) **no decompile basis found** for the pacing gate,
> counter risk, or finisher decay — kept as BANNON-ORIGINAL, labelled as
> such. The full finding list is in the native header comments
> (`bannon_cpu_logic.h`) and the lane report (`W3_MDICKIE.md`, lane workdir).

**Verification:** native header + tests — **ctest 20/20 pass** (Lane W3 run,
2026-11-19; `cpu_logic` + `cpu_logic_tables` cover the cross-check:
4,248 checks in the tables test alone, including a sweep proving
`cpuDecideMove` never returns None for a populated profile). UE side —
STRUCTURALLY_VERIFIED (not compiled in UE; no toolchain in the sandbox).

## 3. WazaCraft: move craft in the creation suite

| MDickie source (reference) | Bannon home (work) |
|---|---|
| Fire Pro Move Craft DLC (June 2020, PS4/Steam) — SEARCH-VERIFIED 2026-11-19, public docs + Workshop pages | `unreal/Source/BannonEngine/Public/BannonCreationSaveProfile.h` (new) + `BannonCreationManager.{h,cpp}` (extended) |
| Fire Pro decompile filename list: `Dialog_MoveList_Craft.cs`, `FormDataMan_Craft.cs` (Move Craft) — FETCH-VERIFIED (filenames only; no file has "Waza" in its name) | same |

WazaCraft is Fire Pro's Move Craft: tweak an existing move or build a new one
from scratch, from parts, with a damage budget. In Bannon it lands as creation
data, not as copied code:

- `FMoveCraftDamage`: Stamina / Spirit / Breath + body parts (Neck / Arm /
  Back / Leg) + `Total()`.
- `FMoveCraftPart`: a part id, part type, montage, duration — plus (Lane W3)
  Fire Pro's part states (`StartState` / `EndState`), the impact point
  (`bIsImpact`, `HitTimeSec`), the part's share of the move's damage
  (`DamageSharePct`), and the stock move its animation comes from
  (`SourceMoveID`).
- `FCraftedMove`: id, display name, base move id (empty = from scratch),
  category, attack/defense parameters, damage, parts, finisher/signature
  flags, edit-point cost, author, version.
- `FCreationSaveProfile`: the save profile the creation manager already
  referenced but which **did not exist anywhere in the tree** (the module
  could not compile) — now created, carrying the crafted moves, moveset,
  attire parts, CPU logic profile id, entrance and arena.
- `UBannonCreationManager`: `ValidateCraftedMove` (rejects: no id, no/unknown
  category, from-scratch with no parts, damage total over the 100-point
  budget, damage ≤ 0, finisher with no parts), `CraftMove` (stores; edit-point
  cost = damage total; re-craft bumps the version), `GetCraftedMove`,
  `AssignCraftedMove`, and (Lane W3) `InitValidMoveCategories`, which fills
  the category list from the move library's seven position groups.
- **Part catalog (Lane W3):** `UBannonWazaCraftPartCatalog` — 44 parts across
  Setup / Strike / Throw / Hold / Aerial / Transition / Impact, every
  `SourceMoveID` a real move from Bannon's own 175-move library, plus 3
  example crafted moves (a finisher, a signature, a top-rope move). Generated
  from `tools/wazacraft/gen_wazacraft_catalog.py` (validates every part
  before it writes) with a JSON mirror at
  `assets/data/wazacraft/parts_catalog.json`.
- **Playback (Lane W3):** `UBannonCraftedMovePlayer` plays a crafted move's
  parts in sequence through the owner's AnimInstance, firing
  `OnCraftedMoveImpact` at each part's hit time with its damage share and
  `OnCraftedMoveFinished` at the end. Parts ship without montages until the
  animation is authored — a part with no montage is a timed beat, so the
  move's rhythm and impact points work before any animation lands.
- **Screen flow (Lane W3):** `UBannonWazaCraftScreen` (a UUserWidget; UMG
  added to `BannonEngine.Build.cs`) — new move or example → add/reorder
  parts → set damage → validate → save → equip → preview on a fighter. The
  screen is the flow, not the layout: a Blueprint widget provides the buttons
  and lists and binds them to these functions.

Categories are the move library's seven PositionGroups (Standing, Ground,
TopRope, Running, Corner, Apron, Springboard) — the earlier draft list
(Front Grapple S/M/L, Back Grapple, …) named position groups no data backed,
and is superseded.

**Verification:** STRUCTURALLY_VERIFIED (not compiled in UE; no toolchain in
the sandbox). The catalog generator validates all 44 parts + 3 examples
(unique ids, real source moves, impact timing inside each part's duration,
example damage within the 100-point budget). No Blueprint layout yet — the
screen flow is the deliverable; the WBP widget is a follow-up.

## 4. Attire bases: the 9 (+1) MDickie base bodies

| MDickie source (reference) | Bannon home (work) |
|---|---|
| Web build `MDICKIE_MAP` + `mdickieBaseFor` + `MDICKIE_BASE_FILES` (`BANNON_v150.html` lines 16553–16594) + `docs/MDICKIE_BASES.md` + `docs/MDICKIE_ATTIRE_MAP.md` | `unreal/Source/BannonEngine/Public/BannonCreationPartAsset.h` (extended) + `unreal/Source/BannonEngine/Public|Private/BannonMDickieBases.{h,cpp}` + `assets/models/mdickie_bases/MDICKIE_BASES.json` |

The 10 bases: MONSTER, POWERHOUSE, TECHNICIAN, BRAWLER, CRUISER, LUCHADOR,
SUIT, FEMALE, FEMALE_ATHLETIC, REFEREE. (MDickie bases doc counts 9 wrestler
bodies; the web build adds REFEREE, and this layer carries it.)

- `UCreationPartAsset` gains `EMBannonBaseBody`, `BaseBody`,
  `bIsMDickieBase`, `SourceMeshPath`.
- `UBannonMDickieBaseLibrary` is the UE home of the web build's map: the same
  named overrides (VAIN_ABEL → MONSTER, JUDAS_MESSIAH → TECHNICIAN, …), the
  same archetype + gender fallback (`mdickieBaseFor`), the same fallback GLBs
  (`MDICKIE_BASE_FILES`). `LoadBaseMesh` loads the part asset's skeletal mesh
  or returns null so the caller falls back to procedural — it never crashes on
  a missing mesh.
- **The meshes themselves are GATED** (see §6): they come from the Wrestling
  Empire Steam files. Until then every base resolves to its fallback GLB or
  the procedural body. MONSTER has no fallback file — it is procedural-only
  until the Steam meshes land.

**Real-wrestler rule:** no real-wrestler names ship anywhere in this layer.
Attire slots map parody/archetype → Bannon canon per
`docs/MDICKIE_ATTIRE_MAP.md` (Kane-type → Vain Abel, Jericho-type → Judas
Messiah, Batista-type → El Toro de Oro, …). Anything unmapped stays unmapped
until Mars decides.

**Verification:** STRUCTURALLY_VERIFIED (stub syntax-checked).

## 5. Fixes found while wiring (pre-existing breaks)

Two breaks in the tree were fixed as part of this lane, because the new code
could not stand on them:

1. `BannonPromotionManager.cpp` read `F1->StrikeMass` on an
   `ABannonFighterCharacter*`, but StrikeMass lives on `ABannonFighter`
   (BannonCore) — the module could not compile. Fixed: match rating now comes
   from the promotion rating × a match-type multiplier (native
   `scoreShow`-style, same pattern `BannonGameMode` already uses).
2. `BannonCreationManager.h` included `BannonCreationSaveProfile.h`, which
   existed nowhere in the tree — the module could not compile. Fixed: the
   header is created (see §3).
3. `ABannonFighterCharacter` declared a constructor + `TriggerTaunt` with no
   definitions — the module could not link. Fixed: constructor builds the
   pose-authority component; `TriggerTaunt` routes through the taunt manager's
   `ExecuteTaunt`.

`BannonEngine.Build.cs` adds `"BannonRules"` to its public dependencies so the
promotion manager can include the native law headers (BannonRules exports the
native include path publicly; no include path is added here).

## 6. GATED — not stubbed, recorded here

### 6.1 Wrestling Empire Steam files (app 1620340)

The 9 (+1) base-body meshes, costume texture atlas, roster/save data and
animation clips come from the Steam install. Extraction checklist:
`docs/MDICKIE_STEAM_EXTRACTION.md`. Needs the Oracle VM + Mars's Steam login
(DepotDownloader run — see the Steam runbook, `docs/STEAM-DOWNLOAD-RUNBOOK.md`
on branch `wwe2k-wireup`, staged at
`~/workspace/wrestling-full-pull/steam-runbook/`). The Oracle VM exists now
(`bannon-oracle-vm`, 132.145.194.139, created 2026-11-19) — infra is no longer
the blocker; the download itself is.

### 6.2 Fire Pro Steam files (app 564230)

Sprites, portraits, audio, move + text data (Fire Pro is a 2D sprite game —
no 3D models). Same gate as §6.1. Created-wrestler data lives in the save
directory, not the install.

### 6.3 Fire Pro decompile re-pull (queued, not Steam)

The full C# decompile re-pull (95 files: `Cpu_Fight.cs`, `Dialog_CpuLogic.cs`,
`AIOpt_*`, `*_Craft.cs`, promoter/match-booking, edit/create code, all data
CSVs) was blocked mid-run by a GitHub API rate limit (HTTP 429) on
2026-11-19. The 429 is a hard stop for that provider in the run that hit it.
Re-pull in a later attempt from `mhvnsnt/game-reverse-engineering`,
`teardown/fire-pro-wrestling-world/decompiled/Assembly-CSharp/`, then
cross-check §2 against the real files and record the result here. The
requested file list is kept at `lane-mdickie/dl-list.txt` (lane workdir, not
in the repo); the full 995-file listing is `lane-mdickie/fp-list.txt`.

### 6.4 `tools/mdickie_scraper/unity_extract.py` restore (queued)

Per `docs/MDICKIE_QUEUE.md`, the real tool is at git rev
`fb032eb:tools/mdickie_scraper/unity_extract.py` + `--go` additions in a later
commit; the current main copy is a clobbered mock stub. The restore was
deferred by the same 429: `fb032eb` does not resolve in a sparse clone and the
GitHub file API rejects short SHAs. Recovery in a later attempt: fetch with a
full SHA — `e31c2f20ef044dbfa7b60ef96b4c9f1e71dda2dc`
("unity_extract: --roots mode", 2026-07-20) or the full SHA of `fb032eb` once
resolved via `get_commit`; the `--go` additions live in
`b9f200eadce887d9eb744c2c41d3c5addcdeb5fd`. Verify against the MDickie
catalogs, then push as `tools/mdickie_scraper/unity_extract.py`. **Do not
ship a stub.**

## 7. What this lane did not touch

- Grok Bot branches (animation-source-bridge, feat/struggle-botch-lifts,
  feat/ue58-phase1, fix/entrance-sequence, fix/zone-height-mismatch-walkout,
  game-emulator/bootstrap, stickup/hq-model-swap,
  docs/handoff-owner-requested-integration, upgrade/ue5.8,
  grok/handoff-runbook).
- Sibling lanes: No Mercy full extraction, PAC toolchain, finished full-pull
  staging (`~/workspace/wrestling-full-pull/`, read-only).
- The Steam runbook file itself (lives on sibling branch `wwe2k-wireup`) —
  the WE-specific checklist is a fold-in addendum,
  `docs/MDICKIE_STEAM_EXTRACTION.md`, not an edit to the runbook.
- No merge to main, no PR — the coordinator integrates branch
  `muse/owner-mdickie`.

## 8. Lane W3 completion (2026-11-19)

Phase-2 lane W3 finished the systems §1–§3 left hollow (audit gaps 1, 5–9 in
`AUDIT_MDICKIE.md`). Branches: `muse/w3-mdickie` (native + data, PR #119) and
`muse/w3-mdickie-ue` (UE wiring + docs, PR #120, stacked on it).

Built and verified:

- **Atlas** (§1): native territory model + UE promotion-manager wiring +
  mission 38/39 completion + both Manual seize paths (record + war).
- **CPU Logic cross-check** (§2): every threshold, trait and behaviour
  re-verified against the Fire Pro decompile; the corrections are in the code.
- **CPU Logic tables** (§2): 8 authored archetype profiles, 34 rows each;
  `DecideMove()` no longer returns None for a populated profile.
- **BookMatch** (§1): places matches on card segments, enforces the
  main-event gate and the trainee rule.
- **Orphan wiring**: GameMode owns the season; the AI controller feeds the
  brain every tick; the fighter resolves its base mesh at spawn; the creation
  screen reaches `CraftMove`.
- **WazaCraft** (§3): 44-part catalog, playback component, screen flow.
- **WE docs**: `docs/WE_MODDING_SAVE_FORMAT.md` (BepInEx/WECCL/save format,
  from the Manual + both modding guides, banked in
  game-reverse-engineering).

PRs: #119 (`muse/w3-mdickie` → main, native + data) and #120
(`muse/w3-mdickie-ue` → `muse/w3-mdickie`, UE wiring + docs, stacked).

Still missing (see the lane report for the full list): the first real UE
compile (no toolchain in the sandbox — Oracle VM candidate); per-wrestler CPU
Logic profiles from the Steam Workshop; the WazaCraft Blueprint layout;
montages for the catalog parts; the un-pulled WE match-engine files
(`DFOGOCNBECG.cs` / `NEGAFEHECNL.cs`) for the final seize-rule re-check —
DONE by lane W3b, see §9; territory fan decay + territory-count expenses
from the Manual.

## 9. Lane W3b completion (2026-11-19)

The unblocked follow-up to W3: the steam-alt lane sourced Wrestling Empire
v1.77, and W3b decompiled the two missing classes (`DFOGOCNBECG.cs`,
92,013 lines; `NEGAFEHECNL.cs`, 35,595 lines) plus their direct dependencies
on the Oracle VM (ilspycmd 8.2) and wired the match engine into the MDickie
systems W3 built. Branch: `muse/w3b-we-match-engine` (off
`muse/w3-mdickie-ue`); PR targets `muse/w3-mdickie-ue` (stacked).

What the two classes turned out to be (see `docs/WE_MATCH_ENGINE.md` for the
full teardown):

- `DFOGOCNBECG` is the **per-wrestler in-ring engine** — movement, AI,
  grapples, damage, pins, submissions, weapons, costumes. Not "the match
  engine" as a whole: the match rules/finish singleton is `FFCEGMEAIBP`,
  and the post-show results processor (which seizes territories) is
  `IMNHOCBFGHJ`.
- `NEGAFEHECNL` is the **promo/meeting/dialogue engine** — promos, court
  cases, territory invasions. Not a match engine at all.

Built and verified:

- **Seize-rule correction** (§1): the fans array IS the record (a show that
  beats the fans sets fans = attendance and seizes a foreign territory); no
  separate record array, no adjacency test in the seize check.
  `bannon_atlas.h` corrected, `test_atlas.cpp` rewritten to the real rule,
  the promotion manager's `AttendanceRecord` kept as a legacy mirror of
  `Fans`. Plus AI-fed weekly expansion (`atlasAiExpand`), the court-case
  follow-up hook, and the best-attendance seed.
- **Match engine** (`native/include/bannon_we_match.h`): match rules +
  description, finish codes + sim gates, the sim resolver (score / length /
  winner-loser pick / finish roll / falls), pin + count-out/10-count state
  machines, the DQ witness rule, the damage model (pain, pain points, KO,
  down time, finisher meter), reversal/break, pin attempts, strike AI +
  move ranges + derived FightStyle, post-match economy (popularity, stat
  drift, injuries), score/attendance, the title-change rule.
- **Promo engine** (`native/include/bannon_we_promo.h`): promo dispatch
  ranges, invasion risk (1446–1450) + outcomes, court cases (818 territory
  verdict can return the territory), promo booking, post-match meetings and
  angles.
- **Move data** (`assets/data/we/moves.json`): 387 WE move names (ids
  208–1366) + the 42-entry move-range table, extracted from the move
  database.
- **UE wiring**: `UBannonWeMatchRules` (new, BannonCore) wraps the native
  match + promo laws for Blueprints; `ABannonMatchManager` owns one per
  match; `UBannonAIBrain` answers pin / finisher / reversal decisions from
  the same laws; `ABannonPromotionManager` runs the corrected seize check,
  the invasion roll, AI expansion, best/worst attendance, and the
  court-case hook.
- **Tests**: `native/tests/test_we_match.cpp` (133 checks) + the rewritten
  Atlas seize tests; **ctest 21/21 pass**.

Still missing (see the lane report for the full list): the first real UE
compile; per-wrestler CPU Logic profiles; the WazaCraft Blueprint layout;
territory fan decay + territory-count expenses; the live combat executor
for the AI seam (the pin/count machines are rules the live loop consults,
not the loop itself); banking the two decompiled .cs files into
game-reverse-engineering; WE v1.77 is one major version behind Steam 1.8.0,
so 1.8.x changes are not covered.
