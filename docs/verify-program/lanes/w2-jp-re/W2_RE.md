# Lane W2 — VPW2 + KoC2 reverse engineering

**Lane:** W2 (phase 2, Bannon verify-and-complete) · **Date:** 2026-11-19
**Workdir:** `~/workspace/bannon-verify-and-complete/lanes/w2-jp-re/`
**Repo:** western-heart · **Branches:** `muse/jp-sourcing` (VPW2),
`muse/koc2` (KoC2) · **PRs:** #1769 (VPW2), #1770 (KoC2) — both
pre-existing Lane E PRs; W2 commits are stacked on them and
summarized in PR comments (2026-11-19). **No merges** — Mars reviews first.

## What got cracked / decoded

### 1. VPW2 bit-packed moveset parser — CRACKED, verified, pushed

VPWStudio's own manual says "Moveset and Parameters formats are largely
unknown" — this was genuine RE from the ROM (MIPS disassembly of the
game's own encoder 0x80005578 / decoder 0x8000632C).

- Bitstream, MSB-first. Per movegroup record (10 B: u16 move_id + 4× u16
  menu items): read (maxbits+5) bits; value = flags(3) | slot(2) |
  mod_index(maxbits). Slot picks the menu item; mod_index indexes
  `MasterMoveMods[item]` → u16 mod value (multiple of 10, 0..16150).
- Style from file length: 176 B = wrestling, 180 B = combo, 125/126 B =
  shoot. Bit totals check exactly (wrestling 1406 bits → 176 B, etc.).
- Full resolution chain verified: mod_value → file 0x278 → AnimID
  (0..4812); mod_value → file 0x279 → damage index → file 0x277
  (2302 × 32-byte damage records).
- **Verification:** all 98/98 wrestler movesets + 3/3 edit-mode movesets
  decode with 0 invalid indices and 0 trailing garbage; 14,118 moves;
  98.2% of anim lookups named. Misawa spot-check: Tiger Driver (Front
  Strong Grapple, dmg 25), Tiger Suplex (Back Strong, 35), Tiger Suplex
  '85 (Back Special, 40), Apron Powerbomb (45). Hidden-25 finisher
  anims resolve to distinct per-wrestler anims (Chono 1606, Kobashi
  1642/1658, Hashimoto 1756, Misawa 2140); generic counter-specials
  correctly share anims across wrestlers.
- **Pushed** (`91e7c08f`): `teardown/virtual-pro-wrestling-2/tools/vpw2_moveset.py`,
  `tools/decode_all_movesets.py`, `moveset/MOVESET-FORMAT.md`,
  `moveset/decoded_movesets.json` (7.8 MB).

### 1b. VPW2 30-byte params format — CRACKED, verified, pushed

- 44 bit-fields over 229 of 240 bits (last 11 bits zero padding, verified
  on all 98 files). Encoder verified as the exact inverse of the decoder
  (jump table at ROM 0x4B400; 50-param switch translated case-by-case).
- Real quirk: the unpack helper DROPS bits (9th bit of fields 27/30, top
  4 of field 37, top 16 of field 41) — 148 truncations across 98 files;
  raw values preserved in the output.
- **Verification:** style from param 34 (one-hot: 1=wrestling, 2=combo,
  4=shoot) matches moveset-length style **98/98** — independent
  confirmation of the moveset crack. temp[9..18] are ten 1–5 stats
  (exact names/order still open).
- **Pushed** (`ebe88ccd`): `tools/vpw2_params.py`,
  `tools/vpw2_params_decode.py`, `tools/decode_all_params.py`,
  `moveset/decoded_params.json`, updated `MOVESET-FORMAT.md`.

### 2. VPW2 body-part selection table — CRACKED, verified, pushed

- Body-set table at ROM 0x435AC (six 72-byte entries, each a 19-model
  body set) + pointer table at ROM 0x438D0 (27 entries, indexed by
  BodyType 0–8). BodyType → body set mapped; geometry verification:
  torso bulk increases monotonically thin→super-heavy; giant set is
  tall-narrow.
