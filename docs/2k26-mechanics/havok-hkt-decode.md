# Havok .hkt Decode — WWE 2K26 Props & Arena (2026-11-29)

**Scope:** the 170 `.hkt` files + 3 `.jsfb` files already extracted under
`/data/2k/extracted/2k26-subsets/` on the Oracle VM (bakedfile01 + bakedfile03,
Props/Arena). Pulled read-only to `~/workspace/decode-gaps-1-5/hkt/`.
**Extractor:** `hkt_extract.py` (Python 3, self-contained, read-only TAG0 reader);
raw per-file output: `hkt-out/physics-constants.json` (170 files, 0 errors).

**Headline:** this is the first public decode of Havok physics data for WWE 2K26
(and, per the 2026-11-29 sweep, for 2K22–2K25 as well — nobody has published one).
The files are Havok binary tagfiles, SDK **2025.01.00**, all classes in the new
`hknp*` (Havok Physics) model. Real numeric physics constants are recovered:
gravity factor, speed caps, damping, friction/restitution, masses.

## Format confirmed

- Magic `TAG0`; header `[u32 BE total file size][TAG0]`; sections
  `[u32 BE raw_size][4-byte name][payload]`, payload size =
  `(raw & 0x3FFFFFFF) - 8`. Sections: `SDKV` (version string `20250100`),
  `DATA`, `TYPE` (children `TPTR/TST1/TNA1/FST1/TBDY/THSH/TPAD`),
  `INDX` (children `ITEM/PTCH`).
- 170 files, 3,326,184 bytes total. No `.hkx` files anywhere on the VM.
- Classes (all `hknp*`, not classic `hkp*`): `hknpPhysicsSceneData` (338),
  `hknpPhysicsSystemData`, `hknpMaterial` (676), `hknpShape`,
  `hknpConvexHull` (507), `hknpBoxShape` (108), `hknpCompoundShape` (162),
  `hknpSharedMotionProperties`, `hknpMassDistribution`,
  `hknpShapeMassProperties`, `hknpRefWorldCinfo`, `hknpDragProperties`,
  `hknpCollisionFlags/Control`.
- **No generic parser works out of the box.** `havok-formats` (Rust) reads TAG0
  only for SDK 2015.1/2016.2/2018.1 and refuses unknown versions by name.
  TagTools is Python 2 and accepts only 20150100/20160200/20160100. HKLib /
  HavokLib / TagTools C# need a .NET SDK. The official Havok SDK (~$50k) was
  not pursued. A custom Python 3 reader (`hkt_read.py`) was written from the
  TagTools reader core + havok-formats `tagfile.rs`/`types.rs` grammar.
- **Format drifts vs the 2018 SDK grammar (found and fixed):**
  section names `TSTR`→`TST1`, `FSTR`→`FST1`; subtype byte `0x83` for
  `hkStringPtr` (mask off bit 0x80 — low 7 bits = String); the packed-int
  scheme is havok-formats' `Cursor::packed`, NOT TagTools' (first byte
  0xE8–0xEF = 5-byte form; TagTools reads 4 and under-reads by one byte).
  This fixed `hkHandle`'s `vINVALID_VALUE` = **2147483647 (INT32_MAX)**.
  Alignment word: low 12 bits = alignment, bits 12–15 = requested alignment
  (`hkVector4f` stored `0x4010` → align 16, requested 4).

## Numeric physics constants recovered

### Gravity — per-body gravity factor (the headline number)
- **World gravity is NOT stored in these prop files.** There are zero
  `hknpRefWorldCinfo` objects and zero standalone `hknpBodyCinfo` objects in
  all 170 files; world gravity is set by the game at runtime. The `gravity`
  token in the files is the field **`gravityFactor`** — a per-body gravity
  scale in `hknpMotionProperties`.
- `hknpMotionProperties` (16 bytes) is stored **inline** inside every
  `hknpPhysicsSystemData::ExtendedBodyCinfo` (224 bytes) at offset +152.
  Member table (recovered): maxLinearSpeed @0 `hkHalf16`, maxAngularSpeed @2
  `hkHalf16`, linearDamping @4 `hkHalf16`, angularDamping @6 `hkHalf16`,
  **gravityFactor @8 `hkHalf16`**, stabilizationSqrt @10 `hkUint8`,
  sharedMotionPropertiesId @11 `u8`, motionFlags @12 `hknpCollisionFlags`.
- **All 676 bodies, identical values:**
  - **gravityFactor = 1.875** (every body — props fall at 1.875× world gravity)
  - maxLinearSpeed = **3.640625** m/s
  - maxAngularSpeed = **3.390625** rad/s
  - linearDamping = **0.0**, angularDamping = 0.0 (675/676; one body 1.875)
  - stabilizationSqrt = 1, motionFlags = 0
  - sharedMotionPropertiesId: 255 (365), 0 (114), 1 (37), 2 (35), 3 (24), …
    (22 distinct values — an index into the shared-motion-properties array)
- There are **zero standalone `hknpMotionProperties` objects** in any file;
  the inline block in the body cinfo is the only place the factor lives.

### Materials — `hknpMaterial` (676 objects, DATA-verified offsets)
Layout confirmed against the DATA bytes (textbook Havok defaults land at
exactly the predicted offsets: weldingTolerance 0.05, maxContactImpulse
FLT_MAX, fractionOfClippedImpulseToApply 1.0).
- dynamicFriction / staticFriction: **1.75** (643/676), 1.6494140625 (24),
  2.5625 (8), 2.0 (1)
