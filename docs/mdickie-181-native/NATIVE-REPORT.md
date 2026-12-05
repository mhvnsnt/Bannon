# Native analysis — Wrestling Empire 1.8.1 vs 1.8.0 (reversal / blend / failure numbers)

**Binary:** `libil2cpp.so`, 55,050,088 bytes, Unity 6000.3.25f1, metadata v39 (from the
1.8.1 APKPure XAPK, version 1.8.1 / version_code 88, package com.MDickie.WrestlingEmpire).
**Baseline:** Steam Mono v1.8.0 decompile (`~/workspace/godwithin-we-devilwithin/sources/we-decompile/decompiled/Assembly-CSharp/`,
summarised in `~/workspace/mdickie-newest-pull/REPORT.md` §2–§5, §8–§9).
**Method:** Cpp2IL 2022.1.0-pre-release.21 dump (`~/workspace/mdickie-181-dump/`, `method_map.csv`)
for names/addresses, then raw ARM64 disassembly (`adis.py`, capstone) for every number below.
No number in this report comes from the dump alone — the dump gives names, not bodies.

**Address scheme (verified):** `method_map.csv` addresses are **virtual addresses (VAs)**.
`.text` segment: VA = file offset + 0x4000. All "file" offsets below are offsets into
`libil2cpp.so`; add 0x4000 to get the VA. Cpp2IL ISIL block starts are file offsets
**shifted +0x4000** (Cpp2IL treated the VA as a file offset), so ISIL method attribution
is unreliable near boundaries — every finding below was re-checked against raw disassembly.
`adis.py` takes a **file offset** and prints file offset + VA.

**Wrestler class:** `KFHLBCLAEBF` (1.8.0 `DFOGOCNBECG`), 381 methods / 275 fields
(1.8.0: 380 / 274). Key helpers: pairing/perform-move `FHNBHPNFAPH(Wrestler, int, float = 0)`
VA 0x176982C; anim setter `CHMKEONANPP(int, float = 0)` VA 0x1759EF4; unlink
`PIDDOJOIMPH(int = 0)` VA 0x176AB00; random `DCNFBOBFCDA.FIIPCPLKKFF(int, int, int = 0)`
VA 0x164F60C (= 1.8.0 `PMEEFNOLAGF`); 50/50 `IBINGGLOJAH(int, int)` VA 0x164F7FC;
3-pick `HAEHDGEEGNB(int, int, int)` VA 0x164F77C; clip names `MBDBMEJCDEI.FHOILGIKDNJ(int)`
VA 0x162627C; `Animator.CrossFade(string, float, int, float)` VA 0x02DCD888;
`Animator.Play(string, int, float)` VA 0x02DCDBD0; `Time.get_unscaledDeltaTime` VA 0x02E13760;
`Debug.Log` VA 0x02DDC84C.

**Field offsets used below (wrestler):** anim id `[0x170]`, frame counter `[0x178]`,
per-frame accumulator `[0x17C]`, partner `[0x28]`, paired flag `[0x47C]`, hold roll `[0x3C]`,
platform `[0x300]`, finisher/momentum flag `[0x41C]`, rewind target `[0x4B4]`,
sync anim `[0x4B8]`/`[0x4BC]`, sync frame `[0x4C0]`/`[0x4C4]`, sync rate `[0x4C8]`,
new field `[0x49C]`.

## Corrections to earlier claims (read first)

1. **The blend driver IS `DCHAGNHCIJN` — the dump lane's original claim was right, and my
   PROGRESS3/4 reassignment to `MOFHNCCJINK` was wrong.** Verified by prologue:
   `MOFHNCCJINK` map VA 0x1809130 = file 0x1805130, which IS a prologue
   (`str d8, [sp, #-0x70]!` + saves) and ends file 0x1808A90; the driver code
   (CrossFade BL file 0x180C1A0, Play BL 0x180C240, watchdog + "stuck on same frame" log
   file 0x180C580–0x180C694) sits inside `DCHAGNHCIJN`, map VA 0x180FA68 = file 0x180BA68,
   which IS a prologue (`sub sp, sp, #0xa0` + saves), ending file 0x180C694 (next function
   `LHDBOJDFAHP` prologue file 0x180C698). The "stuck on same frame" literal has exactly
   two loads, both inside DCHAGNHCIJN (file 0x180BAE0 static-init, file 0x180C5E4 watchdog).
   My earlier "true entry file 0x1808D30" for MOFHNCCJINK was mid-function code inside
   `DKMNNJJIAKA`. **The (a) numbers below are unaffected** (same code region) — only the
   method name changes.
2. **The dump lane's "hold dispatch inside `KJCPCNJPOMI`" is wrong.** `KJCPCNJPOMI`
   (VA 0x1764124) has ZERO pairing/perform-move calls and ZERO anim-setter calls
   (verified by BL histogram) — it is a per-frame movement/position helper. It does call
   the counter gate once (BL file 0x176292C). The hold dispatch lives in the gate's
   chains (§(c)7).
3. **The incoming-class mapping (1000–1131) is NOT in the counter gate.** It lives in
   `LFBDOGBCBDL` (VA 0x1821F38, file 0x181DF38, size 0x1318), the counter-resolution
   method. The gate holds a different switch (partner's current anim + frame → reversal
   window, §(c)6).
4. **Correction to the 1.8.0 reference:** the momentum ×2 in `GOIDLMAMLJI` reads the
   **defender's** flag (`ELPIOHCPOIJ.PLIFAHLHEJJ > 0f`, L44856), not the attacker's.
   It is the defender's momentum that makes a counter less likely.
5. **Dump lane's `AKEDLANAKCM` → driver caller edge is NOT supported by raw BL evidence**
   (no BL from AKEDLANAKCM's range to the driver). Treat as suspect.

---

## (a) Blend driver — UNCHANGED (every constant matches 1.8.0)

Method: `KFHLBCLAEBF.DCHAGNHCIJN(int, int = 0)`, map VA 0x180FA68, true entry file
0x180BA68, ends file 0x180C694. Raw disassembly: `notes/driver_MOFHNCCJINK_adis.txt`
(file 0x1808D30–0x180C694 — spans neighbouring methods at the head; all driver
constants below are at file ≥ 0x180BC48, inside DCHAGNHCIJN).
CrossFade BL file 0x180C1A0 (VA 0x02DCD888, 4-arg). Play fallback BL file 0x180C240
(VA 0x02DCDBD0). `set_speed` BL file 0x180C35C (VA 0x02DCD7B4).
`Time.get_unscaledDeltaTime` BL file 0x180BC24 (VA 0x02E13760). Debug.Log BL file
0x180C66C (VA 0x02DDC84C).

| Item | 1.8.0 (`FEACEIIIAHK`) | 1.8.1 (`DCHAGNHCIJN`) | Evidence (file offsets) |
|---|---|---|---|
| Weight reset on anim change | 1.5f | 1.5f | `mov w25,#0x3fc00000` @0x180BC48; `str w25,[x10,#0x20]` weights[layer] @0x180BEA8 |
| Weight decay per frame | 1/(rate*2) | 1/(rate*2) | `fadd s0,s13,s13; fdiv s0,s10,s0` @0x180BEBC–0x180BEC8; decrement array [this+0x1C0]; `fsub` decay @0x180BF98 |
| Weight floor | 0.5f | 0.5f | `mov w26,#0x3f000000` @0x180BC50; clamp @0x180BFA0–0x180BFA8 |
| Weight re-clamp when rate < 2*GJGFOKOEANG | 1.0f | 1.0f | `mov w27,#0x3f800000` @0x180BC54; `str w27` @0x180C018 |
| Framerate factor | (1+0.034/dt)/2 | (1+0.034/dt)/2 | static 0.034f @VA 0x7561C8 (bits 0x3D0B4396); `fdiv/fadd/fmul` @0x180BC58–0x180BC60, s8=unscaledDeltaTime |
| Framerate condition | fps>30 && dt>0.04 | fps>30 && dt>0.04 | static 0.04f @VA 0x7561DC (bits 0x3D23D70A); `fcmp s8,s1; ccmp w8,#0x1e` (30) @0x180C040–0x180C044; `fcsel` picks factor or 1.0 |
| Low-rate branch threshold | dt>0.035 → duration 0 | dt>0.035 → duration 0 | static 0.035f @VA 0x755B3C (bits 0x3D0F5C29); `fcmp s8,s15` @0x180C0B0 |
| Rate floor | 2*GJGFOKOEANG | 2*GJGFOKOEANG | `fadd s0,s0,s0` (2*static) @0x180BFCC / 0x180BFE8; clamped @0x180C01C |
| Rate >1 scaling | rate *= GJGFOKOEANG | rate *= GJGFOKOEANG | `fmul s13,s13,s0` (s0=[static+0x1C]) @0x180BDC4 |
| Duration | max(base*rate*fr*weight, base*2*GJGFOKOEANG) | same | `s1 = s13*s9*s12*s14` @0x180C07C–0x180C090; floor `s0 = s9*2*s1` @0x180C094; `fcmp s1,s0; b.pl` picks max @0x180C098 |
| Blend base | (new+old)/2 | (new+old)/2 | `fadd s0,s9,s0; fmul s9,s0,s11` (s11=0.5) @0x180BF58–0x180BF5C |
| Layers | 0–3 | 0–3 | loop `add x20,x20,#1; cmp x20,#4; b.ne` @0x180C2B0–0x180C2BC; loop head @0x180BC70 |
| CrossFade args | (clipName, dur, layer, frame/len) | same | clip name via `FHOILGIKDNJ` @0x180C140; `fdiv s1,s0,s1` (frame/len) @0x180C198; BL CrossFade @0x180C1A0 |
| Play fallback (single wrestler, count<=1) | Play, same args | same | `cmp w8,#1; b.gt` @0x180C1BC–0x180C1C4; Play BL @0x180C240 |
| Watchdog | counter>200f, DMEDPMIPBAO<=0, anim not 50/54/55 → log + reset | same | counter [this+0x188] += static @0x180C51C–0x180C54C; 200.0f `mov w8,#0x43480000` @0x180C53C; [this+0xA8]<=0 @0x180C554; anim exclusion bitmask 0xC4000000000000 = bits 50\|54\|55 @0x180C574; Debug.Log BL @0x180C66C; `CHMKEONANPP(0)` BL @0x180C67C |
| Speed field [this+0x1D8] | PEKICPAIMHL gates CrossFade; decays to 0 → set_speed(1.0) | same | reads @0x180C0B8/0x180C0EC/0x180C2F4; decay+write @0x180C300–0x180C344; set_speed(1.0) BL @0x180C35C |

**Caveat:** `GJGFOKOEANG` is a runtime static (= 1/MCJHGEHEPMD; MCJHGEHEPMD = 1f in 1.8.0,
so GJGFOKOEANG = 1f). Its 1.8.1 value is set by the class cctor, not readable from file
bytes; the STRUCTURE (same static used in the same 4 places: rate>1 scale, rate floor,
duration floor, watchdog increment) is identical. Treat the value as "1f by structure,
not directly verified from file". The watchdog outer condition (World field == 50,
layer-0 anim/frame match, layers 1–3 < 0) is in the pre-loop region @0x180BB74–0x180BC18;
not fully decoded, but the numeric core (200f, 50/54/55, log, reset) is confirmed.
[This+0x1D8] = PEKICPAIMHL — a different field from the finisher flag FBLGKBJIABL @0x41C;
do not conflate. Its writer (who sets it nonzero) was not traced.

