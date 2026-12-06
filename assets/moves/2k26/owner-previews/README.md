# Owner moves (§3.5) — count, format, conversion status

## Count of .mocap clips in the game file

Source: `~/workspace/unreal-engine/Bannon/BANNON_v150.html` (read only, not edited).

| Set | Count | Where in the file |
|---|---|---|
| Owner captures (`BANNON_OWNER_MOVES` CAPTURES) | **12** attacker clips | L56029 block, `CAPTURES = {...}` |
| Receiver halves (`PAIRS`, `<KEY>__RECV`) | **12** receiver clips | same block, `PAIRS = {...}` |
| **Owner .mocap clips total** | **24** | |
| Core combat/locomotion set (`BANNON_MOCAP_CORE`) | **26** clips | L44796 `CORE = [...]` |
| **Clip keys named in the game file** | **50** distinct | 24 + 26, no overlap |
| Full baked bank in the repo (`assets/moves/clips/`) | **973** files, 269.7 MB | game-file comments only (L561, L59714, L44817) — the file names no per-clip list, so 973 is the file's own measured figure, not an enumeration here |

Not counted: `UNIDENTIFIED_OUTDOOR_DIVE` — the file parks it unnamed until Mars
says what it is, so it is not a move. The 26 CORE clips are not owner moves
(they are mapped combat/taunt/locomotion) — out of §3.5 scope, noted for a
later pass, not converted here.

## Format (read from the file)

- Fetch path: `window.__clipJsonFetch` (L573) tries
  `assets/moves/clips/<KEY>.json.jgz` (gzipped first), then
  `assets/moves/clips/<KEY>.json`, locally and from
  `raw.githubusercontent.com/mhvnsnt/Bannon/main/`.
- Baked clip JSON: `{"dur": <s>, "keys": [{"t", "pose", "bones",
  "morphs"}]}` — `keys` are evenly spaced samples (default 24, baked by
  `extractClipFromGLTF`, L19356). Each bone value is
  `{rx, ry, rz (Euler XYZ radians), sc, sx, sy, sz, tx, ty, tz}`.
- Raw bone names are FBX form (`mixamorigLeftForeArm`, `mixamorig:Hips`)
  or BVH form (`.bones[LeftForeArm]`). Bone mapping is the engine's own
  `MOCAP_BONE_MAP` (L19312).
- `STUDIO.clips` is a runtime store only — the clip DATA is not in the
  game file; it is fetched from the Bannon repo at runtime.

## Conversion status

| | |
|---|---|
| Owner clips converted to preview files | **0 of 24** |
| Why | The source clip JSONs are not reachable from this VM. No local copy exists (checked `unreal-engine/Bannon/assets/moves/clips/` — absent; `bannon-newer-models-landing/repo/tools/mocap/` — tools only, no clip data). Remote fetch 404s: `raw.githubusercontent.com/mhvnsnt/Bannon/main/assets/moves/clips/CIPHER_FERAL_RUN.json` → HTTP 404, and the GitHub API contents listing for `assets/moves/clips` → HTTP 404. The converter below is ready to run the moment the clip files land — supply `assets/moves/clips/*.json` (or a Bannon repo checkout) and run it. |
| Unconverted | All 12 owner moves (24 clips: 12 attacker + 12 receiver). None is lost or skipped on judgement — the input data was unavailable, full stop. |
| Delivered instead | `convert_mocap_to_preview.py` (converter, tested on a synthetic STUDIO clip — see below), `library_patch.json` (12 library entries, game `Bannon`, cat per move), this note. |

## Converter test (synthetic clip, no real data needed)

The converter was run against a synthetic STUDIO-format clip (24 keys,
Hips + Spine + LeftForeArm + a face bone + a morph channel) to prove the
mapping end to end. Result: Hips/Spine/LeftForeArm tracks emitted with
quaternions + Hips positions; the face bone and morphs dropped and counted
in the stats, never faked onto a bone. Re-run with real data with:

```
python3 convert_mocap_to_preview.py <assets/moves/clips dir> <out dir>
```

## Caveats recorded in the converter (not hidden)

- Rotations are emitted as-is from the capture's local Euler angles. They
  are correct in the creator only where the capture rig's rest pose matches
  the Bannon Mixamo rest pose — the first converted clip needs an eye-check
  against the game file's own playback before the batch is trusted.
- The receiver offset is the engine dock offset (DERIVED, not measured from
  the capture). No `_staging.ring` is emitted for owner pairs — the capture
  carries no measured ring origin, so the creator stages the pair from the
  slot surface instead (Stage 3 code rule 1b).
- `TAG_POWERBOMB_GERMAN` is a 3-body capture (`bodies: 3` in the game
  file). The creator plays at most 2 performers (attacker + receiver) —
  the third body has no performer slot in PREVIEW_CLIPS.md format, so that
  move converts as a pair and the third body is a known gap, recorded in
  `library_patch.json` via the `bodies` field.
- Low-cover captures (Flying Headbutt 0.37, Double Pumphandle German 0.38)
  are converted as-is when the data lands — cover is carried in
  `library_patch.json` so the re-shoot call is visible, never a reason to
  drop the clip (owner law: banked and flagged, never deleted).
