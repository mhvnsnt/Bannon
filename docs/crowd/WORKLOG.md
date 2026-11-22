# WORKLOG — 2K crowd default lane (2026-11-20)

Workdir: `~/workspace/bannon-2k-crowd/` (resumed from the prior CROWD lane's
handoff — the v1.0.0 brick, harness, and evidence were already built; this
lane did NOT redo them).

## What was done

1. **Read the prior lane's work** (`HANDOFF.md`, brick v1.0.0, harness,
   playability PR #171's crowd-mode hook, engine crowd/ramp geometry in
   `BANNON_v150.html`).
2. **Found the ramp is at -Z, not +Z** (verified from `buildArenaStage`:
   `stageZ = -(HZ + 8.5)`; camera at +Z). Three bugs followed from the wrong
   assumption: the old crowd's corridor guarded +Z, the KayKit front row put
   two figures ON the ramp (a Skeleton_Rogue at x≈-0.94, z=-6 and a
   Skeleton_Minion at x≈0.55, z≈-6.2 — confirmed by re-running the slot
   generator in Node), and the v1.0 brick's bowl rotation (+90°) faced the
   stage gap at +Z.
3. **Brick v1.1.0** (`brick/BANNON_CROWD_2K.html`, 54,475 B, `node --check`
   clean):
   - 2K crowd is the DEFAULT in every arena (mode-based `detect2K()`; the
     arena-name gate is gone). KayKit is opt-in via crowd mode
     (`localStorage bannon_crowd_mode`, mirrored to `window.BANNON_CROWD_MODE`).
   - Layout fix: default rotY -90° (gap faces -Z); floor-seat corridor
     follows the stage direction (default -Z; arena lane -X); KayKit slots
     on the ramp moved out to x=±2.6 (brick-side, version-agnostic).
   - PR #171 alias: `window.BANNON_2K_CROWD.init(arenaGroup)` (the hook
     expects this name + method; the v1.0 brick exposed neither).
   - Arena-transform adoption: the ARENA lane never implemented
     `getBowlTransform`/`bowlObject`, so the brick now also finds the arena
     group by name (`BANNON_2K_<PRESET>`) and adopts its world matrix.
   - Crowd picker UI (play-menu tile + pause-menu button + overlay, same
     pattern as the UI themes picker; never during a live match).
4. **Harness updated** (`harness/standalone_template.html`,
   `harness/capture_standalone.cjs`): ramp at -Z + stage deck + tron,
   bowl rotation -90°, old-crowd corridor -Z, new `entrance` + `ramp`
   cameras, crowd-mode URL param, deterministic ramp checks
   (`__rampCheck` / `__oldRampCheck`), 13 shots (was 8).
5. **Unit tests in Node** (slot patch: 2 on ramp before → 0 after; rotation
   math: -90° → -Z, +90° → +Z, 0 → -X; corridor math both directions) — all
   pass.
6. **Standalone harness run** (v1.1.0 brick, real 2K19 bowl GLBs, Three
   r128, SwiftShader): 13 shots + `evidence/metrics.json`. Key numbers in
   `CROWD_SOURCE.md`. Ramp check: 0 fans on the ramp in every after shot
   (both the stageDir-based check AND the independent true--Z check).
7. **STAGEDIR BUG — caught by the harness, fixed before landing:** the
   first v1.1.0 harness run reported `rampOn=70` on the WrestleMania shot
   (and `stageDir` (-0.38, -0.92) instead of (0, -1)). Root cause:
   `updateStageDir` used `Quaternion.setFromRotationMatrix` on the bowl
   matrix, which carries a uniform scale (0.65/0.50) — the extraction
   assumes an orthonormal matrix, so it returned a corrupted rotation
   (-67° instead of -90° for the 0.50 scale), tilting the floor corridor
   22° off the real ramp. Worse, the ramp check used the same wrong
   direction, so RAW's `rampOn=0` was self-consistent but wrong. Fix:
   `Matrix4.decompose()` to strip the scale before extracting the
   rotation (verified in Node against the real three r128: (0, -1) at
   all scales). The harness check now ALSO counts against the true -Z
   direction (`onRampTrueZ`) as an independent ground truth, and the
   full harness was re-run after the fix. The brick was stripped and
   re-applied in the clone (corridor fix untouched).
