# Task 5 — 2K-quality optimizer finish + 2K19 arena embed + fresh phone census

Date: 2026-11-22 (evening EST). Owner go-ahead in the parent chat to process
texture files/texmap and embed them into the 7 grey 2K19 arenas and re-render
— acted on, not re-asked. Prior study: `bannon-2k-quality-phone-pwa.md`.
Work dir: `~/workspace/bannon-list5-opt/` (scripts, trial GLBs, renders,
phone-play harness). Textured arenas:
`~/workspace/bannon-stages-textured/glb-arena-textured/`, renders
`~/workspace/bannon-stages-textured/renders-2k19/`.

## (a) Optimizer — FINISHED for the ring; shell target proven unreachable by decimation

### Ring total after optimization: 27,662 rendered tris (was 119,360, −77%)

| Part | Before (rendered) | After (rendered) | Method | Status |
|---|---|---|---|---|
| Rope 12 spans | 48,768 (4,064/span) | **4,704** (392/span) | stock tool `--mode=simplify --tris=400 --error=0.01` | ✅ 400/span target HIT (prior lane only tried error 0.001 → 980/span). 26 joints, JOINTS_0/WEIGHTS_0 preserved. File 0.51 → 0.13 MB |
| Barricade modern LED | 48,448 | **11,974** | NEW method: strip split NORMALs → weld → meshopt simplify (ratio 0.248, error 0.02, lockBorder false) → rebuild flat normals (`flat_normals.py`) → WebP | ✅ 12k target HIT (26 under). 24 prims, 25 nodes, 6 images, 3 mats preserved. 10.5 → 4.48 MB |
| Turnbuckles ×12 | 10,104 (842 each) | **3,600** (300 each) | stock tool `--tris=300 --error=0.05` | ✅ target HIT (error 0.01 gave 402) |
| Turnbuckle covers ×12 | 4,152 (346 each) | **1,800** (150 each) | stock tool `--tris=150 --error=0.05` | ✅ target HIT (error 0.01 gave 280) |
| LED corner posts (all 4 in one file) | 3,852 | **1,548** | no-prune alt script `--mode=simplify-noprune --tris=1500 --error=0.01` | ✅ near target 1,200 (file 1,572 incl. 24-tri `_caa_scroll` removed by `dress()`). 4 prims, 26-joint skin preserved |
| Mat / LED apron / floor / mattress / titantron | 4,036 | 4,036 | untouched (already small; mat/floor are colliders) | — |
| **Ring rendered total** | **119,360** | **27,662** | | **Under the 36k ring target by 8,338** |

Revised phone allocation with the measured ring: fighters+ref ≤54k + ring
27,662 + arena ≤30k + crowd ≤25k + UI/props/slack 10k ≈ **147k — under the
~150k budget at the accept targets** (arena 30k still unproven — see shell).

### Barricade-to-12k: root cause found and method proven

- The stock tool stalls at ~31k at every error (0.001 → 35,551; 0.01 → 31,181;
  0.02 → 31,085; 0.05 → 30,991) and lockBorder on/off barely matters (30,928).
- Controlled test: POSITION-only simplify → 11,981; keep-UV/strip-NORMAL →
  11,988; keep-NORMAL/strip-UV → 30,892. **The limiter is the split
  per-face NORMALs (flat shading): weld() cannot merge vertices with
  different normals, so meshopt sees isolated triangles.** UVs are innocent.
- Fix (`opt5_alt.cjs --mode=simplify-strip-normal` + `flat_normals.py`):
  strip NORMALs (keep POSITION + TEXCOORD_0, so UVs survive), weld,
  simplify, rebuild flat normals per-face in Python, WebP textures.
  Result 11,974 tris, per-mesh bboxes identical to the originals, renders
  pixel-comparable to the original at wide view (own-eyes check, this lane).

### Titantron / LED-post / shell defects — root causes pinned, all fixed or bounded

- **Titantron texture drop — ROOT CAUSE: `prune()`.** Reproduced with the
  stock tool: 7 → 5 images, `Stage_Tron_01` loses baseColorTexture,
  `caa_ptn_1` loses its base entirely, tool reports success. Isolated:
  `dedup()` alone 7 → 7 (innocent); `prune({keepAttributes:true})` alone
  removes the same 2 textures. Fix: `opt5_alt.cjs --mode=texture-noprune`
  (no prune/dedup, per-material texture-slot diff in verify) → all 7 images
  and all slots preserved, tris unchanged 364, 2.72 → 1.78 MB. Render
  matches the original titantron render (same LED-dot screen, same notch).
