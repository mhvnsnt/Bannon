# Universal Rig W3B — Gate Report (2K24 + 2K25 mods)

Wave 3 lane B of the universal-rig program (Mars, 2026-11-22: ALL
models on ONE universal 175-joint rig, the 2K26 way). Lane B covers
the 2K24 mods (11 files) + 2K25 mods (30 files) = 41 files; lane A
(h3a) covers the 2K23 mods + the 8 W2-routed files on a separate PR.

- **Branch:** `muse/universal-rig-w3b` vs `muse/web-upgrade`
- **Base head at last refresh:** `09eb8c9982a7`
- **Files processed:** 41 / 41
- **Pipeline-pass:** 41 (38 male ref, 3 female ref)
- **W4-path:** 0 | **Source-defect:** 0 | **Meshopt-hold:** 0
- **Vector strips:** 3 outputs stripped + re-verified
- **A11(b) exceptions (documented):** 1

## Pipeline (per file, no exceptions)

FULL named retarget (`retarget_named.py`) against the fixed-Cody male
reference or the female reference (`female_ref.glb`, md5-verified);
skeleton variant measured at intake per file (shoulder < 0.37 m AND
finger < 0.92 = female, frame-gated; measurement overrules the
character list). Gates: V1–V9 + flip-check + pose test + real 2K26
clip playback (Reach-Chop 17926A6CD2694320 f10–80) + gate suite
(A0/A1/A5/A7/V4b; A2 informational — the retarget preserves UVs
byte-identically, so output A2 always equals source A2) + A10
(0 verts on `vector`) + A11 (weight sums 1.0; A11(b) per the
coordinator ruling below). Renders in the REAL 2K26 idle frame
(Entrance 8407 frame 1355, front + 3/4 views, EEVEE 768×1024),
look-checked by eye for every file — idle renders are the arbiter.

## Passed files

