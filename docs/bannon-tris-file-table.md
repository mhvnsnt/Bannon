# Bannon — 617k tris, Step 1: per-GLB / per-group tri-count table

- Repo: `mhvnsnt/Bannon` (private)
- Date: 2026-11-22
- Method: GitHub read tools only (`get_file_contents`, `search_code`, `list_commits`). No local clone, no `phone_play` run, no code changes.
- Headline (stated-only, see §1): Wave 5 live re-check, 2026-11-22, phone 412×915 — census **617,185 tris / 77 skinned meshes**, up from **68,576 tris / 2 skinned** before the 2K ring kit loaded. Phone budget stated in the same docs: **~150,000 tris total** — so 617,185 is **4.1× budget; 467,185 tris (75.7%) must go** to hit it.
- Source for the headline: `docs/HANDOFF_CURRENT_WORK.md`, Wave 5 section. No Wave 5 census JSON file exists in the repo (searched `617185` — 0 hits outside that doc), so the 617,185 total and its split have no per-group breakdown file to check against.

## How to read the labels

- **Measured (file)** — tris/meshes counted in a repo manifest for that GLB file, e.g. `assets/models/2k26/index.json`. This is the file's total, not necessarily what is placed or rendered.
- **Measured (placed)** — file tris × placement count, where the placement count is read from the loading code (`tools/ring/BANNON_RING_2K.html`, `docs/2K26-RING.md`). Still a file-total × count, before GI-removal / frustum culling.
- **Measured (census)** — `renderer.info.render.triangles` (or equivalent) recorded in a census/harness JSON for a real run. This is rendered tris in that frame, after culling.
- **Stated-only** — a number that appears only as prose in a handoff doc, with no manifest, census file, or per-file breakdown behind it in the repo.
- **Do not add file totals across groups and expect the census total.** File totals, placed totals, and rendered census totals are different measurements. §6 shows they do not reconcile.

## 1. Wave 5 stated split vs. the measured evidence

| Wave 5 claim (`docs/HANDOFF_CURRENT_WORK.md`, Wave 5 + open-work item 5) | Number | Status |
|---|---|---|
| Total census, phone, 2026-11-22 | 617,185 tris / 77 skinned | Stated-only — no census JSON in repo |
| Total before ring kit loaded | 68,576 tris / 2 skinned | Stated-only — same source |
| 2K26 ring kit | 323,000 tris (420 meshes, per open-work item 5) | Stated-only — see R1 |
| 2K Raw arena | 233,000 tris + 23 skinned pieces | Stated-only — see R2 |
| Crowd | 198,000 tris | Stated-only — see R3 |
| Phone budget | ~150,000 tris; skinned = wrestlers + ref; <60 shader programs | Stated-only (open-work item 5) |

Arithmetic check on the stated split alone: 323,000 + 233,000 + 198,000 = **754,000**, which already exceeds the stated total of 617,185 by **136,815** — before any fighters, ref, UI, or anything else is added. The three stated sources cannot be a partition of the 617,185 total. See R4.

## 2. Ring kit — placed, from the 2K26 index (measured, file × placement)

The brick is `tools/ring/BANNON_RING_2K.html`. It loads from `assets/reference/wwe2k26/glb/arena/` (17 GLBs, ~30 MB, textured, converted 2026-11-20 — see the warning below), NOT from `assets/models/2k26/arena/`. The tris below are from `assets/models/2k26/index.json` (re-converted, untextured, 2026-11-21, gate 119/119 PASS), applied to the brick's placement counts. **That cross-set application is unproven in the repo** — see R1.

Placement counts are from the brick itself: `buildPosts`, `buildBarricade`, `buildAprons`, `buildTurnbuckles`, `buildRopes` in `tools/ring/BANNON_RING_2K.html`, confirmed by `docs/2K26-RING.md`.

### 2a. Default placement (LED apron, LED posts, modern barricade) — measured (placed)

