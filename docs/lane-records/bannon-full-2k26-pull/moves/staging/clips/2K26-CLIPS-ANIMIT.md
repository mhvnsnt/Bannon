# 2K26 Playable Animation Clips (AnimIT K26 decoder)

**What this is, in plain language:** before this landing, Bannon knew
*which file* plays each 2K26 move (the move→clip linkage) but had **zero**
playable animation clips — no actual bone movement. This landing decodes
real 2K26 clips into per-frame joint positions and rotations, verified
against the game's own skeleton.

## Full-bank decode (2026-11-22, full-pull lane (c))

**5,277 clips decoded from all 11 `.clips` banks in hand, 5,263 landed.**
The 97-clip set from PR #231 was the first batch; this is the rest of
everything the in-hand files hold — every convertible clip, no sampling.
Mars's steer (~08:50): 97 was way too few; the game has hundreds of
moves and the bank must be converted in full.

| | Count |
|---|---|
| Clips decoded (all verified: exact bit consumption, finite samples) | 5,277 |
| Clips landed in `assets/moves/2k26/clips-animit/` | 5,263 (3.42 GB) |
| Motions covered by landed clips | 1,436 |
| Not landed: non-skeleton (0 named joints — facial/camera/object) | 5 |
| Not landed: partial (exactly 1 named joint — prop/IK-driven, not body animation) | 9 |
| Duplicates across banks / decode failures | 0 / 0 |

Per-bank (all 11 banks `ok:true`, `exactBitConsumption:true`):

| Bank | Entries | Skeleton | Non-skel | Partial |
|---|---|---|---|---|
| 1008407.clips (CaeAdvanced entrances) | 5 | 1 | 3 | 1 |
| MotionArea_00023_00028.clips | 5 | 5 | 0 | 0 |
| MotionArea_00028_00154.clips | 518 | 517 | 1 | 0 |
| MotionArea_00760_00975.clips | 342 | 340 | 1 | 1 |
| MotionArea_01000_01300.clips | 340 | 340 | 0 | 0 |
| MotionArea_04020_04050.clips | 32 | 32 | 0 | 0 |
| MotionArea_04650_05000.clips | 210 | 209 | 0 | 1 |
| MotionArea_11700_11750.clips | 46 | 46 | 0 | 0 |
| MotionArea_11750_11800.clips | 122 | 122 | 0 | 0 |
| MotionArea_15400_15430.clips | 50 | 46 | 0 | 4 |
| MotionArea_18150_18200.clips | 130 | 130 | 0 | 0 |
| MotionArea_50000_50369.clips | 1,287 | 1,285 | 0 | 2 |
| MotionArea_50375_50990.clips | 2,190 | 2,190 | 0 | 0 |

The 14 unlanded clips are listed in `decode-report.json` with reasons.
The 5 non-skeleton clips resolve 0 tracks to named joints (three are
the 1008407 ambient door-slam set, motion 65535; one is a spear
reversal, motion 938; one is motion 100). The 9 partials resolve
exactly 1 track each — single-joint clips, not body animation
(`Drag to Table Lean`, `Power of the Punch` ×3, the 15424–15426 set).

**The 97 from PR #231 are untouched** — all 97 hashes reproduce
exactly in this decode, and their files are not re-written.

**Proof the clips play (retargeter game path):** four clips
(Powerbomb Shoulder Breaker 50013, Suplex Cutter 50209, Double Palm
Strike 4793, German Suplex 7 15409) were run through the merged
retargeter (`animitToCanonical` → `toStudioClip` →
`retargetStudioClipForModel`) onto a real 2K26 GLB and FK-verified:
**0 joints lost, 0 degraded** (every joint the source drives moves on
the model — fingers, wrists, clavicles, spine segments included),
bone rigidity 0% deviation, and the rendered poses were eye-checked
on the fixed upright rig (Chris Benoit, bone-twist lane's
re-conversion). The only joints the canonical map drops are the
non-body ones (`vector`, `J_Root`, `J_Dock`, `J_Opponent`,
`J_anim_origin`). The in-browser playtest of the 97-clip batch is the
working-game combat lane's job; this landing follows the same pipeline
once that playtest passes. Note: the render proof must use a
**fixed-rig** GLB — the pre-bone-twist conversions carry an inverted
skeleton (head below hips in world space) that breaks Blender posing
even though the retargeter math is correct.

