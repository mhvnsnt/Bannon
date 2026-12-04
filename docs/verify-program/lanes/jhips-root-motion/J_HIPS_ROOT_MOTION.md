# J_Hips Part B (Root Motion) — Decoded

**Date:** 2026-11-19 · **Lane:** `jhips-root-motion` (Bannon verify-and-complete)
**Decoder:** `yanm_root.py` (this lane; also pushed to western-heart `tools/wwe/`)
**Result:** the root-motion track is DECODED and validated. All **138 PARTIAL**
moves in K2's 2K move study (Bannon PR #142) now have real attacker↔receiver
relative positioning and move to **FULL**.

---

## 1. Summary

W4's YANM decode left J_Hips Part B open ("format open"), and K2's report
said P2's Part B was absent entirely. Both were wrong, for the same reason:
**the length field counts 8-byte records, and `yanm.py` read it as 4-byte
records** — so W4's `hips_b_track` read only half the track, and K2's
"absent" P2 track was an artifact of the same half-read.

The decoded format:

- **Records:** 8 bytes, big-endian: `(i16 dx, i16 dy, i16 dz, u16 dt)`.
  True byte span = length × 8.
- **Timing:** `dt` = frames until the next keyframe. The dts sum exactly to
  the clip's frame count (274/279 primary clips; the rest are trimmed
  takes, see §4). Record 0 is always `(0,0,0,dt=0)`. Record *i* sits at
  frame `cumsum(dt[0..i-1])`.
- **Values:** each record is the root **displacement** over
  `[frame_i, frame_i + dt_i)` (forward convention). Position at keyframe
  *i* = forward cumulative sum of the values before *i*. `value/dt` is the
  per-frame velocity.
- **Scale:** the first trailing float of the J_Hips entry is cm per unit
  (~0.0002–0.0006, per clip).
- **Absolute start:** the next three trailing floats (cm) in a shared pair
  frame. The receiver starts at the origin (median |x|,|z| = 0.00 cm over
  134 pairs).
- **Coordinates (cm, shared pair frame, 60 fps):** x = lateral, y = vertical
  (+down; standing ≈3–10, lying ≈90–95), z = forward. Hips height above
  the mat ≈ 96 − y cm (±10 cm; HEIGHT_REF calibrated from 59
  planted-upright clips: median float2 + footY = 95.7).

## 2. The format, in detail

### 2.1 Record layout

```
offset  size  field
0       i16   dx   displacement in x over [frame, frame+dt)
2       i16   dy   displacement in y over [frame, frame+dt)
4       i16   dz   displacement in z over [frame, frame+dt)
6       u16   dt   frames until the next keyframe
```

The J_Hips entry's length field is the record count. The track starts at
the entry's Part B offset (0x4100 variant) or the third pair's offset
(0x5100 variant, §2.3).

### 2.2 Why displacement, not absolute position

- Raw values as absolute positions: jumps of thousands of units between
  adjacent records — physically impossible (meters per frame).
- Cumulative sum without scale: drifts meters on standing taunts.
- Forward displacement: `value/dt` is **~4.8× smoother** than the raw
  values across all 279 clips (mean |Δ| 907 vs 3580). The velocity profile
  is a smooth physical signal; the raw values are not.
- The backward reading (value = displacement over the *preceding*
  interval) is ruled out: record 1 sits at frame 0 with a nonzero value —
  a nonzero displacement over a zero-length interval.

### 2.3 Variants

| Variant | StartingID | Header len | Root motion | Trailing floats | Clips |
|---------|-----------|-----------|-------------|-----------------|-------|
| Standard | 0x4100 | 0x28 | Part B | +0x18 | 276/279 |
| Third-pair | 0x5100 | 0x30 | Third pair at +0x18 | +0x20 | 3/279 |

The 3 third-pair clips are all the **same clip** (Suplex 7 receiver,
50/C520 var 0 role 1), shared by `suplex`, `ground_to_air_suplex`, and
`skyfall_suplex`. Its third-pair dt-sum is exactly 528 = the frame count;
its Part B is 4-byte records (a different track, not root motion).

### 2.4 Edge cases

- **Trimmed takes** (`eye_rake`, both roles): the track's dt-sum (169)
  exceeds the clip length (98/153 frames) — the source take was longer
  than the clip. Records past the clip end are flagged (`truncated=True`)
  and excluded from sampling; in-clip records are valid.
