# 2K26 clip root-motion decoders

Working decode scripts from the movement study (see
`docs/movement/STUDY_2K.md`). They decode real 2K26 animation clips with
Aurora's codec.

- `decode-root.js`, `decode-root2.js`, `decode-root3.js` — root-motion
  decoders (successive iterations; `decode-root3.js` is the latest).
- `decode-t25.js` — decoder for the motion-25 variant (mirrored grapple
  clip; mirrors are authored, not runtime-flipped).

Key findings baked into these scripts: clip track IDs are FNV-1a-64 hashes
of bone names; only `J_Hips`, `J_Root`, and `J_anim_origin` carry position
(everything else is rotation-only, Euler, radians, cm units); `J_Root` is
planar XZ + yaw with Y always 0 in match clips.
