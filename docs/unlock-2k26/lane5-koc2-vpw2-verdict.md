# Lane 5 — KoC2 / VPW2 Quality Test: Verdict Report

**Lane:** 5, unlock-2k26 program. **Date:** 2026-12-05. **Workdir:**
`~/workspace/unlock-2k26/lane5-koc2-vpw2/`. **Do NOT merge** — coordinator
verifies on origin, parent merges.

**The order (Mars, 2026-12-05):** KoC2 and VPW2 moves are LOWER priority —
only if they can be made to work as good as the 2K moves. Test whether the
old bad look was bad targeting/extraction, not the source. If they can't
match, report plainly and don't force them in.

## Verdicts (bottom line)

| # | Game | Move | Verdict | Why (one line) |
|---|---|---|---|---|
| K1 | KoC2 | German Suplex | **MATCHES** | Lock-up → throw (receiver inverted over the shoulder) → bridge pin; same shapes as K26 German 7. Already landed in `koc2-chained`. |
| V1 | VPW2 | German Suplex (27E8/27E9) | **MATCHES** | Throw shape matches K26 German 7 (arched receiver over the shoulder, pin). Landed in **PR #682**. |
| K2 | KoC2 | 10-10 Chop | DOESN'T MATCH | Rapid short chops; hands never above 1.06 m (standard 1.43 m), no wind-up or impact arc. Reads as pats. |
| V2 | VPW2 | Chest Chop (22EC/22ED) | DOESN'T MATCH | Attacker's arc is plausible, but the paired receiver (22ED) falls flat on his back and slides 1.05 m — a knockdown, not a chop reaction. Pairing suspect. |
| K3 | KoC2 | All-Out Powerbomb | DOESN'T MATCH | Receiver held upside-down (~147° spine) for most of the move and never lands on his back. File attribution itself is suspect (no move in the MoveBase references files 7149–7154). |
| V3 | VPW2 | Norton Powerbomb (26D4/26D5) | DOESN'T MATCH | Receiver launched 2.69 m up / 2.7 m back and lands vertically head-first, vs the standard's seated carry + flat back landing. |

**2 of 6 match. Both are Germans.** The hypothesis is half-right: the
Germans' old bad look WAS targeting/extraction (re-extracted with correct
2K26 targeting, they match). The chops and powerbombs fail on the SOURCE
shape / pairing, not on targeting — no amount of re-targeting fixes a
receiver who lands on his head or a chop with no wind-up.

## Sample (locked)

| # | Game | Move | Class | 2K standard |
|---|---|---|---|---|
| K1 | KoC2 | German Suplex | grapple/throw | K26 German Suplex 7 (15409) |
| K2 | KoC2 | 10-10 Chop | strike | K26 Reach-Chop (4662, ATK only) |
| K3 | KoC2 | All-Out Powerbomb | slam | K26 Powerbomb 16 (11753) |
| V1 | VPW2 | German Suplex (27E8/27E9) | grapple/throw | K26 German Suplex 7 |
| V2 | VPW2 | Chest Chop (22EC/22ED) | strike | K26 Reach-Chop |
| V3 | VPW2 | Norton Powerbomb (26D4/26D5) | slam | K26 Powerbomb 16 |

## What was re-extracted (fresh, from the real sources)

### KoC2 — `lane5_koc2_convert.py`, v1.2 FK + restored root
- Sources: MVS files from western-heart branch `muse/koc2-raw` (head
  `95bce452`): German 07641–07646, Powerbomb 07149–07154, Chop 06249/06250.
- Two targeting variants, both chained + prepped per `v12_chain_prep.py` /
  `koc2_prep_v12.py`: `mixamo` (Bannon REST) and `neville_ronye` (P1 on
  `rest_2k26.json`, P2 on `rest_koc2_gta.json` — the correct targeting for
  the real 2K26 GLB). Renders use `neville_ronye`.
- Outputs: `out/koc2/<variant>/<move>/<move>__full__{P1,P2}.json`.

### VPW2 — `vpw2_to_bannon_v13.py` (repo copy, v1.3)
- Sources: NPY bank from western-heart main
  `teardown/virtual-pro-wrestling-2/animations/` (27E8/27E9, 26D4/26D5,
  22EC/22ED, 2FDE, 1A90).