8. **HEIGHT-GATE FIX — caught by the same re-run:** after the stageDir fix,
   the WM shot still reported `rampOn=72`. Root cause was NOT the corridor
   but the CHECK: it was 2D (x,z only), and the WM bowl is a real stadium
   whose upper deck wraps all the way around (stageGap 0.0), so upper-deck
   fans sit above the stage side at 7–14 m up, 25–45 m out. They do not
   block the ground-level ramp. Verified by a Node simulation of the seat
   generation (0 lower-tier fans in the corridor; all 633 generated
   corridor-zone seats are upper-tier at y 7.1–13.9 m). Fix: the check
   counts only fans with seat y < 3 m, and reports the high ones separately
   (`onRampHigh` / `rampHigh`). Re-ran the WM shot: `rampOn=0`,
   `rampTrueZ=0`, `rampHigh=72`. The in-Bannon capture script got the same
   height gate.
7. **In-Bannon capture script updated** (`tools/crowd_2k_capture.cjs`):
   BEFORE = KayKit mode, AFTER = 2K default, bowl rotation -90°, entrance +
   ramp shots, ramp check (2K fans + old instances + KayKit slots).
8. **Apply script extended** (`brick/apply_brick.cjs`): brick append + the
   1-line corridor fix (verified byte-identical in both files first).
   Applied in the clone: both HTML files, brick byte-identical, corridor
   fixed in both.
9. **Landed via the Git Data API** (NO-SPARSE-COMMIT LAW: the clone is
   sparse/partial, so no commit from it). Branch `muse/web-upgrade-2kcrowd`,
   PR vs `muse/web-upgrade` — see the PR body for the link. gitleaks clean.

## Files in the PR

- `BANNON_v150.html`, `BANNON_v150.src.html` — brick v1.1.0 + corridor fix.
- `tools/harness/crowd_2k_capture.cjs` — in-Bannon verification.
- `tools/harness/crowd-2k/` — standalone harness (template + capture +
  README; bowl GLBs NOT copied — they live at
  `assets/reference/wwe2k19/glb/arenas/`).
- `docs/crowd/CROWD_SOURCE.md` — source evaluation + measured numbers.
- `docs/crowd/WORKLOG.md` — this file.
- `docs/crowd/evidence/` — harness screenshots + `metrics.json`.

## Tools / settings

- Node (syntax checks, unit tests, apply script, harness runner).
- Playwright-core + Chromium 1255 (headless, SwiftShader) for the harness.
- `gh api` (Git Data API) for the landing; gitleaks before push.

## Open items (not this lane's scope)

- The ARENA lane should consider rotating its bowl -90° so the 2K entrance
  faces -Z like Bannon's own stage (it attaches the bowl at rotation 0,
  opening at -X). The crowd works around it; the arena lane owns the fix.
- Real 2K26 crowd geometry is a follow-up for when the CAKs are extracted
  (disk-blocked now).
- In-Bannon capture (`tools/harness/crowd_2k_capture.cjs`) runs after the
  PR lands (coordinator-only step).

## 2026-11-21 — crowd faces (crowd-faces lane, stacks on #266)

Mars's order (voice note, replying to the C_00 seated render): the fan
needs a texture on his face — the flat featureless head isn't good
enough. Hunted real 2K head textures:

- Community packs: EXHAUSTED — 296 .dds inventoried, ALL `_b0` shirt
  maps, zero head textures. Workspace 2K24/2K25/2K19: none. PR #274
  alt-sources (2K22): no Audience textures on origin (the 2K22
  bf00 catalog lists 121 head textures, but the CAK was swept from
  the VM — fallback only, needs a DepotDownloader pull).
- Found: 2K26 `bakedfile01.cak` holds 64 head textures (all 14 bodies'
  `_h0`, most `_h1`, Man `_h2`; color + normal). Targeted single-CAK
  re-extract from fg-01.bin (4.3 GB transient, NOT the 115 GB unpack;
  same proven script the FitGirl lane ran ~3 h earlier) → 64/64 OK
  via AuroraCakHelper → CAK deleted from the VM after transfer.
