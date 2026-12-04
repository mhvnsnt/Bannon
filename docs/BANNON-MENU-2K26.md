# Bannon menu rebuild — 2K26 structure, mobile (412×915)

The hub-and-spoke menu system: 2K26's screen flow, Bannon's game. The hub
keeps only the hero + mode tiles; match config lives on its own MATCH SETUP
screen with a live preview; creation tiles live on their own grouped screen;
music lives on OPTIONS. Implemented by `src/modules/BANNON_MENU_2K26.js`
(branch `muse/menu-2k26-mobile`, base `muse/web-upgrade` @ `07648c6a`;
built at `cc12d566`, rebased twice onto the moving sweep head (`a728ff3e`,
then `07648c6a`) — the module, markup, and splice are identical; only the
base moved).

## Screen map (as built)

```
HOME (hub — hero + PLAY / QUICK FIGHT + 4 mode tiles, nothing else)
 ├─ PLAY ──► MODE SELECT (existing #playMenu: Exhibition / Career / Promoter /
 │    │        God Within / Free Roam / Training / Promotions / Roster / Hall of Fame)
 │    └─ EXHIBITION ──► ROSTER SELECT (existing select screen, #charSelect)
 │         └─ FIGHT ──► MATCH SETUP ★ NEW — live preview above (the arena +
 │             both fighters the select screen already built), tabs below:
 │             MATCH (type / difficulty / opponent) · ARENA (arena / show preset)
 │             · RULES (time limit / rounds / KO win + stipulation line)
 │             └─► START MATCH (existing startFight() — called, not edited)
 ├─ CREATION SUITE ★ NEW SCREEN — the creation tiles, grouped:
 │    Superstar (CREATE / SUPERSTAR / FACE LAB / MODELS / CUSTOMIZE)
 │    Moves (MOVE FORGE / MOVESET / MOVE SET / MOVE LIBRARY / ANIMATIONS / MOCAP STUDIO / LOAD MOCAP)
 │    Shows (ARENA / ARENA CREATOR / ENTRANCE / IMAGES / CREATE-A-ARENA / CREATE-A-SHOW)
 │    World (UNIVERSE / DIRECTOR / STUDIO / TUNE / ARCADE / PHYSICS / DEV TOOLS / SELF-BUILDER)
 ├─ UNIVERSE (existing #universePanel — unchanged content)
 ├─ ROSTER (existing select surface — unchanged content)
 └─ OPTIONS (jukebox: MUSIC / NEXT / ADD / MATCH MUSIC / TRACKS)
```

Every screen has a BACK button returning to its parent. QUICK FIGHT routes
through the same MATCH SETUP screen with defaults pre-filled — one
match-start path, not two.

## The MATCH SETUP screen

- The setup screen uses the existing `.menu-overlay.preview-dock` class:
  setup panel docked to the bottom ~56%, live 3D scene in the top ~44%.
  The "● LIVE PREVIEW" pill is the existing preview-dock pill, reused as-is.
- The preview scene is the one the roster select screen ALREADY builds:
  `spawnPreview()` writes a partial `MATCH_SETUP` and calls `startFight()`
  with `window.__PREVIEW_BUILD=true`, which builds the arena + crowd +
  both fighters frozen in stance (`gameState='menu_select'`). MATCH SETUP
  does not build a second scene — it shows the one that's already there,
  and the select screen's translucent `#csVig` vignette is hidden while
  setup is open so the scene reads clearly.
- Arena change on the ARENA tab re-builds the preview live: the existing
  `btnArena` cycler changes the stage, then `buildArena()` re-runs for the
  new arena. Fighter change happens on the roster screen (BACK TO ROSTER
  re-opens the select screen with the previous picks kept).
- The preview costs nothing on the hub or during a match: it is only ever
  the select screen's preview, and MATCH SETUP never builds a scene itself.
  (The design's "no crowd in the preview" is moot — the crowd is already
  built by `spawnPreview()`; excluding it would cost a second arena build.)

## How the seam works (read before touching)

**The select screen already writes the full match config.** Its FIGHT
handler (`csStart`) writes the complete `MATCH_SETUP` (p1/p2 names + alts,
p3/p4, controls, matchType, stage, payback, manager), hides the select
root, and calls `startFight()`. MATCH SETUP intercepts that call — it does
not re-derive anything.

**Interception = a deferred outermost `startFight` wrap, armed by a
MutationObserver on `#charSelect`.** The wrap installs at
DOMContentLoaded + 500ms, AFTER every other `startFight` wrapper (there
are ~16: playability gate, v152 multi-man, jukebox, voice, pads, stip,
warm, prewarm, panels, style, walkout, ringrules, perf, God Within…), so
it is OUTERMOST and its interception never triggers their pre/post-call
side effects (match music, pre-match callout, input arming). The wrap
intercepts only when armed AND `!window.__PREVIEW_BUILD` AND
`window.MATCH_SETUP` exists; otherwise it forwards to the previous
`startFight` untouched. Preview builds, rematches, God Within, and
`enterCreatePreview` all pass through.