- **Saturated record** (meaning OPEN — see §5): every clip carries exactly
  one record with |value| == 32766 (0x7FFE) in one channel. It corrupts
  1-frame speed readings (a single-frame spike, e.g. 1313 cm/s on the
  brainbuster vs 858 cm/s smoothed), so all max-speed metrics in the
  updated files use 5-frame smoothed speeds. If it is a clamp, the
  position error it introduces is bounded by ~one record's displacement
  (~5 cm).

## 3. Validation evidence

Validated on all 279 primary clips (28,748 records) plus per-move
spot checks. The checks that matter:

### 3.1 Structural (all 279 clips)

- **dt-sum = frame count:** 274/279 exactly; the other 5 are the trimmed
  takes (eye_rake both roles + 3 more), where the track runs past the clip
  end. A wrong record size or timing reading would not sum to the frame
  count on 98% of clips.
- **P2's Part B is present in all 279 clips** — K2's "absent" was the
  half-read artifact.
- **Smoothness:** value/dt is ~4.8× smoother than raw values (mean |Δ|
  907 vs 3580) across all clips — the signature of a real velocity signal.

### 3.2 Physical plausibility (spot moves)

| Move | Check | Result |
|------|-------|--------|
| Running big boot | attacker run-up | 2.6 m at 2.8–4.6 m/s, decelerating into the kick |
| Moonwalk | attacker glide | 2.2 m at 0.6–0.9 m/s |
| Running Man (dance) | in-place | stays within 32 cm; net (−21, 0, −10) cm |
| Spear | pair | attacker starts 2.6 m out, runs through, ends standing 1.4 m past; receiver ends lying at y=94.5 |
| Vertical suplex (0x5100) | receiver | held at ~184 cm (y=−90), slammed to y=95.5; attacker dips to y=85.8 then stands again |
| German suplex | pair | min separation 30.9 cm at frame 83 = exactly the FK fall-onset frame; receiver max speed 523 cm/s at f=113; landing frame 119 vs max-inclination frame 126 (sensible ordering) |
| Apron 450 splash | attacker dive | starts crouched on the top rope (251 cm, 161 cm to the side), dives, lands on the receiver at f=42 (19 cm), recovers to a bent-over stance (93 cm) |
| Showboat dropkick | receiver | stumbles backward 2.5 m while staying upright (FK max incl 31.6° — agrees) |

### 3.3 Pair-frame alignment (all 138 moves)

- **Start separation:** median 123 cm (p5 73, p95 263, max 349) — grapple
  setups cluster ~1.2 m; dives/runs start further out.
- **End separation:** median 164 cm (p5 45, p95 273, max 416) — the max is
  showboat_dropkick, where both performers move apart (attacker recoils,
  receiver stumbles 2.5 m).
- **Receiver end height:** median 2 cm (p5 1, p95 29) — most receivers end
  lying on the mat. The two mid-range values are pins: backslide_pin
  (43 cm) and small_package (26 cm) — hips raised in the pin, correct.
- **Approach direction:** over 19 running/dive moves, the attacker's
  approach displacement points at the receiver (median angle 15.5°,
  88% < 45°).
- **Landing frames:** 91/138 moves have a receiver landing frame (the
  receiver drops to the mat); the other 47 are submissions/pins where the
  receiver never drops, or dives where the receiver starts lying down.

### 3.4 Rejected hypotheses (do not revisit)

- Raw values as absolute positions (jumps of thousands/frame).
- Cumulative sum without scale (drifts meters on standing taunts).
- Local-frame rotation (rotating by hips/yaw made Roar worse).
- Per-clip mean subtraction; even/odd/mod interleaving (no smoothness gain).
- Quaternions (|v| max 39519/32767 > 1).

### 3.5 Plots

`plots/german_suplex.png` (2×2: top-down + side view, before vs after) and
`plots/apron_450.png` (side view of the dive, before vs after). Before =
hips frozen at the start position (what K2 had); after = the decoded
trajectory.

## 4. What it unlocks: 138 PARTIAL → FULL

Every PARTIAL move's `positioning` section now carries real data
(`out/ik/2k/*.json` in this lane, 138 files):

- `positioning.status`: `"decoded"` (was `"unavailable"`).
- `method`, `coordinate_frame`: the decode method + the shared pair frame.
- `decoder_validation`: per-clip variant, scale, frame count, dt-sum
  checks, truncated flag, saturated-record frame/channel/value.
