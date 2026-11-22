# Hunt-72 Batch C — the 10 missing roster originals

**Branch:** `muse/hunt72-originals` vs `muse/web-upgrade` · **Date:** 2026-11-21
**Base:** `90203e41` (Merge PR #303, movement v1.0.11) · **Lane workdir:**
`~/workspace/bannon-hunt-72/batch-c/` (book research in `REPORT.md` there).

All 10 missing ROSTER ORIGINAL characters now have real models, wired into
`model_sources.json` (96 → 106 characters), `roster.json`, both HTMLs
(10 new defaults, 11 new library rows, 1 new alt row), and the
`BANNON_MODEL_SOURCES` brick. Every model passed its gate (A0–A7) and has
front + posed Cycles renders, look-checked (in `docs/hunt72-batch-c/renders/`).

## Mars's rulings applied (2026-11-21 ~20:09–20:10)

**Indie stand-in rule:** for the 72 still procedural — if based on a real
non-wrestler, find the closest indie wrestler with a 2K26/25/24 mod and make
it them; if based on a real wrestler, attach that wrestler's stuff. Nobody
stays procedural. Donor-blend builds (PR #268) remain the fallback where no
fitting mod exists.

| Character | Model attached | Source mod |
|---|---|---|
| MARQUIS | Kushida (2K25 port from 2K22) | Rhaziel, PWM |
| KARMA | QUEEN_TYNESHIA street attire — **no new build**, wire the existing model in a different attire | `TYNESHIA_street_repaired.glb` (in-repo) |
| SOLARIS_JUSTICE | Komander 2K23 | JackCrimsonCAWs, PWM |
| RED_CLOUD | Tatanka 2K19 (ch22502 default, ch22504 alt) | Joe, PWM |
| MDICKIE_LEGEND | MDickie source model itself (static) | `MDICKIE_tinted.glb` (in-repo) |
| CIERRA | Kris Statlander '21, 2K24 | rahmanrefat16, PWM |
| NEXUS_PRIME | Nanao Misaki (Robot Alchemic Drive), 2K25 | Crusp, PWM |
| BRISK_CJ | Lio Rush WK17, 2K22 | dwebb199, PWM |
| BLUE_P6 | Keith Lee AEW, 2K24 | Breezus, PWM |
| CASSIAN_THORNE | Bryan Danielson, 2K22 | Joe, PWM |

**Hunt notes:** Trevor Lee (first Marquis pick) was TAKEN by wave 3i
(TREVOR_LEE) — replaced by Kushida. Dragon Lee (first Solaris pick) was
textures-only — replaced by Komander. Ospreay was NOT used (Ospreay IS The
Aerialist per Mars's ruling). All picks collision-checked against the model
count + Batch A + D1/D2 (0 collisions). No Daz builds: no Daz/Genesis files
exist anywhere in the workspace (Batch B verified). No Tripo3D assumed.

## Book-research findings (prior lane, verified on disk)

- CIERRA, NEXUS_PRIME, BRISK_CJ, BLUE_P6: **ZERO book presence anywhere**
  (all 7 books + cast + manifest). Game-only; builds are best-guess, labeled
  so in their bios; looks are Mars's call.
- CASSIAN_THORNE ("The Golden Ratio"): rich role, NO physical description.
  LP 1, SU 4, Sun in Leo; "flawless, solitary power"; style
  "Flawless/Regal/Technical". Only attire note (Book 5): "wearing a pristine,
  albeit dirty, white suit… inspecting a diamond necklace through a jeweler's
  loupe."
- MARQUIS: Marquis Whitacre, "The Broken Architect," LP 3/Exp 5/SU 2.
- KARMA: Tyneshia Hall, "The Anchor / Structural Builder." Book 5: "I am the
  Queen of Clubs. I am Karma. And I am joining the roster."
  **Misattribution warning:** Book 4's "The God of Restriction (Karma). Tall,
  gaunt, methodical." is SATURN (The Timekeeper), NOT Karma.
- SOLARIS_JUSTICE: Book 1 Ch 1 "The Fall of Solaris Justice" — "the
  charismatic performer," "The Idealist/Technician/Performer," Marquis's
  pre-Bannon identity. Gold/solar palette is the hunt's brief, not a quote.
- RED_CLOUD: manifest "Moral Core," LP 9/Exp 6; "Native American (Ally),"
  Grounding Technician/Submissions, finisher The Ancestor's Lock. 481 #147
  Nakota (Mars-confirmed).
- MDICKIE_LEGEND: no book presence; game-only tribute.

## Builds

**7 × .mdl/.mcd → GLB** (Batch A fixed converter `mcd2glb.py` in place —
PR #264 ZYX + pal guard + top-4 parent redistribution + wave-3h
BONE-variant detection; never modified/copied as a fork), textured with the
Batch A texturer (per-slug `PART_OVERRIDES` for Lio Rush only, see below).
Gate A0–A7: **7/7 PASS**.

**1 × JBOY (.pac → GLB)** — Tatanka, 2 attires (wave-3h pipeline:
`pac_unpack` → `yobj_to_gltf` → param-decoded texture maps →
`texture_jboy_edge` → `jboy_merge_part` → `repair_skin`). JBOY gate:
**2/2 PASS** (A5 100.00% both, A2 100/100/100/99, A3 all textures match
source diff 0.0–2.7).

**2 × wiring-only** — KARMA (`TYNESHIA_street_repaired.glb`, 1.729 m) and
MDICKIE_LEGEND (`MDICKIE_tinted.glb`, static, same precedent as MDICKIE).

### Lio Rush ObjectN mapping (evidence, not guesswork)

The mod names its base meshes generically (`ObjectN`); the converter takes
names from the `.mdl` parts and there is no part→material link. Identity was
proven by bounds + UV probing (`probe_object_uvs.py`, in
`tools/hunt72-batch-c/`): Object9→M_Body (87% skin on body_color),
Object0→M_Head (2.9% black on head_color), Object16→M_EYE (iris-dark UVs),
Object12→M_Head_Caruncle (95.9% skin), Object11→flat eyelash dark (by
elimination, 578v ≈ Ricochet lash 458v — the render arbitrates: no dark
patch at the eye in the look-check, so the call stands), Object13/18→flat
mouthbag dark red, Object20→l_a_acce, Object19→r_wrist. The four base meshes
were renamed to standard 2K names in the GLB (`rename_brisk_meshes.py`) so
the texturer + gate + engine resolve them directly. M_Body is torso+arms
only (Y 1.06–1.68) — the legs live in the tights mesh, so A2's thigh/shin
regions are N/A for this model (chest 98% + face 94% carry the orientation
proof; the gate documents the N/A rule).

### Tatanka NO_DIFFUSE rules (derived, not copied)

The wave-3h Bernard/PA tables were NOT copied (different models). Tatanka's
rules come from bbox/UV evidence:
- 0000 sub20 (22502) / sub22 (22504): the 184v tights-detail layer — bbox
  identical to the tights mesh, UVs span tights.dds at 0% black → `tights`.
  (The 22504 sub layout shifts by 2 — two extra subs: sub17 `u_acce` chest
  piece + sub18 detail. The rule table is a union; decode_map consults a
  rule only for unbound subs, and both variants' bound subs were verified,
  so no rule can misfire.)
- 2715 sub00: hair scalp cap → `hair` (Gangrel precedent, same yobj ID).
- 22504 sub18 (23v, upper chest): UVs sample `u_acce` at 0.0% black /
  spread 110.8, matching sub17's 112.7; all_color is 73.9% black there →
  `u_acce`. The alt render confirms it (beaded necklace/breastplate).

### Tatanka JOINTS_1 audit (wave-3i pass-3 lesson)

Merged YOBJ GLBs carry 8 influences/vertex (JOINTS_0 + JOINTS_1). The deep
audit (ancestor-chain walk on every JOINTS_1 non-J_ weight) found **no
Brodie-class defect**: gear meshes carry 0.0–0.6 moving-descendant non-J_
weight (vs Brodie's 44.9), all on spine helpers or leg descendants. No
pass-3 repair was needed; the posed renders arbitrate (clean).

### Nanao A2 (no M_Body mesh)

The 3-mesh robot (Head/Legs/Shirt) has no M_Body, so the gate's region-skin
A2 cannot run. Replaced by a direct probe (`probe_nanao_uv.py`): Shirt is
decisively Vraw (0.8% vs 17.8% black flipped); Head/Legs tie (fully-painted
textures). The render arbitrates (face/eyes correct).

### MDickie scale

`MDICKIE_tinted.glb` is authored in non-metre units (665.79 units tall,
80 flat-color primitives, 0 joints). `measured_height_m` records 665.794,
`target_height_m` is 1.80, scale 0.0027 — the bind hook scales it at load
(the GOLEM precedent: measured 0.1734, scale 12.803). The front render was
taken with a one-off script (`render_mdickie.py`) that scales the model to
1.80 m first: the standard renderer's AABB framing puts the camera ~1022
units out, beyond Blender's default far clip (1000), and the frame comes
out empty. Posed == front for this static model (no armature to pose).

## Generator fix (in this PR)

`tools/models/gen_model_wiring.py` as shipped **crashes** on the current
HTMLs: `apply_bonemap` asserts the pre-`Chest` Spine2 row exists, but PR
#264 merged the 2K bone map, so the row already carries `'Chest'` AND
`'J_Chest'` and neither the old nor the new exact string matches. Fixed
with a `#264 form` already-applied check — **verbatim identical to the
guard in PR #302** (Locomotive perfected), which hit the same crash
independently, so whichever PR merges first, the other rebases clean on
this hunk. Also appends the 10 keys to NEW_CANON. (Wave 3i's alts fix is
already in the base. #302's other generator changes — defaults guard,
2K bone map constants — are out of scope here; the coordinator reconciles
generators at merge.)

## Wiring

- `model_sources.json`: 94 → 104 characters (status `canon`; bios carry the
  book quotes + best-guess labels + donor provenance; numerology/astrology
  from the manifest/cast where known; factions from the manifest — The
  Alliance for Marquis/Karma/Solaris/Red Cloud, Agents of Temptation for
  Cassian, Unaligned for the five game-only characters).
- `roster.json`: the 10 entries gain `target_height_m`, `default_model`,
  `model_sources`, `model_attires`.
- Both HTMLs: 10 new `CHAR_MODEL_DEFAULTS` rows, 11 new `MODEL_LIBRARY`
  rows (250 generated total), 1 new `CHAR_ALT_MODELS` row (RED_CLOUD ring2 — the
  22504 alt), brick regenerated (106 characters, 10/10 target heights).
  Generator re-run is byte-identical (idempotent).
- Target heights = measured GLB heights (bind pose), scale 1.0, per the 2K
  lane convention — except MDICKIE_LEGEND (see above).

## Still owed

1. **KoC2 Eiji Nakota GLB** — owed to the KoC2 lane (Red Cloud uses Tatanka
   per Mars's ruling; Nakota is the fallback, not the lead). Exact entry:
   `~/workspace/koc2-english/data/koc2-roster-romanized.json` index 14 of
   363 (`Eiji Nakota`); name table `wrestlers.txt` @ 324; `teamdata.csv:376`.
   Needs the rosterdb lookup (face_id/body_file/costume_file) via
   `tools/rosterdb.py` + ELF tables — the rosterdb id is NOT the name-table
   index (324) and NOT the romanized-list index (14).
2. **Look direction** for Cierra / Nexus Prime / Brisk CJ / Blue P6 (and the
   final Cassian look) — Mars's call; the books contain nothing. Builds are
   labeled best-guess.
3. **Marquis ideal version** (Tripo3D from Mars's own likeness) — his call;
   Tripo3D access still pending. Kushida stands in meanwhile.
4. **No live in-game check** — models are gated + render-verified, not yet
   played in the engine. The merge coordinator's smoke test covers it.

## Files in this PR

- `assets/models/2k26/{marquis,karma,solaris_justice,red_cloud,mdickie_legend,cierra,nexus_prime,brisk_cj,blue_p6,cassian_thorne}/` — 11 GLBs (~54 MB)
- `BANNON_v150.html`, `BANNON_v150.src.html` — regenerated wiring
- `src/data/model_sources.json`, `src/data/roster.json`
- `tools/models/gen_model_wiring.py` — NEW_CANON + bonemap fix
- `docs/HUNT72_BATCH_C.md` — this file
- `docs/hunt72-batch-c/renders/` — 22 renders (front + posed per model)
- `tools/hunt72-batch-c/` — `build_wiring.py`, `apply_bonemap_guard.py`,
  `batch_pac_tatanka.py`, `verify_gate_tatanka.py`, `rename_brisk_meshes.py`,
  `probe_nanao_uv.py`, `probe_object_uvs.py`, `render_mdickie.py`, Tatanka
  texture maps, gate reports
