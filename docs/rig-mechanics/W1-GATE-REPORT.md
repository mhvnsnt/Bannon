# Universal Rig — Wave 1 Gate Report

**Wave:** W1 (2K26 exact-175, LIGHT retargets — identity core + ancestor
redistribution for extras; core-incomplete files take the W3 path).
**Branch:** `muse/web-upgrade`. **Lane:** h2i, 2026-11-22/23.
**Gate tools:** `tools/rigging/auto-rig/` pipeline (validate V1–V9, flip check,
pose test, windowed clip playback, gate suite A0/A1/A2/A5/A6/A8/A9/A10/A11/V4b).
**Clip:** Reach-Chop `17926A6CD2694320`, frames 10–80, windowed (3 windows).
**Reference:** fixed-Cody `cody_default.glb` (male) / `female_ref.glb`
(female variant — 0 of 69 files measured female; every file was measured
at intake).

Nothing in this report is called "perfected" — that word is Mars's call only.
Gate verdicts below are what the tools measured.

## 1. Result

**50/69 pipeline-pass (gate 10/10 each), 19 failed, 0 unaccounted.**
All 50 passed files are PURE IDENTITY retargets: joint map 175 identity /
0 ancestor / 0 position / 0 strip / 0 truncated on every file — every W1
source carried exactly the core175 joint set, no extras.

Passed GLBs in this PR: 50 files, 292.5 MB total (largest 11.0 MB).
`src/data/model_sources.json`: 50 entries refreshed to
`175-joint 2K26 universal (named retarget, fixed-Cody donor)` (base head
`09eb8c99`, blob `3ccf9210`; 0 missing, 0 already-universal).

## 2. Vector weight — the load-bearing strip

**14 of the 50 passed files needed the post-retarget vector strip.**
`retarget_named.py`'s vector-strip is DEAD CODE (lane i3b's finding:
`vector` IS in `core175.json`, so the jmap builder's identity branch fires
before the strip branch — the strip NEVER runs). The sources carry the
weight through, and A10 is the only catch (A7 cannot see it).

W1 flow (patched into `process_one_w1.sh` step 8b this lane): on an
A10-ONLY gate failure, run the hair-aware strip
(`audit-referees/tools/strip_vector_hair.py` — dtype-aware in-place
rewrite; hair verts → nearest head-region joint; non-hair vector-only
verts → nearest foot joint), then FULL re-verify (validate + pose +
clip + gate) on the stripped output. All 14 stripped files re-verified
PASS 10/10. Strip records are in each file's results JSON
(`vector_strip` block); pre-strip backups in `out/pre-strip/`.
NEVER the base strip tool (writes JOINTS_0 as uint8 = corruption on
uint16 GLBs; foot fallback is wrong for hair). The tool fix itself
belongs to the tool owner — this lane did NOT modify `retarget_named.py`
for the strip (fixing the ordering alone would also need a zero-row
fill rule).

Pattern: vector weight lives in WRESTLER files (CM Punk ×8 of 9, Cody
default, Big E, Orton rated_rko, Wade Barrett) and 2 named referees
(Adrian Butler, Jason Ayers). (Bron Breakker's old source needed the
strip; the current source does not — see §4.) Announcers (Cole, Graves, Rome),
Gorgon, Penta, Shane, Rusev, Cena, El Grande, and 15 of 17 named
referees carry none.

## 3. The 19 failures — all A2-ONLY, two different classes

### 3.1 Referee base bodies — REAL UV defect (18 files)

All 18 `referee_XX/base.glb` files fail A2-ONLY with IDENTICAL numbers
(thigh 13% n=252, chest 20% n=2231, shin 11% n=450, face 94–100%) —
same base body + UV layout. Render-proven REAL: the bind render of
`referee_00_2019__base` shows the LEFT leg + forearms textured with a
BROWN GRID instead of the black/white stripes (right leg + torso
stripes correct), a grey untextured chest patch, and rainbow noise at
the collar. The UVs are byte-identical to the source (V4b PASS), so
the retarget did NOT cause this — the defect is in the SOURCE /
CONVERTER (referee body UVs sample the wrong atlas regions). The gate
correctly catches it. These 18 files stay FAILED; the UV fix belongs
to a converter follow-up, out of W1 scope. Their GLBs are NOT in this
PR and their labels are NOT refreshed.

The 17 NAMED referees (`referee_<name>/default_attire.glb`) ALL PASSED
(10/10) — they do not share the base bodies' UV defect.

