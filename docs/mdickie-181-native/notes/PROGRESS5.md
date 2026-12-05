# PROGRESS 5 — Counter gate (b): structure verified, num2 base NOT FOUND, x0.9 ABSENT

## Method
`KFHLBCLAEBF.ADNFNNMKIBJ(KFHLBCLAEBF)` — map VA 0x017FD924, true entry FILE 0x17F9924,
ends first ret file 0x17FC788 (0x2E64 bytes). Raw disassembly: `notes/gate_adis.txt`
(7,168 lines, file 0x17F9924, 0x7000 bytes). Caller: `KJCPCNJPOMI` VA 0x01764124
(file 0x1760124), raw disassembly `notes/holdcaller_adis.txt`; gate call BL at file
0x176292C. ISIL extract: `notes/gate_ADNFNNMKIBJ.txt` (6,283 lines).

## Verified — structure matches 1.8.0 GOIDLMAMLJI (L44828)
- Signature `void (Wrestler)`, called from exactly one method (KJCPCNJPOMI) — matches
  1.8.0 (gate has exactly one call site).
- Guards: platform equal ([0x300]); distance via `AOCJHKBEDPG(1)` [= DFINJNKKMFL]
  vs `[def+0x4C] + [def+0x33C]*10.0f` — the 10.0f matches 1.8.0's `10f * JNLAJNFCDHA`
  (file 0x17F99C0 `fmov s1,#10.0`); anim-range check via `CFPAGOPGHCB([def+0x10])`
  (VA 0x0175D598, returns int); FIEMGOLBHIO==3 guard (`cmp #3` @0x17F9A00/0x17F9A0C);
  `[X+0x184] > 5.0f` checks (@0x17F99DC–0x17F99F4).
- Facing angle via `ENLKFBDBKNO(float,float)` (VA 0x01777B6C, returns float) with
  90.0f threshold (`mov w8,#0x42b40000` @0x17F9CD0/0x17F9CF0) — matches 1.8.0 facing < 90.
- Hold-dispatch + table rolls present (all `FIIPCPLKKFF` = PMEEFNOLAGF, VA 0x0164F60C):
  (1,9) negated → [this+0x3C] (the +/− hold roll); (1,3); (20,27) Plancha frame;
  (215,216)+(52,68) the -3 Powerbomb set; (605,608) the -3 Torture-Rack set;
  (261,262) hold +2 Tornado/Jumping DDT; (1,8) a parry roll; (283,284).
- Rewind target 21.0f (`mov w8,#0x41a80000; str [x20,#0x4b4]` @0x17F9FD0–0x17F9FD8)
  set alongside `FHNBHPNFAPH(this, def, 280)` (Hurricanrana) @0x17F9FA4 — matches 1.8.0.
- Move 282 Plancha via `FHNBHPNFAPH(this, def, 0x11a=282, roll 20-27)` @0x17F9F0C–0x17F9F20
  — matches 1.8.0 hold break.
- Angle normalisation (180/360/-360, `frintm`, clamp, midpoint) writing [this+0x488]
  appears after FHNBHPNFAPH calls — the facing/position fix-up.

## NOT FOUND — the num2 = 150 − agility formula
- NO literal 150.0f used as a num2 base in ADNFNNMKIBJ or KJCPCNJPOMI. The only two
  150.0f occurrences in the gate are FRAME values in move setups (anim 4 frame 150.0
  @0x17FDC5C; anim 8 frame 150.0/151.0 @0x17FE314). A third 150.0f @0x1800358 is past
  the gate's ret (different function).
- NO `FIIPCPLKKFF(0, RoundToInt(num2))` roll found: every FIIPCPLKKFF call in the gate
  has min=1 or a move-id bound (never min=0 with a computed max). The gate's main
  roll (0–3 threshold) could not be located in this method.
- The agility stat read (`HNFHLLJOFKI[3]`) could not be pinned: the stat array's field
  offset was not recoverable from the available type inventory (counts only), and no
  int→float conversion feeding a 150-subtraction was found.
- Possible explanations (not verified): the num2/roll moved to another method, the
  formula was restructured (e.g. Random.Range-based — Random.Range DOES appear in the
  gate's guards, ISIL #066/#083, vs 35.0f, which 1.8.0 does not have there), or the
  base changed to a non-literal form. The (c) lane is reading the same gate for the
  tables and may locate it; do not duplicate that work.

## CHANGED (candidate, strong evidence) — difficulty x0.9 multiplier ABSENT
- 0.9f bit pattern 0x3F666666 appears **0 times** in the entire wrestler-class ISIL
  (25 MB, all 381 methods) AND 0 times in the gate's full raw disassembly AND 0 times
  in the caller's raw disassembly. 1.8.0 applies `num2 *= 0.9f` twice (difficulty >= 4
  and >= 5). That literal is gone from the counter gate. Whether the difficulty
  scaling was removed entirely or replaced by a different constant/formula could not
  be determined (the num2 computation was not located). Report as: x0.9 absent;
  replacement NOT FOUND.

## Correction to the 1.8.0 summary (from re-reading GOIDLMAMLJI L44856)
- The momentum x2 reads the DEFENDER's flag (`ELPIOHCPOIJ.PLIFAHLHEJJ > 0f`), not the
  attacker's. The summary's "attacker has momentum" was wrong; it is the defender's
  momentum that makes the counter less likely (num2 *= 2).

## Status
(b) is as far as linear reading gets: structure verified, num2 base + multipliers +
roll threshold NOT FOUND (with the negative evidence above), x0.9 absent (candidate
change). If the (c) lane locates the num2 computation while reading the tables, fold
it in. Do not re-read the gate linearly again.
