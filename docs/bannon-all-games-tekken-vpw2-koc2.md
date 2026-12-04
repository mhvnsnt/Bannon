# Bannon — Tekken / VPW2 / KoC2 inventory + pull-in record

- Date: 2026-11-22 (evening EST). Lane: inventory + pull-in for Tekken 7,
  Tekken 5 Devil Within, Tekken 3, Virtual Pro Wrestling 2, King of Colosseum 2.
- Rules applied: never re-decode what is already decoded; never buy anything;
  never bypass a paywall; never use leaked SDKs. Nothing was bought, downloaded,
  or re-decoded in this lane. All counts below were re-checked on disk in
  `~/workspace` this lane or are quoted with the prior lane that verified them
  live against the repo (named per row).
- Headline: **VPW2 is the only game with a pull-in-ready next batch.**
  Tekken's next step is a retrieval + re-extraction, not a decode batch.
  KoC2 has nothing to pull — 0 decoded, bitstream uncracked.

## 0. Scoreboard

| Game | Decoded / extracted in hand | In Bannon repo | Playable in a match | Next pull-in | Blocker |
|---|---|---|---|---|---|
| VPW2 | 6,291 NPY clips in western-heart (public) + 15 Bannon JSONs in workspace | 98 wrestler movesets, PR #128 MERGED | 0 | **1,101 used clips** — batch-run the existing adapter | None for the batch (adapter + stance exist); landing PR + #130 seam + #147 viewer proof owed after |
| Tekken 7 | King only: 1 `.tkmvst`, 2,787 moves, artifact-only | 96 T7 clips (of 383 total), PARTIAL | 0 | Download King artifact before 2027-02-19; re-extract `--compression none`; then Bryan | Artifact download needs GitHub auth (401 anonymous); converter refuses LZ4 type 1; per-fighter extraction, no bulk route |
| Tekken 5 Devil Within | Keyframe curves decoded (per scramble report M6) | 54 DW clips (of 383), PARTIAL | 0 | Use already-decoded curves; watched-render verification (152 pack moves `verified: false`) | Same receiver/root limits as all 383 |
| Tekken 3 | Divmot decode solved | 230 T3 clips (of 383), PARTIAL | 0 | Use already-decoded material; no re-decode | Same receiver/root limits as all 383 |
| KoC2 | **0 decoded** | Roster/slots/text data only, no motion | 0 | None — do not schedule clips | MVS motion bitstream uncracked (longest pole) |

## 1. VPW2 — Virtual Pro Wrestling 2 (AKI, N64)

### 1a. What exists

- **Source bank (western-heart, public):** `teardown/virtual-pro-wrestling-2/animations/`,
  commit `fd055e8b0e74fd75c0b5ad6a8e264cc4c76f4ba1`. `manifest.json`: **6,291 clips
  (4,813 move + 1,478 system)**, file range `0x1A90–0x3322`, `move_anim_base 0x2056`
  (anim_id = file_id − 0x2056; verified: file `0x2FED` → anim_id 3991). Format: NPY
  int16, shape `(nframes, 26, 3)`; 26 joints in AKI order. No NPY file exists in
  this workspace — the source lives in the western-heart repo, fetched read-only
  by the prior lane.
- **Bannon repo, `assets/moves/vpw2/`:** **102 entries (101 JSON + README.md),
  20,852,218 B**, on `muse/web-upgrade` AND on `main`. 98 wrestler moveset JSONs
  (~137–141 KB each) + `moveset_sources_vpw2.json` + `vpw2_roster.json` +
  `vpw2_slot_map.json`. **PR #128 is CLOSED, MERGED True** (merged by mhvnsnt
  2026-11-21 15:25:56 UTC, head `ab4ed061`, base main `e3f2d4b0`) — the
  "open, Mars reviews first" line in older plan docs is stale. Totals per the
  PR #128 body: **14,118 moves / 10,765 linked / 3,353 unlinked; 5,291 moves
  with a verified receiver (P2) clip; 1,101 clips used by the 98 movesets /
  5,190 unused (3,712 move + 1,478 system).**
