# Handoff — Audit lane (done) + Fixes staging lane (done)

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. Both lanes done 2026-11-23. Audit record:
`~/workspace/bannon-audit-all-broken.md` (417 lines). Fixes under
`~/workspace/bannon-audit-all/fixes/` (19 files). Fixes staging record:
`~/workspace/bannon-fixes-2k26/RECORD.md`.

## What the audit lane did
- **44 unique new findings** beyond the 5 known playability breaks + 14 performance
  causes; 12 lag causes ranked; phone vs browser playtest reconciled; sourcing
  route map; fix outcomes.
- **35 fixes authored + proven, headless test 187/187 pass** (13 fragments, 76 text
  edits, 2 span deletions, splice script, test harness, spliced output engine;
  whole-engine compile check 287 script blocks pass, zero new failures).
- Contents: 4 play-blockers — bell gate (reset needs 3 consecutive ticks, running
  entrances ring by the 60-second ceiling, breakout announces instead of dying
  silently, watchdog announces a stuck match), pin + submission actually ending the
  match (1.6 s deferral, regen can't resurrect a fallen fighter), PLAY AS P2 routing
  (inputs resolve the player-controlled fighter instead of hardcoding fighter 1),
  soon-type gate (Ladder, Casket, Inferno flipped live since they really work; other
  five refuse with a clear message) — plus 11 feel fixes, 8 cosmetic/dead-code fixes,
  12 lag patches (teardown disposes physics bodies, trimesh bake to boot idle, tron
  redraws at 10 Hz, four eager JSONs lazy).
- Settled traces: white pixel block = untextured square smoke points growing to 2 m
  (now soft dot texture with size cap); no-crowd cause = old crowd hidden before the
  new one finished building (now hides only after successful build — deeper cause,
  whether the build itself fails, still open with live checks listed); HUD overlap =
  CREATE button + autopilot chip sharing the same corner + match HUD never hiding
  behind the menu (both fixed); **referee appearing/disappearing is BY DESIGN,
  not a bug.** Foreground-props cause still NOT settled — live checks listed,
  nothing guessed.
- Specced not authored (5): count-out, dead banners, TLS, RAW 2K branding, referee
  wiring — plus partial specs for props trace, deeper crowd cause, floating T/LB labels.
- Gated: referee (no already-done source anywhere, VM fetch only route), count-out
  (owner call), TLS (VM work), branding (branding lane).
- Merge-ready: all 76 edit anchors occur exactly once in the combined
  playability+performance engine, zero name collisions; splice order playability →
  performance → audit splice; fails loudly on any miss.
- Caveat for the merge job: teardown dispose assumes the fighter root holds only
  per-fighter assets — shared model assets must be checked to still render after
  a rematch.
- Still owed live after landing: phone proofs (pins/subs ending matches, PLAY AS P2
  driving the right fighter, bell ringing within seconds of entrance ending, crowd
  visible, no white block in entrances, version labels agreeing) + lag measurements
  + props/crowd/labels live checks.

## What the fixes staging lane did
- Authored 5 playability bricks (touch-deliver, grapple-deliver, strike-window 36/75
  → **75/75**, strike-clips ANIM_LIVE v1.1 — 8 landed stock strike clips by real
  manifest hashes; 25 plain strikes stay procedural, never faked; locomotion
  skeleton — root-motion math proven on real 2K26 powerbomb clip, J_Root travels
  exactly 0.3787 m, refuses gracefully with no real loco clip) + 9 performance
  patches + PWA files + 5 step docs. Honest grounding: **2K26's gameplay code is
  NOT in hand** (~0.2% decoded; no grapple state machine, hit detection, input
  buffer, locomotion, loader, streaming, shader, lighting, or camera code).
  The 2.5 s input-gate ceiling is the lane-3 value, not a 2K26 value.
- Applied the owner's forklift corrections exactly: grapple-deliver v1.1.0
  (auto-advance + 3 s auto-deliver + wall-clock force-open ALL STRIPPED; player
  delivers only via ZONE; AI still auto-delivers), touch-deliver v1.1.1 (2.5 s
  ceiling is input-only, opens the BUTTON, never delivers; buffer remembered/
  acknowledged, never auto-fired). **STRUGGLE-OUT brick NEW (brick 6, lands WITH
  grapple brick):** held fighter hits/kicks the CARRIER to break out (real hits
  through engine hit path + strain + AI victim breaks out); carrier cannot strike
  during a carry (hands occupied); face button delivers a move, never a strike.
- Real bug found by flipped tests: lift timer sawtoothed 0→0.68→0, gate never stayed
  open (old auto-delivery masked it) — fixed.
- **Tests ALL GREEN: playability 111/111 (was 89/89), lane-1 14/14, lift harness
  8/8, performance 45/45 (was 43/43).** COMBINED SPLICE PROVEN: playability then
  performance on same engine — 16/16 markers exactly once, final engine 6,622,245 B,
  clips v1.1.0 present / v1.0.0 absent, NO anchor collisions.
- Streaming reconciliation: P0-1/2/3/4, P1-6/10, P2-15 follow the design; P1-11 gap
  flagged (settle compile timed +4000 ms, not gated on the bell — follow-up, needs
  bell trigger location); P2-14 (defer non-boot JS) doesn't exist yet; menu-to-match
  crowd swap M-1b still undefined. P1-6 bob wrap is now edit #25 in the performance
  splice (was manual); sw.js fixed (boot pair + default arena pinned, fighters load
  on first use). Workflow runs both splices after the anim-live splice, then all
  four fixes tests, before the integrity gate, with fail-closed checks.

## What is landed vs what is still workspace-only
- STAGED, ready for the parent to push: FIXES bucket (35 files) → AUDIT bucket
  (17 files: 13 fragments + splice + test + RECORD + SPECS, at
  `tools/bricks-2k26/audit/`) → PLAYTEST bucket (28 files: fix coordinator lanes
  A–F). Push order: FIXES → AUDIT → PLAYTEST.
- NOT staged (proof artifacts only, do NOT push via connector): the spliced engines
  `BANNON_v150.auditfix.html` / `.src.html` (5,669,475 B each) and the lane
  `.html` / `.src.html` pairs in `bannon-playtest-fixes-staging/` — workspace proof
  only, like the anim-live engine. The `__pycache__/*.pyc` files are junk.
- The audit splice still needs folding into `merge-424.yml` (fix coordinator owns it).

## Next step
Push FIXES → AUDIT → PLAYTEST, fold the audit splice into the workflow file,
prove the three-way combined splice, then the live phone proofs listed above.

## Owner rules that apply
- No automatic delivery, EVER. Held fighter hits/kicks the carrier while struggling
  out. Carrier cannot strike during a carry. Face button delivers a move, never a strike.
- Refuse what can't be proven — never fake. Count-out is an owner call; do not build
  it until he calls it.
- The referee popping in and out is by design, not a bug — do not "fix" it.
