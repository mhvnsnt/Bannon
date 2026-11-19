# UE 2K system map — every 2K system and its Unreal home (Lane A)

The master map for this lane's work: each WWE 2K system, where it lives
in the UE5.8 build, what it was built from, and what is still gated.
Plain language throughout — Mars reads these files.

Branch: `muse/owner-2k-unreal` (off main 8075e7d). Nothing here is
merged to main and no PR is opened — the coordinator integrates.

## 1. The map

| 2K system | UE home | Built from | State |
|---|---|---|---|
| 175-move library | `DT_BannonMoves_2K.json` + `FBannonMoveRow` + `UBannonMovesetDataLibrary` | The web library (`assets/moves/bannon_move_library.json`), converted exactly — same slugs, same rules | Done (push 1). 181 rows = 175 moves + 6 positions. |
| Moveset slots (108) | `DT_BannonMovesetSlots_2K.json` + `FBannonMovesetSlotDef` | `src/data/moveset2k.ts` | Done (push 1). |
| Paybacks (19) | `DT_BannonPaybacks_2K.json` + `FBannonPaybackRow` | `src/data/moveset2k.ts` | Done (push 1). |
| Default moveset | `DefaultMoveset_2K.json` + `CreateDefaultMoveset` | `src/data/moveset2k.ts` | Done (push 1). 98 filled slots, 5 combos, 5 sigs, 5 fins. |
| AKI move tables | `FBannonMoveRow` (AKI fields) + `ImportAkiMovesFromJson` + converter `--aki` | The No Mercy lane's `moves-enriched.json` format | Done (push 1). 1,681 No Mercy moves convert (verified, not pushed — the No Mercy lane owns that data). VPW2 drops in the same way when Lane D delivers it. |
| AKI animation links | `DT_BannonMoveAnimMap_AKI.json` + `FBannonMoveAnimRow` + `LoadMoveAnimTable` / `FindAnimsForMove` / `GetAnimPairForMove` | The No Mercy lane's `MOVE-ANIM-MAP.md` (western-heart main 11ebc898) | Done (push 3). 61 clip rows (33 HIGH). 10 2K moves linked (Stunner, 3 Germans, Ankle Lock, Gore, Spear, Piledriver, Frog Splash, Senton Splash). |
| Controls (Enhanced Input) | `ABannonPlayerController` (22 actions) | Mars's controls spec + 2K26's layout | Done (push 2). Modifier + 12 chorded/taunt/system actions on Grok Bot's Phase 1 base. |
| Reversal timing | `BannonCombatTiming.h` + `UBannonReversalManager::TryReversal` | The web build's measured v154 rule | Done (push 2). Window 0.06–0.42, 1.9 m, 1.1 s lockout, 2.4 s cooldown. |
| Two-meter system | `UBannonTwoMeterComponent` | Mars's rule (signature fills 50% faster; a landed Signature fills 1 finisher stock) + the 2K26 manual | Done (push 2). Signature 0–100, finisher 0–3 stocks, paybacks with per-payback trigger checks. |
| Stun / daze gauges | `UBannonTwoMeterComponent` (StunGauge / DazeGauge) | Mars's controls spec + the web build's mash rule | Done (push 2). 3 s stun, 0.14 s per mash tap; daze 2× (TUNABLE_DEFAULT). |
| GAS ability seam | Delegates in `BannonCombatTiming.h` + the map in `docs/UE_INPUT_MAPPING_2K.md` | The Lyra matrix (AbilitySystem = ADAPT, GAS delivers, native laws decide) | Seam done (push 2). No GAS abilities written yet; the `GameplayAbilities` plugin is enabled (push 6) so they can land. |
| Camera director | `UBannonCameraDirector` | The existing crane/director/dynamic pieces + 2K's camera options | Done (push 4). Broadcast / Entrance / Replay / RampFacing / ThirdPerson. |
| Entrances (data) | `UBannonEntranceAsset` (five beats) + `Entrance_Default.json` | The 2K entrance evidence in main (SEARCH-VERIFIED) | Done (push 4). 5 phases, ≤2 pyro per phase, ≤5 light patterns, ring-in types, 2K26 breakouts + first actions. |
| Entrances (runner) | `UBannonEntranceSystem` | The 2K order (challenger first, waits in ring, behind curtain, one bell, per-entrance skip) | Done (push 4). Queue + phase clock + skip rules + breakout/first-action picks. |
| CAW parts | `FBannonCreationPartRow` + `UCreationPartAsset` + the XIX/2K19 tables | The XIX CAW catalog (1,200 rows) + the 2K19 inventory (45 rows) | Done (pushes 1 + 5). 202 XIX rows are DUMY placeholders; all 2K19 rows are Undecoded. |
| Body templates | `FBannonBodyTemplateRow` + `DT_BannonBodyTemplates.json` | 2K26's body sliders as the model; Bannon's own preset values | Done (push 5). 6 presets, all sliders 0..1. |
| Arena lighting | `UBannonArenaAsset` (rig fields) + `ABannonArenaLightingRig` | 2K's arena presentation (trons, LED posts, pyro points) | Done (push 5). Lumen baseline Win64, mobile tier culls shadows + caps lights. |
| Post-process baseline | `docs/UE_ARENA_LIGHTING_2K.md` (spec + ini snippet) | The broadcast look (ACES, bloom, vignette, fixed exposure) | Spec done (push 5). No ini file written — the repo's ini already exists. |
| Grapple presentation | `UBannonGrappleSceneComponent` + ContextualAnimation enabled | Epic's Contextual Animation system (SEARCH-VERIFIED) + `bannon_grapple.h` | Done (push 6). Solver decides, CAS shows, EarlyOut on break. First compile on a UE machine. |