- **Converted to Bannon clips (workspace, this lane's predecessor):**
  `~/workspace/bannon-all-clips-100/vpw2-clips/` — **15 files, 338,338 B total,
  523 frames**, all re-verified this lane (dur = frames/60 within 0.01 s,
  t = i/60 within 3.3e-05, every pose finite, feet never below y=0.05):

  | File | Move | Frames | dur (s) | Pelvis Y range (m) |
  |---|---|---|---|---|
  | `VPW2_2FED.json` | Frog Splash | 15 | 0.25 | 0.97–2.62 |
  | `VPW2_2FE3.json` | Shooting Star Press | 13 | 0.2167 | 1.76–2.46 |
  | `VPW2_2FDE.json` | Moonsault Press | 14 | 0.2333 | 1.59–2.46 |
  | `VPW2_2C25.json` | Superplex (P1) | 40 | 0.6667 | 0.17–2.19 |
  | `VPW2_2C26_RECV.json` | Superplex receiver (P2) | 45 | 0.75 | 0.17–2.60 |
  | `VPW2_30D9.json` | Springboard Dropkick | 46 | 0.7667 | 0.20–2.25 |
  | `VPW2_30DA.json` | Springboard Missile Dropkick | 35 | 0.5833 | 0.35–2.21 |
  | `VPW2_30DB.json` | Springboard Kneel Kick | 36 | 0.6 | 0.27–2.10 |
  | `VPW2_30DC.json` | Springboard Shoulder Attack | 22 | 0.3667 | 0.21–1.59 |
  | `VPW2_30DD.json` | Sky High Springboard Missile Dropkick | 37 | 0.6167 | 0.36–2.40 |
  | `VPW2_30DE.json` | Springboard Tope Atomico | 24 | 0.4 | 0.27–2.09 |
  | `VPW2_30DF.json` | Springboard Walking Elbowdrop | 116 | 1.9333 | 0.35–1.74 |
  | `VPW2_30E0.json` | Springboard Leg Drop | 37 | 0.6167 | 0.22–1.60 |
  | `VPW2_30E1.json` | Rope Rebound Moonsault | 21 | 0.35 | 0.24–2.02 |
  | `VPW2_30E2.json` | Rebound Elbow | 22 | 0.3667 | 0.21–1.18 |

- **Converter (in hand, no new decoder needed):**
  `~/workspace/bannon-all-clips-100/vpw2_to_bannon.py` — Bannon
  `tools/aki/aki_to_bannon.py` v3.1 (No Mercy AKI→Bannon: rotation-only FK,
  v3 relativized yaw-capable hinges, whole body rides the pelvis via OM-y,
  2-bone IK floor repair, `[1,2,1]/4` despike) with exactly two changes:
  stance file_id `'2DD9'` → `'1A92'` and the `_aki` meta strings. Output schema
  is the Bannon clip schema `{dur, keys: [{t, pose: {joints: [x,y,z]}}]}`,
  positions in metres, Bannon space (forward +X, up +Y, left +Z).
- **Stance reference:** `anim_1A92.npy` (13f, system, OM-y 43.2) — best empirical
  match to the move-start consensus (mean circular distance 7.2° over the PR
  joints; next best 1A90 at 10.3°). **It is NOT a labelled stance clip.**
  If a labelled VPW2 stance is ever identified, re-running the adapter with
  that file_id is a one-line change and outputs should be regenerated.
- **Correction found this lane:** prior docs say "19 authored joints". The
  files actually carry **18 joints**: pelvis, spineLow, spineMid, chest, neck,
  head, shL, shR, elL, elR, haL, haR, hipL, hipR, knL, knR, ftL, ftR. The
  draft brick in §1c validates against 18 and passes; the "19" in
  `bannon-all-clips-100/other-banks.md` §1b/§1c and the inventory is wrong.
- **Verified move linkage (ground truth, do not re-derive):**
  `assets/moves/vpw2/dr_jr.json` move 262 = Frog Splash (`file_id 2FED`,
  anim_id 3991, slot `dive_top_grounded`, damage 25, NO receiver — diving
  attack to a downed opponent); move 118 = Superplex (`file_id 2C25`,
  anim_id 3023, slot `corner_grapple_strong`, damage 22, recv
  `VPW2_ANIM_2C26`, recv_anim_id 3024, recv_file_id `2C26` — verified P1/P2
  pairing). Name/ID ground truth: `~/workspace/bannon-sdks/aki/vpw2-decomp/asm/data_000/editmoveid.s`
  (2,622 lines; Frog Splash `0x2FED`, Shooting Star `0x2FE3`, Moonsault
  `0x2FDE`, Superplex `0x2C25`, springboard set `0x30D9–0x30E2`).
  Springboard family (from `bannon-diving-finishers-clips.md` §1b, names only,
  no slot/damage verified): springboard-to-standing 30D9/30DA/30DB/30DC;
  double-impact 30DD; springboard-to-grounded 30DE/30DF/30E0; rope rebound
  30E1/30E2. **Whether the springboard files are used by the 98 movesets was
  never checked** — only 2FED/2FE3/2FDE/2C25/2C26 were confirmed used.
- **Toolchain in workspace:** `~/workspace/bannon-sdks/aki/` (155 MB total):
  `VPW2Recomp` v0.3.2 GPL-3.0 (21 MB), `WWFNoMercyRecomp` v0.3.2 GPL-3.0
  (23 MB), `vpw2-decomp` (42 MB, **no licence stated — reference only, do not
  copy**), `VPWStudio` MIT (71 MB). None built, none wired; building any
  recomp needs the owner's own Japanese VPW2 ROM (baserom SHA-1
  `82dd25a044689eab57ab362fe10c0da6388c217a`).
