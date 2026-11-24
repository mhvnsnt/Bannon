# VPW2 Proof Set — clip JSONs (10 moves, 37 clips)

Workdir: `~/workspace/koc2-vpw2-moveside/anim-side-by-side/`
Clips: `vpw2-clips/<wrestler>/<move>__<component>__<side>.json`
Manifest: `vpw2-clips/manifest.json` (move → clip files, anim/file IDs, frames, durations)

## Converter (proven, reused — not reinvented)

`work/vpw2_to_bannon.py` = the Bannon lane's proven `aki_to_bannon.py` v1
(rotation-only FK) with only the stance clip, bank metadata, and gate clip
IDs changed. Validated 2026-11-20: the original converter reproduces the
ground-truth `AKI_STUNNER_P1.json` EXACTLY (worst pose diff 0.0).
VPW2 stance is `0x1A90` — confirmed two ways: OM-y mean 43.15 (matches No
Mercy stance) AND the game's own `move_anim_map.json` labels it
`[Stance] Wrestling`.

Gates on the VPW2 bank (proof-set clips): **G1 PASS** (stance = standing
human), **G3 PASS** (German Suplex pelvis 0.86→0.99→0.56, lean gain 0.24 m),
**G4 PASS** (samplePose round-trip err 0.00005 m), **G5 PASS** (OM-x travel
+344, chest leans forward at impact). **G2**: one documented exception —
Mountain Bomb P1 f3 hand spike is genuine source motion (arm reverses
-38°/frame → +42°/frame in the raw data), same class as the No Mercy
spinning-heel-kick exception. Handedness UNVERIFIED (no left/right labels
in the bank — same as No Mercy; needs footage).

## The 10 moves

| Wrestler | Move | Anims | Notes |
|---|---|---|---|
| Chono | German Suplex | 1938/1939 | Back Strong Grapple |
| Chono | Powerbomb Pin | 1028/1029 | Front Strong Grapple |
| Chono | Bodyslam | 704/705 | Front Weak Grapple A |
| Chono | Camel Clutch | 3536–3545 | Full chain: Base, Loop, Finish Normal, Finish Submit, Finish Breakup |
| Misawa | Tiger Driver | 1132/1133 | Front Strong Grapple |
| Misawa | Frog Splash | 3991 (+3992 pin landing) | No dedicated P2 exists — 3992 is the attacker's pin landing, not a receiver clip |
| Tenzan | Mountain Bomb | 2343/2344 (+2345 attempt) | Moveset points at the *attempt* anim; real pair is attempt−2/−1 |
| Kobashi | Powerbomb | 1290/1291 | Front Strong Grapple |
| Chono | STF (finisher proof) | 3762–3771 | Full chain. VPW2 named-set owner: Nagata (slot 32) |
| Misawa | Emerald Flowsion (finisher proof) | 1740/1741 | Front Maximum Grapple. VPW2 named-set owner: Kawada (slot 2) |

Pairing verified from the game's own `move_anim_map.json` (P1/P2 notes,
same category + move_number, same frame counts except where noted).
Frame-count mismatches inside pairs (renderer lane: align on impact):
Camel Clutch Finish Normal 19f/17f, Finish Submit 40f/39f; Emerald
Flowsion 80f/77f; Frog Splash 15f/7f (pin landing, not a pair).

## Verification (internal stick renders + numeric signatures)

Numeric signatures match each move's physics for 9 of 10 (pelvis arcs,
inversions, end states — see `work/verify_proof_set.py` output):
- Powerbomb P2s: pelvis →1.65–1.73 m, head below pelvis at peak (upside
  down on shoulders), slammed to 0.19–0.52 m. Tiger Driver P2: same shape,
  ends flat 0.15 m. Bodyslam P2: lifted 1.45 m, dropped to 0.19 m.
- Frog Splash P1: pelvis 1.96→2.62→0.97 m, head 0.97 m below pelvis at peak
  (diving). Mountain Bomb P2: →1.65 m, inverted, ends 0.19 m.
- Camel Clutch: attacker pelvis low (0.52–0.64 m), receiver held arched
  (head ~1.0 m above pelvis in loop). STF: receiver on mat (pelvis 0.19 m)
  with hips raised in the stretch; loop holds the arch.
- Emerald Flowsion P2: →1.73 m, head −0.54 m below pelvis (inverted),
  driven to 0.19 m; attacker sits out (0.71 m).
- No floor penetration anywhere (feet min y ≥ 0.048 m).