- Three targeting variants: `mixamo` (module Bannon REST), `rest_vpw2`
  (`rest_vpw2.json`), `neville_ronye` (`--rest rest_2k26 --rest2 rest_gta`).
  Renders use `neville_ronye`; the PR lands the `rest_vpw2` variant
  (consistent with the converted dir's existing VPW2 files).
- Outputs: `out/vpw2/<variant>/<move>/<move>__{P1,P2}.json`.

## Reproduction check (fresh run vs the repo's prior files)

- **VPW2 reproduces closely.** With `rest_vpw2.json`, fresh vs repo
  `arcade/moveset/data/converted/vpw2/`: pelvis ≤0.10 m, worst joint
  0.13–0.21 m (toe tips). Neville_ronye German P1 vs repo
  `vpw2-clips-v13/neville_ronye/`: pelvis 0.005 m, worst joint 0.146 m
  (fingertip). Same file IDs, same key counts, same durations.
- **KoC2 reproduces in conversion, diverges in prep.** Roots match to 0.0 m,
  frame counts and durations exact, same converter meta. But chained files
  differ up to 0.64–0.96 m (worst joint), pelvis Y up to 0.85 m. Root cause,
  verified from the raw MVS angles: the v1.2 pelvis-height heuristic's
  `|hdiff| ≤ 0.3` threshold is knife-edge — at German phase-1 key 16 the
  torso delta is 1.102 rad (63° bent over), my run's hdiff is 0.258 (lowers
  the pelvis, feet grounded) while the repo's files read 0.33 (keeps rest
  height, feet floating 0.30–0.50 m). The repo's chained files float the
  attacker during the lock-up; the fresh run grounds the feet. The fresh
  run is the more faithful reading of the same source.
- **The repo's `rest_mixamo.json` is lost** (not in any repo; the repo's
  chained KoC2 files used a rest with pelvis 1.085 vs the module REST's
  0.90). Exact mixamo-variant reproduction is impossible without it; it
  does not affect the verdict, which renders the neville_ronye variant.
- **Flip test (VPW2 2FDE Moonsault):** the repo's v1.3 converter flips
  correctly — spine pitch +40° → −171° across 14 frames. The landed
  v3.1 file (`tools/all-clips-100/vpw2-clips/VPW2_2FDE.json`) is constant
  −15.1…−15.5° (no flip). The v3.2 batch was never landed; v1.3 in the
  repo already carries the fix.

## Render setup (what the pictures are)

- **Real models only:** `pac_nxt_neville.glb` (attacker) +
  `finn_balor_2026.glb` (receiver), fetched from Bannon main via the git
  blob API (the contents API caps at 1 MB; the blob API returned exact
  sizes 4,692,900 / 6,215,344 B). **Unflipped.**
- **CORRECTION — `flip_2k26.py` must NOT be applied to the current repo
  GLBs.** Verified by dumping bone heads: the repo's GLBs are ALREADY
  right-side-up (J_Head world z=1.776, J_Foot z=0.099, mesh bbox
  z 0.01..1.69). Running the flip turns the skeleton upside-down (head
  0.347, foot 2.024) while the mesh stays up — that is exactly the
  "melting ribbon" stretch in my first render pass. The flip script's
  premise ("2K26 GLBs ship with an upside-down skeleton") does not hold
  for the GLBs currently in the repo. Renders on the unflipped GLBs are
  clean. (The driver docstring's "MUST be pre-flipped" line is stale for
  these files.)
- **Real ring:** `assets/ring/bannon_ring.glb` (mat top z≈0.01, centred at
  origin) imported by a lane copy of the driver (`render_lane5.py`,
  `--ring`); the stock driver renders only a plain mat plane.
- **Same camera for every render of a move:** `--cam-dist 3.2 --target-z
  1.0 --lens 35 --center 0.5 --ring <ring>`; `--cam-height 1.5` except
  k1_german and v3_powerbomb at `0.9` (at 1.5 the camera sits at the top
  rope's height and the rope fills the frame — blank tan frames; at 0.9
  the sightline passes between the ropes). Frames sampled by move phase
  (lock-up / apex / landing / end), not by fraction — the clips have
  different structures, so fraction matching misaligns the phases.
- **2K standard:** K26 baked position clips (`k26-direct/1.1.0`), expanded
  to the driver's 26-joint set (`expand_k26.py`, rest-measured ratios),
  then resampled 30→60 fps by key duplication (`resample60.py`, exact
  poses — see the driver bug below).
- **LIMITATION — the K26 baked `pose` is pelvis-pinned.** The pelvis is
  exactly [0, 0.90, 0] on every key of every K26 clip; the real hips
  motion lives unused in `bones` (J_Hips ty −1.17…+0.05). Consequence in
  the standard renders: the bodies do not travel and the pin phase floats
  (~0.9 m up). The SHAPES are correct and comparable; the placement is
  not. Pelvis-height metrics for the standard are therefore meaningless
  and are replaced below by feet-peak (throw height). This is a defect of
  the baked standard, not of the test clips.
