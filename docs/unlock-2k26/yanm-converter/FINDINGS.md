# YANM → Bannon converter — findings (2026-12-05, updated)

## Verdict — CORRECTED: converter BUILT and TESTED

**The converter exists:** `~/workspace/yanm-converter/yanm_to_bannon.py`
+ `check_converted.py`, with 12 converted clips in `converted/`.
**12/12 pass validation** against a real 2K26 preview file.

The brief's premise — "No YANM source files are known to be held
anywhere" — turned out to be **false**. Real YANM motion data IS held,
in the project's own third repo (mhvnsnt/western-heart), plus the
catalogs + decode chain in mhvnsnt/Bannon. The converter was built from
that material and tested against real 2K19 YANM sections fetched
read-only via the GitHub API (no clone, no buys, no depot pulls,
nothing deleted, no merges/pushes).

What is STILL missing is narrower: the **2K20/2K18 clips for Lane 3's
14 removed moves** (2K19 motion is in hand; 2K20/2K18 motion is not),
the **2K24 extraction path** (2K24 is now delisted too — see §6), and
**in-engine verification** of the converted clips.

## 1. Search coverage — YANM files found

### (a) Workspace (`~/workspace`, full `find -iname '*yanm*'`)
- 14 filename matches — ALL false positives: the substring "yanm" inside
  "Myanmar" (HarfBuzz files under `unreal-engine/…`, one Blender
  `NotoSansMyanmar` font). Zero real YANM files.
- `find -iname '*.pac'` → **0 files** in the whole workspace.
- Directories cited by the lane docs no longer exist locally:
  `bannon-other-games-extract-scratch/` (cited home of `yanm_decode.py`
  + `pac_unpack.py`), `bannon-2k23-pulled/` (only 2K23 PAC ever held),
  `bannon-clips-all/` — swept into the repos by repo-everything.
- Local working copies grepped (excluding `.git`): `bannon-upgrade`,
  `bannon-working-game`, `bannon-main-port-2` — zero "yanm" mentions.

