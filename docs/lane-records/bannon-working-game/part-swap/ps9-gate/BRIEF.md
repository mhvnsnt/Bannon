# PS-9 BRIEF — Part-swap gate (LAST lane of the part-swap program)

**Workdir:** `~/workspace/bannon-working-game/part-swap/ps9-gate/`
**Program plan:** `~/workspace/bannon-working-game/part-swap/PLAN.md` — this lane is §PS-9 (lines 153–160), steer item (9), LAST.
**Program log:** `../LOG.md` — checkpoint it when done.
**Base:** `main` (head `07cb40b8` at spawn — fetch the LIVE head before pushing; the parent merges after verification, you do NOT merge).

## Program state (all merged to main)

- PS-1 decode (FNV-1a-64 cracked; adjustments grid portable).
- PS-2 (#483): 22/24 mesh slots proven. PS-3 (#511, CUSTOMIZE v1.3.0): 24/24, limb + garment + morph-aware fit.
- PS-6 (#514, CUSTOMIZE v1.4.0): hair-chain copy + graft_hair guard; bends proven by hand, no live chain driver yet.
- PS-8 (#516): 54-category PartBrowser + PlacementPanel + LayerStackPanel on the real 14,440-part catalog; 60/40 reference-only (NO CAPS rule). Engine-side offset application still owed (not this lane).
- PS-7 (#517, CUSTOMIZE v1.5.0): texture beard via `addBeard` — 4 styles cut from CM Punk's real 2K26 face texture, tinted at runtime; mesh path ruled OUT with evidence (the only facial-hair mesh is the M_Combinations hair-shader card; grafting it reproduces the Hawk mustache-blob defect).
- Crush gate (#457) merged. Universal-rig waves merged (W0–W6 + W4).

## What to build

**A swap gate in the converter gate suite** (`tools/mcd2glb/verify_gate.py` — A2/A5/A9/A10/A11, V1–V9): for each converted character, swap each mesh slot onto a reference body, render posed, eye-check. This is the gate that would have caught, at swap time:

1. **The hair-rigidity class** — hair riding the head stiff instead of bending (PS-6's chain copy is the fix; the gate re-verifies a swapped hair carries its chain or falls back honestly).
2. **The `vector`-weight class** — incl. JOINTS_1 (gate A7 can't catch it). The converter strip is DONE (PR #330); post-retarget strip runs in the waves. PS-9 RE-VERIFIES swapped parts carry no `vector` weight — it does not own the fix.
3. **The static-GLB class** — 4 GLBs / 23 donor entries crash three r128's GLTFLoader. W7 (auto-rig) owns the fix; PS-9 FLAGS them, does not fix them.

**Scope rules (PLAN.md §PS-9 + §4):**
- Runs against **crush-gated, canonical-skeleton GLBs only** (PS-5 interface items 2–4). Do NOT run pose checks on mirrored skeletons (Y-mirror fix is the rig program's, in flight via W7).
- **Coordinate with the LOD Animal lane's parallel gate proposal (A15) for the broken-texture class — do NOT duplicate it.** The A15 verdict (LOD follow-up REPORT2 §7a): A15a would have caught the Hawk face bug but NOT the v2 landmark misalignment; A15b would NOT have caught tears/crush/knee — the gate needs RENDER-BASED checks (posed dark pixels, posed C2 taper, raycast skin-vs-garment depth, face-landmark alignment). PS-9 incorporates the render-based checks where they apply to swaps; the texture class itself stays with A15.
- **Reference-body pool:** the 59 DONE + merged-wave GLBs.
- **Texture-mechanism categories are not mesh failures:** PS-8's slot table (`src/data/caw2k26.ts`) has 6 unmapped slots + 23 texture-mechanism categories (incl. the 122 facial-hair entries — beards are texture, PS-7's `addBeard`). The gate covers the 24 proven mesh slots; texture categories must not be flagged as swap failures.
- **Per-slot pass/fail on the reference pool; failures route to the owning lane** (PLAN.md §4) — the gate reports, it does not fix.

## Existing work it builds from (no from-scratch — Mars's standing rule)

- PS-2's proof method (swap → render → eye-check) — `../ps2-*/REPORT.md` + `docs/2k26-customize/PS2-SLOT-PROOF.md`.
- The converter gate suite — `tools/mcd2glb/verify_gate.py`.
- The crush gate — PR #457 (gate A12/A13/A14 + skin chain).
- The LOD Animal lane's A15 proposal — `~/workspace/bannon-lod-animal/REPORT2.md` §7a.
- PS-3/PS-6/PS-7/PS-8 reports in `../ps3-fit/`, `../ps6-hair/`, `../ps7-beard/`, `../ps8-browser/` (REPORT.md + HANDOFF.md each).

## Done criteria (PLAN.md §PS-9)

- Gate runs in the suite.
- Per-slot pass/fail on the reference pool.
- Failures route to the owning lane (§4).
- Renders eye-checked by you (posed, not bind pose alone — bind pose doesn't prove a swap).
- REPORT.md + HANDOFF.md in this workdir; LOG.md checkpointed.
- PR open + mergeable against main, base = live main head at push time. **Do NOT merge** — the parent verifies on origin and merges.

## Standing rules

- NEVER DO FROM SCRATCH WHAT'S ALREADY BEEN DONE: search the workspace + repo + GitHub first; every piece builds from existing work or states why none exists.
- No procedural stand-ins in proof renders — real GLBs, real poses.
- The torso crush, broken textures, and skin-through-clothes are permanent-fix orders: the gate must not pass a swap that introduces any of them.
- Push via the Git Data API from verified tree SHAs (NEVER from a sparse clone — NO-SPARSE-COMMIT LAW). Check `/rate_limit` before big runs; the arcade side shares the budget.
- If a fresh push script hits TOKEN MISSING, check for a runtime redactor injection in the token-name literal first (AGENTS.md).
