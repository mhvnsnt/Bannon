# Handoff — Muse owner-source integration progress

Companion to `HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md` (Grok Bot's handoff,
PR #97). This lane is the owner-assigned Muse lane for the three items Grok Bot
declined, plus Mars's later sourcing expansion (Japanese games, VPW2 and KoC2
as top priorities). It works ALONGSIDE Grok Bot's Unreal-migration lane — it
does not touch Grok Bot's branches and does not merge to main.

**Integration branch:** `muse/owner-source-integration` (off main 55758c12).
**Status:** all five lanes complete and pushed. Four lanes are IN MAIN via the
parent's PRs (#103 MDickie, #104 KoC2, #106 2K-unreal, #107 northstars); Lane
D's Bannon docs are merged on THIS branch, which also carries this handoff
doc. This branch merges to main only via a PR + Mars's visual confirmation.
Lanes F (multi-source index) and G (2K arena suite) are complete on their own
branches, ready for the parent's PR flow — see below.
**Date:** 2026-11-19. **Owner:** Mars (mhvnsnt). **Coordinator:** Muse.

> **Corrections (verify-and-complete, 2026-11-19 — W1):** this handoff is a
> point-in-time record of 2026-11-19; the corrections below keep it from
> misleading later lanes. (1) The 2K19 app-ID discrepancy is RESOLVED:
> 817130 is WWE 2K19; 846350 is The Path of Motus Soundtrack (Steam API).
> Lane G's gap map has been fixed to 817130. (2) The VPW2 raw binaries +
> toki1.json HAVE landed (western-heart `muse/jp-sourcing` `9a653e5b`,
> 23,306 files) — the remaining VPW2 moveset blocker is the bit-packed
> parser, not the push. (3) Sourcing rule supersedes the Steam-gated
> framing below: do NOT buy 2K25/2K26 on Steam — source the installs from
> anywhere (modding communities, repacks, file-sharing); Fire Pro is owned
> on Steam. (4) Counts: VPW2 is 28,321 files / 126.4 MB true bytes (not
> 28,302 / 194 MB); the 2K19 extraction is 1,673 files (not 1,678); PR #106
> is 45 unique files (not 51 — 6 files touched twice); PR #103 is 30 files
> (not 29); PR #104 is 8 files (not 7).

## The three declined items — status

| # | Item (from Grok Bot's handoff) | Status | Branch / head |
|---|---|---|---|
| 1 | Wire WWE 2K26 / 2K source and systems into Bannon (gameplay, controls + timing, creation + body templates, camera, entrances, lighting/environment, new 2K26 features) | DONE — Unreal side wired from the 2K19 extraction + web build's 175-move library (51 files). 2K25/2K26 content is Steam-gated (see below). **IN MAIN via PR #106.** | `muse/owner-2k-unreal` — `1d695415` |
| 2 | Wire in the newer Wrestling Empire / MDickie world and files | DONE — native world laws + CPU Logic + UE promotion manager + WazaCraft + MDickie bases (29 files). Newer-game files are Steam-gated. **IN MAIN via PR #103.** | `muse/owner-mdickie` — `2e7588dd` |
| 3 | Pull in files from Neckbreaker: Visceral Pro Wrestling and Ultra Violence Pro Wrestling IF OBTAINED | NOT OBTAINED — both games verified unobtainable on 2026-11-19 (Neckbreaker still "To be announced" on Steam; Ultra Violence on indefinite hold, no Steam page). Their SYSTEMS were built anyway from the deep-dive docs (Shot Caller, Flow, turnbuckle API, impact ragdoll, crowd coupling). **IN MAIN via PR #107.** | `muse/owner-northstars` — `81397ab4` |

## The sourcing expansion — status