| File (index path `assets/models/2k26/arena/…`) | File tris | Meshes/file | × placed | Placed tris | Placed meshes |
|---|---|---|---|---|---|
| `barricade_modern_led__bakedfile01.glb` | 48,448 | 24 | ×1 | 48,448 | 24 |
| `rope__bakedfile01.glb` | 4,064 | 2 | ×12 (4 sides × 3 heights) | 48,768 | 24 |
| `turnbuckle__bakedfile01.glb` | 842 | 1 | ×12 (4 corners × 3 heights) | 10,104 | 12 |
| `turnbuckle_cover__bakedfile01.glb` | 346 | 1 | ×12 | 4,152 | 12 |
| `led_corner_post__bakedfile01.glb` | 3,852 | 4 | ×1 (all 4 posts in one GLB) | 3,852 | 4 |
| `led_apron__bakedfile01.glb` | 432 | 4 | ×4 (4 sides) | 1,728 | 16 |
| `floor__bakedfile01.glb` | 1,197 | 15 | ×1 | 1,197 | 15 |
| `floor_mattress__bakedfile01.glb` | 1,003 | 22 | ×1 | 1,003 | 22 |
| `ring_mat__bakedfile01.glb` | 464 | 2 | ×1 | 464 | 2 |
| `titantron__bakedfile01.glb` | 364 | 4 | ×1 | 364 | 4 |
| **Default placed total** | — | — | — | **120,080** | **135** |

Top 3 placed items: rope 48,768 (40.6%) + barricade 48,448 (40.3%) + turnbuckles 10,104 (8.4%) = **107,320 tris, 89.4% of the placed ring**.

Variant check (fabric apron + classic posts, not the default): apron01 3,648 ×4 = 14,592 (instead of 1,728) and corner_post 2,728 ×4 = 10,912 (instead of 3,852) → **140,004 tris / 127 meshes**. Still ~120–140k, not ~323k.

Not placed by this brick (shipped, crowd layout owns them): `arena_chair__bakedfile01.glb` 352 tris / 4 meshes, `stadium_chair__bakedfile01.glb` 152 / 3. Variants loaded but not placed by default: `barricade_full_a` 38, `barricade_full_b` 40, `apron01_sd2024` — tris not listed separately in the index arena list for the SD2024 apron (only `apron01` bf01/bf03 at 3,648 each); do not assume it equals 3,648.

### 2b. All 39 arena pieces in the index — measured (file-total, NOT placed)

`assets/models/2k26/index.json`, `arena` list: **39 GLBs, 303,202 tris, 313 meshes, 1,132,914 verts**. The index `_totals` for all 119 GLBs (57 characters + 39 arena) is **4,706,222 tris / 4,088,349 verts / 261.2 MB** — that is a library total, never a scene total.

Largest arena pieces in the index (none of these are placed by the ring brick; they are candidates only if some other loader places them — no such loader was verified in Step 1):

| File | Tris | Meshes |
|---|---|---|
| `modern_ceiling_lighting__bakedfile01.glb` | 74,928 | 13 |
| `barricade_modern_led__bakedfile01.glb` | 48,448 | 24 |
| `fleetcenter_new__bakedfile01.glb` | 43,092 | 71 |
| `fence__bakedfile01.glb` | 37,102 | 7 |
| `fleetcenter_new__bakedfile03.glb` | 36,837 | 71 |
| `curtain__bakedfile01.glb` | 10,872 | 5 |
| `header__bakedfile01.glb` | 8,784 | 21 |
| `wall_l__bakedfile01.glb` / `wall_r__bakedfile01.glb` | 4,776 each | 4 each |
| `rope__bakedfile01.glb` | 4,064 | 2 |

## 3. Raw arena (2K19) — measured (file)

Preset `RAW_2K` in `docs/arenas/ARENA_2K.md`: `arstadium00029` + `arfloor00062`. Source: `assets/reference/wwe2k19/glb/arenas/README.md` (8 merged GLBs, converted 2026-11-19, A1 lane).

| File | What | Tris | Meshes | Verts |
|---|---|---|---|---|
| `arstadium00029.glb` | Raw shell (arenaInfo01) | 162,604 | 216 | 191,917 |
| `arfloor00062.glb` | Arena 106 floor | 78,380 | 75 | 86,123 |
| **RAW_2K preset total** | — | **240,984** | **291** | **278,040** |

For reference, other 2K19 arena GLBs in the same README (not in the Raw preset): `arstadium00022` SmackDown shell 162,603 / 215; `arstadium00011` WrestleMania bowl 24,557 / 148; `arentrance00105` WM31 stage 83,244 / 77; `arentrance00018` NXT stage 60,852 / 74; `arceilinglight00007` WM31 lighting truss 116,237 / 57; `arledapron05` LED apron (one side) 384 / 4.

