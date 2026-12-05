# Parry / counter tables — Wrestling Empire 1.8.1 vs 1.8.0

Workdir `~/workspace/mdickie-181-native/`. Binary: `libil2cpp.so` (Unity 6000.3.25f1).
All addresses below are FILE offsets unless marked VA. VA = file offset + 0x4000.
Move ids are the immediates set in `w2` immediately before a call to the pairing/perform-move
function FHNBHPNFAPH (VA 0x176982C, file 0x176582C); frame is the `s0` float at the call.

## Where the tables live (corrections to the task brief)

- The **incoming-class mapping (1000–1131) is NOT in the counter gate**. It lives in
  **LFBDOGBCBDL** (VA 0x1821F38, file 0x181DF38, size 0x1318) — the counter-resolution
  method. The gate ADNFNNMKIBJ (VA 0x17FD924, file 0x17F9924) contains a DIFFERENT
  switch: it reads the PARTNER's current anim (211–347, 400/403, 453, 606/607, 618, 652,
  1301/1312) + frame and yields w25 ∈ {0, 1, 69, −2, −1} — a reversal-window check on the
  partner's current move, not the 1000–1131 incoming classes.
- The **parry resolve (anim 209, frames 49–52)** lives in **DKGFNCAHKIO**
  (VA 0x1778130, file 0x1774130), file 0x1777DC0–0x17782A0.
  Parry entry: FHN(209, frame 7.0) — LFBDOGBCBDL file 0x181E678; also MFCFOFMCJHE
  file 0x169A978 (conditional, skill-gated).
- The **hold dispatch is NOT in KJCPCNJPOMI**: that method has ZERO FHN and ZERO
  CHMKEONANPP calls (verified by BL histogram). It is a per-frame movement/position
  helper. The hold table lives in the gate's CHAIN 1 / CHAIN 2 (below).
- Double-grapple (613/217) lives in LFBDOGBCBDL, file 0x181E598–0x181E650.

## 1. Incoming-class mapping — CHANGED

LFBDOGBCBDL switch on the attacker's anim `w8 = [x20+0x170]` → class `w9/w23`.
Entry guards: distance < 10, same-platform check, defender `[x19+0x47c] == 1`,
`[x20+0x4e0] != 3`, pairing check `[x19+0x480] == [x20+0x10]`. Class 10/13 is
assigned by a 50/50 roll (RND(0,1)) for the anims marked †.

| Class | 1.8.0 anims | 1.8.1 anims | Change |
|---|---|---|---|
| 10 | 1000–1029, 1070–1071, 1083, 1102, 1103, 1105–1107, 1121 | 1000–1029 | **1070, 1071, 1083, 1102, 1103, 1106, 1107, 1121 REMOVED from 10 (now −1, see below); 1105 REMOVED (now class 0 = no counter); 1104 REMOVED (now −3)** |
| 13 | 1030–1049 | 1030–1049 | UNCHANGED |
| 5 | 1050–1059, 1114, 1115, 1131 | 1050–1059, 1114, 1115, 1131 | UNCHANGED |
| 7 | 1060–1069, 1113, 1120 | 1060–1069, 1113, 1120 | UNCHANGED |
| 10/13 † | — (did not exist) | 200, 400–402, 1090, 1091, 1101, 1129, 1193, 1301, 1312 | **NEW: these anims now 50/50 parry class 10 or 13** |
| −1 | 1082 | 1070, 1071, 1083, 1102, 1103, 1106, 1107, 1121 | **1082 REMOVED from −1 (now class 0 = no counter); the eight ex-class-10 anims are now −1** |
| −2 | 1089 | 1089 | UNCHANGED (still gated on defender skill 9 or 12, file 0x181E858) |
| −3 | 999, 1104, 1111, 1112, 1116–1118, 1123 | 999, 1104, 1111, 1112, 1116–1118, 1123 | UNCHANGED as a set — but 1104 is NEW here (was class 10) |
| −4 | 1108, 1109, 1119 | 1108, 1109, 1119 | UNCHANGED |
| −5 | 1125 | 1125 | UNCHANGED |

