# Cody Callahan — wiring notes (landing lane)

Prepared 2026-11-22 by the Cody models pull-in lane. **NOT pushed — report first.**
Workdir: `~/workspace/bannon-cody-models/`. All files below verified on `muse/web-upgrade`
via the GitHub API; all GLB facts measured from the downloaded bytes.

## TL;DR

Cody Callahan (Book 2, "the Corduroy Kid", key `CODY_CALLAHAN`) has **3 Tripo3D
models** — 1 ring gear + 2 suits — but is **not wired into the game at all**:
no `model_sources.json` entry, no `src/data/roster.json` entry (82 entries, 0 Cody),
no `canon_model_alias.js` row (not needed — canon key == model key, see below).
His moveset key exists in `moveset_keys.json`. The defaults map points at
`assets/models/CODY_gear_skinned.glb`, which is a **meshopt-compressed** GLB —
it only loads where a meshopt decoder is wired up (see §3). The default should
move to the decompressed repaired gear, which loads everywhere.

## 1. The three models (what Mars's "3 GLBs, 2 in suits" are)

| Look | Source file (repo) | Tris | Joints | Height | Status |
|---|---|---|---|---|---|
| Ring Gear | `out/CODY_gear_repaired.glb` (Bannon) | 48,548 | 58 | 1.88 m | **VALID — recommended default** |
| Plaid Suit (commentary) | `assets/models/CODY_sober_repaired.glb` (Bannon) | 18,000 | 58 | 1.847 m | VALID |
| Maroon Suit (commentary) | `assets/models/CODY_stressed_repaired.glb` (Bannon) | 18,000 | 58 | 1.841 m | VALID |

- All three are Mars's Tripo3D models (material `tripo_mat_3426d4a6-…`), 58-joint
  Mixamo-style rig, single skin, 3 textures each (gear: 3 webp; suits: 3 webp).
- The `_repaired` files use **short bone names** (`chest`, `elL`, `haR`, …), not
  `mixamorig:` — they went through the Bannon transfer pipeline (mesh name
  `BANNON_XFER_MESH`). Same 58-joint hierarchy.
- Tripo #1 rule applies: these are Tripo models, so they take the #1 front/default
  slot. The ring gear is the default (fighter default); the suits are the
  commentary attires.
- Renders (front + 3/4, bind pose — the 2K26 idle can't apply directly: this is
  a 58-joint Mixamo rig, not the 2K26 175-joint rig; full idle posing awaits the
  universal-rig re-rig): `renders/CODY_sober_repaired_{front,threeq}.png`,
  `renders/CODY_stressed_repaired_{front,threeq}.png`,
  `renders/CODY_gear_repaired_{front,threeq}.png` (the 48k default gear),
  `renders/CODY_gear_skinned_fixed_{front,threeq}.png` (AshLanev2 18k gear,
  header-fixed — see §3).
  Plus `renders/CODY_sober_repaired_back*.png` (back views, bonus).

## 2. Landing steps (in order)

1. **Copy the three models into `assets/characters/cody_callahan/`**
   - `out/CODY_gear_repaired.glb` → `cody_callahan_attire01.glb` (Ring Gear, default)
   - `assets/models/CODY_sober_repaired.glb` → `cody_callahan_attire02.glb` (Plaid Suit)
   - `assets/models/CODY_stressed_repaired.glb` → `cody_callahan_attire03.glb` (Maroon Suit)
   - **Strip the stray Icosphere first** (see §5): the `_repaired` files carry a
     2 m-diameter, 80-tri, material-less `Icosphere` mesh. Invisible in Blender
     renders; strip it so it can't show up in three.js.