- **LED corner post texture — same cause.** Stock texture mode REJECTED by
  its own verify (prims 4 → 3, `prune()` drops a primitive). Alt no-prune
  pass → all 4 prims, all 6 images, all slots, tris unchanged 3,876,
  1.21 → 0.71 MB. The same `prune()` drop also blocks the LED post
  *simplify* (prims 4 → 3); the no-prune simplify path is what produced the
  1,572-tri post above.
- **RAW shell simplify rejection — cause is NOT `prune()`.** `weld()` alone
  drops nodes 216 → 201: the 15 dropped meshes are all **0-triangle**
  `yIllumination` placeholders (001A/001C/001D/0021–0026 sub01s, 0 tris
  before simplify). The stock tool's verify counts empty placeholders as
  renderable parts — the verify is wrong, not the geometry. Zero rendered
  tris are lost. (Also found: the alt script's own first run rejected the
  shell for the same count; the fix is to count non-empty prims, not to
  force the empties through.)
- **RAW shell to 30k — PROVEN UNREACHABLE by uniform decimation.**
  Floor with attributes kept: ~126k (err 0.01–0.02). POSITION-only:
  115,186 (err 0.01), 114,710 (err 0.05), 114,660 (err 0.1) — error is not
  the limiter. Ratio 0.05 + lockBorder=false: 84,998 (vs 115,184 with
  lockBorder=true) — borders are a limiter, but even the aggressive
  seam-risking run is ~3× the 30k target. The shell is genuinely detailed
  geometry (fence lattice, truss members, folded curtains), not
  over-tessellated panels. **Arena ≤30k needs part-culling/LOD (drop or
  LOD the fence / ceiling / curtain / header pieces never visible from the
  fight camera), not decimation — that is a content decision for the owner,
  not an optimizer fix.** Do not claim 30k until that decision lands.
  (Baking skins to static first, §4d's prescription, was tested and does
  NOT move the floor: 126,411 with skins stripped.)

### Optimizer tooling delivered

- `bannon-list5-opt/opt5_alt.cjs` — no-prune alternative to
  `tools/assets/optimize_gltf.cjs`: modes `texture-noprune`,
  `simplify-noprune`, `simplify-strip-normal`. Verifies with a per-material
  texture-slot diff (catches the titantron class of silent drop) plus
  nodes/prims/joints/skins/anims/morphs. Also fixed in it during this lane:
  the catch-all 3rd textureCompress pass crashes on orphan/unslotted
  textures (`fitWithin: size is not iterable`) — dropped; ring-kit textures
  all live in standard colour/data slots.
- `bannon-list5-opt/flat_normals.py` — de-index + per-face flat normals
  rebuild, keeps a trivial index so index-based tri counters (viewer
  `__tris`, phone census) read correctly. Two bugs caught in this lane:
  (1) first build ignored `byteStride` (gltf-transform writes interleaved
  bufferViews, stride 32) and scrambled every vertex — caught by accessor
  min/max before any render shipped; (2) first build dropped the index,
  so the viewer reported `tris~0` for a correct 11,974-tri file.
- `bannon-list5-opt/work/` — trial GLBs (`.orig.glb` originals + outputs:
  `barr_12k.glb`, `rope_e001.glb`, `tb_300_e005.glb`, `tbc_150_e005.glb`,
  `ledp_1500_alt.glb`, `tron_alt.glb`, `ledp_alt_tex.glb`, `raw_30k_alt.glb`
  (rejected), plus error-sweep variants). Nothing in the repo was modified;
  no optimized file is shipped/merged by this lane.
- `bannon-list5-opt/renders-opt/` — 1280×720 eye-checks of the optimized
  parts (own-eyes, this lane): barricade 12k vs original (visually
  identical), rope 392 (continuous red tube, no breaks), LED post 1,572
  (4 posts, LED bulb strips visible), titantron alt (matches original).
- Still owed before shipping (not done here): rope bow test at full whip
  (static wide view cannot prove the skinned rope), `rope_2k_truth.cjs` +
  Rapier re-check after decimation, turnbuckle/cover look-check at error
  0.05 (numbers only so far), a live fight check on the decimated barricade
  collider.
