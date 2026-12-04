# Reconvert-waves lane — AUDIT (2026-11-22)

Branch `muse/web-upgrade` head at audit: `4e346de3` (#330 merge).
76 GLBs audited with bone-twist lane's A9 (skeleton upright: J_Head ~1.776 m,
J_Foot ~0.099 m) + A10 (no `vector` weight) gates, run on the CURRENT tree
blobs (downloaded via blob API, size-verified).

## Summary

| wave | PR | total | PASS (leave alone) | A9-fail → re-convert | A10-only → strip |
|------|----|-------|--------------------|----------------------|------------------|
| 3a   | #222 | 14 | 7 (Sting ×7, Toxin re-rig) | 7 | 0 |
| 3b   | #259 | 18 | 4 (osprey ×4) | 14 | 0 |
| 3c   | #221 | 6 | 1 (AJ Styles) | 4 | 1 (Flair-Clash) |
| 3f   | #265 | 28 | 13 (edge defaults + camo ×2) | 4 | 11 (edge coats) |
| 3g   | #246 | 3 | 0 | 3 | 0 |
| 3h   | #302 | 7 | 7 (Locomotive re-rigs) | 0 | 0 |
| **total** | | **76** | **32** | **32** | **12** |

## Findings (audit-first paid off — the presumption was wrong in both directions)

- **Sting ×7 PASS** — already re-rigged onto the 175-joint 2K26 rig by the
  Toxin lane ("Toxin (Sting) — second perfected character" commit); SHAs
  differ from the #222 wave SHAs. NOT re-converted.
- **Locomotive ×7 PASS** — #302's re-rigs, all upright, 0 vector weight.
  Left alone per task instructions.
- **Osprey ×4 PASS** — 773-joint merged rigs, upright already (different
  pipeline, .pac-based). Left alone.
- **Edge 2k19 PASS on A9** — the whole 2k19 .pac pipeline is upright; only
  the 11 `*_coat` variants fail A10 (vector weight on coat meshes).
  Strip-repair only, no re-conversion.
- **AJ Styles PASS** — re-converted by the "2K skinning fix (2/3)" commit
  (ZYX Euler). **Flair-Clash is A9-pass but A10-fail** — that commit predates
  the vector-strip. Strip-repair only.
- **All 32 A9 failures are the classic pre-#264 inversion** (J_Head 0.398 m,
  J_Foot 2.073 m). 13 of them ALSO fail A10 (vector weight) — the fixed
  converter strips it at conversion.

## Re-convert list (32)

- 3a (7): cactus_jack_default, cactus_jack_nowayout, chris_jericho_wm28,
  kevin_nash_default, scott_steiner_default, the_rock_a0_2002,
  titus_oneil_default
- 3b (14): abyss_default, animal_default, chyna_default, khali_default,
  matt_hardy_default, muta_default, penta_2k25, penta_default,
  priest_default, shane_invasion, shane_kotr_2001, shane_summerslam_2000,
  shane_wm_x7, shane_wm_xv
- 3c (4): karl_anderson_default, ric_flair_bash_at_the_beach_97,
  ric_flair_great_american_bash_97, the_miz_default
- 3f (4): bret_hart_1997, bret_hart_wrestlemania_12_96, goldberg_default,
  shane_mcmahon_king_of_the_ring_99
- 3g (3): ric_flair_starrcade_87, titus_oneil_2019, titus_oneil_suit

## Strip-repair list (12, A10-only)

- 3c: ric_flair_clash_of_the_champions_xxxi
- 3f: edge_00_coat + edge_9pack_{black,blue,fuschia,green,lightblue,purple,
  red,silver,white,yellow}_coat

## Idle-lane overlap check

Idle-rig lane owns john_ford/marquis_kushida/iron_tusk + hunt-72 set
(D1/KoC2/C+U5 rigged outputs). None of its source basenames overlap any of
the 76 wave GLBs — no skips needed on that account.

## Sources

- 3b/3f/3g: extracted sources in place in joemashups-convert-wave3{b,f,g}/
- 3a/3c: extracted dirs deleted by disk-clear; original mod archives survive
  in joemashups-pull/sources/pwm-free/ (CACTUS_JACK, CHRIS_JERICHO_12,
  KEVIN_NASH_2003, SCOTT_STEINER_2003, THE_ROCK_2002, TITUS_ONEIL_2K23_PORT,
  AJ_Styles_2025, Karl_Anderson_G1, Ric_Flair_97, The_Miz_09); job lists
  recovered from docs/lane-records/wave3{a,c}/ in the repo.
- 3g titus suit: bone-twist lane already re-converted the raw GLB
  (bone-twist/krayz/titus_oneil_suit_raw.glb) — texture + gate only.

Raw results: audit_results.tsv (76 rows). Tree snapshots: tree_2k26.tsv,
tree_2k19.tsv (head 4e346de3).

## Re-conversion results (2026-11-22, same day)

All 32 re-converted from original sources with the fixed converter
(bone-twist lane's tools: ZYX Euler `mcd2glb.py` + vector-strip +
BLENDINDICES R16/R32 fallback `mcd.py`), re-textured with the repo
`tools/mcd2glb/texture_glbs.py`, re-gated with the full A0–A10 suite.

