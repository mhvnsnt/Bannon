# TRIPO / WESTERN HEART AUDIT — Bannon

**Date:** 2026-11-21/22 (EST). **Auditor:** tripo-audit lane (investigation only — no repo edits, no PRs).
**Workdir:** `~/workspace/bannon-tripo-wireup/tripo-audit/`
**Bannon branch audited:** `muse/web-upgrade` — tree fetched at head `2765971d` (PR #260 merge), re-verified at current head `b44ef25d` (PR #224 merge). Import log, all 11 `_wh` files, all Cain files unchanged between the two heads (same sizes, no new `assets/characters/` files).
**Western-heart:** `main` @ `9c3461db` (60,353 tree entries).
**Engine read:** `BANNON_v150.src.html` (83,380 lines) + `bannon_customizer.js` (1,638 lines) in `~/workspace/bannon-showcase-match/repo/` (clone at `2765971d`, read-only).

## Headline verdicts

1. **There is nothing unwired left to wire from the Tripo imports.** All 69 GLBs in `assets/characters/CHARACTER_IMPORT_LOG.md` are in `MODEL_LIBRARY` in `BANNON_v150.src.html`, and all 30 import-log characters have a `CHAR_MODEL_DEFAULTS` entry. The "URL-uploaded Tripo models" Mars remembers are already in the repo as files — they were imported 2026-11-19 from western-heart / AshLanev2 / drive-storage and wired then.
2. **All 11 `_wh` files are DUPLICATES — do NOT wire them.** The 3 Cain + 8 Vain Abel `_wh` files are rig-state/format variants of already-wired attires: same Tripo model UUID, same triangle count, same textures (byte-identical hashes), same skeleton. Verified by GLB comparison + renders (see §3).
3. **URL-loaded models do NOT live in the repo.** The `modelUrlCustom` paste-a-URL flow persists only to the user's browser: localStorage `bannonCharModels` (per-character bind) / `bannonChosenModels` (per-side choice), device file imports to IndexedDB `bannonModelsV1`, and in-game generations to Supabase table `gen_jobs`. None of these are recoverable from the repo. That is a finding, not a failure — but it means if Mars loaded a Tripo URL that was never imported as a file, the only copies are on his device (localStorage/IndexedDB) or in Supabase `gen_jobs`.
4. **Undertaker: NOT FOUND as a model anywhere.** Re-verified at current web-upgrade head + western-heart main. The only "undertaker" hits are a No Mercy face texture PNG and an unrelated C# filename. Cain's "different Undertaker versions as attires" needs a hunt/pull, not a wire-up.
5. **Western-heart still holds 308 GLBs not in Bannon and not in the import log** — mostly static counterparts, re-rigs, CDN variants and rejected characters' other files, but including genuinely new rigged humanoid candidates (Nightwolf, Zangief, Vixen, Sakura, Parvati, Torch Tripo a1/a2, Pantera extra attires, etc.). Full list in `wh-new-candidates.json`. Pulling any of them is a new import decision, not a wire-up.
6. **One check I could NOT complete from this VM:** the live contents of Supabase `gen_jobs` (the one server-side place generated Tripo URLs persist). The sandbox egress proxy blocks `supabase.co` (curl exit 52). Needs a browser check or the Oracle VM (direct internet).

## 1. Import-log Tripo/WH imports — per-character table

Source: `assets/characters/CHARACTER_IMPORT_LOG.md` (69 files, 30 characters, imported 2026-11-19). "Wired?" verified against `MODEL_LIBRARY` (222 entries, 93 charKeys) and `CHAR_MODEL_DEFAULTS` in `BANNON_v150.src.html` at `2765971d`. Every file below is a `MODEL_LIBRARY` entry; the Default column is the character's `CHAR_MODEL_DEFAULTS` pick. Rig status is from the import log unless marked "verified from GLB". 14 Tripo studio URLs are recorded in the log (listed in §6).

| Character | Tripo models found | Source | Wired? | Rig status | Action |
|---|---|---|---|---|---|
| Awa Pop | attire01, attire02 | WH `roster/awa-pop/` | Library; default = attire02 | a1 static; a2 rigged 73j Mixamo+helpers | None for wiring; a1 needs auto-rig to play (display-only) |
| Bruno | attire01, attire02 | WH `roster/bruno/attires/attire1-2/source/` | Library; default = attire02 | a1 static; a2 rigged 73j | a1 needs auto-rig to play |
| Buffalo Bill | attire01, attire02, attire03 "Ashes" | WH `roster/buffalo-bill/` | Library; default = attire03 | a1/a2 static; a3 rigged 73j | a1/a2 need auto-rig to play |
| Cain Elias | attire01–05 (+ 4 `assets/models/CAIN_ELIAS_*_repaired`, see §2) | WH attire1–2; AshLanev2 attire3–5 | Library; default = attire01 | a1 rigged 50j (verified from GLB); a2 static; a3–a5 rigged 2×52j | a2 needs auto-rig to play |
| Cornerstone | attire01 | WH `roster/ryuji-rock/` | Library + default | Rigged 73j | None |
| Cyborg Stick-Up | attire01, attire02 | drive-storage `models/CYBORG_STICKUP_1/2.glb` | Library as STICK_UP; default = attire01 | Both rigged 58j Mixamo (`mixamorig:`) | None |
| Doc Frank | attire01, attire02, attire03 | WH `roster/doc-frank/` | Library; default = attire02 | a1 rigged 178j WH body rig; a2 rigged 73j; a3 rigged 178j | None |
| Edwin J. Kennedy | attire01, attire02 | AshLanev2 `public/models/cast/` | Library; default = attire02 | a1 rigged 52j; a2 rigged 2×52j | None |
| Jager | attire01, attire02, attire03 | AshLanev2 | Library; default = attire01 | All rigged 2×52j | None |
| Kevin (the Master Soul) | attire01 | WH `roster/baek/` | Library + default | Rigged 73j | None |
| Kiko "The Ghost" Tanaka | attire01, attire02 | WH `game/assets/models/kiko-tanaka*.glb` | Library; default = attire02 | Both rigged 49j | None |
| King Tyrant | attire01–04 | WH `roster/king-tyrant/` | Library; default = attire01 | a1 rigged 50j; a2/a3/a4 static | a2–a4 need auto-rig to play |
| Kinpo | attire01, attire02 | WH `roster/kinpo/` | Library; default = attire01 | a1 rigged 49j; a2 static | a2 needs auto-rig to play |
| Kronos | attire01, attire02, attire03 | WH `roster/kronos/` | Library; default = attire01 | a1/a2 rigged 49j; a3 static | a3 needs auto-rig to play |
| Master Sensei | attire01 | AshLanev2 | Library + default | Rigged 2×52j | None |
| Michiko | attire01, attire02 | WH `roster/michiko/` | Library; default = attire01 | Both rigged 73j | None |
| Pablo | attire01, attire02 | AshLanev2 | Library; default = attire01 | a1 rigged 52j; a2 rigged 2×52j | None |
| Pantera | attire01, attire02, attire03, tail | WH `roster/pantera/` + release `leoman-restore-20261020` | Library; default = attire03 | a1 static; a2 rigged 22j WH-Canonical-22; a3 rigged 49j + 4-bone tail; tail static part | a1 needs auto-rig to play |
| Purple Rain | attire01 | WH `roster/purplerain/` | Library + default | Rigged 49j | None |
| Scimitar | attire01 | WH `roster/scimitar/attires/attire1/source/` | Library + default | Rigged 73j | None |
| Silvertongue | attire01 | WH `roster/silvertongue/` | Library + default | Rigged 73j | None |
| Skull | attire01 | WH `roster/skull/` | Library + default | Rigged 49j | None |
| Star | attire01, attire02, attire03 | WH `roster/star/` | Library; default = attire01 | a1 rigged 50j; a2/a3 static | a2/a3 need auto-rig to play |
| Tarzanian Devil | attire01 | AshLanev2 | Library + default | Rigged 2×52j | None |
| Theory | attire01–04 (+ `theory_attire01_rigged.glb`, not in log) | WH `roster/theory/` | Library; **default = `theory_attire01_rigged.glb`** (auto-rigged build, added after the import log) | a1–a4 all static; `attire01_rigged` is the rigged one | a2–a4 need auto-rig to play |
| Titan | attire01, attire02 | AshLanev2 | Library; default = attire01 | Both rigged 2×52j | None |
| Vain Abel | attire01–04 (+ 8 `_wh` duplicates, see §3) | WH `roster/vainabel/` | Library; default = attire01 | All 4 rigged 73j + helpers | None; do NOT wire the `_wh` files |
| Wreck Patterson | attire01, attire02, attire03 | AshLanev2 | Library; default = attire01 | All rigged 2×52j | None |
| Yukihyō | attire01, attire02, attire03 | WH `roster/yukihyo/` | Library; default = attire01 | All rigged 73j | None |
| Zui | attire01 | WH `roster/zui/` | Library + default | Rigged 50j | None |

Counts: 69 import-log files — 51 rigged, 18 static (17 static attires + Pantera's tail part). All 69 are `MODEL_LIBRARY` entries; static ones are labeled "(static — display only)" in their library names. All 30 characters have defaults. Two extra `assets/characters/` files are referenced by the engine but NOT in the import log: `theory/theory_attire01_rigged.glb` (Theory's default — an auto-rigged build landed after the log) and `ronye/ronye.glb` (charKey RONYE, "KANYE WEST · Default — Champion hoodie (Kanye West Add-On Ped)" — a GTA ped model, not Tripo).

## 2. Cain Elias — full inventory (9 wired entries)

`MODEL_LIBRARY` has 9 CAIN_ELIAS entries; default = `cain_elias_attire01.glb` (WH Tripo attire 1). Attire slots (`BANNON_MODEL_SOURCES`): ring1 = attire01, entrance1 = attire03, ring2 = attire04, entrance2 = attire05. attire02 (static) is library-only, not in the attire slots.

| # | File | Label in library | Rig status | How verified |
|---|---|---|---|---|
| 1 | `assets/characters/cain_elias/cain_elias_attire01.glb` (27.6 MB) | WH Tripo attire 1 — **DEFAULT** | Rigged, 50 joints, Mixamo-style names; embedded anim `CMU135_04_boxing`; 1,103,404 verts; 1.82 m | GLB downloaded + parsed (this audit); import log agrees |
| 2 | `assets/characters/cain_elias/cain_elias_attire02.glb` (21.9 MB) | WH Tripo attire 2 (static — display only) | **Static, no skeleton** — needs auto-rig | Import log (WH `attire2/model.glb`, 1.82 m) + library label |
| 3 | `assets/characters/cain_elias/cain_elias_attire03.glb` (8.5 MB) | Ring / entrance / cutscene gear | Rigged, 2 skins × 52 joints | Import log (AshLanev2 `CAIN_ELIAS_attire2.glb`) |
| 4 | `assets/characters/cain_elias/cain_elias_attire04.glb` (9.3 MB) | Snakeskin attire | Rigged, 2 skins × 52 joints | Import log (AshLanev2 `CAIN_ELIAS_attire3.glb`) |
| 5 | `assets/characters/cain_elias/cain_elias_attire05.glb` (8.8 MB) | God Within enforcer | Rigged, 2 skins × 52 joints | Import log (AshLanev2 `CAIN_ELIAS_attire4.glb`) |
| 6 | `assets/models/CAIN_ELIAS_ring_repaired.glb` (0.95 MB) | Ring/Entrance | Rigged, 58 joints, `mixamorig:` Mixamo; 13,031 verts | GLB downloaded + parsed (this audit) |
| 7 | `assets/models/CAIN_ELIAS_snakeskin_repaired.glb` (1.0 MB) | Snakeskin | Rigged, 58 joints Mixamo; 11,480 verts | GLB downloaded + parsed (this audit) |
| 8 | `assets/models/CAIN_ELIAS_godwithin_repaired.glb` (0.94 MB) | God Within | Rigged, 58 joints Mixamo; 11,997 verts | GLB downloaded + parsed (this audit) |
| 9 | `assets/models/CAIN_ELIAS_gear_repaired.glb` (0.89 MB) | Wrestling Gear (Legacy) | Rigged, 58 joints Mixamo; 11,457 verts | GLB downloaded + parsed (this audit) |

Note: the 4 `assets/models/CAIN_ELIAS_*_repaired.glb` files are low-poly (~11–13k verts) vs the Tripo attires (~1M verts) — older Drive/AshLane builds, all glTF-Transform-processed, all rigged. The 4 unrepaired originals (`CAIN_ELIAS_{ring,snakeskin,godwithin,gear}.glb`, ~0.56–0.68 MB) also exist in `assets/models/` but are NOT library entries (the repaired versions supersede them); same for the `out/` copies.

## 3. The unwired `_wh` variants — verdict: ALL DUPLICATES, do not wire

11 files, zero references anywhere in `BANNON_v150.src.html` or any repo `.js`/`.json` (grep-verified). I downloaded the 3 Cain `_wh` files + the wired attire01 + 1 Vain `_wh` file (5 files, ~113 MB total) and compared GLB JSON chunks, textures, skeletons, and renders.

### 3a. Cain comparison numbers

All four Cain files are the **same Tripo model** — node name `tripo_node_ef8dc448-eeac-4b2f-91aa-020cabbb42b0` in every file (that UUID is the Tripo model id; studio URL would be `https://studio.tripo3d.ai/3d-model/ef8dc448-eeac-4b2f-91aa-020cabbb42b0` — derived from the node name, not recorded in the log).

| | wired `attire01.glb` | `attire01_rigged_wh.glb` | `attire01_rigged_cdn_wh.glb` | `attire01_unrigged_wh.glb` |
|---|---|---|---|---|
| Size | 27,643,320 | 23,870,424 | 16,373,968 | 21,711,412 |
| Generator | glTF-Transform v4.5.1 | gltfpack 1.3 | gltfpack 0.22 | gltfpack 1.2 |
| Vertices | 1,103,404 | 992,141 | 992,387 | 992,141 |
| **Indices (triangles)** | **5,794,869** | **5,794,869** | **5,794,869** | **5,794,869** |
| Skins / joints | 1 skin / 50 joints | 1 skin / 50 joints | 1 skin / 50 joints | **none (static)** |
| Joint name set | — | identical to wired | identical to wired | n/a |
| Animations | `CMU135_04_boxing` | none | `CMU135_04_boxing` | none |
| Textures (3) | PNG 5,785,849 (sha `a4808ccb…`); JPEG 4,143,076 (`3a58f60a…`); JPEG 1,370,314 (`ec0e301a…`) | byte-identical hashes, all 3 | 2 of 3 identical; base color replaced by smaller JPEG 1,685,252 (`94243b31…`, CDN downscale) | byte-identical hashes, all 3 |
| Height | 1.82 m (log; render bbox 1.819 m) | 1.819 m (render bbox) | same model, not separately measured | 0.98 m (Tripo unit-box, unscaled) |

Reading the numbers: **identical triangle counts + identical texture hashes + identical joint sets + identical Tripo node UUID = the same model in four packagings.** The vertex-count differences (1,103,404 vs 992,141) are vertex splitting from different quantize/pack pipelines (glTF-Transform vs gltfpack), not different geometry — the triangle count is what proves the mesh is the same. The `cdn` variant additionally downscales the base-color texture (5.8 MB PNG → 1.7 MB JPEG).

WH provenance by exact size match: `unrigged_wh` (21,711,412) = WH `roster/cain-elias/attires/attire1/model.glb`; `rigged_cdn_wh` (16,373,968) = WH `roster/cain-elias/attires/attire1/model-rigged-cdn.glb`; wired attire01 (27,643,320) = WH `roster/cain-elias/attires/attire1/model-rigged.glb`. `rigged_wh` (23,870,424) has **no size match anywhere in WH** — a gltfpack 1.3 re-export of unknown provenance (likely produced during the Bannon import process or from a WH CDN/release; git history in the available clone is squashed to the merge commit, so no commit trail).

### 3b. Vain Abel — pattern verified without bulk download

The Vain `_wh` files follow the identical pattern, confirmed three ways without downloading all 8:
- **Exact size matches:** wired `vain_abel_attire01–04.glb` (30,311,780 / 29,040,164 / 28,976,316 / 29,969,268) = WH `roster/vainabel/attires/attire1–4/model-rigged.glb` byte-for-byte sizes; `*_unrigged_wh.glb` (20,967,888 / 19,846,172 / 19,614,052 / 20,336,888) = WH `.../model.glb` sizes. So unrigged_wh = WH static source of the already-wired rigged build.
- **One downloaded sample:** `vain_abel_attire01_rigged_wh.glb` (23,532,164) parsed: gltfpack 1.3 (same generator as Cain's rigged_wh), 73 joints with `LeftBreast`/`RightBreast`/`*HandPalm*` helpers — exactly the skeleton the import log records for the wired attire01 — Tripo node `tripo_node_be70c31c-5381-49f8-9456-c62a4c8dffaa`, no animations (wired has `CMU135_04_boxing`), 1,011,387 verts / 5,894,619 indices.
- **No WH size match** for any of the 4 Vain `rigged_wh` files either (same as Cain) — same unexplained re-export, same model family.

### 3c. Verdicts

| File | Verdict | Reason |
|---|---|---|
| `cain_elias_attire01_rigged_wh.glb` | **DUPLICATE — do not wire** | Same Tripo model as wired attire01 (same UUID, triangles, textures, joints); only difference is gltfpack packing + no embedded animation |
| `cain_elias_attire01_rigged_cdn_wh.glb` | **DUPLICATE — do not wire** | Same model, CDN build with downscaled base-color texture; strictly worse quality than wired |
| `cain_elias_attire01_unrigged_wh.glb` | **DUPLICATE — do not wire** | Same model, unrigged static export; the rigged version is already wired |
| `vain_abel_attire01–04_rigged_wh.glb` (4 files) | **DUPLICATE — do not wire** | Same pattern as Cain rigged_wh (verified on attire01 sample + size pattern on all 4) |
| `vain_abel_attire01–04_unrigged_wh.glb` (4 files) | **DUPLICATE — do not wire** | WH static sources of the already-wired rigged attires (exact size match) |

These 11 files (233,353,280 bytes ≈ 233 MB in the repo) are redundant copies. Whether to delete them is the parent's call — I make no deletion recommendation here; they are harmless sitting unwired, and deleting needs the repo's no-data-loss process.

### 3d. Renders (looked at by the auditor)

Blender 4.0.2 (meshopt files decompressed first with gltf-transform CLI — Blender 4.0 cannot read `EXT_meshopt_compression`). Rest pose, textured, Workbench renderer:

- `renders/cain_wired_attire01_front.png` — first pass (grey clay, boxing-stride pose from the embedded clip's frame 0).
- `renders/cain_rigged_wh_front.png` — first pass (grey clay, neutral stance, side view).
- `renders/cain_wired_attire01_front_tex.png` — **textured front view, rest pose**: black leather vest, tattooed arms/chest, bandana, sunglasses, long grey hair, black leather pants, boots. 1.819 m.
- `renders/cain_rigged_wh_front_tex.png` — **textured view, rest pose**: same character, same bandana/sunglasses/hair/tattoos/vest/pants/boots with the same diamond thigh stitching — but framed in **side profile**, not front (my toe-direction auto-rotation math was wrong on this file; the re-render with corrected math was OOM-killed by VM memory pressure from concurrent lanes, exit 137, and was not retried).

What I saw: the same character in both textured renders — same attire details down to the thigh stitching and studded wristbands. The visual identity confirms the byte-level verdict; the framing differs (front vs side) and is a render artifact, not a model difference. Both files measure 1.819 m in the render bbox with the same mesh name.

## 4. URL mechanism — where URL-loaded models persist

Read `BANNON_v150.src.html` (Model Lab UI ~line 3341, `loadFighterModel` ~line 18618, persistence ~lines 17811/18221/18421) + `bannon_customizer.js` in full. There are **four** persistence paths, and **none of them is the repo**:

1. **Paste-a-URL (`modelUrlCustom`, line 3341).** The LOAD THIS URL button (line 20111) just calls `loadFighterModel(side, url)` — it loads the model for the current side **and persists nothing by itself**. Persistence happens only if the user then binds it to the character (`assignCurrentModelToChar` → `assignCharModel`, line 18421) → **localStorage `bannonCharModels`** (`{CHARKEY: {url, name}}`), or picks it per-side (`applyModelChoice`, line 18428) → **localStorage `bannonChosenModels`** (`{p1/p2: {url, name}}`). Both are browser-local: they live on the device/browser Mars used, survive sessions on that device, and are invisible to the repo.
2. **Device file import** (`.glb/.gltf/.fbx` picker, same panel): the file bytes are saved to **IndexedDB database `bannonModelsV1`, store `models`** (BLIB, line 21863) and registered into `MODEL_LIBRARY` at runtime as `idb:<name>` URLs. Also device-local; `loadFighterModel` has an `idb:` branch (no network). If Mars imported Tripo GLBs from his device, this is where they live — on his device only.
3. **In-game generation (MODEL FORGE panel, ~line 41517).** The daemon-side `CharacterModelGen.ts` (Tripo/Meshy/self providers; Tripo API `https://api.tripo3d.ai/v2/openapi`, key `TRIPO_API_KEY`) holds jobs **in memory only** (`private jobs = new Map` — a daemon restart loses them). The self-hosted path (`gen_selfhosted_server.mjs`) writes rows to **Supabase table `gen_jobs`** (schema in `gen_jobs.sql`: `prompt, image_url, character_key, status, progress, glb_url, error, created_at`; a Colab/Kaggle Hunyuan3D notebook polls `queued` rows, generates the GLB, uploads it to Supabase Storage bucket `assets` (public)). The game's Forge panel reads succeeded rows via `libraryFromSupabase()` (line 41571) and binds them via `assignCharModel` → localStorage. **Supabase `gen_jobs` is the one server-side place generated-model URLs persist — and the one place I could not check live** (see §7).
4. **Customizer builds** (`bannon_customizer.js`): per-fighter builds in **localStorage `bannon:customizer:builds`** (+ `bannon:customizer:builds:backup`) — morphs, accessories, colors. Builds do **not** store a model URL; the customizer resolves the model from `CHAR_MODEL_DEFAULTS` (`modelUrlFor`, line 1291). The customizer has no URL input of its own.

Also: **zero `tripo3d.ai` references in the engine** (`BANNON_v150.src.html` and `bannon_customizer.js` both grep 0). The only Tripo URLs in the repo are the 14 studio URLs in the import log (§6) and the Tripo API base URL in `CharacterModelGen.ts`. No registry file of URL models exists in the repo. The `embedded:` URL scheme in `loadFighterModel` (base64 GLBs baked into the HTML via `FIGHTER_GLB_B64`) is a fifth load path, but `FIGHTER_GLB_B64` is never defined in `BANNON_v150.src.html` (only 2 guarded references) — no model of any kind is embedded that way.

**Bottom line for the parent:** if Mars's "2–3 Tripo models uploaded via URL" were loaded through the Model Lab and never imported as files, they survive only in (a) his browser's localStorage (`bannonCharModels` / `bannonChosenModels`), (b) his browser's IndexedDB (`bannonModelsV1`), or (c) Supabase `gen_jobs` if they went through the Forge. (a) and (b) need his device/browser to recover; (c) needs the Supabase check in §7. Everything already imported as a file is wired (§1).

## 5. Western-heart check

WH `main` @ `9c3461db`: 7,100 GLBs total — `teardown/` 4,505 (Tekken teardown data, not characters), `customization/` 1,980 (parts), `roster/` 305, `game/` 227, `lab/` 42 (Tekken 3 `t3_*` models + Pantera/Bannon-mask sources), `arenas/` 18, `anims/` 12 (Cape Jones clips), `assets/` 10 (Quaternius hair/eyebrows + 2 Zui reworks). Character comparison covered `roster/` + `game/assets/models/` (450 files).

**Basename comparison is useless here** (WH uses generic names — `model.glb`, `model-rigged.glb` — that Bannon renames on import), so I compared by **exact file size + the import log**: 80 of the 450 WH roster/game GLBs size-match a file in Bannon; 370 do not. Of the 370: 61 are import-log **rejected** (FANTASY/SKIP verdicts — Burger, Chordz, Demonio, Diablo, Dio, Gyou, Thor, Zen, etc.), 1 is in the log with a changed size (Pantera leomon, animations stripped on import), and **308 are not in the import log at all** (full list with sizes: `wh-new-candidates.json`).

Most of the 308 are variants of things Bannon already has (static `model.glb` counterparts of imported rigged builds, `model-rerig`, `-render`, `-cdn` variants, rejected characters' other attires, 72 small `street-reign/charNNN.glb` files at 0.1–2.4 MB, ~0.4–0.7 MB `bf-*` and `game/assets/models` proxy builds). The genuinely new, full-size, rigged, humanoid candidates worth a pull decision (not verified by render — sizes/names only):

| WH path | Size | Note |
|---|---|---|
| `roster/nightwolf/attires/attire1/model-rigged.glb` | 27.4 MB | Rigged, never reviewed |
| `roster/vixen/attires/attire1/model-rigged.glb` | 14.0 MB | Rigged, never reviewed (+ noplane 37.3 MB variant) |
| `roster/sakura/attires/attire1/model-rigged.glb` | 17.7 MB | Rigged, never reviewed |
| `roster/parvati/attires/attire1/model-rigged.glb` | 40.3 MB | Rigged, never reviewed |
| `roster/zangief/attires/attire1/model-rigged.glb` | 9.6 MB | Rigged, never reviewed |
| `roster/kuma/attires/attire1/source/gashadokuro-a1-rigged.glb` | 36.9 MB | Rigged, never reviewed |
| `game/assets/models/torch-tripo-a1.glb` / `torch-tripo-a2.glb` | 28.3 / 27.1 MB | Tripo-named, never reviewed (only Torch A3 bald eagle was rejected) |
| `game/assets/models/jin.glb` | 25.2 MB | Never reviewed |
| `game/assets/models/lili.glb` + `roster/lili/attires/noir-gala/lili-noir-gala.glb` | 19.6 / 18.6 MB | Never reviewed |
| `game/assets/models/n3g4tiv0.glb` | 26.4 MB | Never reviewed |
| `game/assets/models/kai-body.glb` / `tou-body.glb` | 24.5 / 46.5 MB | Never reviewed |
| `game/assets/models/saku-ra-main.glb` | 21.9 MB | Never reviewed |
| `game/assets/models/zui_alt1.glb` + `roster/zui/attires/attire2/model.glb` | 22.1 / 21.4 MB | Extra Zui attires (Zui a1 is wired) |
| `roster/pantera/attires/crimson-rage/pantera-attire5-crimson.glb` | 14.0 MB | Extra Pantera attire (3 wired) |
| `roster/pantera/attires/snow-leopard/pantera-snow-leopard.glb` | 7.1 MB | Extra Pantera attire |
| `roster/pantera/attires/p2-wired/pantera-attire4-p2.glb` | 13.9 MB | Extra Pantera attire |
| `roster/pantera/attires/classic/pantera-classic.glb` | 7.3 MB | Extra Pantera attire |
| `roster/silvertongue/attires/spy-debut/silvertongue-spy-debut.glb` | 14.3 MB | Extra Silvertongue attire (a1 wired) |
| `roster/mina-ashido/`, `roster/miruko/`, `roster/tsuyu-asui/`, `roster/rahkasa/` (rigged builds) | 9.4–15.6 MB | Anime characters, rigged, never reviewed |
| `roster/iori/attires/attire1/model.glb` | 11.7 MB | Static, never reviewed |
| `roster/madelyn/attires/attire1/model.glb` | 3.6 MB | Static, never reviewed |

Also notable: WH `roster/props/stage-accessories/tripo_demo_model.glb` (8.6 MB) and the `lab/` Tripo-adjacent files (`lab/source_assets/original/pantera_leoman_original.glb`, 23.6 MB — the Pantera original; `bannon_mask_original.glb`, 23.3 MB).

## 6. Tripo source URLs recorded in the repo

14 studio URLs in `CHARACTER_IMPORT_LOG.md` (the only Tripo model URLs recorded anywhere in-repo):

| Character / attire | Tripo URL | Owner (per log) |
|---|---|---|
| Vain Abel attire01 | https://studio.tripo3d.ai/3d-model/f7e90de8-5292-41ab-a7f0-93cd230a7b60 | eqqq57218 |
| Yukihyō attire01 | https://studio.tripo3d.ai/3d-model/f17a5a1c-68e3-4505-81d5-9895d8e1e40b | — |
| Yukihyō attire02 | https://studio.tripo3d.ai/3d-model/fc662034-ef57-4614-af5d-c6daa21c54c1 | — |
| Yukihyō attire03 | https://studio.tripo3d.ai/3d-model/7086f634-f413-41bf-9d6a-af0e7b8020dc | — |
| Buffalo Bill attire01 | https://studio.tripo3d.ai/3d-model/2ddac006-75c0-4bea-8acd-9765e08da1cf | marz6kdabest |
| Buffalo Bill attire02 | https://studio.tripo3d.ai/3d-model/8d436c0a-1711-4cf5-a8c8-d776fdd53575 | marz6kdabest |
| Buffalo Bill attire03 | https://studio.tripo3d.ai/3d-model/fdf96397-3eee-4e00-888b-90426726c793 | tyneshiahall19 |
| Theory attire01 | https://studio.tripo3d.ai/3d-model/8ae9a0a4-373f-4d74-a671-3eb11ad2b393 | marz6kdabest |
| Theory attire02 | https://studio.tripo3d.ai/3d-model/b943cd9c-59f1-4017-a0c2-f106666e26b7 | marz6kdabest |
| Theory attire03 | https://studio.tripo3d.ai/3d-model/4fcc30c3-16b8-4828-8372-74880d63eeb1 | tzflo312 |
| Theory attire04 | https://studio.tripo3d.ai/3d-model/30a01989-2954-4de8-a764-324f2a7a53be | eqqq57218 |
| Bruno attire01 | https://studio.tripo3d.ai/3d-model/b3f9dfb0-2027-4520-aa1f-930fbc6c0c81 | — |
| Bruno attire02 | https://studio.tripo3d.ai/3d-model/73bce9d1-d373-4855-af02-862c5f341de7 | — |
| Scimitar attire01 | https://studio.tripo3d.ai/3d-model/a3e76dd5-d471-4d0c-bf42-75e81c2ba2a3 | — |

Derived (not in the log — from GLB node names in this audit): Cain attire01 Tripo id `ef8dc448-eeac-4b2f-91aa-020cabbb42b0`; Vain Abel attire01 Tripo id `be70c31c-5381-49f8-9456-c62a4c8dffaa`. These two studio URLs were NOT verified live (no Tripo fetch attempted).

## 7. What I could NOT find — with everywhere checked

- **Undertaker model — NOT FOUND.** Checked: full Bannon `muse/web-upgrade` tree at `2765971d` AND at current head `b44ef25d` (29,791 / 29,848 entries, case-insensitive `undertaker`/`taker` substring over all paths); full western-heart `main` tree (60,353 entries, same search); the import log (Undertaker appears only as a height reference for Cain: "2.03 (Undertaker reference in WH canon)"). Only hits anywhere: `customization/parts/no-mercy/faces/Face_Male_03_Undertaker_1D76.png` (1,149-byte No Mercy face texture part, present in both repos) and `docs/research/vm-sweep-2026-11-21/s4tools/decompiled/GB.Game.Health/CollisionDamageTaker.cs` (unrelated C# filename). No Undertaker GLB, FBX, or model of any kind. Cain's "different Undertaker versions as attires" needs a hunt/pull (2K mods or a fresh Tripo generation), not a wire-up. Note the import log's Cain target height (2.03 m) is explicitly "Undertaker reference in WH canon" — the reference is a height number, not a model.
- **Any unwired Tripo model in Bannon — NONE.** Every `assets/characters/*.glb` (69 log files + `theory_attire01_rigged.glb` + `ronye/ronye.glb`) is referenced in `BANNON_v150.src.html`; the only unreferenced character GLBs are the 11 `_wh` duplicates (§3) and the superseded unrepaired `CAIN_ELIAS_*.glb` originals + `out/` copies.
- **Any Tripo URL in the engine — NONE.** `git grep tripo3d.ai` over the whole Bannon clone: only `CHARACTER_IMPORT_LOG.md` (14 URLs) and `CharacterModelGen.ts` (API base URL, not a model URL).
- **Live Supabase `gen_jobs` contents — NOT CHECKED (blocked from this VM).** The Forge panel reads `https://knwijcermhpzkkpuqrxw.supabase.co/rest/v1/gen_jobs?status=eq.succeeded&select=character_key,glb_url,prompt` with the publishable key embedded in `BANNON_v150.src.html` (line 41518). Two curl attempts from this VM failed identically (HTTP 000, curl exit 52 empty reply — the sandbox egress proxy blocks supabase.co, same class of block as Steam). The schema (`gen_jobs.sql`) and writer (`gen_selfhosted_server.mjs`) are confirmed from the repo; the live rows are not. **Recommended follow-up:** run the Forge panel's exact query from the Oracle VM (direct internet) or a live browser session, and list every succeeded row's `character_key` + `glb_url` — that is the only remaining place a URL-uploaded/generated Tripo model could be hiding server-side.
- **`_wh` rigged-variant provenance — UNRESOLVED.** The 5 `rigged_wh` files (Cain 1, Vain 4) are gltfpack 1.3 re-exports with no size match anywhere in WH and no commit trail (available clone history is squashed). They are proven duplicates of wired models, so provenance doesn't change the verdict — recorded here for completeness.
- **WH `teardown/` (4,505 GLBs) and `customization/` (1,980 GLBs)** were counted, not individually compared — they are Tekken teardown data and customization parts, not Tripo character models, and outside this audit's scope. WH releases (e.g. `leoman-restore-20261020`, cited in the log) were not enumerated; the log already covers the one file pulled from a release.

## 8. Recommended actions (for the parent — no edits made by this lane)

1. **Wire-up: nothing to do.** Every Tripo import is wired; the `_wh` files must NOT be wired (duplicates). If the parent wants the 233 MB back, deleting the 11 `_wh` files is safe for the game (zero references) but should go through the normal no-data-loss process — I did not delete anything.
2. **Static attires (17):** the real remaining Tripo work is auto-rigging the static display-only attires (Awa a1, Bruno a1, Buffalo a1/a2, Cain a2, King Tyrant a2–a4, Kinpo a2, Kronos a3, Pantera a1, Star a2/a3, Theory a2–a4) so they can fight, following whatever produced `theory_attire01_rigged.glb` (the one auto-rigged build already in, and Theory's default).
3. **Undertaker:** hunt/pull, not wire-up (see §7).
4. **Supabase `gen_jobs` live check** (see §7) — the one unchecked server-side store.
5. **WH new candidates (§5):** pull decision for the parent — the rigged humanoid list is the shortlist; the full 308-file list is in `wh-new-candidates.json`. Note the import log's FANTASY rejections still stand for the 61 rejected files; the 308 are the unreviewed remainder.
6. **Mars's device:** if he believes specific URL-loaded Tripo models are missing from the game, the recovery path is his browser's localStorage (`bannonCharModels`, `bannonChosenModels`) and IndexedDB (`bannonModelsV1`) — those cannot be read from here.

## Evidence files in this workdir

- `TRIPO_AUDIT.md` — this report.
- `CHARACTER_IMPORT_LOG.md` — import log fetched from `muse/web-upgrade` HEAD via GitHub API.
- `bannon-tree.json` / `bannon-tree-new.json` — full recursive trees at `2765971d` / `b44ef25d`.
- `wh-tree.json` — full recursive WH `main` tree at `9c3461db`.
- `wh-new-candidates.json` — 308 WH GLBs not in Bannon and not in the import log (path + size).
- `wh-not-in-bannon.json` — 448 WH roster/game GLBs not matching by basename (superseded by the size analysis; kept for the record).
- `wh-inlog-sizediff.json` — the 1 in-log file whose WH size differs (Pantera leomon).
- `import-log-parsed.json` — the 69 import-log rows parsed to JSON.
- `wiring.json` — `MODEL_LIBRARY` assets/characters entries + `CHAR_MODEL_DEFAULTS` pairs extracted from `BANNON_v150.src.html`.
- `glb/` — the 5 downloaded GLBs (4 Cain + 1 Vain `_wh` sample) + 4 `glb/cain_models/` repaired Cain GLBs, with `.meta.json` structural dumps for the 4 Cain files. SHA-256 (first 12 hex): wired attire01 `59834d0e0c2c`, rigged_cdn_wh `f669e371e1d0`, rigged_wh `856bbd38a0b6`, unrigged_wh `1ebc6f62a2a2`.
- `renders/` — `cain_wired_attire01_front.png`, `cain_rigged_wh_front.png` (grey-clay first pass), `cain_wired_attire01_front_tex.png`, `cain_rigged_wh_front_tex.png` (textured, rest pose), render logs, plus `render_front*.py` scripts. Decompressed meshopt intermediates were deleted to save disk.
