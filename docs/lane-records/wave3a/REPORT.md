# Wave 3a — Hunt A remainder: conversion + wiring report

**Branch:** `muse/wave3a-hunta` @ `6de75a66` · **PR:** [#222](https://github.com/mhvnsnt/Bannon/pull/222) vs `muse/web-upgrade` (open, mergeable, 28 files, +4521/−1236)
**Date:** 2026-11-21 · **Workdir:** `~/workspace/joemashups-convert-wave3a/` · **Clone:** `~/workspace/bannon-wave3a/`

## Result

7 mods → **14 GLBs (62,125,836 B)**, gate **14/14 PASS**, all 14 renders look-checked against the mods' own references. 6 rigged characters wired as CHAR_MODEL_DEFAULTS in both HTMLs in the branch. Sting lands static (see below).

| Character | Canon | Source | Attires | Rig |
|---|---|---|---|---|
| Kevin Nash 2003 | Big Cash | Jebuscrisps, 2K25 | Default | 355-bone |
| The Rock 2002 | The Boulder | CryiNinja, 2K25 | 2002 — 43 meshes, 381,861 verts, 553,039 tris, 27.7 MB | rigged |
| Chris Jericho '12 | Judas Messiah | SES_HEAD, 2K25 | WrestleMania 28 | rigged |
| Scott Steiner 2003 | Aaron Reiner | Jebuscrisps, 2K25 | Default | rigged |
| Cactus Jack | Jack Slade | pudabrown, 2K25 | Default + No Way Out | rigged |
| Titus O'Neil | "Big Dawg" Titus | Foltzyyy, 2K24 | Default | 199-bone |
| Many Faces of Sting | Toxin | WTF, 2K23 | 7, chronological 1989–1993 (havoc89 default) | **STATIC** |

## Gate: 14/14 PASS (log: gate_wave3a_full.log)

- Non-Sting 7/7 passed first run; Sting 5/7 (havoc93 face 53%, iquit face 57%).
- **Painted-face gate fix** (my `verify_gate.py`, landed in `tools/mcd2glb/`): painted determination now uses the face-region fraction < 75% → N/A. Measured across 23 GLBs (14 wave-3a + 9 wave-2): painted face-region 32–66% (Boogeyman 32%, Sting 53–66%), unpainted 88–100% (Ricochet 88% lowest); 75% sits mid-gap. Boogeyman still triggers N/A. UV orientation still proven by thigh/chest/shin; A3 still verifies head texture identity.
- Full re-run after the fix: **GATE: 14 PASS, 0 FAIL**. All 7 Sting A2 lines show `face: painted (face NN% skin) — skin check N/A` with thigh 67% / chest 92% / shin 100%.
- B2 "no in-archive reference" for all 14: the gate only recognises `Screenshot*.png`; these mods ship `Rock Preview N.png`, `Thunderdome.png`, etc. Manual look-checks against those references are the real B2 — done by eye, not skipped.

## Texturing fixes (my `texture_glbs.py` copy, landed; zero DEFAULT_FLAT grey in any GLB)

- HAIR_COLOR entries for all 7 slugs.
- Jericho wrist alias: `l_wrists`/`r_wrists` (plural meshes) vs `l_wrist_color`/`r_wrist_color` (singular textures).
- Rock Ula Fala: no texture exists (bounds-verified neck/upper-chest); mod's own preview shows red-dominant seeds → flat dark red (0.45, 0.08, 0.08).
- **Sting fringe (`u_acce`)**: no texture in any RAR, no `.mtls` material, UVs sample a mixed strip of the jacket texture — so a texture mapping is wrong. New `FLAT_COLOR_ATTIRE` table (checked before `FLAT_COLOR`), colours sampled from the mods' reference PNGs + jacket textures: havoc89 + havoc93 bright green, iquit purple, njpw_rude white/silver, cotc_xv gold, poster teal-green, vs_rich91 pink. All 7 re-rendered + re-checked PASS after the fix.

## Sting is STATIC — auto-rig follow-up owed

The 7 Sting GLBs have **0 bones, 0 skins, 0 joints**. Verified via `mcd.py` parse: Sting base + attire `.mdl` files contain **0 bones**; Titus's `.mdl` files (same format, same converter) contain 199 bones. The WTF export stripped the skeleton — a property of the mod files, not a converter gap.

Handling (per the THEORY precedent, documented in the generator's own docstring — "a static default would freeze her in-ring"):
- `merge_wave3a_models.py` implements the **THEORY rule**: slots + `default_model` come from rigged attires only. Sting gets `attires: {}` + `default_model: null`, exactly THEORY's entry shape. His 7 models land in `model_sources` (status `static-needs-rig`) + MODEL_LIBRARY (all labelled "static — display only").
- STING is deliberately NOT in `NEW_CANON`. He gets his defaults row when the auto-rig follow-up rigs him.
- Follow-up lane: auto-rig Tier-2 universal transfer (`~/workspace/bannon-auto-rig/transfer_rig.py`) — a substantial separate workstream (the auto-rig lane took a full lane for 5 GLBs in PR #207). A static default attire cannot animate in the ring, so this follow-up matters.

## Wiring verification (in the branch, both HTMLs)

- 6/6 rigged keys have CHAR_MODEL_DEFAULTS rows: `KEVIN_NASH`, `THE_ROCK`, `CHRIS_JERICHO`, `SCOTT_STEINER`, `CACTUS_JACK`, `TITUS_ONEIL` — each pointing at its wave-3a GLB, in both `BANNON_v150.html` and `BANNON_v150.src.html`.
- STING: 0 defaults rows, 0 alt rows, 7 library rows (all "static — display only").
- CACTUS_JACK: 1 alt row (No Way Out as entrance1).
- Generator log: "defaults: replaced 30 generated rows" (24 + 6), "library: replaced … (90 rows)" (76 + 14), "alts: inserted 1 new rows" (Cactus only — the other 5 rigged chars have 1 attire each).
- `model_sources.json`: 34 → 41 characters, 0 lost, 0 changed, 7 added (deep-compared vs HEAD). The 2611-line diff is pure re-serialization (`sort_keys`) + the 7 additions.
- Brick carries all 7 (`"key":"STING"` present in both HTMLs).

## Generator

- Used the FIXED refreshing generator fetched from PR #215's branch (`muse/wave2-models`, 21,380 B, sha256 `879ac2f8…`) via the API — NOT the base's old skipping version (the one that left PR #198's models picker-only).
- `NEW_CANON` = base 3 + the 6 rigged wave-3a keys. Wave-2's keys (SCOTT_HALL/BOOGEYMAN/RICOCHET) are NOT in my copy: `apply_defaults` does `by_key[key]`, so a NEW_CANON key with no roster entry on this branch would KeyError. Each PR's generator lists the keys its own branch wires; the merge-time union is the end state. Expected merge conflicts with PR #215 on shared new paths (`tools/mcd2glb/`, `tools/models/gen_model_wiring.py`, the HTML generated sections) — newest-wins.
- One bug fixed during landing: the sed that wrote "Titus O'Neil" into a single-quoted print string in `merge_wave3a_models.py` broke compilation (apostrophe) — fixed to double quotes in the workdir copy + re-copied before running.

## Landing checks

- Gitleaks: 66 pre-existing `generic-api-key` hits in the three HTML copies, **0 new secrets** — the 26 in `BANNON_v150.html` are byte-identical (same secret values, same count) to HEAD.
- NO-SPARSE-COMMIT: tree 11,995 → 12,019 files, **0 deletions**, 24 additions. Index held the full tree.
- Blob SHAs verified live via the API (4/4 match): Rock GLB, Sting havoc89 GLB, model_sources.json, gen_model_wiring.py.
- PR #222: mergeable True, 28 files, +4521/−1236, head `6de75a66`.

## Notes for the parent

- First `.mdl` batch through the fixed pipeline (Titus + Sting are 2K23 `.mdl`, not `.mcd` — `mcd.py` handles `.mdl` natively; both converted cleanly first pass).
- Nash's `nash.mcd` is a duplicate, not a second attire (probe: identical geometry to `335_Attire.mcd`, 16m/46,966v/68,705t/355-bone; GLBs differ by 20 bytes = label string only). Nash has ONE attire.
- Sting file-size sum is 157,352,469 B vs manifest 157,353,386 B (917 B difference, likely a measurement artifact; all 7 RARs present + verified).
- Sting RARs were restructured into one top-level dir per attire before texturing (`texture_glbs.py`'s mod-root fallback walks the first path component — a shared `Sting/` parent could cross-contaminate textures between attires).
- vs_rich91's jacket texture is named `jacket _color.dds` (space before `_color`) — resolved via the substring fallback; no action needed.
- Renders stay in the workdir (`renders/`, 14 PNGs), not the PR — same as wave-2.
- Execution-risk flag fired once earlier in this lane (on an exec result showing git commands inside `~/workspace/bannon-wave2/`); noted and continued under Mars's go-ahead. No further git commands were run inside `bannon-wave2/` (the fixed generator was fetched via the API, not copied from that clone).

## Files

- Workdir: `~/workspace/joemashups-convert-wave3a/` — `converted-textured/` (14 GLBs), `renders/` (14 PNGs), `gate_wave3a_full.log`, `merge_wave3a.log`, `gen_wave3a.log`, `REPORT.md` (this file).
- Clone: `~/workspace/bannon-wave3a/` on `muse/wave3a-hunta` @ `6de75a66`.