**Main gate (`verify_gate.py`): 32/32 PASS** — 3a 7/7, 3b 14/14, 3c 4/4,
3f 4/4, 3g 3/3 (logs in lane workdir `logs/`). All 12 strip repairs pass
A9+A10 (stripped_results.tsv).

### Source fixes needed during re-conversion

- **Khali (3b):** source .mdl names every mesh ObjectN; converter merged by
  name and dropped head/eyelash. Renamed base 0–8 + attire 0–2 via
  `rename_mdl_meshes.py` (mapping proven by vert-count fingerprinting vs
  the tree GLB). Result matches the original: 12 meshes, 30,936 verts.
- **Chyna (3b):** attire model idx 10 `mesh` (15,892v) → M_Tights2.
- **Abyss (3b):** attire model idx 4 M_Mask (96v) → M_Mask2.
- **Goldberg (3f):** `goldberg_default.glb` = attire_104 (attire_110 was
  converted but never landed — not re-converted).
- **Titus (3g):** batch-script paths were stale; fixed to
  `titus19/371_Titus_Oneil_2019` + `titus_suit/371_Titus_Oneil_Suit`.

### Latent defects the re-conversion fixed (beyond the bone twist)

- **bret_hart_wrestlemania_12_96: tree GLB was 0/20 meshes skinned** — a
  statue (the .mdl skin-palette sentinel class). Re-conversion skins 20/20.
  File grows 4,299,512 → 5,391,220 bytes (exactly the missing skin
  accessors); wave3f-index.json updated (TEX convention).
- **cactus_jack_default: tree GLB was 9/16 meshes skinned** — M_Hair,
  M_Combinations, M_L_Wrist, M_R_A_Acce, M_Shoes, M_Tights, M_Tops were
  frozen at bind. Re-conversion skins 16/16 (+800 KB raw).

### jboy gate: 3 "failures" are gate artifacts, not model defects

`verify_gate_jboy.py` failed chyna + muta (3b) and goldberg (3f) on A2/A3.
All three PASS the authoritative main gate (chyna: tights diff 0.0, head
1.4; muta: body 2.0, head 1.4; goldberg: body 1.7, head 1.1). The jboy
gate lacks the wave3b refinements (M_Tights body alias, multi-candidate
head match) — proven by running it against the ORIGINAL landed GLBs, which
fail identically (muta head diff 24.2 in both).

### 8-influence strip tool

The repo `strip_vector_weights.py` FAILS on the edge coats ("2299 bad sums
after strip"): they carry EIGHT influences (JOINTS_0 + JOINTS_1) and uint16
JOINTS accessors (780 joints; the old tool's uint8 write-back would
corrupt them). New `tools/mcd2glb/strip_vector_weights_8inf.py` strips
`vector` from both joint sets, redistributes proportionally across all
other influences, validates TOTAL (W0+W1) sums == 1.0, preserves dtypes.
All 11 coats stripped (57 verts each, 0 vector-only) and pass A9+A10.

### Idle renders (real 2K26 frame, Entrance 8407 f=1355)

14-sample batch, front + 3/4: 14/14 rendered, 14/14 fronts eye-checked.
12 clean (straight spine, no tilt, boots intact). Two PRE-EXISTING defects
found, both verified identical in the tree versions — NOT introduced by
this lane, NOT fixed by it (out of scope: skin/pose-compat work for the
perfection/idle-rig lanes):

- **Edge coats explode under the 2K26 idle clip** (coat mesh tears into
  shards). Tree `edge_00_coat.glb` renders identically exploded; at BIND
  the stripped coat is perfect (long coat, correct drape). The 2k19
  780-joint rig's coat skin is incompatible with 2K26 clip rotations —
  needs a re-rig (Locomotive #302 treatment), not a strip.
- **titus_oneil_suit: left toes poke through the shoe under pose.** Source
  skin defect: M_Shoes is 88% weighted to H_Foot/H_Toe helpers while
  M_Body toes are J_Toe/J_Foot — the idle clip drives J_ joints only, so
  the foot slides out of the low-cut shoe. Unique to this GLB among the 32
  (scan of all M_Shoes). Fine at bind (shoe encloses foot by 4.5 cm).

### Index updates

Wave index JSONs updated for the new byte counts, per each file's own
convention (verified against the old values): 3a/3b/3c = RAW sizes,
3f/3g = TEXTURED sizes. 3a: 6 changed (cactus_nowayout byte-identical —
same structure/joints, only float values differ); 3b: 14; 3c: 4; 3f: 4;
3g: 3. `_totals.bytes` recomputed. Stripped GLBs are byte-identical in
size (in-place rewrite) — no index change. No 2k19 index exists; the
master `index.json` / `joemashups-index.json` contain none of these GLBs.
No HTML/model_sources/roster-meta changes (paths, heights, labels
unchanged).

## Files landed

44 GLBs (32 re-converted + 12 stripped) + 5 wave index JSONs +
`docs/2k-skinning/RECONVERT_WAVES_AUDIT.md` (this file) +
`tools/mcd2glb/strip_vector_weights_8inf.py`.
