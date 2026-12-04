# SHOWCASE MATCH — TOXIN vs LOCOMOTIVE: MATCH DESIGN

**Status: DESIGN ONLY — UNTESTED.** Written 2026-11-21 ~17:18–18:30 EST by the
match-build child (9226256a) under the flag boundary: no clone, no git in repo
content, no build, no Playwright/test, no push/PR/deploy. Engine facts below
were read from `BANNON_v150.src.html` (web-upgrade snapshot ~15:18 2026-11-21,
80,993 lines) and from the GitHub API (branch HEAD, PRs, module files). The
brick (`bannon_showcase_match.js`) parses clean under `node --check` — that is
a syntax parse only, not a run. **Nothing here has been played, built, or
deployed. It is untested until the parent integrates it after Mars's go-ahead.**

Mars's order (2026-11-21 ~17:05): the two perfected characters fight a full
match that feels like WWE 2K26, in the full 2K26 ring/arena/barricades/crowd
reskinned to Bannon's stuff, with Bannon's controls + mechanics on top. The
match video IS authorized — he explicitly asked to see it, overriding the
showcase hold for this match only. Models stay as they are — no restyling.

Base state at design time (all verified this run):
- `muse/web-upgrade` HEAD was `87b5a42a` (post-#222) when this design
  started; it has ALREADY moved since — `25eb65fb` (merged #239, GTA
  Ronye + Kray-Z head/teef) at ~18:25. **Re-verify the head at
  integration time** (the integration note says how) — do not splice
  onto a stale base.
- `src/modules/manifest.json`: TWO modules — `editor.js` (modules[0]),
  `canon_model_alias.js` (modules[1]). New modules append as modules[2].
- Src/dist drift claim CORRECTED by the parent lane ~18:35: the "2,751
  lines deleted by a fresh build" figure is WRONG — byte-verified at
  HEAD `87b5a42a`, the dist IS the src with the two modules inlined
  (delta 11,184 B = modules minus marker). Landing runs
  `build_web.cjs --check` first and rebuilds if clean, hand-splicing
  (+N/-0) only as a fallback. See `INTEGRATION_NOTE.md` §1.

---

## 1. The fighters

| | P1 — TOXIN | P2 — LOCOMOTIVE |
|---|---|---|
| Canon key | `TOXIN` | `LOCOMOTIVE` |
| Real man | Sting | Matt Bloom / Albert 1999 |
| Roster (src) | "Toxin · NWC", striker, NWC stable (The NWC, Independent Variables) | "Locomotive · Straight Shooter", powerhouse, The Straight Shooters |
| Colors (CHAR_META) | col `0x0d1a0d`, accent `0x66ff00` (venom green) | col `0x2a1a0d`, accent `0xcc4422` |
| Finisher (FINISHER_MOVES) | **THE OVERDOSE** — strike | **THE DERAILMENT** — grapple, SPINEBUSTER, slam |
| Signature | *Not authored* — see §7 | *Not authored* — see §7 |
| Models | 7 attires on the 2K26 175-joint rig, merged via PR #222 (head 87b5a42a). Canon alias `TOXIN → STING` is LIVE in `canon_model_alias.js`, so picking TOXIN loads the Sting GLB as the default attire. Verified in the merged #222 dist = current HEAD (parent ~18:20): **STING is a `CHAR_MODEL_DEFAULTS` key; TOXIN is NOT** — the alias is load-bearing. | 7 attires in PR #269 (`muse/wave3h-bloom`, OPEN + CONFLICTED, head ba9df6d7). Wired under its OWN canon key (`key: LOCOMOTIVE` in `src/data/model_sources.json` on that branch — no alias needed). Default per the #269 bio: **Albert 1999** ("the TRUE default"). Attires: Albert 1999 (ring1), Albert 2000 (entrance1), Giant Bernard (entrance2), Tensai 2012 (ring2) + 3 more GLBs (Prince Albert 2K18, Prince Albert TNA, Albert Kanetaru). **LOCOMOTIVE is NOT a `CHAR_MODEL_DEFAULTS` key on current HEAD** — its default lands with #269. |
| Perfection lane | Toxin perfection (16176e9a) — re-verify / re-convert on the PR #264 Euler fix; moveset from WCW/nWo Revenge (AKI) + 2K data + 2K26 library. Also owns the Sting strike showcase (Mars ~17:07). | Locomotive perfection (a5e4de95) — FIRST perfected character; all 7 attires onto 2K26's real 175-joint rig, moveset from No Mercy/WM2000 + 2K + 2K26 library. The TEMPLATE every other character follows. |

**Wiring rule (binding):** the match wires to the CANON KEYS (`TOXIN`,
`LOCOMOTIVE`) and resolves models through `charModelFor()` at `startFight`
time — user binding > `CHAR_MODEL_DEFAULTS` > canon alias — exactly as the
engine's own `applyCharModels()` does. **No GLB paths are hardcoded anywhere
in the brick. Never a bare `CHAR_MODEL_DEFAULTS` lookup:** 
`CHAR_MODEL_DEFAULTS['TOXIN']` returns nothing (TOXIN is not a key — the
alias is what resolves it), and a bare lookup would silently skip Toxin's
model entirely. The brick calls `charModelFor()` only, and preflight
guards + logs a missing key. When the perfected models/movesets land, the
match picks them up with zero changes. If either fighter has no real model
row at `play()` time,
the brick REFUSES to start (fail closed — a showcase must never open on a
procedural body), with the reason in `status()` and a corner status-line
message. Override `{allowProcedural:true}` exists for parent testing only.

**No restyling.** Attires default (no `p1Alt`/`p2Alt` override): Toxin's Sting
default, Locomotive's Albert 1999. Mars customizes models himself later via
the customization system — the match never re-skins, re-tints, or re-morphs
either man.

---

## 2. How a match works in this engine (verified)

All references are to the src snapshot (`repo_BANNON_v150.src.html`).

### 2.1 Setup → bell

1. **Select** writes `window.MATCH_SETUP = { p1Name, p2Name, p1Alt, p2Alt,
   p1Control, p2Control, matchType, ... }`. The showcase writes this directly
   (no select screen needed): `p1Name:'TOXIN', p2Name:'LOCOMOTIVE'`,
   `matchType:'ONE_ON_ONE'`, `p1Control:'YOU'`, `p2Control:'CPU'`
   (demo/video mode: both `'AI'`).
2. **`startFight()`** (~17254) rebuilds the fighters from `MATCH_SETUP`:
   `Fighter` objects with name/moves from the character key and look from the
   alt key; `applyCharModels()` → `applyChosenModels()` → `dressFighter()`;
   HUD names set; `BANNON_ENTRANCE.play(p1)` fires (P1 only — see §4.1);
   `gameState='fight'`; `startRound()` (skipped for `__PREVIEW_BUILD`).
3. **`startRound()`** (~16512) reads `MATCH_RULES` (defaults
   `{time:'INF', rounds:'SINGLE', koWin:false}` — one fall, no time limit,
   KO off). It asks `BANNON_PHASE.roundStart(round)`: round 1 returns `true`
   ("we own the announcement until the bell") and the bell is HELD for the
   presentation.
4. **`BANNON_PHASE`** (~65600–65760) is the bell owner. The bell rings when
   BOTH men are inside the ring (`ringReady()`, read off real positions —
   "readiness is a condition, not a clock"), after a 1500 ms announcer beat
   (`ANN_MS`). Failsafes: 3000 ms with no entrance started (`ARM_MS`),
   60 000 ms hard ceiling (`CEIL_MS`) — "a bell that never rings is
   unrecoverable". The bell announces `'FIGHT'` and dispatches
   `'bannon:bell'`. Before the bell, combat is a BREAKOUT (`PRE_BELL`):
   bodies can brawl, clock and rules stay off (`__officialMatch === false`).
   `combatActive()` is true in `PRE_BELL`/`OFFICIAL`; `officialMatch()` only
   after the bell.
5. **Entrances** are real: `BANNON_ENTRANCE.play()` (pyro window 6.5 s, tron
   name, saved per-character timeline via `BANNON_ENTRANCE_EDITOR`),
   `BANNON_WALKOUT` (entrances walk the real ramp; wraps `startFight` /
   `endMatch`; winner celebrates with `state='taunt'`), `BANNON_BROADCAST`
   (directed entrance/victory camera shots via `window.__camShot`, blended
   on top of the match camera). During entrances, `BANNON_PRESENT` is
   SILENT — nothing announces, no exceptions.

### 2.2 In the match

- **Camera** — `updateCamera()` (~14560): default `CAM_CFG.mode 'broadcast'`
  (WWE 2K AAA broadcast cam — stationary hard-cam side, tracks X with heavy
  mass, auto-zoom on proximity, cameraman breathing, punch-spring FOV recoil
  on impacts). `'action'` mode circles perpendicular. The showcase asserts
  `'broadcast'`. Entrance/victory shots blend via `__camShot` without
  replacing the camera, so shake, punch spring, dolly and FOV keep working.
- **HUD** — `updateHUD()` (~15353): `p1-hp`/`p2-hp` bars (+ delayed ghost
  bars), stamina bars, `p1-mom` momentum bar (`.full` at 100), round pips,
  timer (`∞` by default). `finisherReady` flashes at momentum ≥ 98.
  `subMeter` is the 2K26-style oscillating-needle minigame (needle + green
  escape zone + tap hint). `grappleHUD` names the current hold.
- **Controls (Bannon's, 2K26 scheme)** — left joystick to move; face grid:
  ◇ DODGE/REV, □ LIGHT ATK, ✕ HEAVY ATK, ★ FINISHER, △ STRIKE+, ○ GRAB;
  pills: RB (ZONE — context exit/climb/whip/pin), RUN (ropes), MOD (power /
  reposition); crane stick repositions in grapples and drives flip/twist
  mid-air; taunt cluster. Keyboard: WASD move, SHIFT run, J light, K heavy,
  L grab, G grapple, SPACE finisher, Z/Tab/E escape, V submission, P pin.
  The showcase changes NO controls.
- **Signatures / finishers** (~15290–15350): MOD + jab at 50+ momentum =
  signature (spends 50, banks a stored finisher, max 3 in `_finBank`);
  MOD + special at momentum 100 (or a banked finisher below 100) = the
  named finisher. Grapple finishers run the real grab → named-position lift
  → delivery physics (`execGrappleMove`); strike finishers are named
  max-power shots. Equipped sig/fin (moveset slots, `bannon_moveset_slots`)
  win over the `FINISHER_MOVES` default. Both announce with
  `{kind:'signature'}` / `{kind:'finisher'}` → the ONE lower-third.
- **Health model** — `BANNON_MATCHRULES` (~60400): health REGENERATES like
  2K/MDickie (4 s untouched, 4.5%/s, 55% ceiling — "a beaten man stays
  beaten, he just is not dead"). Zero health is NOT a finish by default:
  `koWin:false`, and the `declareWinner` intercept REFUSES KO wins (loser
  revived to 8% hp, "HE BEATS THE COUNT"). Falls, submissions and
  count-outs finish matches — not the meter. The showcase keeps this:
  one fall, infinite time, KO off.
- **Referee** — `BANNON_REF.canCount(v)` (ref up AND clear sightline to the
  pinned shoulders) gates the pin count; bumped/blocked ref = no count.
- **Crowd** — `window.crowdReaction(intensity)` is the global hook the
  engine already calls on big spots. The 2K crowd brick adds
  `BANNON_CROWD_2K.cheer()` / `setHeat()` / waves.

### 2.3 The finish — and the bug this brick fixes

**PIN** (`startPin`, ~19604): LoS-gated count (1.5 s beats, scaled by the
pin's speed), rope break, illegal-pin wave-off, roll-up expiry, near-fall
run-in hook. On the 3-count: `victim.hp = 0`, announce
`'referee: THREE!!! PINNED!'`, `BANNON_PINS._fall(attacker, victim)`
(rating credit ONLY), `endPin('down')`. **Nothing calls `declareWinner`.**
The victim then regenerates (MATCHRULES) and the match continues. **A
pinfall does not end a match in this engine.** (Verified: no caller of
`declareWinner`/`endRound` exists anywhere in the pin path, and no main-loop
KO watcher exists — the only `hp<=0 → declareWinner` sites are the five
damage sites, which set `_koTriggered` and are refused by the intercept when
`koWin` is off.)

**SUBMISSION** (`_v77StartSubmission`, ~19460): a physical torque model —
joint rotation past the anatomical limit drains local limb HP; the tapout is
constraint failure (`limbHp <= 0`, or strain > 0.92 with hold stamina under
6%), not a timer. On resolution: in a `SUBMISSION`-type match, `victim.hp =
0` + announce `'TAP OUT'`; otherwise `hp - 120` damage. **Nothing calls
`declareWinner`.** (The known bug from the brief, confirmed at src ~19556–19566.)
Escape, rope break and powered-out all leave hp untouched.

**The fix (in the brick, not in the engine files):**
- **Pin:** wrap `BANNON_PINS._fall` — it fires ONLY on a completed 3-count.
  Original first (rating credit), then `declareFinish(attacker, victim,
  'PIN')`.
- **Submission:** wrap `_v77StartSubmission` (snapshot victim hp at hold
  start) + a 100 ms poll. A hold that ends with victim hp down ≥ 50 IS a
  tapout — escape / rope break / powered-out all leave hp untouched, and
  nothing else can hurt a man mid-hold in a 1v1 with no interference. The
  legacy `'PIN'` path through `_v77StartSubmission` (hp − 180) resolves
  the same way and is reported as a PIN. A 15 s stale-watch guard means a
  dead watch can never declare later.
- **One declare path** (`declareFinish`): deduped by a `finished` flag;
  clears `loser._koTriggered` (the win is a FALL, not a KO — clearing the
  flag is honest bookkeeping so the MATCHRULES intercept doesn't misread
  it); lifts the loser to hp 1 (so `endRound` reads `'X TAKES IT'` instead
  of `'X — K.O.'` — the meter is not the story, the fall is); fires the
  crowd (`crowdReaction(1)` + `BANNON_CROWD_2K.cheer()`); calls
  `declareWinner(winner, loser)` after a short beat (900 ms pin, 1200 ms
  submission — the fall needs a moment to read), passing the loser
  explicitly (the intercept uses it). Fallback: `endRound(winner)` if
  `declareWinner` is ever missing.
- `declareWinner` → `endRound` (round-end lower-third `'X TAKES IT'`,
  `gameState='roundend'`) → 2200 ms → `endMatch` (`gameState='winner'`,
  victory pyro + tron `'X WINS'`, announce `'X WINS'`, `winnerMenu` after
  1500 ms; the walkout wrap makes the winner celebrate). The visible
  result is the engine's two-beat `'X TAKES IT'` → `'X WINS'`. The finish
  METHOD (pinfall/submission) goes to the event log + the
  `'bannon:showcase-result'` event + `status()` — never to a third
  on-screen call.

---

## 3. Match flow (the design)

### 3.1 Selection → entrances → bell

1. **Launch.** Main-menu button `SHOWCASE · TOXIN vs LOCOMOTIVE` (menu only
   — never over the play area), or `BANNON_SHOWCASE_MATCH.play()` from
   console / the capture lane, or `?showcase=toxin-locomotive` (auto-play
   after boot; `&demo=1` for AI vs AI). No select screen: the match is
   BOOKED — Toxin vs Locomotive, defaults, one fall.
2. **Preflight.** Both model rows must resolve (see §1). On failure the
   brick refuses with the reason — no procedural-body showcase, ever.
3. **The room is dressed** (see §5): arena preset, 2K ring mode + LED
   apron, 2K crowd mode, broadcast camera, run-ins off for the match.
4. **Movesets picked once** (see §7): a 2K26 source from the registry when
   one exists for the fighter, else the engine's current resolution.
5. **Rules set:** one fall (`SINGLE`), no time limit (`INF`), KO off
   (`koWin:false`). The player's own rules are snapshotted and restored
   on teardown.
6. **Bell held for the presentation.** `startFight()` fires P1's entrance;
   the walkout walks the ramp; `BANNON_PHASE` holds the bell until both
   men are in the ring (or the 60 s ceiling). **Nothing announces during
   entrances** — the presentation standard is absolute here.
7. **Bell.** `'FIGHT'` (held announce, released by the bell) + the
   `'bannon:bell'` event. The clock, scoring and rules start NOW — a
   pre-bell brawl is possible (breakout) but burns no match time.

**Open check #1 — P2's entrance.** `startFight()` calls
`BANNON_ENTRANCE.play(p1)` for P1 only. Whether P2 gets a full entrance
depends on the `BANNON_WALKOUT` wrap (not fully verified in this read).
The brick does NOT double-fire: `play({playP2Entrance:true})` exists as
an opt-in, default off. On integration, observe whether Locomotive walks
in with pyro/tron; if he walks in silence, flip the option (or land the
one-line engine fix) — do not guess now.

### 3.2 In-match presentation (2K26 feel)

- **Camera:** broadcast hard-cam (default). No camera changes, no custom
  shots — the engine's broadcast framing, breathing, punch-spring FOV and
  the broadcast victory shot already are the 2K feel.
- **HUD:** the engine HUD untouched (hp/stamina/momentum, round pips,
  `∞` timer, finisher-ready flash, sub meter, grapple HUD).
- **Lower-thirds ONLY for finishers, signatures, and the result.**
  The engine's `BANNON_PRESENT` enforces this (dedup 4 s, 2200 ms fade,
  3200 ms for results); the brick adds no lower-thirds of its own.
  Regular moves, reversals, botches, ref bumps, counts and weapons are
  told by the bodies, the camera, the crowd and the commentary — never by
  on-screen text. No move-name banners. No giant `REVERSAL` / `FIGHT`
  callouts. (Note: many legacy `announce()` calls still exist in the
  engine for those events — `BANNON_PRESENT` routes them to log-only, so
  they are already compliant; the brick does not touch them.)
- **Crowd pops:** the brick listens to `'bannon:announce'` and fires
  `crowdReaction(0.9)` on finisher/signature kinds and on the
  `referee: TWO!!` near-fall — the crowd tells the near-fall, not text.
  The finish fires `crowdReaction(1)` + `cheer()`.
- **Face paint:** Toxin's paint wears off during the match like 2K26
  (gradual fade — damage, esp. head/face, + fatigue + match length;
  patchy peel revealing the base face). That is the SIBLING face-paint
  brick's job (`../facepaint/`), not this brick's — this brick only
  guarantees the match events it can listen to (`'bannon:bell'`,
  `'bannon:announce'`, `'bannon:showcase-result'`). No code coupling:
  the match runs with or without it.

### 3.3 The finish + result

- Pin (3-count) or submission (tapout) — both declare the winner
  correctly through the §2.3 path. KO is off (a zeroed meter is a beaten
  man, not a finish — he recovers, like 2K). No count-outs are scripted
  for the showcase; if the engine's count-out rules fire, the match ends
  through the engine's own path and the brick stands down (recorded in
  `status()`).
- Result: `'X TAKES IT'` lower-third → 2200 ms → victory pyro + tron
  `'X WINS'` + `'X WINS'` lower-third → winner celebrates (walkout
  `state='taunt'`) → `winnerMenu`. The brick's only additions are the
  crowd, the log-only record, and the `'bannon:showcase-result'` event
  (method/winner/loser) for the video capture + sibling bricks.
- **No scripted finish.** The brick never forces a winner, a time, or a
  method. If the AI-vs-AI capture runs long without a finish, that is a
  FINDING for the parent (AI finish-attempt tuning), not something the
  brick fakes. (Known gap to verify on capture: AI pin attempts exist in
  the pins brick; AI submission initiation was not verified in this read.)

---

## 4. The arena (2K26 parts, Bannon skin)

The match USES the arena parts — it does not rebuild them. What it asks
for, in priority order:

| Part | Source | What the match needs |
|---|---|---|
| Ring kit | PR #260 `BANNON_RING_2K` (open, mergeable) — real 2K26 GLBs: mat, aprons, posts, LED posts, turnbuckles + covers, 25-bone skinned rope spans, LED barricades, floor, mattress, titantron | `setMode('2k')` (default) + `setApron('led')`. Measured 2K numbers: mat 5.959 m, mat top 1.067 m, posts ±2.943 m, rope span 4.992 m, rope heights 0.46/0.91/1.37 m (derived from real WWE 18"/36"/54" — the only derived numbers). `ZONE_Y.FLOOR` becomes −1.067 in 2K mode. |
| Ring assembly | Ring-assembly lane (0e1e0aba, stacks on #260) | Rings built per 2K26's OWN assembly/layout data (not hand-placed guesses); ALL ring parts replaced with 2K26 parts; per-show Bannon branding (apron/tron/LED) from book canon; Bannon's own colors for turnbuckles/rings/ropes, customizable PER SHOW and PER PROMOTION (AWE/JPCW/NWC). |
| Lighting | Arena-systems lane (1f1ded8e) | 2K26 lighting. Engine-level — the match just plays under it. |
| Crowd seating | Arena-systems lane + PR #266 | Crowd OFF the ramp, seated in chairs/seats (2K26 chairs ship in #260; placement belongs to the crowd layout, jsfb-driven). The ramp corridor is −Z (stage side) — fans never stand on it. |
| Crowd | PR #266 `BANNON_CROWD_2K` (open, mergeable) | Default mode `'2k'`: procedural fans on the REAL 2K seat layout (measured off 2K19 bowl GLBs). `'2k-real'` (real 2K26 bodies) is OPT-IN PREVIEW ONLY — 1 of 14 bodies in hand (C_00, a child body, flat head, no normals). **The brick never forces `'2k-real'`** — a C_00-only crowd would be a crowd of children. The crowd-face lane (a2316089) hunts real head textures + adult bodies; when they land, the parent/Mars picks the mode. |
| Ropes | PR #225 (MERGED) — `BANNON_ROPES_RAPIER` | Real Rapier rope chains (12 ropes, 7 dynamic nodes + anchors) + verlet visuals; rope/mat/apron PHYSICS from 2K26 via the arena-systems lane. The match uses them as-is. Kill switch: `BANNON_ROPES_RAPIER.enabled=false`. |
| Barricades | #260 (LED barricade GLBs) + engine triggers | Break/tilt TRIGGERS remapped to the 2K barricade line; the break/tilt ANIMATION still plays on the (removed) procedural geometry, so it is invisible — full 2K barricade-break physics is a follow-up (weapons/physics lane), recorded honestly, not faked. |

**Show / branding.** The showcase arena is **BUC** (Bannon Underground
Championship — the flagship home arena, gold-on-black, the engine default)
unless Mars picks another show: the brick takes `arena` as an option and
never hardcodes colors. Branding comes from the show's own preset
(`ARENA_PRESETS`: logo/apron/titantron/floor/wall art per show) + the
ring-assembly lane's per-show Bannon branding on the real 2K screens
(`_movie` meshes get a BANNON canvas texture — no "WWE 2K" / "2K ARENA"
text is ever drawn). The fabric apron variants in #260 keep their real
2K textures (205 Live / SmackDown, WWE logos included) as SELECTABLE
variants — the default is the brand-neutral LED apron, and the brick
requests it explicitly. Turnbuckle covers keep their real texture (small
WWE logo) until the show-images lane delivers Bannon cover art — the real
2K texture is NOT hand-edited.

**Per-show / per-promotion colors** (Mars ~17:03): Bannon's own colors for
turnbuckles/rings/ropes, customizable per show and per promotion — owned
by the ring-assembly lane, driven by book canon (Off the Top Rope books;
promotions AWE/JPCW/NWC; 7 weekly shows per PR #214). The match does not
set ring colors itself.

---

## 5. Physics + mechanics (Bannon on top of 2K26)

Architecture rule (Mars ~17:00): **2K26's systems are the FOUNDATION;
Bannon's extra mechanics get built ON TOP and folded into the 2K26
systems, driven by Bannon's controls — layer, don't replace.**

- **LIFTPHYS** — struggle lifts + botched lifts from physics (three-
  compartment fatigue, Hill force-velocity hoist, PD balance pendulum).
  Live by default (`window.BANNON_LIFTPHYS.enabled=true`); kill switch is
  that flag. The brick does NOT touch it — the showcase runs with physics
  underneath, and the perf lane measures with it on.
- **Exertion** (`BANNON_EXERT`) extends the same muscle model to every
  grapple, strike, running move and dive. Untouched by this brick.
- **Movement** — the v1.0.9 situation (parent update ~17:35): TWO v1.0.9s
  exist for the same file — PR #273's (ForceBased PD motor law +
  ActiveRagdoll, with weapons/ladder finishers) and the movement-fix
  lane's (balance + rootFF). Reconcile-don't-clobber; the merge
  coordinator owns it. **The match runs on whichever reconciled physics
  lands on web-upgrade and hardcodes NEITHER v1.0.9's internals.** It
  uses the movement system as-is (`stepAR` / whatever the reconciled
  motor law is) and never reaches into it.
- **Ropes / ring-surface physics** — 2K26 (see §4), via the arena-systems
  lane. Weapons/body physics stays with the weapons lane.
- **Controls** — Bannon's (see §2.2). Unchanged.

---

## 6. Movesets (2K26-first)

Mars's rule (~17:20 + refinement ~17:27):
- 2K26 moves sit at the FOREFRONT of every character's moveset; other
  games' moves are switchable options (at select, pre-match, or in the
  editor — NOT mid-match by default).
- Characters from other games KEEP their movesets fully from their own
  games; people who would go into WWE/2K games get WWE 2K movesets (2K26
  first). Hand-tooled/procedural moves go to the BACK (legacy) and get
  upgraded to real 2K moves later. Bannon's physics + mechanics layer on
  top of the 2K moves.
- **Both fighters are WWE/2K people** (Sting; Matt Bloom), so 2K26-first
  applies to both.

**Honest state (verified this run):** the moveset registry
(`assets/moves/moveset_sources.json` on web-upgrade @87b5a42a) holds
**6 wrestlers — neither TOXIN nor LOCOMOTIVE among them.** Only the
characters actually in 2K26 have 2K26 movesets wired (7 of 209 in the
move-variants finding). The gap audit (~18:20) confirms the sharper
version: **0 playable 2K26 move clips** — the AnimIT 166-joint vs
universal 175-joint mapping is still unresolved, and the Toxin lane owns
it. PR #278 (movesets 2K26-first, open + mergeable, branch
`muse/movesets-2k26-first`) landed the ORDERING data — a 2K26 index (33
verified characters, 51 charIds) + a priority file (294 characters) +
the creator switching contract — but the REGISTRY was deliberately NOT
edited, no real 2K26 moves are pinned into the 358 slots yet, the 66 MB
673-moveset library is not landed, and MoveSetPatch.jsfb is not decoded.
Checked directly in #278's files: **neither TOXIN/Sting nor
LOCOMOTIVE/Bloom/Albert/Tensai appears in the 2K26 index OR the
priority file** — neither fighter has a verified 2K26 moveset or a
priority entry yet. So "2K26-first" for these two currently means the
pooled 2K26 library + other 2K games' data as alternatives (per Mars's
rule), delivered through the perfection lanes' movesets — and the
brick's `setActiveMoveset` detection will find nothing for them until
a later lane edits the registry / pins the slots. The 2K26-first lane
(a6167073) owns the wiring; the arcade owns the creator switching UI
(a switcher lane is now building it from the #278 contract).

**What the match does:** at `play()` time, for each fighter, if
`BANNON_MOVESET_SOURCES.sourcesFor(key)` lists a 2K26 source, activate
it (`setActiveMoveset`) + warm it (`warmMoveset`). Otherwise run the
engine's current resolution and report the gap in `status()` — never
invent a source id, never switch mid-match, never rebuild the ordering
(the movesets lane owns it). The perfection lanes' movesets (AKI +
2K + 2K26 library data) arrive through the same registry/canonical
paths and are picked up the same way.

