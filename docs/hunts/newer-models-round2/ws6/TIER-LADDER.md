# Bannon Quality-Tier Ladder — Model Sources, Ranked

**Date:** 2026-11-22. **Workstream:** round-2 newer-models hunt, ws6 (Tripo3D inventory + tier ladder).
**Inventory:** `tripo-inventory.csv` (226 Tripo files, 48 characters, all measured).
**Rule (Mars, 2026-11-22 ~09:39):** any custom model Mars put in from Tripo3D **ALWAYS takes the #1
front/default attire slot, ahead of everything else REGARDLESS of tri counts**; everything else
follows in quality order. This ladder encodes that rule. Tri counts below are **measured** unless
labeled otherwise — measured and estimated numbers are never mixed silently.

## The ladder

| Tier | Source | Typical tris | n measured | How measured |
|---|---|---|---|---|
| **1 — ALWAYS #1** | **Tripo3D (Mars's custom models)** | **6,058 – 1,994,271** (see sub-bands; 1,152 tail part excluded) | **225 files** | GLB accessor counts (local files + JSON-chunk Range fetch) |
| 2 | WWE 2K26 / 2K25 / 2K24 / 2K23 / 2K22 / 2K19 | **mean 72,562** (52,865–126,974) | 58 converted GLBs | GLB accessor counts, converted `.mcd`→GLB files on disk |
| 3 | King of Colosseum II (KoC2) | **mean 3,375** (2,732–3,614) | 155 GLBs | Round-1 measurement (`tris_koc2.json`) |
| 4 | Virtual Pro Wrestling 2 (VPW2) | **mean 835** (786–864) | 98 OBJs | Round-1 measurement (`tris_vpw2.json`) |
| 5 — LAST | 3JS procedural (Three.js tube body) | **~21,000** (computed, see note) | code, not a file | Computed from `BBODY` layout code in `BANNON_v150.src.html` |

**Within Tier 2**, order is by recency (2K26 → 2K25 → 2K24 → 2K23 → 2K22 → 2K19), per Mars's
"most recent first" rule — **not** by tri count: measured 2K tris are flat across generations
(means 60,924–82,423), so generation does not predict tri count. Newer wins on textures, rigs,
and likeness, not on polygons.

**Tier 5 sits last BY RULE, not by tri count.** The procedural body's computed ~21k tris exceed
KoC2's 3,375 and VPW2's 835 — but tri count is not model quality. The procedural figure is 21k
tris of smooth tubes with painted-on attire and no real face, hair, or gear detail; KoC2's 3.4k
tris carry real game geometry, textures, and likeness. Mars's standing order is procedural dead
last, shown only when deliberately chosen. The ladder follows his order, and the tri-count
anomaly is stated here rather than hidden.

## Tier 1 detail — Tripo3D sub-bands (all measured)

Tripo tri counts span **three orders of magnitude**. The #1 rule is not about tri counts: a
6,358-tri Maime Tattered still outranks a 126,974-tri 2K26 Chyna. The sub-bands order Tripo
models *among themselves* only.

| Tripo sub-band | Tris | Files | What it is |
|---|---|---|---|
| Full-density WH / raw Tripo | **1,871,735 – 1,994,271** (mean 1,942,509) | 48 `assets/characters/` + 6 raw originals | Western-heart imports + Cody/Onyx/Stick-Up raw originals. The 48 WH files: mean 1,942,509, median 1,955,583 |
| Decimated AshLane / Drive Tripo | **18,000 – 182,557** (mean ~93,500) | 20 `assets/characters/` | AshLanev2/Drive Tripo builds (Cain a3–a5, Edwin, Jager, Pablo, Titan, Wreck, Master Sensei, Tarzanian), Pantera a2 (48,000), Cyborg Stick-Up a1/a2 (18,000 — same 18k pipeline signature as the canon set) |
| Mid-density Tripo exports | **47,548 – 49,190** | 6 distinct meshes (9 files incl. rigready splits) | Bannon / Maime / Onyx raw + trimesh-cleaned Tripo exports (Tripo's own lower-density export setting) |
| Game-ready decimated canon | **17,962 – 18,108** (target 18,000) | 111 `assets/models/` | The canon set (Bannon, Maime, Onyx, Cain, Cipher, …): Tripo originals decimated to 18k + 58-joint Mixamo skin for in-game use |
| Tattered / partial splits | **6,058 – 21,390** | 9 `models/Models tripo3d/` | Maime Tattered variants (6,058–8,451) + Bannon Muscular splits (10,442 / 21,390) |
| Pantera tail (part, not a model) | 1,152 | 1 | Tail mesh piece; not a standalone model |

**Counts:** 226 Tripo files total (225 measured + 1 empty 0-byte file), 48 characters,
152 distinct primary attires, ~150 distinct meshes (Star a1/a2/a3 share one mesh; Cyborg a1/a2
share one mesh; the 11 `_wh` files are duplicates of wired attires — see below).

## What "Tripo #1" means in practice

- For any character with a Tripo model, the Tripo model is the **default/front attire**, ahead of
  any 2K / KoC2 / VPW2 / procedural model for that character — even when the Tripo model has
  fewer tris than the 2K model (e.g. Bannon's 17,984-tri `BANNON_rigged.glb` stays front over any
  2K model; Maime Tattered at 6,358 tris stays front over a 2K model).
- **Within Tripo**, order by sub-band (full-density → decimated → game-ready) unless a wiring
  lane has a performance reason to prefer the game-ready 18k build as the default — the 1.9M-tri
  files are heavy on phones, which is why the 18k decimated versions exist. That default choice
  is the wiring lane's call (and Mars's), not this inventory's; the wired `CHAR_MODEL_DEFAULTS`
  already encode per-character defaults.
