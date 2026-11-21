# Western Heart → Bannon Pull-Over: Cain Elias + Vain Abel Elias

**Date:** 2026-11-20 · **Order:** Mars ~17:45 EST — pull the extra Western Heart
models over to Bannon for these characters.
**Source:** `mhvnsnt/western-heart` main @ `244a3c8a2e126496daeee8e2dc9d7e92729ee50f`
**Target:** Bannon `muse/web-upgrade` @ `2bf2c80ef78430da48fb801d4ad70f38714be147`
**Branch:** `muse/wh-pullover-cain-vain`

## Names (verified from the books, Mars ~17:46)

- **VAIN Abel Elias = Kane.** "Vain" not "Vane".
- **CAIN Elias = The Undertaker.** "Cain" not "Kane".
- Brothers in Mars's book (shared surname Elias — the Cain and Abel parallel).
- "Kane Elias" / "Kane Abel" / "Vane Abel" were voice-to-text mangling; no such
  characters exist in the books.

## What was pulled (6 GLBs, ~119 MB)

Bannon already had 5 Cain attires (`assets/characters/cain_elias/`) + 4 Vain
attires (`assets/characters/vain_abel/`). Every WH GLB was compared by git
blob SHA-1 against Bannon's; only hash-distinct files were pulled.

| Bannon path | WH source | Size | Blob SHA-1 | What it is |
|---|---|---|---|---|
| `assets/characters/cain_elias/cain_elias_attire01_rigged_cdn_wh.glb` | `roster/cain-elias/attires/attire1/model-rigged-cdn.glb` | 16,373,968 | `5df2af9bfb44…` | Rigged Cain attire01, gltfpack-compressed (50 joints, 1 anim). 16 MB vs 27 MB uncompressed — the smaller rigged variant, better for web load. |
| `assets/characters/cain_elias/cain_elias_attire01_unrigged_wh.glb` | `roster/cain-elias/attires/attire1/model.glb` | 21,711,412 | `3d9830de257e…` | Unrigged Cain attire01 (1 node, 0 skins). Source material — re-rig waits for the fixed pipeline. |
| `assets/characters/vain_abel/vain_abel_attire01_unrigged_wh.glb` | `roster/vainabel/attires/attire1/model.glb` | 20,967,888 | `216176b0b2a5…` | Unrigged Vain attire01. Source material. |
| `assets/characters/vain_abel/vain_abel_attire02_unrigged_wh.glb` | `roster/vainabel/attires/attire2/model.glb` | 19,846,172 | `81847830efc5…` | Unrigged Vain attire02. Source material. |
| `assets/characters/vain_abel/vain_abel_attire03_unrigged_wh.glb` | `roster/vainabel/attires/attire3/model.glb` | 19,614,052 | `8269731ebe83…` | Unrigged Vain attire03. Source material. |
| `assets/characters/vain_abel/vain_abel_attire04_unrigged_wh.glb` | `roster/vainabel/attires/attire4/model.glb` | 20,336,888 | `f3ab7713854e…` | Unrigged Vain attire04. Source material. |

## What was SKIPPED (6 files) — and why

**2 exact SHA duplicates** (byte-identical to Bannon files):

| WH file | = Bannon file | SHA-1 |
|---|---|---|
| `roster/cain-elias/attires/attire2/model.glb` | `assets/characters/cain_elias/cain_elias_attire02.glb` | `32e5ec2f4426…` |
| `roster/vainabel/attires/attire3/model-rigged.glb` | `assets/characters/vain_abel/vain_abel_attire03.glb` | `041837ce9f17…` |

**4 geometry-identical files (same size, different SHA — trailing-byte noise
only).** Each WH file was compared chunk-by-chunk against its Bannon
counterpart: JSON chunk byte-identical, BIN chunk byte-identical. The ONLY
difference is 1–3 trailing bytes past the GLB header's declared total length
in the WH files (a glTF-Transform v4.5.1 writer quirk). Bannon's copies are
the same models with the junk bytes stripped. Pulling them would add ~118 MB
of geometrically-identical content, so they were skipped:

| WH file | = Bannon file | Size | WH trailing bytes |
|---|---|---|---|
| `roster/cain-elias/attires/attire1/model-rigged.glb` | `cain_elias_attire01.glb` | 27,643,320 | +1 |
| `roster/vainabel/attires/attire1/model-rigged.glb` | `vain_abel_attire01.glb` | 30,311,780 | +3 |
| `roster/vainabel/attires/attire2/model-rigged.glb` | `vain_abel_attire02.glb` | 29,040,164 | +1 |
| `roster/vainabel/attires/attire4/model-rigged.glb` | `vain_abel_attire04.glb` | 29,969,268 | +1 |

## No Mercy face textures (2, ~2 KB)

Bannon did not have these anywhere (no `teardown/` at root on
`muse/web-upgrade`; `assets/models/face/` has no Undertaker/Kane hits).
Pulled to the same relative path as WH, for the AKI pipeline (No Mercy
Undertaker/Kane as retro attires):

- `customization/parts/no-mercy/faces/Face_Male_03_Undertaker_1D76.png`
  (1,149 B, blob `a5271bd3e0fc…`)
- `customization/parts/no-mercy/faces/Face_Male_67_Kane_1DE2.png`
  (1,012 B, blob `5bc4ca2b37da…`)

## Supporting docs (in this directory)

WH's own docs for the two characters, pulled verbatim for provenance:
`cain-elias-ATTIRE-SLOTS.md`, `cain-elias-CANON.md`,
`vainabel-ATTIRE-SLOTS.md`, `vainabel-CANON.md`,
`vainabel-attire1-tripo-pull-manifest.json`,
`vainabel-anatomy-PROOF.md`, `vainabel-anatomy-layers.json`,
`vainabel-anatomy-proof.json`.

NOT pulled (out of scope — models only): WH's auto-rig proof renders/docs
(`docs/proof/2026-10-23/auto-rig-*`), T-pose refs, anim-gap docs, and the
`anatomy/renders/` subtree. They stay in Western Heart.

## Completeness

The WH tree API truncates at 60,343 entries, so the roster dirs were fetched
directly (non-recursive subtree reads): `roster/cain-elias/` has attires 1–2
only, `roster/vainabel/` has attires 1–4 only, and no other `roster/` dir
matches cain/vain/abel/elias/undertaker/kane. The 12 WH GLBs inventoried are
complete for these two characters' roster dirs.

## Rig notes

- Cain rigged: 50 joints. Vain rigged: 73 joints. Different rigs (different
  Tripo3D rig versions) — the wiring lane should not assume one rig fits both.
- The 5 unrigged GLBs have 1 node, 0 skins, 0 animations — they are source
  material, not playable models. Re-rig/repair waits for the fixed converter
  pipeline (separate lane).
- The CDN Cain variant is rigged (50 joints, 1 animation) and compressed
  with gltfpack 0.22 — it is playable as-is once wired.