**The match's moves depend on the AnimIT mapping landing.** Until the
Toxin lane resolves the 166-vs-175 joint mapping and the movesets lane
wires the registry entries, the showcase's moves are the engine's
current resolution (legacy/hand-tooled clips), not 2K26 motion — the
match plays, but the 2K26-move feel is gated on those two landings.
That is a dependency, not something this brick can fix: it builds no
clips and fakes no motion.

**Signature gap (flagged, not filled):** `CHAR_FINISHERS` has NO `sig`
entries for TOXIN or LOCOMOTIVE (only `FINISHER_MOVES` names). Until
the perfection/moveset lanes author real signatures (or the player
equips one in the editor), a signature fires the equipped move or the
generic `'SIGNATURE'` label path. The brick does NOT invent signature
names — canon naming is Mars's call.

---

## 7. Dependency map + swap plan

| Dependency | Lane / PR | State at design time | What the match needs from it | Swap plan when it lands |
|---|---|---|---|---|
| Locomotive perfection | a5e4de95 / PR #269 | #269 open + DIRTY (conflicted); perfection lane running | 7 attires on the 175-joint rig + real moveset, wired under `LOCOMOTIVE` | NOTHING in the brick — canon-key resolution picks it up. Verify: `charModelFor('LOCOMOTIVE')` returns the perfected default; `altsFor` lists 7 attires; no procedural flash. |
| Toxin perfection | 16176e9a / PR #222 | #222 MERGED (head 87b5a42a); re-convert on PR #264 fix running | Re-verified/re-converted Sting rows + moveset; strike showcase (separate) | NOTHING — alias `TOXIN → STING` already live. Verify: `charModelFor('TOXIN')` → Sting GLB; paint intact pre-match (face-paint brick owns wear). |
| Ring assembly | 0e1e0aba / stacks on #260 | Lane running; #260 open + mergeable, **NOT on web-upgrade** | 2K26-assembly rings, full part replacement, per-show Bannon branding + colors | NOTHING — the brick calls `BANNON_RING_2K.setMode('2k')` / `setApron('led')` if present and degrades to the engine default ring otherwise. If the lane replaces the ring API, the brick needs a one-line call update (flagged in the integration note). |
| Arena systems | 1f1ded8e | Lane running | 2K26 lighting, crowd seating, rope/mat/apron physics | NOTHING — engine-level; the match plays under it. |
| Crowd factory | PR #266 | Open + mergeable, **NOT on web-upgrade** | `BANNON_CROWD_2K` + `'2k'` default mode | NOTHING — the brick calls `setCrowdMode('2k')` if present, degrades otherwise. `'2k-real'` only by explicit parent option once adult bodies land. |
| Crowd faces | a2316089 / stacks on #266 | Lane running | Real C_00 face texture + adult bodies | NOTHING in the brick — mode decision is the parent's/Mars's when bodies land. |
| Movement v1.0.9 | 7a20a524 + PR #273 | TWO v1.0.9s; coordinator reconciling; #273 open + dirty | Whichever reconciled physics lands on web-upgrade | NOTHING — the brick never touches movement internals. Verify on phone conditions (perf lane + playtest): fighters move/respond. |
| Movesets 2K26-first | a6167073 / PR #278 | PR #278 open + mergeable (data-only; registry NOT edited, no slots pinned yet); neither fighter in the 2K26 index or priority file | Registry entries for TOXIN/LOCOMOTIVE + 2K26-first ordering + pinned 2K26 moves | NOTHING — the brick detects registry entries at `play()` time and activates a 2K26 source when present. |
| 2K26 move clips (AnimIT 166↔175 mapping) | Toxin lane (16176e9a) | Unresolved; 97 clips, **0 playable** (gap audit #1) | The match's 2K26 moves themselves — without the mapping there is no 2K26 motion, only legacy clips | NOTHING — the brick builds no clips and fakes no motion. Until the mapping lands, the showcase plays on the engine's current clips. |
| Merge coordinator | 7a416336 | Running | #269/#260/#266/#273 merges + conflict resolution | The match brick lands via hand-splice PR AFTER the go-ahead; it is dependency-tolerant (see §8), so it does not block on any single merge — but the SHOWCASE VIDEO wants all of them. |
| Face paint (sibling) | 515ffe2b (`../facepaint/`) | Design-only | Wear-off during the match (Toxin proof case) | Independent module; listens to the same engine events. No code coupling either way. |
| Mobile perf (sibling) | 84116b31 (`../perf/`) | Design-only | 60 fps on mobile (the match must run FULL SPEED) | Independent module. This brick adds no per-frame work (100 ms poll, match-time only; no new textures/meshes). Perf baseline (playtest run 8, VM SwiftShader — NOT phone fps): boot 47.3 s / select 53.6 s / fight 68.7 s; 732 MB payload. |

---

## 8. Degradation table (what works if a dependency is missing)

| Missing | Match behavior |
|---|---|
| #269 not merged (no LOCOMOTIVE model) | `play()` REFUSES (`no-model`). No procedural-body showcase. |
| Toxin rows missing | `play()` REFUSES (`no-model`). |
| #260 not merged (no `BANNON_RING_2K`) | Engine default ring (procedural or `BANNON_RING_GLB`); match runs; `status().room.ring` records the gap. |
| Ring-assembly lane not landed | #260 kit as-is (LED apron, Bannon canvas texture on screens); per-show branding/colors arrive later with zero brick changes. |
| #266 not merged (no `BANNON_CROWD_2K`) | Engine default crowd; match runs; gap recorded. |
| Arena-systems lane not landed | Engine lighting/physics; match runs. |
| Moveset registry entries missing | Engine's current moveset resolution; gap in `status().movesets`. The match still plays — it just isn't 2K26-first yet. |
| Movement reconcile not landed | Match runs on whatever movement is on web-upgrade. |
| Face-paint / perf bricks absent | Match runs; no paint wear / no perf work. Independent. |
| `BANNON_PINS` absent (engine older than the pins brick) | Pin finishes fall back to the sub-watch path ONLY for the legacy `_v77StartSubmission(..., 'PIN')` route; a modern `startPin` 3-count with no `_fall` hook would NOT declare — recorded in `status().hooks`. (Not expected: the pins brick is in the src snapshot.) |

### Known limits (not this brick's job)

- **NO SOUND — the match video will be silent.** Gap audit (~18:20):
  there is no sound in the game at all (27.36 GB of audio, 0 samples
  wired). No bell, no crowd noise, no hit sounds, no commentary audio
  on the capture. This is recorded as a known limit, not fixed here:
  this brick builds no sound system — sound is a separate lane's job.
  (If the video needs audio, that is a parent decision: a sound lane,
  or a post-produced track — not a match-brick feature.)
- **Ring + arena geometry are NOT on web-upgrade yet.** #260 (ring kit)
  and #266 (crowd) are open PRs; until they merge, the match runs on
  the engine-default ring/crowd (see the table above). Sequence the
  video capture AFTER those merges.
- **2K26 moves can't play yet** (0 playable clips — AnimIT mapping
  unresolved, Toxin lane owns it). Until it lands, the showcase's moves
  are the engine's current clips, not 2K26 motion.