- restitution: **1.69921875** (398), 1.57421875 (141), 0.0 (103),
  1.82421875 (20), 1.44921875 (12) — values > 1.0 mean bouncy props
- weldingTolerance **0.05** (all 676), maxContactImpulse **FLT_MAX**
  (3.40282e38, all), fractionOfClippedImpulseToApply **1.0** (all)
- massChangerHeavyObjectFactor **1.875** (all), softContactForceFactor 0.0,
  softContactDampFactor 0.0, softContactSeparationVelocity 0 (all)
- disablingCollisionsBetweenCvxCvxDynamicObjectsDistance **2.3125** (all)
- frictionCombinePolicy 1, restitutionCombinePolicy 2, isExclusive 0,
  flags 0, triggerType 0, triggerManifoldTolerance 0, massChangerCategory 0,
  userData 0 (all)

### Mass — body mass + shape mass properties
- **Body mass** is the f32 at offset +128 in `ExtendedBodyCinfo`
  (0.0 = static). Distribution over 676 bodies: 0.0 (335 static), 10.0 (178),
  5.0 (66), **4.08** (18 — incl. Damian's chair), 20.0 (15), 2.0 (12),
  4.0 (11), 12.0 (10), 8.0 (8), 7.0 (3), … 22 distinct values.
- **Shape mass properties**: `hknpShapeMassProperties` (64 bytes, 1,277
  objects) carries one member, `compressedMassProperties` (hkRefPtr). The
  **mass is the f32 at +56** inside the 64-byte struct — verified: all 341
  dynamic bodies' masses equal one of their file's mass-properties +56
  values (341/341). Examples: chair 4.08 kg, table 5.0 kg, ring 50.0 kg.
- `hkCompressedMassProperties` itself (center of mass + inertia tensor) is
  bit-packed/quantized and **not yet fully decoded**: the first 32 bytes of
  each 64-byte struct are constant across all 1,277 objects (zeros + a
  `00 f1` marker at bytes 24–25); the dense data is bytes 32–63. Raw hex is
  preserved in `physics-constants.json` under `mass_properties_raw` for a
  follow-up pass.

### Shared motion properties — `hknpSharedMotionProperties` (311 objects)
- timeFactor **1.0** (all 311). isExclusive 0 (all).
- deactivation settings (nested, f32): 0.0025, 0.0025, 1.0, … (0.0025 = 0.05²,
  a squared velocity threshold).
- full-cast settings (nested, f32): −0.5, −0.125, −0.25, −0.0875, 0.01,
  0.025, 2.5e-05, 0.05, 0.05, …

### What is NOT in these files
- No world gravity vector (see above — set by the game at runtime).
- No damage, momentum, or stamina values — the mechanics-spec §6 headline
  stands for the prop files. Havok here is collision shapes + materials +
  masses + motion caps, not damage tables.
- No ragdoll joint data in this set (RagdollGroup.jsfb is a separate,
  partially decoded file — 6 records, 5 clean round-number float quintets,
  e.g. 5.0/4.5/0.5/10.0/50.0).

## TBOD anomaly (documented, not yet cracked)
- Sequential TBOD parsing breaks after entry 53 in Chair.hkt (type 64
  `hknpMaterial`). The first/last member records of several entries contain
  packed int `80 a0` = 160 (0xA0) where a DeclFlags value is expected; 0xA0 is
  not a valid 2018 DeclFlag. It appears 9 times in Chair.hkt's TBDY,
  identically in Chair_b.hkt and Chair_o.hkt (the hknpMaterial entry is
  byte-identical across all three Chair files, at TBDY+795 in each). Other
  occurrences are members named `m_data`, `value`, `constraintCinfos`, `x`,
  `compressedMassProperties`, `values`, `userData`.
- A resync parser (advance 1 byte on failure, validate name/type/offset)
  recovers 139 unique type bodies, but NOT 62 (hknpRefWorldCinfo), 64
  (hknpMaterial), 100 (hknpBodyCinfo), 169 (hkCompressedMassProperties).
  The material constants above were pinned from DATA instead, so the
  anomaly does not block the constants — but a clean full TBOD parse needs
  the 2025.1 record rule for the 0xA0 flag (likely a new DeclFlag bit in
  SDK 2025.1, e.g. bit 0x80 marking a field present only in newer files).
- Chair_bb.hkt (2,304 B) parses FULLY with zero warnings (56 types, 8 items,
  root `hkRootLevelContainer`, variant "Scene Data" — `hkxScene`, modeller
  "Maya 2022", asset `C:\Temp_Havok\hktOUT.hkt.ma`, sceneLength 0.5,
  numFrames 30, appliedTransform 0.01 scale). It is the small breakable
  variant with no physics variant.

## Files
- `hkt_read.py` — TAG0 → JSON reader (read-only).
- `hkt_extract.py` — per-file physics-constant extractor (this report's source).
- `hkt/` — the 170 `.hkt` files pulled from the VM (read-only copy).
- `hkt-out/physics-constants.json` — per-file extracted constants (170 files).
- `hkt-out/Chair_bb.json` — full parse of the smallest file.

## Remaining for Havok
- Decode `hkCompressedMassProperties` (center of mass + inertia tensor) from
  the raw 64-byte structs in `physics-constants.json`.
- Crack the TBOD 0xA0 record rule for a clean full type-table parse (needs a
  2025.1 Havok source or the HKLib `DeclFlagBits` for the newer SDK).
- The full Havok decode from unextracted CAKs (Tier 4, bf90, fg-03 remainder)
  is disk-gated and waits on Mars's disk decision — NOT touched here.