2. **Decide what happens to the meshopt originals in `assets/models/`** (see §3):
   - `CODY_gear_skinned.glb` (381,428 B), `CODY_sober.glb`, `CODY_stressed.glb`,
     `CODY_gear_rig28.glb` are **valid meshopt-compressed** GLBs — NOT broken,
     do NOT delete them. They are the compact archival copies of the same
     models. They load in three.js only if the engine wires up MeshoptDecoder,
     and they do NOT load in Blender 4.0.2.
   - The prepared entry's `legacy_default` points at
     `assets/models/CODY_gear_skinned.glb`. That works only if the engine has a
     meshopt decoder; otherwise replace that file with the decompressed copy
     (`ashlanev2/CODY_gear_skinned_fixed.glb` in this workdir — 18,000 tris,
     header-fixed, loads everywhere) or drop `legacy_default` from the entry.
   - Keep `CODY_gear.glb` (48,548 tris, unrigged, valid) and
     `CODY_gear_rigready.glb` (valid, unrigged) as source/intermediate files.
3. **Add the `model_sources.json` entry** — file
   `wiring/CODY_CALLAHAN_model_sources_entry.json` (exact live schema, copied
   from the live `CAIN_ELIAS` entry). Target height 1.88 m (the default model's
   measured height; no billed height in the books). Scales: gear 1.0,
   sober 1.018, stressed 1.021.
4. **Add the `src/data/roster.json` entry** — file
   `wiring/CODY_CALLAHAN_roster_entry.json`. Stats (poise/hp/speed/strength)
   and the `dna` string are **PROPOSED** — Mars / the landing lane confirms.
5. **Fix the defaults map** — the current default for `CODY_CALLAHAN` points at
   the broken `assets/models/CODY_gear_skinned.glb`. Point it at
   `assets/characters/cody_callahan/cody_callahan_attire01.glb`.
6. **No `canon_model_alias.js` row needed** — the alias table is only for canon
   keys that differ from their model key (VATO → SCOTT_HALL). Cody's canon key
   == model key (`CODY_CALLAHAN`), like Grave.
7. **Re-run `tools/models/gen_model_wiring.py`** to regenerate the engine brick
   data (per `model_sources.json` `_how_to_add_a_model`).
8. **Commentary-desk suit switching** is the arena coordinator's job (already
   steered): the suits are wired as selectable attires (`entrance1` = plaid,
   `ring2` = maroon); the desk code picks them. This lane wires the models only.

## 3. The meshopt finding (CORRECTED — the "truncation" call was wrong)

**Correction, 2026-11-22 ~19:20:** an earlier version of these notes claimed 4
of Bannon's 8 Cody GLBs were truncated, based on `check_glb_valid.py` v1. That
was a **false positive**: v1 compared every bufferView against buffer 0 (the BIN
chunk), but meshopt-compressed GLBs carry a second, virtual buffer holding the
decompressed layout. The v2 checker (multi-buffer + meshopt aware) passes all
of them. The record:

- `CODY_gear_skinned.glb` (381,428 B), `CODY_sober.glb` (561,388 B),
  `CODY_stressed.glb` (546,528 B), `CODY_gear_rig28.glb` (483,608 B) are
  **valid EXT_meshopt_compression GLBs**: 2 buffers (buffer 0 = BIN with the
  compressed bytes; buffer 1 = virtual decompressed layout — the last
  bufferView ends exactly at buffer 1's declared length), 7 meshopt bufferViews
  each, `extensionsUsed` == `extensionsRequired` == [meshopt, webp]. They load
  in three.js with MeshoptDecoder, Blender 4.2+, and gltfpack — but **NOT in
  Blender 4.0.2** (`Error: Extension EXT_meshopt_compression is not available
  on this addon version` — see `render_batch.log`). That is a loader gap, not a
  file defect.
- The `_repaired` files are the **decompressed** versions of the same models
  (single buffer, no meshopt, larger: sober 904,532 B vs 561,388 B). The
  "repair" was a meshopt decompression + re-export. They load everywhere,
  including Blender 4.0.2 — which is why the wiring uses them.
- **AshLanev2's `CODY_gear_skinned.glb` (1,747,520 B) is the only
  non-conformant file**: it is a decompressed plain GLB (0 meshopt bufferViews,
  1 buffer) whose header still lists `EXT_meshopt_compression` in
  `extensionsRequired` but not in `extensionsUsed` — a stale header from a
  sloppy decompression. Any spec-conformant loader must refuse it (Blender:
  `Error: Extension required must be in Extension Used too`). Fix is one line:
  drop the stale requirement. Done here with `patch_glb_header.py` →
  `ashlanev2/CODY_gear_skinned_fixed.glb` (1,747,544 B, **VALID**).
- Brutal-Fist's `CODY_gear_skinned.glb` is **byte-identical** to Bannon's
  (SHA-256 `bca15142…`, 381,428 B, valid meshopt) — same file across repos.
- **Open question for the engine owner:** does Bannon's three.js loader wire up
  MeshoptDecoder? If yes, the meshopt originals load in-game and the current
  default path works. If no, only the decompressed files load — another reason
  the default moves to the repaired gear.

## 4. Where the models came from (per repo)

- **Bannon** (`muse/web-upgrade`): all 8 `assets/models/CODY_*.glb` + the 3
  `out/CODY_*_repaired.glb` + the 3 raw Tripo originals under
  `models/Models tripo3d/` (`cody sober.glb`, `codystressedamdcoked.glb`,
  `codywrestlinggear1.glb` — ~61 MB each, ~2M tris, unrigged, half-scale 0.98 m;
  repo copies verified complete by size == GLB header length). Also
  `docs/rig_proof/CODY_{sober,stressed}_repaired.png` (existing proof renders).
- **AshLanev2**: holds the **decompressed** `CODY_gear_skinned.glb` (1,747,520 B,
  18,000 tris — same model as Bannon's 381,428-byte meshopt copy, but stored
  uncompressed; needs the 1-line header fix, done here as
  `ashlanev2/CODY_gear_skinned_fixed.glb`). Also holds larger decompressed
  sober/stressed copies (1,012,932 / 1,006,308 B, valid) and the full Bannon
  cast + `TRIPLE_XXX_suit.glb`, `CASSIAN_THORNE_suit.glb`.
- **AshLane-prototype**: the 3 skinned models only, same sizes as Bannon's
  (i.e. the meshopt copies). Full Bannon-character cast + accessories + portraits.
- **Brutal-Fist, brutalfist11, brutalfistgrokversion9, grokversion12**: the same
  6 files (gear, gear_rig28, gear_rigready, gear_skinned, sober, stressed — no
  `_repaired` variants; Brutal-Fist's gear_skinned is byte-identical to
  Bannon's meshopt copy, SHA-256 verified).
- **brutalfistgrokversion1, v10, v11 do NOT exist** (404).
- No GLB named `*suit*` exists for Cody anywhere — the suits were identified
  from AshLanev2's own renders (`docs/art-refs/glb-renders/`): sober = blue/black
  plaid suit, stressed = dark maroon/burgundy suit.
- Full inventory JSONs: `ashlanev2-models.json`, `ashlane-prototype-models.json`,
  `brutal-fist-models.json`.

## 5. Stray Icosphere in the `_repaired` files

`CODY_sober_repaired.glb` (and presumably the other `_repaired` files) contains
a second mesh named `Icosphere`: 80 tris, no material, 2 m diameter, centered at
the origin. It dominates the bounding box (2.00 m vs the character's 1.847 m)
and is invisible in Blender renders. It is a repair-pipeline artifact, not part
of the character — strip it when copying into `assets/characters/`.

## 6. Open / proposed (needs Mars or the landing lane)

- **Stats + DNA** in the roster entry are proposed, not measured.
- **Archetype `technician`** is a proposal (he's a talker, not a powerhouse).
- **Faction** is null — no faction in the book-count data.
- **Bio** is a working line from the book-count note ("also Corduroy Kid /
  Cannon Cody") — Mars can rewrite.
- **Full 2K26-idle posing** awaits the universal-rig re-rig (58-joint Mixamo
  rig can't take the 2K26 175-joint idle clip directly). Renders are bind pose
  (a natural relaxed stand, not a T-pose).
- **Numerology / astrology** are null (separate program).