---

## (b) Counter gate — STRUCTURE VERIFIED, num2 NOT FOUND, difficulty ×0.9 ABSENT

Method: `KFHLBCLAEBF.ADNFNNMKIBJ(KFHLBCLAEBF)`, map VA 0x17FD924, true entry file
0x17F9924, ends first ret file 0x17FC788 (0x2E64 bytes). Raw disassembly:
`notes/gate_adis.txt` (7,168 lines). Caller: `KJCPCNJPOMI` VA 0x1764124
(file 0x1760124), raw disassembly `notes/holdcaller_adis.txt`; gate call BL at file
0x176292C. ISIL extract: `notes/gate_ADNFNNMKIBJ.txt` (6,283 lines).

### Verified — structure matches 1.8.0 `GOIDLMAMLJI` (L44828)

- Signature `void (Wrestler)`, called from exactly one method (`KJCPCNJPOMI`) — matches
  1.8.0 (gate has exactly one call site).
- Guards: platform equal ([0x300]); distance via `AOCJHKBEDPG(1)` (VA 0x1759E20, returns
  float) vs `[def+0x4C] + [def+0x33C]*10.0f` — the 10.0f matches 1.8.0's `10f * JNLAJNFCDHA`
  (file 0x17F99C0 `fmov s1,#10.0`); anim-range check via `CFPAGOPGHCB([def+0x10])`
  (VA 0x175D598, returns int); FIEMGOLBHIO==3 guard (`cmp #3` @0x17F9A00/0x17F9A0C);
  `[X+0x184] > 5.0f` checks (@0x17F99DC–0x17F99F4).
- Facing angle via `ENLKFBDBKNO(float, float)` (VA 0x1777B6C, returns float) with 90.0f
  threshold (`mov w8,#0x42b40000` @0x17F9CD0/0x17F9CF0) — matches 1.8.0 facing < 90.
- Hold-dispatch + table rolls present (all `FIIPCPLKKFF`, VA 0x164F60C): (1,9) negated →
  [this+0x3C] (the +/− hold roll); (1,3); (20,27) Plancha frame; (215,216)+(52,68) the
  −3 Powerbomb set; (605,608) the −3 Torture-Rack set; (261,262) hold +2 Tornado/Jumping
  DDT; (1,8) a parry roll; (283,284).
- Rewind target 21.0f (`mov w8,#0x41a80000; str [x20,#0x4b4]` @0x17F9FD0–0x17F9FD8)
  set alongside `FHNBHPNFAPH(this, def, 280)` (Hurricanrana) @0x17F9FA4 — matches 1.8.0.
- Move 282 Plancha via `FHNBHPNFAPH(this, def, 0x11a=282, roll 20–27)` @0x17F9F0C–0x17F9F20
  — matches 1.8.0 hold break.
- Angle normalisation (180/360/−360, `frintm`, clamp, midpoint) writing [this+0x488]
  appears after the pairing calls — the facing/position fix-up.
- The gate contains an incoming-side switch on the partner's anim + frame (anims 211–347,
  400/403, 453, 606/607, 618, 652, 1301/1312 → w25 ∈ {0, 1, 69, −2, −1}, §(c)6) — a
  reversal-window check, NOT the 1.8.0 incoming classes. The gate no longer contains any
  1000–1131 comparison (verified by grep: no cmp against 999–1131 immediates in the gate).

### NOT FOUND — the num2 = 150 − agility formula

- NO literal 150.0f used as a num2 base in `ADNFNNMKIBJ` or `KJCPCNJPOMI`. The only two
  150.0f occurrences in the gate are FRAME values in move setups (anim 4 frame 150.0
  @0x17FDC5C; anim 8 frame 150.0/151.0 @0x17FE314). A third 150.0f @0x1800358 is past the
  gate's ret (different function). (150.0f = 0x43160000.)
- NO `FIIPCPLKKFF(0, RoundToInt(num2))` roll found: every `FIIPCPLKKFF` call in the gate
  has min=1 or a move-id bound (never min=0 with a computed max). The gate's main roll
  (0–3 threshold) could not be located in this method.
- The agility stat read (`HNFHLLJOFKI[3]`) could not be pinned: the stat array's field
  offset was not recoverable from the available type inventory (counts only), and no
  int→float conversion feeding a 150-subtraction was found.
- The (c) lane read the gate in full for the tables and also did not locate the num2
  computation. Possible explanations (not verified): the num2/roll moved to another
  method, the formula was restructured (e.g. `Random.Range`-based — `Random.Range` DOES
  appear in the gate's guards, ISIL #066/#083, vs 35.0f, which 1.8.0 does not have there),
  or the base changed to a non-literal form.

### CHANGED (candidate, strong evidence) — difficulty ×0.9 multiplier ABSENT

- 0.9f bit pattern 0x3F666666 appears **0 times** in the entire wrestler-class ISIL
  (25 MB, all 381 methods) AND 0 times in the gate's full raw disassembly AND 0 times
  in the caller's raw disassembly. 1.8.0 applies `num2 *= 0.9f` twice (difficulty >= 4
  and >= 5). That literal is gone from the counter gate. Whether the difficulty scaling
  was removed entirely or replaced by a different constant/formula could not be
  determined (the num2 computation was not located). Report as: **×0.9 absent;
  replacement NOT FOUND.** (150.0f appears 102 times in the wrestler-class ISIL — a
  common constant for frames/distances — so the 0.9f zero-count is the meaningful signal.)

---

## (c) Parry / counter tables — CHANGED (mapping re-cut, new tables; parry resolve unchanged)

Full write-up: `notes/parry-tables.md`. Move ids below are the immediates set in `w2`
immediately before a call to the pairing/perform-move function `FHNBHPNFAPH`
(VA 0x176982C, file 0x176582C); frame is the `s0` float at the call.

### c.1 Incoming-class mapping — CHANGED, and it moved

Lives in **`LFBDOGBCBDL`** (VA 0x1821F38, file 0x181DF38, size 0x1318), the
counter-resolution method — NOT in the gate. Switch on the attacker's anim
`w8 = [x20+0x170]` → class `w9/w23`. Entry guards: distance < 10, same-platform check,
defender `[x19+0x47c] == 1`, `[x20+0x4e0] != 3`, pairing check `[x19+0x480] == [x20+0x10]`.
Class 10/13 is assigned by a 50/50 roll (`FIIPCPLKKFF(0,1)`) for the anims marked †.

