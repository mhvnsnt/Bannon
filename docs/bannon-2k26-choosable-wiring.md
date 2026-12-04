# Bannon 2K26 choosable wiring — record (2026-11-23)

Wiring lane for the Bannon 2K26 choosable-100% coordinator. Workspace
bricks only — **nothing merged or live**. Bricks + tests live in
`~/workspace/bannon-2k26-choosable-bricks/` (generator
`build_choosable_bricks.py`, manifest `choosable_manifest.json`, harness
`test_choosable_bricks.cjs`, captured output `TEST_RESULTS.md`).

## 0. Definitions (read this before the counts)

- **Listed before** = options the show-mode wiring brick (2026-11-23,
  `bannon-show-mode-wiring/BANNON_SHOW_MODE_WIRING.html`, 119/119) already
  exposed as embedded lists. That was NOT a picker: there was no unified
  picker/creator API, no Bannon-first ordering, and no refuse contract.
  Two workspace-only pickers also existed before (not appended, not in the
  engine): the hidden-props picker (819 props) and the created-arenas
  picker (53 arenas / 11 shows), plus the standalone moveset creator
  (35 moves).
- **Choosable now** = named picker options the three new bricks expose via
  a list function, each an `{ id, label, source }` option, Bannon-first
  sorted (`Bannon 0, mod-community 1, 2K26-extra 2`). WWE 2K26 items are
  kept as extra options, never deleted, never promoted above Bannon canon.
- **Counts-only** = the system exposes verified totals but no named
  pickable options (contents not in hand).
- **Refused** = the system exposes no options; every accessor returns
  `{ status: 'MISSING', system, what, why }` + console error.
- **Score** = the audit-28 scoring (`bannon-show-mode-audit-28.md`):
  2 = decoded + wired + playability proof; 1 = structure/registry/brick;
  0 = nothing in hand. This lane changes NO score: bricks are workspace
  drafts, and only a live `phone_play` census after append + redeploy can
  move a score. Scores below are the audit's, restated for the table.

## 1. Headline

| | Before | Now |
|---|---|---|
| Named picker options (unified API) | 0 (452 embedded list entries, no picker) | **1,877** |
| Systems choosable (≥1 option) | 6 systems had embedded lists (shows, Universe, MyGM, PC, championships, match types) | **22 / 28** |
| Systems counts-only | 0 | 2 (cutscene engine, Highlight Reel) |
| Systems refused | 11 at score 0 (incl. Wizard/Draft/Watch, which are now built) | **4** (MyStats, Director, hide/culling, Tutorials) |
| Audit scores | 1 at 2, 16 at 1, 11 at 0 | unchanged (see §0) |

## 2. Per-system choosable now vs before (counts)

