# 2K26 combat engine: the wiring + the four blockers

Working-game program, lane (a)/(a2). The ENGINE half of the 2K26 combat
wiring; the data half (150 baked clips + converter tools + early brick/doc
versions) already landed in PR #352. This PR updates the four #352 files to
their rev-5 versions (strict supersets — verified: 0 origin-only map keys,
0 K26 clips lost, brick gains the rev-3 pin-gate removal + rev-4 hardening
+ rev-5 startAttack wrapper) and injects the rev-5 brick into both engine
files at the current head.

## What is in here

**`tools/retarget/bricks/BANNON_K26_COMBAT.js` injected into both engine
files** (canonical source in this PR; the injector is
`tools/retarget/inject_k26_combat.py`, 14 anchor-count-guarded edits):

- **10 grapple positions**: POWERBOMB (the game's own native phase clips),
  CHOKESLAM, VERTICAL_SUPLEX, BACK_SUPLEX re-bound to the 2K26 clips;
  POWERBOMB_3, POWERBOMB_16, CHOKESLAM_2, CHOKESLAM_4, SUPLEX_11,
  DOUBLE_CHOKESLAM added. 2K26 is the base: a K26 binding overrides any
  mocap a brick put on a position — but never the player's own saved
  equip in localStorage `BANNON_GRAPPLES`.
- **5 strike pins** (the eye-checked strikes only), by NAME and by
  LIMB+TRAJECTORY — the clip IS the motion, so any move with the same limb
  + trajectory gets the same 2K26 clip: (LEFT HOOK, HOOK) → the left hook
  for SCORPIO HOOK, BODY HOOK, GAZELLE HOOK, CHECK HOOK, LIVER SHOT;
  (RIGHT CROSS, OVERHAND) → the overhand for OVERHAND BOMB, HAMMERFIST
  (ground moves excluded); (ELBOW, HOOK) → the back elbow for LEAD ELBOW.
  The chop stays name-only ('Knife-Edge Chop' — no CHOP limb exists, and
  it is right-handed); the sliding clothesline pins to the derived running
  name 'RUNNING SCORPIO LARIAT' (+ 'RUNNING LARIAT'). Pinned in the
  resolver AND in `combat_clip_map.json` (score 99, exact — 15 entries),
  with exact contact phases set in `__authoredHits` at resolve time.
- **Reversals**: motion-40 (punch) + motion-825 (kick) REV clips play on
  the defender when `__tryReversal` succeeds; the paired 825 victim clip
  plays on the attacker.
- **Hurt reactions**: clothesline victims only (the 5 paired VIC clips).
- **`wireClips2K26()` is finally called** (via
  `BANNON_RETARGET.wireClips2K26` — the retarget brick is an IIFE, so the
  bare call silently misses). Before this the seam still returned
  `{ok:false, reason:'retarget-pending'}` at runtime.
- **BANNON_WARM** prefetches the 150-clip K26 pool at match start.

**The blockers, fixed** (all base-engine bugs, not model defects):

1. **BANNON_REACH shoulder regex** (one line): `J_Shoulder_L/R` never
   matched — punch scale clamped to the 0.78 floor on EVERY 2K26 character.
2. **VULNERABLE + pin 3-count** (follow-up #4, ported from the
   v2-playtest-fixes lane, PR #241): VULNERABLE drops idle/walk; a pin
   3-count declares the winner via the guarded 1600 ms delayed path.
3. **Submission tapout declares the winner** (same guarded pattern).
4. **AI reversal roll once per attack** (follow-up #5, ported): the 90 ms
   interval rolled ~25x per attack at 1fps (~95% reversal).
5. **Crossing-based hit registration**: the `p in [0.42,0.58]` window was
   skipped outright at ~2fps. Hits now fire when the phase interval
   [prevP, p] crosses the contact.
6. **Victim LIFT sync**: the victim's LIFT phase came from `grabTimer`
   (includes the ~0.5 s stage-1 hold) — now from the attacker's
   `stateTime`.
7. **Grapple watchdog + downed-fighter safety** (ported from PR #241):
   6 s wall-clock per grapple stage, 8 s wall-clock in non-ragdoll `down`
   with hp left → getup. KO'd stay down.
8. **Limb/traj default for library moves** (run 4b): the JSON library's
   moves carry no limb/traj, and `startAttack` crashed on
   `move.limb.includes('KICK')` AFTER setting the attack state — so
   `poseAttack` then threw every frame until HEAL quarantined
   `updateProcedural`, poisoning the finisher + pin. `startAttack` now
   defaults the fields on the move object itself (covers `poseAttack` +
   `registerHit`, which read the same object); `poseAttack` gets a
   belt-and-braces local guard.
9. **Pin gate fix** (run 5, brick revision 3): the resolver pin was gated
   on a grapple-position manual-equip check (`resolveGrapPos` on the move
   + the saved moveset) — a category error for strikes, which silently
   skipped the pin whenever the fighter's seeded set had the bogus
   position. The gate is removed from `pinResolver` (the grapple bindings
   carry their own manual-equip exception). A strike equip is a choice of
   capture for the same motion, and the 2K26 capture is the base.
10. **Pin wrapper hardening** (run 6, brick revision 4): the overhand +
    lariat still showed a stale `_k26LastClip` in run 6 with the gate
    removed, while hook/elbow/chop pinned correctly. The working theory
    is a mid-match re-wrap (the variant brick's comment anticipates
    re-runs of either pin function, and a re-wrap outside this one would
    shadow exactly the moves AKI matches) — but both inner pins run once
    at init in the code, so the theory is UNPROVEN. Revision 4 defends
    both ways: the wrapper propagates `__akiPinned`/`__variantPinned`
    (mirroring the variant brick, so a re-run returns early), and the
    per-frame ticker re-asserts the pin if the flag is ever lost. The
    run-7 harness carries a direct-resolver probe (calls
    `__resolveMoveClip` for all 5 moves + samples the flags at strike
    time) to settle which clip actually played.
11. **Resolve the clip at attack start** (run 7, brick revision 5): the
    run-7 probe returned the right K26 clip for all 5 moves (the
    re-wrap theory is DEAD), yet the overhand's moveClip stayed null
    and the lariat's came up "Climbing A Rope" — those attacks never
    reach poseAttack's per-frame resolution. `startAttack` is the choke
    point for ALL attacks, so the brick now wraps it: after the original
    returns true, the pinned resolver runs once and the clip lands on
    the move object before any pose path runs. poseAttack's
    re-resolution stays idempotent. The run-8 harness carries a
    resolver call log to record exactly what happens during each
    attack (called? matched? threw?).

## Verification

- All 14 injector anchors count-1 in both files at the push-time head;
  every script block parses (0 syntax errors, module script excluded).
- Re-injected onto the post-#400 engine (continuous pose-drive
  proportions): the brick references no #333-era mechanism, and #400's
  changes are downstream of clip application (two of them protect clip
  authority — the H_* helper exclusion and the two-pass rescale).
- VM Playwright, mobile 412×915, 2x CPU throttle, 375 KB/s: single-clip
  eye-check on a real 2K26 GLB, strikes at range, grapples, finisher, pin
  declare — see the lane report + video.
- **Run history (honest):** run 7 (rev-4): EYE/Grapple/Finisher/
  PIN-DECLARE PASS, strikes 2/5. Run 8 (rev-5): 3/3 eye checks OK
  before the page crashed under VM load 40 — grapple/strikes/finisher/
  pin never ran. Run 9 (rev-5): page crashed twice during boot under
  VM load 77 / 857 MB free — killed, no result. **Run 10 (rev-5,
  this build's brick, base 81593c0f): 1476 s, 9/12 required checks
  PASS** — BRICK, ROSTER, PREVIEW, WARM, EYE 8/8, GRAPPLE_TABLE,
  GRAPPLE, GRAPPLE_K26, FINISHER all PASS; strikes landed 3/5 (up
  from 2/5 — hook/overhand/elbow landed, all 5 fired with the correct
  K26 clip, so the rev-5 resolver fix is proven; chop whiffed at gap
  0.36, lariat whiffed — the lariat needs root motion, a follow-up).
  PIN did NOT prove on this build: the CPU never started a pin in
  the 30 s window at 0.6 fps (run 7 proved the identical declare
  code at 2.15 fps — the failure is AI starvation upstream of every
  line this PR changes, not a declare regression). A targeted
  pin re-probe is owed when the VM is quiet. TAPOUT: minigame
  undrivable by the harness (as in run 7); branch verified in the
  served page. Video: VM `~/bannon-k26-test/evidence2/run10/video/`
  + eye PNGs; run-7 proof cut at `~/bannon-k26-test/proof/`.
- **Base note:** this PR's engine files were re-injected onto the
  push-time head (fc0e9de4); the 81593c0f→fc0e9de4 engine delta is
  roster data + the arena-parts brick only — no combat/pose code —
  so run 10's brick verification stands.
- **Honest limits**: no real WWE 2K26 gameplay footage exists in the
  workspace to side-by-side against — the comparison video pairs our
  in-browser play with the Blender renders of the same source clips, and
  says so plainly. The tapout declare is pattern-verified (the identical
  guarded path the pin proves in-browser); the submission minigame itself
  could not be driven end-to-end by the harness.