- Head-triple formula (5×12×2 grid at file 0x15D5): reproduces all 23
  Hidden-25 head triples, 0 mismatches.
- 19-model slot layout from bounding boxes: slots 0–4 torso, 5–11 left
  limbs, 12–18 right limbs; slot 3 = hand (confident), slot 4 = fingers.
- **Verification:** all 2,860 resolved body+head files for the 130
  roster entries exist on disk.
- **Pushed** (`f145de37`): `tools/vpw2_bodyparts.py`,
  `tools/decode_all_bodies.py`, `roster/decoded_bodies.json`,
  `models/BODY-PARTS-FORMAT.md`.

### 3. 734 unlabeled VPW2 move anims — DONE, pushed

- **208 named** (84 high-confidence, 124 medium), **526 categorized
  (71.7%)**, 0 unresolved. Labeler rules (in precedence): 0x0061 P1s
  (84, certain), within-family Finish Submit pairs (50), multi-anim
  completion (24), trailing Block (10), trailing Push Reversal (124,
  medium — name rests on a single labeled exemplar), within-family gaps
  (21), category brackets (296), ambiguous brackets (125).
- Key structural findings: menu item → category is pure 1:1; Block is a
  single anim 1 after the base pair; multi-anim moves are strictly
  consecutive P1/P2 pairs in canonical order; a 0x0061 P1 can never be a
  P2/Block/Finish component (vetoed 8 early mislabels).
- Still-unnamed blocks documented (menu item 68's 47 anims, items
  113/123/124's 47 anims, items 22/23/82/83's 18 anims, single-move items
  incl. 4812 = almost certainly an In Corner Taunt). Naming the rest
  needs the game's Japanese move-name text or the fan-translation list.
- **Pushed** (`9a7e4ad6`): `tools/label_move_anims.py`,
  `moveset/move_anim_labels.json`, `moveset/MOVE-ANIM-LABELS.md`.

### 4. Sng→MIDI — DONE, pushed

- Faithful Python port of N64MidiTool's Binary Sng path
  (`SngToMidi` + `ParseSngTrack` + `WriteSngList`, jombo23/N64-Tools,
  Unlicense). The tool is a Windows GUI app, so the logic was ported,
  not run.
- **Verification:** 19/19 sequences converted, 47,244 notes, zero
  warnings; every MIDI validates as SMF format 1, division 48, with
  note-on == note-off in every track (45,600 pairs). Tempos 80–150 BPM.
  seq_0350 exceeds 16 channels → an `AdditionalPart1` file, as the
  original tool does.
- **Pushed** (`9b58da0b`): `tools/vpw2_sng2midi.py`,
  `sound/SNG-MIDI.md`, `sound/midi/*.mid` (20 files).

### 5. KoC2 file 02010 record layout — CRACKED, verified, pushed

- **Premise correction:** 02010 is the string/metadata table, NOT the
  moveset store. Real wrestler data is file 01999 (`WrestlerData`).
- 02010: header (25 categories, 4021 logical strings, 68237 string
  bytes); 4021 × 32-byte records; logical-vs-physical string numbering
  cracked (2 empty physical strings skipped: indices 581, 1354).
  Record: u32 string offset, u8 category, u16 index-in-category.
  Category 0: byte @0x07 = federation (8 clean runs matching the FAQ),
  u16 @0x04 = person id (permutation of 0..427; one duplicate: two
  室田 鉄彦 records share id 364).
- File 01999 surveyed: 255 × 64 B move-group table + 441 × 2285 B
  wrestler-costume records (190 distinct wrestlers, 1–4 costumes each).
  Names + finishers located (Fujinami → Dragon Sleeper, Chono → S.T.F.,
  Nagata → Nagata Lock III, Liger → bone-method throw kick).
- ELF work: `.rodata` chunk-name strings + xrefs found (WrestlerData
  0x1164F8, MoveBase 0x118994, MotionBase 0x1189B8; the compiler uses
  hi+1 when the low half ≥ 0x8000 — the first xref scan missed this).
