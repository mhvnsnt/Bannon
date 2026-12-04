# WEAPONS EXTRACTION — RESUME REPORT

**Lane:** weapons extraction resume (parent orchestrator, 2026-11-21).
**Workdir:** `~/workspace/bannon-weapons-physics/weapons/` (repo `mhvnsnt/Bannon`).
**Date:** 2026-11-21 (all times EST = UTC−5 unless noted).
**Status: COMPLETE — 59/59 real weapon GLBs, gates PASS, harness 63/63.**
No push / branch / PR was made in this lane — the parent assembles.

## 1. What was pulled (Oracle VM → local)

Gates were checked all morning: the unarc slot was held by the FitGirl
unpack lane's fg-02 test (done ~12:26), then by its autonomous
`fitgirl-sequence.sh` chain (fg-03 "t" → fg-04 "t" → bf02 → bf50 → bf01,
done 18:58 UTC), then by its bf51 (FAILED 19:21 UTC — fg-01 corrupt at/after
bf51) and bf100 (FAILED 19:56 UTC) attempts. This lane's pulls ran in the
free windows; no slot was ever grabbed from the unpack lane.

| Pull | Launched (UTC) | Done (UTC) | Files | Size | Verified |
|---|---|---|---|---|---|
| `pull-weapons-bf03.sh` | 19:25:15 | 19:47:42 | 131/131 | 48.7 MB | missing 0, wrong-size 0 |
| `pull-weapons-bf01.sh` | 20:05:33 | 20:21:02 | 284/284 | 96.3 MB | missing 0, wrong-size 0 |

- bf03: mcd 21, PropConfig.jsfb 15, .hkt 28, .dds 45, GameplayData.jsfb.
- bf01: mcd 38, PropConfig.jsfb 36, .hkt 77, .dds 88 (+2 Arena_Chair
  textures = 90 .dds on disk), all 5 break-data files
  (`MoveData/AttackData.jsfb`, `MoveData/Havok/PropsData_BreakSettings.jsfb`,
  `MoveData/DamageLevelPresets.jsfb`, `MoveData/HPDamagePresets.jsfb`,
  `Gameplay/GameplayData.jsfb`).
- Both CAKs deleted after verification (per the pull scripts' own staging).
  VM disk 29.59 GB free after the bf01 pull.
- rsync to local: `scratch/extracted/bakedfile03/` (131 files) and
  `scratch/extracted/bakedfile01/` (284 files), inventory verified exact,
  no zero-byte files.

Two bf03 launch attempts died on the pull script's PHASE 0 pgrep gate
before the successful run: the first was genuine (bf51's unarc had just
started); the second was a FALSE POSITIVE — my own SSH command line
contained the literal string `unarc_cmd.exe`, which `pgrep -f`
self-matched. Lesson recorded: launch/check commands must not contain
that literal string; use the bracket trick `[u]narc_cmd.exe`.

## 2. Conversion — 59/59 gate PASS

| Batch | Attempted | PASS | FAIL |
|---|---|---|---|
| bf03 (Island skins + extras) | 21 | 21 | 0 |
| bf01 (core weapons) | 38 | 38 | 0 (1 fixed, see below) |
| **Total real weapon GLBs** | **59** | **59** | **0** |

- Payload: `payload/assets/models/2k26/weapons/` — 60 GLBs (59 real +
  interim arena chair) + 60 gate JSONs, **60/60 gates PASS**.
  Total GLB bytes 28,620,364 (27.3 MiB), 98 meshes. 59/59 real GLBs
  textured; only the interim chair is untextured (by design, INTERIM_FLAT).
- Every `glb` path in `weapons-2k26.json` exists on disk (verified).
- Per-weapon bytes/pass in `scratch/convert-all-summary-full.json`.
  (Note: `scratch/convert-all-summary.json` holds only the last
  single-weapon re-run — the driver overwrites it per run; the
  `-full` file is the complete record, built from the gate JSONs.)

### 2.1 The one failure, fixed (thumbtacks pouch)

`K2K_THUMBTACKS_POUCH` first failed gate A4-parts-prop: missing mesh
`S_bag_01`. That mesh is a low-poly shadow/LOD proxy of `M_bag_01`,
which the canonical converter skips deliberately (`mcd2glb.py`:
"S_* models are low-poly shadow/LOD proxies of the M_* part — skip").
The gate was wrong, not the GLB: `check_parts_prop` in
`scratch/convert_weapon.py` now mirrors the converter's rule (S_ proxies
with an M_ counterpart are excluded from the expected set and listed
explicitly in the gate report). Re-run: PASS.

