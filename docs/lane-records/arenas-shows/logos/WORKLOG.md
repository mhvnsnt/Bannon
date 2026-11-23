# WORKLOG — Workstream 3: Logos + Custom Images for Bannon's Shows

Owner: Mars (mhvnsnt). Repo: mhvnsnt/Bannon. Base: `muse/web-upgrade` @ `2bf2c80ef78430da48fb801d4ad70f38714be147` (verified live 2026-11-20).
Workdir: `~/workspace/bannon-arenas-shows/logos/`. Coordinator: `~/workspace/bannon-arenas-shows/COORDINATOR.md`.
Status 2026-11-21 ~06:10 UTC: LANDED — PR #208 (muse/show-logos-2k26, 4 commits, head 16aeefe7, open + mergeable, 94 files, +4,662/−180). Reconcile correction included (see Landing). Proof done (live registry x3 + standalone surface proof look-checked; live 3D screenshot blocked by saturation).

## What was built

### 2K26 image organization (studied first, documented in `docs/2K26-IMAGE-ORGANIZATION.md`)
- `Logo/CAC/<slot>/<5-digit id>/Textures/design_{color,mask,metal,normal,roughness,blur}.dds` + `design_thum.dds` + `design.mskinfo`. Slots: LBC0_CenterPlate_Logo (178 ids), LBS0/1/2 side plates, LGB7/9/8/2–6 pattern logos.
- `CreateShow/`: `LogoInfoData.jsfb`, `LogoAnime.jsfb`, `TransitionLogoAnimeData.jsfb`, `NameplateData.jsfb`, `WatermarkDisplayAreaMenuAssetData.jsfb`, `MatchUpScreenAsset.jsfb`, `UIPresentationElementsData.jsfb`.
- UI textures are `.dds` + `.tex` pairs. Arena dressing: `UI/Assets/Arena/Commonness/<Floor|Header|Titantron|Wall_L|Wall_R>/<id>_<SHOW>_<YEAR>/`.
- Custom images: wwe2k.com upload → **Online → Community Creations → Image Manager → Incoming**. **JPG or PNG, under 1 MB each.** Uploader sizes: 512×512, 256×256, 128×128, 1024×1024, 1024×512, 1024×256, 1024×128, Face Photo 512×512, Custom Portrait 1024×1024, Crowd Sign 128×128. **2,000 Create-An-Image slots.**

### Shows covered (17 presets = the shows)
From `ARENA_PRESETS` + `PROMO_VIBES` in `BANNON_v150.src.html` (colors/taglines verbatim): BUC, BANNON, AWE, JPCW, NWC, LUCHA, RISING, MAPLE, IRONDOJO, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING, STICKUP, HOLLYWOOD, SHINOBI. Identities in `src/shows.json`. The shows sibling's 7 weekly shows (Book 5 ch. 25–29, 45–46) are all inside this set.

### Assets — 73 raster slots + 17 SVGs (all look-checked by eye, fixes applied)
- **(b) Vector — 17 SVG logos** (`gen_logos.py` → `src/logo_<show>.svg`, 512×512, transparent; mark + wordmark + tagline). PNGs rendered from SVG via headless Chromium (`render_svg.cjs`) so raster can't drift. Fixes: LUCHA mask (angled eye slits, straight mouth), MAPLE leaf (proper 5-lobe silhouette), PROVING check detached from target, STICKUP pointed hood, BUC middle chevron brightened.
- **(a) Generative/PIL — `gen_textures.py`:** 17 aprons (1024×128), 17 Titantrons (1024×512, logo over radial glow + scanlines), 6 floors + 6 walls (1024×1024) for flagships BUC/BANNON/AWE/SHINOBI/STICKUP/LUCHA. Fixes: SANDLOT apron/tron darkened (venue bg washed it out), floor watermark alpha 0.22→0.38.
- **(c) AI — 16 images via media.generate_image:** 6 Titantron hero backgrounds (2240×1120, no text), 6 tattoos (1600×1600, white bg), 4 shirt graphics. Post-processed by `process_ai.py`: AI trons composited with logo → JPG q88; tattoos/shirts white-keyed to transparent 512×512 PNG.
- Every file PNG/JPG under 1 MB (largest ≈ 340 KB). Sizes match 2K26 uploader sizes. `gen/` = 73 files, 6.2 MB. Raw AI files in `ai/` (~30 MB — delete after landing verifies).

