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
- **Atlas**: 46 territories, each with an owner, fans, like/dislike.

`BannonPromotionManager` wraps the native header: it generates the season
(TV weekly, PPV every 4th date, tournament every 12th), books matches with the
main-event gate, scores cards, pays payroll, and tracks rivalries, storylines,
missions, titles and the HOF. Lyra Experiences drive it (see
`docs/LYRA_EXPERIENCES_MDICKIE.md`).

**Verification:** native header + tests — **ctest 13/13 pass** in a scratch
build (11 pre-existing + 2 new). UE side — STRUCTURALLY_VERIFIED (stub
syntax-checked; no UE toolchain in the sandbox).

## 2. CPU AI: Fire Pro's logic tables

| MDickie source (reference) | Bannon home (work) |
|---|---|
| Fire Pro decompile filename list (`AIOpt_*`, `Cpu_Fight.cs`, `Dialog_CpuLogic.cs`, …) — FETCH-VERIFIED 2026-11-19, `fp-list.txt`, 995 files listed | `native/include/bannon_cpu_logic.h` + `native/tests/test_cpu_logic.cpp` + `unreal/Source/BannonCore/Public|Private/BannonCpuLogic.{h,cpp}` + `BannonAIBrain` link |
| Public CPU Logic documentation — SEARCH-VERIFIED 2026-11-19: saintcross "Bible of CPU Logic" (Steam guide 2838953982); "Fire Pro Wrestling World: AI & Moveset Guide" (Steam guide 973746385); SCFL "GUIDE: CPU Logic in Fire Pro Wrestling Wold" (scflfirepro.com, read in full) | same |

A CPU wrestler decides from **per-situation percentage tables**, split by how
hurt the **opponent** is: Small / Medium / Large damage, Critical. The 18
situations: Standing, Far, Front Grapple, Back Grapple, Irish Whip, Down, Down
Near Center, Down Near Corner, Opponent Dazed, Dazed Near Center, Dazed Near
Corner, Lean On Corner, Face Lock, Back Mount, Guard Position, Back Reversal,
Opponent Out Of Ring, Performance. Each row's weights are shares of 100; the
pick is a weighted roll.

Around the tables, the psychology that makes it feel like a real match:

- **King's Road pacing**: small moves build to big moves to a finish. A big
  move too early is countered more often (extra reversal risk) and doesn't
  fit the tier.
- **Move sizes**: SML (short downtime), MED, BIG (opponent left standing
  dazed), SML+MED (longest downtime).
- **Finisher decay**: a finisher or special loses damage each time it is
  repeated in a match (0.85× per use).
- **Priority chains**: a move can sequence into a follow-up with a % chance
  (big move → pin; knee → top rope → pin; taunt chains).
- **Personality traits** (0–100, public baselines): Ukemi (decline a reversal
  to bank spirit for a comeback), Showmanship (when to use the big dives),
  Discretion (risk vs breathing), Flexibility (play by the match rules),
  Cooperation (tag teamwork), Outside Return (how fast to beat the count),
  Touchwork (tag-out frequency), Weapons, Second Interference.

`UBannonCpuLogic` holds the tables as editable UE data and calls the native
header for the tier/gate/chain/personality math; the weighted pick and chain
lookup run in the wrapper because Bannon move ids are FNames and the native
header uses ints — same algorithm, adapted id type, not a second system.
`UBannonAIBrain` gains a `CpuLogic` link and `DecideNextAction`, which
delegates to the tables; its older Cowardice/Aggression behaviour is unchanged.

> **Honest label:** this pass is built from the public documentation + the
> decompile's filename list, **not** from the Fire Pro decompile files
> themselves. The full decompile re-pull was blocked mid-run by a GitHub API
> rate limit (HTTP 429) — see §6. The decompile cross-check is queued: when
> the files land, re-verify the situation list, tier thresholds and trait
> defaults against `Cpu_Fight.cs`, `Dialog_CpuLogic.cs`, `AIParam.cs` and the
> `AIOpt_*` files, and record the result here.

**Verification:** native header + tests — **ctest 13/13 pass** (shared run
with §1). UE side — STRUCTURALLY_VERIFIED (stub syntax-checked).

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
- `FMoveCraftPart`: a part id, part type, montage, duration.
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
  `AssignCraftedMove`.

Categories (the public move-category list): Front Grapple (S/M/L),
Back Grapple (S/M/L), Running, Corner, Top Rope, Ground, Submission,
Strike, Throw, Aerial, Tag, Special, Finisher.

**Verification:** STRUCTURALLY_VERIFIED (stub syntax-checked). No live
crafting UI yet — the data layer is the deliverable; the editor UI is a
follow-up.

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
