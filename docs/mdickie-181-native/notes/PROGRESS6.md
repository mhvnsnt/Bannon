# PROGRESS 6 — FANOPONNLJC + ELBANEDONKL resolved (not counter paths)

## FANOPONNLJC — partner-matching method, NOT a second counter path
`void (Wrestler)` — map VA 0x01813884, true entry FILE 0x180F884.
Raw disassembly: `notes/fanop_adis.txt` (file 0x180F884, 0x800 bytes).
- Takes (this=X19, partner=X20). Guards: [this+0x4C]==[partner+0x4C] and
  [this+0x54]==[partner+0x54] (same position), [this+0x300]==[partner+0x300]
  (same platform), `CFPAGOPGHCB([this+0x10])==0` (state check, VA 0x0175D598).
- Scans the roster (W21 = 1,2,3...) for the best matching wrestler: initial best
  distance 11.0f (`fmov s8,#11.0` @0x180F9A8), threshold 90.0f
  (`mov w27,#0x42b40000` @0x180F9B0). Same 11.0/90.0 constants as DCHAGNHCIJN.
- Calls `FHNBHPNFAPH` (pairing, VA 0x0176982C) @ file 0x180FF00 and `Debug.Log`
  (VA 0x02DDC84C) twice (@0x180FE3C, 0x180FEE8).
- Conclusion: a second instance of the partner-matching pattern (find best partner
  by roster scan, then pair + log). Same constants as DCHAGNHCIJN, different call
  site (called only by NGPOGIFCKGK). NOT a counter gate. Likely the pairing flow
  for a different context (double-grapple / test-of-strength / clinch pairing).

## ELBANEDONKL — perform-move variant, NOT a gate
`void (Wrestler, int, float = -1)` — map VA 0x01783BB4, true entry FILE 0x177FBB4.
Raw disassembly: `notes/elban_adis.txt` (file 0x177FBB4, 0x600 bytes).
- Takes (this, partner, int, float=-1). Calls `FIIPCPLKKFF` (PMEEFNOLAGF,
  VA 0x0164F60C) twice, `IBINGGLOJAH` (50/50, VA 0x0164F7FC) once, and the audio
  method `DGHEOEDAPFK.OFPKMMEACDP` (VA 0x018C5C68) once.
- Conclusion: a move-trigger/perform variant (random rolls + sound), same family
  as FHNBHPNFAPH but with the (partner, int, float=-1) signature. NOT the gate.

## Note (correction to my earlier read)
- I first disassembled file 0x1783BB4 (VA 0x1787BB4) by mistake — that is a
  DIFFERENT small method returning an int (anim 340/345 check, [0x178] > 5.0).
  The correct ELBANEDONKL is file 0x177FBB4 (VA 0x1783BB4). The 340/345 method
  is unidentified; it returns this's anim if 340/345 and [0x178]>5.0, else the
  negated partner's anim under the same condition, else 0. Not pursued further.

## Subagents running (spawned for the remaining items)
- (c) parry/counter tables.
- (d) tug-of-war/rewind + (f) mutual fall.
- (e) finisher setter + (g) Sudden Death + new field BJBIJFHBJPI.
- My items done: (a) blend driver UNCHANGED (PROGRESS4.md); (b) gate structure
  verified, num2 NOT FOUND, x0.9 absent (PROGRESS5.md).
