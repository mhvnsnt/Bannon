# Engine + Merge State — Bannon gap audit (re-measure)

**Date:** 2026-11-21 ~17:10–18:15 EST (snapshot — the merge coordinator is still working; numbers will move)
**Lane:** engine + merge-state (read-only; no repo writes, no PRs, no merges)
**Baseline:** `~/workspace/bannon-coverage-audit/COVERAGE_AUDIT.md` (2026-11-20 ~21:10–23:30 EST)
**Method:** same as the Nov 20 audit — "wired" = actually working in the playable web
engine `BANNON_v150.html` on branch `muse/web-upgrade`. Open-PR content counts as 0%.
Code-presence scores, NOT live-play-verified (see "What I could and couldn't verify").

## Headline

| Metric | Nov 20 baseline | Now (Nov 21 ~18:15 EST) | Delta |
|---|---|---|---|
| Overall % wired (mean of 45 per-game scores) | ~8% (381/45 = 8.5%) | **~11% (476/45 = 10.6%)** | **+3 pts** |
| Strict: source-game files literally loaded by the engine | 522 (audit-reported) | **729** | **+207 (+40%)** |
| Strict floor vs ~195k files in hand | ~0.3% | ~0.37% | +0.1 pts |
| Engine `BANNON_v150.html` size | 4,319,578 B @ `2bf2c80e` | **5,522,150 B @ `87b5a42a`** | +1,202,572 B (+27.8%) |
| Distinct `BANNON_*` brick definitions in engine | 173 | **229** | +56, 0 dropped |
| Distinct `BANNON_*` tokens / total occurrences | 214 / 1,887 | **285 / 2,566** | +71 / +679 |
| Blobs on `muse/web-upgrade` | 11,991 | **27,727** | +15,736 (+131%) |
| Open PRs (all bases) | ~40 wired-relevant (113 total at Nov 21 start) | **38** | merge gap shrunk but not closed |
| Merged PRs (total) | 103 (before baseline cutoff) | **229** | **+126 since baseline** |

The merge wave moved the needle, but the story is composition, not just volume:
the engine went from **zero 2K26 data live** to **real 2K26 models, strings, parts,
Island content, shows, and entrances live** — while 2K26 *moves* (0 playable clips),
2K26 *arena geometry* (0), and the 2K26 *ring* (0) are still entirely in open PRs.

## Repo state (verified live via GitHub API)

- **`muse/web-upgrade` head:** `87b5a42a2cb443c8799f6153bff832413f7beb70`
  — "Merge pull request #222 … Wave 3a: Hunt A remainder — 7 mods, 14 GLBs wired as
  main attires", 2026-11-21T22:05:21Z (17:05 EST). Still the head at ~18:15 EST.
- **`main` head:** `a27baf730d32aa13b48df114813553b59b06b286`, 2026-11-21T15:55:00Z.
- **Branches have DIVERGED:** web-upgrade is 44 commits ahead of main, 268 behind.
  The 37 Nov 21 merges into `main` are **not** ancestors of web-upgrade (see § Flags).
