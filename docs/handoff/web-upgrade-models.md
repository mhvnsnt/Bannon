# Web-upgrade — MODELS lane (workstream 1)

Status: COMPLETE — code complete, verified, committed on `muse/web-upgrade-models`.
Branch: `muse/web-upgrade-models` (off `muse/web-upgrade` @ `1c72d11c`, the ropes-merge head — NOT the brief's `4404c360`; the base moved during this lane, see below).
Owner of this file: MODELS lane. Coordinator consolidates into `docs/HANDOFF_CURRENT_WORK.md`.

## What this lane did

Wired the imported GLB models as the default roster/appearance for the live web
engine (`BANNON_v150.html` + `BANNON_v150.src.html`, same edits in both), built
the multi-source roster data model, and auto-rigged the four Numbered on CPU.

### Canonical data — `src/data/model_sources.json` (+ `src/data/model_sources.ts`)

One hand-written source of truth: **34 characters, 76 model sources (55 rigged,
21 static), 33 defaults**. Per character: key, name, canon_name (null until Mars
approves one), bio, numerology, astrology (null everywhere — no data in my
sources, nothing invented), faction, archetype, status, target_height_m +
source, model_sources[] keyed by source game, default_model, 4 attire slots
(ring1/entrance1/ring2/entrance2), parts[], legacy_default.

- Canon cast (12): Cain Elias, Edwin Kennedy, Jager, Master Sensei, Pablo,
  Tarzanian Devil, Titan, Wreck Patterson, Kiko Tanaka, Cyborg Stick-Up,
  Vain Abel, Buffalo Bill. Bios/labels/factions/archetypes are verbatim from
  the engine's existing `_addChar`/`CHAR_META` entries where they exist
  (a first draft invented four bios — caught and fixed against the engine).
- Roster candidates (18): Pantera, Yukihyō, King Tyrant, Star, Kronos,
  Theory, Awa Pop, Kinpo, Michiko, Bruno, Doc Frank, Kevin, Cornerstone,
  Purple Rain, Scimitar, Silvertongue, Skull, Zui. **PROPOSALS ONLY** —
  status `candidate`, canon_name null, faction `Roster Candidate`, bios start
  with `PROPOSAL — not canon until Mars approves.`
- The Numbered (4): Perk Spangled, Stone Core, O. Godd Damme, Wildebeest.
  Names + numerology are Mars-approved (2026-11-18,
  `canon/godwithin/numbered_roster.md`). Source game No Mercy.
- Target heights: canon cast from the import log (sourced references);
  candidates from WH band midpoints, labeled proposals; Numbered from billed
  heights of their real-life counterparts, labeled proposals. Scale =
  target / measured (import-log rule); the engine measures each GLB at bind
  time, so the scale field is informational.

### Engine edits (generated — `tools/models/gen_model_wiring.py`)

All six edits are applied identically to both HTML files by the generator,
which reads `model_sources.json` (no hand transcription). Idempotent:
re-running reports "already applied" and changes nothing.

1. `CHAR_MODEL_DEFAULTS`: 9 canon defaults changed to imported rigged GLBs
   (Cain a1, Edwin a2, Jager a1, Master Sensei a1, Pablo a1, Tarzanian a1,
   Titan a1, Wreck a1, Stick-Up a1); 24 new defaults (Kiko a2, Vain Abel a1,
   Buffalo Bill a3, 17 candidates, 4 Numbered). **Theory gets NO default**:
   all four of her imported attires are unrigged statics — a static default
   would freeze her in-ring. She fights as the procedural body until one of
   her attires is rigged.
2. `MODEL_LIBRARY`: 76 rows (every imported model), statics labeled
   `(static — display only)`. Each row carries `charKey`, which is what
   `scripts/model_wiring_audit.cjs` accepts as a registry entry for the new
   characters.
3. `CHAR_ALT_MODELS`: rigged non-default attires added by 2K slot, plus the
   9 replaced legacy defaults kept as selectable `*_legacy` attires (never
   deleted). Statics are NEVER added here — an alt is an in-ring attire.
4. `BONE_MAP_EXACT`: added `'Chest'` to the Spine2 row — Pantera's 22-joint
   WH rig names its chest bone `Chest`; without this the spine chain misses
   a joint. Safe: only WH 22-joint rigs use a `Chest` bone.
5. Bind-height hook (one line): `let s=1.78/hgt` →
   `let s=((window.__targetHeightFor?window.__targetHeightFor(side):0)||1.78)/hgt`.
   Each character now binds at its target height; 1.78 m remains the default
   when no target is recorded. **Caveat: the physics skeleton stays fixed
   scale**, so a much taller/shorter visual body may show slight
   grip-position mismatch vs the physics body.
6. End brick `BANNON_MODEL_SOURCES` (before `</html>` in both files):
   `window.BANNON_MODEL_SOURCES` (full roster data), `window.CHAR_TARGET_HEIGHT`,
   `window.__targetHeightFor(side)`, `window.BANNON_PARTS` API (part slots
   head/hair/face/torso/arms/legs/hands/feet/attire_top/attire_bottom/accessory;
   only Pantera's tail exists in-repo today — parts land from the full-pull
   lane), and runtime registration of the 22 new characters in CHAR_META /
   CHAR_ATTIRE / CHAR_HAIR / CHAR_BODY / MOVESET_DB / ROSTER_SPEC, replicating
   `_addChar` (block-scoped inside a `try{}`, not callable from a later
   brick). Archetype stats are a verbatim copy of the engine's `_ARCH_STATS`
   table. New characters get `canon:false` (candidates are proposals;
   Numbered are game-only, not book canon) — the select screen labels them
   by faction instead.

Meshopt: already done before this lane — `assets/vendor/meshopt_decoder.js`
is vendored and the engine patches every GLTFLoader with `setMeshoptDecoder`.
This lane's job was verification (a meshopt Tripo GLB loads — see below), not
vendoring.

### Roster JSONs — `roster.json` + `src/data/roster.json`

Patched by `tools/models/patch_roster.py`: 32 → 59 entries in both files.
The 7 pre-existing entries (titan, cain_elias, stick_up + 4 Numbered) got
model fields only — every existing field untouched. The 27 new entries carry
stats DERIVED from the engine's `_ARCH_STATS` archetype table (hp=maxHp*100,
speed=speedMultiplier*100, strength=powerMultiplier*100; poise 85 neutral;
physicsScale=target/1.88; payback "None"; dna `{KEY}_V1`), recorded in each
entry's `stats_source` field. The 2K `attires` array keeps its color-scheme
shape; model attires live in `model_attires` so the two never collide.