- **DRIVER BUG found (render_clip_blender_v3.py, static-copy check):**
  `key_at()` uses the Blender frame number as a key index. The K26 clips
  are 30 fps (216 keys over 7.17 s → frames 1..431), so every rendered
  frame past the key count is a static copy of one early frame (verified:
  s_german_0217/0244/0271/0298/0406 identical md5). The first standard
  renders were wrong past frame ~216 for exactly this reason. Fixed for
  this lane by resampling the standards to 60 fps (key duplication);
  the driver itself needs the fix for any 30 fps clip.

## Numeric comparison (metres; test vs 2K standard)

| Move | Feet peak, receiver (test / std) | Receiver head min (test / std) | Hand-to-waist, lock-up (test / std) |
|---|---|---|---|
| K1 KoC2 German | 1.85 / 1.95 | 0.06 / 0.47 | 0.44 / 0.71 |
| V1 VPW2 German | 1.79 / 1.95 | 0.22 / 0.47 | 0.45 / 0.71 |
| K3 KoC2 Powerbomb | 1.80 / 1.63 | 0.00 / 0.17 | 0.37 / 0.59 |
| V3 VPW2 Powerbomb | 2.69 / 1.63 | 0.24 / 0.17 | 0.55 / 0.59 |
| K2 KoC2 Chop | R-hand peak 0.83 / 1.43, reach 0.36 / 0.75 | — | — |
| V2 VPW2 Chop | R-hand peak 1.18 / 1.43, reach 0.51 / 0.75 | — | — |

Spine inversion (0° upright, 180° upside-down): K26 Powerbomb 16 VIC is
inverted >150° for 5 keys (brief flip, then lands); KoC2 Powerbomb P2 is
inverted >150° for 34 keys and stays ~147° through the end (never lands);
VPW2 Powerbomb P2 is inverted >150° for 5 keys (like the standard) but is
launched 2.69 m up / 2.7 m back. KoC2 Chop hands oscillate 0.35–1.06 m
(rapid multi-chop, ~10 cycles); K26 Chop winds up to 1.34 m then strikes.

Durations: KoC2 German 2.72 s / VPW2 German 0.37 s (22-frame throw
fragment) vs K26 German 7.17 s (setup + throw + pin hold). The VPW2 German
is a throw-only fragment — it matches as a throw, but a full move needs a
setup/pin from elsewhere.

## Per-move verdicts (with evidence)

### K1 — KoC2 German Suplex: MATCHES
- `sbs_k1_german.png` (lock-up / apex / landing / end). Lock-up: attacker
  behind, hands on waist — cleaner than the standard's frame-1 setup.
  Apex: attacker bridged, receiver inverted with legs up — the same shape
  as the K26 apex (receiver inverted, legs straight up, attacker
  bridging). Landing/end: the pin hold (receiver's legs stay up).
  Feet peak 1.85 m vs 1.95 m. Already landed in
  `arcade/moveset/data/converted/koc2-chained/` — no new PR.

### V1 — VPW2 German Suplex (27E8/27E9): MATCHES
- `sbs_v1_german.png`. Lock-up: attacker behind, arms around the waist.
  Apex (frame 11): receiver arched backward over the attacker's shoulder,
  bodies connected. End (frame 21): both down in the pin. Feet peak
  1.79 m vs 1.95 m. **Landed in PR #682** (below). Caveat: 0.37 s
  throw-only fragment.

### K2 — KoC2 10-10 Chop: DOESN'T MATCH
- `sbs_k2_chop.png`. The source itself is a rapid multi-chop (hands bob
  0.35–1.06 m, ~10 cycles over 259 keys; left-hand peak 1.06 m at keys
  231–236 only). The attacker's arm never rises to chop height and there
  is no wind-up / impact arc; in the renders the attacker stands with
  arms down while the receiver leans back. The conversion is faithful
  (source shoulder/elbow deltas 0.70 / 1.26 rad) — the move itself is a
  different, smaller strike than the 2K Reach-Chop. Not forced in.

### V2 — VPW2 Chest Chop (22EC/22ED): DOESN'T MATCH
- `sbs_v2_chop.png`. The attacker's arc is plausible (R-hand 1.18 m vs
  1.43 m standard), but the paired receiver (22ED) falls flat on his back
  by frame 15 and slides 1.05 m backward (pelvis 0.97 → 0.20 m) — a
  knockdown, not a chop reaction. The same fall is in the repo's own
  converted `vpw2_chest_chop__P2.json`, so it is the source/pairing, not
  my run. The 22EC/22ED pairing is suspect (22ED may belong to a heavier
  strike); the move-name attribution cannot be verified from the NPY
  manifest (no names in it).

