# 2K26 coverage correction — the 119 re-converted GLBs

`docs/2K26-COVERAGE.md` (PR #194) counts the 119 already-converted 2K26
GLBs as "pulled" (8.1% of models). That count needs a correction: **those
119 GLBs were built with the flipped converter** (`mcd.py` did `(u, 1-v)`
when 2K's raw V is already glTF convention), so every texture on them was
mirrored vertically. They counted as pulled, but they were not good
models — the "good models" count for that set was **0**, not 119.

This PR (re-convert 119) fixes that: all 119 GLBs were re-converted from
the same 157 `.mcd` sources with the fixed converter from PR #198
(`muse/joemashups-2k26` @ `945cd42354`, raw V, no flip) and gated
(`tools/mcd2glb/verify_gate.py` A1 + A3 + A4, plus a numeric UV proof
against the flipped GLBs — `v_new == 1 - v_old`, bit-exact on all 119).
**When this PR merges, the "good models" count goes from 0 (flipped) to
119 (fixed).**

Notes:

- The flipped GLBs must never be wired into the game. The re-converted
  set lands at `assets/models/2k26/` (characters) and
  `assets/models/2k26/arena/` (arena pieces) with a manifest at
  `assets/models/2k26/index.json`.
- The 119 are still **untextured** — no `.DDS` colour textures were ever
  pulled for these 2K26 models. The texture pull + `texture_glbs.py`
  pass + the gate's texture-sampling A2 are a follow-up. The UVs are
  proven correct now (A2' numeric proof + the PR #198 fixed converter,
  proven on 31 textured models with a negative control).
- PR #194's branch was not edited (it is under review); this correction
  lives in the re-convert PR.
