# UNIVERSAL RIG — MASTER PLAN

**Order:** Mars, 2026-11-22 ~11:31 — ALL models in the game, new and existing,
go on ONE universal rig/skeleton, the 2K26 way: same skeleton, scaled to each
body, so every character can do every animation.

**Inventory snapshot:** branch `muse/web-upgrade` @
`01a1b60ff01ef47df874e9412206783ec2fad7da`, 2026-11-22 ~12:30 EST.
`src/data/model_sources.json` @ `95e08371` (220 chars, 422 entries).
Counts below come from the live repo tree + `model_sources.json` + direct GLB
inspection (44 local re-rigged outputs, 18 local source/reference GLBs, 37
remote GLB header inspections via Range requests — no model downloads).
Machine-readable per-file inventory: `INVENTORY.json` in this workdir.
Progress tracker: `TRACKER.md` / `TRACKER.json`.

**Status words used here:** DONE = on the 175-joint rig, upright frame, gates
passed, merged. Nothing is called "perfected" anywhere in this program —
that word is Mars's call only.

---

## 1. The model: what 2K26 does (and what Bannon does differently)

This section is the program's model, taken from Claude's handoff docs in the
repo — not re-derived. Sources: `docs/rig-mechanics/UNIVERSAL_RIG.md`,
`docs/2K26-SCALE.md`, `docs/model-mapping/auto-rig/locomotive-perfected-template.md`
(the pipeline), PR #333 (the deform fix).

### 1.1 One shared skeleton

2K26 has ONE universal rig in two variants (male / female). Every 2K26
character shares the same 175-joint core skeleton — same names, same
hierarchy, same order (verified across 97 GLBs / ~40 characters in
UNIVERSAL_RIG.md). The male and female variants differ on 70 joints
(fingers ~0.85×, shoulders narrower, torso helpers reshaped, face
per-person). Everything else — spine, legs, arms — is identical across
every body type. Per-attire extras are always simulation chains appended
after the core: `Hair_b*` and `Ct_sim_*`.

The 175-joint core (canonical male = Cody Rhodes):
- Root/util (11): `vector`, `J_Root`, `J_Dock`, `J_Opponent`, `J_Cam_Offset`,
  `J_Cam1/2` (+fov), `J_FootIK_R/L`, `J_anim_origin`
- Spine (6), face (9), arms ×2 (8 + 58 finger joints), legs ×2 (10),
  collar RBF drivers (8), `H_*` helper bones (~75, NOT keyframed: twist,
  muscle/volume, jiggle, corrective, shoulder pads, traps, foot duplicates)

Older games' rigs are SUBSETS of the 2K26 rig — the helper layer grew over
the years; the animated `J_*` core is stable. That is why the retarget works
by name: older sources map their joints onto the core and the missing
helpers get zero weights until 2K26 clips drive them.

### 1.2 Per-body scaling — the 2K26 way AND the Bannon rule

2K26 stores every wrestler at the SAME height (~1.96–2.04 m) on one
normalized rig and scales each character at runtime by their height stat:
`scale = billed_height / crown_height` (crown = skull top, hair excluded).
The skeleton is identical for every character; **proportions live in the
mesh vertices, not the skeleton** (2K26-SCALE.md).

Bannon adds one hard rule on top of that, from the PR #333 deform fix:

> **NEVER bend a real model to a normalized body.** The engine measures each
> bound model's OWN segment lengths (`__refreshModelSeg` → `f._modelSeg`,
> world meters at bind fit scale, via the retarget's own bone map) and
> rebuilds the physics joints from those lengths. Auto shape presets skip
> blendshapes + bone scale on real GLBs. Double-applying normalized presets
> deforms real models — Locomotive's barrel chest (chest 1.42×, shoulders
> 1.50×) was the engine inflating a build the real 2K26 GLB already had.