### 2.2 Texture breakthrough: CAK `.dds` files are headerless raw DXT

The first bf03 batch failed 21/21 on textures: the CAK `.dds` files have
no `DDS ` magic — they are headerless raw DXT block streams (concatenated
full mip chains to 1×1). Proven by exact size fits over all 45 bf03
textures (e.g. 174776 = DXT1 512²; 699088 = 16-byte-block 512×1024;
5592432 = 16-byte 2048²). `.mcd`, `.mtls`, `.jsfb`, `.hkt` all came out
valid — only `.dds` lack headers, and `.mtls` carries no dimensions.

`scratch/rawtex.py` (`load_raw_dds`): fits (w, h, block_bytes) from size,
synthesizes a real DDS header (+20-byte DX10 header, format 98, for BC7),
decodes via Pillow (DXT1/DXT5) or ffmpeg (BC7). For 16-byte blocks it
tries BOTH DXT5 and BC7 and picks by **coverage first** (fraction of
pixels with luminance > 8 — a wrong-format decode often collapses to
~0.08 mostly-black vs ~1.0 correct), then **lowest mean gradient**
among coverage ≥ 0.5. Gradient ALONE mis-picks: BC7-of-DXT5 data scored
5.97 vs the correct DXT5's 12.30 because mostly-black garbage is
"smooth". The first-byte mode-bit test for BC7 is unreliable (BC7's data
bits share byte 0 with the mode bits) — kept only as a diagnostic.
Eyeball-validated: JackO color = 1024×1024 DXT1 (pumpkin/wood, correct);
Tribal Skull color = 512×1024 DXT5 (skull/red markings/feathers,
portrait orientation correct); JackO nrm = 1024×1024 BC7 (grad 15.63 vs
DXT5 58.64).

`convert_weapon.py` falls back to `rawtex.load_raw_dds` when `dds_load`
fails; the gate JSON records the `rawtex` dimensions/format per texture.

## 3. What changed placeholder → real

### 3.1 The GLBs (the big one)

All 59 weapons now ship their REAL 2K26 geometry + textures, gate PASS.
Before this lane, the JSON pointed at GLBs that did not exist; the only
real geometry in the payload was the interim arena chair.

### 3.2 The `propconfig` block (new, per weapon)

`payload/assets/data/weapons-2k26.json` now carries a `propconfig`
object on **41 of 59** weapons (provenance `propconfig`), generated by
`scratch/propconfig_extract.py` from the decoded dumps
(`scratch/decode/bf01/` + `scratch/decode/bf03/`, bf01 authoritative).
Per weapon it holds:

- `source` (CAK + decoded dump path), `basePropId` (f0 base prop —
  e.g. 2989 HHH sledge → 102, kendo/guitar/fish pole → 88 shinai),
- `moveBindings` + `moveIds` (the prop's move-mapping ids; ladder 312
  bindings / 57 distinct ids, table 82 / 21, sticks 19 / 10),
- `sounds` — literal sound-event strings from the file, e.g. chair
  `Play_sfx_steelchair_pickup/impact/drop/break`; kendo
  `Play_sfx_kendostick_*`; fish pole's break sound is
  `kendostick_break`; the brass knuckles reuse pipe/steelwheel sounds,
