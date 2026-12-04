# Bannon clips push — Lane C: PORT PACKS through toBannonClip

Date: 2026-11-23. Lane C record. Workspace only — NOT in the repo, NOT live.
Staging dir: `~/workspace/bannon-clips-all/portpack-converted/`
Runner: `~/workspace/bannon-clips-all/convert_portpacks_laneC.js`
Manifest: `~/workspace/bannon-clips-all/portpack-convert-manifest.json`
Convert log: `~/workspace/bannon-clips-all/convert_2026-11-23.log`
Verification: `~/workspace/bannon-clips-all/verify_portpack_converted.js` +
`~/workspace/bannon-clips-all/verify_portpack_converted.json`

## 0. Status

**DONE — conversion finished 2026-11-23 13:49:39 UTC, verification passed
13:52:40 UTC (all checks).** Workspace only — NOT in the repo, NOT live.
Converted **996** / refused **211** / accounted **1,207 of 1,207** source
clip files. Output: 996 files, 544 MB (568,116,719 B).

## 1. State of the port packs (confirmed from disk, this lane)

- 30 banks, **1,221 entries** per `bannon-all-clips-100/portpack-banks-manifest.json`
  (749,840 samples, `all_exact: true`) and per-bank check files
  `bannon-all-clips-100/portpack-checks/*.json` (all `ok:true`,
  `exactBitConsumption:true`).
- **1,207 clip JSONs on disk** (2.0 GB) + 30 `manifest.json` files = 1,237 JSON
  files total, counted with `find` (no parse). Per-bank file counts match
  the decode manifests in every bank except one (see below).
- The 1,221 → 1,207 gap (14) is fully explained, from the manifests alone:
  `golden-modders-move-weapon-pack__MotionArea_26000_26500/manifest.json`
  lists 769 clips but only **755 unique clip_hashes** (12 duplicated hashes,
  14 extra rows) — the decoder wrote one file per hash, later rows
  overwrote earlier ones. All other 29 banks: listed == files on disk.
  Total listed 1,221, files 1,207. No clip is missing; 14 rows are
  same-hash duplicates inside the golden 26000 bank.
- Decode log (`bannon-all-clips-100/portpack-decode.log`, 2026-11-23 02:41–02:56
  UTC): 1,205 entries decoded this run (0 skipped) + too-cool-victory's 16
  skipped as already decoded = 1,221 entries.