### The four Numbered — CPU auto-rig DONE, usable quality

Source dropins (`assets/models/dropins/`): 22 separate texture-named meshes
each, ~2,364 verts, no skins, no animations, 90° X node rotation, ~0.177 raw
units tall.

- **Attempt 1 — Blender automatic weights (heat diffusion): FAILED, proven
  unusable.** Unwelded mesh: 2364/2364 zero-weight verts ("Bone Heat
  Weighting: failed to find solution"). Welded mesh got weights but the pose
  test showed catastrophic smearing (shin rotation dragged a sheet of torso;
  limbs touch torso, thighs touch each other, heat bleeds everywhere).
- **Attempt 2 — rigid part assignment: SUCCEEDED.** Each of the 22 meshes
  assigned 100% to its nearest bone segment (deterministic, by centroid,
  spine-first tie-break); weld merges coincident verts (2364 → 404–431)
  without changing any triangle. This is the source game's own rigging model
  (No Mercy models are rigid segments) and matches the engine's GORO path.
  Pose test (forearm −100°, leg +100°, arm −50°, spine 15°) viewed for ALL
  FOUR: clean articulation, no smearing, no stretching, no detached chunks;
  small gaps at elbow/knee at extreme bends (authentic N64 rigid-segment
  look). Rest renders identical to originals. Left/right verified correct.

Outputs (committed as `assets/models/<NAME>_rigged.glb`): 22 Mixamo-named
joints, 1 skin, 1 mesh with 22 primitives, JOINTS_0 + WEIGHTS_0, all weights
exactly 1.0. Rig script: `tools/models/rig_numbered.py` (documents both
attempts). Honest quality statement: rigid-segment rig, usable for in-ring
wrestling, not as smooth as UniRig's learned skinning (no soft joint
deformation). UniRig remains the documented upgrade path (needs GPU).
Note: the Blender pose-test renders were viewed on 2026-11-19 but the PNG
files lived in `/tmp` and were lost in a runtime restart (`/tmp` wipe) the
same day — the verdict above is from the viewed renders, the files are no
longer on disk. The skinqa gate below re-proves the same rigs numerically.

## Verification performed

- **Node syntax**: every inline `<script>` block of both edited files passes
  `node --check` (219 blocks in `BANNON_v150.html`, 211 in `.src.html`,
  0 failures). The first syntax run caught a real bug (missing comma after
  the last `CHAR_ALT_MODELS` row) and the generator fix for it; a second
  bug (a `\s*` in a row regex eating a following comment line) was caught by
  diff review — both fixed in the generator, both files re-generated clean.
- **Diff review**: vs the new base, each HTML file shows exactly 18 removed /
  216 added lines — 7 extended alt rows, 9 changed default rows, 1 bonemap
  line, 1 bind line, plus 76 library rows, 24 new defaults, 9 new alt rows,
  and the ~90-line brick. No other file content touched.
- **Phantom check**: all 86 GLB paths referenced by the new wiring exist in
  the base tree except exactly the 4 new rigged files this lane adds. Zero
  unexpected missing.