| # | System | Score | Listed before | Choosable now | Status | What changed / what the options are |
|---|---|---|---|---|---|---|
| 1 | Create-A-Show | 1 | 7 | **54** | CHOOSABLE | 7 Bannon weekly + 11 created profiles + 7 book events + 29 2K26 PLE slots (extra). Note: some of the 11 created profiles describe the same shows as the 7 weekly under different ids. |
| 2 | Universe | 1 | 196 | **196** | CHOOSABLE | 167 UNI actions + 29 shows, now as picker options (were embedded lists). |
| 3 | Universe Wizard | 0 | 0 | **36** | CHOOSABLE | NEW Bannon-original builder; 7 shows + 29 PLE slots pickable. |
| 4 | WWE Draft | 0 | 0 | **479** | CHOOSABLE | NEW Bannon-original builder; 479 stars as draft pool by charId, max 8 per playthrough. Names refused (Sdb hash join open). |
| 5 | Watch Show mode | 0 | 0 | **7** | CHOOSABLE | NEW Bannon-original builder; 7 shows pickable. |
| 6 | Promos | 1 | 0 | **11** | CHOOSABLE | 11 promo files (7 playable types; master/scripts/test flagged). Structure only before. |
| 7 | MyGM | 1 | 45 | **587** | CHOOSABLE | 30 tables + 15 systems + 479 stars + 63 phrases (stars/phrases via runtime `loadTier0()`). |
| 8 | MyRISE | 1 | 0 | **52** | CHOOSABLE | 2 pivotal choices + 26 prototype + 24 previous-year; 2,451 career files count-only; chapters refused. |
| 9 | Showcase → Story Mode | 1 | 0 | **56** | CHOOSABLE | 56 distinct files; 136 OTTR book matches count-only; 2K26 subject refused (owner decision). |
| 10 | MyFACTION | 1 | 0 | **1** | CHOOSABLE | 1 Bannon-original offline collection entry; 757 UI paths + 9 data + 6 battle-pass files count-only; live service refused. |
| 11 | Tournament | 1 | 0 | **17** | CHOOSABLE | 16 files + Bannon-original bracket builder. |
| 12 | The Island / Orion | 1 | 0 | **20** | CHOOSABLE | 10 world + 10 quest sample paths; 127 worlds / 21 quests count-only; quest stories refused. |
| 13 | Performance Center | 1 | 13 | **13** | CHOOSABLE | 13 drills, now as named picker options. |
| 14 | GhostWriter | 0 | 0 | **11** | CHOOSABLE | 11 named tables as options; all 22 files missing (bf01) — contents refused. |
| 15 | Cutscene engine | 1 | 0 | **0** | COUNTS_ONLY | 3,610 assemblies, 2 databases, 246 lights, 19 sequences, 35 list-data (12,728 Cutscene/ total); contents refused. |
| 16 | Highlight Reel | 1 | 0 | **0** | COUNTS_ONLY | 189 files count-only; reel player refused (no player in engine). |
| 17 | Jukebox / music | 1 | 0 | **16** | CHOOSABLE | 16 deployed Bannon tracks; 2K26 track list refused (MusicList.jsfb missing). |
| 18 | Championships + MITB | 1 | 111 | **112** | CHOOSABLE | 99 belts (id-only) + 12 logo groups + MITB creator entry; belt names refused (hash join open). |
| 19 | Match types + rules | 1 | 80 | **80** | CHOOSABLE | 33 types + 15 win + 16 rules + 5 env + 11 minigames, now as pickers; per-type rule VALUES refused. |
| 20 | Stables / tag teams | 1 | 0 | **71** | CHOOSABLE | 40 teams (member charIds) + 31 tag finishers; team names refused. Decoded in repo, not wired before. |
| 21 | MyStats | 0 | 0 | **0** | REFUSED | MyStats_Database.db 139 KB not extracted. |
| 22 | Director (camera) | 0 | 0 | **0** | REFUSED | director2_wwe.iff 1.78 MB not extracted. |
| 23 | Post effects / palettes | 0 | 0 | **6** | CHOOSABLE | 6 named palettes (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter); rest refused (bf01). |
| 24 | Hide / culling | 0 | 0 | **0** | REFUSED | HideCtrlData 6.8 MB not extracted. |
| 25 | Tutorials / FTUE | 0 | 0 | **0** | REFUSED | TutorialModes.jsfb + FTUE subtitles missing. |
| 26 | Community Creations | 0 | 0 | **25** | CHOOSABLE | 25 on-disk catalogue entries (Bannon-first); official-CC upload/download refused (live-service, no API). |
| 27 | Online | 0 | 0 | **9** | CHOOSABLE | 9 reusable online match-data files; live-service play refused. |
| 28 | String DBs (Sdb) | 2 | 0 | **18** | CHOOSABLE | 12 language DBs + 6 Orion DBs + lookup entry; 714,104 strings. Live-served before, no picker before. |

Totals: listed before 452 → choosable now 1,877 (+1,425). Systems with
options: 6 with embedded lists before → 22 choosable now.

## 3. Creation suite (8 creators, `BANNON_CHOOSABLE_CREATION`)

| Creator | Picker entries | Refuses |
|---|---|---|
| Wrestler | weight classes 4M + 4F (id-only), 243 cacd parts, wired-only base rule | 936-charId model audit (open), CAW part names |
| Arena | 53 arenas, 37 profiles, 88 PropsSets, 16 arena JSONs, 4 ring types (4/6/8-sided + octagon), steps default (2 staircases × 3 treads, stage side, owner-confirmed) | — |
| Show | delegates to main `showOptions()` (54) | — |
| Moveset | 35 moves (10 Dexter + 25 Golden), 137 clip files, slots finisher ×1 / signature ×2 / regular ×4, 156 configs, 118 combo-linker sets | assigning any move (all 35 undecoded, 0 decoded clip JSONs) |
| Finisher | 31 tag finishers, 11 finisher-category moves | dive clips (Frog Splash data-only, poseDive procedural) |
| Entrance | counts 631 sets / 606 victory / 2,080 hash registry / 304 motion rows / 302 trons (repo-verified) | set names until `loadEntrance()` succeeds (JSON not in workspace fixtures) |
| Championship | 99 belts, 96 with geometry, 4,147 belt files, 12 logo groups, 243 cacd | belt display names |
| MITB | match type `mitb_ladder`, 2 state machines, 2 data files, cash-in entry, HUD | — |

## 4. Catalogs (`BANNON_CHOOSABLE_CATALOGS`)