- **Related, not VPW2:** WWF No Mercy, same AKI family, counted separately:
  499 Bannon JSON clips (`assets/moves/no-mercy/clips/`, 12,081,265 B) +
  `assets/moves/nm/` manifests (7 entries, 7,254,230 B). Overlap with VPW2
  clip IDs is unverified — do not merge the counts.

### 1b. Next big batch — the pull-in to run now (free, already cracked)

**The 1,101 clips used by the 98 movesets.** Everything needed already exists:
the 6,291-clip NPY bank in western-heart, the adapter
(`vpw2_to_bannon.py`), the stance choice (1A92), and the verification script
pattern (finite / frame counts / bone rigidity / floor / pelvis arcs, as run
on the 15). It is a batch run — same command per file_id, same checks — not a
research task. Order: (1) the 1,101 used clips; (2) the 5,190 unused clips
(3,712 move + 1,478 system) as a second batch. Of the 1,101, at most 15 are
done — fewer if some springboard files are unused (unchecked).

Exact batch notes:
- Source fetch is read-only from the user's own public western-heart repo;
  no purchase, no paywall, no re-decode (NPY is already the decoded form).
- Do NOT re-run the 1,478-system-clip stance scan — 1A92 is recorded in the
  adapter header and in each output's `_aki` meta.