| Class | 1.8.0 anims | 1.8.1 anims | Change |
|---|---|---|---|
| 10 | 1000–1029, 1070–1071, 1083, 1102, 1103, 1105–1107, 1121 | 1000–1029 | **1070, 1071, 1083, 1102, 1103, 1106, 1107, 1121 REMOVED from 10 (now −1); 1105 REMOVED (now class 0 = no counter); 1104 REMOVED (now −3)** |
| 13 | 1030–1049 | 1030–1049 | UNCHANGED |
| 5 | 1050–1059, 1114, 1115, 1131 | 1050–1059, 1114, 1115, 1131 | UNCHANGED |
| 7 | 1060–1069, 1113, 1120 | 1060–1069, 1113, 1120 | UNCHANGED |
| 10/13 † | — (did not exist) | 200, 400–402, 1090, 1091, 1101, 1129, 1193, 1301, 1312 | **NEW: these anims now 50/50 parry class 10 or 13** |
| −1 | 1082 | 1070, 1071, 1083, 1102, 1103, 1106, 1107, 1121 | **1082 REMOVED from −1 (now class 0 = no counter); the eight ex-class-10 anims are now −1** |
| −2 | 1089 (skill 9/12) | 1089 | UNCHANGED (still gated on defender skill 9 or 12, file 0x181E858) |
| −3 | 999, 1104, 1111, 1112, 1116–1118, 1123 | 999, 1104, 1111, 1112, 1116–1118, 1123 | UNCHANGED as a set — but 1104 is NEW here (was class 10) |
| −4 | 1108, 1109, 1119 | 1108, 1109, 1119 | UNCHANGED |
| −5 | 1125 | 1125 | UNCHANGED |

Evidence (file offsets in LFBDOGBCBDL): the first switch assigns 10 to 1083/1102/1103/
1104/1106/1107/1121 (bitmask, file 0x181E394), but the second switch overwrites via
`csinv` (file 0x181F204) — everything reaching it except 1082 becomes −1, 1089 becomes
−2, 1104 becomes −3 (bitmask 0x181 at file 0x181E4B8), 1105 becomes 0. 50/50 block at
file 0x181E438–0x181E46C (`FIIPCPLKKFF(0,1)` → 13 if 0 else 10), reached for anims 200
(0x181E33C), 400–402 (0x181E3F0), 1090/1091 (0x181E3F8), 1101/1129 (0x181E428–0x181E434),
1193/1301/1312 (0x181E40C–0x181E41C). Parry frames set after entry: class 10 → 49.0f
(file 0x181E724), class 13 → 50.0f (file 0x181EBFC), class 5 → 51.0f (file 0x181EC34),
class 7 → 52.0f (file 0x181E6D0).

Caveat: anims 403–1049 other than the listed 50/50 ones fall through the switch with the
class variable holding its entry value; the entry value was not fully traced (it is
`[x20+0x10]`, the attacker's roster index, at the last write before the switch — the
caller presumably only invokes this method for listed anims). The listed sets above are
the explicitly-handled arms and are verified. Class 9 appears as a dispatch arm after
the parry entry (file 0x181E688–0x181E69C) but no switch arm assigns class 9 — apparently dead.

### c.2 Extra gate branches (650 / 361 / 362) — UNCHANGED in moves/frames

LFBDOGBCBDL, after the parry frame is set:
- Class 10 or 13 + strength roll > 50 → `FHN(650 Targeted Punch, frame = roll float)`,
  file 0x181E780–0x181E790.
- Class 10 + agility roll > 50 → `FHN(361 Duck Right Hand, frame 7)`, file 0x181E7D4–0x181E7E4.
- Class 13 + agility roll > 50 → `FHN(362 Duck Left Hand, frame 7)`, file 0x181E82C–0x181E83C.
Structural note: in 1.8.0 the 650 fired INSTEAD of the parry; in 1.8.1 `FHN(209, frame 7)`
fires first (file 0x181E678) and the 650/361/362 call then overrides it — net effect
identical (last perform-move wins).

### c.3 Parry resolve (anim 209, frames 49–52) — UNCHANGED

Lives in `DKGFNCAHKIO` (VA 0x1778130, file 0x1774130), file 0x1777DC0–0x17782A0.
Parry entry: `FHN(209, frame 7.0)` — LFBDOGBCBDL file 0x181E678; also `MFCFOFMCJHE`
file 0x169A978 (conditional, skill-gated).
Guard: parry frame ≥ 7.0 (file 0x1777DC0). Roll A = `FIIPCPLKKFF(−12,12)` → moveFront
index (if roll A ≤ 0 → whiff path file 0x1777D0D0: anim setter, frame −5.0, then opponent
frame −15.0). Class = frame stored at `[x19+0x198]+0x20` (49/50/51/52). Final call:
`FHN(x19, [x19+0x28], w22, float(w21))` at file 0x17781FC.

- **Class 49** (frame 49.0), roll B = `FIIPCPLKKFF(0,8)`: 0 → 210 Irish Whip (frame
  `FIIPCPLKKFF(0,7)`); 1 → 268 Arm Bar; 2 → 269 Hammerlock; 3 → 50/50 208 Trade Blows /
  650 Targeted Punch; 4 + agility > 50 → 651 Vertebreaker; else moveFront[roll A].
  (File 0x1777E68–0x1777F68.)
- **Class 50** (frame 50.0), roll = `FIIPCPLKKFF(1,6)`: 1 → 273 Hip Toss; 2 → 299 Arm
  Drag; 3 → 208 Trade Blows; + agility > 70 → 670 Taste Of Danger (frame
  `FIIPCPLKKFF(23,27)`); else moveFront[roll A]. (File 0x1777F90–0x1778038.)
- **Class 51** (frame 51.0), roll = `FIIPCPLKKFF(0,6)`: 0 → 604 Dragon Screw (frame 14);
  1 + agility ≥ 70 → 604 Dragon Screw (frame 14); 2 → `FIIPCPLKKFF(246,250)`;
  else moveFront[roll A]. (File 0x17778060–0x177781C0.)
- **Class 52** (frame 52.0): agility roll > 70 → roles flip, ATTACKER does 603 Enziguri
  on defender (frame 14), `FHN([x19+0x28], x19, 603, 14)` at file 0x17778264–0x1778278.

No pairing-call site anywhere in `.text` has w2 = 268, 604, 651 or 670 as an immediate —
those moves are reached only through this resolve's computed move id (verified by a
full-text scan, 368 pairing sites). That is why a naive immediate scan misses them.

### c.4 Direct counters (LFBDOGBCBDL) — mostly UNCHANGED, two changes

All leaves are `FHN(x19, x20, move, frame)` — the defender performs on the attacker.
Rolls are stored to `[x20+0x3c]` and re-checked per leaf.