- **Pushed** (`e8395070`): `tools/koc2_file02010.py`,
  `tools/koc2_file01999.py`, `FILE-02010-FORMAT.md`,
  `data/koc2-file02010-records.json` (2.19 MB),
  `data/koc2-file01999-survey.json`.

### 9. Romanize the 363 KoC2 names — DONE, pushed

- 363 names: 177 FAQ-backed (Jerrold Ng GameFAQs FAQ head list),
  186 machine (pykakasi Hepburn + ~150-entry loanword map + 46
  overrides + fuzzy matching with a 20-entry reject list).
  **18/18 famous-name spot-checks pass** (Misawa, Kobashi, Mutoh,
  Marufuji, Chono, Hashimoto, Tenzan, Choshu, Sasaki, Akiyama, Hase,
  Koshinaka, Takayama, Suzuki, Kondo, Rikioh, Gedo, Mask Do Panther III).
- The local "FAQ" file was a Cloudflare block page, not the FAQ — the
  real FAQ was fetched from GameFAQs (8,848 lines). Remaining
  uncertainties are flagged machine, not guessed.
- **Pushed** (`abac329a`): `tools/romanize_koc2.py`,
  `data/koc2-roster-romanized.json`.

### 10. KoC2 binaries to a home — DONE

- rsync completed (exit 0, 2,759,614,449 bytes, 49,208 files) and
  verified on the Oracle VM: `/data/koc2/` (host `bannon-oracle-vm`,
  132.145.194.139) holds all 4 dirs + 5 manifests. The lane workdir is
  no longer the only copy. Location recorded in the KoC2 TEARDOWN
  (§1, commit `097b33a8`). The whole-game ISO was NOT copied.

## Partial progress (surveyed, not cracked)

### 6. KoC2 `.mdl` geometry — SURVEYED, not decoded

- 729 of the first 3,000 non-TIM2 `.001` files parse as clean section
  chains (18 sections typical; every file has exactly one type-2 and
  one type-4 section, ~4 type-0, ~12 type-1). Field `b` ≈ 2.4× section
  size (hypothesis: unpacked VU-memory size — unverified). The +16
  vectors are `(0, y, z, 1)` triples, middle one always `(0,0,0,1)` —
  NOT identity quaternions in general (corrects the TEARDOWN's
  section-0-only reading). Trailer = repeated u16 `0x1066`/`0x1067`
  (16–96 B). Payload is u16 component data with `0x1000`
  fixed-point-1.0 markers and repeated 6-word chunks (shared vertices).
- **Still open:** vertex/face/bone extraction — needs a VIF unpack
  interpreter. Community open problem since May 2026; the ResHax
  `File1_mdl.zip` sample is login-gated (follow-up for a browser agent).
- **Pushed** (`097b33a8`): `tools/koc2_mdl_sections.py`, TEARDOWN §5
  update.

### 7. KoC2 MVS motion layout — SURVEYED, not decoded

- 16,660 files, only **8,205 distinct contents** (max 36 copies of one
  motion — shared motions stored per wrestler/move slot; duplicates
  scattered across the index). Families by bytes 2–3: A `(0,2)` 15,672;
  B `(1,0)` 964 (larger files); rare `(2,0)`/`(3,0)` 24. **Byte 1 is
  very likely a frame count**: corr(byte 1, size) = 0.83,
  size ≈ 596 + 16.1 × byte 1. At ~16 B/frame the format is
  keyframed/sparse or delta-compressed, not dense per-frame joints.
  All files end in 0x00 (bitstream padding).
- **Still open:** the bitstream itself — needs the ELF `MotionBase`
  loader (xref 0x1189B8) or a known-plaintext attack.
- **Pushed** (`097b33a8`): `tools/koc2_mvs_survey.py`, `MVS-FORMAT.md`.

### 8. TIM2 colour mapping — SURVEYED, not settled

- 60-file survey: palettes are **NOT** systematically dark (mean
  brightness 123/255) — file 15974's dark palette is per-texture.
  CLUT is smooth in file order (mean adjacent diff 10.5); 4-way
  deinterleave of the CLUT is worse (27.6). `clut_type` 0x43 (CSM2
  flag) exists on ~5% of TIM2s, all 4-bit indexed with 32-colour
  CLUTs; the CSM2 unswizzle is unverified (best 5-bit permutation
  only improves smoothness 29.2 → 26.3 on the one non-trivial sample).
