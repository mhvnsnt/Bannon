# Crowd Placement Fix — audience seats only, ramp CLEAR

Mars's order 2026-11-22 ~05:47: crowd members are spawning ALL OVER THE RAMP
in the live build. They belong in the audience seats only. The ramp must be
CLEAR. This doc is the diagnosis, the measured ramp volume, and the fix.

## Diagnosis (verified, not assumed)

The #266 crowd brick (`BANNON_CROWD_2K`, v1.2.0-2kcrowd-real) clears its
entrance corridor along `stageDir`, which it derives from the BOWL's stage
side: bowl-local −X through the bowl matrix (`updateStageDir`). In the
default RAW_2K arena the brick adopts the arena bowl's transform (rotation 0,
scale 1, y −0.85 — `pollArena2K` finds the `BANNON_2K_RAW_2K` group), so
`stageDir` becomes −X and the corridor it clears is −X.

But the ramp the player sees is on **−Z**. Three independent measurements
agree:

| Source | Measurement | Side |
|---|---|---|
| 2K19 floor GLB `arfloor00062.glb` (measured 2026-11-22) | ramp walkway x ±2.0, z −25.4..−10.2; stage deck x ±9.0, z −38.9..−10.2; tron screens z −31.4 | −Z |
| 2K26 layout data (`docs/2K26-RING-ASSEMBLY.md`, `measure_arena.json`) | titantron (0, 3.24, −32.98); ringside fence stage side z −8.7..−19.7 | −Z |
| Bannon procedural stage (`buildArenaStage`) | stageZ = −(HZ+8.5) = −10.7; ramp x ±1.3, z −8.6..−1.1; deck x ±5.5, z −12.8..−8.6 | −Z |

The bowl SHELL's tier gap genuinely is −X — measured in `arstadium00029.glb`
2026-11-22: no lower-bowl tiers (y 0..10, r 10..60) in the 135°..225° wedge,
centred on 180° (−X). So the bowl gap and the entrance point DIFFERENT ways
in 2K19's own data, and the crowd brick followed the wrong one for the floor
seats. (Whether 2K19 rotates one of the two GLBs at assembly time, or the
converter framed them differently, doesn't matter for the fix: in Bannon's
game both load at identity into the same group, so the visible ramp is −Z
and the cleared corridor must be −Z.)

The existing harness (`tools/harness/crowd_2k_real_truth.cjs`) never caught
it: it only tests the DEFAULT bowl transform (rotY −90°, `stageDir` −Z,
where corridor and ramp agree), and its violator check is measured against
`stageDir` itself — self-referential, so a wrong `stageDir` still passes.

## Measured impact (live seat code, Node, same generator)

| Case | Seats | Fans in the −Z ramp volume | Fans in the −X corridor |
|---|---|---|---|
| RAW / medium / adopted (live RAW_2K) | 3000 | **154** (73 corridor + 81 deck) | 0 |
| RAW / low / adopted (phones) | 1500 | **78** (34 + 44) | 0 |
| WRESTLEMANIA / medium / adopted | 3000 | **121** (40 + 81) | 0 |
| RAW / medium / default (procedural) | 3000 | 5 (deck corners) | 75 (legit −X seats) |
| WRESTLEMANIA / medium / default | 3000 | 67 (deck corners) | 54 (legit −X seats) |

The adopted transform clears −X perfectly (0 violators) while 154 fans stand
on the real ramp — floor fans at (0, 0, −5), dead centre on the ramp, plus
lower-bowl fans on the stage deck. That is exactly what Mars reported.

## The ramp volume (world space, measured)

```js
corridor: { xHalf: 2.2, zMin: -39, zMax: -1.0, yMax: 3.0, pushX: 2.6 }
deck:     { xHalf: 9.2, zMin: -39, zMax: -8.4, yMax: 3.0, pushX: 9.6 }
```

- **Corridor** — the walkway: 2K19 ramp x ±2.0, z −25.4..−10.2; procedural
  ramp x ±1.3, z −8.6..−1.1. 2.2 is the corridor half-width the crowd brick
  itself uses; z runs −39..−1 so the whole walk from the ring apron to the
  stage deck is clear.
- **Deck** — the stage platform: 2K19 deck x ±9.0, z −38.9..−10.2;
  procedural deck x ±5.5, z −12.8..−8.6. The union box covers both.
- **yMax 3.0** — only seats a fan could stand on block the ramp; upper-bowl
  seats above the ramp's ground projection do not (same rule as the crowd
  harness).