### 3.2 Ring bell staff — A2 FALSE POSITIVE (1 file)

`ring_bell_staff_2017/base.glb` fails A2-ONLY with DIFFERENT numbers
(thigh 0% n=54, chest 84% n=1806 — marginally below the 85% threshold,
shin 0% n=120, face 95%) — a different body. Render-proven FALSE
POSITIVE: bind + posed renders show a PERFECT solid-black outfit in
both poses (correct textures, clean deformation, no tears). A2's
orientation readings are meaningless on a solid-color garment — there
is no visible texture direction to orient (the leg UV islands are
likely rotated 90° in the atlas, invisible on black). This lane did
NOT waive the gate check unilaterally — the file stays FAILED in this
run. **Coordinator decision owed:** rule on an A2 waiver for
solid-color garments, or a probe fix that skips uniform-texture
regions. If waived, this file's retargeted GLB is ready (validate
PASS, pose PASS, clip PASS, 9/10 gate).

## 4. Stale-SHA retries + stale-source re-runs

3 files failed fetch verification mid-run because sweep-4 merges
changed their sources on the branch after the batchcut SHAs were
recorded (cm_punk_wm42, el_grande_americano_default, john_cena_snme).
`refresh_branchcut_shas.py` re-fetched the live blob SHA + size for
every un-passed queue path (6 changed — including 3 caught BEFORE
they failed: randy_orton_rated_rko, randy_orton_wm42, rusev_wm42;
46 unchanged; 0 missing) and rewrote `branchcut_shas.json` atomically
at head `09eb8c99`. All 3 retries PASSED on relaunch.