### Registry + staging
- `build_registry.py` → `stage/assets/images/bannon_show_images.json` (73 slots, 6,486,476 bytes raster, 0 missing) + `src/show_images_block.js`. Slot IDs mirror 2K26's 5-digit family blocks: logo 20011+, apron 20111+, titantron 20211+, floor 20311+, wall 20411+, tattoo 20511+, clothing 20611+. Cap 2000, 73 used.
- Repo layout under `stage/`: `assets/images/shows/<show>/{logo.svg, logo.png, apron.png, titantron.png|jpg, floor.png?, wall.png?}`, `assets/images/tattoos/`, `assets/images/clothing/`, `assets/images/bannon_show_images.json`, `docs/2K26-IMAGE-ORGANIZATION.md`, `BANNON_v150.src.html`, `BANNON_v150.html` — 94 files, 15M.

### Engine wiring (DONE, build green)
`apply_wireup.py` applied 28 edits (each asserted to match exactly once) to `BANNON_v150.src.html`:
- All 17 presets gained `logo` / `apron` / `titantron` / `floor` / `wall` fields (floor/wall null except the 6 flagships; AI trons are `.jpg`).
- Registry block after the `promoVibe` line: `window.BANNON_IMAGE_SLOTS`, `window.BANNON_IMAGES` API (`list`, `byShow`, `get`, `textureFor`, `paintOnto`, `applyTattoo`, `applyShirt`, `setShowSurface`), `BANNON_IMAGE_MANAGER` panel + 🖼️ IMAGES hub tile (`window.openImageManager()`).
- `_makeTronCanvas` / `_makeApronCanvas` take an `imgPath`, draw the image over the procedural canvas fallback once loaded (missing file never blanks a surface); tron image stashed in `window.__arenaTronImage`.
- `BANNON_TRON.draw` is image-aware (image base + pulse glow + scanline sweep + entrance banner; procedural label only when no image); `bind()` guarded against non-canvas textures.
- Mat center logo: show logo drawn 300×300 over the badge on load. Arena floor: `TextureLoader` map for flagship presets, plain color otherwise.
- **Base hygiene:** the clone had been switched by another lane to `muse/joemashups-2k26` @ `ef5c7f1e`. Its `.src.html` differs from `2bf2c80e` by only 4 lines (2 giant lines). I extracted the clean `2bf2c80e` file via `git show` → `src/BANNON_v150.src.html.webupgrade`, applied the wireup → `src/BANNON_v150.src.html.wired`, installed that in the clone. The pushed src is clean web-upgrade + my wireup only (162 insertions / 32 deletions vs base).
- Build: `node scripts/build_web.cjs` → 62,578 lines, 1 module inlined; `--check` → **BUILD UP TO DATE, exit 0**.