- After conversion: landing PR into `assets/moves/clips/` (or a VPW2 subdir)
  + deploy-tree check + wiring through the move-execution seam (Bannon PR
  #130, open) + side-by-side viewer proof (Bannon PR #147, open). The 15
  already-converted clips are NOT merged into the repo and NOT wired into a
  match today.
- Known limits that carry into the batch (do not wire past them silently):
  OM-x/z horizontal travel is dropped in v1 (locomotion/physics must supply
  it); Superplex P1 40f vs P2 45f needs an offset/hold decision (do not
  silently stretch); handedness is unverified; no in-engine proof exists yet
  for any VPW2 clip.

### 1c. Draft wiring brick — built this lane (VPW2 only)

- Brick: `~/workspace/bannon-all-games-tekken-vpw2-koc2-brick.js`
  (`node --check` clean). Registry `VPW2_DIVE_CLIPS`: all 15 clips with
  file, file_id, frames, dur, slot, damage — damage/slot filled ONLY where
  verified (Frog Splash 25 / `dive_top_grounded`, Superplex 22 /
  `corner_grapple_strong`); every other entry has `damage: null` and
  `slotConfirmed: false`. Includes `validateVPW2Clip()` (18 joints, finite,
  t = i/60, feet ≥ floor) and `lookupVPW2DiveClip()` (unknown id → null,
  never invents a clip).
- Headless test: `~/workspace/bannon-all-games-tekken-vpw2-koc2-brick-test.cjs`
  — **ALL PASS, exit 0** (run 2026-11-22): 15/15 files exist, 15/15 validate,
  523 frames total, Frog Splash damage 25 confirmed, Superplex damage 22 +
  receiver `VPW2_2C26_RECV.json`, Shooting Star damage null (not invented),
  unknown/Tekken/KoC2 ids return null.
- Status: **DRAFT, not landed.** Not in the repo, not appended to the engine,
  not proven in a match. Landing needs the PR + #130 seam + #147 viewer proof
  above.

## 2. Tekken — Tekken 7 / Tekken 5 Devil Within / Tekken 3

### 2a. What exists

- **Bannon repo, `assets/moves/ik/tekken/`:** **385 entries, 6,319,875 B** =
  **383 clip JSONs + `manifest.json` + README.md**. Prefix buckets (verified
  live by the inventory lane): **T3 230 / T7 96 / T5DW 54 / MADE 3**.
  Status: **PARTIAL for all 383** — IK + solo positioning present; receiver
  positioning/reaction absent; root x/z dropped in converter v1 (lives in
  the western-heart source pack root track). **0 clips mapped to a named
  Bannon library move** — registry moves wire Tekken clips to Tekken registry
  moves only (Pantera + Yukihyo). No clip JSONs and no `.tkmvst` exist in
  this workspace.
- **King `.tkmvst` (the only real T7 fighter extraction):** `T7_King.tkmvst`,
  **15,773,258 B, header TKM21.0, 2,787 moves** (matching `graph.json`
  exactly), CRC32 ok. Extracted by TKMovesets2 v1.1 headless from in-repo
  `tkdata.bin` (western-heart run 44858568891). **4 of 10 throw clips validate
  PASS** (common_709 40f, rotsm_534 40f, rotsm_574 130f, rotsm_588 226f);
  receiver move 554 found for both King throws. Western Heart PR #1803
  (extraction workflow) is **MERGED** (2026-11-22 11:58am ET by mhvnsnt).
  Location: **GitHub Actions artifact ONLY** — run 44858568891, artifact
  `king-tkmvst`, id 14688676730, **14,386,774 B, created 2026-11-21,
  expires 2027-02-19T02:56:50Z, expired=False** (checked live by the
  other-banks lane via the public GitHub API). NOT in the repo on main, NOT
  in a release. Durable home undecided.
- **Other fighters' `.tkmvst`: 0.** Order after King: Bryan (expected code
  `bry`, unverified), then Heihachi, Jin, Yoshimitsu, then the rest — 16
  extractions cover every T7 group except the unified index, which needs all
  38 fighters. Each fighter needs its own extraction; no bulk unscramble from
  already-unscrambled material is possible for T7 motion (King's file only
  covers King). Already-unscrambled material DOES cover the T3 decode
  (divmot, solved) and the DW keyframe curves — use those where they apply.
- **Scramble context (western-heart, `~/workspace/research/wh-scramble/`):**
  the 102 scramble files do NOT follow one pattern — at least seven distinct
  mechanisms M1–M9; **102 = 94 Tekken 7 + 6 Tekken 5 Devil Within + 2
  wrestling banks**, per `docs/decode/PHASE-2-REPORT.md` (2026-11-21).
  645 scope is undefined; closest reproducible count is 680 moveset JSONs
  (643 excluding docs/proof). Full detail:
  `~/workspace/research/wh-scramble/scramble-pattern-check-report.md`,
  reconstructed 102 list in `~/workspace/research/wh-scramble/scramble-102-list.md`.
  Phase 2 merged work: PR #1804 (Cain Elias, No Mercy throws, 5 throws),
  PR #1807 (King on Pantera, T3 re-bake, 32 clips). DW: 152 pack moves still
  `verified: false` in `dw.json` — watched-render verification owed, no
  re-decode.
- **Frame-data docs (NOT animation):** `~/workspace/bannon-predecoded/tekkendocs/`
  (5.8 MB) — the TekkenDocs app (Remix; Tekken 8 frame data + quiz). Data:
  `data/wavuConvertedCsv/` — **43 CSV files, 23,739 lines total, 1.5 MB**,
  one per fighter (alisa, anna, armor-king, asuka, azucena, bob, bryan,
  claudio, clive, devil-jin, dragunov, eddy, fahkumram, feng, heihachi,
  hwoarang, jack-8, jin, jun, kazuya, king, kuma, kunimitsu, lars, law, lee,
  leo, leroy, lidia, lili, miary-zo, nina, panda, paul, raven, reina,
  roger-jr, shaheen, steve, victor, xiaoyu, yoshimitsu, zafina) with
  command / hit level / damage / startup / block / hit / counter-hit frames.
  Licence per its README: code must not be copied/distributed without
  permission; the data the site exposes can be used with credit to
  tekkendocs.com and rbnorway.org. Usable for timing/damage fills, NOT a
  clip source — no animation data in it.