Separately, the W1 push's base check caught 3 ALREADY-PASSED files
whose sources changed on the branch AFTER the batch fetched them
(austin_theory_vision, big_e_nxt, bron_breakker_backlash — all ~6–7 KB
smaller; sweep-4 merge, likely #421/#441). Pushing retargets of the
old sources would have REGRESSED the live files, so the 3 files were
re-run on the current sources (old outputs backed up to
`out/stale-09eb8c99/`, stale clip/strip logs deleted so the re-verify
is fresh). All 3 re-passed 10/10. Notable: the new austin + bron
sources carry NO vector weight (the sweep merge evidently fixed their
skin), so they no longer need the strip; big_e still does.


## 5. Per-file verdicts

| Path | Verdict | Vector strip | Notes |
|---|---|---|---|
| `assets/models/2k26/austin_theory/austin_theory_vision.glb` | PASS 10/10 | no | |
| `assets/models/2k26/big_e/big_e_nxt.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/booker_t_announcer/announcer_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/bron_breakker/bron_breakker_backlash.glb` | PASS 10/10 | no | re-run on current source (see §4) |
| `assets/models/2k26/cm_punk/aj_lee_husband.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/cm_punk/bad_blood_2024.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/cm_punk/cm_punk_wm42.glb` | PASS 10/10 | no | |
| `assets/models/2k26/cm_punk/default_attire.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/cm_punk/mutiny_faction.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/cm_punk/raw_2026.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/cm_punk/raw_netflix_2025.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/cm_punk/wargames_2025.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/cm_punk/wm41_2025.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/cody_rhodes/default_attire.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/cody_rhodes/suit.glb` | PASS 10/10 | no | |
| `assets/models/2k26/corey_graves/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/el_grande_americano/el_grande_americano_default.glb` | PASS 10/10 | no | |
| `assets/models/2k26/gorgon/gorgon_viscera_1999.glb` | PASS 10/10 | no | |
| `assets/models/2k26/john_cena/john_cena_snme.glb` | PASS 10/10 | no | |
| `assets/models/2k26/michael_cole/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/mike_rome/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/penta/penta_26.glb` | PASS 10/10 | no | |
| `assets/models/2k26/penta/penta_default.glb` | PASS 10/10 | no | |
| `assets/models/2k26/randy_orton/randy_orton_rated_rko.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/randy_orton/randy_orton_wm42.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_00_2019/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2231, min 85%); shin 11% (n=450, min 80%); face 100% (n=895, min 60%) |
| `assets/models/2k26/referee_10_2019/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2231, min 85%); shin 11% (n=450, min 80%); face 100% (n=900, min 60%) |
| `assets/models/2k26/referee_10_ecw_oldschool_2/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2231, min 85%); shin 11% (n=450, min 80%); face 94% (n=877, min 60%) |
| `assets/models/2k26/referee_20_2019/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2231, min 85%); shin 11% (n=450, min 80%); face 100% (n=895, min 60%) |
| `assets/models/2k26/referee_2_10/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2231, min 85%); shin 11% (n=450, min 80%); face 100% (n=895, min 60%) |
| `assets/models/2k26/referee_2_20/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2228, min 85%); shin 11% (n=450, min 80%); face 99% (n=868, min 60%) |
| `assets/models/2k26/referee_2_30/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2228, min 85%); shin 11% (n=450, min 80%); face 94% (n=877, min 60%) |
| `assets/models/2k26/referee_2_40/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2228, min 85%); shin 11% (n=450, min 80%); face 94% (n=877, min 60%) |
| `assets/models/2k26/referee_2_50/base.glb` | FAIL A2-only | n/a | thigh 0% (n=252, min 55%); chest 18% (n=2375, min 85%); shin 4% (n=450, min 80%); face 100% (n=895, min 60%) |
| `assets/models/2k26/referee_2_80_scratchlogo2/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2231, min 85%); shin 11% (n=450, min 80%); face 94% (n=877, min 60%) |
| `assets/models/2k26/referee_2_90_blocklogo2/base.glb` | FAIL A2-only | n/a | thigh 15% (n=252, min 55%); chest 21% (n=2231, min 85%); shin 14% (n=450, min 80%); face 99% (n=868, min 60%) |
| `assets/models/2k26/referee_30_2019/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2231, min 85%); shin 11% (n=450, min 80%); face 100% (n=895, min 60%) |
| `assets/models/2k26/referee_40_2019/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2228, min 85%); shin 11% (n=450, min 80%); face 99% (n=868, min 60%) |
| `assets/models/2k26/referee_50_2019/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2228, min 85%); shin 11% (n=450, min 80%); face 94% (n=877, min 60%) |
| `assets/models/2k26/referee_60_2019/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2207, min 85%); shin 11% (n=450, min 80%); face 94% (n=877, min 60%) |
| `assets/models/2k26/referee_70_2019/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2228, min 85%); shin 11% (n=450, min 80%); face 94% (n=877, min 60%) |
| `assets/models/2k26/referee_80_2019/base.glb` | FAIL A2-only | n/a | thigh 13% (n=252, min 55%); chest 20% (n=2228, min 85%); shin 11% (n=450, min 80%); face 100% (n=836, min 60%) |
| `assets/models/2k26/referee_90_2019/base.glb` | FAIL A2-only | n/a | thigh 0% (n=252, min 55%); chest 18% (n=2375, min 85%); shin 4% (n=450, min 80%); face 100% (n=836, min 60%) |
| `assets/models/2k26/referee_adrian_butler/default_attire.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/referee_chad_patton/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_chip_danning/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_dallas_irvin/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_dan_engler/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_danilo_anfibio/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_derek_sanders/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_eddie_orengo/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_felix_fernandez/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_gary_wilson/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_jason_ayers/default_attire.glb` | PASS 10/10 | yes | |
| `assets/models/2k26/referee_jeremy_marcus/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_joey_gonzales/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_john_cone/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_rod_zapata/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_ryan_tran/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/referee_shawn_bennett/default_attire.glb` | PASS 10/10 | no | |
| `assets/models/2k26/ring_bell_staff_2017/base.glb` | FAIL A2-only | n/a | thigh 0% (n=54, min 55%); chest 84% (n=1806, min 85%); shin 0% (n=120, min 80%); face 95% (n=830, min 60%) |
| `assets/models/2k26/rusev/rusev_wm42.glb` | PASS 10/10 | no | |
| `assets/models/2k26/shane/shane_invasion.glb` | PASS 10/10 | no | |
| `assets/models/2k26/shane/shane_kotr_2001.glb` | PASS 10/10 | no | |
| `assets/models/2k26/shane/shane_summerslam_2000.glb` | PASS 10/10 | no | |
| `assets/models/2k26/shane/shane_wm_x7.glb` | PASS 10/10 | no | |
| `assets/models/2k26/shane/shane_wm_xv.glb` | PASS 10/10 | no | |
| `assets/models/2k26/shane_mcmahon/shane_mcmahon_king_of_the_ring_99.glb` | PASS 10/10 | no | |
| `assets/models/2k26/wade_barrett_announcer/announcer_attire.glb` | PASS 10/10 | yes | |
