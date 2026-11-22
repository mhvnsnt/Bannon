# The Perfected-Character Template — Locomotive (first)

Mars's order, 2026-11-21: Locomotive (Matt Bloom) is the FIRST character
with a perfected rig + model + moveset. He is the template every other
character follows. This document is the exact repeatable pipeline, written
as it was executed — every step, every command, every pass criterion, and
every trap found along the way.

**Repo note:** this document was written in the Locomotive lane workdir
(`~/workspace/bannon-locomotive-perfected/`) and landed here with that
PR. Tool paths below are their REPO homes under
`tools/rigging/auto-rig/`; paths marked `~/workspace/...` are lane-workdir
inputs (the fixed-Cody reference ships with PR #264 — now merged, at
`assets/models/2k26/cody_rhodes/default_attire.glb`; the match harness
`playtest_loco.cjs` stays in the lane workdir). Evidence (14 renders + 7
weight-transfer maps) lives in `docs/model-mapping/auto-rig/evidence/`
under `locomotive_*` names.

**What "perfected" means (the bar):**
1. All attires on 2K26's real universal 175-joint rig (PR #217), with
   REAL skin weights from the source mods (not nearest-surface guesses).
2. Posed renders for EVERY attire proving anatomically-correct deformation
   (bind-pose renders alone don't count — the wave 3e lesson).
3. The gate suite incl. A7 skin-complete, all green.
4. A real moveset from real data (no invented moves).
5. Wired into the engine driving under Bannon physics + mechanics, verified
   in a REAL match (move, grapple, finish) — internal proof, no showcase
   video while the animation hold stands.
6. The engine-side 2K bone map present, or the model is a frozen statue.

**Shared foundation (do NOT fork):** PR #217's rig + PR #264's fixed
converter (ZYX Euler order, pal>512 skin guard, top-4 weight fix via
parent-redistribution) + wave 3h's BONE-variant detection. The arcade side
perfects models on this same foundation. This lane adds ONE tool —
`retarget_named.py` — because the existing `transfer_rig.py` universal mode
is for STATIC models (nearest-surface weights); rigged sources carry real
weights that must be kept.

---

## Stage 0 — Inputs

- Source GLBs: the character's wave branch (Locomotive: PR #269,
  `muse/wave3h-bloom`, 7 GLBs under `assets/models/2k26/locomotive/`).
  Fetch via the GitHub API (blob endpoint, `Accept:
  application/vnd.github.raw`); verify EVERY file by size + `git
  hash-object` against the branch tree. Never trust a download on faith.
- Reference rig: the ZYX-FIXED Cody,
  `~/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb`.
  **Verify it is UPRIGHT before use** (FK: J_Head y ≈ 1.776 m, J_Foot y ≈
  0.099 m). The pre-fix Cody (and every payload GLB converted with the old
  converter) is UPSIDE-DOWN (head 0.398 m) — using it as the reference
  repeats Sting's defect. `retarget_named.py` asserts uprightness and
  refuses an inverted reference.
- Core joint list: `tools/rigging/auto-rig/core175.json` (175 names, landed with this PR).
  The reference's joint set must EQUAL this set (order may differ — match
  by name).

## Stage 1 — Measure before you move

Run the overlap measurement on each source GLB (joint names vs core175,
weight mass per joint, FK rest positions). What you are looking for:
- Which core joints the source HAS (by name) and which it lacks.
- Where the weight mass sits on mod-only joints (older-version H_*
  helpers, .pac m* joints).
- Whether the source skeleton is UPRIGHT or INVERTED (J_Head y).
  `.mdl` sources are inverted; `.pac`/JBOY sources are upright. This
  decides which retarget steps are valid (Stage 2).

Locomotive's numbers: `.mdl` ×4 — 147–151/175 core joints, all keyframed
J_* present, 4.3–5.0% mass on mod-only helpers; `.pac` ×3 — 83/175 core
joints, 12.6–66.3% mass on m* joints (the big ones sit at the head,
ankles, toes — verify by position, never assume).

## Stage 2 — Retarget (`tools/rigging/auto-rig/retarget_named.py`)