- Image layout: quadrant reassembly of the 4-way interleaved data
  improves colour smoothness on 5/5 test files but looks WRONG on
  one 64×64 file (file10853, where linear order looks coherent);
  the full PS2 GS page/block/column swizzle scores between linear
  and quadrant. **Not settled.**
- Brienj's 2013 KOC2 TIM2 tool was not findable by web search
  (results were drowned by Pokémon Colosseum); the ELF TIM2 loader
  strings are located (file offsets 0x2ae280/0x2ae3b0) for a
  follow-up disassembly.
- **Pushed** (`097b33a8`): updated `tools/tim2_decode.py`
  (`--deinterleave` quadrant option, CSM2 warning, linear default),
  TEARDOWN §5/§9 updates.

## Still open (and why)

| Item | Why it stays open |
|------|-------------------|
| No Mercy cross-check (Task 1 remainder) | Needs a No Mercy moveset decoder, which does not exist. NM movesets (fids 0x2a6–0x2be, all 184 B, raw in `wrestler-movesets-params.json`) use a different bit-packed format; VPWStudio has NM menu items but no BitPacking/MoveMods tables. Same-size RE job as the VPW2 crack. Partial substitute done: Hidden-25 finisher anims resolve distinctly and sensibly in VPW2 (see §1). |
| File 01999 interior (Task 5 remainder) | Biggest remaining KoC2 job: stats, moveset slots, COM Logic, costume data inside the 2285-byte records. Cross-checks available (FAQ movelists, ELF MoveBase/MotionBase loaders). |
| `.mdl` vertex/face extraction (Task 6) | Needs a VIF unpack interpreter; community open problem. |
| MVS bitstream decode (Task 7) | Needs the ELF MotionBase loader or known plaintext. |
| TIM2 layout + CSM2 (Task 8) | Needs the ELF TIM2 loader or a reference implementation. |
| VPW2 attire-variant geometry (Task 2 remainder) | RingAttire/UpperAttire selection tables not yet located; glove-variant + mask-model mapping open. |
| Naming the remaining 526 move anims (Task 3 remainder) | Needs the game's Japanese move-name text (ROM text tables not located) or the fan-translation move list. |
| Params stat names, p31–33, raw27/30, flags semantics (Task 1 remainder) | Need edit-mode UI or match code. |

## Pushes (all on western-heart, no merges)

**`muse/jp-sourcing`** (PR #1769):
`91e7c08f` movesets · `ebe88ccd` params · `f145de37` body parts ·
`9a7e4ad6` anim labels · `9b58da0b` Sng→MIDI.

**`muse/koc2`** (PR #1770):
`abac329a` romanization · `e8395070` file 02010 + 01999 survey ·
`097b33a8` TIM2/MVS/MDL surveys + TEARDOWN + `/data/koc2` note.

## Notes for the next lane

- VPW2 ROM work: main segment RAM = ROM + 0x7FFFF400; capstone needs
  MIPS32 for VPW2, MIPS64 (`CS_MODE_MIPS64`) for the PS2 ELF.
- KoC2 ELF chunk-name xrefs: the compiler uses hi+1 when the low half
  is ≥ 0x8000 — scan with `(T+0x8000)>>16`.
- Git: sandbox proxy cannot sustain big transfers — use blob:none
  partial clones + `push_wh.py` (in this lane's `work/`). The script
  needs a LOCAL branch ref for the target branch.
- SSH to the Oracle VM ONLY via the HTTP CONNECT tunnel, with the
  absolute key path `/home/hatch/.ssh/id_ed25519` in background
  commands (background exec runs with HOME=/root).
- N64MidiTool sources fetched 2026-11-19 live in `/tmp/midilib/` and
  `/tmp/N64SoundbankToolDlg.cpp` — ephemeral; re-fetch from
  jombo23/N64-Tools (Unlicense) if lost.
