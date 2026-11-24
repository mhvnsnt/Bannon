# Handoff — North Star lane

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. The North Stars are two indie wrestling games copied for design DNA,
not code — neither has any obtainable files, builds, or code anywhere.

## What this lane did
- **UltraViolence Pro Wrestling** (solo dev Adam): deathmatch logistics — Shot
  Caller, combo/rhythm flow, high spots, Create-A-Weapon — cancelled May 8, 2026,
  no files exist.
- **Neckbreaker** (Steve Masson): physics-driven active ragdoll, no two impacts
  the same, lift as strength-vs-exhaustion, environment as weapon — unreleased,
  no build ever uploaded, dev silent since Oct 10, 2026.
- Feel target in the owner's own words (Nov 19): "everything WWE games have always
  been missing, built on a commercial industry standard — the AKI / 2K / VPW2 /
  King of Colosseum 2 moves and systems, driven by Bannon's physics, with the
  Ultra Violence + Neckbreaker mechanics on top. Shot Caller + Flow ARE that top layer."
- Correction: real Euphoria/Endorphin cannot be bought or licensed by anyone at
  any price — the "mix" is design DNA rebuilt in-house, never the real middleware.
- **Owner's mechanics — 19 systems inventoried:** Apex Forklift carry (**the ONE
  owner-confirmed working system**), Struggle-Lift teeter, 4-Quadrant Release
  Matrix (A slam / B drop / X throw / Y toss — the delivery that is broken),
  botch physics, active ragdoll (runs but looks like marionette puppets),
  Euphoria/Endorphin rebuild plan (docs only), Poise, weapon physics, Dynamic Pin
  + 38-pin catalogue, Modifier Network (claimed, no module found), Shot Caller,
  Flow combo/rhythm, Crowd Momentum, turnbuckle API + corner trap + rope tangle,
  dive tiers, submission struggle + overexertion, visceral selling, GOD WITHIN
  personas + God Mode OS, native grapple limb-lock solver. Counts: **1 working
  today, 9 code-present but unproven/broken in playtest, 7 native/UE-only (not in
  the live build), 1 plan-only.**
- Correction: the live file holds far more than "ring kit + chop only" — forklift,
  lift physics, pins, Shot Caller and Flow bricks are all in it; the failure is
  functional, not missing code.
- **Industry-standard base — 96 rows, 95 distinct items: 8 working live
  (5 partial), 17 decoded/wired but not live, 44 decoded but not wired (biggest
  pile), 27 missing/not started.** Plain reading: decoding is far ahead of wiring —
  **61 items exist as files waiting on a merge, an append, or a wire, not another
  decode.**
- Application plan — base first, then innovations: Gate 0 = performance/playability
  fix; Step 1: #424 merge + engine rebuild + auto-deploy; Step 2: anim-live wire
  live; Step 3: Tier 0 + modes/creation append; Step 4: PR #130 seam; Step 5: stock
  locomotion name join + idle/walk/run + strike/slam library. Then nine
  base→innovation pairs. Top 3: (1) real 2K26 spine buster/chokeslam/powerbomb clip
  + seam + delivery state machine + working touch buttons → Forklift lift +
  Struggle-Lift teeter + 4-Quadrant Release + botch physics on the delivery;
  (2) named 2K26 walk/run/idle + root motion → active ragdoll PD motors;
  (3) 2K26 strike clips landing + working buttons + playable FPS → Poise crumple
  + Flow combos + visceral selling + Shot Caller scoring.
- Contradictions flagged, not resolved: README says Unreal is primary but the web
  build is what the owner plays; CHECKPOINT is two different documents with one
  name; repo public vs private stated three ways; verification log still states
  the superseded sourcing gate.

## What is landed vs what is still workspace-only
- Workspace records: `~/workspace/bannon-north-star.md` (471 lines) +
  `~/workspace/bannon-north-star-lane-base.md`,
  `~/workspace/bannon-north-star-lane-docs.md`,
  `~/workspace/bannon-north-star-lane-mechanics.md` — staged as docs by the
  land-everything sweep.
- **Still owed: fold the North Star findings into the direction addendum**
  (its section 6 reserves this). The direction doc already rode Bucket A into the
  repo — the fold is a follow-up doc update, not a new bucket.
- The mechanics themselves land through their own lanes (fixes bucket, anim-live,
  clips) — this lane is research/design, not code.

## Next step
Fold the findings into the direction addendum. Then work the base→innovation
pairs in order after the merge lands — spinebuster delivery first.

## Owner rules that apply
- **2K26 first, owner's mechanics on top.** Get the original 2K26 stuff working
  first, the industry-standard way 2K26 does it. Only then layer the owner's own
  physics/mechanics on top. Never replace the base 2K26 animation with a stand-in,
  never skip the base layer.
- Study design/systems ONLY from these games — do not copy code or assets.
  UPW animations are OFF-LIMITS (extracted from other companies' titles).