## 4. Fighters / ref — measured (file, per attire)

Source: `assets/models/2k26/index.json`, `characters`: 57 characters, 80 attires, **4,403,020 tris summed across all attires** (that sum double-counts every character with multiple attires — it is not a scene total). One attire per character (default/first) sums to 2,713,916 — also not a scene total.

**Who was actually in the Wave 5 match is not stated in the repo.** The wave-3 note names a "Toxin vs Locomotive" match; Toxin / Locomotive are Bannon originals, not among the 57 2K26 stock characters in the index, so their tris cannot be taken from this table. Do not substitute a 2K26 wrestler's tris for them.

2K26 stock wrestlers, default attire (measured, file):

| Character / attire | Tris | Meshes |
|---|---|---|
| `iyo_sky` / default_attire | 103,798 | 19 |
| `alexa_bliss_2019` / default_attire | 90,967 | 19 |
| `cm_punk` / default_attire | 77,044 | 18 |
| `jey_uso_2019` / default_attire | 79,478 | 19 |
| `cody_rhodes` / default_attire | 68,901 | 13 |
| `rhea_ripley_2019` / default_attire | 51,477 | 11 |
| `bianca_belair_2019` / default_attire | 39,818 | 7 |
| `liv_morgan_2019` / default_attire | 30,084 | 5 |
| `nia_jax_2019` / default_attire | 31,220 | 4 |
| `roman_reigns` / wm41_2025 (no default_attire in index) | 74,799 | 17 |

Range for stock wrestlers: **30,084–103,798 tris each**. Two stock wrestlers + a generic ref would be roughly 75,000–225,000 tris — a wide range, and not the Wave 5 match unless the fighters were stock characters, which is unstated.

Referees, measured (file):

| Ref type | Tris range | Meshes |
|---|---|---|
| Generic `referee_*` / base (e.g. `referee_2_20` 14,736; `referee_2_50` 17,325) | 14,736–17,325 | 9–10 |
| Named referees / default_attire (e.g. `referee_aja_smith` 25,954; `referee_jason_ayers` 73,040; `referee_charles_robinson` 71,540) | 25,954–73,040 | 4–14 |
| `ring_bell_staff_2017` / base | 9,788 | 8 |

Announcers for scale (not in the ring): `booker_t_announcer` 81,028, `wade_barrett_announcer` 78,337, `michael_cole` 70,990, `corey_graves` 72,143.

## 5. Crowd — measured (harness + census)

### 5a. Standalone harness, `docs/crowd/CROWD_SOURCE.md` (measured, 2026-11-20, `harness/capture_standalone.cjs`, real 2K19 bowl GLBs, Three r128)

Procedural seated humanoid fans, instanced, on the real 2K19 bowl profiles. Always 32 draw calls (8 part kinds × 4 sectors); fan count changes tris, not draw calls. Default is medium.

| Quality | Fans | Crowd tris (own) | Scene tris (bowl + ring + crowd) |
|---|---|---|---|
| Low | 1,500 | 340,000 | 473,728 |
| Medium (default) | 3,000 | 680,000 | 813,096 |
| Medium, entrance camera | 3,000 | 680,000 | 832,158 |
| High (RAW) | 9,000 | 1,989,000 | 2,122,392 |
| High (WM) | 9,000 | 1,992,000 | 2,014,380 |
| Old box crowd (before) | 227 | — | 11,848 |

Per-fan cost is consistent: ~227 tris/fan at low and medium (~221 at high). At that rate the stated Wave 5 crowd of 198,000 would be ~870 fans at low cost or ~580 at medium cost — but **no fan count is stated for Wave 5**, so that is arithmetic only, not a finding.

### 5b. Hosted census, `docs/playtest/2026-11-21/hosted_vm_census.json` (measured, census)

Run `hosted_vm_census`, hosted build, 412×915: **945,734 tris total, 777 meshes, 224 skinned**, draws median 98 / p90 118 / max 141.

