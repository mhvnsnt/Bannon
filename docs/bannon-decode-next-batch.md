# Bannon — Decode next biggest batch, all games (Lane C, 2026-11-22/23)

Owner: mhvnsnt. Coordinator lane C. Decoder binary: K26Decode sha256
`08ed1272c8b2b4e243b567be0ad5e4347f9f537be37969fc8a012b1eb947dda2`
(.NET 8 SDK at `~/.dotnet`, `DOTNET_ROOT=$HOME/.dotnet`). Tier 0 / Sdb decodes
NOT re-run (Tier 0 done 2026-11-20; Sdb 714,104 strings, PR #227).

Status of this file: FINAL for this lane's active session (2026-11-23 ~03:05 UTC).
Background jobs still running in this persistent session when the lane
closed: VPW2 push loop (blocked on chunk-3 approval), indiv2 decode
(41/227 moves), parallel-lane MA decode (42/78 banks). Numbers below are
the verified state at close; the jobs' own progress files are the live
source of truth after that.

## 0. Scoreboard (final numbers at lane close)

| Bank | Decoded this lane | Verified this lane | Landed (repo) | Still blocked |
|---|---|---|---|---|
| VPW2 (6,291 clips) | 1,509 finished here (bank now 6,291/6,291) | 6,291/6,291 PASS | Branch `muse/vpw2-clips-land-2026-11-22`: chunks 1–2 of 25 pushed (751 files, read back live); chunks 3–25 await approval, NO PR opened yet | Approval for chunk 3+ push; wiring via move-execution seam (PR #130) + viewer proof (PR #147) still owed; nothing plays in a match yet except the chop |
| 2K26 MotionArea (in-hand banks) | 0 new here (parallel lane owns the decode: 42/78 banks, 2,670 landed at close) | 960/960 PASS (the 2 pre-decoded banks, verified here) | 0 pushed by this lane | Low-range banks (idle/walk/run candidates) not in sandbox; name join not fetchable via connector |
| 2K26 Individual Install named moves (1,232 clips, 227 moves) | 289 passed at close (41/227 moves, still running) | 289/289 PASS, 0 failed | 0 yet | Decode still running (~1.7 min/move) |
| 2K26 port packs (28 banks) | 0 new (214 already decoded + verified by a prior lane) | 0 new | 0 — 214 verified clips are NOT in the repo (0/214 overlap with the 232-hash repo manifest) | Landing only (snapshots) |
| 2K26 mod packs (Dexter + Golden) | 0 new (135 already decoded; PR #409 is MERGED, not open) | 0 new | PR #409 merged | — |
| 2K19 (973 clips) | 0 | 0 | 0 | §5 |
| Tekken King .tkmvst | 0 (NOT faked) | 0 | 0 | §6 |
| KoC2 | 0 | 0 | 0 | §7 |
| TNA iMPACT! | 0 | 0 | 0 | §8 |
| Def Jam FFNY | 0 | 0 | 0 | §9 |
| Wrestling Empire | 0 (no clip bank exists) | 0 | 0 | §10 |

What plays now: exactly what played before this lane — ONE clip, 2K26 motion
4662 'Reach - Chop' (PR #353). Every clip decoded/landed here is DATA until
it is retargeted onto Bannon's rig and wired through the move-execution seam
(PR #130, open). Do not claim any of it plays yet.

## 1. VPW2 — bank finished: 6,291/6,291 converted + verified

- Source bank: `~/workspace/bannon-big-batch/vpw2/bank/` — all 6,291 NPYs
  (western-heart teardown `virtual-pro-wrestling-2/animations/`, commit
  `fd055e8b`). Converter: `bannon-all-clips-100/vpw2_to_bannon.py`
  (aki_to_bannon v3.1, stance clip 1A92).
- State found on entry: the brief said 15 converted, but the workspace
  already held 4,362 manifest records + 86 unrecorded clip files (a parallel
  lane had been running the same resume script — the checkpoint grew from
  4,362 to 4,762 while this lane worked; one torn read of `VPW2_2BCB.json`
  mid-write by the other run was observed and later resolved — the file now
  parses, 88 keys).
- This lane ran `bannon-big-batch/tools/resume_vpw2_batch2.py` (Phase A
  verify-existing + Phase B convert-remaining, priority order): Phase A
  verified 19 existing OK (+1 torn-read error), Phase B converted 1,509/1,509
  with 0 failures.
- Final manifest `bannon-big-batch/vpw2/vpw2-manifest.json` (and
  `vpw2-manifest-partial.json`, identical): **total 6,291, passed 6,291,
  failed 0, 6,291 unique file_ids, 6,291 files on disk**
  (`bannon-big-batch/vpw2/clips/VPW2_*.json`, 100,903,465 bytes).
- Verification per clip (recorded in the manifest, not just asserted):
  keys count == source NPY frame count; dur == nframes/60; every joint value
  finite; bone rigidity max |bone − REST| ≤ 0.001 m (worst seen in this
  lane's run: 0.000119 m on the re-checked clip); floor min foot Y ≥ −0.001 m;
  rotation unwrap max jump ≤ 180°. Quaternion check: N/A for this format —
  Bannon VPW2 clip JSONs carry joint POSITIONS, not quaternions, and the
  source is int16 rotation channels. Do not report a quaternion result for
  VPW2.
- Known limits (from the 15-clip lane, unchanged): OM-x/z horizontal travel
  is dropped in v1 (locomotion/physics must supply it); dives can end
  mid-air (source clips do not include the landing); Superplex P1/P2 differ
  by 5 frames (40f vs 45f — handle at wiring time); stance 1A92 is the best
  empirical match, not a labeled stance clip; handedness unverified.
- Landing: branch `muse/vpw2-clips-land-2026-11-22` created from
  `muse/web-upgrade` head `58ce1c4f9e8f72a29fe1ddbf5b6280b9914e4174`.
  Target: `assets/moves/vpw2/clips/VPW2_*.json` (new dir — no `clips/`
  subdir existed remotely) + `assets/moves/vpw2/clips-manifest.json`.
  Staging: `~/workspace/bannon-vpw2-land-staging/` (byte-identical copy,
  100,903,465 bytes clips + 2,620,788-byte manifest). Snapshots ≤ 4.3 MB:
  25 chunks (24 clip chunks + manifest last). Sync record:
  `~/workspace/bannon-vpw2-land-staging.muse-github-snapshot-sync.json`.
  Pushed at lane close: chunk 1 (386 files, commit
  `344497169669844aeaa502aabc1e2fdb7aeaebd0`), chunk 2 (365 files, commit
  `d9a7c1ed058e5b4e52976c6d1e3165734a9737ba`) — READ BACK live off the
  branch: `assets/moves/vpw2/clips/` holds 751 files, VPW2_1A90 through
  VPW2_1D7E, all `VPW2_*.json`. Chunks 3–25 are queued in
  `bannon-decode-next-batch-scratch/push_vpw2_rest.sh` (background, still
  running) but BLOCKED on the chunk-3 `push_files` approval, requested
  02:43:36 UTC and still pending at lane close (foreground approval card;
  this lane cannot approve it). NO PR has been opened yet — open it once
  all 25 chunks land. If the loop dies, resume from the first unpushed
  chunk per the sync record (edit the `seq` range in the script — as
  written it starts at chunk 2, which is already pushed); already-pushed
  chunks must NOT be re-pushed.
- What this unblocks: the full VPW2 move library (1,101 clips used by the 98
  movesets, plus all 1,478 system clips) is now converted. Still owed before
  anything plays: PR + move-execution seam (PR #130) + viewer proof
  (PR #147).

## 2. WWE 2K26 MotionArea banks — inventory + checks done; decode owned by a parallel lane

- In hand in this sandbox: `bannon-2k26-extract-batch/mega-rars/` holds TWO
  mod-pack trees (GOO'S PATCH + PORTS PACK, 10-29 update) plus
  `scratch/ma-banks/` (2 banks). Files: 106 `.clips` files = **80 distinct
  bank contents by sha256** (61 GOO'S + 17 PORTS-differing + 2 scratch
  copies of 26000/40900 that differ from both packs). The two trees are NOT
  identical copies: 17 of 43 duplicate-name groups differ in bytes.
  Total bytes 836,385,864. One bank is EMPTY: `MotionArea_30000_31000.clips`
  (32 bytes, 0 entries).
- This lane ran `K26Decode --clipbankcheck` over every distinct bank
  (GOO'S: 61 banks, 16,467 entries, 5,117,740 samples, 0 failures;
  PORTS: 61 banks, 17,837 entries, 5,561,608 samples, 0 failures;
  every check `ok:true, exactBitConsumption:true`). Check outputs:
  `bannon-decode-next-batch-scratch/bankchecks/` and `bankchecks-ports/`.
  Distinct-bank entry total per the parallel lane's bank-checks.json:
  **78 banks, 25,454 entries, 7,735,414 samples** (78 = 80 minus the 2
  already-decoded scratch banks).
- Already decoded + verified before this lane: MotionArea_26000_26500
  (769 entries) + MotionArea_40900_41000 (205 entries) = 974 entries,
  960 unique files. This lane ran `verify_motionarea_fast.py` over them:
  **960/960 PASS, 0 failed, worst q-norm dev 3.3306690738754696e-16**
  (worst clip `00596C73C887B1AB`); report
  `bannon-2k26-extract-batch/motionarea/verification-report-motionarea.json`.
  Landed build exists as a script (`build_motionarea_landing.py`, not yet
  run — landing these 960 is ~700 MB ≈ 160 snapshots; staged, not pushed).
- Parallel lane: `bannon-2k26-extract-batch/decode_banks.py` (running since
  01:41, pid 28367) decodes the same 78 banks into
  `motionarea-mega/decoded/` (2.1 GB at last check). This lane STARTED its
  own MA driver (`decode_ma_all.py`, 78 banks) then STOPPED it once the
  duplication was found, to avoid double work + disk contention; its
  partial output (14 unique clips in
  `bannon-decode-next-batch-scratch/ma-landed/`, banks 10330 + 11400 done)
  is superseded by the parallel lane's output — do not double-count.
  Parallel-lane progress at lane close: 42 banks done, 2,670 new clips
  landed, 400 dups skipped, worst q-dev 3.3306690738754696e-16.
  [UPDATE at end.]
- Its "35 failed clips" are NOT real failures: every one is
  `{'hash': 'manifest', 'reason': 'ok/finite'}` — its verifier globs
  `*.json` in the staging dir and trips on its own `manifest.json`.
  Zero real (16-hex-hash) clip failures in its manifest.
- Idle / walk / run loops + strike/slam library: NOT identifiable from any
  name source in hand. `assets/moves/2k26/animit-coverage.json` (fetched
  live, 3,813 B) has only aggregates — no per-motion names.
  `assets/moves/2k26/animit-motion-map.json` (4,012,082 B) is too large for
  the GitHub connector's text display ("too large to display — use the
  download URL", whose token is redacted), and `gh` is NOT logged in here,
  so it could not be fetched in this sandbox. The low-range banks most
  likely to hold locomotion/system clips (MotionArea_00023_00028,
  00028_00154, 00760_00975, 01000_01300 — in the coverage file's
  `in_hand_banks` list of 13) are NOT in this sandbox at all: the in-hand
  mega-rars banks start at motion 10330. Exact unblock: (a) git-authed
  machine fetch of `animit-motion-map.json` (or the 13 in-hand banks) to
  map idle/walk/run/strike/slam motion IDs, or (b) VM pull of the
  low-range MotionArea banks. Do NOT guess motion IDs from ranges.
- The 5,890 bank-not-extracted rows and 6,100 non-convertible rows from the
  coverage file are unchanged by this lane (VM pull / disk-gated, and
  facial/camera/non-skeleton respectively).

## 3. WWE 2K26 Individual Install named moves — 1,232 clips, 227 moves (decoding)

- Found while inventorying: besides the 14 `.clips/`-dir moves found first
  (50 files), the Individual Install trees hold `Clips/` (capital C)
  folders per move. Total: **1,232 standalone `.clip` files, 227 named
  moves** (e.g. Diamond Head (KOC 2), Emerald Flowsion Kai (KOC 2),
  Kawada Driver (KOC 2), Original Tiger Driver '91 (KOC 2),
  Ore Ga Taue! (KOC 2), 21 Plex, Claymore 3/4, Cross Rhodes 5–9,
  Hidden Blade 1–4, Dodge 1–17, GTS 5–7, Double GTS 2, Buckshot Lariat 2).
  Motion IDs 63067–64167. These are NAMED moves — including KoC2 ports
  delivered as 2K26 clips.
- Method (`decode_indiv2.py`, resumable, checkpointed per move): group by
  move → structural pre-check per clip (`build_banks.check_clip`) → one
  `.clips` bank per move → ONE `K26Decode --decodebank` per move →
  single-pass verify+land (ok/finite, frames/tracks vs header, bone count
  == tracks, t/q length == frames, all finite, every q unit-norm
  |q|−1 ≤ 1e-6) → rounded landed JSONs (t 4dp / q 6dp + move_name /
  motion_id / source_file) in
  `bannon-decode-next-batch-scratch/indiv2/landed/`. A first attempt
  (one .NET start per clip) was killed after 7 files — ~5 s startup per
  clip × 1,232 was too slow; the bank-per-move approach replaced it.
- Progress at lane close: 41/227 moves done, 289 clips passed, 0 failed,
  276 unique landed files in `indiv2/landed/` (still running in background,
  ~1.7 min/move — roughly 5 more hours at that pace; progress file
  `indiv2/progress.json` is the live source of truth).
- HASH COLLISION — format finding, not a bug in the clips: `clip_hash` is
  the FNV-1a-64 of the bracket id ONLY, so two motions can share one hash
  with DIFFERENT frames. Found in Buckshot Lariat 2: motions 60026 and
  60027 both ship `[45530a050]` (221f vs 241f), `[42077a080]` (123f vs
  147f), `[42077b080]`, `[42077b010]` — 4 colliding pairs. `--decodebank`
  writes both variants to one `<hash>.json` (last wins), so the verifier
  correctly failed the first 4 (frames/tracks mismatch). Fixed in the
  driver: colliding-but-different variants are decoded per-clip with
  `--decodeclip` and landed as `<hash>_m<motion_id>.json` (8 such files
  for Buckshot; re-run result 12 pass / 0 fail). Identical twins (same
  frames/tracks/bytes, e.g. `[45530a000]` 311f both) share one file, as in
  the H-Bomb precedent. The same caveat applies to the MotionArea banks
  and the parallel lane's decoder: any hash with two different frame
  counts loses a variant unless handled per-motion — flag it there; do
  NOT assume `clip_hash` is a unique key anywhere.
- Not landed yet (0 pushed). Landing these (~1.2 GB landed) is ~280
  snapshots at 4.3 MB — staged for follow-up; the KoC2-port moves are the
  first landing candidates.

## 4. 2K26 port packs + mod packs (already decoded)

- Port packs (Elias 10 + Enzo & Cass 12 + Finn Balor 5 + Too Cool 1 = 28
  `.clips` banks): 247 bank entries, **214 unique clips, 214/214 PASS,
  0 failed**, worst q-norm dev 3.3306690738754696e-16
  (`bannon-big-batch/portpacks/verification-report.json`,
  `portpacks/decoded/`, `portpacks/raw/`). "Landed: 214" in that report
  means workspace-landed only. Checked live this lane against the repo
  manifest (`assets/moves/2k26/clips-animit/clips-manifest.json`,
  234 rows / 232 hashes): **0/214 portpack hashes are in the repo.**
  Landing them is snapshots-only work, not decode work.
- Mod packs (Dexter + Golden Modders): 135 unique clips decoded + verified
  by a prior lane. **PR #409 is CLOSED, MERGED True** (verified live this
  lane — the brief's "PR #409 open" is stale). Repo manifest now reads
  234 rows / 232 files / 217,554,436 bytes (97 stock + 137 mod rows).
  Nothing to re-do here.

## 5. WWE 2K19 — 0 decoded here

- What exists: the 973-clip Bannon-format bank is already in the repo
  (`assets/moves/clips/*.json`); the YANM motion manifest
  (`assets/moves/2k19/motion-manifest.json`, 1,000 motions: 873 non-empty,
  127 empty) holds STRUCTURE only — keyframe VALUES not decoded.
- Decoder code IS in hand in this workspace, contrary to the stale
  "PAC unpacker missing" line: `bannon-other-games-extract-scratch/` holds
  `pac_unpack.py` (604 lines, HSPC/SHDC/EPAC/EPK8 + ZLIB/BPE/OODL) and
  `yanm_decode.py` (247 lines, Part A Euler keyframes, 1 unit = 360/256°,
  dt-summing validated 197/200 sampled clips) + `yanm.py`, `yuke_bpe.py`,
  `oodle_krk.py`. Usage: `yanm_decode.py <clip.yanm> [--json]`.
- Exact blocker, in plain words: there are NO `.yanm` files in this
  sandbox (filename search clean), and the 2K19 motion data in the repo is
  ~1,059 unidentified Yuke's sub-blocks (`.bin`, mostly motion data) inside
  the 285 MB split archives under `assets/2k19-packs/` (25 MB parts —
  binary, cannot come through the text-only GitHub connector) plus the
  `entrance-full` dir. The `.bin` blocks have not been identified as YANM
  yet, and Oodle Kraken decompression needs the `ooz` tool built on Linux
  (per PULL.md). Unblock: a git-authed machine pulls the packs (or the
  unpacked `.bin` blocks), identifies `.bin` → YANM, then `yanm_decode.py`
  runs over them. No 2K19 clip was decoded or faked here.

## 6. Tekken — King .tkmvst, 0 decoded here (NOT faked)

- The King extraction exists ONLY as a GitHub Actions artifact (run
  44858568891, artifact `king-tkmvst`, 13.7 MB, sha256 `613826d7…`,
  file `T7_King.tkmvst` 15,773,258 B, TKM21.0, CRC32 ok, 2,787 moves,
  4/10 throw clips PASS). It is NOT in the repo on main and NOT in a
  release; it expires ~2027-02-19.
- Exact blocker, in plain words: downloading a GitHub Actions artifact
  needs GitHub authentication, and there is none usable in this sandbox —
  `gh` is installed but NOT logged in ("You are not logged into any GitHub
  hosts"), and the GitHub MCP connector has no artifact-download tool.
  Unblock: on a git-authed machine (or after `gh auth login`), run
  `gh run download 44858568891 -n king-tkmvst -R mhvnsnt/western-heart`,
  then re-extract with `--compression none` (the extracted `.tkmvst` is
  LZ4 type 1 and `tkmvst_to_wh.py` refuses it), then decide a durable home
  before the artifact expires. The 383 Tekken IK clip JSONs already in the
  repo are unchanged (partial: single-fighter only, receiver positioning
  absent, root x/z dropped in converter v1).

## 7. King of Colosseum II (KoC2) — 0 decoded

- State: 16,660 MVS files, 8,205 distinct contents, 271 moveset slots, no
  move table. MVS bitstream UNCRAKED. What is in hand: spec notes only
  (`bannon-predecoded/koc2-000-001-spec-notes.md`, XentaxWiki 000/001
  archive format: LE header, per-entry offset/block-size/uncompressed-size/
  type/compression-flag, some files LZSS; TIM2 decompression works but
  byte-exact recompression does not yet). No KoC2 data or tool was
  downloaded here. The KoC2 ISOs live in Western Heart PR #1814 (open,
  81,672 files, 4 ISOs in 47×99 MB pieces each) — not in this sandbox.
- Exact blocker, in plain words: the MVS motion bitstream has never been
  decoded by anyone on this project. The next step is to disassemble the
  KoC2 motion loader (ELF MotionBase loader xref 0x1189B8 is the known
  lead) or find known-plaintext, which needs the KoC2 game files (ELF/ISOs
  from PR #1814) plus a disassembler — a VM/Windows job, not a sandbox
  batch. Nothing was decoded or faked here. Note: the Individual Install
  KoC2-port moves in §3 (Diamond Head, Emerald Flowsion Kai, Kawada
  Driver, Original Tiger Driver '91, Ore Ga Taue!) ARE KoC2 moves — but
  delivered as 2K26 clips, not decoded from KoC2 files.

## 8. TNA iMPACT! (PS2) — 0 decoded

- In hand in this sandbox: the full 3.5 GB rar (36 pieces, hashes OK) and
  the extracted ISO (3,780,509,696 B, 981 files). The animation bank is 5
  ANIM WADs, 12,080,320 B total: `BASEANIM.WAD` 7,485,760 /
  `SPOOLED.WAD` 3,581,648 / `BRAWANIM.WAD` 404,384 / `ACROANIM.WAD`
  346,544 / `GRAPANIM.WAD` 261,984 (`ANIMATIO.WAD` is 0 bytes).
- Measured this lane: each WAD starts with a 16-byte ASCII name header
  (`BASE`, `SPOOLED`, `ACROBRAW`, `ACROGRAP`, `ACRO`) — a name table,
  not a magic number. Internals unparsed; no per-clip count exists.
- Exact blocker, in plain words: no WAD/animation decoder exists for
  these files. The next step is to reverse the WAD container (and the
  `TNAPOV.ELF` motion loader, via Ghidra) — a RE job, not a batch decode.
  PR #382 (Bannon, open DRAFT, text only) and PR #1818 (Western Heart,
  open) are unchanged by this lane.

## 9. Def Jam (Vendetta / Fight for NY) — 0 decoded

- In hand: `assets/moves/def-jam/` holds specs (`EAGL-FORMAT-SPEC.md`,
  41,542 B; `EAGL-FORMAT-ANALYSIS.md`), `ANIMATION-FINDINGS.md`,
  `INDEX-motion.csv` (759 rows: 306 `.ord` + 306 `.orl` + 143 `.mnl`),
  `INDEX-models.csv`, `TEARDOWN.md`. The repo `motion/` directory is
  EMPTY (0 entries) — the 306 `.ord` / 306 `.orl` motion files are NOT in
  the repo; the index describes the disc. FFNY motion bank per the
  findings doc: `MOTION/WRES_ALL.VIV` (64 MB), sets `wres001`–`wres141`,
  move DB `MOTION/MAIN_ALL.DAT` magic `WAZA`, 676 named moves.
- Exact blocker, in plain words: there is no Def Jam → Bannon clip
  decoder, and the motion files themselves are not in hand — they live on
  the owner's SLUS-20639 disc, which is not in this sandbox. Unblock:
  get the disc (or its `MOTION/WRES_ALL.VIV`), then build the
  `.orl`→Bannon decoder from the EAGL spec. Nothing decoded or faked here.

## 10. Wrestling Empire (MDickie) — 0 decoded

- There is no WE clip bank anywhere: no `.clip`/animation files exist for
  it in the workspace or the repo. What exists is decompiled C# engine
  logic (PR #140, open) and the WECCL source (`bannon-predecoded/WECCL/`,
  incl. `Animation/` parser code) — a content-loader, not a clip bank.
- Exact blocker, in plain words: a Unity Animator → Bannon clip JSON
  pipeline does not exist and there is no animation data to feed it. That
  pipeline is its own build, not a decode batch.

## 11. Other banks noted (no change this lane)

- WWF No Mercy: 499 Bannon JSON clips already in the repo
  (`assets/moves/no-mercy/clips/`); not re-counted, not re-decoded.
- Urban Reign 1,151 / WMXIX 170 / MDickie 191: indexed counts from prior
  lanes; no decode attempted here.
- 2K26 CaeAdvanced (707 rows) + reversals (2,353 rows): parsed records,
  not landed clips; reversals live in `reversals.clips` (2,432 records, no
  header motion IDs) and are not decodable by motion ID.

## 12. Files produced by this lane

- Record: `~/workspace/bannon-decode-next-batch.md` (this file).
- VPW2 landing staging: `~/workspace/bannon-vpw2-land-staging/`
  (+ sync record `~/workspace/bannon-vpw2-land-staging.muse-github-snapshot-sync.json`).
- VPW2 chunk plan: `~/workspace/bannon-decode-next-batch-scratch/vpw2-land-chunks.json`.
- MA bank checks: `~/workspace/bannon-decode-next-batch-scratch/bankchecks/`
  (61 GOO'S) + `bankchecks-ports/` (61 PORTS).
- MA driver (stopped — duplicate of the parallel lane):
  `~/workspace/bannon-decode-next-batch-scratch/decode_ma_all.py`,
  progress `ma-decode-progress.json`, partial landed `ma-landed/` (14 clips).
- Individual Install decode: `~/workspace/bannon-decode-next-batch-scratch/decode_indiv2.py`,
  banks `indiv2/banks/`, landed `indiv2/landed/`, progress `indiv2/progress.json`,
  manifest `indiv2/indiv-manifest.json`.
- MotionArea verification report (this lane's run):
  `~/workspace/bannon-2k26-extract-batch/motionarea/verification-report-motionarea.json`.
- Repo manifest snapshot used for overlap checks:
  `~/workspace/bannon-decode-next-batch-scratch/repo-manifest.json` (from
  `muse/web-upgrade`, 234 rows).

## 13. Corrections to the brief (verified live this lane)

- PR #409 is CLOSED + MERGED (not open). The 135 mod clips are landed.
- The brief's "VPW2: 15 converted" was stale on entry: 4,362 + 86 were
  already converted in the workspace; this lane finished the bank.
- The brief's "118 MotionArea banks" counts files including duplicates and
  `.clips` DIRECTORIES: the true count is 106 `.clips` files = 80 distinct
  contents (plus 14 Individual Install `.clips` directories holding 50
  loose files, and 1,182 more named `.clip` files under `Clips/` folders —
  1,232 total, §3). The two mega-rars trees (GOO'S vs PORTS) differ in 17
  banks; the scratch 26000/40900 copies differ from both packs.
- "Portpacks 135 mod clips landed (PR #409 open, 137 rows)" conflates two
  things: the 135 mod clips (PR #409, merged) and the 214 portpack clips
  (decoded + verified, NOT in the repo).
- The 2K19 "PAC unpacker missing" line is stale for this workspace:
  `pac_unpack.py` + `yanm_decode.py` exist here; what is missing is the
  `.yanm`/`.bin` data itself (binary pull needed).
