# assets/moves/ik/koc2 — King of Colosseum II IK data (K3): ALL GAP

There are **no per-move files** in this directory: **no KoC2 motion data is
analyzable**. The MVS motion bitstream is undeciphered and the 271 moveset
slots have no move table. See `manifest.json` for the full gap record.

## The blocker: the MVS bitstream

- 16,660 MVS files, 8,205 distinct contents (shared motions stored per
  wrestler/move slot; max 36 copies of one motion).
- Byte 1 is very likely a frame count (corr with file size 0.83;
  size ≈ 596 + 16.1 × byte 1). At ~16 B/frame the format is keyframed/sparse
  or delta-compressed, not dense per-frame joints.
- Families by bytes 2–3: A `(0,2)` 15,672; B `(1,0)` 964 (larger files);
  rare `(2,0)`/`(3,0)` 24. All files end in 0x00 (bitstream padding).
- **Nothing else is known.** No joint layout, no keyframe scheme, no
  quantization. No MVS file has been decoded to joints.

## What cracking it needs

1. **Disassemble the ELF MotionBase loader** (xref 0x1189B8, located by W2)
   — the game's own decoder defines the format. PS2 MIPS64
   (`capstone CS_MODE_MIPS64`); compiler uses hi+1 when the low half ≥
   0x8000, so scan xrefs with `(T+0x8000)>>16`.
2. **Or a known-plaintext attack** — a motion whose joint content is known
   independently. No candidate plaintext identified yet.
3. **Then the moveset join:** crack the file 01999 interior (2285-byte
   wrestler records) to map moveset slots → MVS files → move names, or
   decoded motions stay unidentified.

## Naming

Mars's rule (2026-11-19): pulled moves keep their original names; same name
in multiple games gets the game in parentheses. No KoC2 move names exist
yet (271 slots, no move table), so nothing is named here. When the 01999
interior is cracked and slots get names, per-move files must carry
`base_name` + `display_name`, with "(KoC2)" where the base name also exists
in another source's set.

## Sources

W2 lane report `lanes/w2-jp-re/W2_RE.md` (§5, §7); western-heart branch
`muse/koc2` (PR #1770): `tools/koc2_mvs_survey.py`, `MVS-FORMAT.md`.
KoC2 binaries live on the Oracle VM at `/data/koc2/` (49,208 files).
