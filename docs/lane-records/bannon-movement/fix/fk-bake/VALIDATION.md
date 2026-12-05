# FK bake validation — 2K26 clips -> Bannon frame

Baked 2026-11-20T20:24:01.729Z by `fix/fk-bake-2k.js`. Motion 24 (Ground Attack Reversal – Head, 111f) + entrance 8407 (1,361f).
Rotation interpretation detected at runtime: motion 24 = **abs**, entrance = **abs** (see A2 in the script header). Euler order assumed XYZ intrinsic (A1).

## Position-only checks (rotation-order independent — the root-motion channel)

| Check | Baked | STUDY_2K §3 | Tol | Verdict |
|---|---|---|---|---|
| Motion 24 root travel | 225.9 cm | 225.9 cm | ±2 | PASS |
| Motion 24 hips Y standing (f0) | 94.58 cm | 94.58 cm | ±1 | PASS |
| Motion 24 hips Y at contact (min) | 3.3 cm | 3.3 cm | ±1 | PASS |
| Motion 24 contact frame | 69 f | 69 f | ±3 | PASS |
| Motion 24 net yaw | 1.571 rad | 1.571 rad | ±0.05 | PASS |
| Motion 24 peak root speed | 451.2 cm/s | 396 cm/s | ±60 | PASS |
| Entrance 8407 path length | 916.6 cm | 916.6 cm | ±5 | PASS |
| Entrance 8407 max root speed | 138.3 cm/s | 138 cm/s | ±20 | PASS |
| Entrance 8407 duration | 22.683 s | 22.7 s | ±0.1 | PASS |
| Entrance 8407 root Y (stage height) | 106.9 cm | 106.9 cm | ±1 | PASS |

## FK joint bake: BLOCKED (honest status, not hidden)

The FK joint bake (2K rotations -> Bannon position targets) is **not**
emitted: the CM Punk GLB bind pose is inverted under a plain glTF FK —
rest-pose FK puts the head at 0.40 m and the feet at 2.07 m (spine down,
legs up from hips at 1.09 m). The `J_Hips` rest quaternion
(0.707, -0.707, 0, 0) maps hips-local +X (the spine direction) to world
-Y instead of +Y, so the GLB rest quaternions cannot anchor the FK
without the converter's frame convention. Separately, motion 24 frame-0
`J_Hips` Euler [0.632, -0.579, 0.645] matches neither the GLB rest Euler
[-3.142, 0, -1.571] nor zero, so the clip rotation frame is also
unresolved (absolute vs delta, Euler order). The first FK attempt
produced a median head height of -0.19 m — visibly wrong, so no clip
JSON is shipped. The root-motion channel above (position tracks only)
is unaffected and validates exactly; it is the part the fix lane uses
(live root-velocity feedforward, validated against motion 24 offline).
Unblocking the joint bake needs the GLB converter's frame notes or a
brute-force search over rotation conventions — out of scope for this lane.

## Motion 24 phases (re-derived from the baked curves)

```json
{
 "anticipation": [
  0,
  15
 ],
 "snap": [
  15,
  18
 ],
 "burst": [
  18,
  24
 ],
 "fall_slide": [
  24,
  69
 ],
 "contact_frame": 69,
 "contact_hipsY_cm": 3.3,
 "settle": [
  69,
  95
 ],
 "hold": [
  95,
  110
 ]
}
```

STUDY_2K §3.1 reference: anticipation 0–15, snap 15–18, burst 18–24, fall/slide 24–69, contact 69, settle 69–96, hold 96–111.

## Files

- `motion24_root.json` — per-frame root motion + summary (111 frames).
- `entrance8407_root.json` — per-frame root motion + summary (1,361 frames).
- Bannon-format clip JSONs NOT emitted — FK joint bake blocked (see above).