---

## 9. What the brick does NOT do (boundaries)

- No model/moveset/ring/crowd/arena/physics building — it USES those parts.
- No restyling, no re-tinting, no re-morphing. Models stay as they are.
- No invented move names, no invented source ids, no invented GLB paths.
- No on-screen text during play beyond the engine's own result calls.
- No scripted finishes, no forced winners, no fake crowd, no fake damage.
- No mid-match moveset switching.
- No LIFTPHYS / movement / rope internals.
- No build, deploy, push, or PR — the parent integrates after the go-ahead.

---

## 10. Verification checklist (for the parent, post-go-ahead)

In order — stop at the first failure and report it; do not work around it
by weakening the brick.

1. **Preflight:** `BANNON_SHOWCASE_MATCH.preflight()` returns rows for
   both fighters (post-#269-merge). If not, the showcase is not ready —
   say so, don't force it.
2. **Entrances:** launch from the menu button; confirm BOTH men walk the
   ramp with pyro/tron (check #1, §3.1). Confirm NOTHING announces during
   entrances. Confirm the bell rings when both men are in the ring (and
   that a 60 s ceiling exists if it doesn't).
3. **Controls:** on phone conditions, confirm the player (Toxin) moves,
   strikes, grapples, runs the ropes, climbs, pins (ZONE + down on a down
   opponent) and submits (ZONE on a down opponent). Mars's phone is the
   truth — a rig pass is not a pass.
4. **Finishers/signatures:** build momentum; fire each man's signature
   (MOD + jab @ 50+) and finisher (MOD + special @ 100). Confirm THE
   OVERDOSE / THE DERAILMENT each show ONCE in the small lower-third and
   nowhere else. Confirm no other move name ever appears on screen.
5. **Pin finish:** pin Locomotive at low hp; confirm the 3-count, the
   `'X TAKES IT'` lower-third (NOT `'X — K.O.'`), the `'X WINS'`
   lower-third, victory pyro/tron, celebration, winner menu. Confirm the
   match ENDS (this is the bug being fixed — a pin that doesn't end the
   match is a failed integration).
6. **Submission finish:** same via tapout. Confirm `'X TAKES IT'` →
   `'X WINS'` and the `'bannon:showcase-result'` event carries
   `method:'SUBMISSION'`.
7. **Escape paths:** confirm a kicked-out pin and an escaped/rope-broken
   submission do NOT declare (the match continues, no finish recorded).
8. **KO-off:** zero a man's meter with strikes only; confirm the match
   does NOT end (he recovers, "HE BEATS THE COUNT" path).
9. **Demo mode:** `?showcase=toxin-locomotive&demo=1` — AI vs AI runs to
   a REAL finish on its own. Record how long it takes; if it never
   finishes, report the AI finish-attempt gap (do not script a finish).
10. **Arena/crowd:** confirm the 2K ring kit, LED apron with Bannon
    branding, barricades, seated crowd off the ramp, broadcast camera.
    Confirm NO "WWE 2K" / "2K ARENA" text on the screens.
11. **Kill switch:** `setEnabled(false)` removes the button, stops the
    poll, restores `_fall` / `_v77StartSubmission`; `setEnabled(true)`
    re-arms. Confirm a normal (non-showcase) match is unaffected by the
    brick being present but idle.
12. **Perf:** with the perf sibling integrated, record honest phone-
    condition fps + boot numbers (the 60 fps target is the perf lane's;
    this brick's contribution is a 100 ms poll and nothing per-frame).

---

## Appendix: verified API inventory (src snapshot unless noted)

| API | Source | Used for |
|---|---|---|
| `startFight()`, `MATCH_SETUP` | src ~17254, ~16610 | match setup + start |
| `startRound()`, `endRound()`, `endMatch()`, `declareWinner()` | src ~16512–16600 | bell, round/match end |
| `BANNON_PHASE.roundStart/combatActive/officialMatch/state` | src ~65737 | bell ownership |
| `BANNON_ENTRANCE.play/victory`, `BANNON_ENTRANCE_EDITOR` | src ~43510 | entrances, victory |
| `BANNON_WALKOUT.run/step/skip/active/stats` | src ~60382 | ramp walkouts |
| `BANNON_BROADCAST.shotFor/victoryShot/runInChance` | src ~61878 | entrance/victory shots, run-ins off |
| `updateCamera()`, `CAM_CFG.mode`, `window.__camShot` | src ~14560 | broadcast camera |
| `announce()` → `BANNON_PRESENT.route/log/set` | src ~16389–16508 | the ONLY on-screen path |
| `updateHUD()`, `#p1-hp/#p2-hp/#p1-mom/#timer/#subMeter` | src ~15353, HTML ~2530–2590 | HUD (untouched) |
| `FINISHER_MOVES`, `CHAR_FINISHERS`, `pickEquipped` | src ~17027, ~17143 | finisher/signature names |
| `startPin()`, `window._v77StartSubmission()` | src ~19604, ~19460 | pin/sub minigames |
| `BANNON_PINS._fall/_ended/rules/cover` | src ~53375 | pin-completion signal |
| `BANNON_REF.canCount/isDown` | src ~42112 | ref LoS gating |
| `BANNON_MATCHRULES` / `MATCH_RULES {time,rounds,koWin}` | src ~3518, ~60400 | one fall, INF time, KO off |
| `charModelFor()`, `CHAR_MODEL_DEFAULTS`, `altsFor()`, `altModelUrl()`, `CHAR_ALT_MODELS` | src ~18183, ~18059, ~8293 | model resolution (no hardcoded paths) |
| `CANON_MODEL_ALIAS` (`TOXIN → STING` live) | `src/modules/canon_model_alias.js` (manifest modules[1]) | canon-key wiring |
| `BANNON_MOVESET_SOURCES.sourcesFor/setActiveMoveset/warmMoveset` | src ~66748 | 2K26-first activation |
| `BANNON_LIFTPHYS.enabled` | src ~49280 | physics kill switch (untouched) |
| `BANNON_ROPES_RAPIER` | src ~65820 (PR #225 merged) | Rapier ropes (used as-is) |
| `BANNON_RING_2K.setMode/setEnabled/setApron/setBarricade/setPosts/status` | PR #260 `tools/ring/BANNON_RING_2K.html` (branch `muse/web-upgrade-2kring`) | 2K26 ring kit |
| `BANNON_CROWD_2K.setCrowdMode/setEnabled/setHeat/cheer/status` + `BANNON_CROWD_MODE` | PR #266 `tools/crowd/BANNON_CROWD_2K_REAL.html` (branch `muse/web-upgrade-2kcrowd-real`) | 2K crowd |
| `window.crowdReaction(intensity)` | src ~14380 | crowd pops |
| `ARENA_PRESETS`, `setArenaPreset()`, `BANNON_TRON` | src ~13990, ~14298, ~43479 | show/arena/branding |
| `window.BANNON_SHOWCASE_MATCH` | `bannon_showcase_match.js` (this lane) | `play/stop/setEnabled/status/preflight` |