**Synthesis for this program — the rig is universal, the fit is per-body:**
- Re-rig waves transfer weights onto the universal skeleton and preserve the
  mesh bytes exactly (gate V4). They do NOT rescale, reshape, or normalize
  any mesh.
- Per-body fit is a runtime/engine concern, already built: `CHAR_TARGET_HEIGHT`
  + the `BANNON_SCALE_2K` brick (billed/crown scale) + `_modelSeg` (measured
  segment lengths for physics). Re-rig waves record per-model measurements
  (`measured_height_m`, `scale`, `target_height_m` in `model_sources.json`)
  — they do not invent them.
- The female variant (70 differing joints) is a reference-skeleton choice
  at retarget time, not a mesh edit: female characters retarget against the
  female reference bind pose. (The current pipeline uses the fixed-Cody male
  reference for all files; the female reference is a known gap — see §6.)

### 1.3 The pipeline (perfection template, summarized)

Full method: `docs/model-mapping/auto-rig/locomotive-perfected-template.md`
(PR #302). Tools live in the repo at `tools/rigging/auto-rig/` (post-PR #337,
which merged the tilt-fix lane's patched tools):

| Step | Tool | What it does |
|---|---|---|
| Retarget | `retarget_named.py` | Named weight transfer onto the fixed-Cody 175 reference: identity → ancestor (helpers) → position (`.pac` m\* joints, upright sources only) → strip `vector` → stray repair (upright only) → merge to top-4 + renormalize. Skeleton + IBMs verbatim from the reference. Mesh bytes identical. Morph targets remapped; animations dropped. |
| Validate | `validate_retarget.py` | V1–V9: 175 joints = core175 set; IBMs byte-identical to reference; weights sum to 1, no NaN; POSITION bytes identical; A7 skin-complete (0 zero-weight verts); joint-centroid median < 150 mm; rest identity < 1e-5 m; truncation report; morph targets byte-identical. |
| Flip check | `check_flip_symptoms.py` | L/R siding, toe-stub distance, stub centroids, hand→thigh weights, face spread. |
| Pose test | `pose_test.py` (+ `pose_universal.py`) | Flexion is local Y NEGATIVE on this rig (X = twist). Max displacement < 1.5 m, no blades. |
| Clip playback | `verify_clip_playback.py` | Real 2K26 clip plays on the retargeted rig without explosion. |
| Spike check | `find_spikes.py` | Worst per-joint-group spread < 0.07 m (arbiter for shoulder repair). |
| Shoulder repair | `repair_pac_shoulder.py` (v7) | Smooth-falloff repair for `.pac` shoulder damage. NEVER hard-cut weights. |
| KoC2 repose | `repose_koc2.py` | T-pose → A-pose transfer for KoC2 sources. |
| Gates | `run_gate.py` / `verify_gate.py` | A0 indices, A1 structure, A5 normals/winding ≥99%, A7 skin-complete, A2 UV (`.mdl` only). |
| Renders | `render_retargeted.py` + Blender | Bind + posed renders for EVERY file, look-checked by eye. Posed renders are the arbiter — bind renders alone don't count. |

Reference rig: the ZYX-fixed Cody (`converted-fixed/cody_default.glb` —
verify upright before use: J_Head y ≈ 1.776 m, J_Foot y ≈ 0.099 m).
Core joint list: `tools/rigging/auto-rig/core175.json` (in repo).
Skeleton reference: `tools/rigging/auto-rig/skeleton_ref_26.json` (in repo).

**Frame rule:** `.mcd` sources are usually INVERTED (head y ≈ 0.398 m,
feet y ≈ 2.073 m); `.pac`/JBOY sources are usually upright — but frame
varies per file (one sampled 2K23 `.mdl` was upright). Measure every file;
the position-remap and stray-repair steps are frame-gated to upright
sources only. Never assume frame from source type.

---

## 2. Inventory — what is in the repo

### 2.1 Headline counts

| Population | Files | Where |
|---|---|---|
| **Wired character models** (in `model_sources.json` + legacy defaults) | **430** | `assets/models/` 358, `assets/characters/` 72 |
| `assets/retargeted-2k26rig/` (already on 175, unwired, stored as 2 MB parts) | 5 | `assets/retargeted-2k26rig/` |
| Unwired character GLBs (superseded variants, dupes, raw) | 137 | loose root 103, `assets/characters/` 14, `2k26/` dupes 16, `mdickie_char/` 3, `face/` 1 |
| Non-character GLBs (env, arena, weapons, props, parts, crowd, anims) | 471 | `env/` 310, `arena/` 39, `weapons/` 60, `arena_props/` 23, `props/` 18, `parts/` 9, `crowd/` 9, `anims/` 3 |
| Root Tripo / Sketchfab (`models/Models tripo3d/`, unwired) | 36 | repo root `models/` |
| **Total GLB files in repo** | **1,079** | 952 `assets/models/` + 86 `assets/characters/` + 36 root `models/` + 5 retargeted |

The re-rig program covers the **430 wired files**. Everything else is either
out of scope (non-characters), superseded (unwired variants — re-rig the
wired file only), or incoming (Tripo + new landings enter via the
coordination spec, §5).

`model_sources.json`: 220 characters, 422 entries → 421 unique paths
(`the_cubist_vader_raw_12.glb` is wired twice: THE_CUBIST + VADER) + 9
legacy-default paths = 430 wired files. All 430 paths exist in the tree
(0 missing). MODEL_LIBRARY was reported as 418 pairs; the 4-gap vs 422
entries is a wiring-count question for the generator lane, not a rig issue.

### 2.2 Wired files by state (the classification)

| Class | Files | Meaning |
|---|---|---|
| DONE | 58 | On the 175 rig, upright, gates passed, merged. |
| VERIFY | 1 | On the 175 rig + upright by inspection; gates not yet run. |
| LIGHT | 69 | Joint set IS the 175 core, but inverted frame (old converter). Skeleton/IBM swap + identity weights. |
| FULL | 293 | Full named weight transfer onto the universal rig. |
| LEGACY | 9 | Legacy-default fallbacks (Mixamo 58). Re-rig last, only if they stay wired. |
| **Total to do** | **371** | LIGHT 69 + FULL 293 + LEGACY 9 (+ 1 VERIFY gate run) |

DONE breaks down as: tilt-fix 44 (PR #338, merged — the hunt-72 set:
10 KoC2, 3 VPW2, 3 ex-175, 28 assorted 2K19–2K26 mods; 42 chars) +
Locomotive 7 (PR #302, named retarget) + Sting 7 (PR #315, auto-rig).
Verified this lane: all 44 local tilt-fix outputs are exactly 175 joints,
175/175 core match, 0 extras, head Y 1.776 (upright); the merged
Locomotive / Sting / Raja files re-verified remotely on the branch.

### 2.3 Wired files by population (current rig, measured)

Joint counts below are the `model_sources.json` rig labels, SPOT-CHECKED by
direct GLB inspection (37 remote samples + 18 local files). Labels matched
the files in every sample. Bone-name samples are from the inspected files.

| Population | Files | Current rig (measured) | Frame | Class / wave |
|---|---|---|---|---|
| 2K26 stock + mods, exact 175 | 69 + 3 done | 175 joints, core 175/175. Names: `vector, J_Root, J_Dock, J_Opponent, J_Cam_Offset…` | INVERTED (head y 0.398) on all 3 samples | LIGHT / W1 |
| 2K26 stock + mods, supersets | 65 + 7 done | 177–1053 joints, core + `Hair_b*` / `Ct_sim_*` extras. Samples: 344j core 175/175; 883j core 175/175; 219j core 175/175 | INVERTED (`.mdl`) | FULL / W2 |
| 2K23 mods | 40 + 5 done | 130–670 joints. Sample 199j: core 145/175 (missing H_* helpers). 2K23 rig is a subset of 2K26. | varies (sample upright) | FULL / W3 |
| 2K25 mods | 30 + 2 done | 199–597 joints. Sample 209j: core 149/175. | INVERTED (sample) | FULL / W3 |
| 2K24 mods | 11 + 4 done | 128–538 joints. Sample 209j (SES_HEAD Orton retro): core 149/175 — missing 26 H_* helpers. | INVERTED (sample) | FULL / W3 |
| 2K19 mods | 37 + 1 done | 433–811 joints (`.pac`/JBOY m\* joints). Sample 716j: core 83/175, 633 extras. | UPRIGHT (sample) | FULL / W4 |
| JBOY (2K19/2K20/2K21) | 2 + 4 done | 433–635 joints. Sample 591j: core 83/175, 508 extras. | UPRIGHT (sample) | FULL / W4 |
| 2K22 mods | 5 + 4 done | 130–337 joints. Sample 130j: core 120/175. | UPRIGHT (sample) | FULL / W4 |
| 2K skeleton (KRAY_Z, GTA+2K) | 1 | 199-joint 2K skeleton | — | FULL / W4 |
| KoC2 | 2 + 10 done | 55 joints. Names: `j1_pelvis, j26_hip_R, j27_knee_R…` (both remaining files sampled: 55j, core 0). | — | FULL / W5 |
| Mixamo-style (WH / Tripo / AshLane / Bannon originals) | 70 | 22 / 49 / 50 / 52 / 58 / 73 joints + `2 skins × 52`. Samples: 58j `mixamorig:*`; 73j bare `Hips/Spine…` + `LeftBreast`; 2×52 `Hips/Spine…`; 22j rigid-part. | upright | FULL / W6 |
| WH body rig (DOC_FRANK etc.) | 3 | 178-joint WH rig (`leg left butt, root ground, Hips…`); 22-joint WH-Canonical. | upright | FULL / W6 |
| Static (no skeleton) | 25 | `skins: []` — confirmed on sample. 17 WH Tripo attires, 4 No Mercy dropins, 3 BANNON originals, 1 MDickie. | n/a | FULL / W7 (auto-rig) |
| GTA V ped (RONYE) | 1 | 98 joints. Names: `SKEL_ROOT, SKEL_Pelvis, SKEL_L_Thigh…` | — | FULL / W8 |
| Tekken 8 (TRAP_SHINOBI) | 1 | 2 skins, 326 + 344 joints. Names: `Root, Top, Trans, Rot, MUKI, Hip…` | — | FULL / W8 |
| Legacy defaults | 9 | Loose-root Mixamo 58s (`*_repaired`, `*_skinned`, `_HQ`, `_v2`). | upright | LEGACY / W9 |
| VPW2 | 0 + 3 done | All 3 VPW2 files already on the 175 rig (in the tilt-fix 44). No VPW2 work remains in-repo. | — | DONE |

### 2.4 Populations NOT in the wired 430 (for completeness)

- **`assets/retargeted-2k26rig/` (5 files, unwired):** cain_elias,
  cornerstone, kinpo, michiko, titan — retargeted by the rig-mechanics
  proofset (Blender rename-in-place, NOT the template pipeline). All 175
  bones, rest Δ 0.0000 m. Skin health (measured): Cain / Kinpo / Michiko
  healthy; Cornerstone partial (hands unweighted — fingers rigid);
  **Titan BROKEN (spine-only skin — 4 of 52 source joints weighted; limbs
  cannot pose until re-skinned).** Wave 0 verifies all 5 against V1–V9 and
  decides: wire the 3 healthy ones (they are NOT the wired defaults today)
  or re-run them through the template pipeline; Titan needs a full re-skin
  (Wave 7 auto-rig work); Cornerstone needs a hand re-skin.
- **Unwired character GLBs (137):** do NOT re-rig. The 103 loose-root files
  are superseded variants (`_repaired` / `_rigged` / `_rig28` / `_skinned` /
  `_rigready` / `_v2` / `_HQ` / unrigged originals) of wired characters —
  re-rig the wired file only. The 16 `2k26/` dupes are `__bakedfile01`
  versions of wired stock + 5 attire-only 2019 defaults (headless — no
  baseModel in the pull; re-pull with base models before wiring). The 14
  `assets/characters/` files are WH `_rigged_wh` / `_unrigged_wh` variants
  + 3 parts (kray_z head/teef, pantera tail). The 3 `mdickie_char/` files
  are raw MDickie models (static, absurd POSITION bounds — see §6).
- **Non-character GLBs (471):** env, arena, weapons, props, parts, crowd,
  anims. Out of scope for the rig program. (Crowd models ARE rigged —
  41-joint sample — but they are instanced background figures, not
  fighters; the crowd program owns them.)
- **Root `models/Models tripo3d/` (36):** Tripo generations (BANNON/MAIME
  v1–v4, Cody ×3, Onyx ×4, crash_dummy) + 6 Sketchfab 2K22 rips (Rhea,
  Brock, Damian Priest, Goldberg, Cole, zombie ref) + 2 UUID files + props.
  All unwired; 2 sampled are static (`skins: []`). One file is a 0-byte
  blob (`BANNON_alt_rigready.glb` — corrupt/placeholder). These enter via
  the Tripo wire-up lane under the coordination spec (§5) — they are NOT
  counted in the 430.
- **Procedural:** `wrestler_base.glb` (49-joint bare Mixamo names),
  `wrestler_base_rig28.glb` (58-joint `mixamorig:`, despite the name),
  `xbot.glb` (65/64-joint Mixamo reference — leave alone). The Three.js
  procedural segment system is code, not GLBs. Procedural goes LAST (§3,
  Wave 9) and stays the legacy fallback — real models are always the
  default.
- **Incoming (not in repo yet — enter via §5, do NOT count in waves):**
  pwm-free/ 160 mod entries (round-1 44 + round-2 27 + earlier 89) in
  workspace staging; ~78 pre-extracted 2K26 `.mcd`s (archive.org + PWM
  backports, ~25 stock base models — Mars confirmed the pull-in 2026-11-22
  ~12:35); 2K26 stock Tier-4 files as the unpack lands (894 of 936 audit
  models gated); the 27 round-2 mods queued behind the 45; the 591 audit
  people being wired as playable characters (roster entries + movesets
  now, models as Tier-4 files land). All new conversions target the
  universal rig directly — no model lands on a non-175 rig from here on.

---

## 3. Waves — order, sizing, pipeline variant

Order follows Mars's sequence: 2K26 stock first (it's the base), then mods,
KoC2, VPW2 (already done — no wave), Tripo, procedural last. Sizing is rough
lane-days, calibrated on the tilt-fix lane (44 files across 3 sub-lanes +
coordinator in ~half a day, renders + gates included) and Locomotive
(7 files in ~1 lane-day). A "lane-day" is one lane's full working day
including renders, gates, and PR. Split a wave across parallel lanes by
character directory when it exceeds ~2 lane-days.

| Wave | Population | Files | Pipeline variant | Size (rough) | Depends on |
|---|---|---|---|---|---|
| **W0** | Verify + data fix | 1 + 5 + labels | Gate-run only (no retarget): V1–V9 + flip + pose + renders on `vader_vpw2_2000` and the 5 retargeted files. Refresh stale `rig` labels in `model_sources.json` for the 58 DONE files (see §6) in the SAME PR style as the GLB landings. Decide Titan/Cornerstone re-skin vs re-run. | < 1 lane-day | — |
| **W1** | 2K26 exact-175 (inverted) | 69 | LIGHT: `retarget_named.py` against fixed-Cody. Expect 175/175 identity, 0 repairs. Skeleton + IBMs swap is the whole job; frame goes inverted → upright. V1 is the tripwire: any file whose joint set ≠ core175 escalates to W2. | 1–2 lane-days (fastest per file; heavily automatable) | W0 (labels) |
| **W2** | 2K26 supersets (>175) | 65 | FULL-light: identity for the 175 core + ancestor redistribution for hair/cloth extras (`Hair_b*`, `Ct_sim_*`). MEASURE FIRST: supersets are not guaranteed core-complete (AJ Styles 525j sample: core 149/175 — missing helpers). Core-incomplete files take the W3 path. | 2–3 lane-days | W1 (same tooling) |
| **W3** | 2K23 / 2K24 / 2K25 mods | 81 | FULL: named retarget, `.mdl` subset pattern (core 145–151/175). Frame-gate position/stray steps per file. | 3–4 lane-days (split 2 lanes) | W1–W2 |
| **W4** | 2K19 / JBOY / 2K22 / KRAY_Z | 45 | FULL-heavy: `.pac` position remap + stray repair + v7 shoulder repair (`repair_pac_shoulder.py`, `find_spikes.py` < 0.07 m arbiter). The 716-joint files carry 600+ m\* joints; expect the highest repair counts. | 3–4 lane-days (split 2 lanes) | W3 (same tooling, harder inputs) |
| **W5** | KoC2 (remaining) | 2 | FULL-KoC2: `repose_koc2.py` (T→A pose) + staged retargeter + F1/F2 fingers (the tilt-fix D1-redo treatment — NOT rigid-on-wrist fingers). Gedo + Hase only; the other 10 KoC2 files are DONE. | < 1 lane-day | — (small; can run any time after W0) |
| **W6** | Mixamo / WH (wired) | 73 | FULL-new-map: needs a **Mixamo→175 semantic map** (new work, analogous to the KoC2 lane's `KOC2_MAP`). Bare-name files (`Hips/Spine…`) and `mixamorig:` files need different match rules. Scale normalization per file (WH files are NOT in meters — see §6). The 22-joint rigid-part files need weight work, not just renaming (rigid parts ≠ skinned). | 4–6 lane-days (split 2–3 lanes; the map is the critical path) | W1–W4 (pipeline proven) + Mixamo map built first |
| **W7** | Static (auto-rig) | 25 | AUTO-RIG onto 175: `transfer_rig.py` universal mode (nearest-surface weights from the fixed-Cody donor) or UniRig-then-retarget for the worst cases. Includes BANNON ×3 (the front character — high visibility, extra render scrutiny), the MDickie file (scale!), 4 No Mercy dropins, 17 WH Tripo attires. Titan re-skin (from W0 decision) joins here. | 3–5 lane-days | W6 (map + scale handling) |
| **W8** | Oddballs: GTA ped + Tekken 8 | 2 | FULL-new-map: GTA `SKEL_*` → 175 and Tekken `Root/Top/Trans…` → 175 semantic maps (new, small). 2 skins on the Tekken file — verify which skin the mesh uses. | < 1 lane-day | W6 (map pattern) |
| **W9** | Legacy defaults + procedural | 9 + templates | Legacy: same as W6 (Mixamo 58 → 175), only if the legacy defaults stay wired — confirm with the coordinator first; if the legacy option is dropped, delete instead of re-rigging. Procedural: `wrestler_base` + `wrestler_base_rig28` onto 175 if the engine still loads them; the Three.js procedural seg system is a separate engine decision (stays the legacy fallback either way). `xbot.glb` is a reference — do not touch. | < 1 lane-day | W6–W7 |

**Total: 371 files + 1 verify + 5 retargeted decisions ≈ 15–25 lane-days
across the program**, less if waves parallelize (W1/W2/W5 can run
concurrently once W0 lands; W3/W4 share tooling; W6 is the long pole
because of the new Mixamo map).

**Per-file "done" (every wave, no exceptions):** V1–V9 PASS +
flip-check CLEAN + pose test PASS + clip playback PASS + gate suite PASS
(A0/A1/A5/A7) + bind + posed renders look-checked by eye + `rig` label
updated in `model_sources.json` in the SAME PR as the GLB (the #338
staleness lesson — see §6) + PR vs `muse/web-upgrade`, branch only, no
merges. Verify base SHAs at PUSH time (the #309 lesson — the head moves
every ~20 min during the merge sweep).

---

## 4. What the re-rig waves do NOT do

- Do NOT re-rig the 58 DONE files or the 44 tilt-fix files (merged in
  PR #338). They are on the 175 rig. (W0 only refreshes their labels.)
- Do NOT re-rig unwired variants (137 files). One wired file per model.
- Do NOT touch non-character GLBs (471), crowd models, or `xbot.glb`.
- Do NOT rescale, reshape, or normalize any mesh (§1.2). Mesh bytes stay
  identical (V4). Per-body fit is runtime, not a re-rig step.
- Do NOT hand-paint weights or hand-edit meshes. Fixes come from the
  pipeline's own stages (UNIVERSAL-RIG-STANDARD.md rule 3).
- Do NOT call anything "perfected" in reports, docs, or PR bodies.
  State the gates that passed, in plain terms.
- Do NOT download models to the local workspace to do this work — disk is
  OVER quota (148G logical vs ~143G limit at last check). Waves work from
  the GitHub API (blob fetch per file, verify by SHA) or the Oracle VM,
  and clean up staging as they go.

---

## 5. New models — coordination spec

`COORDINATION_SPEC.md` (this workdir) is the short spec for the Tripo
wire-up lane and the landing/conversion lanes: which rig file, which
pipeline script, which gates must pass, and the rule that NEW conversions
target the universal rig directly. The coordinator relays it. The one-line
version: **no model lands on a non-175 rig from here on; the tilt-fix 44
are already covered — do not re-convert them.**

---

## 6. Flags, risks, and open questions

1. **Stale `rig` labels (data fix, W0):** PR #338 replaced the 44 GLBs but
   did not touch `model_sources.json`, so the 44 still carry their
   PRE-re-rig labels (e.g. KoC2 files still say "55-joint KoC2"). Same for
   VADER's `the_cubist_vader_raw_12` entry ("175-joint 2K26" — the file
   is the re-rigged universal one). W0 refreshes all 58 DONE labels to
   the `175-joint 2K26 universal (…)` form, with the method in
   parentheses (named retarget / auto-rig / tilt-fix retarget).
2. **Supersets are not guaranteed core-complete:** AJ Styles 525j has core
   149/175 despite 525 joints. Every W2 file gets its joint set measured
   against core175 BEFORE the retarget; core-incomplete files take the
   W3 path. Never trust the joint-count label alone.
3. **WH / Tripo scale chaos:** WH Tripo files are not in meters.
   `vain_abel_attire01` POSITION bounds span ~64,342 m; `kiko_tanaka`
   ~65,038 m; `doc_frank` ~65,534 m (suspiciously near 2^16 — likely a
   unit/quantization artifact, not real geometry). AshLanev2 files are
   ~0.98 m tall in-file with engine scale ~2.07. MDickie files span
   ~665 m. W6/W7 must measure true height from the SKELETON (FK rest
   positions), never from POSITION bounds, and normalize scale as part
   of the retarget. `model_sources.json` per-entry `scale` /
   `measured_height_m` fields are the record — verify, don't trust.
4. **Female reference gap:** the pipeline retargets everything against
   the fixed-Cody MALE reference. 2K26's female variant differs on 70
   joints (fingers ~0.85×, shoulders narrower, torso helpers). Female
   characters on the male reference are structurally on the rig but not
   on the female variant. Somebody (W0 or a dedicated task) needs to
   build + verify the female reference bind pose (from a fixed-converter
   female stock file, e.g. Alexa Bliss / Bianca Belair) and record which
   characters use it. Until then, female files retarget against male
   Cody — flagged, not blocked.
5. **Titan / Cornerstone (retargeted-2k26rig):** Titan's source skin is
   spine-only (limbs cannot pose); Cornerstone's hands are unweighted.
   Both need re-skin work, not just a gate run. W0 decides; the re-skin
   lands in W7.
6. **31 files re-written mid-inventory:** between heads `2bc4c15c` and
   `01a1b60f` (merge sweep), 31 `2k26/` GLBs changed by ±48 bytes
   (metadata-level) and 2 changed substantially (cactus_jack +800 KB →
   570j core 149; bret_hart WM12 +1.09 MB → 301j core 120). Neither
   touches the DONE set. Their `model_sources.json` labels match the NEW
   files. Waves re-verify every file at intake anyway (V1 gate).
7. **Disk quota:** workspace is OVER quota (148G logical). Re-rig waves
   must not stage model downloads locally. API blob-fetch per file +
   immediate cleanup, or Oracle VM work. The coordinator owns the disk
   cleanup; this plan assumes it happens before W3.
8. **Head drift:** the branch head moved 4 times during this inventory
   (2bc4c15c → 53c9c5f3 → ee4dbca1 → 01a1b60f). Every wave re-verifies its
   file list + base SHAs at branch-cut time and again at push time.
9. **Claude handoff pickup lane:** checked before finalizing
   (`~/workspace/claude-handoff-pickup/web-upgrade-summary.md`, 2026-11-22
   ~12:24). Its rig mentions are AKI clip retargeting, not the skeleton
   program — nothing additional to fold in. Its `docs-handoff/` download
   dir was still empty; the rig docs for this plan were read directly
   from the repo.
10. **MODEL_LIBRARY 418 vs 422 entries:** 4-entry gap between the reported
    MODEL_LIBRARY pair count and the `model_sources.json` entry count.
    Not a rig issue; the generator/wiring lane owns it.

---

## Appendix — evidence index (this workdir)

| File | What |
|---|---|
| `INVENTORY.json` | Per-file classification for all 430 wired files (class, wave, family, chars, rig labels). |
| `TRACKER.md` / `TRACKER.json` | Wave progress tracker (lanes update as they complete). |
| `COORDINATION_SPEC.md` | Spec for new-model lanes (Tripo wire-up, landing/conversion). |
| `model_sources.json` | `src/data/model_sources.json` @ `95e08371` (220 chars, 422 entries). |
| `models_tree.txt` / `characters_tree.txt` / `root_models_tree.txt` / `retargeted_tree.txt` | Repo tree listings at the snapshot head. |
| `ms_glb_paths.json` / `wired_xref.json` | Wired-path cross-reference (429 → 430 after the Vader drift check). |
| `pr338_glbs.txt` / `pr338_files.txt` | The 44 tilt-fix files (PR #338, merged). |
| `claude-docs/` | Claude's rig docs read from the repo: `UNIVERSAL-RIG-STANDARD.md`, `MODEL_RIGGING.md`, `RIG_PIPELINE_STATUS.md`, `WMXIX-SKELETON.md`, `2K26-SCALE.md`, `rig-mechanics/` (incl. `UNIVERSAL_RIG.md`, `PROOFSET.md`, `SKIN_HEALTH.md`). |
| `retargeted-reports/` | The 5 `assets/retargeted-2k26rig/` report JSONs. |

Inspection tooling (kept in `/tmp`, ephemeral — rebuild from the pattern in
`~/workspace/bannon-hunt-72/batch-c/inspect_glbs.py` if needed):
`/tmp/inspect_skel.py` (JSON-chunk-only skeleton inspector + FK
uprightness), `/tmp/sample_remote.py` (authed Range-request sampler),
`/tmp/sample_results.json` (34 samples) + `/tmp/sample_results2.json`
(3 drift-check samples).