- `f8/f10/f11/f13/f15/f20/f21` — the raw scalar fields of the
  physics-candidate subtables, non-null values only, keyed by
  FlatBuffers vtable position.

**18 weapons have `propconfig: null`** — no PropConfig.jsfb ships for
them: 16 Island skins (they reuse their base prop's config), the mocap
chair (4323, mocap only), and the single thumbtack (9426). The brass
knuckles (0072) HAVE a config but it carries no f11/f20 tables — its
`propconfig` records what exists (sounds, f8, f20.f12/f13).

### 3.3 What did NOT change (stayed placeholder/engine — honestly)

**No integrity, break-threshold, or damage number was replaced.**
The decode landed (§4) but proved NO field mapping to those numbers,
so `integrity`, `targetHitsToBreak`, `breakStates` fractions/forces,
and `damageAt50` keep their placeholder/engine values and labels.
The generator's notes were updated to say the decode happened and the
mapping is still unproven (instead of "TBD from the decode").

### 3.4 Interim chair — STAYS (parent ruling)

The parent's instruction overriding REPORT.md §9 step 4: the interim
arena-chair GLB stays as **fallback only** — it was NOT dropped, nor
its gate file, the `interimGlb` JSON field, or the brick template's
INTERIM map entry. The generator's comments and the JSON's
`interimNote` / `_meta.interim` now say "permanent fallback, do not
drop" instead of "drop when the real 0004 GLB ships". The real
`0004-steel-chair.glb` ships alongside it and the brick tries it first.

## 4. The decode (§decode)

Decoded with `scratch/jsfb_dump.py` (generic FlatBuffers dumper; no
schema exists for any of these files, so all field names are vtable
positions and all meanings below are hypotheses unless stated as fact).

### 4.1 Files decoded

| File | File ID | Size | Shape |
|---|---|---|---|
| 51× `Props/*_PropConfig.jsfb` (36 bf01 + 15 bf03) | `Conf` | 708–6,736 B | Root 22–23 fields |
| `MoveData/Havok/PropsData_BreakSettings.jsfb` | `Brea` | 12,316 B | Root vector, 749 rows × 6 fields |
| `MoveData/AttackData.jsfb` | `CAtt` | 473,392 B | Root vector, 18,373 rows |
| `MoveData/DamageLevelPresets.jsfb` | `Dama` | 208 B | 12 presets × 3 u8 |
| `MoveData/HPDamagePresets.jsfb` | `HPDa` | 876 B | 70 float values |
| `Gameplay/GameplayData.jsfb` (bf03) | `Game` | 535,628 B | Root 7 fields; f6 = 126-field table, mostly defaults — surveyed, NOT the break-number source |

Dumps: `scratch/decode/bf01/`, `scratch/decode/bf03/`. Comparison tool:
`scratch/decode_compare.py` (scalar-only, varying rows only).

### 4.2 PropConfig structure (mapped, meanings mostly unproven)

- **f0**: move bindings. f0[0].f1/f2 = base prop id; f0[0].f0 = vector
  of move mappings (u16 move ids in nested f8: 65 distinct across all
  props — 15150–15182 weapon swings, 15749–15794 ladder moves).
  The chair's f0[0].f0 is a scalar, not a vector (a union shape).
- **f1**: sound table (f0 whoosh — string or int 80–148, f1 pickup,
  f2 impact, f3 drop, f4 break strings). **Game fact** (literal strings).
- **f2**: single field = 4 (absent for cart 13).
- **f8**: single int (chair 18, table 57, ladder 38, steps 53, sledge 51,
  fish pole/pipe/cart 1, door 4412 = 26) — unmapped.
- **f10**: furniture only (f0 = 15001 tables/ladders or 65535 steps/161;
  f4 = 10 tables, 2 ladders, 9 steps, 11 161) — placement/stance.
- **f15**: furniture only, flags (f5 = 0.75 steps, f8 = 4).
- **f16**: sound-event bindings (sound name + trigger params, e.g.
  impact f2 = 300.0, table throw_land 150.0).
- **f18**: position/offset vectors (chair (±38, 28) ×3; table
  (±69, ±30, 40) ×5) — grip/debris offsets, cm-like.
- **f13**: flags/behavior table (f16 = 1218/1219 tables; f19 hash
  2048817515 tables / 1407130077 ladders; f28/f29 = table 29/33,
  ladder 21/25, steps 17/17; f51 = cart 100.0).
- **f21**: f0 (1, ladders 2), f1 (16 chair/ladder/steps, 12 others),
  f2 (2 chair/ladder/steps, 1 others).
- **f11 (35 fields) — prime break/damage candidates.** f0 = base
  weapon-type id; f1/f2 floats (chair 3.0/5.0, ladder 5.0/3.0, steps
  6.0/6.0, sledge 2.1/2.1, most sticks 0.1/0.1); f10–f13 (7.0 for
  table/ladder/steps/sledge/carnival, 0.1 chair/kendo, 1.0 most
  others); f14 (1.1 sledges, 0.2 tables, 0.1 chair/steps); f18/f19
  (table 1.0/4.0, 4406 0.5/20.0, light tube f19 = 60.0, cart
  0.38/1.0, chair 0/0); f20 (guitar 596, Elias 584, light tube 564,
  carnival 536, kendo 524, table 448, door 416, cart 384, cinderblock
  376, chair 304, trash can 276, ladder 132, steps 108, sledge/bat
  72, most sticks 56); f21 (chair 104, table 120, ladder 124,
  steps/sledge 64, sticks 48); f22 (15.0 tables only); f23 (1 for
  chair/trash can/cart/guitar/kendo/hockey/crutch/light tube/RR
  chair/cinderblock/Elias, None for sledge/table/ladder/steps/bat);
  **f26–f29 descending 4-value series** (chair 96/72/52/40, table
  96/64/56/40, ladder 104/72/52/40, sledge/bat 56/44/36/28, most
  sticks 40/28/20/12); f34 = 12 or 4.
- **f20 (13–16 fields) — prime force candidates.** f2 (pouch 1100,
  kendo 900, trash can 860, bat/sledge/2x4 800, chair 750, table 650,
  ladder 500, steps 450, ring bell 200; absent for announce table,
  12ft ladder, cart, nightsticks, cinderblock, 4410, chainsaw, cane,
  pipe); f3 = 80.0 constant; f4 (sledge/pouch 9.0, chair 8.7, table
  8.0, guitar 7.2, ladder 7.0, bat 6.7, kendo 5.9, steps 4.6);
  f8 (bat/sledge 270, chair 260, ladder/kendo 200, guitar 190, barbed
  bat 160); f9 (80 ladders/guitar/hockey/stop sign, 95 carnival,
  0 else); f11 (20 chair/kendo/RR, 5 tables, 1 light tube);
  f12 (trash can 48, chair 40, guitar/pouch/RR 36, light tube 32,
  sticks 28/24/20/16, others 4); f13 (2x4 = 100, ladder 15, ring
  bell/baseball/barbed 10, door 8, most 1, light tube/pouch 0).

### 4.3 BreakSettings — a MOVE-keyed map, not a prop table

749 rows × 6 fields. f0 = a move id (258 distinct: 441–482, 500, 706,
842, 1691, 6808, 7061, 15xxx, 51xxx, 54xxx, 56xxx). f1 = context enum
(None/1/10/11/12/20/100/101/102). f2 ∈ {None, 1, 2}. f3 = 44 distinct
values 2–158 (only 85 rows non-null). f4 = 255 in 657 rows (a "no
break" sentinel), else 2–142. f5 = 2 in the default rows, None in the
f3-bearing rows. The f0 = 441 block enumerates all 9 f1 values with
f4 = 255 / f5 = 2 — default "this move does not break props" rows.
The interesting rows are the 15xxx/51xxx ones with f3/f4 set (e.g.
move 15490: f3 = 65, f4 = 12). **This file maps moves → break
behavior; it holds no per-prop durability number.**

### 4.4 AttackData + damage presets — no join to weapon attacks

AttackData: 18,373 rows keyed by a u64 hash (f0); f1 = a shared id
(5,544 distinct, 20–65535); f2 = small value 1–255 (modes 10/90/1/50),
None in 8,691 rows; f3 = 1 or absent. DamageLevelPresets: 12 presets
of 3 u8 indices, e.g. [4] = (6,6,6), [11] = (6,8,7). HPDamagePresets:
70 floats, 30.0–350.0 (40/60/80/100/110/120/140/150/225/350…).

### 4.5 The joins that FAILED (why nothing was remapped)

1. **PropConfig move ids → AttackData/BreakSettings: ZERO overlap.**
   The 65 distinct PropConfig move ids (15150–15182, 15192–15193,
   15749–15794) appear in NEITHER AttackData f1 NOR BreakSettings f0,
   even though AttackData has 244 values in the 15000–16000 band and
   BreakSettings has 15xxx values (15453+). The id spaces are
   disjoint: PropConfig's are the prop's own attack moves,
   BreakSettings' are the moves that break props (slams), and
   AttackData's f1 is a shared id (18,373 rows / 5,544 distinct —
   not a per-move key). So no per-weapon damage or break value can
   be pulled through the move join.
2. **f11.f26–f29 as damage:** the values (12–104) do not match
   HPDamagePresets (30–350; only 40 and 80 coincide) and exceed the
   preset count (70) as indices. As damage tiers, sledge 56 < chair
   96 is implausible. As integrity thresholds, kendo's pool (f20 =
   524) vs thresholds (40/28/20/12) would mean the kendo stays
   pristine until 92% destroyed — incoherent. Unproven.
