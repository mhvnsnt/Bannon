# Lane (d) — Custom Mechanics: DESIGN

Base: K26 combat engine PR #438 (branch muse/k26-combat-engine-pr2, fe6b2e52,
base fc0e9de4). Build target: the #438 engine files (fetch438/, verified
byte-identical to origin 6/6). Re-base onto merged head when #438 merges.

Sources (the spec): docs/controls_and_mechanics_spec.md (repo, Mars's words
+ Gemini elaboration — Gemini parts are NOT his words) and
~/workspace/bannon-controls/CONTROLS_SPEC.md (composition + provenance).
Build ONLY what those specs document. Proposals are flagged, never presented
as Mars's word. Conflicts are excluded, not resolved by guessing.

Rule (banked owner law): the ability layer CALLS existing combat/physics
code — startAttack / registerHit / triggerKnockdown / applyDamage /
exitRagdollToGetup / move2D / performTaunt — never reimplements combat maths.

## 0. Verified present — NO code (documented in the PR body)

| # | Mechanic | Evidence in the #438 engine |
|---|---|---|
| C2 | Reversal prompt (Y glyph over head) | v154 module (~L42200): `◇` glyph projected over the player's head during the reversal window; __tryReversal with mistimed lockout + AI rolls. |
| C5 | 5 sig + 5 fin slots | pickEquipped(f,'SIGNATURE'/'FINISHER') cycles equipped slots (L15071); moveset model is 5+5 (MOVESET_2K.md); signature spends 50 + banks a finisher, finisher fires at 100 or banked (L15455-15500). |
| C6 | Momentum fills from moves + reversals + taunts | Hit +7.5/5 (L12619), combo +4 (L12435), reversal +16 (L42231), taunt +7/9, impact-taunt +5 (L15141/15147). |
| C7 | Signature fills a finisher slot | L15460: `p.momentum-=50; p._finBank=min(3,+1)`; banked finisher spends below 100 (L15485). |
| R1 | Apex position stick | Implemented + verified in-harness (MDICKIE_QUEUE.md); craneStick flick -> BANNON_APEX.cmd. Do not redo. |
| R6/R7 | Struggle mash, exertion | Implemented. Do not redo. |

## 1. C8 — Signature meter fills 50% faster (PARTIAL -> uniform rule)