Evidence (file offsets in LFBDOGBCBDL): class-10 bitmask 0x181E394–0x181E3B8
(anims 1083, 1102, 1103, 1104, 1106, 1107, 1121 → 10 in the FIRST switch) is
overwritten by the SECOND switch: 0x181E204 `csinv w9,w9,wzr,ne` at file
0x181F204–0x181F214 sets −1 for every anim reaching it except 1082 (keeps prior
value 0) and 1089 (−2). 1104 → −3 via the 0x181E4B8 bitmask (0x181) at file
0x181E4B8–0x181E4D8. 1105 → 0 (bit 22 not in the 1083-bitmask, bit 1 not in the
1104-bitmask). 50/50 block at file 0x181E438–0x181E46C (RND(0,1) → 13 if 0 else 10),
reached for anims 200 (0x181E33C), 400–402 (0x181E3F0), 1090/1091 (0x181E3F8),
1101/1129 (0x181E428–0x181E434), 1193/1301/1312 (0x181E40C–0x181E41C).
Parry frames set after entry: class 10 → 49.0f (file 0x181E724), class 13 → 50.0f
(file 0x181EBFC), class 5 → 51.0f (file 0x181EC34), class 7 → 52.0f (file 0x181E6D0).

Caveat: anims 403–1049 other than the listed 50/50 ones fall through the switch
with the class variable holding its entry value; the entry value was not fully
traced (it is `[x20+0x10]`, the attacker's roster index, at the last write before
the switch — the caller presumably only invokes this method for listed anims).
The listed sets above are the explicitly-handled arms and are verified.

## 2. Extra gate branches (650 / 361 / 362) — UNCHANGED (structure note)

LFBDOGBCBDL, after the parry frame is set:
- Class 10 or 13 + strength roll > 50 → FHN(650 Targeted Punch, frame = roll float),
  file 0x181E780–0x181E790.
- Class 10 + agility roll > 50 → FHN(361 Duck Right Hand, frame 7), file 0x181E7D4–0x181E7E4.
- Class 13 + agility roll > 50 → FHN(362 Duck Left Hand, frame 7), file 0x181E82C–0x181E83C.
Structural note: in 1.8.0 the 650 fired INSTEAD of the parry; in 1.8.1 FHN(209, frame 7)
fires first (file 0x181E678) and the 650/361/362 FHN then overrides it — net effect
identical (last perform-move wins).

## 3. Parry resolve (anim 209, DKGFNCAHKIO file 0x1777DC0–0x17782A0) — UNCHANGED

Guard: parry frame ≥ 7.0 (file 0x1777DC0). Roll A = RND(−12,12) → moveFront index
(if roll A ≤ 0 → whiff path file 0x1777D0D0: CHM anim, frame −5.0, then opponent CHM
frame −15.0). Class = frame stored at `[x19+0x198]+0x20` (49/50/51/52). Final call:
FHN(x19, [x19+0x28], w22, float(w21)) at file 0x17781FC.

- Class 49 (frame 49.0), roll B = RND(0,8): 0 → 210 Irish Whip (frame RND(0,7));
  1 → 268 Arm Bar; 2 → 269 Hammerlock; 3 → 50/50 208 Trade Blows / 650 Targeted Punch;
  4 + agility > 50 → 651 Vertebreaker; else moveFront[roll A]. (File 0x1777E68–0x1777F68.)
- Class 50 (frame 50.0), roll = RND(1,6): 1 → 273 Hip Toss; 2 → 299 Arm Drag;
  3 → 208 Trade Blows; + agility > 70 → 670 Taste Of Danger (frame RND(23,27));
  else moveFront[roll A]. (File 0x1777F90–0x1778038.)
- Class 51 (frame 51.0), roll = RND(0,6): 0 → 604 Dragon Screw (frame 14);
  1 + agility ≥ 70 → 604 Dragon Screw (frame 14); 2 → RND(246,250);
  else moveFront[roll A]. (File 0x17778060–0x177781C0; RND(246,250) at 0x177781AC.)
- Class 52 (frame 52.0): agility roll > 70 → roles flip, ATTACKER does 603 Enziguri
  on defender (frame 14), FHN([x19+0x28], x19, 603, 14) at file 0x17778264–0x1778278.

No FHN site anywhere in .text has w2 = 268, 604, 651 or 670 as an immediate — those
moves are reached only through this resolve (w22 computed), which is why a naive
immediate scan misses them. Verified by the resolve's own immediates above.

## 4. Direct counters (LFBDOGBCBDL) — mostly UNCHANGED, two changes

All leaves are FHN(x19, x20, move, frame) — the defender performs on the attacker.
Rolls are stored to `[x20+0x3c]` and re-checked per leaf.

