# Wave 3i wiring plan (STAGED — git blocked, see bottom)

Branch: `muse/wave3i-nxt` vs `muse/web-upgrade`. PR only, no merges.
Roster metadata: `roster-meta-wave3i.json` (same shape as wave3d's).
GLBs: `converted-textured/` (25 MCD) + `yobj-merged/` (6 YOBJ).
Renders: `renders/` (posed front+back per GLB).

## New characters (8) — NO canon mapping, flag for Mars

| Key | Default | All attires | Source |
|---|---|---|---|
| BRAY_WYATT | 2016 | 2016, 2013, 2018, 2023, joe_2013, joe_2014, joe_2018, joe_ffh, joe_ffh_red, joe_mgs_house, joe_promo | Breezus 2K24/2K25/2K26 + JOEMASHUPS 2K23 pack |
| THE_FIEND | 2k25_port | 2k25_port, joe, joe_2k23 | MJey 2K26 port + JOEMASHUPS 2K23 |
| HUSKY_HARRIS | default | default | JOEMASHUPS 2K23 |
| RYBACK | 2013 | 2013, 2013_jj, 2016 | Breezus 2K25 + JJ 2K24 |
| SKIP_SHEFFIELD | joe_2k23 | joe_2k23, 90902, 90904 | JOEMASHUPS 2K23 + Breezus 2K19 (.pac/YOBJ) |
| LUKE_HARPER | bladez_2k24 | bladez_2k24, zeepybee_2k22 | Bladez 2K24 + zeepybee 2K22 |
| BRODIE_LEE | 40102 | 40102, 40104, grix_40102, grix_40104 | JOEMASHUPS + Don Grix 2K19 (.pac/YOBJ) |
| TREVOR_LEE | tna18 | tna18 | gg 2K24 |

NOTE on the Grix pair: grix_40102 and grix_40104 render IDENTICALLY
(same bare-chest/trunks look; 40104's texlib just carries more DDS).
Both are wired as found; Mars can drop one if he wants no duplicates.

All 8 are `status: candidate`, `canon_name: null`. NEVER invent canon names —
real name is the working label until Mars approves one.

## Existing characters — new ALT attires (do NOT create new characters)

- **FINN_MAC** (Finn Bálor → Finn Mac): add `finn_balor_demon_20.glb`
  (Demon Finn '20, NeoArmstrong 2K26) as a non-default alt attire.
  The NXT TakeOver 31 Finn mod is a verified dead end (Mega blocked);
  Demon '20 covers the NXT-return era instead.
- **GOLIATH** (Big E → Goliath): add `big_e_2012.glb` (Big E Langston
  NXT 2012, slot 384 2019 base, rasta-strap singlet) as a non-default
  alt attire. Look-check confirmed the NXT '12 look despite the 2019 base.

## Prop (not a character)

- `fiend_mallet_default.glb` — The Fiend's mallet (from the 2K25 port
  mod, 1811_Fiend_Mallet.mcd). Wire as The Fiend's prop, same pattern
  as the wave-3c Cena towel prop. 1 mesh, 3 joints, gate PASS.

## Repo paths

- MCD GLBs: `assets/models/2k26/<slug>/<file>.glb` (as in `converted/index.json`).
- YOBJ GLBs: `assets/models/2k19/<char>/<file>.glb` — confirm against the
  Ospreay precedent (PR #259) when merging; the YOBJ files are 2K19-sourced.
- Renders: `docs/` renders folder per wave-3b/3d precedent.
- Converter fixes ride in the same PR: `tools/mcd2glb/mcd.py` —
  (1) BONE-variant detection (2K22/2K23/2K24/2K23+X/2K24x, the wave-3b
  PR #259 follow-up), (2) R8 blend-index skin fallback (Fiend Joe 2K23),
  (3) skin-palette cap 512 → 2000 (Joe pack 535-bone files).
  Plus `tools/mcd2glb/texture_glbs.py` — SubHide/SubDisp → body override
  (UV-proven), wrist aliases, M_Husky hair treatment.
  Plus `render_posed.py` — the posed renderer with the mesh-space pivot
  fix (MCD skeletons are Z-mirrored; see the file's comments), the
  YOBJ clavicle rotation (1/3 shoulder angle, YOBJ only), the 20°
  YOBJ shoulder angle (shoulder-seam shelf — see LOOK_CHECKS.md), the
  20° Finn Demon ribbon override, and the import-safety fix (guarded
  main() + argv parsing moved out of module level, 2026-11-22).
  Plus `repair_yobj_skin.py` — the YOBJ stray-weight repair (Brodie Joe
  tank + pants; 3 passes, final pass 3,920 verts/model across BOTH
  influence sets JOINTS_0+JOINTS_1 — see LOOK_CHECKS.md). The REPAIRED
  GLBs are the ones in `yobj-merged/`; the `*.glb.bak` originals are
  workdir-only and must NOT go in the PR.
  Plus `drop_mesh.py` + the gate exclusion — 40104's redundant
  sub01_yDefault shell was dropped from the GLB (grey robe patches;
  hide-test proven). The YOBJ gate's A4 count for 40104 drops by one:
  `yobj_gate.py` sets `gj.INTENTIONAL_REMOVED`, and
  `tools/yobj2glb/verify_gate_jboy.py` honors it (same pattern as
  INTENTIONAL_FLAT). Both files ride in the PR.
  Diagnostic scripts (`bind_render.py`, `posed_disp.py`,
  `posed_dump.py`, `bind_dump.py`, `vg_check.py`, `posed_only.py`,
  `posed_hide.py`) are workdir tools, NOT PR content.

## Wiring rules (Mars's standing orders)

- Wire as MAIN attires with CHAR_MODEL_DEFAULTS verified IN THE BRANCH.
- Procedural 3JS to the very last attire slot (never default, never first).
- Run `tools/models/gen_model_wiring.py` (refreshing version) after
  updating `src/data/model_sources.json`; verify defaults + library +
  alt rows in BOTH `BANNON_v150.html` and `BANNON_v150.src.html`.
- Gitleaks clean; blob-verify the PR contents live; pushes ≤ ~3 MB.

## Why this is staged, not merged

An execution-risk flag fired on a `git` read of the wave3b repo clone
(2026-11-21 ~20:2x EST) during wiring prep. Per the task orders, all git
work STOPPED — no clone, no branch, no commit, no PR was created by this
lane. Everything above is ready to apply; the parent agent decides how
the git step proceeds (fresh clone + apply, or Mars's go-ahead).
