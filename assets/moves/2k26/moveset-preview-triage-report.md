# Stage 4 Triage Report — 152 clips, rendered and eye-checked

**Date:** 2026-11-27. **Lane:** Bannon moveset build, `stages/stage4/`.
**Verdict: PASS 151 / FLAG 1 / UNDECIDED 0.**

The renders — not the verify numbers — decided. Only one clip is flagged, and it is a
single impact-frame hand/mat issue, not a broken motion. Every other triage clip reads
correctly on a real rigged body, including the worst V2b-mean fail (29.65 deg) and the
worst V2c outlier (13.22 mm).

## 1. Triage-list reconciliation (exact, no discrepancy)

Rule applied per bucket from `verify.json`: non-flip `v2b_mean_deg >= 10.0` OR
`v2c_max_mm > 3.1`, overlap removed. Flip lists regenerated as
`flip_candidates.txt ∩ bucket.txt` and verified against `summary.json` (flip=40 total,
grapples=18).

| Bucket | Triage clips | V2b-mean fails (non-flip) | V2c >3.1 mm | Overlap (both) |
|---|---:|---:|---:|---:|
| grapples_a | 44 | 42 | 3 | 1 (5B3277758E8CEC98) |
| grapples_b | 47 | 45 | 3 | 1 (EC7AED52F9D7D88D) |
| strikes | 23 | 22 | 1 | 0 |
| dives | 0 | 0 | 0 | 0 |
| submissions | 7 | 6 | 1 | 0 |
| other | 31 | 29 | 2 | 0 |
| **Total** | **152** | **144** | **10** | **2** |

Per-bucket verify counts match the bucket lists exactly (1248/1249/660/78/142/670),
0 missing/extra. All 6 named V2c outliers are in the list with matching names/values.
Marginal include: C350D5B7A9F1E4D4 (grapples_b, V2c 3.115 mm, just over the 3.1 line).
Worst 10 V2b-mean fails: 5B3277758E8CEC98 29.65, 33905A639486ED17 17.68,
AD71B5AEAFB267A7 15.70, 2856881F5A10A4D6 15.51, 753C3931B490AA24 15.25,
DCA13C867A620981 14.85, B4F2E8B3D529FD3F 14.41, 9FE07A6F04382DC4 14.13,
41221FDBD80C3F47 13.65, EC7AED52F9D7D88D 13.36 deg.

## 2. Rendering — 578 frames, all four chunks done

- **Renderer:** `stages/stage4/render_verify_stage4.py`, a copy of the retargeter lane's
  `render_verify.py` with exactly two changes: (1) camera azimuth parameter `az_deg`
  (default 33.53 reproduces the original +X/-Y 3/4 framing; 0 = straight front view);
  (2) inserts the retargeter code dir into `sys.path` before importing `mixamo_map`, and
  `main()` fails hard if `REVERSE_MAP` is empty. Bodies: `bannon_2k26_flipped.glb`
  (attacker) + `neville_2k26_flipped.glb` (receiver).
- **Frames:** 578 PNGs in `stages/stage4/frames/<hash>/` (152 clip dirs, 0 zero-byte),
  ~130 MB apparent. Standard clips: 3 frames [0, mid, last]. Suplex-family clips (40):
  5 frames [0, mid, last-120, last-60, last] — the final-2-seconds C2 check. Priority 15
  clips (6 named V2c outliers + worst 10 V2b-mean fails) also got a front view [0, mid, last].
- **Chunks:** chunk1 209 frames (~14 min), chunk2 141 (~9 min), chunk3 114 (~7.4 min),
  chunk4 114. All EXIT=0, `REVERSE_MAP entries: 52`, 0 errors. Frame inventory verified
  against `render_manifest.json`: 578 expected, 578 on disk, 152 dirs.
- **Framing:** per-frame camera — one job per frame, center = Hips XZ at that frame,
  `target_z = clamp(hips worldY, 0.45, 1.05)`, `cam_dist = 5.0`. Chosen after the first
  fixed-camera run cut bodies off at the frame edges. Per-frame centering can mask
  teleports, so teleporting was checked numerically against the source instead (section 4).
- **Contact sheets:** 38 sheets in `stages/stage4/sheets/` (`sheet_01.png` … `sheet_38.png`),
  4 clips per sheet, clips #001–#152 in (bucket, -V2b-mean) order. Every clip was eye-checked
  from its sheet; suspicious clips were re-checked at full frame size.

### Renderer incident — the bind-pose renders (found and fixed, 2026-11-27)

The first 209 chunk-1 frames (v1 fixed-camera, then v1b per-frame re-run) silently showed
the BIND POSE carried by root motion only, not the clip poses. Cause: the stage4 copy of
`render_verify.py` lives in `stages/stage4/`, so its `sys.path.insert(0, dirname)` did not
include the retargeter code dir and `from mixamo_map import REVERSE_MAP` failed silently
(`except: pass` → `REVERSE={}`), so all `mixamorig:*` tracks were skipped in `Poser.pose`
(only `_root` + `_hipsLocal` applied). Proven by a probe script that printed bone world
positions and rendered the same clip+frame: AD71B5AEAFB267A7 f404 was inverted in mid-air
(head z=1.07, hips z=1.74, feet z=2.66–2.70) and f807 lying flat on the mat in the probe,
while the chunk-1 renders showed an upright standing body. **All eye-check observations
from the bind-pose frames are VOID.** The fix (the two changes above, plus the hard guard)
was verified by re-rendering AD71B5AEAFB267A7 f404, which then matched the probe exactly.
Chunk 1 was re-rendered with the fixed renderer; chunks 2–4 were rendered with it from
the start. All 578 frames on disk are fixed-renderer frames.

