# Decode path: 2K26 .clips record → keyframes → retarget to GLB rig

**Sources read 2026-11-20:** AuroraForge NT100 Animation Toolchain +
Animation Converter source 2.1.14 (local zips in
`~/workspace/bannon-2k26-clip-link/`; same sources unzipped on the VM at
`/data/2k/tools/animation-{converter,toolchain}-src/`). The clips-codec
files studied here are extracted to `aurora-clips-codec/` in this dir.
Clip-link lane docs: `~/workspace/bannon-2k26-clip-link/docs-README.md`.

**One-line verdict:** the record → per-frame bone-transform decode EXISTS
in pieces and is proven by bit-exact round-trip tests; the retarget to a
GLB rig does NOT exist anywhere and is the next job. Aurora's "retarget"
tools are in-game ID rebinding, not skeletal retargeting.

## What EXISTS (proven pieces)

### 1. Container parse — `animation/tools/clips-layout.js`
- Parses a `.clips` file: header (record count @ 0x10/0x14), per-record
  table (u64 FNV-1a ID, length, offset), per-record fixed sections:
  track identifiers @ 0xA0, group38, group60, group78 descriptors,
  group90 keyframe stream. Exposes `frameValue` (frame count), `fps`
  (float @ 0x0C), `trackIdentifiers` (u64 per track).
- Proven: the clip-link lane parsed 147 `.clips` files / 8,015 records
  with 0 errors. All 2K26 clips seen so far run at 60 fps.