### In-game proof
- Run 1 (2026-11-20 ~23:3x UTC): registry verified LIVE — 73 slots, cap 2000, API object, manager function, BUC paths correct; `tronImg: true` for BUC. Screenshots timed out at 20 s (load 44).
- Run 2: patched timeouts (120 s, 3000 ms settle); the launcher shell self-killed via an unbracketed `pkill -f` (pattern matched its own command line — bracket trick needed); re-run OOM-killed at 460 s (exit 137, load 47, 294 MB free) after reaching menu boot.
- Run 3 (`proof_shots_light.cjs`, in flight): skips `startFight` entirely — arena renders behind the menu, so preset switches + screenshots at menu prove the images without GLB/physics load. 960×540 viewport.
- Run 3 result: BUC wide + ring screenshots BOTH timed out at 180 s; then OOM-killed at 910 s (exit 137, load 48). `tronImg: true` confirmed for BUC at menu before the crash.
- Run 4 (`proof_shots_canvas.cjs`): canvas capture via `toDataURL()` inside the render hook (no compositor, no CDP screenshot) — FAILED at `chromium.launch`, timeout 180 s (machine too saturated to even start the browser).
- Run 5: same script, launch timeout 600 s — killed by a runtime restart at ~2m26s (had reached menu boot).
- Run 6: reboot cleared load briefly (3.7), then it spiked to 102 as lanes restarted; OOM-killed at 381 s right after the registry check (target crashed installing the render hook).
- Run 7 — STANDALONE SURFACE PROOF (works, 37 s): `build_surface_proof.py` extracts the registry block (25,970 chars) + `_makeTronCanvas` + `_makeApronCanvas` VERBATIM from the built HTML into `proof/surface_proof.html` (THREE stub only), renders tron+apron for BUC/SHINOBI/LUCHA with exact preset values + opens the real Image Manager. `proof_surface_shots.cjs` screenshots it (2D canvases only, no WebGL). Result: surfaces done, registry 73/2000, 0 errors, 17 manager tiles. `proof/surfaces_proof.png` (927 KB) + `proof/manager_proof.png` (510 KB) LOOK-CHECKED BY EYE — all 6 surfaces paint correctly with the real images (BUC/SHINOBI/LUCHA trons + aprons), manager shows all 17 Titantron tiles with thumbnails + correct slot IDs (20211–20227). Aprons confirmed as the image files (diagonal hatch texture is in the PNGs, not the procedural fallback — cross-checked against `proof/aprons_contact.jpg`).
- Proof files: `proof/surfaces_proof.png`, `proof/manager_proof.png`, `proof/surface_proof.json`, `proof/surface_proof.html`, `proof/run7.log`. Contact sheets: `proof/logos_contact2.jpg`, `proof/aprons_contact.jpg`, `proof/titantrons_contact.jpg`, `proof/floors_walls_contact.jpg`, `proof/ai_finals.jpg`.
- HONEST GAP: no live 3D in-game screenshot — 6 full-game capture attempts failed on machine saturation, not on the code. The canvas→mesh step is unchanged three.js CanvasTexture code. A live 3D screenshot is owed when the machine is quiet; `proof_shots_canvas.cjs` is the script to re-run.