**Scope note:** this is the full bank *from the files in hand* (11
banks). The catalogued set is 151 `.clips` files / 11,343 records and
the full 2K26 set is 393 MotionArea files — the rest is extraction-
gated (Tier 4 files, DODI download) and owned by the extraction lanes.
Mapping every clip to its move/moveset/character across the full
8,321 bank is lane (h)'s job; the conversion input for the bake step
is its mapping table.

## The 97-clip first batch (PR #231)

## Status at PR #231 (historical — see the full-bank table above)

| | Count |
|---|---|
| Clips decoded (all verified: exact bit consumption, finite samples) | 169 |
| Clips landed in `assets/moves/2k26/clips-animit/` | 97 (71.1 MB) |
| Motions covered by landed clips | 26 (strikes, chokeslams, ground reversals, 1 entrance + powerbombs, suplexes, clotheslines, chop) |
| Motions decoded but not landed (kept in the lane workdir; re-decodable) | 72 clips across the first batch's 15 motions (the bf03 batch landed everything it decoded) |

**Families landed:** strikes (motions 40, 54, 130, 132, 133, 825),
chokeslams (1294, 50378, 50552, 50199), ground reversals (23–27),
entrance 8407 (body clip), powerbombs (50005, 50079, 11753), suplexes
(4022, 11752, 15409), clotheslines (11704, 11706, 18152), chop (4662).

**Families BLOCKED — RESOLVED 2026-11-21:** powerbombs, suplexes and
clotheslines were blocked on a `bakedfile03.cak` re-extract (disk-gated
at 5.0 GB free; the VM was at 3.9 GB when the first lane tried). After
the VM disk recovery (39 MB → 20 GB free), `pull-animit-bf03.sh` ran
clean: 7 files pulled, all 11 target motions found, 45 clips decoded
and landed. The script's job is done; it stays in the repo as the
record of how the pull was run. See "What failed" below.

## The decoder: AnimIT (isMrSUL/AnimIT, MIT)

The community path, identified but never run before this lane: AnimIT's
K26 clip decoder (`app/Core/K26/ClipDecoder.cs` et al.), recovered from
the game's own runtime layout. It reads a `.clips` bank, splits each
entry into its five arrays (track IDs, B, C, D descriptors, E bitstream),
and decodes the LSB-first bitstream into per-frame joint transforms,
handling both the dense and the key-reduced variants. The decoder
self-checks: it throws unless the bit reader consumes exactly the entry's
`usedBitCount`.

- Source: https://github.com/isMrSUL/AnimIT, commit `0fb2c28`, release 2.1.0.
- License: MIT (Copyright (c) 2026 MrSUL) — vendoring allowed with the
  notice kept. Full text + provenance in
  `tools/2k26-clips-animit/THIRD-PARTY-NOTICES.md`.
- The 8 decoder `.cs` files are vendored verbatim in
  `tools/2k26-clips-animit/K26Decode/K26/`; `Program.cs` is Bannon's own
  thin headless harness (the full AnimIT app is a Windows .NET 10 GUI and
  does not build on Linux — this console app targets .NET 8 and builds
  clean, 0 warnings).
- AnimIT's own claim: 262/262 test clips exact, 392/400 retail clips
  decode (the rest empty). This lane verified it independently (below).

**Aurora's toolchain does NOT have a full keyframe decoder.** Its
`clips-codec/parse-clips-record.js` decodes only the group-90 *timing*
structure (run lists/modes), not the dequantized keyframe values.
AnimIT is the only known full decoder. (Checked before writing anything
new — pre-made parts first.)

