# Bannon "get everything wired 100%" — A1 Tier 0 + Sdb + 2K19 textures + phone_play census

**Date:** 2026-11-22, ~17:10 ET (22:10 UTC). **Lane:** A1/Sdb/textures/phone census.
**Headline correction to prior state: Tier 0 was already decoded 2026-11-20, and Sdb
was already decoded 2026-11-21. Both are on main. The real new work this lane did
was the 2K19 arena-GLB texture embed (8 GLBs, verified). The phone census is still
blocked: the hosted build is unreachable from this sandbox.**

## 1. Batch A1 Tier 0 bf02 decodes — DONE (already on main, 2026-11-20)

**Status: DONE — no decode run needed here.** The prior state ("inputs + walker lib
were VM-only") is stale as a blocker: the decode already happened on the VM and
landed in the repo.

- Walker retrieved from repo main just now to confirm: `tools/2k26-pull-tiers/jsfb-walk.js`,
  SHA `d5c50122` — matches `~/workspace/bannon-batch-A1-prep.md`.
- Decode report on main: `docs/2K26-PULL-TIERS.md` (lane `bannon-2k26-boltin/pull-tiers`,
  branch `muse/2k26-boltin-tier0`, 2026-11-20). All 8 Tier 0 inputs decoded with the
  walker; every semantic label earned by a cross-file join or value-distribution check.
- Outputs verified present on main (ref `eb352e4`):
  - `assets/creation/wwe2k26-tier0-entrance-assignments.json` — 631 entrance sets +
    606 victory + 2,080 hash registry + 304 motion-table rows + 302 trons
  - `assets/creation/wwe2k26-tier0-teams.json` — 40 teams (fetched: SHA `1fc851b9…`,
    9,329 chars, `_meta.generated 2026-11-20`)
  - `assets/matchtypes/wwe2k26-match-creator-tables.json` — 156 configs
  - `assets/modes/wwe2k26-universe-data.json` — 36 sections, 29 named shows
  - `assets/modes/wwe2k26-mygm-stars.json` — 479 stars, all named + 63 star phrases
  - Runtime brick: `tools/bricks-2k26/BANNON_2K26_TIER0.html`
- **Not re-decoded (by design, not a gap):** `CharProfileTable.jsfb` +
  `CharMoveSetDataTable.jsfb` — hashes match the movesets lane's copies exactly
  (sha256 `f7e9dcd7…` / `05e1bb17…`); outputs (14,999 records, 8,167 IDs) live in the
  VM-only `~/workspace/bannon-2k26-movesets/out/`. No copy in this workspace or the repo.
- **Not in the repo (confirmed):** no `.jsfb` file is tracked — GitHub code search for
  `extension:jsfb` returns 0 items. Raw Tier 0 inputs live only at
  `/data/2k/extracted/2k26-subsets/bakedfile02/` on the Oracle VM.
- **VM-only-and-why:** re-running the walker here is impossible, not because the
  walker is missing (it is in the repo), but because (a) the 8 raw `.jsfb` inputs are
  VM-only, and (b) the walker hard-codes
  `require('/home/hatch/workspace/bannon-2k26-clip-link/aurora/.../jsfb-append-lib')`,
  which does not exist in this workspace or the repo. **It does not need re-running:**
  the decoded compact JSONs are already on main. What remains is wiring (A1 exit
  score: values wired into bricks + playable), not decoding.
- **Exact VM run sheet (only if a re-decode is ever wanted):**
  `~/workspace/bannon-batch-A1-prep.md` — branch from `muse/web-upgrade` as
  `muse/tier0-bf02-decodes`, `node tools/2k26-pull-tiers/jsfb-walk.js <file.jsfb> <out.json>`
  per file, then `summarize.js` + `analyze-tier0.js`, land compact JSONs, PR vs
  `muse/web-upgrade`.

## 2. Sdb — DONE (decoded 2026-11-21, on main) — prior "0 decoded" is stale

**Status: DONE — strings decoded and landed.** The 12+6 Orion `.sdb` files are NOT
still encrypted-undecoded.

- Proof doc on main: `docs/2K26-SDB-DECODED.md` (lane `bannon-decrypted/sdb-hunt`,
  branch `muse/sdb-decrypted-strings`, PR #227, 2026-11-21). Decoder was **found, not
  built**: AuroraForge NT100 2.2.25 free All-Source release ships
  `sdb-container-2k26.js` (outer container layer: ChaCha20 outside RotateCryptV9_9);
  inner codec `sdb-2k26.js` is the SDBEditor 2.0.6 StringTransform.
- Verified present on main (ref `eb352e4`) just now:
  - `assets/data/wwe2k26-sdb/_manifest.json` (fetched, SHA `10b3a66b…`): 12 files,
    e.g. ARA 112,344 strings, raw SHA-256 `eae7ef07…`, decoded SHA-256 `88dd50d0…`
  - `assets/data/wwe2k26-sdb/*.strings.json` — **714,104 strings** total (6 languages ×
    main + Orion; main ENG 112,310; each Orion DB 6,679)
  - `tools/2k26-pull-tiers/sdb-container-2k26.js` (SHA `712102b9…`) +
    `sdb-2k26.js` + driver `decode-sdb.js`
- Verification recorded in the doc: container decode valid on all 12 (version 256,
  index table exact, offsets in-bounds, IDs unique); StarPhrases join **63/63**
  (e.g. charId 100 The Rock → "Finally The Rock has come back to your phone.");
  0 control-character strings; ENG decoded twice deterministically (decoded `.sdb`
  SHA-256 prefix `75f2f3f574040b2f` both times).
- **PR #385 "247 slots unmasked":** no repo evidence found that this is an Sdb decode.
  Code search for "247 slots unmasked" returns 1 unrelated hit (`src/data/model_sources.json`,
  no such text in the fragment); "unmasked" returns 26 hits, all model-variant names
  (e.g. `TITAN_unmasked` in `out/QA_AFTER.md`). Treat #385 as a name-join as stated in
  the task; it is moot now — the Sdb strings themselves are decoded via #227.
- **Remaining Sdb gaps (from the doc, not re-verified this lane):** numbered move names
  ("Spear 16", "F-5 1") are NOT in the SDB (only 49/8,516 moveset display names appear
  as exact strings); team/belt-name joins from TeamsTable/Belt tables are still open
  (hash function unknown); MatchCreator definition hashes unresolved (not FNV-1a-32).
- **VM-only-and-why:** raw `.sdb` inputs live only at
  `/data/2k/extracted/2k26-subsets/bakedfile03/Sdb/` on the VM; the decoded JSONs are
  in the repo, so no re-decode is needed here.

## 3. 2K19 textures — DONE this lane (download finished by sibling; embed done here)

### 3a. PNG download — DONE (sibling lane 01a7a77b finished it)

- Sibling lane state checked: it was **actively working at 22:06 UTC** (its staging
  server log shows `GET /render3.html?scene=bannonring` at 22:06:40; renders written
  21:58–22:06). Its scope was the 8 Bannon ring GLBs: `glb-textured/` holds 8 GLBs
  with embedded images (bannon_ring 4 images, faceclub_arena 2, …) and `renders/`
  holds 16 textured wide/close PNGs + 2 bannon-ring re-renders. **No duplication:**
  this lane did not touch `glb-textured/`, `renders/`, or the sibling's staging server.
- Download itself: **102/102 PNGs** in `~/workspace/bannon-stages-textured/textures-2k19/`
  (11 MB, 0 zero-size, all 102 pass PIL verify). `fleet_roof1_n.png` — the one that
  failed before — is present and valid (PNG 512×512, 427,831 B, fetched 22:02 UTC).
  PNG closure is exact: 102 referenced by texmap = 102 on disk, 0 missing, 0 unreferenced.
- `texmap-full.json` (62,060 B, local copy of repo `assets/reference/wwe2k19/textures/texmap.json`)
  is keyed `[glb-stem][mesh-name]` → `{map, normalMap, emissiveMap}` or
  `{procedural: screen}`; 8 stems, 775 entries, 39 procedural (yModelMovie screens).

### 3b. Embed into the 7 grey arena GLBs — DONE this lane (no embed script existed; wrote one)

- **No texmap embed script existed on disk** (searched `bannon-stages-textured/`,
  `bannon-actual-arenas/`, `bannon-rings-6-8/`, `bannon-glb/`). The only GLB-texture
  scripts are Face Club/Shinobi rebuild-from-source scripts
  (`bannon-rings-6-8/work/texture_faceclub.py`, `texture_shinobi.py`), not texmap
  embedders. So this lane wrote one:
  `~/workspace/bannon-stages-textured/embed_texmap_2k19.py`
- Join verified before embedding: GLB mesh names match texmap keys exactly; every mesh
  has its own material (0 shared-material uses, 0 multi-primitive meshes across all 8
  files) — materials edited in place, no cloning. One shared sampler (LINEAR/LINEAR,
  wrapS/wrapT REPEAT — UVs tile hugely). Images deduped by PNG filename.
- Outputs (originals untouched in `bannon-actual-arenas/glb/`):
  `~/workspace/bannon-stages-textured/glb-arena-textured/` + `embed-report.json`

| GLB | Meshes | Textured | Procedural screens (left alone) | Unmapped (PBR fallback) | Images embedded | Size |
|---|---|---|---|---|---|---|
| arstadium00029 (RAW_2K) | 216 | 216 | 0 | 0 | 16 | 7,894,348 → 9,019,664 B |
| arstadium00022 (SmackDown) | 215 | 215 | 0 | 0 | 16 | 7,893,124 → 9,018,348 B |
| arstadium00011 (WrestleMania) | 148 | 119 | 0 | 29 | 23 | 1,508,824 → 3,004,020 B |
| arentrance00105 (WM entrance) | 77 | 55 | 18 | 4 | 29 | 7,572,192 → 10,443,480 B |
| arentrance00018 (NXT entrance) | 74 | 62 | 11 | 1 | 18 | 3,005,856 → 5,030,276 B |
| arfloor00062 | 75 | 61 | 8 | 6 | 26 | 3,625,064 → 8,397,756 B |
| arceilinglight00007 | 57 | 51 | 0 | 6 | 13 | 9,874,120 → 10,489,584 B |
| arledapron05 | 4 | 2 | 2 | 0 | 2 | 58,116 → 115,872 B |
| **Total** | **866** | **781** | **39** | **46** | — | — |

- **Independent verification passed on all 8 outputs:** original BIN bytes preserved
  verbatim as a prefix; mesh/accessor counts identical; every embedded PNG decodes;
  0 unwired meshes (every mapped mesh's material carries baseColorTexture/normalTexture/
  emissiveTexture per its texmap entry).
- **Still not textured (by design / known gaps):** 46 meshes have no texmap entry
  (worst arstadium00011, 29) — they keep the PBR fallback; needs re-harvest from YOBJ
  `textures[]` lists or a flat-PBR colour. 39 yModelMovie meshes are procedural video
  screens (no static texture exists; Bannon loader already handles them). 7 meshes in
  each stadium have NaN UVs and arstadium00011 has extreme UVs — texture is embedded
  but those meshes need UV repair/colour fallback (separate step, unchanged from the
  prior record).
- **Not done: visual spot-check render.** The sibling lane owns the staging server on
  port 8905 right now; this lane did not collide with it. Next step: extend the
  sibling's shooter (or `bannon-actual-arenas/shoot.py`) to the 8 arena GLBs and
  eyeball assignments — the texmap is heuristic (fuzzy match, score ≥ 60), and the
  known-bad case class (black/white striped object on the WM mat) needs an eye check.

## 4. phone_play census — ATTEMPTED WITH ERROR (host unreachable from this sandbox)

- `curl http://132.145.194.139/bannon/BANNON_v150.html` → **000, 15.0 s timeout**;
  `curl http://132.145.194.139/` → **000, 15.0 s timeout**. Same as the prior 000.
- `browser.open` on the build URL → **failed: "Domain 132.145.194.139 is blocked by
  policy"** (not retried).
- Harness exists in the repo: `tools/harness/phone_play.cjs` (SHA `7868fab6…`, on main),
  usage `node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`.
  It is **not present locally** (no Bannon checkout in this workspace; `find` for
  `phone_play*` returns nothing; `~/workspace/bannon-2k26-boltin` does not exist).
- **Why it cannot run here:** (a) the hosted build host is unreachable from this
  sandbox (curl 000 + browser domain block), and (b) there is no local Bannon checkout
  to run the harness against. **Needs:** a run from the VM (or any host that can reach
  132.145.194.139) with a Bannon checkout: `node tools/harness/phone_play.cjs --out
  <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`, then save `report.json`.

## Per-item summary

| Item | Status |
|---|---|
| A1 Tier 0 — 8 bf02 decodes | DONE (on main since 2026-11-20; re-run not needed; raw inputs VM-only) |
| Sdb — 12+6 Orion strings | DONE (714,104 strings on main since 2026-11-21, PR #227; #385 is a name-join, moot) |
| 2K19 textures — PNG download (102) | DONE (sibling finished 22:02 UTC; fleet_roof1_n.png valid) |
| 2K19 textures — embed into 7 grey arena GLBs (+arledapron05) | DONE this lane, verified (781/866 meshes textured; 39 procedural; 46 unmapped fallback) |
| 2K19 textures — visual render spot-check | NOT DONE (sibling owns port 8905 staging; needs a render pass on the 8 arena GLBs) |
| phone_play census | ATTEMPTED WITH ERROR (host 132.145.194.139 unreachable: curl 000, browser domain blocked; no local checkout) |

## Files produced / touched this lane

- `~/workspace/bannon-stages-textured/embed_texmap_2k19.py` (new — texmap embedder)
- `~/workspace/bannon-stages-textured/glb-arena-textured/*.glb` (8 textured GLBs, new dir)
- `~/workspace/bannon-stages-textured/glb-arena-textured/embed-report.json` (new)
- `~/workspace/bannon-100-a1-sdb-textures.md` (this record)
- Not touched: sibling's `glb-textured/`, `renders/`, `.stage/` server files; originals in `bannon-actual-arenas/glb/`.