A second, smaller sheet bug was also found and fixed before eye-checking: the sheet
builder's `{hash}_f*.png` glob also matched `{hash}_front_f*.png`, so the 15 priority
clips' 3/4 strips duplicated their front frames. Fixed to exact 4-digit globs and the
sheets were rebuilt (38 sheets, clips #001–#152, no gaps).

## 3. The one FLAG

| # | Hash | Name | Verdict |
|---|---|---|---|
| #083 | DAF9A17830F63F36 | Snapmare Driver [grapples_b] | **FLAG** |

**Defect — f113 (impact frame, the clip midpoint):** the left hand clips ~13 cm below
the mat and reads as a DETACHED FRAGMENT lying on the mat to the left of the head.
Full-frame check of f113 and f105, plus an FK probe in Blender:

- f105 (dive): body clean, no fragment. f0/f165/f225: clean, no fragment.
- f113 probe: J_Wrist_L (-0.100, -0.974, 0.111), hand extends to (-0.20, -1.23, 0.02);
  555 mesh verts below the floor (lowest z = -0.13 m at (0.045, -0.951)); the hand is
  CONNECTED — its forearm is occluded under the torso, so the visible hand looks
  separate. The pose matches the source (V2c 1.94 mm).
- So: not a detached mesh and not a broken joint — the hand is under the body at the slam
  impact and the retargeted proportions push it through the floor. It is still a visible
  defect in the render at f113, so it is flagged rather than passed. Impact-frame only;
  the rest of the clip (dive → flat → rise to standing) reads correctly.

## 4. Source checks (verify-defect rule — source truth is not a defect)

Tool: `/tmp/source_check.py` (reuses the retargeter's own `load_clip` +
`verify_retarget.sample_track`). Checked the 15 priority clips plus the near-static
clips and the flagged clip. Findings:

- **Stunner 2/3 root snap is SOURCE truth — do not flag, do not repair.** CE4611AE7378F03B
  (Stunner 2, V2c 12.87 mm) and 375533695889FC70 (Stunner 3, V2c 13.22 mm) both have a
  max single-frame J_Root jump of 92.5 cm at frame 6, vector (-0.7, -92.5, 1.7); J_Hips
  jumps 91.2 cm at frame 6. The retargeted Hips are smooth (0.81 → 0.057 → 0.075 m): the
  performer drops to the mat early and stays flat. Both PASS.
- **Big suplexes also have source-side single-frame root snaps:** 2856881F5A10A4D6 122.7 cm
  at f309, 33905A639486ED17 109.3 cm at f73, 9FE07A6F04382DC4 110.7 cm at f74,
  AD71B5AEAFB267A7 61.5 cm at f169, DCA13C867A620981 114.3 cm at f45. Retargeted hipsY mid
  1.5–1.8 m (performer up high/inverted), end 0.07 m (flat on mat). Source-faithful; the
  inversion and the flat end are in the source. All PASS.
- **Smooth-source clips (max jump ≤ ~7 cm):** 41221FDBD80C3F47, 5B3277758E8CEC98 (max 1.9 cm;
  retargeted hipsY 0.19–0.23 m throughout — performer stays low the whole clip),
  672450921F23499C (hipsY 0.08→0.15→0.07, flat throughout), 753C3931B490AA24,
  B4F2E8B3D529FD3F, C4EA22313BB6C851 (hipsY 0.17→0.07→0.08, low throughout),
  D0CE13F34475FA5D (hipsY 0.118→0.064→0.086, low throughout), EC7AED52F9D7D88D
  (hipsY 0.066→0.185→0.082, flat throughout). All PASS.
- **Near-static frames are source holds, not frozen retargets.** 1A571609EC84C2CE (High Angle
  Spinebuster): source root moves ≤2.4 cm total, hips ~1 cm — a standing hold in the source.
  63BBEBEE74399D35 (Go Home Driver, 46 frames): source root/hips near-static (max 1-frame
  jump 0.2 cm), a held ground position. 672453921F234EB5 (Chokeslam 11 2, 131 frames): the
  SOURCE IS COMPLETELY STATIC (J_Root all zeros, J_Hips constant, max 1-frame jump 0.0 cm) —
  a frozen source pose; the retarget matches it (hipsY 0.08 constant). All PASS.
- **No C2 sit-up anywhere.** The 40 suplex-family clips' final-2-seconds frames (last-120,
  last-60, last) were checked: victim-side clips STAY flat at the end (e.g. Fallaway Slam 4,
  Northern Lights Suplex 5 2, Suplex 9, Fireman's Carry Sidewalk Slam, Stalling Butterfly
  Suplex, Chokeslam 11 2) and attacker-side clips end standing. The receiver-sitting-up
  defect did not reappear in any triage clip.

## 5. What the renders show overall (read, not numbers)

- **Most triage clips are victim-side motions.** The performer is the one being lifted,
  flipped, or slammed: standing → inverted/horizontal in the air → flat on the mat, and
  staying flat. That is legitimate one-sided AnimIT motion, faithful to source (V2a passes
  everywhere — joint angles match the source). Do not flag faithful clips as broken for
  being the victim side; the pairing lane needs the attacker side, not a re-retarget.
- **V2b-mean and V2c do not predict what the render shows.** The worst V2b-mean fail
  (The Devil Inside 1, 29.65 deg) renders as a coherent ground writhing/rolling sequence;
  the worst V2c outliers (Stunner 3 13.22 mm, Stunner 2 12.87 mm, Burning Lariat 8.37 mm,
  Wilde Thing 5.79 mm, Chokeslam 11 2 5.48 mm) all render as coherent victim-side motion.
  The one flagged clip has V2c 1.94 mm — the numbers would have cleared it. The renders
  decided, and they mostly clear the numbers' fails.
- **No broken limbs, no detached meshes, no impossible joints** in any of the 152 clips at
  the sampled frames, apart from the single #083 hand/mat case above. No clip ends in a
  pose that contradicts its move name (suplexes end flat or standing as their side dictates).

## 6. Caveats

- **Solo renders only.** All 152 triage clips are single-performer (`performers[0]`, role
  attacker); zero of them appear in `clip_pairs.json` (103 keys) or `motion_pairs.json`
  (90 entries), so no verified pair partner exists for any triage clip and paired rendering
  was not available from prior verified work. Contact plausibility is judged against the
  move name and the source motion, not against a partner body — the pairing lane still
  needs to check two-body contact for these moves.
- **Sparse sampling.** 3 frames per clip (5 for suplex-family) can miss a defect between
  samples. The priority 15 got a front view as well. Nothing between the sampled frames
  is claimed.
- **Per-frame centering** (section 2) masks teleports in the renders; teleporting was covered
  by the numeric source checks in section 4, not by the images.
