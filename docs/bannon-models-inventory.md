# Bannon — Models Inventory (real models in hand)

Date: 2026-11-22. Method: measured from files on disk in `~/workspace/` this run.
Sources read: `bannon-modded-move-packs/RIGS_AND_MOVESET.md`,
`bannon-modded-move-packs-moveset.md` §4, `bannon-animations-plan.md`,
`~/MEMORY.md` Bannon notes. GLBs parsed with Python from the GLB JSON chunk
plus the BIN chunk (joint-index / weight counts read from the actual
accessor data, not inferred from names). Clip JSONs parsed with Python.

## 1. Character models in hand — the 4 fighters

Location: `~/workspace/bannon-list3-work/glb/` (identical 4 names also in
`bannon-list3-work/glb-textured/` — textured copies of the same 4 files,
same 17-file set including the 13 weapons below).

| Rank | File | Bytes | Nodes | Meshes / prims | Tris | Verts | Skins | Skin joints | J_ nodes | H_ (twist/helper) | Hair joints | Distinct JOINTS_0 indices weighted | Max influences / vertex | Embedded anims | Embedded images | Materials | J_Opponent | Rigged vs static |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| **1 — best** | `finn_balor_2019.glb` | 3,551,084 | 195 | 17 / 17 | 71,927 | 50,134 | 1 | **177** | 100 | 74 | 0 | 125 | 4 (JOINTS_0 only, VEC4, u8) | 0 | 0 | 1 | Yes (`J_Opponent`) | Rigged (skinned) |
| **2 — next-best** | `big_cass.glb` | 4,040,840 | 190 | 14 / 14 | 90,344 | 57,745 | 1 | **175** | 100 | 74 | 0 | 121 | 4 (JOINTS_0 only, VEC4, u8) | 0 | 0 | 1 | Yes (`J_Opponent`) | Rigged (skinned) |
| 3 | `elias.glb` | 3,706,116 | 330 | 19 / 19 | 72,333 | 48,590 | 1 | **310** | 102 | 74 | 132 | 250 | 4 (JOINTS_0 only, VEC4, u16) | 0 | 0 | 1 | Yes (`J_Opponent`) | Rigged (skinned) |
| 4 | `enzo_amore.glb` | 3,580,532 | 483 | 20 / 20 | 72,224 | 46,280 | 1 | **462** | 102 | 74 | 285 | 409 | 4 (JOINTS_0 only, VEC4, u16) | 0 | 0 | 1 | Yes (`J_Opponent`) | Rigged (skinned) |

Notes (measured, this run — agrees exactly with `RIGS_AND_MOVESET.md` §1,
re-measured independently, not copied):

- All four are glTF 2.0, 1 skin, 1 material, 0 embedded animations,
  0 embedded images/textures. No motion lives in any of these files.