## The fix (`tools/crowd/BANNON_CROWD_PLACEMENT_FIX.html`)

Append-only brick, no engine edits, no crowd-brick edits. After every crowd
build it sweeps the fans and moves any whose seat falls inside the ramp
volume sideways out of it, to the nearest audience seat position:

- Same z, same height, same tier — the fan keeps its row, it just steps
  aside (corridor → |x| = 2.6; deck → |x| = 9.6; a corridor push that lands
  in the deck box chains to the deck push).
- Re-aimed at the ring: every part matrix is rotated about the fan's hip
  axis by the yaw delta and translated. The per-frame bob only writes
  instance-matrix Y (element 13), so the move persists; arms recompose per
  frame from their stored shoulder pos + the fan's yaw, so both are updated.
- Chairs follow: the arena-systems brick (#317) places chairs at the fans'
  seats, so after moving fans the brick forces its re-seat
  (`setSeating(true)`) and the chairs land at the corrected seats. The
  arena-systems brick's own comment assumes the crowd keeps the corridor
  clear ("chairs inherit the crowd's ramp corridor automatically") — that
  assumption was false under the adopted transform, which is why this fix
  also re-seats.
- Works with all three crowd modes (2k procedural, 2k-real faced bodies,
  kaykit) and the old crowd — the fan-record shape
  (seat/hip/parts/armL/armR) is shared by the procedural and real factories.
  The old crowd and KayKit are re-swept as a backstop (both already guard
  −Z: the engine's `pz<-3.0` guard and `patchKaykitSlots`).
- Hooks: `buildArena` wrap (outermost — runs after the crowd build AND the
  arena-systems seating), `updateArenaAnim` wrap with a 1 s poll (catches
  rebuilds that never call `buildArena`: bowl adoption, setQuality/setDef),
  `BANNON_CROWD_2K.rebuild` / `onArenaBuilt` wraps. Kill switch:
  `BANNON_CROWD_PLACEMENT.setEnabled(false)` rebuilds the crowd to its
  original layout.
- Sector culling: moved fans stay in their baked sector's InstancedMesh.
  The move is sideways (≤ ~10 m) inside a sector whose bounding sphere spans
  tens of metres, so the fan stays inside its baked sphere — no
  re-bucketing needed.

## Verification

- Harness `tools/harness/crowd_placement_truth.cjs`: 58 checks, all passing.
  The two key properties: the OLD layout FAILS the ramp-clear rule (bug
  reproduced: 154/78/121 violators on the adopted transform) and the FIXED
  layout PASSES (0 in the volume in all five def/quality/transform
  combinations; relocated seats stay in the arena; z/y/tier unchanged).
  Plus `relocateFan` unit tests (procedural + real fan records, yaw
  recompose, bob Y untouched, arm shoulder pos) and engine-file checks
  (brick 1× in src + dist, regions byte-identical, old-crowd −Z guard kept).
- The harness reads the seat generator from the ENGINE file, not the
  standalone `tools/crowd/BANNON_CROWD_2K_REAL.html` — that file is STALE
  (it lacks the device-quality default, the hard-cam wedge and the
  phone-budget geometry the engine region carries). The existing
  `crowd_2k_real_truth.cjs` reads the stale file; that drift belongs to the
  reconcile lane.
- Blender renders (in the lane workdir, not the repo): wide shot before
  (fans on the ramp, violators tinted red) + after (ramp clear, fans seated
  beside it), eye-checked. NOT verified in-game yet — the v3 deploy +
  playtest is owed after the merge.

## Known limitations

- Relocated tier fans keep their virtual-bowl height: a lower-bowl fan moved
  from above the ramp to beside the stage keeps its bowl-profile y, which
  may float above the real floor there. That float exists in the unmoved
  seats too (the crowd brick seats on a virtual bowl, not the real shell) —
  seating fans ON the real bowl surface is the crowd brick's bowl-model work,
  out of this fix's scope. The near-ramp moved fans are floor seats (y = 0),
  so the visible ramp area reads correctly.
- The deck box extends to z −8.4, which in a 2K arena is open floor in front
  of the stage (the 2K19 deck ends at −10.2). A handful of ringside seats in
  front of the stage move sideways with it. Deliberate: one rule that keeps
  the stage front clear in both arena families beats a per-arena volume.
- The fix cannot move fans whose parts were baked without records (none in
  the current factories — every part carries `{im, i, baseY}`).