- **No clip files were edited, rewritten, or 'fixed'.** Read-only everywhere except
  `stages/stage4/`. The flagged clip is reported, not repaired.

## 7. Per-clip verdict table

| # | Hash | Name | Bucket | V2b-mean | V2c | Verdict | Eye-check note |
|---|---|---|---|---:|---:|---|---|
| #001 | 5B3277758E8CEC98 | The Devil Inside 1 | grapples_a | 29.65 | 5.68 | PASS | Ground writhing/rolling throughout; f0 one leg kicked up, f56 flat on back, f112 leg up again. Limbs attached, joints plausible. Worst V2b (29.65) does not show as a visible defect; source hips stay ~0.2m throughout (max 1-frame jump 1.9cm). |
| #002 | 33905A639486ED17 | Attitude Adjustment 3 | grapples_a | 17.68 | 1.55 | PASS | AA3 victim side: standing bent f0, flipped horizontal mid (f200), flat on mat f400. Ends flat, stays flat. |
| #003 | 2856881F5A10A4D6 | Cradle Lift Samoan Drop 2 | grapples_a | 15.51 | 1.91 | PASS | Cradle Lift Samoan Drop 2 victim side: standing f0, upside-down in air f342, flat/crouched on mat f684. Ends low, no sit-up. |
| #004 | 753C3931B490AA24 | Basement Splash | grapples_a | 15.25 | 2.15 | PASS | Basement Splash: seated f0, standing bent f158, standing/walking f316. Coherent; starts seated (splash landing position). |
| #005 | 41221FDBD80C3F47 | Powerbomb 10 | grapples_a | 13.65 | 1.72 | PASS | Powerbomb 10: bent-over lift f0, standing hold f97/f109, bent f157, standing f217. Coherent lift/recover. |
| #006 | 1A571609EC84C2CE | High Angle Spinebuster | grapples_a | 12.39 | 1.66 | PASS | High Angle Spinebuster: near-static standing hold, knee raised, all 3 frames near-identical. Source root moves <=2.4cm total, hips ~1cm: near-static SOURCE hold, not a frozen retarget. |
| #007 | 2DEB73AEA4636E8C | Whoop That | grapples_a | 12.32 | 1.87 | PASS | Whoop That: standing stance shifts, subtle but coherent; source moves normally. |
| #008 | 2EB7098FBF23700B | Exploder Suplex 4 | grapples_a | 12.26 | 1.80 | PASS | Exploder Suplex 4: standing bent f0/f255, horizontal in air f390, flat f450/f510. Ends flat, stays flat. |
| #009 | 5FD620D3F737EC60 | Northern Lights Suplex 5 2 | grapples_a | 12.11 | 2.03 | PASS | Northern Lights Suplex 5 2: standing f0/f206, flat on back f292/f352/f412. Ends flat, no sit-up (final-2s frames all flat). |
| #010 | 481DB433BB85E2F4 | Pop-Up Powerbomb 3 | grapples_a | 11.98 | 1.89 | PASS | Pop-Up Powerbomb 3: standing f0, arm raised f174, bent over f228, wide stance f288, standing f348. Coherent pop-up + recover. |
| #011 | 63BBEBEE74399D35 | Go Home Driver | grapples_a | 11.53 | 1.31 | PASS | Go Home Driver: 46-frame clip, body low/curled on ground throughout, near-identical frames. Source root/hips near-static (max 1f jump 0.2cm): held ground position in source. |
| #012 | 7346BE9BCDB5AABD | Clinch Knee Strikes | grapples_a | 11.49 | 2.38 | PASS | Clinch Knee Strikes: standing knee-strike poses, coherent across 614 frames. |
| #013 | 1A571509EC84C11B | High Angle Spinebuster | grapples_a | 11.48 | 1.78 | PASS | High Angle Spinebuster: standing, leg raised; source root walks 55cm while holding pose. Coherent. |
| #014 | 8478291E22980982 | European Uppercut 6 | grapples_a | 11.44 | 1.69 | PASS | European Uppercut 6: standing uppercut arm motions, coherent. |
| #015 | 1A571409EC84BF68 | High Angle Spinebuster | grapples_a | 11.35 | 1.86 | PASS | High Angle Spinebuster: standing, leg raised; source root walks 86cm while holding pose. Coherent. |
| #016 | 2861105D5F534E81 | One-Handed Spinebuster 1 | grapples_a | 11.32 | 1.25 | PASS | One-Handed Spinebuster 1: standing f0, bent-over reach f141, standing f282. Coherent. |
| #017 | 17CFE6FF10914EE4 | Gourdbuster 1 | grapples_a | 11.26 | 1.55 | PASS | Gourdbuster 1: standing/walking/turning poses, coherent. |
| #018 | 4176364AA59BA444 | Double Underhook Slam | grapples_a | 11.11 | 1.92 | PASS | Double Underhook Slam: standing f0, crouched lift f259, standing f397/f457/f517. Coherent slam setup + recovery. |
| #019 | 47C2DB81A56EEC6A | T-Bone Powerslam | grapples_a | 11.02 | 1.92 | PASS | T-Bone Powerslam: holding pose f0, kneeling delivery f198, standing f275/f335/f395. Coherent. |
| #020 | 2468457582828F98 | Exploder Suplex 4 | grapples_a | 11.00 | 1.67 | PASS | Exploder Suplex 4: standing f0, arched throw f255, horizontal in air f390, kneeling f450, standing f510. Ends standing. |
| #021 | 3AE7722C57650F1C | Pumphandle Powerslam 2 | grapples_a | 10.93 | 1.55 | PASS | Pumphandle Powerslam 2: standing lift poses throughout, ends standing. |
| #022 | 85F767D3F97985A1 | Pumphandle Vertical Suplex Powerbomb | grapples_a | 10.89 | 1.53 | PASS | Pumphandle Vertical Suplex Powerbomb: low/curled f0, kneeling f145, crouched f170, standing f230/f290. Coherent rise. |
| #023 | 5298561CE1CB9511 | Fireman's Carry Flapjack 1 | grapples_a | 10.87 | 1.50 | PASS | Firemans Carry Flapjack 1: standing, arm raised (carry) f275, standing f550. Coherent. |
| #024 | 6C64F102A43F1061 | Fallaway Slam 4 | grapples_a | 10.85 | 1.97 | PASS | Fallaway Slam 4: bent f0, flat on mat f275/f430/f490/f550. Ends flat, stays flat (final-2s all flat). |
| #025 | 016BDCAF989B62E0 | Suplex Cutter | grapples_a | 10.81 | 1.49 | PASS | Suplex Cutter: standing f0, flipped horizontal in air f246, standing f372/f432/f492. Ends standing. |
| #026 | 7E84ECDB063EEA87 | Pumphandle Neckbreaker 1 | grapples_a | 10.81 | 1.30 | PASS | Pumphandle Neckbreaker 1: standing, arm raised f264, standing f527. Coherent. |
| #027 | 5D22A7671D8EA5B7 | Famouser 1 | grapples_a | 10.80 | 2.26 | PASS | Famouser 1: standing f0, seated on mat f183 (legdrop landing), standing f366. Coherent. |
| #028 | 1EB65C6EBBC095C7 | Powerbomb 15 | grapples_a | 10.69 | 1.83 | PASS | Powerbomb 15: standing lift poses throughout, ends standing. |
| #029 | 25CF23FE3C614786 | Suplex 9 | grapples_a | 10.60 | 1.61 | PASS | Suplex 9: standing bent f0, arched f337, flat on mat f553/f613/f673. Ends flat, stays flat. |
| #030 | 580C5AF6713E9170 | Riptide 2 | grapples_a | 10.59 | 1.86 | PASS | Riptide 2: lunging/crouched f0, standing f146/f292. Coherent. |
| #031 | 6CA11D6521AD044A | Fireman's Carry Sidewalk Slam | grapples_a | 10.46 | 0.95 | PASS | Firemans Carry Sidewalk Slam: standing f0, upside-down in air f222, horizontal f323, flat f383/f443. Ends flat, stays flat. |
| #032 | 3A47C73A349153D6 | Spinebuster 14 | grapples_a | 10.43 | 1.67 | PASS | Spinebuster 14: standing f0, bent-over slam f180, standing f359. Coherent. |
| #033 | 7A6603730CBFE1E8 | Samoan Spike 3 | grapples_a | 10.29 | 1.58 | PASS | Samoan Spike 3: standing thrust poses, coherent. |
| #034 | 854897AE09DEE10F | Package Knee Breaker | grapples_a | 10.26 | 2.01 | PASS | Package Knee Breaker: standing f0, seated on mat f285, standing f570. Coherent. |
| #035 | 6BF06B3DA1BB5EBB | Atomic Drop 3 | grapples_a | 10.24 | 1.48 | PASS | Atomic Drop 3: standing poses, coherent. |
| #036 | 7DABEBDCF829FDEE | Russian Bottom | grapples_a | 10.17 | 2.06 | PASS | Russian Bottom: standing f0, flipped horizontal in air f157, standing f314. Coherent. |
| #037 | 024028FE9771C183 | Windmill Gutbuster | grapples_a | 10.16 | 1.51 | PASS | Windmill Gutbuster: standing poses, arm swings, coherent. |
| #038 | 61704AA8F1DEE19F | Parallel Snapmare | grapples_a | 10.14 | 1.53 | PASS | Parallel Snapmare: standing/turning poses, coherent. |
| #039 | 2DD409AEA44FDB8D | Whoop That | grapples_a | 10.12 | 2.03 | PASS | Whoop That: standing, arm raised f100, coherent. |
| #040 | 29EA90C13C6CDFD3 | Better End | grapples_a | 10.06 | 1.91 | PASS | Better End: seated/curled f0, bent over f146, standing f292. Coherent rise. |
| #041 | 770D5479AA1FB4F9 | Double Underhook Powerbomb | grapples_a | 10.05 | 1.85 | PASS | Double Underhook Powerbomb: standing lift poses, arms up f208, ends standing. |
| #042 | 69DC918AAA134E89 | Swinging Side Slam 2 | grapples_a | 10.01 | 1.43 | PASS | Swinging Side Slam 2: standing, arched swing f221, bent f322, standing f382/f442. Coherent. |
| #043 | 0978326FB9F8BFCD | Wilde Thing | grapples_a | 5.57 | 5.79 | PASS | Wilde Thing (V2c 5.79mm, worst V2c in grapples_a): on the mat throughout - legs kicked up f0, hands/knees crawl f83, flat on stomach f166. Coherent ground thrash; V2c outlier not visible as a defect. |
| #044 | 500562190DAD763C | Back Body Drop 2 | grapples_a | 1.99 | 3.64 | PASS | Back Body Drop 2 (V2c 3.64mm): standing f0, flipped head-down f133, flat on back f266. Coherent victim arc; V2c outlier not visible. |
| #045 | AD71B5AEAFB267A7 | Stalling Butterfly Suplex | grapples_b | 15.70 | 1.62 | PASS | Stalling Butterfly Suplex: standing f0, upside-down mid-air f404 (source inversion; source root snap 61.5cm at f169), horizontal fall f687, flat on back f747/f807. Final-2s frames all flat - NO C2 sit-up. Front view confirms. |
| #046 | 9FE07A6F04382DC4 | F-5 2 | grapples_b | 14.13 | 1.56 | PASS | F-5 2: standing bent f0, horizontal in air f284, flat on back f568. Ends flat. Front view confirms. |
| #047 | EC7AED52F9D7D88D | South of Heaven | grapples_b | 13.36 | 3.63 | PASS | South of Heaven (V2b 13.36 + V2c 3.63): on the mat throughout, flat on back f87/f173 with leg up. Coherent ground motion; no sit-up. Front view confirms. |
| #048 | CFBABD152FBEA651 | European Uppercut 6 | grapples_b | 13.22 | 2.27 | PASS | European Uppercut 6: standing uppercut poses, coherent. |
| #049 | EAD41EA50CB84402 | Headlock Eye Poke | grapples_b | 12.91 | 2.09 | PASS | Headlock Eye Poke: standing, bent over f169, kneeling f337. Coherent. |
| #050 | AD64883EDF837FC3 | Wrist Clutch & Elbow | grapples_b | 12.75 | 2.00 | PASS | Wrist Clutch & Elbow: standing/turning poses, coherent. |
| #051 | EE9F5A6570F6055F | Dirty Boxing Combo 1 | grapples_b | 12.59 | 1.74 | PASS | Dirty Boxing Combo 1: standing boxing stances, coherent. |
| #052 | A37F49A9BFB7FD00 | Dirty Boxing Combo 2 | grapples_b | 12.18 | 2.15 | PASS | Dirty Boxing Combo 2: standing boxing stances, coherent. |
| #053 | DE39D2FD5CFE7E7A | Bayley Comeback | grapples_b | 12.13 | 1.86 | PASS | Bayley Comeback: standing, arm swings, coherent. |
| #054 | DC572629DA0380DD | Scoop Slam 5 | grapples_b | 11.67 | 1.66 | PASS | Scoop Slam 5: standing f0, bent-over lift f130, standing f140/f200/f260. Coherent. |
| #055 | D10AA576BCD3EB2A | Arm Wrench Finger Snap 2 | grapples_b | 11.50 | 1.88 | PASS | Arm Wrench Finger Snap 2: standing, bent over f233, standing f465. Coherent. |
| #056 | EB08A352D0444395 | Cradle Shock 2 | grapples_b | 11.40 | 1.39 | PASS | Cradle Shock 2: low/seated f0, bent over f145, standing f290. Coherent rise. |
| #057 | 947248223A20E4A6 | Eye Rake 3 | grapples_b | 11.40 | 1.47 | PASS | Eye Rake 3: standing poses, coherent. |
| #058 | 895F0E42D9DDE834 | Generic Comeback 3 | grapples_b | 11.17 | 1.82 | PASS | Generic Comeback 3: standing, arm swings, coherent. |
| #059 | A408DBA7DEF1D667 | Rear Elbow Strike/Neckbreaker Combo | grapples_b | 11.04 | 1.75 | PASS | Rear Elbow Strike/Neckbreaker Combo: standing (back view), stepping, coherent. |
| #060 | BABD065C815C7917 | Fisherman Suplex 8 | grapples_b | 10.98 | 1.86 | PASS | Fisherman Suplex 8: standing f0, arched lift f266, kneeling f412, standing f472/f532. Ends standing. |
| #061 | F712F4B920761FB1 | Styles Clash 1 | grapples_b | 10.95 | 1.94 | PASS | Styles Clash 1: standing, lunging f257, standing f513. Coherent. |
| #062 | A6D3053716653A3B | Backpack Facebuster | grapples_b | 10.93 | 1.43 | PASS | Backpack Facebuster: standing, bent forward f206, standing f411. Coherent. |
| #063 | CD8EAC6C2B79A717 | Tombstone Slam 1 | grapples_b | 10.89 | 2.03 | PASS | Tombstone Slam 1: standing f0, holding f173, flipped horizontal in air f225, standing f285/f345. Ends standing. |
| #064 | C5D0634D7F1D7E0B | Tombstone Piledriver 1 | grapples_b | 10.86 | 2.11 | PASS | Tombstone Piledriver 1: standing f0, holding f239, kneeling f357, standing f417/f477. Ends standing. |
| #065 | E8D6E4400BB0FE55 | Flammer Driver | grapples_b | 10.80 | 1.61 | PASS | Flammer Driver: standing f0, seated on mat f309, standing f498/f558/f618. Ends standing. |
| #066 | E0F037ABB8627692 | Atomic Drop 4 | grapples_b | 10.76 | 1.54 | PASS | Atomic Drop 4: standing poses, coherent. |
| #067 | EB8323ADEB9FD0D4 | 2K26 Oklahoma Stampede | grapples_b | 10.70 | 0.83 | PASS | 2K26 Oklahoma Stampede: standing, leg raised f163, standing f325. Coherent. |
| #068 | 8F69C829AD3BF4FC | Short-Arm Lariat 2 | grapples_b | 10.70 | 1.69 | PASS | Short-Arm Lariat 2: standing, lariat arm swing, coherent. |
| #069 | AF2CCF2BFBD13F99 | Brainbuster 6 | grapples_b | 10.61 | 1.58 | PASS | Brainbuster 6: standing f0, upside-down in air f274, flat on back f547. Ends flat. |
| #070 | CF9BED898BF1F1FC | Flapjack 4 | grapples_b | 10.60 | 1.46 | PASS | Flapjack 4: standing, arched back f242, standing f484. Coherent. |
| #071 | F21A4012DE79F39C | RKO 2 | grapples_b | 10.53 | 1.80 | PASS | RKO 2: standing f0, kneeling/crouched f122, standing f243. Coherent. |
| #072 | BD2B947A2673BA9A | Butterfly Powerbomb 2 | grapples_b | 10.52 | 1.07 | PASS | Butterfly Powerbomb 2: seated on mat f0, on ground f125/f130, standing f190/f250. Coherent rise. |
| #073 | A6E24411C9FFFA0D | Gutwrench Powerbomb 3 | grapples_b | 10.45 | 1.55 | PASS | Gutwrench Powerbomb 3: standing f0, horizontal in air f203, standing f285/f345/f405. Ends standing. |
| #074 | 93C1061525979805 | Bayley Comeback | grapples_b | 10.45 | 1.76 | PASS | Bayley Comeback: standing, lunging poses, coherent. |
| #075 | EB08A252D04441E2 | Cradle Shock 2 | grapples_b | 10.33 | 1.75 | PASS | Cradle Shock 2: low/seated f0, bent/crouched f138, standing f275. Coherent rise. |
| #076 | EFF3FDF519F85421 | First 48 | grapples_b | 10.27 | 1.98 | PASS | First 48: standing, kneeling f195, standing f390. Coherent. |
| #077 | C17E5FD9E2B8354C | Argentine Knee Strike 1 | grapples_b | 10.26 | 0.90 | PASS | Argentine Knee Strike 1: standing f0, folded over f190, flat on mat f380. Ends flat. |
| #078 | A35BEBE047D100EC | Penta Driver 1 | grapples_b | 10.22 | 1.87 | PASS | Penta Driver 1: seated on mat f0, on ground f185, bent f250, standing f310/f370. Coherent rise. |
| #079 | A2060A81166DDD1D | Hair Pull Mat Slam 1 | grapples_b | 10.20 | 1.75 | PASS | Hair Pull Mat Slam 1: standing, arm raised f129, standing f137/f197/f257. Coherent. |
| #080 | CCC238343C4B0501 | Falcon Arrow 4 | grapples_b | 10.15 | 1.72 | PASS | Falcon Arrow 4: standing poses, coherent. |
| #081 | C425A3FC4B30A52E | Perfect Knee Lift | grapples_b | 10.12 | 2.13 | PASS | Perfect Knee Lift: standing, knee-lift poses, coherent. |
| #082 | C9391CCD36B1F0D7 | Pumphandle Drop 1 | grapples_b | 10.12 | 2.09 | PASS | Pumphandle Drop 1: standing, bent over f182, standing f363. Coherent. |
| #083 | DAF9A17830F63F36 | Snapmare Driver | grapples_b | 10.10 | 1.94 | FLAG | Snapmare Driver: f113 (impact frame) - left hand clips ~13cm below the mat and reads as a DETACHED FRAGMENT lying on the mat left of the head. FK probe confirms the hand is connected (forearm occluded under the torso; wrist at (-0.10,-0.97,0.11), hand extends to (-0.20,-1.23,0.02)) and the pose matches the source (V2c 1.94mm), but in the render it looks like a stray piece. Impact-frame only; f0/f105/f165/f225 are clean. |
| #084 | EC417908D82CC9FD | Whipped into Barricade | grapples_b | 10.09 | 1.21 | PASS | Whipped into Barricade: standing/running poses, coherent. |
| #085 | E0C9740E4ACFAD7B | REV - Choking Headbutt | grapples_b | 10.08 | 1.94 | PASS | REV - Choking Headbutt: standing, bent over f95, standing f190. Coherent. |
| #086 | F624A31A19D64792 | Pop-Up KO  | grapples_b | 10.07 | 1.92 | PASS | Pop-Up KO: standing, arms out f244, standing f488. Coherent. |
| #087 | 924BAFA693FB9EDC | Crucifix Powerbomb 2 | grapples_b | 10.07 | 1.83 | PASS | Crucifix Powerbomb 2: standing f0, arms raised f300, kneeling f480, bent f540, standing f600. Coherent. |
| #088 | 9C84411CD9C459C8 | Backpack Facebuster | grapples_b | 10.07 | 0.68 | PASS | Backpack Facebuster: standing f0, upside-down in air f206, flat on stomach f411. Ends flat. |
| #089 | A8B7BA7A92EB3E78 | KOD 2 | grapples_b | 10.04 | 1.04 | PASS | KOD 2: seated on ground f0, bent over f146, standing f292. Coherent rise. |
| #090 | CE4611AE7378F03B | Stunner 2 | grapples_b | 6.13 | 12.87 | PASS | Stunner 2 (V2c 12.87mm, worst V2c outlier): bent over f0, flat on back f106, flat with leg up f211. Ends flat. Front view confirms. The 92.5cm source root snap at f6 is SOURCE truth (retargeted hips smooth); the V2c outlier does not show as a visible defect. |
| #091 | C350D5B7A9F1E4D4 | Hyperdrive 2 | grapples_b | 3.64 | 3.12 | PASS | Hyperdrive 2 (V2c 3.12mm, marginal): standing f0, horizontal in air f190, flat on back f379. Coherent. |
| #092 | DCA13C867A620981 | Giant Rope Climb | other | 14.85 | 2.14 | PASS | Giant Rope Climb: standing f0, bent over f66, standing f132. Coherent; front view confirms. |
| #093 | 36DD26CE14A8C641 | Release Back Suplex 2 | other | 12.59 | 1.32 | PASS | Release Back Suplex 2: standing, bent f218, standing f316/f376/f436. Coherent. |
| #094 | 8ED6D87C5FF855BA | Single Underhook Suplex | other | 12.59 | 1.59 | PASS | Single Underhook Suplex: standing, arched f265, standing f409/f469/f529. Coherent. |
| #095 | 11C58555A5DEC25E | Victory Roll Jumping Foot Stomp 2  | other | 12.20 | 1.95 | PASS | Victory Roll Jumping Foot Stomp 2: on ground f0, standing f153/f305. Coherent. |
| #096 | B0F858E66244E819 | Body Slam & Splash - Reversal | other | 12.12 | 1.23 | PASS | Body Slam & Splash - Reversal: standing/walking poses throughout, coherent. |
| #097 | 71EFD44308715D97 | Fireman's Carry Roundhouse Kick | other | 11.53 | 2.10 | PASS | Firemans Carry Roundhouse Kick: standing, kick pose f180, standing f360. Coherent. |
| #098 | 35E881D565558290 | Cross-Legged Patella Brainbuster | other | 11.45 | 1.71 | PASS | Cross-Legged Patella Brainbuster: standing, arms raised f218, standing f435. Coherent. |
| #099 | 41701E2A3D71C096 | Running Knee Lift 2 | other | 11.25 | 1.87 | PASS | Running Knee Lift 2: running/knee f0, standing f79/f157. Coherent. |
| #100 | 1BDF8BEA0C3197EF | Thump 1 | other | 11.12 | 1.58 | PASS | Thump 1: standing (near-static), coherent. |
| #101 | C6CE9326033B7632 | Project Ciampa | other | 10.97 | 1.21 | PASS | Project Ciampa: standing, arms raised f246, standing f491. Coherent. |
| #102 | 1E0CF8447280593F | Guillotine Leg Drop 1 | other | 10.79 | 1.96 | PASS | Guillotine Leg Drop 1: seated on mat f0, bent over f124, standing f247. Coherent rise. |
| #103 | 52AA79704C32BBC9 | Roundhouse Leg Sweep | other | 10.76 | 1.50 | PASS | Roundhouse Leg Sweep: standing, leg sweep f193, standing f386. Coherent. |
| #104 | B0F857E66244E666 | Body Slam & Splash - Reversal | other | 10.74 | 1.15 | PASS | Body Slam & Splash - Reversal: standing/walking poses, coherent. |
| #105 | AAC00FECAEE765FA | Razor's Edge 2 | other | 10.59 | 1.97 | PASS | Razors Edge 2: standing, arms raised f264, standing f527. Coherent. |
| #106 | FAF7C7CE2F4184F1 | Spike DDT 1 | other | 10.56 | 2.47 | PASS | Spike DDT 1: standing, bent over f94, bent f187. Coherent. |
| #107 | 1A26CBB3B39ED4FE | Gory Slam | other | 10.56 | 1.98 | PASS | Gory Slam: horizontal in air f0, kneeling f124/f128, standing f188/f248. Ends standing. |
| #108 | DF234E0EBA2D234C | Running Knee Strike 6 | other | 10.51 | 1.75 | PASS | Running Knee Strike 6: 15-frame clip, running knee poses, coherent. |
| #109 | FBE580E116C06D18 | Michinoku Driver 6 | other | 10.43 | 1.69 | PASS | Michinoku Driver 6: inverted in air f0, kneeling f120, standing f180/f240. Ends standing. |
| #110 | 5F016DFE699461FF | Step Kick 1 | other | 10.43 | 1.97 | PASS | Step Kick 1: standing, bent/kick f187, standing f374. Coherent. |
| #111 | 2FFBF4AB0F97C3EC | Nose Grip & Face Wash | other | 10.37 | 2.04 | PASS | Nose Grip & Face Wash: kneeling f0/f297, standing f594. Coherent. |
| #112 | 4633CFC53C62C82E | Spike DDT 1 | other | 10.36 | 1.79 | PASS | Spike DDT 1: standing, bent f94, standing f187. Coherent. |
| #113 | 566A526971704C77 | Neutralizer 2 | other | 10.33 | 1.46 | PASS | Neutralizer 2: standing, bent over f269, standing f537. Coherent. |
| #114 | D041DB39FEEB3563 | Head Slam | other | 10.23 | 1.86 | PASS | Head Slam: standing, arm raised f142, bent/standing f164/f224/f284. Coherent. |
| #115 | 25CA5C878D406E14 | Boogeyslam | other | 10.22 | 2.10 | PASS | Boogeyslam: kneeling on ground f0, bent f94/f107, standing f154/f214. Coherent rise. |
| #116 | 463753C53C65DE51 | Spike DDT 1 | other | 10.22 | 1.99 | PASS | Spike DDT 1: standing, arms raised f45/f89. Coherent. |
| #117 | C1F29F9E75ED03FA | Neck Chop 2 | other | 10.20 | 1.70 | PASS | Neck Chop 2: standing, arm swing f160, standing f319. Coherent. |
| #118 | 86E3560874AE356E | Arm Wrench Heel Kick | other | 10.17 | 1.62 | PASS | Arm Wrench Heel Kick: standing, bent over f164, standing f328. Coherent. |
| #119 | DCA13B867A6207CE | Giant Rope Climb | other | 10.16 | 1.68 | PASS | Giant Rope Climb: standing f0, bent f67, standing f133. Coherent. |
| #120 | 7D91A53C2C86228A | Face Rake/Leg Drop Combo | other | 10.06 | 1.86 | PASS | Face Rake/Leg Drop Combo: standing f0, on ground f165, standing f330. Coherent. |
| #121 | C4EA22313BB6C851 | Spinebuster 20 | other | 8.51 | 3.68 | PASS | Spinebuster 20 (V2c 3.68mm): on the mat throughout, flat on back with leg up f0/f114/f228. Front view confirms. V2c outlier not visible as a defect. |
| #122 | 375533695889FC70 | Stunner 3 | other | 6.14 | 13.22 | PASS | Stunner 3 (V2c 13.22mm, worst V2c): bent over f0, flat on back f106, flat with leg up f211. Ends flat. Front view confirms. The 92.5cm source root snap at f6 is SOURCE truth; retargeted hips smooth. |
| #123 | B4F2E8B3D529FD3F | Running Superkick 2 - Reversal | strikes | 14.41 | 1.66 | PASS | Running Superkick 2 - Reversal: standing f0, crouched f161, standing f321. Front view confirms. |
| #124 | 598C3239BF1847F8 | Running Knee Lift 1 2 | strikes | 12.40 | 1.92 | PASS | Running Knee Lift 1 2: knee raised f0, bent f60, standing f119. Coherent. |
| #125 | D6D8EB9CD5923F61 | Slap 6 | strikes | 12.10 | 2.04 | PASS | Slap 6: standing, bent over f115, standing f230. Coherent. |
| #126 | CBAA03B35F8F6D5E | Forearm/Basement Haymaker | strikes | 11.96 | 1.66 | PASS | Forearm/Basement Haymaker: standing (back view), arm swings, coherent. |
| #127 | 7D8FBB86B0EE7832 | Jumping Knee Smash  | strikes | 11.78 | 1.57 | PASS | Jumping Knee Smash: standing (back view, near-static), coherent. |
| #128 | E0A70F220171DA8A | Wind-Up Punch | strikes | 11.56 | 1.96 | PASS | Wind-Up Punch: standing, punch f149, standing f298. Coherent. |
| #129 | 0C1AA81DECEF9EE6 | Juggernaut Lariats  | strikes | 11.43 | 1.91 | PASS | Juggernaut Lariats: standing, lariat swing f426, standing f851. Coherent. |
| #130 | 0FA6988AF20FDD88 | Body Blow & Uppercut | strikes | 11.39 | 1.40 | PASS | Body Blow & Uppercut: standing, bent f110, standing f220. Coherent. |
| #131 | EF9119909C0E55E3 | Drop Down Uppercut | strikes | 11.09 | 2.13 | PASS | Drop Down Uppercut: standing, bent down f180, standing f360. Coherent. |
| #132 | 3AFE4C4611A4B9F1 | Headbutt 4 | strikes | 11.07 | 1.00 | PASS | Headbutt 4: standing, headbutt f192, standing f384. Coherent. |
| #133 | 7150CFFB9B1F6BB6 | 2K26 Burning Lariat | strikes | 10.91 | 1.42 | PASS | 2K26 Burning Lariat (strikes variant, NOT the V2c outlier D0CE13F34475FA5D): standing, crouched f160, standing f319. Coherent. |
| #134 | 839D6D9E89441968 | Overhand Chop 1 | strikes | 10.85 | 1.70 | PASS | Overhand Chop 1: standing (back view), coherent. |
| #135 | DD69B6196089500B | Afterglow Combo | strikes | 10.78 | 2.20 | PASS | Afterglow Combo: standing, arm raised f210, standing f420. Coherent. |
| #136 | F166E404A3D8FABB | W.M.D | strikes | 10.74 | 1.54 | PASS | W.M.D: standing (back view), coherent. |
| #137 | C36A57D7D360F0B7 | Half Hatch Knee Strikes | strikes | 10.72 | 2.00 | PASS | Half Hatch Knee Strikes: standing, bent f166, standing f331. Coherent. |
| #138 | 3E3D7BDC6621D625 | Knee Trembler - Reversal | strikes | 10.66 | 1.66 | PASS | Knee Trembler - Reversal: standing, knee raised f43/f85. Coherent. |
| #139 | ACF4D96095949A81 | Hogan Leg Drop 1 | strikes | 10.45 | 2.12 | PASS | Hogan Leg Drop 1: bent over f0, standing/running f40/f80. Coherent. |
| #140 | 78B2336A6AB6F494 | Arm Wrench Leg Lariat | strikes | 10.38 | 1.84 | PASS | Arm Wrench Leg Lariat: standing f0, upside-down in air f133, standing f265. Coherent. |
| #141 | 49B3DC9FB21DC4D1 | Snapmare & Penalty Kick 3 | strikes | 10.30 | 1.40 | PASS | Snapmare & Penalty Kick 3: standing, kick f118, standing f235. Coherent. |
| #142 | ACF4DC6095949F9A | Hogan Leg Drop 1 | strikes | 10.27 | 1.69 | PASS | Hogan Leg Drop 1: standing, arm raised f65, bent over f130. Coherent. |
| #143 | 3E3D7ADC6621D472 | Knee Trembler - Reversal | strikes | 10.09 | 1.79 | PASS | Knee Trembler - Reversal: standing, knee poses f43/f86. Coherent. |
| #144 | E15A1978C815A2E4 | Single Axe Handle 1 | strikes | 10.02 | 1.10 | PASS | Single Axe Handle 1: standing poses, coherent. |
| #145 | D0CE13F34475FA5D | 2K26 Burning Lariat | strikes | 5.85 | 8.37 | PASS | 2K26 Burning Lariat (V2c 8.37mm): upside-down in air f0, flat on back f75, flat with leg up f149. Victim-side lariat sell; front view confirms. V2c outlier not visible as a defect. |
| #146 | B266E6892C49E9D1 | Chokeslam 11 2 | submissions | 11.31 | 2.06 | PASS | Chokeslam 11 2: standing, bent f264, standing f408/f468/f528. Coherent. (Different clip from 672450921F23499C despite same name.) |
| #147 | FCD2D155081C8F27 | Facelock Knee Smash | submissions | 10.91 | 1.54 | PASS | Facelock Knee Smash: standing, arm swing f138, standing f276. Coherent. |
| #148 | 0A6C58D42CD18FE5 | Front Facelock X-Factor  | submissions | 10.82 | 1.71 | PASS | Front Facelock X-Factor: standing f0, on ground f257, standing f513. Coherent. |
| #149 | 672453921F234EB5 | Chokeslam 11 2 | submissions | 10.78 | 0.02 | PASS | Chokeslam 11 2: 131-frame clip, body curled on the mat throughout, near-identical frames. SOURCE IS COMPLETELY STATIC (J_Root all zeros, J_Hips constant, max 1f jump 0.0cm) - frozen source pose, not a frozen retarget. Retargeted hipsY 0.08 constant matches. |
| #150 | EB989D985C8CD93F | Spinning Drop Toe Hold | submissions | 10.38 | 1.65 | PASS | Spinning Drop Toe Hold: standing f0, on ground f277, standing f553. Coherent. |
| #151 | 1A4CA38022391069 | European Armbreaker | submissions | 10.13 | 2.00 | PASS | European Armbreaker: standing f0, bent over f260, standing f520. Coherent. |
| #152 | 672450921F23499C | Chokeslam 11 2 | submissions | 9.53 | 5.48 | PASS | Chokeslam 11 2 (V2c 5.48mm): flat on the mat throughout, all 5 frames flat on back with slight leg shifts. Front view confirms. Final-2s frames all flat, no sit-up. V2c outlier not visible as a defect. |