- **Do NOT wire the 11 `_wh` files** (`*_rigged_wh.glb`, `*_unrigged_wh.glb`, `*_rigged_cdn_wh.glb`
  for Cain Elias attire01 + Vain Abel attires01–04). All 11 are proven duplicates of already-wired
  attires: identical tri counts, identical Tripo UUIDs, identical texture hashes (tripo-audit
  lane + this lane's direct measurements). They are listed in the inventory flagged DUPLICATE so
  future lanes can recognize them.
- The `_repaired` / `_rig28` / `_skinned` / `_rigready` files in `assets/models/` are
  same-mesh variants of the primary file (geometry-identical or re-skinned), not new models.
  The inventory flags each file's variant status.

## Tier 2 detail — 2K by generation (all measured, no estimates)

| Generation | n | Mean tris | Median | Range | Source of files |
|---|---|---|---|---|---|
| 2K26 | 42 | 72,729 | 71,992 | 52,865–126,974 | Converted stock + JOEMASHUPS mods (hunt-72 batch-zh, wave3b) |
| 2K25 | 2 | 70,350 | 70,349 | 61,642–79,057 | Penta 2K25, Kushida 2K25 (converted) |
| 2K24 | 2 | 63,672 | 63,672 | 61,375–65,970 | Statlander, Keith Lee (converted) |
| 2K23 | 1 | 60,924 | 60,924 | 60,924 | Komander (converted) |
| 2K22 | 6 | 68,816 | 69,242 | 57,947–81,469 | Lio Rush, Danielson (converted) + Rhea/Brock/Priest/Goldberg (Sketchfab rips in-repo) |
| 2K19 | 5 | 82,423 | 79,478 | 73,495–93,750 | 2019 models, full variants (converted) |
| **All 2K** | **58** | **72,562** | **72,620** | **52,865–126,974** | |

Notes: 2K19's mean is the highest only because its sample is small and uses full variants;
the non-baked 2K19 exports are partial (fewer primitives) and were excluded. One 2K25 file
(Nanao, 2,494 tris, 3 primitives) is a partial export and was excluded. No 2K tri count in
this ladder is estimated — every number above comes from a converted GLB on disk or a
JSON-chunk fetch from the repo. (The task brief expected 2K numbers to be estimates; the
converted files were already on disk, so they are measured instead — strictly better.)

## Tier 5 detail — 3JS procedural (computed from code, not measured from a file)

The procedural figure is the `BBODY` continuous body in `BANNON_v150.src.html` (default
`SMOOTH_BODY`, v155 settings `BBODY_N=28` radial, `BBODY_SUB=7` longitudinal). Exact body
count from the `layout()` code — 7 swept tubes (torso 5 rings, pelvis 4, neck+head 7,
arms 9+9, legs 8+8), 2 triangles per radial quad plus 2 cap fans per tube:

- Body: **17,248 tris / 8,638 verts — exact**, computed from the code.
- Overlays (estimated from their primitive constructors): hair sphere (28×24 ≈ 1,288 tris),
  mask spheres (~600), face features (~1,200), finger/thumb cylinders (32 × 24 = 768), dreads/tie
  (~300) ≈ **~4,150 tris**.
- **Full procedural figure ≈ 21,400 tris — computed estimate** (body exact, overlays estimated).
  At the old defaults (N=20, SUB=4) the body alone was 7,160 tris.

## Method note (so the numbers can be re-checked)

- GLB tri counts = sum over mesh primitives of (index accessor count ÷ 3), or (POSITION count ÷ 3)
  for non-indexed primitives, read from the GLB JSON chunk only. Verts = sum of POSITION counts.
  Script: `measure_glb.py` (local files) / `fetch_measure.py` (repo files via authenticated
  HTTP Range requests fetching only the JSON chunk — no full GLB was downloaded for this
  inventory; the workspace is at its disk quota).
- Correction to the earlier tripo-audit lane's table: its "Indices (triangles)" column reported
  the *index* count (e.g. 5,794,869 for Cain attire01), not the triangle count. Triangles =
  indices ÷ 3 (Cain attire01 = **1,931,623 tris**). All numbers in this ladder are true
  triangle counts.
- KoC2/VPW2 means are round-1 measurements (`~/workspace/koc2-newer-models/tris_koc2.json`,
  `tris_vpw2.json`), re-verified in this lane: KoC2 mean 3,374.6 (n=155), VPW2 mean 834.8 (n=98).

## Files

- `tripo-inventory.csv` — one row per Tripo file (character, file location, verts, polys, tris,
  rig, variant, Tripo UUID + studio URL, source note).
- `REPORT.md` — what was found, where it was looked for, gaps, and exclusions.
- `measure_glb.py`, `fetch_measure.py`, `build_inventory.py`, `measure_2k_sample.py` —
  measurement + build scripts. `tripo_stats.json`, `2k_measured.json` — raw numbers.
