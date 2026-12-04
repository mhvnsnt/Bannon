# Bannon 2K26 extraction / decode batch — Lane 2 (retry)

**Date:** 2026-11-23 (Sun, ~01:00–02:00 ET). **Lane:** 2 (retry — first attempt lost to a
runtime restart drain, no result delivered). **Scope:** inventory what was already
extracted/decoded, then extract/decode the next biggest batches doable in this sandbox
(no VM first). **Do NOT re-run:** Tier 0, Sdb (both done — inventoried only, counts
re-verified where cheap).

## 0. Inventory — already extracted / decoded (pre-existing, verified this lane)

| Source | Count (this lane's recount) | Where | Status |
|---|---|---|---|
| Tier 0 bf02 (8 files) | 8 JSONs: teams 40; entrance_sets 631 / victory 606 / hash_registry 2,080; match-creator configs 156; UniverseData shows 29, sections 24+13 nested; MyGM stars 479 / star_phrases 63; Tier2/3 tables (tag_finishers 31, gameplay_group 74 sections) | Repo main (blob SHAs in `bannon-missing-tier0-sdb.md`); staging copies in `bannon-tier0-landing-pack/data/` (424 KB) | Decoded 2026-11-20, in repo, **not wired/deployed** (brick not appended; live probe 404). Do not re-run. |
| Sdb (12 + 6 Orion) | **714,104 strings** = 674,030 main + 40,074 Orion (6×6,679). ENG file: 112,310 keys, 6,722,786 chars, 8,548,195 B in repo; workspace copy `bannon-cas-sdb-eng.json` sha256 `49b46193e93a…` **matches repo/live exactly** (recomputed this lane) | Repo `assets/data/wwe2k26-sdb/` (PR #227, merged 2026-11-21); workspace copy `bannon-cas-sdb-eng.json` | Decoded, wired, live-served. Do not re-run. |
| UniverseData / MatchCreatorTables | Same as Tier 0 rows above (UniverseData 216,041 chars repo; MatchCreatorTables 6,803 B staging) | See Tier 0 | Done. Do not re-run. |
| 2K26 clips landed | **97 clips** (99 dir entries = 97 + `clips-manifest.json` + `decode-report.json`, 71,130,093 B) in repo `assets/moves/2k26/clips-animit/`; 169 AnimIT-full decoded (97 landed + 72 decoded-but-unlanded, lane workdir) | Repo only (counts from `bannon-all-clips-100/inventory.md`, verified live 2026-11-22) | Done. Do not re-run. |
| Mod clips | **135 unique clip JSONs** (+ `clips-manifest.json`, 137 rows), 146,488,116 B, in `bannon-modded-move-packs/decoded/` (138 dir entries incl. `raw/` + `raw-staged/`); raw verification 135/135 PASS, worst \|q\|−1 3.331e-16; landed q-norm worst 9.155e-07 after 6dp rounding | `bannon-modded-move-packs/` | Done, verified (`bannon-all-clips-100/mod-verify-land.md`). Do not re-run. |
| MotionArea banks (pre-existing) | **960 unique clips** (974 manifest entries; 14 shared-hash dup entries in raw-26000): raw-26000 = 769 entries / 755 files; raw-40900 = 205 entries / 205 files; 1.5 GB JSON | `bannon-2k26-extract-batch/motionarea/raw-26000|raw-40900/` + source banks `scratch/ma-banks/*.clips` (24 MB + 6.3 MB) | Decoded before this lane. **Verification this lane:** sampled 12 files (6/bank, seeded), all PASS (ok/finite/hash/frames/tracks/q-norm), worst \|q\|−1 **3.331e-16**, 4,213 frames checked. Full `verify_motionarea.py` timed out at 110 s foreground; background run produced no report file (process gone, no report on disk) — sampled verify is the evidence that stands. A parallel lane's `verify_motionarea_fast.py` is also running (not this lane's). |
| .jsfb (pre-existing) | **90/90 decoded**, 0 errors, 775 strings, 360,483 B; identifiers Tabl/Prop/Effe/Conf/Scen/Scre/Post/Game/Pres/Part/Sett; coverage median 67.9%, min 3.2% (schema-less walker), 40 files <50% | `bannon-2k26-extract-batch/jsfb/` → `jsfb-decoded/` + `manifest.json` | Done. Categories: CaeAdvanced 28, CutsceneAssembly 7, LightShow 21, PropConfig 20, Particle 5, PropsSet/Positions 4, lightObjects 3, nameplate 1, whitelist 1. |
| Weapons .mcd→GLB (pre-existing) | **13 distinct** weapons → 28 GLB files incl. `_tex`/`_dec` variants, 20,543,216 B; 64 WebPs already converted (47 distinct md5) | `bannon-weapons-glb/glb/` + `webp/` (+ `INVENTORY.md`) | Done 2026-11-22. Textures embedded into `_tex.glb` 2026-11-23 (`bannon-fix-sweep-100/embed_weapon_textures.py`). |

## 1. What this lane extracted / decoded (new)

### 1a. Mega-batch .rar extraction — 4 files, 1.67 GB compressed → 2.4 GB, 3,467 files

`7z` **fails** on these RAR5 files (`ERROR: Unsupported Method`, 59 zero-byte files).
`bsdtar` extracts them correctly (verified: 0 zero-byte files, sizes match archive listing).
Landed in `bannon-2k26-extract-batch/mega-rars/`.

| RAR | Size | Contents extracted |
|---|---|---|
| `2K26 Lightsaber Pack.rar` | 14 MB | 61 files: 3 .mcd, 43 .dds/.DDS, 3 .jsfb, 3 .json, 3 .hkt, 2 .png |
| `` `GOO'S PATCH - PWM Site Release.rar `` | 318 MB | 2,441 files: 841 .clip, 174 .move, 43 .clips banks, 10 .mcd (attires), 1,349 .json, 18 .adefs, 2 .pck, 2 .jsfb |
| `A Pimp Named Moves Pack - 10-28 update compatible.rar` (inner: `` `PORTS PACK - PUBLIC - 10-29 UPDATE ``) | 426 MB | 952 files: 391 .clip, 80 .move, 61 .clips banks, 10 .mcd (attires), 375 .json, 18 .adefs, 2 .wem, 2 .pck, 4 .cmd, 4 .ps1, 1 .ini, 2 .jsfb |
| `CleanSuds - 7.rar` | 914 MB | 13 files: `CleanSuds.cak` 1.2 GB (sha256 `0f9d6a90…46c62`), 4 `.propmaps` (136–160 B, binary), 7 `.arenaprofile` (343–526 B, CSV text — decoded to `mega-rars/arenaprofiles.json`: 6 STARDOM + 1 NXT Spring Breakin' Beach) |

### 1b. .clips clip banks — check + decode (the big batch)

Tool: vendored AnimIT K26 `K26Decode`, binary sha256 verified `08ed1272c8b2…47dda2`
before every run (matches 2026-11-22 approved build); `.NET 8.0.428` at `~/.dotnet`
(`DOTNET_ROOT` required). **`/tmp` is 100% full** (another lane's `/tmp/rartest`,
492 MB — not touched); K26Decode check JSONs must go to workspace scratch, not /tmp.

- **78 distinct banks** (104 files, 26 dup copies by sha256), 676,505,032 B total.
- `--clipbankcheck`: **78/78 ok, exactBitConsumption true on all, 25,454 entries,
  7,735,414 samples.** First pass had 31 false failures (all `/tmp` ENOSPC); retried
  with workspace scratch, all fixed. One bank is empty (`MotionArea_30000_31000.clips`,
  32 B, 0 entries).
- `--decodebank` → `motionarea-mega/decoded/<clip_hash>.json`, deduped by clip_hash
  against all previously landed clips (960 MotionArea + 135 mod = 1,009 unique hashes).
  Per-clip verify: ok/finite, hash==filename, frames/tracks, bone t/q lengths, all
  finite, |q|−1 ≤ 1e-6. Banks with same name but different sha are different cuts of
  the same range (e.g. three distinct `MotionArea_26000_26500` banks) — dedupe is by
  content sha + clip_hash, never by name. Intra-bank duplicate entries are real
  (verified by parsing bank tables: e.g. `MotionArea_10330_10900` 22 entries / 12
  distinct hashes) — one JSON file per unique hash is correct, not a loss.
- **Progress at report time: see §4 (run still in progress — resumable).**

### 1c. .mcd → GLB — 25 new GLBs (this lane), all verified

Tool: `bannon-100-mcd-props/tools/mcd2glb_dup.py` (repo tool + same-file-dup fix;
repo tool untouched). Verify: `bannon-2k26-extract-batch/verify_glb.py` (glTF magic,
declared length == actual, JSON parses, mesh/vert/tri totals, skin joints, accessor
bounds finite) — **25/25 OK**. Manifest + sha256: `bannon-2k26-extract-batch/glb/manifest.json`.
Totals: **1,056,165 verts, 1,387,723 tris, 74,909,732 B.**

| Group | GLBs | Notes |
|---|---|---|
| Characters (baseModel + Attire) | 4: Elias (19 meshes, 48,590v, 72,333t, 310 joints), Enzo Amore (21, 50,640v, 80,110t, 462j), Big Cass (14, 57,745v, 90,344t, 175j), Finn Bálor (17, 50,134v, 71,927t, 177j) | Mesh bounds sanity: feet Y≈0, height 1.97–2.02 m. Source: `bannon-list3-work/mcd-stage/` ports. |
| Weapon variants (unconverted distinct .mcd) | 8: 0005 table w/ legos (153,523v, 89,142t), 0005 Jumbo table (125,926v, 177,330t), 4412 door Jumbo (87,130v, 137,631t), 4412 Halloween (24,250v, 37,932t), 4412 RWS (136,186v, 203,493t), 6333 Jumbo guitar (16,503v, 26,586t), 6333 Golden copy (16,503v, 26,586t — 12 B larger than Jumbo, same geometry), 4128 crowbar copy (258v, 272t — identical totals to converted 4128, different source bytes) | Distinct .mcd in workspace = 31 sha (49 files); 13 were already converted; these 8 are the remaining weapon variants. |
| Lightsabers | 3: 4133 (4,966v, 5,084t), 3010 Darth Maul (773v, 728t), 0095 Kylo Ren (4,620v, 5,379t) | From the extracted Lightsaber Pack rar. |
| Attires (Goo/Pimp packs, attire-only — no baseModel in packs) | 10: 109 Hollywood Hogan, 123 Rey Mysterio, 1506 Flammer, 210 Undertaker, 246 Mankind, 312 CM Punk, 337 Vader, 343 Brock Lesnar, 927 Raquel Rodriguez, 958 Hulk Hogan (17,045–37,627v each, 175–346 joints) | Goo and Pimp copies byte-identical (10 distinct sha ×2). Single-file conversion works; each GLB carries its own skeleton. |

### 1d. .dds → WebP — 117/117 distinct, 0 failures

Sources: `bannon-list3-work/mcd-stage/` (157 distinct md5) + mega-batch Logo props
(7 distinct md5). Skipped 47 md5 already in `bannon-weapons-glb/webp/`. Method: PIL
10.2 DDS decode, color q90 / normal lossless (same as prior lane); **22 BC7 files
(DXGI 72/78 — all Enzo Amore 20 + Big Cass 2 character textures) fail in PIL and were
converted via ffmpeg 8.1.2 BC7 decode → WebP** (verified: PIL open, WEBP, size match).
Landed: `bannon-2k26-extract-batch/webp/` (117 files) + `manifest.json`
(189,291,704 dds B → 24,860,930 webp B). Note: `/tmp` filled mid-run (see §3) — the
one retry that hit ENOSPC was re-run with workspace scratch and succeeded.

### 1e. .jsfb — 7 new files decoded (schema-less walker, same as prior batch)

- Lightsaber PropConfigs (3): `Conf`, 76.8–85.3% coverage, 13 strings total.
  0095 and 4129 PropConfig are byte-identical (sha256 `1ad6b5ee…`).
- GameplayGroup (Goo + Ports, 2 distinct sha): `GpGr`, 98.2% / 99.1% coverage, 43 strings each.
- CAMMoveData (Goo + Ports, 2 distinct sha): `CMov`, **2.1% coverage only** — 3.9 MB
  files, mostly binary tables the schema-less walker cannot traverse. Structurally
  decoded, not usable as data without the schema / VM decode.
- Landed: `bannon-2k26-extract-batch/jsfb-decoded/lightsaber__*.json` +
  `manifest-lightsaber.json`, `goo__*.json` / `ports__*.json` + `manifest-megapacks.json`.
  Original 90-file `manifest.json` untouched.
- **Zero** references to GhostWriter / GameTypeData / MusicList / MyStats / subtitles
  inside any decoded .jsfb (grep over all 97 decoded JSONs).

### 1f. Loose .clip inventory (not yet decoded — see §4)

1,232 loose `.clip` files (66,456,256 B), **1,167 distinct hashes** (first-8-bytes
FNV-1a-64); only 33 already landed. The rest should mostly duplicate bank entries —
dedupe after bank decode, then `--decodeclip` the remainder. `.move` (254), `.adefs`
(36), `.json` (1,727) and `.pck`/`.wem` files are inventoried, not decoded
(no decoder for those formats in the sandbox).

## 2. Verification summary (this lane)

- GLB: 25/25 OK (magic/length/JSON/mesh totals/joints/finite bounds); sha256 in `glb/manifest.json`.
- WebP: 117/117 verified on write (PIL open, format WEBP, dimensions == source DDS).
- jsfb: 7/7 decoded, 0 errors; coverage recorded per file (CAMMoveData 2.1% flagged).
- MotionArea (pre-existing): sampled 12/12 PASS, worst |q|−1 3.331e-16.
- Mega banks: `--clipbankcheck` 78/78 ok, exactBitConsumption true throughout;
  per-clip q-norm verified on every landed clip during decode (worst so far 3.3e-16).
- SDB ENG copy: sha256 matches repo/live `49b46193…` exactly.
- K26Decode binary sha256 re-verified `08ed1272…47dda2` before each run.

## 3. Blocked / not doable here (exact blocker each)

- **GhostWriter 22 files, subtitles, GameTypeData, MusicList, MyStats .jsfb**: NOT in
  this sandbox. No file by those names anywhere in `~/workspace` (searched all depths)
  and zero string hits in all 97 decoded .jsfb JSONs. Raw Tier 0 inputs live only at
  `/data/2k/extracted/2k26-subsets/bakedfile02/` on the Oracle VM (per
  `bannon-missing-tier0-sdb.md` §1). **Blocker: files exist only on the Oracle VM;
  a VM lane must copy them here (or run `jsfb-walk.js` there — its line 9 hard-codes
  a VM path, so it cannot run in this sandbox).**
- **Tier 0 / Sdb re-run**: not needed, explicitly out of scope — both done (see §0).
- **`CleanSuds.cak` (1.2 GB) decode**: extracted + sha'd, but CAK extraction needs the
  Oracle VM (2K26 CAKs need 8–25 GB each to extract; VM disk-blocked per prior lanes).
  **Blocker: VM + disk for CAK tooling.** `.propmaps` (4, binary) also undecoded —
  no propmaps decoder in sandbox.
- **`.clip` decode of the 24 raw files in `bannon-fill-gaps/clips/`** (24 .clip + 4 .move):
  now decodable in principle (K26Decode works here — see §1b), but they were NOT in
  this batch's bank set; decode via `--decodeclip` after the bank batch (see §4).
  (Prior note claiming "no .NET runtime here" is stale — .NET 8.0.428 + K26Decode
  binary are present and verified.)
- **CAMMoveData full decode**: schema-less walker covers 2.1%. **Blocker: no .fbs
  schema for CMov; needs the VM/jsfb-schema lane.**
- **`/tmp` full (512 MB tmpfs, 100% used by another lane's `/tmp/rartest`, 492 MB)**:
  broke the first bank-check pass (31 false failures) and one BC7 retry. Workaround
  used everywhere: write all tool outputs to workspace scratch. Do not delete
  `/tmp/rartest` — it belongs to another lane.
- **Full `verify_motionarea.py` (pre-existing 960 clips)**: foreground run hit the
  110 s timeout; background run left no report file (process gone). Sampled verify
  (12/12 PASS) is the evidence on record.

## 4. MotionArea-mega decode — status at report time (RUN STILL IN PROGRESS)

Decoder run: `python3 bannon-2k26-extract-batch/decode_banks.py` (background,
ascending bank size; progress manifest written after every bank).
Resume/continue: re-run the same command — it skips banks already in
`motionarea-mega/decode-manifest.json` and clip_hashes already landed.
**Counts below are the snapshot at report time; the run continues in background.**

<!-- DECODE-SNAPSHOT — UPDATED 2026-11-23 ~03:47 ET: the background decode job was
SIGTERMed (session teardown) at 49/78 banks. It did NOT finish; resume with the command below. -->
- Banks done: **49/78** (4,411/25,454 entries). **3,360 new clips landed** in
  `motionarea-mega/decoded/` (4.4 GB; dir file count == landed count, 3,360), 896
  cross-bank duplicates skipped, worst |q|−1 **3.33e-16**. `failed_clips: 49` in the
  manifest are **all spurious**: one per bank, the decoder's own `manifest.json`
  written into the staging dir, counted as a clip by the first version of the script
  (fixed in `decode_banks.py` for future runs; clean the manifest after the run
  finishes by dropping `hash == "manifest"` entries). **Zero real clip failures.**
- Remaining: **29 banks / 21,043 entries** (~650 MB of bank bytes incl. the biggest
  banks). A leftover `_staging/6ea16a4ed0dc/` dir (bank in flight when killed,
  `MotionArea_42000_42100`) is harmless — the resume run clears staging per bank.
- **Resume/continue (exact):** `cd ~/workspace && python3
  bannon-2k26-extract-batch/decode_banks.py` — skips finished banks (by sha in
  `motionarea-mega/decode-manifest.json`) and already-landed clip_hashes. Then dedupe
  the 1,232 loose `.clip` files (1,167 distinct hashes; 33 already landed) against the
  landed set and run `--decodeclip` on the remainder; then the 24 raw clips in
  `bannon-fill-gaps/clips/`.

## 5. Files landed by this lane (all under `~/workspace/`)

- Record: `bannon-2k26-extract-batch.md` (this file).
- Extracted rars: `bannon-2k26-extract-batch/mega-rars/` (2.4 GB, 3,467 files).
- GLBs: `bannon-2k26-extract-batch/glb/` (25 files, 74.9 MB) + `glb/manifest.json`.
- WebPs: `bannon-2k26-extract-batch/webp/` (117 files, 24.9 MB) + `manifest.json`.
- jsfb decoded: `bannon-2k26-extract-batch/jsfb-decoded/` (7 new JSONs +
  `manifest-lightsaber.json`, `manifest-megapacks.json`).
- Clip banks: `bannon-2k26-extract-batch/motionarea-mega/` (`bank-checks.json`,
  `decode-manifest.json`, `decoded/`).
- Arenaprofiles: `bannon-2k26-extract-batch/mega-rars/arenaprofiles.json`.
- Tools/scripts (this lane): `bannon-2k26-extract-batch/jsfb_decode.py` (pre-existing,
  reused), `verify_glb.py`, `verify_motionarea.py` (pre-existing),
  `dds_to_webp.py`, `check_banks.py`, `retry_bank_checks.py`, `decode_banks.py`.