The hit path ALREADY embodies it (L12617-12619, v154 comment: "the SIGNATURE
half of the spirit meter fills 50% faster (owner spec) — gains below the
50-point signature threshold are boosted", 7.5 below 50 vs 5 above). The
other in-match gain sites do not. This lane extends the SAME rule to all
in-match gains via one helper in the brick:

  window.__momGain(f, amt) = (f.momentum||0) < 50 ? amt*1.5 : amt

Sites (7 splices, defensive ternary so a missing brick degrades to the old
amount instead of throwing inside registerHit):
- combo +4 (L12435), hit +7.5/5 -> __momGain(attacker,5) (L12619, same
  behaviour, single rule), run +dt*9 (L13666), rope rebound +22 (L13680),
  impact-taunt +5 (L15141), taunt +7/9 (L15147), reversal +16 (L42231).
- NOT touched: momentum decay (L5112), spends (sig -50, finisher =0/=100),
  Crowd momentum (universe/sim, L44866/44890), payback/ability momentum
  (L766xx — ability effects, not meter fill), universe-mode momentum.

## 2. C9 — STUN (yellow gauge, tap to shrink, LB to rise)

Mars: "A stun mechanic when u are knocked down that makes a small circle
gauge that gradually decreases as u tap buttons and helps u get up faster
and decrease the yellow stun bars, which lets u move and control ur
character again and u can get off the ground after ur not stunned anymore
by pressing LB."

CURRENT STATE (measured): v154's yellow ring gauge reads downTimer, which is
only ever set by the corner module (tree-of-woe/rope-drape slumps, 1.0-1.2s).
Normal ragdoll knockdowns never set downTimer, so the gauge never shows and
__stunMash never helps. The real get-up is ragdoll downRest > _restNeed
(1.3 x stamina x hp x self-hurt) or the _groundT > 2.6s backstop, both
funnelling through exitRagdollToGetup. This lane makes the stun REAL:

- On knockdown detection (ticker in the Fighter.prototype.update wrapper —
  updateProcedural is NOT called while ragdoll, so the ticker must wrap
  update like the watchdog brick does): set f._customStun = { t, max, daze }
  where t = _restNeed mirrored from the engine's own formula
  (1.3 * stamFactor * hpFactor * (1 + selfHurt*0.45)), so the stun clock
  matches the natural rest the engine already computed. downTimer is zeroed
  on init so the v154 gauge (downTimer-driven) hands over cleanly — one
  gauge, the brick's, is ever visible.
- The gauge drains by TIME (dt) and by MASHING (any face button tap -0.14s,
  the v154 __stunMash value, extended by wrapping __stunMash to also drain
  _customStun.t). Yellow ring over the head (46px SVG, same geometry as
  v154 so any overlap is invisible), projected via worldJoint('head').
- While _customStun.t > 0 the fighter CANNOT rise: exitRagdollToGetup is
  wrapped and returns without rising. (All rise paths funnel through it:
  stage-4 rest, _groundT backstop, watchdog.)
- Once the gauge clears: the PLAYER stays down until LB (the ZONE button —
  the engine's documented LB equivalent — or TAB on keyboard) is pressed;
  the CPU rises on its own once clear (the AI "presses LB"). The LB-rise
  branch is spliced at the top of the zone button's fire handler (one
  splice covers touch + keyboard TAB, which dispatches the same button).
- Safety: if down-time exceeds 8s (the watchdog's own threshold), the rise
  is allowed regardless — a fighter can never be stuck down. KO'd fighters
  (hp<=0) are untouched by the gate.
- Pin interaction: pins hold the victim down; the stun gate only delays
  rising, never forces it — no conflict. Playtest check item.

## 3. C10 — DAZE (purple gauge, longer, groggy)

Mars: "a daze meter similar to the stun meter but that lasts longer and
makes the person who is dazed groggy for a longer time than a stun, and it
has a purple circle gauge bar instead of the yellow one."

- Same system as stun, purple ring (#b26bff), duration 2.2x the stun clock.
- Recovery inputs = stun's (tap to shrink, LB to rise) — PROPOSAL per
  CONTROLS_SPEC (Mars didn't specify daze recovery separately). Flagged.
- TRIGGER (implementation decision — Mars didn't specify one; the mechanic
  itself is his, the trigger is not documented anywhere): a knockdown while
  the fighter was ALREADY rocked (rockedT > 0) or in 'stun'/'stumble' state
  dazes instead of stunning. This is the engine's own escalation path
  (applyDamage: "FOLLOW-UP while rocked -> the drop"), so the daze marks
  the harder drop. No separate finisher rule: finishers usually land on an
  already-rocked opponent, so they daze through this rule.
- GROGGY: after rising from a daze, _groggyT = 3s: move speed x0.6 (via a
  move2D wrapper scaling ix/iz — the engine's own movement function, not a
  reimplementation). No reversal block while groggy (not specified — the 2K
  "stunned can't reverse" rule applies to the stun state, and groggy is not
  stun). Documented as a scope decision.

## 4. C11 — Ground fighting (fight, move, grapple, strike from the ground)

Mars: "U can fight and move and grapple and strike while u are in the
ground, and when standing."

CURRENT STATE: playerAttack AND startAttack both refuse down/ragdoll, and
the touch handler swallows every action-button tap while down into
__stunMash. There is no ground-fight path at all.

Design (all three verbs, all through existing combat code):
- GATE: ground fighting is available when down AND the stun/daze gauge has
  CLEARED. While stunned, face buttons mash the gauge (C9). Once clear, the
  same buttons fight. The touch handler's down-gate is spliced to ask the
  brick: stunned -> mash + consume; clear -> fall through to playerAttack.
  playerAttack is the choke point for keyboard (J/K/L call it directly), so
  its down-guard is spliced the same way (stunned -> mash; clear -> ground
  branch). One brick function serves both paths.
- STRIKE (X/A = jab/cross/kick while down): up-kick / ground elbow. Range
  check (dist <= 1.1m), face the opponent, impulse the striking limb on the
  ragdoll (V.ftR/V.haR — the ragdoll IS the animation), then
  window.__registerHit(f, move) with a complete move object (limb/traj/
  height/power set — registerHit reads move.limb.includes, so no missing
  fields). Damage, block, knockback, momentum all come from registerHit.
  Out of range = a visible leg kick that whiffs (impulse, no hit).
- GRAPPLE (B/grab while down): leg-grab trip. Range check, face opp, leg
  impulse, then __registerHit(f, tripMove) for the damage/reaction
  (cat THROW so it pierces block, height LOW, power 30) + opp.triggerKnock-
  down(f.dir, 1.0) for the reliable drop (the trip's authored effect — the
  engine drops opponents through triggerKnockdown in every grapple deliver).
- MOVE (stick while down, stun clear): CRAWL. The update ticker reads the
  brick's own stick state (own listeners on #joystick + WASD/arrows — joy
  and keys are lexical in the input IIFE, not on window) and applies a
  small per-frame impulse to the ragdoll pelvis toward the stick direction.
  Slow by construction (impulse 0.03*V2IMP/frame). Player only; the CPU
  rises once clear instead of crawling.
- Cooldown: 0.5s between ground attacks (prevents mash-spam becoming a
  blender; the mash input while stunned is separate and unaffected).
- AI: CPU ground-fighting is NOT in this PR (the AI brain would need a
  ground-fight decision; the player path is the verifiable piece). Noted
  as a follow-up.

## 5. C3 — Taunts 4+1 per direction

Mars: "there will be crowd taunts, opponent taunts, wake up taunts. Like
2k. 4 for each, and a 5th for each if u use the button modifer (LT)."

CURRENT STATE: BANNON_TAUNTS gives each fighter ONE taunt per direction
(4 slots from a 19-clip catalogue, deterministic per fighter, overridable
via localStorage bannon_moveset_slots). performTaunt(dir) plays kit[dir].

Design:
- The brick builds a 5-slot kit per fighter per direction: kit5Of(f) ->
  {up:[5], left:[5], right:[5], down:[5]}. Slot 1 = the fighter's existing
  kit entry (equipped override respected). Slots 2-5 = deterministic draws
  from BANNON_TAUNTS.catalogue() (19 clips), distinct within a direction;
  the 20th draw necessarily repeats one clip (19-clip catalogue) — the
  repeat lands on down[4] (the LT 5th of down), documented.
- SELECTION (proposal mechanism — Mars specified 4+1, not HOW the player
  picks which of the 4; CONTROLS_SPEC §3 proposes tap-to-cycle): tap a
  D-pad direction = slot 1; tap the SAME direction again within 1s = cycle
  2 -> 3 -> 4 -> 1; LT + direction = slot 5. LT = RUN button (heldBtns
  ['run'], the LT equivalent — 2K26: LT = run) or 'R' key
  (window._runKeyHeld). Flagged as PROPOSAL in the PR body.
- INTEGRATION (no BANNON_TAUNTS rewrite): the brick wraps window.
  performTaunt (outermost — BANNON_TAUNTS wrapped it first with __bt).
  On call: compute the index, resolve the entry, set f._tauntKit[dir] =
  entry (mutating the fighter's own cached kit, so BOTH performTaunt's
  kitOf read AND BANNON_TAUNTS' inner wrapper begin() see the selected
  entry), then call the original. The announce label, impact/strike mode,
  momentum and animation all follow the selected entry with zero changes
  to the taunt module.
- The D-pad IS the taunt cluster (4 touch buttons) + keyboard 't' +
  direction — both call performTaunt, so both get 4+1 through the wrap.

## 6. C15 — Busted open / Cut Value (stretch, small)

Mars: "a bloodshed or blood state that only activated at certain points
when a hit or attack does just enough or a random critical amount of damage
to the head or face and causes the opponent to be cut or gashed... blood
gradually becomes more flowing and messy as they take face or head damage."

CURRENT STATE: a cumulative-probability blood system exists (applyDamage:
head hit + impact>150 + head parts>60 -> chance to set isBleeding +
"BUSTED OPEN!" announce; blood decals drip). The RANDOM-CRIT half exists;
the hidden Cut Value accumulator ("just enough" damage) does not.

Design (one splice in applyDamage's blood block): when _struckPart==='head',
opp._cutValue += impact (raw impact units); when _cutValue crosses 1200
(~6-8 solid head strikes) and !isBleeding -> isBleeding = true + the same
announce. The probability path is untouched (both routes to busted-open
coexist, exactly as Mars worded it: threshold OR random crit). Bleed
escalation ("gradually more flowing") is the existing decal drip; no new
visual system in this PR.

## 7. C1 — Full Xbox layout on mobile (PHASE 2, separate PR)

Mars: every Xbox button on screen, uncluttered, transparent UI, hide/show
button, pause menu with A-select / B-or-pause-back.

CURRENT STATE: floating joystick + craneStick (apex) + 6 action buttons
(jab/cross/kick/grab/special/block) + 4 pills (zone/run/mod/tag) + taunt
cluster. Missing vs the spec: A/B/X/Y diamond labelling, camera joystick
(no manual camera control exists on touch), RB (no Instant Recovery /
climb / carry button — RB's 2K26 functions are spread across zoneAction),
pause button, hide/show controller button.

DECISION: C1 is a UI + input feature at least as large as the mechanics
above (camera control code, RB function wiring, CSS/HTML layout rework).
It ships as its own PR after the mechanics PR lands, so the mechanics are
verifiable without the layout change in the way. The mechanics in this PR
are input-agnostic (they ride the existing buttons: zone=LB, run=LT,
mod=RT, action buttons, taunt cluster) and work under either layout.

## 8. OUT of this lane (explicitly)

- R8 tap-vs-hold grapple strength — CONFLICTS with 2K26 X-vs-A; needs
  Mars's word. The 2K26 base stands.
- R2 Shot Caller live input, R3 Ghoul input, R4 reversal 5-segment mapping
  — no binding documented; proposals only, needs Mars's word.
- §4 dodge inputs — PROPOSAL only; Mars hasn't specified them.
- C13 pacing options — match-options menu; separate UI work.
- C14 surface damage, C16 anatomical hitboxes / Point of Attachment —
  physics lane territory (surfaceImpact already exists in applyDamage).
- R5 combo scoring — pending, blocked on execution-risk go-ahead.
- Pin re-probe, chop reach, lariat root motion — combat lane follow-ups.
- C12 every position — moveset data covers it; no new inputs.

## 9. Implementation — files + splices

New files (canonical sources, Data API push):
- tools/retarget/bricks/BANNON_CUSTOM.js — the brick (IIFE, follows the
  K26 brick pattern: wraps + ticker + window.BANNON_CUSTOM stats).
- tools/retarget/inject_custom.py — anchor-count-guarded injector (both
  engine files; aborts if any anchor count != 1 in either file).
- docs/CUSTOM-MECHANICS.md — this design, condensed, for the repo.
- BANNON_v150.html + BANNON_v150.src.html — injected (brick + splices).

Splices (all anchors verified count==1 in BOTH files at survey time;
re-verified by the injector at build time):
1. custom-brick: after `// === BANNON_K26_COMBAT — END ===` + `</script>`
   (brick loads after K26, after v154, after BANNON_TAUNTS).
2. registerHit-exposure: between registerHit's closing `}` and
   `function applyDamage...` — `window.__registerHit = registerHit;`
   (belt-and-braces; window.registerHit already exists as the global fn,
   but the brick prefers __registerHit and falls back).
3. action-gate: the v154 mash line in the .act-btn press handler ->
   brick gate (stunned: mash + consume; clear: fall through).
4. playerAttack-ground: the `if (!p || p.ragdoll || p.state==='down')
   return;` guard -> brick ground branch when down.
5. zone-lb-rise: top of the zone button fire handler -> LB-rise branch.
6. mom-gain x7: the C8 sites (see §1).
7. cut-value: inside applyDamage's blood block (see §6).

Brick wraps (no splices needed):
- Fighter.prototype.update (ticker: stun/daze init + drain, gauge DOM,
  crawl, groggy decay; __custom flag; loads before the watchdog, which
  wraps outside it).
- Fighter.prototype.exitRagdollToGetup (rise gate).
- Fighter.prototype.move2D (groggy speed x0.6).
- window.__stunMash (also drain _customStun.t).
- window.performTaunt (4+1 selection).
- window.__momGain (helper for the C8 splices).

## 10. Verification

Static: injector anchor audit (both files) + syntax check (check_syntax.cjs
pattern from the combat lane) + brick node --check.
Live (VM playtest, GATED on mem avail >4GB sustained — do NOT launch into
a saturated VM; queue behind a quiet window):
- Stun: knock P1 down, gauge appears (yellow), mashing shrinks it faster
  than time alone, LB rises once clear, no rise while stunned.
- Daze: knock P1 down while rocked, purple gauge, longer clock, groggy
  slow move after rising.
- Ground: while down + clear, X = up-kick (opp hp drops, registerHit
  path), B = trip (opp goes down), stick = crawl (position changes).
- Meters: momentum gains below 50 are 1.5x (spot-check via bridge read).
- Taunts: D-pad tap cycles 4, LT + D-pad plays the 5th (announce label
  changes; _tauntKit[dir] changes).
- Cut Value: repeated head strikes eventually set isBleeding determin-
  istically (probe _cutValue growth).
- Video proof: real matches, phone conditions 412x915 throttled.