- **−2** (roll `FIIPCPLKKFF(1,6)`, file 0x181E890): 1 → 450 (frame −6); 2 → 452 (frame −6);
  3 → 453 (frame −6); 4 → 460 (frame −6); 5 → `FIIPCPLKKFF(461,463)` (frame 6);
  6 → 465 Powerbomb (frame 6). UNCHANGED (1.8.0 frames for 452/453/460 were unspecified;
  here they inherit −6.0 from the 450 leaf's `fmov s0,#-6`).
- **−3** (roll `FIIPCPLKKFF(0,5)`, file 0x181E9B8): ≤1 → `FIIPCPLKKFF(215,216)` (frame
  `FIIPCPLKKFF(52,67)`); 2 → `FIIPCPLKKFF(251,252)` (frame `FIIPCPLKKFF(17,24)`);
  3 → 263 Spear (frame 13); 4 → 274 Crucifix Powerbomb (frame 52.0);
  5 → `FIIPCPLKKFF(605,608)` (frame 31). UNCHANGED.
- **−4** (roll `FIIPCPLKKFF(0,2)`, file 0x181EB1C): ≤1 → 260 DDT (frame
  `FIIPCPLKKFF(15,21)`); 2 → 286 Jumping Facebuster (frame `FIIPCPLKKFF(13,18)`).
  UNCHANGED.
- **−1** (roll `FIIPCPLKKFF(0,3)`, file 0x181ED0C): 0 → 455 Standing Ankle Lock (frame 31);
  1 → 464 STF (frame 14); 2 → `FIIPCPLKKFF(471,473)` (frame 16);
  3 → 356 Rolling Knee Bar (frame 40.0). UNCHANGED.
- **−5** (roll `FIIPCPLKKFF(0,5)`, file 0x181EE18): 1 → 50/50 311 German Suplex / 332
  Release German Suplex (frame 14); 2 → 315 Back Suplex (frame 17); 3 → 330 Rear Choke
  (frame 14); 4 → 322 Sitting Roll Up (frame 7); 5 → 318 Russian Legsweep (frame 23).
  **CHANGE: roll 0 now does NOTHING** (1.8.0: roll ≤1 → 311/332, so roll 0 also fired).
  The −5 answers 311 / 332 / 315 are otherwise unchanged in move and frame.
  **NEW content after the −5 table** (sequential fallthrough, file 0x181EEF8–0x181F03C):
  `FIIPCPLKKFF(0,2)` ≤ 1 → 50/50 336/337 (frame 14); `[x20+0x3c] == 2` → 327 (frame 15);
  then `FIIPCPLKKFF(1,4)`: 1 → 322 (frame 7); 2 → 50/50 325/338 (frame 19);
  3 → 318 (frame 23); 4 → 328 (frame 26). These extra leaves fire after the −5 pick in
  the same call (the `FIIPCPLKKFF(1,4)` leaf always fires and is the last pairing call,
  so it is the one that takes effect when this path runs).

### c.5 Double-grapple — UNCHANGED

LFBDOGBCBDL file 0x181E598–0x181E650: both wrestlers in anim 200, neither has momentum
(`[x+0x41c] == 0`), `FIIPCPLKKFF(0,2) < 1` → log string call, then `FIIPCPLKKFF(0,1)`:
0 → `FHN(613 Clinch, frame 7)` via file 0x181F220; 1 → `FHN(217 Test Of Strength,
frame 7)` via file 0x181E640. Same moves/frames as 1.8.0. (Note: the gate tail at file
0x17FC4C0–0x17FC788 is NOT the double-grapple — it is a pairing check +
`FIIPCPLKKFF(3,4)` + a record/log call + `FIIPCPLKKFF(14,20)` + momentum transfers
(`[x+0xc8]` 0.5× exchanges). No `FHN(613/217/650/361/362)` exists in the gate at all.)

### c.6 Gate switch — the 211–652 reversal windows (new structure vs 1.8.0's gate)

The gate `ADNFNNMKIBJ` reads the PARTNER's anim `w8 = [partner+0x170]` and frame
`s0 = [partner+0x178]` and yields w25 ∈ {0, 1, 69, −2, −1}. Anim set compared
(file 0x17F9B40–0x17F9D00 and cold region 0x17FC78C–0x17FCB34): 211, 212, 215, 228, 229,
235, 236, 240, 241, 243, 247, 252, 253, 257, 271–276, 280, 281, 288, 294, 295, 298, 310,
311, 315, 323, 326, 332, 341, 342, 344, 346, 347, 400, 401, 402, 403, 453, 606, 607, 618,
652, 1301, 1312. Tail semantics (verified per tail shape): 2-constant tails → w25 = 69
iff frame ≥ lo (hi is a dead guard), or w25 = 1 iff frame ≥ lo (215: ≥70; 311/332: ≥25);
3-constant tails → w25 = 69 in a window, −2 above the high bound (229, 236); `csinc`
tails → w25 = 1 iff frame < lo (453, 618, 652); `csinv` tails → w25 = −1 iff frame < lo
(315, 344). Float thresholds seen (lo/hi): 215: 70/77; 211: 40/48; 212: 97/109; 236:
25/33 (+35/34); 229: 34/42 (+44/43); 235: 31/36; 241: 127/134; 243: 135/138; 247: 37/47;
272: 33/43; 288: 46/55; 274: 83/89; 344: 36/42; 326: 43/50; 342: 53/58; 315: 37; 618:
41/55; 652: 50/59; 295: 38/46; 281: 38/44; 311/332: 25/31; 253/257: 18/25, 20/25; 273:
17/19/24/20; 453: 32/28 (statics); 271: 47/52. Anims 453/607/652 use static-float
thresholds ~3006–3020 (VAs 0x755B1C, 0x755D58, 0x755DC8, 0x756148) — not literal small
frame numbers; their runtime meaning is unresolved. This switch has NO overlap with
1.8.0's 1000–1131 incoming classes — it is a separate check (reversal windows on the
partner's current move). A few tails in the ≥240 cold region (241, 243, 247, 252, 275,
276, 294) were captured by an earlier script whose output was lost with /tmp — the anim
set is confirmed by re-grep, the individual thresholds for those six are not re-verified
here.

### c.7 Gate dispatch chains (= the hold dispatch) — CHANGED in places

w25 dispatch at file 0x17F9D00: −2 → file 0x17F9DF8; 69 → file 0x17F9DAC;
1 → file 0x17F9D18; 0/−1 → file 0x17FB0AC (R1/R2/R3 regions). `[x20+0x3c]` is the roll.
Positive rolls = this wrestler (x20) performs; negative = defender (x19).

- **w25 == −2 chain** (file 0x17F9DF8): flag `[x20+0x3c]` ≥ 1 → `FIIPCPLKKFF(1,2)`:
  1 → 280 Hurricanrana (frame 31, x20); 2 → 282 Plancha (frame `FIIPCPLKKFF(20,27)`,
  x20). Flag < 1 → −`FIIPCPLKKFF(1,3)`: −1 → 215/216 (frame `FIIPCPLKKFF(52,68)`, x19);
  −2 → 274 Crucifix Powerbomb (frame 45, x19); −3 → `FIIPCPLKKFF(605,608)` (frame 31, x19).
- **w25 == 1 → CHAIN 1** (file 0x17FA1C8): roll `FIIPCPLKKFF(1,4)` or −`FIIPCPLKKFF(1,8)`:
  +4 → 290 (frame 7); +3 → 283/284 (frame 14); +2 → 261/262 (frame 19);
  +1 → **263 Spear (frame 13)**; −1 → **275 (frame 18)**; −2 → 215/216 (**frame 38**);
  −3 → 235 Northern Lights (frame 23); −4 → 240/241/242/243 (frame 34);
  −5 → 260 DDT (frame 21); −6 → 272 Gutwrench (frame 24);
  −7 → 286 Jumping Facebuster (frame 18); −8 → **370 (frame 42)**;
  −9 → 652/653/655 via 3-pick (frame 20).
  vs 1.8.0 hold: +1 is 263 (not 280/35), −1 is 275 (not 214), −2 is 215/216 frame 38
  (not 45/68), −8 is 370 (not 605–607); +4 → 290 and +3 → 283/284 are new.
- **w25 == 69 → CHAIN 2** (file 0x17FA898 / 0x17FB14): roll −`FIIPCPLKKFF(1,9)`:
  −1 → 214 Piledriver (frame `FIIPCPLKKFF(52,64)`, x19); −2 → 215/216 (frame 50/50(45,68),
  x19); −3 → 235 (23); −4 → 240–243 (34); −5 → 260 (21); −6 → 272 (24); −7 → 286 (18);
  −8 → `FIIPCPLKKFF(605,607)` (24); −9 → 652/653/655 via 3-pick (20).
  **CHAIN 2's negative leaves match 1.8.0's hold table EXACTLY.** Its positive leaves
  (+4 → 370 (42), +3 → 283/284 (14), +2 → 261/262 (19), +1 → 280 (35)) are reachable
  only via the header at file 0x17FA898, whose only known entry is the dead fallthrough
  of the w25==69 path (the −`FIIPCPLKKFF(1,9)` is always < 1) — likely dead code; needs a
  branch-target grep to confirm no other entry exists.
- **R1** (entered iff w25 == −1; file 0x17FB0F4): roll `FIIPCPLKKFF(1,1)`=1 if flag ≥ 1
  else −`FIIPCPLKKFF(1,3)`: +1 → 336/337 (frame 14, x20); −1 → 274 (frame 61, x19);
  −2 → 327 (frame 15, x19); −3 → 336/337 (frame 14, x19). NEW table (no 1.8.0
  equivalent in the reference).
- **R2** (file 0x17FB3DC; entered iff w25 == 69 or w25 == −1, facing ≤ 90° both):
  roll `FIIPCPLKKFF(1,1)` if flag ≥ 1 else −`FIIPCPLKKFF(1,9)`: +1 → 245 (frame 12, x20);
  −1 → 311 German Suplex (frame `FIIPCPLKKFF(18,23)`, x19); −2 → 312 (frame 21, x19);
  −3 → 315 Back Suplex (frame `FIIPCPLKKFF(17,31)`, x19); −4 → 322 Sitting Roll Up
  (frame `FIIPCPLKKFF(7,14)`, x19); −5 → 211 (frame 45, x19); −6 → 342 (frame 46, x19);
  −7 → 344 (frame 36, x19); −8 → 347 (frame = static @VA 0x7560D8, file value 3007.0 —
  runtime meaning unresolved, x19); −9 → 651 Vertebreaker (frame `FIIPCPLKKFF(30,37)`,
  x19). Resembles 1.8.0's −5 table but heavily changed: 332/330/318 gone; 245, 312, 211,
  342, 344, 347, 651 new; 311 frame now random 18–23 (was fixed 14), 315 frame random
  17–31 (was 17), 322 frame random 7–14 (was 7).
- **R3** (file 0x17FBCC8; entered iff w25 == 1 or w25 == −2): +4 → 298 (frame 19, x20);
  +3 → 323 (frame 31, x20); +2 → 314 (frame 22, x20); +1 → 331 (frame 14, x20);
  −2 → `FIIPCPLKKFF(222,228)` (frame `FIIPCPLKKFF(33,54)`, x19); −3 → 253 (frame 16, x19);
  −4 → 50/50 257/647 (frame 12, x19); −5 → 273 Hip Toss (frame 11, x19);
  −6 → 245 (frame 12, x19); −7 → 256 (frame 35, x19). NEW table.
- **Post-chain leaves** (file 0x17FC42C / 0x17FC78C): 50/50 319/324 (frame 21, x20)
  guarded by `cmp w0,#1` at 0x17FC414; 341 (frame 46, x19) guarded by `cmn w0,#1` at
  0x17FC4B8. UNRESOLVED whether these can double-fire after a chain leaf — the chains
  fall through into these regions and the exact gating needs a final trace.

### c.8 Summary of (c) changes vs 1.8.0

