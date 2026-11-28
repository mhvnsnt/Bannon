2K26 bf03 remainder: .jsfb raw + decoded + .mcd/.clips handoffs (lane k5)

bakedfile03.cak re-extracted from fg-01.bin (FitGirl v1.06) on
bannon-oracle-vm; the 4,260-file remainder pulled + size-verified
(clips 228, mcds 107, jsfb 2,796, dds 788, rest 341). bf03 is now
7,781/7,800 on the VM (19 catalog entries are external refs, unpullable).

- assets/reference/wwe2k26/bf03-jsfb/ — the 2,796 remainder .jsfb files:
  raw/ (0.84 GB) + decoded/ FlatBuffers dumps via
  tools/jsfb_dump.py (1659 files, 2.25 GB).
  0 oversized decoded JSONs stay staged on the VM only
  (blob-API 25 MB cap; listed in the README).
- bf03-mcd-handoff.md — 227 staged .mcds (120 already + 107 pulled:
  Belts 87, Props 20). Belts have NO owner yet.
- bf03-clips-handoff.md — 290 staged .clips (62 already + 228 pulled),
  AnimIT conversion input for the clips program (lane c). This lane
  does NOT convert .clips or .mcds.

.clips (1.39 GB), .mcd, .dds (861 MB) and rest stay staged on the VM
for their owner lanes (bf01 precedent) — the handoff docs point at them.

Part of Mars's 100% unpack order (2026-11-22). Same files land in
WWE-2k-repo under the same paths (two-repo order).
