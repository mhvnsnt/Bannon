# BANNON_ARENA_2K — real WWE 2K19 arenas in Bannon

Append-only brick: wraps `buildArena` / `buildArenaStage` / `setArenaPreset`,
edits no engine code. Lands real 2K19 arena geometry + textures as four
presets. (Mars 2026-11-20: the arena must be built from actual WWE game
arena pieces, not procedural substitutes.)

## Presets

| preset | GLBs | accent | fog |
|--------|------|--------|-----|
| RAW_2K | arstadium00029 + arfloor00062 | red 0xd21f2c | 0.008 |
| SMACKDOWN_2K | arstadium00022 + arfloor00062 | blue 0x2b6cff | 0.008 |
| WRESTLEMANIA_2K | arstadium00011 + arentrance00105 + arceilinglight00007 | gold 0xffd24a | 0.006 |
| NXT_2K | arentrance00018 + arfloor00062 | yellow 0xffd400 | 0.010 |

The 2K group drops 0.85 m (floor alignment), the camera far plane extends
100 → 400, and the procedural stage/floor/trons hide only once the 2K set
attaches. The bowl is NOT rotated: the SmackDown bowl shot proved the 2K
stage is already at −Z at rotation 0 (an earlier note claimed the opening
faced −X — the capture disproved it), so no rotation is applied.

## Bowl-transform contract

`window.BANNON_ARENA_2K.bowlObject` (the attached THREE.Group, or null) and
`getBowlTransform()` (its world Matrix4, or null). The crowd brick
(BANNON_CROWD_2K, PR #177) adopts this matrix to seat fans on the real 2K
bowl tiers. (Before this landing the arena lane had never implemented the
contract and the crowd found the group by name — that fallback still works.)

## Kill switch

`BANNON_ARENA_2K.setEnabled(false)` (persisted in `localStorage`
`bannon_2k_arena`) — 2K presets fall back to BUC (procedural).

## Payload

- `assets/reference/wwe2k19/glb/arenas/`: 8 GLBs (~40 MB) + per-GLB stats.
- `assets/reference/wwe2k19/textures/`: 102 ship PNGs + `texmap.json`
  (94.4% of triangles textured, 814/866 mesh nodes; the rest use PBR
  fallback). `_r`/`_g`/`_p` maps are unshipped (in the arena lane's
  workdir under `textures/unused/`).
- `unreal/Content/Data/Arenas/`: 8 UE arena JSONs (validator-clean).
- `tools/wwe2k19/`: the texture harvest/convert tools.
- `assets/reference/wwe2k19/arenas/renders/`: reference renders.

## Capture

`tools/harness/capture_2k_arenas.cjs <outDir> [preset]` — screenshots the
four presets (wide/ring/bowl cams) plus the procedural baseline and the
kill-switch check, IN BANNON ITSELF. Two environment lessons baked in:

1. **Canvas readback, not CDP screenshots** — `page.screenshot` times out
   under VM load; the harness reads the game canvas via double-rAF +
   `toDataURL`.
2. **1200 s brick-wait** — the 4.3 MB engine script executes for minutes
   under load and the brick (appended at the end of the HTML) only runs
   after it. `gameState` reaches `'menu'` BEFORE the brick exists; switching
   presets before it loads silently stays on BUC. The harness waits for
   `window.BANNON_ARENA_2K` before starting the fight, and fails fast if
   the brick never appears (never shoot BUC and label it a 2K preset).

`tools/harness/probe_raw.cjs` is a lightweight preset probe (no screenshots)
for debugging preset switches.

## Proof

In-Bannon captures in `docs/arenas/img-2k/`, look-checked against real
2K19 arenas — 8 verified shots: SMACKDOWN_2K 3/3 (wide/ring/bowl),
WRESTLEMANIA_2K 3/3 (wide/ring/bowl), NXT_2K 2/3 (wide/ring). RAW_2K
screenshots, the NXT bowl shot, and the procedural baseline shots are
still owed, and RAW attach + the kill switch + the bowl-transform
contract are NOT live-verified yet (two probe attempts were killed by a
VM reboot and a runtime restart before the brick finished loading, load
40–60 throughout). RAW uses the same attach path and GLB format as the
three proven presets; the contract edit is additive-only and
syntax-verified in both HTMLs; the kill switch is code-reviewed. Live
verification of all three is owed as follow-up — see
`docs/arenas/img-2k/capture_2k.json` for the shot manifest and the
look-check notes in the landing PR.

## Honest gaps

- No live perf measurement yet (WrestleMania preset ≈400 draw calls).
- Texmap covers 94.4% of triangles; 5.6% on PBR fallback — visible as
  crumpled beige untextured drape meshes near the stage.
- The Titantron is BLACK in every shot: the preset table has
  `screen:null` — tron content is not wired yet.
- The stage area is dark: the 2K arena lights don't drive the scene;
  Bannon's own lights do.
- The crowd is still the procedural PR #177 fans — the real 2K crowd
  models replace them (real-crowd-arena lane, Job 1).
- A black/white striped rectangular object lies on the mat in all three
  WrestleMania shots — persistent, in the scene, cause not yet traced
  (possibly the WM mat logo texture failing or a misplaced mesh).
- NXT has NO stadium bowl (preset = entrance18 + floor62 only) — beyond
  the stage the background is dark/empty. A long yellow bar spans the
  frame at stage height (possibly a truss/light bar from entrance18 at
  an unexpected scale/position).
- 2K19, not 2K26. 2K26 arenas are a follow-up (gm_construct.cak first)
  once disk allows. The arena bowl is one piece of the full 2K arena
  sweep (entrance staging, Titantron, ring skirts/aprons, announce tables,
  lighting rigs, jumbotrons, arena props) — see the real-crowd-arena lane.