1. Incoming-class mapping moved from the gate to LFBDOGBCBDL and was re-cut:
   1070/1071/1083/1102/1103/1106/1107/1121 moved from parry class 10 to direct −1;
   1082 dropped from −1 (now no counter); 1104 moved from class 10 to −3;
   1105 dropped entirely (now no counter); NEW 50/50 parry (10/13) for anims 200,
   400–402, 1090, 1091, 1101, 1129, 1193, 1301, 1312.
2. Parry resolve tables (49/50/51/52) UNCHANGED in move mapping and frames.
3. Extra gate branches (650/361/362) UNCHANGED in moves/frames; parry entry now fires
   first and is overridden (same net effect).
4. Direct counters −2/−3/−4/−1 UNCHANGED; −5 roll 0 no longer fires (was ≤1 → 311/332);
   NEW trailing tables after −5 (336/337, 327, 322, 325/338, 318, 328).
5. Hold dispatch (gate chains): CHAIN 2 negatives = 1.8.0 hold exactly; CHAIN 1 differs
   (+1 → 263, −1 → 275, −2 frame 38, −8 → 370, new +3/+4); NEW tables R1, R2
   (reworked −5-like), R3.
6. Double-grapple UNCHANGED (613/217, frames 7).
7. Removed from the gate: all 1000–1131 comparisons and all 613/217/650/361/362
   perform-move calls (they live in LFBDOGBCBDL now).

---

## (d) Tug-of-war / rewind — MOSTLY CONFIRMED, four changes

Full write-up: `notes/rewind-mutualfall.md` (+ dumps `notes/rewind_*.txt`). All VAs
verified by raw BL scan. Field map: frame `[0x178]`, per-frame accumulator `[0x17c]`,
anim `[0x170]`, partner `[0x28]`, paired `[0x47C]` (>=1 = paired), per-wrestler state
machine `[0x3C]` (gate branches on ==1, ==−5, ==−6), momentum/finisher flag `[0x41C]`,
rewind target `[0x4B4]`, sync anim `[0x4B8]` (performer) / `[0x4BC]` (partner = N+1),
sync frame `[0x4C0]` / `[0x4C4]`, sync rate `[0x4C8]`, new field `[0x49C]`.

### The random helper — caveat that rides on every mode-1 odd below