3. **f11.f20 as wear-per-hit:** correlates with fragility (guitar
   596 / light tube 564 / kendo 524 vs sledge 72) BUT 2x4/shinai sit
   at 56 — below the unbreakable sledge (72) — while breaking in
   ~4–5 hits. Counterexample kills it. f20 is also NOT file size,
   move count, or any structural quantity (ladder: f20 = 132 with
   the largest config, 6,736 B / 156 moves). It IS a real game
   parameter — its meaning is unknown.
4. **f11.f34 as a DamageLevelPresets index:** 12 presets (indices
   0–11); f34 ∈ {4, 12} fits only as a 1-based index (12 → preset
   11 = (6,8,7) → HP 225/100/350; 4 → preset 3 = (4,4,4) → HP 110).
   A range coincidence, not evidence — the (light, medium, heavy)
   reading of the 3 u8s is itself a guess. Not accepted.
5. **f20.f2 as break force:** kendo 900 (highest) would be the
   hardest weapon to break; it snaps in ~4 hits. Inverted. As
   attack force, kendo 900 > sledge 800 > chair 750 is implausible.
   Unproven. (Note: ladder f20.f2 = 500.0 exactly matches the old
   placeholder 500N — recorded as possibly coincidence.)
6. **f11.f23 as "has break states":** correlates (1 for chair, kendo,
   guitar, light tube, cinderblock…) but the stop sign HAS a `_d`
   havok variant with f23 = None, and the cart has f23 = 1 with no
   break variant. Close, not clean. Unproven.