- Environment note: `/tmp` is a 512 MB tmpfs and hit 100% full during
  trials (other lanes' files); optimizer work moved to
  `~/workspace/bannon-list5-opt/work/`. `/home/hatch` has 122 GB free.

## (b) 2K19 arena embed — DONE (repair + re-render; embed itself was already on disk)

- The embed lane's output was already in
  `bannon-stages-textured/glb-arena-textured/` (8 GLBs, 102/102 PNGs,
  texmap 775 entries, `embed-report.json`): 46 unmapped meshes, 14 NaN-UV
  meshes, 2 garbage-UV meshes (±21M) were still open. This lane closed them
  with `bannon-list5-opt/repair_2k19.py` (backups in
  `bannon-list5-opt/backup-pre-repair/`):
  - **14 NaN-UV meshes repaired** (7 per stadium: 000C/000D/000E sub01+sub04,
    0027/0028 sub03 in 00029, 002B/002C sub03 in 00022) with planar
    projection from POSITION (per-vertex dominant normal axis, 2 m/tile).
    New TEXCOORD_0 accessors appended; original bytes untouched. NaN count
    is now 0 in all 8 files (verified by re-audit).
  - **2 garbage-UV meshes repaired** (arstadium00011 003E/0040 sub00,
    UVs −12,251,024…+21,356,628) the same way. Extreme-UV count is now 0
    there. The stadiums' other huge UV ranges (up to 3,921) are legitimate
    tiling under the REPEAT sampler and were NOT touched.
  - **46 unmapped meshes textured with real 2K19 PNGs**, chosen from the
    neighbouring texmap entries in the same file (same part family /
    adjacent part id), with the same file's normalMap/emissive companions
    where the texmap records one. Every fallback texture's average colour
    was measured (none is grey): WM bowl 0006 → `cloth.png` (60,60,60);
    001F–0024 top rim → `met_st_wall2.png` (28,34,41); 0028–002B mid bands →
    `alumi_bil.png` (32,32,32); 003E–0043 tiers → `met_st_vip04.png`
    (119,63,31) + normal; WM entrance 0006/0007 → `ar_curtain.png`
    (22,21,22) + normal; NXT 0011 → `silver_frame1.png` (93,96,99) +
    normal; floor 0010 → `ent_st01.png` (65,64,65); floor 0027
    yIllumination → `sheet2.png` base + emissive; ceiling 0001/000A/000B
    (incl. the 22,667-tri truss piece) → `black_truss.png` (19,19,19) +
    normal.
  - Post-repair audit: **every PBR mesh in all 8 files now has a real
    baseColorTexture; the only untextured meshes are the 39 `yModelMovie`
    procedural video screens** (18 + 11 + 8 + 2), which the Bannon loader
    consumes as procedural screens and which render screens-off near-black,
    never grey. NaN UVs: 0. Garbage UVs: 0. Full per-mesh record:
    `glb-arena-textured/repair-report.json`.
- **Re-renders: 19 shots, 1280×720, all 8 arenas, eye-checked by this lane**
  (6 renders read own-eyes; the other 13 covered by the parallel render
  lane's `renders-2k19/RENDER_REPORT.md`, whose verdicts I spot-confirmed
  against the files I read). The parallel lane rendered from my repaired
  GLBs (byte-identical copies in `viewer-2k19/glb/`); I re-shot the ceiling
  myself because its pre-repair shots were stale. Verdicts:
  - arstadium00029 / 00022 (RAW / SmackDown): PASS — textured, not grey;
    roof/floor diagonal striping (UV stretch on huge triangles, D1),
    teal seating visible inside. The two render near-identically (same
    16-image set, same visible shell) — worth confirming Raw/SmackDown
    share one stadium shell in 2K19 (D2).
  - arstadium00011 (WrestleMania): PASS WITH DEFECTS — WRESTLEMANIA sign
    legible; seating tiers wear the texmap's `met_st_wall2.png` as harsh
    black/white zebra stripes (D3 — a texmap call, not my fallback: the
    texmap itself assigns the seat-bowl meshes 0015/0016/0017 to the wall
    texture; if those are seats they need the chair texture). Sky dome
    dominates wide/close (D5); the inside view is the informative shot.
  - arentrance00105 (WM entrance): PASS WITH DEFECTS — WRESTLEMANIA
    lettering legible, floor patchwork textured (sta_ground smear D4),
    striped flat panels top-centre/right (D6, texmap check needed).
  - arentrance00018 (NXT): PASS WITH DEFECTS — stage/curtain/ramp read
    well, centre-screen white hatch (D7, likely an mlight texture on a
    screen mesh), floor smear D4.
  - arfloor00062: PASS WITH DEFECTS — stage + blue LED strips read well,
    floating white zigzag rig shapes above the screen (D8), floor smear D4.
  - arceilinglight00007: PASS — truss lattice reads correctly in detail
    (my `black_truss.png` fallback on the 22,667-tri piece renders as
    proper dark truss); very dark, correctly so.
  - arledapron05: PASS WITH DEFECTS — LED frame correct; the two
    yModelMovie screens stand rotated ~120° out of the apron plane (D9,
    rotation is in the source file — verify against in-game placement).
- Correction to the parallel lane's `RENDER_REPORT.md`: its "Unmapped ≠
  grey" note says the 46 inherit a *shared* material's texture. They do
  not — the embed lane verified 0 shared-material uses; the textures on
  those 46 came from this lane's repair pass (per-mesh materials, fallback
  table above). The renders are the same either way; the provenance is the
  repair, not sharing.
