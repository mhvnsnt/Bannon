# MDickie animation + blending — what Bannon takes from Wrestling Empire

**Lane 4, unlock-2k26 program (2026-12-05).** This doc carries over the analysis
already in hand — it does NOT re-do it. Every number below was verified this lane
against the files in the repos (see §8 for what was re-checked and how).

**Sources carried over:**

| Source | Where it lives | What it is |
|---|---|---|
| 1.8.0 full C# decompile (Steam Mono) | Bannon `docs/godwithin-sources/we-devilwithin/sources/we-decompile/decompiled/Assembly-CSharp/` (43 of 88 files; the other 43 recovered this lane — see §7) | ilspycmd 8.2, pulled 2026-10-23, full depot 517 MB. Wrestler class `DFOGOCNBECG` (93,059 lines). |
| 1.8.0 mechanism report | Bannon `docs/mdickie/newest-pull-report.md` (331 lines) | Blend driver, gate, tables, finisher-state, tug-of-war, §9 corrections. |
| 1.8.1 native analysis | Bannon `docs/mdickie-181-native/NATIVE-REPORT.md` (796 lines) + `notes/parry-tables.md`, `notes/rewind-mutualfall.md`, `notes/finisher-suddendeath-newfield.md` | ARM64 disassembly of `libil2cpp.so` (55,050,088 bytes, Unity 6000.3.25f1, metadata v39) from the verified 1.8.1 XAPK. No number comes from the Cpp2IL dump alone. |
| 1.8.1 dump (names/addresses only) | WWE-2k-repo `docs/mdickie-181-dump/DUMP-REPORT.md` + `method_map.csv` | Cpp2IL 2022.1.0-pre-release.21: 62,358 methods, wrestler class `KFHLBCLAEBF` (381 methods / 275 fields). |
| 1.8.0 Steam DLL (this lane) | WWE-2k-repo `docs/mdickie-180-dll/Assembly-CSharp.dll` | Pulled 2026-12-05 with the saved Steam login. **Version 1.8.0, NOT 1.8.1** (see §7). |
| Machine-readable tables | `docs/mdickie-181-counter-tables.json` + `docs/mdickie-181-move-names.json` (this PR) | 1.8.1 counter tables; 61 clip lengths + 397 move names extracted from the 1.8.0 DLL. |

**Headline: there is NO 1.8.1 Mono DLL to diff.** The Steam build is 1.8.0
(manifest 2026-10-20). The 1.8.1 numbers in this doc come from the native ARM64
analysis, not from a DLL diff. The `steam-we-181-watch` cron stays on: if a future
Steam build is 1.8.1, a diff lane can use it. Do not block on it.

## 1. The blend driver — the one thing to copy first

**Short version: the game logic switches anim ids hard and instantly; the VISUAL
blend is a computed, phase-matched Unity `Animator.CrossFade` that runs every frame
for every wrestler in one central driver. There is no per-transition authored blend.
Build the Bannon equivalent as hard logic switch + computed crossfade in the
animation driver, NOT authored per-transition blends.**

- 1.8.0: `DFOGOCNBECG.FEACEIIIAHK()` (`DFOGOCNBECG.cs:33133-33300`), called once
  per frame from `BBICLKGGIGB()` at L50219. Layers 0–3 (layer 0 = base/full-body;
  layers 1–3 inherit when unset).
- 1.8.1: `KFHLBCLAEBF.DCHAGNHCIJN(int, int = 0)`, map VA 0x180FA68, true entry
  file 0x180BA68, ends file 0x180C694. **Verdict: UNCHANGED — every constant
  matches 1.8.0** (see table).

