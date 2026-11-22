# Lane G (pull-nm-2k19) — DONE

**PR: https://github.com/mhvnsnt/Bannon/pull/294** — open, mergeable: True
(mergeable_state: unstable — a status check, not a conflict).
Branch `muse/pull-nm-2k19` @ `b3c4078b94f9`, base `c2d6ab30` (2 commits).
235 changed files, +515,657 / −1.

## What landed

- **CAW catalog**: 3,043 parts (243 NM + 2,690 WMXIX + 110 2K19) +
  32-category slot map + NM CAW sources + 2K19 CNPC/CNCT + 126 WMXIX OBJs.
- **Motion indexes**: NM full-bank manifest (5,787 clips, 545 converted) +
  2K19 motion manifest (1,000 .bins, all sha256'd) + WMXIX testbed
  (70-bone skeleton + 5 anims) + provisional moves (169).
- **Tools**: `tools/nm-2k19/` (2K19 PAC/YOBJ/YANM toolchain — complementary
  to 2K26 pipes, not a second pipeline — + converters, NM parser,
  AKI→T3, WMXIX assembler/bonemap, YANM research, builders, harness).
- **Bricks**: `BANNON_CUSTOMIZE_NM_2K19` (catalog merge + parts/hair
  providers, honest no-op until the CUSTOMIZE engine lands) and
  `BANNON_CLIPS_NM_2K19` (lookup mirroring BANNON_CLIPS2K26), appended
  byte-identically to both engine HTMLs.

## Verification

- Harness 68/68 pass. Gitleaks clean. **235/235 blobs verified on origin.**
- Bricks: markers exactly once per HTML, appended tails byte-identical
  (sha256 `1d396e666b4dd3b4`), original bytes intact as prefix.

## Held / follow-ups

- **NM .npy clip pack HELD** by an execution-risk flag on the bulk binary
  fetch. Manifest carries per-clip WH source + blob SHA; resumable
  builder at `tools/nm-2k19/build_nm_clip_pack.py` (needs 2 API sessions,
  5,787 requests vs the 5,000/hr limit).
- Follow-ups: NM conversion batches 2+ (5,242 clips), YANM keyframe
  decode, geometry conversions (OBJ→GLB + rig, YMG, CNPC), W7 WMXIX
  move identification. All documented in `docs/pullin-nm-2k19/PULL.md`.

## Workdir

`~/workspace/bannon-pullin-all/pull-nm-2k19/` — `data/` (payload),
`src/` (bricks + harness), `builders/`, `stage/`, `api_tree/`,
`PUSH_RESULT.json`, `PR_RESULT.json`.