**WEAK — German Suplex:** the receiver never inverts (head−pelvis min
+0.27 m) and the attacker shows no back bridge. Root cause (measured, not
guessed): the flip is NOT in the v1 channels — pelvis rotation range is
only 22°, all PR rotations decay to ~0 by clip end, the throw travel lives
in the dropped OM-x channel (low-10 travel 16→404), and the MV channels
(130–190-unit motion) are unused by v1. This is the known v1 limitation
(the No Mercy lane never recovered the MV/pivot geometry from the ROM
player code). The clip is a faithful v1 conversion; the flip needs either
decomp-based player RE (VPW2 decomp is asm-only for the player) or
footage-validated root-motion synthesis in the renderer lane. Do NOT ship
the German Suplex side-by-side as "reads correctly" until that lands.

## Finisher mapping — outcome

**f37–f40 are NOT anim IDs** (proven by counterexamples): Kawada HAS
Emerald Flowsion (anim 1740) in his moveset yet his f-values are
[9, 268, 257, 0]; Nagata HAS STF (anim 3762) yet his are [0, 0, 0, 520].
As anim IDs the values map to random strikes/combo finishes. Value
structure (clusters at 256k+small: 257, 268, 513, 520, 769, 771, 1025,
1034, 1281–1290, 2818–2819; mostly zero) suggests packed fields, not a
flat move index — semantics still open (needs the 0280 key file or decomp
code). **This does not block the clips:** STF and Emerald Flowsion exist
as fully labeled VPW2 anims (STF has the complete 10-anim submission
chain), and AKI anims are wrestler-agnostic, so the finisher proofs above
are VPW2's own STF / Emerald Flowsion.

**KoC2 finishers in VPW2 named sets — 4, not 2** (normalized-name match
across all 98 VPW2 movesets; WORKLOG said 2 — discrepancy noted, method
below): STF (Chono's; in Nagata's set, anim 3762), Scorpion Deathlock
(Choshu's; slots 10/54/39/22, anim 3742), Dragon Sleeper (Fujinami's;
slots 28/40, anims 3218/3486), Spiral Bomb (Otani's; slots 85/81, anim
1630). None appears in its own wrestler's VPW2 set. Shining Wizard has no
VPW2 anim at all (absent from move_anim_map).

## Scale-up

`work/resolve_scaleup.py` resolves all 3,631 instances (741 shared +
2,890 VPW2-only) → **2,170 unique anims, 0 unresolved** (1,525 multi-anim
moves, 150 attempt-pattern moves). Converted to `vpw2-clips/anims/` (one
JSON per anim, deduped) + `manifest_full.json` (per-wrestler moves →
anim files). Proof-set anims are duplicated in the per-wrestler dirs by
design (proof set is self-contained).

## Batch validation (scale-up, 2,170 clips)

- Structure: 0 non-monotonic `t`, 0 `dur` mismatches. Scale-up clip for
  German Suplex P1 (27E8) is pose-identical to the workdir proof clip
  (worst diff 0).
- Below-floor joints: 202/2,170 files (worst −0.911 m, Death Valley Driver
  P1 hand). v1 FK has no floor awareness — on bent-over/driving-down moves
  the hands/head swing through the mat. Flagged per-file in
  `validation_flags.json`. Renderer lane: floor-clamp or IK these.
- Teleports (≥1.0 m/frame): 200/2,170 files (worst 1.54 m, 2983 hand).
  Spikes (out-and-back >0.25 m): 283 files. Mostly genuine fast source
  motion (verified class: 65–93°/frame spins) but NOT individually
  verified — spot-check before trusting a flagged file.
- Proof-set anims flagged: STF base P2 (2F09, head −0.141 m — face-down
  receiver's head dips under the mat in the v1 FK), STF Finish Breakup P1
  (2F10: floor −0.266 m + 1.17 m step + 4 spikes — 11-frame quick release,
  fast genuine motion, needs a renderer-lane eyeball), STF Finish Normal P1
  (2F0C, 1.04 m step), Camel Clutch Finish Breakup P1 (2E2E, 1.07 m step),
  Mountain Bomb P1 (297D, 1 spike — the documented G2 exception). The 8
  base-pair proof clips (German, Powerbomb Pin, Bodyslam, Camel Base/Loop,
  Tiger Driver, Frog Splash, Mountain Bomb pair, Kobashi Powerbomb,
  Emerald Flowsion) are all clean.