| Item | 1.8.0 | 1.8.1 | Evidence (1.8.1 file offsets) |
|---|---|---|---|
| Weight reset on anim change | 1.5 | 1.5 | `mov w25,#0x3fc00000` @0x180BC48 |
| Weight decay per frame | 1/(rate×2) | 1/(rate×2) | @0x180BEBC–0x180BEC8, decrement @0x180BF98 |
| Weight floor | 0.5 | 0.5 | `mov w26,#0x3f000000` @0x180BC50; clamp @0x180BFA0 |
| Weight re-clamp (rate < 2×GJGFOKOEANG) | 1.0 | 1.0 | `mov w27,#0x3f800000` @0x180BC54 |
| Framerate factor | (1+0.034/dt)/2 | (1+0.034/dt)/2 | static 0.034 @VA 0x7561C8; @0x180BC58–0x180BC60 |
| Framerate condition | fps>30 && dt>0.04 | fps>30 && dt>0.04 | static 0.04 @VA 0x7561DC; `ccmp w8,#0x1e` @0x180C040 |
| Low-rate branch | dt>0.035 → duration 0 | same | static 0.035 @VA 0x755B3C |
| Blend base | (new+old)/2 per-frame normalized lengths | same | @0x180BF58–0x180BF5C |
| Duration | max(base×rate×fr×weight, base×2×GJGFOKOEANG) | same | @0x180C07C–0x180C098 |
| CrossFade args | (clipName, dur, layer, frame/len) | same | clip name via `FHOILGIKDNJ` @0x180C140; BL @0x180C1A0 |
| Play fallback (≤1 wrestler) | `Play`, same args | same | `cmp w8,#1` @0x180C1BC; BL @0x180C240 |
| Watchdog | counter>200f, anims ≠ 50/54/55 → log + reset | same | 200.0 @0x180C53C; bitmask 0xC4000000000000 @0x180C574; log BL @0x180C66C |

- **Phase-matching:** the new clip starts at normalized time = current frame /
  clip length — the same relative position as the old clip's frame.
- **Clip names/lengths:** `MBLIOKEDHHB.cs` — `NNEMALOMALN(id)` (L1967): default
  `"Standard" + id` (2 digits); special cases 21–43: odd ids = `Execute01`…
  `Execute11`, even ids = `Receive01`…`Receive11` (43 = `Assist11`). Paired moves
  are Execute/Receive clip pairs and **share lengths**. `NIMHPNKOPAE[61]`
  (L287-324): clip lengths in FRAMES (default 6; e.g. 0:84, 1:159, 8:216, 12:40,
  21=22:232, 23=24:107, 35=36:204). Full 61-length table + all 397 move names:
  `docs/mdickie-181-move-names.json`.
- **Caveat:** `GJGFOKOEANG` (= 1/MCJHGEHEPMD) is a runtime static; its 1.8.1 value
  is 1.0 by structure, not directly verified from file bytes.

## 2. Dynamic selection — IF a counter fires, then WHICH move

Two stages. Stage 1 is a gate roll; stage 2 is an incoming-class table + a
uniform roll. There is no single "reversal table" — there are at least four
parallel selection systems (parry block, general counter gate, hold function,
double-grapple).

### 2.1 Stage 1 — the gate roll (1.8.0)

`DFOGOCNBECG.GOIDLMAMLJI()` (L44828-45130), called on the attacker with the
defender as the argument. Guards first (defender in a counterable state, same
platform, within 10 m, not already paired, etc.), then:

```
num2 = 150 - defender.agility (stat[3])
num2 *= size/weight ratio (my size/their size × my weight/their weight;
        weight = 1 + (bodyMass + muscleMass)/400)
lifts (attacker anim >= 1100): num2 /= 2        (lifts MORE counterable)
defender momentum (PLIFAHLHEJJ > 0): num2 *= 2   (defender's flag, not attacker's)
difficulty 0 (AI defender): num2 *= 10
difficulty >= 4: num2 *= 0.9   (and >= 5: another ×0.9)
defender grounded: num2 /= 10
defender weapon (each hand): num2 *= 5
already paired: num2 /= 2
roll = uniform int 0..num2; counter fires only on roll 0–3
```

Probability ≈ 4/(num2+1). Agility 80 → num2 ≈ 70 → ~5.6% per check; agility 140
→ num2 ≈ 10 → ~36%. The check re-runs during the attack, so the per-attack
chance compounds over frames.