Arming follows `#charSelect` gaining/losing its `show` class, which
covers Exhibition, Quick Fight, and Back-from-setup uniformly — the
select screen's only callers are the `pmExhibition` / `btnFight` paths.
START MATCH clears the armed flag and calls `window.startFight()` so the
full wrapper chain runs normally.

**Why not intercept the FIGHT button?** The select brick's `sel` object
(payback/manager for the non-active slots) is closure-private. Cloning or
capturing the button would lose those values. The `startFight` wrap reads
the FULL `MATCH_SETUP` the select screen already wrote — nothing lost.

**The select screen already has setup controls.** Match-type / stage /
time / rounds / attire / payback / manager cyclers all exist on the
roster screen itself. MATCH SETUP's value is the clean preview-dock view
after picking, not new controls. Its tabs offer only REAL settings: time
limit, rounds, KO-win (the actual `MATCH_RULES` fields) + a read-only
stipulation line derived from the match type. There are no fake
DQ/rope-break toggles — those ride the match-type stipulation.

## Floating toggles → Creation Suite tiles

The floating tool toggles (`moveLibToggle`, `fbxImpToggle`,
`mcStudioBtn`, `cawBtn`, `ap-chip`, `movesBtn`, the bphysPanel ⚙ tab,
`btnMenuTools`) are hidden on menu screens and each gets a Creation
Suite tile that clicks the original element programmatically (a
programmatic `.click()` works on a hidden element; the panels they open
are separate elements). The PAUSE button lives inside `#topRightBtns`
with `movesBtn`, so that container is hidden ONLY while a menu screen is
open (a `menu2k26-menu-open` body class, driven by a MutationObserver
over all menu overlays + `#charSelect`) — a global hide would remove the
in-match PAUSE button.

## Mobile rules (412×915)

1. Every screen's content fits 412×915 with no horizontal overflow and no
   below-fold primary action.
2. No fixed-position element outside a screen's own layout.
3. Safe-area padding uses the existing `var(--safe-top)` /
   `var(--safe-bot)` tokens on every screen (already in `.menu-overlay`).
4. Touch targets ≥ 44px. The Creation Suite grid is 4 columns: 26 tiles
   (16 existing + 10 tool tiles) need 10 rows at 3 columns and overflow
   the 915px viewport (19 tiles already measured exactly 915px); at 4
   columns it is 8 rows and fits. (Deviation from the design's 2-column
   rule — see below.)
5. The `2k26` UI theme (`body[data-ui-menu="2k26"]`) is the menu look —
   dark navy + red. It was already the default (`state.menu` falls back
   to `'2k26'`); the module only extends its CSS rules to the three new
   screens. Bannon branding throughout; no WWE/2K logos, names, or art.

## Files

| File | Change |
|---|---|
| `src/modules/BANNON_MENU_2K26.js` (NEW) | The menu brick: screen registry + navigation, match-setup controller, mobile CSS injection, floating-toggle suppression. Self-contained IIFE; no `</script>` literal inside (build inlines modules raw). |
| `src/modules/manifest.json` | `BANNON_MENU_2K26` appended after `BANNON_AUDIO_2K26` (last in manifest order; append-only). |
| `BANNON_v150.src.html` | Markup only: hub slimming + the three new overlays. The `<!--@BANNON_MODULES@-->` marker is untouched — the module flows through the build. |
| `BANNON_v150.html` | Same markup edits (byte-identical region) + the module hand-spliced at the end of the inlined module block (after `BANNON_AUDIO_2K26`, before `BANNON_RULES`). See "Build contract" below. |
| `docs/BANNON-MENU-2K26.md` (NEW) | This file. |

