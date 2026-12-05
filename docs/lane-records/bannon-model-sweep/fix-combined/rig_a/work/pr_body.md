## C-RIG-A — Flipped-frame rig fix (Goldust + 7 referee bases)

**11/11 fixed, 0 unfixable.** Base: main @ `61a17460`. One commit.
**Do NOT merge** — the parent orchestrator merges after origin verification.

### The defect

The skeleton is in the raw converter's FLIPPED frame (J_Head bind
y=0.398 vs canonical ~1.78) while the mesh is canonical. Under any
pose the arms stretch into long drooping arcs and fingers trail below
the feet. Poke counts on these files are stretch artifacts, not real
poke-through. All 7 referee bases also carry the one-sided UV
mis-map (left leg brown vs right striped).

### The fix (NOT the briefed pure PS-6 flip)

A pure PS-6 flip F(x,y,z)=(-x,C-y,z) is **wrong for the arms**: it is
exact for the spine chain (0.00°) but would MIRROR the arms (left
wrist lands at x=-0.67 where the right-arm mesh is; mesh centroids
prove the arms need G=(x,C-y,z), a reflection no rigid reframe can
produce). Joint-by-joint analysis vs the canonical reference
(`referee_2_00`, same skeleton family) showed the converter mangled
specific joints' LOCAL rotations instead: `J_Hips` = R_canon·Rz180
(exact), legs Rz180-conjugated, clavicles 157.48° off with no clean
frame model.

So the fix transplants the canonical LOCAL ROTATIONS for the 19
affected J_* joints (hips, 2 clavicles, 2 shoulders, 2 legs, 8 finger
joints, 2 thumbs), keeps every translation / helper / face joint
untouched, and recomputes ALL 175 IBMs from the actual new world
binds (IBM = inv(worldBind)). Result is EXACTLY the canonical
skeleton: rest positions vs canonical worst 0.25 mm, idle-pose FK
vs canonical worst 0.16 mm, median 0.00 mm both.

C = **2.1741** on all 11 files (hips 2×y, head, neck all agree exactly).

### diag_flip.py transpose bug (read this before reviewing IBM numbers)

`scan-gap193/diag_flip.py` reads MAT4 IBM accessors row-major, but
glTF stores MAT4 column-major — it reports **163/175 IBM failures on
EVERY file, including known-good canonical ones**. With the corrected
reading, IBM × bind = I holds 0/175 before AND after the fix (worst
err ~1e-7 after float32 round-trip). The IBMs were never broken; only
the frame was. The per-file table below gives both numbers. The
one-line transpose fix for `diag_flip.py` is owed as a follow-up.

### UV remap (7 referee bases)

Left leg's UVs copied from the mirrored right leg's (paired 1:1 by
mirrored mesh position, v-matched among seam twins; max |dv| 0.0024).
The mirror formula (u' = 1.313 − u) was verified (axis 0.6566,
matching S2's f_10 value) but NOT used — per-pair sums have std 0.13,
so the formula can't give exact overlap; copying does. Three catches
fixed along the way: seam twins (v-matched pairing), the thigh
(dominated by H_Hip_*_OS1 helpers, not J_Leg — expanded selection),
and the waistband (ALL pants-island J_Hips verts at y 1.05–1.14, not
just brown-sampling ones — a brown gate leaves triangles whose
interiors cross brown). Verified at triangle level: 0/402 waistband
triangles sample brown; both legs sample identical colors.

### Per-file results

| File | J_Head y before → after | IBM fail (buggy diag / corrected) before → after | UV remapped | Gate |
|---|---|---|---|---|
| pablo_goldust_blackreign | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | — | PASS |
| pablo_goldust_abstract | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | — | PASS |
| pablo_goldust_minotaur | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | — | PASS |
| goldust/default_attire | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | — | PASS |
| referee_50_2019/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | 980v | PASS |
| referee_2_30/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | 980v | PASS |
| referee_2_40/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | 980v | PASS |
| referee_90_2019/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | 998v | PASS |
| referee_80_2019/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | 980v | PASS |
| referee_10_2019/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | 992v | PASS |
| referee_20_2019/base | 0.398 → 1.776 | 163/175 / 0/175 → 163/175* / 0/175 | 994v | PASS |

\* The buggy diag still reports 163/175 after the fix — it misreads
every file's IBMs. The corrected diag (0/175) is the true state.

Gates PASS before → PASS after on all 11 (the 4 Goldust-geometry
files carry the same pre-existing C1 lean-zone WARN, taper 0.1392 /
dip 0.0557, before and after — mesh untouched).

### Verification

- Corrected diag: J_Head y 1.776, J_Neck 1.647, IBM 0/175 on all 11.
- Idle-pose FK vs canonical referee_2_00: worst 0.16 mm, 0 joints >5 mm.
- Renders eye-checked front + threeq, before + after, all 11 files
  (44 PNGs in the lane workdir): BEFORE shows drooping arm arcs,
  trailing fingers, tangled legs (+ one brown leg on refs); AFTER
  shows normal standing figures, arms at sides, both legs striped
  including thigh and waistband.
- Pre-existing, untouched, noted: dark gray chest patch on the refs
  (in the source texture, visible in BEFORE renders too); small dark
  mark on Goldust's left shoulder (texture).

### Follow-ups owed (not this PR)

1. Fix `scan-gap193/diag_flip.py` MAT4 transpose bug (one line) —
   the rig_b lane must use the corrected diag.
2. The brief's PS-6-flip prescription is wrong for full bodies —
   rig_b should use this lane's transplant fix.
3. The texture-uv lane should use the expanded leg selection +
   waistband pass from this lane's `uv_remap.py`, or it will ship
   brown thighs / a brown waistband patch.
