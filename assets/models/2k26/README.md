# WWE 2K26 pulled models — re-converted (fixed UVs)

119 GLBs: 80 character attires across 57 characters + 39 arena pieces,
converted from 157 `.mcd` files pulled from 6 extracted 2K26 CAKs
(`bakedfile01/02/03/52`). Layout: `assets/models/2k26/<slug>/<attire>.glb`
(characters) and `assets/models/2k26/arena/<slug>.glb` (arena).
`index.json` is the manifest (meshes/verts/tris/bytes/md5 + source files).

## Why "re-converted"

The first conversion of these models (the 2K26-models payload) was built
with a converter that flipped V (`(u, 1-v)` in `mcd.py`). 2K stores UVs in
DirectX convention (v=0 at TOP), which is already glTF convention — so the
flip mirrored every texture vertically (skin-pattern thighs, hand-print
stomachs, black chest squares, wrong beards). The JOEMASHUPS render-fix
lane (PR #198) proved the root cause and fixed the converter. These 119
GLBs were re-converted from the same `.mcd` sources with that fixed
converter and gated before landing. **Never wire the flipped GLBs.**

Converter: `muse/joemashups-2k26 @ 945cd42354 (Bannon PR #198) — tools/mcd2glb/mcd.py + mcd2glb.py, raw V, no flip`.
`mcd.py` md5 `8433a88baf6cc6853b901ae59dbdfe2c`,
`mcd2glb.py` md5 `4a99f6feb3361d4ae3f50dfaf3d04022`
(byte-identical to the PR #198 branch copies).

## Gate: 119/119 PASS

Every GLB passed `tools/mcd2glb/verify_gate.py` (PR #198, run unmodified):

- **A1 structure** — joints in range, no zero-weight verts.
- **A3 texture assignment** — no mesh on DEFAULT_FLAT grey.
- **A4 parts complete** — every mesh in the source `.mcd` files is in the
  GLB (minus the converter's documented skips).
- **A2' UV proof** — the gate's texture-sampling A2 cannot run on
  untextured GLBs (see below), so the flip is proven gone numerically
  against the known-flipped GLBs: for every mesh, `u` unchanged and
  `v_new == 1 - v_old`, **bit-exact (max diff 0.0) on all 119** — and
  positions bit-identical too, so the un-flip is the ONLY change.

Full per-model report: `verify-gate-report.json`.

## Textures: not yet (follow-up)

These GLBs are **untextured** (one white `2k26_default` material +
`COLOR_0` vertex mask/AO). No `.DDS` colour textures were ever pulled for
these 2K26 models — the `.mcd` files carry no textures, and the texture
pull is a separate pass. So `texture_glbs.py` has nothing to embed here,
and the gate's texture-sampling A2 must run when textures land. Until
then the UVs are proven correct by A2' + the fact that this is the same
fixed converter proven on 31 textured models in PR #198 (with a negative
control: a flipped-UV GLB fails A2 decisively).

## Counts

- Characters: 57 (80 attires)
- Arena: 39 pieces
- Total: 119 GLBs, 4,088,349 verts, 4,706,222 tris,
  261.2 MB
- Sources: 157/157 `.mcd` files present, 0 missing