## 8. Worst frames called out

- **#083 DAF9A17830F63F36 Snapmare Driver, f113** — the only FLAG: left hand clips ~13 cm
  through the mat and reads as a detached fragment. See section 3.
- **#001 5B3277758E8CEC98 The Devil Inside 1, f0/f56/f112** — worst V2b-mean (29.65 deg),
  checked at full frame size: ground writhing, one leg kicked up, flat on back, leg up
  again. Coherent; the number does not show as a defect.
- **#122 375533695889FC70 Stunner 3, f106/f211** and **#090 CE4611AE7378F03B Stunner 2,
  f106/f211** — worst V2c outliers (13.22 / 12.87 mm): both drop flat on the back early and
  stay flat; the 92.5 cm source snap at f6 is source truth.
- **#145 D0CE13F34475FA5D 2K26 Burning Lariat, f0** — upside-down in the air at the start,
  flat by f75. Victim-side lariat sell; V2c 8.37 mm does not show as a defect.
- **#045 AD71B5AEAFB267A7 Stalling Butterfly Suplex, f404** — upside-down mid-air (the frame
  that exposed the bind-pose renderer bug); f747/f807 flat on the back, no sit-up.
- **#149 672453921F234EB5 Chokeslam 11 2, all frames** — the source is a completely frozen
  pose (max 1-frame jump 0.0 cm); the retarget faithfully reproduces a frozen source clip.

## 9. Outputs

- `stages/stage4/triage_list.json` — the 152 clips (hash, name, bucket, V2b-mean, V2c,
  flip status, source of the listing).
- `stages/stage4/frames/<hash>/` — 578 rendered frames, 152 clip dirs.
- `stages/stage4/sheets/sheet_01.png` … `sheet_38.png` — contact sheets used for the eye-check.
- `stages/stage4/verdicts.json` — machine-readable verdicts (hash → verdict + note).
- `stages/stage4/render_state.json` — chunk status + final frame counts.
- `stages/stage4/render_verify_stage4.py` — the fixed renderer (REVERSE_MAP guard).
- `stages/stage4/jobs_chunk{1..4}.json`, `stages/stage4/render_manifest.json` — job plan.

