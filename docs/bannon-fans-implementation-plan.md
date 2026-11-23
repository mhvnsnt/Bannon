# Bannon — fans, implementation-ready plan (all 5 approved steps + ring steps)

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357, 2026-11-22)
- Date: 2026-11-22
- Method: GitHub read tools only. No local clone, no `phone_play` run, no code changes.
- Companions: `bannon-617k-tris-plan.md` (diagnostic), `bannon-tris-file-table.md`
  (Step 1), `bannon-crowd-plan.md` (FIX 3 / impostors / placement),
  `bannon-ring-kit-plan.md` (ring ≤40k).
- Status labels used throughout: **measured** (a repo file / census),
  **stated** (prose in a handoff doc, no file behind it),
  **arithmetic** (my calculation from a measured/stated rate — not a measurement).
- **FIX 3 is UNVERIFIED — do not claim it landed.** See §0.

## 0. Gate first — the one measurement everything else depends on

**Step 0 — fresh `phone_play` census on main at head. Do this before any cut.**

- Command (hosted, the way the owner plays it):
  `node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`
  Local variant: `node tools/harness/phone_play.cjs --out <dir>` (serves the repo).
- Record and save `report.json`: total tris, skinned count, `census.groups`
  (top 25 by tris), `census.heaviest` (top 20 meshes, **with names**),
  draws/frame (median/p90), shader programs, fan count + quality
  (`BANNON_CROWD_2K.status()` if exposed), fighter/ref GLBs, stick-control
  time, attacks landing, page errors, failed/aborted requests.
- Baseline to beat (Wave 5, stated): 617,185 tris / 77 skinned, stick control
  8.66 s, 4 tapped attacks hurt, 0 page errors. Phone budget (stated, open-work
  item 5): ~150k tris total, skinned = wrestlers + ref, <60 shader programs.
- Cheap proof first, real proof second: standalone crowd harness
  `tools/harness/crowd-2k/capture_standalone.cjs` + `standalone_template.html`
  (records `crowd.tris` per quality) for before/after, then the phone census.
  **Do not merge on a local census alone** — the deploy tree only ships
  literally-named / listed folders, and the last two regressions were
  deploy-only 404s.
- **Blocked in this environment:** re-running `phone_play` needs a local
  checkout + Playwright/Chromium + the hosted build. GitHub read tools alone
  cannot run it. It must run on the VM / machine that has the checkout, or the
  owner drops in a `report.json` from a run there.
- This census alone closes: FIX 3 landed or not, Wave 5's 198k crowd,
  the 88,510 "fixed build" total, and Step 1 flags R3/R5/R6.

## 1. The 2K26-source correction — read this before Step 1

The approved Step 1 says "real 2K26 crowd figures". **That cannot be executed
literally today, and the plan below is written around that fact.**

- `docs/crowd/CROWD_SOURCE.md` (the choice doc, 2026-11-20): **2K26 crowd
  geometry is UNVERIFIED / disk-blocked** — "the remaining 2K26 CAKs need
  8–25 GB each to extract; Oracle VM disk cannot hold them". Even if
  extracted, "real rigged crowd models × thousands would be the heaviest
  option (data + GPU + CPU)". Verdict in that doc: **follow-up, not now**.