### (b) Repos — GitHub API (contents/tree per directory; no clone, no code search)
- First attempt **rate-limited** (core 0/5000, reset 2026-12-06 00:36:21
  UTC). After reset, contents listings worked (4,678 quota remaining).
  The recursive `git/trees` call fails on Bannon ("unexpected end of
  JSON input" — response too large), so the search went directory by
  directory instead.
- **mhvnsnt/Bannon — FOUND:**
  - `tools/2k19-pac/`: `yanm-catalog-moves.json` (9,960,641 B; 18,862
    clips), `yanm-catalog-entrance.json` (5.5 MB; 13,837 clips),
    `unpack-moves.log` (66 PACs unpacked), `unpack-entrance*.log`,
    `push_tools.py`, `ooz/` (decompressor README only). README states:
    "The PAC packs themselves and the unpacked game data — game
    binaries, never in git." Core toolchain lives in western-heart
    `tools/wwe/` (merged PR #1763).
  - `tools/nm-2k19/yanm-research/`: `yanm_semantics.py`,
    `yanm_to_tekken3.py`, `yanm_to_tekken3_v2.py` (YANM→Tekken 3
    retarget with leg/arm IK; streams `.yag` from ISO, never extracts).
  - `tools/nm-2k19/`: `build_2k19_motion_manifest.py` (indexes the
    western-heart 2K19 motion tree; "22.4 MB of opaque YANM blobs whose
    keyframe VALUES are not decoded yet — yanm.py reads structure only";
    output `data/assets/moves/2k19/motion-manifest.json` — that path
    404s in Bannon, manifest not landed there).
  - Catalog entry shape (metadata only — path/bytes/bones/names, NO
    keyframes): `unpack-moves/ingame/mot_mpc_patch_p10/…/00800000.yanm`,
    23 bones, names = Yuke's joints + hashes.
- **mhvnsnt/WWE-2k-repo — NONE:** root (`2k26-raw`, `assets`, `docs`,
  `tools`); `tools/` = `auroraforge-nt100-2.2.25` (2.2.25 all-source zip,
  split parts + sha256), `animit`, `backporter`, `portit`, `cakeview`,
  `vcmodel`, `2k22-cak`, `HANDOFF-2K26-TOOLING.md`. No yanm-named file
  in any listed directory.
- **mhvnsnt/western-heart — FOUND (the actual data; reached via the
  Bannon README's pointer to it):**
  - `teardown/wwe2k19/extracted/ingame/motion/body/50_mpc/<hash>/`:
    the 2K19 motion blobs — `C350.bin` (128 B), `C351.bin` (0 B),
    `C352.bin` (17,024 B), `C353.bin` (26,240 B), `C357.bin`
    (24,544 B), `C35C.bin` (33,952 B), `C35D.bin` (24,672 B), …
    (1,000 `.bin` files per the manifest script). Each `.bin` is a
    wrapper (192-byte-ish header) holding 1–4 YANM sections.
  - `tools/wwe/`: the full validated toolchain — `yanm.py`,
    `yanm_decode.py`, `yanm_to_gltf.py`, `yanm_root.py`,
    `catalog_yanm.py`, `pac_unpack.py`, `yuke_bpe.py`, `oodle_krk.py`,
    `yobj.py`, `yobj_to_gltf.py`, `README.md`, `docs/`, `samples/`
    (incl. `ch10002.glb` test model).

### (c) Oracle VM (batched read-only SSH)
- `find /data/2k /home/ubuntu -iname '*.yanm'` → **0**;
  `-iname '*.pac'` → **0**.
- 68 `*yanm*` filename hits, all AuroraForge tool source under
  `/data/2k/tools/animation-converter-src/animation-converter/`:
  **AuroraForge NT100 2.1.14 (Beta 4) public source, 2026-10-31,
  498 files** — "Full animation converter source through 2026-10-27:
  WWE 2K19 to 2K20 / 2K22 / 2K23 / 2K24 / 2K25 / 2K26". No game data.
  Its YANM decode is explicitly experimental (`yanm-keyframes.js`:
  "Packed values are preserved, not yet interpreted as Euler angles,
  quaternions, translations, or spline control points";
  `export-yanm-ir.js`: schema `aurora-forge-wwe2k19-motion-ir/v1`,
  status Experimental, "transform semantics are not assigned").
  `convert-yanm20-to-tbuf22-v2.js` is game-to-game (`.acts`→`.acts`),
  correctness "decided IN-GAME, not statically". No "bannon" anywhere
  in its manifest — no Bannon writer.
- `/data/2k` = `downloads/ extracted/ tools/ torrents/`; `extracted/`
  is 2K26 only. `/home/ubuntu/2k22-lane3b`: 0 yanm matches (2K22 = MINA).

## 2. Format findings (community sources)

- **YANM = Yuke's Animation.** BVH-based, since WWF SmackDown 1 (2000).
  WWE 2K14–2K19 + 2K20 store moves/entrances/taunts in YANM; YMAM facial
  data lives inside YANM. (fileinfo.com; LastGenModz YANM thread,
  crediting ERM391; PWM wiki.) FileInfo's standing note: "Modders have
  attempted to analyze the YANM format… none have yet been successful"
  (2022 page — superseded by the 2026-11-19 decode in western-heart).
- **2K22 is NOT a YANM source** — motion is MINA banks (`.anims`), 0
  YANM markers byte-scanned. Local `~/workspace/mina-decoder/` holds
  2K22 `.anims` samples — a separate MINA problem.
- **2K23**: motion in EPK8 `.pac` → YANMPack → YANM clips. The 2K19 PAC
  unpacker was proven on a 2K23 character PAC 38/38 files, 0 errors —
  but that PAC held no animation data; no 2K23 motion PAC ever in hand.
- **2K24/25/26**: motion is `.clips`/TBUF, not YANM.
- Community old→new porting tools: **ASYLUM PORT v1.0.4** (2K16→2K26,
  GUI app, Facebook-posted 2026-10-19, no public source; targets 2K26
  slots, not Bannon JSON); **PWM / CakeTools v1.03** (2K23 PAC
  view/extract, Patreon free-to-join); SmackTalks 2K20 port thread
  (~60 DLC moves ported, some broken/incompatible).
- **2K19 YANM decode (validated 2026-11-19, western-heart
  `tools/wwe/yanm_decode.py` + `yanm_root.py` + `docs/YOBJ-YANM.md`):**
  Part A = 4-byte records (v0,v1,v2,dt), signed-byte Euler,
  1 unit = 360/256°, R_anim = Rx(v2) @ Ry(v0) @ Rz(v1); dt sums agree
  on one total in 197/200 sampled clips. J_Hips Part B = 8-byte BE
  records (i16 dx/dy/dz, u16 dt), forward cumulative displacement,
  scale = first trailing float (cm/unit), start = next three floats.
  Elbow bytes 0/2 are flags; leg byte2 carries a 180° twist offset.
  Knee (0x0001) blocks + non-hips Part B still open. `yanm_to_gltf.py`
  (YANM+YOBJ → animated glTF) validated by FK stick figures; limits:
  no root motion in glTF path, no knee bend, Part B not applied,
  60 fps assumed.

## 3. The converter (built this session)

`~/workspace/yanm-converter/`:
- `yanm_to_bannon.py` — original stdlib-only implementation of the
  documented format above (no repo code imported, copied, or executed;
  repo scripts were read as documentation only). Usage:
  `python3 yanm_to_bannon.py <clip.yanm|motion.bin>... --out converted/`
  (`--self-test` re-runs the sample set + validation).
- `check_converted.py` — schema validation against the Bannon preview
  format (top keys, key shapes, unit quats, ascending times, Hips
  carries p, `_retarget` completeness).
- `converted/` — 12 clips from 5 real `.bin` files fetched via the API:
  `2k19_C352_s0/s1`, `2k19_C353_s0/s1`, `2k19_C357_s0/s1`,
  `2k19_C35C_s0–s3`, `2k19_C35D_s0/s1`.
- `README.md` — usage, data sources, limits.

**Test results (2026-12-05):**
- **12/12 pass** `check_converted.py` against real preview
  `2k26_201_facebreaker.json` (key shapes match, incl. Hips `p+q+t`).
- Frame-count agreement **19/19 or 20/20 parts on every section**
  (Part A dt sums + vector cross-check + root-motion dt sum).
- 18 joint tracks per clip; Hips root motion decoded (C352_s0:
  265 frames / 4.42 s, 3.88 m travel, scale 0.0003177 cm/unit,
  exactly 1 saturated root record as documented).
- Elbow-flag fix applied (34 keys in C352_s0), leg-twist fix (82 keys).
- `.bin` sections come in pairs with identical frame counts
  (265/265, 405/405, 600/600, 500/500, 315/315, 451/451) — presumably
  the two performers of one move; the wrapper records no roles, so
  each section is emitted as a single `performer` (pairing is
  follow-up work).
- One unmapped bone hash seen: `1E796CF7` (in the catalog's top
  hashes, 3,656 occurrences) — skipped, needs identification.

**Target format (verified from local previews):** 1,026 files in
`~/workspace/bannon-moveset-preview/stages/stage5/deploy/previews/`,
schema `{move, fps: 60, duration, loop, performers: [{role, tracks:
{joint: [{t, q}] | [{t, p, q}]}}], _retarget: {source_clip,
source_motion_id, source_file, retargeter, rig, frame_map, ...}}`.
The converter emits exactly this shape; no new format invented.

**Honest limits (all recorded in each file's `_retarget`):** rest pose
NOT composed (R_anim only — compose in `tools/animation_bridge`
before play); no knee bend; non-hips Part B not applied; no finger
tracks in v1; 60 fps assumed; frame map G = diag(1,-1,-1) + cm→m
assumed same as the 2K26 path, in-engine check owed; no in-game
validation yet (structural only).

## 4. Scope — which moves actually need this

From `lane3-removed-moves/REMOVED-MOVES-CATALOGUE.md` (the 2K20→2K22 cut):
- 2K20 backstage OMGs (7) + superstar OMGs (4) + cage/cell finishers
  (3: Break-Out Finisher 2K20; Steel Cage Superplex + Cell Breaker
  2K18) = **14 named moves** needing 2K20/2K18 YANM clips.
- 18 others already have animations in 2K22 (MINA route, not this one).
- Pins/submissions in the lane3 doc are already "IK reconstructions
  from 2K19 YANM clips" — derived data; the converter now gives those
  reconstructions a real source path.

## 5. How to get the missing source files (verified facts only)

CORRECTION to the brief: **WWE 2K24 is NOT still sold.** The Steam store
page for AppID 2315690 (fetched 2026-12-06 00:16 UTC) says: "This
product will no longer be available for purchase as of 2/2/2026."
SteamDB current price N/A (lowest recorded $14.99, −75%, 6 Feb 2025).
2K24 is now owner-install-only like 2K20/2K18. No current price exists
to quote for any of the three games — none is quoted here.

| Source | Status (verified) | Cheapest verified route |
|---|---|---|
| 2K19 motion | **IN HAND** — WH repo, 1,000 `.bin` blobs + 18,862-move / 13,837-entrance catalogs in Bannon | Already held; fetch more via GitHub API, no clone needed |
| 2K20 PC (AppID 1015500, depot 1015501) | Delisted 2022-07-13 | Owner install only: someone who owns it on Steam installs it; motion PACs extracted with `pac_unpack.py` (EPK8-proven). No store price exists. |
| 2K18 PC (AppID **664430**, depot **664431** — verified via SteamDB) | Delisted (SteamDB: No Price; lowest recorded $14.99, Jun 2018) | Owner install only, same as 2K20. |
| 2K24 PC (AppID 2315690, depot 2315691) | **Delisted 2026-02-02** (Steam store page) | Owner install only now. vil3m does NOT own 2K24 (owns WE, Tekken 7, WWE 2K22 only). |
| 2K23 motion PACs | No motion PAC ever in hand (only a character PAC, 0 anim files) | Free community route: PWM free 2K23 mods (free account+login) — but character PACs carry no animation data; a motion PAC needs a 2K23 install or a mod bundling one. CakeTools v1.03 (PWM Patreon, free to join) is the PAC viewer/extractor. |
| Already-ported 2K20 moves | Community work exists | SmackTalks 2K20 port thread (~60 DLC moves ported, some broken/incompatible) — check before extracting anything. |

## 6. What is still missing

1. **2K20/2K18 motion PACs** — the 14 removed moves. The converter is
   ready for them (2K20 YANM is the same family; validate per clip),
   but the files need an owner install. The 2K19 test set does NOT
   contain them.
2. **2K24 extraction path test** — needs a 2K24 install; same
   owner-install blocker (delisted 2026-02-02).
3. **Rest-pose composition** — compose R_rest (YOBJ bind pose) in the
   retarget layer, then play a converted clip side by side with the
   source move. Until then, v1 output is structurally valid but not
   proven in-engine.
4. **Knee decode** (0x0001 blocks), **finger mapping** (F0–F3 →
   Mixamo), **hash `1E796CF7` identification**, **Ch_rotation /
   `0DAECC2D` meaning**, **section pairing** (attacker vs receiver).
5. **2K20-vs-2K19 format drift check** — run the converter on the
   first real 2K20 YANM sample when it arrives; the lane3b catalogue
   already flags this step ("Validate `yanm_decode.py` against the
   first real 2K23 YANM sample" — same principle for 2K20).

## Appendix — search log

- Workspace `find -iname '*yanm*'` + `find -iname '*.pac'`: 14 hits, all
  "Myanmar" false positives; 0 .pac. (107 s full scan.)
- VM SSH (batched read-only calls): `find` across `/data/2k`,
  `/home/ubuntu` (incl. `2k22-lane3b`): 0 *.yanm, 0 *.pac; 68 *yanm*
  filename hits, all AuroraForge source; README + headers read.
- GitHub API: rate-limited at first attempt (0/5000, reset 2026-12-06
  00:36:21 UTC); after reset, contents listings per directory for
  Bannon, WWE-2k-repo, and (via the Bannon README pointer)
  western-heart. Recursive tree call fails on Bannon (response too
  large) — directory-by-directory search used instead.
- Data fetched via API (read-only, raw Accept header): 5 WH `.bin`
  blobs, `yanm-catalog-moves.json` (9,960,641 B),
  `yanm-catalog-entrance.json`, `yanm.py` (187 lines, read as reference),
  `yanm_decode.py` + `yanm_root.py` + `yanm_to_gltf.py` + 
  `build_2k19_motion_manifest.py` + `build_nm_clip_pack.py` heads,
  `tools/2k19-pac/README.md` + `unpack-moves.log` head.
- SteamDB: 2K18 AppID 664430 / depot 664431; 2K24 AppID 2315690 current
  price N/A. Steam store 2K24 page: delisted 2/2/2026.
- Web: fileinfo.com YANM/YMAM; LastGenModz YANM decode thread; PWM wiki
  file types; AuroraForge install page + Beta3 Patreon post; ASYLUM PORT
  v1.0.4 Facebook post; SmackTalks 2K20 port thread.