## 2. The 2K references, alongside the work (the present-references rule)

Every claim above traces to a source the reader can check. The two
pairs of eyes: the lane's own verification + the cited source.

- **Moveset slots, two-meter system, paybacks, AI settings, creators:**
  `research_notes/wwe2k-moveset-ui-teardown-2026-11-18/report.md`
  (the 2K25 manual + Operation Sports + community guides).
- **Controls, meters, gauges, reversal prompt:** Mars's own
  `docs/controls_and_mechanics_spec.md`.
- **Reversal numbers:** measured from the web build
  (`BANNON_v150.html`, v154, `window.__tryReversal` / `__stunMash`).
- **Entrance order, five beats, ring-in types, skipping, 2K26
  interactivity:** `docs/evidence/entrance_sequence_2026-11-19/RESEARCH_2K_ENTRANCE_FLOW.md`
  (SEARCH-VERIFIED, with links to GameRant, Sportskeeda, GameRadar,
  Gamepur, caws.ws).
- **AKI numbering (AnimID = file − 0x3322, bank 0x2DD9–0x4473, the
  0-based/0x19 shifts):** the No Mercy lane's `MOVE-ANIM-MAP.md`
  (western-heart main 11ebc898) + the AKI-Club/VPWStudio parser.
- **ContextualAnimation setup, roles, warp points, early-out,
  multiplayer rule:** https://vorixo.github.io/devtricks/contextual-anim/
  + https://forums.unrealengine.com/t/how-to-get-contextual-animation-motion-warping-working-with-mover-ue-5-8/2852332
  (both SEARCH-VERIFIED 2026-11-19).
- **Lyra classifications (what to adopt, adapt, preserve):**
  `BANNON_LYRA_FULL_INTEGRATION_MATRIX.md`.

## 3. What is still gated (NOT stubbed — recorded here, not faked)

- **2K25/2K26 game files.** Steam downloads, on the Oracle VM (another
  lane's job — the runbook is sequential, one 2K game at a time: 2K25
  102.5 GB, 2K26 144.2 GB, together over the VM's 200 GB disk). Until
  they land, there are no 2K25/2K26 rigs, motions, or CAW meshes in the
  UE build — only the 2K19/XIX catalog data and the web library's
  175 moves.
- **2K19 PAC contents.** The extraction landed (217,901 files) but
  parsing is still owed by the PAC toolchain lane: YANM decode,
  motion_param/createmode tables, CNPC/CNCT decode. This lane does not
  duplicate that work. The 2K19 table rows stay Undecoded until it lands.
- **2K19 YOBJ → glTF conversion.** Still owed (western-heart PULL.md).
  The 6 YOBJ wrestler models are inventoried, not converted.
- **XIX CAW meshes/textures.** Still on the ISO — the repo holds the
  catalog only. The XIX ISO is not on the VM or TeraBox.
- **VPW2 data.** Arrives via Lane D in the No Mercy move-table format.
  The bridge is ready (schema + converter + live import + the anim-map
  row shape); nothing VPW2-specific is in the repo yet. Note: the No
  Mercy hidden 25's real models live in VPW2 (playable there) — that is
  what the VPW2 pull brings.
- **No Mercy hidden moves.** ~1,194 beyond the 1,681 menu moves exist
  in the full ROM pull. The converter handles the enriched format if
  the No Mercy lane supplies them.
- **No live compile anywhere.** All C++ in this lane is
  STRUCTURALLY_VERIFIED only (reviewed against existing patterns, JSON
  validated, counts asserted). The first compile happens on a UE
  machine. UE 5.8's Android minimum SDK above 28 is still unread (a
  known risk from the migration decision).
- **No live browser click-through.** The activity strip, the mobile
  virtual gamepad, and the entrance/camera shots have not been seen
  running. The first UE machine run proves them.

## 4. Verification states used in this lane

- **STRUCTURALLY_VERIFIED** — reviewed against existing patterns, JSON
  valid, counts asserted, no compile. (All C++ in this lane.)
- **SEARCH-VERIFIED** — page text seen this run, nothing pulled into
  the repo. (The 2K entrance evidence, the ContextualAnimation API.)
- **FETCH-VERIFIED** — read live from the source this run. (The No
  Mercy anim map, the 2K tables.)
- **TUNABLE_DEFAULT** — a number with no source yet, marked in the
  code, set by the first playtest. (Chain transition 0.5 s, combo link
  0.35 s, daze 2×.)

## 5. Push history (branch `muse/owner-2k-unreal`)

1. Moveset data layer + converter + CAW catalog data (14 files).
2. Controls + timing (7 files).
3. AKI animation map + 2K AnimId links (8 files).
4. Camera director + entrances (8 files).
5. CAW/body data + arena lighting (8 files).
6. ContextualAnimation decision + grapple wrapper + this map (6 files).
