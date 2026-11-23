# 2K26 CROWD SYSTEM — decoded from the real files

Source: `Audience/` extracted from bakedfile01.cak (sparse, 12.6% present).
56 files in hand: all AudienceDefs + all 44 AudienceTextureParameters + LegacyActLookup
+ Prowlers defs + C_00 body. Decoder: AuroraForge `inspect-jsfb-graph.js` +
hand FlatBuffers reads. Workdir: `~/workspace/bannon-real-crowd-arena/`.

## How the 2K crowd works (proven from files)

The crowd is NOT discrete character models. It is a **parametric system**:
14 base bodies × per-show texture/colour params × props × behaviour trees.
`Audience/AudienceDefs/Crowd00.jsfb` (6,592 B, identifier "Crow") is the
default crowd definition. Root table: 4 vectors.

### 1. Bodies — root field 0: 20 slots, 14 used, 6 empty

Each body entry (9 fields):

| field | meaning | values |
|-------|---------|--------|
| f0 u8 | class | absent/0 = man, 1 = woman, 2 = child |
| f1 f32 | spawn weight | men 7.0, women 9.0, children 3.3 |
| f2/f3/f4 | 8/12-byte hashes (unidentified — texture/material refs?) | — |
| f5 f32 | min height, cm | men 165, women 155, children 110 |
| f6 f32 | max height, cm | men 185, women 180, children 130 |
| f7 string | body name | M_00–M_06, F_00–F_03, C_00–C_02 |
| f8 vec[5] u32 | (52, 40, 28, 16, 4) — LOD switch distances in metres (hypothesis: 5 thresholds for the 6 LOD levels in each .mcd) | same for all 14 |

Crowd mix by weight: 7×7 + 4×9 + 3×3.3 = 94.9 → ~52% men, ~38% women,
~10% children. Each instance gets a random height in [f5, f6] — **the .mcd
bodies are stored ~2.016 m tall and scaled down in-game** (C_00 verified:
2.008 m in file, 110–130 cm in crowd → scale ~0.55–0.64).

Bodies in hand: **C_00 only** (the only body in a downloaded CAK region).
The other 13 bodies' data sits in sparse-CAK holes (decompressor returns
0 bytes). They come back when the torrent completes more pieces, or from
the FitGirl unpack, or a community source.

### 2. Props — root field 1: 8 slots, 5 used, 3 empty

| prop model | texture pattern | notes |
|------------|-----------------|-------|
| board | No01_color | crowd sign (×2 slots, different params) |
| FoamHand | FoamHand_%02i_color | numbered colour variants |
| Camera | Camera_color | f4 = vector[4] (flash variants?) |
| Mobile | Mobile_color | phone |

Prop .mcd files exist in bakedfile01 (8: board, Camera, CameraFlash ×2,
FoamHand ×3, Mobile) but ALL failed extraction (sparse holes).

### 3. Unknown — root field 2: 3 tables

Only hash-like 8-byte fields; f1 identical across all 3. Unidentified
(possibly section/group refs). Not needed for the crowd brick v1.

### 4. Texture/variant entries — root field 3: 57 tables

Per-entry: f0 = small index (1–7+), f1 = 5150 (constant), f2 = 162
(constant), f4 = 1 or 2, f5/f6 = consecutive texture-index pairs
(160/161, 180/181, 200/201…), f7/f8 = second pair on some,
f9 = 1, f10 = 5 or 6, f11/f12 = ranges (110/130 = child heights;
50/60 = ?), f13 = weight (100/10/15…). Likely the default texture-
variant assignment table. The per-show `AudienceTextureParameters`
files (44, all in hand) are the real per-show tables — decode next.

### Per-show defs

`modern_raw1.jsfb` / `modern_smackdown1.jsfb` etc. (431 tables each) are
the per-show crowd defs (RAW/SmackDown/PPV/NXT/eras). Structure TBD —
same 4-vector shape at larger scale, or texture params inlined.

### Texture params (AudienceTextureParameters/*.jsfb, identifier "_Tex")