- Shape, sampled this lane (3 files only — a full re-parse was the
  in-flight job's work, see §2, not redone here):
  - `EliasPorts__1031964/FB9EEF9736797E63.json` (motion 65535, 418f, 73 tracks)
  - `golden-...-26000_26500/43E0C8484BA956B2.json` (motion 26000, 270f, 64 tracks)
  - `EliasPorts__1031964/1E832E9FC6284A8C.json` (motion 65535, 1601f, 7 tracks)
  - All three: keys `bones, clip_hash, duration_s, finite, fps, frames,
    motion_id, ok, reduced, tracks, used_bits`; `motion_id` present;
    `bones` present (73 / 64 / 7); `ok:true`, `finite:true`; bone `t`/`q`
    lengths == frames; 175 sampled values per file, 0 non-finite.
- Skeleton ref `bannon-models-fighting/skeleton_ref_26.json`: **166 joints**,
  includes `J_Root` and `J_Hips`. The fix's joint map + FK use it as the
  rest pose (see §3).
- Note: `FB9EEF9736797E63` exists in BOTH Elias banks with different frames
  (418f in 1031964, 450f in 1031965) — same hash, different clip. Converted
  once per bank; the landing manifest must keep bank-qualified paths.

## 2. Coordination with the in-flight work (not redone, not touched)

- **Shape-check job** (sibling lane, seen 2026-11-23 ~13:22–13:28 UTC):
  `python3 -c` doing a full `json.load` parse of all 1,207 clip JSONs
  (keys-only shape stats: has_bones × ok, no-motion_id count, no-bones
  count) against `skeleton_ref_26.json` (PID 24057; elapsed 06:06, CPU
  00:51 at last sighting). It ended during this lane (gone from `ps` by
  ~13:30 UTC). Its printed results go to its own session — **not visible
  to this lane** — so they are recorded here as pending/unavailable, not
  quoted. This lane did NOT re-run its full 1,207-file parse: counts came
  from `find`/manifests, shape from the 3-file sample above. The two
  agree in scope (parse + bones + motion_id + skeleton joints).
- **LOCAL DECODES converter** (`bannon-decrypt-all/convert_portpacks.js`,
  written 13:23 UTC): does exactly this lane's conversion — same canonical
  fix, same verification bars — writing to
  `bannon-decrypt-all/portpack-bannon-clips/`. Its launch (bash 13:24 UTC,
  `nohup node convert_portpacks.js`) **never ran**: no log file, no output
  dir, no manifest existed as of 13:27 UTC, and no `convert_portpacks`
  process was running. This lane therefore ran the conversion itself,
  reusing that script as a verbatim copy with ONLY `OUT` + `MAN_PATH`
  repointed to this lane's staging dir (see §3). Nothing was written into
  `bannon-decrypt-all/`; the LOCAL DECODES lane's working files were only
  read. If that lane retries its own launch, the two runs cannot collide
  (different output dirs, different manifests).
- Other concurrent work noted, not touched: `decode_banks.py` (MotionArea
  banks resume) and `decode_indiv2.py` (loose .clip resume), both running
  throughout this lane.

## 3. Conversion method (the same conversion the anim-live kit uses)

- Brick: `bannon-animations-live/_frag_BANNON_TOBANNONCLIP_FIX.js`,
  `toBannonClipFixed(clip, jointHashes, skel)`, sha256
  `9bb3bc316155c2e44309c4193995c79c8895a7d0e0f03cbe9dcf449f9eb5bcaf`
  (matches the sha in `bannon-decrypt-all/local-decodes.md`; the copy in
  `bannon-all-clips-100/BANNON_TOBANNONCLIP_FIX.js` differs only in the
  export footer, function body identical). Repo home for the fragment:
  `tools/bricks-2k26/anim-live/` on branch `muse/web-upgrade` (no git
  checkout exists in this sandbox, so the workspace canonical copy is what
  ran — no repo write was made from this lane).
- Hash→joint map: FNV-1a-64 of the 166 skeleton joint names, the test's
  proven way (same as `test_anim_live_chain.cjs`).
- Output per clip (`<bank>/<clip_hash>.json`): `{ok:true, source:{bank,
  file, clip_hash, motion_id, move_name, src_frames, src_tracks},
  clip:{dur, keys:[{t, pose:{18 Bannon joints}}], _2k26:{motion_id,
  move_name, frames, fps, tracks_mapped}}, rootMotion, matY, stats}`.
  Pose = joint POSITIONS in metres, Bannon space, root-relative; root
  travel is separate in `rootMotion`; `matY` = mode of root Y over the
  last 25% of frames (the demo's rule). `vector`, `J_Dock`, `J_Opponent`,
  `J_Cam*` tracks skipped; `J_Root` position never posed.
- Per-clip acceptance bars (same as the fix's own node test, checked again
  independently in §5): keys == frames, 18 Bannon joints in every key, all
  values finite, rootMotion length == frames, `maxBoneDevM <= 0.002 m`,
  matY finite.
- Refusals: recorded with reasons in the manifest, never faked. A refused
  clip lands NO file in the output dir.
- Resumable: the manifest checkpoints per bank; already-converted clips
  are skipped on re-run. Source JSONs were never written to.
- Command: `cd ~/workspace/bannon-clips-all && node
  convert_portpacks_laneC.js` (nohup, log `convert_2026-11-23.log`).

## 4. Results (final — run printed `DONE converted=996 refused=211`)

- **Converted: 996. Refused: 211. Accounted: 1,207 / 1,207 source clip
  files.** Output: 996 files in `portpack-converted/`, 544 MB
  (568,116,719 B). Run: launched ~13:28 UTC, DONE 13:49:39 UTC (~21 min,
  Node v24.22.1). Sources untouched: 0 files under `portpack-decoded/`
  modified after decode time.
- Refusals: **all 211 are `fix-refused: no-mappable-joints`** — one reason,
  no other failure mode (no parse errors, no exceptions, no
  maxBoneDevM failures, no non-finite failures). Every refused clip is a
  motion_id 65535 entrance/camera clip with only a handful of non-body
  tracks (e.g. the 7-track, 1,601-frame clips). That is the fix working as
  designed (predicted in `bannon-decrypt-all/local-decodes.md` §4), not a
  failure. Each refused clip has NO file in the output dir.
- Per-bank table (files = source clip JSONs in the bank):

| bank | files | converted | refused |
|---|---|---|---|
| EliasPorts__1031964 | 12 | 1 | 11 |
| EliasPorts__1031965 | 12 | 1 | 11 |
| EliasPorts__1131964 | 7 | 1 | 6 |
| EliasPorts__1131965 | 7 | 1 | 6 |
| EliasPorts__1231964 | 7 | 1 | 6 |
| EliasPorts__1231965 | 7 | 1 | 6 |
| EliasPorts__1331964 | 7 | 1 | 6 |
| EliasPorts__1331965 | 7 | 1 | 6 |
| EliasPorts__1431964 | 7 | 1 | 6 |
| EliasPorts__1431965 | 9 | 1 | 8 |
| EnzoAndCassPorts__1030962 | 9 | 2 | 7 |
| EnzoAndCassPorts__1030963 | 8 | 1 | 7 |
| EnzoAndCassPorts__1031962 | 10 | 2 | 8 |
| EnzoAndCassPorts__1031963 | 6 | 1 | 5 |
| EnzoAndCassPorts__1131962 | 10 | 2 | 8 |
| EnzoAndCassPorts__1131963 | 6 | 1 | 5 |
| EnzoAndCassPorts__1231962 | 10 | 2 | 8 |
| EnzoAndCassPorts__1231963 | 6 | 1 | 5 |
| EnzoAndCassPorts__1331962 | 16 | 2 | 14 |
| EnzoAndCassPorts__1331963 | 12 | 1 | 11 |
| EnzoAndCassPorts__1431962 | 13 | 2 | 11 |
| EnzoAndCassPorts__1431963 | 6 | 1 | 5 |
| FinnBalorEntrancePort__1031961 | 6 | 1 | 5 |
| FinnBalorEntrancePort__1131961 | 6 | 1 | 5 |
| FinnBalorEntrancePort__1231961 | 6 | 1 | 5 |
| FinnBalorEntrancePort__1331961 | 12 | 1 | 11 |
| FinnBalorEntrancePort__1431961 | 7 | 1 | 6 |
| golden-modders-move-weapon-pack__MotionArea_26000_26500 | 755 | 755 | 0 |
| golden-modders-move-weapon-pack__MotionArea_40900_41000 | 205 | 205 | 0 |
| too-cool-victory__1001732 | 16 | 3 | 13 |
| **TOTAL** | **1,207** | **996** | **211** |

- The two golden MotionArea banks convert 960/960 — every real move clip
  converts; the refusals live entirely in the entrance/port banks.
  (Overlap note, from local-decodes.md: the two golden banks duplicate
  the MotionArea raw decodes — the same clips exist in the MotionArea
  decode set. The merge lane should dedupe by clip_hash at landing
  rather than landing both copies.)

## 5. Verification (independent re-check from disk — ALL PASSED)

- Script: `verify_portpack_converted.js` (report
  `verify_portpack_converted.json`, log `verify_portpack_converted.log`,
  2026-11-23 13:52:40 UTC). It does NOT trust the converter's in-run
  checks: it re-parses every converted file from disk and checks
  ok / keys == source frames (per source bank manifest) / 18 joints per
  key / all values finite / rootMotion length / matY finite /
  maxBoneDevM <= 0.002; confirms converted + refused == 1,207; resolves
  the spot-check clips' source bone hashes against the 166-joint skeleton
  ref; round-trips the spot clips (fresh `toBannonClipFixed` on the source
  vs the staged file — keys, matY, maxBoneDevM, first/last key poses must
  match exactly); and rebuilds THREE-style clips from the converted poses
  (VectorKeyframeTrack per Bannon joint), registers them in a stub
  ANIM_LIB under `MOD_<clip_hash>`, and plays them on two stub fighters
  (attacker + receiver) via `playAnimClip`, following the
  `test_anim_live_chain.cjs` pattern. A refused clip is confirmed to have
  no converted file and to still be refused by a fresh fix run.
- **Results: 14/14 checks PASS, 0 failures.**
  - STRUCT: 996/996 converted files pass re-verification, 437,421 total
    keys, 0 bad.
  - ACCOUNTING: 996 + 211 = 1,207. Refusal reasons: 211 ×
    `fix-refused: no-mappable-joints`.
  - Spot clips (3 — one per group):
    - small-bank `EliasPorts__1031964/FB9EEF9736797E63.json` (motion
      65535, 418f): hashes resolve (18 mapped, 1 documented non-joint
      hash), round-trip exact (keys 418, matY 0, maxBoneDevM
      4.97e-16), registered + played attacker+receiver.
    - golden-26000 `.../00596B73C887AFF8.json` (321f): same, maxBoneDevM
      5.33e-16.
    - golden-40900 `.../01CE0BE154EAD3C3.json` (536f): same, maxBoneDevM
      4.97e-16.
  - Refused sample `EliasPorts__1031964/1E832E9FC6284A8C.json` (7-track,
    1601f): no converted file exists; fresh fix run still refuses it
    (`no-mappable-joints`).
  - Note on the spot-check pattern: the anim-live shim's own playback
    path (`buildThreeClip`) builds THREE clips from RAW decoded tracks,
    not from `toBannonClip` output — the `toBannonClip` patch is a
    parallel path. The spot check therefore proves the CONVERTED batch
    itself is playable (positions → tracks → ANIM_LIB → playAnimClip),
    which is what this batch is for; it does not claim a seam `resolve()`
    for port-pack clips (they have no seam `MOVES` entries yet — that is
    landing work, see §6).
  - Hash note (found during verification, first run flagged it): each
    spot source has ONE bone hash that resolves to no skeleton joint:
    `9A7CE19BAA54C278`, the first bone in the clip, all `t` = [0,0,0],
    all `q` = [1,0,0,0] (inert identity track). It is a documented
    non-joint hash — `clip-joint-hashes.json` `_meta` says "One hash per
    clip (4914E7A0F409752C or 9A7CE19BAA54C278) is NOT a skeleton joint —
    probably a prop/IK target; consumers ignore unknown hashes." The fix
    drops it before FK; the exact round-trip match proves it cannot
    affect output. The verification bar was corrected to match (18 mapped
    + unmapped hash must be one of the two documented ones) and the full
    run re-passed.

## 6. Landing plan — how this batch rides the merge route and gets onto the server

- **What this batch is:** a verified staging set of pre-converted Bannon
  clips (positions + rootMotion + matY). It is NOT what the engine
  fetches today: the anim-live clips brick + `registerAll()` fetch the
  **decoded** clip JSONs (`bones`/`t`/`q`) from
  `assets/moves/2k26/clips-animit/<clip_hash>.json` (per
  `clips-manifest.json`) and convert at match load via the patched
  `toBannonClip`. So landing this batch means TWO things, and the merge
  lane must do both:
  1. Land the **decoded** port-pack JSONs + manifest rows: 1,207 decoded
     files under `assets/moves/2k26/clips-animit/` (or a `portpack/`
     subdir with manifest rows pointing at it), with the bank-qualified
     duplicates kept distinct (same hash, different frames — see §1).
     This is the established pattern: the manifest already carries 234
     rows (97 stock + 137 mod-pack rows / 135 files).
  2. Land the **converted** batch (this dir) as the pre-built fast path
     OR as the verification evidence for (1). If the fast path is wanted,
     `registerAll()` needs a small change to load pre-converted clips
     when present instead of re-running the FK at match load — a code
     change the merge lane owns; without it, the converted files are
     evidence + a staging set, not the runtime input. Do not silently
     assume they are the runtime input.
- **Which push:** a NEW follow-up bucket AFTER Bucket D. Order as of
  2026-11-23 ~08:36 EST: Bucket A pushed (commit `20ded942`), Bucket C
  pushed (commit `cc12d566`), Bucket B pending (incl. `model_sources.json`
  in its own call), Bucket D staged push-ready (Tripo inventory
  `assets/models/TRIPO_INVENTORY.md`, 44,529 B — goes up after B),
  workflow file LAST. This batch rides as the next follow-up bucket
  (after D, before the workflow file), alongside the fixes follow-up
  bucket (`bannon-fixes-2k26/`) if the merge lane combines them — same
  push mechanics either way. No repo writes, pushes, or merges were made
  from this lane.
- **Size problem, stated plainly:** the converted batch is large —
  **996 files, 544 MB (568,116,719 B)**; the decoded sources are 2.0 GB,
  so the full landing set (decoded + converted) is ~2.5 GB. The GitHub
  connector cannot carry it (~2 MB/call).
  The bucket push therefore CANNOT be a connector file push of the clip
  JSONs. The route that works, per the merge machine already decided
  (RECORD.md / MEMORY.md 2026-11-23): the merge job runs ON the VM on the
  self-hosted runner `oracle-bannon`, so the workflow file must make the
  runner FETCH the batch instead of receiving it through the connector.
  Concretely, the merge lane must pick one of:
  (a) pack the converted + decoded port-pack files into a tarball, put it
      on an approved file host the runner can reach (the owner has
      TerraBox and TorBox; browser upload is a proven live route for big
      files), and have the merge workflow download + unpack it into
      `assets/moves/2k26/clips-animit/` (+ manifest update) before the
      engine rebuild; or
  (b) run the conversion ON the runner — not possible as-is, because the
      decoded sources live only in this sandbox, not on the VM.
  Option (a) is the honest route. The tarball + its sha256 must be
  recorded in the bucket (small files CAN go through the connector) so
  the merge job verifies what it unpacks.
- **What the merge job does with them:** the transient workflow
  (`.github/workflows/merge-424.yml`, fired on `oracle-bannon`) merges
  main in, unpacks the port-pack tarball into the clips dir, refreshes
  `clips-manifest.json` with the 1,207 rows (bank-qualified), runs the
  anim-live + fixes splice steps against the merged engine, runs the
  tests + integrity, deletes the workflow file, pushes; the owner clicks
  Merge once; `deploy-vm` auto-deploys on push to main. The workflow
  file must include a step that verifies the clips are REAL files in the
  deployed tree (not `{}` placeholders — see below), and the splice step
  for the fixes (`splice_playability.py`,
  `splice_performance_fixes.py`).
- **The 137 mod clips 404 on live today — how this plan fixes that
  class of problem:** the live server's
  `assets/moves/2k26/clips-animit/` does not have the real clip files.
  Proof in this sandbox: the sim-repo copy
  (`bannon-append-wire/sim/repo/assets/moves/2k26/clips-animit/`) holds
  232 `CLIP*.json` files that are ALL 2 bytes (`{}` placeholders) while
  its own `clips-manifest.json` claims 234 rows / 232 unique files /
  217,554,436 total bytes — the manifest describes real decoded clips
  that are not in the tree. The clips brick fetches by hash at runtime,
  so on live those fetches 404 (the fixes record: "the 137 mod clip
  JSONs are 404 on live today; the 8 stock strike clip JSONs are 200 on
  live but not in this sandbox. Both ride the deploy."). The fix is the
  same as for this batch: REAL files must be in main (via the
  tarball-unpack route above, since they are too big for the connector)
  AND the auto-deploy must actually copy them to
  `/bannon/assets/moves/2k26/clips-animit/` on 132.145.194.139 — a deploy
  that copies only the engine HTML does not fix a 404. The merge job
  must verify post-deploy with a live fetch of a sample of clip URLs
  (200, correct bytes) before the lane calls it done. This batch's 1,207
  clips go through the identical check.
- **What is NOT done by this lane:** no repo write, no push, no merge,
  no deploy, no seam `MOVES` entries for port-pack clips (so no
  port-pack move is choosable/playable in the moveset creator yet — the
  name join for port-pack motion_ids is still owed), no live proof.
  "Done" here means: converted + refused + verified in the workspace,
  with a landing plan the merge lane can execute. Live proof still needs
  the merge + deploy + phone check.
