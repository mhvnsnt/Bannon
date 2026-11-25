# Handoff — Fix coordinator (fix everything, 2K26 first)

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. Owner order 2026-11-23 09:19 EST: "fix everything using the real
commercial and industry standard WWE 2K26 stuff and anything else that'll help."
Owner callout 2026-11-23 09:43 EST applies here too: nothing is "missing" until
the already-done source hunt has run; only an exact concrete blocker counts
(exact file, location, unlock step — no vague labels).

## What this lane did
- Priority order: (1) match-never-starts (entrance→fight transition, timer start,
  wrestlers landing on the mat); (2) real clips in the match (deploy clip files
  WITH the engine, call registerAll() at match load, bridge on by default, chop
  plays a chop clip); (3) strikes/grapples landing — builds on the FIXES bucket,
  does NOT redo it; (4) locomotion/feet (root motion applied, feet planted by
  bending legs, never bind pose as stance, +π yaw, Mixamo-to-J_ name map, clip
  authority until state change, stop/fade finished mixer clips, stop rig_*
  renaming); (5) camera + bloom + entrance camera; (6) referee — data fix ONLY
  from real source files, the rejected FIXED GLBs must NOT be used; (7) branding
  (Bannon not RAW 2K), white block, props not obscuring wrestlers, crowd visible,
  HUD overlap + HUD hidden behind menu, version labels consistent + build stamped,
  dev buttons out of the player flow; (8) TLS flagged as a VM/hosting step, not a
  code fix.
- Rules: say which game's real code each fix came from; refuse what can't be proven
  with real clips/code, never fake; headless-proven with test numbers.
- Record: `~/workspace/bannon-playtest-fixes.md` (90,913 B, updated 2026-11-23 15:54).
  Honest tail: still NOT there yet — real 2K26 walk/run/idle (no named clip found
  yet — the VPW2 fallback and the 2K19 stopgap are not the base), chokeslam/
  powerbomb receivers (attackers only until the eye-check), the 9 plainest strikes'
  banks, the referee's real textures (VM fetch owed), and https on the site (VM step).
- Took the audit lane's 35 fixes as-is (reconcile, don't duplicate) and folded them
  into the bucket ordering.

## What is landed vs what is still workspace-only
- The FIXES bucket (35 files, staged, ready to push) is the first fix delivery.
- The AUDIT bucket (17 files, staged) and PLAYTEST bucket (28 files, staged) are
  this lane's follow-up deliveries — push after FIXES.
- Staging area with per-lane repo variants (NOT yet in merge-prep buckets — the
  parent assembles the follow-up bucket from these):
  `~/workspace/bannon-playtest-fixes-staging/` — A-match-start (bell settle + pin
  guard), B-clips (clips match-load brick), C-skeleton, D-rootmotion, E-camera
  (bloom/entrance), F-branding-hud, G-sourcing (staged 2K26-priority clip JSONs).
- **OWED — workflow file:** the audit splice step is NOT folded into
  `merge-424.yml` yet (only anim-live + fixes splices). This lane owns adding it
  before the workflow file goes out. Splice order: playability → performance →
  audit. The combined splice must be proven the same way the playability +
  performance combined splice was (16/16 markers exactly once).
- **OWED — live proofs after landing:** phone proofs (pins/subs ending matches,
  PLAY AS P2 driving the right fighter, bell ringing within seconds of entrance
  ending, crowd visible, no white block in entrances, version labels agreeing) +
  lag measurements + props/crowd/labels live checks.
- Caveat for the merge job: teardown dispose assumes the fighter root holds only
  per-fighter assets — shared model assets must be checked to still render after
  a rematch.

## Next step
Assemble the follow-up bucket from the staging lanes, fold the audit splice into
the workflow file, prove the combined splice, then push order: FIXES → AUDIT →
PLAYTEST → follow-up bucket → workflow LAST.

## Owner rules that apply
- 2K26 first, owner's mechanics on top. Never replace the base 2K26 animation
  with a stand-in, never skip the base layer.
- Refuse what can't be proven — never fake a clip, a move, or a fix.
- The rejected referee FIXED GLBs must NEVER be used or landed.
- The forklift corrections stand: NO automatic delivery, EVER. The hold lasts
  until the PLAYER delivers via ZONE or the opponent struggles out. It is the HELD
  fighter who hits/kicks while struggling — they hit and kick the CARRIER.
  Carrier strikes during a carry are NOT in scope.
- Done means the owner opens the live link and the match starts, the clock runs,
  strikes and grapples land, and feet stay on the mat.