- **Toolchain in workspace:** `~/workspace/bannon-sdks/tekken/` (358 MB):
  `Tekken3Recompiled` v0.1.4 PolyForm Noncommercial 1.0.0 (296 MB),
  `tkdr-recomp` MIT (20 MB — native + WebAssembly, 60 fps, the only Tekken
  recomp that runs in a browser; study its WASM pipeline, do not copy game
  code), `Tekken3Remake` Godot PolyForm-NC (12 MB), `tekken6-recomp` v0.9.4
  (1.4 MB, **no licence found**), `urban-reign-recomp` v1.4.1 GPL-3.0
  (30 MB). None built, none wired; building needs the owner's own game copy.
  Note: the Tekken 3 recomp clone was found empty (`.git` only) in one
  earlier check — verify on disk before citing it as landed.

### 2b. What can be pulled next (Tekken)

1. **Retrieve the King artifact before 2027-02-19** — the single most
   time-critical item in this whole record. It lives ONLY as that artifact.
   Download needs GitHub auth (`gh api
   repos/mhvnsnt/western-heart/actions/artifacts/14688676730/zip`, or the
   Actions run page in a browser); anonymous download returns **401
   "Requires authentication"**, the GitHub connector has no
   artifact-download tool, and the `gh` CLI is unauthenticated in this VM.
   Store it durably (new release vs alongside `tekken7-gamefiles-v1` —
   owner decision owed).
2. **Re-extract with `--compression none`** — the extracted `.tkmvst` is LZ4
   type 1 and `tkmvst_to_wh.py` refuses it; generalise the workflow (fighter
   code as an input, not King-hardcoded) and add the LZ4 re-wrap step.
   The workflow must be triggered by a PR event — `workflow_dispatch`
   returns 403.
3. **Then the WH Tekken pipeline** converts to Bannon clips the way the 383
   were done. Bryan next (expected code `bry`, unverified), then Heihachi,
   Jin, Yoshimitsu.
4. **No re-decode:** use the already-solved T3 divmot decode and the DW
   keyframe curves where they apply; DW needs watched-render verification
   (152 moves `verified: false`), not new decoding.

### 2c. What is blocked and why (Tekken, plain words)

- **Every one of the 383 clips is single-fighter only.** The receiver half
  of every paired move is missing, and the root horizontal travel was dropped
  by converter v1. A Tekken clip alone can never give a two-performer move:
  pairing needs an AKI P1/P2 pair, a WMXIX clip once identified, or an
  authored reaction. Until pairing + root x/z restore happen, the 383 stay
  PARTIAL and map to zero named Bannon library moves.
- **Only King has a real `.tkmvst`; 37 fighters do not.** Each fighter's
  motion lives in its own file, so there is no shortcut — Bryan, Heihachi,
  Jin, Yoshimitsu and the rest each need their own extraction run.
- **The King file itself is one download away from being lost.** It is not
  in any repo or release, only in an Actions artifact that expires
  2027-02-19. If nobody downloads it with auth before then, the only
  fighter extraction that exists disappears and King must be re-extracted.
- **Draft brick REFUSED for Tekken:** no decoded Tekken clip exists in this
  workspace (no `.tkmvst`, no 383 clip JSONs on disk here), so there is
  nothing to wire. A brick would be invented data. Refusal is also encoded
  in the headless test (Tekken ids return null).

## 3. KoC2 — King of Colosseum II (PS2, Spike)

### 3a. What exists

- **Decoded clips: 0. No per-move files. No KoC2 motion data is analyzable
  anywhere found.**
- **Bannon repo, `assets/moves/ik/koc2/`:** README.md (2,149 B) +
  `manifest.json` (3,602 B) only — the gap record. Coverage: full 0 /
  partial 0 / gap "all". **16,660 MVS files, 8,205 distinct contents, 271
  moveset slots with no move table.** Byte 1 is very likely a frame count
  (r=0.83 with file size; size ≈ 596 + 16.1×byte1; ~16 B/frame ⇒ keyframed /
  sparse or delta-compressed, not dense per-frame joints). All files end in
  0x00 (bitstream padding).