- C_00 applied: `C_00_h0_color` (BC1 512x512, eye-checked — a real
  boy's face) + `C_00_h0_nrm` normal map (BC7, G flipped for glTF)
  embedded in `C_00_textured.glb` via
  `tools/crowd/apply_head_texture.py`. Geometry/skin/nodes untouched.
  Renders: head close-up + front + seated in `docs/crowd/evidence/`
  (C_00_head_*). Format note: crowd `_nrm` is BC7, NOT BC5 — the
  ring lane's BC5 proof is ring-only. BC1/BC3/BC5 all give noise on
  crowd `_nrm`; texconv BC7 decodes all 32 coherently (eye-checked
  C_00 + M_00). The first render with a BC5-decoded normal map
  speckled the whole head — wrong codec, not a bad file. Decode path:
  `tools/crowd/dds_wrap.py` + texconv (see the heads README).
- All 64 head .dds landed as reference under
  `assets/reference/wwe2k26/audience/heads/` (headerless raw BC —
  decode with `tools/crowd/bc_decode.py`, vendored from the ring lane).

## 2026-11-22 — crowd upgrade: ALL 14 bodies, `2k-real` is the default

Mars's order (crowd + arena program, ~05:47): ALL crowd members
updated to the WWE 2K crowd. The 13 missing bodies were recovered,
textured, faced, and wired as the default crowd (brick v1.3.0).

- **Bodies recovered:** targeted single-CAK re-extract of
  `bakedfile01.cak` from fg-01.bin on the Oracle VM (the face lane's
  proven route — 4.3 GB transient, NOT the 115 GB unpack; unarc +
  watcher kill for the known Wine exit-hang, catalog, extract,
  CAK deleted after transfer). 70/70 files OK via AuroraCakHelper:
  all 14 bodies' `.mcd` + `.mtls` + `textureRefs.jsfb` + `_b0_color`
  + `_b0_nrm` (38,513,848 B — exact catalog total). Sources land
  under `assets/reference/wwe2k26/audience/bodies/`.
- **Head variants are separate head MESHES.** Each `.mcd` carries
  all its heads (men b0+h0+h1+h2, women b0+h0+h1, children b0+h0) —
  not texture variants on one mesh. Per-variant GLBs are converted
  with `mcd2glb.py --lod0 --keep` (new `--keep` flag on the workdir
  converter copy) so each GLB holds the body + ONE head mesh. The
  factory's head detection now matches `/_h[012]/`.
- **31 new GLBs** (`final/` in the workdir; C_00's shipped GLB
  unchanged): 2 meshes each, ~2,100 verts, 101-bone rig, 3 embedded
  PNGs (body `_b0_color` BC1 1024×1024 — each body's own default
  outfit; head `_h?_color` BC1 512 + `_h?_nrm` BC7 512, Z
  reconstructed, G flipped). Textured with the new
  `tools/crowd/texture_crowd_body.py` (generalizes #266's
  `texture_glb.py` + #283's `apply_head_texture.py`). Body decode
  validated against the shipped C_00 GLB: head PNG matches
  pixel-exact (max diff 0); the body map differs because C_00's
  shipped body texture is the RAW variant from the 2K25 shirt pack,
  not the base 2K26 `_b0` (the base file decodes coherently —
  jeans/skin/shoes, eye-checked). All 32 GLBs gated locally
  (`verify_glbs.py`): meshes/materials/images/skin/anatomy, 0 errors.
  Joint Y identical across all bodies (head 1.78, hips 1.09,
  shoulder 1.55, foot 0.10 — the shared 2.016 m rig).
- **Default flipped to `2k-real`** (15 asserted-unique splices via
  `tools/crowd/apply_brick.py`, applied to the standalone brick +
  both engine files): registry all-present (32 entries, weights
  split per body so the class mix stays ~52/38/10), `normalizeMode`
  / `readMode` / `applyArena` default to `2k-real`, playability API
  accepts `2k-real`, picker reordered (Real Crowd first) + relabelled
  (no fake WWE 2K labels — `2k` is now "2K Crowd (Procedural)",
  legacy). `applyArena` exists ONLY in the dist (pre-existing
  src/dist drift), so that splice is dist-only. Brick byte-identical
  in src + dist; `node --check` clean. Compatible with the merged
  arena-systems brick (#317): it wraps only `rebuild()` /
  `onArenaBuilt()`, both untouched, and its chair instancing +
  fan-shift seat the real fans ON the chairs.
- **Harness updated: 568/568 PASS** (`crowd_2k_real_truth.cjs`):
  registry (32 entries / 14 bases / split weights), assignBody class
  mix, normalizeMode default, GLB gates on ALL 32 GLBs, picker
  labels, head-variant detection. The standalone brick stays stale
  in the Claude phone-budget regions (pre-existing — the reconcile
  lane owns it); the splice keeps all three copies in sync where
  they were in sync.
- **Renders** (Blender Cycles, placement math verbatim from the
  chair-render lane): all 14 h0 bodies faced + seated in the real
  `arena_chair` (front), 2 variant spot-checks (M_00_h1, F_00_h1),
  + a 14-body group shot — all eye-checked PASS in
  `docs/crowd/evidence/`.
- **Still missing (unchanged):** the 8 prop models, `crowd.clips` +
  CrowdAI (v2), lower LODs, show-variant shirts, regional
  (`_jap`/`_mex`) bodies. In-game verification still OWED to a v3
  deploy (default crowd is real bodies now — the playtest must
  confirm real fans seated on the bowl, ramp clear).