| Catalog | Counts exposed | Refuses |
|---|---|---|
| Clips | census 11,372 rows (MotionArea 8,312 + CaeAdvanced 707 + reversals 2,353); 169 AnimIT-full decoded; 5,277 parsed; 97 landed; 150 baked; 1 live (chop 4662); 5,263 convertible; 5,890 bank-not-extracted; 6,100 non-convertible; 28 port-pack banks | per-clip lookup (no clip manifest in workspace; 5,890 rows bank-not-extracted). The stale 4,829 / 4,779 figures are NOT used — their source file does not exist in the repo. |
| Models | 17 ring-kit GLBs, 7 ring GLBs, 59 wired models (36.6 MB), wired-only rule | per-model by charId (936-charId audit open) |
| Arenas | 53 options, 37 2K26 profiles (extra), 88 PropsSets, 16 arena JSONs | — |
| Props | 819 total; categories ring piece 14, weapon 111, arena furniture 45, unknown 427, crowd/signage 19, backstage dressing 116, vehicle 55, cage/structure 32; creator_known 19, hidden 800; mcd 456,892,544 B, dds 2,221, hkt 738; 19 creator-known embedded | full 819-prop list until `loadPropsRegistry()` succeeds |
| Images | 73 logo slots, 17 brands, 12 belt logo groups, est. 701 belt logos, apron canvas 1024×256 | — |
| Strings | 714,104 strings, 12 files, ENG 8,548,195 B, ARA 112,344 strings, 6 Orion DBs, manifest SHA prefix 10b3a66b | lookup without the SDB brick loaded |
| Community | 25 on-disk entries | dead og-chamber link (confirmed 3×), unknown ids, official-CC server |

## 5. Append marker bugs — fixed FIRST

Adopted verbatim from the marker-fix lane
(`bannon-append-marker-fix/`, 28/28 passed, re-run here as cross-check):

1. **Underscore markers match nothing.** Old `marker()` built
   `<!-- BANNON · 2K26_MODES` from the filename; the bricks' real headers
   use spaces (`<!-- BANNON · 2K26 MODES`). Re-running the old script would
   double-append all five live bricks. Fixed: exact-marker table + guard
   (abort if a marker is not inside its own brick file).
2. **Creation prefix collision.** Old marker `<!-- BANNON · 2K26 CREATION`
   is a prefix of the already-appended `CREATION SUITE EXTENDED` header,
   so the CREATION brick would be skipped forever (live proof:
   `window.BANNON_2K26_CREATION =` 0 hits). Fixed: trailing em-dash
   marker `<!-- BANNON · 2K26 CREATION —`.
3. **ENTRANCE "v2" would double-append.** The earlier patched script used
   `<!-- BANNON · 2K26 ENTRANCE v2`; the LIVE header has no "v2" (0 hits
   live, line 78794). The unified script uses the bare
   `<!-- BANNON · 2K26 ENTRANCE`, a substring of both the live header and
   the repo brick file.

