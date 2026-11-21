# The 2K Model Pipeline — Verification Gate

**Mars's rule (2026-11-20 ~19:15, standing):** when a model comes over, it
comes over perfectly — no texture ever flipped upside down or backwards,
nothing ever broken. When he downloads a file it doesn't come to his
computer broken, and nothing should ever be presented to him broken.

This gate is how that rule is enforced. **Every converted model passes
through it before it can be delivered — to Mars, to a PR, to the game.**
A model that fails ANY check stops here. No exceptions, no "ship it and
fix it later."

## Why the gate exists

On 2026-11-20 Mars rejected all 31 JOEMASHUPS renders: every texture was
vertically mirrored because `mcd.py` flipped V (`(u, 1-v)`) when 2K's raw
V is already glTF convention. The bug shipped because nothing checked the
output — the pipeline counted "28 GLBs, 0 failures" and called it done.
The count meant nothing; the models were wrong. The gate exists so that
can never happen again. Full story: `RENDER_FIX_REPORT.md` (workdir) /
`docs/JOEMASHUPS_RENDER_FIX.md` (repo, if landed).

## The pipeline (canonical tools, one version everywhere)

All copies of the converter are byte-identical (canonical source:
`tools/mcd2glb/` in this payload). Never edit one copy without syncing
all of them.

| Step | Tool | What it does |
|------|------|--------------|
| 1. Convert | `tools/mcd2glb/mcd.py` + `mcd2glb.py` | `.mcd` (2K26) / `.mdl` (2K15–2K24) → GLB. Raw V (no flip), u32 indices for >65k-vert meshes, unified skeleton by bone name, last-wins mesh dedup across input files, S_* proxy / entrance / belt variants skipped by design. Section-aware LOD parsing (crowd `.mcd` files carry one section per LOD level with ~10 KB footers — the parser reads all sections, validates every model header, and records `lod_error` instead of silently dropping indices). `--lod0` keeps LOD0 (C0_*) models only, for crowd files whose 6 LOD levels would otherwise overlap in one GLB. |
| 2. Texture | `tools/mcd2glb/texture_glbs.py` | Embeds the extracted `.DDS` colour textures. Hair parts (incl. `combinations` = the beard mesh) take the wrestler's hair colour; teeth/tongue/mouthbag take fixed flats. Never DEFAULT_FLAT grey. |
| 3. GATE | `tools/mcd2glb/verify_gate.py` | This gate. Runs on every textured GLB. |
| 4. Render | `tools/mcd2glb/render_fixed.py` | Cycles CPU front-view proofs (768×1024). EEVEE is broken on the VM; Cycles is the renderer. |
| 5. GATE (render) | `verify_gate.py --render` | Stage B on the renders. |

## The checks

### Stage A — fast, no Blender (runs on every model, always)

| Check | What it proves | How |
|-------|---------------|-----|
| A0 indices | Every mesh has its indices — nothing renders as triangle soup | Every mesh MUST be indexed. A non-indexed mesh means the converter dropped its index block, and when its vertex count is not divisible by 3 it is triangle soup BY CONSTRUCTION (sequential triangles over a vert count that isn't a multiple of 3 shred the mesh — the C_00 head, 953 verts, rendered as a shattered face with long spikes). Catches the sectioned-LODs defect class: the old `_parse_lods` recovered only model 0's indices on crowd `.mcd` files. |
| A1 structure | The GLB is structurally sound | Joints in range, no zero-weight verts. |
| A2 UV orientation | Textures are NOT flipped | Samples the body/head textures at the UVs of 3D-defined regions (thigh, chest, shin, face). Those regions MUST be skin-dominant. A V-flip puts thigh verts on the underwear rows (29% skin vs 67–70% fixed) and shin verts on wrong rows (60% vs 96–100%) — the gate catches it with numbers. Thresholds: thigh 55%, chest 85%, shin 80%, face 60% (face is a gross-error check only — the head texture is near-symmetric top-to-bottom). |
| A3 texture assignment | The right texture is on the right mesh | Every mesh textured or intentionally flat; no mesh left on DEFAULT_FLAT grey (0.5,0.5,0.5); embedded body + head textures match the source DDS pixel-for-pixel (mean abs diff < 5). |
| A4 parts complete | Nothing was dropped | Every mesh in the source `.mcd`/`.mdl` files is present in the GLB — except the converter's documented skips (S_* shadow proxies with an M_* counterpart, `*_Entrance*` / `*_withBelt` variants, M_HoodUp when M_HoodDown exists). |

### Stage B — render checks (with `--render`, after `render_fixed.py`)

| Check | What it proves | How |
|-------|---------------|-----|
| B1 render sanity | The render isn't visibly broken | Central band of the render (chest/thighs) must be < 12% pure black — catches black bibs, black thighs, missing textures. |
| B2 reference match | The model matches its source | When the mod ships its own reference screenshot (SES_HEAD does; JOEMASHUPS archives don't), the render's torso/leg band colors are compared against it (max diff 45 each). A model whose reference exists MUST be checked against it. |

## Running the gate

```bash
cd ~/workspace/joemashups-wireup   # or wherever the pipeline workdir is
python3 verify_gate.py              # Stage A on all 31 models
python3 verify_gate.py --render     # Stage A + Stage B (renders first!)
python3 verify_gate.py --only pac   # one wrestler (all attires)
```

Exit 0 = all models pass. Exit 1 = at least one failure. The full
per-model report goes to `verify-gate-report.json`.

**The gate is proven, not just written:** a negative control (the fixed
Orton GLB with UVs flipped back to the bug) FAILS A2 decisively (thigh
29%, shin 60%), while the fixed GLB passes (thigh 70%, shin 100%). See
`diag/uv-variants/negcontrol_flipped.glb` + `RENDER_FIX_REPORT.md`.
The A0 check is proven the same way: the pre-fix C_00 crowd conversion
fails A0 on 11 of 12 meshes (10 triangle soup + 1 dropped index block),
while the fixed conversion passes 12/12 — and all 31 render-fixed GLBs
still pass A0 (regression: 31/31). Fixtures live in
`tools/mcd2glb/tests/` (`C_00_prefixed.glb` = the broken output,
`C_00_fixed.glb` = the fixed output). Full story:
`docs/CONVERTER_SECTION_LODS_FIX.md`.

## Rules for future conversions

1. **Convert only with the canonical tools.** If you find a stale copy
   (different md5), sync it from the canonical source before converting.
   Never convert with a copy you haven't checked.
2. **Gate every model.** No GLB goes into a PR, a deploy, or a message
   to Mars without a PASS from `verify_gate.py` (Stage A minimum;
   Stage B once renders exist).
3. **A failure stops the line.** Fix the pipeline, re-convert, re-gate.
   Never hand-patch a GLB to pass the gate, never lower a threshold to
   make a failure go away — if a threshold is wrong, prove it with
   measurements and update the threshold with the evidence recorded.
4. **New mod, new reference.** When a mod ships its own screenshots,
   the gate's B2 check uses them. When it doesn't (JOEMASHUPS), the
   per-model verification still happens eyes-on against the source
   texture files — and the gap is recorded, not guessed.
5. **The gate lives in the repo** (`tools/mcd2glb/verify_gate.py`) so it
   can't be lost. A workdir-only gate isn't permanent.
