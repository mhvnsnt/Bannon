# Bannon clips — Lane E: REAL 2K26 PRIORITY CLIPS

Date: 2026-11-23. Lane E. Status: **done, workspace only — NOT live, NOT in the repo.**
Record: `~/workspace/bannon-clips-all/priority-2k26.md` (this file).
Decoded clips: `~/workspace/bannon-clips-all/decoded-select/` — `raw/<tag>/`
(full-precision + per-tag `manifest.json`), `landed/<hash>.json` (rounded t 4dp /
q 6dp, same convention as the other landed clips), `select-manifest.json`
(32 clips).

## Headline (plain)

- **Spinebuster: FOUND, decoded this lane, paired.** Motion 50179
  "Spinebuster 4": attacker `5A7CD27FB559D1AE` + receiver `A552E676C224761D`,
  both 313f @60, 73 tracks. Receiver FK-evidenced by the same method as
  Coup De Grace 2, impact frame f126, slot solved. This is the first real
  2K26 spinebuster in hand.
- **Chokeslam 1 / 2 / 4 and Powerbomb 3 / 9: FOUND, decoded this lane,
  paired with a caveat.** Attacker verified in each; victim variant
  identified (starts standing, ends flat) and slot-solved, but it does NOT
  pass the strict CDG2 receiver rule (see §3) — corroborated, not
  FK-evidenced to the CDG2 standard. Render eye-check still owed before the
  seam treats any of them as a proven pair.
- **Plain strikes: FOUND, decoded this lane.** Quick Jab, Right Cross,
  Boxing Hook 1, European Uppercut 6, Roundhouse Kick 12, Repeating Low
  Kick — all real 2K26 motions, all verified. Caveat: only the jab is short
  (1.05 s); the others are 3–6.6 s full sequences, so the wire must pick the
  contact window — do not play 4 s of wind-up for a button jab.
- **Walk / run / idle: NOT FOUND.** No named walk, run, or standing-idle
  motion exists in the name join, and a loop scan over all 381 decoded clips
  in the 0.8–5 s range found no verified gait loop (details §5).
- **The 8 stock strike clips (chop, clotheslines, forearm, elbows,
  grounded kick): wired-in-code ONLY, unverified.** The fixes lane's
  ANIM_LIVE v1.1 registers them, but the clip JSONs are not in this sandbox
  and registration was 0-for-8 in-sandbox. They do NOT count as wired until
  the live fetch proves it (see §6).

## Corrections applied from later briefs (do not re-litigate)

- **No automatic delivery, EVER (owner 2026-11-23 08:28 EST).** The
  grapple-deliver brick's 3-second auto-deliver and player auto-advance
  must be STRIPPED before landing. The hold lasts until the PLAYER delivers
  via ZONE or the opponent struggles out. The 2.5 s input-gate ceiling
  STAYS (it only makes the button pressable, it never delivers).
- **Struggle-out brick lands WITH the grapple brick, not before it**
  (owner 08:28/08:29 EST): the HELD fighter hits/kicks the CARRIER while
  struggling out. Carrier strikes during a carry are NOT in scope.
- **Free-hand principle (owner 08:29 EST):** a fighter can only strike
  with a hand that is FREE. The carrier's hands are occupied holding the
  opponent; the held fighter's hands are free.
- **8 stock strike clips (inventory lane, 13:30 UTC):** wired-in-code only,
  pending live fetch — registration attempts 8, registered 0 in-sandbox.
  Treat as "wired-in-code, unverified until the live fetch proves it".

## 1. What was searched (method — no bulk decode run)

Sources checked before any decoding:
- `move-clip-linkage.json` (8,167 motions — the motion-id → move-name join).
  Searched for spinebuster / chokeslam / powerbomb / jab / cross / hook /
  uppercut / walk / run / idle / punch / kick / elbow / knee / chop.
  Counts: spinebuster 35 named motions, chokeslam 40, powerbomb 91,
  jab 13, cross 28, hook 24, uppercut 39, walk 1, run 3, idle 3.
- Decoded manifests: MotionArea MA-974 (196 unique motions),
  landed-234 (53 unique motions, the only manifest with names),
  mod-137 (27 unique motions), portpacks-247 (1 unique motion — 65535),
  ma-landed-14 (5 unique motions).
