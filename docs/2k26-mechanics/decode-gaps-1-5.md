# Decode Gaps 1–5 — Landing Report (2026-11-29)

Mars's order (2026-11-29 ~11:06): decode the CAK Havok folders and everything
else not yet decoded/decrypted/extracted — find it already done first, decode
only genuine gaps. Source of truth for the gap list:
`~/workspace/decode-gap-sweep/REPORT.md`.

## Item 1 — Havok .hkt parse (HEADLINE) — DONE
**`havok-hkt-decode.md` + `havok-physics-constants.json` + tools.**
170 `.hkt` files (3,326,184 bytes, bakedfile01 + bakedfile03 Props/Arena),
Havok binary tagfile `TAG0`, SDK **2025.01.00**, all classes `hknp*`.
No generic parser works (havok-formats refuses SDK 2025.01; TagTools is
Python 2 / 2018-only; HKLib needs .NET). A custom Python 3 reader was
written (`tools/2k26-havok/hkt_read.py`, `hkt_extract.py`); all 170 files
parse, 0 errors. **First public decode of Havok physics data for 2K26
(and 2K22–2K25).**

Real numeric constants recovered:
- **gravityFactor = 1.875** (all 676 bodies — props fall at 1.875× world
  gravity). World gravity itself is NOT in these files (no
  `hknpRefWorldCinfo` objects; set by the game at runtime). No standalone
  `hknpMotionProperties` objects — the factor lives inline in every
  `ExtendedBodyCinfo` at +152.
- maxLinearSpeed **3.640625** m/s, maxAngularSpeed **3.390625** rad/s,
  linear/angular damping 0.0 (all 676 bodies).
- Materials (676): friction **1.75** (643), restitution **1.699** (398) /
  1.574 (141) / 0.0 (103); weldingTolerance 0.05; maxContactImpulse FLT_MAX;
  massChangerHeavyObjectFactor 1.875.
- Masses: body mass f32 @+128 (0.0 = static, 335; then 10.0, 5.0, 4.08 —
  Damian's chair — 20.0, …); shape mass f32 @+56 in the 64-byte
  compressed struct (verified 341/341 dynamic bodies match).
- Shared motion properties (311): timeFactor 1.0; deactivation 0.0025 /
  0.0025 / 1.0; full-cast −0.5 / −0.125 / −0.25 / −0.0875 / 0.01 / 0.025 /
  2.5e-05 / 0.05 / 0.05.
- NOT in these files: damage, momentum, stamina — spec §6 headline stands
  for props. `hkCompressedMassProperties` center-of-mass/inertia is still
  bit-packed (raw hex preserved); TBOD member-record anomaly (DeclFlags
  0xA0) documented, not yet cracked.

## Item 2 — G17 small tables — DONE
**`g17-small-tables.md` + 3 dumps.** Fixed the `jsfb_dump.py` crash on
`CAMoveSet_Blocker.jsfb` (field 0 is a scalar hash `0xB562C45A`, not a
vector — the dumper dereferenced it unchecked; fix in
`tools/2k26-mechanics/jsfb_dump_fixed.py`, validates the root vector
before reading it). All three files decode: Blocker = single root table
(hashes 0xB562C45A / 0xAEB1BCC9, scalar 156); MoveSetPatch = 9 records,
a clean 3×2 grid (moves 109/271/958 at slots 33/34 → 40002/50236);
InvalidMovesetMoves = one u64 hash (7912694156743218062). Hash→move-name
resolution is open (hashes not in the decoded tables).

## Item 3 — G11/G12 schema recovery — DONE (structure pinned)
**`g11-g12-schema-recovery.md` + shape JSONs + tools** (`jsfb_shape.py`,
`jsfb_2level.py` — a full recursive dump OOMs on both files, so these
shallow tools are the instrument). CAMMoveData (14,999 recs, 56 fields):
f0 = move-name string; f1/f4 = move ids (same pool, 65535 = none); f3/f5
= u64 hashes; f10 = vec of 7, f15 = vec of 2, f18 = vec of 1 (all recs);
f32/f35/f54 = vectors of u32 (NOT nested tables — corrects the earlier
reading); f36/f55 = nested tables, usually empty; **the 1,982-record
subset** (f16 = vec of 1 scalar + f17 = vec of 1 table, same 1,982 recs).
CharProfile (922 recs, 2 fields): f0 = profile id; f1 = nested attributes
table (702 recs, 50/52/53 fields) or flat vec (190). **Height confirmed:
nested f6 = height in cm (float), 153–222 cm, present in 378/702.**
Most nested-field semantics still need the FlatBuffers schema or a
cross-reference — structure is pinned, naming is the follow-up.

## Item 4 — G16 timing + G7 chain payload — DONE
**`g16-g7-timing-chains.md` + linkers dump.**
- G16: denominator is 150 baked = 97 full + 24 LIFT + 24 DLV + 5 windowed
  strikes. Strikes 5/5 measured; grapple DLV 10/12 ATK + 1 deliver = 11
  (opponent-tracks source exhausted). The 2 untimed ATK DLVs are alternate
  cuts of already-timed moves. A VIC hips-min heuristic was built and
  **rejected** (validation fails everywhere; heights go negative) — no
  values from it are published. Correct extension = the repo's
  `compute_contact_timing.cjs` / `extract_opponent_tracks.cjs` over the
  two untimed segments (follow-up).
- G7: **FOUND.** The chain payload lives in CAMMoveData keyed by linker
  name: 37 of 113 named linkers are f0 move-names of CAM records
  (`Triple H 1/2/3`, `Rey Mysterio 1`, `John Cena 1`, `Vader 1`, …).
  `Triple H 1/2` are single-move links (f1 = f4 = 37101 / 37279);
  `Triple H 3` is the multi-step chain (f1 = vec of 52 tables, f4 = vec
  of 44). Linker f2/f0 hashes match nothing in CAM/CharMoveSet/CharProfile.
  The 76 archetype linkers (Technician ×10, Striker ×9, …) have no CAM
  record under that name — open end. Side correction: CAM f14 is a
  5-element u32 vector, not a string (`>>>>>` was a try_string false
  positive).

## Item 5 — G15 official slot map — FILES PULLED, SLOT-NAME TABLE NOT IN THEM
**`g15-slot-map.md`.** The 13 Create-A-Moveset screen-layout `.jsfb`
files were already extracted on the VM (bakedfile01/bf03
`UI/Projects/2K21_CREATE/create_moveset/`) — pulled read-only (6.3 MB)
plus the lane-(f) decoded dumps and the `CAM_Screens.jsfb` index. They
are **screen layouts**, not a slot table: no "slot" string in any of the
13 decoded dumps. The slot display labels live in a localization string
table that is not among the extracted UI files. The working slot map
remains the mechanics spec's 358-slot map from CAM/CharMoveSet data.
G15 stays open on that basis; it is not blocked on VM disk for the UI
files themselves.

## NOT touched (per the order)
Disk-gated items (bf90 extraction, Tier 4 CAKs, fg-03 remainder, full
Havok decode from unextracted CAKs) and Steam. VM disk is 100% full
(193G used, 0 avail) — that still gates those items and the next deploy.
