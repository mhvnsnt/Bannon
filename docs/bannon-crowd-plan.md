# Bannon — crowd plan: FIX 3, builder, impostors, safest cut, placement

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357 merged 2026-11-22 16:45 UTC)
- Date: 2026-11-22
- Method: GitHub read tools only (`get_file_contents`, `search_code`, `list_commits`, `search_issues`). No local clone, no `phone_play` run, no code changes.
- Companion: `~/workspace/bannon-tris-file-table.md` (Step 1). All numbers below are labelled **measured** (a repo file/census), **stated** (prose in a handoff doc, no file behind it), or **arithmetic** (my calculation from a measured/stated rate — not a measurement).
- Headline: **FIX 3 cannot be verified in the live brick with the read tools available.** The doc record says it was folded in; the code that would prove it lives only in the 5.6 MB game HTML, which GitHub search does not index and `get_file_contents` will not return. Do not assume it landed, and do not assume it did not.

## 1. Did FIX 3 land in the live brick? — UNVERIFIED

### What FIX 3 is (stated, two doc sources agree)

- `docs/HANDOFF_CURRENT_WORK.md`, "Claude — THE PHONE PLAYTEST" (2026-11-21): "FIX 3 2K crowd (stays default per Mars): tessellation ~230 → ~110 tris/fan, touch devices default to 'low' (1,500 fans)."
- `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md`: "Folding `muse/claude-pickup-integration` into Claude's branch brought `BANNON_CROWD_2K` in. Its fans are procedural primitives, unlit, 6–40 m from camera, so the tessellation was cut to what that distance can show (torso 10→6 facets, head 7×5→6×4, hair 7×5→6×3, limbs 6→4: ~230 → ~110 triangles a fan) and the default quality follows the device: `(pointer: coarse)` / a mobile UA gets `'low'` (1,500 fans), desktop keeps `'medium'` (3,000). `BANNON_CROWD_2K.setQuality()` still overrides."
- Fold path (stated): `muse/claude-pickup-integration` → `claude/aaa-bannon-leg-stepping-sdwcjb` (fold commit `4670872`, 2026-11-21 15:19, touched `assets/js/bannon_kaykit.js` among others) → PR #357, merged 2026-11-22 16:45 UTC (`eb352e4`). So on the doc record, FIX 3 should be in main at head.
- The same section also gives a "fixed build" census: **88,510 tris, 2 skinned meshes, 68 textures** — versus the hosted (pre-fix) census of 960,817 tris / 246 skinned. That 88,510 total is **unreconciled**: at 110 tris/fan, low (1,500 fans) alone is ~165,000 tris; at 227/fan it is ~340,000. A total of 88,510 cannot contain a live 1,500-fan crowd at either rate. No breakdown of that 88,510 is recorded — do not guess (menu-only frame, culled frame, crowd off, and other explanations are all unstated).

### Why the live brick cannot be checked (measured, read-tool limits)