### K3 — KoC2 All-Out Powerbomb: DOESN'T MATCH
- `sbs_k3_powerbomb.png`. The receiver is upside-down with legs straight
  up through the lift, hold, and release (spine ~147° for most of the
  236 keys; head min 0.00 m) and never lands on his back; the attacker
  ends upright while the receiver ends inverted — the pair doesn't
  cohere as a powerbomb. The v12 chain's `p2_prep` also mis-detects the
  flip window for this move (fires on the opening crouch, frames 1–16).
  Attribution suspect: a MoveBase scan (file02006.bin from the raw
  branch) finds NO move referencing files 7149–7154, so the "All-Out
  Powerbomb" file attribution itself is unverified. Not forced in.

### V3 — VPW2 Norton Powerbomb (26D4/26D5): DOESN'T MATCH
- `sbs_v3_powerbomb.png`. The receiver is launched 2.69 m up and 2.7 m
  back (P2 root to −2.7 m) and lands vertically head-first (frame 71:
  inverted, head down, legs up, attacker standing apart), vs the
  standard's seated carry and flat back landing in front of the attacker.
  The inversion timing matches the standard (5 keys >150°), but the
  launch and the head-first landing do not. Same shape in the repo's own
  converted `vpw2_norton_powerbomb__P2.json`, so it is the source, not
  my run. Not forced in.

## PRs

### PR #682 — VPW2 German Suplex (27E8/27E9) — MATCHES, landed
- **PR:** https://github.com/mhvnsnt/Bannon/pull/682 — open, mergeable.
- **Branch:** `lane5-vpw2-german-suplex`.
- **Head SHA:** `5f253eac7905fc9c0976058ab6bf0c02a7cc680d`.
- **Base SHA (main at push time):** `5d3e64f20a43ee02a9c51142f3bf992c9f89272d`.
- **Files (verified on origin, blob SHAs + sizes match local):**
  - `arcade/moveset/data/converted/vpw2/vpw2_german_suplex__P1.json`
    (21,476 B, blob `67d0082fbb9ff05cc79cef814c966f4a8c215732`)
  - `arcade/moveset/data/converted/vpw2/vpw2_german_suplex__P2.json`
    (21,676 B, blob `6b0da12402182e0a157ea3f5a21f08a144c96a63`)
- **Variant landed:** `rest_vpw2` (consistent with the converted dir's
  existing VPW2 files; reproduces the repo's conversion to pelvis
  ≤0.10 m). The `neville_ronye` variant (the one rendered against the
  2K standard) already exists in
  `tools/animation/anim-retarget/clips/vpw2-clips-v13/neville_ronye/` and
  was not overwritten.
- **Not merged by the lane** — coordinator verifies on origin, parent merges.

No PR for K1: the KoC2 German is already landed in
`arcade/moveset/data/converted/koc2-chained/` (and the neville_ronye
variant in `koc2-clips-v12/neville_ronye-full/`). The lane's finding is
that the existing file is validated against the 2K standard. (Note: the
fresh run differs from the repo's chained/neville_ronye files by up to
~0.75 m in bent-over frames — the pelvis-height heuristic branch flip
above. The fresh run grounds the feet; the repo's floats them. I did NOT
overwrite the repo's files with the fresh run; that call belongs to the
coordinator/parent.)

## Blockers / untestable

- None for the six sample moves. All six were re-extracted, rendered, and
  judged on the real models + real ring.
- Secondary: VPW2 Jumping Dropkick (0x2E3E) was downloaded but has no
  baked 2K dropkick to compare against, so it stays out of the primary set.
- Open questions (not blockers, flagged for follow-up):
  - KoC2 powerbomb file attribution (7149–7154): no MoveBase move
    references them; the "All-Out Powerbomb" name is unverified.
  - VPW2 chest-chop pairing (22EC/22ED): the receiver's knockdown
    reaction suggests 22ED may belong to a heavier strike.
  - The K26 baked `pose` pelvis pin and the render driver's 30 fps
    static-copy bug (both documented above) should be fixed upstream —
    they affect every 2K-standard render, not just this lane.

## Lane workdir (evidence)

- `VERDICT-REPORT.md` (this file), `PR-V1.json`
- `sbs_k1_german.png`, `sbs_v1_german.png`, `sbs_k2_chop.png`,
  `sbs_v2_chop.png`, `sbs_k3_powerbomb.png`, `sbs_v3_powerbomb.png`
  (phase-aligned side-by-sides, 2K standard left / test right)
- `renders/` (all individual frames), `out/koc2/`, `out/vpw2/` (fresh
  conversions), `std/` + `std60/` (expanded + 60 fps 2K standards)
- `lane5_koc2_convert.py`, `diff_koc2.py`, `measure_moves.py`,
  `expand_k26.py`, `resample60.py`, `assemble_phase.py`,
  `render_lane5.py`, `render_all_lane5.sh`, `push_lane5.py`
- `mvs/`, `npy-bank/`, `models/` (Neveille + Balor GLBs, ring),
  `prior/` (repo prior work), `phases/` (repo phase files)