- 2K19 crowd people **do not exist** in the arena PACs (FETCH-VERIFIED, PR
  #141): the PACs contain only `crowdseats` textures (3 DDS); `arenaInfo
  Crowd` is just an integer ID 0–14. "Crowd people are a separate 2K system,
  not in the arena pack." 2K20–2K25 crowd people: same disk/extraction
  problem, not extracted.
- What **is** 2K-sourced today: seat layout measured from the real 2K19 bowl
  GLBs (Raw `arstadium00029`, SmackDown `arstadium00022`, WrestleMania
  `arstadium00011`, PR #141, measured by `bowl_profile.cjs`); the crowd
  system is modelled on AudienceLab 2K26's architecture (crowd defs + shirt
  variety + bake); fans are built to 2K proportions.
- Open-work item 6 (`docs/HANDOFF_CURRENT_WORK.md`): "real 2K26 crowd
  (Muse #266/#283) as default, today's procedural crowd kept as an editable
  legacy preset". That is the destination, not the starting point.
- **Implementable Step 1 therefore has two tracks:**
  - **1A (now):** decimate / tune the procedural fans that are built to 2K
    proportions on the real 2K19 bowl profiles — §1 below.
  - **1B (when the CAKs land):** extraction lane updates
    `src/data/arena_parts_2k.ts` rows `DecodeStatus: "Cataloged"` →
    `"Decoded"` / `"Converted"`, `PartMesh` → the converted GLB path,
    `TextureCount` → real count, `FileSizeBytes` → real size. Until then the
    2K26 crowd rows stay catalogued, not decoded. Do not invent a 2K26 crowd
    GLB path.

## Step 1 — 2K26 source, decimated (track 1A now; track 1B when CAKs land)

### What to change

- **Procedural fans, not GLBs.** The live crowd (`BANNON_CROWD_2K` v1.1.0)
  is procedural primitives, so there is no GLB to run `optimize_gltf` on.
  Decimation here means **tessellation parameters in the brick**, i.e. FIX 3.
- **FIX 3 (stated, two doc sources agree — UNVERIFIED in the live brick):**
  torso 10→6 facets, head 7×5→6×4, hair 7×5→6×3, limbs 6→4:
  **~230 → ~110 tris/fan**. Touch devices default to `'low'` (1,500 fans);
  desktop keeps `'medium'` (3,000). Fold path (stated):
  `muse/claude-pickup-integration` → `claude/aaa-bannon-leg-stepping-sdwcjb`
  (fold commit `4670872`, 2026-11-21) → PR #357, merged 2026-11-22 16:45 UTC.
- **Why unverified:** the brick lives **only** embedded in
  `BANNON_v150.html` / `BANNON_v150.src.html` (5,603,412 bytes —
  `get_file_contents` refuses it; GitHub code search does not index it).
  There is **no standalone brick file** — `tools/harness/crowd-2k/` holds
  only `README.md`, `capture_standalone.cjs`, `standalone_template.html`
  (a stub, not the brick). `"110 triangles"` / `"pointer: coarse"` appear
  in the repo only in `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md`. No commit
  message names a crowd tessellation change.
- **If FIX 3 is absent, landing it is the safest big cut available:**
  ~349,662 tris saved at medium, ~175,294 at low (arithmetic, 227→110/fan),
  **no fan loss**. Doc justification: fans are 6–40 m from the camera, so
  the cut is what that distance can show.

### Exact files to edit

| File | What lives there |
|---|---|
| `BANNON_v150.html` + `BANNON_v150.src.html` | The only copy of the `BANNON_CROWD_2K` brick (v1.1.0, 40,357 B, appended before `</html>`, byte-identical in both files). Edit **both**, byte-identical. |
| `docs/crowd/CROWD_SOURCE.md`, `docs/crowd/WORKLOG.md`, `docs/crowd/evidence/metrics.json` | Measured harness numbers; update the measured table when the brick changes — do not leave the doc at v1.1.0 numbers after a tessellation change. |
| `docs/evidence/crowd-2k-2026-11-20/HANDOFF.md` | Brick size / placement / honest gaps. |
| `assets/reference/wwe2k19/glb/arenas/` | Real bowl GLBs the seat layout is measured from (`arstadium00029` Raw 162,604 tris, `arstadium00022` SD, `arstadium00011` WM). Do not edit these to fix the crowd. |
| `src/data/arena_parts_2k.ts` (crowd rows) | Catalog rows for the 2K crowd parts — update `DecodeStatus` / `PartMesh` only when the CAK extraction actually lands (track 1B). |

### Tool / command

- **For the procedural brick (this step): no GLB tool applies.** Edit the
  tessellation constants in the brick (torso/head/hair/limb facet counts
  above), then prove the round trip with:
  `node scripts/build_web.cjs --check`
  (the build contract — do not edit the dist alone; see
  `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md` §2.1).
- **For any GLB crowd asset that lands later (track 1B):**
  `node tools/assets/optimize_gltf.cjs --mode=simplify --tris=<N> --dry <file.glb>`
  first (Meshopt simplify, error 0.001 default, `lockBorder: true`, carries
  JOINTS_0/WEIGHTS_0, fingerprint verify on re-read, discards failures).
  Note: the usage header only advertises `texture|full`; `simplify` is in
  the code (L189, L251–261) but has **0 invocations in the repo** — first run
  is an experiment on a copy, with `--dry`. Do **not** use
  `tools/generative/mesh/lod_chain.py` on skinned meshes (trimesh drops
  JOINTS/WEIGHTS) or `--mode=full` on any skinned file (it demotes to
  texture-only).
- **Keep the full versions:** decimated / low-tessellation fans ship on
  phone/web; full versions stay for desktop / Unreal. New files in a PR,
  never a silent overwrite of the reference set.

### Target numbers

- Near fans: **~110 tris/fan** (FIX 3 rate). At that rate: low 1,500 fans
  ≈ 165,000 tris; medium 3,000 ≈ 330,000 (arithmetic).
- Measured today (v1.1.0, ~227 tris/fan): low 340,294 / medium 679,662 /
  high 1,988,958 (`docs/crowd/evidence/metrics.json`).
- Wave 5 stated crowd 198k fits **neither** rate at a named quality
  (~1,800 fans at 110/fan, ~872 at 227/fan) — do not target 198k.

### Verification

1. Standalone harness: `tools/harness/crowd-2k/capture_standalone.cjs` —
   shots at low/medium/high, record `crowd.tris` per quality.
2. Fresh `phone_play` census (§0) — per-group tris, fan count + quality.
3. Look-check: near fans at match-camera distance (coarser torso/head must
   still read as a fan at 6–40 m).

### Risks

- Editing the 5.6 MB HTML by hand and breaking the byte-identical
  src/dist round trip — `build_web.cjs --check` is the gate, not optional.
- Coarser fans look bad up close — that is why near fans stay articulated
  and the tessellation cut is gated on the look-check, not just the census.
- Claiming FIX 3 is done without the census — it is unverified until then.

## Step 2 — LOD by distance (near 3D, far impostors)

### What exists already (do not rebuild)

- **Near/far split:** near fans (world r ≤ 16 m) fully articulated —
  animated arms, shins, signs (~6% of near fans, 8 canvas designs), phone
  lights (~8% of fans). Far fans: torso + head + hair + thighs only
  (arms/legs hidden by the row in front at that distance).
- **Sector culling:** 4 sectors × 90°, per-frame frustum culling, explicit
  bounding spheres. Crowd is always 32 draw calls.
- **No impostors exist:** `search_code "impostor"` = 0 code hits.
  `search_code "billboard"` = arena ad boards only. The MDickie reference
  in `docs/ui-themes/inventory/mdickie-indies.md` names the model to copy:
  "Audience Detail (Balanced = 3D near ring + 2D billboard cheap seats /
  Full 3D / 2D Billboards)". Open-work item 5 already names it: "crowd as
  impostors/instancing" — instancing is done, impostors are the future work.

### What to build (new code, in the crowd brick)

1. **Fan atlas:** render a handful of seated-fan variants to a canvas
   texture. Reuse the existing shirt system (24-colour palette + 4×4 canvas
   pattern atlas, `aPattern` shader patch), 8 skin tones, 7 hair colours,
   15% bald. One texture, shared — a handful of variants is enough at
   6–40 m.
2. **Impostor InstancedMeshes:** one quad (**2 tris**) per far fan,
   billboarded to the camera — or, cheaper, static-facing the ring, since
   fans face the ring anyway. Add **1–4 impostor meshes (one per sector,
   matching the existing frustum-culling split)**, not one mesh per fan.
   Keep the existing 32-mesh structure; impostors are additional, not a
   replacement for the instancing.
3. **Split at populate time** by the existing radius: near (r ≤ 16 m) keep
   the articulated instanced parts; far (r > 16 m) go to the impostor mesh.
   Keep the ramp-corridor and camera-side wedge exclusions applying to
   **both** sets.
4. **Keep the crowd alive:** bob/wave must still move impostors — reuse the
   existing per-frame matrix-element-13 bob write on the impostor
   instances. Arms, signs and phones stay near-only.
5. **Edit both HTML files byte-identical**, prove with
   `node scripts/build_web.cjs --check`.

### Exact files to edit

- `BANNON_v150.html` + `BANNON_v150.src.html` (the brick — see Step 1).
- No new asset files are needed for the atlas if it stays canvas-generated
  (same as the shirt/sign atlases today: zero asset downloads). If a baked
  atlas texture is added instead, its directory must be added to **both**
  `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` and
  `scripts/bundle_apk_assets.cjs`, or it 404s on the phone while working
  locally.

### Target numbers (arithmetic, not measured)

| Case | Near (articulated) | Far (impostor ~20 tris) | Total |
|---|---|---|---|
| Medium 3,000, at 110/fan | 581 × 110 = 63,910 | 2,419 × 20 = 48,380 | **~112,290** |
| Medium 3,000, at 227/fan | 581 × 227 = 131,887 | 2,419 × 20 = 48,380 | **~180,267** |
| Low 1,500, at 110/fan | 295 × 110 = 32,450 | 1,205 × 20 = 24,100 | **~56,550** |
| Low 1,500, at 227/fan | 295 × 227 = 66,965 | 1,205 × 20 = 24,100 | **~91,065** |

- **The ≤30k crowd target (plan target, not a repo-doc target) cannot be
  met by impostors alone:** at 110/fan the medium near set alone is
  63,910 tris — already 2.1× the target, before a single far fan. At
  20 tris/fan, 1,500 far fans would be exactly 30,000 — with zero
  articulated fans. To hit ≤30k, one of these must also happen: shrink the
  near radius well below 16 m (near-fan count at a smaller radius is **not
  measured** — do not invent it), cut total fans to ~270 at 110/fan
  (~130 at 227/fan), or cut per-fan cost far below 110 (e.g. 2-tri quads
  for far fans **and** a much smaller near set). Any of those is a bigger
  visual change than Steps 1/4, and needs an owner look-check, not just a
  census. If ≤30k is a hard requirement, the owner needs to see the
  empty-seat / close-up look before it lands.

### Verification

1. Standalone harness shots low/medium/high — `crowd.tris` per quality.
2. Fresh `phone_play` census (§0) — crowd group tris, heaviest meshes named.
3. Look-check: far impostors must not read as flat cards on the wide shot;
   near fans must still articulate (arms, signs, phones, wave).

### Risks

- Impostors look flat up close — that is why the split is at r ≤ 16 m and
  near fans stay articulated.
- Far fans lose arms/signs/phones and any wave unless the impostor bob is
  wired — wire it, or the far bowl goes dead.
- Cutting fan count leaves visibly empty seats — worst in the upper tiers
  on the wide shot.

## Step 3 — Keep instancing, keep animation cheap (protect, don't rebuild)

### What exists (measured) — the thing to preserve

- **32 instanced meshes, 32 draw calls, always:** 8 part kinds
  (torso, head, hair cap, seated thighs + shins, pivoted arms, signs,
  phone lights) × 4 sectors. Hosted census Nov 21:
  `Group > BANNON_CROWD_2K` = 679,662 tris, 32 meshes, **0 skinned**,
  71.9% of 945,734 total.
- **Animation, cheap by design:** bob writes matrix element 13 directly
  (no recompose); arms recompose only for fans whose angle moved, on
  alternating frames; heat from `window.__crowdHype` (`crowdReaction`) +
  `Crowd.momentum`; stadium wave via `startWave()`.
- **Hook:** `assets/js/bannon_kaykit.js` L163–170 (PR #171) — when
  `window.BANNON_CROWD_MODE === '2k'` and `window.BANNON_2K_CROWD.init`
  is registered, the 2K crowd owns the front row; otherwise it falls
  through to KayKit. Mode defaults to `'2k'` in every arena
  (`window.BANNON_CROWD_MODE`, persisted as `localStorage bannon_crowd_mode`).
  Kill switch: `BANNON_CROWD_2K.setEnabled(false)` restores the old crowd.
  Quality switch: `setQuality('low'|'medium'|'high')`.

### The other crowd — do not confuse the two systems

- **KayKit crowd** (`assets/js/bannon_kaykit.js`, `N_CROWD = 32` slots):
  9 crowd GLBs + 22 prop GLBs, progressive placement, **fighters-first
  deferral** (15 s ceiling — "the crowd is decoration", crowd must not
  compete with fighter creation; the old code leaked a full second crowd
  on every arena change). Old hosted census: KayKit fans 223 skinned /
  208k tris. **Keep KayKit opt-in; do not re-enable it as the default.**
  Its GLB parses are the slow part ("the crowd takes FOREVER to render",
  Mars, 2026-11-20).
- **2K crowd** (`BANNON_CROWD_2K`): instanced primitives, no GLBs, no
  skinning — this is the default to optimise.

### What to do / not do

- **Do:** keep the 32-mesh structure; add impostor meshes as 1–4 more
  (Step 2); keep bob via matrix element 13; keep arms near-only,
  alternating frames; keep `setQuality` / `setEnabled` as the only
  switches; keep fighters-first deferral for any GLB crowd path.
- **Do not:** per-fan meshes; skinning for fans, ever; per-frame recompose
  of every fan; loading crowd GLBs before fighters are settled; re-enabling
  the KayKit crowd as default.

### Verification

- Draw calls stay 32 (+ 1–4 impostor meshes) in the census; skinned stays
  0 for the crowd group; no long-task spike from crowd updates in
  `phone_play` (frame gaps >150 ms are reported by the harness).

## Step 4 — Device fan count + texture compression

### Fan count by device

- **Measured caps** (`docs/crowd/evidence/metrics.json`, v1.1.0):
  low 1,500 fans / 295 near / 340,294 tris; medium 3,000 / 581 near /
  679,662 tris; high 9,000 / 1,219 near / 1,988,958 tris. Default today:
  medium on every device (v1.1.0).
- **FIX 3 default (stated, unverified):** touch / `(pointer: coarse)` /
  mobile UA → `'low'` (1,500); desktop → `'medium'` (3,000).
  `BANNON_CROWD_2K.setQuality()` still overrides.
- **Gap in the code today:** no game code calls `setQuality()` — the only
  callers are harness scripts (`tools/harness/crowd_2k_capture.cjs` forces
  `'high'`; `tools/harness/crowd-2k/standalone_template.html` takes it
  from a URL param, default `'high'`). The live default is whatever the
  brick's internal default is, inside the unreadable HTML.
- **Implementation:** in the brick, set the default quality by
  `(pointer: coarse)` / mobile UA at init; wire an explicit settings call
  so the choice is visible and testable, not buried in the brick. Add the
  Crowd tab controls from `docs/arenas/ARENA_SUITE_WIRING.md` §2.2 —
  density slider, seating tiers, first-row distance, shirt palette,
  sign frequency, phone-light frequency — mirroring `FBannonCrowdSlot`
  field for field:
  `bEnabled`, `Density` (0.85, fraction of seats filled),
  `SeatingTiers` (3), `FirstRowDistanceFromBarricadeCm` (122, ≥4 ft),
  `Palette` (shirt colours), `SignFrequency` (0.1),
  `PhoneLightFrequency` (0.05), `ChairBack` / `ChairSeat`,
  `CrowdWeapons`, `bStanding` (standing-room crowd).
  `Density` is the creator-facing fan-count control — 0.85 of seats filled
  is the UE default; the web brick's low/medium/high caps are the
  runtime equivalent.
- **Savings (arithmetic):** medium → low saves 339,368 tris at 227/fan
  (679,662 → 340,294), ~165,000 at 110/fan. Fan count to 750 saves
  509,412 from medium at 227/fan — but three-quarters of seats empty,
  only defensible if the bowl is mostly out of frame.

### Texture compression

- **Crowd textures today are already cheap:** canvas-generated shirt/sign
  atlases, zero asset downloads. Keep that — do not replace the atlas
  with per-fan textures.
- **For shipped GLBs generally:**
  `node tools/assets/optimize_gltf.cjs --mode=texture --max=1024 <dir>`
  (WebP via sharp, geometry untouched, safe on rigs; verify by re-read).
  `--report` / `--dry` / `--gate` available; `--gate` exits 1 if any
  shipped GLB is still over `--budget` MB.
- **KTX2 is NOT wired — do not promise it.** The tool header states why:
  three r128's `GLTFLoader` already parses `EXT_texture_webp`; KTX2
  would need `KTX2Loader` + the Basis transcoder vendored and a zstd
  fallback path on the phone. Open-work item 5 says "KTX2/WebP" — only
  the WebP half exists. KTX2 is a separate item if the owner wants it.
- **Shader programs:** hosted census reported 75 programs; budget <60.
  Wave 5 reports no program count. Reduce via the shared atlas /
  shared materials, not per-fan materials. Check the program count in
  the next `phone_play` census — it is a census field, not a guess.

### Verification

- Harness `metrics.json` per quality (fan count, near fans, crowd tris).
- `phone_play` census: total tris, crowd group, shader programs <60.
- Look-check: bowl for empty seats at low on the wide shot.

### Risks

- Half-empty seats at low — worst in the upper tiers.
- A density slider that only changes the UE JSONs and never reaches the
  web brick — wire it through `setQuality` / `Density`, and prove it in
  the harness, not just in the spec.

## Step 5 — Cull / place from the real files

### What exists (keep)

- Sector frustum culling + bounding spheres (crowd brick).
- **Camera-side wedge, landed:** PR #354 (`92b3c3d`, 2026-11-22 16:08,
  "camera-side crowd cleared") dropped floor seats in a ±50° wedge on
  the camera side (+Z). Floor rows had run 5–15 m all the way round and
  the hard camera stands at z ≈ 10.3 m, inside them. That fix is in main;
  Wave 5 (16:44, after #354) still reports the **far** crowd too close,
  so the wedge did not address the far side.

### Placement numbers (measured — use these, not procedural radii)

| Item | Value | Source |
|---|---|---|
| Floor seats start | r 5.0 m out to the bowl's inner edge | `docs/evidence/crowd-2k-2026-11-20/HANDOFF.md` §1 |
| Ring posts | ±2.943 m | `tools/ring/BANNON_RING_2K.html`, `RING_HALF_2K = 2.943` |
| Rope span half | ±2.496 m | same |
| Barricade | 6.2 m sides, 8.6 m front (+Z), −8.5 m back (−Z), 1.10 m high | same, `BAR_X_2K` / `BAR_Z_FRONT_2K` / `BAR_Z_BACK_2K` |
| Creator barricade distance | 244 cm from ring (≥6 ft clearance) | `FBannonRingsideSlot.BarricadeDistanceFromRingCm`, `unreal/Content/Data/Arenas/*.json` |
| Creator first-row distance | 122 cm from barricade (≥4 ft) | `FBannonCrowdSlot.FirstRowDistanceFromBarricadeCm` |
| Bowl, Raw/SD | lower r 12→y0.5 to r 56→y8.3 (slope ~0.19); upper r 34→y8.55 to r 64→y14.7; scale 0.65, rotY −90° | `docs/crowd/CROWD_SOURCE.md` |
| Bowl, WM outdoor | lower r 32→y0.7 to r 70→y13.4 (slope ~0.33); upper r 50→y14 to r 90→y28; scale 0.50 | same |

- **The problem, in numbers:** closest floor fans sit ~2.06 m outside the
  posts / ~2.5 m outside the ropes. Floor seats at r 5.0 m are **inside**
  the barricade line (5.0 < 6.2 / 8.5 / 8.6), so the crowd sits *between*
  the ring and the barricade, and the far barricade sits behind the far
  crowd from the broadcast camera — consistent with "barricades not
  visible in that frame".
- **Fix (owner call on direction):** move floor seats out to at least the
  barricade line (6.2 m sides / 8.5–8.6 m front/back) — **or**, if the
  barricade is meant to be in front of the crowd, move the barricade in
  front of the floor seats and re-check the far frame. Use the ring-kit
  constants above, not the arena-profile JSON (see below).
- **Arena profile JSON cannot give coordinates:**
  `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` (37 profiles)
  has fields `part_hashes`, `part_slots`, `venue_size`, `template`,
  `show`, `announcer`, `menu_image`, flags — **zero** occurrences of
  crowd, barricade, ring, steps, distance, radius, seat, or floor.
  Wave 5 / item 6 say "place crowd + barricades + steps from the 2K26
  arena profile … not from the procedural crowd's radii" — that
  instruction **cannot be executed literally from this file**. Placement
  must come from the ring-kit constants + 2K19 bowl profiles above, or
  from resolving the profile `part_hashes` to GLBs, which no repo code
  does.
- **Stage-axis conflict — resolve before any re-placement:** the crowd
  brick assumes stage/ramp at **−Z** (`buildArenaStage: stageZ = -(HZ +
  8.5)`, bowl rotY −90°). With the 2K bowl attached the stage axis is
  **−X** (bowl attached at rotation 0, opening at −X — the arena lane's
  call, per `docs/crowd/CROWD_SOURCE.md`). The camera-side wedge was cut
  on +Z on the −X reading. Pick one axis and verify it in the **live
  frame**, not in the harness alone — the v1.1.0 scale bug (stageDir
  tilted 13–22° off −Z and the ramp check passed anyway) is the
  cautionary example.

### Exact files to edit

- Crowd seat radii / wedge: the `BANNON_CROWD_2K` brick (both HTML files,
  byte-identical) + `docs/crowd/CROWD_SOURCE.md` (record the new radii).
- Creator fields (UE / JSON): `unreal/Content/Data/Arenas/*.json`
  `crowd.firstRowDistanceFromBarricadeCm` (122) and
  `ringside.barricadeDistanceFromRingCm` (244) — per-arena, changeable
  without code.
- Ring-kit constants: `tools/ring/BANNON_RING_2K.html`
  (`RING_HALF_2K`, `BAR_X_2K`, `BAR_Z_FRONT_2K`, `BAR_Z_BACK_2K`) — only
  if the 2K constants themselves are wrong, not to tune one arena.

### Verification

- `phone_play` live-frame look-check: ropes, LED apron, mat, crowd
  distance, barricades visible in the frame. Harness shots alone do not
  prove placement (see the stage-axis bug above).
- Do **not** bundle placement into a decimation PR — it changes which
  fans are near / visible, so re-measure after it, separately.

## 6. Ring steps — verified: the owner is right, with one correction

**Short answer: steps are NOT in the 2K26 ring kit, and they ARE in the
creator arena as a changeable part. The earlier "no steps GLB" finding
was about the ring kit only.**

### Where steps live

| Layer | Steps? | Exact location |
|---|---|---|
| 2K26 ring kit (17 GLBs) | **No** | `tools/ring/BANNON_RING_2K.html` `GLBS` — mat, aprons, posts, turnbuckles, ropes, barricade, chairs, floor, mattress, titantron, LED apron. No steps stem, no steps file in `assets/models/2k26/index.json` arena list. |
| Creator arena — data | **Yes** | `FBannonRingSlot.SteelSteps` (`FBannonArenaPart`), `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h:229`, inside `FBannonRingSlot` (L207–231). |
| Creator arena — every arena JSON | **Yes** | `unreal/Content/Data/Arenas/*.json`, `ring.steelSteps`: `{"partId": "steps", "bEnabled": true, "primaryColor": "#5a5f66"}` — e.g. `bannon.json:286-290`, `wwe2k19_raw.json`, `wwe2k19_smackdown.json`. The one exception found: `theme_void_dojo.json` has `"bEnabled": false`. |
| Creator arena — UE builder | **Yes** | `unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp:248-260` (see below). |
| Creator arena — web/UE bridge | **Yes** | `src/data/arena_spec_bridge.ts:583` `steelSteps: part('steps', { primaryColor: '#5a5f66' })`; `tools/arenas/export_web_arenas.cjs:140,148` `steelSteps: part('steps', '#5a5f66')` (both cage and standard rings); void-dojo override L203 sets `base.ring.steelSteps.bEnabled = false`. |
| Creator arena — parts catalog | **Yes, as a catalog row** | `src/data/arena_parts_2k.ts:346-355`, id `wwe2k19_arena_steel_steps`, category `Ring`, label `Steel steps`, notes `The ringside steps.`, `bannonField: 'ring.steelSteps'`, `evidence: 'part-known-path-UNVERIFIED'`. |
| Creator arena — design doc | **Yes** | `docs/arenas/ARENA_CREATOR_DESIGN.md:17` (Ring: "… mat, steel steps, ropes …") and `:68` (Ring slot: "posts, ropes, pads, mat, aprons, LED apron, steps" → `ring` (`FBannonRingSlot`)). |
| Creator arena — wiring doc | **Yes** | `docs/arenas/ARENA_SUITE_WIRING.md:64` — "**Steel steps** and **LED apron** toggles". §2.2 Crowd tab is separate; the steps toggle is in the Ring section (§2.1). |
| Web ring GLB (Blender) | **Yes** | `tools/blender/build_bannon_ring.py:170-175` (see below); output `assets/ring/bannon_ring.glb`. |
| Generative prototype | Yes, prototype only | `tools/generative/world/arena_generator.py` — `RingSteps_1` (1.2×0.35×0.9) at (1.8, 0.175, 4.6), `RingSteps_2` (1.2×0.7×0.9) at (1.8, 0.35, 5.3), south side. **Not** the live ring kit. |

### The part itself — `FBannonArenaPart`

`unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h` —
every surface is an `FBannonArenaPart`: `PartId`, `bEnabled` (default
`true`), soft `Mesh` / `Material`, `OffsetCm`, `Rotation`,
`SizeCm` (0 = slot default), `PrimaryColor`, `SecondaryColor`,
`Emissive`, `Image`, `Led`, `Movie`. A slot with no mesh builds an
engine basic-shape placeholder at the correct real size; filling the
slot with art replaces it without a code change
(`docs/arenas/ARENA_CREATOR_DESIGN.md:76`).

### UE builder — exact placement (the changeable geometry)

`BannonArenaBuilder.cpp:248-260`:

```cpp
// steel steps at the two stage-side corners: 3 treads up to the apron
if (R.SteelSteps.bEnabled)
{
  for (float Sy : { 1.f, -1.f })
  {
    for (int32 k = 0; k < 3; ++k)
    {
      const float H = MatZ * (k + 1) / 3.f;
      AddPiece(TEXT("SteelStep"), &R.SteelSteps, BannonArenaShapes::Cube,
        FVector(-(Deck * 0.5f + 45.f + (2 - k) * 30.f), Sy * (Half - 60.f), H * 0.5f),
        FVector(30.f, 90.f, H), FRotator::ZeroRotator, TEXT("#5a5f66"));
    }
  }
}
```

- **Two sets** (Sy = +1 / −1), at the two stage-side corners, **3 treads
  each**, rising to the apron: tread k has height `H = MatZ·(k+1)/3`,
  size 30 cm (x) × 90 cm (y) × H, position
  x = −(Deck·0.5 + 45 + (2−k)·30) cm, y = Sy·(Half − 60) cm, z = H/2.
  `MatZ` is the mat height, `Deck` / `Half` are the ring deck
  half-extents (UE ring: 20 ft / 609.6 cm inside ropes, 30.5 cm apron).
  Colour `#5a5f66` (steel grey) is hardcoded as the fallback in the
  `AddPiece` call; the part's `PrimaryColor` is the changeable value.

### Web ring GLB — the other placement (do not mix the two up)

`tools/blender/build_bannon_ring.py:170-175`:

```python
# steel steps — ringside on the +X side, ascending toward the apron from the
# arena floor (y=-0.85) to mat level (y=0). Matches the UBannonArenaDefinition
# steelSteps part (#5a5f66). The engine's trimesh pass makes them real collision.
box("steel_steps_0", D(0.40, 0.28, 0.55), L(4.55, -0.71, 0.9), m_steel)
box("steel_steps_1", D(0.40, 0.28, 0.55), L(4.20, -0.43, 0.9), m_steel)
box("steel_steps_2", D(0.40, 0.29, 0.55), L(3.85, -0.145, 0.9), m_steel)
```

- **One set, +X side**, 3 boxes 0.40 × 0.28 × 0.55 m, at x 4.55 / 4.20 /
  3.85 m, y −0.71 / −0.43 / −0.145 m, z 0.9 m, ascending from arena floor
  (y = −0.85) to mat level (y = 0). Material `steel_steps`
  `#5a5f66`, metallic 0.8, roughness 0.4.
- Build: `blender --background --python tools/blender/build_bannon_ring.py -- assets/ring/bannon_ring.glb`
  (Blender 4.x; no add-ons, no textures; solid Principled materials).
  Header note: the web ring is rectangular 7.0 × 5.0 m, posts ±3.35 /
  ±2.35 m — **not** the UE square 20 ft ring — so the GLB follows the
  web numbers, and "if the web ring ever goes square, rebuild from the
  JSON numbers".
- **Discrepancy to resolve, not ignore:** the Blender web ring puts steps
  on the **+X side, one set**; the UE builder puts them at the **two
  stage-side corners**. They are two different placements for two
  different ring geometries. Wave 5's "ring steps placement unverified"
  is structural for exactly this reason — there is no single live steps
  placement to verify until one mode / one geometry is picked.

### How to change steps (owner-changeable, in order of ease)

1. **Per arena, no code** — edit `unreal/Content/Data/Arenas/<arena>.json`,
   `ring.steelSteps`: set `"bEnabled": true/false` (toggle),
   `"primaryColor"` (e.g. `"#5a5f66"`), or add `"offsetCm"` /
   `"sizeCm"` / `"rotation"` on the `FBannonArenaPart` to move / resize
   them. `theme_void_dojo.json` already does this with
   `"bEnabled": false`. Regenerate / re-export via
   `tools/arenas/export_web_arenas.cjs` if the JSONs are generated from
   the web values (it sets `steelSteps: part('steps', '#5a5f66')` by
   default — a hand edit to a generated JSON will be overwritten on the
   next export unless the exporter's default changes too).
2. **Global default, no code in the game** — change the default in
   `tools/arenas/export_web_arenas.cjs:140,148` and/or
   `src/data/arena_spec_bridge.ts:583` (`part('steps', …)`).
3. **UE geometry** — edit `BannonArenaBuilder.cpp:248-260`: tread count
   (`k < 3`), tread size (`FVector(30.f, 90.f, H)`), position formula,
   or the `#5a5f66` fallback colour. This is the UE/canonical placement.
4. **Web ring GLB** — edit `tools/blender/build_bannon_ring.py:173-175`
   (box sizes / `L(…)` locations), rebuild with the Blender command
   above. The engine's trimesh pass makes the steps real collision.
5. **Real 2K steps mesh (future)** — the catalog row exists
   (`wwe2k19_arena_steel_steps`), but its source is
   `pac/arena/ (subfolder UNVERIFIED)` and `bakedfileXX.cak (inner path
   TBD)`. The 2K steps file path is **not yet known** — do not claim a
   2K steps GLB exists, and do not invent a subfolder. When the
   extraction lane verifies it, the row's `evidence` becomes
   `layout-known` and `PartMesh` points at the converted GLB; until
   then the placeholder / Blender boxes are the steps.
6. **Creator UI toggle** — specified in
   `docs/arenas/ARENA_SUITE_WIRING.md:64` ("Steel steps and LED apron
   toggles") as part of the Ring section. I did **not** verify a live
   web-creator checkbox in a shipped UI file via read tools
   (`steelSteps` hits are in the bridge, exporter, UE code and JSONs
   only) — the changeable surface proven today is the arena JSON /
   bridge / exporter, plus the UE builder. If the web UI toggle is
   expected to exist, that is a wiring item to check in the live
   creator, not a fact I can confirm from the repo reads.

### Steps verification (closes "placement unverified")

1. Pick the live mode: 2K ring-kit mode (no steps GLB — steps must come
   from the creator slot) vs. web procedural ring (Blender GLB steps on
   +X) vs. UE builder (stage-side corners). Record which one the
   `phone_play` frame is actually showing.
2. Look-check the live frame: steps visible, on the correct side, at the
   apron, not floating / buried, and the fighter can stand on them
   (trimesh collision — Blender comment and UE `AddPiece` both imply
   real collision, but it is not proven by a playtest in the repo).
3. Resolve the +X-side vs. stage-side-corners discrepancy before
   re-placing crowd / barricades around the steps — the steps, crowd
   and barricade all move together in Step 5.

## 7. Order of work (one PR per step, measure before/after)

| # | Work | Gate to start | Gate to merge |
|---|---|---|---|
| 0 | Fresh `phone_play` census (§0) | — | `report.json` saved, groups/heaviest recorded |
| 1 | FIX 3: land tessellation + touch→low **if absent** (Step 1); if present, do nothing here | Census proves FIX 3 absent | Harness metrics + census: per-fan tris ~110, phone default low |
| 2 | Device fan count: medium→low on all devices if FIX 3 is present (Step 4) | Census proves FIX 3 present | Harness + census, look-check for empty seats |
| 3 | Crowd re-placement: floor seats out to barricade line, resolve −Z vs −X (Step 5) | Stage axis decided | Live-frame look-check: crowd distance, barricades visible |
| 4 | Far-fan impostors (Step 2) | Steps 1–2 measured | Harness + census: crowd group tris, look-check wide shot |
| 5 | Texture / programs: `--mode=texture --max=1024` on shipped GLBs, programs <60 (Step 4) | — | Census programs <60, no geometry change (re-read verify) |
| 6 | Ring steps: pick one placement, verify in live frame (§6) | Live mode identified | Look-check + collision playtest |
| 7 | Re-run `phone_play` (§0) + live phone look-check | All above landed | Census ≤150k total (or a revised budget with the owner's call), stick control / attacks at Wave 5 baseline or better |

### Standing rules (Bannon `HANDOFF.md`)

- **Branch → PR → merge, always.** Never push to main directly.
  Add-only, zero-conflict PRs, no force pushes.
- **CHECKPOINT.md first, updated after every step;** the repo is the
  save; resume, never restart.
- **No-temp-storage law:** nothing in `/tmp` or any wipeable location.
- **Deploy rule:** any runtime-built asset path must be added to **both**
  `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` and
  `scripts/bundle_apk_assets.cjs`, or it 404s on the phone while working
  locally.
- **Do not bundle** crowd placement into a decimation PR, or a steps
  change into a crowd PR. One change, one measurement, one PR.
- **Do not merge on a local census alone.**

## 8. What is still uncertain (do not present as fact)

- FIX 3 landed or not — unverified until a fresh census.
- Wave 5 crowd 198k — fits neither 110/fan nor 227/fan at a named quality.
- The 88,510 "fixed build" total in `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md`
  cannot contain a 1,500-fan crowd at either rate — unreconciled.
- 2K26 crowd geometry — disk-blocked, not extracted; no 2K26 crowd GLB
  path exists in the repo.
- 2K steps source path — `part-known-path-UNVERIFIED`, inner path TBD.
- Web-creator steel-steps checkbox — specified in the wiring doc, not
  verified in a shipped UI file by read tools.
- Whether the UE builder's stage-side-corner steps or the Blender web
  ring's +X-side steps is the placement the live game shows.
- Shader programs in Wave 5 — unreported (hosted census: 75, budget <60).

## Sources (all read via GitHub read tools, head `eb352e4` unless noted)

- `~/workspace/bannon-617k-tris-plan.md`, `bannon-tris-file-table.md`,
  `bannon-crowd-plan.md`, `bannon-ring-kit-plan.md`
- `docs/HANDOFF_CURRENT_WORK.md` — Wave 5, open-work items 5–6, FIX 3
- `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md` — FIX 3, camera-side wedge, fold
- `docs/crowd/CROWD_SOURCE.md` — 2K26 crowd disk-blocked, choice, measured
  harness numbers; `docs/crowd/evidence/metrics.json` — low/medium/high
- `docs/crowd/WORKLOG.md`, `docs/evidence/crowd-2k-2026-11-20/HANDOFF.md`
- `docs/playtest/2026-11-21/hosted_vm_census.json` — crowd 679,662 / 32
  meshes / 0 skinned, 71.9% of 945,734
- `assets/js/bannon_kaykit.js` — KayKit crowd, fighters-first deferral,
  2K hook L163–170, `BANNON_CROWD_MODE`
- `tools/harness/phone_play.cjs`, `tools/harness/crowd-2k/*`,
  `tools/harness/crowd_2k_capture.cjs`
- `tools/assets/optimize_gltf.cjs` — modes texture/full/simplify,
  WebP not KTX2, fingerprint verify
- `tools/decimate/decimate.mjs`, `tools/decimate/validate.mjs`,
  `tools/unirig/decimate_mesh.cjs`, `tools/assets/decimate_rigs.cjs`
- `docs/arenas/ARENA_CREATOR_DESIGN.md` — ring slot, `FBannonArenaPart`,
  world convention (1 UU = 1 cm, entrance −X, hard cam +Y)
- `docs/arenas/ARENA_SUITE_WIRING.md` — Ring §2.1 (steel-steps toggle),
  Crowd tab §2.2, evidence bands
- `src/data/arena_parts_2k.ts:346-355` — `wwe2k19_arena_steel_steps`
- `src/data/arena_spec_bridge.ts:583` — `steelSteps: part('steps', …)`
- `tools/arenas/export_web_arenas.cjs:140,148,203` — steelSteps defaults,
  void-dojo override
- `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h:207-231,229`
  — `FBannonRingSlot`, `SteelSteps`; crowd slot `FBannonCrowdSlot`
- `unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp:248-260`
  — steel-steps placement; `:263-270` ringside
- `unreal/Content/Data/Arenas/*.json` — `ring.steelSteps` in every arena
  JSON (e.g. `bannon.json:286-290`); `theme_void_dojo.json` `bEnabled: false`
- `tools/blender/build_bannon_ring.py:170-175` — web-ring steel steps boxes,
  Blender rebuild command
- `tools/generative/world/arena_generator.py` — prototype `RingSteps_1/2`
  only, not live
- `tools/ring/BANNON_RING_2K.html` — 17 GLBs, barricade constants, no steps
- `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` — 37 profiles,
  no crowd/barricade/steps fields
- `docs/2K26-SCALE.md` — `crowdFansScaled: 3000`