1. The crowd brick lives **only** embedded in `BANNON_v150.html` / `BANNON_v150.src.html`. Per `docs/evidence/crowd-2k-2026-11-20/HANDOFF.md`, brick v1.1.0 was appended before `</html>` in both files, byte-identical, 40,357 bytes (v1.1.0; the v1.0 brick was 54,475 B per `docs/crowd/WORKLOG.md`). There is **no standalone brick file in the repo** — `tools/harness/crowd-2k/` contains only `README.md`, `capture_standalone.cjs`, `standalone_template.html` (a stub, not the brick).
2. `get_file_contents` on `BANNON_v150.src.html` at head returns: "File BANNON_v150.src.html is too large to display (5603412 bytes)" — SHA `84109e1b415cad4af3a3288861a31b573a5ea465`. No line-range read is offered by the tool.
3. GitHub code search **does not index those files at all**. Proof: `buildArenaStage` is definitely in `BANNON_v150.src.html` (WORKLOG: "engine crowd/ramp geometry in `BANNON_v150.html`", `buildArenaStage: stageZ = -(HZ + 8.5)`), yet `search_code` for `buildArenaStage path:BANNON_v150.src.html` returns **0**, and the unqualified search returns 29 hits, all in docs. Likewise `BANNON_CROWD_2K path:BANNON_v150.src.html` = 0, `"pointer" path:BANNON_v150.src.html` = 0.
4. The FIX 3 strings appear in the repo **only in docs**: `"110 triangles"` = 1 hit (`docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md`); `"pointer: coarse"` = 1 hit (same file). No code file returns either string.
5. No commit message in the `BANNON_v150.html` / `.src.html` history names a crowd tessellation change (last 12/5 commits checked: ring kit #351, K26 #353, sculpt #354, rig adapter, wave-3 merges — no crowd-tessellation commit). `search_issues` for "crowd tris FIX 3" = 0. The last commit touching `docs/crowd/CROWD_SOURCE.md` is `a1cd740` (2026-11-20, v1.1.0 landing) — FIX 3 (Nov 21) never updated that doc's measured numbers.

### What the current defaults are, per the last measured brick (v1.1.0)

- `docs/crowd/CROWD_SOURCE.md` + `docs/crowd/evidence/metrics.json` (2026-11-20, standalone harness, real 2K19 bowl GLBs): quality caps **low 1,500 / medium 3,000 / high 9,000 fans; default medium**. Near fans (r ≤ 16 m): low 295, medium 581, high 1,219 (RAW) / 1,253 (WM). Crowd is always 32 draw calls.
- **If FIX 3 landed**, the defaults are instead: touch/coarse-pointer → low (1,500), desktop → medium (3,000), at ~110 tris/fan. **If it did not**, the defaults are still medium (3,000) at ~227 tris/fan on every device. Both cannot be true; the repo evidence available to read tools does not decide between them.
- No game code in the repo calls `setQuality()` — the only callers are harness scripts (`tools/harness/crowd_2k_capture.cjs` forces `'high'`; `tools/harness/crowd-2k/standalone_template.html` takes it from a URL param, default `'high'`). So the live default is whatever the brick's internal default is, inside the unreadable HTML.

### Arithmetic check on Wave 5's stated crowd (198k)

- Wave 5 (`docs/HANDOFF_CURRENT_WORK.md`, commit `2b48606`, 2026-11-22 16:44:58 — one minute *before* PR #357 merged): crowd **198,000 tris, stated-only**, no fan count, no quality, no census JSON.
- At 110 tris/fan, 198,000 ≈ **1,800 fans** (or 1,500 fans at 132/fan). At 227 tris/fan, 198,000 ≈ **872 fans**. Neither is a named quality cap (1,500 / 3,000 / 9,000).
- One real reduction *is* recorded between the Nov 20 harness and Wave 5: PR #354 (`92b3c3d`, 2026-11-22 16:08, "camera-side crowd cleared") dropped floor seats in a ±50° wedge on the camera side — see §5. That would push a fan count below the named caps, but no Wave 5 fan count was recorded, so this cannot be used to explain 198k. **Verdict: 198k is unreconciled under either FIX 3 scenario.**

## 2. Where the crowd is built

### The brick

- `BANNON_CROWD_2K` v1.1.0, single `<script>` block, appended to both engine HTML files. It wraps `buildArena`, `updateArenaAnim`, `crowdReaction`, `Crowd.updateMomentum`, `BANNON_KAYKIT._populate` / `.update` — zero edits to existing engine code (`docs/evidence/crowd-2k-2026-11-20/HANDOFF.md` §1–2).
- In a match: the mode defaults to `'2k'` in every arena (`window.BANNON_CROWD_MODE`, persisted as `localStorage bannon_crowd_mode`); PR #171 hook in `assets/js/bannon_kaykit.js` delegates to `window.BANNON_2K_CROWD.init(arenaGroup)` when the mode is `'2k'`. Kill switch: `BANNON_CROWD_2K.setEnabled(false)` restores the old crowd. Quality switch: `setQuality('low'|'medium'|'high')`.
- Fan parts — **8 part kinds × 4 sectors = 32 instanced meshes, 32 draw calls, always**: torso (tapered cylinder), head (sphere), hair cap, seated thighs + shins, pivoted arms, plus signs (~6% of near fans, 8 canvas designs) and phone lights (~8% of fans). Per-fan scale/lean jitter; shirt system is a 24-colour palette + 4×4 canvas pattern atlas (`aPattern` shader patch), 8 skin tones, 7 hair colours, 15% bald.
- Near/far split (already a sight-line LOD, not a quality cut): **near fans (world r ≤ 16 m) are fully articulated** with animated arms, shins, signs and phones; **far fans are torso + head + hair + thighs only** (arms/legs hidden by the row in front at that distance).
- Animation: bob writes matrix element 13 directly (no recompose); arms recompose only for fans whose angle moved, on alternating frames; heat comes from `window.__crowdHype` (`crowdReaction`) + `Crowd.momentum`; stadium wave via `startWave()`.
- Seats, measured from the real 2K19 bowl GLBs (`arstadium00029` Raw, `arstadium00022` SD, `arstadium00011` WM — PR #141):
  - Raw/SD: lower bowl r 12→y0.5 to r 56→y8.3 (slope ~0.19); upper r 34→y8.55 to r 64→y14.7. U-shaped, stage gap on bowl −X; centre aisles at x≈0 on the ±Z sides.
  - WM outdoor: lower r 32→y0.7 to r 70→y13.4 (slope ~0.33); upper r 50→y14 to r 90→y28, wrapping full-circle up top.
  - Floor (ringside) seats ring the ring in world coords, **r 5.0 m out to the bowl's inner edge**; ramp corridor kept clear (see §5).
  - Bowl transform (default, when the arena lane has not supplied one): scale **0.65** Raw/SD, **0.50** WM; rotY **−90°** (v1.1.0; gap faces −Z). The brick polls for `window.BANNON_ARENA_2K.getBowlTransform()` / `.bowlObject` and listens for `bannon:arena2k-ready`; otherwise it uses the defaults. It does **not** load any bowl GLB itself.

### Match vs. harness — how many fans are actually placed

| Setting | Fans | Near fans | Crowd tris (measured, v1.1.0, ~227/fan) | Source |
|---|---|---|---|---|
| Low | 1,500 | 295 | 340,294 | `docs/crowd/evidence/metrics.json` `after-low-wide` |
| Medium (v1.1.0 default) | 3,000 | 581 | 679,662 | metrics `after-medium-wide` / `after-medium-entrance` |
| High | 9,000 | 1,219 (RAW) / 1,253 (WM) | 1,988,958 (RAW) / 1,992,186 (WM) | metrics `after-wide` / `after-mania-high` |
| Old box crowd (before) | 227 | — | — (scene 11,848) | metrics `before-wide` |

- **Standalone harness** (`tools/harness/crowd-2k/standalone_template.html` + `capture_standalone.cjs`): stubs the engine globals, loads the brick byte-for-byte from the workdir (not the repo), loads the real 2K19 bowl GLB, quality from a URL param (default `'high'` in the template). 13 shots, ramp clear in every after shot.
- **In-Bannon capture** (`tools/harness/crowd_2k_capture.cjs`, coordinator-only, runs after the brick lands): boots the real game, starts PANTERA vs BANNON, then forces `setQuality('high')` + `setCrowdMode('2k')` for the AFTER shots, loading the Raw bowl GLB if the arena lane has not landed one. So in-Bannon evidence, where it exists, is at **9,000 fans**, not the game default.
- **In a real match**: the only match evidence is the Nov 21 hosted census (`docs/playtest/2026-11-21/hosted_vm_census.json`): `Group > BANNON_CROWD_2K` = **679,662 tris, 32 meshes, 0 skinned, 71.9% of 945,734 total** — exactly the medium 3,000-fan number at the v1.1.0 rate. That census predates FIX 3 and the ring-kit load. **No in-match fan count was recorded for Wave 5.**
- `docs/2K26-SCALE.md` also assumes 3,000 fans: `crowdFansScaled: 3000` in the scale harness status; fan scale ×1.08 about seat points (seated crown 1.25 m → 1.35 m).

## 3. Impostors / billboards / LOD for far fans — does any exist?

**No.** Except for the two LOD mechanisms already in place, there is no impostor / billboard / far-fan LOD code in the repo.

- `search_code` "impostor" (repo-wide): **0 code hits**. 22 hits total; the only relevant one is `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md` ("If the 2K crowd grows … it needs LOD/impostor cards for the far tiers — that is how 2K itself fields thousands of fans"). The rest are `box3d-0.1.0` shader samples, unrelated.
- `search_code` "billboard": 29 hits, all **arena ad boards** (`src/data/arena_parts_2k.ts`: ribbon / electronic billboard / stadium ad canvas sizes; `docs/arenas/ARENA_CREATOR_DESIGN.md`, `WWE2K_ARENA_SUITE_SPEC.md`), not crowd fans.
- `search_code` "Sprite" + crowd: 0 relevant hits.
- One **reference** (not Bannon code) names the exact pattern: `docs/ui-themes/inventory/mdickie-indies.md` cites a game's graphics setting "Audience Detail (Balanced = 3D near ring + 2D billboard cheap seats / Full 3D / 2D Billboards)". That is the model to copy; it is not implemented here.
- Open-work item 5 (`docs/HANDOFF_CURRENT_WORK.md`) already names it: "crowd as impostors/instancing" — **instancing is done** (32 instanced meshes); **impostors are the named future work**. Item 6: "real 2K26 crowd … as default, today's procedural crowd kept as an editable legacy preset".
- Existing LOD, already in place (do not re-build these): (a) far fans drop arms/shins (sight-line LOD, §2); (b) sector-split 4×90° with per-frame frustum culling and explicit bounding spheres; (c) bob writes one matrix element per fan per frame; arms recompose only on change, alternating frames.
- Generic decimation tooling exists but is **not wired to the crowd**: `tools/generative/mesh/lod_chain.py` (GLB LOD chains via fast-simplification / Open3D — for GLB assets, not procedural primitives) and `tools/assets/optimize_gltf.cjs` (named in item 5 for the kit/arena, not the crowd).

### What impostors would take, concretely

New code in the crowd brick — which means editing the embedded brick in **both** `BANNON_v150.html` and `BANNON_v150.src.html`, byte-identical, and proving the round trip with `scripts/build_web.cjs --check` (the build contract; see `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md` §2.1 — do not edit the dist alone):

1. **Fan atlas**: render a few seated-fan variants to a canvas texture (reuse the existing shirt palette / pattern atlas and skin/hair colours; a handful of variants is enough at 6–40 m). One texture, shared.
2. **One impostor InstancedMesh**: a quad (2 tris) per far fan, billboarded to the camera — or, cheaper, static-facing the ring, since fans face the ring anyway. Keep the existing 32-mesh count structure: add 1–4 impostor meshes (one per sector, matching the existing frustum-culling split), not one mesh per fan.
3. **Split at populate time** by the existing radius: near (r ≤ 16 m) keep the articulated instanced parts; far (r > 16 m) go to the impostor mesh. Keep the ramp-corridor and camera-side wedge exclusions applying to **both** sets.
4. **Keep the crowd alive**: bob/wave must still move impostors — reuse the existing per-frame matrix-element-13 bob write on the impostor instances. Arms, signs and phones stay near-only; far fans do not need them.
5. **Measure it**: standalone harness shots at low/medium/high (the harness already records `crowd.tris` per quality) + a fresh `phone_play` census with a per-group breakdown. The harness is the cheap proof; the phone census is the real proof. Do not claim a saving until both agree.

## 4. Safest immediate cut (no fresh phone census needed)

All savings below are **arithmetic from a measured rate**, not measurements. Two rates are in play because FIX 3 is unverified — keep them separate and do not mix them.

| Option | At 227 tris/fan (v1.1.0, measured) | At ~110 tris/fan (FIX 3, stated) | Risk |
|---|---|---|---|
| **A. Medium → low** (3,000 → 1,500 fans) | 679,662 → 340,294. **Save 339,368** | 330,000 → 165,000. **Save ~165,000** | Half the seats empty. Near fans 581 → 295. Visible gaps in the bowl, worst in the upper tiers on the wide shot. |
| **B. FIX 3 tessellation alone** (230 → 110/fan, fan count unchanged) | Medium 679,662 → ~330,000. **Save ~349,662**. Low 340,294 → ~165,000. **Save ~175,294** | Already done — save 0 | No fan loss. Coarser fans up close (torso 6 facets, head 6×4). Doc's own justification: fans are 6–40 m from the camera, so the cut is what that distance can show. |
| **C. Fan count to 750** | 170,250. Save 509,412 from medium / 170,044 from low | 82,500. Save ~247,500 from medium / ~82,500 from low | Three-quarters of seats empty at medium. Only defensible if the bowl is mostly out of frame. |
| **D. Near-only articulated + far impostors at ~20 tris/fan** (task target) | Near 581×227 = 131,887 + far 2,419×20 = 48,380. **Total ~180,267** (medium) | Near 581×110 = 63,910 + far 2,419×20 = 48,380. **Total ~112,290** (medium) | New code (§3). Far fans lose arms/signs/phones and any wave unless the impostor bob is wired. |
| **E. Same as D, at low** | Near 295×227 = 66,965 + far 1,205×20 = 24,100. **Total ~91,065** | Near 295×110 = 32,450 + far 1,205×20 = 24,100. **Total ~56,550** | Same as D, plus the empty-seat risk from A. |

### The ≤30k target, honestly

The task target is crowd **≤30,000 tris**. That target is **not in the repo docs** (no "30k" hit in `HANDOFF_CURRENT_WORK.md`); it comes from the parent plan. It cannot be met by far-fan impostors alone while keeping the current near-fan set:

- At 110/fan, the medium near set alone (581 fans) is **63,910 tris** — already 2.1× the target, before a single far fan.
- At 20 tris/fan for impostors, 1,500 far fans would be exactly 30,000 — with zero articulated fans.
- To hit ≤30k, one of these must also happen: shrink the near radius well below 16 m (near-fan count at a smaller radius is **not measured** — do not invent it), cut total fans to ~270 at 110/fan (~130 at 227/fan), or cut the per-fan cost far below 110 (e.g. impostor quads at 2 tris/fan for far fans *and* a much smaller near set). Any of those is a bigger visual change than A or B, and needs a look-check, not just a census.

### Recommended order (safest first)

1. **Verify FIX 3 with a fresh `phone_play` census** (per-group tris + fan count + quality). This is the one measurement that decides everything below. If FIX 3 is *not* in the live brick, landing it (option B) is the safest big cut available: ~350k saved at medium, no fan loss, already doc-approved by Mars ("stays default").
2. **If FIX 3 *is* in the live brick**, the phone already defaults to low — changing the default does nothing on phone. The next safe cut is **medium → low on all devices** (desktop currently keeps medium): ~165k saved at the 110-rate, at the cost of half-empty seats.
3. **Then impostors for far fans** (option D/E, §3) — the durable fix, and the one open-work item 5 names. Do it after, not before, the census, so the before/after is measured.
4. **Do not** decimate the ring/arena to the stated 323k/233k split, or assume Wave 5's 198k crowd is already low — Step 1 flags R1/R2/R3 as unreconciled, and §1 above shows 198k fits neither rate at a named quality.

## 5. Placement: crowd distance, barricades, steps, and the arena profile

### Where the numbers actually are

- **Floor seats start at r 5.0 m** (crowd HANDOFF doc §1: "Floor (ringside) seats ring the ring in world coords (r 5.0 m out to the bowl's inner edge)"). Ring posts are at **±2.943 m** (2K26, `tools/ring/BANNON_RING_2K.html`, `RING_HALF_2K = 2.943`; rope span half 2.496 m). So the closest floor fans sit **~2.06 m outside the posts / ~2.5 m outside the ropes** — that is the geometry behind "crowd sits right behind the far ropes".
- **Barricade** (`tools/ring/BANNON_RING_2K.html`): `BAR_X_2K = 6.2` m (sides), `BAR_Z_FRONT_2K = 8.6` m (+Z), `BAR_Z_BACK_2K = -8.5` m (−Z), height 1.10 m. The barricade GLB is the full ring in one file (48,448 tris, 24 meshes, measured in Step 1). Floor seats at r 5.0 m are **inside** the barricade line (5.0 < 6.2 / 8.5 / 8.6), so the crowd sits *between* the ring and the barricade. The far barricade sits behind the far crowd from the broadcast camera — consistent with "barricades not visible in that frame", though the frame itself was not preserved in the repo to check.
- **Camera-side fix already landed**: floor rows ran 5–15 m all the way round and the hard camera stands at **z ≈ 10.3 m, inside them** (`docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md`). PR #354 (`92b3c3d`, 2026-11-22 16:08, "camera-side crowd cleared") dropped floor seats in a **±50° wedge on the camera side (+Z)** — explicitly *not* "opposite the stage", because with the 2K bowl attached the stage axis is −X. That fix is in main; Wave 5 (16:44, after #354) still reports the *far* crowd too close, so the wedge fix did not address the far side.
- **Ring steps: there is no live asset to place.** The 2K26 ring kit lists 17 GLBs in `tools/ring/BANNON_RING_2K.html` — none is steps, and Step 1's arena index has no steps file. The only steps coordinates in the repo are in a generative prototype, `tools/generative/world/arena_generator.py`: `RingSteps_1` (1.2×0.35×0.9) at (1.8, 0.175, 4.6), `RingSteps_2` (1.2×0.7×0.9) at (1.8, 0.35, 5.3), south side — **not** the live ring kit. "Steps placement unverified" is therefore structural: there is nothing placed to verify.
- **Chairs**: `arena_chair` (352 tris) / `stadium_chair` (152 tris) ship but are **NOT placed** by the ring brick — "placement belongs to the crowd layout, which is jsfb-driven" (`tools/ring/BANNON_RING_2K.html`, `docs/2K26-RING.md`). The crowd brick places fans, not chairs.

### The arena profile file does not contain placement

- `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json`: **37 profiles**, fields are `part_hashes`, `part_slots`, `venue_size` (NORMAL / LARGE VENUE), `template` (DEFAULT / SMALL VENUE / NXT / GM METLIFE), `show`, `announcer`, `menu_image`, flags. **Zero occurrences** of crowd, barricade, ring, steps, distance, radius, seat, or floor (case-insensitive grep over the whole 94,566-byte file).
- Wave 5 / open-work item 6 say: "Place crowd + barricades + steps from the 2K26 arena profile (`assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json`), not from the procedural crowd's radii." **That instruction cannot be executed literally from this file** — it yields venue size and template only, not coordinates. Placement must come from the 2K26 ring-kit constants (§5, above: posts ±2.943 m, barricade 6.2 / 8.6 / −8.5 m) + the 2K19 bowl profiles (§2), or from resolving the profile `part_hashes` to GLBs — which no repo code does.
- **Stage-axis conflict to resolve before any placement change**: the crowd brick assumes the stage/ramp at **−Z** (`buildArenaStage: stageZ = -(HZ + 8.5)`, bowl rotY −90°). `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md` says with the 2K bowl attached the stage axis is **−X** (bowl attached at rotation 0, opening at −X — the arena lane's call, per `docs/crowd/CROWD_SOURCE.md` open item). The camera-side wedge was cut on +Z on the −X reading. Any crowd/barricade/steps re-placement must pick one axis and verify it in the live frame, not in the harness alone — the v1.1.0 scale bug (stageDir tilted 13–22° off −Z and the ramp check passed anyway) is the cautionary example.

## Ordered next steps

1. **Fresh `phone_play` census on main at head** (per-group tris, crowd fan count + quality + `BANNON_CROWD_2K.status()`, fighter/ref GLBs, heaviest meshes *with names*). This closes: FIX 3 landed or not, Wave 5's 198k, the 88,510 fixed-build total, and the Step 1 flags R3/R5/R6. Nothing below should be claimed as a saving until this exists.
2. **If FIX 3 is absent: land it** (tessellation 230→~110/fan + touch→low default) in the brick in both HTML files, byte-identical, with `build_web.cjs --check`. Expected saving (arithmetic): ~350k at medium, ~175k at low. No fan loss.
3. **If FIX 3 is present: drop desktop medium → low as well**, or thin fans uniformly to low on all devices. Expected saving (arithmetic, 110-rate): ~165k. Look-check the bowl for empty seats first.
4. **Re-place the far crowd**: move floor seats out from r 5.0 m to at least the barricade line (6.2 m sides / 8.5–8.6 m front/back) — or, if the barricade is meant to be in front of the crowd, move the barricade in front of the floor seats and re-check the far frame. Use the ring-kit constants, not the arena-profile JSON (it has no coordinates). Resolve the −Z vs −X stage axis first.
5. **Build far-fan impostors** (§3): fan atlas + 1–4 sector impostor InstancedMeshes, split at r ≤ 16 m, bob/wave preserved. Target (arithmetic): medium crowd ~112k at the 110-rate, ~180k at the 227-rate — still above the ≤30k plan target, so pair it with step 3 and a smaller near radius, and re-measure.
6. **Steps**: decide whether ring steps get a 2K asset (none exists in the kit) or a procedural one (the arena-generator boxes at (1.8, 0.175, 4.6) / (1.8, 0.35, 5.3) are the only coordinates in the repo). Until that decision, "steps placement unverified" cannot be closed.
7. **Do not** treat the ≤30k crowd target as achievable by impostors alone — see §4. If ≤30k is a hard requirement, the near-fan count/radius and total fan count must be cut as well, and the owner needs to see the empty-seat / close-up look before that lands.

## Sources (all read via GitHub read tools, head `eb352e4` unless noted)

- `docs/crowd/CROWD_SOURCE.md` — v1.1.0 choice, measured harness numbers, defaults, bowl profiles, stage-axis open item
- `docs/crowd/evidence/metrics.json` — per-quality fan/tris/near-fan counts (low 340,294 / medium 679,662 / high 1,988,958)
- `docs/crowd/WORKLOG.md` — v1.1.0 work, −Z correction, stageDir scale bug, height gate
- `docs/evidence/crowd-2k-2026-11-20/HANDOFF.md` — brick size/placement, seat radii, bowl transform, honest gaps
- `docs/HANDOFF_CURRENT_WORK.md` — FIX 1–5 + fold, Wave 5 (617,185 / crowd 198k), open-work items 5–6
- `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md` — FIX 3 tessellation + touch default, camera-side wedge fix, Raw arena 233,531 tris, fold resolution
- `docs/playtest/2026-11-21/hosted_vm_census.json` — crowd 679,662 tris / 32 meshes / 0 skinned, 71.9% of 945,734; heaviest meshes 60,417 / 60,354, names blank
- `tools/harness/crowd-2k/standalone_template.html`, `tools/harness/crowd-2k/capture_standalone.cjs`, `tools/harness/crowd_2k_capture.cjs` — harness vs in-Bannon placement, quality handling
- `tools/ring/BANNON_RING_2K.html` — barricade lines 6.2 / 8.6 / −8.5 m, posts ±2.943 m, chairs not placed, no steps GLB
- `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` — 37 profiles, no crowd/barricade/steps/distance fields (0 hits)
- `assets/js/bannon_kaykit.js` — PR #171 hook delegating to `BANNON_2K_CROWD.init` when mode is `'2k'`
- `docs/2K26-SCALE.md`, `tools/scale/scale_table.json` — crowd scale ×1.08, `crowdFansScaled: 3000`
- `~/workspace/bannon-tris-file-table.md` — Step 1 table; flags R1–R8, esp. R3 (198k vs 340k/680k), R5 (Wave 5 total below Nov 21 census)