- Record header u32 @ payload+0x08 is the motion ID (verified on 4,543
  MotionArea records: 100% inside their file's range). This is what
  `verify-motion-ids.js` checks.

### 2. group90 keyframe decode — `clips-codec/`
- `parse-clips-record.js` — parses one record's group90 bit stream into
  per-bone timing groups. Layout: 6 descriptors per bone track
  (slots 0–2 = position, 3–5 = rotation, chunked in 3s); 2 timing groups
  per bone (groups[0] = position, groups[1] = rotation). Requires
  descriptor count == track count × 6, else throws (facial-extra records
  need a different reader — see Gaps).
- `parse-timing-group.js` — one 3-channel timing group: segment table
  (held vs dense runs), entropy/dense mode, value-block geometry
  (ebase/vbase/nrec). Follows the native FUN_140002e50 model.
- `eval-group.js` / `eval-dense-group.js` — per-frame `[x,y,z]` decode
  for one group: dense path (held + per-frame keys) and entropy path
  (per-quantum code lookup + linear interpolation between keys).
  Values are dequantized per descriptor: `n * 2^scale + rest`.
- `read-track-descriptors.js` — the 6 descriptors per track as
  `{scale (int8), width (bits), rest (f32)}`.
- `rot-to-quat.js` — rotation-vector (axis × angle) → quaternion,
  matching the native formula (sin/cos + small-angle branch).
- Integration tests (`clips-codec.integration.test.js`) prove decode +
  re-encode is BIT-IDENTICAL on a stock 2K25 fixture (V1: verbatim group
  re-emission; V2: hips position+rotation groups decode and re-encode
  bit-identical). The decode is not a guess — it round-trips.
- The canonical decode sequence (from the V2 test):
  `parseClipsRecord(file, recordIndex)` → per bone `b`: descriptors via
  `readTrackDescriptors(r, b)` → `evalDenseGroup`/`evalGroup(stream,
  bone.groups[0], descs[0..2], frames)` for position,
  `(bone.groups[1], descs[3..5], frames)` for rotation →
  `rotToQuat(rotVec)` per frame.

### 3. Track-ID → bone-name join — crosswalk + skeleton tools
- `summarize-clips-skeleton-crosswalk.js` — joins clip track IDs to
  skeleton bone IDs. A match is a name/ID crosswalk, not proof of
  runtime binding (its own caveat). Unmatched IDs stay unclassified
  (face/camera/prop tracks).
- `inspect-wwe-skeleton-jsfb.js` — reads WWE `Skel` .jsfb assets into
  skeleton JSONs: `{boneCount, bones: [{name, boneId64, parentName}]}`.
  **`boneId64 = FNV-1a-64(bone name)`** (raw name, NOT lowercased —
  unlike clip-name IDs, which lowercase first). Parents link by the low
  32 bits of the parent's FNV-1a-64.
- Bone names ALSO live in the .mcd BONE chunk (models lane `mcd.py`
  parses them). FNV-1a-64 over Nakamura's own .mcd bone names gives the
  same join keys — no Skel .jsfb needed if the .mcd names hash-match the
  clip track IDs. **Whether they match is UNVERIFIED — the first check
  of the decode job.**
- `refresh-2k26-skeleton.js` — rebuilds a skeleton from a live game
  folder + template (needs a full game install; NOT the path for us —
  the .mcd route is cheaper).

### 4. The GLB side already has named bones
- Models lane `mcd2glb.py` exports rigged GLBs with a UNIFIED skeleton
  (base bones first, attire extras by name; skin remapped through bone
  names). 57 chars → 80 GLBs, Blender renders look-checked. So the
  target rig's joint names exist — the join key is bone NAME on both
  sides. What is missing is only the map + the applier (below).

### 5. Batch cataloging — `clip-catalog.js` (clip-link lane, on VM)
- Parses every `.clips` under a root dir, records per-record motion ID
  (@ 0x08), frames, tracks, fps. The verification tool for new pulls.

## What is MISSING (nobody has done this)

1. **No whole-record decode driver.** Nothing runs parse → eval for ALL
   bones of a record and emits per-frame bone transforms. The
   `parse-clips-record.js` CLI prints summary stats only (tracks,
   frames, bits consumed). ~100 lines of new code: loop bones, eval both
   groups per bone, emit `{trackId, frames, pos: [[x,y,z]...],
   rotQuat: [[x,y,z,w]...]}` JSON.
2. **No FBX/GLB animation export anywhere in Aurora.** The converter zip
   has no FBX/GLTF writer. `export-2k20-ir.js` / `export-yanm-ir.js`
   export intermediate representations for 2K20/YANM, not 2K26 clips to
   a 3D format.
3. **No skeletal retargeting.** Aurora's `retarget-victory-*.js` tools
   are IN-GAME ID REBINDING (copy a converted 2K19 victory's payloads
   under the stock motion-6100 names + patch the Cdef/VictoryList rows
   so the game runs them). They move no joints and touch no external
   rig. Do not confuse them with retargeting to the GLB rig.
4. **No bone map between clip tracks and the GLB rig.** The join
   (FNV-1a-64 of bone names) is defined but never executed for 2K26
   MotionArea clips against an mcd2glb skeleton. Coverage is unknown:
   clips animate a SUBSET of bones (observed track-count families: 26,
   64, 73 tracks — vs 175+ bones in a .mcd skeleton). Unanimated bones
   need a rest-pose decision (hold bind pose).
5. **No coordinate-system / rest-pose handling.** 2K clip space vs GLB
   space (axis convention, units, root-motion handling) is undocumented.
   `mcd2glb.py`'s export conventions are the reference to check against.
   The root/hips track carries translation — whether to apply it as
   root motion or bake it into the hips bone is a render decision.
6. **Variant selection unsolved.** One motion = MANY clip records
   (motion 100 has 95 distinct clips). Attacker vs receiver (and
   male/female) roles are NOT labeled in the files. Leads: the @0x40
   header field (observed families: (26 tracks, 24), (73 tracks, 1),
   (64 tracks, 62)) and track-count families. For the side-by-side
   video we need the ATTACKER variant of each Kinshasa/Landslide —
   pick by decoding candidates and checking which body drives the move
   (or by root-motion signature). `verify-motion-ids.js` already lists
   every matching record with frames/tracks/header40 to start from.
7. **Facial-extra records throw.** `parse-clips-record.js` refuses
   records whose descriptor count ≠ tracks × 6 ("Extra/non-bone
   descriptors require the facial-extra-layout reader"). Body-motion
   records (Kinshasa etc.) should be fine; facial/camera/object tracks
   in the same file are separate records and can be skipped.

## The next job (sequenced)

1. **After the clips land:** run `clip-catalog.js` on the 4 files,
   re-run `build_linkage.py` — moves 33025/33400/42582/50821 flip from
   file-known to verified. Enumerate ALL records per motion (variants).
2. **Write `decode-record.js`** (~100 lines, Node, runs on the VM
   against the toolchain sources): parseClipsRecord + evalGroup per
   bone → per-frame pos + rotQuat JSON. Validate: `consumed == totalBits`
   (exact flag), sane frame counts, hips track sane.
3. **Build the bone map:** FNV-1a-64 over the bone names in Nakamura's
   .mcd (once the .mcd hunt lands it) → join to clip track IDs.
   Report coverage: which tracks map to GLB joints, which don't, which
   GLB joints get no track (rest pose). If .mcd names DON'T hash-match,
   fall back to a Skel .jsfb skeleton (inspect-wwe-skeleton-jsfb.js) —
   find which .jsfb holds the wrestler skeleton.
4. **Pick the attacker variant** per move (see gap 6): decode the
   candidates, check root motion + which body is the driver.
5. **Write the Blender applier:** import the Nakamura GLB, set rotation
   keyframes per mapped joint + hip location per frame, 60 fps, render.
   Check the render against real 2K26 Kinshasa footage before showing
   Mars (visual-proof rule; never stick figures, never faked motion).
6. **Then the KoC2 side** (separate gap — KoC2 model has no extractor;
   see the parent WORKLOG): same render pipeline, side-by-side compose.

## Reference: key files
- Toolchain zip: `~/workspace/bannon-2k26-clip-link/AuroraForge-NT100-Animation-Toolchain-source-2.1.14.zip`
- Studied copies: `aurora-clips-codec/animation-toolchain/animation/tools/`
  (`clips-codec/*`, `clips-layout.js`, `retarget-victory-stock6100-v2.js`,
  `summarize-clips-skeleton-crosswalk.js`, `refresh-2k26-skeleton.js`,
  `inspect-wwe-skeleton-jsfb.js`)
- VM copies: `/data/2k/tools/animation-toolchain-src/`,
  `/data/2k/tools/animation-converter-src/`
- Clip-link lane: `~/workspace/bannon-2k26-clip-link/` (docs-README.md,
  clip-catalog.js, move-clip-linkage.json)
- Models lane: `~/workspace/bannon-2k26-models/` (tools/mcd.py, mcd2glb.py)