`FIIPCPLKKFF` (VA 0x164F60C), decoded from its own body: args (w0=min, w1=max, w2=mode).
Mode 0: `Random.Range(min, max+1)` — uniform min..max inclusive. Mode >= 1: max is
multiplied by runtime static **k** (`[0xB8,#0x1C]` of the object behind GOT slot
VA 0x328CF78), rounded (banker's-ish frintp/frintm ±0.5 handling), then
`Random.Range(min, max_eff+1)`. Consequence: `(0,6,1)==0` is 1-in-7 **only if k==1.0**;
`(0,100,1)==0` is 1-in-101 only if k==1.0; `(0,300,1)` is 1-in-301 only if k==1.0.
**k is NOT recoverable from the file** (runtime static). Report all mode-1 odds with
the k==1.0 caveat.

### Momentum push — CONFIRMED, bound CHANGED at the verified site

Dozens of sites: if either wrestler's `[0x41C] != 0` (some sites partner-only or
self-only) AND frame ≤ per-move bound AND `[0x4B4] == 0` → `frame += static[0x18]`
(the per-frame factor). Verified site: `MFCFOFMCJHE` VA 0x169D630, anim-647 block,
partner's flag, bound **11.0**. **CHANGE vs 1.8.0:** bound was frame < 14; the verified
1.8.1 site uses frame ≤ 11 (other sites' bounds vary per move, not individually read).

### Resistance rewind (1-in-7) — CONFIRMED, identical

Exactly one site, same move: `MFCFOFMCJHE` VA 0x169ED30, **anim 651 (Vertebreaker)**
block: frame < 29.0, `[0x4B4] == 0`, `FIIPCPLKKFF(0,6,1) == 0` → frame −= 1.0.
Identical to 1.8.0. The other six (0,6,1) sites are a drain (`OOOOOLANMELI(−0.5)`),
not a rewind. No (0,6,0) rewind exists.

### Rewind-target writers — CONFIRMED

- Gate `ADNFNNMKIBJ`: `[partner,#0x4B4] = 21.0` (×3) when partner state `[0x3C]==1`,
  after pairing **Hurricanrana 280** at frame 31.0/35.0; `[self,#0x4B4] =
  (float)FIIPCPLKKFF(28,35,0)` (×1, mode 0 → exactly uniform 28–35) when partner
  state ==−5, after pairing 211 at frame 45.0.
- `ELBANEDONKL` (VA 0x1783BB4): on a successful lift roll it sets `[this,#0x4B4]` = its
  float arg and clears both `[0x41C]`. 70 call sites, almost always sequential pairs
  (N, X) then (M, −1.0) — the second sets a **−1.0 break target** if the first roll
  failed. Success rule: roll `FIIPCPLKKFF(0, RoundToInt(liftValue), 1) <= intArg`,
  where liftValue is built from strength arrays, 111.0, −0.109375, ×`LAGMDINLGKA`,
  ×0.75 if either `[0x41C]!=0`, ×2 modifiers, difficulty multipliers, clamped ≥ 2×intArg.

### Sync block — CONFIRMED, four changes

In `HLKABGPKNFM` (VA 0x1820FB4), the per-frame dispatcher (it also routes anim ranges
to timeline methods; anim <300 → `DKGFNCAHKIO` + `DKDOHGKDHMB` + `GJDKLJKAACB` +
`MFCFOFMCJHE`): when paired and target set — **`[0x4C8] += 2.0`** (rate += 2) and
**frame −= 2 × static[0x18]** (2 frames/update); on hitting target, frame = |target|;
if target ≤ 0 the exchange breaks. Break: facing angle `ENLKFBDBKNO` (VA 0x1777B6C)
< **91.0** → partner does **201** on you; else you do **301** on the partner — both at
frame **−5.0** — then `[0x4B4] = 0`. Sync write: performer anim N / partner anim N+1,
same frame/rate, into layer-0 arrays; third participant (anim ∈ [600,650), `[0x484]>=1`)
gets anim N+2; anim 23 at frame 107.0 forces rate 5.0 on both.
**CHANGES vs 1.8.0:** rewind is `2 × static[0x18]` not literal 2.0; facing threshold
91.0 not 90; break frame −5.0; third-participant range [600,650) not 550–599.

### Other tug-of-war paths

- `DKGFNCAHKIO` 201 branches are roll-gated (1-in-301 each + `|[0x424]| ≤ [0x428]` stat
  gate), not target-gated — a separate resolution.
- 1-in-101 branches (`PIMMIKJOCEE==69`, frame>20) lead to anims 205/203 (and 1-in-201
  variants to 202/204/206); their identities are untraced.
- `DKDOHGKDHMB` anim 620/237 frame<21: frame = (target==0 ? 21.0 : −1.0).
- `PFGKCDIMIMI` frame −= 2.0 is angle-gated (≤91°), not the sync rewind.

### Unrecoverable numbers (and why)

- **k** (mode-1 random scale) and **static[0x18]** (per-frame factor): runtime statics
  in the GOT 0xF78 object's `[0xB8]` sub-object; no literals in the file. All mode-1
  odds carry the k==1.0 caveat.
- Per-site push bounds (only anim 647's 11.0 read directly), anim 202–206 identities,
  anim −1 behaviour, fields `[0x424]/[0x428]`, and the 1.8.0 third target source
  `NIIEGJGDAAM` (not traced; gate + `ELBANEDONKL` cover 21.0 and 28–35).

---

## (e) Finisher-state setter — FOUND (it is a meter, not a flag)

Full write-up: `notes/finisher-suddendeath-newfield.md` (+ `notes/finisher-work/`).
Flag: `FBLGKBJIABL`, float `[wrestler+0x41C]`. All 24 STR sites + all 339 LDRs read in
raw disassembly; string xrefs resolved via the metadata-v39 literal table
(literal i = bytes [data+idx[i], data+idx[i+1]); slot VA loaded via ADRP + LDR [GOT] +
LDR [slot], GOT resolved by R_AARCH64_RELATIVE rela).

### What it is — CHANGED understanding vs 1.8.0

A **signed per-frame meter, not a boolean**. Readers compare it against 0.0 only
(339 LDRs scanned; ZERO compares against a nonzero constant within 10 lines — no
numeric threshold anywhere): >0 / !=0 = finisher state on; <0 = spent/cooldown
(increment sites skip while negative); 0 = neutral. It is **clamped at 20.0**
(`ALOHBDABEEO`, below). All increments add the SAME shared static float at
[TypeInfo+0xB8]+0x18, loaded via GOT 0x328CF78 (rela addend 0x3339C20). Owning class
NOT resolved from file bytes: the slot at VA 0x3339C20 holds 0x200079EB in the file
and has no relocation entry (checked DT_RELA + DT_JMPREL); the value is a
runtime-resolved TypeInfo, not readable statically. Its runtime value is not in the
file either (a static, set by code, not a constant).

### Setters — what makes it nonzero (entering finisher state)

No single "set flag = 1" setter exists. The state is ENTERED by accumulation: the meter
climbs by +rate every frame in several per-frame paths, and is set directly to +5.0 at
grapple resolution. Sites (VA = file+0x4000):

1. `FBOIBHNNGAO(KFHLBCLAEBF, int, int, …)` (method VA 0x1781960) — THE direct setter.
   VA 0x1782184/0x1782188: first clears BOTH wrestlers' flags to 0; then, if this
   wrestler's anim is NOT in 510..549 (anim−0x226 + 0x28 unsigned < 0x28 → skip),
   VA 0x17821A4/0x17821A8: sets BOTH [this+0x41C] and [partner+0x41C] to **+5.0**
   (0x40A00000) and zeroes both [0x300] fields, then calls `FHNBHPNFAPH` (VA 0x176982C).
   Gated on the 3rd arg w2 >= 1. This is the grapple-resolution path: after the exchange,
   both wrestlers hold +5.0.
2. `BJAHCNLIELK(KFHLBCLAEBF)` (method VA 0x181FB90) — VA 0x1820C9C: sets the PARTNER's
   flag [x20+0x41C] to **+5.0** (0x40A00000) immediately before `bl FHNBHPNFAPH` with an
   anim id chosen by a dispatch (0x104=260 / 0x11E=286 / 0x12B=299 / …). Also copies
   [this+0x300] → [partner+0x300] and [this+0x54] → [partner+0x54].
3. Per-frame +rate increments (flag += static[0x18]) — the accumulation that carries the
   meter from 0/negative up into positive territory:
   - `HEJFBBHEIKK()` (VA 0x167C76C), store VA 0x169532C: PARTNER's flag += rate, gated on
     this anim ∈ {369,370} ([0x170]−0x171 ≤ 1), frame [0x178] ≤ 41.0, partner flag ≥ 0
     (skipped if < 0), and rewind-target [this+0x4B4]==0.
   - `MFCFOFMCJHE()` (VA 0x1696740), store VA 0x16A19D8: PARTNER's flag += rate, gated on
     this anim == 670 (0x29E), frame ≤ 21.0, partner flag ≥ 0, [this+0x4B4]==0.
     Same method also has a frame-skip: if this flag == 0 and frame == 0 and partner
     flag != 0, sets this frame [0x178] = 21.0 (VA 0x16A1988).
   - `PFGKCDIMIMI()` (VA 0x16A2228), store VA 0x16A3664: SELF flag += 2×rate (s1 =
     rate+rate), no sign guard visible in the ±0xA0 window — this is the path that climbs
     the meter back out of the negative range. (Movement/physics block; also writes
     [this+0x78].)
   - `ELPJOCMFNNG()` (VA 0x17109E0), store VA 0x17114FC: SELF flag += rate, on the path
     that follows a [0x84]×=0.5 decay and random-helper calls; next check is anim == 902
     (0x386).
   - `BCFKNEHCOKI()` (VA 0x183743C), four stores, all SELF flag += rate:
     VA 0x1839DF0 (gated on [0x418]!=0, [0x238]==0, [0xC4]==0.0),
     VA 0x183AE64 (gated on anim == 11),
     VA 0x183B960 (in the block after the [0x418] random-roll handling; following code
       checks anim ∈ {17,18}),
     VA 0x183C608 (following random-helper calls; next check is a static [0x20]==50 and
       anim ∈ {0,10}).
   - `ALOHBDABEEO()` (VA 0x18323DC), store VA 0x1832750: computed update — flag =
     helper(VA 0x1650410)(flag, 1.0, data-float at 0x755ED8) — for certain anims only
     (anim-classification branches; e.g. anim==10 with [0x418]!=0 skips it). The helper
     itself reads the same shared static rate (GOT 0x328CF78). The data float lives at
     VA 0x755000+0xED8, OUTSIDE libil2cpp.so's segments — value not readable from this file.
     Same method also CLAMPS the flag: VA 0x1832684 — if flag > 20.0, flag = 20.0
     (0x41A00000). This is the only upper bound found.

### Clearers / spenders — what takes it to 0 or negative

- `CLMHMJEGOAD()` (VA 0x17E94B0) — SPEND, not clear:
  VA 0x17E995C: sets SELF flag = **−5.0** (0xC0A00000) immediately before `bl FHNBHPNFAPH`
  with anim 1313/1314 (w21 = 0x521/0x522). Entering the grapple spends the meter to −5.
  VA 0x17EA7C8: sets PARTNER flag = **−1.0** (0xBF800000), gated on partner's [0x304] in
  the −128..−111 range (`cmn #0x6F` / `cmn #0x80` range test); then a random roll and
  another `FHNBHPNFAPH` call (anim 511/512, s0=200.0f).
- `CHMKEONANPP(int, float)` (VA 0x1759EF4) — the anim setter. VA 0x175A024: when the NEW
  anim is 0 (idle/reset), flag = 0 — EXCEPT when the OLD anim was one of {10,11,15,16,
  17,18,19} (bitmask 0x3E3 over old−10). Old anims {12,13,14} and everything outside
  10..19 → cleared. So returning to idle normally wipes the finisher state.
- `DLECDCPLPLK()` (VA 0x17810E0) — VA 0x1781148/0x1781154: if [this+0x14] >= 1, clears
  BOTH self and partner ([this+0x28]) flags to 0. (Then does anim 202/203/206 position math.)
- `ELBANEDONKL(KFHLBCLAEBF, int, float)` (VA 0x1783BB4) — VA 0x1784370/0x1784374: at
  method exit, clears BOTH wrestlers' flags to 0 (also zeroes [this+0x4A4], copies
  [x20+0x4B4]). The hold-break / separation path.
- `FBOIBHNNGAO` (VA 0x1781960) — VA 0x1782184/0x1782188: clears BOTH flags to 0 first,
  then (if anim ∉ 510..549) sets both to +5.0 (see setter §1).
- `OHMIAGNJFJC()` (VA 0x17EF9B8) — VA 0x17F2720 and VA 0x17F1FF8: clears SELF flag to 0
  after a `CHMKEONANPP` call, when |[this+0x424]| == 13 (first site) or == 14 (second site).
- No other STR to [0x41C] exists in the class: 24 STR sites total, all accounted for
  above (8 increment sites in 5 methods, 3 direct +5.0 sites, 1 clamp, 1 computed-update,
  2 negative sets, 9 zero-clears across 5 methods — counts overlap because FBOIBHNNGAO
  has both a clear and a +5.0 set). Context dumps: `notes/finisher-work/ctx41c_*.txt`
  (19 files).

### Readers (gate) — for reference

339 LDRs of [.., #0x41C] in KFHLBCLAEBF. Every compared read is against 0.0 (nonzero /
>0 = state on). No nonzero threshold exists in code. Examples: `HEJFBBHEIKK`
VA 0x16952F4 (partner flag >= 0 gate for the increment), `MFCFOFMCJHE`
VA 0x16A1960/0x16A1998 (self/partner != 0 checks), `ALOHBDABEEO` VA 0x1832670
(the 20.0 clamp read).

### Tutorial-string anchor (verified, display only)

"In that state, ANY move you trigger will be your finisher" (literal 8563) +
"— which is especially powerful and cannot be countered." (literal 2576): real uses in
`BCCHLLHPLFH.DOJLAAMPHDO()` (VA 0x15C65B0, file 0x15C25B0) at file 0x15C85FC
(VA 0x15CC5FC, 8563 → entry [x8,#0x28]) and file 0x15C8628 (VA 0x15CC628, 2576 →
entry [x8,#0x30]). The method builds tutorial pages; the finisher text is the page
shown when the page counter at [static,#0x34]==4. The setter is NOT in that method —
`DOJLAAMPHDO` only builds display strings. (Each literal has TWO loads: one in the
method's static-init prologue, one real use; the real uses are the second loads.)

### Unresolved in (e)

- The shared static rate's owning class (GOT 0x328CF78, [TypeInfo+0xB8]+0x18): not
  resolved from file bytes (slot VA 0x3339C20 holds 0x200079EB, no rela entry; checked
  DT_RELA and DT_JMPREL). Its runtime value is also not in the file.
- Data floats at VA 0x755000+ (`ALOHBDABEEO` helper arg 0x755ED8; `IFDAOOGPOOP` constant
  0x7550C74; `BCFKNEHCOKI` random-range floats 0x7550CCC/0x7550DB4; `PLPDFMBBIAE`
  0x7550DB0) live outside libil2cpp.so's segments — values not readable from this file.
- The `ALOHBDABEEO` computed-update helper (VA 0x1650410) was only read at its prologue
  (it takes flag, 1.0, data-float and reads the shared static rate); its exact formula
  (decay / move-toward / clamp) was not fully traced.

---

## (f) Mutual-fall trigger — NOT FOUND (no single confirmed trigger)

Verdict stands as in 1.8.0, now with the candidates traced further:

- **Rewind-break is the leading and only candidate** — the only lift-failure path that
  ends with wrestler(s) on the mat (one in 201/301 at frame −5.0, the other set to anim
  −1; §(d)). But it is **not confirmed as a mutual fall**: the 1.8.0 "both nip up" half
  does **not** verify — **303 appears nowhere** as a pairing/setter target in the whole
  class, no `CHMKEONANPP(303/305/306)` exists, and no direct 201→306 transition was found
  in `DKGFNCAHKIO`'s anim-201 block (which instead runs a get-up-and-move sequence).
  The nip-ups 305/306 are paired from the **anim-656** block in `MFCFOFMCJHE`, not from
  201/301. What anim −1 does for the other wrestler was not traced.
- **Double-grapple 613/217** — present (§(c)5), but move starts, not falls: 613 paired
  via 50/50, 217 via 1-in-2; no fall attached.
- **Double KO** — no code trigger found in the wrestler class; it is a match-end
  condition, not a lift-failure path.
- **1-in-101 branches** — traced, lead to anims 205/203/202/204/206, not a fall.
- If a mutual fall is observed in-game, the rewind-break is where to look first, with
  anim −1's behaviour and the anim-656 block (which pairs both nip-ups 305/306) as the
  two open threads. **Do NOT present the rewind-break as the confirmed answer.**

---

## (g) Sudden Death — FOUND, no grapple/reversal contact

Method: `HDOIEPILGEF.KCOEINFBEOE()` (VA 0x149F124, file 0x149B124, size 0x3374;
full disassembly `notes/finisher-work/KCOEINFBEOE_adis.txt`). `HDOIEPILGEF` is a static
class (all-static fields; [x8,#0x24] int ODPEILPFOHA, [x8,#0x50] float, [x8,#0x54] int,
[x8,#0xB8] int, [x8,#0xCC] int, [x8,#0xDC] int).

- **Trigger logic** (tail, VA 0x14A2298+): counts wrestlers (roster loop, VA 0x14A2140+)
  that are active ([x24,#0x4E0]==1), alive ([x24,#0x38] float OJFHAILMEGA > 0.0),
  unmarked ([x24,#0x514] float IADHJCIMHEM == 0.0), and whose int [x24,#0x508]
  HIEFNJJPKEP is >= the static threshold [x8,#0x24]. If that count (w19, [sp,#0xC]) >= 2
  → Sudden Death path; otherwise Debug.Log something else and return 0. Wrestlers below
  the threshold get [x24,#0x514] = 1.0f (marked). The threshold [x8,#0x24] is set by an
  earlier max-tracking pass in the same method (w19=[x9,#4] vs w10=[x9], b.gt to
  VA 0x14A208C; also clamps [x8,#0x50] to 30.0 and calls `IDELCHKFEFL(w19, w20)`).
  In game terms this is the tie count: ≥2 wrestlers tied at the leading value → Sudden Death.
  (Which exact stat [0x508] is — falls count vs another tally — is NOT pinned by name;
  the structure is: count of wrestlers at/above the leader threshold ≥ 2.)
- **Sudden Death path** (VA 0x14A22E4+): formats the tie count (Int32.ToString), builds a
  message (String.Concat 3-arg), Debug.Logs it, plays clip `DGHEOEDAPFK.GHDCICHMMLC`
  (VA 0x18C7CC8, clip, 1.0, 1.0), rolls `DCNFBOBFCDA.FIIPCPLKKFF(19, 21, 0)`
  (VA 0x164F60C), plays `DGHEOEDAPFK.MILEEOJLJPA` (VA 0x18C728C, 0, roll, 0.2), then sets
  the on-screen label via `HDOIEPILGEF.MKIODAAAOLK("Sudden Death!", s, s)` (VA 0x1482310)
  — this is the real use of the "Sudden Death!" literal (file 0x149E3C8 / VA 0x14A23C8).
  Then if [x8,#0xB8] >= 3: more string work + a virtual call (blr x9, vtable slots
  0x5E8/0x5F0); finally [x8,#0xCC]=5, [x8,#0xDC]=0, branch to shared exit (VA 0x14A1010).
- **Callers: EXACTLY ONE BL in the whole .text to `KCOEINFBEOE`** (BL scan,
  `notes/finisher-work/bl_callers.txt`): from `Scene_Game.Update()` (VA 0x18F0228) at
  file 0x18ECDA0 (VA 0x18F0DA0). No grapple/reversal method calls it.
- **Callees: NO grapple/reversal method among its BL targets** (grep of the full
  disassembly for 0x176982C / 0x1759EF4 / 0x17FD924 / 0x1764124 found nothing). It calls
  only: `HDOIEPILGEF.OPKBGLAEGDB` (VA 0x149CF98, ×2), String.Concat (2-arg VA 0x2660B4C;
  3-arg VA 0x266AE60), GHDCICHMMLC, MILEEOJLJPA, FIIPCPLKKFF, UnityEngine.Debug.Log
  (VA 0x2DDC84C), MKIODAAAOLK, `LHDLLGNLOCP.IDELCHKFEFL` (VA 0x1855CE4),
  Int32.ToString (VA 0x27B808C) and Int32.ToString(string) (VA 0x27B8120).
- **"Most Falls Wins":** real use is a UI LABEL in `Scene_Match_Setup.Update()`
  (VA 0x14A5B8C) at file 0x14A8D94 (VA 0x14ACD94): when the match-type field [x8,#0xCC]==3,
  the literal is stored into a UI element's string field [x8,#0x88] (same pattern for
  type==4 with a different literal at GOT 0x328E8A8). Not a rule check — a setup-screen label.
- **CONCLUSION (g):** Sudden Death is match-flow/end-of-match code, run once per frame
  from `Scene_Game.Update`. It has **NO direct contact with the four grapple/reversal
  methods in either direction** (none call it, it calls none of them). The label is set
  via MKIODAAAOLK.

---

## New in 1.8.1 — field `BJBIJFHBJPI`, float [wrestler+0x49C], ordinal 232 — RESOLVED (role identified)

What the code shows, in its own terms (no purpose guessed): it is a **cached separation**,
written by helper VA 0x1650208 and read as a proximity gate. Helper 0x1650208 (VA; file
0x164C208) takes two 2D points (s0,s1) and (s2,s3) and returns max(|s0−s2|, |s1−s3|) —
the max-norm (Chebyshev) separation, NOT Euclidean distance. Its inputs are always
[wrestler+0x48]/[wrestler+0x50] position pairs (or a computed target point in
[0x4CC]/[0x4D0] or [0x140]/[0x148]).

- **WRITERS** (4 STR sites, all `str s0,[..,#0x49C]` right after `bl 0x1650208`):
  - `PLPDFMBBIAE(float, float, float, int, float, float)` (method VA 0x1795868),
    store VA 0x1796558 (file 0x1792558): separation this ↔ x22 (partner/opponent),
    skipped when the anim id in [sp,#0x30] ∈ {403,404,405} (0x193..0x195).
  - `IFDAOOGPOOP()` (method VA 0x17B6E10), store VA 0x17B8E34 (file 0x17B4E34):
    separation this ↔ computed target point ([0x4CC]/[0x4D0], derived from partner's
    [0x78] and [0x33C]×7.5); then [this+0x8C] = 0.2f.
    Store VA 0x17B9498 (file 0x17B5498): separation this ↔ partner ([0x28]),
    after `FHNBHPNFAPH` calls with anims 410 (0x19A) / 450 (0x1C2).
  - `OEPFLIMKGED(KFHLBCLAEBF, float, float, float, int, int, float, float)` (method
    VA 0x17EC010), store VA 0x17EC150 (file 0x17E8150): separation x20 ↔ x19, written
    into the OTHER wrestler's field [x20,#0x49C], gated on [x20+0x178] (frame) == 1000.0f.
    Immediately after, the same helper measures x20 ↔ x20's own target [0x140]/[0x148]
    and compares it to 1.0 (a "reached target" check).
- **READERS** (7 sites):
  - `PLPDFMBBIAE`, VA 0x1796974 (file 0x1792974) and VA 0x1796F9C (file 0x1792F9C):
    if [0x49C] > midpoint([this+0x33C],[x22+0x33C]) × 12.0, skip the following block
    (gated on arg [sp,#0x44] ∈ {5,6}); VA 0x1796D80 (file 0x1792D80): same test with
    × 15.0 (gated on [sp,#0x44]==5). The following block can call `FHNBHPNFAPH` with
    anim 427 (0x1AB) and s0=150.0f.
  - `DDPABEIBFGB(KFHLBCLAEBF, float)` (method VA 0x17EDB74), VA 0x17EDCB0 (file
    0x17E9CB0): if [0x49C] <= 1.0, skip; else (VA 0x17EDCD0, address taken
    x21 = x19+0x49C) compute the fresh separation and require fresh > 2 × stored, else
    skip — i.e. the stored value is the previous separation and the branch fires only
    when separation has more than doubled.
  - `IFDAOOGPOOP`, VA 0x17B9040 (file 0x17B5040): fresh separation this ↔ target point,
    compared against stored [0x49C] × a data constant (float at VA 0x7550C74, outside
    libil2cpp.so — value not readable from this file); if fresh <= stored × const, skip.
  - `PLPDFMBBIAE`, VA 0x1797248 (file 0x1793248): address taken (add x0,x19,#0x49C) and
    passed by ref to the boxing helper (VA 0x27CD5A0) — the field value is boxed into
    a params array (not a gameplay gate).
- **Placement:** immediately before the sync-block fields (rewind target AKKCBDILHNL
  float 0x4B4; CKIJFACIBAA int 0x4B8; NGPLNNHHPDI int 0x4BC; KPJOIJLNOPG float 0x4C0) —
  consistent with a per-frame cached value used by the grapple-proximity logic.
  Context dumps: `notes/finisher-work/ctx49c_*.txt` (11 files).
- **It does NOT participate in rewind/sync** (zero accesses in any rewind/sync method).

---

## Two brief-flagged methods — RESOLVED (not counter paths)

- **`FANOPONNLJC`** — partner-matching method, NOT a second counter path.
  `void (Wrestler)`, map VA 0x01813884, true entry FILE 0x180F884. Raw disassembly:
  `notes/fanop_adis.txt`. Takes (this, partner). Guards: [this+0x4C]==[partner+0x4C] and
  [this+0x54]==[partner+0x54] (same position), [this+0x300]==[partner+0x300] (same
  platform), `CFPAGOPGHCB([this+0x10])==0`. Scans the roster (W21 = 1,2,3...) for the best
  matching wrestler: initial best distance 11.0f (`fmov s8,#11.0` @0x180F9A8), threshold
  90.0f (`mov w27,#0x42b40000` @0x180F9B0). Same 11.0/90.0 constants as DCHAGNHCIJN.
  Calls `FHNBHPNFAPH` (pairing, VA 0x0176982C) @ file 0x180FF00 and `Debug.Log`
  (VA 0x02DDC84C) twice (@0x180FE3C, 0x180FEE8). Called only by `NGPOGIFCKGK`. Likely the
  pairing flow for a different context (double-grapple / test-of-strength / clinch pairing).
- **`ELBANEDONKL`** — perform-move variant, NOT a gate. `void (Wrestler, int, float = -1)`,
  map VA 0x01783BB4, true entry FILE 0x177FBB4. Raw disassembly: `notes/elban_adis.txt`.
  Takes (this, partner, int, float=-1). Calls `FIIPCPLKKFF` (VA 0x0164F60C) twice,
  `IBINGGLOJAH` (50/50, VA 0x0164F7FC) once, and the audio method
  `DGHEOEDAPFK.OFPKMMEACDP` (VA 0x018C5C68) once. A move-trigger/perform variant
  (random rolls + sound), same family as `FHNBHPNFAPH` but with the (partner, int,
  float=-1) signature. It is also a rewind-target writer (§(d)): on a successful lift
  roll it sets `[this,#0x4B4]` = its float arg and clears both `[0x41C]`; 70 call sites,
  almost always sequential pairs (N, X) then (M, −1.0) — the second sets a −1.0 break
  target if the first roll failed.

---

## Summary table

| Item | Verdict |
|---|---|
| (a) Blend driver | **UNCHANGED** — every constant matches 1.8.0 (1.5→0.5 weight, 1/(rate*2) decay, 0.034/0.04/0.035 framerate numbers, duration formula, layers 0–3, CrossFade args, Play fallback, 200f watchdog, anims 50/54/55). Method is `DCHAGNHCIJN` (VA 0x180FA68). GJGFOKOEANG value 1f by structure, not directly verified from file. |
| (b) Counter gate | **STRUCTURE VERIFIED, num2 NOT FOUND, ×0.9 ABSENT** — guards, 10.0f distance, 90.0 facing, 21.0 rewind, Plancha 282, Hurricanrana 280 all match 1.8.0. The `150 − agility` base, the (0, RoundToInt(num2)) roll, and the agility read could not be located in the gate or its caller. 0.9f literal appears 0 times in the whole wrestler class — the difficulty ×0.9 scaling is gone from the gate; replacement not found. |
| (c) Parry/counter tables | **CHANGED** — mapping moved gate → `LFBDOGBCBDL` and re-cut: 8 anims 10→−1, 1082 and 1105 dropped to no-counter, 1104 10→−3, NEW 50/50 parry (10/13) for 9 anims. Parry resolve (49–52) UNCHANGED. 650/361/362 UNCHANGED. Direct counters −2/−3/−4/−1 UNCHANGED; −5 roll 0 no longer fires; NEW trailing tables after −5. Hold dispatch: CHAIN 2 negatives = 1.8.0 exactly; CHAIN 1 differs (+1→263, −1→275, −2 frame 38, −8→370, new +3/+4); NEW tables R1/R2/R3. Double-grapple UNCHANGED. |
| (d) Tug-of-war / rewind | **MOSTLY CONFIRMED, 4 changes** — Vertebreaker 1-in-7 identical; rewind targets 21.0 / 28–35 confirmed; sync block confirmed with changes: rewind `2 × static[0x18]` (not literal 2.0), facing 91.0 (not 90), break frame −5.0, third-participant range [600,650) (not 550–599); momentum-push bound 11.0 at verified site (was < 14). Mode-1 odds carry the k==1.0 caveat (k unrecoverable). |
| (e) Finisher setter | **FOUND** — the flag is a signed per-frame meter (clamped 20.0), not a boolean. Set to +5.0 at grapple resolution (`FBOIBHNNGAO`, both wrestlers, anim ∉ 510–549) and by `BJAHCNLIELK` (partner); climbs by +rate/frame in 6 paths; spent to −5.0 on entering a grapple (`CLMHMJEGOAD`); cleared to 0 by idle-reset, separation, and other paths. The shared static rate's value is not recoverable from the file. |
| (f) Mutual fall | **NOT FOUND** — no single confirmed trigger. Rewind-break is the leading and only candidate but is NOT confirmed (303 appears nowhere; 305/306 pair from the anim-656 block, not 201/301; anim −1 untraced). |
| (g) Sudden Death | **FOUND, no grapple contact** — `HDOIEPILGEF.KCOEINFBEOE` (VA 0x149F124): ≥2 wrestlers tied at the leading value → Sudden Death path (label via MKIODAAAOLK). Single caller `Scene_Game.Update`; calls no grapple/reversal method. "Most Falls Wins" is a setup-screen label, not a rule check. |
| New field BJBIJFHBJPI [0x49C] | **RESOLVED** — cached Chebyshev separation (max(|dx|,|dz|)) used as a grapple-proximity gate; not in rewind/sync. |

## Unresolved / honest gaps (carried)

- (b) num2 base + multipliers + main roll threshold: not located (see §(b)).
- (b) difficulty ×0.9 replacement (if any): not found.
- (c) CHAIN 2 positive leaves: reachability unconfirmed (likely dead — only entry is a
  dead fallthrough). Needs a branch-target grep over the gate.
- (c) R2's 347 leaf frame and the gate-switch thresholds for anims 453/607/652: static
  floats ~3006–3020, not literal frame numbers; runtime meaning unresolved.
- (c) Post-chain leaves 319/324 and 341: double-fire question unresolved.
- (c) Gate-switch tails for anims 241, 243, 247, 252, 275, 276, 294: anim set confirmed,
  individual thresholds not re-verified (earlier script output lost with /tmp).
- (c) Anims 403–1049 outside the listed 50/50 sets: entry class value not fully traced.
- (d) k (mode-1 random scale) and static[0x18] (per-frame factor): runtime statics,
  not recoverable from file bytes.
- (d) Per-site momentum-push bounds (only anim 647's 11.0 read directly), anim 202–206
  identities, anim −1 behaviour, fields [0x424]/[0x428], `NIIEGJGDAAM` third target source.
- (e) Shared static rate value + owning class; data floats at VA 0x755000+;
  `ALOHBDABEEO` helper formula (decay / move-toward / clamp) not fully traced.
- (f) Mutual fall: no confirmed trigger (see §(f)).
- (g) Which exact stat the tie-count field [x24,#0x508] is (falls count vs another tally)
  is not pinned by name.

## Sources

- `notes/PROGRESS4.md` — (a) blend driver (numbers; method name corrected in this report).
- `notes/PROGRESS5.md` — (b) counter gate.
- `notes/PROGRESS6.md` — FANOPONNLJC / ELBANEDONKL.
- `notes/PROGRESS7.md` + `notes/rewind-mutualfall.md` — (d) tug-of-war/rewind + (f) mutual fall.
- `notes/parry-tables.md` — (c) parry/counter tables.
- `notes/finisher-suddendeath-newfield.md` + `notes/finisher-work/` — (e) finisher setter,
  (g) Sudden Death, new field BJBIJFHBJPI.
- Raw disassembly: `notes/driver_MOFHNCCJINK_adis.txt`, `notes/gate_adis.txt`,
  `notes/holdcaller_adis.txt`, `notes/fanop_adis.txt`, `notes/elban_adis.txt`,
  `notes/rewind_*.txt`, `notes/finisher-work/KCOEINFBEOE_adis.txt`.
- ISIL extracts: `notes/driver_DCHAGNHCIJN.txt`, `notes/gate_ADNFNNMKIBJ.txt`,
  `notes/hold_KJCPCNJPOMI.txt`, `notes/FANOPONNLJC.txt`, `notes/ELBANEDONKL.txt`,
  `notes/MOFHNCCJINK.txt`, `notes/AKEDLANAKCM.txt`.
- 1.8.0 reference: `notes/ref-180.md`, `~/workspace/mdickie-newest-pull/REPORT.md` §2–§5,
  §8–§9, `~/workspace/mdickie-181-dump/DUMP-REPORT.md` + `method_map.csv`.
