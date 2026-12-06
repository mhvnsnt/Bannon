# MINA (.anims) Decoder — WWE 2K22 — Status 2026-12-06

Decoder: `~/workspace/mina-decoder/mina.py` (pure Python, no deps).
Samples: `~/workspace/mina-decoder/samples/` (2 banks, 25.3 MB).
Emitted clips (Bannon JSON format): `~/workspace/mina-decoder/out/small/` (28),
`~/workspace/mina-decoder/out/reversals/` (1137).
AuroraForge reference source (read, not run): `~/workspace/mina-decoder/auroraforge/`.

## Result in one line

Container framing is **fully solved** and a working decoder exists; **0 fully
decoded animated clips** — every entry that has bone tracks has at least one
bit-packed track, and the bit-packed track format is not yet cracked.
1,251 constant (static) bone tracks ARE decoded and emitted inside partial
clips; 52,475 tracks remain bit-packed. The exact blocker and the strongest
leads are in §5.

## 1. Bank framing — SOLVED

```
bytes 0..4    "MINA"
     4..8     u32 entry count n
     8..8+4n  n x u32 entry sizes
     8+4n..   10n-byte index: [n x u64][n x u16], then pad to 16-byte boundary
     ...      n entries back-to-back, last ends exactly at EOF
```

The old "280 B unaccounted tail" is the 10n-byte index + alignment padding
(small bank: 280 = 10x28, pad 0; reversals: 11,380 = 10x1,137 + 10 pad).
Verified exactly on both banks (TBUF count == n, cumulative sizes match,
last entry ends at EOF). The index u64s do NOT match CAM f3 hashes or f1 move
ids (0 matches); the u16s are descending in the small bank and mostly
0xFFFF sentinel in reversals. Meaning unknown.

## 2. TBUF entry framing — SOLVED

```
[0..4)   "TBUF"            [4..8)   u32 version = 1
[8..12)  u32 declaredBufferBytes = entry_size - 24
[12..16) u32 relocationCount = 3
[16..20) "ANIM"            [20..24) u32 animVersion = 10  (ANIM v10 = 2K22/2K23)
[24..)   ANIM payload (declaredBufferBytes - 8 bytes)
[last 8) relocation table: u32 entryWidth = 1, then 3 x u8 relative offsets
```

Relocation table confirmed on all 28 + 1,137 entries: `01 00 00 00 08 10 18 00`
(entryWidth 1, relative offsets [8, 16, 24]). This matches AuroraForge's
`tbuf-v1-relocations.js` model of the game's own FUN_1405c15c0: fields are at
dataStart (= entry offset 16) + relative offset, each an i64 displacement.
The payload's first 24 bytes are three i64 pointer slots: (24, 0, 0) — only
the first is set, displacement 24, target = payload offset 24 (the body
start). The other two are null. The payload therefore starts at entry
offset 24 and the last 8 bytes of an entry are the relocation table, NOT
payload data (earlier reads that ran to EOF were 8 bytes long).

Body header at payload 24:

```
[24..28) u32 entry hash (varies per entry; matches NO CAM f3/f1 hash)
[28..30) u16 record count (25, 63, 73; also 3, 4, 6, 8, 9, 10, 14 in reversals)
[30..32) u16 v30 (21..2001; meaning unknown — NOT a clean frame count)
[32..36) u32 8
[36..40) u32 0
[40..)   track directory (20-byte records)
```

## 3. Track directory — SOLVED (with phase detection)

Records are 20 bytes: **(u32 tag, u32 bone_hash, u32 const, u32 data_offset,
u32 0)**. `const` is 0x00140001 for bone tracks, 0x00200101 for the last
record (which points at the tail region). Records 0..2 (or 0..3 in 73-record
entries) are a prologue with a different field arrangement; the decoder
auto-detects the first real track record (first run of 3 records with tag
byte2 == 0x01, nonzero bone hash, bone const, in-bounds increasing offsets).

Directory start varies: payload 40 in most entries, 52 in 518/1,137
reversals entries (73-record entries, prologue hash 0xd76a31f9), plus a few
at 32/36/48/72/148/180/192. The decoder scans candidate starts (32..200
step 4) and picks the best-scoring one. Validation: 27/28 small-bank entries
and 592/1,137 reversals entries parse at 100%; 518 reversals entries at
~90% (one record off / non-monotonic offset — the prologue-length edge);
27 reversals entries parse at 0–30% (directory grid not found — flagged,
their clips are unreliable).

Tag: u32 = (u8 N, u8 0, u8 0x01, u8 D). N and D vary per track
(e.g. N=31/D=144, N=11/D=16, N=101/D=16, N=5/D=32). N is NOT the keyframe
count (a 101-"key" track can be 12 bytes) and D is NOT a byte size; neither
determines the track span. Span is content-dependent (12..1,440 bytes).
Bone hashes are constant across entries (same 22 hashes in 25-record
entries, e.g. 0xa5ab7d29, 0xb6fb8edd, 0x84b1702c, ...). Bone-hash → joint-name
mapping is NOT established: FNV-1a / FNV-1 / djb2 / CRC32 of the 70 Mixamo
joint names from the Bannon preview JSONs match 0 of the 22 hashes. Clips
therefore key tracks by `bone_0x........` (remappable later).

Prologue hashes by record count: 25-rec → 0x4dc332a2, 63-rec → 0x6ad731f9,
73-rec → 0xd76a31f9. Other constants: 0x5e550b1a, 0x23d593c0.

## 4. Track data — PARTIALLY SOLVED