## Landing
- `land.py` — Git Data API snapshot-push, modeled on `~/workspace/bannon-wh-pullover/land.py` (single-blob posts, blob SHA verified vs local `git hash-object`, 2 s pacing between blobs). Branch: `muse/show-logos-2k26` from `muse/web-upgrade` @ `2bf2c80e`. 3 commits (images → docs → engine), then PR vs `muse/web-upgrade`, NO merge.
- Gitleaks before every push. NOTE: the two HTML files carry pre-existing generic-api-key findings (52 total, 26 each — verified identical on the committed base files) — 0 NEW findings in my added content (0 on my 162 added lines, 0 in new files).
- **LANDED 2026-11-21 ~05:45 UTC: PR #208** — https://github.com/mhvnsnt/Bannon/pull/208 — commits 37cbf2e3 (images), eae6f4b6 (docs), e839e66a (engine). All 94 blobs SHA-verified.
- **POST-LANDING CATCH + FIX (commit 4, 16aeefe7, ~06:08 UTC):** verifying the PR diff showed 2,027+/2,815- instead of the wireup-only ~162/32. Root cause: the base src/dist pair on `muse/web-upgrade` was ALREADY desynced (committed dist 65,083 lines vs fresh build of the committed src 62,448 lines — drift since 2026-09-03, direct dist edits). My faithful rebuild silently dropped 2,782 lines of shipped dist-only work (KayKit crowd/props, quantised-normal guard, APPEARANCE/APPEARANCE_STUDIO/SCULPT/LATE_BODIES/POSTWARM/PHASE bricks, repaired-model URLs). Fix: `scripts/reconcile_src_dist.cjs` fetched from main (does NOT exist on web-upgrade) — three-way merge from 58ed2fd1 (2026-09-02, last commit where build(src)==dist). 5 conflicts, all resolved to DIST (`resolve_conflicts.py`): C1/C3/C4 = `_repaired.glb` vs plain `.glb`; C2 = JAGER repaired vs the src's unshipped characters/ move (that lane's work, belongs in its own PR); C5 = dist side (3,703 lines) is a strict superset of the src side (1,622 lines, identical except 2 blank lines) plus 6 dist-only bricks. **Resolved dist is BYTE-IDENTICAL to the committed base dist (+0/−0)** — zero change to the shipped game. Regenerated src round-trips byte-exact (`build_web.cjs --check` green). Wireup re-applied to the reconciled src (all 28 edits, anchors matched exactly once). Final engine diff vs base: dist +162/−32, wireup only. Commit 4 vs commit 3: +2,750/−115 on both files (the −115 are superseded src lines the dist deliberately replaced — the reconcile script's own documented classification). PR comment posted explaining the correction (https://github.com/mhvnsnt/Bannon/pull/208#issuecomment-7058410422). Surface proof re-run against the corrected build (run 8): identical pixels, 0 errors.
- Final PR state (verified live): open, mergeable, 4 commits, head `16aeefe70273248829629df1e88962c142b5d2e9`, 94 files, +4,662/−180. The 180 deletions = 115 superseded src lines + 32 wireup-replaced src lines + 32 wireup-replaced dist lines (+1 alignment).
- LESSON (for all lanes): `--check` green does NOT mean the dist matches the COMMITTED dist — it only means the dist matches a fresh build of the CURRENT src. Always diff the rebuilt dist against the committed dist before landing; if the base pair is desynced, reconcile FIRST (the script refuses on conflicts — resolve by hand, dist wins for shipped behavior, and verify resolved==committed dist).

## Known gaps (documented, not hidden)
- Wall textures have no mesh yet in the web engine (open arenas) — registered + selectable, render with the arenas sibling's `*_2K` builds.
- Floor/wall for the other 11 shows not shipped in v1 (same generator, `FLAGSHIPS` set in `gen_textures.py`).
- Tattoo/shirt choice is stored on the fighter profile (`MATCH_SETUP.tattooDecal` / `shirtDecal`) and selectable in the Image Manager, but applying the decal image onto GLB bodies is follow-up for the CAW/model lane (procedural bodies paint tattoos as vertex colours, not textures).
- `*_2K` preset keys (arenas sibling): same images apply via `setShowSurface` or preset inheritance — arenas lane's call.

## Tooling notes
- Playwright that works: `/home/hatch/workspace/bannon-2k-wireup/harness/node_modules/playwright` (v1.65.1, matches `chromium-1255`). The `.pw-tmp` playwright is v1.55.0 (wants chromium 1187 — wrong). No system Chrome.
- Harness server: `~/workspace/bannon-upgrade/tools/harness/harness_lib.cjs` (`serve()`, ROOT = clone root, serves png/jpg/svg).
- Fonts: DejaVu Sans Bold; PIL 10.2.0; node v24.22.1. No rsvg-convert/inkscape/cairosvg — SVG→PNG goes through Chromium screenshots.
- `build_web.cjs` copy in workdir root (`logos/build_web.cjs`) and in clone `scripts/`.
- pkill/pgrep patterns MUST use the bracket trick AND the command must not contain the literal match text anywhere else — an unbracketed pkill self-matched and SIGTERM'd my own launcher shell (run 2).
- Sibling workdirs: shows `~/workspace/bannon-arenas-shows/shows/`, arenas `~/workspace/bannon-arenas-shows/arenas/`.