The markup moves keep exact original IDs, so every existing wiring +
runtime injection still lands: `btnArena` / `btnDiff` / `btnOpp` (wired
non-null-guarded at load) move into MATCH SETUP with their name spans;
the 11 static creation tiles move into CREATION SUITE; the 5 jukebox
buttons move into OPTIONS. The 5 runtime-injected tiles
(`btnHubCreationSuite`, `btnHubImages`, `btnHubMovesetLib`,
`btnHubMovesetSlots`, `btnHubGnmFace`) anchor to tile parents, so they
land in the right groups automatically; the module re-parents FACE LAB
into the Superstar group on every Creation Suite open (it anchors to
Universe's parent, which is the World group).

## Build contract (deviation, documented)

The BUILD CONTRACT path was attempted and is blocked by pre-existing
drift: `node scripts/build_web.cjs --check` is RED at the build base
(committed dist 130,253 lines vs fresh build 110,272 lines, first
difference at line 45978 — ~19,981 lines of shipped work the build
would delete; the script's own safety net refuses to overwrite), and the
src/dist gap has grown at this head (committed dist 135,813 lines vs src
115,556 lines).
`reconcile_src_dist.cjs` cannot run here (it needs git history to find
the last in-sync commit; the available checkout is depth-1).

So, following the `BANNON_CANON_MODEL_ALIAS` / `BANNON_AUDIO_2K26`
precedent recorded in the manifest: the dist change is a byte-exact
hand-splice of the module file at the end of the inlined module block
(after `BANNON_AUDIO_2K26`, before `BANNON_RULES`) (+394/-0, verified
byte-identical to `src/modules/BANNON_MENU_2K26.js`)
plus markup edits applied byte-identically to src and dist (verified by
diff over the whole menu-markup region). When the src/dist reconcile
lands, the build regenerates the dist from src+modules and this module
flows through the manifest automatically.

## Deviations from the design (REPORT.md §3–§4)

1. **Creation Suite grid is 4 columns, not 2** (§3c rule 4): 26 tiles at
   2 columns overflow the 915px viewport by ~300px; at 3 columns they
   need 10 rows and still overflow (19 tiles already measured exactly
   915px); at 4 columns they are 8 rows and fit.
2. **16 creation tiles, not 17** (§3a): 11 static + 5 runtime-injected =
   16. "MOVESET STUDIO" in the design's count looks like a miscount —
   no 17th tile exists in the source. Plus 10 new tool tiles = 26 total.
3. **No injector file** (§4a): `tools/retarget/bricks/` holds only
   `BANNON_K26_COMBAT.js` and `BANNON_WATCHDOG.js` — the `inject_*.py`
   pattern does not exist at this head. The real pattern is module +
   manifest + build/hand-splice.
4. **No "no crowd" preview** (§3b): the preview reuses the select
   screen's scene, crowd included — excluding it would cost a second
   arena build for no gain.
5. **The select screen already had setup controls** (§2a's "no
   match-setup screen today" missed them): MATCH SETUP's value is the
   clean preview-dock view after picking, not the controls themselves.

## Verification

- **Node harness 44/44 PASS** (`harness_menu2k26.js` — the real module file
  in a vm sandbox with a stub DOM + stub engine): registration, CSS
  injection, menu-open gating (PAUSE returns when menus hide), hub wiring
  (all 4 tiles), regroup (FACE LAB → Superstar, 26 tiles), all 10 tool tiles
  clicking their hidden targets, arming, preview passthrough, FIGHT
  interception (prev NOT called), re-arm, all 3 tabs, all cyclers
  (type/time/rounds/KO + `MATCH_RULES` persistence), stip lines, multi-man
  line, BACK, START handoff, `openSetup` guard.
- **Syntax gates:** 291/291 inline `<script>` blocks `node --check` clean
  in both engine files at the `cc12d566` build; the rebase delta touches no
  script block except the one containing the splice, and that block
  (lines 46284–67369, 21,084-line body) is `node --check` clean at this
  head (`10c2c74c`), as is the module file itself.
- **Playwright 412×915** (live, against a local probe site serving the
  edited dist, truncated at the end of the module block — the full page
  cannot boot on the verification VM: SwiftShader GPU burn starves the
  parser; the 2nd half was verified by source reading to not touch menu
  mechanics; full-page/device verification is still owed after merge):
  probe B run 2 **51 PASS / 1 FAIL** — the 1 FAIL is a harness false
  negative (the check tested for `"p1"`/`BANNON` in the serialized
  MATCH_SETUP, which carries `"p1Name"`/KAGE; the picks WERE preserved).
  Hub slim; PLAY → mode select → roster → MATCH SETUP (preview-dock,
  tabs, all cyclers, START MATCH); CREATION SUITE regroup (22 tiles on
  the truncated page, 4 inject from the 2nd half); OPTIONS jukebox;
  navigation between all screens; preview rebuilds on arena change
  (FIRE PIT → ICE CAGE, arenaGroup 105 → 103); no floating elements on
  any menu screen; no overflow on any screen. Follow-up probes: fighters
  spawn with full scene objects (KAGE 124 meshes, ZEPHYR 126, `f.root`
  in scene); START hides the setup + disarms; PAUSE returns when menus
  hide; clicking USE PLACEHOLDER BODY on the engine's load-failure
  screen (the probe has no GLB files, so the engine's load gate waits
  there — designed behaviour, not a hang) starts the match
  (`gameState: "fight"`, PAUSE visible). 26-tile fit MEASURED (probe E):
  the 4 missing 2nd-half tiles simulated by cloning into their groups —
  BACK button bottom at 806px, no overflow, 109px of slack.
  Preview model binding proven (probe E): with GLB-bound defaults
  (BANNON/VIPER) the preview attempts model loads (`_charModelRequested`
  + `_modelInFlight` true after 60s) — the empty preview ring in the
  probe is a probe artifact (no GLB files), not engine behaviour. Visual
  proof of fighters in the preview dock still needs the full page.
  Screenshots: `shots/01-hub.png` … `13d-match-placeholder.png`,
  `02e-creation-26tiles.png` in the lane workdir.