- −2 (roll RND(1,6), file 0x181E890): 1 → 450 (frame −6); 2 → 452 (frame −6);
  3 → 453 (frame −6); 4 → 460 (frame −6); 5 → RND(461,463) (frame 6);
  6 → 465 Powerbomb (frame 6). UNCHANGED (1.8.0 frames for 452/453/460 were
  unspecified; here they inherit −6.0 from the 450 leaf's `fmov s0,#-6`).
- −3 (roll RND(0,5), file 0x181E9B8): ≤1 → RND(215,216) (frame RND(52,67));
  2 → RND(251,252) (frame RND(17,24)); 3 → 263 Spear (frame 13);
  4 → 274 Crucifix Powerbomb (frame 52.0); 5 → RND(605,608) (frame 31). UNCHANGED.
- −4 (roll RND(0,2), file 0x181EB1C): ≤1 → 260 DDT (frame RND(15,21));
  2 → 286 Jumping Facebuster (frame RND(13,18)). UNCHANGED.
- −1 (roll RND(0,3), file 0x181ED0C): 0 → 455 Standing Ankle Lock (frame 31);
  1 → 464 STF (frame 14); 2 → RND(471,473) (frame 16);
  3 → 356 Rolling Knee Bar (frame 40.0). UNCHANGED.
- −5 (roll RND(0,5), file 0x181EE18): 1 → 50/50 311 German Suplex / 332 Release
  German Suplex (frame 14); 2 → 315 Back Suplex (frame 17); 3 → 330 Rear Choke
  (frame 14); 4 → 322 Sitting Roll Up (frame 7); 5 → 318 Russian Legsweep (frame 23).
  **CHANGE: roll 0 now does NOTHING** (1.8.0: roll ≤1 → 311/332, so roll 0 also fired).
  **NEW content after the −5 table** (sequential fallthrough, file 0x181EEF8–0x181F03C):
  RND(0,2) ≤ 1 → 50/50 336/337 (frame 14); [x20+0x3c] == 2 → 327 (frame 15);
  then RND(1,4): 1 → 322 (frame 7); 2 → 50/50 325/338 (frame 19);
  3 → 318 (frame 23); 4 → 328 (frame 26). These extra leaves fire after the −5
  pick in the same call (the RND(1,4) leaf always fires and is the last FHN, so it
  is the one that takes effect when this path runs).

## 5. Double-grapple — UNCHANGED

LFBDOGBCBDL file 0x181E598–0x181E650: both wrestlers in anim 200, neither has
momentum (`[x+0x41c] == 0`), RND(0,2) < 1 → log string call, then RND(0,1):
0 → FHN(613 Clinch, frame 7) via file 0x181F220; 1 → FHN(217 Test Of Strength,
frame 7) via file 0x181E640. Same moves/frames as 1.8.0.

## 6. Gate switch (ADNFNNMKIBJ) — the 211–652 reversal windows

The gate reads the PARTNER's anim `w8 = [partner+0x170]` and frame `s0 =
[partner+0x178]` and yields w25. Anim set compared (file 0x17F9B40–0x17F9D00 and
cold region 0x17FC78C–0x17FCB34): 211, 212, 215, 228, 229, 235, 236, 240, 241, 243,
247, 252, 253, 257, 271–276, 280, 281, 288, 294, 295, 298, 310, 311, 315, 323, 326,
332, 341, 342, 344, 346, 347, 400, 401, 402, 403, 453, 606, 607, 618, 652, 1301, 1312.
Tail semantics (verified per tail shape): 2-constant tails → w25 = 69 iff frame ≥ lo
(hi is a dead guard), or w25 = 1 iff frame ≥ lo (215: ≥70; 311/332: ≥25);
3-constant tails → w25 = 69 in a window, −2 above the high bound (229, 236);
`csinc` tails → w25 = 1 iff frame < lo (453, 618, 652); `csinv` tails → w25 = −1
iff frame < lo (315, 344). Float thresholds seen (lo/hi): 215: 70/77; 211: 40/48;
212: 97/109; 236: 25/33 (+35/34); 229: 34/42 (+44/43); 235: 31/36; 241: 127/134;
243: 135/138; 247: 37/47; 272: 33/43; 288: 46/55; 274: 83/89; 344: 36/42;
326: 43/50; 342: 53/58; 315: 37; 618: 41/55; 652: 50/59; 295: 38/46; 281: 38/44;
311/332: 25/31; 253/257: 18/25, 20/25; 273: 17/19/24/20; 453: 32/28 (statics);
271: 47/52. Anims 453/607/652 use static-float thresholds ~3006–3020
(VAs 0x755B1C, 0x755D58, 0x755DC8, 0x756148) — not literal small frame numbers;
their runtime meaning is unresolved.
This switch has NO overlap with 1.8.0's 1000–1131 incoming classes — it is a
separate check (reversal windows on the partner's current move). The 1000–1131
mapping moved to LFBDOGBCBDL (§1); the gate no longer contains any 1000–1131
comparison (verified by grep: no cmp against 999–1131 immediates in the gate).

## 7. Gate dispatch chains (= the hold dispatch) — CHANGED in places

w25 dispatch at file 0x17F9D00: −2 → file 0x17F9DF8; 69 → file 0x17F9DAC;
1 → file 0x17F9D18; 0/−1 → file 0x17FB0AC (R1/R2/R3 regions). `[x20+0x3c]` is the
roll. Positive rolls = this wrestler (x20) performs; negative = defender (x19).

- w25 == −2 chain (file 0x17F9DF8): flag `[x20+0x3c]` ≥ 1 → RND(1,2): 1 → 280
  Hurricanrana (frame 31, x20); 2 → 282 Plancha (frame RND(20,27), x20).
  Flag < 1 → −RND(1,3): −1 → 215/216 (frame RND(52,68), x19);
  −2 → 274 Crucifix Powerbomb (frame 45, x19); −3 → RND(605,608) (frame 31, x19).
- w25 == 1 → CHAIN 1 (file 0x17FA1C8): roll RND(1,4) or −RND(1,8):
  +4 → 290 (frame 7); +3 → 283/284 (frame 14); +2 → 261/262 (frame 19);
  +1 → 263 Spear (frame 13); −1 → 275 (frame 18); −2 → 215/216 (frame 38);
  −3 → 235 Northern Lights (frame 23); −4 → 240/241/242/243 (frame 34);
  −5 → 260 DDT (frame 21); −6 → 272 Gutwrench (frame 24);
  −7 → 286 Jumping Facebuster (frame 18); −8 → 370 (frame 42);
  −9 → 652/653/655 via 3-pick (frame 20).
  vs 1.8.0 hold: +1 is 263 (not 280/35), −1 is 275 (not 214), −2 is 215/216
  frame 38 (not 45/68), −8 is 370 (not 605–607); +4 → 290 and +3 → 283/284 are new.
- w25 == 69 → CHAIN 2 (file 0x17FA898 / 0x17FB14): roll −RND(1,9):
  −1 → 214 Piledriver (frame RND(52,64), x19); −2 → 215/216 (frame 50/50(45,68), x19);
  −3 → 235 (23); −4 → 240–243 (34); −5 → 260 (21); −6 → 272 (24); −7 → 286 (18);
  −8 → RND(605,607) (24); −9 → 652/653/655 via 3-pick (20).
  **CHAIN 2's negative leaves match 1.8.0's hold table EXACTLY.** Its positive
  leaves (+4 → 370 (42), +3 → 283/284 (14), +2 → 261/262 (19), +1 → 280 (35))
  are reachable only via the header at file 0x17FA898, whose only known entry is
  the dead fallthrough of the w25==69 path (the −RND(1,9) is always < 1) — likely
  dead code; needs a final branch-target grep to confirm no other entry exists.
- R1 (entered iff w25 == −1; file 0x17FB0F4): roll RND(1,1)=1 if flag ≥ 1 else
  −RND(1,3): +1 → 336/337 (frame 14, x20); −1 → 274 (frame 61, x19);
  −2 → 327 (frame 15, x19); −3 → 336/337 (frame 14, x19). NEW table (no 1.8.0
  equivalent in the reference).
- R2 (file 0x17FB3DC; entered iff w25 == 69 or w25 == −1, facing ≤ 90° both):
  roll RND(1,1) if flag ≥ 1 else −RND(1,9): +1 → 245 (frame 12, x20);
  −1 → 311 German Suplex (frame RND(18,23), x19); −2 → 312 (frame 21, x19);
  −3 → 315 Back Suplex (frame RND(17,31), x19); −4 → 322 Sitting Roll Up
  (frame RND(7,14), x19); −5 → 211 (frame 45, x19); −6 → 342 (frame 46, x19);
  −7 → 344 (frame 36, x19); −8 → 347 (frame = static @VA 0x7560D8, file value
  3007.0 — runtime meaning unresolved, x19); −9 → 651 Vertebreaker
  (frame RND(30,37), x19). Resembles 1.8.0's −5 table but heavily changed:
  332/330/318 gone; 245, 312, 211, 342, 344, 347, 651 new; 311 frame now random
  18–23 (was fixed 14), 315 frame random 17–31 (was 17), 322 frame random 7–14 (was 7).
- R3 (file 0x17FBCC8; entered iff w25 == 1 or w25 == −2): +4 → 298 (frame 19, x20);
  +3 → 323 (frame 31, x20); +2 → 314 (frame 22, x20); +1 → 331 (frame 14, x20);
  −2 → RND(222,228) (frame RND(33,54), x19); −3 → 253 (frame 16, x19);
  −4 → 50/50 257/647 (frame 12, x19); −5 → 273 Hip Toss (frame 11, x19);
  −6 → 245 (frame 12, x19); −7 → 256 (frame 35, x19). NEW table.
- Post-chain leaves (file 0x17FC42C / 0x17FC78C): 50/50 319/324 (frame 21, x20)
  guarded by cmp w0,#1 at 0x17FC414; 341 (frame 46, x19) guarded by cmn w0,#1 at
  0x17FC4B8. UNRESOLVED whether these can double-fire after a chain leaf — the
  chains fall through into these regions and the exact gating needs a final trace.
- Gate tail (file 0x17FC4C0–0x17FC788) is NOT the double-grapple: it is the pairing
  check (`[x20+0x47c]` vs `[x19+0x10]`) + RND(3,4) + a record/log call + RND(14,20)
  + momentum transfers (`[x+0xc8]` 0.5× exchanges). No FHN(613/217/650/361/362) in
  the gate at all.

## Summary of changes vs 1.8.0

1. Incoming-class mapping moved from the gate to LFBDOGBCBDL and was re-cut:
   1070/1071/1083/1102/1103/1106/1107/1121 moved from parry class 10 to direct −1;
   1082 dropped from −1 (now no counter); 1104 moved from class 10 to −3;
   1105 dropped entirely (now no counter); NEW 50/50 parry (10/13) for anims 200,
   400–402, 1090, 1091, 1101, 1129, 1193, 1301, 1312.
2. Parry resolve tables (49/50/51/52) UNCHANGED in move mapping and frames.
3. Extra gate branches (650/361/362) UNCHANGED in moves/frames; parry entry now
   fires first and is overridden (same net effect).
4. Direct counters −2/−3/−4/−1 UNCHANGED; −5 roll 0 no longer fires (was ≤1 → 311/332);
   NEW trailing tables after −5 (336/337, 327, 322, 325/338, 318, 328).
5. Hold dispatch (gate chains): CHAIN 2 negatives = 1.8.0 hold exactly; CHAIN 1
   differs (+1 → 263, −1 → 275, −2 frame 38, −8 → 370, new +3/+4); NEW tables
   R1, R2 (reworked −5-like), R3.
6. Double-grapple UNCHANGED (613/217, frames 7).
7. Removed from the gate: all 1000–1131 comparisons and all 613/217/650/361/362
   perform-move calls (they live in LFBDOGBCBDL now).

## NOT FOUND / unresolved

- No FHN immediate for moves 268, 604, 651, 670 exists anywhere in .text (full-text
  Capstone scan, 368 FHN sites) — those moves are reached only via the parry
  resolve's computed w22. The resolve itself is fully decoded (§3).
- CHAIN 2 positive leaves: reachability unconfirmed (likely dead — only entry is a
  dead fallthrough). Needs a branch-target grep over the gate.
- R2's 347 leaf frame: static float @VA 0x7560D8, file value 3007.0; gate-switch
  thresholds for anims 453/607/652 are static floats ~3006–3020 — these are not
  literal frame numbers; runtime meaning unresolved.
- Post-chain leaves 319/324 and 341: double-fire question unresolved.
- Class 9 appears as a dispatch arm after the parry entry (file 0x181E688–0x181E69C)
  but no switch arm assigns class 9 — apparently dead.
- The gate's per-anim w25 outcome table is decoded at tail-shape level (§6); a few
  tails in the ≥240 cold region (241, 243, 247, 252, 275, 276, 294) were captured
  by an earlier script whose output was lost with /tmp — the anim set is confirmed
  by re-grep, the individual thresholds for those six are not re-verified here.