**No already-decoded 2K26 clips exist in public sources.** GitHub repo
search ("wwe 2k26 animation": 0 results), code search ("MotionArea
clips": only AnimIT itself + 2 unrelated files), and web search found no
published decoded 2K26 animations. Our own decode is the source.

## Format of a decoded clip

One JSON file per clip, named `<clip_hash>.json` (16 uppercase hex
digits), in `assets/moves/2k26/clips-animit/`. Shape (AnimIT
`ClipBridge.Run`'s output, plus header fields):

```json
{
  "ok": true, "clip_hash": "0E6B46B708ADA910", "motion_id": 24,
  "move_name": "Ground Attack Reversal - Head",
  "frames": 111, "fps": 60, "duration_s": 1.85, "tracks": 26,
  "reduced": true, "used_bits": 51666, "finite": true,
  "source_file": "MotionArea_00023_00028.clips", "source_archive": "bakedfile01",
  "rounded": "t:4dp q:6dp",
  "bones": [{ "hash": "…", "t": [[x, y, z], …], "q": [[w, x, y, z], …] }]
}
```

Conventions (from AnimIT's porter + verified on the real files):

- **60 fps**, all clips.
- **Axes:** +X left, -Y up, -Z forward. **Units:** centimetres.
- **`q` is an ABSOLUTE local quaternion** `[w, x, y, z]` (unit norm).
  The source stores a log-quaternion (half-angle vector); the bridge
  converts it (`cos(n)`, `sin(n)/n * v`).
- **`t` is a translation OFFSET from the joint's rest local translation.**
  Add the rest-pose translation (from the 2K26 skeleton) to get the
  local translation. The root's rest translation is 0, so the root
  track's `t` is the world-space root motion on the ground plane.
- **Track `hash`** is the FNV-1a-64 of the joint name (16 hex digits).
  Joint names come from AnimIT's 166-joint rest skeleton
  (`skeleton_ref_26.json`, in the AnimIT repo — not vendored here).
- **Track families:** 26-track clips carry the 22-joint body core
  (J_Hips → J_Toe_L/R) + `vector` + `J_Root` + `J_anim_origin` + 1
  unnamed track. 64-track clips add the finger chains. 73-track clips
  add 9 more tracks. Facial clips (8 tracks), camera clips (3 tracks)
  and object clips (17–28 tracks) carry no skeleton joints.
- **One unnamed track** (hash `4914E7A0F409752C` or `9A7CE19BAA54C278`)
  appears in most clips and matches no joint in the 166-joint skeleton
  — probably a prop/IK target. Consumers should ignore unknown hashes.
- **Rounding:** landed clips are rounded (`t` 4 decimals, `q` 6) to cut
  the JSON size ~36%. Measured worst quaternion-norm drift: 6.3e-7.
  Full-precision decoder output is reproducible from the `.clips` files
  with `K26Decode` (see the tools README). Loaders should normalize
  quaternions on load anyway.
- **`src/data/clipAnim2k26.ts`** is the TypeScript loader: types, fetch
  loader, track lookup by hash, and per-frame sampling (lerp + slerp).

## Verification (what was checked, with numbers)

1. **Exact bit consumption: 124/124.** The decoder throws unless it
   consumes exactly each entry's `usedBitCount`. Every decoded clip
   passed (`--clipbankcheck` prints `ok:true`,
   `exactBitConsumption:true` on all 7 source files).
2. **Finite samples: 124/124.** Every translation/rotation sample of
   every track checked finite at decode time.
3. **Unit quaternions: all 1.0000** (sampled every ~5th frame of every
   track of the 10 sample clips; min/max norm exactly 1.0000).
4. **Joint names resolve: 25/26 tracks** on the move clips, **63/64**
   on the entrance body clip, against the 166-joint 2K26 skeleton.
   (Facial/camera/object clips resolve 0 — expected, they are not
   skeleton tracks.)
5. **FK check on motion 24** (`Ground Attack Reversal - Head`,
   `0E6B46B708ADA910`, 111 frames) through the rest skeleton
   (`tools/2k26-clips-animit/fk_verify.py`):
   - 20 of 21 body bones rigid across frames (length spread < 0.5 cm).
     The only exception is J_Root→J_Hips (14–105 cm) — that is the
     hips' animated vertical offset, not a decode error: the root
     stays on the ground plane (height range 0.0–0.0 cm) and the hips
     carry the up/down motion.
   - Root path 225.9 cm total, max single-frame step 7.52 cm — smooth,
     no teleports.
   - Hips height 14.1–105.4 cm: standing → grounded, matching a ground
     reversal. Feet 6.7–32.6 cm.
   - Rendered poses read as a coherent humanoid going from standing to
     lying on the ground (internal eyes-on check; the render is in the
     lane workdir, not a showcase).
6. **Catalog cross-check:** decoded frame/track counts match the
   clip-link catalog exactly (e.g. motion 24: 111 frames, 26 tracks).
7. **bf03 follow-up (2026-11-21):** 7/7 source banks pass
   `--clipbankcheck` (`ok:true`, `exactBitConsumption:true`, 1,877
   entries); 45/45 selected clips finite; quaternion norms exactly
   1.000000 across ALL samples of all 45 clips; 2,217/2,262 tracks
   (98.0%) resolve to named joints on the 166-joint skeleton (the 45
   unnamed are the same one prop/IK track per clip); frame/track
   counts match the motion-ID verification exactly; rounding drift
   worst |norm−1| = 8.8e-07.
8. **FK check on Powerbomb 3** (motion 50005,
   `3F0EEAFDFD146E5E`, 411 frames, 72/73 named tracks): all body
   bones rigid except J_Root→J_Hips (95–107 cm — the hips' animated
   vertical offset, same benign pattern as motion 24); root path
   332.2 cm, max single-frame step 2.69 cm; root height 0.0–0.0 cm
   (ground plane); hips 87–108 cm (standing attacker — this is the
   attacker's clip of the pair); rendered poses read as a coherent
   humanoid lifting (internal eyes-on check; render in the lane
   workdir, not a showcase).

**What is still owed:** posing a decoded clip on a real rigged Bannon
body side by side with real source-game footage. That needs the
retargeting step (2K26 skeleton → Bannon rig), which is the animation
pipeline's job, not this lane's. Until that lands, these clips are
*decoded and numerically verified*, not yet *seen moving in Bannon*.
Do not present them to Mars as in-game proof until the retarget lands.

## The landed set (97 clips)

First batch selection rules (in `tools/2k26-clips-animit/build_landing_set.py`):

- Motions with ≤ 6 clips: all variants landed.
- Motion 40 (54 clips): 6 spread across the frame-count range.
- Motions 130/132/133: one full same-length pair (likely
  attacker/receiver — roles are NOT labeled in the files) + 2 singles.
- Motion 825 (16 clips): all (small clips).
- Entrance 8407: body clip only.

| Motion | Move | Clips landed | Frames | Tracks |
|---|---|---|---|---|
| 23–27 | Ground reversals | 5 (1 each) | 48–111 | 26 |
| 40 | Punch reversal (Hogan / Keith Lee / Trent Seven) | 6 of 54 | 116–286 | 64 |
| 54 | Running Forearm vs Apron | 5 | 117–311 | 26/64/73 |
| 130 | Supine Upper Breaker - Kick to Head | 4 of 12 | 160–397 | 64/73 |
| 132 | Corner Front Breaker - Right Elbow to Head | 4 of 8 | 228–364 | 64/73 |
| 133 | Rear Kneeling Breaker - Back Elbow to Gut | 4 of 12 | 226–331 | 64/73 |
| 825 | Kick Reversal - Holding Foot | 16 | 21–161 | 26 |
| 1294 | Double Chokeslam 2 | 3 | 471 | 73 |
| 50378 | Chokeslam 2 | 2 | 369 | 73 |
| 50552 | Chokeslam 4 | 2 | 389 | 73 |
| 8407 | Entrance body (CaeAdvanced 1008407) | 1 | 1361 | 64 |

bf03 follow-up selection rule (in
`tools/2k26-clips-animit/build_landing_set_bf03.py`): all 45 decoded
clips landed — these are the headline easy-moves and the batch is small
(no sampling).

| Motion | Move | Clips landed | Frames | Tracks |
|---|---|---|---|---|
| 50005 | Powerbomb 3 | 2 | 411 | 73 |
| 50079 | Powerbomb 9 | 10 | 93–465 | 73 |
| 50199 | Chokeslam 1 | 2 | 381 | 26 |
| 11753 | Powerbomb 16 | 4 | 491–530 | 26 |
| 11752 | Suplex 11 | 4 | 491–501 | 26 |
| 4022 | Suplex 8 | 2 | 601 | 73 |
| 15409 | German Suplex 7 | 2 | 431 | 73 |
| 11704 | Sliding Clothesline 1 | 5 | 189–276 | 64/73 |
| 11706 | Kneeling Clothesline | 3 | 298–316 | 26/73 |
| 18152 | Sliding Clothesline 2 | 10 | 213–311 | 26/73 |
| 4662 | Reach - Chop | 1 | 138 | 73 |

`clips-manifest.json` is the index; `decode-report.json` lists all 169
decoded clips (landed or not) with their stats. The 72 decoded-but-
unlanded clips live in the lane workdir and are re-decodable from the
`.clips` sources at any time — nothing was lost by landing a subset.

## Linkage refresh (this PR also updates it)

The clip catalog was rebuilt on the VM (v3: 151 files, 11,343 records,
0 errors — the 4 Kinshasa/Landslide files from the 2026-11-20 pull are
now catalogued) and `build_linkage.py` was re-run. Result:

- **Verified moves: 194 → 932** (738 flipped file-known → verified,
  all in the 33000, 33400, 42550 and 50375 ranges).
- File-known: 7,962 → 7,224. Unlinked: still 3 (65535, 68214, 100000).
- Non-move motions with clips: 286 → 292.

`assets/moves/2k26/move-clip-linkage.json`, `linkage-index.json`,
`nonmove-motion-clips.json` and `clip-catalog.json` in this PR are the
refreshed versions. Note: open PR #169 (the clip-link landing) adds the
v2 versions of these same files — this PR's v3 versions supersede them;
merge order needs one rebase (see the PR body).

## What failed (recorded, not hidden)

1. **bf01 extraction: Oodle returned 0 bytes.** The pre-downloaded
   `bakedfile01.cak` under `/data/2k/downloads/2k26/WWE 2K26/` opens
   with `keyRecovered: false` and every file fails with "The game
   decompressor returned 0 bytes". The key is wrong for that copy.
2. **bf03 extraction (downloads copy): unrecognized catalog version.**
   The pre-downloaded `bakedfile03.cak` fails in `recoverKey`:
   "Aurora Forge could not recognize this CAK catalog version."
   Only the `fg-01.bin` re-extract produces a working CAK (proven by
   the Kinshasa pull).
3. **bf03 re-extract from fg-01.bin: disk-gated.** The adapted pull
   script (`pull-animit-bf03.sh`) died cleanly at its phase-0 gate:
   4.17 GB free < 5.0 GB required. VM disk swung 9.2 → 5.3 → 3.9 → 6.9
   → 3.9 GB free within hours on 2026-11-21 (other lanes active), so
   the 2 GB re-extract was not attempted again. The script is ready;
   run it when the VM holds ≥ 5.0 GB free. This blocks powerbombs,
   suplexes and clotheslines (7 MotionArea files, 11 target motions:
   50005, 50079, 50199, 11753, 11752, 4022, 15409, 11704, 11706,
   18152, 4662). Motion 2300 (2K26 Stomp) additionally needs bf01
   (its file is not in bf03) — a 4.32 GB re-extract, even tighter.
   **RESOLVED 2026-11-21:** after the VM disk recovery (39 MB → 20 GB
   free), the script ran clean in ~10 minutes (14:01–14:11 UTC): CAK
   re-extracted, 7 files pulled (46.1 MB), sizes 7/7, all 11 target
   motions found (45 records), CAK deleted afterwards (net disk cost
   ~46 MB; VM ended at 19.27 GB free). Motion 2300 still needs bf01 —
   still owed.
4. **AnimIT's clip-naming scheme does NOT hold for 2K26 v1.06
   MotionArea clips.** Its porter assumes names like `15591a000`
   (attacker) / `15591b000` (receiver). A brute-force FNV check of
   `{motion}{a-h}{nnn}` against all 6,240 catalogued clip IDs across
   all 480 catalogued motions found **0 hits**. Variant roles
   (attacker/receiver, M/F) remain unlabeled — same open question as
   the clip-link lane left. (The scheme may hold for a different
   container set or game version; it does not describe our catalog.)
5. **No already-decoded clips exist publicly** (see above) — nothing
   to pull in preferentially.

## Full-set decode estimate

- The catalogued set is 151 `.clips` files / 11,343 records; the full
  2K26 set is 393 MotionArea files (+ CaeAdvanced + reversals). All
  393 MotionArea files live in bakedfile01; 219 also in bakedfile03.
- Decode speed measured: ~50 clips/minute selective (63 clips in
  ~78 s including .NET startup; 51 clips in ~58 s in a second run).
  A full 393-file decode is CPU-cheap (tens of minutes); the cost is
  extraction (disk-gated, see above) and output size.
- Output size: ~1.1 MB JSON per average clip at full precision
  (~0.7 MB rounded). The full set would be on the order of **10–30 GB
  of JSON** — it must NOT land as one PR. Land per family (as here),
  or switch to a compact binary format (float32 arrays + JSON header,
  ~4× smaller) before any full-set landing. The decoder already
  supports selective decode by motion ID, so family-by-family landing
  is the natural path.
- Extraction is the bottleneck, not decoding: each CAK re-extract
  needs its 5.0 GB disk gate + ~10–25 min under Wine. bf01 (4.32 GB)
  needs a higher gate than bf03 (2.04 GB).

## Reproduce

See `tools/2k26-clips-animit/README.md` (build, run, verify, extract).
Lane workdir: `~/workspace/bannon-decrypted/clips-animit/` (decoder
harness, raw full-precision decodes of all 169 clips, FK renders,
extraction scripts and logs). The bf03 batch's sources live in
`clips-bf03/` (7 `.clips` files, 46.1 MB), its decodes in
`out/decoded-bf03-*/`, its bank checks in `out/checks-bf03/`, and its
landing builder is `build_landing_set_bf03.py` (landed alongside
`build_landing_set.py` under `tools/2k26-clips-animit/`).
