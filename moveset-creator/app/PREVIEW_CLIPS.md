# Move preview clips — format contract

The creator plays a move on the 3D body in the preview pane whenever the
player selects it — tapping a browser row, a slot card, a finisher or
signature card, or a practice trial row — and the PREVIEW button (browser
footer, slots/finishers/signatures footers) replays it explicitly. All of
that works **if a clip file exists for that move**. No clip file = the
pending state ("NO PREVIEW CLIP YET — ANIMATION FIX IN PROGRESS"). The
player never fakes a move: no stick figures, no wrong-looking animation,
no procedural guess at the motion.

## Where clips live

`app/data/previews/<moveId>.json` — one file per move, named by the move's
library key (the `id` in `data/library.json`, e.g.
`koc2_german_suplex`). The player fetches this file when PREVIEW is
pressed for that move. A 404 means "no clip yet" — the pending state.

## Format

```json
{
  "move": "koc2_german_suplex",
  "fps": 30,
  "duration": 2.1,
  "loop": true,
  "performers": [
    {
      "role": "attacker",
      "tracks": {
        "mixamorig:Hips": [
          { "t": 0.0, "q": [0, 0, 0, 1], "p": [0, 1.0, 0] },
          { "t": 0.5, "q": [0, 0.1, 0, 0.99], "p": [0.1, 0.9, 0.2] }
        ],
        "mixamorig:Spine": [ "..." ]
      }
    },
    { "role": "receiver", "tracks": { "..." } }
  ]
}
```

- `fps`: the frame rate the keyframe times assume (informational — the
  player interpolates by time, not by frame).
- `duration`: clip length in seconds.
- `loop`: whether the preview loops (default true).
- `performers`: one entry per body in the move. `attacker` is required;
  `receiver` is optional (solo moves — taunts, strikes with no contact —
  have just the attacker). The receiver plays on the cloned Bannon body.
- `tracks`: bone name → keyframe list. Bone names are the BANNON model's
  Mixamo bones (`mixamorig:Hips`, `mixamorig:Spine`, `mixamorig:Spine1`,
  `mixamorig:Spine2`, `mixamorig:Neck`, `mixamorig:Head`,
  `mixamorig:LeftArm`, `mixamorig:LeftForeArm`, `mixamorig:LeftHand`,
  `mixamorig:RightArm`, `mixamorig:RightForeArm`, `mixamorig:RightHand`,
  `mixamorig:LeftUpLeg`, `mixamorig:LeftLeg`, `mixamorig:LeftFoot`,
  `mixamorig:LeftToeBase`, `mixamorig:RightUpLeg`, `mixamorig:RightLeg`,
  `mixamorig:RightFoot`, `mixamorig:RightToeBase`, plus the finger bones).
  Bones with no track hold their bind pose.
  NOTE (v12, 2026-11-23): three.js GLTFLoader sanitizes bone names on load
  (whitespace → `_`, strip `[ ] . : /`), so the scene bones are
  `mixamorigHips` (no colon). The player accepts BOTH forms — export with
  colons per this contract, or sanitized like the 4,831 live clips; both
  play identically. (Before v12 only the sanitized form played — v11 resolved the bone lookup but not the base-pose lookup, and threw on colon clips.)
- NO BONE LIMITING (Mars, 2026-11-21): a clip MUST carry a track for
  EVERY joint the source animation drives — fingers, wrists, ankles and
  feet, clavicles, and every spine segment independently. The player
  applies every track the clip carries and drops none; if a joint doesn't
  move in the preview, the clip is missing its track, not the player
  limiting it. (The VPW2 converter v1.2 dropped fingers, wrists, ankles
  and clavicles — that is the defect this rule forbids repeating.)
- Each keyframe: `t` (seconds), `q` (quaternion `[x, y, z, w]`, XYZW,
  relative to the bone's bind-pose rotation), `p` (position `[x, y, z]`
  in ring metres, relative to the bone's bind-pose position — only the
  Hips track normally carries `p`). Keyframes must be sorted by `t`.
  The player slerps quaternions and lerps positions between keyframes.
- Clip space: the ring mat top is y = 0; the player adds the mat height.
  The attacker starts at the model's home spot (x +0.5, z +1.0); the
  receiver starts opposite (x -0.5, z -1.0), facing the attacker.
- `_staging` (v14, 2026-11-23): a paired move may carry a top-level
  `_staging` block giving the receiver's TRUE placement in move space
  (2K26 rig scale, metres, glTF frame), derived from the attacker's
  `J_Opponent` locator — the two clips are each recorded in their own
  local space and do NOT share an origin. When present, the player
  places the receiver's body at `_staging.receiver` (offset + yaw,
  relative to the attacker, offset scaled by the body's fitObject
  scale) instead of the hardcoded (-0.5, -1.0) spot:
  ```json
  "_staging": { "receiver": { "position": [0.3639, 0.0, -1.2176], "yaw_deg": 0 } }
  ```
  (Motion 4022 "Suplex 8": 1.27 m, yaw 0 — exact to 2.1 mm / 0.13 deg
  over the full 10 s clip. The hardcoded spot is 2.24 m + extra yaw
  and misses contact.) Clips without `_staging` keep the hardcoded
  spot. NOTE: the receiver's Hips-p track is a WORLD offset, applied
  in the model's local frame — correct while the staging yaw is 0; a
  future clip with nonzero staging yaw needs its Hips-p rotated by
  -yaw before sampling (player follow-up, not yet built).

## Who produces the clips

The animation-diagnosis lane (German Suplex proof) owns producing these
clips. Its converter output must be retargeted to the Mixamo bone names
above when exported to this format. When the German Suplex proof is
accepted, its clip lands here first (`koc2_german_suplex` or the matching
library key), and PREVIEW starts working for real on that move.