- `root_motion`: start/end position per performer (cm).
- `translation_keyframes`: attacker_cm, receiver_cm, relative_cm,
  horizontal_distance_cm, distance_cm at 0/25/50/75/100% of the clip plus
  the receiver fall-onset and max-inclination frames and the shared event
  frames (5–12 keyframes per move, median 8).
- `metrics`: initial/minimum/end separation, path lengths, net
  displacements, max speeds (5-frame smoothed), receiver apex/landing
  frames, end heights.
- `coverage`: `partial` → `full`; `gap_reason`: → `null`.
- `frame_note` on the 1 move with unequal-length pair clips.

**Untouched:** all IK data, reaction data, flags, naming, mapping, and
facing/event tables — verified by diff against the K2 originals (no
unintended field changes). Three prose strings were updated where they
asserted the decode doesn't exist (`ik.method` sentence,
`ik.limitations[0]`, `reaction_note` tail) so the files don't contradict
themselves; no IK/reaction DATA changed.

Resulting coverage: **FULL 141** (3 taunts + 138) / **GAP 34** = 175 moves.

## 5. What remains / open items

1. **Pair-frame ↔ FK file-frame transform (NOT established).** The root
   trajectories live in the shared pair frame; the FK joint positions
   live in each clip's own file frame. The transform between them is not
   known (the toe-yaw check was inconclusive — toe yaw is noisy mid-run
   and airborne; Ch_rotation yaw0 ≈ 0 for both performers, normalized per
   clip). **Do NOT combine FK joint positions with root trajectories
   yet.** This is the viewer lane's open item.
2. **The saturated record's meaning.** Exactly one record per clip at
   |value| 32766 (0x7FFE), channel y 178 / z 75 / x 26, value +32766 190× /
   −32766 88× / +32767 1×. Tested and NOT: the speed peak (median 10
   frames off, 46% within 5), the landing frame (median 14 off, 34%
   within 5), the max-inclination frame (median 36 off, 10% within 5),
   the acceleration peak (median 22 off, 21% within 5), or a shared event
   frame (1% hit rate). Recorded per-clip in `decoder_validation` for a
   future lane. Position impact if it is a clamp: ≤ ~5 cm.
3. **Taunt prose nit (out of scope, do not fix here).** The 3 FULL taunts'
   `ik.method` still says "J_Hips Part B undecoded" (stale parenthetical).
   Follow-up for the K2 lane or a cleanup pass.
4. **0DAECC2D Part A** remains tiny/unresolved as a position signal
   (range ≈ −13..+10, first ≈ last ≈ 0) — not needed, since Part B
   decodes. No further work.
5. **HEIGHT_REF is ±10 cm.** Hips height above the mat ≈ 96 − y cm is a
   calibration, not an exact survey. Good enough for positioning and
   viewer work; a future lane with a known-pose calibration clip could
   tighten it.

## 6. Files

| File | What |
|------|------|
| `yanm_root.py` | Decoder module + CLI (`yanm_root.py <clip.yanm> [--json]`). Handles both variants + truncation. |
| `apply_root_motion.py` | Applies the decode to the 138 PARTIAL JSONs (ran with `--all`: 138/138). |
| `plot_trajectories.py` | Makes the before/after PNGs. |
| `plots/german_suplex.png`, `plots/apron_450.png` | Visual proof. |
| `analyze_h1.py` | H1 smoothness/dt-sum scan across 279 clips. |
| `test_h2_localframe.py` | Local-frame hypothesis test (rejected). |
| `out/ik/2k/*.json` | The 138 updated per-move JSONs (mirror of K2's out dir). |

## 7. PRs

- **Bannon:** PR #148 (branch `muse/jhips-root-motion`, base
  `muse/k2-2k-move-study` — stacks on K2's PR #142): the 138 updated
  JSONs (+40,103/−967, mergeable). Commit 0fac5cd8.
  https://github.com/mhvnsnt/Bannon/pull/148
- **Western-heart:** PR #1778 (branch `muse/jhips-root-motion`, base
  `muse/w4-yanm-decode` — stacks on W4's PR #1775, which is open, not
  merged): `yanm_root.py` + `hips_b_track` fix + `YOBJ-YANM.md` Root
  motion section + README. Commit 796df7c4.
  https://github.com/mhvnsnt/western-heart/pull/1778

No merges — Mars reviews first.