- **Bannon follow-up data (no motion):** `assets/moves/koc2-moveset-slots.json`,
  `koc2-roster.json` (24,723 B), `koc2-systems.json`, `koc2-text-data.json`;
  `assets/moves/vpw2-koc2/move_library.json` (1,764,807 B), `crossref.json`,
  `source_clip_map.json` (475,028 B), `koc2/` dir; `assets/models/koc2/` —
  5 GLBs (`masato_iida_hashimoto`, `raja_ascendant_blue_krishna`,
  `ryuji_tatsu_tenryu`, `shaolin_shadow_nakajima`, `slick_willy_inoue`) +
  roster JSONs (13 entries, 2,335,875 B). Data + models only; no live-match
  wiring evidence.
- **Raw files (western-heart PR #1814, OPEN, not merged):** 81,672 files.
  Four raw ISOs, each split into **47 × 99 MB pieces** with a `.manifest.json`
  next to its pieces — JP original (SHA-256
  `7daa1f8c950272f24e9888d26338645fdbac1974da8dbf43b30c0042ceed0511`),
  kactusken v0.2 English (`8184f07ac7559d1e1f5fd3695e7a308ded33688281a32433028fed3f41c5327d`),
  Our M2 English (`e3febfb18878c1c0256e90e4e1bcadee66bfd6b0650739e924a4f5f4c2c398fc`),
  Our M3 hybrid JP/EN (`4519330547d1974a7f5a40cb4731885a86522129dad6d063e6803c836a082d5c`);
  extracted ISO filesystem + archives + per-archive SHA-256 manifests +
  extraction logs; kactusken v0.2 patch zip + xdelta patches +
  `extracted-english/` (11,256 files) + `review/` + `build/`; PS2 BIOS
  (`ps2-bios-official.zip`, `scph39001.bin` / `.MEC` / `.NVM`); decoded-data
  teardown (49,214 files decoded, Spike LZSS cracked; binaries ~2.7 GB, home
  undecided: git-lfs / release / Oracle VM); `tools/` (incl.
  `koc2_lang_toggle.py`) + `work/` (02010/02008/01999 translations — 4,018 +
  3,019 + 1,733 fields) + `VERIFY-LOG.md`, `LANE-E-WORKLOG.md`, format docs
  (`FILE-02010-FORMAT.md`, `MOVESET-FORMAT.md`, `MVS-FORMAT.md`).
  Checkpoints claimed PASS: P1 / P2 / P2bc / P3 / P4E / P4H. Owner direction
  (2026-11-22): already answered/covered, do NOT re-ask for a call; the
  visual check is what is left. Bannon follow-up for KoC2 motion is separate
  from merging #1814.
- **Archive format spec (workspace, reference only):**
  `~/workspace/bannon-predecoded/koc2-000-001-spec-notes.md` (XentaxWiki
  summary: little-endian `000`/`001` archive, header + per-entry offsets /
  sizes / type / compression flag; some files LZSS; TIM2 decompression works
  but byte-exact recompression does not yet; tools named: `King_of_Colosseum_2_Tool.py`,
  TM2Decompress; no MultiEx BMS script yet). "No KoC2 data or tool was
  downloaded here." The Neoseeker KoC2 Move List v0.7 is a human-transcribed
  text FAQ (move names/IDs) — reference for name mapping only, not data.
- **The prize, not yet extracted anywhere found:** KoC2 is claimed at 150+
  licensed wrestlers and 2,800+ motion-captured moves (TechPlay/IGDB
  summary). That is a marketing count, not an extracted count — do not use
  it as a clip total.

### 3b. What is blocked and why (KoC2, plain words)

The motion files are written in a code nobody has cracked yet. The MVS
bitstream is undeciphered — no joint data, keyframe layout, or quantization
scheme is known — so no KoC2 motion can be read at all, even though the raw
game files (four ISOs, 81,672 files) are already in hand in western-heart
PR #1814 and the archive format around the motion files is understood.
Three routes exist, in order:

- **Route A (primary):** take apart the game's own motion loader program
  (the KoC2 ELF MotionBase loader, chunk-name cross-reference at 0x1189B8,
  located by lane W2). The loader IS the format's decoder — reading it tells
  you how the bitstream works. It is PS2 MIPS64 code; use Capstone
  `CS_MODE_MIPS64`. Compiler quirk found by W2: hi+1 when the low half ≥
  0x8000 — scan cross-references with `(T+0x8000)>>16`.
- **Route B:** known-plaintext attack — find a piece of motion whose contents
  you already know (a shared motion also present in a decoded game, or a
  trivial static idle) and use it as a key. **No candidate plaintext has been
  identified yet.**
- **Route C (after A or B):** crack file 01999 (WrestlerData, 2,285-byte
  records) to map moveset slots → MVS files → move names. File 02010's
  record layout is still open reverse-engineering.

Do NOT schedule KoC2 clips before the MVS decode lands. This is the longest
pole in the whole table.

- **Draft brick REFUSED for KoC2:** 0 decoded clips exist, so there is
  nothing to wire. A brick would be invented data. Refusal is also encoded
  in the headless test (KoC2 ids return null).

## 4. What was NOT re-done (audit trail)

- VPW2's 15 clips were NOT re-decoded — they were re-verified from the
  existing JSONs (dur/frames/finite/floor/pelvis arcs, §1a).
- Tekken's 383 clips were NOT re-converted; the T3 decode and DW curves
  were NOT re-derived; King's `.tkmvst` was NOT re-downloaded (401 without
  auth) or re-extracted.
