# Universal Rig W3-A — Gate Report (2K23 mods + W2-routed files)

Wave 3 lane A of the universal-rig program (Mars, 2026-11-22: ALL
models on ONE universal 175-joint rig, the 2K26 way). Lane A covers
the 2K23 mods (40 files) + the 8 core-incomplete files routed out of
W2 (bret_hart WM12, captain_unity x3, melissa_kennedy x3, penta_2k25)
= 48 files; lane B (h3b) covers the 2K24 + 2K25 mods (41 files) on
a separate PR.

- **Branch:** `muse/universal-rig-w3a` vs `muse/web-upgrade`
- **Base head at last refresh:** `09eb8c9982a7`
- **Files processed:** 48 / 48
- **Pipeline-pass:** 48 (45 male ref, 3 female ref)
- **W4-path:** 0 | **Source-defect:** 0 | **Meshopt-hold:** 0 | **Pipeline-fail:** see below
- **Vector strips:** 0 outputs stripped + re-verified
- **A11(b) exceptions (documented):** 0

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
| `assets/models/2k26/abyss/abyss_default.glb` | ABYSS | 368 | 145/175 | upright | male | normal/winding agreement 99.70% | PASS | PASS | no | PASS |
| `assets/models/2k26/aj_styles/aj_styles_bfg_05.glb` | AJ_STYLES | 199 | 145/175 | upright | male | normal/winding agreement 99.71% | PASS | PASS | no | PASS |
| `assets/models/2k26/aj_styles/aj_styles_june_02.glb` | AJ_STYLES | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/aj_styles/aj_styles_nov_02.glb` | AJ_STYLES | 199 | 145/175 | upright | male | normal/winding agreement 99.70% | PASS | PASS | no | PASS |
| `assets/models/2k26/aj_styles/aj_styles_unbreakable_05.glb` | AJ_STYLES | 199 | 145/175 | upright | male | normal/winding agreement 99.71% | PASS | PASS | no | PASS |
| `assets/models/2k26/bray_wyatt/bray_wyatt_joe_2013.glb` | BRAY_WYATT | 535 | 145/175 | inverted | male | normal/winding agreement 99.73% | PASS | PASS | no | PASS |
| `assets/models/2k26/bray_wyatt/bray_wyatt_joe_2014.glb` | BRAY_WYATT | 535 | 145/175 | inverted | male | normal/winding agreement 99.73% | PASS | PASS | no | PASS |
| `assets/models/2k26/bray_wyatt/bray_wyatt_joe_2018.glb` | BRAY_WYATT | 491 | 145/175 | inverted | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/bray_wyatt/bray_wyatt_joe_ffh.glb` | BRAY_WYATT | 199 | 145/175 | inverted | male | normal/winding agreement 99.66% | PASS | PASS | no | PASS |
| `assets/models/2k26/bray_wyatt/bray_wyatt_joe_ffh_red.glb` | BRAY_WYATT | 199 | 145/175 | inverted | male | normal/winding agreement 99.83% | PASS | PASS | no | PASS |
| `assets/models/2k26/bray_wyatt/bray_wyatt_joe_mgs_house.glb` | BRAY_WYATT | 326 | 145/175 | inverted | male | normal/winding agreement 99.83% | PASS | PASS | no | PASS |
| `assets/models/2k26/bray_wyatt/bray_wyatt_joe_promo.glb` | BRAY_WYATT | 326 | 145/175 | inverted | male | normal/winding agreement 99.78% | PASS | PASS | no | PASS |
| `assets/models/2k26/bret_hart/bret_hart_wrestlemania_12_96.glb` | BRET_HART | 301 | 120/175 | upright | male | normal/winding agreement 99.73% | PASS | PASS | no | PASS |
| `assets/models/2k26/captain_unity/captain_unity_fully_loaded.glb` | CAPTAIN_UNITY | 209 | 149/175 | upright | male | normal/winding agreement 99.70% | PASS | PASS | no | PASS |
| `assets/models/2k26/captain_unity/captain_unity_judgement_day.glb` | CAPTAIN_UNITY | 209 | 149/175 | upright | male | normal/winding agreement 99.70% | PASS | PASS | no | PASS |
| `assets/models/2k26/captain_unity/captain_unity_no_way_out.glb` | CAPTAIN_UNITY | 209 | 149/175 | upright | male | normal/winding agreement 99.67% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit/chris_benoit_attire10.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit/chris_benoit_attire2.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit/chris_benoit_attire3.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit/chris_benoit_attire4.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit/chris_benoit_attire5.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit/chris_benoit_attire6.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit/chris_benoit_attire7.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit/chris_benoit_attire8.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit/chris_benoit_attire9.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit/chris_benoit_default.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire1.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire10.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire2.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire3.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire4.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire5.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire6.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire7.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire8.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire9.glb` | CHRIS_BENOIT | 199 | 145/175 | upright | male | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/fiend/fiend_joe.glb` | THE_FIEND | 326 | 145/175 | inverted | male | normal/winding agreement 99.91% | PASS | PASS | no | PASS |
| `assets/models/2k26/fiend/fiend_joe_2k23.glb` | THE_FIEND | 212 | 120/175 | inverted | male | normal/winding agreement 99.78% | PASS | PASS | no | PASS |
| `assets/models/2k26/husky_harris/husky_harris_default.glb` | HUSKY_HARRIS | 670 | 145/175 | inverted | male | normal/winding agreement 99.82% | PASS | PASS | no | PASS |
| `assets/models/2k26/karl_anderson/karl_anderson_default.glb` | KARL_ANDERSON | 199 | 145/175 | upright | male | normal/winding agreement 99.99% | PASS | PASS | no | PASS |
| `assets/models/2k26/luke_gallows/luke_gallows_default.glb` | LUKE_GALLOWS | 199 | 145/175 | upright | male | normal/winding agreement 99.62% | PASS | PASS | no | PASS |
| `assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb` | MELISSA_KENNEDY | 398 | 151/175 | inverted | female | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb` | MELISSA_KENNEDY | 398 | 151/175 | inverted | female | normal/winding agreement 99.65% | PASS | PASS | no | PASS |
| `assets/models/2k26/melissa_kennedy/melissa_kennedy_hairswap.glb` | MELISSA_KENNEDY | 398 | 151/175 | inverted | female | normal/winding agreement 99.69% | PASS | PASS | no | PASS |
| `assets/models/2k26/penta/penta_2k25.glb` | PENTAGON_JR | 209 | 149/175 | upright | male | normal/winding agreement 99.66% | PASS | PASS | no | PASS |
| `assets/models/2k26/road_dogg/road_dogg_default.glb` | ROAD_DOGG | 181 | 120/175 | upright | male | normal/winding agreement 99.64% | PASS | PASS | no | PASS |
| `assets/models/2k26/skip_sheffield/skip_sheffield_joe_2k23.glb` | SKIP_SHEFFIELD | 199 | 145/175 | inverted | male | normal/winding agreement 99.73% | PASS | PASS | no | PASS |
| `assets/models/2k26/terry_funk/terry_funk_default.glb` | TERRY_FUNK | 418 | 145/175 | upright | male | normal/winding agreement 99.70% | PASS | PASS | no | PASS |

## Notes

- Nothing in this report is called "perfected" — that word is
  Mars's call only.
- Renders are EEVEE (16 TAA samples, same scene/framing/768×1024),
  not Cycles: under contention a Cycles frame took 20–35 min and
  kept getting killed; EEVEE reads identically for the deformation
  eye-check (proven side-by-side by W2 on Liv Morgan).
- Lane workdir: `~/workspace/bannon-working-game/universal-rig/w3a/`
  (results/*.json per file, logs/, renders/, a11_a10_audit.json).