**1.8.1 verdict: STRUCTURE VERIFIED, num2 NOT FOUND, difficulty ×0.9 ABSENT.**
Gate is `KFHLBCLAEBF.ADNFNNMKIBJ` (VA 0x17FD924). Guards, 10.0f distance, 90.0
facing, 21.0 rewind target, Plancha 282, Hurricanrana 280 all match. But NO
150.0f base, NO (0, RoundToInt(num2)) roll, and NO agility-stat read could be
located in the gate or its caller `KJCPCNJPOMI`. The 0.9f bit pattern appears
**0 times** in the whole wrestler-class ISIL and 0 times in the gate/caller
disassembly — the difficulty ×0.9 scaling is gone from the gate; a replacement
was not found. Possible explanations (unverified): the num2/roll moved to
another method, the formula was restructured, or the base changed.

### 2.2 Stage 2 — the tables (1.8.1 re-cut — the biggest 1.8.1 change)

The incoming-class mapping **moved**: in 1.8.0 it lived in the gate; in 1.8.1
it lives in `LFBDOGBCBDL` (VA 0x1821F38), the counter-resolution method, and
was **re-cut**:

| Class | 1.8.1 anims | Change vs 1.8.0 |
|---|---|---|
| 10 (parry, frame 49) | 1000–1029 | 1070, 1071, 1083, 1102, 1103, 1106, 1107, 1121 moved to −1; 1105 dropped to no-counter; 1104 moved to −3 |
| 13 (parry, frame 50) | 1030–1049 | Unchanged |
| 5 (parry, frame 51) | 1050–1059, 1114, 1115, 1131 | Unchanged |
| 7 (parry, frame 52) | 1060–1069, 1113, 1120 | Unchanged |
| 10/13 (50/50 parry) | 200, 400–402, 1090, 1091, 1101, 1129, 1193, 1301, 1312 | **NEW** |
| −1 (direct) | 1070, 1071, 1083, 1102, 1103, 1106, 1107, 1121 | 1082 dropped to no-counter |
| −2 (direct) | 1089 (defender skill 9 or 12) | Unchanged |
| −3 (direct) | 999, 1104, 1111, 1112, 1116–1118, 1123 | 1104 new here |
| −4 (direct) | 1108, 1109, 1119 | Unchanged |
| −5 (direct) | 1125 | Unchanged |
| 0 (no counter) | 1082, 1105 | — |

- **Parry resolve (anim 209, frames 49–52): UNCHANGED** in move mapping and
  frames. Class 49 → Irish Whip 210 / Arm Bar 268 / Hammerlock 269 / 50-50
  Trade Blows 208 / Targeted Punch 650 / Vertebreaker 651 (agility-gated) /
  else defender's `moveFront[roll]`. Class 50 → Hip Toss 273 / Arm Drag 299 /
  Trade Blows 208 / Taste Of Danger 670 (agility-gated). Class 51 → Dragon
  Screw 604 / random 246–250. Class 52 → roles flip, attacker does Enziguri
  603 on the defender. Full tables: `docs/mdickie-181-counter-tables.json`.
- **Extra branches (650 / 361 / 362): UNCHANGED** in moves/frames; in 1.8.1 the
  parry entry fires first and is overridden (same net effect).
- **Direct counters −2/−3/−4/−1: UNCHANGED. −5: roll 0 no longer fires**
  (was ≤1 → German Suplex 311 / Release German 332); **NEW trailing tables
  after −5** (336/337, 327, 322, 325/338, 318, 328).
- **Hold dispatch (gate chains): CHAIN 2 negatives = 1.8.0 hold exactly;
  CHAIN 1 differs** (+1 → 263 Spear, −1 → 275, −2 frame 38, −8 → 370, new
  +3/+4); **NEW tables R1, R2 (reworked −5-like), R3.** The gate also holds a
  NEW switch: the partner's current anim (211–652 set) + frame → w25 ∈
  {0, 1, 69, −2, −1}, a reversal-window check (thresholds in the JSON).
- **Double-grapple: UNCHANGED** — both in anim 200, neither has momentum,
  1-in-3 → 50/50 → 613 Clinch or 217 Test Of Strength (frame 7).
