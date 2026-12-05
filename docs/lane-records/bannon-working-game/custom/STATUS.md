# Lane (d) — CUSTOM MECHANICS ON TOP — STATUS

Workdir: `~/workspace/bannon-working-game/custom/`
Repo: mhvnsnt/Bannon, branch muse/web-upgrade. Data API only; branch only, NO merges.
Base: K26 combat engine PR #438 (branch muse/k26-combat-engine-pr2, commit fe6b2e52,
base fc0e9de4) — NOT merged yet at lane start. Build against #438 branch files;
re-base onto merged head when #438 merges (re-verify anchors + base SHAs at push time).

## Checkpoint log (update after EVERY completed step)

- [x] STEP 0 — Lane start 2026-11-22 ~22:35 EST. Read combat/PLAN.md (a2 DONE,
  PR #438 landed ~03:2x UTC; run 10: 9/12 checks PASS, strikes 3/5 w/ correct
  K26 clips, PIN unproven in run 10 / proven run 7, TAPOUT undrivable by harness).
  Read ~/workspace/bannon-controls/CONTROLS_SPEC.md in full (spec source #1).
  gh CLI not logged in — Data API via api_push.py token loader is the path
  (same as combat lane).
- [x] STEP 1 — DONE 2026-11-23 ~03:38 UTC. Live head muse/web-upgrade =
  834b723da1da03721e83b5356c28925c559618f2 (moved past b8f81790). PR #438
  state=open, NOT merged, head fe6b2e52, base fc0e9de4. Spec source #2
  fetched (docs/controls_and_mechanics_spec.md, 20016 B, blob e0e480318679)
  and READ — Mars's verbatim passages confirm C1–C16 as CONTROLS_SPEC
  summarized them; Gemini "Contextual Virtual Gamepad" parts are NOT his
  words (flagged in CONTROLS_SPEC §6). All 6 #438 branch files verified:
  combat lane's local copies match origin blob SHAs 6/6 (git hash-object),
  copied to custom/fetch438/ as the build base.
- [x] STEP 2 — DONE 2026-11-23 ~04:0x UTC. Read K26 brick + K26-COMBAT.md +
  inject_k26_combat.py (brick/injector pattern understood) and surveyed the
  #438 engine files. DESIGN.md written. Key survey results:
  * C2 reversal prompt DONE (v154 glyph over head); C5 5+5 slots DONE
    (pickEquipped cycles equipped slots); C6 momentum-from-reversals+taunts
    DONE (+16 reversal, +7/9 taunt); C7 sig-banks-finisher DONE
    (_finBank max 3); C8 PARTIAL (hit path has the 7.5/5 boost, other gains
    don't); C15 PARTIAL (random-crit blood exists, no Cut Value accumulator).
  * C9 stun gauge is DEAD for normal knockdowns: v154's gauge reads downTimer,
    which is only set by the corner module (1.0-1.2s) — ragdoll KDs never set
    it. __stunMash only helps corner slumps. The real get-up is ragdoll
    downRest/_restNeed + _groundT 2.6s backstop -> exitRagdollToGetup.
  * No 'dazed'/'groggy' state exists anywhere (C10 is new). No ground-fight
    path (playerAttack + startAttack both refuse down/ragdoll).
  * window.registerHit IS callable (top-level fn in its script block; other
    bricks wrap it) — ground strikes call it directly. Exposure splice still
    added as belt-and-braces (__registerHit).
  * All splice anchors verified count==1 in BOTH engine files.
- [x] STEP 3 — DONE 2026-11-23 ~04:1x UTC. Brick
  stage/tools/retarget/bricks/BANNON_CUSTOM.js written (28,995 B; stun/daze
  core + gauge rings, LB rise, ground fighting, crawl, taunts 4+1, __momGain,
  window.BANNON_CUSTOM API + stats()). Injector
  stage/tools/retarget/inject_custom.py written (14 anchor-count-guarded
  edits, --check mode, idempotence guard). Doc
  stage/docs/CUSTOM-MECHANICS.md written (condensed DESIGN.md). Injected
  into patched/ copies of both #438 engine files (+32,094 B each, identical
  delta). NOTE: one exec session died mid-injection (v150.html injected,
  .src.html not) — verified by listing, re-ran; the injector's idempotence
  guard skipped the done file and injected the other.
- [x] STEP 4 — DONE 2026-11-23 ~04:2x UTC. Static verification ALL PASS:
  * Injector anchor audit: 14/14 anchors OK in BOTH files.
  * node --check on the brick: OK.
  * check_syntax.cjs on both injected files: 293 script blocks each,
    0 errors (module-skipped=1, same as combat lane pattern).
  * Splice presence: every splice x1 per file; K26 BEGIN/END markers intact
    x1; __momGain 9 lines/file (7 sites + def + comment); _cutValue 3;
    diff shows exactly 9 replaced lines (7 mom + action-gate + playerAttack
    guard), everything else pure addition. Line count 130716 -> 131387.
  * Brick smoke test test_brick.cjs (Node harness, stubbed engine globals):
    ALL assertions pass — hooks all armed; __momGain 1.5x below 50 / 1x at
    50+; kit5Of 5/distinct per direction, slot 1 = base kit; tap cycle
    0-1-2-3-0, LT -> slot 5, slow tap resets; stun init + mash shrink +
    time drain + LB-rise gate (blocked while stunned, player waits for LB,
    CPU rises on its own); daze 2.2x clock on knockdown-while-rocked +
    groggy 3s + 0.6x move2D; groundFight mash/hit (via registerHit)/
    trip (opp down)/whiff; gateDownButton consume/fall-through; stats().
    Two review catches verified NOT bugs in the real code: kit5Of caches
    _tauntKit5 (no slot-1 drift) and tick() nulls _customStun after setting
    groggy (no _groggyDone reset needed). One test assertion fixed (daze
    max is 2.2x the ~0.9s stun base, not >2.5s absolute).
- [x] STEP 5 — DONE 2026-11-23 ~04:2x UTC. Re-base check: PR #438 still OPEN,
  NOT merged, head fe6b2e526a8f unchanged, mergeable=true. muse/web-upgrade
  head moved to f9494263af9efe76b1a40af5520d659f98d2be1e (was 834b723d) — but
  the build base is the #438 BRANCH, and all 6 #438 branch blobs re-verified
  SAME at push time (a1dfbec5 / 579b6350 / 30bb5306 / 5e0a7ac4 / d6aed786 /
  0fd51c3b). DECISION: push a STACKED PR with base muse/k26-combat-engine-pr2
  (do NOT duplicate #438's diff into a PR vs muse/web-upgrade); merges after
  #438. No re-injection needed.
- [x] STEP 6 — DONE 2026-11-23 ~04:3x UTC. PR #448 OPEN
  (https://github.com/mhvnsnt/Bannon/pull/448), branch
  muse/custom-mechanics-pr, 1 commit 359628d9cc40a8b7ccf57a0ff47288abf1803f9c,
  parent fe6b2e526a8f (#438 branch tip), base muse/k26-combat-engine-pr2
  (STACKED on #438 — merges after #438). 5 files: 3 added, 2 modified,
  0 deleted. Mergeable=true. All 5 blobs verified on origin byte-identical
  to local (git hash-object == origin blob SHAs 5/5). PR body flags the
  proposals (taunt selection, daze trigger, daze recovery inputs), lists
  verified-present C2/C5/C6/C7, notes the live playtest as pending/gated.
- [ ] STEP 7 — VM playtest — QUEUED (not launched; see below). Harness
  playtest_custom.cjs WRITTEN + syntax-checked (723 lines, adapted from
  combat lane's playtest_k26.cjs: same boot/menu/select/fight flow, phone
  conditions 412x915 throttled, video recording, per-phase report flush).
  18 required checks (BRICK, ROSTER, STUN_GAUGE/MASH/LB_BLOCKED/LB_RISE,
  DAZE, DAZE_GROGGY, GROUND_READY/STRIKE/TRIP/CRAWL, METERS_RULE,
  TAUNTS_KIT5/CYCLE/LT5, CUT_VALUE, CUT_BLEED) + 2 optional (METERS_HIT,
  DAZE_SLOW). Deploy + launch instructions are in the harness header.
  GATE READINGS 2026-11-23 ~04:31-04:36 UTC: mem avail 8600 -> 7054 ->
  4598 MB in ~5 min (falling; another lane is running a Playwright
  Chromium + verify-euphoria.cjs RIGHT NOW, load 9.10, disk 99% / 3.0G
  free). Gate is >4 GB SUSTAINED + no other lane running a browser — NOT
  MET (trending down through the gate with an active browser run).
  Per the task instruction ("queue behind a quiet window rather than
  burning runs into a saturated VM"), the playtest was NOT launched.
  LAUNCH (when quiet): 1 SSH call to deploy (mkdir
  /var/www/bannon-k26-test/custom-test + symlink asset dirs from the parent
  + scp patched/BANNON_v150.html in — ~9 MB, no asset copy, no nginx
  change; served at /bannon-k26-test/custom-test/BANNON_v150.html), then
  NODE_PATH=/dev/shm/bannon-pw/node_modules node playtest_custom.cjs on
  the VM. Re-check mem twice a minute apart + `ps aux | grep -i chrom`
  empty before launching.

## Scope (from CONTROLS_SPEC.md — Mars's words only; proposals flagged, never presented as his word)

IN (Mars's words, self-contained, on top of combat):
- C9 STUN: yellow circle gauge over head when knocked down + stunned; tap face
  buttons to shrink; LB to rise once clear.
- C10 DAZE: purple gauge, longer, groggy. Recovery inputs = stun's (PROPOSAL).
- C11 Ground fighting: X/A/B while grounded = strikes/grapples from your back.
- C6 Momentum fills from reversals too (extension of 2K26 meter fill).
- C8 Sig meter fills 50% faster than finisher meter (tuning).
- C3 Taunts 4+1 per direction (4 crowd / 4 opponent / 4 wake-up + 5th on LT).
  Selection mechanism = tap-to-cycle PROPOSAL (1s window), flagged as such.
- C1 Full Xbox layout on mobile (every button on screen, transparent UI,
  hide/show button, pause menu A-select / B-or-pause-back). Large UI piece —
  scope after reading the current touch code.
- C2 Reversal prompt (Y icon over head) — verify/complete vs combat brick.
- C5 5 sig + 5 fin slots — verify present (2K26 model); wire if missing.
- C7 Signature fills a finisher stock — verify present; wire if missing.

OUT (not this lane):
- R8 tap-vs-hold grapple strength — CONFLICTS with 2K26 X-vs-A; needs Mars's word.
- R2 Shot Caller live input, R3 Ghoul input, R4 reversal 5-segment mapping —
  no binding documented; proposals only, needs Mars's word.
- §4 dodge inputs — PROPOSAL only, Mars hasn't specified.
- C14 surface damage, C16 anatomical hitboxes/lift physics — physics lane.
- R5 combo scoring — pending, blocked on execution-risk go-ahead.
- C12 every position — moveset data covers it; no new inputs.
- C13 pacing options — match-options menu; only if time remains after core.
- C15 busted open / blood — Cut Value system; only if time remains after core.
- R1 Apex stick — already implemented + verified in-harness; do not redo.
- R6 struggle mash, R7 exertion — already implemented; do not redo.
- Pin re-probe, chop reach, lariat root motion — combat lane follow-ups, NOT mine.

## Rules
- Ability layer CALLS existing combat/physics code; never reimplements combat maths.
- Nothing is "perfected" until Mars says so — never use that word in any report.
- NEVER deploy the branch's root index.html (stale v116). Land PRs only; no deploy.
- VM playtest gate: mem avail >4 GB SUSTAINED. Scratch test dir, never /bannon-v3/.
- SSH only via the HTTP CONNECT tunnel; one attempt, retry once after a pause.
