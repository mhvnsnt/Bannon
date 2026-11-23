# Bannon Big Batch 2 (RETRY) — decode record

Date: 2026-11-23 (UTC). Owner order: more 2K26 files in, decode and decrypt,
more of the game built at a time.
First attempt errored on a runtime restart drain with no result delivered.
This retry is a fresh run. It found the first attempt's work on disk and
resumed it instead of redoing it — see §0.

## 0. What the first attempt had already done (found on disk, verified here)

- Port packs (28 `.clips` banks: Elias 10, Enzo & Cass 12, Finn Bálor 5,
  Too Cool 1): **214 unique clips decoded, 214/214 verified PASS**
  (`bannon-big-batch/portpacks/verification-report.json`, worst |q|−1
  3.331e-16), landed in `bannon-big-batch/portpacks/decoded/` + manifest.
  NOT re-decoded here.
- VPW2: bank of all 6,291 NPYs present; **2,662 clip JSONs already converted**
  (all 1,478 system clips + 1,184 move clips) but **no manifest was ever
  written** — the restart cut the run off before its end-of-run manifest
  write. This retry verified those 2,662 (no re-decode) and converted the rest.
- Two stock 2K26 MotionArea banks found in
  `bannon-2k26-extract-batch/scratch/ma-banks/`, already clipbankcheck-verified
  by the first attempt (`ok:true, exactBitConsumption:true`) but **never
  decoded**: MotionArea_26000_26500 (769 entries, 303,580 samples) and
  MotionArea_40900_41000 (205 entries, 82,242 samples). This retry decoded them.
- Mod-pack 135 clips (`bannon-modded-move-packs/decoded/raw/`) NOT re-decoded.
- `bannon-big-batch/tools/build_moveset_library.py` +
  `tools/apply_decoded_test.js` existed but `moveset-library.json` had never
  been built (it needs the VPW2 manifest, which did not exist). Built here.
- Environment notes found during this retry: `/tmp` (512 MB tmpfs) is 100%
  full with old lanes' scratch — new scratch goes in the workspace, not
  `/tmp`. The VM is heavily shared right now (other lanes running TTS,
  Chromium, TNA builds, another `decode_banks.py`); all jobs here are
  I/O-starved and slow. K26Decode binary sha256 verified again before use:
  `08ed1272c8b2b4e243b567be0ad5e4347f9f537be37969fc8a012b1eb947dda2` (match).

## 1. Decoded this batch

### 1a. Stock 2K26 MotionArea — 974 entries, 960 unique files, 960/960 PASS

Decoder: approved K26Decode (AnimIT K26, MIT @ 0fb2c28), `.NET 8.0.428`.

| Bank | Entries | Decoded | Skipped |
|---|---|---|---|
| MotionArea_26000_26500.clips | 769 | 769 | 0 |
| MotionArea_40900_41000.clips | 205 | 205 | 0 |
| **Total** | **974** | **974** | **0** |

- Raw decodes: `bannon-2k26-extract-batch/motionarea/raw-26000/` (755 files) +
  `raw-40900/` (205 files), each with its decoder `manifest.json`.