- **Parry entry:** via `JOMGNBHDNBB(this, 209)` at three sites (frame 28 of
  Samoan Strike 649 and Targeted Punch 650 timelines; the general counter
  gate). Anim 209 has **no move name** (not in the 397-name table) — it is a
  system anim. Anim 617 (whose timeline holds the parry pose at frames 31–36)
  is **Leapfrog**.
- **Counters start mid-timeline** (frames 7, 13, 14, 16, 17, 23, 31, 40, 52,
  52–67) — the setup is skipped. That is the blend-out: the parry pose
  crossfades (via the driver) into a counter clip that starts part-way through.

### 2.3 What "unpredictable" actually is

Per-frame compounding of the gate roll; uniform picks from big fixed tables
plus the defender's own moveset (~20 parry outcomes, ~30 direct, ~20 hold);
mid-timeline starts; the 50/50 helpers (`CFPJBJFFJFH`, `AOCKLDOMEKJ` — a 50/50
pick between two arguments, NOT a range); state multipliers (momentum ×2/÷2,
grounded ÷10, weapon ×5, difficulty ×10/×0.9 in 1.8.0).

## 3. Finisher-as-state — the meter, not a move

MDickie has NEITHER WWE's coincidence NOR a "finisher move slot". **The
finisher is a STATE: in the adrenaline state, ANY move you trigger IS your
finisher.** Tutorial (`NEGAFEHECNL.cs:6886-6934`): *"In that state, ANY move you
trigger will be your finisher — which is especially powerful and cannot be
countered."* There is no `moveFinisher` field — the moveset is five arrays
only: `moveFront[17]`, `moveBack[9]`, `moveGround[7]`, `moveAttack[9]`,
`moveCrush[9]` (+ `taunt[4]`).

**1.8.1 verdict: the setter is FOUND — the flag is a signed per-frame meter,
not a boolean.** `FBLGKBJIABL`, float `[wrestler+0x41C]` (1.8.0 `PLIFAHLHEJJ`).
All 24 STR sites + all 339 LDRs read in raw disassembly; readers compare
against 0.0 only (no numeric threshold anywhere): >0 = state on; <0 =
spent/cooldown (increment sites skip while negative); 0 = neutral. **Clamped
at 20.0** (`ALOHBDABEEO`).

- **Set to +5.0 at grapple resolution** (`FBOIBHNNGAO`, both wrestlers, anim
  ∉ 510–549) and by `BJAHCNLIELK` (partner, before the perform-move call).
- **Climbs by +rate/frame** in six per-frame paths (anims 369/370, anim 670,
  movement block at 2×rate, and others). The shared static rate's value and
  owning class are NOT recoverable from the file (runtime static).
- **Spent to −5.0 on entering a grapple** (`CLMHMJEGOAD`, anims 1313/1314);
  cleared to 0 by idle-reset (anim setter, except old anims 10/11/15–19),
  separation, and other paths.
