# 2K26 Playable Animation Clips (AnimIT K26 decoder)

**What this is, in plain language:** before this landing, Bannon knew
*which file* plays each 2K26 move (the move→clip linkage) but had **zero**
playable animation clips — no actual bone movement. This landing decodes
real 2K26 clips into per-frame joint positions and rotations, verified
against the game's own skeleton. **124 clips decoded, 52 landed** as the
first verified sample set.

## Status

| | Count |
|---|---|
| Clips decoded (all verified: exact bit consumption, finite samples) | 124 |
| Clips landed in `assets/moves/2k26/clips-animit/` | 52 (36.7 MB) |
| Motions covered by landed clips | 15 (strikes, chokeslams, ground reversals, 1 entrance) |
| Motions decoded but not landed (kept in the lane workdir; re-decodable) | 72 clips across the same 15 motions |

**Families landed:** strikes (motions 40, 54, 130, 132, 133, 825),
chokeslams (1294, 50378, 50552), ground reversals (23–27), entrance 8407
(body clip).

**Families BLOCKED (not decoded):** powerbombs, suplexes, clotheslines.
Their MotionArea files are not extracted yet, and extraction needs a
`bakedfile03.cak` re-extract from `fg-01.bin` on the Oracle VM, which is
disk-gated at 5.0 GB free — the VM was at 3.9 GB when this lane tried
(2026-11-21). The pull script is ready to run the moment disk relief
lands: `tools/2k26-clips-animit/pull-animit-bf03.sh`. See "What failed"
below.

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

**What is still owed:** posing a decoded clip on a real rigged Bannon
body side by side with real source-game footage. That needs the
retargeting step (2K26 skeleton → Bannon rig), which is the animation
pipeline's job, not this lane's. Until that lands, these clips are
*decoded and numerically verified*, not yet *seen moving in Bannon*.
Do not present them to Mars as in-game proof until the retarget lands.

## The landed set (52 clips)

Selection rules (in `tools/2k26-clips-animit/build_landing_set.py`):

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

`clips-manifest.json` is the index; `decode-report.json` lists all 124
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
harness, raw full-precision decodes of all 124 clips, FK render,
extraction scripts and logs).