- KoC2's MVS files were NOT touched; no decode was attempted.
- Nothing was bought, no paywall was bypassed, no leaked SDK was used.
  Licences on disk: VPW2Recomp/WWFNoMercyRecomp GPL-3.0, VPWStudio MIT,
  tkdr-recomp MIT, Tekken3Recompiled/Tekken3Remake PolyForm Noncommercial
  1.0.0, urban-reign-recomp GPL-3.0, `vpw2-decomp` no licence (reference
  only), `tekken6-recomp` no licence found, TekkenDocs data usable with
  credit (code not copyable).

## 5. Next actions, in order

1. **VPW2 batch:** run `vpw2_to_bannon.py` over the 1,101 used clips
   (western-heart NPY bank → Bannon JSONs), same verification as the 15;
   then the 5,190 unused. Land via PR + #130 seam + #147 viewer proof.
2. **King artifact rescue (before 2027-02-19):** download with GitHub auth,
   store durably (owner decision on home: new release vs alongside
   `tekken7-gamefiles-v1`).
3. **King re-extraction:** generalise the #1803 workflow (fighter code as
   input, `--compression none`, LZ4 re-wrap, PR-event trigger), then Bryan,
   Heihachi, Jin, Yoshimitsu.
4. **Tekken 383 pairing + root x/z restore** (AKI P2 pairs / WMXIX /
   authored reactions; root track from the western-heart source pack).
5. **KoC2 Route A:** disassemble the ELF MotionBase loader (xref 0x1189B8).
   Nothing else for KoC2 until that lands.

## Sources (exact paths)

- `~/workspace/bannon-all-clips-100/inventory.md` §1e/1g/1h (counts verified
  live against `mhvnsnt/Bannon` `muse/web-upgrade` + `main`)
- `~/workspace/bannon-all-clips-100/other-banks.md` §0–§4 (VPW2 15-clip
  decode, Tekken artifact check, KoC2 blocker + routes)
- `~/workspace/bannon-all-clips-100/vpw2-clips/VPW2_*.json` (15 files)
- `~/workspace/bannon-all-clips-100/vpw2_to_bannon.py` (adapter)
- `~/workspace/bannon-gap-other-games.md` §2/§3/§9/§11 (VPW2, Tekken, KoC2,
  SDK table)
- `~/workspace/bannon-predecoded-inventory.md` §12/§15, `~/workspace/bannon-sdks/`
- `~/workspace/bannon-predecoded/koc2-000-001-spec-notes.md`
- `~/workspace/bannon-predecoded/tekkendocs/` (43 CSVs, 23,739 lines)
- `~/workspace/research/wh-scramble/scramble-pattern-check-report.md`,
  `~/workspace/research/wh-scramble/scramble-102-list.md`,
  `~/workspace/research/wh-scramble/PHASE-2-REPORT.md`
- `~/workspace/bannon-diving-finishers-clips.md` §1b (VPW2 dive/springboard IDs)
- Draft brick + headless test (this lane):
  `~/workspace/bannon-all-games-tekken-vpw2-koc2-brick.js`,
  `~/workspace/bannon-all-games-tekken-vpw2-koc2-brick-test.cjs`