- A reversal CAN produce a finisher — but only if the defender is in that
  state when they counter. The reversal tables themselves contain no
  finisher-class move. Finishers CAN be countered, just less likely (Manual
  L773). Mimicry (ATTACK + RUN performs the opponent's finisher) is a separate
  input, not a reversal outcome.

**Mars's rule for Bannon (2026-12-04): ANY move can come out of a reversal.**
The reversal is a branch point, not a fixed animation. First pairing to wire
+ prove on video: **The Stomp → RKO**.

## 4. Move failure / struggle / counterbalance — the tug-of-war

There is no single "move fails" function. Failure is four mechanisms sharing
one idea: **the move's frame counter is a tug-of-war.** Momentum pushes the
timeline FORWARD; the defender's resistance rolls push it BACKWARD; a rewind
target can yank it backward fast; when it hits the target, the exchange breaks
and both wrestlers drop.

- **Momentum push:** when either wrestler has momentum ([0x41C] ≠ 0) and the
  frame is early, the frame counter steps forward an extra frame per update.
  1.8.1: confirmed; verified site (anim 647) uses bound **11.0** (1.8.0: < 14).
- **Resistance rewind:** 1-in-7 per frame (`PMEEFNOLAGF(0,6,1) == 0` → frame
  −= 1). 1.8.1: confirmed identical — exactly one site, same move
  (**Vertebreaker 651**, frame < 29, target == 0). (1-in-7 only if runtime
  static k == 1.0; k unrecoverable from file.)
- **Rewind targets:** 21.0 (after Hurricanrana 280) and random 28–35 — both
  confirmed in 1.8.1. `ELBANEDONKL` is the lift/resistance resolver that sets
  the target (70 call sites; success sets the target and clears both [0x41C];
  paired calls set a −1.0 break target if the first roll failed).
- **Sync-block rewind-break:** when paired and a target is set, rate += 2 and
  frame rewinds 2 frames/update; on hitting the target the exchange breaks —
  facing < 91° → partner does 201 on you, else you do 301 on the partner,
  both at frame −5.0. 1.8.1 changes: rewind is `2 × static[0x18]` (not literal
  2.0); facing threshold **91.0** (not 90); third-participant range
  **[600,650)** (not 550–599). Pairing rule: performer anim N, partner N+1,
  same frame/rate; anim 23 at frame 107 forces rate 5.0 on both.
- **Mid-lift reversal:** the gate runs during lifts, and lifts are MORE
  counterable (num2 ÷ 2). The −5 class can answer a lift with a German Suplex.
- **"Struggle direction" as an input mechanic is UNVERIFIED** — the code shows
  roll-gated resistance + facing gates, not a direction-matching struggle. Do
  not repeat the old claim.
- **Mutual fall: NOT FOUND** (both versions). No single confirmed trigger. The
  rewind-break is the leading and only candidate, but it is NOT confirmed:
  in 1.8.1, 303 appears nowhere as a pairing/setter target, no direct 201→306
  transition exists (the anim-201 block runs a get-up-and-move sequence), and
  the nip-ups 305/306 pair from the anim-656 block, not from 201/301. In
  1.8.0 the 201→306 / 301→303 chain IS in the code (`DFOGOCNBECG.cs:5076-5082`)
  — the 1.8.1 change is real, not a misread. Do not present the rewind-break
  as the confirmed answer.

## 5. Sudden Death (1.8.1) — found, no grapple contact

`HDOIEPILGEF.KCOEINFBEOE()` (VA 0x149F124): counts wrestlers tied at the
leading tally; count ≥ 2 → Sudden Death path (on-screen label via
`MKIODAAAOLK("Sudden Death!")`). Single caller: `Scene_Game.Update()`. It
calls NO grapple/reversal method and none call it. "Most Falls Wins" is a
setup-screen label, not a rule check. Which exact stat the tie-count field is
(falls count vs another tally) is NOT pinned by name.

## 6. New in 1.8.1 — field `BJBIJFHBJPI` [0x49C]

A cached **Chebyshev separation** (max(|dx|,|dz|), helper VA 0x1650208) used as
a grapple-proximity gate. It does NOT participate in rewind/sync.

## 7. The Steam DLL — 1.8.0, not 1.8.1 (this lane)

- Pulled 2026-12-05 with the saved Steam login (Mars logged in via the
  password way; `-remember-password` persists the session — future pulls need
  no password; do NOT touch the steam-login session). Steam build manifest
  2026-10-20, app 1620340 / depot 1620341.
- **File:** `Assembly-CSharp.dll`, 2,918,912 bytes,
  SHA256 `d68bab0a25744d42c3a560dc12776ec9e70addfa23f5e884009e0d6ef78c8c93`
  (re-verified by this lane). **Version 1.8.0**: the 1.8f float marker
  (`66 66 E6 3F`) appears 95 times; the 1.81f marker (`C3 F5 E8 3F`) 0 times.
  `Characters.cs:10` in the fresh decompile: `latestVersion = 1.8f`.
- **Identity check — this DLL is the source of the 1.8.0 decompile:**
  every obfuscated type/method/field name from the decompile appears exactly
  once in the DLL metadata (DFOGOCNBECG, MBLIOKEDHHB, NAEEIFNFBBO,
  NEGAFEHECNL, FEACEIIIAHK, GOIDLMAMLJI, JOMGNBHDNBB, PLIFAHLHEJJ,
  KGJJNOHHNOK, NIMHPNKOPAE, NNEMALOMALN, DDIJBPJLEBF); the tutorial string
  and "stuck on same frame" are present. Fresh decompile with ilspycmd
  8.2.0.7535 (same tool/version as 2026-10-23) reproduces the same 88-file
  set; 17 files are byte-identical to the recorded SHA256SUMS hashes and
  MBLIOKEDHHB is identical after cosmetic normalization; all method
  signatures match (0 diff lines); all numeric literals match as a multiset
  (87,038 vs 87,029 occurrences — the 9 extra are small-int artifacts of the
  fallback codegen, no float differs). The 69 files that differ byte-wise
  differ ONLY in decompiler-output artifacts (missing Unity reference
  assemblies in this run → `//IL_… Unknown result type` comments,
  `(X[])(object)new X[…]` casts, `UnityEngine.Random` qualification). There
  was NO recorded hash of the source DLL itself — this SHA256 is the first
  recording; the comparison above is against the decompile it produced.
- **The repo decompile was PARTIAL — now completed by this lane:** the Bannon
  repo held only 45 of the 88 recorded .cs files (43 top-level + 2 subdir
  files). The 43 missing files (incl. `Characters.cs`, `Character.cs`,
  `World.cs`, all `Scene_*` files) are recovered in this PR by re-decompiling
  this DLL — see `docs/godwithin-sources/we-devilwithin/sources/we-decompile/RECOVERY-2026-12-05.md`.
  `PULL.md` is also recorded in SHA256SUMS but was not in the repo; its
  content is superseded by the RECOVERY note + the DLL README in WWE-2k-repo.
- **Consequence:** no 1.8.1-vs-1.8.0 line-level DLL diff is possible from Steam
  (Steam is 1.8.0). The 1.8.1 numbers stand on the native analysis (§1–§6).

## 8. What was verified this lane (not repeated unchecked)

Re-checked against the files in the repos (API fetch, then grep/sed on the
actual bytes):

- `CrossFade` at `DFOGOCNBECG.cs:33230`, inside `FEACEIIIAHK` (L33133, called
  L50219); weight reset 1.5 + decay `1/(num4*2)` (L33185-33190); floor 0.5;
  re-clamp 1.0; framerate `(1+0.034/dt)/2` (L33217-33221).
- Gate base `float num2 = 150f - ELPIOHCPOIJ.HNFHLLJOFKI[3]` (L44848);
  multipliers ×2 defender-momentum / ×10 difficulty-0 / ×0.9 difficulty ≥4,≥5
  / ÷10 grounded / ×5 weapons / ÷2 paired (L44848-44879); lifts ≥1100 ÷2.
- Parry entry `JOMGNBHDNBB(this, 209)` at L2768, L2857, L44966; parry block
  `if (NLDPMDNKGIC == 209)` at L68108. `CFPJBJFFJFH` is a 50/50 pick
  (`Random.Range(0,2)`, `NAEEIFNFBBO.cs:719-726`) — NOT a range.
- Stat mapping resolved: `HNFHLLJOFKI[j] = EMDMDLNJFKP.stat[j]` (L68563);
  `Debug.Log("…from strength=" + HNFHLLJOFKI[2])` (L51829) → [2]=strength,
  [3]=agility (gate base), [4]=skill (parry/hold rolls).
- Vertebreaker rewind 1-in-7 (L2916-2919); sync block N/N+1 pairing
  (L79824-79855); 201→306 / 301→303 nip-up chain in 1.8.0 (L5076-5082).
- 1.8.1 notes read in full: `parry-tables.md` (247 lines),
  `finisher-suddendeath-newfield.md` (246 lines), `rewind-mutualfall.md`
  (323 lines) — the synthesis above follows them; the native report's
  corrections to earlier claims (driver is DCHAGNHCIJN, not MOFHNCCJINK;
  hold dispatch NOT in KJCPCNJPOMI; incoming-class mapping NOT in the gate)
  are carried, not the superseded versions.
- Name-table spot checks from the fresh extraction: 210 = Irish Whip (NOT
  Arm Drag — the old reversal doc's error, corrected in WWE-2k-repo this
  lane), 299 = Arm Drag, 209 = unnamed, 617 = Leapfrog, 303 = Nip To Front,
  306 = Nip To Back.

## 9. Modding community — what exists, what it gives Bannon

Searched GitHub + Thunderstore + Steam (2026-12-05). No public 1.8.1
decompile exists; no community move-set or animation-data packs exist — WE
moves are code-side anim ids + moveset tables, not data files, so there is
nothing to pull there. What exists is a content-modding surface:

| Community work | What it is | Use for Bannon |
|---|---|---|
| **IngoH WECCL** — `github.com/IngoHHacks/WECCL` (BepInEx loader; Thunderstore v1.2.4; Steam Workshop now the official channel) | Loads custom content: textures, costume meshes, music/themes, promos, custom arenas (experimental); character import/export. Repo last pushed 2026-10-23. | The reference for how the community extends WE. It does NOT add new animations or moves. Obfuscation changes every update, so WECCL must be remapped per version (MDickie releases the deobfuscation map). |
| **IngoH CLWEAR / SWEAR** | Assembly remappers for WE modding | Already in Bannon repo: `docs/godwithin-sources/we-devilwithin/sources/IngoHHacks_CLWEAR/` + `IngoHHacks_SWEAR/`. |
| **JustSomeGuy1234/WrestlingEmpireCustomMusic** (updated 2026-12-01) | Custom character themes, PC version | Music pipeline reference only. |
| **GeeEm/NoFireFurnitureDamage** (Thunderstore) | Gameplay tweak mod | Example of a BepInEx gameplay patch. |
| **DyloreAquino/WrestlingEmpireAPI** (updated 2026-05-20) | API for managing a WE game (wrestlers, shows, booking) | Tooling reference. |
| **IngoHHacks/WrestlingEmpireNoLimits** (updated 2026-12-01) | Removes the character limit | Confirms the "no caps" direction is moddable in WE. |
| **Thunderstore WE database + Steam Workshop** | Mod DB (categories incl. Moves, Arenas, Characters, Costumes); Workshop is now the official channel | The Moves category holds no animation/move-data packs — mods are arenas, characters, textures, themes. Modding Discord: `discord.com/invite/mH56AhUwPR`. |
| **Wrestling MPire 2008 Blitz3D source** | `wmpire_code.zip` (`Gameplay.BB`, `MOVES.BB`, `ANIMS.BB`, `AI.bb`) | Baseline only: no reversal system — just "Reverse X" named moves. The reversal/counter machinery is a Wrestling Empire-era invention. |

Other MDickie games (WR3D Steam depot 665331, WR2D 673910, MPire Remix, WR
2D mobile): no public decompile. **Scope correction (2026-12-05): the Android
builds of WR3D (v1.750.64) and WR2D (v2.150.64) are Adobe AIR — SWF /
ActionScript, NOT Unity. There is NO Assembly-CSharp.dll in them; do not look
for Unity artifacts in the Android builds.** The Unity WR3D is Steam-only and
NOT owned, so there is no Steam pull for it. The Android APKs are being
downloaded via the browser; a separate lane (4b) unzips and inspects them for
SWF payloads — not this lane. Not pulled this lane.

## 10. Honest gaps (carried, not hidden)

- 1.8.1 gate: num2 base + multipliers + main roll threshold not located;
  difficulty ×0.9 replacement (if any) not found.
- CHAIN 2 positive leaves reachability (likely dead); R2 347 frame + gate
  thresholds 453/607/652 (static floats ~3006–3020); post-chain leaves 319/324
  + 341 double-fire; gate-switch tails 241/243/247/252/275/276/294 thresholds.
- Runtime statics unrecoverable from file bytes: k (mode-1 random scale),
  static[0x18] (per-frame factor), shared finisher-meter rate + owning class,
  data floats at VA 0x755000+, `ALOHBDABEEO` helper formula.
- Mutual fall: no confirmed trigger (both versions).
- Sudden Death tie-count stat [0x508] not pinned by name.
- Per-site momentum-push bounds (only anim 647's 11.0 read); anim 202–206
  identities; anim −1 behaviour after a rewind-break.