**Constant tracks — decoded.** Span exactly 12 bytes AND the 3 LE f32s form a
unit quat xyz (|xyz|² ≤ 1.0001) → single-keyframe rotation, w = +sqrt(1−|v|²).
Decoded: 63 tracks (small bank) + 1,188 (reversals) = **1,251**.
Examples: entry 11 (all tags 0x10010065, N=101) is 22 constant tracks —
mostly identity, plus rotations (0,0,0.7071), (−0.7071,0,0), (0,0,1), etc.
Caution: span-12 does NOT imply constant — 2,533 span-12 tracks in reversals
have |xyz|² > 1 (bit-packed data that happens to be 12 bytes); the decoder
rejects those via the unit check.

**Tail (last record, const 0x00200101).** Points to a tail region holding a
second directory (12-byte records) and 32-byte records of
(f32 0, quat xyzw, vec3 0,0,0), in left/right-mirrored pairs. 21 tail records
vs 22 tracks in entry 11 (one track, probably root, lacks a tail record).
Not yet assigned (root motion? second character? events?). Not emitted as
tracks.

**Bit-packed tracks — NOT decoded (the blocker).** 714 (small) + 51,761
(reversals) = **52,475 tracks**. NOT Oodle (oo2core_9_win64.dll via wine
returns 0 on all slices), NOT zlib/lzma/bz2. High entropy (~7.2 bits/byte),
LSB-first bitstream suspected (2K26 clips-codec model: values =
code × 2^scale + rest, LSB-first BitReader).

## 5. The bit-packed track lead (strongest unproven structure)

Every bit-packed track's data contains embedded 12-byte descriptors
`(u32 32, u16 N, u16 packed, f32 step)`:

- `32` is constant (u32 0x20) in every occurrence.
- `N` equals the track's tag N (31, 11, 16, 21, 5, 76, 26, 51, ...).
- `packed` is a u16 always in [0x8000, 0xC0FF] (e.g. 0x98a5, 0x8180,
  0x8c63, 0x9ce4, 0x90a3).
- `step` is an f32, almost always in [0.0005, 0.01] (e.g. 0.00096, 0.00071,
  0.0101, 0.0044) — plausibly the quantization step or rest value.
- Entry 11 (all constant tracks) has ZERO such descriptors; entries 1/5/0
  have ~1 per bit-packed track (24, 24, 20 occurrences).

Stride analysis (bitstream = bytes between consecutive descriptors, header
excluded, padded to 4-byte alignment): bits/key = stride is an exact integer
for K = N keys in the tested tracks (rec10: 26 bits/key, rec3: 20, rec5: 32,
rec20: 19). But decoding the bitstream as 3-component quats with widths
summing to the stride (e.g. (9,9,8), (10,8,8)) × step, rest 0, LSB-first,
does NOT yield unit quats (magnitudes 0.04–1.01, mean ~0.4–0.6, not smooth).
So either the widths are not split that way, the rest is nonzero, the
bitstream does not start right after the descriptor, or the values are not
plain quats (delta-coded / entropy-coded like 2K26 clips' timing groups).

**What would unblock it (in order):**
1. The game's TBUF reader (AuroraForge cites FUN_1405c15c0 for relocations;
   the track-data reader is the same family of functions). A disassembly or
   a traced decode of one track would settle widths/rest/bit order.
2. A known-plaintext pair: the same animation in MINA (2K22) and in 2K26
   .clips (already decoded by K26Decode/clips-codec) — align the two and
   read the MINA quantization off the known quats.
3. Differential analysis across the 1,137-entry reversals bank: same bone +
   same tag in many entries; the bitstream layout (header positions, stride)
   is consistent, so a statistical fit of widths/rest per (tag, packed) is
   feasible but was not completed here.

## 6. CAM / move-name mapping — OPEN

- Entry hashes match 0/28 and 0/1,137 CAM f3 hashes (cam22.tsv 6,897 f3;
  cam26.tsv 14,997 f3). Bank index u64s also match 0.
- No move names are attached to any decoded clip. Clips are named
  `<bank>_entry_<nnn>`. The mapping path is unknown (possibly via the
  MotionArea/anim-bank file name + entry index, or a different hash of the
  entry). `cam22.tsv` / `cam26.tsv` / `cam22-gone.json` are in
  `~/workspace/unlock-2k26/lane3b-2k22/`.
- Duration: `v30/60` is used as the clip duration (estimate only; v30's
  meaning is unproven — 2001 for entry 11 is implausibly long as frames).

## 7. Output counts

| bank | entries | const tracks decoded | packed tracks | fully-decoded clips |
|---|---|---|---|---|
| MotionArea_00000_00020 | 28 | 63 | 714 | 0 |
| reversals | 1,137 | 1,188 | 51,761 | 0 (8 entries have 0 tracks) |
| total | 1,165 | **1,251** | **52,475** | **0** |

All 1,165 entries emitted as Bannon-format JSON (`move`, `fps: 60`,
`duration`, `loop: false`, `performers[0].tracks` keyed by bone hash with
single-keyframe `[{t: 0.0, q: [x,y,z,w]}]` constant tracks; bit-packed
tracks listed under `_mina_undecoded` with offset/span/descriptors;
provenance under `_mina`). No entry is fully animated yet because every
entry with bone tracks has ≥1 bit-packed track.

## 8. How to run

```
python3 mina.py samples/<bank>.anims --emit-clips --out out/<name>
```

No repo merges/pushes were made. VM was read-only except building
`oodleprobe.exe` (mingw) + a 606 KB DLL copy in `/home/ubuntu/2k22-lane3b/`
and `/tmp/oodle-test/` slices; nothing deleted, no bulk writes.