- All four carry **only `JOINTS_0` / `WEIGHTS_0`** on every primitive —
  max **4 influences per vertex** (verified by counting non-zero weights
  per vertex in the BIN chunk; max = 4 on all four). **None is a
  16-influence rig** (that would need `JOINTS_0`–`JOINTS_3`). The
  16-influence claim (only Cody / Punk / AJ / Flair re-converted, PR #264)
  **cannot be verified from files in hand** — no Cody/Punk/AJ/Flair GLB
  exists in the workspace.
- All four contain a `J_Opponent` node — a node name, not a second
  skeleton and not clip data. It is the paired-opponent root for the
  grapple contract (attacker clip's `J_Opponent` track aligns the receiver).
- Ranking rationale: Finn is cleanest (177 joints, no hair rig, lowest
  tris 71,927, fewest nodes 195). Big Cass is next (175 joints, same core
  skeleton, no hair rig; heaviest mesh at 90,344 tris / 57,745 verts).
  Elias is third (same core + 132-joint hair rig, 250 distinct weighted
  indices — ~2× the joints to drive). Enzo is last (same core + 285-joint
  hair rig, 462 skin joints, 409 distinct weighted indices).
- Demo pairing (per `RIGS_AND_MOVESET.md` / `bannon-modded-move-packs-moveset.md` §4):
  **Finn Bálor 2019 (attacker, best rig) vs Big Cass (receiver, next-best)**.
- Total for the 4 fighters: 15,078,128 B; 308,828 tris; 202,749 verts.

## 2. Other GLBs in the workspace (not fighters)

- `bannon-list3-work/glb/` holds **17 files**: the 4 fighters above +
  **13 weapons/props** (excluded from the fighter count, listed so the
  folder is fully accounted for): `0005_table.glb` (9,130,152 B),
  `0046_safety_cone.glb` (6,874,460 B), `4112_kendo_stick.glb` (263,172 B),
  `4124_clown_horn_icepick.glb` (50,940 B), `4125_clown_shoe.glb`
  (200,364 B), `4128_juggling_pin_crowbar.glb` (17,260 B),
  `4328_royal_rumble_chair_black.glb` (726,176 B),
  `4412_large_door.glb` (6,854,496 B), `6333_elias_guitar.glb`
  (3,223,068 B), `7962_microphone.glb` (26,588 B), `9299_casket.glb`
  (87,984 B), `9426_thumbtack.glb` (9,240 B), `9431_thumbtacks_pouch.glb`
  (42,336 B). `glb-textured/` mirrors the same 17 names.
- `bannon-weapons-glb/glb/` is weapons only (same weapon set plus
  decimated variants, e.g. `0046_safety_cone_dec.glb`,
  `4412_large_door_dec.glb`) — **excluded** per task, no fighters there.
- Other GLBs elsewhere in the workspace are arenas / rings / stages /
  octagon alternatives (`bannon-actual-arenas/glb/`,
  `bannon-rings-6-8/glb/`, `bannon-mods/octagon-alternatives/`,
  `bannon-stages-textured/`, `bannon-list5-opt/` arena/stage pieces) —
  not character models. A workspace-wide search for character-named GLBs
  outside `bannon-list3-work/glb/` found **no other fighter GLB**.

## 3. The 80-stock-GLB queue / 936-charId audit — repo only, nothing local

- The numbers come from the repo side: **936 charIds audited** (PR #358,
  2K26 full model audit wave 1, open; waves 1+2 merged to `web-upgrade`
  per `bannon-2k-art-replacement-map.md` / `bannon-hidden-systems-catalogue.md`),
  and **80 stock character GLBs to texture** (queue cited as PRs #359–#367,
  **not re-verified** — `bannon-gap-2k26.md` explicitly warns not to quote
  #359–#367 states from MEMORY; only #358/#385 were verified live by that
  lane). Repo home cited in workspace docs: `assets/models/2k26/` (~180
  character dirs + index files) in `mhvnsnt/Bannon`.
- **No stock character GLB file exists in this workspace.** The only
  character GLBs on disk are the 4 fighters in §1 (+ their textured
  copies). Named stock examples quoted in workspace docs (e.g. `iyo_sky`
  103,798 tris, `alexa_bliss_2019` 90,967, `jey_uso` 79,478, `cm_punk`
  77,044) are **repo-side figures, not local files** — do not claim them
  as in hand.
- Where the queue lives: **repo only** (`mhvnsnt/Bannon`, PRs #358–#367 /
  #385). There is no workspace copy of the queue, no stock-GLB folder,
  and no `assets/models/2k26/` checkout in `~/workspace/`.

## 4. Decoded clips now landing

### 4a. `bannon-modded-move-packs/decoded/raw/` — 136 files = 135 clip JSONs + 1 manifest

- **135 unique clip JSONs, all parse clean, all `ok: true`, all
  `finite: true` (135/135 on both flags).** 213 MB on disk.
- Frames: **74–841 per clip, 49,389 total**. Tracks: **26-track × 30,
  64-track × 25, 73-track × 80**. All 60 fps. 27 distinct motions.
- **Manifest discrepancy (measured):** `decoded/raw/manifest.json` says
  `source: all-137.clips`, `entries: 137`, `decoded: 137`, `skipped: 0` —
  but its `clips` list contains **137 entries with only 135 unique
  hashes**; the duplicates are `1145318C3C435AC2` and
  `5C87C5834969F791` (each listed twice). Unique decoded clips = **135,
  not 137**. The 2 "missing" clips are duplicate manifest entries, not
  missing files — every unique manifest hash has its JSON on disk and
  vice versa.
- This supersedes the earlier "0 of 35 decoded / `decoded/` empty" state
  in `RIGS_AND_MOVESET.md` §4 and `bannon-modded-move-packs-moveset.md`
  §2: the decode lane has since run and landed the full all-137 bank
  (135 unique clips). The moveset-creator registry
  (`MOVESET_CREATOR_MOVES.json`) still lists the moves as undecoded —
  it has **not** been re-run with `--decoded=` / `applyDecoded()` yet,
  so creator/demo wiring still gates on decode until that refresh lands.

### 4b. `bannon-modded-move-packs/decoded/raw-staged/` — 25 files = 24 clip JSONs + 1 manifest

- **24 clip JSONs, all `ok: true`, `finite: true`.** 31 MB on disk.
  Manifest: `source: staged-24.clips`, `entries: 24`, `decoded: 24`,
  `skipped: 0` — no duplicates here.
- All 24 are also present in `raw/` (overlap 24/24). The staged batch is
  the first 4 moves: Coup De Grace 2 (#54889, 5 clips), Standing Shooting
  Star Press Kamigoye (#55256, 9 clips), Stinger Splash + Butterfly
  Suplex (#55257, 4 clips), Rope Walking Coup De Grace (#40944, 6 clips).

### 4c. Coup De Grace 2 clip `45139a000` — hash `3F4D42E950B75DE4`

- Present in **both** `raw/` and `raw-staged/` (identical file,
  1,837,377 B, same content in both dirs).
- `clip_hash: 3F4D42E950B75DE4`, `motion_id: 54889` (Coup De Grace 2),
  **346 frames, 60 fps, 5.766667 s, 73 tracks, `reduced: true`,
  `used_bits: 204811`, `ok: true`, `finite: true`**, 73 bones.
- Source `.clip`: `bannon-all-animations-clips-sources/staging/dexter/
  Coup_De_Grace_2/Clip #54889 [45139a000].clip` (also in
  `bannon-fill-gaps/clips/coup-de-grace-2-dexter-54889/`).
- This is the first clip the demo (`demo.html`) can play for real once
  `applyDecoded('coup-de-grace-2', ...)` is run — Finn (attacker) doing
  Coup De Grace 2 on Big Cass (receiver).

### 4d. Chop clip 4662 — NOT in the workspace (verified)

- **No JSON file with `motion_id` 4662 exists in
  `decoded/raw/` (checked all 135 clip JSONs) or anywhere else in the
  workspace.** No file named `*4662*` / `*chop*` clip JSON exists under
  `bannon-modded-move-packs/` or `~/workspace/` (only text mentions of
  "4662" in `.md` / `.html` / manifest docs, and unrelated files).
- The chop ('Reach - Chop', motion 4662, 138 frames, 73 tracks) lives
  only in the repo (PR #353, BANNON_K26, merged) per
  `bannon-animations-plan.md` §0/§1a — its frame data is **not** a JSON
  file in this workspace. Do not claim otherwise.

## 5. Per-animation-status table

| Item | Status | Evidence |
|---|---|---|
| Modded move packs (Dexter + Golden), 35 moves / 137 `.clip` files | **Decoded — 135 unique clips landed** (manifest lists 137 entries, 2 dupes) | `decoded/raw/`: 135 clip JSONs, 135/135 `ok`, 135/135 `finite`; 27 motions; 49,389 frames |
| Staged-24 first batch (4 moves) | **Decoded — 24/24** | `decoded/raw-staged/`: 24 clip JSONs + manifest (`decoded: 24`); all also in `raw/` |
| Coup De Grace 2 clip `45139a000` / `3F4D42E950B75DE4` | **Decoded, verified** | 346f / 60 fps / 73 tracks / 5.767 s / `ok` + `finite` true; in both `raw/` and `raw-staged/` |
| Moveset creator / demo wiring | **Built, still gated** — registry not yet refreshed with `--decoded=` / `applyDecoded()` | `MOVESET_CREATOR_MOVES.json` still lists moves undecoded; `demo.html` Play stays disabled until a `decoded/<clipId>.json` is applied |
| Chop 4662 ('Reach - Chop', live attack, PR #353) | **Live in repo only — NO clip JSON in workspace** | No `motion_id` 4662 in any workspace clip JSON; no `*4662*` clip file on disk |
| 2K26 stock clips (PR #231: 169 decoded / 97 landed in repo; 4,779 of 4,829 not yet decoded) | **Repo only — none in workspace** | `bannon-animations-plan.md` §1a–1b; no `assets/moves/2k26/clips-animit/` checkout in workspace |
| 80 stock character GLBs / 936-charId audit | **Repo only (PRs #358–#367 / #385) — 0 stock GLBs on disk** | §3 above; only 4 fighter GLBs exist locally |
| 16-influence re-conversion (Cody/Punk/AJ/Flair, PR #264) | **Unverifiable from files in hand** | No such GLB in workspace; all 4 local rigs are 4-influence max |

## 6. What is NOT done / next steps

1. Refresh the creator registry with the landed decodes
   (`build_moveset_creator_moves.py --decoded=…` / `applyDecoded()`) so
   the 4 staged moves (starting with Coup De Grace 2 on Finn vs Big Cass)
   become assignable/playable instead of gated as "needs decode".
2. Live-browser visual pass on `demo.html` once a clip is applied.
3. Stock-GLB queue is repo-side work (PRs #358–#367 texture 80 stock
   GLBs; re-check #359–#367 live before citing their state).
4. Chop 4662 clip JSON still needs to be pulled from the repo (PR #353)
   if the demo is ever to play it locally.