- Result before this lane decoded anything: **zero** spinebuster motions
  decoded anywhere; chokeslam 4 decoded (motions 1294, 50199, 50378,
  50552, all manifest rows only — no clip JSON in the sandbox);
  powerbomb 3 decoded (11753, 50005, 50079, manifest rows only);
  plain jab/cross/hook/uppercut/kick **none** decoded; walk/run/idle none.
- Portpacks (247 rows): all motion 65535, Enzo & Cass / Elias / Finn
  Balor entrance ports + Too Cool victory — nothing for the priority list.
- 2K19 (973 clips): **repo-only** (`assets/moves/clips/*.json` in the
  Bannon repo). Not searchable from this sandbox; the local study registry
  (`wiring.js`) holds no priority names except a VPW2 uppercut. Not
  claimed, not searched — needs a repo read.
- VPW2: a "Spinebuster" exists in the VPW2 manifest (VPW2_2992/2994),
  and the VPW2 locomotion scan holds candidates (see §5). VPW2 clips are
  position-only with no root motion — fallback only, never the 2K26 base,
  and gated on the separate VPW2 IK-retarget lane. Not duplicated here.

Selective decode (authorised by the brief, no bulk run): K26Decode
`--decodebank-select <bank> <out> <motionId>` — decodes exactly one
motion, everything else skipped (1,287–2,212 skipped per bank). Banks used
(GOO'S PATCH copies, in hand): `MotionArea_50000_50369.clips`
(sha12 `e9f9d48ba1fe`, 1,289 entries), `MotionArea_40000_40124.clips`
(sha12 `8a2627c7d4ab`, 161 entries), `MotionArea_50375_50990.clips`
(sha12 `f0a388138fb5`, 2,214 entries). The bulk decode lane is at bank
`MotionArea_12500_13000.clips` ("started") — 40000/50000 banks are far
down its queue, so this selective work does not compete with it.

Verification per clip (all numbers measured this lane, not copied):
q unit-norm deviation, finiteness, t/q length == frames, bone count ==
tracks, J_Root net travel, FK world-space hips-height profile
(`fk_paired.py` method: rest pose from `skeleton_ref_26.json`, 2K cm,
-Y up). Controls reproduce the known CDG2 receiver numbers exactly:
receiver `44702D8ACFA6B6F9` hips<30 cm 88.8% (seam says 89%), spine
horizontal 93.7% (seam says 94%), starts 0.99 m (seam says 98.5 cm);
CDG2 attacker and Powerbomb H-Bomb 1 attacker both correctly NOT
receiver-like. The method is therefore trusted for the new pairs.

## 2. SPINEBUSTER — DECODED THIS LANE (paired)

Motion **50179 "Spinebuster 4"**, bank `MotionArea_50000_50369.clips`.
Two variants, both 313f @60 (5.22 s), 73 tracks, q-dev ≤3.3e-16, finite.

| Role | Clip hash | Frames | J_Root travel | Hips (world) | Hips <30 cm | Spine horiz. |
|---|---|---|---|---|---|---|
| Attacker | `5A7CD27FB559D1AE` | 313 | 0.441 m | 1.02 → 1.02 m, min 0.43 | 0% | 11% |
| Receiver | `A552E676C224761D` | 313 | 0.340 m | 1.02 → 0.12 m, min 0.12 | **58.8%** | **61.7%** |

Receiver basis (same rule as CDG2): starts standing (1.02 m), ends flat
(0.12 m), hips below 30 cm for 58.8% of frames, spine near-horizontal
61.7%. Weaker than CDG2's 89%/94% — expected: a spinebuster victim is
held aloft through the lift phase before the slam. Slot solve (suplex/slam
rule — receiver hips max downward velocity after the lift apex):
apex f100 (1.62 m), impact **f126** (6.5 m/s down, hips 0.52 m),
attacker feet on the mat (0.44 m), static horizontal slot
**(+0.184, +0.279) m**, vertical gap −0.09 m. Coherent.

Other named spinebusters — NOT decoded, exact locations:
- Bank in hand, not decoded (alternates if this variant needs replacing):
  m50009 Hammerlock Sit-Out, m50145 High Angle, m50250 Spinebuster 20
  (all `50000_50369`); m50417 One-Handed 1, m50540 Military Press,
  m50855 Spinebuster 13, m50897 Spinebuster 15 (all `50375_50990`,
  status "verified" in the join); m51505/51506/51521 Spinebuster 18/17/19
  (`51500_52000`); m54643 Fireman's Carry 1 (`54600_55000`); m56530
  Avalanche (`56500_56900`).
- Bank NOT in hand (file absent from sandbox — unlock is obtaining the
  bank file, e.g. CAK extraction / community pack, or the decode lane's
  bulk run once the file lands): m51358 Spinebuster 1, m51302/51304/
  51315/51317/51318/51327/51330/51333/51334/51354/51359/51364/51367/51373
  (`MotionArea_51300_51400.clips`); m15420 Spinebuster 14
  (`15400_15430`); m34290/34296 (`34100_34400`); m52054 (`52050_52100`);
  m52660 (`52650_52700`); m53517 (`53500_53950`); m54055 (`54000_54100`).
- The engine's SPINEBUSTER grapple position has no seam move id today;
  this pair supplies it (landing §7). Which numbered spinebuster 2K26
  treats as "the" spinebuster is not recorded anywhere in hand — 50179
  "Spinebuster 4" is the lowest-numbered plain spinebuster in a bank in
  hand, and is a complete attacker+receiver pair, which is why it was
  picked first. Do not claim it is the canonical one.

## 3. CHOKESLAM + POWERBOMB — DECODED THIS LANE (attacker verified, receiver corroborated)

Each motion decodes to two variants: one attacker (hips stay ~1 m, ends
standing) and one victim (starts standing, ends flat 0.12–0.16 m).
**None of the victim variants passes the strict CDG2 receiver rule**
(hips<30 cm ≥50% AND starts standing): they score 11–37%, because the
victim is held aloft for most of the clip and only drops at the end.
They are therefore **receiver candidates corroborated by the slot solve**,
not FK-evidenced receivers — the seam's `fire(..., {needReceiver:true})`
would refuse them today, exactly as it refuses the scoop-slam. An
eye-check render is owed before any of them is called a proven pair.
(Chokeslam 4's slot gap −0.56 m is the largest; its pairing is the least
certain of the five.)

| Move | Motion | Attacker hash (frames / tracks) | Victim hash (frames / tracks) | Victim hips end / <30 cm | Impact f / slot XZ / gap |
|---|---|---|---|---|---|
| Chokeslam 1 | 50199 | `EFBEF3154604A164` (381f / 26tr) | `FA7AB72F830253B7` (381f / 26tr) | 0.14 m / 37% | f240 / (+0.529, +0.790) / −0.09 m |
| Chokeslam 2 | 50378 | `227EDA005FAB61C7` (369f / 73tr) | `6C8115E896ADDE74` (369f / 73tr) | 0.16 m / 35% | f224 / (−0.939, −0.423) / −0.12 m |
| Chokeslam 4 | 50552 | `4535B29607195F35` (389f / 73tr) | `E59CFE9E5DAB4A86` (389f / 73tr) | 0.14 m / 11% | f327 / (−0.498, −0.750) / −0.56 m |
| Powerbomb 3 | 50005 | `3F0EEAFDFD146E5E` (411f / 73tr) | `89E4FEF509DF12CD` (411f / 73tr) | 0.13 m / 24% | f276 / (−0.033, +0.259) / −0.30 m |
| Powerbomb 9 | 50079 | `9E55759159BBCA75` (465f / 73tr) | `3EBCC199B04DB5C6` (465f / 73tr) | 0.12 m / 37% | f294 / (+0.086, −0.045) / −0.21 m |

Notes:
- All clips q-dev ≤3.3e-16, finite, lengths match. Victim apex heights
  1.73–1.84 m; downward velocity at impact 3.9–9.3 m/s; attacker feet on
  the mat (0.10–0.23 m) at impact in all five — the slot solves are
  coherent, which corroborates the pairings.
- Powerbomb 9 has 10 variants (93–465f), matching its 10 manifest rows.
  The 465f pair is the full move; the shorter ones are segments
  (e.g. `9E55749159BBC8C2`, 151f, hips constant 0.59 m, spine horizontal
  100% — a figure lying down for the whole clip; `3EBCBF99B04DB260`,
  213f, hips<30 cm 83% — a pure receiver segment). Only the 465f pair is
  listed above; the 8 segment variants are landed in `select-manifest.json`
  for the decode lane's reference, not as moves.
- Chokeslam 1 is **26-track only** (both variants). The 26-track wiring
  question (does `buildThreeClip` play a 26-track clip correctly?) applies
  here and to the low kick — owed at wiring time, not assumed.
- Already in hand before this lane (not re-decoded): Powerbomb H-Bomb 1
  `1145318C3C435AC2` (motion 55251/55252, 407f, 73tr) — re-verified this
  lane: J_Root first [0,0,0] → last [−27.30, 0, 26.25] cm = **0.3787 m**,
  matching the fixes record exactly. H-Bomb 2 variants also in the mod
  pack. The fixes lane's GRAPPLE_CLIP_MAP already lists H-Bomb 1/2.
- NOT decoded: Double Chokeslam 2 (m1294, `MotionArea_01000_01300.clips`
  — bank not in hand); Powerbomb 16 (m11753, `MotionArea_11750_11800.clips`
  — bank not in hand). Both exist as manifest rows only.
- The other 30+ chokeslam and 80+ powerbomb named motions were not
  decoded; the five above cover the grapple positions that gate
  playability (chokeslam + powerbomb as the other named power moves).

## 4. PLAIN STRIKES — DECODED THIS LANE (one per button)

All from banks in hand, all q-dev ≤3.3e-16, finite, lengths match.
Attacker-only (solo strikes — no receiver; the cross/kick motions also
contain a victim variant each, listed, which is a knockdown receiver,
not part of the button strike).

| Button | Motion / name | Clip hash (attacker) | Frames / dur | J_Root travel | Limb evidence |
|---|---|---|---|---|---|
| Jab | 40034 Quick Jab | `78A4A478D2DD68C5` | 63f / 1.05 s, 73tr | 0.267 m | wrists 0.50/0.38 m, feet ≤0.43 m; hips 1.02→1.02 m |
| Cross | 40046 Right Cross | `4737C7AEEEB58580` (alt `473B4DAEEEB89F09`, 261f) | 241f / 4.02 s, 73tr | 0.790 m | wrist R 1.81 m, foot R 1.86 m; hips stay up |
| Hook | 40001 Boxing Hook 1 | `F8E5900799971CA1` | 183f / 3.05 s, 73tr | 1.399 m | wrists 1.43/1.76 m, feet 1.42/1.43 m; hips stay up |
| Uppercut | 50038 European Uppercut 6 | `CFBABD152FBEA651` (alt `8478291E22980982`) | 291f / 4.85 s, 73tr | 0.036 m | wrists 1.16/1.11 m, feet ≤0.15 m; stationary |
| Kick | 40031 Roundhouse Kick 12 | `3C1904FF764EAE3A` (alt `3C1C6AFF76519163`, 201f) | 211f / 3.52 s, 73tr | 0.541 m | foot R 2.31 m (alt 2.76 m); hips stay up |
| Low kick | 50449 Repeating Low Kick | `9BAA413880789C42` | 396f / 6.60 s, **26tr** | 0.792 m | foot R 1.83 m; hips stay up |

Caveats, stated plainly:
- **Only the jab is short.** Cross (4.0 s), hook (3.1 s), uppercut
  (4.9 s), roundhouse (3.5 s), low kick (6.6 s) are full sequences
  (wind-up + strike + recover), as 2K26 authors them. Wiring one of
  these to a face button means playing the contact window, not the whole
  clip — that window decision is owed at wiring time (seam lane), and
  this lane does not invent trim points. The hook's 1.40 m root travel
  also reads as a stepping/lunging hook — render before wiring it as the
  plain button hook.
- Cross victim variant `118845C753F79D8A` (261f, hips 1.02→0.12 m,
  <30 cm 76% — passes the strict receiver rule) and kick victim variant
  `86EB72F6831602C0` (201f, hips→0.15 m, <30 cm 42%) exist in the same
  motions: these are knockdown receivers for the cross/kick, not needed
  for the button strike, but they are landed for the decode lane.
- Low kick is 26-track only (both variants) — same wiring question as
  Chokeslam 1. Its name is "Repeating" Low Kick (multiple kicks, hence
  6.6 s) — it is not a single low kick; a single Low Kick 1 (m34121)
  is in a bank not in hand (see below).
- The 25 STRIKE_MAP button strikes keep the procedural pose + the
  strike-window brick until these clips are wired; never a chop for a
  jab.

Still NOT decoded (exact location + blocker):
- **Jab:** m41007 "Jab" (`MotionArea_41000_41050.clips` — bank NOT in
  hand); m40170 Left Jab 1 / m40205 Right Jab 1 (`40129_40200` /
  `40200_40300` — banks NOT in hand); m11656 Left Jab 2 (`11650_11700`
  — not in hand). Alternates in banks in hand, not decoded:
  m40051 Right Jab 2, m40009 Snap Jab 1, m40027 Snap Jab 2
  (`40000_40124`); m39973 Jab/Double Punch Combo, m40690 Feigned Jab
  (`39900_40000` / `40600_40700`).
- **Cross:** m54724 Right Cross Punch 1 (`54600_55000`, in hand —
  alternate, not decoded); m55078 Right Cross Punch 2 (`55000_55100`,
  in hand — alternate); m39974 Southpaw Cross (`39900_40000`, in hand —
  alternate).
- **Hook:** m40172 Left Hook, m40201 Right Hook 1, m40171 Right Hook 2,
  m40132 Right Body Hook 2, m40154 Right Hook to Body 1
  (`40129_40200` / `40200_40300` — banks NOT in hand). Alternates in
  hand: m40004 Boxing Hook 2, m40021 Left Hook to Body, m40037 Right
  Hook to Body 2 (`40000_40124`).
- **Uppercut:** m40175 Uppercut 4 (`40129_40200` — NOT in hand; this is
  the plainest-named uppercut). Alternates in hand: m50245 European
  Uppercut 2, m50329 Pop-Up Uppercut (`50000_50369`); m50454/50467/
  50508/50612/50689/50692/50726/50731/50770/50797/50865 (`50375_50990`).
- **Kicks:** m40144 Right Front Kick, m40145 Left Front Kick
  (`40129_40200` — NOT in hand); m34121 Low Kick 1 (`34100_34400` —
  NOT in hand); m11602 Side Kick (`11600_11650` — not in hand).
  Alternates in hand: m39914/39916/39940 Roundhouse 4/3/11, m39956
  Jumping Front Kick (`39900_40000`); m50072 Roundhouse 8, m50026
  Harlem Side Kick (`50000_50369`); m50393/50512/50618 (`50375_50990`).
- Unlock for every "bank NOT in hand" item: the bank `.clips` file must
  be obtained (CAK extraction / community pack) — then the same
  `--decodebank-select` one-motion decode applies. No bulk run needed.

## 5. WALK / RUN / IDLE — NOT FOUND

- **Name join:** no walk, run, or standing-idle motion is named anywhere
  in the 8,167-motion join. The only hits are a move name
  ("Side Walk & Reverse DDT", m34100, `34100_34400` — not in hand), a
  corner idle ("Cell Corner Looping Idle", m60560, `60560_61000` — bank
  NOT in hand; the only idle-loop-named candidate in 2K26, and it is a
  cell-corner idle, not a neutral standing idle), and top-rope idles
  (m23101 `23101_23103`, m45200 `45200_45230` — banks not in hand).
  "You Should Run" (m9153) is a named motion, not a run cycle.
- **Loop scan (this lane, Lane 4's `scanLoopCandidates` criteria):**
  ran over the 381 decoded clips in the 0.8–5.0 s range (48–300f) with
  J_Root travel + first≈last pose closure. 9 walk/run-shaped candidates
  (duration 0.8–2.0 s, speed 0.5–3.0 m/s, closure mean ≤45°):
  m10676 ×2 hashes (81tr, 1.77 s, 0.94–1.12 m/s, closure 9.7–11.8°),
  m26064 (1.85 s, 1.78 m/s, 18.6°), m26042/26043/26130/26133 (26tr,
  1.57–1.92 s, speed exactly 0.50 m/s, closure 26–30° — identical
  travel 0.779 m across three motions, a reduced-track artefact
  warning), plus one **known false positive**: Kamigoye
  `A343801FA9893433` (a dive that starts/ends in a similar pose).
  **None of the 9 has a name in the join** (motions 10676 / 26000–26500
  are absent from `move-clip-linkage.json` entirely), so none can be
  called a walk or run without a render/eye-check. Unverified
  candidates, not finds.
- **"Idle" hits are static poses, not idles:** 67 clips pass
  travel ≤0.05 m + closure ≤45°, but 60+ of them have closure mean
  exactly 0.0° and travel exactly 0.00 m — first frame == last frame,
  i.e. frozen/placeholder clips, not breathing idle loops. The rest are
  known moves (Kamigoye, Northern Lights Bomb). No idle loop found.
- **Flagged 0x1F79 is NOT a walk** (confirmed again, not claimed):
  the 2K26 clip with that hash tail (`F3C1559342931F79`, motion 26008,
  311f @60 = 5.18 s, 64 tracks) is a long sequence with huge travel;
  the real VPW2 0x1F79 is a 16-frame fragment. Different things.
- **VPW2 (separate lane owns the retarget — not duplicated here):**
  system-clip scan (`vpw2-locomotion.json`, 1,478 clips): 140
  idle-candidates, 374 walk-candidates, 763 run-candidates, 201 other;
  `vpw2-locomotion-loops.json`: 20 run-loop entries, heavily duplicated
  (0x2011–0x2018 share identical stats = ONE motion across 8 slots).
  All VPW2 clips are position-poses only, NO rotations and NO root
  motion (OM-x/z dropped at conversion) — they cannot play on the rigs
  until the VPW2 IK retarget + root-motion re-conversion lands.
  VPW2 is phase 2, not the first source.
- **What unlocks 2K26 locomotion:** (a) render/eye-check of the 9
  unnamed walk/run-shaped candidates (fastest — clips already decoded);
  or (b) resolving the motion-id → move-name join for the 26000/40900
  banks (their motions are absent from the join); or (c) the decode
  lane reaching the banks that hold the named idle (60560_61000 for
  m60560) once their files are in hand. Until one of those lands, the
  locomotion brick stays a refusing skeleton and the procedural guard
  stands. Never the GEN_ MoMask clips, never `F3C1559342931F79`/26008.

## 6. THE 8 STOCK STRIKE CLIPS — WIRED-IN-CODE ONLY (not verified this lane)

From the fixes lane (ANIM_LIVE v1.1, `_frag_BANNON_ANIM_LIVE_STRIKE_CLIPS.js`),
hashes read out of `clips-manifest.json` (234 rows): chop 4662 →
`17926A6CD2694320` (138f); clotheslines 11704 → `650300B75FD7102D`
(189f), 18152 → `DDA853BB4CF3A88D` (302f), 11706 → `BD06C923BF4124D3`
(298f); running forearm 54 → `FB73B9FF458A72A1` (138f); corner elbows
132 → `3E067FB6643DD2C2` (228f), 133 → `ADC23899BFF5A95B` (226f);
grounded kick 130 → `3AF6984C790147DF` (160f). Verified this lane:
**none of the 8 clip JSONs exists anywhere in this sandbox**
(manifest rows exist; files do not — of the landed-234 manifest's 234
rows, 97 have no file in the sandbox, and all 8 strike motions are
among the missing). Registration was 8 attempted / 0 registered
in-sandbox (inventory lane, 13:30 UTC). Lane 2 probed chop + punch
reversal as 200 on the live server; the other 6 were not re-probed by
this lane (no browser in this lane). Status: **wired-in-code,
unverified until the live fetch proves it.** Landing must include the
live-fetch proof (8/8 registered on the live build), and the clip JSONs
should be copied into the repo's `clips-animit/` dir so sandbox and
live agree. The same file-absence applies to the stock chokeslam /
powerbomb manifest rows — now fixed for 50199/50378/50552/50005/50079
by this lane's decodes (§3); Double Chokeslam 2 and Powerbomb 16
remain manifest-only.

## 7. LANDING PLANS (per found clip — workspace staging, then the merge route)

General route (staging lane, running 08:26 EST): follow-up bucket +
combined splice (playability + performance splices on one engine — NOT
yet run) + workflow file that MUST include the fixes' splice step.
Nothing here is live until the merge job runs, the engine rebuilds,
deploys, and the phone check passes. **Before any grapple clip lands,
the grapple-deliver brick must be stripped of its 3 s auto-deliver and
player auto-advance (owner 08:28 ruling — no automatic delivery ever),
and the struggle-out brick must land with it. The 2.5 s input-gate
ceiling stays.**

### 7.1 Spinebuster pair (ready to land)
1. Files: `landed/5A7CD27FB559D1AE.json` + `landed/A552E676C224761D.json`
   → `assets/moves/2k26/clips-animit/` + manifest refresh (add 2 rows).
2. Seam (`_frag_BANNON_MOVE_EXECUTION_SEAM.js`): new move id
   `spinebuster-4` (kebab form, cf. `powerbomb-h-bomb-1`), `status:
   'decoded'`, primary hash `5A7CD27FB559D1AE`, `decoded_clip_hashes`
   both hashes; `FK_RECEIVERS['spinebuster-4'] = {hash:
   'A552E676C224761D', frames: 313, basis: 'FK profile: starts standing
   (hips 1.02 m), ends flat (0.12 m), hips below 30 cm 58.8% of frames,
   spine horizontal 61.7%; impact f126 by receiver-hips max downward
   velocity (6.5 m/s); slot (+0.184, +0.279) m'}`; `GRAPPLE_CLIP_MAP`
   SPINEBUSTER → `'spinebuster-4'`.
3. Wire: the grapple-deliver brick already wraps `grappleDeliver` and
   fires the clip fire-and-forget when `seam.resolve(moveId,
   {needReceiver:true})` passes — with the receiver entry above, it
   passes for the first time for a grapple position. Prove first on the
   headless chain test (`fire('spinebuster-4', attacker, receiver)`
   plays attacker AND receiver), then the phone check: GRAB → position
   → hoist → forklift carry → ZONE ("DELIVER SLAM") → spinebuster
   lands, opponent down, attacker recovers to idle. No auto-deliver in
   the check: the hold must persist until ZONE or a struggle-out.
4. Render eye-check of the pair (same standard as CDG2/Chaotic/Stinger/
   Kamigoye) is owed before calling it proven in game — the FK numbers
   are strong, but no one has watched it yet.

### 7.2 Chokeslam 1/2/4 + Powerbomb 3/9 (land attacker now, receiver after render)
1. Files: the 18 landed JSONs for these five motions → same
   `clips-animit/` dir + manifest refresh.
2. Seam: move ids `chokeslam-1`, `chokeslam-2`, `chokeslam-4`,
   `powerbomb-3`, `powerbomb-9`, `status: 'decoded'`, attacker hashes
   as primary. Do NOT add `FK_RECEIVERS` entries yet — the victim
   variants do not pass the strict rule (§3). `fire()` with
   needReceiver refuses (attacker-only, refusal recorded), exactly like
   the scoop-slam today. That is honest, not a failure.
3. After a render eye-check confirms a victim variant is the receiver
   (and the slot at the solved impact frame looks right), add the
   `FK_RECEIVERS` entry with the measured basis + impact frame + slot
   from §3, and map the grapple positions the same way as §7.1.
   (Chokeslam 4's slot gap −0.56 m makes it the weakest pairing —
   check it first, and prefer Chokeslam 1/2 if a choice is needed.)
4. Powerbomb 9: land only the 465f pair as the move; the 8 segment
   variants stay out of the seam (they are in `select-manifest.json`
   for reference).

### 7.3 Plain strikes (land, then wire with a contact-window decision)
1. Files: the 14 landed strike JSONs → `clips-animit/` + manifest
   refresh. (Low kick + Chokeslam 1 are 26-track — confirm
   `buildThreeClip` plays 26-track clips before wiring them; if it
   does not, those two wait for the 73-track variant hunt, not for a
   fake.)
2. Seam/ANIM_LIVE v1.1 extension (same pattern as the 8 stock strikes):
   `registerStrikeClips()` gains `STRIKE_JAB` (Quick Jab
   `78A4A478D2DD68C5`), `STRIKE_CROSS` (`4737C7AEEEB58580`),
   `STRIKE_HOOK` (`F8E5900799971CA1`), `STRIKE_UPPERCUT`
   (`CFBABD152FBEA651`), `STRIKE_ROUNDHOUSE` (`3C1904FF764EAE3A`),
   `STRIKE_LOW_KICK` (`9BAA413880789C42`); wire the STRIKE_MAP button
   branches (jab/cross/kick/special) to carry the clip the way the
   corner/running/apron branches carry the stock clips; register at
   match load with `registerAll()`.
3. **Contact-window decision owed at wiring:** the clips are 1.05–6.6 s
   full sequences. The seam lane must pick the contact window per clip
   (hit frame from the strike's motion, same way the hit-window brick
   uses contact points) — playing the full 4 s cross for a button
   cross would read as a broken, laggy strike. Do not ship full-clip
   playback as the button strike without that decision.
4. Proof: headless `registerStrikeClips()` registers 6/6 in-sandbox
   (these files ARE in the sandbox, unlike the 8 stock clips); live
   phone check: jab/cross/hook/uppercut/kick each land damage at the
   owner's frame rate with the real clip playing.

### 7.4 The 8 stock strike clips (prove the live fetch)
No new decode. Landing = proof: on the live build after deploy,
`registerStrikeClips()` must show 8/8 registered (not 0/8 as
in-sandbox), and the corner chop + running lariat must visibly play
the 2K26 clips on the phone. Copy the 8 clip JSONs into the repo's
`clips-animit/` dir so the sandbox stops disagreeing with live.

### 7.5 Walk / run / idle (nothing to land)
Unlocks, in order of cheapness: (a) render/eye-check the 9 unnamed
walk/run-shaped candidates (§5) — clips already decoded, no decode
needed; (b) resolve the name join for the 26000/40900 banks; (c) obtain
`MotionArea_60560_61000.clips` and decode m60560 (Cell Corner Looping
Idle) — corner idle only, not a neutral idle; (d) VPW2 IK retarget +
root-motion re-conversion (separate lane) for the VPW2 candidates.
The locomotion brick stays a refusing skeleton until one lands.

## 8. Files produced by this lane

- `bannon-clips-all/decoded-select/raw/<tag>/` — full-precision
  decoded JSONs + per-tag `manifest.json` (K26Decode output verbatim):
  spinebuster-50179 (2 clips), jab-40034 (1), cross-40046 (3),
  hook-40001 (1), kick-40031 (3), uppercut-50038 (2), lowkick-50449
  (2), chokeslam1-50199 (2), chokeslam2-50378 (2), chokeslam4-50552
  (2), powerbomb3-50005 (2), powerbomb9-50079 (10). 32 clips total.
- `bannon-clips-all/decoded-select/landed/<hash>.json` — 32 rounded
  copies (t 4dp / q 6dp + move metadata), pick-up-ready.
- `bannon-clips-all/decoded-select/select-manifest.json` — 32 rows
  (motion, name, frames, tracks, source bank, file, bytes).
- This record.

## 9. What this lane did NOT do (boundaries kept)

- No bulk decode run (no `--decodebank` on any bank; 1,287–2,212
  entries skipped per selective call). The bulk decode lane owns that.
- No repo writes, no pushes, no merges, no purchases.
- No VPW2 IK retarget work (separate lane).
- No seam/engine edits — landing steps in §7 are instructions for the
  staging/seam lanes, not edits made here.
- No clip invented, no stand-in presented as the real move: the AKI /
  procedural spinebuster stays a stand-in; the 25 plain strikes stay
  procedural until §7.3 wires the real clips; the GEN_ MoMask clips
  were never used; `F3C1559342931F79` was never claimed as a walk.
- No live-server re-probe of the 8 stock strike clips (no browser in
  this lane) — their live-200 status rests on Lane 2's probe, cited
  as such.

## 10. Addendum — later lanes that touch this record (2026-11-23)

- **Lane F name join (13:38–13:41 UTC, `bannon-clips-all/name-join.md`,
  `name-join-table.json`, 5,988 clips):** validates the linkage this lane
  used — `move-clip-linkage.json` is on main, byte-identical, and names
  2,923 of 5,988 decoded clips (48.8%). Checked this lane: **none** of
  the 9 walk/run loop-scan candidates (§5) and **none** of this lane's 32
  newly decoded clips is in Lane F's table either. The binding constraint
  is the linkage's coverage: it holds clip records for only **26 banks**,
  and the 40000/50000/26000/40900 banks are not among them. Decoding the
  other 25 verified banks is what grows the join — that is the real
  unlock for naming the unnamed clips (including the 9 locomotion
  candidates), alongside the render/eye-check in §7.5.
- **Browser playtest (08:32–08:43 EST, live link, tapping only):** the
  MATCH does not start — wrestlers float in frozen mid-air poses, timer
  stuck, no strike lands, no grapple starts. The phone checks in §7
  therefore depend on the audit lane's match-start fix as well as the
  merge/deploy; they cannot be run against the live build as it stands.