Root = 1 vector of 46 entries. Each entry: f0 = u32 hash, f1 = 8/12 B
(colour or hash), f2 = vec[12] of tables; each vec member: f0 = u32 hash
(2446130963 shared across members of one entry), f1/f2 = table refs.
**Hashes unresolved:** NOT FNV-1a-32 of body/texture names, and the CAK
64-bit map keys are NOT FNV-1a-64 of the plain path (CrowdAI path hashes
to 0xfc1c833b2f185aab, map says cea08fbf0e35026b — different hash or
seeded/lowercased input). Parked: the .mtls files carry the texture
names the GLB converter needs; the texture params matter for per-show
shirt-design variants (v2 concern), not for the v1 crowd brick.

### Behaviour + animation (paths known, files not in hand)

- `AI/BehaviorTree/CrowdAI/CrowdAI.jsfb`
- `AI/BehaviorTree/PedestrianAI/PedestrianAI.jsfb`
- `AI/BehaviorTree/RingsideSpectatorAI/RingsideSpectatorAI.jsfb`
- `Animation/animbanks/ingame/crowd/crowd.clips`
- `Audience/Animation/LegacyActLookup.jsfb` (IN HAND, 1,181 tables)
- `Audience/Prowlers*.jsfb` (IN HAND except Prowlers_NXT, which fails
  FlatBuffers validation — different format or truncated)
  — RESOLVED 2026-11-21 ~01:00: ALL FOUR Prowlers files are high-entropy
  binary, NOT FlatBuffers (no root offset/identifier; 56–100 B). They show
  regular byte patterns (e.g. Fleet: first byte of each 4-byte word
  increments by 4: 1b 1f 23 27 2b…) — structured data under encryption/
  obfuscation, or a different binary format. Prowlers (wandering ringside
  figures) are a minor crowd component; needs the AuroraForge decrypt path
  or further analysis. Parked.

### Conversion (proven end-to-end on C_00)

- `tools/mcd.py` + `tools/mcd2glb.py` (patched copy): section-aware
  `_parse_lods` — crowd .mcd LODs chunks are SECTIONED (u32 lod_count,
  per-LOD u32 model_count + blocks), unlike character files. Old parser
  only read model 0's indices → head was triangle soup. Fixed GLB:
  `converted/C_00_fixed.glb` (181,688 B), render `renders/C_00_fixed_front.png`
  — CLEAN head, full body. **This fix must go into the canonical converter**
  (Mars's permanent-fix rule) — report to parent.
- 101-bone skeleton incl. full facial rig + fingers. Bone 0 is a phantom
  'vector' bone (parser starts one entry early — harmless).
- LOD0-only GLB: `converted/C_00_LOD0.glb` (172,192 B) — the game uses
  lower LODs by distance (thresholds above); Bannon's crowd should do the
  same (LOD0 near, LOD5 far) for perf.
- Textures NOT in hand: C_00.mtls refs c_00_b0_color/nrm + c_00_h0_color/nrm
  (in the unextracted 652 .dds set, 3.4 GB). Textured render needs them.

## What's still blocked

1. 13 bodies + 8 props + 652 textures: sparse-CAK holes. Sources in order:
   (a) qBittorrent completion (still running, 2 seeders — re-run Stage 1
   extraction periodically; re-check extractability first),
   **RE-CHECKED 2026-11-21 ~01:05: NO PROGRESS — bakedfile01 still 12.6%,
   03 still 10.6%, 52 still 13.3%, 90 still 11.1% (same byte counts).
   bakedfile00 is a 249-byte stub. The torrent route is stalled; do not
   re-run extraction until the percentages move.** CAKs live at
   `/data/2k/downloads/2k26/WWE 2K26/` (not /data/2k/ directly).
   (b) FitGirl unpack (~115 GB disk — after disk relief + Mars's word),
   (c) community hunt (parent browser hunts — note: .audiencelab files
   are crowd DEFS, not bodies; bodies are game files, community odds low),
   (d) 2K25/2K24/2K22/2K20 Audience data (unchecked).
2. Stage 2 textures (3.4 GB) must NOT come to local disk while workspace
   logical headroom is ~2 GB (141G/143G logical). Route: extract on VM to
   /dev/shm in batches → push to repo from VM → delete. Never local.
3. Prowlers_NXT.jsfb parse failure — investigate (different format?).
4. modern_raw1/smactdown1 (431 tables) semantic decode — pending.
5. Crowd replacement brick — needs ≥1 textured body; build after textures.