**Bottom line:** the decode produced real game data (now shipped in
`propconfig` + `scratch/decode/`), but without a schema or a working
join, any mapping to integrity/thresholds/damage would be guessing —
so none was made. The unblocker is a PropConfig schema (community
crack, a 2K26 flatc schema, or the SDB/Island work's field names) or
a moveset-data join for the 15xxx move ids.

### 4.6 Cross-CAK drift (bf01 vs bf03 copies of the same config)

8 props ship in both CAKs. Content diffs (bf01 authoritative):
chair f21.f1 12 vs 16, f21.f2 1 vs 2; tables (0005/4410/4412/4418)
f13.f16 1218 vs 1219; ladder f13.f20 absent vs 18; cart f11.f20 384 vs
388, f11.f21 84 vs 88, f11.f26–f28 64/44/36 vs 68/48/40, f8.f0 absent
vs 1. All small, all in unmapped fields; none change any conclusion.
(The first comparison pass used a buggy scalar read — f32 preferred
over i32, turning ints into 0.0 — and falsely reported most copies
identical. Fixed in `propconfig_extract._scalar`, which now uses the
`decode_compare.scal` heuristic: f32 only when sane non-zero.)

## 5. Generators re-run, harness, gitleaks

- `scratch/build_weapons_json.py` → `scratch/gen_brick_table.py` →
  `scratch/splice_brick.py`: JSON regenerated (59 weapons, missing=[]);
  **the brick is byte-identical** (SHA-256
  `4ce6f8b8921e77ebe3e04f6010ebce4c7706c1c9405b81f2880d86289d936461`,
  matching the manifest's `moduleSourceSha256`) — the brick table
  reads only gameplay fields, none of which changed, so no manifest
  update was needed. `node --check` clean.
- Harness: **`node payload/tools/weapons-2k26/harness.cjs` → 63 passed,
  0 failed** (same as the pre-resume baseline).
- Gitleaks: grep over `payload/` for token/key patterns
  (`ghp_`, `github_pat_`, `sk-`, `AKIA`, private-key headers, etc.) —
  no matches. `gh-env.sh` / `git-askpass.sh` stay in `scratch/` only.

## 6. What stayed blocked, and why

1. **Real break numbers (integrity / thresholds / damage):** blocked
   on the schema-less decode — see §4.5. The raw values are shipped
   and documented; the physics lane needs a PropConfig schema or a
   moveset join to close the mapping. Nothing was faked.
2. **bf02 / Tier 4 CAKs (part filenames, CAS_Screens.jsfb):** the
   unpack lane's bf02 extract completed (catalog 197 files) but the
   weapons lane did not need it; the SDB name-pass follow-up
   (2,071 parts without verified internal keys) is a separate lane's
   item, not this lane's.
3. **fg-01 repair (bf51/bf100 failed):** the unpack lane's problem;
   this lane's pulls did not depend on fg-01.

## 7. Files changed / added

**Payload (the deliverable):**
- `payload/assets/data/weapons-2k26.json` — regenerated: +`propconfig`
  on 41 weapons, +`propconfig` provenance legend, +`_meta.propconfigDecode`,
  updated `damageNote` / break-state notes / interim texts. Gameplay
  numbers unchanged.
- `payload/assets/models/2k26/weapons/` — 59 real GLBs + 59 gate JSONs
  added (60/60 gates PASS incl. interim). Brick + manifest unchanged
  (byte-identical brick, hash matches manifest).

**Workdir scripts (reproducibility):**
- `scratch/propconfig_extract.py` — NEW: PropConfig → JSON block.
- `scratch/build_weapons_json.py` — propconfig attachment, legend,
  decode note, interim-fallback comments (parent ruling), updated
  damage/break notes.
- `scratch/convert_weapon.py` — rawtex fallback (§2.2) + A4 proxy
  fix (§2.1).
- `scratch/rawtex.py`, `scratch/convert_all_weapons.py`,
  `scratch/splice_brick.py`, `scratch/jsfb_dump.py`,
  `scratch/decode_compare.py` — NEW this lane (see §2.2, §4).
- `scratch/decode/` — 51 PropConfig dumps + BreakSettings +
  AttackData + presets dumps + `propconfig_move_ids.json` +
  `attackdata_f1_f2f3.json`.
- `scratch/extracted/` — 415 pulled files (bf01 + bf03), 139 MB
  logical. (Disk note: local quota counts logical bytes; the
  extracted staging + GLBs added ~170 MB this lane.)
- `scratch/convert-all-summary-full.json` — the complete conversion
  record (59 weapons + interim, bytes + pass + mesh/texture counts).