```
python3 tools/rigging/auto-rig/retarget_named.py <fixed-cody.glb> <src.glb> <out.glb> \
    --core core175.json --map-out <out.glb.map.json>
```

The transfer, in order of application:
1. **Identity** — src joint name in core175 → that core joint.
2. **Ancestor** — mod-only H_*/FA_* helper → nearest mapped ANCESTOR in
   the src hierarchy (parent-redistribution, PR #264's principle).
   Verified sane: H_Delt_*_OS01 → J_Shoulder_*, H_Pec_* → J_Chest.
3. **Position** — `.pac` m* joints (unnamed bones) → nearest in-core
   DEFORMER joint by weighted-vert-centroid position. Deformer allowlist:
   J_* majors + fingers, EXCLUDING utility, Collar_RBF, stubs, tongue /
   teeth / eyes. Parent-redistribution is WRONG here (m000_0103's parent
   is J_Tongue2 but its 7,562 verts are head/hair → J_Head).
   **FRAME-GATED: position remap runs ONLY on upright sources.** On an
   inverted source it falls back to the ancestor walk.
4. **Strip** — the static `vector` bone (mass 0.0 on all 7 Locomotive
   GLBs; the strip is a safety — stray `vector` weights stretch into
   blades).
5. **Stray repair** — JBOY `.pac` damage: some weights are assigned to a
   joint on the OPPOSITE side of the body (right-thumb verts on
   J_ThumbF3_L, 1.6 m away; chest gear on J_ThumbF3_R, 1.0 m; arm verts
   on J_Tongue2). A weight is stray ONLY when egregious: vertex >500 mm
   from its assigned joint AND a deformer <150 mm away AND >5× closer.
   Stray weights go to the nearest deformer BY VERTEX (a patch can span
   both hands). Legitimate long spans (shin on J_Knee ~450 mm, belly on
   J_Spine2 ~300 mm, long hair on J_Head ~400 mm) all fail the 500 mm
   floor and are untouched.
   **FRAME-GATED: the repair runs ONLY on upright sources.** The first
   attempt ran it on inverted `.mdl` files, where joint-vs-vert distances
   are meaningless (mesh upright, skeleton inverted, IBMs compensating) —
   it "repaired" ~10% of clean mass to wrong joints. The gate caught it
   by the repair counts; the fix was re-run with the gate and the `.mdl`
   outputs came back byte-identical to the pre-repair run.
6. **Merge + renormalize** — JOINTS_0/1 (up to 8 influences) merge to
   top-4 per vertex; dropped remainder redistributed proportionally;
   rows renormalized to sum 1.0.
7. **Skeleton + IBMs verbatim from the reference.** Mesh data (POSITION /
   NORMAL / TEXCOORD_0 / indices / materials / textures) byte-identical
   to the source. Universal joints with no mod counterpart get zero
   weights (2K26 clips drive them later).
8. **Morph targets: remap EVERY target accessor index through acc_map.**
   The mesh copy is a shallow `dict(p)` — the `targets` list survives
   with SOURCE accessor indices unless remapped. After the replaced
   JOINTS/WEIGHTS accessors are removed, target N points at source
   accessor N+4, so the last targets of each morph prim point into a
   DIFFERENT mesh's accessors (wrong counts, wrong data) and Blender
   dies on import (`IndexError: index 1735 is out of bounds for axis 0
   with size 1735`). This bit the `.pac` attires (448 morph targets each)
   and cost a full re-retarget + re-render. V9 catches it (Stage 3).
   **Animations are DROPPED, never copied** — source clips target the
   mod skeleton (node indices + sampler accessors would both be wrong on
   the universal rig); the engine drives this rig with its own clips.

Locomotive's results: `.mdl` 0 stripped / 0 truncated / 0 repairs;
`.pac` 0 stripped / 343–615 verts truncated (3.6–12.2 mass, ≤0.04%) /
60.0–119.1 mass stray-repaired (0.2–0.4%).

## Stage 3 — Numeric validation (`tools/rigging/auto-rig/validate_retarget.py`)

```
python3 tools/rigging/auto-rig/validate_retarget.py <fixed-cody.glb> <src.glb> <out.glb> --core core175.json
```

| Check | Criterion |
|---|---|
| V1 joints | 175 joints, names == core175 set |
| V2 IBMs | byte-identical to the reference |
| V3 weights | rows sum to 1.0 (±1e-3), no NaN/inf, indices < 175 |
| V4 geometry | POSITION bytes identical to source |
| V5 A7 skin-complete | every primitive has JOINTS_0/WEIGHTS_0; 0 zero-weight verts |
| V6 joint-centroid | median < 150 mm (absolute — meaningful now the skeleton is upright) |
| V7 rest identity | skinning at rest reproduces the mesh (max delta < 1e-5 m) |
| V8 truncation | report only (truncated verts + redistributed mass) |
| V9 morph targets | every target accessor byte-identical to source (per primitive, per target, per attribute) |

Locomotive: 7/7 PASS (V1–V9). V6 medians 51–89 mm, max 211–344 mm
(knee/thigh centroids sit mid-limb — a span effect, not an error; the
posed renders are the arbiter). V7 max delta 0.0001–0.0030 mm. V9:
448/448 target attrs byte-identical on each `.pac` attire (the `.mdl`
attires have no morph targets). V9 exists because V1–V8 all passed on
the FIRST `.pac` run while the morph targets were silently pointing at
the wrong accessors — the validator must cover every accessor reference
the GLB carries, not just the ones the retarget rewrites.

**Read the V6 worst list.** A centroid >500 mm from its joint is source
damage until proven otherwise — diagnose it (source vs output centroid
for the same joint) before deciding whether to repair or leave it.

### Stage 3b — Flip-bug symptom check (`tools/rigging/auto-rig/check_flip_symptoms.py`)

```
python3 tools/rigging/auto-rig/check_flip_symptoms.py [retargeted.glb ...]
```

Added 2026-11-22 after the perfect-rigs lane found `flip_2k26.py`'s
endswith-only L/R test had missed 46 mid-name bones (`*_L_stub`,
`H_*_L_*` helpers), leaving toe stubs on the wrong side (0.457 m from
their own foot instead of 0.253 m) and 0.8 m boot spikes in clip
poses. **This pipeline never runs `flip_2k26.py`** (the reference
skeleton comes verbatim from the fixed converter's Cody; weights
transfer by exact name match — no L/R inference anywhere), so there is
nothing to re-flip — but the SYMPTOMS are worth checking directly on
every retarget, because they are the same symptoms any L/R error would
produce. The checker measures: (1) side — every L joint at +X / R at
−X; (2) toe stubs nearer their own foot than the other (correct:
0.253 m); (3) stub-joint weighted-vert centroids < 0.35 m; (4)
hand→thigh weights — verts near a wrist top-weighted to a leg joint
(Viper's defect: 39 verts → rods at rest); (5) face spread — triangles
with max edge > 0.5 m (fingertips fused to the thigh in the source
mesh → 0.3 m wires). Same frame gate as the retarget: on an INVERTED
source skeleton, checks 1/3/4 are not applicable (the side check reads
the inversion itself) — only the toe-stub (relative) and face-spread
(geometry-only) checks mean anything there. The 0.26 m finger offset
an earlier lane reported was a flip-bug symptom, NOT a real defect —
do not chase it; the finger chain is anatomically correct when the
skeleton is correctly sided.

Locomotive: 7/7 outputs CLEAN (134/134 joints correctly sided; toe
stubs exactly 0.253 m from their own foot; 0 hand→thigh verts; max
triangle edge 0.131–0.216 m). All 7 sources CLEAN on the applicable
checks too (`.mdl` inverted, `.pac` upright).

## Stage 4 — Pose test (`tools/rigging/auto-rig/pose_test_named.py`, numpy skinning)

```
python3 tools/rigging/auto-rig/pose_test_named.py <retargeted.glb>
```

- Tries local rotations about X/Y/Z (±90°) on J_Elbow_L, J_Knee_L,
  J_Shoulder_L and reports which axis produces ANATOMICAL motion.
  **On the 2K26 rig the bone axis is local X, so X rotations are TWISTS
  (zero positional change for elbow/knee). Flexion is local Y NEGATIVE
  for all three joints** (elbow: wrist forward+up; knee: ankle
  backward+up; shoulder: wrist forward+up). The 3h mod-rig script's X
  axes do NOT transfer — the first batch proved it (no flexion).
- Full pose (the Blender pose): max vertex displacement must be < 1.5 m
  (no blades/stretching); forearm/shin verts must move with their joint
  (100% / 86–98% moved >5 cm on Locomotive).

Locomotive: max displacement 0.787 m under the full pose. Wrist
[0.727, 1.412, 0.098] → [0.338, 1.457, 0.359] (forward+inward+up);
ankle [0.187, 0.099, −0.003] → [0.157, 0.422, −0.443] (up+back). Both
`.mdl` and `.pac` attires give identical joint deltas (same skeleton).

## Stage 5 — Renders (`tools/rigging/auto-rig/probe_axes.py` + `tools/rigging/auto-rig/render_retargeted.py`)

Blender 4.0.2 needs the post-reboot env fixes (AGENTS.md):
`XDG_RUNTIME_DIR=/tmp/xdg-runtime`, `unset WAYLAND_DISPLAY`,
`LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu`,
under `xvfb-run -a`. Renders run in the background (nohup + log) — a
foreground exec times out at 180 s and kills the batch mid-render.
Kill ONLY your own Blender PIDs (matched by command line containing your
script name) — never a shared-binary pkill; other lanes' renders share
the binary.

1. **Probe the Blender axes first** (`probe_axes.py` — import + FK only,
   no render, ~40 s). Blender preserves the glTF local axes (probe
   deltas match `pose_test.py` exactly under the (x,y,z)→(x,−z,y) frame
   map), but VERIFY — don't assume.
2. **Render bind + posed for every attire** (Cycles CPU, 32 samples,
   768×1024, ¾ front view — the wave-3h scene). The pose:
   J_Shoulder_L Y −0.6, J_Elbow_L Y −1.4, J_Knee_L Y −1.2, J_Spine1 Z
   +0.3.
3. **Look-check EVERY render by eye.** What passes: forearm folds
   forward/up across the chest, shin folds back/up behind the knee,
   shoulder raises forward, spine bends laterally — all smooth, no
   tearing, no blades, no floating parts. What fails: a limb that
   doesn't bend, a twist where a fold should be, any stretch/tear.

Locomotive: 14/14 renders look-checked PASS (7 bind + 7 posed). Batch 2
did the 8 `.mdl` renders; the 3 `.pac` attires FAILED batch 2 — Blender
died importing them (the un-remapped morph targets, Stage 2 step 8).
Batch 3 re-rendered all 6 `.pac` renders after the fix (3 ok, 0 failed;
the first batch-3 attempt died in a runtime restart — nohup does NOT
survive restarts, relaunch from the checkpoint). The `.pac` posed renders
are the proof the m\* position remap + stray repair work: heads on necks,
feet on feet, no stray geometry.

## Stage 6 — Gate suite (`tools/run_gate.py`)

Imports the check functions from the skinning converter's
`verify_gate.py` (PR #264's gate — the canonical one) and runs the
GLB-only checks on the retargeted files: A0 indices, A1 structure,
A5 normals/winding (≥99%), A6 torso-outward (skipped — no separate
torso mesh, same as the standard gate run), A7 skin-complete, A2 UV
orientation (`.mdl` only — `.pac` GLBs use JBOY subNN names, so A2 is
N/A there; UVs are byte-identical to the wave-3h GLBs), plus V4b
(POSITION/NORMAL/TEXCOORD_0/indices bytes identical to source).
A3/A4 are NOT applicable to a retarget (no `.mcd` sources — the
geometry/textures are byte-identical to the wave GLBs that passed them).

Locomotive: GATE PASS 7/7. A5 99.59–100% (the M_Teeth 195 flipped
triangles are inherited from the source — interior geometry, passes the
≥99% bar). A2 thigh 61–67% / chest 95–98% / shin 100% / face 95–98%.

## Stage 7 — Moveset

See `moveset/SOURCES.md` for Locomotive's per-move provenance. The rules:
- Check for an existing key in `assets/moves/roster_movesets.json` FIRST
  — build on it, don't duplicate. (LOCOMOTIVE already had a key.)
- Primary source: the character's real movesets from the games they
  appear in (Locomotive: No Mercy + WM2000 Albert — real AKI data, every
  move with a clip). Modern equivalents from the 2K26 pooled move
  library. No 2K26-native set exists for a character not in 2K26 stock —
  say so, don't fake one.
- 109-slot curated view on the underlying slots; do NOT renumber slots.
- Every move a real 3D animation with a traceable source (AKI file id or
  2K26 library id). No invented moves, no placeholder names.
- Align with PR #278's `moveset_priority.json` (order[0] = default,
  rest = switchable alternatives, procedural always last as Legacy;
  whole-moveset swaps only; switch at select/pre-match/editor, NOT
  mid-match by default).
- The engine's fight-time moveset is MOVESET_DB (stats + archetype
  moves, from the generator brick); the 358-slot fill is the creator /
  moveset data. Both land; don't confuse them.
- Merge mechanics for `roster_movesets.json` (compact JSON, no trailing
  newline — verify a byte-identical round-trip with
  `json.dumps(d, ensure_ascii=False, separators=(',', ':'))` BEFORE
  writing): replace the character's set, RECOUNT `assignments` across
  the whole file (don't do arithmetic), update `styleDistribution` so it
  still sums to `characters`, add the character to `_manual_sets` (a
  regen wipes hand-built sets — the list is the protection), and append
  the replacement record to `_note`. Verify afterwards that ONLY the
  intended set + the intended top-level keys changed.

Locomotive's results: curated 109: 65/109; fill 109/439 (421 move slots
+ 18 AI sliders, which no entry fills); 209 assignments; 102 distinct
moves — all 98 of Albert's real No Mercy moves (ROM file 0x246, every
move `clip_status: linked`, all 98 clip IDs verified against
albert.json) + 4 2K26 pooled-library gap-fillers only (Sit-Out Powerbomb
1 — the Baldo Bomb, his real-life finisher — as FIN_1; School Boy 1/3 +
2K26 Small Package Hold as the 3 leverage pins; AKI has no powerbomb and
no pins). The old entry's 640 generator assignments were junk
(`FaceGouge`, `Dancing Twerk` as a pin) — all replaced. `_style`
SHOOTER → POWERHOUSE, `_stance` CROUCH → WIDE, `_gait` NORMAL → HEAVY.
Assignments 78,383 → 77,952; POWERHOUSE 2 → 3, SHOOTER removed (he was
the only one). **Honest clip status: 0/98 No Mercy moves are converted
to Bannon `AKI_*` clips yet** (NPY bank in hand; conversion via
`tools/aki/aki_to_bannon.py` is follow-up work); the 4 2K26 values are
`file-known` (clip file proven in the CAK catalogs, extraction pending).
Fill values are source-bank clip IDs, NOT runtime clips — do not run the
clip audit expecting them to resolve until conversion lands. Unfilled:
44 curated + 330 fill, every one named with its reason in SOURCES.md
(biggest real gaps: the entire carry system, pins beyond the 3 leverage
pins, springboards, match-type moves, combos; BS_STANCE deliberately
unfilled — no stance anim is identified as the fighting stance vs the
taunts).