| Census group | Meshes | Skinned | Tris |
|---|---|---|---|
| `Group > BANNON_CROWD_2K` | 32 | 0 | 679,662 |
| `Group > Scene` | 371 | 223 | 207,622 |
| `Group > Group` | 287 | 1 | 36,620 |
| `Group > Sketchfab_Scene` | 55 | 0 | 17,936 |
| `Group` | 27 | 0 | 3,854 |
| `Mesh` | 2 | 0 | 40 |
| `Points` | 3 | 0 | 0 |
| **Total** | **777** | **224** | **945,734** |

Crowd is **679,662 / 945,734 = 71.9%** of that census, matching the medium-quality 680,000 in §5a. The 10 heaviest meshes are all crowd, 33,768–60,417 tris each (top two: 60,417 and 60,354). This census predates the ring-kit load (ring-kit 404s were still the problem then), so it is a *before* picture, not the Wave 5 picture.

## 6. Reconciliation flags — do not close these by guessing

- **R1 — Ring kit 323k vs. ~120k placed: UNRECONCILED.** Stated ring kit is 323,000 tris / 420 meshes (open-work item 5). Placed from the index, default: **120,080 tris / 135 meshes**; fabric+classic variant: 140,004 / 127. Gap: **202,920 tris / 285 meshes**. Two candidate sums that get closer, neither proven: all 39 index arena pieces = 303,202 tris / 313 meshes (gap to 323k: 19,798 tris / 107 meshes); placed ring (135) + Raw arena (291) = 426 meshes, close to 420 meshes but a different grouping. **And the brick does not even load the index files** — it loads `assets/reference/wwe2k26/glb/arena/` (17 textured GLBs, converted 2026-11-20, ~30 MB), while the index covers the re-converted untextured set in `assets/models/2k26/` (2026-11-21). No per-GLB tris manifest for the reference set was found in Step 1, and the brick removes GI-proxy meshes at load (`M_apron_GI_Bake`, `GI_Mat`, `GI_Proxy`, `_caa_scroll`, `_rope_low`), which would *reduce* rendered tris below file totals by an unknown amount. The 323k figure cannot be tied to any file list yet.
- **R2 — Raw arena 233k vs. 240,984 file total: CLOSE BUT NOT EQUAL.** RAW_2K preset file total is 240,984 tris / 291 meshes. Stated is 233,000 — **7,984 tris (3.3%) less**. No source in the repo explains the 7,984. Possibilities (unverified): rendered-after-culling count, a removed part, or a different floor — do not pick one without a census.
- **R3 — Crowd 198k vs. 340k low / 680k medium: UNRECONCILED.** Stated Wave 5 crowd is 198,000. Measured crowd is 340,000 (low, 1,500 fans), 680,000 (medium, 3,000 fans, default), 1,989,000 (high). 198,000 is below even low, at 58% of low and 29% of medium. The Nov 21 hosted census crowd was 679,662 (medium). No Wave 5 fan count, quality setting, or crowd census group is recorded, so 198k cannot be verified or explained from repo evidence.
- **R4 — Stated split sums to more than the stated total.** 323k + 233k + 198k = 754,000 vs. total 617,185 — **+136,815 over**, before fighters/ref. The three numbers are not a partition; at least one is a file total, a different frame, or double-counted with another.
- **R5 — Wave 5 total is *lower* than the Nov 21 census, despite the ring kit loading.** Nov 21 hosted census: 945,734 tris / 224 skinned. Wave 5: 617,185 / 77 skinned — **−328,549 tris (−34.7%), −147 skinned meshes**. The ring kit alone should have added ~120k placed (or 323k stated). Something else must have dropped by ~450–650k between the two runs (crowd quality/count, fighters, camera/frustum culling, a different scene) — but no Wave 5 census JSON exists to say what. Step 2 must be a fresh `phone_play` census with a per-group breakdown; Step 1 cannot resolve this.
- **R6 — Skinned-mesh counts do not line up either.** Wave 5: 77 skinned. Nov 21 census: 224 skinned. Open-work item 5 says the Raw arena has "23 skinned pieces". The ring brick clones skinned meshes (12 ropes × 2 meshes, 12 turnbuckles/covers, 4 aprons, posts) — a placed skinned count was not computed from the index in Step 1 because the reference-set mesh/skin split is not in the index. Do not quote a skinned breakdown until a census gives it.
- **R7 — Fighters in the Wave 5 match are unknown.** No fighter names, GLBs, or counts are recorded for the Wave 5 run. The 2K26 index gives stock wrestlers at 30k–104k each, but Toxin/Locomotive (named in wave 3) are not in that index. Fighter tris for Wave 5 are therefore **unknown**, not ~150k.
- **R8 — Budget vs. measured fighter cost.** The stated budget is ~150k tris *total*, with skinned = wrestlers + ref. Two 2K26 stock wrestlers alone are 60k–208k, plus a generic ref 15k–17k (or named ref up to 73k). If the match used stock characters, the budget would already be at or over its limit on fighters alone — but that is conditional on R7, and Bannon originals may be lighter. Do not treat the budget as achievable by ring/arena/crowd cuts alone until the fighters are measured.