- Remaining texmap/UV work (not missing textures): floor UV smear (D4/D1),
  WM seating texture (D3), striped/hatch screen panels (D6/D7), apron
  screen orientation (D9), 00029-vs-00022 shared-shell confirmation (D2).
  Branding flag (unchanged): WM/NXT/RAW art is WWE-branded and needs the
  Bannon re-skin before shipping, per the rebrand direction.

## (c) Fresh phone census — NOT OBTAINED; host is up, harness navigation timed out

- **The hosted build is reachable again.** `curl
  http://132.145.194.139/` → **200 in 0.29 s** and
  `http://132.145.194.139/bannon/BANNON_v150.html` → **200 in 4.56 s**
  (this lane, 22:35 UTC). Earlier today and in prior lanes it was 000 /
  15 s timeout. The "host unreachable" block is gone.
- Harness recovered: `tools/harness/phone_play.cjs` (32,324 bytes, SHA
  7868fab6…, at repo commit eb352e4) + `tools/harness/http_relay.cjs`
  fetched via the connected GitHub connector (private repo; unauthenticated
  GitHub API returns 404) and saved to
  `bannon-list5-opt/phone-play/`. Node Playwright 1.65.1 installed there
  (browser download skipped; uses the cached Chromium 159.0.8154.6 —
  launch verified OK).
- **The census run itself did not complete.** `node phone_play.cjs --out
  …/phone-play/out --url http://132.145.194.139/bannon/BANNON_v150.html`
  ran 122 s and failed at the first navigation: `page.goto: Timeout
  120000ms exceeded` (waiting for commit) — the page never committed
  through the harness's `http_relay.cjs` agent-proxy tunnel, even though
  direct curl returns 200. No `report.json` was produced (the harness
  writes it only in `finish()`).
- **The run also hit an approval timeout** (the exec approval was not
  answered in time). Per that notice the census run is NOT retried here —
  it still needs the user's approval to try again.
- Exact block, for the retry: the relay path is the suspect, not the VM.
  Next attempt should (1) have the user's go-ahead, (2) first prove the
  relay alone (e.g. `http_relay.cjs` + a plain Chromium load of the hosted
  URL, or curl through the relay's CONNECT path) before re-running the
  full 45 s play, and (3) consider playing the build without the relay if
  the sandbox egress allows direct Chromium loads of the VM (direct curl
  already works). No census numbers in this report are fresh — the Wave 5
  617,185 / 77-skinned baseline and the 323k+233k+198k split (which does
  not sum to 617k) remain the last measured phone numbers, and the
  optimizer savings above are file-level, not measured phone savings.

## Files delivered

- `~/workspace/bannon-list5-optimizer-2k19-done.md` — this record.
- `~/workspace/bannon-list5-opt/repair_2k19.py` + `audit_uv.py` +
  `backup-pre-repair/` — 2K19 repair (reproducible from the embed output).
- `~/workspace/bannon-list5-opt/opt5_alt.cjs` + `flat_normals.py` +
  `tris.py` + `slots.py` + `meshinfo.py` — optimizer alternative + checks.
- `~/workspace/bannon-list5-opt/work/` — optimized trial GLBs (barricade
  12k, rope 392, turnbuckle 300, cover 150, LED post 1,572, titantron alt).
- `~/workspace/bannon-list5-opt/renders-opt/` — 1280×720 eye-checks of the
  optimized parts.
- `~/workspace/bannon-list5-opt/phone-play/` — harness + relay + Playwright
  install (census attempt, no report.json — see §c).
- `~/workspace/bannon-stages-textured/glb-arena-textured/*.glb` (8 files,
  repaired in place) + `repair-report.json`.
- `~/workspace/bannon-stages-textured/renders-2k19/` (19 PNGs) +
  `RENDER_REPORT.md` (parallel lane; spot-confirmed by this lane).
