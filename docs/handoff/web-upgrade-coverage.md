# Web-upgrade coverage lane — handoff

Branch: `muse/web-upgrade-coverage` (base: `muse/web-upgrade`). PR: [#157](https://github.com/mhvnsnt/Bannon/pull/157) (commit `208b9ecc`, opened 2026-11-20 ~06:55 UTC; NOT merged — Mars reviews first).
Lane: MODEL COVERAGE for the 11 original cast + real portraits + select-screen
visual pass. Successor lane — the previous lane agent was killed by a runtime
restart (03:33 UTC 2026-11-20, "restart drain", the second such kill that
night) mid-build on ZEPHYR. Its uncommitted work was preserved and is the
basis of this lane; the corrections below are the successor's verified
findings. Nothing was rewritten from scratch.

## 1. Locate table (STEP 1 — DONE, verified 2026-11-19/20)

Searched: Bannon `assets/models/` (510 files, `git ls-tree` on HEAD) +
`assets/characters/` (30 dirs) + `models/` + western-heart GitHub
(`git/trees` recursive, truncated at 60,339 entries, + `/roster` contents
listing of all 98 dirs) + workspace-wide `*.glb` name search (maxdepth 6).
Heights probed from POSITION accessor min/max; rig = skin/joint census.

| Character | Real GLB? | Where | Rigged? | Height | Verdict |
|---|---|---|---|---|---|
| BANNON | YES | `assets/models/BANNON_rigged.glb` (default) + `BANNON_repaired`, `BANNON_muscular_skinned`, `BANNON_muscular_rig28` (rigged) + `BANNON_muscular`, `BANNON_muscular_rigready`, `BANNON` (static) | 58-joint Mixamo-style | 1.88 / 1.849 / 1.0 | WIRE (legacy) |
| VIPER | YES | `assets/models/VIPER.glb` | 58-joint | 1.799 | WIRE (legacy) |
| KAGE | NO | Only reference PNGs (`assets/reference/agent_fighters/KAGE.png`); no GLB in Bannon, western-heart (no `bf-kage`), or workspace | — | target 1.88 (ROSTER_SPEC 1.00 x 1.88) | BUILD |
| BRUTUS | YES | `assets/models/BRUTUS_repaired.glb` (default) + `BRUTUS.glb` | 58-joint | 1.878 | WIRE (legacy) |
| ZEPHYR | NO | Only reference PNGs; no GLB anywhere | — | target 1.80 (ROSTER_SPEC 0.96 x 1.88) | BUILD |
| MORTUS | NO | Only reference PNGs; no GLB anywhere | — | target 1.97 (ROSTER_SPEC 1.05 x 1.88) | BUILD |
| GOLEM | NO | Only reference PNGs; no GLB anywhere | — | target 2.22 (ROSTER_SPEC 1.18 x 1.88) | BUILD |
| RONIN | NO | Only reference PNGs; no GLB anywhere | — | target 1.88 (ROSTER_SPEC 1.00 x 1.88) | BUILD |
| TITAN | YES | Models lane default `assets/characters/titan/titan_attire01.glb` + legacy `assets/models/TITAN*.glb` (6 files, incl. v2) | 58-joint | 1.999 / 1.998 | WIRE legacy as attires |
| CAIN_ELIAS | YES | Models lane (assets/characters + `assets/models/CAIN_ELIAS_*.glb` x8) | 58-joint | 1.849 / 1.899 | Already wired |
| ATLAS_VANCE | NO | No GLB anywhere (Bannon tree, western-heart roster, workspace). MAIME is NOT his model (see correction below) | — | target 1.88 (proposal 1.00 x 1.88; not in ROSTER_SPEC) | BUILD (6th) |

Machine-readable copy: `docs/handoff/web-upgrade-coverage-locate.json`.

### Corrections to the previous lane's assumptions (successor-verified)

1. **MAIME is NOT Atlas Vance.** The previous lane's `patch_model_sources.py`
   wired `MAIME*.glb` as ATLAS_VANCE on a "western-heart canon package
   (2026-10-22) Book 3 alias" claim. That claim is WRONG: Book 3's own text
   (in this repo) defines Maime as "the voice of self-suppression, doubt, and
   monstrous aggression ... within Bannon" — Bannon's alter-ego — and the
   engine's MODEL_LIBRARY already banks MAIME under `charKey:'MAIME'`
   (`BANNON_v150.html:16276-16277`). Western-heart's roster has `bf-maime`
   and no `bf-atlas*`. ATLAS_VANCE is therefore genuinely model-less and is
   built as a 6th parts-mix (Rhino donor + CAW 13EF flat-top).
2. **VIPER's western-heart attire does not exist.** The previous lane wired
   `assets/characters/viper/viper_attire02.glb` (game 'western-heart'). The
   path is absent from Bannon HEAD (no `viper/` dir under
   `assets/characters/`) AND western-heart's `bf-viper` has only `attire1`.
   Dropped from the patch so the wiring never points at a missing file.
3. **Kurt Angle's face texture is 64x32 landscape**, a different UV layout
   from the CAW heads (32x64 portrait) — the face identifier picked a
   side-of-head texture for him. ATLAS_VANCE's donor was switched to Rhino
   (face+hair both 32x64, identify cleanly). Angle/Austin/RVD are bald
   (no hair image); `build_originals.py` now handles `hair_image: None`
   (previously it KeyError'd and its top-2 fallback would have deleted a
   neck/shoulder mesh).

## 2. Builds (STEP 3)

Method (previous lane's pipeline, kept): No Mercy donor GLB + No Mercy CAW
head OBJ, donor textures repainted per character (skin shift, attire
recolor, logo/text removal), CAW head scaled/placed on the neck, then the
models lane's `rig_numbered.py` flow verbatim (rigid part assignment, join,
weld, recenter, 22-joint Mixamo armature, pose test renders, rigged GLB
export). Blender 4.0.2 at `~/workspace/bin/blender-4.0.2-linux-x64/blender`.

| Character | Donor | CAW head | Output | Status |
|---|---|---|---|---|
| KAGE | Triple H | 13E9 short/cleancut | `assets/models/KAGE_rigged.glb` | DONE (196,828 B, 22 bones; rebuilt after the face fix below) |
| ZEPHYR | Shawn Michaels | 13ED afro | `assets/models/ZEPHYR_rigged.glb` | DONE (199,596 B, 22 bones, 0 zero-weight verts) |
| MORTUS | Scott Hall | 13EB rounded (+ skull paint) | `assets/models/MORTUS_rigged.glb` | DONE (194,340 B, 22 bones; rebuilt after the 13EE fix below) |
| GOLEM | Kevin Nash | 13F0 short/cleancut (+ stone) | `assets/models/GOLEM_rigged.glb` | DONE (188,808 B, 22 bones) |
| RONIN | The Rock | 13EC long/dreads | `assets/models/RONIN_rigged.glb` | DONE (199,000 B, 22 bones) |
| ATLAS_VANCE | Rhino | 13EF flat-top (surveyed) | `assets/models/ATLAS_VANCE_rigged.glb` | DONE (197,168 B, 22 bones; rebuilt after the "R" fix below) |

Texture prep: `tools/models/prep_original_textures.py` (donor GLBs in
`~/workspace/wrestling-game-coverage/models/wwf-no-mercy/`, CAW OBJs in
`~/workspace/no-mercy-reextract/full-rom/extracted/models/face/`).
Intermediate textures live in `texbuild/` (workdir scratch, NOT committed —
`/tmp` was wiped by the restart that killed the previous lane, so
intermediates must live in the workdir from now on).

### Successor fixes to the build pipeline

1. **Face repaint** (`repaint_face`): the previous build's face rendered as
   huge dark eye blobs (HBK's heavy eyeshadow, front AND back — the CAW
   head's back samples the same texture V band). Added eye-band detection +
   soften (shrink edges, lighten core), skin renormalization (the raw shift
   came out pale vs the body), and afro temple extension (black down the
   sides to the eye line — the afro is a puff, not a cap).
2. **Back-of-head filler** (`build_originals.py`): the CAW head is a FRONT
   MASK (13ED: 46 faces, no +Y normals) — from behind you see the inside of
   the face (mirrored eyes). A low-poly sphere in the sampled hair colour
   now closes the back, tucked well back (+0.30 depth, shallow Y radius) so
   it cannot poke through the cheeks/forehead (first attempt at +0.12 did —
   black blob over the face, caught in the rest_front render).
3. **Bald-donor handling**: see correction 3 above.
4. **Face renormalization, round 2** (`repaint_face`): the first build's
   KAGE face came out near-blank (eyes washed out) — the fixed
   mean-less-than-90 feature threshold mis-fired on Triple H's light-brown
   eyes. The threshold is now RELATIVE (anything under 75% of cheek mean),
   and the side-strand width went 12% -> 16% (CAW temples sample out to
   U 0.14; 12% left a dark sideburn strip on KAGE's jaw). KAGE rebuilt;
   the face now reads (defined eyes, clean jaw).
5. **MORTUS head swap 13EE -> 13EB**: 13EE ("shocked") is H/W 1.94 — a tall
   hair column that scaled into a black box with the skull face crushed at
   the bottom (proven by the first MORTUS build's renders). 13EB is
   normal-proportioned (H/W ~1.56); the skull paint reads on it. MORTUS
   rebuilt.
6. **ATLAS_VANCE "R" removal**: Rhino's singlet carries a big "R" on the
   back (visible in the first build's rest_back render). Chest textures 8
   and 11 are now `solid_tex` (flat slate, logo removed) — same mechanism
   as ZEPHYR's HBK-heart wristbands and RONIN's Brahma-bull elbow pads.
   ATLAS rebuilt; the back is a plain dark singlet. (His face is softer
   than KAGE's — Rhino's No Mercy face texture is low-contrast to begin
   with. It reads as a face at match distance; accepted.)
7. **Known minor artifacts** (accepted, N64 fidelity): the CAW mask's flat
   top corners read as two small "horns" from behind on short-hair heads
   (the round filler cannot cover square corners); the left upper arm looks
   slightly detached at the shoulder in the twist pose (rigid-part rigging,
   same characteristic as the Numbered models).

### Donor survey (previous lane, renders in `visuals/donors/`)

10 No Mercy donors rendered (Kevin Nash, Kurt Angle, Rhino, RVD, Scott Hall,
Shawn Michaels x2, Stephanie McMahon, Steve Austin, The Rock x3 incl. bald,
Triple H) + CAW pool models 13E9/13EC/13ED/13EE + `caw13ED_nashface` (proves
the CAW head UVs match the AKI face layout). Successor surveyed 6 more CAW
heads for ATLAS_VANCE (13E8/13EA/13EB/13EF/13F1/13F2, `caw_survey_sheet.png`):
picked 13EF (strong jaw, flat top — right for the engine's BUZZ cut).

## 3. Wiring (STEP 2 — DONE, verified 2026-11-20 ~05:10 UTC)

- `tools/models/patch_model_sources.py` — added the 9 originals to
  `src/data/model_sources.json` (status `'original'`), TITAN's three legacy
  GLBs as back-of-line attires (ring2 Legacy, entrance2 Legacy White Mask).
  Built-model heights measured from the built GLBs at patch time (all
  ~0.173 m raw; scales 10.4–12.8 to reach targets). Result: 43 characters
  (34 + 9), all 11 originals present. Dry-run first, then applied.
- `tools/models/gen_model_wiring.py` — inserted 6 original default rows
  (KAGE, ZEPHYR, MORTUS, GOLEM, RONIN, ATLAS_VANCE) into
  `CHAR_MODEL_DEFAULTS` + 15 library rows (engine) / 12 (src) + 1 alts row
  (BANNON += 3 entries) + replaced the `BANNON_MODEL_SOURCES` brick, in
  BOTH engine files. (BANNON/VIPER/BRUTUS defaults already existed.)
- `tools/models/patch_roster.py` — `roster.json` + `src/data/roster.json`:
  59 entries, 43 updated, 0 added; TITAN's stale derived fields
  overwritten from canonical `model_sources.json`. All 11 originals carry
  `model_sources` + `default_model` + `model_attires` (ATLAS_VANCE entry
  verified: default `ATLAS_VANCE_rigged.glb`, scale 10.867).
- `src/data/model_sources.ts` — `RosterStatus` gains `'original'`.
- Wiring verification: defaults rows grepped in both engine files
  (KAGE/ZEPHYR/MORTUS/GOLEM/RONIN/ATLAS_VANCE at `BANNON_v150.html:16816+`,
  3 references each per file); spawn checks + harness in §6.

## 4. Portraits + select screen (STEP 4 — DONE)

**Baked portraits** (`tools/models/render_portraits.py`, new): renders
head-and-shoulders 300x360 transparent PNGs from the 11 originals' default
GLBs into `assets/portraits/<KEY>.png` (3-point lighting: warm key, cool
fill, warm rim + dim world ambient; camera at 1.90 m aiming at 1.45 m so
the whole head fits with shoulders below). Two portrait sources differ
from the in-match defaults because Blender 4.0.2 cannot import meshopt
GLBs: BANNON uses `BANNON_repaired.glb` (same Tripo body as the rigged
default, unrigged) and CAIN_ELIAS uses `cain_elias_attire03.glb` (same
character's ring gear; attire01 is meshopt). The in-match defaults are
unchanged — only the still comes from the twin file.

Portrait-renderer pitfalls found the hard way (documented in the script):
- Blender's glTF importer creates a unit Icosphere (42 verts, 0 materials)
  as the shared custom bone shape for skinned armatures. It is NOT in the
  GLB file, but it pollutes the bbox (2 m across) — the first portrait run
  shrank all six built models to dots. The script deletes every
  material-less mesh after import. (Heights then read true: BANNON 1.880,
  VIPER 1.799, BRUTUS 1.878, built 0.173–0.174, TITAN/CAIN 0.98.)
- The five legacy sources face +X in Blender; the six built models face
  -Y. The camera orbits to the model's front instead of rotating the model
  (the importer bakes the axis conversion into the mesh data, so object
  rotation does not turn them — proven by a no-op -90 deg attempt).
- The in-game GLB portrait framing (aim topY*0.72 from topY*0.95) slices
  the top of the head off; the baked framing aims higher and stands
  further back.

**Select-screen wiring** (all three files: `index.html`,
`BANNON_v150.html`, `BANNON_v150.src.html` — engine and src blocks verified
identical before editing):
- `window.CHAR_PORTRAIT_IMAGE` map (11 keys -> `assets/portraits/*.png`)
  next to `CHAR_PORTRAIT_MODEL`.
- `BANNON_PORTRAITS.get()` returns the baked portrait immediately for
  mapped keys — no egg-head bust flash, no GLB download wait, and (in the
  sync `index.html` version) no GLB enqueue that could overwrite the
  better-lit baked still.
- `prioritise()` (async version) skips mapped keys so the pump never
  spends a frame on them.
- Portrait `init()` lighting: added a warm rim light + ambient 0.75 -> 0.9
  (improves the live GLB portraits for non-originals too).
- The live GLB portrait pipeline is untouched for everyone else; the baked
  map is additive only. No match-UI text was touched (presentation
  standard: read, not applicable to this change — no new fixed-position
  text elements).

## 5. Files changed (this branch, vs `muse/web-upgrade`)

New (committed):
- `assets/models/{KAGE,ZEPHYR,MORTUS,GOLEM,RONIN,ATLAS_VANCE}_rigged.glb`
  (6 built models)
- `assets/portraits/{BANNON,VIPER,KAGE,BRUTUS,ZEPHYR,MORTUS,TITAN,GOLEM,RONIN,CAIN_ELIAS,ATLAS_VANCE}.png`
  (11 baked portraits)
- `tools/models/{build_originals,prep_original_textures,patch_model_sources,survey_caw,render_portraits}.py`
  (build + prep + patch + CAW survey + portrait renderer)
- `docs/handoff/web-upgrade-coverage.md` (this file) +
  `docs/handoff/web-upgrade-coverage-locate.json`
- `visuals/donors/` + `visuals/built/` (donor survey renders, per-model
  build renders, face-compare + portrait contact sheets)

Modified:
- `BANNON_v150.html`, `BANNON_v150.src.html` (model defaults/library/alts/
  brick + portrait map/guards/lighting)
- `index.html` (portrait map/guards/lighting only)
- `src/data/model_sources.json` (9 originals + TITAN legacy attires),
  `src/data/model_sources.ts` (`'original'` status)
- `roster.json`, `src/data/roster.json` (43 entries updated)
- `tools/models/gen_model_wiring.py`, `tools/models/patch_roster.py`
  (coverage-lane insertion + ATLAS_VANCE colors + stale-field overwrite)

NOT committed (workdir scratch): `texbuild/` (repainted textures + build
logs — regenerable with `prep_original_textures.py`).

## 6. Verification

- (b) Syntax sweep: `node --check` on every inline `<script>` block —
  BANNON_v150.html 222 blocks, 0 failures; BANNON_v150.src.html 214 blocks,
  0 failures; index.html 200 blocks, 0 failures. (Run after the STEP 4
  edits, 2026-11-20 ~05:40 UTC.)
- (a) Per-character spawn checks (`models_verify.cjs --cases` all 11):
  9/11 passed on the first run; CAIN_ELIAS ("model never bound") and
  ZEPHYR ("model failed to load") failed once, then BOTH PASSED on retry
  (2/2) — flaky load timing on a heavily loaded box, not a content defect
  (ZEPHYR's GLB was validated structurally: header/size/JSON all clean,
  twin counts to passing KAGE). Final: **11/11 PASS** — heights
  0.948–1.049x target (bar 0.88–1.12), mapped 19 joints each (bar >= 10).
  Built models: 22 bones, height_ratio 0.986 each. BANNON 0.99, VIPER
  0.948, BRUTUS 0.989, TITAN 1.00, CAIN_ELIAS 1.049.
- (c) `tools/harness/models_verify.cjs` default 5-sample: **5/5 passed**
  (CAIN_ELIAS meshopt, TITAN AshLane, PANTERA 22-joint, THEORY static,
  PERK_SPANGLED Numbered) — no regressions from this lane.
- (d) Visual proof frames (all viewed by the lane agent, LOOK-CHECK):
  per-model rest_front / head / rest_back / pose renders in
  `visuals/built/<CHAR>_*.png`; face-compare `visuals/built/faces_compare6.png`;
  portrait contact sheet `visuals/built/portraits_sheet.png`; in-game
  captures in `visuals/ingame/` (via `tools/harness/capture_coverage.cjs`):
  `select_originals.png` (all 11 cards show real baked portraits, P1/P2
  plates filled), `select_plates.png` (BANNON vs KAGE plates + 3D stage
  preview of both real models; MODEL row reads "No Mercy + CAW parts-mix,
  CPU-rigged"), `match_m1_early/late.png` (BANNON 1.86 m vs KAGE 1.85 m,
  real GLBs, clean HUD, no centre-screen text), `match_m2_early/late.png`
  (ZEPHYR 1.77 m vs MORTUS 1.94 m, both built models). Live portrait
  check in the running game: **11/11 cards BAKED**.

## 7. Open questions / follow-ups for Mars

- ATLAS_VANCE's model is a parts-mix: if Mars knows a real Atlas Vance
  model, it replaces the Rhino build.
- The built models are N64-fidelity (low-poly, 32x64 face textures) — the
  intended look for the parts-mix tier, not Tripo quality. The LOOK-CHECK
  verdict per model is in the final report.

## 8. Workdir damage + disk quota (2026-11-20, READ BEFORE COMMITTING)

The box enforces a btrfs subvolume quota on `/home/hatch` (df shows 48G
free on the volume; the quota is a separate, shared cap across all lanes).
EDQUOT ("Disk quota exceeded") hit repeatedly from ~03:45 UTC and went
persistent ~04:50 UTC, blocking ALL writes (including git index writes).
To restore writes the lane deleted HEAD-tracked files from the workdir
(all recoverable from HEAD — nothing uncommitted was deleted):

1. `assets/models/{crowd,face,props,mdickie_char,arena_props,dropins,anims,mdickie_bases}/`
   (~29M, 67 files) — marked skip-worktree, hidden from git status.
2. `assets/models/env/` (313 files, 200M) — deleted by ANOTHER lane or a
   runtime cleanup during the ~05:35 UTC service restart, NOT by this lane.
   Shows as `D` in git status (not skip-worktree — writes were dead, so the
   flag could not be set).
3. 55 unreferenced top-level `assets/models/*.glb` (64M) + 58 more
   top-level GLBs not needed for this lane's verification (147M) — show as
   `D` in git status.
4. `assets/characters/{pantera,theory}/` (138M, copied from the models
   lane's workdir for the harness 5-sample) — show as `D` in git status.

Total freed ~550M; writes recovered after step 4. KEPT: all 22 models GLBs
this lane's verification needs, `assets/characters/{cain_elias,titan}/`,
all 6 built GLBs, all 11 portraits, all scripts/docs/renders.

**Restore before committing** (needs ~550M of quota headroom):
`git update-index --no-skip-worktree` the 8 dirs from (1), then
`git checkout -- assets/models/ assets/characters/` (blobs are in the
local object store — no promisor fetch needed for the files that were
materialized). Verify with `git status --short` (no `D` lines) and
`git diff --no-renames --diff-filter=D` (empty) before ANY commit. If the
quota blocks the restore, the fallback is an explicit-`git add` commit
(deletions unstaged, never in the commit — verify with
`git diff --cached --diff-filter=D`, must be empty) and the restore becomes
post-commit cleanup; the branch itself stays clean either way. NEVER
`git add -A` / `git commit -a` from this tree.

**Restore DONE 2026-11-20 ~06:30 UTC**: skip-worktree flags cleared; the
`git checkout --` restore was killed mid-way (promisor fetch crawling at
~3 files/min) and replaced with a copy from
`~/workspace/bannon-upgrade/assets/models/` (same source as the original
materialization — env/ 313 files + all 9 subdirs + all 129 HEAD top-level
GLBs). `git status` after: 0 `D` lines, `git diff --diff-filter=D` empty,
`node_modules/` gitignored (rapier copy for the harness, not committed).