| Game | Status | Branch / head |
|---|---|---|
| Virtual Pro Wrestling 2 (AKI, N64, 2000) — TOP PRIORITY 1 | Full extraction COMPLETE + verified: 28,302 files, 194 MB, 13,090/13,090 files verified, ROM SHA1-verified from archive.org. Text pushed; binaries (23,306 files) pushed via git+PAT. Bannon wiring docs merged on THIS branch (`muse/owner-source-integration`). | Bannon `muse/owner-jp-sourcing` — `75d3260f`; western-heart `muse/jp-sourcing` (text + binaries) |
| King of Colosseum 2 (Spike, PS2, 2004) — TOP PRIORITY 2 | Full extraction COMPLETE: 49,214 files decoded, Spike LZSS cracked, 363-wrestler roster parsed, 8,983 commentary lines. Text pushed; binaries (~2.7 GB) in workdir — home TBD (git-lfs, a release, or the Oracle VM). **Bannon wiring IN MAIN via PR #104.** | Bannon `muse/owner-koc2` — `38635405`; western-heart `muse/koc2` — `2dc2f314` |
| Other Japanese games (Wrestle Kingdom, Toukon Retsuden, All Star Pro Wrestling, Rumble Roses, Fire Pro series) | Researched + obtainability recorded in `docs/jp-sourcing/` on `muse/owner-jp-sourcing`. Wrestle Kingdom + Fire Pro Returns + Rumble Roses obtainable on archive.org; Toukon Retsuden not on IA. Not yet pulled — follow-up work. | `muse/owner-jp-sourcing` |

## What each lane wired (evidence labels per repo AGENTS.md)