| File | Chars | Src joints | Core | Frame | Ref | A5 | A10 | A11 | Strip | Render |
|---|---|---|---|---|---|---|---|---|---|---|
| `assets/models/2k26/aj_styles/aj_styles_default.glb` | AJ_STYLES | 525 | 149/175 | upright | male | normal/winding agreement 99.78% | PASS | PASS | no | PASS |
| `assets/models/2k26/big_e/big_e_2012.glb` | BIG_E | 209 | 149/175 | inverted | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/bradshaw/bradshaw_acolytes99.glb` | BRADSHAW | 346 | 149/175 | upright | male | normal/winding agreement 99.70% | PASS | PASS | no | PASS |
| `assets/models/2k26/bray_wyatt/bray_wyatt_2013.glb` | BRAY_WYATT | 353 | 149/175 | inverted | male | normal/winding agreement 99.73% | PASS | PASS | no | PASS |
| `assets/models/2k26/bray_wyatt/bray_wyatt_2016.glb` | BRAY_WYATT | 346 | 149/175 | inverted | male | normal/winding agreement 99.76% | PASS | PASS | no | PASS |
| `assets/models/2k26/cactus_jack/cactus_jack_alternate.glb` | CACTUS_JACK | 329 | 149/175 | inverted | male | normal/winding agreement 99.74% | PASS | PASS | yes | PASS |
| `assets/models/2k26/cactus_jack/cactus_jack_classic.glb` | CACTUS_JACK | 329 | 149/175 | inverted | male | normal/winding agreement 99.74% | PASS | PASS | yes | PASS |
| `assets/models/2k26/cactus_jack/cactus_jack_default.glb` | CACTUS_JACK | 570 | 149/175 | upright | male | normal/winding agreement 99.72% | PASS | PASS (b-exc) | no | PASS |
| `assets/models/2k26/cactus_jack/cactus_jack_nowayout.glb` | CACTUS_JACK | 329 | 149/175 | upright | male | normal/winding agreement 99.74% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_jericho/chris_jericho_wm28.glb` | CHRIS_JERICHO | 209 | 149/175 | upright | male | normal/winding agreement 99.81% | PASS | PASS | no | PASS |
| `assets/models/2k26/farooq/farooq_default.glb` | FAROOQ | 209 | 149/175 | upright | male | normal/winding agreement 99.70% | PASS | PASS | no | PASS |
| `assets/models/2k26/gorgon/gorgon_big_daddy_v.glb` | GORGON | 209 | 149/175 | upright | male | normal/winding agreement 99.93% | PASS | PASS | no | PASS |
| `assets/models/2k26/gorgon/gorgon_big_daddy_voodoo.glb` | GORGON | 209 | 149/175 | upright | male | normal/winding agreement 99.91% | PASS | PASS | no | PASS |
| `assets/models/2k26/gorgon/gorgon_mabel_wwf.glb` | GORGON | 209 | 149/175 | upright | male | normal/winding agreement 99.80% | PASS | PASS | no | PASS |
| `assets/models/2k26/gorgon/gorgon_viscera_2006.glb` | GORGON | 209 | 149/175 | upright | male | normal/winding agreement 99.96% | PASS | PASS | no | PASS |
| `assets/models/2k26/gorgon/gorgon_viscera_ministry.glb` | GORGON | 209 | 149/175 | upright | male | normal/winding agreement 99.92% | PASS | PASS | no | PASS |
| `assets/models/2k26/kevin_nash/kevin_nash_default.glb` | KEVIN_NASH | 355 | 149/175 | upright | male | normal/winding agreement 99.71% | PASS | PASS | no | PASS |
| `assets/models/2k26/khali/khali_default.glb` | GREAT_KHALI | 130 | 120/175 | upright | male | normal/winding agreement 99.97% | PASS | PASS | no | PASS |
| `assets/models/2k26/lita/lita_default.glb` | LITA | 597 | 151/175 | upright | female | normal/winding agreement 99.80% | PASS | PASS | no | PASS |
| `assets/models/2k26/luke_harper/luke_harper_bladez_2k24.glb` | LUKE_HARPER | 453 | 120/175 | inverted | male | normal/winding agreement 99.98% | PASS | PASS | no | PASS |
| `assets/models/2k26/muta/muta_default.glb` | KIKO_TANAKA | 211 | 151/175 | upright | male | normal/winding agreement 99.79% | PASS | PASS | no | PASS |
| `assets/models/2k26/priest/priest_default.glb` | DAMIAN_PRIEST | 310 | 149/175 | upright | male | normal/winding agreement 99.76% | PASS | PASS | no | PASS |
| `assets/models/2k26/randy_orton/randy_orton_retro.glb` | RANDY_ORTON | 209 | 149/175 | upright | male | normal/winding agreement 99.61% | PASS | PASS | no | PASS |
| `assets/models/2k26/randy_orton/randy_orton_retro_polo.glb` | RANDY_ORTON | 209 | 149/175 | upright | male | normal/winding agreement 99.68% | PASS | PASS | no | PASS |
| `assets/models/2k26/randy_orton/randy_orton_retro_tee.glb` | RANDY_ORTON | 209 | 149/175 | upright | male | normal/winding agreement 99.68% | PASS | PASS | no | PASS |
| `assets/models/2k26/ric_flair/ric_flair_starrcade_87.glb` | RIC_FLAIR | 336 | 147/175 | upright | male | normal/winding agreement 99.70% | PASS | PASS | no | PASS |
| `assets/models/2k26/ricochet/ricochet_pwg.glb` | RICOCHET | 209 | 149/175 | upright | male | normal/winding agreement 99.64% | PASS | PASS | yes | PASS |
| `assets/models/2k26/ryback/ryback_2013.glb` | RYBACK | 201 | 147/175 | inverted | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/ryback/ryback_2013_jj.glb` | RYBACK | 211 | 151/175 | inverted | male | normal/winding agreement 99.66% | PASS | PASS | no | PASS |
| `assets/models/2k26/ryback/ryback_2016.glb` | RYBACK | 201 | 147/175 | inverted | male | normal/winding agreement 99.64% | PASS | PASS | no | PASS |
| `assets/models/2k26/scott_steiner/scott_steiner_default.glb` | SCOTT_STEINER | 210 | 149/175 | upright | male | normal/winding agreement 99.73% | PASS | PASS | no | PASS |
| `assets/models/2k26/stephanie_mcmahon/stephanie_mcmahon_raw_2002.glb` | STEPHANIE_MCMAHON | 398 | 151/175 | upright | female | normal/winding agreement 99.72% | PASS | PASS | no | PASS |
| `assets/models/2k26/stephanie_mcmahon/stephanie_mcmahon_wm16_2018.glb` | STEPHANIE_MCMAHON | 502 | 151/175 | upright | female | normal/winding agreement 99.64% | PASS | PASS | no | PASS |
| `assets/models/2k26/the_miz/the_miz_default.glb` | THE_MIZ | 226 | 149/175 | upright | male | normal/winding agreement 99.74% | PASS | PASS | no | PASS |
| `assets/models/2k26/the_rock/the_rock_a0_2002.glb` | THE_ROCK | 231 | 149/175 | upright | male | normal/winding agreement 99.63% | PASS | PASS | no | PASS |
| `assets/models/2k26/titus_oneil/titus_oneil_2019.glb` | TITUS_ONEIL | 199 | 145/175 | upright | male | normal/winding agreement 99.63% | PASS | PASS | no | PASS |
| `assets/models/2k26/titus_oneil/titus_oneil_default.glb` | TITUS_ONEIL | 199 | 145/175 | upright | male | normal/winding agreement 99.63% | PASS | PASS | no | PASS |
| `assets/models/2k26/titus_oneil/titus_oneil_suit.glb` | TITUS_ONEIL | 199 | 145/175 | upright | male | normal/winding agreement 99.68% | PASS | PASS | no | PASS |
| `assets/models/2k26/trevor_lee/trevor_lee_tna18.glb` | TREVOR_LEE | 400 | 147/175 | inverted | male | normal/winding agreement 99.68% | PASS | PASS | no | PASS |
| `assets/models/2k26/triple_h/triple_h_noc_2008.glb` | TRIPLE_H | 272 | 145/175 | upright | male | normal/winding agreement 99.67% | PASS | PASS | no | PASS |
| `assets/models/2k26/x_kid/x_kid_syxx_2k25.glb` | X_KID | 376 | 149/175 | upright | male | normal/winding agreement 99.56% | PASS | PASS | no | PASS |

## Vector strips (A10)

`retarget_named.py`'s vector-strip is DEAD CODE (`vector` IS in
core175, so the identity branch fires first — found by W2 and
(i3b)). These outputs were stripped with the dtype-aware
position-fallback tool (`tools/strip_vector_position.py`:
vector-only non-hair verts -> nearest DEFORMER_ALLOW joint by 3D
bind distance; hair verts -> head-region joints) and FULLY
re-verified (V1–V9, flip, pose, clip, gate, A10/A11) after the
strip. `retarget_named.py` was NOT modified (tool owner's job).

- `assets/models/2k26/cactus_jack/cactus_jack_alternate.glb` — 3918 verts stripped (3607 vector-only), fallback {'J_Jaw': 3144, 'J_Clavicle_R': 2, 'J_Head': 459, 'J_Clavicle_L': 2}
- `assets/models/2k26/cactus_jack/cactus_jack_classic.glb` — 3918 verts stripped (3607 vector-only), fallback {'J_Jaw': 3144, 'J_Clavicle_R': 2, 'J_Head': 459, 'J_Clavicle_L': 2}
- `assets/models/2k26/ricochet/ricochet_pwg.glb` — 242 verts stripped (242 vector-only), fallback {'J_Jaw': 194, 'J_Head': 48}

## A11(b) exceptions (coordinator ruling)

Coordinator ruling (Torrie A11(b), 2026-11-23): A11(b) as written
is a CONVERTER check (catches the converter emitting JOINTS_0
only). The retarget's contract is top-4 merged with
redistribution — A11(a) passing at 1.0000 proves no weight was
lost. If a file's source is multi-set (JOINTS_0+1) and the
retarget merges to top-4 with A11(a) = 1.0, the file gets a
DOCUMENTED A11(b) exception and PASSES. The lossless
8-influence record lives in the source file.

- `assets/models/2k26/cactus_jack/cactus_jack_default.glb` — source max N=8 (2 sets, 6529 verts over 4 influences); output 1 set, A11(a) 1.0

## Notes

- Nothing in this report is called "perfected" — that word is
  Mars's call only.
- Renders are EEVEE (16 TAA samples, same scene/framing/768×1024),
  not Cycles: under contention a Cycles frame took 20–35 min and
  kept getting killed; EEVEE reads identically for the deformation
  eye-check (proven side-by-side by W2 on Liv Morgan).
- Lane workdir: `~/workspace/bannon-working-game/universal-rig/w3b/`
  (results/*.json per file, logs/, renders/, a11_a10_audit.json).