- **PR totals:** 272 PRs total — **229 merged, 38 open, 5 closed-unmerged**
  (#42, #87, #89, #92 old + #263 procedural-Bannon proof body).
- **Merged since the Nov 20 baseline** (merged_at ≥ 2026-11-21T04:30:00Z, audit end):
  **126** — 89 vs `muse/web-upgrade`, 37 vs `main`.
  - Web-upgrade 89 = 26 direct coordinator merges (MERGE_LOG entries 1–26) + 63
    auto-marked merged when #220 (Claude-pickup integration) landed.
  - Main 37 = a Nov 21 morning bulk merge (#238, 15:25Z) auto-marking ~34
    dependents + a few direct merges (#245, #247, #249). **These do not raise the
    wired %** — main's engine is still the Oct 27 file and main is not the branch
    Mars plays.
- **Open PRs by base:** 22 vs `muse/web-upgrade`, 3 vs `main`, 3 vs
  `muse/wrestling-arcade`, 2 vs `wwe2k-wireup`, 2 vs `muse/w5-northstars-wiring`,
  2 vs `muse/k2-2k-move-study`, 1 each vs `muse/w3-mdickie`, `muse/w3-mdickie-ue`,
  `muse/m5-physics-seam`, `muse/claude-pickup-integration`.

### Biggest merged PRs since baseline (by files changed)

Vs `muse/web-upgrade` (these moved the wired %):

| PR | Files | Additions | What |
|---|---|---|---|
| #220 Integration (Claude pickup) | 12,067 | +4,654,790 | All 64 web-upgrade dependents merged at once — the wave itself |
| #193 Sweep: renders + 2K reference | 8,460 | +620,378 | Reference renders/evidence (mostly non-engine files) |
| #243 VM sweep: research 2026-11-21 | 1,763 | +369,872 | Research snapshots |
| #200 Sweep: upgrade leftovers | 844 | +129,371 | Coordinator notes, harnesses, evidence |
| #184 Sweep: verify-program records | 787 | +3,206,801 | Verify records + canon docs + 2K19 PAC toolchain |
| #242 VM sweep: evidence | 501 | +112,837 | Converter/feel-video/deploy harnesses |
| #261 Lane records: grok-declined | 433 | +85,382 | Records |
| #254 Lane records: exertion-e etc. | 330 | +166,517 | Records |
| #214 Bannon's own shows (BANNON_SHOWS) | 261 | +57,439 | 2K26 show creator → Bannon's 7 weekly shows |
| #217 2K26 universal rig + mechanics | 257 | +119,002 | 175-joint rig verified, 5 models retargeted |
| #188 2K26 arena + show creator | 228 | +52,742 | Creation suite wiring |
| #209 Real 2K19 arenas (BANNON_ARENA_2K) | 159 | +31,244 | 2K19 geometry as the default arena |
| #236 Mocap retarget fix + AKI clips | 144 | +6,321 | AKI clip JSON updates (+22 AKI clips) |

Vs `main` (do NOT move the wired % — stranded on main until web-upgrade takes them):

| PR | Files | What |
|---|---|---|
| #238 Phone playtest fixes + fold-in | 17,767 | Real-time match, phone-sized crowd — **on main only** |
| #245 Combat clip fit by data | 554 | Twist 23→1, crowd out of camera, harnesses |
| #137 M3: No Mercy moves | 510 | 499 converted clips + 1,626-move universe |
| #136 K3: Tekken/WMXIX/KoC2 IK study | 390 | 383 Tekken clips + gap records |
| #139 K1: AKI move study | 216 | Per-move IK/positioning/reaction |
| #142 K2: 2K19 per-move IK data | 176 | All 175 DataTable moves |

Note: file counts are dominated by sweeps/records/renders. The PRs that moved the
**engine** most are #220, #209, #214, #217, #188, #226, #227, #255, #257, #221,
#222, #246, #219 — not the biggest by file count.

## Engine state (blob-verified)

`BANNON_v150.html` on `muse/web-upgrade` @ `87b5a42a`: blob
`24b1e029ae60fa531b1834cee5561b80adef0a9d`, **5,522,150 B** (downloaded and
hash-verified against the GitHub-reported blob SHA). `.src.html` is 5,510,966 B
(blob `427a4ca3`). Baseline engine @ `2bf2c80e` re-fetched for diffing
(4,319,578 B — matches the audit exactly).

### Brick counts

- Distinct `BANNON_*` definitions (`window.BANNON_X =` / `BANNON_X:`): **229**
  (baseline 173) — **+56 new, 0 dropped**.
- Distinct `BANNON_*` tokens: **285** (baseline 214); total occurrences 2,566
  (baseline 1,887).
- New brick definitions since baseline (56): `BANNON_2K26_CHAMPIONSHIPS`,
  `BANNON_2K26_CREATION_EXT`, `BANNON_2K26_ENTRANCE`, `BANNON_2K26_MATCHTYPES`,
  `BANNON_2K26_MODES`, `BANNON_2K26_UI`, `BANNON_2K_CROWD`, `BANNON_ACTIVE_SHOW`,
  `BANNON_ARENA_2K`, `BANNON_CAW2K26_PARTS`, `BANNON_CLIPS2K26`,
  `BANNON_CREATE_ARENA_2K26`, `BANNON_CREATE_SHOW_2K26`, `BANNON_CROWD_2K`,
  `BANNON_CROWD_MODE`, `BANNON_DAEMON_DMG_MULT`, `BANNON_EXERT`, `BANNON_EXERT7`,
  `BANNON_GAMEFEEL`, `BANNON_GODWITHIN_ISLAND`, `BANNON_GODWITHIN_ROSTER_SELECT`,
  `BANNON_GODWITHIN_SAVES`, `BANNON_GODWITHIN_WE_DW`, `BANNON_IMAGES`,
  `BANNON_IMAGE_MANAGER`, `BANNON_ISLAND_CONTENT`, `BANNON_LOAD_GATE`,
  `BANNON_MENU_LAYOUTS`, `BANNON_PLAYABILITY`, `BANNON_ROAM_COMBAT`,
  `BANNON_ROPES_2K`, `BANNON_SCALE_2K`, `BANNON_SDB2K26`, `BANNON_SELECT_OPT`,
  `BANNON_SHOWS`, `BANNON_UI_THEMES`, `BANNON_VARIANT_MOVES` (+ kill-switch /
  BEGIN/END marker tokens).

### Key marker counts (occurrences, baseline → now)

| Marker | Baseline | Now | Meaning |
|---|---|---|---|
| `BANNON_GODWITHIN` | 24 | 93 | Island, saves, roster select, WE/DW folded in |
| `BANNON_UNIVERSE` / `BANNON_LIFE` | 115 / 48 | 156 / 62 | WE systems grew |
| `GODWITHIN_WE_DW` | 0 | 16 | **WE v1.8.0 deltas + Devil Within mode LIVE** |
| `BANNON_UI_THEMES` | 0 | 9 | **WE/menu themes LIVE** |
| `BANNON_MENU_LAYOUTS` | 0 | 8 | **Menu layouts LIVE** |
| `camType` | 0 | 17 | **Camera-type selector LIVE** |
| `nearestNPC` | 6 (fn only) | 9 (**exported**) | **Nov 20 live bug FIXED** — `return { start, stop, talk, challenge, isActive, nearestNPC }` (line 45397); TALK/BRAWL buttons now call it (lines 46446–46453) |
| `BANNON_SDB2K26` | 0 | 9 | **2K26 string tables LIVE** (lazy, kill-switched) |
| `BANNON_ISLAND` | 0 | 7 | **Orion Island content LIVE** |
| `BANNON_ARENA_2K` | 0 | 31 | **Real 2K19 arenas LIVE, default arena** |
| `BANNON_CREATE_ARENA_2K26` | 0 | 13 | 2K26 arena-creator data (inline; 37 profiles) |
| `BANNON_SHOWS` | 0 | 8 | Bannon's own shows from the 2K26 show creator |
| `BANNON_EXERT` | 0 | 23 | **Exertion model LIVE** (every grapple + dive) |
| `BANNON_GAMEFEEL` | 0 | 42 | Game-feel brick (new) |
| `BANNON_CROWD` | 0 | 25 | 2K crowd bricks (procedural 2K crowd; real C_00 factory still #266) |
| `BANNON_ROPES` / `BANNON_ROPES_RAPIER` | 29 / 13 | 53 / 20 | Ropes grew; `BANNON_ROPES_2K` ×7 new (#225) |
| `BANNON_RING_2K` | 0 | 0 | **Still absent — PR #260 open** |
| `BANNON_CAS` | 0 | 0 | **Still absent — PR #224 open** |
| `trap_shinobi` / `jayz` / `ronye` | 0 | 0 | **Not in the engine** (see § Flags) |
| `AnimIT` | 0 | 2 (comments) | **No playable 2K26 clips — PR #231 open** |

### Model library

- `src/data/model_sources.json`: **77 characters** (baseline: present, fewer —
  the merge log records 66 → 68 → 71 → 77 across #246/#221/#222).
- 180 distinct GLB strings in `model_sources.json`, **all 180 referenced by the
  engine**. The model brick is fully wired to the registry.
- Engine GLB references (cleaned): **269** (baseline 189), +80 new, **0 dropped**.
  267 exist in the tree; 2 are artifacts (`ring.glb` bare name, `src.legacy_default.glb`
  fragment — not real files).
- By class (existing refs): 181 Bannon-original/other, **62 2K26/mod GLBs
  (baseline 0)**, 15 MDickie direct, 6 props, 2 2K20 (Gangrel), 1 ring.

## Strict file count (baseline method, re-measured)

Method (same as Nov 20): source-game files the engine's loading code references
and can load on demand — direct references, constructed paths verified in code
(2K19 arena GLBs, texmap), and files reached through a manifest/data file the
engine fetches (venues.json → MDickie GLBs, texmap.json → textures,
clips_available.json is NOT counted wholesale — see note below). Comment-only
references do NOT count. Files in the repo but unreferenced do NOT count.

| Category | Nov 20 (audit) | Nov 21 (re-measured) | Notes |
|---|---|---|---|
| MDickie world GLBs (venues.json + direct) | 322 | **318** | 303 via venues.json + 15 direct refs; 4 in-repo MDickie GLBs are unloaded (audit's 322 was a repo count) |
| Tekken 7 clip JSONs | 96 | **96** | All 96 referenced via moveset_sources.json |
| Tekken 5 Devil Within clip JSONs | 54 | **54** | All 54 T5DW_PANTERA clips |
| AKI clip JSONs | 46 | **68** | +22 via #236 |
| No Mercy GLBs | 4 | **0** | Audit's 4 were deployed-build-only; **0 No Mercy GLBs exist on web-upgrade** at either snapshot (verified in both trees) |
| 2K26 / community-mod character GLBs | 0 | **62** | Waves 3a/3c/3g + #220; 120 more 2K26 GLBs sit in the repo unreferenced |
| WWE 2K20 GLBs | 0 | **2** | Gangrel ×2 |
| WWE 2K19 arena GLBs | 0 | **7** | 4 presets (RAW/SD/WM/NXT); 8th GLB (arledapron05) not in any preset |
| WWE 2K19 arena textures (+ texmap.json) | 0 | **103** | 102 PNGs referenced by texmap.json + texmap itself; new category — see note |
| 2K26 data JSONs actually fetched | 0 | **16** | SDB 3 (ENG, ENG_Orion, manifest) + CAW 2 (parts, catalog; **names file missing**) + CLIPS2K26 3 (linkage, nonmove, joint-hashes; **manifest missing**) + MyGM stars 1 + Island 7 (island.json + 6 island/*.json) |
| WE v1.8.0 / Devil Within data JSONs | 0 | **3** | devilwithin.json, we-v180.json, we-v180-moves.json |
| **TOTAL (audit-reported baseline 522)** | **522** | **729** | **+207 (+40%)** |
| Total without the new texture category | 522 | 626 | +104 (+20%) |
| Like-for-like corrected baseline (318 MDickie, 0 NM) | 514 | 729 | +215 (+42%) |

**Strict floor: 729 / ~195,000 files in hand ≈ 0.37%** (was ~0.3%).
Denominator is the Nov 20 figure — in-hand has grown since (raw-push batches,
161 modhunt files, etc.); the sourcing lanes own the fresh denominator, which
will push this % back down. The numerator is the precisely measured part.

### Method notes and corrections to the baseline

1. **The baseline's 196-clip figure was a narrow attribution count, not the full
   reachable set.** Re-running a full-union extraction (every clip filename
   referenced anywhere in the engine + all move JSONs it loads) gives **1,376
   clips at baseline** and **1,396 now** (of 1,446 clip files in the repo) —
   because the variant manifest (831 refs) and moveset sources (410 refs) already
   existed at baseline. The audit's 196 counted only clips attributed to a named
   source game through the equipped movesets (96 T7 + 54 DW + 46 AKI). I kept the
   audit's narrower rule for the headline 729 so the numbers stay comparable, and
   report the full-union figure (1,396) as the upper bound. The honest reading:
   the clip pool barely grew (+20); what grew is **models and data systems**.
2. **No Mercy GLBs (audit's 4):** neither the baseline tree nor the current tree
   contains any No Mercy GLB. The 4 were in the live *deployed* build only. The
   audit's strict count mixed a deployed-build fact into a branch measurement.
   On-branch No Mercy models are 0 at both snapshots.
3. **Comment-only references excluded.** Five 2K26 registry files are named only
   in HTML comments, never fetched: `wwe2k26-championship-registry.json`,
   `wwe2k26-creation-suite-extended.json`, `wwe2k26-entrance-registry.json`,
   `wwe2k26-match-types.json`, `wwe2k26-modes-registry.json`,
   `arenaprofiles-2k26.json`. Their bricks carry the data **inline** in the engine
   (80 entrance motions, 225 titantrons, 1,179 light chases, 99-belt registry,
   33 match types, 37 arena profiles) — that data counts toward the 2K26
   content-surface %, but the JSON files themselves are not loaded.
4. **Lazy + kill-switched bricks count as wired** (SDB, CAW, CLIPS2K26, Island):
   they fetch real 2K26 data on `ensure()`. They are inert only if someone flips
   the kill switch. The two missing files they reference (below) degrade them,
   noted in § Flags.
5. **Textures are a new category.** The baseline counted GLBs + clip JSONs only.
   The 102 2K19 textures are real source-game files the engine loads (via
   texmap.json, same precedent as venues.json → GLBs), so they belong in the
   count — but I break them out so the comparison stays legible.

### In the repo but NOT wired (repo ≠ wired)

- **120 of 182 2K26 GLBs unreferenced by the engine**: 39 arena parts (await
  #260/#218) + 81 character GLBs — mostly referees (~40), announcers (Cole,
  Graves, Booker T, Mike Rome, Barrett), ring staff, plus CM Punk ×13 attires,
  Cody ×4, 2019-era women's wrestlers, Cena ×1, Iyo Sky ×1. Not in
  model_sources.json; the wiring step hasn't happened.
- **trap_shinobi.glb** (Tekken 8, PR #219 merged): in the repo, **0 engine
  references**. Tekken 8 stays data-only.
- **2K19:** 8th arena GLB (arledapron05) + validation model (ch10002-v2.glb)
  unreferenced.
- **Clips:** 50 of 1,446 clip files unreferenced by any engine-loaded data
  (incl. 26 AKI_ clips).

## Per-game % wired — re-measured

Same 45 games, same content-surface method. Only the games whose state actually
changed on `muse/web-upgrade` moved; everything else keeps its Nov 20 score.
**New mean: 476 / 45 = 10.6% → ~11%** (was 381/45 = 8.5% → ~8%).

| Game | Nov 20 | Now | Why it moved (or didn't) |
|---|---|---|---|
| **WWE 2K26** | ~10% | **~20%** | Was "style only, zero 2K26 data live". Now: 62 character GLBs playable; SDB strings live (ENG 112k); CAW parts catalog live (14,440 parts, names file missing); Island content live; shows/entrances/championships/match-types/modes bricks live with real inline data; 2K26 crowd bricks + ROPES_2K live. Still 0: playable 2K26 clips (#231), 2K26 arena geometry (#218), 2K26 ring (#260), stock models (894 slots unlocated), audio, belt models. |
| WWE 2K25 | 0% | 0% | Nothing live. #273 ladder finishers are reconstructed, no 2K25 clips in hand. |
| WWE 2K24 | 0% | **~5%** | Titus 2K24 port is now the live default Titus model (#222). Token presence. |
| WWE 2K23 | 0% | 0% | Perry Saturn mod still unconverted; 0 Saturn/Venus files in tree, 2 comment mentions only. |
| WWE 2K22 | 0% | 0% | `.mdl` converter fix merged (#221, tooling) but no 2K22 models wired. |
| WWE 2K20 | 0% | **~5%** | Gangrel ×2 GLBs wired. Token presence. |
| WWE 2K19 | ~5% | **~15%** | Was "0 in web game". Now real 2K19 arena geometry is the **default arena** (4 presets, 7 GLBs, 102 textures). Characters/moves still 0 (K2 IK study merged to main only). |
| **JOEMASHUPS / community mods** | 0% | **~25%** | Was "nothing, no PR". Now 62 mod GLBs playable as characters (waves 3a/3c/3g + #220). ~120 more GLBs in repo unwired; most wave chars lack real movesets (23 with none at all). |
| WWF No Mercy | ~5% | ~5% | AKI clips 46→68; M3 (499 clips) merged to main only; models still 0 on-branch. No material change. |
| Virtual Pro Wrestling 2 | ~1% | ~1% | Pooled library (#165, 1,515 moves) landed as data; playable content still only shared AKI clips. M1 movesets merged to main only. |
| Virtual Pro Wrestling 64 | 0% | 0% | Still 0 PRs, nothing wired. |
| King of Colosseum II | 0% | 0% | 955 moves in the pooled library as names only; MVS decoder still missing, 0 playable. |
| Toukon Retsuden | 0% | 0% | Unchanged. |
| Fire Pro Wrestling | 0% | 0% | Unchanged. |
| **Wrestling Empire v1.8.0** | ~55% | **~70%** | v1.8.0 deltas now LIVE: GODWITHIN_WE_DW brick, UI themes, menu layouts, camType, Devil gauge/dmg mult, we-v180 data; **nearestNPC bug fixed** (TALK/BRAWL work). Still open/UE-side: #120/#140 match-engine wiring, some zones/vehicles/houses unverified in the brick. |
| Hard Time (2007) | ~15% | **~20%** | Theme/layout PRs #181/#182 merged (UI_THEMES + MENU_LAYOUTS live). 2007 systems still partial. |
| 28-game MDickie Blitz3D source | ~10% | ~10% | Unchanged (wm2008ce partial; other 27 studied-only). |
| **Tekken 5 / Devil Within** | ~35% | **~45%** | DW mode now LIVE in GODWITHIN_WE_DW (bosses, variants, difficulty, symbols, objects, controls, story + devilwithin.json); was "mode PR-only". Models still ISO-blocked. |
| Tekken 7 | ~40% | ~40% | King movesets still animate; 216 GLBs still not in the Bannon repo; K3 merged to main only. |
| Tekken 8 | ~5% | ~5% | trap_shinobi.glb in repo but **not referenced by the engine** — still data-only. |
| Urban Reign (+ Redux) | ~5% | ~5% | 4 engine mentions, all comments/design energy. 0 UR content loaded. |
| Gang Beasts | ~35% | ~35% | #173 research merged; physics wire-up #144 still open. |
| Human Fall Flat | ~30% | ~30% | Same — #144 still open. |
| Toribash | ~25% | ~25% | Unchanged. |
| Toribash Next | 0% | 0% | Unchanged. |
| Party Animals | 0% | 0% | Unchanged. |
| AEW Fight Forever | 0% | 0% | Unchanged. |
| Action Arcade Wrestling | 0% | 0% | Unchanged. |
| RetroMania | 0% | 0% | Unchanged. |
| Wrestle Bounce | 0% | 0% | Unchanged. |
| TNA iMPACT! (2008) | 0% | 0% | Unchanged. |
| Drunken Wrestlers 2 | 0% | 0% | Unchanged. |
| Pro Wrestling X | 0% | 0% | Unchanged. |
| Overgrowth | ~30% | ~30% | Unchanged (feel bricks only). |
| Neckbreaker | ~25% | **~30%** | BANNON_EXERT live (overexertion stamina-sag, strain-break reversals — its signature mechanic). No game files exist; design DNA only. |
| Ultra Violence Pro Wrestling | ~40% | **~45%** | Same exertion-system landing; Shot Caller still the only signature mechanic fully working. #123 still open (main). |
| Casual Pro | ~10% | ~10% | Unchanged (studied only; #144 still open). |
| TRAUMA | 0% | 0% | Unchanged. |
| Skyrim | 0% | 0% | Unchanged. |
| Fallout (series) | 0% | 0% | Unchanged. |
| GTA V | 0% | 0% | **No jayz/ronye anywhere** in repo or engine. #239 + #276 open. |
| GTA VI | 0% | 0% | Unchanged. |
| Shadow of War | 0% | 0% | Unchanged (#149 merged to main only — Nemesis header, not web engine). |
| Yakuza 0 | 0% | 0% | Unchanged — 24k-file teardown still 0% wired, biggest ready-to-wire asset. |
| Red Faction: Guerrilla | 0% | 0% | Unchanged. |

**Group means now:** WWE 2K series ~9% (was ~5% per the audit's group table);
AKI/N64 + Japanese ~1% (unchanged);
Brawlers + indies ~12% (was ~11%); MDickie + Tekken ~32% (was ~27%);
Bethesda + GTA + systems 0% (unchanged).

## What's now live that wasn't on Nov 20

1. **Real 2K26 character models as playable characters** — 62 GLBs, 77-char model
   library, all wired (waves 3a/3c/3g + #220's JOEMASHUPS payload).
2. **Real 2K19 arena geometry as the default arena** — RAW_2K default, 4 presets,
   7 GLBs + 102 textures (#209).
3. **2K26 string tables** — SDB brick, ENG + Orion, lazy-loaded (#227/#257).
4. **2K26 CAW parts catalog** — 14,440 parts (#255/#257; names file missing — § Flags).
5. **Orion Island content** — island.json + 6 island/*.json, 16 quests, dialogue
   slots (#226/#257).
6. **2K26 creation/show systems** — shows, entrances (80 motions), championships
   (99-belt registry), match types (33), modes, UI (#188/#214/#217).
7. **WE v1.8.0 deltas + Devil Within mode** — themes, layouts, camType, DW mode
   data (#186/#199/#181/#182 via #220).
8. **The nearestNPC bug fix** — God Within TALK/BRAWL buttons work now.
9. **Exertion model** — BANNON_EXERT on every grapple + dive (#160–163 via #220).
10. **2K26 crowd + ropes bricks** — procedural 2K crowd, ROPES_2K (#225 + #220).
11. **Game-feel, playability, load-gate, image-manager bricks** — #220 integration.
12. **AKI clip growth** — 46 → 68 clip files (#236).

## Remaining merge gap — ranked by impact on the %

38 open PRs. Ranked by what moves the wired % (and the game feel) most.
Merge states from the API at ~18:15 EST; the coordinator re-checks before each merge.

### Tier 1 — unlocks whole content surfaces now at 0%

| PR | Files | State | Impact |
|---|---|---|---|
| **#231** AnimIT clips: 97 landed of 169 decoded | 122 | dirty | **Highest single impact.** First PLAYABLE 2K26 moves (currently 0). Also lands the clips-manifest.json the engine already references but 404s on. Blocks the Sting strike showcase + Toxin/Locomotive movesets. |
| **#218** 26 arenas from 2K26 pieces (BANNON_ARENAS_2K26 v3.1) | 340 | dirty | 2K26 arena geometry (currently 0 — only 2K19 geometry live). Biggest file count of any open web-upgrade PR. |
| **#260** 2K26 ring kit (BANNON_RING_2K) | 24 | unstable | Real 2K26 ring as the default ring. Small, clean, high feel impact. |
| **#266** C_00 real-model crowd factory ('2k-real' preview) | 14 | unstable | Real-model crowd; supersedes #177. Small, clean. |
| **#273** Weapons + ladder finishers + physics replacement | 132 | dirty | 59 real 2K26 weapons (currently 0 real weapons), ladder finishers, movement v1.0.9 + active ragdoll. DIRTY (base moved; resolution in PR comment) + **v1.0.9 collision** with the movement-fix lane's own v1.0.9 — reconcile, don't clobber. Live in-game verification owed. |

### Tier 2 — characters + converter (the model pipeline)

| PR | Files | State | Impact |
|---|---|---|---|
| **#264** 2K skinning fix (converter inverted skeletons, dropped AJ's skins) | 28 | dirty | Quality gate for every 2K model re-convert; Locomotive/Toxin perfection depends on it. |
| **#251** Wave 3d: Miz '26, Gorgon ×6, Funk, Benoit ×20, Gallows, Farooq, Bradshaw (32 GLBs) | 47 | dirty | **UNHELD 2026-11-21 ~17:20** — Mars ruled old-school Miz '09 is the default; #251 may merge with '26 as a later attire. |
| **#259** Wave 3b: 10 mods, 18 GLBs as MAIN attires | 52 | dirty | **HELD** — Titan split corrections (Mars ~17:25: Abyss + Khali get their own characters, not Titan attires). Split lane correcting #259 + #275. |
| **#275** Wave 3b full character treatment (10 wrestlers) | 12 | unstable | Same hold as #259 (Titan split). |
| **#265** Wave 3f: Bret, Goldberg, Shane, Edge — 28 GLBs | 74 | dirty | Big character payload. |
| **#269** Wave 3h: Locomotive (Matt Bloom), 7 attires as MAIN | 29 | dirty | First perfected character; template for all others. |
| **#262** Wave 3e: Jeff Hardy, Lita, Road Dogg, Stephanie, Triple H (6 GLBs) + pal>512 fix | 21 | dirty | Characters + converter fix (SPECIAL resolution: merged converter must carry both sides' fixes). |

### Tier 3 — systems + GTA

| PR | Files | State | Impact |
|---|---|---|---|
| **#268** 2K body-morph unlock + Melissa Kennedy blend + full edit, no caps | 29 | dirty | Customization-engine foundation (Mars's full-customization order). |
| **#276** GTA V: Kray-Z (Jay-Z) full character | 14 | dirty | First GTA character; conflicts (base moved, #222 merged during landing; resolution in PR comment). |
| **#239** GTA V: Ronye (Kanye) main attire + Kray-Z head parts | 18 | dirty | Ronye half of the GTA pair; complements #276. |
| **#224** 2K26 CAS jtable decode (54 tables, 14,440 parts, ID-only) | 8 | dirty | Raw decode behind the already-live CAW catalog; medium — the catalog works without it. |
| **#144** S5 physics wire-up (stacked on m5-physics-seam) | 38 | unstable | Needs retarget to web-upgrade. Caps Gang Beasts/HFF/Casual Pro scores. |
| **#148** J_Hips root motion — 138 PARTIAL moves to FULL (stacked) | 138 | unstable | Move-quality unlock; needs retarget. |
| **#258** Mangle customize (Jack Slade attires) | 34 | dirty | Single-character. |
| **#256** VM sweep C1: easymoves handoff + gamefeel evidence | 183 | dirty | Mostly evidence/docs; low wiring impact. |
| **#130** M5 move-execution seam (stacked) | 14 | unstable | Needs retarget. Medium. |
| **#118** W5 PR B: P5–P7/P9 systems (stacked) | 32 | unstable | Needs retarget. Medium. |
| **#241** V2 playtest fixes (stacked on claude-pickup-integration) | 3 | unstable | Camera/grapple fixes; retarget after #220. Medium. |

### Tier 4 — low / no wiring impact, or do-not-merge

| PR | Files | State | Note |
|---|---|---|---|
| **#198** JOEMASHUPS 23 mods | 49 | dirty | **REDUNDANT — do not merge.** Content already in via #220 (merge log). |
| #267 Disk-clear Lane C records | 475 | unstable | Records only. |
| #271 Modhunt downloads (161 files, 6.1 GB) | 0 | unstable | Sourcing, not wiring. |
| #274 Alt-sources archive (10 games, ~27.5 GB) | 0 | unstable | Archive, not wiring. |
| #166 Universal console (VPW2 Complete) → main | 1,577 | unstable | Arcade branch work; doesn't touch the web engine. |
| #270/#272 Creator v9 / v9.1 → wrestling-arcade | 6 / 6 | unstable | Arcade-side creator; already deployed live from the branch. |
| #121 2K19 converted GLBs (stacked on wwe2k-wireup) | 52 | unstable | Likely redundant — 2K19 arena GLBs already on web-upgrade via #209. Verify before merging. |
| #120/#140 UE wiring / WE match engine (stacked) | 26 / 17 | unstable | Unreal-side; no web-engine impact. |
| #147 Side-by-side move viewer (stacked) | 15 | unstable | Tooling/proof. |
| #116 W1 fixes (stacked) | 3 | unstable | Trivial fixes. |
| #229 Creator v8 docs (arcade) | 6 | unstable | Docs. |
| #123 UVPW wire-up → main | 19 | dirty | Docs + native laws; main-only, no web-engine impact. |
| #237 Docs: license rule → main | 1 | dirty | Docs. |

### What full clearance would be worth (estimate)

If every open web-upgrade PR merged cleanly (and the stacked physics/IK PRs
retargeted), the mean would rise to roughly **~13–14%**: 2K26 → ~30–35%
(clips + arenas + ring + crowd + weapons), JOEMASHUPS → ~40% (all waves),
GTA → ~15–20% (first characters), WE → ~75%. The merge gap would then stop
being the story — the sourcing gaps (2K26 stock models, KoC2 decoder, Yakuza 0
wiring, 2K25/2K23 pulls) would dominate. Estimate only; several Tier 1–2 PRs
are dirty and their merge resolutions could drop content.

## Flags and defects found

1. **Two engine-referenced files are MISSING from web-upgrade** (fetch → 404,
   graceful null fallback in code, brick works degraded):
   - `assets/moves/2k26/clips-animit/clips-manifest.json` — the CLIPS2K26 brick's
     manifest. Lands with **#231**.
   - `assets/creation/wwe2k26-caw-part-names.json` — the CAW brick's names file.
     **The tree HAS `assets/creation/wwe2k26-caw-parts.named.json` (3.4 MB)** —
     almost certainly the same content under a different filename. A rename (or a
     one-line brick fix) unblocks part names. Flag for the merge/customization lane.
2. **Main's Nov 21 work is stranded.** 37 PRs merged to `main` (incl. #238 phone
   playtest fixes, #137 No Mercy 499 clips, #128 VPW2 movesets, the K1/K2/K3 IK
   studies) are not on web-upgrade, and the branches have diverged (44 ahead /
   268 behind). Mars plays web-upgrade, so none of that work is in his game.
   Needs a deliberate main→web-upgrade port decision (or the reverse), not
   silent drift.
3. **BANNON_ARENA_2K is defined twice** in the build output (lines 76195 and
   80902). Second definition overwrites the first at runtime — same behavior,
   but the build is emitting a duplicated brick. Worth a build-hygiene check.
4. **Repo ≠ wired, three cases:** trap_shinobi.glb (in repo, 0 engine refs);
   120 unreferenced 2K26 GLBs (81 chars + 39 arena parts); 50 unreferenced clip
   files. "In the repo" must not be reported as "in the game".
5. **Two engine GLB refs don't resolve:** bare `ring.glb` and the fragment
   `src.legacy_default.glb`. Likely harmless (fallback paths), but unclean.
6. **#251's hold is lifted; #259/#275 have a new hold.** Mars ruled Miz '09 the
   default (~17:20), unholding #251. Mars ordered the Titan split (~17:25),
   holding #259/#275 until Abyss/Khali are split into their own characters.
   The MERGE_LOG's #251 entry is stale on this point.
7. **The audit's No Mercy "4 GLBs" were never on the branch.** Corrected above;
   the baseline strict count should read 514 like-for-like (audit said 522).

## What I could and couldn't verify

**Verified (API + downloaded files, hashes checked):**
- Branch heads, PR states/counts, merged-since counts, per-PR file counts —
  all from the GitHub REST API via PAT, ~17:10–18:15 EST.
- Engine blob: downloaded `BANNON_v150.html` @ `87b5a42a`, git blob SHA
  `24b1e029…` matches GitHub; baseline @ `2bf2c80e` re-fetched (4,319,578 B,
  matches the audit). All brick/marker/GLB/clip counts are greps + parses of
  these two files and of the repo trees at both SHAs (recursive tree API,
  not truncated: 29,715 / 12,886 entries).
- Every "loaded" claim was checked against the tree (file exists on
  web-upgrade) AND the engine (referenced in code, not comments — comments
  stripped before testing). Constructed-path loads (2K19 GLBs, texmap,
  island/*.json) verified by reading the brick code.
- The nearestNPC fix: verified the export exists in the return object and the
  TALK/BRAWL call sites use it.

**NOT verified (do not claim):**
- **No live-play verification.** I did not run the game, load it in a browser,
  or play it on a phone. All %s are code-presence scores, same caveat as the
  Nov 20 audit. Mars reported the game unplayable on his phone on Nov 20; the
  #238 phone fixes are on main only, so I cannot say the phone experience
  improved. A brick present in the HTML is not proof it runs.
- **No runtime fetch verification.** Lazy bricks (SDB/CAW/CLIPS2K26/Island)
  fetch on `ensure()`; I verified the fetch code and file existence, not that
  the fetches succeed at runtime (CDN fallback points at `main` and 404s for
  web-upgrade-only files — the audit's standing caveat still applies).
- **Per-game %s are judgments**, not measurements — same as the audit. The
  changes I made are the smallest defensible moves given what merged; another
  auditor could reasonably score 2K26 at 15% or 25%.
- **Denominator (~195,000 files in hand) is stale** (Nov 20). The strict-floor
  % (~0.37%) inherits that staleness.
- **PR mergeability states** (`dirty`/`unstable`) are point-in-time API values;
  the coordinator re-checks before each merge.
- I did not verify the contents of open PR branches beyond titles + file counts
  (no branch checkouts — read-only lane).

## Evidence / scratch

- This report: `~/workspace/bannon-gap-audit/engine-state.md`
- Scratch (API dumps, both engine blobs, trees, move JSONs):
  `~/workspace/bannon-gap-audit/scratch/` — `prs-all.json`,
  `pr-details-all.json`, `tree.json`, `tree-baseline.json`,
  `BANNON_v150.current.html`, `BANNON_v150.baseline.html`, `bricks.txt`,
  `glb-refs.txt`, `clips-referenced-v3.json`, `clips-referenced-baseline.json`,
  `venues.json`, `clips_available.json`, `model_sources.json`, `island.json`,
  `movejsons/`, `movejsons-baseline/`.
- Baseline: `~/workspace/bannon-coverage-audit/COVERAGE_AUDIT.md`;
  merge log: `~/workspace/bannon-merge-coordinator/MERGE_LOG.md`.