## Stage 8 — Engine wiring

1. **model_sources.json** — add the character's entry (from the wave
   branch's entry if one exists — Locomotive's came from #269's branch).
   Update every `rig` field to `175-joint 2K26 universal (named
   retarget, fixed-Cody donor)`. Keep the wave branch's structure exactly
   (4 attire slots + library rows; the 3 library-only attires follow the
   Sting precedent). Status `canon` needs a NEW_CANON row (below);
   candidates/numbered with a default get rows automatically.
2. **gen_model_wiring.py** — add the key to NEW_CANON (canon characters
   only) + carry the 1c skip-missing-key guard (a NEW_CANON character
   whose model PR hasn't merged yet must SKIP, not crash the run).
3. **The 2K bone map (REQUIRED — without it the model is a frozen
   statue).** PR #264's engine fix: 2K J_* candidates on all 19
   BONE_MAP_EXACT rows (J_Clavicle FIRST on the shoulder rows; spine
   J_Spine1→Spine, J_Spine2→Spine1, J_Chest→Spine2 per PR #217) + the
   PASS 2 guard skipping `h_*` helper bones. This lane folds it into the
   generator as `apply_2k_bonemap` (idempotent one-time edit, same
   pattern as `apply_bonemap`/`apply_bindhook`) so every future wiring
   run carries it. Credited to PR #264 in the code comment + PR body.
   **#264 MERGED 2026-11-21 ~23:01** (head 60a89fbc) — the map is now in
   the base HTMLs and the fold-in keeps it there on regeneration
   (skips when present). The merge ALSO broke the base generator:
   `apply_bonemap`'s Spine2 assert expects the pre-#264 row, and the
   merged row carries 'J_Chest', so every wiring run on the merged base
   aborted. This lane adds the #264-form guard to `apply_bonemap`
   (treat the `...,'Chest','J_Chest']` row as already-applied).
4. **Run the generator** on BOTH HTMLs (`BANNON_v150.html` +
   `BANNON_v150.src.html`, identically, every time). Verify: the
   CHAR_MODEL_DEFAULTS row, the 7 library rows, the alt rows, and the
   BANNON_MODEL_SOURCES brick all carry the character.
5. **Moveset JSON** — merge the built set into
   `assets/moves/roster_movesets.json` under the character's key.
6. **Re-fetch at branch-cut time.** The coordinator merges while you
   work — the wiring files you fetched at the start are stale by the
   time you cut the branch. Re-fetch HEAD + tree + all wiring files via
   the data API and re-run the wiring script on the FRESH base; verify
   the checks still pass and note what the base gained meanwhile (the
   fresh base may already carry rows your first run had to add — the
   diff shrinks).

Locomotive's wiring (final fresh base HEAD b740b8b4, PR #296 merged):
model_sources 94 → 95 chars; NEW_CANON + LOCOMOTIVE; 1c guard +
`apply_2k_bonemap` + `apply_bonemap` #264-form guard in the generator;
CHAR_MODEL_DEFAULTS gains the LOCOMOTIVE row (nothing removed); both
HTMLs grow by identical deltas (files stay in sync). Wiring
verification: 12/12 checks in both HTMLs (defaults row, 7 library
rows, alt rows, brick, 2K bonemap, h_ guard). (Earlier wiring runs on
HEADs 2765971d and 60a89fbc gave the same 12/12; the base moved four
times before branch-cut — #259, #291, #264, #296 — and the wiring was
re-run fresh each time.)

## Stage 9 — Match verification (internal proof only)

Adapt the v2 playtest harness (`~/workspace/bannon-v2-playtest-fixes/
playtest_v2_run8.cjs` — runs on the Oracle VM under Playwright +
SwiftShader, mobile viewport 412×915). Deploy the wired build + the
character's GLBs to a VM test dir: `cp -a` the live deployment
(4.2 GB — the VM has room; a symlink forest doesn't work because
`assets/` is one directory and overlaying inside it would touch the
live tree), then rsync the wired HTMLs + the character's GLBs over it.
nginx maps locations EXPLICITLY — add a `location /bannon-<name>/`
block mirroring `/bannon-v2/` (keep the backup OUT of `sites-enabled/`
or nginx fails on a duplicate default server), `nginx -t`, reload, and
curl the HTML + a GLB (200) before running anything. Playwright lives
at `NODE_PATH=/dev/shm/bannon-pw/node_modules`; Chromium 1200 is at
`~/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome` (note
`chrome-linux64`, not `chrome-linux`). The harness must:
1. Confirm the character is in `ROSTER_ALL()` on the select screen.
2. Select the character as P1 (click #csPlateP1, then the roster card)
   and a known-good opponent as P2.
3. Verify the select-screen preview loads the real GLB (probe:
   `modelUrl` basename, skinned meshes > 0, `mapped` bones > 0,
   procedural seg hidden).
4. Start the match; verify MOVEMENT (fighter x/z change under stick
   input), GRAPPLE (grab button → grappling state), STRIKES (damage
   lands, `registerHit` fires), FINISHER (meter → finisher button →
   finisher clip + damage).
5. Screenshot each phase; look-check them. A harness verdict never
   overrides what the screenshots show.

**No showcase video from this lane** — the animation hold stands; match
verification is internal proof only. (The Toxin vs Locomotive showcase
match is a separate lane with its own authorization.)

**Locomotive's match result (run 8, 2026-11-22): verdict PASS, 6/6.**
Playwright mobile 412×915, 2× CPU throttle, vs BANNON, 687.6 s at
0.86 fps, 0 page errors, 69 failed requests (all pre-existing clip
.jgz 404s — zero GLB 404s). ROSTER (LOCOMOTIVE on the select screen),
PREVIEW (locomotive_albert_1999.glb: 20 skinned meshes, 19/19 bones
mapped, procedural hidden), MOVE (max displacement 1.47 m under stick
input), GRAPPLE (grab → grappling state), STRIKE (FIRE JAB 164.2 dmg
+ LEO CROSS 305.7 dmg, registerHit on both), FINISHER ("THE
DERAILMENT" announced, grapple-deliver path, 243 hp damage, BANNON
falling). Screenshots look-checked: the real Albert 1999 model is in
the ring grappling and lifting Bannon overhead for the finish. (It
took 8 runs to get here — runs 1–7 each exposed a base defect or a
harness gap, all documented below. The match proves the CHARACTER, not
the base: pinfalls still don't end matches on web-upgrade, the
roll-up/reversal systems still misbehave on slow devices, and the
Rapier contact errors still fire.)

**Harness lessons (Locomotive runs 1–5 — the base fights back):**
- The select-preview model load needs a POLL (up to 90 s), not a fixed
  sleep — a 3.7 MB GLB at 375 KB/s + parse under 2× CPU throttle takes
  longer than 10 s. Check `mapped >= 19` (the 2K bone-map rows), not just
  `hasModel`. The proc-seg probe reads `null` when no seg object exists
  — fail only on `procSegVisible === true`.
- Disabling `fighters[1].updateAI` does NOT stop the CPU: the BANNON_PINS
  module runs on its own 33 ms interval and its AI roll-up fires on
  IDLE/WALK victims within 1.30 m (VULNERABLE includes idle and walk on
  web-upgrade; run 8's "no roll-up on idle" fix is on the integration
  branch, NOT web-upgrade). Block the pins tick itself (`subMeter.
  _subActive = true` makes `meterBusy()` true and the tick + `legal()`
  return early) and re-assert it before every phase. No-op'ing
  `window.startPin` alone is NOT enough — the roll-up sets
  `v.state='down'` directly before calling `start()`, and a non-ragdoll
  'down' with no downTimer/downRest has NO getup path on web-upgrade
  (run 2: P1 stayed down 160+ s at full hp).
- The AI reversal roll runs on its own 90 ms interval (also NOT
  updateAI): ~11% per tick while the attacker is in the 0.10–0.40 phase
  window. At ~1.8 fps an attack spends seconds in the window, so the CPU
  reverses ~all strikes (run 8's slow-device finding, fixed on
  integration via PR #241, NOT web-upgrade). No-op
  `window.__tryReversal` for the test or no strike will ever land.
- A reset that clears STATE but not the grapple flags leaves
  `f.grappling=true`, which makes `playerAttack` return early (no
  strikes) and routes the finisher tap into `grappleDeliver`. Clear
  `grappling`/`grabTarget`/`grappleStage` on P1 + `grabbedBy` on P2, and
  break the grapple explicitly after the grapple phase (with P2's AI
  disabled the grab never resolves on its own).
- The finisher needs momentum >= 100 EXACTLY + MOD held at the moment of
  the tap. Momentum DECAYS (engine line 5103: dt*2 per frame when not
  running/attacking) — run 5 set 100, slept + sampled, and tapped at
  99.8; run 6 set 100 + MOD in one evaluate and tapped immediately and
  STILL got a regular special (fin:false) — the frames between the
  evaluate and the tap handler decay it below 100. Set momentum to
  1000: the check is >= 100, no per-frame upward clamp exists, and the
  finisher itself resets momentum to 0 when it fires.
- The pins block is not 100% airtight: even with `subMeter._subActive`
  re-asserted before every phase, the roll-up still fires occasionally
  (run 6: 4 recoveries). `waitUp` (reset via evaluate after 10 s down)
  rescues it — keep the reset in every phase.
- Expect Rapier "recursive use of an object" page errors on fighter
  contact (run 6: 62×) — the known base physics defect (showcase lane /
  PR #273 owns it). It did not freeze the run; it is not a character
  defect. The clip .jgz 404s (~65) are the same pre-existing class as
  run 8's 45 — zero GLB 404s is the bar that matters.
- Strikes whiff beyond ~1.0 m — close to 0.8 for strikes/finisher.
- MOVE must measure MAX displacement during the drags, not before/after
  — opposing drags cancel in a net measure. Longer holds (1200 ms) +
  bigger displacement (50 px) at ~1.8 fps.
- The match screenshots may show the crowd, not the ring (the #260 ring
  kit's camera; #287's "camera clear" fix is a separate port PR). The
  probes are the primary evidence; the Blender renders are the visual
  proof of the model.

## Stage 10 — PR

- Branch from `muse/web-upgrade`, PR vs `muse/web-upgrade`, branch + PR
  only, no merges.
- Contents: retargeted GLBs (same paths as the wave branch — they
  SUPERSEDE the wave GLBs; flag this for the merge coordinator),
  regenerated wiring (both HTMLs + model_sources.json + generator),
  moveset JSON, `tools/rigging/auto-rig/retarget_named.py` + validators,
  this template doc, renders.
- Verify on origin: every blob by SHA (git hash-object), PR mergeable
  state, no conflicts unflagged.
- Data-API push (no 8.8 GB clone): blobs → tree (base_tree = current
  web-upgrade HEAD tree) → commit → branch ref → PR. Re-fetch HEAD +
  tree at branch-cut time — the coordinator merges while you work.

## Known limitations (Locomotive)

- **m\* both-feet edge:** the position remap is per-JOINT (centroid);
  an m\* joint whose verts span both feet maps wholly to one foot. A few
  verts ride the wrong foot (bounded — V6 max 251 mm on the `.pac`
  files; invisible at match distance). Future refinement: per-vertex
  position remap for m\* joints.
- **M_Teeth A5 flips:** 195/7898 triangles on the `.mdl` files (inherited
  from the source; interior geometry; the 99% bar passes).
- **3 library-only attires:** the 4-slot attire schema means Kanetaru /
  Prince Albert 2k18 / Prince Albert TNA are MODEL_LIBRARY rows, not
  CHAR_ALT_MODELS alts (same as Sting's 3). A >4-slot schema change is
  out of scope for this lane.
- **A-Train (2002–2004) has NO mod anywhere** — not hunted, not invented
  (3h finding, stands).
- **Moveset clips not converted yet:** the 98 No Mercy moves are
  source-bank clip IDs (`NOMERCY_ANIM_*`), 0/98 converted to Bannon
  `AKI_*` runtime clips; the 4 2K26 values are `file-known` (extraction
  pending). The match verification therefore runs on the engine's own
  move system (MOVESET_DB archetype moves + clips), not on the new
  moveset's clips. Converting the 98 is follow-up work for the clip
  lane — the moveset is real data, the runtime clips are a separate
  step.
- **Morph targets preserved, not driven:** the `.pac` attires carry 112
  face morphs each (V9-verified byte-identical). The engine doesn't
  drive morphs yet — they ride along for the customization engine /
  face system to use later.
- **Pinfalls don't end matches on web-upgrade** (base limitation, not
  this lane's): the 3-count sets hp=0 but nothing calls declareWinner.
  The match check's "finish" is therefore the FINISHER move firing
  (meter → finisher button → finisher clip + damage), not a pin win.
  The showcase-match brick owns the pin/submission fix.