- **Headless harness** (`tools/harness/models_verify.cjs`): boots the game
  in headless Chromium and runs one fight per sampled character, checking
  loads / bound height vs target (±12%) / bone+skinned counts vs expected
  rig status / retarget-map coverage (mapped joints ≥10 for rigged, 0 for
  static — a mapped bone is driven by the physics skeleton every frame).
  Sample: Cain a1 (meshopt Tripo), Titan a1 (AshLane 0.98 m), Pantera a2
  (22-joint rig, via attire slot), Theory a1 (static), Perk Spangled
  (rigged Numbered). **Final run (2026-11-19, run 7): 4/5 PASS.**
  - CAIN_ELIAS PASS — loads, 2.129 m vs 2.03 target (ratio 1.049), 50
    bones, 1 skinned, 19 mapped (shoulders/elbows/hands/knees/feet/
    spineMid/chest/head). The meshopt+quantized Tripo path works.
  - TITAN PASS — loads, 2.00 m exact (ratio 1.0), 104 bones, 1 skinned,
    31 mapped.
  - PANTERA FAIL (height only) — loads, 22 bones, 1 skinned, 18 mapped
    including `chest` (the BONE_MAP_EXACT `Chest` fix is PROVEN — the
    22-joint rig's chest bone maps), but binds at 2.174 m vs 1.93 target
    (ratio 1.126). Cause is the sculpt system, not the bind — see
    "Findings for other lanes" below. Reproduced identically in two runs.
  - THEORY PASS — loads, 1.70 m exact, 0 bones/skinned/mapped, as
    expected for a static. (No default — she still fights procedural;
    the harness bound her via `assignCharModel` to prove the file loads
    and scales.)
  - PERK_SPANGLED PASS — loads, 1.803 m vs 1.83 target (ratio 0.985),
    22 bones, 22 skinned, 19 mapped incl. chest/spineMid/head. The CPU
    rigid-part rig drives fully in-ring.
  - **Cain measurement fix (in the harness):** an early run measured Cain
    at 69,772 m. That is NOT a giant model — it is three r128's
    `computeBoundingBox()` reading raw int16 values for normalized
    interleaved attributes (meshopt-quantized POSITION). The loader's own
    box is correct (accessor min/max × 1/32767 → 2.0 m) and the GPU
    renders correctly, but BANNON_SCULPT recomputes the box at bind and
    poisons the cache to ±32767. The harness now scans the position
    attribute with manual denormalization (÷32767 for normalized Int16,
    etc.) and transforms the 8 local-box corners by matrixWorld — the
    2.129 m above is the true visible height. The same fix is what the
    engine's own `_meshH` cross-check needs if it ever recomputes a box.
- **skinqa** (`tools/model_diag/skinqa.cjs`) on the 4 rigged outputs:
  **4/4 PASS** (2026-11-19). p50/p95/max residual all exactly 0.0 (100%
  single-bone weights ride their bone exactly — zero smear by
  construction), 22 joints each, all four key limb bones found
  (lArm/rArm/spine/lLeg). Caveats: skinqa tests only the FIRST skinned
  mesh per file (167–175 verts sampled — one of 22 parts; all parts share
  the same rigid scheme, and the full-rig articulation was verified by the
  Blender pose renders + the harness mappedJoints above). `handMoved: 0`
  in every result is a skinqa script bug, not a rig problem: it reads the
  hand position AFTER the pose rotations are set both times, so it is
  always 0 for any model.
- **Model-wiring audit** (`scripts/model_wiring_audit.cjs --gate`):
  **PASS, exit 0** (2026-11-19), baseline and post-edit. 0 phantoms,
  0 unreachable. Defaults 28 → 52 (+24 new, 9 changed URLs); Theory
  correctly absent from defaults. 91 of 143 characters have no model
  wired (procedural by design, pre-existing).
- **gitleaks** (8.21.2) on the changed/new text files: 52 findings, ALL
  pre-existing `generic-api-key` in the two HTML files — base-vs-edited
  sets identical (0 only-in-edited). 0 new findings from this lane.

## Environment notes (for the next lane that needs headless Chromium)

- `/opt/meta-chromium/chrome` (Hatch CVM build) will NOT start without a
  WebGL domain policy: pass
  `--hatch-webgl-allowed-domains-file=<file> --hatch-webgl-allowed-domains-sha256=<sha256>`
  where the file contains `hatch-webgl-all-origins-v1` + newline (validated
  via `--hatch-validate-webgl-allowed-domains --version`). `models_verify.cjs`
  writes this policy itself. `tools/harness/harness_lib.cjs` gained a
  `BANNON_CHROMIUM_ARGS` env passthrough (backwards-compatible) for it, plus
  a `BANNON_NO_VIDEO=1` opt-out (video recording needs the Playwright ffmpeg
  binary, not installed here).
- The Hatch build ALSO blocks `http://127.0.0.1` navigation
  (`ERR_BLOCKED_BY_LOCAL_NETWORK_ACCESS_CHECKS`); `--disable-features=
  LocalNetworkAccessChecks` does not lift it. The harness therefore runs on
  stock Playwright Chromium (`playwright install chromium`), pointed at via
  `BANNON_CHROMIUM`.

## Findings for other lanes (engine work, NOT this lane's scope)

- **BANNON_SCULPT stretches Pantera a2 +15% at bind (Pantera harness FAIL).**
  Proven by three diags (2026-11-19): the bind is CORRECT (fitScale
  1.0221 = 1.93 / (1.60 m bone span × 1.18)); the mesh is 1.85 m at load
  (loader box) but 2.127 m at bind (geoBox), so the bound height is
  2.127 × 1.0221 = 2.174 m. The stretch is BANNON_SCULPT's vertex morph,
  driven by the engine-assigned DNA `shape` (Pantera: height 1.02, chest
  1.06, shoulders 1.16, thighs 1.04, waist 0.86 — this lane's brick sets
  NO shape values; the engine assigns them at registration). The sculpt's
  `size` (uniform-about-joint) scaling pushes head-region vertices up.
  Titan is unaffected despite a MORE extreme shape (chest 1.35, shoulders
  1.4, height 1.1): its 52-joint rig maps only 2 sculpt regions
  (hips, chest) vs Pantera's 22-joint rig mapping all 12 — so the sculpt
  barely touches Titan's vertices. The sculpt's effect is therefore
  rig-dependent and it does not preserve bind height. Fix belongs in the
  sculpt/DNA system (e.g. normalize the morphed mesh back to pre-sculpt
  height, make `size` girth-only, or measure height after the sculpt).
  The tolerance was NOT widened to hide this.
- **BANNON_SCULPT poisons bounding boxes of quantized (meshopt) GLBs.**
  Its apply() calls three r128 `computeBoundingBox()`, which reads raw
  int16 values for normalized interleaved attributes (see the Cain note
  above) — the cached box becomes ±32767. The visible body is unaffected
  (GPU normalizes; the sculpt's meter-scale offsets are negligible at
  raw-int scale, so the sculpt is also a visual no-op on quantized
  meshes), but any later Box3 consumer gets nonsense. The sculpt needs a
  denormalization-aware vertex path for quantized meshes.
- **skinqa `handMoved` is always 0** (script bug — it reads the hand
  position after the pose rotations are set both times). Harmless to the
  verdict (which uses p95 + limb coverage), but the metric is vacuous.

## Discrepancies found (for the coordinator — NOT changed by this lane)

- The base branch moved during this lane: brief said `4404c360`, but
  `muse/web-upgrade` now sits at `1c72d11c` (ropes merge: Rapier ropes +
  real ring GLB). This lane rebased its work onto `1c72d11c`; the generator
  is content-anchored so the re-application was mechanical.
- The import log groups Titan, Wreck Patterson and Master Sensei under the
  canon book cast, but the engine flags all three `canon:false`. This lane
  recorded the engine flag in `model_sources.json` (`engine_canon`) and did
  NOT change it — the canon call belongs to Mars/the coordinator.
- `BANNON_v150.src.html` is an older snapshot: its pre-existing default URLs
  and alt URLs use older filenames (e.g. `CAIN_ELIAS_gear.glb` vs
  `CAIN_ELIAS_gear_repaired.glb`). The legacy alts added to both files point
  at the `.html`'s legacy defaults (the current canonical files); the
  `.src.html`-only old files remain on disk, unreferenced by the new rows.
- `CHAR_MODEL_DEFAULTS` already had duplicate keys (JAGER, MAIME — last row
  wins). This lane replaced only the effective (last) row per changed key
  and left shadowed duplicates untouched.

## Files changed (this branch)

- `BANNON_v150.html`, `BANNON_v150.src.html` (generated wiring, see above)
- `src/data/model_sources.json` (new), `src/data/model_sources.ts` (new)
- `roster.json`, `src/data/roster.json` (59 entries each)
- `tools/models/gen_model_wiring.py` (new), `tools/models/patch_roster.py` (new),
  `tools/models/rig_numbered.py` (new)
- `tools/harness/models_verify.cjs` (new),
  `tools/harness/harness_lib.cjs` (2 small env-driven additions)
- `assets/models/PERK_SPANGLED_rigged.glb`,
  `assets/models/STONE_CORE_rigged.glb`,
  `assets/models/O_GODD_DAMME_rigged.glb`,
  `assets/models/WILDEBEEST_rigged.glb` (new)
- `docs/handoff/web-upgrade-models.md` (this file)