## 7. Next concrete decimation targets — based only on measured numbers

These are targets to *measure and cut*, in order, with the measured number that justifies each. No target here assumes a reconciled total.

**Ring kit (placed, 120,080 tris):**
1. `rope` — 48,768 placed (12 × 4,064). Single biggest placed item, tied with the barricade. Target: simplify the rope span mesh (it is a 25-bone skinned span; check how much of its 4,064 tris is the tube vs. ends) and/or use a lower-LOD rope for the far-side spans. Prove with a per-mesh census before/after.
2. `barricade_modern_led` — 48,448 placed (24 meshes, one full ring). Target: decimate the LED barricade; it is 40.3% of the placed ring on its own. Check whether all 24 meshes are visible in the match camera before cutting blindly.
3. `turnbuckle` + `turnbuckle_cover` — 14,256 placed (12 × 842 + 12 × 346). Target: simplify after rope/barricade; small per-piece, large by ×12.
4. Do **not** start with `ring_mat` (464), `titantron` (364), `led_apron` (1,728 placed) or `floor` (1,197) — together they are under 4% of the placed ring.

**Raw arena (file total 240,984 tris):**
5. `arstadium00029.glb` — 162,604 tris (67.5% of the Raw preset), 216 meshes. Target: decimate the stadium shell first; it is the single largest file in the whole table. Verify which of its 216 meshes are visible from the match camera — the bowl exterior / upper deck may be reducible far more aggressively than the interior.
6. `arfloor00062.glb` — 78,380 tris (32.5%), 75 meshes. Target second, after the shell.
7. First resolve R2 (233k vs. 240,984) with a census — do not decimate to a 233k target that may already be a rendered count.

**Crowd (measured 340k low / 680k medium; hosted census 679,662):**
8. Crowd is the largest measured group in the Nov 21 census (71.9%). Target: drop the default from medium (3,000 fans, ~680k) to low (1,500 fans, ~340k) as the immediate, measured saving of **~340k tris** — the single biggest saving available on measured numbers — then impostors / billboards for far fans. But first resolve R3: Wave 5 already claims 198k, so confirm the current quality/fan count with a fresh census before cutting a crowd that may already be reduced.
9. Heaviest crowd meshes first if staying at medium: the top two instanced meshes are ~60,400 tris each in the Nov 21 census; identify which fan part/sector they are from the census `heaviest` list (names are blank in that file — a fresh census must name them).

**Fighters / ref (measured file, identity unknown for Wave 5):**
10. Identify the Wave 5 fighters and ref from the run (names + GLBs) and measure their placed tris before any fighter decimation. On measured 2K26 stock numbers, the heaviest single attires are `iyo_sky` 103,798, `alexa_bliss_2019` 90,967, `jey_uso_2019` 79,478 and `cm_punk` 77,044 — if any of those are in the match, they are the fighter-side targets. A named ref (up to 73,040) costs ~4–5× a generic ref (14,736–17,325); swapping to a generic ref is a measured saving of ~50k if the match does not need a named ref.

**What Step 2 must do (not done in Step 1):**
- Run `phone_play` on the live URL and save its census JSON (per-group tris, per-mesh heaviest with names, skinned counts, fan count / crowd quality, fighter + ref GLBs) — this is the only way to close R1, R2, R3, R5, R6, R7.
- Produce a per-GLB tris manifest for the *reference* set actually loaded by the brick (`assets/reference/wwe2k26/glb/arena/`), so placed-ring numbers stop being borrowed from the re-converted index set.
- Re-run the table against that census; do not decimate the ring/arena/crowd to the stated 323k/233k/198k split until the split itself is verified.