### Lane A — 2K → Unreal (`muse/owner-2k-unreal`, 6 commits, 51 files, 0 deletions)
- 175-move 2K library as DataTable JSON (181 rows incl. 6 positions), 108
  moveset slots, 19 paybacks, default moveset, AKI-ready schema + converter +
  live-import loader, XIX (1,200 rows) + 2K19 (45 rows) CAW tables.
  [FETCH-VERIFIED: 2K19 extraction in western-heart; web build's 175-move library]
- Controls + timing: 12 new 2K26 Enhanced Input actions, reversal windows,
  two-meter component, stun/daze gauges.
- AKI anim map: 61 No Mercy clip rows, 10 2K moves linked to real AKI clips
  (Stunner, Germans, Ankle Lock, Gore + Spear sharing clip 0x898, Piledriver,
  Frog Splash). 1-based numbering (the 0-based trap was checked and avoided).
- Camera director + entrances: five-beat `UBannonEntranceAsset`, entrance
  runner rebuilt from stubs, Stone Core sample entrance.
- CAW/body data + arena lighting rig: 6 body-template presets; mobile tier
  kills shadows except key light, caps at 4 lights.
- ContextualAnimation decision: ENABLED ContextualAnimation + MotionWarping +
  GameplayAbilities (plugin-only); `UBannonGrappleSceneComponent` wrapper.
  Two engine calls fenced for first-compile confirmation.
- UE work is STRUCTURALLY_VERIFIED only (no UE toolchain in the sandbox —
  first real compile is still pending).

### Lane B — MDickie / Wrestling Empire (`muse/owner-mdickie`, 3 commits, 29 files, 0 deletions)
- Native laws: `bannon_mdickie_world.h` (48-week season, show types, cards,
  attendance curve, payroll, missions, rivalries, HOF score, 46-territory
  Atlas) + `bannon_cpu_logic.h` (18 situations, weighted-pick tables, King's
  Road pacing, finisher decay, 9 personality traits). ctest 13/13 pass.
  [SEARCH-VERIFIED: built from public documentation + decompile filename list,
  NOT the decompile files — re-pull the Fire Pro decompile (95 files) and
  cross-check against `Cpu_Fight.cs`, `Dialog_CpuLogic.cs`, `AIOpt_*` as a
  follow-up.]
- UE: `BannonPromotionManager` rewritten around the native world header,
  `UBannonCpuLogic` + `BannonAIBrain` link, WazaCraft
  (`BannonCreationSaveProfile` + manager), MDickie attire bases
  (`UBannonMDickieBaseLibrary`, 10 bases, web build's exact named overrides).
- Fixed three pre-existing compile breaks (PromotionManager `StrikeMass`;
  CreationManager including a nonexistent header; BannonFighterCharacter
  missing constructor + `TriggerTaunt`).
- `unity_extract.py` restore NOT done — recovery steps recorded in the lane
  worklog; do not ship a stub.

### Lane C — Northstars / Neckbreaker + Ultra Violence (`muse/owner-northstars`, 3 commits, 0 deletions)
- P1 Shot Caller, P2 Flow, P3 turnbuckle API (was empty stubs — now real,
  padded vs exposed 4x damage), P4 impact-driven ragdoll blend, P8 crowd
  coupling (loop closed; `crowdFavor` 0..1 is the shared currency with KoC2's
  crowd-psychology system).
- Native laws ctest 16/16 pass; UE STRUCTURALLY_VERIFIED only; gitleaks clean.
- Evidence log: `docs/northstars/VERIFICATION_2026-11-19.md`. System map:
  `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` (includes P5/P6/P7/P9 build plans).
- Follow-ups: first real UE compile; GameplayAbilities module dep for a real
  GAS ability; one-line strike-system read of the crowd damage multiplier;
  `climbTurnbuckle` (movement system).
- Mars's design rule (2026-11-19): innovative systems must be done the
  commercial way — no big flashing score or obstructive HUD; quiet, enjoyable,
  real-game presentation. The Shot Caller / combo presentation follows this.

### Lane D — VPW2 + Japanese sourcing (Bannon `muse/owner-jp-sourcing`, 1 commit, 6 files; western-heart `muse/jp-sourcing`, 8 text commits)
- VPW2: 6,291 animations (4,813 moves, 1,478 system), 2,470 models, 2,146
  textures, 516 WAVs (1,008s), 9 arenas, 230 archive textures, 8 menu
  backgrounds, 130-wrestler roster, 17 stables, 396 costumes, Toki1 timing
  for all clips, move damage (2,302 records), 5,848 text strings, fonts.
  [FETCH-VERIFIED: ROM SHA1 `82dd25a0…` from archive.org item
  `virtual-pro-wrestling-2-freem-edition-20210128`; 13,090/13,090 verified.]
- Hidden 25: 23 of 25 mapped to VPW2 slots (stable-order method, proven on all
  3 AJPW stables); Raven and Big Show are NOT in VPW2 — recorded unmapped,
  do not force a match.
- Bannon wiring docs: VPW2 moveset-layer spec, feel-target spec, Hidden 25
  record, Japanese-games research record, Steam runbook addendum, moveset
  summary JSON (326 signature moves with AnimIDs). No C++ (Lane A owns that).
- New Steam targets verified live via Steam API: AEW: Fight Forever 1913210
  (top new target — Yuke's lineage), Neckbreaker 3083730, RetroMania 1252300,
  Action Arcade Wrestling 1072100, WrestleQuest 1867510, Pro Wrestling X
  297310, TEW 2013 529700, 2K Battlegrounds 1142100. Ultra Violence is NOT
  on Steam.
- Known gaps (not blockers): moveset/params bit-packing has no parser; Sng→MIDI
  needs Windows N64MidiTool; `.tbl` sound blobs undecoded; per-wrestler
  body-part selection is game code; 734 move anims unlabeled in VPWStudio DB.
- The VPW2 ROM stays in the workdir only, never in a repo. Whether it goes to
  TeraBox (No Mercy precedent) is Mars's call.

### Lane E — King of Colosseum 2 (Bannon `muse/owner-koc2`, 1 commit, 7 files; western-heart `muse/koc2`, 3 commits)
- ISO from archive.org item `ps2-isos-and-translations`, file
  `King of Colosseum II (Japan).7z` — md5 + sha1 both match archive.org
  metadata. Nothing bought; the ISO/7z were never committed to any repo.
  [FETCH-VERIFIED]
- Formats cracked in this lane: the Spike container format and the Spike LZSS
  variant (verified on all 20,182 compressed files); AFS confirmed (9,003
  named files); TIM2 quirks found; IECS sound-bank format mapped; `.mdl`
  section structure mapped.
- Parsed data: master string table — 363 distinct wrestlers (429 entries incl.
  versions), 25 categories, 4,021 strings; 240 entrance-theme titles; 8,983
  commentary lines; the AFS file-ID header (a C header the devs left in the
  game — 9,003 `#define`s); threshold tables (44 blocks, likely the
  audience-score model — marked as interpretation); grade grids (16, purpose
  unidentified); 273 ACW camera scripts.
- Bannon wiring: grappling spec (clutch system: 12 clutch types x 7 moves,
  per-clutch timing windows, escalation gate) + crowd spec (Audience Ranking:
  parity, variety, length, escalation, style fidelity, near-falls, Crowd
  Favor) + 271 moveset slots + roster/systems/text JSONs.
- Open RE items (documented in the TEARDOWN, not claimed): TIM2 colour
  mapping; `.mdl` geometry (community-open since May 2026); MVS motion
  layout; the binary wrestler-parameter/moveset record layout in file 02010
  (32-byte records, `04 04 05 05` family, ~208 occurrences — per-wrestler
  stats, movesets, and COM Logic values live there); threshold-table and
  grade-grid purposes.

## Lanes F + G (added 2026-11-19, on their own branches)

### Lane F — Multi-source models + movesets per wrestler (`muse/owner-multisource`, head `5060d58c`, 5 files, 0 deletions)
- Per-wrestler multi-source index for the hidden 25: 25 wrestlers x 22 games,
  141 confirmed appearances; every entry carries model / moveset / **parts**
  status with a repo path or a gap + route, plus evidence labels. Canon
  fields blank by design (naming is Mars's call). Feeds the canonization
  list (481 entries, coordinator workdir).
- Coverage: No Mercy movesets 25/25 in repo; VPW2 models/movesets/parts
  23/25; KoC2 presence 14/25 but models+movesets+parts all gaps;
  per-wrestler 2K movesets **0/25** — the 2K work is a generic library +
  editor slots (139-move library on `wwe2k-wireup`, 175-move UE DataTable),
  zero hits for any of the 25 when grepped. Mars's hunch (we might already
  have newer 2K movesets for some) is half-wrong: VPW2 gives a second
  moveset for 23/25, but no per-wrestler 2K moveset exists for anyone. The
  newest per-wrestler movesets available anywhere are 2K19/2K25/2K26 for Big
  Show and Vader only, Steam-gated.
- Games found beyond the brief: Wrestle Kingdom 1 (9 of the 25) + 2 (10),
  Toukon Retsuden 4 (9), All Star Pro Wrestling 1 (7), Giant Gram 2000
  (6 AJPW), Raven's trail (WCW/nWo Revenge — AKI N64, our pipeline
  transfers — plus ECW Hardcore Revolution, SmackDown! Just Bring It, Road
  to WrestleMania GBA). Rumble Roses: all-female cast, none of the 25. Fire
  Pro: no licensed wrestlers, but the edit format IS decoded in the
  decompile — all 25 exist as fan Workshop edits, files not pulled.
- Pulled: `assets/multisource/no-mercy-hidden25-movesets.json` (fids
  0x2a6–0x2be + params 0x28d–0x2a5) and
  `assets/multisource/vpw2-hidden25-models.json` (per-wrestler model + parts
  manifest). Nothing re-pulled that already exists.
- Gaps (priority order in `docs/multisource/GAPS.md`): VPW2 raw
  moveset/params binaries + toki1.json (need the git+PAT binary push, then a
  bit-packed parser that doesn't exist yet); VPW2 body-part selection table;
  KoC2 file 02010 + .mdl RE (14 wrestlers); 2K19 PAC batch 2+ for Big Show +
  Vader; WMXIX slot ID — Big Show's model is among the 127 OBJs already in
  the repo, unidentified (needs Mars's eye — cheapest model unlock).

### Lane G — 2K arena/ring creation suite (`muse/owner-arena-suite`, head `af11ffb2`, 2 commits, 7 files, 0 deletions)
- Headline finding: Bannon already has the whole arena system; it has ZERO
  2K arena files. The 2K19 extraction (1,673 files) is wrestlers + motions
  only (verified by path audit — no arena/ring/stage/crowd/tron files).
- Spec: the 2K suite is nine categories (Venue, Crowd, Movie/titantron,
  Arena Lighting, Arena Props — 128 placement points, Stage, Ring, Ring
  Side, custom logos/textures). Formats: 2K19 loose `pac/arena/` (arena
  pacs, YOBJ models, DDS textures, Bink `.bk2` tron movies); 2K25/26 packed
  `.cak` archives (15 files, ~82 GiB). Image canvases: tron/mini-tron/wall
  1024x512, apron/table 1024x256, ribbon 1024x128. 2K26 deltas: LED
  barricades, expanded apron/table customization, past-event apron graphic
  library, barricade combat.
- Gap map (10 gaps): in-repo — 26 arena JSONs, `UBannonArenaDefinition`, K2
  ArenaCustomizer, reskin pipeline, Lane A lighting rig, PAC/YOBJ unpack
  toolchain (already unpacks arena pacs — needs arena pacs fed to it),
  KayKit props/crowd GLBs, WMXIX + Urban Reign + No Mercy arenas.
  Steam-gated — all 2K arena/ring files, with exact download targets in the
  gap map §4. **Key resolution:** a free public `.cak` unpacker exists —
  Aurora Forge v1.7.5 CAK Foundry, tested on all 15 2K26 CAKs (SHA-256 in
  the spec). **Disk warning:** 2K25 + 2K26 don't both fit on the Oracle VM's
  200 GB boot disk — one at a time, extract the arena subset, delete.
- Scaffold: `unreal/Content/Bannon/Data/DT_BannonArenaParts_2K.json` (27-row
  arena-part DataTable in Lane A's exact DT field shape),
  `src/data/arena_parts_2k.ts`, `src/data/arena_spec_bridge.ts` (pure-TS web
  save → `FBannonArenaSpec` JSON converter + validation mirroring the UE
  rules). Verified: 22-check Node smoke test passes, and the real repo
  validator (`tools/arenas/validate_arena_json.cjs`) passes on bridge
  output. Deliberately dependency-free so it compiles on main now.
- Deliberate non-actions: no second arena creator (one already exists,
  K2-wrapped); no edits to `BannonArenaDefinition.h` / `BannonArenaAsset.h`
  / the 26 JSONs (avoids a third side to the known Lane A vs PR #102 header
  merge conflict — the two proposed additive fields are specified in the
  wiring doc only).
- **App-ID discrepancy — RESOLVED 2026-11-19 (verify-and-complete):**
  817130 is WWE 2K19 (Steam API); 846350 is The Path of Motus Soundtrack.
  Lane G's gap map has been fixed to 817130.

## Shared decisions for Grok Bot's lane

- **Crowd state:** Lane C's P8 (`crowdFavor` 0..1) and KoC2's crowd-psychology
  system are the same idea from opposite directions. A shared crowd-state
  accumulator set is proposed — the two lanes should agree on it before either
  writes implementation.
- **Arena files:** Grok Bot's PR #102 (arena creator — 26 arenas as Unreal
  `UBannonArenaDefinition` JSONs) and Lane A's push 5 (arena lighting rig)
  both touch arena data. The integration merge keeps both sides; if the
  lighting fields and the creator JSONs disagree, the creator JSONs win on
  content, the lighting rig wins on the mobile tier rules.
- **First real UE compile** is the shared next proof for all UE work in this
  integration (no UE toolchain in the sandbox — everything UE is
  STRUCTURALLY_VERIFIED at best).
- **Grok Bot handoff appends (2026-11-19):** Pantera/Yukihyo King
  movesets+animations (western-heart paths) + 2K arena creator source/assets
  are marked 'needs an owner-assigned agent or person' — Mars assigned them to
  Muse's lanes. NOT done in this integration; needs routing (the 2K arena
  creator assets are Steam-gated on the 2K downloads).
- **Multi-source rule (Mars, 2026-11-19):** per wrestler, pull MODELS and
  MOVESETS from EVERY game they appear in — multiple models per guy (one per
  source game) and multiple movesets per guy (one per source game). Mix and
  match freely across games (a model from one game + a moveset from another is
  fine). Check what movesets already exist in the repos first, then fill gaps.
  The roster frontend must let the player pick a model and a moveset
  separately per wrestler. This integration's data is already structured
  per-game (VPW2 models + movesets, KoC2 roster + slots, 2K library + slots),
  so it supports the rule — the separate model/moveset picker is follow-up
  work for the roster frontend.

## Steam-gated (needs the Oracle VM downloads + Mars's Steam login)

- 2K26 (144.2 GB, app 3717070), 2K25 (102.5 GB, 2878960), newer Wrestling
  Empire (1620340), Fire Pro (564230). Mars owns 2K26 on Xbox, NOT on Steam —
  the Xbox copy can't be extracted; a PC/Steam copy ($69.99) is the teardown
  source. Buy only on his word.
- The full-pull program is now driving the Steam downloads (free games need a
  Steam account with the game in its library — anonymous DepotDownloader
  failed for TRAUMA/Toribash/Toribash Next). This lane's Steam-gated items
  fold into that program.
- Steam runbook: `docs/STEAM-DOWNLOAD-RUNBOOK.md` (+ Lane D's addendum with
  the new targets). Sequential, one 2K game at a time (2K25 + 2K26 together
  exceed the 200 GB VM disk); Unity pair first (Wrestling Empire 200 MB,
  Fire Pro 4 GB).

## What needs Mars's call

- Push approvals are done (all text-push cards approved 2026-11-19).
- VPW2 ROM → TeraBox? (No Mercy precedent.)
- KoC2 binaries (~2.7 GB) home: git-lfs, a release, or the Oracle VM?
- 2K26 Steam copy ($69.99) — buy on his word only.
- The 2K arena creator source/assets + Pantera/Yukihyo movesets routing.
- **WMXIX slot ID** — Big Show's model is among the 127 OBJs already in the
  repo, unidentified; needs Mars's eye (cheapest model unlock in Lane F's
  list).
- **2K download order** (Lane G): 2K19-first (known layout, loose pacs) vs
  newest-first (2K26, bigger, CAK inner paths still unverified). Plus the
  2K19 app-ID discrepancy — resolved: 817130 (see corrections note at top).
- **Oracle VM disk:** one 2K game at a time (2K25 + 2K26 don't both fit on
  200 GB) vs extra disk.
- **WWE→Bannon arena pairs** (`docs/ARENA_MAP_WWE.md`) are all UNCONFIRMED —
  need his call.
- Visual confirmation before ANY merge to main (standing rule).

## References (two pairs of eyes)

- Grok Bot's handoff: `HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md` (main,
  PR #97).
- Lane worklogs: `~/workspace/grok-declined-items/lane-2k/WORKLOG.md`,
  `lane-mdickie/WORKLOG.md` (+ `PUSH_PLAN.md`), `lane-northstars/WORKLOG.md`,
  `lane-jp-sourcing/WORKLOG.md` (+ `vpw2/FILE-TABLE-CATALOGUE.md`),
  `lane-koc2/WORKLOG.md` (+ `VERIFY-LOG.md`, `BROWSER-QUEUE.md`).
- Coordinator note: `~/workspace/grok-declined-items/COORDINATOR.md`.
- VPW2 teardown: western-heart `muse/jp-sourcing`,
  `teardown/virtual-pro-wrestling-2/`.
- KoC2 teardown: western-heart `muse/koc2`,
  `teardown/king-of-colosseum-2/TEARDOWN.md`.
- CAGEMATCH ratings: VPW2 #1 (9.75), KoC2 #4 (9.64).
  https://www.cagematch.net/?id=77&sortby=colRating&sorttype=DESC