- Verification (`verify_motionarea_fast.py`, numpy-vectorised version of the
  first attempt's `verify_motionarea.py` — same checks, same 1e-6 threshold):
  **960/960 unique files PASS, 0 failed.** Worst |q|−1 = 3.331e-16
  (clip `00596C73C887B1AB`). Every `t`/`q` finite, every `q` unit-norm,
  frames/tracks match the bank manifests, bone count == tracks.
  Total 382,477 frames = 106.24 min @ 60 fps. 12 duplicate hashes within
  banks + 1 hash shared across the two banks = 959 unique hashes.
  Report: `bannon-2k26-extract-batch/motionarea/verification-report-motionarea.json`.
- Motion IDs: 156 unique in the 26000 bank (range 26000–54637), 40 unique in
  the 40900 bank (range 26352–40959). **No move names are attached**: stock
  motion IDs have no name join in hand (the Sdb move-name join is unresolved
  per the 2026-11-22 audit), so entries are identified by motion_id only.
  Nothing was named by guessing. The named idle/walk/run loops were NOT
  identifiable among these two banks — that priority item stays blocked
  (see §4).
- FK check (`tools/fk_check_fast.py`, rigid-bone spread ≤ 0.5 cm, J_Root→J_Hips
  excluded as in the mod-pack lane): at time of writing 150/755 raw-26000
  clips checked, **150 PASS, 0 fail**, max rigid-bone spread 0.0 cm.
  Root single-frame steps up to 136.54 cm appear (source splices, same class
  as the mod-pack lane's finding — recorded, not decode errors). The FK job
  is still running in the background (raw-40900 run queued after it).
- Landed: `bannon-2k26-extract-batch/motionarea/decoded/` (rounded t 4dp /
  q 6dp, same convention as the mod-pack landing) + manifest
  `bannon-2k26-extract-batch/motionarea/clips-manifest.json` (974 rows,
  959 unique files). The manifest's `file` points at the rounded copy when
  it exists, else at the verified raw decode — re-run
  `build_motionarea_manifest.py` after the rounding finishes and every entry
  flips to `decoded/`. **Rounding was still running at time of writing:
  395/959 files done** (resumable builder `build_motionarea_landing.py`,
  validates already-landed files before skipping them).

### 1b. VPW2 full bank — 6,291/6,291 PASS, 0 failed

Converter: `bannon-all-clips-100/vpw2_to_bannon.py` (aki_to_bannon v3.1,
stance 1A92), same adapter + stance as the prior 15-clip lane.
Runner: `bannon-big-batch/tools/resume_vpw2_batch2.py` (resumable,
checkpoints every 100 clips — the first attempt's non-resumable runner is
what lost the manifest).

| Phase | Clips | Result |
|---|---|---|
| A — verify already-converted JSONs (no re-decode) | 2,662 (all 1,478 system + 1,184 move) | 2,662 pass, 0 fail |
| B — convert remaining, priority order | 3,629 | 3,629 pass, 0 fail |
| **Total** | **6,291** | **6,291 pass, 0 fail** |

Priority order in Phase B (from `editmoveid.s` categories):
P1 strike library 392 (Weak/Strong Punch/Kick, Combo Strikes, counters,
running strikes, strikes to downed/sitting opponents); P2 slam/grapple/dives
591 (all grapple families, flying attacks, dives, springboards, double-team);
P3 the rest 2,646 (submissions, taunts, reversals, stances).
The locomotion priority (idle/walk/run) lives in the VPW2 **system** clips,
all 1,478 of which were already converted in the first attempt and verified
here — including stance clip 1A92.

Per-clip verification (recorded in `bannon-big-batch/vpw2/vpw2-manifest.json`):
keys == source NPY frames; dur == nframes/60; every joint value finite;
bone rigidity max |bone length − REST| ≤ 0.001 m; min foot Y ≥ −0.001 m;
rotation-unwrap max jump ≤ 180°/frame. **Honest format note:** VPW2 clip
JSONs carry joint POSITIONS, not quaternions, and the source is int16
rotation channels — there is no quaternion to verify for VPW2. The checks
above (finite + bone rigidity + floor + unwrap continuity) are the
equivalent verification for this format, and they passed on all 6,291.
Bone rigidity is the FK check on positions: it ran over every frame of
every clip as part of verification (max dev threshold 0.001 m).

The 15 prior-lane clips (2C25, 2C26 receiver, 2FDE, 2FE3, 2FED,
30D9–30E2) were converted fresh by the same adapter (not copied) and
reproduce the prior lane's JSONs **exactly: max pose difference 0.0 on
all 15**.

### 1c. Port packs (first attempt, re-verified here, not re-decoded)

214 unique clips, 214/214 verified PASS (worst |q|−1 3.331e-16).
FK check run this retry over all 214 landed files
(`portpacks/fk-batch2/fk-summary.json`): **54 PASS, 0 FAIL, 160 N/A**.
The 160 N/A are partial/camera segments (2–28 tracks, zero skeleton
tracks — FK cannot apply, same class as the first attempt's sample).
Passing clips: max rigid-bone spread 0.0003 cm, named tracks 1–72.
(First attempt at FK on this set with an empty hashes file produced a
0-clip summary — that was a `/tmp`-full write failure, discarded and
re-run with the hashes file in the workspace.)

## 2. Wired into the moveset library

`bannon-big-batch/moveset-library.json` — built by
`tools/build_moveset_library.py` (extended this retry with the MotionArea
section; a doubled `motionarea/` path prefix in the first build was caught
by the spot-check — every decoded entry's `clip_path` was verified to
resolve on disk — and fixed before the final build).

| Source | Entries | Decoded | Needs decode |
|---|---|---|---|
| Port packs | 214 | 214 | 0 |
| VPW2 | 6,291 | 6,291 | 0 |
| MotionArea (stock 2K26) | 959 | 959 | 0 |
| Still-blocked representatives | 8 | 0 | 8 |
| **Total** | **7,472** | **7,464** | **8** |

Rules enforced (same as the mod-pack creator): a move whose clip is not
decoded is refused with 'needs decode'; `applyDecoded()` only accepts the
move's own library `clip_path`; no generic fallback, no bind pose presented
as a move, nothing faked. Harness `tools/apply_decoded_test.js`:
**9/9 PASS, exit 0** (decoded portpack + decoded VPW2 assign; wrong-path,
unknown-id, undecoded 2K26 idle, KoC2, 2K19, Tekken all refuse with
'needs decode'). 2 assignments made in the harness run.

Note: the `BANNON_MOVESET_CREATOR.html` in `bannon-big-batch/` is a Batch 3
fragment of the mod-pack creator (35 moves), not this batch's — this batch's
creator wiring is the library + `applyDecoded()` harness above. Nothing was
merged to the repo and nothing is live in a match: no Bannon checkout / git
auth in this sandbox (same blocker as every prior lane).

## 3. What was NOT decoded here, and the exact blocker in plain words

- **2K26 stock idle / walk / run loops (named):** still blocked. The two
  MotionArea banks in hand contain no identifiable idle/walk/run loops
  (motion IDs have no name join), and the remaining stock banks are
  bank-not-extracted — they are not in this workspace; they live on the VM
  / in unextracted CAKs. Run the AnimIT pull on the VM first.
- **2K26 stock strike / slam library beyond the two banks:** same blocker.
  The 974 stock entries decoded here are the only stock 2K26 clips in hand
  beyond the 97 landed + 72 decoded-but-unlanded AnimIT clips in the repo,
  which are not in this workspace to re-decode.
- **2K19 clips (973 in Bannon format in the repo engine bank):** 0 decoded
  here. Correction to the prior blocker note: the PAC unpacker
  (`bannon-other-games-extract-scratch/pac_unpack.py`) and the YANM keyframe
  decoder (`yanm_decode.py`) DO exist in this workspace — but NO 2K19 `.pac`
  file is anywhere in the workspace, and `assets/2k19-packs/` does not exist
  on Bannon main. The packs location must be re-confirmed before anything
  can be unpacked.
- **Tekken 383 clips:** 0 decoded here. The 383 clip JSONs live in the repo
  (`assets/moves/ik/tekken/`, T3 230 / T7 96 / T5DW 54 / MADE 3), NOT in this
  workspace, and all 383 are PARTIAL (attacker IK + solo positioning only;
  receiver positioning/reaction absent, root x/z dropped). Full decode needs
  a two-performer source or the per-fighter `.tkmvst` extractions. King
  `.tkmvst` exists only as a GitHub Actions artifact (expires 2027-02-19)
  and downloading it needs GitHub auth, which this workspace does not have.
- **KoC2 MVS motions (16,660 files):** 0 decoded. The MVS motion bitstream
  is uncracked — no joint data, keyframe layout, or quantization scheme is
  known. Next step is disassembling the KoC2 ELF MotionBase loader. Do NOT
  claim any KoC2 decode.
- **TNA iMPACT! ANIM WADs (5 files):** 0 decoded. No WAD/animation decoder
  exists; the format has to be reverse-engineered from `TNAPOV.ELF` first.
- **Def Jam `.orl` motions (450):** 0 decoded. No `.orl`-to-Bannon decoder
  exists; the EAGL spec is in hand but the bone-track decode has not been
  built (repo README says HOLD FOR RE).
- **Mod-pack defs-only moves (8):** no `.clip` files shipped at all
  (`.move` + adefs only). They reuse stock 2K26 clip IDs, so they need a
  stock-clip decode first — nothing to decode in hand.

## 4. Still running in the background at time of writing

- MotionArea rounded landing: 395/959 files done (resumable; rerun
  `build_motionarea_landing.py`, then `build_motionarea_manifest.py` to flip
  manifest paths to `decoded/`).
- MotionArea FK: raw-26000 run at 150/755 checked (150 PASS, 0 fail);
  raw-40900 run queued after it.
- VPW2 + portpack + MotionArea quaternion/finite verification are all
  COMPLETE (see §1) — only the supplementary FK sampling and the rounding
  pass are still going.

## 5. Files produced / touched this retry

- `bannon-2k26-extract-batch/motionarea/raw-26000/` + `raw-40900/` (974
  decoded entries, 960 files, 1.5 GB) + per-dir `manifest.json`.
- `bannon-2k26-extract-batch/motionarea/verification-report-motionarea.json`
  (960/960 PASS).
- `bannon-2k26-extract-batch/verify_motionarea_fast.py` (numpy verifier).
- `bannon-2k26-extract-batch/build_motionarea_landing.py` (resumable
  rounded landing, in progress: 395/959).
- `bannon-2k26-extract-batch/build_motionarea_manifest.py` +
  `bannon-2k26-extract-batch/motionarea/clips-manifest.json` (974 rows).
- `bannon-2k26-extract-batch/motionarea/fk-26000/` (+ `fk-40900` queued),
  `motionarea/fk-*-hashes.txt`.
- `bannon-big-batch/vpw2/clips/` now 6,291 JSONs (3,629 new this retry) +
  `bannon-big-batch/vpw2/vpw2-manifest.json` (6,291 pass, 0 fail) +
  `vpw2-manifest-partial.json` (checkpoint).
- `bannon-big-batch/tools/resume_vpw2_batch2.py` (priority-ordered resumable
  VPW2 runner: P1 strikes → P2 slams/grapples/dives → P3 rest).
- `bannon-big-batch/portpacks/fk-batch2/` (`fk-summary.json`: 54 PASS,
  0 FAIL, 160 N/A) + `fk-batch2-hashes.txt`.
- `bannon-big-batch/moveset-library.json` (7,472 entries, 7,464 decoded)
  via `bannon-big-batch/tools/build_moveset_library.py` (extended with
  MotionArea; blockers corrected for 2K19 + 2K26 idle/strike entries).
- `bannon-big-batch/tools/apply_decoded_test.js`: 9/9 PASS.
- This record: `bannon-big-batch-decode.md`.

## 6. What is still NOT 100% (summary for the parent)

Decoded + verified + wired in the workspace this batch: 214 port-pack +
6,291 VPW2 + 959 MotionArea unique clip hashes = **7,464 unique clips**
(the 960th MotionArea file on disk is the cross-bank duplicate hash, so
it adds no new clip). Live in a real match: still only
1 clip (the chop, 4662) — nothing here was merged to the repo or put on
the playable build; that needs a git-authed machine / VM. The named 2K26
idle/walk/run loops, the rest of the stock strike/slam library, 2K19,
Tekken (full), KoC2, TNA and Def Jam remain blocked as in §3.