Unified script: `append_bricks_choosable.py` — 19 bricks (the fixed
script's 16 + the 3 choosable, required), same guards + `--check` +
fragment-shape guard. All three failure modes are re-proven by the
harness (§7, checks 4.x).

## 6. Deploy lists (both, parity verified)

`build_deploy_tree.py` WHOLE_DIRS and `bundle_apk_assets.cjs` both carry
the 13 show-mode dirs plus 3 new choosable dirs:

- `assets/moves/2k26` — MOVESET_CREATOR_MOVES.json + k26 clip roles,
  fetched by name by the creation brick (15 entries, 22,709,923 B).
- `assets/images` — logo registry (`bannon_show_images.json`, 73 slots),
  fetched by name by the catalogs brick (already in the APK list; new to
  the deploy tree).
- `assets/portraits` — portraits by name (already in the APK list; new to
  the deploy tree).

Harness §5 verifies all 16 dirs in BOTH files.

## 7. Test results

`node test_choosable_bricks.cjs` — **141/141 passed, exit 0** (run twice;
full output in `bannon-2k26-choosable-bricks/TEST_RESULTS.md`). All three
bricks `node --check` clean; both Python scripts `py_compile` clean; APK
script `node --check` clean.

- Counts: every embedded count re-derived in JS from the loaded bricks
  (28 systems, audit scores 1×2/16×1/11×0, 452 → 1,877, 22 choosable).
- Runtime loads: `loadTier0()` passes on the real fixtures, refuses on
  404 and on a tampered count (478 stars); draft pool 479 after load,
  charId-only; `loadEntrance()` passes on a synthetic object built to the
  repo-verified counts (631/606/2,080 — labelled synthetic in the test,
  because the real JSON is not in workspace fixtures), refuses on 404 and
  tampered counts; `loadPropsRegistry()` passes on the real 819-prop
  fixture, refuses on 404.
- Refusals: 27 refuse cases green (team/belt/star names, config→type,
  MyRISE chapters, Showcase subject, Island quest stories, 2K26 jukebox,
  GhostWriter contents, tournament flow, MyStats, Director, hide/culling,
  tutorials, undecoded move assignment, per-clip/per-model lookup,
  string lookup without the SDB brick, charId audit, part names, dive gap,
  full prop list, pre-load draft/stars/configs) + wizard/draft rule cases.
- Append simulation (fake live-like engine, 6 live markers): `--check`
  already-has ×6 + WOULD append ×12 per engine (TIER0 + modes ×4 +
  creation + wiring + hidden + ring + choosable ×3); real run appends 12
  per engine, every new marker exactly ×1, live markers still ×1,
  moveset-creator marker ×0 (refused as standalone); second run appends
  nothing, engine byte-identical.
- Fragment shape: all 3 new bricks + wiring + hidden + ring are fragments;
  the real moveset-creator file IS a standalone document.

Cross-checks re-run in this lane: marker-fix harness **28/28**,
show-mode harness **119/119**.

## 8. What still refuses and why

| Refusal | Why (source in hand) |
|---|---|
| Team / belt / star display names | Live in Sdb strings; hash join open (audit-28 §3 rows 7/18/20). |
| Config → match-type mapping | Needs `GameTypeData.jsfb` (bf01, not extracted). |
| MyRISE chapter contents | `CareerChapters.jsfb` not decoded. |
| Showcase 2K26 subject | Owner decision (Story Mode is built from the 136 OTTR book matches instead). |
| Island quest Story_* contents, ranks/towers/events/badges | `Orion/Quests/*.jsfb` etc. have no source in hand. |
| 2K26 jukebox track list | `MusicList.jsfb` (64 KB) missing. |
| GhostWriter contents (22 files) | bf01, ~500 KB, not extracted (only 11 table names documented). |
| MyGM dramas (358 KB table) | `DramasModelData.jsfb` / `MyGMDramasTable.jsfb` not decoded. |
| Cutscene assembly contents | 3,610 files catalogued, not decoded. |
| Highlight Reel player | 189 files catalogued; no reel player in the engine. |
| Per-type match rule VALUES | In `MatchCreatorTables.jsfb` (73,280 B, Tier 0) — configs decoded (156), per-type value mapping not joined. |
| Moveset assignment (all 35 moves) | 0 decoded clip JSONs (4 staged-undecoded, 23 in-hand-undecoded, 8 defs-only). Needs the decode lane. |
| Entrance set names | `wwe2k26-tier0-entrance-assignments.json` (408,878 chars, blob 738199d8…) is in the repo but NOT in workspace fixtures; runtime load only. |
| Per-clip lookup | No clip manifest in workspace; 5,890 clip-map rows bank-not-extracted (disk-gated VM pull). |
| Per-model lookup | 936-charId model audit open. |
| MyStats / Director / hide-culling / Tutorials | Source files not extracted (`MyStats_Database.db` 139 KB, `director2_wwe.iff` 1.78 MB, HideCtrlData 6.8 MB, `TutorialModes.jsfb` + FTUE subtitles). |
| Community upload / official-CC download | Live-service, no public API. |
| Online play | Live-service; only the 9 match-data files are reusable offline. |
| Moveset-creator brick append | Standalone document (`<!DOCTYPE html>` + `<html>` + `<body>`); needs `<script>`-body extraction into a fragment first. |
| Hidden-assets glbDir conflict | Registry says `assets/props/2k26`, brick says `assets/reference/wwe2k26/glb/props`; both dirs stay in both deploy lists until reconciled. |

## 9. What the VM lane still has to do (not done here)

1. Copy the 3 choosable bricks + show-mode wiring + hidden + ring bricks
   into `tools/bricks-2k26/`; run `append_bricks_choosable.py --check`,
   then the real run, then grep every marker exactly ×1 per engine file.
2. Convert the moveset-creator standalone doc into an append fragment
   (the script refuses it until then, by design).
3. Reconcile the hidden-assets glbDir conflict (see §8).
4. Pull the entrance JSON from the repo at landing time and verify blob
   SHA `738199d8…` before declaring entrance live.
5. Run the harness gates, PR, sync web-upgrade → main, redeploy, fresh
   `phone_play` census — that is what moves scores, not this lane.
6. Do NOT re-run Tier 0 / Sdb decodes (both verified DONE: Tier 0
   2026-11-20, Sdb 714,104 strings 2026-11-21 PR #227).

## 10. Provenance

- Generator `build_choosable_bricks.py` reads only: `./fixtures/` (copies
  of repo-verified JSONs), the show-mode brick's Bannon shows/brands
  blocks (parsed, not re-typed), the community-creations catalogue
  (parsed), and named values from `bannon-2k26-show-universe-island.md`
  (GhostWriter tables, post-effects, cutscene/highlight counts) and the
  2026-11-22 all-clips inventory (11,372-row census — the stale 4,829 /
  4,779 figures are not used).
- No Tier 0 / Sdb decode was re-run in this lane.
